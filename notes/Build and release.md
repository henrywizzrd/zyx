# Build and release

- Workflow `.github/workflows/ios-native.yml` on runner `macos-26-intel` (arm64 runners failed to start). It runs for a push to `ios-native` whose message contains `[build]`, or by hand.
- Usual way: push, wait ~25 s, then
  `gh api -X POST repos/henrywizzrd/zyx/actions/workflows/ios-native.yml/dispatches -f ref=ios-native`.
- Output: unsigned IPA on the pre-release `ios-native-latest` (replaced each build): `ZYX-iOS-native-unsigned.ipa`. The owner sideloads it (ESign / SideStore).
- Commit messages on this branch carry no `[update]` (it would spend Expo quota).
- Push and build only when the owner says "build"; batch several changes into one build.
