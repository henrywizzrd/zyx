# Graph Report - code  (2026-12-23)

## Corpus Check
- 326 files · ~445,118 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4204 nodes · 14926 edges · 157 communities (142 shown, 15 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 111 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Text
- HomeScreen.tsx
- AppleDock.tsx
- appIcons.ts
- WrapScreen.tsx
- FloatingDock.tsx
- kit.tsx
- ref_react_native
- ThemeProvider.tsx
- spotifyImport.ts
- ThemeStudioScreen.tsx
- SmartImage
- SearchScreen.tsx
- alex.ts
- PlayerProvider.tsx
- kvSet
- NowPlayingScreen.tsx
- db.ts
- ref_react
- fxEngine.ts
- AudioModeSheet.tsx
- kvGet
- QueueSheet.tsx
- BeachPlayer.tsx
- 015_music_rooms.sql
- LibraryScreen.tsx
- log
- FireplacePlayer.tsx
- useContentInsets
- Flow.tsx
- ActionSheet.tsx
- VinylPlayer.tsx
- alexBrain.ts
- FramePlayer.tsx
- frames.ts
- audio
- CollectionScreen.tsx
- SettingsScreen.tsx
- RoomCoverPicker.tsx
- PostCard.tsx
- ToonSnow.tsx
- public.profiles
- RoomsPanel.tsx
- downloads.ts
- skin.ts
- audioPlayer.ts
- ProfileHeroCard.tsx
- perfFlags.ts
- applog.ts
- QrSheet.tsx
- profile.ts
- LyricsView.tsx
- HaloPlayer.tsx
- Track
- community.ts
- EditProfileScreen.tsx
- CreateRoomScreen.tsx
- HomeScreen
- PlayerTransition.tsx
- GlassLayer.tsx
- Ambient.tsx
- i18n/index.ts
- coverTint.ts
- ytmusic.ts
- AvatarFrame.tsx
- currentAccount
- EffectOverlay.tsx
- SupportScreen.tsx
- RoomPopups.tsx
- SwipeBack.tsx
- MyCollectionScreen.tsx
- lyrics.ts
- JankMonitor.tsx
- RoomScreen.tsx
- ref_shopify_react_native_skia
- blurLevel.ts
- FrostFill
- ReactButton.tsx
- useScreenSize
- deviceReport.ts
- LogScreen.tsx
- NotificationsScreen
- fonts.ts
- shareLink.ts
- getBrowseSession
- appGate.ts
- HomeBento.tsx
- trending-sync/index.ts
- CardDeck.tsx
- backup.ts
- AppBackground.tsx
- ThemeShelf.tsx
- EqualizerPanel.tsx
- LoopPost.tsx
- SpaceLyrics.tsx
- lab-publish.js
- Alex.tsx
- SearchDiscover.tsx
- collection.ts
- sleepTimer.ts
- FileCache
- public.note_player_wanted
- player-cache.mjs
- Globe.tsx
- GlobeTexture
- presence.ts
- AlexScreen.tsx
- 001_init.sql
- 020_notifications.sql
- AccountDrawer
- FollowRow.tsx
- liquidEpoch.ts
- public
- images.ts
- ThemeTransition.tsx
- AlexBubble.tsx
- AlexFlat.tsx
- HallPanel.tsx
- UserScreen.tsx
- blackbox.ts
- Nav.tsx
- ref_fs
- walk
- homeEvents.ts
- ref_react_native_async_storage_async_storage
- android-signing.js
- leaves.ts
- motion.ts
- android-release-tuning.js
- UpdateNotice.tsx
- CoverCropper
- readPosts.ts
- lab-prune.js
- emitPostPatch
- alexEyes.ts
- searchMusic
- FxSource
- VinylProps
- scenes.ts
- snowflakes.ts
- public.post_rows
- GlobeHandle
- Bridge
- build-number.js
- Props
- ScreenSize.tsx
- Props
- 007_trending.sql
- 014_donations.sql
- PlayerItem
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 350 edges
2. `useTheme()` - 305 edges
3. `Tap()` - 266 edges
4. `useT()` - 224 edges
5. `log()` - 155 edges
6. `kvSet()` - 99 edges
7. `SmartImage()` - 97 edges
8. `kvGet()` - 94 edges
9. `useNav()` - 91 edges
10. `LibraryScreen()` - 87 edges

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

## Communities (157 total, 15 thin omitted)

### Community 0 - "Text"
Cohesion: 0.06
Nodes (98): ActionRow(), titleBar(), ChipsRow(), InputBody(), AlexPopup(), AppGateLock(), styles, OutputChip() (+90 more)

### Community 1 - "HomeScreen.tsx"
Cohesion: 0.06
Nodes (79): play(), EdgeFade(), MaskedView, loadTaste(), SearchFocus(), styles, getRecent(), getTopArtists() (+71 more)

### Community 2 - "AppleDock.tsx"
Cohesion: 0.04
Nodes (68): AM, amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI() (+60 more)

### Community 3 - "appIcons.ts"
Cohesion: 0.03
Nodes (24): APP_ICONS, AppIcon, appIconPending(), applyOnLeave(), currentAppIcon(), native, nativeIcon(), NativeIcons (+16 more)

### Community 4 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (78): artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf(), closeWrap(), Cloud() (+70 more)

### Community 6 - "FloatingDock.tsx"
Cohesion: 0.05
Nodes (60): DropPreview(), DockIcon(), FloatingDock(), ICONS, Origin, styles, withAlpha(), solidShadow() (+52 more)

### Community 7 - "kit.tsx"
Cohesion: 0.06
Nodes (61): hapticTick(), AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES (+53 more)

### Community 8 - "ref_react_native"
Cohesion: 0.06
Nodes (55): AG, AppleGlass(), useGlassBackdrop(), countLiveBlur(), BlurTargetCtx, InsideBlurTargetCtx, EDGE, GlassFill() (+47 more)

### Community 9 - "ThemeProvider.tsx"
Cohesion: 0.05
Nodes (58): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), migrateMaterial(), outline(), RoomTicket(), isAccentId() (+50 more)

