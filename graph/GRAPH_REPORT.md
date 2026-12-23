# Graph Report - code  (2026-12-23)

## Corpus Check
- 342 files · ~462,406 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4429 nodes · 16013 edges · 150 communities (133 shown, 17 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 112 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Text
- useTheme
- ThemeProvider.tsx
- useNav
- fxEngine.ts
- db.ts
- RoomsPanel.tsx
- WrapScreen.tsx
- HomeScreen.tsx
- Glass.tsx
- rooms.ts
- LogScreen.tsx
- spotifyImport.ts
- ref_react_native
- NowPlayingScreen.tsx
- alex.ts
- kit.tsx
- SearchScreen.tsx
- SmartImage
- CollectionScreen.tsx
- appIcons.ts
- SearchDiscover.tsx
- ytmusic.ts
- Popup.tsx
- LibraryScreen.tsx
- ActionSheet.tsx
- HomeMini.tsx
- PlayerProvider.tsx
- BeachPlayer.tsx
- 015_music_rooms.sql
- ref_react_native_reanimated
- MyCollectionScreen.tsx
- DeckSheet.tsx
- FireplacePlayer.tsx
- ThemeProvider
- log
- frames.ts
- useScreenSize
- downloads.ts
- VinylPlayer.tsx
- AppleDock.tsx
- FramePlayer.tsx
- AlexMessage.tsx
- AuthScreen
- public.profiles
- QueueSheet.tsx
- kvSet
- audioPlayer.ts
- kvGet
- auth.ts
- applog.ts
- coverTint.ts
- pages.tsx
- perfFlags.ts
- AccountDrawer.tsx
- PlayerTransition.tsx
- MinimalPlayer.tsx
- Cassette.tsx
- blurLevel.ts
- RoomScreen.tsx
- LyricsView.tsx
- HaloPlayer.tsx
- types.ts
- EffectOverlay.tsx
- ReactButton.tsx
- ToonTile.tsx
- sleepTimer.ts
- Globe.tsx
- useDraggable.ts
- AvatarFrame.tsx
- images.ts
- Alex.tsx
- Room.tsx
- MomentsSection.tsx
- CardFrame.tsx
- Reorderable.tsx
- backup.ts
- appGate.ts
- trending-sync/index.ts
- TopCluster.tsx
- alexBrain.ts
- ref_shopify_react_native_skia
- AppleDock
- ProfileHeroCard.tsx
- layout.ts
- SpaceLyrics.tsx
- ThemeShelf.tsx
- lab-publish.js
- GlassLayer.tsx
- Lens.tsx
- social.ts
- TicketPost.tsx
- FileCache
- public.note_player_wanted
- player-cache.mjs
- presence.ts
- touchWatch.ts
- presets.ts
- MiniPlayer.tsx
- InsideStep.tsx
- 001_init.sql
- 020_notifications.sql
- DockIcons.tsx
- liquidEpoch.ts
- public
- ThemeTransition.tsx
- AlexFlat.tsx
- FloatingDock
- lyrics.ts
- AppIconScreen.tsx
- donations.ts
- loadFonts
- ref_fs
- zing.ts
- genreCache.ts
- homeEvents.ts
- ref_react_native_async_storage_async_storage
- android-signing.js
- ZyxDock
- walk
- leaves.ts
- ocean.ts
- android-release-tuning.js
- ZyxIcons.tsx
- readPosts.ts
- AppIconScreen
- lab-prune.js
- FxSource
- VinylProps
- scenes.ts
- snowflakes.ts
- public.post_rows
- currentAppIcon
- build-number.js
- LayerCtx
- Props
- ThemeArt.tsx
- Props
- 007_trending.sql
- 014_donations.sql
- squish
- setAlexLook
- NativeIcons
- lazyScreen.tsx
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 369 edges
2. `useTheme()` - 306 edges
3. `Tap()` - 264 edges
4. `useT()` - 239 edges
5. `log()` - 161 edges
6. `SmartImage()` - 110 edges
7. `kvSet()` - 99 edges
8. `kvGet()` - 94 edges
9. `useNav()` - 91 edges
10. `LibraryScreen()` - 90 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `row()` --calls--> `Text()`  [EXTRACTED]
  src/components/AccountDrawer.tsx → src/components/T.tsx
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

## Communities (150 total, 17 thin omitted)

### Community 0 - "Text"
Cohesion: 0.04
Nodes (99): AppGateLock(), styles, clamp(), CoverCropper(), band(), done(), draw(), CropRect (+91 more)

### Community 1 - "useTheme"
Cohesion: 0.05
Nodes (93): glassShadow(), useHomeReset(), FrostFill(), alpha(), SegmentSwitch(), ToonBadge(), tabBtn(), SearchFocus() (+85 more)

### Community 2 - "ThemeProvider.tsx"
Cohesion: 0.03
Nodes (85): BackdropBlur(), hasIosDockGlass, ARTIST_W, styles, Deck(), goTo(), settle(), DeckCard() (+77 more)

### Community 3 - "useNav"
Cohesion: 0.05
Nodes (93): useActionSheet(), CommentsPopup(), load(), remove(), send(), styles, cache, InlineComments() (+85 more)

### Community 4 - "fxEngine.ts"
Cohesion: 0.05
Nodes (82): alone(), Api, applyEq(), applyMode(), Buf, bufferSource(), buildChain(), buildEq() (+74 more)

### Community 5 - "db.ts"
Cohesion: 0.05
Nodes (80): renderBody(), songActions(), myTracks(), playlistItems(), songItems(), alexReact(), addToPlaylist(), changed() (+72 more)

### Community 6 - "RoomsPanel.tsx"
Cohesion: 0.06
Nodes (67): CreateRoomPopup(), label(), myPlaylists(), HomeBento, HomeTabTiles(), styles, TABS, TabTile() (+59 more)

### Community 7 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (78): open(), WrapData, artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf() (+70 more)

### Community 8 - "HomeScreen.tsx"
Cohesion: 0.06
Nodes (70): BUBBLE_MIN, setDockCollapsed(), useDockCollapse(), HOME_TAB_ORDER, readCovers(), HEADER_GAP, HEADER_H, HEADER_SIDE (+62 more)

### Community 9 - "Glass.tsx"
Cohesion: 0.05
Nodes (64): AlexBubble(), bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin(), Zzz() (+56 more)

### Community 11 - "rooms.ts"
Cohesion: 0.06
Nodes (64): create(), longPress(), send(), open(), myPosition(), RoomSync(), Sync(), impactAsync() (+56 more)

### Community 12 - "LogScreen.tsx"
Cohesion: 0.06
Nodes (57): DayMeta, fmtTime(), getDayLines(), KEEP_DAYS, listLogDays(), LogLine, LogTag, logToText() (+49 more)

### Community 13 - "spotifyImport.ts"
Cohesion: 0.05
Nodes (61): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+53 more)

