// My Collection's globe (10/12/2026). One flat picture of the whole surface (globeTexture.ts) is bent over a globe by a
// shader: for each pixel, how far it is from the screen centre gives an angle on the globe, and that angle gives the
// point of the flat picture to show. The surface wraps both ways, so dragging never reaches an edge. The view is always
// the close one: the globe fills the screen and only its soft bulge shows.
// Everything that moves (position, zoom, the glow on a card) is a shared value read on the UI thread; React does not
// re-render while the globe is dragged.
import React, { forwardRef, useImperativeHandle, useMemo } from 'react';
import { StyleSheet, useWindowDimensions } from 'react-native';
import { Canvas, FilterMode, MipmapMode, Picture, Skia, TileMode, type SkImage, type SkPicture } from '@shopify/react-native-skia';
import Animated, { Easing, cancelAnimation, useDerivedValue, useFrameCallback, useSharedValue, withTiming } from 'react-native-reanimated';
import { GestureDetector, usePanGesture, usePinchGesture, useSimultaneousGestures, useTapGesture } from 'react-native-gesture-handler';
import { scheduleOnRN } from 'react-native-worklets';
import { PLACES, PLACE_GAP, SURF_H, SURF_W } from '../../data/collection';
import { TEX_SCALE } from './globeTexture';

const SKSL = `
uniform shader tex;
uniform float2 res;
uniform float2 cam;
uniform float2 size;
uniform float R;
uniform float zoom;
uniform float ts;
uniform float pop;
uniform float4 popR;
uniform float pickOn;
uniform float4 pickR;
float2 near(float2 q, float2 c) { return mod(q - c + size * 0.5, size) - size * 0.5; }
half4 main(float2 xy) {
  float2 p = (xy - res * 0.5) / zoom;
  float r = length(p);
  float3 bg = float3(0.027, 0.024, 0.043);
  if (r >= R) return half4(bg, 1.0);
  float th = asin(r / R);
  float d = R * th;
  float2 q = cam;
  if (r > 0.001) q += p / r * d;
  q = mod(q, size);
  float3 col = tex.eval(q * ts).rgb;
  float2 a = abs(near(q, popR.xy));
  col += pop * step(a.x, popR.z) * step(a.y, popR.w) * float3(0.5);
  float2 b = abs(near(q, pickR.xy));
  float m = max(b.x - pickR.z, b.y - pickR.w);
  col = mix(col, float3(1.0), pickOn * smoothstep(-7.0, -3.0, m) * (1.0 - smoothstep(-1.0, 2.0, m)));
  col *= mix(0.16, 1.0, pow(cos(th), 1.15));
  col += 0.06 * pow(max(0.0, 1.0 - length(p - float2(-0.28, -0.34) * R) / (R * 0.9)), 2.0);
  col = mix(bg, col, smoothstep(R, R * 0.93, r));
  return half4(col, 1.0);
}`;
let effect: ReturnType<typeof Skia.RuntimeEffect.Make> | undefined;
const fx = () => (effect === undefined ? (effect = Skia.RuntimeEffect.Make(SKSL)) : effect);

// place rectangles as flat numbers for the worklets: x, y, w, h per place
const RECTS = PLACES.flatMap((p) => [p.x, p.y, p.w, p.h]);
const N = PLACES.length;
const ZMIN = 0.85;
const ZMAX = 1.9;

export type GlobeHandle = {
  // glide so that this place sits in the middle of the screen; `lift` (points) puts it that much above the middle,
  // for when a sheet covers the lower part of the screen
  face: (place: number, done?: () => void, lift?: number) => void;
  // a short glow on a card that just received something
  pop: (place: number) => void;
};

type Props = { image: SkImage | null; picked: number | null; onTap: (place: number) => void };

