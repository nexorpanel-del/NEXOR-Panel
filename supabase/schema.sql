create table if not exists public.panel_users (id uuid primary key default gen_random_uuid(),auth_user_id uuid unique,username text not null unique,device_id text unique,enabled boolean not null default true,is_online boolean not null default false,last_seen timestamptz,created_at timestamptz not null default now());
alter table public.panel_users enable row level security;
revoke all on public.panel_users from anon, authenticated;
grant select, update on public.panel_users to authenticated;
drop policy if exists "admin reads panel users" on public.panel_users;
create policy "admin reads panel users" on public.panel_users for select to authenticated using ((auth.jwt()->'app_metadata'->>'role')='admin');
drop policy if exists "admin updates panel users" on public.panel_users;
create policy "admin updates panel users" on public.panel_users for update to authenticated using ((auth.jwt()->'app_metadata'->>'role')='admin') with check ((auth.jwt()->'app_metadata'->>'role')='admin');