// The Code player (25/12, Tyson; approved mock "ZYX player Code"): turns a song's timed lines into a source file.
//   the song           export async function songName() {
//   a part of it         function verse1() {           parts are guessed: a break in the singing, or lines that come back
//   its first line         first.words(ofThe.line, () => {
//   the next two             inside.that(block)  .and(chained.under)
//   a line with "if"       if (…) { … return …; }
// Only names and brackets are added: every sung word stays, in its order. No React here (scripts/test/code-player.test.js).
// ---- pure
export type Token = [text: string, color: string];
// t: when its first letter is typed, d: how long the typing takes, lv: how deep it is indented, w: letters (cells) wide,
// top: the row its part starts on, sung: a line of the song (the others are the brackets around it)
export type CodeRow = { lv: number; tokens: Token[]; sung: boolean; t: number; d: number; w: number; top: number };
type Line = { t: number; text: string };

const C = ['#38D39F', '#4DB5FF', '#FFB13D', '#FF6B5E', '#9FE8F5'];
const KEY = '#B58CFF', DOT = '#8A92B8';
const BR = ['#FFD84A', '#D98BFF', '#5CC8FF'];
const IF = /^(nếu|if|si|wenn|se|jika|kung|если)$/i;
const PART_MAX = 8; // lines in one function
const BREAK = 6; // seconds without singing that end a part

// how many letters wide a character is: Chinese, Japanese and Korean ones take a good one and a half
const cell = (ch: string) => (/[\u1100-\u11ff\u2e80-\u9fff\uac00-\ud7af\uf900-\ufaff\uff00-\uff60]/.test(ch) ? 1.667 : 1);
export const cells = (s: string) => Array.from(s).reduce((a, ch) => a + cell(ch), 0);

