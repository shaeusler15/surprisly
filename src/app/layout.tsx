import type { Metadata, Viewport } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Surprisly",
  description:
    "Persönliche Überraschungen als Story-Karten erstellen und per privatem Link verschenken.",
  applicationName: "Surprisly",
  appleWebApp: {
    capable: true,
    title: "Surprisly",
    statusBarStyle: "default",
  },
};

export const viewport: Viewport = {
  width: "device-width",
  initialScale: 1,
  viewportFit: "cover",
  themeColor: "#e11d48",
};

export default function RootLayout({
  children,
}: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="de">
      <body>{children}</body>
    </html>
  );
}
