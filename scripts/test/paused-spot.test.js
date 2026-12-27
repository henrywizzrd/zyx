// node --test scripts/test/paused-spot.test.js · a new song always starts at its beginning (replays of real logs, v1.5.0)
const test = require('node:test');
const assert = require('node:assert');
const fs = require('fs');
const path = require('path');
const ts = require('typescript');
const src = fs.readFileSync(path.join(__dirname, '../../src/player/pausedSpot.ts'), 'utf8');
const mod = { exports: {} };
new Function('module', 'exports', ts.transpileModule(src, { compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022 } }).outputText)(mod, mod.exports);
const { fresh, follow } = mod.exports;
const st = (playing, currentTime, duration, isLoaded = true) => ({ playing, isLoaded, currentTime, duration });
// [playing, second, length, loaded, ms since the song was chosen, loading]
function run(memo, prev, steps, qid = 'new') {
  const jumps = [];
  for (const [p, t, d, l, since, loading] of steps) {
    const s = st(p, t, d, l);
    const r = follow(memo, prev, s, { qid, loading: !!loading, sinceLoad: since });
    memo = r.memo;
    prev = s;
    if (r.back != null) jumps.push(r.back);
  }
  return { jumps, memo, prev };
}
const old = { playing: true };

test('slow link, another song of nearly the same length (log 36297: jumped to 25.3)', () => {
  const r = run(fresh(), old, [[true, 25, 176.6, true, 3400, true], [false, 25.3, 176.6, true, 3905], [false, 0, 0, false, 4190], [true, 0, 177.5, true, 5990]]);
  assert.deepEqual(r.jumps, []);
});
test('the same song tapped again (log 36609: jumped to 41.6)', () => {
  const r = run(fresh(), old, [[true, 41.4, 180.4, true, 860, true], [false, 41.6, 180.4, true, 2667], [false, 0, 0, false, 2915], [true, 0.4, 180.4, true, 3060]]);
  assert.deepEqual(r.jumps, []);
});
test('late reports of the old song that still say "playing" change nothing', () => {
  const r = run(fresh(), old, [[true, 41.5, 180.4, true, 2600], [false, 41.6, 180.4, true, 2667], [false, 0, 0, false, 2915], [true, 0.4, 180.4, true, 3060]]);
  assert.deepEqual(r.jumps, []);
});
test('a real pause still goes back when the song starts again from 0', () => {
  const r = run(fresh(), null, [[false, 0, 0, false, 300], [true, 0, 200, true, 500], [true, 9.5, 200, true, 10000], [false, 9.7, 200, true, 10200], [true, 0, 200, true, 60000]]);
  assert.deepEqual(r.jumps, [9.7]);
});
test('a pause that goes on where it was does nothing', () => {
  const r = run(fresh(), null, [[true, 0, 200, true, 500], [false, 30, 200, true, 31000], [true, 30, 200, true, 40000]]);
  assert.deepEqual(r.jumps, []);
});
