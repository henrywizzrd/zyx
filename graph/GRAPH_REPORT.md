# Graph Report - code  (2026-12-19)

## Corpus Check
- 307 files · ~398,421 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 3802 nodes · 13553 edges · 154 communities (139 shown, 15 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 86 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- auth.ts
- WrapScreen.tsx
- MyCollectionScreen.tsx
- db.ts
- fxEngine.ts
- ThemeProvider.tsx
- useNav
- applog.ts
- Glass.tsx
- Tap
- log
- appIcons.ts
- HomeScreen.tsx
- alex.ts
- useT
- AudioModeSheet.tsx
- ProfileHeroCard.tsx
- LibraryScreen.tsx
- useTheme
- ThemeStudioScreen.tsx
- ActionSheet.tsx
- NowPlayingScreen.tsx
- SearchScreen.tsx
- ytmusic
- AppleDock.tsx
- HaloPlayer.tsx
- 015_music_rooms.sql
- PopKit.tsx
- FloatingDock.tsx
- EditProfileScreen.tsx
- JankMonitor.tsx
- frames.ts
- AlexMessage.tsx
- CollectionScreen.tsx
- VinylPlayer.tsx
- currentAccount
- LogScreen.tsx
- downloads.ts
- PlayerProvider.tsx
- Text
- Ambient.tsx
- audioPlayer.ts
- useDraggable.ts
- perfFlags.ts
- QrSheet.tsx
- kit.tsx
- LookStep.tsx
- community.ts
- PostCard.tsx
- HomeScreen
- LiveTabScreen.tsx
- ImportScreen.tsx
- public.profiles
- LyricsView.tsx
- rooms.ts
- ytmusic.ts
- ref_expo_vector_icons
- EffectOverlay.tsx
- SupportScreen.tsx
- GlassLayer.tsx
- useScreenSize
- HomeBento.tsx
- sleepTimer.ts
- PlayerTransition.tsx
- lyrics.ts
- backdrop.tsx
- appGate.ts
- ref_react_native_reanimated
- Reorderable.tsx
- ReactButton.tsx
- trending-sync/index.ts
- SpaceLyrics.tsx
- AdminScreen.tsx
- ZyxDock
- alexBrain.ts
- GenresStep.tsx
- SearchDiscover.tsx
- public.note_player_wanted
- ScreenSize.tsx
- DockIcons.tsx
- ArtistScreen.tsx
- shareLink.ts
- TicketPost.tsx
- TopCluster.tsx
- FileCache
- 001_init.sql
- T.tsx
- player-cache.mjs
- social.ts
- lab-publish.js
- ref_react_native
- Alex.tsx
- AlexFlat.tsx
- ArtistCard.tsx
- PostComposer.tsx
- AlexScreen.tsx
- backup.ts
- recommend.ts
- 020_notifications.sql
- ref_react
- coverTint.ts
- presence.ts
- lastThumb
- InsideStep.tsx
- images.ts
- ThemeTransition.tsx
- crashReports.ts
- AccountDrawer
- coverGradient.ts
- liquidEpoch.ts
- AppIconScreen.tsx
- getBrowseSession
- ref_fs
- genreCache.ts
- GlassLab.tsx
- AppBackground.tsx
- android-signing.js
- CommentsPopup.tsx
- walk
- leaves.ts
- loadFonts
- android-release-tuning.js
- CoverCropper
- engine.ts
- AppIconScreen
- i18n/index.ts
- ArtistScreen
- public
- ref_react_native_async_storage_async_storage
- lab-prune.js
- alexEyes.ts
- currentAppIcon
- SwipeBack
- FxSource
- VinylProps
- snowflakes.ts
- Ctx
- public.reposts
- 018_comment_threads.sql
- Bridge
- crossfade.ts
- build-number.js
- matchAll
- 007_trending.sql
- 014_donations.sql
- NativeIcons
- polyfills.ts
- 010_app_gate.sql
- public.set_room_cover

## God Nodes (most connected - your core abstractions)
1. `Text()` - 330 edges
2. `useTheme()` - 293 edges
3. `Tap()` - 245 edges
4. `useT()` - 211 edges
5. `log()` - 143 edges
6. `kvSet()` - 95 edges
7. `SmartImage()` - 91 edges
8. `kvGet()` - 90 edges
9. `useNav()` - 90 edges
10. `currentAccount()` - 81 edges

## Surprising Connections (you probably didn't know these)
- `set()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/Slider.tsx → src/components/haptics.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `row()` --calls--> `Text()`  [EXTRACTED]
  src/components/AccountDrawer.tsx → src/components/T.tsx
- `open()` --calls--> `log()`  [EXTRACTED]
  src/components/AlexBubble.tsx → src/data/applog.ts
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

## Communities (154 total, 15 thin omitted)

### Community 0 - "auth.ts"
Cohesion: 0.05
Nodes (96): AlexPixel, CountryPicker(), choose(), fold(), styles, About, AGE_GROUPS, AgeGroup (+88 more)

### Community 1 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (82): Star(), styles, WrapPill(), open(), artistCode(), Avatar(), Bars(), Boarding() (+74 more)

### Community 3 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (50): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+42 more)

### Community 4 - "db.ts"
Cohesion: 0.06
Nodes (66): renderBody(), playlistItems(), addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, dbVersion() (+58 more)

### Community 5 - "fxEngine.ts"
Cohesion: 0.07
Nodes (57): AppUpdater(), musicBusy(), stopMusic(), bgStats, audio(), Api, applyMode(), Buf (+49 more)

### Community 6 - "ThemeProvider.tsx"
Cohesion: 0.07
Nodes (57): setAutoLensHandler(), setAutoLensState(), GlassMaterial, LensMaterial, migrateMaterial(), ACCENT_IDS, AccentId, ACCENTS (+49 more)

### Community 7 - "useNav"
Cohesion: 0.07
Nodes (51): useContentInsets(), squareRadius(), SegmentSwitch(), useAlexLook(), Noti, getMutuals(), useListening(), ArtistPage (+43 more)

### Community 8 - "applog.ts"
Cohesion: 0.08
Nodes (53): activeAt, blackBox(), chunkKey(), clearLog(), crumbs, crumbsWithin(), DayMeta, flushLog() (+45 more)

### Community 9 - "Glass.tsx"
Cohesion: 0.06
Nodes (50): AlexBubble(), open(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles (+42 more)

### Community 10 - "Tap"
Cohesion: 0.07
Nodes (50): SmartImage(), CardDeck(), Deck(), goTo(), settle(), DeckCard(), DeckItem, mod() (+42 more)

### Community 11 - "log"
Cohesion: 0.07
Nodes (54): hits, noteJank(), log(), setLogContext(), syncSession(), kvGet(), kvSet(), setRoomCover() (+46 more)

### Community 13 - "HomeScreen.tsx"
Cohesion: 0.08
Nodes (46): SearchFocus(), styles, getTopArtists(), useDbVersion(), artistRefKey(), explore(), findArtist(), homeFeed() (+38 more)

### Community 14 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 15 - "useT"
Cohesion: 0.09
Nodes (43): useActionSheet(), Avatar(), useOpenAttachment(), ReactionGlyph(), PeoplePopup(), fmtCount(), HostChip(), LIVE_RED (+35 more)

### Community 16 - "AudioModeSheet.tsx"
Cohesion: 0.07
Nodes (40): Airplay, airplay(), AudioModeHost(), DarkGlass(), openAudioMode(), OutputChip(), Piece(), PRESETS (+32 more)

### Community 17 - "ProfileHeroCard.tsx"
Cohesion: 0.07
Nodes (46): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+38 more)

### Community 18 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (40): BoldIcon(), PLANE_D, RepostIcon(), ProfileTab, openMyQr(), sheet(), dismissPublicSwitchNotice(), publicSwitchNotice() (+32 more)

### Community 19 - "useTheme"
Cohesion: 0.12
Nodes (40): useRenderProbe(), FrostFill(), OfflineBanner(), styles, cleanTag(), ProfileEditSheet(), styles, DockPreview() (+32 more)

### Community 20 - "ThemeStudioScreen.tsx"
Cohesion: 0.06
Nodes (37): outline(), RoomTicket(), flake(), ThemeArt(), GlassTile(), face(), MediaTile(), NEON_COLORS (+29 more)

### Community 21 - "ActionSheet.tsx"
Cohesion: 0.06
Nodes (37): ActionRow(), ActionSheetProvider(), goArtist(), titleBar(), BentoTile(), ChipsRow(), Colors, Content (+29 more)

### Community 22 - "NowPlayingScreen.tsx"
Cohesion: 0.08
Nodes (40): useSheetOpen(), useBounce(), cache, render(), VectorIcon(), VectorOp, crumb(), useLyrics() (+32 more)

### Community 23 - "SearchScreen.tsx"
Cohesion: 0.07
Nodes (39): EnterFrom, noteOrientation(), useRotateEnter(), SplitPane(), circle, HEADER_GAP, HEADER_H, HEADER_SIDE (+31 more)

### Community 24 - "ytmusic"
Cohesion: 0.07
Nodes (39): play(), Item, ListenStats, PlayContext, RecentItem, Taste, WrapData, ArtistRef (+31 more)

### Community 25 - "AppleDock.tsx"
Cohesion: 0.07
Nodes (38): AM, amBottom(), amEndPadding(), Cell(), lastRef, LENS, SNAP, SQUISH (+30 more)

### Community 26 - "HaloPlayer.tsx"
Cohesion: 0.07
Nodes (32): CloseZone(), MaskedView, QueueSheet(), row(), Slider(), set(), useProgress(), ACircle (+24 more)

### Community 27 - "015_music_rooms.sql"
Cohesion: 0.12
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 28 - "PopKit.tsx"
Cohesion: 0.10
Nodes (37): CreateRoomPopup(), create(), label(), myPlaylists(), alpha(), AVATAR_COLORS, canCopy(), CloseIcon() (+29 more)

### Community 29 - "FloatingDock.tsx"
Cohesion: 0.08
Nodes (34): DropPreview(), DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles, withAlpha() (+26 more)

### Community 30 - "EditProfileScreen.tsx"
Cohesion: 0.11
Nodes (33): DOT_WELL_DARK, Icon, openAccountDrawer(), styles, subs, SUPPORT, AvatarFrame(), CenterItem (+25 more)

### Community 31 - "JankMonitor.tsx"
Cohesion: 0.09
Nodes (31): AppleDock(), armHold(), begin(), release(), squish(), startLensUI(), BaseCell(), DOCK_SPRING (+23 more)

### Community 32 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FREE_FRAMES, IMG (+3 more)

### Community 33 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (35): Alex(), AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close() (+27 more)

### Community 34 - "CollectionScreen.tsx"
Cohesion: 0.09
Nodes (33): useDockCollapse(), FadeBottom(), MaskedView, GlassScroll(), DotMark(), Stagger(), StretchyBg(), styles (+25 more)

### Community 35 - "VinylPlayer.tsx"
Cohesion: 0.11
Nodes (35): markRender(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder, FALLBACK (+27 more)

### Community 36 - "currentAccount"
Cohesion: 0.14
Nodes (33): currentAccount(), copyIntoApp(), deleteAppFile(), rebaseAppFile(), checkNameTag(), CoverTone, CropRect, deleteFile() (+25 more)

### Community 37 - "LogScreen.tsx"
Cohesion: 0.09
Nodes (28): dayOf(), fmtTime(), KEEP_DAYS, LogTag, logToText(), pad(), useLog(), isStableBuild() (+20 more)

### Community 38 - "downloads.ts"
Cohesion: 0.11
Nodes (34): songActions(), getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey() (+26 more)

### Community 39 - "PlayerProvider.tsx"
Cohesion: 0.09
Nodes (31): bigThumb(), alexReact(), setLastPlaySecs(), localUri(), checkNetwork(), isOnline(), listeners, schedule() (+23 more)

### Community 40 - "Text"
Cohesion: 0.10
Nodes (30): FollowRow, PersonPopup(), InlineComments(), like(), row(), LoopPost, feedKey(), rankPage() (+22 more)

### Community 41 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 42 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (24): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+16 more)

### Community 43 - "useDraggable.ts"
Cohesion: 0.11
Nodes (24): ArtSlab(), MaskedView, targetAnchor(), targetPosition(), useFrame(), clampV(), MiniPlayer(), styles (+16 more)

### Community 44 - "perfFlags.ts"
Cohesion: 0.10
Nodes (26): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+18 more)

### Community 45 - "QrSheet.tsx"
Cohesion: 0.08
Nodes (22): Cam, cam(), QrScannerHost(), Scanner(), add(), btn(), onCode(), styles (+14 more)

### Community 46 - "kit.tsx"
Cohesion: 0.09
Nodes (23): DOT_D, DOT_L, DotPal, styles, Vinyl(), NeedleStep(), afterLanding(), styles (+15 more)

### Community 47 - "LookStep.tsx"
Cohesion: 0.14
Nodes (24): AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles (+16 more)

### Community 48 - "community.ts"
Cohesion: 0.14
Nodes (28): cache, load(), send(), styles, addReply(), Comment, coverCache, deleteComment() (+20 more)

### Community 49 - "PostCard.tsx"
Cohesion: 0.13
Nodes (26): useAttachCover(), AttachmentCard(), AttachThumb(), PostCard(), comment(), like(), menu(), openPost() (+18 more)

### Community 50 - "HomeScreen"
Cohesion: 0.08
Nodes (17): HomeSwitcher(), useOffline(), onHomeReselect(), RequestableTab, shownSubs, subs, tabSubs, HomeEditScreen() (+9 more)

### Community 51 - "LiveTabScreen.tsx"
Cohesion: 0.11
Nodes (26): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+18 more)

### Community 52 - "ImportScreen.tsx"
Cohesion: 0.12
Nodes (28): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+20 more)

### Community 53 - "public.profiles"
Cohesion: 0.16
Nodes (25): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+17 more)

### Community 54 - "LyricsView.tsx"
Cohesion: 0.12
Nodes (28): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsView() (+20 more)

### Community 55 - "rooms.ts"
Cohesion: 0.18
Nodes (27): open(), Active, activeSubs, createRoom(), endLive(), entries, entry(), getActiveRoom() (+19 more)

### Community 56 - "ytmusic.ts"
Cohesion: 0.09
Nodes (22): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+14 more)

### Community 57 - "ref_expo_vector_icons"
Cohesion: 0.10
Nodes (17): Person, styles, InlineHandle, BURST_IN, COUNT_IN, MaskView, notchPath(), styles (+9 more)

### Community 58 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 59 - "SupportScreen.tsx"
Cohesion: 0.13
Nodes (19): build(), Donation, fetchFunding(), Funding, Milestone, num(), opt(), readFundingCache() (+11 more)

### Community 60 - "GlassLayer.tsx"
Cohesion: 0.13
Nodes (17): engineName(), Ctx, GlassLayer(), LAYER_SLOTS, LayerCtx, LayerSlot, report(), useGlassLayer() (+9 more)

### Community 61 - "useScreenSize"
Cohesion: 0.28
Nodes (23): useScreenSize(), FadeLayer(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower() (+15 more)

### Community 62 - "HomeBento.tsx"
Cohesion: 0.18
Nodes (18): HOME_TAB_ORDER, HomeBento, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile() (+10 more)

### Community 63 - "sleepTimer.ts"
Cohesion: 0.17
Nodes (18): ExtraAction, SheetAction, close(), pickSleep(), PRESETS, useSleepTimerSheet(), cancelSleepTimer(), emit() (+10 more)

### Community 64 - "PlayerTransition.tsx"
Cohesion: 0.12
Nodes (17): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), CloseCfg, Ctx, FADE_LAND (+9 more)

### Community 65 - "lyrics.ts"
Cohesion: 0.17
Nodes (17): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+9 more)

### Community 66 - "backdrop.tsx"
Cohesion: 0.19
Nodes (15): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useCoverTint() (+7 more)

### Community 67 - "appGate.ts"
Cohesion: 0.18
Nodes (17): supabase, AppGateLock(), styles, appBuildNumber(), channelName(), check(), GateState, getState() (+9 more)

### Community 68 - "ref_react_native_reanimated"
Cohesion: 0.17
Nodes (15): H, h(), hapticPress(), hapticSnap(), hapticTick(), PressScaleCtx, SPRING, APressable (+7 more)

### Community 69 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 70 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (15): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+7 more)

### Community 71 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 72 - "SpaceLyrics.tsx"
Cohesion: 0.22
Nodes (17): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+9 more)

### Community 73 - "AdminScreen.tsx"
Cohesion: 0.20
Nodes (17): useSession(), AdminDeviceScreen(), ask(), view(), AdminScreen(), ago(), Chip(), Device (+9 more)

### Community 74 - "ZyxDock"
Cohesion: 0.18
Nodes (13): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), DockTab(), ZyxDock() (+5 more)

### Community 75 - "alexBrain.ts"
Cohesion: 0.16
Nodes (17): AlexPhase, BASE_EN, BASE_VI, baseFor(), ENGLISH_HOME, inflight, isStudent(), moodAt() (+9 more)

### Community 76 - "GenresStep.tsx"
Cohesion: 0.15
Nodes (13): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+5 more)

### Community 77 - "SearchDiscover.tsx"
Cohesion: 0.18
Nodes (13): Discover, DiscoverSide(), loadTaste(), SearchDiscover(), styles, Tab, TABS, useDiscover() (+5 more)

### Community 78 - "public.note_player_wanted"
Cohesion: 0.17
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 79 - "ScreenSize.tsx"
Cohesion: 0.13
Nodes (10): CropRect, SPRING, styles, Props, ReorderableScrollView(), ReorderContext, ReorderContextValue, Size (+2 more)

### Community 80 - "DockIcons.tsx"
Cohesion: 0.20
Nodes (14): FALLBACK, ICONS, Id, LiveGlyph(), myPosition(), RoomSync(), Sync(), markRoomStarted() (+6 more)

### Community 81 - "ArtistScreen.tsx"
Cohesion: 0.26
Nodes (11): PICK_W, PickCard(), styles, coverEdgeSunk(), coverTray(), dotSunk(), TRAY_PAD, RecentCard() (+3 more)

### Community 82 - "shareLink.ts"
Cohesion: 0.23
Nodes (13): openComposer(), setPlaylistPublic(), COVERS(), coverUrl(), HASHES(), hashOf(), sb(), syncSharedPlaylists() (+5 more)

### Community 83 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 84 - "TopCluster.tsx"
Cohesion: 0.20
Nodes (13): CLUSTER_H, CLUSTER_W, styles, TopCluster(), useAccountMenu(), fetchNotifications(), markAllRead(), NotiKind (+5 more)

### Community 85 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 86 - "001_init.sql"
Cohesion: 0.17
Nodes (10): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.library_backups, public.my_about(), public.set_about() (+2 more)

### Community 87 - "T.tsx"
Cohesion: 0.16
Nodes (10): cache, DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT, material(), rgb(), SkinId (+2 more)

### Community 88 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 89 - "social.ts"
Cohesion: 0.32
Nodes (13): AttachKind, Author, createPost(), deletePost(), isServerId(), key(), readPosts(), sb() (+5 more)

### Community 90 - "lab-publish.js"
Cohesion: 0.18
Nodes (12): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, meta (+4 more)

### Community 91 - "ref_react_native"
Cohesion: 0.19
Nodes (5): BackdropBlur(), BlurTargetCtx, InsideBlurTargetCtx, Props, Action

### Community 92 - "Alex.tsx"
Cohesion: 0.22
Nodes (9): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+1 more)

### Community 93 - "AlexFlat.tsx"
Cohesion: 0.21
Nodes (8): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze(), TabFadeCtx

### Community 94 - "ArtistCard.tsx"
Cohesion: 0.18
Nodes (10): ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, MEDIA_W, MediaCard() (+2 more)

### Community 95 - "PostComposer.tsx"
Cohesion: 0.19
Nodes (12): AttachPicker(), section(), tabBtn(), ComposerHost(), composerListeners, entryToAttach(), PostComposer(), post() (+4 more)

### Community 96 - "AlexScreen.tsx"
Cohesion: 0.14
Nodes (13): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexMood, AlexPalette, AlexSolid, setAlexLook() (+5 more)

### Community 97 - "backup.ts"
Cohesion: 0.26
Nodes (13): CHECKED(), collectionBridge, HASH(), hashOf(), markBackupDirty(), restore(), restoreShared(), sb() (+5 more)

### Community 98 - "recommend.ts"
Cohesion: 0.18
Nodes (13): artistKey(), GENRE_QUERY, genreCache, genreQuery(), genreSongs(), noteListen(), radioCache, sessionArtistSkips (+5 more)

### Community 99 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 100 - "ref_react"
Cohesion: 0.23
Nodes (4): Cover(), SPRING, styles, lazyScreen()

### Community 101 - "coverTint.ts"
Cohesion: 0.24
Nodes (10): thumbCandidates(), build(), CoverTint, hex(), hsl(), pick(), rgba(), subs (+2 more)

### Community 102 - "presence.ts"
Cohesion: 0.29
Nodes (11): PresenceReporter(), clearListening(), getListening(), getMyFollowingCount(), getShowListening(), Listening, reportListening(), sb() (+3 more)

### Community 103 - "lastThumb"
Cohesion: 0.26
Nodes (13): albumPlaylistId(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf() (+5 more)

### Community 104 - "InsideStep.tsx"
Cohesion: 0.22
Nodes (12): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+4 more)

### Community 105 - "images.ts"
Cohesion: 0.27
Nodes (9): pickRoomPhoto(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), pickPhoto(), pick() (+1 more)

### Community 106 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 107 - "crashReports.ts"
Cohesion: 0.21
Nodes (8): AFFECTED, installedNativeVersion(), UpdateNotice(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), initSentry()

### Community 108 - "AccountDrawer"
Cohesion: 0.26
Nodes (9): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+1 more)

### Community 109 - "coverGradient.ts"
Cohesion: 0.30
Nodes (10): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), palette(), Rgb (+2 more)

### Community 110 - "liquidEpoch.ts"
Cohesion: 0.20
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 111 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 112 - "getBrowseSession"
Cohesion: 0.25
Nodes (11): getBrowseSession(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getSuggestions(), getYTLyrics(), rawShelves() (+3 more)

### Community 113 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 114 - "genreCache.ts"
Cohesion: 0.31
Nodes (9): prefetchThumbs(), cachedGenre(), GENRE_CARD, inflight, key(), loadGenre(), mem, warmGenres() (+1 more)

### Community 115 - "GlassLab.tsx"
Cohesion: 0.33
Nodes (9): liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest() (+1 more)

### Community 116 - "AppBackground.tsx"
Cohesion: 0.47
Nodes (7): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), VideoBg(), isSkin()

### Community 117 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 118 - "CommentsPopup.tsx"
Cohesion: 0.33
Nodes (7): CommentsPopup(), load(), remove(), send(), styles, addComment(), timeAgo()

### Community 119 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 120 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 122 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 123 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 124 - "engine.ts"
Cohesion: 0.36
Nodes (7): getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine()

### Community 125 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 126 - "i18n/index.ts"
Cohesion: 0.39
Nodes (6): TABLES, Translate, en, Language, LANGUAGES, vi

### Community 127 - "ArtistScreen"
Cohesion: 0.32
Nodes (7): ArtistScreen(), openCard(), openMore(), shelfKind(), shelvesEl(), toggleFollow(), MaskedView

### Community 128 - "public"
Cohesion: 0.25
Nodes (4): public.handle_new_user(), public.set_username(), public.change_username(), public.user_by_username()

### Community 129 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.38
Nodes (6): getAudio(), getAudioOnce(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 130 - "lab-prune.js"
Cohesion: 0.29
Nodes (3): { createClient }, db, fs

### Community 131 - "alexEyes.ts"
Cohesion: 0.33
Nodes (5): Ctx, AlexReaction, AlexReactionEvent, alexScroll, subs

### Community 132 - "currentAppIcon"
Cohesion: 0.29
Nodes (7): useIconNow(), applyOnLeave(), currentAppIcon(), nativeIcon(), parseWordIcon(), setAppIcon(), useNavStack()

### Community 133 - "SwipeBack"
Cohesion: 0.38
Nodes (5): SwipeBack(), leaveWorklet(), onActivate(), onDeactivate(), swipeLog()

### Community 136 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 138 - "public.reposts"
Cohesion: 0.53
Nodes (5): public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 139 - "018_comment_threads.sql"
Cohesion: 0.47
Nodes (5): comment_likes_user, post_comments_parent, post_comments_same_post, public.comment_likes, public.post_comments_same_post()

### Community 141 - "crossfade.ts"
Cohesion: 0.60
Nodes (4): apply(), audio(), listeners, setCrossfade()

### Community 142 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 143 - "matchAll"
Cohesion: 0.83
Nodes (4): matchAll(), frame(), report(), worker()

### Community 144 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 145 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **15 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `auth.ts`, `WrapScreen.tsx`, `MyCollectionScreen.tsx`, `db.ts`, `useNav`, `Glass.tsx`, `Tap`, `HomeScreen.tsx`, `useT`, `AudioModeSheet.tsx`, `ProfileHeroCard.tsx`, `LibraryScreen.tsx`, `useTheme`, `ThemeStudioScreen.tsx`, `ActionSheet.tsx`, `NowPlayingScreen.tsx`, `SearchScreen.tsx`, `AppleDock.tsx`, `HaloPlayer.tsx`, `PopKit.tsx`, `FloatingDock.tsx`, `EditProfileScreen.tsx`, `JankMonitor.tsx`, `AlexMessage.tsx`, `CollectionScreen.tsx`, `VinylPlayer.tsx`, `LogScreen.tsx`, `perfFlags.ts`, `QrSheet.tsx`, `kit.tsx`, `LookStep.tsx`, `community.ts`, `PostCard.tsx`, `HomeScreen`, `LiveTabScreen.tsx`, `ImportScreen.tsx`, `LyricsView.tsx`, `ref_expo_vector_icons`, `SupportScreen.tsx`, `HomeBento.tsx`, `appGate.ts`, `ref_react_native_reanimated`, `ReactButton.tsx`, `SpaceLyrics.tsx`, `AdminScreen.tsx`, `ZyxDock`, `GenresStep.tsx`, `SearchDiscover.tsx`, `ScreenSize.tsx`, `DockIcons.tsx`, `ArtistScreen.tsx`, `TicketPost.tsx`, `T.tsx`, `ArtistCard.tsx`, `PostComposer.tsx`, `AlexScreen.tsx`, `ref_react`, `InsideStep.tsx`, `AccountDrawer`, `AppIconScreen.tsx`, `GlassLab.tsx`, `CommentsPopup.tsx`, `CoverCropper`, `AppIconScreen`, `ArtistScreen`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `auth.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.05096102980074061 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `auth.ts`, `WrapScreen.tsx`, `MyCollectionScreen.tsx`, `ThemeProvider.tsx`, `useNav`, `Glass.tsx`, `Tap`, `HomeScreen.tsx`, `useT`, `AudioModeSheet.tsx`, `ProfileHeroCard.tsx`, `LibraryScreen.tsx`, `ThemeStudioScreen.tsx`, `ActionSheet.tsx`, `NowPlayingScreen.tsx`, `SearchScreen.tsx`, `AppleDock.tsx`, `HaloPlayer.tsx`, `PopKit.tsx`, `FloatingDock.tsx`, `EditProfileScreen.tsx`, `JankMonitor.tsx`, `AlexMessage.tsx`, `CollectionScreen.tsx`, `LogScreen.tsx`, `PlayerProvider.tsx`, `Text`, `Ambient.tsx`, `useDraggable.ts`, `QrSheet.tsx`, `kit.tsx`, `LookStep.tsx`, `community.ts`, `PostCard.tsx`, `HomeScreen`, `LiveTabScreen.tsx`, `ImportScreen.tsx`, `ref_expo_vector_icons`, `SupportScreen.tsx`, `useScreenSize`, `HomeBento.tsx`, `PlayerTransition.tsx`, `backdrop.tsx`, `appGate.ts`, `Reorderable.tsx`, `AdminScreen.tsx`, `ZyxDock`, `SearchDiscover.tsx`, `ScreenSize.tsx`, `ArtistScreen.tsx`, `TicketPost.tsx`, `ref_react_native`, `ArtistCard.tsx`, `PostComposer.tsx`, `AlexScreen.tsx`, `ref_react`, `ThemeTransition.tsx`, `AccountDrawer`, `AppIconScreen.tsx`, `AppBackground.tsx`, `CommentsPopup.tsx`, `CoverCropper`, `AppIconScreen`, `i18n/index.ts`, `ArtistScreen`?**
  _High betweenness centrality (0.062) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06456908344733242 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `auth.ts`, `WrapScreen.tsx`, `db.ts`, `fxEngine.ts`, `ThemeProvider.tsx`, `useNav`, `applog.ts`, `Glass.tsx`, `appIcons.ts`, `HomeScreen.tsx`, `useT`, `LibraryScreen.tsx`, `useTheme`, `ActionSheet.tsx`, `NowPlayingScreen.tsx`, `ytmusic`, `JankMonitor.tsx`, `AlexMessage.tsx`, `VinylPlayer.tsx`, `downloads.ts`, `PlayerProvider.tsx`, `useDraggable.ts`, `perfFlags.ts`, `QrSheet.tsx`, `kit.tsx`, `LookStep.tsx`, `HomeScreen`, `LiveTabScreen.tsx`, `ImportScreen.tsx`, `rooms.ts`, `ref_expo_vector_icons`, `SupportScreen.tsx`, `GlassLayer.tsx`, `lyrics.ts`, `appGate.ts`, `alexBrain.ts`, `GenresStep.tsx`, `DockIcons.tsx`, `TopCluster.tsx`, `backup.ts`, `recommend.ts`, `coverTint.ts`, `crashReports.ts`, `coverGradient.ts`, `liquidEpoch.ts`, `loadFonts`, `currentAppIcon`, `SwipeBack`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._
- **Should `frameLayers.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.02631578947368421 - nodes in this community are weakly interconnected._
- **Should `MyCollectionScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05964912280701754 - nodes in this community are weakly interconnected._