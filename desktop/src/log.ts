import { invoke } from "@tauri-apps/api/core";
import { useSyncExternalStore } from "react";
import { inTauri } from "./api";

let lines: string[] = [];
const subs = new Set<() => void>();
const t0 = Date.now();

export function log(line: string) {
  const s = ((Date.now() - t0) / 1000).toFixed(1).padStart(6);
  lines = [...lines.slice(-600), `${s}s  ${line}`];
  subs.forEach((f) => f());
}

/** Lines the Rust side wrote since the last call (each download request and its answer). */
export async function pullRust() {
  if (!inTauri) return;
  try {
    for (const l of await invoke<string[]>("yt_log")) log(l);
  } catch {
    /* nothing new */
  }
}

export function useLog() {
  return useSyncExternalStore((f) => { subs.add(f); return () => subs.delete(f); }, () => lines);
}

export const logText = () => lines.join("\n");
