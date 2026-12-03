-- Apex AI Drama — Supabase PostgreSQL Schema
create table if not exists public.profiles (
  id uuid primary key default gen_random_uuid(),
  handle text unique not null,
  display_name text not null,
  coins integer not null default 250,
  lite_vip_expires_at timestamptz,
  created_at timestamptz not null default now()
);

create table if not exists public.dramas (
  id text primary key,
  title text not null,
  genre text not null,
  studio_handle text not null,
  synopsis text,
  poster_url text not null,
  is_premiere boolean default false,
  views_count bigint default 0
);

create table if not exists public.episodes (
  id uuid primary key default gen_random_uuid(),
  drama_id text references public.dramas(id) on delete cascade,
  ep_number integer not null,
  title text not null,
  video_url text not null, -- Cloudflare R2 MP4/HLS URL
  is_locked boolean not null default true,
  coin_cost integer not null default 20
);

create table if not exists public.reports (
  id uuid primary key default gen_random_uuid(),
  user_handle text not null,
  category text not null,
  target_series text,
  description text not null,
  status text not null default 'Submitted',
  created_at timestamptz not null default now()
);
