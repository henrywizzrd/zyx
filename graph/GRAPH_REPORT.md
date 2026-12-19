# Graph Report - code  (2026-12-19)

## Corpus Check
- 87 files · ~123,281 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 2714 nodes · 7851 edges · 133 communities (117 shown, 16 thin omitted)
- Extraction: 85% EXTRACTED · 15% INFERRED · 0% AMBIGUOUS · INFERRED: 1211 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- .body
- NewTab
- SongEdits
- DotPressStyle
- OfflineSection
- Lyrics
- RemoteImage
- PlayerEngine
- DotHeader
- Library
- Shell.swift
- PlaylistImport
- .add
- View
- AccountStore
- CGFloat
- FastLink
- String
- StreamResolver
- OfflineCover
- Log
- ViewModifier
- ZYXCore
- SharedEditsSheet
- AudioModePopup
- OfflineStore
- YTPlayerLink
- SleepTimer
- GlobeTexture
- Foundation
- ListeningPerson
- SearchView
- .api
- HomePage
- LibraryStore
- HomeView
- PlaylistImporter
- PlayQueue
- OfflineStats
- collectionGlobe
- DotPalette
- PlayerStage
- StepSpring
- Play
- LoopPost
- Identifiable
- DownloadManager
- GlobeMotion
- ImportView
- Equatable
- PlayerView
- UIState
- .isLocal
- OfflineWelcome
- YTMusicParser
- .musicDestinations
- CaseIterable
- Color
- GlassSurface.swift
- .choice
- HomeData
- .play
- .body
- FPSMeter
- AudioFilePicker
- ThemeView
- .parse
- Format
- AppModel
- CollectionLibrarySheet
- .body
- .sized
- PlaylistImportTests.swift
- properties
- .update
- .post
- MusicItem
- Shelf
- Hashable
- LibraryView
- Filter
- NewListKind
- NewView.swift
- PanelRoute
- OfflineAllView
- EditSongView
- PhotoTheme
- Place
- GlobeSurface
- ShareCardSheet
- ShareSheet
- PostCard
- ZYX
- PostCardView
- ThemeBackground
- UpdateChecker
- HitchWatch
- GenreButton
- .editsCard
- HomeView.swift
- YTMusicParserTests.swift
- base
- CoverVersions
- EnterIn
- PlaylistDrop
- SongListKind
- MusicRoute
- project.yml
- Layout
- FlowRow
- Codable
- .begin
- ChooseLinesView
- AuthFailure
- .videoID
- Kind
- packages
- .date
- NotificationsView
- SongListPage
- NotchCover
- CFBundleDocumentTypes
- UTExportedTypeDeclarations
- SignUpResult
- .isLiked
- RepeatMode
- Step
- .now
- UILaunchScreen
- SignInSheet
- StarterTracks.swift
- PackageDescription

## God Nodes (most connected - your core abstractions)
1. `DotPressStyle` - 141 edges
2. `DotRaised` - 119 edges
3. `DotRecessed` - 104 edges
4. `OfflineStore` - 85 edges
5. `PlayerEngine` - 80 edges
6. `Library` - 70 edges
7. `NewTab` - 64 edges
8. `MusicItem` - 62 edges
9. `OfflineSection` - 61 edges
10. `LibraryStore` - 60 edges

## Surprising Connections (you probably didn't know these)
- `PlayerEngine` --calls--> `PlayQueue`  [INFERRED]
  App/Sources/Player/PlayerEngine.swift → Packages/ZYXCore/Sources/ZYXCore/PlayQueue.swift
- `.body` --references--> `ArtistPage`  [INFERRED]
  App/Sources/Views/ArtistPageView.swift → Packages/ZYXCore/Sources/ZYXCore/YTMusicParser.swift
- `.body` --references--> `MusicItem`  [INFERRED]
  App/Sources/Views/HomeView.swift → Packages/ZYXCore/Sources/ZYXCore/YTMusicParser.swift
- `.cover` --references--> `MusicItem`  [INFERRED]
  App/Sources/Views/LoopPost.swift → Packages/ZYXCore/Sources/ZYXCore/YTMusicParser.swift
- `.body` --references--> `MusicItem`  [INFERRED]
  App/Sources/Views/MusicViews.swift → Packages/ZYXCore/Sources/ZYXCore/YTMusicParser.swift

## Import Cycles
- None detected.

## Communities (133 total, 16 thin omitted)

