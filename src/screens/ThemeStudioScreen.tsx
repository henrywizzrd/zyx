import { BLUR_PICKS, HAS_LIVE_BLUR, setBlurPick, useBlurPick, type BlurPick } from '../components/glass/blurLevel';
import React, { useCallback, useEffect, useRef, useState } from 'react';
import { FrostFill } from '../components/kit/FrostFill';
import { hasLiquidGlass } from '../components/Glass';
import { GLASS_MATERIALS, GLASS_TYPES, isLens } from '../components/glass/materials';
import { ActivityIndicator, Alert, Image, Platform, ScrollView, StyleSheet, useColorScheme, View } from 'react-native';
import { Text } from '../components/T';
import { Ionicons } from '@expo/vector-icons';
import { lookKey, lookOfTheme, systemPreset, themeUsesCover, themeWith, useTheme, type Look } from '../theme/ThemeProvider';
import { ACCENT_IDS, ACCENTS, isLightBg, type AccentId } from '../theme/accents';
import { useThemeTransition } from '../theme/ThemeTransition';
import { AMBIENT_PRESETS, AmbientPresetId, ThemePresetId } from '../theme/presets';
import type { BackgroundType, CartoonBg, Theme } from '../theme/types';
import { useContentInsets } from '../components/FloatingDock';
import { Slider } from '../components/Slider';
import { useT } from '../i18n';
import { copyIntoApp, deleteAppFile } from '../data/files';
import { useScreenSize } from '../components/ScreenSize';
import { useRenderProbe } from '../components/JankMonitor';
import { LinearGradient } from 'expo-linear-gradient';
import Animated, { useAnimatedStyle, withTiming } from 'react-native-reanimated';
import { SMOKE_COLORS, SMOKE_TONES, type SmokeTone } from '../theme/smokeTones';
import { Group, GROUP_COLORS, PageHeader, Row, Seg, Toggle } from '../components/SettingsUI';
import { POP_LINES, POP_PATTERNS, POP_SHADOW_COLORS, POP_SHADOWS, POP_THEME_NAMES, POP_THEME_ORDER, POP_THEMES, popSystemTheme } from '../theme/pop';
import { Tap } from '../components/Tap';
import { LookShelf } from '../components/LookShelf';
import { HomeArt } from '../components/LookArt';
import { StickyButton } from '../components/StickyButton';
import { beforeGlass } from '../components/GlassWarning';
import { CenterMenu } from '../components/CenterMenu';
import { requireOptionalNativeModule } from 'expo-modules-core';
import { TOON_ACCENTS, TOON_BANDS, toonEdge, type ToonAccent } from '../theme/skin';
import { SnowLayer } from '../components/kit/ToonSnow';

// Appearance (25/12, Tyson; approved mock "zyx-theme-page"): swipe to a style and its options are right there. They
// change a draft and the small drawing, not the app; the button puts the style and everything picked for it on in one
// go. Leaving without pressing it changes nothing.

// Files as a source for the Photo / Video background (09/12): the picker is a native module added with that build;
// an older build does not have it, so the menu entry only shows where the module exists
const hasFiles = !!requireOptionalNativeModule('ExpoDocumentPicker');

const PAD = 16;
const STYLES: Theme['style'][] = ['haze', 'paper', 'code', 'minimal', 'cartoon', 'pop', 'dot', 'material', 'glass'];
const CARD_W = 96;
const CARD_H = 207;
const LIGHT_DARK = ['light', 'dark'] as const;
const MODES = ['system', 'light', 'dark'] as const;

type PaneProps = { look: Look; set: (patch: Partial<Look>) => void };

// Gọi fn nhiều nhất mỗi `ms` một lần trong lúc kéo thanh trượt (đổi theme làm cả app vẽ lại, gọi liên tục sẽ giật);
// lần cuối (khi nhả tay) luôn được áp dụng
function useThrottle<T>(fn: (v: T) => void, ms = 120) {
  const last = useRef(0);
  return {
    change: (v: T) => {
      const now = Date.now();
      if (now - last.current >= ms) {
        last.current = now;
        fn(v);
      }
    },
    commit: (v: T) => fn(v),
  };
}


function Label({ children }: { children: string }) {
  const { theme } = useTheme();
  return <Text style={[styles.label2, { color: theme.colors.textSecondary }]}>{children}</Text>;
}

// Photo / Video tiles (09/12): your own picture or clip as the app's background sits among the themes, not in a
// separate row further down. The photo tile shows the picture in use.
function MediaTile({ kind, selected, size, uri, busy, onPress }: { kind: 'image' | 'video'; selected: boolean; size: number; uri?: string; busy: boolean; onPress: () => void }) {
  const { theme } = useTheme();
  const t = useT();
  const label = t(kind === 'image' ? 'studio.tilePhoto' : 'studio.tileVideo');
  return (
    <Tap kind="button" radius={14} onPress={onPress} style={{ width: size, alignItems: 'center' }} accessibilityRole="radio" accessibilityState={{ selected }} accessibilityLabel={label}>
      <View
        style={[
          { width: size, height: size, borderRadius: 16, borderCurve: 'continuous', overflow: 'hidden', borderWidth: StyleSheet.hairlineWidth, borderColor: theme.colors.border, backgroundColor: '#16161C', alignItems: 'center', justifyContent: 'center' },
          selected && { outlineWidth: 3, outlineColor: theme.colors.text, outlineOffset: 2 },
        ]}
      >
        {selected && kind === 'image' && !!uri && <Image source={{ uri }} resizeMode="cover" style={[StyleSheet.absoluteFill, { opacity: 0.7 }]} />}
        {busy ? <ActivityIndicator color="#FFFFFF" /> : <Ionicons name={kind === 'image' ? 'image-outline' : 'videocam-outline'} size={Math.round(size * 0.34)} color="#FFFFFF" />}
      </View>
      <Text numberOfLines={1} style={{ color: theme.colors.text, fontSize: 12, fontWeight: '500', marginTop: 6 }}>{label}</Text>
    </Tap>
  );
}

