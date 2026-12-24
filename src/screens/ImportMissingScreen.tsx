// The songs an import could not find (25/12, Tyson; approved prototype): one line each with Find. Kept until found or left
// out (data/importMissing.ts); opened from the import's result and from the playlist's own page
import React, { useState } from 'react';
import { ScrollView, View } from 'react-native';
import { FindSongSheet } from '../components/FindSongSheet';
import { useActionSheet } from '../components/ActionSheet';
import { useContentInsets } from '../components/FloatingDock';
import { copyText } from '../components/PopKit';
import { Group, GROUP_COLORS, PageHeader, Row } from '../components/SettingsUI';
import { Text } from '../components/T';
import { WideButton } from '../components/WideButton';
import { getPlaylist, useDbVersion } from '../data/db';
import { getMissing, type MissingSong } from '../data/importMissing';
import { useT } from '../i18n';
import { useNav } from '../nav/Nav';
import { useAnimatedBack } from '../nav/SwipeBack';
import { useTheme } from '../theme/ThemeProvider';

export function ImportMissingScreen({ id }: { id: string }) {
  const { theme } = useTheme();
  const t = useT();
  const pad = useContentInsets();
  const sheet = useActionSheet();
  const { pop } = useNav();
  const back = useAnimatedBack() ?? pop;
  useDbVersion();
  const [find, setFind] = useState<MissingSong | null>(null);
  const { text, textSecondary } = theme.colors;
  const list = getMissing(id);
  const songs = list?.songs ?? [];
  const name = getPlaylist(id)?.title ?? list?.name ?? '';
  const copy = async () => {
    if (await copyText(songs.map((s) => (s.artists.length ? `${s.title} - ${s.artists.join(', ')}` : s.title)).join('\n'))) sheet.toast(t('import.listCopied'));
  };
  return (
    <>
      <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={{ paddingTop: pad.top + 8, paddingBottom: pad.bottom + pad.endPadding, paddingHorizontal: 16, width: '100%', maxWidth: 560, alignSelf: 'center' }}>
        <PageHeader title={t('import.notFoundTitle')} />
        {songs.length ? (
          <>
            <Text style={{ color: textSecondary, fontSize: 14, lineHeight: 20, marginTop: 10, paddingHorizontal: 14 }}>{t('import.notFoundIntro', { name })}</Text>
            <Group label="" color={GROUP_COLORS.pink} bare style={{ marginTop: 14 }}>
              {songs.map((s, i) => (
                <Row key={s.at} first={!i} title={s.title} hint={s.artists.join(', ') || undefined} onPress={() => setFind(s)} right={<Text style={{ color: text, fontSize: 15, fontWeight: '600' }}>{t('import.find')}</Text>} />
              ))}
            </Group>
            <WideButton quiet label={t('import.copyList')} onPress={copy} style={{ marginTop: 14 }} />
          </>
        ) : (
          <View style={{ marginTop: 60 }}>
            <Text style={{ color: text, fontSize: 19, fontWeight: '600', textAlign: 'center' }}>{t('import.allFound')}</Text>
            <WideButton label={t('common.done')} onPress={back} style={{ marginTop: 22 }} />
          </View>
        )}
      </ScrollView>
      {find && list && <FindSongSheet key={find.at} playlist={id} song={find} onClose={() => setFind(null)} />}
    </>
  );
}
