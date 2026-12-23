# Graph Report - code  (2026-12-23)

## Corpus Check
- 338 files · ~454,790 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4337 nodes · 15705 edges · 141 communities (123 shown, 18 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 114 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- ref_react
- LibraryScreen.tsx
- HomeScreen.tsx
- SmartImage
- pop.ts
- fxEngine.ts
- useTheme
- WrapScreen.tsx
- T.tsx
- CollectionScreen.tsx
- SearchScreen.tsx
- ref_react_native_reanimated
- FloatingDock.tsx
- AppleDock.tsx
- LogScreen.tsx
- MyCollectionScreen.tsx
- i18n/index.ts
- db.ts
- Text
- alex.ts
- NowPlayingScreen.tsx
- appIcons.ts
- LookStep.tsx
- DeckSheet.tsx
- HomeScreen
- PlayerProvider.tsx
- community.ts
- auth.ts
- ref_expo_vector_icons
- rooms.ts
- ArtistScreen.tsx
- Flow.tsx
- MomentsSection.tsx
- VinylPlayer.tsx
- 015_music_rooms.sql
- FireplacePlayer.tsx
- ActionSheet.tsx
- PostComposer.tsx
- applog.ts
- ThemeProvider.tsx
- log
- LyricsView.tsx
- frames.ts
- audioPlayer.ts
- ToonSnow.tsx
- types.ts
- public.profiles
- AlexMessage.tsx
- perfFlags.ts
- ytmusic.ts
- SoundSheet.tsx
- coverTint.ts
- ThemeStudioScreen.tsx
- Ambient.tsx
- soundcloudImport.ts
- GenreScreen.tsx
- AvatarFrame.tsx
- SwipeBack.tsx
- EffectOverlay.tsx
- beachFlat.ts
- kvSet
- InsideStep.tsx
- skin.ts
- backdrop.tsx
- useScreenSize
- currentAccount
- appGate.ts
- blurLevel.ts
- ThemeShelf.tsx
- CardFrame.tsx
- Reorderable.tsx
- HomeBento.tsx
- backup.ts
- trending-sync/index.ts
- AppBackground.tsx
- LiveTabScreen
- SpaceLyrics.tsx
- lab-publish.js
- Lens.tsx
- social.ts
- Alex.tsx
- GlassLayer.tsx
- FileCache
- public.note_player_wanted
- TabHeader.tsx
- player-cache.mjs
- AlexFlat.tsx
- presence.ts
- touchWatch.ts
- 001_init.sql
- 020_notifications.sql
- ref_react_native_async_storage_async_storage
- ThemeTransition.tsx
- liquidEpoch.ts
- public
- ScreenSize.tsx
- AppIconScreen.tsx
- coverGradient.ts
- loadFonts
- ref_fs
- zing.ts
- GlassLab.tsx
- Sheet
- lastThumb
- searchMusic
- android-signing.js
- donations.ts
- walk
- leaves.ts
- android-release-tuning.js
- AudioModeSheet.tsx
- DetentSlider
- playerStage.ts
- AppIconScreen
- motion.ts
- smokeTones.ts
- lab-prune.js
- FxSource
- VinylProps
- snowflakes.ts
- public.post_rows
- Ctx
- currentAppIcon
- build-number.js
- LayerCtx
- Props
- RoomTicket.tsx
- matchAll
- Props
- 007_trending.sql
- 014_donations.sql
- setAlexLook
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
6. `SmartImage()` - 106 edges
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
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `row()` --calls--> `Text()`  [EXTRACTED]
  src/components/AccountDrawer.tsx → src/components/T.tsx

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

## Communities (141 total, 18 thin omitted)

### Community 0 - "ref_react"
Cohesion: 0.04
Nodes (103): AlexBubble(), bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin(), Zzz() (+95 more)

### Community 1 - "LibraryScreen.tsx"
Cohesion: 0.03
Nodes (102): openAccountDrawer(), AvatarFrame(), Count(), row(), PLANE_D, FollowerStack(), styles, DOT_RED() (+94 more)

### Community 2 - "HomeScreen.tsx"
Cohesion: 0.04
Nodes (92): BUBBLE_MIN, HOME_TAB_ORDER, Covers, H, Look, Mini, Pic(), readCovers() (+84 more)

### Community 3 - "SmartImage"
Cohesion: 0.05
Nodes (86): Cover(), SmartImage(), GreyBox(), CloseZone(), usePlayerActive(), QueueSheet, Slider(), set() (+78 more)

### Community 4 - "pop.ts"
Cohesion: 0.05
Nodes (74): useActionSheet(), CommentsPopup(), styles, FollowRow, Person, PersonPopup(), styles, cache (+66 more)

### Community 5 - "fxEngine.ts"
Cohesion: 0.05
Nodes (76): alone(), Api, applyEq(), applyMode(), Buf, bufferSource(), buildChain(), buildEq() (+68 more)

### Community 6 - "useTheme"
Cohesion: 0.07
Nodes (71): useContentInsets(), solidShadow(), EditHome(), HomeResetButton(), useHomeReset(), EnterFrom, useRotateEnter(), DiscoverSide() (+63 more)

### Community 7 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (82): Star(), styles, toon, TOON_STARS, open(), artistCode(), Avatar(), Bars() (+74 more)

### Community 8 - "T.tsx"
Cohesion: 0.07
Nodes (70): CreateRoomPopup(), myPlaylists(), alpha(), Avatar(), AVATAR_COLORS, canCopy(), CloseIcon(), colorFor() (+62 more)

### Community 9 - "CollectionScreen.tsx"
Cohesion: 0.05
Nodes (75): goArtist(), songActions(), mainArtist(), FadeBottom(), MaskedView, useAttachCover(), openComposer(), findSharedPlaylist() (+67 more)

### Community 10 - "SearchScreen.tsx"
Cohesion: 0.05
Nodes (64): play(), useDockCollapse(), useFrame(), Discover, DiscoverGrid(), loadTaste(), SearchDiscover(), styles (+56 more)

### Community 12 - "ref_react_native_reanimated"
Cohesion: 0.04
Nodes (55): release(), SPRING, DOCK_SPRING, dockCollapse, target, Freeze(), Pending, Suspender() (+47 more)

### Community 13 - "FloatingDock.tsx"
Cohesion: 0.05
Nodes (58): DropPreview(), DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles, withAlpha() (+50 more)

### Community 14 - "AppleDock.tsx"
Cohesion: 0.05
Nodes (59): AM, amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI() (+51 more)

### Community 15 - "LogScreen.tsx"
Cohesion: 0.06
Nodes (58): DayMeta, fmtTime(), getLog(), KEEP_DAYS, listLogDays(), LogLine, LogTag, logToText() (+50 more)

### Community 16 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (47): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+39 more)

### Community 17 - "i18n/index.ts"
Cohesion: 0.06
Nodes (52): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+44 more)

