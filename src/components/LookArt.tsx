// The small drawings of Appearance and Settings (25/12, Tyson; approved mocks "zyx-theme-page" and "zyx-settings"): a
// phone reduced to blocks and lines. No text and no pictures of the app, so a drawing can follow every option while it is
// being tried, and a new option needs no new screenshot.
//   HomeArt    a page in one style: cover, two lines, two cards, the mini player and the dock
//   PlayerArt  one player look
import React from 'react';
import type { SearchLayout } from './search/layout';
import { Image, View } from 'react-native';
import Svg, { Circle, ClipPath, Defs, Ellipse, G, Path, Rect } from 'react-native-svg';
import { themeWith, type Look } from '../theme/ThemeProvider';
import { POP_SHADOW_OFFSET } from '../theme/pop';
import type { PlayerLook, Theme } from '../theme/types';
import { CODE } from '../theme/skin';
import { isLightBg } from '../theme/accents';
import { PaperArt } from './paper/Scene';

const SCENES = {
  ice: [require('../../assets/cartoon/bg-ice-light.jpg'), require('../../assets/cartoon/bg-ice-dark.jpg')],
  night: [require('../../assets/cartoon/bg-night-light.jpg'), require('../../assets/cartoon/bg-night-dark.jpg')],
} as const;

// '#RRGGBB' or 'rgba(…)' → svg fill and its opacity (react-native-svg on Android ignores the alpha of some rgba strings)
function paint(c: string): { fill: string; fillOpacity: number } {
  const m = /^rgba?\(([^)]+)\)$/.exec(c);
  if (!m) return { fill: c, fillOpacity: 1 };
  const p = m[1].split(',').map(Number);
  return { fill: `rgb(${p[0]},${p[1]},${p[2]})`, fillOpacity: p[3] ?? 1 };
}

const LINE = { thin: 0.9, bold: 1.4, chunky: 2 } as const;

// quiet: the cover stays grey (Settings, where the drawing only says which style is on)
// Code: windows over the map — playlists beside the hours, a list, the taskbar
const CodeArt = ({ width, height, radius }: { width: number; height: number; radius: number }) => {
  const H = (100 * height) / width;
  const win = (x: number, y: number, w: number, h: number, on?: boolean) => <Rect key={`${x}-${y}`} x={x} y={y} width={w} height={h} rx={5} fill={CODE.win} stroke={on ? CODE.mint : CODE.edge} strokeWidth={on ? 1.2 : 0.8} />;
  const bit = (x: number, y: number, w: number, h: number, c: string, r = 1.6) => <Rect key={`b${x}-${y}`} x={x} y={y} width={w} height={h} rx={r} fill={c} />;
  const listH = H - 27 - 19 - 78 - 8;
  return (
    <View style={{ width, height, borderRadius: radius, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: '#0B1C2A' }}>
      <Svg width={width} height={height} viewBox={`0 0 100 ${H}`}>
        {[14, 24, 34, 44, 54, 64].map((r, i) => <Ellipse key={r} cx={82} cy={H * 0.6} rx={r} ry={r * 1.25} fill="none" stroke={i % 3 ? CODE.green : CODE.mint} strokeOpacity={i % 3 ? 0.45 : 0.8} strokeWidth={0.7} />)}
        {[10, 20, 30, 40].map((r) => <Ellipse key={`t${r}`} cx={6} cy={4} rx={r * 1.4} ry={r} fill="none" stroke={CODE.green} strokeOpacity={0.5} strokeWidth={0.7} />)}
        {win(5, 20, 55, 54, true)}
        {win(63, 20, 32, 54)}
        {bit(10, 25, 18, 3, CODE.mint)}
        {[0, 1, 2, 3, 4, 5].map((i) => bit(10 + (i % 3) * 16, 33 + (i > 2 ? 16 : 0), 13, 13, ['#5B3CC4', CODE.sky, '#E0905F', CODE.green, '#3A6EA5', '#C9708A'][i], 3))}
        {bit(68, 25, 13, 3, CODE.mint)}
        {[9, 14, 7, 18, 12, 20].map((h, i) => bit(68 + i * 4, 68 - h, 2.6, h, i > 3 ? CODE.sky : CODE.green, 1))}
        {win(5, 78, 90, listH)}
        {Array.from({ length: Math.max(1, Math.floor((listH - 6) / 13)) }, (_, i) => [bit(10, 83 + i * 13, 9, 9, '#24365C', 2.4), bit(23, 85 + i * 13, 34 - i * 5, 3, '#F1F7FA'), bit(23, 89.6 + i * 13, 20, 2.2, '#5D7299')])}
        {win(9, H - 46, 82, 14)}
        {bit(13, H - 42.5, 7, 7, '#24365C', 2)}
        {bit(24, H - 40.5, 26, 3, '#F1F7FA')}
        {win(9, H - 27, 63, 15)}
        {bit(11, H - 25, 18, 11, CODE.on, 3.5)}
        {bit(17, H - 22, 6, 5, CODE.mint)}
        {bit(37, H - 22, 6, 5, CODE.sky)}
        {bit(57, H - 22, 6, 5, CODE.red)}
        {win(76, H - 27, 15, 15)}
        <Circle cx={83.5} cy={H - 19.5} r={3.4} fill={CODE.sky} />
      </Svg>
    </View>
  );
};

