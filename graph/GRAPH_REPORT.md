# Graph Report - code  (2026-12-23)

## Corpus Check
- 323 files · ~443,060 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4163 nodes · 14791 edges · 144 communities (129 shown, 15 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 103 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- currentAccount
- Text
- T.tsx
- WrapScreen.tsx
- SmartImage
- MyCollectionScreen.tsx
- AudioModeSheet.tsx
- alex.ts
- rooms.ts
- HomeScreen.tsx
- ref_react_native_reanimated
- NowPlayingScreen.tsx
- SearchScreen.tsx
- Tap.tsx
- LibraryScreen.tsx
- LogScreen.tsx
- HaloPlayer.tsx
- useNav
- db.ts
- appIcons.ts
- ThemeProvider.tsx
- ref_react_native
- SettingsScreen.tsx
- ytmusic
- PlayerProvider.tsx
- FloatingDock.tsx
- kvSet
- 015_music_rooms.sql
- BeachPlayer.tsx
- AppleDock.tsx
- NotificationsScreen.tsx
- ThemeStudioScreen.tsx
- ArtistScreen.tsx
- SwipeBack.tsx
- VinylPlayer.tsx
- log
- types.ts
- fxEngine.ts
- ActionSheet.tsx
- Ambient.tsx
- MomentsSection.tsx
- spotifyImport.ts
- frames.ts
- Flow.tsx
- skinMode
- QrSheet.tsx
- RoomScreen.tsx
- Alex.tsx
- CollectionScreen.tsx
- downloads.ts
- public.profiles
- auth.ts
- AlexMessage.tsx
- audioPlayer.ts
- LyricsView.tsx
- AuthScreen
- perfFlags.ts
- RoomCoverPicker.tsx
- profile.ts
- ref_shopify_react_native_skia
- coverTint.ts
- soundcloudImport.ts
- ytmusic.ts
- MuseumScreen.tsx
- EffectOverlay.tsx
- ref_react
- AvatarFrame.tsx
- hapticTick
- GenreScreen.tsx
- GlassLayer.tsx
- applyMode
- skin.ts
- EqualizerPanel.tsx
- trending-sync/index.ts
- appGate.ts
- AlexBubble.tsx
- CardFrame.tsx
- TicketPost.tsx
- TabHeader.tsx
- AppleDock
- glassShadow
- SpaceLyrics.tsx
- AdminScreen.tsx
- lab-publish.js
- ProfileHeroCard.tsx
- backup.ts
- Glass.tsx
- GenresStep.tsx
- Nav.tsx
- FileCache
- lastThumb
- public.note_player_wanted
- ThemeShelf.tsx
- player-cache.mjs
- Lens.tsx
- presence.ts
- liquidEpoch.ts
- CardDeck.tsx
- useDraggable
- SettingsLook.tsx
- keptCollections.ts
- 001_init.sql
- 020_notifications.sql
- ThemeTransition.tsx
- public
- AppIconScreen
- ocean.ts
- AppIconScreen.tsx
- getBrowseSession
- coverGradient.ts
- loadFonts
- fonts.ts
- ref_fs
- zing.ts
- GlassLab.tsx
- ZyxDock
- ref_react_native_async_storage_async_storage
- android-signing.js
- walk
- leaves.ts
- android-release-tuning.js
- context
- playerStage.ts
- lab-prune.js
- FxSource
- VinylProps
- snowflakes.ts
- public.post_rows
- crossfade.ts
- buildChain
- fileFor
- build-number.js
- RoomTicket.tsx
- Props
- 007_trending.sql
- 014_donations.sql
- NativeIcons
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 350 edges
2. `useTheme()` - 305 edges
3. `Tap()` - 266 edges
4. `useT()` - 224 edges
5. `log()` - 153 edges
6. `SmartImage()` - 97 edges
7. `kvSet()` - 97 edges
8. `kvGet()` - 92 edges
9. `useNav()` - 91 edges
10. `LibraryScreen()` - 87 edges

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
- 2-file cycle: `src/theme/ThemeProvider.tsx -> src/theme/fonts.ts -> src/theme/ThemeProvider.tsx`
- 2-file cycle: `src/data/applog.ts -> src/data/blackbox.ts -> src/data/applog.ts`
- 2-file cycle: `src/components/Cover.tsx -> src/data/downloads.ts -> src/components/Cover.tsx`
- 2-file cycle: `src/components/AppleDock.tsx -> src/components/FloatingDock.tsx -> src/components/AppleDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/TabIcon.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/ZyxDock.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/glass/GlassLayer.tsx -> src/components/glass/Lens.tsx -> src/components/glass/GlassLayer.tsx`
- 3-file cycle: `src/components/ActionSheet.tsx -> src/components/PostComposer.tsx -> src/components/PostCard.tsx -> src/components/ActionSheet.tsx`

## Communities (144 total, 15 thin omitted)

### Community 0 - "currentAccount"
Cohesion: 0.05
Nodes (105): CommentsPopup(), load(), remove(), send(), styles, FollowRow, Person, PersonPopup() (+97 more)

### Community 1 - "Text"
Cohesion: 0.05
Nodes (86): ActionRow(), titleBar(), BentoTile(), ChipsRow(), InputBody(), OutputChip(), CoverCropper(), band() (+78 more)

### Community 2 - "T.tsx"
Cohesion: 0.06
Nodes (80): useActionSheet(), CreateRoomPopup(), create(), myPlaylists(), squareRadius(), HOME_TAB_ORDER, HomeBento, HomeTabTiles() (+72 more)

### Community 3 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (75): WrapData, artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf(), closeWrap() (+67 more)

### Community 5 - "SmartImage"
Cohesion: 0.04
Nodes (56): Cover(), SmartImage(), Freeze(), Pending, Suspender(), ArtSlab(), GlassInside(), NoLens() (+48 more)

### Community 6 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (46): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+38 more)

### Community 7 - "AudioModeSheet.tsx"
Cohesion: 0.06
Nodes (57): Airplay, airplay(), AudioModeHost(), DarkGlass(), MenuPop(), openAudioMode(), Piece(), PRESETS (+49 more)

### Community 8 - "alex.ts"
Cohesion: 0.03
Nodes (22): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexMood, AlexPalette (+14 more)

### Community 9 - "rooms.ts"
Cohesion: 0.06
Nodes (57): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+49 more)

