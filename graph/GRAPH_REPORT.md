# Graph Report - code  (2026-12-28)

## Corpus Check
- 416 files · ~555,676 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 5526 nodes · 19970 edges · 195 communities (174 shown, 21 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 154 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- AppleDock.tsx
- usePlayerPick
- layers.ts
- ThemeProvider.tsx
- ref_react
- Text
- currentAccount
- ActionSheet.tsx
- WrapScreen.tsx
- LoopPost.tsx
- LibraryScreen.tsx
- useT
- useNav
- audioPlayer.ts
- fxEngine.ts
- NowPlayingScreen.tsx
- CodeStage.tsx
- LogScreen.tsx
- appIcons.ts
- FloatingDock.tsx
- HomeScreen.tsx
- SwipeBack.tsx
- SearchScreen.tsx
- db.ts
- alex.ts
- SettingsScreen.tsx
- ThemeStudioScreen.tsx
- BeachPlayer.tsx
- Glass.tsx
- CollectionScreen.tsx
- LookStep.tsx
- auth.ts
- log
- FireplacePlayer.tsx
- MyCollectionScreen.tsx
- LyricEditScreen.tsx
- flog
- skin.ts
- ArtistScreen
- SmartImage
- pages.tsx
- 015_music_rooms.sql
- DeckSheet.tsx
- applog.ts
- Tap
- frames.ts
- VinylPlayer.tsx
- downloads.ts
- SettingsLook.tsx
- perfFlags.ts
- Cover.tsx
- AlexMessage.tsx
- QueueSheet.tsx
- SearchDiscover.tsx
- PlayerProvider.tsx
- Ambient.tsx
- AccountDrawer.tsx
- FramePlayer.tsx
- Scene.tsx
- alexBrain.ts
- StreakCard.tsx
- public.profiles
- ytmusic
- rooms.ts
- importJob.ts
- UpdatePopup.tsx
- ytmusic.ts
- LyricsView.tsx
- MuseumScreen.tsx
- appUpdate.ts
- Reorderable.tsx
- ArtistCard.tsx
- blurLevel.ts
- host.tsx
- Alex.tsx
- soundcloudImport.ts
- RoomCoverPicker.tsx
- look.ts
- useAnimatedBack
- LyricTimeScreen.tsx
- AdminScreen.tsx
- AppIconScreen.tsx
- EffectOverlay.tsx
- isCode
- ref_fs
- AlexScreen.tsx
- kvSet
- kit.tsx
- ref_react_native_reanimated
- AvatarFrame.tsx
- HomeSwitcher.tsx
- useScreenSize
- Flow.tsx
- Room.tsx
- GlassLayer.tsx
- MomentsSection.tsx
- ReactButton.tsx
- backup.ts
- 001_init.sql
- trending-sync/index.ts
- coverTint.ts
- backdrop.tsx
- TicketPost.tsx
- getPlaylists
- app-update.test.js
- supabase.ts
- CardFrame.tsx
- ToonTile.tsx
- sleepTimer.ts
- SpaceLyrics.tsx
- lab-publish.js
- vibrate.ts
- public
- feed-audio.test.js
- MapBackground.tsx
- widgets/looks.ts
- Timeline.tsx
- touchWatch.ts
- lyricEdits.ts
- lyrics.ts
- FileCache
- epicChain.ts
- public.note_player_wanted
- player-cache.mjs
- GlobeTexture
- ProfileHeroCard.tsx
- presence.ts
- loadFonts
- GlassWarning.tsx
- liquidEpoch.ts
- keptCollections.ts
- recommend.ts
- 020_notifications.sql
- TabHeader.tsx
- sync.tsx
- InsideStep.tsx
- ThemeTransition.tsx
- crashReports.ts
- code-player.test.js
- import-missing.test.js
- Scale.tsx
- SkinFill.tsx
- lastThumb
- getBrowseSession
- homeEvents.ts
- widgets/types.ts
- song-order.test.js
- code-scene.test.js
- paused-spot.test.js
- genreCache.ts
- selectionAsync
- GlassLab.tsx
- layouts.android.tsx
- lyric-time.test.js
- android-release-tuning.js
- Lens.tsx
- searchMusic
- walk
- layouts.ios.tsx
- zing.ts
- ActionSheetProvider
- ToonSnow.tsx
- RoomSync.tsx
- leaves.ts
- readPosts.ts
- icons
- lab-prune.js
- Ctx
- VinylProps
- snowflakes.ts
- ref_expo_application
- GlobeHandle
- LiveTabScreen
- checkSigning
- public.reposts
- 018_comment_threads.sql
- pull
- Bridge
- Confirm
- Card.tsx
- viewsOf
- 007_trending.sql
- 014_donations.sql
- widget-report.sh
- Props
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
- alexLayers
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 460 edges
2. `useTheme()` - 351 edges
3. `Tap()` - 327 edges
4. `useT()` - 307 edges
5. `log()` - 213 edges
6. `SmartImage()` - 140 edges
7. `kvSet()` - 112 edges
8. `kvGet()` - 108 edges
9. `useScreenSize()` - 104 edges
10. `useNav()` - 104 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `put()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/deck/pages.tsx → src/components/haptics.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `row()` --calls--> `Text()`  [EXTRACTED]
  src/components/AccountDrawer.tsx → src/components/T.tsx
- `open()` --calls--> `log()`  [EXTRACTED]
  src/components/AlexBubble.tsx → src/data/applog.ts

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
- 3-file cycle: `src/components/ActionSheet.tsx -> src/components/lyrics/host.tsx -> src/screens/LyricEditScreen.tsx -> src/components/ActionSheet.tsx`
- 4-file cycle: `src/data/applog.ts -> src/data/blackbox.ts -> src/data/db.ts -> src/data/importMissing.ts -> src/data/applog.ts`
- 4-file cycle: `src/components/glass/autoLens.ts -> src/data/db.ts -> src/data/importMissing.ts -> src/data/applog.ts -> src/components/glass/autoLens.ts`
- 4-file cycle: `src/components/ActionSheet.tsx -> src/components/PlayerTransition.tsx -> src/components/lyrics/host.tsx -> src/screens/LyricEditScreen.tsx -> src/components/ActionSheet.tsx`

## Communities (195 total, 21 thin omitted)

### Community 0 - "AppleDock.tsx"
Cohesion: 0.03
Nodes (82): AM, amBottom(), AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell() (+74 more)

### Community 1 - "usePlayerPick"
Cohesion: 0.05
Nodes (89): MiniLine(), openAudioMode(), partAt(), LeftSong(), TapePage(), LyricsView(), CloseZone(), usePlayerActive() (+81 more)

### Community 2 - "layers.ts"
Cohesion: 0.02
Nodes (6): BARE, PAPER_FEED, PAPER_LIB, PaperPage, TOPS, View

### Community 3 - "ThemeProvider.tsx"
Cohesion: 0.04
Nodes (90): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), GlassMaterial, LensMaterial, migrateMaterial(), outline() (+82 more)

### Community 4 - "ref_react"
Cohesion: 0.05
Nodes (66): styles, AudioModeHost(), closed(), DarkGlass(), setShown(), subs, useShown(), styles (+58 more)

### Community 5 - "Text"
Cohesion: 0.07
Nodes (77): name(), label(), time(), useContentInsets(), HomeBento, HomeTabTiles(), TabTile(), EditHome() (+69 more)

### Community 6 - "currentAccount"
Cohesion: 0.06
Nodes (83): AvatarFrame(), Count(), DOT_RED(), DotMark(), LibraryCornerPill(), BORDER_COLORS, RingAvatar(), StreakAvatar() (+75 more)

### Community 7 - "ActionSheet.tsx"
Cohesion: 0.05
Nodes (68): renderHead(), Content, CustomBody, ExtraAction, Header, IconName, Input, InputBody() (+60 more)

### Community 8 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (87): GREY_DARK, GREY_LIGHT, Star(), styles, toon, TOON_STARS, WrapPill(), open() (+79 more)

### Community 9 - "LoopPost.tsx"
Cohesion: 0.06
Nodes (75): useActionSheet(), CommentsPopup(), load(), remove(), send(), cache, CommentParts, InlineComments() (+67 more)

### Community 10 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (70): SheetAction, FolderBack, CellInfo, CodeProfile(), Dash(), KIND_ICON, KindButtons(), LibCell() (+62 more)

### Community 11 - "useT"
Cohesion: 0.07
Nodes (68): feedAudio, FeedSoundGate(), main, shown(), useFeedSound(), row(), useAttachCover(), authorOf() (+60 more)

### Community 13 - "useNav"
Cohesion: 0.06
Nodes (65): alpha(), Avatar(), CloseIcon(), colorFor(), CoverBox(), FloatPopup(), PopCard(), inner() (+57 more)

### Community 14 - "audioPlayer.ts"
Cohesion: 0.05
Nodes (47): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+39 more)

### Community 15 - "fxEngine.ts"
Cohesion: 0.04
Nodes (60): epicDose(), Api, Buf, bufferSource(), buildChain(), cacheDir(), chainKey(), clockWas (+52 more)

### Community 16 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (58): useSheetOpen(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce() (+50 more)

### Community 17 - "CodeStage.tsx"
Cohesion: 0.06
Nodes (59): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), picture() (+51 more)

### Community 18 - "LogScreen.tsx"
Cohesion: 0.06
Nodes (51): read(), DayMeta, dayOf(), fmtTime(), getDayLines(), listLogDays(), logToText(), p2() (+43 more)

### Community 19 - "appIcons.ts"
Cohesion: 0.03
Nodes (4): applyOnLeave(), native, nativeIcon(), setAppIcon()

### Community 20 - "FloatingDock.tsx"
Cohesion: 0.06
Nodes (51): amEndPadding(), DropPreview(), contentInsets(), DockIcon(), FloatingDock(), Origin, PlayerItem(), styles (+43 more)

### Community 21 - "HomeScreen.tsx"
Cohesion: 0.06
Nodes (53): HOME_TAB_ORDER, Covers, H, Look, Mini, Pic(), readCovers(), Row() (+45 more)

### Community 22 - "SwipeBack.tsx"
Cohesion: 0.07
Nodes (49): release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M (+41 more)

### Community 23 - "SearchScreen.tsx"
Cohesion: 0.06
Nodes (48): useDockCollapse(), useGlass(), useFrame(), SearchFocus(), Stagger(), genres, checkNetwork(), getOffline() (+40 more)

### Community 24 - "db.ts"
Cohesion: 0.08
Nodes (52): renderBody(), myTracks(), songItems(), alexReact(), addToPlaylist(), addToPlaylistAt(), changed(), ContextKind (+44 more)

### Community 25 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 26 - "SettingsScreen.tsx"
Cohesion: 0.07
Nodes (45): GlassScroll(), cleanTag(), ProfileEditSheet(), EnterFrom, useRotateEnter(), ProfileHero(), SupportRow(), SplitPane() (+37 more)

### Community 27 - "ThemeStudioScreen.tsx"
Cohesion: 0.06
Nodes (38): setBlurPick(), GLASS_MATERIALS, GLASS_TYPES, LENS, LensLook, lensPeak(), LensRim, rimShadow() (+30 more)

### Community 28 - "BeachPlayer.tsx"
Cohesion: 0.07
Nodes (37): Slider(), audio(), musicSupported, BeachScene, buildBeach(), band(), foamShape(), swellShape() (+29 more)

### Community 29 - "Glass.tsx"
Cohesion: 0.07
Nodes (41): AlexBubble(), open(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles (+33 more)

### Community 30 - "CollectionScreen.tsx"
Cohesion: 0.07
Nodes (42): FadeBottom(), MaskedView, StretchyBg(), styles, useStretchScroll(), getPlaylist(), setPlaylistCover(), setPlaylistPublic() (+34 more)

### Community 31 - "LookStep.tsx"
Cohesion: 0.09
Nodes (36): AboutStep(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles, GENRES (+28 more)

### Community 32 - "auth.ts"
Cohesion: 0.10
Nodes (44): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+36 more)

### Community 33 - "log"
Cohesion: 0.08
Nodes (44): clock(), FindSongSheet(), hear(), quiet(), preview(), log(), kvGet(), all() (+36 more)

### Community 34 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (33): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+25 more)

### Community 35 - "MyCollectionScreen.tsx"
Cohesion: 0.10
Nodes (35): fx(), Globe, RECTS, TEX_SCALE, landDockStrip(), addToCollection(), buildPlaces(), CAPACITY (+27 more)

### Community 36 - "LyricEditScreen.tsx"
Cohesion: 0.12
Nodes (33): applyEdit(), borrowWords(), lay(), LyricEdit, moved(), pace(), plain(), r2() (+25 more)

### Community 37 - "flog"
Cohesion: 0.13
Nodes (37): alone(), applyEq(), applyMode(), buildEq(), cancelDip(), catchUp(), clockRuns(), context() (+29 more)

### Community 38 - "skin.ts"
Cohesion: 0.08
Nodes (32): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+24 more)

### Community 39 - "ArtistScreen"
Cohesion: 0.08
Nodes (36): DeskItem, HomeDesk(), lastDays(), mmss(), RecentRows(), styles, LibraryWindow(), BAND (+28 more)

### Community 40 - "SmartImage"
Cohesion: 0.09
Nodes (34): SmartImage(), coverEdge(), onImagePill(), onImageText(), isSaved(), setSaved(), useDbVersion(), homeFeed() (+26 more)

### Community 41 - "pages.tsx"
Cohesion: 0.08
Nodes (40): APath, at(), Band, Bands(), clock(), EpicPage(), EqPage(), FadePage() (+32 more)

### Community 42 - "015_music_rooms.sql"
Cohesion: 0.12
Nodes (29): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+21 more)

### Community 43 - "DeckSheet.tsx"
Cohesion: 0.07
Nodes (37): DeckKey(), DeckSheet(), press(), show(), solo(), Depth(), FADE, LabelStyle (+29 more)

### Community 44 - "applog.ts"
Cohesion: 0.09
Nodes (38): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), chunkKey(), clearLog(), crumbs (+30 more)

### Community 45 - "Tap"
Cohesion: 0.07
Nodes (41): GlassFill(), one(), RowDots(), PlaylistRows(), tabBtn(), btn(), HeaderCircle(), APressable (+33 more)

### Community 46 - "frames.ts"
Cohesion: 0.05
Nodes (14): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, frameScale() (+6 more)

### Community 47 - "VinylPlayer.tsx"
Cohesion: 0.11
Nodes (37): PlayerDots(), usePlayerTransition(), useVinylFlags(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver (+29 more)

### Community 48 - "downloads.ts"
Cohesion: 0.10
Nodes (36): quick(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey(), dir() (+28 more)

### Community 49 - "SettingsLook.tsx"
Cohesion: 0.08
Nodes (33): CodeArt(), HomeArt, LINE, paint(), SCENES, StyleArt(), box(), cleanLayout() (+25 more)

### Community 50 - "perfFlags.ts"
Cohesion: 0.08
Nodes (31): DOCK_SPRING, dockCollapse, target, BenchState, clearBench(), lostFrames, runBench(), sleep() (+23 more)

### Community 51 - "Cover.tsx"
Cohesion: 0.08
Nodes (30): Cover(), FollowerStack(), styles, Grey(), GreyBox(), greyOn(), Image(), styles (+22 more)

### Community 52 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (34): AlexButton(), AlexMessageHost(), close(), emit(), Kind, Msg, pickMessage(), reopenAlexMessage() (+26 more)

### Community 53 - "QueueSheet.tsx"
Cohesion: 0.09
Nodes (27): HeavyContext, LIGHT_OPEN, useHeavyReady(), usePaperStageClock(), edge(), INTO, NOW_H, Paper (+19 more)

### Community 54 - "SearchDiscover.tsx"
Cohesion: 0.10
Nodes (31): Browse(), name(), Discover, DiscoverGrid(), DiscoverSide(), HeroCard(), Item, loadTaste() (+23 more)

### Community 55 - "PlayerProvider.tsx"
Cohesion: 0.08
Nodes (30): bgStats, PlayContext, localUri(), setFxResolver(), Around, follow(), fresh(), Memo (+22 more)

### Community 56 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 57 - "AccountDrawer.tsx"
Cohesion: 0.11
Nodes (28): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+20 more)

### Community 58 - "FramePlayer.tsx"
Cohesion: 0.10
Nodes (28): DOTS, Backdrop, css(), EASY, fmt(), Hsl, lum(), MOVE (+20 more)

### Community 59 - "Scene.tsx"
Cohesion: 0.11
Nodes (33): PAPER_LANDS, PAPER_PAGES, PAPER_VIEWS, PaperLand, PaperLayer, PaperView, Clock, DarkClock() (+25 more)

### Community 60 - "alexBrain.ts"
Cohesion: 0.10
Nodes (30): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt(), now (+22 more)

### Community 61 - "StreakCard.tsx"
Cohesion: 0.09
Nodes (29): Act, BALLS, Big(), text(), cookie(), DIGITS, DotNumber(), FIRS (+21 more)

### Community 62 - "public.profiles"
Cohesion: 0.15
Nodes (26): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+18 more)

### Community 63 - "ytmusic"
Cohesion: 0.13
Nodes (26): play(), charts(), explore(), loadTrending(), loadTrendingIn(), once(), RANGE_MATCH, remote (+18 more)

### Community 64 - "rooms.ts"
Cohesion: 0.16
Nodes (29): send(), Active, activeSubs, createRoom(), endLive(), entries, Entry, entry() (+21 more)

### Community 65 - "importJob.ts"
Cohesion: 0.11
Nodes (27): setPlaylistDescription(), cancelImport(), ImportFrom, ImportStep, parseYouTubeList(), put(), startImport(), end() (+19 more)

### Community 66 - "UpdatePopup.tsx"
Cohesion: 0.16
Nodes (25): Ask, Bar(), firstStep(), go(), Icon(), offerUpdate(), Sheet(), startUpdate() (+17 more)

### Community 67 - "ytmusic.ts"
Cohesion: 0.09
Nodes (25): ArtistPage, AudioInfo, browse(), CARD_KINDS, CardKind, CLIENTS, Collection, Genre (+17 more)

### Community 68 - "LyricsView.tsx"
Cohesion: 0.11
Nodes (27): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsProps (+19 more)

### Community 69 - "MuseumScreen.tsx"
Cohesion: 0.11
Nodes (24): CardDeck(), Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), Props (+16 more)

### Community 70 - "appUpdate.ts"
Cohesion: 0.09
Nodes (26): apkFile(), Asset, CAN_INSTALL, downloadApk(), FOLLOWS_RELEASES, freshOf(), fs(), IDLE (+18 more)

### Community 71 - "Reorderable.tsx"
Cohesion: 0.11
Nodes (22): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+14 more)

### Community 72 - "ArtistCard.tsx"
Cohesion: 0.15
Nodes (21): ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, MEDIA_W, MediaCard() (+13 more)

### Community 73 - "blurLevel.ts"
Cohesion: 0.12
Nodes (22): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, FRESH, HAS_LIVE_BLUR (+14 more)

### Community 74 - "host.tsx"
Cohesion: 0.13
Nodes (21): LyricTool, LyricToolHost(), set(), SLIDE, Stage(), subs, ToolProps, toolShift (+13 more)

### Community 75 - "Alex.tsx"
Cohesion: 0.13
Nodes (18): EYES_FX, HOLD, Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf() (+10 more)

### Community 76 - "soundcloudImport.ts"
Cohesion: 0.13
Nodes (25): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), matchUpload() (+17 more)

### Community 77 - "RoomCoverPicker.tsx"
Cohesion: 0.12
Nodes (21): popupFill(), albumItems(), CARD_IN, Item, pickRoomFile(), pickRoomPhoto(), playlistItems(), RoomCoverPicker() (+13 more)

### Community 78 - "look.ts"
Cohesion: 0.13
Nodes (18): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+10 more)

### Community 79 - "useAnimatedBack"
Cohesion: 0.16
Nodes (21): FollowRow, PersonPopup(), feedKey(), rankPage(), score(), useFeed(), applyPatch(), fetchFollowing24h() (+13 more)

### Community 80 - "LyricTimeScreen.tsx"
Cohesion: 0.16
Nodes (21): alpha(), clock(), Icon, Pick(), PlayButton(), styles, ToolHead(), useSungNow() (+13 more)

### Community 81 - "AdminScreen.tsx"
Cohesion: 0.13
Nodes (22): AttachPicker(), row(), section(), tabBtn(), trackToAttach(), useSession(), AdminDeviceScreen(), ask() (+14 more)

### Community 82 - "AppIconScreen.tsx"
Cohesion: 0.11
Nodes (23): getToastImpl(), setToastImpl(), showToast(), APP_ICONS, AppIcon, appIconPending(), PAPER_ICONS, PARTNER_ICONS (+15 more)

### Community 83 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 84 - "isCode"
Cohesion: 0.12
Nodes (20): DrawerPush(), Quick(), Cell(), tile(), LabStamp(), Stamp, STAMP, styles (+12 more)

### Community 85 - "ref_fs"
Cohesion: 0.09
Nodes (17): app, bt, fs, g, gradleFile, path, rel, use (+9 more)

### Community 86 - "AlexScreen.tsx"
Cohesion: 0.13
Nodes (20): Alex(), AlexChoice(), AlexLive(), ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, alexGlow() (+12 more)

### Community 87 - "kvSet"
Cohesion: 0.17
Nodes (21): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+13 more)

### Community 88 - "kit.tsx"
Cohesion: 0.13
Nodes (17): DOT_D, DOT_L, DotPal, styles, Vinyl(), NeedleStep(), afterLanding(), styles (+9 more)

### Community 89 - "ref_react_native_reanimated"
Cohesion: 0.13
Nodes (17): BUBBLES, crest(), Swell, Swelling, SWELLS, H, h(), hapticPress() (+9 more)

### Community 90 - "AvatarFrame.tsx"
Cohesion: 0.15
Nodes (21): AvatarFrameDrawn(), Butterfly(), FrameFx(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal(), place() (+13 more)

### Community 91 - "HomeSwitcher.tsx"
Cohesion: 0.15
Nodes (17): HomeTabId, TabIcon(), EASE, HomeSwitcher(), pick(), Icon(), KEY, ORDER (+9 more)

### Community 92 - "useScreenSize"
Cohesion: 0.30
Nodes (22): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+14 more)

### Community 93 - "Flow.tsx"
Cohesion: 0.28
Nodes (19): Step, styles, AboutFlow(), AboutStep, Cta(), deviceLanguage(), FlowTop(), fold() (+11 more)

### Community 94 - "Room.tsx"
Cohesion: 0.19
Nodes (20): AG, APath, back(), floor(), isHex(), Mic, mix(), n1() (+12 more)

### Community 95 - "GlassLayer.tsx"
Cohesion: 0.14
Nodes (16): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+8 more)

### Community 96 - "MomentsSection.tsx"
Cohesion: 0.16
Nodes (18): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+10 more)

### Community 97 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (17): Anchor, MenuCell(), ReactButton(), longPress(), pick(), popIcon(), tap(), ReactMenu() (+9 more)

### Community 98 - "backup.ts"
Cohesion: 0.20
Nodes (20): CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor() (+12 more)

### Community 99 - "001_init.sql"
Cohesion: 0.14
Nodes (13): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+5 more)

### Community 100 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 101 - "coverTint.ts"
Cohesion: 0.16
Nodes (15): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+7 more)

### Community 102 - "backdrop.tsx"
Cohesion: 0.19
Nodes (14): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+6 more)

### Community 103 - "TicketPost.tsx"
Cohesion: 0.15
Nodes (15): ActionBox(), Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg() (+7 more)

### Community 104 - "getPlaylists"
Cohesion: 0.19
Nodes (17): dbVersion(), getLikedIds(), getPlaylists(), subscribeDb(), getLibrary(), LibraryKind, librarySnapshot(), useLibrary() (+9 more)

### Community 105 - "app-update.test.js"
Cohesion: 0.13
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 106 - "supabase.ts"
Cohesion: 0.18
Nodes (15): supabase, AppGateLock(), appBuildNumber(), channelName(), check(), GateState, getState(), listeners (+7 more)

### Community 107 - "CardFrame.tsx"
Cohesion: 0.21
Nodes (16): FrameSwings(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+8 more)

### Community 108 - "ToonTile.tsx"
Cohesion: 0.17
Nodes (15): TOON_GAP, ToonTile(), hex(), jobs, line, lum(), mem, read() (+7 more)

### Community 109 - "sleepTimer.ts"
Cohesion: 0.24
Nodes (16): liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer(), emit(), getSleepTimer(), setFade(), setSleepTimer() (+8 more)

### Community 110 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 111 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 112 - "vibrate.ts"
Cohesion: 0.15
Nodes (15): create(), open(), apply(), impactAsync(), ImpactFeedbackStyle, listeners, notificationAsync(), NotificationFeedbackType (+7 more)

### Community 113 - "public"
Cohesion: 0.14
Nodes (8): public.handle_new_user(), public.set_username(), public.library_backups, public.set_room_tracks(), public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 114 - "feed-audio.test.js"
Cohesion: 0.15
Nodes (10): assert, file, fs, m, path, song(), ts, wait() (+2 more)

### Community 115 - "MapBackground.tsx"
Cohesion: 0.19
Nodes (11): clock, Drift(), MapBackground(), MAP_SECONDS, mapShader(), listeners, Stage, stage (+3 more)

### Community 116 - "widgets/looks.ts"
Cohesion: 0.20
Nodes (14): TOON_ACCENTS, both(), buildLooks(), code(), DOT, from(), hex(), LOOK_IDS (+6 more)

### Community 117 - "Timeline.tsx"
Cohesion: 0.17
Nodes (14): heard(), SongClock, useSongClock(), Block, Drag, Held, NONE, Picked() (+6 more)

### Community 118 - "touchWatch.ts"
Cohesion: 0.16
Nodes (15): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+7 more)

### Community 119 - "lyricEdits.ts"
Cohesion: 0.30
Nodes (15): at(), getLyricEdit(), held, keep(), list(), saveLyricEdit(), sb(), setList() (+7 more)

### Community 120 - "lyrics.ts"
Cohesion: 0.21
Nodes (14): addWords(), better, cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight (+6 more)

### Community 121 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 122 - "epicChain.ts"
Cohesion: 0.12
Nodes (11): Api, Buf, CINEMA, Ctx, Dose, ECHO_TIMES, EchoTimes, epicChain() (+3 more)

### Community 123 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 124 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 125 - "GlobeTexture"
Cohesion: 0.26
Nodes (7): GlobeTexture, hsl(), hueOf(), text(), CollectionItem, itemKey(), Place

### Community 126 - "ProfileHeroCard.tsx"
Cohesion: 0.18
Nodes (12): CookieAvatar(), cookiePath(), Icon, MaskView, ProfileHeroCard(), ProfileRound, ProfileStat, styles (+4 more)

### Community 127 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 129 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (7): Ask, GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles

### Community 130 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 131 - "keptCollections.ts"
Cohesion: 0.24
Nodes (13): isDownloaded(), fillKept(), getKept(), ids, keep(), KeptCollection, keptHasDownloads(), KeptKind (+5 more)

### Community 132 - "recommend.ts"
Cohesion: 0.18
Nodes (13): artistKey(), GENRE_QUERY, genreCache, genreQuery(), genreSongs(), noteListen(), radioCache, sessionArtistSkips (+5 more)

### Community 133 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 134 - "TabHeader.tsx"
Cohesion: 0.21
Nodes (10): circle, CodeEdge(), HEADER_GAP, HEADER_H, HEADER_SIDE, MaskedView, ScrollEdge(), StatusVeil() (+2 more)

### Community 135 - "sync.tsx"
Cohesion: 0.22
Nodes (10): bigThumb(), nowPlayingMeta(), hasWidgets, cover(), Lib, scheme(), Sync(), run() (+2 more)

### Community 136 - "InsideStep.tsx"
Cohesion: 0.22
Nodes (12): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+4 more)

### Community 137 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 138 - "crashReports.ts"
Cohesion: 0.21
Nodes (8): AFFECTED, installedNativeVersion(), UpdateNotice(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), initSentry()

### Community 139 - "code-player.test.js"
Cohesion: 0.17
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 140 - "import-missing.test.js"
Cohesion: 0.18
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 141 - "Scale.tsx"
Cohesion: 0.24
Nodes (9): Marks, Piece, Scale(), clean(), drop(), live(), nudge(), ScaleSpec (+1 more)

### Community 142 - "SkinFill.tsx"
Cohesion: 0.27
Nodes (9): countLiveBlur(), HazeFill(), SkinFill(), SkinKind, Foot(), ToonBlock(), PaperCard(), PressScaleCtx (+1 more)

### Community 143 - "lastThumb"
Cohesion: 0.29
Nodes (12): albumPlaylistId(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf() (+4 more)

### Community 144 - "getBrowseSession"
Cohesion: 0.23
Nodes (11): coreTitle(), getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getUpNext() (+3 more)

### Community 145 - "homeEvents.ts"
Cohesion: 0.18
Nodes (8): libSubs, onHomeReselect(), openLibraryPlaylists(), RequestableTab, requestTab(), shownSubs, subs, tabSubs

### Community 146 - "widgets/types.ts"
Cohesion: 0.20
Nodes (8): nowPlaying, streak, Base, Env, Handle, Look, Looks, StreakProps

### Community 147 - "song-order.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, list, mod, path, src, test, ts

### Community 148 - "code-scene.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, mod, path, shaders, src, test, ts

### Community 149 - "paused-spot.test.js"
Cohesion: 0.20
Nodes (10): assert, fs, mod, old, path, run(), src, st() (+2 more)

### Community 150 - "genreCache.ts"
Cohesion: 0.27
Nodes (10): prefetchThumbs(), cachedGenre(), GENRE_CARD, inflight, key(), loadGenre(), mem, warmGenres() (+2 more)

### Community 151 - "selectionAsync"
Cohesion: 0.18
Nodes (9): toggle(), selectionAsync(), toggle(), readAll(), go(), CoverRing(), fmtTime(), ringOf() (+1 more)

### Community 152 - "GlassLab.tsx"
Cohesion: 0.29
Nodes (10): hasLiquidGlass, liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS (+2 more)

### Community 153 - "layouts.android.tsx"
Cohesion: 0.20
Nodes (5): NowPlaying(), nowPlaying, Streak(), streak, NowProps

### Community 154 - "lyric-time.test.js"
Cohesion: 0.20
Nodes (8): assert, found, fs, mod, path, src, test, ts

### Community 155 - "android-release-tuning.js"
Cohesion: 0.20
Nodes (9): app, fs, g, gradleFile, more, path, props, propsFile (+1 more)

### Community 156 - "Lens.tsx"
Cohesion: 0.31
Nodes (7): useGlassLayer(), getEffect(), Lens(), lensAvailable(), PEAK, Ctx, useGlassScroll()

### Community 157 - "searchMusic"
Cohesion: 0.24
Nodes (9): allButOne(), searchFiltered(), searchMusic(), searchOnce(), searchYouTube(), add(), topCard(), videoSong() (+1 more)

### Community 158 - "walk"
Cohesion: 0.24
Nodes (8): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), rawShelves(), walk(), txt()

### Community 159 - "layouts.ios.tsx"
Cohesion: 0.20
Nodes (6): Conf, NowPlaying(), nowPlaying, streak, test, LookId

### Community 160 - "zing.ts"
Cohesion: 0.44
Nodes (7): call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 161 - "ActionSheetProvider"
Cohesion: 0.28
Nodes (6): ActionSheetProvider(), goArtist(), headerOf(), songActions(), mainArtist(), openLyricTool()

### Community 162 - "ToonSnow.tsx"
Cohesion: 0.33
Nodes (8): FallingFlake, Flake(), LAYERS, rng(), SnowCap, snowCapPath(), SnowLayer(), styles

### Community 163 - "RoomSync.tsx"
Cohesion: 0.39
Nodes (8): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), setRoomPlayerBridge(), slimTrack(), useRoom()

### Community 164 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 165 - "readPosts.ts"
Cohesion: 0.43
Nodes (7): comment(), openPost(), isPostRead(), load(), markPostRead(), subs, usePostRead()

### Community 167 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 170 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 171 - "ref_expo_application"
Cohesion: 0.33
Nodes (5): paperIconsIn(), APP_VERSION, appId, oauthRedirect(), isLab()

### Community 173 - "LiveTabScreen"
Cohesion: 0.47
Nodes (5): LiveTabScreen(), askCode(), goLive(), join(), open()

### Community 174 - "checkSigning"
Cohesion: 0.53
Nodes (5): checkSigning(), parseProfile(), read(), Signed, verdict()

### Community 175 - "public.reposts"
Cohesion: 0.53
Nodes (5): public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 176 - "018_comment_threads.sql"
Cohesion: 0.47
Nodes (5): comment_likes_user, post_comments_parent, post_comments_same_post, public.comment_likes, public.post_comments_same_post()

### Community 180 - "Card.tsx"
Cohesion: 0.50
Nodes (3): PaperTone, PAPER_IMG, PAPER_EDGE

### Community 182 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 183 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **21 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `AppleDock.tsx`, `usePlayerPick`, `ref_react`, `currentAccount`, `ActionSheet.tsx`, `WrapScreen.tsx`, `LoopPost.tsx`, `LibraryScreen.tsx`, `useT`, `useNav`, `NowPlayingScreen.tsx`, `LogScreen.tsx`, `FloatingDock.tsx`, `HomeScreen.tsx`, `SearchScreen.tsx`, `db.ts`, `SettingsScreen.tsx`, `ThemeStudioScreen.tsx`, `BeachPlayer.tsx`, `Glass.tsx`, `CollectionScreen.tsx`, `LookStep.tsx`, `auth.ts`, `log`, `FireplacePlayer.tsx`, `MyCollectionScreen.tsx`, `LyricEditScreen.tsx`, `ArtistScreen`, `SmartImage`, `pages.tsx`, `DeckSheet.tsx`, `Tap`, `VinylPlayer.tsx`, `SettingsLook.tsx`, `perfFlags.ts`, `Cover.tsx`, `QueueSheet.tsx`, `SearchDiscover.tsx`, `AccountDrawer.tsx`, `FramePlayer.tsx`, `StreakCard.tsx`, `UpdatePopup.tsx`, `LyricsView.tsx`, `MuseumScreen.tsx`, `ArtistCard.tsx`, `RoomCoverPicker.tsx`, `look.ts`, `useAnimatedBack`, `LyricTimeScreen.tsx`, `AdminScreen.tsx`, `AppIconScreen.tsx`, `isCode`, `AlexScreen.tsx`, `kit.tsx`, `ref_react_native_reanimated`, `HomeSwitcher.tsx`, `Flow.tsx`, `MomentsSection.tsx`, `ReactButton.tsx`, `TicketPost.tsx`, `supabase.ts`, `ToonTile.tsx`, `sleepTimer.ts`, `SpaceLyrics.tsx`, `Timeline.tsx`, `ProfileHeroCard.tsx`, `GlassWarning.tsx`, `TabHeader.tsx`, `InsideStep.tsx`, `Scale.tsx`, `selectionAsync`, `GlassLab.tsx`, `ActionSheetProvider`, `LiveTabScreen`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `AppleDock.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.03002528445006321 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `usePlayerPick`, `ThemeProvider.tsx`, `ref_react`, `Text`, `currentAccount`, `ActionSheet.tsx`, `WrapScreen.tsx`, `LibraryScreen.tsx`, `useT`, `useNav`, `audioPlayer.ts`, `fxEngine.ts`, `NowPlayingScreen.tsx`, `CodeStage.tsx`, `LogScreen.tsx`, `appIcons.ts`, `FloatingDock.tsx`, `HomeScreen.tsx`, `SwipeBack.tsx`, `SearchScreen.tsx`, `SettingsScreen.tsx`, `Glass.tsx`, `LookStep.tsx`, `auth.ts`, `flog`, `DeckSheet.tsx`, `applog.ts`, `Tap`, `VinylPlayer.tsx`, `downloads.ts`, `SettingsLook.tsx`, `perfFlags.ts`, `Cover.tsx`, `AlexMessage.tsx`, `SearchDiscover.tsx`, `FramePlayer.tsx`, `alexBrain.ts`, `ytmusic`, `rooms.ts`, `importJob.ts`, `UpdatePopup.tsx`, `ytmusic.ts`, `MuseumScreen.tsx`, `appUpdate.ts`, `host.tsx`, `soundcloudImport.ts`, `isCode`, `kvSet`, `kit.tsx`, `GlassLayer.tsx`, `MomentsSection.tsx`, `backup.ts`, `coverTint.ts`, `supabase.ts`, `vibrate.ts`, `MapBackground.tsx`, `touchWatch.ts`, `lyricEdits.ts`, `lyrics.ts`, `FileCache`, `loadFonts`, `GlassWarning.tsx`, `liquidEpoch.ts`, `keptCollections.ts`, `recommend.ts`, `sync.tsx`, `crashReports.ts`, `lastThumb`, `searchMusic`, `zing.ts`, `ActionSheetProvider`, `RoomSync.tsx`, `LiveTabScreen`, `checkSigning`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `usePlayerPick` be split into smaller, more focused modules?**
  _Cohesion score 0.047434314935637455 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `Text` to `AppleDock.tsx`, `usePlayerPick`, `ThemeProvider.tsx`, `ref_react`, `currentAccount`, `ActionSheet.tsx`, `WrapScreen.tsx`, `LoopPost.tsx`, `LibraryScreen.tsx`, `useT`, `useNav`, `NowPlayingScreen.tsx`, `LogScreen.tsx`, `FloatingDock.tsx`, `HomeScreen.tsx`, `SwipeBack.tsx`, `SearchScreen.tsx`, `SettingsScreen.tsx`, `ThemeStudioScreen.tsx`, `Glass.tsx`, `CollectionScreen.tsx`, `LookStep.tsx`, `MyCollectionScreen.tsx`, `skin.ts`, `ArtistScreen`, `SmartImage`, `DeckSheet.tsx`, `Tap`, `SettingsLook.tsx`, `Cover.tsx`, `QueueSheet.tsx`, `SearchDiscover.tsx`, `PlayerProvider.tsx`, `Ambient.tsx`, `AccountDrawer.tsx`, `StreakCard.tsx`, `ytmusic`, `UpdatePopup.tsx`, `MuseumScreen.tsx`, `Reorderable.tsx`, `ArtistCard.tsx`, `RoomCoverPicker.tsx`, `useAnimatedBack`, `LyricTimeScreen.tsx`, `AdminScreen.tsx`, `AppIconScreen.tsx`, `isCode`, `AlexScreen.tsx`, `kit.tsx`, `HomeSwitcher.tsx`, `useScreenSize`, `Flow.tsx`, `MomentsSection.tsx`, `backdrop.tsx`, `TicketPost.tsx`, `getPlaylists`, `supabase.ts`, `ProfileHeroCard.tsx`, `GlassWarning.tsx`, `TabHeader.tsx`, `sync.tsx`, `ThemeTransition.tsx`, `ActionSheetProvider`, `LiveTabScreen`?**
  _High betweenness centrality (0.045) - this node is a cross-community bridge._
- **Should `layers.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.019230769230769232 - nodes in this community are weakly interconnected._
- **Should `ThemeProvider.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.03790141896938014 - nodes in this community are weakly interconnected._