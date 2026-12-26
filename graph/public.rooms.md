---
source_file: "supabase/015_music_rooms.sql"
type: "code"
community: "Community 35"
location: "L13"
tags:
  - graphify/code
  - graphify/EXTRACTED
  - community/Community_35
---

# public.rooms

## Connections
- [[015_music_rooms.sql]] - `contains` [EXTRACTED]
- [[notify_live]] - `triggers` [EXTRACTED]
- [[public.create_room()]] - `writes_to` [EXTRACTED]
- [[public.create_room()_1]] - `writes_to` [EXTRACTED]
- [[public.end_room()]] - `writes_to` [EXTRACTED]
- [[public.free_room_code()]] - `reads_from` [EXTRACTED]
- [[public.join_room()_1]] - `reads_from` [EXTRACTED]
- [[public.join_room()]] - `reads_from` [EXTRACTED]
- [[public.leave_room()]] - `reads_from` [EXTRACTED]
- [[public.profiles]] - `references` [EXTRACTED]
- [[public.room_heartbeat()]] - `reads_from` [EXTRACTED]
- [[public.room_json()]] - `reads_from` [EXTRACTED]
- [[public.room_members]] - `references` [EXTRACTED]
- [[public.room_messages]] - `references` [EXTRACTED]
- [[public.room_recount()]] - `writes_to` [EXTRACTED]
- [[public.room_set_playing()]] - `writes_to` [EXTRACTED]
- [[public.room_tracks]] - `references` [EXTRACTED]
- [[public.rooms_cleanup()]] - `writes_to` [EXTRACTED]
- [[public.send_room_message()]] - `reads_from` [EXTRACTED]
- [[public.send_room_message()_1]] - `reads_from` [EXTRACTED]
- [[public.set_room_cover()]] - `writes_to` [EXTRACTED]
- [[public.set_room_tracks()]] - `reads_from` [EXTRACTED]
- [[rooms_live_code]] - `indexes` [EXTRACTED]
- [[rooms_live_host]] - `indexes` [EXTRACTED]
- [[rooms_public_live]] - `indexes` [EXTRACTED]

#graphify/code #graphify/EXTRACTED #community/Community_35