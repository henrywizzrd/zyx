// Settings › Support ZYX: optional donations, nothing is locked behind them.
// 26/12 redesign (Tyson; approved mock "ZYX donate page", board 2): the way to pay stands first (in Vietnam a QR code per
// bank, abroad Ko-fi and PayPal), then what the money is for (the server month, then the App Store), then who gave the
// most. The full list is a page of its own (StatementScreen). Goals and sums: data/donations.ts.
// No account number is written as text anywhere: a bank is its QR code only.
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { ActivityIndicator, Image, Linking, RefreshControl, ScrollView, StyleSheet, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import Animated, { FadeIn, useReducedMotion } from 'react-native-reanimated';
import { Text } from '../components/T';
import { Tap } from '../components/Tap';
import { useTheme } from '../theme/ThemeProvider';
import { popMode } from '../theme/pop';
import { skinMode } from '../theme/skin';
import { useContentInsets } from '../components/FloatingDock';
import { useNav } from '../nav/Nav';
import { useT, type StringKey } from '../i18n';
import { Group, GROUP_COLORS, PageHeader, Row, Seg } from '../components/SettingsUI';
import { log as appLog } from '../data/applog';
import { fetchFunding, goals, ranking, readFundingCache, SERVER_USD, type Funding, type TopDonor } from '../data/donations';

const PAYPAL = 'https://paypal.me/Tysonneee';
const KOFI = 'https://ko-fi.com/henrywizzrd';
const BANKS = [
  { id: 'vcb', name: 'Vietcombank', qr: require('../../assets/support/qr-vcb.png') },
  { id: 'tcb', name: 'Techcombank', qr: require('../../assets/support/qr-tcb.png') },
  { id: 'momo', name: 'MoMo', qr: require('../../assets/support/qr-momo.png') },
] as const;

export const usd = (n: number) => {
  const whole = Number.isInteger(n);
  return `$${n.toLocaleString('en-US', { minimumFractionDigits: whole ? 0 : 2, maximumFractionDigits: 2 })}`;
};
// 2027-01-25 → 25/1 (Vietnamese) or Jan 25
export const shortDay = (iso: string, vi: boolean) => {
  const [y, m, d] = iso.split('-').map(Number);
  return vi ? `${d}/${m}` : new Date(y, m - 1, d).toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
};

// The funding list for a page: the cached copy at once, then a fresh one
export function useFundingPage() {
  const [funding, setFunding] = useState<Funding | null>(() => readFundingCache());
  const [failed, setFailed] = useState(false);
  const [refreshing, setRefreshing] = useState(false);
  const alive = useRef(true);
  const load = useCallback(async () => {
    try {
      const f = await fetchFunding();
      if (!alive.current) return;
      setFunding(f);
      setFailed(false);
    } catch (e) {
      appLog('ui', `support: funding load failed ${String((e as Error)?.message ?? e)}`);
      if (alive.current) setFailed(true); // keep whatever is cached
    }
  }, []);
  useEffect(() => {
    alive.current = true;
    load();
    return () => {
      alive.current = false;
    };
  }, [load]);
  const refresh = useCallback(async () => {
    setRefreshing(true);
    await load();
    if (alive.current) setRefreshing(false);
  }, [load]);
  return { funding, failed, refreshing, load, refresh };
}

const WAY_KEY: Record<string, StringKey> = { vn: 'donate.inVn', kofi: 'donate.channel.kofi', paypal: 'donate.channel.paypal' };

// One place in the ranking
export function DonorRow({ donor, place, first }: { donor: TopDonor; place: number; first?: boolean }) {
  const { theme } = useTheme();
  const t = useT();
  const { text, textSecondary } = theme.colors;
  const top = place <= 3;
  const way = donor.way && WAY_KEY[donor.way] ? t(WAY_KEY[donor.way]) : '';
  return (
    <Row
      first={first}
      left={<Text style={{ width: 26, color: top ? text : textSecondary, fontSize: top ? 20 : 15, fontWeight: top ? '700' : '500', fontVariant: ['tabular-nums'] }}>{place}</Text>}
      title={donor.name}
      hint={[way, t(donor.times === 1 ? 'donate.once' : 'donate.times', { n: donor.times })].filter(Boolean).join(', ')}
      right={<Text style={{ color: text, fontSize: 15, fontWeight: '600', fontVariant: ['tabular-nums'] }}>{`$${donor.totalUsd.toFixed(2)}`}</Text>}
    />
  );
}

// Material has no card behind a group, only behind its rows: what is not a row brings its own
function Block({ children }: { children: React.ReactNode }) {
  const { theme } = useTheme();
  return <View style={skinMode.id === 'material' ? { backgroundColor: theme.colors.surface, paddingHorizontal: 14 } : null}>{children}</View>;
}

function Goal({ title, now, of, color, foot, line }: { title: string; now: number; of: number; color: string; foot: string; line?: boolean }) {
  const { theme } = useTheme();
  const { text, textSecondary, border } = theme.colors;
  const pct = Math.max(0, Math.min(1, now / of));
  return (
    <View style={[{ paddingVertical: 14 }, line && { borderTopWidth: StyleSheet.hairlineWidth, borderTopColor: border }]}>
      <View style={styles.between}>
        <Text style={{ flex: 1, color: text, fontSize: 16, fontWeight: '600' }}>{title}</Text>
        <Text style={{ color: textSecondary, fontSize: 15, fontVariant: ['tabular-nums'] }}>
          <Text style={{ color: text, fontWeight: '600' }}>{usd(now)}</Text>
          {` / ${usd(of)}`}
        </Text>
      </View>
      <View accessibilityRole="progressbar" accessibilityValue={{ min: 0, max: 100, now: Math.round(pct * 100) }} style={[styles.track, { backgroundColor: theme.colors.switchOff }]}>
        <View style={{ width: `${pct * 100}%`, height: '100%', borderRadius: 3, backgroundColor: color }} />
      </View>
      <Text style={{ color: textSecondary, fontSize: 13, lineHeight: 18, marginTop: 8 }}>{foot}</Text>
    </View>
  );
}

export function SupportScreen() {
  const { theme } = useTheme();
  const t = useT();
  const pad = useContentInsets();
  const { push } = useNav();
  const reduced = useReducedMotion();
  const { text, textSecondary, accent } = theme.colors;
  const pop = theme.style === 'pop';
  const vi = theme.language === 'vi';
  const link = pop ? text : accent; // Pop's accent is too light for words
  const gap = pop ? 20 : theme.style === 'cartoon' ? 32 : 14; // room for the hard shadow, or for the snow
  const { funding, failed, refreshing, load, refresh } = useFundingPage();
  const [way, setWay] = useState<'vn' | 'world'>(vi ? 'vn' : 'world');
  const [bankId, setBank] = useState<(typeof BANKS)[number]['id']>('vcb');
  const bank = BANKS.find((b) => b.id === bankId) ?? BANKS[0];

  const g = useMemo(() => (funding ? goals(funding.donations) : null), [funding]);
  const top = useMemo(() => (funding ? ranking(funding.donations).slice(0, 3) : []), [funding]);
  const store = g?.storeUsd ?? 0;
  const milestones = funding?.milestones ?? [];
  const next = milestones.find((m) => store < m.amountUsd) ?? milestones[milestones.length - 1];

  const open = (name: string, url: string) => {
    appLog('ui', `support: open ${name} (SupportScreen.tsx)`);
    Linking.openURL(url).catch(() => {});
  };
  const out = <Ionicons name="open-outline" size={18} color={textSecondary} />;

  const home = (
    <Block>
      <View accessibilityRole="tablist" style={[styles.between, { gap: 8 }]}>
        {BANKS.map((b) => {
          const on = b.id === bankId;
          return (
            <Tap key={b.id} kind="button" radius={8} haptic="select" onPress={() => setBank(b.id)} accessibilityRole="tab" accessibilityState={{ selected: on }} style={styles.bank}>
              <Text numberOfLines={1} style={{ color: on ? text : textSecondary, fontSize: 15, fontWeight: '600' }}>{b.name}</Text>
              <View style={{ position: 'absolute', left: 0, right: 0, bottom: 4, height: 2, borderRadius: 1, backgroundColor: on ? text : 'transparent' }} />
            </Tap>
          );
        })}
      </View>
      <View style={[styles.qr, pop && { borderWidth: popMode.line, borderColor: popMode.ink }]}>
        <Image key={bank.id} source={bank.qr} style={{ width: 208, height: 208 }} accessibilityLabel={t('support.qrOf', { bank: bank.name })} />
      </View>
      <Text style={{ color: textSecondary, fontSize: 13, lineHeight: 18, textAlign: 'center', marginTop: 12, marginBottom: 14, paddingHorizontal: 8 }}>{t('support.vnHint')}</Text>
    </Block>
  );
  const abroad = (
    <>
      <Row first title={t('donate.channel.kofi')} hint="ko-fi.com/henrywizzrd" onPress={() => open('Ko-fi', KOFI)} right={out} />
      <Row title={t('donate.channel.paypal')} hint="paypal.me/Tysonneee" onPress={() => open('PayPal', PAYPAL)} right={out} />
    </>
  );

  return (
    <View style={{ flex: 1 }}>
      <ScrollView
        showsVerticalScrollIndicator={false}
        refreshControl={<RefreshControl refreshing={refreshing} onRefresh={refresh} tintColor={text} />}
        contentContainerStyle={{ paddingTop: pad.top + 8, paddingBottom: pad.bottom + pad.endPadding, paddingHorizontal: 16, width: '100%', maxWidth: 560, alignSelf: 'center' }}
      >
        <PageHeader title={t('settings.support')} />
        <Text style={{ color: textSecondary, fontSize: 15, lineHeight: 21, marginTop: 10, marginBottom: 16 }}>{t('support.body')}</Text>
        <Seg wide options={['vn', 'world'] as const} value={way} onSelect={setWay} labels={{ vn: t('donate.inVn'), world: t('donate.abroad') }} />

        <Group label="" bare color={GROUP_COLORS.sky} style={{ marginTop: gap }}>
          <Animated.View key={way} entering={reduced ? undefined : FadeIn.duration(180)}>
            {way === 'vn' ? home : abroad}
          </Animated.View>
        </Group>

        {!funding ? (
          failed ? (
            <Group label="" bare color={GROUP_COLORS.mint} style={{ marginTop: gap }}>
              <Row first title={t('donate.retry')} onPress={load} right={<Ionicons name="refresh" size={18} color={textSecondary} />} />
            </Group>
          ) : (
            <ActivityIndicator color={text} style={{ marginTop: 28 }} />
          )
        ) : (
          <>
            <Group label="" bare color={GROUP_COLORS.lilac} style={{ marginTop: gap }}>
              <Block>
                {g ? <Goal title={t('donate.server')} now={g.serverUsd} of={SERVER_USD} color={accent} foot={t(g.serverUsd >= SERVER_USD ? 'donate.serverFull' : 'donate.serverUntil', { day: shortDay(g.until, vi) })} /> : null}
                {next ? <Goal line title={vi ? next.titleVi : next.titleEn} now={store} of={next.amountUsd} color={text} foot={t('donate.storeNote')} /> : null}
              </Block>
            </Group>

            <View style={[styles.between, { marginTop: 20, height: 44, paddingLeft: 2 }]}>
              <Text style={{ color: text, fontSize: 18, fontWeight: '600' }}>{t('donate.top')}</Text>
              <Tap kind="button" radius={12} onPress={() => push({ type: 'statement' })} style={{ height: 44, justifyContent: 'center', paddingHorizontal: 6 }}>
                <Text style={{ color: link, fontSize: 15, fontWeight: '600' }}>{t('donate.statement')}</Text>
              </Tap>
            </View>
            <Group label="" bare color={GROUP_COLORS.coral} style={{ marginTop: theme.style === 'cartoon' ? 16 : 2 }}>
              {top.length === 0 ? <Row first title={t('donate.noneYet')} /> : top.map((d, i) => <DonorRow key={d.name.toLowerCase()} donor={d} place={i + 1} first={i === 0} />)}
            </Group>
          </>
        )}
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  between: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' },
  track: { height: 6, borderRadius: 3, overflow: 'hidden', marginTop: 10 },
  bank: { height: 48, justifyContent: 'center', paddingHorizontal: 2 },
  qr: { alignSelf: 'center', marginTop: 10, padding: 6, borderRadius: 18, borderCurve: 'continuous', backgroundColor: '#FFFFFF' },
});
