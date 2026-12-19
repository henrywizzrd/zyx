# Graph Report - code  (2026-12-19)

## Corpus Check
- 306 files · ~397,473 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 3641 nodes · 13213 edges · 138 communities (128 shown, 10 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 86 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- WrapScreen.tsx
- MyCollectionScreen.tsx
- LogScreen.tsx
- ytmusic.ts
- types.ts
- AudioModeSheet.tsx
- ref_react_native
- ref_react
- NowPlayingScreen.tsx
- appIcons.ts
- Glass.tsx
- fxEngine.ts
- kvSet
- SectionScreen.tsx
- alex.ts
- T.tsx
- auth.ts
- Text
- useTheme
- HaloPlayer.tsx
- useContentInsets
- HomeScreen.tsx
- rooms.ts
- LibraryScreen.tsx
- VinylPlayer.tsx
- PlayerProvider.tsx
- db.ts
- GlassLayer.tsx
- applog.ts
- spotifyImport.ts
- frames.ts
- Tap.tsx
- audioPlayer.ts
- JankMonitor.tsx
- LookStep.tsx
- community.ts
- SettingsScreen.tsx
- profile.ts
- i18n/index.ts
- downloads.ts
- ref_react_native_reanimated
- ProfileHeroCard.tsx
- perfFlags.ts
- ThemeProvider.tsx
- player-cache.mjs
- Ambient.tsx
- CollectionScreen.tsx
- currentAccount
- ActionSheet.tsx
- soundcloudImport.ts
- EditProfileScreen.tsx
- HomeBento.tsx
- AppleDock.tsx
- log
- FollowRow.tsx
- LyricsView.tsx
- RoomsPanel.tsx
- SearchScreen.tsx
- ThemeStudioScreen.tsx
- useDraggable.ts
- kit.tsx
- AlexBubble.tsx
- PlayerTransition.tsx
- AvatarFrame.tsx
- layout.ts
- appGate.ts
- AdminScreen.tsx
- PostCard.tsx
- ReactButton.tsx
- RoomScreen.tsx
- EffectOverlay.tsx
- skin.ts
- lyrics.ts
- presets.ts
- Flow.tsx
- BordersScreen.tsx
- LoopPost.tsx
- RoomCoverPicker.tsx
- NotificationsScreen.tsx
- AuthGate.tsx
- trending-sync/index.ts
- ZyxDock.tsx
- backdrop.tsx
- pop.ts
- SpaceLyrics.tsx
- TicketPost.tsx
- Nav.tsx
- FloatingDock.tsx
- country.ts
- MomentsSection.tsx
- GenresStep.tsx
- AlexFlat.tsx
- UserScreen.tsx
- recommend.ts
- LeafCanvas
- presence.ts
- lab-publish.js
- Alex.tsx
- MiniPlayer.tsx
- getPlaylists
- AlexScreen.tsx
- InsideStep.tsx
- AccountDrawer
- coverGradient.ts
- coverTint.ts
- AppleDock
- liquidEpoch.ts
- AppIconScreen.tsx
- AppBackground.tsx
- ref_fs
- leaves.ts
- android-signing.js
- getPlaylistTracks
- genreCache.ts
- NotificationsScreen
- smokeTones.ts
- loadFonts
- android-release-tuning.js
- CoverCropper
- alexEyes.ts
- AppIconScreen
- ThemeTransition.tsx
- snowflakes.ts
- lab-prune.js
- FxSource
- VinylProps
- scenes.ts
- Ctx
- Bridge
- buildChain
- SmokeSky
- build-number.js
- rangeDownload.ts
- Props
- setAppIcon
- NativeIcons

## God Nodes (most connected - your core abstractions)
1. `Text()` - 330 edges
2. `useTheme()` - 293 edges
3. `Tap()` - 245 edges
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

## Communities (138 total, 10 thin omitted)

### Community 0 - "WrapScreen.tsx"
Cohesion: 0.06
Nodes (84): Star(), styles, WrapPill(), open(), getWrapData(), wrapReady(), yearSpan(), artistCode() (+76 more)

### Community 1 - "MyCollectionScreen.tsx"
Cohesion: 0.06
Nodes (53): fx(), Globe, GlobeHandle, Props, RECTS, GlobeTexture, hsl(), hueOf() (+45 more)

### Community 3 - "LogScreen.tsx"
Cohesion: 0.07
Nodes (55): DayMeta, dayOf(), fmtTime(), getDayLines(), getLog(), KEEP_DAYS, listLogDays(), LogLine (+47 more)

### Community 4 - "ytmusic.ts"
Cohesion: 0.06
Nodes (56): g, albumPlaylistId(), argb(), ArtistPage, artistsOf(), AudioInfo, CARD_KINDS, CardKind (+48 more)

### Community 5 - "types.ts"
Cohesion: 0.06
Nodes (55): play(), Discover, Item, loadTaste(), styles, Tab, TABS, useDiscover() (+47 more)

### Community 6 - "AudioModeSheet.tsx"
Cohesion: 0.07
Nodes (51): Airplay, airplay(), AudioModeHost(), DarkGlass(), openAudioMode(), Piece(), PRESETS, Route (+43 more)

### Community 7 - "ref_react_native"
Cohesion: 0.07
Nodes (46): prefetchThumbs(), SmartImage(), thumbCandidates(), ARTIST_W, ArtistCard(), styles, CardDeck(), Deck() (+38 more)

### Community 8 - "ref_react"
Cohesion: 0.06
Nodes (37): Cover(), CropRect, SPRING, styles, SPRING, computeSlots(), Geometry, GridResult (+29 more)

### Community 9 - "NowPlayingScreen.tsx"
Cohesion: 0.07
Nodes (49): useSheetOpen(), markRender(), PauseGlyph(), PlayGlyph(), PlayPauseGlyph(), Shape(), SkipGlyph(), tri() (+41 more)

### Community 11 - "Glass.tsx"
Cohesion: 0.07
Nodes (45): BlurTargetCtx, InsideBlurTargetCtx, EDGE, GlassFill(), GlassInsideCtx, glassShadow(), hasLiquidGlass, LG (+37 more)

### Community 12 - "fxEngine.ts"
Cohesion: 0.08
Nodes (50): Api, applyMode(), Buf, bufferSource(), cacheDir(), chainKey(), context(), crossfadeSource() (+42 more)

### Community 13 - "kvSet"
Cohesion: 0.08
Nodes (51): AlexButton(), AlexMessageHost(), close(), emit(), Kind, Msg, pickMessage(), reopenAlexMessage() (+43 more)

### Community 14 - "SectionScreen.tsx"
Cohesion: 0.09
Nodes (43): regionLabel(), getDownloadedTracks(), getTopArtists(), isSaved(), rowToTrack(), setSaved(), useDbVersion(), artistRefKey() (+35 more)

### Community 15 - "alex.ts"
Cohesion: 0.04
Nodes (9): ACC, ALEX_GLOW, DEFAULT, EYES, look, ORB, SOLID, SOLID_GLOW (+1 more)

### Community 16 - "T.tsx"
Cohesion: 0.10
Nodes (41): CreateRoomPopup(), label(), myPlaylists(), alpha(), AVATAR_COLORS, canCopy(), CloseIcon(), copyText() (+33 more)

### Community 17 - "auth.ts"
Cohesion: 0.10
Nodes (46): AuthError, callReset(), changeUsername(), chooseUsername(), continueAsGuest(), Current, EMAIL_RE, finishOAuth() (+38 more)

### Community 18 - "Text"
Cohesion: 0.09
Nodes (39): ActionRow(), renderBody(), titleBar(), BentoTile(), ChipsRow(), InputBody(), OutputChip(), InlineComments() (+31 more)

### Community 19 - "useTheme"
Cohesion: 0.08
Nodes (36): AlexPopup(), dismiss(), end(), play(), Cell(), AppleDockLand(), squish(), solidShadow() (+28 more)

### Community 20 - "HaloPlayer.tsx"
Cohesion: 0.07
Nodes (34): LyricsView(), Slider(), set(), Action, useSongMenu(), audio(), useProgress(), ACircle (+26 more)

### Community 21 - "useContentInsets"
Cohesion: 0.10
Nodes (32): useContentInsets(), Chevron(), Group(), GROUP_COLORS, PageHeader(), Row(), styles, build() (+24 more)

### Community 22 - "HomeScreen.tsx"
Cohesion: 0.07
Nodes (37): setDockCollapsed(), useDockCollapse(), HOME_TAB_ORDER, Prof(), circle, HEADER_GAP, HEADER_H, HEADER_SIDE (+29 more)

### Community 23 - "rooms.ts"
Cohesion: 0.12
Nodes (40): create(), myPosition(), RoomSync(), Sync(), Active, activeSubs, createRoom(), endLive() (+32 more)

### Community 24 - "LibraryScreen.tsx"
Cohesion: 0.06
Nodes (32): PLANE_D, ProfileTab, openMyQr(), sheet(), dismissPublicSwitchNotice(), publicSwitchNotice(), ImageSlot, PickedImage (+24 more)

### Community 25 - "VinylPlayer.tsx"
Cohesion: 0.11
Nodes (37): CloseZone(), usePlayerTransition(), useVinylFlags(), AnimatedSvgCircle, AnimatedSvgPath, Btn(), discOpen, DiscOver (+29 more)

### Community 26 - "PlayerProvider.tsx"
Cohesion: 0.08
Nodes (34): bigThumb(), bgStats, PlayContext, setLastPlaySecs(), localUri(), checkNetwork(), isOnline(), listeners (+26 more)

### Community 27 - "db.ts"
Cohesion: 0.10
Nodes (36): addToPlaylist(), changed(), ContextKind, createPlaylist(), DB, deletePlaylist(), getHoursThisMonth(), historyCount() (+28 more)

### Community 28 - "GlassLayer.tsx"
Cohesion: 0.08
Nodes (29): engineName(), getGlassEngine(), GlassEngine, OFF, setGlassEngine(), sub(), subs, useGlassEngine() (+21 more)

### Community 29 - "applog.ts"
Cohesion: 0.11
Nodes (36): activeAt, chunkKey(), clearLog(), crumbs, load(), loadDays(), markCrash(), notify() (+28 more)

### Community 30 - "spotifyImport.ts"
Cohesion: 0.09
Nodes (36): Cached, cachedList(), clientToken(), core(), FALLBACK, fetchByPathfinder(), fetchEmbed(), fetchRest() (+28 more)

### Community 31 - "frames.ts"
Cohesion: 0.05
Nodes (11): WHITE_ROSE_CARD, WHITE_ROSE_LAYERS, CardFrame, current, FRAME_IDS, FrameFx, FRAMES_ON, FREE_FRAMES (+3 more)

### Community 32 - "Tap.tsx"
Cohesion: 0.07
Nodes (26): Cam, cam(), QrScannerHost(), add(), styles, subs, useOpen(), QrCard() (+18 more)

### Community 33 - "audioPlayer.ts"
Cohesion: 0.09
Nodes (26): applyVolume(), CROSSFADE_SEC, crossfadeTick(), endCrossfade(), getPlayer(), hasNext(), keys, releaseForReload() (+18 more)

### Community 34 - "JankMonitor.tsx"
Cohesion: 0.09
Nodes (30): release(), DOCK_SPRING, dockCollapse, target, beginMotion(), beginMotionAny(), endMotion(), endMotionAny() (+22 more)

### Community 35 - "LookStep.tsx"
Cohesion: 0.11
Nodes (29): AboutStep(), next(), AGE_IDS, AGES, Chip(), JOBS, MOMENT_CHOICES, styles (+21 more)

### Community 36 - "community.ts"
Cohesion: 0.11
Nodes (30): CommentsPopup(), load(), remove(), send(), styles, cache, load(), send() (+22 more)

### Community 37 - "SettingsScreen.tsx"
Cohesion: 0.12
Nodes (26): EnterFrom, useRotateEnter(), DockPreview(), IconPreview(), lookSkin(), LookTiles(), Mini(), PlayerPreview() (+18 more)

### Community 38 - "profile.ts"
Cohesion: 0.13
Nodes (30): copyIntoApp(), deleteAppFile(), rebaseAppFile(), checkNameTag(), CoverTone, CropRect, deleteFile(), ensureCoverTone() (+22 more)

### Community 39 - "i18n/index.ts"
Cohesion: 0.09
Nodes (28): DOT_WELL_DARK, Icon, openAccountDrawer(), styles, subs, SUPPORT, CLUSTER_H, CLUSTER_W (+20 more)

### Community 40 - "downloads.ts"
Cohesion: 0.12
Nodes (33): songActions(), getDownloads(), setDownload(), backfillCovers(), Batch, batches, busy, cancelBatch() (+25 more)

### Community 41 - "ref_react_native_reanimated"
Cohesion: 0.12
Nodes (24): useActionSheet(), squareRadius(), StretchyBg(), styles, useStretchScroll(), getArtistListening(), useNav(), BackContext (+16 more)

### Community 42 - "ProfileHeroCard.tsx"
Cohesion: 0.11
Nodes (28): AvatarFrame(), SwingPart(), Bulb(), CARD_PETALS, CardFrameOverlay(), CardPetal(), Flake(), FLAKES (+20 more)

### Community 43 - "perfFlags.ts"
Cohesion: 0.10
Nodes (27): BenchState, clearBench(), lostFrames, runBench(), sleep(), state, subs, sweep() (+19 more)

### Community 44 - "ThemeProvider.tsx"
Cohesion: 0.11
Nodes (29): hits, setAutoLensHandler(), setAutoLensState(), migrateMaterial(), noteOrientation(), isAccentId(), setPopMode(), setSkinMode() (+21 more)

### Community 45 - "player-cache.mjs"
Cohesion: 0.09
Nodes (11): cache, dir, DirCache, require, t0, written, cacheLog(), FileCache (+3 more)

### Community 46 - "Ambient.tsx"
Cohesion: 0.08
Nodes (26): AmbientEffect(), AURORA_BANDS, clockBase, getStarSprites(), PETAL_COLORS, RunningContext, sharedClock, Sheet (+18 more)

### Community 47 - "CollectionScreen.tsx"
Cohesion: 0.11
Nodes (26): FadeBottom(), MaskedView, GlassScroll(), Stagger(), fetchSharedPlaylist(), setPlaylistCover(), batchOf(), downloadProgress() (+18 more)

### Community 48 - "currentAccount"
Cohesion: 0.14
Nodes (26): AttachPicker(), section(), ComposerHost(), composerListeners, entryToAttach(), myTracks(), PostComposer(), post() (+18 more)

### Community 49 - "ActionSheet.tsx"
Cohesion: 0.09
Nodes (19): ActionSheetProvider(), goArtist(), Colors, Content, CustomBody, ExtraAction, Header, IconName (+11 more)

### Community 50 - "soundcloudImport.ts"
Cohesion: 0.12
Nodes (26): best(), cleanLine(), CUTS, fetchSoundCloudList(), fetchTracks(), FILLER, headOf(), isSoundCloudLink() (+18 more)

### Community 51 - "EditProfileScreen.tsx"
Cohesion: 0.14
Nodes (21): useFrame(), pickRoomFile(), pickRoomPhoto(), cleanUsername(), wearFrame(), holdPortrait(), pickSquareImage(), pickSquareImageInner() (+13 more)

### Community 52 - "HomeBento.tsx"
Cohesion: 0.15
Nodes (21): FALLBACK, ICONS, Id, LiveGlyph(), HomeTabId, HomeTabTiles(), styles, TabIcon() (+13 more)

### Community 53 - "AppleDock.tsx"
Cohesion: 0.10
Nodes (23): AM, amBottom(), amEndPadding(), lastRef, LENS, SNAP, SQUISH, styles (+15 more)

### Community 54 - "log"
Cohesion: 0.11
Nodes (22): AppUpdater(), musicBusy(), stopMusic(), open(), AFFECTED, installedNativeVersion(), UpdateNotice(), blackBox() (+14 more)

### Community 55 - "FollowRow.tsx"
Cohesion: 0.16
Nodes (22): FollowRow, Person, PersonPopup(), styles, feedKey(), rankPage(), score(), useFeed() (+14 more)

### Community 56 - "LyricsView.tsx"
Cohesion: 0.13
Nodes (25): buildRows(), currentIndex(), DIM, inkA(), InkCtx, LineState, LyricLine, LyricsViewInner() (+17 more)

### Community 57 - "RoomsPanel.tsx"
Cohesion: 0.13
Nodes (19): Avatar(), colorFor(), fmtCount(), HostChip(), LiveArt(), LiveBadge(), liveFor(), RoomCard() (+11 more)

### Community 58 - "SearchScreen.tsx"
Cohesion: 0.10
Nodes (25): GenreGroup, SearchKind, SearchResults, Suggestions, SuggestItem, addHistory(), cached(), fmtLong() (+17 more)

### Community 59 - "ThemeStudioScreen.tsx"
Cohesion: 0.14
Nodes (19): CenterItem, CenterMenu(), styles, useRenderProbe(), Seg(), Toggle(), GlassTile(), KindSwitch() (+11 more)

### Community 60 - "useDraggable.ts"
Cohesion: 0.13
Nodes (21): DOCK_GAP, DOCK_PADDING, dockCell(), targetPosition(), anchorKey(), DOCK_RESIZE, isOver(), LiveAnchor (+13 more)

### Community 61 - "kit.tsx"
Cohesion: 0.12
Nodes (18): DOT_D, DOT_L, DotPal, styles, Vinyl(), NeedleStep(), afterLanding(), styles (+10 more)

### Community 62 - "AlexBubble.tsx"
Cohesion: 0.14
Nodes (18): AlexBubble(), open(), BUBBLE_MIN, bubblePath(), BubbleSkin(), MaskedView, Skin, styles (+10 more)

### Community 63 - "PlayerTransition.tsx"
Cohesion: 0.11
Nodes (17): Freeze(), Pending, Suspender(), GlassInside(), NoLens(), CloseCfg, Ctx, playerShotHide (+9 more)

### Community 64 - "AvatarFrame.tsx"
Cohesion: 0.14
Nodes (23): AvatarFrameDrawn(), Butterfly(), FrameFx(), FrameSwings(), INNER_PETALS, InnerPetal(), LayeredFrameView(), Petal() (+15 more)

### Community 65 - "layout.ts"
Cohesion: 0.14
Nodes (21): DropPreview(), clamp(), computeLayout(), DOCK_THICKNESS, dockRect(), dockSize(), edgeVertical(), FULL_LENGTH (+13 more)

### Community 66 - "appGate.ts"
Cohesion: 0.16
Nodes (18): supabase, AppGateLock(), styles, appBuildNumber(), channelName(), check(), GateState, getState() (+10 more)

### Community 67 - "AdminScreen.tsx"
Cohesion: 0.16
Nodes (20): FollowerStack(), HomeBento, tabBtn(), useSession(), AdminDeviceScreen(), ask(), view(), AdminScreen() (+12 more)

### Community 68 - "PostCard.tsx"
Cohesion: 0.19
Nodes (19): AttachmentCard(), AttachThumb(), PostCard(), comment(), like(), menu(), openPost(), repost() (+11 more)

### Community 69 - "ReactButton.tsx"
Cohesion: 0.17
Nodes (17): Anchor, MenuCell(), ReactButton(), pick(), popIcon(), tap(), ReactMenu(), DEFAULT_REACTION (+9 more)

### Community 70 - "RoomScreen.tsx"
Cohesion: 0.14
Nodes (19): hostControl(), RoomPlaylist, CoverRing(), fmtTime(), HostQueue(), ListenerPlaylist(), ListenerQueue(), LiveDot() (+11 more)

### Community 71 - "EffectOverlay.tsx"
Cohesion: 0.19
Nodes (20): EFFECT_MS, EffectOverlay(), effectReady(), makeBubbles(), makeFlakes(), makeLeaves(), makeSplash(), Props (+12 more)

### Community 72 - "skin.ts"
Cohesion: 0.12
Nodes (14): BackdropBlur(), Props, playerProgress, cache, DOT_DARK, DOT_LIGHT, DOT_LOOK_DARK, DOT_LOOK_LIGHT (+6 more)

### Community 73 - "lyrics.ts"
Cohesion: 0.17
Nodes (17): cache, cleanTitle(), fetchLyrics(), fromItem(), getJson(), inflight, LyricLine, Lyrics (+9 more)

### Community 74 - "presets.ts"
Cohesion: 0.15
Nodes (18): GlassMaterial, LensMaterial, flake(), ThemeArt(), face(), AccentId, defaultTheme, PopSettings (+10 more)

### Community 75 - "Flow.tsx"
Cohesion: 0.27
Nodes (18): countryName(), AboutFlow(), AboutStep, Cta(), deviceLanguage(), FlowTop(), fold(), LanguageStep() (+10 more)

### Community 76 - "BordersScreen.tsx"
Cohesion: 0.22
Nodes (15): Count(), DOT_RED(), DotMark(), BORDER_COLORS, RingAvatar(), StreakAvatar(), styles, noteStreak() (+7 more)

### Community 77 - "LoopPost.tsx"
Cohesion: 0.17
Nodes (17): InlineHandle, BoldIcon(), BURST_IN, COUNT_IN, LoopPost, MaskView, notchPath(), RepostIcon() (+9 more)

### Community 78 - "RoomCoverPicker.tsx"
Cohesion: 0.15
Nodes (16): popupFill(), cleanTag(), ProfileEditSheet(), styles, albumItems(), CARD_IN, Item, RoomCoverPicker() (+8 more)

### Community 79 - "NotificationsScreen.tsx"
Cohesion: 0.16
Nodes (16): LIVE_RED, Bone(), Pulse(), RowBones(), Room, cover(), fmt(), LiveTabScreen() (+8 more)

### Community 80 - "AuthGate.tsx"
Cohesion: 0.18
Nodes (18): About, AGE_GROUPS, AgeGroup, getAbout(), Occupation, OCCUPATIONS, pullAbout(), pushAbout() (+10 more)

### Community 81 - "trending-sync/index.ts"
Cohesion: 0.16
Nodes (12): admin, cors, COUNTRIES, findAll(), Hit, norm(), playlistSongs(), readCountry() (+4 more)

### Community 82 - "ZyxDock.tsx"
Cohesion: 0.13
Nodes (15): LABELS, FADE_LAND, DockTab(), SNAP, SQUISH, styles, Tab, zxBottom() (+7 more)

### Community 83 - "backdrop.tsx"
Cohesion: 0.19
Nodes (14): flatten(), GlassBackdropProvider(), draw(), surface(), Backdrop, BackdropContext, EMPTY_BACKDROP, useGlassBackdrop() (+6 more)

### Community 84 - "pop.ts"
Cohesion: 0.11
Nodes (14): outline(), RoomTicket(), POP_DARK, POP_LINE_WIDTH, POP_LINES, POP_PATTERNS, POP_SHADOW_COLORS, POP_SHADOW_OFFSET (+6 more)

### Community 85 - "SpaceLyrics.tsx"
Cohesion: 0.22
Nodes (17): build(), Data, FONT, IDENT, Letter(), mul(), rnd(), rx() (+9 more)

### Community 86 - "TicketPost.tsx"
Cohesion: 0.15
Nodes (15): ActionBox(), Burst(), IconName, Look, Particle(), PARTICLE_COLORS, piece(), PieceSvg() (+7 more)

### Community 87 - "Nav.tsx"
Cohesion: 0.15
Nodes (15): findSharedPlaylist(), setPlaylistPublic(), linkForMyPlaylist(), sharedLink(), ytLink(), ArtistPage, CollectionPage, GenrePage (+7 more)

### Community 88 - "FloatingDock.tsx"
Cohesion: 0.17
Nodes (11): DockGlyph(), DockIcon(), FloatingDock(), ICONS, Origin, PlayerItem(), styles, withAlpha() (+3 more)

### Community 89 - "country.ts"
Cohesion: 0.18
Nodes (14): CountryPicker(), choose(), fold(), styles, BY_CODE, COUNTRIES, countryPicked(), OLD_REGIONS (+6 more)

### Community 90 - "MomentsSection.tsx"
Cohesion: 0.17
Nodes (13): EdgeFade(), MaskedView, dayFor(), FREE, GRADS, MomentId, MomentsSection(), OFFICE (+5 more)

### Community 91 - "GenresStep.tsx"
Cohesion: 0.16
Nodes (12): GENRES, GenresStep(), hitAt(), onEnd(), onGrant(), toggle(), Pill(), rows() (+4 more)

### Community 92 - "AlexFlat.tsx"
Cohesion: 0.19
Nodes (10): Alex(), Alex2D, AlexPixel, EYES, Face, faceOf(), rgbOf(), shade() (+2 more)

### Community 93 - "UserScreen.tsx"
Cohesion: 0.16
Nodes (14): onCode(), fetchSharedPlaylists(), getProfileCard(), SharedPlaylist, userLink(), UserPage, shareMine(), shareMine() (+6 more)

### Community 94 - "recommend.ts"
Cohesion: 0.17
Nodes (15): getTaste(), artistKey(), GENRE_QUERY, genreCache, genreQuery(), genreSongs(), noteListen(), radioCache (+7 more)

### Community 95 - "LeafCanvas"
Cohesion: 0.41
Nodes (16): AuroraRibbons(), bakeSheet(), CoffeeBeans(), Layer(), LeafCanvas(), MeteorShower(), OceanCanvas(), pickEffect() (+8 more)

### Community 96 - "presence.ts"
Cohesion: 0.26
Nodes (13): PresenceReporter(), clearListening(), getListening(), getMutuals(), getMyFollowingCount(), getShowListening(), Listening, reportListening() (+5 more)

### Community 97 - "lab-publish.js"
Cohesion: 0.18
Nodes (12): asset(), b64url(), { createClient }, crypto, db, expoClient, fs, meta (+4 more)

### Community 98 - "Alex.tsx"
Cohesion: 0.23
Nodes (10): AlexChoice(), AlexLive(), EYES_FX, HOLD, alexGlow(), alexLayers(), AlexLook, AlexMood (+2 more)

### Community 99 - "MiniPlayer.tsx"
Cohesion: 0.18
Nodes (10): ArtSlab(), MaskedView, MP_THICKNESS, clampV(), MiniPlayer(), pressIn(), styles, playerOrigin (+2 more)

### Community 100 - "getPlaylists"
Cohesion: 0.22
Nodes (13): playlistItems(), dbVersion(), getLikedIds(), getPlaylists(), getSaved(), subscribeDb(), getLibrary(), LibraryEntry (+5 more)

### Community 101 - "AlexScreen.tsx"
Cohesion: 0.15
Nodes (12): ALEX_ACCESSORIES, ALEX_PALETTES, ALEX_SOLIDS, AlexAccessory, AlexPalette, AlexSolid, setAlexLook(), pick() (+4 more)

### Community 102 - "InsideStep.tsx"
Cohesion: 0.22
Nodes (12): Band, BANDS, BandView(), Bar(), BARS, LINES, LyricsDemo(), PeopleDemo() (+4 more)

### Community 103 - "AccountDrawer"
Cohesion: 0.26
Nodes (9): AccountDrawer(), card(), close(), fade(), go(), mini(), row(), tile() (+1 more)

### Community 104 - "coverGradient.ts"
Cohesion: 0.30
Nodes (10): accentOf(), cache, CoverGradient, coverGradient(), css(), fromHsl(), palette(), Rgb (+2 more)

### Community 105 - "coverTint.ts"
Cohesion: 0.26
Nodes (9): build(), CoverTint, hex(), hsl(), pick(), rgba(), subs, toHsl() (+1 more)

### Community 106 - "AppleDock"
Cohesion: 0.20
Nodes (6): AppleDock(), armHold(), begin(), squish(), startLensUI(), BaseCell()

### Community 107 - "liquidEpoch.ts"
Cohesion: 0.20
Nodes (7): bumpLiquid(), LiquidTabCtx, subs, subscribe(), tabEpoch, timers, useLiquidEpoch()

### Community 108 - "AppIconScreen.tsx"
Cohesion: 0.18
Nodes (10): APP_ICONS, AppIcon, PARTNER_ICONS, SEASONAL_ICONS, WORD_COLORS, WORD_PREVIEWS, WORD_SHAPES, WordColor (+2 more)

### Community 109 - "AppBackground.tsx"
Cohesion: 0.40
Nodes (7): AppBackground(), CoverBackdrop(), ImageBg(), PageBackdrop(), PopPattern(), VideoBg(), isSkin()

### Community 110 - "ref_fs"
Cohesion: 0.20
Nodes (6): fs, j, fs, j, fs, j

### Community 111 - "leaves.ts"
Cohesion: 0.29
Nodes (8): almond(), f(), LEAF_COLORS, LEAF_SVGS, makeLeafPaths(), midrib(), serrated(), sideVeins()

### Community 112 - "android-signing.js"
Cohesion: 0.22
Nodes (8): app, bt, fs, g, gradleFile, path, rel, use

### Community 113 - "getPlaylistTracks"
Cohesion: 0.42
Nodes (8): getPlaylistTracks(), COVERS(), coverUrl(), HASHES(), hashOf(), sb(), syncSharedPlaylists(), hasDownloads()

### Community 114 - "genreCache.ts"
Cohesion: 0.33
Nodes (8): cachedGenre(), GENRE_CARD, inflight, key(), loadGenre(), mem, warmGenres(), Shelf

### Community 115 - "NotificationsScreen"
Cohesion: 0.36
Nodes (9): inFilter(), NotificationsScreen(), followBack(), glassCircle(), join(), open(), pill(), row() (+1 more)

### Community 116 - "smokeTones.ts"
Cohesion: 0.28
Nodes (8): hex(), hexToRgb01(), Rgb, SMOKE_COLORS, SMOKE_TONES, smokePalette(), SmokeTone, to255()

### Community 118 - "android-release-tuning.js"
Cohesion: 0.25
Nodes (6): app, fs, g, gradleFile, path, rulesFile

### Community 119 - "CoverCropper"
Cohesion: 0.29
Nodes (5): clamp(), CoverCropper(), band(), done(), draw()

### Community 120 - "alexEyes.ts"
Cohesion: 0.29
Nodes (6): Ctx, AlexReaction, AlexReactionEvent, alexScroll, subs, useAlexReaction()

### Community 121 - "AppIconScreen"
Cohesion: 0.46
Nodes (8): appIconPending(), wordIconId(), AppIconScreen(), iconTile(), nameOf(), pick(), pickColor(), pickShape()

### Community 122 - "ThemeTransition.tsx"
Cohesion: 0.25
Nodes (6): ThemeEffect, Ctx, EFFECT_OF, Point, Shot, TransitionContext

### Community 123 - "snowflakes.ts"
Cohesion: 0.39
Nodes (7): arm(), Branch, drawFlake(), f(), flake(), FLAKE_SVGS, hexagon()

### Community 124 - "lab-prune.js"
Cohesion: 0.29
Nodes (3): { createClient }, db, fs

### Community 127 - "scenes.ts"
Cohesion: 0.48
Nodes (6): auroraSkySvg(), f(), LOOSE_PETAL_PATH, meteorSkySvg(), PETAL_PATH, seeded()

### Community 130 - "buildChain"
Cohesion: 0.40
Nodes (3): buildChain(), impulse(), makeImpulse()

### Community 131 - "SmokeSky"
Cohesion: 0.60
Nodes (5): SmokeSky(), StarrySky(), SvgScene(), ThemeScene(), Canvas

### Community 132 - "build-number.js"
Cohesion: 0.50
Nodes (3): fs, j, n

### Community 133 - "rangeDownload.ts"
Cohesion: 0.83
Nodes (3): fetchRange(), fs(), rangeDownload()

### Community 135 - "setAppIcon"
Cohesion: 0.67
Nodes (3): applyOnLeave(), nativeIcon(), setAppIcon()

## Knowledge Gaps
- **10 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `useTheme()` connect `useTheme` to `WrapScreen.tsx`, `MyCollectionScreen.tsx`, `LogScreen.tsx`, `types.ts`, `AudioModeSheet.tsx`, `ref_react_native`, `ref_react`, `NowPlayingScreen.tsx`, `Glass.tsx`, `kvSet`, `SectionScreen.tsx`, `T.tsx`, `Text`, `HaloPlayer.tsx`, `useContentInsets`, `HomeScreen.tsx`, `LibraryScreen.tsx`, `PlayerProvider.tsx`, `Tap.tsx`, `LookStep.tsx`, `community.ts`, `SettingsScreen.tsx`, `i18n/index.ts`, `ref_react_native_reanimated`, `ProfileHeroCard.tsx`, `ThemeProvider.tsx`, `Ambient.tsx`, `CollectionScreen.tsx`, `currentAccount`, `ActionSheet.tsx`, `EditProfileScreen.tsx`, `HomeBento.tsx`, `AppleDock.tsx`, `FollowRow.tsx`, `RoomsPanel.tsx`, `SearchScreen.tsx`, `ThemeStudioScreen.tsx`, `useDraggable.ts`, `kit.tsx`, `AlexBubble.tsx`, `PlayerTransition.tsx`, `layout.ts`, `appGate.ts`, `AdminScreen.tsx`, `PostCard.tsx`, `RoomScreen.tsx`, `skin.ts`, `Flow.tsx`, `BordersScreen.tsx`, `LoopPost.tsx`, `RoomCoverPicker.tsx`, `NotificationsScreen.tsx`, `ZyxDock.tsx`, `backdrop.tsx`, `pop.ts`, `TicketPost.tsx`, `FloatingDock.tsx`, `country.ts`, `MomentsSection.tsx`, `UserScreen.tsx`, `MiniPlayer.tsx`, `AlexScreen.tsx`, `AccountDrawer`, `AppleDock`, `AppIconScreen.tsx`, `AppBackground.tsx`, `NotificationsScreen`, `CoverCropper`, `AppIconScreen`, `ThemeTransition.tsx`, `SmokeSky`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `WrapScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06269592476489028 - nodes in this community are weakly interconnected._
- **Why does `Text()` connect `Text` to `WrapScreen.tsx`, `MyCollectionScreen.tsx`, `LogScreen.tsx`, `types.ts`, `AudioModeSheet.tsx`, `ref_react_native`, `ref_react`, `NowPlayingScreen.tsx`, `Glass.tsx`, `kvSet`, `SectionScreen.tsx`, `T.tsx`, `auth.ts`, `useTheme`, `HaloPlayer.tsx`, `useContentInsets`, `HomeScreen.tsx`, `LibraryScreen.tsx`, `VinylPlayer.tsx`, `Tap.tsx`, `LookStep.tsx`, `community.ts`, `SettingsScreen.tsx`, `i18n/index.ts`, `ref_react_native_reanimated`, `ProfileHeroCard.tsx`, `perfFlags.ts`, `CollectionScreen.tsx`, `currentAccount`, `ActionSheet.tsx`, `EditProfileScreen.tsx`, `HomeBento.tsx`, `AppleDock.tsx`, `FollowRow.tsx`, `LyricsView.tsx`, `RoomsPanel.tsx`, `SearchScreen.tsx`, `ThemeStudioScreen.tsx`, `kit.tsx`, `AlexBubble.tsx`, `appGate.ts`, `AdminScreen.tsx`, `PostCard.tsx`, `ReactButton.tsx`, `RoomScreen.tsx`, `Flow.tsx`, `BordersScreen.tsx`, `LoopPost.tsx`, `RoomCoverPicker.tsx`, `NotificationsScreen.tsx`, `ZyxDock.tsx`, `SpaceLyrics.tsx`, `TicketPost.tsx`, `FloatingDock.tsx`, `country.ts`, `MomentsSection.tsx`, `GenresStep.tsx`, `UserScreen.tsx`, `AlexScreen.tsx`, `InsideStep.tsx`, `AccountDrawer`, `AppleDock`, `AppIconScreen.tsx`, `NotificationsScreen`, `CoverCropper`, `AppIconScreen`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `MyCollectionScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06060606060606061 - nodes in this community are weakly interconnected._
- **Why does `log()` connect `log` to `WrapScreen.tsx`, `LogScreen.tsx`, `types.ts`, `NowPlayingScreen.tsx`, `appIcons.ts`, `Glass.tsx`, `fxEngine.ts`, `kvSet`, `T.tsx`, `auth.ts`, `useContentInsets`, `HomeScreen.tsx`, `rooms.ts`, `LibraryScreen.tsx`, `VinylPlayer.tsx`, `PlayerProvider.tsx`, `db.ts`, `GlassLayer.tsx`, `applog.ts`, `spotifyImport.ts`, `Tap.tsx`, `JankMonitor.tsx`, `LookStep.tsx`, `community.ts`, `i18n/index.ts`, `downloads.ts`, `ref_react_native_reanimated`, `perfFlags.ts`, `ThemeProvider.tsx`, `ActionSheet.tsx`, `soundcloudImport.ts`, `ThemeStudioScreen.tsx`, `useDraggable.ts`, `kit.tsx`, `AlexBubble.tsx`, `appGate.ts`, `AdminScreen.tsx`, `lyrics.ts`, `NotificationsScreen.tsx`, `MomentsSection.tsx`, `GenresStep.tsx`, `recommend.ts`, `coverGradient.ts`, `coverTint.ts`, `liquidEpoch.ts`, `loadFonts`, `setAppIcon`?**
  _High betweenness centrality (0.056) - this node is a cross-community bridge._
- **Should `frameLayers.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.02631578947368421 - nodes in this community are weakly interconnected._
- **Should `LogScreen.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.06584723441615452 - nodes in this community are weakly interconnected._