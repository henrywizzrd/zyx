# Graph Report - code  (2026-12-27)

## Corpus Check
- 404 files · ~534,768 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 5295 nodes · 19128 edges · 170 communities (154 shown, 16 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 152 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- ref_react_native_reanimated
- usePlayerPick
- ThemeProvider.tsx
- SmartImage
- SearchScreen.tsx
- WrapScreen.tsx
- FloatingDock.tsx
- SwipeFeed.tsx
- LookStep.tsx
- audioPlayer.ts
- MyCollectionScreen.tsx
- fxEngine.ts
- ActionSheet.tsx
- NowPlayingScreen.tsx
- CodeStage.tsx
- Text
- layers.ts
- alex.ts
- kvSet
- useTheme
- appIcons.ts
- Cover.tsx
- LibraryScreen.tsx
- HomeScreen.tsx
- Glass.tsx
- theme/types.ts
- ArtistScreen.tsx
- CollectionScreen.tsx
- EditProfileScreen.tsx
- UpdatePopup.tsx
- ref_expo_vector_icons
- pages.tsx
- SwipeBack.tsx
- db.ts
- BeachPlayer.tsx
- PostCard.tsx
- flog
- 015_music_rooms.sql
- auth.ts
- LookArt.tsx
- FireplacePlayer.tsx
- ref_react
- SupportScreen.tsx
- LibraryWins.tsx
- FrostFill
- SettingsScreen.tsx
- community.ts
- LogScreen.tsx
- VinylPlayer.tsx
- Flow.tsx
- deviceReport.ts
- Alex.tsx
- rooms.ts
- PaperPlayer.tsx
- frames.ts
- AlexMessage.tsx
- blurLevel.ts
- downloads.ts
- DeckSheet.tsx
- public.profiles
- PopKit.tsx
- PlayerProvider.tsx
- Ambient.tsx
- SettingsLook.tsx
- perfFlags.ts
- spotifyImport.ts
- AccountDrawer.tsx
- Track
- LyricsView.tsx
- look.ts
- ytmusic.ts
- RoomScreen.tsx
- log
- GlassLayer.tsx
- SpaceLyrics.tsx
- applog.ts
- RoomCoverPicker.tsx
- CreateRoomScreen.tsx
- coverTint.ts
- ArtistCard.tsx
- soundcloudImport.ts
- HomeSwitcher.tsx
- backdrop.tsx
- currentAccount
- AvatarFrame.tsx
- vibrate.ts
- Scene.tsx
- Nav.tsx
- AppGateLock.tsx
- RoomsPanel.tsx
- EffectOverlay.tsx
- widgets/looks.ts
- ref_fs
- skin.ts
- homeData.ts
- sleepTimer.ts
- T.tsx
- Room.tsx
- ReactButton.tsx
- importJob.ts
- ProfileHeroCard.tsx
- backup.ts
- trending-sync/index.ts
- app-update.test.js
- FindSongSheet.tsx
- lab-publish.js
- QrSheet.tsx
- feed-audio.test.js
- Modal
- touchWatch.ts
- FileCache
- epicChain.ts
- AdminScreen.tsx
- LeafCanvas
- public.note_player_wanted
- player-cache.mjs
- CardFrame.tsx
- i18n/index.ts
- MomentsSection.tsx
- presence.ts
- loadFonts
- GlassWarning.tsx
- 001_init.sql
- 020_notifications.sql
- liquidEpoch.ts
- lastThumb
- widgets/types.ts
- public
- paused-spot.test.js
- code-player.test.js
- import-missing.test.js
- getBrowseSession
- song-order.test.js
- code-scene.test.js
- MiniPlayer.tsx
- coverGradient.ts
- sync.tsx
- layouts.android.tsx
- zing.ts
- android-release-tuning.js
- ZyxDock
- searchMusic
- walk
- leaves.ts
- layouts.ios.tsx
- android-signing.js
- CoverCropper
- ToonSnow.tsx
- snowflakes.ts
- icons
- Ctx
- VinylProps
- scenes.ts
- public.post_rows
- InlineComments
- grayCover.ts
- Bridge
- Props
- 007_trending.sql
- 014_donations.sql
- widget-report.sh
- setAppIcon
- NativeIcons
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 436 edges
2. `useTheme()` - 349 edges
3. `Tap()` - 314 edges
4. `useT()` - 300 edges
5. `log()` - 202 edges
6. `SmartImage()` - 134 edges
7. `kvSet()` - 112 edges
8. `kvGet()` - 107 edges
9. `useNav()` - 104 edges
10. `usePlayerPick()` - 102 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `set()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/Slider.tsx → src/components/haptics.ts
- `put()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/deck/pages.tsx → src/components/haptics.ts
- `clear()` --indirect_call--> `clearLog()`  [INFERRED]
  src/screens/LogScreen.tsx → src/data/applog.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx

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

## Communities (170 total, 16 thin omitted)

### Community 0 - "ref_react_native_reanimated"
Cohesion: 0.03
Nodes (78): AM, AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell(), lastRef (+70 more)

### Community 1 - "usePlayerPick"
Cohesion: 0.04
Nodes (83): MiniLine(), partAt(), TapePage(), DOTS, PlayerDots(), CloseZone(), usePlayerActive(), useScreenSize() (+75 more)

### Community 2 - "ThemeProvider.tsx"
Cohesion: 0.04
Nodes (78): hits, setAutoLensHandler(), setAutoLensState(), setBlurPick(), migrateMaterial(), outline(), RoomTicket(), StickyButton() (+70 more)

### Community 3 - "SmartImage"
Cohesion: 0.06
Nodes (79): SmartImage(), readCovers(), ArtistCard(), CardDeck(), Deck(), goTo(), settle(), DeckCard() (+71 more)

### Community 4 - "SearchScreen.tsx"
Cohesion: 0.05
Nodes (73): useDockCollapse(), useSearchLayout(), Browse(), Discover, Item, loadTaste(), NoSongs(), opened (+65 more)

### Community 5 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (84): GREY_DARK, GREY_LIGHT, Star(), styles, toon, TOON_STARS, open(), artistCode() (+76 more)

### Community 6 - "FloatingDock.tsx"
Cohesion: 0.05
Nodes (62): amBottom(), amEndPadding(), Cell(), AppleDockLand(), squish(), DockGlyph(), DropPreview(), contentInsets() (+54 more)

### Community 7 - "SwipeFeed.tsx"
Cohesion: 0.06
Nodes (66): CenterItem, CenterMenu(), Me, useFeedSound(), useAttachCover(), authorOf(), Bar(), time() (+58 more)

### Community 9 - "LookStep.tsx"
Cohesion: 0.05
Nodes (63): MomentId, AboutStep(), next(), AGE_IDS, AGES, JOBS, MOMENT_CHOICES, styles (+55 more)

### Community 10 - "audioPlayer.ts"
Cohesion: 0.05
Nodes (47): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+39 more)

