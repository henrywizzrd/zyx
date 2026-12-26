# Graph Report - code  (2026-12-27)

## Corpus Check
- 389 files · ~518,177 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 5055 nodes · 18527 edges · 167 communities (151 shown, 16 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 144 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- NowPlayingScreen.tsx
- ThemeProvider.tsx
- ref_react
- HomeScreen.tsx
- Text
- fxEngine.ts
- WrapScreen.tsx
- useNav
- db.ts
- i18n/index.ts
- FloatingDock.tsx
- kit.tsx
- audioPlayer.ts
- LibraryScreen.tsx
- alex.ts
- DeckSheet.tsx
- SearchScreen.tsx
- EditProfileScreen.tsx
- useTheme
- appIcons.ts
- skin.ts
- GlassFill
- FrostFill
- SearchDiscover.tsx
- CollectionScreen.tsx
- PlayerProvider.tsx
- components/layout.ts
- LogScreen.tsx
- Popup.tsx
- UpdatePopup.tsx
- Glass.tsx
- ArtistScreen.tsx
- audio
- auth.ts
- community.ts
- SupportScreen.tsx
- deviceReport.ts
- SwipeFeed.tsx
- VinylPlayer.tsx
- 015_music_rooms.sql
- ActionSheet.tsx
- frames.ts
- useT
- log
- blurLevel.ts
- MyCollectionScreen.tsx
- spotifyImport.ts
- ScreenSize.tsx
- public.profiles
- Alex.tsx
- pill.ts
- Ambient.tsx
- applog.ts
- SwipeBack.tsx
- kvSet
- profile.ts
- mock.ts
- rooms.ts
- FireplacePlayer.tsx
- CodeStage.tsx
- Globe.tsx
- Flow.tsx
- MomentsSection.tsx
- MuseumScreen.tsx
- FireplaceNowPlaying
- appGate.ts
- ref_shopify_react_native_skia
- LyricsView.tsx
- SettingsScreen.tsx
- soundcloudImport.ts
- ytmusic.ts
- coverTint.ts
- GlassLayer.tsx
- Sea.tsx
- EffectOverlay.tsx
- images.ts
- Nav.tsx
- beachFlat.ts
- CreateRoomScreen.tsx
- LibraryWins.tsx
- write.ts
- useScreenSize
- ref_fs
- Room.tsx
- SpaceLyrics.tsx
- sleepTimer.ts
- AvatarFrame.tsx
- CardFrame.tsx
- useAnimatedBack
- backup.ts
- getBrowseSession
- trending-sync/index.ts
- app-update.test.js
- presence.ts
- lab-publish.js
- social.ts
- alexBrain.ts
- feed-audio.test.js
- TicketPost.tsx
- FileCache
- public.note_player_wanted
- GlassWarning.tsx
- player-cache.mjs
- ReactButton.tsx
- touchWatch.ts
- impactAsync
- liquidEpoch.ts
- LibraryView.tsx
- currentAccount
- 001_init.sql
- 020_notifications.sql
- ThemeTransition.tsx
- coverGradient.ts
- public
- code-scene.test.js
- code-player.test.js
- import-missing.test.js
- sceneMath.ts
- selectionAsync
- song-order.test.js
- RoomSync.tsx
- UpdatesScreen.tsx
- AppIconScreen.tsx
- lyrics.ts
- CodeNowPlaying
- ZyxDock
- walk
- ref_expo_file_system
- zing.ts
- ref_react_native_async_storage_async_storage
- android-signing.js
- showAlexMessage
- deckLook
- crossfade.ts
- leaves.ts
- Scale
- FindSongSheet.tsx
- readPosts.ts
- AppIconScreen
- android-release-tuning.js
- Ctx
- LiveTabScreen
- ReactButton
- searchMusic
- snowflakes.ts
- public.post_rows
- GlobeHandle
- currentAppIcon
- Freeze.tsx
- Bridge
- voiceSource
- writeInfo
- Deck
- Props
- Props
- 007_trending.sql
- 014_donations.sql
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
- useThrottle
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 427 edges
2. `useTheme()` - 344 edges
3. `Tap()` - 310 edges
4. `useT()` - 295 edges
5. `log()` - 194 edges
6. `SmartImage()` - 130 edges
7. `kvSet()` - 110 edges
8. `kvGet()` - 104 edges
9. `useNav()` - 103 edges
10. `usePlayerPick()` - 100 edges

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

## Communities (167 total, 16 thin omitted)

### Community 0 - "NowPlayingScreen.tsx"
Cohesion: 0.03
Nodes (144): useSheetOpen(), openAudioMode(), LyricsView(), DOTS, PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape() (+136 more)

### Community 1 - "ThemeProvider.tsx"
Cohesion: 0.03
Nodes (130): DeckLook, Airplay, Route, setAutoLensHandler(), setAutoLensState(), GlassMaterial, isLens(), LensMaterial (+122 more)

### Community 2 - "ref_react"
Cohesion: 0.04
Nodes (85): Skin, styles, Kind, styles, subs, styles, styles, cache (+77 more)

### Community 3 - "HomeScreen.tsx"
Cohesion: 0.05
Nodes (81): BUBBLE_MIN, HOME_TAB_ORDER, readCovers(), CardDeck(), EdgeFade(), MaskedView, loadTaste(), HEADER_SIDE (+73 more)

### Community 4 - "Text"
Cohesion: 0.04
Nodes (82): DrawerPush(), Quick(), AppleDock(), squish(), BaseCell(), Cell(), Mark(), RecentRows() (+74 more)

### Community 5 - "fxEngine.ts"
Cohesion: 0.03
Nodes (78): solo(), already(), Api, Buf, bufferSource(), buildChain(), buildEq(), cacheDir() (+70 more)

### Community 6 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (87): GREY_DARK, GREY_LIGHT, Star(), styles, toon, TOON_STARS, WrapPill(), open() (+79 more)

### Community 7 - "useNav"
Cohesion: 0.05
Nodes (72): useActionSheet(), PathBar(), CommentsPopup(), Cover(), InlineComments(), like(), row(), LoopPost (+64 more)

### Community 8 - "db.ts"
Cohesion: 0.05
Nodes (81): myTracks(), albumItems(), playlistItems(), songItems(), Item, alexReact(), addToPlaylist(), addToPlaylistAt() (+73 more)

### Community 9 - "i18n/index.ts"
Cohesion: 0.05
Nodes (60): DOT_WELL_DARK, drawerDim, drawerShift, Icon, pushSubs, styles, subs, styles (+52 more)

### Community 11 - "FloatingDock.tsx"
Cohesion: 0.05
Nodes (60): AM, amBottom(), amEndPadding(), lastRef, LENS, MiniLine(), SNAP, SQUISH (+52 more)

### Community 12 - "kit.tsx"
Cohesion: 0.05
Nodes (62): AboutStep(), next(), AGE_IDS, AGES, JOBS, MOMENT_CHOICES, styles, GENRES (+54 more)

### Community 13 - "audioPlayer.ts"
Cohesion: 0.05
Nodes (47): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+39 more)

