# Graph Report - code  (2026-12-23)

## Corpus Check
- 345 files · ~464,988 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4460 nodes · 16141 edges · 158 communities (143 shown, 15 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 117 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- HomeScreen.tsx
- WrapScreen.tsx
- applog.ts
- hapticTick
- LibraryScreen.tsx
- db.ts
- fxEngine.ts
- LoopPost.tsx
- CollectionScreen.tsx
- Glass.tsx
- AppleDock.tsx
- NowPlayingScreen.tsx
- MyCollectionScreen.tsx
- RoomsPanel.tsx
- appIcons.ts
- ArtistScreen.tsx
- alex.ts
- HaloPlayer.tsx
- kvSet
- ref_react
- SearchScreen.tsx
- MinimalPlayer.tsx
- DeckSheet.tsx
- Tap
- AlexMessage.tsx
- SwipeBack.tsx
- Flow.tsx
- Text
- PlayerProvider.tsx
- rooms.ts
- kvGet
- VinylPlayer.tsx
- 015_music_rooms.sql
- useTheme
- flog
- FireplacePlayer.tsx
- useContentInsets
- ThemeProvider.tsx
- skinMode
- TextInput
- PostCard.tsx
- ActionSheet.tsx
- frames.ts
- vibrate.ts
- spotifyImport.ts
- Sea.tsx
- pages.tsx
- useDraggable.ts
- Track
- public.profiles
- types.ts
- skin.ts
- SettingsScreen.tsx
- audioPlayer.ts
- perfFlags.ts
- Ambient.tsx
- ProfileHeroCard.tsx
- EffectOverlay.tsx
- LyricsView.tsx
- ThemeShelf.tsx
- AccountDrawer.tsx
- HomeBento.tsx
- GlassLayer.tsx
- ThemeStudioScreen.tsx
- ref_shopify_react_native_skia
- PlayerTransition.tsx
- SettingsLook.tsx
- RoomCoverPicker.tsx
- soundcloudImport.ts
- ytmusic.ts
- AvatarFrame.tsx
- layout.ts
- Popup.tsx
- PostComposer.tsx
- NotificationsScreen.tsx
- Reorderable.tsx
- shareLink.ts
- beachFlat.ts
- Room.tsx
- AppGateLock.tsx
- Modal
- log
- BordersScreen.tsx
- blurLevel.ts
- ReactButton.tsx
- getBrowseSession
- trending-sync/index.ts
- Alex.tsx
- cacheGet
- AppBackground.tsx
- FloatingDock.tsx
- toonCover.ts
- motion.ts
- Tap.tsx
- SpaceLyrics.tsx
- pop.ts
- lab-publish.js
- AlexFlat.tsx
- useScreenSize
- homeData.ts
- LiveTabScreen.tsx
- GenresStep.tsx
- touchWatch.ts
- FileCache
- public.note_player_wanted
- images.ts
- player-cache.mjs
- ref_react_native_reanimated
- MuseumScreen.tsx
- FeedScreen.tsx
- presence.ts
- 001_init.sql
- 020_notifications.sql
- liquidEpoch.ts
- HomeScreen
- RoomScreen.tsx
- AlexScreen.tsx
- coverGradient.ts
- public
- ThemeTransition.tsx
- AppIconScreen.tsx
- lyrics.ts
- QrScanner.tsx
- QueueSheet.tsx
- HomeMini.tsx
- coverTint.ts
- loadFonts
- ref_fs
- zing.ts
- walk
- ref_react_native_async_storage_async_storage
- android-signing.js
- library.ts
- android-release-tuning.js
- crashReports.ts
- i18n/index.ts
- snowflakes.ts
- lab-prune.js
- searchMusic
- VinylProps
- scenes.ts
- public.post_rows
- GlobeHandle
- Bridge
- build-number.js
- Props
- 007_trending.sql
- 014_donations.sql
- setAppIcon
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 371 edges
2. `useTheme()` - 309 edges
3. `Tap()` - 266 edges
4. `useT()` - 241 edges
5. `log()` - 165 edges
6. `SmartImage()` - 111 edges
7. `kvSet()` - 101 edges
8. `kvGet()` - 96 edges
9. `useNav()` - 91 edges
10. `LibraryScreen()` - 90 edges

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
- 2-file cycle: `src/theme/ThemeProvider.tsx -> src/theme/fonts.ts -> src/theme/ThemeProvider.tsx`
- 2-file cycle: `src/data/applog.ts -> src/data/blackbox.ts -> src/data/applog.ts`
- 2-file cycle: `src/components/Cover.tsx -> src/data/downloads.ts -> src/components/Cover.tsx`
- 2-file cycle: `src/components/AppleDock.tsx -> src/components/FloatingDock.tsx -> src/components/AppleDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/TabIcon.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/ZyxDock.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/glass/GlassLayer.tsx -> src/components/glass/Lens.tsx -> src/components/glass/GlassLayer.tsx`
- 3-file cycle: `src/components/ActionSheet.tsx -> src/components/PostComposer.tsx -> src/components/PostCard.tsx -> src/components/ActionSheet.tsx`

## Communities (158 total, 15 thin omitted)

### Community 0 - "HomeScreen.tsx"
Cohesion: 0.06
Nodes (75): readCovers(), CardDeck(), EdgeFade(), MomentsSection(), Discover, Item, loadTaste(), SearchDiscover() (+67 more)

### Community 1 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (86): GREY_DARK, GREY_LIGHT, Star(), styles, toon, TOON_STARS, WrapPill(), open() (+78 more)

### Community 2 - "applog.ts"
Cohesion: 0.06
Nodes (73): activeAt, bgStats, blackBox(), checkFrameLoop(), chunkKey(), clearLog(), crumbs, crumbsWithin() (+65 more)

### Community 3 - "hapticTick"
Cohesion: 0.06
Nodes (65): H, h(), hapticSnap(), hapticTick(), MomentId, set(), face(), onTap() (+57 more)

### Community 4 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (62): SheetAction, SmartImage(), PLANE_D, FollowerStack(), styles, GreyBox(), greyOn(), Image() (+54 more)

### Community 6 - "db.ts"
Cohesion: 0.06
Nodes (67): renderBody(), songActions(), alexReact(), pruneDays(), addToPlaylist(), cacheDel(), changed(), ContextKind (+59 more)

### Community 7 - "fxEngine.ts"
Cohesion: 0.04
Nodes (58): solo(), showToast(), Api, Buf, bufferSource(), buildChain(), buildEq(), cacheDir() (+50 more)

### Community 8 - "LoopPost.tsx"
Cohesion: 0.07
Nodes (59): styles, cache, InlineComments(), like(), load(), row(), send(), InlineHandle (+51 more)

### Community 9 - "CollectionScreen.tsx"
Cohesion: 0.06
Nodes (55): quick(), useDockCollapse(), FadeBottom(), MaskedView, squareRadius(), ReorderableScrollView(), Stagger(), backfillCovers() (+47 more)

### Community 10 - "Glass.tsx"
Cohesion: 0.06
Nodes (53): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+45 more)

