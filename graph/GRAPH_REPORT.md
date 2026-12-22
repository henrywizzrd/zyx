# Graph Report - code  (2026-12-23)

## Corpus Check
- 317 files · ~436,067 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4081 nodes · 14521 edges · 148 communities (130 shown, 18 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 96 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Text
- ref_react
- WrapScreen.tsx
- LoopPost.tsx
- Ambient.tsx
- EditProfileScreen.tsx
- FloatingDock.tsx
- skin.ts
- useTheme
- LibraryScreen.tsx
- ref_react_native
- NowPlayingScreen.tsx
- appIcons.ts
- AppleDock.tsx
- Nav.tsx
- FireplacePlayer.tsx
- Flow.tsx
- alex.ts
- ThemeStudioScreen.tsx
- EffectOverlay.tsx
- collection.ts
- BeachPlayer.tsx
- HomeScreen.tsx
- fxEngine.ts
- ThemeProvider.tsx
- Glass.tsx
- PlayerProvider.tsx
- rooms.ts
- MomentsSection.tsx
- SoundSheet.tsx
- RoomScreen.tsx
- LogScreen.tsx
- log
- 015_music_rooms.sql
- currentAccount
- db.ts
- frames.ts
- useContentInsets
- SearchScreen.tsx
- spotifyImport.ts
- FramePlayer.tsx
- downloads.ts
- auth.ts
- AlexMessage.tsx
- ProfileHeroCard.tsx
- SectionScreen.tsx
- useNav
- audioPlayer.ts
- ActionSheet.tsx
- perfFlags.ts
- audio
- HaloPlayer.tsx
- SearchDiscover.tsx
- VinylPlayer
- public.profiles
- types.ts
- LyricsView.tsx
- applog.ts
- kit.tsx
- AccountDrawer.tsx
- LookStep.tsx
- soundcloudImport.ts
- deviceReport.ts
- coverTint.ts
- SettingsScreen.tsx
- ytmusic.ts
- ytmusic
- CollectionScreen
- SupportScreen.tsx
- AlexBubble.tsx
- Tap.tsx
- lyrics.ts
- AvatarFrame.tsx
- kvSet
- GlassLayer.tsx
- ReactButton.tsx
- NotificationsScreen.tsx
- trending-sync/index.ts
- Alex.tsx
- Recent
- AppleDock
- BordersScreen.tsx
- EqualizerPanel.tsx
- SpaceLyrics.tsx
- homeData.ts
- lab-publish.js
- SettingsLook.tsx
- public.note_player_wanted
- appGate.ts
- GenresStep.tsx
- TicketPost.tsx
- backup.ts
- FileCache
- 001_init.sql
- player-cache.mjs
- Lens.tsx
- presence.ts
- AlexFlat.tsx
- liquidEpoch.ts
- getPlaylists
- createPlaylist
- 020_notifications.sql
- AlexScreen.tsx
- lastThumb
- InsideStep.tsx
- getBrowseSession
- AccountDrawer
- AppIconScreen
- ref_fs
- GlassLab.tsx
- hapticTick
- Onboarding.tsx
- android-signing.js
- AppIconScreen.tsx
- MuseumScreen
- walk
- android-release-tuning.js
- DetentSlider
- HallPanel
- smokeTones.ts
- public
- ref_react_native_async_storage_async_storage
- lab-prune.js
- net.ts
- FxSource
- VinylProps
- Ctx
- LiveTabScreen
- discImage.ts
- public.reposts
- 018_comment_threads.sql
- Bridge
- build-number.js
- Props
- EditHome
- Props
- 007_trending.sql
- 014_donations.sql
- NativeIcons
- polyfills.ts
- useThrottle
- 010_app_gate.sql
- public.set_room_cover

## God Nodes (most connected - your core abstractions)
1. `Text()` - 350 edges
2. `useTheme()` - 303 edges
3. `Tap()` - 264 edges
4. `useT()` - 223 edges
5. `log()` - 144 edges
6. `SmartImage()` - 97 edges
7. `kvSet()` - 97 edges
8. `kvGet()` - 92 edges
9. `useNav()` - 90 edges
10. `LibraryScreen()` - 85 edges

## Surprising Connections (you probably didn't know these)
- `set()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/Slider.tsx → src/components/haptics.ts
- `clear()` --indirect_call--> `clearLog()`  [INFERRED]
  src/screens/LogScreen.tsx → src/data/applog.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `row()` --calls--> `Text()`  [EXTRACTED]
  src/components/AccountDrawer.tsx → src/components/T.tsx
- `AppleDock()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/haptics.ts

## Import Cycles
- 2-file cycle: `src/components/AccountDrawer.tsx -> src/components/StreakAvatar.tsx -> src/components/AccountDrawer.tsx`
- 2-file cycle: `src/theme/ThemeProvider.tsx -> src/theme/fonts.ts -> src/theme/ThemeProvider.tsx`
- 2-file cycle: `src/data/applog.ts -> src/data/blackbox.ts -> src/data/applog.ts`
- 2-file cycle: `src/components/Cover.tsx -> src/data/downloads.ts -> src/components/Cover.tsx`
- 2-file cycle: `src/components/AppleDock.tsx -> src/components/FloatingDock.tsx -> src/components/AppleDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/TabIcon.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/ZyxDock.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/glass/GlassLayer.tsx -> src/components/glass/Lens.tsx -> src/components/glass/GlassLayer.tsx`
- 3-file cycle: `src/components/ActionSheet.tsx -> src/components/PostComposer.tsx -> src/components/PostCard.tsx -> src/components/ActionSheet.tsx`

## Communities (148 total, 18 thin omitted)

### Community 0 - "Text"
Cohesion: 0.04
Nodes (98): DrawerPush(), ActionRow(), titleBar(), BentoTile(), ChipsRow(), InputBody(), AlexPopup(), AppGateLock() (+90 more)

### Community 1 - "ref_react"
Cohesion: 0.04
Nodes (49): Airplay, airplay(), DarkGlass(), PRESETS, Route, STOPS, styles, subs (+41 more)

### Community 2 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (80): open(), WrapData, artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf() (+72 more)

### Community 3 - "LoopPost.tsx"
Cohesion: 0.07
Nodes (69): useActionSheet(), CommentsPopup(), load(), remove(), send(), styles, cache, InlineComments() (+61 more)

### Community 4 - "Ambient.tsx"
Cohesion: 0.07
Nodes (69): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+61 more)

