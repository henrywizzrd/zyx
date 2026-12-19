# Progress

## Where it stands (2026-12-19)

- Branch `lab` at `3187245` (last commit 2026-12-16), 43 commits ahead of stable `main` (`82a7f4c`, v1.4.0).
- ZYX Lab is the private test app and the closed-beta app (the separate "ZYX Beta" app was dropped on 2026-12-11/12). Lab is meant to go straight up to stable.
- Since v1.4.0, Lab gained: the Wrap yearly recap (`WrapScreen.tsx`, `WrapPill.tsx`), SoundCloud playlist import (`music/soundcloudImport.ts`), the account panel and sign-in redesign, glass speed-up work (`glass/engine.ts`, `glass/blurTarget.ts`, the "Test glass" section in Theme Studio), and migration `025_player_wanted_light.sql`.
- Glass: the real iOS glass was dropped on 2026-12-16; "Liquid" is now drawn with the app's own glass. Android glass still needs a smoother take on the ColorOS 17 look.
- v1.4.1 fixes live on branch `v1.4.1` (`994f497`, 4 commits on top of v1.4.0, not released) — see `stable-notes`.
- `src/debug/*` stays untouched until the owner says so.

## Next, in order

1. Owner decides when to release v1.4.1, and whether Lab's glass work goes in.
2. Android glass: smoother ColorOS 17 look (not a generic frosted look).
3. Widgets and Wrap for v1.4.1 users (Wrap is OK for the owner).

## Log

### 2026-12-19
- graphify SQL reader installed (owner approved); graph rebuilt with the Supabase migrations.
- Notes branch created: code map from the files' own comments, graph exported from `lab@3187245`.
