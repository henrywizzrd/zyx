# Graph Report - code  (2026-12-26)

## Corpus Check
- 370 files · ~490,389 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4756 nodes · 17273 edges · 154 communities (141 shown, 13 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 127 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- SmartImage
- useTheme
- HomeScreen.tsx
- useScreenSize
- Text
- db.ts
- WrapScreen.tsx
- ThemeStudioScreen.tsx
- AppleDock.tsx
- RoomsPanel.tsx
- SearchScreen.tsx
- NowPlayingScreen.tsx
- kvGet
- UpdatePopup.tsx
- LibraryScreen.tsx
- CollectionScreen
- fxEngine.ts
- kit.tsx
- MyCollectionScreen.tsx
- PlayerProvider.tsx
- appIcons.ts
- CodeStage.tsx
- alex.ts
- ThemeProvider.tsx
- flog
- log
- ToonSnow.tsx
- ActionSheet.tsx
- FireplacePlayer.tsx
- Glass.tsx
- EditProfileScreen.tsx
- kvSet
- useNav
- 015_music_rooms.sql
- community.ts
- mock.ts
- AuthScreen.tsx
- VinylPlayer.tsx
- ref_react_native
- ref_expo_linear_gradient
- SwipeBack.tsx
- skin.ts
- BeachPlayer.tsx
- QueueSheet.tsx
- Flow.tsx
- PostCard.tsx
- audioPlayer.ts
- T.tsx
- frames.ts
- profile.ts
- ref_react_native_reanimated
- GlassFill
- Popup.tsx
- pages.tsx
- public.profiles
- ref_react
- FindSongSheet.tsx
- spotifyImport.ts
- Ambient.tsx
- backup.ts
- ArtistScreen.tsx
- coverTint.ts
- perfFlags.ts
- Sea.tsx
- rooms.ts
- QrSheet.tsx
- GlassLayer.tsx
- alexBrain.ts
- ytmusic.ts
- RoomScreen.tsx
- UserScreen.tsx
- soundcloudImport.ts
- CodePlayer.tsx
- DeckSheet.tsx
- LoopPost.tsx
- pop.ts
- vibrate.ts
- DeckSheet
- SettingsLook.tsx
- AppGateLock.tsx
- currentAccount
- ref_shopify_react_native_skia
- AvatarFrame.tsx
- EffectOverlay.tsx
- AccountDrawer.tsx
- Room.tsx
- ReactButton.tsx
- motion.ts
- Reorderable.tsx
- HomeMini.tsx
- MomentsSection.tsx
- auth.ts
- app-update.test.js
- trending-sync/index.ts
- CardFrame.tsx
- FollowRow.tsx
- ProfileHeroCard.tsx
- SpaceLyrics.tsx
- lab-publish.js
- GenresStep.tsx
- touchWatch.ts
- FileCache
- lastThumb
- LeafCanvas
- public.note_player_wanted
- GlassWarning.tsx
- player-cache.mjs
- ref_fs
- Alex.tsx
- liquidEpoch.ts
- CardDeck.tsx
- 001_init.sql
- 020_notifications.sql
- import-missing.test.js
- code-player.test.js
- AlexScreen.tsx
- public
- AlexFlat.tsx
- CoverCropper.tsx
- search/layout.ts
- loadFonts
- AppIconScreen.tsx
- getBrowseSession
- coverGradient.ts
- zing.ts
- look.ts
- GlassLab.tsx
- RoomSync.tsx
- leaves.ts
- ref_react_native_async_storage_async_storage
- android-signing.js
- walk
- AppIconScreen
- snowflakes.ts
- lab-prune.js
- android-release-tuning.js
- alexEyes.ts
- VinylProps
- scenes.ts
- public.post_rows
- GlobeHandle
- LiveTabScreen
- Bridge
- currentAppIcon
- 007_trending.sql
- 014_donations.sql
- NativeIcons
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 395 edges
2. `useTheme()` - 328 edges
3. `Tap()` - 285 edges
4. `useT()` - 265 edges
5. `log()` - 185 edges
6. `SmartImage()` - 121 edges
7. `kvSet()` - 110 edges
8. `kvGet()` - 104 edges
9. `useNav()` - 95 edges
10. `usePlayerPick()` - 94 edges

## Surprising Connections (you probably didn't know these)
- `manifest()` --indirect_call--> `MARK()`  [INFERRED]
  scripts/ci/lab-prune.js → src/data/backup.ts
- `put()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/deck/pages.tsx → src/components/haptics.ts
- `AccountDrawer()` --indirect_call--> `openMyQr()`  [INFERRED]
  src/components/AccountDrawer.tsx → src/components/QrSheet.tsx
- `AppleDock()` --indirect_call--> `hapticTick()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/haptics.ts
- `release()` --indirect_call--> `hapticSnap()`  [INFERRED]
  src/components/AppleDock.tsx → src/components/haptics.ts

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

## Communities (154 total, 13 thin omitted)

### Community 0 - "SmartImage"
Cohesion: 0.04
Nodes (79): Cover(), SmartImage(), DropPreview(), DockIcon(), FloatingDock(), Origin, PlayerItem(), styles (+71 more)

### Community 1 - "useTheme"
Cohesion: 0.06
Nodes (77): useContentInsets(), ToonBadge(), PlayerArt, SearchArt, Card, LookShelf(), EnterFrom, useRotateEnter() (+69 more)

### Community 2 - "HomeScreen.tsx"
Cohesion: 0.06
Nodes (79): play(), HOME_TAB_ORDER, readCovers(), CardDeck(), PickCard(), regionLabel(), cacheGet(), getTopArtists() (+71 more)

### Community 3 - "useScreenSize"
Cohesion: 0.05
Nodes (74): openAudioMode(), LyricsView(), DOTS, PlayerDots(), CloseZone(), usePlayerActive(), QueueSheet, useScreenSize() (+66 more)

### Community 4 - "Text"
Cohesion: 0.05
Nodes (71): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+63 more)

