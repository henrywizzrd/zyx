# Graph Report - code  (2026-12-19)

## Corpus Check
- 307 files · ~399,488 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 3810 nodes · 13569 edges · 155 communities (138 shown, 17 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 86 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- HomeScreen.tsx
- WrapScreen.tsx
- ref_react
- db.ts
- MyCollectionScreen.tsx
- PlayerProvider.tsx
- appIcons.ts
- community.ts
- AudioModeSheet.tsx
- alex.ts
- ThemeStudioScreen.tsx
- LoopPost.tsx
- applog.ts
- useTheme
- auth.ts
- NowPlayingScreen.tsx
- Text
- VinylPlayer.tsx
- CollectionScreen.tsx
- LibraryScreen.tsx
- ActionSheet.tsx
- ytmusic.ts
- ref_react_native_reanimated
- log
- LogScreen.tsx
- 015_music_rooms.sql
- SmartImage
- JankMonitor.tsx
- SearchScreen.tsx
- frames.ts
- SettingsScreen.tsx
- AccountDrawer.tsx
- Flow.tsx
- Nav.tsx
- AppleDock.tsx
- HaloPlayer.tsx
- spotifyImport.ts
- ThemeProvider.tsx
- Ambient.tsx
- AlexMessage.tsx
- FrostFill
- audioPlayer.ts
- EffectOverlay.tsx
- downloads.ts
- EditProfileScreen.tsx
- Reorderable.tsx
- currentAccount
- fxEngine.ts
- public.profiles
- CreateRoomScreen.tsx
- LyricsView.tsx
- MuseumScreen.tsx
- ProfileHeroCard.tsx
- LibraryScreen
- RoomsPanel.tsx
- soundcloudImport.ts
- types.ts
- deviceReport.ts
- hapticTick
- backdrop.tsx
- InsideStep.tsx
- SupportScreen.tsx
- lyrics.ts
- layout.ts
- QueueSheet.tsx
- useDraggable.ts
- ReactButton.tsx
- RoomScreen.tsx
- appGate.ts
- TicketPost.tsx
- FileCache
- AvatarFrame.tsx
- PlayerTransition.tsx
- GlassLayer.tsx
- HomeBento.tsx
- MomentsSection.tsx
- SpaceLyrics.tsx
- trending-sync/index.ts
- kvSet
- FloatingDock.tsx
- kvGet
- Alex.tsx
- AlexBubble.tsx
- RoomPopups.tsx
- pop.ts
- public.note_player_wanted
- CreateRoomScreen
- Lens.tsx
- backup.ts
- 001_init.sql
- GenreScreen.tsx
- MiniPlayer.tsx
- presence.ts
- lab-publish.js
- ref_expo_file_system
- Glass.tsx
- player-cache.mjs
- country.ts
- liquidEpoch.ts
- AlexScreen.tsx
- 020_notifications.sql
- audio
- coverTint.ts
- LiveTabScreen.tsx
- presets.ts
- crossfade.ts
- SwipeBack.tsx
- ThemeTransition.tsx
- AlexFlat.tsx
- CoverCropper.tsx
- applyMode
- coverGradient.ts
- AccountDrawer
- GlassLab.tsx
- AppIconScreen.tsx
- ref_fs
- ZyxDock
- ocean.ts
- AppBackground.tsx
- android-signing.js
- walk
- loadFonts
- android-release-tuning.js
- alexEyes.ts
- AppIconScreen
- i18n/index.ts
- snowflakes.ts
- smokeTones.ts
- public
- fxPrefetch
- lab-prune.js
- FxSource
- VinylProps
- scenes.ts
- Ctx
- a11y.ts
- public.reposts
- 018_comment_threads.sql
- Bridge
- build-number.js
- Props
- UpdateNotice.tsx
- Props
- 007_trending.sql
- 014_donations.sql
- setAppIcon
- NativeIcons
- polyfills.ts
- 010_app_gate.sql
- public.set_room_cover

## God Nodes (most connected - your core abstractions)
1. `Text()` - 330 edges
2. `useTheme()` - 295 edges
3. `Tap()` - 249 edges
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

## Communities (155 total, 17 thin omitted)

### Community 0 - "HomeScreen.tsx"
Cohesion: 0.05
Nodes (81): play(), DeckItem, Discover, loadTaste(), styles, Tab, TABS, useDiscover() (+73 more)

### Community 1 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (83): Star(), styles, WrapPill(), open(), WrapData, artistCode(), Avatar(), Bars() (+75 more)

### Community 2 - "ref_react"
Cohesion: 0.05
Nodes (48): BackdropBlur(), cache, styles, styles, BlurTargetCtx, InsideBlurTargetCtx, Props, SPRING (+40 more)

### Community 4 - "db.ts"
Cohesion: 0.05
Nodes (69): myTracks(), albumItems(), CARD_IN, Item, playlistItems(), songItems(), Step, styles (+61 more)

### Community 5 - "MyCollectionScreen.tsx"
Cohesion: 0.07
Nodes (45): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+37 more)