// The button colours, seven in a row on one card. from: which side of each pair is shown and used
function Accents({ value, from, onPick }: { value: string; from: 'light' | 'dark'; onPick: (id: AccentId) => void }) {
  const { theme } = useTheme();
  const t = useT();
  const pop = theme.style === 'pop';
  return (
    <View accessibilityRole="radiogroup" style={{ flexDirection: 'row', flexWrap: 'wrap', paddingVertical: 6, paddingHorizontal: 8, borderRadius: 20 }}>
      <FrostFill radius={pop ? 14 : 20} />
      {ACCENT_IDS.map((id) => {
        const on = value === id;
        return (
          <Tap key={id} kind="button" radius={20} haptic="select" onPress={() => onPick(id)} accessibilityRole="radio" accessibilityState={{ selected: on }} accessibilityLabel={t(`studio.accent.${id}`)} style={{ width: `${100 / 7}%`, height: 42, alignItems: 'center', justifyContent: 'center' }}>
            <View style={{ width: 38, height: 38, borderRadius: 19, borderWidth: 2.5, borderColor: on ? theme.colors.text : 'transparent', alignItems: 'center', justifyContent: 'center' }}>
              <View style={{ width: 28, height: 28, borderRadius: 14, backgroundColor: ACCENTS[id][from].accent, borderWidth: StyleSheet.hairlineWidth, borderColor: theme.colors.border }} />
            </View>
          </Tap>
        );
      })}
    </View>
  );
}

// Màu đèn neon cho loại kính Neon ('' = theo màu nhấn của theme)
const NEON_COLORS = ['', '#7EF0FF', '#FF5FD2', '#B78CFF', '#6CFF9E', '#FFD15C', '#FF8A3D', '#FF4D6D'];

