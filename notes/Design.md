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
- Share cards as on phones: song card or lyrics card, like / comment / repost with counts in the card's notch, the ZYX mark bottom-right.
- Comments open in the right column, replacing Listening now; the post being discussed is outlined.

## New (agreed 2026-12-19, not drawn)

- Data from Apple Music (RSS charts, iTunes Search). Songs play inside the app by finding the same song on YouTube (see [[Open items]]).
- Proposed: country and Songs / Albums on top, the full top 50 as a table on the left, #1, Rising fast, New today and #1 around the world on the right.

## Search (agreed 2026-12-19, not drawn)

- Sources: YouTube and YouTube Music only. Searching your own files stays in Library.
- Ctrl+K from anywhere. Before typing: recent searches in a recessed tray (Delete all; "Nothing here" when empty), trending searches on the right. While typing: Top result (cover left, text right, never overlapping), Songs, Artists, Albums, Playlists.

## Mocks

On the design canvas, page "PC (Windows)".

- Dot set, current: D1 · Home, D2 · Library, D3 · Player, D4 · Player: queue, D5 · Feed, D6 · Feed with comments.
- Earlier flat set, kept for comparison: 1 · Home, 2 · Player: lyrics, 3 · Player: queue.
- 2b · Player in glass, see [[Glass]].

## Not designed yet

New, Search, Live, Settings. See [[Open items]].
