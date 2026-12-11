// My QR code (Museum / profile card, redesign 07/12): a card with my avatar, Name #tag and a QR code of my profile
// link (zyx://u/<id>). Another phone scans it with "Scan" (added with the camera in the next build) and gets
// "Add friend" (= follow; following each other makes you friends) and then "Go to profile".
// 10/12 (Tyson): the popup is the place to share now — under the code sits the profile link (tap it to copy) with a
// Share button beside it; the Share tile in the account panel is gone.
// Drawn with react-native-qrcode-svg (MIT, on top of react-native-svg which the app already has); no native code.
import React, { useEffect, useState, useSyncExternalStore } from 'react';
import * as Clipboard from 'expo-clipboard';
import { BackHandler, Image, Pressable, Share, StyleSheet, View } from 'react-native';
import Animated, { FadeIn, FadeOut } from 'react-native-reanimated';
import { Text } from './T';
import QRCode from 'react-native-qrcode-svg';
import { Ionicons } from '@expo/vector-icons';
import { useT } from '../i18n';
import { useTheme } from '../theme/ThemeProvider';
import { popMode } from '../theme/pop';
import { currentAccount } from '../data/auth';
import { useProfile } from '../data/profile';
import { userLink } from '../data/shareLink';
import { Tap } from './Tap';
import { log } from '../data/applog';

let open = false;
let onScan: (() => void) | null = null;
const subs = new Set<() => void>();
const set = (v: boolean) => {
  open = v;
  subs.forEach((f) => f());
};
export const openMyQr = () => {
  log('ui', 'my QR: open');
  set(true);
};
// straight to the camera scanner (Library's avatar menu); false when this build has no camera module
export const scanQr = () => {
  if (!onScan) return false;
  onScan();
  return true;
};
// the camera scanner registers itself here once it exists in the build
export const setQrScanner = (fn: (() => void) | null) => {
  onScan = fn;
  subs.forEach((f) => f());
};
const useOpen = () => useSyncExternalStore((f) => (subs.add(f), () => subs.delete(f)), () => open);

// 11/12: a plain layer over the whole app, not a Modal. Opened from the account panel (itself a Modal that is still
// closing at that moment) the Modal never came up on iOS: one Modal cannot be presented while another is going away.
export function QrSheetHost() {
  const shown = useOpen();
  useEffect(() => {
    if (!shown) return;
    log('ui', 'my QR: on screen');
    const sub = BackHandler.addEventListener('hardwareBackPress', () => (set(false), true));
    return () => sub.remove();
  }, [shown]);
  if (!shown) return null;
  return (
    <Animated.View entering={FadeIn.duration(160)} exiting={FadeOut.duration(120)} style={[StyleSheet.absoluteFill, { zIndex: 1000, elevation: 1000 }]} accessibilityViewIsModal>
      <QrCard />
    </Animated.View>
  );
}

