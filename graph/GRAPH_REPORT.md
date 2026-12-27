# Graph Report - code  (2026-12-27)

## Corpus Check
- 400 files · ~524,438 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 5158 nodes · 18765 edges · 167 communities (149 shown, 18 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 149 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- ref_react
- Text
- HomeScreen.tsx
- RoomScreen.tsx
- WrapScreen.tsx
- applog.ts
- AppleDock.tsx
- SwipeFeed.tsx
- SectionScreen.tsx
- CollectionScreen.tsx
- db.ts
- Popup.tsx
- audioPlayer.ts
- HaloPlayer.tsx
- ThemeProvider.tsx
- FloatingDock.tsx
- ThemeStudioScreen.tsx
- widgets/looks.ts
- CodeStage.tsx
- useContentInsets
- Glass.tsx
- RoomPopups.tsx
- LibraryScreen.tsx
- NowPlayingScreen.tsx
- fxEngine.ts
- UpdatePopup.tsx
- QueueSheet.tsx
- useScreenSize
- PlayerProvider.tsx
- log
- appIcons.ts
- hapticTick
- SearchDiscover.tsx
- alex.ts
- flog
- Nav.tsx
- community.ts
- Flow.tsx
- SettingsScreen.tsx
- 015_music_rooms.sql
- FireplacePlayer.tsx
- PostCard.tsx
- BeachPlayer.tsx
- ActionSheet.tsx
- LibraryWins.tsx
- frames.ts
- CreateRoomScreen.tsx
- pages.tsx
- MomentsSection.tsx
- AlexMessage.tsx
- ProfileHeroCard.tsx
- public.profiles
- AccountDrawer.tsx
- DeckSheet.tsx
- kit.tsx
- currentAccount
- perfFlags.ts
- downloads.ts
- coverTint.ts
- FrostFill
- usePlayerPick
- SearchScreen.tsx
- auth.ts
- SwipeBack.tsx
- Ambient.tsx
- BordersScreen.tsx
- LyricsView.tsx
- GlassLayer.tsx
- ytmusic.ts
- skin.ts
- EditProfileScreen.tsx
- PlayerTransition.tsx
- AppBackground.tsx
- appGate.ts
- Sea.tsx
- DeckSheet
- ToonSnow.tsx
- soundcloudImport.ts
- Room.tsx
- JankMonitor.tsx
- MyCollectionScreen.tsx
- AvatarFrame.tsx
- EffectOverlay.tsx
- ref_fs
- lyrics.ts
- collection.ts
- backup.ts
- trending-sync/index.ts
- Alex.tsx
- backdrop.tsx
- HomeMini.tsx
- AuthScreen
- MapBackground.tsx
- app-update.test.js
- blurLevel.ts
- SpaceLyrics.tsx
- lab-publish.js
- AlexFlat.tsx
- MyCollectionScreen
- social.ts
- AdminScreen.tsx
- feed-audio.test.js
- FileCache
- lastThumb
- epicChain.ts
- LeafCanvas
- public.note_player_wanted
- GlassWarning.tsx
- player-cache.mjs
- presence.ts
- touchWatch.ts
- HomeSwitcher.tsx
- 001_init.sql
- 020_notifications.sql
- loadFonts
- liquidEpoch.ts
- MuseumScreen.tsx
- AlexScreen.tsx
- coverGradient.ts
- public
- paused-spot.test.js
- code-player.test.js
- import-missing.test.js
- AppIconScreen.tsx
- song-order.test.js
- code-scene.test.js
- ImportScreen.tsx
- getBrowseSession
- ref_expo_file_system
- android-release-tuning.js
- notifications.ts
- leaves.ts
- ref_react_native_async_storage_async_storage
- android-signing.js
- deckLook
- walk
- CoverCropper
- ThemeTransition.tsx
- snowflakes.ts
- Ctx
- hapticSnap
- LabStamp.tsx
- AppIconScreen
- VinylProps
- scenes.ts
- public.post_rows
- GlobeHandle
- SmokeSky
- LayerCtx
- Props
- userLink
- strings.ts
- matchAll
- 007_trending.sql
- 014_donations.sql
- widget-report.sh
- setAppIcon
- NativeIcons
- polyfills.ts
- lazyScreen.tsx
- trackOf
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 431 edges
2. `useTheme()` - 347 edges
3. `Tap()` - 310 edges
4. `useT()` - 298 edges
5. `log()` - 202 edges
6. `SmartImage()` - 132 edges
7. `kvSet()` - 112 edges
8. `kvGet()` - 107 edges
9. `useNav()` - 104 edges
10. `usePlayerPick()` - 100 edges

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
- 4-file cycle: `src/data/applog.ts -> src/data/blackbox.ts -> src/data/db.ts -> src/data/importMissing.ts -> src/data/applog.ts`
- 4-file cycle: `src/components/glass/autoLens.ts -> src/data/db.ts -> src/data/importMissing.ts -> src/data/applog.ts -> src/components/glass/autoLens.ts`

## Communities (167 total, 18 thin omitted)

### Community 0 - "ref_react"
Cohesion: 0.05
Nodes (74): styles, styles, CropRect, SPRING, styles, Airplay, Route, Person (+66 more)

### Community 1 - "Text"
Cohesion: 0.05
Nodes (95): AppGateLock(), CodeProfile(), LibraryWindow(), PathBar(), label(), Depth(), SideButton(), airplay() (+87 more)

### Community 2 - "HomeScreen.tsx"
Cohesion: 0.04
Nodes (84): SmartImage(), HOME_TAB_ORDER, ARTIST_W, ArtistCard(), styles, HeroPage, HeroPager(), styles (+76 more)

### Community 3 - "RoomScreen.tsx"
Cohesion: 0.04
Nodes (85): FeedSoundGate(), main, shown(), Avatar(), colorFor(), send(), fmtCount(), HostChip() (+77 more)

### Community 4 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (87): GREY_DARK, GREY_LIGHT, Star(), styles, toon, TOON_STARS, WrapPill(), open() (+79 more)

### Community 5 - "applog.ts"
Cohesion: 0.05
Nodes (77): AppUpdater(), musicBusy(), stopMusic(), AFFECTED, installedNativeVersion(), UpdateNotice(), activeAt, blackBox() (+69 more)

### Community 6 - "AppleDock.tsx"
Cohesion: 0.04
Nodes (65): AM, amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI() (+57 more)

### Community 7 - "SwipeFeed.tsx"
Cohesion: 0.06
Nodes (70): useActionSheet(), prefetchThumbs(), useFeedSound(), InlineComments(), like(), row(), InlineHandle, BoldIcon() (+62 more)

### Community 8 - "SectionScreen.tsx"
Cohesion: 0.06
Nodes (68): play(), readCovers(), loadTaste(), cacheGet(), cacheSet(), getTopArtists(), publicSwitchNotice(), setSaved() (+60 more)

### Community 9 - "CollectionScreen.tsx"
Cohesion: 0.06
Nodes (69): Btn(), Playing(), TopPath(), Win(), WinBar(), WinFill(), useDockCollapse(), FadeBottom() (+61 more)

### Community 10 - "db.ts"
Cohesion: 0.05
Nodes (75): ComposerHost(), composerListeners, myTracks(), styles, trackToAttach(), playlistItems(), songItems(), Item (+67 more)

### Community 11 - "Popup.tsx"
Cohesion: 0.05
Nodes (57): CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles, Panels() (+49 more)

### Community 13 - "audioPlayer.ts"
Cohesion: 0.05
Nodes (48): feedAudio, applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext() (+40 more)

### Community 14 - "HaloPlayer.tsx"
Cohesion: 0.07
Nodes (66): LyricsView(), DOTS, CloseZone(), usePlayerActive(), QueueSheet, useSoundSheet(), useSongMenu(), audio() (+58 more)

### Community 15 - "ThemeProvider.tsx"
Cohesion: 0.05
Nodes (67): setAutoLensHandler(), setAutoLensState(), GlassMaterial, LensMaterial, EnterFrom, noteOrientation(), Language, AccentId (+59 more)

### Community 16 - "FloatingDock.tsx"
Cohesion: 0.05
Nodes (60): DropPreview(), DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles, withAlpha() (+52 more)

### Community 17 - "ThemeStudioScreen.tsx"
Cohesion: 0.05
Nodes (51): setBlurPick(), CodeArt(), LINE, paint(), PlayerArt, SCENES, StyleArt(), box() (+43 more)

### Community 18 - "widgets/looks.ts"
Cohesion: 0.04
Nodes (50): TOON_ACCENTS, checkSigning(), parseProfile(), read(), Signed, verdict(), NowPlaying(), nowPlaying (+42 more)

### Community 19 - "CodeStage.tsx"
Cohesion: 0.06
Nodes (60): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), picture() (+52 more)

