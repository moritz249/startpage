# Mono für Windows mit Fokus-Sperre

`windows/build/Mono/` enthält die App: **MonoLock.exe** und drei WebView2-Dateien von Microsoft. Den Ordner an einen festen Platz kopieren (z. B. `C:\Users\<du>\Mono`) und `MonoLock.exe` starten, gern auch eine Verknüpfung in Start oder Taskleiste anheften. Nichts zu installieren: .NET Framework 4.8 und die WebView2-Runtime sind in Windows 11 schon drin.

Beim ersten Start kann Windows SmartScreen warnen („Der Computer wurde durch Windows geschützt“), weil die App nicht signiert ist: „Weitere Informationen“ → „Trotzdem ausführen“.

## Sperren

Optionen → Timer → **„Gerät sperren beim nächsten Fokus“**, dann Play → Sicherheitsabfrage → „Sperren“. Danach fragt Windows einmal nach Adminrechten (für den Internet-Block). Bis die Fokuszeit um ist:

- nur Aufgabe, Balken und Minuten, schwarz; weitere Bildschirme schwarz
- „+ Neue Aufgabe“ geht, Board und Optionen nicht
- Windows-Taste, Alt+Tab, Alt+F4, Strg+Esc und Strg+Umschalt+Esc tun nichts; Mono bleibt immer vorne
- Strg+Alt+Entf: Task-Manager, Abmelden, Kennwort ändern, Benutzer wechseln und Herunterfahren sind ausgeblendet
- kein Internet (Firewall-Regel „MonoLock Fokus“)
- Neustart hilft nicht: Mono startet nach der Anmeldung sofort wieder gesperrt, mit der restlichen Zeit
- Uhr verstellen hilft nicht: die Restzeit läuft über eine Stoppuhr
- am Ende ertönt ein Wecker, danach ist alles wieder wie vorher; der Schalter geht von selbst aus

Lehnst du die Admin-Abfrage ab, sperrt Mono trotzdem, nur Internet und Benutzerwechsel bleiben offen.

## Nur ablenkende Seiten sperren

Milder: Optionen → Timer → **„Ablenkende Seiten sperren im Fokus“**. Dann sind während jeder Fokuszeit YouTube, Twitch, Netflix, Prime Video, Instagram, TikTok, X, Reddit und Co. gesperrt, in allen Browsern und Apps; der PC bleibt sonst normal benutzbar. Anhalten hebt die Sperre nicht auf, sie endet mit der Fokuszeit.

Beim ersten Mal fragt Windows einmal nach Adminrechten. Mono trägt die Seiten dann in die hosts-Datei ein (eigener Abschnitt „# MonoLock Anfang … Ende“) und nimmt sie am Ende wieder heraus. Für die nächsten Male legt Mono die Aufgabe „MonoBlock“ an, die ohne Abfrage startet und nach einem Neustart aufräumt. Schon offene Tabs können noch kurz weiterlaufen.

## Was trotzdem bleibt

- **Strg+Alt+Entf** lässt sich von keiner App abschalten. Übrig bleiben dort „Sperren“ und „Abbrechen“; nach dem Entsperren ist wieder Mono vorne.
- **Ein-Taste lange halten** erzwingt einen Neustart. Danach ist Mono sofort wieder gesperrt.
- **Mit genug Aufwand** (abgesicherter Modus, anderes Admin-Konto) kommt man als Admin des eigenen PCs immer heraus. Spontan abbrechen geht nicht.
- Ist die Windows-Firewall ausgeschaltet, wirkt der Internet-Block nicht.

## Falls etwas hängen bleibt

Mono räumt beim nächsten Start alte Reste selbst auf (Richtlinien, Autostart). Die Firewall-Regel und der Benutzerwechsel werden spätestens 3 Stunden nach dem Sperren freigegeben, auch wenn Mono abstürzt.

## Neu bauen

```
bash windows/build.sh
```
Braucht nur Windows (den eingebauten C#-Compiler) und Node für das Symbol. Holt beim ersten Mal WebView2 von NuGet. Ergebnis: `windows/build/Mono/`.
