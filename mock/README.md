# Mock generators

Python scripts that write the PC boards of the design canvas ("ZYX Offline music mock", page "PC (Windows)"). Each one writes `project/<Board>.dc.html` and adds the board to `project/canvas.json`, so run them from a folder that has a `project/` directory holding the canvas files.

| Script | Boards |
|---|---|
| `gen36.py` | `PcMinimal` — 1 · Home (flat) |
| `gen38.py` | `PcPlayer` — 2 · Player: lyrics (flat) |
| `gen39.py` | `PcPlayerQueue` — 3 · Player: queue (flat) |
| `gen40.py` | `PcPlayerGlass` — 2b · Player in glass |
| `gen41.py` | `PcDotHome`, `PcDotLibrary`, `PcDotPlayer` — the Dot set |
| `gen42.py` | `PcDotQueue` — D4 · Player, queue (Dot) |
| `gen43.py` | first Feed draft (kept: `gen44.py` builds on it) |
| `gen44.py` | `PcDotFeed`, `PcDotFeedComments` (D5, D6, richer cards), `PcDotNew` (D7), `PcDotSearch` (D8), `PcDotSearchResults` (D9) |
| `gen45.py` | `PcDotPlaylist`, `PcDotArtist`, `PcDotUser`, `PcDotShare`, `PcDotPopups`, `PcDotSettings` — E1 to E6 |
| `gen46.py` | F1 to F12: sign in, questions, first run, import, edit profile, follows, Settings › Account / Music folders / Windows, Search YouTube tab, New albums, Your playlists |

Shared pieces: `gen.py` (page shell, icons), `gen32.py` (PC helpers: sizes, covers, avatars), `smoke.py` (the ZYX smoke shader ported to numpy). Later scripts load earlier ones by file name, so keep them side by side.

`render_check.py <Board>` renders a board to a 1440×900 PNG with Playwright; set `FONTS_DIR` in it to the folder holding the fonts and create `out/` first. Needs `numpy`, `pillow`, `opencv-python`, `playwright`, and the two `ZyxDot` font files from the app.

Before writing to the canvas, read its current `canvas.json` first: boards get moved by hand.
