# Graph Report - code  (2026-12-23)

## Corpus Check
- 321 files · ~439,949 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4127 nodes · 14636 edges · 158 communities (142 shown, 16 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 100 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- WrapScreen.tsx
- SectionScreen.tsx
- useTheme
- appIcons.ts
- MyCollectionScreen.tsx
- HaloPlayer.tsx
- alex.ts
- LogScreen.tsx
- ref_react_native_reanimated
- FloatingDock.tsx
- NowPlayingScreen.tsx
- ref_react_native
- Text
- layout.ts
- FireplacePlayer.tsx
- kvSet
- SearchScreen.tsx
- fxEngine.ts
- db.ts
- PlayerProvider.tsx
- ref_expo_vector_icons
- 015_music_rooms.sql
- rooms.ts
- LibraryScreen.tsx
- ThemeProvider.tsx
- kvGet
- BeachPlayer.tsx
- Alex.tsx
- ThemeStudioScreen.tsx
- PlayerTransition.tsx
- Flow.tsx
- VinylPlayer.tsx
- frames.ts
- SmartImage
- community.ts
- ref_react
- T.tsx
- CollectionScreen.tsx
- ActionSheet.tsx
- RoomCoverPicker.tsx
- public.profiles
- downloads.ts
- currentAccount
- ArtistScreen.tsx
- SwipeBack.tsx
- spotifyImport.ts
- audioPlayer.ts
- audio
- AlexMessage.tsx
- perfFlags.ts
- SoundSheet.tsx
- EffectOverlay.tsx
- Ambient.tsx
- ProfileHeroCard.tsx
- GlassLayer.tsx
- RoomsPanel.tsx
- AudioModeSheet.tsx
- CreateRoomScreen.tsx
- LyricsView.tsx
- AccountDrawer.tsx
- Reorderable.tsx
- NotificationsScreen.tsx
- coverTint.ts
- useNav
- SettingsScreen.tsx
- soundcloudImport.ts
- log
- useContentInsets
- ytmusic.ts
- SupportScreen.tsx
- MuseumScreen.tsx
- AvatarFrame.tsx
- UserScreen.tsx
- types.ts
- RoomPopups.tsx
- ReactButton.tsx
- useScreenSize
- RoomScreen.tsx
- Tap.tsx
- BordersScreen.tsx
- glassShadow
- SpaceLyrics.tsx
- applog.ts
- skin.ts
- ref_shopify_react_native_skia
- LoopPost.tsx
- HomeBento.tsx
- ZyxDock
- cacheGet
- trending-sync/index.ts
- AppleDock
- AppBackground.tsx
- QrSheet.tsx
- FrostFill
- AdminScreen.tsx
- TabHeader.tsx
- lab-publish.js
- EqualizerPanel.tsx
- appGate.ts
- FileCache
- public.note_player_wanted
- ThemeShelf.tsx
- QrScanner.tsx
- player-cache.mjs
- presence.ts
- liquidEpoch.ts
- 001_init.sql
- 020_notifications.sql
- AlexBubble.tsx
- GlassFill
- ScreenSize.tsx
- lastThumb
- coverGradient.ts
- public
- CoverCropper.tsx
- HallPanel.tsx
- lyrics.ts
- getBrowseSession
- setBgPick
- QueueSheet.tsx
- AccountDrawer
- ref_fs
- zing.ts
- StatsScreen.tsx
- CardDeck.tsx
- android-signing.js
- i18n/index.ts
- walk
- android-release-tuning.js
- DetentSlider
- FrostFill.tsx
- playerStage.ts
- AppIconScreen
- snowflakes.ts
- smokeTones.ts
- ref_react_native_async_storage_async_storage
- lab-prune.js
- FxSource
- VinylProps
- scenes.ts
- public.post_rows
- Bridge
- ThemeTransition
- build-number.js
- Props
- RoomTicket.tsx
- matchAll
- Props
- 007_trending.sql
- 014_donations.sql
- polyfills.ts
- useThrottle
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
- `openLibMore()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/screens/LibraryScreen.tsx → src/components/QrSheet.tsx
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

## Communities (158 total, 16 thin omitted)

### Community 0 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (84): Star(), styles, toon, TOON_STARS, WrapPill(), open(), WrapData, artistCode() (+76 more)

### Community 1 - "SectionScreen.tsx"
Cohesion: 0.05
Nodes (70): play(), Discover, Item, loadTaste(), styles, Tab, TABS, styles (+62 more)

### Community 2 - "useTheme"
Cohesion: 0.05
Nodes (65): HomeBento, HomeSwitcher(), PickCard(), RecentCard(), OfflineBanner(), styles, ProfileHero(), regionLabel() (+57 more)

### Community 3 - "appIcons.ts"
Cohesion: 0.03
Nodes (16): APP_ICONS, AppIcon, applyOnLeave(), currentAppIcon(), native, nativeIcon(), NativeIcons, PARTNER_ICONS (+8 more)

### Community 5 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (47): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+39 more)

### Community 6 - "HaloPlayer.tsx"
Cohesion: 0.05
Nodes (52): LyricsView(), usePlayerActive(), Slider(), SPRING, Action, useSongMenu(), useProgress(), Backdrop (+44 more)

### Community 7 - "alex.ts"
Cohesion: 0.03
Nodes (18): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+10 more)

### Community 8 - "LogScreen.tsx"
Cohesion: 0.07
Nodes (48): DayMeta, fmtTime(), getDayLines(), getLog(), KEEP_DAYS, listLogDays(), LogLine, LogTag (+40 more)

### Community 9 - "ref_react_native_reanimated"
Cohesion: 0.07
Nodes (45): SPRING, H, h(), hapticTick(), set(), AboutStep(), next(), AGE_IDS (+37 more)

### Community 10 - "FloatingDock.tsx"
Cohesion: 0.07
Nodes (45): AM, amBottom(), amEndPadding(), Cell(), lastRef, LENS, SNAP, SQUISH (+37 more)

### Community 11 - "NowPlayingScreen.tsx"
Cohesion: 0.07
Nodes (46): useSheetOpen(), Cover(), PlayerItem(), useBounce(), usePlayerTransition(), VectorIcon(), usePlayerPick(), ClassicNowPlaying() (+38 more)

### Community 12 - "ref_react_native"
Cohesion: 0.07
Nodes (49): CountryPicker(), choose(), fold(), styles, EdgeFade(), MaskedView, dayFor(), FREE (+41 more)

### Community 13 - "Text"
Cohesion: 0.07
Nodes (43): DrawerPush(), ActionRow(), titleBar(), BentoTile(), ChipsRow(), InputBody(), AppGateLock(), styles (+35 more)

### Community 14 - "layout.ts"
Cohesion: 0.07
Nodes (46): DropPreview(), clamp(), computeLayout(), DOCK_GAP, DOCK_PADDING, DOCK_THICKNESS, dockCell(), dockRect() (+38 more)

### Community 15 - "FireplacePlayer.tsx"
Cohesion: 0.05
Nodes (32): CloseZone(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL(), clock() (+24 more)

### Community 16 - "kvSet"
Cohesion: 0.10
Nodes (48): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+40 more)

### Community 17 - "SearchScreen.tsx"
Cohesion: 0.07
Nodes (42): useGlass(), DiscoverGrid(), DiscoverSide(), SearchDiscover(), useDiscover(), SearchFocus(), RAIL_W, SearchRail() (+34 more)

### Community 18 - "fxEngine.ts"
Cohesion: 0.05
Nodes (41): Api, Buf, buildChain(), buildEq(), cacheDir(), chainKey(), Ctx, eq (+33 more)

### Community 19 - "db.ts"
Cohesion: 0.08
Nodes (46): addToPlaylist(), changed(), ContextKind, DB, deletePlaylist(), getArtistListening(), getHoursThisMonth(), getListenStats() (+38 more)

### Community 20 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (40): bigThumb(), bgStats, PlayContext, localUri(), checkNetwork(), isOnline(), listeners, schedule() (+32 more)

### Community 21 - "ref_expo_vector_icons"
Cohesion: 0.09
Nodes (37): CommentsPopup(), load(), remove(), send(), styles, PostCard(), comment(), like() (+29 more)

### Community 22 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 23 - "rooms.ts"
Cohesion: 0.11
Nodes (43): create(), send(), open(), myPosition(), RoomSync(), Sync(), Active, activeSubs (+35 more)

### Community 24 - "LibraryScreen.tsx"
Cohesion: 0.06
Nodes (35): PLANE_D, TOON_GAP, ProfileTab, sheet(), dismissPublicSwitchNotice(), publicSwitchNotice(), setOnlyDownloaded(), Filter (+27 more)

### Community 25 - "ThemeProvider.tsx"
Cohesion: 0.09
Nodes (41): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), isLens(), migrateMaterial(), noteOrientation(), themeBridge (+33 more)

### Community 26 - "kvGet"
Cohesion: 0.12
Nodes (39): useFrame(), kvGet(), copyIntoApp(), deleteAppFile(), rebaseAppFile(), checkNameTag(), CoverTone, CropRect (+31 more)

### Community 27 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (37): useSoundSheet(), useFxMode(), useFxSpeed(), playClock, BeachScene, buildBeach(), band(), foamShape() (+29 more)

### Community 28 - "Alex.tsx"
Cohesion: 0.09
Nodes (31): Alex(), AlexChoice(), AlexLive(), EYES_FX, HOLD, Alex2D, AlexPixel, EYES (+23 more)

### Community 29 - "ThemeStudioScreen.tsx"
Cohesion: 0.07
Nodes (33): flake(), ThemeArt(), face(), NEON_COLORS, rgbHex(), SHOWN_PRESETS, skinShadow(), styles (+25 more)

### Community 30 - "PlayerTransition.tsx"
Cohesion: 0.07
Nodes (29): Freeze(), Pending, Suspender(), ArtSlab(), GlassInside(), MaskedView, NoLens(), solidShadow() (+21 more)

### Community 31 - "Flow.tsx"
Cohesion: 0.14
Nodes (33): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+25 more)

### Community 32 - "VinylPlayer.tsx"
Cohesion: 0.11
Nodes (35): useVinylFlags(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder, FALLBACK (+27 more)

### Community 33 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 34 - "SmartImage"
Cohesion: 0.11
Nodes (28): SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, MEDIA_W (+20 more)

### Community 35 - "community.ts"
Cohesion: 0.12
Nodes (34): cache, InlineComments(), like(), load(), row(), send(), styles, addComment() (+26 more)

### Community 36 - "ref_react"
Cohesion: 0.10
Nodes (24): AG, AppleGlass(), BlurTargetCtx, InsideBlurTargetCtx, EDGE, GlassInsideCtx, GlassNowCtx, LG (+16 more)

### Community 37 - "T.tsx"
Cohesion: 0.09
Nodes (30): face(), Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo() (+22 more)

### Community 38 - "CollectionScreen.tsx"
Cohesion: 0.09
Nodes (29): FadeBottom(), MaskedView, Stagger(), setPlaylistCover(), batchOf(), downloadProgress(), DownloadState, getOnlyDownloaded() (+21 more)

### Community 39 - "ActionSheet.tsx"
Cohesion: 0.07
Nodes (24): ActionSheetProvider(), goArtist(), renderBody(), Colors, Content, Ctx, CustomBody, Header (+16 more)

### Community 40 - "RoomCoverPicker.tsx"
Cohesion: 0.10
Nodes (31): myTracks(), albumItems(), CARD_IN, Item, playlistItems(), songItems(), Step, styles (+23 more)

### Community 41 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 42 - "downloads.ts"
Cohesion: 0.12
Nodes (33): songActions(), getDownloadedTracks(), getDownloads(), setDownload(), backfillCovers(), Batch, batches, busy (+25 more)

### Community 43 - "currentAccount"
Cohesion: 0.13
Nodes (31): AttachmentCard(), ComposerHost(), composerListeners, entryToAttach(), PostComposer(), post(), styles, trackToAttach() (+23 more)

### Community 44 - "ArtistScreen.tsx"
Cohesion: 0.11
Nodes (27): prefetchThumbs(), StretchyBg(), styles, useStretchScroll(), cachedGenre(), GENRE_CARD, inflight, key() (+19 more)

### Community 45 - "SwipeBack.tsx"
Cohesion: 0.11
Nodes (28): beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M, marks (+20 more)

### Community 46 - "spotifyImport.ts"
Cohesion: 0.10
Nodes (32): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+24 more)

### Community 47 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (24): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+16 more)

### Community 48 - "audio"
Cohesion: 0.18
Nodes (30): audio(), applyEq(), applyMode(), bufferSource(), catchUp(), context(), crossfadeSource(), dropSource() (+22 more)

### Community 49 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (31): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+23 more)

### Community 50 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 51 - "SoundSheet.tsx"
Cohesion: 0.14
Nodes (27): ExtraAction, close(), pickSleep(), liveSleepTimer(), PRESETS, sleepLeftMinutes(), useSleepTimerSheet(), Label() (+19 more)

### Community 52 - "EffectOverlay.tsx"
Cohesion: 0.13
Nodes (28): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+20 more)

### Community 53 - "Ambient.tsx"
Cohesion: 0.08
Nodes (26): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+18 more)

### Community 54 - "ProfileHeroCard.tsx"
Cohesion: 0.12
Nodes (26): AvatarFrame(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+18 more)

### Community 55 - "GlassLayer.tsx"
Cohesion: 0.10
Nodes (24): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+16 more)

### Community 56 - "RoomsPanel.tsx"
Cohesion: 0.12
Nodes (26): Avatar(), fmtCount(), HostChip(), follow(), LIVE_RED, LiveArt(), LiveBadge(), liveFor() (+18 more)

### Community 57 - "AudioModeSheet.tsx"
Cohesion: 0.11
Nodes (26): Airplay, airplay(), AudioModeHost(), DarkGlass(), MenuPop(), openAudioMode(), OutputChip(), Piece() (+18 more)

### Community 58 - "CreateRoomScreen.tsx"
Cohesion: 0.15
Nodes (24): useActionSheet(), CreateRoomPopup(), label(), myPlaylists(), squareRadius(), AVATAR_COLORS, canCopy(), CloseIcon() (+16 more)

### Community 59 - "LyricsView.tsx"
Cohesion: 0.11
Nodes (29): markRender(), useRenderProbe(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState (+21 more)

### Community 60 - "AccountDrawer.tsx"
Cohesion: 0.08
Nodes (25): DOT_WELL_DARK, drawerDim, drawerShift, Icon, openAccountDrawer(), pushSubs, Shimmer(), styles (+17 more)

### Community 61 - "Reorderable.tsx"
Cohesion: 0.11
Nodes (22): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+14 more)

### Community 62 - "NotificationsScreen.tsx"
Cohesion: 0.12
Nodes (25): alpha(), SegmentSwitch(), fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb() (+17 more)

### Community 63 - "coverTint.ts"
Cohesion: 0.12
Nodes (23): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+15 more)

### Community 64 - "useNav"
Cohesion: 0.15
Nodes (22): FollowRow, Person, PersonPopup(), styles, feedKey(), rankPage(), score(), useFeed() (+14 more)

### Community 65 - "SettingsScreen.tsx"
Cohesion: 0.14
Nodes (20): GlassScroll(), EnterFrom, useRotateEnter(), SplitPane(), useSession(), apply(), listeners, setHistoryPaused() (+12 more)

### Community 66 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 67 - "log"
Cohesion: 0.11
Nodes (22): open(), AppUpdater(), musicBusy(), stopMusic(), AFFECTED, installedNativeVersion(), UpdateNotice(), blackBox() (+14 more)

### Community 68 - "useContentInsets"
Cohesion: 0.20
Nodes (18): useContentInsets(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), Seg(), styles (+10 more)

### Community 69 - "ytmusic.ts"
Cohesion: 0.09
Nodes (22): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+14 more)

### Community 70 - "SupportScreen.tsx"
Cohesion: 0.13
Nodes (19): ToonBadge(), build(), Donation, fetchFunding(), Funding, Milestone, num(), opt() (+11 more)

### Community 71 - "MuseumScreen.tsx"
Cohesion: 0.16
Nodes (21): openMyQr(), getListeningStreak(), getMuseumDay(), getMuseumMonth(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait() (+13 more)

### Community 72 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (23): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+15 more)

### Community 73 - "UserScreen.tsx"
Cohesion: 0.11
Nodes (19): SharedPlaylist, setPlaylistPublic(), linkForMyPlaylist(), sharedLink(), ytLink(), ArtistPage, CollectionPage, GenrePage (+11 more)

### Community 74 - "types.ts"
Cohesion: 0.15
Nodes (22): GlassMaterial, LensMaterial, AccentId, PopSettings, AmbientPresetId, ThemePresetId, SmokeTone, ThemeContextValue (+14 more)

### Community 75 - "RoomPopups.tsx"
Cohesion: 0.18
Nodes (20): alpha(), CoverBox(), FloatPopup(), PopButton(), PopCard(), inner(), PopupHeader(), ChatPanel() (+12 more)

### Community 76 - "ReactButton.tsx"
Cohesion: 0.17
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 77 - "useScreenSize"
Cohesion: 0.30
Nodes (22): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+14 more)

### Community 78 - "RoomScreen.tsx"
Cohesion: 0.14
Nodes (19): hostControl(), RoomPlaylist, CoverRing(), FloatingEmoji(), fmtTime(), HostQueue(), ListenerPlaylist(), ListenerQueue() (+11 more)

### Community 79 - "Tap.tsx"
Cohesion: 0.12
Nodes (18): release(), hasIosDockGlass, hapticSnap(), Foot(), PressScaleCtx, TOON_SINK, APressable, colourful() (+10 more)

### Community 80 - "BordersScreen.tsx"
Cohesion: 0.20
Nodes (16): Count(), DOT_RED(), DotMark(), BORDER_COLORS, RingAvatar(), StreakAvatar(), styles, noteStreak() (+8 more)

### Community 81 - "glassShadow"
Cohesion: 0.17
Nodes (18): glassShadow(), LibraryCornerPill(), styles, ToonBlock(), FallingFlake, Flake(), LAYERS, rng() (+10 more)

### Community 82 - "SpaceLyrics.tsx"
Cohesion: 0.19
Nodes (19): readTime(), build(), Data, FONT, IDENT, Letter(), mul(), rnd() (+11 more)

### Community 83 - "applog.ts"
Cohesion: 0.17
Nodes (20): activeAt, chunkKey(), clearLog(), crumbs, dayOf(), load(), loadDays(), markCrash() (+12 more)

### Community 84 - "skin.ts"
Cohesion: 0.11
Nodes (15): cache, cartoon(), DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT, haze(), material() (+7 more)

### Community 85 - "ref_shopify_react_native_skia"
Cohesion: 0.19
Nodes (14): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+6 more)

### Community 86 - "LoopPost.tsx"
Cohesion: 0.17
Nodes (17): InlineHandle, BoldIcon(), BURST_IN, COUNT_IN, LoopPost, MaskView, notchPath(), RepostIcon() (+9 more)

### Community 87 - "HomeBento.tsx"
Cohesion: 0.20
Nodes (17): HOME_TAB_ORDER, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+9 more)

### Community 88 - "ZyxDock"
Cohesion: 0.16
Nodes (14): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), cache, render() (+6 more)

### Community 89 - "cacheGet"
Cohesion: 0.24
Nodes (19): persistPending(), CHECKED(), HASH(), hashOf(), MARK(), markNow(), quietFor(), restore() (+11 more)

### Community 90 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 91 - "AppleDock"
Cohesion: 0.14
Nodes (13): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), DOCK_SPRING, dockCollapse (+5 more)

### Community 92 - "AppBackground.tsx"
Cohesion: 0.22
Nodes (11): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+3 more)

### Community 93 - "QrSheet.tsx"
Cohesion: 0.13
Nodes (12): QrCard(), add(), find(), QrSheetHost(), scanQr(), styles, subs, useOpen() (+4 more)

### Community 94 - "FrostFill"
Cohesion: 0.22
Nodes (16): FrostFill(), DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview(), styles (+8 more)

### Community 95 - "AdminScreen.tsx"
Cohesion: 0.20
Nodes (16): AdminDeviceScreen(), ask(), view(), AdminScreen(), ago(), Chip(), Device, DOT (+8 more)

### Community 96 - "TabHeader.tsx"
Cohesion: 0.16
Nodes (13): BackdropBlur(), playerProgress, circle, HEADER_GAP, HEADER_H, HEADER_SIDE, MaskedView, ScrollEdge() (+5 more)

### Community 97 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 98 - "EqualizerPanel.tsx"
Cohesion: 0.18
Nodes (15): BandZone(), set(), EqualizerPanel(), hz(), styles, tick(), EQ_FREQS, EQ_MAX (+7 more)

### Community 99 - "appGate.ts"
Cohesion: 0.17
Nodes (14): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, OPEN (+6 more)

### Community 100 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 101 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 103 - "QrScanner.tsx"
Cohesion: 0.16
Nodes (10): Cam, cam(), QrScannerHost(), Scanner(), add(), onCode(), styles, subs (+2 more)

### Community 104 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 105 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 106 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 107 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 108 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 109 - "AlexBubble.tsx"
Cohesion: 0.26
Nodes (11): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+3 more)

### Community 110 - "GlassFill"
Cohesion: 0.28
Nodes (12): GlassFill(), PopPressFill(), popShadowOffset(), pressLook(), Btn(), Busy(), Card(), CroppedGlass() (+4 more)

### Community 111 - "ScreenSize.tsx"
Cohesion: 0.15
Nodes (9): Size, SizeContext, ThemeEffect, Ctx, EFFECT_OF, Point, Shot, TransitionContext (+1 more)

### Community 112 - "lastThumb"
Cohesion: 0.26
Nodes (13): albumPlaylistId(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf() (+5 more)

### Community 113 - "coverGradient.ts"
Cohesion: 0.28
Nodes (11): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), gradientOf(), palette() (+3 more)

### Community 114 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 115 - "CoverCropper.tsx"
Cohesion: 0.20
Nodes (8): clamp(), CoverCropper(), band(), done(), draw(), CropRect, SPRING, styles

### Community 116 - "HallPanel.tsx"
Cohesion: 0.24
Nodes (9): HallPanel(), styles, tick(), Zone(), set(), HALL_KEYS, HallKey, setHallLevel() (+1 more)

### Community 117 - "lyrics.ts"
Cohesion: 0.26
Nodes (10): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, Lyrics, parseLrc() (+2 more)

### Community 118 - "getBrowseSession"
Cohesion: 0.23
Nodes (12): getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getSuggestions(), getYTLyrics() (+4 more)

### Community 119 - "setBgPick"
Cohesion: 0.20
Nodes (9): pickRoomFile(), pickRoomPhoto(), close(), fromFile(), fromPhone(), pick(), pickFile(), pickPhoto() (+1 more)

### Community 120 - "QueueSheet.tsx"
Cohesion: 0.20
Nodes (7): openListeners, QueueSheet, SheetProps, SPRING, styles, subscribeOpen(), useQueueOpen()

### Community 121 - "AccountDrawer"
Cohesion: 0.29
Nodes (8): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile()

### Community 122 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 123 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 124 - "StatsScreen.tsx"
Cohesion: 0.24
Nodes (8): SQUIRCLE, ListenStats, fmtNum(), Range, rangeSpec(), StatsScreen(), card(), styles

### Community 125 - "CardDeck.tsx"
Cohesion: 0.31
Nodes (9): CardDeck(), Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), SPRING (+1 more)

### Community 126 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 127 - "i18n/index.ts"
Cohesion: 0.36
Nodes (7): TABLES, Translate, en, Language, LANGUAGES, StringKey, vi

### Community 128 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 129 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 130 - "DetentSlider"
Cohesion: 0.29
Nodes (3): DetentSlider(), follow(), nearest()

### Community 131 - "FrostFill.tsx"
Cohesion: 0.32
Nodes (6): GLASS_MATERIALS, GLASS_TYPES, LENS, LensRim, rimShadow(), EDGE

### Community 132 - "playerStage.ts"
Cohesion: 0.32
Nodes (6): listeners, Stage, stage, subscribe(), useAmbientOff(), usePlayerUp()

### Community 133 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 134 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 135 - "smokeTones.ts"
Cohesion: 0.32
Nodes (7): hex(), hexToRgb01(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), to255()

### Community 136 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.38
Nodes (6): getAudio(), getAudioOnce(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 137 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 140 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 141 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 144 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 147 - "matchAll"
Cohesion: 0.83
Nodes (4): matchAll(), frame(), report(), worker()

### Community 149 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 150 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `WrapScreen.tsx`, `SectionScreen.tsx`, `useTheme`, `appIcons.ts`, `MyCollectionScreen.tsx`, `HaloPlayer.tsx`, `alex.ts`, `LogScreen.tsx`, `ref_react_native_reanimated`, `FloatingDock.tsx`, `NowPlayingScreen.tsx`, `ref_react_native`, `FireplacePlayer.tsx`, `kvSet`, `SearchScreen.tsx`, `ref_expo_vector_icons`, `LibraryScreen.tsx`, `kvGet`, `BeachPlayer.tsx`, `Alex.tsx`, `ThemeStudioScreen.tsx`, `Flow.tsx`, `VinylPlayer.tsx`, `SmartImage`, `community.ts`, `T.tsx`, `CollectionScreen.tsx`, `ActionSheet.tsx`, `RoomCoverPicker.tsx`, `currentAccount`, `ArtistScreen.tsx`, `AlexMessage.tsx`, `perfFlags.ts`, `SoundSheet.tsx`, `ProfileHeroCard.tsx`, `RoomsPanel.tsx`, `AudioModeSheet.tsx`, `CreateRoomScreen.tsx`, `LyricsView.tsx`, `AccountDrawer.tsx`, `NotificationsScreen.tsx`, `useNav`, `SettingsScreen.tsx`, `useContentInsets`, `SupportScreen.tsx`, `MuseumScreen.tsx`, `UserScreen.tsx`, `RoomPopups.tsx`, `ReactButton.tsx`, `RoomScreen.tsx`, `BordersScreen.tsx`, `glassShadow`, `SpaceLyrics.tsx`, `LoopPost.tsx`, `HomeBento.tsx`, `ZyxDock`, `AppleDock`, `QrSheet.tsx`, `FrostFill`, `AdminScreen.tsx`, `TabHeader.tsx`, `EqualizerPanel.tsx`, `ThemeShelf.tsx`, `QrScanner.tsx`, `AlexBubble.tsx`, `GlassFill`, `CoverCropper.tsx`, `HallPanel.tsx`, `QueueSheet.tsx`, `AccountDrawer`, `StatsScreen.tsx`, `CardDeck.tsx`, `AppIconScreen`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06191222570532915 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `WrapScreen.tsx`, `SectionScreen.tsx`, `appIcons.ts`, `MyCollectionScreen.tsx`, `HaloPlayer.tsx`, `alex.ts`, `LogScreen.tsx`, `ref_react_native_reanimated`, `FloatingDock.tsx`, `NowPlayingScreen.tsx`, `ref_react_native`, `Text`, `layout.ts`, `SearchScreen.tsx`, `PlayerProvider.tsx`, `ref_expo_vector_icons`, `LibraryScreen.tsx`, `ThemeProvider.tsx`, `kvGet`, `Alex.tsx`, `ThemeStudioScreen.tsx`, `PlayerTransition.tsx`, `Flow.tsx`, `SmartImage`, `community.ts`, `ref_react`, `T.tsx`, `CollectionScreen.tsx`, `ActionSheet.tsx`, `RoomCoverPicker.tsx`, `currentAccount`, `ArtistScreen.tsx`, `SwipeBack.tsx`, `AlexMessage.tsx`, `Ambient.tsx`, `ProfileHeroCard.tsx`, `RoomsPanel.tsx`, `AudioModeSheet.tsx`, `CreateRoomScreen.tsx`, `AccountDrawer.tsx`, `Reorderable.tsx`, `NotificationsScreen.tsx`, `useNav`, `SettingsScreen.tsx`, `useContentInsets`, `SupportScreen.tsx`, `MuseumScreen.tsx`, `UserScreen.tsx`, `RoomPopups.tsx`, `useScreenSize`, `RoomScreen.tsx`, `Tap.tsx`, `BordersScreen.tsx`, `glassShadow`, `ref_shopify_react_native_skia`, `LoopPost.tsx`, `HomeBento.tsx`, `ZyxDock`, `AppleDock`, `AppBackground.tsx`, `QrSheet.tsx`, `FrostFill`, `AdminScreen.tsx`, `TabHeader.tsx`, `ThemeShelf.tsx`, `QrScanner.tsx`, `AlexBubble.tsx`, `GlassFill`, `ScreenSize.tsx`, `CoverCropper.tsx`, `QueueSheet.tsx`, `AccountDrawer`, `StatsScreen.tsx`, `CardDeck.tsx`, `i18n/index.ts`, `FrostFill.tsx`, `AppIconScreen`, `ThemeTransition`, `RoomTicket.tsx`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `SectionScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05346164127238706 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `WrapScreen.tsx`, `SectionScreen.tsx`, `useTheme`, `appIcons.ts`, `LogScreen.tsx`, `ref_react_native_reanimated`, `ref_react_native`, `Text`, `layout.ts`, `FireplacePlayer.tsx`, `kvSet`, `fxEngine.ts`, `db.ts`, `PlayerProvider.tsx`, `rooms.ts`, `ThemeProvider.tsx`, `VinylPlayer.tsx`, `ref_react`, `T.tsx`, `ActionSheet.tsx`, `downloads.ts`, `SwipeBack.tsx`, `spotifyImport.ts`, `audio`, `AlexMessage.tsx`, `perfFlags.ts`, `GlassLayer.tsx`, `RoomsPanel.tsx`, `CreateRoomScreen.tsx`, `LyricsView.tsx`, `NotificationsScreen.tsx`, `coverTint.ts`, `useNav`, `soundcloudImport.ts`, `useContentInsets`, `SupportScreen.tsx`, `MuseumScreen.tsx`, `applog.ts`, `cacheGet`, `QrSheet.tsx`, `appGate.ts`, `liquidEpoch.ts`, `AlexBubble.tsx`, `GlassFill`, `coverGradient.ts`, `zing.ts`?**
  _High betweenness centrality (0.048) - this node is a cross-community bridge._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.05292702485966319 - nodes in this community are weakly interconnected._
- **Should `appIcons.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.031228070175438598 - nodes in this community are weakly interconnected._