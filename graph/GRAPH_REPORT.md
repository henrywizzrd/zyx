# Graph Report - code  (2026-12-24)

## Corpus Check
- 346 files · ~466,243 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4471 nodes · 16218 edges · 156 communities (142 shown, 14 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 117 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- fxEngine.ts
- useT
- appIcons.ts
- HaloPlayer.tsx
- FloatingDock.tsx
- WrapScreen.tsx
- ThemeStudioScreen.tsx
- LogScreen.tsx
- AppleDock.tsx
- Tap
- CollectionScreen.tsx
- NowPlayingScreen.tsx
- LibraryScreen.tsx
- SearchScreen.tsx
- usePlayerPick
- PlayerProvider.tsx
- alex.ts
- ref_react_native
- MyCollectionScreen.tsx
- db.ts
- LoopPost.tsx
- BeachPlayer.tsx
- Text
- useTheme
- ThemeProvider.tsx
- SettingsScreen.tsx
- Flow.tsx
- 015_music_rooms.sql
- FireplacePlayer.tsx
- ActionSheet.tsx
- DeckSheet.tsx
- rooms.ts
- profile.ts
- VinylPlayer.tsx
- AccountDrawer.tsx
- SwipeBack.tsx
- cacheGet
- skin.ts
- log
- frames.ts
- Glass.tsx
- currentAccount
- ToonTile.tsx
- spotifyImport.ts
- kvSet
- community.ts
- ToonSnow.tsx
- public.profiles
- AlexMessage.tsx
- pages.tsx
- audioPlayer.ts
- skinMode
- PlayerTransition.tsx
- kvGet
- perfFlags.ts
- Popup.tsx
- Ambient.tsx
- ThemeShelf.tsx
- ref_react
- Cassette.tsx
- EditProfileScreen.tsx
- FollowRow.tsx
- downloads.ts
- PopKit.tsx
- ProfileHeroCard.tsx
- Globe.tsx
- LyricsView.tsx
- ytmusic.ts
- T.tsx
- RoomScreen.tsx
- soundcloudImport.ts
- EffectOverlay.tsx
- SupportScreen.tsx
- CreateRoomScreen.tsx
- ref_expo_vector_icons
- AlexScreen.tsx
- Alex.tsx
- images.ts
- ReactButton.tsx
- AppGateLock.tsx
- AvatarFrame.tsx
- Room.tsx
- GlassLayer.tsx
- HomeBento.tsx
- Nav.tsx
- sleepTimer.ts
- Reorderable.tsx
- LiveTabScreen.tsx
- getBrowseSession
- LeafCanvas
- trending-sync/index.ts
- QueueSheet.tsx
- collection.ts
- backdrop.tsx
- AuthScreen
- AppBackground.tsx
- SpaceLyrics.tsx
- lab-publish.js
- QrSheet.tsx
- RoomsPanel.tsx
- vibrate.ts
- GenresStep.tsx
- TicketPost.tsx
- social.ts
- FileCache
- public.note_player_wanted
- QrScanner.tsx
- player-cache.mjs
- CardDeck.tsx
- presence.ts
- touchWatch.ts
- liquidEpoch.ts
- 001_init.sql
- 020_notifications.sql
- ThemeTransition.tsx
- ProfileEditSheet.tsx
- MuseumScreen.tsx
- coverGradient.ts
- public
- CoverCropper.tsx
- LibraryView.tsx
- Sheet
- lyrics.ts
- loadFonts
- ref_fs
- zing.ts
- GlassLab.tsx
- ZyxDock
- walk
- ref_react_native_async_storage_async_storage
- android-signing.js
- supabase.ts
- leaves.ts
- android-release-tuning.js
- crashReports.ts
- lab-prune.js
- Ctx
- searchMusic
- VinylProps
- scenes.ts
- snowflakes.ts
- public.post_rows
- GlobeHandle
- Bridge
- build-number.js
- Confirm
- RoomTicket.tsx
- 007_trending.sql
- 014_donations.sql
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 371 edges
2. `useTheme()` - 309 edges
3. `Tap()` - 269 edges
4. `useT()` - 244 edges
5. `log()` - 166 edges
6. `SmartImage()` - 111 edges
7. `kvSet()` - 104 edges
8. `kvGet()` - 98 edges
9. `LibraryScreen()` - 93 edges
10. `useNav()` - 91 edges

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

## Communities (156 total, 14 thin omitted)

### Community 0 - "fxEngine.ts"
Cohesion: 0.04
Nodes (92): alone(), Api, applyEq(), applyMode(), Buf, bufferSource(), buildChain(), buildEq() (+84 more)

### Community 1 - "useT"
Cohesion: 0.05
Nodes (82): CardDeck(), HEADER_GAP, HEADER_H, regionLabel(), setSaved(), useDbVersion(), artistRefKey(), explore() (+74 more)

### Community 2 - "appIcons.ts"
Cohesion: 0.03
Nodes (24): APP_ICONS, AppIcon, appIconPending(), applyOnLeave(), currentAppIcon(), native, nativeIcon(), NativeIcons (+16 more)

### Community 3 - "HaloPlayer.tsx"
Cohesion: 0.06
Nodes (71): openAudioMode(), LyricsView(), DOTS, PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph() (+63 more)

### Community 4 - "FloatingDock.tsx"
Cohesion: 0.05
Nodes (62): DropPreview(), DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles, withAlpha() (+54 more)

### Community 5 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (74): artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf(), closeWrap(), Cloud() (+66 more)

### Community 7 - "ThemeStudioScreen.tsx"
Cohesion: 0.05
Nodes (63): GLASS_MATERIALS, GLASS_TYPES, GlassMaterial, LensMaterial, LensRim, flake(), ThemeArt(), Language (+55 more)

### Community 8 - "LogScreen.tsx"
Cohesion: 0.06
Nodes (61): DayMeta, dayOf(), fmtTime(), getDayLines(), getLog(), KEEP_DAYS, listLogDays(), LogLine (+53 more)

### Community 9 - "AppleDock.tsx"
Cohesion: 0.05
Nodes (55): AM, amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI() (+47 more)

### Community 10 - "Tap"
Cohesion: 0.07
Nodes (53): SmartImage(), ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles, MEDIA_W (+45 more)

### Community 11 - "CollectionScreen.tsx"
Cohesion: 0.08
Nodes (52): FadeBottom(), MaskedView, GlassScroll(), squareRadius(), RowDots(), openComposer(), StretchyBg(), styles (+44 more)

### Community 12 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (52): useSheetOpen(), useRenderProbe(), useBounce(), RestingPlayer(), cache, render(), VectorIcon(), VectorOp (+44 more)

### Community 13 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (48): PLANE_D, ProfileTab, openMyQr(), scanQr(), ReorderableScrollView(), dismissPublicSwitchNotice(), libSubs, onLibraryPlaylists() (+40 more)

### Community 14 - "SearchScreen.tsx"
Cohesion: 0.07
Nodes (49): AlexBubble(), play(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles (+41 more)

### Community 15 - "usePlayerPick"
Cohesion: 0.07
Nodes (46): readCovers(), Discover, HeroCard(), Item, loadTaste(), SearchDiscover(), styles, Tab (+38 more)

### Community 16 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (47): bigThumb(), alexReact(), getTaste(), setLastPlaySecs(), localUri(), isOnline(), listeners, PROBES (+39 more)

### Community 17 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 18 - "ref_react_native"
Cohesion: 0.06
Nodes (40): DeckKey(), Marks, Piece, Scale(), clean(), drop(), live(), nudge() (+32 more)

### Community 19 - "MyCollectionScreen.tsx"
Cohesion: 0.07
Nodes (44): Modal(), AttachPicker(), section(), composerListeners, entryToAttach(), myTracks(), styles, trackToAttach() (+36 more)

### Community 20 - "db.ts"
Cohesion: 0.08
Nodes (50): fetchSharedPlaylist(), addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, deletePlaylist(), getDownloadedTracks() (+42 more)

### Community 21 - "LoopPost.tsx"
Cohesion: 0.09
Nodes (44): useActionSheet(), cache, InlineComments(), InlineHandle, styles, BoldIcon(), BURST_IN, COUNT_IN (+36 more)

### Community 22 - "BeachPlayer.tsx"
Cohesion: 0.07
Nodes (39): usePlayerTransition(), Slider(), audio(), BeachScene, buildBeach(), band(), foamShape(), swellShape() (+31 more)

### Community 23 - "Text"
Cohesion: 0.09
Nodes (42): big(), empty(), Text(), AboutStep(), AGE_IDS, AGES, Chip(), JOBS (+34 more)

### Community 24 - "useTheme"
Cohesion: 0.11
Nodes (39): useContentInsets(), EditHome(), HomeResetButton(), useHomeReset(), Chevron(), Group(), GROUP_COLORS, PageHeader() (+31 more)

### Community 25 - "ThemeProvider.tsx"
Cohesion: 0.08
Nodes (44): hits, setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), themeBridge, ACCENT_IDS, ACCENTS (+36 more)

### Community 26 - "SettingsScreen.tsx"
Cohesion: 0.09
Nodes (36): ToonBadge(), EnterFrom, useRotateEnter(), DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini() (+28 more)

### Community 27 - "Flow.tsx"
Cohesion: 0.11
Nodes (41): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+33 more)

