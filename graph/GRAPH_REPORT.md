# Graph Report - code  (2026-12-25)

## Corpus Check
- 363 files · ~480,505 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4660 nodes · 17016 edges · 166 communities (147 shown, 19 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 125 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- useT
- Tap.tsx
- fxEngine.ts
- CollectionScreen.tsx
- WrapScreen.tsx
- LibraryScreen.tsx
- Text
- SearchScreen.tsx
- HaloPlayer.tsx
- NowPlayingScreen.tsx
- ThemeStudioScreen.tsx
- useTheme
- MyCollectionScreen.tsx
- hapticTick
- appIcons.ts
- UpdatePopup.tsx
- LogScreen.tsx
- ref_react_native_reanimated
- ActionSheet.tsx
- alex.ts
- Popup.tsx
- PlayerProvider.tsx
- db.ts
- Flow.tsx
- applog.ts
- ThemeProvider.tsx
- 015_music_rooms.sql
- community.ts
- FireplacePlayer.tsx
- ref_react_native
- SmartImage
- log
- SwipeBack.tsx
- LoopPost.tsx
- useScreenSize
- frames.ts
- BeachPlayer.tsx
- audioPlayer.ts
- AlexMessage.tsx
- DeckSheet
- kvSet
- downloads.ts
- ToonSnow.tsx
- importJob.ts
- public.profiles
- skin.ts
- ZyxDock.tsx
- pages.tsx
- SettingsScreen.tsx
- perfFlags.ts
- Ambient.tsx
- profile.ts
- AccountDrawer.tsx
- rooms.ts
- kit.tsx
- PlayerTransition.tsx
- FloatingDock.tsx
- ProfileHeroCard.tsx
- GlassLayer.tsx
- Track
- Cassette.tsx
- images.ts
- StreakAvatar.tsx
- Alex.tsx
- ytmusic.ts
- coverTint.ts
- backdrop.tsx
- LyricsView.tsx
- soundcloudImport.ts
- Modal
- RoomCoverPicker.tsx
- components/layout.ts
- useDraggable.ts
- vibrate.ts
- DeckSheet.tsx
- SupportScreen.tsx
- AppGateLock.tsx
- AppleDock.tsx
- PostCard
- AlexScreen.tsx
- AvatarFrame.tsx
- ThemeStudioScreen
- EffectOverlay.tsx
- ref_react
- motion.ts
- MomentsSection.tsx
- ReactButton.tsx
- cacheGet
- coverGradient.ts
- blurLevel.ts
- HomeBento.tsx
- currentAccount
- trending-sync/index.ts
- kvGet
- SpaceLyrics.tsx
- TicketPost.tsx
- AuthScreen
- QrScanner.tsx
- sleepTimer.ts
- alexBrain.ts
- lab-publish.js
- AdminScreen.tsx
- touchWatch.ts
- FileCache
- lastThumb
- LeafCanvas
- public.note_player_wanted
- player-cache.mjs
- PlayerLookScreen.tsx
- presence.ts
- GlassWarning.tsx
- ref_fs
- import-missing.test.js
- AlexBubble.tsx
- MiniPlayer.tsx
- liquidEpoch.ts
- 001_init.sql
- 020_notifications.sql
- FrostFill.tsx
- RoomScreen.tsx
- public
- app-update.test.js
- lyrics.ts
- RoomSync.tsx
- ZyxDock
- AppIconScreen.tsx
- getBrowseSession
- loadFonts
- zing.ts
- GlassLab.tsx
- vinylFlags.ts
- leaves.ts
- ref_react_native_async_storage_async_storage
- android-signing.js
- walk
- ThemeTransition.tsx
- AppIconScreen
- snowflakes.ts
- app-source.js
- lab-prune.js
- android-release-tuning.js
- Ctx
- currentAppIcon
- VinylProps
- scenes.ts
- public.post_rows
- GlobeHandle
- setFilter
- a11y.ts
- grayCover.ts
- Bridge
- Props
- RoomTicket.tsx
- Props
- 007_trending.sql
- 014_donations.sql
- squish
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 393 edges
2. `useTheme()` - 326 edges
3. `Tap()` - 281 edges
4. `useT()` - 261 edges
5. `log()` - 181 edges
6. `SmartImage()` - 117 edges
7. `kvSet()` - 110 edges
8. `kvGet()` - 104 edges
9. `useNav()` - 95 edges
10. `LibraryScreen()` - 93 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `row()` --calls--> `Text()`  [EXTRACTED]
  src/components/AccountDrawer.tsx → src/components/T.tsx
- `AppleDock()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/haptics.ts
- `AppleDock()` --indirect_call--> `prewarmPlayer()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/PlayerTransition.tsx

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

## Communities (166 total, 19 thin omitted)

### Community 0 - "useT"
Cohesion: 0.04
Nodes (105): LoopPost, Covers, EditHome(), H, HomeResetButton(), Look, Mini, Pic() (+97 more)

### Community 1 - "Tap.tsx"
Cohesion: 0.05
Nodes (95): FollowRow, PersonPopup(), useContentInsets(), FollowerStack(), styles, AG, AppleGlass(), EDGE (+87 more)

### Community 2 - "fxEngine.ts"
Cohesion: 0.04
Nodes (88): alone(), Api, applyEq(), applyMode(), Buf, bufferSource(), buildChain(), buildEq() (+80 more)

### Community 3 - "CollectionScreen.tsx"
Cohesion: 0.06
Nodes (69): useActionSheet(), play(), prefetchThumbs(), FadeBottom(), MaskedView, GlassScroll(), squareRadius(), SnowLayer() (+61 more)

### Community 4 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (84): GREY_DARK, GREY_LIGHT, Star(), styles, toon, TOON_STARS, open(), artistCode() (+76 more)

### Community 5 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (69): CoverCropper(), band(), draw(), DOCK_SPRING, target, useDockCollapse(), BoldIcon(), RepostIcon() (+61 more)

### Community 6 - "Text"
Cohesion: 0.05
Nodes (75): Quick(), OutputChip(), InlineComments(), like(), row(), CardDeck(), Deck(), goTo() (+67 more)

### Community 7 - "SearchScreen.tsx"
Cohesion: 0.05
Nodes (66): useGlass(), useRotateEnter(), useSearchLayout(), Browse(), name(), Discover, DiscoverGrid(), DiscoverSide() (+58 more)

### Community 9 - "HaloPlayer.tsx"
Cohesion: 0.06
Nodes (62): openAudioMode(), useHeavyReady(), LyricsView(), DOTS, CloseZone(), usePlayerActive(), Slider(), useSoundSheet() (+54 more)

### Community 10 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (62): useSheetOpen(), markRender(), useRenderProbe(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph() (+54 more)

### Community 11 - "ThemeStudioScreen.tsx"
Cohesion: 0.05
Nodes (58): GlassMaterial, LensMaterial, HomeArt, LINE, paint(), SCENES, SearchArt, LIGHT_DARK (+50 more)

### Community 12 - "useTheme"
Cohesion: 0.09
Nodes (58): CreateRoomPopup(), label(), myPlaylists(), cache, styles, HomeBento, alpha(), Avatar() (+50 more)

### Community 13 - "MyCollectionScreen.tsx"
Cohesion: 0.07
Nodes (44): fx(), Globe, Props, RECTS, GlobeTexture, hsl(), hueOf(), TEX_SCALE (+36 more)

### Community 14 - "hapticTick"
Cohesion: 0.07
Nodes (50): put(), H, h(), hapticPress(), hapticSnap(), hapticTick(), set(), haptic() (+42 more)

### Community 16 - "UpdatePopup.tsx"
Cohesion: 0.08
Nodes (49): Ask, Bar(), firstStep(), go(), Icon(), offerUpdate(), Sheet(), startUpdate() (+41 more)

### Community 17 - "LogScreen.tsx"
Cohesion: 0.08
Nodes (42): DayMeta, dayOf(), getDayLines(), KEEP_DAYS, listLogDays(), LogTag, isStableBuild(), crashReportsOn() (+34 more)

### Community 18 - "ref_react_native_reanimated"
Cohesion: 0.06
Nodes (38): BackdropBlur(), clamp(), done(), CropRect, SPRING, styles, computeSlots(), Geometry (+30 more)

### Community 19 - "ActionSheet.tsx"
Cohesion: 0.05
Nodes (41): ActionSheetProvider(), goArtist(), headerOf(), Confirm, Content, CustomBody, ExtraAction, Header (+33 more)

### Community 20 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 21 - "Popup.tsx"
Cohesion: 0.08
Nodes (38): renderHead(), CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles (+30 more)

### Community 22 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (45): bigThumb(), bgStats, setLastPlaySecs(), localUri(), isOnline(), schedule(), set(), makeT() (+37 more)

### Community 23 - "db.ts"
Cohesion: 0.08
Nodes (48): songItems(), alexReact(), addToPlaylist(), addToPlaylistAt(), changed(), ContextKind, DB, deletePlaylist() (+40 more)

### Community 24 - "Flow.tsx"
Cohesion: 0.10
Nodes (44): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+36 more)

