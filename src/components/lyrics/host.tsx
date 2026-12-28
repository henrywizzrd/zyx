// The two lyric tools of a song's ••• menu (28/12, Tyson; approved mock "ZYX: chỉnh lời bài hát"): Lyrics timing and Edit
// lyrics. Each is a screen of its own, not a layer: it comes in from the right while the whole app, the player too, leaves
// to the left on the same sheet (AccountDrawer.tsx DrawerPush reads toolShift). Closing runs the same move backwards.
import React, { useCallback, useEffect, useRef, useState, useSyncExternalStore } from 'react';
import { BackHandler, StatusBar, StyleSheet } from 'react-native';
import Animated, { makeMutable, useAnimatedStyle, useReducedMotion, withSpring, withTiming } from 'react-native-reanimated';
import { scheduleOnRN } from 'react-native-worklets';
import type { Track } from '../../data/mock';
import { log } from '../../data/applog';
import { keepUpright, letTurn } from '../../nav/upright';
import { SPRING_SETTLE } from '../../theme/motion';
import { usePopLook } from '../kit/Popup';
import { useScreenSize } from '../ScreenSize';
import { wakeTimers } from '../jsTimers';

export type LyricTool = { kind: 'time' | 'edit'; track: Track; dark: boolean }; // dark: opened from the player
export const toolShift = makeMutable(0); // how far the app stands to the left, in points (UI thread)

let tool: LyricTool | null = null;
const subs = new Set<() => void>();
const set = (v: LyricTool | null) => {
  tool = v;
  subs.forEach((f) => f());
};
const useTool = () => useSyncExternalStore((f) => (subs.add(f), () => subs.delete(f)), () => tool);
// the player rests while a tool covers the screen (PlayerTransition.tsx)
export const useLyricToolOpen = () => !!useTool();
export function openLyricTool(t: LyricTool) {
  log('ui', `lyric tool: open ${t.kind} (src/components/lyrics/host.tsx openLyricTool)`);
  set(t);
}

const SLIDE = { ...SPRING_SETTLE, overshootClamping: true };

export function LyricToolHost() {
  const it = useTool();
  return it ? <Stage it={it} /> : null;
}

function Stage({ it }: { it: LyricTool }) {
  const { width } = useScreenSize();
  const look = usePopLook(it.dark);
  const reduced = useReducedMotion();
  const leaving = useRef(false);
  const [entered, setEntered] = useState(false);
  const back = useRef<(() => boolean) | null>(null); // a screen that wants to handle Back itself first (true = handled)
  useEffect(() => {
    void keepUpright('lyrics');
    const done = (ok?: boolean) => {
      'worklet';
      if (ok) scheduleOnRN(setEntered, true);
    };
    wakeTimers(Date.now());
    toolShift.set(reduced ? withTiming(width, { duration: 1 }, done) : withSpring(width, SLIDE, done));
    const late = setTimeout(() => setEntered(true), 700);
    return () => {
      clearTimeout(late);
      toolShift.set(0);
      letTurn('lyrics');
    };
  }, []); // eslint-disable-line react-hooks/exhaustive-deps
  useEffect(() => {
    if (entered && !leaving.current) toolShift.set(width); // the phone was turned or the window changed
  }, [width, entered]);
  const close = useCallback(() => {
    if (leaving.current) return;
    leaving.current = true;
    const end = (ok?: boolean) => {
      'worklet';
      if (ok) scheduleOnRN(set, null);
    };
    toolShift.set(reduced ? withTiming(0, { duration: 1 }, end) : withSpring(0, SLIDE, end));
    setTimeout(() => leaving.current && tool === it && set(null), 900); // in case the move never reports back
  }, [reduced, it]);
  useEffect(() => {
    const sub = BackHandler.addEventListener('hardwareBackPress', () => {
      if (!back.current?.()) close();
      return true;
    });
    return () => sub.remove();
  }, [close]);
  const move = useAnimatedStyle(() => ({ transform: [{ translateX: width - toolShift.get() }] }));
  const Screen = it.kind === 'time' ? (require('../../screens/LyricTimeScreen') as typeof import('../../screens/LyricTimeScreen')).LyricTimeScreen : (require('../../screens/LyricEditScreen') as typeof import('../../screens/LyricEditScreen')).LyricEditScreen;
  return (
    <Animated.View style={[StyleSheet.absoluteFill, { zIndex: 200, elevation: 200, backgroundColor: look.sheet }, move]}>
      <StatusBar barStyle={look.dark ? 'light-content' : 'dark-content'} />
      <Screen key={it.kind} track={it.track} look={look} ready={entered} onClose={close} backRef={back} onSwitch={(kind) => set({ ...it, kind })} />
    </Animated.View>
  );
}
export type ToolProps = { track: Track; look: ReturnType<typeof usePopLook>; ready: boolean; onClose: () => void; backRef: React.RefObject<(() => boolean) | null>; onSwitch: (kind: LyricTool['kind']) => void };