### Community 28 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 29 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (33): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+25 more)

### Community 30 - "ActionSheet.tsx"
Cohesion: 0.07
Nodes (33): ActionSheetProvider(), goArtist(), quick(), renderBody(), songActions(), Content, CustomBody, ExtraAction (+25 more)

### Community 31 - "DeckSheet.tsx"
Cohesion: 0.08
Nodes (40): DeckSheet(), press(), show(), solo(), Depth(), FADE, LabelStyle, SideButton() (+32 more)

### Community 32 - "rooms.ts"
Cohesion: 0.12
Nodes (41): myPosition(), RoomSync(), Sync(), Active, activeSubs, createRoom(), endLive(), entries (+33 more)

### Community 33 - "profile.ts"
Cohesion: 0.10
Nodes (37): sheet(), copyIntoApp(), deleteAppFile(), rebaseAppFile(), profile, checkNameTag(), CoverTone, CropRect (+29 more)

### Community 34 - "VinylPlayer.tsx"
Cohesion: 0.10
Nodes (38): markRender(), PlayerDots(), useVinylFlags(), useProgress(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen (+30 more)

### Community 35 - "AccountDrawer.tsx"
Cohesion: 0.08
Nodes (35): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+27 more)

### Community 36 - "SwipeBack.tsx"
Cohesion: 0.09
Nodes (35): release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M (+27 more)

