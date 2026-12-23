# Graph Report - code  (2026-12-23)

## Corpus Check
- 342 files · ~460,632 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4406 nodes · 15948 edges · 163 communities (144 shown, 19 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 116 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- useTheme
- Tap.tsx
- ref_react
- HaloPlayer.tsx
- HomeScreen.tsx
- DeckSheet.tsx
- RoomsPanel.tsx
- LoopPost.tsx
- useNav
- Text
- SearchScreen.tsx
- LibraryScreen.tsx
- db.ts
- layout.ts
- alex.ts
- appIcons.ts
- kit.tsx
- ActionSheet.tsx
- NowPlayingScreen.tsx
- SearchDiscover.tsx
- SmartImage
- ZyxDock.tsx
- PlayerProvider.tsx
- CollectionScreen.tsx
- WrapScreen.tsx
- VinylPlayer.tsx
- 015_music_rooms.sql
- FireplacePlayer.tsx
- SoundSheet.tsx
- T.tsx
- BeachPlayer.tsx
- fxEngine.ts
- LogScreen
- useT
- ThemeProvider.tsx
- frames.ts
- kvSet
- types.ts
- Flow.tsx
- public.profiles
- Alex.tsx
- blurLevel.ts
- GlassLayer.tsx
- AlexMessage.tsx
- ytmusic.ts
- Ambient.tsx
- audioPlayer.ts
- QueueSheet.tsx
- PlayerTransition.tsx
- ProfileHeroCard.tsx
- AccountDrawer.tsx
- EditProfileScreen.tsx
- HomeScreen
- SwipeBack.tsx
- currentAccount
- log
- MyCollectionScreen
- spotifyImport.ts
- auth.ts
- applog.ts
- ToonSnow.tsx
- RoomScreen.tsx
- LyricsView.tsx
- rooms.ts
- MyCollectionScreen.tsx
- Boarding
- Popup.tsx
- AppleDock.tsx
- soundcloudImport.ts
- perfFlags.ts
- ref_expo_file_system
- skin.ts
- AvatarFrame.tsx
- vibrate.ts
- Cassette.tsx
- EffectOverlay.tsx
- collection.ts
- Reorderable.tsx
- MomentsSection.tsx
- ReactButton.tsx
- alexBrain.ts
- appGate.ts
- trending-sync/index.ts
- AuthScreen
- TopCluster.tsx
- HomeMini.tsx
- backdrop.tsx
- SpaceLyrics.tsx
- AppBackground.tsx
- ThemeShelf.tsx
- lab-publish.js
- QrSheet.tsx
- social.ts
- GenresStep.tsx
- TicketPost.tsx
- backup.ts
- FileCache
- engineSetMode
- LeafCanvas
- public.note_player_wanted
- player-cache.mjs
- CardDeck.tsx
- presence.ts
- touchWatch.ts
- blackbox.ts
- ActionSheetProvider
- GlobeTexture
- coverTint.ts
- MuseumScreen.tsx
- shareLink.ts
- applyMode
- 001_init.sql
- 020_notifications.sql
- ref_react_native_async_storage_async_storage
- liquidEpoch.ts
- public
- toonCover.ts
- AppIconScreen.tsx
- coverGradient.ts
- loadFonts
- fonts.ts
- ref_fs
- zing.ts
- RoomSync.tsx
- lastThumb
- searchMusic
- leaves.ts
- android-signing.js
- donations.ts
- walk
- android-release-tuning.js
- AppIconScreen
- snowflakes.ts
- smokeTones.ts
- lab-prune.js
- Ctx
- fileFor
- FxSource
- VinylProps
- scenes.ts
- public.post_rows
- GlobeHandle
- currentAppIcon
- grayCover.ts
- lib
- Bridge
- buildChain
- build-number.js
- Confirm
- UpdateNotice.tsx
- Props
- 007_trending.sql
- 014_donations.sql
- squish
- setAlexLook
- NativeIcons
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 375 edges
2. `useTheme()` - 306 edges
3. `Tap()` - 268 edges
4. `useT()` - 241 edges
5. `log()` - 161 edges
6. `SmartImage()` - 110 edges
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
- `clear()` --indirect_call--> `clearLog()`  [INFERRED]
  src/screens/LogScreen.tsx → src/data/applog.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx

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

## Communities (163 total, 19 thin omitted)

### Community 0 - "useTheme"
Cohesion: 0.05
Nodes (95): useContentInsets(), solidShadow(), ToonBadge(), EnterFrom, useRotateEnter(), DockPreview(), IconPreview(), lookSkin() (+87 more)

### Community 1 - "Tap.tsx"
Cohesion: 0.04
Nodes (93): Alex(), AlexBubble(), bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+85 more)

