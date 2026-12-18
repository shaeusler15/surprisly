import type { Theme } from "./types";

/**
 * The three MVP themes. These mirror the rows seeded into `public.themes`
 * by the initial Supabase migration, so the viewer can render a surprise
 * from either source with the same shape.
 */
export const THEMES: Theme[] = [
  {
    id: "00000000-0000-4000-8000-000000000001",
    slug: "warm",
    name: "Warm & Sanft",
    bgStyle: "linear-gradient(160deg, #fff7ed 0%, #ffe4e6 55%, #fecdd3 100%)",
    textColor: "#431407",
    mutedColor: "rgba(67, 20, 7, 0.68)",
    fontFamily: "Georgia, 'Times New Roman', serif",
    accentColor: "#e11d48",
    onAccentColor: "#ffffff",
  },
  {
    id: "00000000-0000-4000-8000-000000000002",
    slug: "minimal",
    name: "Minimalistisch",
    bgStyle: "#fafafa",
    textColor: "#171717",
    mutedColor: "rgba(23, 23, 23, 0.6)",
    fontFamily:
      "ui-sans-system, system-ui, -apple-system, 'Segoe UI', Roboto, sans-serif",
    accentColor: "#171717",
    onAccentColor: "#ffffff",
  },
  {
    id: "00000000-0000-4000-8000-000000000003",
    slug: "playful",
    name: "Verspielt",
    bgStyle: "linear-gradient(160deg, #fef9c3 0%, #bbf7d0 55%, #a5f3fc 100%)",
    textColor: "#14532d",
    mutedColor: "rgba(20, 83, 45, 0.7)",
    fontFamily:
      "'Comic Sans MS', 'Chalkboard SE', ui-rounded, system-ui, sans-serif",
    accentColor: "#16a34a",
    onAccentColor: "#ffffff",
  },
];

export function themeBySlug(slug: string | undefined): Theme {
  return THEMES.find((theme) => theme.slug === slug) ?? THEMES[0];
}
