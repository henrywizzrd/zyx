// The app's BlurView for layers behind and inside popups (11/12). Glass and Pop get the real blur; Dot and Material are
// flat styles with no blur anywhere, so there the same place is a plain layer:
//   scrim (default)  a light dim, for the page behind an open popup
//   panel            a solid surface, for a sheet that used blur as its own material
//   none             nothing at all, for a soft edge or a motion veil
import React from 'react';
import { View } from 'react-native';
import { BlurView as ExpoBlurView } from 'expo-blur';
import { skinMode } from '../../theme/skin';

type Props = React.ComponentProps<typeof ExpoBlurView> & { flat?: 'scrim' | 'panel' | 'none' };

export function BlurView({ flat = 'scrim', ...props }: Props) {
  if (!skinMode.id) return <ExpoBlurView {...props} />;
  if (flat === 'none') return null;
  const dark = props.tint === 'dark';
  const backgroundColor = flat === 'panel' ? (dark ? skinMode.look.panelDark : skinMode.look.float) : dark ? 'rgba(0,0,0,0.3)' : 'rgba(0,0,0,0.14)';
  return <View pointerEvents="none" style={[props.style, { backgroundColor }]} />;
}
