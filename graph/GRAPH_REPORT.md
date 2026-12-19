# Graph Report - desktop  (2026-12-19)

## Corpus Check
- 36 files · ~20,901 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 4 file(s) not represented in the graph (top: .ttf 2, (none) 1, .ico 1)

## Summary
- 388 nodes · 955 edges · 16 communities (13 shown, 3 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 10 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Audio
- App.tsx
- music.ts
- audio.rs
- youtube.ts
- package.json
- tauri.conf.json
- settings.tsx
- compilerOptions
- shape.ts
- glass.tsx
- ZYX PC
- default.json
- zyx-pc

## God Nodes (most connected - your core abstractions)
1. `Audio` - 34 edges
2. `App()` - 25 edges
3. `Search()` - 23 edges
4. `Icon()` - 22 edges
5. `RedDot()` - 21 edges
6. `Home()` - 20 edges
7. `Art()` - 20 edges
8. `Store` - 19 edges
9. `YouTube` - 19 edges
10. `react` - 17 edges

## Surprising Connections (you probably didn't know these)
- `Suggested shape on PC` --references--> `useMusic()`  [INFERRED]
  docs/task-youtube-playback.md → src/music.ts
- `What already works on phones (reuse it, don't reinvent it)` --references--> `getSession()`  [INFERRED]
  docs/task-youtube-playback.md → src/youtube.ts
- `playGroup()` --indirect_call--> `localItem()`  [INFERRED]
  src/pages/home.tsx → src/music.ts
- `App()` --calls--> `useMusic()`  [EXTRACTED]
  src/App.tsx → src/music.ts
- `App()` --calls--> `Settings()`  [EXTRACTED]
  src/App.tsx → src/pages/settings.tsx

## Import Cycles
- None detected.

## Communities (16 total, 3 thin omitted)

### Community 0 - "Audio"
Cohesion: 0.06
Nodes (32): Store, Audio, open_player(), account(), music_cover(), music_library(), music_play(), music_scan() (+24 more)

### Community 1 - "App.tsx"
Cohesion: 0.12
Nodes (62): countryName(), region(), rpc(), timeAgo(), useAccount(), App(), Captions(), NAV (+54 more)

### Community 2 - "music.ts"
Cohesion: 0.06
Nodes (39): dependencies, react@19.3.1, react-dom@19.3.1, @tauri-apps/api@2.13.0, @tauri-apps/plugin-dialog@^2.9.0, react, react-dom, @tauri-apps/api (+31 more)

### Community 3 - "audio.rs"
Cohesion: 0.07
Nodes (14): Account, account_of(), BASE, KEY, now(), Session, Token, TokenUser (+6 more)

### Community 4 - "youtube.ts"
Cohesion: 0.10
Nodes (33): Done when, Goal, Rules, Suggested shape on PC, Task: YouTube playback in ZYX PC, What already works on phones (reuse it, don't reinvent it), youtubei.js@^18.3.0, youtubei.js (+25 more)

### Community 5 - "package.json"
Cohesion: 0.11
Nodes (21): devDependencies, @tauri-apps/cli@2.13.1, @types/react@19.3.4, @types/react-dom@19.3.0, typescript@7.1.2, vite@8.4.4, @vitejs/plugin-react@6.3.1, name (+13 more)

### Community 6 - "tauri.conf.json"
Cohesion: 0.10
Nodes (20): app, security, windows, build, beforeBuildCommand, beforeDevCommand, devUrl, frontendDist (+12 more)

### Community 7 - "settings.tsx"
Cohesion: 0.15
Nodes (10): Ctx, logText(), useLog(), box(), NAV, Row(), Section, Settings() (+2 more)

### Community 8 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, isolatedModules, jsx, lib, module, moduleResolution, noUnusedLocals, noUnusedParameters (+5 more)

### Community 9 - "shape.ts"
Cohesion: 0.39
Nodes (6): lShape(), notchBottomLeft(), notchBottomRight(), Pt, rect(), roundedPath()

### Community 10 - "glass.tsx"
Cohesion: 0.33
Nodes (5): displacementMap(), Fill, GlassMode, mapCache, Panel()

### Community 11 - "ZYX PC"
Cohesion: 0.40
Nodes (4): Build, Milestone 0: glass test, Run locally (needs Rust and the Visual Studio C++ build tools), ZYX PC

### Community 12 - "default.json"
Cohesion: 0.40
Nodes (4): identifier, permissions, $schema, windows

## Knowledge Gaps
- **1 isolated node(s):** `zyx-pc`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 118 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **3 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `react` connect `music.ts` to `App.tsx`, `package.json`, `settings.tsx`, `glass.tsx`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **What connects `zyx-pc` to the rest of the system?**
  _1 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Audio` be split into smaller, more focused modules?**
  _Cohesion score 0.05506329113924051 - nodes in this community are weakly interconnected._
- **Why does `Audio` connect `Audio` to `audio.rs`?**
  _High betweenness centrality (0.039) - this node is a cross-community bridge._
- **Should `App.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.11625323954091077 - nodes in this community are weakly interconnected._
- **Why does `useMusic()` connect `youtube.ts` to `App.tsx`, `music.ts`?**
  _High betweenness centrality (0.018) - this node is a cross-community bridge._
- **Should `music.ts` be split into smaller, more focused modules?**
  _Cohesion score 0.06290471785383904 - nodes in this community are weakly interconnected._