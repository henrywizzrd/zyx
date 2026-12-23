# Graph Report - code  (2026-12-23)

## Corpus Check
- 344 files · ~464,127 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4449 nodes · 16082 edges · 167 communities (156 shown, 11 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 117 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- WrapScreen.tsx
- ThemeProvider.tsx
- LibraryScreen.tsx
- HaloPlayer.tsx
- kvGet
- NowPlayingScreen.tsx
- AppleDock.tsx
- useTheme
- spotifyImport.ts
- fxEngine.ts
- currentAccount
- AccountDrawer.tsx
- appIcons.ts
- SmartImage
- community.ts
- alex.ts
- ActionSheet.tsx
- VinylPlayer.tsx
- FireplacePlayer.tsx
- ref_react_native
- SearchScreen.tsx
- db.ts
- useT
- Flow.tsx
- FloatingDock.tsx
- log
- LookStep.tsx
- SettingsScreen.tsx
- SearchDiscover.tsx
- LoopPost.tsx
- 015_music_rooms.sql
- FrostFill
- PostCard.tsx
- ref_react
- BeachPlayer.tsx
- skin.ts
- frames.ts
- Glass.tsx
- DeckSheet.tsx
- PopKit.tsx
- CollectionScreen.tsx
- Tap
- QueueSheet.tsx
- downloads.ts
- public.profiles
- Ambient.tsx
- kvSet
- PlayerTransition.tsx
- SectionScreen.tsx
- audioPlayer.ts
- coverTint.ts
- RoomsPanel.tsx
- flog
- LyricsView.tsx
- PlayerProvider.tsx
- SupportScreen.tsx
- Text
- SpaceLyrics.tsx
- ProfileHeroCard.tsx
- blurLevel.ts
- ytmusic.ts
- AvatarFrame.tsx
- pages.tsx
- PostComposer.tsx
- RoomScreen.tsx
- perfFlags.ts
- EffectOverlay.tsx
- CountryPicker.tsx
- MiniPlayer.tsx
- Nav.tsx
- JankMonitor.tsx
- RoomCoverPicker.tsx
- i18n/index.ts
- kit.tsx
- SwipeBack.tsx
- GenreScreen.tsx
- sleepTimer.ts
- HomeScreen
- Popup.tsx
- useScreenSize
- applog.ts
- LogScreen
- AppGateLock.tsx
- ref_shopify_react_native_skia
- collection.ts
- Room.tsx
- ReactButton.tsx
- vibrate.ts
- Reorderable.tsx
- HomeBento.tsx
- backup.ts
- engineOn
- trending-sync/index.ts
- AppleDock
- LogScreen.tsx
- ThemeShelf.tsx
- homeData.ts
- Alex.tsx
- MyCollectionScreen.tsx
- deviceReport.ts
- AuthScreen
- AppBackground.tsx
- lab-publish.js
- GlassLayer.tsx
- ToonSnow.tsx
- social.ts
- look.ts
- touchWatch.ts
- FileCache
- lastThumb
- public.note_player_wanted
- player-cache.mjs
- GlobeTexture
- presence.ts
- recommend.ts
- MyCollectionScreen
- liquidEpoch.ts
- CardDeck.tsx
- 001_init.sql
- 020_notifications.sql
- AppUpdater.tsx
- AlexFlat.tsx
- Lens.tsx
- AlexScreen.tsx
- coverGradient.ts
- public
- ThemeTransition.tsx
- crashReports.ts
- AlexBubble.tsx
- Cassette.tsx
- SkinFill.tsx
- motion.ts
- AppIconScreen.tsx
- blackbox.ts
- getBrowseSession
- ref_fs
- zing.ts
- ref_react_native_async_storage_async_storage
- android-signing.js
- walk
- leaves.ts
- android-release-tuning.js
- a11y.ts
- CoverCropper
- AppIconScreen
- lab-prune.js
- sharedSync.ts
- snowflakes.ts
- public.post_rows
- GlobeHandle
- buildChain
- CreateRoomScreen
- build-number.js
- LayerCtx
- ThemeArt.tsx
- historyPause.ts
- 007_trending.sql
- 014_donations.sql
- setAppIcon
- NativeIcons
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 369 edges
2. `useTheme()` - 306 edges
3. `Tap()` - 264 edges
4. `useT()` - 239 edges
5. `log()` - 163 edges
6. `SmartImage()` - 111 edges
7. `kvSet()` - 99 edges
8. `kvGet()` - 94 edges
9. `useNav()` - 91 edges
10. `LibraryScreen()` - 90 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `set()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/Slider.tsx → src/components/haptics.ts
- `put()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/deck/pages.tsx → src/components/haptics.ts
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

## Communities (167 total, 11 thin omitted)

### Community 0 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (78): WrapData, artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf(), closeWrap() (+70 more)

### Community 1 - "ThemeProvider.tsx"
Cohesion: 0.05
Nodes (72): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), GlassMaterial, LensMaterial, migrateMaterial(), noteOrientation() (+64 more)

