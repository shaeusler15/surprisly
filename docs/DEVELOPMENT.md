# Surprisly 🎁

Persönliche, aufeinander aufbauende Überraschungen als Story-Karten
(Text + Bilder) erstellen, per „Remix“ duplizieren und verschenken –
als privater Browser-Link **oder als eigenständige HTML-Datei ganz
ohne Server**.

- **Creator:** native Android-App (Kotlin + Jetpack Compose) unter
  [`android/`](android/README.md), leichtes Konto per E-Mail-Code,
  MVP komplett kostenlos.
- **Viewer:** Zero-Friction – Link öffnen oder HTML-Datei öffnen,
  durchtippen, kein Konto, kein App-Download. Der Web-Viewer
  (`/s/[token]`, Next.js) bleibt für Empfänger:innen bestehen.
- **HTML-Export:** Eine einzige, selbstständige `.html`-Datei mit
  eingebettetem CSS/JS (später auch Bildern als Base64), offline
  lauffähig, teilbar per WhatsApp/Mail/Datei. Kein Hosting nötig.
  Aber: Eine Datei kann Code-Schutz/Ablaufdatum nicht erzwingen –
  dafür ist der private Link da.
- **Privat per Design (Link):** unlistbarer Token-Link
  (`/s/x8K2mPq9…`), `noindex`, optionaler 4-stelliger Code,
  optionales Ablaufdatum.

## Status

| Sprint | Inhalt | Status |
| --- | --- | --- |
| 1 | Projekt-Setup + Supabase-Schema (SQL inkl. RLS) + Web-Viewer `/s/:token` mit Dummy-Daten | ✅ |
| 2 | Android-Creator: Dashboard, Editor (Karten, Themes, Live-Vorschau), Remix lokal, **HTML-Export** | ✅ |
| 2b | **Local-First ohne Konto:** lokale Speicherung, Bild-Auswahl mit Komprimierung (max. 1600 px, Base64 im HTML-Export), **Full-Backup (ZIP) + Restore** (Zusammenführen/Ersetzen) | ✅ dieser Stand |
| 3 | Optional später: Teilen-Link mit Code-Schutz (Rate-Limit!), Ablaufdatum, Sync/Remix über Supabase, Web-Viewer an RPC verdrahten | offen |

Die Demo-Überraschung läuft ohne Supabase unter **`/s/demo`**
(Theme-Vorschau: `/s/demo?theme=minimal` bzw. `?theme=playful`).
Jeder andere Token liefert aktuell die „gibt es nicht“-Seite, bis
Sprint 3 die echte RPC-Anbindung bringt.

## Ordnerstruktur

```text
surprisly/
├── android/                      # Creator-App (Kotlin/Compose), siehe android/README.md
│   └── app/src/main/java/com/github/shaeusler15/surprisly/
│       ├── MainActivity.kt       # Dashboard, Editor, Story-Vorschau
│       ├── Model.kt              # Karten/Themes/Remix, spiegelt DB + Web-Typen
│       └── HtmlExporter.kt       # eigenständige HTML-Datei ohne Server
├── public/
│   ├── icon.svg                  # PWA-Icon
│   └── demo/                     # Dummy-Bilder (SVG, keine externen Requests)
├── src/
│   ├── app/
│   │   ├── layout.tsx            # Root-Layout, Viewport, PWA-Metadaten
│   │   ├── manifest.ts           # PWA-Manifest
│   │   ├── globals.css           # Tailwind CSS v4
│   │   ├── page.tsx              # Landingpage (Sprint 1: Demo + Themes)
│   │   ├── s/[token]/
│   │   │   ├── page.tsx          # Viewer-Route, noindex-Metadaten
│   │   │   └── not-found.tsx     # unbekannt / abgelaufen / zurückgezogen
│   │   └── (kein Web-Editor mehr – Creator ist die Android-App)
│   ├── components/
│   │   └── viewer/
│   │       └── story-viewer.tsx  # Story-Viewer: Progress, Tap/Swipe, Konfetti
│   └── lib/
│       ├── types.ts              # Card / Surprise / Theme
│       ├── themes.ts             # 3 MVP-Themes (spiegelt den DB-Seed)
│       ├── demo-surprise.ts      # Dummy-Überraschung, 5 Karten, alle Typen
│       └── supabase/
│           ├── client.ts         # Browser-Client (anon key + RLS)
│           └── server.ts         # Server-Client (Auth-Cookies)
└── supabase/
    └── migrations/
        └── 20261218000000_initial_schema.sql
```

