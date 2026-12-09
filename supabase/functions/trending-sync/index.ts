// ZYX: stores each country's weekly "top songs" chart in the table trending_weekly. Runs once a day (pg_cron, file
// 007_trending.sql). The app adds the stored weeks up for Top Month / Top Year, and shows the newest week as Trending.
//
// 09/12 rewrite. The first version read charts.youtube.com; since 17/11 that site answers 403 to this function, so
// nothing was stored for three weeks. The chart now comes from YouTube Music's own Charts page (the page the app
// itself reads): the page lists chart playlists per country, the "top songs" one is chosen and its songs are stored
// by rank. That source has no view counts (views stay null; the app's sum falls back to rank points) and no past
// weeks, so the old ?backfill mode is gone.
//
//   ?force=1      ignore the "at most once every 6 hours" rule
//   ?probe=VN     read one country and answer with what was found, WITHOUT storing anything (for checking)
//   ?only=VN,KR   sync just these countries
//
// Deploy with "Enforce JWT verification" OFF (cron calls with the publishable key, not a JWT). SUPABASE_URL and
// SUPABASE_SERVICE_ROLE_KEY are given to the function by Supabase; no key is written in this file.
import { createClient } from 'npm:@supabase/supabase-js@2';

// ZZ = global. The rest: countries YouTube Music is believed to have a chart for. A country without one answers with
// the global chart: that is noticed (same playlist as ZZ) and the country is skipped, so a wrong code does no harm.
const COUNTRIES =
  'ZZ VN KR US GB JP IN ID TH PH MY SG TW HK AU NZ CA FR DE ES IT NL BE SE NO DK FI PL PT IE AT CH CZ HU RO UA RU TR IL SA AE EG ZA NG KE TZ UG ZW BR MX AR CL CO PE EC BO PY UY CR PA GT HN NI SV DO EE IS LU RS'.split(' ');
const MIN_HOURS_BETWEEN = 6;
const BATCH = 6; // countries read at the same time

// Monday (UTC) of the week holding d, as YYYY-MM-DD: the week's id
function weekStart(d: Date): string {
  const x = new Date(Date.UTC(d.getUTCFullYear(), d.getUTCMonth(), d.getUTCDate()));
  x.setUTCDate(x.getUTCDate() - ((x.getUTCDay() + 6) % 7));
  return x.toISOString().slice(0, 10);
}

async function browse(body: Record<string, unknown>, endpoint = 'browse') {
  const res = await fetch(`https://music.youtube.com/youtubei/v1/${endpoint}?prettyPrint=false`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Origin: 'https://music.youtube.com',
      Referer: 'https://music.youtube.com/',
      'User-Agent': 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36',
    },
    body: JSON.stringify({ context: { client: { clientName: 'WEB_REMIX', clientVersion: '1.20241111.01.00', hl: 'en', gl: 'US' } }, ...body }),
  });
  if (!res.ok) throw new Error(`YouTube Music ${res.status}`);
  return res.json();
}

// every object stored under `key`, anywhere in the answer (the page's layout changes; the item shapes do not)
function findAll(node: any, key: string, out: any[] = []): any[] {
  if (!node || typeof node !== 'object') return out;
  if (Array.isArray(node)) {
    for (const x of node) findAll(x, key, out);
    return out;
  }
  for (const k of Object.keys(node)) {
    if (k === key) out.push(node[k]);
    else findAll(node[k], key, out);
  }
  return out;
}
const runsText = (t: any): string => (t?.runs ?? []).map((r: any) => r?.text ?? '').join('');

// what an answer is made of, for ?probe: its size, top-level keys, and how often each "...Renderer" key occurs
function summary(data: any) {
  const count: Record<string, number> = {};
  const walk = (n: any) => {
    if (!n || typeof n !== 'object') return;
    if (Array.isArray(n)) return n.forEach(walk);
    for (const k of Object.keys(n)) {
      if (/Renderer$|ViewModel$/.test(k)) count[k] = (count[k] ?? 0) + 1;
      walk(n[k]);
    }
  };
  walk(data);
  const text = JSON.stringify(data);
  return { bytes: text.length, top: Object.keys(data ?? {}), renderers: Object.fromEntries(Object.entries(count).sort((a, b) => b[1] - a[1]).slice(0, 40)), start: text.slice(0, 500) };
}

