# Graph Report - code  (2026-12-26)

## Corpus Check
- 374 files · ~495,552 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 4795 nodes · 17358 edges · 165 communities (150 shown, 15 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 127 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- useTheme
- Text
- i18n/index.ts
- SmartImage
- ThemeProvider.tsx
- RoomScreen.tsx
- HomeScreen.tsx
- SearchScreen.tsx
- WrapScreen.tsx
- ref_react_native_reanimated
- db.ts
- LibraryScreen.tsx
- CodeStage.tsx
- hapticTick
- appIcons.ts
- LogScreen.tsx
- fxEngine.ts
- ref_react_native
- alex.ts
- UpdatePopup.tsx
- NowPlayingScreen.tsx
- CollectionScreen.tsx
- community.ts
- ytmusic.ts
- useScreenSize
- VinylPlayer.tsx
- Glass.tsx
- auth.ts
- flog
- PlayerProvider.tsx
- DeckSheet.tsx
- 015_music_rooms.sql
- FireplacePlayer.tsx
- TabHeader.tsx
- SwipeBack.tsx
- ActionSheet.tsx
- frames.ts
- currentAccount
- pages.tsx
- audioPlayer.ts
- ArtistScreen.tsx
- QrSheet.tsx
- log
- SettingsLook.tsx
- spotifyImport.ts
- Ambient.tsx
- public.profiles
- GlassLayer.tsx
- MyCollectionScreen.tsx
- AlexMessage.tsx
- AccountDrawer.tsx
- mock.ts
- coverTint.ts
- motion.ts
- applog.ts
- LoopPost.tsx
- types.ts
- ref_react
- downloads.ts
- PlayerTransition.tsx
- LyricsView.tsx
- rooms.ts
- blurLevel.ts
- SpaceLyrics.tsx
- appGate.ts
- kvSet
- usePlayerPick
- backdrop.tsx
- soundcloudImport.ts
- Flow.tsx
- components/layout.ts
- images.ts
- look.ts
- Track
- InsideStep.tsx
- skin.ts
- Popup.tsx
- useDraggable.ts
- EffectOverlay.tsx
- AvatarFrame.tsx
- Room.tsx
- ReactButton.tsx
- beachFlat.ts
- HomeMini.tsx
- backup.ts
- app-update.test.js
- trending-sync/index.ts
- Alex.tsx
- CardFrame.tsx
- RoomCoverPicker.tsx
- TicketPost.tsx
- ProfileHeroCard.tsx
- TopCluster.tsx
- lab-publish.js
- Globe.tsx
- impactAsync
- FloatingDock.tsx
- social.ts
- FileCache
- LeafCanvas
- public.note_player_wanted
- GlassWarning.tsx
- player-cache.mjs
- AlexFlat.tsx
- CardDeck.tsx
- presence.ts
- alexBrain.ts
- AppBackground.tsx
- ref_fs
- liquidEpoch.ts
- 001_init.sql
- 020_notifications.sql
- GlobeTexture
- kvGet
- public
- code-scene.test.js
- ThemeTransition.tsx
- crashReports.ts
- code-player.test.js
- import-missing.test.js
- ToonSnow.tsx
- loadFonts
- song-order.test.js
- selectionAsync
- searchMusic
- coverGradient.ts
- zing.ts
- GlassLab.tsx
- MiniPlayer.tsx
- MuseumScreen.tsx
- leaves.ts
- android-signing.js
- FindSongSheet.tsx
- RoomSync.tsx
- walk
- AudioModeSheet.tsx
- CoverCropper
- playerStage.ts
- snowflakes.ts
- lab-prune.js
- android-release-tuning.js
- Ctx
- LibraryView.tsx
- VinylProps
- scenes.ts
- public.post_rows
- GlobeHandle
- Bridge
- historyPause.ts
- rangeDownload.ts
- userLink
- Props
- 007_trending.sql
- 014_donations.sql
- DotMark.tsx
- setAlexLook
- setAppIcon
- NativeIcons
- polyfills.ts
- 010_app_gate.sql

## God Nodes (most connected - your core abstractions)
1. `Text()` - 395 edges
2. `useTheme()` - 328 edges
3. `Tap()` - 285 edges
4. `useT()` - 265 edges
5. `log()` - 186 edges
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
- `clear()` --indirect_call--> `clearLog()`  [INFERRED]
  src/screens/LogScreen.tsx → src/data/applog.ts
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

## Communities (165 total, 15 thin omitted)

### Community 0 - "useTheme"
Cohesion: 0.06
Nodes (84): useContentInsets(), ToonBadge(), PlayerArt, SearchArt, Card, LookShelf(), ShelfHandle, EnterFrom (+76 more)

### Community 1 - "Text"
Cohesion: 0.05
Nodes (99): CommentsPopup(), label(), Depth(), SideButton(), OutputChip(), EightPage(), FollowRow, Person (+91 more)

### Community 2 - "i18n/index.ts"
Cohesion: 0.05
Nodes (88): Alex(), AlexBubble(), open(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin (+80 more)

### Community 3 - "SmartImage"
Cohesion: 0.05
Nodes (86): Cover(), SmartImage(), DOTS, CloseZone(), QueueSheet, Slider(), useSoundSheet(), localCover() (+78 more)

### Community 4 - "ThemeProvider.tsx"
Cohesion: 0.04
Nodes (80): hits, setAutoLensHandler(), setAutoLensState(), setBlurPick(), migrateMaterial(), HomeArt, LINE, paint() (+72 more)

### Community 5 - "RoomScreen.tsx"
Cohesion: 0.06
Nodes (81): useActionSheet(), CreateRoomPopup(), myPlaylists(), Modal(), alpha(), Avatar(), AVATAR_COLORS, canCopy() (+73 more)

### Community 6 - "HomeScreen.tsx"
Cohesion: 0.05
Nodes (82): HOME_TAB_ORDER, readCovers(), regionLabel(), cacheGet(), getTopArtists(), isSaved(), setSaved(), useDbVersion() (+74 more)

### Community 7 - "SearchScreen.tsx"
Cohesion: 0.05
Nodes (79): play(), prefetchThumbs(), useDockCollapse(), RowDots(), useSearchLayout(), Discover, loadTaste(), opened (+71 more)

### Community 8 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (90): release(), hapticSnap(), GREY_DARK, GREY_LIGHT, Star(), styles, toon, TOON_STARS (+82 more)

### Community 9 - "ref_react_native_reanimated"
Cohesion: 0.04
Nodes (65): AM, amBottom(), amEndPadding(), AppleDock(), armHold(), begin(), squish(), startLensUI() (+57 more)

### Community 10 - "db.ts"
Cohesion: 0.06
Nodes (73): renderBody(), AttachPicker(), section(), composerListeners, entryToAttach(), myTracks(), styles, trackToAttach() (+65 more)

### Community 12 - "LibraryScreen.tsx"
Cohesion: 0.04
Nodes (62): squareRadius(), ToonBlock(), TOON_GAP, ToonFill(), ToonTile(), ProfileTab, openMyQr(), scanQr() (+54 more)

### Community 13 - "CodeStage.tsx"
Cohesion: 0.06
Nodes (59): Area, Clock, CODE_FONT, CodeStage(), CURSOR, Data, drawTokens(), picture() (+51 more)

### Community 14 - "hapticTick"
Cohesion: 0.07
Nodes (51): H, h(), hapticTick(), set(), AboutStep(), AGE_IDS, AGES, Chip() (+43 more)

### Community 15 - "appIcons.ts"
Cohesion: 0.03
Nodes (7): AppIcon, native, PARTNER_ICONS, WORD_COLORS, WORD_SHAPES, WordColor, WordShape

### Community 16 - "LogScreen.tsx"
Cohesion: 0.06
Nodes (54): DayMeta, fmtTime(), getDayLines(), getLog(), KEEP_DAYS, listLogDays(), LogLine, LogTag (+46 more)

### Community 17 - "fxEngine.ts"
Cohesion: 0.04
Nodes (55): solo(), showToast(), Api, Buf, buildChain(), cacheDir(), Ctx, eq (+47 more)

### Community 18 - "ref_react_native"
Cohesion: 0.05
Nodes (43): AppGateLock(), styles, Airplay, airplay(), Route, FollowerStack(), styles, ARTIST_W (+35 more)

### Community 19 - "alex.ts"
Cohesion: 0.03
Nodes (15): ACC, ALEX_ACCESSORIES, ALEX_GLOW, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid (+7 more)

### Community 20 - "UpdatePopup.tsx"
Cohesion: 0.08
Nodes (52): Ask, Bar(), firstStep(), go(), Icon(), offerUpdate(), Sheet(), startUpdate() (+44 more)

### Community 21 - "NowPlayingScreen.tsx"
Cohesion: 0.07
Nodes (50): useSheetOpen(), useBounce(), RestingPlayer(), usePlayerTransition(), cache, render(), VectorIcon(), crumb() (+42 more)

### Community 22 - "CollectionScreen.tsx"
Cohesion: 0.05
Nodes (47): Action, sheet(), useSongMenu(), setPlaylistPublic(), batchOf(), downloadProgress(), DownloadState, deleteAppFile() (+39 more)

### Community 23 - "community.ts"
Cohesion: 0.08
Nodes (49): load(), remove(), send(), styles, cache, load(), send(), styles (+41 more)

### Community 24 - "ytmusic.ts"
Cohesion: 0.07
Nodes (48): albumPlaylistId(), ArtistPage, artistsOf(), AudioInfo, browse(), CARD_KINDS, CardKind, CLIENTS (+40 more)

### Community 25 - "useScreenSize"
Cohesion: 0.06
Nodes (36): DarkGlass(), computeSlots(), Geometry, GridResult, moveId(), Rect, slotIndexAt(), MaskedView (+28 more)

### Community 26 - "VinylPlayer.tsx"
Cohesion: 0.09
Nodes (45): markRender(), PlayerDots(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri() (+37 more)

### Community 27 - "Glass.tsx"
Cohesion: 0.07
Nodes (40): AG, AppleGlass(), EDGE, GlassInsideCtx, GlassNowCtx, hasIosDockGlass, LG, LGModule (+32 more)

### Community 28 - "auth.ts"
Cohesion: 0.10
Nodes (46): AuthError, callReset(), changeUsername(), chooseUsername(), cleanUsername(), continueAsGuest(), Current, EMAIL_RE (+38 more)

### Community 29 - "flog"
Cohesion: 0.12
Nodes (39): alone(), applyMode(), bufferSource(), buildEq(), cancelDip(), catchUp(), chainKey(), context() (+31 more)

### Community 30 - "PlayerProvider.tsx"
Cohesion: 0.07
Nodes (41): bigThumb(), bgStats, setLastPlaySecs(), localUri(), makeT(), artistKey(), GENRE_QUERY, genreCache (+33 more)

### Community 31 - "DeckSheet.tsx"
Cohesion: 0.08
Nodes (42): DeckKey(), DeckSheet(), press(), show(), FADE, LabelStyle, SLEEP, SPEED (+34 more)

### Community 32 - "015_music_rooms.sql"
Cohesion: 0.11
Nodes (30): public.create_room(), public.end_room(), public.free_room_code(), public.is_room_member(), public.join_room(), public.leave_room(), public.rejoin_room(), public.room_code_attempts (+22 more)

### Community 33 - "FireplacePlayer.tsx"
Cohesion: 0.07
Nodes (32): getLiveRate(), BACK, BLOWN, candle(), CandleFlame(), CANDLES, capL(), clock() (+24 more)

### Community 34 - "TabHeader.tsx"
Cohesion: 0.07
Nodes (34): circle, HEADER_SIDE, MaskedView, ScrollEdge(), StatusVeil(), styles, BenchState, clearBench() (+26 more)

### Community 35 - "SwipeBack.tsx"
Cohesion: 0.08
Nodes (36): beginMotion(), endMotion(), jsTick(), look(), changed(), down, lift(), onHomeBar() (+28 more)

### Community 36 - "ActionSheet.tsx"
Cohesion: 0.06
Nodes (30): ActionSheetProvider(), goArtist(), headerOf(), songActions(), Confirm, Content, CustomBody, ExtraAction (+22 more)

### Community 37 - "frames.ts"
Cohesion: 0.05
Nodes (14): LayeredFrame, WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FRAME_SWINGS, FrameFx (+6 more)

### Community 38 - "currentAccount"
Cohesion: 0.13
Nodes (36): currentAccount(), copyIntoApp(), rebaseAppFile(), profile, checkNameTag(), CoverTone, CropRect, deleteFile() (+28 more)

### Community 39 - "pages.tsx"
Cohesion: 0.08
Nodes (35): APath, at(), Band, Bands(), clock(), EqPage(), FadePage(), FOOT_H (+27 more)

### Community 40 - "audioPlayer.ts"
Cohesion: 0.10
Nodes (28): applyVolume(), askNotifyOnce(), crossfadeTick(), endCrossfade(), getPlayer(), getUserVolume(), hasNext(), keys (+20 more)

### Community 41 - "ArtistScreen.tsx"
Cohesion: 0.10
Nodes (27): FadeBottom(), MaskedView, Ctx, GlassScroll(), EdgeFade(), MaskedView, PICK_W, PickCard() (+19 more)

### Community 42 - "QrSheet.tsx"
Cohesion: 0.11
Nodes (26): renderHead(), CenterItem, CenterMenu(), Me, CountryPicker(), fold(), Picker(), styles (+18 more)

### Community 43 - "log"
Cohesion: 0.10
Nodes (34): report(), endMotionAny(), heapMB(), JankMonitor(), M, marks, P, perfFlush() (+26 more)

### Community 44 - "SettingsLook.tsx"
Cohesion: 0.09
Nodes (33): LabStamp(), Stamp, STAMP, styles, two(), when(), LookCard(), lookSkin() (+25 more)

### Community 45 - "spotifyImport.ts"
Cohesion: 0.09
Nodes (35): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+27 more)

### Community 46 - "Ambient.tsx"
Cohesion: 0.08
Nodes (31): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+23 more)

### Community 47 - "public.profiles"
Cohesion: 0.12
Nodes (30): public.posts, public.profiles, follows_followee, post_comments_post, post_likes_user, public.comment_rows(), public.follows, public.post_comments (+22 more)

### Community 48 - "GlassLayer.tsx"
Cohesion: 0.09
Nodes (26): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+18 more)

