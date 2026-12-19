# Design

Direction: the minimal layout below, drawn in the **Dot** look. Dark first. One screen at a time, mock first. Earlier bento layouts with notches (A and B) were dropped.

## Dot (decided 2026-12-19)

Dot is the app's default look, the same as on phones.

- Black and white with a red dot. All text in the pixel font (`ZyxDot`).
- Real depth: panels and round buttons are raised; switches, time and volume tracks, search fields and the trays that hold covers are recessed.
- The chosen item on the rail looks pressed in. No red dot on the rail or dock tabs.
- The red dot marks the song that is playing and a mode button that is on.
- A button that is on is not inverted; the main action (Play) is the one white button.
- Song covers keep their colours. Avatars and artist pictures are grey in the mocks (to confirm).
- Light version not drawn yet.

## Frame, on every page

- **Rail** on the left, narrow: logo, then Home, Feed, New, Search, Live; Settings and the avatar at the bottom.
- **Dock** at the bottom in five separate pieces: song (cover, title, artist) · shuffle, previous, play, next, repeat · time bar · volume · listening mode, lyrics, queue.

## Home

- Largest block: **Trending** in the user's country, with Songs / Albums pills, the #1 title, Play, page dots.
- Top right: **Top playlists**, four rows and See all.
- Bottom row: **Your music** (2×3 tiles: Liked Songs, lists, All songs; Open library) · **Your artists** (3×2 avatars) · **Recently played** (four rows).

## Player

Opened from the dock. The rail and dock stay.

- Left: a square cover with rounded corners, title and artist centred under it.
- Right: lyrics, the current line large and white, the others dimmed.
- Background: the ZYX smoke, the same shader as the vinyl theme on phones, with clear smoke lines.
- The queue button swaps the right side for **Up next**. A song without lyrics shows the queue.

## Library (mocked in Dot, 2026-12-19)

Opened from the avatar at the bottom of the rail (to confirm). The rail keeps its five items.

- Left column, the profile: cover image, avatar, name and tag, last played, hours this month, followers and following, Profile / Playlists switch, the event card, this week's numbers (an addition, to confirm), Edit profile.
- Right side: search field with three buttons (import, A–Z, view), Continue, Your music (six tiles, the sixth is "12 more"), Recently added with an Import tile, Most played.
- Content follows the phone Library mock that was chosen (A v2).

## Feed (mocked in Dot, 2026-12-19)

- Three columns. Left: Following, people with a green dot when online (opened ZYX in the last 5 minutes). Centre: one column of posts under a Following / Everyone switch and a Share button. Right: Listening now (with "Show mine") and the Share my week card.
- Share cards as on phones: song card or lyrics card. The song card was too empty, so it now carries a dot-matrix waveform of the song with how far it was played, times, Play and Queue buttons, and a line such as "Played 14 times this week"; the lyrics card shows the shared line bright between dimmer lines, with the cover large and tilted on the right. Both have a faint dot pattern.
- Counts: like / comment / repost with counts in the card's notch, the ZYX mark bottom-right.
- Comments open in the right column, replacing Listening now; the post being discussed is outlined.

## New (mocked in Dot, D7, 2026-12-19)

- Data from Apple Music (RSS charts, iTunes Search). Songs play inside the app by finding the same song on YouTube (see [[Open items]]).
- Top bar: country picker, Songs / Albums, the chart's source and age, the event button when there is one.
- Left: Top 50 as a table (rank, change: up, down, same or NEW with the red dot, cover, title and artist, album, time), Play all and shuffle.
- Right: #1 with "Plays from YouTube Music" and a "Wrong song?" link, Rising fast, New today.

## Search (mocked in Dot, D8 and D9, 2026-12-19)

- Sources: YouTube and YouTube Music only. Searching your own files stays in Library.
- Ctrl+K from anywhere. Before typing: recent searches in a recessed tray (Delete all; "Nothing here" when empty), trending searches (numbered, two columns), your artists, moods and genres on the right; a YouTube Music / YouTube switch next to the field. While typing: Top result (cover left, text right, never overlapping), Songs, Artists, Albums, Playlists.

## Screens reached from the main pages (mocked in Dot, row E, 2026-12-19)

- **Playlist (E1):** left column with the cover (four-cover grid for a playlist), name, owner, count and length, a short description, Play, shuffle, A–Z, add. Right: search in the playlist, sort chip, the songs as a table (title, album, added, time). Albums use the same layout.
- **Artist (E2):** the content sheet lies over the artist photo with rounded top corners, as on phones. Play, shuffle, Following; Popular, Albums and singles, Fans also like. Data from YouTube Music. Mocks show a grey placeholder, never a real photo.
- **Another user's profile (E3):** opened from Feed. Profile column like Library's with Following and share, what they are playing now, their top songs this month; right: Posts / Playlists, public playlists, recent posts.
- **Share to Feed (E4):** popup over Feed. Song card / Lyrics card / My week, live preview of the card, the song (playing now, can be changed), a caption, who can see it, Post.
- **Popups (E5):** Listening now (cover the person set, who is listening, Play in ZYX, YouTube Music, Apple Music); the song menu on every row (play next, add to queue, add to playlist, go to artist, go to album, share to Feed, remove); Wrong song? from New (pick the right YouTube Music match or search yourself).
- **Settings (E6):** sections on the left (Account, Appearance, Playback, Music folders, Notifications, Windows, Language, Log, About). Appearance: theme tiles Dot (default), Material, Pop, Glass (later); Dot light/dark; text size. Playback: output device, crossfade, same loudness for every song.
- Row F (2026-12-19):
  - **Sign in (F1):** brand panel (ZYX sticker, YOUR MUSIC / YOUR WAY) and an email + password form, Forgot password, Create an account. No Google sign-in yet.
  - **First-run questions (F2):** the phone flow (language, country, age group, occupation; first two required) with a four-step bar; each choice in its own recessed well, the picked one raised inside it.
  - **First run (F3):** no folder yet: Choose music folder or Search YouTube Music, supported formats, Trending to listen to meanwhile; the dock says Nothing playing.
  - **Import (F4):** tabs From this PC / Playlist link. A Spotify, YouTube Music or SoundCloud link is matched on YouTube Music; only the exact version counts, covers and remixes ask for a pick.
  - **Edit profile (F5), Followers and following (F6):** popups over Library.
  - **Settings › Account (F7), Music folders (F8), Windows (F9).** Windows: start with Windows, close keeps playing in the tray, media keys, taskbar controls, song notice, hardware acceleration.
  - **Search › YouTube (F10):** videos grid; plays sound only.
  - **New › Albums (F11):** ranked album grid with change markers.
  - **Your playlists (F12):** See all from Library, Liked Songs first. Liked Songs itself uses the playlist layout with the heart cover.
- Still not drawn: Live (put off by the owner), Notifications and Language settings, Log, About, Forgot password steps.

## Mocks

On the design canvas, page "PC (Windows)".

- Dot set, current: D1 · Home, D2 · Library, D3 · Player, D4 · Player: queue, D5 · Feed, D6 · Feed with comments, D7 · New, D8 · Search, D9 · Search results; E1 to E6 and F1 to F12 as above.
- Earlier flat set, kept for comparison: 1 · Home, 2 · Player: lyrics, 3 · Player: queue.
- 2b · Player in glass, see [[Glass]].

## Not designed yet

Live, Settings. See [[Open items]].