### Community 10 - "HomeScreen.tsx"
Cohesion: 0.08
Nodes (51): CardDeck(), regionLabel(), cacheGet(), getTopArtists(), isSaved(), setSaved(), useDbVersion(), artistRefKey() (+43 more)

### Community 11 - "ref_react_native_reanimated"
Cohesion: 0.05
Nodes (41): clamp(), done(), CropRect, SPRING, styles, SPRING, computeSlots(), Geometry (+33 more)

### Community 12 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (53): useSheetOpen(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce() (+45 more)

### Community 13 - "SearchScreen.tsx"
Cohesion: 0.06
Nodes (52): useDockCollapse(), useRenderProbe(), EnterFrom, useRotateEnter(), SearchDiscover(), useDiscover(), SearchRail(), styles (+44 more)

### Community 14 - "Tap.tsx"
Cohesion: 0.05
Nodes (52): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+44 more)

### Community 15 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (49): PLANE_D, TOON_GAP, ProfileTab, openMyQr(), scanQr(), sheet(), dismissPublicSwitchNotice(), publicSwitchNotice() (+41 more)

### Community 16 - "LogScreen.tsx"
Cohesion: 0.07
Nodes (50): DayMeta, dayOf(), fmtTime(), getDayLines(), KEEP_DAYS, listLogDays(), LogLine, LogTag (+42 more)

### Community 17 - "HaloPlayer.tsx"
Cohesion: 0.06
Nodes (50): usePlayerActive(), Slider(), audio(), useProgress(), onVolume(), Backdrop, css(), EASY (+42 more)

### Community 18 - "useNav"
Cohesion: 0.08
Nodes (50): AvatarFrame(), useContentInsets(), GlassFill(), rimShadow(), PopPressFill(), popShadowOffset(), pressLook(), EDGE (+42 more)

