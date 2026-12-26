// The sound of the swipe Feed (26/12, Tyson): the card on top plays by itself, the music on the dock waits meanwhile and
// goes on when the Feed is left. Players of its own, like previewPlayer.ts, so the queue, the listening history and the
// lock screen know nothing of it.
//  - a card starts a third into the song (an intro says little about it); the next card's player is made ready behind it
//  - it only plays while the cards can be seen: Feed on screen, no page or player over it, the app in front
//  - pressing play on the dock takes the sound back: the cards stay silent until one is started by hand or the Feed is
//    opened again
//  - autoplay off: the dock plays on, and a card plays only when its button is pressed
import type { AudioPlayer } from 'expo-audio';
import type { Track } from '../data/mock';

export type FeedSound = { id: string | null; at: number; long: number; loading: boolean; playing: boolean; failed: boolean };
type Main = { playing: () => boolean; loading: () => boolean; pause: () => void; resume: () => void };
type Deps = {
  url: (id: string) => Promise<string>;
  make: (uri: string) => AudioPlayer;
  volume: () => number;
  autoplay: () => boolean;
  log: (m: string) => void;
  main: Main;
};
const START = 1 / 3;
const quiet: FeedSound = { id: null, at: 0, long: 0, loading: false, playing: false, failed: false };

type Deck = { id: string; p: AudioPlayer; ready: boolean; long: number; sub?: { remove: () => void } };

