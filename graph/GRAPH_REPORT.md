# Graph Report - code  (2026-12-23)

## Corpus Check
- 337 files · ~452,936 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4323 nodes · 15486 edges · 154 communities (139 shown, 15 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 114 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- ref_react
- useTheme
- ref_react_native_reanimated
- WrapScreen.tsx
- kit.tsx
- Text
- MyCollectionScreen.tsx
- Glass.tsx
- SearchScreen.tsx
- LogScreen.tsx
- appIcons.ts
- HomeScreen.tsx
- LibraryScreen.tsx
- alex.ts
- NowPlayingScreen.tsx
- db.ts
- SectionScreen.tsx
- FireplacePlayer.tsx
- kvSet
- DeckSheet.tsx
- fxEngine.ts
- Flow.tsx
- auth.ts
- SmartImage
- CollectionScreen.tsx
- skin.ts
- VinylPlayer.tsx
- PlayerProvider.tsx
- ActionSheet.tsx
- 015_music_rooms.sql
- BeachPlayer.tsx
- SwipeBack.tsx
- applog.ts
- ThemeProvider.tsx
- PostComposer.tsx
- rooms.ts
- audioPlayer.ts
- layout.ts
- FramePlayer.tsx
- frames.ts
- SoundSheet.tsx
- log
- public.profiles
- EditProfileScreen.tsx
- audio
- AlexMessage.tsx
- downloads.ts
- Ambient.tsx
- EffectOverlay.tsx
- coverTint.ts
- types.ts
- perfFlags.ts
- ProfileHeroCard.tsx
- PopKit.tsx
- PlayerTransition.tsx
- hapticTick
- community.ts
- BordersScreen.tsx
- LoopPost.tsx
- GenreScreen.tsx
- ThemeStudioScreen.tsx
- MinimalPlayer.tsx
- ytmusic.ts
- QrSheet.tsx
- CreateRoomPopup.tsx
- HomeBento.tsx
- MuseumScreen.tsx
- LyricsView.tsx
- soundcloudImport.ts
- AvatarFrame.tsx
- Nav.tsx
- SupportScreen.tsx
- ref_react_native_svg
- Reorderable.tsx
- HaloPlayer.tsx
- currentAccount
- RoomScreen.tsx
- appGate.ts
- lyrics.ts
- ReactButton.tsx
- LiveTabScreen.tsx
- useScreenSize
- cacheGet
- blurLevel.ts
- GlassLayer.tsx
- PostCard.tsx
- Track
- AppBackground.tsx
- ThemeShelf.tsx
- ref_shopify_react_native_skia
- getBrowseSession
- trending-sync/index.ts
- TicketPost.tsx
- look.ts
- AccountDrawer
- Alex.tsx
- RoomsPanel.tsx
- SpaceLyrics.tsx
- lab-publish.js
- ref_expo_file_system
- vibrate.ts
- touchWatch.ts
- social.ts
- FileCache
- public.note_player_wanted
- player-cache.mjs
- AlexFlat.tsx
- presence.ts
- useDraggable
- alexBrain.ts
- 001_init.sql
- 020_notifications.sql
- liquidEpoch.ts
- public
- ThemeTransition.tsx
- CommentsPopup.tsx
- fonts.ts
- ref_fs
- walk
- ref_react_native_async_storage_async_storage
- android-signing.js
- StatsScreen.tsx
- android-release-tuning.js
- CoverCropper
- lab-prune.js
- AudioModeSheet.tsx
- alexEyes.ts
- searchMusic
- FxSource
- VinylProps
- snowflakes.ts
- smokeTones.ts
- public.post_rows
- CommentsPopup
- FeedList.tsx
- Bridge
- build-number.js
- matchAll
- Props
- 007_trending.sql
- 014_donations.sql
- squish
- squish
- setAlexLook
- setAppIcon
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 364 edges
2. `useTheme()` - 310 edges
3. `Tap()` - 273 edges
4. `useT()` - 235 edges
5. `log()` - 159 edges
6. `SmartImage()` - 103 edges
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
- `play()` --indirect_call--> `toTrack()`  [INFERRED]
  src/components/AlexBubble.tsx → src/music/lazy.ts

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

### Community 0 - "ref_react"
Cohesion: 0.05
Nodes (69): DOT_WELL_DARK, drawerDim, DrawerPush(), drawerShift, Icon, pushSubs, styles, subs (+61 more)

### Community 1 - "useTheme"
Cohesion: 0.06
Nodes (85): Cell(), AppleDockLand(), useContentInsets(), EditHome(), HomeResetButton(), useHomeReset(), FrostFill(), ToonBadge() (+77 more)

### Community 2 - "ref_react_native_reanimated"
Cohesion: 0.04
Nodes (73): AM, amBottom(), amEndPadding(), AppleDock(), armHold(), squish(), startLensUI(), BaseCell() (+65 more)

### Community 3 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (86): Star(), styles, toon, TOON_STARS, open(), artistCode(), Avatar(), Bars() (+78 more)

### Community 5 - "kit.tsx"
Cohesion: 0.05
Nodes (62): AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles (+54 more)

### Community 6 - "Text"
Cohesion: 0.05
Nodes (57): card(), fade(), mini(), tile(), titleBar(), InputBody(), FollowerStack(), styles (+49 more)

### Community 7 - "MyCollectionScreen.tsx"
Cohesion: 0.07
Nodes (44): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+36 more)

