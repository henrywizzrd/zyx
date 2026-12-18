import { invoke } from "@tauri-apps/api/core";
import { open } from "@tauri-apps/plugin-dialog";
import { useCallback, useEffect, useRef, useState } from "react";
import { inTauri } from "./api";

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

export function useMusic() {
  const [library, setLibrary] = useState<Library>({ tracks: [] });
  const [status, setStatus] = useState<Status>(idle);
  const [error, setError] = useState("");
  const [scanning, setScanning] = useState(false);
  const index = useRef(-1);
  const playing = useRef(false);

  useEffect(() => {
    if (!inTauri) return;
    invoke<Library>("music_library").then(setLibrary).catch(() => {});
  }, []);

  const playAt = useCallback(async (i: number, tracks?: Track[]) => {
    const list = tracks ?? library.tracks;
    if (i < 0 || i >= list.length) return;
    try {
      await invoke("music_play", { path: list[i].path });
      index.current = i;
      playing.current = true;
      setError("");
    } catch (e) {
      setError(String(e));
    }
  }, [library.tracks]);

  const next = useCallback(() => {
    const n = library.tracks.length;
    if (n) void playAt((index.current + 1) % n);
  }, [library.tracks.length, playAt]);

  const prev = useCallback(() => {
    const n = library.tracks.length;
    if (!n) return;
    if (status.position > 3 && index.current >= 0) void playAt(index.current);
    else void playAt((index.current - 1 + n) % n);
  }, [library.tracks.length, playAt, status.position]);

  useEffect(() => {
    if (!inTauri) return;
    let stop = false;
    const tick = async () => {
      if (stop) return;
      try {
        const s = await invoke<Status>("music_status");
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

  const toggle = useCallback(async () => {
    if (!status.path) {
      if (library.tracks.length) await playAt(0);
      return;
    }
    await invoke("music_toggle");
    playing.current = status.paused;
  }, [library.tracks.length, playAt, status.path, status.paused]);

  const seek = useCallback((seconds: number) => void invoke("music_seek", { seconds }).catch((e) => setError(String(e))), []);
  const volume = useCallback((v: number) => void invoke("music_volume", { volume: v }), []);

  const current = library.tracks.find((t) => t.path === status.path) ?? null;
  return { library, status, current, error, scanning, pickFolder, playAt, toggle, next, prev, seek, volume };
}
