// The two pictures the Code player shows while only music plays, both made of characters (approved mock 26/12):
//  - WAVE: a tidal wave that rises in front of the code, curls over, crashes and leaves nothing (songs with lyrics)
//  - GALAXY: a spiral galaxy that turns below the code (songs without)
// Each is worked out once per character, not per pixel: the first shader draws a tiny picture in which one pixel is one
// character (left half: its colour, right half: which character, whether it hides the code behind it, how bright). GLYPHS
// then puts the letters there from one strip of drawn characters. Everything follows from the song's time alone, so a
// seek or a pause is always right.
import { Skia, type SkRuntimeEffect } from '@shopify/react-native-skia';

// the characters in the strip; the first 15 go from thin to dense, the next 12 are the body of the wave
export const CHARS = [...' .·:;-=+*xo%#&@', ...'#%*x+=+=~=-=', ...'~8|/\\°'];
export const GX = 7.3, GY = 10.4; // one character, in the page's own units
export const COLS = 84, ROWS = 72; // the most characters there can be (sideways, large tablets)

const HELP = `
float cl(float x) { return clamp(x, 0.0, 1.0); }
float ease(float x) { x = cl(x); return x * x * (3.0 - 2.0 * x); }
float rnd(float a, float b) { return fract(sin(a * 127.1 + b * 311.7) * 43758.5453); }
half4 res;  // colour, and how bright
float glyph;
float hide;
void put(float g, float3 c, float al) { glyph = g; res = half4(half3(c), half(cl(al))); }
half4 answer(float right) { return right < 0.5 ? half4(res.rgb, 1.0) : half4(half((glyph + 0.5) / 40.0), half(hide), res.a, 1.0); }
`;

