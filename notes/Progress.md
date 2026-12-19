# Progress

Read this first when picking the work up. It says where things stand, where each thing is kept, and what to do next. Newest entry on top.

## Where things are kept

| What | Where |
|---|---|
| App code | branch `pc`, folder `desktop/` |
| Decisions and design | this branch, `notes/` |
| Code graph, one note per symbol | this branch, `graph/` (made by graphify from `pc` at `7316f8c`) |
| Mock generators | this branch, `mock/` |
| Mocks | design canvas "ZYX Offline music mock", page "PC (Windows)" |
| Builds | pre-release `pc-latest` on GitHub |

## Finding your way in the code without reading all of it

Two tools, both run locally and need no key.

**graphify** — the map to look at. Already exported into `graph/`.
- `graph/GRAPH_REPORT.md`: the hubs. `Audio` (34 links), `App()` (32), `Store` (19), `YouTube` (19), `playYouTube()` (9), `useMusic()` (8).
- One note per symbol, for example `graph/playYouTube().md`, `graph/Audio.md`, `graph/YouTube.md`, `graph/useMusic().md`, `graph/App().md`. Each lists what it calls and what refers to it, with file and line.
- `graph/graph.canvas` is the whole map; `graph/graph.html` opens in a browser.
- Regenerate: `tools/refresh-graph.sh <path to pc checkout>`. `graph/SOURCE_COMMIT` names the `pc` commit it was made from.

**codegraph** — the one to ask before changing code. Nothing of it is stored here; its index rebuilds in about a second.
```bash
npm i -g @colbymchenry/codegraph
codegraph telemetry off
cd desktop && codegraph init .
codegraph callers yt_play          # who calls a symbol
codegraph impact play_decoder      # what a change touches
codegraph explore "how a YouTube song gets downloaded and played"
```

Tested on this code on 2026-12-19:

| Question | codegraph | graphify |
|---|---|---|
| Who calls `yt_play`? | `playYouTube`, `src/youtube.ts:141` (right, crosses from TypeScript to Rust) | no call sites listed |
| What does changing `play_decoder` touch? | `start`, `play_kept`, `play` in `youtube.rs` (right) | "nothing" (wrong: `start` calls it at `youtube.rs:230`) |
| Reads docs too | no | yes |
| Something to look at | no | report, HTML map, Obsidian vault |

So: codegraph for impact and callers, graphify for the picture. Neither documents support for Tauri's `invoke`; when a command changes, also search for its name by hand.

## Log

### 2026-12-19 — server outage; Library on the rail; phone library

- Supabase was down from about 10:00 to 14:26 (Vietnam time): almost every request timed out, Postgres refused connections. The owner restarted the project and it came back. Cause not found. Database is 433 MB of the Free plan's 500 MB (largest: `library_backups` 166 MB, `device_logs` 120 MB, `shared_playlists` 46 MB). The organization is over the Free quota (cached egress 192 %, log ingestion 165 %, storage 98 %); grace period ends 2027-01-13, after which requests get 402.
- Build `89ad610` (run 50460373037, success): Library on the rail (the avatar now opens Settings); the phone library read from `library_backups` (Liked Songs, playlists, recent plays) shown in Library and on Home; songs whose id is not a YouTube id are files on the phone and show as "On your phone only". Read only: nothing is written back yet. Sign-in waits 20 s at most and says when the server is down.

### 2026-12-19 — Dot built into the app, test build

- Asked to build and get a test copy. The UI was rewritten to the Dot mocks (commit `91f970d` on `pc`, build run 50457094476, success).
- Works with real data: sign in or continue as guest, chart (YouTube Music chart, as before), Feed with Following, posts and Listening now, local library, YouTube Music and YouTube search, album playback, queue, shuffle, repeat, history, Settings.
- Not in this build (mocked only): Apple Music chart with matching, lyrics, Live, comments and posting, Share to Feed, edit profile, follows, import, artist and playlist pages, the Windows settings, listening modes, opening links in a browser (needs a plugin that is not approved). The five Rust items are not done yet.
- Checked in a browser at 1440×900 and 1100×720 (without the server, so data was empty); not yet run on a real PC.

