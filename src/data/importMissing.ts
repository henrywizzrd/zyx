// Songs an import could not find (25/12, Tyson): they used to show once on the result page and were gone with it. Now they
// are kept with the playlist until each is found or left out, and a found one goes back to its own place.
//   shown by: screens/ImportMissingScreen.tsx, a line on the playlist's page (CollectionScreen), the import's result
import { addToPlaylistAt, getPlaylistTracks, kvGet, kvSet } from './db';
import { log } from './applog';
import type { Track } from './mock';

export type MissingSong = {
  title: string;
  artists: string[];
  duration: number;
  at: number; // its place in the original list, from 0
  prev: string | null; // the ZYX song that stands before it, null = nothing before it
};
export type MissingList = { from: 'spotify' | 'soundcloud'; name: string; songs: MissingSong[] };

const KEY = 'zyx.importMissing';
const all = () => kvGet<Record<string, MissingList>>(KEY) ?? {};

// ---- pure (scripts/test/import-missing.test.js)
export function missingOf(tracks: { title: string; artists: string[]; duration: number }[], got: ({ id: string } | null)[]): MissingSong[] {
  const out: MissingSong[] = [];
  let prev: string | null = null;
  tracks.forEach((w, at) => {
    const g = got[at];
    if (g) prev = g.id;
    else out.push({ title: w.title, artists: w.artists, duration: w.duration, at, prev });
  });
  return out;
}
// Where a found song goes in the playlist as it is now (the user may have moved or removed songs since): right after the
// song it followed. That song twice in the list: the one nearest to the old place. Gone: the old place itself
export function placeFor(ids: string[], m: MissingSong, stillMissing: MissingSong[]): number {
  const old = Math.max(0, Math.min(ids.length, m.at - stillMissing.filter((x) => x !== m && x.at < m.at).length));
  if (m.prev == null) return 0;
  let best = -1;
  ids.forEach((id, i) => {
    if (id === m.prev && (best < 0 || Math.abs(i + 1 - old) < Math.abs(best - old))) best = i + 1;
  });
  return best < 0 ? old : best;
}
// The songs after it that followed the same song now follow the found one
export function afterFound(songs: MissingSong[], m: MissingSong, id: string): MissingSong[] {
  return songs.filter((x) => x !== m).map((x) => (x.at > m.at && x.prev === m.prev && !songs.some((y) => y !== m && y.at > m.at && y.at < x.at && y.prev !== m.prev) ? { ...x, prev: id } : x));
}

// ---- kept on the phone
export const getMissing = (playlist: string): MissingList | null => all()[playlist] ?? null;
export function keepMissing(playlist: string, list: MissingList) {
  const a = all();
  if (list.songs.length) a[playlist] = list;
  else delete a[playlist];
  kvSet(KEY, a);
}
export const forgetMissing = (playlist: string) => {
  if (all()[playlist]) keepMissing(playlist, { from: 'spotify', name: '', songs: [] });
};
// Returns the place it got, from 1
export function putFound(playlist: string, at: number, track: Track): number {
  const list = getMissing(playlist);
  const m = list?.songs.find((x) => x.at === at);
  if (!list || !m) return 0;
  const i = placeFor(getPlaylistTracks(playlist).map((r) => r.id), m, list.songs);
  addToPlaylistAt(playlist, track, i);
  keepMissing(playlist, { ...list, songs: afterFound(list.songs, m, track.id) });
  log('music', `import: "${m.title}" found by hand → "${track.title}" at ${i + 1} · src/data/importMissing.ts (putFound)`);
  return i + 1;
}
export function leaveOut(playlist: string, at: number) {
  const list = getMissing(playlist);
  if (list) keepMissing(playlist, { ...list, songs: list.songs.filter((x) => x.at !== at) });
}
