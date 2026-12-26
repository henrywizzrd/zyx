# Graph Report - code  (2026-12-26)

## Corpus Check
- 383 files · ~508,629 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4933 nodes · 17991 edges · 166 communities (150 shown, 16 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 130 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- T.tsx
- LoopPost.tsx
- Text
- HaloPlayer.tsx
- LibraryScreen.tsx
- AccountDrawer.tsx
- HomeScreen.tsx
- useT
- kit.tsx
- skin.ts
- WrapScreen.tsx
- RoomsPanel.tsx
- ThemeStudioScreen.tsx
- fxEngine.ts
- db.ts
- CodeStage.tsx
- NowPlayingScreen.tsx
- useContentInsets
- alex.ts
- appIcons.ts
- FireplacePlayer.tsx
- log
- SwipeBack.tsx
- UpdatePopup.tsx
- CollectionScreen.tsx
- SettingsScreen.tsx
- pages.tsx
- ref_react_native
- kvSet
- importJob.ts
- PlayerProvider.tsx
- flog
- auth.ts
- VinylPlayer.tsx
- 015_music_rooms.sql
- ref_react
- SearchDiscover.tsx
- Flow.tsx
- ytmusic
- SupportScreen.tsx
- currentAccount
- hapticTick
- WrapPill.tsx
- ThemeProvider.tsx
- audioPlayer.ts
- QrSheet.tsx
- downloads.ts
- frames.ts
- perfFlags.ts
- public.profiles
- ActionSheet.tsx
- coverTint.ts
- useScreenSize
- rooms.ts
- cacheGet
- DeckSheet.tsx
- Globe.tsx
- MyCollectionScreen.tsx
- Ambient.tsx
- LookArt.tsx
- usePlayerPick
- ZyxDock.tsx
- PlayerTransition.tsx
- MomentsSection.tsx
- Reorderable.tsx
- Nav.tsx
- vibrate.ts
- Popup.tsx
- RoomScreen.tsx
- ytmusic.ts
- LyricsView.tsx
- AvatarFrame.tsx
- components/layout.ts
- EffectOverlay.tsx
- AppleDock.tsx
- MuseumScreen.tsx
- applog.ts
- beachFlat.ts
- Room.tsx
- FloatingDock.tsx
- ToonSnow.tsx
- ThemeStudioScreen
- LogScreen.tsx
- GenreScreen.tsx
- HomeMini.tsx
- ReactButton.tsx
- LogScreen
- getBrowseSession
- LeafCanvas
- app-update.test.js
- trending-sync/index.ts
- CardFrame.tsx
- songInMemory
- social.ts
- sleepTimer.ts
- SpaceLyrics.tsx
- lab-publish.js
- appGate.ts
- deviceReport.ts
- images.ts
- TicketPost.tsx
- FileCache
- public.note_player_wanted
- AppUpdater.tsx
- player-cache.mjs
- MiniPlayer.tsx
- presence.ts
- touchWatch.ts
- GlassWarning.tsx
- ref_fs
- Alex.tsx
- liquidEpoch.ts
- useDraggable
- blackbox.ts
- keptCollections.ts
- 001_init.sql
- 020_notifications.sql
- DockIcons.tsx
- HomeBento.tsx
- coverGradient.ts
- public
- code-scene.test.js
- code-player.test.js
- import-missing.test.js
- AlexFlat.tsx
- song-order.test.js
- AppIconScreen.tsx
- lyrics.ts
- zing.ts
- look.ts
- ZyxDock
- walk
- ref_react_native_async_storage_async_storage
- android-signing.js
- RoomSync.tsx
- notifications.ts
- leaves.ts
- readPosts.ts
- AppIconScreen
- sceneOf
- lab-prune.js
- android-release-tuning.js
- Ctx
- alexEyes.ts
- searchMusic
- VinylProps
- scenes.ts
- snowflakes.ts
- public.post_rows
- GlobeHandle
- currentAppIcon
- Bridge
- Props
- Props
- 007_trending.sql
- 014_donations.sql
- squish
- setAlexLook
- NativeIcons
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 415 edges
2. `useTheme()` - 333 edges
3. `Tap()` - 299 edges
4. `useT()` - 280 edges
5. `log()` - 190 edges
6. `SmartImage()` - 125 edges
7. `kvSet()` - 110 edges
8. `kvGet()` - 104 edges
9. `useNav()` - 99 edges
10. `LibraryScreen()` - 99 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `openLibMore()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/screens/LibraryScreen.tsx → src/components/QrSheet.tsx
- `put()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/deck/pages.tsx → src/components/haptics.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `row()` --calls--> `Text()`  [EXTRACTED]
  src/components/AccountDrawer.tsx → src/components/T.tsx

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

## Communities (166 total, 16 thin omitted)

### Community 0 - "T.tsx"
Cohesion: 0.04
Nodes (105): AG, AppleGlass(), EDGE, GlassFill(), GlassInsideCtx, GlassNowCtx, glassShadow(), hasIosDockGlass (+97 more)

### Community 1 - "LoopPost.tsx"
Cohesion: 0.05
Nodes (106): useActionSheet(), CommentsPopup(), load(), remove(), send(), styles, FollowRow, Person (+98 more)

### Community 2 - "Text"
Cohesion: 0.05
Nodes (93): Quick(), SideButton(), useDockCollapse(), useGlass(), DeckCard(), one(), PopWords(), Cell() (+85 more)

### Community 3 - "HaloPlayer.tsx"
Cohesion: 0.05
Nodes (76): closed(), openAudioMode(), setShown(), LyricsView(), DOTS, CloseZone(), usePlayerActive(), QueueSheet (+68 more)

### Community 4 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (76): FolderBack, DeskItem, HomeDesk(), lastDays(), mmss(), RecentRows(), styles, CellInfo (+68 more)

### Community 5 - "AccountDrawer.tsx"
Cohesion: 0.05
Nodes (78): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+70 more)

