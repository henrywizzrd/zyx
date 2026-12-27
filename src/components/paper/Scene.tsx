// The Paper style's pictures (27/12, Tyson; approved mock "ZYX theme giấy xếp lớp"): a frame of cut paper sheets lying one
// over another. Every sheet is a finished picture with its own shadow (layers.ts, assets/paper), so nothing is drawn while
// it moves: only transforms change, on the UI thread. The mock is 368 wide; everything here is in its numbers times s.
//   HomeScene    the top of Home, and the sheets under it that the page goes on over
//   PageScene    the same for Library, a playlist, Search, Settings and Live, each with its own picture (27/12)
//   PaperGround  the still sheets behind every other page
//   PaperLayers  the picture alone (HomeScene, PaperPlayer)
//   Fish, Mark   the fish of the sea scene; the boat or the bird
import React, { useContext, useEffect, useState, useSyncExternalStore } from 'react';
import { Image, StatusBar, StyleSheet, View } from 'react-native';
import Animated, { cancelAnimation, useAnimatedReaction, useAnimatedStyle, useDerivedValue, useReducedMotion, useSharedValue, type SharedValue } from 'react-native-reanimated';
import { scheduleOnRN } from 'react-native-worklets';
import { runLoop } from '../../nav/motion';
import { useNavStack } from '../../nav/Nav';
import { TabFadeCtx } from '../tabFade';
import { useFxClock } from '../fxClock';
import { useScreenSize } from '../ScreenSize';
import { PAPER, skinMode, type PaperScene } from '../../theme/skin';
import { PAPER_IMG, PAPER_LANDS, PAPER_PAGES, PAPER_VIEWS, type PaperLand, type PaperLayer, type PaperView } from './layers';

export const PAPER_W = 368;
export const HOME_TOP = 52; // where the mock's header row starts
export const HOME_BODY = 290; // where its first cards start
const LOOP = 40 * Math.PI; // seconds: every sine below comes back to its start after this long, so the clock can loop
export type Clock = SharedValue<number>;

// Seconds for the pictures, in steps of 1/30 s: slow swaying does not need more, and a weak phone gets half the work
export function usePaperClock(on: boolean): Clock {
  const c = useFxClock(LOOP * 1000, on);
  return useDerivedValue(() => Math.floor(c.value * LOOP * 30) / 30);
}

// The player's own clock: the one above rests while the player covers the app
export function usePaperStageClock(on: boolean): Clock {
  const c = useSharedValue(0);
  const reduced = useReducedMotion();
  useEffect(() => {
    if (on && !reduced) runLoop(c, LOOP * 1000);
    return () => cancelAnimation(c);
  }, [on, reduced, c]);
  return useDerivedValue(() => Math.floor(c.value * LOOP * 30) / 30);
}

const pic = (name: string) => PAPER_IMG[name];

// y: the page's scroll (negative while it is pulled down). lift: how far the front of the picture goes up (the player's
// lyrics); what lies deeper goes less
const Sheet = React.memo(function Sheet({ l, s, dy, t, y, lift }: { l: PaperLayer; s: number; dy: number; t: Clock; y?: SharedValue<number>; lift?: SharedValue<number> }) {
  const { z, sway, bob, p, sky, page, rock } = l;
  const st = useAnimatedStyle(() => {
    const sc = y ? y.value : 0;
    const Y = page ? -sc : sky ? 0 : Math.max(0, -sc) + Math.max(0, sc) * (1 - z) * 0.32;
    const up = lift && !sky ? lift.value * (0.35 + 0.65 * z) : 0;
    const x = Math.sin(t.value * 0.8 + p) * sway * s;
    const b = Math.sin(t.value * 1.15 + p * 1.7) * bob * s;
    return { transform: [{ translateX: x }, { translateY: Y + b - up }, { rotate: rock ? `${Math.sin(t.value * 1.1) * 1.1}deg` : '0deg' }] };
  });
  const box = { position: 'absolute' as const, left: l.x! * s, top: sky ? 0 : l.y! * s + dy, width: l.w! * s, height: l.h! * s };
  if (l.fall) return <Animated.View style={[box, { overflow: 'hidden' }, st]}><Water l={l} s={s} t={t} /></Animated.View>;
  return <Animated.Image source={pic(l.f!)} fadeDuration={0} resizeMode="stretch" style={[box, st]} />;
});