### Community 6 - "EditProfileScreen.tsx"
Cohesion: 0.06
Nodes (64): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+56 more)

### Community 7 - "FloatingDock.tsx"
Cohesion: 0.05
Nodes (59): DropPreview(), DockIcon(), FloatingDock(), Origin, PlayerItem(), styles, withAlpha(), solidShadow() (+51 more)

### Community 8 - "skin.ts"
Cohesion: 0.05
Nodes (52): EASE, KEY, ORDER, styles, EDGE, styles, SkinFill(), SkinKind (+44 more)

### Community 9 - "useTheme"
Cohesion: 0.08
Nodes (53): BackdropBlur(), CreateRoomPopup(), myPlaylists(), squareRadius(), HOME_TAB_ORDER, HomeBento, HomeTabId, HomeTabTiles() (+45 more)

### Community 10 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (48): CenterItem, CenterMenu(), styles, PLANE_D, FollowerStack(), styles, GlassNow(), TabIcon() (+40 more)

### Community 11 - "ref_react_native"
Cohesion: 0.09
Nodes (38): Cover(), SmartImage(), ARTIST_W, ArtistCard(), styles, DeckItem, SPRING, styles (+30 more)

### Community 12 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (49): useSheetOpen(), useBounce(), subscribeOpen(), useQueueOpen(), cache, render(), VectorIcon(), VectorOp (+41 more)

### Community 14 - "AppleDock.tsx"
Cohesion: 0.06
Nodes (45): AM, amBottom(), amEndPadding(), Cell(), lastRef, LENS, SNAP, SQUISH (+37 more)

### Community 15 - "Nav.tsx"
Cohesion: 0.05
Nodes (43): Cam, cam(), QrScannerHost(), Scanner(), add(), btn(), onCode(), styles (+35 more)

### Community 16 - "FireplacePlayer.tsx"
Cohesion: 0.05
Nodes (36): readTime(), fireDoor, fireSolo, getLiveRate(), BACK, BLOWN, candle(), CandleFlame() (+28 more)

### Community 17 - "Flow.tsx"
Cohesion: 0.09
Nodes (50): choose(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout() (+42 more)

### Community 18 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 19 - "ThemeStudioScreen.tsx"
Cohesion: 0.05
Nodes (40): flake(), ThemeArt(), tile(), face(), NEON_COLORS, rgbHex(), SHOWN_PRESETS, skinShadow() (+32 more)

### Community 20 - "EffectOverlay.tsx"
Cohesion: 0.07
Nodes (44): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+36 more)

