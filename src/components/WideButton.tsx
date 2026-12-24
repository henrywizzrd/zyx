// The main button inside a page (Updates, Import): full width, ink on paper. quiet: the second choice, a grey fill
import React from 'react';
import { ActivityIndicator, type StyleProp, type ViewStyle } from 'react-native';
import { useTheme } from '../theme/ThemeProvider';
import { isLightBg } from '../theme/accents';
import { skinMode } from '../theme/skin';
import { Tap } from './Tap';
import { Text } from './T';

export function WideButton({ label, onPress, quiet, busy, disabled, style }: { label: string; onPress: () => void; quiet?: boolean; busy?: boolean; disabled?: boolean; style?: StyleProp<ViewStyle> }) {
  const { theme } = useTheme();
  const { text, bg, border } = theme.colors;
  const pop = theme.style === 'pop';
  const light = isLightBg(bg);
  const r = pop ? 12 : 25;
  const ink = quiet ? text : light ? '#FFFFFF' : '#111111';
  return (
    <Tap
      kind="button"
      radius={r}
      haptic="light"
      disabled={disabled || busy}
      onPress={onPress}
      accessibilityLabel={label}
      style={[
        { height: 50, borderRadius: r, borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center', paddingHorizontal: 16, opacity: disabled ? 0.5 : 1 },
        { backgroundColor: quiet ? (skinMode.id === 'material' ? skinMode.look.dn : light ? '#E3E4E9' : '#2B2C32') : text },
        pop && { borderWidth: 2, borderColor: border },
        style,
      ]}
    >
      {busy ? <ActivityIndicator color={ink} /> : <Text numberOfLines={1} adjustsFontSizeToFit minimumFontScale={0.8} style={{ color: ink, fontSize: 16, fontWeight: '600' }}>{label}</Text>}
    </Tap>
  );
}