### Community 5 - "db.ts"
Cohesion: 0.05
Nodes (79): renderBody(), songActions(), DotMark(), myTracks(), albumItems(), CARD_IN, Item, playlistItems() (+71 more)

### Community 6 - "WrapScreen.tsx"
Cohesion: 0.07
Nodes (77): open(), artistCode(), Avatar(), Bars(), Boarding(), Cabin(), classOf(), closeWrap() (+69 more)

### Community 7 - "ThemeStudioScreen.tsx"
Cohesion: 0.04
Nodes (60): GlassMaterial, LensMaterial, LINE, paint(), SCENES, LIGHT_DARK, MODES, NEON_COLORS (+52 more)

### Community 8 - "AppleDock.tsx"
Cohesion: 0.05
Nodes (59): AM, amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI() (+51 more)

### Community 9 - "RoomsPanel.tsx"
Cohesion: 0.07
Nodes (65): useActionSheet(), CreateRoomPopup(), label(), myPlaylists(), alpha(), Avatar(), AVATAR_COLORS, canCopy() (+57 more)

### Community 10 - "SearchScreen.tsx"
Cohesion: 0.05
Nodes (65): useDockCollapse(), CookieAvatar(), cookiePath(), RowDots(), useSearchLayout(), Browse(), Discover, DiscoverGrid() (+57 more)

