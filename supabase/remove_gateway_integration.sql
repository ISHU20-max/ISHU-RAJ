drop function if exists public.admin_clear_gateway_keys();
drop function if exists public.admin_set_gateway_config(text, text, boolean, boolean, text, text, text);
drop function if exists public.admin_get_gateway_config();
drop table if exists public.payment_gateway_orders;
drop table if exists public.payment_gateway_secrets;
