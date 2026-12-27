// Search before typing (08/12, Tyson's approved side-rail mockup):
//   left: the rail — For you / Hot / Recent
//   right: big cover cards you swipe through (they snap one by one and keep the swipe's speed; the cards beside
//          the middle one are a little smaller and dimmer), each with why it's there, title, artist and Play
//   below: a glass panel with a large rounded corner, listing the rest of the tab
// For you = songs picked from the radios of the artists you play most (the same picker as Autoplay, music/recommend);
// (the list below has no panel behind it since 08/12)
// 25/12 (Tyson): four layouts of the same lists (search/layout.ts), and nothing more than is looked at: a tab shows ten
// songs, ten more each time the page is scrolled to its end, and a tab that is never opened is never loaded.
// Hot = this week's chart of your region (Home's trending source); Recent = what you played lately.
import React, { useEffect, useRef, useState } from 'react';
import { ActivityIndicator, ScrollView, StyleSheet, useWindowDimensions, View } from 'react-native';
import { Image } from '../kit/Img';
import { Text } from '../T';
import { Ionicons } from '@expo/vector-icons';
import { LinearGradient } from 'expo-linear-gradient';
import Animated, { Extrapolation, FadeIn, interpolate, useAnimatedScrollHandler, useAnimatedStyle, useReducedMotion, useSharedValue, type SharedValue } from 'react-native-reanimated';
import { useTheme } from '../../theme/ThemeProvider';
import { PAPER, isPaper, skinMode } from '../../theme/skin';
import { useT } from '../../i18n';
import { usePlayerPick } from '../../player/PlayerProvider';
import { useSongMenu } from '../useSongMenu';
import { Tap } from '../Tap';
import { SmartImage } from '../Cover';
import { SearchRail, RAIL_W } from './SearchRail';
import { getRecent, getTopArtists, type RecentItem } from '../../data/db';
import { loadTrending } from '../../data/homeData';
import { musicSupported, toTrack, ytmusic } from '../../music/lazy';
import { useOpenContext } from '../../screens/openContext';
import type { Track } from '../../data/mock';
import { useBackOnline } from '../../data/net';
import { log } from '../../data/applog';
import { useNav } from '../../nav/Nav';
import { useSearchLayout, type SearchTab } from './layout';

type Tab = SearchTab;
export const PAGE = 10; // songs shown at a time
interface Item {
  key: string;
  title: string;
  sub: string;
  thumb?: string;
  tag?: string;
  track?: Track;
  recent?: RecentItem;
}

// For you is worked out once per half hour (it fetches a few radios). It grows only as far as somebody scrolls: `dry` when
// the radios have nothing new left
const FRESH = 30 * 60000;
let taste: { at: number; items: Item[]; dry: boolean } | null = null;
let tasteJob: Promise<unknown> = Promise.resolve();
function loadTaste(want: number, because: (a: string) => string, grow = false): Promise<Item[]> {
  // one at a time: Search and the full For you page can ask together
  const job = tasteJob.catch(() => {}).then(async () => {
    // a list somebody is scrolling only grows, however old it is
    if (!grow && taste && Date.now() - taste.at > FRESH) taste = null;
    if (taste && (taste.dry || taste.items.length >= want)) return taste.items;
    const { suggestNext } = require('../../music/recommend') as typeof import('../../music/recommend');
    const seeds = getTopArtists(30, 3).map((a) => a.seed);
    if (!seeds.length || !musicSupported) return [];
    const had = taste?.items ?? [];
    const exclude = new Set([...getRecent(30).map((r) => r.track?.id), ...had.map((i) => i.track?.id)].filter(Boolean) as string[]);
    const picks = await suggestNext({ seeds, exclude, count: want - had.length, fetchRadio: (id) => ytmusic().getUpNext(id) });
    const items = picks.map((p) => {
      const t = toTrack(p.song);
      return { key: `t:${t.id}`, title: t.title, sub: t.artist, thumb: t.thumb, track: t, tag: p.seed?.artist ? because(p.seed.artist.split(',')[0]) : undefined };
    });
    const all = [...had, ...items.filter((i) => !had.some((h) => h.key === i.key))];
    taste = { at: taste?.at ?? Date.now(), items: all, dry: all.length < want };
    return all;
  });
  tasteJob = job;
  return job;
}