### Community 37 - "cacheGet"
Cohesion: 0.10
Nodes (39): prefetchThumbs(), CHECKED(), HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor() (+31 more)

### Community 38 - "skin.ts"
Cohesion: 0.06
Nodes (31): HomeSwitcher(), pick(), circle, HEADER_SIDE, HeaderCircle(), MaskedView, ScrollEdge(), StatusVeil() (+23 more)

### Community 39 - "log"
Cohesion: 0.10
Nodes (37): open(), AppUpdater(), musicBusy(), stopMusic(), AFFECTED, installedNativeVersion(), UpdateNotice(), activeAt (+29 more)

### Community 40 - "frames.ts"
Cohesion: 0.05
Nodes (14): LayeredFrame, WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_FX, FRAME_IDS, FrameFx (+6 more)

### Community 41 - "Glass.tsx"
Cohesion: 0.09
Nodes (34): AG, AppleGlass(), EDGE, GlassFill(), GlassInsideCtx, GlassNowCtx, hasIosDockGlass, LG (+26 more)

### Community 42 - "currentAccount"
Cohesion: 0.09
Nodes (36): add(), currentAccount(), setFollow(), setPlaylistPublic(), fetchNotifications(), markAllRead(), Noti, NotiKind (+28 more)

### Community 43 - "ToonTile.tsx"
Cohesion: 0.08
Nodes (33): thumbCandidates(), ToonBlock(), TOON_GAP, ToonFill(), ToonTile(), tile(), build(), CoverTint (+25 more)

### Community 44 - "spotifyImport.ts"
Cohesion: 0.09
Nodes (36): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+28 more)

### Community 45 - "kvSet"
Cohesion: 0.13
Nodes (34): noteJank(), AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE (+26 more)

### Community 46 - "community.ts"
Cohesion: 0.10
Nodes (33): CommentsPopup(), load(), remove(), send(), styles, like(), load(), row() (+25 more)

### Community 47 - "ToonSnow.tsx"
Cohesion: 0.09
Nodes (32): FallingFlake, FallingSnow(), Flake(), LAYERS, rng(), SnowCap, snowCapPath(), styles (+24 more)

### Community 48 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 49 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (31): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+23 more)

### Community 50 - "pages.tsx"
Cohesion: 0.09
Nodes (31): APath, Band, Bands(), clock(), EqPage(), FadePage(), FOOT_H, HallPage() (+23 more)