### Community 8 - "Glass.tsx"
Cohesion: 0.06
Nodes (54): bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin(), AG, AppleGlass() (+46 more)

### Community 9 - "SearchScreen.tsx"
Cohesion: 0.06
Nodes (54): readCovers(), useFrame(), Discover, DiscoverGrid(), DiscoverSide(), HeroCard(), Item, loadTaste() (+46 more)

### Community 10 - "LogScreen.tsx"
Cohesion: 0.07
Nodes (51): DayMeta, dayOf(), getDayLines(), KEEP_DAYS, listLogDays(), LogTag, isStableBuild(), crashReportsOn() (+43 more)

### Community 11 - "appIcons.ts"
Cohesion: 0.03
Nodes (7): AppIcon, native, PARTNER_ICONS, WORD_COLORS, WORD_SHAPES, WordColor, WordShape

### Community 12 - "HomeScreen.tsx"
Cohesion: 0.06
Nodes (56): AlexBubble(), play(), BUBBLE_MIN, Zzz(), HOME_TAB_ORDER, HEADER_SIDE, MaskedView, ScrollEdge() (+48 more)

### Community 13 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (46): PLANE_D, TOON_GAP, ProfileTab, openMyQr(), ReorderableScrollView(), sheet(), dismissPublicSwitchNotice(), publicSwitchNotice() (+38 more)

### Community 14 - "alex.ts"
Cohesion: 0.03
Nodes (15): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+7 more)

### Community 15 - "NowPlayingScreen.tsx"
Cohesion: 0.07
Nodes (49): useSheetOpen(), squareRadius(), subscribeOpen(), useQueueOpen(), cache, render(), VectorIcon(), VectorOp (+41 more)

### Community 16 - "db.ts"
Cohesion: 0.08
Nodes (53): addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, deletePlaylist(), getArtistListening(), getHoursThisMonth() (+45 more)

### Community 17 - "SectionScreen.tsx"
Cohesion: 0.09
Nodes (43): getTopArtists(), isSaved(), setSaved(), useDbVersion(), ArtistRef, artistRefKey(), charts(), explore() (+35 more)

### Community 18 - "FireplacePlayer.tsx"
Cohesion: 0.05
Nodes (34): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+26 more)

### Community 19 - "kvSet"
Cohesion: 0.07
Nodes (50): pickMessage(), noteJank(), pickFor(), taste(), useAlexSay(), syncSession(), kvGet(), kvSet() (+42 more)

### Community 20 - "DeckSheet.tsx"
Cohesion: 0.08
Nodes (48): DeckKey(), DeckSheet(), close(), custom(), solo(), LabelStyle, Ruler(), pick() (+40 more)

### Community 21 - "fxEngine.ts"
Cohesion: 0.05
Nodes (43): Api, Buf, buildChain(), buildEq(), cacheDir(), Ctx, eq, EQ_Q (+35 more)

### Community 22 - "Flow.tsx"
Cohesion: 0.10
Nodes (46): CountryPicker(), choose(), fold(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation (+38 more)

### Community 23 - "auth.ts"
Cohesion: 0.10
Nodes (46): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+38 more)