### Community 14 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (60): SheetAction, begin(), CellInfo, whenPlayed(), DOCK_SPRING, dockCollapse, setDockCollapsed(), target (+52 more)

### Community 15 - "alex.ts"
Cohesion: 0.03
Nodes (21): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+13 more)

### Community 16 - "DeckSheet.tsx"
Cohesion: 0.06
Nodes (61): DeckKey(), DeckSheet(), press(), show(), FADE, LabelStyle, SLEEP, SPEED (+53 more)

### Community 17 - "SearchScreen.tsx"
Cohesion: 0.06
Nodes (59): play(), prefetchThumbs(), HEADER_GAP, HEADER_H, cacheSet(), fillKept(), getKept(), ids (+51 more)

### Community 18 - "EditProfileScreen.tsx"
Cohesion: 0.06
Nodes (51): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+43 more)

### Community 19 - "useTheme"
Cohesion: 0.09
Nodes (48): useContentInsets(), SearchArt, LookShelf(), tabBtn(), sameLayout(), LookCard(), Group(), PageHeader() (+40 more)

### Community 21 - "skin.ts"
Cohesion: 0.06
Nodes (49): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+41 more)

### Community 22 - "GlassFill"
Cohesion: 0.05
Nodes (47): bubblePath(), BubbleSkin(), MaskedView, AppleDockLand(), squish(), GlassFill(), liquidGlassModule, PopPressFill() (+39 more)