### Community 0 - ".body"
Cohesion: 0.05
Nodes (30): .pill, DotVolumeBar, .body, CoverPalette, .fallbackTarget, Result, HiddenVolumeView, LyricsReveal (+22 more)

### Community 1 - "NewTab"
Cohesion: 0.08
Nodes (33): .region, NewListRoute, .serverKind, NewChange, .body, NewListRow, .body, NewPick (+25 more)

### Community 2 - "SongEdits"
Cohesion: 0.06
Nodes (24): SongEdits, CoverChange, fromFile, keep, none, picture, Take, Waveform (+16 more)

### Community 3 - "DotPressStyle"
Cohesion: 0.07
Nodes (43): .body, DotPressStyle, DotRaised, .solid, DotRecessed, DotRoundButton, .body, Font (+35 more)

### Community 4 - "OfflineSection"
Cohesion: 0.05
Nodes (37): LibraryTile, .body, OfflineAddCard, .body, OfflineCard, .body, Measured, OfflineAddSongs (+29 more)

### Community 5 - "Lyrics"
Cohesion: 0.07
Nodes (21): LyricsService, LRCLIBItem, LyricsSheet, .body, LyricsLift, LyricSlot, .body, LyricsPanel (+13 more)

### Community 6 - "RemoteImage"
Cohesion: 0.08
Nodes (24): RemoteImage, NewArtistRoute, .id, NewArtistView, .body, .cover, .nameBlock, .openButton (+16 more)

### Community 7 - "PlayerEngine"
Cohesion: 0.08
Nodes (6): LoadTiming, PlayerEngine, .current, .overlap, .now, .timeBar

### Community 8 - "DotHeader"
Cohesion: 0.07
Nodes (31): DotPillButton, YTPlaylistView, .body, DotHeader, .body, .body, LogView, .body (+23 more)

### Community 9 - "Library"
Cohesion: 0.09
Nodes (20): log, Library, .collection, .collectionIsFull, .downloads, .history, .liked, .plays (+12 more)

### Community 10 - "Shell.swift"
Cohesion: 0.11
Nodes (24): .header, AppleDock, .body, .tabs, AppShell, .body, AvatarButton, .initial (+16 more)

### Community 11 - "PlaylistImport"
Cohesion: 0.10
Nodes (13): PlaylistImport, Cut, EmbedPage, Kind, album, playlist, PathfinderQuery, contents (+5 more)

### Community 12 - ".add"
Cohesion: 0.12
Nodes (9): ImportResult, List, .loose, Saved, Song, .body, .withPrompts, OfflineSongSheet (+1 more)

### Community 13 - "View"
Cohesion: 0.10
Nodes (17): CollectionCardPopup, .body, .cover, CollectionListPopup, .body, PopupBackdrop, .body, CoverImage (+9 more)

### Community 14 - "AccountStore"
Cohesion: 0.14
Nodes (6): AccountStore, .isSignedIn, Session, .userID, Keychain, .body

### Community 15 - "CGFloat"
Cohesion: 0.12
Nodes (11): DockCollapseOnScroll, DockLens, DockLensView, .body, Look, DockRowLayout, DockSpring, ScrollTurn (+3 more)

### Community 16 - "FastLink"
Cohesion: 0.10
Nodes (10): FastLink, Failure, .errorDescription, noLink, noPlayer, noSolver, .folder, Keys (+2 more)

### Community 17 - "String"
Cohesion: 0.13
Nodes (16): TokenResponse, User, String, .nonEmpty, .item, LinkLog, NewArtistInfo, Answer (+8 more)

### Community 18 - "StreamResolver"
Cohesion: 0.10
Nodes (10): LinkCache, .file, .ready, IDSet, StreamResolver, Failure, .errorDescription, noAudio (+2 more)

### Community 19 - "OfflineCover"
Cohesion: 0.09
Nodes (24): OfflineContinueCard, .body, OfflineFilter, all, .id, .label, playlists, songs (+16 more)

### Community 20 - "Log"
Cohesion: 0.09
Nodes (16): Log, Area, app, error, hitch, music, net, ui (+8 more)

### Community 21 - "ViewModifier"
Cohesion: 0.13
Nodes (12): DockMorph, .animatableData, DockShrink, CoverShown, HiddenUnderPlayer, LandingCover, PlayerArtMorph, PlayerLayer (+4 more)

