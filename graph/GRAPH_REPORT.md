# Graph Report - code  (2026-12-26)

## Corpus Check
- 375 files · ~496,681 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4819 nodes · 17451 edges · 185 communities (155 shown, 30 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 128 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Text
- ref_react
- useT
- LibraryScreen.tsx
- DeckSheet.tsx
- Glass.tsx
- ref_react_native_reanimated
- RoomScreen.tsx
- FrostFill
- MyCollectionScreen.tsx
- MinimalPlayer.tsx
- Tap
- LogScreen.tsx
- NowPlayingScreen.tsx
- useScreenSize
- CodeStage.tsx
- HaloPlayer.tsx
- fxEngine.ts
- CollectionScreen.tsx
- UpdatePopup.tsx
- alex.ts
- appIcons.ts
- db.ts
- ThemeStudioScreen.tsx
- kvSet
- VinylPlayer.tsx
- community.ts
- auth.ts
- EditProfileScreen.tsx
- 015_music_rooms.sql
- FireplacePlayer.tsx
- log
- LyricsView.tsx
- currentAccount
- Flow.tsx
- frames.ts
- downloads.ts
- audioPlayer.ts
- PlayerProvider.tsx
- QrSheet.tsx
- importJob.ts
- WrapScreen.tsx
- HomeMini.tsx
- applog.ts
- public.profiles
- JankMonitor.tsx
- rooms.ts
- Ambient.tsx
- coverTint.ts
- perfFlags.ts
- cacheGet
- EffectOverlay.tsx
- flog
- types.ts
- alexBrain.ts
- components/layout.ts
- PlayerTransition.tsx
- AppleDock.tsx
- blurLevel.ts
- backup.ts
- Boarding
- backdrop.tsx
- soundcloudImport.ts
- ytmusic.ts
- AvatarFrame.tsx
- Sea.tsx
- Popup.tsx
- useDraggable.ts
- WrapPill.tsx
- LookArt.tsx
- usePlayerPick
- LibraryScreen
- shareLink.ts
- Alex.tsx
- ThemeProvider
- engineOn
- LiveTabScreen
- HomeSwitcher.tsx
- ReactButton.tsx
- motion.ts
- GlassLayer.tsx
- Track
- getBrowseSession
- trending-sync/index.ts
- TopCluster.tsx
- ActionSheetProvider
- MomentsSection.tsx
- app-update.test.js
- CardFrame.tsx
- SpaceLyrics.tsx
- donations.ts
- lab-publish.js
- AccountDrawer.tsx
- AppleDock
- ToonSnow.tsx
- social.ts
- touchWatch.ts
- PostCard
- TicketPost.tsx
- recommend.ts
- FileCache
- LeafCanvas
- public.note_player_wanted
- player-cache.mjs
- AccountDrawer
- Lens.tsx
- presence.ts
- Cabin
- GlassWarning.tsx
- ref_fs
- AlexFlat.tsx
- liquidEpoch.ts
- appGate.ts
- 001_init.sql
- 020_notifications.sql
- setBgPick
- import-missing.test.js
- ThemeTransition.tsx
- search/layout.ts
- public
- code-scene.test.js
- code-player.test.js
- DockIcons.tsx
- homeEvents.ts
- loadFonts
- song-order.test.js
- selectionAsync
- GlassLab.tsx
- AppIconScreen.tsx
- coverGradient.ts
- zing.ts
- look.ts
- LabStamp.tsx
- MiniPlayer.tsx
- RoomSync.tsx
- walk
- ref_react_native_async_storage_async_storage
- android-signing.js
- AppIconScreen
- crossfade.ts
- FindSongSheet.tsx
- snowflakes.ts
- android-release-tuning.js
- Ctx
- SleepRuler.tsx
- searchMusic
- renderItems
- VinylProps
- scenes.ts
- public.post_rows
- GlobeHandle
- historyPause.ts
- a11y.ts
- Deck
- LookShelf.tsx
- Bridge
- Confirm
- Props
- currentAppIcon
- Props
- 007_trending.sql
- 014_donations.sql
- InlineHandle
- squish
- setAlexLook
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
- AddHero
- AG
- Input
- HeroPage
- ProfileRound
- PlaylistRowItem
- PlEntry
- Btn
- Item
- Like
- Model
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 400 edges
2. `useTheme()` - 333 edges
3. `Tap()` - 287 edges
4. `useT()` - 268 edges
5. `log()` - 187 edges
6. `SmartImage()` - 121 edges
7. `kvSet()` - 110 edges
8. `kvGet()` - 104 edges
9. `useNav()` - 97 edges
10. `usePlayerPick()` - 94 edges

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

## Communities (185 total, 30 thin omitted)

### Community 0 - "Text"
Cohesion: 0.05
Nodes (109): label(), contentInsets(), Origin, styles, useContentInsets(), Ctx, GlassScroll(), HomeResetButton() (+101 more)

### Community 1 - "ref_react"
Cohesion: 0.04
Nodes (86): Content, CustomBody, Header, IconName, ORIENTATIONS, Quick(), SheetColors, SheetContext (+78 more)

### Community 2 - "useT"
Cohesion: 0.06
Nodes (92): play(), solidShadow(), CardDeck(), useSearchLayout(), Browse(), name(), Discover, DiscoverSide() (+84 more)

### Community 3 - "LibraryScreen.tsx"
Cohesion: 0.03
Nodes (78): BackdropBlur(), useDockCollapse(), PLANE_D, TOON_GAP, OfflineBanner(), ProfileTab, Stagger(), circle (+70 more)

### Community 4 - "DeckSheet.tsx"
Cohesion: 0.05
Nodes (86): DeckKey(), DeckSheet(), press(), show(), solo(), FADE, LabelStyle, SideButton() (+78 more)

### Community 5 - "Glass.tsx"
Cohesion: 0.04
Nodes (70): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+62 more)

