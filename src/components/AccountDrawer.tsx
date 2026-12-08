// Account drawer (08/12, Tyson's sketch + approved mockup): tapping the avatar in the top-right capsule slides a
// frosted glass panel in from the right edge, a little over half the screen wide, full height, rounded on its left
// corners. Behind it the page blurs and dims. Inside: my avatar, name, #tag and followers (tap = my profile), then
// Notifications (unread count), History, My QR, Share profile, Import playlists, a line, Settings and Support ZYX.
// Close: tap the blurred page or swipe the panel to the right (no ✕ since 08/12; a small handle on the left edge hints it) (it follows the finger and keeps its speed).
// Motion: the panel slides in on a no-bounce spring (~300 ms); the rows fade in one after another; Reduce Motion
// turns it into a plain fade.
import React, { useEffect, useState } from 'react';
import { Image, Modal, Pressable, Share, StyleSheet, Text, useWindowDimensions, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { BlurView } from 'expo-blur';
import { GestureDetector, GestureHandlerRootView, usePanGesture } from 'react-native-gesture-handler';
import Animated, { FadeIn, useAnimatedStyle, useReducedMotion, useSharedValue, withSpring, withTiming } from 'react-native-reanimated';
import { scheduleOnRN } from 'react-native-worklets';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useTheme } from '../theme/ThemeProvider';
import { SPRING_SETTLE } from '../theme/motion';
import { useT } from '../i18n';
import { useNav } from '../nav/Nav';
import { useProfile } from '../data/profile';
import { currentAccount } from '../data/auth';
import { useUnreadCount } from '../data/notifications';
import { requestTab } from '../nav/homeEvents';
import { userLink } from '../data/shareLink';
import { useActionSheet } from './ActionSheet';
import { openMyQr } from './QrSheet';
import { Tap } from './Tap';

// open from anywhere (the avatar in TopCluster)
const subs = new Set<() => void>();
export function openAccountDrawer() {
  subs.forEach((f) => f());
}

const SPRING = SPRING_SETTLE; // shared: comes to rest with no overshoot (theme/motion.ts)

