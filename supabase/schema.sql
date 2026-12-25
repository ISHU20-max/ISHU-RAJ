-- ============================================================
-- Coimax Backend Schema for Supabase (PostgreSQL + RLS + RPC)
-- Paste and run this in your Supabase SQL Editor.
-- Never expose your SERVICE_ROLE key inside the Android app.
-- ============================================================

create extension if not exists "pgcrypto";

-- 1. APP CONFIG (public read, admin-only write)
create table if not exists public.app_config (
  id int primary key default 1 check (id = 1),
  upi_id text not null default '9229840449@fam',
  trade_price numeric(12,2) not null default 100.00 check (trade_price > 0),
  ref_bonus numeric(12,2) not null default 50.00 check (ref_bonus >= 0),
  plan_daily_rate numeric(6,4) not null default 0.0200 check (plan_daily_rate >= 0 and plan_daily_rate <= 0.5),
  plan_days int not null default 15 check (plan_days >= 1 and plan_days <= 365),
  min_dep numeric(12,2) not null default 100.00,
  max_dep numeric(12,2) not null default 100000.00,
  min_wit numeric(12,2) not null default 300.00,
  max_wit numeric(12,2) not null default 100000.00,
  support_tg text not null default 'https://t.me/+9Mj4SLRdtOs4M2E9',
  updated_at timestamptz not null default now()
);
insert into public.app_config (id) values (1) on conflict (id) do nothing;

-- 2. PROFILES (1:1 with auth.users)
create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  uid text unique not null,
  name text not null default 'Coimax User',
  email text,
  phone text,
  role text not null default 'user' check (role in ('user','admin')),
  referral_code text unique not null,
  referred_by uuid references public.profiles(id) on delete set null,
  saved_upi text not null default '',
  avatar_url text not null default '',
  created_at timestamptz not null default now()
);

-- 3. WALLET / USER STATE (mutated strictly via RPC functions)
create table if not exists public.user_state (
  user_id uuid primary key references public.profiles(id) on delete cascade,
  balance numeric(14,2) not null default 0.00 check (balance >= 0),
  coin_qty int not null default 0 check (coin_qty >= 0),
  coin_cost numeric(14,2) not null default 0.00 check (coin_cost >= 0),
  scratch_extra int not null default 0 check (scratch_extra >= 0),
  scratch_day date,
  scratch_used_today int not null default 0 check (scratch_used_today >= 0),
  updated_at timestamptz not null default now()
);

-- 4. ACTIVE INVESTMENT PLANS
create table if not exists public.user_plans (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  plan_amount numeric(12,2) not null check (plan_amount > 0),
  plan_name text not null,
  daily_rate numeric(6,4) not null default 0.0200,
  total_days int not null default 15,
  days_credited int not null default 0,
  started_at timestamptz not null default now(),
  unique (user_id, plan_amount)
);

-- 5. DEPOSIT REQUESTS
create table if not exists public.deposits (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  amount numeric(12,2) not null check (amount > 0),
  utr text not null unique,
  status text not null default 'pending' check (status in ('pending','approved','rejected')),
  reviewed_by uuid references public.profiles(id),
  reviewed_at timestamptz,
  created_at timestamptz not null default now()
);

-- 6. WITHDRAWAL REQUESTS
create table if not exists public.withdrawals (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  amount numeric(12,2) not null check (amount > 0),
  upi_id text not null,
  status text not null default 'pending' check (status in ('pending','approved','rejected')),
  reviewed_by uuid references public.profiles(id),
  reviewed_at timestamptz,
  created_at timestamptz not null default now()
);

-- 7. LEDGER TRANSACTIONS
create table if not exists public.ledger (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  kind text not null,
  amount numeric(14,2) not null,
  note text not null default '',
  created_at timestamptz not null default now()
);

-- 8. NOTIFICATIONS
create table if not exists public.notifications (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  message text not null,
  created_at timestamptz not null default now()
);

-- ============================================================
-- HELPER: Check if current user is admin
-- ============================================================
create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select exists (
    select 1 from public.profiles
    where id = auth.uid() and role = 'admin'
  );
$$;

-- ============================================================
-- TRIGGER: Auto-create profile + user_state on auth signup
-- ============================================================
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  v_uid text;
  v_ref text;
  v_inviter uuid;