### Community 6 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (54): bigThumb(), Item, alexReact(), getTaste(), ListenStats, PlayContext, RecentItem, setLastPlaySecs() (+46 more)

### Community 8 - "community.ts"
Cohesion: 0.08
Nodes (52): Person, styles, load(), send(), feedKey(), rankPage(), score(), useFeed() (+44 more)

### Community 9 - "AudioModeSheet.tsx"
Cohesion: 0.09
Nodes (48): useActionSheet(), Airplay, airplay(), AudioModeHost(), DarkGlass(), openAudioMode(), OutputChip(), Piece() (+40 more)

### Community 10 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 11 - "ThemeStudioScreen.tsx"
Cohesion: 0.10
Nodes (43): useContentInsets(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), Seg(), styles (+35 more)

### Community 12 - "LoopPost.tsx"
Cohesion: 0.08
Nodes (44): CommentsPopup(), load(), remove(), send(), styles, InlineHandle, BoldIcon(), BURST_IN (+36 more)

### Community 13 - "applog.ts"
Cohesion: 0.09
Nodes (48): activeAt, blackBox(), chunkKey(), clearLog(), crumbs, dayOf(), flushLog(), fmtTime() (+40 more)

### Community 14 - "useTheme"
Cohesion: 0.08
Nodes (39): AlexButton(), Cell(), AppleDockLand(), squish(), FollowRow, PersonPopup(), HomeBento, HomeSwitcher() (+31 more)

### Community 15 - "auth.ts"
Cohesion: 0.10
Nodes (47): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+39 more)

### Community 16 - "NowPlayingScreen.tsx"
Cohesion: 0.08
Nodes (42): useSheetOpen(), useBounce(), useSoundSheet(), cache, render(), VectorIcon(), VectorOp, usePal() (+34 more)

### Community 17 - "Text"
Cohesion: 0.09
Nodes (38): ActionRow(), titleBar(), BentoTile(), ChipsRow(), InputBody(), InlineComments(), like(), row() (+30 more)

### Community 18 - "VinylPlayer.tsx"
Cohesion: 0.10
Nodes (42): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), CloseZone(), useVinylFlags() (+34 more)

### Community 19 - "CollectionScreen.tsx"
Cohesion: 0.07
Nodes (40): useDockCollapse(), FadeBottom(), MaskedView, DotMark(), openComposer(), Stagger(), setPlaylistCover(), setPlaylistPublic() (+32 more)

### Community 20 - "LibraryScreen.tsx"
Cohesion: 0.09
Nodes (42): sheet(), CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile(), ImageSlot, key() (+34 more)

### Community 21 - "ActionSheet.tsx"
Cohesion: 0.06
Nodes (34): ActionSheetProvider(), goArtist(), renderBody(), Colors, Content, CustomBody, ExtraAction, Header (+26 more)

### Community 22 - "ytmusic.ts"
Cohesion: 0.09
Nodes (41): albumPlaylistId(), artistsOf(), AudioInfo, CARD_KINDS, CardKind, CLIENTS, collect(), Collection (+33 more)

### Community 23 - "ref_react_native_reanimated"
Cohesion: 0.10
Nodes (34): AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles (+26 more)

