// The Live tab (08/12 redesign, approved v2 mockup). Live left Home's switcher and lives here:
//  - header: Alex · "Live" · red "Go live" (or "Your room" while you are on air)
//  - friends on air: a row of avatars with a red ring
//  - everyone live: the busiest room as one featured card (the only thing that moves: its equaliser bars), then a
//    compact list of 66 pt rows (cover with a red dot, room name, song · host, listener count), "Show N more"
//  - a small "Enter a room code" row for private rooms
// Pull down to refresh. Rooms carry no genre yet, so the mockup's genre chips are not here.
import React, { useCallback, useEffect, useState } from 'react';
import { ActivityIndicator, Image, RefreshControl, ScrollView, StyleSheet, Text, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { LinearGradient } from 'expo-linear-gradient';
import * as Haptics from 'expo-haptics';
import Animated, { FadeIn, useAnimatedScrollHandler, useAnimatedStyle, useReducedMotion, useSharedValue, withDelay, withRepeat, withSequence, withTiming } from 'react-native-reanimated';
import { useTheme } from '../theme/ThemeProvider';
import { useT, type StringKey } from '../i18n';
import { useNav } from '../nav/Nav';
import { useContentInsets } from '../components/FloatingDock';
import { useActionSheet } from '../components/ActionSheet';
import { joinRoomByCode, listPublicRooms, useActiveRoom, type Room } from '../data/rooms';
import { getFollowingIds } from '../data/community';
import { LIVE_RED, LiveArt, LiveBadge, liveFor } from '../components/RoomsPanel';
import { SmartImage } from '../components/Cover';
import { GlassFill, glassShadow } from '../components/Glass';
import { Tap } from '../components/Tap';
import { HEADER_GAP, HEADER_H, TabHeader } from '../components/TabHeader';
import { Bone, Pulse, RowBones } from '../components/Skeleton';
import { Count } from '../components/Count';
import { log } from '../data/applog';
import { useDockCollapse } from '../components/dockCollapse';

const PAD = 16;
const ROW_H = 66;
const SHOW = 8;
const cover = (r: Room) => r.coverUrl ?? r.nowPlaying?.track.thumb ?? r.playlists.find((p) => p.thumb)?.thumb;
const fmt = (n: number) => (n >= 1000 ? `${(n / 1000).toFixed(n >= 10000 ? 0 : 1)}k` : String(n));

// three bars that bounce, only on the featured room
function Eq() {
  const reduced = useReducedMotion();
  const bars = [useSharedValue(0.4), useSharedValue(0.8), useSharedValue(0.55)];
  useEffect(() => {
    if (reduced) return;
    bars.forEach((b, i) => {
      b.value = withDelay(i * 120, withRepeat(withSequence(withTiming(1, { duration: 320 + i * 60 }), withTiming(0.3, { duration: 280 + i * 40 })), -1, true));
    });
  }, [reduced]); // eslint-disable-line react-hooks/exhaustive-deps
  const styles3 = bars.map((b) =>
    // eslint-disable-next-line react-hooks/rules-of-hooks
    useAnimatedStyle(() => ({ transform: [{ scaleY: b.value }] }))
  );
  return (
    <View style={{ flexDirection: 'row', alignItems: 'flex-end', gap: 2.5, height: 14 }}>
      {styles3.map((st, i) => (
        <Animated.View key={i} style={[{ width: 3, height: 14, borderRadius: 1.5, backgroundColor: '#FFFFFF', transformOrigin: 'bottom' }, st]} />
      ))}
    </View>
  );
}

export function LiveTabScreen() {
  const { theme } = useTheme();
  const t = useT();
  const { push } = useNav();
  const sheet = useActionSheet();
  const pad = useContentInsets();
  const active = useActiveRoom();
  const { text, textSecondary } = theme.colors;
  const dark = theme.colors.glassTint === 'dark';
  const [rooms, setRooms] = useState<Room[] | null>(null);
  const [following, setFollowing] = useState<Set<string>>(new Set());
  const [refreshing, setRefreshing] = useState(false);
  const [all, setAll] = useState(false);
  const [busy, setBusy] = useState(false);
  const scrollY = useSharedValue(0); // for the header's scroll-edge fade and the dock collapse
  const onScroll = useAnimatedScrollHandler((e) => {
    scrollY.value = e.contentOffset.y;
  });
  useDockCollapse(scrollY);

  const load = useCallback(async () => {
    try {
      setRooms(await listPublicRooms());
    } catch {
      setRooms((r) => r ?? []);
    }
  }, []);
  useEffect(() => {
    load();
    getFollowingIds(300).then((ids) => setFollowing(new Set(ids))).catch(() => {});
  }, [load]);
  const refresh = async () => {
    setRefreshing(true);
    await load();
    setRefreshing(false);
  };

  const join = async (code: string) => {
    if (busy) return;
    setBusy(true);
    try {
      const room = await joinRoomByCode(code);
      Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light).catch(() => {});
      push({ type: 'room', id: room.id });
    } catch (e: any) {
      Haptics.notificationAsync(Haptics.NotificationFeedbackType.Error).catch(() => {});
      const known = ['not_found', 'too_many_attempts', 'ended', 'full', 'hosting'].includes(e?.message);
      sheet.toast(t(known ? (`room.err.${e?.message}` as StringKey) : 'room.err.generic'));
      load();
    }
    setBusy(false);
  };
  const open = (r: Room) => (active?.id === r.id ? push({ type: 'room', id: r.id }) : join(r.code));
  const askCode = () => sheet.openInput({ title: t('live.joinCode'), placeholder: t('live.codeHint'), numeric: true, onSubmit: (c) => /^\d{4}$/.test(c.trim()) && join(c.trim()) });
  const goLive = () => {
    log('ui', 'live tab: go live');
    if (active) push({ type: 'room', id: active.id });
    else push({ type: 'goLive' });
  };

  const list = [...(rooms ?? [])].sort((a, b) => b.listenerCount - a.listenerCount);
  const friends = list.filter((r) => following.has(r.hostId));
  const featured = list[0];
  const rest = list.slice(1);
  const shown = all ? rest : rest.slice(0, SHOW);

  const liveBtn = (
    <Tap kind="button" radius={22} haptic="light" onPress={goLive} accessibilityLabel={active ? t('live.myRoom') : t('live.goLive')} style={styles.liveBtn}>
      <Ionicons name="radio" size={16} color="#FFFFFF" />
      <Text numberOfLines={1} style={{ color: '#FFFFFF', fontSize: 14, fontWeight: '800' }}>{active ? t('live.myRoom') : t('live.goLive')}</Text>
    </Tap>
  );

  return (
    <View style={{ flex: 1 }}>
      <Animated.ScrollView
        onScroll={onScroll}
        scrollEventThrottle={16}
        showsVerticalScrollIndicator={false}
        refreshControl={<RefreshControl refreshing={refreshing} onRefresh={refresh} tintColor={textSecondary} progressViewOffset={pad.top + HEADER_H} />}
        contentContainerStyle={{ paddingTop: pad.top + HEADER_GAP + HEADER_H + 10, paddingBottom: pad.bottom + pad.endPadding + 8 }}
      >
        {/* 0: friends on air */}
        <View>
          {friends.length > 0 && (
            <>
              <Text style={[styles.section, { color: text }]}>{t('live.friends')}</Text>
              <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={{ paddingHorizontal: PAD, gap: 14 }}>
                {friends.map((r) => (
                  <Tap key={r.id} kind="card" radius={36} onPress={() => open(r)} accessibilityLabel={r.hostName} style={{ width: 72, alignItems: 'center' }}>
                    <View style={styles.friendRing}>
                      <View style={styles.friendAv}>
                        {r.hostAvatar ? <Image source={{ uri: r.hostAvatar }} style={StyleSheet.absoluteFill} /> : <Text style={{ color: '#FFFFFF', fontSize: 22, fontWeight: '800' }}>{r.hostName.slice(0, 1).toUpperCase()}</Text>}
                      </View>
                    </View>
                    <View style={{ marginTop: -8 }}>
                      <LiveBadge small />
                    </View>
                    <Text numberOfLines={1} style={{ color: text, fontSize: 12, marginTop: 4 }}>{r.hostName}</Text>
                  </Tap>
                ))}
              </ScrollView>
            </>
          )}
        </View>
        {/* 1: enter a code */}
        <View style={{ paddingHorizontal: PAD, marginTop: friends.length ? 18 : 0 }}>
          <Tap kind="row" radius={16} onPress={askCode} style={[styles.codeRow, glassShadow(0.3, !dark)]}>
            <GlassFill radius={16} solid={0.4} />
            <Ionicons name="keypad-outline" size={18} color={textSecondary} />
            <Text style={{ flex: 1, color: textSecondary, fontSize: 14 }}>{t('live.joinCode')}</Text>
            {busy ? <ActivityIndicator color={textSecondary} /> : <Ionicons name="chevron-forward" size={16} color={textSecondary} />}
          </Tap>
        </View>
        {/* 2: spacer so the sticky title is index 3 */}
        <View style={{ height: 14 }} />
        {/* 3: section title */}
        <View style={{ paddingHorizontal: PAD, paddingVertical: 8 }}>
          <Text style={[styles.sectionNoPad, { color: text }]}>
            {t('live.everyone')} <Text style={{ color: textSecondary, fontWeight: '500' }}>{rooms ? list.length : ''}</Text>
          </Text>
        </View>
        {/* 4: the rooms */}
        <View style={{ paddingHorizontal: PAD }}>
          {rooms === null ? (
            // the shape of what is coming: the featured card, then rows
            <View>
              <Pulse>
                <Bone w="100%" h={200} r={24} style={{ marginTop: 4, marginBottom: 10 }} />
              </Pulse>
              <RowBones count={4} rowH={ROW_H} trailing />
            </View>
          ) : list.length === 0 ? (
            <Animated.View entering={FadeIn.duration(220)} style={styles.hero}>
              <LinearGradient colors={['#5A1420', '#1A0E1E', '#2E1A5A']} locations={[0, 0.5, 1]} start={{ x: 0, y: 0 }} end={{ x: 1, y: 1 }} style={StyleSheet.absoluteFill} />
              <View style={{ alignSelf: 'flex-start' }}>
                <LiveBadge small />
              </View>
              <Text style={{ color: '#FFFFFF', fontSize: 22, fontWeight: '700', lineHeight: 27, marginTop: 10 }}>{t('room.emptyLine')}</Text>
              <Tap kind="button" radius={22} onPress={goLive} style={[styles.liveBtn, { alignSelf: 'flex-start', marginTop: 16 }]}>
                <Ionicons name="radio" size={16} color="#FFFFFF" />
                <Text style={{ color: '#FFFFFF', fontSize: 14, fontWeight: '800' }}>{t('live.goLive')}</Text>
              </Tap>
            </Animated.View>
          ) : (
            <>
              {featured && (
                <Tap kind="card" radius={24} onPress={() => open(featured)} accessibilityLabel={featured.name} style={styles.featured}>
                  <LiveArt uri={cover(featured)} />
                  <LinearGradient colors={['rgba(0,0,0,0.2)', 'rgba(0,0,0,0)', 'rgba(0,0,0,0.8)']} locations={[0, 0.35, 1]} style={StyleSheet.absoluteFill} />
                  <View style={{ flexDirection: 'row', alignItems: 'center', gap: 8 }}>
                    <LiveBadge small />
                    <Text style={styles.featLabel}>{t('live.busiest')}</Text>
                    <View style={{ flex: 1 }} />
                    <Eq />
                  </View>
                  <View style={{ flex: 1 }} />
                  <Text numberOfLines={1} style={styles.featName}>{featured.name}</Text>
                  <Text numberOfLines={1} style={styles.featSub}>
                    {featured.nowPlaying ? `${featured.nowPlaying.track.title} · ` : ''}
                    {featured.hostName}
                  </Text>
                  <Text style={[styles.featSub, { marginTop: 2 }]}>
                    👥 {t('live.listeners', { n: fmt(featured.listenerCount) })} · {liveFor(featured.createdAt)}
                  </Text>
                </Tap>
              )}
              {shown.map((r) => (
                <Tap key={r.id} kind="row" radius={14} onPress={() => open(r)} accessibilityLabel={r.name} style={styles.row}>
                  <View>
                    {cover(r) ? <SmartImage url={cover(r)!} size={120} style={styles.rowCover} /> : <View style={[styles.rowCover, { backgroundColor: '#2A2A33' }]} />}
                    <View style={[styles.rowDot, { borderColor: theme.colors.bg }]} />
                  </View>
                  <View style={{ flex: 1 }}>
                    <Text numberOfLines={1} style={{ color: text, fontSize: 15, fontWeight: '700' }}>{r.name}</Text>
                    <Text numberOfLines={1} style={{ color: textSecondary, fontSize: 12.5, marginTop: 2 }}>
                      {r.nowPlaying ? `${r.nowPlaying.track.title} · ` : ''}
                      {r.hostName}
                    </Text>
                  </View>
                  <View style={{ alignItems: 'flex-end' }}>
                    <Count value={fmt(r.listenerCount)} prefix="👥 " style={{ color: text, fontSize: 13, fontWeight: '700' }} />
                    <Text style={{ color: textSecondary, fontSize: 11 }}>{liveFor(r.createdAt)}</Text>
                  </View>
                </Tap>
              ))}
              {!all && rest.length > SHOW && (
                <Tap kind="button" radius={20} onPress={() => setAll(true)} style={[styles.more, { borderColor: theme.colors.border ?? 'rgba(128,128,128,0.3)' }]}>
                  <Text style={{ color: text, fontSize: 14, fontWeight: '700' }}>{t('live.more', { n: rest.length - SHOW })}</Text>
                </Tap>
              )}
            </>
          )}
        </View>
      </Animated.ScrollView>
      <TabHeader top={pad.top + HEADER_GAP} title={t('tab.live')} right={liveBtn} y={scrollY} />
    </View>
  );
}