### Community 19 - "db.ts"
Cohesion: 0.07
Nodes (55): alexReact(), addToPlaylist(), ContextKind, createPlaylist(), DB, dbVersion(), getArtistListening(), getHoursThisMonth() (+47 more)

### Community 21 - "ThemeProvider.tsx"
Cohesion: 0.08
Nodes (46): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+38 more)

### Community 22 - "ref_react_native"
Cohesion: 0.08
Nodes (43): AboutStep(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles, Band (+35 more)

### Community 23 - "SettingsScreen.tsx"
Cohesion: 0.08
Nodes (38): Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), Seg(), styles, Toggle() (+30 more)

### Community 24 - "ytmusic"
Cohesion: 0.07
Nodes (43): play(), Discover, Item, loadTaste(), styles, Tab, TABS, RAIL_W (+35 more)

### Community 25 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (40): bigThumb(), bgStats, PlayContext, localUri(), makeT(), artistKey(), GENRE_QUERY, genreCache (+32 more)

### Community 26 - "FloatingDock.tsx"
Cohesion: 0.08
Nodes (36): DropPreview(), DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles, withAlpha() (+28 more)

### Community 27 - "kvSet"
Cohesion: 0.08
Nodes (40): hits, noteJank(), comment(), openPost(), syncSession(), picked, kvGet(), kvSet() (+32 more)

### Community 28 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 29 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (36): CloseZone(), usePlayerTransition(), QueueSheet, BeachScene, buildBeach(), band(), foamShape(), swellShape() (+28 more)

### Community 30 - "AppleDock.tsx"
Cohesion: 0.08
Nodes (37): AM, amBottom(), amEndPadding(), Cell(), lastRef, LENS, SNAP, SQUISH (+29 more)

### Community 31 - "NotificationsScreen.tsx"
Cohesion: 0.09
Nodes (36): openAccountDrawer(), AlexBubble(), Count(), LibraryCornerPill(), BORDER_COLORS, StreakAvatar(), styles, CLUSTER_H (+28 more)

### Community 32 - "ThemeStudioScreen.tsx"
Cohesion: 0.07
Nodes (30): copyIntoApp(), deleteAppFile(), rebaseAppFile(), DEFAULT_CHOICES, LookChoice, styles, NEON_COLORS, rgbHex() (+22 more)

### Community 33 - "ArtistScreen.tsx"
Cohesion: 0.10
Nodes (31): FadeBottom(), MaskedView, ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles (+23 more)

### Community 34 - "SwipeBack.tsx"
Cohesion: 0.08
Nodes (34): beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M, marks (+26 more)

### Community 35 - "VinylPlayer.tsx"
Cohesion: 0.10
Nodes (39): markRender(), useScreenSize(), useVinylFlags(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver (+31 more)

### Community 36 - "log"
Cohesion: 0.11
Nodes (37): open(), AppUpdater(), musicBusy(), stopMusic(), AFFECTED, installedNativeVersion(), UpdateNotice(), activeAt (+29 more)

### Community 37 - "types.ts"
Cohesion: 0.08
Nodes (36): GlassMaterial, LensMaterial, flake(), ThemeArt(), face(), AccentId, defaultTheme, PopSettings (+28 more)

### Community 38 - "fxEngine.ts"
Cohesion: 0.05
Nodes (34): Api, Buf, chainKey(), Ctx, eq, EQ_Q, EQ_READY, EqNode (+26 more)

### Community 39 - "ActionSheet.tsx"
Cohesion: 0.07
Nodes (26): ActionSheetProvider(), goArtist(), renderBody(), songActions(), Colors, Content, Ctx, CustomBody (+18 more)

### Community 40 - "Ambient.tsx"
Cohesion: 0.13
Nodes (35): AmbientEffect(), AURORA_BANDS, AuroraRibbons(), bakeSheet(), clockBase, CoffeeBeans(), getStarSprites(), Layer() (+27 more)

### Community 41 - "MomentsSection.tsx"
Cohesion: 0.09
Nodes (35): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+27 more)

### Community 42 - "spotifyImport.ts"
Cohesion: 0.09
Nodes (36): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+28 more)