### Community 11 - "AppleDock.tsx"
Cohesion: 0.05
Nodes (49): AM, AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), lastRef (+41 more)

### Community 12 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (53): useSheetOpen(), useBounce(), RestingPlayer(), cache, render(), VectorIcon(), VectorOp, turns() (+45 more)

### Community 13 - "MyCollectionScreen.tsx"
Cohesion: 0.08
Nodes (42): fx(), Globe, Props, RECTS, GlobeTexture, hsl(), hueOf(), TEX_SCALE (+34 more)

### Community 14 - "RoomsPanel.tsx"
Cohesion: 0.09
Nodes (51): CreateRoomPopup(), label(), myPlaylists(), alpha(), Avatar(), AVATAR_COLORS, canCopy(), CloseIcon() (+43 more)

### Community 16 - "ArtistScreen.tsx"
Cohesion: 0.06
Nodes (46): prefetchThumbs(), Ctx, GlassScroll(), PickCard(), coverEdge(), onImagePill(), onImageText(), StretchyBg() (+38 more)

### Community 17 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 18 - "HaloPlayer.tsx"
Cohesion: 0.07
Nodes (44): usePlayerActive(), SPRING, useProgress(), Backdrop, css(), EASY, fmt(), FrameNowPlaying() (+36 more)

