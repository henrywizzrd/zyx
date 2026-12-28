// The streak card (28/12, Tyson; approved mock "ZYX streak B"): the number of days, the last seven days, and one thing to do.
// The layout is the same in every style; each style marks a day in its own way (Mark below):
//   Default pills that get stronger · Paper folded boats or firs · Dot pressed studs · Material soft shapes · Pop stickers ·
//   Cartoon baubles in the snow · Minimal greys · Code dot columns, as tall as the minutes listened that day
// It opens from AlexMessage.tsx, which decides when, and what the buttons do.
import React, { useMemo } from 'react';
import { Image, ScrollView, StyleSheet, View, type TextStyle, type ViewStyle } from 'react-native';
import Svg, { Circle, Path, Polygon, Rect } from 'react-native-svg';
import { Ionicons } from '@expo/vector-icons';
import { lastWeek, type BorderId, type WeekDay } from '../data/streak';
import { useProfile } from '../data/profile';
import { useT, type StringKey } from '../i18n';
import { DISPLAY_FONT, PAPER_FONT, useFontsReady } from '../theme/fonts';
import { popMode } from '../theme/pop';
import { CODE, mono, PAPER, PAPER_EDGE, skinMode } from '../theme/skin';
import { useTheme } from '../theme/ThemeProvider';
import { SmartImage } from './Cover';
import { usePopLook, type PopLook } from './kit/Popup';
import { SnowLayer } from './kit/ToonSnow';
import { PAPER_IMG } from './paper/layers';
import { useScreenSize } from './ScreenSize';
import { RingAvatar } from './StreakAvatar';
import { Tap } from './Tap';
import { Text } from './T';