### Community 49 - "MyCollectionScreen.tsx"
Cohesion: 0.13
Nodes (30): hapticPress(), BlurView(), landDockStrip(), addToCollection(), buildPlaces(), CAPACITY, collectionCount(), collectionHas() (+22 more)

### Community 50 - "AlexMessage.tsx"
Cohesion: 0.11
Nodes (31): AlexButton(), AlexMessageHost(), dismiss(), end(), play(), close(), emit(), Kind (+23 more)

### Community 51 - "AccountDrawer.tsx"
Cohesion: 0.11
Nodes (27): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+19 more)

### Community 52 - "mock.ts"
Cohesion: 0.10
Nodes (29): fetchSharedPlaylist(), cancelImport(), ImportFrom, ImportStep, parseYouTubeList(), put(), startImport(), end() (+21 more)

### Community 53 - "coverTint.ts"
Cohesion: 0.10
Nodes (27): thumbCandidates(), build(), CoverTint, hex(), hsl(), pickHue(), rgba(), subs (+19 more)

### Community 54 - "motion.ts"
Cohesion: 0.09
Nodes (28): CASS_H, CASS_W, Cassette(), Hub, HUBS, Reels, Screw(), Shell (+20 more)

### Community 55 - "applog.ts"
Cohesion: 0.12
Nodes (28): AppUpdater(), musicBusy(), stopMusic(), activeAt, blackBox(), chunkKey(), clearLog(), crumbs (+20 more)

