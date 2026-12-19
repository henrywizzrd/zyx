# Build and release

| Action | What happens |
|---|---|
| Any push to `lab` | `.github/workflows/lab.yml` publishes the JS as a Lab update on ZYX's own update server (Edge Function `lab-updates`, Storage bucket `lab-updates`). Installed Lab apps take it on next launch (~2–3 min). **This reaches real closed-beta users.** |
| Commit with `[build]` on `lab` | `build-test-apps.yml` builds a new Lab APK + IPA (needed after native changes). **The Lab update is skipped for that commit** (`lab.yml` runs only without `[build]`), so installed Lab apps get nothing from it. When the installed apps must get the change too, follow it with an `[update]` commit without `[build]` (an empty commit is enough). |
| `[update]` | On `lab`, commit messages start with `[update]` by convention. On any other branch `[update]` spends Expo EAS OTA quota — never use it there. |

Before a Lab commit: `npx tsc --noEmit`, `npx expo export --platform ios --output-dir /tmp/zexp`, and `ls .env* out.png` (empty).

Never use `[hotfix]`, `[release]` or `[stable]` without the owner's explicit permission. Stable release steps are in `stable-notes`.

## How each ZYX app gets new code (19/12, owner's rule)

| App | Branch | How users get a change |
|---|---|---|
| ZYX Lab | `lab` | In the app, any time: every push without `[build]` publishes a Lab update; the app takes it on its next launch. A new Lab build is only needed for native changes. |
| ZYX iOS (native) | `ios-native` | Download and install over the old app: IPA from the `ios-native-latest` pre-release. No in-app update. |
| ZYX stable | `main` (fixes on `v1.4.1`) | Only by installing a new build over the old one (next: v1.4.1). No OTA for stable. |