### Community 12 - "NowPlayingScreen.tsx"
Cohesion: 0.05
Nodes (63): useSheetOpen(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri(), useBounce() (+55 more)

### Community 13 - "kvGet"
Cohesion: 0.06
Nodes (58): DayMeta, dayOf(), fmtTime(), getDayLines(), getLog(), KEEP_DAYS, listLogDays(), LogLine (+50 more)

### Community 14 - "UpdatePopup.tsx"
Cohesion: 0.08
Nodes (58): lookSkin(), showToast(), Ask, askInstaller(), Bar(), firstStep(), go(), Icon() (+50 more)

### Community 15 - "LibraryScreen.tsx"
Cohesion: 0.05
Nodes (59): glassShadow(), solidShadow(), OfflineBanner(), PresenceReporter(), openMyQr(), scanQr(), HeaderCircle(), sheet() (+51 more)

### Community 16 - "CollectionScreen"
Cohesion: 0.06
Nodes (60): quick(), getDownloads(), backfillCovers(), Batch, batches, batchOf(), busy, cancelBatch() (+52 more)

### Community 17 - "fxEngine.ts"
Cohesion: 0.04
Nodes (54): solo(), Api, Buf, buildChain(), cacheDir(), Ctx, eq, EQ_Q (+46 more)

### Community 18 - "kit.tsx"
Cohesion: 0.07
Nodes (51): AboutStep(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles, Band (+43 more)

### Community 19 - "MyCollectionScreen.tsx"
Cohesion: 0.08
Nodes (43): fx(), Globe, Props, RECTS, GlobeTexture, hsl(), hueOf(), TEX_SCALE (+35 more)

### Community 20 - "PlayerProvider.tsx"
Cohesion: 0.05
Nodes (52): bigThumb(), Item, getTaste(), HeardItem, ListenStats, PlayContext, RecentItem, setLastPlaySecs() (+44 more)

### Community 22 - "CodeStage.tsx"
Cohesion: 0.06
Nodes (47): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), Flying() (+39 more)

### Community 23 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 24 - "ThemeProvider.tsx"
Cohesion: 0.08
Nodes (46): hits, setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), isAccentId(), defaultTheme, deviceCountry() (+38 more)

### Community 25 - "flog"
Cohesion: 0.11
Nodes (41): alone(), applyEq(), applyMode(), bufferSource(), buildEq(), cancelDip(), catchUp(), chainKey() (+33 more)

### Community 26 - "log"
Cohesion: 0.08
Nodes (45): open(), AppUpdater(), musicBusy(), stopMusic(), showMore(), AFFECTED, installedNativeVersion(), UpdateNotice() (+37 more)

### Community 27 - "ToonSnow.tsx"
Cohesion: 0.08
Nodes (39): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+31 more)

### Community 28 - "ActionSheet.tsx"
Cohesion: 0.06
Nodes (29): ActionSheetProvider(), goArtist(), headerOf(), renderHead(), Confirm, Content, Ctx, CustomBody (+21 more)

### Community 29 - "FireplacePlayer.tsx"
Cohesion: 0.06
Nodes (35): readTime(), fireDoor, fireSolo, getLiveRate(), BACK, BLOWN, candle(), CandleFlame() (+27 more)

### Community 30 - "Glass.tsx"
Cohesion: 0.07
Nodes (37): BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles, Zzz(), AG (+29 more)

### Community 31 - "EditProfileScreen.tsx"
Cohesion: 0.10
Nodes (39): openAccountDrawer(), AlexBubble(), useBubbleSkin(), AvatarFrame(), Count(), DOT_RED(), LibraryCornerPill(), useFrame() (+31 more)

### Community 32 - "kvSet"
Cohesion: 0.09
Nodes (43): Alex(), AlexButton(), AlexMessageHost(), AlexPopup(), dismiss(), end(), play(), close() (+35 more)

### Community 33 - "useNav"
Cohesion: 0.09
Nodes (42): GlassScroll(), squareRadius(), FrostFill(), SegmentSwitch(), getListeningStreak(), getMuseumMonth(), useNav(), useAnimatedBack() (+34 more)

### Community 34 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 35 - "community.ts"
Cohesion: 0.10
Nodes (39): CommentsPopup(), load(), remove(), send(), styles, cache, InlineComments(), like() (+31 more)

### Community 36 - "mock.ts"
Cohesion: 0.07
Nodes (40): fetchSharedPlaylist(), cancelImport(), clearImport(), ImportFrom, ImportStep, parseYouTubeList(), put(), startImport() (+32 more)

### Community 37 - "AuthScreen.tsx"
Cohesion: 0.10
Nodes (41): callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), EMAIL_RE, finishOAuth(), isNetwork() (+33 more)

### Community 38 - "VinylPlayer.tsx"
Cohesion: 0.10
Nodes (40): LeftSong(), TapePage(), markRender(), vinylArt, useProgress(), AnimatedSvgCircle, AnimatedSvgPath, Btn() (+32 more)

