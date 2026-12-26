// The comments of a Feed card (27/12, Tyson; mock "zyx-feed-comment" B): two panels float over the dimmed page, the card
// on top and its comments under it.
//  - few comments: both panels are as tall as what is in them and stand in the middle of the screen
//  - many: together they fill the screen. Pull the lower panel up and the card folds into one row with the song's line, so
//    the comments get the room; pull it down to open the card again, and once more to close
//  - while the keyboard is up the card is folded as well
import { LinearGradient } from 'expo-linear-gradient';
import React, { useEffect, useRef, useState } from 'react';
import { ActivityIndicator, Keyboard, Platform, Pressable, ScrollView, StyleSheet, View } from 'react-native';
import { GestureDetector, GestureHandlerRootView, usePanGesture } from 'react-native-gesture-handler';
import Animated, { interpolate, useAnimatedStyle, useDerivedValue, useReducedMotion, useSharedValue, withSpring, withTiming } from 'react-native-reanimated';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { scheduleOnRN } from 'react-native-worklets';
import { log } from '../../data/applog';
import type { Post } from '../../data/social';
import { useT } from '../../i18n';
import { EASE_OUT } from '../../theme/motion';
import { skinMode } from '../../theme/skin';
import { Modal } from '../kit/Modal';
import { PopGrab, usePopLook } from '../kit/Popup';
import { useScreenSize } from '../ScreenSize';
import { Text } from '../T';
import { InlineComments, type CommentParts } from './InlineComments';

const GAP = 12;
const PAD = 12;
const HEAD = 46; // the lower panel's title row
const LEAST = 230; // the lower panel is never shorter than this when there is more to read
const SPRING = { duration: 380, dampingRatio: 0.9 };

export function TalkPopup({ post, full, small, onClose, onOpenUser }: { post: Post; full: (picture: number) => React.ReactNode; small: React.ReactNode; onClose: () => void; onOpenUser: (id: string) => void }) {
  const then = useRef<(() => void) | null>(null);
  const { fill } = usePopLook();
  const [open, setOpen] = useState(true);
  // the window goes first, then what was asked for (a person's page must not open under it)
  const gone = () => {
    setOpen(false);
    onClose();
    then.current?.();
  };
  const leave = useRef<() => void>(() => {});
  return (
    <Modal name="TalkPopup" visible={open} transparent animationType="none" statusBarTranslucent navigationBarTranslucent supportedOrientations={['portrait', 'landscape-left', 'landscape-right']} onRequestClose={() => leave.current()}>
      <GestureHandlerRootView style={{ flex: 1 }}>
        <InlineComments
          post={post}
          fill={fill}
          onOpenUser={(id) => {
            then.current = () => onOpenUser(id);
            leave.current();
          }}
          frame={(parts) => <Panels parts={parts} full={full} small={small} leave={leave} onGone={gone} />}
        />
      </GestureHandlerRootView>
    </Modal>
  );
}