### Community 6 - "HomeScreen.tsx"
Cohesion: 0.04
Nodes (68): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+60 more)

### Community 7 - "useT"
Cohesion: 0.04
Nodes (57): AppGateLock(), styles, Cell(), AppleDockLand(), AudioModeHost(), DarkGlass(), subs, useShown() (+49 more)

### Community 8 - "kit.tsx"
Cohesion: 0.05
Nodes (67): AboutStep(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles, GENRES (+59 more)

### Community 9 - "skin.ts"
Cohesion: 0.06
Nodes (65): Playing(), Cover(), SmartImage(), squareRadius(), ARTIST_W, ArtistCard(), styles, HeroPage (+57 more)

### Community 10 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (77): WrapData, artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf(), closeWrap() (+69 more)

### Community 11 - "RoomsPanel.tsx"
Cohesion: 0.06
Nodes (68): CreateRoomPopup(), label(), myPlaylists(), HomeBento, HomeTabTiles(), TabTile(), alpha(), Avatar() (+60 more)

### Community 12 - "ThemeStudioScreen.tsx"
Cohesion: 0.04
Nodes (66): GLASS_MATERIALS, GLASS_TYPES, GlassMaterial, LENS, LensLook, LensMaterial, lensPeak(), LensRim (+58 more)

### Community 13 - "fxEngine.ts"
Cohesion: 0.04
Nodes (68): solo(), showToast(), already(), Api, Buf, buildChain(), cacheDir(), Ctx (+60 more)

### Community 15 - "db.ts"
Cohesion: 0.07
Nodes (65): renderBody(), songActions(), myTracks(), playlistItems(), songItems(), alexReact(), addToPlaylist(), addToPlaylistAt() (+57 more)

### Community 16 - "CodeStage.tsx"
Cohesion: 0.06
Nodes (59): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), picture() (+51 more)

### Community 17 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (57): useSheetOpen(), markRender(), useRenderProbe(), useBounce(), RestingPlayer(), usePlayerTransition(), subscribeOpen(), useQueueOpen() (+49 more)