### Community 25 - "applog.ts"
Cohesion: 0.08
Nodes (45): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), checkFrameLoop(), chunkKey(), clearLog() (+37 more)

### Community 26 - "ThemeProvider.tsx"
Cohesion: 0.08
Nodes (43): hits, setAutoLensHandler(), setAutoLensState(), isLens(), migrateMaterial(), EnterFrom, noteOrientation(), isAccentId() (+35 more)

### Community 27 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 28 - "community.ts"
Cohesion: 0.10
Nodes (41): styles, Person, styles, load(), send(), feedKey(), rankPage(), score() (+33 more)

### Community 29 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (33): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+25 more)

### Community 30 - "ref_react_native"
Cohesion: 0.13
Nodes (32): cleanLayout(), DEFAULT, getSearchLayout(), one(), sameLayout(), SEARCH_LAYOUTS, SEARCH_TABS, SearchKindOfLayout (+24 more)

### Community 31 - "SmartImage"
Cohesion: 0.11
Nodes (32): Cover(), SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles (+24 more)

### Community 32 - "log"
Cohesion: 0.09
Nodes (39): open(), AFFECTED, installedNativeVersion(), UpdateNotice(), log(), setLogContext(), Cached, cachedList() (+31 more)

### Community 33 - "SwipeBack.tsx"
Cohesion: 0.09
Nodes (35): release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M (+27 more)

