-- =====================================================================
-- Coimax v2.0 Non-Destructive Supabase Upgrade SQL
-- Run ONCE in Supabase Dashboard -> SQL Editor (SAFE: NO DROP TABLE!)
-- =====================================================================

-- 1. Expand app_config for full admin customization, popup, trade & payout controls
alter table public.app_config add column if not exists app_name text not null default 'Coimax';
alter table public.app_config add column if not exists app_logo_url text not null default '';
alter table public.app_config add column if not exists trade_mode text not null default 'auto';
alter table public.app_config add column if not exists popup_enabled boolean not null default false;
alter table public.app_config add column if not exists popup_title text not null default 'Welcome to Coimax!';
alter table public.app_config add column if not exists popup_message text not null default 'Explore new Invest & VIP plans today.';
alter table public.app_config add column if not exists popup_image_url text not null default '';
alter table public.app_config add column if not exists popup_seconds int not null default 8;
alter table public.app_config add column if not exists popup_expires_at timestamptz;
alter table public.app_config add column if not exists payout_mode text not null default 'auto';
alter table public.app_config add column if not exists payout_hour_ist int not null default 0;
alter table public.app_config add column if not exists payout_minute_ist int not null default 0;

-- Relax old limits so Admin can set 0.1% -> unlimited% rate and seconds -> years duration
alter table public.app_config drop constraint if exists app_config_plan_daily_rate_check;
alter table public.app_config drop constraint if exists app_config_plan_days_check;
alter table public.app_config alter column plan_daily_rate type numeric;

-- 2. Expand profiles, notifications, ledger, and user_plans
alter table public.profiles add column if not exists referral_rewarded boolean not null default false;
alter table public.profiles add column if not exists referral_rewarded_at timestamptz;
alter table public.notifications add column if not exists is_read boolean not null default false;
alter table public.ledger add column if not exists status text not null default '';
alter table public.user_plans add column if not exists plan_id text not null default '';
alter table public.user_plans add column if not exists category text not null default 'invest';
alter table public.user_plans add column if not exists duration_value int not null default 15;
alter table public.user_plans add column if not exists duration_unit text not null default 'day';
alter table public.user_plans add column if not exists duration_seconds bigint not null default 1296000;
alter table public.user_plans add column if not exists image_url text not null default '';
alter table public.user_plans alter column daily_rate type numeric;
-- Allow user to buy both ₹1,000 Invest Gold and ₹1,000 VIP 1
alter table public.user_plans drop constraint if exists user_plans_user_id_plan_amount_key;

-- 3. Dynamic Plans Catalog (Invest ₹300–₹1000K + VIP ₹1K 1-day–₹100K)
create table if not exists public.plans (
  id text primary key,
  category text not null default 'invest',
  amount numeric not null,
  name text not null,
  daily_rate numeric not null default 0.02,
  duration_value int not null default 15,
  duration_unit text not null default 'day',
  duration_seconds bigint not null default 1296000,
  image_url text not null default '',
  is_gold boolean not null default false,
  sort_order int not null default 0,
  is_active boolean not null default true,
  created_at timestamptz not null default now()
);

alter table public.plans enable row level security;
drop policy if exists "plans_read_all" on public.plans;
create policy "plans_read_all" on public.plans for select using (true);

