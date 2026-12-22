# Graph Report - code  (2026-12-23)

## Corpus Check
- 318 files · ~437,637 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4095 nodes · 14559 edges · 149 communities (133 shown, 16 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 96 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- WrapScreen.tsx
- MyCollectionScreen.tsx
- CreateRoomScreen.tsx
- useTheme
- rooms.ts
- LoopPost.tsx
- SettingsScreen.tsx
- useScreenSize
- Text
- ThemeProvider.tsx
- NowPlayingScreen.tsx
- SectionScreen.tsx
- ThemeStudioScreen.tsx
- layout.ts
- Tap.tsx
- appIcons.ts
- SearchScreen.tsx
- currentAccount
- alex.ts
- FireplacePlayer.tsx
- db.ts
- fxEngine.ts
- skin.ts
- LibraryScreen.tsx
- hapticTick
- AudioModeSheet.tsx
- log
- FloatingDock.tsx
- 015_music_rooms.sql
- BeachPlayer.tsx
- Flow.tsx
- AuthScreen.tsx
- PlayerProvider.tsx
- PostComposer.tsx
- mock.ts
- FramePlayer.tsx
- VinylPlayer.tsx
- frames.ts
- SmartImage
- GlassFill
- ref_react
- downloads.ts
- RoomScreen.tsx
- audioPlayer.ts
- ref_expo_vector_icons
- ActionSheet.tsx
- CollectionScreen.tsx
- HaloPlayer.tsx
- LogScreen.tsx
- spotifyImport.ts
- PlayerTransition.tsx
- deviceReport.ts
- audio
- BordersScreen.tsx
- AlexMessage.tsx
- ProfileHeroCard.tsx
- kvSet
- public.profiles
- Ambient.tsx
- applog.ts
- soundcloudImport.ts
- ytmusic.ts
- AppleDock
- coverTint.ts
- LyricsView.tsx
- NotificationsScreen.tsx
- perfFlags.ts
- ytmusic
- AvatarFrame.tsx
- EffectOverlay.tsx
- auth.ts
- Glass.tsx
- HomeBento.tsx
- MuseumScreen.tsx
- ref_react_native_reanimated
- ref_shopify_react_native_skia
- SettingsLook.tsx
- EqualizerPanel.tsx
- LogScreen
- cacheGet
- LeafCanvas
- appGate.ts
- trending-sync/index.ts
- usePlayerPick
- SoundSheet.tsx
- GlassLayer.tsx
- AppBackground.tsx
- T.tsx
- Lens.tsx
- SpaceLyrics.tsx
- lab-publish.js
- public.note_player_wanted
- GenresStep.tsx
- AccountDrawer.tsx
- Alex.tsx
- TicketPost.tsx
- alexBrain.ts
- 001_init.sql
- player-cache.mjs
- AlexFlat.tsx
- presence.ts
- ref_react_native_async_storage_async_storage
- liquidEpoch.ts
- getBrowseSession
- 020_notifications.sql
- ThemeShelf.tsx
- AlexScreen.tsx
- InsideStep.tsx
- HallPanel.tsx
- MomentsSection.tsx
- AppIconScreen.tsx
- lastThumb
- ref_fs
- zing.ts
- homeEvents.ts
- android-signing.js
- AppIconScreen
- GlassLab.tsx
- FileCache
- walk
- leaves.ts
- android-release-tuning.js
- DetentSlider
- public
- lab-prune.js
- SwipeBack
- FxSource
- VinylProps
- scenes.ts
- snowflakes.ts
- Ctx
- crossfade.ts
- a11y.ts
- public.reposts
- 018_comment_threads.sql
- build-number.js
- Props
- currentAppIcon
- 007_trending.sql
- 014_donations.sql
- NativeIcons
- polyfills.ts
- 010_app_gate.sql
- public.set_room_cover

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
- `set()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/Slider.tsx → src/components/haptics.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `AppleDock()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/haptics.ts
- `AppleDock()` --indirect_call--> `prewarmPlayer()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/PlayerTransition.tsx
- `release()` --indirect_call--> `endMotion()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/JankMonitor.tsx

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

## Communities (149 total, 16 thin omitted)

### Community 0 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (89): release(), hapticSnap(), haptic(), Star(), styles, toon, TOON_STARS, WrapPill() (+81 more)

### Community 1 - "MyCollectionScreen.tsx"
Cohesion: 0.05
Nodes (61): GlobeHandle, GlobeTexture, hsl(), hueOf(), TEX_SCALE, text(), hapticPress(), BlurView() (+53 more)

### Community 2 - "CreateRoomScreen.tsx"
Cohesion: 0.06
Nodes (69): useActionSheet(), CreateRoomPopup(), label(), myPlaylists(), squareRadius(), alpha(), Avatar(), AVATAR_COLORS (+61 more)

### Community 3 - "useTheme"
Cohesion: 0.05
Nodes (62): BUBBLE_MIN, useDockCollapse(), glassShadow(), solidShadow(), HomeSwitcher(), EdgeFade(), LibraryCornerPill(), MomentsSection() (+54 more)

### Community 4 - "rooms.ts"
Cohesion: 0.05
Nodes (67): create(), Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu() (+59 more)

### Community 6 - "LoopPost.tsx"
Cohesion: 0.07
Nodes (62): CommentsPopup(), load(), remove(), send(), styles, cache, InlineComments(), like() (+54 more)

### Community 7 - "SettingsScreen.tsx"
Cohesion: 0.07
Nodes (58): useContentInsets(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), Seg(), styles (+50 more)

### Community 8 - "useScreenSize"
Cohesion: 0.05
Nodes (48): fx(), Globe, Props, RECTS, clamp(), CoverCropper(), band(), done() (+40 more)

### Community 9 - "Text"
Cohesion: 0.06
Nodes (59): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+51 more)

