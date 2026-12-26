---
source_file: "supabase/016_rooms_faster.sql"
type: "code"
community: "Community 30"
location: "L23"
tags:
  - graphify/code
  - graphify/EXTRACTED
  - community/Community_30
---

# public.create_room()

## Connections
- [[(r.id, pl-'id', n, coalesce((select jsonb_agg(e) from (select e from jsonb_array_elements(pl-'tracks') e limit 500) s), ''jsonb))]] - `writes_to` [EXTRACTED]
- [[016_rooms_faster.sql]] - `contains` [EXTRACTED]
- [[me_1]] - `writes_to` [EXTRACTED]
- [[public.room_members]] - `writes_to` [EXTRACTED]
- [[public.room_tracks]] - `writes_to` [EXTRACTED]
- [[public.rooms]] - `writes_to` [EXTRACTED]
- [[r]] - `writes_to` [EXTRACTED]

#graphify/code #graphify/EXTRACTED #community/Community_30