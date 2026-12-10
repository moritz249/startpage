# Gestaltung

[← Übersicht](README.md)

## Regeln

1. **Der nächste Schritt ist sofort klar.** Farbig ist immer genau ein Ding: der nächste Schritt (Klasse `.isStep`,
   gesetzt von `updateStep()`). Alle anderen Knöpfe sind neutral.
2. **Wenig Text.** Erklärungen stehen nie als Fließtext in der Oberfläche, sondern hinter einem kleinen **i**
   (`.info` mit `data-t-tip`). Kurze Rückmeldungen („✓ notiert“, „Jetzt ist voll“) dürfen sichtbar sein.
3. **Auch müde oder abgelenkt bedienbar.** Große Tippflächen, wenige Möglichkeiten auf einmal, nichts Rätselhaftes
   (kein Symbol ohne erkennbare Bedeutung), keine mitten im Wort umbrochenen Wörter.
4. **Einfach halten.** Kleine Verbesserungen der Bedienung gern; neue Funktionen oder größere Umbauten erst vorschlagen.
5. **Ruhe beim Arbeiten.** Während der Fokuszeit blendet nach einer Weile alles aus, nur die Aufgabe bleibt.

## Barrierefreiheit

- Kontrast mindestens **4,5 : 1** für Text, in jedem Theme hell und dunkel
- Tippflächen mindestens **44 pt** auf Touch-Geräten
- Komplett per Tastatur bedienbar, sichtbarer Fokus; Board mit Pfeiltasten, Tastenkürzel hinter ⌨
- Knöpfe ohne Text haben ein `aria-label` (über `data-t-aria`)
- Zoomen mit zwei Fingern bleibt erlaubt

Geprüft wird das mit [`tests/checks.js`](../tests/checks.js), siehe [Entwickeln](entwickeln.md#testen).

## Themes

- 13 Themes, jedes hell und dunkel; Hell/Dunkel/Automatisch, Schrift, Akzentfarbe, Hintergrundmuster und Größe gelten je Theme.
- Farb-Rollen als CSS-Variablen: `--bg`, `--fg`, `--muted`, `--line`, `--panel`, `--accent2` / `--step`, `--danger`.
- Alle Werte und Schriften: [THEMES.md](../THEMES.md). Schriften liegen in `deploy/fonts/` (OFL).
- Eigene Themes speichern die aktuelle Anpassung eines Themes unter eigenem Namen und lassen sich per Sync teilen.

## Schmale Bildschirme (iPhone)

- Drei Tabs unten: Start · Board · Optionen
- Notiz öffnet sich in einem Feld direkt über der Tastatur, damit iOS nichts verschiebt
- Getestet wird in iPhone-Breite mit Touch und am Desktop (beide Läufe von `checks.js`)