### Community 18 - "db.ts"
Cohesion: 0.06
Nodes (64): renderBody(), Item, pruneDays(), addToPlaylist(), cacheDel(), changed(), ContextKind, createPlaylist() (+56 more)

### Community 19 - "Text"
Cohesion: 0.06
Nodes (55): ActionRow(), BentoTile(), ChipsRow(), InputBody(), popEdge(), label(), squareRadius(), PlaylistRowItem (+47 more)

### Community 20 - "alex.ts"
Cohesion: 0.03
Nodes (15): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+7 more)

### Community 21 - "NowPlayingScreen.tsx"
Cohesion: 0.07
Nodes (50): useSheetOpen(), useBounce(), usePlayerTransition(), cache, render(), VectorIcon(), VectorOp, crumb() (+42 more)

### Community 23 - "LookStep.tsx"
Cohesion: 0.07
Nodes (46): MomentId, AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES (+38 more)

### Community 24 - "DeckSheet.tsx"
Cohesion: 0.07
Nodes (51): DeckKey(), DeckSheet(), close(), custom(), solo(), Depth(), LabelStyle, Ruler() (+43 more)

### Community 25 - "HomeScreen"
Cohesion: 0.05
Nodes (41): toggle(), HomeSwitcher(), pick(), Anchor, MenuCell(), ReactButton(), pick(), popIcon() (+33 more)

