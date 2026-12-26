// The Feed as a pile of cards (26/12, Tyson; mock "zyx-feed-swipe"). The card on top plays its song by itself
// (feedSound.tsx). To the right = a heart, to the left = skip; a card that went does not come back, but the history page
// (screens/FeedHistoryScreen.tsx) still has it. A post of words only does not get a card: it drops in as a small notice
// over the pile. When every new post was seen, the songs of the week's chart go on.
import React, { useEffect, useImperativeHandle, useMemo, useRef, useState } from 'react';
import { ActivityIndicator, Pressable, Share, StyleSheet, View, type ViewStyle } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { GestureDetector, usePanGesture } from 'react-native-gesture-handler';
import Animated, { interpolate, useAnimatedReaction, useAnimatedStyle, useReducedMotion, useSharedValue, withSpring, withTiming, type SharedValue } from 'react-native-reanimated';
import { scheduleOnRN } from 'react-native-worklets';
import { log } from '../../data/applog';
import { NeedAccount } from '../../data/community';
import { setLiked } from '../../data/db';
import { heartPost, itemMusic, markSeen, setFeedPrefs, songOf, useFeedPrefs, useSwipePile, wasSeen, type SwipeItem, type Who } from '../../data/feedSwipe';
import { loadTrending } from '../../data/homeData';
import type { Track } from '../../data/mock';
import { timeAgo, type Post } from '../../data/social';
import { useT } from '../../i18n';
import { useNav } from '../../nav/Nav';
import { EASE_OUT, SPRING_FLICK, SPRING_SETTLE } from '../../theme/motion';
import { CODE, isCode, mono, skinMode } from '../../theme/skin';
import { useTheme } from '../../theme/ThemeProvider';
import { useActionSheet } from '../ActionSheet';
import { prefetchThumbs, SmartImage } from '../Cover';
import { FrostFill } from '../kit/FrostFill';
import { PopButtons, PopFace, PopRow, PopSwitch, PopTitle, PopupSheet, usePopLook, type PopLook } from '../kit/Popup';
import { hapticSnap } from '../haptics';
import { Slider } from '../Slider';
import { useOpenAttachment } from '../PostCard';
import { openComposer } from '../PostComposer';
import { Tap } from '../Tap';
import { Text } from '../T';
import { feedAudio, useFeedSound } from './feedSound';
import { InlineComments } from './InlineComments';
import { useAttachCover } from './LoopPost';
import { TalkPopup } from './TalkPopup';

const NOTICE_MS = 6500;
type Way = 'like' | 'skip';

// ---- the material of a card in every style: solid, because another card lies under it
export function useCardLook() {
  const look = usePopLook();
  const id = skinMode.id;
  const r = look.edge ? 22 : id === 'code' ? CODE.r : id === 'dot' ? 24 : id === 'cartoon' ? 24 : 28;
  const frame: ViewStyle = look.edge
    ? { ...look.edge, boxShadow: '4px 4px 0px #111111' }
    : id === 'code'
      ? { borderWidth: 1, borderColor: '#23907F', boxShadow: '0px 10px 24px rgba(3,8,16,0.5)' }
      : id === 'cartoon'
        ? { boxShadow: `0px 6px 0px ${skinMode.look.lip ?? 'rgba(60,70,100,0.18)'}` }
        : { boxShadow: look.dark ? '0px 8px 24px rgba(0,0,0,0.38), inset 0px 0px 0px 1px rgba(255,255,255,0.08)' : '0px 8px 24px rgba(20,22,30,0.10)' };
  return { look, r, frame, art: Math.max(8, r - 10) };
}

// A round button in the material of the theme (Pop and Code: a rounded square, as everywhere in those styles)
function Round({ icon, size, label, onPress, tint, grow }: { icon: React.ComponentProps<typeof Ionicons>['name']; size: number; label: string; onPress: () => void; tint?: string; grow?: SharedValue<number> }) {
  const { theme } = useTheme();
  const look = usePopLook();
  const r = look.edge || isCode() ? 14 : size / 2;
  const big = useAnimatedStyle(() => ({ transform: [{ scale: 1 + (grow ? grow.get() : 0) * 0.14 }] }));
  const on = useAnimatedStyle(() => ({ opacity: grow ? grow.get() : 0 }));
  const glyph = Math.round(size * 0.46);
  return (
    <Animated.View style={big}>
      <Tap kind="button" radius={r} haptic="light" onPress={onPress} accessibilityLabel={label} style={{ width: size, height: size, alignItems: 'center', justifyContent: 'center' }}>
        <FrostFill radius={r} />
        <Ionicons name={icon} size={glyph} color={tint ?? theme.colors.text} />
        {grow ? (
          <Animated.View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderRadius: r, alignItems: 'center', justifyContent: 'center', backgroundColor: look.accent }, on]}>
            <Ionicons name={icon} size={glyph} color={look.onAccent} />
          </Animated.View>
        ) : null}
      </Tap>
    </Animated.View>
  );
}

