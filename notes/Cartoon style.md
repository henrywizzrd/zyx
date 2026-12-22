# Cartoon style (also the Christmas theme)

Status on 2026-12-23: **in ZYX Lab** since `2d1f06e9` (2026-12-22). Code: `src/components/kit/ToonSnow.tsx`, `ToonBlock.tsx`, `ToonTile.tsx`, `src/theme/toonCover.ts`, `src/screens/FireplacePlayer.tsx`. Where this note and the app differ, the app is newer: Aurora and Ice chunks were left out, Santa is on hold, and the full two-row Apple dock has snow on the mini player only. The mock is one self-contained page, `mock/cartoon/cartoon-bg.html` on this branch (open it in a browser; Nunito is embedded). Everything below was approved by the owner unless marked open.

The owner's taste, learned the hard way in this work: he rejects decoration that is "just stuck on". Every detail needs a clear purpose, details must not overlap, and he judges by looking, so render before showing. He rejected: a garland round the screen edge, edge strings (lights, pine, tinsel), pine trees at the sides, pine boughs on top, flat colour alone ("still empty"), tone-on-tone patterns, hanging ornaments, a snowman, gift ribbons, corner snow, twinkling stars, snow that builds up slowly, and snow that falls off a card when tapped.

## What is decided

| Part | Decision |
| --- | --- |
| Style | A new long-term style, Cartoon, drawn flat like Duolingo's; it is also the Christmas theme. Plan: a third skin id in `src/theme/skin.ts` next to `dot` and `material`. |
| Font | Nunito (OFL). Duolingo's own fonts are proprietary and must not be used. In the app as `ZyxToon`. |
| Block | Flat face plus a thick lower edge in a darker shade of the same colour; pressing sinks the block onto its edge. |
| Playlist card colour | Taken from the playlist's cover image (main colour, then saturation .74 and lightness .62). In the app `useCoverTint()` already gives an accent. |
| Snow on cards | Always full (depth 1.2). A separate layer from the card. Tapping a card does **not** shake it off. |
| Dock | Snow on the fixed ZYX dock and on both forms of the Apple dock (full bar, collapsed round button) and during the open / close change. |
| Dark mode blocks | Mini player, dock and search button become a block in the background's own dark tone; the snow on them stays white. Covers keep their colours. |
| Backgrounds | Five, picked by the user: Plain (six colour bands; a tap gives the light version in light mode and the dark version in dark mode), Aurora, Ice chunks, Lake ice, Night snow. Each drawn background has a light and a dark version. |
| Approved backgrounds | Night snow and Lake ice (2026-12-21). Aurora and Ice chunks were redrawn and still wait for his verdict. |
| Falling snow | Six kinds of flake, five ways of falling, wind; amount, speed and wind follow the song's tempo. |
| Santa | Now and then Santa in a sleigh behind two reindeer crosses the screen. Open: sleigh or riding the reindeer, over the cards or behind them, how often. |

## How the snow on a card is drawn

The idea: **the card never changes; the snow is its own layer laid over the card's top edge, and it is one closed path generated from the card's width.** That is what makes it hug the rounded corners instead of looking like a band glued on.

Geometry, in the snow layer's own units (1 unit = 1 px of the card):

- The layer is 8 wider than the card (4 over each side), starts 12 above the card's top and is 62 tall. It does not take taps.
- The path goes clockwise. Top edge: starts on the left side, rises round the card's corner, then runs right in soft bumps (each 28 to 62 wide, 2 to 6 high) at height `top = 11 − 5k`.
- Sides: at each end the snow hangs down the card's side to a rounded tip, `20 + (9…16)·k` down, a different length left and right.
- Underside: runs back left at height `low = 14 + 5k` in shallow scallops (20 to 48 wide, 1.5 to 4 deep); about 28% of them are drips (5 to 9 deep).
- `k` is the depth: 0 none, 1 a full cap, 1.2 is what the owner approved. Keep it fixed.
- Every card gets its own seed for the random numbers, so no two caps are alike but a card's cap never changes between draws.
- The same path is drawn three times: a soft shadow (`rgba(40,60,90,.14)`, 3.5 lower), a pale blue underside (`#cfe6f7`, 2 lower), then white on top. That gives the cap its thickness without gradients.
- The cap must clear the card's text: with the numbers above it covers about 14 px of the card's top.

For a pill or a circle (the Apple dock, the round search button, the mini player in that dock) the path is different: the top follows the round ends as arcs (radius = half the height + 4), the bumps run between the two arc centres, and the underside is cut by the inner arc. It is rebuilt from the piece's current width and height every time the size changes, which is how the snow stays on while the dock opens and closes.

