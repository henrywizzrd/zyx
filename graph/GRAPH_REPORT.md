# Graph Report - code  (2026-12-23)

## Corpus Check
- 320 files · ~439,064 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4118 nodes · 14599 edges · 153 communities (138 shown, 15 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 100 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- ref_react
- LoopPost.tsx
- ThemeProvider.tsx
- useTheme
- Text
- WrapScreen.tsx
- MyCollectionScreen.tsx
- kit.tsx
- appIcons.ts
- db.ts
- LibraryScreen.tsx
- HaloPlayer.tsx
- alex.ts
- NowPlayingScreen.tsx
- rooms.ts
- FireplacePlayer.tsx
- log
- fxEngine.ts
- PlayerProvider.tsx
- SearchScreen.tsx
- BeachPlayer.tsx
- applog.ts
- 015_music_rooms.sql
- Nav.tsx
- cacheGet
- frames.ts
- ActionSheet.tsx
- kvGet
- Flow.tsx
- CollectionScreen.tsx
- Ambient.tsx
- audioPlayer.ts
- AlexMessage.tsx
- downloads.ts
- AccountDrawer.tsx
- GlassLayer.tsx
- SectionScreen.tsx
- VinylPlayer.tsx
- public.profiles
- LyricsView.tsx
- Alex.tsx
- kvSet
- EffectOverlay.tsx
- usePlayerPick
- perfFlags.ts
- LogScreen
- audio
- SoundSheet.tsx
- HomeScreen.tsx
- QueueSheet.tsx
- AudioModeSheet.tsx
- ref_shopify_react_native_skia
- PlayerTransition.tsx
- types.ts
- HomeScreen
- soundcloudImport.ts
- ytmusic
- AppleDock.tsx
- ytmusic.ts
- getPlaylists
- mock.ts
- useDraggable.ts
- lyrics.ts
- ProfileHeroCard.tsx
- AvatarFrame.tsx
- ThemeProvider
- MomentsSection.tsx
- homeData.ts
- JankMonitor.tsx
- ReactButton.tsx
- appGate.ts
- Reorderable.tsx
- trending-sync/index.ts
- TopCluster.tsx
- AlexBubble.tsx
- AppleDock
- EqualizerPanel.tsx
- layout.ts
- AuthScreen
- AppBackground.tsx
- skin.ts
- ToonTile.tsx
- SpaceLyrics.tsx
- lab-publish.js
- CardFrame.tsx
- social.ts
- useScreenSize
- SettingsLook.tsx
- alexBrain.ts
- GenresStep.tsx
- ScreenSize.tsx
- pill.ts
- TicketPost.tsx
- FileCache
- public.note_player_wanted
- player-cache.mjs
- FloatingDock
- country.ts
- images.ts
- ActionSheetProvider
- coverTint.ts
- 001_init.sql
- 020_notifications.sql
- ThemeShelf.tsx
- AccountDrawer
- DockIcons.tsx
- liquidEpoch.ts
- lastThumb
- coverGradient.ts
- public
- crashReports.ts
- HallPanel.tsx
- MiniPlayer.tsx
- AppIconScreen
- getBrowseSession
- presets.ts
- ref_fs
- ZyxDock
- fonts.ts
- android-signing.js
- ToonSnow.tsx
- walk
- android-release-tuning.js
- DetentSlider
- ZyxIcons.tsx
- playerStage.ts
- readPosts.ts
- net.ts
- ref_react_native_async_storage_async_storage
- lab-prune.js
- SwipeBack
- FxSource
- VinylProps
- scenes.ts
- public.post_rows
- Ctx
- LiveTabScreen
- CoverRing
- build-number.js
- Props
- Props
- 007_trending.sql
- 014_donations.sql
- setAlexLook
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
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
- `open()` --calls--> `log()`  [EXTRACTED]
  src/components/AlexBubble.tsx → src/data/applog.ts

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

## Communities (153 total, 15 thin omitted)

### Community 0 - "ref_react"
Cohesion: 0.04
Nodes (136): styles, AvatarFrame(), CenterItem, CenterMenu(), styles, Count(), CropRect, SPRING (+128 more)

### Community 1 - "LoopPost.tsx"
Cohesion: 0.04
Nodes (98): CommentsPopup(), load(), remove(), send(), styles, FollowRow, PersonPopup(), cache (+90 more)

### Community 2 - "ThemeProvider.tsx"
Cohesion: 0.04
Nodes (89): solidShadow(), EnterFrom, noteOrientation(), useRotateEnter(), ProfileHero(), SupportCard(), Chevron(), Group() (+81 more)

### Community 3 - "useTheme"
Cohesion: 0.07
Nodes (73): useActionSheet(), BackdropBlur(), CreateRoomPopup(), myPlaylists(), squareRadius(), HomeBento, HomeTabTiles(), styles (+65 more)

### Community 4 - "Text"
Cohesion: 0.05
Nodes (78): titleBar(), InputBody(), label(), seg(), AttachPicker(), row(), section(), tabBtn() (+70 more)

### Community 5 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (84): Star(), styles, toon, TOON_STARS, WrapPill(), open(), wrapReady(), artistCode() (+76 more)

### Community 7 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (51): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+43 more)

### Community 8 - "kit.tsx"
Cohesion: 0.07
Nodes (51): SPRING, H, hapticTick(), SPRING, AboutStep(), AGE_IDS, AGES, Chip() (+43 more)

### Community 9 - "appIcons.ts"
Cohesion: 0.03
Nodes (7): AppIcon, native, PARTNER_ICONS, WORD_COLORS, WORD_SHAPES, WordColor, WordShape

### Community 10 - "db.ts"
Cohesion: 0.06
Nodes (60): Item, alexReact(), addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, deletePlaylist() (+52 more)

### Community 11 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (48): clamp(), CoverCropper(), band(), done(), draw(), BoldIcon(), PLANE_D, RepostIcon() (+40 more)

### Community 12 - "HaloPlayer.tsx"
Cohesion: 0.06
Nodes (49): usePlayerActive(), Slider(), set(), useProgress(), Backdrop, css(), EASY, fmt() (+41 more)

### Community 13 - "alex.ts"
Cohesion: 0.03
Nodes (15): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+7 more)

