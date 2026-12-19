# Graph Report - desktop  (2026-12-19)

## Corpus Check
- 36 files · ~22,421 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 4 file(s) not represented in the graph (top: .ttf 2, (none) 1, .ico 1)

## Summary
- 404 nodes · 1005 edges · 22 communities (18 shown, 4 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 12 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- App.tsx
- youtube.ts
- feed.tsx
- package.json
- Store
- youtube.rs
- lib.rs
- tauri.conf.json
- audio.rs
- settings.tsx
- Audio
- compilerOptions
- YouTube
- shape.ts
- glass.tsx
- ZYX PC
- default.json
- yt_fetch
- smoke.tsx
- zyx-pc

## God Nodes (most connected - your core abstractions)
1. `Audio` - 34 edges
2. `App()` - 26 edges
3. `Icon()` - 23 edges
4. `Home()` - 23 edges
5. `Search()` - 23 edges
6. `RedDot()` - 22 edges
7. `Art()` - 22 edges
8. `Store` - 21 edges
9. `Library()` - 20 edges
10. `YouTube` - 19 edges

## Surprising Connections (you probably didn't know these)
- `Suggested shape on PC` --references--> `useMusic()`  [INFERRED]
  docs/task-youtube-playback.md → src/music.ts
- `What already works on phones (reuse it, don't reinvent it)` --references--> `getSession()`  [INFERRED]
  docs/task-youtube-playback.md → src/youtube.ts
- `playGroup()` --indirect_call--> `localItem()`  [INFERRED]
  src/pages/home.tsx → src/music.ts
- `account()` --references--> `Store`  [EXTRACTED]
  src-tauri/src/lib.rs → src-tauri/src/account.rs
- `phone_library()` --references--> `Store`  [EXTRACTED]
  src-tauri/src/lib.rs → src-tauri/src/account.rs

## Import Cycles
- None detected.

## Communities (22 total, 4 thin omitted)

### Community 0 - "App.tsx"
Cohesion: 0.12
Nodes (57): countryName(), region(), useAccount(), App(), Captions(), NAV, RailButton(), win() (+49 more)

### Community 1 - "youtube.ts"
Cohesion: 0.07
Nodes (44): Done when, Goal, Rules, Suggested shape on PC, Task: YouTube playback in ZYX PC, What already works on phones (reuse it, don't reinvent it), youtubei.js, log() (+36 more)

### Community 2 - "feed.tsx"
Cohesion: 0.10
Nodes (33): react, Account, ChartSong, inTauri, NewTab, Post, Profile, rpc() (+25 more)

### Community 3 - "package.json"
Cohesion: 0.07
Nodes (30): dependencies, react@19.3.1, react-dom@19.3.1, @tauri-apps/api@2.13.0, @tauri-apps/plugin-dialog@^2.9.0, youtubei.js@^18.3.0, devDependencies, @tauri-apps/cli@2.13.1 (+22 more)

### Community 4 - "Store"
Cohesion: 0.14
Nodes (9): Account, account_of(), BASE, KEY, now(), Session, Store, Token (+1 more)

### Community 5 - "youtube.rs"
Cohesion: 0.15
Nodes (8): CHUNK, hide_picture(), MAX_BYTES, note_to(), piece(), Shared, StreamReader, Way

### Community 6 - "lib.rs"
Cohesion: 0.18
Nodes (14): account(), music_cover(), music_library(), music_play(), music_scan(), music_seek(), music_status(), music_toggle() (+6 more)

### Community 7 - "tauri.conf.json"
Cohesion: 0.10
Nodes (20): app, security, windows, build, beforeBuildCommand, beforeDevCommand, devUrl, frontendDist (+12 more)

### Community 8 - "audio.rs"
Cohesion: 0.13
Nodes (6): EXTENSIONS, Library, read_track(), Status, Track, walk()

### Community 9 - "settings.tsx"
Cohesion: 0.14
Nodes (10): Ctx, logText(), useLog(), box(), NAV, Row(), Section, Settings() (+2 more)

### Community 11 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, isolatedModules, jsx, lib, module, moduleResolution, noUnusedLocals, noUnusedParameters (+5 more)

### Community 12 - "YouTube"
Cohesion: 0.24
Nodes (4): yt_log(), yt_play(), yt_play_kept(), YouTube

### Community 13 - "shape.ts"
Cohesion: 0.39
Nodes (6): lShape(), notchBottomLeft(), notchBottomRight(), Pt, rect(), roundedPath()

### Community 14 - "glass.tsx"
Cohesion: 0.33
Nodes (5): displacementMap(), Fill, GlassMode, mapCache, Panel()

### Community 15 - "ZYX PC"
Cohesion: 0.40
Nodes (4): Build, Milestone 0: glass test, Run locally (needs Rust and the Visual Studio C++ build tools), ZYX PC

### Community 16 - "default.json"
Cohesion: 0.40
Nodes (4): identifier, permissions, $schema, windows

### Community 17 - "yt_fetch"
Cohesion: 0.50
Nodes (4): yt_fetch(), allowed(), FetchAnswer, FetchRequest

### Community 18 - "smoke.tsx"
Cohesion: 0.50
Nodes (3): ACCENT, BASE, RGB

## Knowledge Gaps
- **1 isolated node(s):** `zyx-pc`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 123 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **4 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `react` connect `feed.tsx` to `App.tsx`, `youtube.ts`, `package.json`, `settings.tsx`, `glass.tsx`, `smoke.tsx`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **What connects `zyx-pc` to the rest of the system?**
  _1 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.11940298507462686 - nodes in this community are weakly interconnected._
- **Why does `Audio` connect `Audio` to `youtube.rs`, `lib.rs`, `audio.rs`, `YouTube`?**
  _High betweenness centrality (0.036) - this node is a cross-community bridge._
- **Should `youtube.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.07397959183673469 - nodes in this community are weakly interconnected._
- **Why does `Ctx` connect `settings.tsx` to `App.tsx`, `feed.tsx`?**
  _High betweenness centrality (0.019) - this node is a cross-community bridge._
- **Should `feed.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.09957325746799431 - nodes in this community are weakly interconnected._