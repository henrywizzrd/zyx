// The Live tab (07/12, Tyson's approved mockup): starting a live room is a page of its own, not a popup.
//   - a preview of the room card exactly as others will see it on Home (cover of the first picked playlist, your name,
//     LIVE); the room name is typed right on the card
//   - who can join (everyone / code only), the 4-digit room code with copy, the playlists to play as a 2-column grid
//   - Go live (red) → the room page
// While you are already in a live room (one per person) the page offers to go back to it instead.
import { GlassFill } from '../components/Glass';
import React, { useEffect, useMemo, useState } from 'react';
import { ActivityIndicator, Modal, ScrollView, StyleSheet, Text, TextInput, View } from 'react-native';
import { useAnimatedBack } from '../nav/SwipeBack';
import { Ionicons } from '@expo/vector-icons';
import { LinearGradient } from 'expo-linear-gradient';
import * as Haptics from 'expo-haptics';
import Animated, { Easing, FadeIn, FadeInDown, FadeOut, useAnimatedStyle, useReducedMotion, useSharedValue, withTiming } from 'react-native-reanimated';
import { useTheme } from '../theme/ThemeProvider';
import { useT } from '../i18n';
import { useNav } from '../nav/Nav';
import { useContentInsets } from '../components/FloatingDock';
import { useActionSheet } from '../components/ActionSheet';
import { useProfile } from '../data/profile';
import { createRoom, reserveRoomCode, setRoomCover, useActiveRoom, type RoomPrivacy } from '../data/rooms';
import { RoomCoverPicker } from '../components/RoomCoverPicker';
import { kvGet, kvSet } from '../data/db';
import { deleteAppFile, saveToApp } from '../data/images';
import { myPlaylists } from '../components/CreateRoomPopup';
import { LIVE_RED, LiveArt, LiveBadge } from '../components/RoomsPanel';
import { SegmentSwitch } from '../components/kit/LibrarySwitch';
import { SmartImage } from '../components/Cover';
import { Avatar, canCopy, copyText } from '../components/PopKit';
import { Tap } from '../components/Tap';

// each countdown number grows in from 70 % (never from nothing) and settles without overshoot
const countIn = () => {
  'worklet';
  const ease = Easing.bezier(0.23, 1, 0.32, 1);
  return {
    initialValues: { opacity: 0, transform: [{ scale: 0.7 }] },
    animations: { opacity: withTiming(1, { duration: 180, easing: ease }), transform: [{ scale: withTiming(1, { duration: 320, easing: ease }) }] },
  };
};

const PAD = 16;
const BG_KEY = 'room.cover';

