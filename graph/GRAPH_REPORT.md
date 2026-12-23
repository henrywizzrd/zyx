# Graph Report - code  (2026-12-23)

## Corpus Check
- 335 files · ~449,988 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4297 nodes · 15361 edges · 153 communities (138 shown, 15 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 113 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Tap.tsx
- useTheme
- HomeScreen.tsx
- ref_expo_vector_icons
- Text
- T.tsx
- WrapScreen.tsx
- SmartImage
- HaloPlayer.tsx
- db.ts
- SearchScreen.tsx
- CollectionScreen.tsx
- appIcons.ts
- spotifyImport.ts
- NowPlayingScreen.tsx
- LibraryScreen.tsx
- alex.ts
- FireplacePlayer.tsx
- ref_react
- AccountDrawer.tsx
- Flow.tsx
- auth.ts
- SwipeBack.tsx
- layout.ts
- profile.ts
- DeckSheet.tsx
- ref_react_native_worklets
- PlayerProvider.tsx
- 015_music_rooms.sql
- fxEngine.ts
- VinylPlayer.tsx
- BeachPlayer.tsx
- LogScreen
- i18n/index.ts
- ThemeStudioScreen.tsx
- log
- AppleDock.tsx
- PostCard.tsx
- rooms.ts
- LyricsView.tsx
- PostComposer.tsx
- ThemeProvider.tsx
- audioPlayer.ts
- frames.ts
- CreateRoomScreen.tsx
- ToonTile.tsx
- public.profiles
- SoundSheet.tsx
- AlexMessage.tsx
- MomentsSection.tsx
- ytmusic.ts
- hapticTick
- kvSet
- glassShadow
- QueueSheet.tsx
- RoomsPanel.tsx
- ActionSheet.tsx
- PopKit.tsx
- AppleDock
- QrSheet.tsx
- Ambient.tsx
- Cassette.tsx
- MyCollectionScreen.tsx
- NotificationsScreen.tsx
- perfFlags.ts
- PlayerTransition.tsx
- types.ts
- MuseumScreen.tsx
- EffectOverlay.tsx
- skin.ts
- AvatarFrame.tsx
- AppGateLock.tsx
- LogScreen.tsx
- lyrics.ts
- vibrate.ts
- blurLevel.ts
- GlassLayer.tsx
- Nav.tsx
- CardFrame.tsx
- ReactButton.tsx
- trending-sync/index.ts
- blackbox.ts
- Alex.tsx
- currentAccount
- RoomScreen.tsx
- AppBackground.tsx
- ref_shopify_react_native_skia
- HomeBento.tsx
- SpaceLyrics.tsx
- backup.ts
- lab-publish.js
- FloatingDock.tsx
- useScreenSize
- SettingsLook.tsx
- collection.ts
- applyMode
- GenresStep.tsx
- FileCache
- public.note_player_wanted
- player-cache.mjs
- Globe.tsx
- GlobeTexture
- presence.ts
- AlexScreen.tsx
- AlexFlat.tsx
- Lens.tsx
- HomeMini.tsx
- 001_init.sql
- 020_notifications.sql
- ref_react_native_async_storage_async_storage
- ThemeTransition.tsx
- MiniPlayer.tsx
- liquidEpoch.ts
- public
- ref_react_native_svg
- audio
- setFxSpeed
- AppIconScreen
- ref_fs
- GlassLab.tsx
- lastThumb
- searchMusic
- android-signing.js
- AppIconScreen.tsx
- walk
- leaves.ts
- smokeTones.ts
- android-release-tuning.js
- touchWatch.ts
- lab-prune.js
- FxSource
- scenes.ts
- snowflakes.ts
- public.post_rows
- Ctx
- GlobeHandle
- Bridge
- buildChain
- fileFor
- SmokeSky
- build-number.js
- 007_trending.sql
- 014_donations.sql
- squish
- NativeIcons
- polyfills.ts
- reverbOn
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 361 edges
2. `useTheme()` - 308 edges
3. `Tap()` - 270 edges
4. `useT()` - 233 edges
5. `log()` - 156 edges
6. `SmartImage()` - 101 edges
7. `kvSet()` - 99 edges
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

## Communities (153 total, 15 thin omitted)

### Community 0 - "Tap.tsx"
Cohesion: 0.04
Nodes (82): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+74 more)

