-- Surprisly — initial schema (Sprint 1)
-- Run in the Supabase SQL editor, or via `supabase db push`.
--
-- Security model in one paragraph:
--   * Creators (authenticated) can only ever see/change their own rows (RLS).
--   * Viewers (anon) get NO direct table access to surprises/cards. If anon
--     could SELECT published rows, anyone could list every share_token.
--     Instead the viewer calls the `get_published_surprise` RPC, which
--     looks up exactly one token, enforces status/expiry/passcode
--     server-side, and never returns the passcode hash.
--   * `passcode_hash` is not even readable/writable by the owner through
--     the table API (column grants); it is only set via
--     `set_surprise_passcode`, which hashes server-side.

create extension if not exists pgcrypto;

-- ---------------------------------------------------------------------------
-- Enums
-- ---------------------------------------------------------------------------

create type public.surprise_status as enum ('draft', 'published');
create type public.card_type as enum (
  'cover', 'text', 'image', 'text_image', 'finale'
);

-- ---------------------------------------------------------------------------
-- Helper functions
-- ---------------------------------------------------------------------------

-- 12 URL-safe characters (~72 bits of entropy) for unlistable share links.
create or replace function public.generate_share_token()
returns text
language sql
volatile
set search_path = public, extensions
as $$
  select translate(encode(gen_random_bytes(9), 'base64'), '+/', '-_');
$$;

create or replace function public.set_updated_at()
returns trigger
language plpgsql
as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

-- ---------------------------------------------------------------------------
-- Tables
-- ---------------------------------------------------------------------------

-- Mirror of auth.users (magic-link accounts). Kept in sync by trigger below.
create table public.users (
  id         uuid primary key references auth.users (id) on delete cascade,
  email      text not null unique check (position('@' in email) > 1),
  created_at timestamptz not null default now()
);

create table public.themes (
  id              uuid primary key default gen_random_uuid(),
  slug            text not null unique check (slug ~ '^[a-z0-9-]+$'),
  name            text not null,
  bg_style        text not null,
  text_color      text not null,
  muted_color     text not null,
  font_family     text not null,
  accent_color    text not null,
  on_accent_color text not null default '#ffffff',
  created_at      timestamptz not null default now()
);

create table public.surprises (
  id                 uuid primary key default gen_random_uuid(),
  owner_id           uuid not null references public.users (id) on delete cascade,
  -- Remix lineage: the surprise this one was duplicated from (if any).
  source_surprise_id uuid references public.surprises (id) on delete set null,
  title              text not null check (char_length(title) between 1 and 120),
  theme_id           uuid not null references public.themes (id) on delete restrict,
  status             public.surprise_status not null default 'draft',
  share_token        text not null unique default public.generate_share_token()
                     check (char_length(share_token) >= 12),
  -- bcrypt hash of the optional 4-digit code; null = no code gate.
  passcode_hash      text check (passcode_hash is null or char_length(passcode_hash) > 20),
  expires_at         timestamptz,
  created_at         timestamptz not null default now(),
  updated_at         timestamptz not null default now(),
  check (source_surprise_id is null or source_surprise_id <> id)
);

create table public.cards (
  id          uuid primary key default gen_random_uuid(),
  surprise_id uuid not null references public.surprises (id) on delete cascade,
  position    int not null check (position >= 0),
  type        public.card_type not null,
  headline    text check (headline is null or char_length(headline) <= 120),
  body_text   text check (body_text is null or char_length(body_text) <= 2000),
  image_url   text,
  created_at  timestamptz not null default now(),
  -- Deferrable so drag-&-drop reordering can swap positions in one
  -- transaction without tripping the unique check mid-update.
  unique (surprise_id, position) deferrable initially deferred
);

-- ---------------------------------------------------------------------------
-- Indexes
-- ---------------------------------------------------------------------------

create index surprises_owner_updated_idx
  on public.surprises (owner_id, updated_at desc);
create index surprises_source_idx
  on public.surprises (source_surprise_id)
  where source_surprise_id is not null;
create index surprises_theme_idx
  on public.surprises (theme_id);
create index surprises_expires_idx
  on public.surprises (expires_at)
  where expires_at is not null;
-- share_token lookups use the unique index from the column constraint.
create index cards_surprise_position_idx
  on public.cards (surprise_id, position);

-- ---------------------------------------------------------------------------
-- Triggers
-- ---------------------------------------------------------------------------

create trigger surprises_set_updated_at
  before update on public.surprises
  for each row execute function public.set_updated_at();

-- Editing any card counts as editing the surprise (dashboard ordering).
create or replace function public.touch_parent_surprise()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  update public.surprises
     set updated_at = now()
   where id = coalesce(new.surprise_id, old.surprise_id);
  return coalesce(new, old);
end;
$$;

create trigger cards_touch_surprise
  after insert or update or delete on public.cards
  for each row execute function public.touch_parent_surprise();

-- Create the public.users row when someone signs up via magic link.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  insert into public.users (id, email)
  values (new.id, new.email)
  on conflict (id) do update set email = excluded.email;
  return new;
