export type CardType = "cover" | "text" | "image" | "text_image" | "finale";

export type SurpriseStatus = "draft" | "published";

export interface Theme {
  id: string;
  slug: "warm" | "minimal" | "playful";
  name: string;
  /** CSS background value (gradient or color) for the story surface. */
  bgStyle: string;
  /** Foreground text color on top of bgStyle. */
  textColor: string;
  mutedColor: string;
  fontFamily: string;
  accentColor: string;
  /** Text color on top of a filled accent button. */
  onAccentColor: string;
}

export interface Card {
  id: string;
  surpriseId: string;
  position: number;
  type: CardType;
  headline: string | null;
  bodyText: string | null;
  imageUrl: string | null;
  createdAt: string;
}

export interface Surprise {
  id: string;
  ownerId: string;
  sourceSurpriseId: string | null;
  title: string;
  theme: Theme;
  status: SurpriseStatus;
  shareToken: string;
  /** Only whether a code is set — the hash itself never reaches the client. */
  hasPasscode: boolean;
  expiresAt: string | null;
  updatedAt: string;
  cards: Card[];
}
