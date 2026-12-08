// The shared top row of every tab (08/12 design): Alex on the left, the title (or Home's Song / Feed switch) in the
// middle, one action on the right. It floats over the page, so it stays put while the list scrolls under it.
import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { useTheme } from '../theme/ThemeProvider';
import { popMode } from '../theme/pop';
import { Ionicons } from '@expo/vector-icons';
import { AlexButton } from './AlexMessage';
import { GlassFill, glassShadow } from './Glass';
import { Tap } from './Tap';

export const HEADER_H = 52;
export const HEADER_SIDE = 16 + 48 + 8; // room each side keeps for Alex / the action

export function TabHeader({ top, title, right, center }: { top: number; title?: string; right?: React.ReactNode; center?: React.ReactNode }) {
  const { theme } = useTheme();
  return (
    <View pointerEvents="box-none" style={[styles.row, { top }]}>
      {/* the title is centred on the screen, whatever the widths of the two sides */}
      <View pointerEvents="box-none" style={styles.center}>
        {center ?? (
          <Text numberOfLines={1} accessibilityRole="header" style={[styles.title, { color: popMode.on ? popMode.ink : theme.colors.text }]}>
            {title}
          </Text>
        )}
      </View>
      <AlexButton size={44} />
      <View style={{ flex: 1 }} />
      <View>{right}</View>
    </View>
  );
}

const styles = StyleSheet.create({
  row: { position: 'absolute', left: 16, right: 16, height: HEADER_H, flexDirection: 'row', alignItems: 'center', zIndex: 20 },
  center: { position: 'absolute', left: 0, right: 0, top: 0, bottom: 0, alignItems: 'center', justifyContent: 'center' },
  title: { fontSize: 20, fontWeight: '800' },
});

// A round glass button for the right side of the header (Library's filter, Live's options)
export function HeaderCircle({ icon, label, onPress, active }: { icon: React.ComponentProps<typeof Ionicons>['name']; label: string; onPress: () => void; active?: boolean }) {
  const { theme } = useTheme();
  const dark = theme.colors.glassTint === 'dark';
  return (
    <Tap kind="button" radius={22} haptic="select" onPress={onPress} hitSlop={6} accessibilityLabel={label} style={[circle.btn, glassShadow(0.6, !dark)]}>
      <GlassFill radius={22} solid={0.5} slab dock />
      <Ionicons name={icon} size={21} color={active ? theme.colors.accentText : theme.colors.text} />
    </Tap>
  );
}
const circle = StyleSheet.create({ btn: { width: 44, height: 44, borderRadius: 22, alignItems: 'center', justifyContent: 'center', overflow: 'hidden' } });
