# Build and release

Stable is cut from `lab`; `main` is never edited by hand.

| Tag in the commit message (on `main`) | What happens |
|---|---|
| `[release]` | Builds APK + IPA on the "production" channel, creates the GitHub Release "ZYX v<version>" (Latest), pushes the JS to production. |
| `[hotfix]` | Only pushes JS to the production channel (no build); the restart prompt appears. |
| `[stable]` | Pushes JS to production. |
| `[update]` | On any branch but `lab`: an Expo EAS OTA update that spends quota (free plan reaches ~1,000 users a month). |

**None of these may be used without the owner's explicit permission.** Since 2026-12-04 updates for stable users ship as new builds on GitHub Releases rather than OTA.

v1.4.1 work stays on branch `v1.4.1` with no trigger tags. `main` stays untouched until the owner releases. In `/tmp/z141`-style checkouts, `node_modules` may be a symlink: never `git add` it.

Before any app commit: `npx tsc --noEmit`, `npx expo export --platform ios --output-dir /tmp/zexp`, `ls .env* out.png` (empty).