### Community 14 - "NowPlayingScreen.tsx"
Cohesion: 0.07
Nodes (50): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce(), cache (+42 more)

### Community 15 - "rooms.ts"
Cohesion: 0.08
Nodes (52): create(), send(), myPosition(), RoomSync(), Sync(), Active, activeSubs, Bridge (+44 more)

### Community 16 - "FireplacePlayer.tsx"
Cohesion: 0.05
Nodes (34): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+26 more)

### Community 17 - "log"
Cohesion: 0.07
Nodes (46): log(), ALL_ON, Flags, flags, resetVinylFlags(), safeGet(), setVinylFlag(), subs (+38 more)

### Community 18 - "fxEngine.ts"
Cohesion: 0.05
Nodes (41): Api, Buf, buildChain(), buildEq(), cacheDir(), chainKey(), Ctx, eq (+33 more)

### Community 19 - "PlayerProvider.tsx"
Cohesion: 0.07
Nodes (40): bigThumb(), bgStats, getTaste(), localUri(), makeT(), artistKey(), GENRE_QUERY, genreCache (+32 more)

### Community 20 - "SearchScreen.tsx"
Cohesion: 0.08
Nodes (36): useGlass(), loadTaste(), useDiscover(), Stagger(), useSongMenu(), getRecent(), Fn, onSearchFocusRequest() (+28 more)

### Community 21 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (39): CloseZone(), QueueSheet, useSoundSheet(), useFxMode(), useFxSpeed(), BeachScene, buildBeach(), band() (+31 more)

### Community 22 - "applog.ts"
Cohesion: 0.08
Nodes (43): activeAt, blackBox(), checkFrameLoop(), chunkKey(), clearLog(), crumbs, crumbsWithin(), dayOf() (+35 more)

### Community 23 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 24 - "Nav.tsx"
Cohesion: 0.06
Nodes (31): Cam, cam(), QrScannerHost(), Scanner(), add(), btn(), onCode(), styles (+23 more)

### Community 25 - "cacheGet"
Cohesion: 0.10
Nodes (40): prefetchThumbs(), CHECKED(), HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor() (+32 more)