### Community 3 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (55): CenterItem, CenterMenu(), Me, PLANE_D, PopFace(), TOON_GAP, openMyQr(), QrSheetHost() (+47 more)

### Community 4 - "HaloPlayer.tsx"
Cohesion: 0.07
Nodes (63): LyricsView(), CloseZone(), usePlayerActive(), QueueSheet, useSoundSheet(), Action, useSongMenu(), audio() (+55 more)

### Community 5 - "kvGet"
Cohesion: 0.06
Nodes (66): Alex(), AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close() (+58 more)

### Community 6 - "NowPlayingScreen.tsx"
Cohesion: 0.05
Nodes (56): useSheetOpen(), useBounce(), RestingPlayer(), Slider(), set(), cache, render(), VectorIcon() (+48 more)

### Community 7 - "AppleDock.tsx"
Cohesion: 0.05
Nodes (54): AM, amBottom(), amEndPadding(), Cell(), lastRef, LENS, SNAP, SQUISH (+46 more)

### Community 8 - "useTheme"
Cohesion: 0.08
Nodes (51): useContentInsets(), EditHome(), HomeResetButton(), useHomeReset(), Chevron(), Group(), GROUP_COLORS, PageHeader() (+43 more)

### Community 9 - "spotifyImport.ts"
Cohesion: 0.05
Nodes (61): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+53 more)

### Community 10 - "fxEngine.ts"
Cohesion: 0.04
Nodes (57): Api, Buf, cacheDir(), Ctx, eq, EQ_FREQS, EQ_MAX, EQ_PRESETS (+49 more)

### Community 11 - "currentAccount"
Cohesion: 0.09
Nodes (51): useFrame(), pickRoomPhoto(), currentAccount(), copyIntoApp(), deleteAppFile(), rebaseAppFile(), holdPortrait(), pickSquareImage() (+43 more)

### Community 12 - "AccountDrawer.tsx"
Cohesion: 0.07
Nodes (47): AccountDrawer(), close(), go(), row(), DOT_WELL_DARK, drawerDim, drawerShift, Icon (+39 more)

### Community 14 - "SmartImage"
Cohesion: 0.09
Nodes (42): SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, GreyBox() (+34 more)

### Community 15 - "community.ts"
Cohesion: 0.07
Nodes (47): cache, styles, rankPage(), score(), Cam, cam(), QrScannerHost(), Scanner() (+39 more)

### Community 16 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 17 - "ActionSheet.tsx"
Cohesion: 0.05
Nodes (37): ActionSheetProvider(), goArtist(), headerOf(), quick(), renderBody(), renderHead(), songActions(), Confirm (+29 more)

### Community 18 - "VinylPlayer.tsx"
Cohesion: 0.08
Nodes (43): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), controls(), icon() (+35 more)

### Community 19 - "FireplacePlayer.tsx"
Cohesion: 0.05
Nodes (33): getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL(), clock() (+25 more)

### Community 20 - "ref_react_native"
Cohesion: 0.07
Nodes (35): CropRect, SPRING, styles, Marks, Piece, Scale(), clean(), drop() (+27 more)

### Community 21 - "SearchScreen.tsx"
Cohesion: 0.07
Nodes (44): useDockCollapse(), useGlass(), DiscoverGrid(), DiscoverSide(), SearchDiscover(), useDiscover(), SearchFocus(), styles (+36 more)