### Community 34 - "LoopPost.tsx"
Cohesion: 0.08
Nodes (33): InlineHandle, BURST_IN, COUNT_IN, MaskView, notchPath(), PLANE_D, styles, useAttachCover() (+25 more)

### Community 35 - "useScreenSize"
Cohesion: 0.11
Nodes (38): PlayerDots(), usePlayerTransition(), useScreenSize(), useVinylFlags(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen (+30 more)

### Community 36 - "frames.ts"
Cohesion: 0.05
Nodes (14): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, frameScale() (+6 more)

### Community 37 - "BeachPlayer.tsx"
Cohesion: 0.09
Nodes (32): BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes(), Map (+24 more)

### Community 38 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (28): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+20 more)

### Community 39 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (35): Alex(), AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close() (+27 more)

### Community 40 - "DeckSheet"
Cohesion: 0.10
Nodes (35): DeckSheet(), press(), show(), solo(), SleepOff(), Word(), AG, APath (+27 more)

### Community 41 - "kvSet"
Cohesion: 0.14
Nodes (33): noteJank(), AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE (+25 more)

### Community 42 - "downloads.ts"
Cohesion: 0.11
Nodes (34): quick(), getDownloads(), setDownload(), backfillCovers(), Batch, batches, busy, cancelBatch() (+26 more)

### Community 43 - "ToonSnow.tsx"
Cohesion: 0.09
Nodes (31): Depth(), Bubble(), BUBBLES, crest(), Sea, Swell, Swelling, SWELLS (+23 more)

### Community 44 - "importJob.ts"
Cohesion: 0.09
Nodes (33): fetchSharedPlaylist(), setPlaylistCover(), setPlaylistDescription(), cancelImport(), clearImport(), ImportFrom, ImportStep, parseYouTubeList() (+25 more)

### Community 45 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 46 - "skin.ts"
Cohesion: 0.09
Nodes (28): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+20 more)

