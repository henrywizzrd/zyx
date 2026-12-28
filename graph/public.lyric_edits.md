---
source_file: "supabase/027_lyric_edits.sql"
type: "code"
community: "Community 99"
location: "L10"
tags:
  - graphify/code
  - graphify/EXTRACTED
  - community/Community_99
---

# public.lyric_edits

## Connections
- [[027_lyric_edits.sql]] - `contains` [EXTRACTED]
- [[auth.users]] - `references` [EXTRACTED]
- [[lyric_edits_since]] - `indexes` [EXTRACTED]
- [[public.my_lyric_edits()]] - `reads_from` [EXTRACTED]
- [[public.save_lyric_edit()]] - `writes_to` [EXTRACTED]

#graphify/code #graphify/EXTRACTED #community/Community_99