### Community 22 - "ZYXCore"
Cohesion: 0.11
Nodes (10): SharedFile, .id, ImportRoute, playlist, LogRoute, CoreImage, PhotosUI, SwiftUI (+2 more)

### Community 23 - "SharedEditsSheet"
Cohesion: 0.11
Nodes (10): Shared, .id, SharedEditsSheet, .body, .candidates, .contents, .pick, .sharedCard (+2 more)

### Community 24 - "AudioModePopup"
Cohesion: 0.09
Nodes (20): PlaybackSpeed, .label, nightcore, normal, .rate, slowed, spedUp, AudioModePopup (+12 more)

### Community 25 - "OfflineStore"
Cohesion: 0.14
Nodes (11): OfflineStore, Facts, .coverBlock, OfflineLikedArt, .body, OfflineListCover, OfflineListView, .body (+3 more)

### Community 26 - "YTPlayerLink"
Cohesion: 0.14
Nodes (8): YTPlayerLink, Client, finalAddressGetsTheSignatureAndTheNewN(), lastGoodClientGoesFirst(), playerIDIsReadFromTheIframeAPI(), requestBodyCarriesTheClientAndTheTimestamp(), signatureTimestampIsReadFromThePlayerCode(), unplayableAnswersAreTold()

### Community 27 - "SleepTimer"
Cohesion: 0.08
Nodes (7): SleepTimer, at, endOfTrack, off, SpinTap, State, MediaToolbox

### Community 29 - "Foundation"
Cohesion: 0.12
Nodes (8): AVFoundation, Foundation, JavaScriptCore, Observation, Core, Security, UIKit, YouTubeKit

### Community 30 - "ListeningPerson"
Cohesion: 0.14
Nodes (15): FollowingRow, .body, ListeningNowRow, .body, ListeningPerson, .coverImage, ListeningSheet, .artist (+7 more)

### Community 31 - "SearchView"
Cohesion: 0.12
Nodes (16): SearchView, .artists, .artistsSection, .body, .chartHits, .header, .listHits, LyricHit (+8 more)

### Community 32 - ".api"
Cohesion: 0.15
Nodes (11): CommentsSheet, .body, FeedPost, FeedView, .body, .shown, .tabs, ProfileView (+3 more)

### Community 33 - "HomePage"
Cohesion: 0.11
Nodes (14): ArtistScrollKey, HomePage, feed, .label, new, .symbol, HomeScrollKey, HomeScrollReader (+6 more)

### Community 34 - "LibraryStore"
Cohesion: 0.10
Nodes (12): LibraryStore, Box, .downloads, .fileURL, .folder, .history, .hour, .liked (+4 more)

### Community 35 - "HomeView"
Cohesion: 0.20
Nodes (6): ArtistCard, HomeView, .recommended, .songSections, Mix, .body

### Community 36 - "PlaylistImporter"
Cohesion: 0.19
Nodes (7): PlaylistImporter, Collection, Kept, PathfinderResult, failed, tracks, WebInfo

### Community 37 - "PlayQueue"
Cohesion: 0.15
Nodes (11): PlayQueue, .current, .hasNext, .hasPrevious, badStartIndexIsIgnored(), insertNextGoesRightAfterTheCurrentSong(), nextStartsAtTheFirstSongAndStopsAtTheEnd(), previousStopsAtTheFirstSong() (+3 more)

### Community 38 - "OfflineStats"
Cohesion: 0.14
Nodes (11): OfflineStats, .fileURL, Period, all, .id, .label, month, week (+3 more)

### Community 39 - "collectionGlobe"
Cohesion: 0.13
Nodes (8): glassEdge(), collectionGlobe(), nearTo(), wrapMod(), fbm(), h21(), noise2(), vinylSmoke()

### Community 40 - "DotPalette"
Cohesion: 0.09
Nodes (11): DotPalette, DotPaletteKey, .solid, EnvironmentValues, .dot, .glassBackdrop, UINavigationController, DotThemed (+3 more)

### Community 41 - "PlayerStage"
Cohesion: 0.17
Nodes (6): PlayerMorph, .animatableData, PlayerStage, Force, Ticker, PlayerWindow

### Community 42 - "StepSpring"
Cohesion: 0.12
Nodes (9): .body, .drag, AudioPiece, AudioScrim, StepSpring, .goal, Ticker, .body (+1 more)

### Community 43 - "Play"
Cohesion: 0.19
Nodes (5): MuseumView, .body, Play, ListeningStats, playLogAndStats()