### Community 24 - "SmartImage"
Cohesion: 0.10
Nodes (38): Cover(), SmartImage(), GlassScroll(), Mini, Pic(), ARTIST_W, ArtistCard(), styles (+30 more)

### Community 25 - "CollectionScreen.tsx"
Cohesion: 0.07
Nodes (39): FadeBottom(), MaskedView, Action, fetchSharedPlaylist(), setPlaylistCover(), setPlaylistPublic(), batchOf(), downloadProgress() (+31 more)

### Community 26 - "skin.ts"
Cohesion: 0.08
Nodes (35): countLiveBlur(), BlurTargetCtx, InsideBlurTargetCtx, Props, HazeFill(), alpha(), LibraryCornerPill(), SegmentSwitch() (+27 more)

### Community 27 - "VinylPlayer.tsx"
Cohesion: 0.09
Nodes (41): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce(), AnimatedSvgCircle (+33 more)

### Community 28 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (40): bigThumb(), bgStats, localUri(), artistKey(), GENRE_QUERY, genreCache, genreQuery(), genreSongs() (+32 more)

### Community 29 - "ActionSheet.tsx"
Cohesion: 0.06
Nodes (33): ActionRow(), ActionSheetProvider(), goArtist(), renderBody(), songActions(), BentoTile(), ChipsRow(), Colors (+25 more)

### Community 30 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 31 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (38): CloseZone(), usePlayerTransition(), QueueSheet, useSoundSheet(), BeachScene, buildBeach(), band(), foamShape() (+30 more)

### Community 32 - "SwipeBack.tsx"
Cohesion: 0.08
Nodes (36): begin(), DOCK_SPRING, dockCollapse, setDockCollapsed(), target, useDockCollapse(), beginMotion(), beginMotionAny() (+28 more)

### Community 33 - "applog.ts"
Cohesion: 0.09
Nodes (39): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), chunkKey(), clearLog(), crumbs (+31 more)

### Community 34 - "ThemeProvider.tsx"
Cohesion: 0.09
Nodes (38): hits, setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), isAccentId(), deviceCountry(), deviceTrendingRegion() (+30 more)

### Community 35 - "PostComposer.tsx"
Cohesion: 0.09
Nodes (34): composerListeners, myTracks(), styles, albumItems(), CARD_IN, Item, pickRoomFile(), pickRoomPhoto() (+26 more)

### Community 36 - "rooms.ts"
Cohesion: 0.13
Nodes (38): create(), send(), myPosition(), RoomSync(), Sync(), Active, activeSubs, createRoom() (+30 more)

### Community 37 - "audioPlayer.ts"
Cohesion: 0.09
Nodes (28): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+20 more)

### Community 38 - "layout.ts"
Cohesion: 0.09
Nodes (34): DropPreview(), clamp(), computeLayout(), DOCK_GAP, DOCK_PADDING, DOCK_THICKNESS, dockCell(), dockRect() (+26 more)

### Community 39 - "FramePlayer.tsx"
Cohesion: 0.09
Nodes (33): Backdrop, css(), EASY, fmt(), FrameNowPlaying(), small(), tile(), Hsl (+25 more)

### Community 40 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 41 - "SoundSheet.tsx"
Cohesion: 0.12
Nodes (33): SheetColors, liveSleepTimer(), PRESETS, sleepLeftMinutes(), useSleepTimerSheet(), Label(), SleepTile(), SoundSheetBody() (+25 more)

### Community 42 - "log"
Cohesion: 0.11
Nodes (32): open(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M, markRender(), marks (+24 more)

### Community 43 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 44 - "EditProfileScreen.tsx"
Cohesion: 0.14
Nodes (32): AvatarFrame(), RingAvatar(), checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile() (+24 more)

### Community 45 - "audio"
Cohesion: 0.17
Nodes (32): audio(), alone(), applyEq(), applyMode(), bufferSource(), catchUp(), chainKey(), context() (+24 more)

### Community 46 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (32): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+24 more)

### Community 47 - "downloads.ts"
Cohesion: 0.12
Nodes (33): getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey(), dir() (+25 more)

### Community 48 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 49 - "EffectOverlay.tsx"
Cohesion: 0.12
Nodes (30): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+22 more)

