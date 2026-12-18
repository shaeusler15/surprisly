import Link from "next/link";
import { THEMES } from "@/lib/themes";

/**
 * Sprint 1 landing page: proves the viewer and the three themes.
 * The creator dashboard (/app) and editor arrive in Sprint 2.
 */
export default function Home() {
  return (
    <main className="mx-auto flex min-h-dvh w-full max-w-2xl flex-col items-center justify-center gap-10 px-6 py-16 text-center">
      <div className="flex flex-col items-center gap-4">
        <span aria-hidden="true" className="text-6xl">
          🎁
        </span>
        <h1 className="text-5xl font-bold tracking-tight">Surprisly</h1>
        <p className="max-w-md text-lg text-neutral-600">
          Persönliche Überraschungen als Story-Karten – in wenigen Minuten
          erstellt, per privatem Link verschenkt, ohne Konto für die
          beschenkte Person.
        </p>
      </div>

      <Link
        href="/s/demo"
        className="rounded-full bg-rose-600 px-10 py-4 text-lg font-semibold text-white shadow-lg transition-transform active:scale-95"
      >
        Demo-Überraschung öffnen
      </Link>

      <section aria-label="Themes" className="w-full">
        <h2 className="mb-4 text-sm font-semibold tracking-wide text-neutral-500 uppercase">
          Drei Themes im MVP
        </h2>
        <ul className="grid gap-3 sm:grid-cols-3">
          {THEMES.map((theme) => (
            <li
              key={theme.slug}
              className="rounded-3xl px-5 py-8 shadow-sm"
              style={{
                background: theme.bgStyle,
                color: theme.textColor,
                fontFamily: theme.fontFamily,
              }}
            >
              <p className="text-xl font-bold">{theme.name}</p>
              <p className="mt-2 text-sm" style={{ color: theme.mutedColor }}>
                So fühlt sich eine Karte in dieser Stimmung an.
              </p>
            </li>
          ))}
        </ul>
      </section>

      <p className="text-sm text-neutral-500">
        Sprint 1: Projekt-Setup, Datenbank-Schema und Viewer mit Dummy-Daten.
        Editor und Teilen folgen in Sprint 2 und 3.
      </p>
    </main>
  );
}
