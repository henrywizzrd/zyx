// What the pictures in sceneShaders.ts are told each frame, worked out from the song's time. No React and no Skia here
// (scripts/test/code-scene.test.js).
// ---- pure
export type SceneAt = { t: number; len: number; now: number; cols: number; rows: number; line: number; ax: number; still: boolean };

// one wave every seven seconds or so, always a whole number of them: the last one has crashed and run off when singing starts
export function waves(len: number): number {
  'worklet';
  return Math.max(1, Math.round(len / 7.2));
}
const hitAt = (P: number) => {
  'worklet';
  return Math.max(0.45, Math.min(0.76, 1 - 2.7 / P));
};
const ease = (x: number) => {
  'worklet';
  const c = Math.max(0, Math.min(1, x));
  return c * c * (3 - 2 * c);
};
const rnd = (a: number, b: number) => {
  'worklet';
  const v = Math.sin(a * 127.1 + b * 311.7) * 43758.5453;
  return v - Math.floor(v);
};
// fades in as the pause begins and out before the next line
export function fade(t: number, len: number): number {
  'worklet';
  return Math.min(1, 2 * ease(t / 0.7) * ease((len - t) / 0.7));
}
// seconds since the lip hit the water, negative before
export function sinceHit(t: number, len: number): number {
  'worklet';
  const n = waves(len), P = len / n, k = Math.max(0, Math.min(n - 1, Math.floor(t / P)));
  return t - k * P - hitAt(P) * P;
}
// how far the ground jumps at the crash, in the page's own units
export function shake(t: number, len: number): number {
  'worklet';
  const a = sinceHit(t, len);
  return t < 0 || t > len || a < 0 || a > 0.7 ? 0 : Math.exp(-a * 4.6) * Math.sin(a * 50) * 15;
}
export function flash(t: number, len: number): number {
  'worklet';
  const a = sinceHit(t, len);
  return t < 0 || t > len || a < 0 || a > 0.22 ? 0 : (1 - a / 0.22) * 0.2;
}

export function waveUniforms(o: SceneAt): number[] {
  'worklet';
  const n = waves(o.len), P = o.len / n, H = hitAt(P);
  const k = Math.max(0, Math.min(n - 1, Math.floor(o.t / P)));
  const f = Math.max(0, o.t / P - k), S = o.now, hit = f * P - H * P;
  const up = ease(f / (H * 0.62)), curl = ease((f - H * 0.46) / (H * 0.54)), gone = ease(hit / 0.62);
  const K = (0.26 + 0.66 * up) * (1 - gone);
  const calm = k === n - 1 ? 1 - ease(hit - 1.1) : 1, start = k ? 1 : ease(o.t / 0.8);
  const lvl = (0.085 + 0.02 * Math.sin(S * 1.1)) * start * calm;
  const vis = o.ax * 0.8, R = 0.285 * K;
  const bx = -vis - 0.62 + (vis + 0.55) * (1 - Math.pow(1 - Math.min(1, f / H), 1.55)) + Math.max(0, hit) * 0.1;
  const by = lvl + K * (0.62 - 0.305 * Math.pow(curl, 6));
  const a0 = Math.PI * 0.62;
  return [o.cols, o.rows, S, fade(o.t, o.len), o.line, hit, K, curl, up, gone, bx, by, R, a0, a0 - curl * Math.PI, lvl, calm, start, o.ax];
}

export function galaxyUniforms(o: SceneAt): number[] {
  'worklet';
  const S = o.now, rot = (S * 0.2) % (Math.PI * 2), flat = Math.cos(0.9 + 0.13 * Math.sin(S * 0.13)), lean = -0.45 + 0.09 * Math.sin(S * 0.09);
  const c = Math.cos(lean), s = Math.sin(lean);
  const free = o.rows - o.line, cy = o.line + free * 0.5, sz = Math.min(o.cols * 7.3 * 0.58, free * 10.4 * 0.8);
  // a star in an arm flares up every few seconds
  const kn = Math.floor(S / 3.4), an = S - kn * 3.4, r = 0.35 + rnd(kn, 91) * 0.45;
  const th = (rnd(kn, 92) < 0.5 ? 0 : Math.PI) - Math.log(r / 0.09) * 2.15 + rot, x = r * Math.cos(th), y = r * Math.sin(th) * flat;
  const light = o.t < 2.4 ? 0 : an < 0.18 ? an / 0.18 : Math.max(0, 1 - (an - 0.18) / 1.1);
  const kc = Math.floor((S + 2) / 5.3), ac = S + 2 - kc * 5.3;
  return [
    o.cols, o.rows, S, fade(o.t, o.len), o.line, o.t, c, s, flat, rot, o.still ? 0 : Math.pow(Math.abs(Math.sin(S * 2.1)), 4),
    o.cols / 2 + ((x * c - y * s) * sz) / 7.3, cy + ((x * s + y * c) * sz) / 10.4, light,
    o.cols * (0.15 + 0.8 * rnd(kc, 95)), o.line + free * 0.05 + rnd(kc, 96) * free * 0.25, rnd(kc, 97) < 0.5 ? -1 : 1, ac < 0.85 && !o.still ? Math.max(0.001, ac) : 0,
  ];
}
// ---- end
