// When every line and word of a lyric is sung (28/12, Tyson: "word by word fits some songs and not others"). One place
// for all players: what the user changed is laid over the lyric that was found, and every line gets the start of each of
// its words. Real word times come from Zing or from the user; for the rest they are worked out from the song's own pace.
// No React and no storage here (scripts/test/lyric-time.test.js).
// ---- pure
export type LyricLine = { t: number | null; text: string; w?: number[]; end?: number; real?: boolean }; // w: start of each word, end: when the line has been sung, real: w is not a guess
export type LyricMode = 'word' | 'line';
export type Lyrics = { synced: boolean; lines: LyricLine[]; source?: string; mode?: LyricMode; mine?: boolean }; // source: shown small under the lyric; mode: chosen by the user for this song; mine: the user's own lines
export type EditLine = { t: number; end: number; w: number[]; text: string };
// What one user changed on one song. off: seconds added to every time (minus = earlier). lines: the user's own lyric
export type LyricEdit = { off?: number; mode?: LyricMode; lines?: EditLine[] };

export const r2 = (x: number) => Math.round(x * 100) / 100;
export const wordsIn = (s: string) => s.trim().split(/\s+/).filter(Boolean);

// How long a word takes, in syllables. Vietnamese writes one syllable per word; other Latin text is counted by its vowel
// groups; Chinese, Japanese and Korean by letters
export function syllables(word: string): number {
  const cjk = word.match(/[\u3040-\u30ff\u3400-\u9fff\uac00-\ud7af]/g);
  if (cjk) return cjk.length;
  const s = word.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().replace(/đ/g, 'd').replace(/[^a-z]/g, '');
  if (s !== word.toLowerCase().replace(/[^\p{L}]/gu, '')) return 1; // it has accents: Vietnamese
  const n = s.replace(/(?:[^laeiouy]es|[^td]ed|[^laeiouy]e)$/, (m) => m[0]).match(/[aeiouy]+/g);
  return Math.max(1, n ? n.length : 1);
}
const weight = (text: string) => wordsIn(text).reduce((a, w) => a + syllables(w), 0);

// Seconds per syllable in this song: lines that follow each other closely show it, lines before a rest do not
export function pace(lines: { t: number; text: string }[]): number {
  const v: number[] = [];
  for (let i = 0; i + 1 < lines.length; i++) {
    const gap = lines[i + 1].t - lines[i].t;
    const n = weight(lines[i].text);
    if (n >= 2 && gap > 0.4 && gap < 14) v.push(gap / n);
  }
  if (v.length < 3) return 0.34;
  v.sort((a, b) => a - b);
  return Math.min(0.75, Math.max(0.13, v[Math.floor(v.length * 0.4)]));
}

// The words' starts inside one line: longer words take longer, the last one is held a little
export function spread(text: string, from: number, to: number): number[] {
  const ws = wordsIn(text);
  const size = ws.map((w, i) => syllables(w) + 0.35 + (i === ws.length - 1 ? 0.6 : 0));
  const all = size.reduce((a, x) => a + x, 0) || 1;
  let at = 0;
  return size.map((x) => {
    const t = from + (at / all) * (to - from);
    at += x;
    return r2(t);
  });
}

export function withWords(lines: LyricLine[]): LyricLine[] {
  const timed = lines.filter((l) => l.t !== null && l.text.trim()) as { t: number; text: string }[];
  const per = pace(timed);
  return lines.map((l, i) => {
    if (l.t === null || !l.text.trim()) return l;
    const n = wordsIn(l.text).length;
    const next = lines[i + 1]?.t ?? null;
    if (l.w?.length === n && l.end != null) return l;
    const natural = Math.max(0.6, weight(l.text) * per * 1.05);
    const gap = next === null ? natural : Math.max(0.3, next - l.t);
    // no real rest before the next line: it is sung nearly up to it. Otherwise at the song's own pace
    const len = gap < natural * 1.5 ? gap * 0.92 : natural;
    if (l.w?.length === n) return { ...l, end: r2(Math.max(l.w[n - 1] + 0.2, Math.min(l.t + gap, l.w[n - 1] + 0.6))) };
    return { ...l, w: spread(l.text, l.t, l.t + len), end: r2(l.t + len), real: false };
  });
}

// The lyric the players show: what was found, with the user's own lines and shift laid over it
export function applyEdit(found: Lyrics | null, e: LyricEdit | null): Lyrics | null {
  const own = e?.lines;
  const base: Lyrics | null = own ? (own.length ? { synced: true, mine: true, lines: own.map((l) => ({ ...l, real: true })) } : null) : found;
  if (!base) return null;
  if (!base.synced) return base;
  const off = e?.off ?? 0;
  const lines = withWords(base.lines);
  return {
    ...base,
    mode: e?.mode,
    lines: off ? lines.map((l) => (l.t === null ? l : { ...l, t: r2(l.t + off), w: l.w?.map((x) => r2(x + off)), end: l.end == null ? undefined : r2(l.end + off) })) : lines,
  };
}

// The line being sung at `now` and how many of its words have begun
export function sungAt(lines: LyricLine[], now: number, mode?: LyricMode): { i: number; n: number } {
  let i = -1;
  while (i + 1 < lines.length && (lines[i + 1].t ?? Infinity) <= now) i++;
  if (i < 0) return { i, n: 0 };
  const w = lines[i].w;
  if (mode === 'line' || !w) return { i, n: wordsIn(lines[i].text).length };
  let n = 0;
  while (n < w.length && w[n] <= now) n++;
  return { i, n };
}
// Words light up a moment early, because the eye is slower than the ear; less when their times are real
export const leadOf = (l: Lyrics | null) => (l?.lines.some((x) => x.real) ? 0.08 : 0.2);