function Panels({ parts, full, small, leave, onGone }: { parts: CommentParts; full: (picture: number) => React.ReactNode; small: React.ReactNode; leave: React.MutableRefObject<() => void>; onGone: () => void }) {
  const t = useT();
  const look = usePopLook();
  const insets = useSafeAreaInsets();
  const reduced = useReducedMotion();
  const { width: W, height: screenH } = useScreenSize();
  const [box, setBox] = useState(screenH); // Android makes the window shorter for the keyboard by itself
  const [kb, setKb] = useState(0);
  useEffect(() => {
    const ios = Platform.OS === 'ios';
    const a = Keyboard.addListener(ios ? 'keyboardWillShow' : 'keyboardDidShow', (e) => setKb(Math.max(1, e.endCoordinates.height)));
    const b = Keyboard.addListener(ios ? 'keyboardWillHide' : 'keyboardDidHide', () => setKb(0));
    return () => {
      a.remove();
      b.remove();
    };
  }, []);
  const land = W > screenH;
  const typing = kb > 0;
  const top = insets.top + 8;
  const bottom = typing && Platform.OS === 'ios' ? kb + 8 : Math.max(12, insets.bottom - 14);
  const room = Math.max(200, box - top - bottom);

  const [fullH, setFullH] = useState(0);
  const [smallH, setSmallH] = useState(112);
  const [listH, setListH] = useState(0);
  const [barH, setBarH] = useState(70);
  const frameW = look.edge ? 5 : 2; // borders at both ends
  // the picture gives way when the screen is short: rest = everything else on the card
  const [rest, setRest] = useState(190);
  const picture = Math.round(Math.max(56, land ? room - rest : Math.min((W - 48) * 0.72, room * 0.3, room - GAP - LEAST - rest)));
  const words = parts.waiting ? 150 : parts.total ? listH : 72;
  const natural = (parts.total ? HEAD : 12) + words + barH + frameW;
  const few = !land && !typing && fullH + GAP + natural <= room;
  const openH = Math.max(LEAST, room - fullH - GAP);
  const tallH = room - smallH - GAP;
  const canPull = !few && !land;

  const up = useSharedValue(0); // 0 = the card is open, 1 = folded into a row
  const y = useSharedValue(0); // the whole popup pulled down to close
  const show = useSharedValue(0);
  const from = useSharedValue(0);
  const [isUp, setIsUp] = useState(false);
  const force = typing && !land;
  const fold = useDerivedValue(() => (force ? 1 : few ? 0 : up.get()));
  useEffect(() => {
    show.set(reduced ? withTiming(1, { duration: 160 }) : withSpring(1, { duration: 380, dampingRatio: 0.86 }));
    log('ui', `Comments popup: ${parts.total} comments · src/components/feed/TalkPopup.tsx (Panels)`);
  }, []); // eslint-disable-line react-hooks/exhaustive-deps
  const going = useRef(false);
  leave.current = () => {
    if (going.current) return;
    going.current = true;
    Keyboard.dismiss();
    show.set(
      withTiming(0, { duration: 190, easing: EASE_OUT }, () => {
        'worklet';
        scheduleOnRN(onGone);
      })
    );
  };
  const close = () => leave.current();
  const span = Math.max(1, tallH - openH);
  const settle = (to: number) => {
    'worklet';
    up.set(withSpring(to, SPRING));
    scheduleOnRN(setIsUp, to === 1);
  };
  const pull = (simple: boolean) => ({
    activeOffsetY: [-8, 8] as [number, number],
    failOffsetX: [-24, 24] as [number, number],
    enabled: !typing,
    onActivate: () => {
      'worklet';
      from.set(up.get());
    },
    onUpdate: (e: { translationY: number }) => {
      'worklet';
      const d = e.translationY;
      if (simple || !canPull) return y.set(d < 0 ? d * 0.12 : d);
      const p = from.get() - d / span;
      up.set(Math.max(0, Math.min(1, p)));
      y.set(p < 0 ? -p * span : 0);
    },
    onDeactivate: (e: { translationY: number; velocityY: number }) => {
      'worklet';
      if (y.get() > 90 || (y.get() > 8 && e.velocityY > 900)) return scheduleOnRN(close);
      y.set(withSpring(0, SPRING));
      if (!simple && canPull) settle(e.velocityY < -500 ? 1 : e.velocityY > 500 ? 0 : up.get() > 0.5 ? 1 : 0);
    },
  });
  const a = pull(true);
  const cardPan = usePanGesture({ activeOffsetY: a.activeOffsetY, failOffsetX: a.failOffsetX, enabled: a.enabled, onUpdate: a.onUpdate, onDeactivate: a.onDeactivate });
  const b = pull(false);
  const headPan = usePanGesture({ activeOffsetY: b.activeOffsetY, failOffsetX: b.failOffsetX, enabled: b.enabled, onActivate: b.onActivate, onUpdate: b.onUpdate, onDeactivate: b.onDeactivate });
  // over the list only until it is pulled up: from then on the finger scrolls the comments
  const listPan = usePanGesture({ activeOffsetY: b.activeOffsetY, failOffsetX: b.failOffsetX, enabled: b.enabled && !isUp && !few && !land, onActivate: b.onActivate, onUpdate: b.onUpdate, onDeactivate: b.onDeactivate });

  const dim = useAnimatedStyle(() => ({ opacity: show.get() * interpolate(y.get(), [0, 400], [1, 0.2], 'clamp') }));
  const all = useAnimatedStyle(() => ({ opacity: Math.min(1, show.get() * 1.4), transform: [{ translateY: y.get() + (reduced ? 0 : (1 - show.get()) * 40) }, { scale: reduced ? 1 : 0.94 + show.get() * 0.06 }] }));
  const cardSt = useAnimatedStyle(() => (land || !fullH ? {} : { height: fullH + (smallH - fullH) * fold.get() }));
  const fullSt = useAnimatedStyle(() => ({ opacity: interpolate(fold.get(), [0, 0.55], [1, 0], 'clamp') }));
  const smallSt = useAnimatedStyle(() => ({ opacity: interpolate(fold.get(), [0.45, 1], [0, 1], 'clamp') }));
  const panelSt = useAnimatedStyle(() => (land ? {} : { height: few ? natural : openH + (tallH - openH) * fold.get() }));
  const folded = !land && (force || (isUp && !few));

  const paper = [{ borderRadius: look.radius, borderCurve: 'continuous' as const, backgroundColor: look.sheet, overflow: 'hidden' as const }, look.frame, !look.edge && { boxShadow: skinMode.id === 'cartoon' ? `0px 6px 0px ${skinMode.look.lip ?? 'rgba(60,70,100,0.18)'}` : '0px 10px 22px rgba(0,0,0,0.16)' }];
  const inset = Math.max(12, insets.left);
  return (
    <View style={StyleSheet.absoluteFill} onLayout={(e) => setBox(e.nativeEvent.layout.height)}>
      <Animated.View style={[StyleSheet.absoluteFill, { backgroundColor: look.dark ? 'rgba(0,0,0,0.62)' : 'rgba(14,16,22,0.42)' }, dim]}>
        <Pressable style={{ flex: 1 }} onPress={close} accessibilityLabel={t('common.close')} />
      </Animated.View>
      <Animated.View pointerEvents="box-none" accessibilityViewIsModal style={[{ position: 'absolute', left: inset, right: inset, top, height: room, gap: GAP, justifyContent: 'center' }, land && { flexDirection: 'row' }, all]}>
        <GestureDetector gesture={cardPan}>
          <Animated.View collapsable={false} style={[paper, land && { width: '42%' }, cardSt]}>
            <Animated.View pointerEvents={folded ? 'none' : 'auto'} onLayout={(e) => {
                const tall = Math.round(e.nativeEvent.layout.height) + frameW;
                setFullH(tall);
                setRest(tall - picture);
              }} style={[{ padding: PAD }, !land && { position: 'absolute', left: 0, right: 0, top: 0 }, fullSt]}>
              {full(picture)}
            </Animated.View>
            {land ? null : (
              <Animated.View pointerEvents={folded ? 'auto' : 'none'} accessibilityElementsHidden={!folded} importantForAccessibility={folded ? 'auto' : 'no-hide-descendants'} onLayout={(e) => setSmallH(Math.round(e.nativeEvent.layout.height) + frameW)} style={[{ position: 'absolute', left: 0, right: 0, top: 0, padding: PAD, paddingBottom: 8 }, smallSt]}>
                {small}
              </Animated.View>
            )}
          </Animated.View>
        </GestureDetector>
        <Animated.View style={[paper, land && { flex: 1 }, panelSt]}>
          <GestureDetector gesture={headPan}>
            <View collapsable={false} style={{ height: parts.total ? HEAD : 12, justifyContent: 'flex-end', paddingHorizontal: 18 }}>
              {canPull ? <PopGrab look={look} /> : null}
              {parts.total ? <Text accessibilityRole="header" style={{ color: look.ink, fontSize: 16, lineHeight: 22, fontWeight: '600', paddingBottom: 2 }}>{t(parts.total === 1 ? 'cm.one' : 'cm.count', { n: parts.total })}</Text> : null}
            </View>
          </GestureDetector>
          <GestureDetector gesture={listPan}>
            <View collapsable={false} style={{ flex: 1 }}>
              {parts.waiting ? (
                <ActivityIndicator color={look.soft} style={{ marginTop: 40 }} />
              ) : parts.total ? (
                <ScrollView
                  scrollEnabled={land || typing || isUp}
                  onScrollEndDrag={(e) => {
                    // pulled past the top: back to the open card (iPhone; Android lists do not go past their top)
                    if (canPull && !typing && e.nativeEvent.contentOffset.y < -46) settle(0);
                  }}
                  keyboardShouldPersistTaps="handled"
                  showsVerticalScrollIndicator={false}
                >
                  <View onLayout={(e) => setListH(Math.ceil(e.nativeEvent.layout.height))} style={{ paddingHorizontal: 18, paddingBottom: 8 }}>{parts.list}</View>
                </ScrollView>
              ) : (
                <View style={{ height: 72, alignItems: 'center', justifyContent: 'center' }}>
                  <Text style={{ color: look.ink, fontSize: 16, lineHeight: 22, fontWeight: '600' }}>{t('cm.none')}</Text>
                  <Text style={{ color: look.soft, fontSize: 14, lineHeight: 19 }}>{t('cm.noneSub')}</Text>
                </View>
              )}
              {parts.total && !few && !parts.waiting && /^#[0-9a-f]{6}$/i.test(look.sheet) ? <LinearGradient pointerEvents="none" colors={[`${look.sheet}00`, look.sheet]} style={{ position: 'absolute', left: 0, right: 0, bottom: 0, height: 30 }} /> : null}
            </View>
          </GestureDetector>
          <View onLayout={(e) => setBarH(Math.ceil(e.nativeEvent.layout.height))} style={{ paddingHorizontal: PAD, paddingTop: 6, paddingBottom: PAD }}>{parts.bar}</View>
        </Animated.View>
      </Animated.View>
    </View>
  );
}
