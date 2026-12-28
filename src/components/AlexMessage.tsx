// The streak messages (08/12; since 28/12 drawn by StreakCard.tsx, without Alex): a card in the middle of the screen with the
// days, the last week and one thing to do. At most one message per app open.
//  - unlock: a streak milestone was reached -> wear the new profile border
//  - risk:   evening, nothing played today, the streak would end -> play now / spend the weekly keep-streak
//  - hello:  first open of the day with a streak going -> play the song they were on
// The header Alex (AlexButton) opens the customizer on tap; a long press brings the last message back. While a
// message was put off ("Later") Alex keeps a red dot.
import React, { useEffect, useRef, useSyncExternalStore } from 'react';
import { AppState, Pressable, StyleSheet, View } from 'react-native';
import { Modal } from './kit/Modal';
import { StreakCard } from './StreakCard';
import Animated, { useAnimatedStyle, useReducedMotion, useSharedValue, withTiming } from 'react-native-reanimated';
import { scheduleOnRN } from 'react-native-worklets';
import { EASE_OUT } from '../theme/motion';
import * as Haptics from './vibrate';
import { useT, type StringKey } from '../i18n';
import { Alex } from './Alex';
import { Tap } from './Tap';
import { useNav } from '../nav/Nav';
import { requestTab } from '../nav/homeEvents';
import { getStreak, markUnlockSeen, spendFreeze, wearBorder, dayKey, BORDERS, type BorderId } from '../data/streak';
import { kvGet, kvSet } from '../data/db';
import { usePlayerPick } from '../player/PlayerProvider';
import { useAlexNow } from '../data/alexBrain';
import { log } from '../data/applog';

type Kind = 'unlock' | 'risk' | 'hello';
interface Msg {
  kind: Kind;
  border?: BorderId;
  days: number;
}

let current: Msg | null = null; // showing now
let last: Msg | null = null; // for the long press
let unread = false; // put off with "Later"
const subs = new Set<() => void>();
const emit = () => subs.forEach((f) => f());
const useMsgState = () =>
  useSyncExternalStore(
    (f) => (subs.add(f), () => subs.delete(f)),
    () => current
  );
const useUnread = () =>
  useSyncExternalStore(
    (f) => (subs.add(f), () => subs.delete(f)),
    () => unread
  );

const K_SHOWN = 'alex.msgShown'; // { day, kinds[] } so each kind shows once a day
function pickMessage(): Msg | null {
  const s = getStreak();
  const today = dayKey();
  const shown = kvGet<{ day: string; kinds: Kind[] }>(K_SHOWN);
  const done = shown?.day === today ? shown.kinds : [];
  const hour = new Date().getHours();
  let m: Msg | null = null;
  if (s.newUnlock) m = { kind: 'unlock', border: s.newUnlock, days: BORDERS.find((b) => b.id === s.newUnlock)!.days };
  else if (s.atRisk && hour >= 18 && !done.includes('risk')) m = { kind: 'risk', days: s.current };
  else if (s.current > 0 && !s.listenedToday && hour >= 5 && !done.includes('hello') && !done.includes('risk')) m = { kind: 'hello', days: s.current };
  if (m) kvSet(K_SHOWN, { day: today, kinds: [...done, m.kind] });
  return m;
}
export function showAlexMessage(m: Msg | null = pickMessage()) {
  if (!m) return;
  current = m;
  last = m;
  unread = false;
  if (m.kind === 'unlock' && m.border) markUnlockSeen(m.border);
  log('ui', `streak card: ${m.kind}, ${m.days} days · src/components/AlexMessage.tsx (showAlexMessage)`);
  emit();
}
export const reopenAlexMessage = () => last && showAlexMessage(last);
const close = (later: boolean) => {
  current = null;
  unread = later;
  emit();
};

// Checks for a message when the app opens and each time it comes back to the front. The host itself only listens
// for "is there a message"; everything else (player state, theme) lives in the popup, mounted only while one shows
export function AlexMessageHost() {
  const m = useMsgState();
  useEffect(() => {
    const timers = new Set<ReturnType<typeof setTimeout>>();
    const soon = (ms: number) => {
      const id = setTimeout(() => {
        timers.delete(id);
        showAlexMessage();
      }, ms);
      timers.add(id);
    };
    soon(1800); // after the app has settled
    const sub = AppState.addEventListener('change', (st) => st === 'active' && soon(800));
    return () => {
      timers.forEach(clearTimeout);
      sub.remove();
    };
  }, []);
  return m ? <StreakPopup m={m} /> : null;
}

