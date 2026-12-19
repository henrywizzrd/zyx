# Graph Report - code  (2026-12-19)

## Corpus Check
- 300 files · ~373,895 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 3634 nodes · 12994 edges · 167 communities (146 shown, 21 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 73 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- MyCollectionScreen.tsx
- Text
- HomeScreen.tsx
- appIcons.ts
- kvSet
- fxEngine.ts
- CollectionScreen.tsx
- AudioModeSheet.tsx
- SearchScreen.tsx
- alex.ts
- LibraryScreen.tsx
- 015_music_rooms.sql
- db.ts
- log
- useTheme
- QueueSheet.tsx
- NowPlayingScreen.tsx
- SearchDiscover.tsx
- ref_react
- CreateRoomScreen.tsx
- FloatingDock.tsx
- AppleDock.tsx
- VinylPlayer.tsx
- ThemeStudioScreen.tsx
- spotifyImport.ts
- Tap.tsx
- SettingsScreen.tsx
- frames.ts
- ThemeProvider.tsx
- ref_expo_vector_icons
- AlexMessage.tsx
- kvGet
- RoomsPanel.tsx
- LogScreen.tsx
- PostCard.tsx
- HaloPlayer.tsx
- perfFlags.ts
- ActionSheet.tsx
- InsideStep.tsx
- audioPlayer.ts
- Ambient.tsx
- EditProfileScreen.tsx
- downloads.ts
- auth.ts
- LoopPost.tsx
- community.ts
- public.profiles
- applog.ts
- PlayerProvider.tsx
- SectionScreen.tsx
- LyricsView.tsx
- RoomCoverPicker.tsx
- FollowRow.tsx
- ytmusic.ts
- Glass.tsx
- AvatarFrame.tsx
- appGate.ts
- PlayerTransition.tsx
- MuseumScreen.tsx
- PostComposer.tsx
- Alex.tsx
- JankMonitor.tsx
- RoomScreen.tsx
- lyrics.ts
- ref_react_native
- EffectOverlay.tsx
- types.ts
- ReactButton.tsx
- backdrop.tsx
- AccountDrawer.tsx
- CardFrame.tsx
- HomeScreen
- HomeBento.tsx
- TextInput
- alexBrain.ts
- Nav.tsx
- trending-sync/index.ts
- Lens.tsx
- SpaceLyrics.tsx
- cacheGet
- SwipeBack.tsx
- AlexBubble.tsx
- AppleDock
- UserScreen.tsx
- useScreenSize
- deviceReport.ts
- GenresStep.tsx
- TicketPost.tsx
- recommend.ts
- 001_init.sql
- images.ts
- MiniPlayer.tsx
- presence.ts
- AdminScreen.tsx
- lab-publish.js
- player-cache.mjs
- ref_react_native_async_storage_async_storage
- ProfileHeroCard.tsx
- useDraggable
- SettingsLook.tsx
- blackbox.ts
- NotificationsScreen.tsx
- 020_notifications.sql
- coverTint.ts
- AlexScreen.tsx
- skin.ts
- crashReports.ts
- AlexFlat.tsx
- CoverCropper.tsx
- AppIconScreen.tsx
- lastThumb
- coverGradient.ts
- GlassLab.tsx
- liquidEpoch.ts
- PlayerIcons.tsx
- getBrowseSession
- public.post_comments
- ref_fs
- FileCache
- MomentsSection.tsx
- getPlaylistTracks
- audio
- ZyxDock
- leaves.ts
- public.upload_problem_log
- AppBackground.tsx
- android-signing.js
- library.ts
- i18n/index.ts
- walk
- ThemeTransition.tsx
- loadFonts
- android-release-tuning.js
- DetentSlider
- homeEvents.ts
- snowflakes.ts
- smokeTones.ts
- lab-prune.js
- resolveMini
- AppIconScreen
- net.ts
- FxSource
- VinylProps
- scenes.ts
- Ctx
- public.reposts
- Bridge
- buildChain
- SmokeSky
- ThemeTransition
- build-number.js
- LayerCtx
- Props
- RoomTicket.tsx
- currentAppIcon
- Props
- 007_trending.sql
- 014_donations.sql
- NativeIcons
- polyfills.ts
- 010_app_gate.sql
- 023_friend_code.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 324 edges
2. `useTheme()` - 291 edges
3. `Tap()` - 244 edges
4. `useT()` - 211 edges
5. `log()` - 131 edges
6. `kvSet()` - 93 edges
7. `useNav()` - 90 edges
8. `kvGet()` - 88 edges
9. `SmartImage()` - 85 edges
10. `FrostFill()` - 79 edges

## Surprising Connections (you probably didn't know these)
- `set()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/Slider.tsx → src/components/haptics.ts
- `clear()` --indirect_call--> `clearLog()`  [INFERRED]
  src/screens/LogScreen.tsx → src/data/applog.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `AppleDock()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/haptics.ts
- `AppleDock()` --indirect_call--> `prewarmPlayer()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/PlayerTransition.tsx

## Import Cycles
- 2-file cycle: `src/components/AccountDrawer.tsx -> src/components/StreakAvatar.tsx -> src/components/AccountDrawer.tsx`
- 2-file cycle: `src/theme/ThemeProvider.tsx -> src/theme/fonts.ts -> src/theme/ThemeProvider.tsx`
- 2-file cycle: `src/data/applog.ts -> src/data/blackbox.ts -> src/data/applog.ts`
- 2-file cycle: `src/components/AppleDock.tsx -> src/components/FloatingDock.tsx -> src/components/AppleDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/TabIcon.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/ZyxDock.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/glass/GlassLayer.tsx -> src/components/glass/Lens.tsx -> src/components/glass/GlassLayer.tsx`
- 3-file cycle: `src/components/ActionSheet.tsx -> src/components/PostComposer.tsx -> src/components/PostCard.tsx -> src/components/ActionSheet.tsx`

## Communities (167 total, 21 thin omitted)

### Community 1 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (49): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+41 more)

### Community 2 - "Text"
Cohesion: 0.07
Nodes (59): tile(), AppGateLock(), OutputChip(), FollowerStack(), squareRadius(), FrostFill(), OfflineBanner(), PlaylistRowItem (+51 more)

### Community 3 - "HomeScreen.tsx"
Cohesion: 0.08
Nodes (52): EdgeFade(), MomentsSection(), loadTaste(), getDownloadedTracks(), getRecent(), getTopArtists(), isSaved(), rowToTrack() (+44 more)

### Community 5 - "kvSet"
Cohesion: 0.08
Nodes (50): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+42 more)

### Community 6 - "fxEngine.ts"
Cohesion: 0.08
Nodes (50): Api, applyMode(), Buf, bufferSource(), cacheDir(), chainKey(), context(), crossfadeSource() (+42 more)

### Community 7 - "CollectionScreen.tsx"
Cohesion: 0.07
Nodes (47): AlexBubble(), play(), prefetchThumbs(), FadeBottom(), MaskedView, StretchyBg(), styles, useStretchScroll() (+39 more)

### Community 8 - "AudioModeSheet.tsx"
Cohesion: 0.08
Nodes (47): SheetAction, SheetColors, Airplay, airplay(), AudioModeHost(), DarkGlass(), openAudioMode(), Piece() (+39 more)

### Community 9 - "SearchScreen.tsx"
Cohesion: 0.07
Nodes (45): useDockCollapse(), DiscoverGrid(), DiscoverSide(), SearchDiscover(), useDiscover(), SearchRail(), Stagger(), circle (+37 more)

### Community 10 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 11 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (38): PLANE_D, openMyQr(), sheet(), dismissPublicSwitchNotice(), publicSwitchNotice(), ImageSlot, PickedImage, userLink() (+30 more)

### Community 12 - "015_music_rooms.sql"
Cohesion: 0.10
Nodes (31): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+23 more)

### Community 13 - "db.ts"
Cohesion: 0.08
Nodes (45): addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, deletePlaylist(), getHoursThisMonth(), getPlaylists() (+37 more)

### Community 14 - "log"
Cohesion: 0.11
Nodes (45): open(), create(), open(), myPosition(), RoomSync(), Sync(), log(), Active (+37 more)

### Community 15 - "useTheme"
Cohesion: 0.10
Nodes (33): Cell(), AppleDockLand(), squish(), SmartImage(), ARTIST_W, ArtistCard(), styles, DeckCard() (+25 more)

### Community 16 - "QueueSheet.tsx"
Cohesion: 0.07
Nodes (31): Cover(), computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), MaskedView (+23 more)

### Community 17 - "NowPlayingScreen.tsx"
Cohesion: 0.09
Nodes (41): useSheetOpen(), cache, render(), VectorIcon(), VectorOp, usePal(), ClassicNowPlaying(), controlRow() (+33 more)

### Community 18 - "SearchDiscover.tsx"
Cohesion: 0.07
Nodes (36): Discover, Item, styles, Tab, TABS, SearchFocus(), styles, RAIL_W (+28 more)

### Community 19 - "ref_react"
Cohesion: 0.09
Nodes (25): SPRING, styles, face(), TabFadeCtx, lazyScreen(), OB, styles, Vinyl() (+17 more)

### Community 20 - "CreateRoomScreen.tsx"
Cohesion: 0.12
Nodes (34): CreateRoomPopup(), label(), myPlaylists(), alpha(), AVATAR_COLORS, canCopy(), CloseIcon(), copyText() (+26 more)

### Community 21 - "FloatingDock.tsx"
Cohesion: 0.09
Nodes (34): DropPreview(), DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles, withAlpha() (+26 more)

### Community 22 - "AppleDock.tsx"
Cohesion: 0.07
Nodes (35): AM, amBottom(), amEndPadding(), lastRef, LENS, SNAP, SQUISH, styles (+27 more)

### Community 23 - "VinylPlayer.tsx"
Cohesion: 0.11
Nodes (37): markRender(), CloseZone(), usePlayerTransition(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver (+29 more)

### Community 24 - "ThemeStudioScreen.tsx"
Cohesion: 0.08
Nodes (30): flake(), ThemeArt(), copyIntoApp(), deleteAppFile(), face(), NEON_COLORS, rgbHex(), styles (+22 more)

### Community 25 - "spotifyImport.ts"
Cohesion: 0.08
Nodes (37): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+29 more)

### Community 26 - "Tap.tsx"
Cohesion: 0.07
Nodes (25): Cam, cam(), QrScannerHost(), Scanner(), add(), styles, subs, useOpen() (+17 more)

### Community 27 - "SettingsScreen.tsx"
Cohesion: 0.10
Nodes (29): solidShadow(), useRenderProbe(), EnterFrom, noteOrientation(), useRotateEnter(), SplitPane(), useSession(), build() (+21 more)

### Community 28 - "frames.ts"
Cohesion: 0.06
Nodes (10): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FREE_FRAMES, IMG (+2 more)

### Community 29 - "ThemeProvider.tsx"
Cohesion: 0.10
Nodes (32): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), migrateMaterial(), isAccentId(), defaultTheme, setPopMode() (+24 more)

### Community 30 - "ref_expo_vector_icons"
Cohesion: 0.15
Nodes (24): useContentInsets(), glassShadow(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), Seg() (+16 more)

### Community 31 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (32): Alex(), AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close() (+24 more)

### Community 32 - "kvGet"
Cohesion: 0.17
Nodes (31): currentAccount(), kvGet(), rebaseAppFile(), checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone() (+23 more)

### Community 33 - "RoomsPanel.tsx"
Cohesion: 0.11
Nodes (28): Avatar(), colorFor(), fmtCount(), HostChip(), LIVE_RED, LiveArt(), LiveBadge(), liveFor() (+20 more)

### Community 34 - "LogScreen.tsx"
Cohesion: 0.09
Nodes (27): DayMeta, KEEP_DAYS, LogTag, useLog(), isStableBuild(), copyDay(), ALL_ON, Flags (+19 more)

### Community 35 - "PostCard.tsx"
Cohesion: 0.13
Nodes (28): CommentsPopup(), load(), remove(), send(), styles, AttachmentCard(), AttachThumb(), PostCard() (+20 more)

### Community 36 - "HaloPlayer.tsx"
Cohesion: 0.10
Nodes (29): LyricsView(), useSoundSheet(), useFxMode(), useFxSpeed(), useProgress(), ACircle, APath, DotGrid() (+21 more)

### Community 37 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 38 - "ActionSheet.tsx"
Cohesion: 0.09
Nodes (24): ActionRow(), ActionSheetProvider(), goArtist(), renderBody(), songActions(), titleBar(), BentoTile(), ChipsRow() (+16 more)

### Community 39 - "InsideStep.tsx"
Cohesion: 0.11
Nodes (28): hapticTick(), AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES (+20 more)

### Community 40 - "audioPlayer.ts"
Cohesion: 0.11
Nodes (22): applyVolume(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys, releaseForReload() (+14 more)

### Community 41 - "Ambient.tsx"
Cohesion: 0.08
Nodes (26): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+18 more)

### Community 42 - "EditProfileScreen.tsx"
Cohesion: 0.16
Nodes (25): Count(), DOT_RED(), DotMark(), useFrame(), BORDER_COLORS, RingAvatar(), StreakAvatar(), styles (+17 more)

### Community 43 - "downloads.ts"
Cohesion: 0.12
Nodes (29): getDownloads(), Batch, batches, busy, cancelBatch(), dir(), download(), downloadAll() (+21 more)

### Community 44 - "auth.ts"
Cohesion: 0.17
Nodes (27): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+19 more)

### Community 45 - "LoopPost.tsx"
Cohesion: 0.11
Nodes (25): useActionSheet(), InlineComments(), like(), load(), row(), send(), InlineHandle, BoldIcon() (+17 more)

### Community 46 - "community.ts"
Cohesion: 0.13
Nodes (27): cache, styles, styles, onCode(), find(), addReply(), Comment, coverCache (+19 more)

### Community 47 - "public.profiles"
Cohesion: 0.14
Nodes (24): public.posts, public.profiles, public.handle_new_user(), public.set_username(), follows_followee, post_likes_user, public.follows, public.post_likes (+16 more)

### Community 48 - "applog.ts"
Cohesion: 0.14
Nodes (26): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), chunkKey(), clearLog(), crumbs (+18 more)

### Community 49 - "PlayerProvider.tsx"
Cohesion: 0.11
Nodes (25): bigThumb(), bgStats, localUri(), makeT(), setFxResolver(), cachedUrl(), DragContext, DragContextValue (+17 more)

### Community 50 - "SectionScreen.tsx"
Cohesion: 0.11
Nodes (22): GlassFill(), LibraryCornerPill(), regionLabel(), actionsEl(), roundGlass(), fold(), REGION_FLAG, RegionPicker() (+14 more)

### Community 51 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (26): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsViewInner() (+18 more)

### Community 52 - "RoomCoverPicker.tsx"
Cohesion: 0.12
Nodes (20): popupFill(), cleanTag(), ProfileEditSheet(), styles, albumItems(), CARD_IN, Item, pickRoomFile() (+12 more)

### Community 53 - "FollowRow.tsx"
Cohesion: 0.15
Nodes (22): FollowRow, Person, PersonPopup(), styles, feedKey(), rankPage(), score(), useFeed() (+14 more)

### Community 54 - "ytmusic.ts"
Cohesion: 0.09
Nodes (22): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+14 more)

### Community 55 - "Glass.tsx"
Cohesion: 0.13
Nodes (19): EDGE, GlassInsideCtx, LG, LGModule, GLASS_MATERIALS, GLASS_TYPES, isLens(), LENS (+11 more)

### Community 56 - "AvatarFrame.tsx"
Cohesion: 0.13
Nodes (24): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+16 more)

### Community 57 - "appGate.ts"
Cohesion: 0.13
Nodes (19): supabase, styles, appBuildNumber(), channelName(), check(), GateState, getState(), listeners (+11 more)

### Community 58 - "PlayerTransition.tsx"
Cohesion: 0.11
Nodes (18): BackdropBlur(), Freeze(), Pending, Suspender(), GlassInside(), NoLens(), CloseCfg, Ctx (+10 more)

### Community 59 - "MuseumScreen.tsx"
Cohesion: 0.15
Nodes (22): CardDeck(), Deck(), goTo(), settle(), DeckItem, mod(), SPRING, styles (+14 more)

### Community 60 - "PostComposer.tsx"
Cohesion: 0.17
Nodes (21): ComposerHost(), composerListeners, entryToAttach(), post(), styles, trackToAttach(), AttachKind, Attachment (+13 more)

### Community 61 - "Alex.tsx"
Cohesion: 0.14
Nodes (16): AlexChoice(), AlexLive(), EYES_FX, HOLD, Ctx, alexGlow(), alexLayers(), AlexLook (+8 more)

### Community 62 - "JankMonitor.tsx"
Cohesion: 0.16
Nodes (20): release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M (+12 more)

### Community 63 - "RoomScreen.tsx"
Cohesion: 0.13
Nodes (20): hostControl(), playClock, CoverRing(), FloatingEmoji(), fmtTime(), HostQueue(), ListenerPlaylist(), ListenerQueue() (+12 more)

### Community 64 - "lyrics.ts"
Cohesion: 0.16
Nodes (18): crumb(), cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine (+10 more)

### Community 65 - "ref_react_native"
Cohesion: 0.15
Nodes (14): AccountDrawer(), close(), go(), CenterItem, CenterMenu(), styles, CountryPicker(), choose() (+6 more)

### Community 66 - "EffectOverlay.tsx"
Cohesion: 0.19
Nodes (20): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+12 more)

### Community 67 - "types.ts"
Cohesion: 0.17
Nodes (20): GlassMaterial, LensMaterial, AccentId, PopSettings, AmbientPresetId, ThemePresetId, SmokeTone, ThemeContextValue (+12 more)

### Community 68 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 69 - "backdrop.tsx"
Cohesion: 0.19
Nodes (14): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+6 more)

### Community 70 - "AccountDrawer.tsx"
Cohesion: 0.16
Nodes (16): openAccountDrawer(), styles, subs, CLUSTER_H, CLUSTER_W, styles, TopCluster(), useAccountMenu() (+8 more)

### Community 71 - "CardFrame.tsx"
Cohesion: 0.17
Nodes (17): SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+9 more)

### Community 72 - "HomeScreen"
Cohesion: 0.13
Nodes (14): GlassScroll(), HomeBento, HomeSwitcher(), Prof(), registerBenchScroll(), onHomeReselect(), greetingKey(), HomeList() (+6 more)

### Community 73 - "HomeBento.tsx"
Cohesion: 0.20
Nodes (17): HOME_TAB_ORDER, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile(), EASE (+9 more)

### Community 74 - "TextInput"
Cohesion: 0.18
Nodes (20): TextInput(), cleanUsername(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field() (+12 more)

### Community 75 - "alexBrain.ts"
Cohesion: 0.16
Nodes (19): AlexPhase, BASE_EN, BASE_VI, baseFor(), ENGLISH_HOME, inflight, isStudent(), moodAt() (+11 more)

### Community 76 - "Nav.tsx"
Cohesion: 0.14
Nodes (16): findSharedPlaylist(), setPlaylistPublic(), linkForMyPlaylist(), sharedLink(), ytLink(), ArtistPage, CollectionPage, GenrePage (+8 more)

### Community 77 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 78 - "Lens.tsx"
Cohesion: 0.16
Nodes (15): Ctx, GlassLayer(), LAYER_SLOTS, LayerSlot, useGlassLayer(), getEffect(), getLensEffect, Lens() (+7 more)

### Community 79 - "SpaceLyrics.tsx"
Cohesion: 0.22
Nodes (17): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+9 more)

### Community 80 - "cacheGet"
Cohesion: 0.22
Nodes (18): CHECKED(), collectionBridge, HASH(), hashOf(), markBackupDirty(), restore(), restoreShared(), sb() (+10 more)

### Community 81 - "SwipeBack.tsx"
Cohesion: 0.13
Nodes (14): BackContext, EnteredContext, FadeLayer(), SwipeBack(), leaveWorklet(), onActivate(), onDeactivate(), swipeLog() (+6 more)

### Community 82 - "AlexBubble.tsx"
Cohesion: 0.16
Nodes (14): BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin(), Zzz() (+6 more)

### Community 83 - "AppleDock"
Cohesion: 0.14
Nodes (12): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), DOCK_SPRING, dockCollapse (+4 more)

### Community 84 - "UserScreen.tsx"
Cohesion: 0.17
Nodes (11): MaskedView, alpha(), SegmentSwitch(), styles, fetchSharedPlaylists(), SharedPlaylist, MaskedView, styles (+3 more)

### Community 85 - "useScreenSize"
Cohesion: 0.42
Nodes (17): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+9 more)

### Community 86 - "deviceReport.ts"
Cohesion: 0.26
Nodes (15): getDayLines(), listLogDays(), scrubLog(), DayHealth, installDeviceReport(), reportDevice(), sb(), summariseDay() (+7 more)

### Community 87 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 88 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 89 - "recommend.ts"
Cohesion: 0.17
Nodes (15): getTaste(), artistKey(), GENRE_QUERY, genreCache, genreQuery(), genreSongs(), noteListen(), radioCache (+7 more)

### Community 90 - "001_init.sql"
Cohesion: 0.17
Nodes (10): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.library_backups, public.my_about(), public.set_about() (+2 more)

### Community 91 - "images.ts"
Cohesion: 0.23
Nodes (12): pickRoomPhoto(), deleteAppFile(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), changeCover() (+4 more)

### Community 92 - "MiniPlayer.tsx"
Cohesion: 0.16
Nodes (10): ArtSlab(), MaskedView, MP_THICKNESS, clampV(), MiniPlayer(), pressIn(), styles, playerOrigin (+2 more)

### Community 93 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 94 - "AdminScreen.tsx"
Cohesion: 0.23
Nodes (13): AdminDeviceScreen(), ask(), view(), AdminScreen(), ago(), Device, DOT, Dot() (+5 more)

### Community 95 - "lab-publish.js"
Cohesion: 0.18
Nodes (12): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, meta (+4 more)

### Community 96 - "player-cache.mjs"
Cohesion: 0.14
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 97 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.19
Nodes (9): ICache, getAudio(), getAudioOnce(), getSession(), loadPreferredClient(), rememberClient(), warmSessionIfReady(), whyUnplayable() (+1 more)

### Community 98 - "ProfileHeroCard.tsx"
Cohesion: 0.22
Nodes (10): AvatarFrame(), CookieAvatar(), cookiePath(), Icon, MaskView, ProfileHeroCard(), ProfileRound, ProfileStat (+2 more)

### Community 99 - "useDraggable"
Cohesion: 0.23
Nodes (11): targetPosition(), anchorKey(), isOver(), targetKey(), useDraggable(), afterMerge(), cancel(), finish() (+3 more)

### Community 100 - "SettingsLook.tsx"
Cohesion: 0.27
Nodes (13): DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview(), styles, ThemePreview() (+5 more)

### Community 101 - "blackbox.ts"
Cohesion: 0.21
Nodes (13): fmtTime(), getLog(), LogLine, logToText(), pad(), blackBoxSnapshot(), DAILY, lastSent (+5 more)

### Community 102 - "NotificationsScreen.tsx"
Cohesion: 0.23
Nodes (13): markAllRead(), Filter, FILTERS, inFilter(), NotificationsScreen(), followBack(), join(), open() (+5 more)

### Community 103 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 104 - "coverTint.ts"
Cohesion: 0.24
Nodes (10): thumbCandidates(), build(), CoverTint, hex(), hsl(), pick(), rgba(), subs (+2 more)

### Community 105 - "AlexScreen.tsx"
Cohesion: 0.15
Nodes (12): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid, setAlexLook(), pick() (+4 more)

### Community 106 - "skin.ts"
Cohesion: 0.18
Nodes (9): cache, DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT, material(), rgb(), SkinId (+1 more)

### Community 107 - "crashReports.ts"
Cohesion: 0.21
Nodes (8): AFFECTED, installedNativeVersion(), UpdateNotice(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), initSentry()

### Community 108 - "AlexFlat.tsx"
Cohesion: 0.24
Nodes (8): Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze()

### Community 109 - "CoverCropper.tsx"
Cohesion: 0.20
Nodes (8): clamp(), CoverCropper(), band(), done(), draw(), CropRect, SPRING, styles

### Community 110 - "AppIconScreen.tsx"
Cohesion: 0.17
Nodes (11): APP_ICONS, AppIcon, appIconPending(), PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES (+3 more)

### Community 111 - "lastThumb"
Cohesion: 0.29
Nodes (12): artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf(), searchFiltered() (+4 more)

### Community 112 - "coverGradient.ts"
Cohesion: 0.30
Nodes (10): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), palette(), Rgb (+2 more)

### Community 113 - "GlassLab.tsx"
Cohesion: 0.29
Nodes (10): hasLiquidGlass, liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS (+2 more)

### Community 114 - "liquidEpoch.ts"
Cohesion: 0.20
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 115 - "PlayerIcons.tsx"
Cohesion: 0.31
Nodes (7): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce()

### Community 116 - "getBrowseSession"
Cohesion: 0.25
Nodes (11): getBrowseSession(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getSuggestions(), getYTLyrics(), rawShelves() (+3 more)

### Community 117 - "public.post_comments"
Cohesion: 0.27
Nodes (9): post_comments_post, public.comment_rows(), public.post_comments, post_comments_user, comment_likes_user, post_comments_parent, post_comments_same_post, public.comment_likes (+1 more)

### Community 118 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 120 - "MomentsSection.tsx"
Cohesion: 0.22
Nodes (9): dayFor(), FREE, GRADS, MomentId, OFFICE, Slot, slotNow(), STUDENT (+1 more)

### Community 121 - "getPlaylistTracks"
Cohesion: 0.36
Nodes (8): myTracks(), getPlaylistTracks(), COVERS(), coverUrl(), HASHES(), hashOf(), sb(), syncSharedPlaylists()

### Community 122 - "audio"
Cohesion: 0.22
Nodes (5): Slider(), set(), audio(), Volume, VolumeBar

### Community 123 - "ZyxDock"
Cohesion: 0.24
Nodes (7): DockTab(), ZyxDock(), goSearch(), onBubbleHold(), onBubblePress(), openPlayer(), squish()

### Community 124 - "leaves.ts"
Cohesion: 0.29
Nodes (8): almond(), drawLeaf(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 125 - "public.upload_problem_log"
Cohesion: 0.25
Nodes (3): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log()

### Community 126 - "AppBackground.tsx"
Cohesion: 0.47
Nodes (7): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), VideoBg(), isSkin()

### Community 127 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 128 - "library.ts"
Cohesion: 0.36
Nodes (8): dbVersion(), getLikedIds(), subscribeDb(), getLibrary(), LibraryEntry, LibraryKind, librarySnapshot(), useLibrary()

### Community 129 - "i18n/index.ts"
Cohesion: 0.36
Nodes (7): TABLES, Translate, en, Language, LANGUAGES, StringKey, vi

### Community 130 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 131 - "ThemeTransition.tsx"
Cohesion: 0.22
Nodes (7): ThemeEffect, Ctx, EFFECT_OF, Point, Shot, TransitionContext, useThemeTransition()

### Community 133 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 134 - "DetentSlider"
Cohesion: 0.29
Nodes (3): DetentSlider(), follow(), nearest()

### Community 135 - "homeEvents.ts"
Cohesion: 0.25
Nodes (4): RequestableTab, shownSubs, subs, tabSubs

### Community 136 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 137 - "smokeTones.ts"
Cohesion: 0.32
Nodes (7): hex(), hexToRgb01(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), to255()

### Community 138 - "lab-prune.js"
Cohesion: 0.29
Nodes (3): { createClient }, db, fs

### Community 139 - "resolveMini"
Cohesion: 0.43
Nodes (6): clamp(), edgeVertical(), miniSize(), resolveMini(), fit(), targetAnchor()

### Community 140 - "AppIconScreen"
Cohesion: 0.57
Nodes (7): wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 141 - "net.ts"
Cohesion: 0.43
Nodes (5): checkNetwork(), isOnline(), listeners, schedule(), set()

### Community 144 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 146 - "public.reposts"
Cohesion: 0.53
Nodes (5): public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 148 - "buildChain"
Cohesion: 0.40
Nodes (3): buildChain(), impulse(), makeImpulse()

### Community 149 - "SmokeSky"
Cohesion: 0.60
Nodes (5): SmokeSky(), StarrySky(), SvgScene(), ThemeScene(), Canvas

### Community 151 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 155 - "currentAppIcon"
Cohesion: 0.50
Nodes (4): applyOnLeave(), currentAppIcon(), nativeIcon(), setAppIcon()

### Community 157 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 158 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **21 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `MyCollectionScreen.tsx`, `HomeScreen.tsx`, `kvSet`, `CollectionScreen.tsx`, `AudioModeSheet.tsx`, `SearchScreen.tsx`, `LibraryScreen.tsx`, `useTheme`, `QueueSheet.tsx`, `NowPlayingScreen.tsx`, `SearchDiscover.tsx`, `ref_react`, `CreateRoomScreen.tsx`, `FloatingDock.tsx`, `AppleDock.tsx`, `VinylPlayer.tsx`, `ThemeStudioScreen.tsx`, `Tap.tsx`, `SettingsScreen.tsx`, `ref_expo_vector_icons`, `AlexMessage.tsx`, `RoomsPanel.tsx`, `LogScreen.tsx`, `PostCard.tsx`, `HaloPlayer.tsx`, `perfFlags.ts`, `ActionSheet.tsx`, `InsideStep.tsx`, `EditProfileScreen.tsx`, `auth.ts`, `LoopPost.tsx`, `community.ts`, `SectionScreen.tsx`, `LyricsView.tsx`, `RoomCoverPicker.tsx`, `FollowRow.tsx`, `appGate.ts`, `MuseumScreen.tsx`, `PostComposer.tsx`, `RoomScreen.tsx`, `ref_react_native`, `ReactButton.tsx`, `AccountDrawer.tsx`, `HomeScreen`, `HomeBento.tsx`, `TextInput`, `SpaceLyrics.tsx`, `AlexBubble.tsx`, `AppleDock`, `UserScreen.tsx`, `GenresStep.tsx`, `TicketPost.tsx`, `AdminScreen.tsx`, `ProfileHeroCard.tsx`, `SettingsLook.tsx`, `blackbox.ts`, `NotificationsScreen.tsx`, `AlexScreen.tsx`, `CoverCropper.tsx`, `AppIconScreen.tsx`, `GlassLab.tsx`, `MomentsSection.tsx`, `ZyxDock`, `AppIconScreen`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `frameLayers.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.02631578947368421 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `MyCollectionScreen.tsx`, `Text`, `HomeScreen.tsx`, `kvSet`, `CollectionScreen.tsx`, `AudioModeSheet.tsx`, `SearchScreen.tsx`, `LibraryScreen.tsx`, `QueueSheet.tsx`, `NowPlayingScreen.tsx`, `SearchDiscover.tsx`, `ref_react`, `CreateRoomScreen.tsx`, `FloatingDock.tsx`, `AppleDock.tsx`, `ThemeStudioScreen.tsx`, `Tap.tsx`, `SettingsScreen.tsx`, `ThemeProvider.tsx`, `ref_expo_vector_icons`, `AlexMessage.tsx`, `RoomsPanel.tsx`, `LogScreen.tsx`, `PostCard.tsx`, `HaloPlayer.tsx`, `ActionSheet.tsx`, `Ambient.tsx`, `EditProfileScreen.tsx`, `LoopPost.tsx`, `community.ts`, `PlayerProvider.tsx`, `SectionScreen.tsx`, `RoomCoverPicker.tsx`, `FollowRow.tsx`, `Glass.tsx`, `appGate.ts`, `PlayerTransition.tsx`, `MuseumScreen.tsx`, `PostComposer.tsx`, `RoomScreen.tsx`, `ref_react_native`, `backdrop.tsx`, `AccountDrawer.tsx`, `HomeScreen`, `HomeBento.tsx`, `AlexBubble.tsx`, `AppleDock`, `UserScreen.tsx`, `TicketPost.tsx`, `MiniPlayer.tsx`, `AdminScreen.tsx`, `ProfileHeroCard.tsx`, `useDraggable`, `SettingsLook.tsx`, `NotificationsScreen.tsx`, `AlexScreen.tsx`, `CoverCropper.tsx`, `AppIconScreen.tsx`, `MomentsSection.tsx`, `ZyxDock`, `AppBackground.tsx`, `i18n/index.ts`, `ThemeTransition.tsx`, `AppIconScreen`, `SmokeSky`, `ThemeTransition`, `RoomTicket.tsx`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `MyCollectionScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.0624048706240487 - nodes in this community are weakly interconnected._
- **Why does `Tap()` connect `Text` to `MyCollectionScreen.tsx`, `HomeScreen.tsx`, `CollectionScreen.tsx`, `AudioModeSheet.tsx`, `SearchScreen.tsx`, `LibraryScreen.tsx`, `useTheme`, `QueueSheet.tsx`, `NowPlayingScreen.tsx`, `SearchDiscover.tsx`, `ref_react`, `CreateRoomScreen.tsx`, `AppleDock.tsx`, `ThemeStudioScreen.tsx`, `Tap.tsx`, `SettingsScreen.tsx`, `ref_expo_vector_icons`, `AlexMessage.tsx`, `RoomsPanel.tsx`, `LogScreen.tsx`, `PostCard.tsx`, `HaloPlayer.tsx`, `ActionSheet.tsx`, `InsideStep.tsx`, `EditProfileScreen.tsx`, `auth.ts`, `LoopPost.tsx`, `community.ts`, `SectionScreen.tsx`, `RoomCoverPicker.tsx`, `FollowRow.tsx`, `Glass.tsx`, `appGate.ts`, `MuseumScreen.tsx`, `PostComposer.tsx`, `RoomScreen.tsx`, `ref_react_native`, `AccountDrawer.tsx`, `HomeScreen`, `HomeBento.tsx`, `TextInput`, `AlexBubble.tsx`, `AppleDock`, `UserScreen.tsx`, `TicketPost.tsx`, `AdminScreen.tsx`, `ProfileHeroCard.tsx`, `SettingsLook.tsx`, `blackbox.ts`, `NotificationsScreen.tsx`, `AlexScreen.tsx`, `CoverCropper.tsx`, `AppIconScreen.tsx`, `MomentsSection.tsx`, `ZyxDock`, `AppIconScreen`?**
  _High betweenness centrality (0.050) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.06881287726358148 - nodes in this community are weakly interconnected._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.08461131676361713 - nodes in this community are weakly interconnected._