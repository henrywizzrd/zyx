---
source_file: "supabase/015_music_rooms.sql"
type: "code"
community: "Community 24"
location: "L67"
tags:
  - graphify/code
  - graphify/EXTRACTED
  - community/Community_24
---

# public.room_code_attempts

## Connections
- [[015_music_rooms.sql]] - `contains` [EXTRACTED]
- [[public.join_room()]] - `writes_to` [EXTRACTED]
- [[public.join_room()_1]] - `writes_to` [EXTRACTED]
- [[public.profiles]] - `references` [EXTRACTED]
- [[public.rooms_cleanup()]] - `writes_to` [EXTRACTED]
- [[room_code_attempts_user]] - `indexes` [EXTRACTED]

#graphify/code #graphify/EXTRACTED #community/Community_24