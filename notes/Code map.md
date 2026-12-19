# Code map

Everything is under `desktop/` on the `pc` branch. The generated notes in `graph/` have one page per symbol; this page is the overview.

## Rust — `desktop/src-tauri/src/`

| File | What it does |
|---|---|
| `lib.rs` | Registers the commands the UI can call: `account`, `sign_in`, `sign_out`, `rpc`, `music_library`, `music_scan`, `music_cover`, `music_play`, `music_toggle`, `music_seek`, `music_volume`, `music_status`, `yt_fetch`, `yt_body`, `yt_play`, `yt_play_kept`, `yt_log` |
| `account.rs` | `Store`: HTTP client (45 s timeout), session file, token refresh, `rpc` (names must be lowercase with underscores) |
| `audio.rs` | `Audio`: scans a folder up to 6 levels deep, reads tags, keeps `library.json`, plays scanned files, reports `Status` (path, position, duration, paused, ended, volume). A ticket counter tells a stale playback request from the current one |
| `youtube.rs` | `YouTube`: the fetch bridge for `youtubei.js`, the piece-by-piece download, the streaming reader, hiding the video track, the last three songs kept in memory, the log |

## UI — `desktop/src/` (Dot look since 91f970d)

| File | What it does |
|---|---|
| `main.tsx`, `styles.css`, `dot.css` | Entry, fonts, base styles; `dot.css` holds the Dot depth classes (`up`, `up2`, `down`, `white`) and helpers |
| `App.tsx` | The shell: rail, page switch, five-piece dock, window buttons, Ctrl+K, Space, toast, sign-in gate |
| `ui.tsx` | Dot building blocks: `Round`, `Pill`, `Switch`, `Track` (slider), `Art` (cover, local or URL), `Face`, `Tray`, `Toggle`, `Head`, `Wave`, `useSize` |
| `data.ts` | `useLoad` (with a localStorage copy), the `Ctx` passed to every page, `chartItem`, `Page` |
| `smoke.tsx` | The ZYX smoke shader in WebGL, drawn at 360 px wide and scaled up, about 30 fps |
| `pages/home.tsx` | Trending hero, Top songs, Your music (albums from local files), Your artists, Recently played; `groupBy`, `changeText` |
| `pages/library.tsx` | Profile column and local songs with search and sort, Most played, Recently added |
| `pages/player.tsx` | Smoke stage, cover, Up next (lyrics are not on PC yet, so the queue always shows) |
| `pages/feed.tsx` | Following (`following_online`), posts (`post_rows`), Listening now (`listening_now`), Play in ZYX via a YouTube Music match |
| `pages/new.tsx` | Chart table, #1, Rising fast, New on the chart |
| `pages/search.tsx` | YouTube Music and YouTube search, recent searches, album playback |
| `pages/settings.tsx` | Account, Appearance, Playback, Music folders, Log, About |
| `pages/signin.tsx` | Sign in, or continue without an account |
| `api.ts` | `rpc`, `useAccount`, types, `region()`, `timeAgo` |
| `music.ts` | `useMusic()`: library, status polling, queue, shuffle, repeat, play next, history and play counts in localStorage |
| `youtube.ts` | YouTube session and playback; `searchMusic`, `searchVideos`, `albumSongs`, `findSong` |
| `log.ts`, `icons.tsx` | Log and icons |
| `glass.tsx`, `shape.ts` | Glass panels (unused while Dot is the look, kept for glass later); `shape.ts` also gives the feed card its notch |

## Other

- `desktop/src-tauri/tauri.conf.json` — window and bundle settings
- `desktop/src-tauri/capabilities/default.json` — what the UI may ask the shell to do
- `.github/workflows/pc.yml` — the Windows build, see [[Build and release]]
- `desktop/docs/task-youtube-playback.md` — the original task note for YouTube playback, now done

## The two halves meet at `invoke`

The UI calls Rust by command name, for example `invoke("yt_play", …)` in `youtube.ts` reaches `yt_play` in `lib.rs`. Neither graph tool promises to follow that link, so check it by searching for the command name when a command changes.