function StreakPopup({ m }: { m: Msg }) {
  const t = useT();
  const reduced = useReducedMotion();
  const { track, isPlaying, togglePlay } = usePlayerPick('track', 'isPlaying', 'togglePlay');
  // 0 = hidden, 1 = shown. In: a calm 96 % → 100 % with a fade (no bounce). Out: the same, quicker, then unmount —
  // a Modal that just disappears reads as a glitch
  const show = useSharedValue(0);
  useEffect(() => {
    show.set(withTiming(1, { duration: 220, easing: EASE_OUT }));
  }, [show]);
  const leaving = useRef(false);
  const dismiss = (later: boolean, then?: () => void) => {
    if (leaving.current) return;
    leaving.current = true;
    const end = () => {
      then?.();
      close(later);
    };
    show.set(withTiming(0, { duration: 150, easing: EASE_OUT }, (done) => done && scheduleOnRN(end)));
  };
  const shade = useAnimatedStyle(() => ({ opacity: show.get() }));
  const card = useAnimatedStyle(() => ({ opacity: show.get(), transform: [{ scale: reduced ? 1 : 0.96 + 0.04 * show.get() }] }));

  const name = m.border ? t(`border.${m.border}` as StringKey) : '';
  const unlock = m.kind === 'unlock' && m.border ? m.border : null;
  const has = track.id !== 'none';
  const freeze = m.kind === 'risk' && getStreak().freezeLeft;
  return (
    <Modal name="StreakCard" visible transparent animationType="none" statusBarTranslucent onRequestClose={() => dismiss(true)} supportedOrientations={['portrait', 'landscape-left', 'landscape-right']}>
      <Animated.View style={[StyleSheet.absoluteFill, shade]}>
        <Pressable style={[StyleSheet.absoluteFill, { backgroundColor: 'rgba(0,0,0,0.45)' }]} onPress={() => dismiss(true)} accessibilityLabel={t('alexMsg.later')} />
      </Animated.View>
      <View pointerEvents="box-none" style={styles.center}>
        <Animated.View style={card}>
          <StreakCard
            days={m.days}
            title={t('streakCard.days')}
            sub={t(`streakCard.${m.kind}` as StringKey, { border: name })}
            song={!unlock && has ? { title: track.title, artist: track.artist, thumb: track.thumb, label: t('streakCard.resume'), onPress: () => dismiss(false, () => !isPlaying && togglePlay()) } : null}
            border={unlock ? { id: unlock, name, label: t('streakCard.wear'), onPress: () => dismiss(false, () => wearBorder(unlock)) } : null}
            button={!unlock && !has ? { label: t('streakCard.find'), onPress: () => dismiss(false, () => requestTab('search')) } : null}
            quiet={freeze ? { label: t('streakCard.freeze'), onPress: () => dismiss(false, () => spendFreeze()) } : null}
            later={{ label: t('alexMsg.later'), onPress: () => dismiss(true) }}
          />
        </Animated.View>
      </View>
    </Modal>
  );
}

// Alex in a tab header: tap = customizer, long press = the last message again; red dot while a message was put off
export function AlexButton({ size = 44 }: { size?: number }) {
  const { push } = useNav();
  const t = useT();
  const dot = useUnread();
  const { mood } = useAlexNow(); // his eyes follow the hour and how much the user has been listening
  return (
    <Tap
      kind="button"
      radius={size / 2}
      onPress={() => push({ type: 'alex' })}
      onLongPress={() => {
        Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light).catch(() => {});
        reopenAlexMessage();
      }}
      accessibilityLabel={t('alex.open')}
      style={{ width: size, height: size }}
    >
      <Alex size={size} mood={mood} />
      {dot && <View style={styles.dot} />}
    </Tap>
  );
}

const styles = StyleSheet.create({
  center: { flex: 1, alignItems: 'center', justifyContent: 'center' },
  dot: { position: 'absolute', right: -1, top: -1, width: 13, height: 13, borderRadius: 8, backgroundColor: '#E5484D', borderWidth: 2, borderColor: '#000000' },
});