### Community 39 - "ref_react_native"
Cohesion: 0.08
Nodes (32): AudioModeHost(), closed(), DarkGlass(), setShown(), subs, useShown(), BackdropBlur(), BLUR_PICKS (+24 more)

### Community 40 - "ref_expo_linear_gradient"
Cohesion: 0.08
Nodes (31): ArtistCard(), HeroPage, HeroPager(), styles, MEDIA_W, MediaCard(), styles, PICK_W (+23 more)

### Community 41 - "SwipeBack.tsx"
Cohesion: 0.09
Nodes (35): release(), beginMotion(), endMotion(), endMotionAny(), heapMB(), JankMonitor(), jsTick(), M (+27 more)

### Community 42 - "skin.ts"
Cohesion: 0.07
Nodes (31): ARTIST_W, styles, circle, HEADER_GAP, HEADER_H, HEADER_SIDE, MaskedView, ScrollEdge() (+23 more)

### Community 43 - "BeachPlayer.tsx"
Cohesion: 0.09
Nodes (34): usePlayerTransition(), BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes() (+26 more)

### Community 44 - "QueueSheet.tsx"
Cohesion: 0.08
Nodes (35): HeavyContext, LIGHT_OPEN, useHeavyReady(), buildRows(), currentIndex(), DIM, inkA(), InkCtx (+27 more)

### Community 45 - "Flow.tsx"
Cohesion: 0.14
Nodes (36): AlexPixel, About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout() (+28 more)

### Community 46 - "PostCard.tsx"
Cohesion: 0.09
Nodes (33): AttachmentCard(), AttachThumb(), PostCard(), comment(), like(), menu(), openPost(), repost() (+25 more)

### Community 47 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (28): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+20 more)

### Community 48 - "T.tsx"
Cohesion: 0.09
Nodes (29): styles, GreyBox(), greyOn(), Image(), styles, PlaylistRowItem, PlaylistRows(), styles (+21 more)

### Community 49 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 50 - "profile.ts"
Cohesion: 0.14
Nodes (33): copyIntoApp(), deleteAppFile(), rebaseAppFile(), checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone() (+25 more)

### Community 51 - "ref_react_native_reanimated"
Cohesion: 0.08
Nodes (24): DOCK_SPRING, dockCollapse, target, H, h(), hapticPress(), hapticSnap(), hapticTick() (+16 more)

### Community 52 - "GlassFill"
Cohesion: 0.10
Nodes (29): GlassFill(), PopPressFill(), popShadowOffset(), HomeBento, HomeTabId, HomeTabTiles(), styles, TabIcon() (+21 more)

### Community 53 - "Popup.tsx"
Cohesion: 0.09
Nodes (31): InputBody(), ToggleRow(), WordsRow(), Btn, clear(), middle(), PATCH, Piece() (+23 more)

### Community 54 - "pages.tsx"
Cohesion: 0.09
Nodes (33): APath, at(), Band, Bands(), clock(), EqPage(), FadePage(), HallPage() (+25 more)

### Community 55 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 56 - "ref_react"
Cohesion: 0.09
Nodes (24): hasIosDockGlass, alpha(), styles, SkinFill(), SkinKind, Foot(), ToonBlock(), SnowLayer() (+16 more)

### Community 57 - "FindSongSheet.tsx"
Cohesion: 0.14
Nodes (26): CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles, clock() (+18 more)

### Community 58 - "spotifyImport.ts"
Cohesion: 0.10
Nodes (31): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+23 more)

### Community 59 - "Ambient.tsx"
Cohesion: 0.08
Nodes (30): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+22 more)

### Community 60 - "backup.ts"
Cohesion: 0.12
Nodes (28): CHECKED(), HASH(), hashOf(), MARK(), markNow(), quietFor(), restore(), restoreShared() (+20 more)

### Community 61 - "ArtistScreen.tsx"
Cohesion: 0.11
Nodes (25): prefetchThumbs(), FadeBottom(), MaskedView, StretchyBg(), styles, useStretchScroll(), alexReact(), cacheSet() (+17 more)

### Community 62 - "coverTint.ts"
Cohesion: 0.10
Nodes (27): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+19 more)

