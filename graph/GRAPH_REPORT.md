# Graph Report - code  (2026-12-26)

## Corpus Check
- 383 files · ~508,719 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4936 nodes · 18003 edges · 166 communities (154 shown, 12 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 130 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- currentAccount
- Text
- Glass.tsx
- useTheme
- useT
- appIcons.ts
- useScreenSize
- WrapScreen.tsx
- NowPlayingScreen.tsx
- AppleDock.tsx
- db.ts
- fxEngine.ts
- components/layout.ts
- CodeStage.tsx
- kit.tsx
- LibraryScreen.tsx
- alex.ts
- profile.ts
- UpdatePopup.tsx
- AlexMessage.tsx
- FireplacePlayer.tsx
- PlayerProvider.tsx
- ytmusic.ts
- ThemeStudioScreen.tsx
- ActionSheet.tsx
- CollectionScreen.tsx
- auth.ts
- SettingsUI.tsx
- flog
- T.tsx
- SupportScreen.tsx
- ThemeProvider.tsx
- 015_music_rooms.sql
- ref_react
- MyCollectionScreen.tsx
- DeckSheet.tsx
- HomeMini.tsx
- types.ts
- SearchScreen.tsx
- VinylPlayer.tsx
- ref_react_native
- frames.ts
- audioPlayer.ts
- LogScreen
- applog.ts
- downloads.ts
- pages.tsx
- public.profiles
- QueueSheet.tsx
- Popup.tsx
- MomentsSection.tsx
- SettingsScreen.tsx
- log
- kvSet
- FramePlayer.tsx
- SwipeBack.tsx
- spotifyImport.ts
- rooms.ts
- importJob.ts
- perfFlags.ts
- Track
- usePlayerPick
- coverTint.ts
- Nav.tsx
- PlayerTransition.tsx
- SpaceLyrics.tsx
- Ambient.tsx
- LyricsView.tsx
- SearchDiscover.tsx
- kvGet
- cacheGet
- RoomScreen.tsx
- soundcloudImport.ts
- LiveTabScreen.tsx
- vibrate.ts
- Flow.tsx
- AvatarFrame.tsx
- beachFlat.ts
- Globe.tsx
- backdrop.tsx
- ToonSnow.tsx
- ref_react_native_async_storage_async_storage
- AccountDrawer
- EffectOverlay.tsx
- ytmusic
- sleepTimer.ts
- CardFrame.tsx
- Reorderable.tsx
- HomeBento.tsx
- ReactButton.tsx
- LogScreen.tsx
- setVoice
- app-update.test.js
- trending-sync/index.ts
- SettingsLook.tsx
- GlassWarning.tsx
- lab-publish.js
- appGate.ts
- social.ts
- AdminScreen.tsx
- MapBackground.tsx
- GenresStep.tsx
- FindSongSheet.tsx
- GlassLayer.tsx
- TicketPost.tsx
- LeafCanvas
- public.note_player_wanted
- player-cache.mjs
- presence.ts
- AppBackground.tsx
- ref_fs
- Alex.tsx
- RoomSync.tsx
- keptCollections.ts
- 001_init.sql
- 020_notifications.sql
- Room.tsx
- RoomPage
- liquidEpoch.ts
- public
- code-scene.test.js
- code-player.test.js
- import-missing.test.js
- AlexFlat.tsx
- Cassette.tsx
- MuseumScreen.tsx
- song-order.test.js
- Lens.tsx
- homeEvents.ts
- zing.ts
- look.ts
- GlassLab.tsx
- ZyxDock
- leaves.ts
- android-signing.js
- AudioModeSheet.tsx
- library.ts
- walk
- ThemeTransition.tsx
- alexEyes.ts
- readPosts.ts
- QrCard
- snowflakes.ts
- lab-prune.js
- android-release-tuning.js
- sharedSync.ts
- VinylProps
- scenes.ts
- public.post_rows
- LabStamp.tsx
- AppUpdater.tsx
- Bridge
- LayerCtx
- Props
- UpdateNotice.tsx
- Props
- 007_trending.sql
- 014_donations.sql
- setAlexLook
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 415 edges
2. `useTheme()` - 333 edges
3. `Tap()` - 299 edges
4. `useT()` - 280 edges
5. `log()` - 189 edges
6. `SmartImage()` - 125 edges
7. `kvSet()` - 110 edges
8. `kvGet()` - 104 edges
9. `useNav()` - 99 edges
10. `LibraryScreen()` - 99 edges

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

## Communities (166 total, 12 thin omitted)

### Community 0 - "currentAccount"
Cohesion: 0.03
Nodes (140): CommentsPopup(), load(), remove(), send(), styles, Cover(), cache, InlineComments() (+132 more)

### Community 1 - "Text"
Cohesion: 0.04
Nodes (117): Quick(), FolderBack, DeskItem, HomeDesk(), lastDays(), mmss(), RecentRows(), styles (+109 more)

### Community 2 - "Glass.tsx"
Cohesion: 0.04
Nodes (114): DOT_WELL_DARK, drawerDim, DrawerPush(), drawerShift, Icon, openAccountDrawer(), pushSubs, styles (+106 more)

### Community 3 - "useTheme"
Cohesion: 0.05
Nodes (68): HomeSwitcher(), pick(), coverEdge(), LabStamp(), SearchFocus(), styles, regionLabel(), getTopArtists() (+60 more)

### Community 4 - "useT"
Cohesion: 0.07
Nodes (70): InputBody(), useActionSheet(), CreateRoomPopup(), myPlaylists(), squareRadius(), HomeBento, alpha(), Avatar() (+62 more)

### Community 5 - "appIcons.ts"
Cohesion: 0.03
Nodes (23): APP_ICONS, AppIcon, appIconPending(), applyOnLeave(), native, nativeIcon(), NativeIcons, PARTNER_ICONS (+15 more)

### Community 6 - "useScreenSize"
Cohesion: 0.06
Nodes (66): LyricsView(), CloseZone(), usePlayerActive(), QueueSheet, useScreenSize(), Slider(), useSoundSheet(), audio() (+58 more)

### Community 7 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (75): artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf(), closeWrap(), Cloud() (+67 more)

### Community 8 - "NowPlayingScreen.tsx"
Cohesion: 0.05
Nodes (62): useSheetOpen(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce() (+54 more)

### Community 10 - "AppleDock.tsx"
Cohesion: 0.05
Nodes (59): AM, amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI() (+51 more)

### Community 11 - "db.ts"
Cohesion: 0.06
Nodes (69): renderBody(), songActions(), readCovers(), myTracks(), albumItems(), CARD_IN, Item, playlistItems() (+61 more)

### Community 12 - "fxEngine.ts"
Cohesion: 0.04
Nodes (62): Api, Buf, bufferSource(), buildChain(), cacheDir(), Ctx, eq, EQ_Q (+54 more)

### Community 13 - "components/layout.ts"
Cohesion: 0.05
Nodes (58): DropPreview(), DockIcon(), FloatingDock(), PlayerItem(), withAlpha(), ArtSlab(), MaskedView, clamp() (+50 more)

### Community 14 - "CodeStage.tsx"
Cohesion: 0.06
Nodes (59): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), picture() (+51 more)

### Community 15 - "kit.tsx"
Cohesion: 0.07
Nodes (53): AboutStep(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles, Band (+45 more)

### Community 16 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (51): CellInfo, whenPlayed(), CoverCropper(), band(), draw(), TOON_GAP, openMyQr(), scanQr() (+43 more)

### Community 17 - "alex.ts"
Cohesion: 0.03
Nodes (15): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+7 more)

### Community 18 - "profile.ts"
Cohesion: 0.07
Nodes (52): pickRoomFile(), pickRoomPhoto(), close(), fromFile(), fromPhone(), pick(), sheet(), copyIntoApp() (+44 more)

### Community 19 - "UpdatePopup.tsx"
Cohesion: 0.08
Nodes (51): showToast(), Ask, Bar(), firstStep(), go(), Icon(), offerUpdate(), Sheet() (+43 more)

### Community 20 - "AlexMessage.tsx"
Cohesion: 0.06
Nodes (43): Alex(), AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close() (+35 more)

### Community 21 - "FireplacePlayer.tsx"
Cohesion: 0.05
Nodes (34): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+26 more)