### Community 18 - "useContentInsets"
Cohesion: 0.09
Nodes (51): useContentInsets(), PlayerArt, SearchArt, LookShelf(), pasteText(), sameLayout(), Group(), GROUP_COLORS (+43 more)

### Community 19 - "alex.ts"
Cohesion: 0.03
Nodes (15): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+7 more)

### Community 21 - "FireplacePlayer.tsx"
Cohesion: 0.05
Nodes (34): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+26 more)

### Community 22 - "log"
Cohesion: 0.07
Nodes (52): open(), clock(), FindSongSheet(), hear(), quiet(), preview(), log(), afterFound() (+44 more)

### Community 23 - "SwipeBack.tsx"
Cohesion: 0.07
Nodes (46): release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M (+38 more)

### Community 24 - "UpdatePopup.tsx"
Cohesion: 0.09
Nodes (46): Ask, Bar(), firstStep(), go(), Icon(), offerUpdate(), Sheet(), startUpdate() (+38 more)

### Community 25 - "CollectionScreen.tsx"
Cohesion: 0.06
Nodes (46): BAND, BAND_END, BAND_TOP, FadeBottom(), MaskedView, openComposer(), getPlaylist(), setPlaylistCover() (+38 more)

### Community 26 - "SettingsScreen.tsx"
Cohesion: 0.08
Nodes (40): GlassScroll(), Stamp, STAMP, styles, two(), when(), EnterFrom, noteOrientation() (+32 more)

### Community 27 - "pages.tsx"
Cohesion: 0.07
Nodes (46): DeckKey(), DeckSheet(), press(), show(), APath, at(), Band, Bands() (+38 more)

### Community 28 - "ref_react_native"
Cohesion: 0.07
Nodes (36): clock, Drift(), MapBackground(), MAP_SECONDS, mapShader(), BLUR_PICKS, BLUR_REDUCTION, BlurAuto (+28 more)

### Community 29 - "kvSet"
Cohesion: 0.08
Nodes (46): pickMessage(), noteJank(), saved(), AlexMood, AlexPhase, BASE_EN, BASE_VI, baseFor() (+38 more)

### Community 30 - "importJob.ts"
Cohesion: 0.07
Nodes (46): cancelImport(), clearImport(), ImportFrom, ImportStep, parseYouTubeList(), put(), startImport(), end() (+38 more)

### Community 31 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (42): bigThumb(), getTaste(), PlayContext, setLastPlaySecs(), localUri(), artistKey(), GENRE_QUERY, genreCache (+34 more)

### Community 32 - "flog"
Cohesion: 0.13
Nodes (41): alone(), applyEq(), applyMode(), buildEq(), cancelDip(), catchUp(), chainKey(), context() (+33 more)

### Community 33 - "auth.ts"
Cohesion: 0.10
Nodes (44): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+36 more)

### Community 34 - "VinylPlayer.tsx"
Cohesion: 0.10
Nodes (43): PlayerDots(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), VectorOp (+35 more)

### Community 35 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 36 - "ref_react"
Cohesion: 0.08
Nodes (27): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+19 more)

### Community 37 - "SearchDiscover.tsx"
Cohesion: 0.08
Nodes (37): readCovers(), Browse(), Discover, Item, loadTaste(), MoreSongs(), NoSongs(), opened (+29 more)

### Community 38 - "Flow.tsx"
Cohesion: 0.13
Nodes (40): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+32 more)

### Community 39 - "ytmusic"
Cohesion: 0.09
Nodes (37): getTopArtists(), isSaved(), setSaved(), useDbVersion(), artistRefKey(), charts(), explore(), findArtist() (+29 more)

### Community 40 - "SupportScreen.tsx"
Cohesion: 0.08
Nodes (36): Bill, BILLS, build(), Donation, fetchFunding(), Funding, Goals, goals() (+28 more)

