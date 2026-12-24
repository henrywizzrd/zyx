// How the Search page lays out its songs before anything is typed (25/12, Tyson; approved prototype "ZYX Search và Import").
// Only the look changes: every layout shows the same For you / Hot / Recent lists, ten songs at a time.
//   drawn by: SearchDiscover.tsx · chosen on: screens/SearchLayoutScreen.tsx
import { useSyncExternalStore } from 'react';
import { log } from '../../data/applog';
import { kvGet, kvSet } from '../../data/db';

export type SearchTab = 'taste' | 'hot' | 'recent';
export const SEARCH_TABS: SearchTab[] = ['taste', 'hot', 'recent'];
export type SearchKindOfLayout = 'shelf' | 'wall' | 'list' | 'browse';
export const SEARCH_LAYOUTS: SearchKindOfLayout[] = ['shelf', 'wall', 'list', 'browse'];
export type SearchLayout = {
  kind: SearchKindOfLayout;
  tab: SearchTab; // the list it opens on (not Browse)
  rail: 'side' | 'top'; // Shelf
  cols: 2 | 3; // Wall
  names: boolean; // Wall
  numbers: boolean; // List
  compact: boolean; // List
  first: 'songs' | 'genres'; // Browse
};
const DEFAULT: SearchLayout = { kind: 'shelf', tab: 'taste', rail: 'side', cols: 3, names: true, numbers: true, compact: false, first: 'songs' };
const KEY = 'zyx.searchLayout';

const one = <T,>(v: unknown, of: readonly T[], or: T): T => (of.includes(v as T) ? (v as T) : or);
export function cleanLayout(v: Partial<SearchLayout> | null | undefined): SearchLayout {
  const s = v ?? {};
  return {
    kind: one(s.kind, SEARCH_LAYOUTS, DEFAULT.kind),
    tab: one(s.tab, SEARCH_TABS, DEFAULT.tab),
    rail: one(s.rail, ['side', 'top'] as const, DEFAULT.rail),
    cols: one(s.cols, [2, 3] as const, DEFAULT.cols),
    names: one(s.names, [true, false], DEFAULT.names),
    numbers: one(s.numbers, [true, false], DEFAULT.numbers),
    compact: one(s.compact, [true, false], DEFAULT.compact),
    first: one(s.first, ['songs', 'genres'] as const, DEFAULT.first),
  };
}
export const sameLayout = (a: SearchLayout, b: SearchLayout) => (Object.keys(DEFAULT) as (keyof SearchLayout)[]).every((k) => a[k] === b[k]);

let now: SearchLayout | null = null;
const subs = new Set<() => void>();
export function getSearchLayout(): SearchLayout {
  if (!now) {
    let saved: Partial<SearchLayout> | null = null;
    try {
      saved = kvGet<Partial<SearchLayout>>(KEY);
    } catch {}
    now = cleanLayout(saved);
  }
  return now;
}
export function setSearchLayout(v: SearchLayout) {
  now = cleanLayout(v);
  kvSet(KEY, now);
  log('ui', `search layout → ${JSON.stringify(now)} · src/components/search/layout.ts (setSearchLayout)`);
  subs.forEach((l) => l());
}
export const useSearchLayout = () =>
  useSyncExternalStore((l) => {
    subs.add(l);
    return () => {
      subs.delete(l);
    };
  }, getSearchLayout);