function QrCard() {
  const t = useT();
  const { theme } = useTheme();
  const profile = useProfile();
  const acc = currentAccount();
  const pop = popMode.on;
  const ink = popMode.ink;
  const { text, textSecondary, accent, onAccent, surface } = theme.colors;
  const link = acc?.id ? userLink(acc.id) : '';
  const [copied, setCopied] = useState(false);
  useEffect(() => {
    if (!copied) return;
    const id = setTimeout(() => setCopied(false), 1800);
    return () => clearTimeout(id);
  }, [copied]);
  const copy = () => {
    Clipboard.setStringAsync(link).then(() => setCopied(true)).catch(() => {});
  };
  return (
    <View style={StyleSheet.absoluteFill}>
      <Pressable style={[StyleSheet.absoluteFill, { backgroundColor: 'rgba(0,0,0,0.55)' }]} onPress={() => set(false)} accessibilityLabel={t('common.close')} />
      <View style={styles.center} pointerEvents="box-none">
        <View style={[styles.card, { backgroundColor: surface }, pop ? { borderWidth: 2.5, borderColor: ink, boxShadow: `5px 5px 0px ${ink}` } : { boxShadow: '0px 24px 60px rgba(0,0,0,0.5)' }]}>
          <View style={[styles.avatar, { backgroundColor: profile.avatarColor }, pop && { borderWidth: 2.5, borderColor: ink }]}>
            {profile.avatar ? <Image source={{ uri: profile.avatar }} style={StyleSheet.absoluteFill} /> : <Ionicons name="person" size={30} color="rgba(255,255,255,0.85)" />}
          </View>
          <Text numberOfLines={1} style={{ color: text, fontSize: 20, fontWeight: '800', marginTop: 10 }}>
            {profile.name}
            <Text style={{ color: textSecondary, fontWeight: '600' }}>{` #${profile.tag}`}</Text>
          </Text>
          {acc ? (
            <View style={[styles.qr, pop && { borderWidth: 2.5, borderColor: ink }]}>
              <QRCode value={link} size={220} color="#111111" backgroundColor="#FFFFFF" ecl="M" />
            </View>
          ) : (
            <Text style={{ color: textSecondary, fontSize: 14, textAlign: 'center', marginVertical: 30 }}>{t('community.needAccount')}</Text>
          )}
          <Text style={{ color: textSecondary, fontSize: 12.5, textAlign: 'center' }}>{t('qr.hint')}</Text>
          {acc && (
            <View style={styles.linkRow}>
              <Tap kind="button" radius={24} onPress={copy} accessibilityLabel={`${link}. ${t('qr.copyHint')}`} style={[styles.link, { backgroundColor: pop ? '#FFFFFF' : theme.colors.bg }, pop && { borderWidth: 2.5, borderColor: ink }]}>
                <Text numberOfLines={1} ellipsizeMode="middle" style={{ flex: 1, color: pop ? ink : text, fontSize: 14, fontWeight: '600' }}>{link}</Text>
                <Ionicons name={copied ? 'checkmark' : 'copy-outline'} size={17} color={copied ? '#34C759' : textSecondary} />
              </Tap>
              <Tap kind="button" radius={24} onPress={() => Share.share({ message: t('profile.shareText', { name: profile.name, link }) }).catch(() => {})} accessibilityLabel={t('qr.share')} style={[styles.share, { backgroundColor: accent }, pop && { borderWidth: 2.5, borderColor: ink }]}>
                <Ionicons name="share-outline" size={20} color={onAccent} />
              </Tap>
            </View>
          )}
          {acc && <Text style={{ color: textSecondary, fontSize: 12, textAlign: 'center', marginTop: 8 }}>{t(copied ? 'qr.copied' : 'qr.copyHint')}</Text>}
          {onScan && (
            <View style={styles.btns}>
              <Tap kind="button" radius={22} onPress={() => { set(false); setTimeout(() => onScan?.(), 250); }} style={[styles.btn, { backgroundColor: pop ? '#FFFFFF' : theme.colors.bg }, pop && { borderWidth: 2.5, borderColor: ink }]}>
                <Ionicons name="scan-outline" size={17} color={pop ? ink : text} />
                <Text style={{ color: pop ? ink : text, fontWeight: '700', fontSize: 15 }}>{t('qr.scan')}</Text>
              </Tap>
            </View>
          )}
        </View>
        <Tap kind="button" radius={22} onPress={() => set(false)} accessibilityLabel={t('common.close')} style={[styles.close, pop ? { backgroundColor: '#FFFFFF', borderWidth: 2.5, borderColor: ink } : { backgroundColor: 'rgba(255,255,255,0.16)' }]}>
          <Ionicons name="close" size={22} color={pop ? ink : '#FFFFFF'} />
        </Tap>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  center: { flex: 1, alignItems: 'center', justifyContent: 'center', padding: 24 },
  card: { width: '100%', maxWidth: 340, borderRadius: 32, padding: 22, alignItems: 'center', borderCurve: 'continuous' },
  avatar: { width: 64, height: 64, borderRadius: 32, overflow: 'hidden', alignItems: 'center', justifyContent: 'center' },
  qr: { marginVertical: 18, padding: 14, borderRadius: 24, backgroundColor: '#FFFFFF' },
  linkRow: { flexDirection: 'row', gap: 8, marginTop: 16, alignSelf: 'stretch' },
  link: { flex: 1, height: 48, borderRadius: 24, flexDirection: 'row', alignItems: 'center', gap: 8, paddingHorizontal: 16 },
  share: { width: 48, height: 48, borderRadius: 24, alignItems: 'center', justifyContent: 'center' },
  btns: { flexDirection: 'row', gap: 10, marginTop: 12, alignSelf: 'stretch' },
  btn: { flex: 1, height: 46, borderRadius: 23, flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 8 },
  close: { marginTop: 18, width: 44, height: 44, borderRadius: 22, alignItems: 'center', justifyContent: 'center' },
});