### Community 6 - "ref_react_native_reanimated"
Cohesion: 0.05
Nodes (70): H, hapticTick(), set(), AboutStep(), AGE_IDS, AGES, Chip(), JOBS (+62 more)

### Community 7 - "RoomScreen.tsx"
Cohesion: 0.06
Nodes (69): CreateRoomPopup(), myPlaylists(), glassShadow(), squareRadius(), HOME_TAB_ORDER, HomeBento, HomeTabTiles(), styles (+61 more)

### Community 8 - "FrostFill"
Cohesion: 0.06
Nodes (66): useActionSheet(), CommentsPopup(), FollowRow, Person, PersonPopup(), styles, cache, InlineComments() (+58 more)

### Community 9 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (58): fx(), Globe, Props, RECTS, GlobeTexture, hsl(), hueOf(), TEX_SCALE (+50 more)

### Community 11 - "MinimalPlayer.tsx"
Cohesion: 0.05
Nodes (60): openAudioMode(), usePlayerTransition(), QueueSheet, Slider(), useSoundSheet(), audio(), musicSupported, useFxMode() (+52 more)

### Community 12 - "Tap"
Cohesion: 0.07
Nodes (65): SmartImage(), ARTIST_W, ArtistCard(), styles, DeckCard(), DeckItem, CookieAvatar(), cookiePath() (+57 more)

### Community 13 - "LogScreen.tsx"
Cohesion: 0.06
Nodes (58): read(), DayMeta, fmtTime(), getDayLines(), getLog(), KEEP_DAYS, listLogDays(), LogLine (+50 more)

### Community 14 - "NowPlayingScreen.tsx"
Cohesion: 0.05
Nodes (57): useSheetOpen(), useBounce(), RestingPlayer(), cache, render(), VectorIcon(), VectorOp, apply() (+49 more)

### Community 15 - "useScreenSize"
Cohesion: 0.04
Nodes (48): AudioModeHost(), closed(), DarkGlass(), setShown(), subs, useShown(), Cover(), PlayerItem() (+40 more)

### Community 16 - "CodeStage.tsx"
Cohesion: 0.06
Nodes (59): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), picture() (+51 more)

### Community 17 - "HaloPlayer.tsx"
Cohesion: 0.05
Nodes (52): ExtraAction, DOTS, PlayerDots(), SPRING, Action, useSongMenu(), Backdrop, css() (+44 more)

