---
source_file: "supabase/015_music_rooms.sql"
type: "code"
community: "Community 40"
location: "L53"
tags:
  - graphify/code
  - graphify/EXTRACTED
  - community/Community_40
---

# public.room_messages

## Connections
- [[015_music_rooms.sql]] - `contains` [EXTRACTED]
- [[public.join_room()]] - `writes_to` [EXTRACTED]
- [[public.join_room()_1]] - `writes_to` [EXTRACTED]
- [[public.leave_room()]] - `writes_to` [EXTRACTED]
- [[public.profiles]] - `references` [EXTRACTED]
- [[public.room_set_playing()]] - `writes_to` [EXTRACTED]
- [[public.rooms]] - `references` [EXTRACTED]
- [[public.rooms_cleanup()]] - `writes_to` [EXTRACTED]
- [[public.send_room_message()]] - `writes_to` [EXTRACTED]
- [[public.send_room_message()_1]] - `writes_to` [EXTRACTED]
- [[room_messages_room]] - `indexes` [EXTRACTED]
- [[room_messages_user]] - `indexes` [EXTRACTED]

#graphify/code #graphify/EXTRACTED #community/Community_40