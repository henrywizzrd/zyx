// New versions from GitHub (25/12, Tyson). The app asks GitHub once a day which release is the latest; on Android it
// downloads the APK and hands it to the system installer, on iPhone it opens the app that signed ZYX (ESign, SideStore,
// AltStore) or the release page. Nothing about the user is sent: it is a plain read of a public page.
// The files stay on GitHub, so this costs nothing on ZYX's own server or on Expo.
//   parts drawn: components/UpdatePopup.tsx, screens/UpdatesScreen.tsx · the iPhone source: apps.json (scripts/ci/app-source.js)
import { useSyncExternalStore } from 'react';
import { Linking, Platform } from 'react-native';
import { requireOptionalNativeModule } from 'expo-modules-core';
import { log } from './applog';
import { kvGet, kvSet } from './db';

const REPO = 'henrywizzrd/zyx';
export const RELEASES_URL = `https://github.com/${REPO}/releases/latest`;
// The link ESign users keep in their source list: never change it, or they have to add the source again
export const SOURCE_URL = `https://raw.githubusercontent.com/${REPO}/main/apps.json`;
const FILES = `https://github.com/${REPO}/releases/download/`;

const KEY = 'zyx.update';
const DAY = 24 * 3600_000;
const REMIND = 3 * DAY; // "Later" keeps the popup away this long for the same version

export type Asset = { name: string; url: string; size: number };
export type Release = { version: string; page: string; notes: { vi: string[]; en: string[] }; apk?: Asset; apk32?: Asset; ipa?: Asset };
export type Installer = 'esign' | 'sidestore' | 'altstore' | 'other';
export const INSTALLERS: Installer[] = ['esign', 'sidestore', 'altstore', 'other'];
type Saved = { latest: Release | null; checkedAt: number; laterV?: string; laterAt?: number; installer?: Installer; sourceAdded?: boolean };
export type Job = { phase: 'idle' | 'downloading' | 'ready' | 'failed'; got: number; total: number; version: string };

// ---- pure parts (scripts/test/app-update.test.js)
export function newer(a: string, b: string): boolean {
  const n = (v: string) => v.replace(/^v/i, '').split(/[.-]/).map((x) => parseInt(x, 10) || 0);
  const x = n(a);
  const y = n(b);
  for (let i = 0; i < Math.max(x.length, y.length); i++) if ((x[i] ?? 0) !== (y[i] ?? 0)) return (x[i] ?? 0) > (y[i] ?? 0);
  return false;
}

// What the popup says is new. A release can say it itself in a comment GitHub does not show:
//   <!-- app-notes
//   en: Updates now arrive inside the app
//   vi: Cập nhật ngay trong app
//   -->
// Without one, the first three points of the release text are used, freed of their Markdown
export function releaseNotes(body: string): { vi: string[]; en: string[] } {
  const own = /<!--\s*app-notes\s*([\s\S]*?)-->/i.exec(body)?.[1];
  if (own) {
    const of = (l: string) => own.split('\n').map((x) => x.trim()).filter((x) => x.toLowerCase().startsWith(`${l}:`)).map((x) => x.slice(3).trim()).filter(Boolean).slice(0, 3);
    const en = of('en');
    const vi = of('vi');
    return { en: en.length ? en : vi, vi: vi.length ? vi : en };
  }
  const points = body
    .split('\n')
    .map((l) => /^\s*[-*]\s+(.*)$/.exec(l)?.[1] ?? '')
    .map((l) => /^\*\*(.+?)\.?\*\*/.exec(l)?.[1] ?? l) // "**Queue history.** The last 50…": the bold words say it
    .map((l) => l.replace(/!?\[([^\]]*)\]\([^)]*\)/g, '$1').replace(/[*_`#]/g, '').replace(/<[^>]*>/g, '').trim())
    .filter(Boolean)
    .map((l) => (l.length > 90 ? `${l.slice(0, 88).trimEnd()}…` : l))
    .slice(0, 3);
  return { en: points, vi: points };
}

export function parseRelease(j: unknown): Release | null {
  const r = j as { tag_name?: unknown; draft?: unknown; prerelease?: unknown; body?: unknown; assets?: unknown };
  if (!r || typeof r.tag_name !== 'string' || r.draft === true || r.prerelease === true) return null;
  const version = r.tag_name.replace(/^v/i, '');
  if (!/^\d+\.\d+(\.\d+)?$/.test(version)) return null;
  // only files of this repository's own releases are ever downloaded
  const list = (Array.isArray(r.assets) ? r.assets : [])
    .map((a: { name?: unknown; browser_download_url?: unknown; size?: unknown }) => ({ name: String(a?.name ?? ''), url: String(a?.browser_download_url ?? ''), size: Number(a?.size) || 0 }))
    .filter((a: Asset) => a.url.startsWith(FILES) && a.size > 0);
  const apks = list.filter((a: Asset) => a.name.toLowerCase().endsWith('.apk'));
  return {
    version,
    page: `https://github.com/${REPO}/releases/tag/${encodeURIComponent(r.tag_name)}`,
    notes: releaseNotes(typeof r.body === 'string' ? r.body : ''),
    apk: apks.find((a: Asset) => !/32/.test(a.name)),
    apk32: apks.find((a: Asset) => /32/.test(a.name)),
    ipa: list.find((a: Asset) => a.name.toLowerCase().endsWith('.ipa')),
  };
}

