import { createBrowserClient } from "@supabase/ssr";

/**
 * Browser Supabase client (anon key + RLS). Used by the editor/dashboard
 * from Sprint 2 on. Throws a clear error instead of failing obscurely
 * when the project is not configured yet.
 */
export function createClient() {
  const url = process.env.NEXT_PUBLIC_SUPABASE_URL;
  const anonKey = process.env.NEXT_PUBLIC_SUPABASE_ANON_KEY;
  if (!url || !anonKey) {
    throw new Error(
      "Supabase is not configured. Copy .env.example to .env.local and fill in NEXT_PUBLIC_SUPABASE_URL and NEXT_PUBLIC_SUPABASE_ANON_KEY.",
    );
  }
  return createBrowserClient(url, anonKey);
}
