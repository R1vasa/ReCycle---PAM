-- 004_education_tips.sql (Pemilik: Anggota 4)
-- Tabel education_tips, RLS, dan Storage bucket untuk artikel edukasi daur ulang.
-- Jalankan di Supabase Dashboard > SQL Editor.

-- 1. Tabel education_tips ----------------------------------------------------
create table if not exists public.education_tips (
  id          uuid primary key default gen_random_uuid(),
  title       text not null,
  category    text not null,
  content     text not null,
  author_id   uuid references auth.users (id) on delete set null,
  author_name text not null default '',
  created_at  timestamptz not null default now(),
  image_url   text,
  is_featured boolean not null default false
);

-- Pastikan kolom ada jika tabel sebelumnya sudah dibuat parsial
alter table public.education_tips add column if not exists author_id uuid references auth.users (id) on delete set null;
alter table public.education_tips add column if not exists author_name text not null default '';
alter table public.education_tips add column if not exists created_at timestamptz not null default now();
alter table public.education_tips add column if not exists image_url text;
alter table public.education_tips add column if not exists is_featured boolean not null default false;

-- 2. Row Level Security (RLS) ------------------------------------------------
alter table public.education_tips enable row level security;

-- PENTING: Policy SELECT harus mengizinkan pembacaan oleh publik & authenticated
-- agar artikel dapat dibaca oleh seluruh user (warga maupun pengelola).
drop policy if exists "education_tips_select_all" on public.education_tips;
drop policy if exists "education_tips_select" on public.education_tips;
create policy "education_tips_select_all"
  on public.education_tips for select
  using (true);

-- Policy INSERT: Pengelola atau user authenticated
drop policy if exists "education_tips_insert" on public.education_tips;
create policy "education_tips_insert"
  on public.education_tips for insert
  to authenticated
  with check (true);

-- Policy UPDATE: Pengelola atau pembuat artikel
drop policy if exists "education_tips_update" on public.education_tips;
create policy "education_tips_update"
  on public.education_tips for update
  to authenticated
  using (public.is_pengelola() or auth.uid() = author_id)
  with check (public.is_pengelola() or auth.uid() = author_id);

-- Policy DELETE: Pengelola atau pembuat artikel
drop policy if exists "education_tips_delete" on public.education_tips;
create policy "education_tips_delete"
  on public.education_tips for delete
  to authenticated
  using (public.is_pengelola() or auth.uid() = author_id);

-- 3. Storage Bucket (education-images) ---------------------------------------
-- Buat bucket public jika belum ada
insert into storage.buckets (id, name, public)
values ('education-images', 'education-images', true)
on conflict (id) do update set public = true;

-- Policy Storage: Siapa saja boleh melihat gambar
drop policy if exists "education_images_public_read" on storage.objects;
create policy "education_images_public_read"
  on storage.objects for select
  using (bucket_id = 'education-images');

-- Policy Storage: User login boleh mengunggah gambar
drop policy if exists "education_images_auth_insert" on storage.objects;
create policy "education_images_auth_insert"
  on storage.objects for insert
  to authenticated
  with check (bucket_id = 'education-images');