### Community 18 - "fxEngine.ts"
Cohesion: 0.04
Nodes (56): go(), hear(), Api, Buf, buildChain(), cacheDir(), Ctx, eq (+48 more)

### Community 19 - "CollectionScreen.tsx"
Cohesion: 0.06
Nodes (50): SheetAction, FadeBottom(), MaskedView, DOT_RED(), DotMark(), RowDots(), StretchyBg(), styles (+42 more)

### Community 20 - "UpdatePopup.tsx"
Cohesion: 0.07
Nodes (54): Ask, Bar(), firstStep(), go(), Icon(), offerUpdate(), Sheet(), startUpdate() (+46 more)

### Community 21 - "alex.ts"
Cohesion: 0.03
Nodes (15): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+7 more)

### Community 23 - "db.ts"
Cohesion: 0.07
Nodes (55): albumItems(), playlistItems(), addToPlaylist(), addToPlaylistAt(), changed(), ContextKind, createPlaylist(), DB (+47 more)

### Community 24 - "ThemeStudioScreen.tsx"
Cohesion: 0.06
Nodes (41): beforeGlass(), HomeArt, paint(), copyIntoApp(), deleteAppFile(), Accents(), CartoonPane(), tile() (+33 more)

### Community 25 - "kvSet"
Cohesion: 0.09
Nodes (46): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+38 more)

### Community 26 - "VinylPlayer.tsx"
Cohesion: 0.09
Nodes (42): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useVinylFlags(), AnimatedSvgCircle (+34 more)

### Community 27 - "community.ts"
Cohesion: 0.08
Nodes (46): load(), remove(), send(), like(), load(), send(), useAttachCover(), add() (+38 more)

### Community 28 - "auth.ts"
Cohesion: 0.10
Nodes (44): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+36 more)

### Community 29 - "EditProfileScreen.tsx"
Cohesion: 0.09
Nodes (35): AvatarFrame(), Count(), clamp(), CoverCropper(), band(), done(), draw(), BORDER_COLORS (+27 more)

### Community 30 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 31 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (33): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+25 more)

### Community 32 - "log"
Cohesion: 0.08
Nodes (41): open(), showMore(), AFFECTED, installedNativeVersion(), UpdateNotice(), log(), setLogContext(), Cached (+33 more)

### Community 33 - "LyricsView.tsx"
Cohesion: 0.08
Nodes (41): markRender(), useHeavyReady(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState (+33 more)

### Community 34 - "currentAccount"
Cohesion: 0.12
Nodes (39): entryToAttach(), sheet(), currentAccount(), rebaseAppFile(), checkNameTag(), CoverTone, CropRect, deleteFile() (+31 more)

### Community 35 - "Flow.tsx"
Cohesion: 0.14
Nodes (38): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+30 more)

### Community 36 - "frames.ts"
Cohesion: 0.05
Nodes (13): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+5 more)

### Community 37 - "downloads.ts"
Cohesion: 0.10
Nodes (37): quick(), getDownloads(), backfillCovers(), Batch, batches, batchOf(), busy, cancelBatch() (+29 more)

### Community 38 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (28): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+20 more)

### Community 39 - "PlayerProvider.tsx"
Cohesion: 0.08
Nodes (32): bigThumb(), setLastPlaySecs(), localUri(), getOffline(), isOnline(), listeners, PROBES, schedule() (+24 more)

### Community 40 - "QrSheet.tsx"
Cohesion: 0.11
Nodes (25): CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles, Sheet() (+17 more)

### Community 41 - "importJob.ts"
Cohesion: 0.09
Nodes (34): setPlaylistCover(), deleteAppFile(), cancelImport(), clearImport(), ImportFrom, ImportStep, parseYouTubeList(), put() (+26 more)

### Community 42 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (36): artistCode(), classOf(), closeWrap(), Cloud(), CloudLane(), DotLine(), dur(), EASE (+28 more)

### Community 43 - "HomeMini.tsx"
Cohesion: 0.08
Nodes (27): supabase, Covers, EditHome(), H, Look, Mini, Pic(), Row() (+19 more)

