// The fill of the two flat styles, Dot and Material (src/theme/skin.ts): one solid colour and, for Dot, a static
// shadow that makes the surface look raised or pressed in. No blur and nothing read from behind, so it costs the
// same whether the page is still or scrolling.
//   up     cards, buttons, rows            dn   fields, switch tracks, wells
//   float  dock and mini player            dark on a photo (back button on a cover)
import React from 'react';
import { StyleSheet, View } from 'react-native';
import { skinMode } from '../../theme/skin';

export type SkinKind = 'up' | 'dn' | 'float';
export function SkinFill({ radius, kind = 'up', dark }: { radius: number; kind?: SkinKind; dark?: boolean }) {
  const l = skinMode.look;
  const backgroundColor = dark ? l.onImage : kind === 'dn' ? l.dn : kind === 'float' ? l.float : l.up;
  const boxShadow = dark ? undefined : kind === 'dn' ? l.dnShadow : kind === 'float' ? l.floatShadow : l.upShadow;
  return <View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderRadius: radius, borderCurve: 'circular', backgroundColor, boxShadow }]} />;
}