### Community 20 - "useContentInsets"
Cohesion: 0.08
Nodes (56): useContentInsets(), SearchArt, sameLayout(), Group(), GROUP_COLORS, PageHeader(), Row(), Seg() (+48 more)

### Community 21 - "Glass.tsx"
Cohesion: 0.06
Nodes (56): AlexBubble(), open(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles (+48 more)

### Community 22 - "RoomPopups.tsx"
Cohesion: 0.06
Nodes (56): create(), toggle(), HomeBento, HomeTabTiles(), TabTile(), alpha(), CloseIcon(), CoverBox() (+48 more)

### Community 23 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (55): whenPlayed(), PLANE_D, ToonBlock(), TOON_GAP, ToonTile(), ProfileTab, openMyQr(), scanQr() (+47 more)

### Community 24 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (51): useSheetOpen(), useRenderProbe(), useBounce(), RestingPlayer(), Slider(), turns(), CardWait(), ClassicNowPlaying() (+43 more)

### Community 25 - "fxEngine.ts"
Cohesion: 0.04
Nodes (55): epicDose(), Api, Buf, buildChain(), cacheDir(), chainKey(), clockWas, Ctx (+47 more)

### Community 26 - "UpdatePopup.tsx"
Cohesion: 0.07
Nodes (54): read(), Ask, Bar(), firstStep(), go(), Icon(), offerUpdate(), Sheet() (+46 more)

### Community 27 - "QueueSheet.tsx"
Cohesion: 0.05
Nodes (40): DarkGlass(), Cover(), computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt() (+32 more)

### Community 28 - "useScreenSize"
Cohesion: 0.07
Nodes (51): PlayerDots(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useScreenSize() (+43 more)

### Community 29 - "PlayerProvider.tsx"
Cohesion: 0.05
Nodes (51): bigThumb(), alexReact(), bgStats, setLastPlaySecs(), localUri(), isOnline(), listeners, PROBES (+43 more)

### Community 30 - "log"
Cohesion: 0.07
Nodes (55): hits, noteJank(), showMore(), log(), syncSession(), kvGet(), kvSet(), ALL_ON (+47 more)

### Community 32 - "hapticTick"
Cohesion: 0.07
Nodes (45): H, hapticTick(), set(), AboutStep(), next(), AGE_IDS, AGES, Chip() (+37 more)

### Community 33 - "SearchDiscover.tsx"
Cohesion: 0.06
Nodes (45): cleanLayout(), DEFAULT, getSearchLayout(), one(), SEARCH_LAYOUTS, SEARCH_TABS, SearchKindOfLayout, SearchTab (+37 more)

### Community 34 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 35 - "flog"
Cohesion: 0.10
Nodes (44): alone(), applyEq(), applyMode(), bufferSource(), buildEq(), cancelDip(), catchUp(), clockRuns() (+36 more)

### Community 36 - "Nav.tsx"
Cohesion: 0.06
Nodes (43): getPlaylist(), setPlaylistCover(), setPlaylistPublic(), deleteAppFile(), ImportFrom, ImportStep, parseYouTubeList(), startImport() (+35 more)

### Community 37 - "community.ts"
Cohesion: 0.09
Nodes (44): load(), send(), feedKey(), rankPage(), score(), useFeed(), addComment(), addReply() (+36 more)

### Community 38 - "Flow.tsx"
Cohesion: 0.11
Nodes (43): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+35 more)

### Community 39 - "SettingsScreen.tsx"
Cohesion: 0.09
Nodes (39): HomeArt, cleanTag(), ProfileEditSheet(), useRotateEnter(), LookCard(), lookSkin(), ProfileHero(), styles (+31 more)

### Community 40 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 41 - "FireplacePlayer.tsx"
Cohesion: 0.06
Nodes (34): readTime(), getLiveRate(), playClock, BACK, BLOWN, candle(), CandleFlame(), CANDLES (+26 more)

### Community 42 - "PostCard.tsx"
Cohesion: 0.09
Nodes (34): CommentsPopup(), load(), remove(), send(), PostCard(), comment(), like(), menu() (+26 more)

### Community 43 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (35): usePlayerTransition(), BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes() (+27 more)

### Community 44 - "ActionSheet.tsx"
Cohesion: 0.07
Nodes (29): ActionSheetProvider(), goArtist(), headerOf(), renderBody(), renderHead(), songActions(), Confirm, Content (+21 more)

### Community 45 - "LibraryWins.tsx"
Cohesion: 0.08
Nodes (31): FolderBack, DeskItem, HomeDesk(), lastDays(), mmss(), RecentRows(), styles, CellInfo (+23 more)

### Community 46 - "frames.ts"
Cohesion: 0.05
Nodes (13): LayeredFrame, WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_FX, FRAME_IDS, FrameFx (+5 more)

### Community 47 - "CreateRoomScreen.tsx"
Cohesion: 0.10
Nodes (33): CreateRoomPopup(), myPlaylists(), canCopy(), copyText(), Digit(), pasteText(), PopInput(), RollingNumber() (+25 more)

### Community 48 - "pages.tsx"
Cohesion: 0.09
Nodes (35): APath, at(), Band, Bands(), clock(), EpicPage(), EqPage(), FadePage() (+27 more)

### Community 49 - "MomentsSection.tsx"
Cohesion: 0.08
Nodes (36): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+28 more)