### Community 47 - "ZyxDock.tsx"
Cohesion: 0.09
Nodes (27): AM, SNAP, SQUISH, styles, Tab, DockGlyph(), FALLBACK, ICONS (+19 more)

### Community 48 - "pages.tsx"
Cohesion: 0.09
Nodes (31): APath, at(), Band, Bands(), clock(), EightPage(), EqPage(), FadePage() (+23 more)

### Community 49 - "SettingsScreen.tsx"
Cohesion: 0.13
Nodes (27): LookCard(), lookSkin(), ProfileHero(), styles, SupportRow(), ThemeT, Chevron(), askInstaller() (+19 more)

### Community 50 - "perfFlags.ts"
Cohesion: 0.09
Nodes (28): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+20 more)

### Community 51 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 52 - "profile.ts"
Cohesion: 0.15
Nodes (30): rebaseAppFile(), checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile(), key() (+22 more)

### Community 53 - "AccountDrawer.tsx"
Cohesion: 0.11
Nodes (27): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+19 more)

### Community 54 - "rooms.ts"
Cohesion: 0.14
Nodes (32): send(), Active, activeSubs, createRoom(), endLive(), entries, entry(), getActiveRoom() (+24 more)

### Community 55 - "kit.tsx"
Cohesion: 0.09
Nodes (27): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+19 more)

### Community 56 - "PlayerTransition.tsx"
Cohesion: 0.08
Nodes (24): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), HeavyContext, LIGHT_OPEN, ActiveContext (+16 more)

### Community 57 - "FloatingDock.tsx"
Cohesion: 0.10
Nodes (23): amEndPadding(), Cell(), AppleDockLand(), clock(), FindSongSheet(), hear(), quiet(), preview() (+15 more)

### Community 58 - "ProfileHeroCard.tsx"
Cohesion: 0.11
Nodes (26): FrameSwings(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+18 more)

### Community 59 - "GlassLayer.tsx"
Cohesion: 0.10
Nodes (24): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+16 more)

### Community 60 - "Track"
Cohesion: 0.09
Nodes (29): HeardItem, ListenStats, Taste, WrapData, isDownloaded(), fillKept(), getKept(), ids (+21 more)

### Community 61 - "Cassette.tsx"
Cohesion: 0.10
Nodes (20): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+12 more)

### Community 62 - "images.ts"
Cohesion: 0.11
Nodes (23): pickRoomFile(), pickRoomPhoto(), close(), fromFile(), fromPhone(), pick(), deleteAppFile(), holdPortrait() (+15 more)

### Community 63 - "StreakAvatar.tsx"
Cohesion: 0.12
Nodes (21): openAccountDrawer(), Count(), DOT_RED(), DotMark(), BORDER_COLORS, StreakAvatar(), styles, CLUSTER_W (+13 more)

### Community 64 - "Alex.tsx"
Cohesion: 0.12
Nodes (19): EYES_FX, HOLD, Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf() (+11 more)

### Community 65 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 66 - "coverTint.ts"
Cohesion: 0.12
Nodes (22): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+14 more)

### Community 67 - "backdrop.tsx"
Cohesion: 0.14
Nodes (20): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+12 more)

### Community 68 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (25): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsProps (+17 more)

### Community 69 - "soundcloudImport.ts"
Cohesion: 0.13
Nodes (25): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+17 more)

### Community 70 - "Modal"
Cohesion: 0.12
Nodes (17): DrawerPush(), AudioModeHost(), closed(), DarkGlass(), setShown(), subs, useShown(), CommentsPopup() (+9 more)