### Community 1 - "useTheme"
Cohesion: 0.06
Nodes (75): useContentInsets(), solidShadow(), EditHome(), HomeResetButton(), useHomeReset(), ToonBadge(), EnterFrom, useRotateEnter() (+67 more)

### Community 2 - "HomeScreen.tsx"
Cohesion: 0.06
Nodes (80): readCovers(), HEADER_GAP, HEADER_H, regionLabel(), cacheGet(), getTopArtists(), isSaved(), publicSwitchNotice() (+72 more)

### Community 3 - "ref_expo_vector_icons"
Cohesion: 0.06
Nodes (74): FollowRow, Person, PersonPopup(), styles, cache, InlineComments(), like(), load() (+66 more)

### Community 4 - "Text"
Cohesion: 0.06
Nodes (68): ActionRow(), titleBar(), BentoTile(), ChipsRow(), InputBody(), popEdge(), Cell(), AppleDockLand() (+60 more)

### Community 5 - "T.tsx"
Cohesion: 0.05
Nodes (62): styles, AboutStep(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles (+54 more)

### Community 6 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (75): artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf(), closeWrap(), Cloud() (+67 more)

### Community 8 - "SmartImage"
Cohesion: 0.07
Nodes (55): prefetchThumbs(), SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles (+47 more)

### Community 9 - "HaloPlayer.tsx"
Cohesion: 0.05
Nodes (57): usePlayerActive(), Slider(), set(), useProgress(), Backdrop, css(), EASY, fmt() (+49 more)

### Community 10 - "db.ts"
Cohesion: 0.07
Nodes (65): alexReact(), addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, dbVersion(), deletePlaylist() (+57 more)

### Community 11 - "SearchScreen.tsx"
Cohesion: 0.07
Nodes (47): useDockCollapse(), Discover, loadTaste(), SearchDiscover(), styles, Tab, TABS, useDiscover() (+39 more)

### Community 12 - "CollectionScreen.tsx"
Cohesion: 0.07
Nodes (53): FadeBottom(), MaskedView, Ctx, GlassScroll(), squareRadius(), Stagger(), backfillCovers(), Batch (+45 more)

### Community 14 - "spotifyImport.ts"
Cohesion: 0.06
Nodes (56): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+48 more)

### Community 15 - "NowPlayingScreen.tsx"
Cohesion: 0.07
Nodes (48): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce(), cache (+40 more)

### Community 16 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (41): CoverCropper(), band(), draw(), PLANE_D, FollowerStack(), styles, openMyQr(), CLUSTER_H (+33 more)

### Community 17 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 18 - "FireplacePlayer.tsx"
Cohesion: 0.05
Nodes (34): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+26 more)

### Community 19 - "ref_react"
Cohesion: 0.07
Nodes (38): PICK_W, styles, FallingFlake, FallingSnow(), Flake(), LAYERS, rng(), snowCapPath() (+30 more)

### Community 20 - "AccountDrawer.tsx"
Cohesion: 0.07
Nodes (38): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+30 more)

### Community 21 - "Flow.tsx"
Cohesion: 0.10
Nodes (44): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+36 more)

### Community 22 - "auth.ts"
Cohesion: 0.10
Nodes (46): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+38 more)

### Community 23 - "SwipeBack.tsx"
Cohesion: 0.08
Nodes (41): DOCK_SPRING, dockCollapse, setDockCollapsed(), target, beginMotion(), beginMotionAny(), endMotion(), endMotionAny() (+33 more)

### Community 24 - "layout.ts"
Cohesion: 0.08
Nodes (42): DropPreview(), clamp(), computeLayout(), DOCK_GAP, DOCK_PADDING, dockCell(), dockRect(), dockSize() (+34 more)

### Community 25 - "profile.ts"
Cohesion: 0.09
Nodes (42): sheet(), rebaseAppFile(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), profile (+34 more)

### Community 26 - "DeckSheet.tsx"
Cohesion: 0.09
Nodes (44): DeckKey(), DeckSheet(), close(), custom(), Depth(), LabelStyle, Ruler(), STOPS (+36 more)

### Community 27 - "ref_react_native_worklets"
Cohesion: 0.06
Nodes (33): clamp(), done(), CropRect, SPRING, styles, SPRING, computeSlots(), Geometry (+25 more)

