// The frame over an avatar (data/frames.ts). Put it inside the avatar's own box: it centres itself and spills outside.
//  - the base: ONE transparent picture (a 3D render), the same in every place an avatar shows
//  - animated (08/12, "the smooth version"): small effects the app runs on top of the base, on the UI thread at the
//    screen's own refresh rate — sparkles, a glow breathing on the gems, petals falling, butterflies beating their
//    wings. They cost a few tiny sprites (3 KB each, the butterfly loop ~35 KB) instead of a 300 KB animated picture
//    per frame. Only where it is asked for (Home's avatar, the profile card, the picker); lists stay still.
//    Off with Reduce Motion, and paused while the tab it sits in is hidden.
//  - premium frames (08/12) are denser and spill further (data/frames.ts frameScale); Christmas adds falling snow and
//    a reindeer sleigh galloping at the top-left, hidden on avatars under 56 pt (the Home header avatar is 44 pt: there it would be a speck and would spill over the header).
import React from 'react';
import { View } from 'react-native';
import { Image } from 'expo-image';
import Animated, { useAnimatedStyle, useReducedMotion, type SharedValue } from 'react-native-reanimated';
import { FRAME_FX, frameImage, frameScale, FX_SPRITES, type FrameId } from '../data/frames';
import { useFxClock } from './fxClock';

const PERIOD = 4800; // one turn of the effects clock, ms; every effect is a whole number of cycles of it, so it loops cleanly
const TAU = Math.PI * 2;

// a point given as (angle in degrees, distance from the centre in avatar radii) -> offset in points from the centre
const place = (a: number, R: number, u: number) => {
  const r = (a * Math.PI) / 180;
  return { x: R * Math.cos(r) * u, y: -R * Math.sin(r) * u };
};

function Twinkle({ c, x, y, d, phase, tint }: { c: SharedValue<number>; x: number; y: number; d: number; phase: number; tint: string }) {
  const st = useAnimatedStyle(() => {
    const k = 0.5 - 0.5 * Math.cos(TAU * (2 * c.value + phase));
    return { opacity: k, transform: [{ scale: 0.35 + 0.65 * k }, { rotate: `${20 * Math.sin(TAU * (c.value + phase))}deg` }] };
  });
  return (
    <Animated.View style={[{ position: 'absolute', left: x - d / 2, top: y - d / 2, width: d, height: d }, st]}>
      <Image source={FX_SPRITES.star} tintColor={tint} style={{ width: d, height: d }} />
    </Animated.View>
  );
}
function Pulse({ c, x, y, d, phase, tint }: { c: SharedValue<number>; x: number; y: number; d: number; phase: number; tint: string }) {
  const st = useAnimatedStyle(() => {
    const k = 0.5 - 0.5 * Math.cos(TAU * (2 * c.value + phase));
    return { opacity: 0.1 + 0.75 * k, transform: [{ scale: 0.8 + 0.3 * k }] };
  });
  return (
    <Animated.View style={[{ position: 'absolute', left: x - d / 2, top: y - d / 2, width: d, height: d }, st]}>
      <Image source={FX_SPRITES.glow} tintColor={tint} style={{ width: d, height: d }} />
    </Animated.View>
  );
}
// falls through the whole frame; fades in and out at the ends, so the wrap is never seen
function Petal({ c, u, i, x0, phase, d, snow }: { c: SharedValue<number>; u: number; i: number; x0: number; phase: number; d: number; snow?: boolean }) {
  const st = useAnimatedStyle(() => {
    const t = (c.value + phase) % 1;
    const x = (x0 + 0.22 * Math.sin(TAU * (t + i * 0.3)) + 0.25 * t) * u;
    const y = (-1.6 + 3.2 * t) * u;
    return { opacity: Math.min(1, t * 8, (1 - t) * 8), transform: [{ translateX: x }, { translateY: y }, { rotate: `${360 * t * (i % 2 ? 1 : -1) + i * 50}deg` }] };
  });
  return (
    <Animated.View style={[{ position: 'absolute', left: -d / 2, top: -d / 2, width: d, height: d }, st]}>
      <Image source={snow ? FX_SPRITES.glow : FX_SPRITES.petal} tintColor={snow ? '#FFFFFF' : undefined} style={{ width: d, height: d }} />
    </Animated.View>
  );
}
function Butterfly({ c, x, y, d, rot, phase, live }: { c: SharedValue<number>; x: number; y: number; d: number; rot: number; phase: number; live: boolean }) {
  const st = useAnimatedStyle(() => ({ transform: [{ translateY: live ? -d * 0.04 * Math.sin(TAU * (c.value + phase)) : 0 }, { rotate: `${rot}deg` }] }));
  return (
    <Animated.View style={[{ position: 'absolute', left: x - d / 2, top: y - d / 2, width: d, height: d }, st]}>
      <Image source={FX_SPRITES.butterfly} autoplay={live} style={{ width: d, height: d }} />
    </Animated.View>
  );
}