### Community 11 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (51): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+43 more)

### Community 12 - "fxEngine.ts"
Cohesion: 0.04
Nodes (63): solo(), showToast(), epicDose(), Api, Buf, bufferSource(), buildChain(), cacheDir() (+55 more)

### Community 13 - "ActionSheet.tsx"
Cohesion: 0.04
Nodes (52): ActionSheetProvider(), goArtist(), headerOf(), renderBody(), renderHead(), songActions(), Confirm, Content (+44 more)

### Community 14 - "NowPlayingScreen.tsx"
Cohesion: 0.06
Nodes (57): useSheetOpen(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce() (+49 more)

### Community 15 - "CodeStage.tsx"
Cohesion: 0.06
Nodes (59): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), picture() (+51 more)

### Community 16 - "Text"
Cohesion: 0.06
Nodes (63): card(), fade(), mini(), tile(), InputBody(), Quick(), CodeProfile(), LibraryWindow() (+55 more)

### Community 18 - "alex.ts"
Cohesion: 0.03
Nodes (19): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+11 more)

### Community 19 - "kvSet"
Cohesion: 0.07
Nodes (59): CountryPicker(), fold(), Picker(), styles, noteJank(), About, AGE_GROUPS, AgeGroup (+51 more)

### Community 20 - "useTheme"
Cohesion: 0.10
Nodes (47): useContentInsets(), HomeBento, EditHome(), HomeResetButton(), useHomeReset(), SearchArt, LookShelf(), sameLayout() (+39 more)

### Community 21 - "appIcons.ts"
Cohesion: 0.03
Nodes (7): AppIcon, native, PARTNER_ICONS, WORD_COLORS, WORD_SHAPES, WordColor, WordShape

### Community 22 - "Cover.tsx"
Cohesion: 0.05
Nodes (44): AudioModeHost(), closed(), DarkGlass(), setShown(), subs, useShown(), Cover(), computeSlots() (+36 more)

### Community 23 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (53): SheetAction, whenPlayed(), Ctx, GlassScroll(), openMyQr(), scanQr(), CLUSTER_H, dismissPublicSwitchNotice() (+45 more)