### Community 43 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 44 - "Flow.tsx"
Cohesion: 0.10
Nodes (32): AlexPixel, choose(), fold(), styles, About, AGE_GROUPS, AgeGroup, getAbout() (+24 more)

### Community 45 - "skinMode"
Cohesion: 0.09
Nodes (28): FALLBACK, ICONS, Id, LiveGlyph(), HomeTabId, TabIcon(), EASE, HomeSwitcher() (+20 more)

### Community 46 - "QrSheet.tsx"
Cohesion: 0.07
Nodes (26): Cam, cam(), QrScannerHost(), Scanner(), add(), btn(), styles, subs (+18 more)

### Community 47 - "RoomScreen.tsx"
Cohesion: 0.08
Nodes (26): HallPanel(), styles, tick(), Zone(), set(), cache, cleanTitle(), fetchLyrics() (+18 more)

### Community 48 - "Alex.tsx"
Cohesion: 0.10
Nodes (24): AlexChoice(), AlexLive(), EYES_FX, HOLD, Alex2D, EYES, Face, faceOf() (+16 more)

### Community 49 - "CollectionScreen.tsx"
Cohesion: 0.09
Nodes (31): DOT_RED(), DotMark(), StretchyBg(), styles, useStretchScroll(), changed(), deletePlaylist(), removeFromPlaylist() (+23 more)

### Community 50 - "downloads.ts"
Cohesion: 0.12
Nodes (34): getDownloadedTracks(), getDownloads(), setDownload(), backfillCovers(), Batch, batches, busy, cancelBatch() (+26 more)

### Community 51 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 52 - "auth.ts"
Cohesion: 0.14
Nodes (31): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+23 more)

### Community 53 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (31): Alex(), AlexButton(), AlexMessageHost(), dismiss(), end(), play(), close(), emit() (+23 more)

### Community 54 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (24): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+16 more)

### Community 55 - "LyricsView.tsx"
Cohesion: 0.10
Nodes (31): HeavyContext, LIGHT_OPEN, useHeavyReady(), buildRows(), currentIndex(), DIM, inkA(), InkCtx (+23 more)

### Community 56 - "AuthScreen"
Cohesion: 0.16
Nodes (30): AuthGate(), Stage, AuthScreen(), changePassword(), create(), errText(), field(), forgot() (+22 more)

### Community 57 - "perfFlags.ts"
Cohesion: 0.10
Nodes (26): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+18 more)

### Community 58 - "RoomCoverPicker.tsx"
Cohesion: 0.11
Nodes (22): popupFill(), albumItems(), CARD_IN, Item, pickRoomFile(), pickRoomPhoto(), playlistItems(), RoomCoverPicker() (+14 more)

### Community 59 - "profile.ts"
Cohesion: 0.15
Nodes (24): CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile(), ImageSlot, key(), measureCoverTone() (+16 more)

### Community 60 - "ref_shopify_react_native_skia"
Cohesion: 0.15
Nodes (20): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+12 more)

### Community 61 - "coverTint.ts"
Cohesion: 0.12
Nodes (23): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+15 more)