## Lokal starten

```bash
npm install
npm run dev        # http://localhost:3000  →  /s/demo öffnen
npm run build      # Produktions-Build prüfen
npm run lint
npm run typecheck
```

Für Sprint 2+ zusätzlich `.env.example` nach `.env.local` kopieren und
die Supabase-Werte eintragen.

## Supabase einrichten

1. Projekt auf [supabase.com](https://supabase.com) anlegen.
2. `supabase/migrations/20261218000000_initial_schema.sql` im SQL-Editor
   ausführen (oder `supabase db push` mit der CLI).
3. Auth → E-Mail-Provider aktivieren (Magic Link), Site-URL auf die
   Vercel-Domain setzen.
4. URL + anon key in `.env.local` / Vercel-Env eintragen.
   Der Service-Role-Key bleibt serverseitig und wird nie mit
   `NEXT_PUBLIC_` präfixiert.

## Datenmodell & Sicherheitsentscheidungen

Tabellen: `users` (Spiegel von `auth.users`, per Trigger synchron),
`themes`, `surprises` (inkl. `source_surprise_id` für Remix-Linie,
`share_token`, `passcode_hash`, `expires_at`), `cards`
(`cover | text | image | text_image | finale`, `position`).

Bewusste Entscheidungen gegenüber der ersten Skizze:

- **Viewer hat keinen direkten Tabellenzugriff.** Dürfte `anon`
  veröffentlichte `surprises` lesen, könnte jeder alle `share_token`
  auflisten. Stattdessen liefert die RPC `get_published_surprise(token,
  passcode)` genau eine Überraschung, prüft Status/Ablauf/Code
  serverseitig und gibt den Hash nie heraus. Unbekannt, Entwurf und
  abgelaufen sind absichtlich nicht unterscheidbar.
- **`passcode_hash` ist per Spalten-Grants auch für den Owner über die
  API weder les- noch schreibbar.** Gesetzt wird er nur über
  `set_surprise_passcode`, die serverseitig bcrypt-hasht.
- **4-stelliger Code = freundliches Gate, keine echte Auth** (10.000
  Kombinationen). Der Route Handler in Sprint 3 muss Versuche pro
  Token/IP rate-limitieren.
- **Bild-Bucket ist privat** (`surprise-images`, Pfad
  `<owner_id>/<surprise_id>/<datei>.webp`). Der Viewer bekommt
  kurzlebige Signed URLs vom Server, damit Bild-URLs kein zweiter,
  nie ablaufender Share-Link werden. Client komprimiert vor dem Upload
  auf max. 1600 px, WebP/JPEG (Sprint 2).
- **Share-Token:** 12 URL-sichere Zeichen (~72 Bit Entropie), per
  DB-Default generiert.
- **`unique (surprise_id, position)` ist deferrable**, damit
  Drag-&-Drop-Sortierung Positionen in einer Transaktion tauschen kann.
- **`/s/*` sendet `X-Robots-Tag: noindex` und
  `Referrer-Policy: no-referrer`**, damit der Token nicht über Referer
  an Dritte leakt (siehe `next.config.ts`).

## Viewer-Verhalten

- Fortschrittssegmente oben, Vollbild-Karten (auf Desktop als
  Handy-Rahmen zentriert), `h-dvh` + Safe-Area-Padding.
- Tippen links (35 %) = zurück, sonst weiter; Wischen links/rechts;
  Pfeiltasten/Leertaste auf Desktop.
- Richtungsabhängige Fade-/Slide-Übergänge mit Framer Motion,
  `prefers-reduced-motion` wird respektiert.
- Cover mit „Öffnen“, Finale mit Konfetti und „Nochmal ansehen“.

Das gilt für Web-Viewer und exportierte HTML-Datei gleichermaßen
(die Datei nutzt dieselbe Tap-/Swipe-/Tastatur-Logik in Vanilla JS,
inkl. eigenem Konfetti ohne externe Bibliothek).

## Deployment

- **HTML-Export:** gar keins. Datei erzeugen, verschicken, fertig.
- **Web-Viewer (optional, für Link-Sharing):** Vercel, Repo
  importieren, Env-Variablen aus `.env.example` setzen.
- **Android-App:** Debug-APK über GitHub Actions, siehe
  [`android/README.md`](android/README.md).
