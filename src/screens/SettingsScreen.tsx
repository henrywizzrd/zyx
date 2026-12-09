import { SplitPane } from '../components/SplitPane';
import { GlassScroll } from '../components/glass/scrollContext';
import { checkNameTag, SESSION_EXPIRED, syncProfile, updateProfile, useProfile, useProfileSyncError } from '../data/profile';
import { ProfileEditSheet } from '../components/ProfileEditSheet';
import { fxLogText } from '../player/fxEngine';
import { setShowListening, useShowListening } from '../data/presence';
import React from 'react';
import { Alert, Image, ScrollView, Share, StyleSheet, Text, View } from 'react-native';
import Animated, { useAnimatedScrollHandler, useSharedValue } from 'react-native-reanimated';
import { useRotateEnter } from '../components/rotateEnter';
import { useTheme } from '../theme/ThemeProvider';
import { useContentInsets } from '../components/FloatingDock';
import { LANGUAGES, useT } from '../i18n';
import { useNav } from '../nav/Nav';
import { signOut, useSession } from '../data/auth';
import { setCrossfade, useCrossfade } from '../player/crossfade';
import { setCrashReports, useCrashReports } from '../data/crashReports';
import { GlassFill, glassShadow, solidShadow } from '../components/Glass';
import { useRenderProbe } from '../components/JankMonitor';
import { useDisplayFont } from '../theme/fonts';
import { Chevron, Group, GROUP_COLORS, PageHeader, Row, Seg, Toggle } from '../components/SettingsUI';
import { POP_THEME_NAMES } from '../theme/pop';
import { useIsAdmin } from './AdminScreen';
import { deviceInfo } from '../data/logShare';
import { appIconsAvailable } from '../data/appIcons';
import { Tap } from '../components/Tap';
import { Ionicons } from '@expo/vector-icons';
import { LinearGradient } from 'expo-linear-gradient';
import { fetchFunding, readFundingCache, type Funding } from '../data/donations';
import { requestTab } from '../nav/homeEvents';
import { popMode } from '../theme/pop';

// Coloured icon square at the left of a settings row, like iOS Settings (redesign 07/12)
function IconTile({ name, color }: { name: React.ComponentProps<typeof Ionicons>['name']; color: string }) {
  return (
    <View style={[styles.tile, { backgroundColor: color }]}>
      <Ionicons name={name} size={17} color="#FFFFFF" />
    </View>
  );
}
const TILE = {
  theme: '#AF52DE',
  player: '#FF2D55',
  dock: '#5856D6',
  appIcon: '#FF9500',
  language: '#007AFF',
  crossfade: '#34C759',
  history: '#FF9F0A',
  spotify: '#1DB954',
  listening: '#30B0C7',
  crash: '#8E8E93',
  log: '#636366',
  audioLog: '#5AC8FA',
  admin: '#FF3B30',
  version: '#8E8E93',
  reset: '#FF3B30',
} as const;

// Settings' Support card: progress toward the next milestone (cached copy first, then a quiet refresh)
function useFunding(): Funding | null {
  const [f, setF] = React.useState<Funding | null>(() => readFundingCache());
  React.useEffect(() => {
    let alive = true;
    fetchFunding()
      .then((x) => alive && setF(x))
      .catch(() => {});
    return () => {
      alive = false;
    };
  }, []);
  return f;
}

