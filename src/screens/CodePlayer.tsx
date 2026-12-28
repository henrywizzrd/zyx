// "Code" player look (25/12, Tyson; approved mock "ZYX player Code"; ZYX Lab): the song is a file open in a code editor.
//  - on top the open files: this song with its cover as the file's icon, the songs around it in the queue beside it (tap =
//    play it); under them the path: artist › song › the part being sung
//  - the lyrics type themselves as code on a curved old television (components/codePlayer). A song without timed lyrics
//    shows what the app knows about it, then a galaxy of characters; a stretch without singing gets a tidal wave; lyrics without times are listed as text
//  - a tap brings up a terminal like the one in a code editor: the controls and the time as commands, the queue and the
//    audio modes as tabs. It leaves by itself while a song plays
//  - pull down on the television to close; sideways the terminal stands on the right
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { Pressable, ScrollView, StatusBar, StyleSheet, Text, View, type GestureResponderEvent } from 'react-native';
import { useFonts } from '@shopify/react-native-skia';
import Animated, { Easing, useAnimatedStyle, useReducedMotion, useSharedValue, withRepeat, withSequence, withTiming, type SharedValue } from 'react-native-reanimated';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { useT } from '../i18n';
import { useLyrics } from '../music/lyrics';
import { FX_MODES, fxSupported, setFxMode, useFxMode, type FxMode } from '../player/fxEngine';
import { usePlayerPick, useProgress } from '../player/PlayerProvider';
import { fontsLoaded } from '../theme/fonts';
import { openAudioMode } from '../components/AudioModeSheet';
import { SmartImage } from '../components/Cover';
import { CloseZone, usePlayerActive } from '../components/PlayerTransition';
import { useScreenSize } from '../components/ScreenSize';
import { Tap } from '../components/Tap';
import { useSongMenu } from '../components/useSongMenu';
import { CODE_FONT, CodeStage, type Area } from '../components/codePlayer/CodeStage';
import { partAt, writeCode, writeInfo } from '../components/codePlayer/write';

const HEAD = 76; // the files (48) and the path (28)
const PANEL = 304;
const SIDE = 372; // sideways the terminal stands on the right
const STAY = 4500; // the terminal leaves this long after the last touch while a song plays
const EASE = Easing.bezier(0.23, 1, 0.32, 1);
const G = '#38D39F', D = '#7C8296', Y = '#FFB13D', B = '#4DB5FF', W = '#E8E9EE';
const mm = (s: number) => `${Math.floor(Math.max(0, s) / 60)}:${String(Math.floor(Math.max(0, s) % 60)).padStart(2, '0')}`;
const FX_NAME: Record<FxMode, string> = { off: 'off', '8d': '8D', hall: 'hall', water: 'water', epic: 'epic' };
type TabId = 'term' | 'queue' | 'audio';

