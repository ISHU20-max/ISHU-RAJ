alter table public.app_config add column if not exists deposit_mode text not null default 'manual';
alter table public.app_config add column if not exists withdraw_mode text not null default 'manual';
alter table public.app_config add column if not exists popup_mode text not null default 'auto';
alter table public.app_config add column if not exists notify_mode text not null default 'auto';
alter table public.app_config add column if not exists web_portal_url text not null default '';

insert into storage.buckets (id, name, public)
values ('coimax-media', 'coimax-media', true)
on conflict (id) do update set public = true;

drop policy if exists "coimax_media_read" on storage.objects;
create policy "coimax_media_read" on storage.objects
for select using (bucket_id = 'coimax-media');

drop policy if exists "coimax_media_admin_write" on storage.objects;
create policy "coimax_media_admin_write" on storage.objects
for insert with check (bucket_id = 'coimax-media' and public.is_admin());

drop policy if exists "coimax_media_admin_update" on storage.objects;
create policy "coimax_media_admin_update" on storage.objects
for update using (bucket_id = 'coimax-media' and public.is_admin());

drop policy if exists "coimax_media_admin_delete" on storage.objects;
create policy "coimax_media_admin_delete" on storage.objects
for delete using (bucket_id = 'coimax-media' and public.is_admin());
