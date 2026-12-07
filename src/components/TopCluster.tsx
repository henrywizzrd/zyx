// The filter + avatar capsule that floats at the top right of Library and Home (07/12). It stays where it is while the
// page scrolls under it. The three lines do what the screen gives them (Library: what the list shows; Home: which
// sections show). The avatar opens the account menu, the same on both screens.
import { startNotificationWatch, useUnreadCount } from '../data/notifications';
import React from 'react';
import { Share, StyleSheet, View } from 'react-native';
import { useT } from '../i18n';
import { useNav } from '../nav/Nav';
import { requestTab } from '../nav/homeEvents';
import { useProfile } from '../data/profile';
import { currentAccount } from '../data/auth';
import { userLink } from '../data/shareLink';
import { useActionSheet } from './ActionSheet';
import { openMyQr } from './QrSheet';
import { LibraryCornerPill } from './kit/LibrarySwitch';

export const CLUSTER_W = 94; // filter 40 + gap 4 + avatar 36 + padding 8 + 5 (rounded up)
export const CLUSTER_H = 46;

export function useAccountMenu() {
  const unread = useUnreadCount();
  const t = useT();
  const { push } = useNav();
  const actions = useActionSheet();
  const profile = useProfile();
  const shareMine = () => {
    const acc = currentAccount();
    if (!acc?.id) return actions.toast(t('community.needAccount'));
    Share.share({ message: t('profile.shareText', { name: profile.name, link: userLink(acc.id) }) }).catch(() => {});
  };
  return () =>
    actions.openActions({ title: profile.name, subtitle: profile.tag ? `#${profile.tag}` : undefined, thumb: profile.avatar, round: true }, [
      // History = the Museum: listening by day (Wrapped will be built on it later)
      // Notifications (08/12): first, with the unread count
      { label: unread > 0 ? `${t('noti.title')} (${unread > 99 ? '99+' : unread})` : t('noti.title'), icon: unread > 0 ? 'notifications' : 'notifications-outline', run: () => push({ type: 'notifications' }) },
      { label: t('lib.history'), icon: 'calendar-outline', run: () => push({ type: 'stats' }) },
      { label: t('tab.settings'), icon: 'settings-outline', run: () => requestTab('settings') },
      { label: t('import.title'), icon: 'add-circle-outline', run: () => push({ type: 'import' }) },
      { label: t('profile.myQr'), icon: 'qr-code-outline', run: () => void setTimeout(openMyQr, 250) },
      { label: t('profile.share'), icon: 'share-outline', run: () => void setTimeout(shareMine, 250) },
    ]);
}

export function TopCluster({ top, right = 16, onFilter, filtered, filterLabel }: { top: number; right?: number; onFilter: () => void; filtered: boolean; filterLabel: string }) {
  const t = useT();
  const profile = useProfile();
  const openAccount = useAccountMenu();
  const unread = useUnreadCount();
  React.useEffect(() => startNotificationWatch(), []);
  return (
    <View pointerEvents="box-none" style={[styles.wrap, { top, right }]}>
      <LibraryCornerPill
        avatar={profile.avatar}
        avatarColor={profile.avatarColor}
        initial={profile.name.slice(0, 1).toUpperCase()}
        filtered={filtered}
        onFilter={onFilter}
        onAvatar={openAccount}
        filterLabel={filterLabel}
        avatarLabel={t('lib.account')}
        dot={unread > 0}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  wrap: { position: 'absolute', zIndex: 20 },
});