### Community 51 - "audioPlayer.ts"
Cohesion: 0.11
Nodes (24): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys, releaseForReload() (+16 more)

### Community 52 - "skinMode"
Cohesion: 0.11
Nodes (27): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, countLiveBlur(), FRESH (+19 more)

### Community 53 - "PlayerTransition.tsx"
Cohesion: 0.08
Nodes (25): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), HeavyContext, LIGHT_OPEN, ActiveContext (+17 more)

### Community 54 - "kvGet"
Cohesion: 0.10
Nodes (30): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, OFFICE, saved() (+22 more)

### Community 55 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 56 - "Popup.tsx"
Cohesion: 0.13
Nodes (27): headerOf(), renderHead(), CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker() (+19 more)

### Community 57 - "Ambient.tsx"
Cohesion: 0.09
Nodes (27): AURORA_BANDS, clockBase, PETAL_COLORS, RunningContext, sharedClock, Sheet, sheetCache, SHOWER_LEVELS (+19 more)

### Community 58 - "ThemeShelf.tsx"
Cohesion: 0.09
Nodes (13): Ask, beforeGlass(), GlassWarningHost(), memoryGb(), open(), PICKS, Sheet(), shouldWarn() (+5 more)

### Community 59 - "ref_react"
Cohesion: 0.11
Nodes (18): BackdropBlur(), useGlassLayer(), getEffect(), Lens(), lensAvailable(), PEAK, LensLook, lensPeak() (+10 more)

### Community 60 - "Cassette.tsx"
Cohesion: 0.10
Nodes (21): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+13 more)

### Community 61 - "EditProfileScreen.tsx"
Cohesion: 0.14
Nodes (25): AvatarFrame(), Count(), DOT_RED(), DotMark(), useFrame(), BORDER_COLORS, RingAvatar(), StreakAvatar() (+17 more)

### Community 62 - "FollowRow.tsx"
Cohesion: 0.14
Nodes (26): FollowRow, Person, PersonPopup(), styles, feedKey(), rankPage(), score(), useFeed() (+18 more)

### Community 63 - "downloads.ts"
Cohesion: 0.14
Nodes (29): getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey(), dir() (+21 more)

### Community 64 - "PopKit.tsx"
Cohesion: 0.14
Nodes (24): alpha(), AVATAR_COLORS, CloseIcon(), colorFor(), CoverBox(), FloatPopup(), PopCard(), inner() (+16 more)

### Community 65 - "ProfileHeroCard.tsx"
Cohesion: 0.12
Nodes (24): SwayLayer(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+16 more)

### Community 66 - "Globe.tsx"
Cohesion: 0.14
Nodes (16): fx(), Globe, Props, RECTS, GlobeTexture, hsl(), hueOf(), TEX_SCALE (+8 more)

### Community 67 - "LyricsView.tsx"
Cohesion: 0.12
Nodes (27): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsProps (+19 more)

### Community 68 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 69 - "T.tsx"
Cohesion: 0.12
Nodes (19): RAIL_W, styles, face(), DOT_D, DOT_L, DotPal, styles, Vinyl() (+11 more)

### Community 70 - "RoomScreen.tsx"
Cohesion: 0.12
Nodes (22): landDockStrip(), hostControl(), RoomMember, CoverRing(), ENDS, fmtTime(), HostQueue(), ListenerPlaylist() (+14 more)

### Community 71 - "soundcloudImport.ts"
Cohesion: 0.13
Nodes (24): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), matchUpload() (+16 more)

### Community 72 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 73 - "SupportScreen.tsx"
Cohesion: 0.13
Nodes (19): build(), Donation, fetchFunding(), Funding, Milestone, num(), opt(), readFundingCache() (+11 more)

### Community 74 - "CreateRoomScreen.tsx"
Cohesion: 0.15
Nodes (20): CreateRoomPopup(), label(), toggle(), myPlaylists(), canCopy(), copyText(), Digit(), RollingNumber() (+12 more)

### Community 75 - "ref_expo_vector_icons"
Cohesion: 0.18
Nodes (18): Cover(), FollowerStack(), styles, Grey(), GreyBox(), greyOn(), Image(), styles (+10 more)

### Community 76 - "AlexScreen.tsx"
Cohesion: 0.12
Nodes (20): AlexChoice(), AlexLive(), ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, alexGlow(), alexLayers() (+12 more)