// ---- the row above the pile (the list has only its button, FollowRow.tsx)
export function FeedOptionsButton({ size = 42 }: { size?: number }) {
  const t = useT();
  const [open, setOpen] = useState(false);
  return (
    <>
      <Round icon="options-outline" size={size} label={t('swipe.options')} onPress={() => setOpen(true)} />
      {open ? <FeedOptions onClose={() => setOpen(false)} /> : null}
    </>
  );
}
function WhoRow({ who, onChange }: { who: Who; onChange: (w: Who) => void }) {
  const t = useT();
  const { theme } = useTheme();
  const { text, textSecondary } = theme.colors;
  return (
    <View style={{ flexDirection: 'row', alignItems: 'center', gap: 8, height: 44, marginBottom: 8 }}>
      <View accessibilityRole="radiogroup" style={{ flex: 1, flexDirection: 'row', gap: 18, paddingLeft: 4 }}>
        {(['following', 'everyone'] as const).map((w) => (
          <Tap key={w} kind="row" radius={10} haptic="select" onPress={() => onChange(w)} hitSlop={8} accessibilityRole="radio" accessibilityState={{ selected: w === who }} accessibilityLabel={t(`swipe.${w}`)}>
            <Text style={{ color: w === who ? text : textSecondary, opacity: w === who ? 1 : 0.75, fontSize: 18, lineHeight: 26, fontWeight: '600' }}>{t(`swipe.${w}`)}</Text>
          </Tap>
        ))}
      </View>
      <FeedOptionsButton />
      <Round icon="add" size={42} label={t('social.publish')} onPress={() => openComposer()} />
    </View>
  );
}

// ---- List or Swipe, autoplay, history
function FeedOptions({ onClose }: { onClose: () => void }) {
  const t = useT();
  const look = usePopLook();
  const { push } = useNav();
  const { mode, autoplay } = useFeedPrefs();
  const tile = (id: 'list' | 'swipe') => {
    const on = mode === id;
    const bar = look.dark ? 'rgba(255,255,255,0.24)' : 'rgba(0,0,0,0.16)';
    return (
      <Tap
        key={id}
        kind="card"
        radius={look.edge ? 14 : 20}
        haptic="select"
        onPress={() => {
          if (!on) log('ui', `Feed shown as ${id} · src/components/feed/SwipeFeed.tsx (FeedOptions)`);
          setFeedPrefs({ mode: id, invited: true });
        }}
        accessibilityRole="radio"
        accessibilityState={{ selected: on }}
        accessibilityLabel={t(`swipe.${id}`)}
        style={[{ flex: 1, height: 132, borderRadius: look.edge ? 14 : isCode() ? 14 : 20, borderCurve: 'continuous', backgroundColor: look.fill, alignItems: 'center', justifyContent: 'space-between', paddingTop: 18, paddingBottom: 12, borderWidth: 2, borderColor: on ? look.accent : look.edge ? '#111111' : 'transparent' }]}
      >
        {id === 'list' ? (
          <View style={{ gap: 6 }}>{[0, 1, 2].map((k) => <View key={k} style={{ width: 80, height: 18, borderRadius: 5, backgroundColor: bar }} />)}</View>
        ) : (
          <View style={{ width: 80, height: 66, alignItems: 'center' }}>
            <View style={{ position: 'absolute', width: 50, height: 64, borderRadius: 10, backgroundColor: bar }} />
            <View style={{ width: 50, height: 64, borderRadius: 10, backgroundColor: on ? look.accent : look.soft, transform: [{ translateX: 11 }, { rotate: '9deg' }] }} />
          </View>
        )}
        <Text style={{ color: look.ink, fontSize: 15, fontWeight: on ? '700' : '500' }}>{t(`swipe.${id}`)}</Text>
      </Tap>
    );
  };
  return (
    <PopupSheet name="FeedOptions" onClose={onClose} head={<PopTitle look={look} title={t('community.feed')} style={{ paddingTop: 34 }} />}>
      {(close) => (
        <>
          <View accessibilityRole="radiogroup" style={{ flexDirection: 'row', gap: 10, paddingHorizontal: 20, paddingTop: 16, paddingBottom: 8 }}>
            {tile('list')}
            {tile('swipe')}
          </View>
          <PopSwitch look={look} label={t('swipe.autoplay')} value={autoplay} onChange={(v) => setFeedPrefs({ autoplay: v })} />
          <Text style={{ color: look.soft, fontSize: 14, lineHeight: 19, paddingHorizontal: 26, marginTop: -4, marginBottom: 6 }}>{t(autoplay ? 'swipe.autoplayOn' : 'swipe.autoplayOff')}</Text>
          <PopRow look={look} label={t('swipe.history')} onPress={() => close(() => push({ type: 'feedHistory' }))} />
          <View style={{ height: 14 }} />
        </>
      )}
    </PopupSheet>
  );
}

