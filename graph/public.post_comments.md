---
source_file: "supabase/004_community.sql"
type: "code"
community: "Community 117"
location: "L44"
tags:
  - graphify/code
  - graphify/EXTRACTED
  - community/Community_117
---

# public.post_comments

## Connections
- [[004_community.sql]] - `contains` [EXTRACTED]
- [[notify_comment]] - `triggers` [EXTRACTED]
- [[post_comments_parent]] - `indexes` [EXTRACTED]
- [[post_comments_post]] - `indexes` [EXTRACTED]
- [[post_comments_same_post]] - `triggers` [EXTRACTED]
- [[post_comments_user]] - `indexes` [EXTRACTED]
- [[public.comment_likes]] - `references` [EXTRACTED]
- [[public.comment_rows()]] - `reads_from` [EXTRACTED]
- [[public.comment_rows()_1]] - `reads_from` [EXTRACTED]
- [[public.post_comments_same_post()]] - `reads_from` [EXTRACTED]
- [[public.post_rows()]] - `reads_from` [EXTRACTED]
- [[public.post_rows()_1]] - `reads_from` [EXTRACTED]
- [[public.post_rows()_2]] - `reads_from` [EXTRACTED]
- [[public.posts]] - `references` [EXTRACTED]
- [[public.profiles]] - `references` [EXTRACTED]

#graphify/code #graphify/EXTRACTED #community/Community_117