### Community 50 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (34): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+26 more)

### Community 51 - "ProfileHeroCard.tsx"
Cohesion: 0.10
Nodes (31): AvatarFrame(), SwayLayer(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+23 more)

### Community 52 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 53 - "AccountDrawer.tsx"
Cohesion: 0.10
Nodes (28): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+20 more)

### Community 54 - "DeckSheet.tsx"
Cohesion: 0.09
Nodes (29): FADE, LabelStyle, SLEEP, SPEED, styles, DeckLook, Marks, Piece (+21 more)

### Community 55 - "kit.tsx"
Cohesion: 0.09
Nodes (28): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+20 more)

### Community 56 - "currentAccount"
Cohesion: 0.16
Nodes (31): entryToAttach(), onCode(), currentAccount(), profile, checkNameTag(), CoverTone, CropRect, deleteFile() (+23 more)

### Community 57 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 58 - "downloads.ts"
Cohesion: 0.12
Nodes (31): quick(), Quick(), getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch() (+23 more)

### Community 59 - "coverTint.ts"
Cohesion: 0.10
Nodes (27): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+19 more)

### Community 60 - "FrostFill"
Cohesion: 0.09
Nodes (29): FrostFill(), alpha(), SegmentSwitch(), OfflineBanner(), AlexScreen(), circle(), actionsEl(), glassBtn() (+21 more)

