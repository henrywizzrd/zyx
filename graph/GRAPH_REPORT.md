# Graph Report - code  (2026-12-21)

## Corpus Check
- 311 files · ~416,772 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 3933 nodes · 13960 edges · 152 communities (137 shown, 15 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 93 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- WrapScreen.tsx
- RoomScreen.tsx
- appIcons.ts
- useT
- ThemeProvider.tsx
- rooms.ts
- Text
- alex.ts
- useNav
- LookStep.tsx
- ThemeStudioScreen.tsx
- T.tsx
- db.ts
- NowPlayingScreen.tsx
- ImportScreen.tsx
- Glass.tsx
- LibraryScreen.tsx
- fxEngine.ts
- Nav.tsx
- SearchScreen.tsx
- NotificationsScreen.tsx
- SmartImage
- VinylPlayer.tsx
- 015_music_rooms.sql
- BeachPlayer.tsx
- SettingsScreen.tsx
- Flow.tsx
- HomeScreen
- PlayerProvider.tsx
- layout.ts
- log
- kvGet
- AudioModeSheet.tsx
- Alex.tsx
- frames.ts
- AlexMessage.tsx
- kvSet
- AppleDock.tsx
- Ambient.tsx
- ProfileHeroCard.tsx
- community.ts
- HaloPlayer.tsx
- audioPlayer.ts
- GlassLayer.tsx
- deviceReport.ts
- ref_react_native_reanimated
- applog.ts
- downloads.ts
- perfFlags.ts
- audio
- SoundSheet.tsx
- useTheme
- public.profiles
- UserScreen.tsx
- LogScreen.tsx
- profile.ts
- ref_react
- LyricsView.tsx
- soundcloudImport.ts
- CollectionScreen.tsx
- PostComposer.tsx
- PlayerTransition.tsx
- PostCard.tsx
- ytmusic.ts
- AvatarFrame.tsx
- LoopPost.tsx
- backdrop.tsx
- EffectOverlay.tsx
- QueueSheet.tsx
- lyrics.ts
- sleepTimer.ts
- ZyxDock.tsx
- MyCollectionScreen.tsx
- Track
- Reorderable.tsx
- trending-sync/index.ts
- homeData.ts
- TopCluster.tsx
- ytmusic
- SpaceLyrics.tsx
- TicketPost.tsx
- alexBrain.ts
- AuthScreen
- images.ts
- BordersScreen.tsx
- SettingsLook.tsx
- appGate.ts
- Globe.tsx
- FloatingDock.tsx
- DockIcons.tsx
- currentAccount
- useScreenSize
- getPlaylists
- public.note_player_wanted
- cacheSet
- FileCache
- 001_init.sql
- player-cache.mjs
- ref_react_native_worklets
- collection.ts
- lab-publish.js
- ref_shopify_react_native_skia
- MiniPlayer.tsx
- liquidEpoch.ts
- 020_notifications.sql
- GlobeTexture
- country.ts
- lastThumb
- ThemeTransition.tsx
- crashReports.ts
- HallPanel.tsx
- mock.ts
- coverGradient.ts
- AccountDrawer.tsx
- useDraggable
- getBrowseSession
- ref_fs
- library.ts
- loadFonts
- android-signing.js
- genreCache.ts
- ZyxDock
- i18n/index.ts
- walk
- leaves.ts
- android-release-tuning.js
- CoverCropper
- public
- ref_react_native_async_storage_async_storage
- lab-prune.js
- FxSource
- snowflakes.ts
- Ctx
- GlobeHandle
- public.reposts
- 018_comment_threads.sql
- build-number.js
- Props
- matchAll
- Props
- 007_trending.sql
- 014_donations.sql
- squish
- polyfills.ts
- renderTop
- 010_app_gate.sql
- public.set_room_cover

## God Nodes (most connected - your core abstractions)
1. `Text()` - 339 edges
2. `useTheme()` - 300 edges
3. `Tap()` - 256 edges
4. `useT()` - 218 edges
5. `log()` - 143 edges
6. `kvSet()` - 95 edges
7. `SmartImage()` - 93 edges
8. `kvGet()` - 90 edges
9. `useNav()` - 90 edges
10. `LibraryScreen()` - 84 edges

## Surprising Connections (you probably didn't know these)
- `set()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/Slider.tsx → src/components/haptics.ts
- `clear()` --indirect_call--> `clearLog()`  [INFERRED]
  src/screens/LogScreen.tsx → src/data/applog.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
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

## Communities (152 total, 15 thin omitted)

### Community 0 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (82): Star(), styles, WrapPill(), open(), artistCode(), Avatar(), Bars(), Boarding() (+74 more)

### Community 1 - "RoomScreen.tsx"
Cohesion: 0.06
Nodes (68): CreateRoomPopup(), myPlaylists(), landDockStrip(), alpha(), Avatar(), AVATAR_COLORS, canCopy(), CloseIcon() (+60 more)

### Community 2 - "appIcons.ts"
Cohesion: 0.03
Nodes (24): APP_ICONS, AppIcon, appIconPending(), applyOnLeave(), currentAppIcon(), native, nativeIcon(), NativeIcons (+16 more)

### Community 3 - "useT"
Cohesion: 0.07
Nodes (66): feedKey(), useFeed(), CardDeck(), PickCard(), SearchFocus(), styles, regionLabel(), getTopArtists() (+58 more)

### Community 5 - "ThemeProvider.tsx"
Cohesion: 0.05
Nodes (64): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), VideoBg(), hits (+56 more)

### Community 6 - "rooms.ts"
Cohesion: 0.06
Nodes (62): create(), Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu() (+54 more)

### Community 7 - "Text"
Cohesion: 0.06
Nodes (59): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+51 more)

### Community 8 - "alex.ts"
Cohesion: 0.03
Nodes (21): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+13 more)

### Community 9 - "useNav"
Cohesion: 0.08
Nodes (50): useActionSheet(), FollowRow, PersonPopup(), useContentInsets(), GlassScroll(), squareRadius(), FrostFill(), StretchyBg() (+42 more)

### Community 10 - "LookStep.tsx"
Cohesion: 0.06
Nodes (53): AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles (+45 more)

### Community 11 - "ThemeStudioScreen.tsx"
Cohesion: 0.06
Nodes (53): GLASS_MATERIALS, GLASS_TYPES, GlassMaterial, LENS, LensLook, LensMaterial, lensPeak(), LensRim (+45 more)

### Community 12 - "T.tsx"
Cohesion: 0.06
Nodes (45): ActionRow(), ActionSheetProvider(), goArtist(), renderBody(), songActions(), titleBar(), BentoTile(), ChipsRow() (+37 more)

### Community 13 - "db.ts"
Cohesion: 0.07
Nodes (56): alexReact(), addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, deletePlaylist(), getArtistListening() (+48 more)

### Community 14 - "NowPlayingScreen.tsx"
Cohesion: 0.07
Nodes (44): useSheetOpen(), useBounce(), VectorIcon(), crumb(), ClassicNowPlaying(), controlRow(), controls(), matSide() (+36 more)

### Community 15 - "ImportScreen.tsx"
Cohesion: 0.09
Nodes (38): Group(), GROUP_COLORS, PageHeader(), Row(), Seg(), styles, Toggle(), useSession() (+30 more)

### Community 16 - "Glass.tsx"
Cohesion: 0.07
Nodes (41): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+33 more)

### Community 17 - "LibraryScreen.tsx"
Cohesion: 0.06
Nodes (39): PLANE_D, ProfileTab, openMyQr(), sheet(), dismissPublicSwitchNotice(), publicSwitchNotice(), getOnlyDownloaded(), setOnlyDownloaded() (+31 more)

### Community 18 - "fxEngine.ts"
Cohesion: 0.05
Nodes (40): Api, Buf, buildChain(), buildEq(), cacheDir(), chainKey(), Ctx, eq (+32 more)

### Community 19 - "Nav.tsx"
Cohesion: 0.05
Nodes (35): Cam, cam(), QrScannerHost(), add(), styles, subs, useOpen(), QrCard() (+27 more)

### Community 20 - "SearchScreen.tsx"
Cohesion: 0.08
Nodes (36): useGlass(), EnterFrom, useRotateEnter(), DiscoverSide(), SearchDiscover(), useDiscover(), SearchRail(), SplitPane() (+28 more)

### Community 21 - "NotificationsScreen.tsx"
Cohesion: 0.07
Nodes (38): useDockCollapse(), EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection() (+30 more)

### Community 22 - "SmartImage"
Cohesion: 0.09
Nodes (35): SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, MEDIA_W (+27 more)

### Community 23 - "VinylPlayer.tsx"
Cohesion: 0.09
Nodes (36): markRender(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder, FALLBACK (+28 more)

### Community 24 - "015_music_rooms.sql"
Cohesion: 0.12
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 25 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (36): CloseZone(), usePlayerTransition(), useLyrics(), BeachScene, buildBeach(), band(), foamShape(), swellShape() (+28 more)

### Community 26 - "SettingsScreen.tsx"
Cohesion: 0.08
Nodes (33): Chevron(), build(), Donation, fetchFunding(), Funding, Milestone, num(), opt() (+25 more)

### Community 27 - "Flow.tsx"
Cohesion: 0.13
Nodes (36): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+28 more)

### Community 28 - "HomeScreen"
Cohesion: 0.08
Nodes (30): HOME_TAB_ORDER, HomeBento, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile() (+22 more)

### Community 29 - "PlayerProvider.tsx"
Cohesion: 0.08
Nodes (32): bigThumb(), bgStats, localUri(), checkNetwork(), isOnline(), listeners, schedule(), set() (+24 more)

### Community 30 - "layout.ts"
Cohesion: 0.09
Nodes (35): DropPreview(), clamp(), computeLayout(), DOCK_GAP, DOCK_PADDING, dockCell(), dockRect(), dockSize() (+27 more)

### Community 31 - "log"
Cohesion: 0.10
Nodes (33): open(), release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick() (+25 more)

### Community 32 - "kvGet"
Cohesion: 0.09
Nodes (36): picked, kvGet(), safeGet(), suggestNext(), Cached, cachedList(), clientToken(), core() (+28 more)

### Community 33 - "AudioModeSheet.tsx"
Cohesion: 0.09
Nodes (32): Airplay, airplay(), AudioModeHost(), MenuPop(), Piece(), PRESETS, Route, setShown() (+24 more)

### Community 34 - "Alex.tsx"
Cohesion: 0.10
Nodes (26): Alex(), AlexChoice(), AlexLive(), EYES_FX, HOLD, Alex2D, AlexPixel, EYES (+18 more)

### Community 35 - "frames.ts"
Cohesion: 0.06
Nodes (10): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FREE_FRAMES, IMG (+2 more)

### Community 36 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (33): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+25 more)

### Community 37 - "kvSet"
Cohesion: 0.15
Nodes (32): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+24 more)

### Community 38 - "AppleDock.tsx"
Cohesion: 0.10
Nodes (26): amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell() (+18 more)

### Community 39 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 40 - "ProfileHeroCard.tsx"
Cohesion: 0.11
Nodes (28): SwayLayer(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+20 more)

### Community 41 - "community.ts"
Cohesion: 0.14
Nodes (31): styles, cache, styles, addComment(), addReply(), Comment, coverCache, deleteComment() (+23 more)

### Community 42 - "HaloPlayer.tsx"
Cohesion: 0.09
Nodes (26): LyricsView(), Slider(), set(), useProgress(), ACircle, APath, DotGrid(), fmt() (+18 more)

### Community 43 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (24): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+16 more)

### Community 44 - "GlassLayer.tsx"
Cohesion: 0.09
Nodes (24): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+16 more)

### Community 45 - "deviceReport.ts"
Cohesion: 0.13
Nodes (27): getLog(), listLogDays(), LogLine, logToText(), blackBoxSnapshot(), DAILY, lastSent, reportPreviousRun() (+19 more)

### Community 46 - "ref_react_native_reanimated"
Cohesion: 0.09
Nodes (24): DOT_D, DOT_L, DotPal, styles, Vinyl(), NeedleStep(), afterLanding(), styles (+16 more)

### Community 47 - "applog.ts"
Cohesion: 0.14
Nodes (29): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), chunkKey(), clearLog(), crumbs (+21 more)

### Community 48 - "downloads.ts"
Cohesion: 0.13
Nodes (30): getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey(), dir() (+22 more)

### Community 49 - "perfFlags.ts"
Cohesion: 0.10
Nodes (26): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+18 more)

### Community 50 - "audio"
Cohesion: 0.17
Nodes (28): audio(), applyEq(), applyMode(), bufferSource(), context(), crossfadeSource(), dropSource(), engineOn() (+20 more)

### Community 51 - "SoundSheet.tsx"
Cohesion: 0.10
Nodes (23): SheetColors, openAudioMode(), DetentSlider(), follow(), nearest(), Label(), SleepTile(), SoundSheetBody() (+15 more)

### Community 52 - "useTheme"
Cohesion: 0.11
Nodes (26): Cell(), AppleDockLand(), glassShadow(), Deck(), goTo(), settle(), DeckCard(), DeckItem (+18 more)

### Community 53 - "public.profiles"
Cohesion: 0.16
Nodes (25): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+17 more)

### Community 54 - "UserScreen.tsx"
Cohesion: 0.13
Nodes (24): rankPage(), score(), PresenceReporter(), applyPatch(), onPostPatch(), SharedPlaylist, clearListening(), getListening() (+16 more)

### Community 55 - "LogScreen.tsx"
Cohesion: 0.09
Nodes (24): DayMeta, KEEP_DAYS, LogTag, useLog(), isStableBuild(), ALL_ON, Flags, flags (+16 more)

### Community 56 - "profile.ts"
Cohesion: 0.17
Nodes (24): CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile(), key(), measureCoverTone(), PENDING() (+16 more)

### Community 57 - "ref_react"
Cohesion: 0.11
Nodes (12): CropRect, SPRING, styles, BlurTargetCtx, InsideBlurTargetCtx, Props, SkinKind, outline() (+4 more)

### Community 58 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (26): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsViewInner() (+18 more)

### Community 59 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 60 - "CollectionScreen.tsx"
Cohesion: 0.10
Nodes (21): SheetAction, FadeBottom(), MaskedView, DOT_RED(), DotMark(), batchOf(), downloadProgress(), DownloadState (+13 more)

### Community 61 - "PostComposer.tsx"
Cohesion: 0.11
Nodes (21): Person, styles, AttachPicker(), section(), ComposerHost(), composerListeners, entryToAttach(), openComposer() (+13 more)

### Community 62 - "PlayerTransition.tsx"
Cohesion: 0.10
Nodes (20): BackdropBlur(), Freeze(), Pending, Suspender(), GlassInside(), NoLens(), CloseCfg, Ctx (+12 more)

### Community 63 - "PostCard.tsx"
Cohesion: 0.16
Nodes (22): CommentsPopup(), load(), remove(), send(), AttachmentCard(), PostCard(), comment(), like() (+14 more)

### Community 64 - "ytmusic.ts"
Cohesion: 0.09
Nodes (22): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+14 more)

### Community 65 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (23): AvatarFrame(), AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView() (+15 more)

### Community 66 - "LoopPost.tsx"
Cohesion: 0.12
Nodes (21): InlineComments(), like(), load(), row(), send(), InlineHandle, BoldIcon(), BURST_IN (+13 more)

### Community 67 - "backdrop.tsx"
Cohesion: 0.15
Nodes (20): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+12 more)

### Community 68 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 69 - "QueueSheet.tsx"
Cohesion: 0.11
Nodes (15): DarkGlass(), MaskedView, openListeners, QueueSheet(), SPRING, styles, subscribeOpen(), useQueueOpen() (+7 more)

### Community 70 - "lyrics.ts"
Cohesion: 0.17
Nodes (17): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+9 more)

### Community 71 - "sleepTimer.ts"
Cohesion: 0.20
Nodes (18): ExtraAction, pickSleep(), liveSleepTimer(), PRESETS, sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer(), emit() (+10 more)

### Community 72 - "ZyxDock.tsx"
Cohesion: 0.13
Nodes (18): AM, SNAP, SQUISH, styles, Tab, LABELS, hasLiquidGlass, LAND_COL (+10 more)

### Community 73 - "MyCollectionScreen.tsx"
Cohesion: 0.19
Nodes (16): BlurView(), myTracks(), songItems(), songOf(), trackOf(), useCollection(), getLikedTracks(), getPlaylistTracks() (+8 more)

### Community 74 - "Track"
Cohesion: 0.12
Nodes (20): Item, ListenStats, PlayContext, RecentItem, Taste, WrapData, Track, Entry (+12 more)

### Community 75 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 76 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 77 - "homeData.ts"
Cohesion: 0.18
Nodes (15): supabase, charts(), loadTrending(), loadTrendingIn(), RANGE_MATCH, remote, TrendingData, TTL (+7 more)

### Community 78 - "TopCluster.tsx"
Cohesion: 0.16
Nodes (16): openAccountDrawer(), CLUSTER_H, CLUSTER_W, styles, TopCluster(), useAccountMenu(), fetchNotifications(), markAllRead() (+8 more)

### Community 79 - "ytmusic"
Cohesion: 0.18
Nodes (15): play(), Discover, loadTaste(), styles, Tab, TABS, RAIL_W, styles (+7 more)

### Community 80 - "SpaceLyrics.tsx"
Cohesion: 0.22
Nodes (17): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+9 more)

### Community 81 - "TicketPost.tsx"
Cohesion: 0.15
Nodes (15): ActionBox(), Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg() (+7 more)

### Community 82 - "alexBrain.ts"
Cohesion: 0.16
Nodes (18): AlexPhase, BASE_EN, BASE_VI, baseFor(), ENGLISH_HOME, inflight, isStudent(), moodAt() (+10 more)

### Community 83 - "AuthScreen"
Cohesion: 0.19
Nodes (19): cleanUsername(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field(), forgot() (+11 more)

### Community 84 - "images.ts"
Cohesion: 0.18
Nodes (15): pickRoomPhoto(), setPlaylistCover(), deleteAppFile(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp() (+7 more)

### Community 85 - "BordersScreen.tsx"
Cohesion: 0.24
Nodes (14): Count(), BORDER_COLORS, RingAvatar(), StreakAvatar(), styles, noteStreak(), FRAMES_ON, isPremiumFrame() (+6 more)

### Community 86 - "SettingsLook.tsx"
Cohesion: 0.21
Nodes (16): DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview(), ProfileHero(), styles (+8 more)

### Community 87 - "appGate.ts"
Cohesion: 0.18
Nodes (15): appBuildNumber(), channelName(), check(), GateState, getState(), listeners, loadSavedGate(), OPEN (+7 more)

### Community 88 - "Globe.tsx"
Cohesion: 0.16
Nodes (12): fx(), Globe, Props, RECTS, hsl(), hueOf(), TEX_SCALE, text() (+4 more)

### Community 89 - "FloatingDock.tsx"
Cohesion: 0.15
Nodes (13): Cover(), contentInsets(), DockIcon(), FloatingDock(), Origin, PlayerItem(), styles, withAlpha() (+5 more)

### Community 90 - "DockIcons.tsx"
Cohesion: 0.15
Nodes (12): DockGlyph(), FALLBACK, ICONS, Id, LiveGlyph(), ICONS, TabIcon(), cache (+4 more)

### Community 91 - "currentAccount"
Cohesion: 0.30
Nodes (15): onCode(), currentAccount(), AttachKind, Author, createPost(), deletePost(), isServerId(), key() (+7 more)

### Community 92 - "useScreenSize"
Cohesion: 0.42
Nodes (17): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+9 more)

### Community 93 - "getPlaylists"
Cohesion: 0.23
Nodes (14): findSharedPlaylist(), getPlaylists(), setPlaylistPublic(), COVERS(), coverUrl(), HASHES(), hashOf(), sb() (+6 more)

### Community 94 - "public.note_player_wanted"
Cohesion: 0.17
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 95 - "cacheSet"
Cohesion: 0.24
Nodes (15): CHECKED(), collectionBridge, HASH(), hashOf(), markBackupDirty(), restore(), restoreShared(), sb() (+7 more)

### Community 96 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 97 - "001_init.sql"
Cohesion: 0.17
Nodes (10): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.library_backups, public.my_about(), public.set_about() (+2 more)

### Community 98 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 99 - "ref_react_native_worklets"
Cohesion: 0.23
Nodes (10): SPRING, H, h(), hapticPress(), hapticSnap(), hapticTick(), SPRING, haptic() (+2 more)

### Community 100 - "collection.ts"
Cohesion: 0.25
Nodes (13): addToCollection(), buildPlaces(), collectionCount(), collectionHas(), CollectionList, CollectionSong, getCollection(), read() (+5 more)

### Community 101 - "lab-publish.js"
Cohesion: 0.18
Nodes (12): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, meta (+4 more)

### Community 102 - "ref_shopify_react_native_skia"
Cohesion: 0.22
Nodes (10): thumbCandidates(), build(), CoverTint, hex(), hsl(), pick(), rgba(), subs (+2 more)

### Community 103 - "MiniPlayer.tsx"
Cohesion: 0.20
Nodes (10): ArtSlab(), MaskedView, solidShadow(), MP_THICKNESS, useFrame(), clampV(), MiniPlayer(), pressIn() (+2 more)

### Community 104 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 105 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 106 - "GlobeTexture"
Cohesion: 0.32
Nodes (4): GlobeTexture, CollectionItem, itemKey(), Place

### Community 107 - "country.ts"
Cohesion: 0.26
Nodes (11): CountryPicker(), choose(), fold(), styles, BY_CODE, COUNTRIES, countryPicked(), OLD_REGIONS (+3 more)

### Community 108 - "lastThumb"
Cohesion: 0.26
Nodes (13): albumPlaylistId(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf() (+5 more)

### Community 109 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 110 - "crashReports.ts"
Cohesion: 0.21
Nodes (8): AFFECTED, installedNativeVersion(), UpdateNotice(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), initSentry()

### Community 111 - "HallPanel.tsx"
Cohesion: 0.24
Nodes (9): HallPanel(), styles, tick(), Zone(), set(), HALL_KEYS, HallKey, setHallLevel() (+1 more)

### Community 112 - "mock.ts"
Cohesion: 0.17
Nodes (9): Action, followers, genres, Item, madeForYou, newReleases, profile, recentlyPlayed (+1 more)

### Community 113 - "coverGradient.ts"
Cohesion: 0.30
Nodes (10): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), palette(), Rgb (+2 more)

### Community 114 - "AccountDrawer.tsx"
Cohesion: 0.18
Nodes (10): DOT_WELL_DARK, drawerDim, drawerShift, Icon, pushSubs, styles, subs, SUPPORT (+2 more)

### Community 115 - "useDraggable"
Cohesion: 0.31
Nodes (8): anchorKey(), targetKey(), useDraggable(), afterMerge(), cancel(), finish(), reset(), snapBack()

### Community 116 - "getBrowseSession"
Cohesion: 0.25
Nodes (11): getBrowseSession(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getSuggestions(), getYTLyrics(), rawShelves() (+3 more)

### Community 117 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 118 - "library.ts"
Cohesion: 0.33
Nodes (9): dbVersion(), getLikedIds(), getSaved(), subscribeDb(), getLibrary(), LibraryEntry, LibraryKind, librarySnapshot() (+1 more)

### Community 120 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 121 - "genreCache.ts"
Cohesion: 0.36
Nodes (8): prefetchThumbs(), cachedGenre(), GENRE_CARD, inflight, key(), loadGenre(), mem, warmGenres()

### Community 122 - "ZyxDock"
Cohesion: 0.28
Nodes (6): ZyxDock(), goSearch(), onBubbleHold(), onBubblePress(), openPlayer(), squish()

### Community 123 - "i18n/index.ts"
Cohesion: 0.36
Nodes (7): TABLES, Translate, en, Language, LANGUAGES, StringKey, vi

### Community 124 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 125 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 126 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 127 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 128 - "public"
Cohesion: 0.25
Nodes (4): public.handle_new_user(), public.set_username(), public.change_username(), public.user_by_username()

### Community 129 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.38
Nodes (6): getAudio(), getAudioOnce(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 130 - "lab-prune.js"
Cohesion: 0.29
Nodes (3): { createClient }, db, fs

### Community 132 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 135 - "public.reposts"
Cohesion: 0.53
Nodes (5): public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 136 - "018_comment_threads.sql"
Cohesion: 0.47
Nodes (5): comment_likes_user, post_comments_parent, post_comments_same_post, public.comment_likes, public.post_comments_same_post()

### Community 137 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 139 - "matchAll"
Cohesion: 0.83
Nodes (4): matchAll(), frame(), report(), worker()

### Community 141 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 142 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 145 - "renderTop"
Cohesion: 1.00
Nodes (3): openCard(), renderTop(), play()

## Knowledge Gaps
- **15 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `WrapScreen.tsx`, `RoomScreen.tsx`, `appIcons.ts`, `useT`, `rooms.ts`, `alex.ts`, `useNav`, `LookStep.tsx`, `ThemeStudioScreen.tsx`, `T.tsx`, `NowPlayingScreen.tsx`, `ImportScreen.tsx`, `Glass.tsx`, `LibraryScreen.tsx`, `Nav.tsx`, `SearchScreen.tsx`, `NotificationsScreen.tsx`, `SmartImage`, `VinylPlayer.tsx`, `BeachPlayer.tsx`, `SettingsScreen.tsx`, `Flow.tsx`, `HomeScreen`, `AudioModeSheet.tsx`, `AlexMessage.tsx`, `kvSet`, `AppleDock.tsx`, `ProfileHeroCard.tsx`, `community.ts`, `HaloPlayer.tsx`, `ref_react_native_reanimated`, `perfFlags.ts`, `SoundSheet.tsx`, `useTheme`, `UserScreen.tsx`, `LogScreen.tsx`, `ref_react`, `LyricsView.tsx`, `CollectionScreen.tsx`, `PostComposer.tsx`, `PostCard.tsx`, `LoopPost.tsx`, `QueueSheet.tsx`, `sleepTimer.ts`, `ZyxDock.tsx`, `MyCollectionScreen.tsx`, `ytmusic`, `SpaceLyrics.tsx`, `TicketPost.tsx`, `AuthScreen`, `BordersScreen.tsx`, `SettingsLook.tsx`, `FloatingDock.tsx`, `DockIcons.tsx`, `country.ts`, `HallPanel.tsx`, `AccountDrawer.tsx`, `ZyxDock`, `CoverCropper`, `renderTop`?**
  _High betweenness centrality (0.078) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06456908344733242 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `WrapScreen.tsx`, `RoomScreen.tsx`, `appIcons.ts`, `useT`, `ThemeProvider.tsx`, `Text`, `alex.ts`, `useNav`, `LookStep.tsx`, `ThemeStudioScreen.tsx`, `T.tsx`, `NowPlayingScreen.tsx`, `ImportScreen.tsx`, `Glass.tsx`, `LibraryScreen.tsx`, `Nav.tsx`, `SearchScreen.tsx`, `NotificationsScreen.tsx`, `SmartImage`, `SettingsScreen.tsx`, `Flow.tsx`, `HomeScreen`, `PlayerProvider.tsx`, `layout.ts`, `log`, `AudioModeSheet.tsx`, `AlexMessage.tsx`, `AppleDock.tsx`, `Ambient.tsx`, `ProfileHeroCard.tsx`, `community.ts`, `HaloPlayer.tsx`, `ref_react_native_reanimated`, `UserScreen.tsx`, `LogScreen.tsx`, `ref_react`, `CollectionScreen.tsx`, `PostComposer.tsx`, `PlayerTransition.tsx`, `PostCard.tsx`, `LoopPost.tsx`, `backdrop.tsx`, `QueueSheet.tsx`, `ZyxDock.tsx`, `MyCollectionScreen.tsx`, `Reorderable.tsx`, `ytmusic`, `TicketPost.tsx`, `BordersScreen.tsx`, `SettingsLook.tsx`, `FloatingDock.tsx`, `MiniPlayer.tsx`, `country.ts`, `ThemeTransition.tsx`, `AccountDrawer.tsx`, `useDraggable`, `ZyxDock`, `i18n/index.ts`, `CoverCropper`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **Should `RoomScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06274509803921569 - nodes in this community are weakly interconnected._
- **Why does `useT()` connect `useT` to `RoomScreen.tsx`, `appIcons.ts`, `Text`, `alex.ts`, `useNav`, `ThemeStudioScreen.tsx`, `T.tsx`, `NowPlayingScreen.tsx`, `ImportScreen.tsx`, `Glass.tsx`, `LibraryScreen.tsx`, `Nav.tsx`, `SearchScreen.tsx`, `NotificationsScreen.tsx`, `SmartImage`, `VinylPlayer.tsx`, `BeachPlayer.tsx`, `SettingsScreen.tsx`, `Flow.tsx`, `HomeScreen`, `PlayerProvider.tsx`, `AudioModeSheet.tsx`, `AlexMessage.tsx`, `kvSet`, `AppleDock.tsx`, `community.ts`, `HaloPlayer.tsx`, `applog.ts`, `SoundSheet.tsx`, `useTheme`, `UserScreen.tsx`, `LogScreen.tsx`, `ref_react`, `LyricsView.tsx`, `CollectionScreen.tsx`, `PostComposer.tsx`, `PostCard.tsx`, `LoopPost.tsx`, `QueueSheet.tsx`, `sleepTimer.ts`, `ZyxDock.tsx`, `MyCollectionScreen.tsx`, `TopCluster.tsx`, `ytmusic`, `AuthScreen`, `BordersScreen.tsx`, `SettingsLook.tsx`, `FloatingDock.tsx`, `country.ts`, `crashReports.ts`, `HallPanel.tsx`, `AccountDrawer.tsx`, `ZyxDock`, `i18n/index.ts`, `CoverCropper`?**
  _High betweenness centrality (0.041) - this node is a cross-community bridge._
- **Should `appIcons.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.03126792885829031 - nodes in this community are weakly interconnected._
- **Should `useT` be split into smaller, more focused modules?**
  _Cohesion score 0.06758742286218043 - nodes in this community are weakly interconnected._