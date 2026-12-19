# Graph Report - code  (2026-12-19)

## Corpus Check
- 300 files · ~373,895 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 3487 nodes · 12690 edges · 134 communities (120 shown, 14 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 73 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- NowPlayingScreen.tsx
- AppleDock.tsx
- ref_react
- MyCollectionScreen.tsx
- appIcons.ts
- useTheme
- Glass.tsx
- fxEngine.ts
- SearchScreen.tsx
- FloatingDock.tsx
- alex.ts
- Tap
- LyricsView.tsx
- LibraryScreen.tsx
- db.ts
- useT
- rooms.ts
- Ambient.tsx
- EditProfileScreen.tsx
- VinylPlayer.tsx
- AudioModeSheet.tsx
- ActionSheet.tsx
- log
- usePlayerPick
- kvSet
- SwipeBack.tsx
- frames.ts
- PlayerTransition.tsx
- QrSheet.tsx
- CreateRoomScreen.tsx
- PlayerProvider.tsx
- PostCard.tsx
- backdrop.tsx
- CollectionScreen.tsx
- LoopPost.tsx
- currentAccount
- AccountDrawer.tsx
- AlexMessage.tsx
- LogScreen.tsx
- EffectOverlay.tsx
- profile.ts
- PopKit.tsx
- perfFlags.ts
- spotifyImport.ts
- LookStep.tsx
- audioPlayer.ts
- community.ts
- downloads.ts
- auth.ts
- UserScreen.tsx
- ProfileHeroCard.tsx
- ThemeProvider.tsx
- Text
- deviceReport.ts
- types.ts
- AdminScreen.tsx
- NotificationsScreen.tsx
- ThemeStudioScreen.tsx
- AvatarFrame.tsx
- ytmusic.ts
- SettingsScreen.tsx
- SupportScreen.tsx
- fonts.ts
- mock.ts
- ref_react_native_reanimated
- useContentInsets
- FrostFill
- ReactButton.tsx
- getPlaylists
- ThemeTransition.tsx
- appGate.ts
- Reorderable.tsx
- SpaceLyrics.tsx
- trending-sync/index.ts
- sleepTimer.ts
- i18n/index.ts
- AuthScreen
- HomeBento.tsx
- Flow.tsx
- Alex.tsx
- alexBrain.ts
- AppBackground.tsx
- GenresStep.tsx
- LiveTabScreen.tsx
- player-cache.mjs
- ref_react_native_safe_area_context
- presence.ts
- blackbox.ts
- cacheGet
- RoomScreen.tsx
- recommend.ts
- lab-publish.js
- ref_react_native_async_storage_async_storage
- coverTint.ts
- AlexScreen.tsx
- RoomCoverPicker
- lastThumb
- AlexFlat.tsx
- GenreScreen.tsx
- AppIconScreen
- liquidEpoch.ts
- getBrowseSession
- Nav.tsx
- ref_fs
- images.ts
- android-signing.js
- library.ts
- FileCache
- walk
- ocean.ts
- loadFonts
- android-release-tuning.js
- CoverCropper
- DetentSlider
- lab-prune.js
- alexEyes.ts
- FxSource
- VinylProps
- scenes.ts
- snowflakes.ts
- smokeTones.ts
- isLightBg
- Deck
- Bridge
- build-number.js
- Props
- RoomTicket.tsx
- Props
- fxClock.ts
- NativeIcons
- polyfills.ts
- lazyScreen.tsx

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
- `release()` --indirect_call--> `hapticSnap()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/haptics.ts

## Import Cycles
- 2-file cycle: `src/components/AccountDrawer.tsx -> src/components/StreakAvatar.tsx -> src/components/AccountDrawer.tsx`
- 2-file cycle: `src/theme/ThemeProvider.tsx -> src/theme/fonts.ts -> src/theme/ThemeProvider.tsx`
- 2-file cycle: `src/data/applog.ts -> src/data/blackbox.ts -> src/data/applog.ts`
- 2-file cycle: `src/components/AppleDock.tsx -> src/components/FloatingDock.tsx -> src/components/AppleDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/TabIcon.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/FloatingDock.tsx -> src/components/ZyxDock.tsx -> src/components/FloatingDock.tsx`
- 2-file cycle: `src/components/glass/GlassLayer.tsx -> src/components/glass/Lens.tsx -> src/components/glass/GlassLayer.tsx`
- 3-file cycle: `src/components/ActionSheet.tsx -> src/components/PostComposer.tsx -> src/components/PostCard.tsx -> src/components/ActionSheet.tsx`

## Communities (134 total, 14 thin omitted)

### Community 0 - "NowPlayingScreen.tsx"
Cohesion: 0.04
Nodes (75): useSheetOpen(), Cover(), useRenderProbe(), LyricsView(), CloseZone(), usePlayerTransition(), QueueSheet(), row() (+67 more)

### Community 1 - "AppleDock.tsx"
Cohesion: 0.04
Nodes (66): AM, amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI() (+58 more)

### Community 3 - "ref_react"
Cohesion: 0.06
Nodes (37): CenterItem, styles, styles, ARTIST_W, styles, Props, SPRING, styles (+29 more)

### Community 4 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (47): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+39 more)

### Community 5 - "appIcons.ts"
Cohesion: 0.03
Nodes (11): APP_ICONS, AppIcon, native, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES (+3 more)

### Community 6 - "useTheme"
Cohesion: 0.07
Nodes (51): HomeSwitcher(), Prof(), EdgeFade(), HeroPager(), MediaCard(), MomentsSection(), ScrollEdge(), TabHeader() (+43 more)

### Community 7 - "Glass.tsx"
Cohesion: 0.06
Nodes (53): BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin(), Zzz() (+45 more)

### Community 8 - "fxEngine.ts"
Cohesion: 0.07
Nodes (56): AppUpdater(), musicBusy(), stopMusic(), audio(), Api, applyMode(), Buf, bufferSource() (+48 more)

### Community 9 - "SearchScreen.tsx"
Cohesion: 0.06
Nodes (51): useDockCollapse(), useGlass(), useFrame(), Discover, DiscoverGrid(), DiscoverSide(), HeroCard(), Item (+43 more)

### Community 10 - "FloatingDock.tsx"
Cohesion: 0.06
Nodes (50): DropPreview(), DockIcon(), FloatingDock(), ICONS, Origin, styles, withAlpha(), clamp() (+42 more)

### Community 11 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 12 - "Tap"
Cohesion: 0.08
Nodes (45): SmartImage(), GlassScroll(), ArtistCard(), DeckItem, PickCard(), coverEdge(), onImagePill(), onImageText() (+37 more)

### Community 13 - "LyricsView.tsx"
Cohesion: 0.08
Nodes (43): markRender(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+35 more)

### Community 14 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (36): PLANE_D, FollowerStack(), ProfileTab, openMyQr(), ReorderableScrollView(), HEADER_GAP, HEADER_H, sheet() (+28 more)

### Community 15 - "db.ts"
Cohesion: 0.09
Nodes (41): addToPlaylist(), changed(), ContextKind, DB, deletePlaylist(), exportLibrary(), getHoursThisMonth(), getListeningStreak() (+33 more)

### Community 16 - "useT"
Cohesion: 0.11
Nodes (39): useActionSheet(), AlexBubble(), CardDeck(), useOpenAttachment(), HostChip(), getMuseumDay(), isSaved(), setSaved() (+31 more)

### Community 17 - "rooms.ts"
Cohesion: 0.12
Nodes (40): myPosition(), RoomSync(), Sync(), Active, activeSubs, createRoom(), endLive(), entries (+32 more)

### Community 18 - "Ambient.tsx"
Cohesion: 0.13
Nodes (40): useScreenSize(), AmbientEffect(), AURORA_BANDS, AuroraRibbons(), bakeSheet(), clockBase, CoffeeBeans(), getStarSprites() (+32 more)

### Community 19 - "EditProfileScreen.tsx"
Cohesion: 0.12
Nodes (37): openAccountDrawer(), Alex(), AvatarFrame(), Count(), DOT_RED(), ProfileHeroCard(), BORDER_COLORS, RingAvatar() (+29 more)

### Community 20 - "VinylPlayer.tsx"
Cohesion: 0.10
Nodes (36): useBounce(), vinylArt, AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder (+28 more)

### Community 21 - "AudioModeSheet.tsx"
Cohesion: 0.10
Nodes (34): Airplay, airplay(), AudioModeHost(), DarkGlass(), openAudioMode(), OutputChip(), Piece(), PRESETS (+26 more)

### Community 22 - "ActionSheet.tsx"
Cohesion: 0.07
Nodes (27): ActionRow(), ActionSheetProvider(), goArtist(), renderBody(), songActions(), titleBar(), BentoTile(), ChipsRow() (+19 more)

### Community 23 - "log"
Cohesion: 0.11
Nodes (35): open(), open(), AFFECTED, installedNativeVersion(), UpdateNotice(), activeAt, blackBox(), checkFrameLoop() (+27 more)

### Community 24 - "usePlayerPick"
Cohesion: 0.09
Nodes (30): play(), PlayerItem(), SearchFocus(), styles, useStretchScroll(), getTopArtists(), ArtistRef, charts() (+22 more)

### Community 25 - "kvSet"
Cohesion: 0.11
Nodes (34): pickMessage(), hits, noteJank(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation (+26 more)

### Community 26 - "SwipeBack.tsx"
Cohesion: 0.09
Nodes (30): release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M (+22 more)

### Community 27 - "frames.ts"
Cohesion: 0.05
Nodes (11): LayeredCard, WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FREE_FRAMES (+3 more)

### Community 28 - "PlayerTransition.tsx"
Cohesion: 0.07
Nodes (27): BackdropBlur(), Freeze(), Pending, Suspender(), ArtSlab(), GlassInside(), MaskedView, NoLens() (+19 more)

### Community 29 - "QrSheet.tsx"
Cohesion: 0.07
Nodes (25): Cam, cam(), QrScannerHost(), Scanner(), add(), btn(), styles, subs (+17 more)

### Community 30 - "CreateRoomScreen.tsx"
Cohesion: 0.12
Nodes (27): CreateRoomPopup(), create(), label(), myPlaylists(), canCopy(), copyText(), PopInput(), fmtCount() (+19 more)

### Community 31 - "PlayerProvider.tsx"
Cohesion: 0.09
Nodes (31): bigThumb(), bgStats, localUri(), checkNetwork(), isOnline(), listeners, schedule(), set() (+23 more)

### Community 32 - "PostCard.tsx"
Cohesion: 0.10
Nodes (29): AttachmentCard(), AttachThumb(), PostCard(), comment(), openPost(), styles, withAlpha(), ActionBox() (+21 more)

### Community 33 - "backdrop.tsx"
Cohesion: 0.10
Nodes (25): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, accentOf() (+17 more)

### Community 34 - "CollectionScreen.tsx"
Cohesion: 0.10
Nodes (30): FadeBottom(), MaskedView, DotMark(), StretchyBg(), findSharedPlaylist(), getPlaylist(), setPlaylistCover(), setPlaylistPublic() (+22 more)

### Community 35 - "LoopPost.tsx"
Cohesion: 0.10
Nodes (30): cache, InlineComments(), like(), load(), row(), send(), InlineHandle, styles (+22 more)

### Community 36 - "currentAccount"
Cohesion: 0.12
Nodes (30): AttachPicker(), row(), section(), tabBtn(), ComposerHost(), composerListeners, entryToAttach(), PostComposer() (+22 more)

### Community 37 - "AccountDrawer.tsx"
Cohesion: 0.09
Nodes (24): AccountDrawer(), close(), go(), tile(), styles, subs, CenterMenu(), CountryPicker() (+16 more)

### Community 38 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (31): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+23 more)

### Community 39 - "LogScreen.tsx"
Cohesion: 0.08
Nodes (28): KEEP_DAYS, LogTag, useLog(), isStableBuild(), copyDay(), ALL_ON, Flags, flags (+20 more)

### Community 40 - "EffectOverlay.tsx"
Cohesion: 0.12
Nodes (30): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+22 more)

### Community 41 - "profile.ts"
Cohesion: 0.15
Nodes (29): copyIntoApp(), deleteAppFile(), rebaseAppFile(), CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile() (+21 more)

### Community 42 - "PopKit.tsx"
Cohesion: 0.12
Nodes (29): alpha(), Avatar(), AVATAR_COLORS, CloseIcon(), colorFor(), CoverBox(), Digit(), FloatPopup() (+21 more)

### Community 43 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 44 - "spotifyImport.ts"
Cohesion: 0.09
Nodes (32): Cached, cachedList(), core(), FALLBACK, fetchEmbed(), fetchRest(), fetchSpotifyList(), fromEmbed() (+24 more)

### Community 45 - "LookStep.tsx"
Cohesion: 0.12
Nodes (25): H, h(), hapticTick(), AboutStep(), AGE_IDS, AGES, Chip(), JOBS (+17 more)

### Community 46 - "audioPlayer.ts"
Cohesion: 0.11
Nodes (22): applyVolume(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys, releaseForReload() (+14 more)

### Community 47 - "community.ts"
Cohesion: 0.13
Nodes (28): CommentsPopup(), load(), remove(), send(), styles, onCode(), find(), addComment() (+20 more)

### Community 48 - "downloads.ts"
Cohesion: 0.12
Nodes (29): getDownloads(), Batch, batches, batchOf(), busy, cancelBatch(), dir(), download() (+21 more)

### Community 49 - "auth.ts"
Cohesion: 0.17
Nodes (27): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+19 more)

### Community 50 - "UserScreen.tsx"
Cohesion: 0.14
Nodes (25): FollowRow, Person, PersonPopup(), styles, feedKey(), rankPage(), score(), useFeed() (+17 more)

### Community 51 - "ProfileHeroCard.tsx"
Cohesion: 0.12
Nodes (23): SwayLayer(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+15 more)

### Community 52 - "ThemeProvider.tsx"
Cohesion: 0.12
Nodes (27): setAutoLensHandler(), setAutoLensState(), noteOrientation(), deviceCountry(), deviceTrendingRegion(), SUPPORTED, popSystemTheme(), setPopMode() (+19 more)

### Community 53 - "Text"
Cohesion: 0.13
Nodes (26): liquidGlassModule, empty(), tabBtn(), Text(), Btn(), Busy(), Card(), CroppedGlass() (+18 more)

### Community 54 - "deviceReport.ts"
Cohesion: 0.15
Nodes (20): DayMeta, getDayLines(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), DayHealth, installDeviceReport() (+12 more)

### Community 55 - "types.ts"
Cohesion: 0.11
Nodes (25): GLASS_MATERIALS, GLASS_TYPES, GlassMaterial, LensLook, LensMaterial, lensPeak(), LensRim, PopSettings (+17 more)

### Community 56 - "AdminScreen.tsx"
Cohesion: 0.13
Nodes (23): SQUIRCLE, getListenStats(), useEntered(), AdminDeviceScreen(), ask(), view(), AdminScreen(), ago() (+15 more)

### Community 57 - "NotificationsScreen.tsx"
Cohesion: 0.12
Nodes (24): alpha(), SegmentSwitch(), fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb() (+16 more)

### Community 58 - "ThemeStudioScreen.tsx"
Cohesion: 0.10
Nodes (21): NEON_COLORS, rgbHex(), styles, ToneChip(), useThrottle(), POP_DARK, POP_LINE_WIDTH, POP_LINES (+13 more)

### Community 59 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (24): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+16 more)

### Community 60 - "ytmusic.ts"
Cohesion: 0.09
Nodes (22): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+14 more)

### Community 61 - "SettingsScreen.tsx"
Cohesion: 0.15
Nodes (18): cleanTag(), ProfileEditSheet(), EnterFrom, useRotateEnter(), SplitPane(), useSession(), checkNameTag(), useProfileSyncError() (+10 more)

### Community 62 - "SupportScreen.tsx"
Cohesion: 0.14
Nodes (18): build(), Donation, fetchFunding(), Funding, Milestone, num(), opt(), readFundingCache() (+10 more)

### Community 63 - "fonts.ts"
Cohesion: 0.12
Nodes (17): face(), OB, styles, Vinyl(), NeedleStep(), afterLanding(), styles, CONDENSED_FONT (+9 more)

### Community 64 - "mock.ts"
Cohesion: 0.10
Nodes (20): fetchSharedPlaylist(), ListenStats, Taste, followers, genres, Item, madeForYou, newReleases (+12 more)

### Community 65 - "ref_react_native_reanimated"
Cohesion: 0.14
Nodes (14): Ctx, GlassLayer(), LAYER_SLOTS, LayerCtx, LayerSlot, useGlassLayer(), getEffect(), getLensEffect (+6 more)

### Community 66 - "useContentInsets"
Cohesion: 0.26
Nodes (16): useContentInsets(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), Seg(), styles (+8 more)

### Community 67 - "FrostFill"
Cohesion: 0.16
Nodes (20): FrostFill(), DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview(), ProfileHero() (+12 more)

### Community 68 - "ReactButton.tsx"
Cohesion: 0.17
Nodes (17): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+9 more)

### Community 69 - "getPlaylists"
Cohesion: 0.16
Nodes (18): myTracks(), playlistItems(), songItems(), createPlaylist(), getLikedTracks(), getPlaylists(), getPlaylistTracks(), newId() (+10 more)

### Community 70 - "ThemeTransition.tsx"
Cohesion: 0.11
Nodes (16): flake(), ThemeArt(), face(), defaultTheme, ThemeEffect, AMBIENT_PRESETS, AmbientPresetId, PRESET_ORDER (+8 more)

### Community 71 - "appGate.ts"
Cohesion: 0.18
Nodes (17): supabase, AppGateLock(), styles, appBuildNumber(), channelName(), check(), GateState, getState() (+9 more)

### Community 72 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 73 - "SpaceLyrics.tsx"
Cohesion: 0.20
Nodes (18): readTime(), build(), Data, FONT, IDENT, Letter(), mul(), rnd() (+10 more)

### Community 74 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 75 - "sleepTimer.ts"
Cohesion: 0.21
Nodes (16): ExtraAction, close(), pickSleep(), PRESETS, useSleepTimerSheet(), cancelSleepTimer(), emit(), getSleepTimer() (+8 more)

### Community 76 - "i18n/index.ts"
Cohesion: 0.15
Nodes (16): dayFor(), FREE, GRADS, MomentId, OFFICE, Slot, slotNow(), STUDENT (+8 more)

### Community 77 - "AuthScreen"
Cohesion: 0.19
Nodes (19): cleanUsername(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field(), forgot() (+11 more)

### Community 78 - "HomeBento.tsx"
Cohesion: 0.23
Nodes (16): squareRadius(), HOME_TAB_ORDER, HomeBento, HomeTabId, HomeTabTiles(), styles, TabIcon(), TABS (+8 more)

### Community 79 - "Flow.tsx"
Cohesion: 0.25
Nodes (15): AboutFlow(), AboutStep, Cta(), deviceLanguage(), flag(), FlowTop(), fold(), LanguageStep() (+7 more)

### Community 80 - "Alex.tsx"
Cohesion: 0.20
Nodes (12): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+4 more)

### Community 81 - "alexBrain.ts"
Cohesion: 0.17
Nodes (16): AlexPhase, BASE_EN, BASE_VI, baseFor(), ENGLISH_HOME, inflight, isStudent(), moodAt() (+8 more)

### Community 82 - "AppBackground.tsx"
Cohesion: 0.22
Nodes (13): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), VideoBg(), migrateMaterial(), isAccentId() (+5 more)

### Community 83 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 84 - "LiveTabScreen.tsx"
Cohesion: 0.21
Nodes (13): Bone(), Pulse(), RowBones(), Room, cover(), fmt(), LiveTabScreen(), askCode() (+5 more)

### Community 85 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 86 - "ref_react_native_safe_area_context"
Cohesion: 0.16
Nodes (8): CropRect, SPRING, styles, SPRING, Props, ReorderContext, ReorderContextValue, SPRING

### Community 87 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 88 - "blackbox.ts"
Cohesion: 0.20
Nodes (14): fmtTime(), getLog(), LogLine, logToText(), pad(), blackBoxSnapshot(), DAILY, lastSent (+6 more)

### Community 89 - "cacheGet"
Cohesion: 0.30
Nodes (14): CHECKED(), HASH(), hashOf(), restore(), restoreShared(), sb(), schedule(), startBackup() (+6 more)

### Community 90 - "RoomScreen.tsx"
Cohesion: 0.17
Nodes (12): hostControl(), CoverRing(), fmtTime(), ListenerPlaylist(), ListenerQueue(), LiveDot(), Pane, QueueThumb() (+4 more)

### Community 91 - "recommend.ts"
Cohesion: 0.18
Nodes (14): artistKey(), GENRE_QUERY, genreCache, genreQuery(), genreSongs(), noteListen(), radioCache, sessionArtistSkips (+6 more)

### Community 92 - "lab-publish.js"
Cohesion: 0.18
Nodes (12): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, meta (+4 more)

### Community 93 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.19
Nodes (9): ICache, getAudio(), getAudioOnce(), getSession(), loadPreferredClient(), rememberClient(), warmSessionIfReady(), whyUnplayable() (+1 more)

### Community 94 - "coverTint.ts"
Cohesion: 0.22
Nodes (11): thumbCandidates(), build(), CoverTint, hex(), hsl(), pick(), rgba(), subs (+3 more)

### Community 95 - "AlexScreen.tsx"
Cohesion: 0.14
Nodes (13): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexMood, AlexPalette, AlexSolid, setAlexLook() (+5 more)

### Community 96 - "RoomCoverPicker"
Cohesion: 0.19
Nodes (11): albumItems(), pickRoomFile(), pickRoomPhoto(), RoomCoverPicker(), close(), fromFile(), fromPhone(), option() (+3 more)

### Community 97 - "lastThumb"
Cohesion: 0.26
Nodes (13): artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard(), ownerOf(), searchFiltered() (+5 more)

### Community 98 - "AlexFlat.tsx"
Cohesion: 0.24
Nodes (8): Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze()

### Community 99 - "GenreScreen.tsx"
Cohesion: 0.30
Nodes (10): prefetchThumbs(), cachedGenre(), GENRE_CARD, inflight, key(), loadGenre(), mem, warmGenres() (+2 more)

### Community 100 - "AppIconScreen"
Cohesion: 0.27
Nodes (12): appIconPending(), applyOnLeave(), currentAppIcon(), nativeIcon(), setAppIcon(), wordIconId(), AppIconScreen(), iconTile() (+4 more)

### Community 101 - "liquidEpoch.ts"
Cohesion: 0.20
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 102 - "getBrowseSession"
Cohesion: 0.25
Nodes (11): getBrowseSession(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getSuggestions(), getYTLyrics(), rawShelves() (+3 more)

### Community 103 - "Nav.tsx"
Cohesion: 0.18
Nodes (9): ArtistPage, CollectionPage, GenrePage, NavContext, NavValue, SectionKind, SectionPage, StackContext (+1 more)

### Community 104 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 105 - "images.ts"
Cohesion: 0.42
Nodes (7): holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), pick(), run()

### Community 106 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 107 - "library.ts"
Cohesion: 0.39
Nodes (8): dbVersion(), getLikedIds(), getSaved(), subscribeDb(), getLibrary(), LibraryKind, librarySnapshot(), useLibrary()

### Community 109 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 110 - "ocean.ts"
Cohesion: 0.22
Nodes (8): Color, drawFish(), FISH_BODY, FISH_COLORS, FISH_FIN, FISH_TAIL, Paint, Path

### Community 112 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 113 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 114 - "DetentSlider"
Cohesion: 0.29
Nodes (3): DetentSlider(), follow(), nearest()

### Community 115 - "lab-prune.js"
Cohesion: 0.29
Nodes (3): { createClient }, db, fs

### Community 116 - "alexEyes.ts"
Cohesion: 0.33
Nodes (5): Ctx, AlexReaction, AlexReactionEvent, alexScroll, subs

### Community 119 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 120 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 121 - "smokeTones.ts"
Cohesion: 0.38
Nodes (6): hex(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), to255()

### Community 122 - "isLightBg"
Cohesion: 0.33
Nodes (5): ACCENT_IDS, AccentId, ACCENTS, isLightBg(), Shade

### Community 123 - "Deck"
Cohesion: 0.60
Nodes (5): Deck(), goTo(), settle(), DeckCard(), mod()

### Community 125 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

## Knowledge Gaps
- **14 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `NowPlayingScreen.tsx`, `AppleDock.tsx`, `ref_react`, `MyCollectionScreen.tsx`, `appIcons.ts`, `useTheme`, `Glass.tsx`, `SearchScreen.tsx`, `FloatingDock.tsx`, `Tap`, `LyricsView.tsx`, `LibraryScreen.tsx`, `useT`, `EditProfileScreen.tsx`, `VinylPlayer.tsx`, `AudioModeSheet.tsx`, `ActionSheet.tsx`, `usePlayerPick`, `QrSheet.tsx`, `CreateRoomScreen.tsx`, `PostCard.tsx`, `CollectionScreen.tsx`, `LoopPost.tsx`, `currentAccount`, `AccountDrawer.tsx`, `AlexMessage.tsx`, `LogScreen.tsx`, `PopKit.tsx`, `perfFlags.ts`, `LookStep.tsx`, `community.ts`, `auth.ts`, `UserScreen.tsx`, `ProfileHeroCard.tsx`, `AdminScreen.tsx`, `NotificationsScreen.tsx`, `ThemeStudioScreen.tsx`, `SettingsScreen.tsx`, `SupportScreen.tsx`, `fonts.ts`, `useContentInsets`, `FrostFill`, `ReactButton.tsx`, `appGate.ts`, `SpaceLyrics.tsx`, `i18n/index.ts`, `AuthScreen`, `HomeBento.tsx`, `Flow.tsx`, `Alex.tsx`, `GenresStep.tsx`, `LiveTabScreen.tsx`, `ref_react_native_safe_area_context`, `blackbox.ts`, `RoomScreen.tsx`, `AlexScreen.tsx`, `RoomCoverPicker`, `GenreScreen.tsx`, `AppIconScreen`, `CoverCropper`, `Deck`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `NowPlayingScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.04488078541374474 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `NowPlayingScreen.tsx`, `AppleDock.tsx`, `ref_react`, `MyCollectionScreen.tsx`, `appIcons.ts`, `Glass.tsx`, `SearchScreen.tsx`, `FloatingDock.tsx`, `Tap`, `LibraryScreen.tsx`, `useT`, `Ambient.tsx`, `EditProfileScreen.tsx`, `AudioModeSheet.tsx`, `ActionSheet.tsx`, `usePlayerPick`, `PlayerTransition.tsx`, `QrSheet.tsx`, `CreateRoomScreen.tsx`, `PlayerProvider.tsx`, `PostCard.tsx`, `backdrop.tsx`, `CollectionScreen.tsx`, `LoopPost.tsx`, `currentAccount`, `AccountDrawer.tsx`, `AlexMessage.tsx`, `LogScreen.tsx`, `PopKit.tsx`, `LookStep.tsx`, `community.ts`, `UserScreen.tsx`, `ProfileHeroCard.tsx`, `ThemeProvider.tsx`, `AdminScreen.tsx`, `NotificationsScreen.tsx`, `ThemeStudioScreen.tsx`, `SettingsScreen.tsx`, `SupportScreen.tsx`, `fonts.ts`, `useContentInsets`, `FrostFill`, `ThemeTransition.tsx`, `appGate.ts`, `Reorderable.tsx`, `i18n/index.ts`, `HomeBento.tsx`, `Flow.tsx`, `Alex.tsx`, `AppBackground.tsx`, `LiveTabScreen.tsx`, `ref_react_native_safe_area_context`, `RoomScreen.tsx`, `AlexScreen.tsx`, `RoomCoverPicker`, `GenreScreen.tsx`, `AppIconScreen`, `CoverCropper`, `Deck`, `RoomTicket.tsx`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `AppleDock.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.04397759103641457 - nodes in this community are weakly interconnected._
- **Why does `Tap()` connect `Tap` to `NowPlayingScreen.tsx`, `AppleDock.tsx`, `ref_react`, `MyCollectionScreen.tsx`, `appIcons.ts`, `useTheme`, `Glass.tsx`, `SearchScreen.tsx`, `LibraryScreen.tsx`, `useT`, `EditProfileScreen.tsx`, `AudioModeSheet.tsx`, `ActionSheet.tsx`, `usePlayerPick`, `QrSheet.tsx`, `CreateRoomScreen.tsx`, `PostCard.tsx`, `CollectionScreen.tsx`, `LoopPost.tsx`, `currentAccount`, `AccountDrawer.tsx`, `AlexMessage.tsx`, `LogScreen.tsx`, `PopKit.tsx`, `LookStep.tsx`, `community.ts`, `auth.ts`, `UserScreen.tsx`, `ProfileHeroCard.tsx`, `Text`, `AdminScreen.tsx`, `NotificationsScreen.tsx`, `ThemeStudioScreen.tsx`, `SettingsScreen.tsx`, `SupportScreen.tsx`, `useContentInsets`, `FrostFill`, `appGate.ts`, `i18n/index.ts`, `AuthScreen`, `HomeBento.tsx`, `Alex.tsx`, `LiveTabScreen.tsx`, `ref_react_native_safe_area_context`, `blackbox.ts`, `RoomScreen.tsx`, `AlexScreen.tsx`, `RoomCoverPicker`, `GenreScreen.tsx`, `AppIconScreen`, `CoverCropper`, `Deck`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Should `frameLayers.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.02631578947368421 - nodes in this community are weakly interconnected._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.06378378378378378 - nodes in this community are weakly interconnected._