// Library in the Code theme (approved mocks "Library 1", "library-xep", "library-muc" and the artist redo): the profile
// card, the path as a prompt that turns into the search field, and one window with the list in four layouts.
import React, { useEffect, useRef, useState } from 'react';
import { StyleSheet, View } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { Ionicons } from '@expo/vector-icons';
import Svg, { Path as P } from 'react-native-svg';
import { useT } from '../../i18n';
import { Image } from '../kit/Img';
import { Tap } from '../Tap';
import { Text, TextInput } from '../T';
import type { TextInput as TI } from '../T';
import type { LibraryLayout } from '../../theme/types';
import { FolderBack } from './Glyph';
import { CODE, MONO, slug, Sq, WinBar, WinFill, type IconName } from './Win';

export type LibKind = 'all' | 'playlist' | 'album' | 'artist';
export const KIND_ICON: Record<LibKind, IconName> = { all: 'folder', playlist: 'folder', album: 'disc-outline', artist: 'person-outline' };

export function CodeProfile({ name, cover, avatar, color, hours, followers, following, onAvatar }: {
  name: string; cover?: string; avatar?: string; color: string; hours: string; followers: string; following: string; onAvatar: () => void;
}) {
  const t = useT();
  return (
    <View style={{ marginTop: 10, paddingBottom: 50 }}>
      <LinearGradient colors={[CODE.mint, CODE.green, CODE.sky]} locations={[0, 0.45, 1]} start={{ x: 0, y: 0 }} end={{ x: 1, y: 1 }} style={{ borderRadius: 16, padding: 1.5 }}>
        <View style={{ aspectRatio: 1074 / 456, borderRadius: 14.5, overflow: 'hidden', backgroundColor: CODE.win }}>
          <Image source={cover ? { uri: cover } : require('../../../assets/code-banner.webp')} resizeMode="cover" style={[StyleSheet.absoluteFill, { width: '100%', height: '100%' }]} />
          <LinearGradient colors={['rgba(12,18,32,0)', 'rgba(12,18,32,0.9)']} locations={[0.5, 0.9]} style={StyleSheet.absoluteFill} />
          <Text numberOfLines={1} style={{ position: 'absolute', left: 134, right: 14, bottom: 12, color: '#F1F7FA', fontSize: 14.5, fontWeight: '600' }}>{hours}</Text>
        </View>
      </LinearGradient>
      <Tap kind="button" radius={50} onPress={onAvatar} accessibilityLabel={name} style={{ position: 'absolute', left: 21, bottom: 6, width: 100, height: 100 }}>
        <LinearGradient colors={[CODE.mint, CODE.sky]} start={{ x: 0, y: 0 }} end={{ x: 1, y: 1 }} style={{ width: 100, height: 100, borderRadius: 50, padding: 3 }}>
          <View style={{ flex: 1, borderRadius: 47, padding: 3, backgroundColor: CODE.field }}>
            <View style={{ flex: 1, borderRadius: 44, overflow: 'hidden', backgroundColor: color, alignItems: 'center', justifyContent: 'center' }}>
              {avatar ? <Image source={{ uri: avatar }} resizeMode="cover" style={StyleSheet.absoluteFill} /> : <Text style={{ color: '#FFFFFF', fontSize: 34, fontWeight: '600' }}>{name.slice(0, 1).toUpperCase()}</Text>}
            </View>
          </View>
        </LinearGradient>
      </Tap>
      <View style={styles.counts}>
        <WinFill radius={16} />
        {[[followers, t('community.followers')], [following, t('community.followingCount')]].map(([n, l]) => (
          <Text key={l} numberOfLines={1} style={{ color: CODE.dim, fontSize: 13 }}><Text style={{ color: '#F1F7FA', fontSize: 13, fontWeight: '600' }}>{n}</Text> {l}</Text>
        ))}
      </View>
    </View>
  );
}

