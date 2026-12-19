# Code map

Every Swift and Metal file on `ios-native`, by folder, with the first comment line written in the file.

### `App/Sources/`

| File | What it is (first comment line in the file) |
|---|---|
| `AppLog.swift` | The app's own log (Settings > App log), in English, made to be copied and sent when something is wrong. |
| `ZYXApp.swift` | The app's long-lived objects, made once. |

### `App/Sources/Account/`

| File | What it is (first comment line in the file) |
|---|---|
| `AccountStore.swift` | Signs in to the main app's ZYX account (Supabase) and restores the library backup from it, one way: |

### `App/Sources/Library/`

| File | What it is (first comment line in the file) |
|---|---|
| `DownloadManager.swift` | Saves songs (audio and cover) to the phone so they play offline. |
| `ImageCache.swift` | Pictures kept in memory and shrunk to a size lists draw cheaply. |
| `LibraryStore.swift` | Library files are written one at a time, off the main thread, in the order they were asked for. |
| `OfflineStats.swift` | What Offline music has been playing, kept on this phone only (`offlinestats.json`): each song's plays, and the |
| `OfflineStore.swift` | Offline music (17/12, Tyson): songs imported from the Files app, kept only on this phone, for the App Store |
| `SongEdits.swift` | Edit song (18/12, Tyson): a person's own name, artist, album, lyrics and cover for a song imported from Files. |

### `App/Sources/Music/`

| File | What it is (first comment line in the file) |
|---|---|
| `HomeData.swift` | Home's data, the same sources as the main app (src/data/homeData.ts, trending.ts, MomentsSection.tsx): |
| `MusicAPI.swift` | YouTube Music's own web API (InnerTube, client WEB_REMIX): search, artist, album, lyrics. |
| `PlaylistImporter.swift` | Importing a playlist or album from a link, as ZYX Lab does (src/screens/ImportScreen.tsx, src/music/spotifyImport.ts). |

### `App/Sources/Player/`

| File | What it is (first comment line in the file) |
|---|---|
| `FastLink.swift` | Gets a stream address straight from YouTube's `/player` API, the way ZYX Lab does (youtubei.js), instead of |
| `LinkCache.swift` | Stream addresses kept on disk between launches (Caches/stream-links.json), so a song played again starts without |
| `PlayerEngine.swift` | Where the current song's audio came from. |
| `SoundFX.swift` | Speed stops of the Audio mode popup. Slower and faster change the pitch too, like the slowed / sped up versions |
| `StarterTracks.swift` | Songs Home offers before the user has played anything, by YouTube video ID. Titles are fetched from YouTube. |
| `StreamResolver.swift` | Turns a YouTube video ID into a playable audio URL. |

### `App/Sources/Shaders/`

| File | What it is (first comment line in the file) |
|---|---|
| `Glass.metal` | Edge of a glass card (GlassSurface.swift). The card already shows the background behind it; this bends |
| `Globe.metal` | My Collection's globe: the lab's shader (src/components/collection/Globe.tsx, SKSL) in Metal, in the Dot look |
| `Smoke.metal` | The vinyl player's coloured smoke (SMOKE_SKSL in src/theme/effects/smoke.ts on lab, same maths): four colours |

### `App/Sources/Theme/`

| File | What it is (first comment line in the file) |
|---|---|
| `AppTheme.swift` | The app's theme, chosen in Theme (account page): |
| `Dot.swift` | Dot style: black and white with one red dot, solid surfaces, depth from raised and recessed shapes. |
| `PhotoTheme.swift` | MARK: Photo theme store |

### `App/Sources/Views/`

