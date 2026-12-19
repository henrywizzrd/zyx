# Stack

- SwiftUI app, iOS 17+, Swift 5 language mode; XcodeGen builds `ZYX.xcodeproj` from `project.yml` on the build machine (the project file is never committed). Version 0.6.0.
- `Packages/ZYXCore`: local Swift package with the logic that needs no UI (library, play queue, lyrics, stats, playlist and backup import, YouTube Music parsing, stream links, collection layout) and its tests.
- `App/Sources`: Account, Library (offline store, downloads, image cache, song edits, stats), Music (Home data, API, playlist importer), Player (engine, stream resolver, link cache, sound FX), Theme (Dot, Glass/Photo), Views, Shaders (`Glass.metal`, `Globe.metal`, `Smoke.metal`).
- YouTubeKit 0.4.12 (pinned) for YouTube audio links; its remote fallback sends video IDs and the IP to `remote-production.youtubekit.dev` and must be self-hosted or removed before a public release.
- Server: the same Supabase project as the Expo app.