export function CodeNowPlaying({ onClose }: { onClose: () => void }) {
  const t = useT();
  const win = useScreenSize();
  const insets = useSafeAreaInsets();
  const reduced = useReducedMotion();
  const active = usePlayerActive();
  const { track, duration, isPlaying } = usePlayerPick('track', 'duration', 'isPlaying');
  const idle = track.id === 'none';
  const title = idle ? t('np.idleTitle') : track.title;
  const artist = idle ? t('np.idleArtist') : track.artist;
  const lyr = useLyrics(track, active, duration);
  const fonts = useFonts({ [CODE_FONT]: [require('../../assets/fonts/ZyxCode.ttf')] });
  const lines = lyr.status === 'done' ? lyr.lyrics : null;
  const plain = lines && !lines.synced ? lines.lines : null;
  const rows = useMemo(() => {
    if (lyr.status !== 'done' && !idle) return [];
    const sung = lines?.synced ? writeCode(title, lines.lines.map((l) => ({ t: l.t, text: l.text, sungTo: l.t === null ? undefined : lines.mode === 'line' ? l.t + 0.25 : l.real ? l.end : undefined })), duration).rows : [];
    return sung.length ? sung : writeInfo({ title, artist, album: track.album, duration });
  }, [lyr.status, lines, idle, title, artist, track.album, duration]);
  const [part, setPart] = useState('');
  const onRow = useCallback((i: number) => setPart(partAt(rows, i)), [rows]);

  const [up, setUp] = useState(false);
  const [tab, setTab] = useState<TabId>('term');
  const [touch, setTouch] = useState(0); // counts touches: each one keeps the terminal a little longer
  const held = useRef(false);
  const wake = useCallback(() => {
    setUp(true);
    setTouch((n) => n + 1);
  }, []);
  const hide = useCallback(() => {
    setUp(false);
    setTab('term');
  }, []);
  useEffect(() => {
    if (!up || !isPlaying || tab !== 'term') return;
    const id = setTimeout(() => !held.current && hide(), STAY);
    return () => clearTimeout(id);
  }, [up, isPlaying, tab, touch, hide]);

  // the television takes what the files and the terminal leave
  const land = win.width > win.height;
  const top = insets.top + HEAD;
  const box = useCallback(
    (open: boolean) => {
      const x = land ? insets.left : 0;
      const right = land ? (open ? SIDE + insets.right : insets.right) : 0;
      const bottom = land ? insets.bottom : open ? PANEL + insets.bottom : insets.bottom;
      return { x, y: top, w: win.width - x - right, h: Math.max(80, win.height - top - bottom) };
    },
    [land, insets, top, win.width, win.height]
  );
  const first = useMemo(() => box(false), []); // eslint-disable-line react-hooks/exhaustive-deps
  const ax = useSharedValue(first.x), ay = useSharedValue(first.y), aw = useSharedValue(first.w), ah = useSharedValue(first.h);
  const area = useMemo<Area>(() => ({ x: ax, y: ay, w: aw, h: ah }), [ax, ay, aw, ah]);
  const open = useSharedValue(0);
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

  return (
    <View style={{ flex: 1, backgroundColor: '#050507', overflow: 'hidden' }}>
      <StatusBar barStyle="light-content" />
      {rows.length && fonts && !plain ? (
        <CodeStage rows={rows} fonts={fonts} active={active} width={win.width} height={win.height} area={area} accent={accent} onRow={onRow} />
      ) : null}
      <CloseZone>
        <View style={[StyleSheet.absoluteFill, { top }]}>
          <Pressable accessibilityRole="button" accessibilityLabel={t('code.controls')} onPress={() => (up ? hide() : wake())} style={StyleSheet.absoluteFill} />
        </View>
      </CloseZone>
      {plain ? (
        <ScrollView
          style={{ position: 'absolute', left: insets.left, top, right: land && up ? size : 0, bottom: !land && up ? size : 0 }}
          contentContainerStyle={{ padding: 20, paddingBottom: insets.bottom + 24 }}
        >
          <Pressable accessible={false} onPress={() => (up ? hide() : wake())}>
            <Mono color={D}>{`// ${t('np.noTimedLyrics')}`}</Mono>
            {plain.map((l, i) => (
              <Mono key={i} color={W} style={{ marginTop: 8, lineHeight: 22 }}>{l.text}</Mono>
            ))}
          </Pressable>
        </ScrollView>
      ) : null}
      <View style={{ position: 'absolute', left: 0, right: 0, top: 0, paddingTop: insets.top, paddingLeft: land ? insets.left : 0, backgroundColor: '#0A0C11' }}>
        <Files onClose={onClose} accent={accent} idleTitle={idle ? title : ''} />
        <Text maxFontSizeMultiplier={1.1} numberOfLines={1} style={styles.path}>
          {artist}
          <Text style={{ color: '#5A6176' }}>{'  ›  '}</Text>
          <Text style={{ color: '#C9CCD8' }}>{title}</Text>
          {part && !plain ? <Text style={{ color: '#5A6176' }}>{'  ›  '}</Text> : null}
          {part && !plain ? <Text style={{ color: '#F2B84B' }}>{part}</Text> : null}
        </Text>
      </View>
      <Animated.View
        pointerEvents={up ? 'auto' : 'none'}
        accessibilityElementsHidden={!up}
        importantForAccessibility={up ? 'auto' : 'no-hide-descendants'}
        style={[styles.panel, land ? { right: 0, top, bottom: 0, width: size, paddingRight: insets.right, borderLeftWidth: 1 } : { left: 0, right: 0, bottom: 0, height: size, paddingBottom: insets.bottom, borderTopWidth: 1 }, slide]}
      >
        <Terminal tab={tab} setTab={setTab} wake={wake} hide={hide} held={held} />
      </Animated.View>
    </View>
  );
}