| File | What it is (first comment line in the file) |
|---|---|
| `ArtistPageView.swift` | Artist page (the main app's ArtistScreen): the photo across the top, the page as a rounded sheet over it with the |
| `AudioModePopup.swift` | Audio mode, opened by the headphones pill of the player (Lab's AudioModeSheet, in Dot): a stack floating at the |
| `BrowseViews.swift` | A full section ("see all") or a genre page: every shelf it has, songs as a list, the rest as tile rows. |
| `CollectionView.swift` | My Collection (lab: src/screens/MyCollectionScreen.tsx + components/collection/Globe.tsx), rebuilt for the native app |
| `Community.swift` | A post in the community feed (post_rows), as the main app shows it. |
| `Components.swift` | A song's cover from the image cache (downloaded copy first, then YouTube). |
| `DockLens.swift` | Springs of the Lab dock (src/components/AppleDock.tsx: SNAP, LENS, SQUISH and the drag stretch). |
| `EditSongView.swift` | Edit song (18/12, Tyson; mock boards 31–38): cover, name, artist, album and lyrics of a song imported from Files. |
| `FPSMeter.swift` | Counts screen refreshes each second and the longest gap between two, to see if scrolling holds 120 fps. |
| `FeedCards.swift` | A share card on a post (mocks ShareLyrics, ShareSong, FeedWeek, 18/12, Tyson): a lyrics card or a song card made |
| `FeedPresence.swift` | Who is around (18/12, Tyson): a green dot on people you follow who opened ZYX in the last 5 minutes, and |
| `GlassSurface.swift` | What glass surfaces sit on: the background picture (sharp and pre-blurred) or a plain colour, its size, and the |
| `GlobeTexture.swift` | The flat picture of My Collection's surface (lab: src/components/collection/globeTexture.ts): every place drawn as a |
| `HomeView.swift` | Home, the main app's layout (src/screens/HomeScreen.tsx on lab) in Dot: your playlists as recessed chips, |
| `HomeWelcome.swift` | Library › Offline music before any song (mock board ProEmpty, 18/12, Tyson): the profile stays on top, and under |
| `ImportView.swift` | Opens the import page from any navigation stack that has musicDestinations(). |
| `LibraryView.swift` | Library, the main app's layout in Dot: a profile card (what's playing, your name, hours this month, followers, |
| `LogView.swift` | Opens the log page from any navigation stack that has musicDestinations(). |
| `LoopPost.swift` | The image's outline with the notch cut from its bottom-left corner (notchPath in src/components/feed/LoopPost.tsx). |
| `LyricsAndAccount.swift` | Lyrics for the song playing. Timed lyrics follow the song; tap a line to jump there. |
| `LyricsEditorView.swift` | Lyrics in Edit song (18/12, Tyson; mock boards B2–B4). Two kinds, switched at the top: |
| `LyricsPanel.swift` | The lyric screen of the one-hand player: a panel pressed into the page that slides up over the player. The line |
| `MusicViews.swift` | Where a row or tile leads. |
| `NewPages.swift` | The pages behind the New tab: one See all page per section, each with its own layout (mock boards 17-22), and the |
| `NewView.swift` | Home › New: today's song chart for the user's country, from YouTube or Apple Music (Settings › New from). |
| `OfflineOverview.swift` | Which cards the Your music page shows. |
| `OfflineSearch.swift` | Search, the round button by the dock (mock boards SrchA0–A2, 18/12, Tyson). Before typing: Recent (Delete all, |
| `OfflineView.swift` | Offline music's pages. |
| `Onboarding.swift` | First run, as in the main app's flow (no Alex here): Welcome → Language → Account → Country → Age group → Occupation. |
| `Panel.swift` | The account page from the avatar (src/components/AccountDrawer.tsx on lab), as Tyson's 16/12 mock in Dot: |
| `PlayerHost.swift` | The player styles the user can pick by holding the player (the Lab's theme.player.look, "classic" and "halo" |
| `PlayerStage.swift` | The player opening out of the mini player and going back into it (src/components/PlayerTransition.tsx on lab). |
| `PlayerView.swift` | — |
| `SearchDiscover.swift` | Search before typing (src/components/search/SearchDiscover.tsx + SearchRail.tsx on lab): a rail of vertical tabs |
| `Shell.swift` | Pages opened from the account panel, shown over the app. |
| `ThemeView.swift` | Theme (from the account page): |
| `UpdateAndSplash.swift` | Checks GitHub for a newer test build (the "ios-native-latest" pre-release) when the app opens. |
| `VinylPlayer.swift` | The player, the main app's "Vinyl" look (src/screens/VinylPlayer.tsx on lab), ported with the same geometry: |

### `Packages/ZYXCore/Sources/ZYXCore/`

| File | What it is (first comment line in the file) |
|---|---|
| `BackupImport.swift` | The main ZYX app's library backup (library_backups.data, see src/data/db.ts LibraryDump in the React Native app). |
| `CollectionLayout.swift` | My Collection's places, the same layout as the main app (src/data/collection.ts): a flat surface 1080 x 1170 |
| `JSONWalk.swift` | Small helpers for reading YouTube's large, loosely shaped JSON without a full model for every layout. |
| `Library.swift` | One play of a song. |
| `Lyrics.swift` | The line playing at `position` (the last line whose time has passed), for synced lyrics. |
| `PlayQueue.swift` | The list of songs to play (by YouTube video ID) and which one is current. |
| `PlaylistImport.swift` | The pure parts of importing a playlist or album from a link, ported from ZYX Lab (src/screens/ImportScreen.tsx and |
| `Stats.swift` | Listening numbers worked out from the play log (Museum calendar, today's board, Stats). |
| `StreamURL.swift` | The real song length that YouTube puts in its stream address (`dur=270.465`). |
| `YTMusicParser.swift` | A row or tile from YouTube Music: a song or video (plays by video ID), an album or an artist (open by browse ID). |
| `YTPlayerLink.swift` | The pure parts of getting a stream address straight from YouTube's `/player` API (no network, no JavaScript): |
| `YouTubeLink.swift` | Reads a YouTube video ID out of whatever the user pasted: a bare ID or a youtube.com, music.youtube.com, |
| `ZYXCore.swift` | A song position or length as the player shows it: 0:07, 3:05, 1:02:09. |
