// Feed › its options › Swipe history (26/12, Tyson): the posts swiped away in the Feed, newest first, in case a card went
// by mistake. A tap opens the post with its comments, the heart can be given or taken back here. Kept on this phone only.
import React, { useMemo, useState } from 'react';
import { FlatList, StyleSheet, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { useContentInsets } from '../components/FloatingDock';
import { SmartImage } from '../components/Cover';
import { SegmentSwitch } from '../components/kit/LibrarySwitch';
import { PopFace } from '../components/kit/Popup';
import { PostSheet, useHeart } from '../components/feed/SwipeFeed';
import { useAttachCover } from '../components/feed/LoopPost';
import { PageHeader } from '../components/SettingsUI';
import { Tap } from '../components/Tap';
import { Text } from '../components/T';
import { getLikedIds, setLiked, useDbVersion } from '../data/db';
import { useSwipeHistory, type SwipeEntry } from '../data/feedSwipe';
import { timeAgo, type Post } from '../data/social';
import { useT } from '../i18n';
import { usePlayerPick } from '../player/PlayerProvider';
import { mono } from '../theme/skin';
import { popMode } from '../theme/pop';
import { useTheme } from '../theme/ThemeProvider';

type Filter = 'all' | 'like' | 'skip';
const FILTERS: Filter[] = ['all', 'like', 'skip'];

export function FeedHistoryScreen() {
  const t = useT();
  const { theme, landscape } = useTheme();
  const pad = useContentInsets();
  const list = useSwipeHistory();
  const heart = useHeart();
  const { playTrack } = usePlayerPick('playTrack');
  const [filter, setFilter] = useState<Filter>('all');
  const [open, setOpen] = useState<Post | null>(null);
  useDbVersion(); // a liked chart song shows its heart
  const liked = getLikedIds();
  const isLiked = (e: SwipeEntry) => (e.post ? e.post.liked : !!e.hot && liked.has(e.hot.id));
  // by how it stands now: a heart given here moves the post to Liked
  const rows = useMemo(() => list.filter((e) => filter === 'all' || (filter === 'like' ? isLiked(e) : !isLiked(e) && e.way !== 'text')), [list, filter, liked]); // eslint-disable-line react-hooks/exhaustive-deps
  return (
    <View style={{ flex: 1 }}>
      <FlatList
        data={rows}
        keyExtractor={(e) => e.key}
        initialNumToRender={12}
        showsVerticalScrollIndicator={false}
        contentContainerStyle={{ paddingTop: pad.top + 8, paddingBottom: pad.bottom + pad.endPadding, paddingHorizontal: 16, width: '100%', maxWidth: landscape ? 620 : undefined, alignSelf: 'center' }}
        ListHeaderComponent={
          <View style={{ marginBottom: 10 }}>
            <PageHeader title={t('swipe.history')} />
            <View style={{ height: 14 }} />
            <SegmentSwitch options={FILTERS.map((id) => t(`swipe.hist.${id}`))} index={FILTERS.indexOf(filter)} onChange={(i) => setFilter(FILTERS[i])} />
          </View>
        }
        ListEmptyComponent={<Text style={{ color: theme.colors.textSecondary, fontSize: 15, lineHeight: 21, textAlign: 'center', marginTop: 48 }}>{t(filter === 'all' ? 'swipe.hist.empty' : filter === 'like' ? 'swipe.hist.noLike' : 'swipe.hist.noSkip')}</Text>}
        renderItem={({ item: e }) => (
          <Row
            e={e}
            on={isLiked(e)}
            onOpen={() => (e.post ? setOpen(e.post) : e.hot && playTrack(e.hot))}
            onHeart={() => (e.post ? heart(e.post, !e.post.liked) : e.hot && setLiked(e.hot, !liked.has(e.hot.id)))}
          />
        )}
      />
      {open ? <PostSheet post={open} heart onClose={() => setOpen(null)} /> : null}
    </View>
  );
}

function Row({ e, on, onOpen, onHeart }: { e: SwipeEntry; on: boolean; onOpen: () => void; onHeart: () => void }) {
  const t = useT();
  const { theme } = useTheme();
  const { text, textSecondary } = theme.colors;
  const cover = useAttachCover(e.post?.attach) ?? e.hot?.thumb;
  const who = e.post?.author;
  const title = e.post?.attach?.title ?? e.hot?.title ?? e.post?.text.trim() ?? '';
  const name = who?.name ?? t('swipe.hot');
  const said = e.post?.attach ? e.post.text.trim() : '';
  return (
    <View style={{ flexDirection: 'row', alignItems: 'center' }}>
      <Tap kind="row" radius={14} onPress={onOpen} accessibilityLabel={e.post ? `${t('swipe.hist.open', { name })}, ${title}` : title} style={{ flex: 1, minWidth: 0, flexDirection: 'row', alignItems: 'center', gap: 13, paddingVertical: 8 }}>
        {cover || !who ? (
          <View style={[{ width: 58, height: 58, borderRadius: 13, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: mono('#30343C') }, popMode.on && { borderWidth: 2, borderColor: popMode.ink }]}>
            {cover ? <SmartImage url={cover} size={180} style={StyleSheet.absoluteFill} /> : null}
          </View>
        ) : (
          <View style={{ width: 58, alignItems: 'center' }}><PopFace uri={who.avatar} name={who.name} color={who.color} size={50} /></View>
        )}
        <View style={{ flex: 1, minWidth: 0 }}>
          <Text numberOfLines={1} style={{ color: text, fontSize: 16, lineHeight: 21, fontWeight: '600' }}>{title}</Text>
          <Text numberOfLines={1} style={{ color: textSecondary, fontSize: 14, lineHeight: 19 }}>{said ? `${name}: ${said}` : name}</Text>
          <Text numberOfLines={1} style={{ color: textSecondary, opacity: 0.8, fontSize: 12.5, lineHeight: 17 }}>{timeAgo(e.seenAt, theme.language)}</Text>
        </View>
      </Tap>
      <Tap kind="button" radius={22} haptic="light" onPress={onHeart} accessibilityLabel={t('cm.like')} accessibilityState={{ selected: on }} style={{ width: 44, height: 44, alignItems: 'center', justifyContent: 'center' }}>
        <Ionicons name={on ? 'heart' : 'heart-outline'} size={24} color={on ? mono('#E5484D') : textSecondary} />
      </Tap>
    </View>
  );
}
