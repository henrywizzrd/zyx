// The profile card (Library and someone's profile, redesign 07/12): the cover photo fills the whole card and darkens
// towards the bottom; on it the round avatar (green dot when the person is listening right now), Name #tag, the
// "Listening now" line, three numbers in a box, and a row of buttons (a wide one and round ones).
import { AvatarFrame } from '../AvatarFrame';
import { CardFrameOverlay } from '../CardFrame';
import { hasCardFrame, isPremiumFrame, LAYERED_CARDS, type FrameId } from '../../data/frames';
import React, { useState } from 'react';
import { Image, StyleSheet, Text, View } from 'react-native';
import { LinearGradient } from 'expo-linear-gradient';
import { Ionicons } from '@expo/vector-icons';
import { Tap } from '../Tap';
import { GlassFill } from '../Glass';
import { popMode } from '../../theme/pop';
import { useTheme } from '../../theme/ThemeProvider';
import { onImagePill, onImageText } from './pill';

type Icon = keyof typeof Ionicons.glyphMap;
export type ProfileStat = { value: string; label: string };
export type ProfileRound = { icon: Icon; label: string; onPress: () => void };

export function ProfileHeroCard({
  cover, wall, avatar, avatarColor, name, tag, status, online, stats, main, rounds, onAvatar, onCover, frame,
}: {
  frame?: FrameId | null; // avatar frame worn (own profile only for now); a premium set also frames the whole card
  cover?: string;
  wall: string;
  avatar?: string;
  avatarColor: string;
  name: string;
  tag?: string;
  status?: string; // "Listening now · Ditto — NewJeans"
  online?: boolean;
  stats: ProfileStat[];
  main: { label: string; icon?: Icon; on?: boolean; onPress: () => void };
  rounds: ProfileRound[];
  onAvatar?: () => void;
  onCover?: () => void;
}) {
  const { theme } = useTheme();
  const pop = popMode.on;
  const ink = popMode.ink;
  const { accent, onAccent } = theme.colors;
  // a premium avatar frame spills further below the avatar, so the name sits lower; a card frame has ornaments on the
  // bottom corners, so the buttons move in and up a little
  const premium = isPremiumFrame(frame);
  const cardFrame = hasCardFrame(frame);
  // a card frame with a spray of flowers on the top-right corner would sit on the change-cover button: it moves to the top-left
  const coverLeft = !!frame && !!LAYERED_CARDS[frame];
  const [box, setBox] = useState({ w: 0, h: 0 });
  const avatarEl = (
    <View style={[styles.avatar, { backgroundColor: avatarColor }, frame ? { borderWidth: 0 } : pop ? { borderWidth: 2.5, borderColor: ink } : { borderWidth: 3, borderColor: 'rgba(255,255,255,0.9)' }]}>
      <View style={[StyleSheet.absoluteFill, { borderRadius: 48, overflow: 'hidden', alignItems: 'center', justifyContent: 'center' }]}>
        {avatar ? <Image source={{ uri: avatar }} resizeMode="cover" style={StyleSheet.absoluteFill} /> : <Text style={{ color: '#FFFFFF', fontSize: 36, fontWeight: '800' }}>{name.slice(0, 1).toUpperCase()}</Text>}
      </View>
      {online && <View style={[styles.dot, { borderColor: pop ? ink : '#FFFFFF' }]} />}
      {/* avatar frame (data/frames.ts): laid over the avatar, spilling outside it; offset by the border width */}
      {frame && (
        <View pointerEvents="none" style={{ position: 'absolute', left: 0, top: 0, width: 96, height: 96 }}>
          <AvatarFrame id={frame} size={96} animated />
        </View>
      )}
    </View>
  );
  return (
    <View
      onLayout={cardFrame ? (e) => { const { width: w, height: h } = e.nativeEvent.layout; if (Math.abs(w - box.w) > 0.5 || Math.abs(h - box.h) > 0.5) setBox({ w, h }); } : undefined}
      style={[styles.card, { backgroundColor: wall }, pop ? { borderWidth: 2.5, borderColor: ink, boxShadow: `4px 4px 0px ${ink}` } : { boxShadow: '0px 10px 28px rgba(0,0,0,0.3)' }]}
    >
      <View style={[StyleSheet.absoluteFill, { borderRadius: pop ? 29.5 : 32, overflow: 'hidden' }]}>
        {!!cover && <Image source={{ uri: cover }} resizeMode="cover" style={StyleSheet.absoluteFill} />}
        <LinearGradient colors={['rgba(0,0,0,0)', 'rgba(0,0,0,0.18)', 'rgba(0,0,0,0.62)']} locations={[0, 0.4, 1]} style={StyleSheet.absoluteFill} />
      </View>
      <View style={{ height: 110 }}>
        {onCover && (
          <Tap kind="button" radius={18} onPress={onCover} hitSlop={8} accessibilityLabel="Cover" style={[styles.coverBtn, onImagePill(), coverLeft && { right: undefined, left: 12 }]}>
            <Ionicons name="camera-outline" size={17} color={onImageText()} />
          </Tap>
        )}
      </View>
      <View style={[styles.body, cardFrame && { paddingBottom: 40 }]}>
        {onAvatar ? (
          <Tap kind="button" radius={48} onPress={onAvatar} accessibilityLabel={name}>
            {avatarEl}
          </Tap>
        ) : (
          avatarEl
        )}
        <Text numberOfLines={1} style={[styles.name, premium && { marginTop: 34 }]}>
          {name}
          {!!tag && <Text style={{ opacity: 0.45, fontWeight: '600' }}>{` #${tag}`}</Text>}
        </Text>
        {!!status && (
          <View style={styles.status}>
            <Ionicons name="stats-chart" size={11} color="#FFFFFF" />
            <Text numberOfLines={1} style={{ color: '#FFFFFF', fontSize: 13, flexShrink: 1 }}>{status}</Text>
          </View>
        )}
        <View style={[styles.stats, pop ? { backgroundColor: '#FFFFFF', borderWidth: 2, borderColor: ink } : { backgroundColor: 'rgba(255,255,255,0.12)', borderWidth: StyleSheet.hairlineWidth, borderColor: 'rgba(255,255,255,0.25)' }]}>
          {stats.map((s) => (
            <View key={s.label} style={{ flex: 1, alignItems: 'center', gap: 2 }}>
              <Text style={{ color: pop ? ink : '#FFFFFF', fontSize: 20, fontWeight: '800', letterSpacing: -0.4 }}>{s.value}</Text>
              <Text numberOfLines={1} style={{ color: pop ? ink : '#FFFFFF', fontSize: 11.5, opacity: 0.65 }}>{s.label}</Text>
            </View>
          ))}
        </View>
        <View style={[styles.btns, cardFrame && { marginHorizontal: 22 }]}>
          <Tap
            kind="button"
            radius={25}
            haptic="light"
            onPress={main.onPress}
            style={[
              styles.main,
              main.on
                ? pop ? { backgroundColor: '#FFFFFF', borderWidth: 2.5, borderColor: ink } : { backgroundColor: 'rgba(255,255,255,0.16)', borderWidth: 1, borderColor: 'rgba(255,255,255,0.4)' }
                : pop ? { backgroundColor: accent, borderWidth: 2.5, borderColor: ink } : { backgroundColor: '#FFFFFF' },
            ]}
          >
            {main.icon && <Ionicons name={main.icon} size={17} color={main.on ? (pop ? ink : '#FFFFFF') : pop ? onAccent : '#111111'} />}
            <Text style={{ color: main.on ? (pop ? ink : '#FFFFFF') : pop ? onAccent : '#111111', fontSize: 15.5, fontWeight: '700' }}>{main.label}</Text>
          </Tap>
          {rounds.map((r) => (
            <Tap key={r.label} kind="button" radius={25} shadow="fill" onPress={r.onPress} accessibilityLabel={r.label} style={[styles.round, pop && { backgroundColor: '#FFFFFF', borderWidth: 2.5, borderColor: ink }]}>
              {(p) => (
                <>
                  {!pop && <GlassFill radius={25} solid={0.3} slab press={p} />}
                  <Ionicons name={r.icon} size={20} color={pop ? ink : '#FFFFFF'} />
                </>
              )}
            </Tap>
          ))}
        </View>
      </View>
      {cardFrame && frame && <CardFrameOverlay id={frame} width={box.w} height={box.h} radius={pop ? 29.5 : 32} />}
    </View>
  );
}