const WAVE_SRC = `
uniform float2 grid;   // characters across and down
uniform float S;       // seconds, for the movement of the water
uniform float A;       // the whole picture fading in and out
uniform float line;    // the row of characters the code's last line ends on
uniform float hit;     // seconds since the lip hit the water, negative before
uniform float K;       // how tall the wave stands
uniform float curl;    // how far the lip has come over
uniform float up;
uniform float gone;
uniform float2 mid;    // the middle of the barrel
uniform float R;
uniform float2 ang;    // where the lip starts and ends round the barrel
uniform float lvl;     // the water at rest
uniform float calm;
uniform float start;
uniform float ax;
${HELP}
float3 seaColor(float n) { return n < 4.0 ? mix(float3(0.851, 0.957, 1.0), float3(0.357, 0.714, 1.0), n / 4.0) : mix(float3(0.357, 0.714, 1.0), float3(0.165, 0.384, 0.745), (n - 4.0) / 7.0); }

half4 main(float2 xy) {
  float right = step(grid.x, xy.x);
  float2 c = floor(float2(xy.x - right * grid.x, xy.y));
  glyph = 0.0; hide = 0.0; res = half4(0.0);
  float q = c.x, b = c.y;
  float u = ((q + 0.5) / grid.x * 2.0 - 1.0) * ax;
  float h = (grid.y - b - 0.5) / grid.y;
  float bx = mid.x, by = mid.y, top = by + R;
  float tick = mod(floor(S * 7.0), 64.0);

  float d = -1.0, face = 0.0, flow = 0.0, lip = 0.0;
  float foam = hit > 0.0 ? 0.085 * exp(-pow((abs(u - bx) - hit * 0.55) / 0.10, 2.0)) * exp(-hit * 1.1) : 0.0;
  float sea = lvl * (1.0 + 0.22 * sin(u * 8.0 + S * 2.1) + 0.13 * sin(u * 19.0 - S * 3.3)) + foam * calm - h;
  float far = start * calm * (1.0 - gone * 0.6) * (0.17 + 0.13 * up + 0.030 * sin(u * 6.5 - S * 0.9) + 0.014 * sin(u * 17.0 + S * 1.4)) - h;
  if (K > 0.02 && h < top + 0.03) {
    float g = cl((h - lvl) / max(0.01, top - lvl));
    float left = bx - R * 0.62 - (1.0 - pow(g, 0.55)) * 1.25 * K - 0.12 * K;
    float dy = h - by;
    float rightX = h < by - R ? bx + 0.462 * K * (1.0 - pow(cl((h - lvl) / max(0.01, by - R - lvl)), 0.6)) : bx - sqrt(max(0.0, R * R - dy * dy));
    float body = min(u - left, rightX - u);
    float rad = length(float2(u - bx, dy));
    float an = atan(dy, u - bx);
    if (h < top && body > 0.0) {
      d = min(body, (top - h) * 1.4 + 0.010);
      face = cl(1.0 - (rightX - u) / (0.26 * K + 0.01));
      flow = face > 0.02 ? sin(rad * 74.0 + an * 2.2 - S * 7.5) : sin((u - left) * 30.0 - h * 24.0 + S * 4.0);
    }
    if (curl > 0.04) {
      float a2 = an < -1.885 ? an + 6.2832 : an;
      if (a2 <= ang.x && a2 >= ang.y) {
        float w = (a2 - ang.y) / max(0.01, ang.x - ang.y);
        float claw = 1.0 + 0.16 * sin(a2 * 17.0 + S * 3.0) * (1.0 - w);
        float th = R * (0.13 + 0.34 * w) * min(1.0, curl * 4.0) * claw;
        float m = th - abs(rad - R * (1.0 - 0.04 * w) + th * 0.35);
        if (m > 0.0 && m > d) { d = m * 0.7; face = 0.45 + 0.5 * (1.0 - w); lip = 1.0; flow = sin(rad * 74.0 + a2 * 2.2 - S * 7.5); }
      }
    }
  }
  float wet = max(d, sea);
  float n1 = rnd(q, b + tick);
  if (wet > 0.0) {
    hide = 1.0;
    bool isSea = sea >= d;
    if (wet < (isSea ? 0.013 : lip > 0.5 ? 0.017 : 0.019)) put(n1 < 0.4 ? 14.0 : n1 < 0.7 ? 13.0 : n1 < 0.88 ? 28.0 : 11.0, float3(0.97, 0.99, 1.0), isSea ? 0.8 : 1.0);
    else {
      if (isSea) flow = sin(u * 24.0 - S * 4.0 + b * 0.9);
      float v = isSea ? 0.34 + wet * 3.0 : 0.52 + wet * 0.55 - 0.50 * face - 0.10 * cl((h - by) / max(0.01, R));
      v += -0.15 * flow + 0.05 * (n1 - 0.5);
      float lv = clamp(floor(v * 12.0 + 0.5), 0.0, 11.0);
      put(flow > 0.80 ? 27.0 : 15.0 + lv, flow > 0.86 && face > 0.2 ? float3(0.918, 0.976, 1.0) : seaColor(lv), 1.0 - 0.02 * lv);
    }
  } else if (far > 0.0) {
    float e = mod(q + b, 3.0);
    if (far < 0.012) put(27.0, float3(0.373, 0.576, 0.812), 0.75);
    else put(e < 0.5 ? 5.0 : e < 1.5 ? 1.0 : 3.0, float3(0.137, 0.290, 0.510), 0.75);
  }

  // drops torn off the lip while it falls
  if (curl > 0.05 && hit < 0.1) {
    float2 o = float2(u - bx, h - by);
    float r = length(o), out_ = r - R * 1.02, a = atan(o.y, o.x);
    if (wet <= 0.0 && out_ > 0.0 && out_ < 0.16 && a > ang.y && a < ang.x + 0.2) {
      float n = rnd(q + 0.3, b + mod(floor(S * 9.0), 64.0));
      if (n > 0.93 + out_ * 0.35) put(out_ < 0.04 ? 8.0 : out_ < 0.09 ? 32.0 : 2.0, float3(0.867, 0.957, 1.0), 1.0 - out_ * 5.0);
    }
  }

  if (hit > 0.0) {
    float ix = 0.045 + hit * 0.05;
    float2 o = float2(u - ix, h - lvl);
    // the crown of foam that goes up at once and thins out
    float rise = max(0.0, 1.55 * hit - 1.75 * hit * hit);
    float w = 0.13 + hit * 0.52;
    float rag = 0.72 + 0.28 * sin(o.x * 31.0 + rnd(q, 1.0) * 5.0) + 0.22 * (rnd(q, mod(floor(S * 12.0), 64.0)) - 0.5);
    float H1 = rise * 2.15 * exp(-pow(o.x / w, 2.0)) * rag;
    float hc = h - lvl * 0.6;
    if (hc >= 0.0 && hc < H1) {
      float in_ = cl((H1 - hc) / 0.16), thin = cl(1.5 - hit * 1.55) + 0.06;
      if (rnd(q + 0.5, b + mod(floor(S * 10.0), 64.0)) <= thin * (0.45 + 0.55 * in_)) {
        float m = rnd(b, q);
        put(hit < 0.3 ? (m < 0.5 ? 14.0 : m < 0.8 ? 13.0 : 12.0) : (m < 0.35 ? 8.0 : m < 0.65 ? 10.0 : m < 0.85 ? 32.0 : 2.0), hit < 0.35 ? float3(1.0) : float3(0.788, 0.929, 1.0), 1.35 - hit * 1.05);
      }
    }
    // streaks of water thrown out from where it hit
    float2 s = float2(o.x, o.y / 1.15);
    float an = atan(s.y, s.x), far_ = length(s);
    if (hit < 0.42 && an > 0.12 && an < 3.02) {
      float k = floor(an / 3.1416 * 64.0);
      float mid_ = (k + 0.2 + 0.6 * rnd(k, 51.0)) / 64.0 * 3.1416;
      float reach = (0.20 + 0.62 * rnd(k, 53.0)) * (1.0 - exp(-hit * 9.0));
      float from = max(0.0, reach - 0.05 - 0.16 * (1.0 - hit * 2.0));
      if (rnd(k, 55.0) < 0.72 && far_ > from && far_ < reach && abs(an - mid_) * far_ < 0.011) {
        float cs = cos(an);
        put(abs(sin(an)) < 0.22 ? 5.0 : cs > 0.38 ? 30.0 : cs < -0.38 ? 31.0 : 29.0, float3(1.0), (1.7 - hit * 4.2) * (0.35 + 0.65 * (far_ - from) / max(0.001, reach - from)));
      }
    }
    // hundreds of drops. Each flies as thrown; asking which throw would land here now gives the drop without a list of them
    for (int l = 0; l < 3; l++) {
      float fl = float(l);
      float a = hit - 0.05 * fl;
      if (a > 0.02) {
        float2 v = float2(o.x / (a * max(0.4, 0.80 - 0.12 * a)), (o.y - 0.03 + 0.95 * a * a) / (a * 1.15));
        const float cellV = 0.085;
        float2 id = floor(v / cellV);
        float seed = rnd(id.x + 31.0 * fl, id.y + 7.0);
        float2 vc = (id + 0.2 + 0.6 * float2(rnd(id.x, id.y + 3.0 * fl), rnd(id.y, id.x + 5.0 * fl))) * cellV;
        float sp = length(vc);
        float2 pos = float2(ix + vc.x * a * max(0.4, 0.80 - 0.12 * a), lvl + 0.03 + vc.y * a * 1.15 - 0.95 * a * a);
        float2 at = floor(float2((pos.x / ax + 1.0) * 0.5 * grid.x, (1.0 - pos.y) * grid.y));
        float life = 0.85 + 1.3 * rnd(id.x + 2.0, id.y + 13.0 * fl);
        if (vc.y > 0.10 && sp < 1.65 && seed < 0.62 - sp * 0.16 && a < life && at.x == q && at.y == b && pos.y > lvl * 0.7) {
          float g = a / life, big = rnd(id.y, id.x + 29.0);
          put(g < 0.22 ? (big < 0.5 ? 14.0 : 12.0) : g < 0.48 ? (big < 0.5 ? 8.0 : 10.0) : g < 0.76 ? 32.0 : 2.0, g < 0.4 ? float3(1.0) : float3(0.663, 0.886, 1.0), (1.0 - g) * 2.2);
        }
      }
    }
    // water runs off the code that was under the wave
    float dr = hit - 0.12 - rnd(q, 61.0) * 0.9;
    if (rnd(q, 65.0) < 0.6 && dr > 0.0 && dr < 1.1) {
      float gy = line + rnd(q, 63.0) * 2.0 - 1.0 + (0.9 * dr + 5.5 * dr * dr) * 4.2;
      if (floor(gy) == b && h > lvl) put(dr < 0.25 ? 10.0 : dr < 0.7 ? 29.0 : 2.0, float3(0.749, 0.910, 1.0), (1.3 - dr) * 0.9);
    }
    // bubbles left on the water pop one by one
    if (hit > 0.45 && abs(o.x) < 0.22 + hit * 0.36) {
      float by_ = floor((1.0 - lvl * (0.9 + rnd(q, 41.0) * 0.35) - 0.012) * grid.y);
      float left_ = 0.9 + rnd(q, 31.0) * 1.5 - hit;
      if (by_ == b && left_ > 0.0 && rnd(q, 37.0) < 0.7) put(left_ < 0.14 ? 2.0 : mod(q, 3.0) < 1.0 ? 32.0 : mod(q, 3.0) < 2.0 ? 10.0 : 28.0, float3(0.918, 0.973, 1.0), cl((hit - 0.45) * 3.0) * cl(left_ * 4.0 + 0.3) * 0.9);
    }
  }
  res.a *= half(A);
  hide *= A;
  return answer(right);
}`;