export function AccountDrawer() {
  const { theme } = useTheme();
  const t = useT();
  const { push } = useNav();
  const sheet = useActionSheet();
  const profile = useProfile();
  const unread = useUnreadCount();
  const reduced = useReducedMotion();
  const insets = useSafeAreaInsets();
  const { width } = useWindowDimensions();
  const W = Math.min(300, Math.max(210, Math.round(width * 0.58)));
  const dark = theme.colors.glassTint === 'dark';
  const text = dark ? '#F2F3F5' : '#15171B';
  const soft = dark ? 'rgba(255,255,255,0.65)' : 'rgba(0,0,0,0.55)';
  const [open, setOpen] = useState(false);
  const x = useSharedValue(W); // panel offset: W = hidden off the right edge, 0 = open
  const shade = useSharedValue(0);

  useEffect(() => {
    const f = () => setOpen(true);
    subs.add(f);
    return () => void subs.delete(f);
  }, []);
  useEffect(() => {
    if (!open) return;
    x.set(W);
    if (reduced) {
      x.set(0);
      shade.set(withTiming(1, { duration: 180 }));
    } else {
      x.set(withSpring(0, SPRING));
      shade.set(withTiming(1, { duration: 260 }));
    }
  }, [open]); // eslint-disable-line react-hooks/exhaustive-deps

  const finish = () => setOpen(false);
  const close = (velocity = 0) => {
    shade.set(withTiming(0, { duration: 200 }));
    if (reduced) {
      x.set(withTiming(W, { duration: 160 }, () => scheduleOnRN(finish)));
      return;
    }
    x.set(withSpring(W, { ...SPRING, velocity, overshootClamping: true }, (done) => done && scheduleOnRN(finish)));
  };
  // run an action after the panel has started closing (pages open under it)
  const go = (fn: () => void) => () => {
    close();
    setTimeout(fn, 180);
  };

  const onUpdate = (e: { translationX: number }) => {
    'worklet';
    x.set(e.translationX < 0 ? e.translationX * 0.12 : e.translationX); // a little resistance when pulled left
    shade.set(1 - Math.max(0, e.translationX) / W);
  };
  const onDeactivate = (e: { translationX: number; velocityX: number }) => {
    'worklet';
    if (e.translationX > W * 0.3 || e.velocityX > 700) scheduleOnRN(close, Math.max(0, e.velocityX));
    else {
      x.set(withSpring(0, { ...SPRING, velocity: e.velocityX }));
      shade.set(withTiming(1, { duration: 160 }));
    }
  };
  const drag = usePanGesture({ activeOffsetX: 10, failOffsetY: [-16, 16], onUpdate, onDeactivate });

  const panelStyle = useAnimatedStyle(() => ({ transform: [{ translateX: x.get() }] }));
  const shadeStyle = useAnimatedStyle(() => ({ opacity: shade.get() }));

  const shareMine = () => {
    const acc = currentAccount();
    if (!acc?.id) return sheet.toast(t('community.needAccount'));
    Share.share({ message: t('profile.shareText', { name: profile.name, link: userLink(acc.id) }) }).catch(() => {});
  };

  // two groups, each in its own frosted card; coloured icon squares like iOS Settings (UI UX Pro Max: one clear
  // hierarchy, grouped actions, 44 pt+ rows)
  type Row = { icon: React.ComponentProps<typeof Ionicons>['name']; label: string; run: () => void; color: string; badge?: number };
  const groups: Row[][] = [
    [
      { icon: 'notifications', label: t('noti.title'), run: () => push({ type: 'notifications' }), color: '#FF3B30', badge: unread },
      { icon: 'calendar', label: t('lib.history'), run: () => push({ type: 'stats' }), color: '#FF9500' },
      { icon: 'qr-code', label: t('profile.myQr'), run: () => setTimeout(openMyQr, 100), color: '#5856D6' },
      { icon: 'share-social', label: t('profile.share'), run: shareMine, color: '#007AFF' },
      { icon: 'download', label: t('import.title'), run: () => push({ type: 'import' }), color: '#34C759' },
    ],
    [
      { icon: 'options', label: t('home.edit.title'), run: () => push({ type: 'homeEdit' }), color: '#AF52DE' }, // the Home filter moved here (08/12 header)
      { icon: 'flame', label: t('streak.borders'), run: () => push({ type: 'borders' }), color: '#FF9500' },
      { icon: 'settings', label: t('tab.settings'), run: () => push({ type: 'settings' }), color: '#8E8E93' },
      { icon: 'heart', label: t('settings.support'), run: () => push({ type: 'support' }), color: '#FF2D55' },
    ],
  ];

  if (!open) return null;
  return (
    <Modal visible transparent animationType="none" statusBarTranslucent onRequestClose={() => close()} supportedOrientations={['portrait', 'landscape-left', 'landscape-right']}>
      <GestureHandlerRootView style={{ flex: 1 }}>
        {/* the page behind: blurred and dimmed; tap to close (the blur's strength never animates, only its opacity) */}
        <Animated.View style={[StyleSheet.absoluteFill, shadeStyle]}>
          <BlurView intensity={18} tint={dark ? 'dark' : 'light'} style={StyleSheet.absoluteFill} />
          <View style={[StyleSheet.absoluteFill, { backgroundColor: dark ? 'rgba(0,0,0,0.28)' : 'rgba(0,0,0,0.12)' }]} />
          <Pressable style={StyleSheet.absoluteFill} onPress={() => close()} accessibilityLabel={t('common.cancel')} />
        </Animated.View>

        <GestureDetector gesture={drag}>
          <Animated.View style={[styles.panel, { width: W, borderColor: dark ? 'rgba(255,255,255,0.22)' : 'rgba(0,0,0,0.1)' }, panelStyle]}>
            <BlurView intensity={70} tint={dark ? 'dark' : 'light'} style={StyleSheet.absoluteFill} />
            <View style={[StyleSheet.absoluteFill, { backgroundColor: dark ? 'rgba(40,44,54,0.35)' : 'rgba(255,255,255,0.35)' }]} />
            {/* a small handle on the left edge: the panel closes with a swipe to the right (no ✕, 08/12) */}
            <View style={[styles.handle, { backgroundColor: dark ? 'rgba(255,255,255,0.35)' : 'rgba(0,0,0,0.2)' }]} />
            {/* everything sits in the middle of the panel's height (08/12: it was stuck near the top) */}
            <View style={{ flex: 1, justifyContent: 'center', paddingTop: insets.top, paddingBottom: insets.bottom, paddingHorizontal: 16 }}>
              <Tap kind="card" radius={22} onPress={go(() => requestTab('library'))} accessibilityLabel={profile.name} style={styles.me}>
                <View style={[styles.av, { backgroundColor: profile.avatarColor }]}>
                  {profile.avatar ? <Image source={{ uri: profile.avatar }} style={StyleSheet.absoluteFill} /> : <Text style={{ color: '#FFFFFF', fontSize: 24, fontWeight: '700' }}>{profile.name.slice(0, 1).toUpperCase()}</Text>}
                </View>
                <Text numberOfLines={1} style={{ color: text, fontSize: 19, fontWeight: '700', marginTop: 12 }}>{profile.name}</Text>
                <View style={{ flexDirection: 'row', alignItems: 'center', gap: 4, marginTop: 3 }}>
                  <Text numberOfLines={1} style={{ color: soft, fontSize: 13 }}>{profile.tag ? `#${profile.tag} · ` : ''}{t('drawer.viewProfile')}</Text>
                  <Ionicons name="chevron-forward" size={13} color={soft} />
                </View>
              </Tap>
              {groups.map((g, gi) => (
                <View key={gi} style={[styles.group, { backgroundColor: dark ? 'rgba(255,255,255,0.07)' : 'rgba(255,255,255,0.55)', borderColor: dark ? 'rgba(255,255,255,0.12)' : 'rgba(0,0,0,0.06)' }]}>
                  {g.map((r, i) => (
                    <Animated.View key={r.label} entering={reduced ? undefined : FadeIn.duration(220).delay(90 + (gi * 5 + i) * 35)}>
                      {i > 0 && <View style={[styles.sep, { backgroundColor: dark ? 'rgba(255,255,255,0.1)' : 'rgba(0,0,0,0.07)' }]} />}
                      <Tap kind="row" radius={14} onPress={go(r.run)} accessibilityLabel={r.label} style={styles.row}>
                        <View style={[styles.ic, { backgroundColor: r.color }]}>
                          <Ionicons name={r.icon} size={16} color="#FFFFFF" />
                        </View>
                        <Text numberOfLines={1} style={{ flex: 1, color: text, fontSize: 15, fontWeight: '600' }}>{r.label}</Text>
                        {r.badge ? (
                          <View style={styles.badge}>
                            <Text style={{ color: '#FFFFFF', fontSize: 11, fontWeight: '700' }}>{r.badge > 99 ? '99+' : r.badge}</Text>
                          </View>
                        ) : (
                          <Ionicons name="chevron-forward" size={15} color={soft} />
                        )}
                      </Tap>
                    </Animated.View>
                  ))}
                </View>
              ))}
            </View>
          </Animated.View>
        </GestureDetector>
      </GestureHandlerRootView>
    </Modal>
  );
}

