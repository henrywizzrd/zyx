# Code map

Everything is under `desktop/` on the `pc` branch. The generated notes in `graph/` have one page per symbol; this page is the overview.

## Rust — `desktop/src-tauri/src/`

| File | What it does |
|---|---|
| `lib.rs` | Registers the commands the UI can call: `account`, `sign_in`, `sign_out`, `rpc`, `music_library`, `music_scan`, `music_cover`, `music_play`, `music_toggle`, `music_seek`, `music_volume`, `music_status`, `yt_fetch`, `yt_body`, `yt_play`, `yt_play_kept`, `yt_log` |
| `account.rs` | `Store`: HTTP client (45 s timeout), session file, token refresh, `rpc` (names must be lowercase with underscores) |
| `audio.rs` | `Audio`: scans a folder up to 6 levels deep, reads tags, keeps `library.json`, plays scanned files, reports `Status` (path, position, duration, paused, ended, volume). A ticket counter tells a stale playback request from the current one |
| `youtube.rs` | `YouTube`: the fetch bridge for `youtubei.js`, the piece-by-piece download, the streaming reader, hiding the video track, the last three songs kept in memory, the log |

## UI — `desktop/src/`

| File | What it does |
|---|---|
| `main.tsx`, `styles.css` | Entry, fonts, base styles |
| `App.tsx` | The whole screen today: test layout, sign-in, chart, feed, player, log panel |
| `api.ts` | `rpc`, `useAccount`, types, `region()` from the time zone, `timeAgo` |
| `music.ts` | `useMusic()`: library, status polling every 250 ms, queue, next on end, stops after two failures in a row |
| `youtube.ts` | Builds the YouTube session, picks a stream, calls `yt_play` |
| `log.ts` | In-app log, also drains the Rust log |
| `glass.tsx`, `shape.ts` | Glass panels and the path shapes they use |
| `icons.tsx` | Icons |

## Other

- `desktop/src-tauri/tauri.conf.json` — window and bundle settings
- `desktop/src-tauri/capabilities/default.json` — what the UI may ask the shell to do
- `.github/workflows/pc.yml` — the Windows build, see [[Build and release]]
- `desktop/docs/task-youtube-playback.md` — the original task note for YouTube playback, now done

## The two halves meet at `invoke`

The UI calls Rust by command name, for example `invoke("yt_play", …)` in `youtube.ts` reaches `yt_play` in `lib.rs`. Neither graph tool promises to follow that link, so check it by searching for the command name when a command changes.
