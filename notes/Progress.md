# Progress

## Where it stands (2026-12-19)

- Branch `lab` at `a23f46d` (2026-12-19); last Lab build from `ceb72c5`, 43 commits ahead of stable `main` (`82a7f4c`, v1.4.0).
- ZYX Lab is the private test app and the closed-beta app (the separate "ZYX Beta" app was dropped on 2026-12-11/12). Lab is meant to go straight up to stable.
- Since v1.4.0, Lab gained: the Wrap yearly recap (`WrapScreen.tsx`, `WrapPill.tsx`), SoundCloud playlist import (`music/soundcloudImport.ts`), the account panel and sign-in redesign, glass speed-up work (`glass/engine.ts`, `glass/blurTarget.ts`, the "Test glass" section in Theme Studio), and migration `025_player_wanted_light.sql`.
- Glass: the real iOS glass was dropped on 2026-12-16; "Liquid" is now drawn with the app's own glass. Android glass still needs a smoother take on the ColorOS 17 look.
- v1.4.1 fixes live on branch `v1.4.1` (`994f497`, 4 commits on top of v1.4.0, not released) — see `stable-notes`.
- `src/debug/*` stays untouched until the owner says so.

## Next, in order

0. Owner tests build `ceb72c5`: Apple glass dock (Liquid type, iOS 26+), Android notification permission, Play next.

1. Owner decides when to release v1.4.1, and whether Lab's glass work goes in.
2. Android glass: smoother ColorOS 17 look (not a generic frosted look).
3. Widgets and Wrap for v1.4.1 users (Wrap is OK for the owner).

## Log

### 2026-12-19 (Library glass)
- Owner: Home's glass draws, Library's does not, ColorOS is fine. Cause: iOS does not draw Apple glass inside a view that was display: none (Library is hidden with display none + Freeze, Home is only parked). `a23f46d` [update]: in Glass for all on iOS, Library uses keepLayout like Home (`App.tsx` TabStage). Search and Live may need the same.

### 2026-12-19 (Library tiles)
- `aeb6739` [update]: FrostFill uses GlassFill in Glass for all. On the owner's iPhone, in-page Apple glass (Library cards, Profile/Playlists track) is not drawn at all, Clear or Frosted; only the dock (outside the tabs) is. Suspects: glass created while the tab fades in, or Library being hidden (display none + Freeze) while Home is only parked. Not confirmed; diagnostic log lines and an instant tab switch in Glass for all were proposed.
- `df98908` [update]: Library two-column playlists use Home's playlist tile (GlassFill, cover 50, name, song count; New playlist as an accent tile).

### 2026-12-19 (glass for all)
- `4f13eaf` [update]: Glass type has a fourth choice, Glass for all (`material 'all'`): every GlassFill is Apple's glass on iOS 26+ (re-created after fades via `useLiquidEpochIf`), ColorOS 17 elsewhere; any Tap button that paints a background or outline gets a glass face (`Tap.tsx`), colourful ones tinted with their colour (Android: colour at 55% over the glass, buttons without refraction). Test glass section removed; `engine.ts` returns all switches off. To check on device: glass vanishing after tab switch / page / player, Library scroll fps, text contrast on tinted buttons.

### 2026-12-19 (evening)
- The `[build]` commit had skipped the Lab update; an empty `[update]` commit published it. Owner confirmed the Apple glass dock works on his iPhone.

### 2026-12-19 (later)
- `ceb72c5` [update] [build]: iOS dock and mini player in the Liquid type use Apple's glass as the native app does (`glassEffect` Clear / Frosted → expo-glass-effect `GlassView` `clear` / `regular`, no tint, no clip, corner radius through the library). The 06–16/12 tries looked solid because of a tint and an `overflow: hidden` clip. `liquidEpoch.ts` is on again, for the dock only ('all' bumps). Lab build run 50466235565 succeeded (artifacts Zyx-ios, Zyx-android).

### 2026-12-19 (afternoon)
- Checked Lab against the #stable-bug reports. Already fixed on Lab: new song starting at the old song's second, album "No songs", album artist missing, queue run-through when YouTube refuses a network, real reason logged for "Couldn't play".
- `3df056c` [update] published to Lab: v1.4.1's Android notification permission and slow-network link fix brought over; Play next / Add to queue: songs no longer next leave the player at once (`audioPlayer.trimNext`) and an older next-link request can no longer put them back; Android blur panels (account panel) are a frosted sheet, real blur when the blur target exists (`kit/Blur.tsx`); Settings › Playback › Pause listening history (`data/historyPause.ts`).
- Not fixable by rule: songs that only play over a VPN, and "Couldn't load" on Recommended (YouTube gives that network no link).
- Waiting: Bảo's log to confirm the Play next fix; Sentry stable-wide issues (JS freezes while fetching links, Android Bitmap OOM, TransactionTooLargeException).

### 2026-12-19
- graphify SQL reader installed (owner approved); graph rebuilt with the Supabase migrations.
- Notes branch created: code map from the files' own comments, graph exported from `lab@3187245`.
