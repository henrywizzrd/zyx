import { PAPER, skinMode, mono, isCode, isPaper } from '../theme/skin';
import { HOME_TOP, PageScene, usePaperScale } from '../components/paper/Scene';
import { PaperTone } from '../components/paper/Card';
import { useEntered } from '../nav/SwipeBack';
import { SplitPane } from '../components/SplitPane';
import { IS_LAB } from '../data/variant';
import { useScreenSize } from '../components/ScreenSize';
import { GlassScroll } from '../components/glass/scrollContext';
import { checkNameTag, SESSION_EXPIRED, syncProfile, updateProfile, useProfile, useProfileSyncError } from '../data/profile';
import { ProfileEditSheet } from '../components/ProfileEditSheet';
import { fxLogText } from '../player/fxEngine';
import { setShowListening, useShowListening } from '../data/presence';
import React from 'react';
import { Alert, Platform, Share, StyleSheet, View } from 'react-native';
import { Image } from '../components/kit/Img';
import { useActionSheet } from '../components/ActionSheet';
import { Text } from '../components/T';
import Animated, { useAnimatedScrollHandler, useSharedValue } from 'react-native-reanimated';
import { useRotateEnter } from '../components/rotateEnter';
import { useTheme } from '../theme/ThemeProvider';
import { useContentInsets } from '../components/FloatingDock';
import { LANGUAGES, useT } from '../i18n';
import { useNav } from '../nav/Nav';
import { signOut, useSession } from '../data/auth';
import { setHistoryPaused, useHistoryPaused } from '../data/historyPause';
import { setCrashReports, useCrashReports } from '../data/crashReports';
import { useRenderProbe } from '../components/JankMonitor';
import { useDisplayFont } from '../theme/fonts';
import { Chevron, Group, GROUP_COLORS, PageHeader, Row, Seg, Toggle } from '../components/SettingsUI';
import { useIsAdmin } from './AdminScreen';
import { setHaptics, useHaptics } from '../components/vibrate';
import { Ionicons } from '@expo/vector-icons';
import { LookCard, ProfileHero, SupportRow } from '../components/SettingsLook';
import { askInstaller, installerName } from '../components/UpdatePopup';
import { APP_VERSION, useInstaller, useUpdate } from '../data/appUpdate';
import { useStreak } from '../data/streak';
import { fetchFunding, goals, readFundingCache, SERVER_USD, type Funding } from '../data/donations';
import { requestTab } from '../nav/homeEvents';
import { popMode } from '../theme/pop';
import { hasWidgets, LOOK_IDS, setWidgetLook, useWidgetLooks } from '../widgets/looks';
import type { LookId } from '../widgets/types';

// One-colour line icon at the left of a settings row (design B, 10/12: the coloured squares read as a template).
// Red only on the reset row.
function IconTile({ name, danger }: { name: React.ComponentProps<typeof Ionicons>['name']; danger?: boolean }) {
  const { theme } = useTheme();
  return (
    <View style={styles.tile}>
      <Ionicons name={`${name}-outline` as React.ComponentProps<typeof Ionicons>['name']} size={20} color={danger ? '#E5484D' : theme.colors.textSecondary} />
    </View>
  );
}

// Settings' Support card: progress of the running server month (cached copy first, then a quiet refresh)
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

