# Open items

## To build

- Rebuild `App.tsx` to the agreed [[Design]]: rail, five-piece dock, Home, player with smoke, queue.
- The player in [[Glass]], with an fps counter to measure it on a real PC.
- Shuffle, repeat and lyrics.

## To design

- Feed, New, Search, Live, Settings, and the player's queue state, in Dot.
- Confirm: Library opens from the avatar on the rail; the "This week" numbers; grey avatars.
- A light version of Dot.
- How Home's Trending differs from the New page.
- Keep or drop: the "All songs" tile, the queue's Clear button, the per-row menu.
- Do dimmed lyric lines need more contrast over the smoke?
- Glass on pages without smoke.

## To confirm

- The latest YouTube build on a real PC. See [[YouTube playback]].

## Rust candidates (proposed 2026-12-19, not approved)

- Covers: `music_cover` sends the full embedded picture every time; make small thumbnails in Rust and keep them in a disk cache.
- Status: `music.ts` asks `music_status` every 250 ms; Rust could send an event only when something changes.
- Search over the local library done in Rust as you type.
- Lyrics: parse and time them in Rust, send the current line as an event.
- Disk cache for chart, feed and search answers, so pages open instantly and refresh behind.
- Not proposed: drawing the interface itself in Rust (drops the WebView, a full rewrite).

## Later

- Google sign-in.
- Updater and crash reporting.
- An "Open in YouTube Music" popup (needs `tauri-plugin-opener`, not approved).
- A lighter moving background.
