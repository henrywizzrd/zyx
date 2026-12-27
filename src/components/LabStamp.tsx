// ZYX Lab only (25/12, Tyson): which code is running, in three tiny lines left of the avatar on Home:
//   ver1.5.1  the installed build's version
//   13.52 pm  when the running update was published (its day, 24/12, once that is not today)
//   3b453e8   the commit it was made from; b697 (the build's number) while no update has replaced the build's own code
import React from 'react';
import { Platform, StyleSheet, View } from 'react-native';
import { IS_LAB } from '../data/variant';
import { useTheme } from '../theme/ThemeProvider';
import { Text } from './T';

type Stamp = { version: string; at: Date | null; code: string };
function read(): Stamp | null {
  if (!IS_LAB || Platform.OS === 'web') return null;
  try {
    const A = require('expo-application') as typeof import('expo-application');
    const U = require('expo-updates') as typeof import('expo-updates');
    // `commit` is put there by scripts/ci/lab-publish.js; the code inside a build does not have it
    const commit = (U.manifest as { extra?: { commit?: string | null } } | null)?.extra?.commit;
    return { version: A.nativeApplicationVersion ?? '', at: U.createdAt ?? null, code: commit ? commit.slice(0, 7) : `b${A.nativeBuildVersion ?? '?'}` };
  } catch {
    return null;
  }
}
const STAMP = read();
const two = (n: number) => String(n).padStart(2, '0');
function when(d: Date) {
  const now = new Date();
  return d.toDateString() === now.toDateString() ? `${two(d.getHours())}.${two(d.getMinutes())} ${d.getHours() < 12 ? 'am' : 'pm'}` : `${two(d.getDate())}/${two(d.getMonth() + 1)}`;
}

// Hangs left of what it wraps and takes no room, so the header keeps its layout
export function LabStamp({ children }: { children: React.ReactNode }) {
  const { theme } = useTheme();
  if (!STAMP) return <>{children}</>;
  const lines = [`ver${STAMP.version}`, STAMP.at ? when(STAMP.at) : '', STAMP.code].filter(Boolean);
  return (
    <View>
      <View pointerEvents="none" accessible accessibilityLabel={`ZYX Lab ${lines.join(', ')}`} style={styles.box}>
        {lines.map((l, i) => (
          <Text key={i} numberOfLines={1} allowFontScaling={false} style={[styles.line, { color: i && theme.style !== 'paper' ? theme.colors.textSecondary : theme.colors.text }, theme.style === 'paper' && { textShadowColor: 'rgba(8,24,34,0.9)', textShadowRadius: 3, textShadowOffset: { width: 0, height: 0 } }]}>{l}</Text>
        ))}
      </View>
      {children}
    </View>
  );
}

const styles = StyleSheet.create({
  box: { position: 'absolute', right: '100%', top: 0, bottom: 0, marginRight: 4, width: 42, alignItems: 'flex-end', justifyContent: 'center' },
  line: { fontSize: 8.5, lineHeight: 11, fontWeight: '600', fontVariant: ['tabular-nums'] },
});