### Community 24 - "log"
Cohesion: 0.12
Nodes (42): myPosition(), RoomSync(), Sync(), log(), setLogContext(), Active, activeSubs, createRoom() (+34 more)

### Community 25 - "LogScreen.tsx"
Cohesion: 0.07
Nodes (36): KEEP_DAYS, LogTag, isStableBuild(), BenchState, clearBench(), lostFrames, runBench(), sleep() (+28 more)

### Community 26 - "015_music_rooms.sql"
Cohesion: 0.12
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 27 - "SmartImage"
Cohesion: 0.12
Nodes (31): SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, MEDIA_W (+23 more)

### Community 28 - "JankMonitor.tsx"
Cohesion: 0.08
Nodes (33): AppleDock(), armHold(), begin(), release(), squish(), startLensUI(), BaseCell(), DOCK_SPRING (+25 more)

### Community 29 - "SearchScreen.tsx"
Cohesion: 0.08
Nodes (35): CookieAvatar(), cookiePath(), GenreGroup, SearchKind, SearchResults, Suggestions, SuggestItem, Fn (+27 more)

### Community 30 - "frames.ts"
Cohesion: 0.05
Nodes (15): LayeredFrame, WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_FX, FRAME_IDS, FRAME_SWINGS (+7 more)

### Community 31 - "SettingsScreen.tsx"
Cohesion: 0.11
Nodes (32): GlassScroll(), solidShadow(), EnterFrom, useRotateEnter(), DockPreview(), IconPreview(), lookSkin(), LookTiles() (+24 more)

### Community 32 - "AccountDrawer.tsx"
Cohesion: 0.07
Nodes (32): DOT_WELL_DARK, Icon, openAccountDrawer(), Shimmer(), styles, subs, SUPPORT, CLUSTER_H (+24 more)

### Community 33 - "Flow.tsx"
Cohesion: 0.14
Nodes (35): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+27 more)

### Community 34 - "Nav.tsx"
Cohesion: 0.06
Nodes (26): Cam, cam(), QrScannerHost(), styles, subs, useOpen(), QrSheetHost(), setQrScanner() (+18 more)

### Community 35 - "AppleDock.tsx"
Cohesion: 0.08
Nodes (33): AM, amBottom(), amEndPadding(), lastRef, LENS, SNAP, SQUISH, styles (+25 more)

### Community 36 - "HaloPlayer.tsx"
Cohesion: 0.08
Nodes (29): Slider(), set(), useSongMenu(), useProgress(), ACircle, APath, DotGrid(), fmt() (+21 more)

### Community 37 - "spotifyImport.ts"
Cohesion: 0.09
Nodes (35): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+27 more)

### Community 38 - "ThemeProvider.tsx"
Cohesion: 0.10
Nodes (32): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), isAccentId(), deviceTrendingRegion() (+24 more)

### Community 39 - "Ambient.tsx"
Cohesion: 0.15
Nodes (34): useScreenSize(), AmbientEffect(), AURORA_BANDS, AuroraRibbons(), bakeSheet(), clockBase, CoffeeBeans(), getStarSprites() (+26 more)

### Community 40 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (32): AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit(), Kind (+24 more)

### Community 41 - "FrostFill"
Cohesion: 0.11
Nodes (32): GlassFill(), glassShadow(), rimShadow(), FrostFill(), LibraryCornerPill(), SegmentSwitch(), OfflineBanner(), SearchFocus() (+24 more)

### Community 42 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (24): applyVolume(), askNotifyOnce(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys (+16 more)

### Community 43 - "EffectOverlay.tsx"
Cohesion: 0.12
Nodes (28): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+20 more)

### Community 44 - "downloads.ts"
Cohesion: 0.13
Nodes (32): songActions(), getDownloadedTracks(), getDownloads(), setDownload(), backfillCovers(), Batch, batches, busy (+24 more)

### Community 45 - "EditProfileScreen.tsx"
Cohesion: 0.14
Nodes (28): Alex(), AvatarFrame(), CenterItem, CenterMenu(), styles, Count(), DOT_RED(), ProfileHeroCard() (+20 more)

