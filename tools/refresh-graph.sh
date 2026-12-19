#!/usr/bin/env bash
# Rebuild graph/ from a checkout of the ios-native branch.
# Usage: tools/refresh-graph.sh /path/to/checkout-of-ios-native
set -euo pipefail
src="${1:?path to a checkout of the ios-native branch}"
here="$(cd "$(dirname "$0")/.." && pwd)"
command -v graphify >/dev/null || { echo "graphify is missing: pip install graphifyy"; exit 1; }
commit="$(git -C "$src" rev-parse --short HEAD)"
work="$(mktemp -d)"; mkdir -p "$work/code"
# Code only: App/Sources, Packages and project.yml (no images or fonts)
git -C "$src" archive HEAD App/Sources Packages project.yml | tar -x -C "$work/code"
( cd "$work/code" && graphify update . >/dev/null )
( cd "$work/code" && graphify export obsidian --dir "$work/vault" >/dev/null )
rm -rf "$here/graph"; mkdir -p "$here/graph"
cp "$work"/vault/*.md "$work/vault/graph.canvas" "$here/graph/"
cp "$work/code/graphify-out/GRAPH_REPORT.md" "$work/code/graphify-out/graph.html" "$here/graph/"
python3 - "$here/graph/graph.canvas" <<'PY'
import json,sys
p=sys.argv[1]; c=json.load(open(p))
for n in c["nodes"]:
    if n.get("type")=="file" and not n["file"].startswith("graph/"): n["file"]="graph/"+n["file"]
json.dump(c,open(p,"w"),ensure_ascii=False,indent=1)
PY
echo "$commit" > "$here/graph/SOURCE_COMMIT"
rm -rf "$work"
echo "graph/ rebuilt from ios-native@$commit: $(ls "$here/graph" | wc -l) files"