// The open files: the song before, this one, and the next few
const Files = React.memo(function Files({ onClose, accent, idleTitle }: { onClose: () => void; accent: SharedValue<string>; idleTitle: string }) {
  const t = useT();
  const { track, queue, index, jumpTo } = usePlayerPick('track', 'queue', 'index', 'jumpTo');
  const from = Math.max(0, index - 1);
  const list = queue.length ? queue.slice(from, index + 6) : [];
  const line = useAnimatedStyle(() => ({ backgroundColor: accent.value }));
  const scroll = useRef<React.ComponentRef<typeof ScrollView>>(null);
  const now = list[index - from]?.qid ?? '';
  // this song's tab comes to the left edge, with a little of the one before it still showing
  const place = useCallback((x: number) => scroll.current?.scrollTo({ x: Math.max(0, x - 28), animated: true }), []);
  return (
    <View style={styles.files}>
      <Tap kind="button" radius={8} accessibilityLabel={t('code.minimise')} onPress={onClose} style={styles.down}>
        <Ionicons name="chevron-down" size={20} color="#C9CCD8" />
      </Tap>
      <ScrollView ref={scroll} horizontal showsHorizontalScrollIndicator={false} style={{ flex: 1 }}>
        {!list.length ? (
          <View style={[styles.file, { backgroundColor: '#0A0C11' }]}>
            <Animated.View style={[styles.on, line]} />
            <Text maxFontSizeMultiplier={1.1} numberOfLines={1} style={[styles.name, { color: '#F1F2F6' }]}>{idleTitle || track.title}</Text>
          </View>
        ) : null}
        {list.map((q) => {
          const on = q.qid === now;
          return (
            <Tap
              key={q.qid} kind="row" radius={0} haptic="light" disabled={on} accessibilityLabel={`${q.title}, ${q.artist}`} accessibilityState={{ selected: on }}
              onLayout={on ? (e) => place(e.nativeEvent.layout.x) : undefined}
              onPress={() => jumpTo(q.qid)}
              style={[styles.file, on && { backgroundColor: '#0A0C11' }]}
            >
              {on ? <Animated.View style={[styles.on, line]} /> : null}
              {q.thumb ? <SmartImage url={q.thumb} size={96} style={{ width: 30, height: 30, borderRadius: 4, opacity: on ? 1 : 0.55 }} /> : <View style={{ width: 30, height: 30, borderRadius: 4, backgroundColor: '#2A2F40' }} />}
              <Text maxFontSizeMultiplier={1.1} numberOfLines={1} style={[styles.name, { color: on ? '#F1F2F6' : '#868B9C' }]}>{q.title}</Text>
              <Text maxFontSizeMultiplier={1.1} style={[styles.name, { marginLeft: -9, color: '#6C7285' }]}>.ts</Text>
            </Tap>
          );
        })}
      </ScrollView>
    </View>
  );
});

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