### Community 14 - "ref_react_native"
Cohesion: 0.07
Nodes (41): Origin, styles, useContentInsets(), squareRadius(), EditHome(), HomeResetButton(), StretchyBg(), styles (+33 more)

### Community 15 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (51): useSheetOpen(), markRender(), useRenderProbe(), useBounce(), cache, render(), VectorIcon(), VectorOp (+43 more)

### Community 16 - "alex.ts"
Cohesion: 0.03
Nodes (15): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+7 more)

### Community 17 - "kit.tsx"
Cohesion: 0.07
Nodes (48): MomentId, AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES (+40 more)

### Community 18 - "SearchScreen.tsx"
Cohesion: 0.06
Nodes (50): useFrame(), useRotateEnter(), DiscoverGrid(), SearchDiscover(), useDiscover(), SearchRail(), SplitPane(), Stagger() (+42 more)

### Community 19 - "SmartImage"
Cohesion: 0.07
Nodes (51): SmartImage(), ArtistCard(), CardDeck(), HeroPager(), MediaCard(), PICK_W, PickCard(), styles (+43 more)

### Community 20 - "CollectionScreen.tsx"
Cohesion: 0.06
Nodes (51): FadeBottom(), MaskedView, GlassScroll(), DotMark(), openComposer(), getPlaylist(), setPlaylistCover(), setPlaylistPublic() (+43 more)