// How far each list has been opened, for as long as the app runs: coming back to a tab finds it as it was left
const opened: Partial<Record<Tab, number>> = {};

// What the discover block shows and does: the chosen tab, its items, and how an item is opened.
// enabled = false: nothing is loaded. first: how many are shown to begin with (the sideways screen fills two columns)
export function useDiscover(enabled = true, start: Tab = 'taste', first = PAGE) {
  const { theme } = useTheme();
  const t = useT();
  const { playTrack } = usePlayerPick('playTrack');
  const songMenu = useSongMenu();
  const { open } = useOpenContext();
  const [tab, setTab] = useState<Tab>(start);
  const [data, setData] = useState<Partial<Record<Tab, Item[] | 'failed'>>>({});
  const [, redraw] = useState(0);
  const [busy, setBusy] = useState(false);
  const region = theme.home.trendingRegion;
  const shown = Math.max(first, opened[tab] ?? 0);

  const [again, setAgain] = useState(0);
  useBackOnline(data[tab] === 'failed', () => setAgain((n) => n + 1));
  useEffect(() => {
    if (!enabled || (data[tab] && data[tab] !== 'failed')) return;
    let alive = true;
    const job: Promise<Item[]> =
      tab === 'taste'
        ? loadTaste(shown, (a) => t('search.because', { artist: a }))
        : tab === 'hot'
          ? loadTrending('week', region).then((r) => (r?.songs ?? []).map((s, i) => ({ key: `h:${s.id}`, title: s.title, sub: s.artist, thumb: s.thumb, track: s, tag: `#${i + 1}` })))
          : Promise.resolve(
              getRecent(200).map((r) => ({ key: `r:${r.kind}:${r.id}`, title: r.track?.title ?? r.title, sub: r.track?.artist ?? t(`search.ctx.${r.kind === 'search' ? 'song' : r.kind === 'artist' ? 'artist' : 'list'}`), thumb: r.track?.thumb ?? r.thumb, track: r.track, recent: r }))
            );
    job
      .then((items) => alive && setData((d) => ({ ...d, [tab]: items })))
      .catch(() => alive && setData((d) => ({ ...d, [tab]: 'failed' })));
    return () => {
      alive = false;
    };
  }, [tab, enabled, again]); // eslint-disable-line react-hooks/exhaustive-deps

  const cur = data[tab];
  const all = Array.isArray(cur) ? cur : [];
  const items = all.slice(0, shown);
  const more = items.length < all.length || (tab === 'taste' && all.length > 0 && !taste?.dry);
  // the next ten: called when the page reaches its end, and by the button there. One step at a time
  const last = useRef(0);
  const showMore = async () => {
    if (!more || busy || Date.now() - last.current < 350) return;
    last.current = Date.now();
    const want = shown + PAGE;
    log('ui', `search ${tab}: ${items.length} → ${want} songs · src/components/search/SearchDiscover.tsx (showMore)`);
    if (tab === 'taste' && all.length < want && !taste?.dry) {
      setBusy(true);
      try {
        const got = await loadTaste(want, (a) => t('search.because', { artist: a }), true);
        setData((d) => ({ ...d, taste: got }));
      } catch {
        return; // the button stays: a tap tries again
      } finally {
        setBusy(false);
        last.current = Date.now();
      }
    }
    opened[tab] = want;
    redraw((n) => n + 1);
  };
  const playable = all.map((i) => i.track).filter(Boolean) as Track[];
  const go = (i: Item) => (i.track ? playTrack(i.track, playable.length ? playable : [i.track]) : i.recent ? open(i.recent) : undefined);
  const long = (i: Item) => (i.track ? () => songMenu(i.track!) : undefined);
  return { tab, setTab: setTab as (v: Tab) => void, cur, items, go, long, more, busy, showMore };
}
export type Discover = ReturnType<typeof useDiscover>;

