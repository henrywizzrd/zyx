# Build and release

- Workflow `.github/workflows/ios-native.yml` on runner `macos-26-intel` (arm64 runners failed to start). It runs for a push to `ios-native` whose message contains `[build]`, or by hand.
- Usual way: push, wait ~25 s, then
  `gh api -X POST repos/henrywizzrd/zyx/actions/workflows/ios-native.yml/dispatches -f ref=ios-native`.
- Output: unsigned IPA on the pre-release `ios-native-latest` (replaced each build): `ZYX-iOS-native-unsigned.ipa`. The owner sideloads it (ESign / SideStore).
- Commit messages on this branch carry no `[update]` (it would spend Expo quota).
- Push and build only when the owner says "build"; batch several changes into one build.

## How each ZYX app gets new code (19/12, owner's rule)

| App | How users get a change |
|---|---|
| ZYX iOS (native) | No in-app update: the owner downloads the new IPA from `ios-native-latest` and installs it over the old app. Every change needs a build. |
| ZYX Lab | In the app: every push to `lab` without `[build]` publishes a Lab update. A `[build]` commit skips it. See `lab-notes`. |
| ZYX stable | Only by installing a new build over the old one (next: v1.4.1). See `stable-notes`. |