### Community 56 - "LoopPost.tsx"
Cohesion: 0.11
Nodes (26): InlineHandle, BoldIcon(), BURST_IN, COUNT_IN, MaskView, notchPath(), PLANE_D, RepostIcon() (+18 more)

### Community 57 - "types.ts"
Cohesion: 0.11
Nodes (27): GlassMaterial, LensMaterial, en, Language, vi, AccentId, defaultTheme, PopSettings (+19 more)

### Community 58 - "ref_react"
Cohesion: 0.10
Nodes (24): dayFor(), FREE, GRADS, MomentId, MomentsSection(), open(), OFFICE, saved() (+16 more)

### Community 59 - "downloads.ts"
Cohesion: 0.13
Nodes (29): quick(), getDownloads(), backfillCovers(), Batch, batches, busy, cancelBatch(), coverKey() (+21 more)

### Community 60 - "PlayerTransition.tsx"
Cohesion: 0.09
Nodes (23): Freeze(), Pending, Suspender(), ArtSlab(), GlassInside(), NoLens(), HeavyContext, LIGHT_OPEN (+15 more)

### Community 61 - "LyricsView.tsx"
Cohesion: 0.11
Nodes (29): useHeavyReady(), buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine (+21 more)

### Community 62 - "rooms.ts"
Cohesion: 0.16
Nodes (29): send(), Active, activeSubs, createRoom(), endLive(), entries, Entry, entry() (+21 more)

