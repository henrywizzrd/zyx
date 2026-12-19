# Stack

- Expo SDK app, React Native, TypeScript; version 1.4.0, bundle id `com.henrywizzrd.zyx` (the Lab variant gets its own id at build time, see `scripts/ci/lab-variant.js`).
- Playback: `youtubei.js` (YouTube Music) with `expo-audio` and `react-native-audio-api`; a ready-made YouTube player analysis is downloaded from the `player-cache` branch (built hourly by `.github/workflows/player-cache.yml`) instead of being parsed on the phone.
- Drawing: `@shopify/react-native-skia` (glass, Alex, effects), `react-native-reanimated` + `react-native-worklets`, `react-native-gesture-handler`.
- Storage: `expo-sqlite`, `AsyncStorage`, `expo-file-system`.
- Server: Supabase (`src/backend/supabase.ts`); SQL migrations `supabase/001`–`025`; Edge Functions `lab-updates` (Lab's own update server), `reset-password`, `trending-sync`.
- Errors: Sentry (`src/sentry.ts`).
- Full dependency list: `package.json` on `lab`.
