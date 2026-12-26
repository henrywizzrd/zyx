// The Feed as cards to swipe (26/12, Tyson; mock "zyx-feed-swipe"): what the phone remembers about it.
//  - how the Feed is shown (list, as before, or swipe) and whether a card plays by itself
//  - which posts were already swiped away: they do not come back, and the last ones can be looked up in the history page
// All of it stays on this phone, one set per account.
import { useEffect, useState, useSyncExternalStore } from 'react';
import { cacheGet, cacheSet, getPlaylist, getPlaylistTracks } from './db';
import { currentAccount } from './auth';
import { applyPatch, emitPostPatch, fetchPosts, fetchSharedPlaylist, findSharedPlaylist, getFollowingIds, onPostPatch, setLike } from './community';
import type { Attachment, Post } from './social';
import type { Track } from './mock';
import { toTrack, ytmusic } from '../music/lazy';

// ---- how the Feed is shown
export type FeedPrefs = { mode: 'list' | 'swipe'; autoplay: boolean; invited: boolean }; // invited: the "try swipe" line was answered
const PREFS = 'feed:prefs';
let prefs: FeedPrefs | null = null;
const prefSubs = new Set<() => void>();
export const feedPrefs = (): FeedPrefs => (prefs ??= { mode: 'list', autoplay: true, invited: false, ...cacheGet<Partial<FeedPrefs>>(PREFS)?.value });
export function setFeedPrefs(p: Partial<FeedPrefs>) {
  prefs = { ...feedPrefs(), ...p };
  cacheSet(PREFS, prefs);
  prefSubs.forEach((f) => f());
}
const subPrefs = (f: () => void) => (prefSubs.add(f), () => void prefSubs.delete(f));
export const useFeedPrefs = () => useSyncExternalStore(subPrefs, feedPrefs);

// ---- one card
// post: someone's post with music · text: a post of words only, shown as a small notice · hot: a song of the charts, once
// every new post has been seen
export type SwipeItem = { key: string; at: number; post?: Post; hot?: Track };
export const itemMusic = (i: SwipeItem) => !!i.hot || !!i.post?.attach;

// ---- seen, and the history page
export type SwipeEntry = SwipeItem & { seenAt: number; way: 'like' | 'skip' | 'text' };
const KEEP_IDS = 6000;
const KEEP_ENTRIES = 300;
type Book = { who: string; ids: Set<string>; list: SwipeEntry[] };
let book: Book | null = null;
const bookSubs = new Set<() => void>();
const whoAmI = () => currentAccount()?.id ?? 'guest';
function open(): Book {
  const who = whoAmI();
  if (book?.who === who) return book;
  return (book = { who, ids: new Set(cacheGet<string[]>(`feed:seen:${who}`)?.value ?? []), list: cacheGet<SwipeEntry[]>(`feed:history:${who}`)?.value ?? [] });
}
let saving: ReturnType<typeof setTimeout> | null = null;
function save() {
  bookSubs.forEach((f) => f());
  if (saving) clearTimeout(saving);
  const b = book!;
  // a moment later: several swipes in a row are written once, and never while a card is flying
  saving = setTimeout(() => {
    saving = null;
    cacheSet(`feed:seen:${b.who}`, [...b.ids].slice(-KEEP_IDS));
    cacheSet(`feed:history:${b.who}`, b.list);
  }, 600);
}
export const wasSeen = (key: string) => open().ids.has(key);
export function markSeen(item: SwipeItem, way: SwipeEntry['way']) {
  const b = open();
  b.ids.add(item.key);
  b.list = [{ ...item, seenAt: Date.now(), way }, ...b.list.filter((e) => e.key !== item.key)].slice(0, KEEP_ENTRIES);
  save();
}
// A like given or taken back anywhere in the app is kept in the history too
onPostPatch((p) => {
  const b = open();
  if (!b.list.some((e) => e.post?.id === p.id)) return;
  b.list = b.list.flatMap((e) => {
    if (e.post?.id !== p.id) return [e];
    const post = applyPatch([e.post], p)[0];
    return post ? [{ ...e, post }] : []; // deleted
  });
  save();
});
const subBook = (f: () => void) => (bookSubs.add(f), () => void bookSubs.delete(f));
export const useSwipeHistory = () => useSyncExternalStore(subBook, () => open().list);