### Community 2 - "ref_react"
Cohesion: 0.04
Nodes (49): fx(), Globe, Props, RECTS, clamp(), done(), CropRect, SPRING (+41 more)

### Community 3 - "HaloPlayer.tsx"
Cohesion: 0.05
Nodes (67): usePlayerActive(), Slider(), set(), cache, cleanTitle(), fetchLyrics(), fromItem(), getJson() (+59 more)

### Community 4 - "HomeScreen.tsx"
Cohesion: 0.06
Nodes (66): BUBBLE_MIN, HOME_TAB_ORDER, readCovers(), HEADER_SIDE, regionLabel(), cacheGet(), getTopArtists(), isSaved() (+58 more)

### Community 5 - "DeckSheet.tsx"
Cohesion: 0.05
Nodes (70): DeckKey(), DeckSheet(), press(), show(), solo(), Depth(), FADE, LabelStyle (+62 more)

### Community 6 - "RoomsPanel.tsx"
Cohesion: 0.07
Nodes (66): useActionSheet(), CreateRoomPopup(), myPlaylists(), squareRadius(), alpha(), Avatar(), AVATAR_COLORS, canCopy() (+58 more)

### Community 7 - "LoopPost.tsx"
Cohesion: 0.06
Nodes (67): load(), remove(), send(), styles, cache, load(), send(), InlineHandle (+59 more)

### Community 9 - "useNav"
Cohesion: 0.07
Nodes (53): FollowRow, Person, PersonPopup(), styles, LoopPost, feedKey(), rankPage(), score() (+45 more)

### Community 10 - "Text"
Cohesion: 0.06
Nodes (65): label(), InlineComments(), like(), row(), hasLiquidGlass, liquidGlassModule, onImagePill(), onImageText() (+57 more)

### Community 11 - "SearchScreen.tsx"
Cohesion: 0.06
Nodes (54): prefetchThumbs(), useDockCollapse(), Stagger(), StretchyBg(), styles, useStretchScroll(), cacheSet(), checkNetwork() (+46 more)

### Community 12 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (49): BoldIcon(), PLANE_D, RepostIcon(), Ctx, GlassScroll(), ProfileTab, openMyQr(), scanQr() (+41 more)

### Community 13 - "db.ts"
Cohesion: 0.07
Nodes (59): alexReact(), addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, dbVersion(), deletePlaylist() (+51 more)

### Community 14 - "layout.ts"
Cohesion: 0.06
Nodes (51): DropPreview(), ArtSlab(), MaskedView, clamp(), computeLayout(), DOCK_GAP, DOCK_PADDING, DOCK_THICKNESS (+43 more)

### Community 15 - "alex.ts"
Cohesion: 0.03
Nodes (15): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+7 more)

### Community 17 - "kit.tsx"
Cohesion: 0.08
Nodes (48): AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles (+40 more)

### Community 18 - "ActionSheet.tsx"
Cohesion: 0.06
Nodes (52): quick(), Content, CustomBody, ExtraAction, Header, IconName, Input, ORIENTATIONS (+44 more)

### Community 19 - "NowPlayingScreen.tsx"
Cohesion: 0.07
Nodes (49): useSheetOpen(), useBounce(), cache, render(), VectorIcon(), VectorOp, crumb(), useVinylFlags() (+41 more)

### Community 20 - "SearchDiscover.tsx"
Cohesion: 0.07
Nodes (47): play(), Discover, Item, loadTaste(), styles, Tab, TABS, useDiscover() (+39 more)

### Community 21 - "SmartImage"
Cohesion: 0.09
Nodes (40): SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, Grey() (+32 more)