const GALAXY_SRC = `
uniform float2 grid;
uniform float S;
uniform float A;
uniform float line;
uniform float t;       // seconds since it began: it winds itself open from the middle
uniform float2 tilt;   // cosine and sine of nothing but the lean; the tilt itself is flat
uniform float flat_;
uniform float rot;
uniform float beat;
uniform float3 nova;   // a star that flares up: where, how bright
uniform float4 comet;  // one that falls past: where from, which way, how long already
${HELP}
float noi(float2 p) {
  float2 i = floor(p) + 0.5, f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  return mix(mix(rnd(i.x, i.y), rnd(i.x + 1.0, i.y), f.x), mix(rnd(i.x, i.y + 1.0), rnd(i.x + 1.0, i.y + 1.0), f.x), f.y);
}
float3 ramp4(float3 a, float3 b, float3 c, float x) { x = cl(x) * 3.0; return x < 1.0 ? mix(a, b, x) : x < 2.0 ? mix(b, c, x - 1.0) : mix(c, float3(1.0), x - 2.0); }

half4 main(float2 xy) {
  float right = step(grid.x, xy.x);
  float2 c = floor(float2(xy.x - right * grid.x, xy.y));
  glyph = 0.0; hide = 0.0; res = half4(0.0);
  float over = c.y < line - 0.5 ? 1.0 : 0.0;
  float free = grid.y - line, cy = line + free * 0.5;
  float sz = min(grid.x * ${GX.toFixed(1)} * 0.58, free * ${GY.toFixed(1)} * 0.80);
  float2 p = float2((c.x + 0.5 - grid.x * 0.5) * ${GX.toFixed(1)}, (c.y + 0.5 - cy) * ${GY.toFixed(1)}) / sz;
  float a = p.x * tilt.x + p.y * tilt.y, b0 = -p.x * tilt.y + p.y * tilt.x, b = b0 / flat_;
  float r = length(float2(a, b));
  float born = ease(t / 2.4);
  float bulge = exp(-pow(length(float2(a, b0 * 1.35)) / 0.125, 1.35)) * (1.0 + 0.16 * beat) * born;
  float m = bulge * 1.25, arm = 0.0, spark = 0.0;
  bool pink = false;
  if (r < 1.5 && r < born * 1.7) {
    float f = atan(b, a) - rot - (1.0 - born) * 4.0 * (1.0 - r * 0.6) + log(max(0.03, r) / 0.09) * 2.15;
    float c2 = cos(2.0 * f);
    float2 k = float2(a * cos(rot) + b * sin(rot), b * cos(rot) - a * sin(rot));
    float cloud = noi(k * 9.0 + 40.0) * 0.62 + noi(k * 21.0 + 90.0) * 0.38;
    float fall = exp(-pow(r / 0.88, 2.6)) * ease((r - 0.05) / 0.16);
    arm = pow(0.5 + 0.5 * c2, 2.7);
    float thin = pow(0.5 - 0.5 * c2, 7.0) * 0.42;
    float dust = pow(0.5 + 0.5 * cos(2.0 * f + 1.15), 9.0) * 0.55 * cl((r - 0.12) * 5.0);
    m += fall * max(0.0, arm * (0.42 + 1.05 * cloud) + thin * (0.3 + cloud) + 0.10 * cloud - dust * 0.75) * 1.12;
    pink = arm > 0.45 && r > 0.20 && noi(k * 7.0 + float2(7.0, 3.0)) > 0.66;
    float s1 = rnd(floor(k.x * 34.0), floor(k.y * 34.0));
    if (s1 > 0.972 && fall > 0.12) { spark = 0.5 + 0.5 * sin(S * (1.2 + mod(s1 * 40.0, 2.2)) + s1 * 900.0); m += 0.34 * spark * (0.4 + fall); }
  }
  if (m < 0.055) {
    float z = rnd(c.x + 0.7, c.y + 81.0);
    if (z > 0.955) {
      float tw = 0.5 + 0.5 * sin(S * (1.0 + rnd(c.y, c.x + 83.0) * 2.4) + z * 500.0);
      put(tw > 0.9 && z > 0.99 ? 7.0 : mod(c.x + c.y, 2.0) < 1.0 ? 2.0 : 1.0, z > 0.993 ? float3(1.0, 0.867, 0.627) : float3(0.663, 0.757, 0.933), (over > 0.5 ? 0.20 : 0.62) * (0.25 + 0.75 * tw));
    }
  } else {
    float v = min(1.0, pow(m, 0.80));
    bool core = bulge > 0.22 + 0.25 * arm;
    float x = (v * (core ? 11.9 : 10.5) + (spark > 0.75 ? 3.0 : 0.0)) / 11.0;
    float3 col = core ? ramp4(float3(0.541, 0.294, 0.110), float3(1.0, 0.702, 0.278), float3(1.0, 0.914, 0.690), x)
      : pink ? ramp4(float3(0.549, 0.165, 0.561), float3(1.0, 0.373, 0.722), float3(1.0, 0.761, 0.902), x)
      : ramp4(float3(0.114, 0.294, 0.722), float3(0.243, 0.608, 1.0), float3(0.624, 0.878, 1.0), x);
    put(spark > 0.75 ? 8.0 : 1.0 + min(13.0, floor(v * 13.9)), col, (over > 0.5 ? 0.42 : 1.0) * (0.55 + 0.45 * v));
  }
  if (nova.z > 0.01) {
    float2 o = c - floor(nova.xy);
    float arms = floor(4.0 * nova.z + 0.5);
    if (o.x == 0.0 && o.y == 0.0) put(14.0, float3(1.0), nova.z);
    else if (o.y == 0.0 && abs(o.x) <= arms) put(5.0, float3(0.863, 0.922, 1.0), nova.z * (1.0 - abs(o.x) / 6.0));
    else if (o.x == 0.0 && abs(o.y) <= arms * 0.62) put(29.0, float3(0.863, 0.922, 1.0), nova.z * (1.0 - abs(o.y) / 4.0));
  }
  if (comet.w > 0.0) {
    float along = (c.x + 0.5 - comet.x) * comet.z, n = (comet.w * 34.0 - along) / 1.15;
    if (along > 0.0 && n >= 0.0 && n < 11.0 && abs(c.y + 0.5 - comet.y - along * 0.42) < 0.55)
      put(n < 1.0 ? 14.0 : n < 4.0 ? 8.0 : n < 7.0 ? 7.0 : 2.0, n < 3.0 ? float3(1.0) : float3(0.663, 0.796, 1.0), (1.0 - n / 11.0) * cl((0.85 - comet.w) * 4.0));
  }
  res.a *= half(A);
  return answer(right);
}`;