### Community 19 - "kvSet"
Cohesion: 0.10
Nodes (50): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+42 more)

### Community 20 - "ref_react"
Cohesion: 0.09
Nodes (28): Airplay, airplay(), Route, Person, styles, ARTIST_W, ArtistCard(), styles (+20 more)

### Community 21 - "SearchScreen.tsx"
Cohesion: 0.07
Nodes (43): play(), useFrame(), RAIL_W, SearchRail(), styles, checkNetwork(), isOnline(), listeners (+35 more)

### Community 22 - "MinimalPlayer.tsx"
Cohesion: 0.08
Nodes (38): openAudioMode(), CloseZone(), Slider(), useSoundSheet(), audio(), useFxMode(), useFxSpeed(), useReverb() (+30 more)

### Community 23 - "DeckSheet.tsx"
Cohesion: 0.08
Nodes (42): ExtraAction, DeckKey(), DeckSheet(), press(), show(), FADE, LabelStyle, SLEEP (+34 more)

### Community 24 - "Tap"
Cohesion: 0.07
Nodes (45): Quick(), AlexPopup(), dismiss(), end(), play(), SideButton(), glassShadow(), SQUIRCLE (+37 more)

### Community 25 - "AlexMessage.tsx"
Cohesion: 0.08
Nodes (45): AlexButton(), AlexMessageHost(), close(), emit(), Kind, Msg, pickMessage(), reopenAlexMessage() (+37 more)

### Community 26 - "SwipeBack.tsx"
Cohesion: 0.08
Nodes (41): release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M (+33 more)

### Community 27 - "Flow.tsx"
Cohesion: 0.11
Nodes (43): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+35 more)

### Community 28 - "Text"
Cohesion: 0.07
Nodes (35): card(), fade(), mini(), tile(), OutputChip(), PopSwitch(), PopWords(), popupFill() (+27 more)

### Community 29 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (40): bigThumb(), localUri(), makeT(), artistKey(), GENRE_QUERY, genreCache, genreQuery(), genreSongs() (+32 more)

### Community 30 - "rooms.ts"
Cohesion: 0.11
Nodes (45): myPosition(), RoomSync(), Sync(), Active, activeSubs, createRoom(), endLive(), entries (+37 more)

### Community 31 - "kvGet"
Cohesion: 0.12
Nodes (39): currentAccount(), kvGet(), copyIntoApp(), deleteAppFile(), rebaseAppFile(), checkNameTag(), CoverTone, CropRect (+31 more)

### Community 32 - "VinylPlayer.tsx"
Cohesion: 0.10
Nodes (41): PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useVinylFlags(), AnimatedSvgCircle (+33 more)

### Community 33 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 34 - "useTheme"
Cohesion: 0.08
Nodes (36): Cell(), AppleDockLand(), squish(), Depth(), EightPage(), SleepValue(), HomeTabTiles(), TabTile() (+28 more)

### Community 35 - "flog"
Cohesion: 0.13
Nodes (38): alone(), applyEq(), applyMode(), cancelDip(), catchUp(), chainKey(), context(), crossfadeSource() (+30 more)

### Community 36 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (34): readTime(), QueueSheet, getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES (+26 more)

### Community 37 - "useContentInsets"
Cohesion: 0.11
Nodes (34): useContentInsets(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), styles, AdminDeviceScreen() (+26 more)

### Community 38 - "ThemeProvider.tsx"
Cohesion: 0.08
Nodes (39): hits, noteJank(), setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), themeBridge, isAccentId() (+31 more)

### Community 39 - "skinMode"
Cohesion: 0.09
Nodes (32): countLiveBlur(), BlurTargetCtx, InsideBlurTargetCtx, Props, HazeFill(), alpha(), styles, SkinFill() (+24 more)

