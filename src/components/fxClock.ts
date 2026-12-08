// One looping clock (0 → 1, linear) for small decorative effects, on the UI thread. It stops while the tab it sits in
// is hidden (TabFadeCtx) and never runs when `live` is false (Reduce Motion, or a place that wants the still picture).
import { useContext, useEffect } from 'react';
import { cancelAnimation, Easing, useAnimatedReaction, useSharedValue, withRepeat, withTiming, type SharedValue } from 'react-native-reanimated';
import { TabFadeCtx } from './tabFade';

export function useFxClock(period: number, live: boolean): SharedValue<number> {
  const c = useSharedValue(0);
  const fade = useContext(TabFadeCtx);
  const run = (on: boolean) => {
    'worklet';
    cancelAnimation(c);
    if (on) {
      c.value = 0;
      c.value = withRepeat(withTiming(1, { duration: period, easing: Easing.linear }), -1, false);
    }
  };
  useAnimatedReaction(
    () => (fade ? (fade.value >= 0.99 ? 1 : fade.value <= 0.01 ? 0 : -1) : 1),
    (s, was) => {
      if (was === null || s === was || s === -1 || !live) return;
      run(s === 1);
    }
  );
  useEffect(() => {
    run(live && (fade ? fade.value >= 0.99 : true));
    return () => run(false);
  }, [live]); // eslint-disable-line react-hooks/exhaustive-deps
  return c;
}