### Community 63 - "perfFlags.ts"
Cohesion: 0.10
Nodes (26): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+18 more)

### Community 64 - "Sea.tsx"
Cohesion: 0.10
Nodes (26): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+18 more)

### Community 65 - "rooms.ts"
Cohesion: 0.16
Nodes (29): send(), Active, activeSubs, createRoom(), endLive(), entries, entry(), getActiveRoom() (+21 more)

### Community 66 - "QrSheet.tsx"
Cohesion: 0.10
Nodes (19): Cam, cam(), QrScannerHost(), Scanner(), add(), styles, subs, useOpen() (+11 more)

### Community 67 - "GlassLayer.tsx"
Cohesion: 0.11
Nodes (22): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+14 more)

### Community 68 - "alexBrain.ts"
Cohesion: 0.12
Nodes (26): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt(), now (+18 more)

### Community 69 - "ytmusic.ts"
Cohesion: 0.08
Nodes (23): ArtistPage, AudioInfo, CARD_KINDS, CardKind, CLIENTS, Collection, coreTitle(), Genre (+15 more)

### Community 70 - "RoomScreen.tsx"
Cohesion: 0.12
Nodes (23): landDockStrip(), hostControl(), onReaction(), RoomMember, CoverRing(), ENDS, FloatingEmoji(), fmtTime() (+15 more)

### Community 71 - "UserScreen.tsx"
Cohesion: 0.10
Nodes (22): fetchSharedPlaylists(), SharedPlaylist, getMutuals(), useListening(), userLink(), ArtistPage, CollectionPage, GenrePage (+14 more)

### Community 72 - "soundcloudImport.ts"
Cohesion: 0.13
Nodes (25): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), matchUpload() (+17 more)

### Community 73 - "CodePlayer.tsx"
Cohesion: 0.13
Nodes (21): partAt(), cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, Lyrics (+13 more)

### Community 74 - "DeckSheet.tsx"
Cohesion: 0.11
Nodes (23): DeckKey(), FADE, LabelStyle, SLEEP, SPEED, styles, FOOT_H, PAGE_H (+15 more)

### Community 75 - "LoopPost.tsx"
Cohesion: 0.13
Nodes (21): InlineHandle, BoldIcon(), BURST_IN, COUNT_IN, LoopPost, MaskView, notchPath(), PLANE_D (+13 more)

### Community 76 - "pop.ts"
Cohesion: 0.10
Nodes (19): outline(), RoomTicket(), DEFAULT_CHOICES, LookChoice, styles, POP_DARK, POP_LINE_WIDTH, POP_LINES (+11 more)

### Community 77 - "vibrate.ts"
Cohesion: 0.11
Nodes (22): create(), toggle(), pick(), longPress(), toggle(), follow(), open(), apply() (+14 more)

### Community 78 - "DeckSheet"
Cohesion: 0.17
Nodes (20): ExtraAction, DeckSheet(), press(), show(), liveSleepTimer(), sleepLeftMinutes(), useSleepTimerSheet(), cancelSleepTimer() (+12 more)

### Community 79 - "SettingsLook.tsx"
Cohesion: 0.13
Nodes (20): LabStamp(), Stamp, STAMP, styles, two(), when(), HomeArt, LookCard() (+12 more)

### Community 80 - "AppGateLock.tsx"
Cohesion: 0.15
Nodes (20): supabase, AppGateLock(), styles, read(), appBuildNumber(), channelName(), check(), GateState (+12 more)

### Community 81 - "currentAccount"
Cohesion: 0.21
Nodes (20): composerListeners, entryToAttach(), styles, trackToAttach(), currentAccount(), AttachKind, Attachment, Author (+12 more)

### Community 82 - "ref_shopify_react_native_skia"
Cohesion: 0.17
Nodes (16): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+8 more)

### Community 83 - "AvatarFrame.tsx"
Cohesion: 0.15
Nodes (21): AvatarFrameDrawn(), Butterfly(), FrameFx(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal(), place() (+13 more)

### Community 84 - "EffectOverlay.tsx"
Cohesion: 0.19
Nodes (20): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+12 more)