### Community 10 - "ThemeProvider.tsx"
Cohesion: 0.06
Nodes (61): hits, setAutoLensHandler(), setAutoLensState(), GlassMaterial, LensMaterial, migrateMaterial(), noteOrientation(), ACCENT_IDS (+53 more)

### Community 11 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (52): useSheetOpen(), LyricsView(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri() (+44 more)

### Community 12 - "SectionScreen.tsx"
Cohesion: 0.07
Nodes (53): coverEdge(), onImagePill(), onImageText(), SearchFocus(), styles, getTopArtists(), isSaved(), setSaved() (+45 more)

### Community 13 - "ThemeStudioScreen.tsx"
Cohesion: 0.05
Nodes (45): GLASS_MATERIALS, GLASS_TYPES, LensRim, flake(), ThemeArt(), face(), NEON_COLORS, rgbHex() (+37 more)

### Community 14 - "layout.ts"
Cohesion: 0.06
Nodes (50): DropPreview(), clamp(), computeLayout(), DOCK_GAP, DOCK_PADDING, DOCK_THICKNESS, dockCell(), dockRect() (+42 more)

### Community 15 - "Tap.tsx"
Cohesion: 0.06
Nodes (49): FollowRow, Person, PersonPopup(), styles, feedKey(), rankPage(), score(), useFeed() (+41 more)

### Community 17 - "SearchScreen.tsx"
Cohesion: 0.07
Nodes (45): EnterFrom, useRotateEnter(), Discover, DiscoverGrid(), DiscoverSide(), HeroCard(), loadTaste(), SearchDiscover() (+37 more)

### Community 18 - "currentAccount"
Cohesion: 0.10
Nodes (47): pickRoomPhoto(), fromPhone(), currentAccount(), copyIntoApp(), deleteAppFile(), rebaseAppFile(), holdPortrait(), pickSquareImage() (+39 more)

### Community 19 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 20 - "FireplacePlayer.tsx"
Cohesion: 0.05
Nodes (34): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+26 more)

### Community 21 - "db.ts"
Cohesion: 0.08
Nodes (50): addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, deletePlaylist(), getArtistListening(), getDownloadedTracks() (+42 more)

### Community 22 - "fxEngine.ts"
Cohesion: 0.05
Nodes (41): bgStats, Api, Buf, buildChain(), buildEq(), cacheDir(), chainKey(), Ctx (+33 more)

### Community 23 - "skin.ts"
Cohesion: 0.07
Nodes (36): SkinFill(), SkinKind, Foot(), ToonBlock(), FallingFlake, FallingSnow(), Flake(), LAYERS (+28 more)

### Community 24 - "LibraryScreen.tsx"
Cohesion: 0.06
Nodes (34): PLANE_D, FollowerStack(), styles, openMyQr(), sheet(), FollowerPeek, getMyFollowers(), dismissPublicSwitchNotice() (+26 more)