### Community 26 - "frames.ts"
Cohesion: 0.05
Nodes (16): LayeredFrame, WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FRAME_SWINGS, FrameFx (+8 more)

### Community 27 - "ActionSheet.tsx"
Cohesion: 0.06
Nodes (35): ActionRow(), Colors, Content, CustomBody, ExtraAction, Header, IconName, ORIENTATIONS (+27 more)

### Community 28 - "kvGet"
Cohesion: 0.13
Nodes (34): currentAccount(), kvGet(), copyIntoApp(), deleteAppFile(), rebaseAppFile(), checkNameTag(), CoverTone, CropRect (+26 more)

### Community 29 - "Flow.tsx"
Cohesion: 0.13
Nodes (35): choose(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout() (+27 more)

### Community 30 - "CollectionScreen.tsx"
Cohesion: 0.09
Nodes (31): FadeBottom(), MaskedView, Ctx, GlassScroll(), DOT_RED(), DotMark(), getPlaylist(), reorderLiked() (+23 more)

### Community 31 - "Ambient.tsx"
Cohesion: 0.07
Nodes (35): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+27 more)

### Community 32 - "audioPlayer.ts"
Cohesion: 0.09
Nodes (28): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+20 more)

### Community 33 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (35): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+27 more)

### Community 34 - "downloads.ts"
Cohesion: 0.10
Nodes (36): getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey(), dir() (+28 more)

### Community 35 - "AccountDrawer.tsx"
Cohesion: 0.07
Nodes (31): DOT_WELL_DARK, drawerDim, drawerShift, Icon, pushSubs, styles, subs, SUPPORT (+23 more)

### Community 36 - "GlassLayer.tsx"
Cohesion: 0.08
Nodes (29): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+21 more)

### Community 37 - "SectionScreen.tsx"
Cohesion: 0.09
Nodes (31): BentoTile(), ChipsRow(), popEdge(), SmartImage(), CardDeck(), coverEdge(), SectionKind, SectionPage (+23 more)

### Community 38 - "VinylPlayer.tsx"
Cohesion: 0.12
Nodes (33): AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder, FALLBACK, fmt() (+25 more)

### Community 39 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 40 - "LyricsView.tsx"
Cohesion: 0.10
Nodes (31): useSheetOpen(), markRender(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState (+23 more)

### Community 41 - "Alex.tsx"
Cohesion: 0.11
Nodes (24): Alex(), AlexChoice(), AlexLive(), EYES_FX, HOLD, Alex2D, AlexPixel, EYES (+16 more)

### Community 42 - "kvSet"
Cohesion: 0.15
Nodes (31): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+23 more)

### Community 43 - "EffectOverlay.tsx"
Cohesion: 0.12
Nodes (30): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+22 more)

### Community 44 - "usePlayerPick"
Cohesion: 0.15
Nodes (26): getTopArtists(), isSaved(), setSaved(), useDbVersion(), explore(), homeFeed(), once(), useRemote() (+18 more)

### Community 45 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 46 - "LogScreen"
Cohesion: 0.13
Nodes (24): DayMeta, getDayLines(), listLogDays(), scrubLog(), isStableBuild(), DayHealth, installDeviceReport(), reportDevice() (+16 more)

### Community 47 - "audio"
Cohesion: 0.19
Nodes (28): audio(), applyEq(), applyMode(), bufferSource(), catchUp(), context(), crossfadeSource(), dropSource() (+20 more)

### Community 48 - "SoundSheet.tsx"
Cohesion: 0.14
Nodes (26): SheetAction, SheetColors, pickSleep(), liveSleepTimer(), PRESETS, sleepLeftMinutes(), useSleepTimerSheet(), Label() (+18 more)

### Community 49 - "HomeScreen.tsx"
Cohesion: 0.09
Nodes (22): HOME_TAB_ORDER, circle, HEADER_GAP, HEADER_H, HEADER_SIDE, MaskedView, ScrollEdge(), StatusVeil() (+14 more)

### Community 50 - "QueueSheet.tsx"
Cohesion: 0.09
Nodes (19): DarkGlass(), Cover(), MaskedView, openListeners, Sheet(), row(), SheetProps, SPRING (+11 more)

