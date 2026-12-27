import { isCode, skinMode, CODE } from '../theme/skin';
import { EASE_OUT as SEG_EASE } from '../theme/motion';
import React from 'react';
import { StyleSheet, View } from 'react-native';
import { Text } from './T';
import Animated, { useAnimatedStyle, useReducedMotion, useSharedValue, withTiming } from 'react-native-reanimated';
import { Ionicons } from '@expo/vector-icons';
import { useTheme } from '../theme/ThemeProvider';
import { POP_ACCENTS, popMode } from '../theme/pop';
import { WinBar, WinFill, type IconName } from './codeui/Win';
import { FrostFill } from './kit/FrostFill';
import { GlassFill, glassShadow } from './Glass';
import { Tap } from './Tap';

// Building blocks for grouped settings pages (Settings, Dock, Theme Studio), from the approved 27/11 mockup:
// a group = a label + one card holding rows; each row = title (+ hint) on the left, a control on the right.
// Pop draws the label as a coloured tag sitting on the card's top edge; Glass shows it as small text above the card.

export const GROUP_COLORS = POP_ACCENTS;

// bare: the card alone, without its label (a row that continues the group above it, like Language under the
// Appearance tiles in Settings)
// foot: what the rows mean, in one small paragraph under the card, so the rows themselves stay one line each (25/12)
export function Group({ label, color, children, style, bare, foot, icon }: { icon?: IconName; label: string; color: string; children: React.ReactNode; style?: object; bare?: boolean; foot?: string }) {
  const { theme } = useTheme();
  const pop = theme.style === 'pop';
  const gs = glassShadow(0.8, theme.colors.glassTint !== 'dark');
  return (
    <View style={[{ marginTop: isCode() ? 12 : pop || skinMode.id === 'cartoon' ? 30 : 26 }, style]}>
      {bare || isCode() ? null : pop ? (
        <View style={[styles.tag, { backgroundColor: color, borderColor: '#111111', borderWidth: Math.min(popMode.line, 2.5) }]}>
          <Text style={styles.tagText}>{label}</Text>
        </View>
      ) : (
        <Text style={[styles.glassLabel, { color: theme.colors.textSecondary }, skinMode.id === 'cartoon' && { marginBottom: 14 }]}>{label}</Text>
      )}
      {/* 11/12 (Tyson): every Settings group is a light frost (was glass + shadow) */}
      {isCode() ? (
        <View style={[styles.card, bare && { paddingTop: 2 }]}>
          <WinFill />
          {bare ? null : <View style={{ marginHorizontal: -14 }}><WinBar name={label} icon={icon ?? 'terminal-outline'} /></View>}
          {children}
          {foot ? <Text style={{ color: theme.colors.textSecondary, fontSize: 13, lineHeight: 18, marginTop: 4, marginBottom: 12 }}>{foot}</Text> : null}
        </View>
      ) : skinMode.id === 'material' ? (
        // Material: every row is its own block, 3 pt apart; the group's outer corners are cut large, the inner ones stay small
        <View style={{ borderRadius: 22, borderCurve: 'continuous', overflow: 'hidden', gap: 3 }}>{children}</View>
      ) : (
        <View style={styles.card}>
          <FrostFill radius={20} />
          <View style={{ paddingTop: pop && !bare ? 8 : skinMode.id === 'cartoon' ? 10 : 0 }}>{children}</View>
        </View>
      )}
      {foot && !isCode() ? <Text style={{ color: theme.colors.textSecondary, fontSize: 13, lineHeight: 18, marginTop: pop ? 12 : 8, marginHorizontal: 14 }}>{foot}</Text> : null}
    </View>
  );
}

export function Row({
  title,
  hint,
  right,
  left,
  onPress,
  first,
  danger,
  under,
}: {
  title: string;
  hint?: string;
  right?: React.ReactNode;
  left?: React.ReactNode;
  onPress?: () => void;
  first?: boolean;
  danger?: boolean;
  under?: React.ReactNode; // something thin under the title (Support's bar)
}) {
  const { theme } = useTheme();
  const pop = theme.style === 'pop';
  const body = (
    <>
      {left}
      {/* the title keeps at least ~45% of the row: a wide control (a 4-option Seg) moves to its own line, right-aligned,
          instead of squeezing the title into one letter per line (Theme Studio, 05/12) */}
      {/* with an icon square on the left (Settings, 07/12) the title only keeps ~76 pt, so a 2-option switch still fits
          beside it; without one it keeps 45% as before */}
      <View style={{ flex: 1, minWidth: left ? 76 : '45%' }}>
        <Text style={{ color: danger ? '#E5484D' : theme.colors.text, fontSize: 16, fontWeight: pop ? '700' : '500' }}>{title}</Text>
        {!!hint && <Text style={{ color: theme.colors.textSecondary, fontSize: 13, marginTop: 2, lineHeight: 17 }}>{hint}</Text>}
        {under}
      </View>
      {right}
    </>
  );
  const block = skinMode.id === 'material' ? { backgroundColor: theme.colors.surface, borderRadius: 6, paddingHorizontal: 14 } : null;
  const sep = first || block
    ? null
    : pop
    ? { borderTopWidth: 1.5, borderStyle: 'dashed' as const, borderTopColor: `${theme.colors.border}44` }
    : { borderTopWidth: StyleSheet.hairlineWidth, borderTopColor: theme.colors.border };
  return onPress ? (
    <Tap kind="row" radius={12} onPress={onPress} style={[styles.row, sep, block]}>
      {body}
    </Tap>
  ) : (
    <View style={[styles.row, sep, block]}>{body}</View>
  );
}

