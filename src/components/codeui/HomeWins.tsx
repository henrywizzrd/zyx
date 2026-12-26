// Home in the Code theme (approved mock "Home 4"): my playlists and the hours of this month side by side, then what was
// played last as rows. The other sections keep their own content and only stand in a window (HomeScreen, CodeSection).
import React, { useMemo, useState } from 'react';
import { StyleSheet, useWindowDimensions, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { useT } from '../../i18n';
import { useNav } from '../../nav/Nav';
import { getHoursThisMonth, getMuseumMonth, useDbVersion, type RecentItem } from '../../data/db';
import { SmartImage } from '../Cover';
import { Tap } from '../Tap';
import { Text } from '../T';
import { CODE, Dots, MONO, Win, WinBar, WinFill, WIN_GAP } from './Win';

export type DeskItem = { key: string; title: string; thumb?: string; icon: React.ComponentProps<typeof Ionicons>['name']; iconBg?: string; open: () => void };
const DAYS = 13;

function lastDays(): { hours: number; v: number[] } {
  const now = new Date();
  const map = new Map<string, number>();
  for (const back of [1, 0]) {
    const m = new Date(now.getFullYear(), now.getMonth() - back, 1);
    if (back && now.getDate() >= DAYS) continue;
    getMuseumMonth(m.getFullYear(), m.getMonth()).forEach((d) => map.set(d.day, d.minutes));
  }
  const v = Array.from({ length: DAYS }, (_, i) => {
    const d = new Date(now.getFullYear(), now.getMonth(), now.getDate() - (DAYS - 1 - i));
    return map.get(`${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`) ?? 0;
  });
  const top = Math.max(30, ...v);
  return { hours: getHoursThisMonth(), v: v.map((x) => x / top) };
}

// width: the page between the windows' outer edges
export function HomeDesk({ all, onMore, onNew }: { all: DeskItem[]; onMore: () => void; onNew: () => void }) {
  const t = useT();
  const { push } = useNav();
  const dbv = useDbVersion();
  const { width: W } = useWindowDimensions();
  const st = useMemo(lastDays, [dbv]);
  const full = W - WIN_GAP * 2;
  const right = Math.max(132, Math.round(full * 0.392));
  const left = full - right - 6;
  const cell = Math.floor((left - 26 - 20) / 3);
  const shown = all.slice(0, 6);
  const rest = all.length - shown.length;
  const h = 42 + cell * 2 + 10 + 46;
  const round = (n: number) => (n >= 10 ? Math.round(n) : Math.round(n * 10) / 10);
  return (
    <View style={{ flexDirection: 'row', gap: 6, marginHorizontal: -8 }}>
      <Win name={t('code.playlists')} icon="folder" on onPress={onMore} style={{ width: left, height: h }}>
        <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 10, paddingHorizontal: 13, paddingTop: 2 }}>
          {shown.map((e) => (
            <Tap key={e.key} kind="card" radius={12} onPress={e.open} accessibilityLabel={e.title} style={{ width: cell, height: cell, borderRadius: 12, overflow: 'hidden', backgroundColor: e.iconBg ?? '#24365C', alignItems: 'center', justifyContent: 'center' }}>
              {e.thumb ? <SmartImage url={e.thumb} size={180} style={StyleSheet.absoluteFill} /> : <Ionicons name={e.icon} size={Math.round(cell * 0.42)} color="#FFFFFF" />}
            </Tap>
          ))}
          {shown.length < 6 ? (
            <Tap kind="card" radius={12} onPress={onNew} accessibilityLabel={t('home.createPlaylist')} style={{ width: cell, height: cell, borderRadius: 12, borderWidth: 1.5, borderStyle: 'dashed', borderColor: '#3B5480', alignItems: 'center', justifyContent: 'center' }}>
              <Ionicons name="add" size={24} color={CODE.mint} />
            </Tap>
          ) : null}
        </View>
        <Tap kind="row" radius={8} onPress={onMore} style={{ position: 'absolute', left: 14, right: 14, bottom: 0, height: 44, justifyContent: 'center' }}>
          <Text numberOfLines={1} style={{ color: CODE.dim, fontSize: 13 }}>{rest > 0 ? t('code.andMore', { name: shown[0].title, n: all.length - 1 }) : t('code.items', { n: all.length })}</Text>
        </Tap>
      </Win>
      <Tap kind="card" radius={CODE.r} onPress={() => push({ type: 'stats' })} accessibilityLabel={t('profile.hoursMonthLine', { n: round(st.hours) })} style={{ width: right, height: h }}>
        <WinFill />
        <WinBar name={t('code.hours')} icon="time-outline" />
        <View style={{ paddingHorizontal: 14, flex: 1 }}>
          <Text numberOfLines={1} adjustsFontSizeToFit style={{ color: '#F1F7FA', fontSize: 40, lineHeight: 44, fontWeight: '600' }}>
            {round(st.hours)}
            <Text style={[{ fontSize: 16, color: CODE.mint }, MONO]}>h</Text>
          </Text>
          <Text numberOfLines={1} style={{ color: CODE.dim, fontSize: 13, marginTop: 1 }}>{t('code.thisMonth')}</Text>
          <View style={{ position: 'absolute', left: 14, right: 14, bottom: 14 }}>
            <Dots v={st.v} rows={Math.max(5, Math.min(10, Math.floor((h - 42 - 64 - 26) / 7)))} step={(right - 28) / DAYS} />
          </View>
        </View>
      </Tap>
    </View>
  );
}