### Community 51 - "AudioModeSheet.tsx"
Cohesion: 0.11
Nodes (25): Airplay, airplay(), AudioModeHost(), MenuPop(), openAudioMode(), OutputChip(), Piece(), PRESETS (+17 more)

### Community 52 - "ref_shopify_react_native_skia"
Cohesion: 0.13
Nodes (22): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, VinylBackdrop (+14 more)

### Community 53 - "PlayerTransition.tsx"
Cohesion: 0.09
Nodes (23): Freeze(), Pending, Suspender(), ArtSlab(), GlassInside(), MaskedView, NoLens(), ActiveContext (+15 more)

### Community 54 - "types.ts"
Cohesion: 0.12
Nodes (26): GlassMaterial, LensMaterial, en, Language, LANGUAGES, vi, AccentId, PopSettings (+18 more)

### Community 55 - "HomeScreen"
Cohesion: 0.09
Nodes (18): HomeSwitcher(), onHomeReselect(), RequestableTab, shownSubs, subs, tabSubs, greetingKey(), HomeScreen() (+10 more)

### Community 56 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 57 - "ytmusic"
Cohesion: 0.12
Nodes (22): play(), AppUpdater(), musicBusy(), stopMusic(), ToonFill(), flushLog(), musicSupported, toTrack() (+14 more)

### Community 58 - "AppleDock.tsx"
Cohesion: 0.11
Nodes (21): AM, amBottom(), amEndPadding(), Cell(), lastRef, LENS, SNAP, SQUISH (+13 more)

### Community 59 - "ytmusic.ts"
Cohesion: 0.09
Nodes (22): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+14 more)

### Community 60 - "getPlaylists"
Cohesion: 0.14
Nodes (21): myTracks(), songItems(), dbVersion(), getLikedIds(), getPlaylists(), getPlaylistTracks(), getSaved(), subscribeDb() (+13 more)

### Community 61 - "mock.ts"
Cohesion: 0.12
Nodes (22): PresenceReporter(), fetchSharedPlaylist(), followers, genres, Item, madeForYou, newReleases, profile (+14 more)

### Community 62 - "useDraggable.ts"
Cohesion: 0.14
Nodes (19): DOCK_GAP, DOCK_PADDING, dockCell(), targetPosition(), anchorKey(), DOCK_RESIZE, isOver(), mergeSlot() (+11 more)

### Community 63 - "lyrics.ts"
Cohesion: 0.16
Nodes (18): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+10 more)

### Community 64 - "ProfileHeroCard.tsx"
Cohesion: 0.14
Nodes (18): CookieAvatar(), cookiePath(), onImagePill(), onImageText(), Icon, MaskView, ProfileHeroCard(), ProfileRound (+10 more)

### Community 65 - "AvatarFrame.tsx"
Cohesion: 0.18
Nodes (20): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+12 more)

### Community 66 - "ThemeProvider"
Cohesion: 0.13
Nodes (20): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), usePal(), isAccentId(), isSkin(), skinPalette() (+12 more)

### Community 67 - "MomentsSection.tsx"
Cohesion: 0.15
Nodes (19): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+11 more)

### Community 68 - "homeData.ts"
Cohesion: 0.15
Nodes (19): ArtistRef, artistRefKey(), charts(), findArtist(), loadTrending(), loadTrendingIn(), RANGE_MATCH, remote (+11 more)

### Community 69 - "JankMonitor.tsx"
Cohesion: 0.18
Nodes (18): release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M (+10 more)

### Community 70 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 71 - "appGate.ts"
Cohesion: 0.16
Nodes (17): supabase, AppGateLock(), appBuildNumber(), channelName(), check(), GateState, getState(), listeners (+9 more)

### Community 72 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 73 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 74 - "TopCluster.tsx"
Cohesion: 0.16
Nodes (16): openAccountDrawer(), CLUSTER_H, CLUSTER_W, styles, TopCluster(), useAccountMenu(), fetchNotifications(), markAllRead() (+8 more)

### Community 75 - "AlexBubble.tsx"
Cohesion: 0.17
Nodes (16): AlexBubble(), open(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles (+8 more)

### Community 76 - "AppleDock"
Cohesion: 0.14
Nodes (13): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), DOCK_SPRING, dockCollapse (+5 more)