### Community 85 - "AccountDrawer.tsx"
Cohesion: 0.15
Nodes (19): DOT_WELL_DARK, drawerDim, DrawerPush(), drawerShift, Icon, pushSubs, styles, subs (+11 more)

### Community 86 - "Room.tsx"
Cohesion: 0.19
Nodes (20): AG, APath, back(), floor(), isHex(), Mic, mix(), n1() (+12 more)

### Community 87 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (17): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+9 more)

### Community 88 - "motion.ts"
Cohesion: 0.13
Nodes (15): Marks, Piece, Scale(), clean(), drop(), live(), nudge(), ScaleSpec (+7 more)

### Community 89 - "Reorderable.tsx"
Cohesion: 0.17
Nodes (17): computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), Cell(), CellProps (+9 more)

### Community 90 - "HomeMini.tsx"
Cohesion: 0.15
Nodes (15): Covers, EditHome(), H, HomeResetButton(), Look, Mini, Pic(), Row() (+7 more)

### Community 91 - "MomentsSection.tsx"
Cohesion: 0.16
Nodes (17): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), open() (+9 more)

### Community 92 - "auth.ts"
Cohesion: 0.14
Nodes (16): LIVE_RED, AuthError, Current, OAUTH_REDIRECT, Session, fetchNotifications(), markAllRead(), Noti (+8 more)

### Community 93 - "app-update.test.js"
Cohesion: 0.12
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 94 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 95 - "CardFrame.tsx"
Cohesion: 0.21
Nodes (16): FrameSwings(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+8 more)

### Community 96 - "FollowRow.tsx"
Cohesion: 0.24
Nodes (15): FollowRow, Person, PersonPopup(), styles, feedKey(), rankPage(), score(), useFeed() (+7 more)

### Community 97 - "ProfileHeroCard.tsx"
Cohesion: 0.16
Nodes (16): Grey(), onImagePill(), onImageText(), Icon, MaskView, ProfileHeroCard(), ProfileRound, ProfileStat (+8 more)

### Community 98 - "SpaceLyrics.tsx"
Cohesion: 0.23
Nodes (16): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+8 more)

### Community 99 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 100 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 101 - "touchWatch.ts"
Cohesion: 0.16
Nodes (15): afterWindow(), look(), changed(), down, lift(), onHomeBar(), Point, rootTouch (+7 more)

### Community 102 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 103 - "lastThumb"
Cohesion: 0.21
Nodes (15): albumPlaylistId(), allButOne(), artistsOf(), collect(), getArtist(), getCollection(), lastThumb(), listCard() (+7 more)

### Community 104 - "LeafCanvas"
Cohesion: 0.41
Nodes (16): AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas(), pickEffect() (+8 more)

### Community 105 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 106 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (8): Ask, beforeGlass(), GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles

### Community 107 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 108 - "ref_fs"
Cohesion: 0.14
Nodes (9): fs, j, fs, j, n, fs, j, fs (+1 more)

### Community 109 - "Alex.tsx"
Cohesion: 0.24
Nodes (10): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+2 more)

### Community 110 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 111 - "CardDeck.tsx"
Cohesion: 0.20
Nodes (10): Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), Props, SPRING (+2 more)

### Community 112 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 113 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 114 - "import-missing.test.js"
Cohesion: 0.17
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 115 - "code-player.test.js"
Cohesion: 0.15
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 116 - "AlexScreen.tsx"
Cohesion: 0.15
Nodes (12): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid, setAlexLook(), pick() (+4 more)

### Community 117 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 118 - "AlexFlat.tsx"
Cohesion: 0.23
Nodes (8): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze(), AlexMood

### Community 119 - "CoverCropper.tsx"
Cohesion: 0.20
Nodes (8): clamp(), CoverCropper(), band(), done(), draw(), CropRect, SPRING, styles

### Community 120 - "search/layout.ts"
Cohesion: 0.21
Nodes (11): cleanLayout(), DEFAULT, getSearchLayout(), one(), SEARCH_LAYOUTS, SEARCH_TABS, SearchKindOfLayout, SearchLayout (+3 more)

