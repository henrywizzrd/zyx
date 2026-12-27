// Where a song was paused, for the case "paused, left the app, pressed play, and the same song starts again from 0" (iOS,
// 28/11): it then goes back to that second. PlayerProvider feeds every status of the player through here. No React
// (scripts/test/paused-spot.test.js).
//
// 27/12 (reports on TikTok, logs of v1.5.0): a song began 25 or 41 seconds in. On Android the OLD song reports its stop
// just after a new one was handed to the player, and that stop was kept as a pause of the new one. The time guard (2.5 s
// from the tap) let it through when the link took longer than that, and the length guard when the same song was tapped
// again. Now a stop only counts once the player has moved on to the new song (`over`).
// ---- pure
export type Spot = { qid: string | null; t: number; dur: number };
export type Memo = { spot: Spot | null; over: boolean }; // over: the player really is at the song the app chose
export type Status = { playing: boolean; isLoaded: boolean; currentTime: number; duration: number };
export type Around = { qid: string | null; loading: boolean; sinceLoad: number }; // sinceLoad: ms since the song was chosen

export const fresh = (): Memo => ({ spot: null, over: false }); // another song was chosen

// back: the second to go back to, or null
export function follow(m: Memo, prev: { playing: boolean } | null, s: Status, a: Around): { memo: Memo; back: number | null } {
  // not loaded, no length yet, or near its start: that is the new song, the old one was in the middle of itself
  const over = m.over || (!a.loading && (!s.isLoaded || !(s.duration > 0) || s.currentTime < 1));
  if (prev?.playing && !s.playing && s.isLoaded && over && !a.loading && a.sinceLoad > 2500 && s.currentTime > 3 && !(s.duration > 0 && s.currentTime >= s.duration - 2)) {
    return { memo: { over, spot: { qid: a.qid, t: s.currentTime, dur: s.duration } }, back: null };
  }
  if (prev && !prev.playing && s.playing) {
    const p = m.spot;
    const back = p && p.qid === a.qid && s.currentTime < 1 && !a.loading && Math.abs(s.duration - p.dur) < 1.5 ? p.t : null;
    return { memo: { over, spot: null }, back };
  }
  return { memo: over === m.over ? m : { ...m, over }, back: null };
}
// ---- end