### Community 26 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (47): bigThumb(), pick(), showToast(), PlayContext, localUri(), makeT(), artistKey(), GENRE_QUERY (+39 more)

### Community 27 - "community.ts"
Cohesion: 0.08
Nodes (49): load(), remove(), send(), like(), load(), send(), like(), menu() (+41 more)

### Community 28 - "auth.ts"
Cohesion: 0.10
Nodes (47): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+39 more)

### Community 29 - "ref_expo_vector_icons"
Cohesion: 0.06
Nodes (37): Airplay, Route, Deck(), goTo(), settle(), DeckCard(), DeckItem, mod() (+29 more)

### Community 30 - "rooms.ts"
Cohesion: 0.10
Nodes (43): send(), myPosition(), RoomSync(), Sync(), Active, activeSubs, Bridge, createRoom() (+35 more)

### Community 31 - "ArtistScreen.tsx"
Cohesion: 0.09
Nodes (38): GlassScroll(), ArtistCard(), HeroPage, HeroPager(), styles, Grey(), greyOn(), MEDIA_W (+30 more)

### Community 32 - "Flow.tsx"
Cohesion: 0.11
Nodes (42): choose(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout() (+34 more)

### Community 33 - "MomentsSection.tsx"
Cohesion: 0.07
Nodes (43): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentsSection(), open(), OFFICE (+35 more)

### Community 34 - "VinylPlayer.tsx"
Cohesion: 0.10
Nodes (41): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useVinylFlags(), AnimatedSvgCircle (+33 more)

### Community 35 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 36 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (33): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+25 more)

### Community 37 - "ActionSheet.tsx"
Cohesion: 0.07
Nodes (33): ActionSheetProvider(), titleBar(), Colors, Content, CustomBody, Header, IconName, ORIENTATIONS (+25 more)

### Community 38 - "PostComposer.tsx"
Cohesion: 0.08
Nodes (37): AttachThumb(), AttachPicker(), row(), section(), ComposerHost(), composerListeners, entryToAttach(), myTracks() (+29 more)

### Community 39 - "applog.ts"
Cohesion: 0.09
Nodes (39): AppUpdater(), musicBusy(), stopMusic(), heapMB(), JankMonitor(), perfFlush(), Prof(), recent() (+31 more)

### Community 40 - "ThemeProvider.tsx"
Cohesion: 0.09
Nodes (38): hits, setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), isAccentId(), deviceTrendingRegion(), fontEpoch (+30 more)

### Community 41 - "log"
Cohesion: 0.09
Nodes (37): open(), AFFECTED, installedNativeVersion(), UpdateNotice(), log(), Cached, cachedList(), clientToken() (+29 more)

### Community 42 - "LyricsView.tsx"
Cohesion: 0.08
Nodes (37): useHeavyReady(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+29 more)

### Community 43 - "frames.ts"
Cohesion: 0.05
Nodes (12): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+4 more)

### Community 44 - "audioPlayer.ts"
Cohesion: 0.09
Nodes (28): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+20 more)

### Community 45 - "ToonSnow.tsx"
Cohesion: 0.08
Nodes (28): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+20 more)

### Community 46 - "types.ts"
Cohesion: 0.09
Nodes (33): GlassMaterial, LensMaterial, flake(), ThemeArt(), LiveAnchor, en, Language, vi (+25 more)

### Community 47 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 48 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (31): AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit(), Kind (+23 more)

### Community 49 - "perfFlags.ts"
Cohesion: 0.09
Nodes (28): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+20 more)

### Community 50 - "ytmusic.ts"
Cohesion: 0.09
Nodes (30): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+22 more)

### Community 51 - "SoundSheet.tsx"
Cohesion: 0.12
Nodes (27): ExtraAction, SheetAction, SheetColors, liveSleepTimer(), PRESETS, sleepLeftMinutes(), useSleepTimerSheet(), Label() (+19 more)