### Community 71 - "RoomCoverPicker.tsx"
Cohesion: 0.13
Nodes (23): renderBody(), songActions(), albumItems(), CARD_IN, Item, playlistItems(), Step, styles (+15 more)

### Community 72 - "components/layout.ts"
Cohesion: 0.13
Nodes (22): DropPreview(), clamp(), computeLayout(), DOCK_THICKNESS, dockRect(), dockSize(), edgeVertical(), FULL_LENGTH (+14 more)

### Community 73 - "useDraggable.ts"
Cohesion: 0.13
Nodes (21): DOCK_GAP, DOCK_PADDING, dockCell(), targetPosition(), anchorKey(), DOCK_RESIZE, isOver(), LiveAnchor (+13 more)

### Community 74 - "vibrate.ts"
Cohesion: 0.11
Nodes (22): create(), toggle(), pick(), longPress(), open(), apply(), impactAsync(), ImpactFeedbackStyle (+14 more)

### Community 75 - "DeckSheet.tsx"
Cohesion: 0.11
Nodes (22): DeckKey(), FADE, LabelStyle, SideButton(), SLEEP, SPEED, styles, apply() (+14 more)

### Community 76 - "SupportScreen.tsx"
Cohesion: 0.13
Nodes (18): ToonBadge(), build(), Donation, fetchFunding(), Funding, Milestone, num(), opt() (+10 more)

### Community 77 - "AppGateLock.tsx"
Cohesion: 0.15
Nodes (19): supabase, AppGateLock(), styles, appBuildNumber(), channelName(), check(), GateState, getState() (+11 more)

### Community 78 - "AppleDock.tsx"
Cohesion: 0.12
Nodes (17): amBottom(), AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), lastRef (+9 more)

### Community 79 - "PostCard"
Cohesion: 0.14
Nodes (19): InputBody(), Piece(), PostCard(), comment(), like(), menu(), openPost(), repost() (+11 more)

### Community 80 - "AlexScreen.tsx"
Cohesion: 0.11
Nodes (18): AlexChoice(), AlexLive(), ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, alexGlow(), alexLayers() (+10 more)

### Community 81 - "AvatarFrame.tsx"
Cohesion: 0.15
Nodes (21): AvatarFrame(), AvatarFrameDrawn(), Butterfly(), FrameFx(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+13 more)

### Community 82 - "ThemeStudioScreen"
Cohesion: 0.12
Nodes (13): beforeGlass(), copyIntoApp(), deleteAppFile(), Accents(), CartoonPane(), GlassPane(), Label(), ThemeStudioScreen() (+5 more)

### Community 83 - "EffectOverlay.tsx"
Cohesion: 0.19
Nodes (20): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+12 more)

### Community 84 - "ref_react"
Cohesion: 0.19
Nodes (12): countLiveBlur(), useBlurLevel(), BlurTargetCtx, InsideBlurTargetCtx, Props, HazeFill(), SkinFill(), SkinKind (+4 more)

### Community 85 - "motion.ts"
Cohesion: 0.12
Nodes (16): Marks, Piece, Scale(), clean(), drop(), live(), nudge(), ScaleSpec (+8 more)

### Community 86 - "MomentsSection.tsx"
Cohesion: 0.16
Nodes (18): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+10 more)

### Community 87 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (17): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+9 more)

### Community 88 - "cacheGet"
Cohesion: 0.21
Nodes (20): CHECKED(), HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor(), restore() (+12 more)

### Community 89 - "coverGradient.ts"
Cohesion: 0.16
Nodes (18): css(), lum(), sceneOf(), at(), tame(), toHsl(), toRgb(), accentOf() (+10 more)

### Community 90 - "blurLevel.ts"
Cohesion: 0.14
Nodes (19): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, FRESH, HAS_LIVE_BLUR (+11 more)

### Community 91 - "HomeBento.tsx"
Cohesion: 0.20
Nodes (17): HOME_TAB_ORDER, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+9 more)

### Community 92 - "currentAccount"
Cohesion: 0.24
Nodes (18): currentAccount(), userLink(), AttachKind, Author, createPost(), deletePost(), isServerId(), key() (+10 more)