### Community 10 - "spotifyImport.ts"
Cohesion: 0.05
Nodes (61): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+53 more)

### Community 11 - "ThemeStudioScreen.tsx"
Cohesion: 0.07
Nodes (49): GLASS_MATERIALS, GLASS_TYPES, GlassMaterial, LensLook, LensMaterial, lensPeak(), LensRim, flake() (+41 more)

### Community 12 - "SmartImage"
Cohesion: 0.09
Nodes (41): Cover(), SmartImage(), GlassScroll(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager() (+33 more)

### Community 13 - "SearchScreen.tsx"
Cohesion: 0.07
Nodes (48): prefetchThumbs(), OfflineBanner(), HEADER_GAP, HEADER_H, checkNetwork(), useBackOnline(), useOffline(), cachedGenre() (+40 more)

### Community 14 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 15 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (46): bigThumb(), bgStats, PlayContext, localUri(), isOnline(), listeners, PROBES, schedule() (+38 more)

### Community 16 - "kvSet"
Cohesion: 0.09
Nodes (48): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+40 more)

### Community 17 - "NowPlayingScreen.tsx"
Cohesion: 0.07
Nodes (42): useSheetOpen(), useBounce(), crumb(), ClassicNowPlaying(), controlRow(), controls(), matSide(), CtlBtn() (+34 more)

### Community 18 - "db.ts"
Cohesion: 0.08
Nodes (47): addToPlaylist(), changed(), ContextKind, DB, deletePlaylist(), getArtistListening(), getHoursThisMonth(), getListeningStreak() (+39 more)

### Community 19 - "ref_react"
Cohesion: 0.07
Nodes (27): CenterItem, styles, CropRect, SPRING, styles, SPRING, GlassNow(), hasAppleGlass (+19 more)

