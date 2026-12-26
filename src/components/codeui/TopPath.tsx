// The bar of a page that was opened from another one (playlist, album, artist): back, where you are as a path, more.
// It stays at the top while the page scrolls under it.
import React from 'react';
import { StyleSheet, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import type { SharedValue } from 'react-native-reanimated';
import { useT } from '../../i18n';
import { Tap } from '../Tap';
import { Text } from '../T';
import { ScrollEdge } from '../TabHeader';
import { CODE, MONO, slug, WinFill, type IconName } from './Win';

export const TOP_PATH_H = 44;
function Btn({ icon, label, onPress }: { icon: IconName; label: string; onPress: () => void }) {
  return (
    <Tap kind="button" radius={15} onPress={onPress} hitSlop={8} accessibilityLabel={label} style={{ width: 44, height: 44, alignItems: 'center', justifyContent: 'center' }}>
      <WinFill radius={15} />
      <Ionicons name={icon} size={21} color="#F1F7FA" />
    </Tap>
  );
}
export function TopPath({ top, side = 16, y, dir, name, onBack, onMore }: { top: number; side?: number; y?: SharedValue<number>; dir: string; name: string; onBack: () => void; onMore?: () => void }) {
  const t = useT();
  return (
    <View pointerEvents="box-none" style={[StyleSheet.absoluteFill, { zIndex: 5 }]}>
      {y ? <ScrollEdge y={y} top={top} /> : null}
      <View pointerEvents="box-none" style={{ position: 'absolute', left: side, right: side, top, flexDirection: 'row', gap: 10, alignItems: 'center' }}>
        <Btn icon="chevron-back" label={t('common.back')} onPress={onBack} />
        <View pointerEvents="none" style={{ flex: 1, minWidth: 0, height: 44, paddingHorizontal: 12, alignItems: 'center', justifyContent: 'center' }}>
          <WinFill radius={16} />
          <Text numberOfLines={1} style={[{ color: '#F1F7FA', fontSize: 13.5 }, MONO]}>
            <Text style={[{ color: CODE.green, fontSize: 13.5 }, MONO]}>~/</Text>
            <Text style={[{ color: '#B9C8DF', fontSize: 13.5 }, MONO]}>{slug(dir)}</Text>
            <Text style={[{ color: CODE.green, fontSize: 13.5 }, MONO]}>/</Text>
            {slug(name)}
          </Text>
        </View>
        {onMore ? <Btn icon="ellipsis-horizontal" label={t('home.more')} onPress={onMore} /> : null}
      </View>
    </View>
  );
}

// Rows of a long list inside one window: the list is virtual, so every row carries its piece of the window
export const BAND = { marginHorizontal: -8, paddingHorizontal: 8, backgroundColor: CODE.win, borderLeftWidth: 1, borderRightWidth: 1, borderColor: CODE.edge } as const;
export const BAND_TOP = { ...BAND, borderTopWidth: 1, borderTopLeftRadius: CODE.r, borderTopRightRadius: CODE.r } as const;
export const BAND_END = { ...BAND, borderBottomWidth: 1, borderBottomLeftRadius: CODE.r, borderBottomRightRadius: CODE.r, paddingBottom: 14 } as const;

// The four bars that jump beside the playing song; they stand still (a list of moving rows costs too much)
export const Playing = () => (
  <View style={{ flexDirection: 'row', alignItems: 'flex-end', gap: 1.5, height: 14 }}>
    {[9, 13, 7, 11].map((h, i) => <View key={i} style={{ width: 3, height: h, borderRadius: 1, backgroundColor: CODE.mint }} />)}
  </View>
);
