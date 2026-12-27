// Plain sheets of paper with a waved upper edge (the Paper style): the lyric sheets, and the queue whose songs lie each on a
// sheet of its own, deeper and darker downwards (27/12, Tyson: Queue A of the mock).
import React, { useMemo } from 'react';
import { Image, View } from 'react-native';
import Svg, { Path } from 'react-native-svg';
import { PAPER, type PaperScene } from '../../theme/skin';
import { PAPER_IMG } from './layers';
import { Mark, usePaperStageClock } from './Scene';

const edge = (n: number, w: number) => {
  let d = '';
  for (let x = 0; x <= w + 8; x += 8) d += `${d ? 'L' : 'M'}${x} ${(14 + Math.sin(x * 0.017 + n * 2.1) * 6 + Math.sin(x * 0.038 + n * 3.7) * 3).toFixed(1)}`;
  return d;
};
export const Paper = React.memo(function Paper({ n, w, h, color }: { n: number; w: number; h: number; color: string }) {
  const d = useMemo(() => edge(n, w), [n, w]);
  const shape = `${d}V40H0Z`; // the edge ends past the screen, so no gap is left at the right
  return (
    <>
      <View style={{ position: 'absolute', left: 0, right: 0, top: 39, height: Math.max(0, h - 39), backgroundColor: color }} />
      <Svg width={w} height={48} viewBox={`0 -8 ${w} 48`} style={{ position: 'absolute', top: -8 }}>
        <Path d={shape} transform="translate(0,-7)" fill="#000000" fillOpacity={0.13} />
        <Path d={shape} transform="translate(0,-3)" fill="#000000" fillOpacity={0.33} />
        <Path d={shape} fill={color} />
        <Path d={d} fill="none" stroke="#FFFAF0" strokeOpacity={0.5} strokeWidth={0.9} />
      </Svg>
    </>
  );
});

// The lower edge of a sheet that others go under: its colour down to a wave, and the shadow it throws
export const PaperHem = React.memo(function PaperHem({ w, color }: { w: number; color: string }) {
  const d = useMemo(() => edge(2, w), [w]);
  const shape = `${d}V0H0Z`;
  return (
    <Svg width={w} height={34} viewBox={`0 0 ${w} 34`}>
      <Path d={shape} transform="translate(0,7)" fill="#000000" fillOpacity={0.13} />
      <Path d={shape} transform="translate(0,3)" fill="#000000" fillOpacity={0.3} />
      <Path d={shape} fill={color} />
      <Path d={d} fill="none" stroke="#FFFAF0" strokeOpacity={0.5} strokeWidth={0.9} />
    </Svg>
  );
});

export const NOW_H = 112; // the sheet of the song that plays
export const STEP = 72; // from one song's sheet to the next
export const ROW = 50; // the song on it: the cover, and the remove button beside it
export const INTO = 23; // where the song starts, below its sheet's edge
export const queueColor = (scene: PaperScene, i: number) => PAPER[scene].deep[Math.min(6, i)];

// The edge of sheet i. The first ones have a colour each; from the darkest on only the edge itself has to be drawn, and that
// is one of four small pictures, so a queue of hundreds costs next to nothing
export const QueueEdge = React.memo(function QueueEdge({ scene, i, w, top, h }: { scene: PaperScene; i: number; w: number; top: number; h: number }) {
  return (
    <View pointerEvents="none" style={{ position: 'absolute', left: 0, width: w, top, height: h }}>
      {i <= 6 ? <Paper n={i * 3 + 2} w={w} h={h} color={queueColor(scene, i)} /> : <Image source={PAPER_IMG[`edge-${i % 4}`]} fadeDuration={0} resizeMode="stretch" style={{ position: 'absolute', left: 0, top: -8, width: w, height: 28.8 }} />}
    </View>
  );
});

// Everything the songs lie on. It stays where it is while a song is held and moved: the depth belongs to the place, not to
// the song. songs: how many sheets after the one that plays
export const QueueSheets = React.memo(function QueueSheets({ scene, w, songs, now, on }: { scene: PaperScene; w: number; songs: number; now: boolean; on: boolean }) {
  const t = usePaperStageClock(on && now);
  return (
    <>
      <QueueEdge scene={scene} i={1} w={w} top={0} h={NOW_H + 40} />
      {now ? (
        <View pointerEvents="none" style={{ position: 'absolute', right: 26, top: NOW_H - 58 }}>
          <Mark scene={scene} w={78} t={t} />
        </View>
      ) : null}
      {Array.from({ length: songs }, (_, i) => (
        <QueueEdge key={i} scene={scene} i={i + 2} w={w} top={NOW_H + i * STEP} h={STEP + 40} />
      ))}
    </>
  );
});
