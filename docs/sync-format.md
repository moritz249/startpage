# Mono-Sync: Format

[← Übersicht](README.md)

Stand: 10.12.2026. Beschreibt, wie die Web-App (`deploy/index.html`, Abschnitt Sync) mit dem Worker (`sync-worker/`) spricht.
Ein weiterer Client (z. B. die native iPhone-App) muss genau das nachbauen, damit alle Geräte dieselben Daten teilen.

Maßgeblich ist der Code. Prüfbare Beispiele liegen in [`sync-testdata.json`](sync-testdata.json), erzeugt mit den echten
Funktionen der Web-App:

```powershell
node tests/sync-testdata.mjs --check
```

Das prüft die Testdaten gegen den aktuellen Code. Wer am Sync etwas ändert, erzeugt sie mit `node tests/sync-testdata.mjs` neu.

## 1. Code

- 26 Zeichen aus dem Alphabet `0123456789abcdefghjkmnpqrstvwxyz` (Crockford-Base32 in Kleinbuchstaben, ohne i, l, o, u).
  Erzeugt aus 26 Zufallsbytes, je Byte die unteren 5 Bit, also etwa 130 Bit.
- Anzeige in Vierergruppen: `0123 4567 89ab cdef ghjk mnpq rs`.
- **Angleichen beim Eintippen** (`normCode`), in dieser Reihenfolge: Kleinbuchstaben, `o`→`0`, `i` und `l`→`1`, `u`→`v`,
  dann alles entfernen, was nicht im Alphabet ist. Gültig ist ein Code nur mit genau 26 Zeichen.
- Eingabefeld: Enthält die Eingabe `#sync=`, zählt nur der Teil dahinter.
- **Link / QR-Code:** `https://moritz249.github.io/startpage/#sync=<code>`. Der Teil hinter `#` geht nie an einen Server.

## 2. ID und Schlüssel

| | Berechnung | Form |
|---|---|---|
| Server-ID | SHA-256 von UTF-8 `mono-id:<code>` | 64 Zeichen Hex, Kleinbuchstaben |
| Schlüssel | SHA-256 von UTF-8 `mono-key:<code>` | 32 Byte roh, als AES-256-GCM-Schlüssel |

`<code>` ist immer die angeglichene Form (26 Zeichen, ohne Leerzeichen).

## 3. Verschlüsselung

- AES-256-GCM, pro Speichern ein neuer zufälliger IV mit 12 Byte, Tag 16 Byte (Standard von WebCrypto), keine Zusatzdaten (AAD).
- Klartext: der Inhalt (Abschnitt 5) als JSON-String, UTF-8.
- Übertragen wird `base64( IV[12] ‖ Geheimtext ‖ Tag[16] )`, normales Base64 mit `+/` und `=`-Auffüllung.

## 4. Server-API

Adresse: `https://mono-sync.info249.workers.dev`

| Anfrage | Antwort |
|---|---|
| `GET /v1/<id>` | `200 { "rev": n, "data": "<base64>" }`; noch nichts gespeichert: `{ "rev": 0, "data": null }` |
| `PUT /v1/<id>` mit `{ "base": n, "data": "<base64>" }` | `200 { "rev": n+1 }`, wenn `base` der aktuelle Stand ist; sonst `409` mit `{ rev, data }` des Servers |
| `DELETE /v1/<id>` | `204` (beim Wechsel auf einen neuen Code wird der alte gelöscht) |

- Höchstens 512 KB pro Block (sonst `413`), unbenutzte Blöcke verfallen nach einem Jahr.
- CORS lässt nur die Web-App und `localhost:8080` zu. Das betrifft nur Browser; eine native App schickt keinen `Origin`.
- Der Server kennt weder Code noch Inhalt, nur die ID und den verschlüsselten Block.

## 5. Inhalt

```json
{
  "now": ["Angebot schreiben"],
  "backlog": ["Steuer vorbereiten"],
  "later": ["Japanisch lernen"],
  "doneText": null,
  "history": [{ "t": "Mails beantworten", "at": 1765350000000, "ms": 1500000 }],
  "colors": { "Angebot schreiben": "red" },
  "spent": { "Angebot schreiben": 900000 },
  "notes": { "Angebot schreiben": "- Preise aus 2026" },
  "timer": { "mode": "focus", "running": true, "endsAt": 1765353600000, "left": null, "task": "Angebot schreiben", "at": 1765352100000 },
  "focusMin": 25,
  "breakMin": 5
}
```