// The list's one line about it, until it is answered
export function SwipeInvite() {
  const t = useT();
  const look = usePopLook();
  const { theme } = useTheme();
  const { invited, mode } = useFeedPrefs();
  if (invited || mode === 'swipe') return null;
  const r = look.edge || isCode() ? 14 : 22;
  return (
    <View style={{ flexDirection: 'row', alignItems: 'center', gap: 12, paddingLeft: 16, paddingRight: 6, minHeight: 54, marginBottom: 18 }}>
      <FrostFill radius={r} />
      <Text style={{ flex: 1, color: theme.colors.text, fontSize: 14.5, lineHeight: 19, paddingVertical: 8 }}>{t('swipe.invite')}</Text>
      <Tap kind="button" radius={12} onPress={() => setFeedPrefs({ mode: 'swipe', invited: true })} accessibilityLabel={t('swipe.try')} style={{ height: 38, paddingHorizontal: 14, borderRadius: look.edge || isCode() ? 12 : 19, backgroundColor: look.accent, justifyContent: 'center' }}>
        <Text style={{ color: look.onAccent, fontSize: 14, fontWeight: '700' }}>{t('swipe.try')}</Text>
      </Tap>
      <Tap kind="button" radius={16} onPress={() => setFeedPrefs({ invited: true })} hitSlop={6} accessibilityLabel={t('common.close')} style={{ width: 32, height: 38, alignItems: 'center', justifyContent: 'center' }}>
        <Ionicons name="close" size={18} color={theme.colors.textSecondary} />
      </Tap>
    </View>
  );
}

// ---- one card
type CardHandle = { fling: (way: Way) => void };
const authorOf = (p: Post) => p.author ?? { name: '?', color: '#5B5F6B', avatar: undefined, id: undefined };