### Community 77 - "EqualizerPanel.tsx"
Cohesion: 0.18
Nodes (17): BandZone(), set(), EqualizerPanel(), hz(), styles, tick(), EQ_FREQS, EQ_MAX (+9 more)

### Community 78 - "layout.ts"
Cohesion: 0.15
Nodes (17): clamp(), DOCK_THICKNESS, dockRect(), edgeVertical(), FULL_LENGTH, LAND_COL, MiniRect, miniSize() (+9 more)

### Community 79 - "AuthScreen"
Cohesion: 0.19
Nodes (19): cleanUsername(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field(), forgot() (+11 more)

### Community 80 - "AppBackground.tsx"
Cohesion: 0.20
Nodes (11): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground() (+3 more)

### Community 81 - "skin.ts"
Cohesion: 0.12
Nodes (14): cache, cartoon(), DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT, material(), rgb() (+6 more)

### Community 82 - "ToonTile.tsx"
Cohesion: 0.16
Nodes (16): Foot(), ToonBlock(), TOON_GAP, ToonTile(), hex(), jobs, line, lum() (+8 more)

### Community 83 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 84 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 85 - "CardFrame.tsx"
Cohesion: 0.20
Nodes (14): Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh(), Inside() (+6 more)

### Community 86 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 87 - "useScreenSize"
Cohesion: 0.42
Nodes (17): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+9 more)

### Community 88 - "SettingsLook.tsx"
Cohesion: 0.21
Nodes (16): DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview(), styles, ThemePreview() (+8 more)

### Community 89 - "alexBrain.ts"
Cohesion: 0.17
Nodes (16): AlexMood, AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt() (+8 more)

### Community 90 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 91 - "ScreenSize.tsx"
Cohesion: 0.13
Nodes (10): Size, SizeContext, ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot (+2 more)

### Community 92 - "pill.ts"
Cohesion: 0.26
Nodes (13): ArtistCard(), HeroPager(), MediaCard(), PICK_W, PickCard(), styles, coverEdgeSunk(), coverTray() (+5 more)

### Community 93 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 94 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 95 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 96 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 97 - "FloatingDock"
Cohesion: 0.17
Nodes (11): DropPreview(), DockIcon(), FloatingDock(), PlayerItem(), withAlpha(), computeLayout(), dockSize(), isVertical() (+3 more)

### Community 98 - "country.ts"
Cohesion: 0.18
Nodes (13): BY_CODE, COUNTRIES, countryName(), ENGLISH_HOME, getCountry(), OLD_REGIONS, picked, queryFor() (+5 more)

### Community 99 - "images.ts"
Cohesion: 0.25
Nodes (12): setPlaylistCover(), deleteAppFile(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), changeCover() (+4 more)

### Community 100 - "ActionSheetProvider"
Cohesion: 0.19
Nodes (9): ActionSheetProvider(), goArtist(), renderBody(), songActions(), mainArtist(), Thumb(), getToastImpl(), setToastImpl() (+1 more)

### Community 101 - "coverTint.ts"
Cohesion: 0.23
Nodes (11): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+3 more)

### Community 102 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 103 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 105 - "AccountDrawer"
Cohesion: 0.23
Nodes (10): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+2 more)

### Community 106 - "DockIcons.tsx"
Cohesion: 0.22
Nodes (9): DockGlyph(), FALLBACK, ICONS, Id, LiveGlyph(), ICONS, TabIcon(), useActiveRoom() (+1 more)

### Community 107 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 108 - "lastThumb"
Cohesion: 0.26
Nodes (13): albumPlaylistId(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf() (+5 more)

### Community 109 - "coverGradient.ts"
Cohesion: 0.28
Nodes (11): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), gradientOf(), palette() (+3 more)

### Community 110 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 111 - "crashReports.ts"
Cohesion: 0.21
Nodes (8): AFFECTED, installedNativeVersion(), UpdateNotice(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), initSentry()

### Community 112 - "HallPanel.tsx"
Cohesion: 0.24
Nodes (9): HallPanel(), styles, tick(), Zone(), set(), HALL_KEYS, HallKey, setHallLevel() (+1 more)