### Community 21 - "collection.ts"
Cohesion: 0.07
Nodes (32): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+24 more)

### Community 22 - "BeachPlayer.tsx"
Cohesion: 0.06
Nodes (40): MaskedView, QueueSheet(), row(), useSoundSheet(), useFxMode(), useFxSpeed(), BeachScene, buildBeach() (+32 more)

### Community 23 - "HomeScreen.tsx"
Cohesion: 0.08
Nodes (43): useDockCollapse(), EdgeFade(), MaskedView, HEADER_SIDE, MaskedView, ScrollEdge(), TabHeader(), Star() (+35 more)

### Community 24 - "fxEngine.ts"
Cohesion: 0.05
Nodes (43): Api, Buf, buildChain(), buildEq(), cacheDir(), chainKey(), Ctx, eq (+35 more)

### Community 25 - "ThemeProvider.tsx"
Cohesion: 0.08
Nodes (42): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+34 more)

### Community 26 - "Glass.tsx"
Cohesion: 0.06
Nodes (35): Freeze(), Pending, Suspender(), AG, AppleGlass(), ArtSlab(), BlurTargetCtx, InsideBlurTargetCtx (+27 more)

### Community 27 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (41): bigThumb(), bgStats, PlayContext, localUri(), artistKey(), GENRE_QUERY, genreCache, genreQuery() (+33 more)

### Community 28 - "rooms.ts"
Cohesion: 0.10
Nodes (45): create(), send(), open(), myPosition(), RoomSync(), Sync(), Active, activeSubs (+37 more)

### Community 29 - "MomentsSection.tsx"
Cohesion: 0.07
Nodes (42): dayFor(), FREE, GRADS, MomentsSection(), OFFICE, saved(), Slot, slotNow() (+34 more)

### Community 30 - "SoundSheet.tsx"
Cohesion: 0.09
Nodes (41): AudioModeHost(), MenuPop(), openAudioMode(), Piece(), setShown(), SheetIn(), Stack(), close() (+33 more)

### Community 31 - "RoomScreen.tsx"
Cohesion: 0.09
Nodes (39): landDockStrip(), Avatar(), colorFor(), PeoplePopup(), fmtCount(), HostChip(), LiveArt(), LiveBadge() (+31 more)

### Community 32 - "LogScreen.tsx"
Cohesion: 0.07
Nodes (39): fmtTime(), getLog(), KEEP_DAYS, LogLine, LogTag, logToText(), pad(), blackBoxSnapshot() (+31 more)

### Community 33 - "log"
Cohesion: 0.08
Nodes (37): open(), release(), AppUpdater(), musicBusy(), stopMusic(), beginMotion(), endMotion(), endMotionAny() (+29 more)

### Community 34 - "015_music_rooms.sql"
Cohesion: 0.12
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 35 - "currentAccount"
Cohesion: 0.10
Nodes (37): PlaylistRows(), AttachPicker(), row(), section(), tabBtn(), ComposerHost(), composerListeners, entryToAttach() (+29 more)

### Community 36 - "db.ts"
Cohesion: 0.09
Nodes (36): myTracks(), songItems(), ContextKind, DB, getArtistListening(), getDownloadedTracks(), getHoursThisMonth(), getLikedTracks() (+28 more)

### Community 37 - "frames.ts"
Cohesion: 0.05
Nodes (12): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FREE_FRAMES, IMG (+4 more)

### Community 38 - "useContentInsets"
Cohesion: 0.14
Nodes (30): useContentInsets(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), Seg(), styles (+22 more)

### Community 39 - "SearchScreen.tsx"
Cohesion: 0.10
Nodes (31): useFrame(), Stagger(), Fn, onSearchFocusRequest(), takePeopleRequest(), addHistory(), cached(), fmtLong() (+23 more)

### Community 40 - "spotifyImport.ts"
Cohesion: 0.09
Nodes (35): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+27 more)

### Community 41 - "FramePlayer.tsx"
Cohesion: 0.10
Nodes (32): Backdrop, css(), EASY, fmt(), FrameNowPlaying(), small(), tile(), Hsl (+24 more)