### Community 25 - "hapticTick"
Cohesion: 0.10
Nodes (33): SPRING, H, h(), hapticTick(), SPRING, AboutStep(), AGE_IDS, AGES (+25 more)

### Community 26 - "AudioModeSheet.tsx"
Cohesion: 0.09
Nodes (38): Airplay, airplay(), AudioModeHost(), DarkGlass(), MenuPop(), OutputChip(), Piece(), PRESETS (+30 more)

### Community 27 - "log"
Cohesion: 0.09
Nodes (39): open(), begin(), DOCK_SPRING, dockCollapse, setDockCollapsed(), target, report(), beginMotion() (+31 more)

### Community 28 - "FloatingDock.tsx"
Cohesion: 0.07
Nodes (37): AM, amEndPadding(), BaseCell(), lastRef, LENS, SNAP, SQUISH, styles (+29 more)

### Community 29 - "015_music_rooms.sql"
Cohesion: 0.12
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 30 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (35): CloseZone(), usePlayerTransition(), BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape() (+27 more)

### Community 31 - "Flow.tsx"
Cohesion: 0.10
Nodes (36): CountryPicker(), choose(), fold(), styles, About, AGE_GROUPS, AgeGroup, getAbout() (+28 more)

### Community 32 - "AuthScreen.tsx"
Cohesion: 0.13
Nodes (37): cleanUsername(), continueAsGuest(), resetFinish(), resetStart(), signIn(), AuthScreen(), changePassword(), create() (+29 more)

### Community 33 - "PlayerProvider.tsx"
Cohesion: 0.08
Nodes (32): bigThumb(), alexReact(), localUri(), checkNetwork(), isOnline(), listeners, schedule(), set() (+24 more)

### Community 34 - "PostComposer.tsx"
Cohesion: 0.10
Nodes (32): AttachPicker(), section(), ComposerHost(), composerListeners, entryToAttach(), myTracks(), PostComposer(), post() (+24 more)

### Community 35 - "mock.ts"
Cohesion: 0.08
Nodes (33): Item, getTaste(), HeardItem, ListenStats, PlayContext, RecentItem, Taste, WrapData (+25 more)

### Community 36 - "FramePlayer.tsx"
Cohesion: 0.10
Nodes (32): Backdrop, css(), EASY, fmt(), FrameNowPlaying(), small(), tile(), Hsl (+24 more)

### Community 37 - "VinylPlayer.tsx"
Cohesion: 0.12
Nodes (34): AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder, FALLBACK, fmt() (+26 more)

### Community 38 - "frames.ts"
Cohesion: 0.06
Nodes (10): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FREE_FRAMES, IMG (+2 more)

### Community 39 - "SmartImage"
Cohesion: 0.13
Nodes (27): SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPager(), MediaCard(), PICK_W, PickCard() (+19 more)

### Community 40 - "GlassFill"
Cohesion: 0.10
Nodes (31): AlexBubble(), bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin(), Zzz() (+23 more)

### Community 41 - "ref_react"
Cohesion: 0.09
Nodes (15): BlurTargetCtx, InsideBlurTargetCtx, Props, MaskedView, HeroPage, styles, MEDIA_W, styles (+7 more)