// ?probe also tries the other way to a country's chart: searching for its "Top 100 Songs" playlist
async function searchProbe(q: string) {
  const data = await browse({ query: q }, 'search');
  const hits: { id: string; title: string; sub: string }[] = [];
  for (const it of [...findAll(data, 'musicCardShelfRenderer'), ...findAll(data, 'musicResponsiveListItemRenderer')]) {
    const id: string = it?.navigationEndpoint?.browseEndpoint?.browseId ?? it?.title?.runs?.[0]?.navigationEndpoint?.browseEndpoint?.browseId ?? findAll(it?.flexColumns?.[0], 'browseEndpoint')[0]?.browseId ?? '';
    const cols = (it?.flexColumns ?? []).map((c: any) => runsText(c?.musicResponsiveListItemFlexColumnRenderer?.text));
    const title = runsText(it?.title) || cols[0] || '';
    const sub = runsText(it?.subtitle) || cols[1] || '';
    if (id.startsWith('VL')) hits.push({ id, title, sub });
  }
  const first = hits.find((h) => /top 100 songs/i.test(h.title)) ?? hits[0];
  const songs = first ? await playlistSongs(first.id).catch((e) => String(e)) : [];
  return { q, hits: hits.slice(0, 8), tried: first ?? null, songs: Array.isArray(songs) ? songs.length : songs, first: Array.isArray(songs) ? songs.slice(0, 3) : [], page: summary(data) };
}

type Cand = { id: string; title: string; sub: string; shelf: string; score: number };
// the chart playlists on a country's Charts page, best "songs" chart first (same scoring as the app, data/homeData.ts)
async function chartPlaylists(country: string): Promise<{ cands: Cand[]; shelves: string[]; data: any }> {
  const data = await browse({ browseId: 'FEmusic_charts', formData: { selectedValues: [country] } });
  const cands: Cand[] = [];
  const shelves: string[] = [];
  for (const shelf of findAll(data, 'musicCarouselShelfRenderer')) {
    const name = runsText(shelf?.header?.musicCarouselShelfBasicHeaderRenderer?.title);
    shelves.push(name);
    for (const card of findAll(shelf?.contents, 'musicTwoRowItemRenderer')) {
      const browseId: string = card?.navigationEndpoint?.browseEndpoint?.browseId ?? card?.title?.runs?.[0]?.navigationEndpoint?.browseEndpoint?.browseId ?? '';
      if (!browseId.startsWith('VL')) continue;
      const title = runsText(card?.title);
      const sub = runsText(card?.subtitle);
      const txt = `${title} ${sub} ${name}`;
      const score = (/songs?|bài hát/i.test(txt) ? 3 : 0) + (/week|weekly|tuần/i.test(txt) ? 1 : 0) - (/video|live|performance|shorts?|trending/i.test(txt) ? 5 : 0);
      cands.push({ id: browseId, title, sub, shelf: name, score });
    }
  }
  cands.sort((a, b) => b.score - a.score);
  return { cands, shelves, data };
}

type Row = { video_id: string; title: string; artist: string | null; thumb: string | null; rank: number; views: null };
async function playlistSongs(browseId: string): Promise<Row[]> {
  const data = await browse({ browseId });
  const rows: Row[] = [];
  const seen = new Set<string>();
  for (const it of findAll(data, 'musicResponsiveListItemRenderer')) {
    const id: string | undefined = it?.playlistItemData?.videoId ?? findAll(it?.overlay, 'watchEndpoint')[0]?.videoId;
    const cols = (it?.flexColumns ?? []).map((c: any) => c?.musicResponsiveListItemFlexColumnRenderer?.text);
    const title = runsText(cols[0]);
    if (!id || !title || seen.has(id)) continue;
    seen.add(id);
    // second column: the artists, then " • album • ..." — keep what stands before the first dot
    const artist = runsText(cols[1]).split(' • ')[0].trim() || null;
    const thumbs = it?.thumbnail?.musicThumbnailRenderer?.thumbnail?.thumbnails ?? [];
    rows.push({ video_id: id, title, artist, thumb: thumbs.length ? thumbs[thumbs.length - 1].url : null, rank: rows.length + 1, views: null });
    if (rows.length >= 100) break;
  }
  return rows;
}

