# Themes von Mono – Übersicht zum Übertragen

Alle Werte stammen aus `deploy/index.html`: `THEMES` mit `mkTheme(...)` und die CSS-Blöcke `body[data-style=…]`.
Schriften liegen in `deploy/fonts/` (alle OFL, siehe `fonts/LICENSE.md`).

## Farb-Rollen

| Rolle | Mono-Variable | Entspricht in smkfree |
|---|---|---|
| Hintergrund | `--bg` | `--paper` |
| Schrift | `--fg` | `--ink` |
| Gedämpfte Schrift | `--muted` | `--muted` |
| Linien | `--line` | `--line` |
| Fenster/Karten | `--panel` | `--receipt` |
| Akzent („nächster Schritt“) | `--accent2` / `--step` | `--blue` |
| Fehler/Löschen | `--danger` | – |
| Knopf-Ecken | `--br` 10px, `--brs` 8px | – |

Grundregel: **Farbig ist immer nur ein Ding, nämlich der nächste Schritt.** Alle anderen Knöpfe sind neutral gefüllt mit `color-mix(in srgb, var(--fg) 9%, transparent)`.

## Hell und dunkel

Jedes Theme gibt es hell und dunkel (Einstellungen → „Hell oder dunkel“: Hell / Dunkel / Automatisch, gilt für alle Themes).
Neue Gegenstücke (Dez. 2026): Kiosk dunkel (bg `#1b1b1b`, Knöpfe `#333`, Neongrün bleibt), Atelier hell (bg `#eef1ff`, Schrift und Akzent Ultramarin `#0a1eaa`, Raster in Blau), Glut hell (Verlauf `#fff1e6` → `#f0a27c`, Schrift `#2a0603`, Hauptknopf dunkel), Taktik hell (bg `#ecebe4`, Akzent Oliv `#6e6a3c`, Sucher-Ecken dunkel), anksbanks dunkel (bg `#16211e`, Tasten `#2a3a35`, Limette und Lavendel bleiben), Standard hell (bg `#eef1f2`), Nord hell (Snow Storm `#eceff4`, Akzent `#5e81ac`), Raster/Quadrat/Stijl dunkel (bg fast Schwarz, Rot `#e2553f` bzw. `#e0402f`, Stijl-Balken hell `#e8e8e8`).

## Die fünf eigenen Themes

### Papier (hell) – Standard
- Farben: bg `#fafaf9`, Schrift `#0a0a0a`, gedämpft `#6b6b6b`, Linie `#e5e5e5`, Fenster `#ffffff`, Fehler `#b42318`.
- Schrift: **Space Grotesk**, Aufgabe mit `letter-spacing: -.035em`; Timer in System-Mono.
- Akzent: wählbare Highlight-Farbe (Flieder `#9b7fd4`, Dunkelrot `#8f1d2c`, Hellgelb `#e6c229`, Salbei `#4f7a52`, Blau `#2f5fd0`); ohne Highlight schwarz.
- Look: Retro. Feine Körnung (SVG-`feTurbulence` als Hintergrund), Fenster mit 1,5px schwarzem Rand, 4px Ecken und hartem Schatten `6px 6px 0 #0a0a0a`, Knöpfe mit 6px Ecken.
- **Passt am besten zu smkfree**, das schon harte Schatten und den Quittungs-Look hat.

### Papier dunkel
- Farben: bg `#0a0a0a`, Schrift `#fafaf9`, gedämpft `#a1a1a1`, Linie `#262626`, Fenster `#141414`, Fehler `#f97066`.
- Highlight-Farben in hellerer Variante: `#c4b0f0`, `#e0707f`, `#f5e36b`, `#9cc49a`, `#86a8f0`.
- Rand `#3a3a3a`, harter Schatten in Schwarz, Körnung in Weiß.

### Kiosk – am intuitivsten
- Farben: bg `#f1f1f1`, Schrift `#111111`, gedämpft `#5e5e5e`, Linie `#d9d9d9`, Fenster `#f7f7f7`, Knöpfe `#e3e3e3` (Hover `#d4d4d4`).
- Schrift: **Instrument Serif** für Aufgabe und Titel.
- Akzent: eine knallige Farbe zur Wahl, Grün `#55f23e`, Orange `#f05a28`, Lila `#8b5cf6`, Pink `#ff4fa3` oder Blau `#2f6bff`.
- Look: alter Desktop. Graue, gefüllte Knöpfe mit 6px Ecken und Emojis davor (➕ ✅ 🗂️, Abschnitte 🎯 ⏭️ 💤); Fenster mit 1px Rand `#cfcfcf` und weichem Schatten.

