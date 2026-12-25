// node --test scripts/test/code-player.test.js · a song written as code keeps every word and types in time
const test = require('node:test');
const assert = require('node:assert');
const fs = require('fs');
const path = require('path');
const ts = require('typescript');

const src = fs.readFileSync(path.join(__dirname, '../../src/components/codePlayer/write.ts'), 'utf8');
const mod = { exports: {} };
new Function('module', 'exports', ts.transpileModule(src, { compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022 } }).outputText)(mod, mod.exports);
const { writeCode, writeInfo, partAt, nameOf, wordsOf } = mod.exports;
const show = (rows) => rows.map((r) => '  '.repeat(r.lv) + r.tokens.map((t) => t[0]).join('')).join('\n');
const song = (list, step = 3, at = 8) => list.map((text, i) => (text === '' ? null : { t: at + i * step, text })).filter(Boolean);
const VERSE = ['đèn phố còn sáng ngoài hiên', 'em xếp cơn mưa thành thuyền', 'gửi về phía cuối con đường', 'nơi anh từng đứng một mình'];
const HOOK = ['nếu đêm nay gió đổi chiều', 'xin đừng tắt đèn vội nhé', 'để thuyền còn biết lối về'];

test('the approved shape', () => {
  const { rows } = writeCode('Cửa sổ giấy (Live)', song([...VERSE, '', '', '', ...HOOK]));
  assert.equal(show(rows), `export async function cuaSoGiay() {
  function verse1() {
    đèn.phố(cònSáng.ngoàiHiên, () => {
      em.xếp(cơnMưa.thànhThuyền)
        .gửi(vềPhía.cuốiCon.đường);
    });
    nơi.anh(từngĐứng.mộtMình);
  }
  function verse2() {
    if (đêmNay.gióĐổiChiều) {
      xin.đừng(tắtĐèn.vộiNhé);
      return để.thuyền(cònBiết.lốiVề);
    }
  }
}`);
});

test('lines that come back are a chorus', () => {
  const { rows } = writeCode('X', song([...VERSE, ...HOOK, 'xa nhau một mùa đông dài', 'a b c', 'd e f', 'g h i', ...HOOK]));
  assert.match(show(rows), /function chorus1\(\)/);
  assert.match(show(rows), /function chorus2\(\)/);
});

test('every row is typed in order, inside its time, and every word is there', () => {
  for (const step of [0.4, 1.1, 3, 14])
    for (const len of [1, 2, 3, 5, 9, 23]) {
      const list = Array.from({ length: len }, (_, i) => ['Oh!', "Don't (stop) me-now, baby", '…', '君の名は', 'one two three four five six seven eight nine ten eleven twelve'][i % 5] + (i % 5 === 2 ? '' : ` w${i}`));
      const { rows } = writeCode('24/7', song(list, step, 0));
      rows.forEach((r, i) => {
        assert.ok(r.d > 0 && Number.isFinite(r.t), `row ${i}`);
        assert.ok(r.top <= i);
        const next = rows[i + 1];
        if (next) assert.ok(r.t <= next.t + 1e-6, `order ${step} ${len} ${i}: ${r.t} ${next.t}`);
      });
      const flat = show(rows).toLowerCase().replace(/[^\p{L}\p{N}'’]/gu, '');
      for (const l of list) assert.ok(flat.includes(wordsOf(l).join('')) || wordsOf(l).every((w) => flat.includes(w)), l);
      const open = (show(rows).match(/[({]/g) ?? []).length, close = (show(rows).match(/[)}]/g) ?? []).length;
      assert.equal(open, close);
    }
});

test('names and empty songs', () => {
  assert.equal(nameOf('Đi Về Nhà - Đen x JustaTee'), 'diVeNha');
  assert.equal(nameOf('24K Magic'), '_24kMagic');
  assert.equal(nameOf('!!!'), 'song');
  assert.equal(writeCode('a', []).rows.length, 0);
});

test('a song without timed lyrics shows what is known about it', () => {
  const rows = writeInfo({ title: "Don't Stop", artist: 'A', duration: 0 });
  assert.match(show(rows), /title: 'Don’t Stop',\n  artist: 'A',\n};/);
  assert.ok(!/duration|album/.test(show(rows)));
  rows.forEach((r, i) => assert.ok(r.d > 0 && (!i || r.t > rows[i - 1].t)));
  assert.equal(partAt(rows, 9), '');
  const sung = writeCode('x', song([...VERSE])).rows;
  assert.equal(partAt(sung, 0), '');
  assert.equal(partAt(sung, 4), 'verse1()');
});

test('music: notes over a long pause, brackets only right before the next line', () => {
  const list = [...song(VERSE, 3, 9), { t: 33, text: 'một câu nữa' }];
  const { rows } = writeCode('x', list, 60);
  const fly = rows.filter((r) => r.fly);
  assert.equal(fly.length, 3); // before the first line, in the middle, after the last one
  assert.equal(fly[0], rows[0]);
  fly.forEach((r) => assert.ok(r.fly[0] < r.fly[1] && r.fly[1] < rows[rows.indexOf(r) + 1].t));
  const next = rows.findIndex((r) => r.sung && r.t === 33);
  assert.ok(rows[next - 1].t > 31 && rows[next - 2].t > 31);
  assert.ok(rows.at(-1).t > 58 && rows.at(-1).t < 60);
  const info = writeInfo({ title: 'a', artist: 'b', duration: 200 });
  assert.ok(info.at(-3).fly[1] > 190);
  assert.equal(writeCode('x', song(VERSE, 3, 1), 0).rows.filter((r) => r.fly).length, 0);
});
