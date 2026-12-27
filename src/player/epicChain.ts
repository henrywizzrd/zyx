// Epic (27/12, Tyson: "as if in a cinema, the band around me and the singer on her own, loud in the whole hall"). Headphones.
// His trial clips took the singer out of the song first. A phone cannot do that while it plays, so this is the light
// version: it works on where things sit in the stereo picture (the middle is mostly the singer, the sides the band).
//
//   middle, above 150 Hz ── a little clearer ───────────────────────────────→ in front, dry
//   sides ─┬─ louder ───────────────────────────────────────────────────────→ far left and right
//          ├─ 13 and 19 ms later, duller, the other way round ──────────────→ behind
//          └─ + a little of the middle → 40 ms → a big hall, no bass ───────→ all around
//          (Cinema also throws the singer's words back from wall to wall: "symphonyyyy", 27/12)
//   below 150 Hz ─┬─ louder ────────────────────────────────────────────────→ in the middle
//                 └─ overtones of the bass, so small earphones have it too ─→ in the middle
type Api = typeof import('react-native-audio-api');
type Ctx = InstanceType<Api['AudioContext']>;
type Buf = InstanceType<Api['AudioBuffer']>;
type Node = ReturnType<Ctx['createGain']>;
export type EpicSize = 'cinema' | 'epic';
export interface Dose { out: number; voice: number; side: number; behind: number; hall: number; send: number; sec: number; low: number; bite: number; echo?: { gap: number; times: number; fall: number; amp: number } }
export type EchoTimes = 8 | 9 | 10;
export const ECHO_TIMES: EchoTimes[] = [8, 9, 10];
const GRAND: Dose = { out: 0.54, voice: 1.2, side: 1.85, behind: 0.7, hall: 0.8, send: 0.4, sec: 4, low: 1.2, bite: 0.28 };
// Cinema: how often the walls throw a word back, and with it how long it rings (27/12, his pick: the listener chooses)
const CINEMA: Record<EchoTimes, Dose> = {
  8: { out: 0.51, voice: 1.0, side: 1.55, behind: 0.5, hall: 1.15, send: 0.62, sec: 4.6, low: 0.98, bite: 0.16, echo: { gap: 0.27, times: 8, fall: 0.8, amp: 0.62 } },
  9: { out: 0.38, voice: 1.0, side: 1.55, behind: 0.5, hall: 1.6, send: 0.78, sec: 5.4, low: 0.98, bite: 0.16, echo: { gap: 0.31, times: 9, fall: 0.855, amp: 0.78 } },
  10: { out: 0.31, voice: 1.0, side: 1.55, behind: 0.5, hall: 2, send: 0.9, sec: 6, low: 0.98, bite: 0.16, echo: { gap: 0.35, times: 10, fall: 0.89, amp: 0.9 } },
};
export const epicDose = (size: EpicSize, echoes: EchoTimes): Dose => (size === 'epic' ? GRAND : CINEMA[echoes]);