### Community 22 - "ZyxDock.tsx"
Cohesion: 0.06
Nodes (38): AM, SNAP, SQUISH, styles, Tab, BackdropBlur(), DockGlyph(), FALLBACK (+30 more)

### Community 23 - "PlayerProvider.tsx"
Cohesion: 0.07
Nodes (43): bigThumb(), recordPlay(), saveTrack(), setLastPlaySecs(), setLiked(), localUri(), isOnline(), makeT() (+35 more)

### Community 24 - "CollectionScreen.tsx"
Cohesion: 0.07
Nodes (41): FadeBottom(), MaskedView, ToonBlock(), TOON_GAP, ToonFill(), ToonTile(), Action, useSongMenu() (+33 more)

### Community 25 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (46): artistCode(), Cabin(), classOf(), closeWrap(), Cloud(), CloudLane(), DotLine(), dur() (+38 more)

### Community 26 - "VinylPlayer.tsx"
Cohesion: 0.10
Nodes (41): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), AnimatedSvgCircle, AnimatedSvgPath (+33 more)

### Community 27 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 28 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (33): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+25 more)

### Community 29 - "SoundSheet.tsx"
Cohesion: 0.09
Nodes (35): SheetColors, DetentSlider(), follow(), nearest(), liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), Label() (+27 more)

### Community 30 - "T.tsx"
Cohesion: 0.09
Nodes (34): AppGateLock(), styles, CommentsPopup(), Modal(), popupFill(), AttachmentCard(), ComposerHost(), composerListeners (+26 more)

### Community 31 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (36): CloseZone(), usePlayerTransition(), QueueSheet, BeachScene, buildBeach(), band(), foamShape(), swellShape() (+28 more)

### Community 32 - "fxEngine.ts"
Cohesion: 0.05
Nodes (34): bgStats, Api, Buf, Ctx, eq, EQ_Q, EQ_READY, EqKind (+26 more)

### Community 33 - "LogScreen"
Cohesion: 0.10
Nodes (30): DayMeta, getDayLines(), listLogDays(), useLog(), isStableBuild(), crashReportsOn(), setCrashReports(), subs (+22 more)

### Community 34 - "useT"
Cohesion: 0.08
Nodes (29): amEndPadding(), Cell(), AppleDockLand(), contentInsets(), DockIcon(), FloatingDock(), Origin, PlayerItem() (+21 more)

### Community 35 - "ThemeProvider.tsx"
Cohesion: 0.10
Nodes (36): hits, setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), isAccentId(), popSystemTheme(), setPopMode() (+28 more)

### Community 36 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 37 - "kvSet"
Cohesion: 0.11
Nodes (33): noteJank(), About, getAbout(), pullAbout(), pushAbout(), saveAbout(), sb(), useAboutDone() (+25 more)

### Community 38 - "types.ts"
Cohesion: 0.09
Nodes (32): GlassMaterial, LensMaterial, flake(), ThemeArt(), en, Language, vi, face() (+24 more)

### Community 39 - "Flow.tsx"
Cohesion: 0.12
Nodes (33): AGE_GROUPS, AgeGroup, Occupation, OCCUPATIONS, BY_CODE, COUNTRIES, countryName(), ENGLISH_HOME (+25 more)

### Community 40 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 41 - "Alex.tsx"
Cohesion: 0.10
Nodes (24): AlexChoice(), AlexLive(), EYES_FX, HOLD, Alex2D, AlexPixel, EYES, Face (+16 more)

### Community 42 - "blurLevel.ts"
Cohesion: 0.09
Nodes (29): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, countLiveBlur(), FRESH (+21 more)

### Community 43 - "GlassLayer.tsx"
Cohesion: 0.09
Nodes (26): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+18 more)

### Community 44 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (31): AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit(), Kind (+23 more)

### Community 45 - "ytmusic.ts"
Cohesion: 0.09
Nodes (30): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+22 more)

### Community 46 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 47 - "audioPlayer.ts"
Cohesion: 0.11
Nodes (24): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys, releaseForReload() (+16 more)

### Community 48 - "QueueSheet.tsx"
Cohesion: 0.09
Nodes (22): AudioModeHost(), closed(), DarkGlass(), openAudioMode(), setShown(), subs, useShown(), Cover() (+14 more)