const GLYPHS_SRC = `
uniform shader cells;
uniform shader strip;
uniform float2 grid;
uniform float2 letter; // one character in the strip, pixels
uniform float flash;
half4 main(float2 p) {
  float2 at = p / float2(${GX.toFixed(1)}, ${GY.toFixed(1)});
  float2 c = floor(at);
  if (c.x < 0.0 || c.y < 0.0 || c.x >= grid.x || c.y >= grid.y) return half4(half3(0.749, 0.894, 1.0) * half(flash), half(flash));
  half4 col = cells.eval(c + 0.5), inf = cells.eval(float2(c.x + grid.x + 0.5, c.y + 0.5));
  float g = floor(float(inf.r) * 40.0);
  float2 uv = clamp((at - c) * letter, float2(0.5), letter - 0.5);
  float ink = g < 0.5 ? 0.0 : float(strip.eval(float2(g * letter.x + uv.x, uv.y)).a) * float(inf.b);
  float back = float(inf.g) * 0.9 * (1.0 - ink);
  float3 o = float3(col.rgb) * ink + float3(0.020, 0.043, 0.090) * back;
  float a = ink + back;
  return half4(half3(o + float3(0.749, 0.894, 1.0) * flash * (1.0 - a)), half(a + flash * (1.0 - a)));
}`;

const made: Record<string, SkRuntimeEffect | null> = {};
const effect = (name: string, src: string) => (name in made ? made[name] : (made[name] = Skia.RuntimeEffect.Make(src)));
export const waveShader = () => effect('wave', WAVE_SRC);
export const galaxyShader = () => effect('galaxy', GALAXY_SRC);
export const glyphShader = () => effect('glyphs', GLYPHS_SRC);