// 08/12: opened as a page from the Live tab's red "Go live" button (asPage adds a back button); after the room is
// made a 3-2-1 countdown plays, then the room opens
export function CreateRoomScreen({ asPage }: { asPage?: boolean } = {}) {
  const { theme } = useTheme();
  const t = useT();
  const { push, pop: popPage } = useNav();
  const goBack = useAnimatedBack() ?? popPage;
  const [count, setCount] = useState(0); // 3, 2, 1 before the room opens; 0 = hidden
  const sheet = useActionSheet();
  const pad = useContentInsets();
  const profile = useProfile();
  const reduced = useReducedMotion();
  const active = useActiveRoom();
  const { text, textSecondary } = theme.colors;
  const list = useMemo(myPlaylists, []);
  const [name, setName] = useState(() => t('room.defaultName', { name: profile.name }));
  const [privacy, setPrivacy] = useState<RoomPrivacy>('public');
  const [code, setCode] = useState('');
  const [codeFailed, setCodeFailed] = useState(false);
  const [picked, setPicked] = useState<string[]>(() => (list[0] ? [list[0].id] : []));
  const [busy, setBusy] = useState(false);
  // the room's background (07/12): null = the playing song's cover; else a cover link or a photo on this phone
  // kept until another one is picked (08/12): a photo is copied into the app's own folder, and once it has been
  // uploaded for a live, its web link is kept instead so it is not uploaded again
  const [bgPick, setBgPickState] = useState<string | null>(() => kvGet<string>(BG_KEY) ?? null);
  const setBgPick = (uri: string | null) => {
    let keep = uri;
    try {
      if (uri && !uri.startsWith('https://')) keep = saveToApp('room', uri);
    } catch {}
    const old = kvGet<string>(BG_KEY);
    if (old && old !== keep) deleteAppFile(old);
    kvSet(BG_KEY, keep);
    setBgPickState(keep);
  };
  const [bgOpen, setBgOpen] = useState(false);

  // a fresh code each time there is no room (after a live ends, the next one gets a new code)
  useEffect(() => {
    if (active) return;
    let alive = true;
    setCode('');
    setCodeFailed(false);
    reserveRoomCode()
      .then((c) => alive && setCode(c))
      .catch(() => alive && setCodeFailed(true));
    return () => {
      alive = false;
    };
  }, [!!active]); // eslint-disable-line react-hooks/exhaustive-deps

  const toggle = (id: string) => {
    Haptics.selectionAsync().catch(() => {});
    setPicked((p) => (p.includes(id) ? p.filter((x) => x !== id) : [...p, id]));
  };
  const ready = (!!code || codeFailed) && picked.length > 0 && name.trim().length > 0 && !busy;
  // Go live: a red ring spreads out from the button once (07/12)
  const wave = useSharedValue(0);
  const waveStyle = useAnimatedStyle(() => ({ opacity: wave.get() === 0 ? 0 : 0.55 * (1 - wave.get()), transform: [{ scaleX: 1 + wave.get() * 0.12 }, { scaleY: 1 + wave.get() * 0.5 }] }));
  const goLive = async () => {
    if (!ready) return;
    if (!reduced) {
      wave.set(0.001);
      wave.set(withTiming(1, { duration: 520, easing: Easing.bezier(0.23, 1, 0.32, 1) }));
    }
    setBusy(true);
    try {
      const room = await createRoom({ code, name: name.trim(), privacy, playlists: list.filter((p) => picked.includes(p.id)) });
      Haptics.notificationAsync(Haptics.NotificationFeedbackType.Success).catch(() => {});
      // the background is set after the room exists (a photo is uploaded first); the room opens without waiting
      if (bgPick)
        setRoomCover(room.id, bgPick)
          .then((url) => {
            // remember the uploaded link for the next live (the photo on the phone is no longer needed)
            if (url && url !== bgPick && kvGet<string>(BG_KEY) === bgPick) {
              deleteAppFile(bgPick);
              kvSet(BG_KEY, url);
              setBgPickState(url);
            }
          })
          .catch(() => sheet.toast(t('room.cover.fail')));
      if (reduced) push({ type: 'room', id: room.id });
      else {
        for (const n of [3, 2, 1]) {
          setCount(n);
          Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light).catch(() => {});
          await new Promise((r) => setTimeout(r, 750));
        }
        setCount(0);
        push({ type: 'room', id: room.id });
      }
    } catch {
      sheet.toast(t('room.createFail'));
    }
    setBusy(false);
  };
  const copyCode = async () => {
    if (code && (await copyText(code))) sheet.toast(t('room.copied'));
  };

  const cover = list.find((p) => p.id === picked[0])?.thumb;
  const label = (s: string, right?: string) => (
    <View style={styles.labelRow}>
      <Text style={{ color: textSecondary, fontSize: 13, fontWeight: '600' }}>{s}</Text>
      {!!right && <Text style={{ color: text, fontSize: 13, fontWeight: '700' }}>{right}</Text>}
    </View>
  );

  if (active) {
    return (
      <View style={{ flex: 1, paddingTop: pad.top + 10, paddingHorizontal: PAD, alignItems: 'center', justifyContent: 'center', gap: 14 }}>
        <View style={[styles.liveDisc, { backgroundColor: LIVE_RED }]}>
          <Ionicons name="radio" size={34} color="#FFFFFF" />
        </View>
        <Text style={{ color: text, fontSize: 20, fontWeight: '700' }}>{t('room.youreLive')}</Text>
        <Tap kind="button" radius={24} onPress={() => push({ type: 'room', id: active.id })} accessibilityLabel={t('room.openRoom')} style={[styles.goLive, { alignSelf: 'stretch', marginTop: 8 }]}>
          <Text style={styles.goLiveText}>{t('room.openRoom')}</Text>
        </Tap>
      </View>
    );
  }

  return (
    <ScrollView
      showsVerticalScrollIndicator={false}
      keyboardShouldPersistTaps="handled"
      contentContainerStyle={{ paddingTop: pad.top + 10, paddingBottom: pad.bottom + pad.endPadding + 8, paddingHorizontal: PAD, width: '100%', maxWidth: 560, alignSelf: 'center' }}
    >
      <View style={{ flexDirection: 'row', alignItems: 'center', gap: 12 }}>
        {asPage && (
          <Tap kind="button" radius={21} onPress={goBack} hitSlop={8} accessibilityLabel={t('common.back')} style={styles.back}>
            <GlassFill radius={21} solid={0.5} slab dock />
            <Ionicons name="chevron-back" size={22} color={text} />
          </Tap>
        )}
        <Text style={{ color: text, fontSize: asPage ? 24 : 30, fontWeight: '700', letterSpacing: -0.6 }}>{t('room.newLive')}</Text>
      </View>

      {/* preview: the card as it will look on Home; the name is edited right on it */}
      <Animated.View entering={reduced ? undefined : FadeInDown.duration(260)} style={styles.preview}>
        {/* a new background fades in over the old one (keyed by the picture) */}
        <Animated.View key={bgPick ?? cover ?? 'none'} entering={reduced ? undefined : FadeIn.duration(280)} exiting={reduced ? undefined : FadeOut.duration(280)} style={StyleSheet.absoluteFill}>
          <LiveArt uri={bgPick ?? cover} />
        </Animated.View>
        <LinearGradient colors={['rgba(0,0,0,0.25)', 'rgba(0,0,0,0)', 'rgba(0,0,0,0.75)']} locations={[0, 0.35, 1]} style={StyleSheet.absoluteFill} />
        {/* top right: choose the room's background (song / playlist cover, or a photo) */}
        <Tap kind="button" radius={20} haptic="light" onPress={() => setBgOpen(true)} accessibilityLabel={t('room.cover.title')} style={styles.bgBtn}>
          <GlassFill radius={20} solid={0.3} dark />
          <Ionicons name="image-outline" size={20} color="#FFFFFF" />
        </Tap>
        <View style={styles.hostChip}>
          <Avatar name={profile.name} uri={profile.avatar} size={28} />
          <Text numberOfLines={1} style={{ color: '#FFFFFF', fontSize: 13, fontWeight: '700' }}>{profile.name}</Text>
        </View>
        <View style={{ position: 'absolute', left: 14, right: 14, bottom: 14, gap: 8 }}>
          <TextInput
            value={name}
            onChangeText={setName}
            maxLength={40}
            placeholder={t('room.name')}
            placeholderTextColor="rgba(255,255,255,0.6)"
            selectionColor={LIVE_RED}
            multiline
            blurOnSubmit
            returnKeyType="done"
            accessibilityLabel={t('room.name')}
            style={styles.nameInput}
          />
          <Text style={{ color: 'rgba(255,255,255,0.75)', fontSize: 11.5, fontWeight: '600' }}>{t('room.tapName')}</Text>
          <View style={{ flexDirection: 'row', alignItems: 'center', gap: 8 }}>
            <LiveBadge />
            <Text style={{ color: 'rgba(255,255,255,0.8)', fontSize: 12, fontWeight: '600' }}>{t('room.preview')}</Text>
          </View>
        </View>
      </Animated.View>
      <Text style={{ color: textSecondary, fontSize: 12, textAlign: 'center', marginTop: 8 }}>{t('room.previewHint')}</Text>

      {label(t('room.privacy'))}
      <SegmentSwitch options={[t('room.public'), t('room.private')]} index={privacy === 'public' ? 0 : 1} onChange={(i) => setPrivacy(i === 0 ? 'public' : 'private')} />
      <Text style={{ color: textSecondary, fontSize: 12.5, lineHeight: 17, marginTop: 6, marginHorizontal: 4 }}>{t(privacy === 'public' ? 'room.hint.public' : 'room.hint.private')}</Text>

      {label(t('room.playlistsToPlay'), t('room.selected', { n: picked.length }))}
      {list.length === 0 ? (
        <Text style={{ color: textSecondary, fontSize: 13 }}>{t('room.noPlaylists')}</Text>
      ) : (
        <View style={{ gap: 6 }}>
          {list.map((p) => {
            const on = picked.includes(p.id);
            return (
              <Tap key={p.id} kind="row" radius={16} onPress={() => toggle(p.id)} accessibilityRole="checkbox" accessibilityState={{ checked: on }} accessibilityLabel={p.title} style={[styles.plRow, on && { borderColor: LIVE_RED }]}>
                <GlassFill radius={16} solid={0.45} slab />
                <View style={styles.plThumb}>
                  {p.id === 'liked' ? (
                    <View style={[StyleSheet.absoluteFill, { backgroundColor: '#5B3FD0', alignItems: 'center', justifyContent: 'center' }]}>
                      <Ionicons name="heart" size={20} color="#FFFFFF" />
                    </View>
                  ) : p.thumb ? (
                    <SmartImage url={p.thumb} size={150} style={StyleSheet.absoluteFill} />
                  ) : (
                    <View style={[StyleSheet.absoluteFill, { alignItems: 'center', justifyContent: 'center' }]}>
                      <Ionicons name="musical-notes" size={20} color={textSecondary} />
                    </View>
                  )}
                </View>
                <View style={{ flex: 1, minWidth: 0 }}>
                  <Text numberOfLines={1} style={{ color: text, fontSize: 14.5, fontWeight: '700' }}>{p.id === 'liked' ? t('lib.liked') : p.title}</Text>
                  <Text numberOfLines={1} style={{ color: textSecondary, fontSize: 12, fontWeight: '600', marginTop: 1 }}>{t('col.songs', { n: p.count })}</Text>
                </View>
                <View style={[styles.checkRow, on ? { backgroundColor: LIVE_RED, borderColor: LIVE_RED } : { borderColor: textSecondary }]}>
                  {on && <Ionicons name="checkmark" size={14} color="#FFFFFF" />}
                </View>
              </Tap>
            );
          })}
        </View>
      )}

      {/* the room code on one line, copy next to it */}
      <View style={{ flexDirection: 'row', alignItems: 'center', gap: 10, marginTop: 18, marginHorizontal: 4 }}>
        <Text style={{ color: textSecondary, fontSize: 13, fontWeight: '600' }}>{t('room.code')}</Text>
        {code ? (
          <Text style={{ color: text, fontSize: 17, fontWeight: '700', letterSpacing: 3 }}>{code}</Text>
        ) : codeFailed ? (
          <Text style={{ color: textSecondary, fontSize: 13 }}>—</Text>
        ) : (
          <ActivityIndicator color={textSecondary} />
        )}
        {!!code && canCopy() && (
          <Tap kind="button" radius={14} onPress={copyCode} hitSlop={8} accessibilityLabel={t('room.copy')}>
            <Ionicons name="copy-outline" size={17} color={textSecondary} />
          </Tap>
        )}
      </View>

      <View>
        <Animated.View pointerEvents="none" style={[styles.wave, waveStyle]} />
        <Tap kind="button" radius={28} disabled={!ready} onPress={goLive} accessibilityLabel={t('room.goLive')} style={[styles.goLive, { opacity: ready ? 1 : 0.45 }]}>
          {busy ? <ActivityIndicator color="#FFFFFF" /> : <Ionicons name="radio" size={20} color="#FFFFFF" />}
          <Text style={styles.goLiveText}>{t('room.goLive')}</Text>
        </Tap>
      </View>
      <RoomCoverPicker visible={bgOpen} hasCustom={!!bgPick} onClose={() => setBgOpen(false)} onPick={setBgPick} />
      <Modal visible={count > 0} transparent animationType="fade" statusBarTranslucent>
        <View style={styles.countWrap}>
          <Animated.Text key={count} entering={countIn} style={styles.countText}>
            {count}
          </Animated.Text>
          <Text style={{ color: 'rgba(255,255,255,0.8)', fontSize: 15, fontWeight: '600', marginTop: 8 }}>{t('room.startingLive')}</Text>
        </View>
      </Modal>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  labelRow: { flexDirection: 'row', alignItems: 'baseline', justifyContent: 'space-between', marginTop: 22, marginBottom: 8, marginHorizontal: 2 },
  preview: { alignSelf: 'center', width: 260, height: 300, borderRadius: 28, borderCurve: 'continuous', overflow: 'hidden', marginTop: 16 },
  bgBtn: { position: 'absolute', top: 12, right: 12, width: 40, height: 40, borderRadius: 20, alignItems: 'center', justifyContent: 'center', overflow: 'hidden' },
  hostChip: { position: 'absolute', top: 10, left: 10, flexDirection: 'row', alignItems: 'center', gap: 8, padding: 5, paddingRight: 12, borderRadius: 20, backgroundColor: 'rgba(0,0,0,0.38)', maxWidth: 220 },
  nameInput: { color: '#FFFFFF', fontSize: 26, fontWeight: '700', letterSpacing: -0.3, paddingVertical: 2, borderBottomWidth: 1.5, borderStyle: 'dashed', borderBottomColor: 'rgba(255,255,255,0.5)' },
  digit: { flex: 1, height: 54, borderRadius: 16, borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center' },
  grid: { flexDirection: 'row', flexWrap: 'wrap', gap: 10 },
  pl: { flexBasis: '47%', flexGrow: 1, borderRadius: 18, borderCurve: 'continuous', padding: 8, borderWidth: 2, borderColor: 'transparent' },
  plCover: { aspectRatio: 1, borderRadius: 12, overflow: 'hidden' },
  plRow: { flexDirection: 'row', alignItems: 'center', gap: 12, padding: 6, paddingRight: 14, borderRadius: 16, borderCurve: 'continuous', borderWidth: 2, borderColor: 'transparent' },
  plThumb: { width: 46, height: 46, borderRadius: 11, overflow: 'hidden' },
  checkRow: { width: 24, height: 24, borderRadius: 12, borderWidth: 1.5, alignItems: 'center', justifyContent: 'center' },
  check: { position: 'absolute', top: 14, right: 14, width: 24, height: 24, borderRadius: 12, borderWidth: 1.5, alignItems: 'center', justifyContent: 'center' },
  back: { width: 42, height: 42, borderRadius: 21, alignItems: 'center', justifyContent: 'center', overflow: 'hidden' },
  countWrap: { flex: 1, backgroundColor: 'rgba(20,4,8,0.88)', alignItems: 'center', justifyContent: 'center' },
  countText: { color: '#FFFFFF', fontSize: 120, fontWeight: '900', textShadowColor: LIVE_RED, textShadowRadius: 40 },
  goLive: { marginTop: 24, height: 56, borderRadius: 28, backgroundColor: LIVE_RED, flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 8 },
  wave: { position: 'absolute', left: 0, right: 0, bottom: 0, height: 56, borderRadius: 28, borderWidth: 3, borderColor: LIVE_RED },
  goLiveText: { color: '#FFFFFF', fontSize: 16, fontWeight: '700' },
  liveDisc: { width: 76, height: 76, borderRadius: 38, alignItems: 'center', justifyContent: 'center' },
});
