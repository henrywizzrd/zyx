// node --test scripts/test/lyric-time.test.js · when lines and words of a lyric are sung
const test = require('node:test');
const assert = require('node:assert');
const fs = require('fs');
const path = require('path');
const ts = require('typescript');
const src = fs.readFileSync(path.join(__dirname, '../../src/music/lyricTime.ts'), 'utf8');
const mod = { exports: {} };
new Function('module', 'exports', ts.transpileModule(src, { compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022 } }).outputText)(mod, mod.exports);
const L = mod.exports;
const found = { synced: true, source: 'X', lines: [{ t: 10, text: 'one two three four' }, { t: 12, text: 'five six seven eight' }, { t: 14, text: 'one two three four' }, { t: 16, text: 'a long beautiful evening' }, { t: 40, text: 'again' }] };

test('syllables', () => {
  assert.deepEqual(['đường', 'mưa', 'beautiful', 'love', 'wanted', 'tonight', '夜空', 'oh!'].map(L.syllables), [1, 1, 3, 1, 2, 2, 2, 1]);
});
test('words go up in order, inside their line, and stop at a rest', () => {
  const l = L.withWords(found.lines);
  l.forEach((x, i) => {
    assert.equal(x.w.length, x.text.split(' ').length);
    x.w.forEach((v, k) => assert.ok(v >= x.t && (k === 0 || v > x.w[k - 1])));
    if (l[i + 1]) assert.ok(x.end <= l[i + 1].t);
  });
  assert.ok(l[3].end < 21); // 24 s to the next line: not stretched over them
});
test('the shift and the mode', () => {
  const a = L.applyEdit(found, { off: -0.6, mode: 'line' });
  assert.equal(a.lines[0].t, 9.4);
  assert.equal(a.lines[0].w[0], 9.4);
  assert.deepEqual(L.sungAt(a.lines, 9.5, a.mode), { i: 0, n: 4 });
  assert.equal(L.sungAt(L.applyEdit(found, null).lines, 10.01).n, 1);
  assert.equal(found.lines[0].t, 10);
});
test('own lines win over what was found, also when nothing was', () => {
  const e = { lines: [{ t: 1, end: 2, w: [1, 1.5], text: 'my words' }] };
  assert.equal(L.applyEdit(null, e).lines[0].text, 'my words');
  assert.equal(L.applyEdit(found, e).mine, true);
  assert.equal(L.applyEdit(null, null), null);
});
test('words borrowed from another recording keep the line where it is', () => {
  const { lines, hits } = L.borrowWords(found.lines, [{ t: 110, w: [110, 110.2, 110.9, 111.5], end: 111.8, text: 'One, two three four' }, { t: 113, w: [113, 113.5], end: 114, text: 'something else' }]);
  assert.equal(hits, 1);
  assert.deepEqual(lines[0].w, [10, 10.2, 10.9, 11.5]);
  assert.equal(lines[1].real, undefined);
});
test('editing', () => {
  const e = L.toEdit(found, 60);
  assert.equal(e.length, 5);
  const [a, b] = L.splitLine(e[0], e[0].w[2] - 0.01);
  assert.equal(a.text + '|' + b.text, 'one two|three four');
  const m = L.moved(e[0], 20, 24);
  assert.equal(m.w[0], 20);
  assert.ok(m.w[3] < 24);
  assert.deepEqual(L.retext(e[0], 'uno dos tres cuatro').w, e[0].w);
  assert.equal(L.retext(e[0], 'uno dos').w.length, 2);
  const p = L.toEdit({ synced: false, lines: [{ t: null, text: 'aa bb' }, { t: null, text: '' }, { t: null, text: 'cc' }] }, 100);
  assert.ok(p.length === 2 && p[0].end <= p[1].t && p[1].end <= 100);
});
