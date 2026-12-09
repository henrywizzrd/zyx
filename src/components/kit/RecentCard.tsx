// Small recently-played card: cover with a "▶ Play" (or kind) pill in the corner, title and subtitle under it.
import React from 'react';
import { PixelRatio, StyleSheet, Text, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { SmartImage } from '../Cover';
import { Tap } from '../Tap';
import { useTheme } from '../../theme/ThemeProvider';
import { coverEdge, onImagePill, onImageText } from './pill';

const W = 132;
const H = 150;
const R = 22;

export function RecentCard({ title, subtitle, pill, thumb, icon, iconBg, onPress, onLongPress }: {
  title: string;
  subtitle?: string;
  pill: string;
  thumb?: string;
  icon?: keyof typeof Ionicons.glyphMap; // no cover (Liked Songs, a playlist without art)
  iconBg?: string;
  onPress: () => void;
  onLongPress?: () => void;
}) {
  const { theme } = useTheme();
  const ink = onImageText();
  const edge = coverEdge(R);
  return (
    <Tap kind="card" radius={R} onPress={onPress} onLongPress={onLongPress} style={{ width: W }}>
      <View style={[styles.art, edge]}>
        <View style={[StyleSheet.absoluteFill, { borderRadius: R - (edge.borderWidth ?? 0), overflow: 'hidden', backgroundColor: iconBg ?? theme.colors.surface, alignItems: 'center', justifyContent: 'center' }]}>
          {thumb ? <SmartImage url={thumb} size={Math.round(H * PixelRatio.get())} style={StyleSheet.absoluteFill} /> : <Ionicons name={icon ?? 'musical-notes'} size={40} color={iconBg ? '#FFFFFF' : theme.colors.textSecondary} />}
          <View style={[styles.pill, onImagePill()]}>
            <Ionicons name="play" size={10} color={ink} />
            <Text numberOfLines={1} style={[styles.pillText, { color: ink }]}>{pill}</Text>
          </View>
        </View>
      </View>
      <Text numberOfLines={1} style={[styles.title, { color: theme.colors.text }]}>{title}</Text>
      {!!subtitle && <Text numberOfLines={1} style={[styles.sub, { color: theme.colors.textSecondary }]}>{subtitle}</Text>}
    </Tap>
  );
}

const styles = StyleSheet.create({
  art: { width: W, height: H, borderCurve: 'continuous' },
  pill: { position: 'absolute', left: 8, bottom: 8, maxWidth: W - 16, height: 26, flexDirection: 'row', alignItems: 'center', gap: 4, paddingHorizontal: 10, borderRadius: 13 },
  pillText: { fontSize: 11, fontWeight: '700', flexShrink: 1 },
  title: { fontSize: 13, fontWeight: '700', marginTop: 8, paddingHorizontal: 4 },
  sub: { fontSize: 11, marginTop: 1, paddingHorizontal: 4 },
});
