// Home "For right now" (08/12): cards for what people do at this time of day (before work, studying, working out,
// just woke up, winding down…). Tapping one searches a fitting mix and plays it; "Sleep" also sets a 30 min sleep
// timer. Moments the user picked in onboarding come first. Sits after Recently played, before Trending.
import React, { useMemo, useState } from 'react';
import { ActivityIndicator, ScrollView, StyleSheet, Text, View } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import * as Haptics from 'expo-haptics';
import { useT, type StringKey } from '../i18n';
import { searchSongs } from '../music/ytmusic';
import { toTrack } from '../music/lazy';
import { usePlayerPick } from '../player/PlayerProvider';
import { sleepMinutes } from '../player/sleepTimer';
import { kvGet } from '../data/db';
import { log } from '../data/applog';
import { useActionSheet } from './ActionSheet';
import { Tap } from './Tap';

export type MomentId = 'wake' | 'work' | 'study' | 'workout' | 'commute' | 'chill' | 'focus' | 'party' | 'sleep';
export const MOMENTS: MomentId[] = ['wake', 'work', 'study', 'workout', 'commute', 'chill', 'focus', 'party', 'sleep'];
const EMOJI: Record<MomentId, string> = { wake: '☀️', work: '💼', study: '📚', workout: '🏋️', commute: '🚌', chill: '🍃', focus: '🎧', party: '🎉', sleep: '🌙' };
const COLORS: Record<MomentId, [string, string]> = {
  wake: ['#FFB547', '#FF7A59'],
  work: ['#4F7CFF', '#2A3D8F'],
  study: ['#6C5CE7', '#3B2E8F'],
  workout: ['#FF4D6D', '#A3122E'],
  commute: ['#20B2AA', '#11615C'],
  chill: ['#5BD1A0', '#23795A'],
  focus: ['#3A86FF', '#1B3F80'],
  party: ['#FF4FD8', '#7A1FA2'],
  sleep: ['#3D3B8E', '#14123A'],
};
// what to search for each moment (Vietnamese-leaning mixes; the user's region still shapes the results)
const QUERY: Record<MomentId, string> = {
  wake: 'nhạc buổi sáng nhẹ nhàng',
  work: 'nhạc lofi làm việc',
  study: 'nhạc học bài tập trung lofi',
  workout: 'nhạc tập gym sôi động',
  commute: 'nhạc chill đi đường',
  chill: 'nhạc chill acoustic',
  focus: 'nhạc tập trung không lời',
  party: 'nhạc remix sôi động',
  sleep: 'nhạc dễ ngủ piano',
};

// The order for the hour: moments that fit now first, then the ones the user picked in onboarding
export function momentsForNow(h = new Date().getHours()): MomentId[] {
  const now: MomentId[] =
    h >= 5 && h < 9 ? ['wake', 'workout', 'commute', 'work']
    : h >= 9 && h < 12 ? ['work', 'study', 'focus', 'chill']
    : h >= 12 && h < 14 ? ['chill', 'work', 'study', 'focus']
    : h >= 14 && h < 18 ? ['study', 'work', 'workout', 'focus']
    : h >= 18 && h < 22 ? ['chill', 'workout', 'party', 'study']
    : ['sleep', 'chill', 'focus', 'study'];
  const picked = (kvGet<MomentId[]>('onboard.moments') ?? []).filter((m) => MOMENTS.includes(m));
  const order = [...now, ...picked.filter((m) => !now.includes(m))];
  return [...order, ...MOMENTS.filter((m) => !order.includes(m))].slice(0, 6);
}

export function MomentsSection({ Title }: { Title: React.ComponentType<{ title: string }> }) {
  const t = useT();
  const sheet = useActionSheet();
  const { playTrack } = usePlayerPick('playTrack');
  const [busy, setBusy] = useState<MomentId | null>(null);
  const list = useMemo(() => momentsForNow(), []);
  const play = async (m: MomentId) => {
    if (busy) return;
    setBusy(m);
    log('ui', `home moments: ${m}`);
    try {
      const songs = (await searchSongs(QUERY[m])).slice(0, 25).map(toTrack);
      if (!songs.length) throw new Error('empty');
      Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light).catch(() => {});
      playTrack(songs[0], songs);
      if (m === 'sleep') {
        sleepMinutes(30);
        sheet.toast(t('moment.sleepSet'));
      }
    } catch {
      sheet.toast(t('moment.fail'));
    }
    setBusy(null);
  };
  return (
    <View>
      <Title title={t('home.section.moments')} />
      <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={{ gap: 10, paddingRight: 16 }} style={{ marginHorizontal: -16, paddingLeft: 16 }}>
        {list.map((m) => (
          <Tap key={m} kind="card" radius={20} onPress={() => play(m)} accessibilityLabel={t(`moment.${m}` as StringKey)} style={styles.card}>
            <LinearGradient colors={COLORS[m]} start={{ x: 0, y: 0 }} end={{ x: 1, y: 1 }} style={StyleSheet.absoluteFill} />
            <Text style={styles.emoji}>{EMOJI[m]}</Text>
            <View style={{ flex: 1 }} />
            <Text numberOfLines={2} style={styles.name}>{t(`moment.${m}` as StringKey)}</Text>
            <Text numberOfLines={1} style={styles.sub}>{m === 'sleep' ? t('moment.sleepSub') : t('moment.playMix')}</Text>
            {busy === m && (
              <View style={[StyleSheet.absoluteFill, styles.busy]}>
                <ActivityIndicator color="#FFFFFF" />
              </View>
            )}
          </Tap>
        ))}
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  card: { width: 132, height: 150, borderRadius: 20, borderCurve: 'continuous', overflow: 'hidden', padding: 12 },
  emoji: { fontSize: 30 },
  name: { color: '#FFFFFF', fontSize: 15, fontWeight: '800', lineHeight: 19 },
  sub: { color: 'rgba(255,255,255,0.8)', fontSize: 11.5, marginTop: 3 },
  busy: { backgroundColor: 'rgba(0,0,0,0.35)', alignItems: 'center', justifyContent: 'center' },
});