### Community 24 - "HomeScreen.tsx"
Cohesion: 0.05
Nodes (47): HomeSwitcher(), Prof(), useRenderProbe(), EdgeFade(), MaskedView, LabStamp(), markSection(), usePaperScale() (+39 more)

### Community 25 - "Glass.tsx"
Cohesion: 0.06
Nodes (51): AlexBubble(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, useBubbleSkin() (+43 more)

### Community 26 - "theme/types.ts"
Cohesion: 0.05
Nodes (50): GLASS_MATERIALS, GLASS_TYPES, GlassMaterial, LENS, LensLook, LensMaterial, lensPeak(), LensRim (+42 more)

### Community 27 - "ArtistScreen.tsx"
Cohesion: 0.07
Nodes (50): play(), prefetchThumbs(), feedKey(), useFeed(), squareRadius(), StretchyBg(), styles, useStretchScroll() (+42 more)

### Community 28 - "CollectionScreen.tsx"
Cohesion: 0.06
Nodes (51): Playing(), FadeBottom(), MaskedView, ToonBlock(), SnowLayer(), TOON_GAP, ToonFill(), ToonTile() (+43 more)

### Community 29 - "EditProfileScreen.tsx"
Cohesion: 0.08
Nodes (50): memoryGb(), useFrame(), sheet(), USERNAME_RE, holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait() (+42 more)

### Community 30 - "UpdatePopup.tsx"
Cohesion: 0.08
Nodes (49): Ask, Bar(), firstStep(), go(), Icon(), offerUpdate(), Sheet(), startUpdate() (+41 more)

### Community 31 - "ref_expo_vector_icons"
Cohesion: 0.07
Nodes (42): styles, FollowRow, Person, PersonPopup(), styles, cache, InlineHandle, styles (+34 more)

### Community 32 - "pages.tsx"
Cohesion: 0.07
Nodes (47): DeckKey(), DeckSheet(), press(), show(), APath, at(), Band, Bands() (+39 more)

### Community 33 - "SwipeBack.tsx"
Cohesion: 0.08
Nodes (42): release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M (+34 more)

### Community 34 - "db.ts"
Cohesion: 0.08
Nodes (45): lastDays(), addToPlaylist(), addToPlaylistAt(), changed(), ContextKind, DB, deletePlaylist(), getHoursThisMonth() (+37 more)

### Community 35 - "BeachPlayer.tsx"
Cohesion: 0.08
Nodes (39): openAudioMode(), usePlayerTransition(), useSoundSheet(), useFxSpeed(), useReverb(), BeachScene, buildBeach(), band() (+31 more)

### Community 36 - "PostCard.tsx"
Cohesion: 0.08
Nodes (38): CommentsPopup(), load(), remove(), send(), AttachmentCard(), AttachThumb(), PostCard(), comment() (+30 more)

### Community 37 - "flog"
Cohesion: 0.13
Nodes (39): alone(), applyEq(), applyMode(), buildEq(), cancelDip(), catchUp(), chainKey(), clockRuns() (+31 more)

### Community 38 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 39 - "auth.ts"
Cohesion: 0.10
Nodes (43): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+35 more)

### Community 40 - "LookArt.tsx"
Cohesion: 0.08
Nodes (33): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+25 more)

### Community 41 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (33): readTime(), getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL() (+25 more)

### Community 42 - "ref_react"
Cohesion: 0.08
Nodes (27): BackdropBlur(), countLiveBlur(), BlurTargetCtx, InsideBlurTargetCtx, hasIosDockGlass, Props, HazeFill(), SkinFill() (+19 more)

### Community 43 - "SupportScreen.tsx"
Cohesion: 0.09
Nodes (35): Bill, BILLS, build(), Donation, fetchFunding(), Funding, Goals, goals() (+27 more)

### Community 44 - "LibraryWins.tsx"
Cohesion: 0.09
Nodes (33): FolderBack, DeskItem, HomeDesk(), mmss(), RecentRows(), styles, CellInfo, Dash() (+25 more)

### Community 45 - "FrostFill"
Cohesion: 0.09
Nodes (36): glassShadow(), FrostFill(), alpha(), LibraryCornerPill(), SegmentSwitch(), styles, OfflineBanner(), styles (+28 more)

### Community 46 - "SettingsScreen.tsx"
Cohesion: 0.10
Nodes (34): Stamp, STAMP, styles, two(), when(), EnterFrom, noteOrientation(), useRotateEnter() (+26 more)