### Community 42 - "downloads.ts"
Cohesion: 0.12
Nodes (33): getDownloads(), setDownload(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey() (+25 more)

### Community 43 - "RoomScreen.tsx"
Cohesion: 0.09
Nodes (28): hostControl(), cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, parseLrc() (+20 more)

### Community 44 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (24): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+16 more)

### Community 45 - "ref_expo_vector_icons"
Cohesion: 0.08
Nodes (23): Cam, cam(), QrScannerHost(), add(), styles, subs, useOpen(), QrCard() (+15 more)

### Community 46 - "ActionSheet.tsx"
Cohesion: 0.09
Nodes (25): Colors, Content, CustomBody, ExtraAction, Header, IconName, mainArtist(), ORIENTATIONS (+17 more)

### Community 47 - "CollectionScreen.tsx"
Cohesion: 0.09
Nodes (29): FadeBottom(), MaskedView, setPlaylistCover(), batchOf(), downloadProgress(), DownloadState, setOnlyDownloaded(), useDownloads() (+21 more)

### Community 48 - "HaloPlayer.tsx"
Cohesion: 0.09
Nodes (25): Slider(), set(), useProgress(), ACircle, APath, DotGrid(), fmt(), HALO_BGS (+17 more)

### Community 49 - "LogScreen.tsx"
Cohesion: 0.09
Nodes (28): getLog(), KEEP_DAYS, LogLine, LogTag, logToText(), blackBoxSnapshot(), DAILY, lastSent (+20 more)

### Community 50 - "spotifyImport.ts"
Cohesion: 0.10
Nodes (31): Cached, cachedList(), core(), FALLBACK, fetchEmbed(), fetchRest(), fetchSpotifyList(), fromEmbed() (+23 more)

### Community 51 - "PlayerTransition.tsx"
Cohesion: 0.08
Nodes (23): BackdropBlur(), Freeze(), Pending, Suspender(), GlassInside(), NoLens(), CloseCfg, Ctx (+15 more)

### Community 52 - "deviceReport.ts"
Cohesion: 0.14
Nodes (23): DayMeta, getDayLines(), listLogDays(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), DayHealth (+15 more)

### Community 53 - "audio"
Cohesion: 0.21
Nodes (28): audio(), applyMode(), bufferSource(), catchUp(), context(), crossfadeSource(), dropSource(), engineOn() (+20 more)

### Community 54 - "BordersScreen.tsx"
Cohesion: 0.13
Nodes (26): openAccountDrawer(), AvatarFrame(), Count(), DOT_RED(), DotMark(), BORDER_COLORS, RingAvatar(), StreakAvatar() (+18 more)

### Community 55 - "AlexMessage.tsx"
Cohesion: 0.13
Nodes (27): AlexButton(), AlexMessageHost(), close(), emit(), Kind, Msg, pickMessage(), reopenAlexMessage() (+19 more)

### Community 56 - "ProfileHeroCard.tsx"
Cohesion: 0.12
Nodes (26): SwayLayer(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+18 more)

### Community 57 - "kvSet"
Cohesion: 0.13
Nodes (27): noteJank(), comment(), openPost(), isStudent(), picked, kvGet(), kvSet(), isPostRead() (+19 more)

### Community 58 - "public.profiles"
Cohesion: 0.16
Nodes (25): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+17 more)

### Community 59 - "Ambient.tsx"
Cohesion: 0.09
Nodes (26): AURORA_BANDS, clockBase, PETAL_COLORS, RunningContext, sharedClock, Sheet, sheetCache, SHOWER_LEVELS (+18 more)

### Community 60 - "applog.ts"
Cohesion: 0.13
Nodes (25): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), chunkKey(), clearLog(), crumbs (+17 more)

### Community 61 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 62 - "ytmusic.ts"
Cohesion: 0.09
Nodes (24): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, collect(), Collection, Genre (+16 more)

### Community 63 - "AppleDock"
Cohesion: 0.10
Nodes (15): amBottom(), AppleDock(), armHold(), squish(), startLensUI(), Cell(), AppleDockLand(), squish() (+7 more)

### Community 64 - "coverTint.ts"
Cohesion: 0.12
Nodes (22): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+14 more)

### Community 65 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (25): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsViewInner() (+17 more)

### Community 66 - "NotificationsScreen.tsx"
Cohesion: 0.13
Nodes (23): fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb(), subs, userLink() (+15 more)

### Community 67 - "perfFlags.ts"
Cohesion: 0.11
Nodes (22): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+14 more)

### Community 68 - "ytmusic"
Cohesion: 0.15
Nodes (22): play(), prefetchThumbs(), StretchyBg(), styles, useStretchScroll(), cachedGenre(), GENRE_CARD, inflight (+14 more)

### Community 69 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (23): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+15 more)

### Community 70 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 71 - "auth.ts"
Cohesion: 0.17
Nodes (22): AuthError, callReset(), changeUsername(), chooseUsername(), Current, EMAIL_RE, finishOAuth(), isNetwork() (+14 more)

### Community 72 - "Glass.tsx"
Cohesion: 0.10
Nodes (20): AG, AppleGlass(), ArtSlab(), EDGE, GlassInsideCtx, GlassNowCtx, hasIosDockGlass, LG (+12 more)