insert into public.plans (id, category, amount, name, daily_rate, duration_value, duration_unit, duration_seconds, is_gold, sort_order) values
  ('inv_300', 'invest', 300, 'Bronze', 0.02, 15, 'day', 1296000, false, 1),
  ('inv_500', 'invest', 500, 'Silver', 0.02, 15, 'day', 1296000, false, 2),
  ('inv_1000', 'invest', 1000, 'Gold', 0.02, 15, 'day', 1296000, false, 3),
  ('inv_2000', 'invest', 2000, 'Platinum', 0.025, 15, 'day', 1296000, true, 4),
  ('inv_5000', 'invest', 5000, 'Diamond', 0.025, 15, 'day', 1296000, true, 5),
  ('inv_10000', 'invest', 10000, 'Crown', 0.03, 15, 'day', 1296000, true, 6),
  ('inv_20000', 'invest', 20000, 'Royal', 0.03, 20, 'day', 1728000, true, 7),
  ('inv_50000', 'invest', 50000, 'Titan', 0.035, 20, 'day', 1728000, true, 8),
  ('inv_100000', 'invest', 100000, 'Apex', 0.04, 25, 'day', 2160000, true, 9),
  ('inv_200000', 'invest', 200000, 'Empire', 0.045, 25, 'day', 2160000, true, 10),
  ('inv_500000', 'invest', 500000, 'Legacy', 0.05, 30, 'day', 2592000, true, 11),
  ('inv_1000000', 'invest', 1000000, 'Infinity', 0.06, 30, 'day', 2592000, true, 12),
  ('vip_1000', 'vip', 1000, 'VIP 1', 0.05, 1, 'day', 86400, true, 21),
  ('vip_3000', 'vip', 3000, 'VIP 2', 0.06, 2, 'day', 172800, true, 22),
  ('vip_7000', 'vip', 7000, 'VIP 3', 0.07, 3, 'day', 259200, true, 23),
  ('vip_15000', 'vip', 15000, 'VIP 4', 0.08, 5, 'day', 432000, true, 24),
  ('vip_30000', 'vip', 30000, 'VIP 5', 0.09, 7, 'day', 604800, true, 25),
  ('vip_60000', 'vip', 60000, 'VIP 6', 0.10, 10, 'day', 864000, true, 26),
  ('vip_100000', 'vip', 100000, 'VIP Max', 0.12, 15, 'day', 1296000, true, 27)
on conflict (id) do nothing;

-- 4. Referral Events Table (inviter sees count + usernames + UIDs + rewards)
create table if not exists public.referral_events (
  id uuid primary key default gen_random_uuid(),
  inviter_id uuid not null references public.profiles(id) on delete cascade,
  referred_user_id uuid not null unique references public.profiles(id) on delete cascade,
  referred_name text not null default 'Member',
  referred_uid text not null default '',
  rewarded boolean not null default false,
  reward_amount numeric not null default 0,
  created_at timestamptz not null default now()
);

alter table public.referral_events enable row level security;
drop policy if exists "ref_events_read_own" on public.referral_events;
create policy "ref_events_read_own" on public.referral_events for select using (inviter_id = auth.uid() or public.is_admin());

-- Backfill existing referred users into referral_events (safe on re-run)
insert into public.referral_events (inviter_id, referred_user_id, referred_name, referred_uid, rewarded, reward_amount)
select p.referred_by, p.id, coalesce(p.name, 'Member'), coalesce(p.uid, ''), coalesce(p.referral_rewarded, false), 0
from public.profiles p
where p.referred_by is not null
on conflict (referred_user_id) do nothing;

-- 5. Allow admin to read all profiles, states, plans for Users tab & real UID display
drop policy if exists "profiles_read_admin" on public.profiles;
create policy "profiles_read_admin" on public.profiles for select using (id = auth.uid() or public.is_admin());

drop policy if exists "state_read_admin" on public.user_state;
create policy "state_read_admin" on public.user_state for select using (user_id = auth.uid() or public.is_admin());

drop policy if exists "user_plans_read_admin" on public.user_plans;
create policy "user_plans_read_admin" on public.user_plans for select using (user_id = auth.uid() or public.is_admin());

-- 6. Updated handle_new_user trigger: creates referral_events entry on signup too
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  v_uid text;
  v_ref text;
  v_name text;
  v_inviter uuid;