### Community 22 - "db.ts"
Cohesion: 0.08
Nodes (50): addToPlaylist(), changed(), ContextKind, DB, deletePlaylist(), getArtistListening(), getDownloadedTracks(), getHoursThisMonth() (+42 more)

### Community 23 - "useT"
Cohesion: 0.09
Nodes (46): CardDeck(), OfflineBanner(), useOpenAttachment(), HEADER_GAP, HEADER_H, regionLabel(), getRecent(), useT() (+38 more)

### Community 24 - "Flow.tsx"
Cohesion: 0.10
Nodes (46): TextInput(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout() (+38 more)

### Community 25 - "FloatingDock.tsx"
Cohesion: 0.08
Nodes (42): DropPreview(), DockIcon(), FloatingDock(), Origin, PlayerItem(), styles, withAlpha(), clamp() (+34 more)

### Community 26 - "log"
Cohesion: 0.10
Nodes (44): open(), send(), myPosition(), RoomSync(), Sync(), log(), Active, activeSubs (+36 more)

### Community 27 - "LookStep.tsx"
Cohesion: 0.08
Nodes (37): AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles (+29 more)

### Community 28 - "SettingsScreen.tsx"
Cohesion: 0.09
Nodes (37): GlassScroll(), HomeBento, useRenderProbe(), cleanTag(), ProfileEditSheet(), styles, EnterFrom, useRotateEnter() (+29 more)

### Community 29 - "SearchDiscover.tsx"
Cohesion: 0.08
Nodes (39): play(), Discover, HeroCard(), Item, loadTaste(), styles, Tab, TABS (+31 more)

### Community 30 - "LoopPost.tsx"
Cohesion: 0.08
Nodes (39): Cover(), InlineComments(), like(), load(), row(), send(), InlineHandle, BoldIcon() (+31 more)

### Community 31 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 32 - "FrostFill"
Cohesion: 0.09
Nodes (38): useActionSheet(), FollowRow, Person, PersonPopup(), styles, FrostFill(), alpha(), SegmentSwitch() (+30 more)

### Community 33 - "PostCard.tsx"
Cohesion: 0.09
Nodes (36): CommentsPopup(), load(), remove(), send(), styles, PostCard(), comment(), like() (+28 more)

### Community 34 - "ref_react"
Cohesion: 0.08
Nodes (29): Bubble(), BUBBLES, crest(), Swell, Swelling, SWELLS, Bone(), Pulse() (+21 more)

### Community 35 - "BeachPlayer.tsx"
Cohesion: 0.09
Nodes (34): usePlayerTransition(), BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes() (+26 more)

### Community 36 - "skin.ts"
Cohesion: 0.07
Nodes (32): SnowLayer(), ToonTile(), circle, HEADER_SIDE, MaskedView, ScrollEdge(), StatusVeil(), styles (+24 more)

### Community 37 - "frames.ts"
Cohesion: 0.05
Nodes (12): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+4 more)

### Community 38 - "Glass.tsx"
Cohesion: 0.07
Nodes (32): AG, AppleGlass(), EDGE, GlassInsideCtx, GlassNowCtx, LG, LGModule, GLASS_MATERIALS (+24 more)

### Community 39 - "DeckSheet.tsx"
Cohesion: 0.09
Nodes (34): DeckKey(), DeckSheet(), press(), show(), solo(), Depth(), FADE, LabelStyle (+26 more)

### Community 40 - "PopKit.tsx"
Cohesion: 0.12
Nodes (32): CreateRoomPopup(), label(), alpha(), AVATAR_COLORS, canCopy(), CloseIcon(), colorFor(), copyText() (+24 more)

### Community 41 - "CollectionScreen.tsx"
Cohesion: 0.10
Nodes (31): FadeBottom(), MaskedView, DOT_RED(), DotMark(), getPlaylist(), setPlaylistCover(), setPlaylistPublic(), batchOf() (+23 more)

### Community 42 - "Tap"
Cohesion: 0.09
Nodes (36): GlassFill(), hasIosDockGlass, PopPressFill(), popShadowOffset(), pressLook(), HeaderCircle(), APressable, colourful() (+28 more)

### Community 43 - "QueueSheet.tsx"
Cohesion: 0.08
Nodes (24): AudioModeHost(), closed(), DarkGlass(), openAudioMode(), setShown(), subs, useShown(), BlurView() (+16 more)