const styles = StyleSheet.create({
  section: { fontSize: 18, fontWeight: '700', marginBottom: 10, paddingHorizontal: PAD },
  sectionNoPad: { fontSize: 18, fontWeight: '700' },
  liveBtn: { height: 40, paddingHorizontal: 14, flexShrink: 0, borderRadius: 20, backgroundColor: LIVE_RED, flexDirection: 'row', alignItems: 'center', gap: 6 },
  friendRing: { width: 68, height: 68, borderRadius: 34, borderWidth: 2.5, borderColor: LIVE_RED, alignItems: 'center', justifyContent: 'center' },
  friendAv: { width: 58, height: 58, borderRadius: 29, overflow: 'hidden', backgroundColor: '#5A3A8A', alignItems: 'center', justifyContent: 'center' },
  codeRow: { height: 48, borderRadius: 16, flexDirection: 'row', alignItems: 'center', gap: 10, paddingHorizontal: 14, overflow: 'hidden' },
  hero: { borderRadius: 24, overflow: 'hidden', padding: 18, marginTop: 6 },
  featured: { height: 200, borderRadius: 24, borderCurve: 'continuous', overflow: 'hidden', padding: 14, marginTop: 4, marginBottom: 10 },
  featLabel: { color: 'rgba(255,255,255,0.85)', fontSize: 12.5, fontWeight: '700' },
  featName: { color: '#FFFFFF', fontSize: 20, fontWeight: '800' },
  featSub: { color: 'rgba(255,255,255,0.8)', fontSize: 13, marginTop: 3 },
  row: { height: ROW_H, flexDirection: 'row', alignItems: 'center', gap: 12 },
  rowCover: { width: 50, height: 50, borderRadius: 12 },
  rowDot: { position: 'absolute', top: -3, right: -3, width: 13, height: 13, borderRadius: 7, backgroundColor: LIVE_RED, borderWidth: 2 },
  more: { height: 44, borderRadius: 22, borderWidth: 1, alignItems: 'center', justifyContent: 'center', marginTop: 8 },
});