// "1.2.0 · production · update 01a223b6 · 29/11 02:51 · installed 1.1.0": which app version and which over-the-air update this phone runs (29/11)
function useVersionText(): string {
  const [text, setText] = React.useState('');
  React.useEffect(() => {
    let alive = true;
    deviceInfo().then((info) => {
      let channel = '';
      let at = '';
      try {
        const U = require('expo-updates') as typeof import('expo-updates');
        channel = U.channel ?? '';
        if (U.createdAt && !U.isEmbeddedLaunch) {
          const d = U.createdAt;
          const p = (n: number) => String(n).padStart(2, '0');
          at = `${p(d.getDate())}/${p(d.getMonth() + 1)} ${p(d.getHours())}:${p(d.getMinutes())}`;
        }
      } catch {}
      const update = info.updateId && info.updateId !== 'embedded' ? `update ${info.updateId.slice(0, 8)}` : 'built-in';
      // The code's own version (app.json of the running update) first: a phone installed from 1.1.0 runs 1.2.0 code
      // through updates, and showing only the installed 1.1.0 looked like it never updated (29/11)
      let code = '';
      try {
        const C = (require('expo-constants') as typeof import('expo-constants')).default;
        code = C.expoConfig?.version ?? '';
      } catch {}
      const installed = info.appVersion && code && info.appVersion !== code ? `installed ${info.appVersion}` : '';
      if (alive) setText([code || info.appVersion || '?', channel, update, at, installed].filter(Boolean).join(' · '));
    });
    return () => {
      alive = false;
    };
  }, []);
  return text;
}