begin
  v_uid := 'CMX' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 8));
  v_ref := 'RF' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 6));
  v_name := coalesce(nullif(trim(new.raw_user_meta_data->>'name'), ''), 'Coimax User');

  if coalesce(new.raw_user_meta_data->>'ref_code', '') <> '' then
    select id into v_inviter from public.profiles
      where referral_code = upper(trim(new.raw_user_meta_data->>'ref_code'))
      limit 1;
  end if;

  insert into public.profiles (id, uid, name, email, phone, referral_code, referred_by)
  values (new.id, v_uid, v_name, new.email, new.phone, v_ref, v_inviter)
  on conflict (id) do nothing;

  insert into public.user_state (user_id, balance, coin_qty, coin_cost)
  values (new.id, 0, 0, 0)
  on conflict (user_id) do nothing;

  if v_inviter is not null then
    insert into public.referral_events (inviter_id, referred_user_id, referred_name, referred_uid, rewarded, reward_amount)
    values (v_inviter, new.id, v_name, v_uid, false, 0)
    on conflict (referred_user_id) do nothing;

    insert into public.notifications (user_id, message, is_read)
    values (v_inviter, v_name || ' joined using your referral code! Reward unlocks on their first plan purchase.', false);
  end if;

  insert into public.notifications (user_id, message, is_read)
  values (new.id, 'Welcome to Coimax, ' || v_name || '!', false);

  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_user();

-- 7. Upgraded buy_plan RPC: supports custom plans + triggers referral bonus on FIRST plan buy
drop function if exists public.buy_plan(numeric, text);
create or replace function public.buy_plan(p_plan_amount numeric, p_plan_name text)
returns jsonb language plpgsql security definer set search_path = public as $$
declare
  v_uid uuid := auth.uid();
  v_bal numeric;
  v_plan public.plans%rowtype;
  v_cfg public.app_config%rowtype;
  v_prof public.profiles%rowtype;
  v_rate numeric;
  v_dur_val int;
  v_dur_unit text;
  v_dur_sec bigint;
  v_cat text;
  v_img text;
begin
  if v_uid is null then raise exception 'Unauthorized'; end if;
  select * into v_cfg from public.app_config where id = 1;
  select * into v_plan from public.plans where amount = p_plan_amount and lower(name) = lower(p_plan_name) limit 1;
  v_rate := coalesce(v_plan.daily_rate, v_cfg.plan_daily_rate, 0.02);
  v_dur_val := coalesce(v_plan.duration_value, v_cfg.plan_days, 15);
  v_dur_unit := coalesce(v_plan.duration_unit, 'day');
  v_dur_sec := coalesce(v_plan.duration_seconds, v_dur_val * 86400);
  v_cat := coalesce(v_plan.category, 'invest');
  v_img := coalesce(v_plan.image_url, '');

  if exists (select 1 from public.user_plans where user_id = v_uid and plan_amount = p_plan_amount and lower(plan_name) = lower(p_plan_name)) then
    raise exception 'This plan is already active.';
  end if;

  select balance into v_bal from public.user_state where user_id = v_uid for update;
  if v_bal is null or v_bal < p_plan_amount then
    raise exception 'Insufficient balance.';
  end if;

  update public.user_state
    set balance = balance - p_plan_amount,
        scratch_extra = scratch_extra + 1
    where user_id = v_uid;

  insert into public.user_plans (
    user_id, plan_id, category, plan_amount, plan_name, daily_rate,
    total_days, days_credited, duration_value, duration_unit, duration_seconds, image_url
  ) values (
    v_uid, coalesce(v_plan.id, ''), v_cat, p_plan_amount, p_plan_name, v_rate,
    v_dur_val, 0, v_dur_val, v_dur_unit, v_dur_sec, v_img
  );

  insert into public.ledger (user_id, kind, amount, note, status)
  values (v_uid, 'Bought ' || p_plan_name, -p_plan_amount, v_dur_val || ' ' || v_dur_unit || ' · ' || round(v_rate * 100, 1) || '%', 'approved');

  insert into public.notifications (user_id, message, is_read)
  values (v_uid, p_plan_name || ' (₹' || round(p_plan_amount) || ') activated! +1 bonus scratch card.', false);

  -- Referral reward on referee's first plan purchase
  select * into v_prof from public.profiles where id = v_uid;
  if v_prof.referred_by is not null and coalesce(v_prof.referral_rewarded, false) = false then
    update public.profiles set referral_rewarded = true, referral_rewarded_at = now() where id = v_uid;
    update public.user_state set balance = balance + coalesce(v_cfg.ref_bonus, 50) where user_id = v_prof.referred_by;

    insert into public.referral_events (inviter_id, referred_user_id, referred_name, referred_uid, rewarded, reward_amount)
    values (v_prof.referred_by, v_uid, coalesce(v_prof.name, 'Member'), coalesce(v_prof.uid, ''), true, coalesce(v_cfg.ref_bonus, 50))
    on conflict (referred_user_id) do update
      set rewarded = true, reward_amount = coalesce(v_cfg.ref_bonus, 50);

    insert into public.ledger (user_id, kind, amount, note, status)
    values (v_prof.referred_by, 'Referral bonus', coalesce(v_cfg.ref_bonus, 50), 'From ' || coalesce(v_prof.name, 'Member') || ' (' || coalesce(v_prof.uid, '') || ')', 'approved');

    insert into public.notifications (user_id, message, is_read)
    values (v_prof.referred_by, 'You earned ₹' || round(coalesce(v_cfg.ref_bonus, 50)) || ' referral bonus from ' || coalesce(v_prof.name, 'Member') || '!', false);
  end if;

  return jsonb_build_object('ok', true);