### Community 73 - "HomeBento.tsx"
Cohesion: 0.16
Nodes (19): FALLBACK, ICONS, Id, LiveGlyph(), HOME_TAB_ORDER, HomeTabId, styles, TabIcon() (+11 more)

### Community 74 - "MuseumScreen.tsx"
Cohesion: 0.16
Nodes (21): CardDeck(), Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), SPRING (+13 more)

### Community 75 - "ref_react_native_reanimated"
Cohesion: 0.11
Nodes (13): styles, useBench(), FpsMeter(), Meter(), styles, DUR, EASE_IN_OUT, EASE_OUT (+5 more)

### Community 76 - "ref_shopify_react_native_skia"
Cohesion: 0.20
Nodes (15): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+7 more)

### Community 77 - "SettingsLook.tsx"
Cohesion: 0.17
Nodes (18): GlassScroll(), ToonBadge(), DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview() (+10 more)

### Community 78 - "EqualizerPanel.tsx"
Cohesion: 0.15
Nodes (17): BandZone(), set(), EqualizerPanel(), hz(), styles, tick(), applyEq(), EQ_FREQS (+9 more)

### Community 79 - "LogScreen"
Cohesion: 0.14
Nodes (13): dayOf(), markCrash(), p2(), useVinylFlags(), Badges(), LogCalendar(), LogDayList(), Props (+5 more)

### Community 80 - "cacheGet"
Cohesion: 0.21
Nodes (19): persistPending(), CHECKED(), collectionBridge, HASH(), hashOf(), markBackupDirty(), restore(), restoreShared() (+11 more)

### Community 81 - "LeafCanvas"
Cohesion: 0.28
Nodes (20): AmbientEffect(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), getStarSprites(), Layer(), LeafCanvas(), MeteorShower() (+12 more)

### Community 82 - "appGate.ts"
Cohesion: 0.15
Nodes (16): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, OPEN (+8 more)

### Community 83 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 84 - "usePlayerPick"
Cohesion: 0.14
Nodes (14): AlexPopup(), dismiss(), end(), play(), AppGateLock(), styles, Cover(), FloatingDock() (+6 more)

### Community 85 - "SoundSheet.tsx"
Cohesion: 0.20
Nodes (17): openAudioMode(), Label(), SleepTile(), SoundSheetBody(), STOPS, Tile(), useSoundSheet(), showToast() (+9 more)

### Community 86 - "GlassLayer.tsx"
Cohesion: 0.15
Nodes (14): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+6 more)

### Community 87 - "AppBackground.tsx"
Cohesion: 0.21
Nodes (11): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground() (+3 more)

### Community 88 - "T.tsx"
Cohesion: 0.16
Nodes (14): face(), DOT_D, DOT_L, DotPal, styles, CONDENSED_FONT, DISPLAY_FONT, epochSubs (+6 more)

### Community 89 - "Lens.tsx"
Cohesion: 0.15
Nodes (14): useGlassLayer(), getEffect(), Lens(), LENS_PEAK, lensAvailable(), PEAK, LensLook, lensPeak() (+6 more)

### Community 90 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 91 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 92 - "public.note_player_wanted"
Cohesion: 0.17
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 93 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 94 - "AccountDrawer.tsx"
Cohesion: 0.13
Nodes (13): DOT_WELL_DARK, drawerDim, drawerShift, Icon, pushSubs, Shimmer(), styles, subs (+5 more)

### Community 95 - "Alex.tsx"
Cohesion: 0.22
Nodes (12): Alex(), AlexChoice(), AlexLive(), EYES_FX, HOLD, AlexPixel, alexGlow(), alexLayers() (+4 more)

### Community 96 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 97 - "alexBrain.ts"
Cohesion: 0.20
Nodes (15): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, moodAt(), now, phaseAt() (+7 more)

### Community 98 - "001_init.sql"
Cohesion: 0.17
Nodes (10): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.library_backups, public.my_about(), public.set_about() (+2 more)

### Community 99 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 100 - "AlexFlat.tsx"
Cohesion: 0.19
Nodes (9): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze(), TabFadeCtx (+1 more)

### Community 101 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 102 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.19
Nodes (9): ICache, getAudio(), getAudioOnce(), getSession(), loadPreferredClient(), rememberClient(), warmSessionIfReady(), whyUnplayable() (+1 more)