### Community 61 - "usePlayerPick"
Cohesion: 0.11
Nodes (27): AudioModeHost(), closed(), openAudioMode(), setShown(), subs, useShown(), LeftSong(), TapePage() (+19 more)

### Community 62 - "SearchScreen.tsx"
Cohesion: 0.08
Nodes (29): followers, genres, Item, madeForYou, newReleases, recentlyPlayed, tracks, addHistory() (+21 more)

### Community 63 - "auth.ts"
Cohesion: 0.17
Nodes (27): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+19 more)

### Community 64 - "SwipeBack.tsx"
Cohesion: 0.11
Nodes (25): release(), beginMotion(), endMotion(), endMotionAny(), jsTick(), MotionCache(), on, setSliding() (+17 more)

### Community 65 - "Ambient.tsx"
Cohesion: 0.09
Nodes (26): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+18 more)

### Community 66 - "BordersScreen.tsx"
Cohesion: 0.15
Nodes (23): openAccountDrawer(), Count(), DOT_RED(), LibraryCornerPill(), BORDER_COLORS, RingAvatar(), StreakAvatar(), styles (+15 more)

### Community 67 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (27): markRender(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+19 more)

### Community 68 - "GlassLayer.tsx"
Cohesion: 0.12
Nodes (23): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+15 more)