// Settings, grouped like the approved 27/11 mockup: Appearance / Playback / Account / Help.
// Dock options moved to their own page (DockSettingsScreen); Glass vs Pop is chosen in Theme Studio.
// asPage (08/12): opened from the account drawer as a page — it slides in, has a back button, and a swipe from the
// left edge goes back (like every page)
export function SettingsScreen({ asPage = false }: { asPage?: boolean }) {
  const df = useDisplayFont();
  const { theme, landscape, resetTheme, setLanguage, setPlayerLook } = useTheme();
  const t = useT();
  const { push } = useNav();
  // the list offset, for the refracting glass of the rows (glass/scrollContext.tsx)
  const scrollY = useSharedValue(0);
  const onScroll = useAnimatedScrollHandler((e) => {
    scrollY.value = e.contentOffset.y;
  });
  const pad = useContentInsets();
  const session = useSession();
  const profile = useProfile();
  const [editOpen, setEditOpen] = React.useState(false);
  const syncErr = useProfileSyncError();
  const crashReports = useCrashReports();
  const crossfade = useCrossfade();
  const isAdmin = useIsAdmin();
  const enter = useRotateEnter();
  useRenderProbe('Cài đặt', { theme, landscape, t, push, pad, session, profile, syncErr, crossfade });
  const pop = theme.style === 'pop';
  const { text, textSecondary } = theme.colors;

  const themeValue = pop ? `Pop · ${POP_THEME_NAMES[theme.pop.theme]}` : `${t('studio.kind.default')} · ${t(`preset.${theme.preset}`)}`;
  const confirmReset = () =>
    Alert.alert(t('settings.reset'), t('settings.resetConfirm'), [
      { text: t('common.cancel'), style: 'cancel' },
      { text: t('settings.reset'), style: 'destructive', onPress: resetTheme },
    ]);

  const avatar = profile.avatar ? (
    <Image source={{ uri: profile.avatar }} style={styles.avatar} />
  ) : (
    <View style={[styles.avatar, { backgroundColor: profile.avatarColor, alignItems: 'center', justifyContent: 'center' }]}>
      <Text style={{ color: '#FFFFFF', fontSize: 22, fontWeight: '700' }}>{(profile.name || '?').slice(0, 1).toUpperCase()}</Text>
    </View>
  );

  const funding = useFunding();
  const total = funding?.totalUsd ?? 0;
  const ms = funding?.milestones ?? [];
  const next = ms.find((m) => total < m.amountUsd) ?? ms[ms.length - 1];
  const pct = next ? Math.min(1, total / next.amountUsd) : 0;
  const usd = (n: number) => `$${n.toLocaleString('en-US', { maximumFractionDigits: 0 })}`;

  // 1. Account card at the top: avatar, name, sign-in state. Tap = my profile (Library tab)
  const accountCard = (
    <Tap kind="button" radius={20} onPress={() => requestTab('library')} style={[styles.card, cardSkin(theme, pop)]}>
      {!pop && <GlassFill radius={20} solid={0.5} slab />}
      {avatar}
      <View style={{ flex: 1 }}>
        <Text style={{ color: text, fontSize: 17, fontWeight: '700' }} numberOfLines={1}>
          {profile.name || (session?.mode === 'account' ? session.username : t('settings.guestMode'))}
        </Text>
        <Text style={{ color: textSecondary, fontSize: 13, marginTop: 2 }} numberOfLines={1}>
          {session?.mode === 'account' ? t('settings.signedInAs', { name: session.username }) : t('settings.guestMode')}
        </Text>
      </View>
      <Ionicons name="chevron-forward" size={18} color={textSecondary} />
    </Tap>
  );
  // Profile not synced: why + retry, right under the account card
  // 09/12: Edit profile (name and #tag) lives here now, with the avatar tap in Library — it left the profile card
  const syncRow = (
    <>
      <Group label={t('settings.group.account')} color={GROUP_COLORS.lime}>
        <Row first left={<IconTile name="person-circle" color="#34C759" />} title={t('profile.editProfile')} hint={`${profile.name} #${profile.tag}`} onPress={() => setEditOpen(true)} right={<Chevron />} />
        {!!syncErr && <Row title={t('settings.syncRetry')} hint={t('settings.syncError', { msg: syncErr === SESSION_EXPIRED ? t('profile.sessionExpired') : syncErr })} onPress={() => syncProfile()} right={<Chevron />} />}
      </Group>
      <ProfileEditSheet
        visible={editOpen}
        name={profile.name}
        tag={profile.tag}
        onClose={() => setEditOpen(false)}
        onSave={async (name, tag) => {
          if ((await checkNameTag(name, tag)) === 'taken') return Alert.alert(t('profile.nameTagTaken'));
          updateProfile({ name, tag });
          setEditOpen(false);
        }}
      />
    </>
  );

  // 2. Support ZYX card: gradient, progress to the next milestone. Opens the Support page
  const supportCard = (
    <Tap kind="button" radius={20} onPress={() => push({ type: 'support' })} style={[{ marginTop: 14, borderRadius: 20, borderCurve: 'continuous', overflow: 'hidden' }, pop ? { borderWidth: popMode.line, borderColor: popMode.ink, boxShadow: `${popMode.offset}px ${popMode.offset}px 0px ${popMode.shadow}` } : null]}>
      <LinearGradient colors={['#FF5E8A', '#8B5CF6']} start={{ x: 0, y: 0 }} end={{ x: 1, y: 1 }} style={StyleSheet.absoluteFill} />
      <View style={{ padding: 16 }}>
        <View style={{ flexDirection: 'row', alignItems: 'center', gap: 10 }}>
          <View style={styles.heart}>
            <Ionicons name="heart" size={18} color="#FFFFFF" />
          </View>
          <View style={{ flex: 1 }}>
            <Text style={{ color: '#FFFFFF', fontSize: 17, fontWeight: '700' }}>{t('settings.support')}</Text>
            <Text style={{ color: 'rgba(255,255,255,0.85)', fontSize: 13, marginTop: 1 }} numberOfLines={1}>
              {next ? t('settings.supportNext', { name: theme.language === 'vi' ? next.titleVi : next.titleEn }) : t('settings.supportHint')}
            </Text>
          </View>
          <Ionicons name="chevron-forward" size={18} color="#FFFFFF" />
        </View>
        {next && (
          <>
            <View style={styles.supportTrack}>
              <View style={{ width: `${Math.round(pct * 100)}%`, height: '100%', borderRadius: 4, backgroundColor: '#FFFFFF' }} />
            </View>
            <Text style={{ color: 'rgba(255,255,255,0.9)', fontSize: 12.5, fontWeight: '700', marginTop: 6 }}>{`${usd(total)} / ${usd(next.amountUsd)}`}</Text>
          </>
        )}
      </View>
    </Tap>
  );

  const appearance = (
    <Group label={t('settings.group.appearance')} color={GROUP_COLORS.yellow}>
      <Row first left={<IconTile name="color-palette" color={TILE.theme} />} title={t('settings.theme')} hint={themeValue} right={<Chevron />} onPress={() => push({ type: 'themeStudio' })} />
      <Row
        left={<IconTile name="disc" color={TILE.player} />}
        title={t('settings.playerLook')}
        right={
          <Seg
            options={['classic', 'vinyl'] as const}
            value={theme.player.look ?? 'classic'}
            onSelect={setPlayerLook}
            labels={{ classic: t('settings.playerClassic'), vinyl: t('settings.playerVinyl') }}
          />
        }
      />
      <Row left={<IconTile name="apps" color={TILE.dock} />} title={t('settings.dock')} right={<Chevron />} onPress={() => push({ type: 'dock' })} />
      {/* hidden on builds without the native icon module (older installs that got this code by OTA update) */}
      {appIconsAvailable() && <Row left={<IconTile name="shapes" color={TILE.appIcon} />} title={t('settings.appIcon')} right={<Chevron />} onPress={() => push({ type: 'appIcon' })} />}
      {/* Language names are always written in their own language, so everyone can find theirs */}
      <Row
        left={<IconTile name="language" color={TILE.language} />}
        title={t('settings.language')}
        right={<Seg options={LANGUAGES.map((l) => l.id)} value={theme.language} onSelect={setLanguage} labels={Object.fromEntries(LANGUAGES.map((l) => [l.id, l.label]))} />}
      />
    </Group>
  );

  // Listening: crossfade, listening history (museum), Spotify import
  const playback = (
    <Group label={t('settings.group.playback')} color={GROUP_COLORS.sky}>
      {/* Crossfade: the old song fades out while the next one fades in over 6 seconds */}
      <Row first left={<IconTile name="shuffle" color={TILE.crossfade} />} title={t('settings.crossfade')} hint={t('settings.crossfadeHint')} right={<Toggle value={crossfade} onChange={setCrossfade} />} />
      <Row left={<IconTile name="time" color={TILE.history} />} title={t('museum.rowTitle')} right={<Chevron />} onPress={() => push({ type: 'stats' })} />
      {/* Import playlists from other apps (28/11): Spotify first */}
      <Row left={<IconTile name="download" color={TILE.spotify} />} title={t('settings.importSpotify')} right={<Chevron />} onPress={() => push({ type: 'import' })} />
    </Group>
  );

  const showListening = useShowListening();
  const privacy = (
    <Group label={t('settings.group.privacy')} color={GROUP_COLORS.lime}>
      {/* Profile: let others see the song I'm playing (on by default) */}
      <Row first left={<IconTile name="radio" color={TILE.listening} />} title={t('settings.showListening')} hint={t('settings.showListeningHint')} right={<Toggle value={showListening} onChange={setShowListening} />} />
      {/* Crash reports (on by default): crash + black-box log go to the developer automatically */}
      <Row left={<IconTile name="bug" color={TILE.crash} />} title={t('settings.crashReports')} hint={t('settings.crashReportsHint')} right={<Toggle value={crashReports} onChange={setCrashReports} />} />
    </Group>
  );

  const versionText = useVersionText();
  const help = (
    <Group label={t('settings.group.help')} color={GROUP_COLORS.pink}>
      <Row first left={<IconTile name="document-text" color={TILE.log} />} title={t('settings.log')} hint={t('settings.logHint')} onPress={() => push({ type: 'log' })} right={<Chevron />} />
      {/* Audio mode's log: shares the 8D / speed engine log */}
      <Row left={<IconTile name="pulse" color={TILE.audioLog} />} title={t('am.logTitle')} onPress={() => Share.share({ message: fxLogText() || '(empty)' }).catch(() => {})} right={<Ionicons name="share-outline" size={18} color={textSecondary} />} />
      {/* Only the admin account sees this (the server also refuses everyone else) */}
      {isAdmin && <Row left={<IconTile name="shield-checkmark" color={TILE.admin} />} title="Admin" hint="Devices, health, logs" onPress={() => push({ type: 'admin' })} right={<Chevron />} />}
      {/* Tap to share / copy it (handy when reporting a bug) */}
      <Row left={<IconTile name="information-circle" color={TILE.version} />} title={t('settings.version')} hint={versionText || '…'} onPress={() => versionText && Share.share({ message: `ZYX ${versionText}` }).catch(() => {})} />
    </Group>
  );

  // Reset on its own at the bottom, in red
  const reset = (
    <Group label={t('settings.group.account')} color={GROUP_COLORS.coral}>
      <Row first danger left={<IconTile name="refresh" color={TILE.reset} />} title={t('settings.reset')} hint={t('settings.resetHint')} onPress={confirmReset} />
    </Group>
  );

  const signOutButton = (
    <Tap
      kind="button"
      radius={14}
      shadow="self"
      onPress={signOut}
      style={[
        styles.signOut,
        pop ? solidShadow(1) : glassShadow(0.6, theme.colors.glassTint !== 'dark'),
        pop ? { backgroundColor: GROUP_COLORS.coral } : null,
      ]}
    >
      {pop ? (
        <View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderRadius: 14, borderWidth: 2.5, borderColor: '#111111' }]} />
      ) : (
        <GlassFill radius={14} solid={0.45} slab />
      )}
      <Text style={{ color: pop ? '#111111' : '#E5484D', fontWeight: '700', fontSize: 15 }}>{t('settings.signOut')}</Text>
    </Tap>
  );

  const title = asPage ? (
    <>
      <PageHeader title={t('settings.title')} />
      <View style={{ height: 14 }} />
    </>
  ) : (
    <>
      <Text style={[styles.title, { color: text }, df]}>{t('settings.title')}</Text>
      <View style={{ height: 14 }} />
    </>
  );

  // Landscape: left = Appearance + Playback, right = Account + Help. Each side scrolls on its own
  if (landscape) {
    return (
      <SplitPane
        ratio={0.55}
        left={
          <>
            {title}
            {accountCard}
            {syncRow}
            {supportCard}
            {appearance}
            {playback}
          </>
        }
        right={
          <>
            {privacy}
            {help}
            {reset}
            {signOutButton}
          </>
        }
      />
    );
  }

  return (
    <GlassScroll y={scrollY}>
    <Animated.ScrollView
      showsVerticalScrollIndicator={false}
      onScroll={onScroll}
      scrollEventThrottle={16}
      contentContainerStyle={{
        paddingTop: pad.top + 16,
        paddingBottom: pad.bottom + pad.endPadding,
        paddingLeft: pad.left + 16,
        paddingRight: pad.right + 16,
      }}
    >
      {/* just rotated back to portrait: slide up into place (rotateEnter.ts) */}
      <Animated.View entering={enter(0, 'up')}>
        {title}
        {accountCard}
        {syncRow}
        {supportCard}
        {appearance}
        {playback}
        {privacy}
        {help}
        {reset}
        {signOutButton}
      </Animated.View>
    </Animated.ScrollView>
    </GlassScroll>
  );
}

