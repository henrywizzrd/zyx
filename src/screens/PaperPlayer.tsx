// "Paper" player look (27/12, Tyson; approved mock "ZYX theme giấy xếp lớp"). Lab only, upright only for now.
//  - the cover hangs in a box of cut paper (components/paper/Scene.tsx): the sea with its boat, or the forest and its river;
//    every sheet moves on its own. The scene is the one picked for the Paper style in Appearance
//  - below, the name, a time line that is a wave with the boat riding on it (a hill and a bird in the forest) and three lines
//    of the lyrics at the left; on the right shuffle, previous, play, next, repeat, and the volume at the edge. The pill at
//    the bottom: lyrics, audio mode, queue
//  - tapping the lyrics opens them: every line lies on a sheet of its own, deeper and darker downwards; the cover goes to the
//    corner, the time line moves down. One value on the UI thread does it, lp: 0 = player, 1 = lyrics
// Sizes are the mock's (368 x 796) times s. The top is placed from the top, the rest from the bottom of the screen.
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { ActivityIndicator, Pressable, StatusBar, StyleSheet, View, type TextStyle } from 'react-native';
import Animated, { Easing, FadeIn, interpolate, useAnimatedProps, useAnimatedStyle, useReducedMotion, useSharedValue, withTiming, type SharedValue } from 'react-native-reanimated';
import { scheduleOnRN } from 'react-native-worklets';
import { GestureDetector, useCompetingGestures, usePanGesture, useTapGesture } from 'react-native-gesture-handler';
import Svg, { Path } from 'react-native-svg';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { Text } from '../components/T';
import { PlayerDots } from '../components/MoreDots';
import { Tap } from '../components/Tap';
import { SmartImage } from '../components/Cover';
import { LyricsView } from '../components/LyricsView';
import { PlayPauseGlyph, SkipGlyph } from '../components/PlayerIcons';
import { QueueSheet } from '../components/QueueSheet';
import { useSoundSheet } from '../components/SoundSheet';
import { useScreenSize } from '../components/ScreenSize';
import { CloseZone, usePlayerActive, usePlayerTransition } from '../components/PlayerTransition';
import { hapticTick } from '../components/haptics';
import { Land, Mark, PaperLayers, PAPER_W, usePaperStageClock, type Clock } from '../components/paper/Scene';
import { PAPER_PAGES } from '../components/paper/layers';
import { getLiveRate, useFxMode, useFxSpeed, useReverb } from '../player/fxEngine';
import { playClock, usePlayerPick, useProgress } from '../player/PlayerProvider';
import { useLyrics, type Lyrics } from '../music/lyrics';
import { audio, musicSupported } from '../music/lazy';
import { PAPER, type PaperScene } from '../theme/skin';
import { PAPER_FONT, useFontsReady } from '../theme/fonts';
import { useTheme } from '../theme/ThemeProvider';
import { useT } from '../i18n';
import { lineWidth } from './FramePlayer';
import { setScrubSec, useScrubSec } from './HaloPlayer';

type Ink = (typeof PAPER)[PaperScene];
const APath = Animated.createAnimatedComponent(Path);
const MOVE = { duration: 620, easing: Easing.bezier(0.32, 0.72, 0, 1) };
const SLIDE = { duration: 800, easing: Easing.bezier(0.4, 0.1, 0.2, 1) };
const RAISED = 'inset 0px 1px 0px rgba(255,255,255,0.2), 0px 1px 1px rgba(0,0,0,0.33), 0px 6px 10px rgba(0,0,0,0.4)';
const fmt = (s: number) => `${Math.floor(Math.max(0, s) / 60)}:${String(Math.floor(Math.max(0, s) % 60)).padStart(2, '0')}`;

// ---- the time line: a strip of paper that thins out to nothing at both ends
const LINE = 240;
const FROM = 20;
const LONG = 200;
const sm = (v: number) => {
  'worklet';
  return Math.sin(Math.max(0, Math.min(1, v)) * 1.571);
};
const env = (x: number) => {
  'worklet';
  return sm(x / 38) * sm((LINE - x) / 38);
};
const swell = (x: number, t: number, sea: boolean, p: number) => {
  'worklet';
  return sea ? Math.sin(x * 0.075 + t * 1.5 + p) * 3.2 + Math.sin(x * 0.033 - t + p) * 1.8 : Math.sin(x * 0.05 + 1 + p) * 3.4 + Math.sin(x * 0.11 + p) * 1.2;
};
const crest = (x: number, t: number, sea: boolean) => {
  'worklet';
  return 35 - (8 + swell(x, t, sea, 0)) * env(x);
};
const strip = (to: number, t: number, sea: boolean, kind: 0 | 1 | 2) => {
  'worklet';
  let a = '';
  let b = '';
  for (let x = 0; ; x = Math.min(to, x + 6)) {
    const e = kind === 1 ? sm((to - x) / 30) : 1;
    const low = 7 * env(x) + swell(x, t, sea, 2) * 0.25 * env(x);
    const top = kind === 2 ? 35 + (3.2 - swell(x, t, sea, 1.3) * 0.45) * env(x) : 35 + (crest(x, t, sea) - 35) * e;
    const bot = kind === 2 ? 36 + low + 1.8 * env(x) : 35 + (kind === 1 ? low - 1 : low) * e;
    a += `${a ? 'L' : 'M'}${x} ${top.toFixed(1)}`;
    b = `L${x} ${bot.toFixed(1)}${b}`;
    if (x >= to) break;
  }
  return `${a}${b}Z`;
};

