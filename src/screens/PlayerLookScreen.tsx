// Settings › Player (25/12, Tyson; approved mock "zyx-settings"): the row used to jump to the next look on every tap, with
// nothing to see first. Now a page: swipe through drawings of the looks, or tap a small one; the button puts it on.
// Holding the player open still offers the same looks (NowPlayingScreen).
import React, { useRef, useState } from 'react';
import { ScrollView, View } from 'react-native';
import { useContentInsets } from '../components/FloatingDock';
import { LookShelf, type ShelfHandle } from '../components/LookShelf';
import { PlayerArt } from '../components/LookArt';
import { Group, GROUP_COLORS, PageHeader, Row, Seg } from '../components/SettingsUI';
import { StickyButton } from '../components/StickyButton';
import { useScreenSize } from '../components/ScreenSize';
import { Tap } from '../components/Tap';
import { Text } from '../components/T';
import { useT } from '../i18n';
import { log } from '../data/applog';
import { LOOK_NAME, lookOf, PLAYER_LOOKS } from '../player/looks';
import { useTheme } from '../theme/ThemeProvider';
import { skinMode } from '../theme/skin';

const PAD = 16;

export function PlayerLookScreen() {
  const { theme, setPlayerLook, setLyricLook } = useTheme();
  const t = useT();
  const pad = useContentInsets();
  const { width, height } = useScreenSize();
  const now = Math.max(0, PLAYER_LOOKS.indexOf(lookOf(theme.player.look)));
  const [mid, setMid] = useState(now);
  const shelf = useRef<ShelfHandle>(null);
  const { text, textSecondary, border } = theme.colors;
  // the page behind can be a photo or a pattern: the drawings lie on a solid card colour
  const paper = /^#[0-9a-f]{6}$/i.test(theme.colors.card) ? theme.colors.card : skinMode.id ? skinMode.look.up : theme.colors.glassTint === 'dark' ? '#1A1B1F' : '#FFFFFF';
  // header 60, name 60, small row 92, button 62: the big drawing takes what is left
  const room = height - pad.top - pad.bottom - pad.endPadding - 290 - 150; // 150: the lyrics row and its line
  const w = height > width ? Math.round(Math.min(170, Math.max(104, room / 2.16))) : 104;
  const look = PLAYER_LOOKS[mid];
  const inUse = mid === now;
  return (
    <View style={{ flex: 1 }}>
      <ScrollView
        showsVerticalScrollIndicator={false}
        contentContainerStyle={{ paddingTop: pad.top + 8, paddingBottom: pad.bottom + pad.endPadding + 66, paddingHorizontal: PAD, width: '100%', maxWidth: 520, alignSelf: 'center' }}
      >
        <PageHeader title={t('settings.tile.player')} />
        <View style={{ height: 12 }} />
        <LookShelf
          ref={shelf}
          n={PLAYER_LOOKS.length}
          start={now}
          w={w}
          h={Math.round(w * 2.16)}
          gap={14}
          bleed={PAD}
          line={border}
          mid={mid}
          onMid={setMid}
          label={(i) => t(LOOK_NAME[PLAYER_LOOKS[i]])}
          render={(i) => <PlayerArt look={PLAYER_LOOKS[i]} width={w} ink={text} paper={paper} radius={Math.round(w * 0.15)} />}
        />
        <Text accessibilityRole="header" style={{ color: text, fontSize: 19, lineHeight: 25, fontWeight: '600', textAlign: 'center', marginTop: 8 }}>{t(LOOK_NAME[look])}</Text>
        <Text numberOfLines={2} style={{ color: textSecondary, fontSize: 14, lineHeight: 19, textAlign: 'center', paddingHorizontal: 16 }}>{t(`settings.playerHint.${look}`)}</Text>
        <View style={{ flexDirection: 'row', justifyContent: 'center', gap: 8, marginTop: 10 }}>
          {PLAYER_LOOKS.map((l, i) => (
            <Tap key={l} kind="button" radius={9} onPress={() => shelf.current?.go(i)} accessibilityLabel={t(LOOK_NAME[l])} style={{ padding: 3, borderRadius: 10, borderCurve: 'continuous', borderWidth: 2, borderColor: i === mid ? text : 'transparent' }}>
              <PlayerArt look={l} width={34} ink={text} paper={paper} radius={6} />
            </Tap>
          ))}
        </View>
        {/* the lyrics: each player's own, or one page for all of them (components/codeLyrics) */}
        <Group bare label={t('settings.lyricLook')} color={GROUP_COLORS.mint} style={{ marginTop: 16 }} foot={t('settings.lyricLook.hint')}>
          <Row
            first
            title={t('settings.lyricLook')}
            right={
              <Seg
                options={['own', 'code'] as const}
                value={theme.player.lyricLook === 'code' ? 'code' : 'own'}
                labels={{ own: t('settings.lyricLook.own'), code: t('settings.lyricLook.code') }}
                onSelect={(v) => {
                  log('ui', `lyrics look → ${v} · src/screens/PlayerLookScreen.tsx (PlayerLookScreen)`);
                  setLyricLook(v === 'code' ? 'code' : 'glow');
                }}
              />
            }
          />
        </Group>
      </ScrollView>
      <StickyButton
        label={inUse ? t('studio.inUse') : t('settings.usePlayer')}
        quiet={inUse}
        onPress={() => {
          log('ui', `player look: ${PLAYER_LOOKS[now]} → ${look} · src/screens/PlayerLookScreen.tsx (PlayerLookScreen)`);
          setPlayerLook(look);
        }}
      />
    </View>
  );
}