// Settings (25/12, Tyson; approved mock "zyx-settings"): Appearance / General / Privacy / Updates / the rest. A row is one
// line; what the privacy switches do stands in one paragraph under their card.
// Dock options moved to their own page (DockSettingsScreen); Glass vs Pop is chosen in Theme Studio.
// asPage (08/12): opened from the account drawer as a page — it slides in, has a back button, and a swipe from the
// left edge goes back (like every page)
export function SettingsScreen({ asPage = false }: { asPage?: boolean }) {
  const entered = useEntered(); // always true for the tab
  const df = useDisplayFont();
  const { theme, landscape, resetTheme, setLanguage } = useTheme();
  const t = useT();
  const { push } = useNav();
  // the list offset, for the refracting glass of the rows (glass/scrollContext.tsx)
  const scrollY = useSharedValue(0);
  const onScroll = useAnimatedScrollHandler((e) => {
    scrollY.value = e.contentOffset.y;
  });
  const pad = useContentInsets();
  const { width: winW } = useScreenSize(); // sideways: the page's width, for the fixed left column (10/12)
  const session = useSession();
  const profile = useProfile();
  const [editOpen, setEditOpen] = React.useState(false);
  const syncErr = useProfileSyncError();
  const crashReports = useCrashReports();
  const historyOff = useHistoryPaused();
  const isAdmin = useIsAdmin();
  const enter = useRotateEnter();
  useRenderProbe('Cài đặt', { theme, landscape, t, push, pad, session, profile, syncErr });
  const pop = theme.style === 'pop';
  const gap = isCode() ? 12 : pop || theme.style === 'cartoon' ? 24 : 14;
  const { text, textSecondary } = theme.colors;

  const sheet = useActionSheet();
  const confirmReset = () =>
    sheet.openConfirm({ title: t('settings.reset'), sub: t('settings.resetConfirm'), ok: t('popup.resetOk'), danger: true, onOk: resetTheme });

  const avatar = profile.avatar ? (
    <Image source={{ uri: profile.avatar }} style={styles.avatar} />
  ) : (
    <View style={[styles.avatar, { backgroundColor: mono(profile.avatarColor), alignItems: 'center', justifyContent: 'center' }]}>
      <Text style={{ color: '#FFFFFF', fontSize: 22, fontWeight: '700' }}>{(profile.name || '?').slice(0, 1).toUpperCase()}</Text>
    </View>
  );

  const funding = useFunding();
  // 26/12: the bar shows the running server month (it was the App Store milestone)
  const server = funding ? goals(funding.donations).serverUsd : null;

  // 1. Profile at the top (design B, 10/12): avatar, name, #tag and the listening streak; Edit profile on the right.
  // Tapping the avatar or name opens my profile (Library tab), like the old account card did.
  const streak = useStreak();
  const heroName = profile.name || (session?.mode === 'account' ? session.username : t('settings.guestMode'));
  const heroSub = [session?.mode === 'account' ? `#${profile.tag}` : t('settings.guestMode'), streak.current > 0 ? t('settings.streakDays', { n: streak.current }) : '']
    .filter(Boolean)
    .join(', ');
  const accountCard = <ProfileHero name={heroName} sub={heroSub} avatar={avatar} onOpen={() => requestTab('library')} onEdit={() => setEditOpen(true)} />;
  // Profile not synced: why + retry, right under the account card
  // 10/12: Edit profile moved into the hero; this group only shows when the profile did not sync
  const syncRow = (
    <>
      {!!syncErr && (
        <Group label={t('settings.group.account')} color={GROUP_COLORS.lime}>
          <Row first title={t('settings.syncRetry')} hint={t('settings.syncError', { msg: syncErr === SESSION_EXPIRED ? t('profile.sessionExpired') : syncErr })} onPress={() => syncProfile()} right={<Chevron />} />
        </Group>
      )}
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

  // Appearance: one drawing of the app as it is, and its four settings
  const appearance = (
    <View style={{ marginTop: isCode() ? 12 : pop ? 30 : 22 }}>
      {isCode() ? null : pop ? (
        <View style={[styles.popTag, { backgroundColor: GROUP_COLORS.yellow, borderWidth: Math.min(popMode.line, 2.5) }]}>
          <Text style={styles.popTagText}>{t('settings.group.appearance')}</Text>
        </View>
      ) : (
        <Text style={[styles.groupLabel, { color: textSecondary }, skinMode.id === 'cartoon' && { marginBottom: 14 }]}>{t('settings.group.appearance')}</Text>
      )}
      <LookCard
        onTheme={() => push({ type: 'themeStudio' })}
        onPlayer={() => push({ type: 'playerLook' })}
        onDock={() => push({ type: 'dock' })}
        onIcon={() => push({ type: 'appIcon' })}
      />
    </View>
  );

  const haptics = useHaptics();
  const general = (
    <Group icon="settings-outline" label={t('settings.group.general')} color={GROUP_COLORS.sky}>
      {/* Language names are always written in their own language, so everyone can find theirs */}
      <Row
        first
        left={<IconTile name="language" />}
        title={t('settings.language')}
        right={<Seg options={LANGUAGES.map((l) => l.id)} value={theme.language} onSelect={setLanguage} labels={Object.fromEntries(LANGUAGES.map((l) => [l.id, l.label]))} />}
      />
      {/* Crossfade moved to the Audio mode sheet (23/12) */}
      <Row left={<IconTile name="phone-portrait" />} title={t('settings.haptics')} right={<Toggle label={t('settings.haptics')} value={haptics} onChange={setHaptics} />} />
      {/* Import playlists from other apps (28/11): Spotify first */}
      <Row left={<IconTile name="download" />} title={t('settings.importShort')} right={<Chevron />} onPress={() => push({ type: 'import' })} />
      <Row left={<IconTile name="time" />} title={t('museum.rowTitle')} right={<Chevron />} onPress={() => push({ type: 'stats' })} />
    </Group>
  );

  const showListening = useShowListening();
  const privacy = (
    <Group icon="lock-closed-outline" label={t('settings.group.privacy')} color={GROUP_COLORS.lime} foot={t('settings.privacyFoot')}>
      <Row first left={<IconTile name="eye-off" />} title={t('settings.historyPause')} right={<Toggle label={t('settings.historyPause')} value={historyOff} onChange={setHistoryPaused} />} />
      {/* Profile: let others see the song I'm playing (on by default) */}
      <Row left={<IconTile name="radio" />} title={t('settings.showListening')} right={<Toggle label={t('settings.showListening')} value={showListening} onChange={setShowListening} />} />
      {/* Crash reports (on by default): crash + black-box log go to the developer automatically */}
      <Row left={<IconTile name="bug" />} title={t('settings.crashReports')} right={<Toggle label={t('settings.crashReports')} value={crashReports} onChange={setCrashReports} />} />
    </Group>
  );

  // Android: the style of each home-screen widget (an iPhone widget has its own Edit Widget)
  const looks = useWidgetLooks();
  const lookName = (id: LookId) => t(`widget.look.${id}`);
  const askLook = (which: 'now' | 'streak', title: string) =>
    sheet.openActions({ title }, LOOK_IDS.map((id) => ({ label: lookName(id), icon: 'color-palette-outline' as const, on: looks[which] === id, run: () => setWidgetLook(which, id) })));
  const widgets = Platform.OS === 'android' && hasWidgets && (
    <Group icon="grid-outline" label={t('widget.group')} color={GROUP_COLORS.sky}>
      <Row first left={<IconTile name="play-circle" />} title={t('widget.rowNow')} right={<Chevron value={lookName(looks.now)} />} onPress={() => askLook('now', t('widget.rowNow'))} />
      <Row left={<IconTile name="flame" />} title={t('widget.rowStreak')} right={<Chevron value={lookName(looks.streak)} />} onPress={() => askLook('streak', t('widget.rowStreak'))} />
    </Group>
  );

  const update = useUpdate();
  const installer = useInstaller();
  const updates = (
    <Group icon="arrow-up-circle-outline" label={t('upd.title')} color={GROUP_COLORS.mint}>
      <Row
        first
        left={<IconTile name="arrow-up-circle" />}
        title={update.fresh ? t('upd.to', { v: update.fresh.version }) : t('upd.check')}
        right={<Chevron value={update.fresh ? t('upd.have', { v: APP_VERSION }) : APP_VERSION} />}
        onPress={() => push({ type: 'updates' })}
      />
      {/* iPhone: a new build goes through the app that signed this one */}
      {Platform.OS === 'ios' && <Row left={<IconTile name="cube" />} title={t('upd.installedWith')} right={<Chevron value={installer ? installerName(installer, t) : t('upd.notSet')} />} onPress={() => askInstaller()} />}
    </Group>
  );

  const more = (
    <Group label="" color={GROUP_COLORS.pink} bare style={{ marginTop: gap }}>
      <SupportRow first pct={server == null ? null : server / SERVER_USD} amount={server == null ? '' : t('settings.supportOf', { a: `$${Math.floor(server)}`, b: `$${SERVER_USD}` })} onPress={() => push({ type: 'support' })} />
      {/* 12/12 (Tyson): the Log and the Audio log show only in ZYX Lab (the closed beta); the stable app reports errors
          by itself (Sentry), so these two rows are not offered there */}
      {IS_LAB && <Row left={<IconTile name="document-text" />} title={t('settings.log')} onPress={() => push({ type: 'log' })} right={<Chevron />} />}
      {/* Audio mode's log: shares the 8D / speed engine log */}
      {IS_LAB && <Row left={<IconTile name="pulse" />} title={t('am.logTitle')} onPress={() => Share.share({ message: fxLogText() || '(empty)' }).catch(() => {})} right={<Ionicons name="share-outline" size={18} color={textSecondary} />} />}
      {/* Only the admin account sees this (the server also refuses everyone else) */}
      {isAdmin && <Row left={<IconTile name="shield-checkmark" />} title="Admin" onPress={() => push({ type: 'admin' })} right={<Chevron />} />}
    </Group>
  );

  // Only Sign out is red: a reset touches nothing but the look, and it asks first
  const last = (
    <Group label="" color={GROUP_COLORS.coral} bare style={{ marginTop: gap }}>
      <Row first left={<IconTile name="refresh" />} title={t('settings.resetLook')} onPress={confirmReset} />
      <Row danger left={<IconTile name="log-out" danger />} title={t('settings.signOut')} onPress={signOut} />
    </Group>
  );

  // Paper (27/12, approved mock): the page's name lies on the picture, the profile on the first sheet under it
  const paper = isPaper() && !landscape ? PAPER[skinMode.look.scene ?? 'sea'] : null;
  const ps = usePaperScale();
  const paperDy = pad.top + 14 - HOME_TOP * ps;
  const tone = (n: number, el: React.ReactNode) => (paper ? <PaperTone.Provider value={n}>{el}</PaperTone.Provider> : el);
  const title = paper ? (
    <View style={{ height: 240 * ps + paperDy - pad.top - 4 }}>{asPage ? <PageHeader title={t('settings.title')} ink={paper.deepInk} paper={paper.card} /> : <Text style={[styles.title, { color: paper.deepInk }, df]}>{t('settings.title')}</Text>}</View>
  ) : asPage ? (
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

  // Landscape (design B): left = profile + Appearance, right = everything else. Each side scrolls on its own
  if (landscape) {
    return (
      <SplitPane
        leftWidth={Math.round(Math.min(320, Math.max(280, winW * 0.38)))}
        left={
          <>
            {title}
            {accountCard}
            {syncRow}
            {appearance}
          </>
        }
        right={
          <>
            {general}
            {widgets}
            {privacy}
            {updates}
            {more}
            {last}
          </>
        }
      />
    );
  }

  return (
    <View style={{ flex: 1 }}>
    {paper ? <PageScene view="search" y={scrollY} dy={paperDy} page={asPage} /> : null}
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
        {appearance}
        {tone(1, general)}
        {/* below the first screen: built once the page has slid in, so it starts to move sooner (23/12) */}
        {entered && tone(2, widgets)}
        {entered && tone(3, privacy)}
        {entered && tone(1, updates)}
        {entered && tone(2, more)}
        {entered && last}
      </Animated.View>
    </Animated.ScrollView>
    </GlassScroll>
    </View>
  );
}

const styles = StyleSheet.create({
  tile: { width: 24, height: 24, alignItems: 'center', justifyContent: 'center' },
  title: { fontSize: 30, fontWeight: '700' },
  avatar: { width: 52, height: 52, borderRadius: 26 },
  groupLabel: { fontSize: 14, fontWeight: '500', marginBottom: 8, marginLeft: 14 },
  popTag: { alignSelf: 'flex-start', marginLeft: 12, marginBottom: 8, borderRadius: 9, borderColor: '#111111', paddingHorizontal: 10, paddingVertical: 2 },
  popTagText: { color: '#111111', fontWeight: '900', fontSize: 13 },
});
