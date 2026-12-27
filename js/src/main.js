// The one program that runs in the engine. It never ends: it waits for a call from Js.kt, starts it and waits for the next,
// so a search and the link of a song can be on their way at the same time.
import './host.js';
import * as music from './music.js';
import { fetchLyrics } from './lyrics.js';
import { fetchSpotifyList, findClosest, matchTrack } from './spotify.js';
import { fetchSoundCloudList, isSoundCloudLink, matchUpload } from './soundcloud.js';

const H = globalThis.__host;
const line = (m) => H.log('music', m);
const calls = {
  search: (q, kind) => music.searchMusic(q, kind),
  suggest: (q) => music.getSuggestions(q),
  // true: the mp4 with picture and sound, as ZYX Lab plays (src/player/PlayerProvider.tsx resolveUrl). YouTube serves
  // only the first megabyte of the sound-only file and answers 403 after it (log of 26/12, 0.1.12)
  audio: (id) => music.getAudio(id, line, true),
  upNext: (id) => music.getUpNext(id),
  collection: (kind, id, max) => music.getCollection(kind, id, max),
  artist: (id) => music.getArtist(id),
  genres: () => music.getGenres(),
  genre: (params) => music.getGenre(params),
  explore: () => music.getExploreShelves(),
  playlists: (q, country) => music.searchPlaylists(q, country),
  // a Spotify or SoundCloud list, then its songs one at a time (link/Import.kt)
  importRead: (text) => (isSoundCloudLink(text) ? fetchSoundCloudList(text) : fetchSpotifyList(text)),
  importMatch: (from, want) => (from === 'soundcloud' ? matchUpload(want) : matchTrack(want)),
  importFind: (want, text) => findClosest(want, text),
  home: () => music.getHomeShelves(),
  lyrics: (song, seconds) => fetchLyrics(song, seconds),
  warm: () => music.warmSessionIfReady(),
};
async function run(id, name, args) {
  try {
    const out = await calls[name](...args);
    H.done(id, true, JSON.stringify(out ?? null));
  } catch (e) {
    H.done(id, false, JSON.stringify({ message: String(e?.message ?? e).slice(0, 600), unavailable: !!e?.unavailable, ageLimited: !!e?.ageLimited }));
  }
}
H.ready();
for (;;) {
  const next = await H.next();
  if (!next) break;
  const { id, name, args } = JSON.parse(next);
  run(id, name, args);
}