### Community 62 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 63 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 64 - "MuseumScreen.tsx"
Cohesion: 0.14
Nodes (23): getListeningStreak(), getMuseumMonth(), setPlaylistCover(), deleteAppFile(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait() (+15 more)

### Community 65 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 66 - "ref_react"
Cohesion: 0.16
Nodes (12): BackdropBlur(), BlurTargetCtx, InsideBlurTargetCtx, Props, HazeFill(), SkinFill(), SkinKind, Foot() (+4 more)

### Community 67 - "AvatarFrame.tsx"
Cohesion: 0.15
Nodes (21): AvatarFrameDrawn(), Butterfly(), FrameFx(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal(), place() (+13 more)

### Community 68 - "hapticTick"
Cohesion: 0.14
Nodes (19): release(), H, h(), hapticSnap(), hapticTick(), set(), haptic(), Star() (+11 more)

### Community 69 - "GenreScreen.tsx"
Cohesion: 0.16
Nodes (17): prefetchThumbs(), checkNetwork(), isOnline(), listeners, PROBES, schedule(), set(), cachedGenre() (+9 more)

### Community 70 - "GlassLayer.tsx"
Cohesion: 0.14
Nodes (16): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+8 more)

### Community 71 - "applyMode"
Cohesion: 0.30
Nodes (21): applyMode(), catchUp(), crossfadeSource(), dropSource(), engineOn(), engineSetMode(), engineSetSpeed(), expected() (+13 more)

### Community 72 - "skin.ts"
Cohesion: 0.13
Nodes (16): cache, cartoon(), DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT, haze(), material() (+8 more)

### Community 73 - "EqualizerPanel.tsx"
Cohesion: 0.17
Nodes (18): BandZone(), set(), EqualizerPanel(), hz(), styles, tick(), EQ_FREQS, EQ_MAX (+10 more)

### Community 74 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 75 - "appGate.ts"
Cohesion: 0.19
Nodes (16): supabase, AppGateLock(), styles, appBuildNumber(), channelName(), check(), GateState, getState() (+8 more)

### Community 76 - "AlexBubble.tsx"
Cohesion: 0.16
Nodes (15): BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin(), Zzz() (+7 more)

### Community 77 - "CardFrame.tsx"
Cohesion: 0.19
Nodes (16): FrameSwings(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+8 more)

### Community 78 - "TicketPost.tsx"
Cohesion: 0.15
Nodes (15): ActionBox(), Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg() (+7 more)

### Community 79 - "TabHeader.tsx"
Cohesion: 0.14
Nodes (13): circle, HEADER_GAP, HEADER_H, HEADER_SIDE, MaskedView, ScrollEdge(), StatusVeil(), styles (+5 more)

### Community 80 - "AppleDock"
Cohesion: 0.14
Nodes (12): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), DOCK_SPRING, dockCollapse (+4 more)

### Community 81 - "glassShadow"
Cohesion: 0.16
Nodes (14): glassShadow(), solidShadow(), clamp(), dockRect(), edgeVertical(), miniSize(), resolveMini(), fit() (+6 more)

### Community 82 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 83 - "AdminScreen.tsx"
Cohesion: 0.19
Nodes (16): useSession(), AdminDeviceScreen(), ask(), view(), AdminScreen(), ago(), Device, DOT (+8 more)

### Community 84 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 85 - "ProfileHeroCard.tsx"
Cohesion: 0.16
Nodes (14): CookieAvatar(), cookiePath(), Icon, MaskView, ProfileHeroCard(), ProfileRound, ProfileStat, styles (+6 more)

### Community 86 - "backup.ts"
Cohesion: 0.26
Nodes (16): CHECKED(), HASH(), hashOf(), MARK(), markNow(), quietFor(), restore(), restoreShared() (+8 more)

### Community 87 - "Glass.tsx"
Cohesion: 0.13
Nodes (14): AG, AppleGlass(), EDGE, GlassInsideCtx, GlassNowCtx, LG, LGModule, MaskedView (+6 more)

### Community 88 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 89 - "Nav.tsx"
Cohesion: 0.12
Nodes (13): FollowerStack(), styles, FollowerPeek, ArtistPage, CollectionPage, GenrePage, NavContext, NavValue (+5 more)

### Community 90 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 91 - "lastThumb"
Cohesion: 0.21
Nodes (15): albumPlaylistId(), allButOne(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard() (+7 more)

### Community 92 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 94 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 95 - "Lens.tsx"
Cohesion: 0.19
Nodes (12): useGlassLayer(), getEffect(), Lens(), lensAvailable(), PEAK, GLASS_MATERIALS, GLASS_TYPES, LENS (+4 more)

### Community 96 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 97 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 98 - "CardDeck.tsx"
Cohesion: 0.20
Nodes (10): Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), Props, SPRING (+2 more)

### Community 99 - "useDraggable"
Cohesion: 0.23
Nodes (11): targetPosition(), anchorKey(), isOver(), targetKey(), useDraggable(), afterMerge(), cancel(), finish() (+3 more)

### Community 100 - "SettingsLook.tsx"
Cohesion: 0.27
Nodes (13): DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview(), styles, ThemePreview() (+5 more)

