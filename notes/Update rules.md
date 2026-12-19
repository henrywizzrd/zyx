# Update rules

What must be brought up to date, and when. The next person to pick up ZYX stable reads [[Progress]] and the graph, not the whole code or an old conversation.

## The board

| When this happens | Update this | How |
|---|---|---|
| A work session starts | nothing yet; read first | Read [[Progress]], then the notes it points to. Build the codegraph index (below). |
| Before changing a function, component or type | nothing; check first | `codegraph callers <name>` and `codegraph impact <name>`. |
| Code on `main` changed (any commit) | `graph/` | `tools/refresh-graph.sh <path to main checkout>`, then commit here. `graph/SOURCE_COMMIT` must equal the `main` commit. |
| A file was added, removed or renamed | [[Code map]] | Edit the table by hand. |
| A decision was made or changed | [[Decisions]] or [[Rules]] | State it with its date. Replace what it overrides; do not leave both. |
| A commit lands on `v1.4.1` | [[Progress]] | Add it to the v1.4.1 list. |
| A release goes out | [[Progress]] and `graph/` | Record version, date, what shipped; refresh the graph from `main`. |
| A question came up that is not answered | [[Open items]] | Add it; remove it when answered. |
| A work session ends, always | [[Progress]] | New entry on top of "Log": date, what was done, decided, waiting. Rewrite "Next, in order". |

## Tools on the working machine

```bash
pip install "graphifyy[sql]"               # code graph export incl. SQL migrations; CLI is `graphify`
npm i -g @colbymchenry/codegraph           # callers and impact
codegraph telemetry off
cd <main checkout> && codegraph init .   # rebuild after pulling
```

`.codegraph/` and `graphify-out/` are never committed on `main` (keep them out with `.git/info/exclude`). Only the export in `graph/` on `stable-notes` is kept. Neither tool is perfect: graphify's `affected` missed callers in a test on the PC code, so trust codegraph for callers and impact, and search by hand when unsure. Known gap here (checked 2026-12-19): calls made through the React context value are not traced: `codegraph callers playTrack` finds 0 callers while `grep -rn "playTrack(" src` finds 38. For anything on the player or theme contexts, grep the method name. SQL migrations are in the graph (tables such as `public.library_backups` have their own notes); two grant-only migrations (`009`, `024`) yield no symbols.

## Commits on this branch

- Plain messages in English. Never `[build]`, `[update]`, `[hotfix]`, `[release]` or `[stable]`.
- The graph follows `main` (what users run); the `v1.4.1` list in Progress is kept by hand.
- One commit per session: notes and the refreshed graph together.

## End-of-session check

1. `graph/SOURCE_COMMIT` equals the head of `main`.
2. [[Progress]] has an entry for today and "Next, in order" is true.
3. Nothing decided today lives only in a conversation.
4. [[Open items]] holds every question still waiting.