### Community 46 - "Reorderable.tsx"
Cohesion: 0.09
Nodes (24): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+16 more)

### Community 47 - "currentAccount"
Cohesion: 0.14
Nodes (28): PlaylistRows(), ComposerHost(), composerListeners, entryToAttach(), PostComposer(), post(), styles, trackToAttach() (+20 more)

### Community 48 - "fxEngine.ts"
Cohesion: 0.07
Nodes (25): bgStats, Api, Buf, buildChain(), chainKey(), Ctx, fileOrder, filePending (+17 more)

### Community 49 - "public.profiles"
Cohesion: 0.16
Nodes (25): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+17 more)

### Community 50 - "CreateRoomScreen.tsx"
Cohesion: 0.14
Nodes (21): CreateRoomPopup(), create(), label(), myPlaylists(), squareRadius(), AVATAR_COLORS, canCopy(), CloseIcon() (+13 more)

### Community 51 - "LyricsView.tsx"
Cohesion: 0.12
Nodes (28): markRender(), useRenderProbe(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState (+20 more)

### Community 52 - "MuseumScreen.tsx"
Cohesion: 0.12
Nodes (25): CardDeck(), Deck(), goTo(), settle(), DeckCard(), mod(), holdPortrait(), pickSquareImage() (+17 more)

### Community 53 - "ProfileHeroCard.tsx"
Cohesion: 0.13
Nodes (22): Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh(), Inside() (+14 more)

### Community 54 - "LibraryScreen"
Cohesion: 0.09
Nodes (18): FollowerStack(), openMyQr(), scanQr(), dismissPublicSwitchNotice(), publicSwitchNotice(), folderColor(), LAND_LEFT(), LibraryScreen() (+10 more)

### Community 55 - "RoomsPanel.tsx"
Cohesion: 0.12
Nodes (20): Avatar(), colorFor(), fmtCount(), HostChip(), follow(), LiveArt(), LiveBadge(), liveFor() (+12 more)

### Community 56 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 57 - "types.ts"
Cohesion: 0.11
Nodes (24): GlassMaterial, LensMaterial, ACCENT_IDS, AccentId, ACCENTS, Shade, PopSettings, ThemeContextValue (+16 more)

### Community 58 - "deviceReport.ts"
Cohesion: 0.16
Nodes (19): DayMeta, scrubLog(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), DayHealth, installDeviceReport() (+11 more)

### Community 59 - "hapticTick"
Cohesion: 0.12
Nodes (20): H, h(), hapticPress(), hapticSnap(), hapticTick(), haptic(), onHold(), GENRES (+12 more)

### Community 60 - "backdrop.tsx"
Cohesion: 0.14
Nodes (20): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+12 more)

### Community 61 - "InsideStep.tsx"
Cohesion: 0.11
Nodes (20): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+12 more)

### Community 62 - "SupportScreen.tsx"
Cohesion: 0.14
Nodes (18): build(), Donation, fetchFunding(), Funding, Milestone, num(), opt(), readFundingCache() (+10 more)

### Community 63 - "lyrics.ts"
Cohesion: 0.15
Nodes (19): crumb(), cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine (+11 more)

### Community 64 - "layout.ts"
Cohesion: 0.15
Nodes (19): DropPreview(), clamp(), computeLayout(), dockRect(), dockSize(), edgeVertical(), FULL_LENGTH, MiniRect (+11 more)

### Community 65 - "QueueSheet.tsx"
Cohesion: 0.10
Nodes (11): Cover(), DetentSlider(), follow(), nearest(), SPRING, MaskedView, QueueSheet(), row() (+3 more)

### Community 66 - "useDraggable.ts"
Cohesion: 0.14
Nodes (19): DOCK_GAP, DOCK_PADDING, dockCell(), targetPosition(), anchorKey(), DOCK_RESIZE, isOver(), LiveAnchor (+11 more)

### Community 67 - "ReactButton.tsx"
Cohesion: 0.17
Nodes (18): PopButton(), Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu() (+10 more)

