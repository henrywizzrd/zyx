// Home "For right now" (08/12, second pass after Tyson's feedback): what fits THIS hour of THIS person's day.
// The day is picked from what they do (onboarding: office job, student, freelance…): an office worker at 7:00 gets
// "Before work", at 9:00 "At work", at 12:00 "Lunch break", after 17:30 "On the way home"… The cards are real
// playlists for that moment (YouTube Music playlist search), each showing its own cover; tap opens the playlist.
// Results are kept for the day per moment, so Home does not search again on every visit.
import React, { useEffect, useState } from 'react';
import { EdgeFade } from './kit/EdgeFade';
import { ScrollView, StyleSheet, View } from 'react-native';
import { Text } from './T';
import { LinearGradient } from 'expo-linear-gradient';
import Animated, { FadeIn } from 'react-native-reanimated';
import { useT, type StringKey } from '../i18n';
import { useTheme } from '../theme/ThemeProvider';
import { searchPlaylists, type Card } from '../music/ytmusic';
import { useNav } from '../nav/Nav';
import { kvGet, kvSet } from '../data/db';
import { log } from '../data/applog';
import { dayKey } from '../data/streak';
import { SmartImage } from './Cover';
import { Bone, Pulse } from './Skeleton';
import { Tap } from './Tap';

export type MomentId = 'wake' | 'work' | 'study' | 'workout' | 'commute' | 'chill' | 'focus' | 'party' | 'sleep';
type Slot = { from: number; key: string; query: string }; // from = hour (decimal) the slot starts

// One day per kind of person. Keys are i18n keys under moment.*; queries lean Vietnamese
const OFFICE: Slot[] = [
  { from: 5, key: 'wakeUp', query: 'playlist nhạc buổi sáng nhẹ nhàng' },
  { from: 6.5, key: 'beforeWork', query: 'playlist nhạc trước giờ đi làm' },
  { from: 8, key: 'atWork', query: 'playlist nhạc làm việc văn phòng tập trung' },
  { from: 11.5, key: 'lunch', query: 'playlist nhạc chill giờ nghỉ trưa' },
  { from: 13.5, key: 'afternoonWork', query: 'playlist lofi làm việc buổi chiều' },
  { from: 17.5, key: 'wayHome', query: 'playlist nhạc tan làm đi đường' },
  { from: 19, key: 'evening', query: 'playlist nhạc thư giãn buổi tối' },
  { from: 22.5, key: 'sleep', query: 'playlist nhạc dễ ngủ' },
];
const STUDENT: Slot[] = [
  { from: 5, key: 'wakeUp', query: 'playlist nhạc buổi sáng năng lượng' },
  { from: 6.5, key: 'beforeClass', query: 'playlist nhạc trên đường đi học' },
  { from: 8, key: 'inClass', query: 'playlist nhạc học bài tập trung' },
  { from: 11.5, key: 'lunch', query: 'playlist nhạc chill giờ nghỉ trưa' },
  { from: 13.5, key: 'study', query: 'playlist lofi học bài' },
  { from: 17, key: 'workout', query: 'playlist nhạc tập thể dục sôi động' },
  { from: 19, key: 'homework', query: 'playlist nhạc làm bài tập buổi tối' },
  { from: 22.5, key: 'sleep', query: 'playlist nhạc dễ ngủ' },
];
const FREE: Slot[] = [
  { from: 5, key: 'wakeUp', query: 'playlist nhạc buổi sáng nhẹ nhàng' },
  { from: 8, key: 'deepWork', query: 'playlist nhạc tập trung không lời' },
  { from: 11.5, key: 'lunch', query: 'playlist nhạc chill giờ nghỉ trưa' },
  { from: 13.5, key: 'create', query: 'playlist nhạc sáng tạo cảm hứng' },
  { from: 17.5, key: 'workout', query: 'playlist nhạc tập gym sôi động' },
  { from: 19, key: 'evening', query: 'playlist nhạc thư giãn buổi tối' },
  { from: 22.5, key: 'sleep', query: 'playlist nhạc dễ ngủ' },
];
function dayFor(job: string | null): Slot[] {
  if (job === 'school' || job === 'uni') return STUDENT;
  if (job === 'freelance' || job === 'creative') return FREE;
  return OFFICE; // office, other, or skipped
}
export function slotNow(job = kvGet<string>('onboard.job') ?? null, d = new Date()): Slot {
  const h = d.getHours() + d.getMinutes() / 60;
  const day = dayFor(job);
  let cur = day[day.length - 1]; // before 5:00 = the last slot (sleep)
  for (const s of day) if (h >= s.from) cur = s;
  return cur;
}

