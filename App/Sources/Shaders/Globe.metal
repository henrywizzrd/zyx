#include <metal_stdlib>
#include <SwiftUI/SwiftUI_Metal.h>
using namespace metal;

// My Collection's globe (same maths as the main app's SKSL in src/components/collection/Globe.tsx): a pixel at
// distance r from the centre shows the flat surface at distance R * asin(r / R), so the flat picture bulges like
// the near side of a ball.
[[ stitchable ]] float2 globeBulge(float2 position, float2 size, float radius) {
    float2 c = size * 0.5;
    float2 p = position - c;
    float r = length(p);
    if (r < 0.001 || r >= radius) return position;
    float d = radius * asin(r / radius);
    return c + p / r * d;
}