### Community 20 - "fxEngine.ts"
Cohesion: 0.05
Nodes (41): Api, Buf, buildChain(), buildEq(), cacheDir(), chainKey(), Ctx, eq (+33 more)

### Community 21 - "AudioModeSheet.tsx"
Cohesion: 0.08
Nodes (38): SheetColors, Airplay, airplay(), AudioModeHost(), MenuPop(), openAudioMode(), Piece(), PRESETS (+30 more)

### Community 22 - "kvGet"
Cohesion: 0.08
Nodes (42): AlexButton(), AlexMessageHost(), dismiss(), end(), play(), close(), emit(), Kind (+34 more)

### Community 23 - "QueueSheet.tsx"
Cohesion: 0.07
Nodes (32): DarkGlass(), computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), MaskedView (+24 more)

### Community 24 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (39): CloseZone(), usePlayerTransition(), QueueSheet, useSoundSheet(), useFxMode(), useFxSpeed(), BeachScene, buildBeach() (+31 more)

### Community 25 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 26 - "LibraryScreen.tsx"
Cohesion: 0.06
Nodes (35): TOON_GAP, ProfileTab, openMyQr(), sheet(), dismissPublicSwitchNotice(), setOnlyDownloaded(), DOWNLOADS_BG, Entry (+27 more)

### Community 27 - "log"
Cohesion: 0.12
Nodes (42): open(), open(), myPosition(), RoomSync(), Sync(), log(), Active, activeSubs (+34 more)

### Community 28 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (33): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+25 more)

### Community 29 - "useContentInsets"
Cohesion: 0.12
Nodes (33): useContentInsets(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), Seg(), styles (+25 more)