### Community 122 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 123 - "getBrowseSession"
Cohesion: 0.25
Nodes (11): getBrowseSession(), getBrowseSessionIn(), getChartShelves(), getExploreShelves(), getGenre(), getHomeShelves(), getYTLyrics(), rawShelves() (+3 more)

### Community 124 - "coverGradient.ts"
Cohesion: 0.35
Nodes (9): accentOf(), cache, coverGradient(), css(), fromHsl(), gradientOf(), palette(), Rgb (+1 more)

### Community 125 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 126 - "look.ts"
Cohesion: 0.36
Nodes (4): bar(), deckLook(), hsl(), hueOf()

### Community 127 - "GlassLab.tsx"
Cohesion: 0.33
Nodes (9): liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest() (+1 more)

### Community 128 - "RoomSync.tsx"
Cohesion: 0.38
Nodes (9): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), roomPlaylistTracks(), setRoomPlayerBridge(), useActiveRoom() (+1 more)

### Community 129 - "leaves.ts"
Cohesion: 0.29
Nodes (8): almond(), f(), LEAF_COLORS, LEAF_SVGS, makeLeafPaths(), midrib(), serrated(), sideVeins()

### Community 130 - "ref_react_native_async_storage_async_storage"
Cohesion: 0.28
Nodes (8): browse(), getAudio(), getAudioOnce(), getSuggestions(), loadPreferredClient(), rememberClient(), whyUnplayable(), withTimeout()

### Community 131 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 132 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 133 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 134 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 135 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 136 - "android-release-tuning.js"
Cohesion: 0.29
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 137 - "alexEyes.ts"
Cohesion: 0.33
Nodes (5): Ctx, AlexReaction, AlexReactionEvent, alexScroll, subs

### Community 139 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 140 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 142 - "LiveTabScreen"
Cohesion: 0.47
Nodes (5): LiveTabScreen(), askCode(), goLive(), join(), open()

### Community 144 - "currentAppIcon"
Cohesion: 0.50
Nodes (4): applyOnLeave(), currentAppIcon(), nativeIcon(), setAppIcon()

### Community 145 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 146 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