### Community 113 - "MiniPlayer.tsx"
Cohesion: 0.20
Nodes (9): MP_THICKNESS, useFrame(), clampV(), MiniPlayer(), styles, playerOrigin, GLIDE, LiveAnchor (+1 more)

### Community 114 - "AppIconScreen"
Cohesion: 0.27
Nodes (12): appIconPending(), applyOnLeave(), currentAppIcon(), nativeIcon(), setAppIcon(), wordIconId(), AppIconScreen(), iconTile() (+4 more)

### Community 115 - "getBrowseSession"
Cohesion: 0.23
Nodes (12): getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getSuggestions(), getYTLyrics() (+4 more)

### Community 116 - "presets.ts"
Cohesion: 0.22
Nodes (8): flake(), ThemeArt(), face(), defaultTheme, AMBIENT_PRESETS, Palette, PRESET_ORDER, PRESETS

### Community 117 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 118 - "ZyxDock"
Cohesion: 0.24
Nodes (7): DockTab(), ZyxDock(), goSearch(), onBubbleHold(), onBubblePress(), openPlayer(), squish()

### Community 119 - "fonts.ts"
Cohesion: 0.22
Nodes (7): DISPLAY_FONT, epochSubs, fontsLoaded(), HAND_FONT, NO_FONT, POP_FONT, waiting

### Community 120 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 121 - "ToonSnow.tsx"
Cohesion: 0.33
Nodes (8): FallingFlake, FallingSnow(), Flake(), LAYERS, rng(), SnowCap, snowCapPath(), styles

### Community 122 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 123 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 124 - "DetentSlider"
Cohesion: 0.29
Nodes (3): DetentSlider(), follow(), nearest()

### Community 125 - "ZyxIcons.tsx"
Cohesion: 0.50
Nodes (7): TabIcon(), Icon(), FeedIcon(), ForYouIcon(), line(), P, RoomIcon()

### Community 126 - "playerStage.ts"
Cohesion: 0.32
Nodes (6): listeners, Stage, stage, subscribe(), useAmbientOff(), usePlayerUp()

### Community 127 - "readPosts.ts"
Cohesion: 0.43
Nodes (7): comment(), openPost(), isPostRead(), load(), markPostRead(), subs, usePostRead()

### Community 128 - "net.ts"
Cohesion: 0.36
Nodes (6): checkNetwork(), isOnline(), listeners, schedule(), set(), useOffline()