### Community 69 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 70 - "skin.ts"
Cohesion: 0.09
Nodes (22): Deck(), goTo(), settle(), mod(), cache, cartoon(), CODE_SKIN, DOT_DARK (+14 more)

### Community 71 - "EditProfileScreen.tsx"
Cohesion: 0.15
Nodes (20): useFrame(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), ImageSlot, PickedImage (+12 more)

### Community 72 - "PlayerTransition.tsx"
Cohesion: 0.10
Nodes (20): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), ActiveContext, CloseCfg, Ctx (+12 more)

### Community 73 - "AppBackground.tsx"
Cohesion: 0.15
Nodes (20): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+12 more)

### Community 74 - "appGate.ts"
Cohesion: 0.14
Nodes (20): supabase, appBuildNumber(), channelName(), check(), GateState, getState(), listeners, loadSavedGate() (+12 more)

### Community 75 - "Sea.tsx"
Cohesion: 0.13
Nodes (22): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+14 more)

### Community 76 - "DeckSheet"
Cohesion: 0.17
Nodes (21): DeckKey(), DeckSheet(), press(), show(), solo(), liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet() (+13 more)

### Community 77 - "ToonSnow.tsx"
Cohesion: 0.13
Nodes (17): countLiveBlur(), BlurTargetCtx, InsideBlurTargetCtx, HomeSwitcher(), pick(), HazeFill(), SkinFill(), SkinKind (+9 more)

### Community 78 - "soundcloudImport.ts"
Cohesion: 0.13
Nodes (23): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), pageUrl() (+15 more)

### Community 79 - "Room.tsx"
Cohesion: 0.17
Nodes (22): FOOT_H, PAGE_H, AG, APath, back(), floor(), isHex(), Mic (+14 more)

### Community 80 - "JankMonitor.tsx"
Cohesion: 0.16
Nodes (20): heapMB(), JankMonitor(), M, marks, P, perfFlush(), Prof(), recent() (+12 more)

### Community 81 - "MyCollectionScreen.tsx"
Cohesion: 0.15
Nodes (20): showToast(), addToCollection(), collectionCount(), collectionHas(), getCollection(), read(), removeFromCollection(), songOf() (+12 more)

### Community 82 - "AvatarFrame.tsx"
Cohesion: 0.17
Nodes (21): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+13 more)

### Community 83 - "EffectOverlay.tsx"
Cohesion: 0.19
Nodes (20): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+12 more)

### Community 84 - "ref_fs"
Cohesion: 0.10
Nodes (13): fs, j, fs, j, n, { createClient }, db, fs (+5 more)

### Community 85 - "lyrics.ts"
Cohesion: 0.17
Nodes (17): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+9 more)

### Community 86 - "collection.ts"
Cohesion: 0.15
Nodes (14): fx(), Globe, Props, RECTS, hsl(), TEX_SCALE, buildPlaces(), CollectionList (+6 more)

### Community 87 - "backup.ts"
Cohesion: 0.20
Nodes (19): CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor() (+11 more)

### Community 88 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 89 - "Alex.tsx"
Cohesion: 0.18
Nodes (14): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+6 more)

### Community 90 - "backdrop.tsx"
Cohesion: 0.19
Nodes (14): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, SMOKE_SKSL (+6 more)

### Community 91 - "HomeMini.tsx"
Cohesion: 0.16
Nodes (14): Covers, EditHome(), H, HomeResetButton(), Look, Mini, Pic(), Row() (+6 more)

### Community 92 - "AuthScreen"
Cohesion: 0.19
Nodes (19): cleanUsername(), AuthScreen(), changePassword(), checkUsername(), create(), errText(), field(), forgot() (+11 more)