### Community 44 - "applog.ts"
Cohesion: 0.10
Nodes (33): AppUpdater(), musicBusy(), stopMusic(), activeAt, bgStats, blackBox(), checkFrameLoop(), chunkKey() (+25 more)

### Community 45 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 46 - "JankMonitor.tsx"
Cohesion: 0.11
Nodes (28): release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M (+20 more)

### Community 47 - "rooms.ts"
Cohesion: 0.14
Nodes (33): send(), Active, activeSubs, createRoom(), endLive(), entries, entry(), getActiveRoom() (+25 more)

### Community 48 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 49 - "coverTint.ts"
Cohesion: 0.10
Nodes (28): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+20 more)

### Community 50 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 51 - "cacheGet"
Cohesion: 0.12
Nodes (30): prefetchThumbs(), readCovers(), cacheGet(), cacheSet(), isDownloaded(), artistRefKey(), findArtist(), fillKept() (+22 more)

### Community 52 - "EffectOverlay.tsx"
Cohesion: 0.13
Nodes (28): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+20 more)

### Community 53 - "flog"
Cohesion: 0.14
Nodes (23): applyMode(), bufferSource(), buildEq(), chainKey(), context(), crossfadeSource(), dropSource(), endHold() (+15 more)

### Community 54 - "types.ts"
Cohesion: 0.11
Nodes (27): GlassMaterial, LensMaterial, en, Language, LANGUAGES, vi, AccentId, defaultTheme (+19 more)

### Community 55 - "alexBrain.ts"
Cohesion: 0.09
Nodes (28): AlexMood, AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt() (+20 more)

### Community 56 - "components/layout.ts"
Cohesion: 0.11
Nodes (26): DropPreview(), DockIcon(), FloatingDock(), withAlpha(), clamp(), computeLayout(), DOCK_THICKNESS, dockRect() (+18 more)

### Community 57 - "PlayerTransition.tsx"
Cohesion: 0.09
Nodes (24): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), HeavyContext, LIGHT_OPEN, ActiveContext (+16 more)

### Community 58 - "AppleDock.tsx"
Cohesion: 0.09
Nodes (24): AM, amBottom(), amEndPadding(), BaseCell(), Cell(), lastRef, LENS, SNAP (+16 more)

### Community 59 - "blurLevel.ts"
Cohesion: 0.12
Nodes (25): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, countLiveBlur(), FRESH (+17 more)

### Community 60 - "backup.ts"
Cohesion: 0.13
Nodes (24): { createClient }, db, fs, manifest(), CHECKED(), collectionBridge, HASH(), hashOf() (+16 more)

### Community 61 - "Boarding"
Cohesion: 0.26
Nodes (28): Avatar(), Bars(), Boarding(), CountUp(), D(), Destinations(), Field(), Gap() (+20 more)

### Community 62 - "backdrop.tsx"
Cohesion: 0.13
Nodes (21): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+13 more)

### Community 63 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 64 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 65 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (25): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+17 more)

### Community 66 - "Sea.tsx"
Cohesion: 0.12
Nodes (24): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+16 more)

### Community 67 - "Popup.tsx"
Cohesion: 0.12
Nodes (22): ToggleRow(), WordsRow(), Btn, clear(), middle(), PATCH, Piece(), PopCovers() (+14 more)

### Community 68 - "useDraggable.ts"
Cohesion: 0.13
Nodes (21): DOCK_GAP, DOCK_PADDING, dockCell(), targetPosition(), anchorKey(), DOCK_RESIZE, isOver(), LiveAnchor (+13 more)

### Community 69 - "WrapPill.tsx"
Cohesion: 0.12
Nodes (22): GREY_DARK, GREY_LIGHT, Star(), styles, toon, TOON_STARS, WrapPill(), getWrapData() (+14 more)

### Community 70 - "LookArt.tsx"
Cohesion: 0.16
Nodes (15): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground() (+7 more)

