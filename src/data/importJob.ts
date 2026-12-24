// The import itself (moved out of ImportScreen 25/12, Tyson): it belongs to the app, not to the page, so leaving the page
// no longer throws the work away. One at a time; closing the app ends it.
import { useSyncExternalStore } from 'react';
import { log } from './applog';
import { fetchSharedPlaylist } from './community';
import { addToPlaylist, createPlaylist, setPlaylistCover, setPlaylistDescription } from './db';
import { keepMissing, missingOf } from './importMissing';
import { zyxListIn } from './shareLink';
import { showToast } from '../components/toastBridge';
import type { StringKey } from '../i18n/strings';
import { musicSupported, toTrack, ytmusic } from '../music/lazy';
import { fetchSoundCloudList, isSoundCloudLink, matchUpload } from '../music/soundcloudImport';
import { fetchSpotifyList, matchAll, type SpotifyList } from '../music/spotifyImport';
import type { Track } from './mock';

export type ImportFrom = 'spotify' | 'soundcloud' | 'youtube' | 'zyx';
type T = (k: StringKey, v?: Record<string, string | number>) => string;
export type ImportStep =
  | { s: 'idle' }
  | { s: 'reading' }
  | { s: 'matching'; from: ImportFrom; name: string; cover?: string; total: number; done: number }
  | { s: 'done'; from: ImportFrom; name: string; cover?: string; playlistId: string; total: number; added: number; repeats: number; cut?: SpotifyList['cut']; listTotal: number }
  | { s: 'error'; msg: StringKey };

let step: ImportStep = { s: 'idle' };
let run = 0;
let watched = 0; // Import pages on screen
const subs = new Set<() => void>();
const put = (s: ImportStep) => {
  step = s;
  subs.forEach((l) => l());
};
export const useImport = () =>
  useSyncExternalStore((l) => {
    subs.add(l);
    return () => {
      subs.delete(l);
    };
  }, () => step);
export function watchImport() {
  watched++;
  return () => {
    watched--;
    // a result that has been seen is not shown again
    if (step.s === 'done' || step.s === 'error') put({ s: 'idle' });
  };
}
export function cancelImport() {
  run++;
  log('ui', 'import: stopped by the user · src/data/importJob.ts (cancelImport)');
  put({ s: 'idle' });
}
export const clearImport = () => put({ s: 'idle' });

// music.youtube.com / youtube.com links: playlist?list=ID (playlists and album playlists OLAK5uy_…), browse/MPREb_… (albums)
function parseYouTubeList(text: string): { kind: 'playlist' | 'album'; id: string } | null {
  const s = text.trim();
  if (!/(?:music\.)?youtube\.com|youtu\.be/i.test(s)) return null;
  const album = s.match(/\/browse\/(MPREb_[A-Za-z0-9_-]+)/);
  if (album) return { kind: 'album', id: album[1] };
  const list = s.match(/[?&]list=([A-Za-z0-9_-]{10,})/);
  if (list && !list[1].startsWith('RD')) return { kind: 'playlist', id: list[1] }; // RD… = auto mixes, not a real list
  return null;
}