### Community 50 - "coverTint.ts"
Cohesion: 0.10
Nodes (28): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+20 more)

### Community 51 - "types.ts"
Cohesion: 0.11
Nodes (29): GlassMaterial, LensMaterial, flake(), ThemeArt(), Language, face(), AccentId, defaultTheme (+21 more)

### Community 52 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 53 - "ProfileHeroCard.tsx"
Cohesion: 0.11
Nodes (27): Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh(), Inside() (+19 more)

### Community 54 - "PopKit.tsx"
Cohesion: 0.13
Nodes (26): alpha(), AVATAR_COLORS, CloseIcon(), colorFor(), CoverBox(), Digit(), FloatPopup(), PopButton() (+18 more)

### Community 55 - "PlayerTransition.tsx"
Cohesion: 0.09
Nodes (24): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), HeavyContext, LIGHT_OPEN, useHeavyReady() (+16 more)

### Community 56 - "hapticTick"
Cohesion: 0.10
Nodes (19): release(), put(), DetentSlider(), follow(), nearest(), SPRING, H, h() (+11 more)

### Community 57 - "community.ts"
Cohesion: 0.16
Nodes (28): add(), alexReact(), addComment(), addReply(), coverCache, deleteComment(), fetchComments(), fetchCommentTree() (+20 more)

### Community 58 - "BordersScreen.tsx"
Cohesion: 0.15
Nodes (23): openAccountDrawer(), Count(), BORDER_COLORS, StreakAvatar(), styles, CLUSTER_H, CLUSTER_W, styles (+15 more)

### Community 59 - "LoopPost.tsx"
Cohesion: 0.12
Nodes (25): useActionSheet(), InlineComments(), like(), load(), row(), send(), BoldIcon(), BURST_IN (+17 more)

### Community 60 - "GenreScreen.tsx"
Cohesion: 0.13
Nodes (23): prefetchThumbs(), StretchyBg(), styles, useStretchScroll(), checkNetwork(), isOnline(), listeners, PROBES (+15 more)

### Community 61 - "ThemeStudioScreen.tsx"
Cohesion: 0.09
Nodes (21): NEON_COLORS, SHOWN_PRESETS, styles, TOON_SCENE_THUMBS, ToonMini(), useThrottle(), POP_ACCENTS, POP_LINE_WIDTH (+13 more)

### Community 62 - "MinimalPlayer.tsx"
Cohesion: 0.09
Nodes (18): usePlayerActive(), Size, SizeContext, Slider(), set(), lineWidth(), Volume, DARK (+10 more)

### Community 63 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 64 - "QrSheet.tsx"
Cohesion: 0.09
Nodes (17): Cam, cam(), QrScannerHost(), styles, subs, useOpen(), QrCard(), add() (+9 more)

### Community 65 - "CreateRoomPopup.tsx"
Cohesion: 0.12
Nodes (22): CreateRoomPopup(), label(), toggle(), myPlaylists(), canCopy(), copyText(), AText, selectionAsync() (+14 more)

### Community 66 - "HomeBento.tsx"
Cohesion: 0.14
Nodes (20): HomeBento, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+12 more)

### Community 67 - "MuseumScreen.tsx"
Cohesion: 0.13
Nodes (21): CardDeck(), Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), Props (+13 more)

### Community 68 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (25): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsProps (+17 more)

### Community 69 - "soundcloudImport.ts"
Cohesion: 0.13
Nodes (25): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+17 more)

### Community 70 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (24): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+16 more)

### Community 71 - "Nav.tsx"
Cohesion: 0.09
Nodes (22): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), OFFICE (+14 more)

### Community 72 - "SupportScreen.tsx"
Cohesion: 0.13
Nodes (19): build(), Donation, fetchFunding(), Funding, Milestone, num(), opt(), readFundingCache() (+11 more)

### Community 73 - "ref_react_native_svg"
Cohesion: 0.13
Nodes (21): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+13 more)

### Community 74 - "Reorderable.tsx"
Cohesion: 0.13
Nodes (20): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+12 more)

### Community 75 - "HaloPlayer.tsx"
Cohesion: 0.13
Nodes (21): DOT_RED(), DotMark(), ACircle, APath, DotGrid(), fmt(), HALO_BGS, HaloNowPlaying() (+13 more)

