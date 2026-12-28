alter table public.app_config add column if not exists popup_link_url text not null default '';
alter table public.app_config add column if not exists popup_link_label text not null default '';