export async function startImport(link: string, t: T) {
  if (step.s === 'reading' || step.s === 'matching' || !link.trim()) return;
  const mine = ++run;
  const gone = () => mine !== run;
  const end = (s: ImportStep) => {
    if (gone()) return;
    put(s);
    if (!watched) showToast(s.s === 'done' ? 'import.toastDone' : 'import.toastFailed');
  };
  const t0 = Date.now();
  const took = () => `in ${Math.round((Date.now() - t0) / 1000)}s · src/data/importJob.ts`;
  put({ s: 'reading' });
  try {
    const zyx = zyxListIn(link); // first: the title in front of the link may name another service
    if (zyx?.source === 'shared') {
      // Someone's public ZYX playlist: the server holds its songs, so they are copied in order with the name, the
      // description and the cover. A copy of its own: later changes by the owner do not reach it
      let p: Awaited<ReturnType<typeof fetchSharedPlaylist>> = null;
      try {
        p = await fetchSharedPlaylist(zyx.id);
      } catch (e) {
        log('error', `zyx import: ${String((e as Error)?.message ?? e)} · src/data/importJob.ts`);
        return end({ s: 'error', msg: 'import.zyxServer' });
      }
      if (gone()) return;
      if (!p) return end({ s: 'error', msg: 'import.zyxGone' });
      const songs = ((p.tracks ?? []) as Track[]).filter((s) => s && typeof s.id === 'string' && typeof s.title === 'string');
      if (!songs.length) return end({ s: 'error', msg: 'import.empty' });
      const id = createPlaylist(p.title);
      setPlaylistDescription(id, p.description || t('import.descZYX'));
      if (p.cover?.startsWith('http') && p.cover !== songs[0].thumb) setPlaylistCover(id, p.cover);
      songs.forEach((s) => addToPlaylist(id, s));
      log('music', `zyx import: added ${songs.length} songs ${took()}`);
      return end({ s: 'done', from: 'zyx', name: p.title, cover: p.cover ?? songs[0].thumb, playlistId: id, total: songs.length, added: songs.length, repeats: 0, listTotal: songs.length });
    }
    if (!musicSupported) return end({ s: 'error', msg: 'import.unsupported' });
    const yt = zyx ?? parseYouTubeList(link);
    if (yt) {
      // YouTube Music (05/12): the songs are already in ZYX's catalogue, so no matching: copy them in order (up to 1000)
      let col: Awaited<ReturnType<ReturnType<typeof ytmusic>['getCollection']>> | null = null;
      try {
        col = await ytmusic().getCollection(yt.kind, yt.id, 1000);
      } catch (e) {
        log('error', `youtube import: ${String(e)} · src/data/importJob.ts`);
      }
      if (gone()) return;
      if (!col) return end({ s: 'error', msg: 'import.badLink' });
      if (!col.songs.length) return end({ s: 'error', msg: 'import.empty' });
      const name = col.title || 'YouTube Music';
      const id = createPlaylist(name);
      setPlaylistDescription(id, t('import.descYT'));
      col.songs.forEach((s) => addToPlaylist(id, toTrack(s)));
      log('music', `youtube import: ${yt.kind} "${name}" added ${col.songs.length} ${took()}`);
      return end({ s: 'done', from: 'youtube', name, cover: col.thumb, playlistId: id, total: col.songs.length, added: col.songs.length, repeats: 0, listTotal: col.songs.length });
    }
    const sc = isSoundCloudLink(link);
    const from = sc ? 'soundcloud' : 'spotify';
    let list: SpotifyList | null = null;
    try {
      list = sc ? await fetchSoundCloudList(link) : await fetchSpotifyList(link);
    } catch (e) {
      log('error', `${from} import: ${String(e)} · src/data/importJob.ts`);
    }
    if (gone()) return;
    if (!list) return end({ s: 'error', msg: 'import.badLink' });
    if (!list.tracks.length) return end({ s: 'error', msg: 'import.empty' });
    const at = { from, name: list.name, cover: list.cover, total: list.tracks.length } as const;
    put({ s: 'matching', ...at, done: 0 });
    const got = await matchAll(list.tracks, (done) => !gone() && put({ s: 'matching', ...at, done }), gone, sc ? matchUpload : undefined);
    if (gone()) return;
    const id = createPlaylist(list.name);
    setPlaylistDescription(id, t(sc ? 'import.descSC' : 'import.desc'));
    // Keep the playlist exactly as on Spotify / SoundCloud: a song that shows up again (a real repeat, or another version
    // that matched the same ZYX song) is added again too (29/11)
    const seen = new Set<string>();
    let repeats = 0;
    let added = 0;
    for (const tr of got) {
      if (!tr) continue;
      if (seen.has(tr.id)) repeats++;
      seen.add(tr.id);
      addToPlaylist(id, tr);
      added++;
    }
    const songs = missingOf(list.tracks, got);
    keepMissing(id, { from, name: list.name, songs });
    log('music', `${from} import: "${list.name}" added ${added}/${got.length} (${repeats} repeats, ${songs.length} not found)${list.cut ? ` · Spotify stopped at ${list.cut.at}, wait ${list.cut.waitSec ?? '?'}s` : ''} ${took()}`);
    end({ s: 'done', ...at, playlistId: id, added, repeats, cut: list.cut, listTotal: list.total });
  } catch (e) {
    log('error', `import: ${String((e as Error)?.message ?? e)} · src/data/importJob.ts (startImport)`);
    end({ s: 'error', msg: 'import.badLink' });
  }
}