// hall: makes the tail of a room (it takes a moment; until then the song plays without it). gone: this chain was stopped
export function epicChain(c: Ctx, inp: Node, out: Node, keep: <T extends { disconnect: () => void }>(n: T) => T, d: Dose, hall: (sec: number) => Promise<Buf | null>, gone: () => boolean) {
  const g = (v: number) => {
    const n = keep(c.createGain());
    n.gain.value = v;
    return n;
  };
  const bq = (type: 'lowpass' | 'highpass' | 'peaking' | 'highshelf', f: number, q = 0.7071, db = 0) => {
    const n = keep(c.createBiquadFilter());
    n.type = type;
    n.frequency.value = f;
    n.Q.value = q;
    n.gain.value = db;
    return n;
  };
  const wait = (sec: number) => {
    const n = keep(c.createDelay(Math.max(0.2, sec + 0.05)));
    n.delayTime.value = sec;
    return n;
  };
  const split = keep(c.createChannelSplitter(2));
  const lM = g(0.5);
  const rM = g(0.5);
  const lS = g(0.5);
  const rS = g(-0.5);
  const mid = g(1);
  const side = g(1);
  inp.connect(split);
  split.connect(lM, 0);
  split.connect(lS, 0);
  split.connect(rM, 1);
  split.connect(rS, 1);
  lM.connect(mid);
  rM.connect(mid);
  lS.connect(side);
  rS.connect(side);

  const merge = keep(c.createChannelMerger(2));
  const total = g(d.out); // about as loud as the song itself (measured)
  const air = bq('highshelf', 4500, 0.7071, 3); // the hall takes brightness away, this gives it back
  merge.connect(air);
  air.connect(total);
  total.connect(out);
  const both = (n: Node) => {
    n.connect(merge, 0, 0);
    n.connect(merge, 0, 1);
  };
  const XO = 150;
  // in front
  const h1 = bq('highpass', XO);
  const h2 = bq('highpass', XO);
  const clear = bq('peaking', 3000, 0.8, 2);
  const voice = g(d.voice);
  mid.connect(h1);
  h1.connect(h2);
  h2.connect(clear);
  clear.connect(voice);
  both(voice);
  // the bass
  const l1 = bq('lowpass', XO);
  const l2 = bq('lowpass', XO);
  const low = g(d.low);
  mid.connect(l1);
  l1.connect(l2);
  l2.connect(low);
  both(low);
  const drive = g(2.2);
  const shaper = keep(c.createWaveShaper());
  const curve = new Float32Array(1025);
  for (let i = 0; i < 1025; i++) {
    const x = (i / 512 - 1) * 1.6;
    curve[i] = Math.tanh(x + 0.35 * x * x) * 0.6;
  }
  shaper.curve = curve;
  const b1 = bq('highpass', 90);
  const b2 = bq('lowpass', 420);
  const bite = g(d.bite);
  l2.connect(drive);
  drive.connect(shaper);
  shaper.connect(b1);
  b1.connect(b2);
  b2.connect(bite);
  both(bite);
  // left and right: what is only on one side goes further out on that side
  const thin = bq('highpass', 120);
  const wide = g(d.side);
  const wideNeg = g(-d.side);
  side.connect(thin);
  thin.connect(wide);
  thin.connect(wideNeg);
  wide.connect(merge, 0, 0);
  wideNeg.connect(merge, 0, 1);
  // behind: later, duller, and not at the same moment in both ears
  const dull = bq('lowpass', 4200);
  const bL = wait(0.013);
  const bR = wait(0.019);
  const backL = g(d.behind);
  const backR = g(d.behind);
  thin.connect(dull);
  dull.connect(bL);
  dull.connect(bR);
  bL.connect(backL);
  bR.connect(backR);
  backL.connect(merge, 0, 1);
  backR.connect(merge, 0, 0);
  // the hall
  const send = keep(c.createChannelMerger(2));
  const vSend = g(d.send);
  h2.connect(vSend);
  wide.connect(send, 0, 0);
  wideNeg.connect(send, 0, 1);
  vSend.connect(send, 0, 0);
  vSend.connect(send, 0, 1);
  const pre = wait(0.04);
  send.connect(pre);
  // wall to wall: each echo is later, softer and duller than the one before, now left, now right. A row of delays, one
  // after the other, and not a loop: it cannot build up
  if (d.echo) {
    let from: Node = h2 as unknown as Node;
    for (let k = 0; k < d.echo.times; k++) {
      const far = wait(d.echo.gap * (k % 2 ? 0.93 : 1.06)); // not quite even, as in a real room
      const wall = bq('lowpass', 5200);
      const near = g(d.echo.amp * Math.pow(d.echo.fall, k));
      const other = g(d.echo.amp * Math.pow(d.echo.fall, k) * 0.35);
      from.connect(far);
      far.connect(wall);
      wall.connect(near);
      wall.connect(other);
      near.connect(merge, 0, k % 2);
      other.connect(merge, 0, 1 - (k % 2));
      near.connect(send, 0, k % 2); // the hall hears them too, that joins them into one long "yyyy"
      from = wall as unknown as Node;
    }
  }
  hall(d.sec).then((buf) => {
    if (!buf || gone()) return;
    const room = keep(c.createConvolver());
    room.buffer = buf;
    const noBass = bq('highpass', 200);
    const soft = bq('lowpass', 6800);
    const wet = g(0);
    pre.connect(room);
    room.connect(noBass);
    noBass.connect(soft);
    soft.connect(wet);
    wet.connect(total);
    const t = c.currentTime;
    wet.gain.setValueAtTime(0, t);
    wet.gain.linearRampToValueAtTime(d.hall, t + 0.6);
  });
}