export const HomeArt = React.memo(function HomeArt(p: { theme: Theme; look: Look; style: Theme['style']; width: number; height: number; radius: number; quiet?: boolean }) {
  if (p.style === 'paper') return <PaperArt scene={p.look.paper?.scene ?? 'sea'} width={p.width} height={p.height} radius={p.radius} />;
  return p.style === 'code' ? <CodeArt width={p.width} height={p.height} radius={p.radius} /> : <StyleArt {...p} />;
});
function StyleArt({ theme, look, style, width, height, radius, quiet }: {
  theme: Theme; look: Look; style: Theme['style']; width: number; height: number; radius: number; quiet?: boolean;
}) {
  const t = React.useMemo(() => themeWith(theme, style, look), [theme, style, look]);
  const C = t.colors;
  const light = isLightBg(C.bg);
  const H = (100 * height) / width; // the drawing is 100 wide; a shorter frame loses the two cards, not the dock
  const pop = style === 'pop';
  const toon = style === 'cartoon';
  const line = pop ? LINE[t.pop.line] : 0;
  const drop = pop ? POP_SHADOW_OFFSET[t.pop.shadow] * 0.42 : 0;
  const dropColor = pop && t.pop.shadowColor === 'accent' ? C.accent : C.border;
  const grey = light ? '#C9CAD1' : '#3A3B42';
  const cover = style === 'minimal' ? (light ? '#CDCDCD' : '#4A4A4A') : style === 'dot' ? (light ? '#C6C6C1' : '#3E3E3C') : quiet && (style === 'haze' || style === 'glass') ? grey : C.accent;
  const media = (style === 'glass' || toon) && t.background.type !== 'preset' && !!t.background.uri && (!toon || t.cartoon?.bg === t.background.type);
  const scene = toon && (t.cartoon?.bg === 'ice' || t.cartoon?.bg === 'night') ? SCENES[t.cartoon.bg][t.cartoon.dark ? 1 : 0] : null;
  const picture = media && t.background.type === 'image' ? { uri: t.background.uri } : scene;

  const box = (key: string, x: number, y: number, w: number, h: number, r: number, c: string) => (
    <G key={key}>
      {pop && drop > 0 ? <Rect x={x + drop} y={y + drop} width={w} height={h} rx={r} {...paint(dropColor)} /> : null}
      {toon ? <Rect x={x} y={y + 2.4} width={w} height={h} rx={r} fill={light ? '#C3D0E0' : '#161B33'} /> : null}
      {!pop && !toon && style !== 'minimal' && style !== 'material' ? <Rect x={x} y={y + 1} width={w} height={h} rx={r} fill="#000000" fillOpacity={light ? 0.09 : 0.4} /> : null}
      <Rect x={x} y={y} width={w} height={h} rx={r} {...paint(c)} stroke={pop ? C.border : undefined} strokeWidth={line} />
    </G>
  );
  const chrome = style === 'haze' ? (light ? '#FFFFFF' : '#26272D') : C.glass;
  const card = style === 'haze' && !light ? '#24252B' : C.surface;
  const tall = H > 195;
  const coverH = tall ? 78 : 80;
  const top = tall ? 20 : 11;
  const under = top + coverH;
  const dock = H - 27;
  const zyx = t.dock.mode === 'zyx';
  const bar = t.dock.mode === 'bar';
  const dots: React.ReactNode[] = [];
  if (pop && t.pop.pattern !== 'plain') {
    for (let y = 6; y < H; y += 9) {
      if (t.pop.pattern === 'grid') dots.push(<Rect key={`h${y}`} x={0} y={y} width={100} height={0.5} fill={C.border} fillOpacity={0.2} />);
      else for (let x = 5; x < 100; x += 9) dots.push(<Circle key={`${x}-${y}`} cx={x} cy={y} r={0.8} fill={C.border} fillOpacity={0.28} />);
    }
    if (t.pop.pattern === 'grid') for (let x = 5; x < 100; x += 9) dots.push(<Rect key={`v${x}`} x={x} y={0} width={0.5} height={H} fill={C.border} fillOpacity={0.2} />);
  }
  return (
    <View style={{ width, height, borderRadius: radius, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: C.bg }}>
      {picture ? <Image source={picture} resizeMode="cover" fadeDuration={0} style={{ position: 'absolute', width, height }} /> : null}
      {media ? <View style={{ position: 'absolute', width, height, backgroundColor: '#000000', opacity: style === 'glass' ? t.background.dim : 0 }} /> : null}
      <Svg width={width} height={height} viewBox={`0 0 100 ${H}`}>
        {dots}
        {box('cover', 11, top, 78, coverH, 9, cover)}
        <Rect x={11} y={under + 12} width={50} height={5.5} rx={2.7} fill={C.text} />
        <Rect x={11} y={under + 22} width={32} height={4} rx={2} fill={C.text} fillOpacity={0.36} />
        {tall ? [box('a', 11, under + 37, 36, 20, 5, card), box('b', 53, under + 37, 36, 20, 5, card)] : null}
        {bar ? (
          [box('m', 9, dock - 13, 82, 13, 4, chrome), <Rect key="bar" x={0} y={H - 18} width={100} height={18} {...paint(chrome)} />]
        ) : zyx ? (
          [box('d', 9, dock, 64, 15, 4, chrome), box('s', 77, dock, 14, 15, 4, chrome)]
        ) : (
          [box('m', 9, dock - 19, 82, 13, 6.5, chrome), box('d', 9, dock, 63, 15, 7.5, chrome), box('s', 76, dock, 15, 15, 7.5, chrome)]
        )}
      </Svg>
    </View>
  );
}

