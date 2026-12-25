// "Code" lyrics, the page (25/12, Tyson; approved mock "ZYX lyric gõ code"): the song typed as code on a curved old
// television, over whichever player is used. A tap brings up a terminal like the one in a code editor: play, previous,
// next, like, shuffle, loop and the time as commands, the queue and the audio modes as tabs. It leaves by itself.
// Opened by each player's lyrics button when Settings › Player › Lyrics is on Code (store.ts).
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { Pressable, ScrollView, StatusBar, StyleSheet, Text, View, type GestureResponderEvent } from 'react-native';
import { useFonts } from '@shopify/react-native-skia';
import Animated, { Easing, FadeIn, FadeOut, useAnimatedStyle, useReducedMotion, useSharedValue, withRepeat, withSequence, withTiming, type SharedValue } from 'react-native-reanimated';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useT } from '../../i18n';
import { useLyrics } from '../../music/lyrics';
import { FX_MODES, fxSupported, setFxMode, useFxMode, type FxMode } from '../../player/fxEngine';
import { usePlayerPick, useProgress } from '../../player/PlayerProvider';
import { fontsLoaded } from '../../theme/fonts';
import { openAudioMode } from '../AudioModeSheet';
import { useScreenSize } from '../ScreenSize';
import { Tap } from '../Tap';
import { CODE_FONT, CodeStage, type Area } from './CodeStage';
import { setCodeLyrics } from './store';
import { writeCode } from './write';

const PANEL = 304;
const SIDE = 372; // sideways the terminal stands on the right
const STAY = 4500; // the terminal leaves this long after the last touch while a song plays
const EASE = Easing.bezier(0.23, 1, 0.32, 1);
const G = '#38D39F', D = '#7C8296', Y = '#FFB13D', B = '#4DB5FF', W = '#E8E9EE';
const mm = (s: number) => `${Math.floor(Math.max(0, s) / 60)}:${String(Math.floor(Math.max(0, s) % 60)).padStart(2, '0')}`;
const FX_NAME: Record<FxMode, string> = { off: 'off', '8d': '8D', hall: 'hall', water: 'water' };
type TabId = 'term' | 'queue' | 'audio';