// Account card skin: glass slab, or Pop's outlined card with a hard shadow
function cardSkin(theme: ReturnType<typeof useTheme>['theme'], pop: boolean) {
  return pop
    ? { backgroundColor: popMode.fill, borderWidth: popMode.line, borderColor: popMode.ink, boxShadow: `${popMode.offset}px ${popMode.offset}px 0px ${popMode.shadow}` }
    : glassShadow(0.8, theme.colors.glassTint !== 'dark');
}

const styles = StyleSheet.create({
  card: { flexDirection: 'row', alignItems: 'center', gap: 12, padding: 14, borderRadius: 20, borderCurve: 'continuous' },
  tile: { width: 30, height: 30, borderRadius: 8, borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center' },
  heart: { width: 34, height: 34, borderRadius: 17, backgroundColor: 'rgba(255,255,255,0.22)', alignItems: 'center', justifyContent: 'center' },
  supportTrack: { height: 8, borderRadius: 4, backgroundColor: 'rgba(255,255,255,0.3)', overflow: 'hidden', marginTop: 14 },
  title: { fontSize: 30, fontWeight: '700' },
  avatar: { width: 52, height: 52, borderRadius: 26 },
  signOut: { marginTop: 26, paddingVertical: 15, borderRadius: 14, borderCurve: 'continuous', alignItems: 'center' },
});
