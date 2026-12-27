// Puts the link code into the app: app/src/main/assets/js. Run by the build on GitHub before Gradle.
import { copyFileSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { createRequire } from 'node:module';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import ts from 'typescript';

const here = dirname(fileURLToPath(import.meta.url));
const out = process.argv[2] ?? join(here, '../app/src/main/assets/js');
const lib = join(here, 'node_modules/youtubei.js');
const { version } = createRequire(import.meta.url)(join(lib, 'package.json'));
if (!readFileSync(join(here, 'src/host.js'), 'utf8').includes(`LIBRARY = '${version}'`)) throw new Error(`host.js LIBRARY is not ${version}: ready-made players would not be found`);
mkdirSync(out, { recursive: true });
copyFileSync(join(lib, 'bundle/react-native.js'), join(out, 'youtubei.js'));
for (const f of ['host.js', 'main.js']) copyFileSync(join(here, 'src', f), join(out, f));
for (const f of ['music', 'lyrics', 'spotify', 'soundcloud']) {
  const { outputText } = ts.transpileModule(readFileSync(join(here, `src/${f}.ts`), 'utf8'), { compilerOptions: { module: ts.ModuleKind.ESNext, target: ts.ScriptTarget.ES2022 } });
  writeFileSync(join(out, `${f}.js`), outputText);
}
console.log(`link code written to ${out} (youtubei.js ${version})`);
