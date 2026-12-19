# Graph Report - code  (2026-12-19)

## Corpus Check
- 307 files · ~398,815 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 3805 nodes · 13559 edges · 145 communities (129 shown, 16 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 86 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- T.tsx
- HomeScreen.tsx
- useT
- WrapScreen.tsx
- db.ts
- Text
- MyCollectionScreen.tsx
- CollectionScreen.tsx
- SettingsScreen.tsx
- rooms.ts
- fxEngine.ts
- NowPlayingScreen.tsx
- ref_react_native_reanimated
- spotifyImport.ts
- AudioModeSheet.tsx
- SearchScreen.tsx
- PlayerProvider.tsx
- appIcons.ts
- alex.ts
- FrostFill
- Flow.tsx
- VinylPlayer.tsx
- LibraryScreen.tsx
- ArtistScreen.tsx
- layout.ts
- log
- AppleDock.tsx
- 015_music_rooms.sql
- useTheme
- frames.ts
- AccountDrawer.tsx
- AlexMessage.tsx
- Ambient.tsx
- ActionSheet.tsx
- ThemeProvider.tsx
- kvSet
- audioPlayer.ts
- PlayerTransition.tsx
- perfFlags.ts
- GlassLayer.tsx
- community.ts
- HaloPlayer.tsx
- public.profiles
- ThemeStudioScreen.tsx
- HomeScreen
- QrSheet.tsx
- types.ts
- Reorderable.tsx
- LyricsView.tsx
- Glass.tsx
- profile.ts
- ProfileHeroCard.tsx
- ArtistCard.tsx
- applog.ts
- ytmusic.ts
- EffectOverlay.tsx
- LogScreen.tsx
- kvGet
- RoomCoverPicker.tsx
- EditProfileScreen.tsx
- FloatingDock.tsx
- useScreenSize
- MuseumScreen.tsx
- lyrics.ts
- ref_react
- AlexBubble.tsx
- backdrop.tsx
- AvatarFrame.tsx
- UserScreen.tsx
- PostCard.tsx
- HomeBento.tsx
- LogScreen
- trending-sync/index.ts
- Alex.tsx
- SpaceLyrics.tsx
- TicketPost.tsx
- alexBrain.ts
- AuthScreen
- fonts.ts
- currentAccount
- public.note_player_wanted
- GenresStep.tsx
- cacheSet
- FileCache
- 001_init.sql
- appGate.ts
- player-cache.mjs
- AlexFlat.tsx
- presence.ts
- lab-publish.js
- blackbox.ts
- lastThumb
- 020_notifications.sql
- ThemeTransition.tsx
- coverTint.ts
- MomentsSection.tsx
- AlexScreen.tsx
- skin.ts
- supabase.ts
- AppleDock
- ref_expo_file_system
- presets.ts
- AppIconScreen.tsx
- getBrowseSession
- AppBackground.tsx
- ref_fs
- LiveTabScreen
- shareLink.ts
- notifications.ts
- android-signing.js
- walk
- leaves.ts
- motion.ts
- android-release-tuning.js
- CoverCropper
- AppIconScreen
- smokeTones.ts
- public
- ref_react_native_async_storage_async_storage
- lab-prune.js
- currentAppIcon
- FxSource
- VinylProps
- snowflakes.ts
- Ctx
- public.reposts
- 018_comment_threads.sql
- crossfade.ts
- build-number.js
- Props
- UpdateNotice.tsx
- strings.ts
- 007_trending.sql
- 014_donations.sql
- squish
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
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

## Communities (145 total, 16 thin omitted)

### Community 0 - "T.tsx"
Cohesion: 0.07
Nodes (73): useActionSheet(), CreateRoomPopup(), myPlaylists(), landDockStrip(), alpha(), Avatar(), AVATAR_COLORS, canCopy() (+65 more)

### Community 1 - "HomeScreen.tsx"
Cohesion: 0.06
Nodes (68): play(), Discover, loadTaste(), styles, Tab, TABS, useDiscover(), cacheGet() (+60 more)

### Community 2 - "useT"
Cohesion: 0.05
Nodes (62): AppGateLock(), styles, CenterItem, CenterMenu(), styles, CommentsPopup(), styles, CountryPicker() (+54 more)

### Community 3 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (82): Star(), styles, WrapPill(), open(), WrapData, artistCode(), Avatar(), Bars() (+74 more)

### Community 4 - "db.ts"
Cohesion: 0.05
Nodes (73): myTracks(), playlistItems(), songItems(), addToPlaylist(), changed(), ContextKind, createPlaylist(), DB (+65 more)

### Community 5 - "Text"
Cohesion: 0.05
Nodes (68): card(), fade(), mini(), tile(), ActionRow(), titleBar(), BentoTile(), ChipsRow() (+60 more)

### Community 7 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (51): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+43 more)

### Community 8 - "CollectionScreen.tsx"
Cohesion: 0.05
Nodes (64): useDockCollapse(), DotMark(), Stagger(), Action, fetchSharedPlaylist(), getDownloads(), setPlaylistCover(), backfillCovers() (+56 more)

### Community 9 - "SettingsScreen.tsx"
Cohesion: 0.07
Nodes (57): useContentInsets(), solidShadow(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), Seg() (+49 more)

### Community 10 - "rooms.ts"
Cohesion: 0.06
Nodes (62): create(), Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu() (+54 more)

### Community 11 - "fxEngine.ts"
Cohesion: 0.07
Nodes (58): AppUpdater(), musicBusy(), stopMusic(), bgStats, flushLog(), audio(), Api, applyMode() (+50 more)

### Community 12 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (51): useSheetOpen(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce() (+43 more)

### Community 13 - "ref_react_native_reanimated"
Cohesion: 0.07
Nodes (51): SPRING, H, hapticTick(), AboutStep(), next(), AGE_IDS, AGES, Chip() (+43 more)

### Community 14 - "spotifyImport.ts"
Cohesion: 0.05
Nodes (61): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+53 more)