### Community 40 - "TextInput"
Cohesion: 0.10
Nodes (26): InputBody(), CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles (+18 more)

### Community 41 - "PostCard.tsx"
Cohesion: 0.09
Nodes (32): CommentsPopup(), load(), remove(), send(), PostCard(), comment(), like(), openPost() (+24 more)

### Community 42 - "ActionSheet.tsx"
Cohesion: 0.06
Nodes (24): ActionSheetProvider(), goArtist(), headerOf(), renderHead(), Confirm, Content, Ctx, CustomBody (+16 more)

### Community 43 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FREE_FRAMES, IMG (+3 more)

### Community 44 - "vibrate.ts"
Cohesion: 0.07
Nodes (34): create(), toggle(), pick(), add(), add(), longPress(), send(), toggle() (+26 more)

### Community 45 - "spotifyImport.ts"
Cohesion: 0.09
Nodes (35): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+27 more)

### Community 46 - "Sea.tsx"
Cohesion: 0.09
Nodes (28): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+20 more)

### Community 47 - "pages.tsx"
Cohesion: 0.09
Nodes (33): APath, at(), Band, Bands(), clock(), EqPage(), FadePage(), HallPage() (+25 more)

### Community 48 - "useDraggable.ts"
Cohesion: 0.09
Nodes (28): ArtSlab(), MaskedView, DOCK_GAP, DOCK_PADDING, MP_THICKNESS, targetPosition(), clampV(), MiniPlayer() (+20 more)

### Community 49 - "Track"
Cohesion: 0.08
Nodes (31): Action, sheet(), HeardItem, Taste, WrapData, isDownloaded(), fillKept(), getKept() (+23 more)

### Community 50 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 51 - "types.ts"
Cohesion: 0.10
Nodes (30): GlassMaterial, LensMaterial, flake(), ThemeArt(), LOOK_NAME, PLAYER_LOOKS, SIDEWAYS, face() (+22 more)

### Community 52 - "skin.ts"
Cohesion: 0.07
Nodes (26): Deck(), goTo(), settle(), mod(), Props, SPRING, styles, cache (+18 more)

### Community 53 - "SettingsScreen.tsx"
Cohesion: 0.11
Nodes (27): solidShadow(), useRenderProbe(), EnterFrom, useRotateEnter(), SplitPane(), useHaptics(), useSession(), build() (+19 more)

### Community 54 - "audioPlayer.ts"
Cohesion: 0.11
Nodes (24): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys, releaseForReload() (+16 more)

### Community 55 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 56 - "Ambient.tsx"
Cohesion: 0.08
Nodes (30): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+22 more)

### Community 57 - "ProfileHeroCard.tsx"
Cohesion: 0.12
Nodes (27): Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh(), Inside() (+19 more)

### Community 58 - "EffectOverlay.tsx"
Cohesion: 0.13
Nodes (28): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+20 more)

### Community 59 - "LyricsView.tsx"
Cohesion: 0.12
Nodes (30): markRender(), useHeavyReady(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState (+22 more)

### Community 60 - "ThemeShelf.tsx"
Cohesion: 0.09
Nodes (12): Ask, beforeGlass(), GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles (+4 more)

### Community 61 - "AccountDrawer.tsx"
Cohesion: 0.12
Nodes (23): AccountDrawer(), close(), go(), row(), DOT_WELL_DARK, drawerDim, drawerShift, Icon (+15 more)

### Community 62 - "HomeBento.tsx"
Cohesion: 0.12
Nodes (22): DockGlyph(), FALLBACK, ICONS, Id, LiveGlyph(), ICONS, HOME_TAB_ORDER, HomeTabId (+14 more)

### Community 63 - "GlassLayer.tsx"
Cohesion: 0.11
Nodes (22): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+14 more)

### Community 64 - "ThemeStudioScreen.tsx"
Cohesion: 0.12
Nodes (22): Seg(), Toggle(), ThemeShelf(), CartoonPane(), tile(), GlassTile(), MediaTile(), NEON_COLORS (+14 more)