### Community 44 - "downloads.ts"
Cohesion: 0.11
Nodes (34): getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey(), dir() (+26 more)

### Community 45 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 46 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 47 - "kvSet"
Cohesion: 0.15
Nodes (31): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+23 more)

### Community 48 - "PlayerTransition.tsx"
Cohesion: 0.07
Nodes (26): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), HeavyContext, LIGHT_OPEN, useHeavyReady() (+18 more)

### Community 49 - "SectionScreen.tsx"
Cohesion: 0.12
Nodes (26): readCovers(), cacheGet(), getTopArtists(), isSaved(), setSaved(), useDbVersion(), artistRefKey(), explore() (+18 more)

### Community 50 - "audioPlayer.ts"
Cohesion: 0.11
Nodes (24): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys, releaseForReload() (+16 more)

### Community 51 - "coverTint.ts"
Cohesion: 0.10
Nodes (27): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+19 more)

### Community 52 - "RoomsPanel.tsx"
Cohesion: 0.11
Nodes (27): Avatar(), fmtCount(), HostChip(), LIVE_RED, LiveArt(), LiveBadge(), liveFor(), RoomCard() (+19 more)

### Community 53 - "flog"
Cohesion: 0.14
Nodes (23): applyMode(), bufferSource(), buildEq(), chainKey(), context(), crossfadeSource(), dropSource(), endHold() (+15 more)

### Community 54 - "LyricsView.tsx"
Cohesion: 0.11
Nodes (29): markRender(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+21 more)

### Community 55 - "PlayerProvider.tsx"
Cohesion: 0.09
Nodes (26): bigThumb(), bgStats, PlayContext, localUri(), makeT(), setFxResolver(), cachedUrl(), DragContext (+18 more)

### Community 56 - "SupportScreen.tsx"
Cohesion: 0.11
Nodes (25): card(), fade(), mini(), tile(), ToonBadge(), ToonFill(), build(), Donation (+17 more)

### Community 57 - "Text"
Cohesion: 0.12
Nodes (26): InputBody(), big(), liquidGlassModule, Text(), Btn(), Busy(), Card(), CroppedGlass() (+18 more)

### Community 58 - "SpaceLyrics.tsx"
Cohesion: 0.13
Nodes (25): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+17 more)

### Community 59 - "ProfileHeroCard.tsx"
Cohesion: 0.12
Nodes (23): Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh(), Inside() (+15 more)

### Community 60 - "blurLevel.ts"
Cohesion: 0.13
Nodes (23): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, FRESH, HAS_LIVE_BLUR (+15 more)

### Community 61 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 62 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (25): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+17 more)

### Community 63 - "pages.tsx"
Cohesion: 0.13
Nodes (23): APath, Band, Bands(), EqPage(), FadePage(), HallPage(), hz(), Left() (+15 more)

### Community 64 - "PostComposer.tsx"
Cohesion: 0.13
Nodes (22): AttachmentCard(), AttachThumb(), AttachPicker(), row(), section(), tabBtn(), ComposerHost(), composerListeners (+14 more)

### Community 65 - "RoomScreen.tsx"
Cohesion: 0.11
Nodes (23): hostControl(), onReaction(), RoomMember, RoomPlaylist, playClock, CoverRing(), ENDS, FloatingEmoji() (+15 more)

### Community 66 - "perfFlags.ts"
Cohesion: 0.11
Nodes (22): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+14 more)

### Community 67 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 68 - "CountryPicker.tsx"
Cohesion: 0.14
Nodes (18): CountryPicker(), fold(), Picker(), styles, PopButtons(), one(), PopGrab(), PopTitle() (+10 more)

### Community 69 - "MiniPlayer.tsx"
Cohesion: 0.12
Nodes (17): ArtSlab(), MaskedView, solidShadow(), MP_THICKNESS, clampV(), MiniPlayer(), styles, playerOrigin (+9 more)

### Community 70 - "Nav.tsx"
Cohesion: 0.10
Nodes (19): squareRadius(), SQUIRCLE, ArtistPage, CollectionPage, GenrePage, NavContext, NavValue, Page (+11 more)

