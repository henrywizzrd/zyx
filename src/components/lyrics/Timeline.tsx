// The time line of Edit lyrics (28/12), laid out like a video editor's: the playhead stands still in the middle and the
// song runs under it. Three rows: the lines, their words, the song itself. Drag anywhere to go through the song (it keeps
// rolling after a flick), pinch to zoom, tap a line to pick it; a picked line can be moved, made longer or shorter by its
// two grips, and its words moved one by one.
// Everything a finger does runs on the UI thread: a drag moves shared values, and the lines change once, when it ends.
// Only what is near the screen is mounted, so a long song costs the same as a short one.
import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { StyleSheet, View } from 'react-native';
import { GestureDetector, usePanGesture, usePinchGesture, useSimultaneousGestures, useTapGesture } from 'react-native-gesture-handler';
import Animated, { useAnimatedReaction, useAnimatedStyle, useSharedValue, withDecay, type SharedValue } from 'react-native-reanimated';
import { scheduleOnRN } from 'react-native-worklets';
import { wordsIn, type EditLine } from '../../music/lyricTime';
import { SmartImage } from '../Cover';
import type { PopLook } from '../kit/Popup';
import { Text } from '../T';
import type { SongClock } from './clock';
import { alpha, clock } from './parts';

const LINE_Y = 40, LINE_H = 46, WORD_Y = 98, WORD_H = 34, SONG_Y = 148, SONG_H = 56;
export const TIMELINE_H = 220;
const GRIP = 18;
const MIN = 0.3; // seconds a line is at least long
const K0 = 88; // points to a second
export type Drag = 'move' | 'from' | 'to' | 'word';
type Held = { on: boolean; from: number; to: number; lo: number; hi: number; w: number[] };
const NONE: Held = { on: false, from: 0, to: 0, lo: 0, hi: 0, w: [] };