export function makeFeedAudio(d: Deps) {
  let sound = quiet;
  const subs = new Set<() => void>();
  const say = (s: Partial<FeedSound>) => {
    const n = { ...sound, ...s };
    if ((Object.keys(n) as (keyof FeedSound)[]).every((k) => n[k] === sound[k])) return;
    sound = n;
    subs.forEach((f) => f());
  };
  const gates: Record<string, boolean> = {};
  let open = false;
  let cur: Track | null = null;
  let next: Track | null = null;
  let now: Deck | null = null;
  let ahead: Deck | null = null;
  let run = 0; // one try to start a card; a newer one makes it stop
  let aheadRun = 0;
  let held = false; // the dock's music waits because of the Feed
  let yielded = false; // the user took the sound back for the dock
  let stopNewUntil = 0; // the dock's song was still loading when a card started: it is held the moment it begins
  let fade: ReturnType<typeof setInterval> | null = null;

  const drop = (k: Deck | null) => {
    if (!k) return;
    try {
      k.sub?.remove();
      k.p.pause();
      k.p.remove();
    } catch {}
  };
  // makes a player for a song and leaves it standing a third into it
  const build = async (id: string, alive: () => boolean): Promise<Deck | null> => {
    const uri = await d.url(id);
    if (!alive()) return null;
    const p = d.make(uri);
    p.volume = 0;
    const k: Deck = { id, p, ready: false, long: 0 };
    let asked = false;
    k.sub = p.addListener('playbackStatusUpdate', (s) => {
      if (s.isLoaded && s.duration > 0 && !asked) {
        asked = true;
        k.long = s.duration;
        p.seekTo(s.duration * START)
          .catch(() => {})
          .then(() => {
            k.ready = true;
            if (now === k) begin(k);
          });
      }
      if (now !== k || !k.ready) return;
      if (s.didJustFinish) {
        p.seekTo(k.long * START).catch(() => {});
        p.play();
      }
      say({ at: s.currentTime, long: k.long, playing: s.playing, loading: s.isBuffering && !s.playing });
    });
    return k;
  };
  const begin = (k: Deck) => {
    if (now !== k || !k.ready || paused) return;
    k.p.play();
    if (asked) d.log(`card ${k.id} sounds after ${Date.now() - asked} ms`);
    asked = 0;
    if (fade) clearInterval(fade);
    let step = 0;
    fade = setInterval(() => {
      step++;
      try {
        k.p.volume = d.volume() * Math.min(1, step / 8);
      } catch {}
      if (step >= 8 && fade) {
        clearInterval(fade);
        fade = null;
      }
    }, 40);
    say({ playing: true, loading: false, long: k.long, at: k.long * START });
  };
  let paused = false; // by hand, on the card
  let asked = 0; // when the card on top was asked to play; 0 once the log has it

  const hold = () => {
    if (d.main.playing()) {
      held = true;
      d.main.pause();
      d.log('the dock waits for the Feed');
    }
    if (d.main.loading()) stopNewUntil = Date.now() + 6000;
  };
  const release = (why: string) => {
    stopNewUntil = 0;
    if (!held) return;
    held = false;
    if (!d.main.playing()) d.main.resume();
    d.log(`the dock plays on (${why})`);
  };
  const stop = () => {
    run++;
    drop(now);
    now = null;
    paused = false;
    if (fade) clearInterval(fade);
    fade = null;
    say(quiet);
  };
  const dropAhead = () => {
    aheadRun++;
    drop(ahead);
    ahead = null;
  };
  const start = async (t: Track) => {
    const mine = ++run;
    asked = Date.now();
    drop(now);
    now = null;
    paused = false;
    hold();
    say({ ...quiet, id: t.id, loading: true });
    try {
      let k: Deck | null;
      if (ahead?.id === t.id) {
        k = ahead;
        ahead = null;
        aheadRun++;
      } else k = await build(t.id, () => mine === run);
      if (!k) return;
      if (mine !== run) return drop(k);
      now = k;
      begin(k);
      prepare();
    } catch (e) {
      if (mine !== run) return;
      d.log(`card ${t.id} does not play: ${String((e as Error)?.message ?? e).slice(0, 140)}`);
      say({ ...quiet, id: t.id, failed: true });
      prepare();
    }
  };
  // the card after this one, ready to sound the moment it comes up
  const prepare = () => {
    if (!open || !next || !d.autoplay() || yielded || ahead?.id === next.id || next.id === cur?.id) return;
    dropAhead();
    const mine = aheadRun;
    const id = next.id;
    build(id, () => mine === aheadRun)
      .then((k) => {
        if (!k) return;
        if (mine !== aheadRun) drop(k);
        else ahead = k;
      })
      .catch(() => {});
  };

  const look = () => {
    const was = open;
    open = !!gates.deck && !!gates.shown && !!gates.front;
    if (was === open) return;
    if (!open) {
      stop();
      dropAhead();
      release('Feed left');
      return;
    }
    yielded = false;
    if (cur && d.autoplay()) void start(cur);
  };
  return {
    get: () => sound,
    subscribe: (f: () => void) => (subs.add(f), () => void subs.delete(f)),
    // deck: the cards are there · shown: nothing lies over Home · front: the app is in front
    gate(k: 'deck' | 'shown' | 'front', v: boolean) {
      if (gates[k] === v) return;
      gates[k] = v;
      look();
    },
    cards(c: Track | null, n: Track | null) {
      const changed = c?.id !== cur?.id;
      cur = c;
      next = n;
      if (!open) return;
      if (!changed) return void (sound.playing && prepare());
      const auto = d.autoplay() && !yielded;
      if (c && auto) return void start(c);
      stop();
      if (!auto) release('autoplay is off');
    },
    toggle() {
      if (!cur || !open || (sound.loading && sound.id === cur.id && !now)) return;
      yielded = false;
      if (sound.id !== cur.id || sound.failed || !now) return void start(cur);
      if (paused || !now.p.playing) {
        paused = false;
        hold();
        begin2(now);
      } else {
        paused = true;
        now.p.pause();
        say({ playing: false, loading: false });
      }
    },
    // the line on the card was dragged: 0 … 1 of the song
    seek(to: number) {
      const k = now;
      if (!k?.ready || sound.id !== k.id) return;
      const at = Math.max(0, Math.min(k.long - 1, k.long * to));
      k.p.seekTo(at).catch(() => {});
      say({ at });
    },
    autoplayChanged() {
      if (!open) return;
      if (d.autoplay()) {
        yielded = false;
        if (cur && !now) void start(cur);
      } else {
        stop();
        dropAhead();
        release('autoplay is off');
      }
    },
    // the dock's player started: by the user, unless its song had been loading since before the card began
    mainStarted() {
      if (!open) return;
      if (Date.now() < stopNewUntil) {
        stopNewUntil = 0;
        held = true;
        d.main.pause();
        return;
      }
      if (sound.id === null && !held) return;
      held = false;
      yielded = true;
      stop();
      dropAhead();
      d.log('play was pressed on the dock: the cards are silent');
    },
  };
  // goes on where the card was paused, without the fade
  function begin2(k: Deck) {
    if (!k.ready) return;
    try {
      k.p.volume = d.volume();
    } catch {}
    k.p.play();
    say({ playing: true });
  }
}
export type FeedAudio = ReturnType<typeof makeFeedAudio>;