### Community 77 - "Alex.tsx"
Cohesion: 0.14
Nodes (17): Alex(), EYES_FX, HOLD, Alex2D, AlexPixel, EYES, Face, faceOf() (+9 more)

### Community 78 - "images.ts"
Cohesion: 0.16
Nodes (17): pickRoomFile(), pickRoomPhoto(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), pickProfileImage() (+9 more)

### Community 79 - "ReactButton.tsx"
Cohesion: 0.17
Nodes (18): PopButton(), Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu() (+10 more)

### Community 80 - "AppGateLock.tsx"
Cohesion: 0.17
Nodes (17): AppGateLock(), styles, appBuildNumber(), channelName(), check(), GateState, getState(), listeners (+9 more)

### Community 81 - "AvatarFrame.tsx"
Cohesion: 0.19
Nodes (20): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+12 more)

### Community 82 - "Room.tsx"
Cohesion: 0.19
Nodes (20): AG, APath, back(), floor(), isHex(), Mic, mix(), n1() (+12 more)

### Community 83 - "GlassLayer.tsx"
Cohesion: 0.14
Nodes (16): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+8 more)

### Community 84 - "HomeBento.tsx"
Cohesion: 0.19
Nodes (18): HOME_TAB_ORDER, HomeBento, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS, TabTile() (+10 more)

### Community 85 - "Nav.tsx"
Cohesion: 0.11
Nodes (17): tabBtn(), getListenStats(), ArtistPage, CollectionPage, GenrePage, NavContext, NavValue, SectionKind (+9 more)

### Community 86 - "sleepTimer.ts"
Cohesion: 0.21
Nodes (18): at(), SleepPage(), liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer(), emit(), getSleepTimer() (+10 more)

### Community 87 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 88 - "LiveTabScreen.tsx"
Cohesion: 0.16
Nodes (17): MomentsSection(), open(), Bone(), Pulse(), RowBones(), Room, ClosedSign(), cover() (+9 more)

### Community 89 - "getBrowseSession"
Cohesion: 0.17
Nodes (20): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getCollection(), getExploreShelves() (+12 more)

### Community 90 - "LeafCanvas"
Cohesion: 0.28
Nodes (20): AmbientEffect(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), getStarSprites(), Layer(), LeafCanvas(), MeteorShower() (+12 more)

### Community 91 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 92 - "QueueSheet.tsx"
Cohesion: 0.13
Nodes (14): AudioModeHost(), closed(), DarkGlass(), setShown(), subs, useShown(), useHeavyReady(), openListeners (+6 more)

### Community 93 - "collection.ts"
Cohesion: 0.15
Nodes (15): collectionBridge, buildPlaces(), collectionCount(), CollectionList, CollectionSong, getCollection(), read(), removeFromCollection() (+7 more)

### Community 94 - "backdrop.tsx"
Cohesion: 0.19
Nodes (14): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+6 more)

### Community 95 - "AuthScreen"
Cohesion: 0.19
Nodes (19): cleanUsername(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field(), forgot() (+11 more)

### Community 96 - "AppBackground.tsx"
Cohesion: 0.21
Nodes (11): DrawerPush(), AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground() (+3 more)

### Community 97 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 98 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 99 - "QrSheet.tsx"
Cohesion: 0.15
Nodes (9): PopGrab(), PopupSheet(), close(), leave(), swiped(), QrCard(), QrSheetHost(), subs (+1 more)

### Community 100 - "RoomsPanel.tsx"
Cohesion: 0.23
Nodes (14): Avatar(), fmtCount(), HostChip(), LiveArt(), LiveBadge(), liveFor(), RoomCard(), roomCover() (+6 more)

### Community 101 - "vibrate.ts"
Cohesion: 0.16
Nodes (14): create(), longPress(), send(), follow(), open(), apply(), impactAsync(), ImpactFeedbackStyle (+6 more)

### Community 102 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 103 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 104 - "social.ts"
Cohesion: 0.29
Nodes (14): AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX, readPosts() (+6 more)

### Community 105 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 106 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 107 - "QrScanner.tsx"
Cohesion: 0.16
Nodes (10): Cam, cam(), QrScannerHost(), Scanner(), add(), btn(), styles, subs (+2 more)

### Community 108 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 109 - "CardDeck.tsx"
Cohesion: 0.19
Nodes (11): BlurView(), Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), Props (+3 more)

### Community 110 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 111 - "touchWatch.ts"
Cohesion: 0.16
Nodes (14): look(), changed(), down, lift(), onHomeBar(), Point, rootTouch, since (+6 more)