// ~/zyx › playlists. A tap turns it into the search field
export function PathBar({ at, query, onQuery }: { at: string; query: string; onQuery: (q: string) => void }) {
  const t = useT();
  const [open, setOpen] = useState(!!query);
  const ref = useRef<React.ComponentRef<typeof TI>>(null);
  const [w, setW] = useState(80);
  useEffect(() => {
    if (open) ref.current?.focus();
  }, [open]);
  const a = 62;
  const b = w + 18;
  if (open || query)
    return (
      <View style={[styles.path, { borderColor: CODE.green, flexDirection: 'row', alignItems: 'center', gap: 8, paddingLeft: 13, paddingRight: 8 }]}>
        <Text style={[{ color: CODE.mint, fontSize: 14 }, MONO]}>/</Text>
        <TextInput ref={ref} value={query} onChangeText={onQuery} onBlur={() => !query && setOpen(false)} placeholder={t('tab.search')} placeholderTextColor={CODE.dim} selectionColor={CODE.mint} returnKeyType="search" autoCorrect={false} autoCapitalize="none" style={[{ flex: 1, minWidth: 0, color: '#F1F7FA', fontSize: 14, paddingVertical: 0 }, MONO]} />
        <Tap kind="button" radius={10} onPress={() => (onQuery(''), setOpen(false))} hitSlop={8} accessibilityLabel={t('common.close')} style={{ width: 28, height: 28, alignItems: 'center', justifyContent: 'center' }}>
          <Ionicons name="close" size={18} color={CODE.dim} />
        </Tap>
      </View>
    );
  return (
    <Tap kind="row" radius={12} onPress={() => setOpen(true)} accessibilityLabel={t('tab.search')} style={styles.path}>
      <Svg width={a + b + 14} height={40} style={{ position: 'absolute', left: 0, top: 0 }}>
        <P d={`M${a} 0h${b}l13 20-13 20H${a}z`} fill={CODE.on} />
        <P d={`M0 0h${a}l13 20-13 20H0z`} fill={CODE.mint} />
      </Svg>
      <Text style={[{ position: 'absolute', left: 13, top: 10, color: CODE.ink, fontSize: 13.5 }, MONO]}>~/zyx</Text>
      <Text onLayout={(e) => setW(Math.ceil(e.nativeEvent.layout.width))} style={[{ position: 'absolute', left: a + 20, top: 10, color: CODE.onInk, fontSize: 13 }, MONO]}>{slug(at)}</Text>
      <View style={{ position: 'absolute', right: 12, top: 0, bottom: 0, justifyContent: 'center' }}><Ionicons name="search" size={17} color={CODE.dim} /></View>
    </Tap>
  );
}

export function KindButtons({ value, onPick, labels }: { value: LibKind; onPick: (k: 'playlist' | 'album' | 'artist') => void; labels: Record<'playlist' | 'album' | 'artist', string> }) {
  return (
    <>
      {(['playlist', 'album', 'artist'] as const).map((k) => (
        <Sq key={k} icon={k === 'playlist' ? 'folder-outline' : k === 'album' ? 'disc-outline' : 'person-outline'} on={value === k} onPress={() => onPick(k)} label={labels[k]} />
      ))}
    </>
  );
}

export function LibraryWindow({ kind, title, count, onFilter, filtered, rows, children }: { kind: LibKind; title: string; count: number; onFilter: () => void; filtered: boolean; rows: boolean; children: React.ReactNode }) {
  const t = useT();
  return (
    <View style={{ marginHorizontal: -8, paddingHorizontal: 12, paddingBottom: 14 }}>
      <WinFill on />
      <View style={{ marginHorizontal: -12 }}>
        <WinBar
          name={title}
          icon={KIND_ICON[kind]}
          right={
            <>
              <Text style={{ color: CODE.dim, fontSize: 13 }}>{t('code.items', { n: count })}</Text>
              <Tap kind="button" radius={10} onPress={onFilter} hitSlop={8} accessibilityLabel={t('lib.filter')} style={{ width: 30, height: 30, alignItems: 'center', justifyContent: 'center' }}>
                <Ionicons name="filter" size={20} color={filtered ? CODE.mint : '#F1F7FA'} />
              </Tap>
            </>
          }
        />
      </View>
      {rows ? (
        <View style={{ flexDirection: 'row', height: 26, alignItems: 'center', paddingHorizontal: 6 }}>
          <Text style={[{ flex: 1, color: CODE.mint, fontSize: 12.5 }, MONO]}>{t('code.name')}</Text>
          <Text style={[styles.num, MONO]}>{kind === 'artist' ? t('code.plays') : kind === 'album' ? '' : t('code.songs')}</Text>
          <Text style={[styles.when, MONO]}>{t('code.played')}</Text>
        </View>
      ) : null}
      {children}
    </View>
  );
}

export function whenPlayed(at: number | undefined, today: string, yesterday: string, lang: string) {
  if (!at) return '';
  const day = (x: number) => new Date(new Date(x).getFullYear(), new Date(x).getMonth(), new Date(x).getDate()).getTime();
  const gap = Math.round((day(Date.now()) - day(at)) / 86400000);
  if (gap <= 0) return today;
  if (gap === 1) return yesterday;
  const d = new Date(at);
  return lang === 'vi' ? `${d.getDate()}/${d.getMonth() + 1}` : `${['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'][d.getMonth()]} ${d.getDate()}`;
}