### Community 15 - "AudioModeSheet.tsx"
Cohesion: 0.07
Nodes (50): Airplay, airplay(), AudioModeHost(), DarkGlass(), openAudioMode(), Piece(), PRESETS, Route (+42 more)

### Community 16 - "SearchScreen.tsx"
Cohesion: 0.06
Nodes (48): useGlass(), useFrame(), EnterFrom, useRotateEnter(), SearchDiscover(), RAIL_W, SearchRail(), styles (+40 more)

### Community 17 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (53): bigThumb(), Item, getTaste(), ListenStats, PlayContext, RecentItem, setLastPlaySecs(), Taste (+45 more)

### Community 19 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 20 - "FrostFill"
Cohesion: 0.08
Nodes (46): GlassFill(), glassShadow(), rimShadow(), EDGE, FrostFill(), alpha(), LibraryCornerPill(), SegmentSwitch() (+38 more)

### Community 21 - "Flow.tsx"
Cohesion: 0.10
Nodes (44): choose(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout() (+36 more)

### Community 22 - "VinylPlayer.tsx"
Cohesion: 0.08
Nodes (45): vinylArt, AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder, FALLBACK (+37 more)

### Community 23 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (36): PLANE_D, Ctx, GlassScroll(), ProfileTab, openMyQr(), ReorderableScrollView(), CLUSTER_H, sheet() (+28 more)

### Community 24 - "ArtistScreen.tsx"
Cohesion: 0.07
Nodes (38): prefetchThumbs(), FadeBottom(), MaskedView, squareRadius(), coverEdge(), onImagePill(), onImageText(), StretchyBg() (+30 more)

### Community 25 - "layout.ts"
Cohesion: 0.07
Nodes (41): DropPreview(), clamp(), computeLayout(), DOCK_GAP, DOCK_PADDING, DOCK_THICKNESS, dockCell(), dockRect() (+33 more)

### Community 26 - "log"
Cohesion: 0.09
Nodes (36): release(), DOCK_SPRING, dockCollapse, target, report(), beginMotion(), beginMotionAny(), endMotion() (+28 more)

### Community 27 - "AppleDock.tsx"
Cohesion: 0.07
Nodes (38): AM, amBottom(), amEndPadding(), lastRef, LENS, SNAP, SQUISH, styles (+30 more)

### Community 28 - "015_music_rooms.sql"
Cohesion: 0.12
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 29 - "useTheme"
Cohesion: 0.10
Nodes (36): Cell(), AppleDockLand(), CardDeck(), MediaCard(), DockPreview(), IconPreview(), lookSkin(), LookTiles() (+28 more)

### Community 30 - "frames.ts"
Cohesion: 0.05
Nodes (15): LayeredFrame, WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_FX, FRAME_IDS, FRAME_SWINGS (+7 more)

### Community 31 - "AccountDrawer.tsx"
Cohesion: 0.10
Nodes (32): AccountDrawer(), close(), go(), row(), DOT_WELL_DARK, Icon, openAccountDrawer(), Shimmer() (+24 more)

### Community 32 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (34): Alex(), AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close() (+26 more)

### Community 33 - "Ambient.tsx"
Cohesion: 0.08
Nodes (32): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+24 more)