### Community 22 - "SearchDiscover.tsx"
Cohesion: 0.07
Nodes (47): play(), Discover, Item, loadTaste(), styles, Tab, TABS, RAIL_W (+39 more)

### Community 23 - "ytmusic.ts"
Cohesion: 0.07
Nodes (51): albumPlaylistId(), allButOne(), ArtistPage, artistsOf(), AudioInfo, browse(), CARD_KINDS, CardKind (+43 more)

### Community 24 - "Popup.tsx"
Cohesion: 0.07
Nodes (40): renderHead(), InputBody(), CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker() (+32 more)

### Community 25 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (45): BoldIcon(), PLANE_D, RepostIcon(), ProfileTab, openMyQr(), sheet(), dismissPublicSwitchNotice(), publicSwitchNotice() (+37 more)

### Community 26 - "ActionSheet.tsx"
Cohesion: 0.05
Nodes (35): ActionSheetProvider(), goArtist(), headerOf(), Confirm, Content, Ctx, CustomBody, ExtraAction (+27 more)

### Community 27 - "HomeMini.tsx"
Cohesion: 0.07
Nodes (36): DeckKey(), put(), Marks, Piece, Scale(), clean(), drop(), live() (+28 more)

### Community 28 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (42): bigThumb(), bgStats, getTaste(), PlayContext, localUri(), makeT(), artistKey(), GENRE_QUERY (+34 more)

### Community 29 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (40): CloseZone(), QueueSheet, useFxMode(), useFxSpeed(), useReverb(), BeachScene, buildBeach(), band() (+32 more)

### Community 30 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 31 - "ref_react_native_reanimated"
Cohesion: 0.08
Nodes (36): Depth(), Bubble(), BUBBLES, crest(), Sea, Swell, Swelling, SWELLS (+28 more)

### Community 32 - "MyCollectionScreen.tsx"
Cohesion: 0.11
Nodes (32): GlobeTexture, hapticPress(), showToast(), addToCollection(), buildPlaces(), CAPACITY, collectionCount(), collectionHas() (+24 more)

### Community 33 - "DeckSheet.tsx"
Cohesion: 0.07
Nodes (41): DeckSheet(), press(), show(), solo(), FADE, LabelStyle, SideButton(), SLEEP (+33 more)

### Community 34 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (33): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+25 more)

### Community 35 - "ThemeProvider"
Cohesion: 0.07
Nodes (33): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground() (+25 more)

### Community 36 - "log"
Cohesion: 0.10
Nodes (36): open(), release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick() (+28 more)

### Community 37 - "frames.ts"
Cohesion: 0.05
Nodes (15): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, frameScale() (+7 more)

### Community 38 - "useScreenSize"
Cohesion: 0.14
Nodes (39): useScreenSize(), AmbientEffect(), AURORA_BANDS, AuroraRibbons(), bakeSheet(), clockBase, CoffeeBeans(), getStarSprites() (+31 more)

### Community 39 - "downloads.ts"
Cohesion: 0.10
Nodes (37): quick(), Quick(), getDownloads(), setDownload(), backfillCovers(), Batch, batches, busy (+29 more)

