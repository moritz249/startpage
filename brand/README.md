# Mono – Logo und CI

Festgelegt am 1. Januar 2027. Neue Seiten, Bilder und Apps halten sich daran.

## Logo

Das Logo ist der Schriftzug **mono**, klein geschrieben, mit einem Haken im Kreis als letztem „o“: eine Aufgabe, erledigt. Die Buchstaben sind Space Grotesk 600.

| Datei | Wofür |
|---|---|
| `logo/mono-on-light.svg` | auf hellem Grund |
| `logo/mono-on-dark.svg` | auf dunklem Grund |
| `logo/mono-on-blue.svg` | auf Mono-Blau |
| `logo/mono-black.svg`, `logo/mono-white.svg` | einfarbig, zum Beispiel für Druck |

Die gleichen Dateien gibt es als PNG, 2400 px breit und ohne Hintergrund.

- Der Kreis ist Mono-Blau mit weißem Haken, hell wie dunkel. Nur auf Mono-Blau dreht sich das um.
- Die Buchstaben haben die Schriftfarbe der Seite, auf der Info-Seite also Meer.
- Rundherum bleibt mindestens der halbe Kreis frei.
- Mindestbreite 60 px, im Druck 15 mm. Darunter steht das App-Icon.
- Nicht verzerren, drehen, umranden, mit Schatten versehen oder in einer anderen Schrift setzen.
- „mono“ ganz ohne Haken ist nicht das Logo.
- Für Screenreader heißt das Logo „mono“. Im Fließtext heißt die App **Mono**, mit großem M.

## App-Icon

Ein Stapel aus drei Karten mit Haken: oben die Aufgabe, die jetzt dran ist, dahinter die nächsten.

| Datei | Wofür |
|---|---|
| `icon/icon.svg`, `icon/icon-1024.png` | überall, wo das Icon farbig steht |
| `icon/icon-one-color.svg` | einfarbig, zum Beispiel für Druck oder Statusleiste |

- Die Icons der Apps und der Website erzeugt `tools/make-icons.py`, die liegen weiter dort, wo die Apps sie brauchen.
- Die wählbaren Icon-Farben der iPhone-App und das Favicon in der Akzentfarbe sind eine Einstellung der Nutzer. Nach außen gilt immer das blaue Icon.

## Farben

| Name | Hex | Wofür |
|---|---|---|
| Mono-Blau | `#2563eb` | Kreis im Logo, Hauptknopf, vordere Welle |
| Mono-Blau, Maus darüber | `#1d4fd8` | Hauptknopf |
| Hellblau | `#86a8f0` | Kachel des App-Icons, blaue Schrift auf dunklem Grund, Akzent der App im Dunkelmodus |
| Haken-Blau | `#2f5fd0` | Haken im App-Icon, Akzent der App im hellen Modus |
| Schwarz | `#0a0a0a` | Schrift auf Hell, dunkler Hintergrund |
| Weiß | `#fafaf9` | Schrift auf Dunkel, heller Hintergrund |

Nur auf der Info-Seite (Farbe „Meer“):

| Name | Hell | Dunkel | Wofür |
|---|---|---|---|
| Meer, Hintergrund | `#eaf0fe` | `#10182c` | Hintergrund |
| Meer, Schrift | `#14203d` | `#eef2fc` | Schrift |
| Sonne | `#ffc83d` | `#ffc83d` | nur Formen |
| Koralle | `#ff6a55` | `#ff6a55` | nur Formen |

- Pro Bildschirm ist genau eine Sache farbig: der nächste Schritt.
- Weiße Schrift auf Mono-Blau hat 5,2 : 1 Kontrast. Mono-Blau auf Schwarz hat nur 3,8 : 1, für blauen Text auf Dunkel deshalb Hellblau nehmen.
- Die Themes der App haben eigene Farben, siehe `THEMES.md`. Sie gehören nicht zur CI.

## Schrift

**Space Grotesk** für alles, frei nutzbar (SIL Open Font License).

| Rolle | Stärke | Laufweite |
|---|---|---|
| Große Überschrift | 700 | −0,05 em |
| Aufgabe in der App | 600 | −0,035 em |
| Knopf | 600 | normal |
| Satz unter dem Logo, Text | 400 | normal |

## Wellen

Drei Lagen Mono-Blau am unteren Rand: hinten 16 %, in der Mitte 42 %, vorne voll. Der Rest ist die Hintergrundfarbe.

| Datei | Lage hinten | Lage Mitte | Lage vorne |
|---|---|---|---|
| `waves/waves-light.svg` | `#d8e2f7` | `#a1bbf3` | `#2563eb` |
| `waves/waves-dark.svg` | `#0e182e` | `#152f68` | `#2563eb` |

Die Wellen dürfen langsam ziehen. Bei „Bewegung reduzieren“ stehen sie still. Kein Text auf der hinteren und mittleren Lage.

## Sprache

- Satz zum Logo: „Eine Aufgabe nach der anderen.“, englisch „One task at a time.“
- Ruhig und kurz, in Du-Form. Ein Satz, wo ein Satz reicht.

## Stand

Diese Stellen weichen noch ab:

- Das Willkommensbild der App zeigt „mono“ ohne Haken.
- Auf der Info-Seite ist der Kreis im Logo kleiner und die Schrift fetter. Als Blau nutzt sie `#2457e6`, im Dunkelmodus `#2f5fe0` und `#8fb0f5`.
- Die Link-Vorschau setzt den Satz in Instrument Serif.

## Dateien ändern

Quelle ist der Ordner `brand/` im Repo. Logo, Icon und Wellen schreibt `python3 tools/make-brand.py`, die Farbwerte stehen zusätzlich in `brand/tokens.json`.
