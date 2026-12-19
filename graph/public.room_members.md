---
source_file: "supabase/015_music_rooms.sql"
type: "code"
community: "Community 28"
location: "L41"
tags:
  - graphify/code
  - graphify/EXTRACTED
  - community/Community_28
---

# public.room_members

## Connections
- [[015_music_rooms.sql]] - `contains` [EXTRACTED]
- [[public.create_room()]] - `writes_to` [EXTRACTED]
- [[public.create_room()_1]] - `writes_to` [EXTRACTED]
- [[public.is_room_member()]] - `reads_from` [EXTRACTED]
- [[public.join_room()]] - `writes_to` [EXTRACTED]
- [[public.join_room()_1]] - `writes_to` [EXTRACTED]
- [[public.leave_room()]] - `writes_to` [EXTRACTED]
- [[public.profiles]] - `references` [EXTRACTED]
- [[public.rejoin_room()]] - `writes_to` [EXTRACTED]
- [[public.room_heartbeat()]] - `writes_to` [EXTRACTED]
- [[public.room_recount()]] - `reads_from` [EXTRACTED]
- [[public.room_set_playing()]] - `reads_from` [EXTRACTED]
- [[public.rooms]] - `references` [EXTRACTED]
- [[public.rooms_cleanup()]] - `writes_to` [EXTRACTED]
- [[public.send_room_message()]] - `reads_from` [EXTRACTED]
- [[public.send_room_message()_1]] - `reads_from` [EXTRACTED]
- [[room_members_seen]] - `indexes` [EXTRACTED]

#graphify/code #graphify/EXTRACTED #community/Community_28