### Community 93 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 94 - "kvGet"
Cohesion: 0.19
Nodes (17): openComposer(), kvGet(), COVERS(), coverUrl(), HASHES(), hashOf(), sb(), syncSharedPlaylists() (+9 more)

### Community 95 - "SpaceLyrics.tsx"
Cohesion: 0.21
Nodes (17): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+9 more)

### Community 96 - "TicketPost.tsx"
Cohesion: 0.15
Nodes (15): ActionBox(), Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg() (+7 more)

### Community 97 - "AuthScreen"
Cohesion: 0.19
Nodes (19): cleanUsername(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field(), forgot() (+11 more)

### Community 98 - "QrScanner.tsx"
Cohesion: 0.12
Nodes (14): Cam, cam(), QrScannerHost(), add(), styles, subs, useOpen(), add() (+6 more)

### Community 99 - "sleepTimer.ts"
Cohesion: 0.24
Nodes (16): liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer(), emit(), getSleepTimer(), setFade(), setSleepTimer() (+8 more)

### Community 100 - "alexBrain.ts"
Cohesion: 0.17
Nodes (17): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt(), now (+9 more)

### Community 101 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 102 - "AdminScreen.tsx"
Cohesion: 0.21
Nodes (15): useSession(), AdminDeviceScreen(), ask(), view(), AdminScreen(), ago(), Device, DOT (+7 more)

### Community 103 - "touchWatch.ts"
Cohesion: 0.16
Nodes (15): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+7 more)

### Community 104 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 105 - "lastThumb"
Cohesion: 0.21
Nodes (15): albumPlaylistId(), allButOne(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard() (+7 more)

### Community 106 - "LeafCanvas"
Cohesion: 0.41
Nodes (16): AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas(), pickEffect() (+8 more)

### Community 107 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 108 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 109 - "PlayerLookScreen.tsx"
Cohesion: 0.23
Nodes (11): PlayerArt, Card, LookShelf(), ShelfHandle, StickyButton(), LOOK_NAME, lookOf(), PLAYER_LOOKS (+3 more)

### Community 110 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 111 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (7): Ask, GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles

### Community 112 - "ref_fs"
Cohesion: 0.14
Nodes (9): fs, j, fs, j, n, fs, j, fs (+1 more)

### Community 113 - "import-missing.test.js"
Cohesion: 0.15
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 114 - "AlexBubble.tsx"
Cohesion: 0.25
Nodes (12): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+4 more)

### Community 115 - "MiniPlayer.tsx"
Cohesion: 0.18
Nodes (10): ArtSlab(), MaskedView, MP_THICKNESS, clampV(), MiniPlayer(), pressIn(), styles, playerOrigin (+2 more)

### Community 116 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 117 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 118 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 119 - "FrostFill.tsx"
Cohesion: 0.19
Nodes (9): GLASS_MATERIALS, GLASS_TYPES, LENS, LensRim, rimShadow(), EDGE, popupFill(), cleanTag() (+1 more)

### Community 120 - "RoomScreen.tsx"
Cohesion: 0.18
Nodes (10): CoverRing(), ENDS, fmtTime(), LiveDot(), Pane, ringOf(), coverBlock(), Skin (+2 more)

### Community 121 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 122 - "app-update.test.js"
Cohesion: 0.17
Nodes (9): assert, fs, mod, path, pure, rel, src, test (+1 more)

### Community 123 - "lyrics.ts"
Cohesion: 0.26
Nodes (10): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, Lyrics, parseLrc() (+2 more)

### Community 124 - "RoomSync.tsx"
Cohesion: 0.33
Nodes (10): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), roomPlaylistTracks(), setRoomPlayerBridge(), slimTrack() (+2 more)

### Community 125 - "ZyxDock"
Cohesion: 0.22
Nodes (7): zxBottom(), ZyxDock(), goSearch(), onBubbleHold(), onBubblePress(), openPlayer(), squish()