### Community 22 - "PlayerProvider.tsx"
Cohesion: 0.05
Nodes (48): bigThumb(), alexReact(), bgStats, PlayContext, localUri(), isOnline(), listeners, PROBES (+40 more)

### Community 23 - "ytmusic.ts"
Cohesion: 0.08
Nodes (48): albumPlaylistId(), allButOne(), ArtistPage, artistsOf(), AudioInfo, browse(), CARD_KINDS, CardKind (+40 more)

### Community 24 - "ThemeStudioScreen.tsx"
Cohesion: 0.06
Nodes (38): GLASS_MATERIALS, GLASS_TYPES, LensRim, LINE, paint(), SCENES, StyleArt(), box() (+30 more)

### Community 25 - "ActionSheet.tsx"
Cohesion: 0.05
Nodes (33): ActionSheetProvider(), goArtist(), headerOf(), Confirm, Content, Ctx, CustomBody, Header (+25 more)

### Community 26 - "CollectionScreen.tsx"
Cohesion: 0.07
Nodes (44): FadeBottom(), MaskedView, DOT_RED(), DotMark(), getPlaylist(), setPlaylistCover(), setPlaylistPublic(), setSaved() (+36 more)

### Community 27 - "auth.ts"
Cohesion: 0.10
Nodes (46): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+38 more)