### Atelier
- Farben: bg Ultramarin `#0a1eaa`, Schrift weiß, Akzent Mint `#5ff48f` mit Schrift `#0a1240`.
- Schrift: **Fraunces**, Labels mit `letter-spacing: .14em`.
- Look: Raster aus 56px-Linien in `rgba(255,255,255,.13)`. Weiße Fenster wie Sprechblasen mit 28px Ecken; darin wird umgefärbt (Schrift `#0a1240`, Flächen `#f1f3ff`). Knöpfe mit 14px Ecken.

### Glut
- Hintergrund: Verlauf `linear-gradient(180deg, #c8401a, #9e2a10 45%, #2a0603)`; Schrift weiß.
- Schrift: **Instrument Serif** für die Aufgabe; Labels und Knöpfe in **Space Mono**, Großbuchstaben, 12px, `letter-spacing: .06em`.
- Knöpfe: halbtransparent weiß mit weißem Rand, Hauptknopf weiß gefüllt mit schwarzer Schrift, 8px Ecken.
- Fenster: schwarz mit 4px Ecken; innen ist der Akzent weiß.

### Taktik
- Farben: bg `#000000`, Schrift `#f2f2ee`, gedämpft `#a3a39a`, Linie `#2e2e2a`, Khaki `#c8bf8a` (Hauptknopf), Oliv `#8a8650`.
- Schrift: **Syne** für die Aufgabe in Großbuchstaben; Labels und Knöpfe in **Space Mono** mit `letter-spacing: .08em`.
- Look: komplett eckig (0px). Sucher-Ecken (16px lange, 1,5px dicke Linien) am Bildschirmrand und an jedem Fenster; Knöpfe `#1c1c19` mit Rand `#3a3a34`.

## So nicht

Gestaltungsregeln sagen auch, wie man etwas *nicht* verwendet. Diese Punkte gelten für alle Themes:

- **Nie zwei Akzente gleichzeitig.** Farbig ist nur der nächste Schritt. Auf der Startseite leuchtet nur ein Element; die einzige Ausnahme ist der Farbpunkt einer Aufgabe.
- **Kein Akzent auf neutralen Knöpfen.** Board, Hilfe, Einstellungen bleiben gefüllt mit `color-mix(in srgb, var(--fg) 9%, transparent)`, auch beim Hover.
- **Akzent nicht für Fehler.** Löschen und Fehler nur in `--danger`, nie in der Highlight-Farbe.
- **Akzent ist die bunteste Farbe.** Alles andere (Hintergrund, Fenster, Linien) geht Richtung Grau; ist die Fläche selbst kräftig (Atelier, Glut), wird der Akzent hell und klar abgesetzt.
- **Muster nur in `body::before`** und nur aus der Schriftfarbe getönt, nie eigene Farben und nie hinter Text in Fenstern.
- **Eine Schrift für die Aufgabe, eine für Beschriftungen.** Keine dritte Schrift pro Theme (die Mono-Schrift des Timers zählt nicht).
- **Feste Plätze nicht verschieben.** „Danach“ unten rechts, Hilfe ganz rechts daneben, Aufgabe groß in der Mitte (bzw. links beim Raster).
- **Hilfetexte nur hinter dem i**, nie als sichtbarer Fließtext.
- **Keine neuen Ecken-, Rand- oder Schattenwerte erfinden.** Jedes Theme hat genau einen Satz (z. B. Papier: 1,5px Rand, 4px Ecken, `6px 6px 0` Schatten).

## Bekannte Paletten (nur Farben)

| Theme | bg | Schrift | Fenster | Akzent | Akzent 2 |
|---|---|---|---|---|---|
| Dracula | `#282A36` | `#F8F8F2` | `#21222C` | `#50FA7B` | `#BD93F9` |
| Alucard | `#FFFBEB` | `#1F1F1F` | `#EFEDDC` | `#14710A` | `#644AC9` |
| Catppuccin Mocha | `#1e1e2e` | `#cdd6f4` | `#181825` | `#a6e3a1` | `#cba6f7` |
| Catppuccin Latte | `#eff1f5` | `#4c4f69` | `#e6e9ef` | `#40a02b` | `#8839ef` |
| Nord | `#2e3440` | `#eceff4` | `#3b4252` | `#a3be8c` | `#88c0d0` |
| anksbanks | `#c7ebe1` | `#3b3550` | `#e3f5ef` | `#e1e65a` | `#cbb6ee` |

## Muster (Wallpaper)
Die Muster liegen als Ebene in `body::before` (z-index -1) und werden über `color-mix` aus der Schriftfarbe getönt. Damit passen sie zu jedem Theme.
Es gibt: Verlauf, Flecken, Wellen, Punkte, Ringe, Halbton, Kreuze. Gut angekommen sind Punkte und Wellen.
