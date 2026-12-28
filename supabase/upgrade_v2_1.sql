alter table public.app_config add column if not exists deposit_mode text not null default 'manual';
alter table public.app_config add column if not exists withdraw_mode text not null default 'manual';
alter table public.app_config add column if not exists popup_mode text not null default 'auto';
alter table public.app_config add column if not exists notify_mode text not null default 'auto';
alter table public.app_config add column if not exists web_portal_url text not null default '';