const styles = StyleSheet.create({
  panel: { position: 'absolute', top: 0, bottom: 0, right: 0, borderTopLeftRadius: 34, borderBottomLeftRadius: 34, borderCurve: 'continuous', borderLeftWidth: StyleSheet.hairlineWidth, overflow: 'hidden' },
  handle: { position: 'absolute', left: 7, top: '50%', marginTop: -22, width: 4, height: 44, borderRadius: 2 },
  me: { alignItems: 'flex-start', paddingHorizontal: 4, marginBottom: 18 },
  av: { width: 64, height: 64, borderRadius: 20, borderCurve: 'continuous', overflow: 'hidden', alignItems: 'center', justifyContent: 'center' },
  group: { borderRadius: 20, borderCurve: 'continuous', borderWidth: StyleSheet.hairlineWidth, paddingHorizontal: 10, marginBottom: 12 },
  row: { flexDirection: 'row', alignItems: 'center', gap: 11, height: 48 },
  ic: { width: 30, height: 30, borderRadius: 9, borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center' },
  sep: { height: StyleSheet.hairlineWidth, marginLeft: 41 },
  badge: { minWidth: 20, height: 20, borderRadius: 10, backgroundColor: '#E5484D', alignItems: 'center', justifyContent: 'center', paddingHorizontal: 5 },
});