end; $$;

-- 8. Upgraded income accrual RPCs (supports seconds -> years + auto/manual payout mode)
drop function if exists public.accrue_my_plan_earnings();
create or replace function public.accrue_my_plan_earnings()
returns jsonb language plpgsql security definer set search_path = public as $$
declare
  v_uid uuid := auth.uid();
  v_cfg public.app_config%rowtype;
  v_today date := (now() at time zone 'Asia/Kolkata')::date;
  v_plan record;
  v_unit text;
  v_unit_sec numeric;
  v_cycles int;
  v_target int;
  v_diff int;
  v_earned numeric;
  v_total_bonus numeric := 0;
begin
  if v_uid is null then raise exception 'Unauthorized'; end if;
  select * into v_cfg from public.app_config where id = 1;
  if coalesce(v_cfg.payout_mode, 'auto') = 'manual' then
    return jsonb_build_object('credited', 0, 'mode', 'manual');
  end if;

  for v_plan in
    select * from public.user_plans
    where user_id = v_uid and days_credited < total_days
    for update
  loop
    v_unit := lower(coalesce(v_plan.duration_unit, 'day'));
    if v_unit = 'day' then
      v_cycles := greatest(0, v_today - (v_plan.started_at at time zone 'Asia/Kolkata')::date);
    else
      v_unit_sec := case v_unit
        when 'second' then 1
        when 'minute' then 60
        when 'hour' then 3600
        when 'month' then 2592000
        when 'year' then 31536000
        else 86400
      end;
      v_cycles := greatest(0, floor(extract(epoch from (now() - v_plan.started_at)) / v_unit_sec)::int);
    end if;
    v_target := least(v_plan.total_days, v_cycles);
    if v_target > v_plan.days_credited then
      v_diff := v_target - v_plan.days_credited;
      v_earned := round(v_diff * v_plan.plan_amount * v_plan.daily_rate, 2);
      update public.user_plans set days_credited = v_target where id = v_plan.id;
      if v_earned > 0 then
        v_total_bonus := v_total_bonus + v_earned;
        insert into public.ledger (user_id, kind, amount, note, status)
          values (v_uid, 'Plan return (' || v_plan.plan_name || ')', v_earned, v_diff || ' ' || v_unit || '(s) @ ' || round(v_plan.daily_rate * 100, 1) || '%', 'approved');
        insert into public.notifications (user_id, message, is_read)
          values (v_uid, v_plan.plan_name || ' income ₹' || round(v_earned) || ' credited!', false);
      end if;
    end if;
  end loop;

  if v_total_bonus > 0 then
    update public.user_state set balance = balance + v_total_bonus, updated_at = now() where user_id = v_uid;
  end if;

  return jsonb_build_object('credited', v_total_bonus, 'ist_date', v_today);