### Community 44 - "LoopPost"
Cohesion: 0.13
Nodes (10): ProfileRoute, LoopPost, .actions, .attachLine, .attachRoute, .body, .coverArt, .hasPicture (+2 more)

### Community 45 - "Identifiable"
Cohesion: 0.19
Nodes (8): Playlist, Song, .isDownloaded, .isLiked, movingSongsInAPlaylist(), playlistsCreateAddRemoveRenameDelete(), playlistsMoveToAPlaceInTheList(), importedPlaylistKeepsRepeats()

### Community 46 - "DownloadManager"
Cohesion: 0.11
Nodes (5): DownloadManager, Failure, .errorDescription, http, .folder

### Community 47 - "GlobeMotion"
Cohesion: 0.18
Nodes (8): GlobeMotion, Glide, Pending, .radius, Slot, Tween, .drag, .pinch

### Community 48 - "ImportView"
Cohesion: 0.13
Nodes (8): ImportView, .busy, Result, Step, failed, idle, matching, reading

### Community 49 - "Equatable"
Cohesion: 0.20
Nodes (8): BackupDump, Event, PlaylistEntry, Track, RestoreSummary, ArtistListening, Outcome, backupParsesAndSkipsNonYouTubeRows()

### Community 50 - "PlayerView"
Cohesion: 0.14
Nodes (10): PlayerLook, oneHand, .title, vinyl, PlayerView, .body, .selected, .spring (+2 more)

### Community 51 - "UIState"
Cohesion: 0.15
Nodes (11): .edgeSwipe, .tabBackSwipe, AppTab, home, library, live, search, UIState (+3 more)

### Community 52 - ".isLocal"
Cohesion: 0.19
Nodes (3): ImageCache, .body, .body

### Community 53 - "OfflineWelcome"
Cohesion: 0.13
Nodes (10): OfflineWelcome, .addPicture, .body, .dockPicture, .dragPicture, .formats, .importCard, .steps (+2 more)

### Community 54 - "YTMusicParser"
Cohesion: 0.23
Nodes (4): data, YTMusicParser, browse(), playlistContinuationTokenIsFound()

### Community 55 - ".musicDestinations"
Cohesion: 0.15
Nodes (11): .cover, AlbumView, MusicRow, .body, .subtitle, MusicTile, .body, .content (+3 more)

### Community 56 - "CaseIterable"
Cohesion: 0.13
Nodes (12): AppTheme, DotScheme, dark, light, system, GlassBackground, dark, light (+4 more)

### Community 57 - "Color"
Cohesion: 0.15
Nodes (11): Color, .body, .body, GlassSurface, .body, Kind, raised, recessed (+3 more)

### Community 58 - "GlassSurface.swift"
Cohesion: 0.13
Nodes (14): GlassBackdropKey, BackdropPicture, .body, EnvironmentValues, .glassInteractive, .hidesOwnGlass, .insideFloatingGlass, GlassBackdrop (+6 more)

### Community 59 - ".choice"
Cohesion: 0.20
Nodes (10): AccountStep, .body, CountryStep, .body, Region, .id, .regions, OnboardingFlow (+2 more)

### Community 60 - "HomeData"
Cohesion: 0.24
Nodes (7): HomeData, .cachedPicks, .cachedTrending, Card, ChartSong, MomentCards, Trending

### Community 61 - ".play"
Cohesion: 0.21
Nodes (7): DotSectionTitle, .body, ArtistView, .body, .buttons, .isFollowed, .body

### Community 62 - ".body"
Cohesion: 0.24
Nodes (3): CollectionView, .body, .cards

### Community 63 - "FPSMeter"
Cohesion: 0.18
Nodes (6): View, DisplayLinkProxy, FPSBadge, .body, FPSMeter, QuartzCore

### Community 64 - "AudioFilePicker"
Cohesion: 0.19
Nodes (4): done, AudioFilePicker, Coordinator, .pickerHost

### Community 65 - "ThemeView"
Cohesion: 0.16
Nodes (8): GlassPreview, .body, ThemeView, .applePreview, .body, .dotStylePreview, .glassStylePreview, .zyxPreview

### Community 67 - "Format"
Cohesion: 0.16
Nodes (10): Answer, .isGone, .isPlayable, Format, .isAudioOnly, .isPlayable, .n, .seconds (+2 more)