### Community 68 - "RoomScreen.tsx"
Cohesion: 0.12
Nodes (18): PeoplePopup(), toggle(), hostControl(), RoomPlaylist, playClock, CoverRing(), fmtTime(), LiveDot() (+10 more)

### Community 69 - "appGate.ts"
Cohesion: 0.17
Nodes (18): supabase, AppGateLock(), styles, appBuildNumber(), channelName(), check(), GateState, getState() (+10 more)

### Community 70 - "TicketPost.tsx"
Cohesion: 0.13
Nodes (15): outline(), RoomTicket(), Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece() (+7 more)

### Community 71 - "FileCache"
Cohesion: 0.16
Nodes (9): cacheLog(), FileCache, ICache, getAudio(), getAudioOnce(), getSession(), warmSessionIfReady(), whyUnplayable() (+1 more)

### Community 72 - "AvatarFrame.tsx"
Cohesion: 0.19
Nodes (19): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+11 more)

### Community 73 - "PlayerTransition.tsx"
Cohesion: 0.12
Nodes (16): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), CloseCfg, Ctx, playerShotHide (+8 more)

### Community 74 - "GlassLayer.tsx"
Cohesion: 0.14
Nodes (16): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+8 more)

### Community 75 - "HomeBento.tsx"
Cohesion: 0.20
Nodes (17): HOME_TAB_ORDER, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+9 more)

### Community 76 - "MomentsSection.tsx"
Cohesion: 0.16
Nodes (17): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+9 more)

### Community 77 - "SpaceLyrics.tsx"
Cohesion: 0.20
Nodes (18): readTime(), build(), Data, FONT, IDENT, Letter(), mul(), rnd() (+10 more)

### Community 78 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 79 - "kvSet"
Cohesion: 0.16
Nodes (17): kvSet(), COVERS(), coverUrl(), HASHES(), hashOf(), sb(), syncSharedPlaylists(), ALL_ON (+9 more)

### Community 80 - "FloatingDock.tsx"
Cohesion: 0.16
Nodes (11): DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles, withAlpha(), DOCK_THICKNESS (+3 more)

### Community 81 - "kvGet"
Cohesion: 0.18
Nodes (17): AlexPhase, BASE_EN, BASE_VI, baseFor(), ENGLISH_HOME, inflight, isStudent(), moodAt() (+9 more)

### Community 82 - "Alex.tsx"
Cohesion: 0.19
Nodes (10): AlexChoice(), AlexLive(), EYES_FX, HOLD, TabFadeCtx, alexGlow(), alexLayers(), AlexLook (+2 more)

