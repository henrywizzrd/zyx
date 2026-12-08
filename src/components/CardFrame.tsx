// The frame round the profile card that comes with a premium set (data/frames.ts CARD_FRAMES). Put it last inside the
// card, with the card's measured size: it lays three pictures over the card's edge — a top band and a bottom band that
// hold every ornament, and between them a strip with only the two plain rails, stretched to the card's height — so one
// render fits a card of any height. It spills about 25 pt sideways and 43 pt above and below the card.
// Christmas adds snow falling inside the card and a reindeer sleigh crossing over the top edge. Both run on the UI
// thread from one clock, stop while the tab is hidden, and are off with Reduce Motion.
import React from 'react';
import { StyleSheet, View } from 'react-native';
import { Image } from 'expo-image';
import Animated, { useAnimatedStyle, useReducedMotion, type SharedValue } from 'react-native-reanimated';
import { CARD_FRAMES, FX_SPRITES, type FrameId } from '../data/frames';
import { useFxClock } from './fxClock';

const PERIOD = 12000;
const TAU = Math.PI * 2;
// x: across the card (0..1), turns: whole falls per clock turn (so the loop is clean), d: size in points
const FLAKES = [
  { x: 0.06, phase: 0.0, turns: 2, d: 4 }, { x: 0.17, phase: 0.55, turns: 1, d: 5 }, { x: 0.28, phase: 0.2, turns: 2, d: 3 }, { x: 0.39, phase: 0.8, turns: 1, d: 4 },
  { x: 0.5, phase: 0.35, turns: 2, d: 5 }, { x: 0.6, phase: 0.65, turns: 1, d: 3 }, { x: 0.71, phase: 0.1, turns: 2, d: 4 }, { x: 0.82, phase: 0.45, turns: 1, d: 5 },
  { x: 0.92, phase: 0.9, turns: 2, d: 3 }, { x: 0.45, phase: 0.05, turns: 1, d: 3 }, { x: 0.75, phase: 0.72, turns: 1, d: 4 }, { x: 0.22, phase: 0.92, turns: 2, d: 4 },
];

function Flake({ c, w, h, x, phase, turns, d, i }: { c: SharedValue<number>; w: number; h: number; x: number; phase: number; turns: number; d: number; i: number }) {
  const st = useAnimatedStyle(() => {
    const t = (c.value * turns + phase) % 1;
    return { transform: [{ translateX: x * w + 12 * Math.sin(TAU * (t * 2 + i * 0.37)) + 18 * t }, { translateY: -8 + (h + 16) * t }] };
  });
  return <Animated.View style={[{ position: 'absolute', left: 0, top: 0, width: d, height: d, borderRadius: d / 2, backgroundColor: '#FFFFFF', opacity: 0.85 }, st]} />;
}
// right to left over the top edge, climbing a little; out of sight for the last part of the turn
function FlyingSleigh({ c, w }: { c: SharedValue<number>; w: number }) {
  const W = 130;
  const st = useAnimatedStyle(() => {
    const t = Math.min(1, c.value / 0.9);
    return { opacity: Math.min(1, t * 14, (1 - t) * 14), transform: [{ translateX: w + 42 - (w + 232) * t }, { translateY: -32 - 66 * t }] };
  });
  return (
    <Animated.View style={[{ position: 'absolute', left: 0, top: 0, width: W, height: W / 2 }, st]}>
      <Image source={FX_SPRITES.sleigh} autoplay style={{ width: W, height: W / 2 }} />
    </Animated.View>
  );
}

export function CardFrameOverlay({ id, width, height, radius, animated = true }: { id: FrameId; width: number; height: number; radius: number; animated?: boolean }) {
  const f = CARD_FRAMES[id];
  const reduced = useReducedMotion();
  const live = !!f && animated && !reduced && width > 0;
  const c = useFxClock(PERIOD, live);
  if (!f || width <= 0 || height <= 0) return null;
  const k = width / f.cardW; // points per pixel of the render
  const cw = f.w * k;
  const left = (width - cw) / 2;
  const padY = f.padY * k;
  const topH = f.topH * k;
  const bottomH = f.bottomH * k;
  const midH = height + 2 * padY - topH - bottomH;
  return (
    <View pointerEvents="none" accessibilityElementsHidden importantForAccessibility="no-hide-descendants" style={StyleSheet.absoluteFill}>
      {live && f.snow && (
        <View style={[StyleSheet.absoluteFill, { borderRadius: radius, overflow: 'hidden' }]}>
          {FLAKES.map((s, i) => (
            <Flake key={i} c={c} w={width} h={height} i={i} {...s} />
          ))}
        </View>
      )}
      {/* the bands overlap the strip by half a point so no hairline shows between them */}
      {midH > 0 && <Image source={f.mid} contentFit="fill" style={{ position: 'absolute', left, top: topH - padY - 0.5, width: cw, height: midH + 1 }} />}
      <Image source={f.top} contentFit="fill" style={{ position: 'absolute', left, top: -padY, width: cw, height: topH }} />
      <Image source={f.bottom} contentFit="fill" style={{ position: 'absolute', left, bottom: -padY, width: cw, height: bottomH }} />
      {live && f.sleigh && <FlyingSleigh c={c} w={width} />}
    </View>
  );
}