export function Timeline({ look, c, lines, sel, locked, title, thumb, onPick, onDrag }: {
  look: PopLook;
  c: SongClock;
  lines: EditLine[];
  sel: number;
  locked: boolean; // while the song is tapped along: nothing here can be touched
  title: string;
  thumb?: string;
  onPick: (i: number) => void; // -1: an empty place
  onDrag: (kind: Drag, a: number, b: number, word: number) => void; // the picked line's new start and end, or a word's new start (a)
}) {
  const { pos, held, duration, seek, play } = c;
  const [K, setK] = useState(K0);
  const [W, setW] = useState(390);
  const k = useSharedValue(K0);
  const w = useSharedValue(390);
  useEffect(() => k.set(K), [K, k]);
  const one = sel >= 0 ? lines[sel] : undefined;
  const h = useSharedValue<Held>(NONE); // the picked line, for the finger
  const da = useSharedValue(0); // how far its start and its end have been dragged, in seconds
  const db = useSharedValue(0);
  const dw = useSharedValue(0); // and the word that is dragged
  const wi = useSharedValue(-1);
  const what = useSharedValue<'scrub' | Drag>('scrub');
  const p0 = useSharedValue(0);
  const k0 = useSharedValue(K0);
  const pinching = useSharedValue(false);
  React.useLayoutEffect(() => {
    h.set(one ? { on: true, from: one.t, to: one.end, lo: lines[sel - 1]?.end ?? 0, hi: lines[sel + 1]?.t ?? duration, w: one.w } : NONE);
    da.set(0);
    db.set(0);
    dw.set(0);
    wi.set(-1);
  }, [one, sel, lines, duration, h, da, db, dw, wi]);

  const pause = useCallback(() => play(false), [play]);
  const land = useCallback((t: number) => seek(t), [seek]);
  const drop = useCallback((kind: Drag, a: number, b: number, word: number) => onDrag(kind, a, b, word), [onDrag]);
  const tapped = useCallback(
    (x: number, y: number) => {
      const t = pos.get() + (x - W / 2) / K;
      const near = 6 / K;
      const i = y > LINE_Y - 8 && y < WORD_Y + WORD_H + 8 ? lines.findIndex((l) => t >= l.t - near && t <= l.end + near) : -1;
      onPick(i);
    },
    [lines, K, W, onPick, pos]
  );

  const pan = usePanGesture({
    enabled: !locked,
    maxPointers: 1,
    minDistance: 5,
    onBegin: (e) => {
      'worklet';
      // the finger stops a rolling time line
      if (held.get()) pos.set(pos.get());
      p0.set(pos.get());
      const s = h.get();
      const px = (t: number) => w.get() / 2 + (t - pos.get()) * k.get();
      what.set('scrub');
      if (!s.on) return;
      if (e.y > LINE_Y - 10 && e.y < WORD_Y - 4) {
        const a = px(s.from);
        const b = px(s.to);
        if (e.x > a - GRIP - 10 && e.x < a + 8) what.set('from');
        else if (e.x < b + GRIP + 10 && e.x > b - 8) what.set('to');
        else if (e.x >= a && e.x <= b) what.set('move');
      } else if (e.y >= WORD_Y - 4 && e.y < WORD_Y + WORD_H + 10) {
        for (let i = 0; i < s.w.length; i++) if (e.x >= px(s.w[i]) - 3 && e.x < px(s.w[i + 1] ?? s.to)) {
          what.set('word');
          wi.set(i);
        }
      }
    },
    onActivate: () => {
      'worklet';
      held.set(true);
      scheduleOnRN(pause);
    },
    onUpdate: (e) => {
      'worklet';
      if (pinching.get()) return;
      const d = e.translationX / k.get();
      const s = h.get();
      const kind = what.get();
      if (kind === 'scrub') pos.set(Math.max(0, Math.min(duration, p0.get() - d)));
      else if (kind === 'move') {
        const m = Math.max(s.lo - s.from, Math.min(s.hi - s.to, d));
        da.set(m);
        db.set(m);
      } else if (kind === 'from') da.set(Math.max(s.lo - s.from, Math.min(s.to - MIN - s.from, d)));
      else if (kind === 'to') db.set(Math.min(s.hi - s.to, Math.max(s.from + MIN - s.to, d)));
      else {
        const i = wi.get();
        dw.set(Math.max((i ? s.w[i - 1] + 0.06 : s.lo) - s.w[i], Math.min((s.w[i + 1] ?? s.to) - 0.06 - s.w[i], d)));
      }
    },
    onDeactivate: (e) => {
      'worklet';
      const kind = what.get();
      const s = h.get();
      if (kind === 'scrub') {
        if (Math.abs(e.velocityX) > 120 && !pinching.get()) {
          pos.set(withDecay({ velocity: -e.velocityX / k.get(), clamp: [0, duration], deceleration: 0.996 }, (ok) => {
            if (!ok) return;
            held.set(false);
            scheduleOnRN(land, pos.get());
          }));
        } else {
          held.set(false);
          scheduleOnRN(land, pos.get());
        }
        return;
      }
      held.set(false);
      if (kind === 'word') scheduleOnRN(drop, kind, s.w[wi.get()] + dw.get(), 0, wi.get());
      else scheduleOnRN(drop, kind, s.from + da.get(), s.to + db.get(), -1);
    },
  });
  const tap = useTapGesture({
    enabled: !locked,
    maxDuration: 260,
    onDeactivate: (e) => {
      'worklet';
      if (e.canceled) return;
      if (held.get()) {
        // a tap on a rolling time line only stops it
        held.set(false);
        pos.set(pos.get());
        scheduleOnRN(land, pos.get());
      } else scheduleOnRN(tapped, e.x, e.y);
    },
  });
  const zoom = useCallback((v: number) => setK(v), []);
  const pinch = usePinchGesture({
    enabled: !locked,
    onActivate: () => {
      'worklet';
      pinching.set(true);
      k0.set(k.get());
    },
    onUpdate: (e) => {
      'worklet';
      const v = Math.round(Math.max(24, Math.min(180, k0.get() * e.scale)) / 3) * 3;
      if (v !== k.get()) scheduleOnRN(zoom, v);
    },
    onFinalize: () => {
      'worklet';
      pinching.set(false);
    },
  });
  const gesture = useSimultaneousGestures(pan, tap, pinch);

  // what is mounted: the lines and seconds within a screen of the playhead
  const page = Math.max(2, W / K); // seconds on screen
  const [at, setAt] = useState(() => Math.round(pos.get() / (page / 2)));
  useAnimatedReaction(
    () => Math.round(pos.get() / (page / 2)),
    (v, b) => {
      if (v !== b) scheduleOnRN(setAt, v);
    },
    [page]
  );
  const mid = at * (page / 2);
  const lo = mid - page * 1.3;
  const hi = mid + page * 1.3;
  const track = useAnimatedStyle(() => ({ transform: [{ translateX: w.get() / 2 - pos.get() * K }] }));
  const step = K > 110 ? 1 : K > 40 ? 2 : 5;
  const secs = useMemo(() => {
    const out: number[] = [];
    for (let s = Math.max(0, Math.floor(lo / step) * step); s <= Math.min(duration, hi); s += step) out.push(s);
    return out;
  }, [lo, hi, step, duration]);
  const back = look.dark ? 'rgba(0,0,0,0.42)' : 'rgba(0,0,0,0.06)';
  const shown = lines.map((l, i) => ({ l, i })).filter(({ l }) => l.end > lo && l.t < hi);

  return (
    <GestureDetector gesture={gesture}>
      <View
        collapsable={false}
        onLayout={(e) => {
          setW(e.nativeEvent.layout.width);
          w.set(e.nativeEvent.layout.width);
        }}
        style={{ height: TIMELINE_H, overflow: 'hidden', backgroundColor: back }}
      >
        <Animated.View style={[{ position: 'absolute', left: 0, top: 0, bottom: 0, width: 1 }, track]}>
          {secs.map((s) => (
            <React.Fragment key={s}>
              <Text style={{ position: 'absolute', left: s * K - 24, top: 8, width: 48, textAlign: 'center', color: look.soft, fontSize: 11, fontVariant: ['tabular-nums'] }}>{clock(s)}</Text>
              <View style={{ position: 'absolute', left: (s + step / 2) * K - 1.5, top: 15, width: 3, height: 3, borderRadius: 1.5, backgroundColor: alpha(look.soft, 0.6) }} />
            </React.Fragment>
          ))}
          <SongRow look={look} from={Math.max(0, lo)} to={Math.min(duration, hi)} end={duration} K={K} title={title} thumb={thumb} />
          {shown.map(({ l, i }) => (i === sel ? <Picked key={`p${i}`} l={l} K={K} look={look} da={da} db={db} dw={dw} wi={wi} /> : <Block key={i} l={l} K={K} look={look} />))}
        </Animated.View>
        <View pointerEvents="none" style={{ position: 'absolute', left: '50%', top: 30, bottom: 10, width: 2, marginLeft: -1, borderRadius: 1, backgroundColor: look.edge ? '#D63A42' : look.ink, boxShadow: `0px 0px 0px 1px ${alpha(look.sheet, 0.5)}` }} />
      </View>
    </GestureDetector>
  );
}

