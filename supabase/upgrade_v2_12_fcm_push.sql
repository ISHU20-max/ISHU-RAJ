create table if not exists public.admin_push_tokens (
  token text primary key,
  user_id uuid not null references public.profiles(id) on delete cascade,
  platform text not null default 'android' check (platform in ('android', 'web')),
  updated_at timestamptz not null default now()
);

create index if not exists idx_admin_push_tokens_user_id on public.admin_push_tokens(user_id);

alter table public.admin_push_tokens enable row level security;
revoke all on table public.admin_push_tokens from anon, authenticated;

create or replace function public.register_admin_push_token(
  p_token text,
  p_platform text default 'android'
)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_token text := trim(coalesce(p_token, ''));
  v_platform text := case when lower(trim(coalesce(p_platform, ''))) = 'web' then 'web' else 'android' end;
begin
  if auth.uid() is null or not public.is_admin() then
    return;
  end if;
  if length(v_token) < 20 then
    return;
  end if;

  insert into public.admin_push_tokens (token, user_id, platform, updated_at)
  values (v_token, auth.uid(), v_platform, now())
  on conflict (token) do update set
    user_id = excluded.user_id,
    platform = excluded.platform,
    updated_at = now();
end;
$$;

create or replace function public.unregister_admin_push_token(p_token text)
returns void
language plpgsql
security definer
set search_path = public
as $$
begin
  if auth.uid() is null then
    return;
  end if;

  delete from public.admin_push_tokens
  where token = trim(coalesce(p_token, '')) and user_id = auth.uid();
end;
$$;

revoke all on function public.register_admin_push_token(text, text) from public, anon;
revoke all on function public.unregister_admin_push_token(text) from public, anon;
grant execute on function public.register_admin_push_token(text, text) to authenticated;
grant execute on function public.unregister_admin_push_token(text) to authenticated;