### Community 76 - "currentAccount"
Cohesion: 0.14
Nodes (22): onCode(), currentAccount(), fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb() (+14 more)

### Community 77 - "RoomScreen.tsx"
Cohesion: 0.13
Nodes (20): LyricsView(), hostControl(), RoomPlaylist, playClock, CoverRing(), fmtTime(), HostQueue(), ListenerPlaylist() (+12 more)

### Community 78 - "appGate.ts"
Cohesion: 0.15
Nodes (19): supabase, AppGateLock(), appBuildNumber(), channelName(), check(), GateState, getState(), listeners (+11 more)

### Community 79 - "lyrics.ts"
Cohesion: 0.16
Nodes (18): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+10 more)

### Community 80 - "ReactButton.tsx"
Cohesion: 0.17
Nodes (18): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+10 more)

### Community 81 - "LiveTabScreen.tsx"
Cohesion: 0.14
Nodes (19): LIVE_RED, Bone(), Pulse(), RowBones(), HEADER_GAP, HEADER_H, Room, useStill() (+11 more)

### Community 82 - "useScreenSize"
Cohesion: 0.30
Nodes (22): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+14 more)

### Community 83 - "cacheGet"
Cohesion: 0.20
Nodes (21): persistPending(), CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markBackupDirty(), markNow() (+13 more)

### Community 84 - "blurLevel.ts"
Cohesion: 0.14
Nodes (20): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, FRESH, HAS_LIVE_BLUR (+12 more)

### Community 85 - "GlassLayer.tsx"
Cohesion: 0.14
Nodes (16): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+8 more)

### Community 86 - "PostCard.tsx"
Cohesion: 0.19
Nodes (18): AttachmentCard(), PostCard(), comment(), like(), menu(), openPost(), repost(), soon() (+10 more)

### Community 87 - "Track"
Cohesion: 0.14
Nodes (20): HeardItem, ListenStats, Taste, WrapData, isDownloaded(), fillKept(), getKept(), ids (+12 more)

### Community 88 - "AppBackground.tsx"
Cohesion: 0.18
Nodes (13): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+5 more)

### Community 89 - "ThemeShelf.tsx"
Cohesion: 0.10
Nodes (6): Card, SHELF, Style, ACCENT_IDS, ACCENTS, Shade

### Community 90 - "ref_shopify_react_native_skia"
Cohesion: 0.19
Nodes (14): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, SMOKE_SKSL (+6 more)

### Community 91 - "getBrowseSession"
Cohesion: 0.17
Nodes (20): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getCollection(), getExploreShelves() (+12 more)

### Community 92 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 93 - "TicketPost.tsx"
Cohesion: 0.15
Nodes (15): ActionBox(), Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg() (+7 more)

### Community 94 - "look.ts"
Cohesion: 0.17
Nodes (9): bar(), DeckLook, deckLook(), hsl(), hueOf(), Airplay, airplay(), OutputChip() (+1 more)

### Community 95 - "AccountDrawer"
Cohesion: 0.18
Nodes (13): AccountDrawer(), close(), go(), row(), Sweep(), Box(), HistoryVisual(), HomeVisual() (+5 more)

### Community 96 - "Alex.tsx"
Cohesion: 0.20
Nodes (14): Alex(), AlexChoice(), AlexLive(), EYES_FX, HOLD, AlexPixel, alexGlow(), alexLayers() (+6 more)

### Community 97 - "RoomsPanel.tsx"
Cohesion: 0.23
Nodes (15): Avatar(), PopInput(), fmtCount(), HostChip(), LiveArt(), LiveBadge(), liveFor(), RoomCard() (+7 more)

### Community 98 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 99 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 100 - "ref_expo_file_system"
Cohesion: 0.21
Nodes (12): copyIntoApp(), deleteAppFile(), rebaseAppFile(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp() (+4 more)

### Community 101 - "vibrate.ts"
Cohesion: 0.15
Nodes (15): longPress(), toggle(), follow(), open(), apply(), impactAsync(), ImpactFeedbackStyle, listeners (+7 more)

### Community 102 - "touchWatch.ts"
Cohesion: 0.15
Nodes (16): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+8 more)

### Community 103 - "social.ts"
Cohesion: 0.29
Nodes (14): AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX, readPosts() (+6 more)