### Community 28 - "SettingsUI.tsx"
Cohesion: 0.09
Nodes (34): SearchArt, Card, LookShelf(), cleanLayout(), DEFAULT, getSearchLayout(), one(), sameLayout() (+26 more)

### Community 29 - "flog"
Cohesion: 0.13
Nodes (41): alone(), applyEq(), applyMode(), buildEq(), cancelDip(), catchUp(), chainKey(), context() (+33 more)

### Community 30 - "T.tsx"
Cohesion: 0.09
Nodes (33): Origin, styles, useContentInsets(), EditHome(), HomeResetButton(), useHomeReset(), PlayerArt, StickyButton() (+25 more)

### Community 31 - "SupportScreen.tsx"
Cohesion: 0.09
Nodes (39): Bill, BILLS, build(), Donation, fetchFunding(), Funding, Goals, goals() (+31 more)

### Community 32 - "ThemeProvider.tsx"
Cohesion: 0.08
Nodes (42): hits, setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), deleteAppFile(), rebaseAppFile(), use() (+34 more)

### Community 33 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 34 - "ref_react"
Cohesion: 0.08
Nodes (31): Bubble(), BUBBLES, crest(), Sea, Swell, Swelling, SWELLS, PressScaleCtx (+23 more)

### Community 35 - "MyCollectionScreen.tsx"
Cohesion: 0.11
Nodes (30): GlobeTexture, addToCollection(), buildPlaces(), CAPACITY, collectionCount(), collectionHas(), CollectionItem, CollectionList (+22 more)

### Community 36 - "DeckSheet.tsx"
Cohesion: 0.08
Nodes (40): DeckKey(), DeckSheet(), press(), show(), solo(), Depth(), FADE, LabelStyle (+32 more)

### Community 37 - "HomeMini.tsx"
Cohesion: 0.07
Nodes (35): DeckLook, Marks, Piece, Scale(), clean(), drop(), live(), nudge() (+27 more)

### Community 38 - "types.ts"
Cohesion: 0.08
Nodes (38): GlassMaterial, LensMaterial, en, Language, LANGUAGES, vi, AccentId, defaultTheme (+30 more)

### Community 39 - "SearchScreen.tsx"
Cohesion: 0.08
Nodes (34): useGlass(), EnterFrom, useRotateEnter(), SplitPane(), Stagger(), Card, GenreGroup, SearchKind (+26 more)

### Community 40 - "VinylPlayer.tsx"
Cohesion: 0.11
Nodes (38): markRender(), PlayerDots(), usePlayerTransition(), useVinylFlags(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen (+30 more)

### Community 41 - "ref_react_native"
Cohesion: 0.08
Nodes (30): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, countLiveBlur(), FRESH (+22 more)

### Community 42 - "frames.ts"
Cohesion: 0.05
Nodes (12): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+4 more)