## Knowledge Gaps
- **13 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Text()` connect `Text` to `SmartImage`, `useTheme`, `HomeScreen.tsx`, `useScreenSize`, `db.ts`, `ThemeStudioScreen.tsx`, `AppleDock.tsx`, `RoomsPanel.tsx`, `SearchScreen.tsx`, `NowPlayingScreen.tsx`, `kvGet`, `UpdatePopup.tsx`, `LibraryScreen.tsx`, `CollectionScreen`, `kit.tsx`, `MyCollectionScreen.tsx`, `ToonSnow.tsx`, `ActionSheet.tsx`, `FireplacePlayer.tsx`, `Glass.tsx`, `EditProfileScreen.tsx`, `kvSet`, `useNav`, `community.ts`, `AuthScreen.tsx`, `VinylPlayer.tsx`, `ref_expo_linear_gradient`, `skin.ts`, `BeachPlayer.tsx`, `QueueSheet.tsx`, `Flow.tsx`, `PostCard.tsx`, `T.tsx`, `GlassFill`, `Popup.tsx`, `pages.tsx`, `ref_react`, `FindSongSheet.tsx`, `ArtistScreen.tsx`, `perfFlags.ts`, `Sea.tsx`, `QrSheet.tsx`, `RoomScreen.tsx`, `UserScreen.tsx`, `DeckSheet.tsx`, `LoopPost.tsx`, `pop.ts`, `DeckSheet`, `SettingsLook.tsx`, `AppGateLock.tsx`, `currentAccount`, `AccountDrawer.tsx`, `ReactButton.tsx`, `motion.ts`, `HomeMini.tsx`, `MomentsSection.tsx`, `auth.ts`, `FollowRow.tsx`, `ProfileHeroCard.tsx`, `SpaceLyrics.tsx`, `GenresStep.tsx`, `GlassWarning.tsx`, `CardDeck.tsx`, `AlexScreen.tsx`, `CoverCropper.tsx`, `AppIconScreen.tsx`, `GlassLab.tsx`, `AppIconScreen`, `LiveTabScreen`?**
  _High betweenness centrality (0.062) - this node is a cross-community bridge._
- **Should `SmartImage` be split into smaller, more focused modules?**
  _Cohesion score 0.039021549213744906 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `SmartImage`, `useTheme`, `HomeScreen.tsx`, `Text`, `WrapScreen.tsx`, `RoomsPanel.tsx`, `SearchScreen.tsx`, `NowPlayingScreen.tsx`, `kvGet`, `UpdatePopup.tsx`, `LibraryScreen.tsx`, `CollectionScreen`, `fxEngine.ts`, `kit.tsx`, `PlayerProvider.tsx`, `appIcons.ts`, `CodeStage.tsx`, `ThemeProvider.tsx`, `flog`, `ActionSheet.tsx`, `Glass.tsx`, `kvSet`, `mock.ts`, `VinylPlayer.tsx`, `SwipeBack.tsx`, `Flow.tsx`, `audioPlayer.ts`, `T.tsx`, `profile.ts`, `GlassFill`, `FindSongSheet.tsx`, `spotifyImport.ts`, `backup.ts`, `ArtistScreen.tsx`, `coverTint.ts`, `perfFlags.ts`, `rooms.ts`, `QrSheet.tsx`, `GlassLayer.tsx`, `alexBrain.ts`, `ytmusic.ts`, `soundcloudImport.ts`, `DeckSheet.tsx`, `vibrate.ts`, `AppGateLock.tsx`, `MomentsSection.tsx`, `auth.ts`, `GenresStep.tsx`, `touchWatch.ts`, `FileCache`, `lastThumb`, `GlassWarning.tsx`, `liquidEpoch.ts`, `search/layout.ts`, `loadFonts`, `getBrowseSession`, `coverGradient.ts`, `zing.ts`, `RoomSync.tsx`, `ref_react_native_async_storage_async_storage`, `LiveTabScreen`, `currentAppIcon`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.06472892187177902 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `SmartImage`, `HomeScreen.tsx`, `useScreenSize`, `Text`, `db.ts`, `WrapScreen.tsx`, `ThemeStudioScreen.tsx`, `AppleDock.tsx`, `RoomsPanel.tsx`, `SearchScreen.tsx`, `NowPlayingScreen.tsx`, `kvGet`, `UpdatePopup.tsx`, `LibraryScreen.tsx`, `CollectionScreen`, `kit.tsx`, `MyCollectionScreen.tsx`, `PlayerProvider.tsx`, `ThemeProvider.tsx`, `ToonSnow.tsx`, `ActionSheet.tsx`, `Glass.tsx`, `EditProfileScreen.tsx`, `kvSet`, `useNav`, `community.ts`, `ref_react_native`, `ref_expo_linear_gradient`, `SwipeBack.tsx`, `skin.ts`, `QueueSheet.tsx`, `Flow.tsx`, `PostCard.tsx`, `T.tsx`, `GlassFill`, `Popup.tsx`, `ref_react`, `FindSongSheet.tsx`, `Ambient.tsx`, `ArtistScreen.tsx`, `QrSheet.tsx`, `RoomScreen.tsx`, `UserScreen.tsx`, `DeckSheet.tsx`, `LoopPost.tsx`, `pop.ts`, `DeckSheet`, `SettingsLook.tsx`, `AppGateLock.tsx`, `currentAccount`, `ref_shopify_react_native_skia`, `AccountDrawer.tsx`, `Reorderable.tsx`, `HomeMini.tsx`, `MomentsSection.tsx`, `auth.ts`, `FollowRow.tsx`, `ProfileHeroCard.tsx`, `GlassWarning.tsx`, `CardDeck.tsx`, `AlexScreen.tsx`, `CoverCropper.tsx`, `AppIconScreen.tsx`, `AppIconScreen`, `LiveTabScreen`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Should `HomeScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.056578947368421055 - nodes in this community are weakly interconnected._
- **Should `useScreenSize` be split into smaller, more focused modules?**
  _Cohesion score 0.05231724796942188 - nodes in this community are weakly interconnected._