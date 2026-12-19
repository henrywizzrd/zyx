# ZYX stable notes

Notes and a code graph for **ZYX stable**, kept apart from the code. This branch (`stable-notes`) holds no app code; the code is on `main`.

- `notes/` — the notes; open the folder as an Obsidian vault, or read on GitHub. Start with `notes/Start here.md`.
- `graph/` — a graphify export of the `main` code at the commit in `graph/SOURCE_COMMIT` (now `82a7f4c`): one note per code symbol, `graph.canvas`, `graph.html` (open in a browser) and `GRAPH_REPORT.md`.
- `tools/refresh-graph.sh` — rebuilds `graph/` from a checkout of `main`.

ZYX stable is the released Expo app: branch `main` (v1.4.0, the GitHub release users download). Fixes for v1.4.0 wait on branch `v1.4.1`.

Sister branches: `pc-notes` (ZYX PC), `lab-notes` (ZYX Lab), `stable-notes` (ZYX stable), `ios-notes` (ZYX iOS native).