### Community 49 - "PlayerTransition.tsx"
Cohesion: 0.08
Nodes (26): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), beginMotion(), endMotion(), endMotionAny() (+18 more)

### Community 50 - "ProfileHeroCard.tsx"
Cohesion: 0.11
Nodes (26): SwayLayer(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+18 more)

### Community 51 - "AccountDrawer.tsx"
Cohesion: 0.11
Nodes (26): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+18 more)

### Community 52 - "EditProfileScreen.tsx"
Cohesion: 0.15
Nodes (24): AvatarFrame(), Count(), CoverCropper(), band(), draw(), BORDER_COLORS, RingAvatar(), StreakAvatar() (+16 more)

### Community 53 - "HomeScreen"
Cohesion: 0.11
Nodes (24): HomeBento, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+16 more)

### Community 54 - "SwipeBack.tsx"
Cohesion: 0.10
Nodes (26): MotionCache(), on, setSliding(), subs, subscribe(), usePageSliding(), useSliding(), Who (+18 more)

### Community 55 - "currentAccount"
Cohesion: 0.17
Nodes (29): currentAccount(), profile, checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile() (+21 more)

### Community 56 - "log"
Cohesion: 0.13
Nodes (28): open(), report(), heapMB(), JankMonitor(), M, markRender(), marks, P (+20 more)

### Community 57 - "MyCollectionScreen"
Cohesion: 0.14
Nodes (25): CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles, PopButtons() (+17 more)

### Community 58 - "spotifyImport.ts"
Cohesion: 0.10
Nodes (30): Cached, cachedList(), core(), FALLBACK, fetchEmbed(), fetchRest(), fetchSpotifyList(), fromEmbed() (+22 more)

### Community 59 - "auth.ts"
Cohesion: 0.17
Nodes (27): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+19 more)

### Community 60 - "applog.ts"
Cohesion: 0.13
Nodes (26): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), chunkKey(), clearLog(), crumbs (+18 more)

### Community 61 - "ToonSnow.tsx"
Cohesion: 0.11
Nodes (25): run(), FallingFlake, FallingSnow(), Flake(), LAYERS, rng(), snowCapPath(), styles (+17 more)

### Community 62 - "RoomScreen.tsx"
Cohesion: 0.10
Nodes (26): landDockStrip(), hostControl(), onReaction(), Room, RoomMember, RoomPlaylist, playClock, CoverRing() (+18 more)

### Community 63 - "LyricsView.tsx"
Cohesion: 0.12
Nodes (28): useHeavyReady(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+20 more)

### Community 64 - "rooms.ts"
Cohesion: 0.17
Nodes (28): send(), Active, activeSubs, createRoom(), endLive(), entries, Entry, entry() (+20 more)

### Community 65 - "MyCollectionScreen.tsx"
Cohesion: 0.14
Nodes (23): myTracks(), songItems(), showToast(), addToCollection(), collectionHas(), getCollection(), read(), removeFromCollection() (+15 more)

### Community 66 - "Boarding"
Cohesion: 0.26
Nodes (28): Avatar(), Bars(), Boarding(), CountUp(), D(), Destinations(), Field(), Gap() (+20 more)

### Community 67 - "Popup.tsx"
Cohesion: 0.11
Nodes (24): ToggleRow(), Btn, clear(), middle(), PATCH, Piece(), PopCovers(), PopHero() (+16 more)

### Community 68 - "AppleDock.tsx"
Cohesion: 0.11
Nodes (20): amBottom(), AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), lastRef (+12 more)

### Community 69 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 70 - "perfFlags.ts"
Cohesion: 0.11
Nodes (22): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+14 more)

### Community 71 - "ref_expo_file_system"
Cohesion: 0.14
Nodes (18): copyIntoApp(), deleteAppFile(), rebaseAppFile(), deleteAppFile(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait() (+10 more)

### Community 72 - "skin.ts"
Cohesion: 0.10
Nodes (20): DOT_RED(), DotMark(), cache, cartoon(), DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT (+12 more)

### Community 73 - "AvatarFrame.tsx"
Cohesion: 0.15
Nodes (23): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+15 more)

### Community 74 - "vibrate.ts"
Cohesion: 0.11
Nodes (21): create(), toggle(), pick(), longPress(), open(), apply(), impactAsync(), ImpactFeedbackStyle (+13 more)