### Community 126 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 127 - "getBrowseSession"
Cohesion: 0.25
Nodes (11): getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getYTLyrics(), rawShelves() (+3 more)

### Community 129 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 130 - "GlassLab.tsx"
Cohesion: 0.33
Nodes (9): liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest() (+1 more)

### Community 131 - "vinylFlags.ts"
Cohesion: 0.20
Nodes (9): ALL_ON, Flags, flags, resetVinylFlags(), safeGet(), setVinylFlag(), subs, VINYL_FLAGS (+1 more)

### Community 132 - "leaves.ts"
Cohesion: 0.29
Nodes (8): almond(), f(), LEAF_COLORS, LEAF_SVGS, makeLeafPaths(), midrib(), serrated(), sideVeins()

### Community 133 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 134 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 135 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 136 - "ThemeTransition.tsx"
Cohesion: 0.22
Nodes (7): ThemeEffect, Ctx, EFFECT_OF, Point, Shot, TransitionContext, useThemeTransition()

### Community 137 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 138 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 139 - "app-source.js"
Cohesion: 0.33
Nodes (5): entry(), fs, OUT, path, source()

### Community 140 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 141 - "android-release-tuning.js"
Cohesion: 0.29
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 143 - "currentAppIcon"
Cohesion: 0.29
Nodes (7): useIconNow(), applyOnLeave(), currentAppIcon(), nativeIcon(), parseWordIcon(), setAppIcon(), useNavStack()

### Community 145 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 146 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 148 - "setFilter"
Cohesion: 0.47
Nodes (6): cycleView(), openFilterMenu(), setFilter(), setSort(), showSection(), savedView()

### Community 149 - "a11y.ts"
Cohesion: 0.40
Nodes (4): start(), state, subs, subscribe()

### Community 150 - "grayCover.ts"
Cohesion: 0.40
Nodes (5): cache, draw(), GREY, ROW, useGrayCover()