### Community 71 - "usePlayerPick"
Cohesion: 0.17
Nodes (20): MiniLine(), partAt(), TapePage(), CloseZone(), usePlayerActive(), usePlayerPick(), useProgress(), Caret() (+12 more)

### Community 72 - "LibraryScreen"
Cohesion: 0.13
Nodes (19): openMyQr(), scanQr(), dismissPublicSwitchNotice(), publicSwitchNotice(), LAND_LEFT(), LibraryScreen(), chip2(), cycleView() (+11 more)

### Community 73 - "shareLink.ts"
Cohesion: 0.15
Nodes (21): findSharedPlaylist(), getPlaylist(), setPlaylistPublic(), COVERS(), coverUrl(), HASHES(), hashOf(), sb() (+13 more)

### Community 74 - "Alex.tsx"
Cohesion: 0.15
Nodes (17): Alex(), AlexChoice(), AlexLive(), EYES_FX, HOLD, AlexPixel, alexGlow(), alexLayers() (+9 more)

### Community 75 - "ThemeProvider"
Cohesion: 0.12
Nodes (21): migrateMaterial(), noteOrientation(), isAccentId(), setPopMode(), setSkinMode(), toonSeed(), clampN(), derive() (+13 more)

### Community 76 - "engineOn"
Cohesion: 0.23
Nodes (21): alone(), applyEq(), cancelDip(), catchUp(), engineOn(), engineSetMode(), engineSetReverb(), engineSetSpeed() (+13 more)

### Community 77 - "LiveTabScreen"
Cohesion: 0.12
Nodes (20): create(), longPress(), toggle(), follow(), open(), impactAsync(), notificationAsync(), run() (+12 more)

### Community 78 - "HomeSwitcher.tsx"
Cohesion: 0.16
Nodes (16): HomeTabId, TabIcon(), EASE, HomeSwitcher(), Icon(), KEY, ORDER, styles (+8 more)

### Community 79 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (17): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+9 more)

### Community 80 - "motion.ts"
Cohesion: 0.13
Nodes (15): Marks, Piece, Scale(), clean(), drop(), live(), nudge(), ScaleSpec (+7 more)

### Community 81 - "GlassLayer.tsx"
Cohesion: 0.15
Nodes (15): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+7 more)

### Community 82 - "Track"
Cohesion: 0.11
Nodes (19): Item, HeardItem, ListenStats, PlayContext, RecentItem, Taste, WrapData, followers (+11 more)

### Community 83 - "getBrowseSession"
Cohesion: 0.17
Nodes (20): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getCollection(), getExploreShelves() (+12 more)

### Community 84 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 85 - "TopCluster.tsx"
Cohesion: 0.16
Nodes (16): openAccountDrawer(), CLUSTER_H, CLUSTER_W, styles, TopCluster(), useAccountMenu(), fetchNotifications(), markAllRead() (+8 more)

### Community 86 - "ActionSheetProvider"
Cohesion: 0.14
Nodes (14): ActionSheetProvider(), goArtist(), headerOf(), renderBody(), renderHead(), songActions(), InputBody(), mainArtist() (+6 more)

### Community 87 - "MomentsSection.tsx"
Cohesion: 0.16
Nodes (17): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+9 more)

### Community 88 - "app-update.test.js"
Cohesion: 0.13
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 89 - "CardFrame.tsx"
Cohesion: 0.19
Nodes (16): SwayLayer(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+8 more)

### Community 90 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 91 - "donations.ts"
Cohesion: 0.16
Nodes (17): Bill, BILLS, build(), Donation, fetchFunding(), Funding, Goals, goals() (+9 more)

### Community 92 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 93 - "AccountDrawer.tsx"
Cohesion: 0.20
Nodes (15): DOT_WELL_DARK, drawerDim, drawerShift, Icon, pushSubs, styles, subs, Box() (+7 more)

### Community 94 - "AppleDock"
Cohesion: 0.15
Nodes (11): AppleDock(), armHold(), begin(), squish(), startLensUI(), DOCK_SPRING, dockCollapse, setDockCollapsed() (+3 more)

### Community 95 - "ToonSnow.tsx"
Cohesion: 0.18
Nodes (14): FallingFlake, FallingSnow(), Flake(), LAYERS, rng(), SnowCap, snowCapPath(), styles (+6 more)