### Community 23 - "FrostFill"
Cohesion: 0.06
Nodes (48): glassShadow(), SQUIRCLE, CookieAvatar(), cookiePath(), FrostFill(), Grey(), alpha(), SegmentSwitch() (+40 more)

### Community 24 - "SearchDiscover.tsx"
Cohesion: 0.06
Nodes (45): cleanLayout(), DEFAULT, getSearchLayout(), one(), SEARCH_LAYOUTS, SEARCH_TABS, SearchKindOfLayout, SearchLayout (+37 more)

### Community 25 - "CollectionScreen.tsx"
Cohesion: 0.07
Nodes (50): BAND, BAND_END, BAND_TOP, Stagger(), getDownloadedTracks(), getDownloads(), setDownload(), backfillCovers() (+42 more)

### Community 26 - "PlayerProvider.tsx"
Cohesion: 0.06
Nodes (46): bigThumb(), FeedSoundGate(), main, shown(), getTaste(), setLastPlaySecs(), FeedPrefs, makeT() (+38 more)

### Community 27 - "components/layout.ts"
Cohesion: 0.06
Nodes (43): DropPreview(), DockIcon(), FloatingDock(), PlayerItem(), withAlpha(), clamp(), computeLayout(), DOCK_THICKNESS (+35 more)

### Community 28 - "LogScreen.tsx"
Cohesion: 0.05
Nodes (45): KEEP_DAYS, LogTag, useLog(), isStableBuild(), BenchState, clearBench(), lostFrames, registerBenchScroll() (+37 more)

### Community 29 - "Popup.tsx"
Cohesion: 0.09
Nodes (38): renderHead(), CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles (+30 more)

### Community 30 - "UpdatePopup.tsx"
Cohesion: 0.09
Nodes (44): showToast(), Ask, Bar(), firstStep(), go(), Icon(), Sheet(), startUpdate() (+36 more)

### Community 31 - "Glass.tsx"
Cohesion: 0.07
Nodes (37): AG, AppleGlass(), countLiveBlur(), BlurTargetCtx, InsideBlurTargetCtx, EDGE, GlassInsideCtx, GlassNowCtx (+29 more)

### Community 32 - "ArtistScreen.tsx"
Cohesion: 0.08
Nodes (42): Playing(), TopPath(), FadeBottom(), MaskedView, Ctx, GlassScroll(), squareRadius(), DotMark() (+34 more)

### Community 33 - "audio"
Cohesion: 0.13
Nodes (43): audio(), alone(), applyEq(), applyMode(), cancelDip(), catchUp(), chainKey(), clockRuns() (+35 more)

### Community 34 - "auth.ts"
Cohesion: 0.10
Nodes (46): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+38 more)

### Community 35 - "community.ts"
Cohesion: 0.08
Nodes (47): load(), remove(), send(), load(), send(), like(), repost(), soon() (+39 more)

### Community 36 - "SupportScreen.tsx"
Cohesion: 0.08
Nodes (40): GROUP_COLORS, Bill, BILLS, build(), Donation, fetchFunding(), Funding, Goals (+32 more)

### Community 37 - "deviceReport.ts"
Cohesion: 0.09
Nodes (37): AFFECTED, installedNativeVersion(), UpdateNotice(), DayMeta, getDayLines(), getLog(), LogLine, logToText() (+29 more)

### Community 38 - "SwipeFeed.tsx"
Cohesion: 0.08
Nodes (41): feedAudio, useFeedSound(), useAttachCover(), authorOf(), Bar(), Card, CardHandle, End() (+33 more)

### Community 39 - "VinylPlayer.tsx"
Cohesion: 0.09
Nodes (37): PlayerDots(), vinylArt, AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder (+29 more)

### Community 40 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 41 - "ActionSheet.tsx"
Cohesion: 0.07
Nodes (31): ActionSheetProvider(), goArtist(), headerOf(), quick(), renderBody(), songActions(), Confirm, Content (+23 more)

### Community 42 - "frames.ts"
Cohesion: 0.05
Nodes (14): LayeredFrame, WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON (+6 more)

