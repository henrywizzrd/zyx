---
source_file: "supabase/006_reposts_shared.sql"
type: "code"
community: "Community 138"
location: "L7"
tags:
  - graphify/code
  - graphify/EXTRACTED
  - community/Community_138
---

# public.reposts

## Connections
- [[006_reposts_shared.sql]] - `contains` [EXTRACTED]
- [[notify_repost]] - `triggers` [EXTRACTED]
- [[public.post_rows()_2]] - `reads_from` [EXTRACTED]
- [[public.posts]] - `references` [EXTRACTED]
- [[public.profiles]] - `references` [EXTRACTED]
- [[reposts_post]] - `indexes` [EXTRACTED]
- [[reposts_time]] - `indexes` [EXTRACTED]

#graphify/code #graphify/EXTRACTED #community/Community_138