### Community 75 - "Cassette.tsx"
Cohesion: 0.13
Nodes (16): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+8 more)

### Community 76 - "EffectOverlay.tsx"
Cohesion: 0.19
Nodes (20): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+12 more)

### Community 77 - "collection.ts"
Cohesion: 0.13
Nodes (16): hsl(), TEX_SCALE, collectionBridge, buildPlaces(), CAPACITY, collectionCount(), CollectionList, CollectionSong (+8 more)

### Community 78 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 79 - "MomentsSection.tsx"
Cohesion: 0.16
Nodes (17): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+9 more)

### Community 80 - "ReactButton.tsx"
Cohesion: 0.19
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 81 - "alexBrain.ts"
Cohesion: 0.16
Nodes (19): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt(), now (+11 more)

### Community 82 - "appGate.ts"
Cohesion: 0.16
Nodes (16): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, loadSavedGate() (+8 more)

### Community 83 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 84 - "AuthScreen"
Cohesion: 0.19
Nodes (19): cleanUsername(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field(), forgot() (+11 more)

### Community 85 - "TopCluster.tsx"
Cohesion: 0.17
Nodes (15): openAccountDrawer(), CLUSTER_H, CLUSTER_W, styles, TopCluster(), useAccountMenu(), fetchNotifications(), markAllRead() (+7 more)

### Community 86 - "HomeMini.tsx"
Cohesion: 0.14
Nodes (16): release(), hapticSnap(), Covers, H, Look, Mini, Pic(), Row() (+8 more)

### Community 87 - "backdrop.tsx"
Cohesion: 0.21
Nodes (13): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, SMOKE_SKSL (+5 more)

### Community 88 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 89 - "AppBackground.tsx"
Cohesion: 0.22
Nodes (10): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground() (+2 more)

### Community 91 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 92 - "QrSheet.tsx"
Cohesion: 0.14
Nodes (10): QrCard(), find(), QrSheetHost(), setQrScanner(), subs, useOpen(), userLink(), shareMine() (+2 more)

### Community 93 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 94 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 95 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 96 - "backup.ts"
Cohesion: 0.27
Nodes (15): CHECKED(), HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor(), restore() (+7 more)

### Community 97 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 98 - "engineSetMode"
Cohesion: 0.29
Nodes (15): alone(), applyEq(), catchUp(), engineOn(), engineSetMode(), engineSetSpeed(), eqChanged(), glideTo() (+7 more)

### Community 99 - "LeafCanvas"
Cohesion: 0.41
Nodes (16): AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas(), pickEffect() (+8 more)

### Community 100 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 101 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 102 - "CardDeck.tsx"
Cohesion: 0.19
Nodes (11): CardDeck(), Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), Props (+3 more)

### Community 103 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 104 - "touchWatch.ts"
Cohesion: 0.17
Nodes (14): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+6 more)

### Community 105 - "blackbox.ts"
Cohesion: 0.20
Nodes (14): fmtTime(), getLog(), LogLine, logToText(), pad(), blackBoxSnapshot(), DAILY, lastSent (+6 more)

### Community 106 - "ActionSheetProvider"
Cohesion: 0.19
Nodes (10): ActionSheetProvider(), goArtist(), headerOf(), renderBody(), renderHead(), songActions(), InputBody(), mainArtist() (+2 more)

### Community 107 - "GlobeTexture"
Cohesion: 0.27
Nodes (5): GlobeTexture, hueOf(), text(), CollectionItem, itemKey()

### Community 108 - "coverTint.ts"
Cohesion: 0.23
Nodes (11): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+3 more)

### Community 109 - "MuseumScreen.tsx"
Cohesion: 0.26
Nodes (13): getListeningStreak(), getMuseumDay(), getMuseumMonth(), capKey(), dayKey(), MuseumScreen(), cell(), fmtMin() (+5 more)

### Community 110 - "shareLink.ts"
Cohesion: 0.26
Nodes (11): COVERS(), coverUrl(), HASHES(), hashOf(), sb(), syncSharedPlaylists(), linkForMyPlaylist(), sharedLink() (+3 more)

