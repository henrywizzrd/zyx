// Notifications (08/12, Tyson's approved mockup): opened from the avatar menu. Filters All / Live / Following /
// Posts, then Today and Earlier. Unread rows have a dot on the left; everything is marked read a moment after the
// page opens (so the dots are still seen). Row actions: Join (red) on a live room that is still on, Follow back on a
// new follower you don't follow yet. Tapping a row opens the person, the room, or Support ZYX for a milestone.
import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { ActivityIndicator, FlatList, Image, RefreshControl, StyleSheet, Text, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import * as Haptics from 'expo-haptics';
import Animated, { FadeIn, useReducedMotion } from 'react-native-reanimated';
import { useTheme } from '../theme/ThemeProvider';
import { useT } from '../i18n';
import { useNav } from '../nav/Nav';
import { useContentInsets } from '../components/FloatingDock';
import { PageHeader } from '../components/SettingsUI';
import { GlassFill } from '../components/Glass';
import { Tap } from '../components/Tap';
import { useActionSheet } from '../components/ActionSheet';
import { popMode } from '../theme/pop';
import { fetchNotifications, markAllRead, type Noti } from '../data/notifications';
import { NeedAccount, setFollow } from '../data/community';
import { joinRoomByCode } from '../data/rooms';
import { timeAgo } from '../data/social';
import { currentAccount } from '../data/auth';
import { LIVE_RED } from '../components/RoomsPanel';
import type { StringKey } from '../i18n';

type Filter = 'all' | 'live' | 'follow' | 'post';
const FILTERS: Filter[] = ['all', 'live', 'follow', 'post'];
const inFilter = (n: Noti, f: Filter) =>
  f === 'all' || (f === 'live' && n.kind === 'live') || (f === 'follow' && n.kind === 'follow') || (f === 'post' && (n.kind === 'repost' || n.kind === 'comment'));

export function NotificationsScreen() {
  const { theme } = useTheme();
  const t = useT();
  const { push } = useNav();
  const sheet = useActionSheet();
  const pad = useContentInsets();
  const reduced = useReducedMotion();
  const { text, textSecondary } = theme.colors;
  const pop = popMode.on;
  const lang = theme.language === 'vi' ? 'vi' : 'en';
  const [list, setList] = useState<Noti[] | null>(null);
  const [failed, setFailed] = useState(false);
  const [refreshing, setRefreshing] = useState(false);
  const [filter, setFilter] = useState<Filter>('all');
  const [followed, setFollowed] = useState<Set<string>>(new Set());

  const load = useCallback(async () => {
    try {
      setList(await fetchNotifications(lang));
      setFailed(false);
    } catch {
      setFailed(true);
    }
  }, [lang]);
  useEffect(() => {
    load();
    const id = setTimeout(() => markAllRead(), 1500);
    return () => clearTimeout(id);
  }, [load]);

  const shown = useMemo(() => (list ?? []).filter((n) => inFilter(n, filter)), [list, filter]);
  const today = new Date().toDateString();
  const rows = useMemo(() => {
    const out: ({ head: string } | Noti)[] = [];
    let last = '';
    for (const n of shown) {
      const h = new Date(n.at).toDateString() === today ? t('noti.today') : t('noti.earlier');
      if (h !== last) out.push({ head: h });
      last = h;
      out.push(n);
    }
    return out;
  }, [shown, today, t]);

  const sentence = (n: Noti) => {
    const who = n.actor?.name ?? 'ZYX';
    switch (n.kind) {
      case 'follow':
        return t('noti.follow', { name: who });
      case 'repost':
        return t('noti.repost', { name: who });
      case 'comment':
        return t('noti.comment', { name: who });
      case 'live':
        return t('noti.live', { name: who, room: n.body ?? '' });
      default:
        return t('noti.milestone', { title: n.body ?? '' });
    }
  };
  const join = async (n: Noti) => {
    if (!n.roomCode) return;
    try {
      const room = await joinRoomByCode(n.roomCode);
      Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light).catch(() => {});
      push({ type: 'room', id: room.id });
    } catch {
      sheet.toast(t('room.err.ended'));
      load();
    }
  };
  const followBack = async (n: Noti) => {
    if (!n.actor) return;
    setFollowed((s) => new Set(s).add(n.actor!.id));
    try {
      await setFollow(n.actor.id, true);
    } catch (e) {
      setFollowed((s) => {
        const c = new Set(s);
        c.delete(n.actor!.id);
        return c;
      });
      sheet.toast(t(e instanceof NeedAccount ? 'community.needAccount' : 'community.failed'));
    }
  };
  const open = (n: Noti) => {
    if (n.kind === 'milestone') return push({ type: 'support' });
    if (n.kind === 'live' && n.roomLive) return join(n);
    if (n.actor) push({ type: 'user', id: n.actor.id });
  };

  const pill = (label: string, bg: string, fg: string, onPress: () => void) => (
    <Tap kind="button" radius={16} haptic="light" onPress={onPress} accessibilityLabel={label} style={[styles.pill, { backgroundColor: bg }, pop && { borderWidth: 2, borderColor: popMode.ink }]}>
      <Text style={{ color: fg, fontSize: 12.5, fontWeight: '700' }}>{label}</Text>
    </Tap>
  );

  const renderRow = ({ item, index }: { item: { head: string } | Noti; index: number }) => {
    if ('head' in item) return <Text style={[styles.head, { color: text }]}>{item.head}</Text>;
    const n = item;
    const ring = n.kind === 'live' && n.roomLive;
    const right =
      n.kind === 'live' && n.roomLive
        ? pill(t('noti.join'), LIVE_RED, '#FFFFFF', () => join(n))
        : n.kind === 'follow' && n.actor && !n.iFollowBack && !followed.has(n.actor.id)
          ? pill(t('noti.followBack'), theme.colors.accent, theme.colors.onAccent, () => followBack(n))
          : null;
    const sub =
      n.kind === 'live'
        ? `${timeAgo(n.at, lang)}${n.roomLive ? ` · ${t('noti.listening', { n: n.listeners ?? 0 })}` : ` · ${t('noti.ended')}`}`
        : n.kind === 'comment' && n.body
          ? `“${n.body}” · ${timeAgo(n.at, lang)}`
          : timeAgo(n.at, lang);
    return (
      <Animated.View entering={reduced || index > 10 ? undefined : FadeIn.duration(200).delay(index * 30)}>
        <Tap kind="row" radius={16} onPress={() => open(n)} accessibilityLabel={sentence(n)} style={styles.row}>
          {!n.read && <View style={[styles.unread, { backgroundColor: theme.colors.accent }]} />}
          <View style={[styles.avRing, ring && { borderColor: LIVE_RED }]}>
            {n.kind === 'milestone' ? (
              <View style={[styles.av, { backgroundColor: '#8B5CF6', alignItems: 'center', justifyContent: 'center' }]}>
                <Ionicons name="heart" size={20} color="#FFFFFF" />
              </View>
            ) : n.actor?.avatar ? (
              <Image source={{ uri: n.actor.avatar }} style={styles.av} />
            ) : (
              <View style={[styles.av, { backgroundColor: n.actor?.color ?? '#8E6CF0', alignItems: 'center', justifyContent: 'center' }]}>
                <Text style={{ color: '#FFFFFF', fontWeight: '700' }}>{(n.actor?.name ?? '?').slice(0, 1).toUpperCase()}</Text>
              </View>
            )}
          </View>
          <View style={{ flex: 1, minWidth: 0 }}>
            <Text numberOfLines={2} style={{ color: text, fontSize: 14.5, lineHeight: 20 }}>{sentence(n)}</Text>
            <Text numberOfLines={1} style={{ color: textSecondary, fontSize: 12.5, marginTop: 2 }}>{sub}</Text>
          </View>
          {right}
        </Tap>
      </Animated.View>
    );
  };

  const signedIn = !!currentAccount();
  return (
    <View style={{ flex: 1 }}>
      <FlatList
        data={rows}
        keyExtractor={(r, i) => ('head' in r ? `h${r.head}` : r.id) + i}
        renderItem={renderRow}
        initialNumToRender={12}
        refreshControl={<RefreshControl refreshing={refreshing} onRefresh={async () => (setRefreshing(true), await load(), setRefreshing(false))} tintColor={text} />}
        contentContainerStyle={{ paddingTop: pad.top + 8, paddingBottom: pad.bottom + pad.endPadding, paddingHorizontal: 16, width: '100%', maxWidth: 560, alignSelf: 'center' }}
        ListHeaderComponent={
          <View>
            <View style={{ flexDirection: 'row', alignItems: 'center' }}>
              <View style={{ flex: 1 }}>
                <PageHeader title={t('noti.title')} />
              </View>
              {signedIn && (
                <Tap kind="button" radius={14} onPress={() => (markAllRead(), setList((l) => l?.map((n) => ({ ...n, read: true })) ?? l))} hitSlop={8} accessibilityLabel={t('noti.readAll')}>
                  <Text style={{ color: theme.colors.accentText, fontSize: 14, fontWeight: '700' }}>{t('noti.readAll')}</Text>
                </Tap>
              )}
            </View>
            <View style={styles.chips}>
              {FILTERS.map((f) => {
                const on = f === filter;
                return (
                  <Tap key={f} kind="button" radius={16} haptic="select" onPress={() => setFilter(f)} accessibilityState={{ selected: on }} accessibilityLabel={t(`noti.f.${f}` as StringKey)} style={[styles.chip, on && { backgroundColor: text }]}>
                    {!on && !pop && <GlassFill radius={16} solid={0.4} />}
                    <Text style={{ color: on ? theme.colors.bg : text, fontSize: 13, fontWeight: '700' }}>{t(`noti.f.${f}` as StringKey)}</Text>
                  </Tap>
                );
              })}
            </View>
          </View>
        }
        ListEmptyComponent={
          list === null && !failed ? (
            <ActivityIndicator color={text} style={{ marginTop: 40 }} />
          ) : (
            <View style={{ alignItems: 'center', paddingTop: 48, gap: 8 }}>
              <Ionicons name={failed ? 'cloud-offline-outline' : 'notifications-outline'} size={34} color={textSecondary} />
              <Text style={{ color: text, fontSize: 16, fontWeight: '700' }}>{t(failed ? 'noti.failed' : signedIn ? 'noti.empty' : 'community.needAccount')}</Text>
              {!failed && signedIn && <Text style={{ color: textSecondary, fontSize: 13, textAlign: 'center' }}>{t('noti.emptyHint')}</Text>}
            </View>
          )
        }
      />
    </View>
  );
}

const styles = StyleSheet.create({
  chips: { flexDirection: 'row', flexWrap: 'wrap', gap: 8, marginTop: 14, marginBottom: 4 },
  chip: { height: 32, paddingHorizontal: 13, borderRadius: 16, alignItems: 'center', justifyContent: 'center', overflow: 'hidden' },
  head: { fontSize: 17, fontWeight: '700', marginTop: 18, marginBottom: 4 },
  row: { flexDirection: 'row', alignItems: 'center', gap: 12, paddingVertical: 9, paddingLeft: 10 },
  unread: { position: 'absolute', left: 0, top: '50%', width: 6, height: 6, marginTop: -3, borderRadius: 3 },
  avRing: { width: 48, height: 48, borderRadius: 24, borderWidth: 2, borderColor: 'transparent', alignItems: 'center', justifyContent: 'center' },
  av: { width: 40, height: 40, borderRadius: 20 },
  pill: { height: 32, paddingHorizontal: 13, borderRadius: 16, alignItems: 'center', justifyContent: 'center' },
});