### Community 47 - "community.ts"
Cohesion: 0.11
Nodes (38): alexReact(), addComment(), addReply(), Comment, coverCache, deleteComment(), fetchComments(), fetchCommentTree() (+30 more)

### Community 48 - "LogScreen.tsx"
Cohesion: 0.07
Nodes (31): dayOf(), KEEP_DAYS, LogTag, p2(), isStableBuild(), copyDay(), ALL_ON, Flags (+23 more)

### Community 49 - "VinylPlayer.tsx"
Cohesion: 0.11
Nodes (37): useVinylFlags(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver, DiscUnder, FALLBACK (+29 more)

### Community 50 - "Flow.tsx"
Cohesion: 0.13
Nodes (32): face(), countryName(), Step, styles, AboutFlow(), AboutStep, Cta(), deviceLanguage() (+24 more)

### Community 51 - "deviceReport.ts"
Cohesion: 0.10
Nodes (32): DayMeta, fmtTime(), getLog(), LogLine, logToText(), pad(), blackBoxSnapshot(), DAILY (+24 more)

### Community 52 - "Alex.tsx"
Cohesion: 0.10
Nodes (29): Alex(), AlexChoice(), AlexLive(), EYES_FX, HOLD, Alex2D, AlexPixel, EYES (+21 more)

### Community 53 - "rooms.ts"
Cohesion: 0.14
Nodes (37): myPosition(), RoomSync(), Sync(), Active, activeSubs, createRoom(), endLive(), entries (+29 more)

### Community 54 - "PaperPlayer.tsx"
Cohesion: 0.10
Nodes (34): LyricsView(), Land, PaperLayers(), usePaperStageClock(), QueueSheet, lineWidth(), setScrubSec(), useScrubSec() (+26 more)

### Community 55 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 56 - "AlexMessage.tsx"
Cohesion: 0.12
Nodes (34): AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close(), emit() (+26 more)

### Community 57 - "blurLevel.ts"
Cohesion: 0.08
Nodes (30): clock, Drift(), MapBackground(), MAP_SECONDS, mapShader(), BLUR_PICKS, BLUR_REDUCTION, BlurAuto (+22 more)

### Community 58 - "downloads.ts"
Cohesion: 0.11
Nodes (34): quick(), getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey() (+26 more)

### Community 59 - "DeckSheet.tsx"
Cohesion: 0.09
Nodes (32): Depth(), FADE, LabelStyle, SLEEP, SPEED, styles, ScaleSpec, Bubble() (+24 more)

### Community 60 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 61 - "PopKit.tsx"
Cohesion: 0.13
Nodes (31): CreateRoomPopup(), create(), label(), myPlaylists(), alpha(), AVATAR_COLORS, CloseIcon(), colorFor() (+23 more)

### Community 62 - "PlayerProvider.tsx"
Cohesion: 0.08
Nodes (28): bigThumb(), bgStats, setLastPlaySecs(), setFxResolver(), Around, follow(), fresh(), Memo (+20 more)

### Community 63 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 64 - "SettingsLook.tsx"
Cohesion: 0.11
Nodes (28): PlayerArt, ShelfHandle, LookCard(), styles, ThemeT, useIconNow(), APP_ICONS, appIconPending() (+20 more)

### Community 65 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 66 - "spotifyImport.ts"
Cohesion: 0.10
Nodes (31): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+23 more)

### Community 67 - "AccountDrawer.tsx"
Cohesion: 0.11
Nodes (25): AccountDrawer(), close(), go(), row(), DOT_WELL_DARK, drawerDim, DrawerPush(), drawerShift (+17 more)

### Community 68 - "Track"
Cohesion: 0.08
Nodes (29): getTaste(), HeardItem, ListenStats, Taste, WrapData, followers, genres, Item (+21 more)

### Community 69 - "LyricsView.tsx"
Cohesion: 0.11
Nodes (29): markRender(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+21 more)

### Community 70 - "look.ts"
Cohesion: 0.10
Nodes (20): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+12 more)

### Community 71 - "ytmusic.ts"
Cohesion: 0.09
Nodes (25): ArtistPage, AudioInfo, browse(), CARD_KINDS, CardKind, CLIENTS, Collection, Genre (+17 more)

### Community 72 - "RoomScreen.tsx"
Cohesion: 0.12
Nodes (25): useActionSheet(), Avatar(), PeoplePopup(), HostChip(), hostControl(), CoverRing(), ENDS, FloatingEmoji() (+17 more)

