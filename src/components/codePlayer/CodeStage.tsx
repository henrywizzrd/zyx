// The Code player, the picture: the song as a source file typed in time, a camera that follows the letters, and the curved
// glass over it (crt.ts). Approved mock 25/12: "ZYX lyric gõ code".
//
// Cost: every row is drawn once into a picture on the JS side (row images, below), a few rows ahead of the singing. A
// frame only moves those pictures, so no letter is shaped or blurred while the camera moves. The clock, the camera and
// the typing run on the UI thread; React draws again only when a new row starts.
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { PixelRatio, Platform, StyleSheet } from 'react-native';
import { BlurMask, BlurStyle, Canvas, Group, Image as SkImage, LinearGradient, Paint, Rect, RuntimeShader, Skia, vec, type SkImage as Img, type SkTypefaceFontProvider } from '@shopify/react-native-skia';
import { useDerivedValue, useFrameCallback, useReducedMotion, useSharedValue, withTiming, type SharedValue } from 'react-native-reanimated';
import { scheduleOnRN } from 'react-native-worklets';
import { log } from '../../data/applog';
import { getLiveRate } from '../../player/fxEngine';
import { playClock } from '../../player/PlayerProvider';
import { crtShader, SPREAD } from './crt';
import { EVERY, LIFE, SLOTS } from './notes';
import { type CodeRow, type Token } from './write';

export const CODE_FONT = 'ZyxCode';
const SIZE = 26; // letters, in the page's own units
const CELL = SIZE * 0.6; // one letter's width in this font
const H = 44; // a row
const GUTTER = 72; // left of the code: the row numbers
const PADX = 16, PADY = 14; // room round a row's picture for its glow
const BEHIND = 12, AHEAD = 6; // rows kept as pictures round the one being typed
const RES = Math.min(PixelRatio.get(), Platform.OS === 'android' ? 2.6 : 3); // pixels per unit in the pictures
const CURSOR = ['#FFD84A', '#FF9C8A', '#F4F7FF', '#7CF5B4', '#8FD3FF'];
const RAD = Math.PI / 180;

type RowImage = { plain: Img; glow: Img; w: number; code: number; xs: number[] }; // code: where the code starts in the picture, xs: where each letter ends
type Data = { t: number[]; d: number[]; lv: number[]; w: number[]; stay: boolean[]; card: boolean; top: number[] }; // stay: the camera rests on this row, card: a song without lyrics
type Clock = { t: number; at: number; playing: boolean; rate: number };

function drawTokens(fonts: SkTypefaceFontProvider, tokens: Token[], size: number, glow: boolean) {
  const b = Skia.ParagraphBuilder.Make({ textStyle: { fontFamilies: [CODE_FONT], fontSize: size } }, fonts);
  for (const [s, c] of tokens) {
    const color = Skia.Color(c);
    b.pushStyle({ color, fontFamilies: [CODE_FONT], fontSize: size, ...(glow ? { shadows: [{ color, offset: { x: 0, y: 0 }, blurRadius: 9 }] } : null) });
    b.addText(s);
    b.pop();
  }
  const p = b.build();
  p.layout(100000);
  return p;
}
function picture(w: number, h: number, paint: (c: ReturnType<NonNullable<ReturnType<typeof Skia.Surface.Make>>['getCanvas']>) => void): Img | null {
  const s = Skia.Surface.Make(Math.ceil(w * RES), Math.ceil(h * RES));
  if (!s) return null;
  const c = s.getCanvas();
  c.scale(RES, RES);
  paint(c);
  s.flush();
  const img = s.makeImageSnapshot();
  s.dispose();
  return img;
}
// one note with its glow, twice as large as it is shown at its smallest so it stays sharp close up
const NOTE = 64;
function noteImage(shape: string[], color: string): Img | null {
  const paths = shape.map((d) => Skia.Path.MakeFromSVGString(d)).filter((p) => !!p);
  return picture(NOTE * 1.6, NOTE * 1.6, (c) => {
    c.scale(1.6, 1.6);
    c.translate(NOTE / 2, NOTE / 2);
    const paint = Skia.Paint();
    paint.setAntiAlias(true);
    paint.setColor(Skia.Color(color));
    const glow = paint.copy();
    glow.setAlphaf(0.55);
    glow.setMaskFilter(Skia.MaskFilter.MakeBlur(BlurStyle.Normal, 5, true));
    paths.forEach((p) => c.drawPath(p, glow));
    paths.forEach((p) => c.drawPath(p, paint));
  });
}
function rowImage(fonts: SkTypefaceFontProvider, row: CodeRow, i: number): RowImage | null {
  const p = drawTokens(fonts, row.tokens, SIZE, false);
  const g = drawTokens(fonts, row.tokens, SIZE, true);
  // where each letter ends, from the drawn text itself: scripts this font does not have come from the phone's own fonts
  const xs = [0];
  let at = 0;
  for (const ch of Array.from(row.tokens.map((x) => x[0]).join(''))) {
    const r = p.getRectsForRange(at, at + ch.length);
    at += ch.length;
    xs.push(Math.max(xs[xs.length - 1], ...r.map((q) => q.x + q.width)));
  }
  const w = Math.max(CELL, xs[xs.length - 1]);
  const y = PADY + (H - p.getHeight()) / 2;
  const no = drawTokens(fonts, [[String(i + 1), '#565C70']], 17, false);
  const code = GUTTER + row.lv * 2 * CELL; // the numbers stand in one column, however deep the row is
  const full = code + w + PADX;
  const plain = picture(full, H + PADY * 2, (c) => {
    no.paint(c, GUTTER - 26 - no.getLongestLine(), PADY + (H - no.getHeight()) / 2);
    p.paint(c, code, y);
  });
  const glow = picture(full, H + PADY * 2, (c) => g.paint(c, code, y));
  return plain && glow ? { plain, glow, w: full, code, xs } : null;
}