### Community 83 - "AlexBubble.tsx"
Cohesion: 0.19
Nodes (15): AlexBubble(), open(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles (+7 more)

### Community 84 - "RoomPopups.tsx"
Cohesion: 0.21
Nodes (16): alpha(), CoverBox(), PopCard(), inner(), ChatPanel(), row(), sameGroup(), send() (+8 more)

### Community 85 - "pop.ts"
Cohesion: 0.12
Nodes (14): POP_LINE_WIDTH, POP_LINES, POP_PATTERNS, POP_SHADOW_COLORS, POP_SHADOW_OFFSET, POP_SHADOWS, POP_THEME_ORDER, POP_THEMES (+6 more)

### Community 86 - "public.note_player_wanted"
Cohesion: 0.17
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 87 - "CreateRoomScreen"
Cohesion: 0.18
Nodes (13): pickRoomFile(), pickRoomPhoto(), RoomCoverPicker(), close(), fromFile(), fromPhone(), option(), pick() (+5 more)

### Community 88 - "Lens.tsx"
Cohesion: 0.18
Nodes (12): useGlassLayer(), getEffect(), Lens(), lensAvailable(), PEAK, GLASS_MATERIALS, GLASS_TYPES, LensLook (+4 more)

### Community 89 - "backup.ts"
Cohesion: 0.24
Nodes (15): CHECKED(), collectionBridge, HASH(), hashOf(), markBackupDirty(), restore(), restoreShared(), sb() (+7 more)

### Community 90 - "001_init.sql"
Cohesion: 0.17
Nodes (10): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.library_backups, public.my_about(), public.set_about() (+2 more)

### Community 91 - "GenreScreen.tsx"
Cohesion: 0.23
Nodes (12): prefetchThumbs(), StretchyBg(), styles, useStretchScroll(), cachedGenre(), GENRE_CARD, inflight, key() (+4 more)

### Community 92 - "MiniPlayer.tsx"
Cohesion: 0.17
Nodes (11): ArtSlab(), MaskedView, MP_THICKNESS, useFrame(), clampV(), MiniPlayer(), pressIn(), styles (+3 more)

### Community 93 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 94 - "lab-publish.js"
Cohesion: 0.18
Nodes (12): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, meta (+4 more)

### Community 95 - "ref_expo_file_system"
Cohesion: 0.23
Nodes (11): copyIntoApp(), deleteAppFile(), rebaseAppFile(), fetchRange(), fs(), rangeDownload(), cacheDir(), fileFor() (+3 more)

### Community 96 - "Glass.tsx"
Cohesion: 0.16
Nodes (12): AG, EDGE, GlassInsideCtx, hasIosDockGlass, LG, LGModule, NoLensCtx, PopPressFill() (+4 more)

### Community 97 - "player-cache.mjs"
Cohesion: 0.14
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 98 - "country.ts"
Cohesion: 0.23
Nodes (12): CountryPicker(), choose(), fold(), styles, BY_CODE, COUNTRIES, countryPicked(), OLD_REGIONS (+4 more)

### Community 99 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 100 - "AlexScreen.tsx"
Cohesion: 0.14
Nodes (13): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexMood, AlexPalette, AlexSolid, setAlexLook() (+5 more)

### Community 101 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 102 - "audio"
Cohesion: 0.28
Nodes (12): AppUpdater(), musicBusy(), stopMusic(), audio(), engineSetMode(), engineSetSpeed(), glideTo(), rampDuck() (+4 more)

### Community 103 - "coverTint.ts"
Cohesion: 0.24
Nodes (10): thumbCandidates(), build(), CoverTint, hex(), hsl(), pick(), rgba(), subs (+2 more)

### Community 104 - "LiveTabScreen.tsx"
Cohesion: 0.21
Nodes (11): LIVE_RED, Room, cover(), fmt(), LiveTabScreen(), askCode(), card(), goLive() (+3 more)

### Community 105 - "presets.ts"
Cohesion: 0.19
Nodes (10): flake(), ThemeArt(), face(), defaultTheme, AMBIENT_PRESETS, AmbientPresetId, Palette, PRESET_ORDER (+2 more)

### Community 106 - "crossfade.ts"
Cohesion: 0.21
Nodes (9): apply(), listeners, setHistoryPaused(), loadPreferredClient(), rememberClient(), apply(), audio(), listeners (+1 more)

### Community 107 - "SwipeBack.tsx"
Cohesion: 0.21
Nodes (8): BackContext, EnteredContext, FadeLayer(), SwipeBack(), leaveWorklet(), onActivate(), onDeactivate(), swipeLog()

### Community 108 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 109 - "AlexFlat.tsx"
Cohesion: 0.24
Nodes (8): Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze()

### Community 110 - "CoverCropper.tsx"
Cohesion: 0.20
Nodes (8): clamp(), CoverCropper(), band(), done(), draw(), CropRect, SPRING, styles

### Community 111 - "applyMode"
Cohesion: 0.45
Nodes (12): applyMode(), context(), crossfadeSource(), dropSource(), engineOn(), expected(), flog(), fxTick() (+4 more)

### Community 112 - "coverGradient.ts"
Cohesion: 0.30
Nodes (10): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), palette(), Rgb (+2 more)

### Community 113 - "AccountDrawer"
Cohesion: 0.29
Nodes (8): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile()

### Community 114 - "GlassLab.tsx"
Cohesion: 0.29
Nodes (10): hasLiquidGlass, liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS (+2 more)

### Community 115 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 116 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 117 - "ZyxDock"
Cohesion: 0.24
Nodes (7): DockTab(), ZyxDock(), goSearch(), onBubbleHold(), onBubblePress(), openPlayer(), squish()

