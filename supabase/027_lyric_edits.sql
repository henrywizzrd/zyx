-- ============================================================
-- ZYX 027: the lyrics a user changed (2026-12-28)
-- One row per account and song: how early or late the words come, word or line mode, and the user's own lines.
-- Private to the account; nothing here is shown to other users. A removed edit stays as a row with data = null, so the
-- account's other phones learn about it. The app reads and writes only through the two functions below.
-- To undo: drop function public.save_lyric_edit(text, jsonb); drop function public.my_lyric_edits(timestamptz);
--          drop table public.lyric_edits;
-- ============================================================

create table if not exists public.lyric_edits (
  user_id uuid not null references auth.users (id) on delete cascade,
  track_id text not null check (length(track_id) between 1 and 200),
  data jsonb,
  updated_at timestamptz not null default now(),
  primary key (user_id, track_id)
);
create index if not exists lyric_edits_since on public.lyric_edits (user_id, updated_at);
alter table public.lyric_edits enable row level security; -- no policies on purpose: functions only
revoke all on table public.lyric_edits from public, anon, authenticated;

create or replace function public.save_lyric_edit(p_track text, p_data jsonb) returns timestamptz
language plpgsql security definer set search_path = '' as $$
declare
  me uuid := auth.uid();
  at timestamptz;
begin
  if me is null then
    raise exception 'not signed in';
  end if;
  if p_track is null or length(p_track) not between 1 and 200 then
    raise exception 'bad track';
  end if;
  if p_data is not null and (jsonb_typeof(p_data) <> 'object' or length(p_data::text) > 80000) then
    raise exception 'bad data';
  end if;
  if not exists (select 1 from public.lyric_edits where user_id = me and track_id = p_track)
     and (select count(*) from public.lyric_edits where user_id = me) >= 2000 then
    raise exception 'too many edits';
  end if;
  insert into public.lyric_edits (user_id, track_id, data, updated_at)
  values (me, p_track, p_data, clock_timestamp())
  on conflict (user_id, track_id) do update set data = excluded.data, updated_at = excluded.updated_at
  returning updated_at into at;
  return at;
end $$;

-- what changed since the last time this phone asked, oldest first
create or replace function public.my_lyric_edits(p_since timestamptz default null)
returns table (track_id text, data jsonb, updated_at timestamptz)
language sql stable security definer set search_path = '' as $$
  select e.track_id, e.data, e.updated_at
  from public.lyric_edits e
  where e.user_id = auth.uid() and (p_since is null or e.updated_at > p_since)
  order by e.updated_at
  limit 200
$$;

revoke all on function public.save_lyric_edit(text, jsonb) from public, anon;
revoke all on function public.my_lyric_edits(timestamptz) from public, anon;
grant execute on function public.save_lyric_edit(text, jsonb) to authenticated;
grant execute on function public.my_lyric_edits(timestamptz) to authenticated;