// The page's start, in the chosen layout. genres: Browse's tiles, drawn by the page
export function SearchDiscover({ d, genres }: { d: Discover; genres?: React.ReactNode }) {
  const l = useSearchLayout();
  if (l.kind === 'browse') return <Browse genres={genres} />;
  return (
    <View>
      {l.kind === 'shelf' ? <Shelf d={d} top={l.rail === 'top'} /> : (
        <>
          <TabWords d={d} />
          {!d.items.length ? <NoSongs d={d} h={220} /> : l.kind === 'wall' ? <Wall d={d} cols={l.cols} names={l.names} /> : <Rows d={d} numbers={l.numbers} compact={l.compact} />}
        </>
      )}
      <MoreSongs d={d} />
    </View>
  );
}

// For you / Hot / Recent as a line of words
export function TabWords({ d, style }: { d: Discover; style?: object }) {
  const { theme } = useTheme();
  const t = useT();
  const { text, textSecondary } = theme.colors;
  return (
    <View style={[{ flexDirection: 'row', gap: 8, marginTop: 10, marginLeft: -6 }, style]}>
      {TABS.map((id) => {
        const on = d.tab === id;
        return (
          <Tap key={id} kind="button" radius={14} haptic="select" onPress={() => d.setTab(id)} accessibilityRole="tab" accessibilityState={{ selected: on }} style={{ height: 44, paddingHorizontal: 8, justifyContent: 'center' }}>
            <Text numberOfLines={1} style={{ color: on ? text : textSecondary, fontSize: 17, fontWeight: '600' }}>{t(`search.tab.${id}` as never)}</Text>
          </Tap>
        );
      })}
    </View>
  );
}

// Loading, no network, or nothing to show yet
export function NoSongs({ d, h, w }: { d: Discover; h: number; w?: number }) {
  const { theme } = useTheme();
  const t = useT();
  const { textSecondary, skeleton, border } = theme.colors;
  const wait = d.cur === undefined;
  const failed = d.cur === 'failed';
  return (
    <View style={[styles.skel, { width: w ?? '100%', height: h }, wait ? { backgroundColor: skeleton } : { borderWidth: 1, borderStyle: 'dashed', borderColor: border }]}>
      {wait ? <ActivityIndicator color={textSecondary} /> : (
        <>
          <Ionicons name={failed ? 'cloud-offline-outline' : 'musical-notes-outline'} size={28} color={textSecondary} />
          <Text style={{ color: textSecondary, fontSize: 13, textAlign: 'center', marginTop: 8, paddingHorizontal: 18 }}>{t(failed ? 'search.discoverFail' : d.tab === 'taste' ? 'search.tasteEmpty' : 'search.nothingYet')}</Text>
        </>
      )}
    </View>
  );
}

// The end of a list: the next ten come by themselves when the page gets here; the button is for a screen so tall that
// ten songs leave nothing to scroll
export function MoreSongs({ d }: { d: Discover }) {
  const { theme } = useTheme();
  const t = useT();
  const { text, textSecondary } = theme.colors;
  if (!d.items.length) return null;
  return (
    <View style={{ height: 52, alignItems: 'center', justifyContent: 'center' }}>
      {d.busy ? <ActivityIndicator color={textSecondary} /> : d.more ? (
        <Tap kind="button" radius={16} onPress={d.showMore} style={{ height: 44, paddingHorizontal: 20, justifyContent: 'center' }}>
          <Text style={{ color: text, fontSize: 15, fontWeight: '600' }}>{t('search.more')}</Text>
        </Tap>
      ) : d.tab === 'taste' ? null : <Text style={{ color: textSecondary, fontSize: 14 }}>{t(d.tab === 'hot' ? 'search.endHot' : 'search.endRecent')}</Text>}
    </View>
  );
}