export type Area = { x: SharedValue<number>; y: SharedValue<number>; w: SharedValue<number>; h: SharedValue<number> };
export function CodeStage({ rows, fonts, active, width, height, area, accent, onRow }: {
  rows: CodeRow[]; fonts: SkTypefaceFontProvider; active: boolean; width: number; height: number; area: Area;
  accent: SharedValue<string>; // the cursor's colour, for the tab and the time bar in the terminal
  onRow: (i: number) => void; // the row being typed
}) {
  const reduced = useReducedMotion();
  const data = useMemo<Data>(() => ({
    t: rows.map((r) => r.t), d: rows.map((r) => r.d), lv: rows.map((r) => r.lv), w: rows.map((r) => r.w), stay: rows.map((r) => r.sung || !!r.fly), card: !rows.some((r) => r.sung), top: rows.map((r) => r.top),
  }), [rows]);
  const d = useSharedValue<Data>(data);
  const xs = useSharedValue<Record<number, number[]>>({});
  const clock = useSharedValue<Clock>({ t: 0, at: 0, playing: false, rate: 1 });
  const time = useSharedValue(0);
  const cur = useSharedValue(-1);
  const cam = useSharedValue<number[]>([0, 0, 1, 0, 0]); // x, y, zoom, roll and turn in degrees
  const vel = useSharedValue<number[]>([0, 0, 0, 0, 0]);
  const head = useSharedValue<number[]>([0, 0, 1]); // the cursor: x, y, how bright
  const [k, setK] = useState(0);
  const slow = useSharedValue<number[]>([0, 0]); // frames, and those later than 25 ms

  useEffect(() => {
    d.value = data;
    cur.value = -1; // another song: the camera starts on it, it does not fly there
  }, [data, d, cur]);
  useEffect(() => {
    if (!active) return;
    const copy = () => (clock.value = { t: playClock.t, at: playClock.at, playing: playClock.playing, rate: getLiveRate() });
    copy();
    const id = setInterval(copy, 200);
    return () => clearInterval(id);
  }, [active, clock]);

  const frame = useFrameCallback((info) => {
    'worklet';
    const D = d.value;
    const n = D.t.length;
    if (!n) return;
    const ms = info.timeSincePreviousFrame ?? 16;
    slow.value = [slow.value[0] + 1, slow.value[1] + (ms > 25 ? 1 : 0)];
    const dt = Math.min(0.05, ms / 1000);
    const b = clock.value;
    const real = b.at ? b.t + (b.playing ? ((Date.now() - b.at) / 1000) * b.rate : 0) : 0;
    // our own clock, pulled gently to the player's reports; a seek is followed at once (as in SpaceLyrics)
    let t = time.value + (b.playing ? dt * b.rate : 0);
    const err = real - t;
    const jumped = Math.abs(err) > 0.6 || cur.value < 0;
    t = jumped ? real : t + err * 0.08;
    time.value = t;

    let i = jumped ? 0 : Math.min(cur.value, n - 1);
    while (i > 0 && D.t[i] > t) i--;
    while (i < n - 1 && D.t[i + 1] <= t) i++;
    if (i !== cur.value) {
      cur.value = i;
      scheduleOnRN(setK, i);
    }
    // the cursor stands behind the last typed letter
    const p = Math.max(0, Math.min(1, (t - D.t[i]) / D.d[i]));
    const X = xs.value[i];
    const at = (u: number) => {
      if (!X) return u * D.w[i] * CELL;
      const j = Math.min(X.length - 1, u * (X.length - 1));
      const a = Math.floor(j);
      return a >= X.length - 1 ? X[a] : X[a] + (X[a + 1] - X[a]) * (j - a);
    };
    const typed = X ? X[Math.floor(p * (X.length - 1) + 0.001)] : at(p);
    const left = D.lv[i] * 2 * CELL;
    head.value = [left + typed, i * H, p >= 1 && b.playing && (t * 2) % 1 > 0.55 ? 0 : 1];

    // the camera: on the letters while they are typed. After a line it stays there and sways until the next one is near
    // (26/12, Tyson: no zooming out in a pause). Only the card of a song without lyrics is seen whole
    const W = area.w.value, HH = area.h.value;
    const z1 = Math.min(W / (CELL * 19), HH / (H * 4));
    let go: number[];
    if (D.card && !D.stay[i] && !(i > 0 && D.stay[i - 1]) && i < n - 1) {
      let wide = 0;
      for (let j = D.top[i]; j <= i; j++) wide = Math.max(wide, D.lv[j] * 2 + D.w[j]);
      wide += 1;
      const tall = (i - D.top[i] + 1) * H;
      go = [(wide / 2 - 1.6) * CELL, D.top[i] * H + tall / 2, Math.max(0.42, Math.min(1.1, (W - 40) / ((wide + 3.4) * CELL), (HH * 0.74) / tall)), Math.sin(t * 0.7), 0];
    } else {
      let m = i, x = left + at(p), rest = 0;
      if (D.stay[i]) rest = Math.max(0, Math.min(1, (t - D.t[i] - D.d[i]) / 0.7));
      else if (i > 0) {
        // brackets: on the way to the next line already; behind the last one the camera stays where it was
        m = i + 1;
        while (m < n && !D.stay[m]) m++;
        if (m < n) x = D.lv[m] * 2 * CELL;
        else {
          m = i - 1;
          while (m > 0 && !D.stay[m]) m--;
          const E = xs.value[m];
          x = D.lv[m] * 2 * CELL + (E ? E[E.length - 1] : D.w[m] * CELL);
          rest = 1;
        }
      }
      rest = rest * rest * (3 - 2 * rest);
      const roll = (m % 2 ? 6 : -6) * (1 - rest) + Math.sin(t * 0.95 + 1) * 4.5 * rest;
      const turn = (m === i ? (p - 0.5) * -20 : 10) * (1 - rest) + Math.sin(t * 0.7) * 9 * rest;
      go = [x - CELL * 3.5 - 2.6 * CELL * rest, m * H + H / 2, z1, roll, turn];
      if (!reduced) {
        go[0] += Math.sin(t * 0.85) * 1.5 * CELL * rest;
        go[1] += Math.sin(t * 1.25) * 7 * rest;
      }
    }
    if (reduced) go[3] = go[4] = 0;
    if (jumped) {
      cam.value = go;
      vel.value = [0, 0, 0, 0, 0];
      return;
    }
    const x = cam.value.slice();
    const v = vel.value.slice();
    const K = reduced ? 120 : 46, damp = 2 * Math.sqrt(K);
    const steps = Math.max(1, Math.ceil(dt / 0.008));
    const h = dt / steps;
    for (let s = 0; s < steps; s++)
      for (let j = 0; j < 5; j++) {
        v[j] += ((go[j] - x[j]) * K - v[j] * damp) * h;
        x[j] += v[j] * h;
      }
    cam.value = x;
    vel.value = v;
  }, false);
  useEffect(() => {
    frame.setActive(active);
    return () => frame.setActive(false);
  }, [active, frame]);
  useEffect(
    () => () => {
      const [all, late] = slow.value;
      if (all > 120) log('perf', `code player: ${all} frames, ${Math.round((late / all) * 100)}% late (over 25 ms) · src/components/codePlayer/CodeStage.tsx`);
    },
    [slow]
  );

  // ---- the pictures of the rows round the one being typed. Those that are left behind are freed a little later, once the
  // UI thread cannot be drawing them any more
  const made = useRef(new Map<number, RowImage>());
  const madeFor = useRef(rows);
  const drop = (imgs: RowImage[]) => {
    if (imgs.length) setTimeout(() => imgs.forEach((m) => (m.plain.dispose(), m.glow.dispose())), 1500);
  };
  if (madeFor.current !== rows) {
    madeFor.current = rows;
    drop([...made.current.values()]);
    made.current = new Map();
  }
  const at = Math.min(k, rows.length - 1);
  useEffect(() => onRow(at), [at, onRow]);
  const shown = useMemo(() => {
    const out: { i: number; m: RowImage }[] = [];
    for (let i = Math.max(0, at - BEHIND); i <= Math.min(rows.length - 1, at + AHEAD); i++) {
      let m = made.current.get(i) ?? null;
      if (!m) {
        m = rowImage(fonts, rows[i], i);
        if (m) made.current.set(i, m);
      }
      if (m) out.push({ i, m });
    }
    return out;
  }, [rows, at, fonts]);
  useEffect(() => {
    const old: RowImage[] = [];
    for (const [i, m] of made.current)
      if (i < at - BEHIND - 4 || i > at + AHEAD + 4) {
        old.push(m);
        made.current.delete(i);
      }
    drop(old);
    xs.value = Object.fromEntries(shown.map(({ i, m }) => [i, m.xs]));
  }, [shown, at, xs]);
  useEffect(() => () => drop([...made.current.values()]), []);

  // the notes over a stretch of music: drawn once each, then only moved
  const fly = useMemo(() => {
    for (let i = at; i >= 0; i--) if (rows[i]?.fly) return i;
    return -1;
  }, [rows, at]);
  const wantNotes = fly >= 0;
  const notes = useMemo(() => (wantNotes ? SLOTS.map((s) => noteImage(s.shape, s.color)) : []), [wantNotes]);
  useEffect(() => () => void setTimeout(() => notes.forEach((m) => m?.dispose()), 1500), [notes]);

  // ---- what moves every frame
  const page = useDerivedValue(() => {
    const c = cam.value;
    return [{ translateX: width / 2 }, { translateY: height / 2 }, { scale: c[2] / SPREAD }, { translateX: -c[0] }, { translateY: -c[1] }];
  });
  const lit = useDerivedValue(() => [{ translateY: Math.max(0, cur.value) * H }]);
  const cursor = useDerivedValue(() => [{ translateX: head.value[0] + 2 }, { translateY: head.value[1] + 6 }]);
  const blink = useDerivedValue(() => head.value[2]);
  const ink = useDerivedValue(() => CURSOR[Math.max(0, cur.value) % 5]);
  useDerivedValue(() => {
    accent.value = ink.value;
  });
  const ratio = PixelRatio.get();
  const uniforms = useDerivedValue(() => ({
    size: [width, height], area: [area.x.value, area.y.value, area.w.value, area.h.value], r: ratio, rz: cam.value[3] * RAD, ry: cam.value[4] * RAD,
  }));
  const fx = crtShader();
  const top = rows[at]?.top ?? 0;

  const guides = useMemo(() => {
    const g: { a: number; b: number; x: number }[] = [];
    rows.forEach((r, i) => {
      let j = i + 1;
      while (j < rows.length && rows[j].lv > r.lv) j++;
      if (j > i + 1) g.push({ a: i, b: j, x: (r.lv * 2 + 0.4) * CELL });
    });
    return g;
  }, [rows]);
  const seen = guides.filter((g) => g.a < at && g.b > at - BEHIND);
  const deep = seen.filter((g) => at < g.b).pop();

  const code = (
    <Group transform={page}>
      <Group transform={lit}>
        <Rect x={-700} y={0} width={2400} height={H}>
          <LinearGradient start={vec(-700, 0)} end={vec(1700, 0)} colors={['#141B3100', '#141B31', '#141B31', '#141B3100']} positions={[0, 0.28, 0.6, 1]} />
        </Rect>
      </Group>
      {seen.map((g) => {
        const from = Math.max(g.a + 1, at - BEHIND);
        return <Rect key={g.a} x={g.x} y={from * H} width={1.5} height={Math.max(0, Math.min(at, g.b - 1) + 1 - from) * H} color={g === deep ? '#66719F' : '#2B3143'} />;
      })}
      {shown.map(({ i, m }) => (
        <Typed key={i} i={i} m={m} t={rows[i].t} d={rows[i].d} until={rows[i + 1]?.t ?? 1e9} time={time} dim={i >= at ? 1 : i >= top ? 0.74 : 0.32} />
      ))}
      <Group transform={cursor} opacity={blink}>
        <Rect x={0} y={0} width={4} height={33} color={ink}>
          <BlurMask blur={8} style="solid" respectCTM />
        </Rect>
      </Group>
      {fly >= 0 && rows[fly]
        ? notes.map((m, j) => (m ? <Flying key={j} slot={j} image={m} row={fly} lv={rows[fly].lv} w={rows[fly].w} from={rows[fly].fly![0]} to={rows[fly].fly![1]} xs={xs} time={time} still={reduced} /> : null))
        : null}
    </Group>
  );
  return (
    <Canvas style={StyleSheet.absoluteFill} pointerEvents="none">
      {fx && Platform.OS !== 'web' ? (
        // the glass works in pixels, so the layer is drawn at the screen's own sharpness
        <Group transform={[{ scale: 1 / ratio }]}>
          <Group layer={<Paint><RuntimeShader source={fx} uniforms={uniforms} /></Paint>}>
            <Group transform={[{ scale: ratio }]}>
              <Rect x={0} y={0} width={width} height={height} color="#00000001" />
              {code}
            </Group>
          </Group>
        </Group>
      ) : (
        code
      )}
    </Canvas>
  );
}