begin
  v_uid := 'CMX' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 8));
  v_ref := 'RF' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 6));

  if coalesce(new.raw_user_meta_data->>'ref_code', '') <> '' then
    select id into v_inviter from public.profiles
      where referral_code = upper(new.raw_user_meta_data->>'ref_code')
      limit 1;
  end if;

  insert into public.profiles (id, uid, name, email, phone, referral_code, referred_by)
  values (
    new.id,
    v_uid,
    coalesce(nullif(trim(new.raw_user_meta_data->>'name'), ''), 'Coimax User'),
    new.email,
    new.phone,
    v_ref,
    v_inviter
  )
  on conflict (id) do nothing;

  insert into public.user_state (user_id, balance, coin_qty, coin_cost)
  values (new.id, 0, 0, 0)
  on conflict (user_id) do nothing;

  insert into public.notifications (user_id, message)
  values (new.id, 'Welcome to Coimax!');

  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_user();

-- ============================================================
-- ROW LEVEL SECURITY (RLS)
-- ============================================================
alter table public.app_config enable row level security;
alter table public.profiles enable row level security;
alter table public.user_state enable row level security;
alter table public.user_plans enable row level security;
alter table public.deposits enable row level security;
alter table public.withdrawals enable row level security;
alter table public.ledger enable row level security;
alter table public.notifications enable row level security;

drop policy if exists "app_config_read_all" on public.app_config;
create policy "app_config_read_all" on public.app_config for select using (true);
drop policy if exists "app_config_admin_update" on public.app_config;
create policy "app_config_admin_update" on public.app_config for update using (public.is_admin());

drop policy if exists "profiles_select_own_or_admin" on public.profiles;
create policy "profiles_select_own_or_admin" on public.profiles
  for select using (id = auth.uid() or public.is_admin());
drop policy if exists "profiles_update_own" on public.profiles;
create policy "profiles_update_own" on public.profiles
  for update using (id = auth.uid())
  with check (id = auth.uid() and role = (select p.role from public.profiles p where p.id = auth.uid()));

drop policy if exists "user_state_select_own_or_admin" on public.user_state;
create policy "user_state_select_own_or_admin" on public.user_state
  for select using (user_id = auth.uid() or public.is_admin());

drop policy if exists "user_plans_select_own_or_admin" on public.user_plans;
create policy "user_plans_select_own_or_admin" on public.user_plans
  for select using (user_id = auth.uid() or public.is_admin());

drop policy if exists "deposits_select_own_or_admin" on public.deposits;
create policy "deposits_select_own_or_admin" on public.deposits
  for select using (user_id = auth.uid() or public.is_admin());

drop policy if exists "withdrawals_select_own_or_admin" on public.withdrawals;
create policy "withdrawals_select_own_or_admin" on public.withdrawals
  for select using (user_id = auth.uid() or public.is_admin());

drop policy if exists "ledger_select_own_or_admin" on public.ledger;
create policy "ledger_select_own_or_admin" on public.ledger
  for select using (user_id = auth.uid() or public.is_admin());

drop policy if exists "notifications_select_own" on public.notifications;
create policy "notifications_select_own" on public.notifications
  for select using (user_id = auth.uid());

-- ============================================================
-- ATOMIC RPC FUNCTIONS (called securely from Android app)
-- ============================================================
drop function if exists public.request_deposit(numeric, text);
drop function if exists public.request_withdraw(numeric, text);
drop function if exists public.trade_coin(boolean, int);
drop function if exists public.buy_plan(numeric, text);
drop function if exists public.admin_check_role();
drop function if exists public.admin_review_deposit(uuid, boolean);
drop function if exists public.admin_review_withdraw(uuid, boolean);
drop function if exists public.admin_update_config(text, numeric, numeric, numeric, int, numeric, numeric, numeric, numeric, text);

