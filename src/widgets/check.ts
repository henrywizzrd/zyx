// iPhone: is the widget part still in this copy of the app, and can iOS accept it? The app that signs ZYX (ESign, SideStore …)
// may drop it, give it a name that does not belong to the app, or use a certificate made for one app only. The phone shows
// no error for any of these, the widgets are just missing, so the log says what is there.
import { log } from '../data/applog';

const WHERE = 'src/widgets/check.ts (checkSigning)';
const read = (bytes: Uint8Array) => {
  let s = '';
  for (let i = 0; i < bytes.length; i += 4096) s += String.fromCharCode(...bytes.subarray(i, i + 4096));
  return s;
};

export type Signed = { appId: string; parts: string[]; widgetId: string; widgetSigned: boolean; profile: { id: string; groups: string[] } | null };

// What is wrong, in words; '' = nothing found
export function verdict(s: Signed): string {
  if (!s.parts.some((p) => p.startsWith('ExpoWidgetsTarget'))) return 'the signing app removed the widgets from this copy';
  if (s.widgetId && !s.widgetId.startsWith(`${s.appId}.`)) return 'the widgets kept an id that does not belong to this app';
  if (s.profile && !s.profile.groups.length) return 'the certificate has no app group, the widgets cannot get the song';
  if (!s.widgetSigned) return 'the widgets are there but were not signed';
  // some phones run widgets with such a certificate all the same, so this is only a guess
  if (s.profile && !s.profile.id.endsWith('*')) return 'maybe the certificate: it is made for one app id, and the widgets have one of their own';
  return '';
}

// The profile is a signed file with a plain XML list inside. The team id in front of the app id is left out of the log
export function parseProfile(raw: string): Signed['profile'] {
  const xml = raw.slice(Math.max(0, raw.indexOf('<?xml')), raw.indexOf('</plist>'));
  const ent = xml.slice(xml.indexOf('<key>Entitlements</key>'));
  if (!xml || !ent) return null;
  const id = ent.match(/<key>application-identifier<\/key>\s*<string>([^<]*)</)?.[1] ?? '';
  const list = ent.match(/<key>com\.apple\.security\.application-groups<\/key>\s*<array>([\s\S]*?)<\/array>/)?.[1] ?? '';
  return { id: id.replace(/^[A-Z0-9]{10}\./, ''), groups: [...list.matchAll(/<string>([^<]*)</g)].map((m) => m[1]) };
}

export function checkSigning() {
  try {
    const { Directory, File, Paths } = require('expo-file-system') as typeof import('expo-file-system');
    const A = require('expo-application') as typeof import('expo-application');
    const dir = new Directory(Paths.bundle, 'PlugIns');
    const parts = dir.exists ? dir.list().map((f) => f.name) : [];
    const own = new File(Paths.bundle, 'embedded.mobileprovision');
    const info = new File(Paths.bundle, 'PlugIns', 'ExpoWidgetsTarget.appex', 'Info.plist');
    const s: Signed = {
      appId: A.applicationId ?? '',
      parts,
      widgetId: info.exists ? read(info.bytesSync()).match(/[\w.-]+\.ExpoWidgetsTarget/)?.[0] ?? '' : '',
      widgetSigned: new File(Paths.bundle, 'PlugIns', 'ExpoWidgetsTarget.appex', '_CodeSignature', 'CodeResources').exists,
      profile: own.exists ? parseProfile(read(own.bytesSync())) : null,
    };
    log('ui', `Widgets check: ${verdict(s) || 'nothing wrong found'} · app ${s.appId} · widget ${s.widgetId || '-'} · PlugIns [${parts.join(', ')}] · profile ${s.profile ? `${s.profile.id}, groups [${s.profile.groups.join(', ')}]` : 'none'} · ${WHERE}`);
  } catch (e) {
    log('ui', `Widgets check failed: ${e instanceof Error ? e.message : String(e)} · ${WHERE}`);
  }
}
