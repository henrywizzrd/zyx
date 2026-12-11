# ZYX toolkit

This branch holds no app code. It keeps the design, animation and React Native skills Tyson asked to install, so any
project (ZYX, RYX, MYX...) can take the ones it needs. Claude Code picks up skills from `.claude/skills/` automatically.

## Take skills into a project

```bash
git fetch origin toolkit
# one skill
git checkout origin/toolkit -- .claude/skills/animate-expo
# several
git checkout origin/toolkit -- .claude/skills/ui-ux-pro-max .claude/skills/gestures .claude/skills/mobile-native
# everything (skills + Spec Kit)
git checkout origin/toolkit -- .claude .specify
```

Then commit them in that project. Exclude `.claude/**` from `tsc` and ESLint so the skill scripts are not type-checked.

## What is here

| Use it for | Skills | Source |
| --- | --- | --- |
| Design direction, palettes, fonts, UX rules (searchable data, Python 3) | `ui-ux-pro-max` — `python3 .claude/skills/ui-ux-pro-max/scripts/search.py "<query>" --domain style\|color\|typography\|ux` or `--design-system` | [nextlevelbuilder/ui-ux-pro-max-skill](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill) (MIT) |
| Brand, tokens, banners, slides, styling | `design`, `design-system`, `brand`, `banner-design`, `slides`, `ui-styling` | same repo as above |
| Animation in Expo / React Native | `animate-expo` (use this, not `animate`), `gestures`, `choreograph`, `mobile-native` | [emilkowalski/skills](https://github.com/emilkowalski/skills) (MIT) |
| Animation review and clean-up | `improve-animations`, `review-animations`, `find-animation-opportunities`, `remove-animations`, `animation-performance`, `animation-vocabulary` | same |
| Design taste and polish | `apple-design`, `emil-design-eng`, `learn-taste`, `break-ui`, `pick-ui-library`, `prototype`, `ask-sonner`, `writing-user-docs` | same |
| Animation on the web (not for React Native apps) | `animate` | same |
| Reanimated 4 / Skia animation rules and performance (feature flags, 120 fps, layout vs transform) | `swm-animations` | [software-mansion-labs/skills](https://github.com/software-mansion-labs/skills) (MIT), `references/animations` at commit of 2026-11-24 |
| React Native work | `react-native-best-practices`, `react-navigation`, `upgrading-react-native`, `github-actions`, `create-react-native-library`, `assess-react-native-migration`, `react-native-brownfield-migration`, `react-native-tv-best-practices` | [callstackincubator/agent-skills](https://github.com/callstackincubator/agent-skills) (licence not re-checked; see the repo) |
| Swift | `write-swift` | emilkowalski/skills |
| Spec → plan → tasks → implement | `speckit-*` + `.specify/` (templates, scripts; `memory/constitution.md` holds ZYX's own rules — rewrite it for another project) | [github/spec-kit](https://github.com/github/spec-kit) (MIT), `specify` 1.4.3 |
| New ZYX colour theme with an animated scene | `zyx-theme-design` | written for ZYX |

Copied on 07/12/2026 from the copies already in the RYX and ZYX repos (cloned from the sources above on 22/11/2026).
To update: clone the source repo again and copy the matching folders over these.

## Design references Tyson saved (links only)

- Sakuga VFX gallery: https://sakuga-vfx.vercel.app/gallery/
- UX/UI prompts: https://lucianlabs.dev/uxui-prompt/
- Animal Island theme kit (Vue): https://github.com/guokaigdg/animal-island-vue

## Not here, and why

- Motion (motion.dev), shadcn/ui and Magic UI are libraries for React on the web; they do not run in a React Native app.
  For ZYX the same work is done with Reanimated 4 and Skia, which the app already has. The React Native port of
  shadcn/ui is React Native Reusables (needs NativeWind), not installed.
