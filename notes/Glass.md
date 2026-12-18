# Glass

## What was measured (test build, MSI laptop)

Glass there is CSS `backdrop-filter` plus an SVG displacement map per panel.

| Background | Liquid glass |
|---|---|
| Black or Glow (static) | about 236 fps |
| Moving | about 39 to 42 fps |

`backdrop-filter` has to capture and filter what is behind each panel every frame, so a moving background under large panels is the slow case.

## Direction for the player (mock 2b, 2026-12-19)

- The smoke fills the whole window; the rail, the five dock pieces and the close button are glass over it.
- Look taken from ColorOS 17 references: pill shapes, a thick refracting rim with a bright edge, round wells for buttons, white fill for the active button.
- Planned technique: draw the smoke and the glass in one shader. Where a panel is, the shader samples the smoke shifted toward the panel's centre near the rim, adds a light blur and the edge highlight. No `backdrop-filter`.
- The smoke is drawn small and scaled up, as on phones.

Not measured yet. The mock is a still image.

## Feedback so far

- Looks right overall.
- Rim: fine for now, to be tuned later.
- Inside the panels: wants more refraction.
- Cover and lyrics: stay directly on the smoke for now.
- More glass ideas to come from Tyson before the next round.

## Limit

Glass needs something moving or textured behind it. On a black page there is nothing to refract, so Home stays flat unless a faint smoke goes behind it. Undecided.