type Kind = 'default' | 'pop' | 'dot' | 'material' | 'cartoon' | 'minimal' | 'code' | 'paper';
const kindNow = (): Kind => {
  if (popMode.on) return 'pop';
  const id = skinMode.id;
  return id && id !== 'haze' ? (id as Kind) : 'default';
};
const LINE = '#111111';
const PAD = 20;
const mixed = (hex: string, a: number) => (/^#[0-9a-f]{6}$/i.test(hex) ? `${hex}${Math.round(a * 255).toString(16).padStart(2, '0')}` : hex);

const Tick = ({ size, color, w = 2.6 }: { size: number; color: string; w?: number }) => (
  <Svg width={size} height={size} viewBox="0 0 24 24"><Path d="M5 12.8l4.6 4.4L19 7.4" fill="none" stroke={color} strokeWidth={w} strokeLinecap="round" strokeLinejoin="round" /></Svg>
);

// ---- the number
const DIGITS: Record<string, string> = {
  0: '01110100011000110001100011000101110', 1: '00100011000010000100001000010001110', 2: '01110100010000100010001000100011111', 3: '01110100010000100110000011000101110', 4: '00010001100101010010111110001000010',
  5: '11111100001111000001000011000101110', 6: '01110100001000011110100011000101110', 7: '11111000010001000100010000100001000', 8: '01110100011000101110100011000101110', 9: '01110100011000101111000010000101110',
};
function DotNumber({ n, look }: { n: number; look: PopLook }) {
  const s = `${n}`;
  const p = s.length > 2 ? 6.4 : 8.6;
  const off = look.dark ? '#2A2A2A' : '#E6E6E3';
  return (
    <Svg width={(s.length * 6 - 1) * p} height={7 * p}>
      {s.split('').flatMap((ch, k) => DIGITS[ch].split('').map((v, i) => <Circle key={`${k}-${i}`} cx={(k * 6 + (i % 5) + 0.5) * p} cy={(Math.floor(i / 5) + 0.5) * p} r={p * 0.41} fill={v === '1' ? look.ink : off} />))}
    </Svg>
  );
}
const cookie = (n: number, a: number) =>
  Array.from({ length: 120 }, (_, i) => {
    const t = (i / 120) * 2 * Math.PI;
    const r = 50 - a + a * Math.cos(n * t);
    return `${(50 + r * Math.sin(t)).toFixed(1)},${(50 - r * Math.cos(t)).toFixed(1)}`;
  }).join(' ');

function Big({ n, kind, look }: { n: number; kind: Kind; look: PopLook }) {
  const fonts = useFontsReady();
  const long = n > 99;
  const text = (size: number, st: TextStyle) => (
    <Text allowFontScaling={false} numberOfLines={1} style={[{ color: look.ink, fontSize: size, lineHeight: size * 1.16, marginVertical: -size * 0.13, includeFontPadding: false }, st]}>{n}</Text>
  );
  if (kind === 'dot') return <DotNumber n={n} look={look} />;
  if (kind === 'material')
    return (
      <View style={{ width: 96, height: 96, alignItems: 'center', justifyContent: 'center' }}>
        <Svg width={96} height={96} viewBox="-1 -1 102 102" style={StyleSheet.absoluteFill}><Polygon points={cookie(10, 3)} fill={look.accent} /></Svg>
        {text(long ? 34 : 46, { color: look.onAccent, fontWeight: '700' })}
      </View>
    );
  if (kind === 'pop')
    return (
      <View style={[look.edge, { backgroundColor: look.accent, borderRadius: 18, boxShadow: `4px 4px 0px ${LINE}`, paddingHorizontal: 13, paddingVertical: 12, transform: [{ rotate: '-4deg' }], marginRight: 4 }]}>
        {text(long ? 34 : 48, fonts ? { color: look.onAccent, fontFamily: DISPLAY_FONT, fontWeight: 'normal' } : { color: look.onAccent, fontWeight: '900' })}
      </View>
    );
  if (kind === 'cartoon')
    return (
      <View>
        <View style={{ position: 'absolute', left: 0, top: 4 }}>{text(long ? 58 : 80, { color: mixed(look.accent, 0.32), fontWeight: '900' })}</View>
        {text(long ? 58 : 80, { color: look.accent, fontWeight: '900' })}
      </View>
    );
  if (kind === 'paper') return text(long ? 62 : 88, { color: look.accent, ...(fonts ? { fontFamily: PAPER_FONT, fontWeight: 'normal' } : { fontWeight: '800' }), textShadowColor: 'rgba(0,0,0,0.45)', textShadowOffset: { width: 0, height: 3 }, textShadowRadius: 3 });
  if (kind === 'code')
    return (
      <View style={{ flexDirection: 'row', alignItems: 'flex-end' }}>
        {text(long ? 54 : 72, { fontWeight: '700' })}
        <Text allowFontScaling={false} style={{ color: look.accent, fontSize: 20, fontWeight: '700', marginBottom: 4 }}>d</Text>
      </View>
    );
  return text(long ? 60 : 84, { fontWeight: kind === 'minimal' ? '600' : '800', letterSpacing: -4 });
}

// ---- one day. on: something was played (or the day was kept); otherwise it is empty, and today waits to be filled
const POP_DAYS = ['#FFC93D', '#FF9BD0', '#8FD3FF'];
const BALLS: [string, string][] = [['#8F7BF2', '#6A55D0'], ['#E8517F', '#B93560'], ['#46B3E6', '#2C86B4'], ['#F4A93B', '#C97F18']];
const SOFT: [number, number][] = [[9, 3.2], [4, 7], [12, 2.4], [5, 5], [8, 4], [6, 4], [10, 3]];
const RAMP = [0.16, 0.24, 0.34, 0.46, 0.6, 0.78, 1];
const GREYS = ['#D6D6D6', '#C2C2C2', '#A6A6A6', '#828282', '#5C5C5C', '#383838', '#111111'];
const LED = ['#5CE1F2', '#7FE3D0', '#4FD0B0', '#2FB893', '#23A07C', '#1C8A69', '#1C8A69'];

const Mark = React.memo(function Mark({ d, i, kind, look, level }: { d: WeekDay; i: number; kind: Kind; look: PopLook; level: number }) {
  const { on, today } = d;
  if (kind === 'dot') {
    const L = skinMode.look;
    return (
      <View style={[styles.mid, { width: 36, height: 36, borderRadius: 18, backgroundColor: L.dn, boxShadow: L.dnShadow }]}>
        {on ? <View style={{ width: 22, height: 22, borderRadius: 11, backgroundColor: look.ink, boxShadow: '0px 1px 2px rgba(0,0,0,0.4)' }} /> : today ? <View style={{ width: 9, height: 9, borderRadius: 5, backgroundColor: look.dark ? '#FF453A' : '#D42E24' }} /> : null}
      </View>
    );
  }
  if (kind === 'material') {
    const [n, a] = SOFT[i % 7];
    return (
      <View style={[styles.mid, { width: 40, height: 40 }]}>
        <Svg width={40} height={40} viewBox="-4 -4 108 108" style={StyleSheet.absoluteFill}>
          {on ? <Polygon points={cookie(n, a)} fill={mixed(skinMode.look.tint, i % 2 ? 0.62 : 1)} /> : <Polygon points={cookie(9, 3.2)} fill="none" stroke={today ? look.accent : mixed(look.accent, 0.35)} strokeWidth={5} strokeDasharray="11 8" />}
          {on ? <Path d="M34 52l12 11.500L68 38" fill="none" stroke={look.ink} strokeWidth={6.5} strokeLinecap="round" strokeLinejoin="round" /> : null}
        </Svg>
      </View>
    );
  }
  if (kind === 'pop')
    return (
      <View style={[styles.mid, { width: 38, height: 38, borderRadius: 11, borderWidth: 2.5, borderColor: today || on ? LINE : '#B9B9B4', borderStyle: on ? 'solid' : 'dashed', backgroundColor: on ? POP_DAYS[i % 3] : '#FFFFFF' }, on && { boxShadow: `2.5px 2.5px 0px ${LINE}` }]}>
        {on ? <Tick size={21} color={LINE} w={3.4} /> : null}
      </View>
    );
  if (kind === 'cartoon') {
    const [a, b] = on ? BALLS[i % 4] : look.dark ? ['#3A4157', '#2A3042'] : ['#EDF1F8', '#D3DCEB'];
    return (
      <Svg width={38} height={46} viewBox="0 0 38 46">
        <Rect x={14.5} y={2} width={9} height={8} rx={2.5} fill={on ? '#F2C14B' : '#C9D2E3'} />
        <Circle cx={19} cy={27.5} r={16.5} fill={b} />
        <Circle cx={19} cy={25.5} r={16.5} fill={a} />
        {on ? <Path d="M9.5 22c1-4 3.5-6.5 7-7.5" stroke="#FFFFFF" strokeOpacity={0.7} strokeWidth={3} fill="none" strokeLinecap="round" /> : today ? <Circle cx={19} cy={25.5} r={14.5} fill="none" stroke={look.accent} strokeWidth={2.5} strokeDasharray="5 5" /> : null}
      </Svg>
    );
  }
  if (kind === 'minimal') return <View style={[{ alignSelf: 'stretch', marginHorizontal: 2.5, height: 44, borderRadius: 12 }, on ? { backgroundColor: GREYS[look.dark ? 6 - Math.round(i * 0.85) : i] } : { borderWidth: 1.5, borderColor: today ? look.soft : look.fill }]} />;
  if (kind === 'code')
    return (
      <View style={{ width: 26, height: 62 }}>
        <Svg width={26} height={62}>
          {Array.from({ length: 21 }, (_, q) => {
            const y = Math.floor(q / 3);
            return <Circle key={q} cx={4 + (q % 3) * 9} cy={4 + y * 9} r={3} fill={on && y >= 7 - level ? LED[y] : '#22304C'} />;
          })}
        </Svg>
        {today && !on ? <View style={{ position: 'absolute', left: 1, right: 1, bottom: 1, height: 9, borderRadius: 2, backgroundColor: CODE.mint }} /> : null}
      </View>
    );
  return (
    <View style={[styles.mid, { width: 38, height: 54, borderRadius: 19, backgroundColor: on ? mixed(look.accent, RAMP[i]) : look.fill }, today && !on && { borderWidth: 2, borderColor: look.accent }]}>
      {on ? <Tick size={20} color={i > 3 ? look.onAccent : look.accent} /> : null}
    </View>
  );
});

function Week({ days, kind, look, levels, names }: { days: WeekDay[]; kind: Kind; look: PopLook; levels: number[]; names: string[] }) {
  return (
    <View style={{ flexDirection: 'row', alignItems: 'flex-end', marginTop: 18, marginBottom: 20 }}>
      {days.map((d, i) => (
        <View key={d.key} style={{ flex: d.today ? 1.32 : 1, alignItems: 'center', gap: 7 }}>
          <Mark d={d} i={i} kind={kind} look={look} level={levels[i]} />
          <Text allowFontScaling={false} numberOfLines={1} style={{ color: d.today ? look.ink : look.soft, fontSize: 12, fontWeight: d.today ? '700' : '500' }}>{names[i]}</Text>
        </View>
      ))}
    </View>
  );
}

// Paper: the week is a strip of the scene itself, a boat on the water or a fir on the hill for every day
const SW = 367;
const waveAt = (x: number) => 72 + 5 * Math.sin(x * 0.026 + 1) + 2.25 * Math.sin(x * 0.057 + 2);
const TILT = [-3, 2, -2, 3, -2, 2, -1];
const FIRS = [40, 44, 48, 52, 56, 60, 52];
function PaperWeek({ days, w, look, names }: { days: WeekDay[]; w: number; look: PopLook; names: string[] }) {
  const scene = skinMode.look.scene ?? 'sea';
  const sea = scene === 'sea';
  const k = w / SW;
  const H = 112;
  const dash = sea ? '#7A3B1C' : '#174338';
  return (
    <View style={{ width: w, height: H * k, marginHorizontal: -PAD, marginTop: 16, marginBottom: 18, overflow: 'hidden' }}>
      <Image source={PAPER_IMG[`streak-${scene}-back`]} fadeDuration={0} resizeMode="stretch" style={{ position: 'absolute', width: w, height: H * k }} />
      {days.map((d, i) => {
        const x = d.today ? 329 : 37 + i * 46.5;
        const y = waveAt(x);
        if (d.on && sea) return <Image key={d.key} source={PAPER_IMG[`sea-feed-${(i % 3) + 1}`]} fadeDuration={0} resizeMode="stretch" style={{ position: 'absolute', left: (x - 25) * k, top: (y - 25) * k, width: 50 * k, height: 30 * k, transform: [{ rotate: `${TILT[i]}deg` }] }} />;
        if (d.on) {
          const h = FIRS[i] * 1.14; // the picture has room for its shadow around the tree
          return <Image key={d.key} source={PAPER_IMG['streak-fir']} fadeDuration={0} resizeMode="stretch" style={{ position: 'absolute', left: (x - (h * 52) / 132) * k, top: (y + 4 - (h * 62) / 66) * k, width: ((h * 52) / 66) * k, height: h * k }} />;
        }
        return (
          <Svg key={d.key} width={44 * k} height={52 * k} viewBox="-22 -50 44 52" style={{ position: 'absolute', left: (x - 22) * k, top: (y - (sea ? 51 : 52)) * k, opacity: d.today ? 1 : 0.4 }}>
            <Path d={sea ? 'M-20 -14L-11 0H11L20 -14L8 -8L0 -26L-8 -8Z' : 'M0 -46L9 -30H5L13 -16H8L16 -3H-16L-8 -16H-13L-5 -30H-9Z'} fill="#FFFAEB" fillOpacity={0.55} stroke={dash} strokeWidth={1.8} strokeDasharray="4 3" strokeLinejoin="round" />
          </Svg>
        );
      })}
      <Image source={PAPER_IMG[`streak-${scene}-front`]} fadeDuration={0} resizeMode="stretch" style={{ position: 'absolute', width: w, height: H * k }} />
      {days.map((d, i) => (
        <Text key={d.key} allowFontScaling={false} numberOfLines={1} style={{ position: 'absolute', left: ((d.today ? 329 : 37 + i * 46.5) - 30) * k, width: 60 * k, top: 89 * k, textAlign: 'center', color: d.today ? look.ink : look.soft, fontSize: 12, fontWeight: d.today ? '700' : '500' }}>{names[i]}</Text>
      ))}
      <View style={[StyleSheet.absoluteFill, { boxShadow: 'inset 0px 7px 9px -3px rgba(0,0,0,0.45), inset 0px -5px 8px -4px rgba(0,0,0,0.35)' }]} />
    </View>
  );
}

// ---- the thing to do
type Act = { label: string; onPress: () => void };
export type StreakCardProps = {
  days: number;
  title: string;
  sub: string;
  song?: { title: string; artist: string; thumb?: string; label: string; onPress: () => void } | null;
  border?: { id: BorderId; name: string; label: string; onPress: () => void } | null;
  button?: Act | null;
  quiet?: Act | null; // beside Later
  later: Act;
};

export function StreakCard({ days, title, sub, song, border, button, quiet, later }: StreakCardProps) {
  const t = useT();
  const { theme } = useTheme();
  const profile = useProfile();
  const base = usePopLook();
  const kind = kindNow();
  const { width: W, height: H } = useScreenSize();
  const w = Math.min(W - 44, H < 430 ? 330 : 400);
  const L = skinMode.look;
  const P = kind === 'paper' ? PAPER[L.scene ?? 'sea'] : null;
  const look: PopLook = P ? { ...base, sheet: P.land[2] } : base;
  const week = useMemo(lastWeek, []);
  const dow = t('streakCard.dow').split(',');
  const names = week.map((d) => (d.today ? t('streakCard.today') : dow[d.dow]));
  const top = Math.max(1, ...week.map((d) => d.minutes));
  const levels = week.map((d) => (d.on ? Math.max(1, Math.round((d.minutes / top) * 7)) : 0));

  const frame: ViewStyle =
    kind === 'pop' ? { ...look.frame, boxShadow: `6px 6px 0px ${LINE}` }
    : kind === 'cartoon' ? { boxShadow: `0px 8px 0px ${L.lip ?? '#B9C6DE'}, 0px 26px 50px rgba(20,28,60,0.4)` }
    : kind === 'code' ? { borderWidth: 1, borderColor: '#23907F', boxShadow: '0px 24px 60px rgba(0,0,0,0.6)' }
    : P ? { boxShadow: 'inset 0px 0px 0px 1px rgba(255,250,240,0.34), 0px 2px 2px rgba(0,0,0,0.35), 0px 22px 44px rgba(0,0,0,0.5)' }
    : { boxShadow: `0px 20px 60px rgba(0,0,0,${look.dark ? 0.6 : 0.3})` };
  const radius = kind === 'code' ? 16 : kind === 'cartoon' ? 36 : kind === 'pop' ? 28 : kind === 'paper' ? 30 : kind === 'material' ? 34 : 40;
  const inner = w - (kind === 'pop' ? 5 : kind === 'code' ? 2 : 0);

  const row: ViewStyle =
    kind === 'pop' ? { ...look.edge, backgroundColor: look.fill, borderRadius: 18 }
    : kind === 'cartoon' ? { backgroundColor: look.dark ? look.fill : '#EDF3FB', boxShadow: `0px 4px 0px ${look.dark ? 'rgba(0,0,0,0.35)' : '#D3DFF0'}`, borderRadius: 22 }
    : kind === 'code' ? { backgroundColor: '#0D1420', borderWidth: 1, borderColor: CODE.edge, borderRadius: 14 }
    : kind === 'dot' ? { backgroundColor: L.dn, boxShadow: L.dnShadow, borderRadius: 22 }
    : kind === 'minimal' ? { padding: 0 }
    : kind === 'material' ? { backgroundColor: mixed(look.accent, 0.13), borderRadius: 26 }
    : P ? { backgroundColor: P.dock, boxShadow: PAPER_EDGE, borderRadius: 22 }
    : { backgroundColor: look.fill, borderRadius: 24 };
  const go: ViewStyle = {
    backgroundColor: look.accent,
    borderRadius: kind === 'material' ? 17 : kind === 'pop' ? 14 : kind === 'cartoon' ? 18 : kind === 'code' ? 13 : 24,
    ...(kind === 'pop' ? { ...look.edge, boxShadow: `2.5px 2.5px 0px ${LINE}` } : kind === 'cartoon' ? { boxShadow: `0px 4px 0px ${mixed('#2A1E66', 0.45)}` } : P ? { boxShadow: 'inset 0px 0px 0px 1px rgba(255,250,240,0.45), 0px 2px 4px rgba(0,0,0,0.4)' } : null),
  };
  const goR = go.borderRadius as number;
  const coverR = kind === 'pop' || kind === 'code' ? 10 : 14;
  const line = (name: string, under: string) => (
    <View style={{ flex: 1, minWidth: 0 }}>
      <Text numberOfLines={1} style={{ color: look.ink, fontSize: 16, fontWeight: '700' }}>{name}</Text>
      {under ? <Text numberOfLines={1} style={{ color: look.soft, fontSize: 13, marginTop: 2 }}>{under}</Text> : null}
    </View>
  );
  const words = (a: Act) => (
    <Tap key={a.label} kind="row" radius={12} haptic="select" onPress={a.onPress} accessibilityLabel={a.label} style={{ paddingVertical: 11, paddingHorizontal: 14, flexShrink: 1 }}>
      <Text numberOfLines={1} adjustsFontSizeToFit minimumFontScale={0.8} style={{ color: look.soft, fontSize: 14.5, fontWeight: '600' }}>{a.label}</Text>
    </Tap>
  );

  return (
    <View accessibilityViewIsModal style={[{ width: w, maxHeight: H - 32, borderRadius: radius, borderCurve: 'continuous', backgroundColor: look.sheet }, frame]}>
      {P ? <View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderRadius: radius, overflow: 'hidden' }]}><Image source={PAPER_IMG.grain} resizeMode="repeat" fadeDuration={0} style={{ width: '100%', height: '100%', opacity: 0.7 }} /></View> : null}
      <ScrollView bounces={false} showsVerticalScrollIndicator={false} style={{ flexGrow: 0, borderRadius: radius }} contentContainerStyle={{ paddingHorizontal: PAD, paddingTop: kind === 'cartoon' ? 40 : kind === 'code' ? 16 : 24, paddingBottom: 6 }}>
        {kind === 'code' ? (
          <View style={{ flexDirection: 'row', alignItems: 'center', gap: 8, marginBottom: 14 }}>
            <Ionicons name="time-outline" size={17} color={CODE.mint} />
            <Text allowFontScaling={false} style={{ color: look.ink, fontSize: 14, fontFamily: 'ZyxCode' }}><Text style={{ color: '#2FB893', fontFamily: 'ZyxCode' }}>~/</Text>{t('streakCard.path')}</Text>
          </View>
        ) : null}
        <View accessible accessibilityRole="header" accessibilityLabel={`${days} ${title}. ${sub}`} style={{ flexDirection: 'row', alignItems: 'center', gap: kind === 'dot' ? 16 : 14 }}>
          <Big n={days} kind={kind} look={look} />
          <View style={{ flex: 1, minWidth: 0 }}>
            <Text numberOfLines={1} adjustsFontSizeToFit minimumFontScale={0.75} style={{ color: look.ink, fontSize: 20, fontWeight: '700' }}>{title}</Text>
            <Text numberOfLines={2} style={{ color: look.soft, fontSize: 14, lineHeight: 19, marginTop: 4 }}>{sub}</Text>
          </View>
        </View>
        {P ? <PaperWeek days={week} w={inner} look={look} names={names} /> : <Week days={week} kind={kind} look={look} levels={levels} names={names} />}
        {song ? (
          <Tap kind="button" radius={(row.borderRadius as number) ?? 14} haptic="light" onPress={song.onPress} accessibilityLabel={`${song.label}: ${song.title}, ${song.artist}`} style={[styles.row, row]}>
            <View style={[{ width: 52, height: 52, borderRadius: coverR, overflow: 'hidden', backgroundColor: mono(theme.colors.skeleton) }, look.edge, kind === 'cartoon' && { borderWidth: 3, borderColor: '#FFFFFF' }]}>
              {song.thumb ? <SmartImage url={song.thumb} size={200} style={StyleSheet.absoluteFill} /> : null}
            </View>
            {line(song.title, song.artist)}
            <View style={[styles.mid, { width: 48, height: 48 }, go]}><Ionicons name="play" size={21} color={look.onAccent} style={{ marginLeft: 2 }} /></View>
          </Tap>
        ) : null}
        {border ? (
          <View style={[styles.row, row]}>
            <View style={[styles.mid, { width: 52, height: 52 }]}><RingAvatar size={46} ring={border.id} uri={profile.avatar} color={profile.avatarColor} initial={profile.name.slice(0, 1).toUpperCase()} /></View>
            {line(border.name, '')}
            <Tap kind="button" radius={goR} haptic="light" onPress={border.onPress} accessibilityLabel={border.label} style={[styles.mid, { height: 46, paddingHorizontal: 18 }, go]}>
              <Text numberOfLines={1} style={{ color: look.onAccent, fontSize: 15, fontWeight: '700' }}>{border.label}</Text>
            </Tap>
          </View>
        ) : null}
        {button ? (
          <Tap kind="button" radius={goR} haptic="light" onPress={button.onPress} accessibilityLabel={button.label} style={[styles.mid, { height: 50 }, go]}>
            <Text numberOfLines={1} style={{ color: look.onAccent, fontSize: 16, fontWeight: '700' }}>{button.label}</Text>
          </Tap>
        ) : null}
        <View style={{ flexDirection: 'row', justifyContent: 'center', paddingTop: 5 }}>
          {quiet ? words(quiet) : null}
          {words(later)}
        </View>
      </ScrollView>
      {kind === 'cartoon' ? <SnowLayer depth={1.2} /> : null}
    </View>
  );
}

const styles = StyleSheet.create({
  mid: { alignItems: 'center', justifyContent: 'center' },
  row: { flexDirection: 'row', alignItems: 'center', gap: 12, padding: 10 },
});