### Community 101 - "keptCollections.ts"
Cohesion: 0.24
Nodes (13): isDownloaded(), fillKept(), getKept(), ids, keep(), KeptCollection, keptHasDownloads(), KeptKind (+5 more)

### Community 102 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 103 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 104 - "ThemeTransition.tsx"
Cohesion: 0.17
Nodes (9): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext (+1 more)

### Community 105 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 106 - "AppIconScreen"
Cohesion: 0.27
Nodes (12): appIconPending(), applyOnLeave(), currentAppIcon(), nativeIcon(), setAppIcon(), wordIconId(), AppIconScreen(), iconTile() (+4 more)

### Community 107 - "ocean.ts"
Cohesion: 0.18
Nodes (11): StarrySky(), SvgScene(), ThemeScene(), Canvas, Color, FISH_BODY, FISH_COLORS, FISH_FIN (+3 more)

### Community 108 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 109 - "getBrowseSession"
Cohesion: 0.25
Nodes (11): getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getYTLyrics(), rawShelves() (+3 more)

### Community 110 - "coverGradient.ts"
Cohesion: 0.35
Nodes (9): accentOf(), cache, coverGradient(), css(), fromHsl(), gradientOf(), palette(), Rgb (+1 more)

### Community 112 - "fonts.ts"
Cohesion: 0.20
Nodes (8): DISPLAY_FONT, epochSubs, fontEpoch, fontsLoaded(), HAND_FONT, NO_FONT, POP_FONT, waiting

### Community 113 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 114 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 115 - "GlassLab.tsx"
Cohesion: 0.33
Nodes (9): liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest() (+1 more)

### Community 116 - "ZyxDock"
Cohesion: 0.24
Nodes (7): DockTab(), ZyxDock(), goSearch(), onBubblePress(), openPlayer(), squish(), solidChrome()

### Community 117 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 118 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 119 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 120 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 121 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 122 - "context"
Cohesion: 0.25
Nodes (5): applyEq(), bufferSource(), buildEq(), context(), lib()

### Community 123 - "playerStage.ts"
Cohesion: 0.32
Nodes (6): listeners, Stage, stage, subscribe(), useAmbientOff(), usePlayerUp()

### Community 124 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 127 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 128 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 129 - "crossfade.ts"
Cohesion: 0.47
Nodes (5): apply(), audio(), listeners, setCrossfade(), useCrossfade()

### Community 130 - "buildChain"
Cohesion: 0.40
Nodes (3): buildChain(), impulse(), makeImpulse()

### Community 131 - "fileFor"
Cohesion: 0.50
Nodes (5): cacheDir(), fileFor(), fs(), fxPrefetch(), safeName()

