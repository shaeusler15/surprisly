# 🎁 Surprisly

**Persönliche Überraschungen als Story-Karten – erstellen, als eine einzige
HTML-Datei verschenken, fertig.** Kein Konto, keine Werbung, keine Cloud:
Alles bleibt lokal auf deinem Handy, und die beschenkte Person braucht
keine App und keine Anmeldung – sie öffnet einfach die Datei im Browser
und tippt sich durch deine Karten.

[![Neueste Version](https://img.shields.io/github/v/release/shaeusler15/surprisly?style=for-the-badge&label=Version)](https://github.com/shaeusler15/surprisly/releases/latest)
![Android 8 oder neuer](https://img.shields.io/badge/Android-8%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
[![MIT-Lizenz](https://img.shields.io/badge/Lizenz-MIT-blue?style=for-the-badge)](LICENSE)

<p align="center">
  <img src="docs/screenshot.svg" alt="Eine Surprisly-Story-Karte mit Foto und Text" width="300">
</p>

## 📲 App installieren

<p align="center">
  <a href="https://github.com/shaeusler15/surprisly/releases/latest/download/surprisly.apk">
    <img src="https://img.shields.io/badge/APK_herunterladen-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="APK herunterladen">
  </a>
</p>

**Auf dem Handy:** Einfach auf den grünen Button tippen.

**Am Computer:** QR-Code mit der Handy-Kamera scannen, dann startet der
Download direkt auf dem Handy.

<p align="center">
  <img src="docs/download-qr.svg" alt="QR-Code zum direkten APK-Download" width="180">
</p>

Danach sind es nur drei Schritte:

1. **Herunterladen** – Die Datei heißt `surprisly.apk`.
2. **Öffnen** – Auf die heruntergeladene Datei tippen.
3. **Installieren** – Android fragt eventuell, ob dein Browser Apps
   installieren darf. Das einmal erlauben und dann auf **Installieren** tippen.

> **Warum fragt Android nach einer Erlaubnis?**
> Die App kommt nicht aus dem Play Store, sondern direkt von dieser Seite.
> Android möchte deshalb einmal deine Bestätigung. Das ist normal und
> bedeutet nicht, dass mit der App etwas nicht stimmt. Der komplette
> Quellcode ist hier öffentlich einsehbar.

Fertig – die App **Surprisly** erscheint danach wie jede andere App auf
deinem Handy.

### Voraussetzungen

- Android **8.0 oder neuer**
- Etwa **15 MB** freier Speicher
- Kein Konto und keine Anmeldung

### Aktualisieren

Einfach die neueste APK über den Button oben herunterladen und
installieren. Die alte Version wird automatisch ersetzt, deine
Überraschungen bleiben erhalten.

Wer Updates lieber automatisch bekommen möchte, kann die App zusätzlich
über [Obtainium](https://github.com/ImranR98/Obtainium) einrichten – für
die normale Installation ist das nicht nötig.

> **Hinweis für frühe Tester:** Wer noch eine Debug-Version (0.3.x oder
> älter) installiert hat, muss diese einmal deinstallieren, bevor sich die
> Release-Version installieren lässt. **Vorher unbedingt in der App ein
> Full-Backup machen** (Dashboard → „Full-Backup“) und es danach per
> „Restore“ wieder einspielen, sonst sind deine Überraschungen weg.

## ✨ Was kann die App?

- **Assistent:** Ein paar Fragen beantworten (12 Anlässe von Geburtstag
  bis Hochzeit, für wen, Ton, Länge, Fotos, persönliche Erinnerung,
  Theme) – die App baut daraus eine fertige Überraschung mit passenden
  Texten, die du nur noch anpassen musst. Mit „🎲 Andere Texte“ gibt es
  neue Text-Kombinationen. Leer starten geht natürlich auch.
- **Story-Karten erstellen:** Cover, Text, Foto, Text+Foto und Finale –
  wie eine kleine Geschichte zum Durchtippen, mit Fortschrittsbalken,
  weichen Übergängen und Konfetti am Ende.
- **8 Themes:** Warm & Sanft, Minimalistisch, Verspielt, Nacht 🌙,
  Frühling 🌸, Ozean 🌊, Sonnenuntergang 🌇 und Elegant ✨ – plus
  eigene Akzentfarbe pro Überraschung (Palette oder RGB-Regler),
  mit Live-Vorschau im Editor.
- **Fotos einfügen:** direkt aus der Galerie, automatisch komprimiert.
- **Drag & Drop:** Karten lange drücken und in die richtige Reihenfolge
  ziehen.
- **Remix:** Jede Überraschung lässt sich als Kopie duplizieren und
  weiterentwickeln.
- **Als HTML-Datei verschenken:** Eine einzige Datei mit allem drin –
  per WhatsApp, E-Mail oder USB verschickbar, funktioniert offline und
  ohne Server. Die beschenkte Person braucht keine App.
- **Full-Backup & Restore:** Alle Überraschungen inkl. Bilder als
  ZIP-Datei sichern und wiederherstellen.
- **Privat per Design:** Kein Konto, kein Tracking, keine Cloud. Deine
  Daten liegen nur auf deinem Gerät.

## 🛠️ Für Entwickler

Die Android-App (Kotlin + Jetpack Compose) liegt unter
[`android/`](android/README.md). Daneben gibt es einen Web-Viewer
(Next.js) und ein Supabase-Schema für einen späteren optionalen
Teilen-Link mit Code-Schutz. Details zu Architektur, Datenmodell und
Sicherheitsentscheidungen stehen in
[`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md), der Release-Ablauf in
[`docs/RELEASING.md`](docs/RELEASING.md).

## Lizenz

[MIT](LICENSE) – du darfst die App und den Code frei nutzen, verändern
und weitergeben.
