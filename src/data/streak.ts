// Listening streak (08/12): a day counts when at least one song was played that day (from the local play history),
// or when the user spent their weekly "keep streak" on it. Reaching 3 / 7 / 14 / 30 / 100 days unlocks a profile
// border for good. Everything is on this device for now (no server copy yet).
import { useSyncExternalStore } from 'react';
import { dbVersion, getMuseumMonth, getPlayDays, kvGet, kvSet, subscribeDb } from './db';

export type BorderId = 'ice' | 'neon' | 'rainbow' | 'gold' | 'diamond';
export const BORDERS: { id: BorderId; days: number }[] = [
  { id: 'ice', days: 3 },
  { id: 'neon', days: 7 },
  { id: 'rainbow', days: 14 },
  { id: 'gold', days: 30 },
  { id: 'diamond', days: 100 },
];
const K_FROZEN = 'streak.frozen'; // days kept with the weekly freeze
const K_BEST = 'streak.best';
const K_UNLOCKED = 'streak.borders';
const K_BORDER = 'streak.border'; // the border worn on the avatar
const K_SEEN = 'streak.seenUnlock'; // last unlocked border Alex already announced

export const dayKey = (d = new Date()) => {
  const z = (n: number) => `${n}`.padStart(2, '0');
  return `${d.getFullYear()}-${z(d.getMonth() + 1)}-${z(d.getDate())}`;
};
const addDays = (key: string, n: number) => {
  const [y, m, d] = key.split('-').map(Number);
  return dayKey(new Date(y, m - 1, d + n));
};
// Monday of the week a day is in (the freeze comes back every Monday)
const weekOf = (key: string) => {
  const [y, m, d] = key.split('-').map(Number);
  const dt = new Date(y, m - 1, d);
  return dayKey(new Date(y, m - 1, d - ((dt.getDay() + 6) % 7)));
};

export interface Streak {
  current: number;
  best: number;
  listenedToday: boolean;
  freezeLeft: boolean; // the weekly keep-streak is still available
  atRisk: boolean; // yesterday counted, today not yet
  unlocked: BorderId[];
  border: BorderId | null;
  newUnlock: BorderId | null; // reached but not announced yet
}

let cache: { v: number; extra: number; s: Streak } | null = null;
let extra = 0; // bumps when only kv changed
const subs = new Set<() => void>();
const bump = () => {
  extra++;
  subs.forEach((f) => f());
};

// The play-history query is cached for 15 s: any kv write bumps the db version, and those are frequent
let daysCache: { at: number; list: string[] } | null = null;
const playDays = () => {
  if (!daysCache || Date.now() - daysCache.at > 15_000) daysCache = { at: Date.now(), list: getPlayDays() };
  return daysCache.list;
};
// kv writes notify subscribers at once; never do that while React reads the snapshot
const later = (f: () => void) => queueMicrotask(f);

function compute(): Streak {
  const today = dayKey();
  const frozen = kvGet<string[]>(K_FROZEN) ?? [];
  const days = new Set([...playDays(), ...frozen]);
  const listenedToday = days.has(today);
  let cur = 0;
  let k = listenedToday ? today : addDays(today, -1);
  while (days.has(k)) {
    cur++;
    k = addDays(k, -1);
  }
  const best = Math.max(cur, kvGet<number>(K_BEST) ?? 0);
  if (best !== kvGet<number>(K_BEST)) later(() => kvSet(K_BEST, best));
  const unlocked = new Set(kvGet<BorderId[]>(K_UNLOCKED) ?? []);
  let grew = false;
  for (const b of BORDERS) if (cur >= b.days && !unlocked.has(b.id)) (unlocked.add(b.id), (grew = true));
  if (grew) {
    const keep = [...unlocked];
    later(() => kvSet(K_UNLOCKED, keep));
  }
  const list = BORDERS.map((b) => b.id).filter((id) => unlocked.has(id));
  const latest = list[list.length - 1] ?? null;
  const usedThisWeek = frozen.some((f) => weekOf(f) === weekOf(today));
  return {
    current: cur,
    best,
    listenedToday,
    freezeLeft: !usedThisWeek,
    atRisk: !listenedToday && cur > 0,
    unlocked: list,
    border: kvGet<BorderId>(K_BORDER),
    newUnlock: latest && kvGet<string>(K_SEEN) !== latest ? latest : null,
  };
}

// The streak as it stands `ahead` days from now if nothing more is played, and this week's days (Monday first): the
// home-screen widget turns to them at midnight while the app is closed
export function streakAhead(ahead = 0): { days: number; week: boolean[] } {
  const set = new Set([...playDays(), ...(kvGet<string[]>(K_FROZEN) ?? [])]);
  const day = addDays(dayKey(), ahead);
  let k = set.has(day) ? day : addDays(day, -1);
  let days = 0;
  while (set.has(k)) {
    days++;
    k = addDays(k, -1);
  }
  const monday = weekOf(day);
  return { days, week: [0, 1, 2, 3, 4, 5, 6].map((i) => set.has(addDays(monday, i))) };
}

// The seven days that end today, for the streak card. dow: 0 = Sunday. minutes: listened that day
export type WeekDay = { key: string; dow: number; today: boolean; on: boolean; minutes: number };
export function lastWeek(): WeekDay[] {
  const set = new Set([...playDays(), ...(kvGet<string[]>(K_FROZEN) ?? [])]);
  const now = new Date();
  const first = new Date(now.getFullYear(), now.getMonth(), now.getDate() - 6);
  const months = [first, now].filter((d, i, a) => !i || d.getMonth() !== a[0].getMonth());
  const min = new Map(months.flatMap((d) => getMuseumMonth(d.getFullYear(), d.getMonth())).map((m) => [m.day, m.minutes]));
  return [0, 1, 2, 3, 4, 5, 6].map((i) => {
    const d = new Date(first.getFullYear(), first.getMonth(), first.getDate() + i);
    const key = dayKey(d);
    return { key, dow: d.getDay(), today: i === 6, on: set.has(key), minutes: min.get(key) ?? 0 };
  });
}

export function getStreak(): Streak {
  const v = dbVersion();
  if (!cache || cache.v !== v || cache.extra !== extra) {
    const next = compute();
    // keep the same object when nothing changed: the db version moves on every kv write anywhere in the app, and a
    // new object each time re-rendered every streak reader (header avatar, Alex screen) for nothing
    cache = { v, extra, s: cache && JSON.stringify(cache.s) === JSON.stringify(next) ? cache.s : next };
  }
  return cache.s;
}
export function useStreak(): Streak {
  return useSyncExternalStore(
    (f) => {
      subs.add(f);
      const off = subscribeDb(f);
      return () => {
        subs.delete(f);
        off();
      };
    },
    getStreak
  );
}

// Spend this week's keep-streak on today. Returns false if it was already used.
export function spendFreeze(): boolean {
  const s = getStreak();
  if (!s.freezeLeft || s.listenedToday) return false;
  kvSet(K_FROZEN, [...(kvGet<string[]>(K_FROZEN) ?? []), dayKey()].slice(-30));
  bump();
  return true;
}
export function wearBorder(b: BorderId | null) {
  kvSet(K_BORDER, b);
  bump();
}
export function markUnlockSeen(b: BorderId) {
  kvSet(K_SEEN, b);
  bump();
}
