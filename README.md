<div align="center">

<img src="deploy/icons/icon-180.png" width="88" alt="">

# Mono

**Eine Aufgabe nach der anderen.**

Minimale Aufgaben-App mit Fokus-Timer und Board.
Kostenlos, ohne Konto, funktioniert offline.

[**App öffnen**](https://moritz249.github.io/startpage/) · [Info & Downloads](https://moritz249.github.io/startpage/info/)

<img src="deploy/og.png" width="720" alt="Mono: eine Aufgabe groß in der Mitte, darüber der Fokus-Timer, darunter Erledigt, Neue Aufgabe und Board">

</div>

## Was Mono kann

- **Eine Aufgabe, groß.** Die Startseite zeigt nur, woran du gerade arbeitest. Erledigt, kurz innehalten, dann rückt die nächste nach.
- **Fokus-Timer.** Fokus und Pause im Wechsel, Dauer frei wählbar. Nach einer Weile blendet alles aus, nur die Aufgabe bleibt.
- **Board.** Jetzt · Als Nächstes · Irgendwann. Ziehen zum Sortieren, Farben, komplett per Tastatur bedienbar.
- **Themes.** 13 Themes, jedes hell und dunkel, dazu Schrift, Akzentfarbe und Größe.
- **Sync (optional).** Ende-zu-Ende-verschlüsselt über einen kleinen Cloudflare Worker, oder einmalig per QR-Code auf ein anderes Gerät kopieren.
- **Fokus-Sperre** in den Apps für Android und Windows: bis die Fokuszeit um ist, gibt es nur noch die Aufgabe – oder milder: nur YouTube, Netflix, soziale Netzwerke und Co. sind gesperrt.

## Download

| Plattform | | |
|---|---|---|
| Browser | [moritz249.github.io/startpage](https://moritz249.github.io/startpage/) | läuft überall, installierbar als PWA |
| iPhone / iPad | in Safari öffnen → Teilen → „Zum Home-Bildschirm“ | |
| Android | [Mono.apk](https://moritz249.github.io/startpage/download/Mono.apk) | mit Fokus-Sperre · [Einrichten](android/EINRICHTEN.md) |
| Windows 11 | [Mono-Windows.zip](https://moritz249.github.io/startpage/download/Mono-Windows.zip) | mit Fokus-Sperre · [Anleitung](windows/EINRICHTEN.md) |

## Aufbau

```
deploy/        die Web-App (eine HTML-Datei, kein Framework) – wird als GitHub Page veröffentlicht
  index.html   App
  info/        Info-Seite mit Downloads
  download/    APK und Windows-ZIP
  sw.js        Offline-Cache; bei jeder Änderung VERSION hochzählen
android/       Android-Hülle mit Fokus-Sperre (Java, ohne Gradle)
windows/       Windows-Hülle mit Fokus-Sperre (C#, WinForms + WebView2)
sync-worker/   Cloudflare Worker für den Sync
docs/          Sync-Format und Testdaten für weitere Clients
tests/         Prüfungen für Gestaltung, Barrierefreiheit und Sync-Format
```

Daten liegen im `localStorage` des Browsers. Kein Build-Schritt: `deploy/` ist direkt die Seite. Jeder Push auf `main` veröffentlicht sie über [GitHub Actions](.github/workflows/pages.yml).

## Entwickeln

Lokal reicht ein beliebiger statischer Server auf `deploy/`, zum Beispiel:

```powershell
npx serve deploy
```

**Tests:** App öffnen, Browser-Konsole öffnen und [`tests/checks.js`](tests/checks.js) komplett einfügen. Ergebnis ist eine Tabelle mit ok / FEHLER je Testfall (Kontrast, Themes, Abläufe).

**Apps bauen:**

```powershell
bash android/build.sh    # → android/build/Mono.apk (braucht Android SDK und Java)
```

```powershell
bash windows/build.sh    # → windows/build/Mono/ (braucht nur Windows und Node)
```

Danach die Ergebnisse nach `deploy/download/` kopieren (Windows-Ordner als `Mono-Windows.zip`).

**Sync-Server:** siehe [sync-worker/README.md](sync-worker/README.md). Das genaue Format steht in [docs/sync-format.md](docs/sync-format.md); nach Änderungen am Sync `node tests/sync-testdata.mjs --check` ausführen.
