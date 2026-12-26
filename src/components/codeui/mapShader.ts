// The contour map behind the Code theme (26/12, Tyson; approved clip "zyx-theme-code-nen-ban-do"). assets/code-map.png
// holds three smooth height fields, one per colour channel; height = first + cos * second + sin * third, one round in
// 16 s, cut into 20 levels with every 4th line thicker. The fields are read with a smooth (cubic) filter, so the lines
// stay round although the picture is only 40 x 86 px.
import { Skia, type SkRuntimeEffect } from '@shopify/react-native-skia';

export const MAP_SECONDS = 16;
const SRC = `
uniform shader map;
uniform float2 size; // the page, points
uniform float px;    // pixels per point
uniform float turn;  // 0..2pi
const float2 G = float2(40.0, 86.0);

float height3(float3 v, float c, float s) { return v.r + 0.4490 * (c * (v.g - 0.5) + s * (v.b - 0.5)); }
float3 pick(float2 q) { return float3(map.eval(clamp(q, float2(0.5), G - 0.5)).rgb); }
float3 smooth3(float2 q) {
  float2 p = q - 0.5;
  float2 f = fract(p);
  float2 i = floor(p) + 0.5;
  float2 f2 = f * f;
  float2 f3 = f2 * f;
  float2 w0 = (1.0 - 3.0 * f + 3.0 * f2 - f3) / 6.0;
  float2 w1 = (4.0 - 6.0 * f2 + 3.0 * f3) / 6.0;
  float2 w3 = f3 / 6.0;
  float2 g0 = w0 + w1;
  float2 g1 = 1.0 - g0;
  float2 a = i - 1.0 + w1 / g0;
  float2 b = i + 1.0 + w3 / g1;
  return g0.y * (g0.x * pick(a) + g1.x * pick(float2(b.x, a.y))) + g1.y * (g0.x * pick(float2(a.x, b.y)) + g1.x * pick(b));
}
half4 main(float2 xy) {
  float2 full = size;
  float2 p = xy;
  if (size.x > size.y) { p = float2(size.y - xy.y, xy.x); full = size.yx; }
  float cell = max(full.x / G.x, full.y / G.y); // points per node
  float2 q = (p - full * 0.5) / cell + G * 0.5;
  float c = cos(turn), s = sin(turn);
  float n = clamp(height3(smooth3(q), c, s), 0.0, 1.0);
  float2 d = float2(height3(pick(q + float2(1.0, 0.0)), c, s) - height3(pick(q - float2(1.0, 0.0)), c, s),
                    height3(pick(q + float2(0.0, 1.0)), c, s) - height3(pick(q - float2(0.0, 1.0)), c, s)) * 10.0 / cell;
  float level = n * 20.0;
  float k = floor(level + 0.5);
  float away = abs(level - k) / (length(d) + 0.0005);
  float bold = mod(k, 4.0) < 0.5 ? 1.0 : 0.0;
  float a = clamp((mix(0.40, 0.65, bold) - away) * px + 0.5, 0.0, 1.0) * mix(0.5, 0.95, bold);
  float3 ground = n < 0.5 ? mix(float3(0.039, 0.067, 0.125), float3(0.043, 0.129, 0.188), n * 2.0) : mix(float3(0.043, 0.129, 0.188), float3(0.016, 0.275, 0.247), n * 2.0 - 1.0);
  float3 line = n < 0.5 ? mix(float3(0.110, 0.361, 0.604), float3(0.0, 0.667, 0.518), n * 2.0) : mix(float3(0.0, 0.667, 0.518), float3(0.510, 0.863, 0.800), n * 2.0 - 1.0);
  return half4(half3(mix(ground, line, a)), 1.0);
}`;
let fx: SkRuntimeEffect | null | undefined;
export const mapShader = () => (fx === undefined ? (fx = Skia.RuntimeEffect.Make(SRC)) : fx);