end;
$$;

create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_user();

-- ---------------------------------------------------------------------------
-- Row Level Security
-- ---------------------------------------------------------------------------

alter table public.users     enable row level security;
alter table public.themes    enable row level security;
alter table public.surprises enable row level security;
alter table public.cards     enable row level security;

-- users: only your own row.
create policy "users can read own row"
  on public.users for select to authenticated
  using (id = auth.uid());

create policy "users can update own row"
  on public.users for update to authenticated
  using (id = auth.uid())
  with check (id = auth.uid());

-- themes: public catalog, readable by everyone (editor + viewer).
create policy "themes are readable by everyone"
  on public.themes for select to anon, authenticated
  using (true);

-- surprises: full CRUD, but only on your own rows.
create policy "owners can read own surprises"
  on public.surprises for select to authenticated
  using (owner_id = auth.uid());

create policy "owners can create surprises"
  on public.surprises for insert to authenticated
  with check (owner_id = auth.uid());

create policy "owners can update own surprises"
  on public.surprises for update to authenticated
  using (owner_id = auth.uid())
  with check (owner_id = auth.uid());

create policy "owners can delete own surprises"
  on public.surprises for delete to authenticated
  using (owner_id = auth.uid());

-- cards: same, via the parent surprise.
create policy "owners can read own cards"
  on public.cards for select to authenticated
  using (exists (
    select 1 from public.surprises s
     where s.id = cards.surprise_id and s.owner_id = auth.uid()
  ));

create policy "owners can create cards"
  on public.cards for insert to authenticated
  with check (exists (
    select 1 from public.surprises s
     where s.id = cards.surprise_id and s.owner_id = auth.uid()
  ));

create policy "owners can update own cards"
  on public.cards for update to authenticated
  using (exists (
    select 1 from public.surprises s
     where s.id = cards.surprise_id and s.owner_id = auth.uid()
  ))
  with check (exists (
    select 1 from public.surprises s
     where s.id = cards.surprises_id and s.owner_id = auth.uid()
  ));

create policy "owners can delete own cards"
  on public.cards for delete to authenticated
  using (exists (
    select 1 from public.surprises s
     where s.id = cards.surprise_id and s.owner_id = auth.uid()
  ));

-- NOTE: deliberately no anon policies on surprises/cards. Viewers go
-- through get_published_surprise() below, never through the tables.

-- ---------------------------------------------------------------------------
-- Table / column privileges
-- ---------------------------------------------------------------------------

revoke all on public.users, public.surprises, public.cards from anon;

grant select, update on public.users to authenticated;
grant select on public.themes to anon, authenticated;
grant select, insert, update, delete on public.cards to authenticated;

-- surprises: column-level grants so passcode_hash (and the generated
-- share_token / timestamps) can never be read or set through the API.
grant select (
  id, owner_id, source_surprise_id, title, theme_id, status,
  share_token, expires_at, created_at, updated_at
) on public.surprises to authenticated;

grant insert (
  id, owner_id, source_surprise_id, title, theme_id, status, expires_at
) on public.surprises to authenticated;

grant update (
  title, theme_id, status, expires_at
) on public.surprises to authenticated;

grant delete on public.surprises to authenticated;

-- ---------------------------------------------------------------------------
-- Viewer RPC: the only way in for anonymous visitors
-- ---------------------------------------------------------------------------

-- Returns null for unknown / draft / expired tokens (indistinguishable on
-- purpose), { "requires_passcode": true } when a code gate is set and the
-- supplied code is missing/wrong, otherwise the full surprise as JSON.
--
-- A 4-digit code has only 10,000 combinations: the route handler that
-- calls this from Sprint 3 on MUST rate-limit attempts per token/IP.
-- The code is a friendly gate (shared date), not real authentication.
create or replace function public.get_published_surprise(
  p_token text,
  p_passcode text default null
)
returns jsonb
language plpgsql
stable
security definer
set search_path = public, extensions
as $$
declare
  v_surprise public.surprises%rowtype;
  v_result jsonb;
begin
  select * into v_surprise
    from public.surprises
   where share_token = p_token
     and status = 'published'
     and (expires_at is null or expires_at > now());

  if not found then
    return null;
  end if;

  if v_surprise.passcode_hash is not null
     and (p_passcode is null
          or v_surprise.passcode_hash <> crypt(p_passcode, v_surprise.passcode_hash)) then
    return jsonb_build_object('requires_passcode', true);
  end if;

  select jsonb_build_object(
           'id', v_surprise.id,
           'title', v_surprise.title,
           'share_token', v_surprise.share_token,
           'has_passcode', v_surprise.passcode_hash is not null,
           'expires_at', v_surprise.expires_at,
           'updated_at', v_surprise.updated_at,
           'theme', (
             select jsonb_build_object(
                      'id', t.id,
                      'slug', t.slug,
                      'name', t.name,
                      'bg_style', t.bg_style,
                      'text_color', t.text_color,
                      'muted_color', t.muted_color,
                      'font_family', t.font_family,
                      'accent_color', t.accent_color,
                      'on_accent_color', t.on_accent_color
                    )
               from public.themes t
              where t.id = v_surprise.theme_id
           ),
           'cards', coalesce((
             select jsonb_agg(
                      jsonb_build_object(
                        'id', c.id,
                        'position', c.position,
                        'type', c.type,
                        'headline', c.headline,
                        'body_text', c.body_text,
                        'image_url', c.image_url,
                        'created_at', c.created_at
                      ) order by c.position
                    )
               from public.cards c
              where c.surprise_id = v_surprise.id
           ), '[]'::jsonb)
         )
    into v_result;

  return v_result;