export function CodeLyrics({ active }: { active: boolean }) {
  const t = useT();
  const win = useScreenSize();
  const insets = useSafeAreaInsets();
  const reduced = useReducedMotion();
  const { track, duration, isPlaying } = usePlayerPick('track', 'duration', 'isPlaying');
  const lyr = useLyrics(track, true, duration);
  const fonts = useFonts({ [CODE_FONT]: [require('../../../assets/fonts/ZyxCode.ttf')] });
  const code = useMemo(() => (lyr.lyrics?.synced ? writeCode(track.title, lyr.lyrics.lines) : null), [lyr.lyrics, track.title]);
  const timed = !!code?.rows.length;

  const [up, setUp] = useState(true);
  const [tab, setTab] = useState<TabId>('term');
  const [touch, setTouch] = useState(0); // counts touches: each one keeps the terminal a little longer
  const held = useRef(false);
  const wake = useCallback(() => {
    setUp(true);
    setTouch((n) => n + 1);
  }, []);
  useEffect(() => {
    if (!up || !isPlaying || tab !== 'term' || !timed) return;
    const id = setTimeout(() => !held.current && setUp(false), STAY);
    return () => clearTimeout(id);
  }, [up, isPlaying, tab, touch, timed]);

  // the television takes what the terminal leaves
  const land = win.width > win.height;
  const box = useCallback(
    (open: boolean) => {
      const x = land ? insets.left : 0;
      const right = land ? (open ? SIDE + insets.right : insets.right) : 0;
      const bottom = land ? insets.bottom : open ? PANEL + insets.bottom : insets.bottom;
      return { x, y: insets.top, w: win.width - x - right, h: win.height - insets.top - bottom };
    },
    [land, insets, win.width, win.height]
  );
  const first = useMemo(() => box(true), []); // eslint-disable-line react-hooks/exhaustive-deps
  const ax = useSharedValue(first.x), ay = useSharedValue(first.y), aw = useSharedValue(first.w), ah = useSharedValue(first.h);
  const area = useMemo<Area>(() => ({ x: ax, y: ay, w: aw, h: ah }), [ax, ay, aw, ah]);
  const open = useSharedValue(1);
  useEffect(() => {
    const to = box(up);
    const cfg = { duration: reduced ? 1 : 380, easing: EASE };
    ax.value = withTiming(to.x, cfg);
    ay.value = withTiming(to.y, cfg);
    aw.value = withTiming(to.w, cfg);
    ah.value = withTiming(to.h, cfg);
    open.value = withTiming(up ? 1 : 0, cfg);
  }, [up, box, reduced]); // eslint-disable-line react-hooks/exhaustive-deps
  const size = land ? SIDE + insets.right : PANEL + insets.bottom;
  const slide = useAnimatedStyle(() => ({ transform: land ? [{ translateX: (1 - open.value) * (size + 4) }] : [{ translateY: (1 - open.value) * (size + 4) }] }));
  const accent = useSharedValue('#FFD84A');

  const note = lyr.status !== 'done' ? '// …' : timed ? '' : `// ${t('np.noTimedLyrics')}`;
  const plain = lyr.status === 'done' && !timed ? (lyr.lyrics?.lines ?? []) : [];
  return (
    <Animated.View entering={FadeIn.duration(220)} exiting={FadeOut.duration(180)} style={[StyleSheet.absoluteFill, { backgroundColor: '#050507', overflow: 'hidden' }]}>
      <StatusBar barStyle="light-content" />
      {timed && fonts && code ? (
        <CodeStage rows={code.rows} name={code.name} fonts={fonts} active={active} width={win.width} height={win.height} area={area} accent={accent} />
      ) : null}
      <Pressable accessibilityRole="button" accessibilityLabel={t('code.controls')} onPress={() => (up ? setUp(false) : wake())} style={StyleSheet.absoluteFill} />
      {note ? (
        <ScrollView
          pointerEvents={plain.length ? 'auto' : 'none'}
          style={{ position: 'absolute', left: insets.left, top: insets.top, right: land ? size : 0, bottom: land ? 0 : size }}
          contentContainerStyle={{ padding: 20 }}
        >
          <Mono color={D}>{note}</Mono>
          {plain.map((l, i) => (
            <Mono key={i} color={W} style={{ marginTop: 8, lineHeight: 22 }}>{l.text}</Mono>
          ))}
        </ScrollView>
      ) : null}
      <Animated.View
        pointerEvents={up ? 'auto' : 'none'}
        accessibilityElementsHidden={!up}
        importantForAccessibility={up ? 'auto' : 'no-hide-descendants'}
        style={[styles.panel, land ? { right: 0, top: 0, bottom: 0, width: size, paddingRight: insets.right, paddingTop: insets.top, borderLeftWidth: 1 } : { left: 0, right: 0, bottom: 0, height: size, paddingBottom: insets.bottom, borderTopWidth: 1 }, slide]}
      >
        <Terminal tab={tab} setTab={setTab} wake={wake} held={held} accent={accent} />
      </Animated.View>
    </Animated.View>
  );
}

function Mono({ children, color = W, style, lines }: { children: React.ReactNode; color?: string; style?: object; lines?: number }) {
  return (
    <Text maxFontSizeMultiplier={1.15} numberOfLines={lines} style={[{ fontFamily: fontsLoaded() ? CODE_FONT : undefined, fontSize: 13.5, color }, style]}>
      {children}
    </Text>
  );
}
const Prompt = ({ children }: { children?: React.ReactNode }) => (
  <Mono lines={1} style={{ flexShrink: 1 }}>
    <Text style={{ color: G }}>zyx </Text>
    <Text style={{ color: B }}>~/lyrics </Text>
    <Text style={{ color: D }}>{"$\u00a0"}</Text>
    {children}
  </Mono>
);

