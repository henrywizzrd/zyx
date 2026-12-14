#include <metal_stdlib>
#include <SwiftUI/SwiftUI_Metal.h>
using namespace metal;

// My Collection's globe: the lab's shader (src/components/collection/Globe.tsx, SKSL) in Metal, in the Dot look
// (neutral room and veil instead of the lab's violet).
// One flat picture of the whole surface (GlobeTexture.swift) is bent over a globe: a pixel at distance r from the
// screen centre shows the surface at distance R * asin(r / R) from the camera. The surface wraps both ways (the
// sampler repeats), so dragging never reaches an edge.
//
// r0…r3 (centre x, centre y, half width, half height) and v0…v3 (lift 0…1, veil 0…1): up to four cards being filled.
// Each rises (drawn a little larger, with a shadow around it), fades to a soft veil while its content changes
// underneath, then clears and sinks back.
// pickR: centre and half size of the chosen card (ringed); pickColor.a is 0 when there is none.

static inline float2 wrapMod(float2 a, float2 m) { return a - m * floor(a / m); }
static inline float2 nearTo(float2 q, float2 c, float2 size) { return wrapMod(q - c + size * 0.5, size) - size * 0.5; }

[[ stitchable ]] half4 collectionGlobe(float2 position, half4 color, float2 res, float2 cam, float2 size, float R, float zoom,
                                       float4 pickR, float4 pickColor,
                                       float4 r0, float4 r1, float4 r2, float4 r3, float2 v0, float2 v1, float2 v2, float2 v3,
                                       texture2d<half> tex) {
    constexpr sampler surface(address::repeat, filter::linear);
    float2 p = (position - res * 0.5) / zoom;
    float r = length(p);
    float3 bg = float3(0.039, 0.039, 0.039);
    if (r >= R) return half4(half3(bg), 1.0h);
    float th = asin(r / R);
    float d = R * th;
    float2 q = cam;
    if (r > 0.001) q += p / r * d;
    q = wrapMod(q, size);

    float2 qs = q;
    float veil = 0.0;
    float lift = 0.0;
    float shade = 1.0;
    float4 rects[4] = { r0, r1, r2, r3 };
    float2 states[4] = { v0, v1, v2, v3 };
    for (int i = 0; i < 4; i++) {
        float2 centre = rects[i].xy;
        float2 half_ = rects[i].zw;
        float l = states[i].x;
        float v = states[i].y;
        if (l <= 0.001 && v <= 0.001) continue;
        float2 dd = nearTo(q, centre, size);
        float s = 1.0 + 0.09 * l;
        float rad = half_.x * 0.22 * s;
        float2 e = abs(dd) - half_ * s + rad;
        float sd = length(max(e, 0.0)) + min(max(e.x, e.y), 0.0) - rad;
        if (sd <= 0.0) { qs = centre + dd / s; veil = v; lift = l; }
        else { shade *= 1.0 - 0.5 * l * (1.0 - smoothstep(0.0, 18.0, sd)); }
    }

    float3 col = float3(tex.sample(surface, wrapMod(qs, size) / size).rgb);
    col = mix(col, float3(0.62, 0.62, 0.62), veil);
    col *= shade * (1.0 + 0.12 * lift);

    float2 b = abs(nearTo(q, pickR.xy, size));
    float m = max(b.x - pickR.z, b.y - pickR.w);
    col = mix(col, pickColor.rgb, pickColor.a * smoothstep(-7.0, -3.0, m) * (1.0 - smoothstep(-1.0, 2.0, m)));

    col *= mix(0.16, 1.0, pow(cos(th), 1.15));
    col += 0.06 * pow(max(0.0, 1.0 - length(p - float2(-0.28, -0.34) * R) / (R * 0.9)), 2.0);
    col = mix(col, bg, smoothstep(R * 0.93, R, r));
    return half4(half3(col), 1.0h);
}