// ---- the song a post plays: the song itself, or the first one of the playlist / album / artist it shares
const songs = new Map<string, Promise<Track | null>>();
export function songOf(i: SwipeItem | undefined): Promise<Track | null> {
  if (!i) return Promise.resolve(null);
  if (i.hot) return Promise.resolve(i.hot);
  const a = i.post?.attach;
  if (!a || a.id === 'demo') return Promise.resolve(null);
  if (a.track) return Promise.resolve(a.track);
  const k = `${a.source}:${a.kind}:${a.id}:${a.ownerId ?? ''}`;
  let p = songs.get(k);
  if (!p) {
    p = firstSong(a);
    p.catch(() => songs.delete(k)); // no network: asked again next time
    songs.set(k, p);
  }
  return p;
}
async function firstSong(a: Attachment): Promise<Track | null> {
  if (a.kind === 'song') return { id: a.id, title: a.title, artist: a.subtitle, thumb: a.thumb, color: '#30343C', duration: 0 };
  if (a.kind === 'artist') return ((await ytmusic().getArtist(a.id)).songs.map(toTrack)[0] as Track | undefined) ?? null;
  if (a.source === 'liked') return null; // somebody's Liked Songs is private
  if (a.source === 'shared') return (await fetchSharedPlaylist(a.id))?.tracks?.[0] ?? null;
  if (a.source === 'local') {
    if (getPlaylist(a.id)) return getPlaylistTracks(a.id)[0] ?? null;
    const id = a.ownerId ? await findSharedPlaylist(a.ownerId, a.id) : null;
    return id ? (await fetchSharedPlaylist(id))?.tracks?.[0] ?? null : null;
  }
  return ((await ytmusic().getCollection(a.kind, a.id, 20)).songs.map(toTrack)[0] as Track | undefined) ?? null;
}

// ---- the pile of cards
// Newest page first; inside a page the posts with more likes come first, as in the list. Own posts and seen ones are left
// out. Pages are asked for until enough new cards are there or the server has no more
const PAGE = 40;
const ENOUGH = 8;
const score = (p: Post) => (1 + p.likes + 2 * (p.comments ?? 0) + 1.5 * (p.reposts ?? 0)) / Math.pow(Math.max(0, (Date.now() - (p.itemTime ?? p.createdAt)) / 3600_000) + 2, 1.2);

export type Who = 'following' | 'everyone';
export function useSwipePile(who: Who, on: boolean) {
  const [state, setState] = useState<{ items: SwipeItem[]; done: boolean; failed: boolean; loading: boolean }>({ items: [], done: false, failed: false, loading: true });
  const [pile] = useState(() => ({ run: 0, before: undefined as number | undefined, busy: false, keys: new Set<string>(), who: null as Who | null, people: null as Set<string> | null }));

  const more = async (fresh = false) => {
    if (pile.busy && !fresh) return;
    const run = fresh ? ++pile.run : pile.run;
    if (fresh) {
      pile.before = undefined;
      pile.keys = new Set();
      pile.people = null;
      setState({ items: [], done: false, failed: false, loading: true });
    }
    pile.busy = true;
    try {
      if (who === 'following' && !pile.people) pile.people = new Set(await getFollowingIds(300));
      let got: SwipeItem[] = [];
      let end = who === 'following' && !pile.people?.size;
      for (let page = 0; page < 6 && got.length < ENOUGH && !end; page++) {
        const l = await fetchPosts(null, pile.before, undefined, PAGE);
        if (run !== pile.run) return;
        end = l.length < PAGE;
        pile.before = l.reduce((m, p) => Math.min(m, p.itemTime ?? p.createdAt), pile.before ?? Number.MAX_SAFE_INTEGER);
        const next = l
          .filter((p) => p.author?.id && (p.text.trim() || p.attach) && !(p.attach?.source === 'liked') && !pile.keys.has(p.id) && !wasSeen(p.id) && (!pile.people || pile.people.has(p.author.id)))
          .sort((a, b) => score(b) - score(a));
        for (const p of next) {
          if (pile.keys.has(p.id)) continue; // a post and its repost in one page
          pile.keys.add(p.id);
          got.push({ key: p.id, at: p.createdAt, post: p });
        }
      }
      if (run !== pile.run) return;
      setState((s) => ({ items: [...s.items, ...got], done: end, failed: false, loading: false }));
    } catch {
      if (run === pile.run) setState((s) => ({ ...s, failed: true, loading: false }));
    } finally {
      if (run === pile.run) pile.busy = false;
    }
  };
  useEffect(() => {
    if (!on || pile.who === who) return;
    pile.who = who;
    void more(true);
  }, [who, on]); // eslint-disable-line react-hooks/exhaustive-deps
  useEffect(
    () => onPostPatch((p) => setState((s) => (s.items.some((i) => i.post?.id === p.id) ? { ...s, items: s.items.flatMap((i) => (i.post?.id !== p.id ? [i] : p.deleted ? [] : [{ ...i, post: applyPatch([i.post], p)[0] }])) } : s))),
    []
  );
  const add = (l: SwipeItem[]) => setState((s) => ({ ...s, items: [...s.items, ...l.filter((i) => !s.items.some((x) => x.key === i.key))] }));
  return { ...state, more, add };
}

// A heart on a post: shown at once, taken back when the server says no
export async function heartPost(post: Post, on: boolean) {
  if (post.liked === on) return;
  emitPostPatch({ id: post.id, liked: on, likes: Math.max(0, post.likes + (on ? 1 : -1)) });
  try {
    await setLike(post.id, on);
  } catch (e) {
    emitPostPatch({ id: post.id, liked: post.liked, likes: post.likes });
    throw e;
  }
}