### Community 41 - "currentAccount"
Cohesion: 0.12
Nodes (37): currentAccount(), copyIntoApp(), rebaseAppFile(), checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone() (+29 more)

### Community 42 - "hapticTick"
Cohesion: 0.08
Nodes (31): DeckLook, Marks, Piece, Scale(), clean(), drop(), live(), nudge() (+23 more)

### Community 43 - "WrapPill.tsx"
Cohesion: 0.07
Nodes (36): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+28 more)

### Community 44 - "ThemeProvider.tsx"
Cohesion: 0.09
Nodes (38): hits, setAutoLensHandler(), setAutoLensState(), migrateMaterial(), isAccentId(), popSystemTheme(), setPopMode(), isSkin() (+30 more)

### Community 45 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (28): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+20 more)

### Community 46 - "QrSheet.tsx"
Cohesion: 0.11
Nodes (26): CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles, Sheet() (+18 more)

### Community 47 - "downloads.ts"
Cohesion: 0.10
Nodes (36): quick(), getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey() (+28 more)

### Community 48 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 49 - "perfFlags.ts"
Cohesion: 0.08
Nodes (30): DOCK_SPRING, dockCollapse, target, BenchState, clearBench(), lostFrames, runBench(), sleep() (+22 more)

### Community 50 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 51 - "ActionSheet.tsx"
Cohesion: 0.07
Nodes (23): ActionSheetProvider(), goArtist(), headerOf(), renderHead(), Confirm, Content, CustomBody, ExtraAction (+15 more)

### Community 52 - "coverTint.ts"
Cohesion: 0.10
Nodes (28): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+20 more)

### Community 53 - "useScreenSize"
Cohesion: 0.11
Nodes (21): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+13 more)

### Community 54 - "rooms.ts"
Cohesion: 0.15
Nodes (31): send(), Active, activeSubs, createRoom(), endLive(), entries, Entry, entry() (+23 more)

### Community 55 - "cacheGet"
Cohesion: 0.14
Nodes (29): prefetchThumbs(), CHECKED(), HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor() (+21 more)

### Community 56 - "DeckSheet.tsx"
Cohesion: 0.09
Nodes (28): Depth(), FADE, LabelStyle, SLEEP, SPEED, styles, VOICE, ScaleSpec (+20 more)

### Community 57 - "Globe.tsx"
Cohesion: 0.12
Nodes (16): fx(), Globe, Props, RECTS, GlobeTexture, hsl(), hueOf(), TEX_SCALE (+8 more)

### Community 58 - "MyCollectionScreen.tsx"
Cohesion: 0.14
Nodes (26): collectionBridge, addToCollection(), buildPlaces(), CAPACITY, collectionCount(), collectionHas(), CollectionList, CollectionSong (+18 more)

### Community 59 - "Ambient.tsx"
Cohesion: 0.09
Nodes (27): AURORA_BANDS, clockBase, PETAL_COLORS, RunningContext, sharedClock, Sheet, sheetCache, SHOWER_LEVELS (+19 more)

### Community 60 - "LookArt.tsx"
Cohesion: 0.09
Nodes (21): CodeArt(), HomeArt, LINE, paint(), SCENES, StyleArt(), box(), cleanLayout() (+13 more)

### Community 61 - "usePlayerPick"
Cohesion: 0.13
Nodes (23): MiniLine(), partAt(), LeftSong(), TapePage(), Action, useSongMenu(), usePlayerPick(), useProgress() (+15 more)

### Community 62 - "ZyxDock.tsx"
Cohesion: 0.10
Nodes (25): SNAP, SQUISH, styles, Tab, BackdropBlur(), contentInsets(), LABELS, hasLiquidGlass (+17 more)

### Community 63 - "PlayerTransition.tsx"
Cohesion: 0.09
Nodes (23): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), HeavyContext, LIGHT_OPEN, useHeavyReady() (+15 more)

### Community 64 - "MomentsSection.tsx"
Cohesion: 0.11
Nodes (25): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+17 more)