function Strip({ kind, color, pos, t, sea }: { kind: 0 | 1 | 2; color: string; pos: SharedValue<number>; t: Clock; sea: boolean }) {
  const props = useAnimatedProps(() => ({ d: strip(kind === 1 ? FROM + 16 + pos.value * LONG : LINE, t.value, sea, kind) }));
  return <APath animatedProps={props} fill={color} />;
}

const Times = React.memo(function Times({ duration, color }: { duration: number; color: string }) {
  const playing = useProgress();
  const held = useScrubSec();
  const now = Math.min(held >= 0 ? held : playing, duration || Infinity);
  const st: TextStyle = { color, fontSize: 13, opacity: 0.88, fontVariant: ['tabular-nums'] };
  return (
    <View style={{ flexDirection: 'row', justifyContent: 'space-between' }}>
      <Text style={st}>{fmt(now)}</Text>
      <Text style={st}>{duration ? `-${fmt(duration - now)}` : '0:00'}</Text>
    </View>
  );
});

// Where the song is, 0..1, moving evenly between the player's own ticks
function useSongPos(duration: number, held: SharedValue<number>) {
  const sec = useProgress();
  const pos = useSharedValue(0);
  const was = useRef(0);
  useEffect(() => {
    if (held.value >= 0) return;
    const to = duration > 0 ? Math.min(1, sec / duration) : 0;
    const step = Math.abs(sec - was.current);
    was.current = sec;
    pos.value = withTiming(to, { duration: step > 2 ? 350 : 500, easing: Easing.linear });
  }, [sec, duration]); // eslint-disable-line react-hooks/exhaustive-deps
  return pos;
}

const TimeLine = React.memo(function TimeLine({ scene, s, t, duration, idle, seekTo }: { scene: PaperScene; s: number; t: Clock; duration: number; idle: boolean; seekTo: (s: number) => void }) {
  const P = PAPER[scene];
  const sea = scene === 'sea';
  const held = useSharedValue(-1);
  const pos = useSongPos(duration, held);
  const last = useSharedValue(-1);
  const commit = useCallback((f: number) => {
    seekTo(f * duration);
    setTimeout(() => setScrubSec(-1), 350);
  }, [duration, seekTo]);
  const drop = useCallback(() => setScrubSec(-1), []);
  const at = (x: number) => {
    'worklet';
    return Math.max(0, Math.min(1, (x / s - FROM) / LONG));
  };
  const enabled = !idle && duration > 0;
  const pan = usePanGesture({
    enabled,
    minDistance: 2,
    onActivate: (e) => {
      'worklet';
      held.value = pos.value = at(e.x);
      scheduleOnRN(hapticTick);
    },
    onUpdate: (e) => {
      'worklet';
      held.value = pos.value = at(e.x);
      const v = Math.floor(held.value * duration);
      if (v !== last.value) {
        last.value = v;
        scheduleOnRN(setScrubSec, v);
      }
    },
    onDeactivate: (e) => {
      'worklet';
      if (held.value >= 0 && !e.canceled) scheduleOnRN(commit, held.value);
      else scheduleOnRN(drop);
    },
    onFinalize: () => {
      'worklet';
      held.value = -1;
      last.value = -1;
    },
  });
  const tap = useTapGesture({
    enabled,
    onDeactivate: (e) => {
      'worklet';
      if (e.canceled) return;
      pos.value = at(e.x);
      scheduleOnRN(commit, at(e.x));
    },
  });
  const both = useCompetingGestures(pan, tap);
  const MW = 50;
  const ride = useAnimatedStyle(() => {
    const X = FROM + pos.value * LONG;
    const y = crest(X, t.value, sea);
    const tilt = sea ? Math.max(-7, Math.min(7, (crest(X + 12, t.value, sea) - crest(X - 12, t.value, sea)) * 1.3)) : -4 + Math.sin(t.value * 1.6) * 3;
    return { transform: [{ translateX: (X - MW / 2) * s }, { translateY: (y + (sea ? 5 : -5 - Math.sin(t.value * 3) * 2) - 52) * s }, { rotate: `${tilt}deg` }] };
  });
  const step = (d: number) => enabled && seekTo(Math.max(0, Math.min(duration - 1, playClock.t + d)));
  return (
    <GestureDetector gesture={both}>
      <View
        collapsable={false}
        accessible
        accessibilityRole="adjustable"
        accessibilityActions={[{ name: 'increment' }, { name: 'decrement' }]}
        onAccessibilityAction={(e) => step(e.nativeEvent.actionName === 'increment' ? 10 : -10)}
        style={{ width: LINE * s, height: 58 * s }}
      >
        <Svg width={LINE * s} height={58 * s} viewBox={`0 0 ${LINE} 58`} style={{ position: 'absolute' }}>
          <Strip kind={0} color={P.bar[0]} pos={pos} t={t} sea={sea} />
          <Strip kind={1} color={P.bar[1]} pos={pos} t={t} sea={sea} />
        </Svg>
        <Animated.View pointerEvents="none" style={[{ position: 'absolute', left: 0, top: 0, transformOrigin: '50% 95%' }, ride]}>
          <Mark scene={scene} w={MW * s} t={t} />
        </Animated.View>
        <Svg pointerEvents="none" width={LINE * s} height={58 * s} viewBox={`0 0 ${LINE} 58`} style={{ position: 'absolute' }}>
          <Strip kind={2} color={P.bar[2]} pos={pos} t={t} sea={sea} />
        </Svg>
      </View>
    </GestureDetector>
  );
});