### Community 28 - "PlayerProvider.tsx"
Cohesion: 0.07
Nodes (40): bigThumb(), PlayContext, localUri(), makeT(), artistKey(), GENRE_QUERY, genreCache, genreQuery() (+32 more)

### Community 29 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 30 - "fxEngine.ts"
Cohesion: 0.04
Nodes (38): bgStats, Api, Buf, Ctx, eq, EQ_FREQS, EQ_MAX, EQ_PRESETS (+30 more)

### Community 31 - "VinylPlayer.tsx"
Cohesion: 0.09
Nodes (35): AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder, FALLBACK, fmt() (+27 more)

### Community 32 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (36): CloseZone(), QueueSheet, BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape() (+28 more)

### Community 33 - "LogScreen"
Cohesion: 0.10
Nodes (34): DayMeta, dayOf(), fmtTime(), getDayLines(), listLogDays(), logToText(), p2(), pad() (+26 more)

### Community 34 - "i18n/index.ts"
Cohesion: 0.12
Nodes (36): openAccountDrawer(), AvatarFrame(), Count(), LibraryCornerPill(), useFrame(), BORDER_COLORS, RingAvatar(), StreakAvatar() (+28 more)

### Community 35 - "ThemeStudioScreen.tsx"
Cohesion: 0.07
Nodes (32): flake(), ThemeArt(), copyIntoApp(), deleteAppFile(), face(), NEON_COLORS, rgbHex(), SHOWN_PRESETS (+24 more)

### Community 36 - "log"
Cohesion: 0.10
Nodes (37): open(), AppUpdater(), musicBusy(), stopMusic(), open(), AFFECTED, installedNativeVersion(), UpdateNotice() (+29 more)

### Community 37 - "AppleDock.tsx"
Cohesion: 0.08
Nodes (34): AM, amBottom(), amEndPadding(), lastRef, LENS, SNAP, SQUISH, styles (+26 more)

### Community 38 - "PostCard.tsx"
Cohesion: 0.09
Nodes (33): CommentsPopup(), load(), remove(), send(), styles, AttachmentCard(), AttachThumb(), PostCard() (+25 more)

### Community 39 - "rooms.ts"
Cohesion: 0.13
Nodes (38): myPosition(), RoomSync(), Sync(), Active, activeSubs, createRoom(), endLive(), entries (+30 more)

### Community 40 - "LyricsView.tsx"
Cohesion: 0.09
Nodes (35): useSheetOpen(), markRender(), HeavyContext, LIGHT_OPEN, useHeavyReady(), buildRows(), currentIndex(), DIM (+27 more)

### Community 41 - "PostComposer.tsx"
Cohesion: 0.09
Nodes (34): play(), composerListeners, styles, Item, fetchSharedPlaylist(), HeardItem, ListenStats, RecentItem (+26 more)

### Community 42 - "ThemeProvider.tsx"
Cohesion: 0.10
Nodes (36): hits, setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), isAccentId(), popSystemTheme(), setPopMode() (+28 more)

### Community 43 - "audioPlayer.ts"
Cohesion: 0.09
Nodes (28): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+20 more)

### Community 44 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 45 - "CreateRoomScreen.tsx"
Cohesion: 0.11
Nodes (30): useActionSheet(), CreateRoomPopup(), label(), myPlaylists(), Modal(), canCopy(), copyText(), albumItems() (+22 more)

### Community 46 - "ToonTile.tsx"
Cohesion: 0.10
Nodes (29): thumbCandidates(), Foot(), ToonBlock(), TOON_GAP, ToonTile(), PressScaleCtx, TOON_SINK, build() (+21 more)

### Community 47 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 48 - "SoundSheet.tsx"
Cohesion: 0.12
Nodes (31): SheetColors, solo(), liveSleepTimer(), PRESETS, sleepLeftMinutes(), useSleepTimerSheet(), Label(), SleepTile() (+23 more)

### Community 49 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (31): AlexButton(), AlexMessageHost(), dismiss(), end(), play(), close(), emit(), Kind (+23 more)

### Community 50 - "MomentsSection.tsx"
Cohesion: 0.10
Nodes (31): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), OFFICE (+23 more)