### Community 43 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (28): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+20 more)

### Community 44 - "LogScreen"
Cohesion: 0.11
Nodes (30): read(), DayMeta, dayOf(), getDayLines(), listLogDays(), markCrash(), p2(), crashReportsOn() (+22 more)

### Community 45 - "applog.ts"
Cohesion: 0.10
Nodes (35): activeAt, blackBox(), chunkKey(), clearLog(), crumbs, fmtTime(), getLog(), installAppLog() (+27 more)

### Community 46 - "downloads.ts"
Cohesion: 0.11
Nodes (35): quick(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey(), dir() (+27 more)

### Community 47 - "pages.tsx"
Cohesion: 0.08
Nodes (33): APath, at(), Band, Bands(), clock(), EqPage(), FadePage(), FOOT_H (+25 more)

### Community 48 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 49 - "QueueSheet.tsx"
Cohesion: 0.08
Nodes (22): clamp(), done(), CropRect, SPRING, styles, HeavyContext, LIGHT_OPEN, useHeavyReady() (+14 more)

### Community 50 - "Popup.tsx"
Cohesion: 0.12
Nodes (29): renderHead(), CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles (+21 more)

### Community 51 - "MomentsSection.tsx"
Cohesion: 0.10
Nodes (31): pickMessage(), EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection() (+23 more)

### Community 52 - "SettingsScreen.tsx"
Cohesion: 0.12
Nodes (27): lookSkin(), SupportRow(), Chevron(), askInstaller(), installerName(), useHaptics(), APP_VERSION, appId (+19 more)

### Community 53 - "log"
Cohesion: 0.12
Nodes (30): open(), release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick() (+22 more)

### Community 54 - "kvSet"
Cohesion: 0.11
Nodes (32): noteJank(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout() (+24 more)

### Community 55 - "FramePlayer.tsx"
Cohesion: 0.10
Nodes (29): DOTS, Backdrop, css(), EASY, fmt(), Hsl, lum(), MOVE (+21 more)

### Community 56 - "SwipeBack.tsx"
Cohesion: 0.09
Nodes (29): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+21 more)

### Community 57 - "spotifyImport.ts"
Cohesion: 0.10
Nodes (31): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+23 more)

### Community 58 - "rooms.ts"
Cohesion: 0.15
Nodes (31): send(), Active, activeSubs, createRoom(), endLive(), entries, entry(), getActiveRoom() (+23 more)

### Community 59 - "importJob.ts"
Cohesion: 0.11
Nodes (29): fetchSharedPlaylist(), setPlaylistDescription(), cancelImport(), clearImport(), ImportFrom, ImportStep, parseYouTubeList(), put() (+21 more)

### Community 60 - "perfFlags.ts"
Cohesion: 0.10
Nodes (26): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+18 more)

### Community 61 - "Track"
Cohesion: 0.09
Nodes (27): HeardItem, ListenStats, Taste, WrapData, ArtistRef, charts(), loadTrendingIn(), RANGE_MATCH (+19 more)

### Community 62 - "usePlayerPick"
Cohesion: 0.12
Nodes (24): MiniLine(), partAt(), LeftSong(), TapePage(), Action, useSongMenu(), usePlayerPick(), useProgress() (+16 more)

### Community 63 - "coverTint.ts"
Cohesion: 0.11
Nodes (25): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+17 more)

### Community 64 - "Nav.tsx"
Cohesion: 0.12
Nodes (25): FollowRow, Person, PersonPopup(), styles, feedKey(), rankPage(), score(), useFeed() (+17 more)

### Community 65 - "PlayerTransition.tsx"
Cohesion: 0.09
Nodes (23): BackdropBlur(), Freeze(), Pending, Suspender(), GlassInside(), NoLens(), ActiveContext, CloseCfg (+15 more)

### Community 66 - "SpaceLyrics.tsx"
Cohesion: 0.13
Nodes (25): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+17 more)

### Community 67 - "Ambient.tsx"
Cohesion: 0.09
Nodes (26): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+18 more)