function SongRow({ d, item, n, compact }: { d: Discover; item: Item; n?: number; compact?: boolean }) {
  const { theme } = useTheme();
  const { text, textSecondary } = theme.colors;
  const c = compact ? 42 : 54;
  return (
    <Tap kind="row" radius={14} onPress={() => d.go(item)} onLongPress={d.long(item)} accessibilityLabel={item.title} style={[styles.row, { gap: 12, paddingVertical: compact ? 4 : 7 }, skinMode.id === 'material' && { backgroundColor: skinMode.look.up, borderRadius: 14, paddingHorizontal: 10, marginVertical: 1.5 }]}>
      {n != null && <Text numberOfLines={1} adjustsFontSizeToFit style={{ width: 26, textAlign: 'center', color: text, fontSize: 15, fontWeight: '600', fontVariant: ['tabular-nums'] }}>{n}</Text>}
      <View style={[styles.rowCover, { width: c, height: c, borderRadius: compact ? 10 : 13, backgroundColor: theme.colors.skeleton }, isPaper() && { borderWidth: 2.5, borderColor: PAPER[skinMode.look.scene ?? 'sea'].rim }]}>{!!item.thumb && <Image source={{ uri: item.thumb }} style={StyleSheet.absoluteFill} />}</View>
      <View style={{ flex: 1, minWidth: 0 }}>
        <Text numberOfLines={1} style={{ color: text, fontSize: compact ? 14.5 : 15.5, fontWeight: '600' }}>{item.title}</Text>
        <Text numberOfLines={1} style={{ color: textSecondary, fontSize: compact ? 12.5 : 13.5, marginTop: 1 }}>{item.sub}</Text>
      </View>
    </Tap>
  );
}

export function Rows({ d, numbers, compact, from = 0, to }: { d: Discover; numbers?: boolean; compact?: boolean; from?: number; to?: number }) {
  return <View>{d.items.slice(from, to).map((i, k) => <SongRow key={i.key} d={d} item={i} n={numbers ? from + k + 1 : undefined} compact={compact} />)}</View>;
}

// Covers side by side. Three in a row: every block of nine opens with one big cover and two small ones beside it
function Wall({ d, cols, names }: { d: Discover; cols: 2 | 3; names: boolean }) {
  const { theme } = useTheme();
  const { text, textSecondary } = theme.colors;
  const [W, setW] = useState(0);
  const gap = 8;
  const w = Math.floor((W - gap * (cols - 1)) / cols);
  const label = names ? 38 : 0;
  const cell = (i: Item | undefined, size: number, key: string) =>
    !i ? <View key={key} style={{ width: size }} /> : (
      <Tap key={i.key} kind="card" radius={size > w ? 20 : 14} onPress={() => d.go(i)} onLongPress={d.long(i)} accessibilityLabel={`${i.title}, ${i.sub}`} style={{ width: size }}>
        <View style={{ width: size, height: size, borderRadius: size > w ? 20 : 14, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: i.track?.color ?? theme.colors.skeleton }}>
          {!!i.thumb && <SmartImage url={i.thumb} size={Math.round(size * 2.5)} style={StyleSheet.absoluteFill} />}
        </View>
        {names && (
          <View style={{ height: label, paddingTop: 4, paddingHorizontal: 2 }}>
            <Text numberOfLines={1} style={{ color: text, fontSize: 13.5, lineHeight: 17, fontWeight: '500' }}>{i.title}</Text>
            <Text numberOfLines={1} style={{ color: textSecondary, fontSize: 12, lineHeight: 15 }}>{i.sub}</Text>
          </View>
        )}
      </Tap>
    );
  const rows: React.ReactNode[] = [];
  const list = d.items;
  for (let at = 0, k = 0; at < list.length; k++) {
    if (cols === 3 && k % 3 === 0 && list.length - at >= 3) {
      const [a, b, c] = list.slice(at, at + 3);
      const big = cell(a, w * 2 + gap, 'a');
      const two = <View key="two" style={{ gap }}>{cell(b, w, 'b')}{cell(c, w, 'c')}</View>;
      rows.push(<View key={k} style={{ flexDirection: 'row', gap }}>{k % 2 ? [two, big] : [big, two]}</View>);
      at += 3;
    } else {
      const part = list.slice(at, at + cols);
      rows.push(<View key={k} style={{ flexDirection: 'row', gap }}>{Array.from({ length: cols }, (_, j) => cell(part[j], w, `e${j}`))}</View>);
      at += cols;
    }
  }
  return <View style={{ gap, marginTop: 6 }} onLayout={(e) => setW(e.nativeEvent.layout.width)}>{W > 0 && rows}</View>;
}