### Community 51 - "ytmusic.ts"
Cohesion: 0.09
Nodes (30): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+22 more)

### Community 52 - "hapticTick"
Cohesion: 0.07
Nodes (14): release(), put(), DetentSlider(), follow(), nearest(), H, h(), hapticSnap() (+6 more)

### Community 53 - "kvSet"
Cohesion: 0.12
Nodes (30): noteJank(), comment(), openPost(), syncSession(), kvGet(), kvSet(), deleteAppFile(), writeLocal() (+22 more)

### Community 54 - "glassShadow"
Cohesion: 0.09
Nodes (23): glassShadow(), HomeBento, HomeSwitcher(), OfflineBanner(), circle, HEADER_SIDE, HeaderCircle(), MaskedView (+15 more)

### Community 55 - "QueueSheet.tsx"
Cohesion: 0.08
Nodes (21): AudioModeHost(), closed(), DarkGlass(), openAudioMode(), setShown(), subs, useShown(), Cover() (+13 more)

### Community 56 - "RoomsPanel.tsx"
Cohesion: 0.11
Nodes (27): Avatar(), colorFor(), PopInput(), fmtCount(), HostChip(), LIVE_RED, LiveArt(), LiveBadge() (+19 more)

### Community 57 - "ActionSheet.tsx"
Cohesion: 0.09
Nodes (22): ActionSheetProvider(), goArtist(), renderBody(), songActions(), Colors, Content, CustomBody, ExtraAction (+14 more)

### Community 58 - "PopKit.tsx"
Cohesion: 0.14
Nodes (26): alpha(), AVATAR_COLORS, CloseIcon(), CoverBox(), Digit(), FloatPopup(), PopButton(), PopCard() (+18 more)

### Community 59 - "AppleDock"
Cohesion: 0.09
Nodes (20): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), BackdropBlur(), SnowLayer() (+12 more)

### Community 60 - "QrSheet.tsx"
Cohesion: 0.09
Nodes (19): Cam, cam(), QrScannerHost(), Scanner(), add(), btn(), onCode(), styles (+11 more)

### Community 61 - "Ambient.tsx"
Cohesion: 0.09
Nodes (25): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+17 more)

### Community 62 - "Cassette.tsx"
Cohesion: 0.11
Nodes (18): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+10 more)

### Community 63 - "MyCollectionScreen.tsx"
Cohesion: 0.15
Nodes (22): hapticPress(), BlurView(), landDockStrip(), myTracks(), songItems(), showToast(), songOf(), trackOf() (+14 more)

### Community 64 - "NotificationsScreen.tsx"
Cohesion: 0.12
Nodes (24): fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb(), subs, userLink() (+16 more)

### Community 65 - "perfFlags.ts"
Cohesion: 0.11
Nodes (22): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+14 more)

### Community 66 - "PlayerTransition.tsx"
Cohesion: 0.10
Nodes (20): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), ActiveContext, CloseCfg, Ctx (+12 more)

### Community 67 - "types.ts"
Cohesion: 0.13
Nodes (23): GlassMaterial, LensMaterial, ACCENT_IDS, AccentId, ACCENTS, Shade, PopSettings, AmbientPresetId (+15 more)

### Community 68 - "MuseumScreen.tsx"
Cohesion: 0.13
Nodes (20): CardDeck(), Deck(), goTo(), settle(), DeckItem, mod(), Props, SPRING (+12 more)

### Community 69 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 70 - "skin.ts"
Cohesion: 0.11
Nodes (19): DOT_RED(), DotMark(), usePal(), cache, cartoon(), DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK (+11 more)

### Community 71 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (23): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+15 more)

### Community 72 - "AppGateLock.tsx"
Cohesion: 0.16
Nodes (18): supabase, AppGateLock(), styles, appBuildNumber(), channelName(), check(), GateState, getState() (+10 more)

### Community 73 - "LogScreen.tsx"
Cohesion: 0.11
Nodes (18): KEEP_DAYS, LogTag, isStableBuild(), ALL_ON, Flags, flags, resetVinylFlags(), safeGet() (+10 more)

### Community 74 - "lyrics.ts"
Cohesion: 0.16
Nodes (18): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+10 more)