// ---- this app
const appId = (() => {
  try {
    return (require('expo-application') as typeof import('expo-application')).applicationId ?? '';
  } catch {
    return '';
  }
})();
// The installed build, not the code running in it: only a new build brings a new one
export const APP_VERSION = (() => {
  try {
    const A = require('expo-application') as typeof import('expo-application');
    if (A.nativeApplicationVersion) return A.nativeApplicationVersion;
  } catch {}
  return '0';
})();
// ZYX Lab and ZYX Beta have their own updates. (An iPhone signer may change the end of the id, so only these two are ruled out)
export const FOLLOWS_RELEASES = Platform.OS !== 'web' && APP_VERSION !== '0' && !/\.zyx\.(lab|beta)$/.test(appId);
// Installs from before v1.5.1 do not have the module that opens Android's installer
export const CAN_INSTALL = Platform.OS === 'android' && !!requireOptionalNativeModule('ExpoIntentLauncher');

// ---- state
type State = { saved: Saved; checking: boolean; error: boolean; job: Job };
const IDLE: Job = { phase: 'idle', got: 0, total: 0, version: '' };
let state: State | null = null;
const subs = new Set<() => void>();
function get(): State {
  if (!state) {
    let s: Saved | null = null;
    try {
      s = kvGet<Saved>(KEY);
    } catch {}
    state = { saved: { ...s, latest: s?.latest ?? null, checkedAt: Number(s?.checkedAt) || 0 }, checking: false, error: false, job: IDLE };
  }
  return state;
}
function put(p: Partial<Omit<State, 'saved'>> & { saved?: Partial<Saved> }) {
  const s = get();
  state = { ...s, ...p, saved: p.saved ? { ...s.saved, ...p.saved } : s.saved };
  if (p.saved) {
    try {
      kvSet(KEY, state.saved);
    } catch {}
  }
  subs.forEach((l) => l());
}
const subscribe = (l: () => void) => {
  subs.add(l);
  return () => {
    subs.delete(l);
  };
};
const freshOf = (s: State) => (FOLLOWS_RELEASES && s.saved.latest && newer(s.saved.latest.version, APP_VERSION) ? s.saved.latest : null);
export function useUpdate() {
  const s = useSyncExternalStore(subscribe, get);
  return { fresh: freshOf(s), latest: s.saved.latest, checkedAt: s.saved.checkedAt, checking: s.checking, error: s.error, job: s.job, installer: s.saved.installer ?? null, sourceAdded: s.saved.sourceAdded === true };
}
export const useInstaller = () => useUpdate().installer;
export const getInstaller = () => get().saved.installer ?? null;
export const setInstaller = (installer: Installer) => put({ saved: { installer, sourceAdded: false } });
export const freshNow = () => freshOf(get());
export const latestNow = () => get().saved.latest;

// ---- asking GitHub
let asking: Promise<boolean> | null = null;
export function checkUpdate(why: 'start' | 'button'): Promise<boolean> {
  if (asking) return asking;
  asking = (async () => {
    put({ checking: true, error: false });
    const stop = new AbortController();
    const timer = setTimeout(() => stop.abort(), 15_000);
    try {
      const res = await fetch(`https://api.github.com/repos/${REPO}/releases/latest`, { headers: { Accept: 'application/vnd.github+json' }, signal: stop.signal });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const latest = parseRelease(await res.json());
      if (!latest) throw new Error('unreadable release');
      put({ checking: false, saved: { latest, checkedAt: Date.now() } });
      log('ui', 'update: ' + `check (${why}): installed ${APP_VERSION}, latest ${latest.version} → ${freshNow() ? 'new version' : 'nothing new'} · src/data/appUpdate.ts (checkUpdate)`);
      return true;
    } catch (e) {
      put({ checking: false, error: true });
      log('ui', 'update: ' + `check (${why}) failed: ${e instanceof Error ? e.message : String(e)} · src/data/appUpdate.ts (checkUpdate)`);
      return false;
    } finally {
      clearTimeout(timer);
      asking = null;
    }
  })();
  return asking;
}
// At app start: at most once a day (a clock that was set back counts as a new day)
export const checkIsDue = (now = Date.now()) => FOLLOWS_RELEASES && Math.abs(now - get().saved.checkedAt) > DAY;
export function shouldOffer(now = Date.now()): boolean {
  const { laterV, laterAt = 0 } = get().saved;
  const r = freshNow();
  return !!r && !(laterV === r.version && Math.abs(now - laterAt) < REMIND);
}
export function later(version: string) {
  put({ saved: { laterV: version, laterAt: Date.now() } });
}

// ---- Android: download and hand over
type Task = { cancel: () => void };
let task: Task | null = null;
let run = 0;
const fs = () => require('expo-file-system') as typeof import('expo-file-system');
const apkFile = (version: string) => new (fs().File)(fs().Paths.cache, `zyx-${version}.apk`);