// One row: its picture uncovered letter by letter, with a glow while it is the row being sung
function Typed({ i, m, t, d, until, time, dim }: { i: number; m: RowImage; t: number; d: number; until: number; time: SharedValue<number>; dim: number }) {
  const { xs, w, code } = m;
  const op = useSharedValue(dim);
  useEffect(() => {
    op.value = withTiming(dim, { duration: 350 });
  }, [dim, op]);
  const x = -GUTTER;
  const y = i * H - PADY;
  const clip = useDerivedValue(() => {
    const p = Math.max(0, Math.min(1, (time.value - t) / d));
    const end = p >= 1 ? w : p > 0 ? code + xs[Math.floor(p * (xs.length - 1) + 0.001)] + 1 : 0;
    return Skia.XYWHRect(x, y, time.value < t ? 0 : end, H + PADY * 2);
  });
  const glow = useDerivedValue(() => (time.value < t ? 0 : time.value < until ? 1 : Math.max(0, 1 - (time.value - until) / 0.3)));
  return (
    <Group clip={clip} opacity={op}>
      <SkImage image={m.glow} x={x} y={y} width={w} height={H + PADY * 2} fit="fill" opacity={glow} />
      <SkImage image={m.plain} x={x} y={y} width={w} height={H + PADY * 2} fit="fill" />
    </Group>
  );
}

