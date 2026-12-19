---
type: community
members: 6
---

# Community 127

**Members:** 6 nodes

## Members
- [[018_comment_threads.sql]] - code - supabase/018_comment_threads.sql
- [[comment_likes_user]] - code - supabase/018_comment_threads.sql
- [[post_comments_parent]] - code - supabase/018_comment_threads.sql
- [[post_comments_same_post]] - code - supabase/018_comment_threads.sql
- [[public.comment_likes]] - code - supabase/018_comment_threads.sql
- [[public.post_comments_same_post()]] - code - supabase/018_comment_threads.sql

## Live Query (requires Dataview plugin)

```dataview
TABLE source_file, type FROM #community/Community_127
SORT file.name ASC
```

## Connections to other communities
- 5 edges to [[_COMMUNITY_Community 43]]

## Top bridge nodes
- [[public.comment_likes]] - degree 4, connects to 1 community
- [[post_comments_same_post]] - degree 3, connects to 1 community
- [[public.post_comments_same_post()]] - degree 3, connects to 1 community
- [[post_comments_parent]] - degree 2, connects to 1 community