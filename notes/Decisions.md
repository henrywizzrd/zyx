# Decisions

Taken from the owner's decisions; newest wins.

- 2026-12-27: home screen widgets start with Now playing and Listening streak; Alex and Recently played come later. The user picks the style of each widget.
- 2026-12-27: comments of a Feed card open as two panels (mock B): centred when there are few, the lower one is pulled up when there are many.
- 2026-12-27: the map of theme Code always drifts, except when the app is left.
- 2026-12-26 (night): Feed gets a swipe view beside the list. Right = like the post (nothing is added to the library), left = skip. A swiped post does not come back; a history page keeps it. Songs start a third in. Posts of words only drop in as a small notice, like a Discord notification. The list stays the default, with one line inviting to try swipe. The dock's music waits while the Feed plays and goes on after; autoplay can be switched off. When new posts run out, the week's chart follows; a heart there adds the song to Liked Songs (chosen while building, for the owner to confirm).
- 2026-12-26 (night): the dock of theme Code keeps the app's own icons (the coloured taskbar icons and five other sets were turned down). The open tab is mint, the others white.
- 2026-12-26 (evening): theme Code looks like a polished Linux desktop: windows with paths, mint / green / sky on dark blue, a contour map that drifts slowly at the speed of the approved clip, fixed colours. Own drawings only, no logos or icons of a real system. The dock keeps its form and gets a taskbar look. Artists are three across (84 pt), not large.
- 2026-12-26 (evening): Voice = the whole song pitched lower or higher, speed unchanged (of four trials the owner chose this one). Male / Original / Female and 1 to 8 semitones, default 4; the app may guess the singer.
- 2026-12-26 (evening): no v1.5.1 release for now, keep building on Lab. An update server of our own for stable: the owner will think about it.
- 2026-12-26 (afternoon): Supabase Pro is paid for by the owner, with help from donations. Donations fill the running server month first, the rest goes to the App Store. Support page: QR first (layout 2), Vietcombank, Techcombank and MoMo for Vietnam, Ko-fi and PayPal for abroad, kept as two separate ways. Statement split by Vietnam, Ko-fi and PayPal, with a list of who gave the most. No account numbers as text.
- 2026-12-26 (later): the Code player's music notes are dropped: a tidal wave made of characters for music between lines, a galaxy for songs without lyrics.
- 2026-12-26: ZYX Android (Kotlin, Jetpack Compose, Media3, Coil): Default theme first. Order: Classic player with dock and mini player, Search (like the List layout), Queue, Home, Library. No sign-in and no Vinyl for now. Stream links: Lab's own JavaScript link code run in quickjs-kt (Apache 2.0, one pinned version). Lab on Android gets bug fixes only, plus four speed-ups.
- 2026-12-26: ZYX Android: the owner asked for the listening features, the Feed and the Minimal lyric screen. Decided while building, for him to confirm: likes and history stay on the phone; the Feed is read only until there is sign-in; no Zing lyrics; upright only; no Hall, Underwater, equalizer or crossfade yet; the player look is chosen in Settings, not by holding the player.
- 2026-12-26: Code player: no zooming out in a pause; the screen stays on the line just sung and sways, brackets are typed right before the next line. Five seconds or more of music, and songs without lyrics, show notes that rise from the cursor (chosen over notes typed as code). The time bar has two fixed colours.
- 2026-12-25 (later): Code becomes a player of its own instead of a lyrics option: open files with covers on top, a path line, the terminal only on a tap. Its drawing in Settings is a few coloured lines of code. A whole Code theme comes after the player, mock first.
- 2026-12-25: Code lyrics approved: the song as nested functions (parts are guessed from breaks and lines that come back), a VS Code-like terminal that comes up on a tap, the softer of two curves for the television glass, no flicker. A song without timed lyrics shows its plain lines as text.
- 2026-12-25: Search has four layouts the user picks from; Shelf stays the default. Lists show ten songs first and grow only when scrolled.
- 2026-12-25: a theme's options show while swiping and are applied together with Use.
- 2026-12-25: updates come from GitHub Releases: Android downloads and hands over to the system installer, iPhone opens the app that signed ZYX.
- 2026-12-23 — Bug fixing comes first; the fixes may ship together as v1.5.0 on 2026-12-24 instead of a separate v1.4.1.
- 2026-12-23 — Pages and dock tabs slide side by side like the account panel, the way back is the same move reversed, and the dock stays still. Home's All playlists goes to Library.
- 2026-12-23 — The Frame player is the default for new installs. Android opens the player in two steps and has no turning background in the classic player.
- 2026-12-23 — The haze look is the app's Default and what a new install opens with; the old glass Default is renamed "In development".
- 2026-12-23 — Library backup: history and theme at most every 30 minutes; playlists, Liked, saved and Collection as before.
- 2026-12-23 — Styles are picked from a shelf of previews (layout A); the sideways Frame player keeps the button column on the right (layout 1).
- 2026-12-23 — iOS and Android stay in one code base; what must differ is split into files per platform, after v1.5.0.
- 2026-12-22 — No Rust in the app for now; Home is built in steps instead.
- 2026-12-22 — The colour themes are hidden, not removed: Default offers light, dark, photo and video.
- 2026-12-22 — Live is closed in every style until the owner has reworked it.
- 2026-12-22 — Cartoon stays for the long term and is also the Christmas theme. Its three drawn backgrounds are ice, night snow and the colour palette.
- 2026-12-19 — Test glass section removed. Glass type gains "Glass for all" (4th choice): cards and every button, coloured ones too, are glass; Android uses ColorOS 17 for all. iOS dock and mini player in Liquid use Apple's glass as in the native app.

- 2026-12-16 — Real iOS glass dropped; "Liquid" drawn with the app's own glass. Glass speed-up trials live in Theme Studio › Default › "Test glass" and must not affect the existing glass.
- 2026-12-16 — Android glass: keep the ColorOS 17 look and make it smoother; a generic frosted look was rejected.
- 2026-12-15 — Bug fixes for v1.4.0 go out as a v1.4.1 build, not as an OTA update.
- 2026-12-12 — Kept out of stable (Lab only): space lyrics test, ring player, the "fps" section of the Log screen, profile frames; Log and Audio log rows hidden in stable (Sentry reports errors).
- 2026-12-11 — The separate "ZYX Beta" app is dropped; closed-beta testers get ZYX Lab (with the remote lock, `data/appGate.ts`).
- 2026-12-07 — ZYX Lab gets its own update server on Supabase because Expo OTA quota ran out.
- 2026-12-27: ZYX Android (Kotlin) is clearly smoother than Lab on the owner's phones, so it takes over everything Lab has, in nine batches: 1 faults, reports, new-build notice; 2 library, playlists, downloads, history, offline; 3 account (sign-in, library back from the account, profile, streak); 4 Home and Search (For you, Trending, artists, genres, links, import); 5 players and sound (crossfade, sleep timer, Epic, Frame, Halo, Code, Vinyl); 6 themes and Appearance; 7 community (posts, comments, swipe Feed, follows, notifications, Live); 8 My Collection, Museum, Stats, Wrap, widgets, Support; 9 sideways, weak phones, testers. No Alex. Lab on Android gets bug fixes only. At first the app only reads the library copy of an account and never writes it.