// 32-bit or 64-bit: what this very process runs as, read from its own list of loaded files (no library for it)
async function is32(): Promise<boolean> {
  try {
    const maps = await new (fs().File)('file:///proc/self/maps').text();
    return !/linker64|app_process64/.test(maps) && /\/linker\b|app_process32/.test(maps);
  } catch {
    return false;
  }
}

export async function downloadApk(r: Release): Promise<boolean> {
  if (get().job.phase === 'downloading') return false;
  const mine = ++run;
  const small = await is32();
  const a = small ? r.apk32 : r.apk;
  if (!a) {
    put({ job: { ...IDLE, phase: 'failed', version: r.version } });
    return false;
  }
  const dest = apkFile(r.version);
  try {
    if (dest.exists && dest.size === a.size) {
      put({ job: { phase: 'ready', got: a.size, total: a.size, version: r.version } });
      return true;
    }
    if (dest.exists) dest.delete();
    put({ job: { phase: 'downloading', got: 0, total: a.size, version: r.version } });
    log('ui', 'update: ' + `download ${a.name} ${r.version}, ${(a.size / 1e6).toFixed(1)} MB · src/data/appUpdate.ts (downloadApk)`);
    let shown = 0;
    const t = fs().File.createDownloadTask(a.url, dest, {
      onProgress: ({ bytesWritten }) => {
        // four times a second is enough for a bar
        if (mine !== run || Date.now() - shown < 250) return;
        shown = Date.now();
        put({ job: { phase: 'downloading', got: Math.min(bytesWritten, a.size), total: a.size, version: r.version } });
      },
    });
    task = t;
    await t.downloadAsync();
    if (mine !== run) return false;
    const size = apkFile(r.version).size;
    if (size !== a.size) throw new Error(`size ${size}, expected ${a.size}`);
    put({ job: { phase: 'ready', got: a.size, total: a.size, version: r.version } });
    log('ui', 'update: ' + `download done · src/data/appUpdate.ts (downloadApk)`);
    return true;
  } catch (e) {
    if (mine !== run) return false; // cancelled
    log('ui', 'update: ' + `download failed: ${e instanceof Error ? e.message : String(e)} · src/data/appUpdate.ts (downloadApk)`);
    try {
      const f = apkFile(r.version);
      if (f.exists) f.delete();
    } catch {}
    put({ job: { ...IDLE, phase: 'failed', version: r.version } });
    return false;
  } finally {
    if (mine === run) task = null;
  }
}
export function cancelDownload() {
  run++;
  try {
    task?.cancel();
  } catch {}
  task = null;
  put({ job: IDLE });
}
// Android shows its own "Do you want to update this app?"; it also refuses a file signed with another key
export async function installApk(version: string): Promise<boolean> {
  try {
    const f = apkFile(version);
    if (!f.exists) throw new Error('file is gone');
    const { startActivityAsync } = require('expo-intent-launcher') as typeof import('expo-intent-launcher');
    log('ui', 'update: ' + `installer opened for ${version} · src/data/appUpdate.ts (installApk)`);
    // 1 = FLAG_GRANT_READ_URI_PERMISSION: the installer may read this one file
    await startActivityAsync('android.intent.action.VIEW', { data: f.contentUri, type: 'application/vnd.android.package-archive', flags: 1 });
    return true;
  } catch (e) {
    log('ui', 'update: ' + `installer did not open: ${e instanceof Error ? e.message : String(e)} · src/data/appUpdate.ts (installApk)`);
    put({ job: { ...IDLE, phase: 'failed', version } });
    return false;
  }
}
// Downloaded files of versions that are installed by now
export function cleanUp() {
  if (Platform.OS !== 'android') return;
  try {
    for (const f of fs().Paths.cache.list()) {
      const v = /^zyx-(\d[\d.]*)\.apk$/.exec(f.name)?.[1];
      if (v && !newer(v, APP_VERSION)) f.delete();
    }
  } catch {}
}

// ---- iPhone: the app that signed ZYX
export function installerLink(i: Installer, r: Release, sourceAdded: boolean): string {
  if (i === 'esign') return sourceAdded ? 'esign://' : `esign://addsource?url=${SOURCE_URL}`;
  if (i === 'sidestore' && r.ipa) return `sidestore://install?url=${encodeURIComponent(r.ipa.url)}`;
  if (i === 'altstore' && r.ipa) return `altstore://install?url=${encodeURIComponent(r.ipa.url)}`;
  return r.page;
}
export async function openInstaller(i: Installer, r: Release): Promise<boolean> {
  const url = installerLink(i, r, get().saved.sourceAdded === true);
  try {
    await Linking.openURL(url);
    log('ui', 'update: ' + `opened ${i} for ${r.version} · src/data/appUpdate.ts (openInstaller)`);
    if (i === 'esign') put({ saved: { sourceAdded: true } });
    return true;
  } catch {
    log('ui', 'update: ' + `${i} did not open · src/data/appUpdate.ts (openInstaller)`);
    return false;
  }
}
