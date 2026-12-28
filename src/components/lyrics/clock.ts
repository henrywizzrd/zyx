// The song's clock for the lyric tools (28/12): a time that runs on the UI thread at every frame (the time line under a
// finger must not wait for React), and the same time for taps in JavaScript. The player reports its time only now and
// then; between reports the clock runs by itself and is pulled gently towards them. While a tool is open the song does not
// move on to the next one: it stops just before its end.
import { useCallback, useEffect, useMemo, useRef } from 'react';
import { useFrameCallback, useSharedValue } from 'react-native-reanimated';
import type { Track } from '../../data/mock';
import { musicSupported } from '../../music/lazy';
import { getLiveRate } from '../../player/fxEngine';
import { playClock, usePlayerPick } from '../../player/PlayerProvider';

const heard = () => playClock.t + (playClock.playing && playClock.at ? ((Date.now() - playClock.at) / 1000) * getLiveRate() : 0);

export function useSongClock(track: Track) {
  const { track: on, isPlaying, duration: d, seekTo, togglePlay, pause, playTrack, repeat } = usePlayerPick('track', 'isPlaying', 'duration', 'seekTo', 'togglePlay', 'pause', 'playTrack', 'repeat');
  const same = on.id === track.id;
  const playing = same && isPlaying;
  const known = useRef(track.duration || 0);
  if (same && d > 0) known.current = d;
  const duration = known.current;
  const start = useMemo(() => (same ? heard() : 0), []); // eslint-disable-line react-hooks/exhaustive-deps
  const pos = useSharedValue(start);
  const held = useSharedValue(false); // a finger moves the time line
  const base = useSharedValue({ t: start, at: 0, rate: 1 });
  const rest = useRef(start); // where the song stands while it does not play
  const jump = useRef({ t: start, at: 0 }); // the last seek: the player still reports the old time for a moment
  const run = useRef(playing);
  run.current = playing;

  const now = useCallback(() => {
    if (held.get()) return pos.get(); // under a finger, or still rolling after it
    if (!run.current) return rest.current;
    const j = jump.current;
    const since = Date.now() - j.at;
    return since < 700 ? j.t + (since / 1000) * getLiveRate() : heard();
  }, [held, pos]);
  const seek = useCallback(
    (s: number) => {
      const t = Math.max(0, Math.min(known.current ? known.current - 0.6 : s, s));
      rest.current = t;
      held.set(false);
      jump.current = { t, at: Date.now() };
      base.set({ t, at: Date.now(), rate: getLiveRate() });
      pos.set(t);
      if (same) seekTo(t);
    },
    [same, seekTo, base, pos, held]
  );
  const toggle = useCallback(() => {
    if (!same) return playTrack(track); // another song came on meanwhile
    if (held.get()) seek(pos.get()); // pressed while the time line still rolls
    if (!run.current && known.current && rest.current >= known.current - 0.7) seek(0);
    togglePlay();
  }, [same, playTrack, track, togglePlay, seek, held, pos]);
  const play = useCallback((want: boolean) => {
    if (want !== run.current) (want ? toggle : pause)();
  }, [toggle, pause]);

  useEffect(() => {
    if (!musicSupported) return;
    const audio = () => (require('../../music/audioPlayer') as typeof import('../../music/audioPlayer'));
    try {
      audio().setLoopOne(true);
    } catch {}
    return () => {
      try {
        audio().setLoopOne(repeat === 'one');
      } catch {}
    };
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    if (!playing) {
      // stopped: stay where it was heard last
      if (same && Date.now() - jump.current.at > 700) rest.current = heard();
      const t = rest.current;
      if (!held.get()) pos.set(t);
      return;
    }
    const copy = () => {
      const t = now();
      base.set({ t, at: Date.now(), rate: getLiveRate() });
      if (known.current > 3 && t > known.current - 0.65) {
        rest.current = known.current - 0.65;
        pause();
      }
    };
    copy();
    const id = setInterval(copy, 200);
    return () => clearInterval(id);
  }, [playing, same]); // eslint-disable-line react-hooks/exhaustive-deps

  const frame = useFrameCallback((info) => {
    'worklet';
    if (held.get()) return;
    const b = base.get();
    if (!b.at) return;
    const real = b.t + ((Date.now() - b.at) / 1000) * b.rate;
    const t = pos.get() + (Math.min(60, info.timeSincePreviousFrame ?? 16) / 1000) * b.rate;
    const err = real - t;
    pos.set(Math.abs(err) > 0.35 ? real : t + err * 0.1);
  }, false);
  useEffect(() => frame.setActive(playing), [playing, frame]);

  return { pos, held, duration, playing, now, seek, toggle, play };
}
export type SongClock = ReturnType<typeof useSongClock>;