### Community 40 - "VinylPlayer.tsx"
Cohesion: 0.11
Nodes (36): usePlayerTransition(), useVinylFlags(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder (+28 more)

### Community 41 - "AppleDock.tsx"
Cohesion: 0.09
Nodes (33): AM, amBottom(), amEndPadding(), Cell(), lastRef, LENS, SNAP, SQUISH (+25 more)

### Community 42 - "FramePlayer.tsx"
Cohesion: 0.09
Nodes (33): Backdrop, css(), EASY, fmt(), FrameNowPlaying(), small(), tile(), Hsl (+25 more)

### Community 43 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (33): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+25 more)

### Community 44 - "AuthScreen"
Cohesion: 0.14
Nodes (34): useAboutDone(), AuthGate(), previewWelcome(), Stage, AuthScreen(), changePassword(), checkUsername(), create() (+26 more)

### Community 45 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 46 - "QueueSheet.tsx"
Cohesion: 0.08
Nodes (21): AudioModeHost(), closed(), DarkGlass(), openAudioMode(), setShown(), subs, useShown(), Cover() (+13 more)

### Community 47 - "kvSet"
Cohesion: 0.11
Nodes (31): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+23 more)

### Community 48 - "audioPlayer.ts"
Cohesion: 0.11
Nodes (24): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys, releaseForReload() (+16 more)

### Community 49 - "kvGet"
Cohesion: 0.17
Nodes (30): currentAccount(), kvGet(), rebaseAppFile(), checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone() (+22 more)

### Community 50 - "auth.ts"
Cohesion: 0.15
Nodes (30): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+22 more)

### Community 51 - "applog.ts"
Cohesion: 0.12
Nodes (30): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), chunkKey(), clearLog(), crumbs (+22 more)

### Community 52 - "coverTint.ts"
Cohesion: 0.10
Nodes (28): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+20 more)

### Community 53 - "pages.tsx"
Cohesion: 0.10
Nodes (30): APath, at(), Band, Bands(), clock(), EqPage(), FadePage(), HallPage() (+22 more)

### Community 54 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 55 - "AccountDrawer.tsx"
Cohesion: 0.11
Nodes (26): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+18 more)

### Community 56 - "PlayerTransition.tsx"
Cohesion: 0.08
Nodes (24): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), HeavyContext, LIGHT_OPEN, ActiveContext (+16 more)

### Community 57 - "MinimalPlayer.tsx"
Cohesion: 0.10
Nodes (23): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), usePlayerActive(), Slider() (+15 more)

### Community 58 - "Cassette.tsx"
Cohesion: 0.10
Nodes (21): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+13 more)

### Community 59 - "blurLevel.ts"
Cohesion: 0.12
Nodes (25): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, countLiveBlur(), FRESH (+17 more)

### Community 60 - "RoomScreen.tsx"
Cohesion: 0.09
Nodes (23): landDockStrip(), Props, ReorderableScrollView(), ReorderContext, ReorderContextValue, RoomMember, RoomPlaylist, registerBenchScroll() (+15 more)

### Community 61 - "LyricsView.tsx"
Cohesion: 0.12
Nodes (28): useHeavyReady(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+20 more)

### Community 62 - "HaloPlayer.tsx"
Cohesion: 0.11
Nodes (24): MiniLine(), useProgress(), ACircle, APath, DotGrid(), fmt(), HALO_BGS, HaloNowPlaying() (+16 more)

### Community 63 - "types.ts"
Cohesion: 0.13
Nodes (24): GlassMaterial, LensMaterial, en, Language, LANGUAGES, vi, AccentId, PopSettings (+16 more)

### Community 64 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 65 - "ReactButton.tsx"
Cohesion: 0.15
Nodes (20): toggle(), Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu() (+12 more)

### Community 66 - "ToonTile.tsx"
Cohesion: 0.14
Nodes (17): HomeSwitcher(), pick(), SkinFill(), SkinKind, Foot(), ToonBlock(), SnowLayer(), TOON_GAP (+9 more)

### Community 67 - "sleepTimer.ts"
Cohesion: 0.17
Nodes (21): clock(), PIECES, Ruler, SleepBody(), liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer() (+13 more)

### Community 68 - "Globe.tsx"
Cohesion: 0.11
Nodes (13): fx(), Globe, GlobeHandle, Props, RECTS, hsl(), hueOf(), TEX_SCALE (+5 more)

### Community 69 - "useDraggable.ts"
Cohesion: 0.14
Nodes (19): DOCK_GAP, DOCK_PADDING, dockCell(), targetPosition(), anchorKey(), DOCK_RESIZE, isOver(), mergeSlot() (+11 more)

