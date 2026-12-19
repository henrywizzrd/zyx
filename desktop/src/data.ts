import { useEffect, useState } from "react";
import { log } from "./log";
import type { Account, ChartSong, NewTab, Profile } from "./api";
import type { Item, Music } from "./music";

export type Loaded<T> = { data?: T; error?: string; loading: boolean };

export function useLoad<T>(key: string, load: () => Promise<T>, keep?: string): Loaded<T> {
  const [state, setState] = useState<Loaded<T>>(() => {
    try {
      const saved = keep ? localStorage.getItem(keep) : null;
      if (saved) return { data: JSON.parse(saved) as T, loading: true };
    } catch {
      /* nothing kept */
    }
    return { loading: true };
  });
  useEffect(() => {
    let live = true;
    setState((s) => ({ ...s, error: undefined, loading: true }));
    load()
      .then((data) => {
        if (!live) return;
        setState({ data, loading: false });
        try {
          if (keep) localStorage.setItem(keep, JSON.stringify(data));
        } catch {
          /* not kept */
        }
      })
      .catch((e) => {
        log(`load ${key} failed: ${String(e)}`);
        if (live) setState((s) => ({ data: s.data, error: String(e), loading: false }));
      });
    return () => {
      live = false;
    };
  }, [key]);
  return state;
}

export type Online = { user_id: string; display_name?: string; avatar_url?: string; avatar_color?: string; online?: boolean };
export type Listening = { user_id: string; display_name?: string; avatar_url?: string; avatar_color?: string; song_title?: string; song_artist?: string; song_cover?: string; song_at?: string };

export type Page = "home" | "feed" | "new" | "search" | "library" | "settings";

export type Ctx = {
  music: Music;
  account: Account | null;
  profile?: Profile;
  where: string;
  chart: Loaded<NewTab>;
  retryChart: () => void;
  go: (p: Page) => void;
  openPlayer: (tab: "lyrics" | "queue") => void;
  askSignIn: () => void;
  signOut: () => Promise<void>;
  toast: (msg: string) => void;
  phone: Loaded<PhoneLibrary>;
  retryPhone: () => void;
};

export const chartItem = (s: ChartSong): Item => ({ key: `yt:${s.id}`, title: s.title, artist: s.artist ?? "", art: s.artwork, youtube: s.id });

export function cleanError(e: unknown): string {
  return String((e as Error)?.message ?? e).replace(/^Error: /, "");
}

export type PhoneTrack = { id: string; title: string; artist: string; album: string | null; seconds: number; thumb: string | null };
export type PhoneList = { id: string; title: string; cover: string | null; description: string | null; tracks: PhoneTrack[] };
export type PhoneLibrary = { updated: string | null; liked: PhoneTrack[]; playlists: PhoneList[]; history: PhoneTrack[]; total: number };

type Dump = {
  tracks?: [string, string, string, string | null, number, string | null][];
  liked?: [string, number][];
  playlists?: [string, string, number, number, number, string | null, string | null][];
  items?: [string, string, number, number][];
  history?: [string, number, string, string, string, string | null, number | null][];
};

/** True for a YouTube video id, the songs the phone app streams; other ids are files that live only on the phone. */
export const isYouTubeId = (id: string) => /^[A-Za-z0-9_-]{11}$/.test(id);

export function readPhoneLibrary(row: { data?: Dump; updated_at?: string } | null): PhoneLibrary {
  const d = row?.data ?? {};
  const byId = new Map<string, PhoneTrack>();
  for (const [id, title, artist, album, seconds, thumb] of d.tracks ?? []) byId.set(id, { id, title, artist, album, seconds: seconds || 0, thumb });
  const pick = (id: string) => byId.get(id);
  const liked = [...(d.liked ?? [])].sort((a, b) => b[1] - a[1]).map(([id]) => pick(id)).filter((t): t is PhoneTrack => !!t);
  const items = d.items ?? [];
  const playlists = (d.playlists ?? []).sort((a, b) => b[4] - a[4]).map(([id, title, , , , cover, description]) => ({
    id, title, cover, description,
    tracks: items.filter((it) => it[0] === id).sort((a, b) => a[2] - b[2]).map((it) => pick(it[1])).filter((t): t is PhoneTrack => !!t),
  }));
  const seen = new Set<string>();
  const history: PhoneTrack[] = [];
  for (const h of d.history ?? []) {
    if (seen.has(h[0])) continue;
    seen.add(h[0]);
    const t = pick(h[0]);
    if (t) history.push(t);
    if (history.length >= 30) break;
  }
  return { updated: row?.updated_at ?? null, liked, playlists, history, total: byId.size };
}

export const phoneItem = (t: PhoneTrack): Item => ({ key: `yt:${t.id}`, title: t.title, artist: t.artist, album: t.album ?? undefined, art: t.thumb ?? undefined, youtube: t.id, seconds: t.seconds });

export function timeAgoShort(iso: string | null): string {
  if (!iso) return "never";
  const s = Math.max(0, (Date.now() - new Date(iso).getTime()) / 1000);
  if (s < 120) return "just now";
  if (s < 3600) return `${Math.floor(s / 60)} min ago`;
  if (s < 86400) return `${Math.floor(s / 3600)} h ago`;
  return `${Math.floor(s / 86400)} days ago`;
}
