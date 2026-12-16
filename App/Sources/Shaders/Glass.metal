#include <metal_stdlib>
#include <SwiftUI/SwiftUI_Metal.h>
using namespace metal;

// Edge of a glass card (GlassSurface.swift). The card already shows the background behind it; this bends
// that picture near the rim, like the bezel of a glass slab: inside `bezel` points of the edge the sample is pulled
// inward (more the closer to the edge), with a small red/blue split. It only samples inside the card, so no
// maxSampleOffset is needed.
//
// size: card size in points; radius: corner radius; bezel: width of the bent band; bend: 0…1 how far it pulls;
// chroma: colour split (0 = none).
[[ stitchable ]] half4 glassEdge(float2 pos, SwiftUI::Layer layer, float2 size, float radius, float bezel, float bend,
                                 float chroma) {
    float2 h = size * 0.5;
    float2 p = pos - h;
    float2 q = abs(p) - (h - radius);
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;   // < 0 inside
    float inside = -d;
    // outside the rounded shape (its corners): leave it as it is, transparent. Bending here pulled pixels from
    // inside into the corners and drew square boxes around round buttons (17/12).
    if (d > 0.0 || inside >= bezel || bezel <= 0.0) return layer.sample(pos);

    // outward direction of the nearest edge
    float2 s = float2(p.x < 0.0 ? -1.0 : 1.0, p.y < 0.0 ? -1.0 : 1.0);
    float2 n;
    if (q.x > 0.0 && q.y > 0.0) n = normalize(q) * s;
    else if (q.x > q.y) n = float2(s.x, 0.0);
    else n = float2(0.0, s.y);

    float t = clamp(1.0 - inside / bezel, 0.0, 1.0);   // 1 at the rim, 0 where the band ends
    float k = t * t * bend * bezel;                     // dome: strongest at the rim
    float2 off = -n * k;

    half4 c = layer.sample(pos + off);
    if (chroma > 0.0) {
        c.r = layer.sample(pos + off * (1.0 + chroma)).r;
        c.b = layer.sample(pos + off * (1.0 - chroma)).b;
    }
    return c;
}
