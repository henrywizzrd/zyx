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

```bash
pip install graphifyy
tools/refresh-graph.sh /path/to/checkout-of-pc
```

`graph/SOURCE_COMMIT` names the `pc` commit the graph was made from. What else to update, and when, is in `notes/Update rules.md`.