const up = (s: string) => {
  const [a = '', ...r] = Array.from(s);
  return a.toLocaleUpperCase() + r.join('');
};
const camel = (a: string[]) => a.map((x, i) => (i ? up(x) : x)).join('');
const pairs = (a: string[]) => {
  const r: string[] = [];
  for (let i = 0; i < a.length; i += 2) r.push(camel(a.slice(i, i + 2)));
  return r;
};
export function wordsOf(text: string): string[] {
  return text
    .normalize('NFC')
    .toLocaleLowerCase()
    .split(/[\s\-–—/_]+/)
    .map((w) => w.replace(/^[^\p{L}\p{N}\p{M}]+|[^\p{L}\p{N}\p{M}]+$/gu, '').replace(/[()[\]{}"“”;,.!?…]/g, ''))
    .filter(Boolean);
}
export function nameOf(title: string): string {
  const plain = title.replace(/[([].*?[)\]]/g, ' ').split(/\s[|\-–]\s/)[0].normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/đ/g, 'd').replace(/Đ/g, 'D').normalize('NFC');
  const n = camel(wordsOf(plain.replace(/['’]/g, '')).slice(0, 4));
  return !n ? 'song' : /^\p{N}/u.test(n) ? `_${n}` : n;
}

// how long a line is typed for: over the singing, never stretched over the break behind it
const typing = (words: number, gap: number) => Math.max(0.35, Math.min(gap * 0.9, Math.max(1.2, words * 0.55)));

type Part = { name: 'verse' | 'chorus'; lines: { t: number; end: number; words: string[] }[] };
function split(lines: Line[]): Part[] {
  const ls = lines.map((l, i) => {
    const words = wordsOf(l.text);
    const next = lines[i + 1]?.t ?? l.t + 5;
    return { t: l.t, end: l.t + typing(words.length, Math.max(0.2, next - l.t)), words, gap: next, key: words.join(' ') };
  });
  const sung = ls.filter((l) => l.words.length);
  const seen = new Map<string, number>();
  sung.forEach((l) => seen.set(l.key, (seen.get(l.key) ?? 0) + 1));
  const back = sung.map((l) => (seen.get(l.key) ?? 0) > 1);
  const parts: Part[] = [];
  let cur: typeof sung = [];
  let backs = 0;
  const close = () => {
    if (cur.length) parts.push({ name: backs * 2 > cur.length ? 'chorus' : 'verse', lines: cur });
    cur = [];
    backs = 0;
  };
  sung.forEach((l, i) => {
    const prev = cur[cur.length - 1];
    if (prev && (l.t - prev.end >= BREAK || cur.length >= PART_MAX || (cur.length >= 3 && back[i] !== back[i - 1]))) close();
    cur.push(l);
    if (back[i]) backs++;
  });
  close();
  return parts;
}

// one line as a call: first.second(third + fourth . fifth + sixth …   chained: .first(second + third …
function call(q: string[], k: number, lv: number, chained = false): [Token[], string] {
  const c = (i: number) => C[(i + k) % 5];
  const b = BR[lv % 3];
  const out: Token[] = [];
  if (chained) out.push(['.', DOT], [q[0], c(0)]);
  else {
    out.push([q[0], c(0)]);
    if (q[1]) out.push(['.', DOT], [q[1], c(1)]);
  }
  out.push(['(', b]);
  pairs(q.slice(chained ? 1 : 2)).forEach((t, i) => {
    if (i) out.push(['.', DOT]);
    out.push([t, c(i + 2)]);
  });
  return [out, b];
}

export function writeCode(title: string, src: { t: number | null; text: string }[]): { name: string; rows: CodeRow[] } {
  const name = nameOf(title);
  const lines = src.filter((l): l is Line => l.t != null && !!l.text.trim());
  const parts = split(lines);
  if (!parts.length) return { name, rows: [] };
  const rows: (CodeRow & { closes: boolean })[] = [];
  const row = (lv: number, tokens: Token[], line?: { t: number; end: number }, closes = false) =>
    rows.push({ lv, tokens, sung: !!line, t: line?.t ?? 0, d: line ? line.end - line.t : 0, w: tokens.reduce((a, x) => a + cells(x[0]), 0), top: 0, closes });
  const end = (b: string): Token[] => [[')', b], [';', DOT]];
  const n = { verse: 0, chorus: 0 };
  let k = 0;

  row(0, [['export async function ', KEY], [name, C[1]], ['()', BR[0]], [' {', BR[0]]]);
  parts.forEach((p) => {
    const top = rows.length;
    const ls = p.lines;
    row(1, [['function ', KEY], [`${p.name}${++n[p.name]}`, C[1]], ['()', BR[1]], [' {', BR[1]]]);
    if (ls.length > 1 && ls[0].words.length > 2 && IF.test(ls[0].words[0])) {
      const q = ls[0].words;
      const rest: Token[] = q.length > 3 ? [['.', DOT], [camel(q.slice(3)), C[(k + 1) % 5]]] : [];
      // the sung word itself is the keyword when it is "if"; any other language keeps its own word
      row(2, [[q[0] === 'nếu' ? 'if ' : `${q[0]} `, KEY], ['(', BR[2]], [camel(q.slice(1, 3)), C[k % 5]], ...rest, [')', BR[2]], [' {', BR[2]]], ls[0]);
      k++;
      ls.slice(1).forEach((l, i, a) => {
        const [t, b] = call(l.words, k++, 0);
        row(3, [...(i === a.length - 1 && a.length > 1 ? ([['return ', KEY]] as Token[]) : []), ...t, ...end(b)], l);
      });
      row(2, [['}', BR[2]]], undefined, true);
    } else {
      for (let i = 0; i < ls.length; i += 4) {
        const g = ls.slice(i, i + 4);

        let [t, b] = call(g[0].words, k++, 2);
        const block = g.length > 2;
        row(2, block ? [...t, [g[0].words.length > 2 ? ', ' : '', DOT], ['() => ', KEY], ['{', BR[0]]] : [...t, ...end(b)], g[0]);
        if (block) {
          [t, b] = call(g[1].words, k++, 1);
          row(3, [...t, [')', b]], g[1]);
          [t, b] = call(g[2].words, k++, 2, true);
          row(4, [...t, ...end(b)], g[2]);
          row(2, [['}', BR[0]], [')', BR[2]], [';', DOT]], undefined, true);
        } else if (g[1]) {
          [t, b] = call(g[1].words, k++, 2);
          row(2, [...t, ...end(b)], g[1]);
        }
        if (g[3]) {
          [t, b] = call(g[3].words, k++, 2);
          row(2, [...t, ...end(b)], g[3]);
        }
      }
    }
    row(1, [['}', BR[1]]], undefined, true);
    for (let i = top; i < rows.length; i++) rows[i].top = top;
  });
  row(0, [['}', BR[0]]], undefined, true);
  rows[rows.length - 1].top = rows[rows.length - 2].top;
  rows[0].top = 0;
  if (rows[1]) for (let i = 1; i < rows.length && rows[i].top === 1; i++) rows[i].top = 0; // the first part is seen with the line above it
  time(rows);
  return { name, rows: rows.map(({ closes: _, ...r }) => r) };
}

// A song without timed lyrics: what the app knows about it, typed as the player opens
export function writeInfo(x: { title: string; artist: string; album?: string; duration: number }, note: string): CodeRow[] {
  const rows: CodeRow[] = [];
  let t = 0.2;
  const row = (lv: number, tokens: Token[]) => {
    const w = tokens.reduce((a, k) => a + cells(k[0]), 0);
    const d = Math.min(0.5, 0.02 * w + 0.06);
    rows.push({ lv, tokens, sung: false, t, d, w, top: 0 });
    t += d + 0.08;
  };
  const cut = (s: string) => (Array.from(s).length > 24 ? `${Array.from(s).slice(0, 23).join('')}…` : s).replace(/'/g, '’');
  const field = (k: string, v: string, c: string) => row(1, [[k, C[1]], [': ', DOT], [v, c], [',', DOT]]);
  row(0, [['const ', KEY], ['song', C[4]], [' = ', DOT], ['{', BR[0]]]);
  field('title', `'${cut(x.title)}'`, C[0]);
  field('artist', `'${cut(x.artist)}'`, C[0]);
  if (x.album) field('album', `'${cut(x.album)}'`, C[0]);
  if (x.duration > 0) field('duration', String(Math.round(x.duration)), C[2]);
  row(0, [['}', BR[0]], [';', DOT]]);
  row(0, [[' ', DOT]]);
  row(0, [['export function ', KEY], [nameOf(x.title), C[1]], ['()', BR[0]], [' {', BR[0]]]);
  row(1, [[`// ${note}`, '#7C8296']]);
  row(1, [['while ', KEY], ['(', BR[1]], ['song', C[4]], ['.', DOT], ['isPlaying', C[3]], [')', BR[1]], [' {', BR[1]]]);
  row(2, [['listen', C[1]], ['(', BR[2]], ['song', C[4]], [')', BR[2]], [';', DOT]]);
  row(1, [['}', BR[1]]]);
  row(0, [['}', BR[0]]]);
  return rows;
}
// the part a row belongs to, as the path above the code shows it: verse1()
export function partAt(rows: CodeRow[], i: number): string {
  for (let j = Math.min(i, rows.length - 1); j >= 0; j--) if (rows[j].lv === 1 && rows[j].tokens[0][0] === 'function ') return `${rows[j].tokens[1][0]}()`;
  return '';
}

// The brackets have no time of their own: they are typed in the pause between two sung lines, the closing ones right
// after the line before, the opening ones right before the next. In a short pause they share what there is
function time(rows: (CodeRow & { closes: boolean })[]) {
  let i = 0;
  while (i < rows.length) {
    if (rows[i].sung) {
      i++;
      continue;
    }
    let j = i;
    while (j < rows.length && !rows[j].sung) j++;
    const from = i ? rows[i - 1].t + rows[i - 1].d : 0;
    const to = rows[j]?.t ?? from + 60;
    const room = Math.max(0, to - from);
    const each = Math.min(0.45, room / (j - i + 1));
    const closing = i ? rows.slice(i, j).filter((r) => r.closes).length : j - i; // the first two lines of all: typed as the song starts
    for (let m = i; m < j; m++) {
      const a = m - i;
      rows[m].t = a < closing ? from + each * (a + 0.4) : to - each * (j - m);
      rows[m].d = Math.max(0.001, Math.min(each * 0.85, 0.02 * rows[m].w + 0.06));
    }
    i = j;
  }
}
// ---- end
