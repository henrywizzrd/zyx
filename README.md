# ZYX Android

The Android version of ZYX, written in Kotlin with Jetpack Compose. A separate app (`com.henrywizzrd.zyx.android`) that installs next to ZYX and ZYX Lab.

It takes over what ZYX Lab does on Android, one batch at a time; new features go here first. In it so far: two players, dock and mini player, Search, queue, lyrics, audio mode, Home, the Feed to read, Liked Songs, playlists, downloads, history, playing offline.

| Folder | What it holds |
| --- | --- |
| `js/` | The link and search code of ZYX Lab (`music.ts`), what QuickJS lacks of a browser (`host.js`), the loop that takes calls (`main.js`) |
| `app/.../link` | Runs that code in QuickJS on its own thread, keeps stream links in memory |
| `app/.../play` | Media3 playback service and what is playing, for the screen |
| `app/.../keep` | The library on the phone: likes, playlists, downloads, history (same tables as ZYX Lab) |
| `app/.../ui` | The screens |
| `app/.../log` | The daily log, reports to the developer and the frame counter |

Build: the workflow "ZYX Android", by hand or by a commit whose message starts with `build:`.

Libraries: Jetpack Compose, Media3, Coil (Apache 2.0), quickjs-kt (Apache 2.0, pinned), youtubei.js (MIT).
