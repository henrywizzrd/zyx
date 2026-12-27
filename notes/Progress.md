# Progress

## Where it stands (2026-12-27, 14:20)

- ZYX Android (Kotlin, branch `android-native`), batches 1 and 2, `3ab3e38f`, run 52072279206 (artifact `zyx-android`): library database `keep/Library.kt` (Lab's tables), `ui/LibraryPage.kt`, `ui/ListPage.kt`, `ui/Pages.kt`, drag to reorder `ui/Reorder.kt`, downloads `play/Downloads.kt`, offline `link/Net.kt`, last queue brought back paused, player reconnected after the system ended it, daily log files `log/AppLog.kt`, counts and problem logs to the server `log/Report.kt` (the functions Lab uses, nothing changed there), check for a new build `link/Update.kt`. Tried on an emulator with a test sound: download, playlist, both drags, offline playing, restart. Not tried on a phone.
- `927c24eb` (in-app Lab update, no build), not tried on a phone yet: cards whose glass has no look of its own fall back to the iOS look (`lookOfGlass` in `src/components/glass/materials.ts`; it closed the app), and a new song no longer takes over the second of the song before (`src/player/pausedSpot.ts`, tested in `scripts/test/paused-spot.test.js`).
- Epic in Audio mode (in-app Lab update, no build), not heard on a phone yet: `src/player/epicChain.ts`, mode `epic` in `fxEngine.ts`, `EpicPage` in `src/components/deck/pages.tsx`, a flat button beside 8D (one or the other). Two sizes: Cinema and Grand hall. Works on the middle and the sides of the stereo picture, live; it does NOT take the singer out as the owner's trial clips did (too slow on a phone). Songs that are nearly mono change little. Reverb rests while it is on. Measured with the app's own code in a browser on three songs: as loud as the song, sides wider.
- Voice is taken out of the app (engine, sheet, players, strings, `voiceRegister.ts`).
- Widget builds: Android from `f2725910`, run 51995809822 (`Zyx-android`; the first try ran out of memory, Gradle now has 6 GB). iPhone from `a871e016`, run 51990611093 (`Zyx-ios`, build 708); the iPhone job of the second run never got a Mac and was cancelled.
- OPEN: on the owner's iPhone (build 708, signed with ESign, Remove All PlugIns off) the widgets are not in iOS's Add Widget gallery at all. No crash report of the widget part; signing without "Set Minimum: iOS 10.0" changed nothing. Cause not known. Pushed as `42252efd` (in-app Lab update, and a Lab build: run 52003022526): `LD_RUNPATH_SEARCH_PATHS` and `SKIP_INSTALL` in `plugins/withWidgetTarget.js`, a report on the finished widget part in the iPhone job (`scripts/ci/widget-report.sh`), a log line about the signature (`src/widgets/check.ts`), and `ZyxTest`, a plain iPhone test widget without the style picker (to be removed). Only the test widget shows: the picker is at fault. All show: fixed. None: iOS refuses the whole part, read the report and the log line.
- `a871e016` (in-app Lab update, and a Lab build: run 51990611093, because the widgets are native code), not tried on a phone yet:
  - Home screen widgets, first two: Now playing (4 x 2) and Listening streak (2 x 2), iPhone (iOS 17 and later) and Android. Library `expo-widgets` 58.0.25 with `@expo/ui` 58.0.25, the versions made for Expo 58.0.21; newer ones want a newer Expo. Layouts in `src/widgets/layouts.ios.tsx` and `layouts.android.tsx`, colours of the eight styles in `looks.ts`, data and buttons in `sync.tsx` (mounted in `App.tsx`). iPhone: the style is picked with Edit Widget. Android: in Settings. Builds without the module skip all of it.
  - `patches/expo-widgets+58.0.25.patch`: finds the app group the signature really has (a re-signed app gets another name), taps run in the app as an audio intent and wait for JS on a cold start, `openURL` and `clickable` on Android. `plugins/withWidgetTarget.js` sets iOS 17 for the widget target. The iOS job adds an ad-hoc signature that carries the app group.
  - Checked: both layouts run in the library's own widget runtime with every style, both native projects generate. The app group on a re-signed iPhone app is not proven.
  - Feed comments of a card: two floating panels, `src/components/feed/TalkPopup.tsx`. Few comments: centred; many: pull the lower panel up and the card folds to one row. `InlineComments` got a `frame` prop. The history page and posts of words keep `PostSheet`.
  - The song's line on a card can be dragged (`seek` in `feedAudio.ts`). New log line `card <id> sounds after <n> ms`.
  - Theme Code: the map drifts all the time, on Android during a scroll too. It rests only in the background, under the player and with Reduce Motion.
- `a7d71427` (in-app Lab update, no build): theme **Code** and **Voice**. Tried by the owner on an iPhone 16 Pro Max (UI about 118 of 120 fps). The owner has not asked for a v1.5.1 release; work stays on Lab.
- `629e28ad` (in-app Lab update, no build), not tried on a phone yet:
  - Feed as a pile of cards, next to the list. `src/components/feed/SwipeFeed.tsx` (pile, notice, options, comments popup), `src/data/feedSwipe.ts` (prefs, seen posts, history, the pile's pages, the song a post plays), `src/music/feedAudio.ts` (who plays and who waits; tested in `scripts/test/feed-audio.test.js`), `src/components/feed/feedSound.tsx` (joins it to the player, tabs, pages; mounted once in `App.tsx`), `src/screens/FeedHistoryScreen.tsx` (page `feedHistory`). Seen posts and history stay on the phone, per account, in the `kv` table (`feed:seen:*`, `feed:history:*`, `feed:prefs`). No server change.
  - Audio engine: after a pause from outside iOS can leave the library's engine stopped while the context still says "running", so the effects and Voice were silent (owner's log, 23:26). `clockRuns()` in `src/player/fxEngine.ts` watches the context's clock, gives the sound back to the main player and restarts the engine; `resume()` is also asked for at every play after a pause.
- `dc82c2f8` (in-app Lab update, no build): the Code map no longer stops for a song that is loading, resumes at full speed when the player closes, and keeps drifting while a page scrolls on iPhone (Android still rests for a scroll, now eased). With no song playing it stands still, as decided. New log lines `Code background: moving / resting, <why>`. The dock of Code uses the app's own icons. Checked with tsc, both exports and the web preview; the new version is not tried on a phone.
- v1.5.0 is public since 2026-12-24 (three files). `main` is at `f2210548`.
- `lab` is at `49036f21` (version 1.5.1; the code is that of `7e4036a9`): all of v1.5.0 plus the work for v1.5.1 (see the log). Lab build: run 51686754523, Android and iOS. It needs that build: a new native module (`expo-intent-launcher`), the permission to install packages, and the audio library patch of `dd78de5d`.
- Then five in-app Lab updates (no build): `3b453e8e` Code lyrics, `9e94b051` version, update time and commit beside the avatar on Home, `b9b9772d` the Code player (`src/screens/CodePlayer.tsx`, `src/components/codePlayer`), which replaces the Code lyrics option, `9f2ff4f2` offline pictures and the offline notice that shrinks after 3 s, and the Code player's rests, music notes (`src/components/codePlayer/notes.ts`) and two-colour time bar. The notes follow the clock, not the beat. Checked in a web preview only: the curved glass runs as a Skia image filter on phones and has not been seen on one. Leaving it writes a `code player: … frames, …% late` line to the log; read it for the Galaxy A51 first.
- `6ea8baf3` (in-app Lab update, no build): the notes of the Code player are replaced by a tidal wave (music between two lines) and a galaxy (songs without lyrics), made of characters: `src/components/codePlayer/sceneShaders.ts` (SkSL), `sceneMath.ts` (timing, tested in `scripts/test/code-scene.test.js`), `Scene` in `CodeStage.tsx`. One pixel per character is drawn on a small raster surface, one rectangle turns it into letters; it draws every 2nd or 3rd frame when frames are late and logs `code player: wave|galaxy drawn ...`. Seen in a web preview only. Same update: playlist sort menu (`src/data/songOrder.ts`, `CollectionScreen.tsx`), a failed library backup waits 5, 10, 30 minutes (`src/data/backup.ts`), notifications are asked for every 5 minutes (`src/data/notifications.ts`).
- `c21305cf` (in-app Lab update, no build): new Support page (`src/screens/SupportScreen.tsx`: QR first, Vietnam / Abroad) and Statement page (`src/screens/StatementScreen.tsx`), and `authFetch` in `src/backend/supabase.ts`: a 402 on `/auth/` becomes a 503, so the session is kept. Checked with tsc, both exports, a web preview in light, dark and five themes, and a script for the 402 case; not on a phone. Stable v1.5.0 does not have the 402 fix.
- Donation rules (`src/data/donations.ts`): a server month runs from the 26th to the 25th, first from 2026-12-26. Donations from then on fill 25 USD a month; the surplus, and everything earlier, goes to the App Store goal. When a Supabase bill is paid, add a line to `BILLS`, never ahead. If the billing date is not the 26th, change `SERVER_DAY`, `SERVER_FROM` and `BILLS`.
- 2026-12-26, 05:33 to 14:30: every request was answered with 402 because the organisation was over the free quota, and people were sent to the sign-in screen. The owner moved it to Supabase Pro (25 USD a month) at 14:30 and requests worked again.
- Stutter lines in the logs of 2026-12-25, v1.5.0, 28 Android and 22 iPhone logs: Android 5290 in 267 minutes with activity, iPhone 670 in 247. On Android 47% are the JavaScript thread and 53% the UI thread; 7% fall in the first 15 s after opening; the player has the most. Phones differ in strength, so this does not separate the framework from the hardware. The owner leans towards rewriting the Android app; not decided.
- Supabase: cron job 4 (`rooms-cleanup`) paused on 2026-12-25 while Live is closed. Turn it on again before Live opens. The cause of the outages is not proven.
- Supabase outages, from the logs: 2026-12-24 about 21:00 to 02:20 with no restart logged; 2026-12-25 about 17:03 to 17:56, ended within minutes of a manual restart. During an outage even trivial statements take 10 to 30 s. The organisation was on the free plan then (Pro since 2026-12-26). A watchdog that restarts the project is proposed, not approved.
- Native Android app (Kotlin): the owner chose a full rewrite. It is a separate app, ZYX Android, on the branch `android-native`, next to ZYX Lab. First trial build made: `706503fc`, run 51833733033 (APKs under Artifacts). On an Android 14 emulator at GitHub it opens, Hot and Search load, the player opens and closes. Music is NOT proven: YouTube refuses GitHub's network ("not a bot"), so the first real check is the owner's phone. `scripts/try.sh` on that branch does the emulator run. Not in it yet: lyrics, queue, audio mode, saving a song, song menu, For you, Home, Library, sideways, blur behind the dock. What it holds: Classic player, dock, mini player and Search, to compare stutters with Lab on the Galaxy A51 and S21 FE. If it is not clearly smoother, stop and discuss.
- ZYX Android, second trial build: `105235b3`, run 51844163954. New: queue (reorder, remove, history, autoplay), lyrics in the Classic player, Minimal player with its own lyric screen (Settings > Player look), audio mode (8D, reverb, speed, sleep timer), likes, song menu, Home with Song | Feed, Library with Liked Songs. Checked on an Android 14 emulator with a test sound (`-Pemulator` sets BuildConfig.TRY_SOUND; phone builds do not have it): playing, next song, timed lyrics from LRCLIB, effects on, light and dark, no crash. NOT proven: real YouTube music and smoothness on a phone.
- ZYX Android, third trial build: `de1bd166`, run 51926331861. The second one played nothing on the owner's Android Studio emulator: the player asked for a whole song at once and YouTube answered 403, while the 2-byte check of the link passed. `play/Pieces.kt` now asks for 1 MB at a time, as Lab does in `src/data/rangeDownload.ts`; the test server (`scripts/serve.py`) refuses whole-file requests too. Played past the first piece on the emulator at GitHub with the test sound; real YouTube music still to be confirmed by the owner.
- ZYX Android, fourth trial build pushed 2026-12-26: the third one still stopped after one megabyte. Real cause: it asked for the sound-only file, of which YouTube serves about the first megabyte and then answers 403; Lab plays the mp4 with picture and sound (`getAudio(id, undefined, true)`). `js/src/main.js` now does the same, the video track is switched off in `PlaybackService.kt`, `play/Pieces.kt` is gone. To be confirmed by the owner with real music.
- Not checked on a phone yet: downloading and installing the APK, opening ESign / SideStore / AltStore, installing over an older version, the song previews of the find popup.
- Before v1.5.1 goes out: `apps.json` on `main` (its address is fixed: people's phones keep it), and a hidden `<!-- app-notes en: … vi: … -->` block in the release text.
- Sentry has been over its quota since 2026-12-22.
- Stable gets no over-the-air updates: Expo answers 429, the free quota of monthly updating users is used up. A fix for v1.5.0 needs a new build until the quota resets or updates move elsewhere. Lab has its own update server and is not affected.
- Styles on Lab: Default (`haze`), In development (`glass`, the old Default), Pop, Dot, Material, Minimal, Cartoon (also the Christmas theme). Player looks: Classic, Vinyl, Halo, Beach, Fireplace, Frame, Minimal, Code.
- Live is shown as closed in every style while the owner reworks it. Default and Cartoon offer only light, dark, photo and video (Cartoon also ice, night snow and a colour palette).
- `v1.4.1` (`994f497`) is not released; its fixes are in v1.5.0.
- ZYX iOS (native): build 141 (2026-12-18); one local commit waits for a build.
- `src/debug/*` stays untouched until the owner says so.

## Next, in order

0. Popups are in the shared frame (`6a516ddd`). Left: the Country map (its data must be checked first: Hoàng Sa, Trường Sa and other islands), comments, the song list of a list in My Collection, Live's own popups, queue.
1. Owner tests on his phones. iPhone: Library to Home about ten times with music on, then off, and send the log. S21 FE with the new build: the same, plus opening playlists; look for `auto blur:` and `đổi tab` lines. Still open from before: airplane mode, Library > Downloaded, search after the network is back.
2. Owner listens to Underwater and checks on his phones: Audio mode, the Haptics switch, the account panel, Edit Home. Playing effects inside the main player (one player instead of two) is explained to him, not decided; after v1.5.0.
2. v1.5.0, when the owner says so: version and `runtimeVersion` in `app.json` (still 1.4.0), release notes, a test build. The two Android crash fixes only exist in a new build, so try leaving and reopening the app on a real Android phone first.
3. The announcement in four groups: bugs reported, bugs fixed and still watched, new features, bugs left (for example Supabase sometimes needs a restart; users should say so on Discord).
4. After v1.5.0: one code base, but iOS and Android tuned apart through `.ios.tsx` / `.android.tsx` files. First the player opening, snow and moving backgrounds in a light Android version, then the dock and mini player.
5. To check on a real phone: see [[Open items]].

## Log

### 2026-12-26 (evening): theme Code and Voice, `a7d71427`
- Theme Code: style id `code` in `src/theme/skin.ts` (`CODE`, `CODE_SKIN`), its own parts in `src/components/codeui`: `Win` (window, path, square button, dot graph), `MapBackground` + `mapShader` (the moving contour map), `Glyph` (folder; it also held coloured taskbar icons until `dc82c2f8`), `HomeWins`, `LibraryWins`, `TopPath`. Other screens branch on `isCode()`. Font Fira Sans as `ZyxLin-*`. Brings the Code player and gives the old one back when it is taken off.
- The map: 16 s round, 30 fps (Android 20), moves only while music plays, slows to a stop on pause, holds while a page scrolls, still with Reduce Motion or on a phone whose blur was switched off for being slow. The app log says which (`Code background: ...`).
- Pages without a mock (section lists, genre, notifications, support, updates...) keep their layout on a dimmed map.
- Voice: `src/player/fxEngine.ts` (Voice section), `src/player/voiceRegister.ts` (guess of the singer, only a hint). Moves the whole song by semitones with the audio library's own pitch correction; needs the song decoded in memory, so songs over 8 minutes are left as they are.
- Checked: types, both exports, every page in a browser copy of the app, the sound engine in a simulation. To check on phones: how the map runs on the A51, memory with Voice on in the background (iPhone), how Voice sounds, the Library list while dragging.
- The donation QR codes were scanned with a banking app and work (owner). The promo video is finished.

### 2026-12-25: v1.5.1 work, on Lab
- Settings on one page with one Appearance card; Player and Theme pages with drawings; options of a theme are set before Use (`SettingsScreen`, `PlayerLookScreen`, `ThemeStudioScreen`, `LookArt`, `LookShelf`).
- Updates from inside the app: `src/data/appUpdate.ts`, `src/components/UpdatePopup.tsx`, `src/screens/UpdatesScreen.tsx`; iPhone source `apps.json`, written by `scripts/ci/app-source.js` after a release is published.
- Search: Shelf, Wall, List, Browse (`src/components/search/layout.ts`, `SearchDiscover.tsx`, `SearchLayoutScreen.tsx`). Ten songs at a time, ten more only when the page is scrolled down to its end; a tab that is not opened loads nothing. Sideways keeps its own layout.
- Import: the work is in `src/data/importJob.ts` and goes on when the page is left. Songs not found stay with the playlist on this phone (`src/data/importMissing.ts`; not part of the account backup) and go back to their own place.
- Tests: `node --test scripts/test/*.test.js`.
- Feed redesign waits for the owner. Lyrics typed like code in an editor: prototype made, waits for his verdict; not in the app.

### 2026-12-24: v1.5.0
- `ef556e33`: a push with `[build]` on a branch named `release-<version>` builds with the production channel and makes a draft release; an older draft of the same version is replaced.
- `0de360eb`: ZYX dock, the open tab is only as wide as the longest name needs (`src/components/ZyxDock.tsx`).
- `dd78de5d`: audio library patch for the crash in `AudioFileSourceNode::releaseMediaElementSource`. The old code reproduces the use-after-free in a test, the new code is clean in 60 random runs and under the thread sanitizer. Not confirmed on a phone.
- `dd77afc9`: Import takes ZYX share links (`zyxListIn` in `src/data/shareLink.ts`, `importShared` in `src/screens/ImportScreen.tsx`).
- `211531cd`: three dots with a 44 by 44 touch area in every song list and in the Vinyl, Frame and Fireplace players (`src/components/MoreDots.tsx`); Library keeps its kind and order (key `zyx.libraryView`), and a tap on the lit button shows everything together. Reported on Discord. That the small button caused the "long press needed" report is likely, not proven.

### 2026-12-23 (night, Lab `067f49ed`)
- `436a3800`: build with the audio patch (APK and IPA). Not yet confirmed by ear on a phone.
- `8713d199`: Minimal player sideways: pill at the right edge, smaller lyrics, left half centred.
- `067f49ed`: `src/components/GlassWarning.tsx`, Android only, once per install: first start with Glass on, or the first tap on Use Glass. Weak = under 6.5 GB in `/proc/meminfo` (read with expo-file-system), or refraction turned itself off before. Reading the memory is not confirmed on a phone yet; the log line starts with `glass warning`.

### 2026-12-23 (evening, Lab `e640a34b`)
- `dec04bfa`: v1.5.0 groundwork. `src/player/looks.ts` lists the player looks (stable: classic, vinyl, fireplace, frame, minimal) and which turn sideways; `src/nav/upright.ts` keeps the phone upright for the others; the look picker builds its cards one at a time; Alex hidden everywhere; halo is now "Minimal (dev)".
- `ce656254`: stutter report (log 18:25). Three causes: decoder queue of 0.17 s ran dry when the app came to the front; the library's speed change had a seam every 128 frames; its speed was rounded up, so the effects crept ahead and were pulled back 0.36 s. JS part (exact speed, `stutter:` log line) is in this update. The other two are in `patches/react-native-audio-api+1.0.0.patch` and need a new build.
- `e640a34b`: Minimal player sideways (mock B: lyrics always open, four buttons in a standing pill). All pages checked sideways in Minimal; queue sheet opens in full sideways; leftover colours turned grey.
- Open: new build for the audio patch, Live in v1.5.0, release date, phone tests.

### 2026-12-23: Reverb, free speed, and the effects that stuck

- `637e70f3`, all in `src/player/fxEngine.ts`, from the owner's logs. (1) A new pick while a dip or a hand-over was running left the volume at 30 %, the speed unapplied or the effects silent: `heard()` now decides if the song is live in the effects, not `engineOn()`, and `cancelDip()` also stops a dip that has just begun. (2) Crackle: react-native-audio-api turns every block of 128 samples over full scale down on its own; `limiter()` (a wave shaper before the output) rounds peaks off, and Underwater is quieter. (3) The next song started with 1 to 1.5 s of plain sound: `hold()` keeps the main player silent for up to 1.2 s.
- `8f14b653`: speed is a number, 0.5x to 2x in steps of 0.05 (key `zyx:fxRate`, the old names are read once). `Scale.tsx` got `min`, `marks` and `locked`; `DetentSlider.tsx` and the old body of `SoundSheet.tsx` are gone. The main player takes the new speed half way through the glide, so the two stay together.
- `3fba2cfa`: Reverb (`src/components/deck/Room.tsx`, state `zyx:reverb`, 0.5 to 4.5 s) took the place of 8D among the keys; 8D is a flat button next to Crossfade and Sleep. Its tail is made in slices (`roomImpulse`) and swapped with a fade. Silent while Hall or Underwater is on. Longer tails cost memory traffic and battery: 4.5 s is a choice, not a limit.
- Checked: the real engine against a fake library (random taps, song changes), peaks on synthetic loud songs, web build in the styles. Not heard on a phone yet: Reverb at both ends, 0.5x and 2x, load on the S21 FE, Underwater with a bass-heavy song.

### 2026-12-23: crossfade length, sleep scale

- `8d4be3e4`: Audio mode has four sound keys and two buttons below, Crossfade and Sleep (layout A of the owner's mocks, "ZYX sound sheet"). Their scale stands in for the speed ruler: `src/components/deck/Scale.tsx`, the needle stays in the middle and the scale is pulled.
- Crossfade is 0 to 6 s in half seconds: `src/player/crossfade.ts` (key `zyx:crossfadeSec`; the old switch counts as 6 s) and `setCrossfadeSeconds` in `src/music/audioPlayer.ts`, which now times the start itself, so half a second works too. The switch in Settings is gone. It still runs only with the app open, the original sound and normal speed.
- Checked: web build in all styles, small and sideways, both bundles, and the fade logic with a fake player at 0.5, 1, 3 and 6 s. Not heard on a phone yet.

### 2026-12-23: one frame for every popup

- `6a516ddd`: `src/components/kit/Popup.tsx` holds the frame (`PopupSheet`), its parts and the material of each style (`usePopLook`). `ActionSheet.tsx` draws the same parts: cover as header, four quick icons that stay open, plain rows, `openConfirm` for questions, `about` on `openInput`, `toggle` and `value` on rows.
- New bodies: `LibraryView.tsx` (order, layout, downloaded only, with a moving preview), `kit/SleepRuler.tsx` (1 to 600 minutes). Language is a choice in the account panel's row, no popup. Settings reset and Log clear use `openConfirm` instead of the system alert.
- The mocked "Sort songs" popup was not built: the playlist page sorts with one tap.
- `deck/Cassette.tsx`: the tape is the line touching both reels.
- Checked on the web build in all styles, sideways and at 360x640, plus both bundles; not on a phone. The sign-in popup, delete post, "Collection is full" and a friend's code were not opened.

### 2026-12-23 (15:30): Minimal theme

- `d6cc63e1`: style `minimal` (palettes in `src/theme/skin.ts`), light or dark on its own switch, turns on the Minimal player and gives the old one back when left. No cards, shadows, blur or separators; dock, search and mini player grey; only the main button is solid ink; the ZX AL lettering takes the ink colour.
- Pictures lose their colour through a grey layer with blend mode `saturation` (`src/components/kit/Img.tsx`: `Image`, `GreyBox`; `Cover.tsx` uses it). New screens should import `Image` from there. Android below 10 keeps the colours. Colours of people and covers go through `mono()`, coloured tiles through `greyTile()`.
- Checked on the web build and with both bundles only. To check on phones: grey pictures, list smoothness. Not restyled: popups (next step), the other players, onboarding, Wrap, avatar frames.

### 2026-12-23 (15:00): freeze after a swipe, Minimal player

- `7c916a2d`: the iPhone log of 13:38 shows that after a swipe back followed at once by leaving the app, the app came back with no touches reaching it, no window up and both threads free. A page swiped away is now closed only when no finger is on the home bar (`whenHandsOff` in `src/components/touchWatch.ts`), and `patches/react-native+0.88.1.patch` fixes react-native issue #59519. The cause is likely, not proven: the owner retests.
- `f6704397`: Minimal player (`src/screens/MinimalPlayer.tsx`), upright only. The cover is drawn in black and white by `src/theme/grayCover.ts` with Skia. `Slider` has `plain` and `knob`. Checked on the web build, where a CSS filter does the grey; the Skia part has not run on a phone yet.
- Mocks: Stack player approved (lyrics open inside the cover), Glow player still open.

### 2026-12-23 (afternoon): tape deck, account panel, Edit Home

- `4437a5fd`: Share in the player's song menu waits until the menu window is gone (it was called 7 ms after the tap, with the window still up, which can leave an invisible window taking every touch). `src/components/touchWatch.ts` logs touches and open windows; every Modal goes through `kit/Modal.tsx` with a name. Not proven to be the cause of every freeze after coming back to the app.
- `2533c31f`: Haptics switch in Settings, Playback. All vibration goes through `src/components/vibrate.ts`.
- `d61c24f7`: Audio mode is a tape deck, one layout in five skins (`src/components/deck/`: `look.ts` skins, `DeckSheet.tsx` sheet and keys, `pages.tsx` pages, `Cassette.tsx`, `Sea.tsx`). New sound Underwater (`water` in `fxEngine.ts`). Hall and Underwater are heard alone; 8D, EQ and Speed come back after. Underwater has not been listened to yet.
- `ee9c4a6b`: account panel with real things in the tiles (`src/components/drawer/visuals.tsx`), Edit Home as Home in miniature with drag to reorder (`src/components/HomeMini.tsx`).
- Checked on the web build and with both bundles only, not on a phone.
- Discord, "I must restart the phone to hear songs again" (v1.4.0): probably the session request without a time limit and the stuck offline state, both fixed on Lab in `95a85199`; no log from those users yet.

### 2026-12-23: slides start at once, lighter Android, player after Cartoon

- `45faccb7`: on iPhone the JavaScript timers can sleep although the thread is free. Log 05:24: Library to Home waited 635 to 905 ms, each time until the player's half-second report. Slides now start from the UI thread (`TabStage`, `SwipeBack.tsx`), `src/components/jsTimers.ts` wakes sleeping timers and logs it. Why it hits that direction more often is not known. The wait cannot be reproduced on the web build.
- `6c1fbe81`: putting Cartoon on opens the fireplace player; taking it off now gives back the player used before (`playerFor`, `player.before`). It used to stay on the fireplace.
- `fbc1afa3` (Android): `src/nav/motion.tsx` draws the moving tab or page once as a GPU picture while it slides (`MotionCache`, not in the `glass` style), small loops hold still during a slide and, on every phone, under the open player (`useStill`, `runLoop`). `src/components/glass/blurLevel.ts`: the dock blur of Default steps down when more than 20% of frames are lost over 6 or more movements, keeps a step only if it helped; pick by hand in Appearance (Android 12+). Not measured on a phone.
- `d033692b` (needs the new build): Baseline Profile (`plugins/withBaselineProfile.js`, the workflow reports whether it is in the APK) and `setFrameRatePowerSavingsBalanced(false)` on Android 15+.
- Ideas came from reading Mochy, SimpMusic, Metrolist, Namida, Auxio and Gramophone. Most are GPL: ideas only, no code copied.

### 2026-12-23: bugs reported by v1.4.0 users

- Downloaded songs missing with the network off (`95a85199`). Library hid every saved album and YouTube playlist offline because their song lists only came from the network. New: `src/data/keptCollections.ts` keeps the lists, and a Downloaded tile and page (`source: 'downloads'`) show every song on the phone. Albums saved before this need the app opened once online (8 per start).
- Stuck offline: `src/data/net.ts` planned the next check only when the state changed, so after one failed retry it never asked again. Also in v1.4.0. It now asks two addresses, every 8 s while offline, and pages that failed load again by themselves (`useBackOnline`).
- Search: a time limit and one retry on a new session (`browse()` in `src/music/ytmusic.ts`), a 20 s limit on every YouTube request, a Try again button, log lines without the words searched. Search never wrote to the log before, so the cause of the user reports is likely, not proven.
- Songs that cannot play: 80 logs of v1.4.0 show age-limited songs and no network or DNS; a "not a bot" refusal was seen on one v1.3.0 phone. They still cannot play; the message now names the reason and age-limited songs are skipped.
- Page opening: `StillHosts` and memos in `App.tsx`, 5 rows instead of 7 while a playlist slides in, the lower part of Settings after the slide. Script time before the slide on the web build: playlist 34 to 22 ms, Settings 24 to 17 ms. The owner's iPhone on `71cb170d`: page slides about 114 of 120 fps, tab changes about 112, longest frame 45 ms.
- Android crashes from Sentry (`c8a72f79`, `plugins/withAndroidMemory.js`, needs a new build): view state too large on leaving the app, and out of memory (`largeHeap`). The generated project was checked, not compiled or run.
- Tested on the web build with sample data, also started with no network. Playing a downloaded file offline can only be tested on a phone.

### 2026-12-23: pages and tabs slide side by side

- `src/nav/SwipeBack.tsx`: a page no longer lies over the screen below. That screen moves out to the left with round right corners and a shade (`SheetShade`, `SLIDE`, `SHEET_R`), as Home does for the account panel; dock and mini player stay. The slide starts two frames after the page is built and logs `open page`.
- `App.tsx` `TabStage`: tabs stand in dock order and one camera value moves them; going back is the same move reversed. With a page open on top, the new tab fades in place instead.
- `CollectionScreen` reads its songs before the first draw (it was built twice). Home's All playlists box opens Library on the playlists (`openLibraryPlaylists`).
- The old path is kept for Glass for all on iOS (style `glass`): Apple's glass there must not move or fade the same way.
- Slowed browser, 60 songs: busy time while opening a playlist 266 to 208 ms, longest stall 111 to 128 ms. Not measured on a phone.

### 2026-12-23: Android lag, first step
- Measured from logs of the last 14 hours (29 Android phones, 14 iPhones, all on stable): opening the player runs at 39% of the screen's rate on Android and 85% on iPhone; JS is busy 192 ms against 44 ms. Swiping it closed 50% / 98%, switching tabs 54% / 90%. Several 120 Hz phones run steadily at 60 although the app asks for the highest rate (`plugins/withHighRefreshRate.js`); why is not known.
- `86e20a9c`: `src/components/lightOpen.ts` (`LIGHT_OPEN`, Android only). While the player grows only cover, names and buttons are drawn; a new song's lyrics and the queue rows wait for the end of the opening and are built in a transition. A closed queue keeps 10 rows. The classic player's two blurred covers no longer turn. In a browser at 4x CPU slowdown, 50 songs and 60 lyric lines: longest stall 432 to 258 ms (Frame), 381 to 199 ms (Classic). Not measured on a phone.
- The APK has no x86_64 code, so an emulator on an Intel or AMD PC has to translate it: do not judge smoothness there.
- `d8ec5d0d`: the Frame player is the default for new installs; saved choices are kept. `e13f7f60`: rows of a reorderable list start in their own place (`startX`, `startY` in `Reorderable.tsx`); they used to be drawn on top of the first row for a frame or two.

### 2026-12-23: new Default theme
- Style id `haze` (`464bb0a0`), shown as Default: flat cards, live blur only on what floats (`src/components/kit/HazeFill.tsx`, reached through `SkinFill`). Palette in `src/theme/skin.ts`; light, dark, system and button colour are shared with the glass style. `solidChrome()` = flat styles whose chrome is a solid block (not Haze).
- New installs open with it and with the Apple dock (`defaultTheme.ts`); saved themes are kept. The old glass Default (id still `glass`) is named "In development" and stands last on the shelf.
- Android 12+: the pages are wrapped in the blur target while Haze is on (`seeDock` in `App.tsx`); buttons inside a page and older Android get a nearly solid sheet. Not measured on a phone.

### 2026-12-23: less lag, lighter backup
- Database trigger `limit_library_backup` (`supabase/026_library_backup_limit.sql`, applied): a save that differs only in history, tracks or theme is skipped within 30 minutes of the last one. First 19 minutes: 48 writes for about 197 requests. `library_backups` had been 82% of the write log since 2026-12-19; not proven to be what brought the server down.
- App side (`2d11d545`, `src/data/backup.ts`, `libraryMark` in `db.ts`): playlists, Liked, saved and Collection are sent as before; history and theme at most every 30 minutes, across launches. The log line now says how long the preparation took (`prep N ms`).
- Redraws (`e3921b0b`): `src/components/playerStage.ts` holds "player is up" and "background rests" outside `Root`; pages (`PageBody`) and docks (`Docks`) are memo; the closed Queue sheet catches up 1.5 s later (`usePlayerPickLater`); Frame and Halo use `usePlayerActive`. Relative counts in a browser: opening the player 2381 to 1650 views, opening Settings 754 to 592. The gain on a phone is not measured.
- Correction: the "Home redraws 80 times" reading was wrong. A `Prof` line times the whole app commit, not that one component.
- Frame player (`c85836d9`): thin volume bar right of the five buttons, its top level with shuffle; long titles on two lines.

### 2026-12-22 to 2026-12-23: Cartoon on Lab, Fireplace and Frame players, lighter Home, speed fix
- Cartoon is in the app (`2d1f06e9` and four rounds of fixes up to `81740ca0`): blocks and snow in `src/components/kit/Toon*.tsx`, card colour from the cover in `src/theme/toonCover.ts`, Nunito as `ZyxToon`. See [[Cartoon style]].
- Fireplace player (`src/screens/FireplacePlayer.tsx`), built on the owner's own room picture: a door opens into the room, the cover sits in a ring of bricks, lyrics rise as smoke into the chimney, buttons are pillows on the rug. Shuffle, repeat and like show their state with gold pillows (`59925423`); the two candles burn (`6d23e9fd`). The door is drawn by Skia (`d2ca0779`): Android drops the depth of a view's 3D turn, so a native view looked broken there.
- For right now follows the country picked in the app (`queryFor` in `src/data/country.ts`, `59925423`).
- Lab updates publish iOS and Android apart (`scripts/ci/lab-publish.js`, `42f7c0eb`): a platform whose code did not change gets nothing to download. `FORCE_PUBLISH=1` publishes both.
- Home is built in steps (`useBuildSteps`, `66e054e0`): three sections at once, the rest one by one 60 ms apart. In a browser at 4x CPU slowdown the longest stall went from about 520 to 450 ms; the gain on a phone is not measured.
- Rust was looked at and not taken: in 20 recent device logs (508 stalls) drawing made up about 40% of the stalled time, song links about 1%, and about 60% had no known cause. Offered, not decided: log what the app was doing at each stall.
- Frame player (`src/screens/FramePlayer.tsx`, `1643ad9c`, `183d4f64`, `3c8af813`, `71f661db`): square cover with the time running round it, background from the cover's colours (`src/theme/coverGradient.ts`), volume left, lyrics in the middle, five buttons right, a pill with lyrics, sound and queue. Tapping the lyrics shrinks the cover into the corner. A pull down closes the player from anywhere except the lyrics, the time line and the volume.
- Frame player sideways (`69902200`): layout 1 of `mock/player-landscape.png`, chosen by the owner. Same parts in the same order, all in `FramePlayer.tsx` under `land`; the look is now offered sideways too (`looks` in `NowPlayingScreen.tsx`).
- Theme picker (`d808c1ec`): layout A, `src/components/ThemeShelf.tsx`, replaces the one-row `KindSwitch`. Pictures are screenshots in `assets/themes` (light and dark); a new style needs an entry in `SHELF` and two pictures. Swiping only looks, the button puts the style on. The large pictures shrink so the small ones stay above the mini player.
- Speed change from the plain player (`src/player/fxEngine.ts`, `b6a03951`). Reported by the owner with a log. Cause: the main player took the new speed at once, at the old pitch, and the effects took over about two seconds later, so one tap gave three steps (tempo jumps, volume dips, pitch jumps); a second pick in between opened the source again. Now the song keeps its speed until the effects are running, the sound moves over, and tempo and pitch glide together. If the effects need more than 2.5 s the main player takes the speed alone. Checked by running the real engine against a pretend player and library (first tap, quick taps, slow download, refused link, back to normal), not on a phone.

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
