// Keeps the home-screen widgets up to date (27/12): the song in the player, the listening streak and the colours, and does
// what their buttons ask for. Mounted once in App.tsx (StillHosts).
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { AppState, Linking, Platform } from 'react-native';
import { bigThumb } from '../components/Cover';
import { log } from '../data/applog';
import { streakAhead, useStreak } from '../data/streak';
import { useT } from '../i18n';
import { usePlayerPick } from '../player/PlayerProvider';
import { useTheme } from '../theme/ThemeProvider';
import { checkSigning } from './check';
import { buildLooks, hasWidgets, useWidgetLooks } from './looks';
import type { Handle, NowProps, StreakProps } from './types';

type Lib = typeof import('expo-widgets');
const WHERE = 'src/widgets/sync.tsx';
let kit: { lib: Lib; now: Handle<NowProps>; streak: Handle<StreakProps>; dir: string } | null | undefined;
function widgets() {
  if (kit !== undefined) return kit;
  kit = null;
  try {
    const lib = require('expo-widgets') as Lib;
    const made = require('./layouts') as typeof import('./layouts');
    const dir = lib.widgetsDirectory;
    kit = { lib, now: made.nowPlaying, streak: made.streak, dir: dir ? (dir.endsWith('/') ? dir : `${dir}/`) : '' };
    log('ui', dir ? `Widgets ready · ${WHERE} (widgets)` : `Widgets: this copy of the app was signed without an app group, so the home-screen widgets stay empty · ${WHERE} (widgets)`);
  } catch (e) {
    log('error', `Widgets could not start: ${e instanceof Error ? e.message : String(e)} · ${WHERE} (widgets)`);
  }
  if (Platform.OS === 'ios') checkSigning();
  return kit;
}

function scheme(): string {
  try {
    const C = (require('expo-constants') as typeof import('expo-constants')).default;
    const s = C.expoConfig?.scheme;
    return (Array.isArray(s) ? s[0] : s) ?? 'zyx';
  } catch {
    return 'zyx';
  }
}

// The cover as a small square file in the folder the widgets can read. Its name says which picture it is
let coverOf = '';
let coverFile = '';
async function cover(dir: string, thumb: string | undefined): Promise<string> {
  if (!thumb || !dir) return '';
  if (thumb === coverOf) return coverFile;
  const { Directory, File, Paths } = require('expo-file-system') as typeof import('expo-file-system');
  const { ImageManipulator, SaveFormat } = require('expo-image-manipulator') as typeof import('expo-image-manipulator');
  const src = bigThumb(thumb, 600);
  let local = src;
  let temp: InstanceType<typeof File> | null = null;
  if (/^https?:/i.test(src)) {
    temp = new File(Paths.cache, `widget-${Date.now()}`);
    await File.downloadFileAsync(src, temp);
    local = temp.uri;
  }
  const whole = await ImageManipulator.manipulate(local).renderAsync();
  const side = Math.min(whole.width, whole.height);
  const cut = await ImageManipulator.manipulate(whole)
    .crop({ originX: Math.floor((whole.width - side) / 2), originY: Math.floor((whole.height - side) / 2), width: side, height: side })
    .resize({ width: Math.min(side, 420) })
    .renderAsync();
  const out = await cut.saveAsync({ compress: 0.86, format: SaveFormat.JPEG });
  let h = 5381;
  for (let i = 0; i < thumb.length; i++) h = ((h * 33) ^ thumb.charCodeAt(i)) >>> 0;
  const name = `cover-${h.toString(36)}.jpg`;
  const to = new File(dir + name);
  if (to.exists) to.delete();
  await new File(out.uri).move(to);
  if (temp?.exists) temp.delete();
  // the one before stays until the widget has been drawn with the new one
  const before = coverFile;
  for (const f of new Directory(dir).list()) if (f instanceof File && f.name.startsWith('cover-') && f.name !== name && !before.endsWith(f.name)) f.delete();
  coverOf = thumb;
  coverFile = dir + name;
  return coverFile;
}

// Android draws the glyphs from files
let glyphs: NowProps['icons'] | null = null;
async function icons(dir: string): Promise<NowProps['icons']> {
  if (Platform.OS !== 'android') return { play: '', pause: '', next: '', prev: '' };
  if (glyphs) return glyphs;
  const { File } = require('expo-file-system') as typeof import('expo-file-system');
  const { Asset } = require('expo-asset') as typeof import('expo-asset');
  const put = async (name: string, mod: number) => {
    const a = await Asset.fromModule(mod).downloadAsync();
    const to = new File(`${dir}${name}.png`);
    if (to.exists) to.delete();
    await new File(a.localUri ?? a.uri).copy(to);
    return `${dir}${name}.png`;
  };
  glyphs = {
    play: await put('play', require('../../assets/widget/play.png')),
    pause: await put('pause', require('../../assets/widget/pause.png')),
    next: await put('next', require('../../assets/widget/next.png')),
    prev: await put('prev', require('../../assets/widget/prev.png')),
  };
  return glyphs;
}