// ---- the volume at the edge: it moves with the finger from where it is
function Volume({ s, P }: { s: number; P: Ink }) {
  const H = 236 * s;
  const [vol, setVol] = useState(() => (musicSupported ? audio().getUserVolume() : 0.7));
  const v = useSharedValue(vol);
  const from = useSharedValue(vol);
  const apply = useCallback((x: number) => {
    setVol(x);
    if (musicSupported) audio().setUserVolume(x);
  }, []);
  const pan = usePanGesture({
    minDistance: 3,
    onActivate: () => {
      'worklet';
      from.value = v.value;
    },
    onUpdate: (e) => {
      'worklet';
      const x = Math.min(1, Math.max(0, from.value - e.translationY / H));
      if ((x === 0 || x === 1) && x !== v.value) scheduleOnRN(hapticTick);
      v.value = x;
      scheduleOnRN(apply, x);
    },
  });
  const step = (d: number) => {
    const x = Math.min(1, Math.max(0, vol + d));
    v.value = x;
    apply(x);
  };
  const fill = useAnimatedStyle(() => ({ transform: [{ translateY: H * (1 - v.value) }] }));
  return (
    <GestureDetector gesture={pan}>
      <View collapsable={false} accessible accessibilityRole="adjustable" accessibilityLabel="Volume" accessibilityValue={{ min: 0, max: 100, now: Math.round(vol * 100) }} accessibilityActions={[{ name: 'increment' }, { name: 'decrement' }]} onAccessibilityAction={(e) => step(e.nativeEvent.actionName === 'increment' ? 0.1 : -0.1)} style={{ width: 32 * s, height: 262 * s, alignItems: 'center', justifyContent: 'space-between' }}>
        <View style={{ width: 10 * s, height: H, borderRadius: 5 * s, overflow: 'hidden', backgroundColor: 'rgba(0,0,0,0.4)' }}>
          <Animated.View style={[{ width: '100%', height: H, borderRadius: 5 * s, backgroundColor: P.sung }, fill]} />
        </View>
        <Ionicons name={vol === 0 ? 'volume-mute' : vol < 0.5 ? 'volume-low' : 'volume-high'} size={16 * s} color={P.light} />
      </View>
    </GestureDetector>
  );
}

// ---- lyrics
const songNow = () => (playClock.at ? playClock.t + (playClock.playing ? ((Date.now() - playClock.at) / 1000) * getLiveRate() : 0) : 0);
// the line being sung, and how much of it (in words). A line has only its start, so its words are spread over most of it
function useSung(lyrics: Lyrics | null, on: boolean) {
  const lines = useMemo(() => (lyrics?.synced ? lyrics.lines.filter((l) => l.t !== null && l.text.trim()) : []), [lyrics]);
  const [at, setAt] = useState({ i: -1, n: 0 });
  useEffect(() => {
    if (!on || !lines.length) return;
    const tick = () => {
      const now = songNow() + 0.2;
      let i = -1;
      while (i + 1 < lines.length && (lines[i + 1].t as number) <= now) i++;
      let n = 0;
      if (i >= 0) {
        const words = lines[i].text.split(/\s+/).length;
        const len = Math.min(words * 0.55 + 0.8, ((lines[i + 1]?.t as number | undefined) ?? now + 5) - (lines[i].t as number));
        n = Math.min(words, Math.ceil(((now - (lines[i].t as number)) / Math.max(0.4, len * 0.82)) * words));
      }
      setAt((a) => (a.i === i && a.n === n ? a : { i, n }));
    };
    tick();
    const id = setInterval(tick, 110);
    return () => clearInterval(id);
  }, [lines, on]);
  return { lines, i: Math.min(at.i, lines.length - 1), n: at.n };
}

