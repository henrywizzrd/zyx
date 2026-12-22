# Graph Report - code  (2026-12-23)

## Corpus Check
- 322 files · ~440,541 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4132 nodes · 14655 edges · 160 communities (141 shown, 19 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 100 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- useTheme
- Text
- WrapScreen.tsx
- ref_react
- FloatingDock.tsx
- SectionScreen.tsx
- useNav
- appIcons.ts
- NowPlayingScreen.tsx
- AppleDock.tsx
- AudioModeSheet.tsx
- CollectionScreen
- useT
- alex.ts
- kvSet
- db.ts
- Ambient.tsx
- LookStep.tsx
- auth.ts
- Cover.tsx
- CreateRoomScreen.tsx
- BeachPlayer.tsx
- log
- LogScreen.tsx
- FireplacePlayer.tsx
- skin.ts
- Flow.tsx
- 015_music_rooms.sql
- fxEngine.ts
- SmartImage
- ThemeProvider.tsx
- frames.ts
- MomentsSection.tsx
- VinylPlayer.tsx
- ref_react_native
- EditProfileScreen.tsx
- SwipeBack.tsx
- HaloPlayer.tsx
- LibraryScreen
- ThemeStudioScreen.tsx
- downloads.ts
- ActionSheet.tsx
- public.profiles
- applog.ts
- types.ts
- RoomScreen.tsx
- AdminScreen.tsx
- currentAccount
- AlexMessage.tsx
- ImportScreen.tsx
- EffectOverlay.tsx
- audioPlayer.ts
- RoomsPanel.tsx
- PlayerProvider.tsx
- PostComposer.tsx
- SettingsScreen.tsx
- CollectionScreen.tsx
- PostCard.tsx
- community.ts
- QrSheet.tsx
- InsideStep.tsx
- ProfileHeroCard.tsx
- Tap.tsx
- MyCollectionScreen.tsx
- deviceReport.ts
- ref_shopify_react_native_skia
- LibraryScreen.tsx
- RoomCoverPicker.tsx
- ytmusic.ts
- coverTint.ts
- PlayerTransition.tsx
- LyricsView.tsx
- SupportScreen.tsx
- FramePlayer.tsx
- appGate.ts
- Track
- lyrics.ts
- Alex.tsx
- AvatarFrame.tsx
- cacheGet
- Reorderable.tsx
- AppBackground.tsx
- trending-sync/index.ts
- InlineComments.tsx
- ThemeShelf.tsx
- applyMode
- EqualizerPanel.tsx
- SpaceLyrics.tsx
- audio
- lab-publish.js
- GlobeTexture
- GlassLayer.tsx
- social.ts
- SettingsLook.tsx
- public.note_player_wanted
- player-cache.mjs
- collection.ts
- presence.ts
- ref_react_native_async_storage_async_storage
- liquidEpoch.ts
- getBrowseSession
- 001_init.sql
- 020_notifications.sql
- AccountDrawer
- TicketPost.tsx
- AlexScreen.tsx
- coverGradient.ts
- public
- LiveTabScreen.tsx
- blackbox.ts
- loadFonts
- images.ts
- AlexFlat.tsx
- Lens.tsx
- JankMonitor
- AppIconScreen.tsx
- lastThumb
- pickRoomFile
- ref_fs
- genreCache.ts
- android-signing.js
- mock.ts
- FileCache
- walk
- ThemeTransition.tsx
- android-release-tuning.js
- CoverCropper
- HallPanel
- playerStage.ts
- AppIconScreen
- notifications.ts
- motion.ts
- smokeTones.ts
- lab-prune.js
- FxSource
- VinylProps
- snowflakes.ts
- public.post_rows
- GlobeHandle
- showToast
- FpsMeter.tsx
- Bridge
- buildChain
- ThemeTransition
- build-number.js
- LayerCtx
- UpdateNotice.tsx
- Props
- 007_trending.sql
- 014_donations.sql
- Props
- setAppIcon
- NativeIcons
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 350 edges
2. `useTheme()` - 304 edges
3. `Tap()` - 266 edges
4. `useT()` - 224 edges
5. `log()` - 144 edges
6. `SmartImage()` - 97 edges
7. `kvSet()` - 97 edges
8. `kvGet()` - 92 edges
9. `useNav()` - 90 edges
10. `LibraryScreen()` - 85 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `set()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/Slider.tsx → src/components/haptics.ts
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

## Communities (160 total, 19 thin omitted)

### Community 0 - "useTheme"
Cohesion: 0.04
Nodes (77): useDockCollapse(), glassShadow(), solidShadow(), HomeBento, HomeTabTiles(), TabTile(), HomeSwitcher(), Prof() (+69 more)

### Community 1 - "Text"
Cohesion: 0.05
Nodes (78): ActionRow(), ActionSheetProvider(), goArtist(), renderBody(), songActions(), titleBar(), BentoTile(), ChipsRow() (+70 more)

### Community 2 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (83): Star(), styles, toon, TOON_STARS, WrapPill(), open(), artistCode(), Avatar() (+75 more)

### Community 4 - "ref_react"
Cohesion: 0.05
Nodes (48): DOT_WELL_DARK, drawerDim, drawerShift, Icon, pushSubs, styles, subs, SUPPORT (+40 more)

### Community 5 - "FloatingDock.tsx"
Cohesion: 0.06
Nodes (55): DropPreview(), DockIcon(), FloatingDock(), Origin, PlayerItem(), styles, withAlpha(), clamp() (+47 more)

### Community 6 - "SectionScreen.tsx"
Cohesion: 0.08
Nodes (48): play(), loadTaste(), SearchFocus(), styles, getTopArtists(), isSaved(), setSaved(), useDbVersion() (+40 more)

### Community 7 - "useNav"
Cohesion: 0.07
Nodes (53): useActionSheet(), AlexBubble(), useBubbleSkin(), FollowRow, Person, PersonPopup(), styles, InlineComments() (+45 more)

### Community 9 - "NowPlayingScreen.tsx"
Cohesion: 0.07
Nodes (51): useSheetOpen(), markRender(), useRenderProbe(), usePlayerTransition(), subscribeOpen(), useQueueOpen(), crumb(), useLyrics() (+43 more)

### Community 10 - "AppleDock.tsx"
Cohesion: 0.06
Nodes (44): AM, amBottom(), amEndPadding(), Cell(), lastRef, LENS, SNAP, SQUISH (+36 more)

### Community 11 - "AudioModeSheet.tsx"
Cohesion: 0.08
Nodes (44): Airplay, airplay(), AudioModeHost(), MenuPop(), openAudioMode(), Piece(), PRESETS, Route (+36 more)

### Community 12 - "CollectionScreen"
Cohesion: 0.06
Nodes (42): useContentInsets(), GlassScroll(), squareRadius(), PageHeader(), Stagger(), StretchyBg(), useStretchScroll(), Card (+34 more)

### Community 13 - "useT"
Cohesion: 0.07
Nodes (46): FollowerStack(), Discover, DiscoverGrid(), DiscoverSide(), HeroCard(), Item, SearchDiscover(), styles (+38 more)

### Community 14 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 15 - "kvSet"
Cohesion: 0.07
Nodes (51): pickMessage(), noteJank(), pickFor(), taste(), useAlexSay(), kvGet(), kvSet(), COVERS() (+43 more)

### Community 16 - "db.ts"
Cohesion: 0.08
Nodes (50): alexReact(), addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, deletePlaylist(), getArtistListening() (+42 more)

### Community 17 - "Ambient.tsx"
Cohesion: 0.10
Nodes (48): useScreenSize(), AmbientEffect(), AURORA_BANDS, AuroraRibbons(), bakeSheet(), clockBase, CoffeeBeans(), getStarSprites() (+40 more)

### Community 18 - "LookStep.tsx"
Cohesion: 0.08
Nodes (38): AboutStep(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles, GENRES (+30 more)

### Community 19 - "auth.ts"
Cohesion: 0.10
Nodes (46): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+38 more)

### Community 20 - "Cover.tsx"
Cohesion: 0.06
Nodes (29): DrawerPush(), DarkGlass(), Cover(), BlurView(), Deck(), goTo(), settle(), mod() (+21 more)

### Community 21 - "CreateRoomScreen.tsx"
Cohesion: 0.10
Nodes (40): CreateRoomPopup(), create(), label(), myPlaylists(), alpha(), Avatar(), AVATAR_COLORS, canCopy() (+32 more)

### Community 22 - "BeachPlayer.tsx"
Cohesion: 0.07
Nodes (36): Slider(), set(), BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape() (+28 more)

### Community 23 - "log"
Cohesion: 0.11
Nodes (45): open(), open(), myPosition(), RoomSync(), Sync(), log(), Active, activeSubs (+37 more)

### Community 24 - "LogScreen.tsx"
Cohesion: 0.06
Nodes (40): KEEP_DAYS, LogTag, isStableBuild(), BenchState, clearBench(), lostFrames, runBench(), sleep() (+32 more)

### Community 25 - "FireplacePlayer.tsx"
Cohesion: 0.06
Nodes (36): readTime(), fireDoor, fireSolo, QueueSheet, getLiveRate(), BACK, BLOWN, candle() (+28 more)

### Community 26 - "skin.ts"
Cohesion: 0.07
Nodes (34): HazeFill(), SkinFill(), SkinKind, Foot(), ToonBlock(), FallingFlake, Flake(), LAYERS (+26 more)

### Community 27 - "Flow.tsx"
Cohesion: 0.12
Nodes (40): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+32 more)

### Community 28 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 29 - "fxEngine.ts"
Cohesion: 0.05
Nodes (38): Api, Buf, cacheDir(), Ctx, eq, EQ_Q, EQ_READY, EqNode (+30 more)

### Community 30 - "SmartImage"
Cohesion: 0.12
Nodes (32): SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, MEDIA_W (+24 more)

### Community 31 - "ThemeProvider.tsx"
Cohesion: 0.09
Nodes (38): hits, setAutoLensHandler(), setAutoLensState(), isLens(), migrateMaterial(), EnterFrom, noteOrientation(), isAccentId() (+30 more)

### Community 32 - "frames.ts"
Cohesion: 0.05
Nodes (16): LayeredFrame, WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_FX, FRAME_IDS, FRAME_SWINGS (+8 more)

### Community 33 - "MomentsSection.tsx"
Cohesion: 0.07
Nodes (38): CountryPicker(), choose(), fold(), styles, dayFor(), FREE, GRADS, MomentId (+30 more)

### Community 34 - "VinylPlayer.tsx"
Cohesion: 0.10
Nodes (37): useBounce(), vinylArt, useVinylFlags(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver (+29 more)

### Community 35 - "ref_react_native"
Cohesion: 0.10
Nodes (26): FALLBACK, ICONS, Id, LiveGlyph(), styles, HOME_TAB_ORDER, HomeTabId, styles (+18 more)

### Community 36 - "EditProfileScreen.tsx"
Cohesion: 0.12
Nodes (32): openAccountDrawer(), AvatarFrame(), Count(), DOT_RED(), useFrame(), BORDER_COLORS, RingAvatar(), StreakAvatar() (+24 more)

### Community 37 - "SwipeBack.tsx"
Cohesion: 0.08
Nodes (26): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), DOCK_SPRING, dockCollapse (+18 more)

### Community 38 - "HaloPlayer.tsx"
Cohesion: 0.10
Nodes (35): LyricsView(), CloseZone(), usePlayerActive(), useSoundSheet(), useFxMode(), useProgress(), Backdrop, fmt() (+27 more)

### Community 39 - "LibraryScreen"
Cohesion: 0.08
Nodes (27): CardDeck(), DeckItem, openMyQr(), getListeningStreak(), getMuseumMonth(), setOnlyDownloaded(), CoverBox(), LibraryScreen() (+19 more)

### Community 40 - "ThemeStudioScreen.tsx"
Cohesion: 0.09
Nodes (30): flake(), ThemeArt(), face(), NEON_COLORS, rgbHex(), SHOWN_PRESETS, styles, ToneChip() (+22 more)

### Community 41 - "downloads.ts"
Cohesion: 0.11
Nodes (35): getDownloads(), backfillCovers(), Batch, batches, batchOf(), busy, cancelBatch(), coverKey() (+27 more)

### Community 42 - "ActionSheet.tsx"
Cohesion: 0.08
Nodes (24): Colors, Content, Ctx, CustomBody, ExtraAction, Header, IconName, ORIENTATIONS (+16 more)

### Community 43 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 44 - "applog.ts"
Cohesion: 0.12
Nodes (32): AppUpdater(), musicBusy(), stopMusic(), activeAt, bgStats, blackBox(), chunkKey(), clearLog() (+24 more)

### Community 45 - "types.ts"
Cohesion: 0.09
Nodes (31): GLASS_MATERIALS, GLASS_TYPES, GlassMaterial, LENS, LensMaterial, LensRim, rimShadow(), EDGE (+23 more)

### Community 46 - "RoomScreen.tsx"
Cohesion: 0.10
Nodes (27): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+19 more)

### Community 47 - "AdminScreen.tsx"
Cohesion: 0.11
Nodes (27): Group(), GROUP_COLORS, Row(), Seg(), styles, Toggle(), AdminDeviceScreen(), ask() (+19 more)

### Community 48 - "currentAccount"
Cohesion: 0.16
Nodes (30): currentAccount(), copyIntoApp(), deleteAppFile(), rebaseAppFile(), CoverTone, CropRect, deleteFile(), ensureCoverTone() (+22 more)

### Community 49 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (31): Alex(), AlexPixel, AlexButton(), AlexMessageHost(), dismiss(), end(), play(), close() (+23 more)

### Community 50 - "ImportScreen.tsx"
Cohesion: 0.10
Nodes (32): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+24 more)

### Community 51 - "EffectOverlay.tsx"
Cohesion: 0.12
Nodes (30): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+22 more)

### Community 52 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (24): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+16 more)

### Community 53 - "RoomsPanel.tsx"
Cohesion: 0.09
Nodes (24): PopInput(), fmtCount(), LIVE_RED, LiveArt(), LiveBadge(), liveFor(), RoomCard(), roomCover() (+16 more)

### Community 54 - "PlayerProvider.tsx"
Cohesion: 0.09
Nodes (28): bigThumb(), PlayContext, setLastPlaySecs(), localUri(), makeT(), setFxResolver(), cachedUrl(), DragContext (+20 more)

### Community 55 - "PostComposer.tsx"
Cohesion: 0.10
Nodes (27): PlaylistRowItem, PlaylistRows(), styles, AttachmentCard(), AttachThumb(), AttachPicker(), row(), section() (+19 more)

### Community 56 - "SettingsScreen.tsx"
Cohesion: 0.11
Nodes (24): useRotateEnter(), Chevron(), useSession(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), apply() (+16 more)

### Community 57 - "CollectionScreen.tsx"
Cohesion: 0.10
Nodes (24): SheetAction, FadeBottom(), MaskedView, DotMark(), getPlaylist(), setPlaylistCover(), setPlaylistPublic(), downloadProgress() (+16 more)

### Community 58 - "PostCard.tsx"
Cohesion: 0.13
Nodes (22): CommentsPopup(), load(), remove(), send(), styles, PostCard(), comment(), openPost() (+14 more)

### Community 59 - "community.ts"
Cohesion: 0.13
Nodes (27): styles, onCode(), find(), Comment, coverCache, fetchComments(), fetchCommentTree(), fetchFollowing24h() (+19 more)

### Community 60 - "QrSheet.tsx"
Cohesion: 0.08
Nodes (20): Cam, cam(), QrScannerHost(), add(), styles, subs, useOpen(), add() (+12 more)

### Community 61 - "InsideStep.tsx"
Cohesion: 0.10
Nodes (24): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+16 more)

### Community 62 - "ProfileHeroCard.tsx"
Cohesion: 0.12
Nodes (23): Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh(), Inside() (+15 more)

### Community 63 - "Tap.tsx"
Cohesion: 0.10
Nodes (22): release(), CropRect, SPRING, styles, SPRING, hasIosDockGlass, H, h() (+14 more)

### Community 64 - "MyCollectionScreen.tsx"
Cohesion: 0.14
Nodes (25): hapticPress(), landDockStrip(), addToCollection(), CAPACITY, collectionCount(), collectionHas(), CollectionList, getCollection() (+17 more)

### Community 65 - "deviceReport.ts"
Cohesion: 0.15
Nodes (21): DayMeta, getDayLines(), listLogDays(), DayHealth, installDeviceReport(), reportDevice(), sb(), summariseDay() (+13 more)

### Community 66 - "ref_shopify_react_native_skia"
Cohesion: 0.14
Nodes (20): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+12 more)

### Community 67 - "LibraryScreen.tsx"
Cohesion: 0.07
Nodes (26): PLANE_D, TOON_GAP, ProfileTab, dismissPublicSwitchNotice(), ImageSlot, PickedImage, userLink(), Filter (+18 more)

### Community 68 - "RoomCoverPicker.tsx"
Cohesion: 0.12
Nodes (23): myTracks(), albumItems(), CARD_IN, Item, playlistItems(), songItems(), Step, styles (+15 more)

### Community 69 - "ytmusic.ts"
Cohesion: 0.09
Nodes (24): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, collect(), Collection, Genre (+16 more)

### Community 70 - "coverTint.ts"
Cohesion: 0.12
Nodes (22): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+14 more)

### Community 71 - "PlayerTransition.tsx"
Cohesion: 0.10
Nodes (20): Freeze(), Pending, Suspender(), ArtSlab(), GlassInside(), MaskedView, NoLens(), ActiveContext (+12 more)

### Community 72 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (25): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsProps (+17 more)

### Community 73 - "SupportScreen.tsx"
Cohesion: 0.13
Nodes (19): build(), Donation, fetchFunding(), Funding, Milestone, num(), opt(), readFundingCache() (+11 more)

### Community 74 - "FramePlayer.tsx"
Cohesion: 0.15
Nodes (19): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), css(), EASY (+11 more)

### Community 75 - "appGate.ts"
Cohesion: 0.15
Nodes (19): supabase, AppGateLock(), styles, appBuildNumber(), channelName(), check(), GateState, getState() (+11 more)

### Community 76 - "Track"
Cohesion: 0.12
Nodes (21): getTaste(), HeardItem, ListenStats, Taste, WrapData, Track, Entry, artistKey() (+13 more)

### Community 77 - "lyrics.ts"
Cohesion: 0.17
Nodes (17): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+9 more)

### Community 78 - "Alex.tsx"
Cohesion: 0.15
Nodes (15): AlexChoice(), AlexLive(), EYES_FX, HOLD, Ctx, alexGlow(), alexLayers(), AlexLook (+7 more)

### Community 79 - "AvatarFrame.tsx"
Cohesion: 0.19
Nodes (19): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+11 more)

### Community 80 - "cacheGet"
Cohesion: 0.20
Nodes (20): CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor() (+12 more)

### Community 81 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 82 - "AppBackground.tsx"
Cohesion: 0.20
Nodes (12): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+4 more)

### Community 83 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 84 - "InlineComments.tsx"
Cohesion: 0.14
Nodes (16): cache, load(), send(), InlineHandle, styles, like(), menu(), repost() (+8 more)

### Community 85 - "ThemeShelf.tsx"
Cohesion: 0.12
Nodes (4): Card, SHELF, Style, ThemeShelf()

### Community 86 - "applyMode"
Cohesion: 0.22
Nodes (16): applyMode(), bufferSource(), buildEq(), chainKey(), context(), crossfadeSource(), dropSource(), expected() (+8 more)

### Community 87 - "EqualizerPanel.tsx"
Cohesion: 0.18
Nodes (16): BandZone(), set(), EqualizerPanel(), hz(), styles, tick(), EQ_FREQS, EQ_MAX (+8 more)

### Community 88 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 89 - "audio"
Cohesion: 0.27
Nodes (17): audio(), applyEq(), catchUp(), engineOn(), engineSetMode(), engineSetSpeed(), eqChanged(), flog() (+9 more)

### Community 90 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 91 - "GlobeTexture"
Cohesion: 0.23
Nodes (7): GlobeTexture, hsl(), hueOf(), text(), CollectionItem, itemKey(), Place

### Community 92 - "GlassLayer.tsx"
Cohesion: 0.20
Nodes (14): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+6 more)

### Community 93 - "social.ts"
Cohesion: 0.28
Nodes (14): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+6 more)

### Community 94 - "SettingsLook.tsx"
Cohesion: 0.23
Nodes (15): DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview(), styles, ThemePreview() (+7 more)

### Community 95 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 96 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 97 - "collection.ts"
Cohesion: 0.24
Nodes (11): fx(), Globe, RECTS, TEX_SCALE, buildPlaces(), CollectionSong, PLACE_GAP, PLACES (+3 more)

### Community 98 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 99 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.19
Nodes (9): ICache, getAudio(), getAudioOnce(), getSession(), loadPreferredClient(), rememberClient(), warmSessionIfReady(), whyUnplayable() (+1 more)

### Community 100 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 101 - "getBrowseSession"
Cohesion: 0.19
Nodes (13): coreTitle(), getBrowseSession(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getSuggestions(), getUpNext() (+5 more)

### Community 102 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 103 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 104 - "AccountDrawer"
Cohesion: 0.23
Nodes (10): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+2 more)

### Community 105 - "TicketPost.tsx"
Cohesion: 0.21
Nodes (12): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+4 more)

### Community 106 - "AlexScreen.tsx"
Cohesion: 0.15
Nodes (12): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid, setAlexLook(), pick() (+4 more)

### Community 107 - "coverGradient.ts"
Cohesion: 0.28
Nodes (11): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), gradientOf(), palette() (+3 more)

### Community 108 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 109 - "LiveTabScreen.tsx"
Cohesion: 0.24
Nodes (10): Bone(), Pulse(), RowBones(), Room, ClosedSign(), cover(), fmt(), LIVE_CLOSED (+2 more)

### Community 110 - "blackbox.ts"
Cohesion: 0.26
Nodes (11): getLog(), LogLine, logToText(), blackBoxSnapshot(), DAILY, lastSent, reportPreviousRun(), SAMPLE_RATE (+3 more)

### Community 112 - "images.ts"
Cohesion: 0.31
Nodes (9): sheet(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), pick(), editImage() (+1 more)

### Community 113 - "AlexFlat.tsx"
Cohesion: 0.25
Nodes (7): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze()

### Community 114 - "Lens.tsx"
Cohesion: 0.25
Nodes (9): useGlassLayer(), getEffect(), Lens(), LENS_PEAK, lensAvailable(), PEAK, LensLook, lensPeak() (+1 more)

### Community 115 - "JankMonitor"
Cohesion: 0.31
Nodes (11): heapMB(), JankMonitor(), perfFlush(), recent(), report(), checkFrameLoop(), crumbsWithin(), getLogContext() (+3 more)

### Community 116 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 117 - "lastThumb"
Cohesion: 0.27
Nodes (11): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSessionIn(), getCollection(), lastThumb(), listCard(), ownerOf() (+3 more)

### Community 118 - "pickRoomFile"
Cohesion: 0.20
Nodes (8): pickRoomFile(), pickRoomPhoto(), close(), fromFile(), fromPhone(), pick(), pickFile(), pickPhoto()

### Community 119 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 120 - "genreCache.ts"
Cohesion: 0.31
Nodes (9): prefetchThumbs(), cachedGenre(), GENRE_CARD, inflight, key(), loadGenre(), mem, warmGenres() (+1 more)

### Community 121 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 122 - "mock.ts"
Cohesion: 0.22
Nodes (8): followers, genres, Item, madeForYou, newReleases, profile, recentlyPlayed, tracks

### Community 124 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 125 - "ThemeTransition.tsx"
Cohesion: 0.22
Nodes (7): ThemeEffect, Ctx, EFFECT_OF, Point, Shot, TransitionContext, useThemeTransition()

### Community 126 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 127 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 128 - "HallPanel"
Cohesion: 0.29
Nodes (6): HallPanel(), tick(), Zone(), set(), setHallLevel(), useHall()

### Community 129 - "playerStage.ts"
Cohesion: 0.32
Nodes (6): listeners, Stage, stage, subscribe(), useAmbientOff(), usePlayerUp()

### Community 130 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 131 - "notifications.ts"
Cohesion: 0.32
Nodes (6): fetchNotifications(), Noti, NotiKind, refreshUnread(), sb(), subs

### Community 132 - "motion.ts"
Cohesion: 0.25
Nodes (6): DUR, EASE_SHEET, popIn(), SPRING_FLICK, SPRING_SETTLE, timing

### Community 133 - "smokeTones.ts"
Cohesion: 0.32
Nodes (7): hex(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), SmokeTone, to255()

### Community 134 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 137 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 138 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 140 - "showToast"
Cohesion: 0.53
Nodes (6): showToast(), fxSupported(), scheduleCommit(), setEqOn(), setFxMode(), setFxSpeed()

### Community 141 - "FpsMeter.tsx"
Cohesion: 0.47
Nodes (4): useBench(), FpsMeter(), Meter(), styles

### Community 143 - "buildChain"
Cohesion: 0.40
Nodes (3): buildChain(), impulse(), makeImpulse()

### Community 145 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 147 - "UpdateNotice.tsx"
Cohesion: 0.67
Nodes (3): AFFECTED, installedNativeVersion(), UpdateNotice()

### Community 149 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 150 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 152 - "setAppIcon"
Cohesion: 0.67
Nodes (3): applyOnLeave(), nativeIcon(), setAppIcon()

## Knowledge Gaps
- **19 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `useTheme`, `WrapScreen.tsx`, `ref_react`, `FloatingDock.tsx`, `SectionScreen.tsx`, `useNav`, `NowPlayingScreen.tsx`, `AppleDock.tsx`, `AudioModeSheet.tsx`, `CollectionScreen`, `useT`, `LookStep.tsx`, `auth.ts`, `Cover.tsx`, `CreateRoomScreen.tsx`, `BeachPlayer.tsx`, `LogScreen.tsx`, `FireplacePlayer.tsx`, `skin.ts`, `Flow.tsx`, `SmartImage`, `MomentsSection.tsx`, `VinylPlayer.tsx`, `ref_react_native`, `EditProfileScreen.tsx`, `SwipeBack.tsx`, `HaloPlayer.tsx`, `LibraryScreen`, `ThemeStudioScreen.tsx`, `ActionSheet.tsx`, `RoomScreen.tsx`, `AdminScreen.tsx`, `AlexMessage.tsx`, `ImportScreen.tsx`, `RoomsPanel.tsx`, `PostComposer.tsx`, `SettingsScreen.tsx`, `CollectionScreen.tsx`, `PostCard.tsx`, `community.ts`, `QrSheet.tsx`, `InsideStep.tsx`, `ProfileHeroCard.tsx`, `Tap.tsx`, `MyCollectionScreen.tsx`, `LibraryScreen.tsx`, `RoomCoverPicker.tsx`, `LyricsView.tsx`, `SupportScreen.tsx`, `FramePlayer.tsx`, `appGate.ts`, `InlineComments.tsx`, `ThemeShelf.tsx`, `EqualizerPanel.tsx`, `SpaceLyrics.tsx`, `SettingsLook.tsx`, `AccountDrawer`, `TicketPost.tsx`, `AlexScreen.tsx`, `LiveTabScreen.tsx`, `AppIconScreen.tsx`, `CoverCropper`, `HallPanel`, `AppIconScreen`, `FpsMeter.tsx`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.04397222806648433 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `Text`, `WrapScreen.tsx`, `ref_react`, `FloatingDock.tsx`, `SectionScreen.tsx`, `useNav`, `NowPlayingScreen.tsx`, `AppleDock.tsx`, `AudioModeSheet.tsx`, `CollectionScreen`, `useT`, `Ambient.tsx`, `LookStep.tsx`, `Cover.tsx`, `CreateRoomScreen.tsx`, `LogScreen.tsx`, `Flow.tsx`, `SmartImage`, `ThemeProvider.tsx`, `MomentsSection.tsx`, `ref_react_native`, `EditProfileScreen.tsx`, `SwipeBack.tsx`, `HaloPlayer.tsx`, `LibraryScreen`, `ThemeStudioScreen.tsx`, `ActionSheet.tsx`, `types.ts`, `RoomScreen.tsx`, `AdminScreen.tsx`, `AlexMessage.tsx`, `ImportScreen.tsx`, `RoomsPanel.tsx`, `PlayerProvider.tsx`, `PostComposer.tsx`, `SettingsScreen.tsx`, `CollectionScreen.tsx`, `PostCard.tsx`, `QrSheet.tsx`, `InsideStep.tsx`, `ProfileHeroCard.tsx`, `Tap.tsx`, `MyCollectionScreen.tsx`, `ref_shopify_react_native_skia`, `LibraryScreen.tsx`, `RoomCoverPicker.tsx`, `PlayerTransition.tsx`, `SupportScreen.tsx`, `appGate.ts`, `Reorderable.tsx`, `AppBackground.tsx`, `InlineComments.tsx`, `ThemeShelf.tsx`, `SettingsLook.tsx`, `AccountDrawer`, `TicketPost.tsx`, `AlexScreen.tsx`, `LiveTabScreen.tsx`, `AppIconScreen.tsx`, `ThemeTransition.tsx`, `CoverCropper`, `AppIconScreen`, `ThemeTransition`?**
  _High betweenness centrality (0.050) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.053750597228858096 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `useTheme`, `Text`, `WrapScreen.tsx`, `ref_react`, `FloatingDock.tsx`, `SectionScreen.tsx`, `appIcons.ts`, `NowPlayingScreen.tsx`, `CollectionScreen`, `useT`, `kvSet`, `db.ts`, `LookStep.tsx`, `auth.ts`, `CreateRoomScreen.tsx`, `LogScreen.tsx`, `Flow.tsx`, `fxEngine.ts`, `ThemeProvider.tsx`, `MomentsSection.tsx`, `VinylPlayer.tsx`, `SwipeBack.tsx`, `LibraryScreen`, `downloads.ts`, `ActionSheet.tsx`, `applog.ts`, `AlexMessage.tsx`, `ImportScreen.tsx`, `RoomsPanel.tsx`, `community.ts`, `QrSheet.tsx`, `InsideStep.tsx`, `deviceReport.ts`, `coverTint.ts`, `SupportScreen.tsx`, `appGate.ts`, `Track`, `lyrics.ts`, `cacheGet`, `audio`, `GlassLayer.tsx`, `liquidEpoch.ts`, `coverGradient.ts`, `LiveTabScreen.tsx`, `loadFonts`, `JankMonitor`, `notifications.ts`, `UpdateNotice.tsx`, `setAppIcon`?**
  _High betweenness centrality (0.034) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06308473670141673 - nodes in this community are weakly interconnected._
- **Should `frameLayers.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.02631578947368421 - nodes in this community are weakly interconnected._