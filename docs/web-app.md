# Web-App

[← Übersicht](README.md)

Die ganze App ist `deploy/index.html`: zuerst CSS, dann das HTML aller Ansichten und Fenster, am Ende ein `<script>`.
Es gibt keine Module und keine Bibliotheken; auch der QR-Code-Encoder ist selbst geschrieben.

## Abschnitte im Skript

Die Abschnitte sind mit `/* ---------- Name ---------- */` überschrieben; danach suchen ist schneller als nach Zeilennummern.

| Abschnitt | Inhalt |
|---|---|
| Laden und `state` | `load()`, Standardwerte, Umzug alter Daten (`state.v`), `save()` |
| Sprache | `I18N.de` / `I18N.en`, `tr()`, Übersetzen der `data-t…`-Attribute |
| Sekundentakt | Tageswechsel und Timer-Anzeige |
| Themes, Eigene Themes, Schrift | Theme-Tabelle `THEMES`, Akzentfarben, Hell/Dunkel, eigene Themes speichern und teilen |
| Rendern | `render()` baut die Startansicht aus `state`; `updateStep()` markiert den nächsten Schritt |
| Notiz | Textfeld unter der aktuellen Aufgabe |
| Erledigt → innehalten | 5 Sekunden Pause nach dem Abhaken, dann rückt die nächste Aufgabe nach |
| Rückgängig | Stand vor Löschen und Erledigen merken, Hinweis mit „Rückgängig“ |
| Erledigt-Liste, Vorschläge | Verlauf (höchstens 300) und Vorschläge beim Hinzufügen |
| Pomodoro-Timer | Start, Anhalten, Überspringen, Zurücksetzen, Fokuszeit pro Aufgabe |
| Benachrichtigung, Display wach halten | Meldung am Phasenende, Wake Lock während der Timer läuft |
| Android-App | Sperr-Ansicht und Aufrufe an `MonoAndroid` (gilt auch für Windows) |
| Board, Aktionsmenü, Ziehen | Drei Abschnitte, Menü (⋯ / Rechtsklick / Enter), Ziehen mit Maus und Touch, Tastatur |
| Overlays, Einstellungen, Schmal | Fenster, Optionen mit Unterseiten, drei Tabs unten auf dem iPhone |
| Auf anderem Gerät weitermachen | Aufgaben komprimiert im Link `#take=…`, ohne Server |
| QR-Code | Encoder (Byte-Modus, Stufe M, Version 1–10) |
| Sync | siehe [Sync-Format](sync-format.md) |
| Updates | Service Worker anmelden, Hinweis „Neue Version verfügbar“ |
| Start | erster Aufruf, Willkommen, Tour |

## Gespeicherte Daten

| Speicher | Schlüssel | Inhalt |
|---|---|---|
| `localStorage` | `startpage-v1` | der ganze `state` als JSON |
| `localStorage` | `startpage-sync` | Sync-Sitzung `{ code, rev, last, at }` |
| `localStorage` | `startpage-sync-url` | nur zum Testen: anderer Sync-Server |
| `sessionStorage` | `mono-reset` | Stand vor „Alles zurücksetzen“, für Rückgängig |

Felder im `state` (Standardwerte stehen bei `let state = Object.assign(…)`):

| Gruppe | Felder | Per Sync? |
|---|---|---|
| Aufgaben | `now`, `backlog`, `later`, `doneText`, `history`, `colors`, `spent`, `notes` | ja |
| Timer | `timer`, `focusMin`, `breakMin` (ja); `timerOn`, `notify`, `awake` (nein) | teils |
| Aussehen | `theme`, `looks`, `lookBase`, `variants`, `accents`, `taskScale`, `btnScale`, `timerScale`, `grid`, `shapes` | nein |
| Eigene Themes | `custom`, `customDel`, `syncThemes` | nur wenn `syncThemes` an |
| Sperre (Apps) | `siteBlock`, `lockArm`, `blockOff`, `blockCustom` | nein |
| Einführung | `tour`, `welcomed`, `boardTip`, `glowed`, `laterOpen` | nein |
| Sonstiges | `lang`, `lastDay`, `v` | nein |

- **Aufgaben haben keine IDs.** Der Text ist der Schlüssel für Farbe, Zeit und Notiz; doppelte Texte werden beim Hinzufügen abgelehnt.
  `save()` räumt Farben, Zeiten und Notizen auf, deren Aufgabe es nicht mehr gibt.
- **Alte Daten:** `state.v` zählt Umbauten; beim Laden werden alte Felder umgezogen (z. B. `mode`, `wallpaper`, `font`,
  `highlight`, `kioskColor`, `details`, `current`). Neue Umbauten dort anhängen, nie alte entfernen.

## Sprachen

- Deutsch und Englisch, Start nach Sprache des Browsers, umschaltbar in den Optionen.
- Texte im HTML tragen `data-t` (Inhalt), `data-t-aria`, `data-t-title`, `data-t-ph` (Platzhalter) oder `data-t-tip` (Text hinter dem i).
- Im Skript: `tr('schlüssel', …)`. Fehlt ein englischer Text, wird der deutsche genommen.
- Neue Texte immer in **beiden** Sprachen in `I18N` eintragen.

## Offline und Updates

- `deploy/sw.js` lädt zuerst aus dem Netz und nimmt ohne Netz die zuletzt geladene Fassung.
- **Bei jeder Änderung an ausgelieferten Dateien `VERSION` in `sw.js` hochzählen.** Daran erkennt die App die neue Fassung und
  zeigt „Neue Version verfügbar“.
- Neue Dateien, die offline gehen sollen, in `ASSETS` in `sw.js` eintragen.

## Info-Seite

`deploy/info/index.html` ist eine eigene Seite mit Vorstellung und Downloads. Sie zeigt die Versionen und Größen der Downloads;
die müssen nach einem neuen Build von Hand angepasst werden (siehe [Entwickeln](entwickeln.md#apps-bauen-und-ausliefern)).