-- Request Deposit
create or replace function public.request_deposit(p_amount numeric, p_utr text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_cfg public.app_config%rowtype;
  v_id uuid;
begin
  if auth.uid() is null then raise exception 'Unauthorized'; end if;
  select * into v_cfg from public.app_config where id = 1;
  if p_amount < v_cfg.min_dep or p_amount > v_cfg.max_dep then
    raise exception 'Deposit amount must be between % and %', v_cfg.min_dep, v_cfg.max_dep;
  end if;
  if length(trim(coalesce(p_utr, ''))) < 8 then
    raise exception 'Valid UTR required';
  end if;

  insert into public.deposits (user_id, amount, utr, status)
  values (auth.uid(), round(p_amount, 2), upper(trim(p_utr)), 'pending')
  returning id into v_id;

  insert into public.ledger (user_id, kind, amount, note)
  values (auth.uid(), 'Deposit pending', p_amount, 'UTR: ' || upper(trim(p_utr)));

  insert into public.notifications (user_id, message)
  values (auth.uid(), 'Deposit ₹' || round(p_amount) || ' submitted for verification');

  return jsonb_build_object('id', v_id, 'status', 'pending');
end;
$$;

-- Request Withdrawal (holds funds immediately)
create or replace function public.request_withdraw(p_amount numeric, p_upi text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_cfg public.app_config%rowtype;
  v_bal numeric;
  v_id uuid;
begin
  if auth.uid() is null then raise exception 'Unauthorized'; end if;
  select * into v_cfg from public.app_config where id = 1;
  if p_amount < v_cfg.min_wit or p_amount > v_cfg.max_wit then
    raise exception 'Withdrawal amount must be between % and %', v_cfg.min_wit, v_cfg.max_wit;
  end if;
  if position('@' in coalesce(p_upi, '')) = 0 or length(trim(p_upi)) < 5 then
    raise exception 'Valid UPI ID required';
  end if;

  select balance into v_bal from public.user_state where user_id = auth.uid() for update;
  if v_bal < p_amount then raise exception 'Insufficient balance'; end if;

  update public.user_state set balance = balance - round(p_amount, 2), updated_at = now()
    where user_id = auth.uid();

  update public.profiles set saved_upi = trim(p_upi) where id = auth.uid();

  insert into public.withdrawals (user_id, amount, upi_id, status)
  values (auth.uid(), round(p_amount, 2), trim(p_upi), 'pending')
  returning id into v_id;

  insert into public.ledger (user_id, kind, amount, note)
  values (auth.uid(), 'Withdraw pending', -round(p_amount, 2), 'UPI: ' || trim(p_upi));

  return jsonb_build_object('id', v_id, 'status', 'pending', 'balance', v_bal - round(p_amount, 2));
end;
$$;

-- Atomic Trade (uses server-authoritative trade_price)
create or replace function public.trade_coin(p_buy boolean, p_qty int)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_price numeric;
  v_state public.user_state%rowtype;
  v_total numeric;
  v_avg numeric;
begin
  if auth.uid() is null then raise exception 'Unauthorized'; end if;
  if p_qty is null or p_qty < 1 then raise exception 'Quantity must be at least 1'; end if;

  select trade_price into v_price from public.app_config where id = 1;
  select * into v_state from public.user_state where user_id = auth.uid() for update;

  if p_buy then
    v_total := round(v_price * p_qty, 2);
    if v_state.balance < v_total then raise exception 'Insufficient balance'; end if;
    update public.user_state
      set balance = balance - v_total,
          coin_qty = coin_qty + p_qty,
          coin_cost = coin_cost + v_total,
          updated_at = now()
      where user_id = auth.uid()
      returning * into v_state;
    insert into public.ledger (user_id, kind, amount, note)
      values (auth.uid(), 'Buy ' || p_qty || ' coins', -v_total, '@ ₹' || v_price);
  else
    if v_state.coin_qty < p_qty then raise exception 'Not enough coins'; end if;
    v_total := round(v_price * p_qty, 2);
    v_avg := case when v_state.coin_qty > 0 then v_state.coin_cost / v_state.coin_qty else 0 end;
    update public.user_state
      set balance = balance + v_total,
          coin_qty = coin_qty - p_qty,
          coin_cost = greatest(0, coin_cost - round(v_avg * p_qty, 2)),
          updated_at = now()
      where user_id = auth.uid()
      returning * into v_state;
    insert into public.ledger (user_id, kind, amount, note)
      values (auth.uid(), 'Sell ' || p_qty || ' coins', v_total, '@ ₹' || v_price);
  end if;

  return jsonb_build_object(
    'balance', v_state.balance,
    'coin_qty', v_state.coin_qty,
    'coin_cost', v_state.coin_cost,
    'price', v_price
  );
end;
$$;

-- Buy Plan
create or replace function public.buy_plan(p_plan_amount numeric, p_plan_name text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_cfg public.app_config%rowtype;
  v_state public.user_state%rowtype;
begin
  if auth.uid() is null then raise exception 'Unauthorized'; end if;
  select * into v_cfg from public.app_config where id = 1;
  select * into v_state from public.user_state where user_id = auth.uid() for update;

  if v_state.balance < p_plan_amount then raise exception 'Insufficient balance'; end if;
  if exists (select 1 from public.user_plans where user_id = auth.uid() and plan_amount = p_plan_amount) then
    raise exception 'This plan is already active';
  end if;

  insert into public.user_plans (user_id, plan_amount, plan_name, daily_rate, total_days)
  values (auth.uid(), p_plan_amount, p_plan_name, v_cfg.plan_daily_rate, v_cfg.plan_days);

  update public.user_state
    set balance = balance - p_plan_amount,
        scratch_extra = scratch_extra + 1,
        updated_at = now()
    where user_id = auth.uid()
    returning * into v_state;

  insert into public.ledger (user_id, kind, amount, note)
    values (auth.uid(), 'Bought ' || p_plan_name, -p_plan_amount, 'Plan activated');

  return jsonb_build_object('balance', v_state.balance, 'scratch_extra', v_state.scratch_extra);
end;
$$;

-- Admin: Check Role
create or replace function public.admin_check_role()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select public.is_admin();
$$;

-- Admin: Review Deposit
create or replace function public.admin_review_deposit(p_deposit_id uuid, p_approve boolean)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_dep public.deposits%rowtype;
  v_status text;
  v_inviter uuid;
  v_ref_bonus numeric;
  v_first_dep boolean;
begin
  if not public.is_admin() then raise exception 'Forbidden: admin only'; end if;
  select * into v_dep from public.deposits where id = p_deposit_id for update;
  if not found then raise exception 'Deposit not found'; end if;
  if v_dep.status <> 'pending' then raise exception 'Already processed'; end if;

  v_status := case when p_approve then 'approved' else 'rejected' end;
  update public.deposits
    set status = v_status, reviewed_by = auth.uid(), reviewed_at = now()
    where id = p_deposit_id;

  if p_approve then
    select not exists (select 1 from public.deposits where user_id = v_dep.user_id and status = 'approved' and id <> v_dep.id)
      into v_first_dep;

    update public.user_state set balance = balance + v_dep.amount, updated_at = now()
      where user_id = v_dep.user_id;

    insert into public.ledger (user_id, kind, amount, note)
      values (v_dep.user_id, 'Deposit approved', v_dep.amount, 'UTR: ' || v_dep.utr);

    insert into public.notifications (user_id, message)
      values (v_dep.user_id, 'Deposit ₹' || round(v_dep.amount) || ' approved!');

    if v_first_dep then
      select referred_by into v_inviter from public.profiles where id = v_dep.user_id;
      if v_inviter is not null then
        select ref_bonus into v_ref_bonus from public.app_config where id = 1;
        update public.user_state set balance = balance + v_ref_bonus, updated_at = now()
          where user_id = v_inviter;
        insert into public.ledger (user_id, kind, amount, note)
          values (v_inviter, 'Referral bonus', v_ref_bonus, 'Invited user first deposit');
      end if;
    end if;
  else
    insert into public.notifications (user_id, message)
      values (v_dep.user_id, 'Deposit ₹' || round(v_dep.amount) || ' rejected');
  end if;

  return jsonb_build_object('id', p_deposit_id, 'status', v_status);
end;
$$;

-- Admin: Review Withdrawal (refunds on reject)
create or replace function public.admin_review_withdraw(p_withdraw_id uuid, p_approve boolean)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_wit public.withdrawals%rowtype;
  v_status text;
begin
  if not public.is_admin() then raise exception 'Forbidden: admin only'; end if;
  select * into v_wit from public.withdrawals where id = p_withdraw_id for update;
  if not found then raise exception 'Withdrawal not found'; end if;
  if v_wit.status <> 'pending' then raise exception 'Already processed'; end if;

  v_status := case when p_approve then 'approved' else 'rejected' end;
  update public.withdrawals
    set status = v_status, reviewed_by = auth.uid(), reviewed_at = now()
    where id = p_withdraw_id;

  if p_approve then
    insert into public.ledger (user_id, kind, amount, note)
      values (v_wit.user_id, 'Withdraw approved', 0, 'Paid to ' || v_wit.upi_id);
    insert into public.notifications (user_id, message)
      values (v_wit.user_id, 'Withdrawal ₹' || round(v_wit.amount) || ' approved!');
  else
    update public.user_state set balance = balance + v_wit.amount, updated_at = now()
      where user_id = v_wit.user_id;
    insert into public.ledger (user_id, kind, amount, note)
      values (v_wit.user_id, 'Withdraw refunded', v_wit.amount, 'Request rejected');
    insert into public.notifications (user_id, message)
      values (v_wit.user_id, 'Withdrawal ₹' || round(v_wit.amount) || ' rejected and refunded');
  end if;

  return jsonb_build_object('id', p_withdraw_id, 'status', v_status);
end;
$$;

-- Admin: Update Config
create or replace function public.admin_update_config(
  p_upi_id text,
  p_trade_price numeric,
  p_ref_bonus numeric,
  p_plan_daily_rate numeric,
  p_plan_days int,
  p_min_dep numeric,
  p_max_dep numeric,
  p_min_wit numeric,
  p_max_wit numeric,
  p_support_tg text
)
returns public.app_config
language plpgsql
security definer
set search_path = public
as $$
declare
  v_row public.app_config%rowtype;
begin
  if not public.is_admin() then raise exception 'Forbidden: admin only'; end if;
  update public.app_config set
    upi_id = trim(p_upi_id),
    trade_price = round(p_trade_price, 2),
    ref_bonus = round(p_ref_bonus, 2),
    plan_daily_rate = p_plan_daily_rate,
    plan_days = p_plan_days,
    min_dep = round(p_min_dep, 2),
    max_dep = round(p_max_dep, 2),
    min_wit = round(p_min_wit, 2),
    max_wit = round(p_max_wit, 2),
    support_tg = trim(p_support_tg),
    updated_at = now()
  where id = 1
  returning * into v_row;
  return v_row;
end;
$$;

-- Claim Scratch Card (uses India IST date)
drop function if exists public.claim_scratch();
create or replace function public.claim_scratch()
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_uid uuid := auth.uid();
  v_today date := (now() at time zone 'Asia/Kolkata')::date;
  v_state public.user_state%rowtype;
  v_has_daily boolean;
  v_used int;
  v_reward int;
  v_next_extra int;
begin
  if v_uid is null then raise exception 'Unauthorized'; end if;
  select * into v_state from public.user_state where user_id = v_uid for update;
  if not found then raise exception 'Wallet not found'; end if;

  v_has_daily := (v_state.scratch_day is distinct from v_today);
  if not v_has_daily and v_state.scratch_extra <= 0 then
    raise exception 'No scratch cards left today';
  end if;

  v_used := case when v_state.scratch_day = v_today then v_state.scratch_used_today else 0 end;
  v_reward := case when v_used = 0 then 50 else 49 end;
  v_next_extra := case when v_has_daily then v_state.scratch_extra else greatest(0, v_state.scratch_extra - 1) end;

  update public.user_state
    set balance = balance + v_reward,
        scratch_day = v_today,
        scratch_extra = v_next_extra,
        scratch_used_today = v_used + 1,
        updated_at = now()
    where user_id = v_uid
    returning * into v_state;

  insert into public.ledger (user_id, kind, amount, note)
    values (v_uid, 'Scratch reward', v_reward, 'Card #' || (v_used + 1));

  insert into public.notifications (user_id, message)
    values (v_uid, 'You won ₹' || v_reward || ' from a scratch card!');

  return jsonb_build_object(
    'reward', v_reward,
    'balance', v_state.balance,
    'scratch_extra', v_state.scratch_extra,
    'scratch_day', v_state.scratch_day,
    'scratch_used_today', v_state.scratch_used_today
  );
end;
$$;

-- Accrue plan earnings for current user (idempotent, strictly India IST calendar day)
drop function if exists public.accrue_my_plan_earnings();
create or replace function public.accrue_my_plan_earnings()
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_uid uuid := auth.uid();
  v_today date := (now() at time zone 'Asia/Kolkata')::date;
  v_plan record;
  v_days_passed int;
  v_target int;
  v_diff int;
  v_earned numeric;
  v_total_bonus numeric := 0;
begin
  if v_uid is null then raise exception 'Unauthorized'; end if;

  for v_plan in
    select * from public.user_plans
    where user_id = v_uid and days_credited < total_days
    for update
  loop
    v_days_passed := greatest(0, v_today - (v_plan.started_at at time zone 'Asia/Kolkata')::date);
    v_target := least(v_plan.total_days, v_days_passed);
    if v_target > v_plan.days_credited then
      v_diff := v_target - v_plan.days_credited;
      v_earned := round(v_diff * v_plan.plan_amount * v_plan.daily_rate);
      update public.user_plans
        set days_credited = v_target
        where id = v_plan.id;
      if v_earned > 0 then
        v_total_bonus := v_total_bonus + v_earned;
        insert into public.ledger (user_id, kind, amount, note)
          values (v_uid, 'Daily return (' || v_plan.plan_name || ')', v_earned, v_diff || ' day(s) @ ' || round(v_plan.daily_rate * 100) || '%');
        insert into public.notifications (user_id, message)
          values (v_uid, v_plan.plan_name || ' daily income ₹' || round(v_earned) || ' credited!');
      end if;
    end if;
  end loop;

  if v_total_bonus > 0 then
    update public.user_state
      set balance = balance + v_total_bonus, updated_at = now()
      where user_id = v_uid;
  end if;

  return jsonb_build_object('credited', v_total_bonus, 'ist_date', v_today);
end;
$$;

-- Accrue plan earnings for ALL users (called by pg_cron at 18:30 UTC = 00:00 IST daily)
drop function if exists public.accrue_all_plan_earnings();
create or replace function public.accrue_all_plan_earnings()
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_today date := (now() at time zone 'Asia/Kolkata')::date;
  v_plan record;
  v_days_passed int;
  v_target int;
  v_diff int;
  v_earned numeric;
  v_users_credited int := 0;
  v_total_paid numeric := 0;
begin
  -- Restrict manual invocation to service_role/postgres cron or admins
  if auth.role() not in ('service_role') and current_user <> 'postgres' and not coalesce(public.is_admin(), false) then
    raise exception 'Forbidden';
  end if;

  for v_plan in
    select * from public.user_plans
    where days_credited < total_days
    for update
  loop
    v_days_passed := greatest(0, v_today - (v_plan.started_at at time zone 'Asia/Kolkata')::date);
    v_target := least(v_plan.total_days, v_days_passed);
    if v_target > v_plan.days_credited then
      v_diff := v_target - v_plan.days_credited;
      v_earned := round(v_diff * v_plan.plan_amount * v_plan.daily_rate);
      update public.user_plans
        set days_credited = v_target
        where id = v_plan.id;
      if v_earned > 0 then
        update public.user_state
          set balance = balance + v_earned, updated_at = now()
          where user_id = v_plan.user_id;
        insert into public.ledger (user_id, kind, amount, note)
          values (v_plan.user_id, 'Daily return (' || v_plan.plan_name || ')', v_earned, v_diff || ' day(s) @ ' || round(v_plan.daily_rate * 100) || '%');
        insert into public.notifications (user_id, message)
          values (v_plan.user_id, v_plan.plan_name || ' daily income ₹' || round(v_earned) || ' credited!');
        v_users_credited := v_users_credited + 1;
        v_total_paid := v_total_paid + v_earned;
      end if;
    end if;
  end loop;

  return jsonb_build_object('plans_credited', v_users_credited, 'total_paid', v_total_paid, 'ist_date', v_today);
end;
$$;

-- Admin: Overview totals (total users + active plans)
drop function if exists public.admin_get_overview();
create or replace function public.admin_get_overview()
returns jsonb
language plpgsql
stable
security definer
set search_path = public
as $$
begin
  if not public.is_admin() then raise exception 'Forbidden: admin only'; end if;
  return jsonb_build_object(
    'total_users', (select count(*)::int from public.profiles),
    'active_plans', (select count(*)::int from public.user_plans where days_credited < total_days)
  );
end;
$$;

-- Optional: Auto-schedule daily payout at 12:00 AM IST (18:30 UTC) if pg_cron is enabled
do $$
begin
  create extension if not exists pg_cron;
  perform cron.unschedule(jobid) from cron.job where jobname = 'coimax_daily_ist_payout';
  perform cron.schedule(
    'coimax_daily_ist_payout',
    '30 18 * * *',
    $job$select public.accrue_all_plan_earnings();$job$
  );
exception
  when others then
    -- pg_cron may not be enabled on this project; app still auto-credits via accrue_my_plan_earnings()
    null;
end $$;

-- To promote your own account to admin after signing up, run:
-- update public.profiles set role = 'admin' where email = 'your-admin-email@example.com';