### Community 63 - "blurLevel.ts"
Cohesion: 0.12
Nodes (24): BLUR_PICKS, BLUR_REDUCTION, BlurAuto, BlurLevel, BlurPick, born, countLiveBlur(), FRESH (+16 more)

### Community 64 - "SpaceLyrics.tsx"
Cohesion: 0.13
Nodes (25): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+17 more)

### Community 65 - "appGate.ts"
Cohesion: 0.10
Nodes (24): supabase, read(), appBuildNumber(), channelName(), check(), GateState, getState(), listeners (+16 more)

### Community 66 - "kvSet"
Cohesion: 0.14
Nodes (25): noteJank(), About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout() (+17 more)

### Community 67 - "usePlayerPick"
Cohesion: 0.15
Nodes (23): MiniLine(), partAt(), LeftSong(), TapePage(), usePlayerActive(), usePlayerPick(), useProgress(), Caret() (+15 more)

### Community 68 - "backdrop.tsx"
Cohesion: 0.14
Nodes (20): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+12 more)

### Community 69 - "soundcloudImport.ts"
Cohesion: 0.13
Nodes (25): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), matchUpload() (+17 more)

### Community 70 - "Flow.tsx"
Cohesion: 0.21
Nodes (22): AlexPixel, countryName(), AboutFlow(), AboutStep, Cta(), deviceLanguage(), FlowTop(), fold() (+14 more)

### Community 71 - "components/layout.ts"
Cohesion: 0.14
Nodes (22): DropPreview(), clamp(), computeLayout(), dockRect(), dockSize(), edgeVertical(), FULL_LENGTH, isVertical() (+14 more)

