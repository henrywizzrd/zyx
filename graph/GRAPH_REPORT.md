# Graph Report - code  (2026-12-25)

## Corpus Check
- 369 files · ~488,810 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4741 nodes · 17239 edges · 163 communities (147 shown, 16 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 127 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- useT
- HomeScreen.tsx
- RoomScreen.tsx
- appIcons.ts
- db.ts
- NowPlayingScreen.tsx
- Text
- SearchScreen.tsx
- CollectionScreen.tsx
- HaloPlayer.tsx
- ytmusic.ts
- WrapScreen.tsx
- Glass.tsx
- SmartImage
- CodePlayer.tsx
- UpdatePopup.tsx
- fxEngine.ts
- importJob.ts
- ytmusic
- alex.ts
- FireplacePlayer.tsx
- useTheme
- ThemeStudioScreen.tsx
- VinylPlayer.tsx
- PlayerProvider.tsx
- LibraryScreen.tsx
- pop.ts
- log
- audio
- QrSheet.tsx
- 015_music_rooms.sql
- LogScreen.tsx
- kit.tsx
- ThemeProvider.tsx
- SettingsScreen.tsx
- frames.ts
- EditProfileScreen.tsx
- BeachPlayer.tsx
- AdminScreen.tsx
- audioPlayer.ts
- AlexMessage.tsx
- ZyxDock.tsx
- pages.tsx
- ref_react_native_reanimated
- MyCollectionScreen.tsx
- public.profiles
- DeckSheet.tsx
- skin.ts
- WrapPill.tsx
- profile.ts
- AccountDrawer.tsx
- applog.ts
- rooms.ts
- community.ts
- ActionSheet.tsx
- AppleDock.tsx
- kvGet
- perfFlags.ts
- spotifyImport.ts
- auth.ts
- PlayerTransition.tsx
- player-cache.mjs
- QueueSheet.tsx
- blurLevel.ts
- Globe.tsx
- GenreScreen.tsx
- coverTint.ts
- Ambient.tsx
- components/layout.ts
- LyricsView.tsx
- LookArt.tsx
- Flow.tsx
- types.ts
- useDraggable.ts
- deviceReport.ts
- ref_react_native_worklets
- EffectOverlay.tsx
- Cassette.tsx
- HomeBento.tsx
- Alex.tsx
- CardFrame.tsx
- PostCard.tsx
- currentAccount
- lyrics.ts
- LibraryView.tsx
- AvatarFrame.tsx
- Room.tsx
- sleepTimer.ts
- ReactButton.tsx
- app-update.test.js
- trending-sync/index.ts
- TopCluster.tsx
- Popup.tsx
- TicketPost.tsx
- ref_shopify_react_native_skia
- backup.ts
- LoopPost.tsx
- SpaceLyrics.tsx
- lab-publish.js
- useScreenSize
- kvSet
- AuthScreen
- images.ts
- GenresStep.tsx
- GlassLayer.tsx
- public.note_player_wanted
- GlassWarning.tsx
- appGate.ts
- AlexFlat.tsx
- Sea.tsx
- presence.ts
- impactAsync
- touchWatch.ts
- ref_fs
- 001_init.sql
- 020_notifications.sql
- LabStamp.tsx
- import-missing.test.js
- code-player.test.js
- MiniPlayer.tsx
- liquidEpoch.ts
- shareLink.ts
- InsideStep.tsx
- public
- ThemeTransition.tsx
- CommentsPopup.tsx
- CoverCropper.tsx
- SupportScreen
- android-signing.js
- Lens.tsx
- RoomSync.tsx
- leaves.ts
- smokeTones.ts
- fonts.ts
- FloatingDock
- android-release-tuning.js
- Ctx
- sharedSync.ts
- VinylProps
- scenes.ts
- snowflakes.ts
- public.post_rows
- lab-prune.js
- GlobeHandle
- grayCover.ts
- selectionAsync
- Bridge
- SmokeSky
- LayerCtx
- Props
- Props
- 007_trending.sql
- 014_donations.sql
- squish
- squish
- setAlexLook
- lazyScreen.tsx
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 395 edges
2. `useTheme()` - 328 edges
3. `Tap()` - 285 edges
4. `useT()` - 265 edges
5. `log()` - 183 edges
6. `SmartImage()` - 119 edges
7. `kvSet()` - 110 edges
8. `kvGet()` - 104 edges
9. `useNav()` - 95 edges
10. `usePlayerPick()` - 94 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `openLibMore()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/screens/LibraryScreen.tsx → src/components/QrSheet.tsx
- `set()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/Slider.tsx → src/components/haptics.ts
- `put()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/deck/pages.tsx → src/components/haptics.ts
- `clear()` --indirect_call--> `clearLog()`  [INFERRED]
  src/screens/LogScreen.tsx → src/data/applog.ts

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

## Communities (163 total, 16 thin omitted)

### Community 0 - "useT"
Cohesion: 0.05
Nodes (82): AppGateLock(), styles, Airplay, airplay(), OutputChip(), Route, FollowRow, Person (+74 more)

### Community 1 - "HomeScreen.tsx"
Cohesion: 0.04
Nodes (90): BUBBLE_MIN, setDockCollapsed(), useDockCollapse(), feedKey(), rankPage(), score(), useFeed(), HOME_TAB_ORDER (+82 more)

### Community 2 - "RoomScreen.tsx"
Cohesion: 0.05
Nodes (81): useActionSheet(), CreateRoomPopup(), label(), myPlaylists(), squareRadius(), alpha(), Avatar(), AVATAR_COLORS (+73 more)

### Community 3 - "appIcons.ts"
Cohesion: 0.03
Nodes (33): LookCard(), styles, ThemeT, useIconNow(), APP_ICONS, AppIcon, appIconPending(), appIconsAvailable() (+25 more)

### Community 4 - "db.ts"
Cohesion: 0.05
Nodes (84): popupFill(), myTracks(), albumItems(), CARD_IN, Item, pickRoomFile(), pickRoomPhoto(), playlistItems() (+76 more)

### Community 5 - "NowPlayingScreen.tsx"
Cohesion: 0.05
Nodes (68): useSheetOpen(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce() (+60 more)

### Community 6 - "Text"
Cohesion: 0.05
Nodes (70): InlineComments(), like(), row(), FollowerStack(), styles, one(), AttachPicker(), row() (+62 more)

### Community 7 - "SearchScreen.tsx"
Cohesion: 0.05
Nodes (66): CookieAvatar(), cookiePath(), useFrame(), useSearchLayout(), Browse(), Discover, MoreSongs(), NoSongs() (+58 more)

### Community 9 - "CollectionScreen.tsx"
Cohesion: 0.05
Nodes (66): quick(), Quick(), FadeBottom(), MaskedView, DotMark(), RowDots(), Action, useSongMenu() (+58 more)

### Community 10 - "HaloPlayer.tsx"
Cohesion: 0.07
Nodes (64): openAudioMode(), LyricsView(), CloseZone(), usePlayerActive(), QueueSheet, useSoundSheet(), useLyrics(), useFxMode() (+56 more)

### Community 11 - "ytmusic.ts"
Cohesion: 0.06
Nodes (62): g, albumPlaylistId(), allButOne(), argb(), ArtistPage, artistsOf(), AudioInfo, browse() (+54 more)

### Community 12 - "WrapScreen.tsx"
Cohesion: 0.08
Nodes (69): artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf(), Cloud(), CloudLane() (+61 more)

### Community 13 - "Glass.tsx"
Cohesion: 0.06
Nodes (56): AG, AppleGlass(), useGlassBackdrop(), EDGE, GlassFill(), GlassInsideCtx, GlassNowCtx, hasIosDockGlass (+48 more)

### Community 14 - "SmartImage"
Cohesion: 0.07
Nodes (51): Cover(), SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles (+43 more)

### Community 15 - "CodePlayer.tsx"
Cohesion: 0.05
Nodes (53): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), picture() (+45 more)

### Community 16 - "UpdatePopup.tsx"
Cohesion: 0.08
Nodes (55): lookSkin(), showToast(), Ask, askInstaller(), Bar(), firstStep(), go(), Icon() (+47 more)

### Community 17 - "fxEngine.ts"
Cohesion: 0.04
Nodes (53): Api, Buf, bufferSource(), buildChain(), cacheDir(), Ctx, eq, EQ_Q (+45 more)

### Community 18 - "importJob.ts"
Cohesion: 0.05
Nodes (59): cancelImport(), clearImport(), ImportFrom, ImportStep, parseYouTubeList(), put(), startImport(), end() (+51 more)

### Community 19 - "ytmusic"
Cohesion: 0.06
Nodes (54): play(), Item, loadTaste(), showMore(), HeardItem, ListenStats, RecentItem, Taste (+46 more)

### Community 20 - "alex.ts"
Cohesion: 0.03
Nodes (15): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+7 more)

### Community 21 - "FireplacePlayer.tsx"
Cohesion: 0.05
Nodes (34): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+26 more)

### Community 22 - "useTheme"
Cohesion: 0.07
Nodes (46): Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), SPRING, styles (+38 more)

### Community 23 - "ThemeStudioScreen.tsx"
Cohesion: 0.06
Nodes (39): GLASS_MATERIALS, GLASS_TYPES, LensLook, lensPeak(), LensRim, Seg(), deleteAppFile(), CartoonPane() (+31 more)

### Community 24 - "VinylPlayer.tsx"
Cohesion: 0.08
Nodes (47): DOTS, PlayerDots(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder (+39 more)

### Community 25 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (44): bigThumb(), bgStats, getTaste(), PlayContext, setLastPlaySecs(), localUri(), makeT(), artistKey() (+36 more)

### Community 26 - "LibraryScreen.tsx"
Cohesion: 0.06
Nodes (45): TOON_GAP, ProfileTab, scanQr(), HeaderCircle(), dismissPublicSwitchNotice(), publicSwitchNotice(), ImageSlot, PickedImage (+37 more)

### Community 27 - "pop.ts"
Cohesion: 0.06
Nodes (37): dayFor(), FREE, GRADS, MomentId, MomentsSection(), OFFICE, saved(), Slot (+29 more)

### Community 28 - "log"
Cohesion: 0.08
Nodes (41): open(), release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick() (+33 more)

### Community 29 - "audio"
Cohesion: 0.13
Nodes (40): audio(), alone(), applyEq(), applyMode(), buildEq(), cancelDip(), catchUp(), chainKey() (+32 more)

### Community 30 - "QrSheet.tsx"
Cohesion: 0.09
Nodes (33): CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles, clock() (+25 more)

### Community 31 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 32 - "LogScreen.tsx"
Cohesion: 0.07
Nodes (39): fmtTime(), getLog(), KEEP_DAYS, LogLine, LogTag, logToText(), pad(), blackBoxSnapshot() (+31 more)

### Community 33 - "kit.tsx"
Cohesion: 0.10
Nodes (35): AboutStep(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles, InsideStep() (+27 more)

### Community 34 - "ThemeProvider.tsx"
Cohesion: 0.08
Nodes (40): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), isAccentId(), deviceTrendingRegion() (+32 more)

### Community 35 - "SettingsScreen.tsx"
Cohesion: 0.09
Nodes (36): GlassScroll(), EnterFrom, useRotateEnter(), ProfileHero(), SupportRow(), Chevron(), SplitPane(), apply() (+28 more)

### Community 36 - "frames.ts"
Cohesion: 0.05
Nodes (15): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, frameScale() (+7 more)

### Community 37 - "EditProfileScreen.tsx"
Cohesion: 0.11
Nodes (30): AlexBubble(), bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin(), Zzz() (+22 more)

### Community 38 - "BeachPlayer.tsx"
Cohesion: 0.09
Nodes (34): BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes(), Map (+26 more)

### Community 39 - "AdminScreen.tsx"
Cohesion: 0.10
Nodes (35): SearchArt, cleanLayout(), DEFAULT, getSearchLayout(), one(), sameLayout(), SEARCH_LAYOUTS, SEARCH_TABS (+27 more)

### Community 40 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (28): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+20 more)

### Community 41 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (35): Alex(), AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close() (+27 more)

### Community 42 - "ZyxDock.tsx"
Cohesion: 0.08
Nodes (29): AM, Cell(), AppleDockLand(), SNAP, SQUISH, styles, Tab, DockGlyph() (+21 more)

### Community 43 - "pages.tsx"
Cohesion: 0.09
Nodes (34): APath, at(), Band, Bands(), clock(), EqPage(), FadePage(), FOOT_H (+26 more)

### Community 44 - "ref_react_native_reanimated"
Cohesion: 0.09
Nodes (25): Marks, Piece, Scale(), clean(), drop(), live(), nudge(), styles (+17 more)

### Community 45 - "MyCollectionScreen.tsx"
Cohesion: 0.12
Nodes (29): hapticPress(), markBackupDirty(), addToCollection(), buildPlaces(), CAPACITY, collectionCount(), collectionHas(), CollectionList (+21 more)

### Community 46 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 47 - "DeckSheet.tsx"
Cohesion: 0.09
Nodes (31): DeckKey(), DeckSheet(), press(), show(), solo(), FADE, LabelStyle, SideButton() (+23 more)

### Community 48 - "skin.ts"
Cohesion: 0.07
Nodes (28): Covers, H, Look, Mini, Pic(), Row(), Spots, styles (+20 more)

### Community 49 - "WrapPill.tsx"
Cohesion: 0.08
Nodes (30): listeners, Stage, stage, subscribe(), useAmbientOff(), usePlayerUp(), GREY_DARK, GREY_LIGHT (+22 more)

### Community 50 - "profile.ts"
Cohesion: 0.15
Nodes (27): copyIntoApp(), rebaseAppFile(), CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile(), key() (+19 more)

### Community 51 - "AccountDrawer.tsx"
Cohesion: 0.11
Nodes (27): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+19 more)

### Community 52 - "applog.ts"
Cohesion: 0.14
Nodes (30): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), chunkKey(), clearLog(), crumbs (+22 more)

### Community 53 - "rooms.ts"
Cohesion: 0.14
Nodes (32): create(), send(), Active, activeSubs, createRoom(), endLive(), entries, entry() (+24 more)

### Community 54 - "community.ts"
Cohesion: 0.11
Nodes (32): load(), send(), add(), onCode(), addReply(), Comment, coverCache, fetchCommentTree() (+24 more)

### Community 55 - "ActionSheet.tsx"
Cohesion: 0.08
Nodes (22): ActionSheetProvider(), goArtist(), headerOf(), renderHead(), songActions(), Confirm, Content, CustomBody (+14 more)

### Community 56 - "AppleDock.tsx"
Cohesion: 0.09
Nodes (24): amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell() (+16 more)

### Community 57 - "kvGet"
Cohesion: 0.10
Nodes (30): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt(), now (+22 more)

### Community 58 - "perfFlags.ts"
Cohesion: 0.10
Nodes (26): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+18 more)

### Community 59 - "spotifyImport.ts"
Cohesion: 0.10
Nodes (30): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+22 more)

### Community 60 - "auth.ts"
Cohesion: 0.15
Nodes (28): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+20 more)

### Community 61 - "PlayerTransition.tsx"
Cohesion: 0.09
Nodes (24): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), HeavyContext, LIGHT_OPEN, useHeavyReady() (+16 more)

### Community 62 - "player-cache.mjs"
Cohesion: 0.10
Nodes (9): cache, dir, DirCache, require, t0, written, cacheLog(), FileCache (+1 more)

### Community 63 - "QueueSheet.tsx"
Cohesion: 0.11
Nodes (17): AudioModeHost(), closed(), DarkGlass(), setShown(), subs, useShown(), BlurView(), Modal() (+9 more)

### Community 64 - "blurLevel.ts"
Cohesion: 0.12
Nodes (25): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, countLiveBlur(), FRESH (+17 more)

### Community 65 - "Globe.tsx"
Cohesion: 0.14
Nodes (16): fx(), Globe, Props, RECTS, GlobeTexture, hsl(), hueOf(), TEX_SCALE (+8 more)

### Community 66 - "GenreScreen.tsx"
Cohesion: 0.13
Nodes (23): prefetchThumbs(), StretchyBg(), styles, useStretchScroll(), checkNetwork(), isOnline(), listeners, PROBES (+15 more)

### Community 67 - "coverTint.ts"
Cohesion: 0.12
Nodes (24): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+16 more)

### Community 68 - "Ambient.tsx"
Cohesion: 0.09
Nodes (25): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+17 more)

### Community 69 - "components/layout.ts"
Cohesion: 0.13
Nodes (23): DropPreview(), clamp(), computeLayout(), DOCK_THICKNESS, dockRect(), dockSize(), edgeVertical(), FULL_LENGTH (+15 more)

### Community 70 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (26): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsProps (+18 more)

### Community 71 - "LookArt.tsx"
Cohesion: 0.14
Nodes (18): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+10 more)

### Community 72 - "Flow.tsx"
Cohesion: 0.18
Nodes (24): AlexPixel, AGE_GROUPS, AgeGroup, Occupation, OCCUPATIONS, field(), mainButton(), AboutFlow() (+16 more)

### Community 73 - "types.ts"
Cohesion: 0.14
Nodes (23): GlassMaterial, LensMaterial, AccentId, defaultTheme, PopSettings, AMBIENT_PRESETS, AmbientPresetId, PRESET_ORDER (+15 more)

### Community 74 - "useDraggable.ts"
Cohesion: 0.12
Nodes (22): DOCK_GAP, DOCK_PADDING, dockCell(), targetPosition(), anchorKey(), DOCK_RESIZE, GLIDE, isOver() (+14 more)

### Community 75 - "deviceReport.ts"
Cohesion: 0.16
Nodes (19): read(), DayMeta, crashReportsOn(), setCrashReports(), subs, useCrashReports(), DayHealth, installDeviceReport() (+11 more)

### Community 76 - "ref_react_native_worklets"
Cohesion: 0.13
Nodes (20): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+12 more)

### Community 77 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 78 - "Cassette.tsx"
Cohesion: 0.13
Nodes (17): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+9 more)

### Community 79 - "HomeBento.tsx"
Cohesion: 0.16
Nodes (18): HomeBento, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+10 more)

### Community 80 - "Alex.tsx"
Cohesion: 0.15
Nodes (16): AlexChoice(), AlexLive(), EYES_FX, HOLD, Ctx, alexGlow(), alexLayers(), AlexLook (+8 more)

### Community 81 - "CardFrame.tsx"
Cohesion: 0.16
Nodes (20): FrameSwings(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+12 more)

### Community 82 - "PostCard.tsx"
Cohesion: 0.18
Nodes (19): AttachmentCard(), AttachThumb(), PostCard(), comment(), like(), openPost(), repost(), soon() (+11 more)

### Community 83 - "currentAccount"
Cohesion: 0.20
Nodes (20): post(), currentAccount(), userLink(), AttachKind, Author, createPost(), deletePost(), isServerId() (+12 more)

### Community 84 - "lyrics.ts"
Cohesion: 0.17
Nodes (17): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+9 more)

### Community 85 - "LibraryView.tsx"
Cohesion: 0.13
Nodes (19): renderBody(), InputBody(), ToggleRow(), WordsRow(), Piece(), PopSwitch(), PopWords(), Box (+11 more)

### Community 86 - "AvatarFrame.tsx"
Cohesion: 0.16
Nodes (20): AvatarFrameDrawn(), Butterfly(), FrameFx(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal(), place() (+12 more)

### Community 87 - "Room.tsx"
Cohesion: 0.19
Nodes (20): AG, APath, back(), floor(), isHex(), Mic, mix(), n1() (+12 more)

### Community 88 - "sleepTimer.ts"
Cohesion: 0.21
Nodes (17): ExtraAction, liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer(), emit(), getSleepTimer(), setFade() (+9 more)

### Community 89 - "ReactButton.tsx"
Cohesion: 0.19
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 90 - "app-update.test.js"
Cohesion: 0.12
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 91 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 92 - "TopCluster.tsx"
Cohesion: 0.16
Nodes (16): openAccountDrawer(), CLUSTER_H, CLUSTER_W, styles, TopCluster(), useAccountMenu(), fetchNotifications(), markAllRead() (+8 more)

### Community 93 - "Popup.tsx"
Cohesion: 0.16
Nodes (16): Btn, clear(), middle(), PATCH, PopCovers(), PopHero(), PopLook, PopRow() (+8 more)

### Community 94 - "TicketPost.tsx"
Cohesion: 0.15
Nodes (15): ActionBox(), Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg() (+7 more)

### Community 95 - "ref_shopify_react_native_skia"
Cohesion: 0.22
Nodes (12): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, SMOKE_SKSL (+4 more)

### Community 96 - "backup.ts"
Cohesion: 0.23
Nodes (17): manifest(), CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markNow(), quietFor() (+9 more)

### Community 97 - "LoopPost.tsx"
Cohesion: 0.16
Nodes (15): InlineHandle, BoldIcon(), BURST_IN, COUNT_IN, LoopPost, MaskView, notchPath(), PLANE_D (+7 more)

### Community 98 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 99 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 100 - "useScreenSize"
Cohesion: 0.42
Nodes (17): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+9 more)

### Community 101 - "kvSet"
Cohesion: 0.28
Nodes (15): About, getAbout(), pullAbout(), pushAbout(), saveAbout(), sb(), useAboutDone(), syncSession() (+7 more)

### Community 102 - "AuthScreen"
Cohesion: 0.23
Nodes (17): cleanUsername(), resetStart(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), forgot() (+9 more)

### Community 103 - "images.ts"
Cohesion: 0.23
Nodes (13): sheet(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), apply(), held (+5 more)

### Community 104 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 105 - "GlassLayer.tsx"
Cohesion: 0.20
Nodes (14): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+6 more)

### Community 106 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 107 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (8): Ask, beforeGlass(), GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles

### Community 108 - "appGate.ts"
Cohesion: 0.21
Nodes (14): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, loadSavedGate() (+6 more)

### Community 109 - "AlexFlat.tsx"
Cohesion: 0.19
Nodes (9): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze(), TabFadeCtx (+1 more)

### Community 110 - "Sea.tsx"
Cohesion: 0.20
Nodes (14): Depth(), Bubble(), BUBBLES, crest(), Sea, Swell, Swelling, SWELLS (+6 more)

### Community 111 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 112 - "impactAsync"
Cohesion: 0.16
Nodes (15): longPress(), toggle(), follow(), open(), impactAsync(), notificationAsync(), run(), setRoomCover() (+7 more)

### Community 113 - "touchWatch.ts"
Cohesion: 0.17
Nodes (14): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+6 more)

### Community 114 - "ref_fs"
Cohesion: 0.14
Nodes (9): fs, j, fs, j, n, fs, j, fs (+1 more)

### Community 115 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 116 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 117 - "LabStamp.tsx"
Cohesion: 0.18
Nodes (10): Stamp, STAMP, styles, two(), when(), APP_VERSION, appId, oauthRedirect() (+2 more)

### Community 118 - "import-missing.test.js"
Cohesion: 0.17
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 119 - "code-player.test.js"
Cohesion: 0.15
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 120 - "MiniPlayer.tsx"
Cohesion: 0.19
Nodes (9): ArtSlab(), MaskedView, MP_THICKNESS, clampV(), MiniPlayer(), pressIn(), styles, playerOrigin (+1 more)

### Community 121 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 122 - "shareLink.ts"
Cohesion: 0.28
Nodes (12): useOpenAttachment(), findSharedPlaylist(), getPlaylist(), setPlaylistPublic(), linkForMyPlaylist(), pageForLink(), sharedLink(), ytLink() (+4 more)

### Community 123 - "InsideStep.tsx"
Cohesion: 0.22
Nodes (12): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+4 more)

### Community 124 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 125 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 126 - "CommentsPopup.tsx"
Cohesion: 0.26
Nodes (10): CommentsPopup(), load(), remove(), send(), styles, addComment(), deleteComment(), fetchComments() (+2 more)

### Community 127 - "CoverCropper.tsx"
Cohesion: 0.20
Nodes (8): clamp(), CoverCropper(), band(), done(), draw(), CropRect, SPRING, styles

### Community 128 - "SupportScreen"
Cohesion: 0.22
Nodes (7): ToonBadge(), plain(), SupportScreen(), skin(), statementHint(), wayTile(), usd()

### Community 129 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 130 - "Lens.tsx"
Cohesion: 0.33
Nodes (7): useGlassLayer(), getEffect(), Lens(), LENS_PEAK, lensAvailable(), PEAK, useGlassScroll()

### Community 131 - "RoomSync.tsx"
Cohesion: 0.42
Nodes (8): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), roomPlaylistTracks(), setRoomPlayerBridge(), useRoom()

### Community 132 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 133 - "smokeTones.ts"
Cohesion: 0.31
Nodes (8): hex(), hexToRgb01(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), smokeUniformColors(), to255()

### Community 134 - "fonts.ts"
Cohesion: 0.25
Nodes (6): DISPLAY_FONT, epochSubs, fontsLoaded(), NO_FONT, POP_FONT, waiting

### Community 135 - "FloatingDock"
Cohesion: 0.25
Nodes (5): DockIcon(), FloatingDock(), PlayerItem(), withAlpha(), TabIcon()

### Community 136 - "android-release-tuning.js"
Cohesion: 0.29
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 138 - "sharedSync.ts"
Cohesion: 0.57
Nodes (6): COVERS(), coverUrl(), HASHES(), hashOf(), sb(), syncSharedPlaylists()

### Community 140 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 141 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 142 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 143 - "lab-prune.js"
Cohesion: 0.33
Nodes (3): { createClient }, db, fs

### Community 145 - "grayCover.ts"
Cohesion: 0.40
Nodes (5): cache, draw(), GREY, ROW, useGrayCover()

### Community 146 - "selectionAsync"
Cohesion: 0.40
Nodes (5): toggle(), pick(), selectionAsync(), toggle(), go()

### Community 148 - "SmokeSky"
Cohesion: 0.60
Nodes (5): SmokeSky(), StarrySky(), SvgScene(), ThemeScene(), Canvas

### Community 152 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 153 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 156 - "setAlexLook"
Cohesion: 0.67
Nodes (3): setAlexLook(), pick(), rename()

## Knowledge Gaps
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `log()` connect `log` to `useT`, `HomeScreen.tsx`, `RoomScreen.tsx`, `appIcons.ts`, `NowPlayingScreen.tsx`, `Text`, `SearchScreen.tsx`, `CollectionScreen.tsx`, `ytmusic.ts`, `WrapScreen.tsx`, `Glass.tsx`, `CodePlayer.tsx`, `UpdatePopup.tsx`, `fxEngine.ts`, `importJob.ts`, `ytmusic`, `FireplacePlayer.tsx`, `useTheme`, `VinylPlayer.tsx`, `PlayerProvider.tsx`, `pop.ts`, `audio`, `QrSheet.tsx`, `LogScreen.tsx`, `kit.tsx`, `ThemeProvider.tsx`, `EditProfileScreen.tsx`, `AdminScreen.tsx`, `audioPlayer.ts`, `AlexMessage.tsx`, `DeckSheet.tsx`, `WrapPill.tsx`, `applog.ts`, `rooms.ts`, `ActionSheet.tsx`, `kvGet`, `perfFlags.ts`, `spotifyImport.ts`, `auth.ts`, `GenreScreen.tsx`, `coverTint.ts`, `useDraggable.ts`, `deviceReport.ts`, `lyrics.ts`, `TopCluster.tsx`, `backup.ts`, `kvSet`, `GenresStep.tsx`, `GlassLayer.tsx`, `GlassWarning.tsx`, `appGate.ts`, `impactAsync`, `touchWatch.ts`, `liquidEpoch.ts`, `SupportScreen`, `RoomSync.tsx`, `fonts.ts`, `grayCover.ts`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `useT` be split into smaller, more focused modules?**
  _Cohesion score 0.05009179124049305 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `useT`, `HomeScreen.tsx`, `RoomScreen.tsx`, `appIcons.ts`, `db.ts`, `NowPlayingScreen.tsx`, `Text`, `SearchScreen.tsx`, `CollectionScreen.tsx`, `HaloPlayer.tsx`, `WrapScreen.tsx`, `Glass.tsx`, `SmartImage`, `UpdatePopup.tsx`, `ThemeStudioScreen.tsx`, `PlayerProvider.tsx`, `LibraryScreen.tsx`, `pop.ts`, `log`, `QrSheet.tsx`, `LogScreen.tsx`, `kit.tsx`, `ThemeProvider.tsx`, `SettingsScreen.tsx`, `EditProfileScreen.tsx`, `AdminScreen.tsx`, `AlexMessage.tsx`, `ZyxDock.tsx`, `MyCollectionScreen.tsx`, `DeckSheet.tsx`, `skin.ts`, `WrapPill.tsx`, `AccountDrawer.tsx`, `ActionSheet.tsx`, `AppleDock.tsx`, `PlayerTransition.tsx`, `QueueSheet.tsx`, `GenreScreen.tsx`, `Ambient.tsx`, `components/layout.ts`, `LookArt.tsx`, `Flow.tsx`, `useDraggable.ts`, `ref_react_native_worklets`, `HomeBento.tsx`, `PostCard.tsx`, `Popup.tsx`, `TicketPost.tsx`, `ref_shopify_react_native_skia`, `LoopPost.tsx`, `GlassWarning.tsx`, `LabStamp.tsx`, `MiniPlayer.tsx`, `ThemeTransition.tsx`, `CommentsPopup.tsx`, `CoverCropper.tsx`, `SupportScreen`, `fonts.ts`, `FloatingDock`, `SmokeSky`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.04073355669194146 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `useT`, `HomeScreen.tsx`, `RoomScreen.tsx`, `appIcons.ts`, `db.ts`, `NowPlayingScreen.tsx`, `SearchScreen.tsx`, `CollectionScreen.tsx`, `HaloPlayer.tsx`, `Glass.tsx`, `SmartImage`, `UpdatePopup.tsx`, `FireplacePlayer.tsx`, `useTheme`, `ThemeStudioScreen.tsx`, `VinylPlayer.tsx`, `LibraryScreen.tsx`, `pop.ts`, `QrSheet.tsx`, `LogScreen.tsx`, `kit.tsx`, `SettingsScreen.tsx`, `EditProfileScreen.tsx`, `BeachPlayer.tsx`, `AdminScreen.tsx`, `AlexMessage.tsx`, `ZyxDock.tsx`, `pages.tsx`, `ref_react_native_reanimated`, `MyCollectionScreen.tsx`, `DeckSheet.tsx`, `skin.ts`, `WrapPill.tsx`, `AccountDrawer.tsx`, `ActionSheet.tsx`, `AppleDock.tsx`, `perfFlags.ts`, `auth.ts`, `QueueSheet.tsx`, `GenreScreen.tsx`, `LyricsView.tsx`, `Flow.tsx`, `Cassette.tsx`, `HomeBento.tsx`, `PostCard.tsx`, `LibraryView.tsx`, `sleepTimer.ts`, `ReactButton.tsx`, `Popup.tsx`, `TicketPost.tsx`, `LoopPost.tsx`, `SpaceLyrics.tsx`, `AuthScreen`, `GenresStep.tsx`, `GlassWarning.tsx`, `Sea.tsx`, `LabStamp.tsx`, `InsideStep.tsx`, `CommentsPopup.tsx`, `CoverCropper.tsx`, `SupportScreen`, `FloatingDock`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Should `RoomScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05369415807560137 - nodes in this community are weakly interconnected._
- **Should `appIcons.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.03065660032029284 - nodes in this community are weakly interconnected._