// Word times of another source (Zing) for lines that say the same. Only the rhythm inside a line is taken, never its
// start, so another recording of the song cannot shift anything
const plain = (s: string) => s.normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/đ/gi, 'd').toLowerCase().replace(/[^\p{L}\p{N}]+/gu, ' ').trim();
export function borrowWords(lines: LyricLine[], other: LyricLine[]): { lines: LyricLine[]; hits: number } {
  let at = 0;
  let hits = 0;
  const from = other.filter((l) => l.t !== null && l.w?.length);
  const key = from.map((l) => plain(l.text));
  const out = lines.map((l, i) => {
    if (l.t === null || l.real || !l.text.trim()) return l;
    const k = plain(l.text);
    let j = -1;
    for (let x = at; x < Math.min(from.length, at + 8); x++) if (key[x] === k) { j = x; break; }
    if (j < 0) return l;
    at = j + 1;
    const o = from[j];
    const w = o.w as number[];
    if (w.length !== wordsIn(l.text).length) return l;
    const t0 = l.t;
    const len = (o.end ?? w[w.length - 1] + 0.4) - w[0];
    const room = (lines[i + 1]?.t ?? Infinity) - t0;
    const k2 = len > room ? room / len : 1;
    hits++;
    return { ...l, w: w.map((x) => r2(t0 + (x - w[0]) * k2)), end: r2(t0 + len * k2), real: true };
  });
  return { lines: out, hits };
}
export const looksVietnamese = (lines: LyricLine[]) => lines.filter((l) => /[ăâđêôơưàảãáạằẳẵắặầẩẫấậèẻẽéẹềểễếệìỉĩíịòỏõóọồổỗốộờởỡớợùủũúụừửữứựỳỷỹýỵ]/i.test(l.text)).length > lines.length * 0.4;

export function parseLrc(lrc: string): LyricLine[] {
  const out: LyricLine[] = [];
  for (const raw of lrc.split('\n')) {
    const m = raw.match(/^\s*((?:\[\d+:\d+(?:\.\d+)?\])+)\s*(.*)$/);
    if (!m) continue;
    const text = m[2].trim();
    for (const tm of m[1].matchAll(/\[(\d+):(\d+(?:\.\d+)?)\]/g)) out.push({ t: Number(tm[1]) * 60 + Number(tm[2]), text });
  }
  return out.sort((a, b) => (a.t ?? 0) - (b.t ?? 0));
}

// ---- the editor's lines
export function toEdit(l: Lyrics | null, duration: number): EditLine[] {
  const text = l?.lines.filter((x) => x.text.trim()) ?? [];
  if (!l || !text.length) return [];
  if (!l.synced) return lay(text.map((x) => x.text), duration);
  const all = withWords(text);
  return all.map((x, i) => {
    const t = x.t as number;
    const next = (all[i + 1]?.t as number | undefined) ?? Infinity;
    const end = Math.max(t + 0.2, Math.min(next, x.end as number));
    return { t: r2(t), end: r2(end), w: (x.w as number[]).map((v) => r2(Math.min(v, end - 0.05))), text: wordsIn(x.text).join(' ') };
  });
}
// lines without times: over the whole song, each as long as its words
export function lay(texts: string[], duration: number): EditLine[] {
  const list = texts.map((s) => wordsIn(s).join(' ')).filter(Boolean);
  const from = Math.min(8, duration * 0.05);
  const to = Math.max(from + list.length * 0.6, (duration || list.length * 4) - Math.min(8, duration * 0.05));
  const all = list.reduce((a, s) => a + weight(s) + 1.5, 0) || 1;
  let at = 0;
  return list.map((text) => {
    const n = weight(text);
    const t = from + (at / all) * (to - from);
    const end = from + ((at + n + 0.8) / all) * (to - from);
    at += n + 1.5;
    return { t: r2(t), end: r2(end), w: spread(text, t, end), text };
  });
}
// new words for a line: the times stay when the number of words does
export function retext(l: EditLine, text: string): EditLine {
  const s = wordsIn(text).join(' ');
  if (!s || s === l.text) return l;
  return { ...l, text: s, w: wordsIn(s).length === l.w.length ? l.w : spread(s, l.t, l.end) };
}
// a line moved to from..to: its words keep their rhythm
export function moved(l: EditLine, from: number, to: number): EditLine {
  const k = (to - from) / Math.max(0.01, l.end - l.t);
  return { ...l, t: r2(from), end: r2(to), w: l.w.map((x) => r2(from + (x - l.t) * k)) };
}
export function splitLine(l: EditLine, now: number): EditLine[] {
  const ws = wordsIn(l.text);
  if (ws.length < 2) return [l];
  let k = l.w.findIndex((x) => x >= now);
  if (k < 1 || k >= ws.length) k = Math.ceil(ws.length / 2);
  return [
    { text: ws.slice(0, k).join(' '), t: l.t, w: l.w.slice(0, k), end: r2(Math.max(l.w[k - 1] + 0.05, l.w[k] - 0.02)) },
    { text: ws.slice(k).join(' '), t: l.w[k], w: l.w.slice(k), end: l.end },
  ];
}
// ---- end