### Community 70 - "AvatarFrame.tsx"
Cohesion: 0.15
Nodes (21): AvatarFrame(), AvatarFrameDrawn(), Butterfly(), FrameFx(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+13 more)

### Community 71 - "images.ts"
Cohesion: 0.15
Nodes (17): pickRoomFile(), pickRoomPhoto(), close(), fromFile(), fromPhone(), pick(), holdPortrait(), pickSquareImage() (+9 more)

### Community 72 - "Alex.tsx"
Cohesion: 0.16
Nodes (16): Alex(), AlexChoice(), AlexLive(), EYES_FX, HOLD, AlexPixel, alexGlow(), alexLayers() (+8 more)

### Community 73 - "Room.tsx"
Cohesion: 0.19
Nodes (20): AG, APath, back(), floor(), isHex(), Mic, mix(), n1() (+12 more)

### Community 74 - "MomentsSection.tsx"
Cohesion: 0.16
Nodes (18): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentsSection(), open(), OFFICE (+10 more)

### Community 75 - "CardFrame.tsx"
Cohesion: 0.18
Nodes (18): FrameSwings(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+10 more)

### Community 76 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 77 - "backup.ts"
Cohesion: 0.21
Nodes (19): CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor() (+11 more)

### Community 78 - "appGate.ts"
Cohesion: 0.16
Nodes (16): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, loadSavedGate() (+8 more)

### Community 79 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 80 - "TopCluster.tsx"
Cohesion: 0.16
Nodes (16): openAccountDrawer(), CLUSTER_H, CLUSTER_W, styles, TopCluster(), useAccountMenu(), fetchNotifications(), markAllRead() (+8 more)

### Community 81 - "alexBrain.ts"
Cohesion: 0.17
Nodes (18): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt(), now (+10 more)

### Community 82 - "ref_shopify_react_native_skia"
Cohesion: 0.22
Nodes (12): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, SMOKE_SKSL (+4 more)

### Community 83 - "AppleDock"
Cohesion: 0.12
Nodes (12): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), DOCK_SPRING, dockCollapse (+4 more)

### Community 84 - "ProfileHeroCard.tsx"
Cohesion: 0.16
Nodes (15): CookieAvatar(), cookiePath(), onImagePill(), onImageText(), Icon, MaskView, ProfileHeroCard(), ProfileRound (+7 more)

### Community 85 - "layout.ts"
Cohesion: 0.16
Nodes (16): clamp(), DOCK_THICKNESS, dockRect(), edgeVertical(), FULL_LENGTH, MiniRect, miniSize(), MP_ALBUM (+8 more)

### Community 86 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 88 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 89 - "GlassLayer.tsx"
Cohesion: 0.18
Nodes (15): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+7 more)

### Community 90 - "Lens.tsx"
Cohesion: 0.17
Nodes (13): useGlassLayer(), getEffect(), Lens(), lensAvailable(), PEAK, GLASS_MATERIALS, GLASS_TYPES, LensLook (+5 more)

### Community 91 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 92 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 93 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 94 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 95 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 96 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 97 - "touchWatch.ts"
Cohesion: 0.17
Nodes (14): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+6 more)

### Community 98 - "presets.ts"
Cohesion: 0.18
Nodes (12): defaultTheme, AMBIENT_PRESETS, Palette, PRESET_ORDER, PRESETS, hex(), hexToRgb01(), Rgb (+4 more)

### Community 99 - "MiniPlayer.tsx"
Cohesion: 0.16
Nodes (10): ArtSlab(), MaskedView, MP_THICKNESS, clampV(), MiniPlayer(), styles, playerOrigin, GLIDE (+2 more)

### Community 100 - "InsideStep.tsx"
Cohesion: 0.20
Nodes (13): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+5 more)

### Community 101 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 102 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 103 - "DockIcons.tsx"
Cohesion: 0.21
Nodes (9): DockGlyph(), FALLBACK, ICONS, Id, LiveGlyph(), ICONS, TabIcon(), DockTab() (+1 more)

