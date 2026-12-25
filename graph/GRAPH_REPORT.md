# Graph Report - code  (2026-12-25)

## Corpus Check
- 369 files · ~487,749 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4733 nodes · 17240 edges · 165 communities (144 shown, 21 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 127 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- useTheme
- ref_react
- Text
- ActionSheet.tsx
- SmartImage
- Glass.tsx
- WrapScreen.tsx
- CollectionScreen.tsx
- LoopPost.tsx
- useScreenSize
- LogScreen.tsx
- useNav
- SearchScreen.tsx
- NowPlayingScreen.tsx
- fxEngine.ts
- alex.ts
- LibraryScreen.tsx
- UpdatePopup.tsx
- DeckSheet.tsx
- appIcons.ts
- RoomScreen.tsx
- MyCollectionScreen.tsx
- applog.ts
- VinylPlayer.tsx
- BeachPlayer.tsx
- importJob.ts
- FireplacePlayer.tsx
- PopKit.tsx
- SearchDiscover.tsx
- db.ts
- community.ts
- 015_music_rooms.sql
- auth.ts
- PlayerProvider.tsx
- flog
- LookStep.tsx
- Flow.tsx
- HomeScreen.tsx
- frames.ts
- log
- kvSet
- rooms.ts
- CodeStage.tsx
- SettingsScreen.tsx
- audioPlayer.ts
- currentAccount
- ref_react_native_reanimated
- downloads.ts
- SectionScreen.tsx
- public.profiles
- hapticTick
- pages.tsx
- alexBrain.ts
- spotifyImport.ts
- types.ts
- perfFlags.ts
- Ambient.tsx
- AccountDrawer.tsx
- PlayerTransition.tsx
- GlassLayer.tsx
- ArtistCard.tsx
- vibrate.ts
- LyricsView.tsx
- SpaceLyrics.tsx
- MomentsSection.tsx
- components/layout.ts
- ytmusic.ts
- EffectOverlay.tsx
- LiveTabScreen.tsx
- usePlayerPick
- dockCollapse.ts
- AvatarFrame.tsx
- Cassette.tsx
- HomeBento.tsx
- kit.tsx
- Room.tsx
- blurLevel.ts
- ReactButton.tsx
- ref_shopify_react_native_skia
- CardFrame.tsx
- motion.ts
- getBrowseSession
- app-update.test.js
- trending-sync/index.ts
- TopCluster.tsx
- HomeMini.tsx
- CodeLyrics.tsx
- lab-publish.js
- CreateRoomScreen
- MuseumScreen.tsx
- motion.tsx
- social.ts
- AppBackground.tsx
- GenresStep.tsx
- appGate.ts
- ThemeProvider
- FileCache
- LeafCanvas
- public.note_player_wanted
- GlassWarning.tsx
- player-cache.mjs
- Globe.tsx
- GlobeTexture
- presence.ts
- collection.ts
- images.ts
- ref_fs
- coverTint.ts
- useDraggable
- touchWatch.ts
- 001_init.sql
- 020_notifications.sql
- import-missing.test.js
- code-lyrics.test.js
- MiniPlayer.tsx
- liquidEpoch.ts
- public
- loadFonts
- ThemeTransition.tsx
- toonCover.ts
- useDraggable.ts
- WrapPill.tsx
- AppIconScreen.tsx
- homeEvents.ts
- HomeScreen
- zing.ts
- PlayerIcons.tsx
- walk
- ref_react_native_async_storage_async_storage
- android-signing.js
- leaves.ts
- CoverCropper
- AppIconScreen
- sceneOf
- lab-prune.js
- android-release-tuning.js
- Ctx
- FloatingDock
- searchMusic
- VinylProps
- scenes.ts
- snowflakes.ts
- smokeTones.ts
- public.post_rows
- GlobeHandle
- currentAppIcon
- grayCover.ts
- Bridge
- Props
- Props
- 007_trending.sql
- 014_donations.sql
- squish
- squish
- squish
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
- material
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 393 edges
2. `useTheme()` - 328 edges
3. `Tap()` - 284 edges
4. `useT()` - 264 edges
5. `log()` - 185 edges
6. `SmartImage()` - 117 edges
7. `kvSet()` - 110 edges
8. `kvGet()` - 104 edges
9. `useNav()` - 95 edges
10. `usePlayerPick()` - 93 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `put()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/deck/pages.tsx → src/components/haptics.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `row()` --calls--> `Text()`  [EXTRACTED]
  src/components/AccountDrawer.tsx → src/components/T.tsx
- `play()` --indirect_call--> `toTrack()`  [INFERRED]
  src/components/AlexBubble.tsx → src/music/lazy.ts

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

## Communities (165 total, 21 thin omitted)

### Community 0 - "useTheme"
Cohesion: 0.03
Nodes (135): useContentInsets(), GLASS_MATERIALS, GLASS_TYPES, migrateMaterial(), ToonBadge(), HomeArt, LINE, paint() (+127 more)

### Community 1 - "ref_react"
Cohesion: 0.04
Nodes (69): AppGateLock(), styles, AudioModeHost(), DarkGlass(), subs, useShown(), CropRect, SPRING (+61 more)

### Community 2 - "Text"
Cohesion: 0.05
Nodes (97): card(), fade(), mini(), tile(), FollowRow, Person, PersonPopup(), styles (+89 more)

### Community 3 - "ActionSheet.tsx"
Cohesion: 0.04
Nodes (82): ActionSheetProvider(), goArtist(), headerOf(), quick(), renderBody(), renderHead(), songActions(), Confirm (+74 more)

### Community 4 - "SmartImage"
Cohesion: 0.04
Nodes (77): AM, amBottom(), amEndPadding(), AppleDock(), BaseCell(), Cell(), lastRef, LENS (+69 more)

### Community 5 - "Glass.tsx"
Cohesion: 0.06
Nodes (65): bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin(), AG, AppleGlass() (+57 more)

### Community 6 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (77): open(), WrapData, artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf() (+69 more)

### Community 8 - "CollectionScreen.tsx"
Cohesion: 0.06
Nodes (60): useActionSheet(), FadeBottom(), MaskedView, GlassScroll(), DotMark(), RowDots(), openComposer(), StretchyBg() (+52 more)

### Community 9 - "LoopPost.tsx"
Cohesion: 0.06
Nodes (58): CommentsPopup(), styles, cache, InlineComments(), row(), InlineHandle, styles, BURST_IN (+50 more)

### Community 10 - "useScreenSize"
Cohesion: 0.07
Nodes (64): closed(), openAudioMode(), setShown(), LyricsView(), DOTS, CloseZone(), usePlayerActive(), QueueSheet (+56 more)

### Community 11 - "LogScreen.tsx"
Cohesion: 0.06
Nodes (58): DayMeta, dayOf(), fmtTime(), getDayLines(), getLog(), KEEP_DAYS, listLogDays(), LogLine (+50 more)

### Community 12 - "useNav"
Cohesion: 0.06
Nodes (59): Alex(), AlexBubble(), Zzz(), AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end() (+51 more)

### Community 13 - "SearchScreen.tsx"
Cohesion: 0.05
Nodes (57): play(), prefetchThumbs(), useDockCollapse(), loadTaste(), useDiscover(), showMore(), Stagger(), HEADER_GAP (+49 more)

### Community 14 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (58): useSheetOpen(), CodeLyrics(), useCodeLyricsOpen(), useBounce(), RestingPlayer(), usePlayerTransition(), subscribeOpen(), useQueueOpen() (+50 more)

### Community 15 - "fxEngine.ts"
Cohesion: 0.04
Nodes (54): bgStats, Api, Buf, bufferSource(), buildChain(), cacheDir(), Ctx, eq (+46 more)

### Community 16 - "alex.ts"
Cohesion: 0.03
Nodes (18): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+10 more)

### Community 17 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (56): BoldIcon(), PLANE_D, RepostIcon(), TOON_GAP, ProfileTab, openMyQr(), sheet(), dismissPublicSwitchNotice() (+48 more)

### Community 18 - "UpdatePopup.tsx"
Cohesion: 0.08
Nodes (52): Ask, Bar(), firstStep(), go(), Icon(), offerUpdate(), Sheet(), startUpdate() (+44 more)

### Community 19 - "DeckSheet.tsx"
Cohesion: 0.07
Nodes (52): DeckKey(), DeckSheet(), press(), show(), FADE, LabelStyle, SideButton(), SLEEP (+44 more)

### Community 21 - "RoomScreen.tsx"
Cohesion: 0.06
Nodes (45): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), landDockStrip(), Cell() (+37 more)

### Community 22 - "MyCollectionScreen.tsx"
Cohesion: 0.07
Nodes (47): AttachPicker(), section(), ComposerHost(), composerListeners, entryToAttach(), myTracks(), styles, trackToAttach() (+39 more)

### Community 23 - "applog.ts"
Cohesion: 0.09
Nodes (47): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), chunkKey(), clearLog(), crumbs (+39 more)

### Community 24 - "VinylPlayer.tsx"
Cohesion: 0.08
Nodes (46): PlayerDots(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder, FALLBACK (+38 more)

### Community 25 - "BeachPlayer.tsx"
Cohesion: 0.07
Nodes (37): Slider(), audio(), BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape() (+29 more)

### Community 26 - "importJob.ts"
Cohesion: 0.07
Nodes (46): cancelImport(), clearImport(), ImportFrom, ImportStep, parseYouTubeList(), put(), startImport(), end() (+38 more)

### Community 27 - "FireplacePlayer.tsx"
Cohesion: 0.06
Nodes (37): setCodeLyrics(), subs, useCodeChosen(), useCodeLyrics(), readTime(), getLiveRate(), BACK, BLOWN (+29 more)

### Community 28 - "PopKit.tsx"
Cohesion: 0.10
Nodes (41): CreateRoomPopup(), label(), myPlaylists(), squareRadius(), alpha(), Avatar(), AVATAR_COLORS, canCopy() (+33 more)

### Community 29 - "SearchDiscover.tsx"
Cohesion: 0.07
Nodes (40): useSearchLayout(), Discover, Item, opened, PAGE, shelfCard(), styles, Tab (+32 more)

### Community 30 - "db.ts"
Cohesion: 0.08
Nodes (44): addToPlaylist(), addToPlaylistAt(), changed(), ContextKind, createPlaylist(), DB, deletePlaylist(), getArtistListening() (+36 more)

### Community 31 - "community.ts"
Cohesion: 0.09
Nodes (44): load(), remove(), send(), like(), load(), send(), like(), repost() (+36 more)

### Community 32 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 33 - "auth.ts"
Cohesion: 0.10
Nodes (42): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+34 more)

### Community 34 - "PlayerProvider.tsx"
Cohesion: 0.07
Nodes (39): bigThumb(), setLastPlaySecs(), localUri(), useOffline(), makeT(), artistKey(), GENRE_QUERY, genreCache (+31 more)

### Community 35 - "flog"
Cohesion: 0.13
Nodes (38): alone(), applyEq(), applyMode(), buildEq(), cancelDip(), catchUp(), chainKey(), context() (+30 more)

### Community 36 - "LookStep.tsx"
Cohesion: 0.09
Nodes (37): AboutStep(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles, Band (+29 more)

### Community 37 - "Flow.tsx"
Cohesion: 0.14
Nodes (39): AlexPixel, About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout() (+31 more)

### Community 38 - "HomeScreen.tsx"
Cohesion: 0.09
Nodes (36): BUBBLE_MIN, HOME_TAB_ORDER, readCovers(), EdgeFade(), MaskedView, MomentsSection(), HEADER_SIDE, getRecent() (+28 more)

### Community 39 - "frames.ts"
Cohesion: 0.05
Nodes (14): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+6 more)

### Community 40 - "log"
Cohesion: 0.09
Nodes (36): open(), report(), heapMB(), JankMonitor(), M, marks, P, perfFlush() (+28 more)

### Community 41 - "kvSet"
Cohesion: 0.08
Nodes (37): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), comment(), openPost(), cleanLayout(), DEFAULT (+29 more)

### Community 42 - "rooms.ts"
Cohesion: 0.12
Nodes (39): myPosition(), RoomSync(), Sync(), Active, activeSubs, createRoom(), endLive(), entries (+31 more)

### Community 43 - "CodeStage.tsx"
Cohesion: 0.08
Nodes (33): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), picture() (+25 more)

### Community 44 - "SettingsScreen.tsx"
Cohesion: 0.10
Nodes (32): EnterFrom, useRotateEnter(), SplitPane(), askInstaller(), installerName(), useHaptics(), useInstaller(), useUpdate() (+24 more)

### Community 45 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (28): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+20 more)

### Community 46 - "currentAccount"
Cohesion: 0.14
Nodes (34): currentAccount(), rebaseAppFile(), profile, checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone() (+26 more)

### Community 47 - "ref_react_native_reanimated"
Cohesion: 0.10
Nodes (24): AlexChoice(), AlexLive(), EYES_FX, HOLD, Alex2D, EYES, Face, faceOf() (+16 more)

### Community 48 - "downloads.ts"
Cohesion: 0.11
Nodes (36): getDownloadedTracks(), getDownloads(), setDownload(), backfillCovers(), Batch, batches, batchOf(), busy (+28 more)

### Community 49 - "SectionScreen.tsx"
Cohesion: 0.12
Nodes (28): getTopArtists(), isSaved(), setSaved(), useDbVersion(), artistRefKey(), explore(), findArtist(), homeFeed() (+20 more)

### Community 50 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 51 - "hapticTick"
Cohesion: 0.10
Nodes (25): Marks, Piece, Scale(), clean(), drop(), live(), nudge(), ScaleSpec (+17 more)

### Community 52 - "pages.tsx"
Cohesion: 0.09
Nodes (31): APath, Band, Bands(), clock(), EqPage(), FadePage(), FOOT_H, HallPage() (+23 more)

### Community 53 - "alexBrain.ts"
Cohesion: 0.09
Nodes (31): AlexMood, AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt() (+23 more)

### Community 54 - "spotifyImport.ts"
Cohesion: 0.10
Nodes (31): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+23 more)

### Community 55 - "types.ts"
Cohesion: 0.11
Nodes (28): GlassMaterial, LensMaterial, en, Language, LANGUAGES, vi, AccentId, PopSettings (+20 more)

### Community 56 - "perfFlags.ts"
Cohesion: 0.10
Nodes (26): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+18 more)

### Community 57 - "Ambient.tsx"
Cohesion: 0.08
Nodes (29): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+21 more)

### Community 58 - "AccountDrawer.tsx"
Cohesion: 0.11
Nodes (24): AccountDrawer(), close(), go(), row(), DOT_WELL_DARK, drawerDim, DrawerPush(), drawerShift (+16 more)

### Community 59 - "PlayerTransition.tsx"
Cohesion: 0.09
Nodes (24): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), HeavyContext, LIGHT_OPEN, useHeavyReady() (+16 more)

### Community 60 - "GlassLayer.tsx"
Cohesion: 0.10
Nodes (23): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+15 more)

### Community 61 - "ArtistCard.tsx"
Cohesion: 0.14
Nodes (25): ARTIST_W, ArtistCard(), styles, HeroPager(), MEDIA_W, MediaCard(), styles, PICK_W (+17 more)

### Community 62 - "vibrate.ts"
Cohesion: 0.09
Nodes (27): create(), toggle(), pick(), send(), toggle(), follow(), open(), apply() (+19 more)

### Community 63 - "LyricsView.tsx"
Cohesion: 0.12
Nodes (28): markRender(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+20 more)

### Community 64 - "SpaceLyrics.tsx"
Cohesion: 0.13
Nodes (25): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+17 more)

### Community 65 - "MomentsSection.tsx"
Cohesion: 0.12
Nodes (25): pickMessage(), dayFor(), FREE, GRADS, MomentId, OFFICE, saved(), Slot (+17 more)

### Community 66 - "components/layout.ts"
Cohesion: 0.12
Nodes (24): DropPreview(), clamp(), computeLayout(), DOCK_THICKNESS, dockRect(), dockSize(), edgeVertical(), FULL_LENGTH (+16 more)

### Community 67 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 68 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 69 - "LiveTabScreen.tsx"
Cohesion: 0.14
Nodes (18): Bone(), Pulse(), RowBones(), circle, HeaderCircle(), MaskedView, ScrollEdge(), StatusVeil() (+10 more)

### Community 70 - "usePlayerPick"
Cohesion: 0.16
Nodes (20): InputBody(), clock(), FindSongSheet(), hear(), quiet(), preview(), TextInput(), afterFound() (+12 more)

### Community 71 - "dockCollapse.ts"
Cohesion: 0.12
Nodes (20): armHold(), begin(), release(), startLensUI(), DOCK_SPRING, dockCollapse, setDockCollapsed(), target (+12 more)

### Community 72 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (23): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+15 more)

### Community 73 - "Cassette.tsx"
Cohesion: 0.13
Nodes (17): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+9 more)

### Community 74 - "HomeBento.tsx"
Cohesion: 0.16
Nodes (18): HomeBento, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+10 more)

### Community 75 - "kit.tsx"
Cohesion: 0.13
Nodes (16): DOT_D, DOT_L, DotPal, OB, styles, Vinyl(), NeedleStep(), styles (+8 more)

### Community 76 - "Room.tsx"
Cohesion: 0.19
Nodes (20): AG, APath, back(), floor(), isHex(), Mic, mix(), n1() (+12 more)

### Community 77 - "blurLevel.ts"
Cohesion: 0.14
Nodes (20): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, FRESH, HAS_LIVE_BLUR (+12 more)

### Community 78 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (17): Anchor, MenuCell(), ReactButton(), longPress(), pick(), popIcon(), tap(), ReactMenu() (+9 more)

### Community 79 - "ref_shopify_react_native_skia"
Cohesion: 0.20
Nodes (14): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, SmokeSky() (+6 more)

### Community 80 - "CardFrame.tsx"
Cohesion: 0.17
Nodes (18): Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh(), Inside() (+10 more)

### Community 81 - "motion.ts"
Cohesion: 0.14
Nodes (17): Depth(), Bubble(), BUBBLES, crest(), Sea, Swell, Swelling, SWELLS (+9 more)

### Community 82 - "getBrowseSession"
Cohesion: 0.17
Nodes (20): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getCollection(), getExploreShelves() (+12 more)

### Community 83 - "app-update.test.js"
Cohesion: 0.12
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 84 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 85 - "TopCluster.tsx"
Cohesion: 0.16
Nodes (16): openAccountDrawer(), CLUSTER_H, CLUSTER_W, styles, TopCluster(), useAccountMenu(), fetchNotifications(), markAllRead() (+8 more)

### Community 86 - "HomeMini.tsx"
Cohesion: 0.16
Nodes (14): Covers, EditHome(), H, HomeResetButton(), Look, Mini, Pic(), Row() (+6 more)

### Community 87 - "CodeLyrics.tsx"
Cohesion: 0.18
Nodes (16): Caret(), EASE, FX_NAME, mm(), Mono(), Prompt(), styles, TabId (+8 more)

### Community 88 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 89 - "CreateRoomScreen"
Cohesion: 0.15
Nodes (15): pickRoomFile(), pickRoomPhoto(), close(), fromFile(), fromPhone(), pick(), copyIntoApp(), CreateRoomScreen() (+7 more)

### Community 90 - "MuseumScreen.tsx"
Cohesion: 0.21
Nodes (16): CardDeck(), DeckItem, getListeningStreak(), getMuseumMonth(), capKey(), dayKey(), MuseumScreen(), cell() (+8 more)

### Community 91 - "motion.tsx"
Cohesion: 0.16
Nodes (14): listeners, Stage, stage, subscribe(), useAmbientOff(), usePlayerUp(), MotionCache(), on (+6 more)

### Community 92 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 93 - "AppBackground.tsx"
Cohesion: 0.26
Nodes (13): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+5 more)

### Community 94 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 95 - "appGate.ts"
Cohesion: 0.20
Nodes (14): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, loadSavedGate() (+6 more)

### Community 96 - "ThemeProvider"
Cohesion: 0.17
Nodes (15): noteOrientation(), isAccentId(), toonSeed(), clampN(), derive(), hazeSeed(), isLook(), isPlainObject() (+7 more)

### Community 97 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 98 - "LeafCanvas"
Cohesion: 0.41
Nodes (16): AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas(), pickEffect() (+8 more)

### Community 99 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 100 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (8): Ask, beforeGlass(), GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles

### Community 101 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 102 - "Globe.tsx"
Cohesion: 0.19
Nodes (10): fx(), Globe, Props, RECTS, hsl(), TEX_SCALE, PLACE_GAP, PLACES (+2 more)

### Community 103 - "GlobeTexture"
Cohesion: 0.26
Nodes (6): GlobeTexture, hueOf(), text(), CollectionItem, itemKey(), Place

### Community 104 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 105 - "collection.ts"
Cohesion: 0.25
Nodes (13): addToCollection(), buildPlaces(), collectionCount(), collectionHas(), CollectionList, CollectionSong, getCollection(), read() (+5 more)

### Community 106 - "images.ts"
Cohesion: 0.27
Nodes (11): holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), apply(), held, keepUpright() (+3 more)

### Community 107 - "ref_fs"
Cohesion: 0.14
Nodes (9): fs, j, fs, j, n, fs, j, fs (+1 more)

### Community 108 - "coverTint.ts"
Cohesion: 0.23
Nodes (11): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+3 more)

### Community 109 - "useDraggable"
Cohesion: 0.23
Nodes (11): targetPosition(), anchorKey(), isOver(), targetKey(), useDraggable(), afterMerge(), cancel(), finish() (+3 more)

### Community 110 - "touchWatch.ts"
Cohesion: 0.18
Nodes (13): look(), changed(), down, lift(), onHomeBar(), Point, rootTouch, since (+5 more)

### Community 111 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 112 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 113 - "import-missing.test.js"
Cohesion: 0.17
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 114 - "code-lyrics.test.js"
Cohesion: 0.15
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 115 - "MiniPlayer.tsx"
Cohesion: 0.19
Nodes (9): ArtSlab(), MaskedView, MP_THICKNESS, useFrame(), clampV(), MiniPlayer(), pressIn(), styles (+1 more)

### Community 116 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 117 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 119 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 120 - "toonCover.ts"
Cohesion: 0.21
Nodes (11): hex(), jobs, line, lum(), mem, TOON_LIKED, TOON_PLAIN, ToonFace (+3 more)

### Community 121 - "useDraggable.ts"
Cohesion: 0.22
Nodes (10): DOCK_GAP, DOCK_PADDING, dockCell(), DOCK_RESIZE, LiveAnchor, mergeSlot(), Rect, Target (+2 more)

### Community 122 - "WrapPill.tsx"
Cohesion: 0.25
Nodes (10): GREY_DARK, GREY_LIGHT, Star(), styles, toon, TOON_STARS, WrapPill(), useStill() (+2 more)

### Community 123 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 124 - "homeEvents.ts"
Cohesion: 0.18
Nodes (7): libSubs, onLibraryPlaylists(), onTabShown(), RequestableTab, shownSubs, subs, tabSubs

### Community 125 - "HomeScreen"
Cohesion: 0.24
Nodes (9): onHomeReselect(), greetingKey(), HomeScreen(), blocks(), enter(), header(), openHomeFilter(), render() (+1 more)

### Community 126 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 127 - "PlayerIcons.tsx"
Cohesion: 0.38
Nodes (8): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), controls(), icon()

### Community 128 - "walk"
Cohesion: 0.24
Nodes (8): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), rawShelves(), walk(), txt()

### Community 129 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 130 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 131 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 132 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 133 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 134 - "sceneOf"
Cohesion: 0.39
Nodes (7): css(), lum(), sceneOf(), at(), tame(), toHsl(), toRgb()

### Community 135 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 136 - "android-release-tuning.js"
Cohesion: 0.29
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 138 - "FloatingDock"
Cohesion: 0.29
Nodes (4): DockIcon(), FloatingDock(), PlayerItem(), withAlpha()

### Community 139 - "searchMusic"
Cohesion: 0.43
Nodes (6): allButOne(), collect(), searchFiltered(), searchMusic(), searchOnce(), topCard()

### Community 141 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 142 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 143 - "smokeTones.ts"
Cohesion: 0.38
Nodes (6): hex(), hexToRgb01(), Rgb, SMOKE_COLORS, smokePalette(), to255()

### Community 144 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 146 - "currentAppIcon"
Cohesion: 0.33
Nodes (6): useIconNow(), applyOnLeave(), currentAppIcon(), nativeIcon(), parseWordIcon(), setAppIcon()

### Community 147 - "grayCover.ts"
Cohesion: 0.40
Nodes (5): cache, draw(), GREY, ROW, useGrayCover()

### Community 151 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 152 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **21 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `log()` connect `log` to `useTheme`, `ref_react`, `ActionSheet.tsx`, `Glass.tsx`, `WrapScreen.tsx`, `LoopPost.tsx`, `LogScreen.tsx`, `useNav`, `SearchScreen.tsx`, `NowPlayingScreen.tsx`, `fxEngine.ts`, `LibraryScreen.tsx`, `UpdatePopup.tsx`, `DeckSheet.tsx`, `appIcons.ts`, `MyCollectionScreen.tsx`, `applog.ts`, `VinylPlayer.tsx`, `importJob.ts`, `FireplacePlayer.tsx`, `SearchDiscover.tsx`, `auth.ts`, `PlayerProvider.tsx`, `flog`, `LookStep.tsx`, `Flow.tsx`, `HomeScreen.tsx`, `kvSet`, `rooms.ts`, `CodeStage.tsx`, `audioPlayer.ts`, `downloads.ts`, `alexBrain.ts`, `spotifyImport.ts`, `perfFlags.ts`, `GlassLayer.tsx`, `vibrate.ts`, `LyricsView.tsx`, `MomentsSection.tsx`, `ytmusic.ts`, `LiveTabScreen.tsx`, `usePlayerPick`, `dockCollapse.ts`, `kit.tsx`, `getBrowseSession`, `TopCluster.tsx`, `GenresStep.tsx`, `appGate.ts`, `ThemeProvider`, `FileCache`, `GlassWarning.tsx`, `coverTint.ts`, `useDraggable`, `touchWatch.ts`, `liquidEpoch.ts`, `loadFonts`, `useDraggable.ts`, `HomeScreen`, `zing.ts`, `ref_react_native_async_storage_async_storage`, `searchMusic`, `currentAppIcon`, `grayCover.ts`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.033192090395480225 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `useTheme`, `ref_react`, `ActionSheet.tsx`, `SmartImage`, `Glass.tsx`, `CollectionScreen.tsx`, `LoopPost.tsx`, `useScreenSize`, `LogScreen.tsx`, `useNav`, `SearchScreen.tsx`, `NowPlayingScreen.tsx`, `LibraryScreen.tsx`, `UpdatePopup.tsx`, `DeckSheet.tsx`, `RoomScreen.tsx`, `MyCollectionScreen.tsx`, `VinylPlayer.tsx`, `BeachPlayer.tsx`, `FireplacePlayer.tsx`, `PopKit.tsx`, `SearchDiscover.tsx`, `auth.ts`, `LookStep.tsx`, `Flow.tsx`, `HomeScreen.tsx`, `SettingsScreen.tsx`, `SectionScreen.tsx`, `hapticTick`, `pages.tsx`, `perfFlags.ts`, `AccountDrawer.tsx`, `ArtistCard.tsx`, `LyricsView.tsx`, `SpaceLyrics.tsx`, `MomentsSection.tsx`, `LiveTabScreen.tsx`, `usePlayerPick`, `Cassette.tsx`, `HomeBento.tsx`, `kit.tsx`, `ReactButton.tsx`, `motion.ts`, `HomeMini.tsx`, `CreateRoomScreen`, `MuseumScreen.tsx`, `GenresStep.tsx`, `GlassWarning.tsx`, `WrapPill.tsx`, `AppIconScreen.tsx`, `HomeScreen`, `CoverCropper`, `AppIconScreen`, `FloatingDock`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.0408673894912427 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `ref_react`, `Text`, `ActionSheet.tsx`, `SmartImage`, `Glass.tsx`, `WrapScreen.tsx`, `CollectionScreen.tsx`, `LoopPost.tsx`, `useScreenSize`, `LogScreen.tsx`, `useNav`, `SearchScreen.tsx`, `NowPlayingScreen.tsx`, `LibraryScreen.tsx`, `UpdatePopup.tsx`, `DeckSheet.tsx`, `RoomScreen.tsx`, `MyCollectionScreen.tsx`, `FireplacePlayer.tsx`, `PopKit.tsx`, `SearchDiscover.tsx`, `PlayerProvider.tsx`, `LookStep.tsx`, `Flow.tsx`, `HomeScreen.tsx`, `SettingsScreen.tsx`, `SectionScreen.tsx`, `Ambient.tsx`, `AccountDrawer.tsx`, `PlayerTransition.tsx`, `ArtistCard.tsx`, `MomentsSection.tsx`, `components/layout.ts`, `LiveTabScreen.tsx`, `dockCollapse.ts`, `HomeBento.tsx`, `kit.tsx`, `ref_shopify_react_native_skia`, `HomeMini.tsx`, `CreateRoomScreen`, `MuseumScreen.tsx`, `motion.tsx`, `AppBackground.tsx`, `GlassWarning.tsx`, `useDraggable`, `MiniPlayer.tsx`, `ThemeTransition.tsx`, `useDraggable.ts`, `AppIconScreen.tsx`, `HomeScreen`, `CoverCropper`, `AppIconScreen`, `FloatingDock`?**
  _High betweenness centrality (0.054) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.047400611620795105 - nodes in this community are weakly interconnected._
- **Should `ActionSheet.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.037546721032959564 - nodes in this community are weakly interconnected._