# Prompt zum Weitermachen

Ich habe eine kleine Aufgaben-App „Mono“ als einzelne HTML-Datei (HTML/CSS/JS, kein Framework, kein Server, Daten in localStorage), veröffentlicht als GitHub Page aus deploy/. Der komplette Code von deploy/index.html steht unten in dieser Datei.

Was sie aktuell kann:

**Startseite**
- Bereich "Jetzt": zeigt NUR die Fokus-Aufgabe (oberste in Current), groß und mittig. Kein „Jetzt“-Label mehr über der Aufgabe (nur noch der Farbpunkt, falls die Aufgabe eine Farbe hat; „Aufgabe erledigt“ erscheint weiterhin). Darunter die Knöpfe in zwei Reihen: oben groß allein „✓ Erledigt“ (bzw. „Nächste Aufgabe →“), darunter „+ Neue Aufgabe“ · „Board“ mit Spalten-Symbol (Umbruch über span.brk, nur sichtbar wenn Erledigt/Nächste da ist). Erledigt ist immer leicht in der Akzentfarbe getönt (--step 18 %), Neue Aufgabe und Board neutral; Symbole per CSS ::before, Kiosk ersetzt sie durch Emojis. Das Zahnrad (Einstellungen) steht immer fest oben rechts, der Hilfe-Knopf (i im Kreis, #helpBtn) fest unten rechts: Fenster #helpOv mit Kurzanleitung und allen Tastenkürzeln (Text in tr('helpHtml')), auch erreichbar über Einstellungen → App → „Anleitung & Kürzel“.
- App-Symbole: icons/icon-180, -192, -512 (Mint, gelber Kreis, dunkler Haken); icon-512 war beschädigt und wurde im Dez. 2026 neu gezeichnet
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
- Neue Aufgabe: "+" oder auf der Seite einfach lostippen (erste Taste landet im Feld). Enter (oder „Hinzufügen“) fügt hinzu und schließt: ist „Jetzt“ leer, wird die Aufgabe Fokus und der Timer startet (wenn eingeschaltet), sonst landet sie in „Demnächst“ (Hinweis unten mit Rückgängig). Shift+Enter oder „+ Weitere“ fügt hinzu und lässt das Feld offen für die nächste. Esc, leeres Enter oder × schließt. Steht die Aufgabe schon in einer Spalte, wird sie nicht doppelt angelegt (Hinweis im Fenster). Vorschläge aus der Erledigt-Liste verhalten sich genauso. Ziel: Aufgaben schnell aus dem Kopf bekommen

**Board** (Kanban, öffnet per "Board")
- Board als eine Liste von oben nach unten (Fenster max. 600 px breit, Höhe nach Inhalt): Jetzt (max. 2, oberste = FOKUS; ältere Daten mit 3 rücken einmalig nach Als Nächstes), Als Nächstes (Backlog), Irgendwann (Unwichtiges und was warten kann, standardmäßig aufgeklappt – Daten v4 stellt einmalig um –, einklappbar per Pfeil-Knopf #foldLater, state.laterOpen). Englisch: Now, Next, Someday. Datenschlüssel now/backlog/later bleiben (bis Dez. 2026: drei Spalten nebeneinander, Jetzt max. 3, Demnächst, Später). Kopf je Abschnitt: Symbol, Name, i-Symbol, kleine Zahl („2 / 2“ bzw. Anzahl). Tastatur: ↑ ↓ läuft über alle sichtbaren Abschnitte, ⇧ + ↑ ↓ sortiert und schiebt an der Grenze in den Abschnitt darüber/darunter; ziehen geht auch auf das eingeklappte Irgendwann. Unsichtbare Tooltips im Board sind display:none, sonst würde die Liste scrollbar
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
- Theme-Familien (FAMILIES, themeId() liefert das konkrete Theme): eine Kachel je Familie, darunter eine Wahl – Papier, Dracula (hell = Alucard), Catppuccin (Latte/Mocha) mit Hell / Dunkel / Automatisch (folgt dem System, Standard für neue Nutzer), Bauhaus mit Stil Raster / Quadrat / Stijl. Alte Wahl wird einmalig umgestellt. Akzentfarbe (state.accents, je konkretem Theme, nicht bei Glut und Standard): erster Kreis = Farbe des Themes, dann Vorschläge (Papier gedeckt, Kiosk knallig, sonst 7 Grundfarben, für dunkle Themes heller), am Ende eigener Farbwähler; färbt die Farbe des nächsten Schritts (--accent bzw. bei Papier/Kiosk --accent2, bei Themes mit gleichen Akzenten beide). Ersetzt Highlight-Farbe und Kiosk-Farbe (werden übernommen)
- Board-Spalten mit Symbol vor dem Namen (Jetzt Zielscheibe, Als Nächstes Pfeil, Irgendwann Mond – Linien-Symbole per CSS-Maske, bei Kiosk 🎯 ⏭️ 💤); Jetzt leicht in der Akzentfarbe getönt, Aufgaben in Irgendwann blasser
- Farbe als Wegweiser: farbig ist immer genau ein Ding – der nächste Schritt (Klasse .isStep, gesetzt von updateStep() nach render/renderTimer): nichts im Fokus → „Weiter mit …“ bzw. Neue Aufgabe; Aufgabe da, Timer steht → Play; Fokuszeit läuft → Erledigt; Pause läuft → nichts; gerade erledigt → Nächste Aufgabe; Timer aus → Erledigt. Farbe --step je Theme (Akzent, bei Papier/Kiosk die Highlight-/Kiosk-Farbe, Glut Weiß). Alles andere neutral (Neue Aufgabe sieht dann aus wie Erledigt/Board), im Board nur FOKUS-Plakette und Abschnitt Jetzt, Schalter und Regler in den Einstellungen neutral. Regeln mit !important am Ende des CSS, weil die Themes die Knöpfe sonst selbst einfärben
- Knopf-Ecken: kantig statt Pille, über --br (10 px) und --brs (8 px, kleine Knöpfe); Atelier 14/10, Glut 8/6, Papier und Kiosk 6, Taktik 2; runde Elemente bleiben nur Farbpunkte, Schalter und das i
- Wallpaper (state.wallpaper): Keins (Standard), Verlauf, Flecken, Wellen, Punkte, Ringe (Kreise aus einer Ecke), Halbton (Punkteraster, das ausläuft), Kreuze (Plus-Raster); „Formen“ gibt es nicht mehr und wird zu Ringe – reines CSS als Ebene body::before hinter allem, Farben aus --accent2 und --fg des Themes (color-mix), Vorschau-Kacheln in den Einstellungen
- Schriftart: Theme (Standard – jedes Theme hat seine eigene Schrift für Aufgabe und Fenstertitel: Papier Space Grotesk, Kiosk und Glut Instrument Serif, Taktik Syne in Großbuchstaben, Atelier Fraunces, die übrigen Systemschrift; Bedienung bleibt schlicht, über --tf/--tw), Standard, Schmal, Serif, Elegant, Mono (System-Schriften), Grotesk, Fraunces, Instrument, Syne, Basteleur (eigene Schriften in deploy/fonts/, OFL, Lizenz in fonts/LICENSE.md, offline im Cache; Glut und Taktik beschriften in Space Mono). Gespeicherte Daten v3: alte Standardschrift wird einmalig zu Theme, Größe der Aufgabe (Regler 60–160 %, Standard 100 % = clamp(48px, 9vw, 128px)), Timer an/aus + Dauer. Bereich „App“: Versionsnummer (vom aktiven Service Worker) und Knopf „Nach Update suchen“
- Sprache Deutsch/Englisch (state.lang; null = Sprache des Browsers, de* → Deutsch, sonst Englisch), umschaltbar in den Einstellungen unter App – lädt die Seite neu. Alle Texte stehen im Wörterbuch I18N { de, en }, abgerufen mit tr(key, ...args); feste Texte im HTML über data-t, data-t-title, data-t-aria, data-t-tip, data-t-ph. Gespeicherte Schlüssel (Theme, Schrift, Farbe) bleiben deutsch, nur die Anzeige wird übersetzt

**Smartphone/iPhone**
- Abstände für Notch und Home-Leiste (auf iOS – Klasse .ios am html-Element – etwas mehr), Fenster als Bottom-Sheet, Eingabe oben (Tastatur verdeckt nichts), größere Tippflächen, Browser-Leiste in Theme-Farbe, als Web-App auf den Home-Bildschirm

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
- Als Neuer-Tab-Seite nutzen (bräuchte eine kleine Browser-Erweiterung für Chrome/Edge)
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
<link rel="icon" type="image/png" sizes="192x192" href="icons/icon-192.png">
<link rel="apple-touch-icon" href="icons/icon-180.png">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="default">
<meta name="apple-mobile-web-app-title" content="Mono">
<title>Mono</title>
<!-- Vorschau beim Teilen (WhatsApp, iMessage, Telegram …): Titel, Text und Banner 1200×630 -->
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
  /* Eigene Schriften (SIL Open Font License, siehe fonts/LICENSE.md) – liegen in der App, laden offline, nichts von Google */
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
  /* Fühlt sich an wie eine App: kein Doppeltipp-Zoom, keine Schriftvergrößerung durch iOS */
  html { touch-action: manipulation; -webkit-text-size-adjust: 100%; text-size-adjust: 100%; }
  body {
    background: var(--bg); color: var(--fg);
    font-family: "Segoe UI", system-ui, -apple-system, sans-serif;
    transition: background .3s, color .3s;
    /* App-Gefühl: kein Markieren, kein iOS-Kontextmenü – Eingaben bleiben markierbar */
    user-select: none; -webkit-user-select: none; -webkit-touch-callout: none;
  }
  input, textarea, [contenteditable=true] { user-select: text; -webkit-user-select: text; -webkit-touch-callout: default; }
  #stage, .panel, .board, .histList { overscroll-behavior: contain; }
  /* Feste Anordnung: Timer, Aufgabe und Knöpfe als Spalte in der Mitte */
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
  /* Die Aufgabe ist der Star: groß, kräftig, ausgewogen umbrochen */
  #task { font-size: calc(clamp(48px, 9vw, 128px) * var(--ts, 1) * var(--fit, 1)); font-weight: 600; line-height: 1.1; letter-spacing: -.02em; overflow-wrap: break-word; hyphens: auto; -webkit-hyphens: auto; text-wrap: balance; }
  #task:focus-visible:not([contenteditable=true]) { outline: 2px solid var(--fg); outline-offset: 10px; border-radius: 6px; }
  .panel:focus { outline: none; }
  #task { font-family: var(--tf, inherit); font-weight: var(--tw, 600); }
  #task.empty { color: var(--muted); font-style: italic; font-weight: 400; letter-spacing: 0; font-size: clamp(26px, 3.2vw, 38px); }
  /* Während die Fokuszeit läuft, treten Knöpfe und Zahnrad zurück (bei Hover/Tastatur wieder voll da) */
  #actions, #settingsBtn, #helpBtn { transition: opacity .4s; }
  #actions > * { transition: opacity .4s; }
  body.focusing :is(#settingsBtn, #helpBtn), body.focusing #actions > :not(.isStep) { opacity: .28; }
  body.focusing :is(#settingsBtn, #helpBtn):is(:hover, :focus-visible), body.focusing #actions:is(:hover, :focus-within) > * { opacity: 1; }
  /* Ecken der Knöpfe: kantig statt Pille – je Theme etwas anders (Atelier weicher, Glut knapper, Papier/Kiosk/Taktik eigene Werte) */
  body { --br: 10px; --brs: 8px; }
  body[data-style=atelier] { --br: 14px; --brs: 10px; }
  body[data-style=glut] { --br: 8px; --brs: 6px; }
  #done { font-size: 14px; border-radius: var(--br); }
  #done::before { content: "✓"; font-weight: 700; }
  #next { padding: 6px 16px; border: 1px solid var(--line); border-radius: var(--br); font-size: 14px; color: var(--muted); }
  #next:hover { color: var(--fg); border-color: var(--fg); }
  /* Aufgabe direkt bearbeiten */
  #task.editable { cursor: text; border-radius: 6px; }
  #task[contenteditable=true] { outline: none; box-shadow: 0 0 0 6px var(--card), 0 0 0 7px var(--line); cursor: text; }
  /* Innehalten nach "Erledigt" */
  #task.paused { color: var(--muted); text-decoration: line-through; text-decoration-thickness: 1px; }
  #pause { width: 160px; height: 2px; background: var(--line); border-radius: 2px; margin-top: 22px; overflow: hidden; display: inline-block; }
  #pause span { display: block; height: 100%; background: var(--fg); width: 100%; transform-origin: left; }
  #pause.run span { animation: shrink 5s linear forwards; }
  /* Fortschritt der Fokuszeit: dünne Linie direkt unter der Aufgabe */
  #tBar { width: 160px; height: 2px; background: var(--line); border-radius: 2px; margin-top: 22px; overflow: hidden; display: inline-block; }
  #tBar span { display: block; height: 100%; background: var(--fg); transform-origin: left; transform: scaleX(0); transition: transform 1s linear; }
  @keyframes shrink { from { transform: scaleX(1); } to { transform: scaleX(0); } }

  /* bottom bar */

  .pill { padding: 10px 18px; border: 1px solid var(--line); border-radius: var(--br); font-size: 14px; background: var(--card); }
  .pill:hover { border-color: var(--fg); }
  /* Neue Aufgabe = Hauptaktion: gefüllt, mit Text */
  #add { display: inline-flex; align-items: center; gap: 7px; padding: 10px 20px 10px 16px; font-weight: 600; background: var(--fg); color: var(--bg); border-color: transparent; flex: none; }
  #add:hover, #addGo:hover { opacity: .9; }
  #addGo { font-weight: 600; background: var(--fg); color: var(--bg); border-color: transparent; }
  #add svg { width: 16px; height: 16px; }
  /* Erledigt und Board: gefüllte, leicht getönte Fläche mit Symbol – klar als Knopf erkennbar */
  #done, #actions .pill#boardBtn { display: inline-flex; align-items: center; gap: 7px; padding: 10px 18px; background: color-mix(in srgb, var(--fg) 9%, transparent); border: 1px solid transparent; color: var(--fg); }
  :is(#done, #boardBtn):hover { background: color-mix(in srgb, var(--fg) 15%, transparent); }
  #boardBtn::before { content: ""; flex: none; width: 14px; height: 14px; background: currentColor;
    -webkit-mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16'%3E%3Crect x='1' y='1' width='4' height='14' rx='1'/%3E%3Crect x='6' y='1' width='4' height='10' rx='1'/%3E%3Crect x='11' y='1' width='4' height='7' rx='1'/%3E%3C/svg%3E") center / contain no-repeat; mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16'%3E%3Crect x='1' y='1' width='4' height='14' rx='1'/%3E%3Crect x='6' y='1' width='4' height='10' rx='1'/%3E%3Crect x='11' y='1' width='4' height='7' rx='1'/%3E%3C/svg%3E") center / contain no-repeat; }
  /* + steht direkt rechts neben der Aufgabe */
  #taskRow { display: inline-flex; align-items: center; gap: 16px; max-width: 100%; text-align: inherit; }
  #taskRow #task { min-width: 0; }
  /* Knopfgruppe Erledigt · + · Board · Einstellungen */
  #actionsHome { margin-top: 36px; }
  #actions { zoom: var(--bs, 1); }
  #timer { zoom: var(--tms, 1); }
  #actions { display: inline-flex; align-items: center; gap: 8px; flex-wrap: wrap; justify-content: center; max-width: 100%; }
  #actions > button { white-space: nowrap; }
  /* Anordnung: Erledigt (bzw. Nächste Aufgabe) groß allein oben, darunter Neue Aufgabe und Board */
  #actions .brk { flex-basis: 100%; height: 0; display: none; }
  #actions:has(> #done:not([hidden]), > #next:not([hidden])) .brk { display: block; }
  #actions #done, #actions #next { padding: 12px 34px; font-size: 15px; }
  /* Pomodoro-Timer */
  #timerWrap { margin-bottom: 36px; }
  #timer { display: inline-flex; align-items: center; gap: 10px; padding: 5px 5px 5px 16px; border-radius: calc(var(--br) + 2px); background: var(--tint, var(--card)); }
  #tMode { font-size: 11px; font-weight: 600; letter-spacing: .12em; text-transform: uppercase; color: var(--muted); }
  #tTime { font-size: 18px; font-variant-numeric: tabular-nums; color: var(--muted); min-width: 3.2em; text-align: left; }
  #timer.running #tTime { color: var(--fg); }
  .tround { width: 34px; height: 34px; border-radius: var(--brs); display: grid; place-items: center; background: var(--tint2, var(--card)); flex: none; }
  .tround svg { width: 15px; height: 15px; pointer-events: none; }
  .tround:hover { box-shadow: inset 0 0 0 1px var(--fg); }
  .tround.ghost { background: none; color: var(--muted); }
  #tInfo { font-size: 13px; color: var(--fg); font-weight: 600; margin-top: 10px; }
  #settingsBtn { position: fixed; z-index: 5; top: calc(14px + env(safe-area-inset-top)); right: calc(14px + env(safe-area-inset-right));
                 width: 44px; height: 44px; display: grid; place-items: center; color: var(--muted); border-radius: var(--br); }
  #settingsBtn:hover { color: var(--fg); background: var(--card); }
  #settingsBtn svg { width: 22px; height: 22px; }
  /* Hilfe: wie das Zahnrad, aber unten rechts */
  #helpBtn { position: fixed; z-index: 5; bottom: calc(14px + env(safe-area-inset-bottom)); right: calc(14px + env(safe-area-inset-right));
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
  .overlay.open { display: flex; }
  .panel { background: var(--bg); color: var(--fg); border: 1px solid var(--line); border-radius: 16px; width: 100%; max-width: 480px; padding: 22px; box-shadow: 0 20px 60px rgba(0,0,0,.35); max-height: 88vh; display: flex; flex-direction: column; }
  #setOv .panel { overflow-y: auto; scrollbar-width: thin; scrollbar-color: var(--line) transparent; }
  .panel h2 { margin: 0 0 4px; font-size: 18px; font-weight: 500; }
  .phead { display: flex; align-items: center; gap: 10px; margin-bottom: 4px; }
  .phead h2 { margin: 0; font-family: var(--tf, inherit); }
  /* Info-Text neben dem Fenstertitel bleibt innerhalb des Fensters */
  .phead { position: relative; }
  .phead .info { position: static; }
  .phead .info::after { left: 0; right: 0; top: calc(100% + 4px); width: auto; max-width: none; }
  .phead .xbtn { order: 2; margin-left: auto; }   /* Schließen immer oben rechts */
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
  /* Board: drei Spalten nebeneinander, Stil angelehnt an iOS Health (Label, große Zahl, gruppierte Liste) */
  #boardOv .panel { max-width: 1120px; height: min(86vh, 860px); padding: 18px 22px 20px; border-radius: 28px; }
  .bhead { display: grid; grid-template-columns: 1fr auto 1fr; align-items: center; margin-bottom: 12px; }
  .bhr { display: flex; align-items: center; gap: 10px; justify-self: end; }
  .bhr .round { width: 30px; height: 30px; }
  .bhr .round svg { width: 15px; height: 15px; }
  @media (pointer: coarse) { .bhr :is(.round, .xbtn) { width: 38px; height: 38px; } }
  .bhead h2 { text-align: center; font-size: 20px; font-weight: 600; margin: 0; font-family: var(--tf, inherit); }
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
  /* Info-Symbol: Erklärung erscheint beim Drüberfahren (oder Antippen) */
  .info { position: relative; width: 18px; height: 18px; border-radius: 50%; border: 1px solid var(--line); display: inline-grid; place-items: center;
          font: italic 600 11px Georgia, serif; letter-spacing: 0; text-transform: none; color: var(--muted); opacity: .7; }
  .info:hover, .info:focus-visible { opacity: 1; color: var(--fg); }
  .info::after { content: attr(data-tip); position: absolute; left: -8px; top: calc(100% + 8px); z-index: 5; width: max-content; max-width: 260px;
                 padding: 8px 12px; border-radius: 10px; background: var(--fg); color: var(--bg); box-shadow: 0 6px 20px rgba(0,0,0,.25);
                 font: 400 13px/1.45 system-ui, sans-serif; white-space: pre-line; text-align: left; opacity: 0; pointer-events: none; transition: opacity .12s; }
  .info:hover::after, .info:focus::after { opacity: 1; }
  .info.keys { width: 30px; height: 30px; font: 16px system-ui, sans-serif; }
  .info.keys.touchHelp { font: italic 600 14px Georgia, serif; }
  .info.keys::after { top: auto; bottom: calc(100% + 8px); font-family: inherit; }
  .statSub.warn { color: #e0705c; }
  .group { flex: 0 1 auto; min-height: 56px; overflow-y: auto; background: var(--tint); border-radius: 20px; padding-left: 16px; }
  .rowi { position: relative; display: flex; align-items: center; gap: 10px; min-height: 52px; padding: 6px 6px 6px 0; border-bottom: 1px solid var(--line); cursor: grab;
          user-select: none; -webkit-user-select: none; -webkit-touch-callout: none; }
  /* Griff zum Ziehen erscheint beim Drüberfahren */
  .rowi::before { content: "⠿"; position: absolute; left: -13px; top: 50%; transform: translateY(-50%); font-size: 13px; color: var(--muted); opacity: 0; transition: opacity .12s; }
  @media (hover: hover) { .rowi:hover::before { opacity: 1; } }
  /* per Tastatur ausgewählte Zeile */
  .rowi.sel { background: var(--tint2); margin-left: -16px; padding-left: 16px; border-radius: 12px; border-bottom-color: transparent; box-shadow: inset 3px 0 0 var(--accent2, var(--fg)); }
  .rowi .t { flex: 1; min-width: 0; font-size: 16px; overflow-wrap: anywhere; padding: 6px 0; }
  .rowi .dur { flex: none; font-size: 13px; color: var(--muted); font-variant-numeric: tabular-nums; white-space: nowrap; }
  .rowi .dot { width: 10px; height: 10px; border-radius: 50%; flex: none; }
  /* ⋯ = Aktionen (wie in iOS/macOS): einziger Knopf pro Zeile */
  .more { width: 36px; height: 36px; flex: none; border-radius: var(--brs); display: grid; place-items: center; color: var(--muted); }
  .more:hover, .more[aria-expanded=true] { color: var(--fg); background: var(--tint2); }
  .more svg { width: 18px; height: 18px; pointer-events: none; }
  /* Gezogene Zeile folgt dem Zeiger */
  .dragGhost { position: fixed; z-index: 40; pointer-events: none; margin: 0; padding-left: 16px; border-radius: 14px; border: 0;
           background: var(--panel, var(--bg)); box-shadow: 0 14px 40px rgba(0,0,0,.35), 0 0 0 1px var(--line); transform: rotate(1.5deg) scale(1.02); }
  body.dragActive, body.dragActive * { cursor: grabbing !important; }
  /* Erledigt-Liste */
  .histBtn { justify-self: start; display: inline-flex; align-items: center; gap: 6px; height: 30px; padding: 0 12px 0 10px; border-radius: var(--brs);
             background: var(--tint, var(--card)); color: var(--muted); font-size: 14px; }
  .histBtn:hover { color: var(--fg); }
  .histBtn svg { width: 15px; height: 15px; }
  .histBtn b { font-weight: 600; font-variant-numeric: tabular-nums; }
  .histBtn b:empty { display: none; }
  @media (pointer: coarse) { .histBtn { height: 38px; } }
  @media (max-width: 420px) { .histBtn span { display: none; } }   /* schmal: nur Haken + Zahl */
  #histOv .panel { overflow: hidden; }
  .histList { overflow-y: auto; margin: 0 -6px; padding: 0 6px; }
  .histList.isEmpty { min-height: 56px; border: 1.5px dashed var(--line); border-radius: 16px; }
  .hrow { display: flex; align-items: center; gap: 10px; min-height: 52px; padding: 4px 0; border-bottom: 1px solid var(--line); }
  .hrow:last-child { border-bottom: 0; }
  .hrow .t { flex: 1; min-width: 0; overflow-wrap: anywhere; color: var(--muted); text-decoration: line-through; text-decoration-color: var(--line); }
  .hrow time { flex: none; font-size: 13px; color: var(--muted); font-variant-numeric: tabular-nums; }
  /* Vorschläge beim Hinzufügen */
  #addSugg { display: flex; flex-direction: column; margin-top: 6px; padding: 4px; border-radius: 12px; background: var(--tint, var(--card)); }
  #addSugg[hidden] { display: none; }
  #addSugg button { display: flex; align-items: center; gap: 10px; padding: 10px 12px; border-radius: 9px; text-align: left; font-size: 15px; }
  #addSugg button::before { content: "↺"; color: var(--muted); }
  #addSugg button:hover, #addSugg button.hi { background: var(--tint2, var(--card)); }
  /* Aktionsmenü */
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
  /* Farbpunkt vor „Jetzt“ auf der Startseite */
  #taskLabel[data-color]::before { content: ""; display: inline-block; width: 8px; height: 8px; border-radius: 50%; background: var(--tc); margin-right: 8px; vertical-align: 1px; }
  .rowi.focus .t { font-weight: 600; }
  .rowi.dragging { opacity: .35; }
  .rowi .tag { display: inline-block; vertical-align: 2px; margin-left: 6px; font-size: 10px; font-weight: 600; letter-spacing: .08em; padding: 2px 8px; border-radius: 5px; background: var(--fg); color: var(--bg); }
  /* Theme-Auswahl */
  .themes { display: grid; grid-template-columns: repeat(auto-fill, minmax(104px, 1fr)); gap: 10px; }
  @media (max-width: 480px) { .themes { grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 8px; } .themeTile .sw { height: 46px; } }
  .themeTile { padding: 0; text-align: left; display: flex; flex-direction: column; gap: 6px; }
  .themeTile .sw { display: flex; align-items: flex-end; gap: 4px; height: 54px; padding: 8px 9px; border-radius: 11px; box-shadow: inset 0 0 0 1px rgba(128,128,128,.25); transition: box-shadow .15s; }
  .themeTile .sw b { font-size: 17px; font-weight: 600; line-height: 1; margin-right: auto; }
  .themeTile .sw i { width: 12px; height: 12px; border-radius: 50%; }
  .themeTile:hover .sw { box-shadow: inset 0 0 0 1px rgba(128,128,128,.25), 0 0 0 2px var(--line); }
  .themeTile.active .sw { box-shadow: inset 0 0 0 1px rgba(128,128,128,.25), 0 0 0 2px var(--panel, var(--bg)), 0 0 0 4px var(--fg); }
  .themeTile .nm { font-size: 13px; color: var(--muted); padding-left: 2px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
  .themeTile.active .nm { color: var(--fg); font-weight: 600; }

  /* ===== Themes mit Akzentfarben (alle außer Standard) ===== */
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
  /* ===== Theme „anksbanks“: Mint, Lavendel, Limette – wie eine verspielte Tastatur ===== */
  body[data-theme=anksbanks] { --key: #f7f6fa; --lav: #cbb6ee; --lav-d: #8f6fcf; --lime: #e1e65a; --keyshadow: 0 3px 0 rgba(70,60,100,.18); }
  body[data-theme=anksbanks] .panel { background: #e3f5ef; border-color: rgba(70,60,100,.12); box-shadow: 0 24px 60px rgba(70,60,100,.22); }
  body[data-theme=anksbanks] .overlay { background: rgba(60,80,75,.25); }
  /* Knöpfe als Tastenkappen */
  body[data-theme=anksbanks] :is(.pill, .round, #done, #next, #settingsBtn, #helpBtn) {
    background: var(--key); border: 0; box-shadow: var(--keyshadow); transition: transform .06s, box-shadow .06s;
  }
  body[data-theme=anksbanks] :is(.pill, .round, #done, #next, #settingsBtn, #helpBtn):active {
    transform: translateY(2px); box-shadow: 0 1px 0 rgba(70,60,100,.18);
  }
  body[data-theme=anksbanks] :is(#add, #addGo) { background: var(--lime); color: #3b3550; }
  body[data-theme=anksbanks] #actions :is(#done, #boardBtn) { background: var(--key); color: #3b3550; border-color: transparent; }
  body[data-theme=anksbanks] :is(#settingsBtn, #helpBtn) { background: none; box-shadow: none; }
  body[data-theme=anksbanks] #timer { background: #ffffff8c; }
  body[data-theme=anksbanks] .tround:not(.ghost) { background: var(--lav); color: #3b3550; box-shadow: var(--keyshadow); }
  body[data-theme=anksbanks] .tround:not(.ghost):active { transform: translateY(2px); box-shadow: 0 1px 0 rgba(70,60,100,.18); }
  body[data-theme=anksbanks] :is(.round, #next) { background: var(--lav); color: #3b3550; }
  body[data-theme=anksbanks] .card { background: #ffffffb3; }
  body[data-theme=anksbanks] :is(.seg, .num input) { background: rgba(59,53,80,.07); border-color: transparent; }
  body[data-theme=anksbanks] .seg button.active { background: var(--lav); color: #3b3550; box-shadow: var(--keyshadow); }
  body[data-theme=anksbanks] .switch:checked { background: var(--lav-d); }
  body[data-theme=anksbanks] .group:not(.isEmpty) { background: #ffffffcc; }
  body[data-theme=anksbanks] .rowi .tag { background: var(--lav-d); color: #fff; }
  body[data-theme=anksbanks] #rowMenu { background: #fff; }
  body[data-theme=anksbanks] #tBar span { background: var(--lav-d); }
  body[data-theme=anksbanks] #pause span { background: var(--lav-d); }
  body[data-theme=anksbanks] #toast { background: #3b3550; color: #fff; }
  body[data-theme=anksbanks] #undoBtn { background: var(--lime); color: #3b3550; }
  body[data-theme=anksbanks] .panel input[type=text] { background: #fff; border-color: transparent; box-shadow: inset 0 2px 0 rgba(70,60,100,.08); }

  /* ===== Theme „Papier“: Off-White, Haarlinien, kleine Ecken, schwarz als einzige Akzentfarbe ===== */
  body[data-theme=papier] { --surface: #ffffff; --seg: #f2f2f0; --lineh: #c8c8c6; --scrim: rgba(10,10,10,.18); }
  body[data-theme=papierDunkel] { --surface: #141414; --seg: #1c1c1c; --lineh: #3a3a3a; --scrim: rgba(0,0,0,.55); }
  body[data-style=papier] :is(.pill, #done, #boardBtn, #add, #addGo, #next, #undoBtn, #upd button, #boardTip button, .histBtn, .xbtn, .round, .tround, .more) { border-radius: 6px; }
  body[data-style=papier] :is(.pill, #done, #next):not(#add, #addGo) { background: var(--surface); color: var(--fg); border: 1px solid var(--line); font-weight: 500; }
  body[data-style=papier] :is(.pill, #done, #next):not(#add, #addGo):hover { border-color: var(--lineh); }
  body[data-style=papier] #actions :is(#done, #boardBtn) { background: color-mix(in srgb, var(--fg) 7%, var(--surface)); border-color: transparent; }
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
  /* Highlight-Farbe (nur Papier) */
  .hls { display: flex; flex-wrap: wrap; gap: 10px; }
  .hls button { width: 30px; height: 30px; border-radius: 50%; box-shadow: inset 0 0 0 1px rgba(128,128,128,.35); }
  .hls button.on { box-shadow: 0 0 0 2px var(--panel, var(--bg)), 0 0 0 4px var(--fg); }

  /* ===== Theme „Kiosk“: hellgrau, graue Knöpfe mit Emoji, kleine Ecken, eine knallige Akzentfarbe ===== */
  body[data-style=kiosk] { --kbtn: #e3e3e3; --kbtnh: #d4d4d4; }
  body[data-style=kiosk] :is(.pill, #done, #boardBtn, #add, #addGo, #next, #undoBtn, #upd button, #boardTip button, .histBtn, .xbtn, .round, .tround, .more, .seg button) {
    border-radius: 6px; font-family: Arial, Helvetica, sans-serif; }
  body[data-style=kiosk] :is(.pill, #done, #next, #add, #actions .pill#boardBtn):not(#addGo) { background: var(--kbtn); color: #111; border: 1px solid transparent; font-weight: 400; }
  body[data-style=kiosk] :is(.pill, #done, #next, #add, #actions .pill#boardBtn):not(#addGo):hover { background: var(--kbtnh); }
  body[data-style=kiosk] #addGo { background: var(--accent2); color: var(--accent2-fg); border: 1px solid transparent; }
  body[data-style=kiosk] #add svg { display: none; }
  body[data-style=kiosk] #add::before { content: "➕"; }
  body[data-style=kiosk] #boardBtn::before { content: "🗂️"; width: auto; height: auto; background: none; -webkit-mask: none; mask: none; }
  body[data-style=kiosk] #done::before { content: "✅"; font-weight: 400; }
  body[data-style=kiosk] #timer { border-radius: 6px; background: var(--kbtn); }
  body[data-style=kiosk] .panel { border-radius: 6px; border: 1px solid #cfcfcf; box-shadow: 0 12px 32px rgba(0,0,0,.12); }
  body[data-style=kiosk] :is(#boardOv, #setOv, #addOv, #histOv) .panel { border-radius: 6px; }
  body[data-style=kiosk] :is(.col, .group, .card, .seg, #toast, #rowMenu, #addSugg, #boardTip, .themeTile .sw, .info::after) { border-radius: 6px; }
  body[data-style=kiosk] .group:not(.isEmpty) { box-shadow: inset 0 0 0 1px var(--line); }
  body[data-style=kiosk] .seg button.active { background: #fff; color: #111; }
  body[data-style=kiosk] .panel input[type=text], body[data-style=kiosk] .num input { background: #fff; border: 1px solid var(--line); border-radius: 6px; }
  body[data-style=kiosk] #toast { background: #111; color: #f1f1f1; }

  /* ===== Papier im Retro-Look: Körnung, Fenster mit Streifen-Titelleiste und hartem Schatten ===== */
  body[data-theme=papier] { --hard: #0a0a0a; --outline: #0a0a0a;
    --grain: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='160' height='160'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='.85' numOctaves='2' stitchTiles='stitch'/%3E%3CfeColorMatrix values='0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 .2 -.06'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)'/%3E%3C/svg%3E"); }
  body[data-theme=papierDunkel] { --hard: #000000; --outline: #3a3a3a;
    --grain: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='160' height='160'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='.85' numOctaves='2' stitchTiles='stitch'/%3E%3CfeColorMatrix values='0 0 0 0 1 0 0 0 0 1 0 0 0 0 1 0 0 0 .18 -.06'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)'/%3E%3C/svg%3E"); }
  body[data-style=papier] { background-image: var(--grain); }

  /* ===== Theme „Glut“: Verlauf Orange-Rot → fast Schwarz, schwarze Karten, Mono in Großbuchstaben, umrandete Knöpfe ===== */
  body[data-style=glut] { background: linear-gradient(180deg, #c8401a 0%, #9e2a10 45%, #2a0603 100%) fixed; }
  body[data-style=glut] :is(#taskLabel, #tMode, #tTime, .statLabel, .secT, .pill, #done, #next, #boardBtn, #add, #addGo, #undoBtn, .tag) { font-family: "Space Mono", ui-monospace, "SF Mono", "Cascadia Mono", Consolas, monospace; }
  body[data-style=glut] :is(.pill, #done, #next, #boardBtn, #add, #addGo, #undoBtn) { text-transform: uppercase; letter-spacing: .06em; font-size: 12px; font-weight: 500; }
  body[data-style=glut] :is(.pill, #done, #next, #actions .pill#boardBtn):not(#add, #addGo) { background: rgba(255,255,255,.14); color: #fff; border: 1px solid rgba(255,255,255,.55); border-radius: var(--br); }
  body[data-style=glut] :is(.pill, #done, #next, #actions .pill#boardBtn):not(#add, #addGo):hover { background: rgba(255,255,255,.24); }
  body[data-style=glut] :is(#add, #addGo) { background: #fff; color: #000; border: 1px solid #fff; border-radius: var(--br); }
  body[data-style=glut] .overlay { background: rgba(20,2,0,.55); }
  body[data-style=glut] .panel { --accent2: #ffffff; --accent2-fg: #000000; }
  body[data-style=glut] .panel, body[data-style=glut] :is(#boardOv, #setOv, #addOv, #histOv) .panel { background: #000; border: 1px solid rgba(255,255,255,.18); border-radius: 4px; }
  body[data-style=glut] :is(.col, .group, .card, .seg, #rowMenu, #toast, #boardTip, .info::after) { border-radius: 4px; }

  /* ===== Theme „Taktik“: tiefschwarz, Khaki/Oliv, Mono, eckig, Sucher-Ecken am Bildschirm und an Fenstern ===== */
  body[data-style=taktik] :is(#taskLabel, #tMode, #tTime, .statLabel, .secT, .pill, #done, #next, #boardBtn, #add, #addGo, #undoBtn, .tag, .seg button) { font-family: "Space Mono", ui-monospace, "SF Mono", "Cascadia Mono", Consolas, monospace; }
  body[data-style=taktik] #task { text-transform: uppercase; letter-spacing: .01em; }
  body[data-style=taktik] :is(.pill, #done, #next, #boardBtn, #add, #addGo, #undoBtn) { text-transform: uppercase; letter-spacing: .08em; font-size: 12px; font-weight: 500; }
  body[data-style=taktik] :is(.pill, #done, #next, #boardBtn, #add, #addGo, #undoBtn, #upd button, #boardTip button, .histBtn, .xbtn, .round, .tround, .more, .seg, .seg button, #timer,
    .col, .group, .card, #rowMenu, #toast, #boardTip, #addSugg, .themeTile .sw, .info::after, .panel input[type=text], .num input) { border-radius: 2px; }
  body[data-style=taktik] :is(.pill, #done, #next, #actions .pill#boardBtn):not(#add, #addGo) { background: #1c1c19; color: var(--fg); border: 1px solid #3a3a34; }
  body[data-style=taktik] :is(.pill, #done, #next, #actions .pill#boardBtn):not(#add, #addGo):hover { border-color: var(--accent); }
  body[data-style=taktik] :is(#add, #addGo) { background: var(--accent); color: #0a0a0a; border: 1px solid var(--accent); }
  body[data-style=taktik]::after { content: ""; position: fixed; inset: 14px; z-index: -1; pointer-events: none;
    background: linear-gradient(rgba(242,242,238,.75), rgba(242,242,238,.75)) 0 0 / 16px 1.5px no-repeat,
      linear-gradient(rgba(242,242,238,.75), rgba(242,242,238,.75)) 0 0 / 1.5px 16px no-repeat,
      linear-gradient(rgba(242,242,238,.75), rgba(242,242,238,.75)) 100% 0 / 16px 1.5px no-repeat,
      linear-gradient(rgba(242,242,238,.75), rgba(242,242,238,.75)) 100% 0 / 1.5px 16px no-repeat,
      linear-gradient(rgba(242,242,238,.75), rgba(242,242,238,.75)) 0 100% / 16px 1.5px no-repeat,
      linear-gradient(rgba(242,242,238,.75), rgba(242,242,238,.75)) 0 100% / 1.5px 16px no-repeat,
      linear-gradient(rgba(242,242,238,.75), rgba(242,242,238,.75)) 100% 100% / 16px 1.5px no-repeat,
      linear-gradient(rgba(242,242,238,.75), rgba(242,242,238,.75)) 100% 100% / 1.5px 16px no-repeat; }
  body[data-style=taktik] .panel, body[data-style=taktik] :is(#boardOv, #setOv, #addOv, #histOv) .panel { border-radius: 0; border-color: #24241f;
    background: linear-gradient(#c8bf8a, #c8bf8a) 0 0 / 16px 1.5px no-repeat,
      linear-gradient(#c8bf8a, #c8bf8a) 0 0 / 1.5px 16px no-repeat,
      linear-gradient(#c8bf8a, #c8bf8a) 100% 0 / 16px 1.5px no-repeat,
      linear-gradient(#c8bf8a, #c8bf8a) 100% 0 / 1.5px 16px no-repeat,
      linear-gradient(#c8bf8a, #c8bf8a) 0 100% / 16px 1.5px no-repeat,
      linear-gradient(#c8bf8a, #c8bf8a) 0 100% / 1.5px 16px no-repeat,
      linear-gradient(#c8bf8a, #c8bf8a) 100% 100% / 16px 1.5px no-repeat,
      linear-gradient(#c8bf8a, #c8bf8a) 100% 100% / 1.5px 16px no-repeat, #0a0a0a; }

  /* ===== Theme „Atelier“: Ultramarin mit Raster, weiße Sprechblasen-Fenster, Mintgrün ===== */
  body[data-style=atelier] { background:
    linear-gradient(rgba(255,255,255,.13) 1px, transparent 1px) 0 0 / 56px 56px,
    linear-gradient(90deg, rgba(255,255,255,.13) 1px, transparent 1px) 0 0 / 56px 56px, #0a1eaa; background-attachment: fixed; }
  body[data-style=atelier] .panel { --bg: #ffffff; --panel: #ffffff; --fg: #0a1240; --muted: #4b5488; --line: rgba(10,30,170,.14);
    --card: #f1f3ff; --tint: #f1f3ff; --tint2: #e2e6ff; --danger: #c8321e; border: none; box-shadow: 0 18px 50px rgba(0,8,80,.35); }
  body[data-style=atelier] .panel, body[data-style=atelier] :is(#boardOv, #setOv, #addOv, #histOv) .panel { border-radius: 28px; }
  body[data-style=atelier] .overlay { background: rgba(0,6,60,.45); }
  body[data-style=atelier] #task { letter-spacing: -.03em; }
  body[data-style=atelier] :is(#taskLabel, #tMode, .statLabel, .secT) { letter-spacing: .14em; }

  /* ===== Board als eine Liste von oben nach unten: Jetzt (max. 2) · Als Nächstes · Irgendwann (einklappbar) ===== */
  #boardOv .panel { max-width: 600px; height: auto; max-height: min(86vh, 860px); }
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
  .board .info:not(:hover, :focus)::after { display: none; }   /* unsichtbare Tooltips würden die Liste sonst scrollbar machen */

  /* ===== Board: jede Spalte mit eigenem Symbol und Gewicht – Jetzt hervorgehoben, Später zurückgenommen ===== */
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

  /* ===== Wallpaper: abstrakte Muster in den Farben des Themes, als Ebene hinter allem ===== */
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
  body[data-style=papier] :is(#boardOv, #setOv, #addOv, #histOv) .panel { border-radius: 4px; }
  /* Titelleiste: feine Querstreifen hinter dem Titel */
  body[data-style=papier] :is(.phead, .bhead) { position: relative; isolation: isolate; }
  body[data-style=papier] :is(.phead, .bhead)::before { content: ""; position: absolute; z-index: -1; left: 0; right: 0; top: 50%; height: 9px; transform: translateY(-50%);
    background: repeating-linear-gradient(to bottom, var(--outline) 0 1px, transparent 1px 3px); pointer-events: none; }
  body[data-style=papier] #setOv .phead { position: sticky; }
  body[data-style=papier] #setOv .phead::before { left: 22px; right: 22px; top: calc(50% + 7px); }
  body[data-style=papier] :is(.phead h2, .bhead h2, .phead .info) { background: var(--pbg); padding: 0 10px; }
  body[data-style=papier] .phead .info { padding: 0; box-shadow: 0 0 0 4px var(--pbg); }
  body[data-style=papier] .phead h2 { margin-left: -10px; }
  body[data-style=papier] :is(.xbtn, .histBtn, .bhr .round) { box-shadow: 0 0 0 4px var(--pbg); }
  body[data-style=papier] .bhr { background: var(--pbg); padding-left: 8px; }
  body[data-style=papier] .xbtn { background: var(--pbg); border: 1.5px solid var(--outline); border-radius: 2px; }
  body[data-style=papier] #rowMenu { border: 1.5px solid var(--outline); border-radius: 4px; box-shadow: 4px 4px 0 var(--hard); }
  @media (max-width: 600px) {   /* Bottom-Sheets: Schatten nach oben statt zur Seite */
    body[data-style=papier] :is(#boardOv, #setOv, #histOv) .panel { box-shadow: 0 -4px 0 var(--hard); border-radius: 6px 6px 0 0; }
    body[data-style=papier] #addOv .panel { box-shadow: 4px 4px 0 var(--hard); border-radius: 4px; border-bottom: 1.5px solid var(--outline); }
  }

  /* Rückgängig-Hinweis */
  #toast { position: fixed; left: 50%; bottom: 84px; transform: translate(-50%, 20px); opacity: 0; pointer-events: none;
           display: flex; align-items: center; gap: 14px; padding: 10px 10px 10px 18px; border-radius: calc(var(--br) + 2px);
           background: var(--fg); color: var(--bg); font-size: 14px; z-index: 30; transition: opacity .2s, transform .2s; max-width: calc(100vw - 32px); }
  #toast.show { opacity: 1; transform: translate(-50%, 0); pointer-events: auto; }
  #toastMsg { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  #undoBtn { padding: 6px 14px; border-radius: var(--brs); background: var(--bg); color: var(--fg); font-weight: 600; flex: none; }
  .group > :last-child { border-bottom: 0; }
  .dropline { height: 2px; margin-right: 12px; background: var(--fg); border-radius: 2px; }
  .emptyRow { height: 52px; }
  .group.isEmpty { background: none; border: 1.5px dashed var(--line); }
  .bfoot { display: flex; justify-content: space-between; align-items: center; gap: 12px; margin-top: auto; padding-top: 12px; min-height: 20px; }
  .bfoot button { font-size: 14px; color: var(--muted); white-space: nowrap; }
  #clearAll { padding: 6px 12px; border-radius: var(--brs); font-size: 13px; }
  .bfoot { position: relative; }
  /* Kürzel für die ausgewählte Zeile – nur solange eine ausgewählt ist */
  #selKeys { flex: 1; min-width: 0; text-align: center; font-size: 13px; color: var(--muted); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
  #selKeys kbd { font: 600 12px system-ui, sans-serif; color: var(--fg); padding: 1px 6px; border-radius: 5px; background: var(--tint2, var(--card)); margin-right: 4px; }
  /* Einmaliger Tipp über ⌨ */
  #boardTip { position: absolute; left: 0; bottom: calc(100% + 10px); z-index: 6; display: flex; align-items: center; gap: 12px; max-width: min(460px, 100%);
              padding: 10px 10px 10px 14px; border-radius: 12px; background: var(--fg); color: var(--bg); font-size: 14px; box-shadow: 0 8px 30px rgba(0,0,0,.3); }
  /* Tour beim ersten Start: kleine Sprechblase am jeweiligen Knopf */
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
  #boardTip::after { content: ""; position: absolute; left: 10px; top: 100%; border: 6px solid transparent; border-top-color: var(--fg); }
  #boardTip button { flex: none; padding: 6px 12px; border-radius: var(--brs); font-size: 13px; font-weight: 600; background: var(--bg); color: var(--fg); }

  /* ===== Einstellungen: Gruppen als Karten (iOS-Stil) ===== */
  .sec { margin-top: 22px; }
  .sec:first-of-type { margin-top: 14px; }
  /* Info-Text im Abschnittstitel bleibt innerhalb des Fensters */
  .sec { position: relative; }
  .secT .info { position: static; }
  .secT .info::after { left: 0; right: 0; top: 24px; width: auto; max-width: none; }
  .secT { display: flex; align-items: center; gap: 6px; font-size: 12px; font-weight: 600; text-transform: uppercase; letter-spacing: .12em; color: var(--muted); margin: 0 4px 8px; }
  .card { background: var(--tint, var(--card)); border-radius: 16px; padding: 0 16px; }
  .card > * + * { border-top: 1px solid var(--line); }
  .field { padding: 14px 0 16px; }
  .fl { display: flex; align-items: baseline; justify-content: space-between; gap: 12px; font-size: 14px; margin-bottom: 12px; }
  .fl output, .flsub { color: var(--muted); font-size: 13px; font-variant-numeric: tabular-nums; text-align: right; }
  .line { display: flex; align-items: center; justify-content: space-between; gap: 12px; min-height: 52px; padding: 8px 0; font-size: 15px; cursor: pointer; }
  .off { opacity: .4; pointer-events: none; transition: opacity .2s; }
  /* Schalter */
  .switch { appearance: none; -webkit-appearance: none; flex: none; position: relative; width: 46px; height: 28px; margin: 0; border-radius: 999px; background: var(--line); cursor: pointer; transition: background .2s; }
  .switch::after { content: ""; position: absolute; top: 3px; left: 3px; width: 22px; height: 22px; border-radius: 50%; background: #fff; box-shadow: 0 1px 3px rgba(0,0,0,.3); transition: transform .2s; }
  .switch:checked { background: var(--fg); }
  .switch:checked::after { transform: translateX(18px); background: var(--bg); }
  .switch:focus-visible { outline: 2px solid var(--fg); outline-offset: 2px; }
  /* Segment-Auswahl */
  .seg { display: flex; flex-wrap: wrap; gap: 4px; padding: 4px; border-radius: 12px; background: var(--bg); }
  .seg button { flex: 1 1 auto; padding: 8px 10px; border-radius: 9px; font-size: 14px; color: var(--muted); white-space: nowrap; transition: background .15s, color .15s; }
  .seg button:hover { color: var(--fg); }
  .seg button.active { background: var(--tint2, var(--card)); color: var(--fg); box-shadow: 0 1px 3px rgba(0,0,0,.15); }
  .num { display: inline-flex; align-items: center; gap: 8px; color: var(--muted); font-size: 14px; }
  .num input { width: 64px; padding: 7px 8px; font: inherit; font-size: 16px; text-align: center; color: var(--fg); background: var(--bg); border: 1px solid var(--line); border-radius: 9px; }
  input[type=range] { width: 100%; margin: 0; accent-color: var(--fg); }
  /* ===== Smartphone / iPhone ===== */
  @media (max-width: 600px) {
    #stage { padding: calc(64px + env(safe-area-inset-top)) 16px calc(96px + env(safe-area-inset-bottom)); }
    #current { max-width: 100%; }
    .pill { padding: 12px 20px; }
    #toast { bottom: calc(84px + env(safe-area-inset-bottom)); }
    .mobileOnly { display: block; }

    /* Fenster als Bottom-Sheet wie bei iOS */
    .overlay { align-items: flex-end; padding: 0; }
    .panel { max-width: none; border-radius: 24px 24px 0 0; max-height: 92dvh;
             padding: 20px 16px calc(20px + env(safe-area-inset-bottom)); border-bottom: 0; }
    #boardOv .panel { height: 92dvh; max-width: none; border-radius: 24px 24px 0 0; padding: 14px 14px calc(14px + env(safe-area-inset-bottom)); }
    /* Eingabe neuer Aufgaben oben, damit die Bildschirmtastatur sie nicht verdeckt */
    #addOv { align-items: flex-start; padding: calc(12px + env(safe-area-inset-top)) 12px 0; }
    #addOv .panel { border-radius: 20px; border-bottom: 1px solid var(--line); padding-bottom: 20px; }
    .row .pill { flex: 1; }
  }
  /* Touch-Geräte: kein Ziehen, Tipp-Hinweis ausblenden, größere Tippflächen */
  @media (pointer: coarse) {
    .rowi { cursor: default; }
    .more { width: 44px; height: 44px; }
    .rowi::before { display: none; }
  }
  /* Untereinander: Info-Text der Spalte bleibt innerhalb der Spalte (sonst ragt er rechts raus und das Board scrollt seitlich) */
  @media (max-width: 760px) {
    .stat { position: relative; }
    .statLabel .info { position: static; }
    .statLabel .info::after { left: 0; right: 0; top: 26px; width: auto; max-width: none; }
  }
  @media (max-width: 760px) { .statSub { min-height: 0; } .group { overflow: visible; flex: none; } .board { align-content: start; grid-auto-rows: max-content; } .col { min-height: auto; flex: none; } }
  @media (max-width: 600px) { #setOv .phead { top: -20px; margin: -20px -16px 0; padding: 20px 16px 8px; } }
  /* iOS: etwas mehr Luft zu Notch, Home-Leiste und Rand */
  .ios #settingsBtn { top: calc(22px + env(safe-area-inset-top)); }
  .ios #helpBtn { bottom: calc(22px + env(safe-area-inset-bottom)); }
  @media (max-width: 600px) {
    .ios #stage { padding: calc(80px + env(safe-area-inset-top)) 16px calc(112px + env(safe-area-inset-bottom)); }
    .ios .panel { padding-bottom: calc(32px + env(safe-area-inset-bottom)); }
    .ios #boardOv .panel { padding-bottom: calc(24px + env(safe-area-inset-bottom)); }
    .ios #addOv .panel { padding-bottom: 24px; }
    .ios #toast { bottom: calc(100px + env(safe-area-inset-bottom)); }
  }
  /* Hinweis auf neue Version */
  #upd { position: fixed; z-index: 31; left: 50%; top: calc(14px + env(safe-area-inset-top)); transform: translateX(-50%); display: flex; align-items: center; gap: 12px;
         padding: 8px 8px 8px 16px; border-radius: calc(var(--br) + 2px); background: var(--panel, var(--bg)); color: var(--fg); border: 1px solid var(--line); box-shadow: 0 8px 30px rgba(0,0,0,.25); font-size: 14px; white-space: nowrap; }
  #upd button { padding: 6px 14px; border-radius: var(--brs); font-weight: 600; background: var(--accent, var(--fg)); color: var(--accent-fg, var(--bg)); }
  #updRow { display: flex; align-items: center; justify-content: space-between; gap: 12px; min-height: 60px; padding: 8px 0; }
  #updBtn { flex: none; white-space: nowrap; }
  #updMsg { font-size: 13px; color: var(--muted); text-align: right; }
  /* ===== Farbe als Wegweiser: farbig ist immer genau ein Ding – der nächste Schritt (.isStep, gesetzt von updateStep) =====
     Alles andere bleibt neutral. !important, weil die Themes #add, Play und FOKUS sonst selbst einfärben. */
  body { --step: var(--fg); --step-fg: var(--bg); }
  body[data-accent] { --step: var(--accent); --step-fg: var(--accent-fg); }
  body[data-style=papier], body[data-style=kiosk] { --step: var(--accent2); --step-fg: var(--accent2-fg); }
  body[data-style=glut] { --step: #ffffff; --step-fg: #000000; }
  /* Neue Aufgabe ist nur farbig, wenn sie dran ist – sonst sieht sie aus wie Erledigt und Board im jeweiligen Theme */
  html body #actions #add:not(.isStep) { background: color-mix(in srgb, var(--fg) 9%, transparent) !important; color: var(--fg) !important; border-color: transparent !important; font-weight: 500; }
  html body[data-style=papier] #actions #add:not(.isStep) { background: color-mix(in srgb, var(--fg) 7%, var(--surface)) !important; }
  html body[data-style=kiosk] #actions #add:not(.isStep) { background: var(--kbtn) !important; color: #111 !important; }
  html body[data-style=glut] #actions #add:not(.isStep) { background: rgba(255,255,255,.14) !important; border-color: rgba(255,255,255,.55) !important; }
  html body[data-style=taktik] #actions #add:not(.isStep) { background: #1c1c19 !important; border-color: #3a3a34 !important; }
  html body[data-theme=anksbanks] #actions #add:not(.isStep) { background: var(--key) !important; color: #3b3550 !important; }
  html body #tStart:not(.isStep) { background: color-mix(in srgb, var(--fg) 12%, transparent) !important; color: var(--fg) !important; }
  /* leichte Tönung in der Akzentfarbe: Erledigt auf der Startseite, Erledigt-Liste und Leeren im Board */
  html body #actions #done:not(.isStep), html body .histBtn, html body #clearAll { background: color-mix(in srgb, var(--step) 18%, transparent) !important; color: color-mix(in srgb, var(--step) 35%, var(--fg)) !important; border-color: transparent !important; }
  html body #actions #done:not(.isStep):hover, html body .histBtn:hover, html body #clearAll:hover { background: color-mix(in srgb, var(--step) 28%, transparent) !important; }
  /* Neue Aufgabe im Board: Akzentfarbe */
  html body #boardAdd { background: var(--step) !important; color: var(--step-fg) !important; border-color: var(--step) !important; }
  /* Titelleiste: Querstreifen in der Akzentfarbe */
  html body[data-style=papier] :is(.phead, .bhead)::before { background: repeating-linear-gradient(to bottom, color-mix(in srgb, var(--step) 75%, transparent) 0 1px, transparent 1px 3px); }
  /* der nächste Schritt */
  html body .isStep { background: var(--step) !important; color: var(--step-fg) !important; border-color: var(--step) !important; font-weight: 600; }
  html body #actions .isStep { box-shadow: 0 0 0 4px color-mix(in srgb, var(--step) 22%, transparent); }
  /* Board: nur die FOKUS-Plakette und der Abschnitt „Jetzt“ */
  html body .rowi .tag { background: var(--step) !important; color: var(--step-fg) !important; }
  .col[data-col=now] { background: color-mix(in srgb, var(--step) 8%, transparent); }
  /* Einstellungen: Schalter und Regler neutral – dort gibt es keinen nächsten Schritt */
  html body .switch:checked { background: var(--fg) !important; }
  html body .switch:checked::after { background: var(--bg) !important; }
  html body input[type=range] { accent-color: var(--fg); }
  #shareBtn { display: inline-flex; align-items: center; gap: 7px; padding: 7px 14px; font-size: 13px; }
  #shareIco svg { width: 15px; height: 15px; display: block; }
  .shareMenu { display: flex; flex-wrap: wrap; gap: 8px; justify-content: flex-end; padding: 0 0 12px; }
  .shareMenu[hidden] { display: none; }

  /* ===== Raster (angelehnt an die Neue Typografie der 1920er): asymmetrisch links auf einem Raster, viel Leerraum, ein roter Balken ===== */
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
  /* „Danach“: die nächste Aufgabe klein unten rechts, links neben der Hilfe */
  #upNext:not([hidden]) { display: block; position: fixed; z-index: 5; right: calc(72px + env(safe-area-inset-right)); bottom: calc(24px + env(safe-area-inset-bottom));
    max-width: min(320px, 50vw); text-align: right; font-size: 13px; line-height: 1.45; color: var(--fg); transition: opacity .4s; }
  #upNext small { display: block; font-size: 11px; letter-spacing: .14em; text-transform: uppercase; color: var(--muted); }
  #upNext span { display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  #upNext:hover span { text-decoration: underline; text-underline-offset: 3px; }
  body.focusing #upNext { opacity: .28; }
  @media (max-width: 600px) {
    body[data-style=raster]::after { width: 4px; }
    body:is([data-style=raster], .grid) #stage { padding-left: 28px; padding-right: 20px; }
  }

  /* ===== Quadrat (angelehnt an den Suprematismus): fast nur Weiß, eine Farbe, Fortschritt als schräger Strich ===== */
  body[data-style=quadrat] { --br: 0px; --brs: 0px; }
  body[data-style=quadrat]::after { content: ""; position: fixed; left: calc(24px + env(safe-area-inset-left)); top: calc(24px + env(safe-area-inset-top)); width: 16px; height: 16px; background: var(--fg); pointer-events: none; z-index: 1; }
  body[data-style=quadrat] #task { letter-spacing: -.035em; }
  body[data-style=quadrat] #timer { background: none; padding: 0; }
  body[data-style=quadrat] :is(#tBar, #pause) { width: 220px; height: 3px; border-radius: 0; transform: rotate(-7deg); margin-top: 30px; }
  body[data-style=quadrat] #tBar span { background: var(--accent); }
  body[data-style=quadrat] :is(.panel, #rowMenu) { border-radius: 0; box-shadow: 10px 10px 0 color-mix(in srgb, var(--fg) 8%, transparent); }
  html body[data-style=quadrat] #actions :is(#add, #boardBtn):not(.isStep) { background: transparent !important; border-color: transparent !important; color: var(--muted) !important; padding-left: 10px; padding-right: 10px; }
  html body[data-style=quadrat] #actions :is(#add, #boardBtn):not(.isStep):hover { color: var(--fg) !important; }
  /* ===== Formen (angelehnt ans Bauhaus): ● Erledigt, ▲ Neue Aufgabe, ■ Board – die Form lernt man schneller als das Wort ===== */
  html body.shapes #add svg { display: none; }
  html body.shapes :is(#done, #add, #boardBtn)::before { width: auto; height: auto; background: none; -webkit-mask: none; mask: none; font-weight: 400; line-height: 1; font-family: Arial, sans-serif; }
  html body.shapes #done::before { content: "●"; font-size: 1.15em; }
  html body.shapes #add::before { content: "▲"; font-size: .95em; }
  html body.shapes #boardBtn::before { content: "■"; font-size: 1.1em; }

  /* ===== Stijl (angelehnt an De Stijl): schwarze Balken, Rot, Gelb, Blau – die Knöpfe sind große Farbflächen ===== */
  body[data-style=stijl] { --br: 0px; --brs: 0px; --sy: #f3c51c; --sb: #1f4fa8; --sl: 88px; --sw: 8px; }
  body[data-style=stijl]::after { content: ""; position: fixed; inset: 0; z-index: -1; pointer-events: none;
    background:
      linear-gradient(#111, #111) left var(--sl) top 0 / var(--sw) 100% no-repeat,
      linear-gradient(#111, #111) right var(--sl) top 0 / var(--sw) 100% no-repeat,
      linear-gradient(#111, #111) 0 80% / 100% var(--sw) no-repeat,
      linear-gradient(#111, #111) 0 28% / var(--sl) var(--sw) no-repeat,
      linear-gradient(#d62f22, #d62f22) 0 0 / var(--sl) 28% no-repeat,
      linear-gradient(var(--sb), var(--sb)) 0 100% / var(--sl) 20% no-repeat,
      linear-gradient(var(--sy), var(--sy)) 100% 100% / var(--sl) 20% no-repeat; }
  body[data-style=stijl] #stage { padding-left: calc(var(--sl) + 32px); padding-right: calc(var(--sl) + 32px); }
  body[data-style=stijl] #task { letter-spacing: -.04em; }
  body[data-style=stijl] #upNext { right: max(calc(72px + env(safe-area-inset-right)), calc(var(--sl) + var(--sw) + 20px)); }
  body[data-style=stijl] #timer { background: none; padding: 0; }
  body[data-style=stijl] #tBar { height: 6px; border-radius: 0; background: #111; }
  body[data-style=stijl] #tBar span { background: var(--sy); }
  html body[data-style=stijl] #actions :is(#done, #add, #boardBtn) { border: 3px solid #111 !important; border-radius: 0 !important; font-weight: 700; padding-top: 14px; padding-bottom: 14px; }
  html body[data-style=stijl] #actions #add:not(.isStep) { background: var(--sy) !important; color: #111 !important; }
  html body[data-style=stijl] #actions #boardBtn:not(.isStep) { background: var(--sb) !important; color: #fff !important; }
  html body[data-style=stijl] #actions #done:not(.isStep) { background: #fff !important; color: #111 !important; }
  body[data-style=stijl] :is(.panel, #rowMenu) { border-radius: 0 !important; border: 3px solid #111; box-shadow: none; }
  @media (max-width: 600px) { body[data-style=stijl] { --sl: 12px; --sw: 5px; } body[data-style=stijl] #stage { padding-left: 32px; padding-right: 32px; } }
  /* Sync */
  .syncJoin { display: flex; gap: 8px; padding: 2px 0 14px; }
  .syncJoin input[type=text] { flex: 1; min-width: 0; font-family: ui-monospace, "SF Mono", "Cascadia Mono", Consolas, monospace; }
  .syncJoin input[aria-invalid=true] { border-color: #e0705c; }
  .syncBox { display: flex; gap: 16px; align-items: center; padding: 16px 0 12px; }
  #syncQr svg { width: 136px; height: 136px; display: block; border-radius: 6px; flex: none; }
  #syncCode { display: block; margin: 6px 0; font: 600 14px ui-monospace, "SF Mono", "Cascadia Mono", Consolas, monospace; letter-spacing: .04em; color: var(--fg); overflow-wrap: anywhere; }
  .syncBox .flsub { text-align: left; }
  #syncState.bad { color: #e0705c; }
  .syncBtns { display: flex; flex-wrap: wrap; gap: 8px; padding: 0 0 14px; }
  .syncBtns .pill { padding: 7px 14px; font-size: 13px; }
  .shareMenu .pill { padding: 7px 14px; font-size: 13px; color: var(--fg); text-decoration: none; }
</style>
</head>
<body>


  <!-- Einstellungen: immer oben rechts -->
  <button id="settingsBtn" data-t-title="settings" data-t-aria="settings">
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>
      </button>

  <!-- Hilfe: immer unten rechts -->
  <button id="helpBtn" data-t-title="help" data-t-aria="help">
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9.5"/><path d="M9.3 9.3a2.8 2.8 0 0 1 5.4 1c0 1.9-2.7 2.4-2.7 4"/><circle cx="12" cy="17.3" r=".7" fill="currentColor"/></svg>
  </button>

  <!-- Danach: nächste Aufgabe, unten rechts -->
  <button type="button" id="upNext" hidden><small data-t="upNext">Danach</small><span id="upNextT"></span></button>

  <!-- Feste Anordnung: Timer, Aufgabe, Knöpfe -->
  <main id="stage">
  <div id="current">
    <!-- Timer: ruhige Kapsel über der Aufgabe -->
    <div id="timerWrap" hidden>
      <div id="timer">
        <span id="tMode" data-t="focus">Fokus</span>
        <span id="tTime">25:00</span>
        <button type="button" class="tround" id="tStart"></button>
        <button type="button" class="tround ghost" id="tSkip" hidden>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 6l8 6-8 6z"/><path d="M18 6v12"/></svg>
        </button>
        <button type="button" class="tround ghost" id="tReset" data-t-title="reset" data-t-aria="resetTimer" hidden>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12a8 8 0 1 0 2.4-5.7"/><path d="M4 4v4h4"/></svg>
        </button>
      </div>
      <div id="tInfo" hidden></div>
    </div>
    <div class="label" id="taskLabel" data-t="now">Jetzt</div>
    <div id="taskRow">
      <div id="task"></div>
    </div>
    <div><div id="tBar" hidden aria-hidden="true"><span></span></div></div>
    <!-- Knopfgruppe: Erledigt · Neue Aufgabe · Board -->
    <div id="actionsHome"><div id="actions">
      <button id="done" hidden data-t="doneBtn" data-t-title="doneTitle">Erledigt</button><button id="next" class="ghost" hidden data-t="nextBtn" data-t-title="nextTitle">Nächste Aufgabe →</button><span class="brk" aria-hidden="true"></span>
      <button class="pill" id="add" data-t-title="newTaskTitle" data-t-aria="newTask">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg><span data-t="newTask">Neue Aufgabe</span>
      </button>
      <button class="pill" id="boardBtn" data-t="board" data-t-title="boardTitle">Board</button>
    </div></div>
    <div><div id="pause" hidden><span></span></div></div>
  </div>
  </main>



  <!-- Neue Aufgabe -->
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

  <!-- Kanban-Board -->
  <div class="overlay" id="boardOv">
    <div class="panel">
      <header class="bhead">
        <button type="button" class="histBtn" id="histBtn" data-t-title="doneListTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5l4.5 4.5L19 7.5"/></svg><span data-t="doneList">Erledigt</span><b id="histCount"></b></button>
        <h2 data-t="board">Board</h2>
        <div class="bhr">
        <button type="button" class="round" id="boardAdd" data-t-aria="newTask" data-t-title="newTask">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
        </button>
          <button type="button" class="xbtn" data-close data-t-aria="close" data-t-title="closeTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button>
        </div>
      </header>
      <p id="boardHint"></p>
      <div class="board">
        <section class="col" data-col="now">
          <div class="stat"><div class="statLabel"><span data-t="now">Jetzt</span><button type="button" class="info" id="info-now" data-t-aria="infoNow">i</button></div><div class="statNum"><span id="num-now"></span><small id="unit-now"></small></div><div class="statSub" id="sub-now"></div></div>
          <div class="group" id="list-now"></div>
        </section>
        <section class="col" data-col="backlog">
          <div class="stat"><div class="statLabel"><span data-t="backlog">Als Nächstes</span><button type="button" class="info" id="info-backlog" data-t-aria="infoBacklog">i</button></div><div class="statNum"><span id="num-backlog"></span><small id="unit-backlog"></small></div><div class="statSub" id="sub-backlog"></div></div>
          <div class="group" id="list-backlog"></div>
        </section>
        <section class="col" data-col="later">
          <div class="stat"><div class="statLabel"><span data-t="later">Irgendwann</span><button type="button" class="info" id="info-later" data-t-aria="infoLater">i</button></div><div class="statNum"><span id="num-later"></span><small id="unit-later"></small></div><button type="button" class="fold" id="foldLater" aria-controls="list-later"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9l6 6 6-6"/></svg></button><div class="statSub" id="sub-later"></div></div>
          <div class="group" id="list-later"></div>
        </section>
      </div>
      <div class="bfoot"><button type="button" class="info keys" id="keysInfo" data-t-aria="keysAria" data-t-tip="keysTip">⌨</button><span id="selKeys" aria-live="polite"></span><button type="button" id="clearAll" data-t="clearBacklog" hidden>Als Nächstes leeren</button>
        <div id="boardTip" role="dialog" data-t-aria="tip" hidden><span data-t="boardTipText">Tipp: Aufgabe anklicken – dann geht alles per Taste. Alle Kürzel stehen unter ⌨.</span><button type="button" id="boardTipOk" data-t="gotIt">Verstanden</button></div>
      </div>
    </div>
  </div>

  <!-- Erledigt: einfache Liste, Aufgaben lassen sich zurückholen -->
  <div class="overlay" id="histOv">
    <div class="panel">
      <div class="phead"><button type="button" class="xbtn" data-close data-t-aria="close" data-t-title="closeTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2 data-t="doneList">Erledigt</h2><button type="button" class="info" data-t-aria="info" data-t-tip="histTip">i</button></div>
      <div class="histList" id="histList"></div>
    </div>
  </div>

  <!-- Hilfe: Kurzanleitung und Tastenkürzel -->
  <div class="overlay" id="helpOv">
    <div class="panel">
      <div class="phead"><button type="button" class="xbtn" data-close data-t-aria="close" data-t-title="closeTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2 data-t="help">Hilfe</h2></div>
      <div id="helpBody"></div>
    </div>
  </div>

  <!-- Einstellungen -->
  <div class="overlay" id="setOv">
    <div class="panel">
      <div class="phead"><button type="button" class="xbtn" data-close data-t-aria="close" data-t-title="closeTitle"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2 data-t="settings">Einstellungen</h2></div>
      <section class="sec">
        <div class="secT" data-t="appearance">Aussehen</div>
        <div class="card">
          <div class="field"><div class="fl" data-t="theme">Theme</div><div class="themes" id="themes"></div></div>
          <div class="field" id="hlRow"><div class="fl"><span class="secT" style="margin:0;font:inherit;letter-spacing:0;text-transform:none;color:inherit"><span data-t="highlight">Highlight-Farbe</span><button type="button" class="info" data-t-aria="hlInfoAria" data-t-tip="hlTip">i</button></span></div><div class="hls" id="hls"></div></div>
          <div class="field"><div class="fl" data-t="wallpaper">Wallpaper</div><div class="themes" id="wps"></div></div>
          <div class="field"><div class="fl" data-t="font">Schriftart</div><div class="seg" id="fonts"></div></div>
          <label class="line" id="gridRow"><span data-t="gridLbl">Links ausrichten (Raster)</span><input type="checkbox" class="switch" id="gridOn"></label>
          <label class="line"><span data-t="shapesLbl">Formen statt Symbole ● ▲ ■</span><input type="checkbox" class="switch" id="shapesOn"></label>
          <div class="field"><div class="fl"><span data-t="taskSize">Größe der Aufgabe</span><output id="taskScaleOut"></output></div><input type="range" id="taskScale" min="60" max="160" step="5"></div>
          <div class="field"><div class="fl"><span data-t="btnSize">Größe der Knöpfe</span><output id="btnScaleOut"></output></div><input type="range" id="btnScale" min="60" max="160" step="5"></div>
          <div class="field"><div class="fl"><span data-t="timerSize">Größe des Timers</span><output id="timerScaleOut"></output></div><input type="range" id="timerScale" min="60" max="160" step="5"></div>
        </div>
      </section>
      <section class="sec">
        <div class="secT"><span data-t="timerSec">Timer (Pomodoro)</span><button type="button" class="info" data-t-aria="timerInfoAria" data-t-tip="timerTip">i</button></div>
        <div class="card">
          <label class="line"><span data-t="timerShow">Timer über der Aufgabe anzeigen</span><input type="checkbox" class="switch" id="timerOn"></label>
          <label class="line" data-dep="timer"><span data-t="focus">Fokus</span><span class="num"><input type="number" id="focusMin" min="1" max="120" inputmode="numeric"> <span data-t="minShort">Min.</span></span></label>
          <label class="line" data-dep="timer"><span data-t="breakLbl">Pause</span><span class="num"><input type="number" id="breakMin" min="1" max="60" inputmode="numeric"> <span data-t="minShort">Min.</span></span></label>
          <label class="line" data-dep="timer" id="notifyRow"><span><span data-t="notifyLbl">Benachrichtigung, wenn die Zeit um ist</span><span class="flsub" id="notifyMsg" style="display:block;text-align:left;margin-top:2px"></span></span><input type="checkbox" class="switch" id="notifyOn"></label>
        </div>
      </section>
      <section class="sec" id="syncSec" hidden>
        <div class="secT"><span data-t="syncSec">Sync</span><button type="button" class="info" data-t-aria="syncInfoAria" data-t-tip="syncTip">i</button></div>
        <div class="card">
          <div id="syncOff">
            <div class="line"><span data-t="syncLbl">Aufgaben auf allen Geräten</span><button type="button" class="pill" id="syncStart" data-t="syncStart">Einschalten</button></div>
            <form id="syncJoin" class="syncJoin"><input type="text" id="syncInput" data-t-ph="syncPh" autocomplete="off" autocapitalize="off" spellcheck="false"><button type="submit" class="pill" data-t="syncJoin">Verbinden</button></form>
          </div>
          <div id="syncOn" hidden>
            <div class="syncBox"><div id="syncQr"></div><div><div class="flsub" data-t="syncScan">Mit dem anderen Gerät scannen</div><code id="syncCode"></code><div id="syncState" class="flsub" role="status"></div></div></div>
            <div class="syncBtns"><button type="button" class="pill" id="syncCopy" data-t="copyLink">Link kopieren</button><button type="button" class="pill" id="syncNew" data-t="syncNew">Neuer Code</button><button type="button" class="pill" id="syncStop" data-t="syncStop">Ausschalten</button></div>
          </div>
        </div>
      </section>
      <section class="sec">
        <div class="secT" data-t="app">App</div>
        <div class="card">
          <div class="field"><div class="fl" data-t="language">Sprache</div><div class="seg" id="langs"></div></div>
          <div class="line"><span data-t="manual">Anleitung &amp; Kürzel</span><button type="button" class="pill" id="helpOpen" data-t="open">Öffnen</button></div>
          <div class="line"><span data-t="version">Version</span><span class="flsub" id="appVer">–</span></div>
          <div id="updRow"><button type="button" class="pill" id="updBtn" data-t="checkUpdate">Nach Update suchen</button><span id="updMsg" role="status"></span></div>
          <div class="line"><span data-t="shareApp">App teilen</span><button type="button" class="pill" id="shareBtn" aria-haspopup="true" aria-expanded="false"><span id="shareIco" aria-hidden="true"></span><span data-t="share">Teilen</span></button></div>
          <div class="shareMenu" id="shareMenu" hidden>
            <button type="button" class="pill" id="shareCopy" data-t="copyLink">Link kopieren</button>
            <a class="pill" id="shareWa" target="_blank" rel="noopener">WhatsApp</a>
            <a class="pill" id="shareTg" target="_blank" rel="noopener">Telegram</a>
            <a class="pill" id="shareMail" data-t="email">E-Mail</a>
          </div>
        </div>
      </section>
    </div>
  </div>

  <!-- Aktionsmenü einer Aufgabe im Board (⋯ oder Rechtsklick) -->
  <div id="rowMenu" role="menu" hidden></div>

  <!-- Rückgängig -->
  <div id="upd" role="status" hidden><span data-t="updAvail">Neue Version verfügbar</span><button type="button" id="updReload" data-t="reload">Aktualisieren</button></div>
  <div id="toast" role="status"><span id="toastMsg"></span><button type="button" id="undoBtn" data-t="undo">Rückgängig</button></div>

<script>
const KEY = 'startpage-v1';

function load() {
  try { return JSON.parse(localStorage.getItem(KEY)) || {}; } catch { return {}; }
}
const FONTS = {
  'Theme':    null,                                       // nimmt die Schrift des Themes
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
const FONT_W = { Instrument: 400, Basteleur: 700, Syne: 700, Fraunces: 560, Grotesk: 600 };   // Stärke der Aufgabe je Schrift
const saved = load(), isNew = !Object.keys(saved).length;
// Neue Nutzer: Papier – hell oder dunkel, je nach Systemeinstellung
const defaultTheme = () => matchMedia('(prefers-color-scheme: dark)').matches ? 'papierDunkel' : 'papier';
let state = Object.assign({ colors: {}, history: [], now: [], backlog: [], later: [], doneText: null, timerOn: true, notify: true, focusMin: 25, breakMin: 5, theme: defaultTheme(), lastDay: null, font: 'Theme', highlight: null, kioskColor: null, wallpaper: null, taskScale: 100, spent: {}, boardTip: false, laterOpen: true, btnScale: 100, timerScale: 100, grid: false, shapes: false, lang: null, tour: isNew ? 0 : 3 }, saved);
if (isNew) state.v = 4;
// Uhr, Größen und Positionen gibt es nicht mehr – alte Schlüssel aufräumen
['btnPos', 'bg', 'clock', 'taskSize', 'showClock', 'posClock', 'posTask', 'pos'].forEach(k => delete state[k]);
// ältere Version hatte nur eine einzelne aktuelle Aufgabe 'current'
if (state.current && !state.now.includes(state.current)) state.now.unshift(state.current);
delete state.current;
// Version 2: anksbanks wird Standard – auch für bereits gespeicherte Daten einmalig umstellen
if ((state.v || 0) < 2) { state.theme = 'anksbanks'; state.v = 2; }
// Version 3: Schrift „Theme“ wird Standard – wer noch die alte Standardschrift hatte, bekommt einmalig die Theme-Schrift
if ((state.v || 0) < 3) { if (state.font === 'Standard') state.font = 'Theme'; state.v = 3; }
// Version 4: Irgendwann ist im Board standardmäßig aufgeklappt
if (state.v < 4) { state.laterOpen = true; state.v = 4; }
state.timer = Object.assign({ mode: 'focus', running: false, endsAt: 0, left: null, task: null }, state.timer);
function save() {
  // Farben gehören zum Aufgabentext – verwaiste Einträge aufräumen
  const all = new Set([...state.now, ...state.backlog, ...state.later, state.doneText]);
  Object.keys(state.colors).forEach(t => { if (!all.has(t)) delete state.colors[t]; });
  Object.keys(state.spent).forEach(t => { if (!all.has(t)) delete state.spent[t]; });   // Fokuszeit offener Aufgaben
  try { localStorage.setItem(KEY, JSON.stringify(state)); } catch {}
  window.syncSoon?.(); }

const $ = id => document.getElementById(id);

/* ---------- Sprache: Deutsch / Englisch (Start: Sprache des Browsers, umschaltbar in den Einstellungen) ---------- */
const lang = state.lang === 'en' || state.lang === 'de' ? state.lang : ((navigator.language || 'de').toLowerCase().startsWith('de') ? 'de' : 'en');
const q = s => lang === 'de' ? `„${s}“` : `“${s}”`;   // Anführungszeichen je Sprache
const I18N = {
  de: {
    settings: 'Einstellungen', focus: 'Fokus', reset: 'Zurücksetzen', resetTimer: 'Timer zurücksetzen',
    now: 'Jetzt', backlog: 'Als Nächstes', later: 'Irgendwann',
    doneBtn: 'Erledigt', doneTitle: 'Erledigt (Strg+Enter)', nextBtn: 'Nächste Aufgabe →', nextTitle: 'Nächste Aufgabe (Strg+Enter)',
    newTask: 'Neue Aufgabe', newTaskTitle: 'Neue Aufgabe (oder einfach lostippen)', board: 'Board',
    boardTitle: 'Alle Aufgaben: Jetzt, Als Nächstes, Irgendwann (Taste B)',
    close: 'Schließen', closeTitle: 'Schließen (Esc)', info: 'Info', addPh: 'Was steht an?', knownTasks: 'Bekannte Aufgaben',
    addMore: '+ Weitere', addMoreTitle: 'Hinzufügen und gleich die nächste eintippen (Shift+Enter)', add: 'Hinzufügen', addTitle: 'Hinzufügen (Enter)',
    doneList: 'Erledigt', doneListTitle: 'Erledigte Aufgaben',
    infoNow: 'Info zu Jetzt', infoBacklog: 'Info zu Als Nächstes', infoLater: 'Info zu Irgendwann',
    keysAria: 'Tastenkürzel',
    keysTip: 'Aufgabe anklicken oder ↑ ↓  auswählen\n⇧ + ↑ ↓  verschieben\nE  erledigen · F  als Fokus\n1–6  Farbe · 0  keine Farbe\nEnter  Menü · Entf  löschen\nN  neue Aufgabe\nZeilen lassen sich auch ziehen.',
    clearBacklog: 'Als Nächstes leeren', tip: 'Tipp', boardTipText: 'Tipp: Aufgabe anklicken – dann geht alles per Taste. Alle Kürzel stehen unter ⌨.', gotIt: 'Verstanden',
    histTip: 'Hier landen erledigte Aufgaben (die letzten 300).\nDie Minuten zeigen, wie lange der Fokus-Timer für die Aufgabe gelaufen ist.\n↺ holt eine Aufgabe zurück – ist „Jetzt“ leer, wird sie dein Fokus, sonst landet sie in „Als Nächstes“.',
    appearance: 'Aussehen', theme: 'Theme', highlight: 'Highlight-Farbe', hlInfoAria: 'Info zur Highlight-Farbe',
    hlTip: 'Färbt deinen nächsten Schritt: den Knopf, der gerade dran ist, die FOKUS-Plakette und die Fortschrittslinie. Nur bei Papier und Kiosk.',
    wallpaper: 'Wallpaper', wpNames: { none: 'Keins', verlauf: 'Verlauf', flecken: 'Flecken', wellen: 'Wellen', punkte: 'Punkte', ringe: 'Ringe', halbton: 'Halbton', kreuze: 'Kreuze' },
    upNext: 'Danach',
    btnSize: 'Größe der Knöpfe', gridLbl: 'Links ausrichten (Raster)', shapesLbl: 'Formen statt Symbole ● ▲ ■', timerSize: 'Größe des Timers', manual: 'Anleitung & Kürzel', open: 'Öffnen',
    helpHtml: '<h3>So geht’s</h3><ul><li>Oben steht immer nur <b>eine</b> Aufgabe – die, an der du gerade bist.</li><li>Neue Aufgabe: einfach lostippen oder <b>+</b>. Enter fügt hinzu.</li><li>▶ startet den Fokus-Timer. Ist die Zeit um, kommt eine kurze Pause.</li><li><b>Erledigt</b>, wenn du fertig bist – dann holst du dir die nächste.</li><li>Im <b>Board</b> sortierst du: Jetzt (max. 2), Als Nächstes, Irgendwann. Zeilen lassen sich ziehen.</li><li>Farbig ist immer der nächste Schritt.</li><li>Unten rechts steht, was danach kommt – antippen öffnet das Board.</li><li>Aufgabentext anklicken, um ihn zu ändern.</li></ul><h3>Startseite</h3><table><tr><td>Tippen</td><td>Neue Aufgabe</td></tr><tr><td><kbd>Strg</kbd> + <kbd>Enter</kbd></td><td>Erledigt / Nächste Aufgabe</td></tr><tr><td><kbd>B</kbd></td><td>Board öffnen</td></tr><tr><td><kbd>Enter</kbd> / <kbd>F2</kbd></td><td>Aufgabe bearbeiten (wenn ausgewählt)</td></tr><tr><td><kbd>Esc</kbd></td><td>Fenster schließen</td></tr></table><h3>Neue Aufgabe</h3><table><tr><td><kbd>Enter</kbd></td><td>Hinzufügen und schließen</td></tr><tr><td><kbd>⇧</kbd> + <kbd>Enter</kbd></td><td>Hinzufügen, Feld bleibt offen</td></tr></table><h3>Board</h3><table><tr><td>Klick / <kbd>↑</kbd> <kbd>↓</kbd></td><td>Aufgabe auswählen</td></tr><tr><td><kbd>⇧</kbd> + <kbd>↑</kbd> <kbd>↓</kbd></td><td>Verschieben</td></tr><tr><td><kbd>E</kbd></td><td>Erledigt</td></tr><tr><td><kbd>F</kbd></td><td>Als Fokus</td></tr><tr><td><kbd>1</kbd>–<kbd>6</kbd> · <kbd>0</kbd></td><td>Farbe · keine Farbe</td></tr><tr><td><kbd>Enter</kbd></td><td>Menü</td></tr><tr><td><kbd>Entf</kbd></td><td>Löschen (mit Rückgängig)</td></tr><tr><td><kbd>N</kbd></td><td>Neue Aufgabe</td></tr></table>',
    syncSec: 'Sync', syncInfoAria: 'Info zum Sync', syncLbl: 'Aufgaben auf allen Geräten', syncStart: 'Einschalten', syncPh: 'Code vom anderen Gerät', syncJoin: 'Verbinden',
    syncScan: 'Mit dem anderen Gerät scannen', syncNew: 'Neuer Code', syncStop: 'Ausschalten', syncOffline: 'Offline – wird später synchronisiert', syncConnecting: 'Verbinde …',
    syncOkNow: 'Synchronisiert', syncOkAgo: m => `Synchronisiert · vor ${m} Min.`,
    syncTip: 'Deine Aufgaben auf allen Geräten: QR-Code mit dem Handy scannen oder den Code am anderen Gerät eingeben.\nEnde-zu-Ende verschlüsselt – der Code bleibt auf deinen Geräten, der Server sieht nur unlesbare Daten. Kein Konto, keine E-Mail.\nWer den Code hat, sieht deine Aufgaben. „Neuer Code“ macht den alten ungültig.\nTheme, Größen und Timer bleiben pro Gerät.',
    font: 'Schriftart', taskSize: 'Größe der Aufgabe', timerSec: 'Timer (Pomodoro)', timerInfoAria: 'Info zum Timer',
    timerTip: 'Nach der Fokuszeit ertönt ein kurzes Signal (bist du in einem anderen Tab oder Fenster, kommt zusätzlich eine Benachrichtigung) und die Pause ist bereit – starten tust du sie selbst.',
    timerShow: 'Timer über der Aufgabe anzeigen', breakLbl: 'Pause', minShort: 'Min.', notifyLbl: 'Benachrichtigung, wenn die Zeit um ist',
    app: 'App', language: 'Sprache', version: 'Version', checkUpdate: 'Nach Update suchen', shareApp: 'App teilen', share: 'Teilen', copyLink: 'Link kopieren', copied: '✓ Kopiert', email: 'E-Mail', shareText: 'Eine Aufgabe nach der anderen:', updAvail: 'Neue Version verfügbar', reload: 'Aktualisieren', undo: 'Rückgängig',
    fontNames: { Theme: 'Theme', Standard: 'Standard', Schmal: 'Schmal', Serif: 'Serif', Elegant: 'Elegant', Mono: 'Mono' },
    themeNames: { papier: 'Papier', papierDunkel: 'Papier dunkel', kiosk: 'Kiosk', atelier: 'Atelier', glut: 'Glut', taktik: 'Taktik', standard: 'Standard', raster: 'Raster', quadrat: 'Quadrat', stijl: 'Stijl' },
    kioskNames: { gruen: 'Neongrün', orange: 'Orange', lila: 'Lila', pink: 'Pink', blau: 'Blau' },
    hlNames: { none: 'Keine', flieder: 'Flieder', dunkelrot: 'Dunkelrot', hellgelb: 'Hellgelb', salbei: 'Salbei', blau: 'Blau' },
    colorNames: { red: 'Rot', orange: 'Orange', yellow: 'Gelb', green: 'Grün', blue: 'Blau', purple: 'Lila' },
    pausing: 'Innehalten', taskDone: 'Aufgabe erledigt', clickToEdit: 'Klicken zum Bearbeiten',
    nothingFocus: 'Nichts im Fokus.', nothing: 'Nichts zu tun – leg eine neue Aufgabe an.', pullNext: x => `Weiter mit ${q(x)} →`,
    tour1: 'Hier legst du Aufgaben an – oder tipp einfach los. Die erste wird sofort dein Fokus.',
    tour2: 'Im Board siehst du alles: Jetzt, Als Nächstes, Irgendwann. Taste B öffnet es.',
    tour3: 'Der Timer gibt dir 25 Minuten Fokus, dann 5 Minuten Pause. Einstellbar über das Zahnrad.',
    tourNext: 'Weiter', tourDone: 'Los geht’s', tourSkip: 'Überspringen',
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
    subNow: 'Höchstens 2. Die oberste steht als Fokus auf der Startseite.', emptyNow: 'Leer – zieh eine Aufgabe aus „Als Nächstes“ hierher.',
    subBacklog: 'Neue Aufgaben landen hier (ist „Jetzt“ leer, wird die neue direkt dein Fokus). Hol dir von hier, was du angehen willst.', emptyBacklog: 'Leer – neue Aufgaben mit + anlegen.',
    subLater: 'Unwichtiges und alles, was warten kann. Bleibt eingeklappt, bis du es brauchst.', emptyLater: 'Leer – zieh Aufgaben hierher, die warten können.',
    task1: 'Aufgabe', tasksN: 'Aufgaben',
    kDone: 'erledigen', kFocus: 'Fokus', kArrow: '⇧ + ↑↓', kMove: 'verschieben', kColor: 'Farbe', kMenu: 'Menü', kDel: 'Entf', kDelete: 'löschen',
    focusTag: 'FOKUS', focusTagTitle: 'Steht auf der Startseite', actions: 'Aktionen', actionsFor: x => `Aktionen für ${q(x)}`,
    mDone: '✓ Erledigt', mSetFocus: 'Als Fokus setzen', mMoveTo: c => `Nach ${c} verschieben`, mColor: 'Farbe', mColorAria: c => `Farbe: ${c}`, mNoColor: 'Keine Farbe', mDelete: 'Löschen',
    deleted: x => `${q(x)} gelöscht`, full: '„Jetzt“ ist voll – erst eine erledigen oder verschieben.',
    help: 'Hilfe', foldShow: 'Aufklappen', foldHide: 'Einklappen', touchTip: 'Aufgabe kurz gedrückt halten und ziehen, um sie zu verschieben.\n⋯ zeigt alle Aktionen: Erledigt, Verschieben, Farbe, Löschen.',
    newDay: 'Neuer Tag. Was bleibt, was kann weg, was kommt später?',
    addHint: 'Ist „Jetzt“ leer, wird die neue Aufgabe dein Fokus und der Timer startet – sonst landet sie in „Als Nächstes“.',
    addHintTouch: '„+ Weitere“ fügt hinzu und lässt das Feld offen für die nächste.', addHintKeys: 'Enter = hinzufügen, Shift+Enter = noch eine, Esc = schließen.',
    dup: (x, c) => `${q(x)} steht schon in ${q(c)}.`, addedFocus: x => `✓ ${q(x)} ist jetzt dein Fokus.`, addedBacklog: x => `✓ ${q(x)} in ${q('Als Nächstes')} notiert.`,
    notedBacklog: x => `${q(x)} in ${q('Als Nächstes')} notiert`, cleared: n => `Als Nächstes geleert (${n})`,
    local: 'lokal', onlineOnly: 'Nur in der Online-Version.', searching: 'Suche …', noConn: 'Keine Verbindung.', loadingNew: 'Neue Version wird geladen …', latest: 'Du hast die neueste Version.'
  },
  en: {
    settings: 'Settings', focus: 'Focus', reset: 'Reset', resetTimer: 'Reset timer',
    now: 'Now', backlog: 'Next', later: 'Someday',
    doneBtn: 'Done', doneTitle: 'Done (Ctrl+Enter)', nextBtn: 'Next task →', nextTitle: 'Next task (Ctrl+Enter)',
    newTask: 'New task', newTaskTitle: 'New task (or just start typing)', board: 'Board',
    boardTitle: 'All tasks: Now, Next, Someday (key B)',
    close: 'Close', closeTitle: 'Close (Esc)', info: 'Info', addPh: 'What needs doing?', knownTasks: 'Known tasks',
    addMore: '+ Another', addMoreTitle: 'Add and type the next one right away (Shift+Enter)', add: 'Add', addTitle: 'Add (Enter)',
    doneList: 'Done', doneListTitle: 'Completed tasks',
    infoNow: 'About Now', infoBacklog: 'About Next', infoLater: 'About Someday',
    keysAria: 'Keyboard shortcuts',
    keysTip: 'Click a task or use ↑ ↓  to select\n⇧ + ↑ ↓  move\nE  done · F  set as focus\n1–6  color · 0  no color\nEnter  menu · Del  delete\nN  new task\nYou can also drag rows.',
    clearBacklog: 'Clear Next', tip: 'Tip', boardTipText: 'Tip: click a task – then everything works with the keyboard. All shortcuts are under ⌨.', gotIt: 'Got it',
    histTip: 'Completed tasks end up here (the last 300).\nThe minutes show how long the focus timer ran for the task.\n↺ brings a task back – if “Now” is empty it becomes your focus, otherwise it goes to “Next”.',
    appearance: 'Appearance', theme: 'Theme', highlight: 'Highlight color', hlInfoAria: 'About the highlight color',
    hlTip: 'Colors your next step: the button that is up next, the FOCUS badge and the progress line. Paper and Kiosk themes only.',
    wallpaper: 'Wallpaper', wpNames: { none: 'None', verlauf: 'Gradient', flecken: 'Blobs', wellen: 'Waves', punkte: 'Dots', ringe: 'Rings', halbton: 'Halftone', kreuze: 'Crosses' },
    upNext: 'Up next',
    btnSize: 'Button size', gridLbl: 'Align left (grid)', shapesLbl: 'Shapes instead of icons ● ▲ ■', timerSize: 'Timer size', manual: 'Guide & shortcuts', open: 'Open',
    helpHtml: '<h3>How it works</h3><ul><li>The page shows just <b>one</b> task – the one you’re on right now.</li><li>New task: start typing or press <b>+</b>. Enter adds it.</li><li>▶ starts the focus timer. When it’s up, take a short break.</li><li>Hit <b>Done</b> when you’re finished – then pull in the next one.</li><li>In the <b>Board</b> you sort: Now (max. 2), Next, Someday. Rows can be dragged.</li><li>The colored button is always your next step.</li><li>Bottom right shows what’s up next – tap it to open the board.</li><li>Click the task text to edit it.</li></ul><h3>Home</h3><table><tr><td>Type</td><td>New task</td></tr><tr><td><kbd>Ctrl</kbd> + <kbd>Enter</kbd></td><td>Done / Next task</td></tr><tr><td><kbd>B</kbd></td><td>Open board</td></tr><tr><td><kbd>Enter</kbd> / <kbd>F2</kbd></td><td>Edit task (when selected)</td></tr><tr><td><kbd>Esc</kbd></td><td>Close window</td></tr></table><h3>New task</h3><table><tr><td><kbd>Enter</kbd></td><td>Add and close</td></tr><tr><td><kbd>⇧</kbd> + <kbd>Enter</kbd></td><td>Add, keep field open</td></tr></table><h3>Board</h3><table><tr><td>Click / <kbd>↑</kbd> <kbd>↓</kbd></td><td>Select task</td></tr><tr><td><kbd>⇧</kbd> + <kbd>↑</kbd> <kbd>↓</kbd></td><td>Move</td></tr><tr><td><kbd>E</kbd></td><td>Done</td></tr><tr><td><kbd>F</kbd></td><td>Set as focus</td></tr><tr><td><kbd>1</kbd>–<kbd>6</kbd> · <kbd>0</kbd></td><td>Color · no color</td></tr><tr><td><kbd>Enter</kbd></td><td>Menu</td></tr><tr><td><kbd>Del</kbd></td><td>Delete (with undo)</td></tr><tr><td><kbd>N</kbd></td><td>New task</td></tr></table>',
    syncSec: 'Sync', syncInfoAria: 'About sync', syncLbl: 'Tasks on all your devices', syncStart: 'Turn on', syncPh: 'Code from your other device', syncJoin: 'Connect',
    syncScan: 'Scan with your other device', syncNew: 'New code', syncStop: 'Turn off', syncOffline: 'Offline – will sync later', syncConnecting: 'Connecting …',
    syncOkNow: 'Synced', syncOkAgo: m => `Synced · ${m} min ago`,
    syncTip: 'Your tasks on all your devices: scan the QR code with your phone or enter the code on the other device.\nEnd-to-end encrypted – the code stays on your devices, the server only sees unreadable data. No account, no email.\nAnyone with the code can see your tasks. “New code” makes the old one invalid.\nTheme, sizes and timer stay per device.',
    font: 'Font', taskSize: 'Task size', timerSec: 'Timer (Pomodoro)', timerInfoAria: 'About the timer',
    timerTip: 'When focus time is up you hear a short signal (if you are in another tab or window, you also get a notification) and the break is ready – you start it yourself.',
    timerShow: 'Show timer above the task', breakLbl: 'Break', minShort: 'min', notifyLbl: 'Notify me when time is up',
    app: 'App', language: 'Language', version: 'Version', checkUpdate: 'Check for updates', shareApp: 'Share app', share: 'Share', copyLink: 'Copy link', copied: '✓ Copied', email: 'Email', shareText: 'One task at a time:', updAvail: 'New version available', reload: 'Reload', undo: 'Undo',
    fontNames: { Theme: 'Theme', Standard: 'Default', Schmal: 'Narrow', Serif: 'Serif', Elegant: 'Elegant', Mono: 'Mono' },
    themeNames: { papier: 'Paper', papierDunkel: 'Paper dark', kiosk: 'Kiosk', atelier: 'Atelier', glut: 'Ember', taktik: 'Tactical', standard: 'Slate', raster: 'Grid', quadrat: 'Square', stijl: 'Stijl' },
    kioskNames: { gruen: 'Neon green', orange: 'Orange', lila: 'Purple', pink: 'Pink', blau: 'Blue' },
    hlNames: { none: 'None', flieder: 'Lilac', dunkelrot: 'Dark red', hellgelb: 'Light yellow', salbei: 'Sage', blau: 'Blue' },
    colorNames: { red: 'Red', orange: 'Orange', yellow: 'Yellow', green: 'Green', blue: 'Blue', purple: 'Purple' },
    pausing: 'Take a breath', taskDone: 'Task done', clickToEdit: 'Click to edit',
    nothingFocus: 'Nothing in focus.', nothing: 'Nothing to do – add a new task.', pullNext: x => `Continue with ${q(x)} →`,
    tour1: 'Add tasks here – or just start typing. The first one becomes your focus right away.',
    tour2: 'The board shows everything: Now, Next, Someday. Press B to open it.',
    tour3: 'The timer gives you 25 minutes of focus, then a 5-minute break. Adjust it via the gear.',
    tourNext: 'Next', tourDone: 'Let’s go', tourSkip: 'Skip',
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
    subNow: 'At most 2. The top one is your focus on the start page.', emptyNow: 'Empty – drag a task here from “Next”.',
    subBacklog: 'New tasks land here (if “Now” is empty, the new one becomes your focus right away). Pick what you want to tackle.', emptyBacklog: 'Empty – add new tasks with +.',
    subLater: 'Unimportant things and anything that can wait. Stays folded away until you need it.', emptyLater: 'Empty – drag tasks here that can wait.',
    task1: 'task', tasksN: 'tasks',
    kDone: 'done', kFocus: 'focus', kArrow: '⇧ + ↑↓', kMove: 'move', kColor: 'color', kMenu: 'menu', kDel: 'Del', kDelete: 'delete',
    focusTag: 'FOCUS', focusTagTitle: 'Shown on the start page', actions: 'Actions', actionsFor: x => `Actions for ${q(x)}`,
    mDone: '✓ Done', mSetFocus: 'Set as focus', mMoveTo: c => `Move to ${c}`, mColor: 'Color', mColorAria: c => `Color: ${c}`, mNoColor: 'No color', mDelete: 'Delete',
    deleted: x => `${q(x)} deleted`, full: '“Now” is full – finish or move one first.',
    help: 'Help', foldShow: 'Show', foldHide: 'Hide', touchTip: 'Press and hold a task, then drag to move it.\n⋯ shows all actions: done, move, color, delete.',
    newDay: 'New day. What stays, what goes, what can wait?',
    addHint: 'If “Now” is empty, the new task becomes your focus and the timer starts – otherwise it goes to “Next”.',
    addHintTouch: '“+ Another” adds it and keeps the field open for the next one.', addHintKeys: 'Enter = add, Shift+Enter = add another, Esc = close.',
    dup: (x, c) => `${q(x)} is already in ${q(c)}.`, addedFocus: x => `✓ ${q(x)} is now your focus.`, addedBacklog: x => `✓ ${q(x)} added to ${q('Next')}.`,
    notedBacklog: x => `${q(x)} added to ${q('Next')}`, cleared: n => `Next cleared (${n})`,
    local: 'local', onlineOnly: 'Only in the online version.', searching: 'Checking …', noConn: 'No connection.', loadingNew: 'Loading new version …', latest: 'You’re up to date.'
  }
};
// Text holen; Funktionen bekommen die Werte (z. B. Aufgabentext) übergeben
function tr(key, ...a) { const v = I18N[lang][key] ?? I18N.de[key] ?? key; return typeof v === 'function' ? v(...a) : v; }
// Feste Texte im HTML: data-t (Text), data-t-title, data-t-aria, data-t-tip, data-t-ph
function applyStaticTexts() {
  document.documentElement.lang = lang;
  document.querySelectorAll('[data-t]').forEach(el => { el.textContent = tr(el.dataset.t); });
  document.querySelectorAll('[data-t-title]').forEach(el => { el.title = tr(el.dataset.tTitle); });
  document.querySelectorAll('[data-t-aria]').forEach(el => { el.setAttribute('aria-label', tr(el.dataset.tAria)); });
  document.querySelectorAll('[data-t-tip]').forEach(el => { el.dataset.tip = tr(el.dataset.tTip); });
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

/* ---------- Sekundentakt: Tageswechsel und Timer ---------- */
function tick() {
  checkNewDay();
  renderTimer();
  tickBoardDur();
}

/* ---------- Themes ---------- */
const hexA = (h, a) => { const n = parseInt(h.slice(1), 16); return `rgba(${n >> 16},${(n >> 8) & 255},${n & 255},${a})`; };
// t: bg, fg, panel (Fenster), tint/tint2 (Flächen), line, muted, accent (Hauptaktion), accent2 (Navigation/Fokus), danger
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
  // Papier (hell/dunkel): Off-White bzw. fast Schwarz, Haarlinien, kleine Ecken, keine Akzentfarben
  papier: mkTheme('Papier', { style: 'papier', display: 'Grotesk', bg: '#fafaf9', fg: '#0a0a0a', muted: '#6b6b6b', line: '#e5e5e5', panel: '#ffffff', tint: '#ffffff', tint2: '#f2f2f0',
    accent: '#0a0a0a', accentFg: '#fafaf9', accent2: '#0a0a0a', accent2Fg: '#fafaf9', danger: '#b42318' }),
  papierDunkel: mkTheme('Papier dunkel', { style: 'papier', display: 'Grotesk', bg: '#0a0a0a', fg: '#fafaf9', muted: '#a1a1a1', line: '#262626', panel: '#141414', tint: '#141414', tint2: '#1f1f1f',
    accent: '#fafaf9', accentFg: '#0a0a0a', accent2: '#fafaf9', accent2Fg: '#0a0a0a', danger: '#f97066' }),
  // Kiosk: hellgrau wie ein alter Desktop, graue Knöpfe mit Emoji, eine knallige Akzentfarbe (wählbar)
  kiosk: mkTheme('Kiosk', { style: 'kiosk', display: 'Instrument', bg: '#f1f1f1', fg: '#111111', muted: '#5e5e5e', line: '#d9d9d9', panel: '#f7f7f7', tint: '#ffffff', tint2: '#e3e3e3',
    accent: '#e3e3e3', accentFg: '#111111', accent2: '#55f23e', accent2Fg: '#111111', danger: '#c8321e' }),
  // Atelier: Ultramarin mit feinem Raster, weiße Sprechblasen-Fenster, Mintgrün als Akzent, ausdrucksstarke Serifenschrift
  atelier: mkTheme('Atelier', { style: 'atelier', display: 'Fraunces', bg: '#0a1eaa', fg: '#ffffff', muted: 'rgba(255,255,255,.8)', line: 'rgba(255,255,255,.25)', panel: '#ffffff',
    tint: 'rgba(255,255,255,.1)', tint2: 'rgba(255,255,255,.2)', accent: '#5ff48f', accentFg: '#0a1240', accent2: '#5ff48f', accent2Fg: '#0a1240', danger: '#ffd0c2' }),
  // Glut: Verlauf von Orange-Rot zu fast Schwarz, weiße Schrift, schwarze Karten
  glut: mkTheme('Glut', { style: 'glut', display: 'Instrument', bg: '#9e2a10', fg: '#ffffff', muted: 'rgba(255,255,255,.78)', line: 'rgba(255,255,255,.28)', panel: '#000000',
    tint: 'rgba(0,0,0,.28)', tint2: 'rgba(255,255,255,.16)', accent: '#ffffff', accentFg: '#000000', accent2: '#000000', accent2Fg: '#ffffff', danger: '#ffb59e' }),
  // Taktik: tiefschwarz, Khaki und Oliv, eckig, Sucher-Ecken
  taktik: mkTheme('Taktik', { style: 'taktik', display: 'Syne', bg: '#000000', fg: '#f2f2ee', muted: '#a3a39a', line: '#2e2e2a', panel: '#0a0a0a', tint: '#111110', tint2: '#1c1c19',
    accent: '#c8bf8a', accentFg: '#0a0a0a', accent2: '#8a8650', accent2Fg: '#0a0a0a', danger: '#e5484d' }),
  anksbanks: mkTheme('anksbanks', { bg: '#c7ebe1', fg: '#3b3550', muted: 'rgba(59,53,80,.78)', line: 'rgba(59,53,80,.14)', panel: '#e3f5ef',
    tint: 'rgba(255,255,255,.55)', tint2: '#ffffff', accent: '#e1e65a', accentFg: '#3b3550', accent2: '#cbb6ee', accent2Fg: '#3b3550', danger: '#c4513e' }),
  standard: mkTheme('Standard', { bg: '#1f2a30', fg: '#f3f1ea', panel: '#1f2a30', tint: 'rgba(255,255,255,.06)', tint2: 'rgba(255,255,255,.14)' }),
  // Farben nach draculatheme.com/spec
  dracula: mkTheme('Dracula', { bg: '#282A36', fg: '#F8F8F2', line: '#44475A', panel: '#21222C', tint: '#343746', tint2: '#424450',
    accent: '#50FA7B', accentFg: '#282A36', accent2: '#BD93F9', accent2Fg: '#282A36', danger: '#FF5555' }),
  alucard: mkTheme('Alucard', { bg: '#FFFBEB', fg: '#1F1F1F', line: '#CFCFDE', panel: '#EFEDDC', tint: '#FFFBEB', tint2: '#DEDCCF',
    accent: '#14710A', accentFg: '#FFFBEB', accent2: '#644AC9', accent2Fg: '#FFFBEB', danger: '#CB3A2A' }),
  mocha: mkTheme('Catppuccin Mocha', { bg: '#1e1e2e', fg: '#cdd6f4', muted: '#a6adc8', line: '#45475a', panel: '#181825', tint: '#313244', tint2: '#45475a',
    accent: '#a6e3a1', accentFg: '#1e1e2e', accent2: '#cba6f7', accent2Fg: '#1e1e2e', danger: '#f38ba8' }),
  latte: mkTheme('Catppuccin Latte', { bg: '#eff1f5', fg: '#4c4f69', muted: '#6c6f85', line: '#ccd0da', panel: '#e6e9ef', tint: '#eff1f5', tint2: '#ccd0da',
    accent: '#40a02b', accentFg: '#1e1e2e', accent2: '#8839ef', accent2Fg: '#eff1f5', danger: '#d20f39' }),
  // Raster: Neue Typografie – Off-White, Schwarz, ein Rot, asymmetrisch links
  raster: mkTheme('Raster', { style: 'raster', display: 'Grotesk', bg: '#fafaf8', fg: '#111111', muted: '#6b6b6b', line: '#deded8', panel: '#fafaf8', tint: '#ffffff', tint2: '#efefea',
    accent: '#d6402b', accentFg: '#ffffff', accent2: '#d6402b', accent2Fg: '#ffffff', danger: '#b42318' }),
  // Quadrat: Suprematismus – Weiß, Schwarz, ein Rot, schräger Fortschritt
  quadrat: mkTheme('Quadrat', { style: 'quadrat', display: 'Grotesk', bg: '#ffffff', fg: '#111111', muted: '#595959', line: '#ececec', panel: '#ffffff', tint: '#ffffff', tint2: '#f2f2f2',
    accent: '#d6402b', accentFg: '#ffffff', accent2: '#d6402b', accent2Fg: '#ffffff', danger: '#b42318' }),
  // Stijl: De Stijl – Weiß, schwarze Balken, Rot, Gelb, Blau
  stijl: mkTheme('Stijl', { style: 'stijl', display: 'Grotesk', bg: '#ffffff', fg: '#111111', muted: '#555555', line: '#e2e2e2', panel: '#ffffff', tint: '#ffffff', tint2: '#f1f1f1',
    accent: '#d62f22', accentFg: '#ffffff', accent2: '#d62f22', accent2Fg: '#ffffff', danger: '#b42318' }),
  nord: mkTheme('Nord', { bg: '#2e3440', fg: '#eceff4', muted: 'rgba(216,222,233,.7)', line: '#4c566a', panel: '#3b4252', tint: '#434c5e', tint2: '#4c566a',
    accent: '#a3be8c', accentFg: '#2e3440', accent2: '#88c0d0', accent2Fg: '#2e3440', danger: '#eba3a9' })
};
function applyTheme() {
  if (!THEMES[state.theme]) state.theme = defaultTheme();
  const th = THEMES[state.theme], s = document.documentElement.style;
  document.body.dataset.theme = state.theme;
  document.body.dataset.style = th.style;
  if (th.accent) document.body.dataset.accent = ''; else delete document.body.dataset.accent;
  Object.entries(th.vars).forEach(([k, v]) => s.setProperty(k, v));
  // Papier: wählbare Highlight-Farbe für die kleinen Akzente (Play, Fortschritt, FOKUS, Auswahl, Schalter)
  const hl = th.style === 'papier' && HIGHLIGHTS[state.highlight];
  if (hl) {
    const c = hl[state.theme === 'papierDunkel' ? 'dark' : 'light'];
    s.setProperty('--accent2', c); s.setProperty('--accent2-fg', readableOn(c));
  }
  if (th.style === 'kiosk') { const c = KIOSK_COLORS[kioskColor()]; s.setProperty('--accent2', c); s.setProperty('--accent2-fg', readableOn(c)); }
  const tc = document.querySelector('meta[name=theme-color]');   // Farbe der Browser-Leiste am Handy
  if (tc) tc.content = th.vars['--bg'];
  renderThemes();
  renderHighlights();
  renderWallpapers();
  if (typeof applyLayout === 'function') applyLayout();
  if (typeof FONT_W !== 'undefined' && document.querySelector('#fonts button')) applyFont(state.font);
}
// Wallpaper: Keins oder eines der Muster (reines CSS, Farben kommen vom Theme)
const WALLPAPERS = ['verlauf', 'flecken', 'wellen', 'punkte', 'ringe', 'halbton', 'kreuze'];
if (state.wallpaper === 'formen') state.wallpaper = 'ringe';   // „Formen“ gibt es nicht mehr
function renderWallpapers() {
  const wp = WALLPAPERS.includes(state.wallpaper) ? state.wallpaper : null, box = $('wps');
  if (wp) document.body.dataset.wp = wp; else delete document.body.dataset.wp;
  box.innerHTML = '';
  [null, ...WALLPAPERS].forEach(key => {
    const b = document.createElement('button'); b.type = 'button';
    b.className = 'themeTile wpt' + (wp === key ? ' active' : '');
    b.innerHTML = `<span class="sw">${key ? `<span class="wpp" data-wp="${key}"></span>` : ''}</span>`;
    const nm = document.createElement('span'); nm.className = 'nm'; nm.textContent = tr('wpNames')[key || 'none']; b.appendChild(nm);
    b.onclick = () => { state.wallpaper = key; save(); renderWallpapers(); };
    box.appendChild(b);
  });
}
// Highlight-Farben je für helles und dunkles Papier (dunkel etwas heller, damit sie auf Schwarz sichtbar bleiben)
const HIGHLIGHTS = {
  flieder:   { name: 'Flieder',   light: '#9b7fd4', dark: '#c4b0f0' },
  dunkelrot: { name: 'Dunkelrot', light: '#8f1d2c', dark: '#e0707f' },
  hellgelb:  { name: 'Hellgelb',  light: '#e6c229', dark: '#f5e36b' },
  salbei:    { name: 'Salbei',    light: '#4f7a52', dark: '#9cc49a' },
  blau:      { name: 'Blau',      light: '#2f5fd0', dark: '#86a8f0' }
};
// Kiosk: knallige Akzentfarben, eine ist immer gewählt
const KIOSK_COLORS = { gruen: '#55f23e', orange: '#f05a28', lila: '#8b5cf6', pink: '#ff4fa3', blau: '#2f6bff' };
const kioskColor = () => KIOSK_COLORS[state.kioskColor] ? state.kioskColor : 'gruen';
// Schrift auf der Farbe: dunkel auf hellen, hell auf dunklen Farben
function readableOn(hex) {
  const n = parseInt(hex.slice(1), 16), l = [n >> 16, (n >> 8) & 255, n & 255]
    .map(v => { v /= 255; return v <= .03928 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4; })
    .reduce((s, v, i) => s + v * [.2126, .7152, .0722][i], 0);
  return l > .3 ? '#0a0a0a' : '#fafaf9';
}
function renderHighlights() {
  const th = THEMES[state.theme], box = $('hls');
  const kiosk = th.style === 'kiosk';
  $('hlRow').hidden = th.style !== 'papier' && !kiosk;
  box.innerHTML = '';
  const opts = kiosk ? Object.keys(KIOSK_COLORS).map(k => [k, tr('kioskNames')[k]])
    : [[null, tr('hlNames').none], ...Object.keys(HIGHLIGHTS).map(k => [k, tr('hlNames')[k]])];
  opts.forEach(([key, name]) => {
    const b = document.createElement('button'); b.type = 'button'; b.title = name; b.setAttribute('aria-label', 'Highlight: ' + name);
    b.style.background = kiosk ? KIOSK_COLORS[key] : key ? HIGHLIGHTS[key][state.theme === 'papierDunkel' ? 'dark' : 'light'] : th.vars['--fg'];
    if (kiosk ? kioskColor() === key : (state.highlight || null) === key) { b.classList.add('on'); b.setAttribute('aria-pressed', 'true'); }
    b.onclick = () => { if (kiosk) state.kioskColor = key; else state.highlight = key; save(); applyTheme(); };
    box.appendChild(b);
  });
}
function renderThemes() {
  const box = $('themes'); box.innerHTML = '';
  Object.entries(THEMES).forEach(([id, th]) => {
    const b = document.createElement('button'); b.type = 'button';
    b.className = 'themeTile' + (state.theme === id ? ' active' : '');
    const v = th.vars;   // Mini-Vorschau: Hintergrund, Schrift und die beiden Akzentfarben des Themes
    b.innerHTML = `<span class="sw" style="background:${v['--bg']};color:${v['--fg']}"><b>Aa</b><i style="background:${v['--accent2']}"></i><i style="background:${v['--accent']}"></i></span>`;
    const nm = document.createElement('span'); nm.className = 'nm'; nm.textContent = tr('themeNames')[id] || th.name; b.appendChild(nm);
    b.onclick = () => { state.theme = id; save(); applyTheme(); };
    box.appendChild(b);
  });
}

/* ---------- Schrift ---------- */
function applyFont(name) {
  if (!(name in FONTS)) name = 'Theme';
  const key = name === 'Theme' ? (THEMES[state.theme]?.display || 'Standard') : name, s = document.documentElement.style;
  document.body.style.fontFamily = name === 'Theme' ? FONTS.Standard : FONTS[name];   // Theme: Bedienung schlicht, Aufgabe in der Theme-Schrift
  s.setProperty('--tf', FONTS[key]); s.setProperty('--tw', FONT_W[key] || 600);
  document.querySelectorAll('#fonts button').forEach(el => {
    el.classList.toggle('active', el.dataset.f === name);
    if (el.dataset.f === 'Theme') el.style.fontFamily = FONTS[key];
  });
}
Object.keys(FONTS).forEach(name => {
  const b = document.createElement('button'); b.type = 'button';
  b.textContent = tr('fontNames')[name] || name; b.dataset.f = name; if (FONTS[name]) b.style.fontFamily = FONTS[name];
  b.onclick = () => { state.font = name; save(); applyFont(name); };
  $('fonts').appendChild(b);
});
const touch = matchMedia('(pointer: coarse)').matches;
/* ---------- Rendern ---------- */
let pausing = false, editing = false;
function render() {
  queueMicrotask(updateStep);
  renderBoard();
  renderTimer();
  if (editing) return;                    // Startseite während Bearbeiten nicht überschreiben
  const t = $('task');
  t.classList.toggle('paused', !!state.doneText);
  $('next').hidden = true; $('next').textContent = tr('nextBtn');
  if (state.doneText) {
    // erledigte Aufgabe bleibt ausgegraut stehen – die nächste kommt erst auf Klick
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

/* ---------- Erledigt → 5 Sekunden innehalten ---------- */
const PAUSE_MS = 5000;
let pauseTimer = null;
function stopPause() {
  clearTimeout(pauseTimer); pausing = false;
  $('pause').hidden = true; $('pause').classList.remove('run');
}
function finishTask() {
  if (pausing || !state.now.length) return;
  creditFocus();                                     // vor dem Merken, damit Rückgängig die Zeit behält
  undoable(tr('toastDone', state.now[0]));
  state.doneText = state.now.shift(); logDone(state.doneText); resetTimer(); save();
  pausing = true;
  const bar = $('pause'); bar.hidden = false;
  bar.classList.remove('run'); void bar.offsetWidth; bar.classList.add('run');
  render();
  pauseTimer = setTimeout(() => { stopPause(); render(); }, PAUSE_MS);
}

/* ---------- Rückgängig: vor jeder Lösch-/Erledigt-Aktion Stand merken ---------- */
let undoSnap = null, toastTimer = null;
function undoable(msg) {
  undoSnap = JSON.stringify({ now: state.now, backlog: state.backlog, later: state.later, doneText: state.doneText, history: state.history, colors: state.colors, spent: state.spent });
  $('toastMsg').textContent = msg;
  $('toast').classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(hideToast, 7000);
}
function hideToast() { $('toast').classList.remove('show'); undoSnap = null; }
$('undoBtn').onclick = () => {
  if (!undoSnap) return;
  stopPause();
  Object.assign(state, JSON.parse(undoSnap)); save();
  hideToast(); render();
};
/* ---------- Erledigt-Liste ---------- */
const HISTORY_MAX = 300;
function logDone(text) {
  state.history = state.history.filter(h => h.t !== text);   // gleiche Aufgabe nur einmal, neueste oben
  const ms = state.spent[text] || 0; delete state.spent[text];   // gelaufene Fokuszeit wandert mit in die Liste
  state.history.unshift({ t: text, at: Date.now(), ...(ms && { ms }) });
  state.history.length = Math.min(state.history.length, HISTORY_MAX);
}
// Neue oder zurückgeholte Aufgabe: ist Current leer, wird sie Fokus – sonst Backlog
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
// Fokuszeit lesbar: „25 Min.“, „1 Std. 5 Min.“ – unter einer Minute nichts (läuft der Timer gerade: „< 1 Min.“)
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
      if (h.ms) state.spent[h.t] = h.ms;   // bisherige Fokuszeit zählt weiter
      const toFocus = addTask(h.t);
      $('toastMsg').textContent = toFocus ? tr('isFocus', h.t) : tr('backInBacklog', h.t);
    };
    row.append(t, when, b); list.appendChild(row);
  });
}
$('histBtn').onclick = () => { renderHistory(); open('histOv'); };

/* ---------- Vorschläge beim Hinzufügen: bekannte (erledigte) Aufgaben ---------- */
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
    b.onmousedown = e => e.preventDefault();   // Fokus bleibt im Feld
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
// Shift+Enter = hinzufügen und Feld offen lassen für die nächste
$('addInput').addEventListener('keydown', e => {
  if (e.key !== 'Enter' || !e.shiftKey || e.defaultPrevented) return;
  e.preventDefault();
  const v = $('addInput').value.trim();
  if (v) submitAdd(v, true);
});

function clearDone() { state.doneText = null; save(); render(); }
// Ohne Fokus: nächste Aufgabe aus Demnächst, sonst aus Später holen
function pullSource() { return state.backlog.length ? 'backlog' : state.later.length ? 'later' : null; }
$('next').onclick = () => {
  if (state.doneText) { clearDone(); return; }
  const src = pullSource();
  if (src && !state.now.length) { moveTo(src, 0, 'now', 0); if (state.timerOn && !T().running) startTimer(); }
};

/* ---------- Pomodoro-Timer für die Fokus-Aufgabe ---------- */
const T = () => state.timer;
const phaseMs = () => (T().mode === 'focus' ? state.focusMin : state.breakMin) * 60000;
const remaining = () => T().running ? Math.max(0, T().endsAt - Date.now()) : (T().left ?? phaseMs());
const fmt = ms => { const s = Math.ceil(ms / 1000); return String(Math.floor(s / 60)).padStart(2, '0') + ':' + String(s % 60).padStart(2, '0'); };
let tAlert = '';
function timerVisible() { return state.timerOn && state.now.length && !state.doneText && !pausing; }
// Gelaufene Fokuszeit der Aufgabe gutschreiben (bei Anhalten, Phasenende, Überspringen, Zurücksetzen)
function creditFocus() {
  const t = T();
  if (!t.running || t.mode !== 'focus' || !t.task || !t.runFrom) return;
  const now = Math.min(Date.now(), t.endsAt);
  if (now > t.runFrom) state.spent[t.task] = (state.spent[t.task] || 0) + (now - t.runFrom);
  t.runFrom = now;
}
function focusRunning(text) { const t = T(); return !!(t.running && t.mode === 'focus' && t.task === text && t.runFrom); }
// Offenes Board: Zeit der laufenden Fokus-Aufgabe mitzählen (Text ändert sich nur einmal pro Minute)
function tickBoardDur() {
  const d = document.querySelector('#boardOv.open .rowi[data-live] .dur');
  if (!d) return;
  const v = durText(spentNow(T().task), focusRunning(T().task));
  if (d.textContent !== v) d.textContent = v;
}
// Fokuszeit einer Aufgabe inkl. der gerade laufenden Fokusphase
function spentNow(text) {
  const t = T(); let ms = state.spent[text] || 0;
  if (t.running && t.mode === 'focus' && t.task === text && t.runFrom) ms += Math.max(0, Math.min(Date.now(), t.endsAt) - t.runFrom);
  return ms;
}
function resetTimer() { creditFocus(); Object.assign(state.timer, { mode: 'focus', running: false, endsAt: 0, left: null, task: null, runFrom: 0 }); tAlert = ''; save(); scheduleEnd(); }
function startTimer() {
  unlockAudio(); askNotify();
  Object.assign(state.timer, { endsAt: Date.now() + remaining(), running: true, left: null, task: state.now[0], runFrom: Date.now() });
  tAlert = ''; save(); renderTimer(); scheduleEnd();
}
function holdTimer() { creditFocus(); Object.assign(state.timer, { left: remaining(), running: false }); save(); renderTimer(); scheduleEnd(); }
// Eigener Wecker genau aufs Ende: der Sekundentakt wird in Hintergrund-Tabs gebremst (Chrome bis zu 1 Min.)
let endTimer = null;
function scheduleEnd() {
  clearTimeout(endTimer);
  if (T().running) endTimer = setTimeout(tick, remaining() + 50);
}
function phaseEnd() {
  const wasFocus = T().mode === 'focus';
  creditFocus();
  Object.assign(state.timer, { mode: wasFocus ? 'break' : 'focus', running: false, left: null });
  tAlert = wasFocus ? tr('alertFocusEnd', state.breakMin) : tr('alertBreakEnd');
  save(); beep();
  notify(wasFocus ? tr('notifFocusTitle') : tr('notifBreakTitle'),
    wasFocus ? tr('notifFocusBody', state.now[0] || '', state.breakMin) : tr('notifBreakBody', state.now[0] || ''));
}

/* ---------- Benachrichtigung, wenn der Timer abläuft (Chrome, Firefox, Edge) ---------- */
const canNotify = 'Notification' in window;
// Erlaubnis nur nach einem Klick fragen (Firefox verlangt das) – beim ersten Timer-Start oder über den Schalter
function askNotify() {
  if (!canNotify || !state.notify || Notification.permission !== 'default') return;
  Notification.requestPermission().then(applyNotifySetting).catch(() => {});
}
let lastNote = null;
function notify(title, body) {
  if (!canNotify || !state.notify || Notification.permission !== 'granted') return;
  if (document.visibilityState === 'visible' && document.hasFocus()) return;   // Seite ist im Blick – Ton und Hinweis reichen
  const opts = { body, tag: 'jetzt-timer', renotify: true, requireInteraction: true, icon: 'icons/icon-192.png', badge: 'icons/icon-192.png' };
  // Mit Service Worker (installierte App, Android) über ihn, sonst direkt
  if (swReg?.showNotification) { swReg.showNotification(title, opts).catch(() => {}); return; }
  try {
    lastNote = new Notification(title, opts);
    lastNote.onclick = () => { window.focus(); lastNote.close(); };
  } catch {}
}
// Zurück auf der Seite → offene Hinweise wegräumen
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
// Welcher Knopf ist gerade der nächste Schritt? Genau der wird farbig.
// Längstes Wort der Aufgabe muss in eine Zeile passen – sonst Schrift so weit verkleinern (kein Bruch mitten im Wort)
const fitCtx = document.createElement('canvas').getContext('2d');
function fitTask() {
  const t = $('task'); t.style.removeProperty('--fit');
  if (t.classList.contains('empty')) return;
  const cs = getComputedStyle(t);
  fitCtx.font = `${cs.fontStyle} ${cs.fontWeight} ${cs.fontSize} ${cs.fontFamily}`;
  const longest = Math.max(0, ...(cs.textTransform === 'uppercase' ? t.textContent.toUpperCase() : t.textContent).split(/\s+/).map(w => fitCtx.measureText(w).width));
  const avail = Math.min(innerWidth - 40, 1300);
  if (longest > avail) t.style.setProperty('--fit', (avail / longest).toFixed(3));
}
addEventListener('resize', () => fitTask());
document.fonts?.ready.then(() => fitTask());
function updateStep() {
  fitTask();
  // Danach: was nach der Fokus-Aufgabe kommt (zweite in Jetzt, sonst oberste aus Als Nächstes)
  const after = state.doneText ? state.now[0] : (state.now[1] ?? state.backlog[0]);
  $('upNext').hidden = !after; $('upNextT').textContent = after || '';
  let el = null;
  if (state.doneText) el = $('next').hidden ? null : $('next');                       // gerade erledigt → Nächste Aufgabe
  else if (!state.now.length) el = $('next').hidden ? $('add') : $('next');           // nichts im Fokus → Weiter mit … / Neue Aufgabe
  else if (timerVisible()) el = T().running ? (T().mode === 'focus' ? $('done') : null) : $('tStart');   // Timer starten, dann erledigen
  else el = $('done');
  document.querySelectorAll('.isStep').forEach(x => { if (x !== el) x.classList.remove('isStep'); });
  el?.classList.add('isStep');
}
function renderTimer() {
  queueMicrotask(updateStep);
  // Fokus-Aufgabe gewechselt (erledigt, verschoben, anderer Fokus) → Timer zurück auf Anfang
  if (T().task && T().task !== state.now[0]) resetTimer();
  if (T().running && remaining() === 0) phaseEnd();
  const show = timerVisible();
  $('timerWrap').hidden = !show;
  // Fortschrittslinie unter der Aufgabe: nur in der Fokuszeit, sobald sie begonnen hat
  const started = T().running || (T().left !== null && T().left < phaseMs());
  $('tBar').hidden = !(show && T().mode === 'focus' && started);
  if (!$('tBar').hidden) $('tBar').firstChild.style.transform = `scaleX(${1 - remaining() / phaseMs()})`;
  document.body.classList.toggle('focusing', !!(show && T().running && T().mode === 'focus'));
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
  $('tSkip').hidden = !T().running;          // nur während er läuft: Phase überspringen
  const skip = focus ? tr('skipFocus') : tr('skipBreak');
  $('tSkip').title = skip; $('tSkip').setAttribute('aria-label', skip);
  $('tInfo').hidden = !tAlert;               // nur Hinweise am Phasenende – sonst bleibt es ruhig
  $('tInfo').textContent = tAlert;
}
const ICON_PLAY = '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M8 5.5v13a1 1 0 0 0 1.5.86l10.4-6.5a1 1 0 0 0 0-1.72L9.5 4.64A1 1 0 0 0 8 5.5z"/></svg>';
const ICON_PAUSE = '<svg viewBox="0 0 24 24" fill="currentColor"><rect x="6" y="5" width="4" height="14" rx="1.2"/><rect x="14" y="5" width="4" height="14" rx="1.2"/></svg>';
$('tStart').onclick = () => T().running ? holdTimer() : startTimer();
$('tReset').onclick = () => { resetTimer(); renderTimer(); };
// Überspringen: sofort in die nächste Phase, die gleich weiterläuft (ohne Ton)
$('tSkip').onclick = () => {
  creditFocus();
  Object.assign(state.timer, { mode: T().mode === 'focus' ? 'break' : 'focus', running: false, left: null });
  startTimer();
};

// kurzes Signal am Ende einer Phase (ohne Audiodatei)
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

// Einstellungen
function applyTaskScale() {
  document.body.style.setProperty('--ts', state.taskScale / 100);
  $('taskScale').value = state.taskScale; $('taskScaleOut').textContent = state.taskScale + ' %';
}
$('taskScale').oninput = e => { state.taskScale = +e.target.value; applyTaskScale(); fitTask(); };
$('taskScale').onchange = () => save();
// Größe der Knöpfe und des Timers – wie die Aufgabe per Regler
[['btnScale', '--bs'], ['timerScale', '--tms']].forEach(([k, v]) => {
  state[k] = Math.min(160, Math.max(60, +state[k] || 100));
  const apply = () => { document.body.style.setProperty(v, state[k] / 100); $(k).value = state[k]; $(k + 'Out').textContent = state[k] + ' %'; };
  $(k).oninput = e => { state[k] = +e.target.value; apply(); };
  $(k).onchange = () => save();
  apply();
});
// Raster-Anordnung und Formen: für jedes Theme an- und abschaltbar
function applyLayout() {
  document.body.classList.toggle('grid', !!state.grid);
  document.body.classList.toggle('shapes', !!state.shapes);
  $('gridOn').checked = !!state.grid || state.theme === 'raster';
  $('shapesOn').checked = !!state.shapes;
  $('gridRow').hidden = state.theme === 'raster';   // Raster ist dort schon eingebaut
}
$('gridOn').onchange = e => { state.grid = e.target.checked; save(); applyLayout(); fitTask(); };
$('shapesOn').onchange = e => { state.shapes = e.target.checked; save(); applyLayout(); };
function applyTimerSettings() {
  $('timerOn').checked = state.timerOn;
  $('focusMin').value = state.focusMin; $('breakMin').value = state.breakMin;
  document.querySelectorAll('[data-dep=timer]').forEach(el => el.classList.toggle('off', !state.timerOn));
}
$('timerOn').onchange = e => { state.timerOn = e.target.checked; if (!state.timerOn) resetTimer(); save(); renderTimer(); applyTimerSettings(); };
[['focusMin', 1, 120], ['breakMin', 1, 60]].forEach(([id, min, max]) => {
  $(id).onchange = e => {
    const v = Math.round(+e.target.value);
    state[id] = Number.isFinite(v) ? Math.min(max, Math.max(min, v)) : state[id];
    e.target.value = state[id]; save(); renderTimer();
  };
});

/* ---------- Aktuelle Aufgabe per Klick bearbeiten ---------- */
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
    if (state.timer.task === state.now[0]) state.timer.task = v;   // Umbenennen setzt den Timer nicht zurück
    const c = state.colors[state.now[0]];
    if (c) { delete state.colors[state.now[0]]; state.colors[v] = c; }
    const ms = state.spent[state.now[0]];                           // Fokuszeit wandert mit
    if (ms) { delete state.spent[state.now[0]]; state.spent[v] = ms; }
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
$('task').addEventListener('paste', e => {   // nur reinen Text einfügen
  if (!editing) return;
  e.preventDefault();
  document.execCommand('insertText', false, e.clipboardData.getData('text/plain'));
});

/* ---------- Board: Current (max. 3, oberste = Fokus) · Backlog · Later – nebeneinander ---------- */
const MAX_NOW = 2;
const COLS = ['now', 'backlog', 'later'];
const COL = {
  now:     { name: tr('now'), sub: tr('subNow'), empty: tr('emptyNow') },
  backlog: { name: tr('backlog'), sub: tr('subBacklog'), empty: tr('emptyBacklog') },
  later:   { name: tr('later'), sub: tr('subLater'), empty: tr('emptyLater') }
};
// Farben für Aufgaben (Taste 1–6, 0 = keine)
const TASK_COLORS = {
  red: { name: tr('colorNames').red, c: '#e5484d' }, orange: { name: tr('colorNames').orange, c: '#f76b15' }, yellow: { name: tr('colorNames').yellow, c: '#e8b800' },
  green: { name: tr('colorNames').green, c: '#30a46c' }, blue: { name: tr('colorNames').blue, c: '#3e8ed0' }, purple: { name: tr('colorNames').purple, c: '#8e4ec6' }
};
const COLOR_KEYS = Object.keys(TASK_COLORS);
// Früher waren 3 im Fokus erlaubt – was darüber liegt, rückt an den Anfang von „Als Nächstes“
if (state.now.length > MAX_NOW) { state.backlog.unshift(...state.now.splice(MAX_NOW)); save(); }
const shown = c => c !== 'later' || state.laterOpen;   // Irgendwann ist eingeklappt, bis man es aufklappt
$('foldLater').onclick = () => { state.laterOpen = !state.laterOpen; save(); if (sel?.col === 'later' && !state.laterOpen) sel = null; renderBoard(); };
let sel = null;         // { col, i } – per Tastatur ausgewählte Zeile
let warnTimer = null;

function renderBoard() {
  if (sel && !state[sel.col][sel.i]) sel = state[sel.col].length ? { col: sel.col, i: state[sel.col].length - 1 } : null;
  COLS.forEach(renderCol);
  $('clearAll').hidden = !state.backlog.length;
  $('histCount').textContent = state.history.length || '';
  $('histBtn').style.visibility = state.history.length ? '' : 'hidden';
  if ($('histOv').classList.contains('open')) renderHistory();
  document.querySelector('.rowi.sel')?.scrollIntoView({ block: 'nearest' });
  renderSelKeys();
}
// Unten im Board: die Kürzel, die für die ausgewählte Zeile gelten (nur mit Tastatur/Maus)
function renderSelKeys() {
  const box = $('selKeys');
  if (!sel || touch) { box.textContent = ''; return; }
  dismissBoardTip();   // wer auswählt, hat es verstanden
  const k = (key, what) => `<kbd>${key}</kbd>${what}`;
  box.innerHTML = [
    sel.col === 'now' && k('E', tr('kDone')),
    sel.col === 'now' && sel.i > 0 && k('F', tr('kFocus')),
    k(tr('kArrow'), tr('kMove')), k('1–6', tr('kColor')), k('Enter', tr('kMenu')), k(tr('kDel'), tr('kDelete'))
  ].filter(Boolean).join(' · ');
}
// Einmaliger Tipp beim ersten Öffnen des Boards (nicht auf Touch)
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
  $('info-' + col).dataset.tip = COL[col].sub;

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
    const color = TASK_COLORS[state.colors[text]];
    if (color) { const d = document.createElement('span'); d.className = 'dot'; d.style.background = color.c; d.title = color.name; row.appendChild(d); }
    const span = document.createElement('span'); span.className = 't'; span.textContent = text;
    row.appendChild(span);
    if (col === 'now' && i === 0 && !state.doneText) {
      row.classList.add('focus');
      const tag = document.createElement('span'); tag.className = 'tag'; tag.textContent = tr('focusTag');
      tag.title = tr('focusTagTitle');
      span.append(' ', tag);
    }
    const live = focusRunning(text);        // Fokus-Timer läuft gerade für diese Aufgabe
    const dur = durText(spentNow(text), live);   // bisherige Fokuszeit, klein vor dem ⋯
    if (dur) { const d = document.createElement('span'); d.className = 'dur'; d.textContent = dur; d.title = tr('durSoFar'); row.appendChild(d); }
    if (live) row.dataset.live = '';
    const more = document.createElement('button'); more.type = 'button'; more.className = 'more';
    more.title = tr('actions'); more.setAttribute('aria-label', tr('actionsFor', text)); more.setAttribute('aria-haspopup', 'menu');
    more.innerHTML = '<svg viewBox="0 0 24 24" fill="currentColor"><circle cx="5" cy="12" r="1.8"/><circle cx="12" cy="12" r="1.8"/><circle cx="19" cy="12" r="1.8"/></svg>';
    more.onclick = e => { e.stopPropagation(); openMenu(col, i, more); };
    row.appendChild(more);
    row.addEventListener('contextmenu', e => {   // Rechtsklick öffnet dasselbe Menü (nicht bei langem Drücken auf Touch)
      e.preventDefault();
      if (lastPointer !== 'mouse') return;
      openMenu(col, i, null, e.clientX, e.clientY);
    });
    row.addEventListener('pointerdown', e => dragDown(e, col, i, row));
    list.appendChild(row);
  });
}

/* ---------- Aktionsmenü (⋯ / Rechtsklick / Enter) ---------- */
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
  if (col === 'now') item(tr('mDone'), touch ? '' : 'E', () => completeAt(i));
  if (col === 'now' && !isFocus) item(tr('mSetFocus'), touch ? '' : 'F', () => setFocus(i));
  if (col === 'now') m.appendChild(document.createElement('hr'));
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
  // rechtsbündig unter dem ⋯, aber immer im Bildschirm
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
$('rowMenu').addEventListener('keydown', e => {   // Pfeiltasten im Menü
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
function canAdd(to, from) { return !(to === 'now' && from !== 'now' && state.now.length >= MAX_NOW); }
function moveTo(from, i, to, at) {
  if (!canAdd(to, from)) { warn(tr('full')); return false; }
  const [item] = state[from].splice(i, 1);
  state[to].splice(at ?? state[to].length, 0, item);
  save(); render(); return true;
}
function completeAt(i) {
  if (i === 0 && !state.doneText) { finishTask(); return; }   // Fokus erledigt → Startseite hält inne
  undoable(tr('toastDone', state.now[i]));
  logDone(state.now[i]); state.now.splice(i, 1); save(); render();
}
function setFocus(i) {
  const [t] = state.now.splice(i, 1);
  state.now.unshift(t);
  state.doneText = null;                   // bewusst gewählt → Erledigt-Anzeige weg
  save(); render();
}

/* ---------- Ziehen: Maus sofort, Touch nach kurzem Halten (sonst wird gescrollt) ---------- */
let lastPointer = 'mouse';
let pd = null;   // { col, i, row, x, y, id, active, timer, ghost, dx, dy, to, at }
addEventListener('pointerdown', e => { lastPointer = e.pointerType; }, true);
function dragDown(e, col, i, row) {
  if (e.button !== 0 || e.target.closest('button')) return;
  closeMenu();
  pd = { col, i, row, x: e.clientX, y: e.clientY, id: e.pointerId, active: false, type: e.pointerType, to: null, at: 0 };
  if (e.pointerType !== 'mouse') pd.timer = setTimeout(() => pd && startDrag(pd.x, pd.y), 300);
}
function startDrag(x, y) {
  const r = pd.row.getBoundingClientRect();
  pd.active = true; pd.dx = x - r.left; pd.dy = y - r.top;
  sel = null; document.querySelector('.rowi.sel')?.classList.remove('sel');
  const g = pd.row.cloneNode(true); g.classList.add('dragGhost'); g.classList.remove('sel');
  g.style.width = r.width + 'px'; document.body.appendChild(g); pd.ghost = g;
  pd.row.classList.add('dragging'); document.body.classList.add('dragActive');
  if (navigator.vibrate && pd.type === 'touch' && navigator.userActivation?.hasBeenActive) navigator.vibrate(10);
  dragMove(x, y);
  autoScroll();
}
function dragMove(x, y) {
  pd.cx = x; pd.cy = y;
  pd.ghost.style.left = (x - pd.dx) + 'px'; pd.ghost.style.top = (y - pd.dy) + 'px';
  clearDrop(); pd.to = null; pd.reject = false;
  const colEl = [...document.querySelectorAll('#boardOv .col')].find(c => { const b = c.getBoundingClientRect(); return x >= b.left && x <= b.right && y >= b.top && y <= b.bottom; });
  if (!colEl) return;
  const col = colEl.dataset.col, list = $('list-' + col);
  if (!canAdd(col, pd.col)) { colEl.classList.add('reject'); pd.reject = true; return; }
  colEl.classList.add('over');
  const rows = [...list.querySelectorAll('.rowi:not(.dragging)')];
  let at = rows.findIndex(r => { const b = r.getBoundingClientRect(); return y < b.top + b.height / 2; });
  if (at === -1) at = rows.length;
  const line = document.createElement('div'); line.className = 'dropline';
  if (rows[at]) list.insertBefore(line, rows[at]); else list.appendChild(line);
  // Index im Datenmodell (die gezogene Zeile selbst zählt in ihrer Spalte nicht mit)
  pd.to = col; pd.at = at;
}
function autoScroll() {   // am oberen/unteren Rand der Liste mitscrollen
  if (!pd || !pd.active) return;
  const under = document.elementFromPoint(pd.cx, pd.cy);
  const boxes = [under?.closest('.group'), document.querySelector('#boardOv .board')].filter(el => el && el.scrollHeight > el.clientHeight + 2);
  const box = boxes[0];
  if (box) {
    const b = box.getBoundingClientRect(), edge = 48;
    const v = pd.cy < b.top + edge ? -10 : pd.cy > b.bottom - edge ? 10 : 0;
    if (v) { box.scrollTop += v; dragMove(pd.cx, pd.cy); }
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
  if (!d.active) {   // Mausklick ohne Ziehen: Zeile auswählen – danach geht alles per Taste
    if (drop && d.type === 'mouse') { sel = { col: d.col, i: d.i }; renderBoard(); dismissBoardTip(); }
    return;
  }
  d.ghost.remove(); d.row.classList.remove('dragging'); document.body.classList.remove('dragActive'); clearDrop();
  if (drop && d.to) {
    if (d.to === d.col) {   // innerhalb der Spalte sortieren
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
    else if (dist > 10) { clearTimeout(pd.timer); pd = null; }   // Finger bewegt sich vor dem Halten → Scrollen
    return;
  }
  dragMove(e.clientX, e.clientY);
});
addEventListener('pointerup', e => { if (pd && e.pointerId === pd.id) endDrag(true); });
addEventListener('pointercancel', () => endDrag(false));
// Während des Ziehens auf Touch das Scrollen der Seite unterbinden
addEventListener('touchmove', e => { if (pd && pd.active) e.preventDefault(); }, { passive: false });

$('boardAdd').onclick = () => { close('boardOv'); openAdd(); };
if (touch) {   // auf Touch keine Tastenkürzel – dafür erklären, wie man verschiebt
  $('keysInfo').textContent = 'i';
  $('keysInfo').classList.add('touchHelp');   // Tooltip öffnet weiter nach oben
  $('keysInfo').setAttribute('aria-label', tr('help'));
  $('keysInfo').dataset.tip = tr('touchTip');
}
$('boardOv').addEventListener('mousedown', e => { if (sel && !e.target.closest('.info, #rowMenu, #selKeys')) { sel = null; document.querySelector('.rowi.sel')?.classList.remove('sel'); renderSelKeys(); } });

/* Tastenkürzel im Board: Pfeile wählen aus, ⇧+Pfeil verschiebt, E erledigt, F Fokus, Entf löscht, N neu */
function boardKey(e) {
  const k = e.key, shift = e.shiftKey;
  if (e.ctrlKey || e.metaKey || e.altKey) return false;
  if (k === 'n' || k === 'N' || k === '+') { close('boardOv'); openAdd(); return true; }
  const arrows = ['ArrowUp', 'ArrowDown', 'ArrowLeft', 'ArrowRight'];
  if (!sel) {   // erste Taste wählt die oberste Aufgabe der ersten nicht leeren Spalte
    if (!arrows.includes(k)) return false;
    const c = COLS.find(c => shown(c) && state[c].length);
    if (c) { sel = { col: c, i: 0 }; renderBoard(); }
    return true;
  }
  const { col, i } = sel, list = state[col], ci = COLS.indexOf(col);
  // Spalten stehen auf schmalen Bildschirmen untereinander – dort gilt ← → trotzdem als Spaltenwechsel
  if (k === 'ArrowUp' || k === 'ArrowDown') {
    const up = k === 'ArrowUp', j = i + (up ? -1 : 1);
    if (j >= 0 && j < list.length) {
      if (shift) { [list[i], list[j]] = [list[j], list[i]]; if (col === 'now') state.doneText = null; save(); sel = { col, i: j }; render(); }
      else { sel = { col, i: j }; renderBoard(); }
      return true;
    }
    const to = COLS[ci + (up ? -1 : 1)]; if (!to) return true;
    if (shift) {   // über die Grenze: ans Ende des Abschnitts darüber bzw. an den Anfang des Abschnitts darunter
      if (moveTo(col, i, to, up ? state[to].length : 0)) {
        sel = shown(to) ? { col: to, i: up ? state[to].length - 1 : 0 } : (state[col].length ? { col, i: Math.min(i, state[col].length - 1) } : null);
        renderBoard();
      }
    } else {       // zum nächsten sichtbaren, nicht leeren Abschnitt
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
    } else {   // zur nächsten nicht leeren Spalte in dieser Richtung
      for (let c = ci + step; c >= 0 && c < COLS.length; c += step) {
        if (shown(COLS[c]) && state[COLS[c]].length) { sel = { col: COLS[c], i: Math.min(i, state[COLS[c]].length - 1) }; renderBoard(); break; }
      }
    }
    return true;
  }
  if ((k === 'e' || k === 'E') && col === 'now') { completeAt(i); renderBoard(); return true; }
  if ((k === 'f' || k === 'F') && col === 'now') { setFocus(i); sel = { col, i: 0 }; renderBoard(); return true; }
  if (k === 'Delete' || k === 'Backspace') { deleteAt(col, i); return true; }
  if (/^[0-6]$/.test(k)) { setColor(list[i], k === '0' ? null : COLOR_KEYS[+k - 1]); return true; }
  if (k === 'Enter') { const row = document.querySelector('.rowi.sel'); openMenu(col, i, row?.querySelector('.more')); return true; }
  return false;
}
function openBoard(hint) {
  $('boardHint').textContent = hint || '';
  sel = null;
  renderBoard(); open('boardOv');
  $('boardTip').hidden = touch || state.boardTip || !COLS.some(c => state[c].length);
}

/* ---------- Tageswechsel: Board zum Aufräumen öffnen ---------- */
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
  if (!$(id).classList.contains('open')) lastFocus[id] = document.activeElement;
  $(id).classList.add('open');
  const p = $(id).querySelector('.panel');
  if (p && !p.contains(document.activeElement)) p.focus({ preventScroll: true });
}
function close(id) {
  $(id).classList.remove('open'); setTimeout(() => window.tourCheck?.());
  const back = lastFocus[id]; delete lastFocus[id];
  if (back && document.contains(back) && !back.closest('.overlay:not(.open)')) back.focus({ preventScroll: true });
}
// Tab bleibt im obersten offenen Fenster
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
  ov.addEventListener('click', e => { if (e.target === ov || e.target.hasAttribute('data-close')) close(ov.id); });
});
document.addEventListener('keydown', e => {
  if (editing) return;                     // beim Bearbeiten der Aufgabe keine Kürzel
  if (e.key === 'Escape' && menuFor) { const a = menuFor.anchor; closeMenu(); a?.focus(); return; }
  if (e.key === 'Escape' && pd) { endDrag(false); return; }
  if (e.key === 'Escape') { const top = [...document.querySelectorAll('.overlay.open')].pop(); if (top) close(top.id); return; }
  if (menuFor) return;
  // Startseite: Strg/⌘+Enter = Erledigt (bzw. Nächste Aufgabe), B = Board
  if (!document.querySelector('.overlay.open')) {
    if (e.key === 'Enter' && (e.ctrlKey || e.metaKey)) {
      e.preventDefault();
      if (!$('done').hidden) finishTask(); else if (!$('next').hidden) $('next').click();
      return;
    }
    if ((e.key === 'b' || e.key === 'B') && !e.ctrlKey && !e.metaKey && !e.altKey) { e.preventDefault(); openBoard(); return; }
  }
  if ($('boardOv').classList.contains('open') && !$('addOv').classList.contains('open') && !$('histOv').classList.contains('open') && boardKey(e)) { e.preventDefault(); return; }
  // Einfach lostippen: jede Buchstaben-/Zahlentaste öffnet die Eingabe mit diesem Zeichen
  if (e.key.length === 1 && e.key !== ' ' && !document.querySelector('.overlay.open') && !e.ctrlKey && !e.metaKey && !e.altKey) {
    e.preventDefault(); openAdd(e.key);
  }
});

const ADD_HINT = tr('addHint') + '\n' + (matchMedia('(pointer: coarse)').matches ? tr('addHintTouch') : tr('addHintKeys'));
$('addInfo').dataset.tip = ADD_HINT;
function openAdd(first) {
  const inp = $('addInput');
  inp.value = typeof first === 'string' ? first : '';
  $('addHint').textContent = '';
  suggHi = -1; renderSugg();
  open('addOv');
  inp.focus(); inp.setSelectionRange(inp.value.length, inp.value.length);
}
$('add').onclick = () => openAdd();
// Enter: hinzufügen und schließen – ist „Jetzt“ leer, wird sie Fokus und der Timer läuft los.
// more (Shift+Enter / „+ Weitere“): hinzufügen, Feld bleibt offen für die nächste.
function submitAdd(v, more) {
  // Gleiche Aufgabe nicht doppelt anlegen
  const dup = COLS.find(c => state[c].includes(v));
  if (dup) { $('addHint').textContent = tr('dup', v, COL[dup].name); $('addInput').focus(); return; }
  if (more) {
    const toFocus = addTask(v);
    $('addInput').value = ''; suggHi = -1; renderSugg(); $('addInput').focus();
    $('addHint').textContent = toFocus ? tr('addedFocus', v) : tr('addedBacklog', v);
    return;
  }
  const toFocus = !state.now.length;
  if (!toFocus) undoable(tr('notedBacklog', v));
  addTask(v);
  close('addOv');
  if (toFocus) {
    if (state.doneText) clearDone();
    if (state.timerOn) startTimer();
  }
}
$('addForm').onsubmit = e => {
  e.preventDefault();
  const v = $('addInput').value.trim();
  if (!v) { close('addOv'); return; }      // leeres Enter = fertig
  submitAdd(v, false);
};
$('addMore').onmousedown = e => e.preventDefault();   // Tastatur bleibt offen (Touch)
$('addMore').onclick = () => {
  const v = $('addInput').value.trim();
  if (v) submitAdd(v, true); else $('addInput').focus();
};
$('boardBtn').onclick = () => openBoard();
$('settingsBtn').onclick = () => open('setOv');
$('upNext').onclick = () => openBoard();
$('helpBtn').onclick = () => { $('helpBody').innerHTML = tr('helpHtml'); open('helpOv'); };
$('helpOpen').onclick = () => { $('helpBody').innerHTML = tr('helpHtml'); open('helpOv'); };
$('done').onclick = finishTask;   // danach rückt die nächste in Current in den Fokus
$('clearAll').onclick = () => {
  if (!state.backlog.length) return;
  undoable(tr('cleared', state.backlog.length));
  state.backlog = []; save(); render();
};

/* ---------- Tour beim allerersten Start: drei Hinweise, jederzeit beendbar, kommt danach nie wieder ---------- */
const TOUR = [['add', 'tour1'], ['boardBtn', 'tour2'], ['timer', 'tour3']];
const tourBox = document.createElement('div'); tourBox.id = 'tour'; tourBox.hidden = true; tourBox.setAttribute('role', 'dialog');
document.body.appendChild(tourBox);
function tourVisible(el) { return el && !el.hidden && el.offsetParent !== null && el.getBoundingClientRect().width > 0; }
function endTour() {
  state.tour = TOUR.length; save();
  tourBox.hidden = true; document.querySelectorAll('.tourOn').forEach(el => el.classList.remove('tourOn'));
}
function showTour() {
  document.querySelectorAll('.tourOn').forEach(el => el.classList.remove('tourOn'));
  if (state.tour >= TOUR.length) { endTour(); return; }
  const [id, key] = TOUR[state.tour], el = $(id), last = state.tour === TOUR.length - 1;
  if (!tourVisible(el) || document.querySelector('.overlay.open')) { tourBox.hidden = true; return; }   // z. B. Timer erst mit der ersten Aufgabe
  el.classList.add('tourOn');
  tourBox.innerHTML = '';
  const p = document.createElement('div'); p.textContent = tr(key); tourBox.appendChild(p);
  const foot = document.createElement('div'); foot.className = 'tf';
  const n = document.createElement('span'); n.className = 'tn'; n.textContent = `${state.tour + 1}/${TOUR.length}`;
  const x = document.createElement('button'); x.type = 'button'; x.className = 'tx'; x.textContent = tr('tourSkip'); x.onclick = endTour;
  const go = document.createElement('button'); go.type = 'button'; go.textContent = last ? tr('tourDone') : tr('tourNext');
  go.onclick = () => { state.tour++; save(); showTour(); };
  foot.append(n, x, go); tourBox.appendChild(foot);
  tourBox.hidden = false; placeTour();
}
function placeTour() {
  if (tourBox.hidden || state.tour >= TOUR.length) return;
  const el = $(TOUR[state.tour][0]); if (!tourVisible(el)) { showTour(); return; }
  const r = el.getBoundingClientRect(), b = tourBox.getBoundingClientRect(), gap = 14;
  const below = r.bottom + gap + b.height < innerHeight - 8;
  const left = Math.min(innerWidth - b.width - 12, Math.max(12, r.left + r.width / 2 - b.width / 2));
  tourBox.style.left = left + 'px';
  tourBox.style.top = (below ? r.bottom + gap : r.top - gap - b.height) + 'px';
  tourBox.style.setProperty('--ax', Math.min(b.width - 16, Math.max(16, r.left + r.width / 2 - left)) + 'px');
  tourBox.classList.toggle('below', below); tourBox.classList.toggle('above', !below);
}
addEventListener('resize', placeTour);
window.tourCheck = () => { if (state.tour < TOUR.length && tourBox.hidden) showTour(); };
if (state.tour < TOUR.length) setTimeout(showTour, 600);

/* ---------- App-Gefühl: Speicher dauerhaft, offline; Zoomen mit zwei Fingern bleibt erlaubt ---------- */
navigator.storage?.persist?.().catch(() => {});        // Browser soll die Daten nicht von selbst löschen
// Doppeltipp neben Bedienelementen schlucken (sonst zoomt/markiert iOS)
let lastTap = 0;
document.addEventListener('touchend', e => {
  const t = Date.now(), ctl = e.target.closest('button, input, textarea, select, a, label, [contenteditable=true], .rowi');
  if (!ctl && t - lastTap < 320) e.preventDefault();
  lastTap = t;
}, { passive: false });
// iOS erkennen (iPadOS meldet sich als Mac mit Touch)
if (/iPhone|iPad|iPod/.test(navigator.userAgent) || (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1)) document.documentElement.classList.add('ios');

/* ---------- App teilen: WhatsApp direkt, sonst das Teilen-Menü des Systems ---------- */
const APP_URL = 'https://moritz249.github.io/startpage/';
const shareData = () => ({ title: 'Mono', text: tr('shareText'), url: APP_URL });
// Symbol wie auf dem Gerät gewohnt: Apple Kästchen mit Pfeil, sonst die drei verbundenen Punkte
const apple = /iPhone|iPad|iPod|Macintosh/.test(navigator.userAgent);
$('shareIco').innerHTML = apple
  ? '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3v12M8 7l4-4 4 4M6 11H5v10h14V11h-1"/></svg>'
  : '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="18" cy="5" r="2.5"/><circle cx="6" cy="12" r="2.5"/><circle cx="18" cy="19" r="2.5"/><path d="M8.2 10.8l7.6-4.4M8.2 13.2l7.6 4.4"/></svg>';
// Ersatz-Menü: Link kopieren, WhatsApp, Telegram, E-Mail
const msg = () => tr('shareText') + ' ' + APP_URL;
$('shareWa').href = 'https://wa.me/?text=' + encodeURIComponent(msg());
$('shareTg').href = 'https://t.me/share/url?url=' + encodeURIComponent(APP_URL) + '&text=' + encodeURIComponent(tr('shareText'));
$('shareMail').href = 'mailto:?subject=' + encodeURIComponent('Mono') + '&body=' + encodeURIComponent(msg());
function shareMenu(show) { $('shareMenu').hidden = !show; $('shareBtn').setAttribute('aria-expanded', show); }
$('shareBtn').onclick = () => {
  const d = shareData();
  if (navigator.share && (!navigator.canShare || navigator.canShare(d))) {
    navigator.share(d).catch(e => { if (e.name !== 'AbortError') shareMenu(true); });   // abgebrochen = nichts tun
  } else shareMenu($('shareMenu').hidden);
};
$('shareCopy').onclick = async () => {
  try { await navigator.clipboard.writeText(APP_URL); }
  catch { const t = document.createElement('textarea'); t.value = APP_URL; document.body.appendChild(t); t.select(); document.execCommand('copy'); t.remove(); }
  $('shareCopy').textContent = tr('copied');
  setTimeout(() => { $('shareCopy').textContent = tr('copyLink'); }, 2000);
};

/* ---------- QR-Code (Byte-Modus, Fehlerkorrektur M, Version 1–10) – klein und ohne Bibliothek ---------- */
function qrMatrix(text) {
  const data = [...new TextEncoder().encode(text)];
  const ECC = [0, 10, 16, 26, 18, 24, 16, 18, 22, 22, 26], BLOCKS = [0, 1, 1, 1, 2, 2, 4, 4, 4, 5, 5];
  const rawModules = v => { let r = (16 * v + 128) * v + 64; if (v >= 2) { const n = Math.floor(v / 7) + 2; r -= (25 * n - 10) * n - 55; if (v >= 7) r -= 36; } return r; };
  let ver = 1;
  for (; ver <= 10; ver++) if (4 + (ver < 10 ? 8 : 16) + data.length * 8 <= (Math.floor(rawModules(ver) / 8) - ECC[ver] * BLOCKS[ver]) * 8) break;
  if (ver > 10) throw new Error('QR: zu lang');
  const cap = Math.floor(rawModules(ver) / 8) - ECC[ver] * BLOCKS[ver];
  // Bits: Modus 0100, Länge, Daten, Abschluss, Füllbytes
  const bits = [], put = (v, n) => { for (let i = n - 1; i >= 0; i--) bits.push((v >>> i) & 1); };
  put(4, 4); put(data.length, ver < 10 ? 8 : 16); data.forEach(b => put(b, 8));
  put(0, Math.min(4, cap * 8 - bits.length)); put(0, (8 - bits.length % 8) % 8);
  for (let p = 0xEC; bits.length < cap * 8; p ^= 0xEC ^ 0x11) put(p, 8);
  const cw = []; for (let i = 0; i < bits.length; i += 8) cw.push(parseInt(bits.slice(i, i + 8).join(''), 2));
  // Reed-Solomon über GF(256)
  const mul = (x, y) => { let z = 0; for (let i = 7; i >= 0; i--) { z = (z << 1) ^ ((z >>> 7) * 0x11D); z ^= ((y >>> i) & 1) * x; } return z; };
  const deg = ECC[ver], div = new Array(deg).fill(0); div[deg - 1] = 1;
  for (let i = 0, root = 1; i < deg; i++, root = mul(root, 2)) for (let j = 0; j < deg; j++) { div[j] = mul(div[j], root); if (j + 1 < deg) div[j] ^= div[j + 1]; }
  const rem = d => { const r = new Array(deg).fill(0); d.forEach(b => { const f = b ^ r.shift(); r.push(0); div.forEach((c, i) => { r[i] ^= mul(c, f); }); }); return r; };
  const nb = BLOCKS[ver], raw = Math.floor(rawModules(ver) / 8), nShort = nb - raw % nb, shortLen = Math.floor(raw / nb);
  const blocks = [];
  for (let i = 0, k = 0; i < nb; i++) { const d = cw.slice(k, k + shortLen - deg + (i < nShort ? 0 : 1)); k += d.length; const e = rem(d); if (i < nShort) d.push(0); blocks.push(d.concat(e)); }
  const all = [];
  for (let i = 0; i < blocks[0].length; i++) blocks.forEach((b, j) => { if (i !== shortLen - deg || j >= nShort) all.push(b[i]); });
  // Matrix mit festen Mustern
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
    const d = mask;   // Fehlerkorrektur M = 00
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
  // Daten im Zickzack eintragen
  let k = 0;
  for (let right = size - 1; right >= 1; right -= 2) {
    if (right === 6) right = 5;
    for (let v = 0; v < size; v++) for (let j = 0; j < 2; j++) {
      const x = right - j, y = ((right + 1) & 2) === 0 ? size - 1 - v : v;
      if (!F[y][x] && k < all.length * 8) { M[y][x] = ((all[k >>> 3] >>> (7 - (k & 7))) & 1) === 1; k++; }
    }
  }
  // Maske mit der kleinsten Strafpunktzahl wählen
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

/* ---------- Sync zwischen Geräten: Sync-Code + QR, Ende-zu-Ende verschlüsselt ----------
   Der Code (128 Bit) bleibt auf dem Gerät. Der Server bekommt nur SHA-256('mono-id:'+Code) als ID und mit AES-GCM
   verschlüsselte Daten (Schlüssel = SHA-256('mono-key:'+Code)). Synchronisiert werden nur die Aufgaben, nicht die Einstellungen.
   Server: siehe sync-worker/ im Projekt. Ist SYNC_URL leer, ist der ganze Bereich ausgeblendet. */
const SYNC_URL = SYNC_DEV_URL() || '';   // nach dem Einrichten des Workers hier die Adresse eintragen
function SYNC_DEV_URL() { try { return localStorage.getItem('startpage-sync-url'); } catch { return null; } }   // zum Testen ohne Code-Änderung
const SKEY = 'startpage-sync';
const B32 = '0123456789abcdefghjkmnpqrstvwxyz';
let sync = (() => { try { return JSON.parse(localStorage.getItem(SKEY)); } catch { return null; } })();
let syncBusy = false, syncAgain = false, syncTimer = null, syncErr = false, applyingRemote = false;
const saveSync = () => { try { sync ? localStorage.setItem(SKEY, JSON.stringify(sync)) : localStorage.removeItem(SKEY); } catch {} };
const syncPayload = () => JSON.stringify({ now: state.now, backlog: state.backlog, later: state.later, doneText: state.doneText, history: state.history, colors: state.colors, spent: state.spent });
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
// Fremder Stand gewinnt; eigene Aufgaben, die dort weder offen noch erledigt sind, kommen in ihren Abschnitt dazu (Jetzt nur, wenn Platz ist)
function mergeSync(remote, local) {
  const r = JSON.parse(JSON.stringify(remote));
  const open = new Set([...r.now, ...r.backlog, ...r.later]), done = new Set(r.history.map(h => h.t));
  ['now', 'backlog', 'later'].forEach(col => local[col].forEach(t => {
    if (open.has(t) || done.has(t)) return;
    (col === 'now' && r.now.length >= 2 ? r.backlog : r[col]).push(t); open.add(t);
    if (local.colors[t]) r.colors[t] = local.colors[t];
    if (local.spent[t]) r.spent[t] = local.spent[t];
  }));
  const seen = new Set(r.history.map(h => h.t + '|' + h.at));
  local.history.forEach(h => { if (!seen.has(h.t + '|' + h.at)) r.history.push(h); });
  r.history.sort((a, b) => b.at - a.at); r.history = r.history.slice(0, 300);
  return r;
}
function applySync(data) {
  applyingRemote = true;
  Object.assign(state, data);
  while (state.now.length > 2) state.backlog.unshift(state.now.pop());
  save(); render();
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
        const next = mine !== sync.last ? mergeSync(theirs, JSON.parse(mine)) : theirs;
        sync.rev = remote.rev; sync.last = JSON.stringify(theirs);
        if (JSON.stringify(next) !== mine) applySync(next);
      }
      const cur = syncPayload();
      if (cur === sync.last) break;
      const res = await fetch(url, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ base: sync.rev, data: await encryptStr(key, cur) }) });
      if (res.status === 409) { remote = await res.json(); continue; }   // anderes Gerät war schneller → zusammenführen, nochmal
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
  sync = { code, rev: 0, last: null, at: 0 }; saveSync(); renderSync(); syncNow();
}
function renderSync() {
  if (!SYNC_URL) return;
  $('syncSec').hidden = false;
  $('syncOff').hidden = !!sync; $('syncOn').hidden = !sync;
  if (!sync) return;
  if ($('syncQr').dataset.code !== sync.code) { $('syncQr').innerHTML = qrSvg(syncLink(sync.code)); $('syncQr').dataset.code = sync.code; }
  $('syncCode').textContent = fmtCode(sync.code);
  const min = sync.at ? Math.floor((Date.now() - sync.at) / 60000) : -1;
  $('syncState').textContent = syncErr ? tr('syncOffline') : !sync.at ? tr('syncConnecting') : min < 1 ? tr('syncOkNow') : tr('syncOkAgo', min);
  $('syncState').classList.toggle('bad', syncErr);
}
if (SYNC_URL) {
  // Link aus dem QR-Code: #sync=<Code> übernehmen und sofort aus der Adresszeile entfernen
  const fromHash = () => {
    const m = location.hash.match(/^#sync=([0-9a-z]+)/i);
    if (!m) return;
    history.replaceState(null, '', location.pathname + location.search);
    const code = normCode(m[1]);
    if (code.length === 26 && code !== sync?.code) startSync(code);
  };
  addEventListener('hashchange', fromHash);
  $('syncStart').onclick = () => startSync(newSyncCode());
  $('syncJoin').onsubmit = e => {
    e.preventDefault();
    const code = normCode($('syncInput').value);
    if (code.length !== 26) { $('syncInput').setAttribute('aria-invalid', 'true'); $('syncInput').focus(); return; }
    $('syncInput').value = ''; $('syncInput').removeAttribute('aria-invalid'); startSync(code);
  };
  $('syncInput').oninput = () => $('syncInput').removeAttribute('aria-invalid');
  $('syncCopy').onclick = async () => {
    try { await navigator.clipboard.writeText(syncLink(sync.code)); } catch {}
    $('syncCopy').textContent = tr('copied'); setTimeout(() => { $('syncCopy').textContent = tr('copyLink'); }, 2000);
  };
  $('syncNew').onclick = async () => {   // alter Code wird ungültig: Daten dort löschen, neuen Code anlegen
    const old = sync.code;
    startSync(newSyncCode());
    try { const { id } = await syncKeys(old); fetch(SYNC_URL.replace(/\/$/, '') + '/v1/' + id, { method: 'DELETE' }); } catch {}
  };
  $('syncStop').onclick = () => { sync = null; saveSync(); renderSync(); };
  renderSync();
  if (location.hash.startsWith('#sync=')) fromHash(); else syncNow();
  document.addEventListener('visibilitychange', () => { if (document.visibilityState === 'visible') syncNow(); });
  addEventListener('online', () => syncNow());
  setInterval(() => { if (document.visibilityState === 'visible') syncNow(); else renderSync(); }, 60000);
}
window.syncSoon = syncSoon;

/* ---------- Updates (Service Worker, wie bei smkfree) ---------- */
// Bei jeder Änderung VERSION in sw.js hochzählen.
let swReg = null, wantReload = false, shownAt = Date.now();
function swVersion() {
  const c = navigator.serviceWorker?.controller;
  if (!c) { $('appVer').textContent = tr('local'); return; }
  const ch = new MessageChannel();
  ch.port1.onmessage = e => { $('appVer').textContent = String(e.data); };
  c.postMessage('version', [ch.port2]);
}
if ('serviceWorker' in navigator && location.protocol === 'https:') {
  const firstInstall = !navigator.serviceWorker.controller;
  navigator.serviceWorker.register('sw.js').then(r => { swReg = r; }).catch(() => {});
  navigator.serviceWorker.addEventListener('controllerchange', () => {
    if (firstInstall && !wantReload) { swVersion(); return; }
    const calm = !document.querySelector('.overlay.open') && !editing;
    const fresh = document.hidden || Date.now() - shownAt < 10000;
    if (wantReload || (calm && fresh)) location.reload();
    else $('upd').hidden = false;
  });
  document.addEventListener('visibilitychange', () => {
    if (document.visibilityState === 'visible') { shownAt = Date.now(); swReg?.update().catch(() => {}); }
  });
  setInterval(() => swReg?.update().catch(() => {}), 3600000);
}
$('updReload').onclick = () => location.reload();
$('updBtn').onclick = async () => {
  if (!swReg) { $('updMsg').textContent = tr('onlineOnly'); return; }
  $('updMsg').textContent = tr('searching');
  try { await swReg.update(); } catch { $('updMsg').textContent = tr('noConn'); return; }
  if (swReg.installing || swReg.waiting) { wantReload = true; $('updMsg').textContent = tr('loadingNew'); }
  else $('updMsg').textContent = tr('latest');
};
$('settingsBtn').addEventListener('click', () => { $('updMsg').textContent = ''; swVersion(); applyNotifySetting(); });

/* ---------- Start ---------- */
applyTheme();
applyLayout();
applyFont(state.font);
applyTimerSettings();
applyTaskScale();
applyNotifySetting();
save();
render();
tick();
scheduleEnd();
setInterval(tick, 1000);
</script>
</body>
</html>
```