### Community 42 - "downloads.ts"
Cohesion: 0.11
Nodes (34): getDownloads(), setDownload(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey() (+26 more)

### Community 43 - "auth.ts"
Cohesion: 0.14
Nodes (32): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+24 more)

### Community 44 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (32): AlexButton(), AlexMessageHost(), dismiss(), end(), play(), close(), emit(), Kind (+24 more)

### Community 45 - "ProfileHeroCard.tsx"
Cohesion: 0.10
Nodes (30): SwayLayer(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+22 more)

### Community 46 - "SectionScreen.tsx"
Cohesion: 0.12
Nodes (27): cacheGet(), getTopArtists(), isSaved(), setSaved(), useDbVersion(), artistRefKey(), findArtist(), useRemote() (+19 more)

### Community 47 - "useNav"
Cohesion: 0.14
Nodes (29): FollowRow, Person, PersonPopup(), styles, feedKey(), rankPage(), score(), useFeed() (+21 more)

### Community 48 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (24): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+16 more)

### Community 49 - "ActionSheet.tsx"
Cohesion: 0.08
Nodes (25): ActionSheetProvider(), goArtist(), renderBody(), songActions(), Colors, Content, CustomBody, ExtraAction (+17 more)

### Community 50 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 51 - "audio"
Cohesion: 0.19
Nodes (29): audio(), applyEq(), applyMode(), bufferSource(), catchUp(), context(), crossfadeSource(), dropSource() (+21 more)

### Community 52 - "HaloPlayer.tsx"
Cohesion: 0.10
Nodes (24): Slider(), set(), useProgress(), ACircle, APath, DotGrid(), fmt(), HALO_BGS (+16 more)

### Community 53 - "SearchDiscover.tsx"
Cohesion: 0.11
Nodes (23): Discover, Item, loadTaste(), styles, Tab, TABS, useDiscover(), RAIL_W (+15 more)

### Community 54 - "VinylPlayer"
Cohesion: 0.12
Nodes (28): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), CloseZone(), AnimatedSvgCircle (+20 more)

### Community 55 - "public.profiles"
Cohesion: 0.16
Nodes (25): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+17 more)

### Community 56 - "types.ts"
Cohesion: 0.11
Nodes (27): GlassMaterial, LensMaterial, en, Language, LANGUAGES, StringKey, vi, AccentId (+19 more)

### Community 57 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (28): markRender(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+20 more)

### Community 58 - "applog.ts"
Cohesion: 0.16
Nodes (26): activeAt, blackBox(), chunkKey(), clearLog(), crumbs, dayOf(), flushLog(), getDayLines() (+18 more)

### Community 59 - "kit.tsx"
Cohesion: 0.10
Nodes (21): DOT_D, DOT_L, DotPal, OB, styles, styles, CONDENSED_FONT, DISPLAY_FONT (+13 more)

### Community 60 - "AccountDrawer.tsx"
Cohesion: 0.10
Nodes (23): DOT_WELL_DARK, drawerDim, drawerShift, Icon, openAccountDrawer(), pushSubs, Shimmer(), styles (+15 more)

### Community 61 - "LookStep.tsx"
Cohesion: 0.14
Nodes (23): MomentId, AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES (+15 more)

### Community 62 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 63 - "deviceReport.ts"
Cohesion: 0.15
Nodes (19): DayMeta, crashReportsOn(), setCrashReports(), subs, useCrashReports(), DayHealth, installDeviceReport(), reportDevice() (+11 more)

### Community 64 - "coverTint.ts"
Cohesion: 0.12
Nodes (22): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+14 more)

### Community 65 - "SettingsScreen.tsx"
Cohesion: 0.14
Nodes (19): GlassScroll(), useRenderProbe(), EnterFrom, useRotateEnter(), SplitPane(), useSession(), apply(), listeners (+11 more)

### Community 66 - "ytmusic.ts"
Cohesion: 0.09
Nodes (22): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+14 more)

### Community 67 - "ytmusic"
Cohesion: 0.13
Nodes (22): play(), prefetchThumbs(), cachedGenre(), GENRE_CARD, inflight, key(), loadGenre(), mem (+14 more)

### Community 68 - "CollectionScreen"
Cohesion: 0.11
Nodes (22): changed(), deletePlaylist(), removeFromPlaylist(), renamePlaylist(), reorderLiked(), reorderPlaylist(), setPlaylistCover(), setPlaylistPublic() (+14 more)

