-- ============================================================
-- TECYMISUT 009: Cộng đồng — Đăng nhạc / Đăng beat, Đánh giá sao + Bình luận, Kết bạn & Chia sẻ
-- Dán vào Supabase → SQL Editor → Run (chạy lại nhiều lần an toàn)
-- ============================================================

-- 1) Danh bạ người dùng gọn nhẹ để tìm & kết bạn theo mã USR# hoặc tên
create table if not exists public.user_directory (
  user_id uuid primary key default auth.uid() references auth.users (id) on delete cascade,
  friend_code text not null unique,
  display_name text not null,
  avatar_url text,
  updated_at timestamptz not null default now()
);
alter table public.user_directory enable row level security;
drop policy if exists "dir: ai cũng xem được" on public.user_directory;
create policy "dir: ai cũng xem được" on public.user_directory for select to authenticated using (true);
drop policy if exists "dir: tự cập nhật" on public.user_directory;
create policy "dir: tự cập nhật" on public.user_directory for insert to authenticated with check (user_id = auth.uid());
drop policy if exists "dir: tự sửa" on public.user_directory;
create policy "dir: tự sửa" on public.user_directory for update to authenticated using (user_id = auth.uid()) with check (user_id = auth.uid());
grant select, insert (friend_code, display_name, avatar_url, updated_at), update (friend_code, display_name, avatar_url, updated_at) on public.user_directory to authenticated;

-- 2) Nhạc & Beat do cộng đồng tải lên (tách riêng kind = 'song' | 'beat')
create table if not exists public.community_tracks (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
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
drop policy if exists "ct: ai cũng nghe được" on public.community_tracks;
create policy "ct: ai cũng nghe được" on public.community_tracks for select using (true);
drop policy if exists "ct: tự đăng" on public.community_tracks;
create policy "ct: tự đăng" on public.community_tracks for insert to authenticated with check (user_id = auth.uid());
drop policy if exists "ct: tự xoá" on public.community_tracks;
create policy "ct: tự xoá" on public.community_tracks for delete to authenticated using (user_id = auth.uid());
grant select on public.community_tracks to anon, authenticated;
grant insert (uploader_name, kind, title, artist, genre, bpm, audio_url, cover_url), delete on public.community_tracks to authenticated;

create or replace function public.increment_community_play(p_id uuid)
returns void language sql security definer set search_path = public as $$
  update public.community_tracks set play_count = play_count + 1 where id = p_id;
$$;
grant execute on function public.increment_community_play(uuid) to anon, authenticated;

-- Kho lưu trữ file âm thanh cộng đồng (tối đa 25 MB/tệp)
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('community_audio', 'community_audio', true, 26214400, array['audio/mpeg','audio/mp4','audio/wav','audio/flac','audio/ogg','audio/webm','audio/x-m4a','image/jpeg','image/png','image/webp'])
on conflict (id) do nothing;

drop policy if exists "ca: tải lên thư mục của mình" on storage.objects;
create policy "ca: tải lên thư mục của mình" on storage.objects
  for insert to authenticated
  with check (bucket_id = 'community_audio' and (storage.foldername(name))[1] = auth.uid()::text);
drop policy if exists "ca: xem công khai" on storage.objects;
create policy "ca: xem công khai" on storage.objects
  for select using (bucket_id = 'community_audio');

-- 3) Đánh giá sao (1.0 .. 5.0 bước 0.5) + bình luận bắt buộc kèm sao
create table if not exists public.track_reviews (
  id uuid primary key default gen_random_uuid(),
  track_id text not null,
  user_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
  user_name text not null,
  rating numeric(2,1) not null check (rating >= 1.0 and rating <= 5.0 and (rating * 2) = floor(rating * 2)),
  comment text not null check (char_length(comment) between 1 and 500),
  created_at timestamptz not null default now(),
  unique (track_id, user_id)
);
create index if not exists track_reviews_track on public.track_reviews (track_id, created_at desc);
alter table public.track_reviews enable row level security;
drop policy if exists "rev: ai cũng xem" on public.track_reviews;
create policy "rev: ai cũng xem" on public.track_reviews for select using (true);
drop policy if exists "rev: tự đánh giá" on public.track_reviews;
create policy "rev: tự đánh giá" on public.track_reviews for insert to authenticated with check (user_id = auth.uid());
drop policy if exists "rev: tự sửa" on public.track_reviews;
create policy "rev: tự sửa" on public.track_reviews for update to authenticated using (user_id = auth.uid()) with check (user_id = auth.uid());
grant select on public.track_reviews to anon, authenticated;
grant insert (track_id, user_name, rating, comment), update (user_name, rating, comment) on public.track_reviews to authenticated;

-- 4) Kết bạn qua lại & Chia sẻ bài hát / tuyển tập / danh sách nhạc
create table if not exists public.friendships (
  requester_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
  addressee_id uuid not null references auth.users (id) on delete cascade,
  status text not null default 'pending' check (status in ('pending', 'accepted')),
  created_at timestamptz not null default now(),
  primary key (requester_id, addressee_id),
  check (requester_id <> addressee_id)
);
alter table public.friendships enable row level security;
drop policy if exists "fr: xem của mình" on public.friendships;
create policy "fr: xem của mình" on public.friendships for select to authenticated using (requester_id = auth.uid() or addressee_id = auth.uid());
drop policy if exists "fr: gửi lời mời" on public.friendships;
create policy "fr: gửi lời mời" on public.friendships for insert to authenticated with check (requester_id = auth.uid());
drop policy if exists "fr: chấp nhận" on public.friendships;
create policy "fr: chấp nhận" on public.friendships for update to authenticated using (addressee_id = auth.uid()) with check (addressee_id = auth.uid());
drop policy if exists "fr: huỷ" on public.friendships;
create policy "fr: huỷ" on public.friendships for delete to authenticated using (requester_id = auth.uid() or addressee_id = auth.uid());
grant select, insert (addressee_id), update (status), delete on public.friendships to authenticated;

create table if not exists public.shared_music (
  id uuid primary key default gen_random_uuid(),
  sender_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
  sender_name text not null,
  receiver_id uuid not null references auth.users (id) on delete cascade,
  item_kind text not null check (item_kind in ('track', 'playlist', 'collection')),
  title text not null,
  subtitle text not null default '',
  note text not null default '',
  payload jsonb not null,
  created_at timestamptz not null default now()
);
create index if not exists shared_music_recv on public.shared_music (receiver_id, created_at desc);
alter table public.shared_music enable row level security;
drop policy if exists "sm: xem gửi nhận" on public.shared_music;
create policy "sm: xem gửi nhận" on public.shared_music for select to authenticated using (receiver_id = auth.uid() or sender_id = auth.uid());
drop policy if exists "sm: gửi" on public.shared_music;
create policy "sm: gửi" on public.shared_music for insert to authenticated with check (sender_id = auth.uid());
grant select, insert (sender_name, receiver_id, item_kind, title, subtitle, note, payload) on public.shared_music to authenticated;
