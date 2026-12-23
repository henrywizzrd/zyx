# Graph Report - code  (2026-12-23)

## Corpus Check
- 341 files · ~458,467 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4387 nodes · 15887 edges · 156 communities (142 shown, 14 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 115 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- HaloPlayer.tsx
- Tap
- WrapScreen.tsx
- ref_react
- T.tsx
- SearchScreen.tsx
- db.ts
- currentAccount
- alex.ts
- NowPlayingScreen.tsx
- CollectionScreen.tsx
- useT
- appIcons.ts
- LibraryScreen.tsx
- LoopPost.tsx
- Popup.tsx
- FireplacePlayer.tsx
- DeckSheet.tsx
- Glass.tsx
- FloatingDock.tsx
- ActionSheet.tsx
- fxEngine.ts
- ZyxDock.tsx
- PlayerProvider.tsx
- applog.ts
- 015_music_rooms.sql
- ThemeStudioScreen.tsx
- SettingsScreen.tsx
- Alex.tsx
- ThemeProvider.tsx
- BeachPlayer.tsx
- LogScreen.tsx
- useTheme
- HomeMini.tsx
- useScreenSize
- EffectOverlay.tsx
- SwipeBack.tsx
- VinylPlayer.tsx
- MyCollectionScreen.tsx
- frames.ts
- cacheGet
- spotifyImport.ts
- kvGet
- AlexMessage.tsx
- public.profiles
- ToonSnow.tsx
- kit.tsx
- applyMode
- log
- MyCollectionScreen
- downloads.ts
- audioPlayer.ts
- coverTint.ts
- SoundSheet.tsx
- perfFlags.ts
- AccountDrawer.tsx
- AppleDock.tsx
- GlassLayer.tsx
- LyricsView.tsx
- ProfileHeroCard.tsx
- auth.ts
- AlexBubble.tsx
- Flow.tsx
- TabHeader.tsx
- ref_react_native_reanimated
- ref_shopify_react_native_skia
- ScreenSize.tsx
- Nav.tsx
- types.ts
- i18n/index.ts
- rooms.ts
- soundcloudImport.ts
- ytmusic.ts
- deviceReport.ts
- RoomCoverPicker.tsx
- CreateRoomScreen
- Sea.tsx
- AvatarFrame.tsx
- PlayerTransition.tsx
- PostComposer.tsx
- RoomScreen.tsx
- SupportScreen.tsx
- glassShadow
- HomeBento.tsx
- skin.ts
- CommentsPopup.tsx
- blurLevel.ts
- ReactButton.tsx
- getBrowseSession
- trending-sync/index.ts
- LiveTabScreen
- Text
- AuthScreen
- ThemeShelf.tsx
- appGate.ts
- QrScanner.tsx
- look.ts
- MiniPlayer.tsx
- BordersScreen.tsx
- SpaceLyrics.tsx
- AuthGate.tsx
- lab-publish.js
- TopCluster.tsx
- GenresStep.tsx
- FileCache
- public.note_player_wanted
- player-cache.mjs
- presence.ts
- Track
- Cover.tsx
- liquidEpoch.ts
- useDraggable
- 001_init.sql
- 020_notifications.sql
- kvSet
- InsideStep.tsx
- coverGradient.ts
- public
- ThemeTransition.tsx
- lyrics.ts
- RoomSync.tsx
- AppIconScreen.tsx
- fonts.ts
- ref_fs
- zing.ts
- selectionAsync
- walk
- homeEvents.ts
- ref_react_native_async_storage_async_storage
- android-signing.js
- ocean.ts
- android-release-tuning.js
- CoverCropper
- AppIconScreen
- motion.ts
- lab-prune.js
- Ctx
- searchMusic
- FxSource
- VinylProps
- scenes.ts
- public.post_rows
- GlobeHandle
- currentAppIcon
- Bridge
- build-number.js
- 007_trending.sql
- 014_donations.sql
- NativeIcons
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 370 edges
2. `useTheme()` - 306 edges
3. `Tap()` - 267 edges
4. `useT()` - 240 edges
5. `log()` - 159 edges
6. `SmartImage()` - 110 edges
7. `kvSet()` - 99 edges
8. `kvGet()` - 94 edges
9. `useNav()` - 91 edges
10. `LibraryScreen()` - 90 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `put()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/deck/pages.tsx → src/components/haptics.ts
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

## Communities (156 total, 14 thin omitted)

### Community 0 - "HaloPlayer.tsx"
Cohesion: 0.05
Nodes (70): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), usePlayerActive(), Slider() (+62 more)

### Community 1 - "Tap"
Cohesion: 0.05
Nodes (73): SmartImage(), ARTIST_W, ArtistCard(), styles, CardDeck(), Deck(), goTo(), settle() (+65 more)

### Community 2 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (81): styles, toon, TOON_STARS, open(), artistCode(), Avatar(), Bars(), Boarding() (+73 more)

### Community 3 - "ref_react"
Cohesion: 0.05
Nodes (45): styles, AudioModeHost(), closed(), DarkGlass(), openAudioMode(), setShown(), subs, useShown() (+37 more)

### Community 5 - "T.tsx"
Cohesion: 0.07
Nodes (58): CreateRoomPopup(), label(), myPlaylists(), HeroPage, styles, alpha(), AVATAR_COLORS, canCopy() (+50 more)

### Community 6 - "SearchScreen.tsx"
Cohesion: 0.05
Nodes (62): play(), useGlass(), CookieAvatar(), cookiePath(), Discover, DiscoverGrid(), DiscoverSide(), HeroCard() (+54 more)

### Community 7 - "db.ts"
Cohesion: 0.06
Nodes (66): Item, addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, dbVersion(), deletePlaylist() (+58 more)

### Community 8 - "currentAccount"
Cohesion: 0.07
Nodes (61): FollowRow, Person, PersonPopup(), styles, feedKey(), rankPage(), score(), useFeed() (+53 more)

### Community 9 - "alex.ts"
Cohesion: 0.03
Nodes (18): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+10 more)

### Community 10 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (51): useSheetOpen(), MiniLine(), useBounce(), subscribeOpen(), useQueueOpen(), cache, render(), VectorIcon() (+43 more)

### Community 11 - "CollectionScreen.tsx"
Cohesion: 0.07
Nodes (50): prefetchThumbs(), FadeBottom(), MaskedView, squareRadius(), DotMark(), openComposer(), StretchyBg(), styles (+42 more)

### Community 12 - "useT"
Cohesion: 0.09
Nodes (51): regionLabel(), getTopArtists(), isSaved(), setSaved(), useDbVersion(), homeFeed(), useRemote(), useT() (+43 more)

### Community 14 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (46): SheetAction, PLANE_D, TOON_GAP, ProfileTab, openMyQr(), scanQr(), ReorderableScrollView(), sheet() (+38 more)

### Community 15 - "LoopPost.tsx"
Cohesion: 0.08
Nodes (47): InputBody(), useActionSheet(), CommentsPopup(), load(), remove(), send(), cache, InlineComments() (+39 more)

### Community 16 - "Popup.tsx"
Cohesion: 0.08
Nodes (41): renderHead(), CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles (+33 more)

### Community 17 - "FireplacePlayer.tsx"
Cohesion: 0.05
Nodes (34): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+26 more)

### Community 18 - "DeckSheet.tsx"
Cohesion: 0.07
Nodes (50): DeckKey(), DeckSheet(), close(), custom(), solo(), LabelStyle, Ruler(), pick() (+42 more)

### Community 19 - "Glass.tsx"
Cohesion: 0.07
Nodes (41): AG, AppleGlass(), EDGE, GlassFill(), GlassInsideCtx, GlassNowCtx, hasIosDockGlass, LG (+33 more)

### Community 20 - "FloatingDock.tsx"
Cohesion: 0.08
Nodes (40): DropPreview(), DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles, withAlpha() (+32 more)

### Community 21 - "ActionSheet.tsx"
Cohesion: 0.06
Nodes (38): ActionSheetProvider(), goArtist(), headerOf(), quick(), renderBody(), songActions(), Confirm, Content (+30 more)

### Community 22 - "fxEngine.ts"
Cohesion: 0.05
Nodes (40): Api, Buf, buildChain(), buildEq(), cacheDir(), Ctx, eq, EQ_Q (+32 more)

### Community 23 - "ZyxDock.tsx"
Cohesion: 0.06
Nodes (36): AM, Cell(), AppleDockLand(), squish(), SNAP, SQUISH, styles, Tab (+28 more)

### Community 24 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (42): bigThumb(), bgStats, getTaste(), setLastPlaySecs(), localUri(), makeT(), artistKey(), GENRE_QUERY (+34 more)

### Community 25 - "applog.ts"
Cohesion: 0.08
Nodes (43): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), checkFrameLoop(), chunkKey(), clearLog() (+35 more)

### Community 26 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 27 - "ThemeStudioScreen.tsx"
Cohesion: 0.06
Nodes (34): GLASS_MATERIALS, GLASS_TYPES, flake(), ThemeArt(), ThemeShelf(), face(), NEON_COLORS, rgbHex() (+26 more)

### Community 28 - "SettingsScreen.tsx"
Cohesion: 0.09
Nodes (35): solidShadow(), useRenderProbe(), ToonBadge(), cleanTag(), ProfileEditSheet(), EnterFrom, useRotateEnter(), DockPreview() (+27 more)

### Community 29 - "Alex.tsx"
Cohesion: 0.09
Nodes (31): Alex(), AlexChoice(), AlexLive(), EYES_FX, HOLD, Alex2D, AlexPixel, EYES (+23 more)

### Community 30 - "ThemeProvider.tsx"
Cohesion: 0.08
Nodes (39): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), themeBridge, isAccentId() (+31 more)

### Community 31 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (36): CloseZone(), usePlayerTransition(), QueueSheet, BeachScene, buildBeach(), band(), foamShape(), swellShape() (+28 more)

### Community 32 - "LogScreen.tsx"
Cohesion: 0.07
Nodes (33): DayMeta, dayOf(), KEEP_DAYS, LogTag, p2(), isStableBuild(), copyDay(), ALL_ON (+25 more)

### Community 33 - "useTheme"
Cohesion: 0.15
Nodes (34): useContentInsets(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), Seg(), styles (+26 more)

### Community 34 - "HomeMini.tsx"
Cohesion: 0.08
Nodes (32): supabase, Covers, EditHome(), H, HomeResetButton(), Look, Mini, Pic() (+24 more)

### Community 35 - "useScreenSize"
Cohesion: 0.14
Nodes (39): useScreenSize(), AmbientEffect(), AURORA_BANDS, AuroraRibbons(), bakeSheet(), clockBase, CoffeeBeans(), getStarSprites() (+31 more)

### Community 36 - "EffectOverlay.tsx"
Cohesion: 0.10
Nodes (36): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+28 more)

### Community 37 - "SwipeBack.tsx"
Cohesion: 0.08
Nodes (35): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+27 more)

### Community 38 - "VinylPlayer.tsx"
Cohesion: 0.11
Nodes (36): markRender(), useVinylFlags(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder (+28 more)

### Community 39 - "MyCollectionScreen.tsx"
Cohesion: 0.10
Nodes (32): BlurView(), myTracks(), songItems(), collectionBridge, addToCollection(), buildPlaces(), CAPACITY, collectionCount() (+24 more)

### Community 40 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 41 - "cacheGet"
Cohesion: 0.12
Nodes (35): readCovers(), persistPending(), CHECKED(), HASH(), hashOf(), MARK(), markBackupDirty(), markNow() (+27 more)

### Community 42 - "spotifyImport.ts"
Cohesion: 0.09
Nodes (35): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+27 more)

### Community 43 - "kvGet"
Cohesion: 0.14
Nodes (33): kvGet(), checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile(), ImageSlot (+25 more)

### Community 44 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (33): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+25 more)

### Community 45 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 46 - "ToonSnow.tsx"
Cohesion: 0.10
Nodes (25): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground() (+17 more)

### Community 47 - "kit.tsx"
Cohesion: 0.13
Nodes (27): AboutStep(), InsideStep(), BackButton(), DOT_D, DOT_L, DotPal, Dots(), Hard() (+19 more)

### Community 48 - "applyMode"
Cohesion: 0.17
Nodes (31): alone(), applyEq(), applyMode(), bufferSource(), catchUp(), chainKey(), context(), crossfadeSource() (+23 more)

### Community 49 - "log"
Cohesion: 0.11
Nodes (29): open(), release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick() (+21 more)

### Community 50 - "MyCollectionScreen"
Cohesion: 0.11
Nodes (20): fx(), Globe, Props, RECTS, GlobeTexture, hsl(), hueOf(), TEX_SCALE (+12 more)

### Community 51 - "downloads.ts"
Cohesion: 0.12
Nodes (32): getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey(), dir() (+24 more)

### Community 52 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (24): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+16 more)

### Community 53 - "coverTint.ts"
Cohesion: 0.10
Nodes (28): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+20 more)

### Community 54 - "SoundSheet.tsx"
Cohesion: 0.14
Nodes (29): liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), Label(), SleepTile(), SoundSheetBody(), segment(), STOPS (+21 more)

### Community 55 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 56 - "AccountDrawer.tsx"
Cohesion: 0.11
Nodes (26): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+18 more)

### Community 57 - "AppleDock.tsx"
Cohesion: 0.09
Nodes (24): amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell() (+16 more)

### Community 58 - "GlassLayer.tsx"
Cohesion: 0.10
Nodes (24): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+16 more)

### Community 59 - "LyricsView.tsx"
Cohesion: 0.11
Nodes (29): HeavyContext, LIGHT_OPEN, useHeavyReady(), buildRows(), currentIndex(), DIM, inkA(), InkCtx (+21 more)

### Community 60 - "ProfileHeroCard.tsx"
Cohesion: 0.12
Nodes (25): AvatarFrame(), SwayLayer(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+17 more)

### Community 61 - "auth.ts"
Cohesion: 0.17
Nodes (26): AuthError, callReset(), changeUsername(), chooseUsername(), Current, EMAIL_RE, finishOAuth(), isNetwork() (+18 more)

### Community 62 - "AlexBubble.tsx"
Cohesion: 0.11
Nodes (27): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+19 more)

### Community 63 - "Flow.tsx"
Cohesion: 0.12
Nodes (26): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+18 more)

### Community 64 - "TabHeader.tsx"
Cohesion: 0.10
Nodes (23): GlassScroll(), circle, HEADER_GAP, HEADER_H, HEADER_SIDE, MaskedView, ScrollEdge(), StatusVeil() (+15 more)

### Community 65 - "ref_react_native_reanimated"
Cohesion: 0.10
Nodes (19): DetentSlider(), follow(), nearest(), SPRING, H, h(), hapticSnap(), hapticTick() (+11 more)

### Community 66 - "ref_shopify_react_native_skia"
Cohesion: 0.13
Nodes (21): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+13 more)

### Community 67 - "ScreenSize.tsx"
Cohesion: 0.11
Nodes (22): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+14 more)

### Community 68 - "Nav.tsx"
Cohesion: 0.09
Nodes (24): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), OFFICE (+16 more)

### Community 69 - "types.ts"
Cohesion: 0.13
Nodes (24): GlassMaterial, LensMaterial, AccentId, defaultTheme, PopSettings, AMBIENT_PRESETS, AmbientPresetId, Palette (+16 more)

### Community 70 - "i18n/index.ts"
Cohesion: 0.13
Nodes (23): Bone(), Pulse(), RowBones(), markAllRead(), TABLES, en, Language, LANGUAGES (+15 more)

### Community 71 - "rooms.ts"
Cohesion: 0.19
Nodes (26): Active, activeSubs, createRoom(), endLive(), entries, entry(), getActiveRoom(), isReaction() (+18 more)

### Community 72 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 73 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 74 - "deviceReport.ts"
Cohesion: 0.15
Nodes (19): scrubLog(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), DayHealth, installDeviceReport(), reportDevice() (+11 more)

### Community 75 - "RoomCoverPicker.tsx"
Cohesion: 0.12
Nodes (22): albumItems(), CARD_IN, Item, pickRoomFile(), playlistItems(), RoomCoverPicker(), close(), fromFile() (+14 more)

### Community 76 - "CreateRoomScreen"
Cohesion: 0.14
Nodes (21): pickRoomPhoto(), copyIntoApp(), deleteAppFile(), rebaseAppFile(), deleteAppFile(), holdPortrait(), pickSquareImage(), pickSquareImageInner() (+13 more)

### Community 77 - "Sea.tsx"
Cohesion: 0.12
Nodes (24): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+16 more)

### Community 78 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (24): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+16 more)

### Community 79 - "PlayerTransition.tsx"
Cohesion: 0.10
Nodes (20): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), ActiveContext, CloseCfg, Ctx (+12 more)

### Community 80 - "PostComposer.tsx"
Cohesion: 0.17
Nodes (22): ComposerHost(), composerListeners, entryToAttach(), PostComposer(), post(), styles, useProfile(), AttachKind (+14 more)

### Community 81 - "RoomScreen.tsx"
Cohesion: 0.14
Nodes (22): landDockStrip(), Avatar(), colorFor(), PeoplePopup(), HostChip(), hostControl(), onReaction(), ENDS (+14 more)

### Community 82 - "SupportScreen.tsx"
Cohesion: 0.14
Nodes (18): build(), Donation, fetchFunding(), Funding, Milestone, num(), opt(), readFundingCache() (+10 more)

### Community 83 - "glassShadow"
Cohesion: 0.16
Nodes (17): glassShadow(), HomeSwitcher(), pick(), alpha(), LibraryCornerPill(), SegmentSwitch(), styles, ToonBlock() (+9 more)

### Community 84 - "HomeBento.tsx"
Cohesion: 0.19
Nodes (19): HOME_TAB_ORDER, HomeBento, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile() (+11 more)

### Community 85 - "skin.ts"
Cohesion: 0.10
Nodes (17): cache, cartoon(), DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT, haze(), material() (+9 more)

### Community 86 - "CommentsPopup.tsx"
Cohesion: 0.14
Nodes (16): styles, ActionBox(), Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece() (+8 more)

### Community 87 - "blurLevel.ts"
Cohesion: 0.15
Nodes (19): BLUR_PICKS, BlurAuto, BlurLevel, BlurPick, born, FRESH, HAS_LIVE_BLUR, levelOf() (+11 more)

### Community 88 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 89 - "getBrowseSession"
Cohesion: 0.17
Nodes (20): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getCollection(), getExploreShelves() (+12 more)

### Community 90 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 91 - "LiveTabScreen"
Cohesion: 0.13
Nodes (18): create(), longPress(), open(), impactAsync(), notificationAsync(), run(), setRoomCover(), goLive() (+10 more)

### Community 92 - "Text"
Cohesion: 0.19
Nodes (17): hasLiquidGlass, liquidGlassModule, AttachPicker(), row(), section(), tabBtn(), trackToAttach(), empty() (+9 more)

### Community 93 - "AuthScreen"
Cohesion: 0.19
Nodes (19): cleanUsername(), resetStart(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field() (+11 more)

### Community 94 - "ThemeShelf.tsx"
Cohesion: 0.11
Nodes (3): Card, SHELF, Style

### Community 95 - "appGate.ts"
Cohesion: 0.18
Nodes (16): AppGateLock(), appBuildNumber(), channelName(), check(), GateState, getState(), listeners, loadSavedGate() (+8 more)

### Community 96 - "QrScanner.tsx"
Cohesion: 0.14
Nodes (14): Cam, cam(), QrScannerHost(), Scanner(), add(), btn(), styles, subs (+6 more)

### Community 97 - "look.ts"
Cohesion: 0.17
Nodes (9): bar(), DeckLook, deckLook(), hsl(), hueOf(), Airplay, airplay(), OutputChip() (+1 more)

### Community 98 - "MiniPlayer.tsx"
Cohesion: 0.13
Nodes (12): CropRect, SPRING, styles, ArtSlab(), MaskedView, MP_THICKNESS, useFrame(), clampV() (+4 more)

### Community 99 - "BordersScreen.tsx"
Cohesion: 0.24
Nodes (14): Count(), DOT_RED(), BORDER_COLORS, RingAvatar(), StreakAvatar(), styles, noteStreak(), isPremiumFrame() (+6 more)

### Community 100 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 101 - "AuthGate.tsx"
Cohesion: 0.30
Nodes (16): AuthGate(), previewWelcome(), Stage, AboutFlow(), Cta(), FlowTop(), LanguageStep(), WelcomeStep() (+8 more)

### Community 102 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 103 - "TopCluster.tsx"
Cohesion: 0.18
Nodes (14): openAccountDrawer(), CLUSTER_H, CLUSTER_W, styles, TopCluster(), useAccountMenu(), fetchNotifications(), Noti (+6 more)

### Community 104 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 105 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 106 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 107 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 108 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 109 - "Track"
Cohesion: 0.13
Nodes (14): HeardItem, Taste, WrapData, followers, genres, Item, madeForYou, newReleases (+6 more)

### Community 110 - "Cover.tsx"
Cohesion: 0.24
Nodes (10): Cover(), FollowerStack(), styles, Grey(), GreyBox(), greyOn(), Image(), styles (+2 more)

### Community 111 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 112 - "useDraggable"
Cohesion: 0.23
Nodes (11): targetPosition(), anchorKey(), isOver(), targetKey(), useDraggable(), afterMerge(), cancel(), finish() (+3 more)

### Community 113 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 114 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 115 - "kvSet"
Cohesion: 0.26
Nodes (12): continueAsGuest(), kvSet(), COVERS(), coverUrl(), HASHES(), hashOf(), sb(), syncSharedPlaylists() (+4 more)

### Community 116 - "InsideStep.tsx"
Cohesion: 0.22
Nodes (12): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+4 more)

### Community 117 - "coverGradient.ts"
Cohesion: 0.28
Nodes (11): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), gradientOf(), palette() (+3 more)

### Community 118 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 119 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 120 - "lyrics.ts"
Cohesion: 0.26
Nodes (10): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, Lyrics, parseLrc() (+2 more)

### Community 121 - "RoomSync.tsx"
Cohesion: 0.31
Nodes (10): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), roomPlaylistTracks(), setRoomPlayerBridge(), slimTrack() (+2 more)

### Community 122 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 123 - "fonts.ts"
Cohesion: 0.20
Nodes (8): CONDENSED_FONT, DISPLAY_FONT, epochSubs, fontEpoch, HAND_FONT, NO_FONT, POP_FONT, waiting

### Community 124 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 125 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 126 - "selectionAsync"
Cohesion: 0.20
Nodes (8): toggle(), selectionAsync(), toggle(), go(), CoverRing(), fmtTime(), ringOf(), coverBlock()

### Community 127 - "walk"
Cohesion: 0.24
Nodes (8): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), rawShelves(), walk(), txt()

### Community 128 - "homeEvents.ts"
Cohesion: 0.20
Nodes (6): libSubs, onLibraryPlaylists(), RequestableTab, shownSubs, subs, tabSubs

### Community 129 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 130 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 131 - "ocean.ts"
Cohesion: 0.22
Nodes (8): Color, drawFish(), FISH_BODY, FISH_COLORS, FISH_FIN, FISH_TAIL, Paint, Path

### Community 132 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 133 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 134 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 135 - "motion.ts"
Cohesion: 0.25
Nodes (6): DUR, EASE_SHEET, popIn(), SPRING_FLICK, SPRING_SETTLE, timing

### Community 136 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 138 - "searchMusic"
Cohesion: 0.43
Nodes (6): allButOne(), collect(), searchFiltered(), searchMusic(), searchOnce(), topCard()

### Community 141 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 142 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 144 - "currentAppIcon"
Cohesion: 0.33
Nodes (6): useIconNow(), applyOnLeave(), currentAppIcon(), nativeIcon(), parseWordIcon(), setAppIcon()

### Community 146 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 147 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 148 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **14 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `HaloPlayer.tsx`, `Tap`, `WrapScreen.tsx`, `ref_react`, `T.tsx`, `SearchScreen.tsx`, `currentAccount`, `alex.ts`, `NowPlayingScreen.tsx`, `CollectionScreen.tsx`, `useT`, `LibraryScreen.tsx`, `LoopPost.tsx`, `Popup.tsx`, `FireplacePlayer.tsx`, `DeckSheet.tsx`, `Glass.tsx`, `FloatingDock.tsx`, `ActionSheet.tsx`, `ZyxDock.tsx`, `applog.ts`, `ThemeStudioScreen.tsx`, `SettingsScreen.tsx`, `Alex.tsx`, `BeachPlayer.tsx`, `LogScreen.tsx`, `useTheme`, `HomeMini.tsx`, `VinylPlayer.tsx`, `MyCollectionScreen.tsx`, `kvGet`, `AlexMessage.tsx`, `kit.tsx`, `MyCollectionScreen`, `SoundSheet.tsx`, `perfFlags.ts`, `AccountDrawer.tsx`, `AppleDock.tsx`, `LyricsView.tsx`, `ProfileHeroCard.tsx`, `auth.ts`, `AlexBubble.tsx`, `Flow.tsx`, `TabHeader.tsx`, `ref_react_native_reanimated`, `Nav.tsx`, `i18n/index.ts`, `RoomCoverPicker.tsx`, `CreateRoomScreen`, `Sea.tsx`, `PostComposer.tsx`, `RoomScreen.tsx`, `SupportScreen.tsx`, `glassShadow`, `HomeBento.tsx`, `CommentsPopup.tsx`, `ReactButton.tsx`, `LiveTabScreen`, `AuthScreen`, `ThemeShelf.tsx`, `appGate.ts`, `QrScanner.tsx`, `look.ts`, `MiniPlayer.tsx`, `BordersScreen.tsx`, `SpaceLyrics.tsx`, `AuthGate.tsx`, `GenresStep.tsx`, `Cover.tsx`, `InsideStep.tsx`, `AppIconScreen.tsx`, `selectionAsync`, `CoverCropper`, `AppIconScreen`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `HaloPlayer.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05030525030525031 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `HaloPlayer.tsx`, `Tap`, `WrapScreen.tsx`, `ref_react`, `T.tsx`, `SearchScreen.tsx`, `currentAccount`, `alex.ts`, `NowPlayingScreen.tsx`, `CollectionScreen.tsx`, `useT`, `LibraryScreen.tsx`, `LoopPost.tsx`, `Popup.tsx`, `DeckSheet.tsx`, `Glass.tsx`, `FloatingDock.tsx`, `ActionSheet.tsx`, `ZyxDock.tsx`, `PlayerProvider.tsx`, `ThemeStudioScreen.tsx`, `SettingsScreen.tsx`, `Alex.tsx`, `ThemeProvider.tsx`, `LogScreen.tsx`, `HomeMini.tsx`, `useScreenSize`, `SwipeBack.tsx`, `MyCollectionScreen.tsx`, `kvGet`, `AlexMessage.tsx`, `ToonSnow.tsx`, `kit.tsx`, `MyCollectionScreen`, `AccountDrawer.tsx`, `AppleDock.tsx`, `ProfileHeroCard.tsx`, `AlexBubble.tsx`, `Flow.tsx`, `TabHeader.tsx`, `ref_shopify_react_native_skia`, `ScreenSize.tsx`, `Nav.tsx`, `i18n/index.ts`, `RoomCoverPicker.tsx`, `CreateRoomScreen`, `PlayerTransition.tsx`, `PostComposer.tsx`, `RoomScreen.tsx`, `SupportScreen.tsx`, `glassShadow`, `HomeBento.tsx`, `CommentsPopup.tsx`, `LiveTabScreen`, `Text`, `ThemeShelf.tsx`, `appGate.ts`, `QrScanner.tsx`, `MiniPlayer.tsx`, `BordersScreen.tsx`, `AuthGate.tsx`, `Cover.tsx`, `useDraggable`, `ThemeTransition.tsx`, `AppIconScreen.tsx`, `fonts.ts`, `CoverCropper`, `AppIconScreen`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `Tap` be split into smaller, more focused modules?**
  _Cohesion score 0.05318352059925094 - nodes in this community are weakly interconnected._
- **Why does `Tap()` connect `Tap` to `HaloPlayer.tsx`, `ref_react`, `T.tsx`, `SearchScreen.tsx`, `currentAccount`, `alex.ts`, `NowPlayingScreen.tsx`, `CollectionScreen.tsx`, `useT`, `LibraryScreen.tsx`, `LoopPost.tsx`, `Popup.tsx`, `FireplacePlayer.tsx`, `DeckSheet.tsx`, `Glass.tsx`, `ActionSheet.tsx`, `ZyxDock.tsx`, `applog.ts`, `ThemeStudioScreen.tsx`, `SettingsScreen.tsx`, `Alex.tsx`, `BeachPlayer.tsx`, `LogScreen.tsx`, `useTheme`, `HomeMini.tsx`, `SwipeBack.tsx`, `MyCollectionScreen.tsx`, `kvGet`, `AlexMessage.tsx`, `kit.tsx`, `MyCollectionScreen`, `SoundSheet.tsx`, `AccountDrawer.tsx`, `AppleDock.tsx`, `ProfileHeroCard.tsx`, `auth.ts`, `AlexBubble.tsx`, `TabHeader.tsx`, `ref_react_native_reanimated`, `Nav.tsx`, `i18n/index.ts`, `RoomCoverPicker.tsx`, `CreateRoomScreen`, `PostComposer.tsx`, `RoomScreen.tsx`, `SupportScreen.tsx`, `glassShadow`, `HomeBento.tsx`, `CommentsPopup.tsx`, `LiveTabScreen`, `Text`, `AuthScreen`, `ThemeShelf.tsx`, `appGate.ts`, `QrScanner.tsx`, `look.ts`, `MiniPlayer.tsx`, `BordersScreen.tsx`, `Cover.tsx`, `InsideStep.tsx`, `AppIconScreen.tsx`, `CoverCropper`, `AppIconScreen`?**
  _High betweenness centrality (0.048) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06470588235294118 - nodes in this community are weakly interconnected._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.04706264199935086 - nodes in this community are weakly interconnected._