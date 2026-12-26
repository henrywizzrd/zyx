# Graph Report - code  (2026-12-27)

## Corpus Check
- 396 files · ~523,800 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 5139 nodes · 18771 edges · 180 communities (162 shown, 18 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 148 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Text
- ref_react
- HomeScreen.tsx
- SettingsScreen.tsx
- SmartImage
- usePlayerPick
- FloatingDock.tsx
- fxEngine.ts
- ThemeStudioScreen.tsx
- Glass.tsx
- WrapScreen.tsx
- audioPlayer.ts
- VinylPlayer.tsx
- LogScreen.tsx
- CodeStage.tsx
- NowPlayingScreen.tsx
- UpdatePopup.tsx
- ThemeProvider.tsx
- appIcons.ts
- importJob.ts
- ActionSheet.tsx
- SearchScreen.tsx
- PostCard.tsx
- alex.ts
- ArtistScreen
- community.ts
- db.ts
- PlayerProvider.tsx
- hapticTick
- SwipeFeed.tsx
- BeachPlayer.tsx
- CollectionScreen.tsx
- SwipeBack.tsx
- QrSheet.tsx
- CreateRoomScreen.tsx
- Flow.tsx
- SupportScreen.tsx
- 015_music_rooms.sql
- FireplacePlayer.tsx
- log
- flog
- pages.tsx
- ref_shopify_react_native_skia
- downloads.ts
- theme/types.ts
- frames.ts
- DeckSheet.tsx
- kvGet
- public.profiles
- skin.ts
- kvSet
- LibraryScreen
- components/layout.ts
- Track
- currentAccount
- useT
- RoomScreen.tsx
- useDraggable.ts
- rooms.ts
- cacheGet
- PlayerTransition.tsx
- GlassLayer.tsx
- AccountDrawer.tsx
- LibrarySwitch.tsx
- Ambient.tsx
- EditProfileScreen.tsx
- kit.tsx
- LoopPost.tsx
- MyCollectionScreen.tsx
- mono
- coverTint.ts
- LyricsView.tsx
- ytmusic.ts
- LibraryScreen.tsx
- perfFlags.ts
- HomeBento.tsx
- BordersScreen.tsx
- AvatarFrame.tsx
- DeckSheet
- Cassette.tsx
- pop.ts
- AlexScreen.tsx
- Room.tsx
- backdrop.tsx
- appGate.ts
- AlexMessage.tsx
- HomeMini.tsx
- NotificationsScreen
- EffectOverlay.tsx
- ref_fs
- AlexFlat.tsx
- Reorderable.tsx
- ReactButton.tsx
- AuthScreen
- widgets/looks.ts
- layouts.ios.tsx
- trending-sync/index.ts
- getPlaylists
- app-update.test.js
- CardFrame.tsx
- SpaceLyrics.tsx
- alexBrain.ts
- lab-publish.js
- streak.ts
- WrapPill.tsx
- social.ts
- feed-audio.test.js
- PostComposer.tsx
- FileCache
- lastThumb
- LeafCanvas
- public.note_player_wanted
- GlassWarning.tsx
- player-cache.mjs
- Globe.tsx
- GlobeTexture
- presence.ts
- loadFonts
- AppBackground.tsx
- homeEvents.ts
- 001_init.sql
- 020_notifications.sql
- liquidEpoch.ts
- touchWatch.ts
- InsideStep.tsx
- public
- code-scene.test.js
- ThemeTransition.tsx
- code-player.test.js
- import-missing.test.js
- FollowRow
- widgets/types.ts
- song-order.test.js
- impactAsync
- selectionAsync
- AppIconScreen.tsx
- getBrowseSession
- sync.tsx
- zing.ts
- MomentsSection.tsx
- lyrics.ts
- leaves.ts
- ref_react_native_async_storage_async_storage
- android-signing.js
- RoomSync.tsx
- walk
- CoverCropper
- Scale
- AppIconScreen
- sceneOf
- snowflakes.ts
- smokeTones.ts
- icons
- android-release-tuning.js
- LabStamp.tsx
- voiceSource
- voiceRegister.ts
- scenes.ts
- public.post_rows
- GlobeHandle
- ChatPanel
- Bridge
- Props
- Props
- accents.ts
- 007_trending.sql
- 014_donations.sql
- setAppIcon
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
- card
- material
- buildPlaces
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 432 edges
2. `useTheme()` - 347 edges
3. `Tap()` - 310 edges
4. `useT()` - 299 edges
5. `log()` - 200 edges
6. `SmartImage()` - 132 edges
7. `kvSet()` - 112 edges
8. `kvGet()` - 107 edges
9. `useNav()` - 104 edges
10. `usePlayerPick()` - 100 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `put()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/deck/pages.tsx → src/components/haptics.ts
- `row()` --calls--> `Text()`  [EXTRACTED]
  src/components/AccountDrawer.tsx → src/components/T.tsx
- `AppleDock()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/haptics.ts
- `release()` --indirect_call--> `endMotion()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/JankMonitor.tsx

## Import Cycles
- 2-file cycle: `src/components/AccountDrawer.tsx -> src/components/StreakAvatar.tsx -> src/components/AccountDrawer.tsx`
- 2-file cycle: `src/data/db.ts -> src/data/importMissing.ts -> src/data/db.ts`
- 2-file cycle: `src/theme/ThemeProvider.tsx -> src/theme/fonts.ts -> src/theme/ThemeProvider.tsx`
- 2-file cycle: `src/data/applog.ts -> src/data/blackbox.ts -> src/data/applog.ts`
- 2-file cycle: `src/components/Cover.tsx -> src/data/downloads.ts -> src/components/Cover.tsx`
- 2-file cycle: `src/components/AppleDock.tsx -> src/components/FloatingDock.tsx -> src/components/AppleDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/TabIcon.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/ZyxDock.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/glass/GlassLayer.tsx -> src/components/glass/Lens.tsx -> src/components/glass/GlassLayer.tsx`
- 3-file cycle: `src/data/applog.ts -> src/data/db.ts -> src/data/importMissing.ts -> src/data/applog.ts`
- 3-file cycle: `src/components/ActionSheet.tsx -> src/components/PostComposer.tsx -> src/components/PostCard.tsx -> src/components/ActionSheet.tsx`
- 4-file cycle: `src/data/applog.ts -> src/data/blackbox.ts -> src/data/db.ts -> src/data/importMissing.ts -> src/data/applog.ts`
- 4-file cycle: `src/components/glass/autoLens.ts -> src/data/db.ts -> src/data/importMissing.ts -> src/data/applog.ts -> src/components/glass/autoLens.ts`

## Communities (180 total, 18 thin omitted)

### Community 0 - "Text"
Cohesion: 0.04
Nodes (102): card(), fade(), mini(), tile(), DrawerPush(), Quick(), AlexBubble(), useBubbleSkin() (+94 more)

### Community 1 - "ref_react"
Cohesion: 0.05
Nodes (62): EYES_FX, HOLD, styles, AudioModeHost(), closed(), DarkGlass(), setShown(), subs (+54 more)

### Community 2 - "HomeScreen.tsx"
Cohesion: 0.05
Nodes (85): play(), BUBBLE_MIN, HOME_TAB_ORDER, CardDeck(), EdgeFade(), MaskedView, loadTaste(), HEADER_SIDE (+77 more)

### Community 3 - "SettingsScreen.tsx"
Cohesion: 0.06
Nodes (80): useContentInsets(), GlassScroll(), pasteText(), tabBtn(), cleanTag(), ProfileEditSheet(), EnterFrom, useRotateEnter() (+72 more)

### Community 4 - "SmartImage"
Cohesion: 0.05
Nodes (71): Cover(), SmartImage(), styles, hasIosDockGlass, ARTIST_W, styles, DeckItem, HeroPage (+63 more)

### Community 5 - "usePlayerPick"
Cohesion: 0.05
Nodes (80): MiniLine(), openAudioMode(), DOTS, PlayerDots(), CloseZone(), usePlayerActive(), Size, SizeContext (+72 more)

### Community 6 - "FloatingDock.tsx"
Cohesion: 0.04
Nodes (63): AM, amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI() (+55 more)

### Community 7 - "fxEngine.ts"
Cohesion: 0.04
Nodes (74): solo(), VoicePage(), showToast(), Api, Buf, bufferSource(), buildChain(), buildEq() (+66 more)

### Community 8 - "ThemeStudioScreen.tsx"
Cohesion: 0.05
Nodes (56): CodeArt(), HomeArt, LINE, paint(), PlayerArt, SCENES, SearchArt, StyleArt() (+48 more)

### Community 9 - "Glass.tsx"
Cohesion: 0.05
Nodes (61): Skin, styles, FadeBottom(), MaskedView, AG, AppleGlass(), useGlassBackdrop(), BlurTargetCtx (+53 more)

### Community 10 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (75): artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf(), closeWrap(), Cloud() (+67 more)

### Community 12 - "audioPlayer.ts"
Cohesion: 0.05
Nodes (47): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+39 more)

### Community 13 - "VinylPlayer.tsx"
Cohesion: 0.06
Nodes (57): markRender(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce() (+49 more)

### Community 14 - "LogScreen.tsx"
Cohesion: 0.06
Nodes (59): DayMeta, dayOf(), fmtTime(), getDayLines(), getLog(), KEEP_DAYS, listLogDays(), LogLine (+51 more)

### Community 15 - "CodeStage.tsx"
Cohesion: 0.06
Nodes (60): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), picture() (+52 more)

### Community 16 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (58): useSheetOpen(), LyricsView(), RestingPlayer(), usePlayerTransition(), QueueSheet, subscribeOpen(), useQueueOpen(), cache (+50 more)

### Community 17 - "UpdatePopup.tsx"
Cohesion: 0.08
Nodes (52): Ask, Bar(), firstStep(), go(), Icon(), offerUpdate(), Sheet(), startUpdate() (+44 more)

### Community 18 - "ThemeProvider.tsx"
Cohesion: 0.06
Nodes (54): hits, setAutoLensHandler(), setAutoLensState(), noteOrientation(), deleteAppFile(), rebaseAppFile(), use(), isAccentId() (+46 more)

### Community 20 - "importJob.ts"
Cohesion: 0.06
Nodes (54): cancelImport(), ImportFrom, ImportStep, parseYouTubeList(), put(), startImport(), end(), gone() (+46 more)

### Community 21 - "ActionSheet.tsx"
Cohesion: 0.05
Nodes (35): ActionSheetProvider(), goArtist(), headerOf(), renderHead(), songActions(), Confirm, Content, Ctx (+27 more)

### Community 22 - "SearchScreen.tsx"
Cohesion: 0.06
Nodes (48): InputBody(), bubblePath(), BubbleSkin(), MaskedView, useDockCollapse(), useGlass(), useRenderProbe(), RowDots() (+40 more)

### Community 23 - "PostCard.tsx"
Cohesion: 0.08
Nodes (46): useActionSheet(), CommentsPopup(), useAttachCover(), authorOf(), Card, CardTalk(), Notice(), PostSheet() (+38 more)

### Community 24 - "alex.ts"
Cohesion: 0.04
Nodes (10): ACC, ALEX_GLOW, AlexLook, DEFAULT, EYES, look, ORB, SOLID (+2 more)

### Community 25 - "ArtistScreen"
Cohesion: 0.07
Nodes (44): FolderBack, DeskItem, HomeDesk(), lastDays(), mmss(), RecentRows(), styles, CellInfo (+36 more)

### Community 26 - "community.ts"
Cohesion: 0.07
Nodes (48): load(), remove(), send(), cache, CommentParts, styles, Cam, cam() (+40 more)

### Community 27 - "db.ts"
Cohesion: 0.08
Nodes (51): addToPlaylist(), addToPlaylistAt(), changed(), ContextKind, createPlaylist(), DB, deletePlaylist(), getArtistListening() (+43 more)

### Community 28 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (46): bigThumb(), bgStats, localUri(), checkNetwork(), isOnline(), listeners, PROBES, schedule() (+38 more)

### Community 29 - "hapticTick"
Cohesion: 0.08
Nodes (42): H, h(), hapticTick(), set(), AboutStep(), AGE_IDS, AGES, Chip() (+34 more)

### Community 30 - "SwipeFeed.tsx"
Cohesion: 0.07
Nodes (46): feedAudio, FeedSoundGate(), main, shown(), useFeedSound(), Bar(), time(), CardHandle (+38 more)

### Community 31 - "BeachPlayer.tsx"
Cohesion: 0.07
Nodes (37): Slider(), audio(), BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape() (+29 more)

### Community 32 - "CollectionScreen.tsx"
Cohesion: 0.07
Nodes (44): BAND, BAND_END, BAND_TOP, Playing(), DotMark(), setPlaylistCover(), setPlaylistPublic(), batchOf() (+36 more)

### Community 33 - "SwipeBack.tsx"
Cohesion: 0.08
Nodes (40): beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M, marks (+32 more)

### Community 34 - "QrSheet.tsx"
Cohesion: 0.07
Nodes (35): renderBody(), ToggleRow(), WordsRow(), CountryPicker(), fold(), Picker(), styles, clock() (+27 more)

### Community 35 - "CreateRoomScreen.tsx"
Cohesion: 0.11
Nodes (41): CreateRoomPopup(), myPlaylists(), glassShadow(), squareRadius(), alpha(), AVATAR_COLORS, canCopy(), CloseIcon() (+33 more)

### Community 36 - "Flow.tsx"
Cohesion: 0.11
Nodes (42): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+34 more)

### Community 37 - "SupportScreen.tsx"
Cohesion: 0.09
Nodes (39): Bill, BILLS, build(), Donation, fetchFunding(), Funding, Goals, goals() (+31 more)

### Community 38 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 39 - "FireplacePlayer.tsx"
Cohesion: 0.06
Nodes (35): readTime(), fireDoor, fireSolo, getLiveRate(), BACK, BLOWN, candle(), CandleFlame() (+27 more)

### Community 40 - "log"
Cohesion: 0.09
Nodes (40): open(), AppUpdater(), musicBusy(), stopMusic(), open(), showMore(), AFFECTED, installedNativeVersion() (+32 more)

### Community 41 - "flog"
Cohesion: 0.14
Nodes (38): alone(), applyMode(), cancelDip(), catchUp(), chainKey(), clockRuns(), crossfadeSource(), decodes() (+30 more)

### Community 42 - "pages.tsx"
Cohesion: 0.08
Nodes (38): APath, at(), Band, Bands(), clock(), EightPage(), EqPage(), FadePage() (+30 more)

### Community 43 - "ref_shopify_react_native_skia"
Cohesion: 0.08
Nodes (32): clock, Drift(), MapBackground(), MAP_SECONDS, mapShader(), BLUR_PICKS, BLUR_REDUCTION, BlurAuto (+24 more)

### Community 44 - "downloads.ts"
Cohesion: 0.10
Nodes (36): quick(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey(), dir() (+28 more)

### Community 45 - "theme/types.ts"
Cohesion: 0.09
Nodes (33): GLASS_MATERIALS, GLASS_TYPES, GlassMaterial, LensMaterial, lensPeak(), LensRim, migrateMaterial(), en (+25 more)

### Community 46 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 47 - "DeckSheet.tsx"
Cohesion: 0.08
Nodes (33): FADE, LabelStyle, SLEEP, SPEED, styles, VOICE, ScaleSpec, Bubble() (+25 more)

### Community 48 - "kvGet"
Cohesion: 0.10
Nodes (34): noteJank(), kvGet(), Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder() (+26 more)

### Community 49 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 50 - "skin.ts"
Cohesion: 0.08
Nodes (27): BackdropBlur(), Deck(), goTo(), settle(), mod(), playerProgress, circle, CodeEdge() (+19 more)

### Community 51 - "kvSet"
Cohesion: 0.15
Nodes (31): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+23 more)

### Community 52 - "LibraryScreen"
Cohesion: 0.08
Nodes (29): whenPlayed(), sheet(), dismissPublicSwitchNotice(), publicSwitchNotice(), AddHero(), side(), folderColor(), LAND_LEFT() (+21 more)

### Community 53 - "components/layout.ts"
Cohesion: 0.09
Nodes (28): DropPreview(), DockIcon(), FloatingDock(), PlayerItem(), withAlpha(), clamp(), computeLayout(), DOCK_THICKNESS (+20 more)

### Community 54 - "Track"
Cohesion: 0.08
Nodes (32): Item, getSaved(), HeardItem, ListenStats, PlayContext, RecentItem, Taste, WrapData (+24 more)

### Community 55 - "currentAccount"
Cohesion: 0.17
Nodes (30): currentAccount(), checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile(), keepImage() (+22 more)

### Community 56 - "useT"
Cohesion: 0.13
Nodes (26): airplay(), OutputChip(), HomeBento, HomeTabTiles(), useSearchLayout(), Browse(), Discover, HeroCard() (+18 more)

### Community 57 - "RoomScreen.tsx"
Cohesion: 0.09
Nodes (29): landDockStrip(), Avatar(), colorFor(), ReorderableScrollView(), PeoplePopup(), toggle(), HostChip(), follow() (+21 more)

### Community 58 - "useDraggable.ts"
Cohesion: 0.10
Nodes (26): DOCK_GAP, DOCK_PADDING, dockCell(), targetPosition(), useFrame(), clampV(), MiniPlayer(), pressIn() (+18 more)

### Community 59 - "rooms.ts"
Cohesion: 0.16
Nodes (31): Active, activeSubs, createRoom(), endLive(), entries, entry(), getActiveRoom(), isReaction() (+23 more)

### Community 60 - "cacheGet"
Cohesion: 0.12
Nodes (29): prefetchThumbs(), CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markBackupDirty(), markNow() (+21 more)

### Community 61 - "PlayerTransition.tsx"
Cohesion: 0.09
Nodes (23): Freeze(), Pending, Suspender(), ArtSlab(), GlassInside(), MaskedView, NoLens(), HeavyContext (+15 more)

### Community 62 - "GlassLayer.tsx"
Cohesion: 0.10
Nodes (23): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+15 more)

### Community 63 - "AccountDrawer.tsx"
Cohesion: 0.12
Nodes (23): AccountDrawer(), close(), go(), row(), DOT_WELL_DARK, drawerDim, drawerShift, Icon (+15 more)

### Community 64 - "LibrarySwitch.tsx"
Cohesion: 0.13
Nodes (22): countLiveBlur(), HazeFill(), alpha(), LibraryCornerPill(), SegmentSwitch(), styles, SkinFill(), SkinKind (+14 more)

### Community 65 - "Ambient.tsx"
Cohesion: 0.09
Nodes (26): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+18 more)

### Community 66 - "EditProfileScreen.tsx"
Cohesion: 0.13
Nodes (22): AvatarFrame(), CenterMenu(), RingAvatar(), copyIntoApp(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait() (+14 more)

### Community 67 - "kit.tsx"
Cohesion: 0.10
Nodes (23): release(), hapticSnap(), haptic(), open(), onBubbleHold(), DOT_D, DOT_L, DotPal (+15 more)

### Community 68 - "LoopPost.tsx"
Cohesion: 0.11
Nodes (24): InlineComments(), like(), load(), row(), send(), InlineHandle, BoldIcon(), BURST_IN (+16 more)

### Community 69 - "MyCollectionScreen.tsx"
Cohesion: 0.17
Nodes (25): hapticPress(), addToCollection(), CAPACITY, collectionCount(), collectionHas(), CollectionList, CollectionSong, getCollection() (+17 more)

### Community 70 - "mono"
Cohesion: 0.13
Nodes (22): fmtCount(), LIVE_RED, LiveArt(), LiveBadge(), liveFor(), RoomCard(), roomCover(), RoomsPanel() (+14 more)

### Community 71 - "coverTint.ts"
Cohesion: 0.12
Nodes (23): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+15 more)

### Community 72 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (26): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsProps (+18 more)

### Community 73 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 74 - "LibraryScreen.tsx"
Cohesion: 0.10
Nodes (24): Piece(), PopLook, Box, Cell(), LibraryViewBody(), place(), Sort, styles (+16 more)

### Community 75 - "perfFlags.ts"
Cohesion: 0.11
Nodes (22): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+14 more)

### Community 76 - "HomeBento.tsx"
Cohesion: 0.15
Nodes (20): HomeTabId, styles, TabIcon(), TABS, TabTile(), EASE, Icon(), KEY (+12 more)

### Community 77 - "BordersScreen.tsx"
Cohesion: 0.17
Nodes (22): openAccountDrawer(), Count(), DOT_RED(), BORDER_COLORS, StreakAvatar(), styles, CLUSTER_H, CLUSTER_W (+14 more)

### Community 78 - "AvatarFrame.tsx"
Cohesion: 0.13
Nodes (24): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+16 more)

### Community 79 - "DeckSheet"
Cohesion: 0.17
Nodes (22): DeckKey(), DeckSheet(), press(), show(), VoiceHeard(), liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet() (+14 more)

### Community 80 - "Cassette.tsx"
Cohesion: 0.13
Nodes (17): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+9 more)

### Community 81 - "pop.ts"
Cohesion: 0.10
Nodes (18): outline(), RoomTicket(), IconName, Look, PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+10 more)

### Community 82 - "AlexScreen.tsx"
Cohesion: 0.11
Nodes (19): AlexChoice(), AlexLive(), ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, alexGlow(), alexLayers() (+11 more)

### Community 83 - "Room.tsx"
Cohesion: 0.17
Nodes (22): FOOT_H, PAGE_H, AG, APath, back(), floor(), isHex(), Mic (+14 more)

### Community 84 - "backdrop.tsx"
Cohesion: 0.16
Nodes (18): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, SmokeSky() (+10 more)

### Community 85 - "appGate.ts"
Cohesion: 0.13
Nodes (18): supabase, read(), appBuildNumber(), channelName(), check(), GateState, getState(), listeners (+10 more)

### Community 86 - "AlexMessage.tsx"
Cohesion: 0.16
Nodes (21): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+13 more)

### Community 87 - "HomeMini.tsx"
Cohesion: 0.14
Nodes (17): Covers, EditHome(), H, HomeResetButton(), Look, Mini, Pic(), readCovers() (+9 more)

### Community 88 - "NotificationsScreen"
Cohesion: 0.13
Nodes (20): fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb(), subs, userLink() (+12 more)

### Community 89 - "EffectOverlay.tsx"
Cohesion: 0.19
Nodes (20): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+12 more)

### Community 90 - "ref_fs"
Cohesion: 0.10
Nodes (13): fs, j, fs, j, n, { createClient }, db, fs (+5 more)

### Community 91 - "AlexFlat.tsx"
Cohesion: 0.13
Nodes (15): Alex(), Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade() (+7 more)

### Community 92 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 93 - "ReactButton.tsx"
Cohesion: 0.19
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 94 - "AuthScreen"
Cohesion: 0.18
Nodes (20): cleanUsername(), resetStart(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field() (+12 more)

### Community 95 - "widgets/looks.ts"
Cohesion: 0.16
Nodes (17): TOON_ACCENTS, both(), buildLooks(), code(), DOT, from(), getWidgetLooks(), hasWidgets (+9 more)

### Community 96 - "layouts.ios.tsx"
Cohesion: 0.12
Nodes (10): NowPlaying(), nowPlaying, Streak(), streak, Conf, NowPlaying(), nowPlaying, streak (+2 more)

### Community 97 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 98 - "getPlaylists"
Cohesion: 0.19
Nodes (15): myTracks(), playlistItems(), songItems(), getLikedTracks(), getPlaylists(), getPlaylistTracks(), COVERS(), coverUrl() (+7 more)

### Community 99 - "app-update.test.js"
Cohesion: 0.13
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 100 - "CardFrame.tsx"
Cohesion: 0.19
Nodes (16): SwayLayer(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+8 more)

### Community 101 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 102 - "alexBrain.ts"
Cohesion: 0.18
Nodes (17): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt(), now (+9 more)

### Community 103 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 104 - "streak.ts"
Cohesion: 0.23
Nodes (15): pickMessage(), saved(), dbVersion(), getPlayDays(), addDays(), BORDERS, compute(), dayKey() (+7 more)

### Community 105 - "WrapPill.tsx"
Cohesion: 0.18
Nodes (15): useFxClock(), run(), FallingFlake, Flake(), GREY_DARK, GREY_LIGHT, Star(), styles (+7 more)

### Community 106 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 107 - "feed-audio.test.js"
Cohesion: 0.15
Nodes (10): assert, file, fs, m, path, song(), ts, wait() (+2 more)

### Community 108 - "PostComposer.tsx"
Cohesion: 0.19
Nodes (13): AttachPicker(), section(), ComposerHost(), composerListeners, entryToAttach(), styles, trackToAttach(), subscribeDb() (+5 more)

### Community 109 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 110 - "lastThumb"
Cohesion: 0.21
Nodes (15): albumPlaylistId(), allButOne(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard() (+7 more)

### Community 111 - "LeafCanvas"
Cohesion: 0.41
Nodes (16): AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas(), pickEffect() (+8 more)

### Community 112 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 113 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (8): Ask, beforeGlass(), GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles

### Community 114 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 115 - "Globe.tsx"
Cohesion: 0.19
Nodes (10): fx(), Globe, Props, RECTS, hsl(), TEX_SCALE, PLACE_GAP, PLACES (+2 more)

### Community 116 - "GlobeTexture"
Cohesion: 0.26
Nodes (6): GlobeTexture, hueOf(), text(), CollectionItem, itemKey(), Place

### Community 117 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 119 - "AppBackground.tsx"
Cohesion: 0.32
Nodes (11): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+3 more)

### Community 120 - "homeEvents.ts"
Cohesion: 0.15
Nodes (10): libSubs, onHomeReselect(), onLibraryPlaylists(), openLibraryPlaylists(), RequestableTab, requestTab(), shownSubs, subs (+2 more)

### Community 121 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 122 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 123 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 124 - "touchWatch.ts"
Cohesion: 0.19
Nodes (12): changed(), down, lift(), onHomeBar(), Point, rootTouch, since, Touch (+4 more)

### Community 125 - "InsideStep.tsx"
Cohesion: 0.22
Nodes (12): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+4 more)

### Community 126 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 127 - "code-scene.test.js"
Cohesion: 0.17
Nodes (8): assert, fs, mod, path, shaders, src, test, ts

### Community 128 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 129 - "code-player.test.js"
Cohesion: 0.17
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 130 - "import-missing.test.js"
Cohesion: 0.18
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 131 - "FollowRow"
Cohesion: 0.32
Nodes (10): FollowRow, PersonPopup(), feedKey(), rankPage(), score(), useFeed(), applyPatch(), onPostPatch() (+2 more)

### Community 132 - "widgets/types.ts"
Cohesion: 0.20
Nodes (8): nowPlaying, streak, Base, Env, Handle, Look, Looks, StreakProps

### Community 133 - "song-order.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, list, mod, path, src, test, ts

### Community 134 - "impactAsync"
Cohesion: 0.24
Nodes (11): create(), longPress(), open(), impactAsync(), notificationAsync(), run(), goLive(), askCode() (+3 more)

### Community 135 - "selectionAsync"
Cohesion: 0.18
Nodes (9): toggle(), selectionAsync(), toggle(), readAll(), go(), CoverRing(), fmtTime(), ringOf() (+1 more)

### Community 136 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 137 - "getBrowseSession"
Cohesion: 0.25
Nodes (11): getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getYTLyrics(), rawShelves() (+3 more)

### Community 138 - "sync.tsx"
Cohesion: 0.31
Nodes (8): useWidgetLooks(), cover(), Lib, scheme(), Sync(), run(), widgets(), WidgetSync()

### Community 139 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 140 - "MomentsSection.tsx"
Cohesion: 0.22
Nodes (9): dayFor(), FREE, GRADS, MomentId, OFFICE, Slot, slotNow(), STUDENT (+1 more)

### Community 141 - "lyrics.ts"
Cohesion: 0.31
Nodes (8): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, parseLrc(), Status

### Community 142 - "leaves.ts"
Cohesion: 0.29
Nodes (8): almond(), drawLeaf(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 143 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 144 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 145 - "RoomSync.tsx"
Cohesion: 0.42
Nodes (8): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), roomPlaylistTracks(), setRoomPlayerBridge(), useRoom()

### Community 146 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 147 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 148 - "Scale"
Cohesion: 0.36
Nodes (7): Marks, Piece, Scale(), clean(), drop(), live(), nudge()

### Community 149 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 150 - "sceneOf"
Cohesion: 0.39
Nodes (7): css(), lum(), sceneOf(), at(), tame(), toHsl(), toRgb()

### Community 151 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 152 - "smokeTones.ts"
Cohesion: 0.32
Nodes (7): hex(), hexToRgb01(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), to255()

### Community 154 - "android-release-tuning.js"
Cohesion: 0.29
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 155 - "LabStamp.tsx"
Cohesion: 0.38
Nodes (6): LabStamp(), Stamp, STAMP, styles, two(), when()

### Community 156 - "voiceSource"
Cohesion: 0.33
Nodes (5): already(), semisFor(), voiceSource(), apply(), cents()

### Community 157 - "voiceRegister.ts"
Cohesion: 0.38
Nodes (5): Heard, hearRegister(), Pcm, Register, rest()

### Community 158 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 159 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 161 - "ChatPanel"
Cohesion: 0.47
Nodes (6): ChatPanel(), row(), sameGroup(), send(), sig(), hhmm()

### Community 165 - "accents.ts"
Cohesion: 0.50
Nodes (3): ACCENT_IDS, ACCENTS, Shade

### Community 166 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 167 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 168 - "setAppIcon"
Cohesion: 0.67
Nodes (3): applyOnLeave(), nativeIcon(), setAppIcon()

### Community 172 - "card"
Cohesion: 0.67
Nodes (3): cover(), fmt(), card()

## Knowledge Gaps
- **18 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `ref_react`, `HomeScreen.tsx`, `SettingsScreen.tsx`, `SmartImage`, `usePlayerPick`, `FloatingDock.tsx`, `fxEngine.ts`, `ThemeStudioScreen.tsx`, `Glass.tsx`, `VinylPlayer.tsx`, `LogScreen.tsx`, `NowPlayingScreen.tsx`, `UpdatePopup.tsx`, `ActionSheet.tsx`, `SearchScreen.tsx`, `PostCard.tsx`, `ArtistScreen`, `community.ts`, `hapticTick`, `SwipeFeed.tsx`, `BeachPlayer.tsx`, `CollectionScreen.tsx`, `QrSheet.tsx`, `CreateRoomScreen.tsx`, `Flow.tsx`, `SupportScreen.tsx`, `FireplacePlayer.tsx`, `pages.tsx`, `DeckSheet.tsx`, `skin.ts`, `kvSet`, `LibraryScreen`, `components/layout.ts`, `useT`, `RoomScreen.tsx`, `AccountDrawer.tsx`, `LibrarySwitch.tsx`, `EditProfileScreen.tsx`, `kit.tsx`, `LoopPost.tsx`, `MyCollectionScreen.tsx`, `mono`, `LyricsView.tsx`, `LibraryScreen.tsx`, `HomeBento.tsx`, `BordersScreen.tsx`, `DeckSheet`, `Cassette.tsx`, `pop.ts`, `AlexScreen.tsx`, `AlexMessage.tsx`, `HomeMini.tsx`, `NotificationsScreen`, `ReactButton.tsx`, `AuthScreen`, `getPlaylists`, `SpaceLyrics.tsx`, `WrapPill.tsx`, `PostComposer.tsx`, `GlassWarning.tsx`, `InsideStep.tsx`, `FollowRow`, `selectionAsync`, `AppIconScreen.tsx`, `MomentsSection.tsx`, `CoverCropper`, `Scale`, `AppIconScreen`, `LabStamp.tsx`, `ChatPanel`, `card`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.04361921603300914 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `Text`, `ref_react`, `HomeScreen.tsx`, `SmartImage`, `fxEngine.ts`, `ThemeStudioScreen.tsx`, `Glass.tsx`, `WrapScreen.tsx`, `audioPlayer.ts`, `VinylPlayer.tsx`, `LogScreen.tsx`, `CodeStage.tsx`, `NowPlayingScreen.tsx`, `UpdatePopup.tsx`, `ThemeProvider.tsx`, `appIcons.ts`, `importJob.ts`, `ActionSheet.tsx`, `SearchScreen.tsx`, `PlayerProvider.tsx`, `hapticTick`, `SwipeFeed.tsx`, `SwipeBack.tsx`, `QrSheet.tsx`, `CreateRoomScreen.tsx`, `SupportScreen.tsx`, `flog`, `ref_shopify_react_native_skia`, `downloads.ts`, `DeckSheet.tsx`, `kvGet`, `kvSet`, `Track`, `currentAccount`, `useT`, `useDraggable.ts`, `rooms.ts`, `cacheGet`, `GlassLayer.tsx`, `AccountDrawer.tsx`, `kit.tsx`, `mono`, `coverTint.ts`, `ytmusic.ts`, `perfFlags.ts`, `appGate.ts`, `AlexMessage.tsx`, `NotificationsScreen`, `alexBrain.ts`, `FileCache`, `lastThumb`, `GlassWarning.tsx`, `loadFonts`, `liquidEpoch.ts`, `touchWatch.ts`, `impactAsync`, `getBrowseSession`, `sync.tsx`, `zing.ts`, `MomentsSection.tsx`, `ref_react_native_async_storage_async_storage`, `RoomSync.tsx`, `setAppIcon`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.04887690925426774 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `Text` to `ref_react`, `HomeScreen.tsx`, `SettingsScreen.tsx`, `SmartImage`, `usePlayerPick`, `FloatingDock.tsx`, `ThemeStudioScreen.tsx`, `Glass.tsx`, `WrapScreen.tsx`, `LogScreen.tsx`, `NowPlayingScreen.tsx`, `UpdatePopup.tsx`, `ThemeProvider.tsx`, `ActionSheet.tsx`, `SearchScreen.tsx`, `PostCard.tsx`, `ArtistScreen`, `community.ts`, `PlayerProvider.tsx`, `hapticTick`, `SwipeFeed.tsx`, `CollectionScreen.tsx`, `SwipeBack.tsx`, `CreateRoomScreen.tsx`, `Flow.tsx`, `SupportScreen.tsx`, `DeckSheet.tsx`, `skin.ts`, `LibraryScreen`, `components/layout.ts`, `useT`, `RoomScreen.tsx`, `useDraggable.ts`, `PlayerTransition.tsx`, `AccountDrawer.tsx`, `LibrarySwitch.tsx`, `Ambient.tsx`, `EditProfileScreen.tsx`, `kit.tsx`, `LoopPost.tsx`, `MyCollectionScreen.tsx`, `mono`, `LibraryScreen.tsx`, `HomeBento.tsx`, `BordersScreen.tsx`, `DeckSheet`, `pop.ts`, `AlexScreen.tsx`, `backdrop.tsx`, `AlexMessage.tsx`, `HomeMini.tsx`, `NotificationsScreen`, `Reorderable.tsx`, `PostComposer.tsx`, `GlassWarning.tsx`, `AppBackground.tsx`, `ThemeTransition.tsx`, `FollowRow`, `AppIconScreen.tsx`, `sync.tsx`, `MomentsSection.tsx`, `CoverCropper`, `AppIconScreen`, `LabStamp.tsx`, `ChatPanel`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.04835698282300224 - nodes in this community are weakly interconnected._
- **Should `SettingsScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05584192439862543 - nodes in this community are weakly interconnected._