### Community 132 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 135 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 136 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **15 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `currentAccount`, `T.tsx`, `SmartImage`, `MyCollectionScreen.tsx`, `AudioModeSheet.tsx`, `alex.ts`, `rooms.ts`, `HomeScreen.tsx`, `ref_react_native_reanimated`, `NowPlayingScreen.tsx`, `SearchScreen.tsx`, `Tap.tsx`, `LibraryScreen.tsx`, `LogScreen.tsx`, `HaloPlayer.tsx`, `useNav`, `ref_react_native`, `SettingsScreen.tsx`, `ytmusic`, `FloatingDock.tsx`, `BeachPlayer.tsx`, `AppleDock.tsx`, `NotificationsScreen.tsx`, `ThemeStudioScreen.tsx`, `ArtistScreen.tsx`, `VinylPlayer.tsx`, `ActionSheet.tsx`, `MomentsSection.tsx`, `Flow.tsx`, `skinMode`, `QrSheet.tsx`, `RoomScreen.tsx`, `CollectionScreen.tsx`, `auth.ts`, `AlexMessage.tsx`, `LyricsView.tsx`, `AuthScreen`, `perfFlags.ts`, `RoomCoverPicker.tsx`, `MuseumScreen.tsx`, `hapticTick`, `GenreScreen.tsx`, `EqualizerPanel.tsx`, `appGate.ts`, `AlexBubble.tsx`, `TicketPost.tsx`, `TabHeader.tsx`, `AppleDock`, `SpaceLyrics.tsx`, `AdminScreen.tsx`, `ProfileHeroCard.tsx`, `GenresStep.tsx`, `Nav.tsx`, `ThemeShelf.tsx`, `CardDeck.tsx`, `SettingsLook.tsx`, `AppIconScreen`, `AppIconScreen.tsx`, `GlassLab.tsx`, `ZyxDock`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Should `currentAccount` be split into smaller, more focused modules?**
  _Cohesion score 0.04782549790001355 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `Text` to `currentAccount`, `T.tsx`, `WrapScreen.tsx`, `SmartImage`, `MyCollectionScreen.tsx`, `AudioModeSheet.tsx`, `alex.ts`, `HomeScreen.tsx`, `ref_react_native_reanimated`, `NowPlayingScreen.tsx`, `SearchScreen.tsx`, `Tap.tsx`, `LibraryScreen.tsx`, `LogScreen.tsx`, `HaloPlayer.tsx`, `useNav`, `ThemeProvider.tsx`, `ref_react_native`, `SettingsScreen.tsx`, `ytmusic`, `PlayerProvider.tsx`, `FloatingDock.tsx`, `AppleDock.tsx`, `NotificationsScreen.tsx`, `ThemeStudioScreen.tsx`, `ArtistScreen.tsx`, `SwipeBack.tsx`, `ActionSheet.tsx`, `Ambient.tsx`, `MomentsSection.tsx`, `Flow.tsx`, `skinMode`, `QrSheet.tsx`, `RoomScreen.tsx`, `CollectionScreen.tsx`, `AlexMessage.tsx`, `AuthScreen`, `RoomCoverPicker.tsx`, `ref_shopify_react_native_skia`, `MuseumScreen.tsx`, `ref_react`, `GenreScreen.tsx`, `appGate.ts`, `AlexBubble.tsx`, `TicketPost.tsx`, `TabHeader.tsx`, `AppleDock`, `glassShadow`, `AdminScreen.tsx`, `ProfileHeroCard.tsx`, `Glass.tsx`, `ThemeShelf.tsx`, `CardDeck.tsx`, `useDraggable`, `SettingsLook.tsx`, `ThemeTransition.tsx`, `AppIconScreen`, `ocean.ts`, `AppIconScreen.tsx`, `fonts.ts`, `ZyxDock`, `RoomTicket.tsx`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.052805280528052806 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `T.tsx`, `WrapScreen.tsx`, `rooms.ts`, `HomeScreen.tsx`, `NowPlayingScreen.tsx`, `SearchScreen.tsx`, `LibraryScreen.tsx`, `LogScreen.tsx`, `useNav`, `db.ts`, `appIcons.ts`, `ThemeProvider.tsx`, `ref_react_native`, `SettingsScreen.tsx`, `ytmusic`, `PlayerProvider.tsx`, `FloatingDock.tsx`, `kvSet`, `NotificationsScreen.tsx`, `SwipeBack.tsx`, `VinylPlayer.tsx`, `fxEngine.ts`, `ActionSheet.tsx`, `MomentsSection.tsx`, `spotifyImport.ts`, `QrSheet.tsx`, `downloads.ts`, `auth.ts`, `AlexMessage.tsx`, `perfFlags.ts`, `coverTint.ts`, `soundcloudImport.ts`, `ytmusic.ts`, `GenreScreen.tsx`, `GlassLayer.tsx`, `applyMode`, `appGate.ts`, `AlexBubble.tsx`, `backup.ts`, `Glass.tsx`, `GenresStep.tsx`, `Nav.tsx`, `FileCache`, `lastThumb`, `liquidEpoch.ts`, `useDraggable`, `keptCollections.ts`, `AppIconScreen`, `getBrowseSession`, `coverGradient.ts`, `loadFonts`, `fonts.ts`, `zing.ts`, `ref_react_native_async_storage_async_storage`?**
  _High betweenness centrality (0.048) - this node is a cross-community bridge._
- **Should `T.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.057647801388596674 - nodes in this community are weakly interconnected._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.07292707292707293 - nodes in this community are weakly interconnected._