### Community 118 - "ocean.ts"
Cohesion: 0.20
Nodes (9): Color, drawBubble(), drawFish(), FISH_BODY, FISH_COLORS, FISH_FIN, FISH_TAIL, Paint (+1 more)

### Community 119 - "AppBackground.tsx"
Cohesion: 0.47
Nodes (7): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), VideoBg(), isSkin()

### Community 120 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 121 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 123 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 124 - "alexEyes.ts"
Cohesion: 0.29
Nodes (6): Ctx, AlexReaction, AlexReactionEvent, alexScroll, subs, useAlexReaction()

### Community 125 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 126 - "i18n/index.ts"
Cohesion: 0.43
Nodes (6): TABLES, en, Language, LANGUAGES, StringKey, vi

### Community 127 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 128 - "smokeTones.ts"
Cohesion: 0.32
Nodes (7): hex(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), SmokeTone, to255()

### Community 129 - "public"
Cohesion: 0.25
Nodes (4): public.handle_new_user(), public.set_username(), public.change_username(), public.user_by_username()

### Community 130 - "fxPrefetch"
Cohesion: 0.29
Nodes (5): bufferSource(), fxPrefetch(), fxSupported(), lib(), streamSource()

### Community 131 - "lab-prune.js"
Cohesion: 0.29
Nodes (3): { createClient }, db, fs

### Community 134 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 136 - "a11y.ts"
Cohesion: 0.40
Nodes (4): start(), state, subs, subscribe()

### Community 137 - "public.reposts"
Cohesion: 0.53
Nodes (5): public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 138 - "018_comment_threads.sql"
Cohesion: 0.47
Nodes (5): comment_likes_user, post_comments_parent, post_comments_same_post, public.comment_likes, public.post_comments_same_post()

### Community 140 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 142 - "UpdateNotice.tsx"
Cohesion: 0.67
Nodes (3): AFFECTED, installedNativeVersion(), UpdateNotice()

### Community 144 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 145 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 146 - "setAppIcon"
Cohesion: 0.67
Nodes (3): applyOnLeave(), nativeIcon(), setAppIcon()

