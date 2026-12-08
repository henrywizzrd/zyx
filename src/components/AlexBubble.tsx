// Alex's speech bubble on Home (08/12, Tyson's sketch): a small floating line that comes out of Alex, under the header.
// It says what fits the hour and suggests a playlist for the user's taste (data/alexBrain.ts); tapping the playlist
// opens it. Scrolling down tucks the bubble back into Alex; scrolling up (or the top of the page) brings it out again.
// All on the UI thread. The bubble is a plain solid shape, not glass: it fades, and Liquid Glass must not.
import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import Animated, { useAnimatedProps, useAnimatedReaction, useAnimatedStyle, useReducedMotion, useSharedValue, withTiming, type SharedValue } from 'react-native-reanimated';
import { useTheme } from '../theme/ThemeProvider';
import { popMode } from '../theme/pop';
import { EASE_OUT } from '../theme/motion';
import { useT, type StringKey } from '../i18n';
import { useNav } from '../nav/Nav';
import { useProfile } from '../data/profile';
import { useAlexSay } from '../data/alexBrain';
import { log } from '../data/applog';
import { SmartImage } from './Cover';
import { Tap } from './Tap';

export const BUBBLE_H = 40;
export const BUBBLE_SPACE = BUBBLE_H + 4; // room the page keeps for it under the header row
const TAIL = 12;

export function AlexBubble({ y, top, left = 20, maxWidth }: { y: SharedValue<number>; top: number; left?: number; maxWidth: number }) {
  const { theme } = useTheme();
  const t = useT();
  const { push } = useNav();
  const reduced = useReducedMotion();
  const me = useProfile();
  const { phase, card } = useAlexSay();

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
  const fill = pop ? theme.colors.surface : dark ? 'rgba(34,34,40,0.94)' : 'rgba(255,255,255,0.96)';
  const edge = pop ? popMode.ink : dark ? 'rgba(255,255,255,0.16)' : 'rgba(0,0,0,0.1)';
  const ink = pop ? popMode.ink : theme.colors.text;
  const name = me.name.split(' ').slice(-1)[0] || me.name; // Vietnamese given name comes last
  const line = t(`alexSay.${phase}` as StringKey, { name });
  const open = () => {
    if (!card) return;
    log('ui', `alex bubble: ${phase} → ${card.title}`);
    push({ type: 'collection', source: 'yt', kind: 'playlist', id: card.id, title: card.title, thumb: card.thumb });
  };
  return (
    <Animated.View animatedProps={touch} style={[styles.wrap, { top, left, maxWidth, transformOrigin: 'left top' }, style]}>
      {/* the tail: a small diamond peeking out towards Alex */}
      <View style={[styles.tail, { backgroundColor: fill, borderColor: edge, borderLeftWidth: pop ? 2 : 1, borderTopWidth: pop ? 2 : 1 }]} />
      <View style={[styles.bubble, { backgroundColor: fill, borderColor: edge, borderWidth: pop ? 2 : 1 }]}>
        <Text numberOfLines={1} style={[styles.text, { color: ink }]}>
          {line}
        </Text>
        {card && (
          <Tap kind="button" radius={14} haptic="light" onPress={open} hitSlop={{ top: 8, bottom: 8, left: 4, right: 8 }} accessibilityLabel={card.title} style={[styles.chip, { backgroundColor: pop ? theme.colors.accent : dark ? 'rgba(255,255,255,0.14)' : 'rgba(0,0,0,0.07)' }]}>
            {!!card.thumb && <SmartImage url={card.thumb} size={96} style={styles.cover} />}
            <Text numberOfLines={1} style={[styles.chipText, { color: pop ? theme.colors.onAccent : ink }]}>
              {card.title}
            </Text>
          </Tap>
        )}
      </View>
    </Animated.View>
  );
}

const styles = StyleSheet.create({
  wrap: { position: 'absolute', zIndex: 19 },
  tail: { position: 'absolute', left: 14, top: -TAIL / 2 + 1, width: TAIL, height: TAIL, borderTopLeftRadius: 3, transform: [{ rotate: '45deg' }] },
  bubble: { height: BUBBLE_H, borderRadius: BUBBLE_H / 2, borderCurve: 'continuous', flexDirection: 'row', alignItems: 'center', gap: 8, paddingLeft: 14, paddingRight: 6, boxShadow: '0px 4px 14px rgba(0,0,0,0.25)' },
  text: { fontSize: 14, fontWeight: '700', flexShrink: 0 },
  chip: { height: 28, borderRadius: 14, flexDirection: 'row', alignItems: 'center', gap: 6, paddingLeft: 3, paddingRight: 10, flexShrink: 1, minWidth: 0 },
  cover: { width: 22, height: 22, borderRadius: 11 },
  chipText: { fontSize: 13, fontWeight: '700', flexShrink: 1 },
});