// One of the notes that rise from the end of a line while only music plays. Where it is follows from the song's time alone,
// so it stops when the song is paused and is right after a seek
function Flying({ slot, image, row, lv, w, from, to, xs, time, still }: {
  slot: number; image: Img; row: number; lv: number; w: number; from: number; to: number; xs: SharedValue<Record<number, number[]>>; time: SharedValue<number>; still: boolean;
}) {
  const { x, size } = SLOTS[slot];
  const count = SLOTS.length;
  const age = useDerivedValue(() => {
    const n = Math.floor((time.value - from) / EVERY);
    const q = n - ((((n - slot) % count) + count) % count);
    const born = from + q * EVERY;
    return q < 0 || born > to ? -1 : time.value - born;
  });
  const opacity = useDerivedValue(() => (age.value < 0 || age.value > LIFE ? 0 : Math.min(1, age.value * 5) * Math.min(1, (LIFE - age.value) / 1.2)));
  const transform = useDerivedValue(() => {
    const a = Math.max(0, age.value);
    const E = xs.value[row];
    const end = lv * 2 * CELL + (E ? E[E.length - 1] : w * CELL);
    return [
      { translateX: end + x + (still ? 0 : Math.sin(a * 2 + slot) * 9) },
      { translateY: row * H + 4 - (still ? 50 : a * 58) },
      { rotate: still ? 0 : Math.sin(a * 1.6 + slot * 2) * 0.16 },
      { scale: size * (0.55 + 0.45 * Math.min(1, a * 3)) },
    ];
  });
  return (
    <Group transform={transform} opacity={opacity}>
      <SkImage image={image} x={-NOTE / 2} y={-NOTE / 2} width={NOTE} height={NOTE} fit="fill" />
    </Group>
  );
}
