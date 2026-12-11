// Alex without Skia (11/12, Tyson): two flat drawings of the same mascot.
//   AlexPixel  the ball built from a 13 × 13 grid of dots, for the Dot style
//   Alex2D     three flat colours, for the Material style and for phones too weak for the 3D ball
// Eyes are two dots thick everywhere: upright bars when he is calm, arches when happy, flat bars when sleepy or sad.
import React from 'react';
import { View, type ViewStyle } from 'react-native';
import Svg, { Circle, Ellipse, Path, Rect } from 'react-native-svg';
import type { AlexMood } from '../data/alex';

const RED = '#E0342A';
const DARK = '#B92219';
const LIGHT = '#FF6A5E';
type Face = 'calm' | 'happy' | 'flat';
const faceOf = (m: AlexMood): Face => (m === 'happy' ? 'happy' : m === 'open' ? 'calm' : 'flat');

const N = 13;
const arch = (o: number) => [[4, o + 1], [4, o + 2], [5, o], [5, o + 1], [5, o + 2], [5, o + 3], [6, o], [6, o + 3]];
const bar = (o: number) => [[6, o], [6, o + 1], [6, o + 2], [6, o + 3], [7, o], [7, o + 1], [7, o + 2], [7, o + 3]];
const tall = (o: number) => [4, 5, 6, 7].flatMap((r) => [[r, o + 1], [r, o + 2]]);
const EYES: Record<Face, Set<string>> = {
  calm: new Set([...tall(2), ...tall(7)].map(([r, c]) => `${r},${c}`)),
  happy: new Set([...arch(2), ...arch(7)].map(([r, c]) => `${r},${c}`)),
  flat: new Set([...bar(2), ...bar(7)].map(([r, c]) => `${r},${c}`)),
};

// dark: on a dark page the eyes are white dots; on a light page they are ink, so they do not melt into the gaps
export const AlexPixel = React.memo(function AlexPixel({ size, mood = 'open', dark, style }: { size: number; mood?: AlexMood; dark?: boolean; style?: ViewStyle }) {
  const eyes = EYES[faceOf(mood)];
  const mid = (N - 1) / 2;
  const dots: React.ReactNode[] = [];
  for (let r = 0; r < N; r++) {
    for (let c = 0; c < N; c++) {
      const d = Math.hypot(r - mid, c - mid);
      if (d > 6.2) continue;
      const eye = eyes.has(`${r},${c}`);
      const fill = eye ? (dark ? '#FFFFFF' : '#0E0E0E') : (r - 2.4) ** 2 + (c - 3.4) ** 2 < 2.3 ? LIGHT : d > 5.3 && r + c > 13 ? DARK : RED;
      dots.push(<Circle key={`${r}-${c}`} cx={c + 0.5} cy={r + 0.5} r={0.4} fill={fill} />);
    }
  }
  return (
    <View style={[{ width: size, height: size }, style]}>
      <Svg width={size} height={size} viewBox={`0 0 ${N} ${N}`}>
        {dots}
      </Svg>
    </View>
  );
});

export const Alex2D = React.memo(function Alex2D({ size, mood = 'open', style }: { size: number; mood?: AlexMood; style?: ViewStyle }) {
  const f = faceOf(mood);
  const stroke = { fill: 'none', stroke: '#FFFFFF', strokeWidth: 4.5, strokeLinecap: 'round' as const };
  return (
    <View style={[{ width: size, height: size }, style]}>
      <Svg width={size} height={size} viewBox="0 0 100 100">
        <Circle cx={50} cy={50} r={46} fill={RED} />
        <Path d="M50 96a46 46 0 0 0 44-59A52 52 0 0 1 22 86a46 46 0 0 0 28 10z" fill={DARK} />
        <Ellipse cx={34} cy={27} rx={13} ry={8} fill={LIGHT} transform="rotate(-28 34 27)" />
        {f === 'calm' && (
          <>
            <Rect x={34} y={41} width={8} height={18} rx={4} fill="#FFFFFF" />
            <Rect x={58} y={41} width={8} height={18} rx={4} fill="#FFFFFF" />
          </>
        )}
        {f === 'happy' && (
          <>
            <Path d="M31 54 Q38 42 45 54" {...stroke} />
            <Path d="M55 54 Q62 42 69 54" {...stroke} />
          </>
        )}
        {f === 'flat' && (
          <>
            <Path d="M31 54 H45" {...stroke} />
            <Path d="M55 54 H69" {...stroke} />
          </>
        )}
      </Svg>
    </View>
  );
});