function Terminal({ tab, setTab, wake, held, accent }: { tab: TabId; setTab: (t: TabId) => void; wake: () => void; held: React.RefObject<boolean>; accent: SharedValue<string> }) {
  const t = useT();
  const { track, isPlaying, togglePlay, next, prev, shuffle, repeat, toggleShuffle, cycleRepeat, liked, toggleLike, queue, index, jumpTo, seekTo, duration } = usePlayerPick(
    'track', 'isPlaying', 'togglePlay', 'next', 'prev', 'shuffle', 'repeat', 'toggleShuffle', 'cycleRepeat', 'liked', 'toggleLike', 'queue', 'index', 'jumpTo', 'seekTo', 'duration'
  );
  const fx = useFxMode();
  const isLiked = liked.has(track.id);
  const after = queue.slice(index + 1, index + 31);
  // the last command types itself behind the prompt
  const [said, setSaid] = useState('');
  const typing = useRef<ReturnType<typeof setInterval> | null>(null);
  const say = useCallback((s: string) => {
    if (typing.current) clearInterval(typing.current);
    let n = 0;
    setSaid('');
    typing.current = setInterval(() => {
      setSaid(s.slice(0, ++n));
      if (n >= s.length && typing.current) clearInterval(typing.current);
    }, 28);
  }, []);
  useEffect(() => () => void (typing.current && clearInterval(typing.current)), []);
  const cmd = (label: string, says: string, color: string, run: () => void, a11y = label, body?: React.ReactNode) => (
    <Tap
      kind="button" radius={8} haptic="light" accessibilityLabel={a11y} style={styles.cmd}
      onPress={() => {
        wake();
        run();
        say(says);
      }}
    >
      <Mono color={color}>{body ?? label}</Mono>
    </Tap>
  );
  const tabs: [TabId, string, number?][] = [['term', 'TERMINAL'], ['queue', 'QUEUE', Math.max(0, queue.length - index - 1)], ['audio', 'AUDIO']];
  return (
    <View style={{ flex: 1 }}>
      <View style={styles.tabs}>
        {tabs.map(([id, name, n]) => (
          <Tap key={id} kind="button" radius={8} haptic="select" accessibilityLabel={name} accessibilityState={{ selected: tab === id }} onPress={() => (setTab(id), wake())} style={[styles.tab, { borderBottomColor: tab === id ? B : 'transparent' }]}>
            <Text maxFontSizeMultiplier={1.1} style={{ fontSize: 12, fontWeight: '500', color: tab === id ? W : D }}>{name}</Text>
            {n ? <Text maxFontSizeMultiplier={1.1} style={styles.count}>{n}</Text> : null}
          </Tap>
        ))}
        <View style={{ flex: 1 }} />
        <Tap kind="button" radius={8} accessibilityLabel={t('code.close')} onPress={() => setCodeLyrics(false)} style={{ width: 44, height: 44, alignItems: 'center', justifyContent: 'center' }}>
          <Mono color={D} style={{ fontSize: 19 }}>×</Mono>
        </Tap>
      </View>
      {tab === 'term' ? (
        <View style={styles.body}>
          <View style={[styles.line, { height: 26 }]}><Prompt>play <Text style={{ color: Y }}>&quot;{track.title}&quot;</Text></Prompt></View>
          <View style={[styles.line, { height: 24 }]}><Mono color={D} lines={1}>{isPlaying ? 'playing' : 'paused'}  {track.artist}{fx !== 'off' ? `  audio=${FX_NAME[fx]}` : ''}</Mono></View>
          <TimeBar duration={duration} seekTo={seekTo} wake={wake} held={held} accent={accent} />
          <View style={styles.line}>
            {cmd('prev', 'prev', Y, prev)}
            {cmd(isPlaying ? 'pause' : 'play ', isPlaying ? 'pause' : 'play', W, togglePlay)}
            {cmd('next', 'next', Y, next)}
            {cmd(isLiked ? 'unlike' : 'like', isLiked ? 'unlike' : 'like', isLiked ? W : Y, () => track.id !== 'none' && toggleLike(track.id))}
          </View>
          <View style={styles.line}>
            {cmd('shuffle', `set shuffle ${shuffle ? 'off' : 'on'}`, D, toggleShuffle, 'shuffle', <>--shuffle=<Text style={{ color: shuffle ? G : W }}>{shuffle ? 'on' : 'off'}</Text></>)}
            {cmd('loop', 'set loop', D, cycleRepeat, 'loop', <>--loop=<Text style={{ color: repeat !== 'off' ? G : W }}>{repeat}</Text></>)}
          </View>
          <View style={[styles.line, { height: 30 }]}>
            <Prompt>{said}</Prompt>
            <Caret />
          </View>
        </View>
      ) : (
        <ScrollView style={{ flex: 1 }} contentContainerStyle={styles.body} showsVerticalScrollIndicator={false}>
          <View style={[styles.line, { height: 26 }]}><Prompt>{tab === 'queue' ? 'queue --list' : 'audio --modes'}</Prompt></View>
          {tab === 'queue'
            ? after.map((q, i) => (
                <Tap key={q.qid} kind="row" radius={8} haptic="light" accessibilityLabel={`${q.title}, ${q.artist}`} onPress={() => (jumpTo(q.qid), setTab('term'), wake(), say(`play "${q.title}"`))} style={styles.item}>
                  <Mono color={D} style={{ width: 22 }}>{i + 1}</Mono>
                  <Mono lines={1} style={{ flex: 1 }}>{q.title} <Text style={{ color: D }}>{'// '}{q.artist}</Text></Mono>
                  {q.duration ? <Mono color={D}>{mm(q.duration)}</Mono> : null}
                </Tap>
              ))
            : (
              <>
                {fxSupported()
                  ? FX_MODES.map((m) => (
                      <Tap key={m} kind="row" radius={8} haptic="select" accessibilityLabel={FX_NAME[m]} accessibilityState={{ selected: fx === m }} onPress={() => (setFxMode(m), wake())} style={styles.item}>
                        <Mono color={G} style={{ width: 12 }}>{fx === m ? '*' : ' '}</Mono>
                        <Mono color={fx === m ? G : W}>{FX_NAME[m]}</Mono>
                      </Tap>
                    ))
                  : null}
                <Tap kind="row" radius={8} haptic="light" accessibilityLabel={t('fx.title')} onPress={openAudioMode} style={styles.item}>
                  <Mono style={{ width: 12 }}> </Mono>
                  <Mono color={B}>audio --more</Mono>
                </Tap>
              </>
            )}
        </ScrollView>
      )}
    </View>
  );
}