### 2026-12-19 — row F, the remaining screens

- Row E judged OK. Asked to list and draw everything left.
- Row F drawn (12 boards): sign in, first-run questions, first run, import, edit profile, follows, three Settings sections, Search YouTube tab, New albums, Your playlists.
- Proposals in row F to confirm: Windows settings list; Music folders options (watch folders, .lrc lyrics, ignore short files); Account › Your data.

### 2026-12-19 — follow-on screens

- D5 to D9 judged OK. Live is put off for later.
- Row E drawn: playlist, artist, another user's profile, Share to Feed, popups (Listening now, song menu, wrong song), Settings. Waiting for feedback.
- Additions to confirm: "Play in ZYX" in the Listening now popup (phones only had the two Find buttons); Windows section in Settings; Glass shown as a coming theme.

### 2026-12-19 — Feed cards richer; New and Search drawn

- Feed was OK but the post cards felt empty; redrawn with a dot waveform, Play and Queue on the song card and a bigger lyrics card.
- D7 New, D8 Search before typing, D9 Search results drawn in Dot. Waiting for feedback.

### 2026-12-19 — Dot queue and Feed; New and Search agreed in words

- Feed: three columns approved to try; comments open on the right. D5 and D6 drawn.
- Search: YouTube and YouTube Music only.
- New: Apple Music data; asked whether its songs can play in the app (answer: yes, by finding them on YouTube).
- Rust: all five candidates approved for the code stage.

- D4 · Player: queue drawn in Dot: the queue sits on a dark raised panel over the smoke, rows in a recessed tray, the next song raised and marked "Next", the dock's queue button pressed in with the red dot.
- Feed, New and Search: layouts proposed in words, waiting for answers before drawing. New keeps its data from Apple Music (RSS charts, iTunes Search).
- Asked: where Rust could make the app faster. Proposals listed in [[Open items]].

### 2026-12-19 — Dot becomes the look, Library designed

- Decision: the app's default look is **Dot**. Glass is put aside and discussed later.
- Three Dot mocks made (row D on the canvas): D1 Home, D2 Library, D3 Player. Reaction: "ok". See [[Design]].
- Library is new on PC: profile column on the left (cover image, avatar, name, last played, hours, followers, following, Profile / Playlists switch), music on the right (search, Continue, Your music, Recently added, Most played).
- Still to confirm: Library opens from the avatar on the rail; the "This week" numbers in the profile column; avatars and artist pictures in grey.
- Not done in Dot yet: the queue state of the player; Feed, New, Search, Live.

### 2026-12-19 — notes branch, code graph tools

- This branch created. graphify and codegraph compared (table above).

### 2026-12-19 — glass player mock

- Mock 2b: smoke fills the window, rail and dock as glass in the ColorOS 17 manner. Liked; wants more refraction inside the panels; rim to be tuned later. Parked until the glass talk. See [[Glass]].

### 2026-12-18 to 19 — minimal layout, player

- Bento layouts A and B dropped for a minimal flat layout. Home, Player with lyrics, Player with queue agreed as layouts. See [[Design]].

### 2026-12-18 — YouTube playback

- Works on a real PC. The later build (plays while downloading, video track hidden, replay from memory) is pushed and built but not yet confirmed. See [[YouTube playback]].

### 2026-12-18 — first builds

- Shell with a glass test, sign-in, New chart, read-only Feed, local file playback.

## Next, in order

1. Get answers on the three open Dot points above.
2. Owner tests build 91f970d and sends feedback and the log.
3. Next code: the five approved Rust items, Apple Music chart with matching, then the mocked screens not yet built (see the log entry above). Push with `[build]` only when asked.
4. Glass, after that.

## How the work is done

- Follow [[Update rules]]: what to update and when, including this file at the end of every session.

- One screen at a time, mock first, approval before the next.
- Push or build only when asked. A commit on `pc` with `[build]` starts the Windows build.
- No new library without approval.
- Everything in the repo in English.
