# Surprisly – Android Creator App 🎁

Native Creator-App (Kotlin + Jetpack Compose). Der Empfänger-Viewer
bleibt Web: entweder privater Link (`/s/[token]`, Next.js im
Repo-Root) oder eine exportierte, eigenständige HTML-Datei ganz ohne
Server.

## Was die App aktuell kann (Sprint 2 + 2b, Local-First)

- **Dashboard:** eigene Überraschungen, Status (Entwurf/Aktiv),
  Duplizieren (Remix als echte Kopie mit `sourceSurpriseId`),
  Löschen, „+ Neue Überraschung“.
- **Editor:** Titel, Theme-Auswahl (Warm & Sanft / Minimalistisch /
  Verspielt) mit Live-Handy-Vorschau, Karten-Leiste, Karten aller
  5 Typen hinzufügen, Überschrift/Text bearbeiten, Reihenfolge
  ändern, Karten löschen.
- **Story-Vorschau:** Vollbild, Fortschrittssegmente, Tippen
  links/rechts zum Blättern – gleiches Verhalten wie der Web-Viewer.
- **HTML-Export:** „Als HTML-Datei exportieren“ erzeugt eine einzige
  selbstständige `.html`-Datei (inline CSS/JS, keine externen
  Requests, offline lauffähig) und teilt sie per Android-Sharesheet
  oder speichert sie über den Dateidialog. Eine Datei kann keinen
  Code-Schutz/Ablaufdatum erzwingen – die App warnt davor.

- **Lokal ohne Konto:** Alle Daten liegen im internen App-Speicher
  (`surprisly-data.json` + `images/`), Änderungen werden automatisch
  gespeichert. Kein Login, kein Server.
- **Bilder:** Foto aus der Galerie wählen (Photo Picker, keine
  Berechtigung nötig), EXIF-Drehung wird korrigiert, Komprimierung
  auf max. 1600 px JPEG. Im HTML-Export werden Bilder als Base64
  eingebettet.
- **Full-Backup & Restore:** Dashboard → „Full-Backup“ speichert eine
  ZIP-Datei (`backup.json`, Format-Version 1, plus alle Bilder) über
  den System-Dateidialog. „Restore“ liest sie wieder ein – wahlweise
  **Zusammenführen** (bestehende Daten bleiben, ID-Konflikte bekommen
  neue IDs) oder **Alles ersetzen**. Fremde/beschädigte Dateien und
  Backups aus neueren App-Versionen werden mit verständlicher
  Meldung abgelehnt.

- **Drag & Drop:** Karten in der Editor-Leiste lange drücken und
  seitlich ziehen (Buttons bleiben als Alternative).
- **Animationen & Konfetti:** richtungsabhängige Slide-/Fade-
  Übergänge zwischen den Karten und Konfetti-Regen auf der
  Finale-Karte in der Vollbild-Vorschau.

Offene Themen danach: mehr Themes/eigene Farben, Release-Setup
(signierte APK/GitHub Release wie beim Soundboard) und optional
später der geschützte Teilen-Link über Supabase (Sprint 3).

## Build

Gleiches Setup wie die Soundboard-App: Gradle 8.9, Android Gradle
Plugin 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compileSdk 35,
minSdk 26, Java 17.

Lokal (mit Android Studio / SDK):

```bash
cd android
gradle :app:testDebugUnitTest :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions (APK aus der Cloud)

Die Muse-GitHub-App darf keine Workflow-Dateien schreiben, deshalb
muss diese Datei einmalig von Hand angelegt werden:
`.github/workflows/android.yml` im Repo-Root mit exakt diesem Inhalt:

```yaml
name: Android Build

on:
  push:
    branches: [main]
    paths:
      - "android/**"
      - ".github/workflows/android.yml"
  workflow_dispatch:

permissions:
  contents: read

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Code auschecken
        uses: actions/checkout@v4

      - name: Java 17 einrichten
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "17"

      - name: Gradle einrichten
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: "8.9"

      - name: Tests und Debug-APK bauen
        working-directory: android
        run: gradle :app:testDebugUnitTest :app:assembleDebug --stacktrace

      - name: APK als Artefakt hochladen
        uses: actions/upload-artifact@v4
        with:
          name: surprisly-debug-apk
          path: android/app/build/outputs/apk/debug/app-debug.apk
          if-no-files-found: error
          retention-days: 14
```

Danach baut jeder Push, der `android/` ändert, automatisch Tests +
Debug-APK als Artefakt `surprisly-debug-apk`.