// gallops in place (the picture itself is the 8-frame loop) and rides up and down a little, nose first
function Sleigh({ c, x, y, w, live }: { c: SharedValue<number>; x: number; y: number; w: number; live: boolean }) {
  const st = useAnimatedStyle(() => {
    const k = live ? Math.sin(TAU * 2 * c.value) : 0;
    return { transform: [{ translateX: -w * 0.03 * (0.5 + 0.5 * k) }, { translateY: -w * 0.05 * (0.5 + 0.5 * k) }, { rotate: `${-2.5 * (0.5 + 0.5 * k)}deg` }] };
  });
  return (
    <Animated.View style={[{ position: 'absolute', left: x - w / 2, top: y - w / 4, width: w, height: w / 2 }, st]}>
      <Image source={FX_SPRITES.sleigh} autoplay={live} style={{ width: w, height: w / 2 }} />
    </Animated.View>
  );
}

function FrameFx({ id, size, live }: { id: FrameId; size: number; live: boolean }) {
  const fx = FRAME_FX[id];
  const u = size / 2; // one avatar radius, in points
  const c = useFxClock(PERIOD, live);
  return (
    // origin = the avatar's centre
    <View pointerEvents="none" accessibilityElementsHidden importantForAccessibility="no-hide-descendants" style={{ position: 'absolute', left: u, top: u, width: 0, height: 0 }}>
      {fx.butterflies?.map((b, i) => {
        const p = place(b.a, b.R, u);
        return <Butterfly key={`b${i}`} c={c} x={p.x} y={p.y} d={b.s * u} rot={b.rot} phase={i * 0.4} live={live} />;
      })}
      {live &&
        fx.pulses?.map((g, i) => {
          const p = place(g.a, g.R, u);
          return <Pulse key={`g${i}`} c={c} x={p.x} y={p.y} d={g.s * u} phase={i * 0.25} tint={fx.glow ?? '#FFFFFF'} />;
        })}
      {live &&
        fx.twinkles?.map((s, i, all) => {
          const p = place(s.a, s.R, u);
          return <Twinkle key={`s${i}`} c={c} x={p.x} y={p.y} d={Math.max(7, s.s * 2.4 * u)} phase={i / all.length} tint={fx.tint ?? '#FFFFFF'} />;
        })}
      {live && fx.petals?.map((p, i) => <Petal key={`p${i}`} c={c} u={u} i={i} x0={p.x} phase={p.phase} d={Math.max(5, p.s * 2.6 * u)} />)}
      {live && fx.flakes?.map((p, i) => <Petal key={`f${i}`} snow c={c} u={u} i={i} x0={p.x} phase={p.phase} d={Math.max(5, p.s * 3.2 * u)} />)}
      {fx.sleigh && size >= 56 && (() => {
        const p = place(fx.sleigh.a, fx.sleigh.R, u);
        return <Sleigh c={c} x={p.x} y={p.y} w={fx.sleigh.s * u} live={live} />;
      })()}
    </View>
  );
}

export function AvatarFrame({ id, size, animated }: { id: FrameId; size: number; animated?: boolean }) {
  const reduced = useReducedMotion();
  const w = size * frameScale(id);
  const live = !!animated && !reduced;
  return (
    <>
      <Image
        source={frameImage(id, size)}
        pointerEvents="none"
        accessibilityElementsHidden
        importantForAccessibility="no"
        contentFit="fill"
        style={{ position: 'absolute', left: (size - w) / 2, top: (size - w) / 2, width: w, height: w }}
      />
      <FrameFx id={id} size={size} live={live} />
    </>
  );
}
