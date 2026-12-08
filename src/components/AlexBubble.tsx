// Alex's speech bubble on Home (08/12). Design A (approved): an iMessage-like bubble under the header — his line on
// top, the suggested playlist as its own row with a play button. After midnight (design E) it is a small "shh" bubble
// and "z z z" drifts up beside him.
// The bubble and its tail are ONE shape (a single SVG path with one fill and one outline): the first version drew the
// tail as a separate rotated square, which showed a seam and a different shade where it met the bubble.
// Scrolling down tucks the bubble back into Alex; scrolling up (or the top of the page) brings it out again — on the
// UI thread. It is a plain solid shape, not glass: it fades, and Liquid Glass must not.
import React, { useEffect, useState } from 'react';
import { ActivityIndicator, StyleSheet, Text, View } from 'react-native';
import Svg, { Path } from 'react-native-svg';
import Animated, { Easing, useAnimatedProps, useAnimatedReaction, useAnimatedStyle, useReducedMotion, useSharedValue, withDelay, withRepeat, withTiming, type SharedValue } from 'react-native-reanimated';
import { useTheme } from '../theme/ThemeProvider';
import { popMode } from '../theme/pop';
import { EASE_OUT } from '../theme/motion';
import { useT, type StringKey } from '../i18n';
import { useNav } from '../nav/Nav';
import { useProfile } from '../data/profile';
import { useAlexSay } from '../data/alexBrain';
import { ytmusic, toTrack } from '../music/lazy';
import { usePlayerPick } from '../player/PlayerProvider';
import { log } from '../data/applog';
import { useActionSheet } from './ActionSheet';
import { SmartImage } from './Cover';
import { Tap } from './Tap';

export const BUBBLE_MIN = 40; // height before it has been measured (the one-line bubble)
const R = 20; // corner radius
const TAIL_H = 13; // how far the tail rises above the bubble
const TAIL_X = 26; // where the tail leaves the top edge (from the bubble's left)

// The whole bubble as one outline: a rounded rectangle whose top edge flows into a curved tail pointing up-left
function bubblePath(w: number, h: number) {
  const T = TAIL_H;
  const a = TAIL_X;
  return [
    `M${R} ${T}`,
    `L${a} ${T}`,
    `C${a} ${T - 5} ${a - 2} ${T - 10} ${a - 5} 1`, // up the left side of the tail to its tip
    `C${a + 3} ${T - 10} ${a + 13} ${T - 1} ${a + 30} ${T}`, // and a full, soft sweep back into the top edge
    `L${w - R} ${T}`,
    `A${R} ${R} 0 0 1 ${w} ${T + R}`,
    `L${w} ${T + h - R}`,
    `A${R} ${R} 0 0 1 ${w - R} ${T + h}`,
    `L${R} ${T + h}`,
    `A${R} ${R} 0 0 1 0 ${T + h - R}`,
    `L0 ${T + R}`,
    `A${R} ${R} 0 0 1 ${R} ${T}`,
    'Z',
  ].join(' ');
}

// "z z z" drifting up beside a sleeping Alex
function Zzz({ left, top }: { left: number; top: number }) {
  const reduced = useReducedMotion();
  const v = [useSharedValue(0), useSharedValue(0), useSharedValue(0)];
  useEffect(() => {
    if (reduced) return;
    v.forEach((s, i) => {
      s.value = withDelay(i * 500, withRepeat(withTiming(1, { duration: 1200, easing: Easing.inOut(Easing.quad) }), -1, true));
    });
  }, [reduced]); // eslint-disable-line react-hooks/exhaustive-deps
  const st = v.map((s) =>
    // eslint-disable-next-line react-hooks/rules-of-hooks
    useAnimatedStyle(() => ({ opacity: reduced ? 0.8 : 0.25 + 0.7 * s.value, transform: [{ translateY: reduced ? 0 : 2 - 5 * s.value }] }))
  );
  const z = [
    { x: 0, y: 22, f: 11 },
    { x: 9, y: 11, f: 14 },
    { x: 21, y: -2, f: 18 },
  ];
  return (
    <View pointerEvents="none" accessibilityElementsHidden importantForAccessibility="no-hide-descendants" style={{ position: 'absolute', left, top, zIndex: 21 }}>
      {z.map((p, i) => (
        <Animated.Text key={i} allowFontScaling={false} style={[{ position: 'absolute', left: p.x, top: p.y, fontSize: p.f, fontWeight: '800', color: '#FFFFFF' }, st[i]]}>
          z
        </Animated.Text>
      ))}
    </View>
  );
}