### Community 68 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (26): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsProps (+18 more)

### Community 69 - "SearchDiscover.tsx"
Cohesion: 0.13
Nodes (22): Discover, Item, loadTaste(), MoreSongs(), NoSongs(), opened, PAGE, Rows() (+14 more)

### Community 70 - "kvGet"
Cohesion: 0.12
Nodes (25): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt(), now (+17 more)

### Community 71 - "cacheGet"
Cohesion: 0.15
Nodes (26): persistPending(), CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markBackupDirty(), markNow() (+18 more)

### Community 72 - "RoomScreen.tsx"
Cohesion: 0.12
Nodes (23): hostControl(), onReaction(), RoomMember, RoomPlaylist, CoverRing(), ENDS, FloatingEmoji(), fmtTime() (+15 more)

### Community 73 - "soundcloudImport.ts"
Cohesion: 0.13
Nodes (25): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), matchUpload() (+17 more)

### Community 74 - "LiveTabScreen.tsx"
Cohesion: 0.13
Nodes (20): useDockCollapse(), circle, CodeEdge(), HEADER_GAP, HEADER_H, HEADER_SIDE, MaskedView, ScrollEdge() (+12 more)

### Community 75 - "vibrate.ts"
Cohesion: 0.10
Nodes (23): create(), toggle(), longPress(), open(), apply(), impactAsync(), ImpactFeedbackStyle, listeners (+15 more)

### Community 76 - "Flow.tsx"
Cohesion: 0.21
Nodes (22): AlexPixel, countryName(), AboutFlow(), AboutStep, Cta(), deviceLanguage(), FlowTop(), fold() (+14 more)

### Community 77 - "AvatarFrame.tsx"
Cohesion: 0.13
Nodes (24): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+16 more)

### Community 78 - "beachFlat.ts"
Cohesion: 0.12
Nodes (19): BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes(), Map (+11 more)

### Community 79 - "Globe.tsx"
Cohesion: 0.11
Nodes (13): fx(), Globe, GlobeHandle, Props, RECTS, hsl(), hueOf(), TEX_SCALE (+5 more)

### Community 80 - "backdrop.tsx"
Cohesion: 0.16
Nodes (18): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, SmokeSky() (+10 more)

### Community 81 - "ToonSnow.tsx"
Cohesion: 0.13
Nodes (20): Foot(), ToonBlock(), FallingFlake, Flake(), LAYERS, rng(), SnowCap, snowCapPath() (+12 more)

### Community 82 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.15
Nodes (10): cacheLog(), FileCache, ICache, getAudio(), getAudioOnce(), getSession(), loadPreferredClient(), rememberClient() (+2 more)

### Community 83 - "AccountDrawer"
Cohesion: 0.16
Nodes (17): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+9 more)

### Community 84 - "EffectOverlay.tsx"
Cohesion: 0.19
Nodes (20): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+12 more)

### Community 85 - "ytmusic"
Cohesion: 0.14
Nodes (20): play(), prefetchThumbs(), cachedGenre(), GENRE_CARD, inflight, key(), loadGenre(), mem (+12 more)

### Community 86 - "sleepTimer.ts"
Cohesion: 0.21
Nodes (17): ExtraAction, liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer(), emit(), getSleepTimer(), setFade() (+9 more)

### Community 87 - "CardFrame.tsx"
Cohesion: 0.17
Nodes (18): SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+10 more)

### Community 88 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 89 - "HomeBento.tsx"
Cohesion: 0.20
Nodes (17): HOME_TAB_ORDER, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+9 more)

### Community 90 - "ReactButton.tsx"
Cohesion: 0.19
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 91 - "LogScreen.tsx"
Cohesion: 0.12
Nodes (17): KEEP_DAYS, LogTag, isStableBuild(), ALL_ON, Flags, flags, resetVinylFlags(), safeGet() (+9 more)

### Community 92 - "setVoice"
Cohesion: 0.13
Nodes (16): already(), forceVoice(), keepVoice(), semisFor(), setVoice(), setVoiceSemis(), songInMemory(), voiceSource() (+8 more)

