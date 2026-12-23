---
source_file: "supabase/001_init.sql"
type: "code"
community: "Community 40"
location: "L7"
tags:
  - graphify/code
  - graphify/EXTRACTED
  - community/Community_40
---

# public.profiles

## Connections
- [[001_init.sql]] - `contains` [EXTRACTED]
- [[auth.users]] - `references` [EXTRACTED]
- [[profiles_fill]] - `triggers` [EXTRACTED]
- [[profiles_name_tag]] - `indexes` [EXTRACTED]
- [[public.change_username()]] - `writes_to` [EXTRACTED]
- [[public.comment_likes]] - `references` [EXTRACTED]
- [[public.comment_rows()]] - `reads_from` [EXTRACTED]
- [[public.comment_rows()_1]] - `reads_from` [EXTRACTED]
- [[public.follows]] - `references` [EXTRACTED]
- [[public.free_tag()]] - `reads_from` [EXTRACTED]
- [[public.handle_new_user()]] - `writes_to` [EXTRACTED]
- [[public.handle_new_user()_1]] - `writes_to` [EXTRACTED]
- [[public.listening_now]] - `references` [EXTRACTED]
- [[public.login_email()]] - `reads_from` [EXTRACTED]
- [[public.my_username()]] - `reads_from` [EXTRACTED]
- [[public.name_tag_free()]] - `reads_from` [EXTRACTED]
- [[public.notifications]] - `references` [EXTRACTED]
- [[public.post_comments]] - `references` [EXTRACTED]
- [[public.post_likes]] - `references` [EXTRACTED]
- [[public.post_rows()]] - `reads_from` [EXTRACTED]
- [[public.post_rows()_1]] - `reads_from` [EXTRACTED]
- [[public.post_rows()_2]] - `reads_from` [EXTRACTED]
- [[public.posts]] - `references` [EXTRACTED]
- [[public.profile_card()]] - `reads_from` [EXTRACTED]
- [[public.profile_card()_1]] - `reads_from` [EXTRACTED]
- [[public.reposts]] - `references` [EXTRACTED]
- [[public.room_code_attempts]] - `references` [EXTRACTED]
- [[public.room_me()]] - `reads_from` [EXTRACTED]
- [[public.room_members]] - `references` [EXTRACTED]
- [[public.room_messages]] - `references` [EXTRACTED]
- [[public.rooms]] - `references` [EXTRACTED]
- [[public.search_users()]] - `reads_from` [EXTRACTED]
- [[public.search_users()_1]] - `reads_from` [EXTRACTED]
- [[public.set_username()]] - `writes_to` [EXTRACTED]
- [[public.shared_playlists]] - `references` [EXTRACTED]
- [[public.user_by_username()]] - `reads_from` [EXTRACTED]
- [[public.username_exists()]] - `reads_from` [EXTRACTED]

#graphify/code #graphify/EXTRACTED #community/Community_40