// The one main button of a page that is longer than the screen: it stands above the dock and the page scrolls under it
// (Appearance and Player, 25/12). quiet: there is nothing to do right now (the look is already in use)
import React from 'react';
import { View, type GestureResponderEvent } from 'react-native';
import { useTheme } from '../theme/ThemeProvider';
import { isLightBg } from '../theme/accents';
import { skinMode } from '../theme/skin';
import { useContentInsets } from './FloatingDock';
import { Tap } from './Tap';
import { Text } from './T';

export function StickyButton({ label, quiet, onPress }: { label: string; quiet?: boolean; onPress: (e: GestureResponderEvent) => void }) {
  const { theme } = useTheme();
  const pad = useContentInsets();
  const { text, bg, textSecondary, border } = theme.colors;
  const pop = theme.style === 'pop';
  const light = isLightBg(bg);
  const r = pop ? 14 : 25;
  return (
    <View pointerEvents="box-none" style={{ position: 'absolute', left: 0, right: 0, bottom: pad.bottom + pad.endPadding, paddingHorizontal: 20, alignItems: 'center' }}>
      <Tap
        kind="button"
        radius={r}
        haptic="light"
        disabled={quiet}
        onPress={onPress}
        accessibilityLabel={label}
        accessibilityState={{ disabled: !!quiet }}
        style={[
          { height: 50, width: '100%', maxWidth: 480, borderRadius: r, borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center', paddingHorizontal: 16 },
          // solid on purpose: the options scroll by underneath
          { backgroundColor: quiet ? (skinMode.id === 'material' ? skinMode.look.dn : light ? '#E3E4E9' : '#2B2C32') : text },
          pop && { borderWidth: 2, borderColor: border },
        ]}
      >
        <Text numberOfLines={1} adjustsFontSizeToFit minimumFontScale={0.8} style={{ color: quiet ? textSecondary : light ? '#FFFFFF' : '#111111', fontSize: 16, fontWeight: '600' }}>{label}</Text>
      </Tap>
    </View>
  );
}