end;
$$;

revoke all on function public.get_published_surprise(text, text) from public;
grant execute on function public.get_published_surprise(text, text)
  to anon, authenticated;

-- Owner-only: set or clear (p_passcode = null) the 4-digit code.
-- Hashing happens here so the plain code/hash never round-trips the API.
create or replace function public.set_surprise_passcode(
  p_surprise_id uuid,
  p_passcode text
)
returns void
language plpgsql
security definer
set search_path = public, extensions
as $$
begin
  if p_passcode is not null and p_passcode !~ '^[0-9]{4}$' then
    raise exception 'passcode must be exactly 4 digits';
  end if;

  update public.surprises
     set passcode_hash = case
           when p_passcode is null then null
           else crypt(p_passcode, gen_salt('bf'))
         end
   where id = p_surprise_id
     and owner_id = auth.uid();

  if not found then
    raise exception 'surprise not found or not owned by caller';
  end if;
end;
$$;

revoke all on function public.set_surprise_passcode(uuid, text) from public;
grant execute on function public.set_surprise_passcode(uuid, text)
  to authenticated;

-- ---------------------------------------------------------------------------
-- Storage: private bucket for card images (Sprint 2 uploads)
-- ---------------------------------------------------------------------------
-- Private on purpose: the viewer receives short-lived signed URLs from the
-- server, so image URLs don't become a second, unexpiring share link.
-- Object path convention: <owner_id>/<surprise_id>/<file>.webp

insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values (
  'surprise-images',
  'surprise-images',
  false,
  5242880, -- 5 MiB; client compresses to max 1600px WebP/JPEG before upload
  array['image/webp', 'image/jpeg', 'image/png']
)
on conflict (id) do nothing;

create policy "owners can read own images"
  on storage.objects for select to authenticated
  using (
    bucket_id = 'surprise-images'
    and (storage.foldername(name))[1] = auth.uid()::text
  );

create policy "owners can upload own images"
  on storage.objects for insert to authenticated
  with check (
    bucket_id = 'surprise-images'
    and (storage.foldername(name))[1] = auth.uid()::text
  );

create policy "owners can update own images"
  on storage.objects for update to authenticated
  using (
    bucket_id = 'surprise-images'
    and (storage.foldername(name))[1] = auth.uid()::text
  )
  with check (
    bucket_id = 'surprise-images'
    and (storage.foldername(name))[1] = auth.uid()::text
  );

create policy "owners can delete own images"
  on storage.objects for delete to authenticated
  using (
    bucket_id = 'surprise-images'
    and (storage.foldername(name))[1] = auth.uid()::text
  );

-- ---------------------------------------------------------------------------
-- Seed: the three MVP themes (mirrors src/lib/themes.ts)
-- ---------------------------------------------------------------------------

insert into public.themes
  (id, slug, name, bg_style, text_color, muted_color, font_family, accent_color, on_accent_color)
values
  ('00000000-0000-4000-8000-000000000001', 'warm', 'Warm & Sanft',
   'linear-gradient(160deg, #fff7ed 0%, #ffe4e6 55%, #fecdd3 100%)',
   '#431407', 'rgba(67, 20, 7, 0.68)',
   'Georgia, ''Times New Roman'', serif', '#e11d48', '#ffffff'),
  ('00000000-0000-4000-8000-000000000002', 'minimal', 'Minimalistisch',
   '#fafafa',
   '#171717', 'rgba(23, 23, 23, 0.6)',
   'ui-sans-system, system-ui, -apple-system, ''Segoe UI'', Roboto, sans-serif',
   '#171717', '#ffffff'),
  ('00000000-0000-4000-8000-000000000003', 'playful', 'Verspielt',
   'linear-gradient(160deg, #fef9c3 0%, #bbf7d0 55%, #a5f3fc 100%)',
   '#14532d', 'rgba(20, 83, 45, 0.7)',
   '''Comic Sans MS'', ''Chalkboard SE'', ui-rounded, system-ui, sans-serif',
   '#16a34a', '#ffffff')
on conflict (slug) do update set
  name = excluded.name,
  bg_style = excluded.bg_style,
  text_color = excluded.text_color,
  muted_color = excluded.muted_color,
  font_family = excluded.font_family,
  accent_color = excluded.accent_color,
  on_accent_color = excluded.on_accent_color;