const CACHE = 'home.moments'; // { day, key, cards }
const GRADS: [string, string][] = [
  ['#6C5CE7', '#3B2E8F'],
  ['#4F7CFF', '#2A3D8F'],
  ['#FF4D6D', '#A3122E'],
  ['#20B2AA', '#11615C'],
  ['#FFB547', '#C2410C'],
  ['#3D3B8E', '#14123A'],
];

export function MomentsSection({ Title }: { Title: React.ComponentType<{ title: string; right?: React.ReactNode }> }) {
  const t = useT();
  const { theme, landscape } = useTheme();
  const { push } = useNav();
  const [slot] = useState(() => slotNow());
  const [cards, setCards] = useState<Card[] | null>(() => {
    const c = kvGet<{ day: string; key: string; cards: Card[] }>(CACHE);
    return c && c.day === dayKey() && c.key === slot.key ? c.cards : null;
  });
  const [failed, setFailed] = useState(false);
  useEffect(() => {
    if (cards) return;
    let alive = true;
    searchPlaylists(slot.query)
      .then((list) => {
        const top = list.filter((c) => c.thumb).slice(0, 8);
        if (!alive) return;
        setCards(top);
        if (top.length) kvSet(CACHE, { day: dayKey(), key: slot.key, cards: top });
      })
      .catch(() => alive && setFailed(true));
    return () => {
      alive = false;
    };
  }, [slot.key]); // eslint-disable-line react-hooks/exhaustive-deps

  if (failed || (cards && cards.length === 0)) return null; // nothing to show rather than an empty row
  const open = (c: Card) => {
    log('ui', `home moments: ${slot.key} → ${c.title}`);
    push({ type: 'collection', source: 'yt', kind: 'playlist', id: c.id, title: c.title, thumb: c.thumb });
  };
  return (
    <View>
      <Title title={t('home.section.moments')} />
      <Text style={[styles.moment, { color: theme.colors.textSecondary }]}>{t(`moment.${slot.key}` as StringKey)}</Text>
      <EdgeFade on={landscape} style={{ marginHorizontal: -16 }}>
      <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={{ gap: 12, paddingHorizontal: 16 }} style={landscape ? undefined : { marginHorizontal: -16 }}>
        {cards === null
          ? (
            <Pulse style={{ flexDirection: 'row', gap: 12 }}>
              {[0, 1, 2].map((i) => (
                <Bone key={i} w={150} h={170} r={20} />
              ))}
            </Pulse>
          )
          : cards.map((c, i) => (
              <Animated.View key={c.id} entering={FadeIn.duration(220)}>
              <Tap kind="card" radius={20} onPress={() => open(c)} accessibilityLabel={c.title} style={[styles.card, landscape && styles.land]}>
                <LinearGradient colors={GRADS[i % GRADS.length]} start={{ x: 0, y: 0 }} end={{ x: 1, y: 1 }} style={StyleSheet.absoluteFill} />
                <SmartImage url={c.thumb!} size={300} style={StyleSheet.absoluteFill} />
                <LinearGradient colors={['rgba(0,0,0,0)', 'rgba(0,0,0,0.15)', 'rgba(0,0,0,0.78)']} locations={[0, 0.45, 1]} style={StyleSheet.absoluteFill} />
                <View style={{ flex: 1 }} />
                <Text numberOfLines={2} style={styles.name}>{c.title}</Text>
                {!!c.subtitle && <Text numberOfLines={1} style={styles.sub}>{c.subtitle}</Text>}
              </Tap>
              </Animated.View>
            ))}
      </ScrollView>
      </EdgeFade>
    </View>
  );
}

const styles = StyleSheet.create({
  moment: { fontSize: 14, fontWeight: '600', marginTop: -6, marginBottom: 12 },
  land: { width: 128, height: 146 },
  card: { width: 150, height: 170, borderRadius: 20, borderCurve: 'continuous', overflow: 'hidden', padding: 12 },
  name: { color: '#FFFFFF', fontSize: 15, fontWeight: '800', lineHeight: 19 },
  sub: { color: 'rgba(255,255,255,0.8)', fontSize: 11.5, marginTop: 3 },
});