### Community 30 - "Flow.tsx"
Cohesion: 0.14
Nodes (37): TextInput(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout() (+29 more)

### Community 31 - "ActionSheet.tsx"
Cohesion: 0.07
Nodes (27): ActionSheetProvider(), goArtist(), renderBody(), songActions(), BentoTile(), Colors, Content, Ctx (+19 more)

### Community 32 - "VinylPlayer.tsx"
Cohesion: 0.11
Nodes (37): markRender(), useVinylFlags(), useProgress(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver (+29 more)

### Community 33 - "alexBrain.ts"
Cohesion: 0.09
Nodes (34): CountryPicker(), choose(), fold(), styles, AlexPhase, BASE_EN, BASE_VI, baseFor() (+26 more)

### Community 34 - "FramePlayer.tsx"
Cohesion: 0.10
Nodes (33): Backdrop, css(), EASY, fmt(), FrameNowPlaying(), small(), tile(), Hsl (+25 more)

### Community 35 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 36 - "audio"
Cohesion: 0.15
Nodes (33): AppUpdater(), musicBusy(), stopMusic(), audio(), applyEq(), applyMode(), bufferSource(), catchUp() (+25 more)

### Community 37 - "CollectionScreen.tsx"
Cohesion: 0.09
Nodes (30): FadeBottom(), MaskedView, DotMark(), Stagger(), StretchyBg(), styles, useStretchScroll(), fetchSharedPlaylist() (+22 more)

### Community 38 - "SettingsScreen.tsx"
Cohesion: 0.10
Nodes (27): useRenderProbe(), cleanTag(), ProfileEditSheet(), EnterFrom, noteOrientation(), useRotateEnter(), SplitPane(), useSession() (+19 more)

### Community 39 - "RoomCoverPicker.tsx"
Cohesion: 0.09
Nodes (30): popupFill(), myTracks(), albumItems(), CARD_IN, Item, pickRoomFile(), playlistItems(), RoomCoverPicker() (+22 more)

### Community 40 - "PostCard.tsx"
Cohesion: 0.10
Nodes (28): useActionSheet(), CommentsPopup(), InlineComments(), like(), row(), AttachmentCard(), AttachThumb(), PostCard() (+20 more)

### Community 41 - "ToonSnow.tsx"
Cohesion: 0.10
Nodes (30): FallingFlake, FallingSnow(), Flake(), LAYERS, rng(), SnowCap, snowCapPath(), styles (+22 more)

### Community 42 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 43 - "RoomsPanel.tsx"
Cohesion: 0.11
Nodes (29): Avatar(), PopInput(), fmtCount(), HostChip(), follow(), LIVE_RED, LiveArt(), LiveBadge() (+21 more)

### Community 44 - "downloads.ts"
Cohesion: 0.12
Nodes (32): getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey(), dir() (+24 more)

### Community 45 - "skin.ts"
Cohesion: 0.08
Nodes (25): circle, HEADER_SIDE, HeaderCircle(), MaskedView, ScrollEdge(), StatusVeil(), styles, usePal() (+17 more)

### Community 46 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (24): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+16 more)

### Community 47 - "ProfileHeroCard.tsx"
Cohesion: 0.11
Nodes (27): Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh(), Inside() (+19 more)

### Community 48 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 49 - "applog.ts"
Cohesion: 0.13
Nodes (30): activeAt, blackBox(), chunkKey(), clearLog(), crumbs, dayOf(), flushLog(), fmtTime() (+22 more)

### Community 50 - "QrSheet.tsx"
Cohesion: 0.08
Nodes (21): Cam, cam(), QrScannerHost(), styles, subs, useOpen(), QrCard(), add() (+13 more)

### Community 51 - "profile.ts"
Cohesion: 0.14
Nodes (27): copyIntoApp(), deleteAppFile(), rebaseAppFile(), CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile() (+19 more)

### Community 52 - "LyricsView.tsx"
Cohesion: 0.11
Nodes (29): HeavyContext, LIGHT_OPEN, useHeavyReady(), buildRows(), currentIndex(), DIM, inkA(), InkCtx (+21 more)

### Community 53 - "HaloPlayer.tsx"
Cohesion: 0.09
Nodes (23): usePlayerActive(), Slider(), set(), ACircle, APath, DotGrid(), fmt(), HALO_BGS (+15 more)

### Community 54 - "Track"
Cohesion: 0.09
Nodes (29): cacheGet(), HeardItem, ListenStats, publicSwitchNotice(), Taste, WrapData, isDownloaded(), fillKept() (+21 more)

### Community 55 - "community.ts"
Cohesion: 0.15
Nodes (28): load(), remove(), send(), styles, alexReact(), addComment(), addReply(), coverCache (+20 more)

### Community 56 - "EditProfileScreen.tsx"
Cohesion: 0.17
Nodes (24): AvatarFrame(), Count(), DOT_RED(), useFrame(), BORDER_COLORS, RingAvatar(), StreakAvatar(), styles (+16 more)

### Community 57 - "CreateRoomScreen.tsx"
Cohesion: 0.13
Nodes (23): CreateRoomPopup(), create(), label(), myPlaylists(), AVATAR_COLORS, canCopy(), CloseIcon(), colorFor() (+15 more)

### Community 58 - "HomeScreen"
Cohesion: 0.08
Nodes (21): useDockCollapse(), HomeSwitcher(), Prof(), TabHeader(), registerBenchScroll(), onHomeReselect(), openLibraryPlaylists(), EditHome() (+13 more)

### Community 59 - "PlayerTransition.tsx"
Cohesion: 0.09
Nodes (23): Freeze(), Pending, Suspender(), ArtSlab(), GlassInside(), MaskedView, NoLens(), ActiveContext (+15 more)

### Community 60 - "GlassLayer.tsx"
Cohesion: 0.11
Nodes (22): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+14 more)

### Community 61 - "Ambient.tsx"
Cohesion: 0.09
Nodes (25): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+17 more)

### Community 62 - "i18n/index.ts"
Cohesion: 0.11
Nodes (23): DOT_WELL_DARK, drawerDim, drawerShift, Icon, openAccountDrawer(), pushSubs, styles, subs (+15 more)