### Community 68 - "AppModel"
Cohesion: 0.16
Nodes (8): SplashView, .body, AppModel, LaunchScreenCache, RootView, .body, ZYXApp, .body

### Community 70 - "CollectionLibrarySheet"
Cohesion: 0.23
Nodes (8): CollectionLibrarySheet, .body, Source, liked, playlist, recent, .subtitle, .top

### Community 71 - ".body"
Cohesion: 0.22
Nodes (8): EnvironmentValues, .playerActive, .playerHold, .playerInsets, OneHandPlayer, .actions, .body, ShareTarget

### Community 72 - ".sized"
Cohesion: 0.20
Nodes (6): StreamURL, ThumbURL, missingOrBadValuesGiveNil(), readsFileSize(), readsLengthAndExpiryFromStreamAddress(), thumbnailsAreAskedLarger()

### Community 73 - "PlaylistImportTests.swift"
Cohesion: 0.12
Nodes (8): clockFormatsMinutesAndHours(), clockHandlesBadValues(), momentFollowsTheDay(), apiAndPathfinderPagesAreRead(), embedPageIsRead(), matchingPicksTheClosestVersion(), outcomeKeepsOrderRepeatsAndMissing(), Testing

### Community 74 - "properties"
Cohesion: 0.12
Nodes (16): properties, CADisableMinimumFrameDurationOnPhone, CFBundleDevelopmentRegion, CFBundleDisplayName, CFBundleExecutable, CFBundleIdentifier, CFBundleName, CFBundlePackageType (+8 more)

### Community 75 - ".update"
Cohesion: 0.20
Nodes (7): SongMenu, .body, .items, SongRow, .body, QueueSheet, .body

### Community 76 - ".post"
Cohesion: 0.21
Nodes (5): MusicAPI, Failure, .errorDescription, http, unreadable

### Community 77 - "MusicItem"
Cohesion: 0.25
Nodes (4): ArtistLookup, AlbumPage, MusicItem, .isPlayable

### Community 78 - "Shelf"
Cohesion: 0.25
Nodes (8): SectionView, .body, ShelfView, .body, ArtistPage, BrowseTarget, Shelf, .id

### Community 79 - "Hashable"
Cohesion: 0.20
Nodes (12): TopArtistsRoute, Artist, .artworkURL, Title, .artworkURL, EventSong, .artworkURL, Genre (+4 more)

### Community 80 - "LibraryView"
Cohesion: 0.19
Nodes (6): CoverWidthKey, LibraryView, .body, .hero, .reorderable, ProfileNotch

### Community 81 - "Filter"
Cohesion: 0.12
Nodes (14): NewContinent, americas, asia, europe, middleEastAfrica, oceania, Filter, all (+6 more)

### Community 82 - "NewListKind"
Cohesion: 0.13
Nodes (14): NewListKind, albums, .appleOnly, artists, event, fresh, genre, newToday (+6 more)

### Community 83 - "NewView.swift"
Cohesion: 0.23
Nodes (8): NewOpenSheet, .body, .people, .songLine, NewSourcePicker, .body, View, SafariServices

### Community 84 - "PanelRoute"
Cohesion: 0.13
Nodes (15): PanelRoute, collection, country, editHome, history, .id, importPlaylist, language (+7 more)

### Community 85 - "OfflineAllView"
Cohesion: 0.15
Nodes (13): OfflineAllView, .body, .order, .search, .sort, .store, .top, OfflineSort (+5 more)

### Community 86 - "EditSongView"
Cohesion: 0.19
Nodes (8): EditSongView, .body, .footer, .lyricsSummary, .song, SongEditHost, .body, Target

### Community 87 - "PhotoTheme"
Cohesion: 0.19
Nodes (4): PhotoTheme, .blurURL, .folder, .photoURL

### Community 88 - "Place"
Cohesion: 0.21
Nodes (8): .camWrapped, CardRect, CollectionLayout, Place, .cx, .cy, everyPlaceIsFoundAtItsCentre(), surfaceWraps()

### Community 89 - "GlobeSurface"
Cohesion: 0.21
Nodes (3): GlobeSurface, .body, Touch

### Community 90 - "ShareCardSheet"
Cohesion: 0.27
Nodes (6): ShareCardSheet, .allLines, .card, .song, .switcher, .targets

### Community 92 - "PostCard"
Cohesion: 0.21
Nodes (9): PostCard, .attach, .coverImage, Kind, lyrics, songcard, week, zyxsong (+1 more)