// the waterfall: threads of paper that come round every 120 points
function Water({ l, s, t }: { l: PaperLayer; s: number; t: Clock }) {
  const turns = l.w! > 50 ? 54 : 48;
  const st = useAnimatedStyle(() => ({ transform: [{ translateY: (((t.value / LOOP) * turns) % 1) * 120 * s - 120 * s }] }));
  return <Animated.Image source={pic(l.f!)} fadeDuration={0} resizeMode="stretch" style={[{ width: l.w! * s, height: l.ih! * s }, st]} />;
}

const FW = 112;
const FH = 72;
export function Fish({ kind, x, y, k, s, t, p }: { kind: string; x: number; y: number; k: number; s: number; t: Clock; p: number }) {
  const w = FW * k * s;
  const h = FH * k * s;
  const swim = useAnimatedStyle(() => ({ transform: [{ translateX: Math.sin(t.value * 0.8 + p) * 12 * s }, { translateY: Math.sin(t.value * 1.15 + p * 1.7) * 2.5 * s }] }));
  const film = useAnimatedStyle(() => {
    const i = Math.floor((((t.value * 3) / (2 * Math.PI) + p) % 1) * 24);
    return { transform: [{ translateX: -(i % 6) * w }, { translateY: -Math.floor(i / 6) * h }] };
  });
  return (
    <Animated.View style={[{ position: 'absolute', left: x * s, top: y * s, width: w, height: h, overflow: 'hidden' }, swim]}>
      <Animated.Image source={pic(`fish-${kind}`)} fadeDuration={0} resizeMode="stretch" style={[{ width: w * 6, height: h * 4 }, film]} />
    </Animated.View>
  );
}

// a fish of the picture itself (Library): it goes up with its sheet when the page scrolls
function Drift({ l, s, dy, t, y }: { l: PaperLayer; s: number; dy: number; t: Clock; y?: SharedValue<number> }) {
  const st = useAnimatedStyle(() => {
    const sc = y ? y.value : 0;
    return { transform: [{ translateY: dy + Math.max(0, -sc) + Math.max(0, sc) * (1 - l.z) * 0.32 }] };
  });
  return (
    <Animated.View pointerEvents="none" style={[StyleSheet.absoluteFill, st]}>
      <Fish kind={l.fish!} x={l.x!} y={l.y!} k={l.k!} s={s} t={t} p={l.p} />
    </Animated.View>
  );
}