### Community 65 - "ref_shopify_react_native_skia"
Cohesion: 0.13
Nodes (21): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, SmokeSky() (+13 more)

### Community 66 - "PlayerTransition.tsx"
Cohesion: 0.10
Nodes (22): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), HeavyContext, LIGHT_OPEN, ActiveContext (+14 more)

### Community 67 - "SettingsLook.tsx"
Cohesion: 0.14
Nodes (26): ToonBadge(), DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview(), ProfileHero() (+18 more)

### Community 68 - "RoomCoverPicker.tsx"
Cohesion: 0.12
Nodes (24): myTracks(), albumItems(), CARD_IN, Item, pickRoomFile(), pickRoomPhoto(), playlistItems(), RoomCoverPicker() (+16 more)

### Community 69 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 70 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 71 - "AvatarFrame.tsx"
Cohesion: 0.13
Nodes (25): AvatarFrame(), AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView() (+17 more)

### Community 72 - "layout.ts"
Cohesion: 0.13
Nodes (23): DropPreview(), clamp(), computeLayout(), DOCK_THICKNESS, dockRect(), dockSize(), edgeVertical(), FULL_LENGTH (+15 more)

### Community 73 - "Popup.tsx"
Cohesion: 0.11
Nodes (22): Btn, clear(), middle(), PATCH, Piece(), PopCovers(), PopLook, PopRow() (+14 more)

### Community 74 - "PostComposer.tsx"
Cohesion: 0.16
Nodes (22): AttachThumb(), ComposerHost(), composerListeners, entryToAttach(), post(), styles, trackToAttach(), AttachKind (+14 more)

### Community 75 - "NotificationsScreen.tsx"
Cohesion: 0.13
Nodes (20): openAccountDrawer(), LIVE_RED, CLUSTER_H, CLUSTER_W, styles, TopCluster(), useAccountMenu(), fetchNotifications() (+12 more)

### Community 76 - "Reorderable.tsx"
Cohesion: 0.13
Nodes (20): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+12 more)

### Community 77 - "shareLink.ts"
Cohesion: 0.14
Nodes (21): useOpenAttachment(), openComposer(), findSharedPlaylist(), getPlaylist(), setPlaylistPublic(), COVERS(), coverUrl(), HASHES() (+13 more)

### Community 78 - "beachFlat.ts"
Cohesion: 0.12
Nodes (19): BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes(), Map (+11 more)

### Community 79 - "Room.tsx"
Cohesion: 0.17
Nodes (22): FOOT_H, PAGE_H, AG, APath, back(), floor(), isHex(), Mic (+14 more)

### Community 80 - "AppGateLock.tsx"
Cohesion: 0.16
Nodes (18): supabase, AppGateLock(), styles, appBuildNumber(), channelName(), check(), GateState, getState() (+10 more)

### Community 81 - "Modal"
Cohesion: 0.13
Nodes (16): AudioModeHost(), closed(), DarkGlass(), setShown(), subs, useShown(), clamp(), CoverCropper() (+8 more)

### Community 82 - "log"
Cohesion: 0.13
Nodes (18): open(), AppUpdater(), musicBusy(), stopMusic(), open(), AFFECTED, installedNativeVersion(), UpdateNotice() (+10 more)

### Community 83 - "BordersScreen.tsx"
Cohesion: 0.20
Nodes (16): Count(), DOT_RED(), DotMark(), BORDER_COLORS, RingAvatar(), StreakAvatar(), styles, noteStreak() (+8 more)

### Community 84 - "blurLevel.ts"
Cohesion: 0.14
Nodes (20): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, FRESH, HAS_LIVE_BLUR (+12 more)

### Community 85 - "ReactButton.tsx"
Cohesion: 0.19
Nodes (16): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+8 more)

### Community 86 - "getBrowseSession"
Cohesion: 0.17
Nodes (20): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getCollection(), getExploreShelves() (+12 more)

### Community 87 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 88 - "Alex.tsx"
Cohesion: 0.18
Nodes (14): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+6 more)

### Community 89 - "cacheGet"
Cohesion: 0.26
Nodes (18): CHECKED(), HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor(), restore() (+10 more)

