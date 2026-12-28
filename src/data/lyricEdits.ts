// The lyrics a user changed (28/12): kept on this phone and, with an account, on the server too (supabase/027), so they
// follow the account to another phone. Private: nobody else gets them. Each account has its own on one phone; what a
// guest changed moves to the account when they sign in.
import { useSyncExternalStore } from 'react';
import type { LyricEdit } from '../music/lyricTime';
import { log } from './applog';
import { currentAccount } from './auth';
import { cacheDel, cacheGet, cacheSet } from './db';

const sb = () => (require('../backend/supabase') as typeof import('../backend/supabase')).supabase;
const GUEST = 'guest';
let owner: string | null = null;
const who = () => (owner ??= currentAccount()?.id ?? GUEST);
const held = new Map<string, LyricEdit | null>(); // owner:track → what is kept
const subs = new Set<() => void>();
const tell = () => subs.forEach((f) => f());
const at = (o: string, id: string) => `lyr:${o}:${id}`;
const list = (o: string, name: 'dirty' | 'ids') => cacheGet<string[]>(`lyr-${name}:${o}`)?.value ?? [];
const setList = (o: string, name: 'dirty' | 'ids', v: string[]) => cacheSet(`lyr-${name}:${o}`, v);

export function getLyricEdit(id: string): LyricEdit | null {
  const k = at(who(), id);
  if (!held.has(k)) held.set(k, cacheGet<LyricEdit>(k)?.value ?? null);
  return held.get(k) ?? null;
}
export const useLyricEdit = (id: string) =>
  useSyncExternalStore(
    (f) => (subs.add(f), () => subs.delete(f)),
    () => getLyricEdit(id)
  );

function keep(o: string, id: string, e: LyricEdit | null) {
  held.set(at(o, id), e);
  const ids = list(o, 'ids');
  if (e) {
    cacheSet(at(o, id), e);
    if (!ids.includes(id)) setList(o, 'ids', [...ids, id]);
  } else {
    cacheDel(at(o, id));
    if (ids.includes(id)) setList(o, 'ids', ids.filter((x) => x !== id));
  }
}

// null, or an edit that changes nothing: back to the lyric as it was found
export function saveLyricEdit(id: string, e: LyricEdit | null) {
  const v = e && (e.off || e.mode || e.lines) ? { ...(e.off ? { off: e.off } : {}), ...(e.mode ? { mode: e.mode } : {}), ...(e.lines ? { lines: e.lines } : {}) } : null;
  const o = who();
  keep(o, id, v);
  const d = list(o, 'dirty');
  if (o !== GUEST && !d.includes(id)) setList(o, 'dirty', [...d, id]);
  tell();
  log('music', `lyric edit saved: ${v ? `shift ${v.off ?? 0}s, mode ${v.mode ?? 'default'}, own lines ${v.lines?.length ?? 'no'}` : 'removed'} (src/data/lyricEdits.ts saveLyricEdit)`);
  if (timer) clearTimeout(timer);
  timer = setTimeout(() => void sync(), 1500);
}

let timer: ReturnType<typeof setTimeout> | null = null;
let busy = false;
let again = false;
// send what changed here, then fetch what changed on the account's other phones
async function sync() {
  const o = who();
  if (o === GUEST) return;
  if (busy) return void (again = true);
  busy = true;
  try {
    let sent = 0;
    for (const id of list(o, 'dirty')) {
      const e = cacheGet<LyricEdit>(at(o, id))?.value ?? null;
      const { error } = await sb().rpc('save_lyric_edit', { p_track: id, p_data: e });
      if (error) throw error;
      sent++;
      // changed again while it was being sent: it stays on the list
      if (JSON.stringify(cacheGet<LyricEdit>(at(o, id))?.value ?? null) === JSON.stringify(e)) setList(o, 'dirty', list(o, 'dirty').filter((x) => x !== id));
    }
    let got = 0;
    for (let page = 0; page < 12; page++) {
      const since = cacheGet<string>(`lyr-since:${o}`)?.value ?? null;
      const { data, error } = await sb().rpc('my_lyric_edits', { p_since: since });
      if (error) throw error;
      const rows = (data ?? []) as { track_id: string; data: LyricEdit | null; updated_at: string }[];
      const waiting = list(o, 'dirty');
      for (const r of rows) if (!waiting.includes(r.track_id)) keep(o, r.track_id, r.data);
      got += rows.length;
      if (rows.length) cacheSet(`lyr-since:${o}`, rows[rows.length - 1].updated_at);
      if (rows.length < 200) break;
    }
    if (sent || got) log('music', `lyric edits synced: ${sent} sent, ${got} received (src/data/lyricEdits.ts sync)`);
    if (got) tell();
  } catch (e: any) {
    log('error', `lyric edits not synced, tried again later: ${e?.message ?? e} (src/data/lyricEdits.ts sync)`);
  } finally {
    busy = false;
    if (again) {
      again = false;
      void sync();
    }
  }
}

// App start, sign-in and sign-out
export function startLyricEdits(account: string | null) {
  const o = account ?? GUEST;
  owner = o;
  if (account) {
    for (const id of list(GUEST, 'ids')) {
      const e = cacheGet<LyricEdit>(at(GUEST, id))?.value ?? null;
      if (e && !cacheGet(at(o, id))) {
        keep(o, id, e);
        const d = list(o, 'dirty');
        if (!d.includes(id)) setList(o, 'dirty', [...d, id]);
      }
      keep(GUEST, id, null);
    }
    setTimeout(() => owner === o && void sync(), 4000); // after the app has settled
  }
  tell();
}