## Knowledge Gaps
- **17 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `HomeScreen.tsx`, `WrapScreen.tsx`, `ref_react`, `db.ts`, `MyCollectionScreen.tsx`, `community.ts`, `AudioModeSheet.tsx`, `ThemeStudioScreen.tsx`, `LoopPost.tsx`, `applog.ts`, `useTheme`, `auth.ts`, `NowPlayingScreen.tsx`, `VinylPlayer.tsx`, `CollectionScreen.tsx`, `LibraryScreen.tsx`, `ActionSheet.tsx`, `ref_react_native_reanimated`, `LogScreen.tsx`, `SmartImage`, `JankMonitor.tsx`, `SearchScreen.tsx`, `SettingsScreen.tsx`, `AccountDrawer.tsx`, `Flow.tsx`, `Nav.tsx`, `AppleDock.tsx`, `HaloPlayer.tsx`, `AlexMessage.tsx`, `FrostFill`, `EditProfileScreen.tsx`, `currentAccount`, `CreateRoomScreen.tsx`, `LyricsView.tsx`, `MuseumScreen.tsx`, `ProfileHeroCard.tsx`, `LibraryScreen`, `RoomsPanel.tsx`, `hapticTick`, `InsideStep.tsx`, `SupportScreen.tsx`, `QueueSheet.tsx`, `ReactButton.tsx`, `RoomScreen.tsx`, `appGate.ts`, `TicketPost.tsx`, `HomeBento.tsx`, `MomentsSection.tsx`, `SpaceLyrics.tsx`, `FloatingDock.tsx`, `AlexBubble.tsx`, `RoomPopups.tsx`, `CreateRoomScreen`, `GenreScreen.tsx`, `country.ts`, `AlexScreen.tsx`, `LiveTabScreen.tsx`, `CoverCropper.tsx`, `AccountDrawer`, `GlassLab.tsx`, `AppIconScreen.tsx`, `ZyxDock`, `AppIconScreen`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.051344286781179985 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `HomeScreen.tsx`, `WrapScreen.tsx`, `ref_react`, `db.ts`, `MyCollectionScreen.tsx`, `PlayerProvider.tsx`, `community.ts`, `AudioModeSheet.tsx`, `ThemeStudioScreen.tsx`, `LoopPost.tsx`, `applog.ts`, `NowPlayingScreen.tsx`, `Text`, `CollectionScreen.tsx`, `LibraryScreen.tsx`, `ActionSheet.tsx`, `ref_react_native_reanimated`, `LogScreen.tsx`, `SmartImage`, `JankMonitor.tsx`, `SearchScreen.tsx`, `SettingsScreen.tsx`, `AccountDrawer.tsx`, `Flow.tsx`, `Nav.tsx`, `AppleDock.tsx`, `HaloPlayer.tsx`, `ThemeProvider.tsx`, `Ambient.tsx`, `AlexMessage.tsx`, `FrostFill`, `EditProfileScreen.tsx`, `Reorderable.tsx`, `currentAccount`, `CreateRoomScreen.tsx`, `MuseumScreen.tsx`, `ProfileHeroCard.tsx`, `LibraryScreen`, `RoomsPanel.tsx`, `backdrop.tsx`, `InsideStep.tsx`, `SupportScreen.tsx`, `layout.ts`, `QueueSheet.tsx`, `useDraggable.ts`, `ReactButton.tsx`, `RoomScreen.tsx`, `appGate.ts`, `TicketPost.tsx`, `PlayerTransition.tsx`, `HomeBento.tsx`, `MomentsSection.tsx`, `FloatingDock.tsx`, `AlexBubble.tsx`, `RoomPopups.tsx`, `CreateRoomScreen`, `GenreScreen.tsx`, `MiniPlayer.tsx`, `Glass.tsx`, `country.ts`, `AlexScreen.tsx`, `LiveTabScreen.tsx`, `ThemeTransition.tsx`, `CoverCropper.tsx`, `AccountDrawer`, `AppIconScreen.tsx`, `ZyxDock`, `AppBackground.tsx`, `AppIconScreen`, `i18n/index.ts`?**
  _High betweenness centrality (0.062) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06335204490777867 - nodes in this community are weakly interconnected._
- **Why does `Tap()` connect `Text` to `HomeScreen.tsx`, `ref_react`, `db.ts`, `MyCollectionScreen.tsx`, `community.ts`, `AudioModeSheet.tsx`, `ThemeStudioScreen.tsx`, `LoopPost.tsx`, `applog.ts`, `useTheme`, `auth.ts`, `NowPlayingScreen.tsx`, `CollectionScreen.tsx`, `LibraryScreen.tsx`, `ActionSheet.tsx`, `ref_react_native_reanimated`, `LogScreen.tsx`, `SmartImage`, `JankMonitor.tsx`, `SearchScreen.tsx`, `SettingsScreen.tsx`, `AccountDrawer.tsx`, `Nav.tsx`, `AppleDock.tsx`, `HaloPlayer.tsx`, `AlexMessage.tsx`, `FrostFill`, `EditProfileScreen.tsx`, `currentAccount`, `CreateRoomScreen.tsx`, `MuseumScreen.tsx`, `ProfileHeroCard.tsx`, `LibraryScreen`, `RoomsPanel.tsx`, `hapticTick`, `InsideStep.tsx`, `SupportScreen.tsx`, `QueueSheet.tsx`, `ReactButton.tsx`, `RoomScreen.tsx`, `appGate.ts`, `TicketPost.tsx`, `HomeBento.tsx`, `MomentsSection.tsx`, `AlexBubble.tsx`, `RoomPopups.tsx`, `CreateRoomScreen`, `GenreScreen.tsx`, `Glass.tsx`, `country.ts`, `AlexScreen.tsx`, `LiveTabScreen.tsx`, `CoverCropper.tsx`, `AccountDrawer`, `AppIconScreen.tsx`, `ZyxDock`, `AppIconScreen`?**
  _High betweenness centrality (0.046) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.05221518987341772 - nodes in this community are weakly interconnected._
- **Should `frameLayers.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.02631578947368421 - nodes in this community are weakly interconnected._