### Community 73 - "log"
Cohesion: 0.10
Nodes (25): open(), AppUpdater(), musicBusy(), stopMusic(), feedAudio, FeedSoundGate(), main, shown() (+17 more)

### Community 74 - "GlassLayer.tsx"
Cohesion: 0.11
Nodes (22): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+14 more)

### Community 75 - "SpaceLyrics.tsx"
Cohesion: 0.13
Nodes (25): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+17 more)

### Community 76 - "applog.ts"
Cohesion: 0.16
Nodes (27): activeAt, blackBox(), chunkKey(), clearLog(), crumbs, crumbsWithin(), flushLog(), getDayLines() (+19 more)

### Community 77 - "RoomCoverPicker.tsx"
Cohesion: 0.12
Nodes (24): myTracks(), CARD_IN, Item, playlistItems(), songItems(), Step, styles, createPlaylist() (+16 more)

### Community 78 - "CreateRoomScreen.tsx"
Cohesion: 0.13
Nodes (22): canCopy(), copyText(), pasteText(), albumItems(), pickRoomFile(), pickRoomPhoto(), RoomCoverPicker(), close() (+14 more)

### Community 79 - "coverTint.ts"
Cohesion: 0.12
Nodes (22): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+14 more)

### Community 80 - "ArtistCard.tsx"
Cohesion: 0.15
Nodes (19): ARTIST_W, styles, HeroPage, HeroPager(), styles, MEDIA_W, styles, PICK_W (+11 more)

### Community 81 - "soundcloudImport.ts"
Cohesion: 0.13
Nodes (25): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+17 more)

### Community 82 - "HomeSwitcher.tsx"
Cohesion: 0.15
Nodes (21): FALLBACK, ICONS, Id, LiveGlyph(), HOME_TAB_ORDER, HomeTabId, HomeTabTiles(), styles (+13 more)

### Community 83 - "backdrop.tsx"
Cohesion: 0.14
Nodes (19): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, SMOKE_SKSL (+11 more)

### Community 84 - "currentAccount"
Cohesion: 0.19
Nodes (22): ComposerHost(), composerListeners, entryToAttach(), PostComposer(), post(), styles, currentAccount(), AttachKind (+14 more)

### Community 85 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (23): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+15 more)

### Community 86 - "vibrate.ts"
Cohesion: 0.11
Nodes (21): toggle(), pick(), send(), toggle(), follow(), open(), apply(), impactAsync() (+13 more)

### Community 87 - "Scene.tsx"
Cohesion: 0.13
Nodes (22): PAPER_IMG, PAPER_PAGES, PaperLand, PaperLayer, Clock, Fish(), HOME_BODY, HOME_TOP (+14 more)

### Community 88 - "Nav.tsx"
Cohesion: 0.13
Nodes (20): useOpenAttachment(), findSharedPlaylist(), getPlaylist(), setPlaylistPublic(), firstSong(), linkForMyPlaylist(), sharedLink(), ytLink() (+12 more)

### Community 89 - "AppGateLock.tsx"
Cohesion: 0.16
Nodes (19): AppGateLock(), styles, read(), appBuildNumber(), channelName(), check(), GateState, getState() (+11 more)

### Community 90 - "RoomsPanel.tsx"
Cohesion: 0.16
Nodes (18): PopInput(), fmtCount(), LIVE_RED, LiveArt(), LiveBadge(), liveFor(), RoomCard(), roomCover() (+10 more)

### Community 91 - "EffectOverlay.tsx"
Cohesion: 0.19
Nodes (20): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+12 more)

### Community 92 - "widgets/looks.ts"
Cohesion: 0.15
Nodes (19): haze(), skinPalette(), TOON_ACCENTS, both(), buildLooks(), code(), DOT, from() (+11 more)

### Community 93 - "ref_fs"
Cohesion: 0.10
Nodes (13): fs, j, fs, j, n, { createClient }, db, fs (+5 more)

### Community 94 - "skin.ts"
Cohesion: 0.11
Nodes (17): cache, cartoon(), CODE_SKIN, DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT, material() (+9 more)

### Community 95 - "homeData.ts"
Cohesion: 0.15
Nodes (16): supabase, ArtistRef, charts(), loadTrending(), loadTrendingIn(), RANGE_MATCH, remote, TTL (+8 more)

### Community 96 - "sleepTimer.ts"
Cohesion: 0.19
Nodes (18): ExtraAction, liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer(), emit(), getSleepTimer(), setFade() (+10 more)