### Community 104 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 105 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 106 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 107 - "AlexFlat.tsx"
Cohesion: 0.19
Nodes (9): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze(), TabFadeCtx (+1 more)

### Community 108 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 109 - "useDraggable"
Cohesion: 0.23
Nodes (11): targetPosition(), anchorKey(), isOver(), targetKey(), useDraggable(), afterMerge(), cancel(), finish() (+3 more)

### Community 110 - "alexBrain.ts"
Cohesion: 0.20
Nodes (13): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt(), now (+5 more)

### Community 111 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 112 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 113 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 114 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 115 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 116 - "CommentsPopup.tsx"
Cohesion: 0.18
Nodes (8): styles, cache, InlineHandle, styles, Comment, NeedAccount, ThreadComment, Post

### Community 117 - "fonts.ts"
Cohesion: 0.18
Nodes (9): face(), DISPLAY_FONT, epochSubs, fontEpoch, fontsLoaded(), HAND_FONT, NO_FONT, POP_FONT (+1 more)

### Community 118 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 119 - "walk"
Cohesion: 0.24
Nodes (8): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), rawShelves(), walk(), txt()

### Community 120 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 121 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 122 - "StatsScreen.tsx"
Cohesion: 0.28
Nodes (7): SQUIRCLE, fmtNum(), Range, rangeSpec(), StatsScreen(), card(), styles

### Community 123 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 124 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 125 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 126 - "AudioModeSheet.tsx"
Cohesion: 0.43
Nodes (6): AudioModeHost(), closed(), openAudioMode(), setShown(), subs, useShown()

### Community 127 - "alexEyes.ts"
Cohesion: 0.33
Nodes (5): Ctx, AlexReaction, AlexReactionEvent, alexScroll, subs

### Community 128 - "searchMusic"
Cohesion: 0.43
Nodes (6): allButOne(), collect(), searchFiltered(), searchMusic(), searchOnce(), topCard()

### Community 131 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 132 - "smokeTones.ts"
Cohesion: 0.38
Nodes (6): hex(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), to255()

### Community 133 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 134 - "CommentsPopup"
Cohesion: 0.60
Nodes (4): CommentsPopup(), load(), remove(), send()

### Community 135 - "FeedList.tsx"
Cohesion: 0.70
Nodes (4): feedKey(), rankPage(), score(), useFeed()

### Community 137 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 138 - "matchAll"
Cohesion: 0.83
Nodes (4): matchAll(), frame(), report(), worker()

### Community 140 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 141 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 144 - "setAlexLook"
Cohesion: 0.67
Nodes (3): setAlexLook(), pick(), rename()

### Community 145 - "setAppIcon"
Cohesion: 0.67
Nodes (3): applyOnLeave(), nativeIcon(), setAppIcon()

