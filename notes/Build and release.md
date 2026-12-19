# Build and release

| Action | What happens |
|---|---|
| Any push to `lab` | `.github/workflows/lab.yml` publishes the JS as a Lab update on ZYX's own update server (Edge Function `lab-updates`, Storage bucket `lab-updates`). Installed Lab apps take it on next launch (~2–3 min). **This reaches real closed-beta users.** |
| Commit with `[build]` on `lab` | `build-test-apps.yml` builds a new Lab APK + IPA (needed after native changes). |
| `[update]` | On `lab`, commit messages start with `[update]` by convention. On any other branch `[update]` spends Expo EAS OTA quota — never use it there. |

Before a Lab commit: `npx tsc --noEmit`, `npx expo export --platform ios --output-dir /tmp/zexp`, and `ls .env* out.png` (empty).

Never use `[hotfix]`, `[release]` or `[stable]` without the owner's explicit permission. Stable release steps are in `stable-notes`.