### Community 63 - "coverTint.ts"
Cohesion: 0.12
Nodes (23): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+15 more)

### Community 64 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 65 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (24): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+16 more)

### Community 66 - "currentAccount"
Cohesion: 0.18
Nodes (22): ComposerHost(), composerListeners, entryToAttach(), post(), styles, trackToAttach(), onCode(), currentAccount() (+14 more)

### Community 67 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 68 - "SupportScreen.tsx"
Cohesion: 0.13
Nodes (19): build(), Donation, fetchFunding(), Funding, Milestone, num(), opt(), readFundingCache() (+11 more)

### Community 69 - "RoomPopups.tsx"
Cohesion: 0.17
Nodes (21): alpha(), CoverBox(), FloatPopup(), PopButton(), PopCard(), inner(), PopupHeader(), ChatPanel() (+13 more)

### Community 70 - "SwipeBack.tsx"
Cohesion: 0.14
Nodes (19): release(), beginMotion(), endMotion(), endMotionAny(), jsTick(), MotionCache(), setSliding(), BackContext (+11 more)

### Community 71 - "MyCollectionScreen.tsx"
Cohesion: 0.16
Nodes (20): h(), hapticPress(), hapticSnap(), BlurView(), landDockStrip(), haptic(), open(), onBubbleHold() (+12 more)

### Community 72 - "lyrics.ts"
Cohesion: 0.16
Nodes (18): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+10 more)

### Community 73 - "JankMonitor.tsx"
Cohesion: 0.17
Nodes (19): heapMB(), JankMonitor(), M, marks, P, perfFlush(), recent(), report() (+11 more)

### Community 74 - "RoomScreen.tsx"
Cohesion: 0.14
Nodes (19): hostControl(), roomPlaylistTracks(), CoverRing(), FloatingEmoji(), fmtTime(), ListenerPlaylist(), ListenerQueue(), LiveDot() (+11 more)

### Community 75 - "ref_shopify_react_native_skia"
Cohesion: 0.20
Nodes (15): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useCoverTint() (+7 more)

### Community 76 - "blurLevel.ts"
Cohesion: 0.14
Nodes (20): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, FRESH, HAS_LIVE_BLUR (+12 more)

### Community 77 - "FrostFill"
Cohesion: 0.19
Nodes (19): FrostFill(), ToonBadge(), DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview() (+11 more)

### Community 78 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 79 - "useScreenSize"
Cohesion: 0.31
Nodes (21): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+13 more)

### Community 80 - "deviceReport.ts"
Cohesion: 0.20
Nodes (18): DayMeta, getDayLines(), crashReportsOn(), subs, DayHealth, installDeviceReport(), reportDevice(), summariseDay() (+10 more)

### Community 81 - "LogScreen.tsx"
Cohesion: 0.11
Nodes (18): KEEP_DAYS, LogLine, LogTag, isStableBuild(), ALL_ON, Flags, flags, resetVinylFlags() (+10 more)

### Community 82 - "NotificationsScreen"
Cohesion: 0.15
Nodes (19): fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb(), startNotificationWatch(), subs (+11 more)

### Community 83 - "fonts.ts"
Cohesion: 0.10
Nodes (8): DISPLAY_FONT, epochSubs, fontEpoch, HAND_FONT, loadFonts(), NO_FONT, POP_FONT, waiting

### Community 84 - "shareLink.ts"
Cohesion: 0.19
Nodes (17): findSharedPlaylist(), getDownloadedTracks(), getPlaylist(), getPlaylistTracks(), setPlaylistPublic(), COVERS(), coverUrl(), HASHES() (+9 more)

### Community 85 - "getBrowseSession"
Cohesion: 0.17
Nodes (20): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getCollection(), getExploreShelves() (+12 more)

### Community 86 - "appGate.ts"
Cohesion: 0.15
Nodes (15): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, OPEN (+7 more)

