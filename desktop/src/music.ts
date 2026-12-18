import { invoke } from "@tauri-apps/api/core";
import { open } from "@tauri-apps/plugin-dialog";
import { useCallback, useEffect, useRef, useState } from "react";
import { inTauri } from "./api";
import { log, pullRust } from "./log";

export type Track = { path: string; title: string; artist: string; album: string; seconds: number };
export type Library = { folder?: string | null; tracks: Track[] };
export type Status = { path?: string | null; position: number; duration: number; paused: boolean; ended: boolean; volume: number };

const idle: Status = { path: null, position: 0, duration: 0, paused: true, ended: true, volume: 1 };
const covers = new Map<string, string | null>();

export async function coverURL(path: string): Promise<string | null> {
  if (covers.has(path)) return covers.get(path)!;
  if (!inTauri) return null;
  try {
    const bytes = await invoke<ArrayBuffer>("music_cover", { path });
    const url = URL.createObjectURL(new Blob([bytes]));
    covers.set(path, url);
    return url;
  } catch {
    covers.set(path, null);
    return null;
  }
}

export function useCover(path?: string | null) {
  const [url, setUrl] = useState<string | null>(path ? covers.get(path) ?? null : null);
  useEffect(() => {
    let live = true;
    if (!path) {
      setUrl(null);
      return;
    }
    coverURL(path).then((u) => live && setUrl(u));
    return () => {
      live = false;
    };
  }, [path]);
  return url;
}

export function clock(s: number) {
  const t = Math.max(0, Math.floor(s || 0));
  return `${Math.floor(t / 60)}:${String(t % 60).padStart(2, "0")}`;
}

export type Item = { key: string; title: string; artist: string; album?: string; art?: string; path?: string; youtube?: string; seconds?: number };

export const localItem = (t: Track): Item => ({ key: t.path, title: t.title, artist: t.artist, album: t.album, path: t.path, seconds: t.seconds });

export function useMusic() {
  const [library, setLibrary] = useState<Library>({ tracks: [] });
  const [status, setStatus] = useState<Status>(idle);
  const [error, setError] = useState("");
  const [scanning, setScanning] = useState(false);
  const [current, setCurrent] = useState<Item | null>(null);
  const [loading, setLoading] = useState<Item | null>(null);
  const queue = useRef<Item[]>([]);
  const index = useRef(-1);
  const playing = useRef(false);
  const ask = useRef(0);
  const failures = useRef(0);
  const ticks = useRef(0);

  useEffect(() => {
    if (!inTauri) return;
    invoke<Library>("music_library").then(setLibrary).catch(() => {});
    const id = window.setTimeout(() => void import("./youtube").then((m) => m.warmUp()), 1500);
    return () => window.clearTimeout(id);
  }, []);

  const playAt = useCallback(async (i: number) => {
    const list = queue.current;
    if (i < 0 || i >= list.length) return;
    const item = list[i];
    const mine = ++ask.current;
    index.current = i;
    playing.current = false;
    setError("");
    try {
      if (item.youtube) {
        setLoading(item);
        const { playYouTube } = await import("./youtube");
        await playYouTube(item.youtube, () => mine === ask.current);
      } else if (item.path) {
        await invoke("music_play", { path: item.path });
        log(`player: local file "${item.title}"`);
      }
      if (mine !== ask.current) return;
      failures.current = 0;
      playing.current = true;
      setCurrent(item);
      setLoading(null);
    } catch (e) {
      if (mine !== ask.current) return;
      setLoading(null);
      setError(`${item.title}: ${String((e as Error)?.message ?? e).replace(/^Error: /, "")}`);
      log(`player: "${item.title}" failed: ${String((e as Error)?.message ?? e)}`);
      failures.current += 1;
      if (failures.current < 2 && list.length > 1) void playAt((i + 1) % list.length);
    }
  }, []);

  const start = useCallback((items: Item[], i: number) => {
    queue.current = items;
    failures.current = 0;
    void playAt(i);
  }, [playAt]);

  const next = useCallback(() => {
    const n = queue.current.length;
    if (n) void playAt((index.current + 1) % n);
  }, [playAt]);

  const position = useRef(0);
  position.current = status.position;
  const prev = useCallback(() => {
    const n = queue.current.length;
    if (!n) return;
    if (position.current > 3 && index.current >= 0) void playAt(index.current);
    else void playAt((index.current - 1 + n) % n);
  }, [playAt]);

  useEffect(() => {
    if (!inTauri) return;
    let stop = false;
    const tick = async () => {
      if (stop) return;
      try {
        const s = await invoke<Status>("music_status");
        if (++ticks.current % 8 === 0) void pullRust();
        setStatus(s);
        if (s.path && s.ended && playing.current) {
          playing.current = false;
          next();
        }
      } catch {
        /* the next tick tries again */
      }
      if (!stop) window.setTimeout(tick, 250);
    };
    void tick();
    return () => {
      stop = true;
    };
  }, [next]);

  const pickFolder = useCallback(async () => {
    const folder = await open({ directory: true, multiple: false, title: "Choose your music folder" });
    if (typeof folder !== "string") return;
    setScanning(true);
    try {
      const lib = await invoke<Library>("music_scan", { folder });
      setLibrary(lib);
      setError(lib.tracks.length ? "" : "No music files in that folder");
    } catch (e) {
      setError(String(e));
    } finally {
      setScanning(false);
    }
  }, []);

  const toggle = useCallback(async (fallback?: Item[]) => {
    if (!current) {
      const items = fallback?.length ? fallback : library.tracks.map(localItem);
      if (items.length) start(items, 0);
      return;
    }
    await invoke("music_toggle");
    playing.current = status.paused;
  }, [current, library.tracks, start, status.paused]);

  const seek = useCallback((seconds: number) => void invoke("music_seek", { seconds }).catch((e) => setError(String(e))), []);
  const volume = useCallback((v: number) => void invoke("music_volume", { volume: v }), []);

  return { library, status, current, loading, error, scanning, pickFolder, start, toggle, next, prev, seek, volume };
}
