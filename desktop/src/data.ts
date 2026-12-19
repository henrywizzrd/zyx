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

export type Page = "home" | "feed" | "new" | "search" | "library" | "settings" | "playlists";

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
};

export const chartItem = (s: ChartSong): Item => ({ key: `yt:${s.id}`, title: s.title, artist: s.artist ?? "", art: s.artwork, youtube: s.id });

export function cleanError(e: unknown): string {
  return String((e as Error)?.message ?? e).replace(/^Error: /, "");
}
