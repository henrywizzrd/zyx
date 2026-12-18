import { invoke } from "@tauri-apps/api/core";
import type { Innertube } from "youtubei.js";
import { log as note, pullRust } from "./log";

type Answer = { status: number; url: string; headers: [string, string][]; body: number };

async function rustFetch(input: RequestInfo | URL, init?: RequestInit): Promise<Response> {
  const isRequest = typeof Request !== "undefined" && input instanceof Request;
  const url = isRequest ? input.url : String(input);
  const method = init?.method ?? (isRequest ? input.method : "GET");
  const headers = new Headers(init?.headers ?? (isRequest ? input.headers : undefined));
  let text: string | undefined;
  let bytes: number[] | undefined;
  const body = init?.body ?? (isRequest && method !== "GET" && method !== "HEAD" ? await input.clone().arrayBuffer() : undefined);
  if (typeof body === "string") text = body;
  else if (body instanceof ArrayBuffer) bytes = Array.from(new Uint8Array(body));
  else if (ArrayBuffer.isView(body)) bytes = Array.from(new Uint8Array(body.buffer, body.byteOffset, body.byteLength));
  else if (body != null) text = await new Response(body as BodyInit).text();
  if (bytes && bytes.length === 0) bytes = undefined;
  const t0 = Date.now();
  const answer = await invoke<Answer>("yt_fetch", { request: { url, method, headers: [...headers.entries()], text, bytes } }).catch((e) => {
    note(`fetch: ${method} ${url.split("?")[0].slice(0, 90)} failed: ${String(e)}`);
    throw e;
  });
  note(`fetch: ${method} ${url.split("?")[0].slice(0, 90)} -> ${answer.status} in ${Date.now() - t0} ms`);
  const data = await invoke<ArrayBuffer>("yt_body", { id: answer.body });
  const empty = answer.status === 204 || answer.status === 304 || method === "HEAD";
  const res = new Response(empty ? null : data, { status: answer.status, headers: answer.headers });
  Object.defineProperty(res, "url", { value: answer.url });
  return res;
}

const CLIENTS = ["IOS", "ANDROID", "TV", "YTMUSIC", "WEB"] as const;
type Client = (typeof CLIENTS)[number];
const CLIENT_KEY = "zyx.yt.client";
const CLIENT_TIMEOUT = 7000;

let session: Promise<Innertube> | null = null;
let agents: Record<string, string> = {};

function describe(url: string): string {
  try {
    const u = new URL(url);
    const q = u.searchParams;
    const has = (k: string) => (q.has(k) ? k : `no ${k}`);
    return `${u.host} c=${q.get("c")} itag=${q.get("itag")} mime=${q.get("mime")} clen=${q.get("clen")} expire=${q.get("expire")} ${has("sig")} ${has("lsig")} ${has("n")} ${has("pot")}`;
  } catch {
    return "unreadable address";
  }
}

function getSession(): Promise<Innertube> {
  if (!session) {
    session = import("youtubei.js").then(({ Innertube, UniversalCache, Platform, Constants }) => {
      agents = {
        IOS: Constants.CLIENTS.IOS.USER_AGENT,
        ANDROID: Constants.CLIENTS.ANDROID.USER_AGENT,
      };
      // youtubei.js ships no JavaScript runner for decoding stream links; the same one ZYX Lab gives it
      Platform.shim.eval = async (data: { output: string }) => new Function(data.output)();
      return Innertube.create({ fetch: rustFetch as never, cache: new UniversalCache(true) });
    });
    session.catch(() => {
      session = null;
    });
  }
  return session;
}

function withTimeout<T>(p: Promise<T>, ms: number, what: string): Promise<T> {
  return new Promise<T>((resolve, reject) => {
    const id = window.setTimeout(() => reject(new Error(`${what} took over ${ms / 1000} s`)), ms);
    p.then((v) => { window.clearTimeout(id); resolve(v); }, (e) => { window.clearTimeout(id); reject(e); });
  });
}

function preferred(): Client | null {
  try {
    const c = localStorage.getItem(CLIENT_KEY) as Client | null;
    return c && CLIENTS.includes(c) ? c : null;
  } catch {
    return null;
  }
}

export class Unplayable extends Error {}