// The cells. art: the cover at a size and corner; count: "24"; sub: the line under the name
export type CellInfo = { key: string; title: string; sub: string; count: string; when: string; round: boolean; album: boolean; art: (size: number, r: number) => React.ReactNode };
const Dash = ({ size, r }: { size: number; r: number }) => (
  <View style={{ width: size, height: size, borderRadius: r, borderWidth: 1.5, borderStyle: 'dashed', borderColor: '#5D7299', alignItems: 'center', justifyContent: 'center' }}><Ionicons name="add" size={24} color={CODE.mint} /></View>
);
export function LibCell({ it, layout, w }: { it: CellInfo | null; layout: LibraryLayout; w: number }) {
  const t = useT();
  const title = it?.title ?? t('lib.newPlaylist');
  const sub = it?.sub ?? t('lib.newPlaylistSub');
  const name = (size: number, extra?: object) => <Text numberOfLines={1} style={[{ color: '#F1F7FA', fontSize: size, fontWeight: '600' }, extra]}>{title}</Text>;
  if (layout === 'list')
    return (
      <View style={styles.row}>
        {it ? it.art(48, it.round ? 24 : 10) : <Dash size={48} r={10} />}
        <View style={{ flex: 1, minWidth: 0 }}>
          {name(15.5)}
          {!it || it.album ? <Text numberOfLines={1} style={{ color: CODE.dim, fontSize: 13, marginTop: 1 }}>{sub}</Text> : null}
        </View>
        {it ? (
          <>
            {it.album ? null : <Text style={[styles.num, { color: CODE.mint }, MONO]}>{it.count}</Text>}
            <Text numberOfLines={1} style={[styles.when, { fontSize: 13 }]}>{it.when}</Text>
          </>
        ) : null}
      </View>
    );
  if (layout === 'columns')
    return (
      <View style={styles.tile}>
        {it ? it.art(46, it.round ? 23 : 10) : <Dash size={46} r={10} />}
        <View style={{ flex: 1, minWidth: 0 }}>
          {name(14)}
          <Text numberOfLines={1} style={{ color: CODE.dim, fontSize: 12.5, marginTop: 1 }}>{sub}</Text>
        </View>
      </View>
    );
  // artists: circles of 84 pt, three across, in both cover layouts
  if (it?.round)
    return (
      <View style={{ alignItems: 'center', paddingVertical: 4 }}>
        {it.art(84, 42)}
        {name(13.5, { marginTop: 8, textAlign: 'center' })}
      </View>
    );
  if (layout === 'covers3') {
    const f = Math.min(w, 104);
    const inner = Math.round(f * 0.88);
    return (
      <View style={{ alignItems: 'center' }}>
        <View style={{ width: f, height: f + 8 }}>
          {it ? (
            <>
              {it.album ? null : <FolderBack w={f} />}
              <View style={{ position: 'absolute', left: (f - inner) / 2, top: it.album ? 8 : f * 0.26, width: inner, height: it.album ? inner : Math.round(f * 0.76), borderRadius: 8, overflow: 'hidden' }}>
                <View style={{ marginTop: it.album ? 0 : -Math.round((inner - f * 0.76) / 2) }}>{it.art(inner, 0)}</View>
              </View>
            </>
          ) : (
            <View style={{ alignItems: 'center', paddingTop: 10 }}><Dash size={inner} r={10} /></View>
          )}
        </View>
        {name(13.5, { marginTop: 7, textAlign: 'center' })}
        <Text numberOfLines={1} style={{ color: CODE.dim, fontSize: 12.5, marginTop: 1, textAlign: 'center' }}>{sub}</Text>
      </View>
    );
  }
  return (
    <View>
      {it ? it.art(w, 13) : <Dash size={w} r={13} />}
      <View style={{ flexDirection: 'row', alignItems: 'center', gap: 7, marginTop: 10 }}>
        <Ionicons name={!it ? 'add-circle-outline' : it.album ? 'disc-outline' : 'folder'} size={16} color={CODE.mint} />
        {name(14.5, { flex: 1 })}
      </View>
      <Text numberOfLines={1} style={{ color: CODE.dim, fontSize: 13, marginLeft: 23, marginTop: 1 }}>{sub}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  counts: { position: 'absolute', right: 0, bottom: 8, height: 34, paddingHorizontal: 14, flexDirection: 'row', alignItems: 'center', gap: 12, borderRadius: 16 },
  path: { flex: 1, minWidth: 0, height: 42, borderRadius: 12, overflow: 'hidden', backgroundColor: CODE.field, borderWidth: 1, borderColor: CODE.blockEdge },
  row: { flexDirection: 'row', alignItems: 'center', gap: 12, height: 60, paddingHorizontal: 6, borderBottomWidth: StyleSheet.hairlineWidth, borderBottomColor: '#24344F' },
  tile: { height: 58, borderRadius: 13, backgroundColor: CODE.block, flexDirection: 'row', alignItems: 'center', gap: 10, paddingHorizontal: 6 },
  num: { width: 46, textAlign: 'right', color: CODE.dim, fontSize: 12.5 },
  when: { width: 76, textAlign: 'right', color: CODE.dim, fontSize: 12.5 },
});