### Community 103 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 104 - "getBrowseSession"
Cohesion: 0.19
Nodes (13): coreTitle(), getBrowseSession(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getSuggestions(), getUpNext() (+5 more)

### Community 105 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 107 - "AlexScreen.tsx"
Cohesion: 0.15
Nodes (12): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid, setAlexLook(), pick() (+4 more)

### Community 108 - "InsideStep.tsx"
Cohesion: 0.22
Nodes (12): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+4 more)

### Community 109 - "HallPanel.tsx"
Cohesion: 0.24
Nodes (9): HallPanel(), styles, tick(), Zone(), set(), HALL_KEYS, HallKey, setHallLevel() (+1 more)

### Community 110 - "MomentsSection.tsx"
Cohesion: 0.18
Nodes (11): dayFor(), FREE, GRADS, MomentId, OFFICE, saved(), Slot, slotNow() (+3 more)

### Community 111 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 112 - "lastThumb"
Cohesion: 0.27
Nodes (11): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSessionIn(), getCollection(), lastThumb(), listCard(), ownerOf() (+3 more)

### Community 113 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 114 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 115 - "homeEvents.ts"
Cohesion: 0.20
Nodes (6): RequestableTab, requestTab(), shownSubs, subs, tabSubs, findFriends()

### Community 116 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 117 - "AppIconScreen"
Cohesion: 0.39
Nodes (9): appIconPending(), parseWordIcon(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor() (+1 more)

### Community 118 - "GlassLab.tsx"
Cohesion: 0.39
Nodes (8): Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest(), styles

### Community 120 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 121 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 122 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 123 - "DetentSlider"
Cohesion: 0.29
Nodes (3): DetentSlider(), follow(), nearest()

### Community 124 - "public"
Cohesion: 0.25
Nodes (4): public.handle_new_user(), public.set_username(), public.change_username(), public.user_by_username()

### Community 125 - "lab-prune.js"
Cohesion: 0.29
Nodes (3): { createClient }, db, fs

### Community 126 - "SwipeBack"
Cohesion: 0.38
Nodes (5): SwipeBack(), leaveWorklet(), onActivate(), onDeactivate(), swipeLog()

### Community 129 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 130 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 132 - "crossfade.ts"
Cohesion: 0.47
Nodes (5): apply(), audio(), listeners, setCrossfade(), useCrossfade()

### Community 133 - "a11y.ts"
Cohesion: 0.40
Nodes (4): start(), state, subs, subscribe()

### Community 134 - "public.reposts"
Cohesion: 0.53
Nodes (5): public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 135 - "018_comment_threads.sql"
Cohesion: 0.47
Nodes (5): comment_likes_user, post_comments_parent, post_comments_same_post, public.comment_likes, public.post_comments_same_post()

### Community 136 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 138 - "currentAppIcon"
Cohesion: 0.50
Nodes (4): applyOnLeave(), currentAppIcon(), nativeIcon(), setAppIcon()

### Community 139 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 140 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `WrapScreen.tsx`, `MyCollectionScreen.tsx`, `CreateRoomScreen.tsx`, `useTheme`, `rooms.ts`, `LoopPost.tsx`, `SettingsScreen.tsx`, `useScreenSize`, `NowPlayingScreen.tsx`, `SectionScreen.tsx`, `ThemeStudioScreen.tsx`, `Tap.tsx`, `SearchScreen.tsx`, `currentAccount`, `FireplacePlayer.tsx`, `skin.ts`, `LibraryScreen.tsx`, `hapticTick`, `AudioModeSheet.tsx`, `FloatingDock.tsx`, `BeachPlayer.tsx`, `Flow.tsx`, `AuthScreen.tsx`, `PostComposer.tsx`, `FramePlayer.tsx`, `VinylPlayer.tsx`, `SmartImage`, `GlassFill`, `ref_react`, `RoomScreen.tsx`, `ref_expo_vector_icons`, `ActionSheet.tsx`, `CollectionScreen.tsx`, `HaloPlayer.tsx`, `LogScreen.tsx`, `BordersScreen.tsx`, `AlexMessage.tsx`, `ProfileHeroCard.tsx`, `AppleDock`, `LyricsView.tsx`, `NotificationsScreen.tsx`, `ytmusic`, `HomeBento.tsx`, `MuseumScreen.tsx`, `ref_react_native_reanimated`, `SettingsLook.tsx`, `EqualizerPanel.tsx`, `LogScreen`, `usePlayerPick`, `SoundSheet.tsx`, `T.tsx`, `SpaceLyrics.tsx`, `GenresStep.tsx`, `AccountDrawer.tsx`, `TicketPost.tsx`, `ThemeShelf.tsx`, `AlexScreen.tsx`, `InsideStep.tsx`, `HallPanel.tsx`, `MomentsSection.tsx`, `AppIconScreen.tsx`, `AppIconScreen`, `GlassLab.tsx`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05750350631136045 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `WrapScreen.tsx`, `MyCollectionScreen.tsx`, `CreateRoomScreen.tsx`, `rooms.ts`, `LoopPost.tsx`, `SettingsScreen.tsx`, `useScreenSize`, `Text`, `ThemeProvider.tsx`, `NowPlayingScreen.tsx`, `SectionScreen.tsx`, `ThemeStudioScreen.tsx`, `layout.ts`, `Tap.tsx`, `SearchScreen.tsx`, `currentAccount`, `LibraryScreen.tsx`, `hapticTick`, `AudioModeSheet.tsx`, `FloatingDock.tsx`, `Flow.tsx`, `AuthScreen.tsx`, `PlayerProvider.tsx`, `PostComposer.tsx`, `SmartImage`, `GlassFill`, `ref_react`, `RoomScreen.tsx`, `ref_expo_vector_icons`, `ActionSheet.tsx`, `CollectionScreen.tsx`, `HaloPlayer.tsx`, `LogScreen.tsx`, `PlayerTransition.tsx`, `BordersScreen.tsx`, `AlexMessage.tsx`, `ProfileHeroCard.tsx`, `Ambient.tsx`, `AppleDock`, `NotificationsScreen.tsx`, `ytmusic`, `Glass.tsx`, `HomeBento.tsx`, `MuseumScreen.tsx`, `ref_react_native_reanimated`, `ref_shopify_react_native_skia`, `SettingsLook.tsx`, `LogScreen`, `LeafCanvas`, `usePlayerPick`, `AppBackground.tsx`, `T.tsx`, `AccountDrawer.tsx`, `TicketPost.tsx`, `ThemeShelf.tsx`, `AlexScreen.tsx`, `MomentsSection.tsx`, `AppIconScreen.tsx`, `AppIconScreen`, `SwipeBack`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `MyCollectionScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.050980392156862744 - nodes in this community are weakly interconnected._
- **Why does `useT()` connect `Text` to `MyCollectionScreen.tsx`, `CreateRoomScreen.tsx`, `useTheme`, `rooms.ts`, `LoopPost.tsx`, `SettingsScreen.tsx`, `useScreenSize`, `NowPlayingScreen.tsx`, `SectionScreen.tsx`, `ThemeStudioScreen.tsx`, `Tap.tsx`, `SearchScreen.tsx`, `currentAccount`, `FireplacePlayer.tsx`, `LibraryScreen.tsx`, `AudioModeSheet.tsx`, `log`, `FloatingDock.tsx`, `BeachPlayer.tsx`, `Flow.tsx`, `AuthScreen.tsx`, `PlayerProvider.tsx`, `PostComposer.tsx`, `mock.ts`, `FramePlayer.tsx`, `VinylPlayer.tsx`, `SmartImage`, `GlassFill`, `RoomScreen.tsx`, `ref_expo_vector_icons`, `ActionSheet.tsx`, `CollectionScreen.tsx`, `HaloPlayer.tsx`, `LogScreen.tsx`, `BordersScreen.tsx`, `AlexMessage.tsx`, `applog.ts`, `AppleDock`, `LyricsView.tsx`, `NotificationsScreen.tsx`, `ytmusic`, `HomeBento.tsx`, `MuseumScreen.tsx`, `ref_react_native_reanimated`, `SettingsLook.tsx`, `EqualizerPanel.tsx`, `LogScreen`, `usePlayerPick`, `SoundSheet.tsx`, `AccountDrawer.tsx`, `ThemeShelf.tsx`, `AlexScreen.tsx`, `HallPanel.tsx`, `MomentsSection.tsx`, `AppIconScreen.tsx`, `AppIconScreen`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._
- **Should `CreateRoomScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06196213425129088 - nodes in this community are weakly interconnected._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.05432098765432099 - nodes in this community are weakly interconnected._