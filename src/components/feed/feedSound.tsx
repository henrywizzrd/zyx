// Joins the swipe Feed's sound (music/feedAudio.ts) to the app: the main player, the dock tab, the pages and the player
// over Home. Mounted once, outside the screens, because a hidden tab is frozen and would never say that it was left.
import React, { useEffect, useSyncExternalStore } from 'react';
import { AppState } from 'react-native';
import { log } from '../../data/applog';
import { feedPrefs, useFeedPrefs } from '../../data/feedSwipe';
import { useActiveRoom } from '../../data/rooms';
import { makeFeedAudio } from '../../music/feedAudio';
import { audio, musicSupported } from '../../music/lazy';
import { useNavStack } from '../../nav/Nav';
import { onTabShown } from '../../nav/homeEvents';
import { resolveUrl, usePlayerPick } from '../../player/PlayerProvider';

const main = { playing: false, loading: false, pause: () => {}, resume: () => {} };
export const feedAudio = makeFeedAudio({
  url: (id) => resolveUrl(id),
  make: (uri) => (require('expo-audio') as typeof import('expo-audio')).createAudioPlayer({ uri }, { updateInterval: 500 }),
  volume: () => audio().getUserVolume(),
  autoplay: () => musicSupported && feedPrefs().autoplay,
  log: (m) => log('music', `Feed: ${m} · src/music/feedAudio.ts`),
  // asked of the player itself: the state above comes up to half a second late
  main: { playing: () => { try { return audio().getPlayer().playing; } catch { return main.playing; } }, loading: () => main.loading, pause: () => main.pause(), resume: () => main.resume() },
});
export const useFeedSound = () => useSyncExternalStore(feedAudio.subscribe, feedAudio.get);

let tab = 'home';
let stack = 0;
let room = false;
const shown = () => feedAudio.gate('shown', tab === 'home' && stack === 0 && !room); // in a live room everybody hears the room
onTabShown((t) => {
  tab = t;
  shown();
});
feedAudio.gate('front', AppState.currentState !== 'background');
AppState.addEventListener('change', (s) => {
  if (s !== 'inactive') feedAudio.gate('front', s === 'active');
});

export function FeedSoundGate() {
  const { isPlaying, loading, pause, togglePlay } = usePlayerPick('isPlaying', 'loading', 'pause', 'togglePlay');
  main.playing = isPlaying;
  main.loading = loading;
  main.pause = pause;
  main.resume = togglePlay;
  useEffect(() => {
    if (isPlaying) feedAudio.mainStarted();
  }, [isPlaying]);
  const pages = useNavStack().length;
  const live = !!useActiveRoom();
  useEffect(() => {
    stack = pages;
    room = live;
    shown();
  }, [pages, live]);
  const { autoplay } = useFeedPrefs();
  useEffect(() => feedAudio.autoplayChanged(), [autoplay]);
  return null;
}
