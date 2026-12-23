---
source_file: "supabase/001_init.sql"
type: "code"
community: "Community 40"
location: "L71"
tags:
  - graphify/code
  - graphify/EXTRACTED
  - community/Community_40
---

# public.posts

## Connections
- [[001_init.sql]] - `contains` [EXTRACTED]
- [[posts_user_time]] - `indexes` [EXTRACTED]
- [[public.notify_comment()]] - `reads_from` [EXTRACTED]
- [[public.notify_repost()]] - `reads_from` [EXTRACTED]
- [[public.post_comments]] - `references` [EXTRACTED]
- [[public.post_likes]] - `references` [EXTRACTED]
- [[public.post_rows()]] - `reads_from` [EXTRACTED]
- [[public.post_rows()_1]] - `reads_from` [EXTRACTED]
- [[public.post_rows()_2]] - `reads_from` [EXTRACTED]
- [[public.profile_card()]] - `reads_from` [EXTRACTED]
- [[public.profile_card()_1]] - `reads_from` [EXTRACTED]
- [[public.profiles]] - `references` [EXTRACTED]
- [[public.reposts]] - `references` [EXTRACTED]

#graphify/code #graphify/EXTRACTED #community/Community_40