const Card = React.memo(function Card({ item, n, front, pull, top, w, h, wide, onGone, handle }: {
  item: SwipeItem;
  n: number; // its place in the pile
  front: SharedValue<number>; // which place is in front; runs on with the finger, so the card behind grows as the top one leaves
  pull: SharedValue<number>; // -1 … 1, how far the top card is pulled: the two big buttons follow it
  top: boolean;
  w: number;
  h: number;
  wide: boolean; // sideways: the picture on the left, the words beside it
  onGone: (item: SwipeItem, way: Way) => void;
  handle: React.Ref<CardHandle>;
}) {
  const t = useT();
  const { theme } = useTheme();
  const { look, r, frame, art } = useCardLook();
  const sheet = useActionSheet();
  const { push } = useNav();
  const openAttach = useOpenAttachment();
  const reduced = useReducedMotion();
  const x = useSharedValue(0);
  const y = useSharedValue(0);
  const left = useSharedValue(0); // 1 once it is on its way out
  const post = item.post;
  const a = post?.attach;
  const cover = useAttachCover(a) ?? item.hot?.thumb;
  const gone = (way: Way) => onGone(item, way);
  const far = w * 1.35;

  const away = (dir: 1 | -1, v: number) => {
    'worklet';
    if (left.get()) return;
    left.set(1);
    const way = dir > 0 ? 'like' : 'skip';
    const cfg = { duration: reduced ? 140 : Math.max(150, Math.min(280, ((far - Math.abs(x.get())) / Math.max(1200, Math.abs(v))) * 1000)), easing: EASE_OUT };
    front.set(withTiming(n + 1, { duration: 220, easing: EASE_OUT }));
    pull.set(withTiming(0, { duration: 260, easing: EASE_OUT }));
    x.set(
      withTiming(dir * far, cfg, () => {
        'worklet';
        scheduleOnRN(gone, way);
      })
    );
  };
  useImperativeHandle(handle, () => ({
    fling: (way) => {
      const dir = way === 'like' ? 1 : -1;
      pull.set(dir);
      away(dir, 0);
    },
  }));
  const pan = usePanGesture({
    enabled: top,
    activeOffsetX: [-10, 10],
    failOffsetY: [-14, 14],
    onUpdate: (e) => {
      'worklet';
      if (left.get()) return;
      x.set(e.translationX);
      y.set(e.translationY * 0.25);
      const k = Math.max(-1, Math.min(1, e.translationX / (w * 0.32)));
      pull.set(k);
      front.set(n + Math.min(0.9, Math.abs(e.translationX) / (w * 0.9)));
    },
    onDeactivate: (e) => {
      'worklet';
      if (left.get()) return;
      const v = e.velocityX;
      const dx = e.translationX;
      const flick = Math.abs(v) > 750 && v * dx > 0;
      if (Math.abs(dx) > w * 0.32 || flick) return away(dx > 0 ? 1 : -1, v);
      x.set(withSpring(0, { ...SPRING_FLICK, velocity: v }));
      y.set(withSpring(0, SPRING_SETTLE));
      pull.set(withTiming(0, { duration: 180, easing: EASE_OUT }));
      front.set(withTiming(n, { duration: 220, easing: EASE_OUT }));
    },
  });
  // one tick when letting go would send it away
  useAnimatedReaction(
    () => top && !left.get() && Math.abs(pull.get()) >= 1,
    (now, was) => {
      if (now && was === false) scheduleOnRN(hapticSnap);
    }
  );
  const st = useAnimatedStyle(() => {
    const behind = Math.max(0, Math.min(1, n - front.get()));
    return {
      opacity: reduced && left.get() ? 1 - Math.min(1, Math.abs(x.get()) / far) : 1,
      transform: [{ translateX: x.get() }, { translateY: y.get() + behind * 22 }, { rotate: `${reduced ? 0 : (x.get() / w) * 11}deg` }, { scale: 1 - behind * 0.05 }],
    };
  });

  const who = post ? authorOf(post) : null;
  const title = a?.title ?? item.hot?.title ?? '';
  const sub = a?.subtitle || item.hot?.artist || '';
  const isSong = !!item.hot || a?.kind === 'song';
  const menu = async () => {
    const s = await songOf(item).catch(() => null);
    if (s) sheet.openSong(s);
  };
  const headRow = (
    <View style={{ flexDirection: 'row', alignItems: 'center', gap: 10, height: 40, marginBottom: 10, paddingLeft: 2 }}>
      {who ? (
        <Tap kind="button" radius={19} onPress={() => who.id && push({ type: 'user', id: who.id })} accessibilityLabel={who.name}>
          <PopFace uri={who.avatar} name={who.name} color={who.color} size={38} />
        </Tap>
      ) : (
        <View style={{ width: 38, height: 38, borderRadius: 19, backgroundColor: look.fill, alignItems: 'center', justifyContent: 'center' }}>
          <Ionicons name="flame" size={19} color={look.ink} />
        </View>
      )}
      <View style={{ flex: 1, minWidth: 0 }}>
        <Text numberOfLines={1} style={{ color: look.ink, fontSize: 15.5, lineHeight: 20, fontWeight: '600' }}>{who?.name ?? t('swipe.hot')}</Text>
        <Text numberOfLines={1} style={{ color: look.soft, fontSize: 13, lineHeight: 17 }}>{post ? timeAgo(post.createdAt, theme.language) : t('swipe.hotSub')}</Text>
      </View>
      <Tap kind="button" radius={18} onPress={menu} hitSlop={6} accessibilityLabel={t('swipe.songMenu')} style={{ width: 36, height: 36, alignItems: 'center', justifyContent: 'center' }}>
        <Ionicons name="ellipsis-horizontal" size={20} color={look.soft} />
      </Tap>
    </View>
  );
  const picture = (
    <Pressable
      onPress={() => (isSong ? feedAudio.toggle() : a && openAttach(a, true))}
      accessibilityRole="button"
      accessibilityLabel={title}
      style={[{ borderRadius: art, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: mono('#30343C') }, wide ? { width: h - 24, height: h - 24 } : { flex: 1 }, look.edge]}
    >
      {cover ? <SmartImage url={cover} size={900} style={StyleSheet.absoluteFill} /> : null}
    </Pressable>
  );
  const words = (
    <>
      <View style={{ flexDirection: 'row', alignItems: 'center', gap: 10, paddingTop: wide ? 0 : 11, paddingHorizontal: 4 }}>
        <Pressable style={{ flex: 1, minWidth: 0 }} onPress={() => (isSong ? feedAudio.toggle() : a && openAttach(a, true))} accessibilityRole="button" accessibilityLabel={`${title}, ${sub}`}>
          <Text numberOfLines={1} style={{ color: look.ink, fontSize: 19, lineHeight: 25, fontWeight: '600' }}>{title}</Text>
          <Text numberOfLines={1} style={{ color: look.soft, fontSize: 14, lineHeight: 19 }}>{sub}</Text>
        </Pressable>
        <PlayDot item={item} top={top} look={look} />
      </View>
      <Bar item={item} top={top} look={look} />
      {post?.text.trim() ? <Text numberOfLines={wide ? 3 : 2} style={{ color: look.ink, fontSize: 15, lineHeight: 20, paddingHorizontal: 4, paddingTop: 5 }}>{post.text.trim()}</Text> : null}
    </>
  );
  return (
    <GestureDetector gesture={pan}>
      <Animated.View
        collapsable={false}
        pointerEvents={top ? 'auto' : 'none'}
        accessibilityElementsHidden={!top}
        importantForAccessibility={top ? 'auto' : 'no-hide-descendants'}
        accessibilityActions={[{ name: 'like', label: t('cm.like') }, { name: 'skip', label: t('swipe.skip') }]}
        onAccessibilityAction={(e) => away(e.nativeEvent.actionName === 'like' ? 1 : -1, 0)}
        style={[{ position: 'absolute', left: 0, top: 0, zIndex: 100000 - n, width: w, height: h, padding: 12, borderRadius: r, borderCurve: 'continuous', backgroundColor: look.sheet }, frame, wide && { flexDirection: 'row', gap: 16 }, st]}
      >
        {wide ? (
          <>
            {picture}
            <View style={{ flex: 1, minWidth: 0 }}>{headRow}{words}</View>
          </>
        ) : (
          <>{headRow}{picture}{words}</>
        )}
      </Animated.View>
    </GestureDetector>
  );
});

