#!/usr/bin/env bash
# Rebuild graph/ from a checkout of the pc branch.
# Usage: tools/refresh-graph.sh /path/to/checkout-of-pc
set -euo pipefail
src="${1:?path to a checkout of the pc branch}"
here="$(cd "$(dirname "$0")/.." && pwd)"
command -v graphify >/dev/null || { echo "graphify is missing: pip install graphifyy"; exit 1; }
commit="$(git -C "$src" rev-parse --short HEAD)"
work="$(mktemp -d)"
git -C "$src" archive HEAD desktop | tar -x -C "$work"
( cd "$work/desktop" && graphify update . >/dev/null )
rm -rf "$here/graph"; mkdir -p "$here/graph"
( cd "$work/desktop" && graphify export obsidian --dir "$work/vault" >/dev/null )
cp "$work"/vault/*.md "$work/vault/graph.canvas" "$here/graph/"
cp "$work/desktop/graphify-out/GRAPH_REPORT.md" "$work/desktop/graphify-out/graph.html" "$here/graph/"
python3 - "$here/graph/graph.canvas" <<'PY'
import json,sys
p=sys.argv[1]; c=json.load(open(p))
for n in c["nodes"]:
    if n.get("type")=="file" and not n["file"].startswith("graph/"): n["file"]="graph/"+n["file"]
json.dump(c,open(p,"w"),ensure_ascii=False,indent=1)
PY
echo "$commit" > "$here/graph/SOURCE_COMMIT"
rm -rf "$work"
echo "graph/ rebuilt from pc@$commit: $(ls "$here/graph" | wc -l) files"