export function ThemeStudioScreen() {
  const { theme, applyLook } = useTheme();
  const { changePreset } = useThemeTransition();
  const t = useT();
  const pad = useContentInsets();
  const { width } = useScreenSize();
  const scheme = useColorScheme();
  const now = Math.max(0, STYLES.indexOf(theme.style));
  const [mid, setMid] = useState(now); // the style being looked at
  const style = STYLES[mid];
  const [look, setLook] = useState<Look>(() => lookOfTheme(theme));
  const set = useCallback((patch: Partial<Look>) => setLook((l) => ({ ...l, ...patch })), []);
  const blurNow = useBlurPick();
  const [blur, setBlur] = useState<BlurPick>(blurNow); // Android, Default: about this phone, not part of the theme
  const [picking, setPicking] = useState<BackgroundType | null>(null);
  const [mediaMenu, setMediaMenu] = useState<'image' | 'video' | null>(null); // the Photo / Video tile's source menu
  useRenderProbe('Giao diện (studio)', { theme, width, picking, pad, look, mid });

  const inUse = mid === now;
  const changed = inUse && (lookKey(style, look) !== lookKey(style, lookOfTheme(theme)) || (style === 'haze' && blur !== blurNow));
  const nameOf = (i: number) => ({ paper: t('settings.playerPaper'), code: 'Code', haze: t('studio.kind.default'), minimal: t('settings.playerMinimal'), cartoon: 'Cartoon', pop: 'Pop', dot: 'Dot', material: 'Material', glass: 'Glass' })[STYLES[i]] ?? '';

  // Photos and clips copied into the app while trying: the ones that were not put on are deleted again
  const tried = useRef<string[]>([]);
  useEffect(
    () => () => {
      tried.current.forEach(deleteAppFile);
      tried.current = [];
    },
    []
  );

  const use = (at?: { x: number; y: number }) => {
    const old = theme.background.uri;
    const takesMedia = style === 'glass' || style === 'cartoon';
    if (style === 'haze' && blur !== blurNow) setBlurPick(blur);
    // light ↔ dark alone, in the style in use: the page change with its own effect, starting at the finger
    const resolved: Look = look.followSystem ? { ...look, preset: systemPreset(scheme) } : look;
    const only = inUse && (style === 'haze' || style === 'glass') && resolved.preset !== theme.preset && lookKey(style, { ...look, preset: theme.preset, followSystem: theme.followSystem }) === lookKey(style, lookOfTheme(theme));
    if (only) changePreset(resolved.preset, at, look.followSystem);
    else applyLook(style, resolved);
    if (takesMedia) {
      const kept = look.background.uri;
      tried.current = tried.current.filter((u) => u !== kept);
      if (old && old !== kept) deleteAppFile(old);
    }
  };

  // Chọn ảnh / GIF / video làm nền: chép vào thư mục của app, xoá file nền cũ
  const pickBg = async (kind: 'image' | 'video', source: 'library' | 'camera' | 'files' = 'library') => {
    try {
      setPicking(kind);
      const ImagePicker = require('expo-image-picker') as typeof import('expo-image-picker');
      // iOS: the source menu has to be gone before the system picker opens
      await new Promise((ok) => setTimeout(ok, 350));
      if (source === 'camera') {
        const perm = await ImagePicker.requestCameraPermissionsAsync();
        if (!perm.granted) return Alert.alert(t('profile.takePhoto'), t('profile.cameraDenied'));
      }
      const options = {
        mediaTypes: [kind === 'image' ? 'images' : 'videos'] as ('images' | 'videos')[],
        quality: 1, // giữ nguyên chất lượng (và giữ GIF chuyển động)
        allowsEditing: false,
        videoMaxDuration: 120,
      };
      const res =
        source === 'files'
          ? await (require('expo-document-picker') as typeof import('expo-document-picker')).getDocumentAsync({ type: kind === 'image' ? 'image/*' : 'video/*', copyToCacheDirectory: true, multiple: false })
          : source === 'camera'
            ? await ImagePicker.launchCameraAsync(options)
            : await ImagePicker.launchImageLibraryAsync(options);
      if (res.canceled || !res.assets?.[0]) return;
      const uri = await copyIntoApp(res.assets[0].uri, 'background', kind);
      tried.current.push(uri);
      setLook((l) => ({ ...l, background: { ...l.background, type: kind, uri }, ...(style === 'cartoon' ? { cartoon: { ...l.cartoon, bg: kind } } : null) }));
    } catch (e) {
      console.warn('[studio] pick', e);
      Alert.alert(t('studio.background'), t('studio.bgFailed'));
    } finally {
      setPicking(null);
    }
  };

  return (
    <View style={StyleSheet.absoluteFill}>
      <ScrollView showsVerticalScrollIndicator={false}
        contentContainerStyle={{
          paddingTop: pad.top + 8,
          paddingBottom: pad.bottom + pad.endPadding + 66,
          paddingHorizontal: PAD,
          width: '100%',
          maxWidth: 520,
          alignSelf: 'center',
        }}
      >
        <PageHeader title={t('settings.theme')} />
        <View style={{ height: 10 }} />
        <LookShelf
          n={STYLES.length}
          start={now}
          w={CARD_W}
          h={CARD_H}
          bleed={PAD}
          line={theme.colors.border}
          mid={mid}
          onMid={setMid}
          label={nameOf}
          render={(i) => <HomeArt theme={theme} look={look} style={STYLES[i]} width={CARD_W} height={CARD_H} radius={14} />}
        />
        <Text accessibilityRole="header" style={{ color: theme.colors.text, fontSize: 19, lineHeight: 25, fontWeight: '600', textAlign: 'center', marginTop: 6 }}>{nameOf(mid)}</Text>
        <Text numberOfLines={2} style={{ color: theme.colors.textSecondary, fontSize: 14, lineHeight: 19, textAlign: 'center', marginBottom: 12, paddingHorizontal: 16 }}>{t(`studio.kindHint.${style}` as never)}</Text>
        {style === 'code' ? null : style === 'paper' ? (
          <Seg wide options={['sea', 'forest'] as const} value={look.paper?.scene ?? 'sea'} onSelect={(scene) => set({ paper: { scene } })} labels={{ sea: t('studio.paper.sea'), forest: t('studio.paper.forest') }} />
        ) : style === 'pop' ? (
          <PopPane look={look} set={set} />
        ) : style === 'cartoon' ? (
          <CartoonPane look={look} set={set} onMedia={setMediaMenu} picking={picking} />
        ) : style === 'dot' ? (
          // Dot, Minimal, Material: each keeps its own light or dark, apart from Default and Glass
          <Seg wide options={LIGHT_DARK} value={look.dot.dark ? 'dark' : 'light'} onSelect={(v) => set({ dot: { dark: v === 'dark' } })} labels={{ light: t('preset.light'), dark: t('preset.dark') }} />
        ) : style === 'minimal' ? (
          <Seg wide options={LIGHT_DARK} value={look.minimal?.dark ? 'dark' : 'light'} onSelect={(v) => set({ minimal: { dark: v === 'dark' } })} labels={{ light: t('preset.light'), dark: t('preset.dark') }} />
        ) : style === 'material' ? (
          <>
            <Seg wide options={LIGHT_DARK} value={look.material.dark ? 'dark' : 'light'} onSelect={(v) => set({ material: { ...look.material, dark: v === 'dark' } })} labels={{ light: t('preset.light'), dark: t('preset.dark') }} />
            <Label>{t('studio.accent')}</Label>
            <Accents value={look.material.accent} from="dark" onPick={(accent) => set({ material: { ...look.material, accent } })} />
          </>
        ) : (
          <GlassPane look={look} set={set} haze={style === 'haze'} blur={blur} setBlur={setBlur} picking={picking} onMedia={setMediaMenu} />
        )}
      </ScrollView>
      <StickyButton
        label={!inUse ? t('studio.use', { name: nameOf(mid) }) : changed ? t('studio.useChanges') : t('studio.inUse')}
        quiet={inUse && !changed}
        onPress={(e) => {
          const at = { x: e.nativeEvent.pageX, y: e.nativeEvent.pageY };
          if (style === 'glass' && !inUse) beforeGlass(() => use(at));
          else use(at);
        }}
      />
      <CenterMenu
        visible={!!mediaMenu}
        title={t(mediaMenu === 'video' ? 'studio.tileVideo' : 'studio.tilePhoto')}
        sub={t('profile.addFrom')}
        onClose={() => setMediaMenu(null)}
        items={[
          { label: t(mediaMenu === 'video' ? 'studio.recordVideo' : 'profile.takePhoto'), run: () => mediaMenu && pickBg(mediaMenu, 'camera') },
          { label: t('profile.fromPhotos'), run: () => mediaMenu && pickBg(mediaMenu, 'library') },
          ...(hasFiles ? [{ label: t('studio.fromFiles'), run: () => mediaMenu && pickBg(mediaMenu, 'files') }] : []),
        ]}
      />
    </View>
  );
}