// width: the bubble fills this width (Home: the page width inside its margins), so it lines up with the cards under
// it instead of leaving a gap on the right (Tyson 08/12). Asleep, it stays a small bubble.
export function AlexBubble({ y, top, left = 16, width, onHeight }: { y: SharedValue<number>; top: number; left?: number; width: number; onHeight?: (h: number) => void }) {
  const { theme } = useTheme();
  const t = useT();
  const { push } = useNav();
  const sheet = useActionSheet();
  const { playTrack } = usePlayerPick('playTrack');
  const reduced = useReducedMotion();
  const me = useProfile();
  const { phase, card } = useAlexSay();
  const [box, setBox] = useState({ w: 0, h: 0 });
  const [busy, setBusy] = useState(false);

  // 1 = out, 0 = tucked into Alex. Down hides, up shows, the top of the page always shows
  const show = useSharedValue(1);
  useAnimatedReaction(
    () => y.value,
    (v, prev) => {
      if (prev == null) return;
      const d = v - prev;
      const want = v < 30 ? 1 : d > 4 ? 0 : d < -6 ? 1 : -1;
      if (want === -1) return;
      if (want === 1 && show.value < 1) show.value = withTiming(1, { duration: 240, easing: EASE_OUT });
      else if (want === 0 && show.value > 0) show.value = withTiming(0, { duration: 160, easing: EASE_OUT }); // leaves faster than it comes
    }
  );
  // grows out of Alex (above, to the left): the corner nearest him stays put
  const style = useAnimatedStyle(() => {
    const s = show.value;
    return reduced ? { opacity: s } : { opacity: s, transform: [{ translateY: (1 - s) * -14 }, { scale: 0.6 + 0.4 * s }] };
  });
  const touch = useAnimatedProps(() => ({ pointerEvents: (show.value > 0.5 ? 'box-none' : 'none') as 'box-none' | 'none' }));

  const pop = popMode.on;
  const dark = theme.colors.glassTint === 'dark';
  const fill = pop ? theme.colors.surface : dark ? 'rgba(44,44,50,0.96)' : 'rgba(255,255,255,0.97)';
  const edge = pop ? popMode.ink : dark ? 'rgba(255,255,255,0.14)' : 'rgba(0,0,0,0.1)';
  const ink = pop ? popMode.ink : theme.colors.text;
  const soft = pop ? popMode.ink : theme.colors.textSecondary;
  const name = me.name.split(' ').slice(-1)[0] || me.name; // Vietnamese given name comes last
  const asleep = phase === 'asleep';
  const line = t(`alexSay.${phase}` as StringKey, { name });

  const open = () => {
    if (!card) return;
    log('ui', `alex bubble: open ${phase} → ${card.title}`);
    push({ type: 'collection', source: 'yt', kind: 'playlist', id: card.id, title: card.title, thumb: card.thumb });
  };
  // the play button really plays: load the playlist's songs, start the first one
  const play = async () => {
    if (!card || busy) return;
    setBusy(true);
    log('ui', `alex bubble: play ${phase} → ${card.title}`);
    try {
      const col = await ytmusic().getCollection('playlist', card.id, 60);
      const list = col.songs.map(toTrack);
      if (!list.length) throw new Error('empty');
      playTrack(list[0], list, { kind: 'playlist', id: card.id, title: card.title, thumb: card.thumb });
    } catch {
      sheet.toast(t('moment.fail'));
    }
    setBusy(false);
  };

  return (
    <>
      {asleep && <Zzz left={left + 40} top={top - 62} />}
      <Animated.View animatedProps={touch} style={[styles.wrap, { top: top - TAIL_H, left, transformOrigin: 'left top' }, asleep ? { maxWidth: width } : { width }, style]}>
        {/* soft shadow under the body only (the tail is too thin to cast one) */}
        <View pointerEvents="none" style={[styles.shadow, { top: TAIL_H }, pop && { boxShadow: undefined }]} />
        {box.w > 0 && (
          <Svg pointerEvents="none" width={box.w} height={box.h + TAIL_H} style={StyleSheet.absoluteFill}>
            <Path d={bubblePath(box.w, box.h)} fill={fill} stroke={edge} strokeWidth={pop ? 2 : 1} strokeLinejoin="round" />
          </Svg>
        )}
        <View
          style={[styles.body, { marginTop: TAIL_H }, asleep && styles.bodySmall]}
          onLayout={(e) => {
            const { width, height } = e.nativeEvent.layout;
            if (Math.abs(width - box.w) > 0.5 || Math.abs(height - box.h) > 0.5) {
              setBox({ w: width, h: height });
              onHeight?.(height);
            }
          }}
        >
          <Text numberOfLines={2} style={[styles.line, { color: asleep ? soft : ink }]}>
            {line}
          </Text>
          {card && (
            <Tap kind="row" radius={14} onPress={open} accessibilityLabel={card.title} style={[styles.row, { backgroundColor: pop ? 'rgba(17,17,17,0.06)' : dark ? 'rgba(255,255,255,0.08)' : 'rgba(0,0,0,0.05)' }]}>
              {card.thumb ? <SmartImage url={card.thumb} size={120} style={styles.cover} /> : <View style={[styles.cover, { backgroundColor: theme.colors.skeleton }]} />}
              <View style={{ flex: 1, minWidth: 0 }}>
                <Text numberOfLines={1} style={{ color: ink, fontSize: 13.5, fontWeight: '600' }}>
                  {card.title}
                </Text>
                <Text numberOfLines={1} style={{ color: soft, fontSize: 11.5, marginTop: 1 }}>
                  {t('alexSay.forYou')}
                </Text>
              </View>
              <Tap kind="button" radius={16} haptic="light" onPress={play} hitSlop={8} accessibilityLabel={t('home.play')} style={[styles.play, { backgroundColor: pop ? theme.colors.accent : dark ? 'rgba(255,255,255,0.16)' : 'rgba(0,0,0,0.08)' }]}>
                {busy ? <ActivityIndicator size="small" color={ink} /> : <Text style={{ color: pop ? theme.colors.onAccent : ink, fontSize: 11, marginLeft: 2 }}>▶</Text>}
              </Tap>
            </Tap>
          )}
        </View>
      </Animated.View>
    </>
  );
}

const styles = StyleSheet.create({
  wrap: { position: 'absolute', zIndex: 19 },
  shadow: { position: 'absolute', left: 0, right: 0, bottom: 0, borderRadius: R, boxShadow: '0px 8px 22px rgba(0,0,0,0.28)' },
  body: { paddingTop: 11, paddingBottom: 10, paddingLeft: 14, paddingRight: 12, minWidth: 150 },
  bodySmall: { paddingTop: 10, paddingBottom: 10, paddingRight: 16, minWidth: 0 },
  line: { fontSize: 15, lineHeight: 20, fontWeight: '500' },
  row: { flexDirection: 'row', alignItems: 'center', gap: 10, marginTop: 9, marginLeft: -6, padding: 6, paddingRight: 8, borderRadius: 14 },
  cover: { width: 34, height: 34, borderRadius: 9 },
  play: { width: 32, height: 32, borderRadius: 16, alignItems: 'center', justifyContent: 'center' },
});