### Community 43 - "useT"
Cohesion: 0.07
Nodes (29): AppGateLock(), CodeProfile(), Depth(), airplay(), OutputChip(), EightPage(), EditHome(), HomeResetButton() (+21 more)

### Community 44 - "log"
Cohesion: 0.10
Nodes (34): open(), report(), heapMB(), JankMonitor(), M, markRender(), marks, P (+26 more)

### Community 45 - "blurLevel.ts"
Cohesion: 0.08
Nodes (31): clock, Drift(), MapBackground(), MAP_SECONDS, mapShader(), BLUR_PICKS, BLUR_REDUCTION, BlurAuto (+23 more)

### Community 46 - "MyCollectionScreen.tsx"
Cohesion: 0.12
Nodes (33): h(), hapticPress(), hapticSnap(), hapticTick(), landDockStrip(), haptic(), collectionBridge, addToCollection() (+25 more)

### Community 47 - "spotifyImport.ts"
Cohesion: 0.09
Nodes (35): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+27 more)

### Community 48 - "ScreenSize.tsx"
Cohesion: 0.08
Nodes (24): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), ShelfHandle, Cell() (+16 more)

### Community 49 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 50 - "Alex.tsx"
Cohesion: 0.10
Nodes (24): AlexChoice(), AlexLive(), EYES_FX, HOLD, Alex2D, AlexPixel, EYES, Face (+16 more)

### Community 51 - "pill.ts"
Cohesion: 0.09
Nodes (28): PICK_W, PickCard(), styles, coverEdgeSunk(), coverTray(), coverWell(), dotSunk(), TRAY_PAD (+20 more)

### Community 52 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 53 - "applog.ts"
Cohesion: 0.11
Nodes (31): AppUpdater(), musicBusy(), stopMusic(), activeAt, bgStats, blackBox(), chunkKey(), clearLog() (+23 more)

### Community 54 - "SwipeBack.tsx"
Cohesion: 0.10
Nodes (28): armHold(), release(), startLensUI(), beginMotion(), beginMotionAny(), endMotion(), endMotionAny(), jsTick() (+20 more)

### Community 55 - "kvSet"
Cohesion: 0.14
Nodes (29): hits, noteJank(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS (+21 more)

### Community 56 - "profile.ts"
Cohesion: 0.15
Nodes (30): checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone(), getProfile(), ImageSlot, keepImage() (+22 more)

### Community 57 - "mock.ts"
Cohesion: 0.09
Nodes (29): fetchSharedPlaylist(), setPlaylistCover(), setPlaylistDescription(), cancelImport(), clearImport(), ImportFrom, ImportStep, parseYouTubeList() (+21 more)

### Community 58 - "rooms.ts"
Cohesion: 0.16
Nodes (30): Active, activeSubs, createRoom(), endLive(), entries, entry(), getActiveRoom(), hostControl() (+22 more)

### Community 59 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (22): fireDoor, fireSolo, BACK, BLOWN, candle(), CandleFlame(), CANDLES, COVER (+14 more)

### Community 60 - "CodeStage.tsx"
Cohesion: 0.13
Nodes (26): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), picture() (+18 more)

### Community 61 - "Globe.tsx"
Cohesion: 0.12
Nodes (16): fx(), Globe, Props, RECTS, GlobeTexture, hsl(), hueOf(), TEX_SCALE (+8 more)

### Community 62 - "Flow.tsx"
Cohesion: 0.17
Nodes (27): BY_CODE, COUNTRIES, countryName(), ENGLISH_HOME, getCountry(), OLD_REGIONS, picked, queryFor() (+19 more)

### Community 63 - "MomentsSection.tsx"
Cohesion: 0.11
Nodes (26): Msg, pickMessage(), dayFor(), FREE, GRADS, MomentId, OFFICE, saved() (+18 more)

### Community 64 - "MuseumScreen.tsx"
Cohesion: 0.11
Nodes (25): DeskItem, HomeDesk(), lastDays(), mmss(), styles, Btn(), Dots, Win() (+17 more)

### Community 65 - "FireplaceNowPlaying"
Cohesion: 0.09
Nodes (12): fireByPull(), capL(), clock(), Door(), FACE(), FireplaceNowPlaying(), along(), at() (+4 more)

