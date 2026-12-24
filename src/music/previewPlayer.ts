// Listening to a song before adding it (the find popup of an import): a player of its own, so the queue, the history and
// the lock screen know nothing of it. What was playing is paused by the caller and goes on after.
import type { AudioPlayer } from 'expo-audio';
import { log } from '../data/applog';
import { getUserVolume } from './audioPlayer';

let p: AudioPlayer | null = null;
let run = 0;

export type PreviewState = { at: number; loading: boolean; playing: boolean; ended: boolean };

export function stopPreview() {
  run++;
  const old = p;
  p = null;
  if (!old) return;
  try {
    old.pause();
    old.remove();
  } catch {}
}
export async function playPreview(id: string, url: (id: string) => Promise<string>, onState: (s: PreviewState) => void): Promise<boolean> {
  stopPreview();
  const mine = run;
  onState({ at: 0, loading: true, playing: false, ended: false });
  try {
    const uri = await url(id);
    if (mine !== run) return true;
    const { createAudioPlayer } = require('expo-audio') as typeof import('expo-audio');
    const n = createAudioPlayer({ uri }, { updateInterval: 500 });
    p = n;
    n.volume = getUserVolume();
    n.addListener('playbackStatusUpdate', (s) => {
      if (mine === run) onState({ at: s.currentTime, loading: !s.isLoaded, playing: s.playing, ended: s.didJustFinish });
    });
    n.play();
    return true;
  } catch (e) {
    log('error', `preview ${id} did not play: ${String((e as Error)?.message ?? e).slice(0, 160)} · src/music/previewPlayer.ts (playPreview)`);
    if (mine !== run) return true; // another one was asked for meanwhile
    stopPreview();
    return false;
  }
}
export function togglePreview(): boolean {
  if (!p) return false;
  if (p.playing) p.pause();
  else p.play();
  return true;
}