### Community 90 - "AppBackground.tsx"
Cohesion: 0.21
Nodes (11): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground() (+3 more)

### Community 91 - "FloatingDock.tsx"
Cohesion: 0.16
Nodes (14): amBottom(), amEndPadding(), contentInsets(), DockIcon(), FloatingDock(), Origin, PlayerItem(), styles (+6 more)

### Community 92 - "toonCover.ts"
Cohesion: 0.16
Nodes (16): thumbCandidates(), cache, draw(), GREY, ROW, useGrayCover(), hex(), jobs (+8 more)

### Community 93 - "motion.ts"
Cohesion: 0.14
Nodes (14): Marks, Piece, Scale(), clean(), drop(), live(), nudge(), styles (+6 more)

### Community 94 - "Tap.tsx"
Cohesion: 0.14
Nodes (15): hasIosDockGlass, hapticPress(), PressScaleCtx, TOON_SINK, APressable, colourful(), DOWN, haptic() (+7 more)

### Community 95 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 96 - "pop.ts"
Cohesion: 0.11
Nodes (15): POP_DARK, POP_LINE_WIDTH, POP_LINES, POP_PATTERNS, POP_SHADOW_COLORS, POP_SHADOW_OFFSET, POP_SHADOWS, POP_THEME_ORDER (+7 more)

### Community 97 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 98 - "AlexFlat.tsx"
Cohesion: 0.18
Nodes (11): Alex(), Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade() (+3 more)

### Community 99 - "useScreenSize"
Cohesion: 0.42
Nodes (17): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+9 more)

### Community 100 - "homeData.ts"
Cohesion: 0.18
Nodes (14): ArtistRef, charts(), loadTrendingIn(), RANGE_MATCH, remote, TTL, loadTrendingSummed(), loadTrendingWeek() (+6 more)

### Community 101 - "LiveTabScreen.tsx"
Cohesion: 0.18
Nodes (12): circle, HEADER_GAP, HEADER_H, HEADER_SIDE, MaskedView, ScrollEdge(), StatusVeil(), styles (+4 more)

### Community 102 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 103 - "touchWatch.ts"
Cohesion: 0.16
Nodes (15): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+7 more)

### Community 104 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 105 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 106 - "images.ts"
Cohesion: 0.25
Nodes (12): holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), apply(), held, keepUpright() (+4 more)

### Community 107 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 108 - "ref_react_native_reanimated"
Cohesion: 0.19
Nodes (12): dayFor(), FREE, GRADS, OFFICE, saved(), Slot, slotNow(), STUDENT (+4 more)

### Community 109 - "MuseumScreen.tsx"
Cohesion: 0.23
Nodes (14): useActionSheet(), DeckItem, useAnimatedBack(), useOpenArtist(), capKey(), dayKey(), MuseumScreen(), cell() (+6 more)

### Community 110 - "FeedScreen.tsx"
Cohesion: 0.30
Nodes (13): FollowRow, PersonPopup(), feedKey(), rankPage(), score(), useFeed(), applyPatch(), onPostPatch() (+5 more)

### Community 111 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 112 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 113 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 114 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 115 - "HomeScreen"
Cohesion: 0.21
Nodes (8): HomeBento, HomeSwitcher(), HomeScreen(), blocks(), enter(), header(), openHomeFilter(), render()

### Community 116 - "RoomScreen.tsx"
Cohesion: 0.18
Nodes (10): landDockStrip(), CoverRing(), ENDS, fmtTime(), Pane, ringOf(), coverBlock(), Skin (+2 more)

### Community 117 - "AlexScreen.tsx"
Cohesion: 0.15
Nodes (12): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid, setAlexLook(), pick() (+4 more)

### Community 118 - "coverGradient.ts"
Cohesion: 0.28
Nodes (11): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), gradientOf(), palette() (+3 more)

### Community 119 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 120 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 121 - "AppIconScreen.tsx"
Cohesion: 0.17
Nodes (11): APP_ICONS, AppIcon, appIconPending(), PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES (+3 more)

