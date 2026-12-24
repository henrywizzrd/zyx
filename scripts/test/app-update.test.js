// node --test scripts/test/app-update.test.js · the parts of the update check that need no phone
const test = require('node:test');
const assert = require('node:assert');
const fs = require('fs');
const path = require('path');
const ts = require('typescript');
const { source } = require('../ci/app-source.js');

// Only the pure half of the file, compiled on the fly
const src = fs.readFileSync(path.join(__dirname, '../../src/data/appUpdate.ts'), 'utf8');
const pure = src.slice(src.indexOf('const REPO'), src.indexOf('// ---- this app'));
const mod = { exports: {} };
new Function('module', 'exports', ts.transpileModule(pure, { compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022 } }).outputText)(mod, mod.exports);
const { newer, parseRelease, releaseNotes } = mod.exports;

const asset = (name, size, base = 'https://github.com/henrywizzrd/zyx/releases/download/v1.5.1/') => ({ name, size, browser_download_url: base + name });
const rel = { tag_name: 'v1.5.1', published_at: '2026-12-30T00:00:00Z', body: '', assets: [asset('Zyx-32bit.apk', 55), asset('Zyx.apk', 58), asset('Zyx-unsigned.ipa', 47)] };

test('versions compare by number, not by letter', () => {
  assert.ok(newer('1.5.1', '1.5.0'));
  assert.ok(newer('1.10.0', '1.9.9'));
  assert.ok(newer('v2.0', '1.9.9'));
  assert.ok(!newer('1.5.0', '1.5.0'));
  assert.ok(!newer('1.5', '1.5.0'));
  assert.ok(!newer('1.4.9', '1.5.0'));
});
test('a release is read with the right file for each phone', () => {
  const r = parseRelease(rel);
  assert.equal(r.version, '1.5.1');
  assert.equal(r.apk.name, 'Zyx.apk');
  assert.equal(r.apk32.name, 'Zyx-32bit.apk');
  assert.equal(r.ipa.name, 'Zyx-unsigned.ipa');
});
test('files from anywhere else are never used', () => {
  const r = parseRelease({ ...rel, assets: [asset('Zyx.apk', 58, 'https://example.com/henrywizzrd/zyx/releases/download/')] });
  assert.equal(r.apk, undefined);
});
test('drafts, pre-releases, odd tags and error answers are ignored', () => {
  for (const j of [{ ...rel, draft: true }, { ...rel, prerelease: true }, { ...rel, tag_name: 'lab-12' }, { message: 'rate limit' }, null]) assert.equal(parseRelease(j), null);
});
test('notes: the hidden block wins, else the first points without Markdown', () => {
  assert.deepEqual(releaseNotes('hi\n<!-- app-notes\nen: One\nvi: Mot\nen: Two\n-->'), { en: ['One', 'Two'], vi: ['Mot'] });
  assert.deepEqual(releaseNotes('# T\n- **Bold.** and more\n* b [link](https://x.y)\n- c\n- d').en, ['Bold', 'b link', 'c']);
  assert.deepEqual(releaseNotes('').en, []);
});
test('the iPhone source keeps older versions and has no doubles', () => {
  const a = source({ ...rel, tag_name: 'v1.5.0' }, null);
  const b = source(rel, a);
  assert.deepEqual(source(rel, b).apps[0].versions.map((v) => v.version), ['1.5.1', '1.5.0']);
  assert.equal(b.apps[0].size, 47);
  assert.throws(() => source({ ...rel, assets: [] }, b));
});
