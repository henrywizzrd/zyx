# Graph Report - code  (2026-12-19)

## Corpus Check
- 306 files · ~397,473 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 3794 nodes · 13531 edges · 155 communities (134 shown, 21 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 86 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- ref_react
- WrapScreen.tsx
- HomeScreen.tsx
- Text
- usePlayerPick
- fxEngine.ts
- alex.ts
- RoomsPanel.tsx
- FloatingDock.tsx
- PlayerTransition.tsx
- appIcons.ts
- AudioModeSheet.tsx
- VinylPlayer.tsx
- LibraryScreen.tsx
- LookStep.tsx
- SettingsScreen.tsx
- db.ts
- CollectionScreen.tsx
- SearchDiscover.tsx
- Nav.tsx
- ActionSheet.tsx
- community.ts
- ThemeProvider.tsx
- NowPlayingScreen.tsx
- PlayerProvider.tsx
- 015_music_rooms.sql
- SmartImage
- Flow.tsx
- Glass.tsx
- kvGet
- SpaceLyrics.tsx
- SearchScreen.tsx
- kit.tsx
- AlexMessage.tsx
- frames.ts
- audioPlayer.ts
- useT
- Ambient.tsx
- Alex.tsx
- ThemeStudioScreen.tsx
- spotifyImport.ts
- rooms.ts
- downloads.ts
- perfFlags.ts
- ytmusic.ts
- auth.ts
- LyricsView.tsx
- public.profiles
- LoopPost.tsx
- useTheme
- StreakAvatar.tsx
- applog.ts
- UserScreen.tsx
- HaloPlayer.tsx
- ytmusic
- PostComposer.tsx
- types.ts
- RoomScreen.tsx
- soundcloudImport.ts
- EffectOverlay.tsx
- SupportScreen.tsx
- EditProfileScreen.tsx
- PostCard.tsx
- deviceReport.ts
- AlexBubble.tsx
- backdrop.tsx
- AvatarFrame.tsx
- CardFrame.tsx
- ZyxDock
- ReactButton.tsx
- useScreenSize
- LogScreen.tsx
- GlassLayer.tsx
- Reorderable.tsx
- JankMonitor.tsx
- trending-sync/index.ts
- blackbox.ts
- HomeBento.tsx
- log
- MomentsSection.tsx
- alexBrain.ts
- AuthScreen
- appGate.ts
- AppleDock
- MyCollectionScreen.tsx
- public.note_player_wanted
- HomeScreen
- social.ts
- backup.ts
- FileCache
- 001_init.sql
- player-cache.mjs
- Globe.tsx
- kvSet
- collection.ts
- lab-publish.js
- ProfileHeroCard.tsx
- GlobeTexture
- lastThumb
- 020_notifications.sql
- coverTint.ts
- MuseumScreen.tsx
- presence.ts
- GlassFill
- TicketPost.tsx
- AppIconScreen.tsx
- CreateRoomScreen.tsx
- setBgPick
- RoomSync.tsx
- ref_fs
- QueueSheet
- library.ts
- NotificationsScreen
- AppBackground.tsx
- android-signing.js
- walk
- ThemeTransition.tsx
- leaves.ts
- loadFonts
- android-release-tuning.js
- DetentSlider
- public
- ref_react_native_async_storage_async_storage
- lab-prune.js
- setAppIcon
- FxSource
- VinylProps
- snowflakes.ts
- smokeTones.ts
- GlobeHandle
- materials.ts
- LiveTabScreen
- public.reposts
- 018_comment_threads.sql
- Bridge
- ThemeTransition
- build-number.js
- Props
- RoomTicket.tsx
- matchAll
- searchYouTube
- Props
- 007_trending.sql
- 014_donations.sql
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
- useThrottle
- 010_app_gate.sql
- public.set_room_cover

## God Nodes (most connected - your core abstractions)
1. `Text()` - 330 edges
2. `useTheme()` - 293 edges
3. `Tap()` - 245 edges
4. `useT()` - 211 edges
5. `log()` - 143 edges
6. `kvSet()` - 95 edges
7. `SmartImage()` - 91 edges
8. `kvGet()` - 90 edges
9. `useNav()` - 90 edges
10. `currentAccount()` - 81 edges

## Surprising Connections (you probably didn't know these)
- `set()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/Slider.tsx → src/components/haptics.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `open()` --calls--> `log()`  [EXTRACTED]
  src/components/AlexBubble.tsx → src/data/applog.ts
- `AppleDock()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/haptics.ts
- `AppleDock()` --indirect_call--> `prewarmPlayer()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/PlayerTransition.tsx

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

## Communities (155 total, 21 thin omitted)

### Community 0 - "ref_react"
Cohesion: 0.05
Nodes (58): DOT_WELL_DARK, Icon, Shimmer(), styles, subs, SUPPORT, styles, CenterItem (+50 more)

### Community 1 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (84): Star(), styles, WrapPill(), open(), getWrapData(), wrapReady(), yearSpan(), artistCode() (+76 more)

### Community 2 - "HomeScreen.tsx"
Cohesion: 0.06
Nodes (67): CardDeck(), regionLabel(), cacheGet(), getTopArtists(), isSaved(), setSaved(), useDbVersion(), ArtistRef (+59 more)

### Community 4 - "Text"
Cohesion: 0.06
Nodes (64): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+56 more)

### Community 5 - "usePlayerPick"
Cohesion: 0.05
Nodes (55): DropPreview(), DockIcon(), FloatingDock(), PlayerItem(), withAlpha(), ArtSlab(), glassShadow(), solidShadow() (+47 more)

### Community 6 - "fxEngine.ts"
Cohesion: 0.07
Nodes (59): AppUpdater(), musicBusy(), stopMusic(), bgStats, flushLog(), audio(), Api, applyMode() (+51 more)

### Community 7 - "alex.ts"
Cohesion: 0.03
Nodes (21): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+13 more)

### Community 8 - "RoomsPanel.tsx"
Cohesion: 0.07
Nodes (52): CreateRoomPopup(), label(), alpha(), Avatar(), AVATAR_COLORS, CloseIcon(), colorFor(), CoverBox() (+44 more)

### Community 9 - "FloatingDock.tsx"
Cohesion: 0.06
Nodes (47): AM, amBottom(), amEndPadding(), Cell(), lastRef, LENS, SNAP, SQUISH (+39 more)

### Community 10 - "PlayerTransition.tsx"
Cohesion: 0.05
Nodes (40): release(), BackdropBlur(), SPRING, Freeze(), Pending, Suspender(), GlassInside(), NoLens() (+32 more)

### Community 12 - "AudioModeSheet.tsx"
Cohesion: 0.08
Nodes (49): Airplay, airplay(), AudioModeHost(), DarkGlass(), openAudioMode(), Piece(), PRESETS, Route (+41 more)

### Community 13 - "VinylPlayer.tsx"
Cohesion: 0.08
Nodes (47): useBounce(), usePlayerTransition(), vinylArt, AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver (+39 more)

### Community 14 - "LibraryScreen.tsx"
Cohesion: 0.06
Nodes (40): PLANE_D, openMyQr(), sheet(), dismissPublicSwitchNotice(), getHoursThisMonth(), publicSwitchNotice(), holdPortrait(), pickSquareImage() (+32 more)

### Community 15 - "LookStep.tsx"
Cohesion: 0.08
Nodes (40): AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles (+32 more)

### Community 16 - "SettingsScreen.tsx"
Cohesion: 0.11
Nodes (40): useContentInsets(), GlassScroll(), useRenderProbe(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row() (+32 more)

### Community 17 - "db.ts"
Cohesion: 0.08
Nodes (46): addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, deletePlaylist(), getArtistListening(), getDownloadedTracks() (+38 more)

### Community 18 - "CollectionScreen.tsx"
Cohesion: 0.07
Nodes (37): useDockCollapse(), FadeBottom(), MaskedView, ReorderableScrollView(), Stagger(), StretchyBg(), styles, useStretchScroll() (+29 more)

### Community 19 - "SearchDiscover.tsx"
Cohesion: 0.07
Nodes (38): Discover, Item, loadTaste(), styles, Tab, TABS, useDiscover(), RAIL_W (+30 more)

### Community 20 - "Nav.tsx"
Cohesion: 0.06
Nodes (34): Cam, cam(), QrScannerHost(), styles, subs, useOpen(), QrSheetHost(), scanQr() (+26 more)

### Community 21 - "ActionSheet.tsx"
Cohesion: 0.06
Nodes (32): ActionRow(), ActionSheetProvider(), goArtist(), renderBody(), songActions(), BentoTile(), ChipsRow(), Colors (+24 more)

### Community 22 - "community.ts"
Cohesion: 0.10
Nodes (41): CommentsPopup(), load(), remove(), send(), styles, cache, styles, add() (+33 more)

### Community 23 - "ThemeProvider.tsx"
Cohesion: 0.08
Nodes (40): hits, setAutoLensHandler(), setAutoLensState(), isLens(), migrateMaterial(), noteOrientation(), ACCENT_IDS, ACCENTS (+32 more)

### Community 24 - "NowPlayingScreen.tsx"
Cohesion: 0.08
Nodes (35): useSheetOpen(), Slider(), set(), Volume, ClassicNowPlaying(), controlRow(), controls(), matSide() (+27 more)

### Community 25 - "PlayerProvider.tsx"
Cohesion: 0.07
Nodes (39): bigThumb(), getLikedIds(), PlayContext, setLastPlaySecs(), localUri(), checkNetwork(), isOnline(), listeners (+31 more)

### Community 26 - "015_music_rooms.sql"
Cohesion: 0.12
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 27 - "SmartImage"
Cohesion: 0.12
Nodes (31): SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, MEDIA_W (+23 more)

### Community 28 - "Flow.tsx"
Cohesion: 0.11
Nodes (36): AlexPixel, choose(), About, AGE_GROUPS, AgeGroup, Occupation, OCCUPATIONS, saveAbout() (+28 more)

### Community 29 - "Glass.tsx"
Cohesion: 0.07
Nodes (31): BlurTargetCtx, InsideBlurTargetCtx, EDGE, GlassInsideCtx, LG, LGModule, MaskedView, LENS (+23 more)

### Community 30 - "kvGet"
Cohesion: 0.13
Nodes (36): noteJank(), onCode(), currentAccount(), kvGet(), copyIntoApp(), deleteAppFile(), rebaseAppFile(), checkNameTag() (+28 more)

### Community 31 - "SpaceLyrics.tsx"
Cohesion: 0.09
Nodes (34): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+26 more)

### Community 32 - "SearchScreen.tsx"
Cohesion: 0.09
Nodes (33): EnterFrom, useRotateEnter(), DiscoverGrid(), SearchFocus(), SplitPane(), onSearchFocusRequest(), takePeopleRequest(), addHistory() (+25 more)

### Community 33 - "kit.tsx"
Cohesion: 0.07
Nodes (32): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+24 more)

### Community 34 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (34): Alex(), AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close() (+26 more)

### Community 35 - "frames.ts"
Cohesion: 0.06
Nodes (10): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FREE_FRAMES, IMG (+2 more)

### Community 36 - "audioPlayer.ts"
Cohesion: 0.09
Nodes (26): applyVolume(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys, releaseForReload() (+18 more)

### Community 37 - "useT"
Cohesion: 0.13
Nodes (27): FollowRow, PersonPopup(), squareRadius(), HomeBento, HomeTabTiles(), TabTile(), useT(), useNav() (+19 more)

### Community 38 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 39 - "Alex.tsx"
Cohesion: 0.10
Nodes (23): AlexChoice(), AlexLive(), EYES_FX, HOLD, Alex2D, EYES, Face, faceOf() (+15 more)

### Community 40 - "ThemeStudioScreen.tsx"
Cohesion: 0.09
Nodes (27): flake(), ThemeArt(), face(), NEON_COLORS, rgbHex(), styles, defaultTheme, POP_DARK (+19 more)

### Community 41 - "spotifyImport.ts"
Cohesion: 0.10
Nodes (32): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+24 more)

### Community 42 - "rooms.ts"
Cohesion: 0.14
Nodes (32): create(), Active, activeSubs, createRoom(), endLive(), entries, Entry, entry() (+24 more)

### Community 43 - "downloads.ts"
Cohesion: 0.12
Nodes (31): getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey(), dir() (+23 more)

### Community 44 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 45 - "ytmusic.ts"
Cohesion: 0.09
Nodes (29): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+21 more)

### Community 46 - "auth.ts"
Cohesion: 0.17
Nodes (27): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+19 more)

### Community 47 - "LyricsView.tsx"
Cohesion: 0.12
Nodes (29): markRender(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+21 more)

### Community 48 - "public.profiles"
Cohesion: 0.16
Nodes (25): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+17 more)

### Community 49 - "LoopPost.tsx"
Cohesion: 0.12
Nodes (24): useActionSheet(), Person, styles, InlineComments(), like(), load(), row(), send() (+16 more)

### Community 50 - "useTheme"
Cohesion: 0.15
Nodes (27): FrostFill(), SegmentSwitch(), OfflineBanner(), ProfileEditSheet(), DockPreview(), IconPreview(), lookSkin(), LookTiles() (+19 more)

### Community 51 - "StreakAvatar.tsx"
Cohesion: 0.12
Nodes (24): openAccountDrawer(), Count(), DOT_RED(), DotMark(), BORDER_COLORS, StreakAvatar(), styles, CLUSTER_H (+16 more)

### Community 52 - "applog.ts"
Cohesion: 0.12
Nodes (26): activeAt, blackBox(), chunkKey(), clearLog(), crumbs, dayOf(), fmtTime(), installAppLog() (+18 more)

### Community 53 - "UserScreen.tsx"
Cohesion: 0.14
Nodes (23): feedKey(), rankPage(), score(), useFeed(), Counts, ProfileFeed(), empty(), ProfileTab (+15 more)

### Community 54 - "HaloPlayer.tsx"
Cohesion: 0.13
Nodes (23): CloseZone(), useProgress(), ACircle, APath, DotGrid(), fmt(), HALO_BGS, HaloNowPlaying() (+15 more)

### Community 55 - "ytmusic"
Cohesion: 0.13
Nodes (23): play(), prefetchThumbs(), persistPending(), cacheSet(), charts(), loadTrendingIn(), cachedGenre(), GENRE_CARD (+15 more)

### Community 56 - "PostComposer.tsx"
Cohesion: 0.14
Nodes (21): myPlaylists(), ComposerHost(), composerListeners, entryToAttach(), myTracks(), styles, trackToAttach(), playlistItems() (+13 more)

### Community 57 - "types.ts"
Cohesion: 0.14
Nodes (24): GlassMaterial, LensMaterial, LiveAnchor, Language, AccentId, PopSettings, AmbientPresetId, ThemePresetId (+16 more)

### Community 58 - "RoomScreen.tsx"
Cohesion: 0.11
Nodes (20): LIVE_RED, circle, HEADER_GAP, HEADER_H, HEADER_SIDE, MaskedView, ScrollEdge(), styles (+12 more)

### Community 59 - "soundcloudImport.ts"
Cohesion: 0.14
Nodes (24): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+16 more)

### Community 60 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 61 - "SupportScreen.tsx"
Cohesion: 0.13
Nodes (19): build(), Donation, fetchFunding(), Funding, Milestone, num(), opt(), readFundingCache() (+11 more)

### Community 62 - "EditProfileScreen.tsx"
Cohesion: 0.16
Nodes (18): CenterMenu(), CoverCropper(), band(), draw(), RingAvatar(), FRAMES_ON, isPremiumFrame(), ownedFrames() (+10 more)

### Community 63 - "PostCard.tsx"
Cohesion: 0.16
Nodes (18): PostCard(), comment(), like(), menu(), openPost(), repost(), soon(), styles (+10 more)

### Community 64 - "deviceReport.ts"
Cohesion: 0.19
Nodes (19): DayMeta, getDayLines(), listLogDays(), DayHealth, installDeviceReport(), reportDevice(), sb(), summariseDay() (+11 more)

### Community 65 - "AlexBubble.tsx"
Cohesion: 0.14
Nodes (17): AlexBubble(), open(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles (+9 more)

### Community 66 - "backdrop.tsx"
Cohesion: 0.17
Nodes (17): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+9 more)

### Community 67 - "AvatarFrame.tsx"
Cohesion: 0.15
Nodes (22): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+14 more)

### Community 68 - "CardFrame.tsx"
Cohesion: 0.16
Nodes (17): SwayLayer(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+9 more)

### Community 69 - "ZyxDock"
Cohesion: 0.15
Nodes (16): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), cache, render() (+8 more)

### Community 70 - "ReactButton.tsx"
Cohesion: 0.17
Nodes (17): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+9 more)

### Community 71 - "useScreenSize"
Cohesion: 0.29
Nodes (22): useScreenSize(), FadeLayer(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower() (+14 more)

### Community 72 - "LogScreen.tsx"
Cohesion: 0.11
Nodes (19): KEEP_DAYS, LogLine, LogTag, isStableBuild(), ALL_ON, Flags, flags, resetVinylFlags() (+11 more)

### Community 73 - "GlassLayer.tsx"
Cohesion: 0.14
Nodes (16): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+8 more)

### Community 74 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 75 - "JankMonitor.tsx"
Cohesion: 0.17
Nodes (18): endMotionAny(), heapMB(), JankMonitor(), jsTick(), M, marks, P, perfFlush() (+10 more)

### Community 76 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 77 - "blackbox.ts"
Cohesion: 0.15
Nodes (15): getLog(), logToText(), blackBoxSnapshot(), DAILY, lastSent, reportPreviousRun(), SAMPLE_RATE, scrubLog() (+7 more)

### Community 78 - "HomeBento.tsx"
Cohesion: 0.20
Nodes (16): LiveGlyph(), HOME_TAB_ORDER, HomeTabId, styles, TabIcon(), TABS, EASE, Icon() (+8 more)

### Community 79 - "log"
Cohesion: 0.13
Nodes (14): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), AFFECTED (+6 more)

### Community 80 - "MomentsSection.tsx"
Cohesion: 0.17
Nodes (16): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+8 more)

### Community 81 - "alexBrain.ts"
Cohesion: 0.16
Nodes (18): AlexPhase, BASE_EN, BASE_VI, baseFor(), ENGLISH_HOME, inflight, isStudent(), moodAt() (+10 more)

### Community 82 - "AuthScreen"
Cohesion: 0.19
Nodes (19): cleanUsername(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field(), forgot() (+11 more)

### Community 83 - "appGate.ts"
Cohesion: 0.17
Nodes (16): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, loadSavedGate() (+8 more)

### Community 84 - "AppleDock"
Cohesion: 0.14
Nodes (12): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), DOCK_SPRING, dockCollapse (+4 more)

### Community 85 - "MyCollectionScreen.tsx"
Cohesion: 0.18
Nodes (14): hapticPress(), CAPACITY, CollectionList, songOf(), trackOf(), LibrarySheet(), listOf(), ListPopup() (+6 more)

### Community 86 - "public.note_player_wanted"
Cohesion: 0.17
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 87 - "HomeScreen"
Cohesion: 0.16
Nodes (8): HomeSwitcher(), EditHome(), HomeScreen(), blocks(), enter(), header(), openHomeFilter(), render()

### Community 88 - "social.ts"
Cohesion: 0.29
Nodes (14): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), readPosts() (+6 more)

### Community 89 - "backup.ts"
Cohesion: 0.24
Nodes (15): CHECKED(), collectionBridge, HASH(), hashOf(), markBackupDirty(), restore(), restoreShared(), sb() (+7 more)

### Community 90 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 91 - "001_init.sql"
Cohesion: 0.17
Nodes (10): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.library_backups, public.my_about(), public.set_about() (+2 more)

### Community 92 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 93 - "Globe.tsx"
Cohesion: 0.19
Nodes (10): fx(), Globe, Props, RECTS, hsl(), TEX_SCALE, PLACE_GAP, PLACES (+2 more)

### Community 94 - "kvSet"
Cohesion: 0.24
Nodes (14): getAbout(), pullAbout(), pushAbout(), sb(), useAboutDone(), syncSession(), kvSet(), AuthGate() (+6 more)

### Community 95 - "collection.ts"
Cohesion: 0.26
Nodes (13): addToCollection(), buildPlaces(), collectionCount(), collectionHas(), CollectionSong, getCollection(), read(), removeFromCollection() (+5 more)

### Community 96 - "lab-publish.js"
Cohesion: 0.18
Nodes (12): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, meta (+4 more)

### Community 97 - "ProfileHeroCard.tsx"
Cohesion: 0.19
Nodes (12): AvatarFrame(), CookieAvatar(), Icon, MaskView, ProfileHeroCard(), ProfileRound, ProfileStat, styles (+4 more)

### Community 98 - "GlobeTexture"
Cohesion: 0.29
Nodes (6): GlobeTexture, hueOf(), text(), CollectionItem, itemKey(), Place

### Community 99 - "lastThumb"
Cohesion: 0.23
Nodes (14): albumPlaylistId(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf() (+6 more)

### Community 100 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 101 - "coverTint.ts"
Cohesion: 0.24
Nodes (10): thumbCandidates(), build(), CoverTint, hex(), hsl(), pick(), rgba(), subs (+2 more)

### Community 102 - "MuseumScreen.tsx"
Cohesion: 0.27
Nodes (12): DeckItem, getListeningStreak(), getMuseumMonth(), capKey(), dayKey(), MuseumScreen(), cell(), fmtMin() (+4 more)

### Community 103 - "presence.ts"
Cohesion: 0.29
Nodes (11): PresenceReporter(), clearListening(), getListening(), getMyFollowingCount(), getShowListening(), Listening, reportListening(), sb() (+3 more)

### Community 104 - "GlassFill"
Cohesion: 0.30
Nodes (11): GlassFill(), liquidGlassModule, HeaderCircle(), Btn(), Busy(), Card(), CroppedGlass(), GlassLab() (+3 more)

### Community 105 - "TicketPost.tsx"
Cohesion: 0.23
Nodes (11): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+3 more)

### Community 106 - "AppIconScreen.tsx"
Cohesion: 0.17
Nodes (11): APP_ICONS, AppIcon, appIconPending(), PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES (+3 more)

### Community 107 - "CreateRoomScreen.tsx"
Cohesion: 0.27
Nodes (7): canCopy(), copyText(), reserveRoomCode(), RoomPlaylist, RoomPrivacy, copyCode(), styles

### Community 108 - "setBgPick"
Cohesion: 0.20
Nodes (9): pickRoomFile(), pickRoomPhoto(), close(), fromFile(), fromPhone(), pick(), pickFile(), pickPhoto() (+1 more)

### Community 109 - "RoomSync.tsx"
Cohesion: 0.33
Nodes (10): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), roomPlaylistTracks(), setRoomPlayerBridge(), useActiveRoom() (+2 more)

### Community 110 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 111 - "QueueSheet"
Cohesion: 0.20
Nodes (6): MaskedView, QueueSheet(), row(), CtlBtn(), RepeatIcon(), VinylNowPlaying()

### Community 112 - "library.ts"
Cohesion: 0.31
Nodes (9): albumItems(), dbVersion(), getSaved(), subscribeDb(), getLibrary(), LibraryEntry, LibraryKind, librarySnapshot() (+1 more)

### Community 113 - "NotificationsScreen"
Cohesion: 0.31
Nodes (10): inFilter(), NotificationsScreen(), findFriends(), followBack(), glassCircle(), join(), open(), pill() (+2 more)

### Community 114 - "AppBackground.tsx"
Cohesion: 0.47
Nodes (7): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), VideoBg(), isSkin()

### Community 115 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 116 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 117 - "ThemeTransition.tsx"
Cohesion: 0.22
Nodes (7): ThemeEffect, Ctx, EFFECT_OF, Point, Shot, TransitionContext, useThemeTransition()

### Community 118 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 120 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 121 - "DetentSlider"
Cohesion: 0.29
Nodes (3): DetentSlider(), follow(), nearest()

### Community 122 - "public"
Cohesion: 0.25
Nodes (4): public.handle_new_user(), public.set_username(), public.change_username(), public.user_by_username()

### Community 123 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.38
Nodes (6): getAudio(), getAudioOnce(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 124 - "lab-prune.js"
Cohesion: 0.29
Nodes (3): { createClient }, db, fs

### Community 125 - "setAppIcon"
Cohesion: 0.33
Nodes (7): applyOnLeave(), nativeIcon(), setAppIcon(), wordIconId(), pick(), pickColor(), pickShape()

### Community 128 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 129 - "smokeTones.ts"
Cohesion: 0.38
Nodes (6): hex(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), to255()

### Community 131 - "materials.ts"
Cohesion: 0.33
Nodes (5): GLASS_MATERIALS, GLASS_TYPES, LensLook, lensPeak(), LensRim

### Community 132 - "LiveTabScreen"
Cohesion: 0.47
Nodes (5): LiveTabScreen(), askCode(), goLive(), join(), open()

### Community 133 - "public.reposts"
Cohesion: 0.53
Nodes (5): public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 134 - "018_comment_threads.sql"
Cohesion: 0.47
Nodes (5): comment_likes_user, post_comments_parent, post_comments_same_post, public.comment_likes, public.post_comments_same_post()

### Community 137 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 140 - "matchAll"
Cohesion: 0.83
Nodes (4): matchAll(), frame(), report(), worker()

### Community 141 - "searchYouTube"
Cohesion: 0.50
Nodes (4): searchYouTube(), add(), videoSong(), youtubeId()

### Community 143 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 144 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **21 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `useTheme()` connect `useTheme` to `ref_react`, `WrapScreen.tsx`, `HomeScreen.tsx`, `Text`, `usePlayerPick`, `alex.ts`, `RoomsPanel.tsx`, `FloatingDock.tsx`, `PlayerTransition.tsx`, `AudioModeSheet.tsx`, `LibraryScreen.tsx`, `LookStep.tsx`, `SettingsScreen.tsx`, `db.ts`, `CollectionScreen.tsx`, `SearchDiscover.tsx`, `Nav.tsx`, `ActionSheet.tsx`, `community.ts`, `ThemeProvider.tsx`, `NowPlayingScreen.tsx`, `PlayerProvider.tsx`, `SmartImage`, `Flow.tsx`, `Glass.tsx`, `SearchScreen.tsx`, `kit.tsx`, `AlexMessage.tsx`, `useT`, `Ambient.tsx`, `ThemeStudioScreen.tsx`, `LoopPost.tsx`, `StreakAvatar.tsx`, `UserScreen.tsx`, `HaloPlayer.tsx`, `PostComposer.tsx`, `RoomScreen.tsx`, `SupportScreen.tsx`, `EditProfileScreen.tsx`, `PostCard.tsx`, `AlexBubble.tsx`, `backdrop.tsx`, `ZyxDock`, `useScreenSize`, `LogScreen.tsx`, `Reorderable.tsx`, `HomeBento.tsx`, `MomentsSection.tsx`, `AppleDock`, `MyCollectionScreen.tsx`, `HomeScreen`, `ProfileHeroCard.tsx`, `MuseumScreen.tsx`, `GlassFill`, `TicketPost.tsx`, `AppIconScreen.tsx`, `CreateRoomScreen.tsx`, `QueueSheet`, `NotificationsScreen`, `AppBackground.tsx`, `ThemeTransition.tsx`, `LiveTabScreen`, `ThemeTransition`, `RoomTicket.tsx`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.0506578947368421 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `ref_react`, `WrapScreen.tsx`, `HomeScreen.tsx`, `usePlayerPick`, `alex.ts`, `RoomsPanel.tsx`, `FloatingDock.tsx`, `AudioModeSheet.tsx`, `VinylPlayer.tsx`, `LibraryScreen.tsx`, `LookStep.tsx`, `SettingsScreen.tsx`, `db.ts`, `CollectionScreen.tsx`, `SearchDiscover.tsx`, `Nav.tsx`, `ActionSheet.tsx`, `community.ts`, `NowPlayingScreen.tsx`, `SmartImage`, `Flow.tsx`, `Glass.tsx`, `SpaceLyrics.tsx`, `SearchScreen.tsx`, `kit.tsx`, `AlexMessage.tsx`, `useT`, `ThemeStudioScreen.tsx`, `perfFlags.ts`, `auth.ts`, `LyricsView.tsx`, `LoopPost.tsx`, `useTheme`, `StreakAvatar.tsx`, `UserScreen.tsx`, `HaloPlayer.tsx`, `PostComposer.tsx`, `RoomScreen.tsx`, `SupportScreen.tsx`, `EditProfileScreen.tsx`, `PostCard.tsx`, `AlexBubble.tsx`, `ZyxDock`, `ReactButton.tsx`, `LogScreen.tsx`, `HomeBento.tsx`, `MomentsSection.tsx`, `AuthScreen`, `AppleDock`, `MyCollectionScreen.tsx`, `HomeScreen`, `ProfileHeroCard.tsx`, `MuseumScreen.tsx`, `GlassFill`, `TicketPost.tsx`, `AppIconScreen.tsx`, `CreateRoomScreen.tsx`, `QueueSheet`, `NotificationsScreen`, `LiveTabScreen`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06269592476489028 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `ref_react`, `WrapScreen.tsx`, `HomeScreen.tsx`, `Text`, `usePlayerPick`, `fxEngine.ts`, `PlayerTransition.tsx`, `appIcons.ts`, `VinylPlayer.tsx`, `LibraryScreen.tsx`, `LookStep.tsx`, `SettingsScreen.tsx`, `db.ts`, `SearchDiscover.tsx`, `Nav.tsx`, `ActionSheet.tsx`, `ThemeProvider.tsx`, `PlayerProvider.tsx`, `Glass.tsx`, `SpaceLyrics.tsx`, `kit.tsx`, `AlexMessage.tsx`, `spotifyImport.ts`, `rooms.ts`, `downloads.ts`, `perfFlags.ts`, `auth.ts`, `LyricsView.tsx`, `StreakAvatar.tsx`, `applog.ts`, `ytmusic`, `RoomScreen.tsx`, `soundcloudImport.ts`, `SupportScreen.tsx`, `deviceReport.ts`, `AlexBubble.tsx`, `LogScreen.tsx`, `GlassLayer.tsx`, `JankMonitor.tsx`, `MomentsSection.tsx`, `alexBrain.ts`, `appGate.ts`, `HomeScreen`, `backup.ts`, `kvSet`, `coverTint.ts`, `GlassFill`, `CreateRoomScreen.tsx`, `RoomSync.tsx`, `loadFonts`, `setAppIcon`, `LiveTabScreen`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05506549051055867 - nodes in this community are weakly interconnected._
- **Should `frameLayers.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.02631578947368421 - nodes in this community are weakly interconnected._