### Community 52 - "coverTint.ts"
Cohesion: 0.09
Nodes (28): prefetchThumbs(), thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba() (+20 more)

### Community 53 - "ThemeStudioScreen.tsx"
Cohesion: 0.07
Nodes (25): GLASS_MATERIALS, GLASS_TYPES, LensLook, lensPeak(), LensRim, copyIntoApp(), deleteAppFile(), rebaseAppFile() (+17 more)

### Community 54 - "Ambient.tsx"
Cohesion: 0.08
Nodes (27): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+19 more)

### Community 55 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 56 - "GenreScreen.tsx"
Cohesion: 0.14
Nodes (21): StretchyBg(), styles, useStretchScroll(), checkNetwork(), isOnline(), listeners, PROBES, schedule() (+13 more)

### Community 57 - "AvatarFrame.tsx"
Cohesion: 0.13
Nodes (24): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+16 more)

### Community 58 - "SwipeBack.tsx"
Cohesion: 0.14
Nodes (21): wakeTimers(), MotionCache(), on, setSliding(), subs, subscribe(), usePageSliding(), useSliding() (+13 more)

### Community 59 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 60 - "beachFlat.ts"
Cohesion: 0.12
Nodes (19): BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes(), Map (+11 more)

### Community 61 - "kvSet"
Cohesion: 0.17
Nodes (21): noteJank(), comment(), openPost(), isStudent(), dismissPublicSwitchNotice(), kvGet(), kvSet(), isPostRead() (+13 more)

### Community 62 - "InsideStep.tsx"
Cohesion: 0.12
Nodes (19): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+11 more)

### Community 63 - "skin.ts"
Cohesion: 0.11
Nodes (18): cache, cartoon(), DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT, haze(), material() (+10 more)

### Community 64 - "backdrop.tsx"
Cohesion: 0.18
Nodes (17): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, auroraSkySvg() (+9 more)

### Community 65 - "useScreenSize"
Cohesion: 0.30
Nodes (22): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+14 more)

### Community 66 - "currentAccount"
Cohesion: 0.18
Nodes (20): currentAccount(), fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb(), subs (+12 more)

### Community 67 - "appGate.ts"
Cohesion: 0.14
Nodes (17): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, loadSavedGate() (+9 more)

### Community 68 - "blurLevel.ts"
Cohesion: 0.14
Nodes (20): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, FRESH, HAS_LIVE_BLUR (+12 more)

### Community 69 - "ThemeShelf.tsx"
Cohesion: 0.10
Nodes (4): SHELF, Style, ACCENT_IDS, Shade

### Community 70 - "CardFrame.tsx"
Cohesion: 0.17
Nodes (18): SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+10 more)

### Community 71 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 72 - "HomeBento.tsx"
Cohesion: 0.21
Nodes (17): HomeBento, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+9 more)

### Community 73 - "backup.ts"
Cohesion: 0.22
Nodes (19): CHECKED(), HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor(), restore() (+11 more)

### Community 74 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 75 - "AppBackground.tsx"
Cohesion: 0.22
Nodes (11): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+3 more)

### Community 76 - "LiveTabScreen"
Cohesion: 0.14
Nodes (17): create(), longPress(), toggle(), follow(), open(), impactAsync(), notificationAsync(), run() (+9 more)

### Community 77 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 78 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 79 - "Lens.tsx"
Cohesion: 0.16
Nodes (13): useGlassLayer(), getEffect(), Lens(), LENS_PEAK, lensAvailable(), PEAK, Ctx, useGlassScroll() (+5 more)

### Community 80 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 81 - "Alex.tsx"
Cohesion: 0.22
Nodes (12): Alex(), AlexChoice(), AlexLive(), EYES_FX, HOLD, AlexPixel, alexGlow(), alexLayers() (+4 more)

### Community 82 - "GlassLayer.tsx"
Cohesion: 0.20
Nodes (14): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+6 more)