### Community 97 - "T.tsx"
Cohesion: 0.21
Nodes (15): Count(), DOT_RED(), DotMark(), BORDER_COLORS, RingAvatar(), StreakAvatar(), styles, noteStreak() (+7 more)

### Community 98 - "Room.tsx"
Cohesion: 0.19
Nodes (20): AG, APath, back(), floor(), isHex(), Mic, mix(), n1() (+12 more)

### Community 99 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (17): Anchor, MenuCell(), ReactButton(), longPress(), pick(), popIcon(), tap(), ReactMenu() (+9 more)

### Community 100 - "importJob.ts"
Cohesion: 0.14
Nodes (19): cancelImport(), ImportFrom, ImportStep, parseYouTubeList(), put(), startImport(), end(), gone() (+11 more)

### Community 101 - "ProfileHeroCard.tsx"
Cohesion: 0.15
Nodes (16): AvatarFrame(), CookieAvatar(), cookiePath(), Grey(), Notch, notchPath(), Icon, MaskView (+8 more)

### Community 102 - "backup.ts"
Cohesion: 0.21
Nodes (19): CHECKED(), HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor(), restore() (+11 more)

### Community 103 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 104 - "app-update.test.js"
Cohesion: 0.13
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 105 - "FindSongSheet.tsx"
Cohesion: 0.22
Nodes (16): clock(), FindSongSheet(), hear(), quiet(), preview(), afterFound(), all(), forgetMissing() (+8 more)

### Community 106 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 107 - "QrSheet.tsx"
Cohesion: 0.14
Nodes (11): QrCard(), add(), find(), QrSheetHost(), setQrScanner(), subs, useOpen(), userLink() (+3 more)

### Community 108 - "feed-audio.test.js"
Cohesion: 0.15
Nodes (10): assert, file, fs, m, path, song(), ts, wait() (+2 more)

### Community 109 - "Modal"
Cohesion: 0.17
Nodes (11): Modal(), Cam, cam(), QrScannerHost(), Scanner(), add(), onCode(), styles (+3 more)

### Community 110 - "touchWatch.ts"
Cohesion: 0.16
Nodes (15): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+7 more)

### Community 111 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 112 - "epicChain.ts"
Cohesion: 0.12
Nodes (11): Api, Buf, CINEMA, Ctx, Dose, ECHO_TIMES, EchoTimes, epicChain() (+3 more)

### Community 113 - "AdminScreen.tsx"
Cohesion: 0.21
Nodes (14): AdminDeviceScreen(), ask(), view(), AdminScreen(), ago(), Device, DOT, Dot() (+6 more)

### Community 114 - "LeafCanvas"
Cohesion: 0.41
Nodes (16): AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas(), pickEffect() (+8 more)

### Community 115 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 116 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 117 - "CardFrame.tsx"
Cohesion: 0.25
Nodes (13): SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+5 more)

### Community 118 - "i18n/index.ts"
Cohesion: 0.20
Nodes (10): popupFill(), cleanTag(), ProfileEditSheet(), styles, makeT(), TABLES, en, Language (+2 more)

### Community 119 - "MomentsSection.tsx"
Cohesion: 0.19
Nodes (13): dayFor(), FREE, GRADS, OFFICE, saved(), Slot, slotNow(), STUDENT (+5 more)

### Community 120 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 122 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (7): Ask, beforeGlass(), GlassWarningHost(), open(), PICKS, shouldWarn(), styles

### Community 123 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 124 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 125 - "liquidEpoch.ts"
Cohesion: 0.17
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 126 - "lastThumb"
Cohesion: 0.23
Nodes (13): albumPlaylistId(), artistsOf(), getBrowseSessionIn(), getCollection(), lastThumb(), listCard(), ownerOf(), plainArtist() (+5 more)

### Community 127 - "widgets/types.ts"
Cohesion: 0.19
Nodes (9): nowPlaying, streak, Base, Env, Handle, Look, Looks, NowProps (+1 more)

### Community 128 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 129 - "paused-spot.test.js"
Cohesion: 0.18
Nodes (10): assert, fs, mod, old, path, run(), src, st() (+2 more)