// For you and Hot under their names, the genres between or before them. A name opens the whole list
function Browse({ genres }: { genres?: React.ReactNode }) {
  const t = useT();
  const { theme } = useTheme();
  const { push } = useNav();
  const l = useSearchLayout();
  const you = useDiscover(true, 'taste');
  const hot = useDiscover(true, 'hot');
  const { text, textSecondary } = theme.colors;
  const name = (label: string, onPress: () => void) => (
    <Tap kind="row" radius={12} onPress={onPress} accessibilityRole="button" accessibilityHint={t('search.openAll')} style={{ height: 44, justifyContent: 'center', marginTop: 16 }}>
      <Text accessibilityRole="header" style={{ color: text, fontSize: 18, fontWeight: '600' }}>{label}</Text>
    </Tap>
  );
  const songs = (
    <View key="you">
      {name(t('search.tab.taste'), () => push({ type: 'searchSongs' }))}
      {!you.items.length ? <NoSongs d={you} h={132} /> : (
        <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginHorizontal: -16 }} contentContainerStyle={{ paddingHorizontal: 16, gap: 12 }}>
          {you.items.slice(0, 6).map((i) => (
            <Tap key={i.key} kind="card" radius={16} onPress={() => you.go(i)} onLongPress={you.long(i)} accessibilityLabel={`${i.title}, ${i.sub}`} style={{ width: 132 }}>
              <View style={{ width: 132, height: 132, borderRadius: 16, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: theme.colors.skeleton }}>{!!i.thumb && <SmartImage url={i.thumb} size={330} style={StyleSheet.absoluteFill} />}</View>
              <Text numberOfLines={1} style={{ color: text, fontSize: 14.5, fontWeight: '500', marginTop: 7 }}>{i.title}</Text>
              <Text numberOfLines={1} style={{ color: textSecondary, fontSize: 13, marginTop: 1 }}>{i.sub}</Text>
            </Tap>
          ))}
        </ScrollView>
      )}
    </View>
  );
  const tiles = <View key="genres">{genres}</View>;
  return (
    <View style={{ paddingBottom: 18 }}>
      {l.first === 'genres' ? [tiles, songs] : [songs, tiles]}
      {name(t('search.tab.hot'), () => push({ type: 'section', section: 'trending' }))}
      {!hot.items.length ? <NoSongs d={hot} h={132} /> : <Rows d={hot} numbers to={5} />}
    </View>
  );
}

// The size of a big card. top: the tabs are a line above the cards, so they use the rail's room too
export function shelfCard(width: number, height: number, top: boolean) {
  const w = Math.round(Math.min(300, (width - 16 * 2 - (top ? 0 : RAIL_W + 12)) * 0.82));
  return { w, h: Math.round(Math.min(w * 1.32, Math.max(240, height * 0.5))) };
}

// The big cards one swipe at a time, the rest of the tab below them
function Shelf({ d, top }: { d: Discover; top: boolean }) {
  const { theme } = useTheme();
  const t = useT();
  const reduced = useReducedMotion();
  const { width, height } = useWindowDimensions();
  const { text } = theme.colors;
  const { tab, setTab, items, go, long } = d;
  const hero = items.slice(0, 6);
  // card size: what is left beside the rail, minus a peek of the next card
  const { w: cardW, h: cardH } = shelfCard(width, height, top);
  const step = cardW + 12;
  const x = useSharedValue(0);
  const onScroll = useAnimatedScrollHandler((e) => {
    x.set(e.contentOffset.x);
  });

  const rail = (
    <SearchRail
      items={[
        { id: 'taste' as Tab, label: t('search.tab.taste') },
        { id: 'hot' as Tab, label: t('search.tab.hot') },
        { id: 'recent' as Tab, label: t('search.tab.recent') },
      ]}
      value={tab}
      onChange={(v) => {
        setTab(v);
        x.set(0);
      }}
    />
  );

  return (
    <View>
      {top && <TabWords d={d} />}
      <View style={{ flexDirection: 'row', marginTop: top ? 6 : 18, minHeight: cardH }}>
        {!top && rail}
        <View style={{ flex: 1, marginLeft: top ? 0 : 12, marginRight: skinMode.id === 'code' ? -7 : -16 }}>
          {hero.length === 0 ? <NoSongs d={d} w={cardW} h={cardH} /> : (
            <Animated.FlatList
              key={tab}
              horizontal
              data={hero}
              keyExtractor={(i) => i.key}
              showsHorizontalScrollIndicator={false}
              snapToInterval={step}
              decelerationRate="fast"
              disableIntervalMomentum
              onScroll={onScroll}
              scrollEventThrottle={16}
              contentContainerStyle={{ paddingRight: 16 }}
              renderItem={({ item, index }) => <HeroCard item={item} index={index} x={x} step={step} w={cardW} h={cardH} reduced={reduced} onPlay={() => go(item)} onLong={long(item)} />}
            />
          )}
        </View>
      </View>
      {items.length > 6 && (
        <Animated.View key={`rest-${tab}`} entering={reduced ? undefined : FadeIn.duration(220)} style={{ marginTop: 22, flexDirection: 'row' }}>
          {!top && (
            <View style={{ width: RAIL_W, alignItems: 'center' }}>
              <Text numberOfLines={1} style={[styles.panelLabel, { color: text }]}>{t(tab === 'recent' ? 'search.panel.recent' : tab === 'hot' ? 'search.panel.hot' : 'search.panel.taste')}</Text>
            </View>
          )}
          <View style={{ flex: 1, marginLeft: top ? 0 : 12 }}><Rows d={d} from={6} numbers={tab === 'hot'} /></View>
        </Animated.View>
      )}
    </View>
  );
}