### Community 66 - "appGate.ts"
Cohesion: 0.11
Nodes (23): read(), Stamp, STAMP, styles, two(), when(), appBuildNumber(), channelName() (+15 more)

### Community 67 - "ref_shopify_react_native_skia"
Cohesion: 0.14
Nodes (20): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+12 more)

### Community 68 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (26): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsProps (+18 more)

### Community 69 - "SettingsScreen.tsx"
Cohesion: 0.15
Nodes (22): EnterFrom, useRotateEnter(), SupportRow(), Chevron(), SplitPane(), useHaptics(), subscribe(), useInstaller() (+14 more)

### Community 70 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 71 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 72 - "coverTint.ts"
Cohesion: 0.12
Nodes (22): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+14 more)

### Community 73 - "GlassLayer.tsx"
Cohesion: 0.10
Nodes (20): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+12 more)

### Community 74 - "Sea.tsx"
Cohesion: 0.12
Nodes (23): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+15 more)

### Community 75 - "EffectOverlay.tsx"
Cohesion: 0.17
Nodes (23): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+15 more)

### Community 76 - "images.ts"
Cohesion: 0.14
Nodes (19): pickRoomFile(), pickRoomPhoto(), deleteAppFile(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp() (+11 more)

### Community 77 - "Nav.tsx"
Cohesion: 0.12
Nodes (21): findSharedPlaylist(), getPlaylist(), setPlaylistPublic(), firstSong(), linkForMyPlaylist(), pageForLink(), sharedLink(), ytLink() (+13 more)

### Community 78 - "beachFlat.ts"
Cohesion: 0.12
Nodes (19): BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes(), Map (+11 more)

### Community 79 - "CreateRoomScreen.tsx"
Cohesion: 0.16
Nodes (19): CreateRoomPopup(), label(), myPlaylists(), canCopy(), copyText(), Digit(), pasteText(), RollingNumber() (+11 more)

### Community 80 - "LibraryWins.tsx"
Cohesion: 0.13
Nodes (16): FolderBack, KIND_ICON, KindButtons(), LibKind, styles, TOP_PATH_H, BAR_H, IconName (+8 more)

### Community 81 - "write.ts"
Cohesion: 0.14
Nodes (19): BR, C, call(), camel(), cell(), cells(), CodeRow, Line (+11 more)

### Community 82 - "useScreenSize"
Cohesion: 0.30
Nodes (22): useScreenSize(), AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas() (+14 more)

### Community 83 - "ref_fs"
Cohesion: 0.10
Nodes (13): fs, j, fs, j, n, { createClient }, db, fs (+5 more)

### Community 84 - "Room.tsx"
Cohesion: 0.19
Nodes (20): AG, APath, back(), floor(), isHex(), Mic, mix(), n1() (+12 more)

### Community 85 - "SpaceLyrics.tsx"
Cohesion: 0.19
Nodes (19): readTime(), build(), Data, FONT, IDENT, Letter(), mul(), rnd() (+11 more)

### Community 86 - "sleepTimer.ts"
Cohesion: 0.21
Nodes (17): ExtraAction, liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer(), emit(), getSleepTimer(), setFade() (+9 more)

### Community 87 - "AvatarFrame.tsx"
Cohesion: 0.19
Nodes (19): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+11 more)

### Community 88 - "CardFrame.tsx"
Cohesion: 0.17
Nodes (18): SwayLayer(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+10 more)

### Community 89 - "useAnimatedBack"
Cohesion: 0.19
Nodes (17): FollowRow, PersonPopup(), SwipeInvite(), feedKey(), rankPage(), score(), useFeed(), applyPatch() (+9 more)

### Community 90 - "backup.ts"
Cohesion: 0.21
Nodes (19): CHECKED(), HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor(), restore() (+11 more)

### Community 91 - "getBrowseSession"
Cohesion: 0.17
Nodes (20): albumPlaylistId(), artistsOf(), getArtist(), getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getCollection(), getExploreShelves() (+12 more)

### Community 92 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 93 - "app-update.test.js"
Cohesion: 0.13
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 94 - "presence.ts"
Cohesion: 0.20
Nodes (14): supabase, PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening (+6 more)