### Community 75 - "vibrate.ts"
Cohesion: 0.12
Nodes (19): create(), toggle(), pick(), longPress(), toggle(), follow(), open(), apply() (+11 more)

### Community 76 - "blurLevel.ts"
Cohesion: 0.14
Nodes (20): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, FRESH, HAS_LIVE_BLUR (+12 more)

### Community 77 - "GlassLayer.tsx"
Cohesion: 0.14
Nodes (16): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+8 more)

### Community 78 - "Nav.tsx"
Cohesion: 0.12
Nodes (17): findSharedPlaylist(), getPlaylist(), linkForMyPlaylist(), sharedLink(), ytLink(), ArtistPage, CollectionPage, GenrePage (+9 more)

### Community 79 - "CardFrame.tsx"
Cohesion: 0.17
Nodes (18): SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+10 more)

### Community 80 - "ReactButton.tsx"
Cohesion: 0.19
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 81 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 82 - "blackbox.ts"
Cohesion: 0.15
Nodes (15): getLog(), LogLine, blackBoxSnapshot(), DAILY, lastSent, reportPreviousRun(), SAMPLE_RATE, scrubLog() (+7 more)

### Community 83 - "Alex.tsx"
Cohesion: 0.18
Nodes (14): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+6 more)

### Community 84 - "currentAccount"
Cohesion: 0.25
Nodes (17): entryToAttach(), post(), currentAccount(), AttachKind, Author, createPost(), deletePost(), isServerId() (+9 more)

### Community 85 - "RoomScreen.tsx"
Cohesion: 0.15
Nodes (16): hostControl(), RoomPlaylist, CoverRing(), FloatingEmoji(), fmtTime(), LiveDot(), Pane, ringOf() (+8 more)

### Community 86 - "AppBackground.tsx"
Cohesion: 0.21
Nodes (11): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground() (+3 more)

### Community 87 - "ref_shopify_react_native_skia"
Cohesion: 0.22
Nodes (12): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, SMOKE_SKSL (+4 more)

### Community 88 - "HomeBento.tsx"
Cohesion: 0.22
Nodes (15): HOME_TAB_ORDER, HomeTabId, styles, TabIcon(), TABS, EASE, Icon(), KEY (+7 more)

### Community 89 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 90 - "backup.ts"
Cohesion: 0.24
Nodes (17): CHECKED(), HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor(), restore() (+9 more)

### Community 91 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 92 - "FloatingDock.tsx"
Cohesion: 0.15
Nodes (13): contentInsets(), DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles, withAlpha() (+5 more)

### Community 93 - "useScreenSize"
Cohesion: 0.42
Nodes (17): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+9 more)

### Community 94 - "SettingsLook.tsx"
Cohesion: 0.21
Nodes (16): DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview(), styles, ThemePreview() (+8 more)

### Community 95 - "collection.ts"
Cohesion: 0.21
Nodes (15): collectionBridge, addToCollection(), buildPlaces(), CAPACITY, collectionCount(), collectionHas(), CollectionList, CollectionSong (+7 more)

### Community 96 - "applyMode"
Cohesion: 0.37
Nodes (17): applyMode(), catchUp(), crossfadeSource(), dropSource(), engineOn(), engineSetSpeed(), expected(), flog() (+9 more)

### Community 97 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 98 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 99 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 100 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 101 - "Globe.tsx"
Cohesion: 0.19
Nodes (10): fx(), Globe, Props, RECTS, hsl(), TEX_SCALE, PLACE_GAP, PLACES (+2 more)

### Community 102 - "GlobeTexture"
Cohesion: 0.26
Nodes (6): GlobeTexture, hueOf(), text(), CollectionItem, itemKey(), Place

### Community 103 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 104 - "AlexScreen.tsx"
Cohesion: 0.15
Nodes (14): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid, setAlexLook(), AlexScreen() (+6 more)

### Community 105 - "AlexFlat.tsx"
Cohesion: 0.21
Nodes (10): Alex(), Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade() (+2 more)

### Community 106 - "Lens.tsx"
Cohesion: 0.21
Nodes (11): useGlassLayer(), getEffect(), Lens(), lensAvailable(), PEAK, GLASS_MATERIALS, GLASS_TYPES, LensLook (+3 more)

### Community 107 - "HomeMini.tsx"
Cohesion: 0.16
Nodes (12): Covers, H, Look, Mini, Pic(), Spots, styles, topOf() (+4 more)

