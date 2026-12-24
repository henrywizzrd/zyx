// The shelf of Appearance and of the Player page (25/12; it took over from ThemeShelf of 23/12): small drawings side by
// side, swipe through them. Swiping only looks; the page's button puts the look on.
import React, { useCallback, useEffect, useImperativeHandle, useMemo, useRef, useState } from 'react';
import { Platform, StyleSheet, View } from 'react-native';
import Animated, { interpolate, useAnimatedReaction, useAnimatedScrollHandler, useAnimatedStyle, useReducedMotion, useSharedValue } from 'react-native-reanimated';
import { scheduleOnRN } from 'react-native-worklets';
import { Tap } from './Tap';
import { useScreenSize } from './ScreenSize';
import { hapticTick } from './haptics';

const Card = React.memo(function Card({ i, x, step, w, h, line, label, on, onPress, children }: {
  i: number; x: { value: number }; step: number; w: number; h: number; line: string; label: string; on: boolean; onPress: (i: number) => void; children: React.ReactNode;
}) {
  const st = useAnimatedStyle(() => {
    const d = Math.min(1, Math.abs(x.value / step - i));
    return { opacity: 1 - 0.45 * d, transform: [{ scale: interpolate(d, [0, 1], [1, 0.87]) }] };
  });
  const radius = Math.round(w * 0.15);
  return (
    <Animated.View style={[{ width: step, alignItems: 'center' }, st]}>
      <Tap kind="card" radius={radius} onPress={() => onPress(i)} accessibilityRole="radio" accessibilityState={{ selected: on }} accessibilityLabel={label} style={{ width: w, height: h, borderRadius: radius }}>
        {children}
        <View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderRadius: radius, borderCurve: 'continuous', borderWidth: StyleSheet.hairlineWidth, borderColor: line }]} />
      </Tap>
    </Animated.View>
  );
});

export type ShelfHandle = { go: (i: number) => void };
export function LookShelf({ n, start, w, h, gap = 10, bleed, line, mid, onMid, label, render, ref }: {
  n: number;
  start: number; // the one in the middle when the page opens
  w: number;
  h: number;
  gap?: number;
  bleed: number; // the page's side padding: the shelf runs over it to the edges
  line: string;
  mid: number;
  onMid: (i: number) => void;
  label: (i: number) => string;
  render: (i: number) => React.ReactNode;
  ref?: React.Ref<ShelfHandle>;
}) {
  const { width } = useScreenSize();
  const reduced = useReducedMotion();
  const [view, setView] = useState(Math.min(width, 520));
  const step = w + gap;
  const side = (view - step) / 2;
  const list = useRef<Animated.ScrollView>(null);
  const x = useSharedValue(start * step);
  const onScroll = useAnimatedScrollHandler((e) => {
    x.value = e.contentOffset.x;
  });
  // the room changed (the phone was turned): the old scroll position points at another drawing until the list has been
  // moved, so what it reports in that moment is not a choice
  const sized = useRef({ step, view, at: 0 });
  if (sized.current.step !== step || sized.current.view !== view) sized.current = { step, view, at: Date.now() };
  const midRef = useRef(mid);
  midRef.current = mid;
  const before = useRef({ i: mid, at: 0 });
  const look = useCallback((i: number) => {
    if (Date.now() - sized.current.at < 700) return;
    before.current = { i: midRef.current, at: Date.now() };
    onMid(i);
    hapticTick();
  }, [onMid]);
  useAnimatedReaction(
    () => Math.max(0, Math.min(n - 1, Math.round(x.value / step))),
    (i, was) => {
      if (was != null && i !== was) scheduleOnRN(look, i);
    },
    [step, n, look]
  );
  const go = useCallback((i: number, animated = true) => list.current?.scrollTo({ x: i * step, animated: animated && !reduced }), [step, reduced]);
  useImperativeHandle(ref, () => ({ go }), [go]);
  const first = useRef(true);
  useEffect(() => {
    if (first.current) {
      first.current = false;
      return;
    }
    const keep = Date.now() - before.current.at < 350 ? before.current.i : midRef.current;
    if (keep !== midRef.current) onMid(keep);
    const put = () => go(keep, false);
    put();
    const a = setTimeout(put, 80);
    const b = setTimeout(put, 400);
    return () => {
      clearTimeout(a);
      clearTimeout(b);
    };
  }, [step, view]); // eslint-disable-line react-hooks/exhaustive-deps
  const offset = useMemo(() => ({ x: start * step, y: 0 }), []); // eslint-disable-line react-hooks/exhaustive-deps
  return (
    <View style={{ marginHorizontal: -bleed }} onLayout={(e) => setView(Math.round(e.nativeEvent.layout.width))}>
      <Animated.ScrollView
        ref={list}
        horizontal
        showsHorizontalScrollIndicator={false}
        decelerationRate="fast"
        snapToInterval={step}
        contentOffset={offset}
        onLayout={Platform.OS === 'ios' ? undefined : () => midRef.current && go(midRef.current, false)}
        onScroll={onScroll}
        scrollEventThrottle={16}
        contentContainerStyle={{ paddingHorizontal: side, paddingVertical: 4 }}
      >
        {Array.from({ length: n }, (_, i) => (
          <Card key={i} i={i} x={x} step={step} w={w} h={h} line={line} label={label(i)} on={i === mid} onPress={go}>
            {render(i)}
          </Card>
        ))}
      </Animated.ScrollView>
    </View>
  );
}