### Community 111 - "applyMode"
Cohesion: 0.34
Nodes (14): applyMode(), buildEq(), chainKey(), context(), crossfadeSource(), dropSource(), expected(), flog() (+6 more)

### Community 112 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 113 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 114 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.19
Nodes (11): apply(), listeners, setHistoryPaused(), browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient() (+3 more)

### Community 115 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 116 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 117 - "toonCover.ts"
Cohesion: 0.21
Nodes (11): hex(), jobs, line, lum(), mem, TOON_LIKED, TOON_PLAIN, ToonFace (+3 more)

### Community 118 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 119 - "coverGradient.ts"
Cohesion: 0.35
Nodes (9): accentOf(), cache, coverGradient(), css(), fromHsl(), gradientOf(), palette(), Rgb (+1 more)

### Community 121 - "fonts.ts"
Cohesion: 0.20
Nodes (8): DISPLAY_FONT, epochSubs, fontEpoch, fontsLoaded(), HAND_FONT, NO_FONT, POP_FONT, waiting

### Community 122 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 123 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 124 - "RoomSync.tsx"
Cohesion: 0.36
Nodes (9): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), roomPlaylistTracks(), setRoomPlayerBridge(), slimTrack() (+1 more)

### Community 125 - "lastThumb"
Cohesion: 0.33
Nodes (10): albumPlaylistId(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf() (+2 more)

### Community 126 - "searchMusic"
Cohesion: 0.24
Nodes (9): allButOne(), searchFiltered(), searchMusic(), searchOnce(), searchYouTube(), add(), topCard(), videoSong() (+1 more)

### Community 127 - "leaves.ts"
Cohesion: 0.29
Nodes (8): almond(), f(), LEAF_COLORS, LEAF_SVGS, makeLeafPaths(), midrib(), serrated(), sideVeins()

### Community 128 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 129 - "donations.ts"
Cohesion: 0.33
Nodes (8): build(), Donation, fetchFunding(), Milestone, num(), opt(), sb(), TopDonor

### Community 130 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 131 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 132 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 133 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 134 - "smokeTones.ts"
Cohesion: 0.32
Nodes (7): hex(), hexToRgb01(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), to255()

### Community 135 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 137 - "fileFor"
Cohesion: 0.33
Nodes (7): cacheDir(), fileFor(), fs(), fxPrefetch(), fxSupported(), safeName(), setEqOn()

### Community 140 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 141 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 143 - "currentAppIcon"
Cohesion: 0.33
Nodes (6): useIconNow(), applyOnLeave(), currentAppIcon(), nativeIcon(), parseWordIcon(), setAppIcon()

### Community 144 - "grayCover.ts"
Cohesion: 0.40
Nodes (5): cache, draw(), GREY, ROW, useGrayCover()

### Community 145 - "lib"
Cohesion: 0.40
Nodes (3): bufferSource(), lib(), streamSource()

### Community 147 - "buildChain"
Cohesion: 0.40
Nodes (3): buildChain(), impulse(), makeImpulse()

### Community 148 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 150 - "UpdateNotice.tsx"
Cohesion: 0.67
Nodes (3): AFFECTED, installedNativeVersion(), UpdateNotice()

### Community 152 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 153 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 155 - "setAlexLook"
Cohesion: 0.67
Nodes (3): setAlexLook(), pick(), rename()

## Knowledge Gaps
- **19 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `useTheme()` connect `useTheme` to `Tap.tsx`, `ref_react`, `HaloPlayer.tsx`, `HomeScreen.tsx`, `DeckSheet.tsx`, `RoomsPanel.tsx`, `LoopPost.tsx`, `useNav`, `Text`, `SearchScreen.tsx`, `LibraryScreen.tsx`, `layout.ts`, `kit.tsx`, `ActionSheet.tsx`, `NowPlayingScreen.tsx`, `SearchDiscover.tsx`, `SmartImage`, `ZyxDock.tsx`, `PlayerProvider.tsx`, `CollectionScreen.tsx`, `WrapScreen.tsx`, `T.tsx`, `LogScreen`, `useT`, `ThemeProvider.tsx`, `Flow.tsx`, `AlexMessage.tsx`, `Ambient.tsx`, `QueueSheet.tsx`, `PlayerTransition.tsx`, `ProfileHeroCard.tsx`, `AccountDrawer.tsx`, `EditProfileScreen.tsx`, `HomeScreen`, `SwipeBack.tsx`, `MyCollectionScreen`, `RoomScreen.tsx`, `MyCollectionScreen.tsx`, `Popup.tsx`, `AppleDock.tsx`, `Reorderable.tsx`, `MomentsSection.tsx`, `HomeMini.tsx`, `backdrop.tsx`, `AppBackground.tsx`, `ThemeShelf.tsx`, `TicketPost.tsx`, `CardDeck.tsx`, `ActionSheetProvider`, `MuseumScreen.tsx`, `AppIconScreen.tsx`, `fonts.ts`, `AppIconScreen`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.04538680395610351 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `useTheme`, `Tap.tsx`, `ref_react`, `HaloPlayer.tsx`, `HomeScreen.tsx`, `DeckSheet.tsx`, `RoomsPanel.tsx`, `LoopPost.tsx`, `useNav`, `SearchScreen.tsx`, `LibraryScreen.tsx`, `kit.tsx`, `ActionSheet.tsx`, `NowPlayingScreen.tsx`, `SearchDiscover.tsx`, `SmartImage`, `ZyxDock.tsx`, `CollectionScreen.tsx`, `VinylPlayer.tsx`, `FireplacePlayer.tsx`, `SoundSheet.tsx`, `T.tsx`, `BeachPlayer.tsx`, `LogScreen`, `useT`, `Flow.tsx`, `AlexMessage.tsx`, `QueueSheet.tsx`, `ProfileHeroCard.tsx`, `AccountDrawer.tsx`, `EditProfileScreen.tsx`, `HomeScreen`, `MyCollectionScreen`, `auth.ts`, `ToonSnow.tsx`, `RoomScreen.tsx`, `LyricsView.tsx`, `MyCollectionScreen.tsx`, `Popup.tsx`, `AppleDock.tsx`, `Cassette.tsx`, `MomentsSection.tsx`, `ReactButton.tsx`, `AuthScreen`, `HomeMini.tsx`, `SpaceLyrics.tsx`, `ThemeShelf.tsx`, `GenresStep.tsx`, `TicketPost.tsx`, `CardDeck.tsx`, `blackbox.ts`, `ActionSheetProvider`, `MuseumScreen.tsx`, `AppIconScreen.tsx`, `AppIconScreen`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `Tap.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.039190897597977246 - nodes in this community are weakly interconnected._
- **Why does `useT()` connect `useT` to `useTheme`, `Tap.tsx`, `ref_react`, `HaloPlayer.tsx`, `HomeScreen.tsx`, `DeckSheet.tsx`, `RoomsPanel.tsx`, `LoopPost.tsx`, `useNav`, `Text`, `SearchScreen.tsx`, `LibraryScreen.tsx`, `ActionSheet.tsx`, `NowPlayingScreen.tsx`, `SearchDiscover.tsx`, `SmartImage`, `ZyxDock.tsx`, `PlayerProvider.tsx`, `CollectionScreen.tsx`, `VinylPlayer.tsx`, `FireplacePlayer.tsx`, `SoundSheet.tsx`, `T.tsx`, `BeachPlayer.tsx`, `LogScreen`, `Flow.tsx`, `AlexMessage.tsx`, `QueueSheet.tsx`, `AccountDrawer.tsx`, `EditProfileScreen.tsx`, `HomeScreen`, `MyCollectionScreen`, `auth.ts`, `applog.ts`, `RoomScreen.tsx`, `LyricsView.tsx`, `MyCollectionScreen.tsx`, `Popup.tsx`, `AppleDock.tsx`, `MomentsSection.tsx`, `AuthScreen`, `TopCluster.tsx`, `HomeMini.tsx`, `ThemeShelf.tsx`, `QrSheet.tsx`, `ActionSheetProvider`, `MuseumScreen.tsx`, `AppIconScreen.tsx`, `AppIconScreen`, `UpdateNotice.tsx`?**
  _High betweenness centrality (0.035) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.04331612162937464 - nodes in this community are weakly interconnected._
- **Should `HaloPlayer.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.04667268894911172 - nodes in this community are weakly interconnected._