### Community 65 - "Reorderable.tsx"
Cohesion: 0.11
Nodes (22): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+14 more)

### Community 66 - "Nav.tsx"
Cohesion: 0.08
Nodes (21): Cam, cam(), QrScannerHost(), Scanner(), add(), btn(), onCode(), styles (+13 more)

### Community 67 - "vibrate.ts"
Cohesion: 0.09
Nodes (25): create(), toggle(), pick(), longPress(), open(), apply(), impactAsync(), ImpactFeedbackStyle (+17 more)

### Community 68 - "Popup.tsx"
Cohesion: 0.09
Nodes (23): InputBody(), ToggleRow(), Btn, clear(), middle(), PATCH, Piece(), PopCovers() (+15 more)

### Community 69 - "RoomScreen.tsx"
Cohesion: 0.11
Nodes (24): landDockStrip(), hostControl(), onReaction(), RoomMember, playClock, CoverRing(), ENDS, FloatingEmoji() (+16 more)

### Community 70 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 71 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (25): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsProps (+17 more)

### Community 72 - "AvatarFrame.tsx"
Cohesion: 0.13
Nodes (24): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+16 more)

### Community 73 - "components/layout.ts"
Cohesion: 0.13
Nodes (22): DropPreview(), clamp(), computeLayout(), DOCK_THICKNESS, dockRect(), dockSize(), edgeVertical(), FULL_LENGTH (+14 more)

### Community 74 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 75 - "AppleDock.tsx"
Cohesion: 0.12
Nodes (18): AM, amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI() (+10 more)

### Community 76 - "MuseumScreen.tsx"
Cohesion: 0.15
Nodes (22): CardDeck(), Deck(), goTo(), settle(), DeckItem, mod(), SPRING, styles (+14 more)

### Community 77 - "applog.ts"
Cohesion: 0.15
Nodes (22): activeAt, bgStats, blackBox(), chunkKey(), clearLog(), crumbs, flushLog(), getDayLines() (+14 more)

### Community 78 - "beachFlat.ts"
Cohesion: 0.12
Nodes (18): BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes(), Map (+10 more)

### Community 79 - "Room.tsx"
Cohesion: 0.18
Nodes (21): AG, APath, back(), floor(), isHex(), Mic, mix(), n1() (+13 more)

### Community 80 - "FloatingDock.tsx"
Cohesion: 0.14
Nodes (17): DockIcon(), FloatingDock(), Origin, PlayerItem(), styles, withAlpha(), DOCK_GAP, DOCK_PADDING (+9 more)

### Community 81 - "ToonSnow.tsx"
Cohesion: 0.19
Nodes (17): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+9 more)

### Community 82 - "ThemeStudioScreen"
Cohesion: 0.13
Nodes (13): beforeGlass(), deleteAppFile(), Accents(), CartoonPane(), GlassPane(), Label(), ThemeStudioScreen(), use() (+5 more)

### Community 83 - "LogScreen.tsx"
Cohesion: 0.11
Nodes (18): DayMeta, KEEP_DAYS, LogTag, isStableBuild(), ALL_ON, Flags, flags, resetVinylFlags() (+10 more)

### Community 84 - "GenreScreen.tsx"
Cohesion: 0.16
Nodes (17): play(), StretchyBg(), styles, useStretchScroll(), checkNetwork(), isOnline(), listeners, PROBES (+9 more)

### Community 85 - "HomeMini.tsx"
Cohesion: 0.15
Nodes (15): Covers, EditHome(), H, HomeResetButton(), Look, Mini, Pic(), Row() (+7 more)

### Community 86 - "ReactButton.tsx"
Cohesion: 0.19
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 87 - "LogScreen"
Cohesion: 0.16
Nodes (16): dayOf(), markCrash(), p2(), useLog(), copyDay(), Badges(), LogCalendar(), LogDayList() (+8 more)

### Community 88 - "getBrowseSession"
Cohesion: 0.17
Nodes (20): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getCollection(), getExploreShelves() (+12 more)