export const PlayerArt = React.memo(function PlayerArt({ look, width, ink, paper, radius }: { look: PlayerLook; width: number; ink: string; paper: string; radius: number }) {
  const height = Math.round(width * 2.16);
  const light = isLightBg(paper);
  const mid = light ? '#B4B5BC' : '#6A6B74'; // buttons and second lines
  const low = light ? '#DEDFE4' : '#33343A'; // tracks and quiet blocks
  const pic = light ? '#C9CAD1' : '#4A4B53'; // the cover
  const bar = (x: number, y: number, w: number, h: number, c: string) => <Rect key={`${x}-${y}-${w}-${c}`} x={x} y={y} width={w} height={h} rx={Math.min(w, h) / 2} fill={c} />;
  const dot = (cx: number, cy: number, r: number, c: string) => <Circle key={`${cx}-${cy}`} cx={cx} cy={cy} r={r} fill={c} />;
  const three = (y: number) => [dot(28, y, 4.5, mid), dot(50, y, 9.5, ink), dot(72, y, 4.5, mid)];
  const id = `disc-${look}-${width}`;
  const art: Record<PlayerLook, () => React.ReactNode> = {
    classic: () => [
      <Rect key="c" x={11} y={30} width={78} height={78} rx={9} fill={pic} />,
      bar(11, 120, 50, 5.5, ink), bar(11, 130, 32, 4, mid), bar(11, 146, 78, 3, low), bar(11, 146, 30, 3, ink),
      ...three(168), bar(11, 190, 78, 3, low), bar(11, 190, 48, 3, mid),
    ],
    vinyl: () => [
      <Defs key="d"><ClipPath id={id}><Rect x={0} y={0} width={100} height={216} /></ClipPath></Defs>,
      <G key="g" clipPath={`url(#${id})`}>
        <Circle cx={12} cy={22} r={78} fill={light ? '#17181B' : '#050506'} />
        {[44, 54, 64, 72].map((r) => <Circle key={r} cx={12} cy={22} r={r} fill="none" stroke="#3A3B42" strokeWidth={1} />)}
        <Circle cx={12} cy={22} r={32} fill={pic} />
        <Circle cx={12} cy={22} r={3} fill={paper} />
      </G>,
      <Path key="t" d="M8 106A84 84 0 0 0 95 34" fill="none" stroke={mid} strokeWidth={2.4} strokeLinecap="round" />,
      ...[124, 138, 152, 166].map((y) => dot(12, y, 3.4, mid)),
      bar(92, 122, 3, 46, low), bar(92, 142, 3, 26, mid), bar(33, 136, 34, 4, mid), bar(26, 145, 48, 5.5, ink), bar(34, 158, 32, 11, low), ...three(190),
    ],
    fireplace: () => [
      ...[14, 25, 36, 47, 58, 69].flatMap((y, i) => (i % 2 ? [17, 37, 57, 74] : [8, 28, 48, 68]).map((x) => <Rect key={`${x}-${y}`} x={x} y={y} width={i % 2 && x === 74 ? 15 : 17} height={8} rx={2} fill={low} />)),
      <Rect key="c" x={33} y={20} width={34} height={34} rx={5} fill={pic} />,
      <Rect key="beam" x={6} y={84} width={88} height={9} rx={2.5} fill={mid} />, bar(30, 86.7, 40, 3.6, light ? ink : paper),
      <Rect key="box" x={14} y={95} width={72} height={52} rx={6} fill={light ? '#17181B' : '#000000'} />,
      <Path key="fire" d="M50 104c9 10 15 16 15 26a15 14 0 0 1-30 0c0-8 6-10 7-17 4 3 6 5 6 8 3-5 3-10 2-17z" fill={light ? '#C9CAD1' : '#8A8B94'} />,
      bar(10, 151, 80, 4, low), bar(10, 151, 34, 4, ink),
      <Path key="rug" d="M16 163H84L95 206H5Z" fill={low} />,
      <Rect key="p" x={22} y={176} width={14} height={13} rx={4} fill={mid} />, <Rect key="q" x={41} y={174} width={18} height={17} rx={5} fill={ink} />, <Rect key="n" x={64} y={176} width={14} height={13} rx={4} fill={mid} />,
    ],
    frame: () => [
      bar(33, 17, 34, 4, mid), dot(14, 19, 4, mid), dot(86, 19, 4, mid),
      <Rect key="f" x={13} y={32} width={74} height={74} rx={15} fill="none" stroke={low} strokeWidth={2.6} />,
      <Path key="t" d="M50 32H72a15 15 0 0 1 15 15V91a15 15 0 0 1-9 13.7" fill="none" stroke={ink} strokeWidth={2.6} strokeLinecap="round" />,
      <Rect key="c" x={18} y={37} width={64} height={64} rx={11} fill={pic} />,
      bar(26, 116, 48, 5.5, ink), bar(11, 138, 44, 4.5, ink), bar(11, 149, 52, 4.5, mid), bar(11, 160, 38, 4.5, mid), bar(11, 171, 47, 4.5, mid), bar(11, 192, 46, 10, low),
      dot(78, 136, 3.2, mid), dot(78, 149, 3.8, mid), dot(78, 166, 8, ink), dot(78, 183, 3.8, mid), dot(78, 197, 3.2, mid), bar(92, 140, 2.4, 50, low), bar(92, 162, 2.4, 28, mid),
    ],
    minimal: () => [
      dot(14, 16, 3.4, mid), dot(86, 16, 3.4, mid),
      <Rect key="c" x={13} y={30} width={74} height={74} rx={3} fill={pic} />,
      bar(13, 114, 46, 5.5, ink), bar(13, 124, 28, 4, mid), bar(13, 139, 74, 2, low), bar(13, 139, 28, 2, ink),
      dot(14, 160, 3, mid), dot(30, 160, 4, mid), <Rect key="pl" x={41} y={151} width={18} height={18} rx={5} fill={mid} />,
      <Path key="tri" d="M47.5 155.5v9l7-4.5z" fill={light ? ink : paper} />, dot(70, 160, 4, mid), dot(86, 160, 3, mid),
      bar(13, 182, 74, 2, low), <Rect key="k" x={50} y={180} width={6} height={6} rx={1} fill={ink} />, ...[20, 40, 60, 80].map((x) => dot(x, 200, 3, mid)),
    ],
    // a few lines of code, the one place a drawing here has colours of its own: they are what the look is
    code: () => [
      <Rect key="bg" x={0} y={0} width={100} height={216} fill="#0A0C11" />, <Rect key="tabs" x={0} y={12} width={100} height={18} fill="#171B25" />,
      <Rect key="tab" x={0} y={12} width={50} height={18} fill="#0A0C11" />, <Rect key="on" x={0} y={12} width={50} height={1.6} fill="#FFD84A" />,
      <Rect key="cv" x={7} y={17} width={9} height={9} rx={2} fill="#C9CAD1" />, bar(20, 19.7, 23, 3.4, '#E8E9EE'), <Rect key="cv2" x={57} y={17} width={9} height={9} rx={2} fill="#4A4B53" />, bar(70, 19.7, 20, 3.4, '#6A6B74'),
      bar(10, 52, 24, 5, '#B58CFF'), bar(37, 52, 30, 5, '#4DB5FF'),
      bar(20, 68, 17, 5, '#38D39F'), bar(40, 68, 34, 5, '#FFB13D'),
      bar(30, 84, 20, 5, '#FF6B5E'), bar(53, 84, 32, 5, '#9FE8F5'),
      bar(30, 100, 36, 5, '#4DB5FF'),
      <Rect key="line" x={0} y={111} width={100} height={15} fill="#1A2340" />, bar(20, 116, 22, 5, '#FFB13D'), bar(45, 116, 18, 5, '#38D39F'), <Rect key="cur" x={66} y={113.5} width={2.2} height={10} fill="#FFD84A" />,
      <Rect key="term" x={0} y={158} width={100} height={58} fill="#12151D" />, bar(10, 168, 8, 3.6, '#38D39F'), bar(21, 168, 14, 3.6, '#4DB5FF'), bar(38, 168, 26, 3.6, '#E8E9EE'),
      ...Array.from({ length: 12 }, (_, i) => <Rect key={`b${i}`} x={10 + i * 6.8} y={181} width={5.2} height={7} fill={i < 5 ? '#FFD84A' : '#262C3B'} />),
      bar(10, 198, 13, 3.6, '#FFB13D'), bar(28, 198, 16, 3.6, '#E8E9EE'), bar(49, 198, 13, 3.6, '#FFB13D'),
    ],
    // the cover hung in its frame over the waves, the boat on the time line, the buttons at the right
    paper: () => [
      <Rect key="f" x={5} y={5} width={90} height={110} rx={10} fill={low} />, <Circle key="sun" cx={78} cy={30} r={9} fill={mid} />,
      <Rect key="c" x={22} y={30} width={56} height={56} rx={2} fill={pic} stroke={paper} strokeWidth={3} />,
      <Path key="w1" d="M5 92q11-9 22 0t23 0 22 0 23 0V122H5Z" fill={mid} />, <Path key="w2" d="M0 104q12-8 25 0t25 0 25 0 25 0V216H0Z" fill={low} />,
      bar(9, 128, 40, 5.5, ink), bar(9, 138, 26, 4, mid),
      <Path key="t" d="M9 156q7-5 14 0t14 0 14 0 14 0" fill="none" stroke={mid} strokeWidth={3} strokeLinecap="round" />, <Path key="b" d="M24 152h14l-3 5h-8zM31 150v-11l8 11z" fill={ink} />,
      bar(9, 172, 50, 4.5, ink), bar(9, 182, 38, 4, mid),
      dot(80, 128, 3.2, mid), dot(80, 141, 3.8, mid), dot(80, 157, 7.5, ink), dot(80, 173, 3.8, mid), dot(80, 186, 3.2, mid), bar(93, 130, 2.4, 50, pic), bar(93, 150, 2.4, 30, mid), bar(28, 198, 44, 10, pic),
    ],
    halo: () => [
      <Circle key="r" cx={50} cy={76} r={36} fill="none" stroke={low} strokeWidth={2.6} />,
      <Path key="t" d="M50 40a36 36 0 0 1 31 54" fill="none" stroke={ink} strokeWidth={2.6} strokeLinecap="round" />,
      <Circle key="c" cx={50} cy={76} r={29} fill={pic} />,
      bar(26, 128, 48, 5.5, ink), bar(34, 138, 32, 4, mid), ...three(172),
    ],
    beach: () => [
      <Rect key="s" x={0} y={0} width={100} height={96} fill={low} />,
      <Circle key="sun" cx={70} cy={36} r={12} fill={mid} />,
      <Path key="w" d="M0 92q12-8 25 0t25 0 25 0 25 0V150H0Z" fill={mid} />,
      <Path key="w2" d="M0 112q12-8 25 0t25 0 25 0 25 0V150H0Z" fill={pic} />,
      bar(20, 128, 60, 5.5, ink), bar(26, 162, 48, 4, mid), ...three(188),
    ],
  };
  return (
    <View style={{ width, height, borderRadius: radius, borderCurve: 'continuous', overflow: 'hidden', backgroundColor: paper }}>
      <Svg width={width} height={height} viewBox="0 0 100 216">{art[look]()}</Svg>
    </View>
  );
});

