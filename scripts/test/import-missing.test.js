// node --test scripts/test/import-missing.test.js · where a song found by hand goes back to
const test = require('node:test');
const assert = require('node:assert');
const fs = require('fs');
const path = require('path');
const ts = require('typescript');

const src = fs.readFileSync(path.join(__dirname, '../../src/data/importMissing.ts'), 'utf8');
const pure = src.slice(src.indexOf('// ---- pure'), src.indexOf('// ---- kept on the phone'));
const mod = { exports: {} };
new Function('module', 'exports', ts.transpileModule(pure, { compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022 } }).outputText)(mod, mod.exports);
const { missingOf, placeFor, afterFound } = mod.exports;

const want = (n) => Array.from({ length: n }, (_, i) => ({ title: `T${i}`, artists: [], duration: 0 }));
const has = (...ids) => ids.map((id) => (id ? { id } : null));
// add the found songs in the given order of their old places; returns the playlist
function fill(got, order, change = (x) => x) {
  let songs = missingOf(want(got.length), got);
  let ids = change(got.filter(Boolean).map((g) => g.id));
  for (const at of order) {
    const m = songs.find((x) => x.at === at);
    ids.splice(placeFor(ids, m, songs), 0, `n${at}`);
    songs = afterFound(songs, m, `n${at}`);
  }
  assert.equal(songs.length, got.filter((g) => !g).length - order.length);
  return ids.join(' ');
}

test('every order of finding gives the original order', () => {
  const got = has(null, 'a', null, null, 'b', null);
  const perms = (a) => (a.length < 2 ? [a] : a.flatMap((x, i) => perms([...a.slice(0, i), ...a.slice(i + 1)]).map((p) => [x, ...p])));
  for (const o of perms([0, 2, 3, 5])) assert.equal(fill(got, o), 'n0 a n2 n3 b n5', o.join());
});
test('nothing found at all, then all by hand', () => {
  assert.equal(fill(has(null, null, null), [2, 0, 1]), 'n0 n1 n2');
});
test('a list with the same song twice uses the nearer one', () => {
  assert.equal(fill(has('a', 'b', 'a', null, 'c'), [3]), 'a b a n3 c');
  assert.equal(fill(has('a', null, 'b', 'a', 'c'), [1]), 'a n1 b a c');
});
test('the user moved or removed songs since', () => {
  assert.equal(fill(has('a', 'b', null, 'c'), [2], () => ['c', 'b', 'a']), 'c b n2 a');
  assert.equal(fill(has('a', 'b', null, 'c'), [2], () => ['a', 'c']), 'a c n2');
  assert.equal(fill(has('a', 'b', null, 'c'), [2], () => []), 'n2');
});