// ---- Sideways (12/12, mock zyx-search-sideways + Tyson: "the pictures half the size, spread downwards"):
//   left column  = a For you / Hot / Recent switch and the list of the tab (DiscoverSide)
//   right column = the tab's first eight items as a two-column grid of small cover cards that scrolls down (DiscoverGrid)
// The upright rail of rotated words is not used here, and a card's caption is plain text (no pill over the picture).
const TABS: Tab[] = ['taste', 'hot', 'recent'];
const GRID = 8;
export function DiscoverSide({ d }: { d: Discover }) {
  const { theme } = useTheme();
  const t = useT();
  const { text, textSecondary } = theme.colors;
  const L = skinMode.look;
  const dot = skinMode.id === 'dot';
  const mat = skinMode.id === 'material';
  const track = dot ? { backgroundColor: L.dn, boxShadow: L.dnShadow } : mat ? { backgroundColor: L.tonal } : { backgroundColor: theme.colors.surface };
  const knob = dot ? { backgroundColor: L.knob, boxShadow: L.knobShadow } : mat ? { backgroundColor: theme.colors.accent } : { backgroundColor: theme.colors.skeleton };
  const rest = d.items.slice(GRID, GRID + 12);
  return (
    <View style={{ marginTop: 12 }}>
      <View style={[styles.seg, track]}>
        {TABS.map((id) => {
          const on = d.tab === id;
          return (
            <Tap key={id} kind="button" radius={15} haptic="select" onPress={() => d.setTab(id)} accessibilityRole="tab" accessibilityState={{ selected: on }} style={[styles.segItem, on && knob]}>
              <Text numberOfLines={1} style={{ color: on ? (mat ? theme.colors.onAccent : text) : textSecondary, fontSize: 13.5, fontWeight: on ? '700' : '500' }}>{t(`search.tab.${id}` as never)}</Text>
            </Tap>
          );
        })}
      </View>
      <View style={{ marginTop: 6 }}>
        {rest.map((i) => (
          <Tap key={i.key} kind="row" radius={14} onPress={() => d.go(i)} onLongPress={d.long(i)} accessibilityLabel={i.title} style={[styles.row, { paddingVertical: 6, gap: 12 }]}>
            <View style={[styles.rowCover, { width: 44, height: 44, borderRadius: 11, backgroundColor: theme.colors.skeleton }]}>{!!i.thumb && <Image source={{ uri: i.thumb }} style={StyleSheet.absoluteFill} />}</View>
            <View style={{ flex: 1, minWidth: 0 }}>
              <Text numberOfLines={1} style={{ color: text, fontSize: 14.5, fontWeight: '700' }}>{i.title}</Text>
              <Text numberOfLines={1} style={{ color: textSecondary, fontSize: 12.5, marginTop: 1 }}>{i.sub}</Text>
            </View>
          </Tap>
        ))}
      </View>
    </View>
  );
}

