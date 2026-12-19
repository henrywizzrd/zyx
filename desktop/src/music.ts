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

const RECENT_KEY = "zyx.recent";
const COUNT_KEY = "zyx.counts";
function readJSON<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
}
function remember(item: Item) {
  try {
    const recent = readJSON<(Item & { at: number })[]>(RECENT_KEY, []).filter((r) => r.key !== item.key);
    recent.unshift({ ...item, at: Date.now() });
    localStorage.setItem(RECENT_KEY, JSON.stringify(recent.slice(0, 40)));
    const counts = readJSON<Record<string, number>>(COUNT_KEY, {});
    counts[item.key] = (counts[item.key] ?? 0) + 1;
    localStorage.setItem(COUNT_KEY, JSON.stringify(counts));
  } catch {
    /* history is optional */
  }
}
export const recentItems = () => readJSON<(Item & { at: number })[]>(RECENT_KEY, []);
export const playCounts = () => readJSON<Record<string, number>>(COUNT_KEY, {});
export type Repeat = "off" | "all" | "one";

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
  const [list, setList] = useState<Item[]>([]);
  const [at, setAt] = useState(-1);
  const [shuffle, setShuffle] = useState(false);
  const [repeat, setRepeat] = useState<Repeat>("off");
  const shuffleRef = useRef(false);
  const repeatRef = useRef<Repeat>("off");
  shuffleRef.current = shuffle;
  repeatRef.current = repeat;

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
    setAt(i);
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
      remember(item);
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
    setList(items);
    failures.current = 0;
    void playAt(i);
  }, [playAt]);

  const next = useCallback((auto?: boolean) => {
    const n = queue.current.length;
    if (!n) return;
    if (auto && repeatRef.current === "one") return void playAt(index.current);
    if (shuffleRef.current && n > 1) {
      let k = index.current;
      while (k === index.current) k = Math.floor(Math.random() * n);
      return void playAt(k);
    }
    if (auto && repeatRef.current === "off" && index.current === n - 1) return;
    void playAt((index.current + 1) % n);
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
          next(true);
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

  const playIndex = useCallback((i: number) => void playAt(i), [playAt]);
  const clearQueue = useCallback(() => {
    const keep = index.current >= 0 ? queue.current.slice(index.current, index.current + 1) : [];
    queue.current = keep;
    index.current = keep.length ? 0 : -1;
    setList(keep);
    setAt(index.current);
  }, []);
  const addNext = useCallback((item: Item) => {
    const q = queue.current.slice();
    q.splice(index.current + 1, 0, item);
    queue.current = q;
    setList(q);
  }, []);
  const rescan = useCallback(async () => {
    if (!library.folder) return;
    setScanning(true);
    try {
      setLibrary(await invoke<Library>("music_scan", { folder: library.folder }));
    } catch (e) {
      setError(String(e));
    } finally {
      setScanning(false);
    }
  }, [library.folder]);

  return { library, status, current, loading, error, scanning, pickFolder, rescan, start, toggle, next: () => next(), prev, seek, volume, queue: list, index: at, playIndex, clearQueue, addNext, shuffle, setShuffle, repeat, setRepeat };
}
export type Music = ReturnType<typeof useMusic>;