async function why(yt: Innertube, id: string): Promise<string> {
  try {
    const info = await withTimeout(yt.getBasicInfo(id, { client: "IOS" } as never), 5000, "asking YouTube");
    const ps = (info as unknown as { playability_status?: { status?: string; reason?: string } }).playability_status;
    return [ps?.status, ps?.reason].filter(Boolean).join(": ") || "no reason given";
  } catch {
    return "no reason given";
  }
}

/**
 * Plays a YouTube song: asks each client for the audio link (the last one that worked first, as ZYX Lab does) and
 * hands the link to the Rust player, which downloads and plays it. A link that YouTube refuses part-way (403) moves
 * on to the next client. `wanted` is false once another song was asked for.
 */
export async function playYouTube(id: string, wanted: () => boolean, log: (m: string) => void = note): Promise<void> {
  log(`youtube: play ${id}`);
  if (await invoke<boolean>("yt_play_kept", { id }).catch(() => false)) {
    await pullRust();
    return;
  }
  const yt = await withTimeout(getSession(), 45000, "Starting YouTube");
  const first = preferred();
  const order = first ? [first, ...CLIENTS.filter((c) => c !== first)] : [...CLIENTS];
  // As ZYX Lab plays it: the 360p file that holds picture and sound together (YouTube serves that one whole; an
  // audio-only link stops after its first megabyte). Only its sound is played. Audio-only stays as a last try.
  const attempts: { client: Client; options: Record<string, string>; name: string }[] = [
    ...order.map((client) => ({ client, name: `${client} 360p`, options: { type: "video+audio", quality: "360p", format: "mp4" } })),
    ...(["IOS", "ANDROID"] as const).map((client) => ({ client, name: `${client} best`, options: { type: "video+audio", quality: "best", format: "mp4" } })),
    ...order.map((client) => ({ client, name: `${client} audio`, options: { type: "audio", quality: "best", format: "mp4" } })),
  ];
  const errors: string[] = [];
  let links = 0;
  const started = Date.now();
  for (const { client, options, name } of attempts) {
    if (Date.now() - started > 40000) break;
    if (!wanted()) return;
    const t0 = Date.now();
    try {
      const format = await withTimeout(
        yt.getStreamingData(id, { ...options, client } as never),
        CLIENT_TIMEOUT,
        "getting the link",
      );
      const url = (format as { url?: string }).url;
      if (!url) throw new Error("no link");
      links += 1;
      const f = format as { approx_duration_ms?: number; content_length?: number; mime_type?: string; bitrate?: number };
      log(`youtube: ${name} gave a link in ${Date.now() - t0} ms: ${f.mime_type}, ${f.bitrate} bps, ${f.content_length} bytes`);
      log(`youtube: ${name} address: ${describe(url)}`);
      if (!wanted()) return;
      const ms = Number(f.approx_duration_ms ?? 0);
      try {
        await invoke("yt_play", { id, url, seconds: ms / 1000, agent: agents[client] ?? navigator.userAgent, size: f.content_length ?? null });
      } finally {
        await pullRust();
      }
      log(`youtube: ${name} playing`);
      try {
        localStorage.setItem(CLIENT_KEY, client);
      } catch {
        /* not kept */
      }
      return;
    } catch (e) {
      const msg = String((e as Error)?.message ?? e).slice(0, 60);
      log(`youtube: ${name} failed: ${msg}`);
      errors.push(`${name} ${msg}`);
    }
  }
  if (!links) {
    const reason = await why(yt, id);
    log(`youtube: no client gave a link; YouTube says: ${reason}`);
    if (/not a bot/i.test(reason)) throw new Unplayable("YouTube asked this PC to sign in, so this song can't play here right now");
    if (/private|removed|deleted|terminated|no longer available|not available|unavailable|copyright/i.test(reason)) {
      throw new Unplayable("This song is no longer on YouTube");
    }
    session = null;
    throw new Unplayable(`YouTube gave no link (${reason}) [${errors.join(" | ")}]`);
  }
  throw new Unplayable(`YouTube refused the audio [${errors.join(" | ")}]`);
}

/** Gets the YouTube session ready ahead of the first play (downloading YouTube's player code is the slow part). */
export function warmUp() {
  const t0 = Date.now();
  getSession().then(() => note(`youtube: session ready in ${Date.now() - t0} ms`), (e) => note(`youtube: session failed: ${String(e)}`));
}
