# Code map

Every source file on `lab`, by folder, with the first comment line written in the file. Supabase: migrations in `supabase/*.sql`, Edge Functions in `supabase/functions/`.

### `src/`

| File | What it is (first comment line in the file) |
|---|---|
| `sentry.ts` | (comment in Vietnamese; read the file) |

### `src/backend/`

| File | What it is (first comment line in the file) |
|---|---|
| `supabase.ts` | (comment in Vietnamese; read the file) |

### `src/components/`

| File | What it is (first comment line in the file) |
|---|---|
| `AccountDrawer.tsx` | 16/12 redesign (Tyson approved the four-style mock): fewer items and one colour per style. |
| `ActionSheet.tsx` | (comment in Vietnamese; read the file) |
| `Alex.tsx` | Alex on screen: the pre-rendered layers (data/alex.ts) stacked in one square frame, plus what is done in code: |
| `AlexBubble.tsx` | Alex's speech bubble on Home (08/12). Design A (approved): an iMessage-like bubble under the header — his line on |
| `AlexFlat.tsx` | Alex without Skia (11/12, Tyson): two flat drawings of the same mascot. |
| `AlexMessage.tsx` | What Alex tells the user (08/12 design): a popup in the middle of the screen over a blurred backdrop, with Alex |
| `AmbientLayer.tsx` | (comment in Vietnamese; read the file) |
| `AppBackground.tsx` | (comment in Vietnamese; read the file) |
| `AppGateLock.tsx` | Full-screen lock shown when this build is below the minimum set in the app_gate table (see data/appGate.ts). |
| `AppUpdater.tsx` | A restart must never leave a song playing on its own, nor cut one that has just been asked for (music/audioPlayer.ts) |
| `AppleDock.tsx` | (comment in Vietnamese; read the file) |
| `AppleDockLand.tsx` | (comment in Vietnamese; read the file) |
| `AudioModeSheet.tsx` | Audio mode as tiles (Homely layout, approved 07/12; replaces the old sound sheet). Opened by the headset button of |
| `AvatarFrame.tsx` | The frame over an avatar (data/frames.ts). Put it inside the avatar's own box: it centres itself and spills outside. |
| `BackdropBlur.tsx` | (comment in Vietnamese; read the file) |
| `CardFrame.tsx` | The frame round the profile card that comes with a premium set (data/frames.ts CARD_FRAMES). Put it last inside the |
| `CenterMenu.tsx` | A small menu in the middle of the screen (09/12, Tyson's profile redesign, "like Discord"): tapping the avatar in |
| `CommentsPopup.tsx` | Comments as a popup: the post is lifted over a blurred, dimmed screen, the comments sit under it and the input is |
| `Count.tsx` | A number that changes without a jump cut (polish pass 08/12): when the value changes, the new one rises 6 pt into |
| `CountryPicker.tsx` | Country picker (09/12): a searchable list of every country, opened from the account panel. The first row follows |
| `Cover.tsx` | (comment in Vietnamese; read the file) |
| `CoverCropper.tsx` | (comment in Vietnamese; read the file) |
| `CreateRoomPopup.tsx` | Create a music room (04/12): bottom sheet with name, private / public, the room code (made for you, not editable), |
| `DetentSlider.tsx` | Slider with a few fixed stops (speed: Slowed · Original · Sped up · Nightcore). Runs on the UI thread. |
| `DockIcons.tsx` | Dock icons in the Apple Music style: solid house, solid library with a cut-out note, solid rounded square with two |
| `DropPreview.tsx` | (comment in Vietnamese; read the file) |
| `FadeBottom.tsx` | (comment in Vietnamese; read the file) |
| `FeedList.tsx` | Feed order (redesign 07/12): posts with more engagement first, not friends first. Each page the server sends is |
| `FloatingDock.tsx` | (comment in Vietnamese; read the file) |
| `FollowerStack.tsx` | Faces of the 3 newest followers next to my name in Library (27/11, replaces the mock T M K L). |
| `Freeze.tsx` | (comment in Vietnamese; read the file) |
| `Glass.tsx` | Skia only on iOS / Android (web has no refraction) |
| `HomeBento.tsx` | Home header as a bento grid (04/12): greeting card, Donate / stats / edit row, and the three tab tiles |
| `HomeSwitcher.tsx` | Home's Live / Song / Feed switch as a small dock (Tyson 06/12). |
| `JankMonitor.tsx` | (comment in Vietnamese; read the file) |
| `LyricsView.tsx` | (comment in Vietnamese; read the file) |
| `MiniPlayer.tsx` | (comment in Vietnamese; read the file) |
| `MomentsSection.tsx` | Home "For right now" (08/12, second pass after Tyson's feedback): what fits THIS hour of THIS person's day. |
| `OfflineBanner.tsx` | (comment in Vietnamese; read the file) |
| `PlayerIcons.tsx` | (comment in Vietnamese; read the file) |
| `PlayerTransition.tsx` | (comment in Vietnamese; read the file) |
| `PlaylistRows.tsx` | (comment in Vietnamese; read the file) |
| `PopKit.tsx` | Shared Pop building blocks for the music rooms (04/12). Tyson wants every button and every entity Pop, and every one |
| `PostCard.tsx` | (comment in Vietnamese; read the file) |
| `PostComposer.tsx` | (comment in Vietnamese; read the file) |
| `PresenceReporter.tsx` | Sends "Listening now" (src/data/presence.ts) when the song changes or starts playing. Draws nothing |
| `ProfileEditSheet.tsx` | (comment in Vietnamese; read the file) |
| `ProfileFeed.tsx` | (comment in Vietnamese; read the file) |
| `QrScanner.tsx` | Scan a friend's QR code (Museum / profile, redesign 07/12). The camera reads zyx://u/<id>; a popup shows who it is |
| `QrSheet.tsx` | My QR code (Museum / profile card, redesign 07/12): a card with my avatar, Name #tag and a QR code of my profile |
| `QueueSheet.tsx` | Colours: white on dark glass normally; in Pop the sheet is a flat outlined card in the theme's card colour, |
| `ReactButton.tsx` | The react button of the room page (04/12): shows the current reaction (default heart). |
| `ReactIcons.tsx` | Room reactions drawn by us (04/12) instead of the keyboard emoji set, Pop look: colour fill + ink outline. |
| `Reorderable.tsx` | (comment in Vietnamese; read the file) |
| `ReorderableScrollView.tsx` | (comment in Vietnamese; read the file) |
| `RoomCoverPicker.tsx` | Live room background picker (Tyson 07/12). A popup in the middle of the screen: |
| `RoomPopups.tsx` | Music room popups (04/12): Chat, Host queue, People. All three float over the room and close on a tap outside. |
| `RoomSync.tsx` | Keeps this phone's player and its music room in step (04/12). Mounted once inside PlayerProvider; renders nothing. |
| `RoomTicket.tsx` | The room's player drawn as a concert ticket (04/12): a body on top and a stub at the bottom, cut by a dashed tear |
| `RoomsPanel.tsx` | Home › Live (redesign 07/12, from Tyson's reference): friends who are live now (round-cornered faces with a green dot, |
| `ScreenSize.tsx` | (comment in Vietnamese; read the file) |
| `SettingsLook.tsx` | Settings, design B (approved 10/12): the profile at the top, the Appearance group as four small live previews |
| `SettingsUI.tsx` | Building blocks for grouped settings pages (Settings, Dock, Theme Studio), from the approved 27/11 mockup: |
| `Skeleton.tsx` | Loading placeholders in the shape of what is coming (polish pass 08/12): where a screen's layout is known, show its |
| `Slider.tsx` | (comment in Vietnamese; read the file) |
| `SoundSheet.tsx` | Sound sheet (headset button of the player): 8D switch, stepped speed slider, sleep timer and log tiles. |
| `SpaceLyrics.tsx` | "Space" lyrics (test, 12/12; mock zyx-lyric-space): the lyric as glowing words hanging in a starry sky. Every word |
| `SplitPane.tsx` | (comment in Vietnamese; read the file) |
| `Stagger.tsx` | (comment in Vietnamese; read the file) |
| `StreakAvatar.tsx` | The avatar at the top right of each tab (08/12 header, design D): the user's picture inside the profile border they |
| `Stretchy.tsx` | (comment in Vietnamese; read the file) |
| `T.tsx` | The app's Text and TextInput (11/12). Every screen imports them from here instead of react-native, so a style can |
| `TabHeader.tsx` | The shared top row of every tab (08/12 design): Alex on the left, the title (or Home's Song / Feed switch) in the |
| `TabIcon.tsx` | (comment in Vietnamese; read the file) |
| `Tap.tsx` | Tap — the one press feel for the whole app (05/12). Same spring as the dock squish (stiffness 600, damping 28): |
| `ThemeArt.tsx` | Small drawings on the Appearance theme tiles (Tyson approved the mockup 07/12): each theme shows what it is about — |
| `ThemeShelf.tsx` | The shelf of style previews at the top of Settings, Appearance. |
| `TicketPost.tsx` | A post drawn as a ticket: a body and a stub (the small panel on the right), cut by a dashed tear line with a |
| `TopCluster.tsx` | The filter + avatar capsule that floats at the top right of Library and Home (07/12). It stays where it is while the |
| `UpdateNotice.tsx` | One-off popup for Android users still on the 1.1.0 APK: that build crashes when skipping songs with |
| `VectorIcon.tsx` | (comment in Vietnamese; read the file) |
| `WrapPill.tsx` | The "Wrap" bar on Home (15/12): a holographic foil bar that opens the year's Wrap (screens/WrapScreen.tsx). |
| `ZyxDock.tsx` | 11/12 (Tyson): the bar is redrawn after the Dot / Material mocks — a pill that holds every tab, Search included (the |
| `ZyxIcons.tsx` | ZYX's own icons for the Home tab tiles (Tyson picked them 04/12), on a 24×24 grid like Ionicons. |
| `dockCollapse.ts` | (comment in Vietnamese; read the file) |
| `fxClock.ts` | One looping clock (0 → 1, linear) for small decorative effects, on the UI thread. It stops while the tab it sits in |
| `gridLayout.ts` | (comment in Vietnamese; read the file) |
| `haptics.ts` | (comment in Vietnamese; read the file) |
| `layout.ts` | (comment in Vietnamese; read the file) |
| `pressScale.ts` | How far the Tap around a thing is pressed (0..1) and how much it shrinks then (components/Tap.tsx provides it). A glass |
| `rotateEnter.ts` | (comment in Vietnamese; read the file) |
| `sleepTimerSheet.ts` | Sleep timer UI glue: the timer sheet (chips + custom minutes + turn off) and the entry for the song menu. |
| `tabFade.ts` | The opacity of the tab a component sits in (App.tsx TabPane provides it; null outside the tabs). Hidden tabs are |
| `toastBridge.ts` | (comment in Vietnamese; read the file) |
| `useDraggable.ts` | (comment in Vietnamese; read the file) |
| `useSongMenu.ts` | (comment in Vietnamese; read the file) |

### `src/components/collection/`

| File | What it is (first comment line in the file) |
|---|---|
| `Globe.tsx` | My Collection's globe (10/12/2026). One flat picture of the whole surface (globeTexture.ts) is bent over a globe by a |
| `globeTexture.ts` | The flat picture of My Collection's surface: every place drawn as a card (cover, title, artist; a playlist card |

### `src/components/feed/`

| File | What it is (first comment line in the file) |
|---|---|
| `FollowRow.tsx` | "New from people you follow" (Feed redesign 07/12): a row of the people I follow who posted in the last 24 hours. |
| `InlineComments.tsx` | Comments right under a post (Feed redesign 07/12, like Facebook): a comment bar, the two best threads, then |
| `LoopPost.tsx` | A post in the Feed, Loop layout (redesign 07/12): the music cover fills a tall rounded image; on it the author |

### `src/components/glass/`

| File | What it is (first comment line in the file) |
|---|---|
| `GlassLayer.tsx` | ONE canvas per tab / page that draws the refraction of every card glass in it (07/12). Before, every card had its |
| `Lens.tsx` | The refracting part of the glass: the background image (backdrop.tsx), sampled at this glass's screen position and |
| `autoLens.ts` | Turns refraction off by itself on a phone that keeps stuttering (07/12, Tyson: "a switch to turn refraction off for |
| `backdrop.tsx` | What the glass refracts (Tyson 05/12: refraction like the dock, without its white rim). |
| `backdropContext.ts` | Shared by backdrop.tsx (native only, draws the image) and Glass.tsx (everywhere, reads it). Type-only Skia import |
| `blurTarget.ts` | Android, Test glass "see-through dock" (16/12): the pages and the app background are wrapped in expo-blur's |
| `engine.ts` | Test switches for the glass (16/12, Android: 60 Hz phones went from ~56 fps on 1.3.0 to ~43 fps on 1.4.0 in the |
| `liquidEpoch.ts` | Real iOS Liquid Glass everywhere (material 'liquid', Tyson 05/12: "use the dock's glass on everything"). |
| `materials.ts` | Glass looks picked by Tyson from the 10-lens test page (05/12): 2, 3, 5, 6, 7, 8, 9 and 10. |
| `scrollContext.tsx` | The scroll offset of the list a glass sits in (Lens.tsx). Reading the glass's screen position with measure() while the |

### `src/components/kit/`

| File | What it is (first comment line in the file) |
|---|---|
| `ArtistCard.tsx` | Top artists card (Tyson 07/12, from the "Olivia Beits" reference): the artist's photo fills a tall card, the lower |
| `Blur.tsx` | The app's BlurView for layers behind and inside popups (11/12). Glass and Pop get the real blur; Dot and Material are |
| `CardDeck.tsx` | The card deck (Home redesign 07/12): a full-screen sheet over a blurred backdrop, the cards in a straight row |
| `Cookie.tsx` | Material's "cookie": a circle with a gently scalloped edge. Avatars and artist photos are cut to it in the Material |
| `DotMark.tsx` | Dot's one red dot (11/12): the style is black and white, and a single red dot marks what is "on" — the tab you are |
| `EdgeFade.tsx` | A sideways row that fades out at its left and right edges instead of being cut in a straight line (10/12, Tyson: |
| `FrostFill.tsx` | A light frosted fill (11/12, Tyson): one soft blur, a thin wash of the theme's glass colour and the theme's own glass |
| `HeroPager.tsx` | "For you" (Home redesign, the featured card of the Serene reference): one big card per page, swiped sideways, |
| `LibrarySwitch.tsx` | Library controls (07/12, from Tyson's references): |
| `MediaCard.tsx` | Tall cover card (Home redesign, Serene style, Tyson 07/12): the cover fills the card; a small line, the big title and |
| `PickCard.tsx` | Medium cover card for Playlist picks: the cover alone, title and subtitle under it (no tag on the cover since 10/12; |
| `ProfileHeroCard.tsx` | The profile card (Library and someone's profile, redesign 07/12): the cover photo fills the whole card and darkens |
| `RecentCard.tsx` | Small recently-played card: the cover alone, title and subtitle under it (no tag on the cover since 10/12; the kind |
| `SkinFill.tsx` | The fill of the two flat styles, Dot and Material (src/theme/skin.ts): one solid colour and, for Dot, a static |
| `notch.ts` | The profile card's outline with the notch cut from its bottom-right corner (09/12), as an SVG path: used as a mask by |
| `pill.ts` | Shared look for the small pills that sit on top of a cover image (owner / artist pill, "▶ Play", time). |
| `popupFill.ts` | Cards and buttons inside a frosted popup (11/12, Tyson): a clearly lighter fill than the popup itself, so a tile, |
| `ToonBlock.tsx` | Cartoon: the flat block with a thick lower edge. |
| `ToonSnow.tsx` | Cartoon: the snow lying on cards and pills, and the falling flakes. |
| `ToonTile.tsx` | Cartoon: tiles, icon badges. |

### `src/components/search/`

| File | What it is (first comment line in the file) |
|---|---|
| `SearchDiscover.tsx` | Search before typing (08/12, Tyson's approved side-rail mockup): |
| `SearchFocus.tsx` | Search while the field is focused and still empty (11/12, Tyson picked the two-column layout): recent searches in a |
| `SearchRail.tsx` | Search redesign (08/12, Tyson's approved side-rail mockup): a column of vertical tabs on the left of Search. |

### `src/data/`

| File | What it is (first comment line in the file) |
|---|---|
| `about.ts` | What the first-run questions collect (11/12, Tyson): country (required), age group and occupation (may be |
| `alex.ts` | Alex, the ZYX mascot (08/12): a glowing smoke orb with two pill eyes. The look is pre-rendered in 3D (Blender) as |
| `alexBrain.ts` | What Alex is doing right now (08/12, Tyson): he follows the listener's day and taste. |
| `alexEyes.ts` | What Alex's eyes do beyond blinking (09/12): |
| `appGate.ts` | Remote lock switch (app_gate table in Supabase, one row per channel: "beta" / "production" / "lab"). |
| `appIcons.ts` | App icon collection (Settings → App icon), via expo-alternate-app-icons (30/11/2026). |
| `applog.ts` | (comment in Vietnamese; read the file) |
| `auth.ts` | --------------------------------------------------------------------------- |
| `backup.ts` | (comment in Vietnamese; read the file) |
| `blackbox.ts` | BLACK BOX: makes sure the app's own log reaches Sentry when something goes wrong, without the user doing anything. |
| `channel.ts` | (comment in Vietnamese; read the file) |
| `collection.ts` | My Collection (10/12/2026, Tyson's idea): a globe covered in places for favourite songs and playlists. The globe is a |
| `community.ts` | (comment in Vietnamese; read the file) |
| `country.ts` | The listener's country (09/12, Tyson): picked in the account panel, next to the app language. Alex uses it to |
| `crashReports.ts` | Settings › "Send crash reports" (on by default). Off: nothing goes to Sentry — no crash reports, no black-box logs. |
| `db.ts` | --------------------------------------------------------------------------- |
| `deviceReport.ts` | Device health for the admin dashboard (27/11). With "Send diagnostics" on (the default), the app sends a small |
| `donations.ts` | Funding progress + public donation statement (04/12). Read-only: the app never writes to these tables |
| `downloads.ts` | (comment in Vietnamese; read the file) |
| `keptCollections.ts` | Albums and playlists from YouTube kept on the phone with their list of songs (23/12), so they open offline and Library knows which ones have downloaded songs |
| `files.ts` | (comment in Vietnamese; read the file) |
| `frameLayers.ts` | GENERATED from the Blender layer renders (blender/frames/flora_layers.py): do not edit by hand. |
| `frames.ts` | Avatar frames (08/12): decorative frames around the avatar, like Discord's avatar decorations — ONE transparent |
| `historyPause.ts` | Settings › Pause listening history: while on, played songs are not written to the play history. |
| `homeData.ts` | Data the Home blocks and the section pages (··· on a Home block) share: YouTube Music shelves loaded once and |
| `images.ts` | (comment in Vietnamese; read the file) |
| `library.ts` | (comment in Vietnamese; read the file) |
| `logShare.ts` | Settings › Log: copy / send one day's log, or email it straight to the developer (Supabase Edge Function "send-log", |
| `mock.ts` | — |
| `net.ts` | (comment in Vietnamese; read the file) |
| `notifications.ts` | In-app notifications (08/12, supabase/020_notifications.sql). Rows are written by database triggers (someone |
| `presence.ts` | Profile card extras (redesign 07/12), on Supabase (supabase/017_profile_presence.sql): |
| `profile.ts` | (comment in Vietnamese; read the file) |
| `rangeDownload.ts` | (comment in Vietnamese; read the file) |
| `readPosts.ts` | Posts the user has opened (the ticket is shown torn). Kept on this device only; the newest MAX ids are kept |
| `rooms.ts` | Music rooms (04/12), backed by Supabase (supabase/015_music_rooms.sql). |
| `shareLink.ts` | Playlist share links (feedback from snow_cloud, 05/12). For now plain zyx:// links (the scheme is already in the |
| `sharedSync.ts` | (comment in Vietnamese; read the file) |
| `social.ts` | --------------------------------------------------------------------------- |
| `streak.ts` | Listening streak (08/12): a day counts when at least one song was played that day (from the local play history), |
| `trending.ts` | (comment in Vietnamese; read the file) |
| `variant.ts` | Which app this is. ZYX Lab (the test app, app id ending in .zyx.lab — scripts/ci/lab-variant.js) shows things that |

### `src/debug/`

| File | What it is (first comment line in the file) |
|---|---|
| `FpsMeter.tsx` | Lab-only fps meter (11/12). Two numbers, refreshed twice a second, in a small box at the top-right: |
| `GlassLab.tsx` | GLASS LAB (beta debug only): for every glass material, the dock version (real iOS Liquid Glass) next to the |
| `bench.ts` | Lab-only scroll benchmark (11/12). Scrolling by hand gave numbers that could not be compared (each run a different |
| `perfFlags.ts` | Lab-only fps hunt (11/12, Tyson: Library feels stuck at ~40 fps even with frost everywhere). |
| `vinylFlags.ts` | (comment in Vietnamese; read the file) |

### `src/i18n/`

| File | What it is (first comment line in the file) |
|---|---|
| `index.ts` | (comment in Vietnamese; read the file) |
| `strings.ts` | (comment in Vietnamese; read the file) |

### `src/music/`

| File | What it is (first comment line in the file) |
|---|---|
| `audioPlayer.ts` | (comment in Vietnamese; read the file) |
| `genreCache.ts` | (comment in Vietnamese; read the file) |
| `lazy.ts` | (comment in Vietnamese; read the file) |
| `lyrics.ts` | (comment in Vietnamese; read the file) |
| `lyricTime.ts` | When every line and word of a lyric is sung: the user's edit, real word times, the guess. Pure |
| `polyfills.ts` | (comment in Vietnamese; read the file) |
| `recommend.ts` | Queue suggestions ("Suggested for you", 27/11): replaces the old radio, which asked YouTube Music for the |
| `soundcloudImport.ts` | Import a SoundCloud playlist or album (16/12). Like the Spotify import, nothing is played from SoundCloud: the phone |
| `spotifyImport.ts` | Import a Spotify playlist or album (28/11). Spotify's Web API no longer gives other people's playlists to small apps, |
| `ytCache.ts` | (comment in Vietnamese; read the file) |
| `ytmusic.ts` | (comment in Vietnamese; read the file) |
| `zing.ts` | (comment in Vietnamese; read the file) |

### `src/nav/`

| File | What it is (first comment line in the file) |
|---|---|
| `Nav.tsx` | (comment in Vietnamese; read the file) |
| `SwipeBack.tsx` | (comment in Vietnamese; read the file) |
| `homeEvents.ts` | Tiny emitter: the dock tells Home that its tab was pressed while Home was already open (scroll to top, like iOS apps do) |
| `lazyScreen.tsx` | A screen whose module is loaded the first time it is shown, not when the app starts (polish pass 08/12). |

### `src/player/`

| File | What it is (first comment line in the file) |
|---|---|
| `PlayerProvider.tsx` | (comment in Vietnamese; read the file) |
| `crossfade.ts` | (comment in Vietnamese; read the file) |
| `fxEngine.ts` | (comment in Vietnamese; read the file) |
| `sleepTimer.ts` | Sleep timer (feedback from Danvez, 05/12): stop the music after N minutes, or when the current song ends. |

### `src/screens/`

| File | What it is (first comment line in the file) |
|---|---|
| `AdminScreen.tsx` | Admin dashboard (27/11) — only reachable from Settings by the admin account (Supabase table "admins"; the server |
| `AlexScreen.tsx` | Alex customizer (08/12 design): big Alex on a coloured stage, a line he says about the choice, then three tabs — |
| `AppIconScreen.tsx` | Settings → App icon: pick the home screen icon from the collection built into the app (30/11/2026) |
| `ArtistScreen.tsx` | (comment in Vietnamese; read the file) |
| `AuthGate.tsx` | Preview of the first-run screens from the admin screen (nothing is signed in/out or saved) |
| `AuthScreen.tsx` | Sign-in screen (first launch, or after Sign out). 27/11: redesigned as the first welcome screen — Pop Lilac poster |
| `BordersScreen.tsx` | Profile borders (08/12): the listening streak and the borders it unlocks. Reached from the account drawer and from |
| `CollectionScreen.tsx` | (comment in Vietnamese; read the file) |
| `CreateRoomScreen.tsx` | Opening a room (redesign 10/12, Tyson's approved mock): one page, no steps. |
| `DockSettingsScreen.tsx` | Dock options, moved out of Settings (27/11) so Settings stays short: dock style, labels, |
| `EditProfileScreen.tsx` | Edit profile (09/12, Tyson's redesign "like Discord", approved mock): a page, not a sheet. On top the profile card |
| `FeedScreen.tsx` | (comment in Vietnamese; read the file) |
| `FireplacePlayer.tsx` | Player look Fireplace: the cartoon room behind a door. |
| `FramePlayer.tsx` | Player look Frame: square cover, time round it, three columns. |
| `GenreScreen.tsx` | (comment in Vietnamese; read the file) |
| `HaloPlayer.tsx` | "Halo" player look (12/12, Tyson). Settings → Player → Halo. Upright only; sideways falls back to the classic player. |
| `HomeEditScreen.tsx` | Settings → Edit Home (moved off the Home screen, Tyson 06/12): show / hide and reorder Home's sections |
| `HomeScreen.tsx` | room around a sideways row for the cards' shadows (see HRow) |
| `ImportScreen.tsx` | Import from Spotify (28/11) or SoundCloud (16/12): paste a public playlist / album link, ZYX looks up every song in |
| `LibraryScreen.tsx` | — |
| `LiveTabScreen.tsx` | The Live tab (redesign 10/12, Tyson's approved direction B "a lobby to pick a room"): |
| `LogOverview.tsx` | Settings › Log overview: the days that have a log, as a list (A) or a month calendar (B). |
| `LogScreen.tsx` | (comment in Vietnamese; read the file) |
| `MuseumScreen.tsx` | Your Museum (redesign 07/12; replaces the listening stats page): a month calendar of what you played. |
| `MyCollectionScreen.tsx` | My Collection (10/12/2026, Tyson's idea and approved HTML prototype): a globe that fills the screen, covered in cards |
| `NotificationsScreen.tsx` | Notifications (08/12, Tyson's approved mockup; redesigned the same night: glass circle buttons, the Library switch |
| `NowPlayingScreen.tsx` | (comment in Vietnamese; read the file) |
| `RoomScreen.tsx` | Music room page (redesign 10/12, Tyson's approved mock "6 with panes"): |
| `SearchScreen.tsx` | (comment in Vietnamese; read the file) |
| `SectionScreen.tsx` | A Home block's own page, opened by the "···" next to the block's title (Home redesign 07/12, approved board |
| `SettingsScreen.tsx` | One-colour line icon at the left of a settings row (design B, 10/12: the coloured squares read as a template). |
| `StatsScreen.tsx` | (comment in Vietnamese; read the file) |
| `SupportScreen.tsx` | Settings › Support ZYX (28/11): optional donations. Vietnam: the Vietcombank VietQR (same one as the README banner); |
| `ThemeStudioScreen.tsx` | Files as a source for the Photo / Video background (09/12): the picker is a native module added with that build; |
| `UserScreen.tsx` | (the old cover + identity block below is kept unused until the new card has been tried on phones) |
| `VinylPlayer.tsx` | (comment in Vietnamese; read the file) |
| `WrapScreen.tsx` | Wrap (15/12): the year in listening, told as a flight in seven story screens. Always drawn in Dot, whatever style |
| `openContext.ts` | Opening something from Home or a section page: a recent item opens its page (or plays, for a song), a mix |
| `searchFocus.ts` | (comment in Vietnamese; read the file) |

### `src/screens/onboarding/`

| File | What it is (first comment line in the file) |
|---|---|
| `AboutStep.tsx` | Welcome: a little about you (08/12) — age range, what you do, and when you listen. Three short pages after the |
| `Flow.tsx` | First-run flow (11/12, Tyson approved the mocks): Welcome → Language → Sign in → Country → Age group → Occupation. |
| `GenresStep.tsx` | Welcome 1/3: genres fall into a pile with real physics (matter-js), like the reference: outlined pills, tap to fill, |
| `InsideStep.tsx` | Welcome 2/3: "What's inside" — stacked colour bands (masterclass categories style). One band is open at a time |
| `LookStep.tsx` | Welcome 3/3: pick the look — the app's own two kinds, Default (glass themes) and Pop (8 Pop themes). |
| `NeedleStep.tsx` | Last welcome screen: "Drop the needle". 27/11 v2: a flat, top-down turntable (like the reference Tyson sent), |
| `Onboarding.tsx` | Welcome screens after sign-in (27/11): genres → about you (08/12) → what's inside → pick your look → drop the needle. |
| `kit.tsx` | Shared pieces for the welcome screens (27/11): Pop Lilac colours, poster headline, chunky buttons, a vinyl record. |

### `src/theme/`

| File | What it is (first comment line in the file) |
|---|---|
| `ThemeProvider.tsx` | (comment in Vietnamese; read the file) |
| `ThemeTransition.tsx` | (comment in Vietnamese; read the file) |
| `a11y.ts` | The system's "Reduce Transparency" and "Increase Contrast" switches (iOS), read once and kept up to date. |
| `accents.ts` | Button colour (07/12): the Default (glass) themes no longer carry their own accent on the tile; the user picks one |
| `coverGradient.ts` | (comment in Vietnamese; read the file) |
| `coverTint.ts` | (comment in Vietnamese; read the file) |
| `defaultTheme.ts` | (comment in Vietnamese; read the file) |
| `deviceRegion.ts` | The country set on the phone (Settings → General → Language & Region), used as the first Trending region for |
| `fonts.ts` | Display font for Pop titles: Archivo Black weight (900) at width 118, made as one static file from the |
| `motion.ts` | One motion vocabulary for the whole app (polish pass 08/12). Before this, every file carried its own copy of the |
| `pop.ts` | Pop style (neo-brutalism, approved 27/11): flat colours, thick ink outlines, hard offset shadows, no blur. |
| `presets.ts` | (comment in Vietnamese; read the file) |
| `skin.ts` | Dot and Material (11/12): two flat styles next to Glass and Pop. No background photo, no blur, no refraction — every |
| `smokeTones.ts` | (comment in Vietnamese; read the file) |
| `toonCover.ts` | Cartoon: a card colour from a cover picture. |
| `types.ts` | (comment in Vietnamese; read the file) |

### `src/theme/effects/`

| File | What it is (first comment line in the file) |
|---|---|
| `Ambient.tsx` | (comment in Vietnamese; read the file) |
| `EffectOverlay.tsx` | (comment in Vietnamese; read the file) |
| `beans.ts` | (comment in Vietnamese; read the file) |
| `discImage.ts` | (comment in Vietnamese; read the file) |
| `leaves.ts` | (comment in Vietnamese; read the file) |
| `ocean.ts` | (comment in Vietnamese; read the file) |
| `scenes.ts` | (comment in Vietnamese; read the file) |
| `shaders.ts` | (comment in Vietnamese; read the file) |
| `smoke.ts` | (comment in Vietnamese; read the file) |
| `snowflakes.ts` | (comment in Vietnamese; read the file) |
| `starry.ts` | (comment in Vietnamese; read the file) |


## Lyric tools (2026-12-28)

| File | What |
|---|---|
| `src/components/lyrics/host.tsx` | Opens the two tools beside the app |
| `src/components/lyrics/clock.ts` | The song's clock for them |
| `src/components/lyrics/Timeline.tsx` | The time line of Edit lyrics |
| `src/components/lyrics/parts.tsx` | Shared parts |
| `src/screens/LyricEditScreen.tsx`, `LyricTimeScreen.tsx` | The two screens |
| `src/data/lyricEdits.ts` | Keeps and syncs the edits |
| `supabase/027_lyric_edits.sql` | Table `lyric_edits`, functions `save_lyric_edit`, `my_lyric_edits` |
