// Is the singer of this song a woman or a man? (26/12, Tyson's Voice key in Audio mode)
// Measured from the pitch the voice sings at: short pieces from all over the song, only the part that is the same in both
// ears (that is where a mix puts the singer), and only the pieces that clearly hold one pitch. A high tenor, a low alto,
// a duet or rap can fool it, so the answer is a hint: Voice always lets the user change the sound anyway.
export type Register = 'male' | 'female';
export interface Heard { who: Register | null; hz: number; line: number[] } // line: pitches in the order of the song, 0 = none

export interface Pcm {
  sampleRate: number;
  length: number;
  numberOfChannels: number;
  copyFromChannel(to: Float32Array<ArrayBuffer>, channel: number, from?: number): void;
}

const PIECES = 120;
const LOW = 80;
const HIGH = 560;
// between these two the voice could be either
const MAN_UP_TO = 175;
const WOMAN_FROM = 195;

const rest = () => new Promise<void>((r) => setTimeout(r, 0));

export async function hearRegister(song: Pcm, stopped: () => boolean = () => false): Promise<Heard> {
  const D = Math.max(1, Math.round(song.sampleRate / 11025)); // a quarter of the samples is enough for a pitch
  const rate = song.sampleRate / D;
  const W = Math.round(rate * 0.045);
  const kMin = Math.floor(rate / HIGH);
  const kMax = Math.ceil(rate / LOW);
  const need = (W + kMax) * D;
  const stereo = song.numberOfChannels > 1;
  const L = new Float32Array(need);
  const R = new Float32Array(need);
  const x = new Float32Array(W + kMax);
  const c = new Float32Array(kMax + 1);
  const line: number[] = [];
  const from = song.length * 0.08;
  const span = song.length * 0.84 - need;
  for (let p = 0; p < PIECES && span > 0; p++) {
    if (p % 8 === 7) await rest(); // never hold up a scroll or a tap
    if (stopped()) return { who: null, hz: 0, line };
    const at = Math.floor(from + (span * p) / PIECES);
    song.copyFromChannel(L, 0, at);
    if (stereo) song.copyFromChannel(R, 1, at);
    let mid = 0;
    let side = 0;
    let low = 0; // takes the bass out: a slow average is subtracted
    for (let i = 0; i < x.length; i++) {
      let s = 0;
      let d = 0;
      for (let j = 0; j < D; j++) {
        const a = L[i * D + j];
        const b = stereo ? R[i * D + j] : a;
        s += a + b;
        d += a - b;
      }
      s /= 2 * D;
      d /= 2 * D;
      low += (s - low) * 0.075;
      x[i] = s - low;
      mid += x[i] * x[i];
      side += d * d;
    }
    mid /= x.length;
    side /= x.length;
    if (mid < 2e-5 || side > mid * 1.2) {
      line.push(0);
      continue;
    }
    // how well the piece matches itself a moment later, for every pitch between LOW and HIGH
    let e0 = 0;
    for (let i = 0; i < W; i++) e0 += x[i] * x[i];
    let ek = 0;
    for (let i = kMin; i < kMin + W; i++) ek += x[i] * x[i];
    let best = 0;
    for (let k = kMin; k <= kMax; k++) {
      let s = 0;
      for (let i = 0; i < W; i++) s += x[i] * x[i + k];
      c[k] = s / Math.sqrt(e0 * ek + 1e-12);
      if (c[k] > best) best = c[k];
      if (k + W < x.length) ek += x[k + W] * x[k + W] - x[k] * x[k];
    }
    let f = 0;
    if (best > 0.72) {
      // the shortest repeat that is nearly as good: a longer one is the same note an octave down
      for (let k = kMin + 1; k < kMax; k++) {
        if (c[k] >= best * 0.9 && c[k] >= c[k - 1] && c[k] >= c[k + 1]) {
          f = rate / k;
          break;
        }
      }
    }
    line.push(f);
  }
  const sung = line.filter((f) => f > 0).sort((a, b) => a - b);
  if (sung.length < 10) return { who: null, hz: 0, line };
  const hz = sung[Math.floor(sung.length / 2)];
  return { who: hz <= MAN_UP_TO ? 'male' : hz >= WOMAN_FROM ? 'female' : null, hz, line };
}
