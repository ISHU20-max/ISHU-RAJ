create or replace function public.notify_admins_on_deposit()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  v_name text := 'Member';
  v_uid text := '';
  v_admin record;
begin
  select coalesce(nullif(trim(name), ''), 'Member'), coalesce(uid, '')
    into v_name, v_uid
  from public.profiles
  where id = new.user_id;

  for v_admin in
    select id from public.profiles where role = 'admin'
  loop
    insert into public.notifications (user_id, message)
    values (
      v_admin.id,
      'New Deposit ₹' || round(new.amount)::text || ' from ' || v_name ||
      case when v_uid <> '' then ' (' || v_uid || ')' else '' end ||
      ' · UTR: ' || coalesce(new.utr, '')
    );
  end loop;

  return new;
end;
$$;

drop trigger if exists trg_notify_admins_deposit on public.deposits;
create trigger trg_notify_admins_deposit
  after insert on public.deposits
  for each row
  execute function public.notify_admins_on_deposit();

create or replace function public.notify_admins_on_withdrawal()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  v_name text := 'Member';
  v_uid text := '';
  v_admin record;
begin
  select coalesce(nullif(trim(name), ''), 'Member'), coalesce(uid, '')
    into v_name, v_uid
  from public.profiles
  where id = new.user_id;

  for v_admin in
    select id from public.profiles where role = 'admin'
  loop
    insert into public.notifications (user_id, message)
    values (
      v_admin.id,
      'New Withdrawal ₹' || round(new.amount)::text || ' from ' || v_name ||
      case when v_uid <> '' then ' (' || v_uid || ')' else '' end ||
      ' · UPI: ' || coalesce(new.upi_id, '')
    );
  end loop;

  if not exists (select 1 from public.profiles where id = new.user_id and role = 'admin') then
    insert into public.notifications (user_id, message)
    values (
      new.user_id,
      'Withdrawal ₹' || round(new.amount)::text || ' request submitted · UPI: ' || coalesce(new.upi_id, '')
    );
  end if;

  return new;
end;
$$;

drop trigger if exists trg_notify_admins_withdrawal on public.withdrawals;
create trigger trg_notify_admins_withdrawal
  after insert on public.withdrawals
  for each row
  execute function public.notify_admins_on_withdrawal();

create or replace function public.notify_admins_on_gateway_order()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  v_name text := 'Member';
  v_uid text := '';
  v_admin record;
begin
  if new.kind <> 'payin' then
    return new;
  end if;

  select coalesce(nullif(trim(name), ''), 'Member'), coalesce(uid, '')
    into v_name, v_uid
  from public.profiles
  where id = new.user_id;

  for v_admin in
    select id from public.profiles where role = 'admin'
  loop
    insert into public.notifications (user_id, message)
    values (
      v_admin.id,
      'Online Deposit ₹' || round(new.amount)::text || ' started by ' || v_name ||
      case when v_uid <> '' then ' (' || v_uid || ')' else '' end ||
      ' · Ref: ' || coalesce(new.order_ref, '')
    );
  end loop;

  return new;
end;
$$;

create or replace function public.notify_admins_on_gateway_webhook()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  v_name text := 'Member';
  v_uid text := '';
  v_status text := '';
  v_admin record;
begin
  if new.kind <> 'payin' then
    return new;
  end if;
  if coalesce(new.raw_status, '') not like 'wh_%' then
    return new;
  end if;
  if new.raw_status is not distinct from old.raw_status then
    return new;
  end if;

  v_status := coalesce(nullif(trim(replace(new.raw_status, 'wh_', '')), ''), 'updated');

  select coalesce(nullif(trim(name), ''), 'Member'), coalesce(uid, '')
    into v_name, v_uid
  from public.profiles
  where id = new.user_id;

  for v_admin in
    select id from public.profiles where role = 'admin'
  loop
    insert into public.notifications (user_id, message)
    values (
      v_admin.id,
      'Online Deposit ₹' || round(new.amount)::text || ' update (' || v_status || ') by ' || v_name ||
      case when v_uid <> '' then ' (' || v_uid || ')' else '' end ||
      ' · Ref: ' || coalesce(new.order_ref, '')
    );
  end loop;

  return new;
end;
$$;

do $$
begin
  if to_regclass('public.payment_gateway_orders') is not null then
    drop trigger if exists trg_notify_admins_gateway_order on public.payment_gateway_orders;
    create trigger trg_notify_admins_gateway_order
      after insert on public.payment_gateway_orders
      for each row
      execute function public.notify_admins_on_gateway_order();

    drop trigger if exists trg_notify_admins_gateway_webhook on public.payment_gateway_orders;
    create trigger trg_notify_admins_gateway_webhook
      after update of raw_status on public.payment_gateway_orders
      for each row
      execute function public.notify_admins_on_gateway_webhook();
  end if;
end;
$$;