### Community 89 - "LeafCanvas"
Cohesion: 0.28
Nodes (20): AmbientEffect(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), getStarSprites(), Layer(), LeafCanvas(), MeteorShower() (+12 more)

### Community 90 - "app-update.test.js"
Cohesion: 0.12
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 91 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 92 - "CardFrame.tsx"
Cohesion: 0.19
Nodes (17): SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+9 more)

### Community 93 - "songInMemory"
Cohesion: 0.13
Nodes (12): bufferSource(), lib(), songInMemory(), streamSource(), voiceSource(), apply(), cents(), Heard (+4 more)

### Community 94 - "social.ts"
Cohesion: 0.24
Nodes (16): post(), AttachKind, Attachment, Author, createPost(), deletePost(), isServerId(), key() (+8 more)

### Community 95 - "sleepTimer.ts"
Cohesion: 0.24
Nodes (16): liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer(), emit(), getSleepTimer(), setFade(), setSleepTimer() (+8 more)

### Community 96 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 97 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 98 - "appGate.ts"
Cohesion: 0.16
Nodes (15): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, OPEN (+7 more)

### Community 99 - "deviceReport.ts"
Cohesion: 0.25
Nodes (15): listLogDays(), scrubLog(), crashReportsOn(), DayHealth, installDeviceReport(), reportDevice(), sb(), summariseDay() (+7 more)

### Community 100 - "images.ts"
Cohesion: 0.23
Nodes (13): sheet(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), apply(), held (+5 more)

### Community 101 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 102 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 103 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 104 - "AppUpdater.tsx"
Cohesion: 0.16
Nodes (9): AppUpdater(), musicBusy(), stopMusic(), read(), AFFECTED, installedNativeVersion(), UpdateNotice(), useVersionText() (+1 more)

### Community 105 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 106 - "MiniPlayer.tsx"
Cohesion: 0.17
Nodes (11): ArtSlab(), MaskedView, MP_THICKNESS, useFrame(), clampV(), MiniPlayer(), pressIn(), styles (+3 more)

### Community 107 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 108 - "touchWatch.ts"
Cohesion: 0.17
Nodes (14): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+6 more)

### Community 109 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (7): Ask, GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles

### Community 110 - "ref_fs"
Cohesion: 0.14
Nodes (9): fs, j, fs, j, n, fs, j, fs (+1 more)

### Community 111 - "Alex.tsx"
Cohesion: 0.24
Nodes (10): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+2 more)

### Community 112 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 113 - "useDraggable"
Cohesion: 0.23
Nodes (11): targetPosition(), anchorKey(), isOver(), targetKey(), useDraggable(), afterMerge(), cancel(), finish() (+3 more)

### Community 114 - "blackbox.ts"
Cohesion: 0.21
Nodes (13): fmtTime(), getLog(), LogLine, logToText(), pad(), blackBoxSnapshot(), DAILY, lastSent (+5 more)

### Community 115 - "keptCollections.ts"
Cohesion: 0.24
Nodes (13): isDownloaded(), fillKept(), getKept(), ids, keep(), KeptCollection, keptHasDownloads(), KeptKind (+5 more)

### Community 116 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 117 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 118 - "DockIcons.tsx"
Cohesion: 0.21
Nodes (9): DockGlyph(), FALLBACK, ICONS, Id, LiveGlyph(), ICONS, TabIcon(), DockTab() (+1 more)

### Community 119 - "HomeBento.tsx"
Cohesion: 0.29
Nodes (11): HOME_TAB_ORDER, HomeTabId, styles, TabIcon(), TABS, Icon(), FeedIcon(), ForYouIcon() (+3 more)

### Community 120 - "coverGradient.ts"
Cohesion: 0.28
Nodes (11): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), gradientOf(), palette() (+3 more)

### Community 121 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 122 - "code-scene.test.js"
Cohesion: 0.17
Nodes (8): assert, fs, mod, path, shaders, src, test, ts

