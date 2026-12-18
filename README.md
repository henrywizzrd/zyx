# ZYX PC notes

Working notes for the Windows app. The code lives on the `pc` branch (`desktop/`); this branch holds no code, only notes, so the mobile branches stay untouched.

Three parts:

- `notes/` — written by hand: decisions, design, how things work, what is still open. Start at [[Start here]]; to pick the work up, read [[Progress]].
- `mock/` — the scripts that draw the PC mocks.
- `graph/` — generated from the code on `pc` by graphify: one note per file, function and type, linked the way the code is linked. Open `graph/graph.canvas` for the map, `graph/GRAPH_REPORT.md` for the summary, or `graph/graph.html` in a browser.

## Open it in Obsidian

1. `git clone --branch pc-notes --single-branch https://github.com/henrywizzrd/zyx zyx-pc-notes`
2. In Obsidian: Open folder as vault, pick `zyx-pc-notes`.

## Refresh the graph after code changes

From a checkout of `pc`:

```bash
pip install graphifyy
cd desktop
graphify update .
graphify export obsidian --dir ../../zyx-pc-notes/graph
cp graphify-out/GRAPH_REPORT.md graphify-out/graph.html ../../zyx-pc-notes/graph/
```

`graph.canvas` lists notes by path from the vault root, so after an export prefix each `file` entry with `graph/`.

The graph is as of `pc` commit `7316f8c` (2026-12-19).