const styles = StyleSheet.create({
  card: { borderRadius: 32, borderCurve: 'continuous' },
  coverBtn: { position: 'absolute', top: 12, right: 12, width: 36, height: 36, borderRadius: 18, alignItems: 'center', justifyContent: 'center' },
  body: { paddingHorizontal: 18, paddingBottom: 18, alignItems: 'center' },
  avatar: { width: 96, height: 96, borderRadius: 48, alignItems: 'center', justifyContent: 'center' },
  dot: { position: 'absolute', right: 4, bottom: 4, width: 18, height: 18, borderRadius: 9, backgroundColor: '#22C55E', borderWidth: 2.5 },
  name: { color: '#FFFFFF', fontSize: 24, fontWeight: '800', letterSpacing: -0.5, marginTop: 10, textAlign: 'center' },
  status: { flexDirection: 'row', alignItems: 'center', gap: 6, marginTop: 4, opacity: 0.75, maxWidth: '100%' },
  stats: { flexDirection: 'row', alignSelf: 'stretch', marginTop: 16, paddingVertical: 12, paddingHorizontal: 4, borderRadius: 20 },
  btns: { flexDirection: 'row', gap: 10, alignSelf: 'stretch', marginTop: 14 },
  main: { flex: 1, height: 50, borderRadius: 25, flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 8 },
  round: { width: 50, height: 50, borderRadius: 25, alignItems: 'center', justifyContent: 'center' },
});