### Community 34 - "ActionSheet.tsx"
Cohesion: 0.08
Nodes (27): ActionSheetProvider(), goArtist(), renderBody(), songActions(), Colors, Content, CustomBody, ExtraAction (+19 more)

### Community 35 - "ThemeProvider.tsx"
Cohesion: 0.10
Nodes (32): hits, setAutoLensHandler(), setAutoLensState(), isLens(), migrateMaterial(), noteOrientation(), isAccentId(), popSystemTheme() (+24 more)

### Community 36 - "kvSet"
Cohesion: 0.15
Nodes (31): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+23 more)

### Community 37 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (24): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+16 more)

### Community 38 - "PlayerTransition.tsx"
Cohesion: 0.08
Nodes (24): Freeze(), Pending, Suspender(), ArtSlab(), GlassInside(), MaskedView, NoLens(), MP_THICKNESS (+16 more)

### Community 39 - "perfFlags.ts"
Cohesion: 0.09
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 40 - "GlassLayer.tsx"
Cohesion: 0.09
Nodes (24): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+16 more)

### Community 41 - "community.ts"
Cohesion: 0.12
Nodes (30): load(), remove(), send(), load(), send(), onCode(), find(), addComment() (+22 more)

### Community 42 - "HaloPlayer.tsx"
Cohesion: 0.11
Nodes (27): LyricsView(), CloseZone(), usePlayerTransition(), useLyrics(), ACircle, APath, DotGrid(), fmt() (+19 more)

### Community 43 - "public.profiles"
Cohesion: 0.16
Nodes (25): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+17 more)

### Community 44 - "ThemeStudioScreen.tsx"
Cohesion: 0.09
Nodes (22): GLASS_MATERIALS, GLASS_TYPES, LensMaterial, LensRim, NEON_COLORS, rgbHex(), styles, useThrottle() (+14 more)

### Community 45 - "HomeScreen"
Cohesion: 0.08
Nodes (17): HomeBento, HomeSwitcher(), onHomeReselect(), onTabShown(), RequestableTab, shownSubs, subs, tabSubs (+9 more)

### Community 46 - "QrSheet.tsx"
Cohesion: 0.08
Nodes (20): Cam, cam(), QrScannerHost(), add(), styles, subs, useOpen(), add() (+12 more)

### Community 47 - "types.ts"
Cohesion: 0.11
Nodes (25): GlassMaterial, Language, ACCENT_IDS, AccentId, ACCENTS, Shade, PopSettings, AmbientPresetId (+17 more)

### Community 48 - "Reorderable.tsx"
Cohesion: 0.11
Nodes (22): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+14 more)

### Community 49 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (27): markRender(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+19 more)