### Community 87 - "HomeBento.tsx"
Cohesion: 0.21
Nodes (15): HOME_TAB_ORDER, HomeTabId, styles, TabIcon(), TABS, EASE, Icon(), KEY (+7 more)

### Community 88 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 89 - "CardDeck.tsx"
Cohesion: 0.16
Nodes (18): CardDeck(), Deck(), goTo(), settle(), DeckItem, mod(), SPRING, styles (+10 more)

### Community 90 - "backup.ts"
Cohesion: 0.23
Nodes (18): CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor() (+10 more)

### Community 91 - "AppBackground.tsx"
Cohesion: 0.21
Nodes (11): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground() (+3 more)

### Community 92 - "ThemeShelf.tsx"
Cohesion: 0.12
Nodes (4): Card, SHELF, Style, ThemeShelf()

### Community 93 - "EqualizerPanel.tsx"
Cohesion: 0.18
Nodes (16): BandZone(), set(), EqualizerPanel(), hz(), styles, tick(), EQ_FREQS, EQ_MAX (+8 more)

### Community 94 - "LoopPost.tsx"
Cohesion: 0.13
Nodes (14): cache, InlineHandle, styles, BoldIcon(), BURST_IN, COUNT_IN, MaskView, notchPath() (+6 more)

### Community 95 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 96 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 97 - "Alex.tsx"
Cohesion: 0.21
Nodes (13): Alex(), AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook (+5 more)

### Community 98 - "SearchDiscover.tsx"
Cohesion: 0.15
Nodes (11): Discover, Item, styles, Tab, TABS, useDiscover(), RAIL_W, styles (+3 more)

### Community 99 - "collection.ts"
Cohesion: 0.21
Nodes (15): addToCollection(), buildPlaces(), CAPACITY, collectionCount(), collectionHas(), CollectionList, CollectionSong, getCollection() (+7 more)

### Community 100 - "sleepTimer.ts"
Cohesion: 0.28
Nodes (14): pickSleep(), PRESETS, useSleepTimerSheet(), cancelSleepTimer(), emit(), getSleepTimer(), setFade(), setSleepTimer() (+6 more)

### Community 101 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 102 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 103 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 104 - "Globe.tsx"
Cohesion: 0.19
Nodes (10): fx(), Globe, Props, RECTS, hsl(), TEX_SCALE, PLACE_GAP, PLACES (+2 more)

### Community 105 - "GlobeTexture"
Cohesion: 0.26
Nodes (6): GlobeTexture, hueOf(), text(), CollectionItem, itemKey(), Place

### Community 106 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 107 - "AlexScreen.tsx"
Cohesion: 0.14
Nodes (13): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexMood, AlexPalette, AlexSolid, setAlexLook() (+5 more)

### Community 108 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 109 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 110 - "AccountDrawer"
Cohesion: 0.23
Nodes (10): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+2 more)

### Community 111 - "FollowRow.tsx"
Cohesion: 0.19
Nodes (10): styles, Person, styles, rankPage(), score(), applyPatch(), Comment, onPostPatch() (+2 more)

### Community 112 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 113 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 114 - "images.ts"
Cohesion: 0.30
Nodes (9): pickRoomPhoto(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), pickProfileImage(), pick() (+1 more)

### Community 115 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 116 - "AlexBubble.tsx"
Cohesion: 0.26
Nodes (10): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+2 more)

### Community 117 - "AlexFlat.tsx"
Cohesion: 0.24
Nodes (8): Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze()

### Community 118 - "HallPanel.tsx"
Cohesion: 0.24
Nodes (9): HallPanel(), styles, tick(), Zone(), set(), HALL_KEYS, HallKey, setHallLevel() (+1 more)

### Community 119 - "UserScreen.tsx"
Cohesion: 0.21
Nodes (10): alpha(), SegmentSwitch(), add(), setFollow(), SharedPlaylist, MaskedView, styles, UserScreen() (+2 more)