const CUT = { textShadowColor: 'rgba(0,0,0,0.5)', textShadowOffset: { width: 0, height: 1 }, textShadowRadius: 1.5 } as const;
// a long line is read in parts of about two rows
const parts = (line: string, max = 44) => {
  const n = Math.ceil(line.length / max);
  const out: string[] = [];
  let a = '';
  for (const w of line.split(/\s+/)) {
    if (a && `${a} ${w}`.length > line.length / n + 3 && out.length < n - 1) {
      out.push(a);
      a = w;
    } else a = a ? `${a} ${w}` : w;
  }
  return [...out, a];
};

const edge = (n: number, w: number) => {
  let d = '';
  for (let x = 0; x <= w + 8; x += 8) d += `${d ? 'L' : 'M'}${x} ${(14 + Math.sin(x * 0.017 + n * 2.1) * 6 + Math.sin(x * 0.038 + n * 3.7) * 3).toFixed(1)}`;
  return d;
};
const Paper = React.memo(function Paper({ n, w, h, color }: { n: number; w: number; h: number; color: string }) {
  const d = useMemo(() => edge(n, w), [n, w]);
  const shape = `${d}V40H0Z`; // the edge ends past the screen, so no gap is left at the right
  return (
    <>
      <View style={{ position: 'absolute', left: 0, right: 0, top: 39, height: h - 39, backgroundColor: color }} />
      <Svg width={w} height={48} viewBox={`0 -8 ${w} 48`} style={{ position: 'absolute', top: -8 }}>
        <Path d={shape} transform="translate(0,-7)" fill="#000000" fillOpacity={0.13} />
        <Path d={shape} transform="translate(0,-3)" fill="#000000" fillOpacity={0.33} />
        <Path d={shape} fill={color} />
        <Path d={d} fill="none" stroke="#FFFAF0" strokeOpacity={0.5} strokeWidth={0.9} />
      </Svg>
    </>
  );
});

// One line on its sheet. at: how many lines from the one being sung
const LyricSheet = React.memo(function LyricSheet({ text, i, at, top, W, H, s, P, n, size, font, onPress }: { text: string; i: number; at: number; top: number; W: number; H: number; s: number; P: Ink; n: number; size: number; font: TextStyle; onPress: (i: number) => void }) {
  const y = useSharedValue(top);
  const big = useSharedValue(at === 0 ? 1 : 0);
  useEffect(() => {
    y.value = withTiming(top, SLIDE);
    big.value = withTiming(at === 0 ? 1 : 0, { duration: 420 });
  }, [top, at, y, big]);
  const color = P.deep[Math.max(0, Math.min(P.deep.length - 1, at + 1))];
  // the sheet's new colour comes in over the old one
  const [papers, setPapers] = useState([color]);
  useEffect(() => setPapers((a) => (a[a.length - 1] === color ? a : [a[a.length - 1], color])), [color]);
  const move = useAnimatedStyle(() => ({ transform: [{ translateY: y.value }] }));
  const seen = useSharedValue(at < -1 ? 0 : 1); // a line that is two sheets back is covered; its letters must not look out above
  useEffect(() => {
    seen.value = withTiming(at < -1 ? 0 : 1, { duration: 300 });
  }, [at, seen]);
  const small = useAnimatedStyle(() => ({ opacity: (1 - big.value) * seen.value }));
  const large = useAnimatedStyle(() => ({ opacity: big.value, transform: [{ scale: 0.8 + 0.2 * big.value }] }));
  const words = useMemo(() => text.split(/\s+/), [text]);
  return (
    <Animated.View style={[{ position: 'absolute', left: 0, right: 0, top: 0, height: H }, move]}>
      {papers.map((c, k) => (
        <Animated.View key={c} entering={k ? FadeIn.duration(700) : undefined} style={StyleSheet.absoluteFill}>
          <Paper n={i} w={W} h={H} color={c} />
        </Animated.View>
      ))}
      <Pressable accessibilityRole="button" accessibilityLabel={text} onPress={() => onPress(i)} style={{ position: 'absolute', left: 28 * s, top: 28, right: at === 0 ? 34 * s : 100 * s, minHeight: 34 }}>
        <Animated.View style={small}>
          <Text numberOfLines={1} style={[font, { fontSize: 18 * s, lineHeight: 25 * s, color: at < 0 ? P.past : P.unsung }, at < 0 ? null : CUT]}>{text}</Text>
        </Animated.View>
        {at === 0 || at === -1 ? (
          <Animated.View style={[{ position: 'absolute', left: 0, right: 0, top: 0, transformOrigin: '0% 0%' }, large]}>
            <Text style={[font, CUT, { fontSize: size, lineHeight: size * 1.24, color: P.unsung }]}>
              <Text style={{ color: P.sung }}>{words.slice(0, n).join(' ')}</Text>
              {n < words.length ? `${n ? ' ' : ''}${words.slice(n).join(' ')}` : ''}
            </Text>
          </Animated.View>
        ) : null}
      </Pressable>
    </Animated.View>
  );
});

