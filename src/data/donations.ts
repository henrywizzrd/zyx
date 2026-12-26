// Funding progress + public donation statement (04/12). Read-only: the app never writes to these tables
// (supabase/014_donations.sql; rows are added by the admin).
import { cacheGet, cacheSet } from './db';

const sb = () => (require('../backend/supabase') as typeof import('../backend/supabase')).supabase;

export interface Milestone {
  id: number;
  sort: number;
  amountUsd: number;
  titleEn: string;
  titleVi: string;
  noteEn?: string;
  noteVi?: string;
  reachedAt?: string;
}

export interface Donation {
  id: number;
  receivedOn?: string; // YYYY-MM-DD; left empty when the maintainer does not record the date
  amountUsd: number;
  originalAmount?: number;
  originalCurrency?: string;
  fxRate?: number; // original currency units per 1 USD on receivedOn
  channel: string;
  donorName: string;
  message?: string;
}

export interface TopDonor {
  name: string;
  totalUsd: number;
  times: number;
  way: Way | null; // null: gave in more than one way
}

// 26/12 (Tyson): the statement is split by where the money came in
export type Way = 'vn' | 'kofi' | 'paypal' | 'other';
export const wayOf = (channel: string): Way => (channel === 'kofi' || channel === 'paypal' ? channel : channel === 'other' ? 'other' : 'vn');

// 26/12 (Tyson): from this day donations pay the server first, up to its price each month; what is left over, and
// everything received before, goes toward the App Store milestone
export const SERVER_USD = 25;
const SERVER_DAY = 26; // a server month runs from the 26th to the 25th
const SERVER_FROM = '2026-12-26';

export interface Bill {
  paidOn: string;
  until: string;
  amountUsd: number;
}
// server months already paid, newest first: a line is added when a bill is paid, never ahead of it
export const BILLS: Bill[] = [{ paidOn: '2026-12-26', until: '2027-01-25', amountUsd: 25 }];

const iso = (y: number, m: number, d: number) => {
  const x = new Date(y, m, d); // rolls over the end of a year
  return `${x.getFullYear()}-${String(x.getMonth() + 1).padStart(2, '0')}-${String(x.getDate()).padStart(2, '0')}`;
};
// first day of the server month a day belongs to
function serverMonth(day: string): string {
  const [y, m, d] = day.split('-').map(Number);
  return iso(y, d >= SERVER_DAY ? m - 1 : m - 2, SERVER_DAY);
}

export interface Goals {
  serverUsd: number; // received for the running server month, never more than SERVER_USD
  until: string; // its last day
  storeUsd: number;
}

export function goals(donations: Donation[], now = new Date()): Goals {
  const today = iso(now.getFullYear(), now.getMonth(), now.getDate());
  const month = serverMonth(today < SERVER_FROM ? SERVER_FROM : today);
  const cents = new Map<string, number>();
  let store = 0;
  for (const d of donations) {
    const c = Math.round(d.amountUsd * 100);
    if (!d.receivedOn || d.receivedOn < SERVER_FROM) store += c; // no date: one of the first four, before the rule
    else cents.set(serverMonth(d.receivedOn), (cents.get(serverMonth(d.receivedOn)) ?? 0) + c);
  }
  for (const c of cents.values()) store += Math.max(0, c - SERVER_USD * 100);
  const [y, m] = month.split('-').map(Number);
  return { serverUsd: Math.min(SERVER_USD * 100, cents.get(month) ?? 0) / 100, until: iso(y, m, SERVER_DAY - 1), storeUsd: store / 100 };
}

export interface Funding {
  milestones: Milestone[];
  donations: Donation[];
  totalUsd: number;
}

const CACHE_KEY = 'funding-cache';

export function readFundingCache(): Funding | null {
  return cacheGet<Funding>(CACHE_KEY)?.value ?? null;
}

const num = (v: unknown): number => Number(v);
const opt = <T,>(v: T | null | undefined): T | undefined => (v == null ? undefined : v);

function build(milestones: Milestone[], donations: Donation[]): Funding {
  const cents = donations.reduce((s, d) => s + Math.round(d.amountUsd * 100), 0);
  return { milestones, donations, totalUsd: cents / 100 };
}

// Who gave the most: several donations of one person are added up. Equal sums keep the order of the list (newest first)
export function ranking(donations: Donation[]): TopDonor[] {
  const byName = new Map<string, TopDonor & { cents: number }>();
  for (const d of donations) {
    const key = d.donorName.trim().toLowerCase();
    if (key === 'anonymous' || key === 'unknown users') continue; // different people: in the statement, not ranked as one
    const cents = Math.round(d.amountUsd * 100);
    const prev = byName.get(key);
    if (prev) {
      prev.cents += cents;
      prev.times += 1;
      if (prev.way !== wayOf(d.channel)) prev.way = null;
    } else byName.set(key, { name: d.donorName.trim(), totalUsd: 0, times: 1, way: wayOf(d.channel), cents });
  }
  return [...byName.values()].sort((a, b) => b.cents - a.cents).map((x) => ({ name: x.name, totalUsd: x.cents / 100, times: x.times, way: x.way }));
}

// One call per table. Throws on a network/permission error so the screen can keep the cache and show a failed flag
export async function fetchFunding(): Promise<Funding> {
  const [m, d] = await Promise.all([
    sb().from('donation_milestones').select('*').order('sort', { ascending: true }),
    sb().from('donations').select('*').order('received_on', { ascending: false, nullsFirst: false }).order('id', { ascending: false }),
  ]);
  if (m.error) throw m.error;
  if (d.error) throw d.error;
  const milestones: Milestone[] = (m.data ?? []).map((r: any) => ({
    id: num(r.id),
    sort: num(r.sort),
    amountUsd: num(r.amount_usd),
    titleEn: r.title_en,
    titleVi: r.title_vi,
    noteEn: opt(r.note_en),
    noteVi: opt(r.note_vi),
    reachedAt: opt(r.reached_at),
  }));
  const donations: Donation[] = (d.data ?? []).map((r: any) => ({
    id: num(r.id),
    receivedOn: opt(r.received_on),
    amountUsd: num(r.amount_usd),
    originalAmount: r.original_amount == null ? undefined : num(r.original_amount),
    originalCurrency: opt(r.original_currency),
    fxRate: r.fx_rate == null ? undefined : num(r.fx_rate),
    channel: r.channel,
    donorName: r.donor_name,
    message: opt(r.message),
  }));
  const funding = build(milestones, donations);
  cacheSet(CACHE_KEY, funding); // cacheSet, not kvSet: only this screen reads it, no need to wake every DB listener
  return funding;
}
