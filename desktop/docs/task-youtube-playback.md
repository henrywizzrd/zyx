# Task: YouTube playback in ZYX PC

Owner: Fable. Branch: `pc`. App: `desktop/` (Tauri 2, Rust in `src-tauri/`, React + TypeScript in `src/`).

## Goal

The three chart cards on Home and the Up next list (YouTube Music chart from the `new_tab` RPC) play inside the app,
like ZYX Lab does on phones. Today only songs from the user's music folder play (`src-tauri/src/audio.rs`).

## What already works on phones (reuse it, don't reinvent it)

ZYX Lab (branch `lab`, `src/music/ytmusic.ts`) gets streams with `youtubei.js`:

- `getSession()`: `Innertube.create({ cache })`, the player is downloaded once and cached (`player-cache.yml` on main keeps a copy fresh)
- `getAudioOnce()`: `yt.getStreamingData(id, { type: 'audio', quality: 'best', format: 'mp4', client })`, trying a list of clients,
  the last client that worked goes first, each link is checked with a 2-byte `Range` request, ~25 s budget in total
- `getAudio()`: on failure asks `whyUnplayable` (IOS client `getBasicInfo`); private / removed / copyright songs fail at once,
  otherwise one retry with a new session

## Suggested shape on PC

- Run `youtubei.js` in the WebView (same code path as Lab). WebView fetches are blocked by CORS, so give Innertube a `fetch`
  that goes through Rust (`tauri-plugin-http`) or a small Rust command.
- Play the stream with Rust so local files and YouTube share one player: download the audio (m4a) through Rust into memory or
  a cache file and hand it to `rodio` (`Decoder` needs `Read + Seek`). Start playback as soon as possible; a short wait at
  first play is acceptable, a gapless queue is not needed yet.
- Put the Rust side in `src-tauri/src/youtube.rs`; keep `audio.rs` as the one player (add something like `play_bytes`).
- Frontend: `src/music.ts` (`useMusic`) owns the queue; extend it so a queue item is either a local path or a YouTube id.
  The chart card ▶ buttons in `src/App.tsx` then play `songs[k]`, and the Up next rows play from the chart.

## Rules

- Ask Tyson before adding any library. Already proposed to him: `youtubei.js` (same as Lab), `tauri-plugin-http`.
- No BotGuard / PO token generation, no `bgutils-js`, nothing that gets around "Sign in to confirm you're not a bot".
  When YouTube refuses, show a short English message on the player and move to the next song.
- Nothing that saves YouTube audio as a file the user can keep (no converter). A temporary cache for the song being played is fine.
- All text in the app, commits and notes in English. Commits as `Nguyen Tyson <shyntisne@gmail.com>`, no AI co-author lines.
- `[build]` in a commit message on `pc` builds the Windows exe (`.github/workflows/pc.yml`) and replaces the `pc-latest` pre-release.

## Done when

On Tyson's Windows PC: pressing ▶ on chart card 1 starts the song within a few seconds, pause / seek / volume / next work,
and a song YouTube refuses shows a message instead of silence.
