# Update rules

What must be brought up to date, and when. The point: the next person to pick the work up reads `notes/Progress.md` and the graph, not the whole code or an old conversation.

## The board

| When this happens | Update this | How |
|---|---|---|
| A work session starts | nothing yet; read first | Read [[Progress]], then the notes it points to. Build the codegraph index (see below). |
| Before changing a function, type or command | nothing; check first | `codegraph callers <name>` and `codegraph impact <name>`. For a Tauri command, also search for its name by hand. |
| Code on `pc` changed (any commit) | `graph/` | `tools/refresh-graph.sh <path to pc checkout>`, then commit here. `graph/SOURCE_COMMIT` must equal the `pc` commit. |
| A file was added, removed or renamed, or a command was added | [[Code map]] | Edit the table by hand. |
| A decision was made or changed (design, stack, a rule) | the matching note: [[Design]], [[Glass]], [[Stack]], [[Rules]] | State the decision and its date. Replace what it overrides; do not leave both. |
| A mock was added or changed on the canvas | [[Design]] (its "Mocks" list) and `mock/` | Save the generator script in `mock/` and list it in `mock/README.md`. |
| Something was built, tested or confirmed on a real PC | [[YouTube playback]] or the matching note | Move it out of "not yet confirmed". |
| A question came up that is not answered | [[Open items]] | Add it. Remove it when it is answered. |
| A work session ends, always | [[Progress]] | New entry on top of "Log": date, what was done, what was decided, what is waiting. Rewrite "Next, in order". |

## Tools on the working machine

```bash
pip install graphifyy                      # code graph export; CLI is `graphify`
npm i -g @colbymchenry/codegraph           # callers and impact
codegraph telemetry off
cd <pc checkout>/desktop && codegraph init .   # rebuild after pulling; about a second
```

The codegraph index (`.codegraph/`) and graphify's working folder (`graphify-out/`) are never committed on `pc`. Only the export in `graph/` on this branch is kept.

## Commits on this branch

- Plain messages in English. Never `[build]`, `[update]`, `[hotfix]`, `[release]` or `[stable]`.
- One commit per session is enough: notes and the refreshed graph together.

## End-of-session check

1. `graph/SOURCE_COMMIT` equals the head of `pc`.
2. [[Progress]] has an entry for today and "Next, in order" is true.
3. Nothing decided today lives only in a conversation.
4. [[Open items]] holds every question still waiting.
