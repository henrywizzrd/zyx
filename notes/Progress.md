# Progress

## Where it stands (2026-12-19)

- `main` at `82a7f4c` = **v1.4.0**, released 2026-12-12 as a new build on GitHub Releases (APK, 32-bit APK, unsigned IPA).
- Branch `v1.4.1` at `994f497`: 4 commits on top of v1.4.0, not released:
  1. a new song no longer starts at the previous song's position, plus Lab's fixes for refused streams;
  2. Android asks for the notification permission with the first song (Android 13+);
  3. songs played from an album page carry the album's artist;
  4. a stream link whose check timed out on a slow network is played instead of dropped; the log records YTMUSIC's own reason.
- Users (mostly Android) reported playback problems on Discord and TikTok after v1.4.0; the owner checks TikTok for more reports before releasing.
- Lab (`lab`) is 43 commits ahead of `main`; see `lab-notes`.

## Next, in order

1. Owner decides the v1.4.1 release date and what goes in.
2. Release v1.4.1 as a new build (not OTA), with the owner's go-ahead.

## Log

### 2026-12-19
- graphify SQL reader installed (owner approved); graph rebuilt with the Supabase migrations.
- Notes branch created: code map and graph from `main@82a7f4c`; v1.4.1 state recorded.