### Community 123 - "code-player.test.js"
Cohesion: 0.17
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 124 - "import-missing.test.js"
Cohesion: 0.18
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 125 - "AlexFlat.tsx"
Cohesion: 0.24
Nodes (8): Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze()

### Community 126 - "song-order.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, list, mod, path, src, test, ts

### Community 127 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 128 - "lyrics.ts"
Cohesion: 0.27
Nodes (9): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, Lyrics, parseLrc() (+1 more)

### Community 129 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 130 - "look.ts"
Cohesion: 0.36
Nodes (4): bar(), deckLook(), hsl(), hueOf()

### Community 131 - "ZyxDock"
Cohesion: 0.24
Nodes (6): ZyxDock(), goSearch(), onBubbleHold(), onBubblePress(), openPlayer(), squish()

### Community 132 - "walk"
Cohesion: 0.24
Nodes (8): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), rawShelves(), walk(), txt()

### Community 133 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 134 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 135 - "RoomSync.tsx"
Cohesion: 0.42
Nodes (8): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), roomPlaylistTracks(), setRoomPlayerBridge(), useRoom()

### Community 136 - "notifications.ts"
Cohesion: 0.31
Nodes (7): fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb(), subs

### Community 137 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 138 - "readPosts.ts"
Cohesion: 0.43
Nodes (7): comment(), openPost(), isPostRead(), load(), markPostRead(), subs, usePostRead()

### Community 139 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 140 - "sceneOf"
Cohesion: 0.39
Nodes (7): css(), lum(), sceneOf(), at(), tame(), toHsl(), toRgb()

### Community 141 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 142 - "android-release-tuning.js"
Cohesion: 0.29
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 144 - "alexEyes.ts"
Cohesion: 0.33
Nodes (5): Ctx, AlexReaction, AlexReactionEvent, alexScroll, subs

### Community 145 - "searchMusic"
Cohesion: 0.43
Nodes (6): allButOne(), collect(), searchFiltered(), searchMusic(), searchOnce(), topCard()

### Community 147 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 148 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 149 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 151 - "currentAppIcon"
Cohesion: 0.33
Nodes (6): useIconNow(), applyOnLeave(), currentAppIcon(), nativeIcon(), parseWordIcon(), setAppIcon()

### Community 155 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 156 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 158 - "setAlexLook"
Cohesion: 0.67
Nodes (3): setAlexLook(), pick(), rename()