// The song's button and its line. Only these two are drawn again while it plays (twice a second)
function useMine(item: SwipeItem, top: boolean) {
  const s = useFeedSound();
  const [id, setId] = useState<string | null | undefined>(item.hot?.id ?? item.post?.attach?.track?.id);
  useEffect(() => {
    let here = true;
    songOf(item).then((x) => here && setId(x?.id ?? null)).catch(() => here && setId(null));
    return () => {
      here = false;
    };
  }, [item.key]); // eslint-disable-line react-hooks/exhaustive-deps
  return { s: top && id && s.id === id ? s : null, none: id === null };
}
function PlayDot({ item, top, look }: { item: SwipeItem; top: boolean; look: PopLook }) {
  const t = useT();
  const { s, none } = useMine(item, top);
  const r = look.edge || isCode() ? 13 : 21;
  return (
    <Tap kind="button" radius={r} haptic="light" disabled={none} onPress={() => feedAudio.toggle()} hitSlop={6} accessibilityLabel={t(s?.playing ? 'swipe.pause' : 'swipe.play')} style={{ width: 42, height: 42, borderRadius: r, backgroundColor: look.accent, opacity: none ? 0.35 : 1, alignItems: 'center', justifyContent: 'center' }}>
      {s?.loading ? <ActivityIndicator size="small" color={look.onAccent} /> : <Ionicons name={s?.failed ? 'refresh' : s?.playing ? 'pause' : 'play'} size={20} color={look.onAccent} style={s?.playing || s?.failed ? undefined : { marginLeft: 2 }} />}
    </Tap>
  );
}
// The song's line: drag it (or tap it) to hear another part. It takes the finger before the card does (4 pt against 10)
const clock = (x: number) => `${Math.floor(x / 60)}:${String(Math.floor(x % 60)).padStart(2, '0')}`;
function Bar({ item, top, look }: { item: SwipeItem; top: boolean; look: PopLook }) {
  const { s } = useMine(item, top);
  const [drag, setDrag] = useState<number | null>(null);
  const live = !!s && s.long > 0;
  const at = drag ?? (live ? Math.min(1, s.at / s.long) : 0);
  const time = (x: string, right?: boolean) => <Text style={{ flex: 1, textAlign: right ? 'right' : 'left', color: look.soft, fontSize: 12, lineHeight: 16, fontVariant: ['tabular-nums'] }}>{x}</Text>;
  return (
    <View pointerEvents={live ? 'auto' : 'none'} style={{ marginTop: 2, marginHorizontal: 4 }}>
      <Slider
        value={at}
        thickness={5}
        moving={!!s?.playing}
        fill={look.edge ? '#111111' : look.accent}
        track={look.dark ? 'rgba(255,255,255,0.18)' : 'rgba(0,0,0,0.11)'}
        onChange={setDrag}
        onCommit={(v) => {
          feedAudio.seek(v);
          setDrag(null);
        }}
      />
      <View style={{ flexDirection: 'row', marginTop: -6, opacity: live ? 1 : 0 }}>
        {time(live ? clock(at * s.long) : ' ')}
        {time(live ? clock(s.long) : ' ', true)}
      </View>
    </View>
  );
}

// ---- a post of words: a small notice that drops in, stays a few seconds and can be pushed up or opened
function Notice({ item, onLeave, onOpen }: { item: SwipeItem; onLeave: () => void; onOpen: (p: Post) => void }) {
  const t = useT();
  const { theme } = useTheme();
  const { look, frame } = useCardLook();
  const post = item.post!;
  const who = authorOf(post);
  const y = useSharedValue(-150);
  const out = useRef(false);
  const leave = () => {
    if (out.current) return;
    out.current = true;
    y.set(withTiming(-170, { duration: 200, easing: EASE_OUT }, () => {
      'worklet';
      scheduleOnRN(onLeave);
    }));
  };
  useEffect(() => {
    y.set(withSpring(0, { duration: 420, dampingRatio: 0.82 }));
    const id = setTimeout(leave, NOTICE_MS);
    return () => clearTimeout(id);
  }, []); // eslint-disable-line react-hooks/exhaustive-deps
  const pan = usePanGesture({
    activeOffsetY: [-6, 6],
    onUpdate: (e) => {
      'worklet';
      y.set(e.translationY < 0 ? e.translationY : e.translationY * 0.15);
    },
    onDeactivate: (e) => {
      'worklet';
      if (e.translationY < -24 || e.velocityY < -400) scheduleOnRN(leave);
      else y.set(withSpring(0, SPRING_SETTLE));
    },
  });
  const st = useAnimatedStyle(() => ({ opacity: interpolate(y.get(), [-150, -60], [0, 1], 'clamp'), transform: [{ translateY: y.get() }] }));
  const r = look.edge ? 18 : isCode() ? 14 : 22;
  return (
    <GestureDetector gesture={pan}>
      <Animated.View collapsable={false} accessibilityLiveRegion="polite" style={[{ position: 'absolute', left: 0, right: 0, top: -4, zIndex: 200000, borderRadius: r, borderCurve: 'continuous', backgroundColor: look.sheet }, frame, !look.edge && !isCode() && skinMode.id !== 'cartoon' && { boxShadow: `0px 12px 34px rgba(0,0,0,${look.dark ? 0.55 : 0.22}), inset 0px 0px 0px 1px ${look.dark ? 'rgba(255,255,255,0.10)' : 'rgba(0,0,0,0.05)'}` }, st]}>
        <Tap kind="row" radius={r} onPress={() => { leave(); onOpen(post); }} accessibilityLabel={`${who.name}. ${post.text}`} style={{ flexDirection: 'row', gap: 12, padding: 14 }}>
          <PopFace uri={who.avatar} name={who.name} color={who.color} size={42} />
          <View style={{ flex: 1, minWidth: 0 }}>
            <Text numberOfLines={1} style={{ color: look.ink, fontSize: 15.5, lineHeight: 20, fontWeight: '700' }}>
              {who.name}
              <Text style={{ color: look.soft, fontSize: 13, fontWeight: '400' }}>{`  ${timeAgo(post.createdAt, theme.language)}`}</Text>
            </Text>
            <Text numberOfLines={3} style={{ color: look.ink, fontSize: 15, lineHeight: 20, marginTop: 2 }}>{post.text.trim()}</Text>
            {(post.comments ?? 0) > 0 ? <Text style={{ color: look.soft, fontSize: 13, marginTop: 4 }}>{`${post.comments} ${t('community.comments').toLowerCase()}`}</Text> : null}
          </View>
        </Tap>
      </Animated.View>
    </GestureDetector>
  );
}