### Community 120 - "blackbox.ts"
Cohesion: 0.29
Nodes (10): getLog(), logToText(), blackBoxSnapshot(), DAILY, lastSent, reportPreviousRun(), SAMPLE_RATE, scrubLog() (+2 more)

### Community 121 - "Nav.tsx"
Cohesion: 0.18
Nodes (9): ArtistPage, CollectionPage, GenrePage, NavContext, NavValue, SectionKind, SectionPage, StackContext (+1 more)

### Community 122 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 123 - "walk"
Cohesion: 0.24
Nodes (8): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), rawShelves(), walk(), txt()

### Community 124 - "homeEvents.ts"
Cohesion: 0.20
Nodes (6): libSubs, onLibraryPlaylists(), RequestableTab, shownSubs, subs, tabSubs

### Community 125 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 126 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 127 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 128 - "motion.ts"
Cohesion: 0.22
Nodes (7): DUR, EASE_IN_OUT, EASE_SHEET, popIn(), SPRING_FLICK, SPRING_SETTLE, timing

### Community 129 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 130 - "UpdateNotice.tsx"
Cohesion: 0.29
Nodes (5): AFFECTED, installedNativeVersion(), UpdateNotice(), setCrashReports(), initSentry()

### Community 131 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 132 - "readPosts.ts"
Cohesion: 0.43
Nodes (7): comment(), openPost(), isPostRead(), load(), markPostRead(), subs, usePostRead()

### Community 133 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 134 - "emitPostPatch"
Cohesion: 0.33
Nodes (7): load(), send(), like(), menu(), repost(), soon(), emitPostPatch()

### Community 135 - "alexEyes.ts"
Cohesion: 0.33
Nodes (5): Ctx, AlexReaction, AlexReactionEvent, alexScroll, subs

### Community 136 - "searchMusic"
Cohesion: 0.43
Nodes (6): allButOne(), collect(), searchFiltered(), searchMusic(), searchOnce(), topCard()