function LyricSheets({ lines, i, n, W, H, s, up, P, font, seekTo }: { lines: { t: number | null; text: string }[]; i: number; n: number; W: number; H: number; s: number; up: number; P: Ink; font: TextStyle; seekTo: (s: number) => void }) {
  const cur = Math.max(0, i);
  const wide = W - 62 * s;
  const sizeOf = (l: string) => (l.length <= 34 ? 31 : l.length <= 58 ? 26 : l.length <= 90 ? 22 : 18) * s;
  const size = sizeOf(lines[cur]?.text ?? '');
  const rows = Math.max(1, Math.ceil((lineWidth(lines[cur]?.text ?? '', size) * 1.08) / wide));
  const tall = Math.max(104 * s, rows * size * 1.24 + 44);
  const topOf = (d: number) => (d < -1 ? 222 : d < 0 ? 240 : 300) * s + up + (d > 0 ? tall + (d - 1) * 66 * s : 0);
  const pick = useCallback((k: number) => lines[k]?.t != null && seekTo((lines[k].t as number) + 0.05), [lines, seekTo]);
  const from = Math.max(0, cur - 2);
  return (
    <>
      <View style={{ position: 'absolute', left: 0, right: 0, top: 218 * s + up, bottom: 0, overflow: 'visible' }}><Paper n={2} w={W} h={H} color={P.deep[0]} /></View>
      {lines.slice(from, cur + 7).map((l, k) => {
        const at = from + k - cur;
        return <LyricSheet key={from + k} i={from + k} text={l.text} at={at} top={topOf(at)} W={W} H={H} s={s} P={P} n={at < 0 ? 999 : at === 0 && i >= 0 ? n : 0} size={sizeOf(l.text)} font={font} onPress={pick} />;
      })}
    </>
  );
}