### Community 72 - "images.ts"
Cohesion: 0.14
Nodes (18): pickRoomFile(), pickRoomPhoto(), holdPortrait(), pickSquareImage(), pickSquareImageInner(), releasePortrait(), saveToApp(), apply() (+10 more)

### Community 73 - "look.ts"
Cohesion: 0.14
Nodes (14): bar(), DeckLook, deckLook(), hsl(), hueOf(), Marks, Piece, Scale() (+6 more)

### Community 74 - "Track"
Cohesion: 0.13
Nodes (22): Item, HeardItem, ListenStats, PlayContext, RecentItem, Taste, WrapData, isDownloaded() (+14 more)

### Community 75 - "InsideStep.tsx"
Cohesion: 0.12
Nodes (19): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+11 more)

### Community 76 - "skin.ts"
Cohesion: 0.12
Nodes (18): cache, cartoon(), DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT, haze(), material() (+10 more)

### Community 77 - "Popup.tsx"
Cohesion: 0.13
Nodes (18): InputBody(), Btn, clear(), middle(), PATCH, Piece(), PopCovers(), PopGrab() (+10 more)

### Community 78 - "useDraggable.ts"
Cohesion: 0.16
Nodes (18): dockCell(), targetPosition(), anchorKey(), isOver(), LiveAnchor, mergeSlot(), Rect, Target (+10 more)

### Community 79 - "EffectOverlay.tsx"
Cohesion: 0.19
Nodes (20): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+12 more)

### Community 80 - "AvatarFrame.tsx"
Cohesion: 0.19
Nodes (20): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+12 more)

### Community 81 - "Room.tsx"
Cohesion: 0.19
Nodes (20): AG, APath, back(), floor(), isHex(), Mic, mix(), n1() (+12 more)

### Community 82 - "ReactButton.tsx"
Cohesion: 0.18
Nodes (17): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+9 more)

### Community 83 - "beachFlat.ts"
Cohesion: 0.13
Nodes (17): BeachScene, buildBeach(), band(), foamShape(), swellShape(), waterShape(), lobes(), Map (+9 more)

### Community 84 - "HomeMini.tsx"
Cohesion: 0.15
Nodes (15): Covers, EditHome(), H, HomeResetButton(), Look, Mini, Pic(), Row() (+7 more)

### Community 85 - "backup.ts"
Cohesion: 0.20
Nodes (19): CHECKED(), collectionBridge, HASH(), hashOf(), MARK(), markBackupDirty(), markNow(), quietFor() (+11 more)

### Community 86 - "app-update.test.js"
Cohesion: 0.12
Nodes (14): entry(), fs, OUT, path, source(), assert, fs, mod (+6 more)

### Community 87 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 88 - "Alex.tsx"
Cohesion: 0.18
Nodes (14): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, effectiveLook() (+6 more)

### Community 89 - "CardFrame.tsx"
Cohesion: 0.18
Nodes (17): SwayLayer(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES, FlyingSleigh() (+9 more)

### Community 90 - "RoomCoverPicker.tsx"
Cohesion: 0.16
Nodes (15): popupFill(), cleanTag(), ProfileEditSheet(), styles, albumItems(), CARD_IN, Item, RoomCoverPicker() (+7 more)

### Community 91 - "TicketPost.tsx"
Cohesion: 0.15
Nodes (15): ActionBox(), Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg() (+7 more)

### Community 92 - "ProfileHeroCard.tsx"
Cohesion: 0.18
Nodes (14): CookieAvatar(), Grey(), onImagePill(), onImageText(), Icon, MaskView, ProfileHeroCard(), ProfileRound (+6 more)

### Community 93 - "TopCluster.tsx"
Cohesion: 0.17
Nodes (15): openAccountDrawer(), CLUSTER_W, styles, TopCluster(), useAccountMenu(), fetchNotifications(), markAllRead(), Noti (+7 more)

### Community 94 - "lab-publish.js"
Cohesion: 0.15
Nodes (14): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, keysOf() (+6 more)

### Community 95 - "Globe.tsx"
Cohesion: 0.16
Nodes (12): fx(), Globe, Props, RECTS, hsl(), hueOf(), TEX_SCALE, text() (+4 more)

### Community 96 - "impactAsync"
Cohesion: 0.14
Nodes (17): create(), longPress(), toggle(), follow(), open(), impactAsync(), notificationAsync(), run() (+9 more)

### Community 97 - "FloatingDock.tsx"
Cohesion: 0.15
Nodes (13): DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles, withAlpha(), DOCK_GAP (+5 more)

### Community 98 - "social.ts"
Cohesion: 0.26
Nodes (15): post(), AttachKind, Author, createPost(), deletePost(), isServerId(), key(), POST_MAX (+7 more)

### Community 99 - "FileCache"
Cohesion: 0.23
Nodes (5): cacheLog(), FileCache, ICache, getSession(), warmSessionIfReady()

### Community 100 - "LeafCanvas"
Cohesion: 0.41
Nodes (16): AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas(), pickEffect() (+8 more)

### Community 101 - "public.note_player_wanted"
Cohesion: 0.19
Nodes (8): public.player_wanted, public.refresh_player_wanted(), public.upload_problem_log(), device_logs_player_wanted, player_wanted_seen_last_seen, public.note_player_wanted(), public.player_wanted_seen, public.refresh_player_wanted()

### Community 102 - "GlassWarning.tsx"
Cohesion: 0.16
Nodes (8): Ask, beforeGlass(), GlassWarningHost(), memoryGb(), open(), PICKS, shouldWarn(), styles

### Community 103 - "player-cache.mjs"
Cohesion: 0.13
Nodes (6): cache, dir, DirCache, require, t0, written

### Community 104 - "AlexFlat.tsx"
Cohesion: 0.19
Nodes (9): Alex2D, EYES, Face, faceOf(), rgbOf(), shade(), useFlatGaze(), TabFadeCtx (+1 more)

### Community 105 - "CardDeck.tsx"
Cohesion: 0.19
Nodes (11): CardDeck(), Deck(), goTo(), settle(), DeckCard(), DeckItem, mod(), Props (+3 more)

### Community 106 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 107 - "alexBrain.ts"
Cohesion: 0.19
Nodes (14): AlexPhase, BASE_EN, BASE_VI, baseFor(), inflight, isStudent(), moodAt(), now (+6 more)

### Community 108 - "AppBackground.tsx"
Cohesion: 0.32
Nodes (11): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), TOON_SCENES, ToonBackground(), VideoBg() (+3 more)