// Default and Glass share light / dark / follow the phone and the button colour; the rest is Glass only
function GlassPane({ look, set, haze, blur, setBlur, picking, onMedia }: PaneProps & { haze: boolean; blur: BlurPick; setBlur: (b: BlurPick) => void; picking: BackgroundType | null; onMedia: (k: 'image' | 'video') => void }) {
  const { theme } = useTheme();
  const t = useT();
  const scheme = useColorScheme();
  const { width } = useScreenSize();
  const { text, textSecondary, accent, border } = theme.colors;
  const glass = (patch: Partial<Look['glass']>) => set({ glass: { ...look.glass, ...patch } });
  const fx = (patch: Partial<Look['effects']>) => set({ effects: { ...look.effects, ...patch } });
  const bg = look.background;
  const hasMedia = !haze && bg.type !== 'preset' && !!bg.uri;
  const seen = themeWith(theme, haze ? 'haze' : 'glass', look);
  const side = isLightBg(seen.colors.bg) ? 'light' : 'dark';
  const dimS = useThrottle((v: number) => set({ background: { ...bg, dim: Math.round(v * 0.8 * 100) / 100 } }));
  const blurS = useThrottle((v: number) => glass({ blur: Math.round(v * 100) }));
  // thanh 0..1 ↔ tốc độ khói 0.3..2
  const smokeS = useThrottle((v: number) => fx({ smokeSpeed: Math.round((0.3 + v * 1.7) * 100) / 100 }));
  const smokeSpeed = look.effects.smokeSpeed ?? 1;
  const tile = Math.floor((Math.min(width, 520) - PAD * 2 - 10 * 3) / 4);
  // the other colour themes are hidden, not removed (22/12): a phone still on one shows none of the three chosen
  const mode = hasMedia ? null : look.followSystem ? 'system' : haze ? side : look.preset === 'light' || look.preset === 'dark' ? look.preset : null;
  return (
    <>
      <Seg
        wide
        options={MODES}
        value={mode}
        onSelect={(m) =>
          set({
            preset: m === 'system' ? systemPreset(scheme) : m,
            followSystem: m === 'system',
            ...(hasMedia ? { background: { ...bg, type: 'preset' as const } } : null), // a colour takes the place of your photo / video
          })
        }
        labels={{ system: t('preset.system'), light: t('preset.light'), dark: t('preset.dark') }}
      />
      {!haze && look.preset === 'cover' && <Text style={{ color: textSecondary, fontSize: 12, marginTop: 10 }}>{t('studio.coverHint')}</Text>}
      {haze || !themeUsesCover({ preset: look.preset, style: 'glass', effects: look.effects }) ? (
        <>
          <Label>{t('studio.accent')}</Label>
          <Accents value={look.accent} from={side} onPick={(id) => set({ accent: id })} />
        </>
      ) : null}
      {haze ? null : (
        <>
          <Label>{t('studio.background')}</Label>
          <View style={{ flexDirection: 'row', gap: 10 }}>
            <MediaTile kind="image" size={tile} selected={hasMedia && bg.type === 'image'} uri={bg.uri} busy={picking === 'image'} onPress={() => onMedia('image')} />
            <MediaTile kind="video" size={tile} selected={hasMedia && bg.type === 'video'} uri={bg.uri} busy={picking === 'video'} onPress={() => onMedia('video')} />
          </View>
        </>
      )}

      {/* Android: the only style with a live blur there; Auto measures the phone (glass/blurLevel.ts) */}
      {haze && HAS_LIVE_BLUR && (
        <>
          <Label>{t('studio.blurLevel')}</Label>
          <Seg
            wide
            options={BLUR_PICKS}
            value={blur}
            onSelect={setBlur}
            labels={{ auto: t('studio.blurLevel.auto'), high: t('studio.blurLevel.high'), low: t('studio.blurLevel.low'), off: t('studio.blurLevel.off') }}
          />
          <Text style={{ color: textSecondary, fontSize: 13, lineHeight: 18, marginTop: 8, marginHorizontal: 14 }}>{t('studio.blurLevel.hint')}</Text>
        </>
      )}

      {haze ? null : (
        <>
        {/* Look: background effect, glass type, glass blur — rows like the Pop side */}
        <Group label={t('studio.popLook')} color={GROUP_COLORS.yellow} style={{ marginTop: 28 }}>
          {(AMBIENT_PRESETS as ThemePresetId[]).includes(look.preset) && (
            <Row
              first
              title={t('studio.ambient')}
              hint={`${t(`studio.ambient.${look.preset as AmbientPresetId}`)}${look.preset !== 'latte' ? ` ${t('studio.ambientPause')}` : ''}`}
              right={<Toggle value={look.effects.ambient[look.preset as AmbientPresetId]} onChange={(on) => fx({ ambient: { ...look.effects.ambient, [look.preset as AmbientPresetId]: on } })} />}
            />
          )}
          {look.preset === 'meteor' && look.effects.ambient.meteor && (
            <Row
              title={t('studio.meteorLevel')}
              right={
                <Seg
                  options={['0', '1', '2', '3'] as const}
                  value={String(look.effects.meteorLevel ?? 1) as '0' | '1' | '2' | '3'}
                  onSelect={(v) => fx({ meteorLevel: Number(v) })}
                  labels={{ '0': t('studio.meteorLevel.0'), '1': t('studio.meteorLevel.1'), '2': t('studio.meteorLevel.2'), '3': t('studio.meteorLevel.3') }}
                />
              }
            />
          )}
          {look.preset === 'smoke' && (
            <View style={styles.block}>
              <Text style={[styles.label, { color: text }]}>{t('studio.smokeTone')}</Text>
              <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 10, marginTop: 10 }}>
                {SMOKE_TONES.map((tone) => (
                  <ToneChip
                    key={tone}
                    tone={tone}
                    label={t(`studio.smokeTone.${tone}`)}
                    on={(look.effects.smokeTone ?? 'coffee') === tone}
                    ring={accent}
                    text={text}
                    dim={textSecondary}
                    onPress={() => fx({ smokeTone: tone })}
                  />
                ))}
              </View>
              {(look.effects.smokeTone ?? 'coffee') === 'cover' && <Text style={{ color: textSecondary, fontSize: 12, marginTop: 8 }}>{t('studio.coverHint')}</Text>}
              {look.effects.ambient.smoke && (
                <>
                  <View style={styles.sliderHead}>
                    <Text style={[styles.label, { color: text }]}>{t('studio.smokeSpeed')}</Text>
                    <Text style={{ color: textSecondary, fontSize: 13 }}>{smokeSpeed.toFixed(1)}×</Text>
                  </View>
                  <Slider value={(smokeSpeed - 0.3) / 1.7} thickness={6} fill={accent} track={border} onChange={smokeS.change} onCommit={smokeS.commit} />
                </>
              )}
            </View>
          )}
          <Row
            first={!(AMBIENT_PRESETS as ThemePresetId[]).includes(look.preset) && look.preset !== 'smoke'}
            title={t('studio.material')}
            hint={t(`studio.material.${look.glass.material ?? 'glow'}.hint`)}
          />
          {/* 9 looks don't fit a segmented control: a wrapping set of chips, the chosen one filled */}
          <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 8, paddingBottom: 12 }}>
            {GLASS_TYPES.map((m) => {
              const on = (look.glass.material ?? 'liquid') === m;
              return (
                <Tap
                  key={m}
                  kind="button"
                  radius={16}
                  haptic="select"
                  onPress={() => glass({ material: m })}
                  accessibilityState={{ selected: on }}
                  style={{ minHeight: 36, paddingHorizontal: 14, borderRadius: 16, justifyContent: 'center', borderWidth: StyleSheet.hairlineWidth, borderColor: theme.colors.border, backgroundColor: on ? accent : 'transparent' }}
                >
                  <Text style={{ color: on ? theme.colors.onAccent : text, fontWeight: '800', fontSize: 13 }}>{t(`studio.material.${m}`)}</Text>
                </Tap>
              );
            })}
          </View>
          {look.glass.material === 'liquid' && (
            <>
              {hasLiquidGlass && <Row title={t('studio.rim')} hint={t('studio.rim.hint')} right={<Toggle value={look.glass.rim !== false} onChange={(rim) => glass({ rim })} />} />}
              {hasLiquidGlass && <Row title={t('studio.liquidCards')} hint={t('studio.liquidCards.hint')} right={<Toggle value={look.glass.cardsIos === true} onChange={(cardsIos) => glass({ cardsIos })} />} />}
              {(look.glass.cardsIos !== true || !hasLiquidGlass) && (
                <>
                  <Row title={t('studio.cardLook')} hint={t('studio.cardLook.hint')} />
                  <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 8, paddingBottom: 12 }}>
                    {GLASS_MATERIALS.filter(isLens).map((m) => {
                      const on = (look.glass.cardLook ?? 'ios') === m;
                      return (
                        <Tap
                          key={m}
                          kind="button"
                          radius={16}
                          haptic="select"
                          onPress={() => glass({ cardLook: m })}
                          accessibilityState={{ selected: on }}
                          style={{ minHeight: 36, paddingHorizontal: 14, borderRadius: 16, justifyContent: 'center', borderWidth: StyleSheet.hairlineWidth, borderColor: theme.colors.border, backgroundColor: on ? accent : 'transparent' }}
                        >
                          <Text style={{ color: on ? theme.colors.onAccent : text, fontWeight: '800', fontSize: 13 }}>{t(`studio.material.${m}`)}</Text>
                        </Tap>
                      );
                    })}
                  </View>
                </>
              )}
            </>
          )}
          {/* 07/12: shown in Liquid (iOS) too (it is the cards' refraction there); Neon has no refraction */}
          {look.glass.material !== 'neon' && (
            <Row title={t('studio.lens')} hint={t('studio.lens.hint')} right={<Toggle value={look.glass.lens !== false} onChange={(lens) => glass({ lens })} />} />
          )}
          <Row
            title={t('studio.buttonShape')}
            right={
              <Seg
                options={['square', 'round'] as const}
                value={look.buttonShape}
                onSelect={(buttonShape) => set({ buttonShape })}
                labels={{ square: t('studio.buttonShape.square'), round: t('studio.buttonShape.round') }}
              />
            }
          />
          {/* Neon: light colour (first = the theme's accent). Each dot glows in its own colour */}
          {look.glass.material === 'neon' && (
            <View style={[styles.block, { flexDirection: 'row', flexWrap: 'wrap', gap: 12 }]}>
              {NEON_COLORS.map((c) => {
                const col = c || accent;
                const on = (look.glass.neon ?? '') === c;
                return (
                  <Tap
                    kind="button"
                    radius={14}
                    haptic="select"
                    key={c || 'auto'}
                    onPress={() => glass({ neon: c })}
                    hitSlop={6}
                    accessibilityLabel={c || t('studio.neon.auto')}
                    style={{
                      width: 38, height: 38, borderRadius: 19, alignItems: 'center', justifyContent: 'center',
                      backgroundColor: 'rgba(8,8,20,0.6)', borderWidth: on ? 2 : 1, borderColor: col,
                      boxShadow: `0px 0px ${on ? 14 : 7}px ${col}`,
                    }}
                  >
                    {c === '' ? <Text style={{ color: col, fontSize: 11, fontWeight: '800' }}>A</Text> : <View style={{ width: 12, height: 12, borderRadius: 6, backgroundColor: col, boxShadow: `0px 0px 6px ${col}` }} />}
                  </Tap>
                );
              })}
            </View>
          )}
          <View style={[styles.block, { borderTopWidth: StyleSheet.hairlineWidth, borderTopColor: border }]}>
            <View style={[styles.sliderHead, { marginTop: 0 }]}>
              <Text style={[styles.label, { color: text }]}>{t('studio.blur')}</Text>
              <Text style={{ color: textSecondary, fontSize: 13 }}>{Math.round(look.glass.blur)}</Text>
            </View>
            <Slider value={look.glass.blur / 100} thickness={6} fill={accent} track={border} onChange={blurS.change} onCommit={blurS.commit} />
            <Text style={{ color: textSecondary, fontSize: 12, marginTop: 6 }}>{t('studio.blurHint')}</Text>
          </View>
        </Group>

        {/* Background (09/12): choosing a photo / video moved up among the themes; what stays here are its adjustments */}
        {hasMedia && (
        <Group label={t('studio.background')} color={GROUP_COLORS.sky}>
          {hasMedia && (
            <View style={[styles.block]}>
              <View style={[styles.sliderHead, { marginTop: 0 }]}>
                <Text style={[styles.label, { color: text }]}>{t('studio.dim')}</Text>
                <Text style={{ color: textSecondary, fontSize: 13 }}>{Math.round((bg.dim / 0.8) * 100)}%</Text>
              </View>
              <Slider value={bg.dim / 0.8} thickness={6} fill={accent} track={border} onChange={dimS.change} onCommit={dimS.commit} />
            </View>
          )}
        </Group>
        )}
        </>
      )}
    </>
  );
}

