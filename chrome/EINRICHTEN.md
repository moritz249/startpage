# Mono als neuer Tab (Chrome und Edge)

`chrome/Mono/` ist eine kleine Erweiterung: Jeder neue Tab öffnet Mono (moritz249.github.io/startpage). Es ist dieselbe Seite wie im normalen Tab, also auch dieselben Aufgaben und Einstellungen. Sie braucht keine Berechtigungen, liest nichts mit und hat kein eigenes Fenster.

## Einrichten

1. Den Ordner `chrome/Mono` an einen festen Platz kopieren (z. B. `C:\Users\<du>\Mono-Tab`). Nicht löschen oder verschieben, der Browser lädt die Erweiterung von dort.
2. Erweiterungen öffnen: Chrome `chrome://extensions`, Edge `edge://extensions`
3. **Entwicklermodus** einschalten (Chrome oben rechts, Edge links unten)
4. **Entpackte Erweiterung laden** und den Ordner aus Schritt 1 wählen
5. Neuen Tab öffnen. Der Browser fragt einmal, ob die Änderung der Seite für neue Tabs gewollt ist: **Behalten** bzw. **Beibehalten**

## Gut zu wissen

- Ohne Internet öffnet sich Mono trotzdem, wenn es vorher einmal geladen war (Service Worker).
- Edge kann beim Start auf Erweiterungen im Entwicklermodus hinweisen. Einfach wegklicken, die Erweiterung bleibt.
- Neue Version: Ordner ersetzen, dann auf der Erweiterungsseite bei Mono auf ↻ (Neu laden).
- Entfernen: auf der Erweiterungsseite bei „Mono – neuer Tab“ auf **Entfernen**. Die Aufgaben bleiben, sie gehören zur Seite, nicht zur Erweiterung.
