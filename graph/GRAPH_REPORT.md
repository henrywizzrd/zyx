# Graph Report - desktop  (2026-12-19)

## Corpus Check
- 24 files · ~12,147 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 4 file(s) not represented in the graph (top: .ttf 2, (none) 1, .ico 1)

## Summary
- 308 nodes · 572 edges · 14 communities (11 shown, 3 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 4 edges (avg confidence: 0.9)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- App.tsx
- lib.rs
- youtube.rs
- Audio
- package.json
- youtube.ts
- tauri.conf.json
- compilerOptions
- glass.tsx
- ZYX PC
- default.json
- zyx-pc

## God Nodes (most connected - your core abstractions)
1. `Audio` - 34 edges
2. `App()` - 32 edges
3. `Store` - 19 edges
4. `YouTube` - 19 edges
5. `compilerOptions` - 12 edges
6. `log()` - 10 edges
7. `Shared` - 9 edges
8. `playYouTube()` - 9 edges
9. `react` - 8 edges
10. `useMusic()` - 8 edges

## Surprising Connections (you probably didn't know these)
- `Suggested shape on PC` --references--> `useMusic()`  [INFERRED]
  docs/task-youtube-playback.md → src/music.ts
- `What already works on phones (reuse it, don't reinvent it)` --references--> `getSession()`  [INFERRED]
  docs/task-youtube-playback.md → src/youtube.ts
- `music_cover()` --references--> `Audio`  [EXTRACTED]
  src-tauri/src/lib.rs → src-tauri/src/audio.rs
- `music_library()` --references--> `Audio`  [EXTRACTED]
  src-tauri/src/lib.rs → src-tauri/src/audio.rs
- `music_play()` --references--> `Audio`  [EXTRACTED]
  src-tauri/src/lib.rs → src-tauri/src/audio.rs

## Import Cycles
- None detected.

## Communities (14 total, 3 thin omitted)

### Community 0 - "App.tsx"
Cohesion: 0.06
Nodes (57): react, @tauri-apps/api, Account, ChartSong, countryName(), inTauri, NewTab, Post (+49 more)

### Community 1 - "lib.rs"
Cohesion: 0.08
Nodes (25): Account, account_of(), BASE, KEY, now(), Session, Store, Token (+17 more)

### Community 2 - "youtube.rs"
Cohesion: 0.10
Nodes (13): yt_fetch(), allowed(), CHUNK, FetchAnswer, FetchRequest, hide_picture(), MAX_BYTES, note_to() (+5 more)

### Community 3 - "Audio"
Cohesion: 0.11
Nodes (8): Audio, EXTENSIONS, Library, open_player(), read_track(), Status, Track, walk()

### Community 4 - "package.json"
Cohesion: 0.08
Nodes (30): dependencies, react@19.3.1, react-dom@19.3.1, @tauri-apps/api@2.13.0, @tauri-apps/plugin-dialog@^2.9.0, youtubei.js@^18.3.0, devDependencies, @tauri-apps/cli@2.13.1 (+22 more)

### Community 5 - "youtube.ts"
Cohesion: 0.13
Nodes (22): Done when, Goal, Rules, Suggested shape on PC, Task: YouTube playback in ZYX PC, What already works on phones (reuse it, don't reinvent it), log(), pullRust() (+14 more)

### Community 6 - "tauri.conf.json"
Cohesion: 0.10
Nodes (20): app, security, windows, build, beforeBuildCommand, beforeDevCommand, devUrl, frontendDist (+12 more)

### Community 7 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, isolatedModules, jsx, lib, module, moduleResolution, noUnusedLocals, noUnusedParameters (+5 more)

### Community 8 - "glass.tsx"
Cohesion: 0.33
Nodes (5): displacementMap(), Fill, GlassMode, mapCache, Panel()

### Community 9 - "ZYX PC"
Cohesion: 0.40
Nodes (4): Build, Milestone 0: glass test, Run locally (needs Rust and the Visual Studio C++ build tools), ZYX PC

### Community 10 - "default.json"
Cohesion: 0.40
Nodes (4): identifier, permissions, $schema, windows

## Knowledge Gaps
- **1 isolated node(s):** `zyx-pc`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 103 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **3 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Audio` connect `Audio` to `lib.rs`, `youtube.rs`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **What connects `zyx-pc` to the rest of the system?**
  _1 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.060455486542443065 - nodes in this community are weakly interconnected._
- **Why does `@tauri-apps/api` connect `App.tsx` to `package.json`, `youtube.ts`?**
  _High betweenness centrality (0.026) - this node is a cross-community bridge._
- **Should `lib.rs` be split into smaller, more focused modules?**
  _Cohesion score 0.0783744557329463 - nodes in this community are weakly interconnected._
- **Why does `react` connect `App.tsx` to `package.json`, `glass.tsx`?**
  _High betweenness centrality (0.025) - this node is a cross-community bridge._
- **Should `youtube.rs` be split into smaller, more focused modules?**
  _Cohesion score 0.10099573257467995 - nodes in this community are weakly interconnected._