const styles = StyleSheet.create({
  topBar: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' },
  circle: { width: 38, height: 38, borderRadius: 19, alignItems: 'center', justifyContent: 'center' },
  title: { fontSize: 20, fontWeight: '800' },
  label2: { fontSize: 14, fontWeight: '500', marginTop: 18, marginBottom: 8, marginLeft: 14 },
  section: { fontSize: 18, fontWeight: '800', marginTop: 26, marginBottom: 6 },
  thumb: { position: 'absolute', left: 0, top: 0, width: '100%', height: '100%' }, // a bundled picture keeps its own pixel size unless told otherwise
  accentDot: { width: 42, height: 42, borderRadius: 21, borderWidth: 2.5, alignItems: 'center', justifyContent: 'center' },
  systemBadge: {
    position: 'absolute', left: '50%', top: '42%', marginLeft: -14, width: 28, height: 28, borderRadius: 14,
    borderWidth: StyleSheet.hairlineWidth, alignItems: 'center', justifyContent: 'center',
  },
  sliderHead: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', marginTop: 22 },
  label: { fontSize: 15, fontWeight: '700' },
  switchRow: { flexDirection: 'row', alignItems: 'center', gap: 12, marginTop: 18 },
  block: { paddingHorizontal: 16, paddingVertical: 14 },
});