### Community 109 - "ref_fs"
Cohesion: 0.14
Nodes (9): fs, j, fs, j, n, fs, j, fs (+1 more)

### Community 110 - "liquidEpoch.ts"
Cohesion: 0.15
Nodes (8): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch(), useLiquidEpochIf()

### Community 111 - "001_init.sql"
Cohesion: 0.20
Nodes (9): on_auth_user_created, posts_user_time, public.handle_new_user(), public.login_email(), public.username_exists(), public.my_about(), public.set_about(), public.user_about (+1 more)

### Community 112 - "020_notifications.sql"
Cohesion: 0.29
Nodes (11): notifications_user_new, notify_comment, notify_follow, notify_live, notify_repost, public.notifications, public.notify_comment(), public.notify_follow() (+3 more)

### Community 113 - "GlobeTexture"
Cohesion: 0.32
Nodes (4): GlobeTexture, CollectionItem, itemKey(), Place

### Community 114 - "kvGet"
Cohesion: 0.28
Nodes (11): kvGet(), all(), load(), markPostRead(), subs, COVERS(), coverUrl(), HASHES() (+3 more)

### Community 115 - "public"
Cohesion: 0.15
Nodes (7): public.handle_new_user(), public.set_username(), public.library_backups, public.change_username(), public.user_by_username(), limit_library_backup, public.limit_library_backup()

### Community 116 - "code-scene.test.js"
Cohesion: 0.17
Nodes (8): assert, fs, mod, path, shaders, src, test, ts

### Community 117 - "ThemeTransition.tsx"
Cohesion: 0.18
Nodes (8): ThemeEffect, Ctx, EFFECT_OF, loadSkiaImage(), Point, Shot, ThemeTransition(), TransitionContext

### Community 118 - "crashReports.ts"
Cohesion: 0.21
Nodes (8): AFFECTED, installedNativeVersion(), UpdateNotice(), crashReportsOn(), setCrashReports(), subs, useCrashReports(), initSentry()

### Community 119 - "code-player.test.js"
Cohesion: 0.17
Nodes (9): assert, fs, HOOK, mod, path, src, test, ts (+1 more)

### Community 120 - "import-missing.test.js"
Cohesion: 0.18
Nodes (10): assert, fill(), fs, mod, path, pure, src, test (+2 more)

### Community 121 - "ToonSnow.tsx"
Cohesion: 0.26
Nodes (10): SkinFill(), SkinKind, FallingFlake, Flake(), LAYERS, rng(), SnowCap, snowCapPath() (+2 more)

### Community 123 - "song-order.test.js"
Cohesion: 0.18
Nodes (8): assert, fs, list, mod, path, src, test, ts

### Community 124 - "selectionAsync"
Cohesion: 0.18
Nodes (9): toggle(), pick(), selectionAsync(), toggle(), go(), CoverRing(), fmtTime(), ringOf() (+1 more)