### Community 95 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 96 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 97 - "alexBrain.ts"
Cohesion: 0.18
Nodes (16): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt(), now (+8 more)

### Community 98 - "feed-audio.test.js"
Cohesion: 0.15
Nodes (10): assert, file, fs, m, path, song(), ts, wait() (+2 more)

### Community 99 - "TicketPost.tsx"
Cohesion: 0.17
Nodes (13): Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg(), STUB_W (+5 more)

### Community 100 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 101 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 102 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (8): Ask, beforeGlass(), GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles

### Community 103 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 104 - "ReactButton.tsx"
Cohesion: 0.22
Nodes (11): Anchor, MenuCell(), ReactMenu(), DEFAULT_REACTION, reactionFromEmoji(), ReactionGlyph(), ReactionIcon(), ReactionId (+3 more)

### Community 105 - "touchWatch.ts"
Cohesion: 0.16
Nodes (14): look(), changed(), down, lift(), onHomeBar(), Point, rootTouch, since (+6 more)

### Community 106 - "impactAsync"
Cohesion: 0.18
Nodes (14): create(), longPress(), toggle(), follow(), open(), impactAsync(), notificationAsync(), run() (+6 more)

### Community 107 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 108 - "LibraryView.tsx"
Cohesion: 0.19
Nodes (12): PopLook, clock(), PIECES, Ruler, SleepBody(), Box, Cell(), LibraryViewBody() (+4 more)

### Community 109 - "currentAccount"
Cohesion: 0.22
Nodes (12): currentAccount(), fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb(), subs (+4 more)

### Community 110 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 111 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 112 - "ThemeTransition.tsx"
Cohesion: 0.17
Nodes (9): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext (+1 more)

### Community 113 - "coverGradient.ts"
Cohesion: 0.28
Nodes (11): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), gradientOf(), palette() (+3 more)

### Community 114 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 115 - "code-scene.test.js"
Cohesion: 0.17
Nodes (8): assert, fs, mod, path, shaders, src, test, ts

### Community 116 - "code-player.test.js"
Cohesion: 0.17
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 117 - "import-missing.test.js"
Cohesion: 0.18
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 118 - "sceneMath.ts"
Cohesion: 0.33
Nodes (11): ease(), fade(), flash(), galaxyUniforms(), hitAt(), rnd(), SceneAt, shake() (+3 more)

### Community 119 - "selectionAsync"
Cohesion: 0.17
Nodes (10): toggle(), pick(), selectionAsync(), toggle(), readAll(), go(), CoverRing(), fmtTime() (+2 more)

### Community 120 - "song-order.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, list, mod, path, src, test, ts

### Community 121 - "RoomSync.tsx"
Cohesion: 0.33
Nodes (10): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), roomPlaylistTracks(), setRoomPlayerBridge(), useActiveRoom() (+2 more)

### Community 122 - "UpdatesScreen.tsx"
Cohesion: 0.27
Nodes (10): lookSkin(), askInstaller(), installerName(), offerUpdate(), APP_VERSION, FOLLOWS_RELEASES, latestNow(), RELEASES_URL (+2 more)

### Community 123 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 124 - "lyrics.ts"
Cohesion: 0.27
Nodes (9): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, parseLrc() (+1 more)

### Community 125 - "CodeNowPlaying"
Cohesion: 0.31
Nodes (9): partAt(), Caret(), CodeNowPlaying(), mm(), Mono(), Prompt(), Terminal(), cmd() (+1 more)

### Community 126 - "ZyxDock"
Cohesion: 0.24
Nodes (6): ZyxDock(), goSearch(), onBubbleHold(), onBubblePress(), openPlayer(), squish()

### Community 127 - "walk"
Cohesion: 0.24
Nodes (8): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), rawShelves(), walk(), txt()

### Community 128 - "ref_expo_file_system"
Cohesion: 0.36
Nodes (6): copyIntoApp(), deleteAppFile(), rebaseAppFile(), fetchRange(), fs(), rangeDownload()

### Community 129 - "zing.ts"
Cohesion: 0.44
Nodes (7): call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 130 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 131 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 132 - "showAlexMessage"
Cohesion: 0.22
Nodes (9): AlexMessageHost(), dismiss(), end(), play(), close(), emit(), reopenAlexMessage(), showAlexMessage() (+1 more)

