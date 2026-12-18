import type { Metadata } from "next";
import { notFound } from "next/navigation";
import StoryViewer from "@/components/viewer/story-viewer";
import { DEMO_TOKEN, demoSurprise } from "@/lib/demo-surprise";
import { themeBySlug } from "@/lib/themes";

// Share links must never be indexed (also enforced via X-Robots-Tag
// in next.config.ts) and must not leak title/content into previews.
export const metadata: Metadata = {
  title: "Eine Überraschung für dich 🎁",
  robots: { index: false, follow: false, noarchive: true },
};

export default async function SurprisePage({
  params,
  searchParams,
}: {
  params: Promise<{ token: string }>;
  searchParams: Promise<{ theme?: string }>;
}) {
  const { token } = await params;

  // Sprint 1: only the dummy surprise exists. From Sprint 3 on this loads
  // the published row for `token` through the `get_published_surprise`
  // RPC (which enforces expiry + passcode server-side) instead.
  if (token !== DEMO_TOKEN) {
    notFound();
  }

  // Demo convenience: /s/demo?theme=minimal|playful previews the themes.
  const { theme } = await searchParams;
  const surprise = theme
    ? { ...demoSurprise, theme: themeBySlug(theme) }
    : demoSurprise;

  return <StoryViewer surprise={surprise} />;
}
