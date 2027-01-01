alter table public.app_config add column if not exists payment_gateway_enabled boolean not null default false;
alter table public.app_config add column if not exists payment_gateway_url text not null default '';
alter table public.app_config add column if not exists payment_gateway_label text not null default 'Pay Online (Card / UPI)';
