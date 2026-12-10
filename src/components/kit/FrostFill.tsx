// A light frosted fill (11/12, Tyson): one soft blur, a thin wash of the theme's glass colour and a hairline edge.
// Much cheaper than GlassFill (no lens, no stacked tint/gradient/rim layers, no shadow), so it suits cards that repeat
// down a long list, like the posts on the Feed. Pop has no frost: it keeps GlassFill's outlined card
import React from 'react';
import { Platform, StyleSheet, View } from 'react-native';
import { BlurView } from 'expo-blur';
import { useTheme } from '../../theme/ThemeProvider';
import { popMode } from '../../theme/pop';
import { isLightBg } from '../../theme/accents';
import { useGlassA11y } from '../../theme/a11y';
import { GlassFill } from '../Glass';

// wash: how much theme colour lies over the blur (default light; sheets with text use more). dark: force the dark tint
export function FrostFill({ radius, wash: washIn, dark }: { radius: number; wash?: number; dark?: boolean }) {
  const { theme } = useTheme();
  const a11y = useGlassA11y();
  if (popMode.on) return <GlassFill radius={radius} solid={0.45} slab />;
  const light = !dark && isLightBg(theme.colors.bg);
  const canBlur = Platform.OS === 'ios' && !a11y.reduceTransparency;
  const wash = canBlur ? washIn ?? (light ? 0.34 : 0.16) : light ? 0.9 : 0.8; // no blur: near solid so text stays readable
  return (
    <View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderRadius: radius, borderCurve: 'continuous', overflow: 'hidden' }]}>
      {canBlur && <BlurView intensity={18} tint={light ? 'light' : 'dark'} style={StyleSheet.absoluteFill} />}
      <View
        style={[
          StyleSheet.absoluteFill,
          {
            borderRadius: radius,
            borderCurve: 'continuous',
            backgroundColor: dark ? `rgba(20,20,24,${wash})` : `rgba(${theme.colors.glassRgb},${wash})`,
            borderWidth: StyleSheet.hairlineWidth,
            borderColor: light ? 'rgba(0,0,0,0.08)' : `rgba(255,255,255,${a11y.moreContrast ? 0.35 : 0.16})`,
          },
        ]}
      />
    </View>
  );
}