export function Chevron({ value }: { value?: string }) {
  const { theme } = useTheme();
  return (
    <View style={{ flexDirection: 'row', alignItems: 'center', gap: 4, maxWidth: '50%' }}>
      {!!value && (
        <Text numberOfLines={1} style={{ color: theme.colors.textSecondary, fontSize: 15, flexShrink: 1 }}>
          {value}
        </Text>
      )}
      <Ionicons name="chevron-forward" size={16} color={theme.colors.textSecondary} style={{ opacity: 0.6 }} />
    </View>
  );
}

// Segmented choice (2–4 short options): a quiet track with the chosen option on a raised knob that slides to the tapped
// one (200 ms, strong ease-out). 25/12: it was an outlined pill filled with the accent; Pop keeps its outline and accent.
// Options have their own widths, so each one's place is measured. wide: fills the row, every option the same width.
// value null: nothing chosen (a photo stands behind the page instead of light or dark)
export function Seg<T extends string>({ options, value, onSelect, labels, wide }: { options: readonly T[]; value: T | null; onSelect: (v: T) => void; labels?: Partial<Record<T, string>>; wide?: boolean }) {
  const { theme } = useTheme();
  const pop = theme.style === 'pop';
  const reduced = useReducedMotion();
  const { accent, onAccent, text, textSecondary, border } = theme.colors;
  const dark = theme.colors.glassTint === 'dark';
  const line = pop ? Math.min(popMode.line, 2.5) : 0;
  const [spots, setSpots] = React.useState<Record<string, { x: number; w: number }>>({});
  const x = useSharedValue(-1);
  const w = useSharedValue(0);
  const spot = value == null ? undefined : spots[value];
  React.useEffect(() => {
    if (!spot) {
      x.set(-1);
      return;
    }
    if (x.get() < 0 || reduced) {
      x.set(spot.x); // first layout: no slide
      w.set(spot.w);
    } else {
      x.set(withTiming(spot.x, { duration: 200, easing: SEG_EASE }));
      w.set(withTiming(spot.w, { duration: 200, easing: SEG_EASE }));
    }
  }, [spot?.x, spot?.w]); // eslint-disable-line react-hooks/exhaustive-deps
  const fill = useAnimatedStyle(() => ({ opacity: x.get() < 0 ? 0 : 1, transform: [{ translateX: Math.max(0, x.get()) }], width: w.get() }));
  const r = wide ? 16 : 12;
  return (
    <View accessibilityRole="radiogroup" style={[styles.seg, pop ? { borderWidth: line, borderColor: border, borderRadius: 11, overflow: 'hidden', backgroundColor: theme.colors.surface } : { padding: wide ? 4 : 3, borderRadius: r }, wide && { alignSelf: 'stretch' }]}>
      {pop ? null : <View pointerEvents="none" style={[StyleSheet.absoluteFill, { borderRadius: r, borderCurve: 'continuous' }, isCode() ? { backgroundColor: CODE.field, borderWidth: 1, borderColor: CODE.blockEdge } : { backgroundColor: text, opacity: dark ? 0.12 : 0.07 }]} />}
      {/* the sliding knob (absolute, no children: animating its width is cheap) */}
      <Animated.View
        pointerEvents="none"
        style={[
          styles.segFill,
          pop ? { top: 0, bottom: 0, backgroundColor: accent } : { top: wide ? 4 : 3, bottom: wide ? 4 : 3, borderRadius: wide ? 12 : 9, borderCurve: 'continuous', backgroundColor: isCode() ? CODE.on : dark ? 'rgba(255,255,255,0.2)' : '#FFFFFF' },
          !pop && !dark && { boxShadow: '0px 1px 3px rgba(0,0,0,0.14)' },
          fill,
        ]}
      />
      {options.map((o, i) => {
        const on = o === value;
        return (
          <Tap
            kind="button"
            radius={12}
            haptic="select"
            key={o}
            onPress={() => onSelect(o)}
            hitSlop={{ top: 8, bottom: 8 }}
            accessibilityRole="radio"
            accessibilityState={{ selected: on }}
            onLayout={(e: { nativeEvent: { layout: { x: number; width: number } } }) => {
              const { x: lx, width } = e.nativeEvent.layout;
              setSpots((p) => (p[o]?.x === lx && p[o]?.w === width ? p : { ...p, [o]: { x: lx, w: width } }));
            }}
            style={[styles.segItem, wide && { flex: 1, height: 38, paddingHorizontal: 4 }, pop && i > 0 && { borderLeftWidth: line, borderLeftColor: border }]}
          >
            <Text numberOfLines={1} adjustsFontSizeToFit minimumFontScale={0.8} style={{ color: on ? (pop ? onAccent : text) : pop ? text : textSecondary, fontWeight: on || pop ? '600' : '500', fontSize: wide ? 15 : 14 }}>{labels?.[o] ?? o}</Text>
          </Tap>
        );
      })}
    </View>
  );
}

