import type { MetadataRoute } from "next";

export default function manifest(): MetadataRoute.Manifest {
  return {
    name: "Surprisly",
    short_name: "Surprisly",
    description:
      "Persönliche Überraschungen als Story-Karten erstellen und per privatem Link verschenken.",
    start_url: "/",
    display: "standalone",
    background_color: "#fff7ed",
    theme_color: "#e11d48",
    lang: "de",
    icons: [
      {
        src: "/icon.svg",
        sizes: "any",
        type: "image/svg+xml",
        purpose: "any",
      },
    ],
  };
}