### Community 96 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 97 - "touchWatch.ts"
Cohesion: 0.15
Nodes (16): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+8 more)

### Community 98 - "PostCard"
Cohesion: 0.23
Nodes (14): PostCard(), comment(), like(), menu(), openPost(), repost(), soon(), withAlpha() (+6 more)

### Community 99 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 100 - "recommend.ts"
Cohesion: 0.17
Nodes (15): getTaste(), artistKey(), GENRE_QUERY, genreCache, genreQuery(), genreSongs(), noteListen(), radioCache (+7 more)

### Community 101 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 102 - "LeafCanvas"
Cohesion: 0.41
Nodes (16): AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas(), pickEffect() (+8 more)

### Community 103 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 104 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 105 - "AccountDrawer"
Cohesion: 0.19
Nodes (11): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+3 more)

### Community 106 - "Lens.tsx"
Cohesion: 0.19
Nodes (12): useGlassLayer(), getEffect(), Lens(), LENS_PEAK, lensAvailable(), PEAK, GLASS_MATERIALS, GLASS_TYPES (+4 more)

### Community 107 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 108 - "Cabin"
Cohesion: 0.18
Nodes (13): Cabin(), durWords(), FlyLetter(), io3(), LandedWord(), out3(), PlaneArt, Puff() (+5 more)

### Community 109 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (7): Ask, GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles

### Community 110 - "ref_fs"
Cohesion: 0.14
Nodes (9): fs, j, fs, j, n, fs, j, fs (+1 more)

### Community 111 - "AlexFlat.tsx"
Cohesion: 0.21
Nodes (8): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze(), TabFadeCtx

### Community 112 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 113 - "appGate.ts"
Cohesion: 0.23
Nodes (13): appBuildNumber(), channelName(), check(), GateState, getState(), listeners, loadSavedGate(), OPEN (+5 more)

### Community 114 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 115 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 116 - "setBgPick"
Cohesion: 0.18
Nodes (11): pickRoomFile(), pickRoomPhoto(), close(), fromFile(), fromPhone(), pick(), pickSquareImageInner(), saveToApp() (+3 more)

### Community 117 - "import-missing.test.js"
Cohesion: 0.17
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 118 - "ThemeTransition.tsx"
Cohesion: 0.17
Nodes (9): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext (+1 more)

### Community 119 - "search/layout.ts"
Cohesion: 0.19
Nodes (12): cleanLayout(), DEFAULT, getSearchLayout(), one(), sameLayout(), SEARCH_LAYOUTS, SEARCH_TABS, SearchKindOfLayout (+4 more)

### Community 120 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 121 - "code-scene.test.js"
Cohesion: 0.17
Nodes (8): assert, fs, mod, path, shaders, src, test, ts

### Community 122 - "code-player.test.js"
Cohesion: 0.17
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 123 - "DockIcons.tsx"
Cohesion: 0.23
Nodes (8): DockGlyph(), FALLBACK, ICONS, Id, LiveGlyph(), ICONS, TabIcon(), TabId

### Community 124 - "homeEvents.ts"
Cohesion: 0.17
Nodes (8): libSubs, onHomeReselect(), onLibraryPlaylists(), onTabShown(), RequestableTab, shownSubs, subs, tabSubs

### Community 126 - "song-order.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, list, mod, path, src, test, ts

### Community 127 - "selectionAsync"
Cohesion: 0.18
Nodes (9): toggle(), pick(), selectionAsync(), toggle(), go(), CoverRing(), fmtTime(), ringOf() (+1 more)

### Community 128 - "GlassLab.tsx"
Cohesion: 0.29
Nodes (10): hasLiquidGlass, liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS (+2 more)

### Community 129 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 130 - "coverGradient.ts"
Cohesion: 0.35
Nodes (9): accentOf(), cache, coverGradient(), css(), fromHsl(), gradientOf(), palette(), Rgb (+1 more)

### Community 131 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 132 - "look.ts"
Cohesion: 0.36
Nodes (4): bar(), deckLook(), hsl(), hueOf()