### Community 129 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.38
Nodes (6): getAudio(), getAudioOnce(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 130 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 131 - "SwipeBack"
Cohesion: 0.38
Nodes (5): SwipeBack(), leaveWorklet(), onActivate(), onDeactivate(), swipeLog()

### Community 134 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 135 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 137 - "LiveTabScreen"
Cohesion: 0.47
Nodes (5): LiveTabScreen(), askCode(), goLive(), join(), open()

### Community 138 - "CoverRing"
Cohesion: 0.33
Nodes (4): CoverRing(), fmtTime(), ringOf(), coverBlock()

### Community 139 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 142 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 143 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 144 - "setAlexLook"
Cohesion: 0.67
Nodes (3): setAlexLook(), pick(), rename()

## Knowledge Gaps
- **15 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `ref_react`, `LoopPost.tsx`, `ThemeProvider.tsx`, `useTheme`, `WrapScreen.tsx`, `MyCollectionScreen.tsx`, `kit.tsx`, `db.ts`, `LibraryScreen.tsx`, `HaloPlayer.tsx`, `NowPlayingScreen.tsx`, `rooms.ts`, `FireplacePlayer.tsx`, `SearchScreen.tsx`, `BeachPlayer.tsx`, `applog.ts`, `Nav.tsx`, `ActionSheet.tsx`, `Flow.tsx`, `CollectionScreen.tsx`, `AlexMessage.tsx`, `AccountDrawer.tsx`, `SectionScreen.tsx`, `VinylPlayer.tsx`, `LyricsView.tsx`, `kvSet`, `usePlayerPick`, `perfFlags.ts`, `LogScreen`, `SoundSheet.tsx`, `HomeScreen.tsx`, `QueueSheet.tsx`, `AudioModeSheet.tsx`, `HomeScreen`, `ytmusic`, `AppleDock.tsx`, `ProfileHeroCard.tsx`, `MomentsSection.tsx`, `ReactButton.tsx`, `appGate.ts`, `AlexBubble.tsx`, `AppleDock`, `EqualizerPanel.tsx`, `AuthScreen`, `ToonTile.tsx`, `SpaceLyrics.tsx`, `SettingsLook.tsx`, `GenresStep.tsx`, `pill.ts`, `TicketPost.tsx`, `FloatingDock`, `ActionSheetProvider`, `ThemeShelf.tsx`, `AccountDrawer`, `DockIcons.tsx`, `HallPanel.tsx`, `AppIconScreen`, `ZyxDock`, `LiveTabScreen`, `CoverRing`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.0353079429517654 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `ref_react`, `LoopPost.tsx`, `ThemeProvider.tsx`, `Text`, `WrapScreen.tsx`, `MyCollectionScreen.tsx`, `kit.tsx`, `db.ts`, `LibraryScreen.tsx`, `HaloPlayer.tsx`, `NowPlayingScreen.tsx`, `rooms.ts`, `PlayerProvider.tsx`, `SearchScreen.tsx`, `Nav.tsx`, `ActionSheet.tsx`, `Flow.tsx`, `CollectionScreen.tsx`, `Ambient.tsx`, `AlexMessage.tsx`, `AccountDrawer.tsx`, `SectionScreen.tsx`, `LyricsView.tsx`, `usePlayerPick`, `LogScreen`, `HomeScreen.tsx`, `QueueSheet.tsx`, `AudioModeSheet.tsx`, `ref_shopify_react_native_skia`, `PlayerTransition.tsx`, `HomeScreen`, `ytmusic`, `AppleDock.tsx`, `useDraggable.ts`, `ProfileHeroCard.tsx`, `ThemeProvider`, `MomentsSection.tsx`, `appGate.ts`, `Reorderable.tsx`, `AlexBubble.tsx`, `AppleDock`, `AppBackground.tsx`, `SettingsLook.tsx`, `ScreenSize.tsx`, `pill.ts`, `TicketPost.tsx`, `FloatingDock`, `ActionSheetProvider`, `ThemeShelf.tsx`, `AccountDrawer`, `MiniPlayer.tsx`, `AppIconScreen`, `ZyxDock`, `fonts.ts`, `SwipeBack`, `LiveTabScreen`?**
  _High betweenness centrality (0.058) - this node is a cross-community bridge._
- **Should `LoopPost.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.04392803598200899 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `ref_react`, `LoopPost.tsx`, `ThemeProvider.tsx`, `useTheme`, `WrapScreen.tsx`, `kit.tsx`, `appIcons.ts`, `db.ts`, `LibraryScreen.tsx`, `rooms.ts`, `FireplacePlayer.tsx`, `fxEngine.ts`, `PlayerProvider.tsx`, `applog.ts`, `Nav.tsx`, `cacheGet`, `ActionSheet.tsx`, `AlexMessage.tsx`, `downloads.ts`, `AccountDrawer.tsx`, `GlassLayer.tsx`, `VinylPlayer.tsx`, `LyricsView.tsx`, `kvSet`, `perfFlags.ts`, `LogScreen`, `audio`, `HomeScreen.tsx`, `HomeScreen`, `soundcloudImport.ts`, `ytmusic`, `useDraggable.ts`, `lyrics.ts`, `ThemeProvider`, `MomentsSection.tsx`, `JankMonitor.tsx`, `appGate.ts`, `TopCluster.tsx`, `AlexBubble.tsx`, `alexBrain.ts`, `GenresStep.tsx`, `ActionSheetProvider`, `coverTint.ts`, `liquidEpoch.ts`, `coverGradient.ts`, `crashReports.ts`, `AppIconScreen`, `fonts.ts`, `net.ts`, `SwipeBack`, `LiveTabScreen`?**
  _High betweenness centrality (0.045) - this node is a cross-community bridge._
- **Should `ThemeProvider.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.043202668890742285 - nodes in this community are weakly interconnected._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.06732117812061711 - nodes in this community are weakly interconnected._