### Community 71 - "JankMonitor.tsx"
Cohesion: 0.16
Nodes (21): beginMotion(), heapMB(), JankMonitor(), jsTick(), M, marks, P, perfFlush() (+13 more)

### Community 72 - "RoomCoverPicker.tsx"
Cohesion: 0.15
Nodes (19): popupFill(), albumItems(), CARD_IN, Item, pickRoomFile(), playlistItems(), RoomCoverPicker(), close() (+11 more)

### Community 73 - "i18n/index.ts"
Cohesion: 0.13
Nodes (18): fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb(), subs, TABLES (+10 more)

### Community 74 - "kit.tsx"
Cohesion: 0.13
Nodes (18): face(), DOT_D, DOT_L, DotPal, OB, styles, Vinyl(), styles (+10 more)

### Community 75 - "SwipeBack.tsx"
Cohesion: 0.15
Nodes (18): release(), endMotion(), endMotionAny(), MotionCache(), setSliding(), usePageSliding(), BackContext, EnteredContext (+10 more)

### Community 76 - "GenreScreen.tsx"
Cohesion: 0.15
Nodes (18): prefetchThumbs(), cacheSet(), checkNetwork(), isOnline(), listeners, PROBES, schedule(), set() (+10 more)

### Community 77 - "sleepTimer.ts"
Cohesion: 0.18
Nodes (20): at(), clock(), SleepPage(), liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer(), emit() (+12 more)

### Community 78 - "HomeScreen"
Cohesion: 0.13
Nodes (17): feedKey(), useFeed(), HomeSwitcher(), pick(), Prof(), registerBenchScroll(), onHomeReselect(), CommunityEmpty() (+9 more)

### Community 79 - "Popup.tsx"
Cohesion: 0.13
Nodes (19): Btn, clear(), middle(), PATCH, Piece(), PopCovers(), PopHero(), PopLook (+11 more)

### Community 80 - "useScreenSize"
Cohesion: 0.30
Nodes (22): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+14 more)

### Community 81 - "applog.ts"
Cohesion: 0.17
Nodes (21): activeAt, chunkKey(), clearLog(), crumbs, dayOf(), load(), loadDays(), markCrash() (+13 more)

### Community 82 - "LogScreen"
Cohesion: 0.12
Nodes (15): DayMeta, fmtTime(), logToText(), pad(), Badges(), LogCalendar(), LogDayList(), Props (+7 more)

### Community 83 - "AppGateLock.tsx"
Cohesion: 0.17
Nodes (18): supabase, AppGateLock(), styles, appBuildNumber(), channelName(), check(), GateState, getState() (+10 more)

### Community 84 - "ref_shopify_react_native_skia"
Cohesion: 0.18
Nodes (15): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+7 more)

### Community 85 - "collection.ts"
Cohesion: 0.15
Nodes (15): fx(), Globe, Props, RECTS, TEX_SCALE, buildPlaces(), CAPACITY, collectionCount() (+7 more)

### Community 86 - "Room.tsx"
Cohesion: 0.18
Nodes (20): FOOT_H, PAGE_H, AG, APath, back(), floor(), isHex(), Mic (+12 more)

### Community 87 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (17): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+9 more)

### Community 88 - "vibrate.ts"
Cohesion: 0.13
Nodes (18): create(), toggle(), longPress(), toggle(), follow(), open(), apply(), impactAsync() (+10 more)

### Community 89 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 90 - "HomeBento.tsx"
Cohesion: 0.20
Nodes (17): HOME_TAB_ORDER, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+9 more)

### Community 91 - "backup.ts"
Cohesion: 0.21
Nodes (19): CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor() (+11 more)

### Community 92 - "engineOn"
Cohesion: 0.26
Nodes (19): alone(), applyEq(), cancelDip(), catchUp(), engineOn(), engineSetMode(), engineSetReverb(), engineSetSpeed() (+11 more)

### Community 93 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 94 - "AppleDock"
Cohesion: 0.13
Nodes (13): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), MiniLine(), DOCK_SPRING (+5 more)

### Community 95 - "LogScreen.tsx"
Cohesion: 0.13
Nodes (17): KEEP_DAYS, LogTag, ALL_ON, Flags, flags, resetVinylFlags(), safeGet(), setVinylFlag() (+9 more)

