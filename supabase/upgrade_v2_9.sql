alter table public.app_config add column if not exists show_direct_upi_button boolean not null default true;
alter table public.app_config add column if not exists show_upi_id_copy boolean not null default true;
