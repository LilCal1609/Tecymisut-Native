-- ============================================================
-- TECYMISUT 011: Bảng xếp hạng thời lượng nghe nhạc + sửa quyền UPDATE cho danh bạ bạn bè & đánh giá
-- Chạy trên project Supabase cộng đồng `tecymisut-social` (jccwgmnqvkxaxflhoihs)
-- ============================================================

-- 1) Cấp đủ quyền UPDATE trên user_directory & track_reviews để UPSERT / PATCH không bị 403 (42501)
grant update on public.user_directory to authenticated;
grant update on public.track_reviews to authenticated;

-- 2) Bảng xếp hạng thời lượng nghe nhạc theo tháng & toàn thời gian
create table if not exists public.listening_leaderboard (
  user_id text primary key,
  auth_uid uuid default auth.uid(),
  friend_code text not null,
  display_name text not null check (char_length(display_name) between 1 and 60),
  avatar_url text,
  total_seconds bigint not null default 0 check (total_seconds >= 0),
  month_seconds bigint not null default 0 check (month_seconds >= 0),
  month_key text not null default to_char(now() at time zone 'UTC', 'YYYY-MM'),
  total_plays int not null default 0 check (total_plays >= 0),
  top_artist text,
  updated_at timestamptz not null default now()
);

create index if not exists lb_total_idx on public.listening_leaderboard (total_seconds desc, total_plays desc);
create index if not exists lb_month_idx on public.listening_leaderboard (month_key, month_seconds desc, total_plays desc);

alter table public.listening_leaderboard enable row level security;

drop policy if exists "lb: read" on public.listening_leaderboard;
create policy "lb: read" on public.listening_leaderboard
  for select to anon, authenticated using (true);

drop policy if exists "lb: insert" on public.listening_leaderboard;
create policy "lb: insert" on public.listening_leaderboard
  for insert to authenticated with check (auth.uid() is not null);

drop policy if exists "lb: update" on public.listening_leaderboard;
create policy "lb: update" on public.listening_leaderboard
  for update to authenticated using (auth.uid() is not null) with check (auth.uid() is not null);

grant select on public.listening_leaderboard to anon, authenticated;
grant insert, update on public.listening_leaderboard to authenticated;