### Community 133 - "deckLook"
Cohesion: 0.33
Nodes (4): bar(), deckLook(), hsl(), hueOf()

### Community 134 - "crossfade.ts"
Cohesion: 0.33
Nodes (8): apply(), audio(), clean(), FADE_MAX, FADE_STEP, listeners, setCrossfade(), useCrossfade()

### Community 135 - "leaves.ts"
Cohesion: 0.33
Nodes (7): almond(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 136 - "Scale"
Cohesion: 0.36
Nodes (7): Marks, Piece, Scale(), clean(), drop(), live(), nudge()

### Community 137 - "FindSongSheet.tsx"
Cohesion: 0.50
Nodes (7): clock(), FindSongSheet(), hear(), quiet(), preview(), findClosest(), searchLine()

### Community 138 - "readPosts.ts"
Cohesion: 0.43
Nodes (7): comment(), openPost(), isPostRead(), load(), markPostRead(), subs, usePostRead()

### Community 139 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 140 - "android-release-tuning.js"
Cohesion: 0.29
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 142 - "LiveTabScreen"
Cohesion: 0.38
Nodes (6): MomentsSection(), Bone(), Pulse(), RowBones(), ClosedSign(), LiveTabScreen()

### Community 143 - "ReactButton"
Cohesion: 0.48
Nodes (7): ReactButton(), pick(), popIcon(), tap(), reactionEmoji(), isReaction(), sendReaction()

### Community 144 - "searchMusic"
Cohesion: 0.43
Nodes (6): allButOne(), collect(), searchFiltered(), searchMusic(), searchOnce(), topCard()

### Community 145 - "snowflakes.ts"
Cohesion: 0.48
Nodes (6): arm(), Branch, f(), flake(), FLAKE_SVGS, hexagon()

### Community 146 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 148 - "currentAppIcon"
Cohesion: 0.33
Nodes (6): useIconNow(), applyOnLeave(), currentAppIcon(), nativeIcon(), parseWordIcon(), setAppIcon()

### Community 149 - "Freeze.tsx"
Cohesion: 0.50
Nodes (3): Freeze(), Pending, Suspender()

### Community 151 - "voiceSource"
Cohesion: 0.50
Nodes (3): voiceSource(), apply(), cents()

### Community 152 - "writeInfo"
Cohesion: 0.67
Nodes (3): writeInfo(), field(), row()

### Community 153 - "Deck"
Cohesion: 0.83
Nodes (4): Deck(), goTo(), settle(), mod()

### Community 156 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 157 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `NowPlayingScreen.tsx`, `ThemeProvider.tsx`, `ref_react`, `HomeScreen.tsx`, `WrapScreen.tsx`, `useNav`, `i18n/index.ts`, `FloatingDock.tsx`, `kit.tsx`, `LibraryScreen.tsx`, `alex.ts`, `DeckSheet.tsx`, `SearchScreen.tsx`, `EditProfileScreen.tsx`, `useTheme`, `skin.ts`, `GlassFill`, `FrostFill`, `SearchDiscover.tsx`, `CollectionScreen.tsx`, `components/layout.ts`, `LogScreen.tsx`, `Popup.tsx`, `UpdatePopup.tsx`, `Glass.tsx`, `ArtistScreen.tsx`, `auth.ts`, `SupportScreen.tsx`, `SwipeFeed.tsx`, `VinylPlayer.tsx`, `ActionSheet.tsx`, `useT`, `MyCollectionScreen.tsx`, `pill.ts`, `FireplacePlayer.tsx`, `Flow.tsx`, `MomentsSection.tsx`, `MuseumScreen.tsx`, `FireplaceNowPlaying`, `appGate.ts`, `LyricsView.tsx`, `SettingsScreen.tsx`, `Sea.tsx`, `CreateRoomScreen.tsx`, `LibraryWins.tsx`, `SpaceLyrics.tsx`, `sleepTimer.ts`, `useAnimatedBack`, `TicketPost.tsx`, `GlassWarning.tsx`, `ReactButton.tsx`, `LibraryView.tsx`, `selectionAsync`, `UpdatesScreen.tsx`, `AppIconScreen.tsx`, `ZyxDock`, `Scale`, `FindSongSheet.tsx`, `AppIconScreen`, `LiveTabScreen`, `Deck`?**
  _High betweenness centrality (0.087) - this node is a cross-community bridge._
- **Should `NowPlayingScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.029545454545454545 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `NowPlayingScreen.tsx`, `ThemeProvider.tsx`, `ref_react`, `HomeScreen.tsx`, `Text`, `WrapScreen.tsx`, `useNav`, `i18n/index.ts`, `FloatingDock.tsx`, `kit.tsx`, `LibraryScreen.tsx`, `alex.ts`, `DeckSheet.tsx`, `SearchScreen.tsx`, `EditProfileScreen.tsx`, `skin.ts`, `GlassFill`, `FrostFill`, `SearchDiscover.tsx`, `CollectionScreen.tsx`, `PlayerProvider.tsx`, `components/layout.ts`, `LogScreen.tsx`, `Popup.tsx`, `UpdatePopup.tsx`, `Glass.tsx`, `ArtistScreen.tsx`, `SupportScreen.tsx`, `SwipeFeed.tsx`, `ActionSheet.tsx`, `useT`, `MyCollectionScreen.tsx`, `ScreenSize.tsx`, `pill.ts`, `Ambient.tsx`, `SwipeBack.tsx`, `Flow.tsx`, `MomentsSection.tsx`, `MuseumScreen.tsx`, `appGate.ts`, `ref_shopify_react_native_skia`, `SettingsScreen.tsx`, `CreateRoomScreen.tsx`, `LibraryWins.tsx`, `useScreenSize`, `useAnimatedBack`, `TicketPost.tsx`, `GlassWarning.tsx`, `ThemeTransition.tsx`, `UpdatesScreen.tsx`, `AppIconScreen.tsx`, `ZyxDock`, `AppIconScreen`, `LiveTabScreen`, `Deck`?**
  _High betweenness centrality (0.062) - this node is a cross-community bridge._
- **Should `ThemeProvider.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.027977102313956302 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `NowPlayingScreen.tsx`, `ThemeProvider.tsx`, `ref_react`, `HomeScreen.tsx`, `Text`, `fxEngine.ts`, `WrapScreen.tsx`, `useNav`, `db.ts`, `i18n/index.ts`, `kit.tsx`, `audioPlayer.ts`, `LibraryScreen.tsx`, `SearchScreen.tsx`, `useTheme`, `appIcons.ts`, `GlassFill`, `SearchDiscover.tsx`, `CollectionScreen.tsx`, `PlayerProvider.tsx`, `components/layout.ts`, `LogScreen.tsx`, `Popup.tsx`, `UpdatePopup.tsx`, `Glass.tsx`, `ArtistScreen.tsx`, `audio`, `auth.ts`, `SupportScreen.tsx`, `deviceReport.ts`, `SwipeFeed.tsx`, `VinylPlayer.tsx`, `ActionSheet.tsx`, `useT`, `blurLevel.ts`, `spotifyImport.ts`, `applog.ts`, `SwipeBack.tsx`, `kvSet`, `profile.ts`, `mock.ts`, `rooms.ts`, `CodeStage.tsx`, `MomentsSection.tsx`, `FireplaceNowPlaying`, `appGate.ts`, `soundcloudImport.ts`, `ytmusic.ts`, `coverTint.ts`, `GlassLayer.tsx`, `CreateRoomScreen.tsx`, `backup.ts`, `getBrowseSession`, `alexBrain.ts`, `FileCache`, `GlassWarning.tsx`, `touchWatch.ts`, `impactAsync`, `liquidEpoch.ts`, `currentAccount`, `coverGradient.ts`, `RoomSync.tsx`, `zing.ts`, `ref_react_native_async_storage_async_storage`, `showAlexMessage`, `crossfade.ts`, `FindSongSheet.tsx`, `LiveTabScreen`, `searchMusic`, `currentAppIcon`?**
  _High betweenness centrality (0.047) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.0437411431270666 - nodes in this community are weakly interconnected._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.05049442457395329 - nodes in this community are weakly interconnected._