### Community 93 - "MapBackground.tsx"
Cohesion: 0.17
Nodes (13): clock, Drift(), MapBackground(), MAP_SECONDS, mapShader(), levelOf(), useBlurLevel(), listeners (+5 more)

### Community 94 - "app-update.test.js"
Cohesion: 0.13
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 95 - "blurLevel.ts"
Cohesion: 0.14
Nodes (17): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, FRESH, HAS_LIVE_BLUR (+9 more)

### Community 96 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 97 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 98 - "AlexFlat.tsx"
Cohesion: 0.18
Nodes (11): Alex(), Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade() (+3 more)

### Community 99 - "MyCollectionScreen"
Cohesion: 0.23
Nodes (8): GlobeTexture, hueOf(), text(), landDockStrip(), CollectionItem, itemKey(), Place, MyCollectionScreen()

### Community 100 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 101 - "AdminScreen.tsx"
Cohesion: 0.22
Nodes (15): AdminDeviceScreen(), ask(), view(), AdminScreen(), ago(), Chip(), Device, DOT (+7 more)

### Community 102 - "feed-audio.test.js"
Cohesion: 0.15
Nodes (10): assert, file, fs, m, path, song(), ts, wait() (+2 more)

### Community 103 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 104 - "lastThumb"
Cohesion: 0.21
Nodes (15): albumPlaylistId(), allButOne(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard() (+7 more)

### Community 105 - "epicChain.ts"
Cohesion: 0.12
Nodes (11): Api, Buf, CINEMA, Ctx, Dose, ECHO_TIMES, EchoTimes, epicChain() (+3 more)

### Community 106 - "LeafCanvas"
Cohesion: 0.41
Nodes (16): AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas(), pickEffect() (+8 more)

### Community 107 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 108 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (8): Ask, beforeGlass(), GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles

### Community 109 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 110 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 111 - "touchWatch.ts"
Cohesion: 0.16
Nodes (14): look(), changed(), down, lift(), onHomeBar(), Point, rootTouch, since (+6 more)

### Community 112 - "HomeSwitcher.tsx"
Cohesion: 0.26
Nodes (12): HomeTabId, TabIcon(), EASE, Icon(), KEY, ORDER, styles, FeedIcon() (+4 more)

### Community 113 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 114 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 116 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 117 - "MuseumScreen.tsx"
Cohesion: 0.27
Nodes (12): CardDeck(), DeckItem, getListeningStreak(), capKey(), dayKey(), MuseumScreen(), cell(), fmtMin() (+4 more)

### Community 118 - "AlexScreen.tsx"
Cohesion: 0.15
Nodes (12): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid, setAlexLook(), pick() (+4 more)

### Community 119 - "coverGradient.ts"
Cohesion: 0.28
Nodes (11): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), gradientOf(), palette() (+3 more)

### Community 120 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 121 - "paused-spot.test.js"
Cohesion: 0.18
Nodes (10): assert, fs, mod, old, path, run(), src, st() (+2 more)

### Community 122 - "code-player.test.js"
Cohesion: 0.17
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 123 - "import-missing.test.js"
Cohesion: 0.18
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 124 - "AppIconScreen.tsx"
Cohesion: 0.17
Nodes (11): APP_ICONS, AppIcon, appIconPending(), PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES (+3 more)

### Community 125 - "song-order.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, list, mod, path, src, test, ts

### Community 126 - "code-scene.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, mod, path, shaders, src, test, ts

### Community 127 - "ImportScreen.tsx"
Cohesion: 0.27
Nodes (10): cancelImport(), clearImport(), put(), useImport(), watchImport(), ImportScreen(), head(), note() (+2 more)

### Community 128 - "getBrowseSession"
Cohesion: 0.25
Nodes (11): getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getYTLyrics(), rawShelves() (+3 more)

### Community 129 - "ref_expo_file_system"
Cohesion: 0.29
Nodes (6): copyIntoApp(), rebaseAppFile(), fetchRange(), fs(), rangeDownload(), pickBg()

### Community 130 - "android-release-tuning.js"
Cohesion: 0.20
Nodes (9): app, fs, g, gradleFile, more, path, props, propsFile (+1 more)