Reference code is in the mock: `snowPath(w, k)`, `pillSnow(w, r, seed)`, `addSnow`, `lay`, `redraw`.

### Building it in the app (not started)

- Skia is already in the app (`@shopify/react-native-skia` 2.14.0; `SkPath` is immutable, build with `Skia.PathBuilder.Make()`). A cap is one `Path` drawn three times with an offset; build the path once per (width, seed) and memoise it.
- Put the snow in a sibling view above the card, not inside the card's clipped view (`overflow: hidden` would cut it). The layer needs the card's measured width (`onLayout`).
- The app's Apple dock changes form by cross-fading two layers, not by animating its width (`src/components/AppleDock.tsx`), so the app needs two static caps cross-faded with the layers, not a per-frame rebuild as in the mock.
- No library is approved for snow. `react-native-snowfall` and others were only looked at.

## Backgrounds

All drawn in SVG with a seeded random number generator, so a background is the same on every draw. In the app they should be static pictures (drawn once, cached), never redrawn per frame.

- **Night snow** (approved): deep navy, two soft hazes, a vignette, blurred light dots, small flakes on a loose grid (most of them tilted on a random axis, so they look seen from the side), six large detailed flakes all tilted, dots and sparkles. A small flake that would sit under a large one is not drawn.
- **Lake ice** (approved): the sheet has broken into angular plates (Voronoi cells of 15 seeded points), each plate a slightly different blue and darker toward its middle, with one pale triangle as a light facet. Every plate edge is a **surface crack**: a thin bright line, nothing sunk. An **open crack** runs down the screen along plate edges, and a branch leaves it and ends inside the screen; these are grooves with straight angular sides and changing width: the wall on the sun's side (upper right) is the darkest, the wall across from it is lit in flat facets, the broken rim is bright. Three small cracks drawn where the owner marked them thin out to a point. Ice cracks are straight and kinked, never curved.
- **Aurora** and **Ice chunks**: redrawn, verdict open.

## Falling snow and Santa

- Flakes: plain six arms, fern arms, arrow tips, a hexagon plate with spokes, a soft round clump, a four-point ice sparkle. Small ones are far (slower, fainter), large ones near.
- Ways of falling: slow spin, sway side to side, rock in place, flip like a leaf, small swirl. Each flake also drifts with its own wind offset.
- Tempo: slow song = fewer flakes, 22 s to cross, no wind; medium = 15 s, light wind; fast = 8 s, strong wind.
- Santa: a sleigh with a sack, two reindeer with running legs, a sparkle trail; crosses in 7.5 s on a rising diagonal, the next time the other way; drawn over everything and takes no taps. In the mock every 40 s; in the app every few minutes.
- Respect Reduce Motion: no falling, no Santa.

## Open

- Verdict on Aurora and Ice chunks.
- Santa: sleigh or on the reindeer's back; over or behind the cards; how often.
- Keep the tempo-driven snowfall or not (he has not said).
- Real dock tabs in the mock are placeholders.
- Then: mock Home fully, mock the block kit (buttons, rows, sheets), build the Cartoon skin on Lab, the remaining screens, snow as a seasonal layer with a switch. Christmas is 25/12.

## Prompt for the next model

> You are continuing the ZYX "Cartoon" style (also the Christmas theme). Read `notes/Cartoon style.md`, `notes/Rules.md` and `notes/Progress.md` on branch `lab-notes` first, and open `mock/cartoon/cartoon-bg.html` in a browser.
>
> How snow lies on a block: the block is never changed. The snow is a separate layer over the block's top edge, 8 px wider than the block and starting 12 px above it. It is one closed path generated from the block's width: soft bumps along the top, a rounded tip hanging down each side of the block, shallow scallops with a few drips along the underside. The path is drawn three times (soft shadow 3.5 px lower, pale blue `#cfe6f7` 2 px lower, white on top). Depth is fixed at 1.2; each block has its own random seed so its cap is stable. For a pill or circle the top follows the round ends as arcs and the path is rebuilt when the size changes. Reference: `snowPath`, `pillSnow`, `addSnow`, `redraw` in the mock.
>
> When you draw anything new for this style: flat shapes, a thick lower edge in a darker shade for blocks, no gradients on blocks, no glow. Every detail must have a purpose and details must not overlap. Draw ZYX's own art; do not copy Duolingo, Mochy, Listwell or a stock picture. Render every change and look at it before sending it to the owner, in light and in dark mode. Work on one thing at a time and wait for his verdict.
>
> Nothing is in the app yet. Do not install a library, push to `lab` or start a build without the owner saying so.
