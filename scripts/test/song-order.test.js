// node --test scripts/test/song-order.test.js · the sort menu of a playlist
const test = require('node:test');
const assert = require('node:assert');
const fs = require('fs');
const path = require('path');
const ts = require('typescript');
const src = fs.readFileSync(path.join(__dirname, '../../src/data/songOrder.ts'), 'utf8');
const mod = { exports: {} };
new Function('module', 'exports', ts.transpileModule(src, { compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022 } }).outputText)(mod, mod.exports);
const { sortSongs } = mod.exports;
const names = (l) => l.map((x) => x.title).join('');
// moved by hand: C was added last and dragged to the top; A and B came in together
const list = [{ title: 'C', addedAt: 9 }, { title: 'A', addedAt: 5 }, { title: 'B', addedAt: 5 }, { title: 'D', addedAt: 7 }];

test('a playlist', () => {
  assert.equal(names(sortSongs(list, 'own')), 'CABD');
  assert.equal(names(sortSongs(list, 'new')), 'CDBA');
  assert.equal(names(sortSongs(list, 'old')), 'ABDC');
  assert.equal(names(sortSongs(list, 'az')), 'ABCD');
  assert.equal(names(list), 'CABD'); // the list itself is untouched
});
test('a list that keeps the newest on top itself', () => {
  assert.equal(names(sortSongs(list, 'new', true)), 'CABD');
  assert.equal(names(sortSongs(list, 'old', true)), 'DBAC');
});
