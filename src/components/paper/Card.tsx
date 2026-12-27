// A card of the Paper style: one coloured paper with two more waves of itself pasted on (one picture without a colour of its
// own, laid over the card's colour). tone: which of the scene's four papers; a page gives it to its cards with PaperTone
import React, { createContext, useContext } from 'react';
import { Image, StyleSheet, View } from 'react-native';
import { PAPER, PAPER_EDGE, skinMode } from '../../theme/skin';
import { PAPER_IMG } from './layers';

export const PaperTone = createContext<number | null>(null);
export function PaperCard({ radius }: { radius: number }) {
  const n = useContext(PaperTone);
  const tone = PAPER[skinMode.look.scene ?? 'sea'].tones[(n ?? 0) % 4];
  return (
    <View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderRadius: radius, boxShadow: PAPER_EDGE }]}>
      <View style={[StyleSheet.absoluteFill, { borderRadius: radius, overflow: 'hidden', backgroundColor: tone }]}>
        <Image source={PAPER_IMG.card} fadeDuration={0} resizeMode="stretch" style={{ position: 'absolute', left: 0, top: 0, width: '100%', height: '100%', transform: [{ scaleX: (n ?? 0) % 2 ? -1 : 1 }] }} />
      </View>
      <View style={[StyleSheet.absoluteFill, { borderRadius: radius, borderWidth: 1, borderColor: 'rgba(255,250,240,0.4)' }]} />
    </View>
  );
}