### Community 108 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 109 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 110 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.19
Nodes (11): apply(), listeners, setHistoryPaused(), browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient() (+3 more)

### Community 111 - "ThemeTransition.tsx"
Cohesion: 0.17
Nodes (9): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext (+1 more)

### Community 112 - "MiniPlayer.tsx"
Cohesion: 0.19
Nodes (9): ArtSlab(), MaskedView, MP_THICKNESS, clampV(), MiniPlayer(), pressIn(), styles, prewarmPlayer() (+1 more)

### Community 113 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 114 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 115 - "ref_react_native_svg"
Cohesion: 0.20
Nodes (8): Bubble(), BUBBLES, crest(), Swell, Swelling, SWELLS, outline(), RoomTicket()

### Community 116 - "audio"
Cohesion: 0.27
Nodes (11): audio(), alone(), applyEq(), buildEq(), context(), engineSetMode(), eqChanged(), eqWanted() (+3 more)

### Community 117 - "setFxSpeed"
Cohesion: 0.18
Nodes (9): pick(), bufferSource(), fxSupported(), lib(), scheduleCommit(), run(), setEqOn(), setFxSpeed() (+1 more)

### Community 118 - "AppIconScreen"
Cohesion: 0.31
Nodes (11): applyOnLeave(), currentAppIcon(), nativeIcon(), setAppIcon(), wordIconId(), AppIconScreen(), iconTile(), nameOf() (+3 more)

### Community 119 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 120 - "GlassLab.tsx"
Cohesion: 0.33
Nodes (9): liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest() (+1 more)