### Community 130 - "code-player.test.js"
Cohesion: 0.17
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 131 - "import-missing.test.js"
Cohesion: 0.18
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 132 - "getBrowseSession"
Cohesion: 0.24
Nodes (11): coreTitle(), getArtist(), getBrowseSession(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getUpNext() (+3 more)

### Community 133 - "song-order.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, list, mod, path, src, test, ts

### Community 134 - "code-scene.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, mod, path, shaders, src, test, ts

### Community 135 - "MiniPlayer.tsx"
Cohesion: 0.24
Nodes (7): ArtSlab(), MaskedView, solidShadow(), clampV(), MiniPlayer(), pressIn(), styles

### Community 136 - "coverGradient.ts"
Cohesion: 0.35
Nodes (9): accentOf(), cache, coverGradient(), css(), fromHsl(), gradientOf(), palette(), Rgb (+1 more)

### Community 137 - "sync.tsx"
Cohesion: 0.31
Nodes (8): useWidgetLooks(), cover(), Lib, scheme(), Sync(), run(), widgets(), WidgetSync()

### Community 138 - "layouts.android.tsx"
Cohesion: 0.20
Nodes (4): NowPlaying(), nowPlaying, Streak(), streak

### Community 139 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 140 - "android-release-tuning.js"
Cohesion: 0.20
Nodes (9): app, fs, g, gradleFile, more, path, props, propsFile (+1 more)

### Community 141 - "ZyxDock"
Cohesion: 0.24
Nodes (6): DockTab(), ZyxDock(), goSearch(), onBubblePress(), openPlayer(), squish()

### Community 142 - "searchMusic"
Cohesion: 0.27
Nodes (9): allButOne(), collect(), searchFiltered(), searchMusic(), searchOnce(), searchYouTube(), add(), videoSong() (+1 more)

### Community 143 - "walk"
Cohesion: 0.24
Nodes (8): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), rawShelves(), walk(), txt()

