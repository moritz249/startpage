# Mono-Sync einrichten (einmalig, ca. 10 Minuten)

**Eingerichtet am 07.12.2026:** https://mono-sync.info249.workers.dev (KV-Namespace MONO, Cloudflare-Konto des Besitzers). Änderungen am Worker: im Ordner `sync-worker` `npx.cmd wrangler deploy` (unter PowerShell `npx.cmd` statt `npx`, weil Skripte gesperrt sind).

Der Sync-Server ist ein Cloudflare Worker mit KV-Speicher. Der kostenlose Tarif reicht für dich und ein paar Freunde locker
(KV: 100 000 Lesezugriffe und 1 000 Schreibzugriffe pro Tag).

Der Server speichert nur verschlüsselte Datenblöcke. Den Sync-Code und die Aufgaben sieht er nie.

## 1. Cloudflare-Konto

Kostenlos anlegen auf https://dash.cloudflare.com/sign-up (das musst du selbst machen).

## 2. Anmelden und Speicher anlegen

Im Ordner `sync-worker`:

```powershell
npx wrangler login
```

```powershell
npx wrangler kv namespace create MONO
```

Die ausgegebene `id` in `wrangler.toml` bei `HIER_DIE_KV_ID_EINTRAGEN` eintragen.

## 3. Hochladen

```powershell
npx wrangler deploy
```

Am Ende steht die Adresse, z. B. `https://mono-sync.DEINNAME.workers.dev`.

## 4. Adresse in die App eintragen

In `deploy/index.html` die Zeile `const SYNC_URL = '';` auf diese Adresse setzen, VERSION in `deploy/sw.js` hochzählen, pushen.
Solange `SYNC_URL` leer ist, zeigt die App den Bereich „Sync“ gar nicht an.

## Wie es funktioniert

- Die App erzeugt einen zufälligen Code (26 Zeichen Base32, etwa 130 Bit). Daraus leitet sie zwei Dinge ab:
  - die **ID** für den Server: SHA-256 von `mono-id:<code>`, als Hex
  - den **Schlüssel**: SHA-256 von `mono-key:<code>`, damit verschlüsselt sie per AES-GCM im Browser
    (pro Speichern ein neuer IV mit 12 Byte; zum Server geht `base64(IV + Geheimtext)`)
- Der Link im QR-Code hat den Code hinter `#sync=`. Dieser Teil wird vom Browser nie an einen Server geschickt.
- Synchronisiert werden die Aufgaben (Jetzt, Als Nächstes, Irgendwann, Erledigt-Liste, Farben, Fokuszeit, Notizen)
  und der Timer samt Fokus- und Pausenlänge (die jüngste Änderung gewinnt). Eigene Themes nur, wenn man das einschaltet.
  Theme-Auswahl, Größe, Schrift und die übrigen Einstellungen bleiben pro Gerät.
- Konflikte: Jeder Stand hat eine Nummer (`rev`). Hat ein anderes Gerät inzwischen gespeichert (der Server antwortet
  dann mit 409), holt die App erst dessen Stand, fügt eigene neue Aufgaben, die dort fehlen, in ihrem Abschnitt hinzu,
  vereinigt die Erledigt-Listen und speichert erneut.
- Maßgeblich ist der Code in `deploy/index.html` (Abschnitt Sync, `syncPayload` und `mergeSync`).

## Testen ohne Code-Änderung

In der Browser-Konsole der App: `localStorage.setItem('startpage-sync-url', 'https://mono-sync.DEINNAME.workers.dev')`
und neu laden. Dann erscheint der Bereich „Sync“ auch ohne eingetragene `SYNC_URL`. Wieder weg mit
`localStorage.removeItem('startpage-sync-url')`.