### Community 69 - "SupportScreen.tsx"
Cohesion: 0.14
Nodes (18): build(), Donation, fetchFunding(), Funding, Milestone, num(), opt(), readFundingCache() (+10 more)

### Community 70 - "AlexBubble.tsx"
Cohesion: 0.15
Nodes (18): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+10 more)

### Community 71 - "Tap.tsx"
Cohesion: 0.09
Nodes (18): clamp(), CoverCropper(), band(), done(), draw(), CropRect, SPRING, styles (+10 more)

### Community 72 - "lyrics.ts"
Cohesion: 0.16
Nodes (18): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+10 more)

### Community 73 - "AvatarFrame.tsx"
Cohesion: 0.16
Nodes (21): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+13 more)

### Community 74 - "kvSet"
Cohesion: 0.20
Nodes (19): noteJank(), comment(), openPost(), kvGet(), kvSet(), isPostRead(), load(), markPostRead() (+11 more)

### Community 75 - "GlassLayer.tsx"
Cohesion: 0.14
Nodes (16): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+8 more)

### Community 76 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 77 - "NotificationsScreen.tsx"
Cohesion: 0.15
Nodes (20): LIVE_RED, fetchNotifications(), markAllRead(), refreshUnread(), sb(), Filter, FILTERS, inFilter() (+12 more)

### Community 78 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 79 - "Alex.tsx"
Cohesion: 0.18
Nodes (14): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+6 more)

### Community 80 - "Recent"
Cohesion: 0.12
Nodes (13): CardDeck(), onHomeReselect(), onTabShown(), RequestableTab, shownSubs, subs, tabSubs, MyPlaylists() (+5 more)

### Community 81 - "AppleDock"
Cohesion: 0.14
Nodes (12): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), DOCK_SPRING, dockCollapse (+4 more)

### Community 82 - "BordersScreen.tsx"
Cohesion: 0.24
Nodes (16): AvatarFrame(), Count(), DOT_RED(), BORDER_COLORS, RingAvatar(), StreakAvatar(), styles, noteStreak() (+8 more)

### Community 83 - "EqualizerPanel.tsx"
Cohesion: 0.18
Nodes (16): BandZone(), set(), EqualizerPanel(), hz(), styles, tick(), EQ_FREQS, EQ_MAX (+8 more)

### Community 84 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 85 - "homeData.ts"
Cohesion: 0.18
Nodes (15): ArtistRef, charts(), loadTrending(), loadTrendingIn(), RANGE_MATCH, remote, TrendingData, TTL (+7 more)

### Community 86 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 87 - "SettingsLook.tsx"
Cohesion: 0.21
Nodes (16): DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview(), styles, ThemePreview() (+8 more)

### Community 88 - "public.note_player_wanted"
Cohesion: 0.17
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 89 - "appGate.ts"
Cohesion: 0.18
Nodes (13): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, OPEN (+5 more)

### Community 90 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 91 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 92 - "backup.ts"
Cohesion: 0.24
Nodes (15): CHECKED(), collectionBridge, HASH(), hashOf(), markBackupDirty(), restore(), restoreShared(), sb() (+7 more)

### Community 93 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 94 - "001_init.sql"
Cohesion: 0.17
Nodes (10): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.library_backups, public.my_about(), public.set_about() (+2 more)

### Community 95 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 96 - "Lens.tsx"
Cohesion: 0.19
Nodes (12): useGlassLayer(), getEffect(), Lens(), lensAvailable(), PEAK, GLASS_MATERIALS, GLASS_TYPES, LENS (+4 more)

### Community 97 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 98 - "AlexFlat.tsx"
Cohesion: 0.21
Nodes (10): Alex(), Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade() (+2 more)

### Community 99 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 100 - "getPlaylists"
Cohesion: 0.22
Nodes (13): albumItems(), playlistItems(), dbVersion(), getLikedIds(), getPlaylists(), getSaved(), subscribeDb(), getLibrary() (+5 more)

### Community 101 - "createPlaylist"
Cohesion: 0.20
Nodes (14): alexReact(), addToPlaylist(), createPlaylist(), newId(), recordPlay(), saveTrack(), setLiked(), setPlaylistDescription() (+6 more)

### Community 102 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 103 - "AlexScreen.tsx"
Cohesion: 0.15
Nodes (12): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid, setAlexLook(), pick() (+4 more)