export function PaperNowPlaying({ onClose, lyricsIcon, queueIcon, shuffleIcon, repeatIcon }: {
  onClose: () => void;
  lyricsIcon: (color: string) => React.ReactNode;
  queueIcon: (color: string) => React.ReactNode;
  shuffleIcon: (color: string) => React.ReactNode;
  repeatIcon: (mode: 'off' | 'all' | 'one', color: string) => React.ReactNode;
}) {
  const t = useT();
  const { theme } = useTheme();
  const scene: PaperScene = theme.paper?.scene ?? 'sea';
  const P = PAPER[scene];
  const { width: W, height: H } = useScreenSize();
  const insets = useSafeAreaInsets();
  const active = usePlayerActive();
  const { moving } = usePlayerTransition();
  const reduced = useReducedMotion();
  const clock = usePaperStageClock(active && !moving);
  const pickFx = useSoundSheet();
  const fxMode = useFxMode();
  const fxSpeed = useFxSpeed();
  const reverb = useReverb();
  const fxOn = fxMode !== 'off' || fxSpeed !== 1 || reverb.on;
  const { track, isPlaying, duration, loading, togglePlay, next, prev, seekTo, shuffle, repeat, toggleShuffle, cycleRepeat, liked, toggleLike } = usePlayerPick(
    'track', 'isPlaying', 'duration', 'loading', 'togglePlay', 'next', 'prev', 'seekTo', 'shuffle', 'repeat', 'toggleShuffle', 'cycleRepeat', 'liked', 'toggleLike'
  );
  const idle = track.id === 'none';
  const title = idle ? t('np.idleTitle') : track.title;
  const artist = idle ? t('np.idleArtist') : track.artist;
  const isLiked = liked.has(track.id);
  const [queueOpen, setQueueOpen] = useState(false);
  const fontReady = useFontsReady();
  const font = useMemo<TextStyle>(() => (fontReady ? { fontFamily: PAPER_FONT, fontWeight: 'normal' } : { fontWeight: '800' }), [fontReady]);

  // ---- layout
  const s = W / PAPER_W;
  const foot = Math.max(insets.bottom + 8, 20 * s);
  const up = H - 776 * s - foot; // how far everything below the picture stands from its place in the mock
  const headTop = Math.max(insets.top + 4, 26);
  const L = 28 * s;
  const coverEnd = 330 * s + up;
  const C = Math.min(224 * s, coverEnd - headTop - 44 - 12);
  const coverY = coverEnd - C;
  const SMALL = 50 * s;
  const rim = 10 * s;

  // ---- player ↔ lyrics
  const [full, setFull] = useState(false);
  const [words, setWords] = useState(false);
  const lp = useSharedValue(0);
  const lift = useSharedValue(0);
  const open = useCallback((on: boolean) => {
    const cfg = reduced ? { duration: 1 } : MOVE;
    lp.value = withTiming(on ? 1 : 0, cfg);
    lift.value = withTiming(on ? 105 * s + Math.max(0, up) : 0, cfg);
    setFull(on);
    if (on) setWords(true);
  }, [lp, lift, reduced, s, up]);
  useEffect(() => {
    if (full || !words) return;
    const id = setTimeout(() => setWords(false), MOVE.duration + 60);
    return () => clearTimeout(id);
  }, [full, words]);
  const lyr = useLyrics(track, active, duration);
  const gone = !active || (lyr.status === 'done' && !lyr.lyrics);
  useEffect(() => {
    if (gone && full) open(false);
  }, [gone, full, open]);
  const { lines, i, n } = useSung(lyr.lyrics, active);

  const coverMove = useAnimatedStyle(() => {
    const z = interpolate(lp.value, [0, 1], [1, SMALL / C]);
    const still = 1 - lp.value;
    return {
      transform: [
        { translateX: (L + SMALL / 2 - W / 2) * lp.value + Math.sin(clock.value * 0.8 + 1) * 3 * s * still },
        { translateY: (headTop + SMALL / 2 - 2 - (coverY + C / 2)) * lp.value + Math.sin(clock.value * 1.15 + 1.7) * 3 * s * still },
        { scale: z },
      ],
    };
  });
  const early = useAnimatedStyle(() => ({ opacity: interpolate(lp.value, [0, 0.35], [1, 0], 'clamp') }));
  const late = useAnimatedStyle(() => ({ opacity: interpolate(lp.value, [0.65, 1], [0, 1], 'clamp') }));
  const rise = useAnimatedStyle(() => ({ transform: [{ translateY: (1 - lp.value) * (H - 150 * s) }] }));
  const lower = useAnimatedStyle(() => ({ transform: [{ translateY: lp.value * 94 * s }] }));

  const round = { width: 44, height: 44, borderRadius: 22, alignItems: 'center' as const, justifyContent: 'center' as const, backgroundColor: P.card, boxShadow: '0px 3px 6px rgba(0,0,0,0.38)' };
  const key = (label: string, h: number, onPress: () => void, child: React.ReactNode, on?: boolean) => (
    <Tap kind="button" radius={15 * s} haptic="light" onPress={onPress} hitSlop={3} accessibilityLabel={label} accessibilityState={on == null ? undefined : { selected: on }} style={{ width: 50 * s, height: h * s, borderRadius: 15 * s, alignItems: 'center', justifyContent: 'center', backgroundColor: on ? P.sung : P.dock, boxShadow: RAISED }}>
      {child}
    </Tap>
  );
  const small = (label: string, onPress: () => void, child: React.ReactNode) => (
    <Tap kind="button" radius={26 * s} haptic="select" onPress={onPress} accessibilityLabel={label} style={{ width: 54 * s, height: 52 * s, alignItems: 'center', justifyContent: 'center' }}>{child}</Tap>
  );
  const long = lineWidth(title, 23 * s) > 196 * s;
  const lands = PAPER_PAGES[scene].play.lands;
  const plain = lyr.status === 'done' && !!lyr.lyrics && !lines.length;
  const now = lines[Math.max(0, i)]?.text ?? '';
  const part = useMemo(() => {
    const ps = parts(now);
    let c = 0;
    let q = 0;
    while (q < ps.length - 1 && (c += ps[q].split(/\s+/).length) < n) q++;
    return ps[q];
  }, [now, n]);
  const beside = (text: string) => <Text numberOfLines={1} style={[font, CUT, { color: P.unsung, fontSize: 14 * s, lineHeight: 20 * s }]}>{text}</Text>;

  return (
    <View style={{ flex: 1, backgroundColor: P.land[4], overflow: 'hidden' }}>
      {active ? <StatusBar barStyle="dark-content" /> : null}
      <PaperLayers scene={scene} page="play" s={s} dy={up} t={clock} lift={lift}>
        <CloseZone>
          <Animated.View collapsable={false} style={[{ position: 'absolute', left: (W - C) / 2, top: coverY, width: C, height: C, borderRadius: 5, borderWidth: rim, borderColor: '#fbf6ea', backgroundColor: P.dock, boxShadow: '0px 3px 3px rgba(0,0,0,0.33), 0px 16px 24px rgba(0,0,0,0.5)' }, coverMove]}>
            <Pressable disabled={!full} onPress={() => open(false)} accessibilityLabel={full ? t('player.coverBack') : undefined} style={{ flex: 1, alignItems: 'center', justifyContent: 'center', overflow: 'hidden' }}>
              {track.thumb ? <View pointerEvents="none" style={StyleSheet.absoluteFill}><SmartImage url={track.thumb} size={Math.round(C * 3)} style={StyleSheet.absoluteFill} /></View> : <Ionicons name="musical-notes" size={52} color={P.unsung} />}
              <View pointerEvents="none" style={[StyleSheet.absoluteFill, { boxShadow: 'inset 0px 5px 9px rgba(0,0,0,0.42)' }]} />
            </Pressable>
          </Animated.View>
        </CloseZone>
      </PaperLayers>
      {lands.map((l, k) => <Land key={l.f} l={l} s={s} top={l.y * s + up} below={H} t={clock} />)}
      <CloseZone>
        <View collapsable={false} style={{ position: 'absolute', left: 0, right: 0, top: coverEnd, bottom: 0 }} />
      </CloseZone>

      {words ? (
        <Animated.View pointerEvents={full ? 'auto' : 'none'} style={[StyleSheet.absoluteFill, rise]}>
          {plain ? (
            <View style={{ position: 'absolute', left: 0, right: 0, top: 236 * s + up, bottom: 0 }}>
              <Paper n={2} w={W} h={H} color={P.deep[2]} />
              <View style={{ position: 'absolute', left: L, right: 104 * s, top: 34, height: 356 * s }}>
                <LyricsView status={lyr.status} lyrics={lyr.lyrics} onSeek={seekTo} ink={P.unsung} scale={0.62} fadeStops={[0.06, 0.92]} />
              </View>
            </View>
          ) : lines.length ? <LyricSheets lines={lines} i={i} n={n} W={W} H={H} s={s} up={up} P={P} font={font} seekTo={seekTo} /> : null}
          <View pointerEvents="none" style={{ position: 'absolute', left: 0, right: 0, bottom: 0, height: H - (614 * s + up) }}><Paper n={7} w={W} h={H} color={P.land[5]} /></View>
        </Animated.View>
      ) : null}

      <CloseZone>
        <View collapsable={false} style={{ position: 'absolute', left: 26 * s, right: 26 * s, top: headTop, height: 52, flexDirection: 'row', alignItems: 'center' }}>
          <Animated.View pointerEvents={full ? 'none' : 'auto'} accessibilityElementsHidden={full} style={early}>
            <Tap kind="button" radius={22} onPress={onClose} accessibilityLabel={t('common.close')} style={round}><Ionicons name="chevron-down" size={24} color={P.ink} /></Tap>
          </Animated.View>
          <Animated.View pointerEvents={full ? 'auto' : 'none'} accessibilityElementsHidden={!full} importantForAccessibility={full ? 'auto' : 'no-hide-descendants'} style={[{ position: 'absolute', left: SMALL + 14 * s, right: 56, top: 0, bottom: 0, justifyContent: 'center' }, late]}>
            <Pressable onPress={() => open(false)}>
              <Text numberOfLines={1} style={{ color: P.ink, fontSize: 17, fontWeight: '700' }}>{title}</Text>
              <Text numberOfLines={1} style={{ color: P.ink, fontSize: 13.5 }}>{artist}</Text>
            </Pressable>
          </Animated.View>
          <View style={{ flex: 1 }} />
          <View>
            <Animated.View pointerEvents={full ? 'none' : 'auto'} accessibilityElementsHidden={full} style={early}>
              <PlayerDots track={track} glyph={23} color={P.ink} style={round} />
            </Animated.View>
            <Animated.View pointerEvents={full ? 'auto' : 'none'} accessibilityElementsHidden={!full} importantForAccessibility={full ? 'auto' : 'no-hide-descendants'} style={[{ position: 'absolute' }, late]}>
              <Tap kind="button" radius={22} onPress={() => open(false)} accessibilityLabel={t('player.coverBack')} style={round}><Ionicons name="contract" size={20} color={P.ink} /></Tap>
            </Animated.View>
          </View>
        </View>
      </CloseZone>

      <Animated.View pointerEvents={full ? 'none' : 'box-none'} accessibilityElementsHidden={full} style={[{ position: 'absolute', left: L, width: 246 * s, top: 428 * s + up, height: 80 * s, justifyContent: 'flex-end' }, early]}>
        <View style={{ flexDirection: 'row', alignItems: 'center' }}>
          <View style={{ flex: 1 }}>
            <Text numberOfLines={long ? 2 : 1} style={{ color: P.light, fontSize: (long ? 18 : 23) * s, lineHeight: (long ? 22 : 29) * s, fontWeight: '800' }}>{title}</Text>
            <Text numberOfLines={1} style={{ color: P.light, opacity: 0.86, fontSize: 15.5 * s, lineHeight: 21 * s }}>{artist}</Text>
          </View>
          <Tap kind="button" radius={22} haptic="light" onPress={() => !idle && toggleLike(track.id)} accessibilityLabel="Like" accessibilityState={{ selected: isLiked }} style={{ width: 44, height: 44, alignItems: 'center', justifyContent: 'center' }}>
            <Ionicons name={isLiked ? 'heart' : 'heart-outline'} size={26} color={isLiked ? '#EC8A63' : P.light} />
          </Tap>
        </View>
      </Animated.View>
      <Animated.View pointerEvents={full ? 'none' : 'auto'} accessibilityElementsHidden={full} style={[{ position: 'absolute', left: L, width: 240 * s, top: 610 * s + up, height: 98 * s, justifyContent: 'center' }, early]}>
        {lines.length ? (
          <>
            {beside(i > 0 ? lines[i - 1].text : ' ')}
            <Text numberOfLines={2} style={[font, CUT, { color: i >= 0 ? P.sung : P.unsung, fontSize: 16.5 * s, lineHeight: 22 * s, marginVertical: 3 * s }]}>{part}</Text>
            {beside(lines[Math.max(0, i) + 1]?.text ?? ' ')}
          </>
        ) : plain ? (
          lyr.lyrics!.lines.filter((l) => l.text.trim()).slice(0, 3).map((l, k) => <React.Fragment key={k}>{beside(l.text)}</React.Fragment>)
        ) : null}
        {lyr.lyrics ? <Pressable onPress={() => open(true)} accessibilityRole="button" accessibilityLabel={t('player.openLyrics')} style={StyleSheet.absoluteFill} /> : null}
      </Animated.View>

      <Animated.View style={[{ position: 'absolute', left: L, width: 240 * s, top: 531 * s + up }, lower]}>
        <TimeLine scene={scene} s={s} t={clock} duration={duration} idle={idle} seekTo={seekTo} />
        <Times duration={duration} color={P.light} />
      </Animated.View>

      <View style={{ position: 'absolute', right: 5 * s, top: 446 * s + up }}><Volume s={s} P={P} /></View>
      <CloseZone>
        <View collapsable={false} style={{ position: 'absolute', right: 36 * s, top: 446 * s + up, width: 58 * s, height: 262 * s, alignItems: 'center', justifyContent: 'space-between' }}>
          {key('Shuffle', 44, toggleShuffle, shuffleIcon(shuffle ? P.past : P.light), shuffle)}
          {key('Previous', 44, prev, <SkipGlyph size={23} dir="back" color={P.light} />)}
          <Tap kind="button" radius={19 * s} haptic="light" onPress={togglePlay} hitSlop={3} accessibilityLabel={isPlaying ? 'Pause' : 'Play'} style={{ width: 58 * s, height: 58 * s, borderRadius: 19 * s, alignItems: 'center', justifyContent: 'center', backgroundColor: P.card, boxShadow: RAISED }}>
            {loading ? <ActivityIndicator color={P.ink} /> : <PlayPauseGlyph playing={isPlaying} size={28} color={P.ink} />}
          </Tap>
          {key('Next', 44, next, <SkipGlyph size={23} dir="forward" color={P.light} />)}
          {key(repeat === 'one' ? 'Repeat one' : 'Repeat', 44, cycleRepeat, repeatIcon(repeat, repeat !== 'off' ? P.past : P.light), repeat !== 'off')}
        </View>
      </CloseZone>
      <CloseZone>
        <View collapsable={false} style={{ position: 'absolute', alignSelf: 'center', bottom: foot, height: 52 * s, borderRadius: 26 * s, flexDirection: 'row', paddingHorizontal: 9 * s, backgroundColor: P.dock, boxShadow: RAISED }}>
          {small(t(full ? 'player.coverBack' : 'player.openLyrics'), () => !gone && open(!full), lyricsIcon(gone ? 'rgba(255,255,255,0.35)' : full ? P.glow : P.light))}
          {small(t('fx.title'), pickFx, <Ionicons name={fxOn ? 'headset' : 'headset-outline'} size={24} color={fxOn ? P.glow : P.light} />)}
          {small(t('queue.title'), () => setQueueOpen(true), queueIcon(P.light))}
        </View>
      </CloseZone>
      <QueueSheet visible={queueOpen} onClose={() => setQueueOpen(false)} />
    </View>
  );
}