## Knowledge Gaps
- **15 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `ref_react`, `useTheme`, `ref_react_native_reanimated`, `WrapScreen.tsx`, `kit.tsx`, `MyCollectionScreen.tsx`, `Glass.tsx`, `SearchScreen.tsx`, `LogScreen.tsx`, `HomeScreen.tsx`, `LibraryScreen.tsx`, `NowPlayingScreen.tsx`, `SectionScreen.tsx`, `FireplacePlayer.tsx`, `DeckSheet.tsx`, `Flow.tsx`, `auth.ts`, `SmartImage`, `CollectionScreen.tsx`, `skin.ts`, `VinylPlayer.tsx`, `ActionSheet.tsx`, `BeachPlayer.tsx`, `applog.ts`, `PostComposer.tsx`, `FramePlayer.tsx`, `SoundSheet.tsx`, `EditProfileScreen.tsx`, `AlexMessage.tsx`, `perfFlags.ts`, `ProfileHeroCard.tsx`, `PopKit.tsx`, `hapticTick`, `BordersScreen.tsx`, `LoopPost.tsx`, `GenreScreen.tsx`, `ThemeStudioScreen.tsx`, `MinimalPlayer.tsx`, `QrSheet.tsx`, `CreateRoomPopup.tsx`, `HomeBento.tsx`, `MuseumScreen.tsx`, `LyricsView.tsx`, `Nav.tsx`, `SupportScreen.tsx`, `ref_react_native_svg`, `HaloPlayer.tsx`, `currentAccount`, `RoomScreen.tsx`, `appGate.ts`, `ReactButton.tsx`, `LiveTabScreen.tsx`, `PostCard.tsx`, `ThemeShelf.tsx`, `TicketPost.tsx`, `look.ts`, `AccountDrawer`, `Alex.tsx`, `RoomsPanel.tsx`, `SpaceLyrics.tsx`, `CommentsPopup.tsx`, `fonts.ts`, `StatsScreen.tsx`, `CoverCropper`, `CommentsPopup`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.04603669089650398 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `ref_react`, `useTheme`, `WrapScreen.tsx`, `kit.tsx`, `Text`, `Glass.tsx`, `LogScreen.tsx`, `appIcons.ts`, `HomeScreen.tsx`, `LibraryScreen.tsx`, `db.ts`, `SectionScreen.tsx`, `FireplacePlayer.tsx`, `kvSet`, `fxEngine.ts`, `auth.ts`, `VinylPlayer.tsx`, `PlayerProvider.tsx`, `ActionSheet.tsx`, `SwipeBack.tsx`, `applog.ts`, `ThemeProvider.tsx`, `rooms.ts`, `layout.ts`, `FramePlayer.tsx`, `audio`, `AlexMessage.tsx`, `downloads.ts`, `coverTint.ts`, `perfFlags.ts`, `GenreScreen.tsx`, `ytmusic.ts`, `QrSheet.tsx`, `soundcloudImport.ts`, `Nav.tsx`, `SupportScreen.tsx`, `currentAccount`, `appGate.ts`, `lyrics.ts`, `LiveTabScreen.tsx`, `cacheGet`, `GlassLayer.tsx`, `Track`, `getBrowseSession`, `vibrate.ts`, `touchWatch.ts`, `FileCache`, `useDraggable`, `alexBrain.ts`, `liquidEpoch.ts`, `fonts.ts`, `ref_react_native_async_storage_async_storage`, `searchMusic`, `setAppIcon`?**
  _High betweenness centrality (0.054) - this node is a cross-community bridge._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.05819079527420208 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `ref_react`, `ref_react_native_reanimated`, `WrapScreen.tsx`, `kit.tsx`, `Text`, `MyCollectionScreen.tsx`, `Glass.tsx`, `SearchScreen.tsx`, `LogScreen.tsx`, `HomeScreen.tsx`, `LibraryScreen.tsx`, `NowPlayingScreen.tsx`, `SectionScreen.tsx`, `DeckSheet.tsx`, `Flow.tsx`, `SmartImage`, `CollectionScreen.tsx`, `skin.ts`, `PlayerProvider.tsx`, `ActionSheet.tsx`, `SwipeBack.tsx`, `ThemeProvider.tsx`, `PostComposer.tsx`, `layout.ts`, `EditProfileScreen.tsx`, `AlexMessage.tsx`, `Ambient.tsx`, `ProfileHeroCard.tsx`, `PopKit.tsx`, `PlayerTransition.tsx`, `BordersScreen.tsx`, `LoopPost.tsx`, `GenreScreen.tsx`, `ThemeStudioScreen.tsx`, `MinimalPlayer.tsx`, `QrSheet.tsx`, `CreateRoomPopup.tsx`, `HomeBento.tsx`, `MuseumScreen.tsx`, `Nav.tsx`, `SupportScreen.tsx`, `Reorderable.tsx`, `HaloPlayer.tsx`, `currentAccount`, `RoomScreen.tsx`, `appGate.ts`, `LiveTabScreen.tsx`, `useScreenSize`, `PostCard.tsx`, `AppBackground.tsx`, `ThemeShelf.tsx`, `ref_shopify_react_native_skia`, `TicketPost.tsx`, `AccountDrawer`, `Alex.tsx`, `RoomsPanel.tsx`, `useDraggable`, `ThemeTransition.tsx`, `CommentsPopup.tsx`, `fonts.ts`, `StatsScreen.tsx`, `CoverCropper`, `CommentsPopup`?**
  _High betweenness centrality (0.047) - this node is a cross-community bridge._
- **Should `ref_react_native_reanimated` be split into smaller, more focused modules?**
  _Cohesion score 0.03882741215298 - nodes in this community are weakly interconnected._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05811965811965812 - nodes in this community are weakly interconnected._