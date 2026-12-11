// A light frosted fill (11/12, Tyson): one soft blur, a thin wash of the theme's glass colour and the theme's own glass
// rim. Much cheaper than GlassFill (no lens, no stacked tint/gradient layers, no shadow), so it suits cards that repeat
// down a long list, like the posts on the Feed. Pop has no frost: it keeps GlassFill's outlined card.
// 11/12 (Tyson, ColorOS 17 dark): the edge vanished at the corners — a hairline border on a "continuous" corner gets
// shaved along the bend (Glass.tsx explains the same bug). The edge is now the glass's own rim, an inset shadow on a
// circular corner, so it reads as one even line and matches the glass beside it
import { usePerfFlags } from '../../debug/perfFlags';
import React from 'react';
import { Platform, StyleSheet, View } from 'react-native';
import { BlurView } from 'expo-blur';
import { useTheme } from '../../theme/ThemeProvider';
import { popMode } from '../../theme/pop';
import { isLightBg } from '../../theme/accents';
import { useGlassA11y } from '../../theme/a11y';
import { GlassFill } from '../Glass';
import { isLens, LENS, rimShadow } from '../glass/materials';

const EDGE = { borderCurve: 'circular' as const };

// wash: how much theme colour lies over the blur (default light; sheets with text use more). dark: force the dark tint
export function FrostFill({ radius, wash: washIn, dark }: { radius: number; wash?: number; dark?: boolean }) {
  const { theme } = useTheme();
  const a11y = useGlassA11y();
  const perf = usePerfFlags();
  if (popMode.on) return <GlassFill radius={radius} solid={0.45} slab />;
  const light = !dark && isLightBg(theme.colors.bg);
  const canBlur = Platform.OS === 'ios' && !a11y.reduceTransparency && perf.frostBlur; // Lab fps hunt
  const wash = canBlur ? washIn ?? (light ? 0.34 : 0.16) : light ? 0.9 : 0.8; // no blur: near solid so text stays readable
  const material = theme.glass.material ?? 'glow';
  const look = LENS[isLens(material) ? material : material === 'liquid' ? theme.glass.cardLook ?? 'ios' : 'glow'];
  const rimDark = dark || theme.colors.glassTint === 'dark';
  // the theme's rim, plus a hair line all round so the shape always shows over a black page
  const hair = rimDark ? `inset 0px 0px 0px 1px rgba(255,255,255,${a11y.moreContrast ? 0.4 : 0.14})` : 'inset 0px 0px 0px 1px rgba(0,0,0,0.08)';
  const rim = [rimShadow(look.rim, rimDark), hair].filter(Boolean).join(', ');
  return (
    <View pointerEvents="none" style={[StyleSheet.absoluteFill, EDGE, { borderRadius: radius, overflow: 'hidden' }]}>
      {canBlur && <BlurView intensity={18} tint={light ? 'light' : 'dark'} style={StyleSheet.absoluteFill} />}
      <View style={[StyleSheet.absoluteFill, { backgroundColor: dark ? `rgba(20,20,24,${wash})` : `rgba(${theme.colors.glassRgb},${wash})` }]} />
      <View style={[StyleSheet.absoluteFill, EDGE, { borderRadius: radius, boxShadow: rim }]} />
    </View>
  );
}