### Community 112 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 113 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 114 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 115 - "ThemeTransition.tsx"
Cohesion: 0.17
Nodes (9): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext (+1 more)

### Community 116 - "ProfileEditSheet.tsx"
Cohesion: 0.24
Nodes (10): popupFill(), cleanTag(), ProfileEditSheet(), styles, RoomCoverPicker(), close(), fromFile(), fromPhone() (+2 more)

### Community 117 - "MuseumScreen.tsx"
Cohesion: 0.27
Nodes (12): getListeningStreak(), getMuseumMonth(), capKey(), dayKey(), MuseumScreen(), cell(), fmtMin(), glassBtn() (+4 more)

### Community 118 - "coverGradient.ts"
Cohesion: 0.28
Nodes (11): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), gradientOf(), palette() (+3 more)

### Community 119 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 120 - "CoverCropper.tsx"
Cohesion: 0.20
Nodes (8): clamp(), CoverCropper(), band(), done(), draw(), CropRect, SPRING, styles

### Community 121 - "LibraryView.tsx"
Cohesion: 0.25
Nodes (10): PopLook, PopSwitch(), PopWords(), Box, Cell(), LibraryViewBody(), place(), Sort (+2 more)

### Community 122 - "Sheet"
Cohesion: 0.18
Nodes (5): MaskedView, Sheet(), row(), seg(), usePlayerPickLater()

### Community 123 - "lyrics.ts"
Cohesion: 0.29
Nodes (9): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, parseLrc(), Status (+1 more)

### Community 125 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 126 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 127 - "GlassLab.tsx"
Cohesion: 0.33
Nodes (9): liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest() (+1 more)

### Community 128 - "ZyxDock"
Cohesion: 0.24
Nodes (6): ZyxDock(), goSearch(), onBubbleHold(), onBubblePress(), openPlayer(), squish()

### Community 129 - "walk"
Cohesion: 0.24
Nodes (8): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), rawShelves(), walk(), txt()

### Community 130 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 131 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 132 - "supabase.ts"
Cohesion: 0.39
Nodes (7): supabase, COVERS(), coverUrl(), HASHES(), hashOf(), sb(), syncSharedPlaylists()

### Community 133 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 134 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 135 - "crashReports.ts"
Cohesion: 0.32
Nodes (5): crashReportsOn(), setCrashReports(), subs, useCrashReports(), initSentry()

### Community 136 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 138 - "searchMusic"
Cohesion: 0.43
Nodes (6): allButOne(), collect(), searchFiltered(), searchMusic(), searchOnce(), topCard()