### Community 131 - "notifications.ts"
Cohesion: 0.27
Nodes (8): fetchNotifications(), markAllRead(), Noti, NotiKind, refreshUnread(), sb(), subs, readAll()

### Community 132 - "leaves.ts"
Cohesion: 0.29
Nodes (8): almond(), f(), LEAF_COLORS, LEAF_SVGS, makeLeafPaths(), midrib(), serrated(), sideVeins()

### Community 133 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 134 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 135 - "deckLook"
Cohesion: 0.33
Nodes (4): bar(), deckLook(), hsl(), hueOf()

### Community 136 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 137 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 138 - "ThemeTransition.tsx"
Cohesion: 0.25
Nodes (6): ThemeEffect, Ctx, EFFECT_OF, Point, Shot, TransitionContext

### Community 139 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 141 - "hapticSnap"
Cohesion: 0.33
Nodes (7): h(), hapticPress(), hapticSnap(), haptic(), onBubbleHold(), onHold(), afterLanding()

### Community 142 - "LabStamp.tsx"
Cohesion: 0.38
Nodes (6): LabStamp(), Stamp, STAMP, styles, two(), when()

### Community 143 - "AppIconScreen"
Cohesion: 0.57
Nodes (7): wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 145 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 146 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 148 - "SmokeSky"
Cohesion: 0.60
Nodes (5): SmokeSky(), StarrySky(), SvgScene(), ThemeScene(), Canvas

### Community 151 - "userLink"
Cohesion: 0.50
Nodes (4): userLink(), shareMine(), shareMine(), shareProfile()

### Community 152 - "strings.ts"
Cohesion: 0.50
Nodes (3): en, LANGUAGES, vi

### Community 153 - "matchAll"
Cohesion: 0.83
Nodes (4): matchAll(), frame(), report(), worker()

### Community 154 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 155 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 157 - "setAppIcon"
Cohesion: 0.67
Nodes (3): applyOnLeave(), nativeIcon(), setAppIcon()