### Community 83 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 84 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 85 - "TabHeader.tsx"
Cohesion: 0.18
Nodes (12): AlexButton(), useUnread(), circle, HEADER_GAP, HEADER_H, HEADER_SIDE, MaskedView, ScrollEdge() (+4 more)

### Community 86 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 87 - "AlexFlat.tsx"
Cohesion: 0.19
Nodes (9): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze(), TabFadeCtx (+1 more)

### Community 88 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 89 - "touchWatch.ts"
Cohesion: 0.17
Nodes (14): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+6 more)

### Community 90 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 91 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 92 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.19
Nodes (11): apply(), listeners, setHistoryPaused(), browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient() (+3 more)

### Community 93 - "ThemeTransition.tsx"
Cohesion: 0.17
Nodes (9): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext (+1 more)

### Community 94 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 95 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 96 - "ScreenSize.tsx"
Cohesion: 0.18
Nodes (7): Props, ReorderableScrollView(), ReorderContext, ReorderContextValue, Size, SizeContext, registerBenchScroll()

### Community 97 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 98 - "coverGradient.ts"
Cohesion: 0.35
Nodes (9): accentOf(), cache, coverGradient(), css(), fromHsl(), gradientOf(), palette(), Rgb (+1 more)

### Community 100 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 101 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 102 - "GlassLab.tsx"
Cohesion: 0.33
Nodes (9): liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest() (+1 more)

### Community 103 - "Sheet"
Cohesion: 0.20
Nodes (4): MaskedView, Sheet(), row(), usePlayerPickLater()

