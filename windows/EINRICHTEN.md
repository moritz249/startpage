# Mono für Windows mit Fokus-Sperre

`windows/build/Mono/` enthält die App: **MonoLock.exe** und drei WebView2-Dateien von Microsoft. Den Ordner an einen festen Platz kopieren (z. B. `C:\Users\<du>\Mono`) und `MonoLock.exe` starten, gern auch eine Verknüpfung in Start oder Taskleiste anheften. Nichts zu installieren: .NET Framework 4.8 und die WebView2-Runtime sind in Windows 11 schon drin.

Beim ersten Start kann Windows SmartScreen warnen („Der Computer wurde durch Windows geschützt“), weil die App nicht signiert ist: „Weitere Informationen“ → „Trotzdem ausführen“.

## Sperre im Fokus

Optionen → Timer → **Sperre im Fokus**, drei Möglichkeiten:

- **Aus**
- **Ablenkende Seiten:** während jeder Fokuszeit sind YouTube, Twitch, Netflix, Prime Video, Instagram, TikTok, X, Reddit und Co. gesperrt, in allen Browsern und Apps. Welche Seiten, wählst du darunter selbst aus (hervorgehoben = gesperrt); eigene Seiten wie spiegel.de trägst du im Feld darunter ein. Der PC bleibt sonst ganz normal benutzbar, Mono bleibt ein normales Fenster. Anhalten hebt die Sperre nicht auf, sie endet mit der Fokuszeit. Unten erscheint kurz „Ablenkende Seiten gesperrt bis …“ – oder eine Meldung, dass es nicht geklappt hat.
- **Ganzes Gerät:** gilt nur für den nächsten Fokus, Play fragt vorher nach. Bis die Fokuszeit um ist:
  - nur Aufgabe, Balken und Minuten, schwarz; weitere Bildschirme schwarz
  - „+ Neue Aufgabe“ geht, Board und Optionen nicht
  - Windows-Taste, Alt+Tab, Alt+F4, Strg+Esc und Strg+Umschalt+Esc tun nichts; Mono bleibt immer vorne
  - Strg+Alt+Entf: Task-Manager, Abmelden, Kennwort ändern, Benutzer wechseln und Herunterfahren sind ausgeblendet
  - kein Internet (Firewall-Regel „MonoLock Fokus“)
  - Neustart hilft nicht: Mono startet nach der Anmeldung sofort wieder gesperrt, mit der restlichen Zeit
  - Uhr verstellen hilft nicht: die Restzeit läuft über eine Stoppuhr
  - am Ende ertönt ein Wecker, danach ist alles wieder wie vorher; die Auswahl springt zurück

## Einmal erlauben (Helfer)

Seiten sperren (hosts-Datei) und der Internet-Block brauchen Adminrechte. Beim ersten Mal fragt Windows deshalb einmal nach – auch wenn dein Konto kein Admin ist und du dich mit einem eigenen Admin-Konto bestätigst. Mono richtet dann einen kleinen Helfer ein:

- Kopie von Mono nach `C:\Program Files\MonoLock` (dort darf nur ein Admin etwas ändern)
- Aufgabe „MonoLockHelper“: startet beim Hochfahren mit Systemrechten und wartet im Hintergrund
- Mono schreibt nur das Ende der Sperre nach `C:\ProgramData\MonoLock`, der Helfer setzt die hosts-Einträge bzw. die Firewall-Regel und nimmt sie am Ende wieder heraus

Danach fragt Windows nicht mehr. Lehnst du ab, sperrt „Ganzes Gerät“ trotzdem, nur Internet und Benutzerwechsel bleiben offen; „Ablenkende Seiten“ sperrt dann nichts.

**Helfer entfernen** (PowerShell als Administrator):
```
schtasks /end /tn MonoLockHelper; schtasks /delete /f /tn MonoLockHelper
Remove-Item -Recurse "C:\Program Files\MonoLock", "C:\ProgramData\MonoLock"
```

## Was trotzdem bleibt

- **Strg+Alt+Entf** lässt sich von keiner App abschalten. Übrig bleiben dort „Sperren“ und „Abbrechen“; nach dem Entsperren ist wieder Mono vorne.
- **Ein-Taste lange halten** erzwingt einen Neustart. Danach ist Mono sofort wieder gesperrt.
- **Mit genug Aufwand** (abgesicherter Modus, anderes Admin-Konto) kommt man als Admin des eigenen PCs immer heraus. Spontan abbrechen geht nicht.
- Ist die Windows-Firewall ausgeschaltet, wirkt der Internet-Block nicht.

## Falls etwas hängen bleibt

Mono räumt beim nächsten Start alte Reste selbst auf (Richtlinien, Autostart). Der Helfer nimmt hosts-Einträge und Firewall-Regel heraus, sobald die Zeit um ist, spätestens nach 3 Stunden, und räumt beim Hochfahren auf.

## Neu bauen

```
bash windows/build.sh
```
Braucht nur Windows (den eingebauten C#-Compiler) und Node für das Symbol. Holt beim ersten Mal WebView2 von NuGet. Ergebnis: `windows/build/Mono/`.
