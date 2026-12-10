# Apps und Fokus-Sperre

[← Übersicht](README.md)

Die Apps laden die Web-App von `https://moritz249.github.io/startpage/` und zeigen sie an. Ein Update der Web-App kommt also
ohne neue App bei allen an. Die Apps ergänzen nur die **Sperre im Fokus** (Optionen → Timer):

| Auswahl | Wirkung | Android | Windows |
|---|---|---|---|
| Aus | – | ✓ | ✓ |
| Ablenkende Seiten | Gewählte Seiten sind bis zum Ende der Fokuszeit gesperrt, in allen Browsern und Apps | lokales VPN (`BlockVpn`) | `hosts`-Datei über den Helfer |
| Ganzes Gerät | Nur noch Aufgabe, Balken und Minuten bis zum Ende; gilt für einen Durchgang | Lock Task als Geräteinhaber | Vollbild, Tasten gesperrt, Firewall-Regel |

Einrichtung und was trotzdem geht: [android/EINRICHTEN.md](../android/EINRICHTEN.md), [windows/EINRICHTEN.md](../windows/EINRICHTEN.md).

## Schnittstelle `window.MonoAndroid`

Die Web-App fragt immer erst, ob es die Methode gibt (`MonoAndroid?.block`). Im Browser gibt es `MonoAndroid` nicht, dann ist der
Abschnitt „Sperre im Fokus“ ausgeblendet.

| Methode | Zweck | Android | Windows |
|---|---|---|---|
| `lock(endsAt)` | Ganzes Gerät sperren bis `endsAt` (ms) | ✓ | ✓ |
| `block(endsAt)` | Alle ablenkenden Seiten sperren | ✓ | ✓ |
| `blockSites(endsAt, liste)` | Nur diese Seiten: Kürzel und eigene Namen, mit Komma getrennt | ✓ | ✓ |
| `siteApi()` | Stand der Schnittstelle; ab `2` gehen eigene Seiten | 2 | 2 |
| `lockedUntil()` | Ende einer laufenden Sperre oder 0 | ✓ | ✓ |
| `bar(farbe)` | Farbe der Statusleiste | ✓ | tut nichts |
| `isOwner()`, `releaseOwner()` | Geräteinhaber prüfen und aufheben | ✓ | immer `false` |
| `pc` | `true` in der Windows-App | – | ✓ |

Rückrufe der Apps an die Web-App:

| Funktion | Wann |
|---|---|
| `monoBlockOk(ende)` | Seiten-Sperre läuft → Hinweis „Ablenkende Seiten gesperrt bis …“ |
| `monoBlockFailed()` | Seiten-Sperre ging nicht (z. B. keine Erlaubnis) |
| `monoLockChanged()` | Gerätesperre hat begonnen oder geendet → Timer neu zeichnen |

**Seiten-Kürzel:** `yt twitch kick netflix prime disney insta fb threads tiktok x reddit snap pin 9gag`. Die Liste steht dreimal und
muss gleich bleiben: `SITES` in `deploy/index.html`, `GROUPS` in `android/…/BlockVpn.java`, `Groups` in `windows/MonoLock.cs`.
Dort stehen je Kürzel die echten Domains.

**Neue Methoden** immer so einführen, dass ältere Apps weiterlaufen: in der Web-App auf die Methode prüfen oder `siteApi()`
hochzählen, nie eine bestehende Methode anders deuten.

## Android

- `android/`: Java, ohne Gradle; `build.sh` baut `android/build/Mono.apk` (braucht Android SDK und Java).
- `MainActivity` (WebView und Schnittstelle), `BlockVpn` (Seiten-Sperre), `AdminReceiver` (Geräteinhaber), `EndReceiver` (Ende der Sperre).
- Version in `AndroidManifest.xml` (`versionCode`, `versionName`) bei jedem Build hochzählen.

## Windows

- `windows/MonoLock.cs`: eine C#-Datei, WinForms mit WebView2. `build.sh` baut `windows/build/Mono/` (braucht nur Windows und Node).
- Die Schnittstelle ist ein kleines Skript (`Shim`), das `MonoAndroid` nachbildet und per `postMessage` an die App meldet.
- Für die Seiten-Sperre schreibt ein **Helfer** mit Systemrechten die `hosts`-Datei. Er läuft als geplante Aufgabe unter SYSTEM,
  weil das normale Konto kein Administrator ist; einmal erlauben per UAC. Der Helfer nimmt nur Namen aus `Groups` und geprüfte
  eigene Namen, er kann nichts Fremdes eintragen. Neue Helfer-Version → einmal neue UAC-Abfrage.

## Chrome und Edge: neuer Tab und kleines Fenster

`chrome/Mono/` ist eine Erweiterung (Manifest V3) mit zwei Teilen:

- **Neuer Tab:** `newtab.html` leitet auf die Web-App weiter (gleiche Adresse, gleiche Daten wie im normalen Tab).
- **Kleines Fenster:** Klick aufs Symbol öffnet `popup.html`. Es bettet die Web-App per `iframe` ein (380 × 600 px, also die
  schmale Ansicht mit Tabs unten); `popup.js` setzt den Fokus hinein, damit Tippen sofort geht.

Einzige Berechtigung ist `host_permissions` für `https://moritz249.github.io/*`. Ohne sie gäbe Chrome dem eingebetteten Mono einen
eigenen, leeren Speicher statt der Daten aus dem normalen Tab. Andere Seiten sieht die Erweiterung nicht.

Das Fenster schließt sich beim Klick daneben; der Timer läuft weiter, weil er aus Zeitpunkten rechnet. Den Ton am Ende gibt es
nur, wenn Mono irgendwo in einem Tab offen ist.

Nicht im Web Store; Einrichtung über den Entwicklermodus, siehe [chrome/EINRICHTEN.md](../chrome/EINRICHTEN.md).
Neue Version: `version` in `chrome/Mono/manifest.json` hochzählen.