### Community 125 - "searchMusic"
Cohesion: 0.24
Nodes (10): allButOne(), collect(), searchFiltered(), searchMusic(), searchOnce(), searchYouTube(), add(), topCard() (+2 more)

### Community 126 - "coverGradient.ts"
Cohesion: 0.35
Nodes (9): accentOf(), cache, coverGradient(), css(), fromHsl(), gradientOf(), palette(), Rgb (+1 more)

### Community 127 - "zing.ts"
Cohesion: 0.38
Nodes (8): LyricLine, call(), h256(), norm(), sign(), timed(), warm(), zingLyrics()

### Community 128 - "GlassLab.tsx"
Cohesion: 0.33
Nodes (9): liquidGlassModule, Btn(), Busy(), Card(), CroppedGlass(), GlassLab(), MATERIALS, RimTest() (+1 more)

### Community 129 - "MiniPlayer.tsx"
Cohesion: 0.24
Nodes (7): MP_THICKNESS, useFrame(), clampV(), MiniPlayer(), pressIn(), styles, GLIDE

### Community 130 - "MuseumScreen.tsx"
Cohesion: 0.36
Nodes (9): capKey(), dayKey(), MuseumScreen(), cell(), fmtMin(), pickFor(), Pick, pickKey() (+1 more)

### Community 131 - "leaves.ts"
Cohesion: 0.29
Nodes (8): almond(), drawLeaf(), f(), LEAF_COLORS, LEAF_SVGS, midrib(), serrated(), sideVeins()

### Community 132 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 133 - "FindSongSheet.tsx"
Cohesion: 0.42
Nodes (8): clock(), FindSongSheet(), hear(), quiet(), preview(), MissingSong, findClosest(), searchLine()

### Community 134 - "RoomSync.tsx"
Cohesion: 0.42
Nodes (8): myPosition(), RoomSync(), Sync(), markRoomStarted(), publishNowPlaying(), roomPlaylistTracks(), setRoomPlayerBridge(), useRoom()

### Community 135 - "walk"
Cohesion: 0.28
Nodes (7): argb(), genreOf(), getGenres(), headerTitle(), rawCard(), walk(), txt()

### Community 136 - "AudioModeSheet.tsx"
Cohesion: 0.39
Nodes (6): AudioModeHost(), closed(), openAudioMode(), setShown(), subs, useShown()

### Community 137 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 138 - "playerStage.ts"
Cohesion: 0.32
Nodes (6): listeners, Stage, stage, subscribe(), useAmbientOff(), usePlayerUp()

### Community 139 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 140 - "lab-prune.js"
Cohesion: 0.29
Nodes (4): { createClient }, db, fs, manifest()

### Community 141 - "android-release-tuning.js"
Cohesion: 0.29
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 143 - "LibraryView.tsx"
Cohesion: 0.29
Nodes (6): Box, place(), Sort, styles, ViewItem, LibraryLayout

### Community 145 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 146 - "public.post_rows"
Cohesion: 0.48
Nodes (6): public.post_rows(), public.reposts, public.shared_playlists, reposts_post, reposts_time, shared_playlists_user

### Community 149 - "historyPause.ts"
Cohesion: 0.67
Nodes (3): apply(), listeners, setHistoryPaused()

### Community 150 - "rangeDownload.ts"
Cohesion: 0.83
Nodes (3): fetchRange(), fs(), rangeDownload()

### Community 151 - "userLink"
Cohesion: 0.50
Nodes (4): userLink(), shareMine(), shareMine(), shareProfile()

### Community 153 - "007_trending.sql"
Cohesion: 0.83
Nodes (3): public.trending_top(), public.trending_weekly, trending_weekly_region_week

### Community 154 - "014_donations.sql"
Cohesion: 0.67
Nodes (3): donations_received_on_idx, public.donation_milestones, public.donations

### Community 156 - "setAlexLook"
Cohesion: 0.67
Nodes (3): setAlexLook(), pick(), rename()

### Community 157 - "setAppIcon"
Cohesion: 0.67
Nodes (3): applyOnLeave(), nativeIcon(), setAppIcon()