### Community 104 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 105 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 106 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 107 - "AlexFlat.tsx"
Cohesion: 0.23
Nodes (8): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze(), AlexMood

### Community 108 - "FloatingDock"
Cohesion: 0.23
Nodes (10): DropPreview(), DockIcon(), FloatingDock(), withAlpha(), computeLayout(), dockSize(), isVertical(), place() (+2 more)

### Community 109 - "lyrics.ts"
Cohesion: 0.26
Nodes (10): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, Lyrics, parseLrc() (+2 more)

### Community 110 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 111 - "donations.ts"
Cohesion: 0.27
Nodes (10): build(), Donation, fetchFunding(), Milestone, num(), opt(), readFundingCache(), sb() (+2 more)

### Community 113 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 114 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 115 - "genreCache.ts"
Cohesion: 0.31
Nodes (9): prefetchThumbs(), cachedGenre(), GENRE_CARD, inflight, key(), loadGenre(), mem, warmGenres() (+1 more)

### Community 116 - "homeEvents.ts"
Cohesion: 0.20
Nodes (6): libSubs, onLibraryPlaylists(), RequestableTab, shownSubs, subs, tabSubs

### Community 117 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.22
Nodes (6): g, getAudio(), getAudioOnce(), loadPreferredClient(), rememberClient(), whyUnplayable()

### Community 118 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 119 - "ZyxDock"
Cohesion: 0.28
Nodes (6): ZyxDock(), goSearch(), onBubbleHold(), onBubblePress(), openPlayer(), squish()

### Community 120 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 121 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 122 - "ocean.ts"
Cohesion: 0.22
Nodes (8): Color, drawFish(), FISH_BODY, FISH_COLORS, FISH_FIN, FISH_TAIL, Paint, Path

### Community 123 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 124 - "ZyxIcons.tsx"
Cohesion: 0.50
Nodes (7): TabIcon(), Icon(), FeedIcon(), ForYouIcon(), line(), P, RoomIcon()

### Community 125 - "readPosts.ts"
Cohesion: 0.43
Nodes (7): comment(), openPost(), isPostRead(), load(), markPostRead(), subs, usePostRead()

### Community 126 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 127 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 130 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 131 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 132 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 133 - "currentAppIcon"
Cohesion: 0.33
Nodes (6): useIconNow(), applyOnLeave(), currentAppIcon(), nativeIcon(), parseWordIcon(), setAppIcon()

### Community 134 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 137 - "ThemeArt.tsx"
Cohesion: 0.67
Nodes (3): flake(), ThemeArt(), face()

### Community 139 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 140 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 142 - "setAlexLook"
Cohesion: 0.67
Nodes (3): setAlexLook(), pick(), rename()