end; $$;

drop function if exists public.accrue_all_plan_earnings();
create or replace function public.accrue_all_plan_earnings()
returns jsonb language plpgsql security definer set search_path = public as $$
declare
  v_today date := (now() at time zone 'Asia/Kolkata')::date;
  v_plan record;
  v_unit text;
  v_unit_sec numeric;
  v_cycles int;
  v_target int;
  v_diff int;
  v_earned numeric;
  v_users_credited int := 0;
  v_total_paid numeric := 0;
begin
  if auth.role() not in ('service_role') and current_user <> 'postgres' and not coalesce(public.is_admin(), false) then
    raise exception 'Forbidden';
  end if;

  for v_plan in
    select * from public.user_plans
    where days_credited < total_days
    for update
  loop
    v_unit := lower(coalesce(v_plan.duration_unit, 'day'));
    if v_unit = 'day' then
      v_cycles := greatest(0, v_today - (v_plan.started_at at time zone 'Asia/Kolkata')::date);
    else
      v_unit_sec := case v_unit
        when 'second' then 1
        when 'minute' then 60
        when 'hour' then 3600
        when 'month' then 2592000
        when 'year' then 31536000
        else 86400
      end;
      v_cycles := greatest(0, floor(extract(epoch from (now() - v_plan.started_at)) / v_unit_sec)::int);
    end if;
    v_target := least(v_plan.total_days, v_cycles);
    if v_target > v_plan.days_credited then
      v_diff := v_target - v_plan.days_credited;
      v_earned := round(v_diff * v_plan.plan_amount * v_plan.daily_rate, 2);
      update public.user_plans set days_credited = v_target where id = v_plan.id;
      if v_earned > 0 then
        update public.user_state set balance = balance + v_earned, updated_at = now() where user_id = v_plan.user_id;
        insert into public.ledger (user_id, kind, amount, note, status)
          values (v_plan.user_id, 'Plan return (' || v_plan.plan_name || ')', v_earned, v_diff || ' ' || v_unit || '(s) @ ' || round(v_plan.daily_rate * 100, 1) || '%', 'approved');
        insert into public.notifications (user_id, message, is_read)
          values (v_plan.user_id, v_plan.plan_name || ' income ₹' || round(v_earned) || ' credited!', false);
        v_users_credited := v_users_credited + 1;
        v_total_paid := v_total_paid + v_earned;
      end if;
    end if;
  end loop;

  return jsonb_build_object('plans_credited', v_users_credited, 'total_paid', v_total_paid, 'ist_date', v_today);
end; $$;

-- 9. Mark notifications read + Get my referrals
drop function if exists public.mark_all_notifications_read();
create or replace function public.mark_all_notifications_read()
returns void language plpgsql security definer set search_path = public as $$
begin
  update public.notifications set is_read = true where user_id = auth.uid();
end; $$;

drop function if exists public.get_my_referrals();
create or replace function public.get_my_referrals()
returns table (
  id uuid, referred_name text, referred_uid text, rewarded boolean, reward_amount numeric, created_at timestamptz
) language plpgsql stable security definer set search_path = public as $$
begin
  return query
    select r.id, r.referred_name, r.referred_uid, r.rewarded, r.reward_amount, r.created_at
    from public.referral_events r
    where r.inviter_id = auth.uid()
    order by r.created_at desc;
end; $$;