### Community 50 - "Glass.tsx"
Cohesion: 0.09
Nodes (21): AG, EDGE, GlassInsideCtx, hasIosDockGlass, LG, LGModule, bumpLiquid(), LiquidTabCtx (+13 more)

### Community 51 - "profile.ts"
Cohesion: 0.15
Nodes (25): profile, CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile(), ImageSlot, key() (+17 more)

### Community 52 - "ProfileHeroCard.tsx"
Cohesion: 0.13
Nodes (22): Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh(), Inside() (+14 more)

### Community 53 - "ArtistCard.tsx"
Cohesion: 0.14
Nodes (20): ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, MEDIA_W, styles (+12 more)

### Community 54 - "applog.ts"
Cohesion: 0.12
Nodes (25): activeAt, blackBox(), chunkKey(), clearLog(), crumbs, installAppLog(), wrap(), KEEP_DAYS (+17 more)

### Community 55 - "ytmusic.ts"
Cohesion: 0.09
Nodes (22): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+14 more)

### Community 56 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 57 - "LogScreen.tsx"
Cohesion: 0.11
Nodes (18): isStableBuild(), setCrashReports(), ALL_ON, Flags, flags, resetVinylFlags(), safeGet(), setVinylFlag() (+10 more)

### Community 58 - "kvGet"
Cohesion: 0.18
Nodes (21): noteJank(), DayMeta, getDayLines(), scrubLog(), crashReportsOn(), subs, useCrashReports(), kvGet() (+13 more)

### Community 59 - "RoomCoverPicker.tsx"
Cohesion: 0.13
Nodes (20): popupFill(), cleanTag(), ProfileEditSheet(), styles, albumItems(), CARD_IN, Item, pickRoomFile() (+12 more)

### Community 60 - "EditProfileScreen.tsx"
Cohesion: 0.17
Nodes (19): ProfileHeroCard(), FRAMES_ON, hasCardFrame(), isPremiumFrame(), ownedFrames(), wearFrame(), holdPortrait(), pickSquareImage() (+11 more)

### Community 61 - "FloatingDock.tsx"
Cohesion: 0.13
Nodes (15): Cover(), DockGlyph(), FALLBACK, ICONS, Id, LiveGlyph(), DockIcon(), FloatingDock() (+7 more)

### Community 62 - "useScreenSize"
Cohesion: 0.28
Nodes (23): useScreenSize(), FadeLayer(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower() (+15 more)

### Community 63 - "MuseumScreen.tsx"
Cohesion: 0.15
Nodes (20): Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), SPRING, styles (+12 more)

### Community 64 - "lyrics.ts"
Cohesion: 0.17
Nodes (17): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+9 more)

### Community 65 - "ref_react"
Cohesion: 0.17
Nodes (9): BackdropBlur(), BlurTargetCtx, InsideBlurTargetCtx, Props, SkinKind, outline(), RoomTicket(), SPRING (+1 more)

### Community 66 - "AlexBubble.tsx"
Cohesion: 0.14
Nodes (16): BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin(), Zzz() (+8 more)

### Community 67 - "backdrop.tsx"
Cohesion: 0.19
Nodes (15): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+7 more)

### Community 68 - "AvatarFrame.tsx"
Cohesion: 0.19
Nodes (19): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+11 more)

### Community 69 - "UserScreen.tsx"
Cohesion: 0.17
Nodes (18): feedKey(), rankPage(), score(), useFeed(), applyPatch(), fetchPosts(), fetchSharedPlaylists(), onPostPatch() (+10 more)

### Community 70 - "PostCard.tsx"
Cohesion: 0.20
Nodes (18): PostCard(), comment(), like(), menu(), openPost(), repost(), soon(), styles (+10 more)

### Community 71 - "HomeBento.tsx"
Cohesion: 0.20
Nodes (17): HOME_TAB_ORDER, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+9 more)

### Community 72 - "LogScreen"
Cohesion: 0.15
Nodes (13): dayOf(), p2(), copyDay(), Badges(), LogCalendar(), LogDayList(), Props, styles (+5 more)