## Knowledge Gaps
- **17 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `useTheme`, `ThemeProvider.tsx`, `useNav`, `db.ts`, `RoomsPanel.tsx`, `HomeScreen.tsx`, `Glass.tsx`, `rooms.ts`, `LogScreen.tsx`, `ref_react_native`, `NowPlayingScreen.tsx`, `kit.tsx`, `SearchScreen.tsx`, `SmartImage`, `CollectionScreen.tsx`, `SearchDiscover.tsx`, `Popup.tsx`, `LibraryScreen.tsx`, `ActionSheet.tsx`, `HomeMini.tsx`, `BeachPlayer.tsx`, `ref_react_native_reanimated`, `MyCollectionScreen.tsx`, `DeckSheet.tsx`, `FireplacePlayer.tsx`, `downloads.ts`, `VinylPlayer.tsx`, `AppleDock.tsx`, `FramePlayer.tsx`, `AlexMessage.tsx`, `AuthScreen`, `QueueSheet.tsx`, `kvSet`, `auth.ts`, `pages.tsx`, `perfFlags.ts`, `AccountDrawer.tsx`, `MinimalPlayer.tsx`, `Cassette.tsx`, `RoomScreen.tsx`, `LyricsView.tsx`, `HaloPlayer.tsx`, `ReactButton.tsx`, `ToonTile.tsx`, `sleepTimer.ts`, `MomentsSection.tsx`, `AppleDock`, `ProfileHeroCard.tsx`, `SpaceLyrics.tsx`, `ThemeShelf.tsx`, `TicketPost.tsx`, `InsideStep.tsx`, `DockIcons.tsx`, `FloatingDock`, `AppIconScreen.tsx`, `ZyxDock`, `AppIconScreen`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.04312015503875969 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `Text`, `ThemeProvider.tsx`, `useNav`, `RoomsPanel.tsx`, `WrapScreen.tsx`, `HomeScreen.tsx`, `Glass.tsx`, `rooms.ts`, `LogScreen.tsx`, `ref_react_native`, `NowPlayingScreen.tsx`, `kit.tsx`, `SearchScreen.tsx`, `SmartImage`, `CollectionScreen.tsx`, `SearchDiscover.tsx`, `Popup.tsx`, `LibraryScreen.tsx`, `ActionSheet.tsx`, `HomeMini.tsx`, `PlayerProvider.tsx`, `MyCollectionScreen.tsx`, `DeckSheet.tsx`, `ThemeProvider`, `log`, `useScreenSize`, `AppleDock.tsx`, `AlexMessage.tsx`, `AuthScreen`, `QueueSheet.tsx`, `kvSet`, `AccountDrawer.tsx`, `PlayerTransition.tsx`, `MinimalPlayer.tsx`, `RoomScreen.tsx`, `HaloPlayer.tsx`, `ToonTile.tsx`, `useDraggable.ts`, `MomentsSection.tsx`, `Reorderable.tsx`, `ref_shopify_react_native_skia`, `AppleDock`, `ProfileHeroCard.tsx`, `ThemeShelf.tsx`, `TicketPost.tsx`, `MiniPlayer.tsx`, `ThemeTransition.tsx`, `FloatingDock`, `AppIconScreen.tsx`, `ZyxDock`, `AppIconScreen`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.04759799587385794 - nodes in this community are weakly interconnected._
- **Why does `useT()` connect `Text` to `useTheme`, `ThemeProvider.tsx`, `useNav`, `RoomsPanel.tsx`, `HomeScreen.tsx`, `Glass.tsx`, `rooms.ts`, `LogScreen.tsx`, `ref_react_native`, `NowPlayingScreen.tsx`, `SearchScreen.tsx`, `SmartImage`, `CollectionScreen.tsx`, `SearchDiscover.tsx`, `Popup.tsx`, `LibraryScreen.tsx`, `ActionSheet.tsx`, `HomeMini.tsx`, `PlayerProvider.tsx`, `BeachPlayer.tsx`, `ref_react_native_reanimated`, `MyCollectionScreen.tsx`, `DeckSheet.tsx`, `FireplacePlayer.tsx`, `log`, `VinylPlayer.tsx`, `AppleDock.tsx`, `FramePlayer.tsx`, `AlexMessage.tsx`, `AuthScreen`, `QueueSheet.tsx`, `kvSet`, `auth.ts`, `applog.ts`, `pages.tsx`, `AccountDrawer.tsx`, `MinimalPlayer.tsx`, `Cassette.tsx`, `RoomScreen.tsx`, `LyricsView.tsx`, `HaloPlayer.tsx`, `ToonTile.tsx`, `sleepTimer.ts`, `Room.tsx`, `MomentsSection.tsx`, `TopCluster.tsx`, `AppleDock`, `ThemeShelf.tsx`, `FloatingDock`, `AppIconScreen.tsx`, `ZyxDock`, `AppIconScreen`?**
  _High betweenness centrality (0.036) - this node is a cross-community bridge._
- **Should `ThemeProvider.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.029077117572692796 - nodes in this community are weakly interconnected._
- **Should `useNav` be split into smaller, more focused modules?**
  _Cohesion score 0.05181787291879035 - nodes in this community are weakly interconnected._