| Feld | Bedeutung |
|---|---|
| `now`, `backlog`, `later` | Jetzt, Als Nächstes, Irgendwann: Listen von Aufgabentexten in Anzeigereihenfolge. `now` hat höchstens 3 Einträge (`MAX_NOW`), `now[0]` ist die große Aufgabe. |
| `doneText` | Gerade erledigte Aufgabe, die während der kurzen Pause angezeigt wird, sonst `null` |
| `history` | Erledigt-Liste, neueste zuerst, höchstens 300. `t` Text, `at` Zeitpunkt (ms seit 1970), `ms` gelaufene Fokuszeit, fehlt bei 0 |
| `colors` | Text → `red`, `orange`, `yellow`, `green`, `blue` oder `purple` |
| `spent` | Text → gelaufene Fokuszeit in ms (nur offene Aufgaben; beim Erledigen wandert sie nach `history[].ms`) |
| `notes` | Text → Notiz (höchstens 2000 Zeichen, leere entfallen) |
| `timer` | `mode` `focus`/`break`; `running`; `endsAt` Endzeitpunkt in ms (0, wenn angehalten); `left` Restzeit in ms beim Anhalten oder `null`; `task` Text der Aufgabe beim Start; `at` Zeitpunkt der letzten Änderung |
| `focusMin`, `breakMin` | Länge von Fokus und Pause in Minuten |
| `themes`, `themesDel` | Nur wenn „eigene Themes synchronisieren“ an ist: eigene Themes und gelöschte Theme-IDs. Für andere Clients vorerst ignorieren, aber beim Schreiben unverändert mitschicken. |

**Wichtig:**
- **Der Aufgabentext ist der Schlüssel.** Es gibt keine IDs. `colors`, `spent`, `notes` und `timer.task` verweisen über den Text,
  doppelte Texte gibt es nicht, Umbenennen heißt: alte Aufgabe weg, neue da.
- Alle Zeiten sind Millisekunden seit 1970 (UTC), wie `Date.now()`.
- Die Reihenfolge der Felder im JSON spielt für andere Clients keine Rolle.
- Es gibt **kein Versionsfeld**. Vor dem ersten weiteren Client sollte eins dazukommen (offen).
- Nicht synchronisiert: Theme-Auswahl, Größe, Schrift, Sprache und die übrigen Einstellungen.

## 6. Ablauf und Konflikte

Ein Gerät merkt sich lokal `{ code, rev, last, at }`: `rev` ist der zuletzt bekannte Stand des Servers, `last` der Inhalt dieses Stands.

1. `GET`. Ist `rev` auf dem Server größer als der eigene:
   entschlüsseln; hat sich lokal seit `last` etwas geändert, zusammenführen (`mergeSync`, siehe unten), sonst den Serverstand übernehmen.
   Danach `rev` und `last` auf den Serverstand setzen.
2. Unterscheidet sich der eigene Inhalt von `last`: `PUT` mit `base = rev`.
   Bei `200` neue `rev` und `last` merken. Bei `409` mit dem mitgeschickten Serverstand bei Schritt 1 weitermachen, höchstens 3 Versuche.

**Zusammenführen** (`mergeSync(remote, local)`, Ergebnis ersetzt den lokalen Stand):

- Grundlage ist der Serverstand.
- Jede lokale Aufgabe aus `now`, `backlog`, `later`, die auf dem Server weder offen noch in `history` ist, wird hinten an ihren
  Abschnitt angehängt (`now` nur, wenn dort weniger als 3 sind, sonst an `backlog`), mit ihrer Farbe, Zeit und Notiz.
- Lokal gelöschte Aufgaben, die der Server noch hat, bleiben also erhalten.
- `history`: Vereinigung, doppelt ist gleich bei `t` und `at`; nach `at` absteigend sortiert, höchstens 300.
- `timer`: Ist `timer.at` lokal neuer, gewinnen lokaler `timer`, `focusMin` und `breakMin`.
- `themes`: nach `id` vereinigt, jüngeres `at` gewinnt, gelöschte IDs fallen weg.

**Beim Übernehmen** eines Stands kürzt die Web-App `now` auf 3 (Überzählige vorne an `backlog`).

**Wann die Web-App synchronisiert:** 1,5 Sekunden nach jeder Änderung, beim Start, beim Zurückkehren in den Tab, wenn das Netz
zurück ist und alle 20 Sekunden, solange der Tab sichtbar ist.

## 7. Testdaten

[`sync-testdata.json`](sync-testdata.json) enthält:

- `codes`: Code → Anzeige, Link, Server-ID, Schlüssel als Hex
- `normalize`: Eingabe → angeglichener Code
- `blocks`: Code, Klartext und ein damit verschlüsselter Block. Ein neuer Client muss ihn entschlüsseln können und seine eigenen
  Blöcke müssen sich mit der Web-App entschlüsseln lassen.
- `merge`: Fälle mit `remote`, `local` und dem Ergebnis von `mergeSync`

Die Blöcke enthalten einen zufälligen IV und bleiben deshalb beim Neuerzeugen nicht gleich; `--check` entschlüsselt sie nur.