### Community 93 - "ZYX"
Cohesion: 0.17
Nodes (12): package, path, path, ZYX, dependencies, deploymentTarget, info, platform (+4 more)

### Community 94 - "PostCardView"
Cohesion: 0.18
Nodes (10): PostCardView, .art, .body, .edits, .header, .logo, .lyrics, .song (+2 more)

### Community 95 - "ThemeBackground"
Cohesion: 0.25
Nodes (5): KeepsDotStyle, ThemeBackground, .body, ThemePage, View

### Community 96 - "UpdateChecker"
Cohesion: 0.20
Nodes (5): UpdateBanner, .body, UpdateChecker, .currentBuild, .hasUpdate

### Community 97 - "HitchWatch"
Cohesion: 0.40
Nodes (3): HitchWatch, Motion, Proxy

### Community 98 - "GenreButton"
Cohesion: 0.27
Nodes (6): GenresView, .body, GenreButton, .id, SearchResults, .isEmpty

### Community 100 - "HomeView.swift"
Cohesion: 0.27
Nodes (8): CardGridView, CardsRoute, ChartListView, .body, ChartRoute, PictureCard, .body, TopArtistsView

### Community 101 - "YTMusicParserTests.swift"
Cohesion: 0.31
Nodes (7): albumPageReadsHeaderAndTracks(), artistPageReadsSongsAndShelves(), durationText(), homeShelvesAndGenres(), json(), lyricsBrowseIdAndText(), searchSortsRowsBySongAlbumArtist()

### Community 102 - "base"
Cohesion: 0.20
Nodes (10): ASSETCATALOG_COMPILER_APPICON_NAME, CURRENT_PROJECT_VERSION, DEVELOPMENT_TEAM, GENERATE_INFOPLIST_FILE, MARKETING_VERSION, PRODUCT_BUNDLE_IDENTIFIER, PRODUCT_NAME, SWIFT_VERSION (+2 more)

### Community 103 - "CoverVersions"
Cohesion: 0.19
Nodes (5): .key, CoverVersions, PlaylistCover, full, square

### Community 106 - "SongListKind"
Cohesion: 0.22
Nodes (9): SongListKind, downloads, history, liked, .symbol, .title, SongListView, .body (+1 more)

### Community 107 - "MusicRoute"
Cohesion: 0.22
Nodes (9): MusicRoute, album, artist, collection, genres, museum, notifications, playlist (+1 more)

### Community 108 - "project.yml"
Cohesion: 0.22
Nodes (8): iOS, name, options, bundleIdPrefix, createIntermediateGroups, deploymentTarget, settings, targets

### Community 109 - "Layout"
Cohesion: 0.25
Nodes (8): Layout, columns, covers2, covers3, .label, list, .next, .symbol

### Community 111 - "Codable"
Cohesion: 0.48
Nodes (5): Edit, EditLyrics, .isEmpty, Line, Row

### Community 112 - ".begin"
Cohesion: 0.33
Nodes (4): AudioSource, downloaded, phone, server

### Community 113 - "ChooseLinesView"
Cohesion: 0.38
Nodes (3): ChooseLinesView, .body, .week

### Community 114 - "AuthFailure"
Cohesion: 0.33
Nodes (6): AuthFailure, .errorDescription, expired, notConfirmed, server, wrongPassword

### Community 115 - ".videoID"
Cohesion: 0.40
Nodes (3): YouTubeLink, readsIDsFromCommonLinks(), rejectsWhatIsNotAVideo()

### Community 116 - "Kind"
Cohesion: 0.33
Nodes (6): Kind, album, artist, playlist, song, video

### Community 117 - "packages"
Cohesion: 0.33
Nodes (6): packages, YouTubeKit, ZYXCore, exactVersion, url, path

### Community 120 - "SongListPage"
Cohesion: 0.50
Nodes (3): PlaylistView, .body, SongListPage

### Community 122 - "CFBundleDocumentTypes"
Cohesion: 0.40
Nodes (5): CFBundleTypeName, CFBundleTypeRole, LSHandlerRank, LSItemContentTypes, CFBundleDocumentTypes

### Community 123 - "UTExportedTypeDeclarations"
Cohesion: 0.40
Nodes (5): UTExportedTypeDeclarations, UTTypeConformsTo, UTTypeDescription, UTTypeIdentifier, UTTypeTagSpecification