function Terminal({ tab, setTab, wake, hide, held }: { tab: TabId; setTab: (t: TabId) => void; wake: () => void; hide: () => void; held: React.RefObject<boolean> }) {
  const t = useT();
  const { track, isPlaying, togglePlay, next, prev, shuffle, repeat, toggleShuffle, cycleRepeat, liked, toggleLike, queue, index, jumpTo, seekTo, duration } = usePlayerPick(
    'track', 'isPlaying', 'togglePlay', 'next', 'prev', 'shuffle', 'repeat', 'toggleShuffle', 'cycleRepeat', 'liked', 'toggleLike', 'queue', 'index', 'jumpTo', 'seekTo', 'duration'
  );
  const fx = useFxMode();
  const songMenu = useSongMenu();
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
        <Tap kind="button" radius={8} accessibilityLabel={t('code.hide')} onPress={hide} style={{ width: 44, height: 44, alignItems: 'center', justifyContent: 'center' }}>
          <Mono color={D} style={{ fontSize: 19 }}>×</Mono>
        </Tap>
      </View>
      {tab === 'term' ? (
        <View style={styles.body}>
          <View style={[styles.line, { height: 26 }]}><Prompt>play <Text style={{ color: Y }}>&quot;{track.title}&quot;</Text></Prompt></View>
          <View style={[styles.line, { height: 24 }]}><Mono color={D} lines={1}>{isPlaying ? 'playing' : 'paused'}  {track.artist}{fx !== 'off' ? `  audio=${FX_NAME[fx]}` : ''}</Mono></View>
          <TimeBar duration={duration} seekTo={seekTo} wake={wake} held={held} />
          <View style={styles.line}>
            {cmd('prev', 'prev', Y, prev)}
            {cmd(isPlaying ? 'pause' : 'play ', isPlaying ? 'pause' : 'play', W, togglePlay)}
            {cmd('next', 'next', Y, next)}
            {cmd(isLiked ? 'unlike' : 'like', isLiked ? 'unlike' : 'like', isLiked ? W : Y, () => track.id !== 'none' && toggleLike(track.id))}
            {cmd('more', 'more', D, () => track.id !== 'none' && songMenu(track))}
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
// two colours only: what has played and what is left. They are plain styles: with an animated one a block kept its old colour
// after a seek back (26/12)
function TimeBar({ duration, seekTo, wake, held }: { duration: number; seekTo: (s: number) => void; wake: () => void; held: React.RefObject<boolean> }) {
  const now = useProgress();
  const [w, setW] = useState(0);
  const [drag, setDrag] = useState<number | null>(null);
  const at = drag ?? (duration > 0 ? Math.min(1, now / duration) : 0);
  const x0 = useRef(0);
  const letGo = useRef<ReturnType<typeof setTimeout>>(undefined);
  const read = (e: GestureResponderEvent) => Math.max(0, Math.min(1, (e.nativeEvent.pageX - x0.current) / Math.max(1, w)));
  const n = Math.round(at * BLOCKS);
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
          clearTimeout(letGo.current); // a second seek right after the first keeps its place
          held.current = true;
          setDrag(read(e));
        }}
        onResponderMove={(e) => setDrag(read(e))}
        onResponderRelease={(e) => {
          held.current = false;
          seekTo(read(e) * duration);
          wake();
          letGo.current = setTimeout(() => setDrag(null), 350); // until the player reports the new time
        }}
        onResponderTerminate={() => {
          held.current = false;
          setDrag(null);
        }}
        style={{ flex: 1, height: 44, marginHorizontal: 12, flexDirection: 'row', alignItems: 'center', gap: 2 }}
      >
        {Array.from({ length: BLOCKS }, (_, i) => (
          <View key={i} pointerEvents="none" style={{ flex: 1, height: 14, backgroundColor: i < n ? '#FFD84A' : '#1E2331' }} />
        ))}
      </View>
      <Mono color={D}>{mm(duration)}</Mono>
    </View>
  );
}

const styles = StyleSheet.create({
  files: { flexDirection: 'row', height: 48, backgroundColor: '#12151D' },
  down: { width: 46, height: 48, alignItems: 'center', justifyContent: 'center', borderRightWidth: 1, borderColor: '#1C202B' },
  file: { height: 48, flexDirection: 'row', alignItems: 'center', gap: 9, paddingLeft: 10, paddingRight: 14, borderRightWidth: 1, borderColor: '#1C202B' },
  on: { position: 'absolute', left: 0, right: 0, top: 0, height: 2 },
  name: { fontSize: 13.5, fontWeight: '500', maxWidth: 190 },
  path: { height: 28, lineHeight: 27, paddingHorizontal: 14, fontSize: 12, fontWeight: '500', color: '#868B9C' },
  panel: { position: 'absolute', backgroundColor: '#0C0E14', borderColor: '#242836' },
  tabs: { flexDirection: 'row', height: 44, paddingLeft: 10, paddingRight: 6 },
  tab: { height: 44, paddingHorizontal: 9, flexDirection: 'row', alignItems: 'center', gap: 5, borderBottomWidth: 1.5 },
  count: { fontSize: 11, color: '#C9CCD8', backgroundColor: '#2A2F40', borderRadius: 8, overflow: 'hidden', paddingHorizontal: 6, paddingVertical: 1 },
  body: { paddingHorizontal: 16, paddingTop: 4, paddingBottom: 10 },
  line: { flexDirection: 'row', alignItems: 'center' },
  cmd: { height: 44, marginRight: 16, justifyContent: 'center' },
  item: { height: 44, flexDirection: 'row', alignItems: 'center', gap: 10 },
});
