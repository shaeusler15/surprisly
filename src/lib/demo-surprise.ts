import { THEMES } from "./themes";
import type { Surprise } from "./types";

/**
 * Sprint 1 dummy data: one complete surprise with five cards, one per type.
 * Served at /s/demo so the story feeling can be tried without Supabase.
 * From Sprint 2/3 on, /s/[token] loads the real row via the
 * `get_published_surprise` RPC instead (see supabase/migrations).
 */
export const DEMO_TOKEN = "demo";

export const demoSurprise: Surprise = {
  id: "00000000-0000-4000-8000-000000000010",
  ownerId: "00000000-0000-4000-8000-000000000099",
  sourceSurpriseId: null,
  title: "Für dich",
  theme: THEMES[0],
  status: "published",
  shareToken: DEMO_TOKEN,
  hasPasscode: false,
  expiresAt: null,
  updatedAt: "2026-12-18T00:00:00.000Z",
  cards: [
    {
      id: "00000000-0000-4000-8000-000000000011",
      surpriseId: "00000000-0000-4000-8000-000000000010",
      position: 0,
      type: "cover",
      headline: "Hey, du.",
      bodyText: "Ich hab da was für dich vorbereitet.",
      imageUrl: null,
      createdAt: "2026-12-18T00:00:00.000Z",
    },
    {
      id: "00000000-0000-4000-8000-000000000012",
      surpriseId: "00000000-0000-4000-8000-000000000010",
      position: 1,
      type: "text",
      headline: "Erinnerst du dich?",
      bodyText:
        "An diesen einen Abend, an dem wir viel zu lange wach waren und trotzdem nicht schlafen wollten? Genau der.",
      imageUrl: null,
      createdAt: "2026-12-18T00:00:00.000Z",
    },
    {
      id: "00000000-0000-4000-8000-000000000013",
      surpriseId: "00000000-0000-4000-8000-000000000010",
      position: 2,
      type: "image",
      headline: null,
      bodyText: null,
      imageUrl: "/demo/sunset.svg",
      createdAt: "2026-12-18T00:00:00.000Z",
    },
    {
      id: "00000000-0000-4000-8000-000000000014",
      surpriseId: "00000000-0000-4000-8000-000000000010",
      position: 3,
      type: "text_image",
      headline: "Und dann das hier",
      bodyText: "Seitdem weiß ich: Mit dir wird selbst ein Dienstag zum Lieblingstag.",
      imageUrl: "/demo/stars.svg",
      createdAt: "2026-12-18T00:00:00.000Z",
    },
    {
      id: "00000000-0000-4000-8000-000000000015",
      surpriseId: "00000000-0000-4000-8000-000000000010",
      position: 4,
      type: "finale",
      headline: "Danke, dass es dich gibt. ❤️",
      bodyText: "Das war's schon. Mehr wollte ich gar nicht sagen.",
      imageUrl: null,
      createdAt: "2026-12-18T00:00:00.000Z",
    },
  ],
};
