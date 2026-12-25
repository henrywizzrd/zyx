// The curved glass of the Code player: an old television. The page is drawn flat and small in the middle of a layer
// (SPREAD times what is seen, so there is text beyond the edges to bend into view); this shader turns it with the
// camera, bends it, rounds the tube's edge and adds faint scan lines. No flicker, on purpose.
import { Skia, type SkRuntimeEffect } from '@shopify/react-native-skia';

export const SPREAD = 1.36;
const CRT = `
uniform shader image;
uniform float2 size;   // the canvas, points
uniform float4 area;   // the television on it: x, y, width, height
uniform float r;       // pixels per point
uniform float rz;
uniform float ry;

half4 at(float2 q) {
  float c = cos(rz), n = sin(rz);
  q = float2(c * q.x + n * q.y, -n * q.x + c * q.y);
  float x = 900.0 * q.x / (900.0 * cos(ry) + q.x * sin(ry));
  float2 p = float2(x, q.y * (900.0 - x * sin(ry)) / 900.0) / ${SPREAD.toFixed(2)} + size * 0.5;
  return image.eval(p * r);
}

half4 main(float2 xy) {
  const float k = 0.09;
  float2 hf = area.zw * 0.5 - 5.0;
  float2 p = (xy / r - area.xy - area.zw * 0.5) / hf;
  half3 shell = half3(0.020, 0.021, 0.027);
  if (max(abs(p.x), abs(p.y)) > 1.03) return half4(shell, 1.0);
  float2 q = p * (1.0 + k * p.yx * p.yx);
  float2 b = p * (1.0 + k * float2(0.16, 0.34) * p.yx * p.yx);
  float rr = dot(q, q);
  float2 e = abs(b) * hf - hf + 40.0;
  float edge = length(max(e, 0.0)) + min(max(e.x, e.y), 0.0) - 40.0;
  float inside = 1.0 - smoothstep(-1.0, 0.6, edge);
  float2 m = q * (1.0 + k * 0.35 * rr) * hf;
  float2 o = q * rr * 0.55;
  half4 a = at(m);
  half3 t = half3(at(m + o).r, a.g, at(m - o).b);
  float3 bg = mix(float3(0.040, 0.050, 0.078), float3(0.012, 0.014, 0.022), smoothstep(0.0, 1.5, rr));
  float3 c = bg * (1.0 - a.a) + float3(t);
  c *= 0.93 + 0.07 * sin(q.y * hf.y * 2.0944);
  c *= 1.0 - 0.62 * smoothstep(0.55, 1.9, rr);
  c += float3(0.55, 0.65, 0.9) * 0.05 * (1.0 - smoothstep(0.0, 0.75, length((q - float2(-0.35, -0.92)) * float2(0.8, 2.4))));
  c += float3(0.35, 0.42, 0.6) * 0.30 * smoothstep(-5.0, 0.0, edge) * inside;
  return half4(half3(mix(float3(shell), c, inside)), 1.0);
}`;
let fx: SkRuntimeEffect | null | undefined;
export const crtShader = () => (fx === undefined ? (fx = Skia.RuntimeEffect.Make(CRT)) : fx);