// Ô chọn dải màu khói: chấm tròn tô chuyển màu của dải (Theo ảnh bìa: ba màu mẫu), vòng màu nhấn hiện / tắt êm khi chọn
const rgbHex = (c: number[]) => '#' + c.map((v) => Math.round(v * 255).toString(16).padStart(2, '0')).join('');
function ToneChip({ tone, label, on, ring, text, dim, onPress }: { tone: SmokeTone; label: string; on: boolean; ring: string; text: string; dim: string; onPress: () => void }) {
  const colors: [string, string, string] =
    tone === 'cover' ? ['#E2574C', '#F2B134', '#3E8EDE'] : [rgbHex(SMOKE_COLORS[tone].c[3]), rgbHex(SMOKE_COLORS[tone].c[1]), rgbHex(SMOKE_COLORS[tone].c[2])];
  const ringStyle = useAnimatedStyle(() => ({
    opacity: withTiming(on ? 1 : 0, { duration: 180 }),
    transform: [{ scale: withTiming(on ? 1 : 0.86, { duration: 220 }) }],
  }));
  return (
    <Tap kind="button" radius={24} onPress={onPress} hitSlop={4} style={{ width: 58, alignItems: 'center' }}>
      <View style={{ width: 48, height: 48, alignItems: 'center', justifyContent: 'center' }}>
        <Animated.View style={[StyleSheet.absoluteFill, { borderRadius: 24, borderWidth: 2, borderColor: ring }, ringStyle]} />
        <LinearGradient colors={colors} start={{ x: 0, y: 1 }} end={{ x: 1, y: 0 }} style={{ width: 38, height: 38, borderRadius: 19 }} />
      </View>
      <Text numberOfLines={1} style={{ color: on ? text : dim, fontSize: 11, fontWeight: on ? '700' : '500', marginTop: 4 }}>
        {label}
      </Text>
    </Tap>
  );
}