const Block = React.memo(function Block({ l, K, look }: { l: EditLine; K: number; look: PopLook }) {
  const words = wordsIn(l.text);
  return (
    <>
      <View style={[styles.line, { left: l.t * K, width: Math.max(12, (l.end - l.t) * K - 2), backgroundColor: look.edge ? look.fill : alpha(look.ink, 0.86) }, look.edge]}>
        <Text numberOfLines={1} style={{ color: look.edge ? look.ink : look.sheet, fontSize: 13, fontWeight: '600' }}>{l.text}</Text>
      </View>
      {words.map((x, j) => (
        <View key={j} style={[styles.word, { left: l.w[j] * K, width: Math.max(8, ((l.w[j + 1] ?? l.end) - l.w[j]) * K - 2), backgroundColor: alpha(look.ink, 0.16) }]}>
          <Text numberOfLines={1} ellipsizeMode="clip" style={{ color: look.ink, fontSize: 12, fontWeight: '600' }}>{x}</Text>
        </View>
      ))}
    </>
  );
});

// The picked line follows the finger without React
function Picked({ l, K, look, da, db, dw, wi }: { l: EditLine; K: number; look: PopLook; da: SharedValue<number>; db: SharedValue<number>; dw: SharedValue<number>; wi: SharedValue<number> }) {
  const words = wordsIn(l.text);
  const { t, end } = l;
  // absolute, and only this one box: its width may follow the finger
  const box = useAnimatedStyle(() => ({ left: (t + da.get()) * K, width: Math.max(12, (end + db.get() - t - da.get()) * K - 2) }));
  const grip = { position: 'absolute' as const, top: 0, bottom: 0, width: GRIP + 1, backgroundColor: look.accent, alignItems: 'center' as const, justifyContent: 'center' as const };
  return (
    <>
      <Animated.View style={[{ position: 'absolute', top: LINE_Y, height: LINE_H, justifyContent: 'center', backgroundColor: look.accent, zIndex: 2 }, box]}>
        <Text numberOfLines={1} style={{ color: look.onAccent, fontSize: 13, fontWeight: '600', paddingHorizontal: 8 }}>{l.text}</Text>
        <View style={[grip, { left: -GRIP, borderTopLeftRadius: 9, borderBottomLeftRadius: 9 }]}><View style={{ width: 2.5, height: 17, borderRadius: 1.5, backgroundColor: look.onAccent }} /></View>
        <View style={[grip, { right: -GRIP, borderTopRightRadius: 9, borderBottomRightRadius: 9 }]}><View style={{ width: 2.5, height: 17, borderRadius: 1.5, backgroundColor: look.onAccent }} /></View>
      </Animated.View>
      {words.map((x, j) => <PickedWord key={`${j}:${words.length}`} text={x} j={j} from={l.w[j]} to={l.w[j + 1] ?? l.end} last={j === words.length - 1} t={t} end={end} K={K} look={look} da={da} db={db} dw={dw} wi={wi} />)}
    </>
  );
}
function PickedWord({ text, j, from, to, last, t, end, K, look, da, db, dw, wi }: { text: string; j: number; from: number; to: number; last: boolean; t: number; end: number; K: number; look: PopLook; da: SharedValue<number>; db: SharedValue<number>; dw: SharedValue<number>; wi: SharedValue<number> }) {
  const st = useAnimatedStyle(() => {
    const a = t + da.get();
    const k = (end + db.get() - a) / Math.max(0.01, end - t);
    const x = a + (from - t) * k + (wi.get() === j ? dw.get() : 0);
    const y = a + (to - t) * k + (!last && wi.get() === j + 1 ? dw.get() : 0);
    return { left: x * K, width: Math.max(8, (y - x) * K - 2) };
  });
  return (
    <Animated.View style={[styles.word, { backgroundColor: alpha(look.ink, 0.36) }, st]}>
      <Text numberOfLines={1} ellipsizeMode="clip" style={{ color: look.ink, fontSize: 12, fontWeight: '600' }}>{text}</Text>
    </Animated.View>
  );
}

