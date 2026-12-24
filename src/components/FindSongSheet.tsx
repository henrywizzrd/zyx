// Find one missing song: the closest ones first, or the words typed instead. A tap on a picture plays that song right here
// (what was playing waits and goes on when the popup closes); Add puts it at its own place in the playlist.
import React, { useEffect, useRef, useState } from 'react';
import { ActivityIndicator, AppState, StyleSheet, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { log } from '../data/applog';
import { leaveOut, putFound, type MissingSong } from '../data/importMissing';
import type { Track } from '../data/mock';
import { useT } from '../i18n';
import { musicSupported } from '../music/lazy';
import { findClosest, searchLine } from '../music/spotifyImport';
import { resolveUrl, usePlayerPick } from '../player/PlayerProvider';
import { useActionSheet } from './ActionSheet';
import { SmartImage } from './Cover';
import { PopButtons, PopTitle, PopupSheet, usePopLook } from './kit/Popup';
import { Tap } from './Tap';
import { Text, TextInput } from './T';

const preview = () => require('../music/previewPlayer') as typeof import('../music/previewPlayer');
const clock = (s: number) => `${Math.floor(s / 60)}:${String(Math.floor(s % 60)).padStart(2, '0')}`;

export function FindSongSheet({ playlist, song, onClose }: { playlist: string; song: MissingSong; onClose: () => void }) {
  const t = useT();
  const look = usePopLook();
  const sheet = useActionSheet();
  const { isPlaying, pause, togglePlay } = usePlayerPick('isPlaying', 'pause', 'togglePlay');
  const [q, setQ] = useState(() => searchLine(song));
  const [asked, setAsked] = useState<string | undefined>(undefined); // undefined: the song itself, not words typed here
  const [got, setGot] = useState<Track[] | 'failed' | null>(null);
  const [on, setOn] = useState<{ id: string; at: number; loading: boolean; playing: boolean } | null>(null);
  const [bad, setBad] = useState<string | null>(null);

  useEffect(() => {
    let here = true;
    setGot(null);
    findClosest(song, asked)
      .then((r) => here && setGot(r))
      .catch((e) => {
        log('error', `import: find "${song.title}" failed: ${String((e as Error)?.message ?? e).slice(0, 160)} · src/components/FindSongSheet.tsx`);
        if (here) setGot('failed');
      });
    return () => {
      here = false;
    };
  }, [asked, song]);

  // the song that was playing: held while a preview plays, and on again when the popup is gone
  const held = useRef(false);
  const main = useRef({ isPlaying, togglePlay });
  main.current = { isPlaying, togglePlay };
  const quiet = () => {
    preview().stopPreview();
    setOn(null);
  };
  useEffect(() => {
    // out of the app: a preview does not go on in the background, where nothing could stop it
    const sub = AppState.addEventListener('change', (s) => s === 'background' && musicSupported && quiet());
    return () => {
      sub.remove();
      if (!musicSupported) return;
      preview().stopPreview();
      if (held.current && !main.current.isPlaying) main.current.togglePlay();
    };
  }, []);

  const hear = async (s: Track) => {
    if (!musicSupported) return;
    setBad(null);
    if (on?.id === s.id && !on.loading) {
      if (preview().togglePreview()) return;
    }
    if (main.current.isPlaying) {
      held.current = true;
      pause();
    }
    const ok = await preview().playPreview(s.id, resolveUrl, (st) => setOn(st.ended ? null : { id: s.id, at: st.at, loading: st.loading, playing: st.playing }));
    if (!ok) {
      setOn(null);
      setBad(s.id);
    }
  };

  return (
    <PopupSheet name="FindSong" onClose={onClose} head={<PopTitle look={look} title={song.title} sub={song.artists.join(', ') || undefined} style={{ paddingTop: 36 }} />}>
      {(close) => (
        <>
          <View style={[{ flexDirection: 'row', alignItems: 'center', gap: 10, height: 48, borderRadius: look.edge ? 14 : 24, borderCurve: 'continuous', backgroundColor: look.fill, marginHorizontal: 20, marginTop: 16, marginBottom: 8, paddingHorizontal: 16 }, look.edge]}>
            <Ionicons name="search" size={18} color={look.soft} />
            <TextInput value={q} onChangeText={setQ} onSubmitEditing={() => q.trim() && setAsked(q.trim())} returnKeyType="search" autoCorrect={false} selectTextOnFocus accessibilityLabel={t('search.title')} style={{ flex: 1, minWidth: 0, color: look.ink, fontSize: 16, paddingVertical: 0, height: 46 }} />
          </View>
          <View style={{ minHeight: 216, justifyContent: Array.isArray(got) && got.length ? 'flex-start' : 'center', paddingHorizontal: 20 }}>
            {got === null ? <ActivityIndicator color={look.soft} /> : got === 'failed' || !got.length ? (
              <Text style={{ color: look.soft, fontSize: 15, lineHeight: 21, textAlign: 'center' }}>{t(got === 'failed' ? 'import.findFailed' : 'import.findNothing')}</Text>
            ) : got.map((s) => {
              const mine = on?.id === s.id ? on : null;
              const long = s.duration ? clock(s.duration) : '';
              return (
                <View key={s.id} style={{ flexDirection: 'row', alignItems: 'center', gap: 12, paddingVertical: 6 }}>
                  <Tap kind="button" radius={12} haptic="light" onPress={() => hear(s)} accessibilityLabel={t(mine?.playing ? 'import.pauseSong' : 'import.playSong', { title: s.title })} style={{ width: 58, height: 58, borderRadius: 12, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: s.color, alignItems: 'center', justifyContent: 'center' }}>
                    {!!s.thumb && <SmartImage url={s.thumb} size={160} style={StyleSheet.absoluteFill} />}
                    <View style={[StyleSheet.absoluteFill, { backgroundColor: 'rgba(0,0,0,0.34)' }]} />
                    {mine?.loading ? <ActivityIndicator color="#FFFFFF" /> : <Ionicons name={mine?.playing ? 'pause' : 'play'} size={24} color="#FFFFFF" />}
                  </Tap>
                  <View style={{ flex: 1, minWidth: 0 }}>
                    <Text numberOfLines={1} style={{ color: look.ink, fontSize: 16, fontWeight: '500' }}>{s.title}</Text>
                    <Text numberOfLines={1} style={{ color: bad === s.id ? look.danger : look.soft, fontSize: 14, marginTop: 1, fontVariant: ['tabular-nums'] }}>
                      {bad === s.id ? t('import.cannotPlay') : mine && !mine.loading ? (long ? t('import.playingAt', { at: clock(mine.at), of: long }) : clock(mine.at)) : [s.artist, long].filter(Boolean).join(', ')}
                    </Text>
                  </View>
                  <Tap
                    kind="button"
                    radius={look.edge ? 12 : 22}
                    haptic="light"
                    onPress={() => {
                      const n = putFound(playlist, song.at, s);
                      close(() => n && sheet.toast(t('import.addedAs', { n })));
                    }}
                    accessibilityLabel={t('import.addSong', { title: s.title })}
                    style={[{ height: 44, paddingHorizontal: 16, borderRadius: look.edge ? 12 : 22, borderCurve: 'continuous', justifyContent: 'center', backgroundColor: look.fill }, look.edge]}
                  >
                    <Text style={{ color: look.ink, fontSize: 15, fontWeight: '600' }}>{t('import.add')}</Text>
                  </Tap>
                </View>
              );
            })}
          </View>
          <View style={{ height: 14 }} />
          <PopButtons look={look} quiet={{ label: t('import.leaveOut'), onPress: () => { leaveOut(playlist, song.at); close(); } }} />
        </>
      )}
    </PopupSheet>
  );
}