### Community 144 - "leaves.ts"
Cohesion: 0.29
Nodes (8): almond(), drawLeaf(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 145 - "layouts.ios.tsx"
Cohesion: 0.20
Nodes (6): Conf, NowPlaying(), nowPlaying, streak, test, LookId

### Community 146 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 147 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 148 - "ToonSnow.tsx"
Cohesion: 0.36
Nodes (7): FallingFlake, Flake(), LAYERS, rng(), SnowCap, snowCapPath(), styles

### Community 149 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 153 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 154 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 155 - "InlineComments"
Cohesion: 0.47
Nodes (5): InlineComments(), like(), load(), row(), send()

### Community 156 - "grayCover.ts"
Cohesion: 0.40
Nodes (5): cache, draw(), GREY, ROW, useGrayCover()

### Community 159 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 160 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 162 - "setAppIcon"
Cohesion: 0.67
Nodes (3): applyOnLeave(), nativeIcon(), setAppIcon()

## Knowledge Gaps
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `ref_react_native_reanimated`, `usePlayerPick`, `ThemeProvider.tsx`, `SmartImage`, `SearchScreen.tsx`, `WrapScreen.tsx`, `FloatingDock.tsx`, `SwipeFeed.tsx`, `LookStep.tsx`, `MyCollectionScreen.tsx`, `ActionSheet.tsx`, `NowPlayingScreen.tsx`, `alex.ts`, `kvSet`, `useTheme`, `Cover.tsx`, `LibraryScreen.tsx`, `HomeScreen.tsx`, `Glass.tsx`, `theme/types.ts`, `ArtistScreen.tsx`, `CollectionScreen.tsx`, `EditProfileScreen.tsx`, `UpdatePopup.tsx`, `ref_expo_vector_icons`, `pages.tsx`, `BeachPlayer.tsx`, `PostCard.tsx`, `auth.ts`, `FireplacePlayer.tsx`, `ref_react`, `SupportScreen.tsx`, `LibraryWins.tsx`, `FrostFill`, `SettingsScreen.tsx`, `community.ts`, `LogScreen.tsx`, `VinylPlayer.tsx`, `Flow.tsx`, `deviceReport.ts`, `Alex.tsx`, `PaperPlayer.tsx`, `AlexMessage.tsx`, `DeckSheet.tsx`, `PopKit.tsx`, `SettingsLook.tsx`, `perfFlags.ts`, `AccountDrawer.tsx`, `LyricsView.tsx`, `look.ts`, `RoomScreen.tsx`, `SpaceLyrics.tsx`, `RoomCoverPicker.tsx`, `CreateRoomScreen.tsx`, `ArtistCard.tsx`, `HomeSwitcher.tsx`, `currentAccount`, `AppGateLock.tsx`, `RoomsPanel.tsx`, `sleepTimer.ts`, `T.tsx`, `ReactButton.tsx`, `ProfileHeroCard.tsx`, `FindSongSheet.tsx`, `Modal`, `AdminScreen.tsx`, `i18n/index.ts`, `MomentsSection.tsx`, `GlassWarning.tsx`, `ZyxDock`, `CoverCropper`, `InlineComments`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `ref_react_native_reanimated` be split into smaller, more focused modules?**
  _Cohesion score 0.03454070201643017 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `ThemeProvider.tsx`, `SearchScreen.tsx`, `WrapScreen.tsx`, `FloatingDock.tsx`, `SwipeFeed.tsx`, `LookStep.tsx`, `audioPlayer.ts`, `fxEngine.ts`, `ActionSheet.tsx`, `NowPlayingScreen.tsx`, `CodeStage.tsx`, `Text`, `kvSet`, `appIcons.ts`, `LibraryScreen.tsx`, `HomeScreen.tsx`, `Glass.tsx`, `ArtistScreen.tsx`, `CollectionScreen.tsx`, `EditProfileScreen.tsx`, `UpdatePopup.tsx`, `ref_expo_vector_icons`, `SwipeBack.tsx`, `flog`, `auth.ts`, `LookArt.tsx`, `SupportScreen.tsx`, `FrostFill`, `LogScreen.tsx`, `VinylPlayer.tsx`, `Flow.tsx`, `deviceReport.ts`, `rooms.ts`, `AlexMessage.tsx`, `blurLevel.ts`, `downloads.ts`, `DeckSheet.tsx`, `SettingsLook.tsx`, `perfFlags.ts`, `spotifyImport.ts`, `Track`, `LyricsView.tsx`, `ytmusic.ts`, `GlassLayer.tsx`, `applog.ts`, `CreateRoomScreen.tsx`, `coverTint.ts`, `soundcloudImport.ts`, `vibrate.ts`, `AppGateLock.tsx`, `RoomsPanel.tsx`, `importJob.ts`, `backup.ts`, `FindSongSheet.tsx`, `QrSheet.tsx`, `touchWatch.ts`, `FileCache`, `MomentsSection.tsx`, `loadFonts`, `GlassWarning.tsx`, `liquidEpoch.ts`, `lastThumb`, `coverGradient.ts`, `sync.tsx`, `zing.ts`, `searchMusic`, `grayCover.ts`, `setAppIcon`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Should `usePlayerPick` be split into smaller, more focused modules?**
  _Cohesion score 0.044355606320197985 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `ref_react_native_reanimated`, `usePlayerPick`, `ThemeProvider.tsx`, `SmartImage`, `SearchScreen.tsx`, `WrapScreen.tsx`, `FloatingDock.tsx`, `SwipeFeed.tsx`, `LookStep.tsx`, `MyCollectionScreen.tsx`, `ActionSheet.tsx`, `NowPlayingScreen.tsx`, `Text`, `alex.ts`, `Cover.tsx`, `LibraryScreen.tsx`, `HomeScreen.tsx`, `Glass.tsx`, `theme/types.ts`, `ArtistScreen.tsx`, `CollectionScreen.tsx`, `EditProfileScreen.tsx`, `UpdatePopup.tsx`, `ref_expo_vector_icons`, `pages.tsx`, `SwipeBack.tsx`, `PostCard.tsx`, `LookArt.tsx`, `ref_react`, `SupportScreen.tsx`, `FrostFill`, `SettingsScreen.tsx`, `community.ts`, `LogScreen.tsx`, `Flow.tsx`, `Alex.tsx`, `PaperPlayer.tsx`, `AlexMessage.tsx`, `DeckSheet.tsx`, `PopKit.tsx`, `PlayerProvider.tsx`, `Ambient.tsx`, `SettingsLook.tsx`, `AccountDrawer.tsx`, `RoomScreen.tsx`, `RoomCoverPicker.tsx`, `CreateRoomScreen.tsx`, `ArtistCard.tsx`, `HomeSwitcher.tsx`, `backdrop.tsx`, `currentAccount`, `AppGateLock.tsx`, `RoomsPanel.tsx`, `T.tsx`, `ProfileHeroCard.tsx`, `Modal`, `AdminScreen.tsx`, `i18n/index.ts`, `MomentsSection.tsx`, `GlassWarning.tsx`, `MiniPlayer.tsx`, `sync.tsx`, `ZyxDock`, `CoverCropper`, `InlineComments`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Should `ThemeProvider.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.040313549832026875 - nodes in this community are weakly interconnected._
- **Should `SmartImage` be split into smaller, more focused modules?**
  _Cohesion score 0.05714285714285714 - nodes in this community are weakly interconnected._