### Community 124 - "SignUpResult"
Cohesion: 0.50
Nodes (4): SignUpResult, done, failed, needsCode

### Community 126 - "RepeatMode"
Cohesion: 0.50
Nodes (4): RepeatMode, all, off, one

### Community 127 - "Step"
Cohesion: 0.50
Nodes (4): Step, confirm, pick, start

### Community 129 - "UILaunchScreen"
Cohesion: 0.50
Nodes (4): UILaunchScreen, UIColorName, UIImageName, UIImageRespectsSafeAreaInsets

## Knowledge Gaps
- **339 isolated node(s):** `Security`, `.isSignedIn`, `done`, `needsCode`, `failed` (+334 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 655 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `String` connect `String` to `.body`, `NewTab`, `SongEdits`, `DotPressStyle`, `OfflineSection`, `Lyrics`, `RemoteImage`, `PlayerEngine`, `DotHeader`, `Library`, `Shell.swift`, `PlaylistImport`, `.add`, `View`, `AccountStore`, `FastLink`, `StreamResolver`, `OfflineCover`, `Log`, `ZYXCore`, `SharedEditsSheet`, `AudioModePopup`, `OfflineStore`, `YTPlayerLink`, `SleepTimer`, `GlobeTexture`, `Foundation`, `ListeningPerson`, `SearchView`, `.api`, `HomePage`, `LibraryStore`, `HomeView`, `PlaylistImporter`, `PlayQueue`, `OfflineStats`, `Play`, `LoopPost`, `Identifiable`, `DownloadManager`, `ImportView`, `Equatable`, `PlayerView`, `UIState`, `.isLocal`, `OfflineWelcome`, `YTMusicParser`, `.musicDestinations`, `CaseIterable`, `GlassSurface.swift`, `.choice`, `HomeData`, `.play`, `.body`, `AudioFilePicker`, `ThemeView`, `.parse`, `Format`, `.song`, `CollectionLibrarySheet`, `.body`, `.update`, `.post`, `MusicItem`, `Shelf`, `Hashable`, `LibraryView`, `Filter`, `NewListKind`, `NewView.swift`, `PanelRoute`, `OfflineAllView`, `EditSongView`, `ShareCardSheet`, `PostCard`, `PostCardView`, `ThemeBackground`, `HitchWatch`, `GenreButton`, `.editsCard`, `HomeView.swift`, `YTMusicParserTests.swift`, `CoverVersions`, `EnterIn`, `SongListKind`, `MusicRoute`, `Layout`, `Codable`, `.begin`, `ChooseLinesView`, `AuthFailure`, `.videoID`, `Kind`, `.date`, `NotificationsView`, `SongListPage`, `SignUpResult`, `.isLiked`, `Step`, `.now`?**
  _High betweenness centrality (0.566) - this node is a cross-community bridge._
- **Are the 135 inferred relationships involving `DotPressStyle` (e.g. with `.buttons` and `.card()`) actually correct?**
  _`DotPressStyle` has 135 INFERRED edges - model-reasoned connections that need verification._
- **What connects `Security`, `.isSignedIn`, `done` to the rest of the system?**
  _339 weakly-connected nodes found - possible missing edges._
- **Should `.body` be split into smaller, more focused modules?**
  _Cohesion score 0.051061388410786 - nodes in this community are weakly interconnected._
- **Why does `DotRecessed` connect `DotPressStyle` to `.body`, `NewTab`, `SongEdits`, `OfflineSection`, `RemoteImage`, `PlayerEngine`, `DotHeader`, `Shell.swift`, `.add`, `View`, `CGFloat`, `SharedEditsSheet`, `AudioModePopup`, `ListeningPerson`, `SearchView`, `.api`, `HomePage`, `HomeView`, `DotPalette`, `Play`, `LoopPost`, `OfflineWelcome`, `Color`, `.choice`, `HomeData`, `.play`, `ThemeView`, `CollectionLibrarySheet`, `.body`, `LibraryView`, `NewView.swift`, `SignInSheet`?**
  _High betweenness centrality (0.030) - this node is a cross-community bridge._
- **Are the 110 inferred relationships involving `DotRaised` (e.g. with `.header()` and `.mostPlayed()`) actually correct?**
  _`DotRaised` has 110 INFERRED edges - model-reasoned connections that need verification._
- **Should `NewTab` be split into smaller, more focused modules?**
  _Cohesion score 0.07682177348551361 - nodes in this community are weakly interconnected._