export function DiscoverGrid({ d, availW }: { d: Discover; availW: number }) {
  const { theme } = useTheme();
  const t = useT();
  const { textSecondary } = theme.colors;
  const GAP = 10;
  const w = Math.max(96, Math.floor((availW - GAP) / 2));
  const h = Math.round(Math.min(w * 1.12, 176));
  const grid = d.items.slice(0, GRID);
  if (d.cur === undefined)
    return (
      <View style={[styles.skel, { height: h, backgroundColor: theme.colors.skeleton }]}>
        <ActivityIndicator color={textSecondary} />
      </View>
    );
  if (d.cur === 'failed' || grid.length === 0)
    return (
      <View style={[styles.skel, { height: h, borderWidth: 1, borderStyle: 'dashed', borderColor: theme.colors.border }]}>
        <Ionicons name={d.cur === 'failed' ? 'cloud-offline-outline' : 'musical-notes-outline'} size={26} color={textSecondary} />
        <Text style={{ color: textSecondary, fontSize: 13, textAlign: 'center', marginTop: 8, paddingHorizontal: 18 }}>{t(d.cur === 'failed' ? 'search.discoverFail' : d.tab === 'taste' ? 'search.tasteEmpty' : 'search.nothingYet')}</Text>
      </View>
    );
  return (
    <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: GAP }}>
      {grid.map((i) => (
        <Tap key={i.key} kind="card" radius={22} onPress={() => d.go(i)} onLongPress={d.long(i)} accessibilityLabel={i.title} style={[styles.card, { width: w, height: h, borderRadius: 22 }]}>
          {i.thumb ? <SmartImage url={i.thumb} size={Math.round(w * 2.5)} style={StyleSheet.absoluteFill} /> : <View style={[StyleSheet.absoluteFill, { backgroundColor: i.track?.color ?? '#2A2D34' }]} />}
          <LinearGradient colors={['rgba(0,0,0,0)', 'rgba(0,0,0,0.74)']} locations={[0.3, 1]} style={StyleSheet.absoluteFill} />
          <View style={{ position: 'absolute', left: 12, right: 12, bottom: 11 }}>
            {!!i.tag && <Text numberOfLines={1} style={{ color: 'rgba(255,255,255,0.8)', fontSize: 11, marginBottom: 3 }}>{i.tag}</Text>}
            <View style={{ flexDirection: 'row', alignItems: 'flex-end', gap: 8 }}>
              <View style={{ flex: 1, minWidth: 0 }}>
                <Text numberOfLines={2} style={{ color: '#FFFFFF', fontSize: 15.5, fontWeight: '700', lineHeight: 19 }}>{i.title}</Text>
                <Text numberOfLines={1} style={{ color: 'rgba(255,255,255,0.85)', fontSize: 12.5, marginTop: 1 }}>{i.sub}</Text>
              </View>
              <View style={styles.playSm}>
                <Ionicons name={i.track ? 'play' : 'arrow-forward'} size={14} color="#FFFFFF" style={{ marginLeft: i.track ? 1.5 : 0 }} />
              </View>
            </View>
          </View>
        </Tap>
      ))}
    </View>
  );
}

