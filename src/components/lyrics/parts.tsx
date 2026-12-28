// Parts both lyric tools are built from (28/12). Colours come from the popup look of the theme in use.
import React, { useEffect, useState } from 'react';
import { StyleSheet, Text as RNText, View, type StyleProp, type TextStyle } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import type { LyricMode } from '../../music/lyricTime';
import { sungAt, wordsIn, type LyricLine } from '../../music/lyricTime';
import type { PopLook } from '../kit/Popup';
import { Tap } from '../Tap';
import { Text } from '../T';

export type Icon = React.ComponentProps<typeof Ionicons>['name'];
export const alpha = (hex: string, a: number) => (/^#[0-9a-f]{6}$/i.test(hex) ? `rgba(${parseInt(hex.slice(1, 3), 16)},${parseInt(hex.slice(3, 5), 16)},${parseInt(hex.slice(5, 7), 16)},${a})` : hex);
export const clock = (s: number) => `${Math.floor(Math.max(0, s) / 60)}:${String(Math.floor(Math.max(0, s) % 60)).padStart(2, '0')}`;

export function ToolHead({ look, title, save, onBack, onSave, backLabel, disabled }: { look: PopLook; title: string; save: string; onBack: () => void; onSave: () => void; backLabel: string; disabled?: boolean }) {
  const insets = useSafeAreaInsets();
  return (
    <View style={{ paddingTop: insets.top, paddingLeft: insets.left, paddingRight: insets.right }}>
      <View style={styles.head}>
        <Tap kind="button" radius={22} haptic="light" onPress={onBack} accessibilityLabel={backLabel} style={styles.back}>
          <Ionicons name="chevron-back" size={26} color={look.ink} />
        </Tap>
        <Text numberOfLines={1} accessibilityRole="header" style={{ flex: 1, textAlign: 'center', color: look.ink, fontSize: 17, lineHeight: 23, fontWeight: '600' }}>{title}</Text>
        <Tap kind="button" radius={Math.min(look.btnR, 14)} haptic="light" disabled={disabled} onPress={onSave} accessibilityLabel={save} style={[styles.save, { borderRadius: Math.min(look.btnR, 14), backgroundColor: look.accent, opacity: disabled ? 0.4 : 1 }, look.edge]}>
          <Text numberOfLines={1} style={{ color: look.onAccent, fontSize: 15, fontWeight: '600' }}>{save}</Text>
        </Tap>
      </View>
    </View>
  );
}

export function Pick<K extends string>({ look, items, value, onChange }: { look: PopLook; items: { id: K; label: string }[]; value: K; onChange: (k: K) => void }) {
  const r = Math.min(look.btnR, 14);
  return (
    <View accessibilityRole="radiogroup" style={[{ flexDirection: 'row', padding: 3, borderRadius: r, borderCurve: 'continuous', backgroundColor: look.fill }, look.edge]}>
      {items.map((x) => {
        const on = x.id === value;
        return (
          <Tap key={x.id} kind="button" radius={r - 3} haptic="select" onPress={() => onChange(x.id)} accessibilityRole="radio" accessibilityState={{ selected: on }} accessibilityLabel={x.label} style={{ minHeight: 36, paddingHorizontal: 15, borderRadius: r - 3, borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center', backgroundColor: on ? look.accent : 'transparent' }}>
            <Text numberOfLines={1} style={{ color: on ? look.onAccent : look.soft, fontSize: 14, fontWeight: '600' }}>{x.label}</Text>
          </Tap>
        );
      })}
    </View>
  );
}

export function PlayButton({ look, on, label, onPress }: { look: PopLook; on: boolean; label: string; onPress: () => void }) {
  return (
    <Tap kind="button" radius={26} haptic="light" onPress={onPress} accessibilityLabel={label} style={{ width: 52, height: 48, alignItems: 'center', justifyContent: 'center' }}>
      <Ionicons name={on ? 'pause' : 'play'} size={30} color={look.ink} style={on ? undefined : { marginLeft: 3 }} />
    </Tap>
  );
}

// the line being sung and its words, read a dozen times a second; draws again only when a word changes
export function useSungNow(lines: LyricLine[], now: () => number, add: () => number, mode: LyricMode | undefined, live: unknown) {
  const [at, setAt] = useState({ i: -1, n: 0 });
  useEffect(() => {
    const tick = () => {
      const x = sungAt(lines, now() + add(), mode);
      setAt((a) => (a.i === x.i && a.n === x.n ? a : x));
    };
    tick();
    const id = setInterval(tick, 60);
    return () => clearInterval(id);
  }, [lines, mode, live]); // eslint-disable-line react-hooks/exhaustive-deps
  return at;
}

export function Words({ text, n, ink, rest, style }: { text: string; n: number; ink: string; rest: string; style: StyleProp<TextStyle> }) {
  const w = wordsIn(text);
  return (
    <Text style={[style, { color: ink }]}>
      {w.slice(0, n).join(' ')}
      {n < w.length ? <RNText style={{ color: rest }}>{`${n ? ' ' : ''}${w.slice(n).join(' ')}`}</RNText> : null}
    </Text>
  );
}

const styles = StyleSheet.create({
  head: { height: 52, flexDirection: 'row', alignItems: 'center', paddingHorizontal: 8 },
  back: { width: 68, height: 48, justifyContent: 'center', paddingLeft: 6 },
  save: { minWidth: 60, height: 38, marginRight: 8, paddingHorizontal: 15, alignItems: 'center', justifyContent: 'center', borderCurve: 'continuous' },
});
