-- CardMoa (카드모아) Free DB Schema for Supabase (PostgreSQL + Auth + RLS)
-- SECURITY: Never store full 16-digit card numbers, CVV/CVC, or card PINs.
-- Only store non-sensitive metadata (issuer, nickname, last4, monthly target, billing day).

create table if not exists public.cardmoa_user_state (
  user_id uuid primary key references auth.users (id) on delete cascade,
  nickname text not null default '내 계정',
  selected_issuers jsonb not null default '["SHINHAN","HYUNDAI","SAMSUNG","KB"]'::jsonb,
  my_cards jsonb not null default '[]'::jsonb,
  applied_ids jsonb not null default '[]'::jsonb,
  bookmarked_ids jsonb not null default '[]'::jsonb,
  custom_benefits jsonb not null default '[]'::jsonb,
  pushes jsonb not null default '[]'::jsonb,
  reminder_enabled boolean not null default true,
  updated_at timestamptz not null default now()
);

alter table public.cardmoa_user_state enable row level security;

drop policy if exists "Users can read own CardMoa state" on public.cardmoa_user_state;
create policy "Users can read own CardMoa state"
  on public.cardmoa_user_state
  for select
  using (auth.uid() = user_id);

drop policy if exists "Users can insert own CardMoa state" on public.cardmoa_user_state;
create policy "Users can insert own CardMoa state"
  on public.cardmoa_user_state
  for insert
  with check (auth.uid() = user_id);

drop policy if exists "Users can update own CardMoa state" on public.cardmoa_user_state;
create policy "Users can update own CardMoa state"
  on public.cardmoa_user_state
  for update
  using (auth.uid() = user_id)
  with check (auth.uid() = user_id);

-- Auto-update updated_at timestamp
create or replace function public.handle_cardmoa_updated_at()
returns trigger as $$
begin
  new.updated_at = now();
  return new;
end;
$$ language plpgsql;

drop trigger if exists trg_cardmoa_updated_at on public.cardmoa_user_state;
create trigger trg_cardmoa_updated_at
  before update on public.cardmoa_user_state
  for each row execute function public.handle_cardmoa_updated_at();
