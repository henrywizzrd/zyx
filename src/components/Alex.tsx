// Alex on screen: the pre-rendered layers (data/alex.ts) stacked in one square frame, plus what is done in code:
// the coloured halo, the gentle float and the blink (both on the UI thread). `size` is the orb's diameter in points.
import React, { useCallback, useContext, useEffect, useRef } from 'react';
import { StyleSheet, View, type ViewStyle } from 'react-native';
import { Image } from 'expo-image';
import Animated, { cancelAnimation, Easing, useAnimatedReaction, useAnimatedStyle, useReducedMotion, useSharedValue, withDelay, withRepeat, withSequence, withTiming } from 'react-native-reanimated';
import { scheduleOnRN } from 'react-native-worklets';
import { TabFadeCtx } from './tabFade';
import { ALEX_GLOW, alexLayers, effectiveLook, useAlexLook, type AlexLook, type AlexMood } from '../data/alex';

const FRAME = 1 / 0.5556; // frame size / orb diameter
const ORB_INSET = 0.19565; // the smoke loop covers the middle 60.87 % of the frame

export function Alex({
  size,
  mood = 'open',
  look: forced,
  float = true,
  halo = true,
  style,
}: {
  size: number;
  mood?: AlexMood;
  look?: AlexLook; // preview a look that is not saved yet (customizer)
  float?: boolean;
  halo?: boolean;
  style?: ViewStyle;
}) {
  const saved = useAlexLook();
  const look = forced ?? effectiveLook(saved);
  const L = alexLayers(look, size);
  const W = size * FRAME;
  const reduced = useReducedMotion();

  const y = useSharedValue(0);
  const blink = useSharedValue(0);
  const dy = -size * 0.06;
  const canFloat = float && !reduced;
  const canBlink = mood === 'open' && !reduced;
  // start / stop the two loops (UI thread). Stopping parks Alex where he rests, eyes open
  const run = (on: boolean) => {
    'worklet';
    cancelAnimation(y);
    cancelAnimation(blink);
    y.value = 0;
    blink.value = 0;
    if (!on) return;
    if (canFloat) y.value = withRepeat(withTiming(dy, { duration: 1600, easing: Easing.inOut(Easing.sin) }), -1, true);
    if (canBlink) blink.value = withRepeat(withSequence(withDelay(4300, withTiming(1, { duration: 0 })), withDelay(140, withTiming(0, { duration: 0 }))), -1);
  };
  // Polish pass: Alex sits in the header of four tabs that stay mounted. While his tab is hidden (faded out, frozen)
  // the smoke loop stops decoding frames and the float / blink loops stop running; they pick up again when the tab returns
  const fade = useContext(TabFadeCtx);
  const orbRef = useRef<Image>(null);
  const setSmoke = useCallback((on: boolean) => {
    const img = orbRef.current;
    if (!img) return;
    (on ? img.startAnimating() : img.stopAnimating()).catch(() => {});
  }, []);
  useAnimatedReaction(
    () => (fade ? fade.value > 0.01 : true),
    (shown, was) => {
      if (was === null || shown === was) return;
      run(shown);
      scheduleOnRN(setSmoke, shown);
    }
  );
  useEffect(() => {
    const shown = fade ? fade.value > 0.01 : true;
    run(shown);
    return () => run(false);
  }, [canFloat, canBlink, dy]); // eslint-disable-line react-hooks/exhaustive-deps
  const floatStyle = useAnimatedStyle(() => ({ transform: [{ translateY: y.value }] }));
  const openStyle = useAnimatedStyle(() => ({ opacity: 1 - blink.value }));
  const blinkStyle = useAnimatedStyle(() => ({ opacity: blink.value }));

  const fill = StyleSheet.absoluteFill;
  const glow = ALEX_GLOW[look.palette];
  return (
    <View pointerEvents="none" style={[{ width: size, height: size }, style]}>
      <Animated.View style={[{ position: 'absolute', left: (size - W) / 2, top: (size - W) / 2, width: W, height: W }, floatStyle]}>
        {halo && (
          <View
            style={{
              position: 'absolute',
              left: W * 0.26,
              top: W * 0.26,
              width: W * 0.48,
              height: W * 0.48,
              borderRadius: W,
              backgroundColor: glow,
              opacity: 0.55,
              shadowColor: glow,
              shadowOpacity: 1,
              shadowRadius: size * 0.32,
              shadowOffset: { width: 0, height: 0 },
            }}
          />
        )}
        <Image ref={orbRef} onLoad={() => fade && fade.value <= 0.01 && setSmoke(false) /* built while its tab is hidden */} source={L.orb} style={{ position: 'absolute', left: W * ORB_INSET, top: W * ORB_INSET, width: W * (1 - 2 * ORB_INSET), height: W * (1 - 2 * ORB_INSET) }} autoplay contentFit="fill" />
        {L.shadow && <Image source={L.shadow} style={fill} contentFit="fill" />}
        {mood === 'open' ? (
          <>
            <Animated.View style={[fill, openStyle]}>
              <Image source={L.eyes('open')} style={fill} contentFit="fill" />
            </Animated.View>
            <Animated.View style={[fill, blinkStyle]}>
              <Image source={L.eyes('blink')} style={fill} contentFit="fill" />
            </Animated.View>
          </>
        ) : (
          <Image source={L.eyes(mood)} style={fill} contentFit="fill" />
        )}
        {L.acc && <Image source={L.acc} style={fill} contentFit="fill" />}
      </Animated.View>
    </View>
  );
}
