# Build and release

- The workflow is `.github/workflows/pc.yml` on the `pc` branch.
- It runs on a push to `pc` whose commit message contains `[build]`, or by manual dispatch.
- Runner `windows-latest`, Node 22, stable Rust, `npx tauri build --bundles nsis`. About 5 to 8 minutes.
- It replaces the pre-release `pc-latest` with two files:
  - `ZYX-PC-portable.exe` — runs without installing
  - `ZYX-PC-setup.exe` — installer

Before pushing a build: `npm run build` in `desktop/` (type check and bundle) and `cargo check` on the Rust code.

Commits on this notes branch never carry `[build]` or `[update]`.