### Community 139 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 140 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 141 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 144 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 148 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 149 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **15 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `useTheme()` connect `Text` to `HomeScreen.tsx`, `AppleDock.tsx`, `appIcons.ts`, `WrapScreen.tsx`, `FloatingDock.tsx`, `kit.tsx`, `ref_react_native`, `ThemeProvider.tsx`, `ThemeStudioScreen.tsx`, `SmartImage`, `SearchScreen.tsx`, `PlayerProvider.tsx`, `NowPlayingScreen.tsx`, `ref_react`, `AudioModeSheet.tsx`, `kvGet`, `QueueSheet.tsx`, `LibraryScreen.tsx`, `useContentInsets`, `Flow.tsx`, `ActionSheet.tsx`, `alexBrain.ts`, `CollectionScreen.tsx`, `SettingsScreen.tsx`, `RoomCoverPicker.tsx`, `PostCard.tsx`, `ToonSnow.tsx`, `RoomsPanel.tsx`, `skin.ts`, `ProfileHeroCard.tsx`, `QrSheet.tsx`, `HaloPlayer.tsx`, `EditProfileScreen.tsx`, `CreateRoomScreen.tsx`, `HomeScreen`, `PlayerTransition.tsx`, `Ambient.tsx`, `i18n/index.ts`, `currentAccount`, `SupportScreen.tsx`, `RoomPopups.tsx`, `SwipeBack.tsx`, `MyCollectionScreen.tsx`, `RoomScreen.tsx`, `ref_shopify_react_native_skia`, `FrostFill`, `useScreenSize`, `LogScreen.tsx`, `NotificationsScreen`, `fonts.ts`, `HomeBento.tsx`, `CardDeck.tsx`, `AppBackground.tsx`, `ThemeShelf.tsx`, `LoopPost.tsx`, `Alex.tsx`, `SearchDiscover.tsx`, `AlexScreen.tsx`, `AccountDrawer`, `FollowRow.tsx`, `ThemeTransition.tsx`, `AlexBubble.tsx`, `UserScreen.tsx`, `CoverCropper`, `PlayerItem`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.05749385749385749 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `HomeScreen.tsx`, `AppleDock.tsx`, `appIcons.ts`, `FloatingDock.tsx`, `kit.tsx`, `ref_react_native`, `ThemeStudioScreen.tsx`, `SmartImage`, `SearchScreen.tsx`, `kvSet`, `NowPlayingScreen.tsx`, `ref_react`, `AudioModeSheet.tsx`, `kvGet`, `QueueSheet.tsx`, `BeachPlayer.tsx`, `LibraryScreen.tsx`, `FireplacePlayer.tsx`, `useContentInsets`, `Flow.tsx`, `ActionSheet.tsx`, `VinylPlayer.tsx`, `alexBrain.ts`, `FramePlayer.tsx`, `CollectionScreen.tsx`, `SettingsScreen.tsx`, `RoomCoverPicker.tsx`, `PostCard.tsx`, `ToonSnow.tsx`, `RoomsPanel.tsx`, `skin.ts`, `ProfileHeroCard.tsx`, `perfFlags.ts`, `QrSheet.tsx`, `LyricsView.tsx`, `HaloPlayer.tsx`, `community.ts`, `EditProfileScreen.tsx`, `CreateRoomScreen.tsx`, `HomeScreen`, `i18n/index.ts`, `currentAccount`, `SupportScreen.tsx`, `RoomPopups.tsx`, `MyCollectionScreen.tsx`, `RoomScreen.tsx`, `FrostFill`, `ReactButton.tsx`, `LogScreen.tsx`, `NotificationsScreen`, `HomeBento.tsx`, `CardDeck.tsx`, `ThemeShelf.tsx`, `EqualizerPanel.tsx`, `LoopPost.tsx`, `SpaceLyrics.tsx`, `Alex.tsx`, `SearchDiscover.tsx`, `AlexScreen.tsx`, `AccountDrawer`, `FollowRow.tsx`, `AlexBubble.tsx`, `HallPanel.tsx`, `UserScreen.tsx`, `CoverCropper`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.055757575757575756 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `Text`, `HomeScreen.tsx`, `appIcons.ts`, `WrapScreen.tsx`, `FloatingDock.tsx`, `kit.tsx`, `ref_react_native`, `ThemeProvider.tsx`, `spotifyImport.ts`, `PlayerProvider.tsx`, `kvSet`, `NowPlayingScreen.tsx`, `db.ts`, `fxEngine.ts`, `kvGet`, `LibraryScreen.tsx`, `useContentInsets`, `ActionSheet.tsx`, `VinylPlayer.tsx`, `alexBrain.ts`, `FramePlayer.tsx`, `audio`, `SettingsScreen.tsx`, `RoomsPanel.tsx`, `downloads.ts`, `perfFlags.ts`, `applog.ts`, `QrSheet.tsx`, `Track`, `community.ts`, `CreateRoomScreen.tsx`, `HomeScreen`, `GlassLayer.tsx`, `coverTint.ts`, `ytmusic.ts`, `SupportScreen.tsx`, `SwipeBack.tsx`, `lyrics.ts`, `JankMonitor.tsx`, `deviceReport.ts`, `LogScreen.tsx`, `NotificationsScreen`, `fonts.ts`, `getBrowseSession`, `appGate.ts`, `backup.ts`, `FileCache`, `liquidEpoch.ts`, `AlexBubble.tsx`, `ref_react_native_async_storage_async_storage`, `UpdateNotice.tsx`, `searchMusic`?**
  _High betweenness centrality (0.039) - this node is a cross-community bridge._
- **Should `AppleDock.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.04341164453524004 - nodes in this community are weakly interconnected._
- **Should `appIcons.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.03126792885829031 - nodes in this community are weakly interconnected._