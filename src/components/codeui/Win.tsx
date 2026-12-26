// The window of the Code theme (26/12, Tyson; approved mocks "zyx-theme-code-*"): a dark block with a thin edge, 14 pt
// corners and a title bar that says where you are as a path (~/playlists). `on`: the one window a page is about has an
// edge that runs from mint over green to sky.
import React from 'react';
import { StyleSheet, View, type StyleProp, type TextStyle, type ViewStyle } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { Ionicons } from '@expo/vector-icons';
import { CODE, isCode } from '../../theme/skin';
import { Text } from '../T';
import { Tap } from '../Tap';

export { CODE, isCode };
export const MONO = { fontFamily: 'ZyxCode', fontWeight: 'normal' } as const;
export type IconName = React.ComponentProps<typeof Ionicons>['name'];
export const BAR_H = 42;
export const WIN_GAP = 8;

// "Recently played" -> recently-played. Vietnamese letters stay: a path may hold them
export const slug = (s: string) => s.trim().toLowerCase().replace(/[^\p{L}\p{N}]+/gu, '-').replace(/^-+|-+$/g, '');

export function Path({ name, size = 14, style }: { name: string; size?: number; style?: StyleProp<TextStyle> }) {
  return (
    <Text numberOfLines={1} style={[{ color: '#F1F7FA', fontSize: size, flexShrink: 1 }, MONO, style]}>
      <Text style={[{ color: CODE.green, fontSize: size }, MONO]}>~/</Text>
      {slug(name)}
    </Text>
  );
}

// The block itself; lies under a window's content
export function WinFill({ on, radius = CODE.r }: { on?: boolean; radius?: number }) {
  if (!on) return <View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderRadius: radius, backgroundColor: CODE.win, borderWidth: 1, borderColor: CODE.edge }]} />;
  return (
    <LinearGradient pointerEvents="none" colors={[CODE.mint, CODE.green, CODE.sky]} locations={[0, 0.45, 1]} start={{ x: 0, y: 0 }} end={{ x: 1, y: 1 }} style={[StyleSheet.absoluteFill, { borderRadius: radius, overflow: 'hidden' }]}>
      <View style={{ position: 'absolute', left: 1.5, top: 1.5, right: 1.5, bottom: 1.5, borderRadius: radius - 1.5, backgroundColor: CODE.win }} />
    </LinearGradient>
  );
}

export function WinBar({ name, icon, right, onPress }: { name: string; icon?: IconName; right?: React.ReactNode; onPress?: () => void }) {
  const title = (
    <>
      {icon ? <Ionicons name={icon} size={18} color={CODE.mint} /> : null}
      <Path name={name} />
    </>
  );
  return (
    <View style={styles.bar}>
      {onPress ? (
        <Tap kind="row" radius={10} onPress={onPress} accessibilityRole="button" accessibilityLabel={name} style={styles.name}>{title}</Tap>
      ) : (
        <View accessible accessibilityRole="header" accessibilityLabel={name} style={styles.name}>{title}</View>
      )}
      {right}
    </View>
  );
}

export function Win({ name, icon, right, onPress, on, style, body, children }: {
  name?: string; icon?: IconName; right?: React.ReactNode; onPress?: () => void; on?: boolean; style?: StyleProp<ViewStyle>; body?: StyleProp<ViewStyle>; children?: React.ReactNode;
}) {
  return (
    <View style={style}>
      <WinFill on={on} />
      {name ? <WinBar name={name} icon={icon} right={right} onPress={onPress} /> : null}
      {body ? <View style={body}>{children}</View> : children}
    </View>
  );
}

// The square button beside a window or in a row of them; the picked one is mint
export function Sq({ icon, on, onPress, label, size = 42, children }: { icon?: IconName; on?: boolean; onPress: () => void; label: string; size?: number; children?: React.ReactNode }) {
  return (
    <Tap kind="button" radius={12} haptic="select" onPress={onPress} hitSlop={4} accessibilityLabel={label} accessibilityState={{ selected: on }} style={[styles.sq, { width: size, height: size }, on ? { backgroundColor: CODE.mint } : { backgroundColor: CODE.block, borderWidth: 1, borderColor: CODE.blockEdge }]}>
      {children ?? <Ionicons name={icon!} size={Math.round(size * 0.48)} color={on ? CODE.ink : '#F1F7FA'} />}
    </Tap>
  );
}

// A small graph made of dots, the way a system monitor in a terminal draws one. v: 0..1 per column
export const Dots = React.memo(function Dots({ v, rows = 10, step = 9, rise = 7 }: { v: number[]; rows?: number; step?: number; rise?: number }) {
  const { default: Svg, Path: P } = require('react-native-svg') as typeof import('react-native-svg');
  const r = Math.min(step, rise) * 0.33;
  const paths: Record<string, string> = {};
  v.forEach((h, i) => {
    const full = h > 0 ? Math.max(1, Math.round(h * rows)) : 0;
    for (let k = 0; k < rows; k++) {
      const t = k / rows;
      const c = k < full ? (t < 0.4 ? CODE.green : t < 0.75 ? CODE.mint : CODE.sky) : '#24344F';
      const x = i * step + step / 2;
      const y = (rows - 1 - k) * rise + rise / 2;
      paths[c] = `${paths[c] ?? ''}M${(x - r).toFixed(1)} ${y}a${r} ${r} 0 1 0 ${2 * r} 0a${r} ${r} 0 1 0 ${-2 * r} 0`;
    }
  });
  return (
    <Svg width={v.length * step} height={rows * rise}>
      {Object.entries(paths).map(([c, d]) => <P key={c} d={d} fill={c} />)}
    </Svg>
  );
});

const styles = StyleSheet.create({
  bar: { height: BAR_H, flexDirection: 'row', alignItems: 'center', gap: 9, paddingHorizontal: 13 },
  name: { flex: 1, height: BAR_H, flexDirection: 'row', alignItems: 'center', gap: 9 },
  sq: { borderRadius: 12, alignItems: 'center', justifyContent: 'center' },
});
