---
type: community
members: 47
---

# Community 12

**Members:** 47 nodes

## Members
- [[(r.id, pl-'id', n, coalesce((select jsonb_agg(e) from (select e from jsonb_array_elements(pl-'tracks') e limit 500) s), ''jsonb))]] - code
- [[015_music_rooms.sql]] - code - supabase/015_music_rooms.sql
- [[016_rooms_faster.sql]] - code - supabase/016_rooms_faster.sql
- [[019_room_cover.sql]] - code - supabase/019_room_cover.sql
- [[021_one_room_at_a_time.sql]] - code - supabase/021_one_room_at_a_time.sql
- [[anon]] - code
- [[host]] - code
- [[m]] - code
- [[me]] - code
- [[pl]] - code
- [[pos]] - code
- [[prev]] - code
- [[public]] - code
- [[public.change_username()]] - code - supabase/023_friend_code.sql
- [[public.create_room()]] - code - supabase/015_music_rooms.sql
- [[public.create_room()_1]] - code - supabase/016_rooms_faster.sql
- [[public.end_room()]] - code - supabase/015_music_rooms.sql
- [[public.free_room_code()]] - code - supabase/015_music_rooms.sql
- [[public.is_room_member()]] - code - supabase/015_music_rooms.sql
- [[public.join_room()]] - code - supabase/015_music_rooms.sql
- [[public.join_room()_1]] - code - supabase/021_one_room_at_a_time.sql
- [[public.leave_room()]] - code - supabase/015_music_rooms.sql
- [[public.rejoin_room()]] - code - supabase/015_music_rooms.sql
- [[public.room_code_attempts]] - code - supabase/015_music_rooms.sql
- [[public.room_epoch_ms()]] - code - supabase/015_music_rooms.sql
- [[public.room_heartbeat()]] - code - supabase/015_music_rooms.sql
- [[public.room_json()]] - code - supabase/015_music_rooms.sql
- [[public.room_members]] - code - supabase/015_music_rooms.sql
- [[public.room_messages]] - code - supabase/015_music_rooms.sql
- [[public.room_recount()]] - code - supabase/015_music_rooms.sql
- [[public.room_set_playing()]] - code - supabase/015_music_rooms.sql
- [[public.room_tracks]] - code - supabase/015_music_rooms.sql
- [[public.rooms]] - code - supabase/015_music_rooms.sql
- [[public.rooms_cleanup()]] - code - supabase/015_music_rooms.sql
- [[public.send_room_message()]] - code - supabase/015_music_rooms.sql
- [[public.send_room_message()_1]] - code - supabase/016_rooms_faster.sql
- [[public.set_room_cover()]] - code - supabase/019_room_cover.sql
- [[public.set_room_tracks()]] - code - supabase/016_rooms_faster.sql
- [[r]] - code
- [[room_code_attempts_user]] - code - supabase/015_music_rooms.sql
- [[room_members_seen]] - code - supabase/015_music_rooms.sql
- [[room_messages_room]] - code - supabase/015_music_rooms.sql
- [[room_messages_user]] - code - supabase/015_music_rooms.sql
- [[rooms_live_code]] - code - supabase/015_music_rooms.sql
- [[rooms_live_host]] - code - supabase/015_music_rooms.sql
- [[rooms_public_live]] - code - supabase/015_music_rooms.sql
- [[row_3]] - code

## Live Query (requires Dataview plugin)

```dataview
TABLE source_file, type FROM #community/Community_12
SORT file.name ASC
```

## Connections to other communities
- 10 edges to [[_COMMUNITY_Community 47]]
- 1 edge to [[_COMMUNITY_Community 103]]
- 1 edge to [[_COMMUNITY_Community 90]]
- 1 edge to [[_COMMUNITY_Community 162]]

## Top bridge nodes
- [[public.rooms]] - degree 25, connects to 2 communities
- [[public]] - degree 7, connects to 2 communities
- [[public.change_username()]] - degree 4, connects to 2 communities
- [[015_music_rooms.sql]] - degree 27, connects to 1 community
- [[public.room_members]] - degree 17, connects to 1 community