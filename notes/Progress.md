# Progress

## Where it stands (2026-12-19)

- `ios-native` at `1700472` (2026-12-18), 101 commits. A local commit `b3ab696` (My Collection holds only music on the iPhone; any YouTube song started anywhere opens a popup to play it elsewhere) is not pushed or built; it waits for the owner's "build".
- Direction (2026-12-18): Home = **New + Feed** (Song page removed); Library = **Offline music only** (songs imported from Files); Like and Download for YouTube songs removed; a song on a Feed post opens a popup (YouTube Music / browser) instead of playing.
- Built: New tab (charts from YouTube Music or Apple Music, events row, Top albums/playlists/by genre, artist pages with a shared 24 h server cache), Offline music (Continue, Your music, Liked Songs, Recently added, Most played, playlist page with cover on top), Edit song (cover, name, artist, album, plain or timed lyrics on a waveform timeline; edits saved to the account and shareable as a file), Search (offline first, then today's charts), Feed (Following / Everyone, online dots, Listening now, share cards), players (vinyl, one-hand with lyric slot), Audio mode (8D, speed, sleep timer, crossfade), Theme (Dot System/Light/Dark; Glass with Light/Dark/Photo background, Clear/Frosted).
- Live (rooms) untouched; next topic is a host playing their own offline music for listeners.
- The dock's Search button redesign was next on the list after Search.

## Next, in order

1. Owner says "build" → push `b3ab696` and dispatch the iOS build.
2. Live rooms with the host's offline music (approach not decided).
3. Remove YouTubeKit (and its remote fallback) before any public release.

## Log

### 2026-12-19
- graphify SQL reader installed on the working machine (owner approved); the install line in Update rules now includes it.
- Notes branch created: code map and graph from `ios-native@1700472`. graphify reported syntax-error regions in `MusicAPI.swift` (line 29) and `HomeView.swift` (line 411); those files are only partly in the graph.