async function readCountry(country: string) {
  const { cands, shelves, data } = await chartPlaylists(country);
  const pick = cands.find((c) => c.score > 0) ?? cands.find((c) => !/video|live|performance/i.test(`${c.title} ${c.shelf}`));
  if (!pick) return { cands, shelves, pick: null, rows: [] as Row[], data };
  return { cands, shelves, pick, rows: await playlistSongs(pick.id), data };
}

Deno.serve(async (req) => {
  const url = new URL(req.url);
  const json = (x: unknown) => new Response(JSON.stringify(x, null, 2), { headers: { 'Content-Type': 'application/json' } });

  const probe = url.searchParams.get('probe');
  if (probe) {
    try {
      const r = await readCountry(probe.toUpperCase());
      // what the Charts page says when it has no charts (a notice with a button), and the search route
      const notice = [...findAll(r.data, 'messageRenderer'), ...findAll(r.data, 'buttonRenderer')].map((m: any) => [runsText(m?.text), runsText(m?.subtext?.messageSubtextRenderer?.text), m?.navigationEndpoint?.urlEndpoint?.url ?? m?.navigationEndpoint?.browseEndpoint?.browseId].filter(Boolean).join(' | '));
      const search = await searchProbe(url.searchParams.get('q') ?? 'Top 100 Songs Vietnam').catch((e) => ({ error: String(e) }));
      return json({ country: probe.toUpperCase(), shelves: r.shelves, playlists: r.cands.slice(0, 12), chosen: r.pick, songs: r.rows.length, first: r.rows.slice(0, 5), notice, search, page: { ...summary(r.data), start: undefined } });
    } catch (e) {
      return json({ country: probe.toUpperCase(), error: String(e) });
    }
  }

  const force = url.searchParams.get('force') === '1';
  const only = (url.searchParams.get('only') ?? '').toUpperCase().split(',').filter(Boolean);
  const db = createClient(Deno.env.get('SUPABASE_URL')!, Deno.env.get('SUPABASE_SERVICE_ROLE_KEY')!);
  const { data: lastRow } = await db.from('trending_weekly').select('fetched_at').eq('region', 'ZZ').order('fetched_at', { ascending: false }).limit(1);
  const last = lastRow?.[0]?.fetched_at ? new Date(lastRow[0].fetched_at).getTime() : 0;
  if (!force && !only.length && Date.now() - last < MIN_HOURS_BETWEEN * 3600e3) return json({ skip: 'synced less than 6 hours ago' });

  const week = weekStart(new Date());
  const now = new Date().toISOString();
  const report: Record<string, unknown> = { week };
  // the global chart first: a country that answers with the same playlist has no chart of its own
  let globalId = '';
  const store = async (country: string) => {
    try {
      const r = await readCountry(country);
      if (!r.pick) return (report[country] = { error: 'no songs chart on the page', shelves: r.shelves });
      if (country === 'ZZ') globalId = r.pick.id;
      else if (r.pick.id === globalId) return (report[country] = 'no chart of its own (same as global)');
      if (r.rows.length < 20) return (report[country] = { error: `only ${r.rows.length} songs read`, chosen: r.pick.title });
      // one clean list per country and week: the day's chart replaces what was stored earlier this week
      await db.from('trending_weekly').delete().eq('region', country).eq('week_start', week);
      const { error } = await db.from('trending_weekly').insert(r.rows.map((x) => ({ ...x, region: country, week_start: week, fetched_at: now })));
      report[country] = error ? { error: error.message } : { songs: r.rows.length, chart: r.pick.title, top1: r.rows[0]?.title };
    } catch (e) {
      report[country] = { error: String(e) };
    }
  };
  const list = only.length ? COUNTRIES.filter((c) => c === 'ZZ' || only.includes(c)) : COUNTRIES;
  await store('ZZ');
  const rest = list.filter((c) => c !== 'ZZ');
  for (let i = 0; i < rest.length; i += BATCH) await Promise.all(rest.slice(i, i + BATCH).map(store));
  return json(report);
});
