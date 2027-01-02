# Prompt zum Weitermachen

Ich habe eine kleine Aufgaben-App „Mono“ als einzelne HTML-Datei (HTML/CSS/JS, kein Framework, kein Server, Daten in localStorage), veröffentlicht als GitHub Page aus deploy/. Der komplette Code von deploy/index.html steht unten in dieser Datei.

Was sie aktuell kann:

**Stand 02.01.2027 (Erledigt als Seite mit Timeline, Version 199)**:
- Rückmeldung eines Nutzers, von Mo zum Umsetzen gegeben: Das Pop-up „Erledigt“ passt nicht bei vielen Einträgen und belohnt nicht
- Eigene Seite wie „Aufgabe bearbeiten“ (Zurück, Wischen, Tabs bleiben). Ein Abschnitt pro Tag mit Anzahl, gefüllte Haken an einer Linie, Uhrzeit und Fokuszeit. Beim Öffnen erscheinen die Haken nacheinander, mit „Bewegung reduzieren“ nicht
- „Liste leeren“ steht jetzt in ⋯ oben rechts, der Info-Text ist weg. Daten und Sync unverändert
- iPhone- und Android-App: offen (docs/parity.md)
- checks.js: TC48 angepasst. iPhone 13 412/412, Desktop 378/378. Nicht geprüft: echtes iPhone, Safari

**Stand 02.01.2027 (Erster Start mit Auswahl aus 5 Routinen, Version 198)**:
- Anlass: Rückmeldung eines Testers, von Mo zum Umsetzen gegeben: mit Routinen anfangen, Auswahl aus fünf
- Nach „Los geht’s“ kommt „Womit fängst du an?“: Morgens, Vor dem Fokus, Bewegungsrunde, Feierabend, Abend runterfahren (Vorlagen mit `top: 1`; eigene Auswahl, keine Nutzungsdaten). Ein Tipp legt die Routine an, schaltet Routinen ein und öffnet sie dort. Sie startet nicht von selbst
- „Ohne Routine“ führt wie bisher zu Start mit dem Feld für die erste Aufgabe. Fokus bleibt in beiden Fällen an
- Nach der Auswahl erscheint die Erklärung zu Routinen nicht von selbst (sie schob die Routine auf kleinen iPhones aus dem Bild), sie steht weiter unter ⓘ
- iPhone- und Android-App: offen (docs/parity.md)
- checks.js: TC50 erweitert. iPhone 13 411/411, Desktop 377/377. Dazu angesehen: iPhone SE, quer, dunkel, Englisch. Nicht geprüft: echtes iPhone, Safari

**Stand 02.01.2027 (Erledigt mittig, Meldung über dem Knopf, Version 197)**:
- Rückmeldung eines Testers: „Erledigt“ saß wegen des + links der Mitte, und die Meldung „… erledigt“ rutschte nach der Pause auf den Knopf
- Links steht jetzt ein leerer Platz so breit wie das +. „Erledigt“ und „Weiter mit …“ sind dadurch mittig und etwas schmaler
- Die Meldung steht auf Start immer über der Knopfreihe (`--homeB`). Vorher galt das nur mit Aufgabe oder in der Pause, nicht bei „Neue Aufgabe“
- checks.js: TC2 erweitert. iPhone 13 409/409, Desktop 375/375. iPhone- und Android-App: Knopf dort noch nicht mittig (docs/parity.md). Nicht geprüft: echtes iPhone, Safari

**Stand 02.01.2027 (Erster Start mit Fokus, Version 196)**:
- Wunsch Mo: „Default ist mit Fokus“, „wenn man die App zum erstmal öffnet“. Ersetzt „Erster Start immer einfach“ (Version 152)
- „Los geht’s“ öffnet Start mit dem Feld für die erste Aufgabe, danach die kurze Tour. „Einfach“ steht weiter in den Optionen. Wer Mono schon nutzt, behält seinen Modus
- Gilt auch für die iPhone- und die Android-App, dort auch nach „Alles zurücksetzen“
- checks.js: TC50 angepasst. iPhone 13 408/408, Desktop 374/374. Nicht geprüft: echtes iPhone, Safari

**Stand 02.01.2027 (Installieren: jeder Browser bekommt den passenden Hinweis, Version 195)**:
- Frage Mo: „geht nur in Safari, können wir das prüfen?“ Seit iOS 16.4 können es auch Chrome, Edge und Firefox. Apple überlässt es jedem Browser, ob er „Zum Home-Bildschirm“ anbietet
- `instKind()` erkennt den Browser. iPhone: Safari und Chrome zeigen die Animation, Edge und Firefox vier kurze Schritte, alle anderen „Öffne Mono dafür in Safari.“ mit „Link kopieren“. Vorher bekamen Edge und DuckDuckGo den Safari-Weg gezeigt
- Android: Dialog des Browsers oder Schritte wie bisher. DuckDuckGo und Browser in anderen Apps: „Öffne Mono dafür in Chrome.“
- Wer in so einem Browser schon Aufgaben hat, kann sie jetzt auch von dort mitnehmen
- checks.js: TC62 erweitert. iPhone 13 1359/1360 (auch als Safari 27), Desktop 1325/1326. TC83 schlägt im leeren Testprofil fehl, auf main genauso. Chrome-Weg nach Mos Aufnahme vom iPhone gezeichnet: „Teilen“ links neben der Adresse, dann „Mehr anzeigen“. Nicht geprüft: echte Geräte mit Edge, Firefox, DuckDuckGo. Brave auf dem iPhone kann es laut Brave-Forum nicht (Dezember 2026) und wird zu Safari geschickt

**Stand 02.01.2027 (Großer Titel wird beim Scrollen klein, Version 194)**:
- Wunsch Mo mit Aufnahme der iPhone-Einstellungen: derselbe Effekt auf dem Board und in den Optionen. Der große Titel geht mit dem Inhalt nach oben weg, der kleine wird in der Mitte scharf (`bigTitle()`, `.navT`)
- Gibt es kaum etwas zu scrollen, bleibt der große Titel stehen. Mit „Bewegung reduzieren“ nur ein- und ausblenden. Unterseiten der Optionen und Routinen unverändert
- iPhone 13 407/407, Desktop 373/373. Nicht geprüft: echtes iPhone, Safari (dort auch das Nachfedern ganz oben)

**Stand 02.01.2027 (Notizen Eintrag für Eintrag ändern, Version 193)**:
- Wunsch Mo mit Aufnahme: Einträge in der Notiz ziehen, hinzufügen und entfernen („Tim“ als „Item“ gelesen). In der Aufnahme standen beim Ändern die Zeichen `- [ ]` im Feld
- Notizen mit Schritten oder Punkten bestehen beim Ändern jetzt aus Zeilen: Tippen schreibt, Griff rechts zieht, × entfernt (mit Rückgängig), „+ Schritt“ und Enter fügen hinzu. Gilt auf der Aufgabenseite und im Fenster von Start aus. Notizen ohne Liste bleiben ein Textfeld
- Das Fenster von Start aus öffnet Listen ohne Tastatur, damit man gleich ziehen und abhaken kann
- Plätze werden wie auf dem Board einmal beim Anheben gemessen (`rowDrag()`), am Rand scrollt die Liste mit
- Start: Pfeil steht auf Höhe des nächsten Schritts statt halb über „0 von 4“, kein blauer Rahmen mehr nach dem Schließen am Handy
- Gespeichert wird weiter Markdown, der Sync bleibt gleich. iPhone- und Android-App: offen (docs/parity.md)
- checks.js: TC88 neu, TC80 angepasst. iPhone 13 1359/1359, Desktop 1325/1325. Ziehen mit simuliertem Finger in Chromium geprüft. Nicht geprüft: echtes iPhone, Safari

**Stand 02.01.2027 (Ziehen ohne Hin- und Herspringen, Version 192)**:
- Anlass: zweite Aufnahme von Mo. Zwischen den Bereichen sprang das Ziel bei ruhigem Finger hin und her: Die Lücke verschob die Überschriften, und das änderte wieder das Ziel
- Alle möglichen Plätze werden jetzt einmal beim Anheben gemessen, ohne Lücke (`dropSpots()`). Es gilt der Platz, der der Karte am nächsten ist. Nie wieder das Ziel aus der laufenden Anzeige berechnen
- Zwischen den Bereichen gibt es keine Stelle ohne Ziel mehr. Am Rechner gilt neben dem Board weiter: zurück an den alten Platz
- Karten wachsen und schrumpfen im selben Tempo wie die Zeilen, Überschriften liegen nicht mehr kurz über der Karte
- Framework7 rechnet beim Sortieren auch mit festen Plätzen, sortiert aber nur innerhalb einer Liste. Deshalb nur das Prinzip übernommen
- checks.js: TC87 neu (schlägt bei Version 191 an), TC84 angepasst. iPhone 13 397/397, Desktop 363/363. Nicht geprüft: echtes iPhone, Safari

**Stand 02.01.2027 (Nach rechts wischen = Erledigt, gleitende Tab-Markierung, Version 191)**:
- Wunsch Mo nach dem Versuch mit Framework7: auf dem Board nach rechts wischen erledigt, auch im einfachen Modus. Kurz zeigt den grünen Knopf, ab 40 % der Zeile sofort, mit Rückgängig. Routinen: weiter nur nach links
- Ebenfalls Wunsch Mo: die Markierung in der Tab-Leiste gleitet zum neuen Tab (`slideTab()`), ohne Bewegung bei „Bewegung reduzieren“
- Übrige Elemente aus Framework7 stehen in docs/ideas.md (7). Die Testseite `deploy/f7/` bleibt vorerst als Vorlage
- iPhone- und Android-App: nicht geändert
- checks.js: TC86 neu. Nicht geprüft: echtes iPhone, Safari

**Stand 02.01.2027 (Versuch mit Framework7, eigene Seite, Version bleibt 190)**:
- Wunsch Mo: ein Framework ausprobieren, nur Fokus und Board, ohne Routinen. Liegt in `deploy/f7/`, erreichbar unter …/startpage/f7/, nirgends verlinkt. Mono selbst ist unverändert
- Framework7 9.5.0 (MIT) liegt in `deploy/f7/lib/`. Eigener Speicher `mono-f7-v1`: Aufgaben werden beim ersten Öffnen einmal aus Mono kopiert, nie zurückgeschrieben. Kein Sync, keine Mitteilungen
- In Chromium in iPhone-Größe durchgespielt. Nicht geprüft: echtes iPhone, Safari, Tastatur. Verworfen: `deploy/f7/` löschen genügt

**Stand 02.01.2027 (Standard-Symbol, Version 190)**:
- Wunsch Mo: nicht jedes Mal ein Symbol wählen müssen. Neu: Optionen → Aussehen → Symbole → Standard-Symbol (`state.defIcon`, nur dieses Gerät, anfangs aus)
- Neue und aus „Erledigt“ zurückgeholte Aufgaben bekommen es. Beim Anlegen ist es vorausgewählt und lässt sich ändern oder entfernen. Bestehende Aufgaben bleiben, wie sie sind
- iPhone- und Android-App: offen (docs/parity.md)
- iPhone 13 391/391, Desktop 363/363, dazu der ganze Weg in Chromium durchgespielt. Nicht geprüft: echtes iPhone, Safari

**Stand 02.01.2027 („Erledigt“ ist immer da, Version 189)**:
- Anlass: Mo vermisste den Knopf auf dem iPhone zweimal. Auf den Screenshots fehlt nur „Erledigt“, das runde + ist da: genau so sah Start mit ausgeschaltetem „Erledigt“ anzeigen aus
- Der Schalter in ⋯ ist weg (Web-App). Ein gespeichertes „aus“ (`startDone`) wird gelöscht. iPhone- und Android-App haben ihn noch
- checks.js: TC75 angepasst. Nicht geprüft: echtes iPhone

**Stand 01.01.2027 (12 Farben für Aufgaben, Version 188)**:
- Wunsch Mo: mehr Farben. Neu: Rosa, Braun, Limette, Türkis, Indigo, Grau, auch für Routinen. Überall zwei Reihen zu sechs, Tasten 1–9 für die ersten neun
- Die nativen Apps kennen nur sechs Farben und würden andere beim Schreiben löschen. Deshalb steht in `colors` die nächste alte Farbe (Grau: keine) und in `shades` die genaue, bei Routinen `color` und `shade` (docs/sync-format.md). iPhone und Android zeigen bis zu ihrer Anpassung die alte Farbe
- Farbe lesen immer mit `colorOf(text)`, setzen mit `setColor`/`putColor`, bei Routinen `rShown(r)`
- checks.js: TC85 neu. Nicht geprüft: echtes iPhone, Sync mit einer echten nativen App

**Stand 01.01.2027 (Board auf dem iPhone stabil, Version 187)**:
- Anlass: Mos Aufnahme vom iPhone. Ausgewertet wurden Standbilder
- Ziehen: Das Board scrollte darunter mit. Während des Ziehens und Wischens ist der Scroller jetzt gesperrt (`overflow: hidden`), `autoScroll` läuft weiter. iOS lässt sich per `preventDefault` nicht mehr stoppen, wenn der Finger sich vor dem Anheben schon etwas bewegt hat
- Kam beim Ziehen ein Sync an, konnte die falsche Aufgabe verschoben werden. Das Board zeichnet jetzt erst nach dem Loslassen neu (`boardLate`) und sucht die Aufgabe nach Namen
- Ein zweiter Finger ließ eine Karte hängen. Langsames Antippen öffnet jetzt die Aufgabe
- Optik: kein blauer Schatten hinter der Karte, leere Bereiche sofort gestrichelt, Überschriften gleiten mit, „Irgendwann“ mit Abstand im Rahmen, „Löschen“ reicht bis zum Rand, kein hängender grauer Knopf, Menü nie unter der Uhr
- `body.touch` im CSS wird nirgends gesetzt, diese Regeln wirken nicht. Für Touch `@media (pointer: coarse)` nehmen
- checks.js: TC84 neu. iPhone 13 386/386, Desktop 358/358. Dazu 40 zufällige Gesten mit Sync dazwischen: nichts verloren. Nicht geprüft: echtes iPhone, Safari

**Stand 01.01.2027 (Schlankere Tests)**:
- Wunsch Mo: Tests verschlanken, Mono ist noch in der Alpha. Regeln: docs/development.md, „Testing“
- Neu: `node tests/run.mjs` prüft iPhone-Größe und Desktop gleichzeitig in vier Themes und zeigt nur Fehler. `--all` prüft alle Themes, nötig nach Änderungen an Farben, Themes oder Schriften
- GitHub: Änderungen nur an der Web-App starten die Android- und Kern-Tests nicht mehr (`web.yml` statt `core.yml`), und Branches werden nicht mehr doppelt geprüft
- Keine Prüfung gelöscht. Mit `--all`: iPhone 13 1334/1334, Desktop 1310/1310. Kein neuer Stand der App

**Stand 01.01.2027 (Erledigt bei langer Notiz, Tastatur auf dem iPhone, Version 186)**:
- Anlass: Mos Aufnahme vom iPhone (Version 182). Ausgewertet wurden Standbilder
- Mit aufgeklappter Notiz verschwanden „Erledigt“ und +, sobald Start scrollte. Vermutete Ursache: iOS schneidet `position: fixed` in einem scrollenden Container ab. `#actionsHome` steht deshalb jetzt neben `#stage`, nicht darin. Nie wieder hineinlegen
- Schritt einer Routine: Die Tastatur verdeckte Name und Dauer. Das Blatt steht jetzt darüber, ein neuer Schritt wartet wie „Neue Aufgabe“ unsichtbar oben (`kbWait`)
- Die Seite sprang beim Antippen eines Felds kurz nach unten. Mono setzt den Fokus jetzt selbst mit `preventScroll` (in der Aufnahme sprang genau dieser Weg nicht)
- Notiz auf der Aufgabenseite: Die Leiste zum Formatieren bleibt über der Tastatur. Symbolwahl: keine Lücke mehr über der Tastatur
- Eigenes Theme benennen: ohne „Name“ in Beschriftung und id, damit iOS keine Kontakte anbietet. Unterer Rand von Vorlage, Routine und Aufgabe hat denselben Farbton wie die Seite
- checks.js: TC83 neu. iPhone 13 1334/1334, Desktop 1310/1310. Tastatur nur simuliert. Nicht geprüft: echtes iPhone, Safari

**Stand 01.01.2027 (Nachtblaues Icon auf dem Home-Bildschirm, Version 185)**:
- Anlass: Mo: das hellblaue Icon passt nicht neben die dunklen Icons im Dunkelmodus. Eine Web-App kann auf dem iPhone kein zweites Icon mitgeben, deshalb eines für beide Modi (Mos Wahl): dunkelblaue Kachel, hellblaue Karte
- Neu: icons/home-*.png aus tools/make-icons.py, für apple-touch-icon, Manifeste, Meldungen und die Installier-Anleitung. Native Apps, Erweiterungen und Tab-Symbol bleiben hellblau
- Wer Mono schon auf dem iPhone hat, sieht das neue Icon erst nach erneutem Hinzufügen
- checks.js: iPhone 13 1332/1332, Desktop 1309/1309. Nicht geprüft: echtes iPhone

**Stand 01.01.2027 (Weniger Text, Version 184)**:
- Regel Mo: nie mehr Text als nötig, Nutzer lesen ihn nicht
- Routinen: Die Anleitung ist nur noch Animation, ein Satz und „Verstanden“. Der Hinweis im ersten Lauf entfällt am Handy, am Rechner nennt er nur die Tasten
- „So geht’s“, i-Texte, Tour, Tipps, leere Listen und Sync-Texte gekürzt, Deutsch und Englisch. Hinweise zu Sperre, fremden Codes und Datenspeicherung sind kürzer, aber noch da
- Entfallen: i bei „Ausrichtung“, Hinweise unter den Vorlagen und im leeren Routine-Editor
- checks.js: TC82 neu (Länge der Hinweise), TC13 angepasst. iPhone 13 1332/1332, Desktop 1309/1309. Nicht geprüft: echte Geräte, Safari

**Stand 01.01.2027 (Installieren mit weniger Text, Version 183)**:
- Regel Mo: „nie mehr Text als nötig, User lesen den Text nicht“. Steht jetzt in brand/README.md und docs/style-guide.md
- Installieren, „Aufgaben holen“ und die Frage in der App gekürzt, deutsch und englisch. Geblieben ist je ein kurzer Satz, wo Sync eingeschaltet wird und wo ein fremder Code schaden könnte
- „Im Browser nutzen“ steht nur noch da, wenn der Code von einem anderen Gerät kommt
- checks.js: iPhone 13 1331/1331 (auch als Safari 27), Desktop 1308/1308. Nicht geprüft: echtes iPhone

**Stand 01.01.2027 (Installieren auf dem iPhone als Animation, Version 182)**:
- Anlass: Mo: der Weg auf den Home-Bildschirm ist für viele zu schwer. Seine Aufnahme (iPhone 18 Pro) zeigte: Die Anleitung nannte •••, das es seit iOS 27 nicht mehr gibt. „Teilen“ steckt jetzt hinter den drei Strichen links in der Adressleiste
- `#instOv` zeigt in Safari eine gezeichnete Animation, ein Tipp nach dem anderen, nur die Stelle zum Tippen ist beschriftet. Weg je nach Safari-Version (`instPath()`), Antippen hält an, bei „Bewegung reduzieren“ eine Liste. Andere Browser auf dem iPhone behalten die allgemeinen Schritte
- Pfeil auf den echten Knopf nur, wenn die Höhe der Leiste dazu passt (`instPoints()`, aus der Aufnahme gemessen), sonst der Hinweis „Siehst du schon Teilen in der Leiste?“
- „Code kopieren“ ist dort jetzt ein kleiner Link: Der Code kommt ja schon mit. „Verstanden“ entfällt
- Info-Seite: Schritte für iPhone berichtigt (`tests/release-links.mjs`)
- checks.js: TC62 erweitert. iPhone 13 1331/1331 (auch als Safari 27), Desktop 1308/1308. In Chromium gerendert: Safari 27, 26, 18, iPad, kleines iPhone, Englisch, „Bewegung reduzieren“. Nicht geprüft: echtes iPhone und iPad, Lage des Pfeils, Wortlaut in iOS 26 und auf dem iPad

**Stand 01.01.2027 (Lesbare Versionsnummer, Version 181)**:
- Wunsch Moritz: eine Nummer, die Nutzern etwas sagt. Unter Optionen → Allgemein steht jetzt „Alpha 0.2 (181)“, ein Tipp darauf zeigt „Was ist neu“
- Entscheidung Moritz: 0.3, 0.4 … bei größeren Runden, sonst steigt nur die Zahl in Klammern. „Beta“, sobald andere mittesten, 1.0 ist die erste fertige Version. Wo das steht: [docs/development.md](docs/development.md#version-number)
- Nur Web-App, iPhone und Android folgen auf Ansage
- checks.js: TC81 neu. iPhone 13 1329/1329, Desktop 1308/1308. Nicht geprüft: echte Geräte, Safari

**Stand 01.01.2027 (Markdown in Notizen, Version 180)**:
- Wunsch Moritz: Notizen ausbauen statt eines eigenen Schritte-Features, „bisschen wie Obsidian“. Gewählt: „Kleines Markdown“, dazu eine Leiste zum Antippen
- Notizen zeigen Überschriften, Listen, Schritte zum Abhaken (`- [ ]`), fett, kursiv, unterstrichen, durchgestrichen und Links. Beim Schreiben sieht man die Zeichen
- Mit Schritten zeigt Start nur den nächsten offenen, aufgeklappt die ganze Notiz. Das Board zeigt „1 von 3 · nächster Schritt“
- Im leeren Notizfeld steht „Zu groß? Zerlege die Aufgabe in kleine Schritte.“
- Der Sync bleibt gleich, Notizen sind weiter einfacher Text. iPhone- und Android-App zeigen `[ ]`, `#` und `*` als Text, bis sie dran sind (Entscheidung Moritz: erst die Web-App; docs/parity.md). Laut Code behalten beide die Zeichen beim Sync und Bearbeiten
- checks.js: TC80 neu, TC14 angepasst. iPhone 13 1328/1328, Desktop 1307/1307. Nicht geprüft: echtes iPhone, Safari, Tastatur über der Leiste

**Stand 01.01.2027 (Theme-Store, Version 179)**:
- Wunsch Moritz: weniger ähnliche Themes in der Auswahl, dafür ein kleiner „Store“, nur ein Klick entfernt. Gestrichen wird keins
- Fest dabei (`BASE_TILES`): Papier, Kiosk, Bauhaus, Ultra, anksbanks, tokyonight, Desert. Die übrigen zehn (`STORE_TILES`) stehen unter Aussehen → „Theme-Store“ (vorher „Alle Themes“)
- + fügt ein Theme hinzu und zieht es an, ✓ entfernt es, Anpassungen bleiben gemerkt (`state.added`, nur dieses Gerät). Tippen aufs Bild probiert es in der echten App aus, hell und dunkel (`tryTheme`); „Zurück“ oder Neuladen stellt das alte wieder her
- Wer ein Store-Theme nutzt oder angepasst hat, behält es in der Auswahl. Kommt eins per Sync, wird es automatisch hinzugefügt. Die Werte in `THEMES` nie löschen: `mergeThemes` verwirft sonst eigene Themes, die darauf aufbauen
- Nur Web-App. Der Store für iPhone und Android ist fertig geschrieben, wartet aber, bis Moritz ihn freigibt: `git revert 38a2316` holt ihn zurück (Android war in der CI grün, iPhone nie gebaut)
- checks.js: TC78 neu, TC49, TC64, TC70 angepasst. iPhone 13 1318/1318, Desktop 1297/1297. Nicht geprüft: echte Geräte, Safari

**Stand 01.01.2027 (Fünf neue Schriften, Version 178)**:
- Wunsch Moritz: mehr Schriften für die Themes, die passen und sich klar unterscheiden. Neu zur Wahl unter Optionen → Schrift, in Web, iPhone und Android: Inter (klar, wie Helvetica), Nunito (rund), Oswald (schmal, Plakat), Bitter (kräftige Serifen), Caveat (Handschrift). Kein Theme ändert dadurch seine eigene Schrift
- Alle unter OFL, selbst ausgeliefert: [deploy/fonts/LICENSE.md](deploy/fonts/LICENSE.md). Caveat ist um 25 % vergrößert, sonst wirkt sie viel kleiner als die anderen. Die fünf Dateien machen den Offline-Speicher rund 230 KB größer
- checks.js: TC79 neu (Schriften aus Dateien laden). iPhone 13 1312/1312, Desktop 1291/1291. Nicht geprüft: echte Geräte, Safari

**Stand 01.01.2027 („Neue Aufgabe“: Farben enger beisammen, Version 177)**:
- Rückmeldung Moritz vom iPhone: zu viel Platz zwischen den Farben. Sie stehen jetzt als Gruppe links statt über die ganze Breite, mit „Als Fokus“ etwas größer
- iOS bot beim Feld Kontakte an, vermutlich wegen „Name“ in der Beschriftung für Screenreader. Das Wort ist dort und bei „Aufgabe bearbeiten“ weg
- checks.js: iPhone 13 1302/1302, Desktop 1281/1281. Nicht geprüft: echtes iPhone, vor allem der Kontakt-Vorschlag

**Stand 01.01.2027 (Fedora-App 0.1.1: Vollbild)**:
- Wunsch Moritz: Vollbild ein und aus, mit F11 oder Knopf in der Titelleiste. Im Vollbild erscheint der Knopf, wenn der Mauszeiger an den oberen Rand kommt
- Signatur für das RPM ist vorbereitet, aber zurückgestellt (Entscheidung Moritz): [docs/ideas.md](docs/ideas.md), Punkt 5
- Geprüft auf Fedora 45 im Container: Taste, beide Knöpfe, helle und dunkle Titelleiste. Nicht geprüft: GNOME, KDE, Touch

**Stand 01.01.2027 (Start anpassen, Version 176)**:
- Wunsch Moritz: Fokus-Screen modularer, ohne zu überladen. Aus drei Entwürfen „Bausteine stapeln“ gewählt
- ⋯ → „Start anpassen“ (auch Optionen → Fokus): bis zu drei Bausteine (Fällig am, Timer, Notiz, Danach, neu „Heute geschafft“) wegnehmen, hinzufügen und über oder unter die Aufgabe ziehen, auch mit den Pfeiltasten. Ohne eigene Wahl bleibt die Anordnung wie vorher. Gilt für dieses Gerät. Am quer gehaltenen Handy fallen Zeilen über der Aufgabe weg, damit sie sichtbar bleibt
- „Danach“ steht jetzt als Zeile bei der Aufgabe statt oben am Rand, das Datum hat ein Kalender-Symbol. Die Schalter für Notiz, Datum und „Nächste Aufgabe“ sind aus dem Menü ⋯ dorthin gezogen
- „Heute geschafft“ zählt heute Erledigtes und was in „Jetzt“ steht, nicht „Als Nächstes“
- iPhone- und Android-App: offen (docs/parity.md)
- checks.js: TC78 neu, TC75 angepasst. iPhone 13 1302/1302, Desktop 1281/1281. Ziehen mit simulierter Maus und simuliertem Finger in Chromium geprüft. Nicht geprüft: echte Geräte, Safari

**Stand 01.01.2027 (Fenster „Neue Aufgabe“ ruhiger, Version 175)**:
- Wunsch Moritz: das Fenster optimieren. Gewählt aus drei Entwürfen: „A: Ruhiger, alles mit einem Tipp“, dabei den Platz besser nutzen
- Name groß und Notiz ohne Kästen, kein sichtbarer Titel mehr. Tage über die ganze Breite, Erinnerung als Glocke dahinter (an: mit Uhrzeit), Farben und Knopf in einer Zeile; mit „Als Fokus“ zwei Zeilen
- „Hinzufügen“ trägt die Farbe für den nächsten Schritt und ist blass, bis ein Name dasteht. Ein Klick darauf ohne Namen schließt nicht mehr. Kein „×“ bei den Farben: ein zweiter Tipp nimmt die Farbe weg
- checks.js: TC52 und TC77 ergänzt. iPhone 13 1296/1296, Desktop 1275/1275. Nicht geprüft: echtes iPhone

**Stand 01.01.2027 (Info-Seite und App aus einem Guss, Version 174)**:
- Wunsch Moritz: Animation nur ein Durchgang, danach Ruhe, leichte Bewegung beim Hovern; Website geht stimmig in die Landingpage der App über; aus den Einstellungen einfach zur Landingpage; Logo mit dem Haken im letzten o
- Info-Seite: Dreieck, Quadrat, Kreis einmal (rund 8 s), der Kreis bleibt. Wellen ziehen ruhig weiter wie in der App. Unten neu: Knopf „Los geht’s“
- Willkommensbildschirm: Logo „mon✓“, Hintergrund und Schrift in „Meer“ wie auf der Info-Seite. Beide nutzen Mono-Blau `#2563eb`. Beim Wechsel fließen die Wellen ineinander (View Transition; ältere Browser wechseln einfach)
- Optionen: „Downloads“ heißt jetzt „Website“ und öffnet die Info-Seite, deren Knopf das Gerät kennt
- Nicht geprüft: echte Geräte, Safari

**Stand 01.01.2027 (Logo und CI festgelegt)**:
- Wunsch Moritz: das richtige Logo und die CI mit allen Farben einmal festhalten. Logo ist „mono“ mit dem Haken im letzten o, Form wie in der Link-Vorschau. Die erste Fassung am selben Tag war der Schriftzug ohne Haken, das war falsch gelesen
- Neu: `brand/` mit Logo (für hell, dunkel, blau und einfarbig), Icon, Wellen, Farben und Regeln, erzeugt von `tools/make-brand.py`. Mono-Blau ist `#2563eb`
- Geprüft: Logo deckungsgleich mit dem der Link-Vorschau. Willkommensbild und Info-Seite folgen der CI, die Link-Vorschau weicht nur in der Schrift des Satzes ab
- iPhone und Android: Logo auf dem Willkommensbild. Tests in der CI, echte Geräte nicht geprüft

**Stand 31.12.2026 (Info-Seite: Wellen und Bauhaus-Formen)**:
- Wunsch Moritz: Demo raus, minimalistischer, Bauhaus, Wellen aus der App, animiert, kein Grün. Gewählt nach mehreren Runden: Entwurf C, Form „Modern“, Farbe „Meer“
- Ein Knopf für das eigene Gerät („Für Windows laden“), darunter „Andere Geräte“ und „Teilen“. Die Geräteliste klappt erst auf Wunsch, nach dem Laden oder über `info/#download` auf
- Kreis, Quadrat, Dreieck tauchen nacheinander aus den Wellen auf und werden abgehakt. Nur CSS; „Bewegung reduzieren“ zeigt ein stehendes Bild
- Geprüft in Chromium mit den Kennungen von iPhone, Android, Windows, Mac, Fedora und Linux, hell und dunkel, 320 bis 1800 px, auch ohne JavaScript. Nicht geprüft: echte Geräte, Safari

**Stand 31.12.2026 (Aufgabe in den Fokus ziehen, Version 173)**:
- Wunsch Moritz: „Als Nächstes“ soll man in der großen Ansicht in den Fokus schieben können. Bisher ging Ziehen nur innerhalb der Liste neben dem Fokus
- Beim Ziehen einer Zeile erscheint um die große Aufgabe ein gestrichelter Rahmen „Als Fokus setzen“. Loslassen macht die Aufgabe zum Fokus, auch aus „Jetzt“ und „Irgendwann“. Ist „Jetzt“ voll (3), rückt die letzte nach „Als Nächstes“
- checks.js: TC41 ergänzt. iPhone 13 1295/1295, Desktop 1274/1274. Dazu mit simulierter Maus in Chromium: Liste rechts und unten, hell und dunkel, Abbrechen mit Esc. Nicht geprüft: Firefox, Safari, iPad

**Stand 31.12.2026 (Neue Aufgabe wie in der iPhone-App, Klick öffnet Aufgaben, Version 172)**:
- Wunsch Moritz: Aufgaben in der Web-App anlegen wie in der iPhone-App; beim Symbol ließ sich keine Farbe wählen. „Neue Aufgabe“ hat jetzt Notiz, Farbe, „In 1 Woche“, Erinnerung und „Als Fokus“. Die Farben stehen auch oben in der Symbol-Auswahl, ebenso bei „Aufgabe bearbeiten“
- Ein Klick auf eine Aufgabe öffnet sie, am Computer auf dem Board (vorher Doppelklick) und in der Liste neben der Aufgabe (vorher Menü, das bleibt bei ⋯ und Rechtsklick). Die Zeile bleibt für die Tasten ausgewählt
- Kreise zum Abhaken: Schalter jetzt auch in den Optionen (Fokus → Board bzw. Liste), nicht nur unter ⋯ auf dem Board. Gilt auch für die Liste neben der Aufgabe
- Anders als die iPhone-App fragt die Web-App beim Schließen nicht nach, ob der Text verworfen werden soll
- checks.js: TC77 neu. iPhone 13 1295/1295, Desktop 1272/1272. Nicht geprüft: echtes iPhone

**Stand 31.12.2026 (App für Fedora, Alpha 0.1)**:
- Wunsch Moritz: eine Fedora-App, nur als Hülle um die Website, mit seriösem Ort für den Download. Neu: `linux/`, ein RPM (`mono-todo`, weil `mono` bei Fedora die .NET-Laufzeit ist) mit einem Python-Fenster um die Web-App (GTK 4, WebKitGTK)
- Titelleiste in der Farbe des Themes, Benachrichtigungen über den Desktop (Klick holt das Fenster nach vorn), fremde Links im Browser, eigener Speicher. Keine Fokus-Sperre
- `fedora.yml` baut, installiert und startet das RPM auf Fedora 44 und 45 und legt es als GitHub-Vorab-Release `fedora-<Version>` ab. Info-Seite und README haben eine Zeile dafür
- Paket ist nicht signiert: `dnf install` klappt mit Hinweis, `rpm -i` lehnt es auf Fedora 45 ab
- Geprüft im Fedora-45-Container: Installation, Start, zweiter Start ohne Netz, Speicher, Links, Benachrichtigungen, Zwischenablage. Nicht geprüft: echter Desktop (GNOME, KDE), Ton, Doppelklick auf das RPM

**Stand 30.12.2026 (Mono teilen: leichter zu erreichen, Version 171)**:
- Wunsch Moritz: Teilen soll einfacher zu erreichen sein, auch die Info-Seite. „Mono teilen“ steht jetzt direkt in den Optionen statt unter „Allgemein“ (iPhone: vorher „Hilfe & Feedback“)
- Zwei Zeilen: die App (deutsch mit `de/`, für die deutsche Vorschau, jetzt auch in den nativen Apps) oder die Info-Seite. Ein Tipp öffnet das Teilen-Menü des Systems; wo es keins gibt, klappt in der Web-App das eigene Menü auf (Link kopieren, WhatsApp, Telegram, E-Mail)
- checks.js: TC36 ergänzt. iPhone 13 1290/1290, Desktop 1267/1267. iPhone- und Android-App: Tests in der CI. Nicht geprüft: echte Geräte

**Stand 30.12.2026 (Board während einer laufenden Routine, Version 170)**:
- Wunsch Moritz: Ein Schritt kann „To-do-Liste schreiben“ heißen, dafür muss man ans Board kommen. Idee: nach unten wischen
- Laufenden Schritt nach unten wischen: Board (bzw. Liste) geht auf, die Routine läuft weiter, die Leiste unten führt zurück. Web, iPhone und Android
- iPhone und Android: Der Pfeil oben links führt jetzt direkt zum Board statt zu den Routinen. Die Tab-Leiste bleibt dort während des Ablaufs ausgeblendet
- checks.js: TC76 neu (nur Touch). iPhone 13 1289/1289, Desktop 1266/1266. Native Apps: Tests in der CI. Nicht geprüft: echte Geräte

**Stand 30.12.2026 (Info-Seite neu: blaue Bänder, viel weniger Text)**:
- Wunsch Moritz: Die Seite soll besser aussehen, weniger Text, andere Farben, Bereiche klarer trennen. Gewählt aus drei Entwürfen: „A: Blaue Bänder“
- Jeder Bereich ist ein Farbband über die ganze Breite. Weg sind „Idee“ und die ausführliche Ablauf-Grafik (`workflow-*.webp`)
- Downloads: eine Zeile je Gerät, das eigene oben. Antippen klappt die Schritte auf, „Laden“ auch. „Teilen“ steht groß neben „Mono öffnen“ und teilt die Info-Seite selbst (sonst Link kopieren)
- Geprüft in Chromium mit den Kennungen von iPhone, Android, Windows und Mac, hell und dunkel, 320 bis 1800 px. Nicht geprüft: echte Geräte, echtes Teilen-Menü

**Stand 30.12.2026 (Sync-Seite „Geräte zuerst“, Version 167)**:
- Moritz wählte aus drei Entwürfen C: Die Seite zeigt Stand und Geräte. QR-Code, Code und Link stehen nur noch unter „Gerät hinzufügen“ (Web `devOv`, iPhone `AddDevice`, Android `AddDevice`)
- „Einschalten“ und „Neuer Code“ führen direkt dorthin. Web: meldet, wenn das neue Gerät verbunden ist; Link über das Teilen-Menü, sonst kopieren
- checks.js mit eingeschaltetem Sync: Desktop 1264/1264, iPhone 13 1286/1286. Verbinden zweier Browser gegen einen nachgebauten Server geprüft. Nicht geprüft: echte Geräte

**Stand 30.12.2026 (Sync: Code kopieren, Nachfragen, Version 167)**:
- Wunsch Moritz: Der Code muss kopierbar sein. Knopf „Code kopieren“ in Web, iPhone und Android
- „Neuer Code“ trennt alle anderen Geräte und fragt deshalb jetzt auch in Web und Android vorher nach. Android kann die Daten vom Server löschen, wie Web und iPhone
- checks.js: TC36 ergänzt. Nicht geprüft: echte Geräte

**Stand 30.12.2026 (Link-Vorschau: wieder große Karte in WhatsApp?, Version 163)**:
- Vom Windows-Rechner geschickt, zeigte WhatsApp die neue Karte klein und quadratisch statt groß. Maße, Dateigröße und Adresse erfüllen die Vorgaben von Meta (unter 600 KB, ab 300 px Breite)
- Ursache nicht belegt, vermutlich das Absendegerät. Die Unterschiede zum alten Bild sind trotzdem weg: RGB statt Farbpalette, kein `?v=2`, neue Dateinamen `share-en.png` und `share-de.png` gegen gespeicherte Bilder (vorher `og.png`, `og-de.png`)
- Bild umgebaut (Wahl Moritz: „Mittig, passt immer“): Logo und Satz oben, Handy darunter, alles in den mittleren 630 px. So schneidet auch die quadratische Karte nichts ab
- Nicht geprüft: echte Karte in WhatsApp

**Stand 30.12.2026 (Neue Link-Vorschau in zwei Sprachen, Version 161)**:
- Wunsch Moritz: Vorschaukarte beim Teilen (WhatsApp usw.) überarbeiten; gewählt: Handy mit der App, Logo mit Haken als letztes o, Satz in Instrument Serif. Das alte Bild zeigte noch die alte Oberfläche. Farbe Blassblau, Beispielaufgabe „Konzept schreiben“ / „Write the draft“
- Zwei Karten: `/startpage/` englisch (`share-en.png`), `/startpage/de/` deutsch (`share-de.png`). Eine Vorschau kennt die Sprache des Empfängers nicht, deshalb braucht jede Sprache eine eigene Adresse. `de/` leitet nur zur App weiter
- „App teilen“ nimmt den Link passend zur App-Sprache (`SHARE_URL`). Von Hand kopiert: englische Karte. Info-Seite: deutsche Karte. Die nativen Apps teilen weiter den normalen Link
- checks.js: TC36 ergänzt. iPhone-Breite deutsch 1012/1012, englisch 1011/1012 (TC21 layout/list), Desktop 1256/1258 (TC2 taktik); diese Fehler gab es vorher schon. Nicht geprüft: echte Karte in WhatsApp

**Stand 29.12.2026 (Downloads in den Optionen, Version 160)**:
- Moritz musste den Android-Download auf dem iPhone suchen: Optionen → „Downloads“ öffnet jetzt die Info-Seite beim Download (`lnkGet`). Die Info-Seite gibt es nur auf Deutsch
- Nur in der Web-App, die nativen Apps bekommen die Zeile nicht (docs/parity.md)
- checks.js: TC36 ergänzt. iPhone 13 1014/1014, Desktop 1257/1257. Nicht geprüft: echtes iPhone

**Stand 29.12.2026 (Info-Seite: Downloads übersichtlicher)**:
- Wunsch Moritz: „bessere Übersicht über die Downloads? Intuitiver?“
- Statt fünf großer Karten eine Zeile je Gerät, geordnet nach Handy, Computer, ohne Installation. Rechts ein Knopf, der sagt, was passiert (Einrichten, Laden, Öffnen)
- Das eigene Gerät steht oben als „Für dein Gerät“, die Schritte sind dort aufgeklappt. Mac und Linux: Browser
- „So geht’s“ je Zeile auf Deutsch, darin auch Version, Größe und Link zur Anleitung. Oben auf der Seite ist „Herunterladen“ jetzt ein Knopf
- Geprüft in Chromium mit den Kennungen von iPhone, Android, Windows und Mac. Nicht geprüft: echte Geräte

**Stand 27.12.2026 (iPhone-App, Feedback Teil 2)**:
- Notizen mit Aufzählung, fett, unterstrichen, durchgestrichen: Leiste über der Tastatur, gespeichert als einfacher Text (docs/sync-format.md). Web und Android zeigen die Zeichen noch roh
- „Jetzt“ ist leer ohne Text. Kreis zum Abhaken lässt sich ausblenden. Symbol einer Aufgabe: Tipp darauf oder ⋯. Auf Start wächst es mit dem Text
- Symbol der Aufgabe auch im Widget, auf dem Sperrbildschirm und in der Dynamic Island (Mos Stichpunkt „Symbol iPhone lockscreen“ so gelesen)

**Stand 26.12.2026 (iPhone-App, erstes Feedback vom Gerät)**:
- „Erledigt“ auf Start und die erledigten Aufgaben am Ende des Boards lassen sich über ⋯ ausblenden; beides liegt dann in ⋯
- Notiz gleich beim Anlegen, auch im schnellen Feld vom Sperrbildschirm
- Timer anhalten und fortsetzen in der Live-Aktivität, in der Dynamic Island und im Widget. Das Widget zeigt den Hintergrund von Start
- Mono selbst sperren: kann iOS ab Version 18, deshalb nicht eingebaut. Sperre anderer Apps: braucht weiter ein bezahltes Apple-Konto
- Web und Android dafür: offen (docs/parity.md). Nicht geprüft: Widget und Live-Aktivität auf einem echten iPhone

**Stand 26.12.2026 (Flachere Wellen, Version 158; iPhone-App nach dem ersten Test überarbeitet)**:
- Wunsch Moritz nach dem Test auf dem iPhone. Web: Wellen halb so hoch und rund statt spitz (Kontrollpunkte wie bei einem Sinus)
- iPhone-App: + unten rechts, ⋯ oben rechts mit den Einstellungen des Bildschirms, Sortieren und Filtern nach Datum, Wischen zwischen Start, Board und Routinen, Leiste unten nur mit Symbolen, Board mit drei Flächen statt Zählern, laufende Routine nur mit dem Schritt (Zurück, Erledigt, Überspringen), Einstellungen nach Bereichen benannt, Hintergrund nur auf Start und in der laufenden Routine
- iPhone, Fokus-Screen (Moritz: Variante B): Timer anfangs aus und über ⋯ einschaltbar, dann als kleine Kapsel unter der Aufgabe; unten immer „Erledigt“ und + in einer Reihe. „Neue Aufgabe“ vom Sperrbildschirm öffnet nur ein Feld mit Tastatur. Zeit im Widget größer
- Web und Android dafür: offen (docs/parity.md)
- checks.js: iPhone 13 1051/1051, Desktop 1021/1027 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 25.12.2026 (Hintergrund: Stärke und Tempo, Version 157)**:
- Wunsch Moritz: mehr Individualität bei den Hintergründen; aus drei Vorschlägen „1“
- Stärke Zart / Normal / Kräftig (0,6 / 1 / 1,4), Tempo Ruhig / Mittel / Lebhaft (1 / 2 / 3,5). Gilt für alle Themes auf diesem Gerät (`state.wpPower`, `state.wpSpeed`), Attribute `data-wps`, `data-wpv` am body
- Die Farbanteile stehen als Variablen `--wp6` … `--wp75` ausgeschrieben, weil ältere Safari-Versionen in `color-mix` nicht rechnen können. Bei „Kräftig“ wird `--muted` dunkler, damit kleine Texte lesbar bleiben
- iPhone-App: dasselbe. Android: offen (docs/parity.md)
- checks.js: TC42 ergänzt. iPhone 13 1051/1051, Desktop 1021/1027 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 25.12.2026 (Routinen so schlank wie der Fokus-Screen, Version 156)**:
- Wunsch Moritz: „Routinen überarbeiten, vereinfachen. Ähnlich wie Fokus-Screen“
- Ablauf: Schritt, Fortschrittslinie, „Danach“. Unten „Erledigt“ als einziger großer Knopf an derselben Stelle wie auf Start, darunter Pause mit Restzeit und „Überspringen“ (`.rrBig`, `.rrRow`, `.rrQuiet`). Seltenes liegt hinter ⋯ (`rrMore`): ± 1 Minute, vorheriger Schritt, vorlesen, beenden. „Schritt 1 von 4“ und „Fertig um“ sind weg
- Ein zweiter Tipp in den ersten 0,6 s nach einem Schrittwechsel zählt nicht (`rrTwice`)
- Abschluss: „Fertig“ groß, „Zurück“ und „Schritt nachholen“ klein, die Zeiten je Schritt zugeklappt
- Editor: „Starten“ groß, darunter Endzeit und „+ Schritt“. Keine Nummern, „optional“ steht am Schritt statt Kursivschrift mit Erklärung. Im Schritt liegen Verschieben, Duplizieren, Entfernen hinter ⋯
- Liste: nur noch Uhrzeit und Dauer. Desktop: Die Leiste unten verdeckt „Starten“ und „Speichern“ nicht mehr
- checks.js: TC75 neu, TC28, TC33, TC37 angepasst. iPhone 13 1050/1050, Desktop 1020/1026 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 24.12.2026 (Sync und Rückgängig: drei Fehler aus dem Review, Version 155)**:
- Erledigte und gelöschte Aufgaben kommen nicht mehr zurück, wenn zwei Geräte gleichzeitig etwas ändern. `mergeSync(remote, local, base)` vergleicht jetzt mit dem letzten gemeinsamen Stand (`sync.last`). Auch Verschieben, Notiz, Farbe und Datum bleiben so erhalten. Haben beide dasselbe geändert, gilt der Server. Beim ersten Verbinden gibt es keinen gemeinsamen Stand, dann wird wie bisher nur ergänzt
- „Rückgängig“ nimmt nur die eigene Änderung zurück. Was inzwischen vom anderen Gerät kam, bleibt (`undoState`, Abgleich in `applySync`)
- Aufgaben namens „constructor“, „toString“ oder „__proto__“ legen das Board nicht mehr lahm: Die Tabellen je Aufgabentext haben keinen Prototyp mehr
- Kotlin-Kern gleich geändert (`Merger.merge` mit `base`), 9 neue Fälle in `docs/sync-testdata.json`, Format beschrieben in `docs/sync-format.md`
- checks.js: TC73 und TC74 neu. iPhone 13 1042/1042, Desktop 1013/1019 (bekanntes TC2 von main). Dazu zwei Browser mit nachgebautem Server durchgespielt. Nicht geprüft: echte Geräte. Offen: Der Server-Speicher (Workers KV) kann kurz einen alten Stand liefern, dann kann bei gleichzeitigen Änderungen weiterhin etwas verloren gehen

**Stand 24.12.2026 (Fokus-Screen: ein großer Schritt, Version 154)**:
- Moritz hat aus drei Entwürfen „Ein großer Schritt“ gewählt. Gilt am Handy (bis 600 px), Tablet und Desktop bleiben
- Unten steht genau ein großer farbiger Knopf: „Fokus starten“, bei angehaltenem Timer „Weiter“, im Fokus „Erledigt“. Darunter klein in einer Zeile „Erledigt“ oder Pause und Restzeit, rechts „Neue Aufgabe“ (`body.timerBig`, `--bigH`, `--rowS`). Ohne Timer ist „Erledigt“ der große Knopf
- „Erledigt“ rückt an die Stelle von „Fokus starten“: Ein zweiter Tipp in den ersten 0,6 s zählt nicht
- Weg am Handy: Platzhalter-Smiley (Symbol über die Aufgabe wählen), Knöpfe für ruhige Ansicht (Doppeltippen) und Größe (zwei Finger oder Optionen). Der Fortschritt steht als Linie unter der Aufgabe
- checks.js: TC59 neu gefasst, TC43 angepasst. iPhone 13 1038/1038, Desktop 1009/1015 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert

**Stand 24.12.2026 (iPhone: Sync kommt bei der Installation mit, Version 153)**:
- Wunsch Moritz: Code am PC gescannt, in Safari zum Home-Bildschirm hinzugefügt, die App war nicht gesynct. Unerfahrene sollen es sofort verstehen, „Code ist lang“
- Ursache: iOS trennt den Speicher von Safari und App, und die App startete immer an der Adresse ohne Code
- Scannen öffnet jetzt gleich die Anleitung zum Installieren. Die Seite nennt dabei `install.webmanifest` ohne `start_url`, damit startet die App an der Adresse mit dem Code. Beim ersten Öffnen fragt sie „Deine Aufgaben laden?“, danach nicht mehr
- Reserve ohne Eintippen: „Code kopieren“ in Safari, in der App „Aufgaben von anderem Gerät holen“ → „Code einfügen“ (Willkommensbild und Sync-Seite)
- Wer im iPhone-Browser schon Aufgaben ohne Sync hat, bekommt „Aufgaben mitnehmen“ (schaltet Sync ein) oder „Ohne Aufgaben installieren“
- Sync-Code und Server unverändert: Ein kürzerer Code wäre leichter zu erraten, ein Einmal-Code bräuchte den Server
- Solange die Anleitung offen ist, steht der Code in der Adresszeile. Wer die Seite dann verschickt, verschickt den Zugang mit
- checks.js: TC62 angepasst, TC72 neu. iPhone 13 1038/1038, Pixel 7 1038/1038, Desktop 1009/1015 (bekanntes TC2). Ganzer Weg in Chromium mit nachgestelltem Server geprüft. Nicht geprüft: echtes iPhone, also ob Safari die Adresse samt Code wirklich übernimmt

**Stand 24.12.2026 (Fokus-Screen, Einstellungen und eigene Themes, Version 152)**:
- Wünsche Moritz aus dem Review: weniger auf dem Fokus-Screen, Symbole ganz abschaltbar, Einstellungen in beiden Modi gleich, eigenes Theme mit Farben, Hintergrund, Schrift, Symbolen und Namen
- Routinen sind ein eigener Schalter in den Optionen (`routOn`, für Neue aus, nur dieses Gerät). Aus blendet sie nur aus, es wird nichts gelöscht
- Beim ersten Wechsel auf „Mit Fokus“ zeigt „So geht Fokus“ das Schaubild einmal animiert (`openIntro`, `introSeen`). Tippen auf „Nichts im Fokus“ bietet die wartenden Aufgaben an
- Start: „Danach“ ist aus, einmalig auch für alle, die Mono schon nutzen (`state.v` 6), einschalten geht unter Fokus → „Auf Start zeigen“. Kein „+ Notiz“ mehr, Notizen schreibt und löscht man auf der Seite der Aufgabe (antippen). Eine vorhandene Notiz lässt sich ausblenden (`noteFold`). Das + ist deckend und blasst im Fokus nicht mehr aus
- Ruhige Ansicht: von Hand in 0,25 s statt 1,6 s, dazu Doppeltippen auf eine freie Stelle. Von selbst kommt sie weiter langsam
- Board: Info-Knopf oben rechts öffnet „So geht’s“, das Schaubild ist auch dort animiert. „Als Nächstes leeren“ ist weg. „Irgendwann“ lässt sich ausschalten (`laterOn`): Aufgaben daraus rücken ans Ende von „Als Nächstes“ (mit „Rückgängig“). Legt ein anderes Gerät dort etwas ab, bleibt der Bereich sichtbar, solange etwas drin ist
- Optionen: in beiden Modi dieselbe Seite. Die erste Zeile gehört zum Modus: „Deine Liste“ oder „Fokus“ (Timer, Sperre, Start, Board, darunter „Größe und Anordnung“)
- Symbole: Schalter „Symbole zeigen“ (`noIcons`), gilt auch für Routinen. Eine Farbe bleibt als Punkt sichtbar
- Eigenes Theme: Kachel „Eigenes“ bei den Themes legt eine Kopie an und fragt nach dem Namen. Neu daran: Hintergrundfarbe (`bgs`, je hell und dunkel, Text und Flächen werden passend gemischt, `themeVars`) und eigene Symbol-Wahl (`look.icons`)
- checks.js: TC66 bis TC71 neu, TC4, TC14, TC24, TC44, TC64 angepasst. iPhone 13 1035/1035, Desktop 1006/1012 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert

**Stand 24.12.2026 (Erster Start immer einfach, Version 152)**:
- Wunsch Moritz: „Vielleicht sollten wir zunächst immer einfach starten“, „Aussehen, das kommt auch eher weiter hinten“, danach die erste Aufgabe anlegen
- „Los geht’s“ öffnet jetzt direkt die einfache Liste mit dem Feld für die erste Aufgabe. Die Auswahl „Einfach / Mit Fokus“ und die Theme-Auswahl beim Start entfallen, beides steht in den Optionen. Wer Mono schon nutzt, behält seinen Modus
- Startbildschirm: Die Wellen ziehen sichtbar durch (drei Ebenen, zwei Richtungen, ohne Sprung), vorher wippten sie nur um 2,5 %. „mono“ und Text sitzen etwas höher. Still bei „Bewegung reduzieren“
- Der Tipp zum Ziehen erscheint erst ab zwei Aufgaben (`renderBoardTip`)
- Kein „Rückgängig“ mehr beim Hinzufügen. In der Liste leuchtet nur die neue Zeile auf, auf Start sagt ein kurzer Hinweis, wo die Aufgabe liegt. Beim Abhaken und Löschen bleibt „Rückgängig“
- checks.js: TC50 neu gefasst, TC65 neu. iPhone 13 1061/1061, Desktop 994/1000 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert

**Stand 23.12.2026 (Einstellungen neu geordnet, Teil 2, Version 151)**:
- „Aussehen“ passt auf einen iPhone-Bildschirm: sechs Themes (das gewählte ist immer dabei), „Alle Themes“, Hell oder dunkel. Akzentfarbe, Wallpaper, Schriftart und Symbole haben eigene Seiten, die Zeile zeigt die aktuelle Wahl (`renderLookNav`)
- „Anordnung & Größe“ heißt jetzt „Start“: Nächste Aufgabe, Timer, Ausrichtung (Mitte oder Links), Größen. „Alle Aufgaben“ erscheint erst ab 1000 px Breite, darunter hatte der Schalter keine Wirkung
- Der Timer-Schalter steht unter „Start“ und unter „Fokus & Timer“, es ist derselbe
- „Emojis“ und „Formen statt Symbole“ stehen zusammen unter „Symbole“. Keine Einstellung ist weggefallen
- checks.js: TC64 neu, TC8 und TC21 angepasst. iPhone 13 1060/1060, Desktop 993/999 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert

**Stand 23.12.2026 (Einstellungen neu geordnet, Teil 1, Version 151)**:
- Wunsch Moritz: „Allgemein die Einstellungen müssen wir vllt überarbeiten“ und „Es muss auch Optionen für einfachen Modus geben“. Konzept mit Bildern freigegeben
- Ganz oben in den Optionen: „Einfach“ oder „Mit Fokus“ (`modeSimple`, `modeFull`), dieselben Namen wie beim ersten Start. Der Schalter „Einfacher Modus“ entfällt
- Einfacher Modus, direkt darunter „Deine Liste“: „Irgendwann“ zeigen (aus), erledigte Aufgaben zeigen (an, `simpleHist`), neue Aufgaben oben oder unten (`simpleNew`), Größe normal oder groß (`simpleSize`). Alles nur für dieses Gerät
- „Oben“ heißt ganz oben in der Liste. Stehen Aufgaben in „Jetzt“, kommt die neue dort an die erste Stelle, die vierte rückt nach „Als Nächstes“
- Sync und einmaliges Übertragen sind eine Seite: „Geräte & Sync“. So geht’s, Feedback und Hilfe & Kontakt stehen unter „Hilfe & Feedback“. Hilfeseite und Datenschutz nennen die neuen Wege
- checks.js: TC63 neu, TC44 und TC21 angepasst. iPhone 13 1060/1060, Desktop 993/999 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert

**Stand 23.12.2026 (Mono aus dem Browser installieren, Version 150)**:
- Wunsch Moritz: „Install Irene einbauen, aus dem webbrowser ios / android“, gelesen als: Installieren einbauen
- „Als App installieren“ auf dem Willkommensbild und „Mono installieren“ ganz oben in den Optionen, nur im Browser auf Handy und Tablet (`instCan`). Nicht in der installierten App, den App-Hüllen, der Erweiterung und am Computer
- Android: Bietet der Browser seinen Dialog an (`beforeinstallprompt`), öffnet ihn ein Tipp. Sonst Anleitung in drei Schritten. iPhone und iPad: immer die Anleitung, Apple erlaubt keinen Dialog
- iPhone und iPad: Browser und App speichern getrennt. Gibt es schon Aufgaben, steht das oben, mit „Zu Sync“ oder „Code kopieren“
- In einer anderen App geöffnet (z. B. Instagram): Hinweis und „Link kopieren“. `#install` öffnet die Anleitung direkt, verlinkt von der Info-Seite
- checks.js: TC62 neu. iPhone 13 1046/1046, Pixel 7 1046/1046, Desktop 979/985 (bekanntes TC2 von main). Der Browser-Dialog wurde nur simuliert. Nicht geprüft: echtes iPhone, echtes Android

**Stand 23.12.2026 (Einfacher Modus: „Irgendwann“ als Option, Version 149)**:
- Wunsch Moritz: „Im einfachen Modus gibt es auch ‚irgendwann‘“, danach „Aber auch Option. Ob man es hat oder nicht“
- Optionen → „Abschnitt ‚Irgendwann‘“, nur sichtbar bei eingeschaltetem einfachem Modus, Standard aus, gilt nur für dieses Gerät (`state.simpleLater`, nicht im Sync)
- An: „Irgendwann“ steht einklappbar unter der Liste. Verschieben per Ziehen, Menü, „Bereich“ und ⇧ + ↑ ↓. Aus: alles in einer Liste wie bisher. Umschalten ändert keine Aufgaben
- Ziehen: knapp unter dem letzten Abschnitt loslassen zählt jetzt als dieser Abschnitt (vorher sprang die Lücke zurück, wenn er leer oder eingeklappt war), auch im normalen Modus
- checks.js: TC44 erweitert. iPhone 13 1042/1042, Desktop 1016/1022 (bekanntes TC2 von main). Ziehen mit der Maus in Chromium geprüft. Nicht geprüft: echtes iPhone. Native Android-App hat den Modus noch nicht

**Stand 23.12.2026 (Ablauf als Grafik in „So geht’s“, Version 148)**:
- Wunsch Moritz: „Sollen wir das in so geht’s einbauen?“ Die einfache Grafik von der Info-Seite steht jetzt oben in „So geht’s“, darunter die Liste wie vorher
- `helpFlow()` baut sie aus HTML, die Farben kommen aus dem Theme (`--step`), Texte auf Deutsch und Englisch
- Im einfachen Modus fehlt sie, dort gibt es nur eine Liste und nichts auszuwählen
- checks.js: TC61 neu. iPhone 13 1036/1036, Desktop 972/978 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert (docs/android-parity.md)

**Stand 23.12.2026 (Info-Seite zeigt den Ablauf als Grafik, Version 147)**:
- Wunsch Moritz: „Können wir noch eine Grafik erstellen vom Workflow. Also wie man Mono nutzen sollte“, danach „klarer und einfacher“, das Original „behalten als detaillierteres“
- Neuer Abschnitt „II · Ablauf“: Alles sammeln, drei auswählen, eins machen. HTML und CSS (`.flow`) in den Farben der Seite, hell und dunkel
- „Ausführlich ansehen“ klappt die Grafik in vier Schritten auf (`deploy/info/workflow-*.webp`, je hell und dunkel, für Handy und Desktop). Ändert sich ein Name im Board, müssen diese Bilder neu gemacht werden
- Geprüft in Chromium bei 1280, 390 und 320 px. Nicht geprüft: echtes iPhone

**Stand 23.12.2026 (Zeitauswahl mit Rad auf dem iPhone, Version 146)**:
- Wunsch Moritz: Zeitauswahl überarbeiten, aus drei Vorschlägen das Rad gewählt
- Bis 600 px Breite öffnet Tippen auf die Zeit ein Blatt von unten (`durOv`, `openDur`): je ein Rad für Fokus (1–240) und Pause (1–60), Schalter für den Timer, „Fertig“. Keine Tastatur mehr
- Gespeichert wird beim Schließen (`durClosed`), auch beim Herunterziehen oder Tippen daneben. So springt ein laufender Timer nicht, während das Rad an anderen Werten vorbeiläuft
- Breitere Fenster behalten das kleine Feld am Timer (`#tEdit`). Dessen Tastatur-Regel aus Version 145 ist weg
- checks.js: TC60 neu, TC59 angepasst. Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert

**Stand 23.12.2026 (Plus über dem Timer, Zeitauswahl über der Tastatur, Version 145)**:
- Wunsch Moritz: „Denke der plus Button soll über Timer“. Das + ist jetzt rund, 64 px, rechts über dem Balken, „Erledigt“ wieder ganz breit. Ist der Timer aus, sitzt es direkt über „Erledigt“. „Rückgängig“ steht über dem +, der Hinweis am Ende der Fokuszeit links daneben
- Fehler von Moritz’ iPhone: Die Zahlentastatur verdeckte die Zeitauswahl des neuen Timer-Balkens
- `#tEdit` rückt auf dem iPhone über die Tastatur (`--kb`) und 72 px höher, weil iOS darüber noch die Leiste mit Pfeilen und Haken einblendet
- checks.js: TC59 prüft das mit simulierter Tastatur. Nicht geprüft: echtes iPhone

**Stand 23.12.2026 (Timer als Balken unten auf dem iPhone, Version 144)**:
- Wunsch Moritz: „Timer auch runter wegen Daumen Bedienung?“, aus vier Layouts den Balken gewählt, dazu ein größeres Plus
- Bis 600 px Breite: Der Timer ist ein Balken direkt über „Erledigt“. Der ganze Balken startet und hält an, er füllt sich mit der Zeit (`--p` aus `renderTimer`). Tippen auf die Zeit ändert die Dauer, Überspringen und Zurücksetzen sitzen rechts
- Rechts im Balken steht, was ein Tipp macht (`#tHint`: „Fokus starten“, „Weiter“, „Pause starten“), in laufender Pause „Pause“
- Das + sitzt rechts neben „Erledigt“ und ist genauso hoch (64 statt 44 px, auf sehr niedrigen Bildschirmen 52)
- Die Linie unter der Aufgabe gibt es auf dem iPhone nur noch in der ruhigen Ansicht. Zeitauswahl, Hinweise und „Rückgängig“ öffnen über dem Balken (`--homeH`)
- Der Balken bleibt neutral, auch wenn Starten der nächste Schritt ist. Größer als 130 % wird er nicht (`--tz`), sonst passt er nicht in die Breite
- Am Desktop und Tablet ist alles wie vorher. Option heißt jetzt „Timer auf Start anzeigen“
- checks.js: TC59 neu, TC43 angepasst. Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert

**Stand 23.12.2026 (Gut lesbare Schriften, Version 143)**:
- Wunsch Moritz: „Können wir noch barrierefreie Schriftarten einfügen?“
- Optionen → Aussehen → Schriftart hat eine zweite Reihe „Besonders gut lesbar“: Atkinson Hyperlegible Next, Lexend, OpenDyslexic (alle OFL, offline im Cache, zusammen rund 310 KB). Wie jede Schrift je Theme gespeichert und über Sync geteilt
- `FONTS_EASY` und `body.easyRead`: Diese Schriften gelten für alle Texte, auch wo ein Theme eigene Schriften setzt (Taktik, Timer in Papier). Die Aufgabe steht dann ohne Großbuchstaben, ohne engen Buchstabenabstand und ohne Silbentrennung. OpenDyslexic läuft mit `size-adjust: 88%`, weil sie sehr breit ist
- Der i-Text sagt ehrlich, dass OpenDyslexic in Studien im Schnitt nichts bringt (Quelle 22 in docs/forschung.md)
- `fitTask()` rechnet mit der echten Spaltenbreite. Vorher konnte ein langes Wort am Desktop trotzdem umbrechen, in jeder Schrift
- `#current { flex: none }`: Lange Aufgaben liefen auf kleinen Displays unter „Erledigt“. Jetzt scrollt Start stattdessen
- checks.js: TC57 neu. iPhone 13 1026/1026, Desktop 970/976 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone, Screenreader. Native Android-App unverändert (docs/android-parity.md)

**Stand 23.12.2026 (Tippen auf die Aufgabe in Start öffnet „Aufgabe bearbeiten“, Version 142)**:
- Wunsch Moritz: „Beim Anklicken von der Aufgabe kommt der normale Screen.“ Gelesen als: dieselbe Seite wie im Board
- Tippen, Klicken, Enter oder F2 auf die Aufgabe öffnet `taskOv` (`editFocus`). Start bleibt der aktive Tab, Zurück, Wischen und Speichern führen nach Start. Am Computer steht der Cursor gleich im Namen
- Das direkte Umbenennen auf Start (`startEdit`, `endEdit`, `editing`) ist weg. In der ruhigen Ansicht weckt der erste Tipp weiter nur auf. Bei Gerätesperre (Android) öffnet sich nichts
- checks.js: TC58 neu. iPhone 13 1017/1017, Desktop 961/967 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert (steht in docs/android-parity.md)

**Stand 23.12.2026 (Neue Aufgaben immer in „Als Nächstes“, Version 141)**:
- Wunsch Moritz: „Aufgabe wird immer noch in Jetzt eingefügt, wenn dort keine ist. Sie soll aber ins Sammelbecken in der Mitte landen“
- `addTask` legt jede neue Aufgabe ans Ende von „Als Nächstes“, auch im Popup der Erweiterung und beim Zurückholen aus „Erledigt“. Hinweis mit „Rückgängig“ jetzt auch bei der ersten Aufgabe
- Ist „Jetzt“ leer, zeigt Start „Nichts im Fokus“ und den farbigen Knopf „Weiter mit …“. Er holt die oberste Aufgabe nach „Jetzt“ und startet den Timer. Beim Hinzufügen startet kein Timer mehr (`addClosed` ist weg)
- Auf dem iPhone steht der Hinweis über „Weiter mit …“ statt darauf. „Danach“ ist bei leerem „Jetzt“ weg, der Knopf nennt die Aufgabe schon
- Rundgang: Schritt 2 zeigt erst auf „Weiter mit …“, danach auf den Timer. Hilfe und Demo auf der Infoseite angepasst
- Einfacher Modus: eine Liste, neue Aufgaben weiter unten dran
- checks.js: TC57 neu, TC24 und TC52 angepasst. iPhone 13 1014/1014, Desktop 958/964 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert (steht in docs/android-parity.md)

**Stand 23.12.2026 („Hier mach ich weiter“ beim Aufgabenwechsel, Version 140)**:
- Wunsch Moritz: Anpassung aus der Forschung (Leroy & Glomb 2018, docs/forschung.md [3]), Entwurf gezeigt und freigegeben
- Wechselt der Fokus und die alte Aufgabe ist noch offen, fragt der Hinweis unten 8 Sekunden lang „Wo machst du später weiter?“ mit „Notieren“ (`leaving`, `askResume` in `moveTo`, `moveWithin`, `setFocus`)
- Eine Zeile im Notizfenster (`openResume`, `#resForm`). Sie steht als „Weiter: …“ oben in der Notiz und ersetzt die vorherige. Kein neues Sync-Feld
- Fragt nicht: unter einer Minute im Fokus (`RES_MIN`), beim Erledigen, im einfachen Modus, bei Gerätesperre, im Popup der Erweiterung, und wenn schon der Hinweis kommt, dass „Jetzt“ voll war
- checks.js: TC56 neu. iPhone 13 1008/1008, Desktop 952/958 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert

**Stand 23.12.2026 (Hinweis mit „Rückgängig“ wegwischen, Version 139)**:
- Wunsch Moritz: „Können wir das wegwischbar machen“ (Hinweis verdeckte im Board den Eintrag „Erledigt“)
- Nach links, rechts oder unten wischen. Der Hinweis folgt dem Finger, ab einem Drittel der Breite oder mit Schwung ist er weg, sonst federt er zurück. Gilt für alle Hinweise dieser Art, nur auf Touch-Geräten
- Wegwischen ist wie Abwarten: Die Aktion bleibt, nur „Rückgängig“ ist weg. Wischen über den Knopf löst ihn nicht aus
- checks.js: TC55 neu. iPhone 13 995/995, Desktop 939/945 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone. Die native Android-App ist unverändert

**Stand 23.12.2026 (Wochenrückblick prüft auch die Routinen, Version 138)**:
- Wunsch Moritz: „implementiere nur sinnvolles“ aus einem Artikel über Morgenroutinen
- Vorlage „Wochenrückblick“ hat einen siebten Schritt: „Routinen prüfen: Was tut mir noch gut?“ (3 Min.). Schon angelegte Routinen ändern sich nicht
- Bewusst weggelassen: Franklins Morgenfrage in „Morgens“. Sie ähnelt „Wichtigste Aufgabe: wann und wo?“, und ein optionaler Schritt würde bei jedem Start nach ganzer oder kurzer Version fragen
- checks.js: iPhone 13 989/989, Desktop 939/945 (bekanntes TC2 von main). Vorlage auf Deutsch und Englisch geöffnet. Nicht geprüft: echtes iPhone

**Stand 23.12.2026 (Datum beim Tippen erkennen, Version 137)**:
- Wunsch Moritz: „Punkt 1 umsetzen geht“ (Idee aus Super Productivity, eigener Code): „Decathlon morgen 15 Uhr“ wird zu „Decathlon“ mit Datum und Erinnerung
- Erkannt (`findDate`, Deutsch und Englisch): heute, morgen, übermorgen, Wochentage, „in 3 Tagen“, „24.12.“, „3. Mai“, Uhrzeiten. Nur Uhrzeit = heute, wenn schon vorbei morgen. Tageszeit ohne Uhrzeit: früh 8, Vormittag 10, Mittag 12, Nachmittag 15, Abend 18 Uhr. Der heutige Wochentag meint die nächste Woche
- Sichtbar statt der drei Datumsknöpfe (`#addHit`, gleiche Höhe). Ein Tipp entfernt es, der Text bleibt, und für diese Aufgabe wird nichts mehr gesucht. Von Hand gewähltes Datum gilt
- Bewusst vorsichtig: zwei Daten, Zeiträume, „jeden …“, „vom …“, „für …“ bleiben normaler Text
- Gilt nur im Fenster „Neue Aufgabe“, nicht im Popup der Erweiterung und nicht beim Umbenennen
- checks.js: TC54 neu. iPhone 13 989/989, Desktop 939/945 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 23.12.2026 (Blätter und Karten in Ultra nicht mehr halbrund, Version 136)**:
- Fehler von Moritz gemeldet: Symbolauswahl auf dem iPhone war oben ein Halbkreis, Titel und Suchfeld ragten heraus
- Ursache: Ultra setzt `--br: 999px` für Pillen-Knöpfe, große Flächen erbten das. Neu `--brl` (höchstens 24 px) für Blatt, Karten, Feedback-Feld, Hinweise und kleine Fenster. Knöpfe bleiben Pillen, andere Themes sind unverändert
- checks.js: TC53 neu. iPhone 13 979/979, Desktop 929/935 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 23.12.2026 (Fenster „Neue Aufgabe“ aufgeräumt, Version 135)**:
- Wunsch Moritz: „Das optimieren?“, aus vier Ideen „alle 4“
- Datum gleich mitgeben: „Heute · Morgen · Datum“ unter dem Textfeld (`#addDue`, `addDue`), nochmal antippen nimmt es weg. Erinnerung weiter nur unter „Aufgabe bearbeiten“
- Ein Hauptknopf: Enter fügt hinzu und lässt das Fenster offen („✓ Hinzugefügt“ neben dem Titel), Enter im leeren Feld schließt. „Hinzufügen“ speichert und schließt. „+ Weitere“ ist weg. Wird eine per Enter angelegte Aufgabe zum Fokus, startet der Timer erst beim Schließen (`addClosed`)
- iPhone: Blatt am unteren Rand, Fläche und Abdunklung laufen hinter die Tastatur (`--kb`). Das Notizfenster ist unverändert
- „i“ weg, Platzhalter in der Farbe des Themes
- checks.js: TC52 neu, TC34 angepasst. iPhone 13 978/978, Desktop 928/934 (bekanntes TC2 von main). Tastatur nur nachgestellt. Nicht geprüft: echtes iPhone

**Stand 23.12.2026 (Fälligkeitsdatum mit Erinnerung, Version 134)**:
- Wunsch Moritz: „Datum? Due Date mit reminder?“
- „Aufgabe bearbeiten“ hat jetzt „Fällig am“ und, sobald ein Datum steht, „Erinnerung“ mit Uhrzeit am selben Tag (Vorschlag 9:00, heute die nächste volle Stunde). Beides freiwillig, mit den Auswahlfeldern des Geräts
- Das Datum steht in Liste, Board und auf Start: heute kräftig, überfällig rot. Die Reihenfolge ändert sich nicht
- Erinnerung über `signal('due', …)`, auf dem iPhone per Push (Worker unverändert). Gleichzeitige kommen als eine Meldung. Verpasste zeigt Mono beim nächsten Öffnen. Eigener Schalter unter Optionen → Benachrichtigungen, die Seite gibt es jetzt auch im einfachen Modus
- Sync-Feld `due`, auch im Link „Auf anderem Gerät weitermachen“. Die native Android-App reicht es nur weiter
- Grenze: Push höchstens 14 Tage im Voraus, der Plan erneuert sich bei jedem Öffnen
- checks.js: TC51 neu. iPhone 13 968/968, Desktop 919/925 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 22.12.2026 (Einfacher Modus beim ersten Start wählbar, Version 131)**:
- Wunsch Moritz: „Einfacher Modus muss am Anfang auswählbar sein“
- Willkommen hat jetzt drei Schritte: Los geht’s, dann „Einfach“ oder „Mit Fokus“, dann Aussehen. Ein Tipp wählt und geht weiter. Der Modus greift erst beim Schließen des Willkommens (`wSimple`), damit sich dahinter nichts öffnet. Einfach führt direkt in die Liste, ohne Tour
- Leere Liste im einfachen Modus zeigt jetzt „Noch keine Aufgabe. Neue legst du mit + an.“
- Wer Mono schon nutzt, sieht die Auswahl nicht. Der Schalter in den Optionen bleibt
- checks.js: TC50. iPhone 13 958/958, Desktop 909/915 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 22.12.2026 („Aufgabe bearbeiten“ als ganze Seite, Version 130)**:
- Wunsch Moritz: „Infos einfügen und das es eine ganze Seite ist? Ähnlich wie bei den Routinen“
- Neue Seite `#taskOv` statt des kleinen Fensters, aufgebaut wie ein Routine-Schritt: Symbol, Name, Notiz, Farbe, Bereich, Fokuszeit, nach oben/unten, Erledigt, Löschen. Zurück per Pfeil, Wischen oder Esc. Im einfachen Modus ohne Bereich und Fokuszeit
- Nur Angaben, die Mono schon kennt, keine neuen Datenfelder. Alles außer dem Namen speichert sofort, der Name beim Schließen. Gibt es den Namen schon, bleibt die Seite mit Hinweis offen
- `addOv` ist nur noch für neue Aufgaben da
- checks.js: TC34 neu, TC21 erweitert. iPhone 13 956/956, Desktop 945/951 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone mit Tastatur

**Stand 22.12.2026 (Theme auf allen Geräten gleich, Version 129)**:
- Wunsch Moritz: „Theme synchronisieren ist Standard. Man kann es ausschalten oder noch anpassen“
- Mit Sync gelten Theme, Stil, Hell/dunkel, Akzentfarbe, Wallpaper, Schrift und eigene Themes überall. Die neueste Wahl gewinnt. Neuer Schalter Optionen → Aussehen → „Auf allen Geräten gleich“ (nur mit Sync sichtbar), ab Werk an, pro Gerät. Er ersetzt „Eigene Themes per Sync teilen“ (`state.syncThemes`; wer den alten Schalter bewusst wieder ausgeschaltet hatte, bleibt aus)
- Aus: Das Gerät behält sein eigenes Aussehen und reicht das gemeinsame nur weiter. Wieder an: Es übernimmt das gemeinsame
- Neues Sync-Feld `look`. Neu verbundene Geräte übernehmen das vorhandene Aussehen, ein Gerät mit dem Aussehen ab Werk verteilt nichts. Haben verbundene Geräte beim Update verschiedene Themes, gewinnt das zuerst aktualisierte
- Pro Gerät bleiben Größen, Layout, Emojis und „Hintergrund bewegen“. Die native Android-App reicht `look` nur weiter
- Nebenbei behoben: Geräte mit und ohne geteilte eigene Themes überschrieben sich endlos gegenseitig; „Rückgängig“ nach dem Löschen eines eigenen Themes hielt nach einem Sync nicht; ein zweiter Tab zeigt ein neues Theme sofort
- checks.js: TC49 neu. iPhone 13 955/955, Desktop 906/912 (bekanntes TC2 von main). Dazu 28 Fälle mit mehreren Browsern und lokalem Sync-Server, auch alte neben neuer Version. Sync-Testdaten und Kern-Tests (JVM) grün. Nicht geprüft: echtes iPhone

**Stand 22.12.2026 (Liste „Erledigt“ leeren, Version 128)**:
- Wunsch Moritz: „Liste soll man leeren können“
- Unten in der Liste „Erledigt“ steht jetzt „Liste leeren“. Danach schließt sich die Liste, „Rückgängig“ holt alles zurück. Die offenen Aufgaben bleiben
- Sync: neues Feld `historyDel` (Zeitpunkt des Leerens), damit ältere Einträge beim Zusammenführen nicht von einem anderen Gerät zurückkommen. Gilt auch im Kotlin-Kern (`Merger.kt`); die native Android-App hat noch keinen eigenen Knopf
- checks.js: TC48 neu. iPhone 13 949/949, Desktop 900/906 (bekanntes TC2 von main). Sync-Testdaten und Kern-Tests (JVM) grün. Nicht geprüft: echtes iPhone, Sync zwischen zwei echten Geräten

**Stand 22.12.2026 (Emojis in anksbanks ab Werk, Version 127)**:
- Wunsch Moritz: „anks banks auch smileys statt symbol standart. sie heißen emojis und nicht smileys“
- anksbanks (hell und dunkel, auch eigene Themes daraus) zeigt Emojis ab Werk. Der Schalter bleibt dort bedienbar und merkt sich seinen Stand getrennt (`state.emojiAnks`), die anderen Themes teilen sich `state.emoji`. Kiosk weiter immer an
- Der Schalter heißt jetzt „Emojis statt Symbole“
- checks.js: TC46 erweitert. iPhone 13 945/945, Desktop 934/940 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 22.12.2026 (Mitteilungen auf dem iPhone auch bei gesperrtem Display, Version 126)**:
- Wunsch Moritz: „vor allem auf iphone wichtig“, Auswahl „Ja, mit Push-Server“
- Nur iPhone und iPad (App auf dem Home-Bildschirm, ab iOS 16.4): Die App legt Zeitpunkte beim Sync-Worker ab (`/push/…`, Durable Object `Push` mit Wecker), der schickt zur Zeit einen Web-Push. Geplant werden Ende der Phase, Ende des Routine-Schritts und geplante Routinen der nächsten 14 Tage
- Der Text wird auf dem Gerät verschlüsselt (RFC 8291). Der Server kennt Push-Adresse und Uhrzeiten und löscht beides, sobald nichts mehr geplant ist
- **Worker einmal neu einspielen** (`npx wrangler deploy` in `sync-worker/`), sonst bleibt alles wie bisher. Schlüssel erzeugt er selbst
- Grenzen: Wird ein synchronisierter Timer auf einem anderen Gerät pausiert, während Mono am iPhone zu ist, kommt die Meldung trotzdem. Routinen-Erinnerungen enden 14 Tage nach dem letzten Öffnen
- Geprüft: 18 Fälle mit lokalem Worker (Miniflare) und Chromium als iPhone, Entschlüsselung mit unabhängiger Bibliothek, VAPID-Signatur. checks.js iPhone 13 944/944, Desktop 895/901 (bekanntes TC2 von main). Nicht geprüft: Apples Push-Dienst, echtes iPhone

**Stand 22.12.2026 (Benachrichtigungen einstellbar, Version 125)**:
- Wunsch Moritz: „benachrichtigungen in einstellungen, ein aus/ und welche. vor allem auf iphone wichtig“
- Optionen → Benachrichtigungen: an/aus, Ton an/aus und vier Arten (Fokuszeit um, Pause um, Schritt einer Routine um, geplante Routine). Eine Art, die aus ist, macht auch keinen Ton. Der alte Schalter unter Timer ist hierher gezogen
- Der Schalter zeigt „an“ nur, wenn das Gerät es wirklich erlaubt. iPhone in Safari: Hinweis auf den Home-Bildschirm
- `state.notify`, `state.sound`, `state.noteOff` pro Gerät, nicht im Sync. Alles läuft über `signal(kind, …)`
- Grenze: Auf dem iPhone ruht die Web-App im Hintergrund, dort kommt ohne Push-Server keine Meldung. Der Hinweis steht auf der Seite
- Im einfachen Modus ausgeblendet, dort gibt es weder Timer noch Routinen
- checks.js: TC47. iPhone 13 944/944, Desktop 895/901 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone, native Android-App unverändert

**Stand 22.12.2026 (Smileys statt Symbole, Version 124)**:
- Wunsch Moritz: „einstellung normale smileys statt den aktuellen icons auch mit toggel, kiosk benutzt standard smileys des iphones“
- Neuer Schalter „Smileys statt Symbole“ unter Optionen → Aussehen (dort auch im einfachen Modus erreichbar) (`state.emoji`, Standard aus, nicht im Sync). Aufgaben, Routinen, Symbol-Auswahl und die Abschnitte in Board und Routinen zeigen dann Emojis des Geräts, auf dem iPhone also die von Apple. Tabs und Knöpfe bleiben
- Kiosk zeigt immer Smileys, der Schalter ist dort an und gesperrt
- Gespeichert bleibt der Lucide-Name (`ICON_EMOJI` ordnet jedem der 361 Symbole ein Emoji zu, höchstens Emoji 14 = iOS 15.4). Umschalten ändert keine Daten. Teilen sich Symbole ein Emoji, zeigt die Auswahl es nur einmal
- Die Farbe einer Aufgabe steht als Punkt neben dem Smiley, die einer Routine als getönte Kachel
- checks.js: TC46. iPhone 13 941/941, Desktop 930/936 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone (Bilder mit Google-Emojis)

**Stand 22.12.2026 (Smiley „Symbol wählen“ kräftiger, Version 123)**:
- Wunsch Moritz: Kontrast in anksbanks hell prüfen. Gemessener Text überall ≥ 4,5 : 1, zu blass war nur das Smiley über der Aufgabe (2,2 : 1)
- `#taskIcon.none`: Deckkraft 80 % statt 55 %, gilt für alle Themes. Jetzt überall ≥ 3 : 1 auf dem Hintergrund (vorher 24 Themes darunter), anksbanks hell 3,4 : 1
- checks.js: TC45. iPhone 13 936/936, Desktop 887/893 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 22.12.2026 (Einfacher Modus, Version 122)**:
- Wunsch Moritz: „ultra simple modus, kein focus kein routinen nur board“, dazu „nur eine liste mit aufgaben“, Jetzt und Irgendwann fallen raus
- Optionen → „Einfacher Modus“, Standard aus, gilt nur für dieses Gerät (`state.simple`, nicht im Sync). Dann gibt es nur die Tabs „Aufgaben“ und „Optionen“. Ausgeblendet: Start, Fokus, Timer, Fokuszeiten, Routinen samt Erinnerung und die Einstellungen, die nur Start betreffen
- Jetzt, Als Nächstes und Irgendwann bleiben in den Daten und werden nur als eine Liste gezeichnet (CSS `body.simple`, `flatRows`/`moveFlat`). Zieht man eine Aufgabe an eine andere Stelle, übernimmt sie den Abschnitt dort. Neue Aufgaben kommen ans Ende von Als Nächstes, also vor die aus Irgendwann
- Einschalten beendet eine laufende Routine und einen hier gestarteten Fokus. Notizen sind lesbar, neue lassen sich nur im normalen Modus anlegen
- checks.js: TC44. iPhone 13 935/935, Desktop 886/892 (bekanntes TC2 von main). Ziehen mit der Maus und Tastatur in Chromium geprüft. Nicht geprüft: echtes iPhone. Native Android-App hat den Modus noch nicht

**Stand 22.12.2026 (Board und Routinen auf dem iPhone: + unten wie auf Start, Version 121)**:
- Wunsch Moritz (Kommentar im Board-Bild): „kannst du den plus knopf nach unten wie auf der start seite“
- `#boardAdd` und `#routNew` sitzen bis 600 px Breite unten rechts, am selben rechten Rand und in derselben Größe wie `#addTop` auf Start, aber tiefer (Wunsch Moritz: „noch bisschen weiter nach unten“): knapp 20 px über der Tab-Leiste, weil dort kein „Erledigt“ liegt. Farbe bleibt der volle Akzent, weil die Liste darunter durchscrollt. Breitere Fenster unverändert (oben rechts)
- Die Listen haben unten Platz, damit sich der letzte Eintrag frei über den + scrollen lässt. „Rückgängig“ steht über dem +, mit laufender Routine rückt der + über die kleine Leiste
- checks.js: TC43. iPhone 13 925/925, Desktop 876/882 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 22.12.2026 (Vier Terminal-Themes, Version 120)**:
- Wunsch Moritz: die Paletten coolnight, Desert, duckbones und tokyonight als Themes (Werte von ihm). Nur Farben, Schrift und Ecken wie Standard
- Dunkel: Hintergrund, Text und Akzent aus der Palette. Hell ist abgeleitet, weil die Paletten keine helle Seite haben. Werte und Zuordnung in THEMES.md
- Akzent = die Palettenfarbe, die in den Wellen sauber bleibt: Desert Himmelblau statt Gelb, duckbones Blau statt Orange. Fehlerfarbe in Desert ist `#ffa0a0`, das Rot der Palette ist auf dem Grau zu dunkel
- Android: Themes und Namen ergänzt (`ThemeTokens.kt` erzeugt)
- checks.js: alle 11 Hintergründe mit den vier Themes angesehen (kein Braungrün); iPhone 13 920/920, Desktop 876/882 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone, Android-Build lokal

**Stand 22.12.2026 (Vier neue Hintergründe, alle bewegen sich, Version 119)**:
- Wunsch Moritz (Screenshot der Wallpaper-Auswahl): „noch paar hinzufügen, und animieren“
- Neu: Berge, Sterne, Blasen, Nordlicht. Alle elf Muster bewegen sich langsam, vorher nur die Wellen. Der Schalter heißt jetzt „Hintergrund bewegen (auch in Routinen)“, Standard an wie bisher (`state.wpMove`)
- Wie bei den Wellen läuft die Bewegung unabhängig vom Timer. Still bei „Bewegung reduzieren“, bei Schalter aus und solange ein anderer Tab oder eine Routine darüberliegt (`body.wpHold`)
- Technik: eigenes Element `#wp` mit bis zu drei Ebenen statt `body::before`. Es ändern sich nur `transform` und `opacity`, nichts wird neu gezeichnet (die Wellen verschoben vorher eine Maske)
- Geprüft (Chromium): alte Muster stehend wie vorher (Pixelvergleich), Schleifen ohne Sprung, gedämpfter Text auf Bergen und Nordlicht in allen Themes etwa so lesbar wie auf den Wellen
- checks.js: TC42. iPhone 13 736/736 (auch mit „Bewegung reduzieren“), Desktop 700/706 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone, Akkuverbrauch. Native Android-App hat noch keine Hintergründe

**Stand 22.12.2026 (Größe der Aufgabenliste einstellbar, Version 118)**:
- Wunsch Moritz (Screenshot, Liste auf Start zu drei Vierteln leer): „größe einstellbar“
- Standard: Die Liste ist nur noch so hoch wie ihr Inhalt, bei vielen Aufgaben scrollt sie wie bisher
- Rechts: am linken Rand, unteren Rand oder an der Ecke ziehen. Unten: am oberen Rand (die Breite bleibt die ganze Fensterbreite). Doppelklick auf den Rand oder Optionen → Anordnung & Größe → „Größe der Liste“ stellt zurück. Tastatur: Tab auf den Rand, Pfeile (mit Umschalt größer), Pos1/Ende, Enter = automatisch
- `sideW`, `sideH`, `sideBH` pro Gerät, nicht im Sync. Grenzen nach Fenstergröße, der eingestellte Wert bleibt dabei erhalten. Die Liste scrollt jetzt in `#sideList`, damit die Griffe am Rand stehen bleiben
- checks.js: TC41. iPhone 13 735/735, Desktop 699/705 (bekanntes TC2 von main). Ziehen mit Maus und Touch in Chromium geprüft. Nicht geprüft: echtes iPad, Safari, Firefox

**Stand 22.12.2026 (Feedback geben, Version 117)**:
- Wunsch Moritz: Feedback-Knopf für Testnutzer, ganz einfach und begrenzt. Optionen → „Feedback geben“: ein Textfeld (höchstens 500 Zeichen), ein Knopf öffnet die fertige E-Mail an die Adresse der Kontaktseite. Kein Server, kein Drittdienst
- Eine Zeile zeigt, was mitgeht: Version, Gerät und Browser, Fenstergröße, Theme. Nie Aufgaben, Notizen, Sync-Code, eigener Gerätename oder Name eines eigenen Themes
- Höchstens 3 E-Mails pro Tag und Gerät (`mono-feedback` in localStorage, `FB_DAY`), derselbe Text zählt einmal. Bremst nur, ist kein Spamschutz: Die Adresse steht öffentlich auf der Kontaktseite
- Ohne Mailprogramm: Adresse kopieren. Datenschutz- und Kontaktseite ergänzt
- checks.js: TC40. iPhone 13 735/735, Desktop 695/701 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone, Öffnen eines echten Mailprogramms, native Android-App (hat den Eintrag noch nicht)

**Stand 22.12.2026 (Passende Symbole in den Routine-Vorlagen, Version 116)**:
- Meldung Moritz (Screenshot): „Kurz gehen oder dehnen“ in der Vorlage „Kurze Pause“ zeigte eine Person im Rollstuhl. Dasselbe bei „Dehnen“ in der „Bewegungsrunde“
- Neu aus Lucide (1.95.0): `person-walking` fürs Gehen, `person-arms-spread` fürs Dehnen, beide auch in der freien Auswahl. Das Rollstuhl-Symbol bleibt dort, heißt jetzt „Barrierefrei“ statt „Gesundheit“
- Schon übernommene Schritte werden einmalig korrigiert (`state.v` 5, `fixTplIcons`), nur wenn der Text noch der aus der Vorlage ist. `at` + 1, damit die Korrektur beim Sync gewinnt, eine echte Änderung aber nicht überschreibt
- checks.js: TC39. iPhone 13 731/731, Desktop 691/697 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 22.12.2026 (Neue Themes nach Plakat-Vorbildern, Version 115)**:
- Wunsch Moritz: von 100-beste-plakate.de/plakate inspirieren lassen und noch ein paar Themes gestalten
- Neu: Ultra (Ultramarin/Weiß, Neongrün), Flieder (Flieder/Ochsenblut, Fraunces), Signal (Gelb/Schwarz, Rot, Syne), Revue (Rosa/Flaschengrün, Basteleur). Prinzip: zwei Druckfarben, Hell und Dunkel tauschen sie. Nur Farbstimmung übernommen, keine Motive oder Titel. Werte in THEMES.md
- Akzente so gewählt, dass sie auch gemischt sauber bleiben (Wellen, „Erledigt“, „Jetzt“): kein Gelb auf Schwarz (oliv), kein Rosa auf Grün (grau)
- Ornament am oberen Rand als Hintergrundbild von body, weil body::after die Abdunklung der ruhigen Ansicht ist
- Behoben: Nach einem Themenwechsel wurde die Aufgabe mit der noch nicht geladenen Schrift gemessen und konnte über „Erledigt“ laufen; jetzt wird nach dem Laden neu gemessen
- Android: Themes, Namen und Fraunces als TTF; Revue nutzt dort Fraunces, weil Basteleur einen Reserved Font Name hat
- checks.js: iPhone 13 729/729, Desktop 689/695 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 22.12.2026 (Startseite blitzt beim Tab-Wechsel nicht mehr auf, Version 114)**:
- Meldung Moritz: Beim Tab-Wechsel auf dem iPhone sieht man manchmal kurz die Startseite. Ursache: Board, Routinen und Optionen liegen über der Startseite und blendeten als Ganzes ein (`viewIn`, 0,16 s), während die alte Ansicht schon weg war
- Jetzt deckt die neue Ansicht sofort, nur ihr Inhalt blendet ein. Mit „Bewegung reduzieren“ war es höchstens ein einzelnes Bild, auch das ist weg
- Geprüft (Chromium): Deckkraft je Bild bei allen Wechseln, schnelles Tippen, Tab-Wechsel mitten im Zurück-Schieben. checks.js: TC38; iPhone 13 544/544, Desktop 512/518 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 22.12.2026 (Wellenfarbe im Routinen-Ablauf, Version 113)**:
- Moritz (Screenshot, Nord dunkel, gelbe Morgenroutine): „die braun grüne Farbe gefällt mir nicht“
- Ursache: Gelb und Orange, in einen dunklen Hintergrund gemischt, werden oliv oder braun
- Wunsch Moritz: ein Ton der Akzentfarbe wie bei der normalen Welle. Die Wellen im Ablauf (und in der kleinen Vorschau) nehmen jetzt immer `--accent2` mit bis zu 26 %, genau wie das Wellen-Wallpaper (`--wpc`), in allen Themes. Die Routinenfarbe zeigt nur noch das Symbol
- Weil die Welle kräftiger ist: „Schritt x von y“, „Fertig um ca.“ und die Zusammenfassung am Ende in voller Textfarbe
- checks.js: TC37 (Farbton wie das Wallpaper, Kontrast, alle Themes). iPhone 13: 541/541, Desktop 509/515 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 22.12.2026 (Kontakt, Version 112)**:
- Datenschutz- und Kontaktseite nennen jetzt Name und E-Mail-Adresse des Betreibers (von Moritz freigegeben), GitHub-Meldungen bleiben als zweiter Weg

**Stand 22.12.2026 (Routinen-Ablauf nach Bildschirmaufnahme von Routinery, Huberman-Vorlage, Version 111)**:
- Wunsch Moritz: Ablauf mit Routinery vergleichen (Aufnahme), Passendes übernehmen. Übernommen: im Ablauf „Fertig um ca. 7:13“ (Rest des Schritts + geplante Minuten der übrigen, bewegt sich mit Pause, ±1 und Überzeit), „−1“ neben „+1“, Abschluss mit Zusammenfassung (je Schritt echte Zeit / geplant, übersprungene durchgestrichen, „x Min. schneller/länger als geplant“), übersprungene Schritte am Ende mit einem Tipp nachholen (einmal pro Durchlauf, `rrun.redo`; „Zurück“ macht auch das rückgängig)
- Nicht übernommen: Streak und Stimmungsabfrage am Ende, Musik, Start-Countdown-Seite (ein Tipp mehr). Vorgeschlagen statt gebaut: Schrittliste im Ablauf zum Springen/Umordnen, „Automatisch weiter“ je Schritt
- Wunsch Moritz (Screenshots): Vorlage „Morgen nach Andrew Huberman“ wieder da, mit Wasser, Yoga Nidra, Sonnenlicht, Kälte, Training, Kaffee; Yoga Nidra und Kälte optional (Kurzversion), Quelle Huberman Lab „Daily Tools“, Texte selbst formuliert
- Geprüft: eigener Test 28/28 (Desktop + iPhone 13), checks.js iPhone 538/538; Desktop 506/512, die 6 TC2-Fehler („Neue Aufgabe und Board gleich stark“) bestehen auf main genauso
**Stand 22.12.2026 (Datenschutz, Kontakt, Sync-Daten löschen, Version 110)**:
- Wunsch Moritz: Punkte aus dem Audit gegen die App Store Review Guidelines umsetzen (alles, was ohne Mac geht)
- Sync: „Daten vom Server löschen“ mit Rückfrage. Meldet nur Erfolg, wenn der Server bestätigt. Andere Geräte (Web-App) laden danach nichts mehr hoch und trennen sich nach drei Minuten, die Aufgaben bleiben. Der native Kern lädt in dem Fall noch neu hoch (docs/native-app.md)
- Neue Seiten `privacy/`, `support/` (Deutsch und Englisch) und `licenses/`, verlinkt unter Optionen → Allgemein, die ersten beiden auch auf der Info-Seite. Kontakt läuft vorerst über GitHub-Meldungen; E-Mail und Name des Betreibers fehlen noch
- Namen in den Routine-Vorlagen (Tim Ferriss, Bill Gates) bleiben, Entscheidung Moritz. Vor dem App Store nochmal ansehen (Richtlinie 5.2.1)
- docs/native-app.md: Anforderungen für den App Store
- checks.js: TC36. Löschen mit zwei Geräten gegen `sync-worker/worker.js` im Speicher geprüft, auch offline. Nicht geprüft: echter Cloudflare-Server, echtes iPhone

**Stand 22.12.2026 (Aufgaben im Board bearbeiten, Symbol auf Start ändern, Version 109)**:
- Wunsch Moritz: „Aufgabe noch bearbeiten können im Board“, „Icon anpassen auf Home“
- Board: Aufgabe antippen (Maus: Doppelklick, Tastatur: F2) oder ⋯ → „Bearbeiten…“ öffnet den Dialog von „Neue Aufgabe“ zum Ändern von Text und Symbol. Farbe, Notiz, Fokuszeit und laufender Timer ziehen mit (`renameTask`). Halten = ziehen, wischen = löschen wie bisher
- Einen Namen, den es schon gibt, lehnt die App jetzt auch beim Umbenennen auf Start ab (der Text ist der Schlüssel)
- Start: Das Symbol über der Aufgabe (`#taskIcon`) ist ein Knopf für Symbol und Farbe. Ohne Symbol steht dort ein blasser Platzhalter
- checks.js: TC34, TC35. iPhone 13: 538/538, Desktop 506/512 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 22.12.2026 (Fehler aus Moritz' Bildschirmaufnahme behoben, Version 108)**:
- Wunsch Moritz (Video vom iPhone): „100% polieren“, Fehler beim Anlegen von Aufgaben usw.
- Neue Aufgabe: Die Symbol-Auswahl öffnete sich hinter der Tastatur und verdeckte „Hinzufügen“. Auf dem Handy ist sie jetzt überall ein Blatt von unten (`#rowMenu.sheet`, `#menuScrim`): Tastatur geht zu, alle Symbole scrollbar, Suche bleibt über der Tastatur (`--kb`), runterziehen, ✕ oder daneben tippen schließt. Danach weiter im Dialog
- Zahlenfelder: Antippen markiert die alte Zahl (vorher wurde aus „44“ „4460“). Über 240 Min. erscheint „Höchstens 240 Minuten“. Zurücksetzen erst, wenn sichtbar Zeit vergangen ist
- Board: Beim Ziehen bleibt die Karte in der Spalte und gerade (rutschte rechts aus dem Bild), ein durchgehender Rahmen statt zwei zerstückelter, eingeklapptes „Irgendwann“ leuchtet als Ziel auf
- Hinweis mit „Rückgängig“ sitzt außerhalb von Start direkt über der Tab-Leiste, beim Start einer Routine verschwindet er (verdeckte „Überspringen“)
- Klein: + Notiz/Timer linksbündig, wenn die Aufgabe links steht; ausgeschaltete Schalter sichtbar; „18:00 · 18 Uhr“ nicht mehr doppelt; Sync-Platzhalter passt; grüner Kasten hinter 🎯 in Kiosk weg; `theme-color` wird als neues Element gesetzt (Statusleiste blieb nach Themenwechsel hell); Schritt-Feld heißt nicht mehr `…Name` (iOS bot Kontakte an)
- checks.js: TC31 bis TC33. Geprüft mit Playwright (iPhone 14 Pro mit nachgestellter Tastatur, Desktop). Nicht geprüft: echtes iPhone, vor allem Tastatur, Statusleiste und Kontakt-Vorschlag

**Stand 21.12.2026 (Routinen-Tab wie das Board, Version 104)**:
- Wunsch Moritz: „allgemein konsistenz routinen tab soll von ui an board angepasst werden“
- Gleicher Rand (14 px), gleicher runder + (Schrittfarbe mit Schatten wie `#boardAdd`), Abschnitte wie im Board: Symbol · Name · Anzahl über einer Karte (Heute = Sonne, Weitere/Alle = Wiederholen), gleiche Kartenfläche, Zeilenhöhe und Trennlinien
- Zeilen: Symbol ohne Kachel (in Routinenfarbe), Name 16 px normal, ▶ als schlichter Knopf wie ⋯. Meta-Zeile etwas kräftiger, weil gedämpfter Text in Nord dunkel nur 4,0 : 1 hatte
- Neu: nach links wischen löscht eine Routine (roter Knopf wie im Board, mit Rückgängig). Für VoiceOver/Tastatur bleibt Löschen im ⋯ der Routine
- Unterseiten (Neue Routine, Vorlagen, Editor) unverändert
- checks.js: TC29 (Rand, +, Abschnittskopf wie Board, Kontrast der Liste in allen Themes). iPhone 13: 529/529, Desktop 497/503 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 21.12.2026 (Start auf dem iPhone: + unten, Aufgabe mittig, „Danach“ abschaltbar, Version 102)**:
- Wunsch Moritz (Screenshot mit Skizze): „Neue Aufgabe“ nach unten, Aufgabe zentriert
- Der runde + (`#addTop`) sitzt jetzt unten rechts direkt über „Erledigt“ statt oben rechts. Ruhige Ansicht und Aa rücken oben wieder an den Rand
- Die Aufgabe steht mittig zwischen der Knopfleiste oben (bzw. „Danach“, wenn es angezeigt wird) und dem +. Vorher hielt `#stage` immer 150 px oben frei, auch ohne „Danach“, deshalb saß die Aufgabe zu tief
- Toast rückt über den +
- Wunsch Moritz: „Danach“ (nächste Aufgabe) ein- und ausblendbar. Neuer Schalter „Nächste Aufgabe auf Start zeigen“ unter Optionen → Anordnung & Größe (`state.upNext`, Standard an). Aus: „Danach“ verschwindet, die Aufgabe rückt wieder in die Mitte
- Geprüft: Playwright iPhone 14 Pro (mit und ohne „Danach“), checks.js iPhone 13 397/397, Desktop 365/371 (bekanntes TC2 von main). Nicht geprüft: echtes iPhone

**Stand 20.12.2026 (Wellen im Routinen-Ablauf barrierefrei, Version 100)**:
- Frage Moritz: Ist die Wellen-Animation barrierefrei? Geprüft: „Bewegung reduzieren“ stoppte sie schon, Schritt und Zeit sind für VoiceOver erreichbar (Schritt als Live-Region, Wellen `aria-hidden`)
- Neu: Die Wellen treiben nur, solange der Timer eines Schritts läuft. Pause hält alle Bewegung an (WCAG 2.2.2 „Pausieren, Beenden, Ausblenden“), Schritte ohne Timer und das Ende stehen still. Der Schalter „Wellen bewegen (Hintergrund und Routinen)“ unter Aussehen ist jetzt immer sichtbar und gilt auch für den Ablauf
- „Geschafft“-Zeile am Ende (`#rrEndSub`) in voller Textfarbe: gedämpfter Text lag auf der vollen Welle in mehreren Themes unter 4,5 : 1 (z. B. Papier 3,9)
- checks.js: TC27 (Pause stoppt die Wellen), TC28 (Text über den Wellen in voller Farbe). iPhone 13: 397/397, Desktop 365/371 (bekanntes TC2 von main)

**Stand 20.12.2026 (HIG-Prüfung: laufende Routine auf Start, ein +-Knopf, Kontrast, Version 99)**:
- Wunsch Moritz: ganze App gegen die Apple HIG prüfen, einheitliche Bedienung iOS first, alle Designs barrierefrei (Handreichung „Barrierefreie mobile Apps“ der BFIT-Bund), laufende Routinen auf dem Start-Screen
- Laufende Routine ist jetzt der Inhalt des Start-Tabs: Die Tab-Leiste bleibt sichtbar, Board/Routinen/Optionen lassen sich öffnen, die Routine läuft weiter. Auf den anderen Tabs zeigt eine Mini-Leiste über der Tab-Leiste Routine, Schritt und Zeit (wie der Mini-Player in iOS Musik); Antippen führt zurück. `#routRun` liegt dafür unter den Views (z-index 7), gilt nicht mehr als modaler Dialog (Tab erreicht die Tab-Leiste), `--tabH` wächst um `--miniH`. Dieselbe Routine nochmal starten führt nur zurück. ✕ beendet weiterhin (mit „Fortsetzen“)
- Ein Hinzufügen-Knopf überall: runder 44-pt-+ oben rechts auf Start, Board und Routinen (`.addBtn`); „+ Neue Routine“ als Text entfällt (Label jetzt per aria-label). Farbig nur, wenn er der nächste Schritt ist
- Entscheidung Moritz: alle 13 Themes bleiben, nur Kontrast repariert: Standard hell (gedämpfter Text, Rot), Alucard (gedämpfter Text, Rot), Catppuccin Latte (gedämpfter Text, Rot), Nord hell (Rot), anksbanks (Rot). Jetzt alle ≥ 4,5 : 1 auf Hintergrund und Fenster
- checks.js: TC23 (gedämpfter Text und Rot je Theme auf Hintergrund und Fenster), TC24 (Routine läuft beim Tabwechsel weiter, Mini-Leiste führt zurück, ≥ 44 pt)
- Geprüft: Playwright iPhone 13 und Desktop 1280 px, keine JS-Fehler; checks.js 395/395 (iPhone 13) und 365/371 (Desktop): die 6 Fehler sind das bekannte TC2 von main. Nicht geprüft: echtes iPhone, VoiceOver

**Stand 20.12.2026 (Routinen aufgeräumt nach Style Guide, Version 96)**:
- Wunsch Moritz (Screenshot): Routinen-Ansicht zu unübersichtlich. Nur die eigenen Routinen zeigen, ein Knopf „Neue Routine“, Klick auf eine Routine öffnet sie so groß wie der Routinen-Screen, Verlauf erstmal weg. Bedienung an iOS/macOS orientieren (Apple HIG), Style Guide anlegen, auch aus dem „Handbuch Grafikdesign“ abgeleitet
- Neu: [docs/style-guide.md](docs/style-guide.md) (Navigation, Listen, Knöpfe, Schrift, Abstände, Farbe, Checkliste), geprüft gegen die HIG-Seiten Toolbars, Lists and tables, Sheets
- Liste: nur eigene Routinen als gruppierte Liste wie in den iOS-Einstellungen (Abschnitte „Heute“ / „Weitere“, Trennlinien ab dem Text, ▶ rechts). „+ Neue Routine“ oben rechts neben dem Titel statt unten
- „+ Neue Routine“ öffnet eine eigene Seite (`#routNewOv`): „Leere Routine“, darunter Vorlagen und Berühmte Tagesabläufe als gruppierte Listen mit › (vorher gestrichelte Box mit Karten in der Liste)
- Editor (`#routEdOv`) ist jetzt eine Seite statt eines Dialogs: gleiche Fläche wie die Routinen-Ansicht (Handy: bis zur Tab-Leiste, Desktop: 760-px-Spalte), Leiste oben mit ‹ (zurück, speichert wie bisher mit Rückgängig), Titel, „Fertig“. Unten Starten und Start-Link, „Routine löschen“ als rote Zeile ganz unten. Seiten schieben sich von rechts herein; anderer Tab schließt sie, erneutes Tippen auf „Routinen“ führt zur Liste zurück
- Verlauf im Editor entfernt (Anzeige, Texte, CSS). Die Daten (`log`) werden weiter gespeichert, die Anzeige kann zurückkommen
- Nachtrag (Screenshots Moritz von Routinery, nur zur Orientierung): Routine als Detailseite statt Formular. Großer Titel (Name, direkt editierbar, bricht um), darunter eine Zeile „Mo–Fr 04:00 · 5 Std.“, Antippen klappt Wann?/Tage/Uhrzeit auf. Schritte als Karten (Nummer, Symbol, Name, Minuten); Antippen öffnet den Schritt einzeln (`#stepOv`: großes Symbol, Name, Dauer, Optional, Nach oben/unten, Duplizieren · Entfernen, Fertig). Unten bleibt „Starten – endet um 8:36“ stehen, daneben ein runder +-Knopf (neuer Schritt, öffnet ihn direkt; leer geschlossen = verworfen). Start-Link und Routine löschen hinter ⋯ oben rechts. Kleiner Titel in der Leiste erst nach dem Scrollen
- Vorlagen bekommen eine eigene Seite (`#routTplOv`): Name, Wann? und Quelle, Schritte mit rundem + zum Auswählen, unten „Alle übernehmen“ bzw. „2 Schritte übernehmen“ → neue Routine im Editor. Ein Feld `desc` in den Vorlagen würde als Beschreibung angezeigt (gibt es noch nicht; Vorlagen-Daten ändert PR 40)
- Wunsch Moritz: Schritte per Drag and Drop sortieren. Maus: ziehen ab 5 px; Touch: kurz halten (220 ms), dann ziehen, vorher bewegen = scrollen. Die Karte folgt dem Finger, die anderen gleiten zur Seite, am Rand scrollt die Seite mit; der Klick nach dem Loslassen öffnet den Schritt nicht. Nach oben/unten im Schritt-Fenster bleibt für Tastatur und Screenreader
- Wunsch Moritz: Schritte länger als 180 Min. `R_MAX_MIN` jetzt 720 (12 Std.), docs/sync-format.md angepasst. Im Ablauf ab einer Stunde als 2:05:00 statt 125:00. Entscheidung Moritz: auch der Fokus-Timer darf jetzt bis 240 Min. (Web `DUR_MAX`/Eingabefelder, Kotlin-Kern `FOCUS_MAX_MIN`, Android-App, Fokus-Sperre Android/Windows/native: Obergrenze 245 Min.). Neue APK/Windows-Version nötig, damit die Sperre dort länger als 125 Min. annimmt
- Wunsch Moritz: Sperre doppelt absichern. Web (Android- und Windows-Hülle) und native Android-App fragen jetzt zweimal: erst was die Sperre bedeutet, dann „Letzte Bestätigung … Sicher für n Min.?“ mit „Ja, n Min. sperren“. Abbrechen bzw. erneutes Öffnen beginnt wieder bei Schritt 1. Native App: kommt mit dem nächsten APK-Build
- Bewusst nicht übernommen: Ton während des Schritts, Auto-Weiter, Kontext, Notiz pro Schritt, Statistik (neue Funktionen, erst vorschlagen)
- tests/checks.js scannt auch die Seiten „Neue Routine“, Vorlage und das Schritt-Fenster
- Geprüft: Playwright Desktop 1400 px und iPhone 13, hell und dunkel (Liste, Neue Routine, Vorlage mit Auswahl → Editor, Detailseite, Zeitplan aufklappen, Schritt bearbeiten/anlegen/verwerfen, ⋯-Menü, Tab-Wechsel schließt die Seiten), keine JS-Fehler; checks.js 306/306 (iPhone 13) und 277/283 (Desktop): die 6 Fehler sind TC2 „Neue Aufgabe und Board gleich stark“ und kommen schon auf main vor (seit den gruppierten Knöpfen, Version 92). Nicht geprüft: echtes iPhone, VoiceOver

**Stand 20.12.2026 (Routinen-Vorlagen nach Studienlage, Version 95)**:
- Wunsch Moritz: Jeff Bezos und Abläufe streichen, die für die meisten nicht passen; Vorlagen auf das stützen, was laut Studien wirkt (Recherche mit Consensus)
- Gestrichen: Bezos, Tim Cook und Murakami (Start gegen 4 Uhr), Franklin morgens (5 Uhr), Schwarzenegger (vor 6 Uhr, Stall), Darwin (5-Std.-Blöcke), Huberman (Salzwasser, „Kaffee erst nach 90 Min.“ ohne Beleg). Berühmte Abläufe bleiben nur drei: Franklin Abend, Tim Ferriss, Bill Gates Abend
- Geschärft: Morgens mit Tageslicht-Gang und Wenn-dann-Plan (Burns 2021, Gollwitzer 2006); Abend runterfahren mit To-do-Liste für morgen (Scullin 2018) und optional „Drei gute Dinge“ (Choi 2025), Quelle jetzt Chaput 2020 (Schlafregelmäßigkeit)
- Neu: Kurze Pause (Albulescu 2022), Bewegungsrunde (Pearce 2022), Durchatmen (Fincham 2023). Quellen-Links: DOI (Albulescu, Fincham) oder PubMed (Burns, Pearce, Chaput). Feierabend, Wochenrückblick, Vor dem Fokus unverändert (bewährte Methoden, nicht untersucht)
- Geprüft: Playwright, alle Vorlagen DE/EN laden, alle Symbole vorhanden, keine JS-Fehler. Nicht geprüft: checks.js, echte Geräte

**Stand 19.12.2026 (Knöpfe unter der Aufgabe gruppiert, Ziehen in der Liste, Version 92)**:
- Wunsch Moritz (Kommentar am Screenshot): Knöpfe unter der Aufgabe einfacher zu verstehen anordnen. Aus drei Varianten gewählt: „Gruppiert“
- Knöpfe (ab 601 px, solange „Erledigt“ sichtbar ist): „Erledigt“ allein und etwas größer als Hauptknopf, darunter „+ Notiz“ und „+ Neue Aufgabe“ nebeneinander als leise Textknöpfe. Dafür neuer `#noteBtn` in `#actions` (klickt `#noteAdd`), `#noteAdd` unter der Aufgabe ist dann ausgeblendet. Gibt es schon eine Notiz, fehlt „+ Notiz“ wie vorher. Ohne Aufgabe bleibt „Neue Aufgabe“ der farbige nächste Schritt. iPhone-Layout unverändert
- Wunsch Moritz: Drag and Drop in der Liste rechts auf Start. Natives HTML-Drag (nur Maus, die Liste gibt es nur auf breiten Fenstern): innerhalb eines Abschnitts sortieren oder in einen anderen ziehen (`moveTo`, also mit der Grenze von 3 in Jetzt). Eine Linie in der Schrittfarbe zeigt die Zielstelle; leere Abschnitte erscheinen beim Ziehen als „Hierher ziehen“, eingeklappte nehmen am Ende auf
- Geprüft: Playwright 1600 px hell und dunkel, 900 px, iPhone 390 px (unverändert); + Notiz öffnet das Feld mit Fokus, verschwindet mit Notiz; Ziehen: sortieren in Jetzt, Als Nächstes → Jetzt, in leeres Irgendwann; keine JS-Fehler. Nicht geprüft: checks.js, Touch-Ziehen auf Tablets

**Stand 19.12.2026 (Start auf dem Desktop: Aufgabe mittig, Liste ausblendbar, Version 91)**:
- Wunsch Moritz (Screenshot): Die Aufgabe stand neben der Liste rechts nicht in der Fenstermitte, und die Liste soll sich ausblenden lassen
- Mitte: `#stage` bekommt links so viel Platz wie die Liste rechts (324 px), in Fenstern unter 1400 px weniger (`clamp(0px, 100vw - 1076px, 324px)`), damit die Aufgabe genug Breite behält. `fitTask` rechnet mit derselben Breite. Liste unten unverändert
- Ausblenden: neuer Knopf oben rechts neben „Ruhige Ansicht“ (`#listBtn`, ab 1000 px Breite und nur wenn es Aufgaben gibt), schaltet denselben Wert wie Optionen → „Alle Aufgaben auf Start zeigen“ (`state.side`), bleibt also nach dem Neuladen. Ist die Liste aus, erscheint wie früher „Danach“ unten rechts. Verschwindet in der ruhigen Ansicht mit den anderen Knöpfen
- Geprüft: Playwright 1920 und 1200 px (Mitte der Aufgabe = Fenstermitte bei 1920, Knopf blendet aus und ein, Zustand bleibt nach Neuladen, keine JS-Fehler). Nicht geprüft: checks.js, echte Geräte

**Stand 19.12.2026 (Sechs neue Promi-Vorlagen, Version 90)**:
- Wunsch Moritz: mehr Vorlagen von aktuellen Promis, nur selbst beschriebene Abläufe mit Quelle. Neu: Jeff Bezos (Economic Club 2018), Andrew Huberman (Huberman Lab „Daily Tools“), Tim Ferriss (5 Morning Rituals, drei davon optional → Kurzversion), Arnold Schwarzenegger (Newsletter / The Atlantic), Bill Gates Abend (Reddit-AMA, Seattle Times), Tim Cook (Axios 2018, Sport optional, weil nur von Artikeln belegt). Oprah weggelassen (keine eigene Beschreibung gefunden). Minuten geschätzt, wo die Person keine nennt
- Vorlagen-Schritte können jetzt ein viertes Feld tragen (1 = optional)

**Stand 19.12.2026 (Routinen verständlicher und barrierefrei, Version 89)**:
- Wunsch Moritz: Routinen beim ersten Mal erklären, Routinen optisch von Aufgaben unterscheiden („warum keine Wellen?“), Animationen, die beim Verstehen helfen, alles als neuer oder beeinträchtigter Nutzer prüfen
- Erklärung: Beim ersten Öffnen steht oben in der Liste „So funktionieren Routinen“ (3 Punkte: einmal anlegen, ▶ startet Schritt für Schritt, bleibt erhalten) mit einer kleinen Endlos-Vorschau des Ablaufs (Schritt wechselt, Balken füllen sich, Welle steigt). „Verstanden“ blendet sie aus (`state.routIntro`, lokal), das i neben „Routinen“ holt sie zurück (aria-controls/aria-expanded statt Tooltip)
- Erster Ablauf: einmal ein kurzer Hinweis unter den Knöpfen (Touch: „Erledigt“ und Ton; Tastatur: Enter, →, ←, Leertaste), weg nach dem ersten Schritt (`state.rrHint`, lokal)
- Ablauf-Ansicht: Welle in der Farbe der Routine (sonst Akzentfarbe) von unten, steigt mit dem Fortschritt (Schritte + Timer), am Ende voll. Unterscheidet Routine und Aufgabe auf einen Blick. Driftet langsam, steht still bei „Bewegung reduzieren“
- Schrittwechsel animiert: neuer Schritt kommt von unten (wo „Danach“ stand), zurück von oben, fertiger Balken blinkt kurz, „Geschafft“ springt sanft auf. Bei „Bewegung reduzieren“ keine Animation
- Editor (Screenshot Moritz): lange Schrittnamen brechen jetzt um statt abgeschnitten (textarea, wächst mit, Zeilenumbrüche beim Einfügen → Leerzeichen). Vorlagen mit fester Uhrzeit im „Wann?“ („4 Uhr morgens“, „18 Uhr“, „6 p.m.“, nicht „Vor 8 Uhr“) füllen das Uhrzeit-Feld vor. Leeres Uhrzeit-Feld zeigt auf iOS „keine“ statt eines leeren Kastens
- Barrierefreiheit: Wochentage mit vollem Namen für Screenreader, Schritt- und Minutenfelder als „Schritt 3“ / „Minuten für Schritt 3“; Fokus springt nach dem Schließen des Editors auf die bearbeitete Routine, nach dem Beenden eines Ablaufs auf den aktiven Tab (vorher landete er im Nichts); „Danach:“ im Ablauf in voller Textfarbe (auf der Welle sonst unter 4,5:1)
- tests/checks.js TC7: ein i-Knopf darf statt Tooltip eine Erklärung öffnen (aria-controls)
- Geprüft: axe-core (WCAG 2.2 AA + Best Practice) auf Liste, Editor, Ablauf (Schritt 1, 3, 4) und Ende, hell und dunkel: keine Fehler außer einem alten (role=dialog auf dem form des Editors, minor); nur Tastatur (R, Tab, Enter, Esc, →, ←); 320 px Breite mit 200 % Schrift ohne waagrechtes Scrollen; „Bewegung reduzieren“ (keine CSS-Animationen, Vorschau als Standbild); checks.js 306/306 (iPhone 13) und 305/305 (Desktop). Nicht geprüft: echtes iPhone mit VoiceOver

**Stand 19.12.2026 (Wischen zum Löschen, Vorschläge nur beim Tippen, Version 88)**:
- Wunsch Moritz: Im Board auf dem iPhone eine Aufgabe nach links wischen → roter „Löschen“-Knopf dahinter (wie iOS). Über die halbe Knopfbreite oder schnell → bleibt offen, über ~60 % der Zeilenbreite → sofort gelöscht (Rückgängig im Hinweis wie beim Menü). Tippen woanders schließt; Tippen auf die offene Zeile schließt nur. Senkrecht scrollt wie bisher, Halten zieht wie bisher. Nur Touch-Events, Maus unverändert
- Wunsch Moritz: „Neue Aufgabe“ zeigt bei leerem Feld keine Vorschläge mehr, nur noch bereits erledigte Aufgaben, die zum Getippten passen (Anfang zuerst, dann enthält)
- Geprüft: Playwright iPhone 13 mit Touch (wischen öffnet, Tippen schließt ohne Erledigen, Knopf löscht, ganz durchwischen löscht, kurzes Wischen springt zurück, Halten + Ziehen sortiert weiter), Vorschläge (leer: keine, „jog“: Joggen, kein Treffer: keine), checks.js 306/306 (iPhone 13) und 305/305 (Desktop 1400 px). Nicht geprüft: echtes iPhone

**Stand 19.12.2026 (Routinen ausgebaut: Symbole, Zeitplan, Verlauf, Kurzversion, Version 87)**:
- Wunsch Moritz: Funktionen der Routinen nach dem Vorbild Routinery übernehmen (nur Funktionen, kein Design/Branding), Symbole bei Routinen, Vorlagen klar von eigenen Routinen trennen
- Symbole: Routine und jeder Schritt können ein Lucide-Symbol haben (gleicher Satz wie Aufgaben, `iconMenu`), Routine zusätzlich eine Farbe (TASK_COLORS) für die Icon-Kachel; Vorlagen bringen Symbole und Farben mit; im Ablauf groß über dem Schritt
- Liste: „Meine Routinen“ mit „Heute“ (nach Uhrzeit) und „Weitere“; Vorlagen in eigener gestrichelter Box als Karten mit Icon, Schrittzahl und Dauer
- Zeitplan: Wochentage + Uhrzeit (`days` 0–6 wie getDay, `time` "HH:MM"); Erinnerung (Ton, Benachrichtigung, Toast „Starten“) nur solange Mono offen ist, einmal pro Tag (`state.rremind`, lokal)
- Ablauf: Schritte vorlesen (speechSynthesis, `state.rvoice`, lokal), Kurzversion (Schritte als optional markieren, ▶ fragt Ganz/Kurz), Verlauf `log` (max. 30: Zeitpunkt, Gesamtdauer, echte Dauer je Schritt ohne Pausen) im Editor als „Diese Woche n× · letzte 30 Tage n× · ⌀“ und geplant vs. ⌀ je Schritt
- Editor: Schritt-Menü ⋯ (Symbol, Optional, Duplizieren, verschieben, entfernen), auf dem Handy ohne ↑↓-Knöpfe; Start-Link `#routine=<id>` kopieren (startet sofort, z. B. aus Kalender oder Kurzbefehl)
- Bewusst weggelassen: Streak-Pflanze (widerspricht „keine strengen Streaks“), Stimmung, Teilen, KI. Nur nativ möglich (später): Widgets, Live Activity, Watch, Siri, Erinnerung bei geschlossener App
- „+ Neue Routine“ in der Akzentfarbe (Wunsch Moritz), die Liste selbst hat keinen anderen farbigen Knopf
- Nebenbei behoben: „Schritt 1 von n“ brach beim ersten Schritt um (versteckter Zurück-Knopf nahm die Spalte weg)
- Geprüft: eigener Browser-Test 38/38 (Desktop + iPhone 13), checks.js 283/283 und 284/284, Screenshots hell/dunkel

**Stand 19.12.2026 (Daumen-Layout auf dem Handy, Version 85)**:
- Wunsch Moritz (Entwurf C aus drei Varianten, plus „Aufgabe zentrierter“ und „Danach ganz nach oben“): nur bis 600 px Breite, Desktop unverändert
- Aufgabe mittig im freien Raum zwischen oben und den Knöpfen. „Danach“ als antippbare Karte mit › (öffnet weiter das Board) oben unter der Symbolleiste (Wunsch Moritz); „Erledigt“ breit ganz unten über der Tab-Leiste (Daumen). placeHome() hängt den Timer-Knopf #tOn in #notes, beim Wechsel der Breite zurück
- „Neue Aufgabe“ als rundes + oben rechts (#addTop), solange es eine Aufgabe gibt; ohne Aufgabe bleibt der breite Knopf unten. Symbol über der Aufgabe 40 px, ohne Aufgabenfarbe in der Akzentfarbe. Timer (wenn aus) und + Notiz als zwei Chips unter der Aufgabe
- checks.js TC1 prüft jetzt auch #addTop, #tOn, #noteAdd und erkennt feste Elemente (getClientRects statt offsetParent)
- Geprüft: checks.js 306/306 (iPhone 13) und 305/305 (Desktop 1400 px), Screenshots iPhone (Timer an/aus, Notiz, leer, erledigt), 820 px unverändert, Wechsel der Breite. Nicht geprüft: echtes iPhone

**Stand 19.12.2026 (Symbole: Suche und mehr Auswahl, Version 84)**:
- Wunsch Moritz: Symbole durchsuchbar, mehr Symbole. Suchfeld oben im Symbol-Raster („Symbol suchen“); jedes eingetippte Wort muss den Anfang eines Wortes treffen (Lucide-Name, deutsche Suchbegriffe, englische Lucide-Tags), Groß/klein und Umlaute egal („wasche“ findet Wäsche, „sport“ nicht „transport“). Enter nimmt den ersten Treffer; Desktop: Fokus im Suchfeld, Touch: nicht (keine Tastatur ungefragt)
- 183 weitere Lucide-Symbole (jetzt 359: 56 Standard + 303 hinter „Mehr Symbole“). ICON_WORDS: pro Symbol deutsche Begriffe (erster = deutsches Etikett, eindeutig) | englische Tags aus tags.json. iconNames.de entfällt (leer, Etikett aus ICON_WORDS). index.html jetzt ~527 KB
- Geprüft: Suchtest Desktop und iPhone 13 (sport, wasche, steuer, gym, katze, kein Treffer, zwei Wörter, Enter wählt), checks.js 283/283 und 284/284, sync-testdata --check ok

**Stand 19.12.2026 (Symbol direkt beim Anlegen, Version 84)**:
- Wunsch Moritz: Beim Erstellen einer Aufgabe ein Symbol wählen können. Im Fenster „Neue Aufgabe“ steht links vom Eingabefeld ein Knopf (gestrichelt, Lucide smile-plus); er öffnet dasselbe Symbol-Raster wie im Menü ⋯ (56 Standard, „Mehr Symbole“, „Kein Symbol“). Gewähltes Symbol erscheint im Knopf und wird mit der Aufgabe gespeichert; nach „+ Weitere“ und beim nächsten Öffnen ist es wieder leer
- Technik: openIconPicker zu iconPicker({ cur, color, pick, keep }) verallgemeinert; auf Touch bleibt der Fokus im Feld (Tastatur bleibt offen). placeMenu: beim Knopf links ausgerichtet; ist das Raster höher als der Platz über oder unter dem Knopf, scrollt das Raster, statt den Knopf zu verdecken. Schließen des Fensters schließt das Raster; Esc schließt zuerst das Raster. Gesperrt (Fokus-Sperre): Knopf ausgeblendet
- Geprüft: Browser-Test Desktop und iPhone 13 (wählen, „+ Weitere“ setzt zurück, Enter speichert, Knopf schaltet um, Esc, keine Konsolenfehler), checks.js 283/283 (Desktop) und 284/284 (iPhone 13), sync-testdata --check ok. Nicht geprüft: echtes iPhone mit Bildschirmtastatur

**Stand 18.12.2026 (Symbole für Aufgaben, Version 82)**:
- Neu: Jede Aufgabe kann ein Symbol bekommen (Wunsch Moritz, Vorbild: farbige Linien-Icons). Quelle: Lucide (lucide-static 1.94.0, ISC, Hinweis im Code bei TASK_ICONS), nur die inneren SVG-Elemente direkt in index.html, kein Build-Schritt, offline. 56 Standard-Symbole (Alltag, Arbeit, Haushalt, Sport, Geld …), dahinter „Mehr Symbole (120)“ für alle, die mit der Standardauswahl nicht zufrieden sind
- Auswahl: Menü ⋯ → „Symbol…“ öffnet ein Raster an derselben Stelle (7 Spalten, Touch 44 pt), „Kein Symbol“ entfernt es. Das Symbol nimmt die Aufgabenfarbe an (ohne Farbe grau) und ersetzt im Board den Farbpunkt, auf dem Startbildschirm den Punkt über der Aufgabe
- Daten: state.icons (Text → Lucide-Name) wie colors: wandert beim Umbenennen mit, Rückgängig stellt es wieder her, verwaiste Einträge werden aufgeräumt, unbekannte Namen bleiben erhalten. Sync-Feld icons (SYNC_KNOWN, mergeSync nimmt es für neue lokale Aufgaben mit), auch im Übertragungs-Link. docs/sync-format.md ergänzt; sync-testdata unverändert (kein neuer Fall, damit der Kotlin-Kern nicht abweicht)
- Geprüft: Browser-Test Desktop und iPhone 13 (Auswahl, „Mehr Symbole“, Speichern, keine Konsolenfehler), Zusatztest (Aufräumen, unbekannter Name bleibt, Löschen + Rückgängig, Merge, Payload), checks.js 283/283 (Desktop, nach Merge mit den vier Tabs) und 284/284 (iPhone 13), sync-testdata --check ok; Symbole auch in der neuen Aufgabenliste neben der Aufgabe. Nicht geprüft: echtes iPhone
- Offen: Symbole in der nativen Android-App (Kern behält das Feld nur als unbekanntes Feld; Pfade lassen sich als ImageVector in MonoIcons übernehmen); deutsche Namen nur für die 56 Standard-Symbole (die übrigen zeigen den Lucide-Namen als Tooltip)

**Stand 18.12.2026 (Vier Tabs auch am Desktop, Aufgabenliste neben der Aufgabe, Version 81)**:
- Wunsch Moritz: Website mehr wie die App, vier Tabs, gleiches Verhalten; Aufgaben immer als Übersicht, nicht nur die aktuelle
- Tab-Leiste Start · Board · Routinen · Optionen jetzt auf jeder Breite. Bis 600 px wie bisher über die ganze Breite; breiter als schwebende Kapsel unten in der Mitte (460 px). Board, Routinen und Optionen sind dort ganze Seiten als ruhige Spalte (760 px) statt Dialoge; Esc oder Start führt zurück. Knöpfe Board, Routinen, Optionen und Hilfe auf dem Startbildschirm entfallen (Hilfe steckt in Optionen → So geht’s), Tasten B und R bleiben
- Ab 1000 px: rechts neben der Aufgabe die Liste aller Aufgaben (Jetzt, Als Nächstes, Irgendwann einklappbar wie im Board). Kreis = erledigt (mit Rückgängig), Klick oder ⋯ = das Menü aus dem Board (Als Fokus, verschieben, Farbe, löschen). Aufgabengröße richtet sich nach dem Platz links davon; „Danach“ entfällt, solange die Liste sichtbar ist; blendet in der ruhigen Ansicht aus und wird während des Fokus gedämpft. Abschaltbar unter Optionen → Anordnung & Größe („Alle Aufgaben neben der aktuellen“, Feld `side`, nicht synchronisiert)
- Nach Layout-Vorschlägen (A rechts, D unten) Wunsch Moritz: A und D umschaltbar. Liste unten = drei Spalten über die ganze Breite über der Tab-Leiste, Aufgabe wird nach Höhe begrenzt (min(10vw, 10vh)). Umschalten per Knopf oben rechts in der Liste oder Optionen → Anordnung & Größe („Liste steht: Rechts / Unten“, Feld `sidePos`). Unter 720 px Fensterhöhe steht die Liste trotzdem rechts
- Ansichten sind keine modalen Dialoge mehr (kein aria-modal, Tab läuft weiter zur Tab-Leiste)
- checks.js TC1 prüft jetzt auch den Kontrast der Liste (Überschriften, Zeilen, Irgendwann) in allen Themes
- Geprüft: checks.js 305/305 (Desktop 1400 px, Liste rechts und unten, vorher 239 ohne die neuen Kontrastfälle) und 284/284 (iPhone 13), Screenshots in sechs Themes bei 1280 px, 820 px ohne Liste, Handy unverändert; Klick-Test Liste (Menü, Als Fokus, Abhaken), B/Esc/Tabs. Nicht geprüft: Windows-App und Browser-Erweiterung im echten Fenster

**Stand 18.12.2026 (Routinen-Vorlagen mit Quellen, Version 80)**:
- Vorlagen stehen jetzt immer unter der Routinen-Liste, in zwei Gruppen. Alltag: Morgens, Vor dem Fokus, Feierabend (nach Cal Newports Shutdown Ritual), Wochenrückblick (nach David Allens GTD Weekly Review), Abend runterfahren (nach Harvard Health, Sleep hygiene). Berühmte Tagesabläufe: Morgen und Abend nach Benjamin Franklin (Autobiografie, Tagesplan), Vormittag nach Charles Darwin (Francis Darwin, Life and Letters 1887, Kap. 3), Tag nach Haruki Murakami (Paris Review 2004)
- Jede Vorlage mit Quelle trägt `src: { t, u }` (nur https-Links) in die Routine; der Editor zeigt „Vorlage nach: …“ mit Link. Dauern sind auf Schritte verkürzt und gerundet
- Geprüft: Quellen gegengelesen (Franklin: Fragen und Abfolge aus dem Tagesplan; Murakami: Zitat über die Paris Review; Darwin: Zeiten über Mason Currey, Daily Rituals, Primärtext nicht direkt eingesehen; Newport und GTD aus den Original-Seiten). checks.js 239/239 und 284/284, Browser-Tests grün

**Stand 18.12.2026 (Routinen, Version 77)**:
- Neu: Routinen nach der Idee aus docs/ideas.md (Anstoß: App Routinery, nichts übernommen außer dem Prinzip). Eine Routine = Name, optional „Wann?“ (fester Auslöser), Schritte mit eigener Dauer in Minuten (leer = ohne Timer). Bleibt nach dem Abschluss erhalten, merkt sich nur „zuletzt“ (keine Streaks)
- Zugang: iPhone eigener Tab „Routinen“ (vier Tabs), Desktop Knopf „Routinen“ im Board-Kopf, auf dem Startbildschirm erst, wenn es eine Routine gibt; Taste R. Leere Liste bietet drei Vorlagen (Morgens, Feierabend, Vor dem Fokus)
- Editor: Schritte ordnen (↑ ↓), entfernen, Enter = neuer Schritt; Schließen speichert, leere neue Routine wird verworfen; Löschen mit Rückgängig
- Ablauf: Vollbild wie die Startansicht, ein Schritt groß, eigener Timer (Pause, +1 Min.), Fortschritt in Segmenten, „Danach: …“. Zeit um → Ton, Vibration, Benachrichtigung, dann zählt er weiter (+0:12) statt selbst weiterzuspringen. Enter = erledigt, Leertaste = Pause, → = überspringen, Esc beendet (Toast „Fortsetzen“). Läuft nach Neuladen weiter, Display bleibt an (Einstellung „Display anlassen“)
- Sync: Felder routines/routinesDel (pro id gewinnt die neuere Änderung at, gelöschte bleiben gelöscht), v bleibt 1, nur gesendet, wenn das Gerät Routinen benutzt hat; ein Stand ohne die Felder lässt die eigenen Routinen in Ruhe. Laufende Routine wird nicht synchronisiert. Kotlin-Kern (Merger) führt sie genauso zusammen; zwei neue Merge-Fälle in sync-testdata.json
- Geprüft: eigener Browser-Test (22 Fälle: Anlegen, Esc speichert, Timer, Überzeit, +1, Neuladen, Beenden/Fortsetzen, Abschluss, Sync-Merge/-Löschen/-Schutz, Löschen + Rückgängig), checks.js 239/239 (Desktop) und 284/284 (iPhone 13), sync-testdata --check, `:shared:jvmTest` 61/61 (lokal ohne Android-Plugin gebaut), Kontrast im Ablauf in allen Themes wie auf dem Startbildschirm. Nicht geprüft: echtes iPhone, Benachrichtigung im Hintergrund
- Nach Heuristik-Review (Nielsen, Apple HIG) ergänzt: Schritt zurück im Ablauf (‹ neben „Schritt x von n“, Taste ←), auf dem Abschluss-Bildschirm „‹ Zurück“ (macht „zuletzt“ rückgängig); Editor mit ✕/Esc speichert weiter, zeigt aber „… gespeichert · Rückgängig“ (neue Routine: entfernt + gelöscht-Marke), „Fertig“ ohne Toast; Tippflächen auf dem Handy ≥ 44 pt (Editor-Knöpfe 36×44 + unsichtbare Vergrößerung, Pause/+1/‹ vergrößert, Eingabefelder 44 hoch). checks.js TC21 prüft jetzt auch Routinen-Liste, Editor und Ablauf: 239/239 und 284/284; eigener Zusatztest 10/10
- Offen: Routinen in der nativen Android-App anzeigen; Code-Kopie unten nicht aktualisiert

**Stand 14.12.2026 (Politur und Prüfung, Entscheidung: Web-App bleibt JavaScript)**:
- Entscheidung Moritz: Die Web-App wird nicht auf den Kotlin-Kern umgestellt. Web-App und Kern bleiben über die gemeinsamen Testdaten (docs/sync-testdata.json) im Gleichschritt; core.yml prüft bei jeder Änderung an deploy/index.html oder shared/ beide Seiten. Nächster großer Schritt: iPhone-App auf dem Kern. Doku (README, architecture, native-app, sync-format, code-rundgang) entsprechend angepasst
- tests/checks.js: TC19 (ruhige Ansicht) schlug in einem frischen Browserprofil fehl, weil Willkommen-Fenster und Tour die ruhige Ansicht zurückhalten; der Test stellt beides jetzt kurz beiseite. Canvas mit willReadFrequently (keine Konsolen-Warnung mehr)
- Info-Seite: Karte „Android, neu“ und „Android Alpha: was testen“ zeigen auf Alpha 4 (android-preview-4, APK · 3,6 MB). Kein VERSION-Sprung (Info-Seite gehört nicht zur App)
- Android: ungenutzten Code entfernt (FocusLock.cancelAlarm, Centered, Icons History/Circle/Board/Settings/Sync); native-app.md: Testzahlen aktualisiert (Android 46, Kern 54)
- Code-Kopie unten auf den Stand von Version 73 gebracht (war noch vor den englischen Kommentaren)
- Geprüft: checks.js im Headless-Chromium 239/239 (Desktop) und 284/284 (iPhone 13), keine Konsolenfehler in App und Info-Seite; sync-testdata und design-tokens --check ok; Erweiterungs-ZIP = chrome/ im Repo; Windows-ZIP passt (MonoLock.cs seither nur Kommentare). Kotlin nur über CI (Gradle in der Sandbox nicht baubar)

**Stand 13.12.2026 (Lizenz)**:
- Code unter MIT (LICENSE, Inhaber moritz249). Schriften behalten SIL OFL 1.1 (deploy/fonts/LICENSE.md). README-Abschnitt „License“: Name „Mono“ und Symbol nicht Teil der Lizenz. Geprüft: einziger Autor, keine fremden Code-Abhängigkeiten

**Stand 13.12.2026 (Android Alpha 4: übrige Funktionen der Web-App)**:
- Start: Zeit am Timer antippen → Dauer ändern (Chips 15/25/45/60 und 5/10/15, Zahlfeld, max. 120/60 Min.); oben rechts Knopf „Ruhige Ansicht“ (vier Ecken) und Aa (Regler 60–250 %, Schritte 5, Kleiner/Größer ±10); Größe auch mit zwei Fingern (Hinweis „Größe der Aufgabe: n %“). Spanne der Aufgabengröße jetzt wie die Web-App 60–250 % (vorher 70–150)
- Ruhige Ansicht wie body.zen: alles außer der Aufgabe blendet aus (1,6 s, zurück 0,9 s), auch die Tab-Leiste; von selbst nach 30 s laufendem Fokus ohne Berührung; die weckende Berührung löst nichts aus; neben die Aufgabe tippen schaltet sie für diesen Fokus ab, auf die Aufgabe holt alles kurz zurück
- Einstellungen: „Display anlassen, solange der Timer läuft“ (Standard an, view.keepScreenOn), „So geht’s“ (Hilfe-Zeilen der Web-App, Touch-Fassung). Neuer Tag (lastDay in den Geräte-Einstellungen, auch aus der Shell übernommen): mit Aufgaben in „Als Nächstes“ öffnet sich das Board mit „Neuer Tag. Was bleibt, was kann weg, was kommt später?“
- preview.properties alpha=4 → CI baut Alpha 4 (neuer Schlüssel: alte Preview vorher deinstallieren). Info-Seite auf main zeigt weiter Alpha 2
- Geprüft: `:androidApp:testDebugUnitTest` 46/46 (9 neue in HomeTest: Dauer über Chips/Feld inkl. Obergrenze, ruhige Ansicht von Hand und automatisch, Tipp auf Aufgabe öffnet kein Umbenennen, Aa, Zwei-Finger-Zoom, neuer Tag, erster Start kein neuer Tag, Hilfe), Screenshots 17–21 angesehen; `:shared:jvmTest` 54/54. Nicht geprüft: auf einem echten Gerät; Display-an nicht im Test
- Bewusst noch nicht: Akzentfarbe, Schrift, Wallpaper, Anordnung/Knopfgröße, eigene Themes, Tour, Sprachwahl, Alles zurücksetzen, einmalige QR-Übertragung

**Stand 13.12.2026 (Android: Board per Ziehen ordnen, „Als Nächstes leeren“)**:
- Board der nativen App: Aufgabe gedrückt halten (Vibration), dann ziehen – in eine andere Stelle oder Spalte; die Aufgabe hebt sich als Kopie ab, das Original wird blass, ein Balken zeigt, wo sie landet; am oberen/unteren Rand scrollt die Liste mit. Ist „Jetzt“ voll, rückt die letzte Aufgabe nach „Als Nächstes“ (Hinweis). Kurzes Tippen öffnet weiter das Menü
- Neu im Kern: Action.ClearNext (Board.clearNext, mit Rückgängig); Knopf „Als Nächstes leeren“ im Kopf von „Als Nächstes“ wie in der Web-App. Leer-Texte und Board-Tipp wie in der Web-App
- Geprüft: `:shared:jvmTest` 54/54, `:androidApp:testDebugUnitTest` 37/37, davon 8 neue Zieh-Tests mit echten Touch-Gesten (nach oben in Jetzt = Fokus, innerhalb ordnen, volles Jetzt, kurzes Tippen/Wischen bewegt nichts, unter die letzte Zeile, Rand-Scrollen, Leeren + Rückgängig) und ein Screenshot beim Ziehen. Nicht geprüft: auf einem echten Gerät

**Stand 13.12.2026 (Abschluss des Tages: Android-Alpha, offene Punkte)**:
- Alpha 3 (Branch claude/project-thread-ofmgbp, Aussehen wie die Web-App) in claude/sweet-faraday-eteu3o zusammengeführt; Kern 53/53, Android 29/29, assemblePreview gebaut, Screenshots angesehen
- Alpha 3 hing auf dem Galaxy S10e in einer Installationsschleife. APK geprüft: korrekt signiert, Manifest/Rechte/SDK wie Alpha 2 – einziger Unterschied ist der Signaturschlüssel (jeder CI-Lauf erzeugt einen neuen). Vermutete Ursache: Alpha 2 noch installiert → zuerst deinstallieren. Nicht bestätigt
- Offen: (1) fester Preview-Schlüssel als Repo-Secret PREVIEW_DEBUG_KEYSTORE (Workflow kann das schon), dann Alpha 4; (2) Info-Seite auf main zeigt noch Alpha 2; (3) auf dem Gerät noch nicht bestätigt: Sync, Wecker bei geschlossener App, Seitensperre, QR, Teilen; (4) Release-Build auf dem PC des Nutzers (gleicher Schlüssel wie android/build.sh) für Gerätesperre und Übernahme aus der Shell

**Stand 13.12.2026 (Sync: unbekannte Felder bleiben, Versionsfeld v, Version 72)**:
- syncPayload() schreibt v: SYNC_V (1) und hängt alle Felder an, die die Web-App nicht kennt (SYNC_KNOWN). Diese liegen in sync.extra (localStorage 'startpage-sync'), nie in state (state.v ist die eigene Speicherversion, deshalb filtert applySync auf SYNC_KNOWN). Beim ersten Start mit dem neuen Code werden sie einmal aus sync.last übernommen; „Neuer Code“ nimmt sie mit
- Hat der Server-Stand ein höheres v als SYNC_V, liest die Web-App nur noch (sync.newer, kein PUT) und zeigt syncNewer („Bitte Mono aktualisieren“)
- docs/sync-format.md beschreibt v und die Regel; tests/sync-testdata.mjs hat einen Merge-Fall mit routines. Geprüft: --check grün, Browser-Test mit nachgebautem Server (unbekanntes Feld bleibt, v 2 → kein Upload, alter Stand ohne v, Übernahme aus sync.last)

**Stand 13.12.2026 (Doku: native App läuft weiter)**:
- Android Alpha 2 läuft auf dem Telefon, die Arbeit an der nativen App geht weiter (nicht mehr pausiert). docs/native-app.md: Status, offene Fragen zusammengeführt, Android-Stand „läuft auf dem Gerät“; README ebenso. Kein Code geändert

**Stand 13.12.2026 (Info-Seite: Android Alpha 2)**:
- Karte „Android, neu“ → android-preview-2 (optimierter Build, APK · 3,2 MB statt 37 MB, Alpha 2), „Android Alpha: was testen“ → Release-Seite android-preview-2. Anlass: Alpha 1 installierte auf dem Galaxy S10e sehr langsam
- Geprüft: Release-Asset vorhanden (3 374 582 Bytes). Nicht geprüft: Installation auf dem Telefon

**Stand 13.12.2026 (Android Alpha 2: optimierter Build)**:
- Anlass: Alpha 1 (Debug-Build, 37 MB, debuggable) installierte auf dem Galaxy S10e sehr langsam. Neu: Build-Typ „preview“ wie release mit R8 (isMinifyEnabled + isShrinkResources, proguard-rules.pro), Paket app.mono.android.preview → 3,4 MB, nicht debuggable. release ebenfalls mit R8. android-preview.yml baut jetzt assemblePreview; preview.properties alpha=2
- Geprüft: assemblePreview/assembleRelease ohne Warnungen, 27/27 Tests; mapping.txt: JS-Brücke `result` behält ihren Namen, ServiceLoader von cryptography-kotlin (JDK-Provider) und Ktor (CIO) von R8 aufgelöst. Nicht geprüft: der optimierte Build auf einem Gerät
- Alpha 2 ist mit einem anderen Schlüssel signiert als Alpha 1 → Alpha 1 vorher deinstallieren
- Rückmeldung Nutzer: Alpha 2 installiert und läuft auf dem Galaxy S10e. Einzelne Punkte (Sync, Wecker, Seitensperre, QR, Teilen) noch nicht bestätigt

**Stand 13.12.2026 (Info-Seite: native Android-App als Alpha)**:
- deploy/info/: neue Karte „Android, neu“ (Etikett Alpha, APK · 37 MB, „Die native App zum Testen, installiert sich neben der bisherigen. Noch ohne Gerätesperre.“, Alpha 1 · 13.12.2026) direkt nach der Android-Karte → GitHub-Vorab-Release android-preview-1 / Mono-Preview.apk; in der Anleitungs-Zeile „Android Alpha: was testen“ → Release-Seite. Sechs Karten, also keine über beide Spalten. Kein VERSION-Sprung (Info-Seite gehört nicht zur App)
- Die APK liegt nicht im Repo (≈ 37 MB), sondern im Release; gebaut von .github/workflows/android-preview.yml auf dem Branch der nativen App (Auslöser: alpha in androidApp/preview.properties erhöhen). Für die nächste Alpha Link, Nummer und Größe auf der Karte anpassen
- Geprüft: Abschnitt bei 1200 und 390 px (Bilder), Download-Link liefert die Datei (Release von CI, Tests im Workflow grün). Nicht geprüft: Installation auf einem Telefon

**Stand 13.12.2026 (Native App Phase 4: native Android-App gebaut)**:
- Neu: androidApp/ (Kotlin, Jetpack Compose + Material 3 in Papier-Farben) auf dem Kern shared/ (JVM-Ziel). Ersetzt später die WebView-Shell android/: gleiches Paket app.mono.android, Release mit demselben Schlüssel (~/.android/debug.keystore wie android/build.sh) → Installation über die Shell, Device Owner bleibt. Debug-Build „Mono Preview“ (app.mono.android.preview) installiert sich daneben
- Bildschirme: Fokus (Aufgabe groß, Timer mit Start/Pause/Überspringen/Zurücksetzen, Fortschritt, Notiz, Erledigt → kurze Pause mit Rückgängig → nächste Aufgabe), Board (Jetzt/Als Nächstes/Irgendwann, Tipp auf Aufgabe → Fokus, verschieben, Farbe, umbenennen, Notiz, erledigen, löschen mit Rückgängig), Erledigt-Liste mit Wiederherstellen, Einstellungen (Timer, Sperre Aus/Seiten/Gerät inkl. eigener Domains, Darstellung, Aufgabengröße), Sync (Code + QR, Beitreten per Code/Link/QR-Scan, neuer Code, aus), Sperransicht. Deutsch/Englisch nach Telefonsprache
- Sperre: Code der Shell übernommen (FocusLock.kt, BlockVpn.java), gleiche Prefs/Komponenten → laufende Sperre und Device Owner überstehen das Update. Phasenende als exakter Wecker (PhaseAlarm) mit Ton, Vibration, Benachrichtigung – auch bei geschlossener App. Teilen an Mono → Aufgabe in „Als Nächstes“. Erster Start: WebImport liest localStorage der Shell (Aufgaben, Sync-Code, Sperr-Einstellungen)
- Build: Gradle-Wrapper 9.9.4, AGP 9.5.3, compileSdk 37.2, minSdk 28; ktor-client-core im Kern jetzt `api`. Keine Themes/ruhige Ansicht/Sprachwahl der Web-App (bewusst, vorerst); R8 noch aus (APK ~30 MB)
- Geprüft: `./gradlew :androidApp:testDebugUnitTest` 27/27 (Robolectric: Seitenkürzel gegen BlockVpn, Sperr-Grenzen, Import eines echten localStorage-Beispiels, Auto-Start/Pause/nächste Aufgabe/Sperre beim Start; 13 Bildschirme per Roborazzi gerendert – hell, dunkel, deutsch, Sperre, Board-Menü, Sync mit QR – und angesehen, dabei lila Material-Standardfarben und umbrechenden Sync-Code behoben). assembleRelease/assembleDebug ohne Warnungen; `:shared:jvmTest` weiter 53/53. CI core.yml: neuer Job „android“ (Tests + Debug-Build, Screenshots als Artefakt)
- Nicht geprüft: nichts lief auf einem echten Gerät oder Emulator (kein KVM hier) – Device-Owner-Sperre, VPN, Wecker, Benachrichtigungen, QR-Scan und der WebView-Import müssen auf dem Telefon getestet werden, am besten zuerst mit „Mono Preview“. deploy/download/Mono.apk bleibt bis dahin die Shell. Doku: androidApp/README.md, native-app.md (Abschnitt 10), apps.md, development.md, architecture.md, README

**Stand 12.12.2026 (Native App Phase 1: Kotlin-Kern gebaut)**:
- Neu: shared/ (Kotlin Multiplatform, Kotlin 2.5, Ziele JVM + iosArm64/iosSimulatorArm64, Framework „MonoCore“), Gradle-Build im Wurzelordner (settings.gradle.kts, gradle/libs.versions.toml, gradlew). Inhalt wie in docs/native-app.md: model (MonoState, Done, TimerState, Column, TaskColor), Board, FocusTimer, sync (SyncCode, SyncKeys/SyncCrypto, PayloadCodec, Merger inkl. applyRemote, HttpSyncApi mit Ktor, SyncEngine), store (FileStateStore: eine JSON-Datei, atomar geschrieben), MonoController (StateFlow, speichert nach jeder Änderung, beendet Phasen pünktlich, Sync 1,5 s nach Änderung, Undo)
- Krypto: cryptography-kotlin „optimal“ → JDK auf der JVM, CryptoKit (AES-GCM) + CommonCrypto auf iOS (offene Frage damit geklärt, auf dem iPhone noch zu bestätigen)
- Bewusste Abweichungen: Umbenennen für jede offene Aufgabe, Duplikate abgelehnt; Hinzufügen „als Fokus“ setzt vorn ein; Server-Rev kleiner als bekannt (Blob abgelaufen) → neu hochladen statt Dauer-409; Themes-Merge ohne Prüfung des Basis-Themes
- Geprüft: `./gradlew :shared:jvmTest` 53/53 grün (alle Fälle aus sync-testdata.json, Payload bytegleich zu JSON.stringify); einmalig 2000 Zufalls-Merges gegen mergeSync der Web-App: 0 Abweichungen; Kotlin-Blobs entschlüsselt mit decryptStr der Web-App; Ende-zu-Ende mit lokal laufendem sync-worker/worker.js: Web-App-Code lädt hoch, `./gradlew :shared:syncTool` fügt hinzu/erledigt, Web-App-Code liest zurück (Notizen, Emoji, eigene Themes bleiben). iOS-Klibs kompilieren unter Linux (Cross-Compilation); Framework linken nur auf dem Mac
- Neu: .github/workflows/core.yml (Testdaten-Check, JVM-Tests, iOS-Klibs). Doku: native-app.md (Abschnitt 9 „Core status“), development.md, architecture.md, README
- Nicht geprüft: Lauf gegen einen echten Test-Worker auf Cloudflare (workers.dev hier nicht erreichbar), iOS auf Gerät/Simulator. Offen: SKIE (Phase 2), Versionsfeld `v`

**Stand 12.12.2026 (Ideen und Forschung in docs/)**:
- Native App pausiert (docs/native-app.md: Status, Mac fehlt noch, neue offene Fragen). Neu docs/ideas.md: Routinen (in Mono integriert, eigener Tab, werden synchronisiert), Ideen aus der Forschung („Hier mach ich weiter“-Notiz, Timer „im Flow weitermachen“, optional „wann“), Forschungstabelle mit Quellen
- Wichtig für Routinen: syncPayload() schickt nur feste Felder; eine Web-App ohne Routinen würde `routines` auf dem Server löschen. Vorher unbekannte Felder durchreichen und zusammen mit dem Versionsfeld `v` entscheiden. Kein Code geändert

**Stand 10.12.2026 (Firefox-Signatur vorbereitet)**:
- chrome/sign-firefox.mjs: fragt API-Schlüssel + Secret ab (nichts gespeichert, Übergabe nur per Umgebung), signiert per `npx web-ext sign --channel unlisted` beide Erweiterungen, legt deploy/download/Mono-Firefox.xpi und Mono-Firefox-Tab.xpi ab. Argument Mono / Mono-Tab signiert nur eine. Zwischenordner chrome/.signed/ in .gitignore
- Manifeste: Firefox ab 140 (strict_min_version), gecko_android ab 142 → web-ext lint: 0 Fehler; einzige Warnung „service_worker ignoriert“ ist gewollt (Chrome)
- Offen: Nutzer legt Mozilla-Konto + API-Schlüssel an und startet das Skript selbst; danach Firefox-Karte auf der Info-Seite

**Stand 10.12.2026 (Erweiterungen 2.1: auch Firefox)**:
- Eine gemeinsame Grundlage: dieselben Ordner chrome/Mono und chrome/Mono-Tab laufen in Chrome, Edge und Firefox. Jede Änderung gilt sofort für alle; keine Kopien pro Browser. manifest: background mit service_worker + scripts, browser_specific_settings.gecko (IDs mono@ / mono-tab@moritz249.github.io, ab Firefox 128). options.js: in Firefox kein Ein/Aus-Knopf (about:addons darf nicht geöffnet werden, das i erklärt den Weg), „Ändern“ über commands.openShortcutSettings
- Firefox behält nur signierte Erweiterungen; bis zur Signatur (addons.mozilla.org, nicht gelistet, braucht Mozilla-Konto des Nutzers) nur vorübergehend über about:debugging. Info-Seite daher noch ohne Firefox-Karte
- Geprüft: Chrome + Edge wie bei 2.0 (alles grün); Firefox 162 headless (WebDriver BiDi): neuer Tab → Mono, Popup liest denselben Speicher wie der Tab, Pause/neue Aufgabe/↗ wirken im Tab, Restzeit am Symbol 21, Alt+M, Optionen

**Stand 10.12.2026 (Erweiterung auf der Info-Seite)**:
- deploy/info/: fünfte Karte „Chrome & Edge“ (Etikett Erweiterung, ZIP · 26 KB, „Popup mit Timer, Mono im neuen Tab. Entpacken, im Entwicklermodus laden.“, Version 2.0 · 10.12.2026) → ../download/Mono-Chrome.zip; ungerade Kartenzahl: letzte Karte über beide Spalten (.cards > .card:last-child:nth-child(odd)). Anleitungs-Zeile + „Chrome & Edge“ (chrome/SETUP.md), meta description ergänzt. Kein VERSION-Sprung (Info-Seite gehört nicht zur App)
- chrome/build.sh packt Mono/ und Mono-Tab/ nach deploy/download/Mono-Chrome.zip (zip, sonst Windows-tar mit /). Nach jeder Änderung in chrome/ neu bauen und Version/Größe auf der Karte anpassen
- Geprüft: Abschnitt hell/dunkel/390 px (Bilder), alle Download-Links 200, ZIP entpackt geladen → neuer Tab, Alt+M, Restzeit am Symbol, Optionen gegen die Live-Seite

**Stand 10.12.2026 (zwei Erweiterungen, 2.0)** – gilt vor allen älteren Angaben zu chrome/:
- Aufgeteilt, weil sich chrome_url_overrides nicht zur Laufzeit abschalten lässt: chrome/Mono-Tab („Mono – neuer Tab“, nur newtab.html/js, keine Berechtigungen; Ein/Aus = Chromes Schalter auf der Erweiterungsseite → normale Startseite) und chrome/Mono („Mono“: Popup, Alt+M über commands._execute_action, Restzeit am Symbol, options_ui)
- Restzeit: Content-Script timer.js (matches github.io/startpage/*, all_frames, also auch im Popup-iframe) prüft jede Sekunde localStorage 'startpage-v1' und meldet bei Änderung { running, endsAt, mode, color/text aus --step/--step-fg }; background.js speichert in storage.local.timer, Badge = Minuten (aufgerundet), Pause grau #8a8a86, angehalten leer; Wecker (chrome.alarms 'badge') auf den nächsten Minutenwechsel, zählt also ohne offenen Mono-Tab weiter. Berechtigungen neu: storage, alarms (ohne Warnung)
- Optionen (options.html/js, de/en nach Browsersprache): Schalter „Restzeit am Symbol“ (storage.local.badge, Standard an), Tastenkürzel anzeigen + „Ändern“ → chrome://extensions/shortcuts (Edge: edge://), „Mono als neuer Tab“ → „Ein/Aus“ öffnet die Erweiterungsseite; Erklärungen hinter i
- Getestet (Chrome 158 headless, Testkopien auf localhost): Alt+M registriert, neuer Tab über Mono-Tab, Badge 21 bei 20,5 Min. Fokus / 5 grau in der Pause / leer angehalten / Schalter aus-an, Start im Popup ohne offenen Tab → Badge, bleibt nach Schließen, Optionsseite (Bild) speichert. Anleitung chrome/SETUP.md, Technik docs/apps.md

**Stand 10.12.2026 (Knopf für ruhige Ansicht, Version 71)** – gilt vor allen älteren Angaben:
- Ruhige Ansicht nur noch über #zenBtn (vier Ecken, oben rechts links neben Aa, sichtbar wie #sizeBtn nur mit Aufgabe auf der Startseite) oder Taste F. Der Tipp auf eine freie Stelle der Startseite schaltet sie nicht mehr ein (ZEN_SKIP/zenTap entfernt); ausschalten weiter per Tipp neben die Aufgabe. Neuer Text zenTitle, Hilfe angepasst
- Fix: Buchstaben-Kürzel (lostippen → Neue Aufgabe, B, F) greifen nicht in Eingabefeldern (inField) – vorher legte eine Ziffer im Minutenfeld des Timers (#teFocus/#teBreak) sofort eine neue Aufgabe an
- Getestet im Browser (lokaler Server): Minuten tippen + Enter ändert den Timer, Lostippen auf der Startseite geht weiter, Knopf an / Tipp daneben aus, Handy-Ansicht (375 px) beide Knöpfe nebeneinander, keine Konsolenfehler. checks.js 239/239 Desktop, 284/284 Touch (375 px)

**Stand 10.12.2026 (kompaktes Popup, Version 70, Erweiterung 1.2)** – gilt vor allen älteren Angaben:
- Mono mit ?mini (const MINI, html.mini): nur #mini, von miniInit() per JS gebaut – Aufgabe (#mTask, ohne Aufgabe derselbe Satz wie die Startseite, erledigt durchgestrichen), Fortschrittslinie (#mBar), Zeile mit Fokus/Zeit (#mClock), Play/Pause (#mPlay → #tStart) und ✓ (#mDone → finishTask), „Weiter mit …“ (#mNext → #next), Feld „+ Neue Aufgabe“ (#mAdd/#mIn: wie submitAdd ohne „Weitere“, doppelte → infoToast), ↗ (#mOpen). Alles andere per CSS ausgeblendet; #toast wandert in #mini und steht im Fluss darunter. renderMini() spiegelt die versteckte Startseite (aus renderTimer per queueMicrotask nach updateStep, .isStep wird übernommen). Eigene Kürzel miniKey(): lostippen → Feld, Leertaste Timer, Strg+Enter Erledigt. Keine Begrüßung/Tour. Neuer Text miniOpen
- Neu für alle Fenster: storage-Ereignis übernimmt Änderungen aus anderen Tabs/dem Popup (Object.assign(state), render, scheduleEnd) – vorher hat der nächste save() eines anderen offenen Mono-Fensters sie überschrieben
- Erweiterung 1.2: popup.html lädt APP_URL?mini (320 breit), Mono meldet seine Höhe per postMessage ({monoH}), ↗ schickt 'mono-open' → popup.js holt den offenen Mono-Tab nach vorne (chrome.tabs.query über die host_permissions) oder öffnet einen und schließt das Popup. Wirkt erst, wenn Version 70 online ist (vorher zeigt ?mini die ganze App)
- Getestet (Chrome 158 headless, lokaler Server, Testkopie der Erweiterung auf localhost): Play/Erledigt/Neue Aufgabe im Popup kommen im offenen Tab an, Lostippen + Enter, Hinweis mit Rückgängig, Höhe wächst mit, ↗ mit und ohne offenen Tab, keine Fehler. checks.js 239/239 Desktop, 284/284 Touch (390 px). Entwürfe in mockups/popup.html (umgesetzt: C)

**Stand 10.12.2026 (Erweiterung 1.1: Popup)** – gilt vor allen älteren Angaben:
- Klick aufs Symbol: action.default_popup → popup.html mit iframe auf APP_URL (380 × 600, also die schmale Ansicht mit Tab-Leiste), popup.js setzt den Fokus ins iframe. host_permissions https://moritz249.github.io/* ist nötig: ohne bekommt das iframe in der Erweiterungsseite partitionierten, leeren localStorage (getestet, null statt Wert), mit liest es denselben Speicher wie der Tab (getestet in Chrome 158 headless, Bildschirmfoto mit Aufgabe, Timer, Danach). Popup schließt beim Danebenklicken; Timer-Ton nur, wenn Mono in einem Tab offen ist

**Stand 10.12.2026 (Erweiterung für neue Tabs)** – gilt vor allen älteren Angaben:
- chrome/Mono/: Erweiterung (MV3, keine Berechtigungen) für Chrome und Edge. chrome_url_overrides.newtab → newtab.html, die per location.replace auf APP_URL weiterleitet (gleiche Adresse = gleicher localStorage wie im normalen Tab; eingebaute Kopie oder iframe hätten eigene Daten). Hintergrund vorab #fafaf9 / dunkel #0a0a0a gegen Weiß-Blitz. Icons 16/32/48/128 aus icons/icon-512.png. Anleitung chrome/EINRICHTEN.md (entpackt laden, Entwicklermodus)
- Getestet headless: Edge 158 (--load-extension) und Chrome 158 (Extensions.loadUnpacked über --remote-debugging-pipe, weil Chrome --load-extension ignoriert): neuer Tab landet auf moritz249.github.io/startpage/. Nicht geprüft: ob die Tastatur nach dem Öffnen in der Seite oder in der Adressleiste landet. Nicht im Chrome Web Store, nicht auf der Info-Seite

**Stand 10.12.2026 (eigene Seiten, Version 69)** – gilt vor allen älteren Angaben:
- Unter den Seiten-Chips ein Feld „Seite, z. B. spiegel.de“ + „Hinzufügen“ (#siteAdd/#siteInput, Stil wie .syncJoin, normale Schrift). siteHost() macht daraus den reinen Namen (ohne https://, www., Pfad, Port; Umlaute als Punycode), Ungültiges → aria-invalid + Meldung siteBad. Höchstens 30 (SITE_MAX). Gespeichert in state.blockCustom, nicht per Sync
- Eigene Seiten erscheinen als hervorgehobene Chips mit × (button.own); Antippen entfernt sie, mit Rückgängig (toastWith)
- blockList() hängt die eigenen Namen an die Kürzel an (blockSites(endsAt, "yt,…,spiegel.de")). Feld und eigene Seiten nur, wenn die App siteApi() ≥ 2 meldet; Android 1.4 bekommt weiter nur Kürzel
- Android 1.5 (versionCode 6): siteApi() = 2; BlockVpn.domains nimmt Einträge mit Punkt als Namen, wenn valid() (gleiche Regel wie siteHost). merge: leer = alle Kürzel ausgeschrieben, damit eigene Namen dazukommen können
- Windows: Shim siteApi: () => 2, lässt . und - durch. Helfer Version "4" (wieder eine UAC-Abfrage): Helper.Valid (Regex mit \z, keine reinen Zahlen), höchstens 100 eigene Namen, immer nur „0.0.0.0 name“ (+ www./m. bei zweiteiligen Namen). Geprüft, dass sich keine fremde Zeile einschmuggeln lässt
- Getestet: siteHost mit Sonderfällen, Hinzufügen/Entfernen/Rückgängig, Aufrufe mit und ohne siteApi, checks.js 284/284 Touch und 239/239 Desktop (mit eigenen Seiten), Android domains/merge (JVM), Windows Valid und hosts-Abschnitt an einer Kopie. Nicht auf echten Geräten
- Info-Seite: Android Version 1.5, ZIP 274 KB

**Stand 10.12.2026 (Seiten auswählen, Version 68)** – gilt vor allen älteren Angaben:
- Bei „Ablenkende Seiten“ steht unter den drei Knöpfen eine Auswahl der Seiten (#siteChips, Chips mit aria-pressed, hervorgehoben = gesperrt; nur in Apps mit MonoAndroid.blockSites). Gemerkt wird, was aus ist: state.blockOff (Kürzel), neue Seiten sind von selbst an; nicht per Sync. Liste SITES in index.html: yt twitch kick netflix prime disney insta fb threads tiktok x reddit snap pin 9gag – gleiche Kürzel in android/…/BlockVpn.java (GROUPS) und windows/MonoLock.cs (Groups), dort je Kürzel die Namen
- startTimer ruft MonoAndroid.blockSites(endsAt, "yt,x,…") auf; ist nichts ausgewählt, wird gar nicht gesperrt. Ältere Apps ohne blockSites: wie bisher block(endsAt), alle Seiten, keine Auswahl sichtbar
- Läuft schon eine Seiten-Sperre, kommen neue Seiten nur dazu (nie weniger, wie beim Ende). Leer = alle
- Android 1.4 (versionCode 5): blockSites(endsAt, kürzel), block(endsAt) = alle. prefs „blockSites“; BlockVpn.active wird bei apply() neu gesetzt (neue Auswahl gilt sofort)
- Windows: Shim schickt „block:Ende:kürzel“, Mono schreibt C:\ProgramData\MonoLock\sites.txt (RequestSites). Helfer Version "3" (einmal neue UAC-Abfrage) liest sites.txt und schreibt den hosts-Abschnitt neu, wenn sich die Auswahl ändert. Er nimmt nur Namen aus Groups – sites.txt kann nur auswählen, nichts eintragen
- Getestet: Seite (Chips, Aufrufe, alte App ohne blockSites, nichts ausgewählt; checks.js 284/284 Touch, 239/239 Desktop), Android domains/merge auf der JVM, Windows-hosts-Abschnitt an einer Kopie (Auswahl, erweitern, alle, aus). Nicht auf echten Geräten

**Stand 09.12.2026 (Sperre im Fokus, Version 67)** – gilt vor allen älteren Angaben:
- Optionen → Timer: eigener Abschnitt „Sperre im Fokus“ (#lockSec, nur in den Apps, i-Text lockTip) mit drei Knöpfen (#lockModes, .seg, role=radiogroup): Aus · Ablenkende Seiten · Ganzes Gerät. Statt der Schalter #blockOn/#lockOn. Zustand weiter in state.siteBlock (jeder Fokus) und state.lockArm (nur der nächste Fokus, danach springt die Auswahl auf Seiten oder Aus zurück); lockMode()/renderLockModes(). Ältere Apps ohne MonoAndroid.block zeigen nur Aus · Ganzes Gerät. #ownerRow steht im selben Abschnitt
- Rückmeldung der Apps: window.monoBlockOk(ende) → Meldung „Ablenkende Seiten gesperrt bis HH:MM“, window.monoBlockFailed() → „Seiten-Sperre läuft nicht – ohne Erlaubnis geht es nicht …“ (infoToast, Texte blockOk/blockFail)
- Ziehen auf Touch beginnt nach 160 ms Halten (vorher 250 ms)
- Windows-Fehler behoben: Ist das eigene Konto kein Admin (UAC fragt nach einem anderen Admin-Konto), lief der Helfer unter dem Admin-Konto und fand block.txt/lock.txt in dessen %LOCALAPPDATA% nicht – es wurde nie gesperrt, auch der Internet-Block der Gerätesperre nicht. Neu: dauerhafter Helfer (Helper, Version "2"). Einmalige Einrichtung MonoLock.exe --setup (UAC): kopiert den Ordner nach C:\Program Files\MonoLock, legt C:\ProgramData\MonoLock an (Benutzer dürfen schreiben), Aufgabe „MonoLockHelper“ per XML (beim Hochfahren, SYSTEM, ohne Zeitlimit, auch auf Akku, Neustart bei Absturz), löscht alte Aufgaben MonoBlock/MonoLockNet. --helper läuft dauerhaft als SYSTEM: liest alle 2 s ProgramData\MonoLock\block.txt (hosts-Abschnitt) und net.txt (Firewall-Regel + HideFastUserSwitching), Enden als Unix-Zeit in ms, mehr als 3 Std. voraus gilt nicht; schreibt helper.txt („Version Zeit 0/1“). Mono prüft das Lebenszeichen (Helper.Alive) und richtet nur ein, wenn es fehlt oder die Version nicht passt – bei Änderungen am Helfer Helper.Version hochzählen. Gerätesperre: EnterLock schreibt net.txt (auch nach Neustart), LockState.Release löscht sie. Entfernen: windows/EINRICHTEN.md
- Android 1.3 (versionCode 4): meldet nach dem Start der Seiten-Sperre monoBlockOk/monoBlockFailed (auch wenn die VPN-Erlaubnis abgelehnt wird)

**Stand 08.12.2026 (Seiten sperren, Version 66)** – gilt vor allen älteren Angaben:
- Neuer, milderer Modus in den Apps: Optionen → Timer → „Ablenkende Seiten sperren im Fokus“ (#blockRow/#blockOn, state.siteBlock, i-Text; nur sichtbar, wenn die App MonoAndroid.block kennt). Gilt dauerhaft für jede Fokuszeit, nicht nur einen Durchgang, keine Abfrage. startTimer() ruft in der Fokusphase MonoAndroid.block(endsAt) auf (nicht, wenn gleichzeitig ganz gesperrt wird). Die App sperrt bis endsAt: verlängern geht, verkürzen nicht – Anhalten, Zurücksetzen oder Überspringen heben die Sperre nicht auf. Wird wie die Sperre nicht per Sync übertragen
- Gesperrt: YouTube, Twitch, Kick, Netflix, Prime Video, Disney+, Instagram, Facebook, Threads, TikTok, X/Twitter, Reddit, Snapchat, Pinterest, 9GAG. Liste doppelt gepflegt: android/…/BlockVpn.java (SITES_LIST, gilt samt Unterseiten) und windows/MonoLock.cs (BlockSites.Sites, je Seite auch www. und m.). Lerninhalte von Ablenkung unterscheiden geht so nicht (HTTPS verrät nur den Namen der Seite, nicht das Video) – dafür bräuchte es später eine Browser-Erweiterung
- Android (Version 1.2, versionCode 3): BlockVpn hat zwei Arten. ALL wie bisher (verschluckt alles, Sperre). SITES: nur DNS läuft durchs VPN (DNS-Server 10.111.0.2, nur diese Route, Mono selbst ausgenommen); gesperrte Namen bekommen NXDOMAIN, der Rest geht an den DNS-Server des eigentlichen Netzes (Notlösung 1.1.1.1/8.8.8.8). Beim ersten Mal fragt Android nach der VPN-Erlaubnis (VpnService.prepare). Ende per Wecker (EndReceiver, Aktion BLOCK_END, still). prefs „block“ = Ende. release() = unlockPolicies() + BlockVpn.refresh(). Grenzen: privates DNS mit festem Anbieter oder eigenes DoH im Browser umgehen es; offene Verbindungen laufen weiter, bis sie neu aufgebaut werden
- Windows: MonoLock.exe --block (erhöhter Helfer) schreibt einen eigenen Abschnitt „# MonoLock Anfang … # MonoLock Ende“ in die hosts-Datei (0.0.0.0), ipconfig /flushdns, prüft alle 10 s, entfernt ihn am Ende. Ende steht in %LOCALAPPDATA%/MonoLock\block.txt (Unix-Zeit in ms). Erstes Mal eine UAC-Abfrage; der Helfer legt die Aufgabe MonoBlock an (bei Anmeldung, höchste Rechte), danach startet Mono ihn per schtasks /run ohne Abfrage. Nach Neustart räumt die Aufgabe auf oder sperrt weiter; Sicherung 3 Std.
- Nicht auf echten Geräten getestet (VPN-Erlaubnis und UAC muss man selbst bestätigen): getestet sind DNS-Auswertung und Antwortpakete (JVM), hosts-Abschnitt setzen/entfernen an einer Kopie, Schalter und Aufrufe auf der Seite

**Stand 08.12.2026 (Version 65)**: Aufgabe sprang bei großer Größe jede Sekunde zwischen groß und klein (fitTask entfernte --fit, maß neu und setzte es wieder; mit „Bewegung reduzieren“ lieferte getComputedStyle dabei den alten Wert). fitTask rechnet jetzt mit der Grundgröße aus dem CSS (clamp(58px, 10vw, 144px) × taskScale) und ändert --fit nur, wenn sich der Wert ändert

**Stand 08.12.2026 (Feedback-Runde 4, Version 64)** – gilt vor allen älteren Angaben:
- Startbildschirm ohne den Satz „Ohne Konto, funktioniert offline“
- Notiz steht direkt unter der Aufgabe (vor Pause und Knöpfen). iPhone & Co. (Touch und schmal, noteSheet()): die Notiz unter der Aufgabe ist nur Anzeige (readOnly); Antippen bzw. „+ Notiz“ öffnet das Fenster #noteOv mit #noteE direkt über der Tastatur (dieselbe kbWait/visualViewport-Technik wie Neue Aufgabe), × schließt, Tastatur zu schließt auch. Listen mit „- “ werden in beiden Feldern weitergeführt (noteKey)
- Aufgabe darf größer werden: Regler bis 250 % (TS_MAX), Knöpfe und Timer bleiben bei 60–160 %
- Board: Hinweis zum Ziehen als Karte oben beim ersten Board mit Aufgaben (#boardTip, Touch: gedrückt halten), verschwindet mit „Verstanden“ oder nach dem ersten erfolgreichen Ziehen. Aufgaben mit Notiz haben ein kleines Notiz-Symbol (button.noteI); Antippen klappt die Notiz unter der Zeile auf (.noteBox, openNotes)
- Optionen öffnen auf der zuletzt offenen Unterseite (setPage). Wischen von links nach rechts geht eine Ebene zurück (Seite folgt dem Finger, ab einem Drittel oder schnellem Wischen)
- Sync erklärt: Untertitel in der Übersicht („Aufgaben auf all deinen Geräten“ / „Einmalig kopieren per QR-Code oder Link“), Zeile unter „Einschalten“ und in „Auf anderem Gerät weitermachen“ ein Knopf „Lieber dauerhaft: Sync einschalten“ (#moveToSync), wenn Sync aus ist
- Themes: Glut und Atelier entfernt (gespeicherte Wahl → Papier). Standard hat jetzt Blau als Akzent (#6d93ff dunkel, #2457e6 hell), NO_ACCENT gibt es nicht mehr. Theme-Auswahl ohne abgeschnittene Ränder (.themes padding 5 px, Vorschau overflow hidden)
- Jedes Theme lässt sich einzeln anpassen: Hell/Dunkel/Automatisch, Akzentfarbe, Wallpaper, Schrift gelten je Kachel (state.looks { kachel: { mode, wallpaper, font } }, lookOf/setLook; was fehlt, kommt aus state.lookBase = frühere gemeinsame Wahl). state.mode/state.wallpaper/state.font gibt es nicht mehr (einmalige Umstellung)
- Eigene Themes: „Als eigenes Theme speichern“ (#ownSave) legt { id 'c…', name, base, variant, look, accents, at } in state.custom an; erscheint als Kachel in den Optionen, umbenennen (#ownName), löschen mit Rückgängig (#ownDel, state.customDel). Schalter „Eigene Themes synchronisieren“ (state.syncThemes, nur mit SYNC_URL): Sync überträgt themes/themesDel, mergeThemes nimmt je id die jüngere Fassung
- Apple HIG: auf Touch hat jede Tippfläche mind. 44 pt (unsichtbar vergrößert über ::before/::after, Segmente, Regler und Knöpfe min-height 44 px). Schrift auf Akzentfarben: Schwarz oder Weiß, je nachdem, was mehr Kontrast hat (readableOn); zwei Vorschlagsfarben leicht abgedunkelt
- Tests: tests/checks.js zusätzlich TC21 (Tippflächen ≥ 44 pt auf Touch), TC22 (je Theme hell und dunkel: alle Akzentfarben lesbar, alle Wallpaper und Schriften greifen), TC23 (eigenes Theme speichern, umbenennen, löschen, Sync-Abgleich), TC24 (Ablauf: anlegen → Notiz → Board-Notiz → verschieben → abhaken), TC25 (Optionen merken Seite); läuft auch im Hintergrund-Tab. 284/284 iPhone-Breite (Touch), 239/239 Desktop
- Offen: Nutzertest mit 2–3 Personen ohne Erklärung; echte iPhone-Tastatur prüfen (Notiz-Fenster). Name der App (Mono passt nicht; One Thing, Unitask, Nowly sind vergeben). Backlog: iOS-Widget (bräuchte eine native App)

**Stand 10.12.2026 (Demo auf der Info-Seite)** – betrifft nicht die App selbst (sw.js unverändert):
- Im Fensterrahmen unter dem Hero steht statt og.png eine bedienbare Demo (#demo, eigenes Skript am Ende von deploy/info/index.html, Etikett „Demo“ in der Titelleiste). Aussehen wie das Theme Standard dunkel, unabhängig von hell/dunkel der Seite. Timer (25/5 Min., Start/Anhalten, Überspringen, Zurücksetzen, Fortschrittslinie), Aufgabe anklicken = bearbeiten (Enter/Esc), Erledigt (nächste rückt nach), Neue Aufgabe (landet in „Als Nächstes“), „Danach“ und Board mit Jetzt (max. 3) · Als Nächstes · Irgendwann: abhaken, Text bearbeiten, ziehen (Maus ab 5 px, Touch nach 180 ms Halten)
- Nichts wird gespeichert, beim Neuladen wieder die Beispielaufgaben. Die echte App wird nicht eingebettet, weil sie auf derselben Adresse denselben localStorage nutzt und die Demo sonst echte Aufgaben der Besucher ändern würde
- Getestet im Browser: Desktop und 375 px (Board untereinander, scrollt), Bearbeiten, Ziehen, Grenze von 3, keine Konsolenfehler. Touch-Ziehen nicht auf echtem Gerät

**Stand 09.12.2026 (Info-Seite im Stil Papier)** – betrifft nicht die App selbst (sw.js unverändert), gilt vor den Angaben zur Gestaltung der Info-Seite weiter unten:
- deploy/info/index.html jetzt nach Entwurf C „Papier“ statt B „Raster“: Papierkörnung (body::before, aus der Schriftfarbe getönt), Überschriften in Instrument Serif mit gedämpft kursivem zweiten Teil, Text Space Grotesk, Etiketten Space Mono. Abschnitte I Idee · II Download · III Sperre · IV Daten. App-Bild im Fensterrahmen, Downloads als Karteikarten (ganze Karte ist der Link), Anleitungen Android/Windows als Zeile darunter
- Ränder, Ecken, Schatten wie das Theme Papier der App (1,5 px, 4 px, 6px 6px 0; Knöpfe 6 px). Hell #1b1a17 auf #f4f1ea, dunkel #f4f1ea auf #12110f, folgt dem Gerät; Etikett „Fokus-Sperre“ salbeigrün. Kontrast gedämpfter Text hell ≥ 4,99 : 1, dunkel ≥ 6,45 : 1
- Verfeinertes B (Überschriften in allen Abschnitten, gleichmäßige Umbrüche) liegt nur lokal als mockups/b-raster-final.html

**Stand 08.12.2026 (Info-Seite, README, GitHub)** – betrifft nicht die App selbst (sw.js unverändert):
- Info-Seite deploy/info/index.html, online unter moritz249.github.io/startpage/info/: ein One-Pager im Stil des Themes Raster (12er-Raster, alles linksbündig, riesiges „mono“, nummerierte Abschnitte 01 Idee · 02 Download · 03 Sperre · 04 Daten, Balken am linken Rand). Farbe Mono-Blau wie der Startbildschirm (hell #2457e6 auf #f3f2ee, dunkel #6d93ff auf #0e1014, folgt dem Gerät), Kontrast ≥ 4,5 : 1. Nur Space Grotesk, Space Mono für Etiketten. Gestaltung nach „The Fundamentals of Graphic Design“: wenig Text, Haarlinien statt Kästen, keine Dekoration
- Downloads in deploy/download/: Mono.apk und Mono-Windows.zip (gezippter Ordner windows/build/Mono/). Nach jedem neuen Build dorthin kopieren, sonst bietet die Seite die alte Version an. Dazu auf der Info-Seite an den Download-Karten Größe, Version (Android, versionName) und Stand (Datum) anpassen
- README.md im Hauptordner: Überblick, Download-Tabelle, Aufbau, Entwickeln, Bauen
- GitHub-Repo: Beschreibung, Website (Info-Seite) und Themen todo, pomodoro, focus, pwa, productivity gesetzt
- Entwürfe der Info-Seite (A App, B Raster, C Papier, D Nacht) und Farbvergleich (mockups/farben.html) liegen nur lokal in mockups/, nicht im Repo. Gewählt: B mit Mono-Blau
- Offen: Link aus der App zur Info-Seite (nicht eingebaut, wäre eine neue Funktion)

**Stand 08.12.2026 (Sync-Timer, Version 63)** – gilt vor allen älteren Angaben:
- Der Sync überträgt jetzt auch den Timer (mode, running, endsAt, left, task, at) und die Dauern (focusMin, breakMin). Jede Änderung am Timer setzt timer.at (Start, Anhalten, Zurücksetzen, Phasenende, Dauer); beim Zusammenführen gewinnt die jüngere Änderung. runFrom bleibt auf dem Gerät: nur das startende Gerät zählt Fokuszeit; vor dem Übernehmen eines anderen Laufs wird die eigene Zeit gutgeschrieben
- Sync fragt alle 20 s nach (vorher 60 s), solange die App offen ist; Jetzt fasst beim Sync MAX_NOW (vorher fest 2)
- Die Sperre wird nicht übertragen: gesperrt wird nur das Gerät, auf dem man sie bestätigt

**Stand 08.12.2026 (Windows-App mit Fokus-Sperre, Version 62)** – gilt vor allen älteren Angaben:
- Ordner windows/: MonoLock.exe (C# 5, .NET Framework 4.8, WinForms + WebView2, gebaut mit dem eingebauten csc: `bash windows/build.sh` → windows/build/Mono/). Gibt der Seite dieselbe Schnittstelle window.MonoAndroid (Shim per Skript, lock per postMessage, lockedUntil aus __monoUntil, pc: true, isOwner false). Anleitung: windows/EINRICHTEN.md
- Sperre am PC: Vollbild, immer vorne (holt sich den Fokus zurück), weitere Bildschirme schwarz, Tastatur-Haken (Win, Alt+Tab/Esc/F4/Leertaste, Strg+Esc), HKCU-Richtlinien (DisableTaskMgr, DisableChangePassword, NoLogoff, NoClose), Autostart per Run-Schlüssel, Restzeit per Stoppuhr in %LOCALAPPDATA%MonoLocklock.txt. Erhöhter Helfer (MonoLock.exe --net, eine UAC-Abfrage): Firewall-Regel „MonoLock Fokus“, HideFastUserSwitching, Aufgabe MonoLockNet bei Anmeldung; gibt frei, sobald lock.txt weg ist (spätestens nach 3 Std.)
- Texte in Mono jetzt „Gerät sperren …“ statt „Handy sperren …“ (gilt für Handy und PC)

**Stand 08.12.2026 (Android-App mit Fokus-Sperre, Version 61)** – gilt vor allen älteren Angaben:
- Ordner android/: kleine Android-App (Java, ohne Gradle; bauen mit `bash android/build.sh` → android/build/Mono.apk), zeigt die Live-Seite in einer WebView und gibt ihr window.MonoAndroid (lock(endsAt), lockedUntil(), bar(farbe)). Einrichtung als Geräteinhaber per adb: android/EINRICHTEN.md
- Nur in der App: Optionen → Timer → „Handy sperren beim nächsten Fokus“ (#lockRow/#lockOn, state.lockArm, i-Text). Play fragt dann nach (#lockAsk, „Sperren“/„Abbrechen“); nach „Sperren“ startTimer(true) → MonoAndroid.lock, der Schalter geht aus (ein Durchgang). Ist die Sperre angekündigt, startet der Timer nicht von selbst (lockArmed())
- Während der Sperre (body.locked, aus lockedUntil()): schwarze gedimmte Ansicht #lockV mit Aufgabe, Balken, Minuten und „+ Neue Aufgabe“; open() lässt nur addOv zu, Play ist gesperrt. Das Ende bestimmt allein die App (Wecker, klingelt auf Wecker-Lautstärke, vibriert), die Seite kann nicht verkürzen
- App-Seite der Sperre: Lock Task als Geräteinhaber (nur Sperrbildschirm mit Notruf bleibt), Mono bis zum Ende fester Startbildschirm, kein abgesicherter Modus, festes VPN, das allen Verkehr verschluckt (echter Flugmodus ist für Apps nicht möglich), Display gedimmt. APK direkt installierbar (kein testOnly); Geräteinhaber entfernen in Optionen → Timer (#ownerRow, MonoAndroid.isOwner/releaseOwner, nur wenn nicht gesperrt)

**Stand 08.12.2026 (Feedback-Runde 3, Version 59)** – gilt vor allen älteren Angaben weiter unten:
- Startbildschirm: „Mono“ und „Los geht’s“ stehen senkrecht mittig. Danach ein zweiter Schritt „Wähle dein Aussehen“ (#wStep2 mit #wThemes und #wModes, Vorschau sofort), „Weiter“ (#welcomeGo2) startet die Tour. Atelier-Fensterfarben gelten dort nicht
- Tour robust: der Schritt ergibt sich aus dem Zustand (tourStep: Aufgabe da → Timer, ohne Timer oder ohne Aufgabe → Board), die Blase wird nur bei neuem Schritt neu gebaut, ist unter Fenstern, beim Bearbeiten und Ziehen versteckt und wird nach jedem Rendern/Schließen neu ausgerichtet (tourCheck). Doppeltippen ist abgefangen (450 ms). Steht die Blase unten, zeigt sich der Rückgängig-Hinweis oben (body.tourLow)
- iPhone, Neue Aufgabe: das Eingabefeld wird beim Fokussieren unsichtbar oben geparkt (kbWait), damit iOS nichts verschiebt, und sitzt dann über der Tastatur (visualViewport); nichts sonst bewegt sich. Ohne Tastatur nach 800 ms unten
- Board „+“: das Board bleibt offen, die neue Zeile wird angezeigt und blinkt kurz (flashRow)
- Schmal (iPhone): Tab-Leiste unten mit drei Ansichten Start · Board · Optionen (#tabbar, #tabStart/#tabBoard/#tabOpt), immer gleich; Board und Optionen sind ganzseitige Ansichten darüber. Nochmal auf den aktiven Tab tippen: Board nach oben, Optionen zur Übersicht. Zahnrad, Hilfe und Board-Knopf der Startseite sind dort ausgeblendet. „Erledigt“ steht direkt unter der Aufgabe
- Ruhige Ansicht: kein Knopf mehr; Tipp neben die Aufgabe schaltet sie an, nochmal tippen aus (auch Taste F). Im Fokus schaltet sie sich weiterhin von selbst an
- Aufgabengröße direkt auf der Startseite: „Aa“ oben rechts (#sizeBtn) öffnet Regler mit Kleiner/Größer (#sizePop, 60–160 %)
- Board aufgeräumt: keine i-Knöpfe und Untertitel je Abschnitt, kein FOKUS-Etikett; Abschnitte mit mehr Abstand und eigenen Flächen
- Hilfe „So geht’s“: kurze Zeilen mit Symbol (Erledigt, Neue Aufgabe, Timer, farbiger Knopf, Board, ruhige Ansicht, Größe, Bearbeiten), Tastenkürzel am Desktop eingeklappt. In den Optionen ganz oben
- Papier: keine Linien mehr in der Titelleiste
- Tests: tests/checks.js prüft zusätzlich TC20 (Kontrast der Tabs und von Aa in allen Themes hell und dunkel); 276/276 schmal, 224/224 breit
- Später / Backlog: Name der App, Widget

**Stand 07.12.2026 (Feedback-Runde iPhone, Version 49; Feedback-Runde 2, Version 58)** – ersetzt ältere Angaben weiter unten, wo sie sich widersprechen:
- Jetzt fasst bis zu 3 Aufgaben (MAX_NOW = 3) in fester Rangfolge, im Board als 1 · 2 · 3 vor der Zeile (.rank, die 1 in der Farbe des nächsten Schritts). Nach „Erledigt“ 5 Sekunden Innehalten mit Knopf „Überspringen“ (#pauseSkip, auch Strg+Enter); danach rückt die nächste aus Jetzt automatisch in den Fokus (doneText gibt es nur noch während der Pause). Ist Jetzt danach leer: „Weiter mit …“ holt die oberste aus Als Nächstes. Der Timer startet für die nachgerückte Aufgabe nicht von selbst (Play ist dann der nächste Schritt)
- Verschieben in jede Richtung: auch in ein volles Jetzt; dann rutscht dessen letzte Aufgabe an den Anfang von Als Nächstes (Hinweis unten). Menü ⋯ hat zusätzlich „Nach oben“ / „Nach unten“. Als Nächstes ist das Sammelbecken für alles Offene (i-Text angepasst)
- Board-Abschnitte klarer getrennt (eigene Flächen; Jetzt getönt mit Rand, Irgendwann nur umrandet). Board-Kopf nach iOS-Art: Titel links, rechts + und ×; auf Touch steht die Hilfe als i neben dem Titel (#boardInfo), die Fußzeile mit ⌨ gibt es nur mit Tastatur. „Erledigt n ›“ ist eine Zeile am Ende der Liste (#histBtn), „Als Nächstes leeren“ steht im Kopf des Abschnitts
- iPhone (Breite ≤ 600 px, barMQ): die Knöpfe unter der Aufgabe sind eine schlanke Symbolleiste unten (#actionsHome fixiert, vier Felder mit Symbol und kleiner Beschriftung: Erledigt bzw. Weiter · Neue Aufgabe · Board · Hilfe; #helpBtn wird per JS hineingehängt). Der nächste Schritt ist das gefüllte Feld. Kiosk behält Emojis, „Formen“ die Formen. „Danach“ steht mittig über der Leiste. Das Zahnrad bleibt oben rechts
- Neue Aufgabe auf dem iPhone: Fenster unten direkt über der Tastatur (Höhe/Lage aus visualViewport → --vvH/--vvTop)
- Startbildschirm (#welcome) als ganzseitige kleine Landingpage: „mono“, ein Satz, vier kurze Punkte (welcomePts), zentrierter „Los geht’s“. Tour-Texte ohne Gedankenstriche, auf Touch ohne Tastatur-Hinweise (tour1m/tour2m/tour3m), Timer-Text nennt die eingestellten Minuten. Nach der Tour leuchten einmalig erst das Zahnrad, dann die Hilfe kurz auf (glowHints, state.glowed)
- Einstellungen → App → „Alles zurücksetzen“: zweimal tippen („Wirklich?“), löscht Daten und trennt Sync auf diesem Gerät, lädt neu; danach 10 Sekunden „Rückgängig“ (alter Stand liegt solange in sessionStorage 'mono-reset')
- „Auf anderem Gerät weitermachen“ ist ein eigener Abschnitt (richtiger Abstand zu „App“); Text „Aufgaben auf ein anderes Gerät kopieren · Einmalig per QR-Code oder Link“, i-Text als Schritt-für-Schritt mit Hinweis, dass die Aufgaben dort die Liste ersetzen und Sync die dauerhafte Lösung ist
- Themes: jedes Theme hat eine helle und eine dunkle Fassung. Eine Wahl „Hell / Dunkel / Automatisch“ (state.mode, Automatisch folgt dem Gerät, Standard für neue Nutzer) gilt für alle; Bauhaus hat zusätzlich den Stil (state.variants.bauhaus). TILES ordnet je Kachel { light, dark } zu; neue Themes: kioskDunkel, atelierHell, glutHell, taktikHell, anksDunkel (anksbanks hat jetzt style 'anks'), standardHell, nordHell, rasterDunkel, quadratDunkel, stijlDunkel. Theme-CSS arbeitet mit Variablen je Fassung (--k…, --g…, --tk…, --a…, --sk/--sr). Bestehende Nutzer behalten ihr Aussehen (Modus wird einmalig aus dem bisherigen Theme abgeleitet)
- Tests: tests/checks.js prüft jetzt alle 26 Fassungen, „jedes Theme hell und dunkel“, Jetzt max. 3 mit Nachrücken und die überspringbare Pause (Desktop und iPhone-Breite: 222/222 ok)
- Display bleibt an, solange der Timer läuft (Screen Wake Lock: syncWake() aus renderTimer, beim Zurückkehren in die App neu gesetzt; iPhone ab iOS 18.4 auch als Home-Bildschirm-App). Schalter Einstellungen → Timer „Display anlassen, solange der Timer läuft“ (state.awake, Standard an; ausgeblendet, wo der Browser es nicht kann), Hinweis im i-Text des Timers. Test TC18 (Version 52)
- Ruhige Ansicht: läuft der Fokus-Timer und kommt 4 s lang keine Eingabe (ZEN_MS), bekommt body die Klasse zen – Zahnrad, Hilfe, Timer, Knöpfe/Symbolleiste, Danach, Label und Notiz blenden aus (opacity 0, nicht klickbar), nur Aufgabe und Fortschrittslinie bleiben. Maus bewegen, Tippen, Taste oder Scrollen holt alles zurück; der Tipp zum Aufwecken löst selbst nichts aus (zenSwallow). Nicht während Fenster, Bearbeiten, Menü, Dauer-Feld oder Notiz offen sind. Kein Schalter; erwähnt im i-Text des Timers. Test TC19 (Version 53)
- Ruhige Ansicht, Feinschliff (Version 54): Display wird dabei leicht abgedunkelt (body::after, Schwarz 25 %), Ausblenden 1,6 s, Wiedereinblenden 0,9 s (Klasse zenBack), Mauszittern unter 12 px weckt nicht. Knopf mit vier Ecken im Timer (#tZen, nur in der Fokusphase) bzw. Taste F schaltet sofort in die ruhige Ansicht und startet den Fokus, falls er nicht läuft
- Fenster erscheinen einheitlich (Version 55): am Desktop sanft einblenden (panelIn), auf dem Handy gleiten alle Fenster von unten herein (sheetUp), Hintergrund blendet ein (scrimIn); Startbildschirm ohne. Bei Neue Aufgabe gleicht translateY(--vvTop) auf #stage, #upNext, #settingsBtn das Hochschieben durch die iOS-Tastatur aus, damit die Aufgabe dahinter stehen bleibt wie beim Board
- Knöpfe neu verteilt (Version 56): oben rechts #zenBtn = ruhige Ansicht an/aus (nur in der Fokusphase sichtbar; vier Ecken nach außen = einschalten, startet den Fokus falls nötig; nach innen = für diese Fokuszeit ausschalten, zenOff, wird mit dem Ende der Fokuszeit zurückgesetzt; Taste F). Einstellungen unten rechts, Hilfe links daneben, Danach rückt nach links (right 120px). Handy: Einstellungen als fünftes Feld der Symbolleiste; kurze Beschriftungen Neu / Optionen (newShort, setShort). Der Knopf im Timer (#tZen) entfällt
- Einstellungen wie beim iPhone (Version 57): Übersicht (.sPage data-page=main) mit Symbolzeilen (.nrow: farbiges Symbol, Text, Wert rechts, Pfeil) in drei Gruppen – Aussehen (Wert: Theme) · Anordnung & Größe · Timer (Wert: Fokus · Pause Min. bzw. Aus) | Sync (Wert An/Aus, nur mit SYNC_URL) · Auf anderem Gerät weitermachen | Allgemein · Anleitung & Kürzel (öffnet die Hilfe). Unterseiten gleiten seitlich herein (setGo, pgIn/pgBack), oben ‹ zurück (#setBack) und Seitentitel (#setTitle); Aussehen in Gruppen Theme / Hell oder dunkel (+Stil) / Akzentfarbe / Wallpaper / Schriftart; Anordnung & Größe: Raster, Formen | Größe Aufgabe/Knöpfe/Timer; Allgemein: Sprache | Version, Update | App teilen | Alles zurücksetzen. Fenster hat feste Höhe, damit es beim Wechsel nicht springt. Beim Öffnen immer die Übersicht
- Offen (Backlog „Einstellungen überarbeiten“): erledigt mit Version 57
- Feedback-Runde 2 (Version 58, 07.12.2026):
  - Startbildschirm: blaue Wellen unten (drei SVG-Flächen .wWaves, sanft bewegt, Blau --wb #2563eb, hintere Wellen per color-mix mit --bg, passt hell und dunkel), „mono“ deutlich größer, darunter nur „Eine Aufgabe nach der anderen.“ und eine kurze Zeile (welcomeSub, ersetzt welcomePts), „Los geht’s“ blau
  - Tour neu: 1/3 Neue Aufgabe (Knopf „Aufgabe anlegen“ öffnet das Fenster; sobald eine Aufgabe da ist, geht es weiter) → 2/3 Timer „Deine Aufgabe läuft …“ (Blase über dem Timer, ohne Timer übersprungen) → 3/3 Board (Knopf „Board ansehen“ öffnet es und beendet die Tour)
  - Ruhige Ansicht kommt erst nach 30 s ohne Eingabe (ZEN_MS 30000) und nie während der Tour; sofort über den Knopf oben rechts bzw. Taste F (Entscheidung „beides kombiniert“, Wert leicht änderbar)
  - Aufgabe größer (clamp(58px, 10vw, 144px)). Fingerzoom: zwei Finger auf der Startseite ändern state.taskScale (60–160 %, wie der Regler), am Desktop Trackpad-Pinch bzw. Strg + Mausrad; Seiten-Zoom über #stage unterbunden, Hinweis „Größe der Aufgabe: n %“
  - Info-Symbol (.info) überall kräftiger (Rand und Schrift aus --fg), im Fenstertitel 22 px
  - Board-Ziehen flüssiger: Ghost per transform (translate3d), Rechnen höchstens einmal pro Bild (requestAnimationFrame), Einfügelinie und Rahmen werden nur bei echtem Zielwechsel umgehängt, Linie ohne Layout-Verschiebung, Auto-Scroll weicher; Touch-Halten 250 ms
  - Hilfe: auf dem iPhone nicht mehr in der Symbolleiste (vier Felder: Erledigt · Neu · Board · Optionen), sondern schwebend unten rechts über der Leiste; Danach rückt dafür von beiden Seiten 60 px ein. In den Einstellungen heißt die Zeile auf Touch „Hilfe“ (manualTouch). helpHtml ist jetzt eine Funktion (touch, Fokus-, Pausenminuten): ohne Gedankenstriche, eigener Text für Touch ohne Tastenkürzel, Timer/Erledigt/farbiger Knopf/ruhige Ansicht verständlich erklärt
- Offen: Name „Mono“ überdenken (Vorschläge im Chat)

**Startseite**
- Bereich "Jetzt": zeigt NUR die Fokus-Aufgabe (oberste in Current), groß und mittig. Kein „Jetzt“-Label mehr über der Aufgabe (nur noch der Farbpunkt, falls die Aufgabe eine Farbe hat; „Aufgabe erledigt“ erscheint weiterhin). Darunter die Knöpfe in zwei Reihen: oben groß allein „✓ Erledigt“ (bzw. „Nächste Aufgabe →“), darunter „+ Neue Aufgabe“ · „Board“ mit Spalten-Symbol (Umbruch über span.brk, nur sichtbar wenn Erledigt/Nächste da ist). Erledigt ist immer leicht in der Akzentfarbe getönt (--step 18 %), Neue Aufgabe und Board neutral; Symbole per CSS ::before, Kiosk ersetzt sie durch Emojis. Das Zahnrad (Einstellungen) steht immer fest oben rechts, der Hilfe-Knopf (i im Kreis, #helpBtn) fest unten rechts: Fenster #helpOv mit Kurzanleitung und allen Tastenkürzeln (Text in tr('helpHtml')), auch erreichbar über Einstellungen → App → „Anleitung & Kürzel“.
- App-Symbol (seit Dez. 2026): flacher Stapel aus drei runden Karten, oben eine weiße Karte mit weichem Schatten und blauem Haken #2f5fd0, auf pastellblauer Fläche #86a8f0; alle PNGs und die Android-Ebenen aus tools/make-icons.py. Tab-Symbol folgt dem Theme: themeFavicon() zeichnet es bei jedem applyTheme im Akzent neu (Fläche im Akzent, hintere Karten heller, Haken dunkler); vor dem Start favicon-32 bzw. favicon-32-dark je nach Gerätemodus. Installierte Symbole (Manifest, iOS, Windows, Chrome) bleiben fest. Android (beide Apps): adaptives Symbol mit monochrome-Ebene, ab Android 13 als „Designsymbol“ eingefärbt
- Schalter unter Einstellungen → Aussehen, für jedes Theme: „Links ausrichten (Raster)“ (state.grid, body.grid – die Anordnung des Themes Raster, dort ausgeblendet) und „Formen statt Symbole ● ▲ ■“ (state.shapes, body.shapes – Bauhaus-Formen: ● Erledigt, ▲ Neue Aufgabe, ■ Board)
- „Danach“ (#upNext, alle Themes): klein unten rechts neben dem Hilfe-Knopf die nächste Aufgabe – zweite in Jetzt, sonst oberste aus Als Nächstes, nach Erledigt die neue Fokus-Aufgabe; Klick öffnet das Board; tritt beim Fokus mit zurück
- Lange Wörter: Silbentrennung (hyphens: auto) und fitTask() – passt das längste Wort nicht in die Breite, wird die Schrift per --fit verkleinert, nie Bruch mitten im Wort
- Während die Fokuszeit läuft, treten Zahnrad, Hilfe und alle Knöpfe zurück – außer dem nächsten Schritt (.isStep bleibt voll sichtbar)
- Klick auf den Aufgabentext = direkt bearbeiten (Enter/Klick daneben speichert, Esc verwirft)
- "✓ Erledigt" darunter: 5 Sekunden "Innehalten" (Aufgabe ausgegraut + durchgestrichen, schmaler Balken), danach bleibt sie mit "Aufgabe erledigt" stehen – es kommt NICHT automatisch die nächste. Erst "Nächste Aufgabe →" oder ein Fokus im Board holt die nächste
- Pomodoro-Timer als eigene, ruhige Kapsel über der Aufgabe (über "Jetzt"): "FOKUS 25:00 ▶ ↺". Play/Pause, Überspringen (⏭, nur während er läuft: springt sofort in die nächste Phase, die gleich weiterläuft) und Zurücksetzen als runde Symbolknöpfe (mit Tooltip). Nach der Fokuszeit kurzes Signal + Hinweis, Pause wird selbst gestartet, danach wieder Fokus. Restzeit steht im Browser-Tab. Wechselt oder erledigt man die Fokus-Aufgabe, startet der Timer von vorn (Umbenennen nicht). Läuft über Neuladen weiter. In den Einstellungen abschaltbar, Dauer einstellbar (Standard 25/5 Min.)
- Fortschrittslinie: Sobald die Fokuszeit begonnen hat, füllt sich eine dünne Linie (160 px, wie der Innehalten-Balken) direkt unter der Aufgabe. Nur in der Fokusphase, nicht in der Pause
- Tastenkürzel auf der Startseite: Strg/⌘+Enter = Erledigt (in „Aufgabe erledigt“: Nächste Aufgabe), B = Board öffnen (B öffnet daher nicht mehr die Eingabe; alle anderen Tasten weiterhin schon). Steht auch im Tooltip der Knöpfe
- Keine eigene untere Leiste – alles außer dem Zahnrad steckt in der Knopfgruppe
- Neue Aufgabe: "+" oder auf der Seite einfach lostippen (erste Taste landet im Feld). „Hinzufügen“ fügt hinzu und schließt, Enter lässt das Fenster für die nächste offen: ist „Jetzt“ leer, wird die Aufgabe Fokus und der Timer startet (wenn eingeschaltet), sonst landet sie in „Demnächst“ (Hinweis unten mit Rückgängig). Mit Enter startet der Timer erst beim Schließen. Esc, leeres Enter oder × schließt. Steht die Aufgabe schon in einer Spalte, wird sie nicht doppelt angelegt (Hinweis im Fenster). Vorschläge aus der Erledigt-Liste verhalten sich genauso. Ziel: Aufgaben schnell aus dem Kopf bekommen

**Board** (Kanban, öffnet per "Board")
- Board als eine Liste von oben nach unten (Fenster max. 600 px breit, Höhe nach Inhalt): Jetzt (max. 3 in Rangfolge, oberste = FOKUS), Als Nächstes (Backlog), Irgendwann (Unwichtiges und was warten kann, standardmäßig aufgeklappt – Daten v4 stellt einmalig um –, einklappbar per Pfeil-Knopf #foldLater, state.laterOpen). Englisch: Now, Next, Someday. Datenschlüssel now/backlog/later bleiben (bis Dez. 2026: drei Spalten nebeneinander, Jetzt max. 3, Demnächst, Später). Kopf je Abschnitt: Symbol, Name, i-Symbol, kleine Zahl („2 / 2“ bzw. Anzahl). Tastatur: ↑ ↓ läuft über alle sichtbaren Abschnitte, ⇧ + ↑ ↓ sortiert und schiebt an der Grenze in den Abschnitt darüber/darunter; ziehen geht auch auf das eingeklappte Irgendwann. Unsichtbare Tooltips im Board sind display:none, sonst würde die Liste scrollbar
- Pro Zeile nur Text, ggf. Farbpunkt und FOKUS-Plakette sowie ein ⋯-Knopf (auch Rechtsklick / Enter): Menü mit Erledigt, Als Fokus setzen, Nach … verschieben, Farbe (6 Farben + keine), Löschen
- Verschieben vor allem per Ziehen: Maus sofort, Touch nach kurzem Halten (sonst scrollt man), Ghost-Zeile + Einfügelinie, Auto-Scroll am Rand; volle Current-Spalte → roter Hinweis. Tastenkürzel: Pfeile wählen aus, ⇧+Pfeil verschiebt (Spalte wechseln / sortieren), E erledigt, F als Fokus, 1–6 Farbe, 0 keine Farbe, Enter Menü, Entf löscht (mit Rückgängig), N neue Aufgabe. Hilfe über ⌨ unten links (auf Touch: i mit Hinweis zum Gedrückthalten)
- Auswählen per Maus: Klick auf eine Zeile (ohne Ziehen) wählt sie aus, danach gehen alle Kürzel; Klick daneben wählt ab. Solange eine Zeile ausgewählt ist, steht unten mittig in der Fußzeile, welche Kürzel für sie gelten (E/F nur in „Jetzt“). Nur mit Maus/Tastatur, nicht auf Touch
- Einmaliger Tipp (state.boardTip): Beim ersten Öffnen des Boards (nicht Touch, nicht bei leerem Board) Sprechblase über ⌨ „Tipp: Aufgabe anklicken – dann geht alles per Taste. Alle Kürzel stehen unter ⌨.“ mit „Verstanden“. Verschwindet für immer nach „Verstanden“ oder der ersten Auswahl
- Kopf: oben rechts + (neue Aufgabe, in Akzentfarbe gefüllt) und kleines × (schließen); Querstreifen der Titelleiste in der Akzentfarbe. „Erledigt n“ links und „Als Nächstes leeren“ unten rechts als leicht getönte Knöpfe

**Bedienung allgemein**
- App-Name: „Mono“ (bis Dez. 2026 „Jetzt“; der Board-Abschnitt heißt weiter „Jetzt“). Installierbar (manifest.webmanifest, icons/, sw.js mit Offline-Cache). **Bei jeder Änderung VERSION in deploy/sw.js hochzählen** – daran erkennen installierte Apps das Update (Prüfung beim Zurückkehren in die App und stündlich; lädt von selbst neu, wenn gerade nichts offen ist, sonst Hinweis „Neue Version verfügbar · Aktualisieren“). Speicher als dauerhaft angefordert. App-Gefühl: kein Doppeltipp-Zoom (touch-action: manipulation, Felder ≥ 16px), Zoomen mit zwei Fingern bleibt erlaubt (Barrierefreiheit), kein Gummiband-Scrollen der Seite, kein Markieren außer in Eingaben. Bedienung per Tastatur: Fenster sind role=dialog mit aria-modal, beim Öffnen kommt der Fokus ins Fenster, Tab bleibt darin, beim Schließen zurück zum auslösenden Knopf; die Aufgabe ist per Tab erreichbar, Enter oder F2 bearbeitet. Leerer Zustand: ist „Jetzt“ leer, holt der Knopf „Weiter mit „…“ →“ (#next, sonst „Nächste Aufgabe“) die oberste aus Als Nächstes, sonst aus Irgendwann, in den Fokus und startet den Timer; Strg+Enter löst ihn ebenfalls aus. Tour beim allerersten Start (state.tour: 0–2 = aktueller Schritt, 3 = fertig; bestehende Nutzer starten mit 3): Sprechblase #tour mit Umrandung am Ziel, nacheinander Neue Aufgabe → Board → Timer, je „Weiter“ bzw. „Los geht’s“ und „Überspringen“; der Timer-Schritt wartet, bis die erste Aufgabe da ist (window.tourCheck nach render/close), unter offenen Fenstern verborgen
- Feste Anordnung: Timer, Aufgabe und Knopfgruppe als Spalte in der Mitte, Zahnrad fest oben rechts (keine Uhr, keine Positions-Einstellungen; per Regler einstellbar: Größe der Aufgabe, der Knöpfe (state.btnScale) und des Timers (state.timerScale), alle drei Regler 60–160 %, damit 100 % überall an derselben Stelle steht, umgesetzt per CSS zoom über --bs/--tms). Standard-Theme für neue Nutzer: Papier (hell oder dunkel je nach Systemeinstellung)
- Erledigt-Liste (state.history, max. 300, neueste oben): Knopf „✓ Erledigt n“ links im Board-Kopf (unsichtbar, solange noch nichts erledigt ist), ↺ holt eine Aufgabe zurück (Fokus wenn Current leer, sonst Backlog). Beim Hinzufügen werden bekannte erledigte Aufgaben vorgeschlagen (↑↓ + Enter oder antippen)
- Fokuszeit pro Aufgabe: Gezählt wird nur, wie lange der Fokus-Timer für die Aufgabe wirklich gelaufen ist (keine Pausen; Gutschrift beim Anhalten, Phasenende, Überspringen, Zurücksetzen, Erledigen; abgelaufene Phase zählt höchstens bis zu ihrem Ende). Offene Aufgaben: state.spent { Aufgabentext: ms }, wandert beim Umbenennen mit. Beim Erledigen geht die Zeit als ms in den Verlaufseintrag, ↺ holt sie wieder zurück. Sichtbar in der Erledigt-Liste neben dem Datum („25 Min. · heute“, „1 Std. 5 Min.“) und im Board klein und grau vor dem ⋯ jeder Zeile (bei der Fokus-Aufgabe inkl. der gerade laufenden Fokusphase; läuft ihr Timer, zählt die Zeit im offenen Board mit – der Text ändert sich einmal pro Minute – und zeigt ab dem Start „< 1 Min.“). Sonst unter 1 Min. nichts; Minuten werden abgerundet. Nicht auf der Startseite, keine Summen, keine Statistik-Ansicht
- Erklärtexte stehen immer hinter einem kleinen i (Hover/Antippen), nie als Fließtext
- Aufgaben-Farben: state.colors { Aufgabentext: Farbschlüssel }, Farbpunkt im Board und vor „Jetzt“
- Alle Fenster schließen über ein kleines × oben rechts (oder Esc / Klick daneben), keine "Fertig"-Knöpfe
- Rückgängig: Nach Löschen, Erledigen und Backlog-Leeren erscheint 7 Sekunden ein Hinweis mit "Rückgängig" (stellt auch Farben und Fokuszeit wieder her). Keine Bestätigungs-Dialoge
- Tageswechsel: Beim ersten Öffnen an einem neuen Tag mit nicht leerem Backlog öffnet sich das Board mit "Neuer Tag…" (nichts wird automatisch gelöscht)

**Einstellungen**
- Themes (statt einzelner Hintergrundfarben; Kacheln für Theme und Wallpaper auf dem Handy in drei Spalten): Papier und Papier dunkel (Standard – angelehnt an den schlichten Look von trychroma.com: Off-White bzw. fast Schwarz, Haarlinien, kleine Ecken mit 6 px, Hauptknopf schwarz bzw. weiß, Nebenknöpfe mit feinem Rand, Aufgabe in normaler Schriftstärke, Timer-Zeit in Monospace; ohne Logo/Marke; Stil-Regeln über body[data-style=papier], Unterschiede über --surface, --seg, --lineh, --scrim. Dazu ein dezenter Retro-Look: feine Körnung im Hintergrund (SVG-Rauschen, --grain), Fenster mit dünner Kontur, Querstreifen in der Titelleiste und hartem versetztem Schatten (--hard, --outline), auf dem Handy Schatten nach oben. Highlight-Farbe (state.highlight, nur bei Papier): Keine, Flieder, Dunkelrot, Hellgelb, Salbei, Blau – je ein heller und dunkler Farbton, färbt --accent2: Timer-Knopf, Fortschrittslinie, FOKUS-Plakette, Auswahl, Schalter, Regler; Erklärung hinter dem i), Kiosk (hellgrau #f1f1f1 wie ein alter Desktop, angelehnt an den Stil von hallointer.net ohne Name/Inhalte: graue Knöpfe mit Emoji – ✅ Erledigt, ➕ Neue Aufgabe, 🗂️ Board – per CSS ::before, Ecken 6 px, Knopf-Schrift Arial; eine knallige Akzentfarbe state.kioskColor: Neongrün (Standard), Orange, Lila, Pink, Blau – gleiche Zeile wie die Highlight-Farbe; der Haken vor „Erledigt“ kommt bei allen Themes aus CSS), Atelier (Stil angelehnt an vooo.space, ohne Name/Inhalte: Ultramarin #0a1eaa mit feinem weißem Raster, weiße Sprechblasen-Fenster mit 28 px Rundung, Mintgrün #5ff48f für Neue Aufgabe, Play und FOKUS), Glut (Stil angelehnt an hemstacks.antikythera.org: Verlauf Orange-Rot → fast Schwarz, weiße Schrift, schwarze Fenster mit weißem Akzent, Beschriftung und Knöpfe in Mono-Großbuchstaben, umrandete Pillen-Knöpfe), Taktik (Stil angelehnt an das ACRNM-Laptop-Design, ohne Marken/Logos: tiefschwarz, Khaki #c8bf8a und Oliv #8a8650, Mono-Großbuchstaben, Ecken 2 px, Sucher-Ecken am Bildschirmrand per body::after und an Fenstern), anksbanks (Mint, Lavendel, Limette im Tastenkappen-Look), Standard (dunkles Schiefer), Dracula und Alucard (Farben nach draculatheme.com/spec), Catppuccin Mocha, Catppuccin Latte, Nord, dazu zwei Themes nach dem „Handbuch Grafikdesign“ (Theo Inglis): Raster (Neue Typografie: Off-White, Schwarz, ein Rot #d6402b, alles asymmetrisch linksbündig, roter Balken am linken Rand per body::after, Timer ohne Kapsel, Nebenknöpfe nur mit Haarlinie, eckig; „Danach“ siehe Startseite) und Quadrat (Suprematismus: Weiß, Schwarz, ein Rot, kleines schwarzes Quadrat oben links, Fortschritt und Innehalten als schräger roter Strich, Neue Aufgabe und Board nur als Text, eckig) und Stijl (De Stijl: Weiß, schwarze Balken am Rand mit roter, blauer und gelber Fläche per body::after, Knöpfe als Farbflächen mit dickem schwarzem Rand – Neue Aufgabe gelb, Board blau, nächster Schritt rot; Fortschritt als gelber Balken, eckig). Jedes Theme bringt Hintergrund, Schrift, Fensterfarbe und zwei Akzentfarben mit (Hauptaktion z. B. Erledigt; Navigation/Fokus z. B. Board, Plakette)
- Theme-Kacheln (TILES, themeId() liefert das konkrete Theme; früher FAMILIES): eine Kachel je Familie, darunter eine Wahl – Papier, Dracula (hell = Alucard), Catppuccin (Latte/Mocha) mit Hell / Dunkel / Automatisch (folgt dem System, Standard für neue Nutzer), Bauhaus mit Stil Raster / Quadrat / Stijl. Alte Wahl wird einmalig umgestellt. Akzentfarbe (state.accents, je konkretem Theme, nicht bei Glut und Standard): erster Kreis = Farbe des Themes, dann Vorschläge (Papier gedeckt, Kiosk knallig, sonst 7 Grundfarben, für dunkle Themes heller), am Ende eigener Farbwähler; färbt die Farbe des nächsten Schritts (--accent bzw. bei Papier/Kiosk --accent2, bei Themes mit gleichen Akzenten beide). Ersetzt Highlight-Farbe und Kiosk-Farbe (werden übernommen)
- Board-Spalten mit Symbol vor dem Namen (Jetzt Zielscheibe, Als Nächstes Pfeil, Irgendwann Mond – Linien-Symbole per CSS-Maske, bei Kiosk 🎯 ⏭️ 💤); Jetzt leicht in der Akzentfarbe getönt, Aufgaben in Irgendwann blasser
- Farbe als Wegweiser: farbig ist immer genau ein Ding – der nächste Schritt (Klasse .isStep, gesetzt von updateStep() nach render/renderTimer): nichts im Fokus → „Weiter mit …“ bzw. Neue Aufgabe; Aufgabe da, Timer steht → Play; Fokuszeit läuft → Erledigt; Pause läuft → nichts; gerade erledigt → Nächste Aufgabe; Timer aus → Erledigt. Farbe --step je Theme (Akzent, bei Papier/Kiosk die Highlight-/Kiosk-Farbe, Glut Weiß). Alles andere neutral (Neue Aufgabe sieht dann aus wie Erledigt/Board), im Board nur FOKUS-Plakette und Abschnitt Jetzt, Schalter und Regler in den Einstellungen neutral. Regeln mit !important am Ende des CSS, weil die Themes die Knöpfe sonst selbst einfärben
- Knopf-Ecken: kantig statt Pille, über --br (10 px) und --brs (8 px, kleine Knöpfe); Atelier 14/10, Glut 8/6, Papier und Kiosk 6, Taktik 2; runde Elemente bleiben nur Farbpunkte, Schalter und das i
- Wallpaper (state.wallpaper): Keins (Standard), Verlauf, Flecken, Wellen, Punkte, Ringe (Kreise aus einer Ecke), Halbton (Punkteraster, das ausläuft), Kreuze (Plus-Raster); „Formen“ gibt es nicht mehr und wird zu Ringe – reines CSS als Ebene body::before hinter allem, Farben aus --accent2 und --fg des Themes (color-mix), Vorschau-Kacheln in den Einstellungen
- Schriftart: Theme (Standard – jedes Theme hat seine eigene Schrift für Aufgabe und Fenstertitel: Papier Space Grotesk, Kiosk und Glut Instrument Serif, Taktik Syne in Großbuchstaben, Atelier Fraunces, die übrigen Systemschrift; Bedienung bleibt schlicht, über --tf/--tw), Standard, Schmal, Serif, Elegant, Mono (System-Schriften), Grotesk, Fraunces, Instrument, Syne, Basteleur (eigene Schriften in deploy/fonts/, OFL, Lizenz in fonts/LICENSE.md, offline im Cache; Glut und Taktik beschriften in Space Mono). Gespeicherte Daten v3: alte Standardschrift wird einmalig zu Theme, Größe der Aufgabe (Regler 60–160 %, Standard 100 % = clamp(48px, 9vw, 128px)), Timer an/aus + Dauer. Bereich „App“: Versionsnummer (vom aktiven Service Worker) und Knopf „Nach Update suchen“
- Sprache Deutsch/Englisch (state.lang; null = Sprache des Browsers, de* → Deutsch, sonst Englisch), umschaltbar in den Einstellungen unter App – lädt die Seite neu. Alle Texte stehen im Wörterbuch I18N { de, en }, abgerufen mit tr(key, ...args); feste Texte im HTML über data-t, data-t-title, data-t-aria, data-t-tip, data-t-ph. Gespeicherte Schlüssel (Theme, Schrift, Farbe) bleiben deutsch, nur die Anzeige wird übersetzt

**Smartphone/iPhone**
- Abstände für Notch und Home-Leiste (auf iOS – Klasse .ios am html-Element – etwas mehr), Fenster als Bottom-Sheet, Eingabe unten direkt über der Tastatur, Symbolleiste unten, größere Tippflächen, Browser-Leiste in Theme-Farbe, als Web-App auf den Home-Bildschirm

**Speicher**: localStorage, Schlüssel 'startpage-v1': { v, now[], backlog[], later[], doneText, timerOn, focusMin, breakMin, timer{}, theme (Kachel: Theme-Id oder Familie), variants { familie: Variante }, accents { themeId: "#rrggbb" }, lastDay, font, wallpaper, taskScale, colors, spent, boardTip, lang, tour, history[{ t, at, ms? }] }. Alte Schlüssel (btnPos, bg, clock, taskSize, showClock, posClock, posTask, pos) werden beim Laden gelöscht.

Wichtig für mich: schlicht halten, keine komplexen Systeme, keine neuen Features ohne Nachfrage.

Offen bzw. Ideen:
- Teilen: Einstellungen → App → „App teilen“: ein Knopf „Teilen“ für alle Geräte. Wo der Browser es kann (iOS/macOS Safari, Android, Chrome/Edge unter Windows), öffnet er das Teilen-Menü des Systems (navigator.share, vorher navigator.canShare); sonst (z. B. Firefox am Desktop, Chrome unter Linux) klappt ein eigenes Menü auf: Link kopieren (✓ Kopiert), WhatsApp (wa.me), Telegram (t.me/share), E-Mail (mailto). Symbol wie gewohnt: auf Apple-Geräten Kästchen mit Pfeil, sonst drei verbundene Punkte. Vorschau-Banner deploy/og.png (1200×630, dunkler Verlauf mit Timer, „● JETZT“, groß „mono“ in Space Grotesk und den Knöpfen, ohne Körnung damit es klein bleibt (~260 KB), erzeugt aus einer HTML-Vorlage per Edge headless) mit og:title/description/image und twitter:card im head – WhatsApp & Co. zeigen es beim Link automatisch an
- Online: https://moritz249.github.io/startpage/ (GitHub Pages, Repo öffentlich; jeder Push auf main veröffentlicht deploy/ automatisch per .github/workflows/pages.yml)
- Sync ist live: SYNC_URL = https://mono-sync.info249.workers.dev (seit Version 41)
- Sync zwischen Geräten (Einstellungen → Sync, nur sichtbar wenn SYNC_URL gesetzt ist; zum Testen localStorage 'startpage-sync-url'): „Einschalten“ erzeugt einen zufälligen Sync-Code (26 Zeichen Base32, 128 Bit) und zeigt ihn als QR-Code (eigener kleiner QR-Encoder qrMatrix/qrSvg, Byte-Modus, Stufe M, Version 1–10) mit Link APP_URL#sync=<Code>; anderes Gerät scannt oder gibt den Code ein („Verbinden“). Ende-zu-Ende verschlüsselt: ID = SHA-256('mono-id:'+Code), Schlüssel = SHA-256('mono-key:'+Code), AES-GCM per WebCrypto; der Server sieht nur ID und Datensalat. Code liegt nur lokal (localStorage 'startpage-sync': code, rev, last, at), #sync wird sofort aus der Adresszeile entfernt. Synchronisiert werden nur Aufgaben (now, backlog, later, doneText, history, colors, spent, notes), nicht Einstellungen. Ablauf syncNow(): holen → ist rev neuer, übernehmen (bei eigenen ungesyncten Änderungen mergeSync: fremder Stand gewinnt, eigene fehlende Aufgaben kommen in ihren Abschnitt, Verlauf wird vereinigt) → eigenen Stand mit base=rev hochladen, bei 409 nochmal. Auslöser: 1,5 s nach save() (window.syncSoon), beim Zurückkehren in die App, online-Ereignis, jede Minute. „Neuer Code“ löscht den alten Block, „Ausschalten“ trennt nur dieses Gerät. Code antippen kopiert ihn; das Eingabefeld nimmt Code oder ganzen Link. iPhone: QR-Codes öffnen immer Safari, nie die Home-Bildschirm-App – beim Öffnen eines #sync-Links in Safari (Klasse .ios, nicht standalone) erscheint ein Hinweis mit „Code kopieren“ (toastWith). Server: sync-worker/ (Cloudflare Worker + KV, GET/PUT/DELETE /v1/<id>, Anleitung in sync-worker/README.md)
- Auf anderem Gerät weitermachen ohne Server (Einstellungen → „Auf anderem Gerät weitermachen“ → Übertragen): Aufgaben (now, backlog, later, doneText, colors, notes) als deflate-raw + Base64url in APP_URL#take=…; QR-Code (qrSvg, bei zu vielen Aufgaben nur Link), „Link senden“ (navigator.share, sonst mailto), „Link kopieren“. Beim Öffnen von #take= wird übernommen (mit Rückgängig über den Toast), #take sofort aus der Adresszeile entfernt
- Notiz pro Aufgabe (state.notes = { Aufgabentext: Text }, wie colors/spent am Text geknüpft): unter der aktuellen Aufgabe „+ Notiz“ → freies Textfeld #noteT (wächst bis ~8 Zeilen, max. 2000 Zeichen, speichert beim Tippen), × (#noteX) löscht mit Rückgängig, Esc verlässt das Feld. Zeile mit „- “ wird bei Enter fortgesetzt, leerer Punkt beendet die Liste. Board zeigt ein Notiz-Symbol (.noteI). Wandert mit bei Umbenennen, Rückgängig, Sync, Übertragen. Frühere Abhak-Details (state.details, Version 45–47) werden per migrateDetails() zu „- …“-Zeilen
- Timer-Dauer direkt am Timer: Zeit (#tTime) antippen → Feld #tEdit mit Fokus 15/25/45/60 und Pause 5/10/15 oder eigenen Minuten (setDuration rechnet gelaufene Zeit an; ist sie schon überschritten, endet die Phase). Pfeiltasten zwischen den Werten, Enter wählt und schließt, Esc schließt. Im Raster/links ausgerichtet steht das Feld links unter dem Timer
- Leertaste startet/hält den Timer (wenn kein Knopf/Feld den Fokus hat)
- Fenster scrollen nur hoch/runter (overflow-x: clip auf .panel, .board, #stage; versteckte i-Texte display:none, sonst nahmen sie unsichtbar Breite ein)
- Willkommen-Fenster (#welcome) beim allerersten Öffnen vor der Tour, state.welcomed
- Tests: tests/checks.js in die Konsole der App einfügen (Kontrast, Schriftstärke, nächster Schritt, Danach, Namen, Wörterbuch, Tippflächen, Übertragen, i-Texte, Notiz)
- (Erledigt: als Seite für neue Tabs nutzen – Erweiterung in chrome/, siehe Stand oben)
- Auf einem echten iPhone testen (Notch-Abstände, Touch, Signalton)
- (Erledigt: über lokalen Webserver getestet – Daten, Theme, Einstellungen und laufender Timer bleiben nach Neuladen erhalten)

Als Nächstes möchte ich: [HIER EINTRAGEN]

---

## Code: index.html

```html
<!doctype html>
<html lang="de">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
<meta name="theme-color" content="#fafaf9">
<meta name="description" content="Mono – eine Aufgabe nach der anderen.">
<link rel="manifest" href="manifest.webmanifest">
<link rel="icon" type="image/png" sizes="32x32" href="icons/favicon-32.png">
<link rel="icon" type="image/png" sizes="192x192" href="icons/icon-192.png">
<link rel="apple-touch-icon" href="icons/icon-180.png">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="default">
<meta name="apple-mobile-web-app-title" content="Mono">
<title>Mono</title>
<!-- Preview when sharing (WhatsApp, iMessage, Telegram …): title, text and banner 1200×630 -->
<meta property="og:type" content="website">
<meta property="og:url" content="https://moritz249.github.io/startpage/">
<meta property="og:title" content="Mono – eine Aufgabe nach der anderen">
<meta property="og:description" content="Minimale Aufgaben-App mit Fokus-Timer und Board. Kostenlos, ohne Konto, funktioniert offline.">
<meta property="og:image" content="https://moritz249.github.io/startpage/og.png">
<meta property="og:image:width" content="1200">
<meta property="og:image:height" content="630">
<meta property="og:locale" content="de_DE">
<meta name="twitter:card" content="summary_large_image">
<style>
  /* Own fonts (SIL Open Font License, see fonts/LICENSE.md) – shipped with the app, load offline, nothing from Google */
  @font-face { font-family: "Fraunces"; src: url(fonts/fraunces.woff2) format("woff2"); font-weight: 300 800; font-display: swap; }
  @font-face { font-family: "Instrument Serif"; src: url(fonts/instrument-serif.woff2) format("woff2"); font-weight: 400; font-display: swap; }
  @font-face { font-family: "Instrument Serif"; src: url(fonts/instrument-serif-italic.woff2) format("woff2"); font-weight: 400; font-style: italic; font-display: swap; }
  @font-face { font-family: "Space Grotesk"; src: url(fonts/space-grotesk.woff2) format("woff2"); font-weight: 300 700; font-display: swap; }
  @font-face { font-family: "Syne"; src: url(fonts/syne.woff2) format("woff2"); font-weight: 400 800; font-display: swap; }
  @font-face { font-family: "Space Mono"; src: url(fonts/space-mono.woff2) format("woff2"); font-weight: 400; font-display: swap; }
  @font-face { font-family: "Space Mono"; src: url(fonts/space-mono-bold.woff2) format("woff2"); font-weight: 700; font-display: swap; }
  @font-face { font-family: "Basteleur"; src: url(fonts/basteleur-bold.woff2) format("woff2"); font-weight: 400 700; font-display: swap; }
  :root { --bg: #1f2a30; --fg: #f3f1ea; --muted: rgba(243,241,234,.55); --line: rgba(243,241,234,.18); --card: rgba(0,0,0,.18); }
  * { box-sizing: border-box; }
  html, body { height: 100%; margin: 0; overflow: hidden; overscroll-behavior: none; }
  /* Feels like an app: no double-tap zoom, no text enlargement by iOS */
  html { touch-action: manipulation; -webkit-text-size-adjust: 100%; text-size-adjust: 100%; }
  body {
    background: var(--bg); color: var(--fg);
    font-family: "Segoe UI", system-ui, -apple-system, sans-serif;
    transition: background .3s, color .3s;
    /* App feel: no text selection, no iOS context menu – inputs stay selectable */
    user-select: none; -webkit-user-select: none; -webkit-touch-callout: none;
  }
  input, textarea, [contenteditable=true] { user-select: text; -webkit-user-select: text; -webkit-touch-callout: default; }
  #stage, .panel, .board, .histList { overscroll-behavior: contain; }
  /* Fixed layout: timer, task and buttons as a column in the middle */
  #stage { position: fixed; inset: 0; overflow-y: auto; padding: 64px 48px 96px; display: flex; flex-direction: column; align-items: center; justify-content: safe center; text-align: center; }
  button, input, .rowi { -webkit-tap-highlight-color: transparent; touch-action: manipulation; }
  .mobileOnly { display: none; }

  [hidden] { display: none !important; }
  button { font: inherit; color: inherit; background: none; border: 0; cursor: pointer; }


  #current { min-height: 80px; width: max-content; max-width: min(1300px, 100%); }
  .label { font-size: 12px; text-transform: uppercase; letter-spacing: .15em; color: var(--muted); margin-bottom: 12px; }
  #taskLabel { font-size: 13px; letter-spacing: .22em; margin-bottom: 18px; }
  #taskLabel:empty:not([data-color]) { display: none; }
  #taskLabel[data-color]:empty::before { margin-right: 0; }
  /* The task is the star: large, bold, evenly wrapped */
  #task { font-size: calc(clamp(58px, 10vw, 144px) * var(--ts, 1) * var(--fit, 1)); font-weight: 600; line-height: 1.1; letter-spacing: -.02em; overflow-wrap: break-word; hyphens: auto; -webkit-hyphens: auto; text-wrap: balance; }
  #task:focus-visible:not([contenteditable=true]) { outline: 2px solid var(--fg); outline-offset: 10px; border-radius: 6px; }
  .panel:focus { outline: none; }
  #task { font-family: var(--tf, inherit); font-weight: var(--tw, 600); }
  #task.empty { color: var(--muted); font-style: italic; font-weight: 400; letter-spacing: 0; font-size: clamp(26px, 3.2vw, 38px); }
  /* While focus time runs, buttons and the gear step back (fully visible again on hover/keyboard) */
  #actions, #settingsBtn, #helpBtn, #sizeBtn, #zenBtn { transition: opacity .4s; }
  #actions > * { transition: opacity .4s; }
  body.focusing :is(#settingsBtn, #helpBtn, #sizeBtn, #zenBtn), body.focusing #actions > :not(.isStep) { opacity: .28; }
  body.focusing :is(#settingsBtn, #helpBtn, #sizeBtn, #zenBtn):is(:hover, :focus-visible), body.focusing #actions:is(:hover, :focus-within) > * { opacity: 1; }
  /* Calm view: when focus is running and nothing happens for a few seconds, only the task and progress line remain */
  html body.zen :is(#settingsBtn, #helpBtn, #sizeBtn, #zenBtn, #sizePop, #tabbar, #timerWrap, #actionsHome, #upNext, #taskLabel, #notes) { opacity: 0 !important; pointer-events: none !important; transition: opacity 1.6s ease !important; }
  html body.zenBack :is(#settingsBtn, #helpBtn, #sizeBtn, #zenBtn, #tabbar, #timerWrap, #actionsHome, #upNext, #taskLabel, #notes) { transition: opacity .9s ease !important; }   /* fade back in slowly */
  body.zen { cursor: none; }
  /* Dim the screen slightly while the calm view is showing */
  body::after { content: ''; position: fixed; inset: 0; z-index: 50; background: #000; opacity: 0; pointer-events: none; transition: opacity 1.2s ease; }
  body.zen::after { opacity: .25; transition: opacity 2.4s ease; }
  /* Android app: focus locks the phone – black and dimmed, only task, bar and minutes; new tasks work, nothing else */
  #lockAskB { margin: 4px 0 18px; line-height: 1.45; }
  .lockBtns { display: flex; gap: 10px; justify-content: flex-end; }
  #lockAsk #lockGo { background: var(--fg) !important; color: var(--bg) !important; border: 1px solid var(--fg) !important; font-weight: 600; }   /* readable in every theme */
  #lockV { display: none; }
  body.locked #lockV { display: flex; position: fixed; inset: 0; z-index: 9; flex-direction: column; align-items: center; justify-content: center; gap: 26px;
                       padding: 24px; background: #000; color: #8c8c8c; text-align: center; user-select: none; }
  #lockT { max-width: 88vw; font-size: calc(28px * var(--ts, 1)); line-height: 1.3; overflow-wrap: anywhere; }
  #lockBar { width: min(70vw, 360px); height: 3px; border-radius: 2px; background: #1a1a1a; overflow: hidden; }
  #lockBar i { display: block; height: 100%; width: 0; background: #5a5a5a; transition: width 1s linear; }
  #lockM { font-size: 16px; color: #5f5f5f; font-variant-numeric: tabular-nums; }
  #lockAdd { position: absolute; bottom: calc(32px + env(safe-area-inset-bottom)); padding: 10px 18px; border: 1px solid #262626; border-radius: 999px;
             background: none; color: #5f5f5f; font: inherit; font-size: 15px; }
  body.locked::after, body.locked .overlay:not(#addOv), body.locked :is(#tabbar, #upd, #tour, #rowMenu, #sizePop, #tEdit) { display: none !important; }
  /* Button corners: square instead of pill – slightly different per theme (Papier/Kiosk/Taktik have their own values) */
  body { --br: 10px; --brs: 8px; }
  #done { font-size: 14px; border-radius: var(--br); }
  #done::before { content: "✓"; font-weight: 700; }
  #next { padding: 6px 16px; border: 1px solid var(--line); border-radius: var(--br); font-size: 14px; color: var(--muted); }
  #next:hover { color: var(--fg); border-color: var(--fg); }
  /* Edit the task in place */
  #task.editable { cursor: text; border-radius: 6px; }
  #task[contenteditable=true] { outline: none; box-shadow: 0 0 0 6px var(--card), 0 0 0 7px var(--line); cursor: text; }
  /* Pause after "Done" */
  #task.paused { color: var(--muted); text-decoration: line-through; text-decoration-thickness: 1px; }
  #pause { width: 160px; height: 2px; background: var(--line); border-radius: 2px; margin-top: 22px; overflow: hidden; display: inline-block; }
  #pause span { display: block; height: 100%; background: var(--fg); width: 100%; transform-origin: left; }
  #pause.run span { animation: shrink 5s linear forwards; }
  /* Focus time progress: thin line right below the task */
  #tBar { width: 160px; height: 2px; background: var(--line); border-radius: 2px; margin-top: 22px; overflow: hidden; display: inline-block; }
  #tBar span { display: block; height: 100%; background: var(--fg); transform-origin: left; transform: scaleX(0); transition: transform 1s linear; }
  @keyframes shrink { from { transform: scaleX(1); } to { transform: scaleX(0); } }

  /* bottom bar */

  .pill { padding: 10px 18px; border: 1px solid var(--line); border-radius: var(--br); font-size: 14px; background: var(--card); }
  .pill:hover { border-color: var(--fg); }
  /* New task = main action: filled, with text */
  #add { display: inline-flex; align-items: center; gap: 7px; padding: 10px 20px 10px 16px; background: var(--fg); color: var(--bg); border-color: transparent; flex: none; }
  #add:hover, #addGo:hover { opacity: .9; }
  #addGo { font-weight: 600; background: var(--fg); color: var(--bg); border-color: transparent; }
  #add svg { width: 16px; height: 16px; }
  /* Done and Board: filled, slightly tinted surface with icon – clearly recognisable as a button */
  #done, #actions .pill#boardBtn { display: inline-flex; align-items: center; gap: 7px; padding: 10px 18px; background: color-mix(in srgb, var(--fg) 9%, transparent); border: 1px solid transparent; color: var(--fg); }
  :is(#done, #boardBtn):hover { background: color-mix(in srgb, var(--fg) 15%, transparent); }
  #boardBtn::before { content: ""; flex: none; width: 14px; height: 14px; background: currentColor;
    -webkit-mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16'%3E%3Crect x='1' y='1' width='4' height='14' rx='1'/%3E%3Crect x='6' y='1' width='4' height='10' rx='1'/%3E%3Crect x='11' y='1' width='4' height='7' rx='1'/%3E%3C/svg%3E") center / contain no-repeat; mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16'%3E%3Crect x='1' y='1' width='4' height='14' rx='1'/%3E%3Crect x='6' y='1' width='4' height='10' rx='1'/%3E%3Crect x='11' y='1' width='4' height='7' rx='1'/%3E%3C/svg%3E") center / contain no-repeat; }
  /* + sits directly to the right of the task */
  #notes { position: relative; width: min(460px, 100%); margin: 18px auto 0; text-align: left; font-size: 16px; line-height: 1.45; font-weight: 400; letter-spacing: 0; text-transform: none; }
  body:is([data-style=raster], .grid) #notes { margin-left: 0; }
  #noteT { display: block; box-sizing: border-box; width: 100%; min-height: 44px; max-height: calc(8 * 1.45em + 20px); resize: none; overflow-y: auto; padding: 10px 40px 10px 12px;
           border: 1px solid transparent; border-radius: var(--brs); background: color-mix(in srgb, var(--fg) 5%, transparent); color: var(--fg); font: inherit; line-height: inherit; outline: none; }
  #noteT:focus { border-color: var(--line); background: color-mix(in srgb, var(--fg) 7%, transparent); }
  #noteT::placeholder { color: var(--muted); }
  #noteE { display: block; width: 100%; min-height: 104px; resize: none; padding: 12px 14px; font: inherit; font-size: 16px; line-height: 1.45; color: var(--fg); background: var(--card); border: 1px solid var(--line); border-radius: 10px; outline: none; }
  #noteE:focus { border-color: var(--fg); }
  #noteFor { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
  #noteT[readonly] { pointer-events: none; }
  #notes.tapEdit { cursor: pointer; }
  #noteX { position: absolute; top: 6px; right: 6px; width: 28px; height: 28px; border-radius: 6px; color: var(--muted); font-size: 18px; line-height: 1; background: none; }
  #noteX:hover { color: var(--fg); background: color-mix(in srgb, var(--fg) 10%, transparent); }
  #noteAdd { display: block; margin: 0 auto; min-height: 28px; padding: 2px 10px; border-radius: 6px; color: color-mix(in srgb, var(--muted) 75%, var(--fg)); font-size: 14px; background: none; }
  #noteAdd:hover { color: var(--fg); background: color-mix(in srgb, var(--fg) 8%, transparent); }
  body:is([data-style=raster], .grid) #noteAdd { margin-left: -10px; }
  .rowi .noteI { flex: none; width: 32px; height: 32px; margin: 0 -6px; border-radius: var(--brs); display: grid; place-items: center; color: var(--muted); }
  .rowi .noteI svg { width: 16px; height: 16px; pointer-events: none; }
  .rowi .noteI:hover, .rowi .noteI[aria-expanded=true] { color: var(--fg); background: var(--tint2, var(--card)); }
  .rowi.noteOpen { border-bottom-color: transparent; }
  .noteBox { padding: 0 12px 12px 34px; margin-top: -4px; border-bottom: 1px solid var(--line); font-size: 14px; line-height: 1.45; color: color-mix(in srgb, var(--muted) 70%, var(--fg)); white-space: pre-wrap; overflow-wrap: anywhere; user-select: text; -webkit-user-select: text; }
  .group > .noteBox:last-child { border-bottom: 0; }
  @media (pointer: coarse) { .rowi .noteI { width: 44px; height: 44px; margin: 0 -10px; } }
  #taskRow { display: inline-flex; align-items: center; gap: 16px; max-width: 100%; text-align: inherit; }
  #taskRow #task { min-width: 0; }
  /* Button group Done · + · Board · Settings */
  #actionsHome { margin-top: 36px; }
  #actions { zoom: var(--bs, 1); }
  #timer { zoom: var(--tms, 1); }
  #actions { display: inline-flex; align-items: center; gap: 8px; flex-wrap: wrap; justify-content: center; max-width: 100%; }
  #actions > button { white-space: nowrap; }
  /* Layout: Done (or Next task) large on its own at the top, New task and Board below */
  #actions .brk { flex-basis: 100%; height: 0; display: none; }
  #actions:has(> #done:not([hidden]), > #next:not([hidden])) .brk { display: block; }
  #actions #done, #actions #next { padding: 12px 34px; font-size: 15px; }
  /* Pomodoro timer */
  #timerWrap { margin-bottom: 36px; position: relative; }
  #timer #tTime { padding: 3px 4px; margin: -3px -4px; min-height: 26px; border-radius: 6px; cursor: pointer; }
  #timer #tTime:hover, #timer #tTime[aria-expanded=true] { background: color-mix(in srgb, var(--fg) 10%, transparent); color: var(--fg); }
  #tEdit { position: absolute; z-index: 40; left: 50%; top: calc(100% + 10px); transform: translateX(-50%); width: max-content; max-width: calc(100vw - 32px);
           padding: 10px 14px; border-radius: calc(var(--br) + 2px); background: var(--panel, var(--bg)); color: var(--fg); border: 1px solid var(--line);
           box-shadow: 0 10px 30px rgba(0,0,0,.25); text-align: left; font: 400 14px/1.3 system-ui, sans-serif; letter-spacing: 0; text-transform: none; }
  #tEdit[hidden] { display: none; }
  .teRow { display: flex; align-items: center; gap: 10px; padding: 5px 0; flex-wrap: wrap; }
  .teL { width: 44px; color: color-mix(in srgb, var(--muted) 75%, var(--fg)); font-size: 13px; }
  .teChips { display: inline-flex; gap: 4px; min-width: 164px; }
  .teChips button { min-width: 38px; height: 32px; padding: 0 8px; border-radius: var(--brs); background: color-mix(in srgb, var(--fg) 8%, transparent); font-variant-numeric: tabular-nums; }
  .teChips button:hover { background: color-mix(in srgb, var(--fg) 15%, transparent); }
  .teChips button[aria-pressed=true] { background: var(--fg); color: var(--bg); font-weight: 600; }   /* neutral: colour is reserved for the next step */
  #tEdit .num input { width: 66px; padding-left: 10px; padding-right: 4px; }
  body:is([data-style=raster], .grid) #tEdit { left: 0; transform: none; }   /* left-aligned: field below the timer, not in the middle */
  @media (max-width: 420px) { #tEdit { padding: 8px 10px; } .teRow { gap: 6px; } .teL { width: 38px; } .teChips { min-width: 148px; } .teChips button { min-width: 34px; padding: 0 6px; } #tEdit .num input { width: 60px; } }
  #timer { display: inline-flex; align-items: center; gap: 10px; padding: 5px 5px 5px 16px; border-radius: calc(var(--br) + 2px); background: var(--tint, var(--card)); }
  #tMode { font-size: 11px; font-weight: 600; letter-spacing: .12em; text-transform: uppercase; color: var(--muted); }
  #tTime { font-size: 18px; font-variant-numeric: tabular-nums; color: var(--muted); min-width: 3.2em; text-align: left; }
  #timer.running #tTime { color: var(--fg); }
  .tround { width: 34px; height: 34px; border-radius: var(--brs); display: grid; place-items: center; background: var(--tint2, var(--card)); flex: none; }
  .tround svg { width: 15px; height: 15px; pointer-events: none; }
  .tround:hover { box-shadow: inset 0 0 0 1px var(--fg); }
  .tround.ghost { background: none; color: var(--muted); }
  #timer[hidden] { display: none; }
  /* Timer off: only a quiet button in its place, turns it back on */
  #tOn { display: inline-flex; align-items: center; gap: 6px; min-height: 34px; padding: 0 12px; border-radius: var(--brs); color: color-mix(in srgb, var(--muted) 70%, var(--fg)); font-size: 13px; }
  #tOn[hidden] { display: none; }
  #tOn svg { width: 15px; height: 15px; pointer-events: none; }
  #tOn:hover, #tOn:focus-visible { color: var(--fg); background: color-mix(in srgb, var(--fg) 8%, transparent); }
  .teSw { margin-top: 4px; padding-top: 9px; border-top: 1px solid var(--line); justify-content: space-between; cursor: pointer; }
  #tInfo { font-size: 13px; color: var(--fg); font-weight: 600; margin-top: 10px; }
  /* Top right: Aa = task size (like text size in Safari) */
  #sizeBtn { position: fixed; z-index: 5; top: calc(14px + env(safe-area-inset-top)); right: calc(14px + env(safe-area-inset-right));
             width: 44px; height: 44px; display: flex; align-items: baseline; justify-content: center; gap: 1px; padding-top: 11px; color: var(--muted); border-radius: var(--br);
             font-family: system-ui, -apple-system, "Segoe UI", sans-serif; font-weight: 600; line-height: 1; }
  #sizeBtn .aS { font-size: 13px; } #sizeBtn .aL { font-size: 20px; }
  #sizeBtn:hover, #sizeBtn[aria-expanded=true] { color: var(--fg); background: var(--card); }
  /* next to it: calm view – only the task */
  #zenBtn { position: fixed; z-index: 5; top: calc(14px + env(safe-area-inset-top)); right: calc(62px + env(safe-area-inset-right));
            width: 44px; height: 44px; display: flex; align-items: center; justify-content: center; color: var(--muted); border-radius: var(--br); }
  #zenBtn svg { width: 19px; height: 19px; }
  #zenBtn:hover { color: var(--fg); background: var(--card); }
  #zenBtn[hidden] { display: none; }
  #sizePop { position: fixed; z-index: 40; top: calc(64px + env(safe-area-inset-top)); right: calc(14px + env(safe-area-inset-right)); width: min(320px, calc(100vw - 28px));
             display: flex; align-items: center; gap: 10px; padding: 10px 12px; border-radius: calc(var(--br) + 4px); background: var(--panel, var(--bg)); color: var(--fg);
             border: 1px solid var(--line); box-shadow: 0 10px 30px rgba(0,0,0,.25); animation: panelIn .18s ease; }
  #sizePop[hidden] { display: none; }
  #sizePop input[type=range] { flex: 1; min-width: 0; }
  .szStep { flex: none; width: 38px; height: 38px; border-radius: var(--brs); display: grid; place-items: center; font: 600 13px/1 system-ui, -apple-system, sans-serif; background: color-mix(in srgb, var(--fg) 8%, transparent); }
  .szStep.big { font-size: 21px; }
  .szStep:hover:not(:disabled) { background: color-mix(in srgb, var(--fg) 15%, transparent); }
  .szStep:disabled { opacity: .35; cursor: default; }
  #szOut { flex: none; min-width: 3.4em; text-align: right; font-size: 13px; color: color-mix(in srgb, var(--muted) 75%, var(--fg)); font-variant-numeric: tabular-nums; }
  /* Bottom right: settings, help to its left (on phones: tabs at the bottom) */
  #settingsBtn { position: fixed; z-index: 5; bottom: calc(14px + env(safe-area-inset-bottom)); right: calc(14px + env(safe-area-inset-right));
                 width: 44px; height: 44px; display: grid; place-items: center; color: var(--muted); border-radius: var(--br); }
  #settingsBtn:hover { color: var(--fg); background: var(--card); }
  #settingsBtn svg { width: 22px; height: 22px; }
  #helpBtn { position: fixed; z-index: 5; bottom: calc(14px + env(safe-area-inset-bottom)); right: calc(62px + env(safe-area-inset-right));
             width: 44px; height: 44px; display: grid; place-items: center; color: var(--muted); border-radius: var(--br); }
  #helpBtn:hover { color: var(--fg); background: var(--card); }
  #helpBtn svg { width: 22px; height: 22px; }
  #helpBody { overflow-y: auto; font-size: 14px; line-height: 1.55; scrollbar-width: thin; }
  #helpBody h3 { font-size: 12px; font-weight: 600; text-transform: uppercase; letter-spacing: .12em; color: var(--muted); margin: 18px 0 8px; }
  #helpBody h3:first-child { margin-top: 4px; }
  #helpBody ul { margin: 0; padding-left: 18px; }
  #helpBody li { margin: 3px 0; }
  #helpBody table { width: 100%; border-collapse: collapse; }
  #helpBody td { padding: 5px 0; border-bottom: 1px solid var(--line); vertical-align: top; }
  #helpBody td:first-child { white-space: nowrap; padding-right: 16px; width: 1%; }
  #helpBody kbd { font: 600 12px system-ui, sans-serif; padding: 1px 6px; border-radius: 5px; background: var(--tint2, var(--card)); }

  /* panels */
  .overlay { position: fixed; inset: 0; background: rgba(0,0,0,.35); display: none; align-items: center; justify-content: center; padding: 16px; z-index: 10; }
  .overlay.open { display: flex; animation: scrimIn .25s ease; }
  /* All dialogs appear the same way: gently on desktop, sliding up from the bottom on phones */
  .overlay.open > .panel { animation: panelIn .22s ease; }
  @keyframes scrimIn { from { background-color: transparent; } }
  @keyframes panelIn { from { opacity: 0; transform: translateY(10px); } }
  @keyframes sheetUp { from { transform: translateY(100%); } }
  #welcome.open, #welcome.open > .panel { animation: none; }
  .panel { background: var(--bg); color: var(--fg); border: 1px solid var(--line); border-radius: 16px; width: 100%; max-width: 480px; padding: 22px; box-shadow: 0 20px 60px rgba(0,0,0,.35); max-height: 88vh; display: flex; flex-direction: column; }
  @media (min-width: 900px) { #setOv .panel { max-width: 640px; } }
  #setOv .panel { overflow-y: auto; scrollbar-width: thin; scrollbar-color: var(--line) transparent; }
  .panel h2 { margin: 0 0 4px; font-size: 18px; font-weight: 500; }
  .phead { display: flex; align-items: center; gap: 10px; margin-bottom: 4px; }
  .phead h2 { margin: 0; font-family: var(--tf, inherit); }
  /* Info text next to the dialog title stays inside the dialog */
  .phead { position: relative; }
  .phead .xbtn { order: 2; margin-left: auto; }   /* Close always top right */
  #setOv .phead { position: sticky; top: -22px; z-index: 2; margin: -22px -22px 0; padding: 22px 22px 8px; background: inherit; border-radius: inherit; }
  .xbtn { width: 30px; height: 30px; border-radius: var(--brs); display: grid; place-items: center; flex: none; background: var(--tint, var(--card)); color: var(--muted); }
  .xbtn:hover { color: var(--fg); }
  .xbtn svg { width: 14px; height: 14px; pointer-events: none; }
  .panel p.hint { margin: 0 0 12px; color: var(--muted); font-size: 14px; }
  .panel p.hint:empty { display: none; }
  .phead { margin-bottom: 16px; }
  #setOv .phead { margin-bottom: 0; }
  .panel input[type=text] { width: 100%; padding: 12px 14px; font: inherit; font-size: 16px; color: var(--fg); background: var(--card); border: 1px solid var(--line); border-radius: 10px; outline: none; }
  .panel input[type=text]:focus { border-color: var(--fg); }
  .row { display: flex; justify-content: flex-end; gap: 8px; margin-top: 16px; }
  /* Board: three columns side by side, styled after iOS Health (label, big number, grouped list) */
  #boardOv .panel { max-width: 1120px; height: min(86vh, 860px); padding: 18px 22px 20px; border-radius: 28px; }
  .bhead { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; position: relative; }
  .bhr { display: flex; align-items: center; gap: 10px; margin-left: auto; }
  .bhr .round { width: 30px; height: 30px; }
  .bhr .round svg { width: 15px; height: 15px; }
  @media (pointer: coarse) { .bhr :is(.round, .xbtn) { width: 38px; height: 38px; } }
  .bhead h2 { font-size: 22px; font-weight: 600; margin: 0; font-family: var(--tf, inherit); }
  .round { width: 44px; height: 44px; border-radius: var(--br); background: var(--tint); border: 1px solid var(--line); display: grid; place-items: center; }
  .round:hover { background: var(--tint2); }
  .round svg { width: 20px; height: 20px; }
  #boardHint { margin: 0 4px 10px; color: var(--muted); font-size: 14px; text-align: center; }
  #boardHint:empty { display: none; }
  .board { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 18px; flex: 1; min-height: 0; }
  @media (max-width: 760px) {
    .board { grid-template-columns: 1fr; overflow-y: auto; gap: 8px; -webkit-overflow-scrolling: touch; }
    .col { min-height: auto; } .group { overflow: visible; }
    .statSub { min-height: 0; }
    .bhead { margin-bottom: 6px; }
  }
  .col { display: flex; flex-direction: column; min-height: 0; border-radius: 22px; padding: 4px; transition: box-shadow .15s; }
  .col.over { box-shadow: inset 0 0 0 2px var(--fg); }
  .col.reject { box-shadow: inset 0 0 0 2px #e0705c; }
  .stat { margin: 6px 8px 12px; }
  .statLabel { font-size: 13px; font-weight: 600; letter-spacing: .08em; text-transform: uppercase; color: var(--muted); }
  .statNum { font-size: 40px; font-weight: 600; line-height: 1.15; font-variant-numeric: tabular-nums; }
  .statNum small { font-size: 18px; font-weight: 500; color: var(--muted); margin-left: 4px; }
  .statSub { font-size: 14px; color: var(--muted); }
  .statSub:empty { display: none; }
  .statLabel { display: flex; align-items: center; gap: 6px; }
  /* Info icon: explanation appears on hover (or tap) */
  .info { position: relative; width: 18px; height: 18px; border-radius: 50%; border: 1.2px solid color-mix(in srgb, var(--fg) 40%, transparent); display: inline-grid; place-items: center;
          font: italic 600 11px Georgia, serif; letter-spacing: 0; text-transform: none; color: color-mix(in srgb, var(--fg) 75%, transparent); }
  .phead .info { width: 22px; height: 22px; font-size: 13px; }
  .info::before { content: ""; position: absolute; inset: -4px; }   /* hit area 26px */
  .info:hover, .info:focus-visible { opacity: 1; color: var(--fg); }
  .info::after { content: attr(data-tip); position: absolute; left: var(--tx, -8px); top: calc(100% + 8px); z-index: 50; box-sizing: border-box; width: max-content; max-width: var(--tw, 280px);
                 padding: 8px 12px; border-radius: 10px; background: var(--fg); color: var(--bg); box-shadow: 0 6px 20px rgba(0,0,0,.25);
                 font: 400 13px/1.45 system-ui, sans-serif; white-space: pre-line; text-align: left; opacity: 0; pointer-events: none; transition: opacity .12s; }
  .info:hover::after, .info:focus-visible::after, .info.tipOpen::after { opacity: 1; }   /* not :focus – otherwise the text stays after a click */
  @media (hover: none) { .info:hover:not(.tipOpen)::after { opacity: 0; display: none; } }   /* Touch: only a tap opens it, no “sticky” hover */
  .info:not(:hover, :focus-visible, .tipOpen)::after { display: none; }   /* hidden texts take no space – otherwise the dialog can be swiped sideways */
  .panel, .board, #stage { overflow-x: hidden; overflow-x: clip; }   /* like an app: only up and down */
  .info.keys { width: 30px; height: 30px; font: 16px system-ui, sans-serif; }
  .info.keys.touchHelp { font: italic 600 14px Georgia, serif; }
  .info.keys::after { top: auto; bottom: calc(100% + 8px); font-family: inherit; }
  .info.tipUp::after { top: auto; bottom: calc(100% + 8px); }
  .statSub.warn { color: #e0705c; }
  .group { flex: 0 1 auto; min-height: 56px; overflow-y: auto; background: var(--tint); border-radius: 20px; padding-left: 16px; }
  .rowi { position: relative; display: flex; align-items: center; gap: 10px; min-height: 52px; padding: 6px 6px 6px 0; border-bottom: 1px solid var(--line); cursor: grab;
          user-select: none; -webkit-user-select: none; -webkit-touch-callout: none; }
  /* drag handle appears on hover */
  .rowi::before { content: "⠿"; position: absolute; left: -13px; top: 50%; transform: translateY(-50%); font-size: 13px; color: var(--muted); opacity: 0; transition: opacity .12s; }
  @media (hover: hover) { .rowi:hover::before { opacity: 1; } }
  /* row selected via keyboard */
  .rowi.sel { background: var(--tint2); margin-left: -16px; padding-left: 16px; border-radius: 12px; border-bottom-color: transparent; box-shadow: inset 3px 0 0 var(--accent2, var(--fg)); }
  .rowi .t { flex: 1; min-width: 0; font-size: 16px; overflow-wrap: anywhere; padding: 6px 0; }
  .rowi .dur { flex: none; font-size: 13px; color: var(--muted); font-variant-numeric: tabular-nums; white-space: nowrap; }
  .rowi .dot { width: 10px; height: 10px; border-radius: 50%; flex: none; }
  /* Check circle at the start of every row */
  .rowi .chk { flex: none; width: 22px; height: 22px; margin-left: 2px; border-radius: 50%; display: grid; place-items: center; border: 1.6px solid var(--muted); color: transparent; background: none; cursor: pointer; transition: color .12s, background .12s, border-color .12s; }
  .rowi .chk svg { width: 14px; height: 14px; }
  .rowi .chk:hover, .rowi .chk:focus-visible { border-color: var(--fg); color: var(--muted); }
  .rowi.checked .chk { background: var(--step); border-color: var(--step); color: var(--step-fg); }
  .rowi.checked .t { text-decoration: line-through; color: var(--muted); }
  .rowi.checked { transition: opacity .2s .06s; opacity: .45; }
  @media (pointer: coarse) { .rowi .chk { width: 26px; height: 26px; } .rowi .chk::after { content: ""; position: absolute; inset: -10px; } .rowi .chk { position: relative; } }
  /* ⋯ = actions (as in iOS/macOS): the only button per row */
  .more { width: 36px; height: 36px; flex: none; border-radius: var(--brs); display: grid; place-items: center; color: var(--muted); }
  .more:hover, .more[aria-expanded=true] { color: var(--fg); background: var(--tint2); }
  .more svg { width: 18px; height: 18px; pointer-events: none; }
  /* Dragged row follows the pointer */
  .dragGhost { position: fixed; z-index: 40; left: 0; top: 0; pointer-events: none; margin: 0; padding-left: 16px; border-radius: 14px; border: 0; will-change: transform;
           background: var(--panel, var(--bg)); box-shadow: 0 14px 40px rgba(0,0,0,.35), 0 0 0 1px var(--line); transform: rotate(1.5deg) scale(1.02); }
  body.dragActive, body.dragActive * { cursor: grabbing !important; }
  /* Done list */
  .histBtn { flex: none; display: flex; align-items: center; gap: 10px; min-height: 48px; margin: 4px 6px 2px; padding: 0 14px 0 16px; border-radius: 14px;
             background: none; border: 1.5px dashed var(--line); color: var(--muted); font-size: 15px; text-align: left; }
  .histBtn span { flex: 1; } .histBtn .chev { width: 16px; height: 16px; }
  .histBtn:hover { color: var(--fg); }
  .histBtn svg { width: 15px; height: 15px; }
  .histBtn b { font-weight: 600; font-variant-numeric: tabular-nums; }
  .histBtn b:empty { display: none; }
  #histOv .panel { overflow: hidden; }
  .histList { overflow-y: auto; margin: 0 -6px; padding: 0 6px; }
  .histList.isEmpty { min-height: 56px; border: 1.5px dashed var(--line); border-radius: 16px; }
  .hrow { display: flex; align-items: center; gap: 10px; min-height: 52px; padding: 4px 0; border-bottom: 1px solid var(--line); }
  .hrow:last-child { border-bottom: 0; }
  .hrow .t { flex: 1; min-width: 0; overflow-wrap: anywhere; color: var(--muted); text-decoration: line-through; text-decoration-color: var(--line); }
  .hrow time { flex: none; font-size: 13px; color: var(--muted); font-variant-numeric: tabular-nums; }
  /* Suggestions while adding */
  #addSugg { display: flex; flex-direction: column; margin-top: 6px; padding: 4px; border-radius: 12px; background: var(--tint, var(--card)); }
  #addSugg[hidden] { display: none; }
  #addSugg button { display: flex; align-items: center; gap: 10px; padding: 10px 12px; border-radius: 9px; text-align: left; font-size: 15px; }
  #addSugg button::before { content: "↺"; color: var(--muted); }
  #addSugg button:hover, #addSugg button.hi { background: var(--tint2, var(--card)); }
  /* Action menu */
  #rowMenu { position: fixed; z-index: 45; min-width: 220px; padding: 6px; border-radius: 14px; background: var(--panel, var(--bg)); color: var(--fg);
             border: 1px solid var(--line); box-shadow: 0 16px 48px rgba(0,0,0,.35); }
  #rowMenu button.mi { display: flex; align-items: center; gap: 10px; width: 100%; padding: 10px 12px; border-radius: 9px; font-size: 15px; text-align: left; }
  #rowMenu button.mi:hover, #rowMenu button.mi:focus-visible { background: var(--tint2, var(--card)); outline: none; }
  #rowMenu .mi kbd { margin-left: auto; font: 12px system-ui, sans-serif; color: var(--muted); }
  #rowMenu .mi.danger { color: var(--danger, #e0705c); }
  #rowMenu hr { border: 0; border-top: 1px solid var(--line); margin: 6px 4px; }
  #rowMenu .mlabel { font-size: 12px; color: var(--muted); padding: 6px 12px 4px; }
  #rowMenu .swatches { display: flex; gap: 8px; padding: 6px 12px 8px; }
  #rowMenu .swatches button { width: 26px; height: 26px; border-radius: 50%; display: grid; place-items: center; box-shadow: inset 0 0 0 1px rgba(128,128,128,.35); }
  #rowMenu .swatches button.on { box-shadow: 0 0 0 2px var(--panel, var(--bg)), 0 0 0 4px var(--fg); }
  #rowMenu .swatches .none { color: var(--muted); font-size: 14px; }
  /* Colour dot before “Now” on the home screen */
  #taskLabel[data-color]::before { content: ""; display: inline-block; width: 8px; height: 8px; border-radius: 50%; background: var(--tc); margin-right: 8px; vertical-align: 1px; }
  .rowi.focus .t { font-weight: 600; }
  .rowi.dragging { opacity: .35; }
  .rowi .tag { display: inline-block; vertical-align: 2px; margin-left: 6px; font-size: 10px; font-weight: 600; letter-spacing: .08em; padding: 2px 8px; border-radius: 5px; background: var(--fg); color: var(--bg); }
  /* Theme picker */
  /* padding: room for the selection ring (4 px), otherwise the dialog clips it left and right */
  .themes { display: grid; grid-template-columns: repeat(auto-fill, minmax(104px, 1fr)); gap: 10px; padding: 5px; }
  @media (max-width: 480px) { .themes { grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 8px; } .themeTile .sw { height: 46px; } }
  .themeTile { padding: 0; text-align: left; display: flex; flex-direction: column; gap: 6px; }
  .themeTile .sw { display: flex; align-items: flex-end; gap: 4px; height: 54px; padding: 8px 9px; border-radius: 11px; box-shadow: inset 0 0 0 1px rgba(128,128,128,.25); transition: box-shadow .15s; }
  .themeTile .sw b { font-size: 17px; font-weight: 600; line-height: 1; margin-right: auto; }
  .themeTile .sw i { width: 12px; height: 12px; border-radius: 50%; }
  .themeTile:hover .sw { box-shadow: inset 0 0 0 1px rgba(128,128,128,.25), 0 0 0 2px var(--line); }
  .themeTile.active .sw { box-shadow: inset 0 0 0 1px rgba(128,128,128,.25), 0 0 0 2px var(--panel, var(--bg)), 0 0 0 4px var(--fg); }
  /* Preview with the theme's wallpaper: pattern under Aa and the colour dots */
  .themeTile .sw { position: relative; overflow: hidden; --wpc: color-mix(in srgb, var(--accent2) 26%, transparent); --wpf: color-mix(in srgb, var(--fg) 14%, transparent); }
  .themeTile .sw > :not(.wpp) { position: relative; }
  .lookFor { margin: 28px 4px -10px; font-size: 15px; font-weight: 600; color: var(--fg); }
  #ownRow .line { cursor: default; }
  #ownName { flex: 1; min-width: 0; }
  #ownDel { color: var(--danger); flex: none; }
  .themeTile .nm { font-size: 13px; color: var(--muted); padding-left: 2px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
  .themeTile.active .nm { color: var(--fg); font-weight: 600; }

  /* ===== Themes with accent colours (all except Standard) ===== */
  body[data-accent] .panel { background: var(--panel); }
  body[data-accent] :is(#add, #addGo, #undoBtn) { background: var(--accent); color: var(--accent-fg); border-color: transparent; }
  body[data-accent] :is(.round, #next, .tround:not(.ghost)) { background: var(--accent2); color: var(--accent2-fg); border-color: transparent; }
  body[data-accent] .seg button.active { background: var(--accent2); color: var(--accent2-fg); }
  body[data-accent] .themeTile.active .sw { box-shadow: inset 0 0 0 1px rgba(128,128,128,.25), 0 0 0 2px var(--panel), 0 0 0 4px var(--accent2); }
  body[data-accent] .switch:checked { background: var(--accent2); }
  body[data-accent] .switch:checked::after { background: #fff; }
  body[data-accent] .rowi .tag { background: var(--accent2); color: var(--accent2-fg); }
  body[data-accent] #tBar span { background: var(--accent2); }
  body[data-accent] #pause span { background: var(--accent2); }
  body[data-accent] #toast { background: var(--panel); color: var(--fg); box-shadow: 0 8px 30px rgba(0,0,0,.25); }
  body[data-accent] .panel input[type=text] { background: var(--tint); }
  body[data-accent] input[type=range] { accent-color: var(--accent2); }
  /* ===== Theme “anksbanks”: mint, lavender, lime – like a playful keyboard ===== */
  body[data-style=anks] { --key: #f7f6fa; --keyfg: #3b3550; --lav: #cbb6ee; --lav-d: #8f6fcf; --lime: #e1e65a; --ksh: rgba(70,60,100,.18); --keyshadow: 0 3px 0 var(--ksh);
    --apanel: #e3f5ef; --apanelb: rgba(70,60,100,.12); --ascrim: rgba(60,80,75,.25); --atimer: #ffffff8c; --acard: #ffffffb3; --agroup: #ffffffcc; --amenu: #fff;
    --atoast: #3b3550; --atoastfg: #fff; --ainput: #fff; --aseg: rgba(59,53,80,.07); --atagfg: #fff; }
  body[data-theme=anksDunkel] { --key: #2a3a35; --keyfg: #e3f5ef; --lav-d: #b39ae6; --ksh: rgba(0,0,0,.45);
    --apanel: #1e2b27; --apanelb: rgba(227,245,239,.1); --ascrim: rgba(0,0,0,.5); --atimer: rgba(255,255,255,.07); --acard: rgba(255,255,255,.05); --agroup: rgba(255,255,255,.06); --amenu: #22302b;
    --atoast: #e3f5ef; --atoastfg: #16211e; --ainput: #22302b; --aseg: rgba(255,255,255,.06); --atagfg: #16211e; }
  body[data-style=anks] .panel { background: var(--apanel); border-color: var(--apanelb); box-shadow: 0 24px 60px rgba(70,60,100,.22); }
  body[data-style=anks] .overlay { background: var(--ascrim); }
  /* Buttons as keycaps */
  body[data-style=anks] :is(.pill, .round, #done, #next, #settingsBtn, #helpBtn, #sizeBtn, #zenBtn) {
    background: var(--key); color: var(--keyfg); border: 0; box-shadow: var(--keyshadow); transition: transform .06s, box-shadow .06s;
  }
  body[data-style=anks] :is(.pill, .round, #done, #next, #settingsBtn, #helpBtn, #sizeBtn, #zenBtn):active {
    transform: translateY(2px); box-shadow: 0 1px 0 var(--ksh);
  }
  body[data-style=anks] :is(#add, #addGo) { background: var(--lime); color: #3b3550; }
  body[data-style=anks] #actions :is(#done, #boardBtn) { background: var(--key); color: var(--keyfg); border-color: transparent; }
  body[data-style=anks] :is(#settingsBtn, #helpBtn, #sizeBtn, #zenBtn) { background: none; box-shadow: none; color: var(--muted); }
  body[data-style=anks] #timer { background: var(--atimer); }
  body[data-style=anks] .tround:not(.ghost) { background: var(--lav); color: #3b3550; box-shadow: var(--keyshadow); }
  body[data-style=anks] .tround:not(.ghost):active { transform: translateY(2px); box-shadow: 0 1px 0 var(--ksh); }
  body[data-style=anks] :is(.round, #next) { background: var(--lav); color: #3b3550; }
  body[data-style=anks] .card { background: var(--acard); }
  body[data-style=anks] :is(.seg, .num input) { background: var(--aseg); border-color: transparent; }
  body[data-style=anks] .seg button.active { background: var(--lav); color: #3b3550; box-shadow: var(--keyshadow); }
  body[data-style=anks] .switch:checked { background: var(--lav-d); }
  body[data-style=anks] .group:not(.isEmpty) { background: var(--agroup); }
  body[data-style=anks] .rowi .tag { background: var(--lav-d); color: var(--atagfg); }
  body[data-style=anks] #rowMenu { background: var(--amenu); }
  body[data-style=anks] #tBar span { background: var(--lav-d); }
  body[data-style=anks] #pause span { background: var(--lav-d); }
  body[data-style=anks] #toast { background: var(--atoast); color: var(--atoastfg); }
  body[data-style=anks] #undoBtn { background: var(--lime); color: #3b3550; }
  body[data-style=anks] .panel input[type=text] { background: var(--ainput); border-color: transparent; box-shadow: inset 0 2px 0 rgba(70,60,100,.08); }

  /* ===== Theme “Papier”: off-white, hairlines, small corners, black as the only accent colour ===== */
  body[data-theme=papier] { --surface: #ffffff; --seg: #f2f2f0; --lineh: #c8c8c6; --scrim: rgba(10,10,10,.18); }
  body[data-theme=papierDunkel] { --surface: #141414; --seg: #1c1c1c; --lineh: #3a3a3a; --scrim: rgba(0,0,0,.55); }
  body[data-style=papier] :is(.pill, #done, #boardBtn, #add, #addGo, #next, #undoBtn, #upd button, #boardTip button, .histBtn, .xbtn, .round, .tround, .more) { border-radius: 6px; }
  body[data-style=papier] :is(.pill, #done, #next):not(#add, #addGo) { background: var(--surface); color: var(--fg); border: 1px solid var(--line); font-weight: 500; }
  body[data-style=papier] :is(.pill, #done, #next):not(#add, #addGo):hover { border-color: var(--lineh); }
  body[data-style=papier] #actions :is(#done, #boardBtn) { background: color-mix(in srgb, var(--fg) 7%, var(--surface)); border-color: color-mix(in srgb, var(--fg) 16%, transparent); box-shadow: 0 1px 0 color-mix(in srgb, var(--fg) 12%, transparent); }   /* recognisable as a button: fine edge + shadow */
  body[data-style=papier] #actions :is(#done, #boardBtn):hover { background: color-mix(in srgb, var(--fg) 12%, var(--surface)); }
  body[data-style=papier] :is(#add, #addGo) { background: var(--fg); color: var(--bg); border: 1px solid var(--fg); font-weight: 500; }
  body[data-style=papier] #task { letter-spacing: -.035em; }
  body[data-style=papier] #timer { border-radius: 8px; background: var(--surface); box-shadow: inset 0 0 0 1px var(--line); }
  body[data-style=papier] #tTime { font-family: ui-monospace, "SF Mono", "Cascadia Mono", Consolas, monospace; font-size: 16px; }
  body[data-style=papier] .overlay { background: var(--scrim); }
  body[data-style=papier] .col { border-radius: 10px; }
  body[data-style=papier] .group:not(.isEmpty) { border-radius: 8px; box-shadow: inset 0 0 0 1px var(--line); }
  body[data-style=papier] .group.isEmpty { border-radius: 8px; }
  body[data-style=papier] .rowi.sel { border-radius: 6px; }
  body[data-style=papier] .card { border-radius: 8px; box-shadow: inset 0 0 0 1px var(--line); }
  body[data-style=papier] .seg { border-radius: 8px; background: var(--seg); }
  body[data-style=papier] .seg button { border-radius: 6px; }
  body[data-style=papier] .seg button.active { background: var(--surface); color: var(--fg); box-shadow: 0 0 0 1px var(--line), 0 1px 2px rgba(0,0,0,.06); }
  body[data-style=papier] .themeTile .sw { border-radius: 8px; }
  body[data-style=papier] .panel input[type=text], body[data-style=papier] .num input { background: var(--surface); border: 1px solid var(--line); border-radius: 6px; }
  body[data-style=papier] .panel input[type=text]:focus { border-color: var(--fg); }
  body[data-style=papier] #toast { border-radius: 8px; background: var(--fg); color: var(--bg); }
  body[data-style=papier] #undoBtn { background: var(--bg); color: var(--fg); }
  body[data-style=papier] #rowMenu { border-radius: 8px; background: var(--surface); }
  body[data-style=papier] #rowMenu button.mi { border-radius: 6px; }
  body[data-style=papier] #addSugg { border-radius: 6px; background: var(--surface); box-shadow: inset 0 0 0 1px var(--line); }
  body[data-style=papier] #boardTip { border-radius: 8px; }
  body[data-style=papier] .info::after { border-radius: 6px; }
  /* Highlight colour (Papier only) */
  .hls { display: flex; flex-wrap: wrap; gap: 10px; }
  .hls button { width: 30px; height: 30px; border-radius: 50%; box-shadow: inset 0 0 0 1px rgba(128,128,128,.35); }
  .hls button.on, .hlCustom.on { box-shadow: 0 0 0 2px var(--panel, var(--bg)), 0 0 0 4px var(--fg); }
  /* Custom colour: multicoloured circle, in the chosen colour once picked */
  .hlCustom { position: relative; width: 30px; height: 30px; border-radius: 50%; cursor: pointer; flex: none;
    background: conic-gradient(#ff5a5a, #ffd23f, #5fd37a, #4fc3ff, #6f6bff, #e86bff, #ff5a5a); box-shadow: inset 0 0 0 1px rgba(128,128,128,.35); }
  .hlCustom input { position: absolute; inset: 0; width: 100%; height: 100%; opacity: 0; cursor: pointer; border: 0; padding: 0; }
  .hlCustom:has(input:focus-visible) { outline: 2px solid var(--fg); outline-offset: 3px; }

  /* ===== Theme “Kiosk”: light grey, grey buttons with emoji, small corners, one loud accent colour ===== */
  body[data-style=kiosk] { --kbtn: #e3e3e3; --kbtnh: #d4d4d4; --kfg: #111; --kpanelb: #cfcfcf; --kinput: #fff; --kseg: #fff; --ktoast: #111; --ktoastfg: #f1f1f1; }
  body[data-theme=kioskDunkel] { --kbtn: #333333; --kbtnh: #3f3f3f; --kfg: #f1f1f1; --kpanelb: #3a3a3a; --kinput: #2a2a2a; --kseg: #444444; --ktoast: #f1f1f1; --ktoastfg: #111; }
  body[data-style=kiosk] :is(.pill, #done, #boardBtn, #add, #addGo, #next, #undoBtn, #upd button, #boardTip button, .histBtn, .xbtn, .round, .tround, .more, .seg button) {
    border-radius: 6px; font-family: Arial, Helvetica, sans-serif; }
  body[data-style=kiosk] :is(.pill, #done, #next, #add, #actions .pill#boardBtn):not(#addGo) { background: var(--kbtn); color: var(--kfg); border: 1px solid transparent; font-weight: 400; }
  body[data-style=kiosk] :is(.pill, #done, #next, #add, #actions .pill#boardBtn):not(#addGo):hover { background: var(--kbtnh); }
  body[data-style=kiosk] #addGo { background: var(--accent2); color: var(--accent2-fg); border: 1px solid transparent; }
  body[data-style=kiosk] #add svg { display: none; }
  body[data-style=kiosk] #add::before { content: "➕"; }
  body[data-style=kiosk] #boardBtn::before { content: "🗂️"; width: auto; height: auto; background: none; -webkit-mask: none; mask: none; }
  body[data-style=kiosk] #done::before { content: "✅"; font-weight: 400; }
  body[data-style=kiosk] #timer { border-radius: 6px; background: var(--kbtn); }
  body[data-style=kiosk] .panel { border-radius: 6px; border: 1px solid var(--kpanelb); box-shadow: 0 12px 32px rgba(0,0,0,.12); }
  body[data-style=kiosk] :is(#boardOv, #setOv, #addOv, #noteOv, #histOv) .panel { border-radius: 6px; }
  body[data-style=kiosk] :is(.col, .group, .card, .seg, #toast, #rowMenu, #addSugg, #boardTip, .themeTile .sw, .info::after) { border-radius: 6px; }
  body[data-style=kiosk] .group:not(.isEmpty) { box-shadow: inset 0 0 0 1px var(--line); }
  body[data-style=kiosk] .seg button.active { background: var(--kseg); color: var(--kfg); }
  body[data-style=kiosk] .panel input[type=text], body[data-style=kiosk] .num input { background: var(--kinput); border: 1px solid var(--line); border-radius: 6px; }
  body[data-style=kiosk] #toast { background: var(--ktoast); color: var(--ktoastfg); }

  /* ===== Papier in retro look: grain, windows with a striped title bar and hard shadow ===== */
  body[data-theme=papier] { --hard: #0a0a0a; --outline: #0a0a0a;
    --grain: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='160' height='160'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='.85' numOctaves='2' stitchTiles='stitch'/%3E%3CfeColorMatrix values='0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 .2 -.06'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)'/%3E%3C/svg%3E"); }
  body[data-theme=papierDunkel] { --hard: #000000; --outline: #3a3a3a;
    --grain: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='160' height='160'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='.85' numOctaves='2' stitchTiles='stitch'/%3E%3CfeColorMatrix values='0 0 0 0 1 0 0 0 0 1 0 0 0 0 1 0 0 0 .18 -.06'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)'/%3E%3C/svg%3E"); }
  body[data-style=papier] { background-image: var(--grain); }

  /* ===== Theme “Taktik”: deep black, khaki/olive, mono, square, viewfinder corners on the screen and on windows ===== */
  body[data-style=taktik] { --tkbtn: #1c1c19; --tkbord: #3a3a34; --tkc: rgba(242,242,238,.75); --tkpc: #c8bf8a; --tkpanel: #0a0a0a; --tkpanelb: #24241f; }
  body[data-theme=taktikHell] { --tkbtn: #e2e0d6; --tkbord: #bdbaa9; --tkc: rgba(20,20,18,.7); --tkpc: #6e6a3c; --tkpanel: #f5f4ee; --tkpanelb: #cfcdc0; }
  body[data-style=taktik] :is(#taskLabel, #tMode, #tTime, .statLabel, .secT, .pill, #done, #next, #boardBtn, #add, #addGo, #undoBtn, .tag, .seg button) { font-family: "Space Mono", ui-monospace, "SF Mono", "Cascadia Mono", Consolas, monospace; }
  body[data-style=taktik] #task { text-transform: uppercase; letter-spacing: .01em; }
  body[data-style=taktik] :is(.pill, #done, #next, #boardBtn, #add, #addGo, #undoBtn) { text-transform: uppercase; letter-spacing: .08em; font-size: 12px; font-weight: 500; }
  body[data-style=taktik] :is(.pill, #done, #next, #boardBtn, #add, #addGo, #undoBtn, #upd button, #boardTip button, .histBtn, .xbtn, .round, .tround, .more, .seg, .seg button, #timer,
    .col, .group, .card, #rowMenu, #toast, #boardTip, #addSugg, .themeTile .sw, .info::after, .panel input[type=text], .num input) { border-radius: 2px; }
  body[data-style=taktik] :is(.pill, #done, #next, #actions .pill#boardBtn):not(#add, #addGo) { background: var(--tkbtn); color: var(--fg); border: 1px solid var(--tkbord); }
  body[data-style=taktik] :is(.pill, #done, #next, #actions .pill#boardBtn):not(#add, #addGo):hover { border-color: var(--accent); }
  body[data-style=taktik] :is(#add, #addGo) { background: var(--accent); color: var(--accent-fg); border: 1px solid var(--accent); }
  body[data-style=taktik]::after { content: ""; position: fixed; inset: 14px; z-index: -1; pointer-events: none;
    background: linear-gradient(var(--tkc), var(--tkc)) 0 0 / 16px 1.5px no-repeat,
      linear-gradient(var(--tkc), var(--tkc)) 0 0 / 1.5px 16px no-repeat,
      linear-gradient(var(--tkc), var(--tkc)) 100% 0 / 16px 1.5px no-repeat,
      linear-gradient(var(--tkc), var(--tkc)) 100% 0 / 1.5px 16px no-repeat,
      linear-gradient(var(--tkc), var(--tkc)) 0 100% / 16px 1.5px no-repeat,
      linear-gradient(var(--tkc), var(--tkc)) 0 100% / 1.5px 16px no-repeat,
      linear-gradient(var(--tkc), var(--tkc)) 100% 100% / 16px 1.5px no-repeat,
      linear-gradient(var(--tkc), var(--tkc)) 100% 100% / 1.5px 16px no-repeat; }
  body[data-style=taktik] .panel, body[data-style=taktik] :is(#boardOv, #setOv, #addOv, #noteOv, #histOv) .panel { border-radius: 0; border-color: var(--tkpanelb);
    background: linear-gradient(var(--tkpc), var(--tkpc)) 0 0 / 16px 1.5px no-repeat,
      linear-gradient(var(--tkpc), var(--tkpc)) 0 0 / 1.5px 16px no-repeat,
      linear-gradient(var(--tkpc), var(--tkpc)) 100% 0 / 16px 1.5px no-repeat,
      linear-gradient(var(--tkpc), var(--tkpc)) 100% 0 / 1.5px 16px no-repeat,
      linear-gradient(var(--tkpc), var(--tkpc)) 0 100% / 16px 1.5px no-repeat,
      linear-gradient(var(--tkpc), var(--tkpc)) 0 100% / 1.5px 16px no-repeat,
      linear-gradient(var(--tkpc), var(--tkpc)) 100% 100% / 16px 1.5px no-repeat,
      linear-gradient(var(--tkpc), var(--tkpc)) 100% 100% / 1.5px 16px no-repeat, var(--tkpanel); }

  /* ===== Board as one list from top to bottom: Now (max. 2) · Next · Someday (collapsible) ===== */
  #boardOv .panel { max-width: 600px; height: auto; max-height: min(86vh, 860px); }
  @media (min-width: 900px) { #boardOv .panel { max-width: 720px; padding: 22px 28px 22px; } }
  .board { display: flex; flex-direction: column; flex: 0 1 auto; gap: 10px; overflow-y: auto; -webkit-overflow-scrolling: touch; }
  .col { flex: none; min-height: auto; padding: 2px 6px 8px; }
  .group { overflow: visible; flex: none; }
  .stat { display: flex; flex-wrap: wrap; align-items: center; gap: 4px 10px; margin: 8px 6px; }
  .statNum { font-size: 13px; font-weight: 600; line-height: 1; color: var(--muted); }
  .statNum small { font-size: 13px; font-weight: 600; margin-left: 2px; }
  .statSub { flex-basis: 100%; }
  .fold { margin-left: auto; width: 28px; height: 28px; border-radius: var(--brs); display: grid; place-items: center; color: var(--muted); }
  .fold:hover { color: var(--fg); background: var(--tint); }
  .fold svg { width: 16px; height: 16px; transition: transform .15s; }
  .fold[aria-expanded=true] svg { transform: rotate(180deg); }
  .col.folded .group { display: none; }
  .board .info:not(:hover, :focus-visible, .tipOpen)::after { display: none; }   /* invisible tooltips would otherwise make the list scrollable */

  /* ===== Board: each column with its own icon and weight – Now emphasised, Someday toned down ===== */
  .col .statLabel > span:first-child::before { content: ""; display: inline-block; width: 13px; height: 13px; margin-right: 7px; vertical-align: -1px;
    background: currentColor; -webkit-mask: var(--ci) center / contain no-repeat; mask: var(--ci) center / contain no-repeat; }
  .col[data-col=now] { --ci: url("data:image/svg+xml,%3Csvg%20xmlns%3D%27http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%27%20viewBox%3D%270%200%2016%2016%27%20fill%3D%27none%27%20stroke%3D%27black%27%20stroke-width%3D%271.7%27%20stroke-linecap%3D%27round%27%20stroke-linejoin%3D%27round%27%3E%3Ccircle%20cx%3D%278%27%20cy%3D%278%27%20r%3D%276.3%27%2F%3E%3Ccircle%20cx%3D%278%27%20cy%3D%278%27%20r%3D%272.6%27%20fill%3D%27black%27%2F%3E%3C%2Fsvg%3E"); background: color-mix(in srgb, var(--accent2) 8%, transparent); }
  .col[data-col=now] .statLabel { color: var(--fg); }
  .col[data-col=backlog] { --ci: url("data:image/svg+xml,%3Csvg%20xmlns%3D%27http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%27%20viewBox%3D%270%200%2016%2016%27%20fill%3D%27none%27%20stroke%3D%27black%27%20stroke-width%3D%271.7%27%20stroke-linecap%3D%27round%27%20stroke-linejoin%3D%27round%27%3E%3Cpath%20d%3D%27M2%208h11M9%204l4%204-4%204%27%2F%3E%3C%2Fsvg%3E"); }
  .col[data-col=later] { --ci: url("data:image/svg+xml,%3Csvg%20xmlns%3D%27http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%27%20viewBox%3D%270%200%2016%2016%27%20fill%3D%27none%27%20stroke%3D%27black%27%20stroke-width%3D%271.7%27%20stroke-linecap%3D%27round%27%20stroke-linejoin%3D%27round%27%3E%3Cpath%20d%3D%27M13.5%2010.2A6%206%200%200%201%205.8%202.5a6%206%200%201%200%207.7%207.7z%27%2F%3E%3C%2Fsvg%3E"); }
  .col[data-col=later] .rowi { color: var(--muted); }
  body[data-style=kiosk] .col .statLabel > span:first-child::before { width: auto; height: auto; background: none; -webkit-mask: none; mask: none; vertical-align: 0; }
  body[data-style=kiosk] .col[data-col=now] .statLabel > span:first-child::before { content: "🎯"; }
  body[data-style=kiosk] .col[data-col=backlog] .statLabel > span:first-child::before { content: "⏭️"; }
  body[data-style=kiosk] .col[data-col=later] .statLabel > span:first-child::before { content: "💤"; }

  /* ===== Wallpaper: abstract patterns in the theme's colours, as a layer behind everything ===== */
  body { --wpc: color-mix(in srgb, var(--accent2) 26%, transparent); --wpf: color-mix(in srgb, var(--fg) 14%, transparent); }
  body[data-wp]::before { content: ""; position: fixed; inset: 0; z-index: -1; pointer-events: none; }
  .wpt .sw { position: relative; overflow: hidden; background: var(--bg); }
  .wpp { position: absolute; inset: 0; }
  body[data-wp=verlauf]::before, .wpp[data-wp=verlauf] { background: linear-gradient(165deg, var(--wpc), transparent 70%); }
  body[data-wp=flecken]::before, .wpp[data-wp=flecken] { background:
    radial-gradient(at 12% 18%, color-mix(in srgb, var(--accent2) 32%, transparent), transparent 42%),
    radial-gradient(at 88% 28%, var(--wpf), transparent 40%),
    radial-gradient(at 55% 96%, color-mix(in srgb, var(--accent2) 22%, transparent), transparent 45%); }
  body[data-wp=wellen]::before, .wpp[data-wp=wellen] { background: var(--wpc);
    -webkit-mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1440 900' preserveAspectRatio='none'%3E%3Cpath d='M0 560C240 480 480 640 720 560S1200 480 1440 560V900H0Z' fill-opacity='.5'/%3E%3Cpath d='M0 700C300 640 520 780 820 700S1240 640 1440 700V900H0Z'/%3E%3C/svg%3E") center / 100% 100% no-repeat; mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1440 900' preserveAspectRatio='none'%3E%3Cpath d='M0 560C240 480 480 640 720 560S1200 480 1440 560V900H0Z' fill-opacity='.5'/%3E%3Cpath d='M0 700C300 640 520 780 820 700S1240 640 1440 700V900H0Z'/%3E%3C/svg%3E") center / 100% 100% no-repeat; }
  body[data-wp=punkte]::before, .wpp[data-wp=punkte] { background: radial-gradient(var(--wpf) 1.2px, transparent 1.7px) 0 0 / 22px 22px; }
  body[data-wp=ringe]::before, .wpp[data-wp=ringe] { background: repeating-radial-gradient(circle at 88% 12%, transparent 0 21px, var(--wpc) 21px 22.5px); }
  body[data-wp=halbton]::before, .wpp[data-wp=halbton] { background: radial-gradient(var(--wpc) 2.4px, transparent 2.9px) 0 0 / 12px 12px;
    -webkit-mask: linear-gradient(135deg, #000, transparent 65%); mask: linear-gradient(135deg, #000, transparent 65%); }
  body[data-wp=kreuze]::before, .wpp[data-wp=kreuze] { background: var(--wpf); -webkit-mask: url("data:image/svg+xml,%3Csvg%20xmlns%3D%27http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%27%20width%3D%2728%27%20height%3D%2728%27%3E%3Cpath%20d%3D%27M14%2010v8M10%2014h8%27%20stroke%3D%27black%27%20stroke-width%3D%271.4%27%2F%3E%3C%2Fsvg%3E") 0 0 / 28px 28px; mask: url("data:image/svg+xml,%3Csvg%20xmlns%3D%27http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%27%20width%3D%2728%27%20height%3D%2728%27%3E%3Cpath%20d%3D%27M14%2010v8M10%2014h8%27%20stroke%3D%27black%27%20stroke-width%3D%271.4%27%2F%3E%3C%2Fsvg%3E") 0 0 / 28px 28px; }
  body[data-style=papier] .panel { --pbg: var(--panel); background-color: var(--pbg); border: 1.5px solid var(--outline); border-radius: 4px; box-shadow: 6px 6px 0 var(--hard); }
  body[data-style=papier] :is(#boardOv, #setOv) .panel { --pbg: var(--bg); }
  body[data-style=papier] :is(#boardOv, #setOv, #addOv, #noteOv, #histOv) .panel { border-radius: 4px; }
  /* Title bar plain, no decorative lines */
  body[data-style=papier] #setOv .phead { position: sticky; }
  body[data-style=papier] .xbtn { background: var(--pbg); border: 1.5px solid var(--outline); border-radius: 2px; }
  body[data-style=papier] #rowMenu { border: 1.5px solid var(--outline); border-radius: 4px; box-shadow: 4px 4px 0 var(--hard); }
  @media (max-width: 600px) {   /* Bottom sheets: shadow upwards instead of sideways */
    body[data-style=papier] :is(#boardOv, #setOv, #histOv) .panel { box-shadow: 0 -4px 0 var(--hard); border-radius: 6px 6px 0 0; }
    body[data-style=papier] :is(#addOv, #noteOv) .panel { box-shadow: 4px 4px 0 var(--hard); border-radius: 4px; border-bottom: 1.5px solid var(--outline); }
  }

  /* Undo toast */
  #toast { position: fixed; left: 50%; bottom: 84px; transform: translate(-50%, 20px); opacity: 0; pointer-events: none;
           display: flex; align-items: center; gap: 14px; padding: 10px 10px 10px 18px; border-radius: calc(var(--br) + 2px);
           background: var(--fg); color: var(--bg); font-size: 14px; z-index: 30; transition: opacity .2s, transform .2s, visibility 0s .2s; visibility: hidden; max-width: calc(100vw - 32px); }
  #toast.show { opacity: 1; transform: translate(-50%, 0); pointer-events: auto; visibility: visible; transition: opacity .2s, transform .2s; }
  #toastMsg { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  #toast.long { width: min(420px, calc(100vw - 32px)); box-sizing: border-box; }
  #toast.long #toastMsg { white-space: normal; line-height: 1.35; flex: 1; }
  #undoBtn { padding: 6px 14px; border-radius: var(--brs); background: var(--bg); color: var(--fg); font-weight: 600; flex: none; }
  .group > :last-child { border-bottom: 0; }
  .dropline { height: 2px; margin: -1px 12px -1px 0; position: relative; z-index: 1; background: var(--fg); border-radius: 2px; pointer-events: none; }
  body.dragActive .col { transition: none; }
  body.dragActive .board, body.dragActive #boardOv .panel { scroll-behavior: auto; }
  .emptyRow { height: 52px; }
  .group.isEmpty { background: none; border: 1.5px dashed var(--line); }
  .bfoot { display: flex; justify-content: space-between; align-items: center; gap: 12px; margin-top: auto; padding-top: 12px; min-height: 20px; }
  .bfoot button { font-size: 14px; color: var(--muted); white-space: nowrap; }
  #clearAll { margin-left: auto; padding: 4px 10px; border-radius: var(--brs); font-size: 12px; font-weight: 500; letter-spacing: 0; text-transform: none; white-space: nowrap; }
  .bfoot { position: relative; }
  /* Shortcuts for the selected row – only while one is selected */
  #selKeys { flex: 1; min-width: 0; text-align: center; font-size: 13px; color: var(--muted); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
  .srOnly { position: absolute; width: 1px; height: 1px; overflow: hidden; clip-path: inset(50%); white-space: nowrap; }
  #selKeys kbd { font: 600 12px system-ui, sans-serif; color: var(--fg); padding: 1px 6px; border-radius: 5px; background: var(--tint2, var(--card)); margin-right: 4px; }
  /* One-time tip above ⌨ */
  #boardTip { flex: none; display: flex; align-items: center; gap: 12px; margin: 0 0 14px; padding: 10px 10px 10px 14px; border-radius: 12px; background: var(--fg); color: var(--bg); font-size: 14px; line-height: 1.4; }
  #boardTip span { flex: 1; }
  #boardTip span::before { content: "⠿"; margin-right: 8px; opacity: .7; }
  /* Tour on first launch: small speech bubble at the respective button */
  #tour { position: fixed; z-index: 9; width: max-content; max-width: min(300px, calc(100vw - 24px)); padding: 12px 14px; border-radius: 10px;
    background: var(--fg); color: var(--bg); font-size: 14px; line-height: 1.45; box-shadow: 0 10px 30px rgba(0,0,0,.25); }
  #tour[hidden] { display: none; }
  #tour .tf { display: flex; align-items: center; gap: 10px; margin-top: 10px; }
  #tour .tn { font-size: 12px; opacity: .65; margin-right: auto; }
  #tour button { padding: 6px 12px; border-radius: var(--brs); font-size: 13px; font-weight: 600; background: var(--bg); color: var(--fg); }
  #tour button.tx { background: none; color: var(--bg); padding: 4px 6px; opacity: .7; }
  #tour::after { content: ""; position: absolute; left: var(--ax, 50%); transform: translateX(-50%); border: 7px solid transparent; }
  #tour.below::after { bottom: 100%; border-bottom-color: var(--fg); }
  #tour.above::after { top: 100%; border-top-color: var(--fg); }
  .tourOn { outline: 2px solid var(--fg) !important; outline-offset: 4px; }
  #boardTip button { flex: none; padding: 6px 12px; border-radius: var(--brs); font-size: 13px; font-weight: 600; background: var(--bg); color: var(--fg); }

  /* ===== Settings: groups as cards (iOS style) ===== */
  .sec { margin-top: 22px; }
  .sec:first-of-type { margin-top: 14px; }
  /* Info text in the section title stays inside the dialog */
  .sec { position: relative; }
  .secT { display: flex; align-items: center; gap: 6px; font-size: 12px; font-weight: 600; text-transform: uppercase; letter-spacing: .12em; color: var(--muted); margin: 0 4px 8px; }
  .card { background: var(--tint, var(--card)); border-radius: 16px; padding: 0 16px; }
  /* Settings like on the iPhone: overview with icon rows, sub-pages slide in from the side */
  #setOv .card.nav { padding: 0 0 0 14px; margin-top: 22px; } #setOv .card.nav:first-child { margin-top: 14px; }
  #setOv .card.nav > * + * { border-top: 0; } #setOv .nrow + .nrow .nl, #setOv .nrow + .nrow .nval, #setOv .nrow + .nrow .nchev { }
  .nrow { display: flex; align-items: center; gap: 12px; width: 100%; min-height: 50px; padding: 0 14px 0 0; text-align: left; font-size: 16px; color: var(--fg); background: none; border-radius: 0; position: relative; }
  .nrow + .nrow::before { content: ''; position: absolute; top: 0; left: 42px; right: 0; border-top: 1px solid var(--line); }   /* Separator starts at the text, as in iOS */
  .nrow:hover { background: color-mix(in srgb, var(--fg) 4%, transparent); }
  .nrow:focus-visible { outline-offset: -3px; }
  .nic { width: 30px; height: 30px; border-radius: 8px; background: var(--c); color: #fff; display: grid; place-items: center; flex: none; }
  .nic svg { width: 18px; height: 18px; }
  .nl { flex: 1; min-width: 0; padding: 14px 0; }
  .nval { color: var(--muted); font-size: 15px; white-space: nowrap; }
  .nsub { display: block; margin-top: 2px; font-size: 13px; line-height: 1.3; color: color-mix(in srgb, var(--muted) 85%, var(--fg)); }
  .nsub:empty { display: none; }
  .nl:has(.nsub:not(:empty)) { padding: 10px 0; }
  .toSync { display: flex; align-items: center; gap: 6px; width: 100%; min-height: 44px; padding: 10px 0 12px; border-top: 1px solid var(--line); text-align: left; font-size: 14px; color: var(--fg); }
  .toSync span { flex: 1; }
  .toSync svg { width: 15px; height: 15px; color: var(--muted); flex: none; }
  .toSync:hover span { text-decoration: underline; text-underline-offset: 3px; }
  .nchev { width: 15px; height: 15px; color: var(--muted); flex: none; }
  .sPage.in { animation: pgIn .26s ease; } .sPage.inB { animation: pgBack .26s ease; }
  @keyframes pgIn { from { opacity: 0; transform: translateX(28px); } }
  @keyframes pgBack { from { opacity: 0; transform: translateX(-28px); } }
  .phead #setBack { order: 0; margin-left: 0; }
  #setOv .sPage > .sec:first-child { margin-top: 14px; }
  #setOv .panel { height: min(84vh, 780px); }   /* fixed height: the dialog doesn't jump when switching sub-pages */
  @media (max-width: 600px) { #setOv .panel { height: 92dvh; } }
  .card > * + * { border-top: 1px solid var(--line); }
  .field { padding: 14px 0 16px; }
  .siteChips { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 12px; }
  .siteChips[hidden] { display: none; }
  .siteChips button { height: 32px; padding: 0 12px; border-radius: var(--brs); background: color-mix(in srgb, var(--fg) 8%, transparent); color: var(--muted); }
  .siteChips button:hover { background: color-mix(in srgb, var(--fg) 15%, transparent); }
  .siteChips button[aria-pressed=true], .siteChips button.own { background: var(--fg); color: var(--bg); font-weight: 600; }
  .siteChips button.own span { margin-left: 6px; opacity: .6; font-weight: 400; }
  .siteAdd { padding: 12px 0 0; }
  .syncJoin.siteAdd input[type=text] { font-family: inherit; }
  .siteAdd[hidden] { display: none; }
  .fl { display: flex; align-items: baseline; justify-content: space-between; gap: 12px; font-size: 14px; margin-bottom: 12px; }
  .fl output, .flsub { color: var(--muted); font-size: 13px; font-variant-numeric: tabular-nums; text-align: right; }
  .line { display: flex; align-items: center; justify-content: space-between; gap: 12px; min-height: 52px; padding: 8px 0; font-size: 15px; cursor: pointer; }
  .off { opacity: .4; pointer-events: none; transition: opacity .2s; }
  /* Switches */
  .switch { appearance: none; -webkit-appearance: none; flex: none; position: relative; width: 46px; height: 28px; margin: 0; border-radius: 999px; background: var(--line); cursor: pointer; transition: background .2s; }
  .switch::after { content: ""; position: absolute; top: 3px; left: 3px; width: 22px; height: 22px; border-radius: 50%; background: #fff; box-shadow: 0 1px 3px rgba(0,0,0,.3); transition: transform .2s; }
  .switch:checked { background: var(--fg); }
  .switch:checked::after { transform: translateX(18px); background: var(--bg); }
  .switch:focus-visible { outline: 2px solid var(--fg); outline-offset: 2px; }
  /* Segmented control */
  .seg { display: flex; flex-wrap: wrap; gap: 4px; padding: 4px; border-radius: 12px; background: var(--bg); }
  .seg button { flex: 1 1 auto; padding: 8px 10px; border-radius: 9px; font-size: 14px; color: var(--muted); white-space: nowrap; transition: background .15s, color .15s; }
  .seg button:hover { color: var(--fg); }
  .seg button.active { background: var(--tint2, var(--card)); color: var(--fg); box-shadow: 0 1px 3px rgba(0,0,0,.15); }
  .num { display: inline-flex; align-items: center; gap: 10px; color: var(--muted); font-size: 14px; }
  .num input { width: 84px; padding: 7px 8px 7px 12px; font: inherit; font-size: 16px; font-variant-numeric: tabular-nums; text-align: right; color: var(--fg); background: var(--bg); border: 1px solid var(--line); border-radius: 9px; }
  .num input::-webkit-inner-spin-button { margin-left: 10px; }
  input[type=range] { width: 100%; margin: 0; accent-color: var(--fg); }
  /* ===== Smartphone / iPhone ===== */
  @media (max-width: 600px) {
    #stage { padding: calc(64px + env(safe-area-inset-top)) 16px calc(96px + env(safe-area-inset-bottom)); }
    #current { max-width: 100%; }
    .pill { padding: 12px 20px; }
    #toast { bottom: calc(84px + env(safe-area-inset-bottom)); }
    .mobileOnly { display: block; }

    /* Dialogs as bottom sheets like in iOS */
    .overlay { align-items: flex-end; padding: 0; }
    .panel { max-width: none; border-radius: 24px 24px 0 0; max-height: 92dvh;
             padding: 20px 16px calc(20px + env(safe-area-inset-bottom)); border-bottom: 0; }
    #boardOv .panel { height: 92dvh; max-width: none; border-radius: 24px 24px 0 0; padding: 14px 14px calc(14px + env(safe-area-inset-bottom)); }
    .row .pill { flex: 1; }
  }
  /* Touch devices: no dragging, hide the tap hint, larger touch targets */
  @media (pointer: coarse) {
    .rowi { cursor: default; }
    .more { width: 44px; height: 44px; }
    .rowi::before { display: none; }
    /* Apple HIG: at least 44pt touch target – enlarged invisibly so nothing looks bigger */
    :is(#setBack, .xbtn, #tStart, #tSkip, #tReset, #tTime, #tOn, .hls > *, .fold, .szStep, #undoBtn, #pauseSkip, #noteAdd, .bhr button):not(#noteX) { position: relative; }
    :is(#noteX, #tStart, #tSkip, #tReset, #tTime, .hls > *, .fold, .szStep, #undoBtn, #pauseSkip, #noteAdd, .bhr button, #sizeBtn, #zenBtn)::after,
    :is(#setBack, .xbtn)::before { content: ""; position: absolute; top: min(0px, calc((100% - 44px) / 2)); bottom: min(0px, calc((100% - 44px) / 2)); left: min(0px, calc((100% - 44px) / 2)); right: min(0px, calc((100% - 44px) / 2)); }
    .info::before { inset: min(-4px, calc((100% - 44px) / 2)); }
    .hlCustom input { inset: -7px; width: calc(100% + 14px); height: calc(100% + 14px); }
    .seg button, .siteChips button { min-height: 44px; }
    .siteChips button { min-width: 44px; }
    :is(.pill, #boardTipOk, #focusMin, #breakMin) { min-height: 44px; }
    #actions #add { min-height: 44px; }
    input[type=range] { height: 44px; }
  }
  /* Stacked: a column's info text stays inside the column (otherwise it sticks out on the right and the board scrolls sideways) */
  @media (max-width: 760px) {
    .stat { position: relative; }
  }
  @media (max-width: 760px) { .statSub { min-height: 0; } .group { overflow: visible; flex: none; } .board { align-content: start; grid-auto-rows: max-content; } .col { min-height: auto; flex: none; } }
  @media (max-width: 600px) { #setOv .phead { top: -20px; margin: -20px -16px 0; padding: 20px 16px 8px; } }
  /* iOS: a bit more room around the notch, home indicator and edges */
  .ios :is(#sizeBtn, #zenBtn) { top: calc(22px + env(safe-area-inset-top)); }
  .ios #sizePop { top: calc(72px + env(safe-area-inset-top)); }
  .ios :is(#helpBtn, #settingsBtn) { bottom: calc(22px + env(safe-area-inset-bottom)); }
  @media (max-width: 600px) {
    .ios #stage { padding: calc(80px + env(safe-area-inset-top)) 16px calc(112px + env(safe-area-inset-bottom)); }
    .ios .panel { padding-bottom: calc(32px + env(safe-area-inset-bottom)); }
    .ios #boardOv .panel { padding-bottom: calc(24px + env(safe-area-inset-bottom)); }
    .ios #toast { bottom: calc(100px + env(safe-area-inset-bottom)); }
  }
  /* New version notice */
  #upd { position: fixed; z-index: 31; left: 50%; top: calc(14px + env(safe-area-inset-top)); transform: translateX(-50%); display: flex; align-items: center; gap: 12px;
         padding: 8px 8px 8px 16px; border-radius: calc(var(--br) + 2px); background: var(--panel, var(--bg)); color: var(--fg); border: 1px solid var(--line); box-shadow: 0 8px 30px rgba(0,0,0,.25); font-size: 14px; white-space: nowrap; }
  #upd button { padding: 6px 14px; border-radius: var(--brs); font-weight: 600; background: var(--accent, var(--fg)); color: var(--accent-fg, var(--bg)); }
  #updRow { display: flex; align-items: center; justify-content: space-between; gap: 12px; min-height: 60px; padding: 8px 0; }
  #updBtn { flex: none; white-space: nowrap; }
  #updMsg { font-size: 13px; color: var(--muted); text-align: right; }
  /* ===== Colour as a signpost: exactly one thing is ever coloured – the next step (.isStep, set by updateStep) =====
     Everything else stays neutral. !important, because the themes would otherwise colour #add, Play and FOKUS themselves. */
  body { --step: var(--fg); --step-fg: var(--bg); }
  body[data-accent] { --step: var(--accent); --step-fg: var(--accent-fg); }
  body[data-style=papier], body[data-style=kiosk] { --step: var(--accent2); --step-fg: var(--accent2-fg); }
  /* New task is only coloured when it's next – otherwise it looks like Done and Board in the respective theme */
  html body #actions #add:not(.isStep) { background: color-mix(in srgb, var(--fg) 9%, transparent) !important; color: var(--fg) !important; border-color: transparent !important; }
  html body[data-style=papier] #actions #add:not(.isStep) { background: color-mix(in srgb, var(--fg) 7%, var(--surface)) !important; border-color: color-mix(in srgb, var(--fg) 16%, transparent) !important; box-shadow: 0 1px 0 color-mix(in srgb, var(--fg) 12%, transparent); }
  html body[data-style=kiosk] #actions #add:not(.isStep) { background: var(--kbtn) !important; color: var(--kfg) !important; }
  html body[data-style=taktik] #actions #add:not(.isStep) { background: var(--tkbtn) !important; border-color: var(--tkbord) !important; color: var(--fg) !important; }
  html body[data-style=anks] #actions #add:not(.isStep) { background: var(--key) !important; color: var(--keyfg) !important; }
  html body #tStart:not(.isStep) { background: color-mix(in srgb, var(--fg) 12%, transparent) !important; color: var(--fg) !important; }
  /* slight tint in the accent colour: Done on the home screen, Done list and Clear in the board */
  html body #actions #done:not(.isStep), html body #clearAll { background: color-mix(in srgb, var(--step) 18%, transparent) !important; color: color-mix(in srgb, var(--step) 35%, var(--fg)) !important; border-color: transparent !important; }
  html body:is([data-style=anks], [data-theme=latte]) #actions #done:not(.isStep) { color: var(--fg) !important; }   /* yellow text would be too pale */
  html body #actions #done:not(.isStep):hover, html body #clearAll:hover { background: color-mix(in srgb, var(--step) 28%, transparent) !important; }
  /* New task in the board: accent colour */
  html body #boardAdd { background: var(--step) !important; color: var(--step-fg) !important; border-color: var(--step) !important; }
  /* the next step */
  html body .isStep { background: var(--step) !important; color: var(--step-fg) !important; border-color: var(--step) !important; font-weight: 600; }
  html body #actions .isStep { box-shadow: 0 0 0 4px color-mix(in srgb, var(--step) 22%, transparent); }
  /* Board: only the FOKUS badge and the “Now” section */
  html body .rowi .tag { background: var(--step) !important; color: var(--step-fg) !important; }
  .col[data-col=now] { background: color-mix(in srgb, var(--step) 8%, transparent); }
  /* Settings: switches and sliders neutral – there is no next step there */
  html body .switch:checked { background: var(--fg) !important; }
  html body .switch:checked::after { background: var(--bg) !important; }
  html body input[type=range] { accent-color: var(--fg); }
  #shareBtn { display: inline-flex; align-items: center; gap: 7px; padding: 7px 14px; font-size: 13px; }
  #shareIco svg { width: 15px; height: 15px; display: block; }
  .shareMenu { display: flex; flex-wrap: wrap; gap: 8px; justify-content: flex-end; padding: 0 0 12px; }
  .shareMenu[hidden] { display: none; }

  /* ===== Raster (inspired by the New Typography of the 1920s): asymmetric, left-aligned on a grid, lots of white space, one red bar ===== */
  body[data-style=raster] { --br: 0px; --brs: 0px; }
  body[data-style=raster]::after { content: ""; position: fixed; left: 0; top: 0; bottom: 0; width: 6px; background: var(--accent); pointer-events: none; z-index: 1; }
  body:is([data-style=raster], .grid) #stage { align-items: flex-start; text-align: left; padding-left: clamp(32px, 10vw, 180px); padding-right: clamp(24px, 6vw, 96px); }
  body:is([data-style=raster], .grid) #current { width: min(1100px, 100%); }
  body:is([data-style=raster], .grid) #task { letter-spacing: -.045em; line-height: .98; text-wrap: pretty; }
  body:is([data-style=raster], .grid) #actions { justify-content: flex-start; }
  body[data-style=raster] #timer { background: none; padding: 0; gap: 8px; }
  body[data-style=raster] #tMode { letter-spacing: .16em; }
  body[data-style=raster] #tBar { width: 240px; }
  body[data-style=raster] #tBar span { background: var(--accent); }
  body[data-style=raster] :is(.panel, #rowMenu) { border-radius: 0; box-shadow: none; border: 1px solid var(--fg); }
  body:is([data-style=raster], [data-style=quadrat]) .overlay .panel { border-radius: 0 !important; }
  html body[data-style=raster] #actions :is(#add, #boardBtn):not(.isStep) { background: transparent !important; border: 1px solid var(--line) !important; color: var(--fg) !important; }
  html body[data-style=raster] #actions :is(#add, #boardBtn):not(.isStep):hover { border-color: var(--fg) !important; }
  /* “Up next”: the next task small at the bottom right, left of help */
  #upNext:not([hidden]) { display: block; position: fixed; z-index: 5; right: calc(120px + env(safe-area-inset-right)); bottom: calc(24px + env(safe-area-inset-bottom));
    max-width: min(320px, 50vw); text-align: right; font-size: 13px; line-height: 1.45; color: var(--fg); transition: opacity .4s; }
  #upNext small { display: block; font-size: 11px; letter-spacing: .14em; text-transform: uppercase; color: color-mix(in srgb, var(--muted) 80%, var(--fg)); }   /* slightly stronger than --muted: 11px needs more contrast */
  #upNext span { display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  #upNext:hover span { text-decoration: underline; text-underline-offset: 3px; }
  body.focusing #upNext { opacity: .28; }
  @media (max-width: 600px) {
    body[data-style=raster]::after { width: 4px; }
    body:is([data-style=raster], .grid) #stage { padding-left: 28px; padding-right: 20px; }
  }

  /* ===== Quadrat (inspired by Suprematism): almost only white, one colour, progress as a diagonal stroke ===== */
  body[data-style=quadrat] { --br: 0px; --brs: 0px; }
  body[data-style=quadrat]::after { content: ""; position: fixed; left: calc(24px + env(safe-area-inset-left)); top: calc(24px + env(safe-area-inset-top)); width: 16px; height: 16px; background: var(--fg); pointer-events: none; z-index: 1; }
  body[data-style=quadrat] #task { letter-spacing: -.035em; }
  body[data-style=quadrat] #timer { background: none; padding: 0; }
  body[data-style=quadrat] :is(#tBar, #pause) { width: 220px; height: 3px; border-radius: 0; transform: rotate(-7deg); margin-top: 30px; }
  body[data-style=quadrat] #tBar span { background: var(--accent); }
  body[data-style=quadrat] :is(.panel, #rowMenu) { border-radius: 0; box-shadow: 10px 10px 0 color-mix(in srgb, var(--fg) 8%, transparent); }
  html body[data-style=quadrat] #actions :is(#add, #boardBtn):not(.isStep) { background: transparent !important; border-color: transparent !important; color: var(--muted) !important; padding-left: 10px; padding-right: 10px; }
  html body[data-style=quadrat] #actions :is(#add, #boardBtn):not(.isStep):hover { color: var(--fg) !important; }
  /* ===== Formen (inspired by the Bauhaus): ● Done, ▲ New task, ■ Board – the shape is learned faster than the word ===== */
  html body.shapes #add svg { display: none; }
  html body.shapes :is(#done, #add, #boardBtn)::before { width: auto; height: auto; background: none; -webkit-mask: none; mask: none; font-weight: 400; line-height: 1; font-family: Arial, sans-serif; }
  html body.shapes #done::before { content: "●"; font-size: 1.15em; }
  html body.shapes #add::before { content: "▲"; font-size: .95em; }
  html body.shapes #boardBtn::before { content: "■"; font-size: 1.1em; }

  /* ===== Stijl (inspired by De Stijl): black bars, red, yellow, blue – the buttons are large colour fields ===== */
  body[data-style=stijl] { --br: 0px; --brs: 0px; --sy: #f3c51c; --sb: #1f4fa8; --sr: #d62f22; --sk: #111; --sl: 88px; --sw: 8px; }
  body[data-theme=stijlDunkel] { --sk: #e8e8e8; --sr: #e0402f; --sb: #2f62c8; }
  body[data-style=stijl]::after { content: ""; position: fixed; inset: 0; z-index: -1; pointer-events: none;
    background:
      linear-gradient(var(--sk), var(--sk)) left var(--sl) top 0 / var(--sw) 100% no-repeat,
      linear-gradient(var(--sk), var(--sk)) right var(--sl) top 0 / var(--sw) 100% no-repeat,
      linear-gradient(var(--sk), var(--sk)) 0 80% / 100% var(--sw) no-repeat,
      linear-gradient(var(--sk), var(--sk)) 0 28% / var(--sl) var(--sw) no-repeat,
      linear-gradient(var(--sr), var(--sr)) 0 0 / var(--sl) 28% no-repeat,
      linear-gradient(var(--sb), var(--sb)) 0 100% / var(--sl) 20% no-repeat,
      linear-gradient(var(--sy), var(--sy)) 100% 100% / var(--sl) 20% no-repeat; }
  body[data-style=stijl] #stage { padding-left: calc(var(--sl) + 32px); padding-right: calc(var(--sl) + 32px); }
  body[data-style=stijl] #task { letter-spacing: -.04em; }
  body[data-style=stijl] #upNext { right: max(calc(120px + env(safe-area-inset-right)), calc(var(--sl) + var(--sw) + 20px)); }
  body[data-style=stijl] #timer { background: none; padding: 0; }
  body[data-style=stijl] #tBar { height: 6px; border-radius: 0; background: var(--sk); }
  body[data-style=stijl] #tBar span { background: var(--sy); }
  html body[data-style=stijl] #actions :is(#done, #add, #boardBtn) { border: 3px solid var(--sk) !important; border-radius: 0 !important; font-weight: 700; padding-top: 14px; padding-bottom: 14px; }
  html body[data-style=stijl] #actions #add:not(.isStep) { background: var(--sy) !important; color: #111 !important; }
  html body[data-style=stijl] #actions #boardBtn:not(.isStep) { background: var(--sb) !important; color: #fff !important; }
  html body[data-style=stijl] #actions #done:not(.isStep) { background: var(--bg) !important; color: var(--fg) !important; }
  body[data-style=stijl] :is(.panel, #rowMenu) { border-radius: 0 !important; border: 3px solid var(--sk); box-shadow: none; }
  @media (max-width: 600px) { body[data-style=stijl] { --sl: 12px; --sw: 5px; } body[data-style=stijl] #stage { padding-left: 32px; padding-right: 32px; } }
  /* Sync */
  #syncCode:hover { background: color-mix(in srgb, var(--fg) 10%, transparent); }
  .syncJoin { display: flex; gap: 8px; padding: 2px 0 14px; }
  .syncJoin input[type=text] { flex: 1; min-width: 0; font-family: ui-monospace, "SF Mono", "Cascadia Mono", Consolas, monospace; }
  .syncJoin input[aria-invalid=true] { border-color: #e0705c; }
  .syncBox { display: flex; gap: 16px; align-items: center; padding: 16px 0 12px; }
  #moveQr svg { width: 136px; height: 136px; display: block; border-radius: 6px; flex: none; background: #fff; }
  #moveQr:empty { display: none; }
  .moveRow { display: flex; gap: 8px; flex-wrap: wrap; padding: 4px 0 12px; }
  #syncQr svg { width: 136px; height: 136px; display: block; border-radius: 6px; flex: none; }
  #syncCode { display: block; margin: 6px -4px; padding: 2px 4px; border-radius: 6px; text-align: left; cursor: copy; background: none; border: 0; font: 600 14px ui-monospace, "SF Mono", "Cascadia Mono", Consolas, monospace; letter-spacing: .04em; color: var(--fg); overflow-wrap: anywhere; }
  .syncBox .flsub { text-align: left; }
  #syncState.bad { color: #e0705c; }
  .syncBtns { display: flex; flex-wrap: wrap; gap: 8px; padding: 0 0 14px; }
  .syncBtns .pill { padding: 7px 14px; font-size: 13px; }
  .shareMenu .pill { padding: 7px 14px; font-size: 13px; color: var(--fg); text-decoration: none; }

  /* ===== Board: the three sections clearly separated, ranking in “Now” ===== */
  .board { gap: 14px; }
  .col { border-radius: 18px; padding: 4px 8px 10px; background: color-mix(in srgb, var(--fg) 4%, transparent); }
  html body .col[data-col=now] { background: color-mix(in srgb, var(--step) 10%, transparent); box-shadow: inset 0 0 0 1.5px color-mix(in srgb, var(--step) 40%, transparent); }
  .col[data-col=later] { background: none; box-shadow: inset 0 0 0 1px var(--line); }
  .col.over { box-shadow: inset 0 0 0 2px var(--fg) !important; }
  .col .statLabel { font-size: 14px; color: var(--fg); }
  .rowi .rank { flex: none; min-width: 22px; height: 22px; padding: 0 6px; border-radius: 6px; display: grid; place-items: center; font: 700 12px/1 system-ui, sans-serif;
    background: color-mix(in srgb, var(--fg) 10%, transparent); color: var(--muted); font-variant-numeric: tabular-nums; }
  html body .rowi.focus .rank { background: var(--step); color: var(--step-fg); }
  /* Pause after Done: skippable */
  #pauseWrap { display: flex; flex-direction: column; align-items: center; gap: 12px; }
  body:is([data-style=raster], .grid) #pauseWrap { align-items: flex-start; }
  #pauseSkip { padding: 8px 16px; border-radius: var(--brs); font-size: 14px; color: var(--fg); background: color-mix(in srgb, var(--fg) 9%, transparent); }
  #pauseSkip:hover { background: color-mix(in srgb, var(--fg) 15%, transparent); }
  .tbl { display: none; }
  /* Gear and help briefly light up at the start: that's where settings and help are */
  @keyframes glow { 0%, 100% { box-shadow: 0 0 0 0 transparent; } 35%, 65% { box-shadow: 0 0 0 6px color-mix(in srgb, var(--step) 35%, transparent); background: color-mix(in srgb, var(--step) 20%, transparent); color: var(--fg); } }
  .glow { animation: glow 1.1s ease-in-out 2; }
  /* ===== Start screen: small landing page with blue waves ===== */
  #welcome { --wb: #2563eb; background: var(--bg) !important; align-items: center !important; justify-content: center; overflow: hidden;
             padding: calc(24px + env(safe-area-inset-top)) 24px calc(24px + env(safe-area-inset-bottom)); }   /* Content exactly in the middle */
  #welcome.step2 { overflow-y: auto; align-items: safe center !important; }
  html body #welcome > .panel { --bg: inherit; --panel: inherit; --fg: inherit; --muted: inherit; --line: inherit; --card: inherit; --tint: inherit; --tint2: inherit; }   /* Dialog colours of individual themes (Atelier) don't apply here: text sits directly on the background */
  #welcome .wStep { display: flex; flex-direction: column; align-items: center; width: 100%; }
  #welcome .wStep[hidden] { display: none; }
  #welcome .wT2 { font-size: 26px; letter-spacing: -.02em; line-height: 1.2; margin: 0 0 20px; font-family: var(--tf, inherit); font-weight: var(--tw, 600); }
  #welcome #wThemes { width: 100%; margin-bottom: 18px; }
  #welcome #wModes { width: 100%; margin-bottom: 26px; background: color-mix(in srgb, var(--fg) 6%, transparent); }
  #welcome .wWaves { transition: opacity .4s ease; }
  #welcome.step2 .wWaves { opacity: 0; }
  #welcome.step2 .panel { animation: panelIn .3s ease; }
  html body #welcome .panel { position: relative; z-index: 1; background: none !important; border: 0 !important; box-shadow: none !important; max-width: 440px; max-height: none; padding: 0 !important; text-align: center; align-items: center; border-radius: 0 !important; }
  #welcome h2 { font-size: clamp(88px, 26vw, 150px); line-height: .95; letter-spacing: -.06em; margin: 0 0 18px; font-family: var(--tf, inherit); font-weight: var(--tw, 600); }
  #welcome .wLead { color: var(--fg); margin: 0 0 36px; font-size: 20px; line-height: 1.35; }
  html body :is(#welcomeGo, #welcomeGo2) { min-width: 210px; justify-content: center; padding: 15px 28px; font-size: 16px; font-weight: 600; border-radius: 999px; background: var(--wb) !important; color: #fff !important;
                         border-color: var(--wb) !important; box-shadow: 0 8px 24px color-mix(in srgb, var(--wb) 35%, transparent) !important; }
  html body :is(#welcomeGo, #welcomeGo2):hover { background: #1d4fd8 !important; }
  .wWaves { position: absolute; left: 0; right: 0; bottom: 0; height: 30vh; pointer-events: none; }
  .wWaves svg { position: absolute; left: -5%; bottom: 0; width: 110%; height: 100%; display: block; overflow: visible; }
  .wWaves path { animation: wave 9s ease-in-out infinite alternate; transform-origin: center bottom; }
  .wWaves .w1 { fill: color-mix(in srgb, var(--wb) 16%, var(--bg)); }
  .wWaves .w2 { fill: color-mix(in srgb, var(--wb) 42%, var(--bg)); animation-duration: 7s; animation-delay: -2s; }
  .wWaves .w3 { fill: var(--wb); animation-duration: 6s; animation-delay: -4s; }
  @keyframes wave { from { transform: translateX(-2.5%) scaleY(.96); } to { transform: translateX(2.5%) scaleY(1.06); } }
  /* Reset */
  #resetBtn.sure { background: var(--danger) !important; color: #fff !important; border-color: transparent; }
  #resetBtn { color: var(--danger); }
  .moveSub { display: block; margin-top: 2px; text-align: left; }
  #moveHint { white-space: pre-line; text-align: left; }

  /* ===== Board (round 3): clear structure following graphic design principles =====
     Proximity: rows of a section close together, lots of space between sections. Contrast: Now tinted, Next neutral, Someday toned down.
     Repetition: every section built the same way – icon, name, number, the card below. Alignment: everything on one left edge. */
  .board { gap: 30px; padding-bottom: 6px; }
  html body .col, html body .col[data-col=now], html body .col[data-col=later] { background: none; box-shadow: none !important; padding: 0; border-radius: 0; }
  html body .col.over .group { box-shadow: inset 0 0 0 2px var(--fg) !important; }
  html body .col.reject .group { box-shadow: inset 0 0 0 2px #e0705c !important; }
  .stat { margin: 0 2px 10px; gap: 4px 8px; min-height: 28px; }
  html body .col .statLabel { font-size: 15px; font-weight: 600; letter-spacing: 0; text-transform: none; color: var(--fg); }
  .col .statLabel > span:first-child::before { width: 15px; height: 15px; margin-right: 8px; vertical-align: -2px; }
  html body .col[data-col=now] .statLabel > span:first-child::before { background: var(--step); }
  .col[data-col=later] .statLabel { opacity: .8; }
  .group { border-radius: 16px; padding-left: 14px; }
  html body .col[data-col=now] .group:not(.isEmpty) { background: color-mix(in srgb, var(--step) 13%, transparent); box-shadow: inset 0 0 0 1.5px color-mix(in srgb, var(--step) 50%, transparent); }
  .col[data-col=backlog] .group:not(.isEmpty) { background: color-mix(in srgb, var(--fg) 6%, transparent); }
  html body .col[data-col=later] .group:not(.isEmpty) { background: none; box-shadow: inset 0 0 0 1px var(--line); }
  html body .group.isEmpty { background: none; box-shadow: none; border: 1.5px dashed var(--line); }
  .col[data-col=now] .rowi .t { font-weight: 500; }
  .col[data-col=now] .rowi.focus .t { font-weight: 650; }
  #clearAll { margin-left: auto; color: var(--muted); background: none !important; padding: 4px 8px; font-size: 13px; }
  html body #clearAll { color: var(--muted) !important; background: none !important; }
  html body #clearAll:hover { color: var(--fg) !important; background: color-mix(in srgb, var(--fg) 8%, transparent) !important; }
  /* Done list: plain row at the end, no dashed border (that stands for empty drop zones) */
  .histBtn { margin: 0; border: 0; background: color-mix(in srgb, var(--fg) 5%, transparent); color: var(--fg); border-radius: 14px; }
  .histBtn > svg:first-child { color: var(--muted); }
  .histBtn b { color: var(--muted); font-weight: 500; }
  .bhead { margin-bottom: 18px; }
  @keyframes rowFlash { 0%, 45% { background: color-mix(in srgb, var(--step) 24%, transparent); box-shadow: -14px 0 0 color-mix(in srgb, var(--step) 24%, transparent); } }
  .rowi.flash { animation: rowFlash 1.6s ease-out; }
  /* Help “How it works”: short lines with icons instead of a text block */
  #helpBody .hl { list-style: none; margin: 4px 0 0; padding: 0; display: grid; gap: 16px; }
  #helpBody .hl li { display: flex; align-items: center; gap: 14px; margin: 0; }
  #helpBody .hi { flex: none; width: 40px; height: 40px; border-radius: 11px; display: grid; place-items: center; background: color-mix(in srgb, var(--fg) 8%, transparent); color: var(--fg);
                  font: 600 15px/1 system-ui, -apple-system, sans-serif; font-style: normal; }
  #helpBody .hi svg { width: 21px; height: 21px; }
  #helpBody .hi.step { background: var(--step); color: var(--step-fg); }
  #helpBody .hl b { display: block; font-size: 15px; font-weight: 600; }
  #helpBody .hl span { display: block; margin-top: 2px; font-size: 14px; line-height: 1.4; color: color-mix(in srgb, var(--muted) 80%, var(--fg)); }
  #helpBody details { margin-top: 22px; border-top: 1px solid var(--line); padding-top: 14px; }
  #helpBody summary { cursor: pointer; font-size: 14px; font-weight: 600; color: var(--fg); padding: 4px 0; }
  #helpBody details table { margin-top: 8px; font-size: 13px; }
  #helpBody details h3 { margin: 14px 0 4px; }
  #tabbar { display: none; }

  /* ===== iPhone / narrow: three tabs at the bottom (Home · Board · Settings), Done right at the task ===== */
  @media (max-width: 600px) {
    body { --tabH: calc(58px + env(safe-area-inset-bottom)); }
    #tabbar { position: fixed; z-index: 9; left: 0; right: 0; bottom: 0; display: flex; justify-content: center; gap: 6px; padding: 4px 10px env(safe-area-inset-bottom);
      background: color-mix(in srgb, var(--bg) 88%, transparent); -webkit-backdrop-filter: blur(16px); backdrop-filter: blur(16px); border-top: 1px solid var(--line); transition: opacity .4s; }
    #tabbar .tab { flex: 1 1 0; max-width: 150px; height: 50px; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 3px; border-radius: 14px;
      color: color-mix(in srgb, var(--muted) 85%, var(--fg)); font: 500 11px/1.1 system-ui, -apple-system, sans-serif; letter-spacing: 0; text-transform: none; }
    #tabbar .tab svg { width: 24px; height: 24px; flex: none; }
    #tabbar .tab.on { color: var(--fg); font-weight: 650; background: color-mix(in srgb, var(--fg) 9%, transparent); }
    #tabbar .tab.on svg { stroke-width: 2.2; }
    #tabbar .tab.glow { animation: glow 1.1s ease-in-out 2; }
    .ios #tabbar { padding-bottom: max(6px, env(safe-area-inset-bottom)); }
    /* On phones, help and settings live in Settings, the board is a tab */
    #helpBtn, #settingsBtn, #actions #boardBtn { display: none !important; }
    /* Buttons in the middle below the task: Done large, New task below */
    #actionsHome { margin-top: 28px; }
    html body #current #actions { flex-direction: column; flex-wrap: nowrap; gap: 10px; align-items: center; }
    html body:is([data-style=raster], .grid) #current #actions { align-items: flex-start; }
    html body #current #actions .brk { display: none !important; }
    html body #current #actions :is(#done, #next) { min-width: 220px; max-width: 100%; justify-content: center; padding: 15px 30px; font-size: 16px; overflow: hidden; text-overflow: ellipsis; }
    html body #current #actions #add { padding: 11px 20px 11px 16px; }
    #stage, .ios #stage { padding-bottom: calc(var(--tabH) + 64px); }
    /* Up next: centred above the tabs */
    #upNext:not([hidden]), body[data-style=stijl] #upNext:not([hidden]) { left: 20px; right: 20px; bottom: calc(var(--tabH) + 12px); max-width: none; text-align: center; }
    body:is([data-style=raster], .grid) #upNext:not([hidden]) { text-align: left; left: 28px; right: 20px; }
    #toast, .ios #toast { bottom: calc(var(--tabH) + 64px); }
    body.tourLow #toast { bottom: auto; top: calc(env(safe-area-inset-top) + 12px); }
    /* Board and Settings: full view over the home screen, the tabs stay visible below */
    #boardOv, #setOv { bottom: var(--tabH); padding: 0; align-items: stretch; z-index: 8; background: var(--bg) !important; }
    #boardOv.open, #setOv.open { animation: viewIn .16s ease; }
    html body #boardOv > .panel, html body #setOv > .panel { height: 100% !important; max-height: none !important; max-width: none !important; border: 0 !important; border-radius: 0 !important; box-shadow: none !important; animation: none !important; }
    html body #boardOv > .panel { padding: calc(14px + env(safe-area-inset-top)) 14px 12px !important; }
    html body #setOv > .panel { padding: 0 16px 16px !important; }
    html body #setOv .phead { top: 0; margin: 0 -16px; padding: calc(12px + env(safe-area-inset-top)) 16px 10px; }
    .ios #boardOv > .panel { padding-top: calc(20px + env(safe-area-inset-top)) !important; }
    .ios #setOv .phead { padding-top: calc(18px + env(safe-area-inset-top)); }
    #boardOv .bhr .xbtn, #setOv .phead > .xbtn[data-close] { display: none; }
    .bhead h2, #setOv:not(.sub) .phead h2 { font-size: 30px; font-weight: 700; letter-spacing: -.02em; }
    .bhr .round { width: 40px; height: 40px; }
    .bhr .round svg { width: 18px; height: 18px; }
    /* New task: field at the bottom right above the keyboard (height from visualViewport) */
    :is(#addOv, #noteOv) { top: var(--vvTop, 0px); bottom: auto; height: var(--vvH, 100%); align-items: flex-end; padding: 0 8px 8px; z-index: 12; }
    :is(#addOv, #noteOv) .panel { border-radius: 20px; border-bottom: 1px solid var(--line); padding-bottom: 16px; }
    .ios :is(#addOv, #noteOv) .panel { padding-bottom: 16px; }
    #addOv #addSugg { order: -1; margin: 0 0 8px; }
    .overlay.open > .panel { animation: sheetUp .34s cubic-bezier(.2, .8, .2, 1); }
    /* Parked invisibly at the top when opening until the keyboard is there – so iOS doesn't push the page up */
    :is(#addOv, #noteOv).kbWait { align-items: flex-start; }
    html body :is(#addOv, #noteOv).kbWait > .panel { opacity: 0; animation: none; margin-top: calc(8px + env(safe-area-inset-top)); }
    :is(#addOv, #noteOv).open:not(.kbWait) > .panel { animation: kbIn .24s cubic-bezier(.2, .8, .2, 1); }
    /* If iOS does push it anyway: compensate, so everything behind stays in place */
    body:has(:is(#addOv, #noteOv).open) :is(#stage, #upNext, #sizeBtn, #zenBtn, #tabbar, #boardOv, #setOv) { transform: translateY(var(--vvTop, 0px)); }
    #addOv .panel > .phead { order: -2; }
    /* Note on the iPhone: its own field right above the keyboard; the note below the task is display only */
    #noteE { max-height: calc(var(--vvH, 100dvh) - 150px); }
    #histOv, #helpOv { z-index: 12; }
  }
  @keyframes viewIn { from { opacity: 0; } }
  @keyframes kbIn { from { opacity: 0; transform: translateY(14px); } }
  /* ===== Browser extension popup (?mini): only task, timer, new task – everything else via ↗ in Mono ===== */
  html.mini body > :not(#mini) { display: none !important; }
  html.mini, html.mini body { overflow: hidden; }
  #mini { position: relative; width: 320px; box-sizing: border-box; padding: 16px 16px 14px; color: var(--fg); text-align: left; }
  #mOpen { position: absolute; top: 10px; right: 8px; width: 32px; height: 32px; display: grid; place-items: center; padding: 0; border: 0; border-radius: var(--brs); background: none; color: var(--muted); cursor: pointer; }
  #mOpen:hover, #mOpen:focus-visible { background: color-mix(in srgb, var(--fg) 9%, transparent); color: var(--fg); }
  #mOpen svg { width: 16px; height: 16px; }
  #mTask { font-family: var(--tf, inherit); font-weight: var(--tw, 600); font-size: 26px; line-height: 1.15; letter-spacing: -.01em; padding-right: 34px; overflow-wrap: break-word; hyphens: auto; -webkit-hyphens: auto; }
  #mTask.empty { color: var(--muted); font-size: 17px; font-weight: 500; }
  #mTask.paused { color: var(--muted); text-decoration: line-through; }
  #mBar { height: 2px; margin-top: 12px; background: color-mix(in srgb, var(--fg) 14%, transparent); overflow: hidden; }
  #mBar i { display: block; height: 100%; background: var(--step); transform-origin: left; transform: scaleX(0); }
  #mRow { display: flex; align-items: center; gap: 8px; margin-top: 12px; }
  #mClock { flex: 1; min-width: 0; }
  #mMode { display: block; font-size: 10px; letter-spacing: .14em; text-transform: uppercase; color: var(--muted); }
  #mTime { font: 700 32px/1.1 ui-monospace, "SF Mono", "Cascadia Mono", Consolas, monospace; font-variant-numeric: tabular-nums; }
  #mPlay, #mDone { width: 44px; height: 44px; flex: none; display: grid; place-items: center; padding: 0; border: 1px solid transparent; border-radius: var(--brs); background: color-mix(in srgb, var(--fg) 12%, transparent); color: var(--fg); cursor: pointer; }
  #mPlay svg, #mDone svg { width: 18px; height: 18px; }
  #mNext { width: 100%; min-height: 44px; margin-top: 12px; padding: 8px 12px; border: 1px solid transparent; border-radius: var(--brs); background: color-mix(in srgb, var(--fg) 9%, transparent); color: var(--fg); font: inherit; font-weight: 600; cursor: pointer; overflow-wrap: break-word; }
  #mAdd { display: flex; align-items: center; gap: 8px; height: 44px; margin-top: 14px; padding: 0 6px 0 12px; border: 1px solid color-mix(in srgb, var(--fg) 16%, transparent); border-radius: var(--brs); background: color-mix(in srgb, var(--fg) 5%, transparent); }
  #mAdd:focus-within { border-color: var(--step); box-shadow: 0 0 0 3px color-mix(in srgb, var(--step) 22%, transparent); }
  #mIn { flex: 1; min-width: 0; height: 100%; padding: 0; border: 0; outline: 0; background: none; box-shadow: none; color: var(--fg); font: inherit; font-size: 15px; }
  #mIn::placeholder { color: var(--muted); opacity: 1; }
  #mAdd kbd { font: 11px ui-monospace, Consolas, monospace; color: var(--muted); border: 1px solid color-mix(in srgb, var(--fg) 16%, transparent); border-radius: 4px; padding: 2px 6px; }
  #mIn:placeholder-shown + kbd { visibility: hidden; }
  html.mini #toast { position: static; transform: none; max-width: none; margin-top: 12px; display: none; }
  html.mini #toast.show { display: flex; }
  html.mini #toastMsg { white-space: normal; overflow-wrap: break-word; }
  @media (prefers-reduced-motion: reduce) { *, *::before, *::after { transition-duration: .01ms !important; animation-duration: .01ms !important; scroll-behavior: auto !important; } #pause span { animation-duration: 5s !important; } }
</style>
</head>
<body>


  <!-- Task size right on the home screen: Aa top right (like in Safari) -->
  <button type="button" id="sizeBtn" hidden aria-haspopup="true" aria-expanded="false" aria-controls="sizePop" data-t-title="sizeTitle" data-t-aria="sizeTitle"><span class="aS" aria-hidden="true">A</span><span class="aL" aria-hidden="true">A</span></button>
  <!-- next to it: calm view (only the task) -->
  <button type="button" id="zenBtn" hidden data-t-title="zenTitle" data-t-aria="zenTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 9V4h5M20 9V4h-5M4 15v5h5M20 15v5h-5"/></svg></button>
  <div id="sizePop" role="group" data-t-aria="sizeTitle" hidden><button type="button" id="szDown" class="szStep" data-t-aria="smaller" data-t-title="smaller"><span aria-hidden="true">A</span></button><input type="range" id="szRange" min="60" max="250" step="5" data-t-aria="sizeTitle"><button type="button" id="szUp" class="szStep big" data-t-aria="larger" data-t-title="larger"><span aria-hidden="true">A</span></button><output id="szOut" for="szRange"></output></div>

  <!-- Settings: bottom right (phone: in the toolbar) -->
  <button id="settingsBtn" data-t-title="settings" data-t-aria="settings">
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg><span class="tbl" data-t="setShort">Optionen</span>
      </button>

  <!-- Help: always bottom right -->
  <button id="helpBtn" data-t-title="help" data-t-aria="help">
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9.5"/><path d="M9.3 9.3a2.8 2.8 0 0 1 5.4 1c0 1.9-2.7 2.4-2.7 4"/><circle cx="12" cy="17.3" r=".7" fill="currentColor"/></svg><span class="tbl" data-t="help">Hilfe</span>
  </button>

  <!-- Phone: three views as tabs at the bottom – the bar always stays the same -->
  <nav id="tabbar" data-t-aria="views">
    <button type="button" class="tab" id="tabStart"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 10.5 12 4l8 6.5V19a1 1 0 0 1-1 1h-4.5v-5.5h-5V20H5a1 1 0 0 1-1-1z"/></svg><span data-t="tabStart">Start</span></button>
    <button type="button" class="tab" id="tabBoard"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="3.5" y="4" width="4.5" height="16" rx="1.2"/><rect x="9.75" y="4" width="4.5" height="11" rx="1.2"/><rect x="16" y="4" width="4.5" height="7" rx="1.2"/></svg><span data-t="board">Board</span></button>
    <button type="button" class="tab" id="tabOpt"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg><span data-t="setShort">Optionen</span></button>
  </nav>

  <div class="overlay" id="welcome" role="dialog" aria-modal="true" aria-labelledby="welcomeT"><div class="wWaves" aria-hidden="true"><svg viewBox="0 0 1440 480" preserveAspectRatio="none"><path class="w1" d="M0 150 C 240 60 480 60 720 130 S 1200 220 1440 120 V480 H0 Z"/><path class="w2" d="M0 250 C 260 170 520 200 760 260 S 1220 320 1440 220 V480 H0 Z"/><path class="w3" d="M0 350 C 220 300 500 300 760 360 S 1240 420 1440 330 V480 H0 Z"/></svg></div><div class="panel"><div class="wStep" id="wStep1"><h2 id="welcomeT">mono</h2><p class="wLead" data-t="welcomeTxt">Eine Aufgabe nach der anderen.</p><button type="button" class="pill" id="welcomeGo" data-t="welcomeGo">Los geht’s</button></div>
    <!-- Step 2: pick the look right away (applies immediately, the background shows the preview) -->
    <div class="wStep" id="wStep2" hidden><h2 class="wT2" data-t="pickTheme">Wähle dein Aussehen</h2><div class="themes" id="wThemes"></div><div class="seg" id="wModes"></div><button type="button" class="pill" id="welcomeGo2" data-t="welcomeNext">Weiter</button></div></div></div>
  <!-- Up next: next task, bottom right -->
  <button type="button" id="upNext" hidden><small data-t="upNext">Danach</small><span id="upNextT"></span></button>

  <!-- Fixed layout: timer, task, buttons -->
  <main id="stage">
  <div id="current">
    <!-- Timer: calm capsule above the task -->
    <div id="timerWrap" hidden>
      <div id="timer">
        <span id="tMode" data-t="focus">Fokus</span>
        <button type="button" id="tTime" aria-haspopup="true" aria-expanded="false" aria-controls="tEdit" data-t-title="tEditTitle">25:00</button>
        <button type="button" class="tround" id="tStart"></button>
        <button type="button" class="tround ghost" id="tSkip" hidden>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 6l8 6-8 6z"/><path d="M18 6v12"/></svg>
        </button>
        <button type="button" class="tround ghost" id="tReset" data-t-title="reset" data-t-aria="resetTimer" hidden>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12a8 8 0 1 0 2.4-5.7"/><path d="M4 4v4h4"/></svg>
        </button>
      </div>
      <div id="tEdit" hidden role="group" data-t-aria="tEditTitle">
        <div class="teRow"><span class="teL" data-t="focus">Fokus</span><span class="teChips" data-kind="focusMin"><button type="button">15</button><button type="button">25</button><button type="button">45</button><button type="button">60</button></span><span class="num"><input type="number" id="teFocus" min="1" max="120" inputmode="numeric" data-t-aria="focusLen"> <span data-t="minShort">Min.</span></span></div>
        <div class="teRow"><span class="teL" data-t="breakLbl">Pause</span><span class="teChips" data-kind="breakMin"><button type="button">5</button><button type="button">10</button><button type="button">15</button></span><span class="num"><input type="number" id="teBreak" min="1" max="60" inputmode="numeric" data-t-aria="breakLen"> <span data-t="minShort">Min.</span></span></div>
        <label class="teRow teSw"><span data-t="timerSwitch">Timer</span><input type="checkbox" class="switch" id="teOn" checked></label>
      </div>
      <button type="button" id="tOn" hidden data-t-aria="timerTurnOn" data-t-title="timerTurnOn"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="13" r="7"/><path d="M12 9.5V13l2.5 2M10 3h4"/></svg><span data-t="timerSwitch">Timer</span></button>
      <div id="tInfo" role="status" hidden></div>
    </div>
    <div class="label" id="taskLabel" data-t="now">Jetzt</div>
    <div id="taskRow">
      <div id="task"></div>
    </div>
    <div><div id="tBar" hidden aria-hidden="true"><span></span></div></div>
    <div id="notes" hidden><button type="button" id="noteAdd" data-t="noteAdd">+ Notiz</button><textarea id="noteT" hidden rows="1" maxlength="2000" data-t-ph="noteLbl" data-t-aria="noteLbl"></textarea><button type="button" id="noteX" hidden data-t-aria="noteDel" data-t-title="noteDel">×</button></div>
    <div id="pauseWrap"><div id="pause" hidden><span></span></div><button type="button" id="pauseSkip" hidden data-t="pauseSkip" data-t-title="pauseSkipTitle">Überspringen</button></div>
    <!-- Button group right at the task: Done · New task · Board (on phones the board is a tab at the bottom) -->
    <div id="actionsHome"><div id="actions">
      <button id="done" hidden data-t-title="doneTitle"><span data-t="doneBtn">Erledigt</span></button><button id="next" class="ghost" hidden data-t-title="nextTitle">Nächste Aufgabe →</button><span class="brk" aria-hidden="true"></span>
      <button class="pill" id="add" data-t-title="newTaskTitle" data-t-aria="newTask">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg><span data-t="newTask">Neue Aufgabe</span><span class="tbl" data-t="newShort">Neu</span>
      </button>
      <button class="pill" id="boardBtn" data-t-title="boardTitle"><span data-t="board">Board</span></button>
    </div></div>
  </div>
  </main>



  <!-- New task -->
  <div class="overlay" id="addOv">
    <form class="panel" id="addForm">
      <div class="phead"><button type="button" class="xbtn" data-close data-t-aria="close" data-t-title="closeTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2 data-t="newTask">Neue Aufgabe</h2><button type="button" class="info" id="addInfo" data-t-aria="info">i</button></div>
      <p class="hint" id="addHint" role="status"></p>
      <input type="text" id="addInput" data-t-ph="addPh" autocomplete="off" maxlength="200" aria-autocomplete="list" aria-controls="addSugg">
      <div id="addSugg" role="listbox" data-t-aria="knownTasks" hidden></div>
      <div class="row">
        <button type="button" class="pill" id="addMore" data-t="addMore" data-t-title="addMoreTitle">+ Weitere</button>
        <button type="submit" class="pill" id="addGo" data-t="add" data-t-title="addTitle">Hinzufügen</button>
      </div>
    </form>
  </div>

  <!-- Edit note (iPhone): field right above the keyboard -->
  <div class="overlay" id="noteOv">
    <div class="panel">
      <div class="phead"><button type="button" class="xbtn" data-close data-t-aria="close" data-t-title="closeTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2 data-t="noteLbl">Notiz</h2></div>
      <p class="hint" id="noteFor"></p>
      <textarea id="noteE" rows="4" maxlength="2000" data-t-ph="notePh" data-t-aria="noteLbl"></textarea>
    </div>
  </div>

  <!-- Kanban board -->
  <div class="overlay" id="boardOv">
    <div class="panel">
      <header class="bhead">
        <h2 data-t="board">Board</h2>
        <div class="bhr">
        <button type="button" class="round" id="boardAdd" data-t-aria="newTask" data-t-title="newTask">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
        </button>
          <button type="button" class="xbtn" data-close data-t-aria="close" data-t-title="closeTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button>
        </div>
      </header>
      <p id="boardHint"></p>
      <div id="boardTip" role="note" hidden><span id="boardTipT"></span><button type="button" id="boardTipOk" data-t="gotIt">Verstanden</button></div>
      <div class="board">
        <section class="col" data-col="now">
          <div class="stat"><div class="statLabel"><span data-t="now">Jetzt</span></div><div class="statNum"><span id="num-now"></span><small id="unit-now"></small></div><div class="statSub" id="sub-now"></div></div>
          <div class="group" id="list-now"></div>
        </section>
        <section class="col" data-col="backlog">
          <div class="stat"><div class="statLabel"><span data-t="backlog">Als Nächstes</span></div><div class="statNum"><span id="num-backlog"></span><small id="unit-backlog"></small></div><button type="button" id="clearAll" data-t="clearBacklog" hidden>Als Nächstes leeren</button><div class="statSub" id="sub-backlog"></div></div>
          <div class="group" id="list-backlog"></div>
        </section>
        <section class="col" data-col="later">
          <div class="stat"><div class="statLabel"><span data-t="later">Irgendwann</span></div><div class="statNum"><span id="num-later"></span><small id="unit-later"></small></div><button type="button" class="fold" id="foldLater" aria-controls="list-later"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9l6 6 6-6"/></svg></button><div class="statSub" id="sub-later"></div></div>
          <div class="group" id="list-later"></div>
        </section>
        <button type="button" class="histBtn" id="histBtn" data-t-title="doneListTitle" hidden><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5l4.5 4.5L19 7.5"/></svg><span data-t="doneList">Erledigt</span><b id="histCount"></b><svg class="chev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg></button>
      </div>
      <div class="bfoot"><button type="button" class="info keys" id="keysInfo" data-t-aria="keysAria" data-t-tip="keysTip">⌨</button><span id="selKeys" aria-live="polite"></span>
      </div>
    </div>
  </div>

  <!-- Done: simple list, tasks can be brought back -->
  <div class="overlay" id="histOv">
    <div class="panel">
      <div class="phead"><button type="button" class="xbtn" data-close data-t-aria="close" data-t-title="closeTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2 data-t="doneList">Erledigt</h2><button type="button" class="info" data-t-aria="info" data-t-tip="histTip">i</button></div>
      <div class="histList" id="histList"></div>
    </div>
  </div>

  <!-- Help: quick guide and keyboard shortcuts -->
  <div class="overlay" id="lockAsk">
    <div class="panel">
      <div class="phead"><button type="button" class="xbtn" data-close data-t-aria="close" data-t-title="closeTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2 id="lockAskT" data-t="lockAskT">Gerät wirklich sperren?</h2></div>
      <p id="lockAskB"></p>
      <div class="lockBtns"><button type="button" class="pill" data-close data-t="lockNo">Abbrechen</button><button type="button" class="pill" id="lockGo" data-t="lockGo">Sperren</button></div>
    </div>
  </div>

  <div class="overlay" id="helpOv">
    <div class="panel">
      <div class="phead"><button type="button" class="xbtn" data-close data-t-aria="close" data-t-title="closeTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2 data-t="help">Hilfe</h2></div>
      <div id="helpBody"></div>
    </div>
  </div>

  <!-- Settings -->
  <div class="overlay" id="setOv">
    <div class="panel">
      <div class="phead"><button type="button" class="xbtn" id="setBack" hidden data-t-aria="back" data-t-title="back"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M15 6l-6 6 6 6"/></svg></button><button type="button" class="xbtn" data-close data-t-aria="close" data-t-title="closeTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2 id="setTitle">Einstellungen</h2></div>
      <!-- Overview like in the iPhone settings: rows with icon and arrow lead to sub-pages -->
      <div class="sPage" data-page="main">
        <div class="card nav">
          <button type="button" class="nrow" id="helpOpen"><i class="nic" style="--c:#af52de" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="8.5"/><path d="M9.6 9.6a2.5 2.5 0 0 1 4.8.8c0 1.7-2.4 2-2.4 3.6"/><circle cx="12" cy="16.8" r=".6" fill="currentColor"/></svg></i><span class="nl" data-t="manual">Anleitung &amp; Kürzel</span><svg class="nchev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg></button>
        </div>
        <div class="card nav">
          <button type="button" class="nrow" data-go="look"><i class="nic" style="--c:#0a84ff" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="8"/><path d="M12 4a8 8 0 0 0 0 16z" fill="currentColor"/></svg></i><span class="nl" data-t="appearance">Aussehen</span><span class="nval" id="nvLook"></span><svg class="nchev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg></button>
          <button type="button" class="nrow" data-go="layout"><i class="nic" style="--c:#5e5ce6" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 7h9M17 7h3M4 17h3M11 17h9"/><circle cx="15" cy="7" r="2"/><circle cx="9" cy="17" r="2"/></svg></i><span class="nl" data-t="layoutSec">Anordnung &amp; Größe</span><svg class="nchev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg></button>
          <button type="button" class="nrow" data-go="timer"><i class="nic" style="--c:#ff6b2c" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="13" r="7"/><path d="M12 9.5V13l2.5 2M10 3h4"/></svg></i><span class="nl" data-t="navTimer">Timer</span><span class="nval" id="nvTimer"></span><svg class="nchev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg></button>
        </div>
        <div class="card nav">
          <button type="button" class="nrow" data-go="sync" id="navSync" hidden><i class="nic" style="--c:#30b158" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4.5 12a7.5 7.5 0 0 1 13-5.1M19.5 12a7.5 7.5 0 0 1-13 5.1"/><path d="M18 3.5v3.8h-3.8M6 20.5v-3.8h3.8"/></svg></i><span class="nl"><span data-t="syncSec">Sync</span><small class="nsub" data-t="syncSub"></small></span><span class="nval" id="nvSync"></span><svg class="nchev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg></button>
          <button type="button" class="nrow" data-go="move"><i class="nic" style="--c:#2aa5c4" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="7" y="3" width="10" height="18" rx="2.2"/><path d="M11 17.5h2"/></svg></i><span class="nl"><span data-t="moveSec">Auf anderem Gerät weitermachen</span><small class="nsub" data-t="moveNavSub"></small></span><svg class="nchev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg></button>
        </div>
        <div class="card nav">
          <button type="button" class="nrow" data-go="general"><i class="nic" style="--c:#8e8e93" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M12 3v2.5M12 18.5V21M3 12h2.5M18.5 12H21M5.6 5.6l1.8 1.8M16.6 16.6l1.8 1.8M5.6 18.4l1.8-1.8M16.6 7.4l1.8-1.8"/></svg></i><span class="nl" data-t="general">Allgemein</span><svg class="nchev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg></button>
        </div>
      </div>
      <div class="sPage" data-page="look" hidden>
        <section class="sec"><div class="secT" data-t="theme">Theme</div><div class="card"><div class="field"><div class="themes" id="themes"></div></div>
          <div id="ownRow" hidden><div class="line"><input type="text" id="ownName" maxlength="40" autocomplete="off" data-t-aria="ownNameLbl" data-t-ph="ownNameLbl"><button type="button" class="pill" id="ownDel" data-t="ownDel">Löschen</button></div></div></div></section>
        <div class="lookFor" id="lookFor"></div>
        <section class="sec"><div class="secT" data-t="modeLbl">Hell oder dunkel</div><div class="card"><div class="field"><div class="seg" id="modes"></div></div><div class="field" id="varRow" hidden><div class="fl" data-t="styleLbl">Stil</div><div class="seg" id="variants"></div></div></div></section>
        <section class="sec" id="hlRow"><div class="secT"><span data-t="highlight">Akzentfarbe</span><button type="button" class="info" data-t-aria="hlInfoAria" data-t-tip="hlTip">i</button></div><div class="card"><div class="field"><div class="hls" id="hls"></div></div></div></section>
        <section class="sec"><div class="secT" data-t="wallpaper">Wallpaper</div><div class="card"><div class="field"><div class="themes" id="wps"></div></div></div></section>
        <section class="sec"><div class="secT" data-t="font">Schriftart</div><div class="card"><div class="field"><div class="seg" id="fonts"></div></div></div></section>
        <section class="sec"><div class="secT"><span data-t="ownSec">Eigenes Theme</span><button type="button" class="info" data-t-aria="ownInfoAria" data-t-tip="ownTip">i</button></div><div class="card">
          <div class="line"><span data-t="ownLbl">Diese Anpassung behalten</span><button type="button" class="pill" id="ownSave">Speichern</button></div>
          <label class="line" id="ownSyncRow" hidden><span><span data-t="ownSyncLbl">Eigene Themes per Sync teilen</span> <button type="button" class="info" data-t-aria="ownSyncAria" data-t-tip="ownSyncTip">i</button></span><input type="checkbox" class="switch" id="ownSync"></label>
        </div></section>
      </div>
      <div class="sPage" data-page="layout" hidden>
        <section class="sec"><div class="secT" data-t="arrangeSec">Anordnung</div><div class="card">
          <label class="line" id="gridRow"><span><span data-t="gridLbl">Links ausrichten (Raster)</span> <button type="button" class="info" data-t-aria="gridInfoAria" data-t-tip="gridTip">i</button></span><input type="checkbox" class="switch" id="gridOn"></label>
          <label class="line"><span data-t="shapesLbl">Formen statt Symbole ● ▲ ■</span><input type="checkbox" class="switch" id="shapesOn"></label>
        </div></section>
        <section class="sec"><div class="secT" data-t="sizeSec">Größe</div><div class="card">
          <div class="field"><div class="fl"><span id="taskSizeL" data-t="taskSize">Größe der Aufgabe</span><output id="taskScaleOut" for="taskScale"></output></div><input type="range" id="taskScale" aria-labelledby="taskSizeL" min="60" max="250" step="5"></div>
          <div class="field"><div class="fl"><span id="btnSizeL" data-t="btnSize">Größe der Knöpfe</span><output id="btnScaleOut" for="btnScale"></output></div><input type="range" id="btnScale" aria-labelledby="btnSizeL" min="60" max="160" step="5"></div>
          <div class="field"><div class="fl"><span id="timerSizeL" data-t="timerSize">Größe des Timers</span><output id="timerScaleOut" for="timerScale"></output></div><input type="range" id="timerScale" aria-labelledby="timerSizeL" min="60" max="160" step="5"></div>
        </div></section>
      </div>
      <div class="sPage" data-page="timer" hidden>
      <section class="sec">
        <div class="secT"><span data-t="timerSec">Timer (Pomodoro)</span><button type="button" class="info" data-t-aria="timerInfoAria" data-t-tip="timerTip">i</button></div>
        <div class="card">
          <label class="line"><span data-t="timerShow">Timer über der Aufgabe anzeigen</span><input type="checkbox" class="switch" id="timerOn"></label>
          <label class="line" data-dep="timer"><span data-t="focus">Fokus</span><span class="num"><input type="number" id="focusMin" min="1" max="120" inputmode="numeric"> <span data-t="minShort">Min.</span></span></label>
          <label class="line" data-dep="timer"><span data-t="breakLbl">Pause</span><span class="num"><input type="number" id="breakMin" min="1" max="60" inputmode="numeric"> <span data-t="minShort">Min.</span></span></label>
          <label class="line" data-dep="timer" id="notifyRow"><span><span data-t="notifyLbl">Benachrichtigung, wenn die Zeit um ist</span><span class="flsub" id="notifyMsg" style="display:block;text-align:left;margin-top:2px"></span></span><input type="checkbox" class="switch" id="notifyOn"></label>
          <label class="line" data-dep="timer" id="awakeRow" hidden><span data-t="awakeLbl">Display anlassen, solange der Timer läuft</span><input type="checkbox" class="switch" id="awakeOn"></label>
        </div>
      </section>
      <section class="sec" id="lockSec" hidden>
        <div class="secT"><span data-t="lockSec">Sperre im Fokus</span><button type="button" class="info" data-t-aria="lockInfoAria" data-t-tip="lockTip">i</button></div>
        <div class="card">
          <div class="field" data-dep="timer"><div class="seg" id="lockModes" role="radiogroup" data-t-aria="lockSec"></div><div class="siteChips" id="siteChips" role="group" data-t-aria="siteChipsAria" hidden></div><form id="siteAdd" class="syncJoin siteAdd" hidden><input type="text" id="siteInput" data-t-ph="siteAddPh" data-t-aria="siteAddPh" autocomplete="off" autocapitalize="off" spellcheck="false" inputmode="url" maxlength="200"><button type="submit" class="pill" data-t="siteAddBtn">Hinzufügen</button></form></div>
          <div class="line" id="ownerRow" hidden><span><span data-t="ownerLbl">Sperre vom Gerät entfernen</span> <button type="button" class="info" data-t-aria="ownerInfoAria" data-t-tip="ownerTip">i</button></span><button type="button" class="pill" id="ownerOff" data-t="ownerOff">Entfernen</button></div>
        </div>
      </section>
      </div>
      <div class="sPage" data-page="sync" hidden>
      <section class="sec" id="syncSec" hidden>
        <div class="secT"><span data-t="syncSec">Sync</span><button type="button" class="info" data-t-aria="syncInfoAria" data-t-tip="syncTip">i</button></div>
        <div class="card">
          <div id="syncOff">
            <div class="line"><span><span data-t="syncLbl">Aufgaben auf allen Geräten</span><span class="flsub moveSub" data-t="syncHow"></span></span><button type="button" class="pill" id="syncStart" data-t="syncStart">Einschalten</button></div>
            <form id="syncJoin" class="syncJoin"><input type="text" id="syncInput" data-t-ph="syncPh" data-t-aria="syncPh" autocomplete="off" autocapitalize="off" spellcheck="false"><button type="submit" class="pill" data-t="syncJoin">Verbinden</button></form>
          </div>
          <div id="syncOn" hidden>
            <div class="syncBox"><div id="syncQr"></div><div><div class="flsub" data-t="syncScan">Mit dem anderen Gerät scannen</div><button type="button" id="syncCode" data-t-title="copyCode"></button><div id="syncState" class="flsub" role="status"></div></div></div>
            <div class="syncBtns"><button type="button" class="pill" id="syncCopy" data-t="copyLink">Link kopieren</button><button type="button" class="pill" id="syncNew" data-t="syncNew">Neuer Code</button><button type="button" class="pill" id="syncStop" data-t="syncStop">Ausschalten</button></div>
          </div>
        </div>
      </section>
      </div>
      <div class="sPage" data-page="move" hidden>
      <section class="sec">
        <div class="secT"><span data-t="moveSec">Auf anderem Gerät weitermachen</span><button type="button" class="info" data-t-aria="info" data-t-tip="moveTip">i</button></div>
        <div class="card">
          <div class="line"><span><span data-t="moveLbl">Aufgaben mitnehmen</span><span class="flsub moveSub" data-t="moveSub"></span></span><button type="button" class="pill" id="moveBtn" data-t="moveBtn" aria-expanded="false" aria-controls="movePanel">Übertragen</button></div>
          <div id="movePanel" hidden>
            <div class="syncBox"><div id="moveQr"></div><div class="flsub" id="moveHint" role="status"></div></div>
            <div class="moveRow"><button type="button" class="pill" id="moveShare" data-t="moveShare">Link senden</button><button type="button" class="pill" id="moveCopy" data-t="copyLink">Link kopieren</button></div>
            <button type="button" class="toSync" id="moveToSync" hidden><span data-t="moveToSync"></span><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg></button>
          </div>
        </div>
      </section>
      </div>
      <div class="sPage" data-page="general" hidden>
        <section class="sec"><div class="card"><div class="field"><div class="fl" data-t="language">Sprache</div><div class="seg" id="langs"></div></div></div></section>
        <section class="sec"><div class="card">
          <div class="line"><span data-t="version">Version</span><span class="flsub" id="appVer">–</span></div>
          <div id="updRow"><button type="button" class="pill" id="updBtn" data-t="checkUpdate">Nach Update suchen</button><span id="updMsg" role="status"></span></div>
        </div></section>
        <section class="sec"><div class="card">
          <div class="line"><span data-t="shareApp">App teilen</span><button type="button" class="pill" id="shareBtn" aria-haspopup="true" aria-expanded="false"><span id="shareIco" aria-hidden="true"></span><span data-t="share">Teilen</span></button></div>
          <div class="shareMenu" id="shareMenu" hidden>
            <button type="button" class="pill" id="shareCopy" data-t="copyLink">Link kopieren</button>
            <a class="pill" id="shareWa" target="_blank" rel="noopener">WhatsApp</a>
            <a class="pill" id="shareTg" target="_blank" rel="noopener">Telegram</a>
            <a class="pill" id="shareMail" data-t="email">E-Mail</a>
          </div>
        </div></section>
        <section class="sec"><div class="card"><div class="line"><span data-t="resetLbl">Alles zurücksetzen</span><button type="button" class="pill" id="resetBtn" data-t="resetBtn">Zurücksetzen</button></div></div></section>
      </div>
    </div>
  </div>

  <!-- Action menu of a task in the board (⋯ or right-click) -->
  <div id="rowMenu" role="menu" hidden></div>

  <!-- Undo -->
  <div id="upd" role="status" hidden><span data-t="updAvail">Neue Version verfügbar</span><button type="button" id="updReload" data-t="reload">Aktualisieren</button></div>
  <div id="lockV"><div id="lockT"></div><div id="lockBar"><i></i></div><div id="lockM"></div><button type="button" id="lockAdd">+ <span data-t="newTask">Neue Aufgabe</span></button></div>
  <div id="toast" role="status"><span id="toastMsg"></span><button type="button" id="undoBtn" data-t="undo">Rückgängig</button></div>

<script>
const KEY = 'startpage-v1';
const MINI = new URLSearchParams(location.search).has('mini');   // Browser extension popup (chrome/): only task, timer, new task
if (MINI) document.documentElement.classList.add('mini');

function load() {
  try { return JSON.parse(localStorage.getItem(KEY)) || {}; } catch { return {}; }
}
const FONTS = {
  'Theme':    null,                                       // uses the theme's font
  'Standard': '"Segoe UI", system-ui, -apple-system, sans-serif',
  'Schmal':   'Bahnschrift, "Arial Narrow", sans-serif',
  'Serif':    'Georgia, "Times New Roman", serif',
  'Elegant':  '"Palatino Linotype", Palatino, serif',
  'Mono':     'Consolas, "Courier New", monospace',
  'Grotesk':  '"Space Grotesk", "Segoe UI", sans-serif',
  'Fraunces': 'Fraunces, Georgia, serif',
  'Instrument': '"Instrument Serif", Georgia, serif',
  'Syne':     'Syne, "Segoe UI", sans-serif',
  'Basteleur': 'Basteleur, Georgia, serif'
};
const FONT_W = { Instrument: 400, Basteleur: 700, Syne: 700, Fraunces: 560, Grotesk: 600 };   // task font weight per font
const saved = load(), isNew = !Object.keys(saved).length;
// New users: Papier – light or dark, depending on the system setting
const defaultTheme = () => 'papier';   // Light or dark follows the device (Automatic)
let state = Object.assign({ colors: {}, history: [], now: [], backlog: [], later: [], doneText: null, timerOn: true, notify: true, awake: true, focusMin: 25, breakMin: 5, theme: defaultTheme(), lastDay: null, accents: null, taskScale: 100, spent: {}, notes: {}, boardTip: false, laterOpen: true, btnScale: 100, timerScale: 100, grid: false, shapes: false, lang: null, tour: isNew ? 0 : 3 }, saved);
if (isNew) state.v = 4;
// Clock, sizes and positions no longer exist – clean up old keys
['btnPos', 'bg', 'clock', 'taskSize', 'showClock', 'posClock', 'posTask', 'pos'].forEach(k => delete state[k]);
// older version had only a single current task 'current'
if (state.current && !state.now.includes(state.current)) state.now.unshift(state.current);
delete state.current;
// Version 2: anksbanks becomes the default – switch once, also for already saved data
if ((state.v || 0) < 2) { state.theme = 'anksbanks'; state.v = 2; }
// Version 3: font “Theme” becomes the default – anyone still on the old default font gets the theme font once
if ((state.v || 0) < 3) { if (state.font === 'Standard') state.font = 'Theme'; state.v = 3; }
// Version 4: Someday is expanded in the board by default
if (state.v < 4) { state.laterOpen = true; state.v = 4; }
state.timer = Object.assign({ mode: 'focus', running: false, endsAt: 0, left: null, task: null }, state.timer);
function save() {
  // Colours belong to the task text – clean up orphaned entries
  const all = new Set([...state.now, ...state.backlog, ...state.later, state.doneText]);
  Object.keys(state.colors).forEach(t => { if (!all.has(t)) delete state.colors[t]; });
  Object.keys(state.spent).forEach(t => { if (!all.has(t)) delete state.spent[t]; });   // focus time of open tasks
  Object.keys(state.notes).forEach(t => { if (!all.has(t)) delete state.notes[t]; });   // notes belong to the task text
  try { localStorage.setItem(KEY, JSON.stringify(state)); } catch {}
  window.syncSoon?.(); }

const $ = id => document.getElementById(id);

/* ---------- Language: German / English (start: browser language, switchable in the settings) ---------- */
const lang = state.lang === 'en' || state.lang === 'de' ? state.lang : ((navigator.language || 'de').toLowerCase().startsWith('de') ? 'de' : 'en');
const q = s => lang === 'de' ? `„${s}“` : `“${s}”`;   // quotation marks per language
const I18N = {
  de: {
    settings: 'Optionen', tabStart: 'Start', views: 'Ansichten', pickTheme: 'Wähle dein Aussehen', welcomeNext: 'Weiter', sizeTitle: 'Größe der Aufgabe', zenTitle: 'Ruhige Ansicht (F)', smaller: 'Kleiner', larger: 'Größer', focus: 'Fokus', reset: 'Zurücksetzen', resetTimer: 'Timer zurücksetzen',
    now: 'Jetzt', backlog: 'Als Nächstes', later: 'Irgendwann',
    doneBtn: 'Erledigt', doneTitle: 'Erledigt (Strg+Enter)', nextBtn: 'Nächste Aufgabe →', nextTitle: 'Nächste Aufgabe (Strg+Enter)',
    newTask: 'Neue Aufgabe', newTaskTitle: 'Neue Aufgabe (oder einfach lostippen)', board: 'Board',
    boardTitle: 'Alle Aufgaben: Jetzt, Als Nächstes, Irgendwann (Taste B)',
    close: 'Schließen', closeTitle: 'Schließen (Esc)', info: 'Info', addPh: 'Was steht an?', knownTasks: 'Bekannte Aufgaben',
    addMore: '+ Weitere', addMoreTitle: 'Hinzufügen und gleich die nächste eintippen (Shift+Enter)', add: 'Hinzufügen', addTitle: 'Hinzufügen (Enter)',
    doneList: 'Erledigt', doneListTitle: 'Erledigte Aufgaben',
    keysAria: 'Tastenkürzel',
    keysTip: 'Aufgabe anklicken oder ↑ ↓  auswählen\n⇧ + ↑ ↓  verschieben\nE  erledigen · F  als Fokus\n1–6  Farbe · 0  keine Farbe\nEnter  Menü · Entf  löschen\nN  neue Aufgabe\nZeilen lassen sich auch ziehen.',
    clearBacklog: 'Als Nächstes leeren', tip: 'Tipp', boardTipText: 'Tipp: Aufgaben lassen sich ziehen, um sie zu ordnen oder in einen anderen Abschnitt zu schieben. Angeklickt geht alles auch per Taste (⌨).', gotIt: 'Verstanden',
    histTip: 'Hier landen erledigte Aufgaben (die letzten 300).\nDie Minuten zeigen, wie lange der Fokus-Timer für die Aufgabe gelaufen ist.\n↺ holt eine Aufgabe zurück – ist „Jetzt“ leer, wird sie dein Fokus, sonst landet sie in „Als Nächstes“.',
    appearance: 'Aussehen', theme: 'Theme', highlight: 'Akzentfarbe', hlInfoAria: 'Info zur Akzentfarbe', hlCustom: 'Eigene Farbe',
    hlTip: 'Färbt deinen nächsten Schritt: den Knopf, der gerade dran ist, die FOKUS-Plakette und die Fortschrittslinie. Der erste Kreis ist die Farbe des Themes, der bunte am Ende öffnet den Farbwähler. Gilt nur für dieses Theme (hell und dunkel getrennt).',
    wallpaper: 'Wallpaper', wpNames: { none: 'Keins', verlauf: 'Verlauf', flecken: 'Flecken', wellen: 'Wellen', punkte: 'Punkte', ringe: 'Ringe', halbton: 'Halbton', kreuze: 'Kreuze' },
    upNext: 'Danach',
    lookFor: n => `Anpassen für ${n}`, ownSec: 'Eigenes Theme', ownLbl: 'Diese Anpassung als eigenes Theme', ownSave: 'Speichern', ownSaveCopy: 'Kopie speichern', ownName: n => n > 1 ? `Mein Theme ${n}` : 'Mein Theme', ownNameLbl: 'Name des Themes', ownDel: 'Löschen',
    ownSaved: x => `${q(x)} gespeichert`, ownGone: x => `${q(x)} gelöscht`, ownInfoAria: 'Info zu eigenen Themes', ownTip: 'Speichert Theme, Hell oder dunkel, Akzentfarbe, Wallpaper und Schrift als eigenes Theme. Es steht dann bei den Themes und lässt sich umbenennen, weiter anpassen oder löschen.',
    ownSyncLbl: 'Eigene Themes per Sync teilen', ownSyncAria: 'Info zum Teilen eigener Themes', ownSyncTip: 'Ist Sync eingeschaltet, erscheinen deine eigenen Themes auch auf deinen anderen Geräten (dort ebenfalls einschalten). Ohne Sync bleiben sie auf diesem Gerät.',
    boardTipTouch: 'Tipp: Aufgabe gedrückt halten und ziehen, um sie zu ordnen oder in einen anderen Abschnitt zu schieben.', noteShow: 'Notiz zeigen', noteHide: 'Notiz ausblenden', notePh: 'Notiz zur Aufgabe',
    syncSub: 'Aufgaben auf allen deinen Geräten', moveNavSub: 'Einmalig kopieren per QR-Code oder Link', syncHow: 'Ohne Konto, verschlüsselt. Danach den QR-Code mit dem anderen Gerät scannen.', moveToSync: 'Beide Geräte dauerhaft gleich halten: Sync',
    btnSize: 'Knöpfe', gridLbl: 'Links ausrichten (Raster)', gridInfoAria: 'Was macht Links ausrichten?', gridTip: 'Zentriert wirkt ruhig, alles liegt in der Mitte. Links ausgerichtet bringt Bewegung: der Blick läuft von links nach rechts zu den Knöpfen.', shapesLbl: 'Formen statt Symbole ● ▲ ■', timerSize: 'Timer', manual: 'So geht’s', open: 'Öffnen',
    helpHtml: (m, f, b) => '<ul class="hl">' +
      helpRow('done', 'Erledigt', m ? 'Fertig? Antippen. Die nächste Aufgabe rückt nach.' : 'Fertig? Klicken oder Strg + Enter. Die nächste rückt nach.') +
      helpRow('add', 'Neue Aufgabe', m ? 'Ist gerade nichts dran, wird sie sofort dein Fokus.' : 'Oder einfach lostippen. Ist nichts dran, wird sie dein Fokus.') +
      helpRow('play', 'Timer', `${f} Min. Fokus, dann ${b} Min. Pause. ${m ? 'Zeit antippen' : 'Klick auf die Zeit'} ändert sie.`) +
      helpRow('step', 'Farbiger Knopf', 'Zeigt immer den nächsten Schritt.') +
      helpRow('board', 'Board', 'Jetzt (bis zu 3, die 1 ist dein Fokus), Als Nächstes, Irgendwann. ' + (m ? 'Gedrückt halten und ziehen ordnet.' : 'Zeilen ziehen ordnet, B öffnet es.')) +
      helpRow('zen', 'Ruhige Ansicht', m ? 'Knopf mit den vier Ecken oben rechts: nur noch die Aufgabe. Tippen neben die Aufgabe holt alles zurück.' : 'Knopf mit den vier Ecken oben rechts (oder F): nur noch die Aufgabe. Klick neben die Aufgabe holt alles zurück.') +
      helpRow('size', 'Größe', m ? 'Aa oben rechts oder mit zwei Fingern zoomen.' : 'Aa oben rechts oder Strg + Mausrad.') +
      helpRow('edit', 'Ändern', (m ? 'Aufgabe antippen.' : 'Aufgabe anklicken.') + ' ⋯ im Board: verschieben, Farbe, löschen.') + '</ul>' +
      (m ? '' : '<details><summary>Tastenkürzel</summary><table><tr><td>Tippen</td><td>Neue Aufgabe</td></tr><tr><td><kbd>Strg</kbd> + <kbd>Enter</kbd></td><td>Erledigt / Weiter</td></tr><tr><td><kbd>Leertaste</kbd></td><td>Timer starten / anhalten</td></tr><tr><td><kbd>B</kbd></td><td>Board</td></tr><tr><td><kbd>F</kbd></td><td>Ruhige Ansicht</td></tr><tr><td><kbd>Enter</kbd> / <kbd>F2</kbd></td><td>Aufgabe bearbeiten</td></tr><tr><td><kbd>⇧</kbd> + <kbd>Enter</kbd></td><td>Hinzufügen, Feld bleibt offen</td></tr><tr><td><kbd>Esc</kbd></td><td>Schließen</td></tr></table><h3>Board</h3><table><tr><td>Klick / <kbd>↑</kbd> <kbd>↓</kbd></td><td>Auswählen</td></tr><tr><td><kbd>⇧</kbd> + <kbd>↑</kbd> <kbd>↓</kbd></td><td>Verschieben</td></tr><tr><td><kbd>E</kbd> · <kbd>F</kbd></td><td>Erledigt · Als Fokus</td></tr><tr><td><kbd>1</kbd>–<kbd>6</kbd> · <kbd>0</kbd></td><td>Farbe · keine</td></tr><tr><td><kbd>Enter</kbd> · <kbd>Entf</kbd></td><td>Menü · Löschen</td></tr><tr><td><kbd>N</kbd></td><td>Neue Aufgabe</td></tr></table></details>'),
    syncSec: 'Sync', syncInfoAria: 'Info zum Sync', syncLbl: 'Aufgaben auf allen Geräten', syncStart: 'Einschalten', syncPh: 'Code vom anderen Gerät', syncJoin: 'Verbinden',
    syncScan: 'Mit dem anderen Gerät scannen', syncNew: 'Neuer Code', syncStop: 'Ausschalten', syncOffline: 'Offline – wird später synchronisiert', syncNewer: 'Ein anderes Gerät hat eine neuere Mono-Version. Bitte Mono aktualisieren, bis dahin wird nur gelesen.', syncConnecting: 'Verbinde …',
    syncOkNow: 'Synchronisiert', syncOkAgo: m => `Synchronisiert · vor ${m} Min.`,
    syncTip: 'Deine Aufgaben auf allen Geräten: QR-Code mit dem Handy scannen oder den Code am anderen Gerät eingeben.\nEnde-zu-Ende verschlüsselt – der Code bleibt auf deinen Geräten, der Server sieht nur unlesbare Daten. Kein Konto, keine E-Mail.\nWer den Code hat, sieht deine Aufgaben. „Neuer Code“ macht den alten ungültig.\nDer Timer läuft auf allen Geräten gemeinsam. Theme und Größen bleiben pro Gerät, eigene Themes auf Wunsch (Aussehen → Eigenes Theme).',
    font: 'Schriftart', taskSize: 'Aufgabe', sizeToast: n => `Größe der Aufgabe: ${n} %`, timerSec: 'Timer (Pomodoro)', timerInfoAria: 'Info zum Timer',
    timerTip: 'Nach der Fokuszeit ertönt ein kurzes Signal (bist du in einem anderen Tab oder Fenster, kommt zusätzlich eine Benachrichtigung) und die Pause ist bereit – starten tust du sie selbst. Solange der Timer läuft, bleibt das Display an (abschaltbar). Ein Tipp neben die Aufgabe (oder F) blendet alles außer der Aufgabe aus und holt es wieder zurück. Im Fokus passiert das nach 30 Sekunden ohne Eingabe von selbst.',
    timerShow: 'Timer über der Aufgabe anzeigen', tEditTitle: 'Dauer ändern', timerSwitch: 'Timer', timerTurnOn: 'Timer einschalten', focusLen: 'Fokus in Minuten', breakLen: 'Pause in Minuten', breakLbl: 'Pause', minShort: 'Min.',
    lockSec: 'Sperre im Fokus', lockOff: 'Aus', lockSites: 'Ablenkende Seiten', lockDevice: 'Ganzes Gerät', lockInfoAria: 'Was machen die Sperren?', lockTip: 'Ablenkende Seiten: Solange die Fokuszeit läuft, sind YouTube, Twitch, Netflix, Prime Video, Instagram, TikTok, X und Reddit gesperrt – in allen Browsern und Apps. Alles andere geht normal, du kannst am Gerät weiterarbeiten. Gilt für jeden Fokus. Ganzes Gerät: nur Aufgabe und Minuten, keine anderen Apps, kein Internet, kein Ausschalten. Gilt nur für den nächsten Fokus, Play fragt vorher nach. Anhalten hebt keine Sperre auf. Beim ersten Mal fragt das Gerät einmal nach der Erlaubnis. Welche Seiten gesperrt werden, wählst du darunter: hervorgehoben = gesperrt. Eigene Seiten trägst du darunter ein, × nimmt sie wieder raus.', siteChipsAria: 'Gesperrte Seiten', siteAddPh: 'Seite, z. B. spiegel.de', siteAddBtn: 'Hinzufügen', siteBad: 'Das ist keine Adresse wie spiegel.de', siteMax: 'Mehr eigene Seiten gehen nicht', siteGone: d => `${d} wird nicht mehr gesperrt`, siteDelAria: d => `${d} nicht mehr sperren`, blockOk: t => `Ablenkende Seiten gesperrt bis ${t}`, blockFail: 'Seiten-Sperre läuft nicht – ohne Erlaubnis geht es nicht. Beim nächsten Fokus fragt das Gerät noch mal.',
    lockAskT: 'Gerät wirklich sperren?', lockAskB: n => `${n} Min. nur Fokus. Bis die Zeit um ist, geht nichts anderes – kein Anhalten, kein Abbrechen, keine anderen Apps, kein Internet.`, lockGo: 'Sperren', lockNo: 'Abbrechen',
    ownerLbl: 'Sperre vom Gerät entfernen', ownerInfoAria: 'Was macht Sperre entfernen?', ownerTip: 'Hebt die Einrichtung als Geräteinhaber auf. Danach sperrt Mono nicht mehr ganz und lässt sich normal deinstallieren. Für die echte Sperre muss sie wieder per Kabel eingerichtet werden.', ownerOff: 'Entfernen', ownerDone: 'Sperre vom Gerät entfernt', notifyLbl: 'Benachrichtigung, wenn die Zeit um ist', awakeLbl: 'Display anlassen, solange der Timer läuft',
    app: 'App', language: 'Sprache', version: 'Version', checkUpdate: 'Nach Update suchen', shareApp: 'App teilen', moveSec: 'Auf anderem Gerät weitermachen', moveLbl: 'Aufgaben auf ein anderes Gerät kopieren', moveSub: 'Einmalig per QR-Code oder Link', moveBtn: 'Übertragen', moveShare: 'Link senden',
    moveTip: 'So nimmst du deine Aufgaben mit, zum Beispiel vom Laptop aufs Handy:\n1. Hier auf „Übertragen“ tippen.\n2. Den QR-Code mit der Kamera des anderen Geräts scannen oder dir den Link schicken.\n3. Den Link dort öffnen. Die Aufgaben ersetzen die Liste auf dem anderen Gerät, Rückgängig ist möglich.\nDas ist eine einmalige Kopie ohne Konto. Die Aufgaben stehen nur im Link. Sollen beide Geräte dauerhaft gleich bleiben, nimm Sync.',
    moveScan: '1. Mit der Kamera des anderen Geräts scannen.\n2. Link öffnen. Fertig.', moveTooBig: 'Für einen QR-Code sind es zu viele Aufgaben. Nimm „Link senden“.',
    takeDone: n => `${n} Aufgaben übernommen`, takeBad: 'Der Link ist unvollständig – bitte nochmal senden.', welcomeTxt: 'Eine Aufgabe nach der anderen.', welcomeGo: 'Los geht’s', share: 'Teilen', copyLink: 'Link kopieren', copyCode: 'Code kopieren', selSaid: (t, c, n, of) => `${q(t)} ausgewählt, ${c}, ${n} von ${of}.`, syncSafari: 'Mono vom Home-Bildschirm? Code kopieren und dort unter Sync einfügen.', noteAdd: '+ Notiz', noteLbl: 'Notiz', noteHas: 'Hat eine Notiz', noteDel: 'Notiz löschen', noteGone: 'Notiz gelöscht', copied: '✓ Kopiert', email: 'E-Mail', shareText: 'Eine Aufgabe nach der anderen:', updAvail: 'Neue Version verfügbar', reload: 'Aktualisieren', undo: 'Rückgängig',
    fontNames: { Theme: 'Theme', Standard: 'Standard', Schmal: 'Schmal', Serif: 'Serif', Elegant: 'Elegant', Mono: 'Mono' },
    modeLbl: 'Hell oder dunkel', styleLbl: 'Stil', variantNames: { light: 'Hell', dark: 'Dunkel', auto: 'Automatisch', raster: 'Raster', quadrat: 'Quadrat', stijl: 'Stijl' },
    themeNames: { anksbanks: 'anksbanks', nord: 'Nord', papier: 'Papier', dracula: 'Dracula', catppuccin: 'Catppuccin', bauhaus: 'Bauhaus', kiosk: 'Kiosk', taktik: 'Taktik', standard: 'Standard', raster: 'Raster', quadrat: 'Quadrat', stijl: 'Stijl' },
    hlNames: { none: 'Farbe des Themes' },
    colorNames: { red: 'Rot', orange: 'Orange', yellow: 'Gelb', green: 'Grün', blue: 'Blau', purple: 'Lila' },
    pausing: 'Innehalten', taskDone: 'Aufgabe erledigt', clickToEdit: 'Klicken zum Bearbeiten',
    miniOpen: 'In Mono öffnen',
    nothingFocus: 'Nichts im Fokus.', nothing: 'Nichts zu tun. Leg eine neue Aufgabe an.', pullNext: x => `Weiter mit ${q(x)} →`,
    tour1: 'Hier legst du Aufgaben an. Oder tipp einfach los, die erste wird sofort dein Fokus.', tour1m: 'Hier legst du Aufgaben an. Die erste wird sofort dein Fokus.',
    tour2: 'Im Board siehst du alle Aufgaben: Jetzt, Als Nächstes und Irgendwann. Dort ordnest du sie per Ziehen. Taste B öffnet es.', tour2m: 'Im Board siehst du alle Aufgaben: Jetzt, Als Nächstes und Irgendwann. Gedrückt halten und ziehen ordnet sie.',
    tour3: (f, b) => `Deine Aufgabe läuft. Der Timer gibt dir ${f} Minuten Fokus und danach ${b} Minuten Pause. Klick auf die Zeit, um sie zu ändern.`, tour3m: (f, b) => `Deine Aufgabe läuft. Der Timer gibt dir ${f} Minuten Fokus und danach ${b} Minuten Pause. Tipp auf die Zeit, um sie zu ändern.`,
    layoutSec: 'Anordnung & Größe', arrangeSec: 'Anordnung', sizeSec: 'Größe', navTimer: 'Timer', general: 'Allgemein', back: 'Zurück', valOn: 'An', valOff: 'Aus', setShort: 'Optionen', newShort: 'Neu', resetLbl: 'Alles zurücksetzen', resetBtn: 'Zurücksetzen', resetSure: 'Wirklich?', resetDone: 'Alles zurückgesetzt',
    tourNext: 'Weiter', tourDone: 'Los geht’s', tourSkip: 'Überspringen', tourAdd: 'Aufgabe anlegen', tourBoard: 'Board ansehen',
    toastDone: x => `${q(x)} erledigt`, today: 'heute', yesterday: 'gestern', locale: 'de-DE',
    lt1: '< 1 Min.', mins: m => `${m} Min.`, hours: h => `${h} Std.`,
    histEmpty: 'Noch nichts erledigt.', durTitle: 'Fokuszeit · erledigt', durSoFar: 'Fokuszeit bisher', restore: 'Wieder aktivieren', restoreAria: x => `${q(x)} wieder aktivieren`,
    restored: x => `${q(x)} zurückgeholt`, isFocus: x => `${q(x)} ist jetzt dein Fokus`, backInBacklog: x => `${q(x)} zurück in ${q('Als Nächstes')}`,
    alertFocusEnd: n => `Fokuszeit vorbei – Zeit für ${n} Min. Pause.`, alertBreakEnd: 'Pause vorbei – weiter geht’s.',
    notifFocusTitle: 'Fokuszeit vorbei', notifBreakTitle: 'Pause vorbei',
    notifFocusBody: (x, n) => `${q(x)} – Zeit für ${n} Min. Pause.`, notifBreakBody: x => `Weiter mit ${q(x)}.`,
    notifyBlocked: 'Im Browser blockiert – über das Symbol links in der Adressleiste erlauben.', notifyAsk: 'Der Browser fragt beim nächsten Timer-Start.',
    breakTitle: 'Pause', breakMode: 'Pause', hold: 'Anhalten', resume: 'Weiter', startFocus: 'Fokuszeit starten', startBreak: 'Pause starten',
    skipFocus: 'Fokuszeit überspringen – zur Pause', skipBreak: 'Pause überspringen – weiter mit Fokus',
emptyNow: 'Leer. Zieh eine Aufgabe aus „Als Nächstes“ hierher.',
emptyBacklog: 'Leer. Neue Aufgaben legst du mit + an.',
emptyLater: 'Leer – zieh Aufgaben hierher, die warten können.',
    task1: 'Aufgabe', tasksN: 'Aufgaben',
    kDone: 'erledigen', kFocus: 'Fokus', kArrow: '⇧ + ↑↓', kMove: 'verschieben', kColor: 'Farbe', kMenu: 'Menü', kDel: 'Entf', kDelete: 'löschen',
    focusTagTitle: 'Steht auf der Startseite', actions: 'Aktionen', actionsFor: x => `Aktionen für ${q(x)}`, doneFor: x => `${q(x)} erledigen`, chkTitle: 'Erledigt',
    mDone: '✓ Erledigt', mSetFocus: 'Als Fokus setzen', mMoveTo: c => `Nach ${c} verschieben`, mColor: 'Farbe', mColorAria: c => `Farbe: ${c}`, mNoColor: 'Keine Farbe', mDelete: 'Löschen',
    deleted: x => `${q(x)} gelöscht`, bumped: x => `${q(x)} rückt nach ${q('Als Nächstes')}`, pauseSkip: 'Überspringen', pauseSkipTitle: 'Pause überspringen (Strg+Enter)', mUp: 'Nach oben', mDown: 'Nach unten',
    help: 'So geht’s', foldShow: 'Aufklappen', foldHide: 'Einklappen',
    newDay: 'Neuer Tag. Was bleibt, was kann weg, was kommt später?',
    addHint: 'Ist „Jetzt“ leer, wird die neue Aufgabe dein Fokus und der Timer startet – sonst landet sie in „Als Nächstes“.',
    addHintTouch: '„+ Weitere“ fügt hinzu und lässt das Feld offen für die nächste.', addHintKeys: 'Enter = hinzufügen, Shift+Enter = noch eine, Esc = schließen.',
    dup: (x, c) => `${q(x)} steht schon in ${q(c)}.`, addedFocus: x => `✓ ${q(x)} ist jetzt dein Fokus.`, addedBacklog: x => `✓ ${q(x)} in ${q('Als Nächstes')} notiert.`,
    notedBacklog: x => `${q(x)} in ${q('Als Nächstes')} notiert`, cleared: n => `Als Nächstes geleert (${n})`,
    local: 'lokal', onlineOnly: 'Nur in der Online-Version.', searching: 'Suche …', noConn: 'Keine Verbindung.', loadingNew: 'Neue Version wird geladen …', latest: 'Du hast die neueste Version.'
  },
  en: {
    settings: 'Settings', tabStart: 'Home', views: 'Views', pickTheme: 'Pick your look', welcomeNext: 'Continue', sizeTitle: 'Task size', zenTitle: 'Calm view (F)', smaller: 'Smaller', larger: 'Larger', focus: 'Focus', reset: 'Reset', resetTimer: 'Reset timer',
    now: 'Now', backlog: 'Next', later: 'Someday',
    doneBtn: 'Done', doneTitle: 'Done (Ctrl+Enter)', nextBtn: 'Next task →', nextTitle: 'Next task (Ctrl+Enter)',
    newTask: 'New task', newTaskTitle: 'New task (or just start typing)', board: 'Board',
    boardTitle: 'All tasks: Now, Next, Someday (key B)',
    close: 'Close', closeTitle: 'Close (Esc)', info: 'Info', addPh: 'What needs doing?', knownTasks: 'Known tasks',
    addMore: '+ Another', addMoreTitle: 'Add and type the next one right away (Shift+Enter)', add: 'Add', addTitle: 'Add (Enter)',
    doneList: 'Done', doneListTitle: 'Completed tasks',
    keysAria: 'Keyboard shortcuts',
    keysTip: 'Click a task or use ↑ ↓  to select\n⇧ + ↑ ↓  move\nE  done · F  set as focus\n1–6  color · 0  no color\nEnter  menu · Del  delete\nN  new task\nYou can also drag rows.',
    clearBacklog: 'Clear Next', tip: 'Tip', boardTipText: 'Tip: drag tasks to sort them or move them to another section. Click one and everything also works with the keyboard (⌨).', gotIt: 'Got it',
    histTip: 'Completed tasks end up here (the last 300).\nThe minutes show how long the focus timer ran for the task.\n↺ brings a task back – if “Now” is empty it becomes your focus, otherwise it goes to “Next”.',
    appearance: 'Appearance', theme: 'Theme', highlight: 'Accent color', hlInfoAria: 'About the accent color', hlCustom: 'Custom color',
    hlTip: 'Colors your next step: the button that is up next, the FOCUS badge and the progress line. The first circle is the theme’s own color, the rainbow one at the end opens a color picker. Applies to this theme only (light and dark separately).',
    wallpaper: 'Wallpaper', wpNames: { none: 'None', verlauf: 'Gradient', flecken: 'Blobs', wellen: 'Waves', punkte: 'Dots', ringe: 'Rings', halbton: 'Halftone', kreuze: 'Crosses' },
    upNext: 'Up next',
    lookFor: n => `Customize ${n}`, ownSec: 'Your own theme', ownLbl: 'Keep this customization as a theme', ownSave: 'Save', ownSaveCopy: 'Save a copy', ownName: n => n > 1 ? `My theme ${n}` : 'My theme', ownNameLbl: 'Theme name', ownDel: 'Delete',
    ownSaved: x => `${q(x)} saved`, ownGone: x => `${q(x)} deleted`, ownInfoAria: 'About your own themes', ownTip: 'Saves theme, light or dark, accent color, wallpaper and font as your own theme. It then appears with the themes and can be renamed, adjusted further or deleted.',
    ownSyncLbl: 'Share your themes via Sync', ownSyncAria: 'About sharing your themes', ownSyncTip: 'With Sync turned on, your own themes also appear on your other devices (turn this on there too). Without Sync they stay on this device.',
    boardTipTouch: 'Tip: press and hold a task, then drag it to sort it or move it to another section.', noteShow: 'Show note', noteHide: 'Hide note', notePh: 'Note for this task',
    syncSub: 'Your tasks on all your devices', moveNavSub: 'One-time copy via QR code or link', syncHow: 'No account, encrypted. Then scan the QR code with your other device.', moveToSync: 'Keep both devices in step: Sync',
    btnSize: 'Buttons', gridLbl: 'Align left (grid)', gridInfoAria: 'What does align left do?', gridTip: 'Centered feels calm, everything sits in the middle. Left-aligned adds movement: the eye travels from left to right towards the buttons.', shapesLbl: 'Shapes instead of icons ● ▲ ■', timerSize: 'Timer', manual: 'How it works', open: 'Open',
    helpHtml: (m, f, b) => '<ul class="hl">' +
      helpRow('done', 'Done', m ? 'Finished? Tap it. The next task moves up.' : 'Finished? Click or press Ctrl + Enter. The next one moves up.') +
      helpRow('add', 'New task', m ? 'If nothing is on, it becomes your focus right away.' : 'Or just start typing. If nothing is on, it becomes your focus.') +
      helpRow('play', 'Timer', `${f} min focus, then a ${b} min break. ${m ? 'Tap' : 'Click'} the time to change it.`) +
      helpRow('step', 'Colored button', 'Always shows the next step.') +
      helpRow('board', 'Board', 'Now (up to 3, no. 1 is your focus), Next, Someday. ' + (m ? 'Press, hold and drag to sort.' : 'Drag rows to sort, B opens it.')) +
      helpRow('zen', 'Calm view', m ? 'Four-corners button at the top right: just the task. Tap next to the task to bring everything back.' : 'Four-corners button at the top right (or press F): just the task. Click next to the task to bring everything back.') +
      helpRow('size', 'Size', m ? 'Aa at the top right, or pinch with two fingers.' : 'Aa at the top right, or Ctrl + mouse wheel.') +
      helpRow('edit', 'Edit', (m ? 'Tap the task.' : 'Click the task.') + ' ⋯ on the board: move, color, delete.') + '</ul>' +
      (m ? '' : '<details><summary>Keyboard shortcuts</summary><table><tr><td>Type</td><td>New task</td></tr><tr><td><kbd>Ctrl</kbd> + <kbd>Enter</kbd></td><td>Done / Continue</td></tr><tr><td><kbd>Space</kbd></td><td>Start / pause timer</td></tr><tr><td><kbd>B</kbd></td><td>Board</td></tr><tr><td><kbd>F</kbd></td><td>Calm view</td></tr><tr><td><kbd>Enter</kbd> / <kbd>F2</kbd></td><td>Edit task</td></tr><tr><td><kbd>⇧</kbd> + <kbd>Enter</kbd></td><td>Add, keep field open</td></tr><tr><td><kbd>Esc</kbd></td><td>Close</td></tr></table><h3>Board</h3><table><tr><td>Click / <kbd>↑</kbd> <kbd>↓</kbd></td><td>Select</td></tr><tr><td><kbd>⇧</kbd> + <kbd>↑</kbd> <kbd>↓</kbd></td><td>Move</td></tr><tr><td><kbd>E</kbd> · <kbd>F</kbd></td><td>Done · Set focus</td></tr><tr><td><kbd>1</kbd>–<kbd>6</kbd> · <kbd>0</kbd></td><td>Color · none</td></tr><tr><td><kbd>Enter</kbd> · <kbd>Del</kbd></td><td>Menu · Delete</td></tr><tr><td><kbd>N</kbd></td><td>New task</td></tr></table></details>'),
    syncSec: 'Sync', syncInfoAria: 'About sync', syncLbl: 'Tasks on all your devices', syncStart: 'Turn on', syncPh: 'Code from your other device', syncJoin: 'Connect',
    syncScan: 'Scan with your other device', syncNew: 'New code', syncStop: 'Turn off', syncOffline: 'Offline – will sync later', syncNewer: 'Another device runs a newer Mono. Please update Mono; until then it only reads.', syncConnecting: 'Connecting …',
    syncOkNow: 'Synced', syncOkAgo: m => `Synced · ${m} min ago`,
    syncTip: 'Your tasks on all your devices: scan the QR code with your phone or enter the code on the other device.\nEnd-to-end encrypted – the code stays on your devices, the server only sees unreadable data. No account, no email.\nAnyone with the code can see your tasks. “New code” makes the old one invalid.\nThe timer runs on all devices together. Theme and sizes stay per device, your own themes if you like (Appearance → Your own theme).',
    font: 'Font', taskSize: 'Task', sizeToast: n => `Task size: ${n} %`, timerSec: 'Timer (Pomodoro)', timerInfoAria: 'About the timer',
    timerTip: 'When focus time is up you hear a short signal (if you are in another tab or window, you also get a notification) and the break is ready – you start it yourself. While the timer runs, the screen stays on (can be turned off). Tap next to the task (or press F) to hide everything except the task, and again to bring it back. During focus this happens by itself after 30 seconds without input.',
    timerShow: 'Show timer above the task', tEditTitle: 'Change duration', timerSwitch: 'Timer', timerTurnOn: 'Turn timer on', focusLen: 'Focus in minutes', breakLen: 'Break in minutes', breakLbl: 'Break', minShort: 'min',
    lockSec: 'Lock during focus', lockOff: 'Off', lockSites: 'Distracting sites', lockDevice: 'Whole device', lockInfoAria: 'What do the locks do?', lockTip: 'Distracting sites: while focus time runs, YouTube, Twitch, Netflix, Prime Video, Instagram, TikTok, X and Reddit are blocked – in every browser and app. Everything else works, you can keep working on the device. Applies to every focus. Whole device: just the task and minutes, no other apps, no internet, no power off. Applies to the next focus only, Play asks first. Pausing never lifts a lock. The first time, the device asks for permission once. Pick the sites to block below: highlighted = blocked. Add your own sites below that, × takes them out again.', siteChipsAria: 'Blocked sites', siteAddPh: 'Site, e.g. example.com', siteAddBtn: 'Add', siteBad: 'That is not an address like example.com', siteMax: 'No more own sites possible', siteGone: d => `${d} is no longer blocked`, siteDelAria: d => `Stop blocking ${d}`, blockOk: t => `Distracting sites blocked until ${t}`, blockFail: 'Site block is not running – it needs your permission. The device will ask again next focus.',
    lockAskT: 'Really lock the device?', lockAskB: n => `${n} min of focus only. Until time is up nothing else works – no pause, no cancel, no other apps, no internet.`, lockGo: 'Lock', lockNo: 'Cancel',
    ownerLbl: 'Remove lock from device', ownerInfoAria: 'What does remove lock do?', ownerTip: 'Removes the device owner setup. Mono then no longer fully locks the phone and can be uninstalled normally. For the real lock it has to be set up again via cable.', ownerOff: 'Remove', ownerDone: 'Lock removed from device', notifyLbl: 'Notify me when time is up', awakeLbl: 'Keep the screen on while the timer runs',
    app: 'App', language: 'Language', version: 'Version', checkUpdate: 'Check for updates', shareApp: 'Share app', moveSec: 'Continue on another device', moveLbl: 'Copy your tasks to another device', moveSub: 'One-time, via QR code or link', moveBtn: 'Transfer', moveShare: 'Send link',
    moveTip: 'Take your tasks along, for example from your laptop to your phone:\n1. Tap “Transfer” here.\n2. Scan the QR code with the other device’s camera or send yourself the link.\n3. Open the link there. The tasks replace the list on that device, with undo.\nThis is a one-time copy without an account. The tasks live only in the link. To keep both devices in step, use Sync.',
    moveScan: '1. Scan with the other device’s camera.\n2. Open the link. Done.', moveTooBig: 'Too many tasks for a QR code. Use “Send link”.',
    takeDone: n => `${n} tasks taken over`, takeBad: 'The link is incomplete – please send it again.', welcomeTxt: 'One task at a time.', welcomeGo: 'Let’s go', share: 'Share', copyLink: 'Copy link', copyCode: 'Copy code', selSaid: (t, c, n, of) => `${q(t)} selected, ${c}, ${n} of ${of}.`, syncSafari: 'Using Mono from your Home Screen? Copy the code and paste it there under Sync.', noteAdd: '+ Note', noteLbl: 'Note', noteHas: 'Has a note', noteDel: 'Delete note', noteGone: 'Note deleted', copied: '✓ Copied', email: 'Email', shareText: 'One task at a time:', updAvail: 'New version available', reload: 'Reload', undo: 'Undo',
    fontNames: { Theme: 'Theme', Standard: 'Default', Schmal: 'Narrow', Serif: 'Serif', Elegant: 'Elegant', Mono: 'Mono' },
    modeLbl: 'Light or dark', styleLbl: 'Style', variantNames: { light: 'Light', dark: 'Dark', auto: 'Auto', raster: 'Grid', quadrat: 'Square', stijl: 'Stijl' },
    themeNames: { anksbanks: 'anksbanks', nord: 'Nord', papier: 'Paper', dracula: 'Dracula', catppuccin: 'Catppuccin', bauhaus: 'Bauhaus', kiosk: 'Kiosk', taktik: 'Tactical', standard: 'Slate', raster: 'Grid', quadrat: 'Square', stijl: 'Stijl' },
    hlNames: { none: 'Theme color' },
    colorNames: { red: 'Red', orange: 'Orange', yellow: 'Yellow', green: 'Green', blue: 'Blue', purple: 'Purple' },
    pausing: 'Take a breath', taskDone: 'Task done', clickToEdit: 'Click to edit',
    miniOpen: 'Open in Mono',
    nothingFocus: 'Nothing in focus.', nothing: 'Nothing to do. Add a new task.', pullNext: x => `Continue with ${q(x)} →`,
    tour1: 'Add tasks here. Or just start typing, the first one becomes your focus right away.', tour1m: 'Add tasks here. The first one becomes your focus right away.',
    tour2: 'The board shows all your tasks: Now, Next and Someday. Drag them to sort. Press B to open it.', tour2m: 'The board shows all your tasks: Now, Next and Someday. Press, hold and drag to sort them.',
    tour3: (f, b) => `Your task is running. The timer gives you ${f} minutes of focus, then a ${b}-minute break. Click the time to change it.`, tour3m: (f, b) => `Your task is running. The timer gives you ${f} minutes of focus, then a ${b}-minute break. Tap the time to change it.`,
    layoutSec: 'Layout & size', arrangeSec: 'Layout', sizeSec: 'Size', navTimer: 'Timer', general: 'General', back: 'Back', valOn: 'On', valOff: 'Off', setShort: 'Settings', newShort: 'New', resetLbl: 'Reset everything', resetBtn: 'Reset', resetSure: 'Sure?', resetDone: 'Everything was reset',
    tourNext: 'Next', tourDone: 'Let’s go', tourSkip: 'Skip', tourAdd: 'Add a task', tourBoard: 'Show board',
    toastDone: x => `${q(x)} done`, today: 'today', yesterday: 'yesterday', locale: 'en-GB',
    lt1: '< 1 min', mins: m => `${m} min`, hours: h => `${h} h`,
    histEmpty: 'Nothing done yet.', durTitle: 'Focus time · completed', durSoFar: 'Focus time so far', restore: 'Restore', restoreAria: x => `Restore ${q(x)}`,
    restored: x => `${q(x)} restored`, isFocus: x => `${q(x)} is now your focus`, backInBacklog: x => `${q(x)} back in ${q('Next')}`,
    alertFocusEnd: n => `Focus time’s up – take a ${n}-minute break.`, alertBreakEnd: 'Break’s over – let’s go.',
    notifFocusTitle: 'Focus time’s up', notifBreakTitle: 'Break’s over',
    notifFocusBody: (x, n) => `${q(x)} – take a ${n}-minute break.`, notifBreakBody: x => `Back to ${q(x)}.`,
    notifyBlocked: 'Blocked in the browser – allow it via the icon left of the address bar.', notifyAsk: 'The browser will ask the next time the timer starts.',
    breakTitle: 'Break', breakMode: 'Break', hold: 'Pause', resume: 'Resume', startFocus: 'Start focus', startBreak: 'Start break',
    skipFocus: 'Skip focus – go to break', skipBreak: 'Skip break – back to focus',
emptyNow: 'Empty. Drag a task here from “Next”.',
emptyBacklog: 'Empty. Add new tasks with +.',
emptyLater: 'Empty – drag tasks here that can wait.',
    task1: 'task', tasksN: 'tasks',
    kDone: 'done', kFocus: 'focus', kArrow: '⇧ + ↑↓', kMove: 'move', kColor: 'color', kMenu: 'menu', kDel: 'Del', kDelete: 'delete',
    focusTagTitle: 'Shown on the start page', actions: 'Actions', actionsFor: x => `Actions for ${q(x)}`, doneFor: x => `Mark ${q(x)} as done`, chkTitle: 'Done',
    mDone: '✓ Done', mSetFocus: 'Set as focus', mMoveTo: c => `Move to ${c}`, mColor: 'Color', mColorAria: c => `Color: ${c}`, mNoColor: 'No color', mDelete: 'Delete',
    deleted: x => `${q(x)} deleted`, bumped: x => `${q(x)} moved to ${q('Next')}`, pauseSkip: 'Skip', pauseSkipTitle: 'Skip the break (Ctrl+Enter)', mUp: 'Move up', mDown: 'Move down',
    help: 'How it works', foldShow: 'Show', foldHide: 'Hide',
    newDay: 'New day. What stays, what goes, what can wait?',
    addHint: 'If “Now” is empty, the new task becomes your focus and the timer starts – otherwise it goes to “Next”.',
    addHintTouch: '“+ Another” adds it and keeps the field open for the next one.', addHintKeys: 'Enter = add, Shift+Enter = add another, Esc = close.',
    dup: (x, c) => `${q(x)} is already in ${q(c)}.`, addedFocus: x => `✓ ${q(x)} is now your focus.`, addedBacklog: x => `✓ ${q(x)} added to ${q('Next')}.`,
    notedBacklog: x => `${q(x)} added to ${q('Next')}`, cleared: n => `Next cleared (${n})`,
    local: 'local', onlineOnly: 'Only in the online version.', searching: 'Checking …', noConn: 'No connection.', loadingNew: 'Loading new version …', latest: 'You’re up to date.'
  }
};
// get a text; functions are passed the values (e.g. task text)
// Help “How it works”: one line per topic – icon, keyword, one short sentence
const HELP_ICO = {
  done: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5l4.5 4.5L19 7.5"/></svg>',
  add: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>',
  play: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M8 5.5v13a1 1 0 0 0 1.5.86l10.4-6.5a1 1 0 0 0 0-1.72L9.5 4.64A1 1 0 0 0 8 5.5z"/></svg>',
  step: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14M13 6l6 6-6 6"/></svg>',
  board: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="3.5" y="4" width="4.5" height="16" rx="1.2"/><rect x="9.75" y="4" width="4.5" height="11" rx="1.2"/><rect x="16" y="4" width="4.5" height="7" rx="1.2"/></svg>',
  zen: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M4 9V4h5M20 9V4h-5M4 15v5h5M20 15v5h-5"/></svg>',
  size: '<span style="font-size:12px">A</span><span style="font-size:18px">A</span>',
  edit: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M4 20h4L19 9l-4-4L4 16z"/><path d="M13.5 6.5l4 4"/></svg>'
};
const helpRow = (ico, t, d) => `<li><i class="hi${ico === 'step' ? ' step' : ''}" aria-hidden="true">${HELP_ICO[ico]}</i><div><b>${t}</b><span>${d}</span></div></li>`;
function tr(key, ...a) { const v = I18N[lang][key] ?? I18N.de[key] ?? key; return typeof v === 'function' ? v(...a) : v; }
// Fixed texts in the HTML: data-t (text), data-t-title, data-t-aria, data-t-tip, data-t-ph
function applyStaticTexts() {
  document.documentElement.lang = lang;
  document.querySelectorAll('[data-t]').forEach(el => { el.textContent = tr(el.dataset.t); });
  document.querySelectorAll('[data-t-title]').forEach(el => { el.title = tr(el.dataset.tTitle); });
  document.querySelectorAll('[data-t-aria]').forEach(el => { el.setAttribute('aria-label', tr(el.dataset.tAria)); });
  document.querySelectorAll('[data-t-tip]').forEach(el => { el.dataset.tip = tr(el.dataset.tTip); el.setAttribute('aria-description', el.dataset.tip); });
  document.querySelectorAll('[data-t-ph]').forEach(el => { el.placeholder = tr(el.dataset.tPh); });
}
applyStaticTexts();
[['de', 'Deutsch'], ['en', 'English']].forEach(([code, name]) => {
  const b = document.createElement('button'); b.textContent = name; b.lang = code;
  if (code === lang) b.className = 'active';
  b.onclick = () => { if (code === lang) return; state.lang = code; save(); location.reload(); };
  $('langs').appendChild(b);
});
const today = () => new Date().toLocaleDateString('sv-SE'); // YYYY-MM-DD

/* ---------- Tick every second: day change and timer ---------- */
function tick() {
  checkNewDay();
  renderTimer();
  tickBoardDur();
}

/* ---------- Themes ---------- */
const hexA = (h, a) => { const n = parseInt(h.slice(1), 16); return `rgba(${n >> 16},${(n >> 8) & 255},${n & 255},${a})`; };
// t: bg, fg, panel (dialogs), tint/tint2 (surfaces), line, muted, accent (main action), accent2 (navigation/focus), danger
function mkTheme(name, t) {
  return {
    name, dots: [t.bg, t.tint2, t.accent2 || t.fg, t.accent || t.muted],
    vars: {
      '--bg': t.bg, '--fg': t.fg, '--muted': t.muted || hexA(t.fg, .6), '--line': t.line || hexA(t.fg, .16),
      '--card': t.tint, '--tint': t.tint, '--tint2': t.tint2, '--panel': t.panel || t.bg,
      '--accent': t.accent || t.tint2, '--accent-fg': t.accentFg || t.fg,
      '--accent2': t.accent2 || t.tint2, '--accent2-fg': t.accent2Fg || t.fg, '--danger': t.danger || '#e0705c'
    },
    accent: !!t.accent, style: t.style || '', display: t.display || null
  };
}
const THEMES = {
  // Papier (light/dark): off-white or near black, hairlines, small corners, no accent colours
  papier: mkTheme('Papier', { style: 'papier', display: 'Grotesk', bg: '#fafaf9', fg: '#0a0a0a', muted: '#6b6b6b', line: '#e5e5e5', panel: '#ffffff', tint: '#ffffff', tint2: '#f2f2f0',
    accent: '#0a0a0a', accentFg: '#fafaf9', accent2: '#0a0a0a', accent2Fg: '#fafaf9', danger: '#b42318' }),
  papierDunkel: mkTheme('Papier dunkel', { style: 'papier', display: 'Grotesk', bg: '#0a0a0a', fg: '#fafaf9', muted: '#a1a1a1', line: '#262626', panel: '#141414', tint: '#141414', tint2: '#1f1f1f',
    accent: '#fafaf9', accentFg: '#0a0a0a', accent2: '#fafaf9', accent2Fg: '#0a0a0a', danger: '#f97066' }),
  // Kiosk: light grey like an old desktop, grey buttons with emoji, one loud accent colour (selectable)
  kiosk: mkTheme('Kiosk', { style: 'kiosk', display: 'Instrument', bg: '#f1f1f1', fg: '#111111', muted: '#5e5e5e', line: '#d9d9d9', panel: '#f7f7f7', tint: '#ffffff', tint2: '#e3e3e3',
    accent: '#e3e3e3', accentFg: '#111111', accent2: '#55f23e', accent2Fg: '#111111', danger: '#c8321e' }),
  // Taktik: deep black, khaki and olive, square, viewfinder corners
  taktik: mkTheme('Taktik', { style: 'taktik', display: 'Syne', bg: '#000000', fg: '#f2f2ee', muted: '#a3a39a', line: '#2e2e2a', panel: '#0a0a0a', tint: '#111110', tint2: '#1c1c19',
    accent: '#c8bf8a', accentFg: '#0a0a0a', accent2: '#8a8650', accent2Fg: '#0a0a0a', danger: '#e5484d' }),
  anksbanks: mkTheme('anksbanks', { bg: '#c7ebe1', fg: '#3b3550', muted: 'rgba(59,53,80,.78)', line: 'rgba(59,53,80,.14)', panel: '#e3f5ef',
    tint: 'rgba(255,255,255,.55)', tint2: '#ffffff', accent: '#e1e65a', accentFg: '#3b3550', accent2: '#cbb6ee', accent2Fg: '#3b3550', danger: '#c4513e' }),
  // Standard: dark slate, accent Mono blue (like the start screen and info page)
  standard: mkTheme('Standard', { bg: '#1f2a30', fg: '#f3f1ea', panel: '#1f2a30', tint: 'rgba(255,255,255,.06)', tint2: 'rgba(255,255,255,.14)', accent: '#6d93ff', accentFg: '#0e1014', accent2: '#6d93ff', accent2Fg: '#0e1014' }),
  // colours per draculatheme.com/spec
  dracula: mkTheme('Dracula', { bg: '#282A36', fg: '#F8F8F2', line: '#44475A', panel: '#21222C', tint: '#343746', tint2: '#424450',
    accent: '#50FA7B', accentFg: '#282A36', accent2: '#BD93F9', accent2Fg: '#282A36', danger: '#FF5555' }),
  alucard: mkTheme('Alucard', { bg: '#FFFBEB', fg: '#1F1F1F', line: '#CFCFDE', panel: '#EFEDDC', tint: '#FFFBEB', tint2: '#DEDCCF',
    accent: '#14710A', accentFg: '#FFFBEB', accent2: '#644AC9', accent2Fg: '#FFFBEB', danger: '#CB3A2A' }),
  mocha: mkTheme('Catppuccin Mocha', { bg: '#1e1e2e', fg: '#cdd6f4', muted: '#a6adc8', line: '#45475a', panel: '#181825', tint: '#313244', tint2: '#45475a',
    accent: '#a6e3a1', accentFg: '#1e1e2e', accent2: '#cba6f7', accent2Fg: '#1e1e2e', danger: '#f38ba8' }),
  latte: mkTheme('Catppuccin Latte', { bg: '#eff1f5', fg: '#4c4f69', muted: '#6c6f85', line: '#ccd0da', panel: '#e6e9ef', tint: '#eff1f5', tint2: '#ccd0da',
    accent: '#40a02b', accentFg: '#1e1e2e', accent2: '#8839ef', accent2Fg: '#eff1f5', danger: '#d20f39' }),
  // Raster: New Typography – off-white, black, one red, asymmetric left
  raster: mkTheme('Raster', { style: 'raster', display: 'Grotesk', bg: '#fafaf8', fg: '#111111', muted: '#6b6b6b', line: '#deded8', panel: '#fafaf8', tint: '#ffffff', tint2: '#efefea',
    accent: '#d6402b', accentFg: '#ffffff', accent2: '#d6402b', accent2Fg: '#ffffff', danger: '#b42318' }),
  // Quadrat: Suprematism – white, black, one red, diagonal progress
  quadrat: mkTheme('Quadrat', { style: 'quadrat', display: 'Grotesk', bg: '#ffffff', fg: '#111111', muted: '#595959', line: '#ececec', panel: '#ffffff', tint: '#ffffff', tint2: '#f2f2f2',
    accent: '#d6402b', accentFg: '#ffffff', accent2: '#d6402b', accent2Fg: '#ffffff', danger: '#b42318' }),
  // Stijl: De Stijl – white, black bars, red, yellow, blue
  stijl: mkTheme('Stijl', { style: 'stijl', display: 'Grotesk', bg: '#ffffff', fg: '#111111', muted: '#555555', line: '#e2e2e2', panel: '#ffffff', tint: '#ffffff', tint2: '#f1f1f1',
    accent: '#d62f22', accentFg: '#ffffff', accent2: '#d62f22', accent2Fg: '#ffffff', danger: '#b42318' }),
  nord: mkTheme('Nord', { bg: '#2e3440', fg: '#eceff4', muted: 'rgba(216,222,233,.7)', line: '#4c566a', panel: '#3b4252', tint: '#434c5e', tint2: '#4c566a',
    accent: '#a3be8c', accentFg: '#2e3440', accent2: '#88c0d0', accent2Fg: '#2e3440', danger: '#eba3a9' }),
  // Counterparts so every theme can be light and dark (matching the device's light/dark mode)
  kioskDunkel: mkTheme('Kiosk dunkel', { style: 'kiosk', display: 'Instrument', bg: '#1b1b1b', fg: '#f1f1f1', muted: '#a3a3a3', line: '#333333', panel: '#232323', tint: '#2a2a2a', tint2: '#333333',
    accent: '#333333', accentFg: '#f1f1f1', accent2: '#55f23e', accent2Fg: '#111111', danger: '#ff6b57' }),
  taktikHell: mkTheme('Taktik hell', { style: 'taktik', display: 'Syne', bg: '#ecebe4', fg: '#141412', muted: '#5b5a52', line: '#cfcdc0', panel: '#f5f4ee', tint: '#e2e0d6', tint2: '#d6d4c8',
    accent: '#6e6a3c', accentFg: '#fafaf9', accent2: '#c8bf8a', accent2Fg: '#0a0a0a', danger: '#c4282d' }),
  anksDunkel: mkTheme('anksbanks dunkel', { style: 'anks', bg: '#16211e', fg: '#e3f5ef', muted: 'rgba(227,245,239,.72)', line: 'rgba(227,245,239,.14)', panel: '#1e2b27',
    tint: 'rgba(255,255,255,.06)', tint2: '#2a3a35', accent: '#e1e65a', accentFg: '#16211e', accent2: '#cbb6ee', accent2Fg: '#16211e', danger: '#ff8a75' }),
  standardHell: mkTheme('Standard hell', { bg: '#eef1f2', fg: '#1f2a30', panel: '#ffffff', tint: 'rgba(31,42,48,.05)', tint2: 'rgba(31,42,48,.12)', accent: '#2457e6', accentFg: '#ffffff', accent2: '#2457e6', accent2Fg: '#ffffff' }),
  nordHell: mkTheme('Nord hell', { bg: '#eceff4', fg: '#2e3440', muted: '#4c566a', line: '#d8dee9', panel: '#e5e9f0', tint: '#e5e9f0', tint2: '#d8dee9',
    accent: '#5e81ac', accentFg: '#eceff4', accent2: '#5e81ac', accent2Fg: '#eceff4', danger: '#bf616a' }),
  rasterDunkel: mkTheme('Raster dunkel', { style: 'raster', display: 'Grotesk', bg: '#111111', fg: '#f2f2ee', muted: '#a3a3a0', line: '#2c2c2a', panel: '#111111', tint: '#1a1a1a', tint2: '#242422',
    accent: '#e2553f', accentFg: '#ffffff', accent2: '#e2553f', accent2Fg: '#ffffff', danger: '#ff7a6b' }),
  quadratDunkel: mkTheme('Quadrat dunkel', { style: 'quadrat', display: 'Grotesk', bg: '#0e0e0e', fg: '#f2f2f2', muted: '#a6a6a6', line: '#262626', panel: '#0e0e0e', tint: '#161616', tint2: '#1f1f1f',
    accent: '#e2553f', accentFg: '#ffffff', accent2: '#e2553f', accent2Fg: '#ffffff', danger: '#ff7a6b' }),
  stijlDunkel: mkTheme('Stijl dunkel', { style: 'stijl', display: 'Grotesk', bg: '#121212', fg: '#f2f2f2', muted: '#aaaaaa', line: '#2a2a2a', panel: '#121212', tint: '#1a1a1a', tint2: '#222222',
    accent: '#e0402f', accentFg: '#ffffff', accent2: '#e0402f', accent2Fg: '#ffffff', danger: '#ff7a6b' })
};
THEMES.anksbanks.style = 'anks';
// One tile per theme with a light and a dark variant. Bauhaus additionally has three styles.
// Every theme can be customised (light/dark, accent colour, wallpaper, font) – the choice applies to that theme only.
// Custom themes (state.custom) are saved customisations: base theme + style + own choices, optionally synced to all devices.
const TILES = {
  papier:     { light: 'papier', dark: 'papierDunkel' },
  kiosk:      { light: 'kiosk', dark: 'kioskDunkel' },
  taktik:     { light: 'taktikHell', dark: 'taktik' },
  anksbanks:  { light: 'anksbanks', dark: 'anksDunkel' },
  standard:   { light: 'standardHell', dark: 'standard' },
  dracula:    { light: 'alucard', dark: 'dracula' },
  catppuccin: { light: 'latte', dark: 'mocha' },
  bauhaus:    { styles: { raster: { light: 'raster', dark: 'rasterDunkel' }, quadrat: { light: 'quadrat', dark: 'quadratDunkel' }, stijl: { light: 'stijl', dark: 'stijlDunkel' } } },
  nord:       { light: 'nordHell', dark: 'nord' }
};
const pairsOf = tile => TILES[tile].styles ? Object.values(TILES[tile].styles) : [TILES[tile]];
const famOf = id => Object.keys(TILES).find(t => pairsOf(t).some(p => p.light === id || p.dark === id));
const sysDark = matchMedia('(prefers-color-scheme: dark)');
const MODES = ['light', 'dark', 'auto'];
if (!Array.isArray(state.custom)) state.custom = [];
if (!Array.isArray(state.customDel)) state.customDel = [];
const customOf = tile => state.custom.find(c => c.id === tile);
const baseOf = tile => customOf(tile)?.base || tile;                       // tile the colours come from
const tileOk = tile => !!TILES[baseOf(tile)];
// A theme's customisation: whatever wasn't chosen comes from lookBase (earlier choice shared by all themes)
const lookDef = () => ({ mode: state.lookBase?.mode || 'auto', wallpaper: state.lookBase?.wallpaper ?? null, font: state.lookBase?.font || 'Theme' });
function lookOf(tile = state.theme) { const c = customOf(tile); return Object.assign(lookDef(), c ? c.look : state.looks?.[tile]); }
function setLook(k, v) {
  const c = customOf(state.theme);
  if (c) { c.look = { ...c.look, [k]: v }; c.at = Date.now(); }
  else (state.looks[state.theme] ||= {})[k] = v;
  save(); applyTheme();
}
const accentsOf = (tile = state.theme) => { const c = customOf(tile); return c ? (c.accents ||= {}) : state.accents; };
const curMode = (tile = state.theme) => { const m = lookOf(tile).mode; return m === 'auto' ? (sysDark.matches ? 'dark' : 'light') : m; };
function styleOf(tile) {
  const c = customOf(tile), s = TILES[baseOf(tile)].styles, v = c ? c.variant : state.variants[tile];
  return s ? (s[v] ? v : Object.keys(s)[0]) : null;
}
// Concrete theme behind a tile (without argument: the selected one)
function themeId(tile = state.theme) {
  const t = TILES[baseOf(tile)]; if (!t) return tile;
  return (t.styles ? t.styles[styleOf(tile)] : t)[curMode(tile)];
}
const tileName = tile => customOf(tile)?.name || tr('themeNames')[tile] || THEMES[themeId(tile)]?.name || tile;
// Map old choices (e.g. “Papier dunkel”, “Alucard”, “Quadrat”) to tile + style + light/dark
if (!state.variants) state.variants = {};
if (!state.looks) {
  if (!MODES.includes(state.mode)) {
    const id = state.theme, tile = famOf(id) || (TILES[id] ? id : null), old = state.variants[tile];
    if (isNew) state.mode = 'auto';
    else if (old === 'auto' || old === 'light' || old === 'dark') state.mode = old;   // Papier, Dracula, Catppuccin already had light/dark
    else if (THEMES[id]) state.mode = readableOn(THEMES[id].vars['--bg']) !== '#0a0a0a' ? 'dark' : 'light';   // look stays as before
    else state.mode = 'light';   // Bauhaus only existed in light
    if (tile && TILES[tile].styles && THEMES[id] && !TILES[tile].styles[old]) state.variants[tile] = Object.keys(TILES[tile].styles).find(k => Object.values(TILES[tile].styles[k]).includes(id));
    if (tile) state.theme = tile;
  }
  // From round 4 on, choices are per theme: the previous shared choice becomes the default for all
  state.lookBase = { mode: state.mode, wallpaper: state.wallpaper === 'formen' ? 'ringe' : (state.wallpaper ?? null), font: state.font || 'Theme' };
  state.looks = {};
  delete state.mode; delete state.wallpaper; delete state.font;
}
// Glut and Atelier no longer exist → Papier
if (!tileOk(state.theme)) state.theme = famOf(state.theme) || 'papier';
sysDark.addEventListener('change', () => { if (lookOf().mode === 'auto') applyTheme(); });
function segBtn(box, label, on, fn) {
  const b = document.createElement('button'); b.type = 'button'; b.textContent = label;
  if (on) b.className = 'active';
  b.setAttribute('aria-pressed', String(on));
  b.onclick = fn; box.appendChild(b);
}
function renderVariants() {
  // Light / Dark / Automatic – per theme (settings and start screen)
  const mode = lookOf().mode;
  ['modes', 'wModes'].forEach(id => {
    const mbox = $(id); mbox.innerHTML = '';
    MODES.forEach(k => segBtn(mbox, tr('variantNames')[k], k === mode, () => setLook('mode', k)));
  });
  // style (Bauhaus only)
  const t = TILES[baseOf(state.theme)], box = $('variants');
  $('varRow').hidden = !t?.styles; box.innerHTML = '';
  if (!t?.styles) return;
  const cur = styleOf(state.theme), c = customOf(state.theme);
  Object.keys(t.styles).forEach(k => segBtn(box, tr('variantNames')[k], k === cur, () => {
    if (c) { c.variant = k; c.at = Date.now(); } else state.variants[state.theme] = k;
    save(); applyTheme();
  }));
}
function applyTheme() {
  if (!tileOk(state.theme)) state.theme = famOf(state.theme) || 'papier';
  const id = themeId(), th = THEMES[id], s = document.documentElement.style;
  document.body.dataset.theme = id;
  document.body.dataset.style = th.style;
  if (th.accent) document.body.dataset.accent = ''; else delete document.body.dataset.accent;
  Object.entries(th.vars).forEach(([k, v]) => s.setProperty(k, v));
  // Custom accent colour per theme (colour of the next step) – overrides the theme colour
  const ac = accentFor(id);
  if (ac) accentVars(id).forEach(k => { s.setProperty(k, ac); s.setProperty(k + '-fg', readableOn(ac)); });
  const tc = document.querySelector('meta[name=theme-color]');   // colour of the browser bar on phones
  if (tc) tc.content = th.vars['--bg'];
  try { window.MonoAndroid?.bar(th.vars['--bg']); } catch {}   // Android app: bars in the theme colour
  renderThemes();
  renderVariants();
  renderHighlights();
  renderWallpapers();
  renderCustom();
  if (typeof applyLayout === 'function') applyLayout();
  if (typeof FONT_W !== 'undefined' && document.querySelector('#fonts button')) applyFont();
}
// Wallpaper: none or one of the patterns (pure CSS, colours come from the theme)
const WALLPAPERS = ['verlauf', 'flecken', 'wellen', 'punkte', 'ringe', 'halbton', 'kreuze'];
function renderWallpapers() {
  const cur = lookOf().wallpaper, wp = WALLPAPERS.includes(cur) ? cur : null, box = $('wps');
  if (wp) document.body.dataset.wp = wp; else delete document.body.dataset.wp;
  box.innerHTML = '';
  [null, ...WALLPAPERS].forEach(key => {
    const b = document.createElement('button'); b.type = 'button';
    b.className = 'themeTile wpt' + (wp === key ? ' active' : '');
    b.setAttribute('aria-pressed', String(wp === key));
    b.innerHTML = `<span class="sw">${key ? `<span class="wpp" data-wp="${key}"></span>` : ''}</span>`;
    const nm = document.createElement('span'); nm.className = 'nm'; nm.textContent = tr('wpNames')[key || 'none']; b.appendChild(nm);
    b.onclick = () => setLook('wallpaper', key);
    box.appendChild(b);
  });
}
// Accent colour: a separate choice per theme (accents[concrete theme] = '#rrggbb'), null = the theme's colour.
// Papier: muted tones, lighter for dark Papier
const PAPIER_COLORS = { light: ['#9b7fd4', '#8f1d2c', '#e6c229', '#4f7a52', '#2f5fd0'], dark: ['#c4b0f0', '#e0707f', '#f5e36b', '#9cc49a', '#86a8f0'] };
// Kiosk: loud
const KIOSK_COLORS = ['#55f23e', '#f05a28', '#8b5cf6', '#ff4fa3', '#2a63f2'];
// All others: strong primary colours, slightly lighter for dark themes
const ACCENT_COLORS = { light: ['#c93a26', '#ea7a1a', '#d9a400', '#2f8f46', '#2457e6', '#7c4ddb', '#d63a83'],
                        dark:  ['#ff6b57', '#ffa04d', '#f5d547', '#5fd37a', '#6d93ff', '#b392ff', '#ff7ab8'] };
// Carry over old settings (highlight for Papier, colour for Kiosk)
if (!state.accents) {
  state.accents = {};
  const oldHl = ['flieder', 'dunkelrot', 'hellgelb', 'salbei', 'blau'].indexOf(state.highlight);
  if (oldHl >= 0) { state.accents.papier = PAPIER_COLORS.light[oldHl]; state.accents.papierDunkel = PAPIER_COLORS.dark[oldHl]; }
  const oldK = ['gruen', 'orange', 'lila', 'pink', 'blau'].indexOf(state.kioskColor);
  if (oldK > 0) state.accents.kiosk = KIOSK_COLORS[oldK];
  delete state.highlight; delete state.kioskColor;
}
const isHex = c => /^#[0-9a-f]{6}$/i.test(c || '');
const accentFor = (id, tile = state.theme) => { const a = accentsOf(tile)[id]; return isHex(a) ? a : null; };
// Which theme variables carry the colour of the next step
function accentVars(id) {
  const th = THEMES[id];
  if (th.style === 'papier' || th.style === 'kiosk') return ['--accent2'];
  return th.vars['--accent'] === th.vars['--accent2'] ? ['--accent', '--accent2'] : ['--accent'];
}
const isDarkTheme = id => readableOn(THEMES[id].vars['--bg']) !== '#0a0a0a';
function accentPresets(id) {
  const th = THEMES[id], dark = isDarkTheme(id);
  const list = th.style === 'papier' ? PAPIER_COLORS[dark ? 'dark' : 'light'] : th.style === 'kiosk' ? KIOSK_COLORS.slice(1) : ACCENT_COLORS[dark ? 'dark' : 'light'];
  const def = th.vars[accentVars(id)[0]].toLowerCase();
  return list.filter(c => c.toLowerCase() !== def);
}
// Text on the colour: black or white – whichever has more contrast
function readableOn(hex) {
  const n = parseInt(hex.slice(1), 16), l = [n >> 16, (n >> 8) & 255, n & 255]
    .map(v => { v /= 255; return v <= .03928 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4; })
    .reduce((s, v, i) => s + v * [.2126, .7152, .0722][i], 0);
  return (l + .05) / .053 >= 1.005 / (l + .05) ? '#0a0a0a' : '#fafaf9';
}
function setAccent(c) {
  accentsOf()[themeId()] = c;
  const cu = customOf(state.theme); if (cu) cu.at = Date.now();
  save(); applyTheme();
}
function renderHighlights() {
  const id = themeId(), th = THEMES[id], box = $('hls');
  box.innerHTML = '';
  const cur = accentFor(id), presets = accentPresets(id);
  // First circle: the theme's colour, then suggestions, custom colour at the end
  [null, ...presets].forEach(c => {
    const b = document.createElement('button'); b.type = 'button';
    const name = c ? c.toUpperCase() : tr('hlNames').none;
    b.title = name; b.setAttribute('aria-label', tr('highlight') + ': ' + name);
    b.style.background = c || th.vars[accentVars(id)[0]];
    const on = (cur || null) === c;
    b.classList.toggle('on', on); b.setAttribute('aria-pressed', String(on));
    b.onclick = () => setAccent(c);
    box.appendChild(b);
  });
  const own = cur && !presets.includes(cur);   // custom colour chosen
  const lab = document.createElement('label'); lab.className = 'hlCustom' + (own ? ' on' : '');
  lab.title = tr('hlCustom');
  if (own) lab.style.background = cur;
  const inp = document.createElement('input'); inp.type = 'color'; inp.setAttribute('aria-label', tr('hlCustom'));
  inp.value = cur || th.vars[accentVars(id)[0]].slice(0, 7);
  inp.oninput = () => {   // live preview while dragging in the colour picker
    lab.style.background = inp.value;
    accentVars(id).forEach(k => { document.documentElement.style.setProperty(k, inp.value); document.documentElement.style.setProperty(k + '-fg', readableOn(inp.value)); });
  };
  inp.onchange = () => setAccent(inp.value.toLowerCase());
  lab.appendChild(inp); box.appendChild(lab);
}
function renderThemes() {
  // One tile per theme – variants (light/dark, style) share one. Then the custom themes.
  // Same tiles in the settings and on the start screen (there without custom themes)
  ['themes', 'wThemes'].forEach(boxId => {
  const box = $(boxId), had = box.contains(document.activeElement) && document.activeElement.dataset.tile; box.innerHTML = '';
  [...Object.keys(TILES), ...(boxId === 'themes' ? state.custom.map(c => c.id) : [])].forEach(tile => {
    const id = themeId(tile), th = THEMES[id];
    const b = document.createElement('button'); b.type = 'button';
    b.className = 'themeTile' + (state.theme === tile ? ' active' : '') + (customOf(tile) ? ' own' : '');
    const v = { ...th.vars }, ac = accentFor(id, tile);   // Mini preview: background, text and both accent colours (with own choice)
    if (ac) accentVars(id).forEach(k => { v[k] = ac; });
    const wp = lookOf(tile).wallpaper;
    b.innerHTML = `<span class="sw" style="background:${v['--bg']};color:${v['--fg']};--accent2:${v['--accent2']};--fg:${v['--fg']}">${WALLPAPERS.includes(wp) ? `<span class="wpp" data-wp="${wp}"></span>` : ''}<b>Aa</b><i style="background:${v['--accent2']}"></i><i style="background:${v['--accent']}"></i></span>`;
    const nm = document.createElement('span'); nm.className = 'nm'; nm.textContent = tileName(tile); b.appendChild(nm);
    b.dataset.tile = tile; b.setAttribute('aria-pressed', String(state.theme === tile));
    b.onclick = () => { state.theme = tile; save(); applyTheme(); };
    box.appendChild(b);
    if (had === tile) b.focus({ preventScroll: true, focusVisible: !touch });   // Keyboard: focus stays on the selected tile
  });
  });
  $('lookFor').textContent = tr('lookFor', tileName(state.theme));
}
/* ---------- Custom themes: save the current customisation, rename, delete, share via sync ---------- */
function renderCustom() {
  const c = customOf(state.theme);
  $('ownRow').hidden = !c;
  if (c && document.activeElement !== $('ownName')) $('ownName').value = c.name;
  $('ownSave').textContent = tr(c ? 'ownSaveCopy' : 'ownSave');
  $('ownSyncRow').hidden = !SYNC_URL;
  $('ownSync').checked = !!state.syncThemes;
}
$('ownSave').onclick = () => {
  const n = state.custom.length + 1, base = baseOf(state.theme), from = themeId();
  const pair = TILES[base].styles ? TILES[base].styles[styleOf(state.theme)] : TILES[base], acc = {};
  [pair.light, pair.dark].forEach(id => { const a = accentFor(id); if (a) acc[id] = a; });
  const c = { id: 'c' + Date.now().toString(36) + Math.random().toString(36).slice(2, 6), name: tr('ownName', n), base, variant: styleOf(state.theme), look: { ...lookOf() }, accents: acc, at: Date.now() };
  state.custom.push(c); state.theme = c.id; save(); applyTheme();
  infoToast(tr('ownSaved', c.name));
  if (from) setTimeout(() => $('ownName').focus({ preventScroll: true }), 50);
};
$('ownName').oninput = () => { const c = customOf(state.theme); if (!c) return; c.name = $('ownName').value.slice(0, 40) || tr('ownName', 1); c.at = Date.now(); save(); renderThemes(); renderSetNav(); };
$('ownName').onblur = () => renderCustom();
$('ownDel').onclick = () => {
  const c = customOf(state.theme); if (!c) return;
  undoSnap = null;
  const snap = JSON.stringify({ custom: state.custom, customDel: state.customDel, theme: state.theme });
  state.custom = state.custom.filter(x => x !== c); state.customDel.push(c.id); state.theme = c.base;
  save(); applyTheme();
  toastWith(tr('ownGone', c.name), tr('undo'), () => { Object.assign(state, JSON.parse(snap)); save(); applyTheme(); hideToast(); }, 7000);
};
$('ownSync').onchange = e => { state.syncThemes = e.target.checked; save(); };
$('ownSyncRow').querySelector('.info').onclick = e => e.preventDefault();   // i in the label: don't flip the switch
// Sync: merge both devices' custom themes – per theme the newer change wins, deleted ones stay deleted
function mergeThemes(a = [], b = [], del = []) {
  const out = new Map();
  [...a, ...b].forEach(c => { if (!c?.id || del.includes(c.id) || !TILES[c.base]) return; const o = out.get(c.id); if (!o || (c.at || 0) > (o.at || 0)) out.set(c.id, c); });
  return [...out.values()].sort((x, y) => x.id.localeCompare(y.id));
}

/* ---------- Font (per theme) ---------- */
function applyFont() {
  let name = lookOf().font;
  if (!(name in FONTS)) name = 'Theme';
  const key = name === 'Theme' ? (THEMES[themeId()]?.display || 'Standard') : name, s = document.documentElement.style;
  document.body.style.fontFamily = name === 'Theme' ? FONTS.Standard : FONTS[name];   // Theme: controls plain, task in the theme font
  s.setProperty('--tf', FONTS[key]); s.setProperty('--tw', FONT_W[key] || 600);
  document.querySelectorAll('#fonts button').forEach(el => {
    el.classList.toggle('active', el.dataset.f === name); el.setAttribute('aria-pressed', String(el.dataset.f === name));
    if (el.dataset.f === 'Theme') el.style.fontFamily = FONTS[key];
  });
}
Object.keys(FONTS).forEach(name => {
  const b = document.createElement('button'); b.type = 'button';
  b.textContent = tr('fontNames')[name] || name; b.dataset.f = name; if (FONTS[name]) b.style.fontFamily = FONTS[name];
  b.onclick = () => setLook('font', name);
  $('fonts').appendChild(b);
});
const touch = matchMedia('(pointer: coarse)').matches;
const barMQ = matchMedia('(max-width: 600px)');   // narrow: toolbar at the bottom
/* ---------- Rendering ---------- */
let pausing = false, editing = false;
function render() {
  queueMicrotask(updateStep);
  renderBoard();
  renderTimer();
  renderNotes();
  if (state.doneText && !pausing) state.doneText = null;   // “done” only shows during the short pause
  if (editing) return;                    // don't overwrite the home screen while editing
  const t = $('task');
  t.classList.toggle('paused', !!state.doneText);
  $('next').hidden = true; $('next').textContent = tr('nextBtn');
  if (state.doneText) {
    // a completed task stays greyed out – the next one only comes on click
    $('taskLabel').textContent = pausing ? tr('pausing') : tr('taskDone'); delete $('taskLabel').dataset.color;
    t.textContent = state.doneText; t.classList.remove('empty', 'editable'); t.title = '';
    $('done').hidden = true;
    $('next').hidden = pausing || !state.now.length;
    return;
  }
  $('taskLabel').textContent = '';
  const tc = state.now.length && TASK_COLORS[state.colors[state.now[0]]];
  if (tc) { $('taskLabel').dataset.color = ''; $('taskLabel').style.setProperty('--tc', tc.c); }
  else delete $('taskLabel').dataset.color;
  if (state.now.length) {
    t.textContent = state.now[0]; t.classList.remove('empty'); t.classList.add('editable');
    t.title = tr('clickToEdit'); $('done').hidden = false;
  } else {
    t.textContent = (state.backlog.length || state.later.length) ? tr('nothingFocus') : tr('nothing');
    t.classList.add('empty'); t.classList.remove('editable'); t.title = ''; $('done').hidden = true;
    const src = pullSource();
    if (src && !pausing) { $('next').textContent = tr('pullNext', state[src][0]); $('next').hidden = false; }
  }
  t.tabIndex = t.classList.contains('editable') ? 0 : -1;
  setTimeout(() => window.tourCheck?.());
  t.setAttribute('role', t.tabIndex === 0 ? 'button' : 'heading');
}

/* ---------- Note: free text field below the current task ---------- */
const NOTE_MAX = 2000;
function cleanNotes() { const o = {}; Object.entries(state.notes).forEach(([k, v]) => { if (typeof v === 'string' && v.trim()) o[k] = v; }); return o; }
function safeNotes(n) { const o = {}; if (n && typeof n === 'object') Object.entries(n).forEach(([k, v]) => { if (typeof v === 'string' && v.trim()) o[String(k).slice(0, 200)] = v.slice(0, NOTE_MAX); }); return o; }
// Earlier completion details become note lines (“- …”), so nothing gets lost
function migrateDetails() {
  if (!state.notes || typeof state.notes !== 'object') state.notes = {};
  const d = state.details; delete state.details;
  if (!d || typeof d !== 'object') return;
  Object.entries(d).forEach(([k, l]) => {
    if (!Array.isArray(l)) return;
    const lines = l.filter(x => x && typeof x.t === 'string' && x.t.trim()).map(x => '- ' + (x.d ? '✓ ' : '') + x.t.trim());
    if (lines.length) state.notes[k] = ((state.notes[k] ? state.notes[k] + '\n' : '') + lines.join('\n')).slice(0, NOTE_MAX);
  });
}
migrateDetails();
function growNote() { const t = $('noteT'); t.style.height = 'auto'; t.style.height = t.scrollHeight + 2 + 'px'; }
// iPhone & co. (narrow, touch): the note below the task is display only – tapping opens a field right above the keyboard.
// That way iOS doesn't shift anything around and the text always stays visible while typing.
const noteSheet = () => touch && barMQ.matches;
function renderNotes() {
  const box = $('notes'), ta = $('noteT');
  if (document.activeElement === ta) return;                  // don't overwrite while typing
  const task = !state.doneText && !pausing && state.now[0];
  box.hidden = !task; if (!task) return;
  const v = state.notes[task] || '', sheet = noteSheet();
  ta.readOnly = sheet; box.classList.toggle('tapEdit', sheet && !!v.trim());
  ta.value = v; ta.hidden = !v.trim(); $('noteAdd').hidden = !!v.trim(); $('noteX').hidden = ta.hidden;
  if (!ta.hidden) requestAnimationFrame(growNote);
}
$('noteX').onclick = e => {   // delete note (with undo)
  e.stopPropagation();
  const task = state.now[0]; if (!task) return;
  if (state.notes[task]?.trim()) undoable(tr('noteGone'));
  delete state.notes[task]; $('noteT').value = ''; save(); renderBoard();
  $('noteT').blur(); renderNotes(); $('noteAdd').focus();
};
$('noteAdd').onclick = e => {
  e.stopPropagation();
  if (noteSheet()) { openNote(); return; }
  $('noteAdd').hidden = true; $('noteX').hidden = false; $('noteT').hidden = false; $('noteT').value = ''; growNote(); $('noteT').focus();
};
$('notes').addEventListener('click', e => { if (noteSheet() && !e.target.closest('#noteX, #noteAdd') && state.notes[state.now[0]]?.trim()) openNote(); });
let noteFor = null;
// Shared by both fields: the text belongs to the task that was in front when opening (even if something changes meanwhile)
function noteInput(ta) {
  const task = noteFor; if (!task) return;
  const had = !!state.notes[task]?.trim();
  if (ta.value.trim()) state.notes[task] = ta.value.slice(0, NOTE_MAX); else delete state.notes[task];
  save();
  if (had !== !!ta.value.trim()) renderBoard();
}
// Continue lists: line starts with “- ” → the new line gets “- ” too; an empty item ends the list
function noteKey(e) {
  const ta = e.target;
  if (e.key !== 'Enter' || e.shiftKey || e.isComposing || ta.selectionStart !== ta.selectionEnd) return;
  const pos = ta.selectionStart, start = ta.value.lastIndexOf('\n', pos - 1) + 1, line = ta.value.slice(start, pos);
  const m = line.match(/^(\s*[-•*] )/); if (!m) return;
  e.preventDefault();
  if (line.trim() === m[1].trim()) ta.setRangeText('', start, pos, 'end');
  else ta.setRangeText('\n' + m[1], pos, pos, 'end');
  ta.dispatchEvent(new Event('input'));
}
$('noteT').addEventListener('focus', () => { noteFor = state.now[0]; });
$('noteT').addEventListener('input', () => { noteFor ||= state.now[0]; noteInput($('noteT')); growNote(); });   // in case no focus event came
$('noteT').addEventListener('blur', () => { noteFor = null; setTimeout(renderNotes); });   // empty → back to “+ Note”
$('noteT').addEventListener('keydown', e => {
  if (e.key === 'Escape') { e.preventDefault(); $('noteT').blur(); return; }
  noteKey(e);
});
// note dialog (iPhone)
function openNote() {
  const task = state.now[0]; if (!task || pausing || state.doneText) return;
  noteFor = task;
  const ta = $('noteE'); ta.value = state.notes[task] || '';
  $('noteFor').textContent = task;
  if (window.visualViewport) { $('noteOv').classList.add('kbWait'); clearTimeout(kbT); kbT = setTimeout(() => kbReady(), 800); }
  open('noteOv');
  ta.focus({ preventScroll: true }); ta.setSelectionRange(ta.value.length, ta.value.length);
}
$('noteE').addEventListener('input', () => { noteInput($('noteE')); renderNotes(); });
$('noteE').addEventListener('keydown', noteKey);

/* ---------- Done → pause for 5 seconds ---------- */
const PAUSE_MS = 5000;
let pauseTimer = null;
function stopPause() {
  clearTimeout(pauseTimer); pausing = false;
  $('pause').hidden = true; $('pause').classList.remove('run'); $('pauseSkip').hidden = true;
}
// pause over (or skipped): the next one from “Now” is now the focus
function endPause() { if (!pausing) return; stopPause(); state.doneText = null; save(); render(); keepFocus(); }
// Keyboard: if the focused button disappears (Done, Skip pause), focus goes to the next step instead of nowhere
function keepFocus() {
  setTimeout(() => {
    const a = document.activeElement;
    if (document.querySelector('.overlay.open') || (a && a !== document.body && a.offsetParent)) return;
    (document.querySelector('#stage .isStep') || (!$('pauseSkip').hidden && $('pauseSkip')) || $('add')).focus({ preventScroll: true });
  }, 30);
}
$('pauseSkip').onclick = endPause;
function finishTask() {
  if (pausing || !state.now.length) return;
  creditFocus();                                     // before saving the snapshot, so undo keeps the time
  undoable(tr('toastDone', state.now[0]));
  state.doneText = state.now.shift(); logDone(state.doneText); resetTimer(); save();
  pausing = true;
  const bar = $('pause'); bar.hidden = false; $('pauseSkip').hidden = false;
  bar.classList.remove('run'); void bar.offsetWidth; bar.classList.add('run');
  render(); keepFocus();
  pauseTimer = setTimeout(endPause, PAUSE_MS);
}

/* ---------- Undo: remember the state before every delete/done action ---------- */
let undoSnap = null, toastTimer = null, toastAct = null;
function toastWith(msg, label, fn, ms) {   // notice with its own button instead of “Undo”
  undoSnap = null; toastAct = fn; $("toast").classList.add("long");
  $('toastMsg').textContent = msg; $('undoBtn').textContent = label; $('undoBtn').hidden = false;
  $('toast').classList.add('show'); clearTimeout(toastTimer); toastTimer = setTimeout(hideToast, ms);
}
function undoable(msg) {
  undoSnap = JSON.stringify({ now: state.now, backlog: state.backlog, later: state.later, doneText: state.doneText, history: state.history, colors: state.colors, spent: state.spent, notes: state.notes });
  toastAct = null; $('undoBtn').textContent = tr('undo');
  $("toast").classList.remove("long");
  $('toastMsg').textContent = msg; $('undoBtn').hidden = false;
  $('toast').classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(hideToast, 7000);
}
['pointerenter', 'focusin'].forEach(ev => $('toast').addEventListener(ev, () => clearTimeout(toastTimer)));   // don't disappear while the user interacts with it
['pointerleave', 'focusout'].forEach(ev => $('toast').addEventListener(ev, () => { if (!$('toast').classList.contains('show')) return; clearTimeout(toastTimer); toastTimer = setTimeout(hideToast, 4000); }));
// i texts: choose the position so the hint stays next to the i and isn't clipped
function placeTip(i) {
  const r = i.getBoundingClientRect();
  const box = i.closest('.panel, .board')?.getBoundingClientRect() || { left: 0, right: innerWidth, top: 0, bottom: innerHeight };
  const left = Math.max(box.left, 0) + 12, right = Math.min(box.right, innerWidth) - 12;
  const w = Math.min(280, right - left);
  i.style.setProperty('--tw', w + 'px');
  let x = -8;
  if (r.left + x + w > right) x = right - w - r.left;
  if (r.left + x < left) x = left - r.left;
  i.style.setProperty('--tx', Math.round(x) + 'px');
  const below = Math.min(box.bottom, innerHeight) - r.bottom, above = r.top - Math.max(box.top, 0);
  i.classList.toggle('tipUp', below < 140 && above > below);
}
['pointerenter', 'focusin'].forEach(ev => document.addEventListener(ev, e => { const i = e.target.closest?.('.info'); if (i) placeTip(i); }, true));
// i texts: tapping opens/closes, tapping elsewhere or Esc closes
document.addEventListener('click', e => {
  const i = e.target.closest('.info');
  document.querySelectorAll('.info.tipOpen').forEach(x => { if (x !== i) x.classList.remove('tipOpen'); });
  if (i) { placeTip(i); i.classList.toggle('tipOpen'); if (!i.classList.contains('tipOpen')) i.blur(); }
});
addEventListener('keydown', e => {
  const open = document.querySelector('.info.tipOpen, .info:focus-visible');
  if (e.key === 'Escape' && open) { open.classList.remove('tipOpen'); open.blur(); e.stopImmediatePropagation(); e.preventDefault(); }
}, true);
function hideToast() { $('toast').classList.remove('show'); undoSnap = null; }
$('undoBtn').onclick = () => {
  if (toastAct) { toastAct(); return; }
  if (!undoSnap) return;
  stopPause();
  Object.assign(state, JSON.parse(undoSnap)); save();
  hideToast(); render();
};
/* ---------- Done list ---------- */
const HISTORY_MAX = 300;
function logDone(text) {
  state.history = state.history.filter(h => h.t !== text);   // same task only once, newest on top
  const ms = state.spent[text] || 0; delete state.spent[text];   // elapsed focus time moves into the list too
  state.history.unshift({ t: text, at: Date.now(), ...(ms && { ms }) });
  state.history.length = Math.min(state.history.length, HISTORY_MAX);
}
// New or restored task: if Current is empty it becomes the focus – otherwise Backlog
function addTask(text) {
  const toFocus = !state.now.length;
  (toFocus ? state.now : state.backlog).push(text);
  state.history = state.history.filter(h => h.t !== text);
  save(); render();
  return toFocus;
}
function whenText(ts) {
  const d = new Date(ts), t0 = new Date(); t0.setHours(0, 0, 0, 0);
  const days = Math.round((t0 - new Date(d).setHours(0, 0, 0, 0)) / 864e5);
  if (days === 0) return tr('today');
  if (days === 1) return tr('yesterday');
  return d.toLocaleDateString(tr('locale'), { day: 'numeric', month: 'short', ...(d.getFullYear() !== t0.getFullYear() && { year: 'numeric' }) });
}
// Readable focus time: “25 min”, “1 h 5 min” – nothing under a minute (if the timer is running: “< 1 min”)
function durText(ms, live) {
  const m = Math.floor((ms || 0) / 60000);
  if (m < 1) return live ? tr('lt1') : '';
  return m < 60 ? tr('mins', m) : tr('hours', Math.floor(m / 60)) + (m % 60 ? ' ' + tr('mins', m % 60) : '');
}
function renderHistory() {
  $('histCount').textContent = state.history.length || '';
  const list = $('histList'); list.innerHTML = '';
  list.classList.toggle('isEmpty', !state.history.length);
  list.title = state.history.length ? '' : tr('histEmpty');
  state.history.forEach(h => {
    const row = document.createElement('div'); row.className = 'hrow';
    const t = document.createElement('span'); t.className = 't'; t.textContent = h.t;
    const when = document.createElement('time'); when.dateTime = new Date(h.at).toISOString(); when.textContent = whenText(h.at);
    const dur = durText(h.ms);
    if (dur) { when.textContent = dur + ' · ' + when.textContent; when.title = tr('durTitle'); }
    const b = document.createElement('button'); b.type = 'button'; b.className = 'more';
    b.title = tr('restore'); b.setAttribute('aria-label', tr('restoreAria', h.t));
    b.innerHTML = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12a8 8 0 1 0 2.4-5.7"/><path d="M4 4v4h4"/></svg>';
    b.onclick = () => {
      undoable(tr('restored', h.t));
      if (h.ms) state.spent[h.t] = h.ms;   // previous focus time keeps counting
      const toFocus = addTask(h.t);
      $('toastMsg').textContent = toFocus ? tr('isFocus', h.t) : tr('backInBacklog', h.t);
    };
    row.append(t, when, b); list.appendChild(row);
  });
}
$('histBtn').onclick = () => { renderHistory(); open('histOv'); };

/* ---------- Suggestions while adding: known (completed) tasks ---------- */
let suggHi = -1;
function suggestions(q) {
  const active = new Set([...state.now, ...state.backlog, ...state.later]);
  const known = state.history.map(h => h.t).filter(t => !active.has(t));
  q = q.trim().toLowerCase();
  if (!q) return known.slice(0, 5);
  const starts = known.filter(t => t.toLowerCase().startsWith(q));
  const contains = known.filter(t => !t.toLowerCase().startsWith(q) && t.toLowerCase().includes(q));
  return [...starts, ...contains].filter(t => t.toLowerCase() !== q).slice(0, 5);
}
function renderSugg() {
  const box = $('addSugg'), list = suggestions($('addInput').value);
  box.innerHTML = ''; suggHi = Math.min(suggHi, list.length - 1);
  list.forEach((t, i) => {
    const b = document.createElement('button'); b.type = 'button'; b.setAttribute('role', 'option'); b.textContent = t;
    if (i === suggHi) { b.classList.add('hi'); b.setAttribute('aria-selected', 'true'); }
    b.onmousedown = e => e.preventDefault();   // focus stays in the field
    b.onclick = e => pickSugg(t, e.shiftKey);
    box.appendChild(b);
  });
  box.hidden = !list.length;
}
function pickSugg(t, more) { submitAdd(t, more); }
$('addInput').addEventListener('input', () => { suggHi = -1; renderSugg(); });
$('addInput').addEventListener('keydown', e => {
  const n = $('addSugg').children.length;
  if (!n) return;
  if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
    e.preventDefault();
    suggHi = e.key === 'ArrowDown' ? (suggHi + 1) % n : (suggHi <= 0 ? n - 1 : suggHi - 1);
    renderSugg();
  } else if (e.key === 'Enter' && suggHi >= 0) {
    e.preventDefault(); pickSugg($('addSugg').children[suggHi].textContent, e.shiftKey);
  }
});
// Shift+Enter = add and keep the field open for the next one
$('addInput').addEventListener('keydown', e => {
  if (e.key !== 'Enter' || !e.shiftKey || e.defaultPrevented) return;
  e.preventDefault();
  const v = $('addInput').value.trim();
  if (v) submitAdd(v, true);
});

function clearDone() { state.doneText = null; save(); render(); }
// Without focus: take the next task from Next, otherwise from Someday
function pullSource() { return state.backlog.length ? 'backlog' : state.later.length ? 'later' : null; }
$('next').onclick = () => {
  if (state.doneText) { clearDone(); return; }
  const src = pullSource();
  if (src && !state.now.length) { moveTo(src, 0, 'now', 0); if (state.timerOn && !T().running && !lockArmed()) startTimer(); }   // lock announced: start only via Play with a confirmation
};

/* ---------- Pomodoro timer for the focus task ---------- */
const T = () => state.timer;
const phaseMs = () => (T().mode === 'focus' ? state.focusMin : state.breakMin) * 60000;
const remaining = () => T().running ? Math.max(0, T().endsAt - Date.now()) : (T().left ?? phaseMs());
const fmt = ms => { const s = Math.ceil(ms / 1000); return String(Math.floor(s / 60)).padStart(2, '0') + ':' + String(s % 60).padStart(2, '0'); };
let tAlert = '';
function timerVisible() { return state.timerOn && state.now.length && !state.doneText && !pausing; }
// Credit elapsed focus time to the task (on pause, phase end, skip, reset)
function creditFocus() {
  const t = T();
  if (!t.running || t.mode !== 'focus' || !t.task || !t.runFrom) return;
  const now = Math.min(Date.now(), t.endsAt);
  if (now > t.runFrom) state.spent[t.task] = (state.spent[t.task] || 0) + (now - t.runFrom);
  t.runFrom = now;
}
function focusRunning(text) { const t = T(); return !!(t.running && t.mode === 'focus' && t.task === text && t.runFrom); }
// Open board: count the running focus task's time too (text only changes once a minute)
function tickBoardDur() {
  const d = document.querySelector('#boardOv.open .rowi[data-live] .dur');
  if (!d) return;
  const v = durText(spentNow(T().task), focusRunning(T().task));
  if (d.textContent !== v) d.textContent = v;
}
// Focus time of a task including the currently running focus phase
function spentNow(text) {
  const t = T(); let ms = state.spent[text] || 0;
  if (t.running && t.mode === 'focus' && t.task === text && t.runFrom) ms += Math.max(0, Math.min(Date.now(), t.endsAt) - t.runFrom);
  return ms;
}
function resetTimer() { creditFocus(); Object.assign(state.timer, { mode: 'focus', running: false, endsAt: 0, left: null, task: null, runFrom: 0, at: Date.now() }); tAlert = ''; save(); scheduleEnd(); }
function startTimer(lock) {
  unlockAudio(); askNotify();
  Object.assign(state.timer, { endsAt: Date.now() + remaining(), running: true, left: null, task: state.now[0], runFrom: Date.now(), at: Date.now() });
  if (lock === true && T().mode === 'focus') {   // Android app: lock the phone until the end – applies to one round
    try { window.MonoAndroid.lock(T().endsAt); } catch {}
    state.lockArm = false; renderLockModes();
  } else if (state.siteBlock && T().mode === 'focus') {   // Apps: block distracting sites until the end of this focus time (pausing doesn't lift it)
    const app = window.MonoAndroid, list = blockList();
    try { if (!app?.blockSites) app?.block?.(T().endsAt); else if (list.length) app.blockSites(T().endsAt, list.join(',')); } catch {}   // older apps: always all sites
  }
  tAlert = ''; save(); renderTimer(); scheduleEnd();
}
function holdTimer() { creditFocus(); Object.assign(state.timer, { left: remaining(), running: false, at: Date.now() }); save(); renderTimer(); scheduleEnd(); }
// Own alarm exactly at the end: the one-second tick is throttled in background tabs (Chrome up to 1 min)
let endTimer = null;
function scheduleEnd() {
  clearTimeout(endTimer);
  if (T().running) endTimer = setTimeout(tick, remaining() + 50);
}
function phaseEnd() {
  const wasFocus = T().mode === 'focus';
  creditFocus();
  Object.assign(state.timer, { mode: wasFocus ? 'break' : 'focus', running: false, left: null, at: Date.now() });
  tAlert = wasFocus ? tr('alertFocusEnd', state.breakMin) : tr('alertBreakEnd');
  zenManual = false; document.body.classList.remove('zen');   // the notice at the end of the phase should be visible
  save(); beep();
  notify(wasFocus ? tr('notifFocusTitle') : tr('notifBreakTitle'),
    wasFocus ? tr('notifFocusBody', state.now[0] || '', state.breakMin) : tr('notifBreakBody', state.now[0] || ''));
}

/* ---------- Notification when the timer runs out (Chrome, Firefox, Edge) ---------- */
const canNotify = 'Notification' in window;
// Ask for permission only after a click (Firefox requires that) – on the first timer start or via the switch
function askNotify() {
  if (!canNotify || !state.notify || Notification.permission !== 'default') return;
  Notification.requestPermission().then(applyNotifySetting).catch(() => {});
}
let lastNote = null;
function notify(title, body) {
  if (!canNotify || !state.notify || Notification.permission !== 'granted') return;
  if (document.visibilityState === 'visible' && document.hasFocus()) return;   // page is in view – sound and notice are enough
  const opts = { body, tag: 'jetzt-timer', renotify: true, requireInteraction: true, icon: 'icons/icon-192.png', badge: 'icons/icon-192.png' };
  // With a service worker (installed app, Android) through it, otherwise directly
  if (swReg?.showNotification) { swReg.showNotification(title, opts).catch(() => {}); return; }
  try {
    lastNote = new Notification(title, opts);
    lastNote.onclick = () => { window.focus(); lastNote.close(); };
  } catch {}
}
// back on the page → clear open notifications
function clearNotes() {
  lastNote?.close(); lastNote = null;
  swReg?.getNotifications?.({ tag: 'jetzt-timer' }).then(ns => ns.forEach(n => n.close())).catch(() => {});
}
window.addEventListener('focus', clearNotes);
function applyNotifySetting() {
  if (!canNotify) { $('notifyRow').hidden = true; return; }
  const p = Notification.permission;
  $('notifyOn').checked = state.notify && p !== 'denied';
  $('notifyMsg').textContent = p === 'denied' ? tr('notifyBlocked')
    : state.notify && p === 'default' ? tr('notifyAsk') : '';
}
$('notifyOn').onchange = e => {
  state.notify = e.target.checked; save();
  if (state.notify && Notification.permission === 'default') Notification.requestPermission().then(applyNotifySetting).catch(() => {});
  applyNotifySetting();
};
// Which button is the next step right now? Exactly that one gets coloured.
// The task's longest word must fit on one line – otherwise shrink the font until it does (no break mid-word)
const fitCtx = document.createElement('canvas').getContext('2d');
// Don't remove anything first and re-measure: with active transitions (e.g. “reduce motion”) getComputedStyle
// would still return the old value, and the font jumped between large and small every second. We calculate with the base size from the CSS.
function fitTask() {
  const t = $('task');
  if (t.classList.contains('empty')) { t.style.removeProperty('--fit'); return; }
  const cs = getComputedStyle(t), base = Math.min(144, Math.max(58, innerWidth * .1)) * state.taskScale / 100;   // like #task: clamp(58px, 10vw, 144px) * --ts
  fitCtx.font = `${cs.fontStyle} ${cs.fontWeight} ${base}px ${cs.fontFamily}`;
  const longest = Math.max(0, ...(cs.textTransform === 'uppercase' ? t.textContent.toUpperCase() : t.textContent).split(/\s+/).map(w => fitCtx.measureText(w).width));
  const avail = Math.min(innerWidth - 40, 1300), fit = longest > avail ? (avail / longest).toFixed(3) : '';
  if (t.style.getPropertyValue('--fit') === fit) return;          // unchanged → don't touch anything
  if (fit) t.style.setProperty('--fit', fit); else t.style.removeProperty('--fit');
}
addEventListener('resize', () => fitTask());
document.fonts?.ready.then(() => fitTask());
function updateStep() {
  fitTask();
  // Up next: what comes after the focus task (second in Now, otherwise top of Next)
  const after = state.doneText ? state.now[0] : (state.now[1] ?? state.backlog[0]);
  $('upNext').hidden = !after; $('upNextT').textContent = after || '';
  let el = null;
  if (state.doneText) el = $('next').hidden ? null : $('next');                       // just completed → Next task
  else if (!state.now.length) el = $('next').hidden ? $('add') : $('next');           // nothing in focus → Continue with … / New task
  else if (timerVisible()) el = T().running ? (T().mode === 'focus' ? $('done') : null) : $('tStart');   // start the timer, then complete
  else el = $('done');
  document.querySelectorAll('.isStep').forEach(x => { if (x !== el) x.classList.remove('isStep'); });
  el?.classList.add('isStep');
}
/* ---------- Android app: while the app locks, only task, bar and minutes (only the app decides the end) ---------- */
function lockUntil() { try { return +window.MonoAndroid?.lockedUntil() || 0; } catch { return 0; } }
function lockArmed() { return !!(window.MonoAndroid && state.lockArm); }   // switch in the settings: the next focus locks
function isLocked() { return document.body.classList.contains('locked'); }
function renderLock() {
  if (!window.MonoAndroid) return;
  const left = lockUntil() - Date.now(), on = left > 0;
  if (on !== isLocked()) { document.body.classList.toggle('locked', on); if (on) document.activeElement?.blur?.(); }
  if (!on) return;
  const total = Math.max(left, state.focusMin * 60000);
  $('lockT').textContent = state.now[0] || '';
  $('lockBar').firstChild.style.width = (100 * (1 - left / total)).toFixed(2) + '%';
  $('lockM').textContent = Math.ceil(left / 60000) + ' ' + tr('minShort');
}
window.monoLockChanged = () => renderTimer();
function renderTimer() {
  renderLock();
  queueMicrotask(updateStep);
  if (MINI) queueMicrotask(renderMini);   // after updateStep, so the coloured next step is correct
  // focus task changed (completed, moved, different focus) → reset the timer
  if (T().task && T().task !== state.now[0]) resetTimer();
  if (T().running && remaining() === 0) phaseEnd();
  const show = timerVisible();
  // the place stays while there is a focus task: timer on → timer, off → a quiet button to turn it back on
  $('timerWrap').hidden = !(state.now.length && !state.doneText && !pausing);
  $('timer').hidden = !state.timerOn; $('tOn').hidden = state.timerOn;
  if (!state.timerOn && !$('tEdit').hidden) openTEdit(false);
  // progress line below the task: only during focus time, once it has started
  const started = T().running || (T().left !== null && T().left < phaseMs());
  $('tBar').hidden = !(show && T().mode === 'focus' && started);
  if (!$('tBar').hidden) $('tBar').firstChild.style.transform = `scaleX(${1 - remaining() / phaseMs()})`;
  const foc = !!(show && T().running && T().mode === 'focus');
  document.body.classList.toggle('focusing', foc);
  const onStage = taskShown();
  if (!onStage) { zenManual = false; zenOff = false; clearTimeout(zenTimer); zenTimer = null; document.body.classList.remove('zen'); }
  else if (!foc) { clearTimeout(zenTimer); zenTimer = null; zenOff = false; if (!zenManual) document.body.classList.remove('zen'); }   // switched on by hand it stays even without a timer
  else if (!zenTimer && !zenOff && !document.body.classList.contains('zen')) zenWake();
  if ($('sizeBtn').hidden === onStage) { $('sizeBtn').hidden = !onStage; if (!onStage) openSize(false); }
  $('zenBtn').hidden = !onStage;
  syncWake(show && T().running);
  document.title = T().running && show ? `${fmt(remaining())} · ${T().mode === 'focus' ? state.now[0] : tr('breakTitle')}` : 'Mono';
  if (!show) return;
  const fresh = !T().running && (T().left === null || T().left >= phaseMs());
  const focus = T().mode === 'focus';
  $('timer').classList.toggle('running', T().running);
  $('tMode').textContent = focus ? tr('focus') : tr('breakMode');
  $('tTime').textContent = fmt(remaining());
  const label = T().running ? tr('hold') : !fresh ? tr('resume') : focus ? tr('startFocus') : tr('startBreak');
  $('tStart').title = label; $('tStart').setAttribute('aria-label', label);
  $('tStart').innerHTML = T().running ? ICON_PAUSE : ICON_PLAY;
  $('tReset').hidden = fresh && focus;
  $('tSkip').hidden = !T().running;          // only while it runs: skip phase
  const skip = focus ? tr('skipFocus') : tr('skipBreak');
  $('tSkip').title = skip; $('tSkip').setAttribute('aria-label', skip);
  $('tInfo').hidden = !tAlert;               // only notices at the end of a phase – otherwise it stays quiet
  $('tInfo').textContent = tAlert;
}
const ICON_PLAY = '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M8 5.5v13a1 1 0 0 0 1.5.86l10.4-6.5a1 1 0 0 0 0-1.72L9.5 4.64A1 1 0 0 0 8 5.5z"/></svg>';
const ICON_PAUSE = '<svg viewBox="0 0 24 24" fill="currentColor"><rect x="6" y="5" width="4" height="14" rx="1.2"/><rect x="14" y="5" width="4" height="14" rx="1.2"/></svg>';
$('tStart').onclick = () => {
  if (isLocked()) return;
  if (T().running) holdTimer();
  else if (lockArmed() && T().mode === 'focus') { $('lockAskB').textContent = tr('lockAskB', Math.ceil(remaining() / 60000)); open('lockAsk'); }
  else startTimer();
};
$('lockGo').onclick = () => { close('lockAsk', true); startTimer(true); };
$('lockAdd').onclick = () => openAdd();
$('tReset').onclick = () => { resetTimer(); renderTimer(); };
// Skip: straight into the next phase, which keeps running (no sound)
$('tSkip').onclick = () => {
  creditFocus();
  Object.assign(state.timer, { mode: T().mode === 'focus' ? 'break' : 'focus', running: false, left: null });
  startTimer();
};

// short signal at the end of a phase (no audio file)
let actx = null;
function unlockAudio() { try { actx = actx || new (window.AudioContext || window.webkitAudioContext)(); actx.resume(); } catch {} }
function beep() {
  try {
    unlockAudio();
    [0, .28, .56].forEach(t => {
      const o = actx.createOscillator(), g = actx.createGain(), s = actx.currentTime + t;
      o.frequency.value = 880; o.connect(g); g.connect(actx.destination);
      g.gain.setValueAtTime(.0001, s); g.gain.exponentialRampToValueAtTime(.25, s + .02); g.gain.exponentialRampToValueAtTime(.0001, s + .22);
      o.start(s); o.stop(s + .25);
    });
  } catch {}
}

// settings
// The task may get very large (up to 250 %), buttons and timer stay at 60–160 %
const TS_MAX = 250;
state.taskScale = Math.min(TS_MAX, Math.max(60, +state.taskScale || 100));
function applyTaskScale() {
  document.body.style.setProperty('--ts', state.taskScale / 100);
  $('taskScale').value = state.taskScale; $('taskScaleOut').textContent = state.taskScale + ' %';
  $('szRange').value = state.taskScale; $('szOut').textContent = state.taskScale + ' %';
  $('szDown').disabled = state.taskScale <= 60; $('szUp').disabled = state.taskScale >= TS_MAX;
}
/* Aa top right: task size right on the home screen – small A, slider, large A */
function openSize(open) {
  $('sizePop').hidden = !open; $('sizeBtn').setAttribute('aria-expanded', String(!!open));
  if (open) { zenWake(); $('szRange').focus({ preventScroll: true }); }
}
$('sizeBtn').onclick = () => openSize($('sizePop').hidden);
$('szRange').oninput = e => { state.taskScale = +e.target.value; applyTaskScale(); fitTask(); };
$('szRange').onchange = () => save();
const szStep = d => { state.taskScale = Math.min(TS_MAX, Math.max(60, Math.round((state.taskScale + d) / 5) * 5)); applyTaskScale(); fitTask(); save(); };
$('szDown').onclick = () => szStep(-10);
$('szUp').onclick = () => szStep(10);
document.addEventListener('pointerdown', e => { if (!$('sizePop').hidden && !e.target.closest('#sizePop, #sizeBtn')) openSize(false); });
addEventListener('keydown', e => { if (e.key === 'Escape' && !$('sizePop').hidden) { openSize(false); $('sizeBtn').focus(); e.stopImmediatePropagation(); e.preventDefault(); } }, true);
$('taskScale').oninput = e => { state.taskScale = +e.target.value; applyTaskScale(); fitTask(); };
$('taskScale').onchange = () => save();
/* Enlarge the task directly: two fingers on the home screen, on desktop pinch on the trackpad or Ctrl + mouse wheel */
function setTaskScale(v, done) {
  state.taskScale = Math.min(TS_MAX, Math.max(60, done ? Math.round(v / 5) * 5 : Math.round(v)));
  applyTaskScale(); fitTask();
  if (done) { save(); infoToast(tr('sizeToast', state.taskScale)); }
}
let pinch = null, wheelZ = null, wheelT = null;
const fingerGap = t => Math.hypot(t[0].clientX - t[1].clientX, t[0].clientY - t[1].clientY);
const stageFree = () => !document.querySelector('.overlay.open') && !editing;
$('stage').addEventListener('touchstart', e => { if (e.touches.length === 2 && stageFree()) pinch = { d: fingerGap(e.touches) || 1, v: state.taskScale }; }, { passive: true });
$('stage').addEventListener('touchmove', e => { if (!pinch || e.touches.length !== 2) return; e.preventDefault(); setTaskScale(pinch.v * fingerGap(e.touches) / pinch.d); }, { passive: false });
$('stage').addEventListener('touchend', e => { if (pinch && e.touches.length < 2) { pinch = null; setTaskScale(state.taskScale, true); } });
$('stage').addEventListener('touchcancel', () => { if (pinch) { pinch = null; setTaskScale(state.taskScale, true); } });
['gesturestart', 'gesturechange'].forEach(ev => $('stage').addEventListener(ev, e => e.preventDefault()));   // iOS: don't zoom the whole page
$('stage').addEventListener('wheel', e => {
  if (!e.ctrlKey || !stageFree()) return;
  e.preventDefault();
  wheelZ = (wheelZ ?? state.taskScale) * Math.exp(-Math.max(-50, Math.min(50, e.deltaY)) / 250);   // one wheel notch ≈ 20 %, trackpad fine-grained
  setTaskScale(wheelZ);
  clearTimeout(wheelT); wheelT = setTimeout(() => { wheelZ = null; setTaskScale(state.taskScale, true); }, 450);
}, { passive: false });
// size of the buttons and the timer – via slider like the task
[['btnScale', '--bs'], ['timerScale', '--tms']].forEach(([k, v]) => {
  state[k] = Math.min(160, Math.max(60, +state[k] || 100));
  const apply = () => { document.body.style.setProperty(v, state[k] / 100); $(k).value = state[k]; $(k + 'Out').textContent = state[k] + ' %'; };
  $(k).oninput = e => { state[k] = +e.target.value; apply(); };
  $(k).onchange = () => save();
  apply();
});
// grid layout and shapes: can be switched on and off for every theme
function applyLayout() {
  document.body.classList.toggle('grid', !!state.grid);
  document.body.classList.toggle('shapes', !!state.shapes);
  $('gridOn').checked = !!state.grid || themeId() === 'raster';
  $('shapesOn').checked = !!state.shapes;
  $('gridRow').hidden = themeId() === 'raster';   // grid is already built in there
}
$('gridOn').onchange = e => { state.grid = e.target.checked; save(); applyLayout(); fitTask(); };
$('gridRow').querySelector('.info').onclick = e => e.preventDefault();   // i in the label: don't flip the switch
$('shapesOn').onchange = e => { state.shapes = e.target.checked; save(); applyLayout(); };
/* ---------- Calm view: only task and progress ----------
   By hand: the button at the top right (or the F key) turns it on, a tap next to the task turns it off – even without a running timer.
   Automatically: when focus is running and there is no input for ZEN_MS; then any movement brings everything back. */
var zenTimer = null, zenSwallow = false, zenOff = false, zenManual = false;   // zenOff: switched off for this focus time · zenManual: switched on by hand   // var: renderTimer may run earlier
const ZEN_MS = 30000;   // automatically only after 30 s without input
var zenX = null, zenY = null, zenBackT = null;
function taskShown() { return !!(state.now.length && !state.doneText && !pausing); }   // a task is shown large on the home screen
function zenWake() {
  if (document.body.classList.contains('zen')) { document.body.classList.add('zenBack'); clearTimeout(zenBackT); zenBackT = setTimeout(() => document.body.classList.remove('zenBack'), 1000); }
  document.body.classList.remove('zen'); clearTimeout(zenTimer); zenTimer = null;
  if (document.body.classList.contains('focusing') && !zenOff) zenTimer = setTimeout(zenGo, ZEN_MS);
}
const zenBusy = () => state.tour < 3 || document.querySelector('.overlay.open') || editing || menuFor || !$('tEdit').hidden || !$('sizePop').hidden || document.activeElement?.closest?.('#notes, #tEdit');
function zenGo() {
  zenTimer = null;
  if (zenOff) return;
  if (!document.body.classList.contains('focusing') || zenBusy()) { zenWake(); return; }
  document.body.classList.add('zen');
}
function canZen() { return taskShown() && !zenBusy(); }
function zenOn() { zenOff = false; zenManual = true; clearTimeout(zenTimer); zenTimer = null; document.body.classList.remove('zenBack'); document.body.classList.add('zen'); }
function zenStop() { zenManual = false; zenOff = document.body.classList.contains('focusing'); zenWake(); }
function zenToggle() { if (document.body.classList.contains('zen')) zenStop(); else if (canZen()) zenOn(); }
// button at the top right (next to Aa) → calm view on
$('zenBtn').onclick = () => { if (canZen()) { $('zenBtn').blur(); zenOn(); } };
// Movement, touch or a key brings everything back; the tap that wakes it triggers nothing itself.
// Switched on by hand: mouse and wheel don't wake it – a tap next to the task turns it off, a tap on the task briefly brings everything back
['pointermove', 'pointerdown', 'keydown', 'wheel'].forEach(ev => addEventListener(ev, e => {
  const z = document.body.classList.contains('zen');
  if (ev === 'pointermove') {   // mouse jitter doesn't wake it
    if (z && zenManual) return;
    if (z && zenX !== null && Math.hypot(e.clientX - zenX, e.clientY - zenY) < 12) return;
    zenX = e.clientX; zenY = e.clientY;
  }
  if (ev === 'wheel' && z && zenManual) return;
  if (ev === 'keydown' && (e.key === 'f' || e.key === 'F') && !e.ctrlKey && !e.metaKey && !e.altKey && !document.querySelector('.overlay.open') && !e.target.closest?.('input, textarea, [contenteditable=true]')) return;   // F toggles by itself
  if (ev === 'pointerdown' && z) {
    zenSwallow = true;
    if (!e.target.closest?.('#task')) { zenStop(); return; }
  }
  if (z || zenTimer) { zenManual = false; zenWake(); }
}, { capture: true, passive: true }));
addEventListener('click', e => { if (zenSwallow) { zenSwallow = false; e.preventDefault(); e.stopPropagation(); } }, { capture: true });
addEventListener('pointerup', () => setTimeout(() => { zenSwallow = false; }, 400), { capture: true, passive: true });

/* ---------- Keep the screen awake while the timer runs (Screen Wake Lock; iPhone from iOS 18.4 also as a home screen app) ---------- */
var canWake = 'wakeLock' in navigator, wakeLock = null, wakeWant = false;   // var: renderTimer may run earlier
function syncWake(running) {
  wakeWant = !!(canWake && state.awake && running);
  if (wakeWant && !wakeLock && document.visibilityState === 'visible') {
    wakeLock = 'pending';
    navigator.wakeLock.request('screen').then(l => {
      wakeLock = l; l.addEventListener('release', () => { if (wakeLock === l) wakeLock = null; });
      if (!wakeWant) { wakeLock = null; l.release(); }
    }).catch(() => { wakeLock = null; });
  } else if (!wakeWant && wakeLock && wakeLock !== 'pending') { const l = wakeLock; wakeLock = null; l.release(); }
}
// iOS and browsers release the lock when switching to another app → set it again on return
document.addEventListener('visibilitychange', () => { if (document.visibilityState === 'visible') syncWake(timerVisible() && T().running); });
$('awakeRow').hidden = !canWake;
// Lock during focus (apps only): Off · Distracting sites (every focus) · Whole device (next focus only)
$('lockSec').hidden = !window.MonoAndroid;
function lockMode() { return state.lockArm ? 'device' : state.siteBlock && window.MonoAndroid?.block ? 'sites' : 'off'; }
function renderLockModes() {
  const box = $('lockModes'), cur = lockMode();
  box.innerHTML = '';
  ['off', 'sites', 'device'].forEach(m => {
    if (m === 'sites' && !window.MonoAndroid?.block) return;   // older app versions can only lock the whole device
    const b = document.createElement('button'); b.type = 'button'; b.setAttribute('role', 'radio');
    b.textContent = tr({ off: 'lockOff', sites: 'lockSites', device: 'lockDevice' }[m]);
    b.className = m === cur ? 'active' : ''; b.setAttribute('aria-checked', m === cur);
    b.onclick = () => {
      if (m === 'off') { state.siteBlock = false; state.lockArm = false; }
      else if (m === 'sites') { state.siteBlock = true; state.lockArm = false; }
      else state.lockArm = true;   // “Sites” is remembered and applies again after the locked round
      save(); renderLockModes();
    };
    box.appendChild(b);
  });
  renderSiteChips();
}
// Which sites get blocked (only apps that know blockSites). What's off is stored – new sites are on by default.
// Same short codes as android/…/BlockVpn.java (GROUPS) and windows/MonoLock.cs (Groups)
const SITES = [['yt', 'YouTube'], ['twitch', 'Twitch'], ['kick', 'Kick'], ['netflix', 'Netflix'], ['prime', 'Prime Video'], ['disney', 'Disney+'],
  ['insta', 'Instagram'], ['fb', 'Facebook'], ['threads', 'Threads'], ['tiktok', 'TikTok'], ['x', 'X'], ['reddit', 'Reddit'], ['snap', 'Snapchat'], ['pin', 'Pinterest'], ['9gag', '9GAG']];
// Custom sites (state.blockCustom, only domains like spiegel.de) work only in apps that report siteApi() ≥ 2
const SITE_MAX = 30;
function ownSites() { let v = 0; try { v = window.MonoAndroid?.siteApi?.() || 0; } catch {} return v >= 2; }
function blockList() { const off = state.blockOff || []; return [...SITES.map(s => s[0]).filter(id => !off.includes(id)), ...(ownSites() ? state.blockCustom || [] : [])]; }
// input → plain domain: without https://, www., path and port; umlauts as punycode. '' = not a valid address
function siteHost(v) {
  v = v.trim().toLowerCase();
  if (!v) return '';
  try { v = new URL(/^[a-z][a-z0-9+.-]*:\/\//.test(v) ? v : 'http://' + v).hostname; } catch { return ''; }
  v = v.replace(/^www\./, '').replace(/\.$/, '');
  return /^(?=.{4,253}$)([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z0-9-]{2,63}$/.test(v) && !/^[\d.]+$/.test(v) ? v : '';
}
$('siteAdd').onsubmit = e => {
  e.preventDefault();
  const inp = $('siteInput'), d = siteHost(inp.value), list = state.blockCustom || [];
  if (!d) { inp.setAttribute('aria-invalid', 'true'); infoToast(tr('siteBad')); return; }
  if (!list.includes(d)) {
    if (list.length >= SITE_MAX) { infoToast(tr('siteMax')); return; }
    state.blockCustom = [...list, d]; save();
  }
  inp.value = ''; inp.removeAttribute('aria-invalid'); renderSiteChips();
};
$('siteInput').oninput = e => e.target.removeAttribute('aria-invalid');
function renderSiteChips() {
  const box = $('siteChips'), on = blockList();
  box.hidden = lockMode() !== 'sites' || !window.MonoAndroid?.blockSites;
  $('siteAdd').hidden = box.hidden || !ownSites();
  if (box.hidden) return;
  box.innerHTML = '';
  SITES.forEach(([id, name]) => {
    const b = document.createElement('button'); b.type = 'button'; b.textContent = name;
    b.setAttribute('aria-pressed', on.includes(id));
    b.onclick = () => {
      const off = new Set(state.blockOff || []);
      off.has(id) ? off.delete(id) : off.add(id);
      state.blockOff = [...off]; save(); renderSiteChips();
    };
    box.appendChild(b);
  });
  if (ownSites()) (state.blockCustom || []).forEach(d => {
    const b = document.createElement('button'); b.type = 'button'; b.className = 'own';
    b.textContent = d; const x = document.createElement('span'); x.textContent = '×'; x.setAttribute('aria-hidden', 'true'); b.appendChild(x);
    b.setAttribute('aria-label', tr('siteDelAria', d));
    b.onclick = () => {
      const before = [...state.blockCustom];
      state.blockCustom = before.filter(v => v !== d); save(); renderSiteChips();
      toastWith(tr('siteGone', d), tr('undo'), () => { state.blockCustom = before; save(); renderSiteChips(); hideToast(); }, 6000);
    };
    box.appendChild(b);
  });
}
renderLockModes();
// feedback from the app: is the site block really running?
window.monoBlockOk = end => infoToast(tr('blockOk', new Date(end).toLocaleTimeString(tr('locale') || undefined, { hour: '2-digit', minute: '2-digit' })));
window.monoBlockFailed = () => infoToast(tr('blockFail'));
// remove the device owner setup again (only in the app, only if set up)
function ownerSync() { let o = false; try { o = !!window.MonoAndroid?.isOwner?.(); } catch {} $('ownerRow').hidden = !o; }
ownerSync();
$('ownerOff').onclick = () => { let ok = false; try { ok = window.MonoAndroid.releaseOwner(); } catch {} ownerSync(); if (ok) infoToast(tr('ownerDone')); };
$('awakeOn').onchange = e => { state.awake = e.target.checked; save(); syncWake(timerVisible() && T().running); };
function applyTimerSettings() {
  $('timerOn').checked = $('teOn').checked = state.timerOn; $('awakeOn').checked = state.awake;
  $('focusMin').value = state.focusMin; $('breakMin').value = state.breakMin;
  document.querySelectorAll('[data-dep=timer]').forEach(el => el.classList.toggle('off', !state.timerOn));
}
function setTimerOn(on) { state.timerOn = on; if (!on) resetTimer(); save(); renderTimer(); applyTimerSettings(); }
$('timerOn').onchange = e => setTimerOn(e.target.checked);
// right at the timer: switch in the duration field turns it off, the quiet button in its place turns it back on
$('teOn').onchange = e => { if (e.target.checked) return; setTimerOn(false); $('tOn').focus(); };
$('tOn').onclick = () => { setTimerOn(true); $('tStart').focus(); };
[['focusMin', 1, 120], ['breakMin', 1, 60]].forEach(([id, min, max]) => {
  $(id).onchange = e => { setDuration(id, e.target.value); e.target.value = state[id]; };   // same logic as at the timer
});

/* ---------- Change the duration right at the timer: tap the time ---------- */
const DUR_MAX = { focusMin: 120, breakMin: 60 };
function setDuration(kind, val) {
  if (String(val).trim() === '') { renderTEdit(); return; }   // empty field: change nothing
  const v = Math.round(+val);
  if (!Number.isFinite(v)) { renderTEdit(); return; }
  const next = Math.min(DUR_MAX[kind], Math.max(1, v));
  const t = T(), affects = (t.mode === 'focus') === (kind === 'focusMin');
  const fresh = !t.running && t.left === null;
  const elapsed = affects && !fresh ? phaseMs() - remaining() : 0;   // time already elapsed in this phase
  state[kind] = next;
  if (affects && !fresh) {
    const left = next * 60000 - elapsed;
    if (left <= 0) {                     // new duration already exceeded → the phase ends now
      if (t.running) t.endsAt = Date.now();
      phaseEnd();
    } else if (t.running) t.endsAt = Date.now() + left;
    else t.left = left;
  }
  T().at = Date.now();   // the new duration applies on the other devices too
  save(); applyTimerSettings(); renderTimer(); scheduleEnd(); renderTEdit();
}
function renderTEdit() {
  $('teFocus').value = state.focusMin; $('teBreak').value = state.breakMin;
  document.querySelectorAll('.teChips').forEach(g => g.querySelectorAll('button').forEach(b => b.setAttribute('aria-pressed', +b.textContent === state[g.dataset.kind])));
}
function openTEdit(open) {
  $('tEdit').hidden = !open; $('tTime').setAttribute('aria-expanded', open);
  if (open) { renderTEdit(); (document.querySelector('.teChips[data-kind=' + (T().mode === 'focus' ? 'focusMin' : 'breakMin') + '] [aria-pressed=true]') || $(T().mode === 'focus' ? 'teFocus' : 'teBreak')).focus(); }
}
$('tTime').onclick = () => openTEdit($('tEdit').hidden);
document.querySelectorAll('.teChips').forEach(g => g.addEventListener('click', e => { const b = e.target.closest('button'); if (b) setDuration(g.dataset.kind, b.textContent); }));
$('teFocus').onchange = e => setDuration('focusMin', e.target.value);
$('teBreak').onchange = e => setDuration('breakMin', e.target.value);
document.addEventListener('pointerdown', e => { if (!$('tEdit').hidden && !e.target.closest('#tEdit, #tTime')) openTEdit(false); });
addEventListener('keydown', e => {
  if (e.key === 'Escape' && !$('tEdit').hidden) { openTEdit(false); $('tTime').focus(); e.stopImmediatePropagation(); e.preventDefault(); }
  const chip = e.target.closest?.('.teChips button');
  if (chip && ['ArrowLeft', 'ArrowRight', 'ArrowUp', 'ArrowDown'].includes(e.key)) {
    e.preventDefault(); e.stopImmediatePropagation();
    const rows = [...document.querySelectorAll('#tEdit .teChips')], r = rows.indexOf(chip.parentElement), btns = [...chip.parentElement.children], i = btns.indexOf(chip);
    if (e.key === 'ArrowLeft' || e.key === 'ArrowRight') btns[(i + (e.key === 'ArrowRight' ? 1 : btns.length - 1)) % btns.length].focus();
    else { const o = rows[(r + 1) % rows.length].children; o[Math.min(i, o.length - 1)].focus(); }
    return;
  }
  if (chip && e.key === 'Enter') { e.preventDefault(); e.stopImmediatePropagation(); setDuration(chip.parentElement.dataset.kind, chip.textContent); openTEdit(false); $('tTime').focus(); return; }
  if (e.key === 'Enter' && e.target.closest?.('#tEdit input')) { e.target.dispatchEvent(new Event('change')); openTEdit(false); $('tTime').focus(); e.preventDefault(); e.stopImmediatePropagation(); }
}, true);

/* ---------- Edit the current task with a click ---------- */
function startEdit() {
  if (pausing || editing || !state.now.length) return;
  editing = true;
  const t = $('task');
  t.contentEditable = 'true'; t.focus();
  const r = document.createRange(); r.selectNodeContents(t); r.collapse(false);
  const sel = getSelection(); sel.removeAllRanges(); sel.addRange(r);
}
function endEdit(keep) {
  if (!editing) return;
  editing = false;
  const t = $('task');
  t.contentEditable = 'false';
  const v = t.textContent.replace(/\s+/g, ' ').trim();
  if (keep && v && state.now.length) {
    if (state.timer.task === state.now[0]) state.timer.task = v;   // renaming doesn't reset the timer
    const c = state.colors[state.now[0]];
    if (c) { delete state.colors[state.now[0]]; state.colors[v] = c; }
    const ms = state.spent[state.now[0]];                           // focus time moves along
    if (ms) { delete state.spent[state.now[0]]; state.spent[v] = ms; }
    const nt = state.notes[state.now[0]];                           // note moves along
    if (nt && v !== state.now[0]) { delete state.notes[state.now[0]]; state.notes[v] = nt; }
    state.now[0] = v; save();
  }
  render();
}
$('task').addEventListener('click', startEdit);
$('task').addEventListener('keydown', e => {
  if (!editing) { if ((e.key === 'Enter' && !e.ctrlKey && !e.metaKey) || e.key === 'F2') { e.preventDefault(); e.stopPropagation(); startEdit(); } return; }
  if (e.key === 'Enter') { e.preventDefault(); endEdit(true); }
  if (e.key === 'Escape') { e.preventDefault(); endEdit(false); }
});
$('task').addEventListener('blur', () => endEdit(true));
$('task').addEventListener('paste', e => {   // paste plain text only
  if (!editing) return;
  e.preventDefault();
  document.execCommand('insertText', false, e.clipboardData.getData('text/plain'));
});

/* ---------- Board: Current (max. 3, top = focus) · Backlog · Later – side by side ---------- */
const MAX_NOW = 3;
const COLS = ['now', 'backlog', 'later'];
const COL = {
  now:     { name: tr('now'), empty: tr('emptyNow') },
  backlog: { name: tr('backlog'), empty: tr('emptyBacklog') },
  later:   { name: tr('later'), empty: tr('emptyLater') }
};
// colours for tasks (keys 1–6, 0 = none)
const TASK_COLORS = {
  red: { name: tr('colorNames').red, c: '#e5484d' }, orange: { name: tr('colorNames').orange, c: '#f76b15' }, yellow: { name: tr('colorNames').yellow, c: '#e8b800' },
  green: { name: tr('colorNames').green, c: '#30a46c' }, blue: { name: tr('colorNames').blue, c: '#3e8ed0' }, purple: { name: tr('colorNames').purple, c: '#8e4ec6' }
};
const COLOR_KEYS = Object.keys(TASK_COLORS);
// More than 3 in “Now” (e.g. from a link) → the rest moves to the start of “Next”
if (state.now.length > MAX_NOW) { state.backlog.unshift(...state.now.splice(MAX_NOW)); save(); }
const shown = c => c !== 'later' || state.laterOpen;   // Someday is collapsed until expanded
$('foldLater').onclick = () => { state.laterOpen = !state.laterOpen; save(); if (sel?.col === 'later' && !state.laterOpen) sel = null; renderBoard(); };
let sel = null;         // { col, i } – row selected via keyboard
const openNotes = new Set();   // notes expanded in the board (only while the app is open)
let warnTimer = null;

function renderBoard() {
  if (sel && !state[sel.col][sel.i]) sel = state[sel.col].length ? { col: sel.col, i: state[sel.col].length - 1 } : null;
  COLS.forEach(renderCol);
  $('clearAll').hidden = !state.backlog.length;
  $('histCount').textContent = state.history.length || '';
  $('histBtn').hidden = !state.history.length;
  if ($('histOv').classList.contains('open')) renderHistory();
  document.querySelector('.rowi.sel')?.scrollIntoView({ block: 'nearest' });
  renderSelKeys();
}
// Bottom of the board: the shortcuts that apply to the selected row (keyboard/mouse only)
function renderSelKeys() {
  const box = $('selKeys');
  if (!sel || touch) { box.textContent = ''; return; }
  dismissBoardTip();   // whoever selects has understood it
  const k = (key, what) => `<kbd>${key}</kbd>${what}`;
  const said = document.createElement('span'); said.className = 'srOnly';   // screen readers only: what is selected
  said.textContent = tr('selSaid', state[sel.col][sel.i] || '', COL[sel.col].name, sel.i + 1, state[sel.col].length) + ' ';
  box.innerHTML = [
    k('E', tr('kDone')),
    sel.col === 'now' && sel.i > 0 && k('F', tr('kFocus')),
    k(tr('kArrow'), tr('kMove')), k('1–6', tr('kColor')), k('Enter', tr('kMenu')), k(tr('kDel'), tr('kDelete'))
  ].filter(Boolean).join(' · ');
  box.prepend(said);
}
// One-time tip on first opening the board (not on touch)
function dismissBoardTip() {
  $('boardTip').hidden = true;
  if (!state.boardTip) { state.boardTip = true; save(); }
}
$('boardTipOk').onclick = dismissBoardTip;
function renderCol(col) {
  const n = state[col].length;
  $('num-' + col).textContent = n;
  $('unit-' + col).textContent = col === 'now' ? `/ ${MAX_NOW}` : '';
  if (col === 'later') {
    document.querySelector('.col[data-col=later]').classList.toggle('folded', !state.laterOpen);
    $('foldLater').setAttribute('aria-expanded', !!state.laterOpen);
    $('foldLater').title = tr(state.laterOpen ? 'foldHide' : 'foldShow'); $('foldLater').setAttribute('aria-label', $('foldLater').title);
  }
  if (!(col === 'now' && warnTimer)) { $('sub-' + col).textContent = ''; $('sub-' + col).classList.remove('warn'); }

  const list = $('list-' + col); list.innerHTML = '';
  list.classList.toggle('isEmpty', !n);
  if (!n) {
    const e = document.createElement('div'); e.className = 'emptyRow'; e.title = COL[col].empty;
    list.appendChild(e); return;
  }
  state[col].forEach((text, i) => {
    const row = document.createElement('div');
    row.className = 'rowi' + (sel && sel.col === col && sel.i === i ? ' sel' : '');
    row.dataset.col = col; row.dataset.i = i;
    // Circle at the start: one click completes the task (briefly show it checked, then gone – undo in the notice)
    const chk = document.createElement('button'); chk.type = 'button'; chk.className = 'chk';
    chk.title = tr('chkTitle'); chk.setAttribute('aria-label', tr('doneFor', text));
    chk.innerHTML = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><path d="M6.5 12.5l3.5 3.5 7.5-8"/></svg>';
    chk.onclick = e => {
      e.stopPropagation(); if (row.classList.contains('checked')) return;
      row.classList.add('checked');
      setTimeout(() => { const at = state[col].indexOf(text); if (at >= 0) completeIn(col, at); }, 260);
    };
    row.appendChild(chk);
    const color = TASK_COLORS[state.colors[text]];
    if (color) { const d = document.createElement('span'); d.className = 'dot'; d.style.background = color.c; d.title = color.name; row.appendChild(d); }
    if (col === 'now') { const r = document.createElement('span'); r.className = 'rank'; r.textContent = i + 1; r.setAttribute('aria-hidden', 'true'); row.appendChild(r); }
    const span = document.createElement('span'); span.className = 't'; span.textContent = text;
    row.appendChild(span);
    if (col === 'now' && i === 0 && !state.doneText) {
      row.classList.add('focus');
      row.title = tr('focusTagTitle');   // the 1 is shown on the home screen
    }
    const note = state.notes[text]?.trim() ? state.notes[text] : '', noteOpen = !!note && openNotes.has(text);
    if (note) { const d = document.createElement('button'); d.type = 'button'; d.className = 'noteI'; d.title = tr(noteOpen ? 'noteHide' : 'noteShow'); d.setAttribute('aria-label', tr(noteOpen ? 'noteHide' : 'noteShow'));
      d.setAttribute('aria-expanded', String(noteOpen));
      d.innerHTML = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M5 6h14M5 11h14M5 16h9"/></svg>';
      d.onclick = e => { e.stopPropagation(); if (openNotes.has(text)) openNotes.delete(text); else openNotes.add(text); renderCol(col); };
      row.appendChild(d); }
    const live = focusRunning(text);        // focus timer is currently running for this task
    const dur = durText(spentNow(text), live);   // previous focus time, small before the ⋯
    if (dur) { const d = document.createElement('span'); d.className = 'dur'; d.textContent = dur; d.title = tr('durSoFar'); row.appendChild(d); }
    if (live) row.dataset.live = '';
    const more = document.createElement('button'); more.type = 'button'; more.className = 'more';
    more.title = tr('actions'); more.setAttribute('aria-label', tr('actionsFor', text)); more.setAttribute('aria-haspopup', 'menu');
    more.innerHTML = '<svg viewBox="0 0 24 24" fill="currentColor"><circle cx="5" cy="12" r="1.8"/><circle cx="12" cy="12" r="1.8"/><circle cx="19" cy="12" r="1.8"/></svg>';
    more.onclick = e => { e.stopPropagation(); openMenu(col, i, more); };
    row.appendChild(more);
    row.addEventListener('contextmenu', e => {   // right-click opens the same menu (not on long press on touch)
      e.preventDefault();
      if (lastPointer !== 'mouse') return;
      openMenu(col, i, null, e.clientX, e.clientY);
    });
    row.addEventListener('pointerdown', e => dragDown(e, col, i, row));
    list.appendChild(row);
    if (noteOpen) { row.classList.add('noteOpen'); const nb = document.createElement('div'); nb.className = 'noteBox'; nb.textContent = note; list.appendChild(nb); }
  });
}

/* ---------- Action menu (⋯ / right-click / Enter) ---------- */
let menuFor = null;
function openMenu(col, i, anchor, x, y) {
  closeMenu();
  const text = state[col][i]; if (text == null) return;
  menuFor = { col, i, anchor };
  const m = $('rowMenu'); m.innerHTML = '';
  const item = (label, key, fn, cls) => {
    const b = document.createElement('button'); b.type = 'button'; b.className = 'mi' + (cls ? ' ' + cls : ''); b.setAttribute('role', 'menuitem');
    b.textContent = label;
    if (key) { const k = document.createElement('kbd'); k.textContent = key; b.appendChild(k); }
    b.onclick = () => { closeMenu(); fn(); };
    m.appendChild(b);
  };
  const isFocus = col === 'now' && i === 0 && !state.doneText;
  item(tr('mDone'), touch ? '' : 'E', () => completeIn(col, i));
  if (col === 'now' && !isFocus) item(tr('mSetFocus'), touch ? '' : 'F', () => setFocus(i));
  if (i > 0) item('↑ ' + tr('mUp'), touch ? '' : '⇧↑', () => moveWithin(col, i, i - 1));
  if (i < state[col].length - 1) item('↓ ' + tr('mDown'), touch ? '' : '⇧↓', () => moveWithin(col, i, i + 1));
  m.appendChild(document.createElement('hr'));
  COLS.filter(c => c !== col).forEach(c => item(tr('mMoveTo', COL[c].name), '', () => moveTo(col, i, c)));
  m.appendChild(document.createElement('hr'));
  const lbl = document.createElement('div'); lbl.className = 'mlabel'; lbl.textContent = tr('mColor'); m.appendChild(lbl);
  const sw = document.createElement('div'); sw.className = 'swatches';
  const cur = state.colors[text];
  const swatch = (key, title) => {
    const b = document.createElement('button'); b.type = 'button'; b.title = title; b.setAttribute('aria-label', tr('mColorAria', title));
    if (key) b.style.background = TASK_COLORS[key].c; else { b.className = 'none'; b.textContent = '×'; }
    if ((cur || null) === key) b.classList.add('on');
    b.onclick = () => { closeMenu(); setColor(text, key); };
    sw.appendChild(b);
  };
  COLOR_KEYS.forEach((k, n) => swatch(k, TASK_COLORS[k].name + (touch ? '' : ` (${n + 1})`)));
  swatch(null, tr('mNoColor') + (touch ? '' : ' (0)'));
  m.appendChild(sw);
  m.appendChild(document.createElement('hr'));
  item(tr('mDelete'), touch ? '' : tr('kDel'), () => deleteAt(col, i), 'danger');

  m.hidden = false;
  if (anchor) { anchor.setAttribute('aria-expanded', 'true'); const r = anchor.getBoundingClientRect(); x = r.right; y = r.bottom + 6; }
  const w = m.offsetWidth, h = m.offsetHeight;
  // right-aligned below the ⋯, but always on screen
  let left = anchor ? x - w : x, top = y;
  if (top + h > innerHeight - 8) top = Math.max(8, (anchor ? anchor.getBoundingClientRect().top - 6 : y) - h);
  m.style.left = Math.min(Math.max(8, left), innerWidth - w - 8) + 'px';
  m.style.top = top + 'px';
  m.querySelector('button').focus({ preventScroll: true });
}
function closeMenu() {
  if (!menuFor) return;
  menuFor.anchor?.setAttribute('aria-expanded', 'false');
  menuFor = null; $('rowMenu').hidden = true;
}
document.addEventListener('pointerdown', e => { if (menuFor && !e.target.closest('#rowMenu, .more')) closeMenu(); }, true);
$('rowMenu').addEventListener('keydown', e => {   // arrow keys in the menu
  if (e.key !== 'ArrowDown' && e.key !== 'ArrowUp') return;
  e.preventDefault(); e.stopPropagation();
  const items = [...$('rowMenu').querySelectorAll('button')];
  const j = items.indexOf(document.activeElement) + (e.key === 'ArrowDown' ? 1 : -1);
  items[(j + items.length) % items.length].focus();
});
function setColor(text, key) {
  if (key) state.colors[text] = key; else delete state.colors[text];
  save(); render();
}
function deleteAt(col, i) {
  undoable(tr('deleted', state[col][i]));
  state[col].splice(i, 1); save(); render();
}

function warn(msg) {
  clearTimeout(warnTimer);
  $('sub-now').textContent = msg; $('sub-now').classList.add('warn');
  warnTimer = setTimeout(() => { warnTimer = null; renderBoard(); }, 2500);
}
function canAdd() { return true; }   // every direction allowed; a full “Now” gives up its last task
function moveTo(from, i, to, at) {
  const [item] = state[from].splice(i, 1);
  state[to].splice(at ?? state[to].length, 0, item);
  if (to === 'now' && (at ?? state.now.length - 1) === 0) state.doneText = null;
  const over = state.now.length > MAX_NOW ? state.now.splice(MAX_NOW) : [];
  if (over.length) state.backlog.unshift(...over);
  save(); render();
  if (over.length) infoToast(tr('bumped', over[0]));
  return true;
}
// Within a section one up/down (for touch via the menu)
function moveWithin(col, i, j) {
  const l = state[col]; if (j < 0 || j >= l.length) return;
  [l[i], l[j]] = [l[j], l[i]]; if (col === 'now' && (i === 0 || j === 0)) state.doneText = null;
  save(); render();
}
function infoToast(msg) { undoSnap = null; toastAct = null; $('toast').classList.remove('long'); $('toastMsg').textContent = msg; $('undoBtn').hidden = true; $('toast').classList.add('show'); clearTimeout(toastTimer); toastTimer = setTimeout(hideToast, 4000); }
function completeAt(i) {
  if (i === 0 && !state.doneText) { finishTask(); return; }   // focus completed → home screen pauses
  undoable(tr('toastDone', state.now[i]));
  logDone(state.now[i]); state.now.splice(i, 1); save(); render();
}
// Complete from any board section (circle at the start, E key, menu)
function completeIn(col, i) {
  if (col === 'now') return completeAt(i);
  undoable(tr('toastDone', state[col][i]));
  logDone(state[col][i]); state[col].splice(i, 1); save(); render();
}
function setFocus(i) {
  const [t] = state.now.splice(i, 1);
  state.now.unshift(t);
  state.doneText = null;                   // deliberately chosen → done display gone
  save(); render();
}

/* ---------- Dragging: mouse immediately, touch after a short hold (otherwise it scrolls) ---------- */
let lastPointer = 'mouse';
let pd = null;   // { col, i, row, x, y, id, active, timer, ghost, dx, dy, to, at }
addEventListener('pointerdown', e => { lastPointer = e.pointerType; }, true);
function dragDown(e, col, i, row) {
  if (e.button !== 0 || e.target.closest('button')) return;
  closeMenu();
  pd = { col, i, row, x: e.clientX, y: e.clientY, id: e.pointerId, active: false, type: e.pointerType, to: null, at: 0 };
  if (e.pointerType !== 'mouse') pd.timer = setTimeout(() => pd && startDrag(pd.x, pd.y), 160);   // hold briefly, then it drags (longer = sluggish, shorter = scrolling accidentally starts a drag)
}
function startDrag(x, y) {
  const r = pd.row.getBoundingClientRect();
  pd.active = true; pd.dx = x - r.left; pd.dy = y - r.top; pd.key = null; pd.raf = 0;
  sel = null; document.querySelector('.rowi.sel')?.classList.remove('sel');
  const g = pd.row.cloneNode(true); g.classList.add('dragGhost'); g.classList.remove('sel');
  g.style.width = r.width + 'px'; document.body.appendChild(g); pd.ghost = g;
  pd.line = document.createElement('div'); pd.line.className = 'dropline';
  pd.row.classList.add('dragging'); document.body.classList.add('dragActive');
  if (navigator.vibrate && pd.type === 'touch' && navigator.userActivation?.hasBeenActive) navigator.vibrate(10);
  pd.cx = x; pd.cy = y; dragFrame();
  autoScroll();
}
// remember the pointer, calculate at most once per frame (otherwise it stutters on the iPhone)
function dragMove(x, y) {
  pd.cx = x; pd.cy = y;
  if (!pd.raf) pd.raf = requestAnimationFrame(dragFrame);
}
function dragFrame() {
  if (!pd || !pd.active) return;
  pd.raf = 0;
  const x = pd.cx, y = pd.cy;
  pd.ghost.style.transform = `translate3d(${x - pd.dx}px, ${y - pd.dy}px, 0) rotate(1.5deg) scale(1.02)`;   // only move, no re-layout
  const colEl = [...document.querySelectorAll('#boardOv .col')].find(c => { const b = c.getBoundingClientRect(); return x >= b.left && x <= b.right && y >= b.top && y <= b.bottom; });
  let to = null, at = 0, reject = false;
  if (colEl) {
    const col = colEl.dataset.col;
    if (!canAdd(col, pd.col)) reject = true;
    else {
      const rows = [...$('list-' + col).querySelectorAll('.rowi:not(.dragging)')];
      at = rows.findIndex(r => { const b = r.getBoundingClientRect(); return y < b.top + b.height / 2; });
      if (at === -1) at = rows.length;
      to = col;
    }
  }
  const key = colEl ? colEl.dataset.col + (reject ? '!' : ':' + at) : '';
  if (key === pd.key) return;   // target unchanged → don't touch anything (no flicker)
  pd.key = key; pd.to = to; pd.at = at; pd.reject = reject;   // at: index in the data model (the dragged row doesn't count in its column)
  document.querySelectorAll('#boardOv .col').forEach(c => { c.classList.toggle('over', c === colEl && !reject); c.classList.toggle('reject', c === colEl && reject); });
  if (!to) { pd.line.remove(); return; }
  const list = $('list-' + to), rows = [...list.querySelectorAll('.rowi:not(.dragging)')];
  if (rows[at]) list.insertBefore(pd.line, rows[at]); else list.appendChild(pd.line);
}
function autoScroll() {   // scroll along at the top/bottom edge, faster the closer to the edge
  if (!pd || !pd.active) return;
  const under = document.elementFromPoint(pd.cx, pd.cy);
  const box = [under?.closest('.group'), document.querySelector('#boardOv .board'), document.querySelector('#boardOv .panel')].find(el => el && el.scrollHeight > el.clientHeight + 2);
  if (box) {
    const b = box.getBoundingClientRect(), edge = 64;
    const d = pd.cy < b.top + edge ? pd.cy - (b.top + edge) : pd.cy > b.bottom - edge ? pd.cy - (b.bottom - edge) : 0;
    if (d) {
      const before = box.scrollTop;
      box.scrollTop += Math.max(-16, Math.min(16, d / 4));
      if (box.scrollTop !== before) dragMove(pd.cx, pd.cy);
    }
  }
  requestAnimationFrame(autoScroll);
}
function clearDrop() {
  document.querySelectorAll('.dropline').forEach(el => el.remove());
  document.querySelectorAll('.col').forEach(c => c.classList.remove('over', 'reject'));
}
function endDrag(drop) {
  if (!pd) return;
  clearTimeout(pd.timer);
  const d = pd; pd = null;
  cancelAnimationFrame(d.raf);
  if (!d.active) {   // mouse click without dragging: select the row – then everything works via keys
    if (drop && d.type === 'mouse') { sel = { col: d.col, i: d.i }; renderBoard(); dismissBoardTip(); }
    return;
  }
  d.ghost.remove(); d.row.classList.remove('dragging'); document.body.classList.remove('dragActive'); clearDrop();
  if (drop && d.to) dismissBoardTip();   // dragged – understood
  if (drop && d.to) {
    if (d.to === d.col) {   // sort within the column
      const list = state[d.col], [item] = list.splice(d.i, 1);
      list.splice(d.at, 0, item);
      if (d.col === 'now' && (d.i === 0 || d.at === 0)) state.doneText = null;
      save(); render();
    } else moveTo(d.col, d.i, d.to, d.at);
  } else if (drop && d.reject) warn(tr('full'));
  else renderBoard();
}
addEventListener('pointermove', e => {
  if (!pd || e.pointerId !== pd.id) return;
  if (!pd.active) {
    const dist = Math.hypot(e.clientX - pd.x, e.clientY - pd.y);
    if (pd.type === 'mouse') { if (dist > 5) startDrag(pd.x, pd.y); }
    else if (dist > 10) { clearTimeout(pd.timer); pd = null; }   // finger moves before the hold → scrolling
    return;
  }
  dragMove(e.clientX, e.clientY);
});
addEventListener('pointerup', e => { if (pd && e.pointerId === pd.id) endDrag(true); });
addEventListener('pointercancel', () => endDrag(false));
// prevent page scrolling on touch while dragging
addEventListener('touchmove', e => { if (pd && pd.active) e.preventDefault(); }, { passive: false });

$('boardAdd').onclick = () => openAdd();   // board stays open – after adding you're back there
if (touch) {   // no keyboard shortcuts on touch – explain how to move instead
  document.querySelector('#boardOv .bfoot').hidden = true;   // footer for keyboard only – on touch the help is an i next to the title
}
$('boardOv').addEventListener('mousedown', e => { if (sel && !e.target.closest('.info, #rowMenu, #selKeys')) { sel = null; document.querySelector('.rowi.sel')?.classList.remove('sel'); renderSelKeys(); } });

/* Board shortcuts: arrows select, ⇧+arrow moves, E completes, F focus, Del deletes, N new */
function boardKey(e) {
  const k = e.key, shift = e.shiftKey;
  if (e.ctrlKey || e.metaKey || e.altKey) return false;
  if (k === 'n' || k === 'N' || k === '+') { openAdd(); return true; }
  const arrows = ['ArrowUp', 'ArrowDown', 'ArrowLeft', 'ArrowRight'];
  if (!sel) {   // the first key selects the top task of the first non-empty column
    if (!arrows.includes(k)) return false;
    const c = COLS.find(c => shown(c) && state[c].length);
    if (c) { sel = { col: c, i: 0 }; renderBoard(); }
    return true;
  }
  const { col, i } = sel, list = state[col], ci = COLS.indexOf(col);
  // on narrow screens the columns are stacked – ← → still counts as a column change there
  if (k === 'ArrowUp' || k === 'ArrowDown') {
    const up = k === 'ArrowUp', j = i + (up ? -1 : 1);
    if (j >= 0 && j < list.length) {
      if (shift) { [list[i], list[j]] = [list[j], list[i]]; if (col === 'now') state.doneText = null; save(); sel = { col, i: j }; render(); }
      else { sel = { col, i: j }; renderBoard(); }
      return true;
    }
    const to = COLS[ci + (up ? -1 : 1)]; if (!to) return true;
    if (shift) {   // across the border: to the end of the section above or the start of the section below
      if (moveTo(col, i, to, up ? state[to].length : 0)) {
        sel = shown(to) ? { col: to, i: up ? state[to].length - 1 : 0 } : (state[col].length ? { col, i: Math.min(i, state[col].length - 1) } : null);
        renderBoard();
      }
    } else {       // to the next visible, non-empty section
      for (let c = ci + (up ? -1 : 1); c >= 0 && c < COLS.length; c += up ? -1 : 1) {
        const cc = COLS[c];
        if (shown(cc) && state[cc].length) { sel = { col: cc, i: up ? state[cc].length - 1 : 0 }; renderBoard(); break; }
      }
    }
    return true;
  }
  if (k === 'ArrowLeft' || k === 'ArrowRight') {
    const step = k === 'ArrowLeft' ? -1 : 1;
    if (shift) {
      const to = COLS[ci + step]; if (!to) return true;
      if (moveTo(col, i, to)) { sel = shown(to) ? { col: to, i: state[to].length - 1 } : (state[col].length ? { col, i: Math.min(i, state[col].length - 1) } : null); renderBoard(); }
    } else {   // to the next non-empty column in this direction
      for (let c = ci + step; c >= 0 && c < COLS.length; c += step) {
        if (shown(COLS[c]) && state[COLS[c]].length) { sel = { col: COLS[c], i: Math.min(i, state[COLS[c]].length - 1) }; renderBoard(); break; }
      }
    }
    return true;
  }
  if (k === 'e' || k === 'E') { completeIn(col, i); renderBoard(); return true; }
  if ((k === 'f' || k === 'F') && col === 'now') { setFocus(i); sel = { col, i: 0 }; renderBoard(); return true; }
  if (k === 'Delete' || k === 'Backspace') { deleteAt(col, i); return true; }
  if (/^[0-6]$/.test(k)) { setColor(list[i], k === '0' ? null : COLOR_KEYS[+k - 1]); return true; }
  if (k === 'Enter') { const row = document.querySelector('.rowi.sel'); openMenu(col, i, row?.querySelector('.more')); return true; }
  return false;
}
function openBoard(hint) {
  if (state.tour === TOUR.length - 1) endTour();   // board found – the tour is done
  if (barMQ.matches && $('setOv').classList.contains('open')) close('setOv', true);
  $('boardHint').textContent = hint || '';
  sel = null;
  renderBoard(); open('boardOv');
  // On the first visit (once there is something to sort): briefly explain that rows can be dragged
  $('boardTipT').textContent = tr(touch ? 'boardTipTouch' : 'boardTipText');
  $('boardTip').hidden = state.boardTip || !COLS.some(c => state[c].length);
}

/* ---------- Day change: open the board for tidying up ---------- */
function checkNewDay() {
  const d = today();
  if (state.lastDay === d) return;
  const isNewDay = state.lastDay !== null;
  state.lastDay = d; save();
  if (isNewDay && state.backlog.length) openBoard(tr('newDay'));
}

/* ---------- Overlays ---------- */
const FOCUSABLE = 'button, input, select, textarea, a[href], [tabindex]:not([tabindex="-1"])';
const lastFocus = {};
document.querySelectorAll('.overlay').forEach(ov => {
  const p = ov.querySelector('.panel'); if (!p) return;
  p.setAttribute('role', 'dialog'); p.setAttribute('aria-modal', 'true'); p.tabIndex = -1;
  const h = p.querySelector('h2'); if (h) { h.id = h.id || ov.id + 'Title'; p.setAttribute('aria-labelledby', h.id); }
});
function open(id) {
  if (id !== 'addOv' && isLocked()) return;
  if (id === 'noteOv' && $('noteOv').classList.contains('open')) return;   // Android app during focus: only “New task”
  if (!$(id).classList.contains('open')) {
    lastFocus[id] = document.activeElement;
    // a newly opened dialog is always on top (e.g. the guide over the settings)
    if (document.querySelector('.overlay.open')) document.body.appendChild($(id));
  }
  $(id).classList.add('open');
  window.tourHideIf?.(); window.syncTabs?.();
  const p = $(id).querySelector('.panel');
  if (p && !p.contains(document.activeElement)) p.focus({ preventScroll: true });
}
// quiet: don't return focus (switching between tabs on the phone)
function close(id, quiet) {
  if (!$(id).classList.contains('open')) return;
  $(id).classList.remove('open'); window.syncTabs?.();
  if (id === 'welcome' && !state.welcomed) { state.welcomed = true; save(); }
  if (id === 'addOv') { clearTimeout(kbT); $('addOv').classList.remove('kbWait'); if (document.activeElement === $('addInput')) $('addInput').blur(); }
  if (id === 'noteOv') { clearTimeout(kbT); $('noteOv').classList.remove('kbWait'); if (document.activeElement === $('noteE')) $('noteE').blur(); noteFor = null; renderNotes(); }
  window.tourCheck?.();
  const back = lastFocus[id]; delete lastFocus[id];
  if (!quiet && back && document.contains(back) && !back.closest('.overlay:not(.open)')) back.focus({ preventScroll: true });
}
// Tab stays in the topmost open dialog
document.addEventListener('keydown', e => {
  if (e.key !== 'Tab') return;
  const top = [...document.querySelectorAll('.overlay.open')].pop(); if (!top) return;
  const els = [...top.querySelectorAll(FOCUSABLE)].filter(el => !el.disabled && el.offsetParent !== null && !el.closest('[hidden]'));
  if (!els.length) return;
  const first = els[0], last = els[els.length - 1], a = document.activeElement;
  if (e.shiftKey && (a === first || !top.contains(a) || a.classList.contains('panel'))) { e.preventDefault(); last.focus(); }
  else if (!e.shiftKey && (a === last || !top.contains(a))) { e.preventDefault(); first.focus(); }
});
document.querySelectorAll('.overlay').forEach(ov => {
  ov.addEventListener('click', e => { if ((e.target === ov && ov.id !== 'welcome') || e.target.hasAttribute('data-close')) close(ov.id); });
});
document.addEventListener('keydown', e => {
  if (MINI) { miniKey(e); return; }        // the popup has its own, few shortcuts
  if (editing) return;                     // no shortcuts while editing the task
  if (e.target.closest?.('#notes')) return;   // typing in the note opens nothing
  if (e.key === 'Escape' && menuFor) { const a = menuFor.anchor; closeMenu(); a?.focus(); return; }
  if (e.key === 'Escape' && pd) { endDrag(false); return; }
  if (e.key === 'Escape') { const top = [...document.querySelectorAll('.overlay.open')].pop(); if (top) close(top.id); return; }
  if (menuFor) return;
  const inField = e.target.closest?.('input, textarea, select, [contenteditable=true]');   // typing in fields doesn't trigger letter shortcuts
  // Home screen: Ctrl/⌘+Enter = Done (or Next task), B = Board
  if (!document.querySelector('.overlay.open')) {
    if (e.key === 'Enter' && (e.ctrlKey || e.metaKey)) {
      e.preventDefault();
      if (pausing) endPause(); else if (!$('done').hidden) finishTask(); else if (!$('next').hidden) $('next').click();
      return;
    }
    if (!inField && (e.key === 'b' || e.key === 'B') && !e.ctrlKey && !e.metaKey && !e.altKey) { e.preventDefault(); openBoard(); return; }
    if (!inField && (e.key === 'f' || e.key === 'F') && !e.ctrlKey && !e.metaKey && !e.altKey && (document.body.classList.contains('zen') || canZen())) { e.preventDefault(); zenToggle(); return; }
  }
  if ($('boardOv').classList.contains('open') && !$('addOv').classList.contains('open') && !$('histOv').classList.contains('open') && boardKey(e)) { e.preventDefault(); return; }
  // Space: start / pause the timer (only when nothing else has focus)
  if (e.key === ' ' && !document.querySelector('.overlay.open') && !e.target.closest?.('button, input, textarea, select, a, [contenteditable=true]') && timerVisible() && !e.ctrlKey && !e.metaKey && !e.altKey) {
    e.preventDefault(); $('tStart').click(); return;
  }
  // Just start typing: any letter/number key opens the input with that character
  if (!inField && e.key.length === 1 && e.key !== ' ' && !document.querySelector('.overlay.open') && !e.ctrlKey && !e.metaKey && !e.altKey) {
    e.preventDefault(); openAdd(e.key);
  }
});

const ADD_HINT = tr('addHint') + '\n' + (matchMedia('(pointer: coarse)').matches ? tr('addHintTouch') : tr('addHintKeys'));
$('addInfo').dataset.tip = ADD_HINT;
let kbT = null;
function openAdd(first) {
  const inp = $('addInput');
  inp.value = typeof first === 'string' ? first : '';
  $('addHint').textContent = '';
  suggHi = -1; renderSugg();
  // iPhone: park the field invisibly at the top when opening – then iOS pushes nothing up for the keyboard. Once the keyboard is there, it sits right above it
  if (touch && barMQ.matches && window.visualViewport) { $('addOv').classList.add('kbWait'); clearTimeout(kbT); kbT = setTimeout(() => kbReady(), 800); }
  open('addOv');
  inp.focus({ preventScroll: true }); inp.setSelectionRange(inp.value.length, inp.value.length);
}
$('add').onclick = () => openAdd();
// Enter: add and close – if “Now” is empty, it becomes the focus and the timer starts.
// more (Shift+Enter / “+ More”): add, the field stays open for the next one.
function submitAdd(v, more) {
  // don't add the same task twice
  const dup = COLS.find(c => state[c].includes(v));
  if (dup) { $('addHint').textContent = tr('dup', v, COL[dup].name); $('addInput').focus(); return; }
  if (more) {
    const toFocus = addTask(v);
    $('addInput').value = ''; suggHi = -1; renderSugg(); $('addInput').focus();
    $('addHint').textContent = toFocus ? tr('addedFocus', v) : tr('addedBacklog', v);
    flashRow(v);
    return;
  }
  const toFocus = !state.now.length;
  if (!toFocus) undoable(tr('notedBacklog', v));
  addTask(v);
  close('addOv');
  flashRow(v);
  if (toFocus) {
    if (state.doneText) clearDone();
    if (state.timerOn && !lockArmed()) startTimer();   // lock announced: start only via Play with a confirmation
  }
}
// In the board: briefly highlight the new row and scroll it into view
function flashRow(text) {
  if (!$('boardOv').classList.contains('open')) return;
  const row = [...document.querySelectorAll('#boardOv .rowi')].find(r => r.querySelector('.t')?.textContent === text);
  if (!row) return;
  row.scrollIntoView({ block: 'nearest' }); row.classList.remove('flash'); void row.offsetWidth; row.classList.add('flash');
}
$('addForm').onsubmit = e => {
  e.preventDefault();
  const v = $('addInput').value.trim();
  if (!v) { close('addOv'); return; }      // empty Enter = done
  submitAdd(v, false);
};
$('addMore').onmousedown = $('addGo').onmousedown = e => e.preventDefault();   // keyboard stays open (touch)
$('addMore').onclick = () => {
  const v = $('addInput').value.trim();
  if (v) submitAdd(v, true); else $('addInput').focus();
};
$('boardBtn').onclick = () => openBoard();
function openSettings() {
  if (barMQ.matches && $('boardOv').classList.contains('open')) close('boardOv', true);
  $('updMsg').textContent = ''; swVersion(); applyNotifySetting();
  setGo(setPage, false); open('setOv');   // continue where the user left off (e.g. Appearance)
}
$('settingsBtn').onclick = openSettings;
$('upNext').onclick = () => openBoard();
const showHelp = () => { $('helpBody').innerHTML = tr('helpHtml', touch, state.focusMin, state.breakMin); open('helpOv'); };
$('helpBtn').onclick = showHelp;
/* ---------- Settings: overview → sub-page (like on the iPhone) ---------- */
const SET_T = { main: 'settings', look: 'appearance', layout: 'layoutSec', timer: 'navTimer', sync: 'syncSec', move: 'moveSec', general: 'general' };
let setPage = 'main';
function setGo(pg, anim = true) {
  const from = setPage; setPage = pg;
  document.querySelectorAll('#setOv .sPage').forEach(p => { p.hidden = p.dataset.page !== pg; p.classList.remove('in', 'inB'); });
  const main = pg === 'main', cur = document.querySelector(`#setOv .sPage[data-page="${pg}"]`);
  $('setBack').hidden = main; $('setTitle').textContent = tr(SET_T[pg]); $('setOv').classList.toggle('sub', !main);
  $('setOv').querySelector('.panel').scrollTop = 0;
  if (anim) { void cur.offsetWidth; cur.classList.add(main ? 'inB' : 'in'); }
  if (main) { renderSetNav(); if (anim) $('setOv').querySelector(`[data-go="${from}"]`)?.focus({ preventScroll: true }); }
  else if (anim) $('setBack').focus({ preventScroll: true });
}
function renderSetNav() {
  $('nvLook').textContent = tileName(state.theme);
  $('nvTimer').textContent = state.timerOn ? `${state.focusMin} · ${state.breakMin} ${tr('minShort')}` : tr('valOff');
  $('nvSync').textContent = tr($('syncOn').hidden ? 'valOff' : 'valOn');
}
document.querySelectorAll('#setOv [data-go]').forEach(b => b.onclick = () => setGo(b.dataset.go));
$('setBack').onclick = () => setGo('main');
// Swiping left to right = back to the overview (like in iOS): the page follows the finger, past a third or with a fast swipe it goes back
(() => {
  const panel = $('setOv').querySelector('.panel'); let sw = null;
  const page = () => document.querySelector('#setOv .sPage:not([hidden])');
  panel.addEventListener('touchstart', e => {
    if (setPage === 'main' || e.touches.length !== 1 || e.target.closest('input, textarea, select, .seg, .hls')) { sw = null; return; }
    sw = { x: e.touches[0].clientX, y: e.touches[0].clientY, t: Date.now(), on: false };
  }, { passive: true });
  panel.addEventListener('touchmove', e => {
    if (!sw) return;
    const dx = e.touches[0].clientX - sw.x, dy = e.touches[0].clientY - sw.y;
    if (!sw.on) {
      if (Math.abs(dy) > 10 && Math.abs(dy) > Math.abs(dx)) { sw = null; return; }   // vertical → scroll normally
      if (dx < 12 || dx < Math.abs(dy) * 1.5) return;
      sw.on = true; sw.x += 12; page().style.transition = 'none';
    }
    e.preventDefault(); sw.dx = Math.max(0, e.touches[0].clientX - sw.x);
    page().style.transform = 'translateX(' + sw.dx + 'px)'; page().style.opacity = String(1 - Math.min(.5, sw.dx / panel.clientWidth));
  }, { passive: false });
  const end = () => {
    if (!sw?.on) { sw = null; return; }
    const pg = page(), fast = sw.dx / Math.max(1, Date.now() - sw.t) > .5, back = sw.dx > panel.clientWidth / 3 || (fast && sw.dx > 40); sw = null;
    pg.style.transition = 'transform .2s ease, opacity .2s ease';
    if (back) { pg.style.transform = 'translateX(' + panel.clientWidth + 'px)'; pg.style.opacity = '0'; setTimeout(() => { pg.style.cssText = ''; setGo('main'); }, 180); }
    else { pg.style.transform = ''; pg.style.opacity = ''; setTimeout(() => { pg.style.transition = ''; }, 220); }
  };
  panel.addEventListener('touchend', end); panel.addEventListener('touchcancel', end);
})();
$('helpOpen').onclick = showHelp;
$('done').onclick = finishTask;   // then the next one in Current moves into focus
$('clearAll').onclick = () => {
  if (!state.backlog.length) return;
  undoable(tr('cleared', state.backlog.length));
  state.backlog = []; save(); render();
};

/* ---------- Tour on the very first launch: three hints, can be ended any time, never comes back afterwards ----------
   Robust against unexpected input (several tasks, fast tapping, skipping, opening the board or settings directly):
   the step is always derived from the state; the bubble is re-checked and re-positioned after every render, open and close. */
const TOUR = [['add', 'tour1'], ['timer', 'tour3'], ['board', 'tour2']];   // add → task running → board
const tourBox = document.createElement('div'); tourBox.id = 'tour'; tourBox.hidden = true; tourBox.setAttribute('role', 'dialog');
document.body.appendChild(tourBox);
let tourKey = '', tourAt = 0, tourT = null;
const tourEl = id => id === 'board' ? (barMQ.matches ? $('tabBoard') : $('boardBtn')) : $(id);   // board: the tab at the bottom on phones
function tourVisible(el) {
  if (!el || el.hidden || el.offsetParent === null) return false;
  const r = el.getBoundingClientRect(); return r.width > 0 && r.bottom > 0 && r.top < innerHeight;
}
function tourHide() { tourBox.hidden = true; tourKey = ''; document.body.classList.remove('tourLow'); document.querySelectorAll('.tourOn').forEach(el => el.classList.remove('tourOn')); }
function endTour() {
  tourHide();
  if (state.tour >= TOUR.length) return;
  state.tour = TOUR.length; save();
  glowHints();
}
// Once: a few seconds after the tour, settings (on desktop then help) briefly light up
function glowHints() {
  if (state.glowed) return;
  state.glowed = true; save();
  const glow = (id, at) => setTimeout(() => { const el = $(id); if (!el?.offsetParent) return; el.classList.remove('glow'); void el.offsetWidth; el.classList.add('glow'); setTimeout(() => el.classList.remove('glow'), 2400); }, at);
  if (barMQ.matches) glow('tabOpt', 2500); else { glow('settingsBtn', 2500); glow('helpBtn', 5000); }
}
// Derive the step from the state, forward only: task present → timer; without timer or without a task in Now → board
function tourStep() {
  if (state.tour === 0 && (state.now.length || state.backlog.length || state.later.length || state.doneText || state.history.length)) state.tour = 1;
  if (state.tour === 1 && (!state.timerOn || (!state.now.length && !pausing))) state.tour = 2;
}
function showTour() {
  if (state.tour >= TOUR.length) { if (!tourBox.hidden) tourHide(); return; }
  const was = state.tour; tourStep(); if (state.tour !== was) save();
  const [id, key] = TOUR[state.tour], el = tourEl(id);
  // Under dialogs, while editing and dragging, or while the target isn't visible: bubble gone, the step stays
  if ($('welcome').classList.contains('open') || document.querySelector('.overlay.open') || editing || pd?.active || !tourVisible(el)) { tourHide(); return; }
  const k = state.tour + (barMQ.matches ? 'm' : 'd');
  if (k !== tourKey) {   // rebuild only for a new step
    tourKey = k; tourAt = performance.now();
    const first = state.tour === 0, last = state.tour === TOUR.length - 1;
    const guard = fn => () => { if (performance.now() - tourAt > 450) fn(); };   // a double tap doesn't immediately trigger the next button
    tourBox.innerHTML = '';
    const p = document.createElement('div'); p.textContent = tr(touch ? key + 'm' : key, state.focusMin, state.breakMin); tourBox.appendChild(p);
    const foot = document.createElement('div'); foot.className = 'tf';
    const n = document.createElement('span'); n.className = 'tn'; n.textContent = `${state.tour + 1}/${TOUR.length}`;
    const x = document.createElement('button'); x.type = 'button'; x.className = 'tx'; x.textContent = tr('tourSkip'); x.onclick = guard(endTour);
    const go = document.createElement('button'); go.type = 'button'; go.textContent = tr(first ? 'tourAdd' : last ? 'tourBoard' : 'tourNext');
    go.onclick = guard(first ? () => openAdd() : last ? () => { endTour(); openBoard(); } : () => { state.tour = 2; save(); showTour(); });
    foot.append(n, x, go); tourBox.appendChild(foot);
  }
  document.querySelectorAll('.tourOn').forEach(x => { if (x !== el) x.classList.remove('tourOn'); });
  el.classList.add('tourOn');
  tourBox.hidden = false; placeTour();
}
function placeTour() {
  if (tourBox.hidden || state.tour >= TOUR.length) return;
  const id = TOUR[state.tour][0], el = tourEl(id); if (!tourVisible(el)) { showTour(); return; }
  const r = el.getBoundingClientRect(), b = tourBox.getBoundingClientRect(), gap = 14;
  const fitsAbove = r.top - gap - b.height > 8, below = r.bottom + gap + b.height < innerHeight - 8 && !(id === 'timer' && fitsAbove);   // for the timer preferably above, otherwise the bubble covers the task
  const left = Math.min(innerWidth - b.width - 12, Math.max(12, r.left + r.width / 2 - b.width / 2));
  tourBox.style.left = left + 'px';
  tourBox.style.top = (below ? r.bottom + gap : r.top - gap - b.height) + 'px';
  tourBox.style.setProperty('--ax', Math.min(b.width - 16, Math.max(16, r.left + r.width / 2 - left)) + 'px');
  tourBox.classList.toggle('below', below); tourBox.classList.toggle('above', !below);
  document.body.classList.toggle('tourLow', tourBox.getBoundingClientRect().top > innerHeight / 2);   // bubble at the bottom: show notices at the top so nothing overlaps
}
addEventListener('resize', placeTour);
// check after render and close – and align again shortly after (dialogs and keyboard are fully gone by then)
window.tourCheck = () => { if (state.tour >= TOUR.length) return; clearTimeout(tourT); tourT = setTimeout(() => { showTour(); setTimeout(placeTour, 380); }, 30); };
window.tourHideIf = () => { if (state.tour < TOUR.length) tourHide(); };
// Start screen: “Let's go” → pick the look → tour
function welcomeNext() {
  if (!$('wStep2').hidden) return;
  const w = $('welcome');
  $('wStep1').hidden = true; $('wStep2').hidden = false;
  w.classList.add('step2', 'wLock'); setTimeout(() => w.classList.remove('wLock'), 400);   // a second tap doesn't immediately hit a tile
  renderThemes(); renderVariants();
  setTimeout(() => ($('wThemes').querySelector('.active') || $('welcomeGo2')).focus({ preventScroll: true, focusVisible: !touch }), 60);
}
function welcomeDone() {
  const w = $('welcome');
  if (!w.classList.contains('open') || w.classList.contains('wLock')) return;
  close('welcome');
}
$('welcomeGo').onclick = welcomeNext;
$('welcomeGo2').onclick = welcomeDone;
if (MINI) { /* Popup: no welcome and no tour – those come on the first opening of Mono itself */ }
else if (state.tour === 0 && !state.welcomed && !location.hash.startsWith('#take=')) {   // first opening: brief welcome, pick the look, then the tour
  $('welcome').classList.add('open'); setTimeout(() => $('welcomeGo').focus(), 50);
} else if (state.tour < TOUR.length) setTimeout(showTour, 600);

/* ---------- Narrow (iPhone): three views as tabs at the bottom – Home · Board · Settings ---------- */
// The bar never changes: Board and Settings are full-page views over the home screen there, Home closes them
function curView() { return $('setOv').classList.contains('open') ? 'opt' : $('boardOv').classList.contains('open') ? 'board' : 'start'; }
function syncTabs() {
  const v = curView();
  [['start', 'tabStart'], ['board', 'tabBoard'], ['opt', 'tabOpt']].forEach(([k, id]) => {
    const on = k === v; $(id).classList.toggle('on', on);
    if (on) $(id).setAttribute('aria-current', 'page'); else $(id).removeAttribute('aria-current');
  });
}
function showView(v) {
  if (v === curView()) {   // tapping the active tab again: scroll to top or back to the overview (like in iOS)
    if (v === 'board') document.querySelector('#boardOv .board').scrollTo({ top: 0, behavior: 'smooth' });
    if (v === 'opt') setGo('main');
    return;
  }
  if (v !== 'board' && $('boardOv').classList.contains('open')) close('boardOv', true);
  if (v !== 'opt' && $('setOv').classList.contains('open')) close('setOv', true);
  if (v === 'board') openBoard();
  if (v === 'opt') openSettings();
}
$('tabStart').onclick = () => showView('start');
$('tabBoard').onclick = () => showView('board');
$('tabOpt').onclick = () => showView('opt');
syncTabs();

// Keyboard on phones: remember the visible height so the input field sits right above it
const vv = window.visualViewport;
let kbUp = false;
function kbReady() { clearTimeout(kbT); $('addOv').classList.remove('kbWait'); $('noteOv').classList.remove('kbWait'); }
function fitVV() {
  if (!vv) return;
  const r = document.documentElement.style; r.setProperty('--vvH', vv.height + 'px'); r.setProperty('--vvTop', vv.offsetTop + 'px');
  const up = vv.height < document.documentElement.clientHeight - 120, add = $('addOv'), note = $('noteOv');   // on-screen keyboard is open
  if (up && (add.classList.contains('kbWait') || note.classList.contains('kbWait'))) kbReady();
  // Note: keyboard swiped away → done (saving already happens while typing)
  if (kbUp && !up && note.classList.contains('open') && !note.classList.contains('kbWait')) close('noteOv');
  // keyboard swiped away without typing anything → close the dialog (otherwise iOS would push the page up on the next tap)
  if (kbUp && !up && add.classList.contains('open') && !add.classList.contains('kbWait') && !$('addInput').value.trim()) close('addOv');
  kbUp = up;
  placeTour();
}
vv?.addEventListener('resize', fitVV); vv?.addEventListener('scroll', fitVV); fitVV();
// iOS must not move the page: if it does, move it back immediately
addEventListener('scroll', () => { if (scrollY || scrollX) scrollTo(0, 0); }, { passive: true });

/* ---------- Reset everything: tap twice, undo possible afterwards ---------- */
let resetArm = null;
$('resetBtn').onclick = () => {
  if (!resetArm) {
    $('resetBtn').textContent = tr('resetSure'); $('resetBtn').classList.add('sure');
    resetArm = setTimeout(() => { resetArm = null; $('resetBtn').textContent = tr('resetBtn'); $('resetBtn').classList.remove('sure'); }, 4000);
    return;
  }
  try { sessionStorage.setItem('mono-reset', JSON.stringify({ d: localStorage.getItem(KEY), s: localStorage.getItem('startpage-sync') })); } catch {}
  try { localStorage.removeItem(KEY); localStorage.removeItem('startpage-sync'); } catch {}   // sync is disconnected on this device, otherwise the tasks would come back
  location.reload();
};
(() => {
  let old; try { old = JSON.parse(sessionStorage.getItem('mono-reset')); sessionStorage.removeItem('mono-reset'); } catch {}
  if (!old) return;
  toastWith(tr('resetDone'), tr('undo'), () => {
    try { if (old.d) localStorage.setItem(KEY, old.d); if (old.s) localStorage.setItem('startpage-sync', old.s); } catch {}
    location.reload();
  }, 10000);
})();

/* ---------- App feel: persistent storage, offline; two-finger zoom stays allowed ---------- */
navigator.storage?.persist?.().catch(() => {});        // the browser shouldn't delete the data on its own
// swallow double taps next to controls (otherwise iOS zooms/selects)
let lastTap = 0;
document.addEventListener('touchend', e => {
  const t = Date.now(), ctl = e.target.closest('button, input, textarea, select, a, label, [contenteditable=true], .rowi');
  if (!ctl && t - lastTap < 320) e.preventDefault();
  lastTap = t;
}, { passive: false });
// detect iOS (iPadOS reports itself as a Mac with touch)
if (/iPhone|iPad|iPod/.test(navigator.userAgent) || (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1)) document.documentElement.classList.add('ios');

/* ---------- Share the app: WhatsApp directly, otherwise the system share menu ---------- */
const APP_URL = 'https://moritz249.github.io/startpage/';
const shareData = () => ({ title: 'Mono', text: tr('shareText'), url: APP_URL });
// icon as usual on the device: Apple box with arrow, otherwise the three connected dots
const apple = /iPhone|iPad|iPod|Macintosh/.test(navigator.userAgent);
$('shareIco').innerHTML = apple
  ? '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3v12M8 7l4-4 4 4M6 11H5v10h14V11h-1"/></svg>'
  : '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="18" cy="5" r="2.5"/><circle cx="6" cy="12" r="2.5"/><circle cx="18" cy="19" r="2.5"/><path d="M8.2 10.8l7.6-4.4M8.2 13.2l7.6 4.4"/></svg>';
// fallback menu: copy link, WhatsApp, Telegram, email
const msg = () => tr('shareText') + ' ' + APP_URL;
$('shareWa').href = 'https://wa.me/?text=' + encodeURIComponent(msg());
$('shareTg').href = 'https://t.me/share/url?url=' + encodeURIComponent(APP_URL) + '&text=' + encodeURIComponent(tr('shareText'));
$('shareMail').href = 'mailto:?subject=' + encodeURIComponent('Mono') + '&body=' + encodeURIComponent(msg());
// ===== Continue on another device: tasks compressed in the link (#take=…), no server. The part after # is never sent to GitHub. =====
const b64u = bytes => btoa(String.fromCharCode(...bytes)).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
const unb64u = str => Uint8Array.from(atob(str.replace(/-/g, '+').replace(/_/g, '/')), c => c.charCodeAt(0));
async function packTasks() {
  const json = JSON.stringify({ v: 1, now: state.now, backlog: state.backlog, later: state.later, doneText: state.doneText, colors: state.colors, notes: cleanNotes() });
  const raw = new TextEncoder().encode(json);
  if (!window.CompressionStream) return 'j' + b64u(raw);
  const z = new Uint8Array(await new Response(new Blob([raw]).stream().pipeThrough(new CompressionStream('deflate-raw'))).arrayBuffer());
  return 'z' + b64u(z);
}
async function unpackTasks(code) {
  let bytes = unb64u(code.slice(1));
  if (code[0] === 'z') bytes = new Uint8Array(await new Response(new Blob([bytes]).stream().pipeThrough(new DecompressionStream('deflate-raw'))).arrayBuffer());
  const d = JSON.parse(new TextDecoder().decode(bytes));
  const list = a => Array.isArray(a) ? a.filter(t => typeof t === 'string').map(t => t.slice(0, 200)) : [];
  return { now: list(d.now), backlog: list(d.backlog), later: list(d.later), doneText: typeof d.doneText === 'string' ? d.doneText : null, colors: d.colors && typeof d.colors === 'object' ? d.colors : {}, notes: safeNotes(d.notes) };
}
let moveLink = '';
$('moveBtn').onclick = async () => {
  const open = $('movePanel').hidden;
  $('movePanel').hidden = !open; $('moveBtn').setAttribute('aria-expanded', open);
  if (!open) return;
  $('moveToSync').hidden = !SYNC_URL || !!sync;   // people moving tasks to another device often actually need sync
  moveLink = APP_URL + '#take=' + await packTasks();
  try { $('moveQr').innerHTML = qrSvg(moveLink); $('moveHint').textContent = tr('moveScan'); }
  catch { $('moveQr').innerHTML = ''; $('moveHint').textContent = tr('moveTooBig'); }
};
$('moveToSync').onclick = () => setGo('sync');
$('moveShare').onclick = () => {
  const d = { title: 'Mono', url: moveLink };
  if (navigator.share && (!navigator.canShare || navigator.canShare(d))) navigator.share(d).catch(() => {});
  else location.href = 'mailto:?subject=Mono&body=' + encodeURIComponent(moveLink);
};
$('moveCopy').onclick = async () => {
  try { await navigator.clipboard.writeText(moveLink); }
  catch { const t = document.createElement('textarea'); t.value = moveLink; document.body.appendChild(t); t.select(); document.execCommand('copy'); t.remove(); }
  $('moveCopy').textContent = tr('copied');
  setTimeout(() => { $('moveCopy').textContent = tr('copyLink'); }, 2000);
};
async function takeFromHash() {
  const m = location.hash.match(/^#take=([A-Za-z0-9_-]+)/);
  if (!m) return;
  history.replaceState(null, '', location.pathname + location.search);   // remove the data from the address bar right away
  try {
    const d = await unpackTasks(m[1]);
    const n = d.now.length + d.backlog.length + d.later.length;
    undoable(tr('takeDone', n));   // remembers the old state → undo
    Object.assign(state, d); state.welcomed = true; save(); render(); updateStep();
  } catch { $('toastMsg').textContent = tr('takeBad'); $('undoBtn').hidden = true; $('toast').classList.add('show'); clearTimeout(toastTimer); toastTimer = setTimeout(hideToast, 5000); }
}
takeFromHash();
addEventListener('hashchange', takeFromHash);
function shareMenu(show) { $('shareMenu').hidden = !show; $('shareBtn').setAttribute('aria-expanded', show); }
$('shareBtn').onclick = () => {
  const d = shareData();
  if (navigator.share && (!navigator.canShare || navigator.canShare(d))) {
    navigator.share(d).catch(e => { if (e.name !== 'AbortError') shareMenu(true); });   // cancelled = do nothing
  } else shareMenu($('shareMenu').hidden);
};
$('shareCopy').onclick = async () => {
  try { await navigator.clipboard.writeText(APP_URL); }
  catch { const t = document.createElement('textarea'); t.value = APP_URL; document.body.appendChild(t); t.select(); document.execCommand('copy'); t.remove(); }
  $('shareCopy').textContent = tr('copied');
  setTimeout(() => { $('shareCopy').textContent = tr('copyLink'); }, 2000);
};

/* ---------- QR code (byte mode, error correction M, version 1–10) – small and without a library ---------- */
function qrMatrix(text) {
  const data = [...new TextEncoder().encode(text)];
  const ECC = [0, 10, 16, 26, 18, 24, 16, 18, 22, 22, 26], BLOCKS = [0, 1, 1, 1, 2, 2, 4, 4, 4, 5, 5];
  const rawModules = v => { let r = (16 * v + 128) * v + 64; if (v >= 2) { const n = Math.floor(v / 7) + 2; r -= (25 * n - 10) * n - 55; if (v >= 7) r -= 36; } return r; };
  let ver = 1;
  for (; ver <= 10; ver++) if (4 + (ver < 10 ? 8 : 16) + data.length * 8 <= (Math.floor(rawModules(ver) / 8) - ECC[ver] * BLOCKS[ver]) * 8) break;
  if (ver > 10) throw new Error('QR: zu lang');
  const cap = Math.floor(rawModules(ver) / 8) - ECC[ver] * BLOCKS[ver];
  // bits: mode 0100, length, data, terminator, padding bytes
  const bits = [], put = (v, n) => { for (let i = n - 1; i >= 0; i--) bits.push((v >>> i) & 1); };
  put(4, 4); put(data.length, ver < 10 ? 8 : 16); data.forEach(b => put(b, 8));
  put(0, Math.min(4, cap * 8 - bits.length)); put(0, (8 - bits.length % 8) % 8);
  for (let p = 0xEC; bits.length < cap * 8; p ^= 0xEC ^ 0x11) put(p, 8);
  const cw = []; for (let i = 0; i < bits.length; i += 8) cw.push(parseInt(bits.slice(i, i + 8).join(''), 2));
  // Reed–Solomon over GF(256)
  const mul = (x, y) => { let z = 0; for (let i = 7; i >= 0; i--) { z = (z << 1) ^ ((z >>> 7) * 0x11D); z ^= ((y >>> i) & 1) * x; } return z; };
  const deg = ECC[ver], div = new Array(deg).fill(0); div[deg - 1] = 1;
  for (let i = 0, root = 1; i < deg; i++, root = mul(root, 2)) for (let j = 0; j < deg; j++) { div[j] = mul(div[j], root); if (j + 1 < deg) div[j] ^= div[j + 1]; }
  const rem = d => { const r = new Array(deg).fill(0); d.forEach(b => { const f = b ^ r.shift(); r.push(0); div.forEach((c, i) => { r[i] ^= mul(c, f); }); }); return r; };
  const nb = BLOCKS[ver], raw = Math.floor(rawModules(ver) / 8), nShort = nb - raw % nb, shortLen = Math.floor(raw / nb);
  const blocks = [];
  for (let i = 0, k = 0; i < nb; i++) { const d = cw.slice(k, k + shortLen - deg + (i < nShort ? 0 : 1)); k += d.length; const e = rem(d); if (i < nShort) d.push(0); blocks.push(d.concat(e)); }
  const all = [];
  for (let i = 0; i < blocks[0].length; i++) blocks.forEach((b, j) => { if (i !== shortLen - deg || j >= nShort) all.push(b[i]); });
  // matrix with fixed patterns
  const size = ver * 4 + 17, M = [], F = [];
  for (let y = 0; y < size; y++) { M.push(new Array(size).fill(false)); F.push(new Array(size).fill(false)); }
  const set = (x, y, dark) => { M[y][x] = dark; F[y][x] = true; };
  for (let i = 0; i < size; i++) { set(6, i, i % 2 === 0); set(i, 6, i % 2 === 0); }
  [[3, 3], [size - 4, 3], [3, size - 4]].forEach(([cx, cy]) => {
    for (let dy = -4; dy <= 4; dy++) for (let dx = -4; dx <= 4; dx++) {
      const d = Math.max(Math.abs(dx), Math.abs(dy)), x = cx + dx, y = cy + dy;
      if (x >= 0 && x < size && y >= 0 && y < size) set(x, y, d !== 2 && d !== 4);
    }
  });
  if (ver > 1) {
    const n = Math.floor(ver / 7) + 2, step = Math.ceil((ver * 4 + 4) / (n * 2 - 2)) * 2, pos = [6];
    for (let p = ver * 4 + 10; pos.length < n; p -= step) pos.splice(1, 0, p);
    pos.forEach((a, i) => pos.forEach((b, j) => {
      if ((i === 0 && j === 0) || (i === 0 && j === n - 1) || (i === n - 1 && j === 0)) return;
      for (let dy = -2; dy <= 2; dy++) for (let dx = -2; dx <= 2; dx++) set(a + dx, b + dy, Math.max(Math.abs(dx), Math.abs(dy)) !== 1);
    }));
  }
  const format = mask => {
    const d = mask;   // error correction M = 00
    let r = d; for (let i = 0; i < 10; i++) r = (r << 1) ^ ((r >>> 9) * 0x537);
    const b = ((d << 10) | r) ^ 0x5412, bit = i => ((b >>> i) & 1) === 1;
    for (let i = 0; i <= 5; i++) set(8, i, bit(i));
    set(8, 7, bit(6)); set(8, 8, bit(7)); set(7, 8, bit(8));
    for (let i = 9; i < 15; i++) set(14 - i, 8, bit(i));
    for (let i = 0; i < 8; i++) set(size - 1 - i, 8, bit(i));
    for (let i = 8; i < 15; i++) set(8, size - 15 + i, bit(i));
    set(8, size - 8, true);
  };
  format(0);
  if (ver >= 7) {
    let r = ver; for (let i = 0; i < 12; i++) r = (r << 1) ^ ((r >>> 11) * 0x1F25);
    const b = (ver << 12) | r;
    for (let i = 0; i < 18; i++) { const dark = ((b >>> i) & 1) === 1, a = size - 11 + i % 3, c = Math.floor(i / 3); set(a, c, dark); set(c, a, dark); }
  }
  // place the data in a zigzag
  let k = 0;
  for (let right = size - 1; right >= 1; right -= 2) {
    if (right === 6) right = 5;
    for (let v = 0; v < size; v++) for (let j = 0; j < 2; j++) {
      const x = right - j, y = ((right + 1) & 2) === 0 ? size - 1 - v : v;
      if (!F[y][x] && k < all.length * 8) { M[y][x] = ((all[k >>> 3] >>> (7 - (k & 7))) & 1) === 1; k++; }
    }
  }
  // choose the mask with the lowest penalty score
  const MASKS = [(x, y) => (x + y) % 2 === 0, (x, y) => y % 2 === 0, x => x % 3 === 0, (x, y) => (x + y) % 3 === 0,
    (x, y) => (Math.floor(x / 3) + Math.floor(y / 2)) % 2 === 0, (x, y) => x * y % 2 + x * y % 3 === 0,
    (x, y) => (x * y % 2 + x * y % 3) % 2 === 0, (x, y) => ((x + y) % 2 + x * y % 3) % 2 === 0];
  const applyMask = m => { for (let y = 0; y < size; y++) for (let x = 0; x < size; x++) if (!F[y][x] && MASKS[m](x, y)) M[y][x] = !M[y][x]; };
  const penalty = () => {
    let p = 0, dark = 0;
    for (let y = 0; y < size; y++) for (let x = 0; x < size; x++) {
      if (M[y][x]) dark++;
      if (x < size - 1 && y < size - 1 && M[y][x] === M[y][x + 1] && M[y][x] === M[y + 1][x] && M[y][x] === M[y + 1][x + 1]) p += 3;
    }
    for (let a = 0; a < size; a++) for (const line of [i => M[a][i], i => M[i][a]]) {
      let run = 1; for (let i = 1; i <= size; i++) { if (i < size && line(i) === line(i - 1)) run++; else { if (run >= 5) p += run - 2; run = 1; } }
    }
    return p + Math.floor(Math.abs(dark * 20 - size * size * 10) / (size * size)) * 10;
  };
  let best = 0, bestP = Infinity;
  for (let m = 0; m < 8; m++) { applyMask(m); format(m); const p = penalty(); if (p < bestP) { bestP = p; best = m; } applyMask(m); }
  applyMask(best); format(best);
  return M;
}
function qrSvg(text) {
  const M = qrMatrix(text), n = M.length, q = 4;
  let d = '';
  M.forEach((row, y) => row.forEach((on, x) => { if (on) d += `M${x + q} ${y + q}h1v1h-1z`; }));
  return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${n + 2 * q} ${n + 2 * q}" shape-rendering="crispEdges" role="img"><rect width="100%" height="100%" fill="#fff"/><path d="${d}" fill="#000"/></svg>`;
}

/* ---------- Sync between devices: sync code + QR, end-to-end encrypted ----------
   The code (128 bits) stays on the device. The server only gets SHA-256('mono-id:'+code) as the ID and AES-GCM
   encrypted data (key = SHA-256('mono-key:'+code)). Tasks and the timer are synced (newest change wins), not the other settings.
   Server: see sync-worker/ in the project. If SYNC_URL is empty, the whole section is hidden. */
const SYNC_URL = SYNC_DEV_URL() || 'https://mono-sync.info249.workers.dev';   // Cloudflare Worker (sync-worker/)
function SYNC_DEV_URL() { try { return localStorage.getItem('startpage-sync-url'); } catch { return null; } }   // for testing without changing the code
const SKEY = 'startpage-sync';
const B32 = '0123456789abcdefghjkmnpqrstvwxyz';
let sync = (() => { try { return JSON.parse(localStorage.getItem(SKEY)); } catch { return null; } })();
let syncBusy = false, syncAgain = false, syncTimer = null, syncErr = false, applyingRemote = false;
const saveSync = () => { try { sync ? localStorage.setItem(SKEY, JSON.stringify(sync)) : localStorage.removeItem(SKEY); } catch {} };
const syncTimerOf = t => ({ mode: t.mode, running: !!t.running, endsAt: t.endsAt || 0, left: t.left ?? null, task: t.task ?? null, at: t.at || 0 });
// Payload format version. A client never writes over a payload with a higher v (it would lose what it doesn't know).
const SYNC_V = 1;
// Fields this web app understands. Everything else (e.g. from a newer app) is kept in sync.extra and sent back unchanged.
const SYNC_KNOWN = ['v', 'now', 'backlog', 'later', 'doneText', 'history', 'colors', 'spent', 'notes', 'timer', 'focusMin', 'breakMin', 'themes', 'themesDel'];
const syncExtraOf = d => Object.fromEntries(Object.entries(d || {}).filter(([k]) => !SYNC_KNOWN.includes(k)));
const syncPayload = () => JSON.stringify({ v: SYNC_V, now: state.now, backlog: state.backlog, later: state.later, doneText: state.doneText, history: state.history, colors: state.colors, spent: state.spent, notes: cleanNotes(),
  timer: syncTimerOf(T()), focusMin: state.focusMin, breakMin: state.breakMin,
  ...(state.syncThemes && { themes: state.custom, themesDel: state.customDel }),   // custom themes only if wanted
  ...syncExtraOf(sync?.extra) });
// Before unknown fields were kept, the server's last payload already sat in sync.last: take them from there once
if (sync && !sync.extra) { try { sync.extra = syncExtraOf(JSON.parse(sync.last)); } catch { sync.extra = {}; } }
const newSyncCode = () => [...crypto.getRandomValues(new Uint8Array(26))].map(b => B32[b & 31]).join('');
const normCode = s => (s || '').toLowerCase().replace(/o/g, '0').replace(/[il]/g, '1').replace(/u/g, 'v').replace(/[^0-9a-z]/g, '').split('').filter(c => B32.includes(c)).join('');
const fmtCode = c => c.match(/.{1,4}/g).join(' ');
const syncLink = c => APP_URL + '#sync=' + c;
const b64 = u8 => btoa(String.fromCharCode(...u8));
const unb64 = s => Uint8Array.from(atob(s), ch => ch.charCodeAt(0));
async function syncKeys(code) {
  const enc = new TextEncoder();
  const id = [...new Uint8Array(await crypto.subtle.digest('SHA-256', enc.encode('mono-id:' + code)))].map(b => b.toString(16).padStart(2, '0')).join('');
  const raw = await crypto.subtle.digest('SHA-256', enc.encode('mono-key:' + code));
  return { id, key: await crypto.subtle.importKey('raw', raw, 'AES-GCM', false, ['encrypt', 'decrypt']) };
}
async function encryptStr(key, s) {
  const iv = crypto.getRandomValues(new Uint8Array(12));
  const ct = new Uint8Array(await crypto.subtle.encrypt({ name: 'AES-GCM', iv }, key, new TextEncoder().encode(s)));
  const out = new Uint8Array(12 + ct.length); out.set(iv); out.set(ct, 12); return b64(out);
}
async function decryptStr(key, s) {
  const u = unb64(s);
  return new TextDecoder().decode(await crypto.subtle.decrypt({ name: 'AES-GCM', iv: u.slice(0, 12) }, key, u.slice(12)));
}
// The remote state wins; own tasks that are neither open nor done there are added to their section (Now only if there's room)
function mergeSync(remote, local) {
  const r = JSON.parse(JSON.stringify(remote));
  const open = new Set([...r.now, ...r.backlog, ...r.later]), done = new Set(r.history.map(h => h.t));
  ['now', 'backlog', 'later'].forEach(col => local[col].forEach(t => {
    if (open.has(t) || done.has(t)) return;
    (col === 'now' && r.now.length >= MAX_NOW ? r.backlog : r[col]).push(t); open.add(t);
    if (local.colors[t]) r.colors[t] = local.colors[t];
    if (local.spent[t]) r.spent[t] = local.spent[t];
    if (local.notes?.[t]) (r.notes ||= {})[t] = local.notes[t];
  }));
  const seen = new Set(r.history.map(h => h.t + '|' + h.at));
  local.history.forEach(h => { if (!seen.has(h.t + '|' + h.at)) r.history.push(h); });
  r.history.sort((a, b) => b.at - a.at); r.history = r.history.slice(0, 300);
  if ((local.timer?.at || 0) > (r.timer?.at || 0)) { r.timer = local.timer; r.focusMin = local.focusMin; r.breakMin = local.breakMin; }
  if (local.themes) { r.themesDel = [...new Set([...(r.themesDel || []), ...(local.themesDel || [])])]; r.themes = mergeThemes(r.themes, local.themes, r.themesDel); }
  return r;
}
function applySync(data) {
  applyingRemote = true;
  if (sync) sync.extra = syncExtraOf(data);   // unknown fields: keep them for the next upload, never in state
  const { themes: th, themesDel: thDel } = data;
  data = Object.fromEntries(Object.entries(data).filter(([k]) => SYNC_KNOWN.includes(k) && !['v', 'themes', 'themesDel'].includes(k)));
  if (state.syncThemes && (th || thDel)) {   // take over the other devices' custom themes
    state.customDel = [...new Set([...state.customDel, ...(thDel || [])])];
    state.custom = mergeThemes(state.custom, th, state.customDel);
    if (!tileOk(state.theme)) state.theme = 'papier';
    applyTheme();
  }
  if (data.timer) {
    const t = T(), nt = data.timer;
    const same = t.running && nt.running && t.mode === nt.mode && t.endsAt === nt.endsAt && t.task === nt.task;
    if (!same && t.runFrom) { creditFocus(); if (t.task) data.spent = { ...data.spent, [t.task]: Math.max(data.spent?.[t.task] || 0, state.spent[t.task] || 0) }; }
    data = { ...data, timer: { ...nt, runFrom: same ? t.runFrom : 0 } };
    if (!same) tAlert = '';
  }
  Object.assign(state, data); migrateDetails();
  while (state.now.length > MAX_NOW) state.backlog.unshift(state.now.pop());
  save(); render(); scheduleEnd(); applyTimerSettings();
  applyingRemote = false;
}
function syncSoon() {
  if (!SYNC_URL || !sync || applyingRemote || syncPayload() === sync.last) return;
  clearTimeout(syncTimer); syncTimer = setTimeout(syncNow, 1500);
}
async function syncNow() {
  if (!SYNC_URL || !sync) return;
  if (syncBusy) { syncAgain = true; return; }
  syncBusy = true;
  try {
    const { id, key } = await syncKeys(sync.code), url = SYNC_URL.replace(/\/$/, '') + '/v1/' + id;
    let remote = await fetch(url, { cache: 'no-store' }).then(r => { if (!r.ok) throw r; return r.json(); });
    for (let tries = 0; tries < 3; tries++) {
      if (remote.rev > sync.rev) {
        const theirs = JSON.parse(await decryptStr(key, remote.data)), mine = syncPayload();
        sync.newer = (+theirs.v || 0) > SYNC_V;   // written by a newer app: read it, but don't write over it
        const next = mine !== sync.last ? mergeSync(theirs, JSON.parse(mine)) : theirs;
        sync.rev = remote.rev; sync.last = JSON.stringify(theirs);
        if (JSON.stringify(next) !== mine) applySync(next);
      }
      const cur = syncPayload();
      if (cur === sync.last || sync.newer) break;
      const res = await fetch(url, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ base: sync.rev, data: await encryptStr(key, cur) }) });
      if (res.status === 409) { remote = await res.json(); continue; }   // another device was faster → merge, try again
      if (!res.ok) throw res;
      sync.rev = (await res.json()).rev; sync.last = cur; break;
    }
    sync.at = Date.now(); syncErr = false;
  } catch { syncErr = true; }
  finally {
    syncBusy = false; saveSync(); renderSync();
    if (syncAgain) { syncAgain = false; syncNow(); }
  }
}
function startSync(code) {
  sync = { code, rev: 0, last: null, at: 0, extra: sync?.extra || {} };   // "New code" takes the unknown fields along
  saveSync(); renderSync(); syncNow();
}
function renderSync() {
  if (!SYNC_URL) return;
  $('syncSec').hidden = false; $('navSync').hidden = false;
  $('syncOff').hidden = !!sync; $('syncOn').hidden = !sync;
  if (!sync) return;
  if ($('syncQr').dataset.code !== sync.code) { $('syncQr').innerHTML = qrSvg(syncLink(sync.code)); $('syncQr').dataset.code = sync.code; }
  $('syncCode').textContent = fmtCode(sync.code);
  const min = sync.at ? Math.floor((Date.now() - sync.at) / 60000) : -1;
  $('syncState').textContent = sync.newer ? tr('syncNewer') : syncErr ? tr('syncOffline') : !sync.at ? tr('syncConnecting') : min < 1 ? tr('syncOkNow') : tr('syncOkAgo', min);
  $('syncState').classList.toggle('bad', syncErr || !!sync.newer);
}
if (SYNC_URL) {
  // link from the QR code: take #sync=<code> and remove it from the address bar right away
  const fromHash = () => {
    const m = location.hash.match(/^#sync=([0-9a-z]+)/i);
    if (!m) return;
    history.replaceState(null, '', location.pathname + location.search);
    const code = normCode(m[1]);
    if (code.length === 26 && code !== sync?.code) startSync(code);
    // iPhone: QR codes always open Safari, never the home screen app → offer the code for pasting there
    if (code.length === 26 && document.documentElement.classList.contains('ios') && !navigator.standalone && !matchMedia('(display-mode: standalone)').matches)
      setTimeout(() => toastWith(tr('syncSafari'), tr('copyCode'), async () => {
        try { await navigator.clipboard.writeText(fmtCode(code)); } catch {}
        $('toastMsg').textContent = tr('copied'); $('undoBtn').hidden = true; clearTimeout(toastTimer); toastTimer = setTimeout(hideToast, 2500);
      }, 20000), 800);
  };
  addEventListener('hashchange', fromHash);
  $('syncStart').onclick = () => startSync(newSyncCode());
  $('syncJoin').onsubmit = e => {
    e.preventDefault();
    const v = $('syncInput').value, code = normCode(v.includes('#sync=') ? v.split('#sync=')[1] : v);   // code or whole link
    if (code.length !== 26) { $('syncInput').setAttribute('aria-invalid', 'true'); $('syncInput').focus(); return; }
    $('syncInput').value = ''; $('syncInput').removeAttribute('aria-invalid'); startSync(code);
  };
  $('syncInput').oninput = () => $('syncInput').removeAttribute('aria-invalid');
  $('syncCopy').onclick = async () => {
    try { await navigator.clipboard.writeText(syncLink(sync.code)); } catch {}
    $('syncCopy').textContent = tr('copied'); setTimeout(() => { $('syncCopy').textContent = tr('copyLink'); }, 2000);
  };
  $('syncCode').onclick = async () => {   // tap the code = copy (for pasting on the other device)
    try { await navigator.clipboard.writeText(fmtCode(sync.code)); } catch {}
    $('syncCode').textContent = tr('copied'); setTimeout(() => { $('syncCode').textContent = fmtCode(sync.code); }, 1500);
  };
  $('syncNew').onclick = async () => {   // the old code becomes invalid: delete the data there, create a new code
    const old = sync.code;
    startSync(newSyncCode());
    try { const { id } = await syncKeys(old); fetch(SYNC_URL.replace(/\/$/, '') + '/v1/' + id, { method: 'DELETE' }); } catch {}
  };
  $('syncStop').onclick = () => { sync = null; saveSync(); renderSync(); };
  renderSync();
  if (location.hash.startsWith('#sync=')) fromHash(); else syncNow();
  document.addEventListener('visibilitychange', () => { if (document.visibilityState === 'visible') syncNow(); });
  addEventListener('online', () => syncNow());
  setInterval(() => { if (document.visibilityState === 'visible') syncNow(); else renderSync(); }, 20000);
}
window.syncSoon = syncSoon;

/* ---------- Updates (service worker, as in smkfree) ---------- */
// Bump VERSION in sw.js on every change.
// On load/reload and when returning to the app, it checks automatically. A new version
// is applied right away as long as nothing has been tapped yet – otherwise the notice appears at the bottom.
let swReg = null, wantReload = false, touched = false;   // swReg is also used for timer notifications
function swVersion() {
  const c = navigator.serviceWorker?.controller;
  if (!c) { $('appVer').textContent = tr('local'); return; }
  const ch = new MessageChannel();
  ch.port1.onmessage = e => { $('appVer').textContent = String(e.data); };
  c.postMessage('version', [ch.port2]);
}
const swOk = 'serviceWorker' in navigator && location.protocol === 'https:';
const firstInstall = swOk && !navigator.serviceWorker.controller;
const swReady = swOk
  ? navigator.serviceWorker.register('sw.js', { updateViaCache: 'none' })
      .then(r => { swReg = r; if (!firstInstall) r.update().catch(() => {}); return r; }).catch(() => null)
  : Promise.resolve(null);
const checkUpdate = () => swReady.then(r => r?.update()).catch(() => {});
if (swOk) {
  navigator.serviceWorker.addEventListener('controllerchange', () => {
    if (firstInstall && !wantReload) { swVersion(); return; }
    const calm = !document.querySelector('.overlay.open') && !editing;
    if (wantReload || document.hidden || (calm && !touched)) location.reload();
    else $('upd').hidden = false;
  });
  ['pointerdown', 'keydown'].forEach(ev => addEventListener(ev, () => { touched = true; }, { capture: true, passive: true }));
  document.addEventListener('visibilitychange', () => {
    if (document.visibilityState === 'visible') { touched = false; checkUpdate(); }
  });
  setInterval(checkUpdate, 3600000);
}
$('updReload').onclick = () => location.reload();
$('updBtn').onclick = async () => {
  const msg = t => { $('updMsg').textContent = t; };
  const reg = await swReady;
  if (!reg) return msg(tr('onlineOnly'));
  if (!navigator.onLine) return msg(tr('noConn'));
  msg(tr('searching'));
  try { await reg.update(); } catch { return msg(tr('noConn')); }
  const nw = reg.installing || reg.waiting;
  if (!nw) return msg(tr('latest'));
  wantReload = true; msg(tr('loadingNew'));
  if (nw.state === 'installed') nw.postMessage('skipWaiting');
  nw.addEventListener('statechange', () => { if (nw.state === 'redundant') { wantReload = false; msg(tr('noConn')); } });
};

/* ---------- Startup ---------- */
applyTheme();
applyLayout();
applyFont();
applyTimerSettings();
applyTaskScale();
applyNotifySetting();
/* ---------- Several windows (tabs, extension popup): take over changes from another window ---------- */
// Otherwise the next save() here would overwrite what was just changed there (e.g. a task added in the popup)
addEventListener('storage', e => {
  if (e.key !== KEY || !e.newValue) return;
  let d; try { d = JSON.parse(e.newValue); } catch { return; }
  const t = T(), nt = d.timer || {};
  if (t.running !== nt.running || t.endsAt !== nt.endsAt || t.mode !== nt.mode) tAlert = '';
  Object.assign(state, d);
  render(); scheduleEnd();
});

/* ---------- Browser extension popup (?mini): task, timer, new task – board, notes, settings via ↗ in Mono ---------- */
function miniInit() {
  const m = document.createElement('div'); m.id = 'mini';
  m.innerHTML = `<button type="button" id="mOpen" title="${tr('miniOpen')}" aria-label="${tr('miniOpen')}"><svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path d="M6 3h7v7M13 3 4 12"/></svg></button>
    <div id="mTask" role="heading" aria-level="1"></div><div id="mBar" aria-hidden="true"><i></i></div>
    <div id="mRow"><div id="mClock"><small id="mMode"></small><span id="mTime"></span></div><button type="button" id="mPlay"></button><button type="button" id="mDone" title="${tr('doneTitle')}" aria-label="${tr('doneBtn')}"><svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m3 8.5 3.2 3L13 4.5"/></svg></button></div>
    <button type="button" id="mNext" hidden></button>
    <form id="mAdd" autocomplete="off"><input type="text" id="mIn" maxlength="200" placeholder="+ ${tr('newTask')}" aria-label="${tr('newTask')}"><kbd>Enter</kbd></form>`;
  document.body.prepend(m);
  m.append($('toast'));   // undo notice in the flow below the field instead of above it
  $('mPlay').onclick = () => $('tStart').click();
  $('mDone').onclick = () => finishTask();
  $('mNext').onclick = () => $('next').click();
  $('mAdd').onsubmit = e => {
    e.preventDefault();
    const v = $('mIn').value.trim();
    if (!v) return;
    const dup = COLS.find(c => state[c].includes(v));
    if (dup) { infoToast(tr('dup', v, COL[dup].name)); return; }
    const toFocus = !state.now.length;
    if (!toFocus) undoable(tr('notedBacklog', v));
    addTask(v); $('mIn').value = '';
    if (toFocus) { if (state.doneText) clearDone(); if (state.timerOn && !lockArmed()) startTimer(); }
  };
  // ↗: the extension brings an open Mono tab to the front or opens one (popup.js); without the extension just load Mono
  $('mOpen').onclick = () => { if (parent !== window) parent.postMessage('mono-open', '*'); else location.href = './'; };
  // report the height to the popup so it is exactly as big as the content
  if (parent !== window) new ResizeObserver(() => parent.postMessage({ monoH: Math.ceil(m.getBoundingClientRect().height) }, '*')).observe(m);
}
function renderMini() {
  if (!$('mini')) return;
  const has = !!state.now.length, done = !!state.doneText, show = timerVisible();
  const t = $('mTask');
  t.textContent = done ? state.doneText : has ? state.now[0] : $('task').textContent;   // without a task, the same sentence as on the home screen
  t.classList.toggle('empty', !has && !done); t.classList.toggle('paused', done);
  $('mRow').hidden = !has || done;
  $('mPlay').hidden = !show;
  $('mClock').style.visibility = show ? '' : 'hidden';
  if (show) {
    $('mMode').textContent = $('tMode').textContent; $('mTime').textContent = $('tTime').textContent;
    $('mPlay').innerHTML = $('tStart').innerHTML; $('mPlay').title = $('tStart').title; $('mPlay').setAttribute('aria-label', $('tStart').title);
  }
  $('mBar').hidden = $('tBar').hidden; $('mBar').firstChild.style.transform = $('tBar').firstChild.style.transform;
  $('mDone').hidden = $('done').hidden;
  $('mNext').hidden = $('next').hidden; $('mNext').textContent = $('next').textContent;
  [['mPlay', 'tStart'], ['mDone', 'done'], ['mNext', 'next']].forEach(([a, b]) => $(a).classList.toggle('isStep', $(b).classList.contains('isStep')));
}
function miniKey(e) {
  if (e.key === 'Enter' && (e.ctrlKey || e.metaKey)) {   // Ctrl/⌘+Enter = Done or continue, as on the home screen
    e.preventDefault();
    if (!$('mDone').hidden && !$('mRow').hidden) finishTask(); else if (!$('mNext').hidden) $('next').click();
    return;
  }
  if (e.target === $('mIn')) { if (e.key === 'Escape' && $('mIn').value) { e.preventDefault(); $('mIn').value = ''; } return; }
  if (e.ctrlKey || e.metaKey || e.altKey) return;
  if (e.key === ' ' && timerVisible() && !e.target.closest?.('button, a')) { e.preventDefault(); $('tStart').click(); return; }
  if (e.key.length === 1 && e.key !== ' ') $('mIn').focus();   // just start typing: the character lands in the field
}
if (MINI) miniInit();

save();
render();
tick();
scheduleEnd();
setInterval(tick, 1000);
</script>
</body>
</html>
```