## Knowledge Gaps
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `useTheme()` connect `Text` to `T.tsx`, `LoopPost.tsx`, `HaloPlayer.tsx`, `LibraryScreen.tsx`, `AccountDrawer.tsx`, `HomeScreen.tsx`, `useT`, `kit.tsx`, `skin.ts`, `WrapScreen.tsx`, `RoomsPanel.tsx`, `ThemeStudioScreen.tsx`, `db.ts`, `NowPlayingScreen.tsx`, `useContentInsets`, `SwipeBack.tsx`, `UpdatePopup.tsx`, `CollectionScreen.tsx`, `SettingsScreen.tsx`, `pages.tsx`, `ref_react_native`, `PlayerProvider.tsx`, `SearchDiscover.tsx`, `Flow.tsx`, `ytmusic`, `SupportScreen.tsx`, `ThemeProvider.tsx`, `QrSheet.tsx`, `ActionSheet.tsx`, `useScreenSize`, `DeckSheet.tsx`, `MyCollectionScreen.tsx`, `Ambient.tsx`, `usePlayerPick`, `ZyxDock.tsx`, `PlayerTransition.tsx`, `MomentsSection.tsx`, `Reorderable.tsx`, `Nav.tsx`, `Popup.tsx`, `RoomScreen.tsx`, `components/layout.ts`, `AppleDock.tsx`, `MuseumScreen.tsx`, `FloatingDock.tsx`, `ToonSnow.tsx`, `ThemeStudioScreen`, `LogScreen.tsx`, `GenreScreen.tsx`, `HomeMini.tsx`, `LogScreen`, `LeafCanvas`, `TicketPost.tsx`, `MiniPlayer.tsx`, `GlassWarning.tsx`, `useDraggable`, `HomeBento.tsx`, `AppIconScreen.tsx`, `ZyxDock`, `AppIconScreen`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Should `T.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.03585473051121906 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `T.tsx`, `LoopPost.tsx`, `HaloPlayer.tsx`, `LibraryScreen.tsx`, `AccountDrawer.tsx`, `HomeScreen.tsx`, `useT`, `kit.tsx`, `skin.ts`, `RoomsPanel.tsx`, `ThemeStudioScreen.tsx`, `db.ts`, `NowPlayingScreen.tsx`, `useContentInsets`, `FireplacePlayer.tsx`, `log`, `UpdatePopup.tsx`, `CollectionScreen.tsx`, `SettingsScreen.tsx`, `pages.tsx`, `auth.ts`, `VinylPlayer.tsx`, `SearchDiscover.tsx`, `Flow.tsx`, `SupportScreen.tsx`, `hapticTick`, `WrapPill.tsx`, `QrSheet.tsx`, `perfFlags.ts`, `ActionSheet.tsx`, `DeckSheet.tsx`, `MyCollectionScreen.tsx`, `usePlayerPick`, `ZyxDock.tsx`, `MomentsSection.tsx`, `Nav.tsx`, `Popup.tsx`, `RoomScreen.tsx`, `LyricsView.tsx`, `AppleDock.tsx`, `MuseumScreen.tsx`, `FloatingDock.tsx`, `ThemeStudioScreen`, `LogScreen.tsx`, `GenreScreen.tsx`, `HomeMini.tsx`, `ReactButton.tsx`, `LogScreen`, `sleepTimer.ts`, `SpaceLyrics.tsx`, `TicketPost.tsx`, `GlassWarning.tsx`, `blackbox.ts`, `DockIcons.tsx`, `HomeBento.tsx`, `AppIconScreen.tsx`, `ZyxDock`, `AppIconScreen`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `LoopPost.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.04838095238095238 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `T.tsx`, `LoopPost.tsx`, `AccountDrawer.tsx`, `HomeScreen.tsx`, `useT`, `kit.tsx`, `WrapScreen.tsx`, `RoomsPanel.tsx`, `fxEngine.ts`, `CodeStage.tsx`, `NowPlayingScreen.tsx`, `useContentInsets`, `appIcons.ts`, `FireplacePlayer.tsx`, `SwipeBack.tsx`, `UpdatePopup.tsx`, `ref_react_native`, `kvSet`, `importJob.ts`, `PlayerProvider.tsx`, `flog`, `auth.ts`, `VinylPlayer.tsx`, `ref_react`, `SearchDiscover.tsx`, `SupportScreen.tsx`, `currentAccount`, `ThemeProvider.tsx`, `audioPlayer.ts`, `QrSheet.tsx`, `downloads.ts`, `perfFlags.ts`, `ActionSheet.tsx`, `coverTint.ts`, `rooms.ts`, `cacheGet`, `DeckSheet.tsx`, `LookArt.tsx`, `MomentsSection.tsx`, `vibrate.ts`, `ytmusic.ts`, `MuseumScreen.tsx`, `applog.ts`, `FloatingDock.tsx`, `LogScreen.tsx`, `GenreScreen.tsx`, `getBrowseSession`, `appGate.ts`, `deviceReport.ts`, `FileCache`, `AppUpdater.tsx`, `touchWatch.ts`, `GlassWarning.tsx`, `liquidEpoch.ts`, `useDraggable`, `keptCollections.ts`, `coverGradient.ts`, `zing.ts`, `ref_react_native_async_storage_async_storage`, `RoomSync.tsx`, `notifications.ts`, `searchMusic`, `currentAppIcon`?**
  _High betweenness centrality (0.058) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.0472307169554876 - nodes in this community are weakly interconnected._
- **Should `HaloPlayer.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05352968676951847 - nodes in this community are weakly interconnected._