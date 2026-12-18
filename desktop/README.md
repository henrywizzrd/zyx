# ZYX PC

The Windows app of ZYX, built with Tauri 2 (Rust shell, WebView2) and React.

## Milestone 0: glass test

Layout A (bento with notches) on mock data, to check that the glass runs smoothly on real PCs.
The top bar has three switches:

- Glass: Liquid (refraction on the edges), Frosted (blur only), Solid (no glass, the baseline)
- Background: Black, Glow, Moving (animated, the heaviest case)
- A frame counter: frames per second and the slowest frame in the last second

## Build

Push to `pc` with `[build]` in the commit message, or run the "ZYX PC" workflow by hand.
The installer and a portable exe are attached to the `pc-latest` pre-release.

## Run locally (needs Rust and the Visual Studio C++ build tools)

```
npm ci
npm run tauri dev
```
