# Graph Report - code  (2026-12-23)

## Corpus Check
- 322 files · ~440,767 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4140 nodes · 14676 edges · 147 communities (134 shown, 13 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 101 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- useTheme
- useNav
- useT
- WrapScreen.tsx
- Text
- currentAccount
- db.ts
- rooms.ts
- LibraryScreen.tsx
- FloatingDock.tsx
- HomeScreen.tsx
- MyCollectionScreen.tsx
- SearchScreen.tsx
- alex.ts
- NowPlayingScreen.tsx
- HaloPlayer.tsx
- appIcons.ts
- PlayerProvider.tsx
- CollectionScreen
- AppleDock.tsx
- SwipeBack.tsx
- Tap.tsx
- Ambient.tsx
- ActionSheet.tsx
- kvGet
- Flow.tsx
- fxEngine.ts
- 015_music_rooms.sql
- kvSet
- ThemeStudioScreen.tsx
- FireplacePlayer.tsx
- ThemeProvider.tsx
- BeachPlayer.tsx
- log
- frames.ts
- audioPlayer.ts
- AlexMessage.tsx
- ArtistScreen.tsx
- VinylPlayer.tsx
- LogScreen.tsx
- public.profiles
- CollectionScreen.tsx
- EffectOverlay.tsx
- applyMode
- ProfileHeroCard.tsx
- HomeSwitcher.tsx
- MuseumScreen.tsx
- LogOverview.tsx
- SoundSheet.tsx
- QueueSheet.tsx
- types.ts
- ScreenSize.tsx
- applog.ts
- Cover.tsx
- AudioModeSheet.tsx
- coverTint.ts
- PlayerTransition.tsx
- mock.ts
- perfFlags.ts
- soundcloudImport.ts
- ytmusic.ts
- AvatarFrame.tsx
- LyricsView.tsx
- ref_shopify_react_native_skia
- kit.tsx
- ref_react_native
- AboutStep.tsx
- ref_react
- lyrics.ts
- GlassLayer.tsx
- cacheGet
- skin.ts
- trending-sync/index.ts
- AlexBubble.tsx
- pop.ts
- ThemeShelf.tsx
- LookStep.tsx
- EqualizerPanel.tsx
- SpaceLyrics.tsx
- AppBackground.tsx
- lab-publish.js
- social.ts
- TabHeader.tsx
- appGate.ts
- RoomCoverPicker.tsx
- Glass.tsx
- GenresStep.tsx
- TicketPost.tsx
- public.note_player_wanted
- player-cache.mjs
- AlexFlat.tsx
- presence.ts
- ref_react_native_async_storage_async_storage
- Alex.tsx
- liquidEpoch.ts
- SettingsLook.tsx
- getBrowseSession
- 001_init.sql
- 020_notifications.sql
- Lens.tsx
- InsideStep.tsx
- coverGradient.ts
- public
- hapticTick
- crashReports.ts
- HallPanel.tsx
- AppIconScreen.tsx
- blackbox.ts
- HomeScreen
- loadFonts
- donations.ts
- lastThumb
- ref_fs
- genreCache.ts
- GlassLab.tsx
- homeEvents.ts
- android-signing.js
- FileCache
- walk
- android-release-tuning.js
- DetentSlider
- alexEyes.ts
- playerStage.ts
- readPosts.ts
- currentAppIcon
- smokeTones.ts
- ref_react_native_safe_area_context
- lab-prune.js
- FxSource
- VinylProps
- scenes.ts
- snowflakes.ts
- public.post_rows
- audio
- build-number.js
- matchAll
- 007_trending.sql
- 014_donations.sql
- setAlexLook
- NativeIcons
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 350 edges
2. `useTheme()` - 305 edges
3. `Tap()` - 266 edges
4. `useT()` - 224 edges
5. `log()` - 144 edges
6. `SmartImage()` - 97 edges
7. `kvSet()` - 97 edges
8. `kvGet()` - 92 edges
9. `useNav()` - 90 edges
10. `LibraryScreen()` - 86 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `set()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/Slider.tsx → src/components/haptics.ts
- `clear()` --indirect_call--> `clearLog()`  [INFERRED]
  src/screens/LogScreen.tsx → src/data/applog.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `row()` --calls--> `Text()`  [EXTRACTED]
  src/components/AccountDrawer.tsx → src/components/T.tsx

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

## Communities (147 total, 13 thin omitted)

### Community 0 - "useTheme"
Cohesion: 0.05
Nodes (97): useContentInsets(), GlassFill(), glassShadow(), PopPressFill(), popShadowOffset(), solidShadow(), HomeBento, HomeTabTiles() (+89 more)

### Community 1 - "useNav"
Cohesion: 0.04
Nodes (104): CommentsPopup(), load(), remove(), send(), styles, FollowRow, Person, PersonPopup() (+96 more)

### Community 2 - "useT"
Cohesion: 0.06
Nodes (86): useActionSheet(), SmartImage(), CreateRoomPopup(), myPlaylists(), squareRadius(), TabTile(), alpha(), Avatar() (+78 more)

### Community 3 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (84): Star(), styles, toon, TOON_STARS, WrapPill(), open(), WrapData, artistCode() (+76 more)

### Community 4 - "Text"
Cohesion: 0.05
Nodes (70): titleBar(), InputBody(), AppGateLock(), styles, OutputChip(), label(), seg(), DeckCard() (+62 more)

### Community 5 - "currentAccount"
Cohesion: 0.07
Nodes (69): openAccountDrawer(), AlexBubble(), AvatarFrame(), Count(), BORDER_COLORS, RingAvatar(), StreakAvatar(), styles (+61 more)

### Community 6 - "db.ts"
Cohesion: 0.06
Nodes (71): myTracks(), playlistItems(), songItems(), alexReact(), addToPlaylist(), changed(), ContextKind, createPlaylist() (+63 more)

### Community 7 - "rooms.ts"
Cohesion: 0.05
Nodes (66): create(), Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu() (+58 more)

### Community 9 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (55): clamp(), CoverCropper(), band(), done(), draw(), CropRect, SPRING, styles (+47 more)

### Community 10 - "FloatingDock.tsx"
Cohesion: 0.05
Nodes (57): Cover(), DropPreview(), DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles (+49 more)

### Community 11 - "HomeScreen.tsx"
Cohesion: 0.07
Nodes (56): BUBBLE_MIN, HOME_TAB_ORDER, getTopArtists(), isSaved(), setSaved(), useDbVersion(), artistRefKey(), explore() (+48 more)

### Community 12 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (46): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+38 more)

### Community 13 - "SearchScreen.tsx"
Cohesion: 0.06
Nodes (55): play(), useDockCollapse(), useFrame(), Discover, DiscoverGrid(), DiscoverSide(), loadTaste(), SearchDiscover() (+47 more)

### Community 14 - "alex.ts"
Cohesion: 0.03
Nodes (15): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+7 more)

### Community 15 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (46): useSheetOpen(), useBounce(), Slider(), set(), crumb(), ClassicNowPlaying(), controlRow(), controls() (+38 more)

### Community 16 - "HaloPlayer.tsx"
Cohesion: 0.07
Nodes (53): LyricsView(), CloseZone(), usePlayerActive(), QueueSheet, useSoundSheet(), useLyrics(), useFxMode(), useFxSpeed() (+45 more)

### Community 18 - "PlayerProvider.tsx"
Cohesion: 0.05
Nodes (50): bigThumb(), Item, bgStats, ListenStats, PlayContext, RecentItem, Taste, localUri() (+42 more)

### Community 19 - "CollectionScreen"
Cohesion: 0.07
Nodes (51): setPlaylistCover(), backfillCovers(), Batch, batches, batchOf(), busy, cancelBatch(), coverKey() (+43 more)

### Community 20 - "AppleDock.tsx"
Cohesion: 0.06
Nodes (44): AM, amBottom(), amEndPadding(), Cell(), lastRef, LENS, SNAP, SQUISH (+36 more)

### Community 21 - "SwipeBack.tsx"
Cohesion: 0.06
Nodes (42): AppleDock(), armHold(), begin(), release(), squish(), startLensUI(), BaseCell(), DOCK_SPRING (+34 more)

### Community 22 - "Tap.tsx"
Cohesion: 0.06
Nodes (43): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+35 more)

### Community 23 - "Ambient.tsx"
Cohesion: 0.10
Nodes (47): useScreenSize(), AmbientEffect(), AURORA_BANDS, AuroraRibbons(), bakeSheet(), clockBase, CoffeeBeans(), getStarSprites() (+39 more)

### Community 24 - "ActionSheet.tsx"
Cohesion: 0.05
Nodes (35): ActionRow(), ActionSheetProvider(), goArtist(), renderBody(), songActions(), BentoTile(), ChipsRow(), Colors (+27 more)

### Community 25 - "kvGet"
Cohesion: 0.07
Nodes (45): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentsSection(), open(), OFFICE (+37 more)

### Community 26 - "Flow.tsx"
Cohesion: 0.11
Nodes (44): AlexPixel, choose(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS (+36 more)

### Community 27 - "fxEngine.ts"
Cohesion: 0.05
Nodes (40): Api, Buf, buildChain(), cacheDir(), chainKey(), Ctx, eq, EQ_Q (+32 more)

### Community 28 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 29 - "kvSet"
Cohesion: 0.11
Nodes (42): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+34 more)

### Community 30 - "ThemeStudioScreen.tsx"
Cohesion: 0.06
Nodes (32): GLASS_MATERIALS, GLASS_TYPES, flake(), ThemeArt(), copyIntoApp(), deleteAppFile(), face(), NEON_COLORS (+24 more)

### Community 31 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (33): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+25 more)

### Community 32 - "ThemeProvider.tsx"
Cohesion: 0.09
Nodes (38): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), isAccentId(), isLightBg() (+30 more)

### Community 33 - "BeachPlayer.tsx"
Cohesion: 0.09
Nodes (33): usePlayerTransition(), BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes() (+25 more)

### Community 34 - "log"
Cohesion: 0.09
Nodes (37): open(), log(), setLogContext(), suggestNext(), Cached, cachedList(), clientToken(), core() (+29 more)

### Community 35 - "frames.ts"
Cohesion: 0.05
Nodes (12): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+4 more)

### Community 36 - "audioPlayer.ts"
Cohesion: 0.09
Nodes (28): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+20 more)

### Community 37 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (35): Alex(), AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close() (+27 more)

### Community 38 - "ArtistScreen.tsx"
Cohesion: 0.10
Nodes (31): GlassScroll(), coverEdge(), onImagePill(), onImageText(), ProfileHeroCard(), RecentCard(), ToonFill(), StretchyBg() (+23 more)

### Community 39 - "VinylPlayer.tsx"
Cohesion: 0.11
Nodes (35): vinylArt, AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder, FALLBACK (+27 more)

### Community 40 - "LogScreen.tsx"
Cohesion: 0.08
Nodes (31): fmtTime(), KEEP_DAYS, LogTag, pad(), useLog(), isStableBuild(), copyDay(), ALL_ON (+23 more)

### Community 41 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 42 - "CollectionScreen.tsx"
Cohesion: 0.10
Nodes (27): FadeBottom(), MaskedView, DOT_RED(), DotMark(), Action, getPlaylist(), setPlaylistPublic(), COVERS() (+19 more)

### Community 43 - "EffectOverlay.tsx"
Cohesion: 0.12
Nodes (30): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+22 more)

### Community 44 - "applyMode"
Cohesion: 0.18
Nodes (29): applyEq(), applyMode(), bufferSource(), buildEq(), catchUp(), context(), crossfadeSource(), dropSource() (+21 more)

### Community 45 - "ProfileHeroCard.tsx"
Cohesion: 0.11
Nodes (25): Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh(), Inside() (+17 more)

### Community 46 - "HomeSwitcher.tsx"
Cohesion: 0.11
Nodes (24): HomeTabId, TabIcon(), EASE, HomeSwitcher(), Icon(), KEY, ORDER, styles (+16 more)

### Community 47 - "MuseumScreen.tsx"
Cohesion: 0.11
Nodes (23): CardDeck(), Deck(), goTo(), settle(), DeckItem, mod(), Props, SPRING (+15 more)

### Community 48 - "LogOverview.tsx"
Cohesion: 0.13
Nodes (20): DayMeta, dayOf(), getDayLines(), LogLine, DayHealth, installDeviceReport(), reportDevice(), sb() (+12 more)

### Community 49 - "SoundSheet.tsx"
Cohesion: 0.16
Nodes (25): SheetColors, pickSleep(), liveSleepTimer(), PRESETS, sleepLeftMinutes(), useSleepTimerSheet(), Label(), SleepTile() (+17 more)

### Community 50 - "QueueSheet.tsx"
Cohesion: 0.09
Nodes (18): DarkGlass(), HeavyContext, LIGHT_OPEN, useHeavyReady(), MaskedView, openListeners, Sheet(), row() (+10 more)

### Community 51 - "types.ts"
Cohesion: 0.12
Nodes (26): GlassMaterial, LensMaterial, LiveAnchor, Language, AccentId, PopSettings, AmbientPresetId, ThemePresetId (+18 more)

### Community 52 - "ScreenSize.tsx"
Cohesion: 0.11
Nodes (22): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+14 more)

### Community 53 - "applog.ts"
Cohesion: 0.15
Nodes (26): activeAt, checkFrameLoop(), chunkKey(), clearLog(), crumbs, crumbsWithin(), flushLog(), installAppLog() (+18 more)

### Community 54 - "Cover.tsx"
Cohesion: 0.16
Nodes (18): ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, MEDIA_W, MediaCard() (+10 more)

### Community 55 - "AudioModeSheet.tsx"
Cohesion: 0.12
Nodes (24): Airplay, airplay(), AudioModeHost(), MenuPop(), openAudioMode(), Piece(), PRESETS, Route (+16 more)

### Community 56 - "coverTint.ts"
Cohesion: 0.12
Nodes (23): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+15 more)

### Community 57 - "PlayerTransition.tsx"
Cohesion: 0.10
Nodes (21): Freeze(), Pending, Suspender(), ArtSlab(), GlassInside(), NoLens(), ActiveContext, CloseCfg (+13 more)

### Community 58 - "mock.ts"
Cohesion: 0.11
Nodes (23): fetchSharedPlaylist(), ArtistRef, charts(), loadTrending(), loadTrendingIn(), RANGE_MATCH, remote, TrendingData (+15 more)

### Community 59 - "perfFlags.ts"
Cohesion: 0.11
Nodes (23): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+15 more)

### Community 60 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 61 - "ytmusic.ts"
Cohesion: 0.09
Nodes (24): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, collect(), Collection, Genre (+16 more)

### Community 62 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (24): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+16 more)

### Community 63 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (25): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsProps (+17 more)

### Community 64 - "ref_shopify_react_native_skia"
Cohesion: 0.14
Nodes (17): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+9 more)

### Community 65 - "kit.tsx"
Cohesion: 0.12
Nodes (19): DOT_D, DOT_L, DotPal, OB, styles, Vinyl(), NeedleStep(), afterLanding() (+11 more)

### Community 66 - "ref_react_native"
Cohesion: 0.16
Nodes (15): FALLBACK, ICONS, Id, LiveGlyph(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape() (+7 more)

### Community 67 - "AboutStep.tsx"
Cohesion: 0.16
Nodes (19): MomentId, AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES (+11 more)

### Community 68 - "ref_react"
Cohesion: 0.18
Nodes (11): BlurTargetCtx, InsideBlurTargetCtx, Props, HazeFill(), SkinFill(), SkinKind, Foot(), ToonBlock() (+3 more)

### Community 69 - "lyrics.ts"
Cohesion: 0.17
Nodes (17): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+9 more)

### Community 70 - "GlassLayer.tsx"
Cohesion: 0.14
Nodes (16): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+8 more)

### Community 71 - "cacheGet"
Cohesion: 0.21
Nodes (20): CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor() (+12 more)

### Community 72 - "skin.ts"
Cohesion: 0.13
Nodes (16): cache, cartoon(), DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT, haze(), material() (+8 more)

### Community 73 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 74 - "AlexBubble.tsx"
Cohesion: 0.16
Nodes (15): bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin(), Zzz(), isLens() (+7 more)

### Community 75 - "pop.ts"
Cohesion: 0.11
Nodes (14): outline(), RoomTicket(), POP_DARK, POP_LINE_WIDTH, POP_LINES, POP_PATTERNS, POP_SHADOW_COLORS, POP_SHADOW_OFFSET (+6 more)

### Community 76 - "ThemeShelf.tsx"
Cohesion: 0.12
Nodes (4): Card, SHELF, Style, ThemeShelf()

### Community 77 - "LookStep.tsx"
Cohesion: 0.13
Nodes (14): en, vi, DEFAULT_CHOICES, LookChoice, lum(), Preview(), card(), styles (+6 more)

### Community 78 - "EqualizerPanel.tsx"
Cohesion: 0.18
Nodes (16): BandZone(), set(), EqualizerPanel(), hz(), styles, tick(), EQ_FREQS, EQ_MAX (+8 more)

### Community 79 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 80 - "AppBackground.tsx"
Cohesion: 0.23
Nodes (10): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+2 more)

### Community 81 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 82 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 83 - "TabHeader.tsx"
Cohesion: 0.17
Nodes (12): circle, HEADER_GAP, HEADER_H, HEADER_SIDE, MaskedView, ScrollEdge(), StatusVeil(), styles (+4 more)

### Community 84 - "appGate.ts"
Cohesion: 0.18
Nodes (13): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, OPEN (+5 more)

### Community 85 - "RoomCoverPicker.tsx"
Cohesion: 0.17
Nodes (13): albumItems(), CARD_IN, Item, pickRoomFile(), pickRoomPhoto(), RoomCoverPicker(), close(), fromFile() (+5 more)

### Community 86 - "Glass.tsx"
Cohesion: 0.13
Nodes (14): AG, AppleGlass(), EDGE, GlassInsideCtx, GlassNowCtx, hasIosDockGlass, LG, LGModule (+6 more)

### Community 87 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 88 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 89 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 90 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 91 - "AlexFlat.tsx"
Cohesion: 0.19
Nodes (9): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze(), TabFadeCtx (+1 more)

### Community 92 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 93 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.19
Nodes (9): ICache, getAudio(), getAudioOnce(), getSession(), loadPreferredClient(), rememberClient(), warmSessionIfReady(), whyUnplayable() (+1 more)

### Community 94 - "Alex.tsx"
Cohesion: 0.24
Nodes (10): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+2 more)

### Community 95 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 96 - "SettingsLook.tsx"
Cohesion: 0.27
Nodes (13): DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview(), styles, ThemePreview() (+5 more)

### Community 97 - "getBrowseSession"
Cohesion: 0.19
Nodes (13): coreTitle(), getBrowseSession(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getSuggestions(), getUpNext() (+5 more)

### Community 98 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 99 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 100 - "Lens.tsx"
Cohesion: 0.23
Nodes (10): useGlassLayer(), getEffect(), Lens(), lensAvailable(), PEAK, LensLook, lensPeak(), LensRim (+2 more)

### Community 101 - "InsideStep.tsx"
Cohesion: 0.22
Nodes (12): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+4 more)

### Community 102 - "coverGradient.ts"
Cohesion: 0.28
Nodes (11): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), gradientOf(), palette() (+3 more)

### Community 103 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 104 - "hapticTick"
Cohesion: 0.27
Nodes (7): SPRING, H, h(), hapticSnap(), hapticTick(), SPRING, haptic()

### Community 105 - "crashReports.ts"
Cohesion: 0.21
Nodes (8): AFFECTED, installedNativeVersion(), UpdateNotice(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), initSentry()

### Community 106 - "HallPanel.tsx"
Cohesion: 0.24
Nodes (9): HallPanel(), styles, tick(), Zone(), set(), HALL_KEYS, HallKey, setHallLevel() (+1 more)

### Community 107 - "AppIconScreen.tsx"
Cohesion: 0.17
Nodes (11): APP_ICONS, AppIcon, appIconPending(), PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES (+3 more)

### Community 108 - "blackbox.ts"
Cohesion: 0.26
Nodes (11): blackBox(), getLog(), logToText(), blackBoxSnapshot(), DAILY, lastSent, reportPreviousRun(), SAMPLE_RATE (+3 more)

### Community 109 - "HomeScreen"
Cohesion: 0.21
Nodes (8): EditHome(), greetingKey(), HomeScreen(), blocks(), enter(), header(), openHomeFilter(), render()

### Community 111 - "donations.ts"
Cohesion: 0.27
Nodes (10): build(), Donation, fetchFunding(), Milestone, num(), opt(), readFundingCache(), sb() (+2 more)

### Community 112 - "lastThumb"
Cohesion: 0.27
Nodes (11): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSessionIn(), getCollection(), lastThumb(), listCard(), ownerOf() (+3 more)

### Community 113 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 114 - "genreCache.ts"
Cohesion: 0.31
Nodes (9): prefetchThumbs(), cachedGenre(), GENRE_CARD, inflight, key(), loadGenre(), mem, warmGenres() (+1 more)

### Community 115 - "GlassLab.tsx"
Cohesion: 0.33
Nodes (9): liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest() (+1 more)

### Community 116 - "homeEvents.ts"
Cohesion: 0.20
Nodes (6): libSubs, onHomeReselect(), RequestableTab, shownSubs, subs, tabSubs

### Community 117 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 119 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 120 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 121 - "DetentSlider"
Cohesion: 0.29
Nodes (3): DetentSlider(), follow(), nearest()

### Community 122 - "alexEyes.ts"
Cohesion: 0.29
Nodes (6): Ctx, AlexReaction, AlexReactionEvent, alexScroll, noteStreak(), subs

### Community 123 - "playerStage.ts"
Cohesion: 0.32
Nodes (6): listeners, Stage, stage, subscribe(), useAmbientOff(), usePlayerUp()

### Community 124 - "readPosts.ts"
Cohesion: 0.43
Nodes (7): comment(), openPost(), isPostRead(), load(), markPostRead(), subs, usePostRead()

### Community 125 - "currentAppIcon"
Cohesion: 0.29
Nodes (8): applyOnLeave(), currentAppIcon(), nativeIcon(), setAppIcon(), wordIconId(), pick(), pickColor(), pickShape()

### Community 126 - "smokeTones.ts"
Cohesion: 0.32
Nodes (7): hex(), hexToRgb01(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), to255()

### Community 127 - "ref_react_native_safe_area_context"
Cohesion: 0.38
Nodes (4): useBench(), FpsMeter(), Meter(), styles

### Community 128 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 131 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 132 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 133 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 134 - "audio"
Cohesion: 0.60
Nodes (5): AppUpdater(), musicBusy(), stopMusic(), audio(), onVolume()

### Community 135 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 136 - "matchAll"
Cohesion: 0.83
Nodes (4): matchAll(), frame(), report(), worker()

### Community 137 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 138 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 139 - "setAlexLook"
Cohesion: 0.67
Nodes (3): setAlexLook(), pick(), rename()

## Knowledge Gaps
- **13 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `useTheme`, `useNav`, `useT`, `WrapScreen.tsx`, `currentAccount`, `rooms.ts`, `LibraryScreen.tsx`, `FloatingDock.tsx`, `HomeScreen.tsx`, `MyCollectionScreen.tsx`, `SearchScreen.tsx`, `NowPlayingScreen.tsx`, `HaloPlayer.tsx`, `CollectionScreen`, `AppleDock.tsx`, `SwipeBack.tsx`, `Tap.tsx`, `ActionSheet.tsx`, `kvGet`, `Flow.tsx`, `kvSet`, `ThemeStudioScreen.tsx`, `FireplacePlayer.tsx`, `BeachPlayer.tsx`, `AlexMessage.tsx`, `ArtistScreen.tsx`, `VinylPlayer.tsx`, `LogScreen.tsx`, `CollectionScreen.tsx`, `ProfileHeroCard.tsx`, `HomeSwitcher.tsx`, `MuseumScreen.tsx`, `LogOverview.tsx`, `SoundSheet.tsx`, `QueueSheet.tsx`, `Cover.tsx`, `AudioModeSheet.tsx`, `LyricsView.tsx`, `kit.tsx`, `ref_react_native`, `AboutStep.tsx`, `AlexBubble.tsx`, `ThemeShelf.tsx`, `LookStep.tsx`, `EqualizerPanel.tsx`, `SpaceLyrics.tsx`, `TabHeader.tsx`, `RoomCoverPicker.tsx`, `GenresStep.tsx`, `TicketPost.tsx`, `SettingsLook.tsx`, `InsideStep.tsx`, `HallPanel.tsx`, `AppIconScreen.tsx`, `HomeScreen`, `GlassLab.tsx`, `ref_react_native_safe_area_context`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.05333333333333334 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `useNav`, `useT`, `WrapScreen.tsx`, `Text`, `currentAccount`, `LibraryScreen.tsx`, `FloatingDock.tsx`, `HomeScreen.tsx`, `MyCollectionScreen.tsx`, `SearchScreen.tsx`, `NowPlayingScreen.tsx`, `HaloPlayer.tsx`, `PlayerProvider.tsx`, `CollectionScreen`, `AppleDock.tsx`, `SwipeBack.tsx`, `Tap.tsx`, `Ambient.tsx`, `ActionSheet.tsx`, `kvGet`, `Flow.tsx`, `ThemeStudioScreen.tsx`, `ThemeProvider.tsx`, `AlexMessage.tsx`, `ArtistScreen.tsx`, `LogScreen.tsx`, `CollectionScreen.tsx`, `ProfileHeroCard.tsx`, `HomeSwitcher.tsx`, `MuseumScreen.tsx`, `LogOverview.tsx`, `QueueSheet.tsx`, `types.ts`, `ScreenSize.tsx`, `Cover.tsx`, `AudioModeSheet.tsx`, `PlayerTransition.tsx`, `ref_shopify_react_native_skia`, `kit.tsx`, `ref_react_native`, `AboutStep.tsx`, `AlexBubble.tsx`, `pop.ts`, `ThemeShelf.tsx`, `LookStep.tsx`, `AppBackground.tsx`, `TabHeader.tsx`, `RoomCoverPicker.tsx`, `Glass.tsx`, `TicketPost.tsx`, `SettingsLook.tsx`, `AppIconScreen.tsx`, `HomeScreen`?**
  _High betweenness centrality (0.058) - this node is a cross-community bridge._
- **Should `useNav` be split into smaller, more focused modules?**
  _Cohesion score 0.043490041999729036 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `useTheme`, `useNav`, `useT`, `WrapScreen.tsx`, `Text`, `currentAccount`, `db.ts`, `rooms.ts`, `LibraryScreen.tsx`, `FloatingDock.tsx`, `HomeScreen.tsx`, `SearchScreen.tsx`, `NowPlayingScreen.tsx`, `appIcons.ts`, `PlayerProvider.tsx`, `CollectionScreen`, `SwipeBack.tsx`, `ActionSheet.tsx`, `kvGet`, `fxEngine.ts`, `kvSet`, `ThemeProvider.tsx`, `AlexMessage.tsx`, `VinylPlayer.tsx`, `LogScreen.tsx`, `applyMode`, `LogOverview.tsx`, `applog.ts`, `coverTint.ts`, `perfFlags.ts`, `soundcloudImport.ts`, `kit.tsx`, `AboutStep.tsx`, `lyrics.ts`, `GlassLayer.tsx`, `cacheGet`, `AlexBubble.tsx`, `LookStep.tsx`, `appGate.ts`, `Glass.tsx`, `GenresStep.tsx`, `liquidEpoch.ts`, `coverGradient.ts`, `crashReports.ts`, `blackbox.ts`, `HomeScreen`, `loadFonts`, `currentAppIcon`, `audio`?**
  _High betweenness centrality (0.039) - this node is a cross-community bridge._
- **Should `useT` be split into smaller, more focused modules?**
  _Cohesion score 0.057318894697535476 - nodes in this community are weakly interconnected._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06191222570532915 - nodes in this community are weakly interconnected._