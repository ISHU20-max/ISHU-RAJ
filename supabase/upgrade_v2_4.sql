alter table public.app_config add column if not exists app_theme_key text not null default 'blue';
alter table public.app_config add column if not exists buy_button_color_key text not null default 'green';

create or replace function public.trade_coin_v2(
  p_buy boolean,
  p_qty int,
  p_market_price numeric default null
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_anchor numeric;
  v_mode text;
  v_price numeric;
  v_state public.user_state%rowtype;
  v_total numeric;
  v_avg numeric;
begin
  if auth.uid() is null then raise exception 'Unauthorized'; end if;
  if p_qty is null or p_qty < 1 then raise exception 'Quantity must be at least 1'; end if;

  select trade_price, coalesce(trade_mode, 'auto')
    into v_anchor, v_mode
    from public.app_config where id = 1;

  v_anchor := greatest(1, coalesce(v_anchor, 100));

  if v_mode = 'auto'
     and p_market_price is not null
     and p_market_price >= greatest(1, v_anchor * 0.50)
     and p_market_price <= v_anchor * 1.65 then
    v_price := round(p_market_price, 2);
  else
    v_price := round(v_anchor, 2);
  end if;

  select * into v_state from public.user_state where user_id = auth.uid() for update;
  if not found then raise exception 'Wallet not found'; end if;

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

grant execute on function public.trade_coin_v2(boolean, int, numeric) to authenticated;
