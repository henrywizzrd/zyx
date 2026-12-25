// The "Offline" notice at the top of the screen: slides in when the network is lost. After 3 s it shrinks to a small mark
// under the status bar (25/12, Tyson: it lay over the logo and the page titles the whole time), and both leave when the
// network is back
import React, { useEffect } from 'react';
import { StyleSheet, View } from 'react-native';
import { Text } from './T';
import Animated, { useAnimatedStyle, useSharedValue, withDelay, withTiming } from 'react-native-reanimated';
import { Ionicons } from '@expo/vector-icons';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useTheme } from '../theme/ThemeProvider';
import { useT } from '../i18n';
import { useOffline } from '../data/net';
import { glassShadow } from './Glass';
import { FrostFill } from './kit/FrostFill';

import { EASE_OUT as EASE } from '../theme/motion';

const STAY = 3000;

export function OfflineBanner() {
  const offline = useOffline();
  const { theme } = useTheme();
  const t = useT();
  const insets = useSafeAreaInsets();
  const v = useSharedValue(0); // on screen
  const small = useSharedValue(0); // 0: the sentence, 1: the mark
  useEffect(() => {
    v.value = withTiming(offline ? 1 : 0, { duration: offline ? 260 : 200, easing: EASE });
    if (!offline) return;
    small.value = 0;
    small.value = withDelay(STAY, withTiming(1, { duration: 260, easing: EASE }));
  }, [offline]); // eslint-disable-line react-hooks/exhaustive-deps
  const st = useAnimatedStyle(() => ({ opacity: v.value * (1 - small.value), transform: [{ translateY: (1 - v.value) * -16 - small.value * 18 }, { scale: (0.96 + 0.04 * v.value) * (1 - 0.35 * small.value) }] }));
  const mark = useAnimatedStyle(() => ({ opacity: v.value * small.value, transform: [{ scale: 0.8 + 0.2 * small.value }] }));
  return (
    <View pointerEvents="none" style={[StyleSheet.absoluteFill, { zIndex: 40 }]}>
      <Animated.View style={[styles.pill, { top: insets.top + 6 }, glassShadow(0.8, theme.colors.glassTint !== 'dark'), st]}>
        <FrostFill radius={16} wash={0.75} />
        <Ionicons name="cloud-offline-outline" size={15} color={theme.colors.text} />
        <Text style={{ color: theme.colors.text, fontSize: 13, fontWeight: '600' }}>{t('offline.banner')}</Text>
      </Animated.View>
      <Animated.View accessibilityElementsHidden importantForAccessibility="no-hide-descendants" style={[styles.mark, { top: Math.max(2, insets.top - 8) }, mark]}>
        <FrostFill radius={10} wash={0.75} />
        <Ionicons name="cloud-offline-outline" size={12} color={theme.colors.text} />
      </Animated.View>
    </View>
  );
}

const styles = StyleSheet.create({
  pill: { position: 'absolute', alignSelf: 'center', flexDirection: 'row', alignItems: 'center', gap: 8, paddingHorizontal: 14, height: 32, borderRadius: 16, borderCurve: 'continuous' },
  mark: { position: 'absolute', alignSelf: 'center', width: 32, height: 20, borderRadius: 10, borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center' },
});