// Cartoon side (22/12): the background (light, dark, Fable's ice and night snow, a colour band, your photo or video),
// light / dark for the scenes and bands, and the button colour. Each tile is a cartoon card with snow on it
const TOON_SCENE_THUMBS = {
  ice: [require('../../assets/cartoon/bg-ice-light.jpg'), require('../../assets/cartoon/bg-ice-dark.jpg')],
  night: [require('../../assets/cartoon/bg-night-light.jpg'), require('../../assets/cartoon/bg-night-dark.jpg')],
} as const;
function ToonMini({ dark, bg }: { dark: boolean; bg?: string }) {
  const card = dark ? '#2D3558' : '#FFFFFF';
  const lip = dark ? '#161B33' : '#C3CFE0';
  const line = dark ? '#4A5480' : '#C9D3E3';
  const box = (w: number | `${number}%`, c: string) => (
    <View style={{ width: w, height: 30, borderRadius: 9, backgroundColor: card, boxShadow: `0px 3px 0px ${lip}`, flexDirection: 'row', alignItems: 'center', paddingHorizontal: 6, gap: 6 }}>
      <View style={{ width: 16, height: 16, borderRadius: 4, backgroundColor: c }} />
      <View style={{ flex: 1, height: 4, borderRadius: 2, backgroundColor: line }} />
    </View>
  );
  return (
    <View style={{ flex: 1, alignSelf: 'stretch', padding: 10, gap: 8, backgroundColor: bg ?? (dark ? '#1D2440' : '#E2EFFB') }}>
      <View style={{ width: '40%', height: 6, borderRadius: 3, backgroundColor: line }} />
      {box('100%', '#8F7BF2')}
      <View style={{ flexDirection: 'row', gap: 8 }}>
        <View style={{ flex: 1 }}>{box('100%', '#FF9A3D')}</View>
        <View style={{ flex: 1 }}>{box('100%', '#2FB37F')}</View>
      </View>
    </View>
  );
}
function CartoonPane({ look, set, onMedia, picking }: PaneProps & { onMedia: (k: 'image' | 'video') => void; picking: BackgroundType | null }) {
  const { theme } = useTheme();
  const t = useT();
  const { width } = useScreenSize();
  const c = look.cartoon ?? { bg: 'plain' as CartoonBg, dark: false, tone: 2, accent: 'purple' };
  const dark = c.dark === true;
  const { text, textSecondary } = theme.colors;
  const tileW = Math.floor((Math.min(width, 520) - PAD * 2 - 16) / 2);
  const setCartoon = (patch: Partial<NonNullable<Look['cartoon']>>) => set({ cartoon: { ...c, ...patch } });
  const plainBg = (patch: Partial<NonNullable<Look['cartoon']>>) => set({ cartoon: { ...c, ...patch }, ...(look.background.type !== 'preset' ? { background: { ...look.background, type: 'preset' as const } } : null) });
  const tile = (key: string, label: string, on: boolean, onPress: () => void, inner: React.ReactNode) => (
    <Tap key={key} kind="button" radius={22} haptic="select" onPress={onPress} accessibilityRole="radio" accessibilityState={{ selected: on }} accessibilityLabel={label}
      style={{ width: tileW, padding: 8, paddingBottom: 14, borderRadius: 22, backgroundColor: theme.colors.card, boxShadow: on ? `0px 6px 0px ${toonEdge(theme.colors.accent)}` : skinShadow(dark) }}>
      {/* the ring is a view of its own, drawn before the snow so the snow covers its top edge */}
      {on ? <View pointerEvents="none" style={{ position: 'absolute', left: -3, right: -3, top: -3, bottom: -3, borderRadius: 25, borderWidth: 3, borderColor: theme.colors.accent }} /> : null}
      <View style={{ height: 104, borderRadius: 16, overflow: 'hidden', backgroundColor: dark ? '#232A4A' : '#EEF3FA', alignItems: 'center', justifyContent: 'center' }}>{inner}</View>
      <View style={{ flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', marginTop: 12, paddingHorizontal: 6 }}>
        <Text style={{ color: text, fontSize: 16, fontWeight: '900' }}>{label}</Text>
        {on ? <View style={{ width: 22, height: 22, borderRadius: 11, backgroundColor: theme.colors.accent, alignItems: 'center', justifyContent: 'center' }}><Ionicons name="checkmark" size={15} color="#FFFFFF" /></View> : null}
      </View>
      <SnowLayer />
    </Tap>
  );
  const band = TOON_BANDS[c.tone ?? 2] ?? TOON_BANDS[2];
  return (
    <View>
      <Seg wide options={LIGHT_DARK} value={dark ? 'dark' : 'light'} onSelect={(v) => setCartoon({ dark: v === 'dark' })} labels={{ light: t('preset.light'), dark: t('preset.dark') }} />
      <Label>{t('studio.toon.bg')}</Label>
      <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 16, rowGap: 28, marginTop: 14 }}>
        {tile('plain', t('studio.toon.plain'), c.bg === 'plain', () => plainBg({ bg: 'plain' }), <ToonMini dark={dark} />)}
        {tile('ice', t('studio.toon.ice'), c.bg === 'ice', () => plainBg({ bg: 'ice' }), <Image source={TOON_SCENE_THUMBS.ice[dark ? 1 : 0]} resizeMode="cover" style={styles.thumb} />)}
        {tile('night', t('studio.toon.night'), c.bg === 'night', () => plainBg({ bg: 'night' }), <Image source={TOON_SCENE_THUMBS.night[dark ? 1 : 0]} resizeMode="cover" style={styles.thumb} />)}
        {tile('palette', t('studio.toon.palette'), c.bg === 'palette', () => plainBg({ bg: 'palette' }), <ToonMini dark={dark} bg={band[dark ? 1 : 0]} />)}
        {tile('photo', t('studio.toon.photo'), c.bg === 'image', () => onMedia('image'), picking === 'image' ? <ActivityIndicator color={textSecondary} /> : <Ionicons name="image-outline" size={34} color={textSecondary} />)}
        {tile('video', t('studio.toon.video'), c.bg === 'video', () => onMedia('video'), picking === 'video' ? <ActivityIndicator color={textSecondary} /> : <Ionicons name="videocam-outline" size={34} color={textSecondary} />)}
      </View>
      {c.bg === 'palette' ? (
        <>
          <Label>{t('studio.toon.band')}</Label>
          <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 12, marginTop: 10 }}>
            {TOON_BANDS.map((b, i) => (
              <Tap key={i} kind="button" radius={22} haptic="select" onPress={() => setCartoon({ tone: i })} accessibilityRole="radio" accessibilityState={{ selected: c.tone === i }} style={[styles.accentDot, { borderColor: c.tone === i ? text : 'transparent' }]}>
                <View style={{ width: 32, height: 32, borderRadius: 16, backgroundColor: b[dark ? 1 : 0], boxShadow: '0px 3px 0px rgba(0,0,0,0.15)' }} />
              </Tap>
            ))}
          </View>
        </>
      ) : null}
      <Label>{t('studio.accent')}</Label>
      <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 12, marginTop: 10 }}>
        {(Object.keys(TOON_ACCENTS) as ToonAccent[]).map((id) => (
          <Tap key={id} kind="button" radius={22} haptic="select" onPress={() => setCartoon({ accent: id })} accessibilityRole="radio" accessibilityState={{ selected: c.accent === id }} accessibilityLabel={t(`studio.accent.${id}`)} style={[styles.accentDot, { borderColor: c.accent === id ? TOON_ACCENTS[id] : 'transparent' }]}>
            <View style={{ width: 32, height: 32, borderRadius: 16, backgroundColor: TOON_ACCENTS[id], boxShadow: '0px 3px 0px rgba(0,0,0,0.18)' }} />
          </Tap>
        ))}
      </View>
    </View>
  );
}
const skinShadow = (dark: boolean) => `0px 6px 0px ${dark ? '#161B33' : 'rgba(60,70,100,0.18)'}`;