### Community 104 - "lastThumb"
Cohesion: 0.26
Nodes (13): albumPlaylistId(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf() (+5 more)

### Community 105 - "InsideStep.tsx"
Cohesion: 0.22
Nodes (12): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+4 more)

### Community 106 - "getBrowseSession"
Cohesion: 0.23
Nodes (12): getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getSuggestions(), getYTLyrics() (+4 more)

### Community 107 - "AccountDrawer"
Cohesion: 0.29
Nodes (8): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile()

### Community 108 - "AppIconScreen"
Cohesion: 0.31
Nodes (11): applyOnLeave(), currentAppIcon(), nativeIcon(), setAppIcon(), wordIconId(), AppIconScreen(), iconTile(), nameOf() (+3 more)

### Community 109 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 110 - "GlassLab.tsx"
Cohesion: 0.33
Nodes (9): liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest() (+1 more)

### Community 111 - "hapticTick"
Cohesion: 0.36
Nodes (9): H, h(), hapticPress(), hapticSnap(), hapticTick(), haptic(), add(), onHold() (+1 more)

### Community 112 - "Onboarding.tsx"
Cohesion: 0.25
Nodes (6): Vinyl(), NeedleStep(), afterLanding(), FAV_GENRES_KEY, ONBOARDED_KEY, Onboarding()

### Community 113 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 114 - "AppIconScreen.tsx"
Cohesion: 0.22
Nodes (8): AppIcon, appIconPending(), PARTNER_ICONS, WORD_COLORS, WORD_SHAPES, WordColor, WordShape, styles

### Community 115 - "MuseumScreen"
Cohesion: 0.33
Nodes (9): getListeningStreak(), getMuseumMonth(), capKey(), dayKey(), MuseumScreen(), cell(), fmtMin(), pickFor() (+1 more)

### Community 116 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 117 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 118 - "DetentSlider"
Cohesion: 0.29
Nodes (3): DetentSlider(), follow(), nearest()

### Community 119 - "HallPanel"
Cohesion: 0.29
Nodes (6): HallPanel(), tick(), Zone(), set(), setHallLevel(), useHall()

### Community 120 - "smokeTones.ts"
Cohesion: 0.32
Nodes (7): hex(), hexToRgb01(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), to255()

### Community 121 - "public"
Cohesion: 0.25
Nodes (4): public.handle_new_user(), public.set_username(), public.change_username(), public.user_by_username()