// children: what hangs in the picture (the player's cover), at its place between the sheets
export function PaperLayers({ scene, page, s, dy, t, y, lift, children }: { scene: PaperScene; page: PaperView; s: number; dy: number; t: Clock; y?: SharedValue<number>; lift?: SharedValue<number>; children?: React.ReactNode }) {
  const c = PAPER[scene];
  const { layers: all, tall: high } = PAPER_VIEWS[scene][page];
  const roll = useAnimatedStyle(() => ({ transform: [{ translateY: y ? -Math.max(0, y.value) : 0 }] }));
  const tall = high * s + Math.max(0, dy) + 400;
  return (
    <>
      <Animated.View pointerEvents="box-none" style={[{ position: 'absolute', left: 0, right: 0, top: 0, height: tall }, roll]}>
        <View pointerEvents="none" style={{ position: 'absolute', left: 0, right: 0, top: -900, bottom: 0, backgroundColor: c.mat }} />
        <View pointerEvents="box-none" style={{ position: 'absolute', left: 14, right: 14, top: 14, bottom: 0, borderTopLeftRadius: 38, borderTopRightRadius: 38, overflow: 'hidden', backgroundColor: c.sky }}>
          <View pointerEvents="box-none" style={{ position: 'absolute', left: -14, top: -14, right: -14, bottom: 0 }}>
            {all.map((l, i) => (l.page ? null : l.cover ? <React.Fragment key="cover">{children}</React.Fragment> : l.fish ? <Drift key={`fish${i}`} l={l} s={s} dy={dy} t={t} y={y} /> : <View key={l.f} pointerEvents="none" style={StyleSheet.absoluteFill}><Sheet l={l} s={s} dy={dy} t={t} y={y} lift={lift} /></View>))}
          </View>
          <View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderTopLeftRadius: 38, borderTopRightRadius: 38, boxShadow: 'inset 0px 10px 14px -4px rgba(0,0,0,0.42), inset 8px 0px 12px -6px rgba(0,0,0,0.3), inset -5px 0px 9px -5px rgba(0,0,0,0.2)' }]} />
        </View>
      </Animated.View>
      <View pointerEvents="none" style={StyleSheet.absoluteFill}>
        {all.map((l, i) => (l.page ? <Sheet key={l.f} l={l} s={s} dy={dy} t={t} y={y} lift={lift} /> : null))}
      </View>
    </>
  );
}

// One sheet of the page: its cut edge (with what stands on it), and the plain paper below
export const Land = React.memo(function Land({ l, s, top, below, t, y }: { l: PaperLand; s: number; top: number; below: number; t?: Clock; y?: SharedValue<number> }) {
  const st = useAnimatedStyle(() =>
    t ? { transform: [{ translateX: Math.sin(t.value * 0.8 + l.p) * l.sway * s }, { translateY: Math.sin(t.value * 1.15 + l.p * 1.7) * l.bob * s - (y ? y.value : 0) }] } : {}
  );
  return (
    <Animated.View pointerEvents="none" style={[{ position: 'absolute', left: l.x * s, width: l.w * s, top }, st]}>
      <View style={{ position: 'absolute', left: 0, right: 0, top: (l.dy + l.h) * s - 1, height: Math.max(0, below - (l.dy + l.h) * s), backgroundColor: l.c }} />
      <Image source={pic(l.f)} fadeDuration={0} resizeMode="stretch" style={{ position: 'absolute', left: 0, right: 0, top: l.dy * s, height: l.h * s }} />
    </Animated.View>
  );
});

// ---- where Home's sections stand, so that a new sheet starts at each one (written by HomeScreen as it lays out)
let marks: { base: number; at: Record<string, number> } = { base: 0, at: {} };
let sorted: number[] = [];
const subs = new Set<() => void>();
export function markSection(id: string | null, y: number | null) {
  if (id === null) {
    if (marks.base === y) return;
    marks = { ...marks, base: y ?? 0 };
  } else {
    if (marks.at[id] === (y ?? undefined)) return;
    const at = { ...marks.at };
    if (y === null) delete at[id];
    else at[id] = y;
    marks = { ...marks, at };
  }
  sorted = Object.values(marks.at).map((v) => v + marks.base).sort((a, b) => a - b);
  subs.forEach((f) => f());
}
const watch = (f: () => void) => {
  subs.add(f);
  return () => {
    subs.delete(f);
  };
};

export const usePaperScale = () => {
  const { width, height } = useScreenSize();
  return Math.min(width, height) / PAPER_W;
};

// The phone's clock lies on the cream frame: dark letters, until the dark sheets come up under it
function DarkClock({ y, until, page }: { y: SharedValue<number>; until: number; page?: boolean }) {
  const fade = useContext(TabFadeCtx);
  const under = useNavStack().length > 0; // a page lies over the tab
  const [dark, setDark] = useState(false);
  useAnimatedReaction(
    () => y.value < until && (!fade || fade.value > 0.5),
    (v, was) => {
      if (v !== was) scheduleOnRN(setDark, v);
    }
  );
  return dark && (page || !under) ? <StatusBar barStyle="dark-content" /> : null;
}