### Community 121 - "lastThumb"
Cohesion: 0.33
Nodes (10): albumPlaylistId(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf() (+2 more)

### Community 122 - "searchMusic"
Cohesion: 0.24
Nodes (9): allButOne(), searchFiltered(), searchMusic(), searchOnce(), searchYouTube(), add(), topCard(), videoSong() (+1 more)

### Community 123 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 124 - "AppIconScreen.tsx"
Cohesion: 0.22
Nodes (8): AppIcon, appIconPending(), PARTNER_ICONS, WORD_COLORS, WORD_SHAPES, WordColor, WordShape, styles

### Community 125 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 126 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 127 - "smokeTones.ts"
Cohesion: 0.31
Nodes (8): hex(), hexToRgb01(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), smokeUniformColors(), to255()

### Community 128 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 129 - "touchWatch.ts"
Cohesion: 0.29
Nodes (7): afterWindow(), look(), rootTouch, since, touchPressed(), up, windowsUp()

### Community 130 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 132 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 133 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 134 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 138 - "buildChain"
Cohesion: 0.40
Nodes (3): buildChain(), impulse(), makeImpulse()

### Community 139 - "fileFor"
Cohesion: 0.50
Nodes (5): cacheDir(), fileFor(), fs(), fxPrefetch(), safeName()

### Community 140 - "SmokeSky"
Cohesion: 0.60
Nodes (5): SmokeSky(), StarrySky(), SvgScene(), ThemeScene(), Canvas

### Community 141 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 142 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 143 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **15 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `Tap.tsx`, `useTheme`, `HomeScreen.tsx`, `ref_expo_vector_icons`, `T.tsx`, `SmartImage`, `HaloPlayer.tsx`, `SearchScreen.tsx`, `CollectionScreen.tsx`, `NowPlayingScreen.tsx`, `LibraryScreen.tsx`, `FireplacePlayer.tsx`, `ref_react`, `AccountDrawer.tsx`, `Flow.tsx`, `auth.ts`, `DeckSheet.tsx`, `ref_react_native_worklets`, `VinylPlayer.tsx`, `BeachPlayer.tsx`, `LogScreen`, `i18n/index.ts`, `ThemeStudioScreen.tsx`, `AppleDock.tsx`, `PostCard.tsx`, `LyricsView.tsx`, `PostComposer.tsx`, `CreateRoomScreen.tsx`, `ToonTile.tsx`, `SoundSheet.tsx`, `AlexMessage.tsx`, `MomentsSection.tsx`, `hapticTick`, `glassShadow`, `QueueSheet.tsx`, `RoomsPanel.tsx`, `ActionSheet.tsx`, `PopKit.tsx`, `AppleDock`, `QrSheet.tsx`, `Cassette.tsx`, `MyCollectionScreen.tsx`, `NotificationsScreen.tsx`, `MuseumScreen.tsx`, `AppGateLock.tsx`, `LogScreen.tsx`, `ReactButton.tsx`, `RoomScreen.tsx`, `HomeBento.tsx`, `SpaceLyrics.tsx`, `FloatingDock.tsx`, `SettingsLook.tsx`, `GenresStep.tsx`, `AlexScreen.tsx`, `HomeMini.tsx`, `AppIconScreen`, `GlassLab.tsx`, `AppIconScreen.tsx`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `Tap.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.040574645699864104 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `Tap.tsx`, `HomeScreen.tsx`, `ref_expo_vector_icons`, `Text`, `T.tsx`, `WrapScreen.tsx`, `SmartImage`, `HaloPlayer.tsx`, `SearchScreen.tsx`, `CollectionScreen.tsx`, `NowPlayingScreen.tsx`, `LibraryScreen.tsx`, `ref_react`, `AccountDrawer.tsx`, `Flow.tsx`, `SwipeBack.tsx`, `layout.ts`, `DeckSheet.tsx`, `ref_react_native_worklets`, `PlayerProvider.tsx`, `LogScreen`, `i18n/index.ts`, `ThemeStudioScreen.tsx`, `AppleDock.tsx`, `PostCard.tsx`, `LyricsView.tsx`, `PostComposer.tsx`, `ThemeProvider.tsx`, `CreateRoomScreen.tsx`, `AlexMessage.tsx`, `MomentsSection.tsx`, `hapticTick`, `glassShadow`, `QueueSheet.tsx`, `RoomsPanel.tsx`, `ActionSheet.tsx`, `PopKit.tsx`, `AppleDock`, `QrSheet.tsx`, `Ambient.tsx`, `MyCollectionScreen.tsx`, `NotificationsScreen.tsx`, `PlayerTransition.tsx`, `MuseumScreen.tsx`, `skin.ts`, `AppGateLock.tsx`, `LogScreen.tsx`, `RoomScreen.tsx`, `AppBackground.tsx`, `ref_shopify_react_native_skia`, `HomeBento.tsx`, `FloatingDock.tsx`, `SettingsLook.tsx`, `AlexScreen.tsx`, `HomeMini.tsx`, `ThemeTransition.tsx`, `MiniPlayer.tsx`, `ref_react_native_svg`, `AppIconScreen`, `AppIconScreen.tsx`, `SmokeSky`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.05756013745704467 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `Tap.tsx`, `useTheme`, `HomeScreen.tsx`, `T.tsx`, `WrapScreen.tsx`, `SmartImage`, `HaloPlayer.tsx`, `db.ts`, `CollectionScreen.tsx`, `appIcons.ts`, `spotifyImport.ts`, `LibraryScreen.tsx`, `FireplacePlayer.tsx`, `auth.ts`, `SwipeBack.tsx`, `layout.ts`, `profile.ts`, `PlayerProvider.tsx`, `fxEngine.ts`, `VinylPlayer.tsx`, `LogScreen`, `rooms.ts`, `LyricsView.tsx`, `PostComposer.tsx`, `ThemeProvider.tsx`, `CreateRoomScreen.tsx`, `ToonTile.tsx`, `AlexMessage.tsx`, `MomentsSection.tsx`, `ytmusic.ts`, `kvSet`, `glassShadow`, `RoomsPanel.tsx`, `ActionSheet.tsx`, `QrSheet.tsx`, `NotificationsScreen.tsx`, `perfFlags.ts`, `AppGateLock.tsx`, `LogScreen.tsx`, `lyrics.ts`, `GlassLayer.tsx`, `backup.ts`, `applyMode`, `GenresStep.tsx`, `FileCache`, `ref_react_native_async_storage_async_storage`, `liquidEpoch.ts`, `AppIconScreen`, `searchMusic`, `touchWatch.ts`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.056140350877192984 - nodes in this community are weakly interconnected._
- **Should `ref_expo_vector_icons` be split into smaller, more focused modules?**
  _Cohesion score 0.05800588078053996 - nodes in this community are weakly interconnected._