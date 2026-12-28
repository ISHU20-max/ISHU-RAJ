alter table public.app_config add column if not exists deposit_mode text not null default 'manual';
alter table public.app_config add column if not exists withdraw_mode text not null default 'manual';
alter table public.app_config add column if not exists popup_mode text not null default 'auto';
alter table public.app_config add column if not exists notify_mode text not null default 'auto';
alter table public.app_config add column if not exists web_portal_url text not null default '';
alter table public.app_config add column if not exists popup_image_ratio text not null default '16:9';

insert into storage.buckets (id, name, public)
values ('coimax-media', 'coimax-media', true)
on conflict (id) do update set public = true;

drop policy if exists "coimax_media_read" on storage.objects;
create policy "coimax_media_read" on storage.objects
for select using (bucket_id = 'coimax-media');

drop policy if exists "coimax_media_admin_write" on storage.objects;
create policy "coimax_media_admin_write" on storage.objects
for insert with check (bucket_id = 'coimax-media' and public.is_admin());

drop policy if exists "coimax_media_admin_update" on storage.objects;
create policy "coimax_media_admin_update" on storage.objects
for update using (bucket_id = 'coimax-media' and public.is_admin());

drop policy if exists "coimax_media_admin_delete" on storage.objects;
create policy "coimax_media_admin_delete" on storage.objects
for delete using (bucket_id = 'coimax-media' and public.is_admin());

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
  v_reward := floor(random() * 50 + 1)::int;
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
