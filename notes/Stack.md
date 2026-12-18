# Stack

Goals set at the start: light on the machine, well optimised, Rust wherever it fits.

| Part | Choice |
|---|---|
| Shell | Tauri 2 (`@tauri-apps/cli` 2.13.1, `@tauri-apps/api` 2.13.0), WebView2 |
| UI | React 19.3.1, Vite 8.4.4, TypeScript 7.1.2 |
| Window | frameless, 1440×900, minimum 1100×720, black background |
| Network | `reqwest` 0.13 in Rust; the UI never calls the backend directly |
| Audio | `rodio` 0.23 with symphonia, played from a dedicated thread |
| Tags | `lofty` 0.26 |
| YouTube | `youtubei.js` 18.3.0 in the WebView, its requests routed through Rust |
| Installer | NSIS, current user |

Release profile: `opt-level = "s"`, LTO, strip. The portable exe is about 3 MB and the installer about 1 MB.

Backend: the same Supabase project as the phone apps. Every call goes through `account.rs` (`login_email`, password grant, token refresh, a generic `rpc` command). The session is kept in `session.json` in AppData; the password is never stored.

Not added: Google sign-in, an updater, crash reporting. See [[Open items]].
