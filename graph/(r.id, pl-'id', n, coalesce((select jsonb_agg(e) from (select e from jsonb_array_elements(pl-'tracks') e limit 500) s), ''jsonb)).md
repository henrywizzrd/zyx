---
source_file: ""
type: "code"
community: "Community 31"
tags:
  - graphify/code
  - graphify/EXTRACTED
  - community/Community_31
---

# (r.id, pl->>'id', n, coalesce((select jsonb_agg(e) from (select e from jsonb_array_elements(pl->'tracks') e limit 500) s), '[]'::jsonb))

## Connections
- [[public.create_room()_1]] - `writes_to` [EXTRACTED]

#graphify/code #graphify/EXTRACTED #community/Community_31