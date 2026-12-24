// Import (28/11 Spotify, 05/12 YouTube Music, 16/12 SoundCloud, 23/12 ZYX links). Drawn again 25/12 (Tyson; approved
// prototype "ZYX Search và Import"): one field with Paste in it, then the playlist itself with its progress, then the
// result. The work is in data/importJob.ts and goes on when this page is left.
// Opened from the + button on the profile (Library), the account drawer and Settings
import React, { useEffect, useState } from 'react';
import { ActivityIndicator, ScrollView, StyleSheet, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { SmartImage } from '../components/Cover';
import { useContentInsets } from '../components/FloatingDock';
import { pasteText } from '../components/PopKit';
import { Chevron, Group, GROUP_COLORS, PageHeader, Row } from '../components/SettingsUI';
import { Text, TextInput } from '../components/T';
import { Tap } from '../components/Tap';
import { WideButton } from '../components/WideButton';
import { showToast } from '../components/toastBridge';
import { getPlaylistTracks, useDbVersion } from '../data/db';
import { cancelImport, clearImport, startImport, useImport, watchImport, type ImportFrom } from '../data/importJob';
import { getMissing } from '../data/importMissing';
import { useT } from '../i18n';
import { useNav } from '../nav/Nav';
import { useTheme } from '../theme/ThemeProvider';
import { isLightBg } from '../theme/accents';
import { skinMode } from '../theme/skin';

const NAMES: Record<ImportFrom, string> = { zyx: 'ZYX', youtube: 'YouTube Music', spotify: 'Spotify', soundcloud: 'SoundCloud' };
const ORDER: ImportFrom[] = ['zyx', 'youtube', 'spotify', 'soundcloud'];

export function ImportScreen() {
  const { theme } = useTheme();
  const t = useT();
  const pad = useContentInsets();
  const { push } = useNav();
  const { text, textSecondary, border, bg, card } = theme.colors;
  const pop = theme.style === 'pop';
  const light = isLightBg(bg);
  const step = useImport();
  useDbVersion(); // a song found on the next page changes the count here
  const [link, setLink] = useState('');
  useEffect(() => watchImport(), []);
  const paper = /^#[0-9a-f]{6}$/i.test(card) ? card : skinMode.id ? skinMode.look.up : light ? '#FFFFFF' : '#1E1F24';

  const paste = async () => {
    const got = await pasteText();
    if (!got) return showToast('import.nothingToPaste');
    setLink(got);
    void startImport(got, t);
  };
  const reading = step.s === 'reading';
  const missing = step.s === 'done' ? (getMissing(step.playlistId)?.songs.length ?? 0) : 0;
  const added = step.s === 'done' ? getPlaylistTracks(step.playlistId).length : 0; // grows with the songs found by hand

  const head = (name: string, line: string, cover?: string) => (
    <View style={{ alignItems: 'center', marginTop: 18 }}>
      <View style={{ width: 164, height: 164, borderRadius: 22, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: theme.colors.skeleton, alignItems: 'center', justifyContent: 'center' }}>
        {cover ? <SmartImage url={cover} size={420} style={StyleSheet.absoluteFill} /> : <Ionicons name="musical-notes" size={44} color={textSecondary} />}
      </View>
      <Text accessibilityRole="header" numberOfLines={2} style={{ color: text, fontSize: 20, lineHeight: 26, fontWeight: '600', textAlign: 'center', marginTop: 14 }}>{name}</Text>
      <Text style={{ color: textSecondary, fontSize: 15, lineHeight: 21, textAlign: 'center', marginTop: 2 }}>{line}</Text>
    </View>
  );
  const note = (s: string) => <Text style={{ color: textSecondary, fontSize: 14, lineHeight: 20, textAlign: 'center', marginTop: 12, paddingHorizontal: 12 }}>{s}</Text>;

  return (
    <ScrollView
      keyboardShouldPersistTaps="handled"
      showsVerticalScrollIndicator={false}
      contentContainerStyle={{ paddingTop: pad.top + 8, paddingBottom: pad.bottom + pad.endPadding, paddingHorizontal: 16, width: '100%', maxWidth: 560, alignSelf: 'center' }}
    >
      <PageHeader title={t('import.short')} />
      {step.s === 'matching' ? (
        <>
          {head(step.name, t('import.listLine', { from: NAMES[step.from], n: step.total }), step.cover)}
          <View accessibilityRole="progressbar" accessibilityValue={{ min: 0, max: step.total, now: step.done }} style={{ height: 6, borderRadius: 3, backgroundColor: border, marginTop: 20, overflow: 'hidden' }}>
            <View style={{ width: `${(step.done / Math.max(1, step.total)) * 100}%`, height: 6, borderRadius: 3, backgroundColor: text }} />
          </View>
          <Text style={{ color: textSecondary, fontSize: 15, textAlign: 'center', marginTop: 10, fontVariant: ['tabular-nums'] }}>{t('import.checked', { done: step.done, total: step.total })}</Text>
          {note(t('import.mayLeave'))}
          <WideButton quiet label={t('common.cancel')} onPress={cancelImport} style={{ marginTop: 18 }} />
        </>
      ) : step.s === 'done' ? (
        <>
          {head(step.name, t('import.added', { added, total: step.total }), step.cover)}
          <WideButton label={t('import.open')} onPress={() => push({ type: 'collection', source: 'local', kind: 'playlist', id: step.playlistId, title: step.name })} style={{ marginTop: 20 }} />
          {missing > 0 && (
            <Group label="" color={GROUP_COLORS.pink} bare style={{ marginTop: 14 }}>
              <Row first title={t('import.nMissing', { n: missing })} hint={t('import.missingHint')} onPress={() => push({ type: 'importMissing', id: step.playlistId })} right={<Chevron />} />
            </Group>
          )}
          {step.repeats > 0 && note(t('import.repeats', { n: step.repeats }))}
          {step.cut
            ? note(step.cut.waitSec ? t('import.cutWait', { got: step.cut.at, h: Math.max(1, Math.round(step.cut.waitSec / 3600)) }) : t('import.cut', { got: step.cut.at }))
            : step.listTotal > step.total && note(t(step.from === 'soundcloud' ? 'import.partialSC' : 'import.partial', { got: step.total, total: step.listTotal }))}
          <WideButton quiet label={t('import.another')} onPress={() => { setLink(''); clearImport(); }} style={{ marginTop: 14 }} />
        </>
      ) : (
        <>
          <View style={[{ flexDirection: 'row', alignItems: 'center', height: 56, borderRadius: pop ? 16 : 28, borderCurve: 'continuous', backgroundColor: paper, paddingLeft: 18, paddingRight: 6, gap: 8, marginTop: 18 }, pop && { borderWidth: 2, borderColor: border }]}>
            <TextInput
              value={link}
              onChangeText={setLink}
              editable={!reading}
              placeholder={t('import.field')}
              placeholderTextColor={textSecondary}
              accessibilityLabel={t('import.field')}
              autoCapitalize="none"
              autoCorrect={false}
              keyboardType="url"
              returnKeyType="go"
              onSubmitEditing={() => startImport(link, t)}
              style={{ flex: 1, minWidth: 0, color: text, fontSize: 16, height: 48, paddingVertical: 0 }}
            />
            <Tap
              kind="button"
              radius={pop ? 11 : 22}
              haptic="light"
              disabled={reading}
              onPress={() => (link.trim() ? startImport(link, t) : paste())}
              accessibilityLabel={t(link.trim() ? 'import.go' : 'import.paste')}
              style={{ height: 44, minWidth: 84, borderRadius: pop ? 11 : 22, borderCurve: 'continuous', paddingHorizontal: 18, alignItems: 'center', justifyContent: 'center', backgroundColor: text }}
            >
              {reading ? <ActivityIndicator color={light ? '#FFFFFF' : '#111111'} /> : <Text numberOfLines={1} style={{ color: light ? '#FFFFFF' : '#111111', fontSize: 15, fontWeight: '600' }}>{t(link.trim() ? 'import.short' : 'import.paste')}</Text>}
            </Tap>
          </View>
          <Text accessibilityLiveRegion="polite" style={{ color: step.s === 'error' ? (light ? '#C62F38' : '#FF7A74') : textSecondary, fontSize: 14, lineHeight: 20, marginTop: 10, paddingHorizontal: 18 }}>
            {step.s === 'error' ? t(step.msg) : t(reading ? 'import.reading' : 'import.fieldHint')}
          </Text>
          <Group label={t('import.works')} color={GROUP_COLORS.lime} foot={t('import.worksHint')}>
            {ORDER.map((f, i) => (
              <Row key={f} first={!i} title={NAMES[f]} right={<Text style={{ color: textSecondary, fontSize: 15 }}>{t(i < 2 ? 'import.same' : 'import.closest')}</Text>} />
            ))}
          </Group>
        </>
      )}
    </ScrollView>
  );
}
