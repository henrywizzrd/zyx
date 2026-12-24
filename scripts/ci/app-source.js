// Writes apps.json: the source that ESign, SideStore and AltStore read to offer the newest ZYX on an iPhone.
//   RELEASE_JSON=release.json node scripts/ci/app-source.js     (release.json: one release, as the GitHub API returns it)
// The address of apps.json is in people's phones (src/data/appUpdate.ts, SOURCE_URL): do not move or rename it.
const fs = require('fs');
const path = require('path');

const REPO = 'henrywizzrd/zyx';
const ICON = `https://raw.githubusercontent.com/${REPO}/main/assets/icon.png`;
const OUT = path.join(__dirname, '../../apps.json');

function entry(rel) {
  const version = String(rel.tag_name || '').replace(/^v/i, '');
  if (!/^\d+\.\d+(\.\d+)?$/.test(version)) throw new Error(`not a version: ${rel.tag_name}`);
  if (rel.draft || rel.prerelease) throw new Error('drafts and pre-releases do not go into the source');
  const ipa = (rel.assets || []).find((a) => /\.ipa$/i.test(a.name));
  if (!ipa) throw new Error('the release has no .ipa');
  const own = /<!--\s*app-notes\s*([\s\S]*?)-->/i.exec(rel.body || '');
  const lines = own ? own[1].split('\n').map((l) => l.trim()).filter((l) => /^en:/i.test(l)).map((l) => l.slice(3).trim()).filter(Boolean) : [];
  return {
    version,
    date: rel.published_at,
    localizedDescription: lines.join('\n') || `ZYX ${version}`,
    downloadURL: ipa.browser_download_url,
    size: ipa.size,
    minOSVersion: '16.4',
  };
}

function source(rel, old) {
  const v = entry(rel);
  const before = (old && old.apps && old.apps[0] && old.apps[0].versions) || [];
  const versions = [v, ...before.filter((x) => x.version !== v.version)].slice(0, 5);
  return {
    name: 'ZYX',
    identifier: 'com.henrywizzrd.zyx.source',
    sourceURL: `https://raw.githubusercontent.com/${REPO}/main/apps.json`,
    iconURL: ICON,
    website: `https://github.com/${REPO}`,
    apps: [
      {
        name: 'ZYX',
        bundleIdentifier: 'com.henrywizzrd.zyx',
        developerName: 'Henry Wizzrd',
        subtitle: 'Free music app',
        localizedDescription: 'Free music app for iPhone and Android.',
        iconURL: ICON,
        // ESign reads the newest version from here, SideStore and AltStore from the list
        version: v.version,
        versionDate: v.date,
        versionDescription: v.localizedDescription,
        downloadURL: v.downloadURL,
        size: v.size,
        versions,
      },
    ],
    news: [],
  };
}

module.exports = { source };

if (require.main === module) {
  const rel = JSON.parse(fs.readFileSync(process.env.RELEASE_JSON, 'utf8'));
  const old = fs.existsSync(OUT) ? JSON.parse(fs.readFileSync(OUT, 'utf8')) : null;
  fs.writeFileSync(OUT, `${JSON.stringify(source(rel, old), null, 2)}\n`);
  console.log(`apps.json: ZYX ${rel.tag_name}`);
}