## Knowledge Gaps
- **18 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `useTheme()` connect `Text` to `ref_react`, `HomeScreen.tsx`, `RoomScreen.tsx`, `WrapScreen.tsx`, `applog.ts`, `AppleDock.tsx`, `SwipeFeed.tsx`, `SectionScreen.tsx`, `CollectionScreen.tsx`, `db.ts`, `Popup.tsx`, `HaloPlayer.tsx`, `ThemeProvider.tsx`, `FloatingDock.tsx`, `ThemeStudioScreen.tsx`, `widgets/looks.ts`, `useContentInsets`, `Glass.tsx`, `RoomPopups.tsx`, `LibraryScreen.tsx`, `NowPlayingScreen.tsx`, `UpdatePopup.tsx`, `QueueSheet.tsx`, `useScreenSize`, `PlayerProvider.tsx`, `hapticTick`, `SearchDiscover.tsx`, `community.ts`, `Flow.tsx`, `SettingsScreen.tsx`, `PostCard.tsx`, `ActionSheet.tsx`, `CreateRoomScreen.tsx`, `MomentsSection.tsx`, `AlexMessage.tsx`, `ProfileHeroCard.tsx`, `AccountDrawer.tsx`, `DeckSheet.tsx`, `kit.tsx`, `FrostFill`, `SearchScreen.tsx`, `SwipeBack.tsx`, `Ambient.tsx`, `BordersScreen.tsx`, `skin.ts`, `EditProfileScreen.tsx`, `PlayerTransition.tsx`, `AppBackground.tsx`, `DeckSheet`, `ToonSnow.tsx`, `MyCollectionScreen.tsx`, `backdrop.tsx`, `HomeMini.tsx`, `MyCollectionScreen`, `AdminScreen.tsx`, `GlassWarning.tsx`, `HomeSwitcher.tsx`, `MuseumScreen.tsx`, `AlexScreen.tsx`, `AppIconScreen.tsx`, `ImportScreen.tsx`, `CoverCropper`, `ThemeTransition.tsx`, `LabStamp.tsx`, `AppIconScreen`, `SmokeSky`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Should `ref_react` be split into smaller, more focused modules?**
  _Cohesion score 0.051101928374655645 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `ref_react`, `HomeScreen.tsx`, `RoomScreen.tsx`, `WrapScreen.tsx`, `applog.ts`, `AppleDock.tsx`, `SwipeFeed.tsx`, `SectionScreen.tsx`, `CollectionScreen.tsx`, `db.ts`, `Popup.tsx`, `HaloPlayer.tsx`, `FloatingDock.tsx`, `ThemeStudioScreen.tsx`, `useContentInsets`, `Glass.tsx`, `RoomPopups.tsx`, `LibraryScreen.tsx`, `NowPlayingScreen.tsx`, `UpdatePopup.tsx`, `QueueSheet.tsx`, `useScreenSize`, `hapticTick`, `SearchDiscover.tsx`, `community.ts`, `Flow.tsx`, `SettingsScreen.tsx`, `FireplacePlayer.tsx`, `PostCard.tsx`, `BeachPlayer.tsx`, `ActionSheet.tsx`, `LibraryWins.tsx`, `CreateRoomScreen.tsx`, `pages.tsx`, `MomentsSection.tsx`, `AlexMessage.tsx`, `ProfileHeroCard.tsx`, `AccountDrawer.tsx`, `DeckSheet.tsx`, `kit.tsx`, `perfFlags.ts`, `downloads.ts`, `FrostFill`, `SearchScreen.tsx`, `auth.ts`, `BordersScreen.tsx`, `LyricsView.tsx`, `skin.ts`, `EditProfileScreen.tsx`, `Sea.tsx`, `DeckSheet`, `ToonSnow.tsx`, `MyCollectionScreen.tsx`, `HomeMini.tsx`, `AuthScreen`, `SpaceLyrics.tsx`, `MyCollectionScreen`, `AdminScreen.tsx`, `GlassWarning.tsx`, `HomeSwitcher.tsx`, `MuseumScreen.tsx`, `AlexScreen.tsx`, `AppIconScreen.tsx`, `ImportScreen.tsx`, `CoverCropper`, `LabStamp.tsx`, `AppIconScreen`?**
  _High betweenness centrality (0.062) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.05221017514595496 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `ref_react`, `Text`, `HomeScreen.tsx`, `RoomScreen.tsx`, `WrapScreen.tsx`, `applog.ts`, `SwipeFeed.tsx`, `SectionScreen.tsx`, `Popup.tsx`, `audioPlayer.ts`, `ThemeProvider.tsx`, `FloatingDock.tsx`, `ThemeStudioScreen.tsx`, `widgets/looks.ts`, `CodeStage.tsx`, `useContentInsets`, `Glass.tsx`, `LibraryScreen.tsx`, `NowPlayingScreen.tsx`, `fxEngine.ts`, `UpdatePopup.tsx`, `useScreenSize`, `PlayerProvider.tsx`, `appIcons.ts`, `hapticTick`, `SearchDiscover.tsx`, `flog`, `Nav.tsx`, `ActionSheet.tsx`, `CreateRoomScreen.tsx`, `MomentsSection.tsx`, `AlexMessage.tsx`, `DeckSheet.tsx`, `kit.tsx`, `currentAccount`, `perfFlags.ts`, `downloads.ts`, `coverTint.ts`, `auth.ts`, `SwipeBack.tsx`, `LyricsView.tsx`, `GlassLayer.tsx`, `ytmusic.ts`, `appGate.ts`, `soundcloudImport.ts`, `JankMonitor.tsx`, `lyrics.ts`, `backup.ts`, `MapBackground.tsx`, `FileCache`, `lastThumb`, `GlassWarning.tsx`, `touchWatch.ts`, `loadFonts`, `liquidEpoch.ts`, `coverGradient.ts`, `ImportScreen.tsx`, `getBrowseSession`, `notifications.ts`, `ref_react_native_async_storage_async_storage`, `setAppIcon`?**
  _High betweenness centrality (0.056) - this node is a cross-community bridge._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.04230769230769231 - nodes in this community are weakly interconnected._
- **Should `RoomScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.04493918779633065 - nodes in this community are weakly interconnected._