### Community 122 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.38
Nodes (6): getAudio(), getAudioOnce(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 123 - "lab-prune.js"
Cohesion: 0.29
Nodes (3): { createClient }, db, fs

### Community 124 - "net.ts"
Cohesion: 0.43
Nodes (5): checkNetwork(), isOnline(), listeners, schedule(), set()

### Community 128 - "LiveTabScreen"
Cohesion: 0.47
Nodes (5): LiveTabScreen(), askCode(), goLive(), join(), open()

### Community 129 - "discImage.ts"
Cohesion: 0.40
Nodes (5): build(), discImage(), discPad, mem, pending

### Community 130 - "public.reposts"
Cohesion: 0.53
Nodes (5): public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 131 - "018_comment_threads.sql"
Cohesion: 0.47
Nodes (5): comment_likes_user, post_comments_parent, post_comments_same_post, public.comment_likes, public.post_comments_same_post()

### Community 133 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 137 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 138 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **18 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `ref_react`, `LoopPost.tsx`, `EditProfileScreen.tsx`, `FloatingDock.tsx`, `skin.ts`, `useTheme`, `LibraryScreen.tsx`, `ref_react_native`, `NowPlayingScreen.tsx`, `AppleDock.tsx`, `Nav.tsx`, `FireplacePlayer.tsx`, `Flow.tsx`, `ThemeStudioScreen.tsx`, `BeachPlayer.tsx`, `HomeScreen.tsx`, `MomentsSection.tsx`, `SoundSheet.tsx`, `RoomScreen.tsx`, `LogScreen.tsx`, `currentAccount`, `useContentInsets`, `SearchScreen.tsx`, `FramePlayer.tsx`, `auth.ts`, `AlexMessage.tsx`, `ProfileHeroCard.tsx`, `SectionScreen.tsx`, `useNav`, `ActionSheet.tsx`, `perfFlags.ts`, `HaloPlayer.tsx`, `SearchDiscover.tsx`, `VinylPlayer`, `LyricsView.tsx`, `kit.tsx`, `AccountDrawer.tsx`, `LookStep.tsx`, `SettingsScreen.tsx`, `ytmusic`, `CollectionScreen`, `SupportScreen.tsx`, `AlexBubble.tsx`, `Tap.tsx`, `ReactButton.tsx`, `NotificationsScreen.tsx`, `Recent`, `AppleDock`, `BordersScreen.tsx`, `EqualizerPanel.tsx`, `SpaceLyrics.tsx`, `SettingsLook.tsx`, `GenresStep.tsx`, `TicketPost.tsx`, `AlexScreen.tsx`, `InsideStep.tsx`, `AccountDrawer`, `AppIconScreen`, `GlassLab.tsx`, `Onboarding.tsx`, `AppIconScreen.tsx`, `MuseumScreen`, `HallPanel`, `LiveTabScreen`, `EditHome`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.04487989886219975 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `Text`, `ref_react`, `WrapScreen.tsx`, `LoopPost.tsx`, `Ambient.tsx`, `EditProfileScreen.tsx`, `FloatingDock.tsx`, `skin.ts`, `LibraryScreen.tsx`, `ref_react_native`, `NowPlayingScreen.tsx`, `AppleDock.tsx`, `Nav.tsx`, `Flow.tsx`, `ThemeStudioScreen.tsx`, `EffectOverlay.tsx`, `BeachPlayer.tsx`, `HomeScreen.tsx`, `ThemeProvider.tsx`, `Glass.tsx`, `PlayerProvider.tsx`, `MomentsSection.tsx`, `SoundSheet.tsx`, `RoomScreen.tsx`, `LogScreen.tsx`, `log`, `currentAccount`, `useContentInsets`, `SearchScreen.tsx`, `AlexMessage.tsx`, `ProfileHeroCard.tsx`, `SectionScreen.tsx`, `useNav`, `ActionSheet.tsx`, `HaloPlayer.tsx`, `SearchDiscover.tsx`, `kit.tsx`, `AccountDrawer.tsx`, `SettingsScreen.tsx`, `ytmusic`, `CollectionScreen`, `SupportScreen.tsx`, `AlexBubble.tsx`, `Tap.tsx`, `NotificationsScreen.tsx`, `Recent`, `AppleDock`, `BordersScreen.tsx`, `SettingsLook.tsx`, `TicketPost.tsx`, `AlexScreen.tsx`, `AccountDrawer`, `AppIconScreen`, `Onboarding.tsx`, `AppIconScreen.tsx`, `MuseumScreen`, `LiveTabScreen`, `EditHome`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.04467084639498432 - nodes in this community are weakly interconnected._
- **Why does `useT()` connect `Text` to `ref_react`, `LoopPost.tsx`, `EditProfileScreen.tsx`, `FloatingDock.tsx`, `skin.ts`, `useTheme`, `LibraryScreen.tsx`, `ref_react_native`, `NowPlayingScreen.tsx`, `AppleDock.tsx`, `Nav.tsx`, `FireplacePlayer.tsx`, `Flow.tsx`, `ThemeStudioScreen.tsx`, `BeachPlayer.tsx`, `HomeScreen.tsx`, `MomentsSection.tsx`, `SoundSheet.tsx`, `RoomScreen.tsx`, `LogScreen.tsx`, `log`, `currentAccount`, `useContentInsets`, `SearchScreen.tsx`, `FramePlayer.tsx`, `auth.ts`, `AlexMessage.tsx`, `SectionScreen.tsx`, `useNav`, `ActionSheet.tsx`, `HaloPlayer.tsx`, `SearchDiscover.tsx`, `VinylPlayer`, `LyricsView.tsx`, `AccountDrawer.tsx`, `SettingsScreen.tsx`, `ytmusic`, `CollectionScreen`, `SupportScreen.tsx`, `AlexBubble.tsx`, `Tap.tsx`, `NotificationsScreen.tsx`, `Recent`, `AppleDock`, `BordersScreen.tsx`, `EqualizerPanel.tsx`, `SettingsLook.tsx`, `AlexScreen.tsx`, `AccountDrawer`, `AppIconScreen`, `AppIconScreen.tsx`, `MuseumScreen`, `HallPanel`, `LiveTabScreen`, `EditHome`?**
  _High betweenness centrality (0.041) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06670584778136938 - nodes in this community are weakly interconnected._
- **Should `LoopPost.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06518987341772152 - nodes in this community are weakly interconnected._