// Tall cover card (Home redesign, Serene style, Tyson 07/12): the cover fills the card, a pill at the top names the
// owner or artist, the big title and a small count sit at the bottom over a dark fade.
import React from 'react';
import { PixelRatio, StyleSheet, Text, View } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { Ionicons } from '@expo/vector-icons';
import { SmartImage } from '../Cover';
import { Tap } from '../Tap';
import { useTheme } from '../../theme/ThemeProvider';
import { coverEdge, onImagePill, onImageText } from './pill';

export const MEDIA_W = 210;
const H = 270;
const R = 26;

export function MediaCard({ title, top, topSub, count, thumb, dot, onPress, onTop, onLongPress, testID }: {
  onTop?: () => void; // tapping the pill (the artist) does this instead of the card's own action
  title: string;
  top: string; // pill line 1 (owner / artist)
  topSub?: string; // pill line 2
  count?: string; // small line above the title
  thumb?: string;
  dot?: string; // the pill's small round picture (falls back to the cover)
  onPress: () => void;
  onLongPress?: () => void;
  testID?: string;
}) {
  const { theme } = useTheme();
  const ink = onImageText();
  return (
    <Tap kind="card" radius={R} onPress={onPress} onLongPress={onLongPress} testID={testID} style={[styles.card, coverEdge(R)]}>
      <View style={[StyleSheet.absoluteFill, { borderRadius: R - (coverEdge(R).borderWidth ?? 0), overflow: 'hidden', backgroundColor: theme.colors.surface }]}>
        {thumb ? <SmartImage url={thumb} size={Math.round(H * PixelRatio.get())} style={StyleSheet.absoluteFill} /> : (
          <View style={[StyleSheet.absoluteFill, { alignItems: 'center', justifyContent: 'center' }]}>
            <Ionicons name="musical-notes" size={44} color={theme.colors.textSecondary} />
          </View>
        )}
        <LinearGradient colors={['rgba(0,0,0,0)', 'rgba(0,0,0,0.62)']} locations={[0.45, 1]} style={StyleSheet.absoluteFill} pointerEvents="none" />
        {(() => {
          const inner = (
            <>
              {(dot || thumb) ? <SmartImage url={(dot || thumb)!} size={80} style={styles.dot} /> : <View style={[styles.dot, { backgroundColor: theme.colors.skeleton }]} />}
              <View style={{ flex: 1, minWidth: 0 }}>
                <Text numberOfLines={1} style={[styles.pillTitle, { color: ink }]}>{top}</Text>
                {!!topSub && <Text numberOfLines={1} style={[styles.pillSub, { color: ink }]}>{topSub}</Text>}
              </View>
            </>
          );
          return onTop ? (
            <Tap kind="button" radius={20} onPress={onTop} hitSlop={6} accessibilityRole="button" accessibilityLabel={top} style={[styles.pill, onImagePill()]}>
              {inner}
            </Tap>
          ) : (
            <View style={[styles.pill, onImagePill()]}>{inner}</View>
          );
        })()}
        <View style={styles.bottom} pointerEvents="none">
          {!!count && <Text numberOfLines={1} style={styles.count}>{count}</Text>}
          <Text numberOfLines={2} style={styles.title}>{title}</Text>
        </View>
      </View>
    </Tap>
  );
}

const styles = StyleSheet.create({
  card: { width: MEDIA_W, height: H, borderCurve: 'continuous' },
  pill: { position: 'absolute', top: 10, left: 10, right: 10, flexDirection: 'row', alignItems: 'center', gap: 8, paddingVertical: 4, paddingLeft: 4, paddingRight: 10, borderRadius: 20 },
  dot: { width: 26, height: 26, borderRadius: 13 },
  pillTitle: { fontSize: 12, fontWeight: '700' },
  pillSub: { fontSize: 10, opacity: 0.75 },
  bottom: { position: 'absolute', left: 14, right: 14, bottom: 14 },
  count: { color: 'rgba(255,255,255,0.85)', fontSize: 11, fontWeight: '600' },
  title: { color: '#FFFFFF', fontSize: 19, fontWeight: '800', lineHeight: 22, marginTop: 2 },
});