### Community 133 - "LabStamp.tsx"
Cohesion: 0.27
Nodes (8): LabStamp(), Stamp, STAMP, styles, two(), when(), IS_LAB, isLab()

### Community 134 - "MiniPlayer.tsx"
Cohesion: 0.24
Nodes (7): MP_THICKNESS, useFrame(), clampV(), MiniPlayer(), styles, playerOrigin, GLIDE

### Community 135 - "RoomSync.tsx"
Cohesion: 0.38
Nodes (9): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), roomPlaylistTracks(), setRoomPlayerBridge(), useActiveRoom() (+1 more)

### Community 136 - "walk"
Cohesion: 0.24
Nodes (8): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), rawShelves(), walk(), txt()

### Community 137 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 138 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 139 - "AppIconScreen"
Cohesion: 0.39
Nodes (9): appIconPending(), parseWordIcon(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor() (+1 more)

### Community 140 - "crossfade.ts"
Cohesion: 0.33
Nodes (8): apply(), audio(), clean(), FADE_MAX, FADE_STEP, listeners, setCrossfade(), useCrossfade()

### Community 141 - "FindSongSheet.tsx"
Cohesion: 0.50
Nodes (7): clock(), FindSongSheet(), hear(), quiet(), preview(), findClosest(), searchLine()

### Community 142 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 143 - "android-release-tuning.js"
Cohesion: 0.29
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 145 - "SleepRuler.tsx"
Cohesion: 0.43
Nodes (6): PopRow(), Tick(), clock(), PIECES, Ruler, SleepBody()

### Community 146 - "searchMusic"
Cohesion: 0.43
Nodes (6): allButOne(), collect(), searchFiltered(), searchMusic(), searchOnce(), topCard()

### Community 147 - "renderItems"
Cohesion: 0.38
Nodes (7): folderColor(), openLib2Menu(), renderItems(), tap(), shortSubOf(), subtitleOf(), titleOf()

### Community 149 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 150 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 152 - "historyPause.ts"
Cohesion: 0.40
Nodes (5): apply(), historyPaused(), listeners, setHistoryPaused(), useHistoryPaused()

### Community 153 - "a11y.ts"
Cohesion: 0.40
Nodes (4): start(), state, subs, subscribe()

### Community 154 - "Deck"
Cohesion: 0.60
Nodes (5): Deck(), goTo(), settle(), mod(), isHaze()

### Community 155 - "LookShelf.tsx"
Cohesion: 0.50
Nodes (3): Card, LookShelf(), ShelfHandle

### Community 159 - "currentAppIcon"
Cohesion: 0.50
Nodes (4): applyOnLeave(), currentAppIcon(), nativeIcon(), setAppIcon()

### Community 161 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 162 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 165 - "setAlexLook"
Cohesion: 0.67
Nodes (3): setAlexLook(), pick(), rename()

### Community 169 - "AddHero"
Cohesion: 0.67
Nodes (3): AddHero(), side(), openAddMenu()

## Knowledge Gaps
- **30 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `log()` connect `log` to `Text`, `ref_react`, `useT`, `LibraryScreen.tsx`, `Glass.tsx`, `ref_react_native_reanimated`, `FrostFill`, `LogScreen.tsx`, `NowPlayingScreen.tsx`, `CodeStage.tsx`, `fxEngine.ts`, `UpdatePopup.tsx`, `appIcons.ts`, `kvSet`, `VinylPlayer.tsx`, `auth.ts`, `EditProfileScreen.tsx`, `LyricsView.tsx`, `currentAccount`, `downloads.ts`, `audioPlayer.ts`, `PlayerProvider.tsx`, `QrSheet.tsx`, `importJob.ts`, `WrapScreen.tsx`, `applog.ts`, `JankMonitor.tsx`, `rooms.ts`, `coverTint.ts`, `perfFlags.ts`, `cacheGet`, `flog`, `alexBrain.ts`, `backup.ts`, `soundcloudImport.ts`, `ytmusic.ts`, `useDraggable.ts`, `LibraryScreen`, `ThemeProvider`, `LiveTabScreen`, `GlassLayer.tsx`, `getBrowseSession`, `TopCluster.tsx`, `ActionSheetProvider`, `MomentsSection.tsx`, `touchWatch.ts`, `recommend.ts`, `FileCache`, `GlassWarning.tsx`, `liquidEpoch.ts`, `appGate.ts`, `search/layout.ts`, `loadFonts`, `coverGradient.ts`, `zing.ts`, `RoomSync.tsx`, `ref_react_native_async_storage_async_storage`, `crossfade.ts`, `FindSongSheet.tsx`, `searchMusic`, `currentAppIcon`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.05220966084275437 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `ref_react`, `useT`, `LibraryScreen.tsx`, `DeckSheet.tsx`, `Glass.tsx`, `ref_react_native_reanimated`, `RoomScreen.tsx`, `FrostFill`, `MyCollectionScreen.tsx`, `MinimalPlayer.tsx`, `Tap`, `LogScreen.tsx`, `NowPlayingScreen.tsx`, `useScreenSize`, `HaloPlayer.tsx`, `CollectionScreen.tsx`, `UpdatePopup.tsx`, `ThemeStudioScreen.tsx`, `kvSet`, `VinylPlayer.tsx`, `auth.ts`, `EditProfileScreen.tsx`, `FireplacePlayer.tsx`, `LyricsView.tsx`, `Flow.tsx`, `QrSheet.tsx`, `HomeMini.tsx`, `perfFlags.ts`, `components/layout.ts`, `AppleDock.tsx`, `Sea.tsx`, `Popup.tsx`, `WrapPill.tsx`, `LibraryScreen`, `LiveTabScreen`, `HomeSwitcher.tsx`, `ReactButton.tsx`, `motion.ts`, `ActionSheetProvider`, `MomentsSection.tsx`, `SpaceLyrics.tsx`, `AccountDrawer.tsx`, `AppleDock`, `PostCard`, `TicketPost.tsx`, `AccountDrawer`, `GlassWarning.tsx`, `DockIcons.tsx`, `selectionAsync`, `GlassLab.tsx`, `AppIconScreen.tsx`, `LabStamp.tsx`, `AppIconScreen`, `FindSongSheet.tsx`, `SleepRuler.tsx`, `renderItems`, `Deck`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.03973249409913454 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `Text` to `ref_react`, `useT`, `LibraryScreen.tsx`, `DeckSheet.tsx`, `Glass.tsx`, `ref_react_native_reanimated`, `RoomScreen.tsx`, `FrostFill`, `MyCollectionScreen.tsx`, `MinimalPlayer.tsx`, `Tap`, `LogScreen.tsx`, `NowPlayingScreen.tsx`, `useScreenSize`, `HaloPlayer.tsx`, `CollectionScreen.tsx`, `UpdatePopup.tsx`, `ThemeStudioScreen.tsx`, `kvSet`, `EditProfileScreen.tsx`, `Flow.tsx`, `PlayerProvider.tsx`, `QrSheet.tsx`, `WrapScreen.tsx`, `HomeMini.tsx`, `JankMonitor.tsx`, `Ambient.tsx`, `components/layout.ts`, `PlayerTransition.tsx`, `AppleDock.tsx`, `backdrop.tsx`, `Popup.tsx`, `useDraggable.ts`, `WrapPill.tsx`, `LookArt.tsx`, `LibraryScreen`, `LiveTabScreen`, `HomeSwitcher.tsx`, `ActionSheetProvider`, `MomentsSection.tsx`, `AccountDrawer.tsx`, `AppleDock`, `PostCard`, `TicketPost.tsx`, `AccountDrawer`, `GlassWarning.tsx`, `ThemeTransition.tsx`, `AppIconScreen.tsx`, `LabStamp.tsx`, `MiniPlayer.tsx`, `AppIconScreen`, `Deck`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Should `useT` be split into smaller, more focused modules?**
  _Cohesion score 0.0562478366216684 - nodes in this community are weakly interconnected._
- **Should `LibraryScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.03442982456140351 - nodes in this community are weakly interconnected._