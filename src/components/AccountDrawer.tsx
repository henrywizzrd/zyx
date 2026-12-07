// Account drawer (08/12, Tyson's sketch + approved mockup): tapping the avatar in the top-right capsule slides a
// frosted glass panel in from the right edge, a little over half the screen wide, full height, rounded on its left
// corners. Behind it the page blurs and dims. Inside: my avatar, name, #tag and followers (tap = my profile), then
// Notifications (unread count), History, My QR, Share profile, Import playlists, a line, Settings and Support ZYX.
// Close: tap the blurred page, the ✕, or swipe the panel to the right (it follows the finger and keeps its speed).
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

const SPRING = { duration: 320, dampingRatio: 1 };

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

  const rows: { icon: React.ComponentProps<typeof Ionicons>['name']; label: string; run: () => void; badge?: number; tint?: string; line?: boolean }[] = [
    { icon: 'notifications-outline', label: t('noti.title'), run: () => push({ type: 'notifications' }), badge: unread },
    { icon: 'calendar-outline', label: t('lib.history'), run: () => push({ type: 'stats' }) },
    { icon: 'qr-code-outline', label: t('profile.myQr'), run: () => setTimeout(openMyQr, 100) },
    { icon: 'share-outline', label: t('profile.share'), run: shareMine },
    { icon: 'download-outline', label: t('import.title'), run: () => push({ type: 'import' }) },
    { icon: 'settings-outline', label: t('tab.settings'), run: () => push({ type: 'settings' }), line: true },
    { icon: 'heart', label: t('settings.support'), run: () => push({ type: 'support' }), tint: '#E5484D' },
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
            <View style={{ paddingTop: insets.top + 14, paddingLeft: 18, paddingRight: 14, flex: 1 }}>
              <Tap kind="button" radius={17} onPress={() => close()} hitSlop={10} accessibilityLabel={t('common.cancel')} style={[styles.x, { backgroundColor: dark ? 'rgba(255,255,255,0.12)' : 'rgba(0,0,0,0.06)' }]}>
                <Ionicons name="close" size={18} color={text} />
              </Tap>
              <Tap kind="card" radius={18} onPress={go(() => requestTab('library'))} accessibilityLabel={profile.name} style={{ alignSelf: 'flex-start', marginTop: 8 }}>
                <View style={[styles.av, { backgroundColor: profile.avatarColor }]}>
                  {profile.avatar ? <Image source={{ uri: profile.avatar }} style={StyleSheet.absoluteFill} /> : <Text style={{ color: '#FFFFFF', fontSize: 22, fontWeight: '700' }}>{profile.name.slice(0, 1).toUpperCase()}</Text>}
                </View>
              </Tap>
              <Text numberOfLines={1} style={{ color: text, fontSize: 18, fontWeight: '700', marginTop: 10 }}>{profile.name}</Text>
              {!!profile.tag && <Text numberOfLines={1} style={{ color: soft, fontSize: 12.5, marginTop: 2 }}>#{profile.tag}</Text>}
              <View style={{ height: 18 }} />
              {rows.map((r, i) => (
                <Animated.View key={r.label} entering={reduced ? undefined : FadeIn.duration(220).delay(90 + i * 35)}>
                  {r.line && <View style={[styles.sep, { backgroundColor: dark ? 'rgba(255,255,255,0.14)' : 'rgba(0,0,0,0.08)' }]} />}
                  <Tap kind="row" radius={14} onPress={go(r.run)} accessibilityLabel={r.label} style={styles.row}>
                    <View style={[styles.ic, { backgroundColor: r.tint ? 'rgba(229,72,77,0.2)' : dark ? 'rgba(255,255,255,0.12)' : 'rgba(0,0,0,0.06)' }]}>
                      <Ionicons name={r.icon} size={18} color={r.tint ?? text} />
                    </View>
                    <Text numberOfLines={1} style={{ flex: 1, color: text, fontSize: 15, fontWeight: '600' }}>{r.label}</Text>
                    {!!r.badge && (
                      <View style={styles.badge}>
                        <Text style={{ color: '#FFFFFF', fontSize: 11, fontWeight: '700' }}>{r.badge > 99 ? '99+' : r.badge}</Text>
                      </View>
                    )}
                  </Tap>
                </Animated.View>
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
  x: { position: 'absolute', right: 14, top: 0, width: 34, height: 34, borderRadius: 17, alignItems: 'center', justifyContent: 'center', zIndex: 2 },
  av: { width: 58, height: 58, borderRadius: 18, borderCurve: 'continuous', overflow: 'hidden', alignItems: 'center', justifyContent: 'center' },
  row: { flexDirection: 'row', alignItems: 'center', gap: 12, height: 48 },
  ic: { width: 34, height: 34, borderRadius: 11, borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center' },
  sep: { height: StyleSheet.hairlineWidth, marginVertical: 8 },
  badge: { minWidth: 20, height: 20, borderRadius: 10, backgroundColor: '#E5484D', alignItems: 'center', justifyContent: 'center', paddingHorizontal: 5 },
});