### Community 96 - "ThemeShelf.tsx"
Cohesion: 0.11
Nodes (3): Card, SHELF, Style

### Community 97 - "homeData.ts"
Cohesion: 0.18
Nodes (14): ArtistRef, charts(), loadTrending(), loadTrendingIn(), RANGE_MATCH, remote, TTL, loadTrendingSummed() (+6 more)

### Community 98 - "Alex.tsx"
Cohesion: 0.18
Nodes (13): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+5 more)

### Community 99 - "MyCollectionScreen.tsx"
Cohesion: 0.22
Nodes (16): showToast(), addToCollection(), collectionHas(), getCollection(), read(), removeFromCollection(), songOf(), swapPlaces() (+8 more)

### Community 100 - "deviceReport.ts"
Cohesion: 0.25
Nodes (16): getDayLines(), listLogDays(), DayHealth, installDeviceReport(), reportDevice(), sb(), summariseDay(), copyDay() (+8 more)

### Community 101 - "AuthScreen"
Cohesion: 0.20
Nodes (18): cleanUsername(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), forgot(), google() (+10 more)

### Community 102 - "AppBackground.tsx"
Cohesion: 0.22
Nodes (10): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground() (+2 more)

### Community 103 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 104 - "GlassLayer.tsx"
Cohesion: 0.18
Nodes (15): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+7 more)

### Community 105 - "ToonSnow.tsx"
Cohesion: 0.18
Nodes (14): FallingFlake, FallingSnow(), Flake(), LAYERS, rng(), SnowCap, snowCapPath(), styles (+6 more)

### Community 106 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Attachment, Author, createPost(), deletePost(), isServerId(), key() (+7 more)

### Community 107 - "look.ts"
Cohesion: 0.19
Nodes (8): bar(), DeckLook, deckLook(), hsl(), hueOf(), Airplay, airplay(), Route

### Community 108 - "touchWatch.ts"
Cohesion: 0.16
Nodes (15): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+7 more)

### Community 109 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 110 - "lastThumb"
Cohesion: 0.21
Nodes (15): albumPlaylistId(), allButOne(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard() (+7 more)

### Community 111 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 112 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 113 - "GlobeTexture"
Cohesion: 0.26
Nodes (7): GlobeTexture, hsl(), hueOf(), text(), CollectionItem, itemKey(), Place

### Community 114 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 115 - "recommend.ts"
Cohesion: 0.18
Nodes (14): artistKey(), GENRE_QUERY, genreCache, genreQuery(), genreSongs(), noteListen(), radioCache, sessionArtistSkips (+6 more)

### Community 116 - "MyCollectionScreen"
Cohesion: 0.18
Nodes (12): h(), hapticPress(), hapticSnap(), haptic(), open(), onBubbleHold(), trackOf(), MyCollectionScreen() (+4 more)

### Community 117 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 118 - "CardDeck.tsx"
Cohesion: 0.20
Nodes (10): Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), Props, SPRING (+2 more)

### Community 119 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 120 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 121 - "AppUpdater.tsx"
Cohesion: 0.21
Nodes (9): AppUpdater(), musicBusy(), stopMusic(), blackBox(), flushLog(), installAppLog(), wrap(), safeJson() (+1 more)

### Community 122 - "AlexFlat.tsx"
Cohesion: 0.22
Nodes (9): Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze() (+1 more)

### Community 123 - "Lens.tsx"
Cohesion: 0.22
Nodes (10): useGlassLayer(), getEffect(), Lens(), lensAvailable(), PEAK, LensLook, lensPeak(), Ctx (+2 more)

### Community 124 - "AlexScreen.tsx"
Cohesion: 0.15
Nodes (12): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid, setAlexLook(), pick() (+4 more)

### Community 125 - "coverGradient.ts"
Cohesion: 0.28
Nodes (11): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), gradientOf(), palette() (+3 more)

### Community 126 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 127 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 128 - "crashReports.ts"
Cohesion: 0.21
Nodes (8): AFFECTED, installedNativeVersion(), UpdateNotice(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), initSentry()

### Community 129 - "AlexBubble.tsx"
Cohesion: 0.27
Nodes (10): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, Zzz() (+2 more)