// The picture of another page and the sheets below it. dy: how far the page's header row stands under the mock's.
// page: it is a page of the stack, not a tab. on: false while the picture is put away (Search while you type)
export function PageScene({ view, y, dy, page, on = true, children }: { view: Exclude<PaperView, 'home' | 'play' | 'feed'>; y: SharedValue<number>; dy: number; page?: boolean; on?: boolean; children?: React.ReactNode }) {
  const scene = skinMode.look.scene ?? 'sea';
  const s = usePaperScale();
  const { height: H } = useScreenSize();
  const t = usePaperClock(on);
  const { tops, tall } = PAPER_VIEWS[scene][view];
  const lands = PAPER_LANDS[scene];
  const away = tall * s + dy + 40;
  const hide = useAnimatedStyle(() => ({ opacity: y.value > away ? 0 : 1 }));
  return (
    <View pointerEvents="none" style={[StyleSheet.absoluteFill, { overflow: 'hidden', backgroundColor: lands[tops.length - 1].c }]}>
      {on && !(view === 'lib' && scene === 'sea') ? <DarkClock y={y} until={tall * s - 110} page={page} /> : null}
      <Animated.View style={[StyleSheet.absoluteFill, hide]}>
        <PaperLayers scene={scene} page={view} s={s} dy={dy} t={t} y={y}>{children ? <Hung t={t} y={y} s={s} dy={dy} swing={view === 'live'}>{children}</Hung> : null}</PaperLayers>
      </Animated.View>
      {tops.map((v, i) => (
        <Land key={i} l={lands[i]} s={s} top={v * s + dy} below={i + 1 < tops.length ? (tops[i + 1] - v + 120) * s : H * 1.6} t={t} y={y} />
      ))}
    </View>
  );
}

// What hangs between the sheets: a playlist's cover (it sways) or Live's sign (it swings from its ropes)
function Hung({ t, y, s, dy, swing, children }: { t: Clock; y: SharedValue<number>; s: number; dy: number; swing: boolean; children: React.ReactNode }) {
  const st = useAnimatedStyle(() => ({
    transform: [
      { translateX: swing ? 0 : Math.sin(t.value * 0.8 + 1) * 3 * s },
      { translateY: dy + Math.max(0, -y.value) + Math.max(0, y.value) * 0.16 + (swing ? 0 : Math.sin(t.value * 1.15 + 1.7) * 3 * s) },
      { rotate: swing ? `${Math.sin(t.value * 0.9) * 1.6}deg` : '0deg' },
    ],
  }));
  return <Animated.View pointerEvents="none" style={[StyleSheet.absoluteFill, { transformOrigin: '50% 0%' }, st]}>{children}</Animated.View>;
}

// A picture in a cream frame, hung in the page's own (a playlist)
export function HungCover({ children }: { children: React.ReactNode }) {
  const s = usePaperScale();
  const c = PAPER[skinMode.look.scene ?? 'sea'];
  return (
    <View style={{ position: 'absolute', left: 89 * s, top: 70 * s, width: 190 * s, height: 190 * s, padding: 11 * s, borderRadius: 3 * s, backgroundColor: c.card, boxShadow: '0px 1px 1px rgba(0,0,0,0.3), 0px 9px 16px rgba(0,0,0,0.45)' }}>
      <View style={{ flex: 1, overflow: 'hidden', backgroundColor: c.land[1] }}>
        {children}
        <View style={[StyleSheet.absoluteFill, { boxShadow: 'inset 0px 5px 9px rgba(0,0,0,0.5), inset 3px 0px 6px rgba(0,0,0,0.3)' }]} />
      </View>
    </View>
  );
}
export function HungSign() {
  const s = usePaperScale();
  return (
    <>
      {[104, 260].map((x) => <View key={x} style={{ position: 'absolute', left: x * s, top: -700, width: 4 * s, height: 700 - 118 * s, backgroundColor: '#6b4a2c' }} />)}
      <Image source={pic('sign')} fadeDuration={0} style={{ position: 'absolute', left: 54 * s, top: -120 * s, width: 260 * s, height: 449.6 * s }} />
    </>
  );
}