### Community 93 - "app-update.test.js"
Cohesion: 0.12
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 94 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 95 - "SettingsLook.tsx"
Cohesion: 0.16
Nodes (15): CodeArt(), HomeArt, LookCard(), styles, ThemeT, useIconNow(), appIconsAvailable(), currentAppIcon() (+7 more)

### Community 96 - "GlassWarning.tsx"
Cohesion: 0.15
Nodes (9): Ask, beforeGlass(), GlassWarningHost(), memoryGb(), open(), PICKS, Sheet(), shouldWarn() (+1 more)

### Community 97 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 98 - "appGate.ts"
Cohesion: 0.18
Nodes (14): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, loadSavedGate() (+6 more)

### Community 99 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 100 - "AdminScreen.tsx"
Cohesion: 0.22
Nodes (15): AdminDeviceScreen(), ask(), view(), AdminScreen(), ago(), Chip(), Device, DOT (+7 more)

### Community 101 - "MapBackground.tsx"
Cohesion: 0.19
Nodes (11): clock, Drift(), MapBackground(), MAP_SECONDS, mapShader(), listeners, Stage, stage (+3 more)

### Community 102 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 103 - "FindSongSheet.tsx"
Cohesion: 0.22
Nodes (13): clock(), FindSongSheet(), hear(), quiet(), preview(), PopupSheet(), close(), leave() (+5 more)

### Community 104 - "GlassLayer.tsx"
Cohesion: 0.20
Nodes (14): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+6 more)

### Community 105 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 106 - "LeafCanvas"
Cohesion: 0.41
Nodes (16): AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas(), pickEffect() (+8 more)

### Community 107 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 108 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 109 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 110 - "AppBackground.tsx"
Cohesion: 0.32
Nodes (11): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+3 more)

### Community 111 - "ref_fs"
Cohesion: 0.14
Nodes (9): fs, j, fs, j, n, fs, j, fs (+1 more)

### Community 112 - "Alex.tsx"
Cohesion: 0.24
Nodes (10): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+2 more)

### Community 113 - "RoomSync.tsx"
Cohesion: 0.25
Nodes (12): CodeGlyph, Id, LiveMark(), myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying() (+4 more)

### Community 114 - "keptCollections.ts"
Cohesion: 0.24
Nodes (13): isDownloaded(), fillKept(), getKept(), ids, keep(), KeptCollection, keptHasDownloads(), KeptKind (+5 more)

### Community 115 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 116 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 117 - "Room.tsx"
Cohesion: 0.22
Nodes (9): back(), floor(), n1(), PICKS, RIBS, styles, wall(), outline() (+1 more)

### Community 118 - "RoomPage"
Cohesion: 0.21
Nodes (13): AG, APath, isHex(), Mic, mix(), rgb(), roomName(), RoomPage() (+5 more)

### Community 119 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 120 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 121 - "code-scene.test.js"
Cohesion: 0.17
Nodes (8): assert, fs, mod, path, shaders, src, test, ts

### Community 122 - "code-player.test.js"
Cohesion: 0.17
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 123 - "import-missing.test.js"
Cohesion: 0.18
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 124 - "AlexFlat.tsx"
Cohesion: 0.23
Nodes (8): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze(), AlexMood

### Community 125 - "Cassette.tsx"
Cohesion: 0.24
Nodes (11): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+3 more)

### Community 126 - "MuseumScreen.tsx"
Cohesion: 0.29
Nodes (11): getMuseumMonth(), capKey(), dayKey(), MuseumScreen(), cell(), fmtMin(), glassBtn(), pickFor() (+3 more)

### Community 127 - "song-order.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, list, mod, path, src, test, ts

### Community 128 - "Lens.tsx"
Cohesion: 0.25
Nodes (9): useGlassLayer(), getEffect(), Lens(), LENS_PEAK, lensAvailable(), PEAK, LensLook, lensPeak() (+1 more)

### Community 129 - "homeEvents.ts"
Cohesion: 0.20
Nodes (7): libSubs, openLibraryPlaylists(), RequestableTab, requestTab(), shownSubs, subs, tabSubs

### Community 130 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 131 - "look.ts"
Cohesion: 0.36
Nodes (4): bar(), deckLook(), hsl(), hueOf()