// ---- the comments of a post, with a heart for the posts that have no card
export function PostSheet({ post, onClose, heart }: { post: Post; onClose: () => void; heart?: boolean }) {
  const t = useT();
  const look = usePopLook();
  const { theme } = useTheme();
  const { push } = useNav();
  const say = useHeart();
  const [liked, setLikedNow] = useState(post.liked);
  const who = authorOf(post);
  return (
    <PopupSheet
      name="PostSheet"
      onClose={onClose}
      head={
        <View style={{ flexDirection: 'row', gap: 12, paddingTop: 34, paddingHorizontal: 22, paddingBottom: 6 }}>
          <PopFace uri={who.avatar} name={who.name} color={who.color} size={42} />
          <View style={{ flex: 1, minWidth: 0 }}>
            <Text numberOfLines={1} style={{ color: look.ink, fontSize: 16, lineHeight: 21, fontWeight: '600' }}>{who.name}</Text>
            <Text numberOfLines={1} style={{ color: look.soft, fontSize: 13.5, lineHeight: 18 }}>{post.attach ? post.attach.title : timeAgo(post.createdAt, theme.language)}</Text>
          </View>
          {heart ? (
            <Tap kind="button" radius={21} haptic="light" onPress={() => { setLikedNow(!liked); say({ ...post, liked }, !liked); }} accessibilityLabel={t('cm.like')} accessibilityState={{ selected: liked }} style={{ width: 42, height: 42, alignItems: 'center', justifyContent: 'center' }}>
              <Ionicons name={liked ? 'heart' : 'heart-outline'} size={25} color={liked ? mono('#E5484D') : look.ink} />
            </Tap>
          ) : null}
        </View>
      }
    >
      {(close) => (
        <View style={{ paddingHorizontal: 22, paddingBottom: 22 }}>
          {post.text.trim() ? <Text style={{ color: look.ink, fontSize: 17, lineHeight: 24, marginTop: 6 }}>{post.text.trim()}</Text> : null}
          <InlineComments post={post} onOpenUser={(id) => close(() => push({ type: 'user', id }))} />
        </View>
      )}
    </PopupSheet>
  );
}

// ---- the comments of the card on top (27/12, Tyson; mock "zyx-feed-comment" B): the card and its comments as two panels
function CardTalk({ item, post, onClose }: { item: SwipeItem; post: Post; onClose: () => void }) {
  const { theme } = useTheme();
  const { look, art } = useCardLook();
  const { push } = useNav();
  const cover = useAttachCover(post.attach);
  const who = authorOf(post);
  const names = (big: boolean) => (
    <View style={{ flexDirection: 'row', alignItems: 'center', gap: 12, paddingHorizontal: big ? 4 : 0 }}>
      {big ? null : <View style={[{ width: 46, height: 46, borderRadius: Math.min(13, art), borderCurve: 'continuous', overflow: 'hidden', backgroundColor: mono('#30343C') }, look.edge]}>{cover ? <SmartImage url={cover} size={300} style={StyleSheet.absoluteFill} /> : null}</View>}
      <View style={{ flex: 1, minWidth: 0 }}>
        <Text numberOfLines={1} style={{ color: look.ink, fontSize: big ? 19 : 16, lineHeight: big ? 25 : 21, fontWeight: '600' }}>{post.attach?.title ?? ''}</Text>
        <Text numberOfLines={1} style={{ color: look.soft, fontSize: big ? 14 : 13.5, lineHeight: 19 }}>{post.attach?.subtitle ?? ''}</Text>
      </View>
      <PlayDot item={item} top look={look} />
    </View>
  );
  return (
    <TalkPopup
      post={post}
      onClose={onClose}
      onOpenUser={(id) => push({ type: 'user', id })}
      small={<>{names(false)}<View style={{ marginTop: -2 }}><Bar item={item} top look={look} /></View></>}
      full={(pic) => (
        <>
          <View style={{ flexDirection: 'row', alignItems: 'center', gap: 10, height: 40, marginBottom: 10, paddingLeft: 2 }}>
            <PopFace uri={who.avatar} name={who.name} color={who.color} size={38} />
            <View style={{ flex: 1, minWidth: 0 }}>
              <Text numberOfLines={1} style={{ color: look.ink, fontSize: 15.5, lineHeight: 20, fontWeight: '600' }}>{who.name}</Text>
              <Text numberOfLines={1} style={{ color: look.soft, fontSize: 13, lineHeight: 17 }}>{timeAgo(post.createdAt, theme.language)}</Text>
            </View>
          </View>
          <View style={[{ height: pic, borderRadius: art, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: mono('#30343C'), marginBottom: 10 }, look.edge]}>{cover ? <SmartImage url={cover} size={900} style={StyleSheet.absoluteFill} /> : null}</View>
          {names(true)}
          <Bar item={item} top look={look} />
          {post.text.trim() ? <Text numberOfLines={3} style={{ color: look.ink, fontSize: 15, lineHeight: 20, paddingHorizontal: 4, paddingTop: 5, paddingBottom: 4 }}>{post.text.trim()}</Text> : null}
        </>
      )}
    />
  );
}

