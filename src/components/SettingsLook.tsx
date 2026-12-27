// Settings (redrawn 25/12, approved mock "zyx-settings"): the profile at the top, the Appearance card with one drawing of
// the app as it is, and Support as a row. Every piece follows the
// active theme: glass slab on Default, outlined card with a hard shadow on Pop.
import { LOOK_NAME, lookOf } from '../player/looks';
import React from 'react';
import { StyleSheet, View } from 'react-native';
import { Text } from './T';
import { Ionicons } from '@expo/vector-icons';
import { lookOfTheme, useTheme } from '../theme/ThemeProvider';
import { popMode } from '../theme/pop';
import { useT } from '../i18n';
import { FrostFill } from './kit/FrostFill';
import { HomeArt } from './LookArt';
import { Chevron, Row } from './SettingsUI';
import { isCode } from '../theme/skin';
import { WinBar, WinFill } from './codeui/Win';
import { Tap } from './Tap';
import { APP_ICONS, PAPER_ICONS, PARTNER_ICONS, SEASONAL_ICONS, WORD_PREVIEWS, appIconsAvailable, currentAppIcon, parseWordIcon } from '../data/appIcons';
import { useNavStack } from '../nav/Nav';

type ThemeT = ReturnType<typeof useTheme>['theme'];

// Card skin shared by the hero button, the tiles and the Support card
export function lookSkin(theme: ThemeT) {
  return theme.style === 'pop'
    ? { backgroundColor: popMode.fill, borderWidth: popMode.line, borderColor: popMode.ink, boxShadow: `${popMode.offset}px ${popMode.offset}px 0px ${popMode.shadow}` }
    : {}; // 11/12 (Tyson): the Settings tiles are a light frost, no shadow
}

// Top of Settings: avatar + name + "#tag" (and the listening streak when there is one), "Edit profile" on the right.
// Tapping the avatar or name opens my profile (Library tab), like the old account card.
export function ProfileHero({
  name,
  sub,
  avatar,
  onOpen,
  onEdit,
}: {
  name: string;
  sub: string;
  avatar: React.ReactNode;
  onOpen: () => void;
  onEdit: () => void;
}) {
  const { theme } = useTheme();
  const t = useT();
  const { text, textSecondary } = theme.colors;
  return (
    <View style={[styles.hero, isCode() && { padding: 11 }]}>
      {isCode() ? <WinFill on /> : null}
      <Tap kind="row" radius={16} onPress={onOpen} style={styles.heroMain}>
        {avatar}
        <View style={{ flex: 1, minWidth: 0 }}>
          <Text numberOfLines={1} style={{ color: text, fontSize: 18, fontWeight: '600' }}>
            {name}
          </Text>
          <Text numberOfLines={1} style={{ color: textSecondary, fontSize: 14, marginTop: 2 }}>
            {sub}
          </Text>
        </View>
      </Tap>
      <Tap kind="button" radius={12} onPress={onEdit} hitSlop={8} style={styles.edit}>
        <Text style={{ color: textSecondary, fontSize: 15 }}>{t('profile.editProfile')}</Text>
        <Ionicons name="chevron-forward" size={16} color={textSecondary} style={{ opacity: 0.6 }} />
      </Tap>
    </View>
  );
}

// The icon the home screen shows, as a preview picture (dark variant on a dark theme) and a short name
function useIconNow(dark: boolean) {
  const stack = useNavStack();
  // re-read when a page closes: the App icon page may have changed it
  const id = React.useMemo(() => currentAppIcon(), [stack]); // eslint-disable-line react-hooks/exhaustive-deps
  const word = WORD_PREVIEWS[id ?? 'ZxalTeal'];
  if (word) return { src: dark ? word.dark : word.light, label: parseWordIcon(id)?.color ?? 'Teal' };
  const other = [...APP_ICONS, ...SEASONAL_ICONS, ...PAPER_ICONS, ...PARTNER_ICONS].find((i) => i.id === id);
  return { src: other?.preview ?? WORD_PREVIEWS.ZxalTeal.light, label: other?.label ?? 'Teal' };
}