### Community 122 - "lyrics.ts"
Cohesion: 0.26
Nodes (10): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, Lyrics, parseLrc() (+2 more)

### Community 123 - "QrScanner.tsx"
Cohesion: 0.20
Nodes (7): Cam, cam(), QrScannerHost(), styles, subs, useOpen(), setQrScanner()

### Community 124 - "QueueSheet.tsx"
Cohesion: 0.20
Nodes (7): Cover(), openListeners, SheetProps, SPRING, styles, subscribeOpen(), useQueueOpen()

### Community 125 - "HomeMini.tsx"
Cohesion: 0.20
Nodes (10): Covers, H, Look, Mini, Pic(), Spots, styles, topOf() (+2 more)

### Community 126 - "coverTint.ts"
Cohesion: 0.29
Nodes (8): build(), hex(), hsl(), pickHue(), rgba(), subs, toHsl(), updateCoverTint()

### Community 128 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 129 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 130 - "walk"
Cohesion: 0.24
Nodes (8): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), rawShelves(), walk(), txt()

### Community 131 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 132 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 133 - "library.ts"
Cohesion: 0.36
Nodes (8): dbVersion(), getLikedIds(), subscribeDb(), getLibrary(), LibraryEntry, LibraryKind, librarySnapshot(), useLibrary()

### Community 134 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 135 - "crashReports.ts"
Cohesion: 0.32
Nodes (5): crashReportsOn(), setCrashReports(), subs, useCrashReports(), initSentry()

### Community 136 - "i18n/index.ts"
Cohesion: 0.43
Nodes (6): TABLES, en, Language, LANGUAGES, StringKey, vi

### Community 137 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 138 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 139 - "searchMusic"
Cohesion: 0.43
Nodes (6): allButOne(), collect(), searchFiltered(), searchMusic(), searchOnce(), topCard()

### Community 141 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 142 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 145 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 147 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 148 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 149 - "setAppIcon"
Cohesion: 0.67
Nodes (3): applyOnLeave(), nativeIcon(), setAppIcon()