function Caret() {
  const on = useSharedValue(1);
  useEffect(() => {
    on.value = withRepeat(withSequence(withTiming(1, { duration: 550 }), withTiming(0, { duration: 1 }), withTiming(0, { duration: 550 }), withTiming(1, { duration: 1 })), -1);
  }, [on]);
  const a = useAnimatedStyle(() => ({ opacity: on.value }));
  return <Animated.View style={[{ width: 8, height: 16, backgroundColor: '#C9CCD8' }, a]} />;
}

const BLOCKS = 30;
function TimeBar({ duration, seekTo, wake, held, accent }: { duration: number; seekTo: (s: number) => void; wake: () => void; held: React.RefObject<boolean>; accent: SharedValue<string> }) {
  const now = useProgress();
  const [w, setW] = useState(0);
  const [drag, setDrag] = useState<number | null>(null);
  const at = drag ?? (duration > 0 ? Math.min(1, now / duration) : 0);
  const x0 = useRef(0);
  const read = (e: GestureResponderEvent) => Math.max(0, Math.min(1, (e.nativeEvent.pageX - x0.current) / Math.max(1, w)));
  const n = Math.round(at * BLOCKS);
  const fill = useAnimatedStyle(() => ({ backgroundColor: accent.value }));
  return (
    <View style={styles.line}>
      <Mono>{mm(at * duration)}</Mono>
      <View
        accessible accessibilityRole="adjustable" accessibilityLabel={`${mm(at * duration)} / ${mm(duration)}`}
        onLayout={(e) => setW(e.nativeEvent.layout.width)}
        onStartShouldSetResponder={() => duration > 0}
        onResponderTerminationRequest={() => false}
        onResponderGrant={(e) => {
          x0.current = e.nativeEvent.pageX - e.nativeEvent.locationX;
          held.current = true;
          setDrag(read(e));
        }}
        onResponderMove={(e) => setDrag(read(e))}
        onResponderRelease={(e) => {
          held.current = false;
          seekTo(read(e) * duration);
          wake();
          setTimeout(() => setDrag(null), 350); // until the player reports the new time
        }}
        onResponderTerminate={() => {
          held.current = false;
          setDrag(null);
        }}
        style={{ flex: 1, height: 44, marginHorizontal: 12, flexDirection: 'row', alignItems: 'center', gap: 2 }}
      >
        {Array.from({ length: BLOCKS }, (_, i) => (
          <Animated.View key={i} pointerEvents="none" style={[{ flex: 1, height: 14, backgroundColor: '#1E2331' }, i < n && fill]} />
        ))}
      </View>
      <Mono color={D}>{mm(duration)}</Mono>
    </View>
  );
}

const styles = StyleSheet.create({
  panel: { position: 'absolute', backgroundColor: '#0C0E14', borderColor: '#242836' },
  tabs: { flexDirection: 'row', height: 44, paddingLeft: 10, paddingRight: 6 },
  tab: { height: 44, paddingHorizontal: 9, flexDirection: 'row', alignItems: 'center', gap: 5, borderBottomWidth: 1.5 },
  count: { fontSize: 11, color: '#C9CCD8', backgroundColor: '#2A2F40', borderRadius: 8, overflow: 'hidden', paddingHorizontal: 6, paddingVertical: 1 },
  body: { paddingHorizontal: 16, paddingTop: 4, paddingBottom: 10 },
  line: { flexDirection: 'row', alignItems: 'center' },
  cmd: { height: 44, marginRight: 18, justifyContent: 'center' },
  item: { height: 44, flexDirection: 'row', alignItems: 'center', gap: 10 },
});