// a heart, and what to say when it did not reach the server
export function useHeart() {
  const t = useT();
  const { toast } = useActionSheet();
  return (post: Post, on: boolean) => void heartPost(post, on).catch((e) => toast(t(e instanceof NeedAccount ? 'community.needAccount' : 'community.failed')));
}

// ---- nothing new left
function End({ w, h, songs, failed, wide, onGo, onRetry }: { w: number; h: number; songs: Track[] | null; failed: boolean; wide: boolean; onGo: () => void; onRetry: () => void }) {
  const t = useT();
  const { look, r, frame, art } = useCardLook();
  const side = wide ? Math.min(110, h - 150) : Math.min((w - 24 - 26) / 2, h - 250);
  return (
    <View style={[{ width: w, height: h, padding: 12, borderRadius: r, borderCurve: 'continuous', backgroundColor: look.sheet, justifyContent: 'space-between' }, frame]}>
      <View style={{ paddingHorizontal: 8, paddingTop: 12 }}>
        <Text accessibilityRole="header" style={{ color: look.ink, fontSize: 23, lineHeight: 29, fontWeight: '600' }}>{t(failed ? 'swipe.failed' : 'swipe.end')}</Text>
        <Text style={{ color: look.soft, fontSize: 15, lineHeight: 21, marginTop: 5 }}>{t(failed ? 'swipe.failedSub' : songs?.length ? 'swipe.endHot' : 'swipe.endSub')}</Text>
      </View>
      {!failed && songs?.length && side > 60 ? (
        <View style={{ flexDirection: 'row', gap: 14, justifyContent: 'center' }}>
          {songs.slice(0, 2).map((s) => (
            <View key={s.id} style={{ width: side }}>
              <View style={[{ width: side, height: side, borderRadius: art, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: mono('#30343C') }, look.edge]}>{s.thumb ? <SmartImage url={s.thumb} size={400} style={StyleSheet.absoluteFill} /> : null}</View>
              <Text numberOfLines={1} style={{ color: look.ink, fontSize: 14.5, fontWeight: '600', marginTop: 7 }}>{s.title}</Text>
              <Text numberOfLines={1} style={{ color: look.soft, fontSize: 13 }}>{s.artist}</Text>
            </View>
          ))}
        </View>
      ) : null}
      <View style={{ marginHorizontal: -12, marginBottom: -12 }}>
        <PopButtons look={look} quiet={failed ? null : { label: t('swipe.share'), onPress: () => openComposer() }} main={failed ? { label: t('swipe.retry'), onPress: onRetry } : songs?.length ? { label: t('swipe.keep'), onPress: onGo } : null} />
      </View>
    </View>
  );
}

