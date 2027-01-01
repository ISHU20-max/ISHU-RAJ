create table if not exists public.payment_gateway_secrets (
  id int primary key check (id = 1),
  provider_name text not null default 'TTPay',
  api_base_url text not null default '',
  payin_enabled boolean not null default false,
  payout_enabled boolean not null default false,
  payin_api_key text not null default '',
  payout_api_key text not null default '',
  webhook_secret text not null default '',
  updated_at timestamptz not null default now()
);

insert into public.payment_gateway_secrets (id)
values (1)
on conflict (id) do nothing;

alter table public.payment_gateway_secrets enable row level security;
revoke all on table public.payment_gateway_secrets from anon, authenticated;

create table if not exists public.payment_gateway_orders (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  order_ref text not null unique,
  kind text not null check (kind in ('payin', 'payout')),
  amount numeric(14,2) not null check (amount > 0),
  status text not null default 'pending',
  provider_ref text not null default '',
  payment_url text not null default '',
  raw_status text not null default '',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index if not exists idx_gateway_orders_user_id on public.payment_gateway_orders(user_id);
create index if not exists idx_gateway_orders_status on public.payment_gateway_orders(status);

alter table public.payment_gateway_orders enable row level security;

drop policy if exists "gateway_orders_select_own_or_admin" on public.payment_gateway_orders;
create policy "gateway_orders_select_own_or_admin"
  on public.payment_gateway_orders
  for select
  to authenticated
  using (auth.uid() = user_id or public.is_admin());

revoke insert, update, delete on table public.payment_gateway_orders from anon, authenticated;
grant select on table public.payment_gateway_orders to authenticated;

create or replace function public.admin_get_gateway_config()
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  r public.payment_gateway_secrets%rowtype;
begin
  if not public.is_admin() then
    raise exception 'Admin only';
  end if;

  select * into r from public.payment_gateway_secrets where id = 1;
  if not found then
    insert into public.payment_gateway_secrets (id) values (1) returning * into r;
  end if;

  return jsonb_build_object(
    'provider_name', r.provider_name,
    'api_base_url', r.api_base_url,
    'payin_enabled', r.payin_enabled,
    'payout_enabled', r.payout_enabled,
    'has_payin_key', length(r.payin_api_key) > 0,
    'payin_key_tail', case when length(r.payin_api_key) >= 4 then right(r.payin_api_key, 4) else '' end,
    'has_payout_key', length(r.payout_api_key) > 0,
    'payout_key_tail', case when length(r.payout_api_key) >= 4 then right(r.payout_api_key, 4) else '' end,
    'has_webhook_secret', length(r.webhook_secret) > 0,
    'webhook_secret_tail', case when length(r.webhook_secret) >= 4 then right(r.webhook_secret, 4) else '' end,
    'updated_at', r.updated_at
  );
end;
$$;

create or replace function public.admin_set_gateway_config(
  p_provider_name text default 'TTPay',
  p_api_base_url text default '',
  p_payin_enabled boolean default false,
  p_payout_enabled boolean default false,
  p_payin_key text default '',
  p_payout_key text default '',
  p_webhook_secret text default ''
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_url text := trim(coalesce(p_api_base_url, ''));
  v_provider text := coalesce(nullif(trim(p_provider_name), ''), 'TTPay');
  v_payin text := trim(coalesce(p_payin_key, ''));
  v_payout text := trim(coalesce(p_payout_key, ''));
  v_webhook text := trim(coalesce(p_webhook_secret, ''));
begin
  if not public.is_admin() then
    raise exception 'Admin only';
  end if;

  if v_url <> '' and lower(left(v_url, 8)) <> 'https://' then
    raise exception 'API Base URL must start with https://';
  end if;

  insert into public.payment_gateway_secrets (id) values (1) on conflict (id) do nothing;

  update public.payment_gateway_secrets
  set
    provider_name = v_provider,
    api_base_url = v_url,
    payin_enabled = coalesce(p_payin_enabled, false),
    payout_enabled = coalesce(p_payout_enabled, false),
    payin_api_key = case when v_payin <> '' then v_payin else payin_api_key end,
    payout_api_key = case when v_payout <> '' then v_payout else payout_api_key end,
    webhook_secret = case when v_webhook <> '' then v_webhook else webhook_secret end,
    updated_at = now()
  where id = 1;

  return public.admin_get_gateway_config();
end;
$$;

create or replace function public.admin_clear_gateway_keys()
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
begin
  if not public.is_admin() then
    raise exception 'Admin only';
  end if;

  insert into public.payment_gateway_secrets (id) values (1) on conflict (id) do nothing;

  update public.payment_gateway_secrets
  set
    payin_enabled = false,
    payout_enabled = false,
    payin_api_key = '',
    payout_api_key = '',
    webhook_secret = '',
    updated_at = now()
  where id = 1;

  return public.admin_get_gateway_config();
end;
$$;

revoke all on function public.admin_get_gateway_config() from public, anon;
revoke all on function public.admin_set_gateway_config(text, text, boolean, boolean, text, text, text) from public, anon;
revoke all on function public.admin_clear_gateway_keys() from public, anon;
grant execute on function public.admin_get_gateway_config() to authenticated;
grant execute on function public.admin_set_gateway_config(text, text, boolean, boolean, text, text, text) to authenticated;
grant execute on function public.admin_clear_gateway_keys() to authenticated;