// The Search page's layouts (25/12), drawn with the options picked for them
export const SearchArt = React.memo(function SearchArt({ look, width, height, ink, paper }: { look: SearchLayout; width: number; height: number; ink: string; paper: string }) {
  const light = isLightBg(paper);
  const pic = light ? '#C9CAD1' : '#4A4B53';
  const low = light ? '#E6E7EB' : '#33343A';
  const tile = light ? '#8F909B' : '#6A6B74';
  let k = 0;
  const box = (x: number, y: number, w: number, h: number, r = 4, c = pic) => <Rect key={k++} x={x} y={y} width={w} height={h} rx={r} fill={c} />;
  const many = <T,>(n: number, f: (i: number) => T) => Array.from({ length: n }, (_, i) => f(i));
  const tabs = () => [box(9, 26, 13, 3, 1.5, ink), box(26, 26, 9, 3, 1.5), box(39, 26, 13, 3, 1.5)];
  const draw = {
    shelf: () => {
      const side = look.rail === 'side';
      return [
        ...(side ? many(3, (i) => box(7, 30 + i * 17, 3, 11, 1.5, i ? pic : ink)) : tabs()),
        box(side ? 15 : 9, side ? 28 : 34, 40, 48, 7), box(side ? 59 : 53, side ? 32 : 38, 22, 40, 6),
        ...many(2, (i) => [box(9, 90 + i * 16, 11, 11, 3), box(25, 93 + i * 16, 30, 4, 2)]),
      ];
    },
    wall: () => {
      const n = look.names;
      if (look.cols === 2) return [...tabs(), ...many(6, (i) => [box(9 + (i % 2) * 29.5, 34 + (i >> 1) * (n ? 33 : 30), 26.5, 26.5, 5), n && box(9 + (i % 2) * 29.5, 63 + (i >> 1) * 33, 16, 2.5, 1.2)])];
      const h = n ? 14 : 17;
      const g = n ? 22 : 19.5;
      return [
        ...tabs(), box(9, 34, 36.5, 36.5, 5),
        ...many(2, (i) => [box(48, 34 + i * g, 17, h), n && box(48, 34 + i * g + 15.5, 12, 2.5, 1.2)]),
        ...many(9, (i) => [box(9 + (i % 3) * 19.5, 34 + (2 + Math.floor(i / 3)) * g, 17, h), n && box(9 + (i % 3) * 19.5, 34 + (2 + Math.floor(i / 3)) * g + 15.5, 12, 2.5, 1.2)]),
      ];
    },
    list: () => {
      const g = look.compact ? 11.5 : 15.5;
      const z = look.compact ? 8 : 11;
      const x = look.numbers ? 16 : 9;
      return [...tabs(), ...many(look.compact ? 8 : 6, (i) => [look.numbers && box(9, 36 + i * g, 3, z - 3, 1.5, ink), box(x, 34 + i * g, z, z, 2.5), box(x + z + 4, 32 + i * g + z / 2, 28, 4, 2)])];
    },
    browse: () => {
      const songs = (y: number) => many(3, (i) => box(9 + i * 29, y, 26, 26, 5));
      const tiles = (y: number) => many(4, (i) => box(9 + (i % 2) * 30, y + (i >> 1) * 18, 26.5, 15, 5, tile));
      return [...(look.first === 'songs' ? [...songs(28), ...tiles(62)] : [...tiles(28), ...songs(70)]), ...many(2, (i) => [box(9, 104 + i * 14, 10, 10, 3), box(24, 107 + i * 14, 30, 4, 2)])];
    },
  };
  return (
    <View style={{ width, height, backgroundColor: paper, borderRadius: Math.round(width * 0.15), borderCurve: 'continuous', overflow: 'hidden' }}>
      <Svg width={width} height={height} viewBox="0 0 74 124" preserveAspectRatio="xMidYMin slice">{box(9, 12, 56, 8, 4, low)}{draw[look.kind]()}</Svg>
    </View>
  );
});
