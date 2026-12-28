alter table public.app_config add column if not exists ui_surface_style text not null default 'liquid_glass';
alter table public.app_config add column if not exists nav_bar_style integer not null default 1;
alter table public.app_config add column if not exists button_style text not null default 'liquid_glass';