-- 10. Admin RPCs: Upsert/Delete Plan, Broadcast Notification, Update Config v2
drop function if exists public.admin_upsert_plan(text, text, numeric, text, numeric, int, text, bigint, text, boolean, int, boolean);
create or replace function public.admin_upsert_plan(
  p_id text, p_category text, p_amount numeric, p_name text, p_daily_rate numeric,
  p_duration_value int, p_duration_unit text, p_duration_seconds bigint,
  p_image_url text, p_is_gold boolean, p_sort_order int, p_is_active boolean
) returns public.plans language plpgsql security definer set search_path = public as $$
declare v_row public.plans;
begin
  if not public.is_admin() then raise exception 'Forbidden: admin only'; end if;
  insert into public.plans (id, category, amount, name, daily_rate, duration_value, duration_unit, duration_seconds, image_url, is_gold, sort_order, is_active)
  values (p_id, p_category, p_amount, p_name, p_daily_rate, p_duration_value, p_duration_unit, p_duration_seconds, p_image_url, p_is_gold, p_sort_order, p_is_active)
  on conflict (id) do update set
    category = excluded.category,
    amount = excluded.amount,
    name = excluded.name,
    daily_rate = excluded.daily_rate,
    duration_value = excluded.duration_value,
    duration_unit = excluded.duration_unit,
    duration_seconds = excluded.duration_seconds,
    image_url = excluded.image_url,
    is_gold = excluded.is_gold,
    sort_order = excluded.sort_order,
    is_active = excluded.is_active
  returning * into v_row;
  return v_row;
end; $$;

drop function if exists public.admin_delete_plan(text);
create or replace function public.admin_delete_plan(p_id text)
returns void language plpgsql security definer set search_path = public as $$
begin
  if not public.is_admin() then raise exception 'Forbidden: admin only'; end if;
  delete from public.plans where id = p_id;
end; $$;

drop function if exists public.admin_broadcast_notification(text);
create or replace function public.admin_broadcast_notification(p_message text)
returns jsonb language plpgsql security definer set search_path = public as $$
declare v_count int;
begin
  if not public.is_admin() then raise exception 'Forbidden: admin only'; end if;
  insert into public.notifications (user_id, message, is_read)
  select id, p_message, false from public.profiles;
  get diagnostics v_count = row_count;
  return jsonb_build_object('sent', v_count);
end; $$;

drop function if exists public.admin_update_config_v2(text, text, text, numeric, text, numeric, numeric, int, numeric, numeric, numeric, numeric, text, boolean, text, text, text, int, timestamptz, text, int, int);
create or replace function public.admin_update_config_v2(
  p_upi_id text, p_app_name text, p_app_logo_url text, p_trade_price numeric, p_trade_mode text,
  p_ref_bonus numeric, p_plan_daily_rate numeric, p_plan_days int,
  p_min_dep numeric, p_max_dep numeric, p_min_wit numeric, p_max_wit numeric, p_support_tg text,
  p_popup_enabled boolean, p_popup_title text, p_popup_message text, p_popup_image_url text,
  p_popup_seconds int, p_popup_expires_at timestamptz,
  p_payout_mode text, p_payout_hour_ist int, p_payout_minute_ist int
) returns public.app_config language plpgsql security definer set search_path = public as $$
declare v_cfg public.app_config;
begin
  if not public.is_admin() then raise exception 'Forbidden: admin only'; end if;
  update public.app_config set
    upi_id = p_upi_id,
    app_name = p_app_name,
    app_logo_url = p_app_logo_url,
    trade_price = p_trade_price,
    trade_mode = p_trade_mode,
    ref_bonus = p_ref_bonus,
    plan_daily_rate = p_plan_daily_rate,
    plan_days = p_plan_days,
    min_dep = p_min_dep,
    max_dep = p_max_dep,
    min_wit = p_min_wit,
    max_wit = p_max_wit,
    support_tg = p_support_tg,
    popup_enabled = p_popup_enabled,
    popup_title = p_popup_title,
    popup_message = p_popup_message,
    popup_image_url = p_popup_image_url,
    popup_seconds = p_popup_seconds,
    popup_expires_at = p_popup_expires_at,
    payout_mode = p_payout_mode,
    payout_hour_ist = p_payout_hour_ist,
    payout_minute_ist = p_payout_minute_ist
  where id = 1
  returning * into v_cfg;
  return v_cfg;
end; $$;