### Community 130 - "Cassette.tsx"
Cohesion: 0.24
Nodes (11): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+3 more)

### Community 131 - "SkinFill.tsx"
Cohesion: 0.29
Nodes (8): countLiveBlur(), HazeFill(), SkinFill(), SkinKind, Foot(), ToonBlock(), PressScaleCtx, TOON_SINK

### Community 132 - "motion.ts"
Cohesion: 0.20
Nodes (8): styles, DUR, EASE_OUT, EASE_SHEET, popIn(), SPRING_FLICK, SPRING_SETTLE, timing

### Community 133 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 134 - "blackbox.ts"
Cohesion: 0.27
Nodes (10): getLog(), LogLine, blackBoxSnapshot(), DAILY, lastSent, reportPreviousRun(), SAMPLE_RATE, scrubLog() (+2 more)

### Community 135 - "getBrowseSession"
Cohesion: 0.25
Nodes (11): getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getYTLyrics(), rawShelves() (+3 more)

### Community 136 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 137 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 138 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 139 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 140 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 141 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 142 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 143 - "a11y.ts"
Cohesion: 0.32
Nodes (6): useBubbleSkin(), start(), state, subs, subscribe(), useGlassA11y()

### Community 144 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 145 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 146 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 147 - "sharedSync.ts"
Cohesion: 0.57
Nodes (6): COVERS(), coverUrl(), HASHES(), hashOf(), sb(), syncSharedPlaylists()

### Community 148 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 149 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 151 - "buildChain"
Cohesion: 0.33
Nodes (4): buildChain(), impulse(), makeImpulse(), roomImpulse()

### Community 152 - "CreateRoomScreen"
Cohesion: 0.47
Nodes (6): CreateRoomScreen(), copyCode(), label(), pickFile(), pickPhoto(), setBgPick()

### Community 153 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 155 - "ThemeArt.tsx"
Cohesion: 0.67
Nodes (3): flake(), ThemeArt(), face()

### Community 156 - "historyPause.ts"
Cohesion: 0.67
Nodes (3): apply(), listeners, setHistoryPaused()

### Community 157 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 158 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 159 - "setAppIcon"
Cohesion: 0.67
Nodes (3): applyOnLeave(), nativeIcon(), setAppIcon()

