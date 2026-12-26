// The moving map behind every page of the Code theme.
//  - it drifts while music plays, and slows to a stop over a second and a half when the music stops. A song that is
//    loading counts as playing: the map used to stop and start again at every song the user picked (log 26/12 22:54)
//  - iPhone: it keeps drifting while a page scrolls. Android: it eases to a halt for the scroll and eases back in
//  - it rests while the player covers it, with the app in the background and with Reduce Motion
//  - it is redrawn 30 times a second (Android 20), on the UI thread; a phone whose blur had to be switched off for being
//    slow (glass/blurLevel.ts) gets the still map
// One clock for every copy: the copy inside a page that is being swiped lines up with the one behind it.
import React, { useEffect, useRef, useState } from 'react';
import { AppState, PixelRatio, Platform, StyleSheet, useWindowDimensions, View } from 'react-native';
import { Canvas, Fill, FilterMode, ImageShader, MipmapMode, Shader, useImage } from '@shopify/react-native-skia';
import { makeMutable, useDerivedValue, useFrameCallback, useReducedMotion, useSharedValue, withTiming } from 'react-native-reanimated';
import { usePlayerPick } from '../../player/PlayerProvider';
import { useAmbientOff } from '../playerStage';
import { useBlurLevel } from '../glass/blurLevel';
import { alexScroll } from '../../data/alexEyes';
import { log } from '../../data/applog';
import { MAP_SECONDS, mapShader } from './mapShader';

const STEP = Platform.OS === 'android' ? 1 / 20 : 1 / 30;
const HOLD = Platform.OS === 'android'; // rest while a page scrolls
const EASE = 0.3; // seconds to ease into that rest and out of it
const clock = makeMutable(5.4); // seconds of drift; the starting picture is the one of the approved stills

let lastWhy = '';
function Drift() {
  const { isPlaying, loading } = usePlayerPick('isPlaying', 'loading');
  const sound = isPlaying || loading;
  // Between the link arriving and the first sound neither is true for half a second: wait before calling it a stop
  const [music, setMusic] = useState(sound);
  useEffect(() => {
    if (sound) return setMusic(true);
    const id = setTimeout(() => setMusic(false), 800);
    return () => clearTimeout(id);
  }, [sound]);
  const [front, setFront] = useState(AppState.currentState !== 'background');
  useEffect(() => {
    const sub = AppState.addEventListener('change', (s) => setFront(s !== 'background'));
    return () => sub.remove();
  }, []);
  const covered = useAmbientOff();
  const away = covered || !front; // nobody sees it: stop at once, and be at full speed at once when it is seen again
  const wasAway = useRef(away);
  const speed = useSharedValue(0);
  const due = useSharedValue(0);
  const seen = useSharedValue(0);
  const held = useSharedValue(0);
  const flow = useSharedValue(1); // 0 = resting for a scroll
  const go = music && !away;
  const [run, setRun] = useState(go);
  const why = go ? 'moving' : !front ? 'resting, app in the background' : covered ? 'resting, the player covers it' : 'resting, no song playing';
  useEffect(() => {
    if (why === lastWhy) return;
    lastWhy = why;
    log('ui', `Code background: ${why} · src/components/codeui/MapBackground.tsx (Drift)`);
  }, [why]);
  useEffect(() => {
    speed.set(withTiming(go ? 1 : 0, { duration: away || wasAway.current ? 0 : 1500 }));
    wasAway.current = away;
    if (go) return setRun(true);
    const id = setTimeout(() => setRun(false), 1600); // nothing left to move: the frame callback stops as well
    return () => clearTimeout(id);
  }, [go, away]); // eslint-disable-line react-hooks/exhaustive-deps
  const cb = useFrameCallback((f) => {
    'worklet';
    const dt = Math.min(0.1, (f.timeSincePreviousFrame ?? 16) / 1000);
    if (HOLD) {
      const s = alexScroll.get();
      if (s !== seen.get()) {
        seen.set(s);
        held.set(0.18);
      } else if (held.get() > 0) held.set(held.get() - dt);
      flow.set(Math.min(1, Math.max(0, flow.get() + (held.get() > 0 ? -dt : dt) / EASE)));
    }
    const d = due.get() + dt;
    if (d < STEP) return void due.set(d);
    due.set(0);
    const v = speed.get() * flow.get();
    if (v > 0.002) clock.set((clock.get() + d * v) % MAP_SECONDS);
  }, false);
  useEffect(() => cb.setActive(run), [run]); // eslint-disable-line react-hooks/exhaustive-deps
  return null;
}

let noted = '';
export function MapBackground({ driver }: { driver?: boolean }) {
  const { width, height } = useWindowDimensions();
  const image = useImage(require('../../../assets/code-map.png'));
  const reduced = useReducedMotion();
  const weak = useBlurLevel() === 'off';
  const px = PixelRatio.get();
  const uniforms = useDerivedValue(() => ({ size: [width, height], px, turn: (clock.get() / MAP_SECONDS) * 2 * Math.PI }), [width, height, px]);
  const fx = mapShader();
  const how = !fx ? 'no shader, plain colour' : reduced ? 'still (Reduce Motion)' : weak ? 'still (slow phone)' : `moving, ${Math.round(1 / STEP)} fps`;
  useEffect(() => {
    if (!driver || noted === how) return;
    noted = how;
    log('ui', `Code background: ${how} · src/components/codeui/MapBackground.tsx (MapBackground)`);
  }, [how, driver]);
  return (
    <View pointerEvents="none" style={[StyleSheet.absoluteFill, { backgroundColor: '#0B1624' }]}>
      {driver && !reduced && !weak && fx ? <Drift /> : null}
      {fx && image ? (
        <Canvas style={StyleSheet.absoluteFill} opaque>
          <Fill>
            <Shader source={fx} uniforms={uniforms}>
              {/* at its own size: the shader asks in texels */}
              <ImageShader image={image} tx="clamp" ty="clamp" fit="none" sampling={{ filter: FilterMode.Linear, mipmap: MipmapMode.None }} />
            </Shader>
          </Fill>
        </Canvas>
      ) : null}
    </View>
  );
}
