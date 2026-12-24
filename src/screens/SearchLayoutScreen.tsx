// Search › the round button (25/12, Tyson; approved prototype "ZYX Search và Import"): how the Search page lays out its
// songs. Works like the Theme page: swipe to a layout, set it up on the drawing, and the button puts it on.
import React, { useState } from 'react';
import { ScrollView, View } from 'react-native';
import { useContentInsets } from '../components/FloatingDock';
import { SearchArt } from '../components/LookArt';
import { LookShelf } from '../components/LookShelf';
import { getSearchLayout, sameLayout, SEARCH_LAYOUTS, SEARCH_TABS, setSearchLayout, type SearchLayout } from '../components/search/layout';
import { Group, GROUP_COLORS, PageHeader, Row, Seg, Toggle } from '../components/SettingsUI';
import { StickyButton } from '../components/StickyButton';
import { useScreenSize } from '../components/ScreenSize';
import { Text } from '../components/T';
import { useT } from '../i18n';
import { useNav } from '../nav/Nav';
import { useAnimatedBack } from '../nav/SwipeBack';
import { useTheme } from '../theme/ThemeProvider';
import { skinMode } from '../theme/skin';

const PAD = 16;

export function SearchLayoutScreen() {
  const { theme } = useTheme();
  const t = useT();
  const pad = useContentInsets();
  const { width, height } = useScreenSize();
  const { pop } = useNav();
  const back = useAnimatedBack() ?? pop;
  const [now] = useState(getSearchLayout);
  const [look, setLook] = useState<SearchLayout>(now);
  const set = (p: Partial<SearchLayout>) => setLook((l) => ({ ...l, ...p }));
  const { text, textSecondary, border } = theme.colors;
  const paper = /^#[0-9a-f]{6}$/i.test(theme.colors.card) ? theme.colors.card : skinMode.id ? skinMode.look.up : theme.colors.glassTint === 'dark' ? '#1A1B1F' : '#FFFFFF';
  const w = height > width ? Math.round(Math.min(130, Math.max(96, (height - pad.top - pad.bottom - 420) / 1.68))) : 96;
  const h = Math.round(w * 1.68);
  const k = look.kind;
  const name = t(`search.look.${k}`);
  const same = sameLayout(look, now);
  return (
    <View style={{ flex: 1 }}>
      <ScrollView
        showsVerticalScrollIndicator={false}
        contentContainerStyle={{ paddingTop: pad.top + 8, paddingBottom: pad.bottom + pad.endPadding + 66, paddingHorizontal: PAD, width: '100%', maxWidth: 520, alignSelf: 'center' }}
      >
        <PageHeader title={t('search.layout')} />
        <View style={{ height: 10 }} />
        <LookShelf
          n={SEARCH_LAYOUTS.length}
          start={SEARCH_LAYOUTS.indexOf(now.kind)}
          w={w}
          h={h}
          gap={16}
          bleed={PAD}
          line={border}
          mid={SEARCH_LAYOUTS.indexOf(k)}
          onMid={(i) => set({ kind: SEARCH_LAYOUTS[i] })}
          label={(i) => t(`search.look.${SEARCH_LAYOUTS[i]}`)}
          render={(i) => <SearchArt look={{ ...look, kind: SEARCH_LAYOUTS[i] }} width={w} height={h} ink={text} paper={paper} />}
        />
        <Text accessibilityRole="header" style={{ color: text, fontSize: 19, lineHeight: 25, fontWeight: '600', textAlign: 'center', marginTop: 8 }}>{name}</Text>
        <Text numberOfLines={2} style={{ color: textSecondary, fontSize: 14, lineHeight: 19, textAlign: 'center', paddingHorizontal: 16 }}>{t(`search.lookHint.${k}`)}</Text>
        {k === 'shelf' && <Choice label={t('search.opt.tabs')}><Seg wide options={['side', 'top'] as const} value={look.rail} onSelect={(rail) => set({ rail })} labels={{ side: t('search.opt.side'), top: t('search.opt.top') }} /></Choice>}
        {k === 'wall' && <Choice label={t('search.opt.cols')}><Seg wide options={['2', '3'] as const} value={String(look.cols) as '2' | '3'} onSelect={(v) => set({ cols: v === '2' ? 2 : 3 })} /></Choice>}
        {k === 'browse' && <Choice label={t('search.opt.first')}><Seg wide options={['songs', 'genres'] as const} value={look.first} onSelect={(first) => set({ first })} labels={{ songs: t('search.tab.taste'), genres: t('search.genres') }} /></Choice>}
        {k !== 'browse' && <Choice label={t('search.opt.opens')}><Seg wide options={SEARCH_TABS} value={look.tab} onSelect={(tab) => set({ tab })} labels={{ taste: t('search.tab.taste'), hot: t('search.tab.hot'), recent: t('search.tab.recent') }} /></Choice>}
        {k === 'wall' && (
          <Group label="" color={GROUP_COLORS.sky} bare style={{ marginTop: 18 }}>
            <Row first title={t('search.opt.names')} right={<Toggle value={look.names} onChange={(names) => set({ names })} label={t('search.opt.names')} />} />
          </Group>
        )}
        {k === 'list' && (
          <Group label="" color={GROUP_COLORS.sky} bare style={{ marginTop: 18 }}>
            <Row first title={t('search.opt.numbers')} right={<Toggle value={look.numbers} onChange={(numbers) => set({ numbers })} label={t('search.opt.numbers')} />} />
            <Row title={t('search.opt.compact')} right={<Toggle value={look.compact} onChange={(compact) => set({ compact })} label={t('search.opt.compact')} />} />
          </Group>
        )}
      </ScrollView>
      <StickyButton
        label={same ? t('studio.inUse') : k === now.kind ? t('studio.useChanges') : t('search.use', { name })}
        quiet={same}
        onPress={() => {
          setSearchLayout(look);
          back(); // straight to the page it changes
        }}
      />
    </View>
  );
}

function Choice({ label, children }: { label: string; children: React.ReactNode }) {
  const { theme } = useTheme();
  return (
    <View style={{ marginTop: 18, gap: 8 }}>
      <Text style={{ color: theme.colors.textSecondary, fontSize: 14, fontWeight: '500', marginLeft: 14 }}>{label}</Text>
      {children}
    </View>
  );
}