## Knowledge Gaps
- **15 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `log()` connect `log` to `useTheme`, `i18n/index.ts`, `SmartImage`, `ThemeProvider.tsx`, `RoomScreen.tsx`, `HomeScreen.tsx`, `SearchScreen.tsx`, `WrapScreen.tsx`, `LibraryScreen.tsx`, `CodeStage.tsx`, `hapticTick`, `appIcons.ts`, `LogScreen.tsx`, `fxEngine.ts`, `ref_react_native`, `UpdatePopup.tsx`, `NowPlayingScreen.tsx`, `ytmusic.ts`, `VinylPlayer.tsx`, `Glass.tsx`, `auth.ts`, `flog`, `PlayerProvider.tsx`, `DeckSheet.tsx`, `TabHeader.tsx`, `SwipeBack.tsx`, `ActionSheet.tsx`, `currentAccount`, `audioPlayer.ts`, `QrSheet.tsx`, `spotifyImport.ts`, `GlassLayer.tsx`, `AlexMessage.tsx`, `mock.ts`, `coverTint.ts`, `applog.ts`, `ref_react`, `downloads.ts`, `rooms.ts`, `appGate.ts`, `kvSet`, `soundcloudImport.ts`, `Track`, `InsideStep.tsx`, `useDraggable.ts`, `backup.ts`, `TopCluster.tsx`, `impactAsync`, `FileCache`, `GlassWarning.tsx`, `alexBrain.ts`, `liquidEpoch.ts`, `crashReports.ts`, `loadFonts`, `searchMusic`, `coverGradient.ts`, `zing.ts`, `FindSongSheet.tsx`, `RoomSync.tsx`, `setAppIcon`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Should `useTheme` be split into smaller, more focused modules?**
  _Cohesion score 0.059102402022756004 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `useTheme`, `i18n/index.ts`, `SmartImage`, `ThemeProvider.tsx`, `RoomScreen.tsx`, `HomeScreen.tsx`, `SearchScreen.tsx`, `WrapScreen.tsx`, `ref_react_native_reanimated`, `db.ts`, `LibraryScreen.tsx`, `hapticTick`, `LogScreen.tsx`, `ref_react_native`, `UpdatePopup.tsx`, `NowPlayingScreen.tsx`, `CollectionScreen.tsx`, `community.ts`, `useScreenSize`, `VinylPlayer.tsx`, `Glass.tsx`, `auth.ts`, `DeckSheet.tsx`, `FireplacePlayer.tsx`, `TabHeader.tsx`, `ActionSheet.tsx`, `pages.tsx`, `ArtistScreen.tsx`, `QrSheet.tsx`, `SettingsLook.tsx`, `MyCollectionScreen.tsx`, `AlexMessage.tsx`, `AccountDrawer.tsx`, `motion.ts`, `LoopPost.tsx`, `ref_react`, `LyricsView.tsx`, `SpaceLyrics.tsx`, `usePlayerPick`, `Flow.tsx`, `look.ts`, `InsideStep.tsx`, `Popup.tsx`, `ReactButton.tsx`, `HomeMini.tsx`, `RoomCoverPicker.tsx`, `TicketPost.tsx`, `ProfileHeroCard.tsx`, `FloatingDock.tsx`, `GlassWarning.tsx`, `CardDeck.tsx`, `selectionAsync`, `GlassLab.tsx`, `MuseumScreen.tsx`, `FindSongSheet.tsx`, `CoverCropper`, `LibraryView.tsx`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `Text` be split into smaller, more focused modules?**
  _Cohesion score 0.05292792792792793 - nodes in this community are weakly interconnected._
- **Why does `useTheme()` connect `useTheme` to `Text`, `i18n/index.ts`, `SmartImage`, `ThemeProvider.tsx`, `RoomScreen.tsx`, `HomeScreen.tsx`, `SearchScreen.tsx`, `WrapScreen.tsx`, `ref_react_native_reanimated`, `db.ts`, `LibraryScreen.tsx`, `hapticTick`, `LogScreen.tsx`, `ref_react_native`, `UpdatePopup.tsx`, `NowPlayingScreen.tsx`, `CollectionScreen.tsx`, `community.ts`, `useScreenSize`, `Glass.tsx`, `PlayerProvider.tsx`, `DeckSheet.tsx`, `TabHeader.tsx`, `SwipeBack.tsx`, `ActionSheet.tsx`, `ArtistScreen.tsx`, `QrSheet.tsx`, `SettingsLook.tsx`, `Ambient.tsx`, `MyCollectionScreen.tsx`, `AlexMessage.tsx`, `AccountDrawer.tsx`, `LoopPost.tsx`, `ref_react`, `PlayerTransition.tsx`, `usePlayerPick`, `backdrop.tsx`, `Flow.tsx`, `components/layout.ts`, `InsideStep.tsx`, `Popup.tsx`, `useDraggable.ts`, `HomeMini.tsx`, `RoomCoverPicker.tsx`, `TicketPost.tsx`, `ProfileHeroCard.tsx`, `FloatingDock.tsx`, `GlassWarning.tsx`, `CardDeck.tsx`, `AppBackground.tsx`, `ThemeTransition.tsx`, `MiniPlayer.tsx`, `MuseumScreen.tsx`, `CoverCropper`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Should `i18n/index.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.04600179694519317 - nodes in this community are weakly interconnected._
- **Should `SmartImage` be split into smaller, more focused modules?**
  _Cohesion score 0.04625928041119361 - nodes in this community are weakly interconnected._