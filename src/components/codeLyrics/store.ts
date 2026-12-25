// "Code" lyrics: is the page open? It lies over whichever player is used (NowPlayingScreen draws it), so every player
// opens the same one. The choice between the player's own lyrics and this one is theme.player.lyricLook.
import { useCallback, useSyncExternalStore } from 'react';
import { log } from '../../data/applog';
import { useTheme } from '../../theme/ThemeProvider';

let open = false;
const subs = new Set<() => void>();
export function setCodeLyrics(on: boolean) {
  if (on === open) return;
  open = on;
  log('ui', `code lyrics ${on ? 'opened' : 'closed'} · src/components/codeLyrics/store.ts (setCodeLyrics)`);
  subs.forEach((f) => f());
}
export const useCodeLyricsOpen = () => useSyncExternalStore((f) => (subs.add(f), () => void subs.delete(f)), () => open);

export const useCodeChosen = () => useTheme().theme.player.lyricLook === 'code';
// For a player's lyrics button: opens the code page and answers true when that is the chosen look; answers false when
// the player should open its own lyrics
export function useCodeLyrics() {
  const on = useCodeChosen();
  return useCallback(() => {
    if (on) setCodeLyrics(true);
    return on;
  }, [on]);
}