// One big cover card. The middle card is full size; cards to the sides shrink to 92% and dim, following the swipe
function HeroCard({ item, index, x, step, w, h, reduced, onPlay, onLong }: { item: Item; index: number; x: SharedValue<number>; step: number; w: number; h: number; reduced: boolean; onPlay: () => void; onLong?: () => void }) {
  const { theme } = useTheme();
  const MAT = skinMode.id === 'material';
  const t = useT();
  const style = useAnimatedStyle(() => {
    if (reduced) return {};
    const d = (x.get() - index * step) / step;
    // d > 0: the card is leaving to the left — it blurs (see blurStyle) and fades out before it reaches the rail
    // (08/12: it used to slide under the rail and get cut off). d < 0: cards waiting on the right, smaller and dimmer
    if (d > 0) {
      return {
        transform: [{ scale: interpolate(d, [0, 0.7], [1, 0.94], Extrapolation.CLAMP) }],
        opacity: interpolate(d, [0, 0.65], [1, 0], Extrapolation.CLAMP),
      };
    }
    return {
      transform: [{ scale: interpolate(-d, [0, 1], [1, 0.92], Extrapolation.CLAMP) }],
      opacity: interpolate(-d, [0, 1], [1, 0.7], Extrapolation.CLAMP),
    };
  });
  // a blurred copy of the cover fades in over the sharp one as the card leaves to the left
  const blurStyle = useAnimatedStyle(() => {
    if (reduced) return { opacity: 0 };
    const d = (x.get() - index * step) / step;
    return { opacity: interpolate(d, [0, 0.4], [0, 1], Extrapolation.CLAMP) };
  });
  return (
    <Animated.View style={[{ width: w, height: h, marginRight: 12 }, style]}>
      <Tap kind="card" radius={28} onPress={onPlay} onLongPress={onLong} accessibilityLabel={item.title} style={[styles.card, { width: w, height: h }]}>
        {item.thumb ? <SmartImage url={item.thumb} size={Math.round(w * 2.5)} style={StyleSheet.absoluteFill} /> : <View style={[StyleSheet.absoluteFill, { backgroundColor: item.track?.color ?? '#2A2D34' }]} />}
        {!!item.thumb && (
          <Animated.View pointerEvents="none" style={[StyleSheet.absoluteFill, blurStyle]}>
            <Image source={{ uri: item.thumb }} blurRadius={22} style={StyleSheet.absoluteFill} />
          </Animated.View>
        )}
        <LinearGradient colors={['rgba(0,0,0,0)', 'rgba(0,0,0,0.72)']} locations={[0.4, 1]} style={StyleSheet.absoluteFill} />
        <View style={styles.cardText}>
          {!!item.tag && (
            <View style={styles.tag}>
              <Text numberOfLines={1} style={{ color: '#FFFFFF', fontSize: 11.5, fontWeight: '700' }}>{item.tag}</Text>
            </View>
          )}
          <Text numberOfLines={2} style={{ color: '#FFFFFF', fontSize: 22, fontWeight: '700', lineHeight: 26 }}>{item.title}</Text>
          <Text numberOfLines={1} style={{ color: 'rgba(255,255,255,0.85)', fontSize: 14.5, marginTop: 2 }}>{item.sub}</Text>
          <View style={[styles.play, (MAT || isPaper()) && { borderWidth: 0, borderRadius: MAT ? 14 : 22, backgroundColor: theme.colors.accent }]} accessibilityLabel={t('col.play')}>
            <Ionicons name={item.track ? 'play' : 'arrow-forward'} size={20} color={MAT || isPaper() ? theme.colors.onAccent : '#FFFFFF'} style={{ marginLeft: item.track ? 2 : 0 }} />
          </View>
        </View>
        {isPaper() ? <View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderRadius: 28, borderCurve: 'continuous', borderWidth: 5, borderColor: PAPER[skinMode.look.scene ?? 'sea'].rim }]} /> : null}
      </Tap>
    </Animated.View>
  );
}

const styles = StyleSheet.create({
  skel: { borderRadius: 28, borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center' },
  card: { borderRadius: 28, borderCurve: 'continuous', overflow: 'hidden' },
  cardText: { position: 'absolute', left: 16, right: 16, bottom: 16 },
  tag: { alignSelf: 'flex-start', backgroundColor: 'rgba(0,0,0,0.38)', borderRadius: 10, paddingHorizontal: 8, paddingVertical: 3, marginBottom: 8, maxWidth: '100%' },
  play: { width: 44, height: 44, borderRadius: 22, borderWidth: 2, borderColor: '#FFFFFF', alignItems: 'center', justifyContent: 'center', marginTop: 12 },
  playSm: { width: 30, height: 30, borderRadius: 15, borderWidth: 1.5, borderColor: '#FFFFFF', alignItems: 'center', justifyContent: 'center' },
  seg: { flexDirection: 'row', height: 38, borderRadius: 19, padding: 4 },
  segItem: { flex: 1, borderRadius: 15, alignItems: 'center', justifyContent: 'center', paddingHorizontal: 4 },
  panelLabel: { width: 160, textAlign: 'center', fontSize: 13.5, fontWeight: '700', transform: [{ rotate: '-90deg' }], marginTop: 70 },
  row: { flexDirection: 'row', alignItems: 'center', gap: 14, paddingVertical: 8 },
  rowCover: { width: 56, height: 56, borderRadius: 14, borderCurve: 'continuous', overflow: 'hidden' },
});
