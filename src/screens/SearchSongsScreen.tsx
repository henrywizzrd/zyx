// Browse layout of Search › "For you": the whole list on a page of its own, ten more songs each time its end is reached.
// (Hot opens the Trending page, which already has the countries and the week / month / year.)
import React from 'react';
import { ActivityIndicator, ScrollView, View, type NativeScrollEvent, type NativeSyntheticEvent } from 'react-native';
import { useContentInsets } from '../components/FloatingDock';
import { MoreSongs, NoSongs, Rows, useDiscover } from '../components/search/SearchDiscover';
import { PageHeader } from '../components/SettingsUI';
import { useT } from '../i18n';

export function SearchSongsScreen() {
  const t = useT();
  const pad = useContentInsets();
  const d = useDiscover(true, 'taste');
  const onScroll = (e: NativeSyntheticEvent<NativeScrollEvent>) => {
    const { contentOffset: o, layoutMeasurement: v, contentSize: c } = e.nativeEvent;
    if (o.y > 24 && o.y + v.height > c.height - 260) void d.showMore();
  };
  return (
    <ScrollView onScroll={onScroll} scrollEventThrottle={64} showsVerticalScrollIndicator={false} contentContainerStyle={{ paddingTop: pad.top + 8, paddingBottom: pad.bottom + pad.endPadding, paddingHorizontal: 16, width: '100%', maxWidth: 560, alignSelf: 'center' }}>
      <PageHeader title={t('search.tab.taste')} />
      <View style={{ height: 10 }} />
      {d.items.length ? <Rows d={d} /> : d.cur === undefined ? <ActivityIndicator style={{ marginTop: 40 }} /> : <NoSongs d={d} h={220} />}
      <MoreSongs d={d} />
    </ScrollView>
  );
}
