# ZYX iOS (native)

A separate, native iOS version of ZYX, written in Swift and SwiftUI. It lives on its own branch and does not share code with the React Native app on `main` / `lab`.

- Look: Dot style only (black and white, one red dot), no Liquid Glass
- Minimum iOS: 17.0
- Bundle ID: `com.henrywizzrd.zyx.ios`, display name "ZYX iOS", so it installs next to the main app instead of over it

## Layout

| Path | What it is |
| --- | --- |
| `project.yml` | XcodeGen spec. The Xcode project is generated from it and never committed |
| `App/Sources/Theme` | Dot palette, fonts, raised and recessed surfaces |
| `App/Sources/Player` | Playback engine and stream links |
| `App/Sources/Library` | Library file, downloads, cover cache |
| `App/Sources/Music` | YouTube Music API (search, artist, album, lyrics) and lyrics lookup |
| `App/Sources/Account` | Sign-in and backup restore over Supabase's REST API |
| `App/Sources/Views` | Screens |
| `App/Resources` | Asset catalog (app icon) and fonts |
| `Packages/ZYXCore` | Non-UI code (music sources, queue rules, formatting), tested with `swift test` |
| `.github/workflows/ios-native.yml` | Builds the unsigned IPA on a macOS runner |

## Building

There is no local Mac. Builds run on GitHub Actions:

- push to `ios-native` with `[build]` in the commit message, or
- run "ZYX iOS native" by hand from the Actions tab.

The unsigned IPA is attached to the workflow run as an artifact (kept 30 days). Sign and install it with ESign or SideStore.

## Roadmap

1. M0: skeleton, app icon, CI that builds an IPA (done)
2. M1: playback, background audio, lock screen and Control Center (done)
3. M2: Dot components, dock and mini player, Home and Player, fps meter (first version)
4. M3: library (liked, history, playlists) and downloads for offline play (first version)
5. M4: sign in with the main app's account and restore its library backup, read-only (first version)
6. M5: search, artist, album, lyrics (first version)

7. From the Lab app (first version): splash, first-run flow with sign-up, YouTube Music Home shelves, see-all sections, moods & genres, Museum calendar, My Collection globe, Feed with likes, comments and posts, profiles with follow, notifications, update banner

8. Dot redesign from the Lab layouts (0.6.0): ZYX and Apple Music docks, account panel, Home with Lab data (your country's Trending chart from the ZYX server, For right now by time of day, Top artists, mixes, Playlist picks), Loop feed posts, Search rail, Library profile card, My Collection with the Lab's 112-place layout bent by a Metal shader, song radio at the end of the queue, timed lyrics from YouTube Music and SimpMusic

Not yet: Live listening rooms, widgets. Alex is not part of this app. An Android version in Kotlin follows the iOS one.

## Getting audio links

`App/Sources/Player/StreamResolver.swift` uses YouTubeKit. It first extracts the link on the phone. If that fails and "Server fallback" is on, it asks YouTubeKit's remote server (`remote-production.youtubekit.dev`, run by the library's author). That server sees the video ID and the phone's IP, and the phone runs the HTTP requests it sends back. Plan: host our own copy of the server before any public release.

## Fonts

`ZyxDot-Bold.ttf` is the same font the main app uses, under the SIL Open Font License (`App/Resources/Fonts/OFL-Handjet.txt`).