### Community 73 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 74 - "Alex.tsx"
Cohesion: 0.18
Nodes (14): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+6 more)

### Community 75 - "SpaceLyrics.tsx"
Cohesion: 0.22
Nodes (17): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+9 more)

### Community 76 - "TicketPost.tsx"
Cohesion: 0.15
Nodes (15): ActionBox(), Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg() (+7 more)

### Community 77 - "alexBrain.ts"
Cohesion: 0.15
Nodes (18): AlexMood, AlexPhase, BASE_EN, BASE_VI, baseFor(), ENGLISH_HOME, inflight, isStudent() (+10 more)

### Community 78 - "AuthScreen"
Cohesion: 0.19
Nodes (19): cleanUsername(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field(), forgot() (+11 more)

### Community 79 - "fonts.ts"
Cohesion: 0.11
Nodes (8): DISPLAY_FONT, epochSubs, fontEpoch, fontsLoaded(), loadFonts(), NO_FONT, POP_FONT, waiting

### Community 80 - "currentAccount"
Cohesion: 0.27
Nodes (16): post(), currentAccount(), AttachKind, Author, createPost(), deletePost(), isServerId(), key() (+8 more)

### Community 81 - "public.note_player_wanted"
Cohesion: 0.17
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 82 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 83 - "cacheSet"
Cohesion: 0.25
Nodes (15): persistPending(), CHECKED(), HASH(), hashOf(), restore(), restoreShared(), sb(), schedule() (+7 more)

### Community 84 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 85 - "001_init.sql"
Cohesion: 0.17
Nodes (10): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.library_backups, public.my_about(), public.set_about() (+2 more)

### Community 86 - "appGate.ts"
Cohesion: 0.19
Nodes (13): appBuildNumber(), channelName(), check(), GateState, getState(), listeners, OPEN, Saved (+5 more)

### Community 87 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 88 - "AlexFlat.tsx"
Cohesion: 0.20
Nodes (9): Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze() (+1 more)

### Community 89 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 90 - "lab-publish.js"
Cohesion: 0.18
Nodes (12): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, meta (+4 more)

### Community 91 - "blackbox.ts"
Cohesion: 0.21
Nodes (13): fmtTime(), getLog(), LogLine, logToText(), pad(), blackBoxSnapshot(), DAILY, lastSent (+5 more)

### Community 92 - "lastThumb"
Cohesion: 0.23
Nodes (14): albumPlaylistId(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf() (+6 more)

### Community 93 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 94 - "ThemeTransition.tsx"
Cohesion: 0.17
Nodes (9): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext (+1 more)

### Community 95 - "coverTint.ts"
Cohesion: 0.24
Nodes (10): thumbCandidates(), build(), CoverTint, hex(), hsl(), pick(), rgba(), subs (+2 more)

### Community 96 - "MomentsSection.tsx"
Cohesion: 0.19
Nodes (11): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, OFFICE, Slot (+3 more)

### Community 97 - "AlexScreen.tsx"
Cohesion: 0.15
Nodes (12): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid, setAlexLook(), pick() (+4 more)

### Community 98 - "skin.ts"
Cohesion: 0.18
Nodes (9): cache, DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT, material(), rgb(), SkinId (+1 more)

### Community 99 - "supabase.ts"
Cohesion: 0.23
Nodes (10): supabase, build(), Donation, fetchFunding(), Funding, Milestone, num(), opt() (+2 more)

### Community 100 - "AppleDock"
Cohesion: 0.20
Nodes (7): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), setDockCollapsed()

### Community 101 - "ref_expo_file_system"
Cohesion: 0.29
Nodes (7): copyIntoApp(), deleteAppFile(), rebaseAppFile(), fetchRange(), fs(), rangeDownload(), pickBg()

### Community 102 - "presets.ts"
Cohesion: 0.24
Nodes (8): flake(), ThemeArt(), face(), defaultTheme, AMBIENT_PRESETS, PRESET_ORDER, PRESETS, ThemePresetId

### Community 103 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 104 - "getBrowseSession"
Cohesion: 0.25
Nodes (11): getBrowseSession(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getSuggestions(), getYTLyrics(), rawShelves() (+3 more)

### Community 105 - "AppBackground.tsx"
Cohesion: 0.40
Nodes (7): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), VideoBg(), isSkin()

### Community 106 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 107 - "LiveTabScreen"
Cohesion: 0.33
Nodes (8): MomentsSection(), Bone(), Pulse(), RowBones(), LiveTabScreen(), askCode(), join(), open()

### Community 108 - "shareLink.ts"
Cohesion: 0.36
Nodes (8): findSharedPlaylist(), getPlaylist(), setPlaylistPublic(), linkForMyPlaylist(), sharedLink(), ytLink(), Page, openMore()

### Community 109 - "notifications.ts"
Cohesion: 0.27
Nodes (8): fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb(), subs, readAll()

### Community 110 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 111 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 112 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 113 - "motion.ts"
Cohesion: 0.22
Nodes (7): DUR, EASE_OUT, EASE_SHEET, popIn(), SPRING_FLICK, SPRING_SETTLE, timing

### Community 114 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 115 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 116 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 117 - "smokeTones.ts"
Cohesion: 0.32
Nodes (7): hex(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), SmokeTone, to255()

### Community 118 - "public"
Cohesion: 0.25
Nodes (4): public.handle_new_user(), public.set_username(), public.change_username(), public.user_by_username()

### Community 119 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.38
Nodes (6): getAudio(), getAudioOnce(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 120 - "lab-prune.js"
Cohesion: 0.29
Nodes (3): { createClient }, db, fs

### Community 121 - "currentAppIcon"
Cohesion: 0.29
Nodes (7): useIconNow(), applyOnLeave(), currentAppIcon(), nativeIcon(), parseWordIcon(), setAppIcon(), useNavStack()

### Community 124 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 126 - "public.reposts"
Cohesion: 0.53
Nodes (5): public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 127 - "018_comment_threads.sql"
Cohesion: 0.47
Nodes (5): comment_likes_user, post_comments_parent, post_comments_same_post, public.comment_likes, public.post_comments_same_post()

### Community 128 - "crossfade.ts"
Cohesion: 0.60
Nodes (4): apply(), audio(), listeners, setCrossfade()

### Community 129 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 131 - "UpdateNotice.tsx"
Cohesion: 0.67
Nodes (3): AFFECTED, installedNativeVersion(), UpdateNotice()

### Community 132 - "strings.ts"
Cohesion: 0.50
Nodes (3): en, LANGUAGES, vi

### Community 133 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 134 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `useTheme()` connect `useTheme` to `T.tsx`, `HomeScreen.tsx`, `useT`, `WrapScreen.tsx`, `Text`, `MyCollectionScreen.tsx`, `CollectionScreen.tsx`, `SettingsScreen.tsx`, `NowPlayingScreen.tsx`, `ref_react_native_reanimated`, `AudioModeSheet.tsx`, `SearchScreen.tsx`, `PlayerProvider.tsx`, `FrostFill`, `Flow.tsx`, `LibraryScreen.tsx`, `ArtistScreen.tsx`, `layout.ts`, `AppleDock.tsx`, `AccountDrawer.tsx`, `AlexMessage.tsx`, `Ambient.tsx`, `ActionSheet.tsx`, `ThemeProvider.tsx`, `PlayerTransition.tsx`, `HaloPlayer.tsx`, `ThemeStudioScreen.tsx`, `HomeScreen`, `QrSheet.tsx`, `types.ts`, `Reorderable.tsx`, `Glass.tsx`, `ProfileHeroCard.tsx`, `ArtistCard.tsx`, `LogScreen.tsx`, `RoomCoverPicker.tsx`, `EditProfileScreen.tsx`, `FloatingDock.tsx`, `useScreenSize`, `MuseumScreen.tsx`, `ref_react`, `AlexBubble.tsx`, `backdrop.tsx`, `UserScreen.tsx`, `PostCard.tsx`, `HomeBento.tsx`, `LogScreen`, `TicketPost.tsx`, `fonts.ts`, `ThemeTransition.tsx`, `MomentsSection.tsx`, `AlexScreen.tsx`, `AppleDock`, `AppIconScreen.tsx`, `AppBackground.tsx`, `LiveTabScreen`, `CoverCropper`, `AppIconScreen`?**
  _High betweenness centrality (0.078) - this node is a cross-community bridge._
- **Should `T.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06593406593406594 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `T.tsx`, `HomeScreen.tsx`, `useT`, `WrapScreen.tsx`, `MyCollectionScreen.tsx`, `CollectionScreen.tsx`, `SettingsScreen.tsx`, `rooms.ts`, `NowPlayingScreen.tsx`, `ref_react_native_reanimated`, `AudioModeSheet.tsx`, `SearchScreen.tsx`, `FrostFill`, `Flow.tsx`, `VinylPlayer.tsx`, `LibraryScreen.tsx`, `ArtistScreen.tsx`, `AppleDock.tsx`, `useTheme`, `AccountDrawer.tsx`, `AlexMessage.tsx`, `ActionSheet.tsx`, `kvSet`, `perfFlags.ts`, `HaloPlayer.tsx`, `ThemeStudioScreen.tsx`, `HomeScreen`, `QrSheet.tsx`, `LyricsView.tsx`, `ProfileHeroCard.tsx`, `ArtistCard.tsx`, `LogScreen.tsx`, `RoomCoverPicker.tsx`, `EditProfileScreen.tsx`, `FloatingDock.tsx`, `MuseumScreen.tsx`, `AlexBubble.tsx`, `UserScreen.tsx`, `PostCard.tsx`, `HomeBento.tsx`, `LogScreen`, `SpaceLyrics.tsx`, `TicketPost.tsx`, `AuthScreen`, `GenresStep.tsx`, `blackbox.ts`, `MomentsSection.tsx`, `AlexScreen.tsx`, `AppleDock`, `AppIconScreen.tsx`, `LiveTabScreen`, `CoverCropper`, `AppIconScreen`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06138975966562173 - nodes in this community are weakly interconnected._
- **Why does `Tap()` connect `Text` to `T.tsx`, `HomeScreen.tsx`, `useT`, `MyCollectionScreen.tsx`, `CollectionScreen.tsx`, `SettingsScreen.tsx`, `NowPlayingScreen.tsx`, `ref_react_native_reanimated`, `AudioModeSheet.tsx`, `SearchScreen.tsx`, `FrostFill`, `LibraryScreen.tsx`, `ArtistScreen.tsx`, `AppleDock.tsx`, `useTheme`, `AccountDrawer.tsx`, `AlexMessage.tsx`, `ActionSheet.tsx`, `kvSet`, `HaloPlayer.tsx`, `ThemeStudioScreen.tsx`, `HomeScreen`, `QrSheet.tsx`, `Glass.tsx`, `ProfileHeroCard.tsx`, `ArtistCard.tsx`, `LogScreen.tsx`, `RoomCoverPicker.tsx`, `EditProfileScreen.tsx`, `MuseumScreen.tsx`, `AlexBubble.tsx`, `UserScreen.tsx`, `PostCard.tsx`, `HomeBento.tsx`, `LogScreen`, `TicketPost.tsx`, `AuthScreen`, `blackbox.ts`, `MomentsSection.tsx`, `AlexScreen.tsx`, `AppleDock`, `AppIconScreen.tsx`, `LiveTabScreen`, `CoverCropper`, `AppIconScreen`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._
- **Should `useT` be split into smaller, more focused modules?**
  _Cohesion score 0.05170998632010944 - nodes in this community are weakly interconnected._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06429548563611491 - nodes in this community are weakly interconnected._