// The Appearance group (25/12, Tyson; approved mock "zyx-settings"; it was four small pictures side by side): one drawing
// of the app as it looks now, and next to it a row for each thing that can be changed
export function LookCard({ onTheme, onDock, onIcon, onPlayer }: { onTheme: () => void; onDock: () => void; onIcon: () => void; onPlayer: () => void }) {
  const { theme } = useTheme();
  const t = useT();
  const pop = theme.style === 'pop';
  const icon = useIconNow(theme.colors.glassTint === 'dark');
  const look = React.useMemo(() => lookOfTheme(theme), [theme]);
  const names: Record<ThemeT['style'], string> = { paper: t('settings.playerPaper'), code: 'Code', haze: t('studio.kind.default'), minimal: t('settings.playerMinimal'), cartoon: 'Cartoon', pop: 'Pop', dot: 'Dot', material: 'Material', glass: 'Glass' };
  const rows: { key: string; title: string; value: string; onPress: () => void }[] = [
    { key: 'theme', title: t('settings.theme'), value: names[theme.style], onPress: onTheme },
    { key: 'player', title: t('settings.tile.player'), value: t(LOOK_NAME[lookOf(theme.player.look)]), onPress: onPlayer },
    { key: 'dock', title: t('settings.dock'), value: theme.dock.mode === 'bar' ? t('settings.dockBar') : theme.dock.mode === 'apple' ? 'Apple' : 'ZYX', onPress: onDock },
  ];
  // hidden on builds without the native icon module (older installs that got this code by OTA update)
  if (appIconsAvailable()) rows.push({ key: 'icon', title: t('settings.tile.icon'), value: icon.label, onPress: onIcon });
  const toon = theme.style === 'cartoon';
  const body = (
    <View style={[styles.look, { borderRadius: pop ? 14 : 20 }, toon && { paddingTop: 22 }, lookSkin(theme)]}>
      {!pop && !isCode() && <FrostFill radius={20} />}
      <Tap kind="card" radius={16} onPress={onTheme} accessibilityLabel={t('settings.theme')} style={{ width: 88, height: 158 }}>
        <HomeArt theme={theme} look={look} style={theme.style} width={88} height={158} radius={16} quiet />
        <View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderRadius: 16, borderCurve: 'continuous', borderWidth: pop ? 1.5 : StyleSheet.hairlineWidth, borderColor: pop ? popMode.ink : theme.colors.border }]} />
      </Tap>
      <View style={{ flex: 1, justifyContent: 'center' }}>
        {rows.map((x, i) => (
          <Tap key={x.key} kind="row" radius={10} onPress={x.onPress} accessibilityLabel={`${x.title}: ${x.value}`} style={[styles.lookRow, i > 0 && { borderTopWidth: pop ? 1.5 : StyleSheet.hairlineWidth, borderTopColor: pop ? `${popMode.ink}44` : theme.colors.border }]}>
            <Text numberOfLines={1} style={{ color: theme.colors.text, fontSize: 16, fontWeight: pop ? '700' : '500' }}>{x.title}</Text>
            <View style={{ flex: 1, flexDirection: 'row', alignItems: 'center', justifyContent: 'flex-end', gap: 4 }}>
              <Text numberOfLines={1} style={{ color: theme.colors.textSecondary, fontSize: 15, flexShrink: 1 }}>{x.value}</Text>
              <Ionicons name="chevron-forward" size={16} color={theme.colors.textSecondary} style={{ opacity: 0.6 }} />
            </View>
          </Tap>
        ))}
      </View>
    </View>
  );
  if (!isCode()) return body;
  return (
    <View>
      <WinFill />
      <WinBar name={t('settings.group.appearance')} icon="color-palette-outline" />
      <View style={{ marginTop: -14 }}>{body}</View>
    </View>
  );
}

// Support ZYX: a row like the others, with a thin bar toward the next milestone under its name (25/12)
export function SupportRow({ first, pct, amount, onPress }: { first?: boolean; pct: number | null; amount: string; onPress: () => void }) {
  const { theme } = useTheme();
  const t = useT();
  return (
    <Row
      first={first}
      left={<View style={styles.rowIcon}><Ionicons name="heart-outline" size={20} color={theme.colors.textSecondary} /></View>}
      title={t('settings.support')}
      under={
        pct == null ? null : (
          <View style={[styles.track, { backgroundColor: theme.colors.border }]}>
            <View style={{ width: `${Math.round(pct * 100)}%`, height: '100%', borderRadius: 2, backgroundColor: theme.colors.text }} />
          </View>
        )
      }
      right={<Chevron value={pct == null ? undefined : amount} />}
      onPress={onPress}
    />
  );
}

const styles = StyleSheet.create({
  hero: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  heroMain: { flex: 1, flexDirection: 'row', alignItems: 'center', gap: 12, minWidth: 0 },
  edit: { height: 44, flexDirection: 'row', alignItems: 'center', gap: 4 },
  look: { flexDirection: 'row', gap: 16, padding: 14, borderCurve: 'continuous' },
  lookRow: { height: 39.5, flexDirection: 'row', alignItems: 'center', gap: 10 },
  rowIcon: { width: 24, height: 24, alignItems: 'center', justifyContent: 'center' },
  track: { height: 4, borderRadius: 2, overflow: 'hidden', marginTop: 6 },
});
