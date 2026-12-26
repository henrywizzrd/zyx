// Support ZYX › Statement (26/12, Tyson; approved mock "ZYX donate page"): every donation and every server bill, split by
// where the money came in, newest first or by who gave the most (several donations of one person are added up).
import React, { useMemo, useState } from 'react';
import { ActivityIndicator, RefreshControl, ScrollView, StyleSheet, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { Text } from '../components/T';
import { Tap } from '../components/Tap';
import { useTheme } from '../theme/ThemeProvider';
import { useContentInsets } from '../components/FloatingDock';
import { useT, type StringKey } from '../i18n';
import { Group, GROUP_COLORS, PageHeader, Row, Seg } from '../components/SettingsUI';
import { BILLS, ranking, wayOf, type Donation, type Way } from '../data/donations';
import { DonorRow, shortDay, usd, useFundingPage } from './SupportScreen';

type Filter = 'all' | Exclude<Way, 'other'>;
const FILTERS: { id: Filter; key: StringKey }[] = [
  { id: 'all', key: 'donate.all' },
  { id: 'vn', key: 'donate.inVn' },
  { id: 'kofi', key: 'donate.channel.kofi' },
  { id: 'paypal', key: 'donate.channel.paypal' },
];
const CHANNEL_KEY: Record<string, StringKey> = { vietqr: 'donate.channel.vietqr', paypal: 'donate.channel.paypal', kofi: 'donate.channel.kofi' };
const PAGE = 60;
const money = (n: number) => `$${n.toFixed(2)}`;

export function StatementScreen() {
  const { theme } = useTheme();
  const t = useT();
  const pad = useContentInsets();
  const { text, textSecondary, accent, border } = theme.colors;
  const vi = theme.language === 'vi';
  const { funding, failed, refreshing, load, refresh } = useFundingPage();
  const [filter, setFilter] = useState<Filter>('all');
  const [order, setOrder] = useState<'new' | 'most'>('new');
  const [shown, setShown] = useState(PAGE);

  const all = useMemo(() => funding?.donations ?? [], [funding]);
  const count = (f: Filter) => (f === 'all' ? all.length : all.filter((d) => wayOf(d.channel) === f).length);
  const list = useMemo(() => (filter === 'all' ? all : all.filter((d) => wayOf(d.channel) === filter)), [all, filter]);
  const sum = list.reduce((s, d) => s + Math.round(d.amountUsd * 100), 0) / 100;
  const ranks = useMemo(() => (order === 'most' ? ranking(list) : []), [list, order]);
  // the bills stand among the donations by their day; donations come newest first, the ones without a day last
  const lines = useMemo(() => {
    const out: ({ bill: (typeof BILLS)[number] } | { gift: Donation })[] = list.map((gift) => ({ gift }));
    if (filter === 'all')
      for (const bill of BILLS) {
        const at = out.findIndex((x) => 'gift' in x && (x.gift.receivedOn ?? '') <= bill.paidOn);
        out.splice(at < 0 ? out.length : at, 0, { bill });
      }
    return out;
  }, [list, filter]);

  const day = (iso?: string) => <Text style={{ width: vi ? 42 : 50, color: textSecondary, fontSize: 13, fontVariant: ['tabular-nums'] }}>{iso ? shortDay(iso, vi) : ''}</Text>;
  const amount = (s: string, color: string) => <Text style={{ color, fontSize: 15, fontWeight: '600', fontVariant: ['tabular-nums'] }}>{s}</Text>;
  const giftHint = (d: Donation) => {
    const way = t(CHANNEL_KEY[d.channel] ?? 'donate.channel.other');
    const own = d.originalCurrency === 'VND' && d.originalAmount != null ? `${d.originalAmount.toLocaleString(vi ? 'vi-VN' : 'en-US')} đ, ${way}` : way;
    return d.message ? `${own}\n“${d.message}”` : own;
  };
  const n = order === 'most' ? ranks.length : lines.length;

  return (
    <View style={{ flex: 1 }}>
      <ScrollView
        showsVerticalScrollIndicator={false}
        refreshControl={<RefreshControl refreshing={refreshing} onRefresh={refresh} tintColor={text} />}
        contentContainerStyle={{ paddingTop: pad.top + 8, paddingBottom: pad.bottom + pad.endPadding, paddingHorizontal: 16, width: '100%', maxWidth: 560, alignSelf: 'center' }}
      >
        <PageHeader title={t('donate.statement')} />
        <View accessibilityRole="tablist" style={[styles.tabs, { borderBottomColor: border }]}>
          {FILTERS.map((f) => {
            const on = f.id === filter;
            return (
              <Tap
                key={f.id}
                kind="button"
                radius={8}
                haptic="select"
                onPress={() => {
                  setFilter(f.id);
                  setShown(PAGE);
                }}
                accessibilityRole="tab"
                accessibilityState={{ selected: on }}
                style={styles.tab}
              >
                <Text numberOfLines={1} style={{ color: on ? text : textSecondary, fontSize: 15, fontWeight: '600' }}>
                  {t(f.key)}
                  <Text style={{ color: textSecondary, fontWeight: '400' }}>{` ${count(f.id)}`}</Text>
                </Text>
                <View style={{ position: 'absolute', left: 0, right: 0, bottom: 0, height: 2, backgroundColor: on ? text : 'transparent' }} />
              </Tap>
            );
          })}
        </View>

        {!funding ? (
          failed ? null : <ActivityIndicator color={text} style={{ marginTop: 28 }} />
        ) : (
          <>
            <View style={styles.total}>
              <Text style={{ color: text, fontSize: 32, lineHeight: 38, fontWeight: '700', fontVariant: ['tabular-nums'] }}>{money(sum)}</Text>
              <Text style={{ color: textSecondary, fontSize: 14 }}>{t(list.length === 1 ? 'donate.fromOne' : 'donate.from', { n: list.length })}</Text>
            </View>
            <Seg
              wide
              options={['new', 'most'] as const}
              value={order}
              onSelect={(o) => {
                setOrder(o);
                setShown(PAGE);
              }}
              labels={{ new: t('donate.latest'), most: t('donate.top') }}
            />
            <Group label="" bare color={GROUP_COLORS.mint} style={{ marginTop: theme.style === 'cartoon' ? 30 : theme.style === 'pop' ? 18 : 12 }}>
              {n === 0 ? <Row first title={t('donate.noneYet')} /> : null}
              {order === 'most'
                ? ranks.slice(0, shown).map((d, i) => <DonorRow key={d.name.toLowerCase()} donor={d} place={i + 1} first={i === 0} />)
                : lines.slice(0, shown).map((x, i) =>
                    'bill' in x ? (
                      <Row key={`b${x.bill.paidOn}`} first={i === 0} left={day(x.bill.paidOn)} title={t('donate.bill')} hint={t('donate.billNote', { day: shortDay(x.bill.until, vi) })} right={amount(`−${money(x.bill.amountUsd)}`, text)} />
                    ) : (
                      <Row key={x.gift.id} first={i === 0} left={day(x.gift.receivedOn)} title={x.gift.donorName} hint={giftHint(x.gift)} right={amount(`+${money(x.gift.amountUsd)}`, theme.style === 'pop' ? text : accent)} />
                    )
                  )}
              {n > shown ? <Row title={t('donate.showAll')} onPress={() => setShown(n)} right={<Ionicons name="chevron-down" size={18} color={textSecondary} />} /> : null}
            </Group>
          </>
        )}
        {/* nothing yet, or the cached copy is shown but the refresh failed */}
        {failed ? (
          <Group label="" bare color={GROUP_COLORS.mint} style={{ marginTop: 14 }}>
            <Row first title={t('donate.retry')} onPress={load} right={<Ionicons name="refresh" size={18} color={textSecondary} />} />
          </Group>
        ) : null}
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  tabs: { flexDirection: 'row', justifyContent: 'space-between', marginTop: 14, borderBottomWidth: StyleSheet.hairlineWidth },
  tab: { height: 44, justifyContent: 'center', paddingHorizontal: 1 },
  total: { flexDirection: 'row', alignItems: 'baseline', justifyContent: 'space-between', marginTop: 16, marginBottom: 14 },
});
