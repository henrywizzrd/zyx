# ZYX iOS notes

Notes and a code graph for **ZYX iOS**, kept apart from the code. This branch (`ios-notes`) holds no app code; the code is on `ios-native`.

- `notes/` — the notes; open the folder as an Obsidian vault, or read on GitHub. Start with `notes/Start here.md`.
- `graph/` — a graphify export of the `ios-native` code at the commit in `graph/SOURCE_COMMIT` (now `1700472`): one note per code symbol, `graph.canvas`, `graph.html` (open in a browser) and `GRAPH_REPORT.md`.
- `tools/refresh-graph.sh` — rebuilds `graph/` from a checkout of `ios-native`.

ZYX iOS is the native SwiftUI app on branch `ios-native` (bundle `com.henrywizzrd.zyx.ios`), installed next to the main app. It is the version planned for the App Store: offline music first, Dot style, Glass as a theme.

Sister branches: `pc-notes` (ZYX PC), `lab-notes` (ZYX Lab), `stable-notes` (ZYX stable), `ios-notes` (ZYX iOS native).
