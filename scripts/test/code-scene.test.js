// node --test scripts/test/code-scene.test.js · the wave and the galaxy of the Code player follow the song's time
const test = require('node:test');
const assert = require('node:assert');
const fs = require('fs');
const path = require('path');
const ts = require('typescript');
const src = fs.readFileSync(path.join(__dirname, '../../src/components/codePlayer/sceneMath.ts'), 'utf8');
const mod = { exports: {} };
new Function('module', 'exports', ts.transpileModule(src, { compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022 } }).outputText)(mod, mod.exports);
const { waves, sinceHit, shake, fade, waveUniforms, galaxyUniforms } = mod.exports;
const shaders = fs.readFileSync(path.join(__dirname, '../../src/components/codePlayer/sceneShaders.ts'), 'utf8');
// how many numbers a shader expects
const floats = (name) => [...shaders.split(`const ${name} = \``)[1].split('half4 main')[0].matchAll(/uniform float(\d?) /g)].reduce((a, m) => a + Number(m[1] || 1), 0);
const at = (t, len) => ({ t, len, now: t + 30, cols: 50, rows: 45, line: 14, ax: 0.4, still: false });

test('every pause ends with a crash and time for the water to run off', () => {
  for (let len = 2.9; len < 90; len += 0.7) {
    assert.ok(waves(len) >= 1);
    const after = sinceHit(len - 1e-6, len);
    assert.ok(after > (len > 4.5 ? 1.2 : 0.6) && after < 4.2, `${len}: ${after}`);
    assert.ok(fade(0, len) === 0 && fade(len, len) === 0);
  }
});
test('the numbers fit the shaders and are always finite', () => {
  for (const len of [3, 10, 226])
    for (let t = 0; t <= len; t += len / 97) {
      const w = waveUniforms(at(t, len)), g = galaxyUniforms(at(t, len));
      assert.equal(w.length, floats('WAVE_SRC'));
      assert.equal(g.length, floats('GALAXY_SRC'));
      assert.ok([...w, ...g, shake(t, len)].every(Number.isFinite));
    }
});
