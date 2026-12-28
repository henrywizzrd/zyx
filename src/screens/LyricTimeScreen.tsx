// ••• › Lyrics timing (28/12, Tyson; approved mock "ZYX: chỉnh lời bài hát"). The song plays, its words run large in the
// middle, and a ruler under them moves all of them earlier or later, 0.1 s a step. "Catch it by ear": a tap at the start of
// a few lines works the shift out. Word by word or whole lines is chosen here for this song. Nothing is kept before Save.
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { ActivityIndicator, StyleSheet, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { LinearGradient } from 'expo-linear-gradient';
import { GestureDetector, usePanGesture } from 'react-native-gesture-handler';
import Animated, { useAnimatedReaction, useAnimatedStyle, useSharedValue, withTiming } from 'react-native-reanimated';
import { scheduleOnRN } from 'react-native-worklets';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { hapticTick } from '../components/haptics';
import { useSongClock } from '../components/lyrics/clock';
import type { ToolProps } from '../components/lyrics/host';
import { alpha, Pick, PlayButton, ToolHead, useSungNow, Words } from '../components/lyrics/parts';
import { PopButtons } from '../components/kit/Popup';
import { useScreenSize } from '../components/ScreenSize';
import { Tap } from '../components/Tap';
import { Text } from '../components/T';
import { getLyricEdit, saveLyricEdit } from '../data/lyricEdits';
import { useT } from '../i18n';
import { useFoundLyrics } from '../music/lyrics';
import { applyEdit, leadOf, type LyricMode } from '../music/lyricTime';
import { useTheme } from '../theme/ThemeProvider';

const MAX = 5; // seconds either way
const STEP = 110; // points to a second on the ruler
const HAND = 0.1; // a finger comes down this long after the ear hears it
const clampOff = (v: number) => {
  'worklet';
  return Math.max(-MAX, Math.min(MAX, v));
};

export function LyricTimeScreen({ track, look, ready, onClose, onSwitch }: ToolProps) {
  const t = useT();
  const { language, player } = useTheme().theme;
  const insets = useSafeAreaInsets();
  const { height } = useScreenSize();
  const small = height - insets.top - insets.bottom < 660;
  const c = useSongClock(track);
  const found = useFoundLyrics(track, true, c.duration);
  const [was] = useState(() => getLyricEdit(track.id));
  const lyrics = useMemo(() => applyEdit(found.lyrics, was?.lines ? { lines: was.lines } : null), [found.lyrics, was]);
  const lines = useMemo(() => (lyrics?.synced ? lyrics.lines.filter((l) => l.t !== null && l.text.trim()) : []), [lyrics]);
  const [mode, setMode] = useState<LyricMode>(was?.mode ?? (player.look === 'paper' || player.look === 'code' || (player.look === 'halo' && player.lyricLook === 'space') ? 'word' : 'line'));
  const touched = useRef(false); // the way the words run was picked here: otherwise the player keeps its own
  const [off, setOff] = useState(was?.off ?? 0);
  const offNow = useRef(off);
  const sv = useSharedValue(off);
  const started = useRef(false);
  const lead = leadOf(lyrics);

  // the song plays as soon as the screen stands still
  useEffect(() => {
    if (!ready || started.current || !lines.length) return;
    started.current = true;
    c.play(true);
  }, [ready, lines.length]); // eslint-disable-line react-hooks/exhaustive-deps

  const show = useCallback((tenths: number) => {
    const v = tenths / 10;
    if (v === offNow.current) return;
    offNow.current = v;
    setOff(v);
    hapticTick();
  }, []);
  useAnimatedReaction(
    () => Math.round(sv.get() * 10),
    (v, b) => {
      if (b !== null && v !== b) scheduleOnRN(show, v);
    }
  );
  const go = (v: number) => sv.set(withTiming(clampOff(Math.round(v * 10) / 10), { duration: 180 }));
  const x0 = useSharedValue(0);
  const pan = usePanGesture({
    activeOffsetX: [-4, 4],
    failOffsetY: [-24, 24],
    onActivate: () => {
      'worklet';
      x0.set(sv.get());
    },
    onUpdate: (e) => {
      'worklet';
      sv.set(clampOff(x0.get() - e.translationX / STEP));
    },
    onDeactivate: (e) => {
      'worklet';
      sv.set(withTiming(clampOff(Math.round((sv.get() - e.velocityX / STEP / 12) * 10) / 10), { duration: 260 }));
    },
  });
  const rule = useAnimatedStyle(() => ({ transform: [{ translateX: -sv.get() * STEP }] }));

  const at = useSungNow(lines, c.now, () => lead - offNow.current, mode, off);
  const [ears, setEars] = useState<number[]>([]);
  const [hint, setHint] = useState<string | null>(null);
  const catchLine = () => {
    if (!c.playing) {
      c.play(true);
      return;
    }
    const when = c.now() - HAND;
    const near = ears.length ? offNow.current : 0;
    const d = lines.map((l) => when - (l.t as number)).sort((a, b) => Math.abs(a - near) - Math.abs(b - near))[0];
    if (d === undefined || Math.abs(d) > 3) return setHint(t('lyricTool.earFar'));
    setHint(null);
    const all = [...ears, d].slice(-7);
    setEars(all);
    go([...all].sort((a, b) => a - b)[Math.floor(all.length / 2)]);
  };
  const save = () => {
    saveLyricEdit(track.id, { ...was, off: off || undefined, mode: touched.current ? mode : was?.mode });
    onClose();
  };
  const num = (v: number) => `${v > 0 ? '+' : v < 0 ? '−' : ''}${Math.abs(v).toFixed(1)}`.replace('.', language === 'vi' ? ',' : '.');
  const line = (i: number) => lines[i]?.text ?? ' ';
  const body = { color: alpha(look.ink, 0.36), fontSize: 18, lineHeight: 25, fontWeight: '600' as const, textAlign: 'center' as const };
  const pane = { borderRadius: look.radius > 30 ? 24 : 18, borderCurve: 'continuous' as const, backgroundColor: look.fill };

  return (
    <View style={{ flex: 1, paddingBottom: Math.max(10, insets.bottom) }}>
      <ToolHead look={look} title={t('lyricTool.time')} save={t('lyricTool.save')} backLabel={t('common.close')} onBack={onClose} onSave={save} disabled={!lines.length} />
      {!lines.length ? (
        <View style={{ flex: 1, justifyContent: 'center' }}>
          {found.status !== 'done' ? (
            <ActivityIndicator color={look.ink} />
          ) : (
            <>
              <Text style={{ color: look.ink, fontSize: 18, lineHeight: 26, fontWeight: '500', textAlign: 'center', paddingHorizontal: 40, marginBottom: 24 }}>{t(lyrics ? 'lyricTool.noTimes' : 'lyricTool.noLyrics')}</Text>
              <PopButtons look={look} main={{ label: t('lyricTool.edit'), onPress: () => onSwitch('edit') }} />
            </>
          )}
        </View>
      ) : (
        <>
          <View style={{ alignItems: 'center', marginTop: 4 }}>
            <Pick look={look} value={mode} onChange={(m) => ((touched.current = true), setMode(m))} items={[{ id: 'word', label: t('lyricTool.byWord') }, { id: 'line', label: t('lyricTool.byLine') }]} />
          </View>
          <View style={{ flex: 1, justifyContent: 'center', gap: 16, paddingHorizontal: 28, overflow: 'hidden' }}>
            {small ? null : <Text numberOfLines={2} style={body}>{line(at.i - 1)}</Text>}
            <View style={{ minHeight: small ? 68 : 84, justifyContent: 'center' }}>
              <Words text={at.i < 0 ? '♪' : line(at.i)} n={at.i < 0 ? 0 : at.n} ink={look.ink} rest={alpha(look.ink, 0.36)} style={{ fontSize: small ? 26 : 32, lineHeight: small ? 34 : 41, fontWeight: '700', textAlign: 'center' }} />
            </View>
            {small ? null : <Text numberOfLines={2} style={body}>{line(at.i + 1)}</Text>}
          </View>

          <View accessible accessibilityRole="adjustable" accessibilityLabel={t('lyricTool.time')} accessibilityValue={{ text: `${num(off)} ${t('lyricTool.sec')}` }} accessibilityActions={[{ name: 'increment' }, { name: 'decrement' }]} onAccessibilityAction={(e) => go(offNow.current + (e.nativeEvent.actionName === 'increment' ? 0.1 : -0.1))}>
            <View style={{ flexDirection: 'row', justifyContent: 'center', alignItems: 'baseline', gap: 6 }}>
              <Text style={{ color: look.ink, fontSize: small ? 42 : 54, lineHeight: small ? 48 : 60, fontWeight: '600', fontVariant: ['tabular-nums'] }}>{num(off)}</Text>
              <Text style={{ color: look.soft, fontSize: 17 }}>{t('lyricTool.sec')}</Text>
            </View>
            <Text style={{ color: look.soft, fontSize: 14, lineHeight: 20, textAlign: 'center' }}>{t(off < 0 ? 'lyricTool.isEarlier' : off > 0 ? 'lyricTool.isLater' : 'lyricTool.isSame')}</Text>
            <GestureDetector gesture={pan}>
              <View collapsable={false} style={{ height: 74, marginTop: small ? 4 : 12, overflow: 'hidden' }}>
                <Animated.View style={[{ position: 'absolute', left: '50%', top: 0, bottom: 0, width: 1 }, rule]}>
                  <Ruler ink={look.ink} soft={look.soft} />
                </Animated.View>
                <LinearGradient pointerEvents="none" colors={[look.sheet, alpha(look.sheet, 0)]} start={{ x: 0, y: 0 }} end={{ x: 1, y: 0 }} style={[styles.side, { left: 0 }]} />
                <LinearGradient pointerEvents="none" colors={[alpha(look.sheet, 0), look.sheet]} start={{ x: 0, y: 0 }} end={{ x: 1, y: 0 }} style={[styles.side, { right: 0 }]} />
                <View pointerEvents="none" style={{ position: 'absolute', left: '50%', top: 0, width: 4, height: 42, marginLeft: -2, borderRadius: 2, backgroundColor: look.accent }} />
              </View>
            </GestureDetector>
          </View>
          <View style={styles.nudge}>
            <Nudge look={look} icon="chevron-back" label={t('lyricTool.earlier')} onPress={() => go(offNow.current - 0.1)} />
            <Nudge look={look} label={t('lyricTool.zero')} onPress={() => (setEars([]), setHint(null), go(0))} />
            <Nudge look={look} icon="chevron-forward" label={t('lyricTool.later')} onPress={() => go(offNow.current + 0.1)} />
          </View>

          <View style={[styles.ear, pane, look.edge, small && { marginTop: 6, paddingVertical: 12 }]}>
            <View style={{ flex: 1 }}>
              <Text style={{ color: look.ink, fontSize: 16, lineHeight: 22, fontWeight: '600' }}>{ears.length ? t('lyricTool.earGot', { n: ears.length }) : t('lyricTool.ear')}</Text>
              <Text style={{ color: look.soft, fontSize: 13, lineHeight: 18, marginTop: 2 }}>{hint ?? (!ears.length ? t('lyricTool.earHint') : ears.length < 3 ? t('lyricTool.earMore', { n: 3 - ears.length }) : t('lyricTool.earDone'))}</Text>
            </View>
            {/* the time counts from the finger coming down */}
            <Tap kind="button" radius={18} haptic={false} onPressIn={catchLine} accessibilityLabel={t('lyricTool.tap')} style={[{ minWidth: 96, height: 64, paddingHorizontal: 14, borderRadius: Math.min(look.btnR, 18), borderCurve: 'continuous', alignItems: 'center', justifyContent: 'center', backgroundColor: look.accent }, look.edge]}>
              <Text style={{ color: look.onAccent, fontSize: 17, fontWeight: '700' }}>{t('lyricTool.tap')}</Text>
            </Tap>
          </View>
          <View style={styles.foot}>
            <PlayButton look={look} on={c.playing} label={t(c.playing ? 'lyricTool.pause' : 'lyricTool.play')} onPress={c.toggle} />
            <SongBar c={c} look={look} />
          </View>
        </>
      )}
    </View>
  );
}

const Ruler = React.memo(function Ruler({ ink, soft }: { ink: string; soft: string }) {
  return (
    <>
      {Array.from({ length: MAX * 20 + 1 }, (_, k) => {
        const i = k - MAX * 10;
        const whole = i % 10 === 0;
        const half = i % 5 === 0;
        return <View key={k} style={{ position: 'absolute', left: (i / 10) * STEP - 1, top: whole ? 8 : half ? 14 : 18, width: 2, height: whole ? 30 : half ? 20 : 14, borderRadius: 1, backgroundColor: whole ? ink : alpha(ink, half ? 0.6 : 0.34) }} />;
      })}
      {Array.from({ length: MAX * 2 + 1 }, (_, k) => {
        const s = k - MAX;
        return <Text key={`n${k}`} style={{ position: 'absolute', left: s * STEP - 24, top: 50, width: 48, textAlign: 'center', color: soft, fontSize: 12, fontWeight: '600' }}>{s > 0 ? `+${s}` : s < 0 ? `−${-s}` : '0'}</Text>;
      })}
    </>
  );
});

function Nudge({ look, icon, label, onPress }: { look: ToolProps['look']; icon?: 'chevron-back' | 'chevron-forward'; label: string; onPress: () => void }) {
  return (
    <Tap kind="button" radius={14} haptic={false} onPress={onPress} accessibilityLabel={label} style={{ minHeight: 44, minWidth: 64, paddingHorizontal: 8, flexDirection: 'row', gap: 4, alignItems: 'center', justifyContent: 'center' }}>
      {icon === 'chevron-back' ? <Ionicons name={icon} size={17} color={look.ink} /> : null}
      <Text style={{ color: look.ink, fontSize: 14, fontWeight: '600' }}>{label}</Text>
      {icon === 'chevron-forward' ? <Ionicons name={icon} size={17} color={look.ink} /> : null}
    </Tap>
  );
}

// where the song is; drag or tap to go elsewhere
function SongBar({ c, look }: { c: ReturnType<typeof useSongClock>; look: ToolProps['look'] }) {
  const w = useSharedValue(1);
  const dur = Math.max(1, c.duration);
  const { pos, held, seek } = c;
  const fill = useAnimatedStyle(() => ({ transform: [{ translateX: (Math.min(1, pos.get() / dur) - 1) * w.get() }] }));
  const pan = usePanGesture({
    minDistance: 0,
    onActivate: (e) => {
      'worklet';
      held.set(true);
      pos.set(Math.max(0, Math.min(1, e.x / w.get())) * dur);
    },
    onUpdate: (e) => {
      'worklet';
      pos.set(Math.max(0, Math.min(1, e.x / w.get())) * dur);
    },
    onFinalize: () => {
      'worklet';
      if (!held.get()) return;
      held.set(false);
      scheduleOnRN(seek, pos.get());
    },
  });
  return (
    <GestureDetector gesture={pan}>
      <View collapsable={false} onLayout={(e) => w.set(e.nativeEvent.layout.width)} style={{ flex: 1, height: 44, justifyContent: 'center' }}>
        <View style={{ height: 6, borderRadius: 3, overflow: 'hidden', backgroundColor: alpha(look.ink, 0.18) }}>
          <Animated.View style={[{ width: '100%', height: 6, borderRadius: 3, backgroundColor: look.ink }, fill]} />
        </View>
      </View>
    </GestureDetector>
  );
}

const styles = StyleSheet.create({
  side: { position: 'absolute', top: 0, bottom: 0, width: 80 },
  nudge: { flexDirection: 'row', justifyContent: 'space-between', paddingHorizontal: 16 },
  ear: { marginHorizontal: 16, marginTop: 14, padding: 16, flexDirection: 'row', alignItems: 'center', gap: 14 },
  foot: { flexDirection: 'row', alignItems: 'center', gap: 10, paddingLeft: 10, paddingRight: 22, paddingTop: 10 },
});
