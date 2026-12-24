// Settings › Updates (25/12, Tyson; approved mock "zyx-settings-b", its Updates page): the version in use, the new one
// when there is one, and what belongs to it
import React, { useEffect, useState } from 'react';
import { ActivityIndicator, Image, Linking, Platform, ScrollView, Share, View } from 'react-native';
import { askInstaller, installerName, offerUpdate, startUpdate } from '../components/UpdatePopup';
import { useContentInsets } from '../components/FloatingDock';
import { FrostFill } from '../components/kit/FrostFill';
import { lookSkin } from '../components/SettingsLook';
import { Chevron, Group, GROUP_COLORS, PageHeader, Row } from '../components/SettingsUI';
import { Tap } from '../components/Tap';
import { Text } from '../components/T';
import { APP_VERSION, checkUpdate, FOLLOWS_RELEASES, latestNow, RELEASES_URL, useUpdate } from '../data/appUpdate';
import { deviceInfo } from '../data/logShare';
import { IS_LAB } from '../data/variant';
import { useT } from '../i18n';
import { isLightBg } from '../theme/accents';
import { useTheme } from '../theme/ThemeProvider';
import { useIsAdmin } from './AdminScreen';

// "1.5.1 · production · update 01a223b6 · 29/11 02:51": the version, the update channel and which over-the-air update
// this phone runs. Said in bug reports, so a tap on the row shares it
function useVersionText(): string {
  const [text, setText] = useState('');
  useEffect(() => {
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

export function UpdatesScreen() {
  const { theme } = useTheme();
  const t = useT();
  const pad = useContentInsets();
  const { fresh, checking, error, installer } = useUpdate();
  const versionText = useVersionText();
  const isAdmin = useIsAdmin();
  const { text, textSecondary, bg } = theme.colors;
  const pop = theme.style === 'pop';
  const notes = fresh?.notes[theme.language] ?? [];
  useEffect(() => {
    if (FOLLOWS_RELEASES) checkUpdate('button');
  }, []);
  const title = fresh ? t('upd.ready', { v: fresh.version }) : !FOLLOWS_RELEASES ? `ZYX ${APP_VERSION}` : checking ? t('upd.checking') : error ? t('upd.noAnswer') : t('upd.latest');
  const sub = fresh ? t('upd.have', { v: APP_VERSION }) : !FOLLOWS_RELEASES ? t('upd.lab') : error && !checking ? t('upd.noAnswerHint') : t('upd.have', { v: APP_VERSION });
  // Lab or the admin: walk through the popups with the release that is out now, new or not
  const tryIt = async () => {
    if (!latestNow()) await checkUpdate('button');
    const r = latestNow();
    if (r) offerUpdate(r);
  };
  return (
    <ScrollView
      showsVerticalScrollIndicator={false}
      contentContainerStyle={{ paddingTop: pad.top + 8, paddingBottom: pad.bottom + pad.endPadding, paddingHorizontal: 16, width: '100%', maxWidth: 560, alignSelf: 'center' }}
    >
      <PageHeader title={t('upd.title')} />
      <View style={[{ marginTop: 16, borderRadius: pop ? 14 : 20, borderCurve: 'continuous', paddingTop: 28, paddingBottom: 16, paddingHorizontal: 16, alignItems: 'center' }, lookSkin(theme)]}>
        {!pop && <FrostFill radius={20} />}
        <Image source={require('../../assets/icon.png')} style={{ width: 72, height: 72, borderRadius: 17 }} />
        <Text accessibilityRole="header" style={{ color: text, fontSize: 19, lineHeight: 25, fontWeight: '600', textAlign: 'center', marginTop: 14 }}>{title}</Text>
        <Text style={{ color: textSecondary, fontSize: 15, lineHeight: 21, textAlign: 'center', marginTop: 2 }}>{sub}</Text>
        {notes.length ? <View style={{ gap: 8, marginTop: 14 }}>{notes.map((n) => <Text key={n} style={{ color: text, fontSize: 15, lineHeight: 21, textAlign: 'center' }}>{n}</Text>)}</View> : null}
        {FOLLOWS_RELEASES ? (
          <Tap
            kind="button"
            radius={pop ? 12 : 25}
            haptic="light"
            disabled={!fresh && checking}
            onPress={() => (fresh ? startUpdate(fresh) : checkUpdate('button'))}
            style={{ alignSelf: 'stretch', height: 50, marginTop: 20, borderRadius: pop ? 12 : 25, borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center', backgroundColor: text }}
          >
            {!fresh && checking ? <ActivityIndicator color={isLightBg(bg) ? '#FFFFFF' : '#111111'} /> : <Text style={{ color: isLightBg(bg) ? '#FFFFFF' : '#111111', fontSize: 16, fontWeight: '600' }}>{t(fresh ? 'upd.now' : 'upd.check')}</Text>}
          </Tap>
        ) : (
          <View style={{ height: 12 }} />
        )}
      </View>
      <Group label="" color={GROUP_COLORS.mint} bare style={{ marginTop: 14 }} foot={t('upd.shareHint')}>
        {Platform.OS === 'ios' && <Row first title={t('upd.installedWith')} right={<Chevron value={installer ? installerName(installer, t) : t('upd.notSet')} />} onPress={() => askInstaller()} />}
        <Row first={Platform.OS !== 'ios'} title={t('settings.version')} hint={versionText || '…'} onPress={() => versionText && Share.share({ message: `ZYX ${versionText}` }).catch(() => {})} />
        <Row title={t('upd.all')} right={<Chevron />} onPress={() => Linking.openURL(RELEASES_URL).catch(() => {})} />
        {(IS_LAB || isAdmin) && <Row title="Try the update popup" right={<Chevron />} onPress={tryIt} />}
      </Group>
    </ScrollView>
  );
}