// 25/12: drawn by the app instead of the system switch, which became a wide pill on iOS 26 and looks different on Android
export function Toggle({ value, onChange, label }: { value: boolean; onChange: (v: boolean) => void; label?: string }) {
  const { theme } = useTheme();
  const pop = theme.style === 'pop';
  const reduced = useReducedMotion();
  const at = useSharedValue(value ? 1 : 0);
  React.useEffect(() => {
    at.set(reduced ? (value ? 1 : 0) : withTiming(value ? 1 : 0, { duration: 180, easing: SEG_EASE }));
  }, [value, reduced, at]);
  const on = pop ? POP_ACCENTS.mint : theme.colors.accent;
  const off = theme.colors.switchOff;
  const track = useAnimatedStyle(() => ({ opacity: at.get() }));
  const knob = useAnimatedStyle(() => ({ transform: [{ translateX: at.get() * 18 }] }));
  return (
    <Tap kind="button" radius={14} haptic="select" hitSlop={10} onPress={() => onChange(!value)} accessibilityRole="switch" accessibilityState={{ checked: value }} accessibilityLabel={label} style={{ width: 46, height: 28 }}>
      <View style={{ width: 46, height: 28, borderRadius: 14, overflow: 'hidden', backgroundColor: off }}>
        <Animated.View style={[StyleSheet.absoluteFill, { backgroundColor: on }, track]} />
        {pop ? <View style={[StyleSheet.absoluteFill, { borderRadius: 14, borderWidth: 2, borderColor: theme.colors.border }]} /> : null}
        <Animated.View style={[{ position: 'absolute', left: 3, top: 3, width: 22, height: 22, borderRadius: 11, backgroundColor: pop ? '#111111' : value ? theme.colors.onAccent : '#FFFFFF' }, !pop && { boxShadow: '0px 1px 3px rgba(0,0,0,0.22)' }, knob]} />
      </View>
    </Tap>
  );
}

const styles = StyleSheet.create({
  tag: { position: 'absolute', top: -13, left: 12, zIndex: 2, borderRadius: 9, paddingHorizontal: 10, paddingVertical: 2 },
  tagText: { color: '#111111', fontWeight: '900', fontSize: 13 },
  glassLabel: { fontSize: 14, fontWeight: '500', marginBottom: 8, marginLeft: 14 },
  card: { borderRadius: 20, borderCurve: 'continuous', paddingHorizontal: 14, paddingVertical: 2 },
  row: { flexDirection: 'row', flexWrap: 'wrap', justifyContent: 'flex-end', alignItems: 'center', gap: 12, paddingVertical: 12, minHeight: 52 },
  seg: { flexDirection: 'row', borderCurve: 'continuous' },
  segItem: { paddingHorizontal: 11, height: 30, alignItems: 'center', justifyContent: 'center' },
  segFill: { position: 'absolute', left: 0 },
});

// Back button + big title for pages opened from Settings (Theme Studio, Dock)
// ink, paper: over the Paper style's picture (dark letters, a round of cream paper)
export function PageHeader({ title, right, ink, paper }: { title: string; right?: React.ReactNode; ink?: string; paper?: string }) {
  const { theme } = useTheme();
  const { useNav } = require('../nav/Nav') as typeof import('../nav/Nav');
  const { useAnimatedBack } = require('../nav/SwipeBack') as typeof import('../nav/SwipeBack');
  const { useDisplayFont } = require('../theme/fonts') as typeof import('../theme/fonts');
  const { pop: popPage } = useNav();
  const goBack = useAnimatedBack() ?? popPage;
  const df = useDisplayFont();
  const pop = theme.style === 'pop';
  return (
    <View style={{ flexDirection: 'row', alignItems: 'center', gap: 12 }}>
      <Tap
        kind="button"
        radius={14}
        onPress={goBack}
        hitSlop={10}
        style={[
          { width: 42, height: 42, alignItems: 'center', justifyContent: 'center', borderRadius: isCode() ? 14 : pop ? 12 : 21, borderCurve: 'continuous' },
          pop ? glassShadow(0.75) : paper ? { backgroundColor: paper, boxShadow: '0px 3px 6px rgba(0,0,0,0.4)' } : { overflow: 'hidden' },
        ]}
      >
        {pop ? <GlassFill radius={12} /> : paper ? null : <FrostFill radius={isCode() ? 14 : 21} />}
        <Ionicons name="chevron-back" size={24} color={ink ?? theme.colors.text} />
      </Tap>
      <Text numberOfLines={1} style={[{ flex: 1, color: ink ?? theme.colors.text, fontSize: 26, fontWeight: '600' }, df]}>{title}</Text>
      {right}
    </View>
  );
}