## Knowledge Gaps
- **15 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `useTheme()` connect `useTheme` to `HomeScreen.tsx`, `WrapScreen.tsx`, `applog.ts`, `hapticTick`, `LibraryScreen.tsx`, `LoopPost.tsx`, `CollectionScreen.tsx`, `Glass.tsx`, `AppleDock.tsx`, `NowPlayingScreen.tsx`, `MyCollectionScreen.tsx`, `RoomsPanel.tsx`, `ArtistScreen.tsx`, `HaloPlayer.tsx`, `ref_react`, `SearchScreen.tsx`, `MinimalPlayer.tsx`, `DeckSheet.tsx`, `Tap`, `AlexMessage.tsx`, `SwipeBack.tsx`, `Flow.tsx`, `Text`, `PlayerProvider.tsx`, `rooms.ts`, `kvGet`, `useContentInsets`, `ThemeProvider.tsx`, `skinMode`, `TextInput`, `PostCard.tsx`, `ActionSheet.tsx`, `vibrate.ts`, `useDraggable.ts`, `skin.ts`, `SettingsScreen.tsx`, `Ambient.tsx`, `ProfileHeroCard.tsx`, `ThemeShelf.tsx`, `AccountDrawer.tsx`, `HomeBento.tsx`, `ThemeStudioScreen.tsx`, `ref_shopify_react_native_skia`, `PlayerTransition.tsx`, `SettingsLook.tsx`, `RoomCoverPicker.tsx`, `layout.ts`, `Popup.tsx`, `PostComposer.tsx`, `NotificationsScreen.tsx`, `Reorderable.tsx`, `AppGateLock.tsx`, `Modal`, `BordersScreen.tsx`, `AppBackground.tsx`, `FloatingDock.tsx`, `Tap.tsx`, `LiveTabScreen.tsx`, `ref_react_native_reanimated`, `MuseumScreen.tsx`, `FeedScreen.tsx`, `HomeScreen`, `RoomScreen.tsx`, `AlexScreen.tsx`, `ThemeTransition.tsx`, `AppIconScreen.tsx`, `QrScanner.tsx`, `QueueSheet.tsx`, `HomeMini.tsx`, `i18n/index.ts`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05811027224891329 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `HomeScreen.tsx`, `WrapScreen.tsx`, `applog.ts`, `hapticTick`, `LibraryScreen.tsx`, `db.ts`, `LoopPost.tsx`, `CollectionScreen.tsx`, `Glass.tsx`, `AppleDock.tsx`, `NowPlayingScreen.tsx`, `MyCollectionScreen.tsx`, `RoomsPanel.tsx`, `ArtistScreen.tsx`, `HaloPlayer.tsx`, `kvSet`, `ref_react`, `SearchScreen.tsx`, `MinimalPlayer.tsx`, `DeckSheet.tsx`, `Tap`, `AlexMessage.tsx`, `Flow.tsx`, `rooms.ts`, `kvGet`, `VinylPlayer.tsx`, `useTheme`, `FireplacePlayer.tsx`, `useContentInsets`, `skinMode`, `TextInput`, `PostCard.tsx`, `ActionSheet.tsx`, `vibrate.ts`, `Sea.tsx`, `pages.tsx`, `skin.ts`, `SettingsScreen.tsx`, `perfFlags.ts`, `ProfileHeroCard.tsx`, `LyricsView.tsx`, `ThemeShelf.tsx`, `AccountDrawer.tsx`, `HomeBento.tsx`, `ThemeStudioScreen.tsx`, `SettingsLook.tsx`, `RoomCoverPicker.tsx`, `Popup.tsx`, `PostComposer.tsx`, `NotificationsScreen.tsx`, `AppGateLock.tsx`, `Modal`, `BordersScreen.tsx`, `ReactButton.tsx`, `FloatingDock.tsx`, `motion.ts`, `SpaceLyrics.tsx`, `LiveTabScreen.tsx`, `GenresStep.tsx`, `ref_react_native_reanimated`, `MuseumScreen.tsx`, `FeedScreen.tsx`, `HomeScreen`, `RoomScreen.tsx`, `AlexScreen.tsx`, `AppIconScreen.tsx`, `QrScanner.tsx`, `QueueSheet.tsx`, `HomeMini.tsx`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06017478152309613 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `HomeScreen.tsx`, `WrapScreen.tsx`, `applog.ts`, `hapticTick`, `LibraryScreen.tsx`, `db.ts`, `fxEngine.ts`, `CollectionScreen.tsx`, `Glass.tsx`, `NowPlayingScreen.tsx`, `RoomsPanel.tsx`, `appIcons.ts`, `kvSet`, `SearchScreen.tsx`, `DeckSheet.tsx`, `AlexMessage.tsx`, `SwipeBack.tsx`, `PlayerProvider.tsx`, `rooms.ts`, `VinylPlayer.tsx`, `flog`, `useContentInsets`, `ThemeProvider.tsx`, `TextInput`, `ActionSheet.tsx`, `vibrate.ts`, `spotifyImport.ts`, `useDraggable.ts`, `Track`, `SettingsScreen.tsx`, `perfFlags.ts`, `LyricsView.tsx`, `ThemeShelf.tsx`, `GlassLayer.tsx`, `soundcloudImport.ts`, `ytmusic.ts`, `NotificationsScreen.tsx`, `AppGateLock.tsx`, `getBrowseSession`, `cacheGet`, `toonCover.ts`, `LiveTabScreen.tsx`, `GenresStep.tsx`, `touchWatch.ts`, `FileCache`, `ref_react_native_reanimated`, `liquidEpoch.ts`, `HomeScreen`, `coverGradient.ts`, `coverTint.ts`, `loadFonts`, `zing.ts`, `ref_react_native_async_storage_async_storage`, `searchMusic`, `setAppIcon`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **Should `applog.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.05622489959839357 - nodes in this community are weakly interconnected._
- **Should `hapticTick` be split into smaller, more focused modules?**
  _Cohesion score 0.05527805527805528 - nodes in this community are weakly interconnected._