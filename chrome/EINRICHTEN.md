# Mono als neuer Tab (Chrome und Edge)

`chrome/Mono/` ist eine kleine Erweiterung: Jeder neue Tab öffnet Mono (moritz249.github.io/startpage), und ein Klick auf das Mono-Symbol in der Symbolleiste zeigt Mono als kleines Fenster mit Aufgabe, Timer, Board und Optionen. Es ist immer dieselbe Seite wie im normalen Tab, also auch dieselben Aufgaben und Einstellungen.

Der Browser zeigt als Berechtigung „Daten auf moritz249.github.io lesen und ändern“. Das betrifft nur Mono selbst: Ohne sie würde Chrome dem kleinen Fenster einen eigenen, leeren Speicher geben. Andere Seiten sieht die Erweiterung nicht.

## Einrichten

1. Den Ordner `chrome/Mono` an einen festen Platz kopieren (z. B. `C:\Users\<du>\Mono-Tab`). Nicht löschen oder verschieben, der Browser lädt die Erweiterung von dort.
2. Erweiterungen öffnen: Chrome `chrome://extensions`, Edge `edge://extensions`
3. **Entwicklermodus** einschalten (Chrome oben rechts, Edge links unten)
4. **Entpackte Erweiterung laden** und den Ordner aus Schritt 1 wählen
5. Neuen Tab öffnen. Der Browser fragt einmal, ob die Änderung der Seite für neue Tabs gewollt ist: **Behalten** bzw. **Beibehalten**
6. Symbol anheften: Puzzleteil in der Symbolleiste → Stecknadel bei „Mono – neuer Tab“

## Gut zu wissen

- Das kleine Fenster schließt sich, sobald du daneben klickst. Ein laufender Timer läuft weiter und steht beim nächsten Öffnen richtig da. Den Ton am Ende hörst du aber nur, wenn Mono irgendwo in einem Tab offen ist.
- Ohne Internet öffnet sich Mono trotzdem, wenn es vorher einmal geladen war (Service Worker).
- Edge kann beim Start auf Erweiterungen im Entwicklermodus hinweisen. Einfach wegklicken, die Erweiterung bleibt.
- Neue Version: Ordner ersetzen, dann auf der Erweiterungsseite bei Mono auf ↻ (Neu laden).
- Entfernen: auf der Erweiterungsseite bei „Mono – neuer Tab“ auf **Entfernen**. Die Aufgaben bleiben, sie gehören zur Seite, nicht zur Erweiterung.