### Community 104 - "lastThumb"
Cohesion: 0.33
Nodes (10): albumPlaylistId(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf() (+2 more)

### Community 105 - "searchMusic"
Cohesion: 0.24
Nodes (9): allButOne(), searchFiltered(), searchMusic(), searchOnce(), searchYouTube(), add(), topCard(), videoSong() (+1 more)

### Community 106 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 107 - "donations.ts"
Cohesion: 0.33
Nodes (8): build(), Donation, fetchFunding(), Milestone, num(), opt(), sb(), TopDonor

### Community 108 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 109 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 110 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 111 - "AudioModeSheet.tsx"
Cohesion: 0.36
Nodes (7): AudioModeHost(), closed(), DarkGlass(), openAudioMode(), setShown(), subs, useShown()

### Community 112 - "DetentSlider"
Cohesion: 0.29
Nodes (3): DetentSlider(), follow(), nearest()

### Community 113 - "playerStage.ts"
Cohesion: 0.32
Nodes (6): listeners, Stage, stage, subscribe(), useAmbientOff(), usePlayerUp()

### Community 114 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 115 - "motion.ts"
Cohesion: 0.25
Nodes (6): DUR, EASE_SHEET, popIn(), SPRING_FLICK, SPRING_SETTLE, timing

### Community 116 - "smokeTones.ts"
Cohesion: 0.32
Nodes (7): hex(), hexToRgb01(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), to255()

### Community 117 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 120 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 121 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 123 - "currentAppIcon"
Cohesion: 0.33
Nodes (6): useIconNow(), applyOnLeave(), currentAppIcon(), nativeIcon(), parseWordIcon(), setAppIcon()

### Community 124 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 128 - "matchAll"
Cohesion: 0.83
Nodes (4): matchAll(), frame(), report(), worker()

### Community 130 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 131 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 132 - "setAlexLook"
Cohesion: 0.67
Nodes (3): setAlexLook(), pick(), rename()

## Knowledge Gaps
- **18 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `ref_react`, `LibraryScreen.tsx`, `HomeScreen.tsx`, `SmartImage`, `pop.ts`, `useTheme`, `WrapScreen.tsx`, `T.tsx`, `CollectionScreen.tsx`, `SearchScreen.tsx`, `ref_react_native_reanimated`, `FloatingDock.tsx`, `AppleDock.tsx`, `LogScreen.tsx`, `MyCollectionScreen.tsx`, `i18n/index.ts`, `db.ts`, `NowPlayingScreen.tsx`, `LookStep.tsx`, `DeckSheet.tsx`, `HomeScreen`, `auth.ts`, `ref_expo_vector_icons`, `ArtistScreen.tsx`, `Flow.tsx`, `MomentsSection.tsx`, `VinylPlayer.tsx`, `FireplacePlayer.tsx`, `ActionSheet.tsx`, `PostComposer.tsx`, `LyricsView.tsx`, `ToonSnow.tsx`, `AlexMessage.tsx`, `perfFlags.ts`, `SoundSheet.tsx`, `ThemeStudioScreen.tsx`, `GenreScreen.tsx`, `InsideStep.tsx`, `ThemeShelf.tsx`, `HomeBento.tsx`, `LiveTabScreen`, `SpaceLyrics.tsx`, `TabHeader.tsx`, `AppIconScreen.tsx`, `GlassLab.tsx`, `Sheet`, `AppIconScreen`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.03627450980392157 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `ref_react`, `LibraryScreen.tsx`, `HomeScreen.tsx`, `SmartImage`, `fxEngine.ts`, `useTheme`, `WrapScreen.tsx`, `T.tsx`, `CollectionScreen.tsx`, `SearchScreen.tsx`, `ref_react_native_reanimated`, `FloatingDock.tsx`, `LogScreen.tsx`, `i18n/index.ts`, `db.ts`, `NowPlayingScreen.tsx`, `appIcons.ts`, `LookStep.tsx`, `HomeScreen`, `PlayerProvider.tsx`, `auth.ts`, `ref_expo_vector_icons`, `rooms.ts`, `MomentsSection.tsx`, `VinylPlayer.tsx`, `ActionSheet.tsx`, `PostComposer.tsx`, `applog.ts`, `ThemeProvider.tsx`, `AlexMessage.tsx`, `perfFlags.ts`, `ytmusic.ts`, `coverTint.ts`, `soundcloudImport.ts`, `GenreScreen.tsx`, `SwipeBack.tsx`, `InsideStep.tsx`, `currentAccount`, `appGate.ts`, `backup.ts`, `LiveTabScreen`, `GlassLayer.tsx`, `FileCache`, `touchWatch.ts`, `ref_react_native_async_storage_async_storage`, `liquidEpoch.ts`, `coverGradient.ts`, `loadFonts`, `zing.ts`, `searchMusic`, `currentAppIcon`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `LibraryScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.03488372093023256 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `ref_react`, `LibraryScreen.tsx`, `HomeScreen.tsx`, `SmartImage`, `pop.ts`, `WrapScreen.tsx`, `T.tsx`, `CollectionScreen.tsx`, `SearchScreen.tsx`, `ref_react_native_reanimated`, `FloatingDock.tsx`, `AppleDock.tsx`, `LogScreen.tsx`, `MyCollectionScreen.tsx`, `i18n/index.ts`, `Text`, `NowPlayingScreen.tsx`, `LookStep.tsx`, `DeckSheet.tsx`, `HomeScreen`, `PlayerProvider.tsx`, `ref_expo_vector_icons`, `ArtistScreen.tsx`, `Flow.tsx`, `MomentsSection.tsx`, `ActionSheet.tsx`, `PostComposer.tsx`, `ThemeProvider.tsx`, `AlexMessage.tsx`, `ThemeStudioScreen.tsx`, `Ambient.tsx`, `GenreScreen.tsx`, `SwipeBack.tsx`, `InsideStep.tsx`, `backdrop.tsx`, `useScreenSize`, `ThemeShelf.tsx`, `Reorderable.tsx`, `HomeBento.tsx`, `AppBackground.tsx`, `LiveTabScreen`, `TabHeader.tsx`, `ThemeTransition.tsx`, `AppIconScreen.tsx`, `Sheet`, `AppIconScreen`, `RoomTicket.tsx`?**
  _High betweenness centrality (0.056) - this node is a cross-community bridge._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.044036697247706424 - nodes in this community are weakly interconnected._
- **Should `SmartImage` be split into smaller, more focused modules?**
  _Cohesion score 0.046010483401281305 - nodes in this community are weakly interconnected._