### Community 155 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 156 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **19 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `useT`, `Tap.tsx`, `CollectionScreen.tsx`, `WrapScreen.tsx`, `LibraryScreen.tsx`, `SearchScreen.tsx`, `HaloPlayer.tsx`, `NowPlayingScreen.tsx`, `ThemeStudioScreen.tsx`, `useTheme`, `MyCollectionScreen.tsx`, `hapticTick`, `UpdatePopup.tsx`, `LogScreen.tsx`, `ref_react_native_reanimated`, `ActionSheet.tsx`, `Popup.tsx`, `Flow.tsx`, `applog.ts`, `community.ts`, `FireplacePlayer.tsx`, `ref_react_native`, `SmartImage`, `LoopPost.tsx`, `useScreenSize`, `BeachPlayer.tsx`, `AlexMessage.tsx`, `DeckSheet`, `kvSet`, `ToonSnow.tsx`, `ZyxDock.tsx`, `pages.tsx`, `SettingsScreen.tsx`, `perfFlags.ts`, `AccountDrawer.tsx`, `kit.tsx`, `FloatingDock.tsx`, `ProfileHeroCard.tsx`, `Cassette.tsx`, `StreakAvatar.tsx`, `LyricsView.tsx`, `Modal`, `RoomCoverPicker.tsx`, `DeckSheet.tsx`, `SupportScreen.tsx`, `AppGateLock.tsx`, `AppleDock.tsx`, `PostCard`, `AlexScreen.tsx`, `ThemeStudioScreen`, `motion.ts`, `MomentsSection.tsx`, `ReactButton.tsx`, `HomeBento.tsx`, `SpaceLyrics.tsx`, `TicketPost.tsx`, `AuthScreen`, `QrScanner.tsx`, `sleepTimer.ts`, `AdminScreen.tsx`, `PlayerLookScreen.tsx`, `GlassWarning.tsx`, `AlexBubble.tsx`, `FrostFill.tsx`, `RoomScreen.tsx`, `ZyxDock`, `AppIconScreen.tsx`, `GlassLab.tsx`, `AppIconScreen`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Should `useT` be split into smaller, more focused modules?**
  _Cohesion score 0.036135957066189626 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `useT`, `Tap.tsx`, `CollectionScreen.tsx`, `WrapScreen.tsx`, `LibraryScreen.tsx`, `Text`, `SearchScreen.tsx`, `HaloPlayer.tsx`, `NowPlayingScreen.tsx`, `ThemeStudioScreen.tsx`, `MyCollectionScreen.tsx`, `hapticTick`, `UpdatePopup.tsx`, `LogScreen.tsx`, `ref_react_native_reanimated`, `ActionSheet.tsx`, `Popup.tsx`, `PlayerProvider.tsx`, `Flow.tsx`, `ThemeProvider.tsx`, `community.ts`, `ref_react_native`, `SmartImage`, `SwipeBack.tsx`, `LoopPost.tsx`, `AlexMessage.tsx`, `DeckSheet`, `skin.ts`, `ZyxDock.tsx`, `SettingsScreen.tsx`, `Ambient.tsx`, `AccountDrawer.tsx`, `kit.tsx`, `PlayerTransition.tsx`, `FloatingDock.tsx`, `ProfileHeroCard.tsx`, `StreakAvatar.tsx`, `backdrop.tsx`, `Modal`, `RoomCoverPicker.tsx`, `components/layout.ts`, `useDraggable.ts`, `DeckSheet.tsx`, `SupportScreen.tsx`, `AppGateLock.tsx`, `AppleDock.tsx`, `PostCard`, `AlexScreen.tsx`, `ThemeStudioScreen`, `MomentsSection.tsx`, `HomeBento.tsx`, `TicketPost.tsx`, `QrScanner.tsx`, `AdminScreen.tsx`, `PlayerLookScreen.tsx`, `GlassWarning.tsx`, `AlexBubble.tsx`, `MiniPlayer.tsx`, `FrostFill.tsx`, `RoomScreen.tsx`, `ZyxDock`, `AppIconScreen.tsx`, `ThemeTransition.tsx`, `AppIconScreen`, `RoomTicket.tsx`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `Tap.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.045670037926675094 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `useT`, `Tap.tsx`, `fxEngine.ts`, `CollectionScreen.tsx`, `WrapScreen.tsx`, `LibraryScreen.tsx`, `SearchScreen.tsx`, `NowPlayingScreen.tsx`, `useTheme`, `hapticTick`, `appIcons.ts`, `UpdatePopup.tsx`, `LogScreen.tsx`, `ActionSheet.tsx`, `Popup.tsx`, `PlayerProvider.tsx`, `applog.ts`, `ThemeProvider.tsx`, `ref_react_native`, `SwipeBack.tsx`, `useScreenSize`, `audioPlayer.ts`, `AlexMessage.tsx`, `kvSet`, `downloads.ts`, `importJob.ts`, `perfFlags.ts`, `profile.ts`, `rooms.ts`, `kit.tsx`, `FloatingDock.tsx`, `GlassLayer.tsx`, `Track`, `StreakAvatar.tsx`, `ytmusic.ts`, `coverTint.ts`, `soundcloudImport.ts`, `useDraggable.ts`, `vibrate.ts`, `DeckSheet.tsx`, `SupportScreen.tsx`, `AppGateLock.tsx`, `MomentsSection.tsx`, `cacheGet`, `coverGradient.ts`, `alexBrain.ts`, `touchWatch.ts`, `FileCache`, `lastThumb`, `PlayerLookScreen.tsx`, `GlassWarning.tsx`, `AlexBubble.tsx`, `liquidEpoch.ts`, `RoomSync.tsx`, `getBrowseSession`, `loadFonts`, `zing.ts`, `vinylFlags.ts`, `ref_react_native_async_storage_async_storage`, `currentAppIcon`, `grayCover.ts`?**
  _High betweenness centrality (0.054) - this node is a cross-community bridge._
- **Should `fxEngine.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.044743935309973046 - nodes in this community are weakly interconnected._
- **Should `CollectionScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05898876404494382 - nodes in this community are weakly interconnected._