export const Globe = forwardRef<GlobeHandle, Props>(function Globe({ image, picked, onTap }, ref) {
  const { width: W, height: H } = useWindowDimensions();
  const R = Math.max(W, H) * 0.64;
  const camX = useSharedValue(SURF_W / 2);
  const camY = useSharedValue(SURF_H / 2);
  const vx = useSharedValue(14); // points per second; a slow drift when nobody touches the globe
  const vy = useSharedValue(4);
  const zoom = useSharedValue(1);
  const touching = useSharedValue(false);
  const gliding = useSharedValue(false);
  const idleAt = useSharedValue(0);
  const now = useSharedValue(0); // the last frame's time, for worklets that need "now"
  const pop = useSharedValue(0);
  const popAt = useSharedValue(-1);

  const child = useMemo(() => image?.makeShaderOptions(TileMode.Repeat, TileMode.Repeat, FilterMode.Linear, MipmapMode.None) ?? null, [image]);
  const eff = fx();

  useImperativeHandle(ref, () => ({
    face: (place, done, lift = 0) => {
      const p = PLACES[place];
      if (!p) return;
      const wrap = (d: number, m: number) => (((d % m) + m * 1.5) % m) - m / 2;
      const cfg = { duration: 900, easing: Easing.inOut(Easing.cubic) };
      vx.value = 0;
      vy.value = 0;
      gliding.value = true;
      camX.value = withTiming(camX.value + wrap(p.cx - camX.value, SURF_W), cfg);
      camY.value = withTiming(camY.value + wrap(p.cy + lift / zoom.value - camY.value, SURF_H), cfg, (fin) => {
        'worklet';
        gliding.value = false;
        if (fin && done) scheduleOnRN(done);
      });
    },
    pop: (place) => {
      popAt.value = place;
      pop.value = 1;
      pop.value = withTiming(0, { duration: 750, easing: Easing.out(Easing.cubic) });
    },
  }));

  // inertia after a drag, then a slow drift once the globe has been left alone for a few seconds
  useFrameCallback((f) => {
    'worklet';
    now.value = f.timestamp;
    if (touching.value || gliding.value) return;
    const dt = Math.min(0.05, (f.timeSincePreviousFrame ?? 16) / 1000);
    const sp = Math.hypot(vx.value, vy.value);
    if (sp > 16) {
      const k = Math.pow(0.05, dt); // loses 95% of its speed each second
      vx.value *= k;
      vy.value *= k;
    } else if (f.timestamp - idleAt.value > 5000) {
      vx.value += (14 - vx.value) * Math.min(1, dt * 2);
      vy.value += (4 - vy.value) * Math.min(1, dt * 2);
    } else {
      vx.value *= Math.pow(0.02, dt);
      vy.value *= Math.pow(0.02, dt);
    }
    camX.value += vx.value * dt;
    camY.value += vy.value * dt;
  });

  const pan = usePanGesture({
    minDistance: 6,
    hitSlop: { left: -30 }, // the left edge belongs to the swipe-back gesture
    onActivate: () => {
      'worklet';
      cancelAnimation(camX);
      cancelAnimation(camY);
      gliding.value = false;
      touching.value = true;
      vx.value = 0;
      vy.value = 0;
    },
    onUpdate: (e) => {
      'worklet';
      camX.value -= e.changeX / zoom.value;
      camY.value -= e.changeY / zoom.value;
    },
    onDeactivate: (e) => {
      'worklet';
      vx.value = -e.velocityX / zoom.value;
      vy.value = -e.velocityY / zoom.value;
    },
    onFinalize: () => {
      'worklet';
      touching.value = false;
      idleAt.value = now.value;
    },
  });
  const pinch = usePinchGesture({
    onUpdate: (e) => {
      'worklet';
      const k = e.scaleChange;
      if (!isFinite(k) || k <= 0) return;
      zoom.value = Math.max(ZMIN, Math.min(ZMAX, zoom.value * k));
    },
  });
  // a tap: the same bend as the shader, backwards, to find which place is under the finger
  const tap = useTapGesture({
    maxDistance: 10,
    onDeactivate: (e) => {
      'worklet';
      if (e.canceled) return;
      const x = (e.x - W / 2) / zoom.value;
      const y = (e.y - H / 2) / zoom.value;
      const r = Math.hypot(x, y);
      if (r >= R) return;
      const d = R * Math.asin(r / R);
      const k = r > 0.001 ? d / r : 0;
      const qx = (((camX.value + x * k) % SURF_W) + SURF_W) % SURF_W;
      const qy = (((camY.value + y * k) % SURF_H) + SURF_H) % SURF_H;
      for (let i = 0; i < N; i++) {
        const px = RECTS[i * 4];
        const py = RECTS[i * 4 + 1];
        const pw = RECTS[i * 4 + 2];
        const ph = RECTS[i * 4 + 3];
        if (qx < px || qx >= px + pw) continue;
        if ((qy >= py && qy < py + ph) || (qy + SURF_H >= py && qy + SURF_H < py + ph)) {
          cancelAnimation(camX);
          cancelAnimation(camY);
          vx.value = 0;
          vy.value = 0;
          idleAt.value = now.value;
          scheduleOnRN(onTap, i);
          return;
        }
      }
    },
  });
  const gesture = useSimultaneousGestures(pan, pinch, tap);

  const pickedAt = picked ?? -1;
  const picture = useDerivedValue<SkPicture>(() => {
    const rec = Skia.PictureRecorder();
    const cv = rec.beginRecording(Skia.XYWHRect(0, 0, W, H));
    if (eff && child) {
      const rectOf = (i: number) => {
        if (i < 0) return [0, 0, 0, 0];
        const cx = RECTS[i * 4] + RECTS[i * 4 + 2] / 2;
        const cy = (RECTS[i * 4 + 1] + RECTS[i * 4 + 3] / 2) % SURF_H;
        return [cx, cy, (RECTS[i * 4 + 2] - PLACE_GAP) / 2, (RECTS[i * 4 + 3] - PLACE_GAP) / 2];
      };
      const pr = rectOf(popAt.value);
      const kr = rectOf(pickedAt);
      const cx = ((camX.value % SURF_W) + SURF_W) % SURF_W;
      const cy = ((camY.value % SURF_H) + SURF_H) % SURF_H;
      const paint = Skia.Paint();
      paint.setShader(eff.makeShaderWithChildren([W, H, cx, cy, SURF_W, SURF_H, R, zoom.value, TEX_SCALE, pop.value, pr[0], pr[1], pr[2], pr[3], pickedAt >= 0 ? 1 : 0, kr[0], kr[1], kr[2], kr[3]], [child]));
      cv.drawRect(Skia.XYWHRect(0, 0, W, H), paint);
    }
    return rec.finishRecordingAsPicture();
  });

  return (
    <GestureDetector gesture={gesture}>
      <Animated.View style={StyleSheet.absoluteFill} collapsable={false}>
        <Canvas style={StyleSheet.absoluteFill}>
          <Picture picture={picture} />
        </Canvas>
      </Animated.View>
    </GestureDetector>
  );
});