// y: Home's scroll. rowTop: where the page's header row starts. sections: false on the Feed, which has none
export function HomeScene({ scene, y, rowTop, sections, on }: { scene: PaperScene; y: SharedValue<number>; rowTop: number; sections: boolean; on: boolean }) {
  const s = usePaperScale();
  const { height: H } = useScreenSize();
  const t = usePaperClock(on);
  const dy = rowTop - HOME_TOP * s;
  const rows = useSyncExternalStore(watch, () => sorted);
  const lands = sections ? PAPER_PAGES[scene].home.lands : PAPER_LANDS[scene];
  const view: PaperView = sections ? 'home' : 'feed'; // the Feed has a lighthouse and paper boats, or birds with letters
  const plain = PAPER_VIEWS[scene][view].tops;
  const body = HOME_BODY * s + dy;
  const tops = lands.map((l, i) => (i === 0 ? l.y * s + dy : sections ? (rows[i] !== undefined ? body + rows[i] - 27 * s : -1) : plain[i] * s + dy));
  const shown = tops.map((v, i) => ({ v, i })).filter((x) => x.v >= 0);
  const last = lands[shown[shown.length - 1].i];
  const away = body + 40; // the picture is off the screen: not drawn any more
  const hide = useAnimatedStyle(() => ({ opacity: y.value > away ? 0 : 1 }));
  return (
    <View pointerEvents="none" style={[StyleSheet.absoluteFill, { overflow: 'hidden', backgroundColor: last.c }]}>
      <DarkClock y={y} until={170} />
      <Animated.View style={[StyleSheet.absoluteFill, hide]}>
        <PaperLayers scene={scene} page={view} s={s} dy={dy} t={t} y={y} />
      </Animated.View>
      {shown.map(({ v, i }, n) => {
        const next = shown[n + 1];
        const deco = sections && scene === 'sea' && (i === 2 || i === 4);
        const Y = v / s;
        return (
          <React.Fragment key={i}>
            {deco ? (
              <Swim y={y}>
                <Fish kind={i === 2 ? 'a' : 'b'} x={i === 2 ? 152 : 202} y={Y + (i === 2 ? -67 : -76)} k={0.97} s={s} t={t} p={1.6} />
                <Fish kind={i === 2 ? 'b' : 'a'} x={i === 2 ? 258 : 148} y={Y + (i === 2 ? -66 : -74)} k={0.53} s={s} t={t} p={1} />
                <Fish kind={i === 2 ? 'b' : 'a'} x={i === 2 ? 288 : 112} y={Y + (i === 2 ? -44 : -52)} k={0.46} s={s} t={t} p={1.3} />
              </Swim>
            ) : null}
            <Land l={lands[i]} s={s} top={v} below={next ? next.v - v + 120 * s : H * 1.6} t={t} y={y} />
          </React.Fragment>
        );
      })}
    </View>
  );
}
function Swim({ y, children }: { y: SharedValue<number>; children: React.ReactNode }) {
  const st = useAnimatedStyle(() => ({ transform: [{ translateY: -y.value }] }));
  return <Animated.View style={[StyleSheet.absoluteFill, st]}>{children}</Animated.View>;
}

