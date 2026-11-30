-- ============================================================
-- TECYMISUT 010: Standalone Social Backend (chạy trên project riêng tecymisut-social)
-- Giữ nguyên đăng nhập Google & sao lưu cũ trên ykekybcmliysyvqfyytx!
-- Yêu cầu: Bật "Allow anonymous sign-ins" trong Authentication → Settings/Providers
-- ============================================================

-- 1) Danh bạ người dùng theo Google user_id & mã USR#
create table if not exists public.user_directory (
  user_id text primary key,
  auth_uid uuid default auth.uid(),
  friend_code text not null unique,
  display_name text not null check (char_length(display_name) between 1 and 60),
  avatar_url text,
  updated_at timestamptz not null default now()
);
alter table public.user_directory enable row level security;
drop policy if exists "dir: read" on public.user_directory;
create policy "dir: read" on public.user_directory for select to anon, authenticated using (true);
drop policy if exists "dir: insert" on public.user_directory;
create policy "dir: insert" on public.user_directory for insert to authenticated with check (auth.uid() is not null);
drop policy if exists "dir: update" on public.user_directory;
create policy "dir: update" on public.user_directory for update to authenticated using (auth.uid() is not null) with check (auth.uid() is not null);
grant select on public.user_directory to anon, authenticated;
grant insert (user_id, friend_code, display_name, avatar_url, updated_at), update (friend_code, display_name, avatar_url, updated_at) on public.user_directory to authenticated;

-- 2) Nhạc cộng đồng & Kho Beat riêng
create table if not exists public.community_tracks (
  id uuid primary key default gen_random_uuid(),
  owner_uid text not null,
  auth_uid uuid default auth.uid(),
  uploader_name text not null,
  kind text not null check (kind in ('song', 'beat')),
  title text not null check (char_length(title) between 1 and 120),
  artist text not null check (char_length(artist) between 1 and 80),
  genre text not null default 'New Wave',
  bpm int,
  audio_url text not null,
  cover_url text,
  play_count int not null default 0,
  created_at timestamptz not null default now()
);
create index if not exists community_tracks_pop on public.community_tracks (kind, play_count desc, created_at desc);
alter table public.community_tracks enable row level security;
drop policy if exists "ct: read" on public.community_tracks;
create policy "ct: read" on public.community_tracks for select to anon, authenticated using (true);
drop policy if exists "ct: insert" on public.community_tracks;
create policy "ct: insert" on public.community_tracks for insert to authenticated with check (auth.uid() is not null);
drop policy if exists "ct: delete" on public.community_tracks;
create policy "ct: delete" on public.community_tracks for delete to authenticated using (auth_uid = auth.uid());
grant select on public.community_tracks to anon, authenticated;
grant insert (owner_uid, uploader_name, kind, title, artist, genre, bpm, audio_url, cover_url), delete on public.community_tracks to authenticated;

create or replace function public.increment_community_play(p_id uuid)
returns void language sql security definer set search_path = public as $$
  update public.community_tracks set play_count = play_count + 1 where id = p_id;
$$;
grant execute on function public.increment_community_play(uuid) to anon, authenticated;

-- Kho lưu trữ file âm thanh cộng đồng (tối đa 25 MB/tệp)
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('community_audio', 'community_audio', true, 26214400, array['audio/mpeg','audio/mp4','audio/wav','audio/flac','audio/ogg','audio/webm','audio/x-m4a','image/jpeg','image/png','image/webp'])
on conflict (id) do nothing;

drop policy if exists "ca: upload" on storage.objects;
create policy "ca: upload" on storage.objects
  for insert to authenticated
  with check (bucket_id = 'community_audio' and auth.uid() is not null);
drop policy if exists "ca: read" on storage.objects;
create policy "ca: read" on storage.objects
  for select using (bucket_id = 'community_audio');

-- 3) Đánh giá sao (1.0 .. 5.0 bước 0.5) + bình luận bắt buộc kèm sao
create table if not exists public.track_reviews (
  id uuid primary key default gen_random_uuid(),
  track_id text not null,
  user_id text not null,
  auth_uid uuid default auth.uid(),
  user_name text not null,
  rating numeric(2,1) not null check (rating >= 1.0 and rating <= 5.0 and (rating * 2) = floor(rating * 2)),
  comment text not null check (char_length(comment) between 1 and 500),
  created_at timestamptz not null default now(),
  unique (track_id, user_id)
);
create index if not exists track_reviews_track on public.track_reviews (track_id, created_at desc);
alter table public.track_reviews enable row level security;
drop policy if exists "rev: read" on public.track_reviews;
create policy "rev: read" on public.track_reviews for select to anon, authenticated using (true);
drop policy if exists "rev: insert" on public.track_reviews;
create policy "rev: insert" on public.track_reviews for insert to authenticated with check (auth.uid() is not null);
drop policy if exists "rev: update" on public.track_reviews;
create policy "rev: update" on public.track_reviews for update to authenticated using (auth.uid() is not null) with check (auth.uid() is not null);
grant select on public.track_reviews to anon, authenticated;
grant insert (track_id, user_id, user_name, rating, comment), update (user_name, rating, comment) on public.track_reviews to authenticated;

-- 4) Kết bạn qua lại & Chia sẻ bài hát / danh sách phát / tuyển tập
create table if not exists public.friendships (
  requester_id text not null,
  addressee_id text not null,
  status text not null default 'pending' check (status in ('pending', 'accepted')),
  created_at timestamptz not null default now(),
  primary key (requester_id, addressee_id),
  check (requester_id <> addressee_id)
);
alter table public.friendships enable row level security;
drop policy if exists "fr: read" on public.friendships;
create policy "fr: read" on public.friendships for select to authenticated using (auth.uid() is not null);
drop policy if exists "fr: insert" on public.friendships;
create policy "fr: insert" on public.friendships for insert to authenticated with check (auth.uid() is not null);
drop policy if exists "fr: update" on public.friendships;
create policy "fr: update" on public.friendships for update to authenticated using (auth.uid() is not null) with check (auth.uid() is not null);
drop policy if exists "fr: delete" on public.friendships;
create policy "fr: delete" on public.friendships for delete to authenticated using (auth.uid() is not null);
grant select, insert (requester_id, addressee_id), update (status), delete on public.friendships to authenticated;

create table if not exists public.shared_music (
  id uuid primary key default gen_random_uuid(),
  sender_id text not null,
  sender_name text not null,
  receiver_id text not null,
  item_kind text not null check (char_length(item_kind) between 1 and 40),
  title text not null,
  subtitle text not null default '',
  note text not null default '',
  payload jsonb not null,
  created_at timestamptz not null default now()
);
create index if not exists shared_music_recv on public.shared_music (receiver_id, created_at desc);
alter table public.shared_music enable row level security;
drop policy if exists "sm: read" on public.shared_music;
create policy "sm: read" on public.shared_music for select to authenticated using (auth.uid() is not null);
drop policy if exists "sm: insert" on public.shared_music;
create policy "sm: insert" on public.shared_music for insert to authenticated with check (auth.uid() is not null);
grant select, insert (sender_id, sender_name, receiver_id, item_kind, title, subtitle, note, payload) on public.shared_music to authenticated;
