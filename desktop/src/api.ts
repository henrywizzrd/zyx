import { invoke } from "@tauri-apps/api/core";
import { useCallback, useEffect, useState } from "react";

export const inTauri = "__TAURI_INTERNALS__" in window;

const BASE = "https://ykekybcmliysyvqfyytx.supabase.co";
const KEY = "sb_publishable_WsvPSq1B93IpX_wMdnXKyw_sFqk9P5U";

export type Account = { user_id: string; username?: string | null };

export async function rpc<T>(name: string, body: Record<string, unknown> = {}): Promise<T> {
  if (inTauri) return invoke<T>("rpc", { name, body });
  const res = await fetch(`${BASE}/rest/v1/rpc/${name}`, {
    method: "POST",
    headers: { apikey: KEY, Authorization: `Bearer ${KEY}`, "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  if (!res.ok) throw new Error(`${name}: ${res.status}`);
  return res.json() as Promise<T>;
}

export function useAccount() {
  const [account, setAccount] = useState<Account | null>(null);
  const [ready, setReady] = useState(!inTauri);
  useEffect(() => {
    if (!inTauri) return;
    invoke<Account | null>("account").then((a) => {
      setAccount(a);
      setReady(true);
    });
  }, []);
  const signIn = useCallback(async (identifier: string, password: string) => {
    if (!inTauri) throw new Error("Sign in works in the ZYX app");
    const a = await invoke<Account>("sign_in", { identifier, password });
    setAccount(a);
  }, []);
  const signOut = useCallback(async () => {
    if (inTauri) await invoke("sign_out");
    setAccount(null);
  }, []);
  return { account, ready, signIn, signOut };
}

export type ChartSong = {
  rank: number;
  id: string;
  title: string;
  artist?: string;
  artwork?: string;
  link?: string;
  change?: number;
  is_new?: boolean;
};
export type NewTab = { source: string; region: string; songs?: ChartSong[] };

export type Post = {
  id: string;
  user_id: string;
  body?: string;
  created_at?: string;
  display_name?: string;
  avatar_url?: string;
  avatar_color?: string;
  likes?: number;
  comments?: number;
  reposts?: number;
  liked?: boolean;
  following?: boolean;
  attach?: { kind?: string; title?: string; subtitle?: string; thumb?: string } | null;
};

export type Profile = { display_name?: string; avatar_url?: string; avatar_color?: string; tag?: string };

const ZONES: Record<string, string> = {
  "Asia/Ho_Chi_Minh": "VN", "Asia/Saigon": "VN", "Asia/Bangkok": "TH", "Asia/Jakarta": "ID", "Asia/Manila": "PH",
  "Asia/Singapore": "SG", "Asia/Kuala_Lumpur": "MY", "Asia/Seoul": "KR", "Asia/Tokyo": "JP", "Asia/Taipei": "TW",
  "Asia/Hong_Kong": "HK", "Asia/Kolkata": "IN", "Europe/London": "GB", "Europe/Paris": "FR", "Europe/Berlin": "DE",
  "Australia/Sydney": "AU", "America/Sao_Paulo": "BR", "America/Mexico_City": "MX",
};

export function region(): string {
  const zone = Intl.DateTimeFormat().resolvedOptions().timeZone;
  if (zone && ZONES[zone]) return ZONES[zone];
  const tag = navigator.language || "vi-VN";
  const part = tag.split("-")[1];
  return part && part.length === 2 ? part.toUpperCase() : "VN";
}

export function countryName(code: string): string {
  if (code === "US") return "the US";
  if (code === "GB") return "the UK";
  try {
    return new Intl.DisplayNames(["en"], { type: "region" }).of(code) ?? code;
  } catch {
    return code;
  }
}

export function timeAgo(iso?: string): string {
  if (!iso) return "";
  const s = Math.max(0, (Date.now() - new Date(iso).getTime()) / 1000);
  if (s < 60) return "now";
  if (s < 3600) return `${Math.floor(s / 60)} min`;
  if (s < 86400) return `${Math.floor(s / 3600)} h`;
  return `${Math.floor(s / 86400)} d`;
}