## Knowledge Gaps
- **11 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `LibraryScreen.tsx`, `HaloPlayer.tsx`, `kvGet`, `NowPlayingScreen.tsx`, `AppleDock.tsx`, `useTheme`, `currentAccount`, `AccountDrawer.tsx`, `SmartImage`, `community.ts`, `ActionSheet.tsx`, `VinylPlayer.tsx`, `FireplacePlayer.tsx`, `ref_react_native`, `SearchScreen.tsx`, `useT`, `Flow.tsx`, `FloatingDock.tsx`, `LookStep.tsx`, `SettingsScreen.tsx`, `SearchDiscover.tsx`, `LoopPost.tsx`, `FrostFill`, `PostCard.tsx`, `ref_react`, `BeachPlayer.tsx`, `skin.ts`, `DeckSheet.tsx`, `PopKit.tsx`, `CollectionScreen.tsx`, `Tap`, `QueueSheet.tsx`, `kvSet`, `SectionScreen.tsx`, `RoomsPanel.tsx`, `LyricsView.tsx`, `SupportScreen.tsx`, `SpaceLyrics.tsx`, `ProfileHeroCard.tsx`, `pages.tsx`, `PostComposer.tsx`, `RoomScreen.tsx`, `CountryPicker.tsx`, `Nav.tsx`, `RoomCoverPicker.tsx`, `i18n/index.ts`, `kit.tsx`, `GenreScreen.tsx`, `sleepTimer.ts`, `HomeScreen`, `Popup.tsx`, `LogScreen`, `AppGateLock.tsx`, `ReactButton.tsx`, `HomeBento.tsx`, `AppleDock`, `LogScreen.tsx`, `ThemeShelf.tsx`, `MyCollectionScreen.tsx`, `AuthScreen`, `look.ts`, `MyCollectionScreen`, `CardDeck.tsx`, `AlexScreen.tsx`, `AlexBubble.tsx`, `Cassette.tsx`, `motion.ts`, `AppIconScreen.tsx`, `CoverCropper`, `AppIconScreen`, `CreateRoomScreen`?**
  _High betweenness centrality (0.078) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.0691358024691358 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `WrapScreen.tsx`, `ThemeProvider.tsx`, `LibraryScreen.tsx`, `HaloPlayer.tsx`, `kvGet`, `NowPlayingScreen.tsx`, `AppleDock.tsx`, `currentAccount`, `AccountDrawer.tsx`, `SmartImage`, `community.ts`, `ActionSheet.tsx`, `ref_react_native`, `SearchScreen.tsx`, `useT`, `Flow.tsx`, `FloatingDock.tsx`, `LookStep.tsx`, `SettingsScreen.tsx`, `SearchDiscover.tsx`, `LoopPost.tsx`, `FrostFill`, `PostCard.tsx`, `ref_react`, `skin.ts`, `Glass.tsx`, `DeckSheet.tsx`, `PopKit.tsx`, `CollectionScreen.tsx`, `Tap`, `QueueSheet.tsx`, `Ambient.tsx`, `PlayerTransition.tsx`, `SectionScreen.tsx`, `RoomsPanel.tsx`, `PlayerProvider.tsx`, `SupportScreen.tsx`, `ProfileHeroCard.tsx`, `PostComposer.tsx`, `RoomScreen.tsx`, `CountryPicker.tsx`, `MiniPlayer.tsx`, `Nav.tsx`, `RoomCoverPicker.tsx`, `i18n/index.ts`, `kit.tsx`, `SwipeBack.tsx`, `GenreScreen.tsx`, `HomeScreen`, `Popup.tsx`, `useScreenSize`, `LogScreen`, `AppGateLock.tsx`, `ref_shopify_react_native_skia`, `Reorderable.tsx`, `HomeBento.tsx`, `AppleDock`, `LogScreen.tsx`, `ThemeShelf.tsx`, `MyCollectionScreen.tsx`, `AppBackground.tsx`, `MyCollectionScreen`, `CardDeck.tsx`, `AlexScreen.tsx`, `ThemeTransition.tsx`, `AlexBubble.tsx`, `motion.ts`, `AppIconScreen.tsx`, `a11y.ts`, `CoverCropper`, `AppIconScreen`, `CreateRoomScreen`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `ThemeProvider.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.051582278481012656 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `WrapScreen.tsx`, `ThemeProvider.tsx`, `LibraryScreen.tsx`, `kvGet`, `NowPlayingScreen.tsx`, `useTheme`, `spotifyImport.ts`, `fxEngine.ts`, `appIcons.ts`, `ActionSheet.tsx`, `VinylPlayer.tsx`, `FireplacePlayer.tsx`, `db.ts`, `useT`, `FloatingDock.tsx`, `LookStep.tsx`, `SettingsScreen.tsx`, `SearchDiscover.tsx`, `LoopPost.tsx`, `FrostFill`, `Glass.tsx`, `DeckSheet.tsx`, `Tap`, `downloads.ts`, `kvSet`, `coverTint.ts`, `RoomsPanel.tsx`, `flog`, `LyricsView.tsx`, `SupportScreen.tsx`, `ytmusic.ts`, `perfFlags.ts`, `MiniPlayer.tsx`, `JankMonitor.tsx`, `i18n/index.ts`, `kit.tsx`, `SwipeBack.tsx`, `GenreScreen.tsx`, `HomeScreen`, `applog.ts`, `AppGateLock.tsx`, `backup.ts`, `LogScreen.tsx`, `deviceReport.ts`, `GlassLayer.tsx`, `touchWatch.ts`, `FileCache`, `lastThumb`, `recommend.ts`, `liquidEpoch.ts`, `AppUpdater.tsx`, `coverGradient.ts`, `crashReports.ts`, `AlexBubble.tsx`, `getBrowseSession`, `zing.ts`, `ref_react_native_async_storage_async_storage`, `setAppIcon`?**
  _High betweenness centrality (0.041) - this node is a cross-community bridge._
- **Should `frameLayers.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.02631578947368421 - nodes in this community are weakly interconnected._
- **Should `LibraryScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.03739355794150315 - nodes in this community are weakly interconnected._