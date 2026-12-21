# Progress

## Where it stands (2026-12-21)

- Branch `lab` at `4f225c40` (2026-12-21); `graph/` is built from it. One commit is local only, not pushed: `3ee099d0` on `lab-fix40` (Beach player: cover centred in the sand opening, only the sung line shown, notes before the first line, foam patch stretching to the lyric's length). The owner has been asked three times whether to push it and has not answered.
- Last Lab build from `ceb72c5` (later changes went out as Lab updates); stable `main` at `82a7f4c` (v1.4.0); v1.4.1 fixes on branch `v1.4.1` (`994f497`, not released).
- ZYX Lab is the private test app and the closed-beta app. A push to `lab` reaches the testers.
- Styles: Glass, Pop, Dot, Material. A fifth, Cartoon (also the Christmas theme), exists as a mock only: [[Cartoon style]].
- Alex is hidden on Lab; the ZX AL lettering sits in his corner.
- `src/debug/*` stays untouched until the owner says so.

## Next, in order

1. Cartoon style: get the owner's verdict on the Aurora and Ice chunks backgrounds and on Santa, then mock Home fully and the block kit, then build the skin on Lab. Christmas is 25/12. See [[Cartoon style]].
2. Push `3ee099d0` only when the owner says so.
3. Concert hall: the owner is deciding whether to bring back the old plain hall sound as a "Classic" level (see the 2026-12-21 entry).
4. Waiting for the owner's device feedback: does 8D still crackle on / off, the Concert hall sound, the Material landscape button, the Queue remove button's width, whether "Play next" should turn shuffle off, the player-look picker lag fix, Beach player smoothness.
5. Owner decides when to release v1.4.1 and what of Lab goes in.

## Log

### 2026-12-21: Cartoon style mock, donations, Concert hall compared
- Cartoon style (mock only, nothing in the app): playlist cards with snow caps, card colour from the cover, snow on both docks, dark blocks, five backgrounds (Night snow and Lake ice approved), six kinds of falling flake with five ways of falling, Santa crossing the screen. Tap-to-shake and slowly growing snow were dropped. Full record, how the snow is drawn, and a prompt for the next model: [[Cartoon style]]. Mock: `mock/cartoon/cartoon-bg.html`.
- Donations: three rows added to `public.donations` with the owner's OK (ids 7 to 9: 20,000 VND and 20,000 VND on 2026-12-15, 10,000 VND on 2026-12-16; channel `vietqr`; converted at Vietcombank's selling rate of the day, 26,180 and 26,260). Total is now $23.70 over 9 rows. The app reads the table directly (`src/data/donations.ts`), so no code change. The name on row 8 ("Bao dung") is read from the transfer note and was not confirmed by the owner.
- Concert hall, old against new (both in `src/player/fxEngine.ts`), because users ask for the old one back. Old (2026-11-07, taken out of the sheet on 2026-12-05, absent from stable v1.4.0): the song untouched at 70% plus a 2.4 s reverb tail, and it could run together with Speed. New (`0119ec32`, 2026-12-20): splits the middle (voice) from the sides (music), voice up about 4.5 dB, music down about 9 dB and narrower, 2.1 s room fed mostly by the music, heard alone (8D, Speed, Equalizer locked), three levels. Guess, not confirmed with users: they miss a sound that keeps the whole song intact and works with Speed, or simply miss the mode since it vanished. Proposed, not built: a "Classic" level (music and voice untouched, room only).
- `graph/` rebuilt from `lab@4f225c40`.

### 2026-12-20: a long day on Lab (all published as Lab updates)
- Glass for all on iOS: fades both ways on tab switch and page open / close, hidden tabs frozen again except Home, Library tiles and the avatar menu get their glass at once.
- Library: new layout (name as title, cover card, long search field always on show with filter and sort at its end, three round icon buttons for Playlists, Albums, Artists). Edit profile: new layout. Playlist page: Play and Shuffle as pills, a search field, A–Z and Download as round icons.
- Account panel pushes the whole app aside and hugs its rounded corners.
- Alex hidden on Lab; ZX AL lettering in his corner (`51c03db4`).
- Audio mode: one glass sheet; Equalizer, Simple (6-point curve) and Advanced (10 columns) with Flat, Bass, Vocal, Custom (`520de308`); Concert hall reworked (`0119ec32`); 8D on / off no longer restarts the effects source (`a671d0ae`); sleep timer popup.
- Queue: History tab (last 50 songs), Previous returns to the song really heard, dragging turns shuffle off, square remove button (`79b556fa`, `67912a7e`).
- Pop, Dot and Material brought up to the new layouts; Pop fixes (square buttons, outlined filter chips, switch shadow).
- Player: hold to zoom out and pick the look in every style, as in ZYX iOS (`a95dde9d`), looks built one at a time after the hold lands (`37f281ab`). New Beach look, first with live water, then redrawn flat in layers: cover under sand, the song's name finger-drawn in the sand (font Itim as `ZyxHand`), a foam front that changes shape, the sung line in a foam patch (`eb8dd52f` … `4f225c40`).

### 2026-12-19 (night): why Apple's glass was missing in Library, and the fix
- Symptom: in Glass for all on iOS, Home and the dock had Apple's glass, Library had none (tiles, Profile / Playlists switch, search field, round buttons).
- Cause, found with numbered glass probes (`GlassProbe.tsx`, now removed) over nine Lab updates: iOS never draws Apple's glass for a view inside a scroll view if that view was FIRST built under something see-through, and nothing done later brings it back. Home is built at launch, on screen and opaque. Every other tab was built at opacity 0 (built ahead while hidden, or on the tap before its fade-in), so all glass inside its lists was missing. Glass outside a scroll view survived when the tab was opened before the build-ahead started and not otherwise, which made the tab-level probe red in some runs only.
- Fix (`84f9961`, `App.tsx` `TabStage` / `TabPane`, only in Glass for all on iOS): every tab starts at opacity 1 while parked off screen, and is kept as Home is (never `display: none`, never frozen). A tab that is not on screen is no longer faded out on a tab switch. `Glass.tsx` `useGlassArmed`: glass inside a tab gets its effect only while the tab's fade value is 1.
- Confirmed by the owner on his iPhone (update `7b02e86c`, Library only): every probe red, tiles and controls with glass, still there after switching tabs back and forth. `84f9961` applies the same to Search, Live and Settings and removes the probes; not yet checked on the phone.
- Ruled out on the way (each with a probe or the log): the time the effect is given (alone), re-creating the view by key, taking the effect off and on, `display: none` versus parked (alone), the gesture detector around Library's list (hook API and builder API alike), `ReorderableScrollView` itself.
- Not tested apart: whether "never frozen" and the late effect are needed once a tab is first built opaque. Cost today: hidden tabs stay live in this mode; fps not measured.
- v1.2.0 / v1.3.0 checked: Library's cards had glass then, but the app's own glass (blur + tint + rim, later the Skia looks); Apple's glass was dock and mini player only, cards only behind the "Liquid cards" switch (off by default).
- Library redesign: the owner's sketch mocked on a Design canvas (name on top, cover card with the avatar over its lower left, hours line, followers / following, one row of glass chips Playlist / Album / Artist + search + filter-and-sort, glass tiles as on Home). Posts chip dropped for now. Not built yet.

### 2026-12-19 (Library glass)
- Superseded: the cause given in this entry was wrong. See "2026-12-19 (night)" above.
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