// ---- the pile
// fresh: grows by one when the page is pulled down
export function SwipeFeed({ width: w, height, on, fresh = 0 }: { width: number; height: number; on: boolean; fresh?: number }) {
  const t = useT();
  const { theme, landscape } = useTheme();
  const { toast } = useActionSheet();
  const heart = useHeart();
  const [who, setWho] = useState<Who>('everyone');
  const pile = useSwipePile(who, on);
  const { items, done, failed, loading, more, add } = pile;
  const [at, setAt] = useState(0);
  const [talk, setTalk] = useState<Post | null>(null);
  const front = useSharedValue(0);
  const pull = useSharedValue(0);
  const likeSide = useSharedValue(0);
  const skipSide = useSharedValue(0);
  useAnimatedReaction(() => pull.get(), (v) => {
    likeSide.set(Math.max(0, v));
    skipSide.set(Math.max(0, -v));
  });
  const topCard = useRef<CardHandle>(null);

  // cards are the posts with music, in order; the posts of words between them come as notices when their turn is there
  const cards = useMemo(() => items.filter(itemMusic), [items]);
  const cur = cards[at];
  const next = cards[at + 1];
  const [notice, setNotice] = useState<SwipeItem | null>(null);
  const told = useRef(new Set<string>());
  const due = useMemo(() => {
    const stop = cur ? items.indexOf(cur) : done ? items.length : -1;
    return items.slice(0, Math.max(0, stop + (cur ? 1 : 0))).filter((i) => !itemMusic(i));
  }, [items, cur, done]);
  useEffect(() => {
    if (!on || notice) return;
    const n = due.find((i) => !told.current.has(i.key) && !wasSeen(i.key));
    if (!n) return;
    const id = setTimeout(() => {
      told.current.add(n.key);
      markSeen(n, 'text');
      setNotice(n);
    }, 900);
    return () => clearTimeout(id);
  }, [on, notice, due]);

  const back = () => {
    setAt(0);
    front.set(0);
    pull.set(0);
    setNotice(null);
  };
  useEffect(() => {
    if (!fresh) return;
    back();
    void more(true);
  }, [fresh]); // eslint-disable-line react-hooks/exhaustive-deps
  const choose = (v: Who) => {
    if (v === who) return;
    back();
    setWho(v);
  };

  // the sound follows the card in front
  useEffect(() => {
    feedAudio.gate('deck', on);
    return () => feedAudio.gate('deck', false);
  }, [on]);
  useEffect(() => {
    let here = true;
    Promise.all([songOf(cur).catch(() => null), songOf(next).catch(() => null)]).then(([c, n]) => here && feedAudio.cards(c, n));
    if (!cur) feedAudio.cards(null, null);
    prefetchThumbs([next, cards[at + 2]].map((i) => i?.post?.attach?.thumb ?? i?.hot?.thumb).filter((u) => /^https?:/.test(u ?? '')), 900);
    return () => {
      here = false;
    };
  }, [cur?.key, next?.key]); // eslint-disable-line react-hooks/exhaustive-deps
  useEffect(() => {
    if (on && !done && !failed && !loading && cards.length - at < 5) void more();
  }, [on, at, cards.length, done, failed, loading]); // eslint-disable-line react-hooks/exhaustive-deps

  // the week's chart, asked for once the new posts are running out
  const [hot, setHot] = useState<Track[] | null>(null);
  const region = theme.home.trendingRegion;
  useEffect(() => {
    if (!done || cards.length - at > 2 || hot) return;
    loadTrending('week', region).then((d) => setHot(d?.songs ?? [])).catch(() => setHot([]));
  }, [done, at, cards.length, hot, region]);
  const hotLeft = useMemo(() => (hot ?? []).filter((s) => !wasSeen(`hot:${s.id}`) && !items.some((i) => i.key === `hot:${s.id}`)), [hot, items, at]); // eslint-disable-line react-hooks/exhaustive-deps

  const gone = (item: SwipeItem, way: Way) => {
    markSeen(item, way);
    setAt((n) => n + 1);
    if (way !== 'like') return;
    if (item.post) heart(item.post, true);
    else if (item.hot) {
      setLiked(item.hot, true);
      toast(t('swipe.hotLiked'));
    }
  };
  const share = () => {
    if (!cur) return;
    const title = cur.post?.attach?.title ?? cur.hot?.title ?? '';
    const sub = cur.post?.attach?.subtitle ?? cur.hot?.artist ?? '';
    Share.share({ message: [cur.post?.text, `♪ ${title}${sub ? `, ${sub}` : ''}`].filter(Boolean).join('\n') }).catch(() => {});
  };

  const wide = landscape;
  const cardW = wide ? w - 76 : w;
  const cardH = Math.round(wide ? Math.max(210, height - 60) : Math.max(300, height - 52 - 78));
  const buttons = (
    <View style={wide ? { width: 56, height: cardH, alignItems: 'center', justifyContent: 'space-evenly' } : { flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 16, height: 60, marginTop: 14 }}>
      <Round icon="close" size={wide ? 48 : 58} label={t('swipe.skip')} onPress={() => topCard.current?.fling('skip')} grow={skipSide} />
      <Round icon="chatbubble-outline" size={wide ? 40 : 46} label={t('community.comments')} onPress={() => cur?.post && setTalk(cur.post)} />
      <Round icon="paper-plane-outline" size={wide ? 40 : 46} label={t('sheet.share')} onPress={share} />
      <Round icon="heart" size={wide ? 48 : 58} label={t('cm.like')} onPress={() => topCard.current?.fling('like')} grow={likeSide} />
    </View>
  );
  return (
    <View>
      <WhoRow who={who} onChange={choose} />
      <View style={wide ? { flexDirection: 'row', gap: 20 } : null}>
        <View style={{ width: cardW, height: cardH }}>
          {cur ? (
            // keyed and always in this order (the pile is made with zIndex), so a card is never moved in the tree as it comes up
            [cur, next].map((i, k) => i && (
              <Card key={i.key} item={i} n={at + k} front={front} pull={pull} top={k === 0} w={cardW} h={cardH} wide={wide} onGone={gone} handle={k === 0 ? topCard : null} />
            ))
          ) : loading || (!done && !failed) ? (
            <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center' }}><ActivityIndicator color={theme.colors.accentText} /></View>
          ) : (
            <End w={cardW} h={cardH} wide={wide} songs={hotLeft} failed={failed} onRetry={() => { back(); void more(true); }} onGo={() => add(hotLeft.map((s) => ({ key: `hot:${s.id}`, at: Date.now(), hot: s })))} />
          )}
          {notice ? <Notice key={notice.key} item={notice} onLeave={() => setNotice(null)} onOpen={setTalk} /> : null}
        </View>
        {cur ? buttons : null}
      </View>
      {talk ? talk.id === cur?.post?.id ? <CardTalk item={cur} post={talk} onClose={() => setTalk(null)} /> : <PostSheet post={talk} heart onClose={() => setTalk(null)} /> : null}
    </View>
  );
}