const mmss = (s?: number) => (s ? `${Math.floor(s / 60)}:${String(Math.floor(s % 60)).padStart(2, '0')}` : '');
export function RecentRows({ items, label, onOpen, likedTitle }: { items: RecentItem[]; label: Record<string, string>; onOpen: (r: RecentItem) => void; likedTitle: string }) {
  const t = useT();
  const ago = (at: number) => {
    const m = Math.max(1, Math.round((Date.now() - at) / 60000));
    return m < 60 ? `${m}m` : m < 1440 ? `${Math.round(m / 60)}h` : `${Math.round(m / 1440)}d`;
  };
  return (
    <View style={{ marginHorizontal: -10, marginTop: -2 }}>
      {items.slice(0, 4).map((r) => {
        const song = r.kind === 'search';
        const title = r.kind === 'liked' ? likedTitle : r.title;
        return (
          <Tap key={`${r.kind}:${r.id}`} kind="row" radius={10} onPress={() => onOpen(r)} accessibilityLabel={title} style={styles.row}>
            <View style={[styles.art, r.kind === 'artist' && { borderRadius: 21 }, r.kind === 'liked' && { backgroundColor: '#5B3CC4' }]}>
              {r.kind !== 'liked' && r.thumb ? <SmartImage url={r.thumb} size={132} style={StyleSheet.absoluteFill} /> : <Ionicons name={r.kind === 'liked' ? 'heart' : 'musical-notes'} size={19} color="#FFFFFF" />}
            </View>
            <View style={{ flex: 1, minWidth: 0 }}>
              <Text numberOfLines={1} style={{ color: '#F1F7FA', fontSize: 15, fontWeight: '600' }}>{title}</Text>
              <Text numberOfLines={1} style={{ color: CODE.dim, fontSize: 13, marginTop: 1 }}>{song ? r.track?.artist ?? label[r.kind] : label[r.kind] ?? t('kind.playlist')}</Text>
            </View>
            <Text style={[{ color: CODE.dim, fontSize: 12.5 }, MONO]}>{song && r.track?.duration ? mmss(r.track.duration) : ago(r.playedAt)}</Text>
          </Tap>
        );
      })}
    </View>
  );
}

const styles = StyleSheet.create({
  row: { flexDirection: 'row', alignItems: 'center', gap: 12, paddingHorizontal: 9, paddingVertical: 7, borderRadius: 10 },
  art: { width: 42, height: 42, borderRadius: 10, overflow: 'hidden', backgroundColor: '#24365C', alignItems: 'center', justifyContent: 'center' },
});