export function WidgetSync() {
  return hasWidgets ? <Sync /> : null;
}

function Sync() {
  const t = useT();
  const { theme } = useTheme();
  const { track, isPlaying, togglePlay, next, prev } = usePlayerPick('track', 'isPlaying', 'togglePlay', 'next', 'prev');
  const picked = useWidgetLooks();
  const streak = useStreak();
  const has = track.id !== 'none';
  const looks = useMemo(() => buildLooks(theme.colors, theme.colors.accent), [theme.colors]);
  const url = useMemo(() => `${scheme()}://`, []);
  const [again, setAgain] = useState(0); // draw once more even if nothing changed: a tap may have been shown too early
  const said = useRef('');
  const saidStreak = useRef('');

  useEffect(() => {
    let here = true;
    const id = setTimeout(async () => {
      const k = widgets();
      if (!k?.dir) return;
      const pic = has ? await cover(k.dir, track.thumb).catch((e) => (log('ui', `Widget cover failed: ${e instanceof Error ? e.message : String(e)} · ${WHERE} (cover)`), '')) : '';
      try {
        const props: NowProps = {
          looks, pick: picked.now, url, has, playing: has && isPlaying, cover: pic,
          title: has ? track.title : t('widget.none'),
          artist: has ? track.artist : t('widget.noneSub'),
          label: has ? t(isPlaying ? 'widget.now' : 'widget.paused') : 'ZYX',
          icons: await icons(k.dir),
        };
        const text = JSON.stringify(props) + again;
        if (!here || text === said.current) return;
        said.current = text;
        k.now.updateSnapshot(props);
      } catch (e) {
        log('error', `Now playing widget not updated: ${e instanceof Error ? e.message : String(e)} · ${WHERE} (Sync)`);
      }
    }, 350);
    return () => {
      here = false;
      clearTimeout(id);
    };
  }, [track.id, track.title, track.artist, track.thumb, isPlaying, has, looks, picked.now, url, again, t]);

  // The streak: today's, and on the iPhone what it turns into at the next three midnights if the app stays closed
  const [day, setDay] = useState(0);
  useEffect(() => {
    const sub = AppState.addEventListener('change', (s) => s === 'active' && setDay((d) => d + 1));
    return () => sub.remove();
  }, []);
  useEffect(() => {
    const id = setTimeout(() => {
      const k = widgets();
      if (!k?.dir) return;
      try {
        const letters = t('widget.letters').split(',');
        const at = (n: number): StreakProps => ({ looks, pick: picked.streak, url, label: t('widget.days'), letters, ...streakAhead(n) });
        const list = Platform.OS === 'ios' ? [0, 1, 2, 3].map(at) : [at(0)];
        const text = JSON.stringify(list) + new Date().toDateString();
        if (text === saidStreak.current) return;
        saidStreak.current = text;
        if (Platform.OS !== 'ios') return k.streak.updateSnapshot(list[0]);
        const now = new Date();
        k.streak.updateTimeline(list.map((props, n) => ({ date: n ? new Date(now.getFullYear(), now.getMonth(), now.getDate() + n) : now, props })));
      } catch (e) {
        log('error', `Streak widget not updated: ${e instanceof Error ? e.message : String(e)} · ${WHERE} (Sync)`);
      }
    }, 900);
    return () => clearTimeout(id);
  }, [streak, looks, picked.streak, url, day, t]);

  // ---- the buttons. A tap can be what started the app: wait for the player to have its last song back
  const act = useRef({ has, isPlaying, togglePlay, next, prev });
  act.current = { has, isPlaying, togglePlay, next, prev };
  const want = useRef<{ what: string; at: number } | null>(null);
  const run = (what: string) => {
    const p = act.current;
    if (!p.has) {
      want.current = { what, at: Date.now() };
      return;
    }
    want.current = null;
    log('ui', `Widget: ${what} · ${WHERE} (Sync)`);
    if (what === 'next') p.next();
    else if (what === 'prev') p.prev();
    else if (what === 'toggle' || !p.isPlaying) p.togglePlay();
    setTimeout(() => setAgain((n) => n + 1), 1500);
  };
  useEffect(() => {
    const w = want.current;
    if (has && w && Date.now() - w.at < 15000) run(w.what);
  }, [has]); // eslint-disable-line react-hooks/exhaustive-deps
  useEffect(() => {
    const k = widgets();
    if (!k) return;
    const sub = k.lib.addUserInteractionListener((e) => run(e.target));
    // Android, paused: the widget opens the app with this address and it plays
    const open = (u?: string | null) => u && /^zyx(-\w+)?:\/\/play\b/i.test(u) && run('play');
    if (Platform.OS === 'android') Linking.getInitialURL().then(open).catch(() => {});
    const link = Linking.addEventListener('url', (e) => open(e.url));
    return () => {
      sub.remove();
      link.remove();
    };
  }, []); // eslint-disable-line react-hooks/exhaustive-deps
  return null;
}
