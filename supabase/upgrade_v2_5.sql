alter table public.app_config add column if not exists price_badge_color_key text not null default 'orange';
alter table public.app_config add column if not exists home_layout_key int not null default 1;
alter table public.app_config add column if not exists action_layout_key int not null default 1;
