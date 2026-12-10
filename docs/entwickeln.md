# Entwickeln und veröffentlichen

[← Übersicht](README.md)

## Lokal starten

Ein beliebiger statischer Server auf `deploy/` reicht:

```powershell
npx serve deploy
```

Zum Testen des Sync gegen einen anderen Server in der Browser-Konsole:
`localStorage.setItem('startpage-sync-url', 'https://…')`, neu laden; weg mit `localStorage.removeItem('startpage-sync-url')`.

## Testen

| Prüfung | Wie | Prüft |
|---|---|---|
| [`tests/checks.js`](../tests/checks.js) | App öffnen, Browser-Konsole, Datei komplett einfügen | Kontrast in allen Themes hell und dunkel, ein farbiger nächster Schritt, Tippflächen, Abläufe (anlegen, Notiz, verschieben, abhaken), eigene Themes. Stellt am Ende alles wieder her |
| [`tests/sync-testdata.mjs`](../tests/sync-testdata.mjs) | `node tests/sync-testdata.mjs --check` | Sync-Format und Zusammenführen gegen [`sync-testdata.json`](sync-testdata.json) |

`checks.js` zweimal laufen lassen: in iPhone-Breite mit Touch und am Desktop. Das Ergebnis (z. B. „284/284“) im Stand in
[PROMPT.md](../PROMPT.md) festhalten.

## Veröffentlichen

1. Änderungen in `deploy/` machen.
2. **`VERSION` in `deploy/sw.js` hochzählen**, sonst bekommen installierte Apps das Update nicht mit.
3. Tests laufen lassen.
4. Neuen Stand oben in [PROMPT.md](../PROMPT.md) eintragen: was, warum, was getestet ist und was nicht.
5. Commit und Push auf `main`. [`pages.yml`](../.github/workflows/pages.yml) veröffentlicht `deploy/` automatisch.

Vor dem Commit jeden geänderten Abschnitt ansehen: An `deploy/index.html` arbeiten manchmal mehrere Sitzungen gleichzeitig.

## Apps bauen und ausliefern

```powershell
bash android/build.sh    # → android/build/Mono.apk (braucht Android SDK und Java)
```

```powershell
bash windows/build.sh    # → windows/build/Mono/ (braucht nur Windows und Node)
```

1. Version hochzählen: Android `versionCode` und `versionName` in `android/AndroidManifest.xml`; Windows bei Änderungen am Helfer `Helper.Version` in `MonoLock.cs` (löst einmal eine neue UAC-Abfrage aus).
2. Bauen.
3. `Mono.apk` nach `deploy/download/` kopieren; den Windows-Ordner als `Mono-Windows.zip` dorthin packen.
4. Auf der Info-Seite (`deploy/info/index.html`) Version und Größe der Downloads anpassen.
5. `VERSION` in `deploy/sw.js` hochzählen, veröffentlichen wie oben.

## Sync-Server

Einrichten und Hochladen: [sync-worker/README.md](../sync-worker/README.md). Nach Änderungen am Sync in `deploy/index.html`:
`node tests/sync-testdata.mjs --check`; schlägt es fehl und die Änderung ist gewollt, Testdaten neu erzeugen und
[sync-format.md](sync-format.md) anpassen.

## Commits

- Deutsche Commit-Nachrichten: erste Zeile sagt, was sich für Nutzer ändert.
- Nur die Änderungen committen, die zur Sache gehören; Entwürfe und fremde Dateien bleiben draußen.