// Pop side of Appearance: 8 Pop themes + look options (outline, shadow, shadow colour, background pattern, follow phone)
function PopPane({ look, set }: PaneProps) {
  const { theme } = useTheme();
  const t = useT();
  const scheme = useColorScheme();
  const p = look.pop;
  const setPop = (patch: Partial<Look['pop']>) => set({ pop: { ...p, ...patch } });
  return (
    <>
      <View accessibilityRole="radiogroup" style={{ flexDirection: 'row', paddingVertical: 6, paddingHorizontal: 6, borderRadius: 20 }}>
        <FrostFill radius={theme.style === 'pop' ? 14 : 20} />
        {POP_THEME_ORDER.map((id) => {
          const c = POP_THEMES[id];
          const on = p.theme === id;
          return (
            <Tap key={id} kind="button" radius={20} haptic="select" onPress={() => setPop({ theme: id, followSystem: false })} accessibilityRole="radio" accessibilityState={{ selected: on }} accessibilityLabel={POP_THEME_NAMES[id]} style={{ flex: 1, height: 44, alignItems: 'center', justifyContent: 'center' }}>
              <View style={{ width: 38, height: 38, borderRadius: 19, borderWidth: 2.5, borderColor: on ? theme.colors.text : 'transparent', alignItems: 'center', justifyContent: 'center' }}>
                <LinearGradient colors={[c.bg, c.bg, c.accent, c.accent]} locations={[0, 0.5, 0.5, 1]} start={{ x: 0, y: 0 }} end={{ x: 1, y: 1 }} style={{ width: 28, height: 28, borderRadius: 14, borderWidth: 1.5, borderColor: theme.colors.glassTint === 'dark' ? '#8A8B94' : '#111111' }} />
              </View>
            </Tap>
          );
        })}
      </View>
      <Label>{t('studio.pop.line')}</Label>
      <Seg wide options={POP_LINES} value={p.line} onSelect={(line) => setPop({ line })} labels={{ thin: t('studio.pop.line.thin'), bold: t('studio.pop.line.bold'), chunky: t('studio.pop.line.chunky') }} />
      <Label>{t('studio.pop.shadow')}</Label>
      <Seg wide options={POP_SHADOWS} value={p.shadow} onSelect={(shadow) => setPop({ shadow })} labels={{ none: t('studio.pop.shadow.none'), short: t('studio.pop.shadow.short'), long: t('studio.pop.shadow.long') }} />
      <Label>{t('studio.pop.shadowColor')}</Label>
      <Seg wide options={POP_SHADOW_COLORS} value={p.shadowColor} onSelect={(shadowColor) => setPop({ shadowColor })} labels={{ ink: t('studio.pop.shadowColor.ink'), accent: t('studio.pop.shadowColor.accent') }} />
      <Label>{t('studio.pop.pattern')}</Label>
      <Seg wide options={POP_PATTERNS} value={p.pattern} onSelect={(pattern) => setPop({ pattern })} labels={{ plain: t('studio.pop.pattern.plain'), dots: t('studio.pop.pattern.dots'), grid: t('studio.pop.pattern.grid') }} />
      <Group label="" color={GROUP_COLORS.yellow} style={{ marginTop: 18 }} bare foot={t('studio.pop.followHint')}>
        <Row first title={t('studio.pop.follow')} right={<Toggle label={t('studio.pop.follow')} value={p.followSystem} onChange={(v) => setPop(v ? { followSystem: true, theme: popSystemTheme(scheme) } : { followSystem: false })} />} />
      </Group>
    </>
  );
}