### Community 140 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 141 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 142 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 145 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 148 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 149 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **14 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `useTheme()` connect `useTheme` to `useT`, `appIcons.ts`, `HaloPlayer.tsx`, `FloatingDock.tsx`, `WrapScreen.tsx`, `ThemeStudioScreen.tsx`, `LogScreen.tsx`, `AppleDock.tsx`, `Tap`, `CollectionScreen.tsx`, `NowPlayingScreen.tsx`, `LibraryScreen.tsx`, `SearchScreen.tsx`, `usePlayerPick`, `PlayerProvider.tsx`, `ref_react_native`, `MyCollectionScreen.tsx`, `db.ts`, `LoopPost.tsx`, `Text`, `ThemeProvider.tsx`, `SettingsScreen.tsx`, `Flow.tsx`, `ActionSheet.tsx`, `DeckSheet.tsx`, `AccountDrawer.tsx`, `SwipeBack.tsx`, `skin.ts`, `Glass.tsx`, `currentAccount`, `community.ts`, `AlexMessage.tsx`, `PlayerTransition.tsx`, `kvGet`, `Popup.tsx`, `Ambient.tsx`, `ThemeShelf.tsx`, `ref_react`, `EditProfileScreen.tsx`, `FollowRow.tsx`, `PopKit.tsx`, `ProfileHeroCard.tsx`, `T.tsx`, `RoomScreen.tsx`, `SupportScreen.tsx`, `CreateRoomScreen.tsx`, `ref_expo_vector_icons`, `AlexScreen.tsx`, `ReactButton.tsx`, `AppGateLock.tsx`, `HomeBento.tsx`, `Nav.tsx`, `Reorderable.tsx`, `LiveTabScreen.tsx`, `LeafCanvas`, `QueueSheet.tsx`, `collection.ts`, `backdrop.tsx`, `AppBackground.tsx`, `RoomsPanel.tsx`, `TicketPost.tsx`, `QrScanner.tsx`, `CardDeck.tsx`, `ThemeTransition.tsx`, `ProfileEditSheet.tsx`, `MuseumScreen.tsx`, `CoverCropper.tsx`, `Sheet`, `ZyxDock`, `RoomTicket.tsx`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `fxEngine.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.043202668890742285 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `useT`, `appIcons.ts`, `HaloPlayer.tsx`, `FloatingDock.tsx`, `ThemeStudioScreen.tsx`, `LogScreen.tsx`, `AppleDock.tsx`, `Tap`, `CollectionScreen.tsx`, `NowPlayingScreen.tsx`, `LibraryScreen.tsx`, `SearchScreen.tsx`, `usePlayerPick`, `ref_react_native`, `MyCollectionScreen.tsx`, `db.ts`, `LoopPost.tsx`, `BeachPlayer.tsx`, `useTheme`, `SettingsScreen.tsx`, `Flow.tsx`, `FireplacePlayer.tsx`, `ActionSheet.tsx`, `DeckSheet.tsx`, `VinylPlayer.tsx`, `AccountDrawer.tsx`, `skin.ts`, `Glass.tsx`, `currentAccount`, `ToonTile.tsx`, `kvSet`, `community.ts`, `ToonSnow.tsx`, `AlexMessage.tsx`, `pages.tsx`, `kvGet`, `perfFlags.ts`, `Popup.tsx`, `ThemeShelf.tsx`, `Cassette.tsx`, `EditProfileScreen.tsx`, `FollowRow.tsx`, `PopKit.tsx`, `ProfileHeroCard.tsx`, `LyricsView.tsx`, `T.tsx`, `RoomScreen.tsx`, `SupportScreen.tsx`, `CreateRoomScreen.tsx`, `ref_expo_vector_icons`, `AlexScreen.tsx`, `ReactButton.tsx`, `AppGateLock.tsx`, `HomeBento.tsx`, `Nav.tsx`, `sleepTimer.ts`, `LiveTabScreen.tsx`, `QueueSheet.tsx`, `collection.ts`, `AuthScreen`, `SpaceLyrics.tsx`, `RoomsPanel.tsx`, `GenresStep.tsx`, `TicketPost.tsx`, `QrScanner.tsx`, `CardDeck.tsx`, `ProfileEditSheet.tsx`, `MuseumScreen.tsx`, `CoverCropper.tsx`, `LibraryView.tsx`, `Sheet`, `GlassLab.tsx`, `ZyxDock`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `useT` be split into smaller, more focused modules?**
  _Cohesion score 0.054553264604811 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `fxEngine.ts`, `useT`, `appIcons.ts`, `FloatingDock.tsx`, `WrapScreen.tsx`, `LogScreen.tsx`, `NowPlayingScreen.tsx`, `LibraryScreen.tsx`, `SearchScreen.tsx`, `PlayerProvider.tsx`, `db.ts`, `Text`, `useTheme`, `ThemeProvider.tsx`, `ActionSheet.tsx`, `DeckSheet.tsx`, `rooms.ts`, `VinylPlayer.tsx`, `SwipeBack.tsx`, `cacheGet`, `Glass.tsx`, `currentAccount`, `ToonTile.tsx`, `spotifyImport.ts`, `kvSet`, `AlexMessage.tsx`, `kvGet`, `perfFlags.ts`, `ThemeShelf.tsx`, `downloads.ts`, `ytmusic.ts`, `T.tsx`, `soundcloudImport.ts`, `SupportScreen.tsx`, `CreateRoomScreen.tsx`, `ref_expo_vector_icons`, `AppGateLock.tsx`, `GlassLayer.tsx`, `LiveTabScreen.tsx`, `getBrowseSession`, `QrSheet.tsx`, `GenresStep.tsx`, `FileCache`, `touchWatch.ts`, `liquidEpoch.ts`, `coverGradient.ts`, `loadFonts`, `zing.ts`, `ref_react_native_async_storage_async_storage`, `searchMusic`?**
  _High betweenness centrality (0.046) - this node is a cross-community bridge._
- **Should `appIcons.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.031736702909197764 - nodes in this community are weakly interconnected._
- **Should `HaloPlayer.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.058416139716952725 - nodes in this community are weakly interconnected._