// the song: its cover repeated along the line, like a clip's frames
const SongRow = React.memo(function SongRow({ look, from, to, end, K, title, thumb }: { look: PopLook; from: number; to: number; end: number; K: number; title: string; thumb?: string }) {
  const a = Math.floor((from * K) / SONG_H);
  const n = Math.max(0, Math.min(40, Math.ceil((to * K) / SONG_H) - a));
  return (
    <View style={{ position: 'absolute', left: 0, top: SONG_Y, width: Math.max(1, end * K), height: SONG_H, borderRadius: 9, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: look.fill }}>
      {thumb ? Array.from({ length: n }, (_, i) => <View key={a + i} style={{ position: 'absolute', left: (a + i) * SONG_H, top: 0, width: SONG_H, height: SONG_H, opacity: 0.6 }}><SmartImage url={thumb} size={120} style={StyleSheet.absoluteFill} /></View>) : null}
      <View style={{ position: 'absolute', left: 8, top: 8, borderRadius: 7, paddingHorizontal: 8, paddingVertical: 3, backgroundColor: 'rgba(0,0,0,0.62)' }}>
        <Text numberOfLines={1} style={{ color: '#FFFFFF', fontSize: 12, fontWeight: '600', maxWidth: 260 }}>{title}</Text>
      </View>
    </View>
  );
});

const styles = StyleSheet.create({
  line: { position: 'absolute', top: LINE_Y, height: LINE_H, borderRadius: 9, borderCurve: 'continuous', paddingHorizontal: 10, justifyContent: 'center', overflow: 'hidden' },
  word: { position: 'absolute', top: WORD_Y, height: WORD_H, borderRadius: 7, borderCurve: 'continuous', paddingHorizontal: 4, justifyContent: 'center', overflow: 'hidden' },
});