### Community 132 - "GlassLab.tsx"
Cohesion: 0.33
Nodes (9): liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest() (+1 more)

### Community 133 - "ZyxDock"
Cohesion: 0.24
Nodes (6): ZyxDock(), goSearch(), onBubbleHold(), onBubblePress(), openPlayer(), squish()

### Community 134 - "leaves.ts"
Cohesion: 0.29
Nodes (8): almond(), drawLeaf(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 135 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 136 - "AudioModeSheet.tsx"
Cohesion: 0.33
Nodes (7): AudioModeHost(), closed(), DarkGlass(), openAudioMode(), setShown(), subs, useShown()

### Community 137 - "library.ts"
Cohesion: 0.36
Nodes (8): dbVersion(), getLikedIds(), subscribeDb(), getLibrary(), LibraryEntry, LibraryKind, librarySnapshot(), useLibrary()

### Community 138 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 139 - "ThemeTransition.tsx"
Cohesion: 0.22
Nodes (7): ThemeEffect, Ctx, EFFECT_OF, Point, Shot, TransitionContext, useThemeTransition()

### Community 140 - "alexEyes.ts"
Cohesion: 0.29
Nodes (6): Ctx, AlexReaction, AlexReactionEvent, alexScroll, noteStreak(), subs

### Community 141 - "readPosts.ts"
Cohesion: 0.43
Nodes (7): comment(), openPost(), isPostRead(), load(), markPostRead(), subs, usePostRead()

### Community 142 - "QrCard"
Cohesion: 0.25
Nodes (5): QrCard(), add(), find(), QrSheetHost(), useOpen()

### Community 143 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 144 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 145 - "android-release-tuning.js"
Cohesion: 0.29
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 146 - "sharedSync.ts"
Cohesion: 0.57
Nodes (6): COVERS(), coverUrl(), HASHES(), hashOf(), sb(), syncSharedPlaylists()

### Community 148 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 149 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 150 - "LabStamp.tsx"
Cohesion: 0.40
Nodes (5): Stamp, STAMP, styles, two(), when()

### Community 151 - "AppUpdater.tsx"
Cohesion: 0.70
Nodes (4): AppUpdater(), musicBusy(), stopMusic(), flushLog()

### Community 155 - "UpdateNotice.tsx"
Cohesion: 0.67
Nodes (3): AFFECTED, installedNativeVersion(), UpdateNotice()

### Community 157 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 158 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 159 - "setAlexLook"
Cohesion: 0.67
Nodes (3): setAlexLook(), pick(), rename()

## Knowledge Gaps
- **12 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `currentAccount`, `Glass.tsx`, `useTheme`, `useT`, `appIcons.ts`, `useScreenSize`, `NowPlayingScreen.tsx`, `AppleDock.tsx`, `db.ts`, `components/layout.ts`, `kit.tsx`, `LibraryScreen.tsx`, `UpdatePopup.tsx`, `AlexMessage.tsx`, `FireplacePlayer.tsx`, `ThemeStudioScreen.tsx`, `ActionSheet.tsx`, `CollectionScreen.tsx`, `auth.ts`, `SettingsUI.tsx`, `T.tsx`, `SupportScreen.tsx`, `ref_react`, `MyCollectionScreen.tsx`, `DeckSheet.tsx`, `HomeMini.tsx`, `SearchScreen.tsx`, `VinylPlayer.tsx`, `LogScreen`, `applog.ts`, `pages.tsx`, `QueueSheet.tsx`, `Popup.tsx`, `MomentsSection.tsx`, `SettingsScreen.tsx`, `FramePlayer.tsx`, `perfFlags.ts`, `usePlayerPick`, `Nav.tsx`, `SpaceLyrics.tsx`, `LyricsView.tsx`, `SearchDiscover.tsx`, `RoomScreen.tsx`, `LiveTabScreen.tsx`, `Flow.tsx`, `ToonSnow.tsx`, `AccountDrawer`, `ytmusic`, `sleepTimer.ts`, `HomeBento.tsx`, `ReactButton.tsx`, `LogScreen.tsx`, `SettingsLook.tsx`, `GlassWarning.tsx`, `AdminScreen.tsx`, `GenresStep.tsx`, `FindSongSheet.tsx`, `TicketPost.tsx`, `Cassette.tsx`, `MuseumScreen.tsx`, `GlassLab.tsx`, `ZyxDock`, `LabStamp.tsx`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **Should `currentAccount` be split into smaller, more focused modules?**
  _Cohesion score 0.03159945169901161 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `currentAccount`, `Glass.tsx`, `useTheme`, `useT`, `appIcons.ts`, `WrapScreen.tsx`, `NowPlayingScreen.tsx`, `fxEngine.ts`, `components/layout.ts`, `CodeStage.tsx`, `kit.tsx`, `LibraryScreen.tsx`, `profile.ts`, `UpdatePopup.tsx`, `AlexMessage.tsx`, `FireplacePlayer.tsx`, `PlayerProvider.tsx`, `ytmusic.ts`, `ActionSheet.tsx`, `auth.ts`, `SettingsUI.tsx`, `flog`, `T.tsx`, `SupportScreen.tsx`, `ThemeProvider.tsx`, `DeckSheet.tsx`, `VinylPlayer.tsx`, `audioPlayer.ts`, `LogScreen`, `applog.ts`, `downloads.ts`, `MomentsSection.tsx`, `kvSet`, `FramePlayer.tsx`, `SwipeBack.tsx`, `spotifyImport.ts`, `rooms.ts`, `importJob.ts`, `perfFlags.ts`, `coverTint.ts`, `SearchDiscover.tsx`, `kvGet`, `cacheGet`, `soundcloudImport.ts`, `LiveTabScreen.tsx`, `vibrate.ts`, `ref_react_native_async_storage_async_storage`, `ytmusic`, `LogScreen.tsx`, `GlassWarning.tsx`, `appGate.ts`, `MapBackground.tsx`, `GenresStep.tsx`, `FindSongSheet.tsx`, `GlassLayer.tsx`, `RoomSync.tsx`, `keptCollections.ts`, `liquidEpoch.ts`, `zing.ts`, `QrCard`, `AppUpdater.tsx`, `UpdateNotice.tsx`?**
  _High betweenness centrality (0.062) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.03969807100922561 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `currentAccount`, `Text`, `Glass.tsx`, `useT`, `appIcons.ts`, `useScreenSize`, `WrapScreen.tsx`, `NowPlayingScreen.tsx`, `AppleDock.tsx`, `db.ts`, `components/layout.ts`, `kit.tsx`, `LibraryScreen.tsx`, `UpdatePopup.tsx`, `AlexMessage.tsx`, `PlayerProvider.tsx`, `ThemeStudioScreen.tsx`, `ActionSheet.tsx`, `CollectionScreen.tsx`, `SettingsUI.tsx`, `T.tsx`, `SupportScreen.tsx`, `ThemeProvider.tsx`, `ref_react`, `MyCollectionScreen.tsx`, `DeckSheet.tsx`, `HomeMini.tsx`, `SearchScreen.tsx`, `LogScreen`, `QueueSheet.tsx`, `Popup.tsx`, `MomentsSection.tsx`, `SettingsScreen.tsx`, `SwipeBack.tsx`, `usePlayerPick`, `Nav.tsx`, `PlayerTransition.tsx`, `Ambient.tsx`, `SearchDiscover.tsx`, `RoomScreen.tsx`, `LiveTabScreen.tsx`, `Flow.tsx`, `backdrop.tsx`, `AccountDrawer`, `Reorderable.tsx`, `HomeBento.tsx`, `LogScreen.tsx`, `SettingsLook.tsx`, `GlassWarning.tsx`, `AdminScreen.tsx`, `TicketPost.tsx`, `AppBackground.tsx`, `Room.tsx`, `MuseumScreen.tsx`, `ZyxDock`, `ThemeTransition.tsx`, `LabStamp.tsx`?**
  _High betweenness centrality (0.059) - this node is a cross-community bridge._
- **Should `Glass.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.037037037037037035 - nodes in this community are weakly interconnected._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.05292702485966319 - nodes in this community are weakly interconnected._