// Behind every other page: the lower sheets alone, still
export const PaperGround = React.memo(function PaperGround({ scene }: { scene: PaperScene }) {
  const { width: W, height: H } = useScreenSize();
  const s = Math.max(W / PAPER_W, 1);
  const L = PAPER_LANDS[scene];
  const at: [number, number][] = [[1, 0.13], [3, 0.42], [5, 0.72]];
  return (
    <View pointerEvents="none" style={[StyleSheet.absoluteFill, { overflow: 'hidden', backgroundColor: L[0].c }]}>
      {at.map(([i, k], n) => (
        <Land key={i} l={L[i]} s={s} top={H * k} below={H * ((at[n + 1]?.[1] ?? 1) - k) + 60} />
      ))}
    </View>
  );
});

// The boat (sea) or the bird (forest). Its foot is the middle of the lower edge
export function Mark({ scene, w, t }: { scene: PaperScene; w: number; t: Clock }) {
  const flap = useAnimatedStyle(() => ({ transform: [{ scaleY: 0.35 + 0.65 * Math.sin(t.value * 3 + 1.2) }] }));
  const k = w / 56;
  if (scene === 'sea') return <Image source={pic('boat')} fadeDuration={0} style={{ width: w, height: 54 * k }} />;
  const wing = (name: string, x: number) => (
    <Animated.Image source={pic(name)} fadeDuration={0} style={[{ position: 'absolute', left: x * k, top: 13 * k, width: 20 * k, height: 32 * k, transformOrigin: '50% 84%' }, flap]} />
  );
  return (
    <View style={{ width: w, height: 54 * k }}>
      {wing('wing-far', 24)}
      <Image source={pic('bird')} fadeDuration={0} style={{ position: 'absolute', left: 6 * k, top: 29 * k, width: 46 * k, height: 24 * k }} />
      {wing('wing-near', 20)}
    </View>
  );
}

// The picture at rest, as small as asked (the Theme page's drawings)
export const PaperArt = React.memo(function PaperArt({ scene, width, height, radius }: { scene: PaperScene; width: number; height: number; radius: number }) {
  const s = width / PAPER_W;
  const c = PAPER[scene];
  const { layers, lands } = PAPER_PAGES[scene].home;
  const put = (l: PaperLayer, i: number) => (l.fall || !l.f ? null : <Image key={i} source={pic(l.f)} fadeDuration={0} resizeMode="stretch" style={{ position: 'absolute', left: l.x! * s, top: l.y! * s, width: l.w! * s, height: l.h! * s }} />);
  const block = (key: string, x: number, y: number, w: number, h: number, r: number, bg: string) => <View key={key} style={{ position: 'absolute', left: x * s, top: y * s, width: w * s, height: h * s, borderRadius: r * s, backgroundColor: bg, boxShadow: '0px 1px 2px rgba(0,0,0,0.4)' }} />;
  const H = height / s;
  return (
    <View pointerEvents="none" style={{ width, height, borderRadius: radius, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: c.mat }}>
      <View style={{ position: 'absolute', left: 14 * s, right: 14 * s, top: 14 * s, height: 320 * s, borderTopLeftRadius: 38 * s, borderTopRightRadius: 38 * s, overflow: 'hidden' }}>
        <View style={{ position: 'absolute', left: -14 * s, top: -14 * s, width, height }}>{layers.map((l, i) => (l.page ? null : put(l, i)))}</View>
      </View>
      {layers.map((l, i) => (l.page ? put(l, i) : null))}
      {lands.slice(0, 4).map((l, i) => <Land key={l.f} l={l} s={s} top={(l.y + i * 14) * s} below={300 * s} />)}
      {[0, 1, 2, 3].map((i) => block(`c${i}`, 18 + (i % 2) * 171, 292 + (i >> 1) * 72, 161, 62, 10, c.tones[i]))}
      {[0, 1, 2].map((i) => block(`p${i}`, 18 + i * 140, 486, 126, 126, 10, i % 2 ? c.rim : c.sung))}
      {block('mini', 18, H - 148, 332, 56, 28, c.dock)}
      {block('tabs', 18, H - 82, 260, 62, 31, c.dock)}
      {block('find', 288, H - 82, 62, 62, 31, c.dock)}
    </View>
  );
});
