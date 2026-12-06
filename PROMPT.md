# Prompt zum Weitermachen

Ich habe eine kleine Aufgaben-App „Mono“ als einzelne HTML-Datei (HTML/CSS/JS, kein Framework, kein Server, Daten in localStorage), veröffentlicht als GitHub Page aus deploy/. Der komplette Code von deploy/index.html steht unten in dieser Datei.

Was sie aktuell kann:

**Startseite**
- Bereich "Jetzt": zeigt NUR die Fokus-Aufgabe (oberste in Current), groß und mittig. Darunter eine Knopfgruppe: "✓ Erledigt" · "+ Neue Aufgabe" (Hauptaktion, gefüllt in Akzentfarbe) · "Board" mit Spalten-Symbol (Erledigt und Board als leicht getönte, gefüllte Fläche – color-mix aus --fg –, damit sie in jedem Theme klar als Knopf erkennbar sind; Symbole per CSS ::before, Kiosk ersetzt sie durch Emojis). Das Zahnrad (Einstellungen) steht immer fest oben rechts.
- Klick auf den Aufgabentext = direkt bearbeiten (Enter/Klick daneben speichert, Esc verwirft)
- "✓ Erledigt" darunter: 5 Sekunden "Innehalten" (Aufgabe ausgegraut + durchgestrichen, schmaler Balken), danach bleibt sie mit "Aufgabe erledigt" stehen – es kommt NICHT automatisch die nächste. Erst "Nächste Aufgabe →" oder ein Fokus im Board holt die nächste
- Pomodoro-Timer als eigene, ruhige Kapsel über der Aufgabe (über "Jetzt"): "FOKUS 25:00 ▶ ↺". Play/Pause, Überspringen (⏭, nur während er läuft: springt sofort in die nächste Phase, die gleich weiterläuft) und Zurücksetzen als runde Symbolknöpfe (mit Tooltip). Nach der Fokuszeit kurzes Signal + Hinweis, Pause wird selbst gestartet, danach wieder Fokus. Restzeit steht im Browser-Tab. Wechselt oder erledigt man die Fokus-Aufgabe, startet der Timer von vorn (Umbenennen nicht). Läuft über Neuladen weiter. In den Einstellungen abschaltbar, Dauer einstellbar (Standard 25/5 Min.)
- Fortschrittslinie: Sobald die Fokuszeit begonnen hat, füllt sich eine dünne Linie (160 px, wie der Innehalten-Balken) direkt unter der Aufgabe. Nur in der Fokusphase, nicht in der Pause
- Tastenkürzel auf der Startseite: Strg/⌘+Enter = Erledigt (in „Aufgabe erledigt“: Nächste Aufgabe), B = Board öffnen (B öffnet daher nicht mehr die Eingabe; alle anderen Tasten weiterhin schon). Steht auch im Tooltip der Knöpfe
- Keine eigene untere Leiste – alles außer dem Zahnrad steckt in der Knopfgruppe
- Neue Aufgabe: "+" oder auf der Seite einfach lostippen (erste Taste landet im Feld). Enter (oder „Hinzufügen“) fügt hinzu und schließt: ist „Jetzt“ leer, wird die Aufgabe Fokus und der Timer startet (wenn eingeschaltet), sonst landet sie in „Demnächst“ (Hinweis unten mit Rückgängig). Shift+Enter oder „+ Weitere“ fügt hinzu und lässt das Feld offen für die nächste. Esc, leeres Enter oder × schließt. Steht die Aufgabe schon in einer Spalte, wird sie nicht doppelt angelegt (Hinweis im Fenster). Vorschläge aus der Erledigt-Liste verhalten sich genauso. Ziel: Aufgaben schnell aus dem Kopf bekommen

**Board** (Kanban, öffnet per "Board")
- Board als eine Liste von oben nach unten (Fenster max. 600 px breit, Höhe nach Inhalt): Jetzt (max. 2, oberste = FOKUS; ältere Daten mit 3 rücken einmalig nach Als Nächstes), Als Nächstes (Backlog), Irgendwann (Unwichtiges und was warten kann, standardmäßig eingeklappt, Pfeil-Knopf #foldLater, state.laterOpen). Englisch: Now, Next, Someday. Datenschlüssel now/backlog/later bleiben (bis Dez. 2026: drei Spalten nebeneinander, Jetzt max. 3, Demnächst, Später). Kopf je Abschnitt: Symbol, Name, i-Symbol, kleine Zahl („2 / 2“ bzw. Anzahl). Tastatur: ↑ ↓ läuft über alle sichtbaren Abschnitte, ⇧ + ↑ ↓ sortiert und schiebt an der Grenze in den Abschnitt darüber/darunter; ziehen geht auch auf das eingeklappte Irgendwann. Unsichtbare Tooltips im Board sind display:none, sonst würde die Liste scrollbar
- Pro Zeile nur Text, ggf. Farbpunkt und FOKUS-Plakette sowie ein ⋯-Knopf (auch Rechtsklick / Enter): Menü mit Erledigt, Als Fokus setzen, Nach … verschieben, Farbe (6 Farben + keine), Löschen
- Verschieben vor allem per Ziehen: Maus sofort, Touch nach kurzem Halten (sonst scrollt man), Ghost-Zeile + Einfügelinie, Auto-Scroll am Rand; volle Current-Spalte → roter Hinweis. Tastenkürzel: Pfeile wählen aus, ⇧+Pfeil verschiebt (Spalte wechseln / sortieren), E erledigt, F als Fokus, 1–6 Farbe, 0 keine Farbe, Enter Menü, Entf löscht (mit Rückgängig), N neue Aufgabe. Hilfe über ⌨ unten links (auf Touch: i mit Hinweis zum Gedrückthalten)
- Auswählen per Maus: Klick auf eine Zeile (ohne Ziehen) wählt sie aus, danach gehen alle Kürzel; Klick daneben wählt ab. Solange eine Zeile ausgewählt ist, steht unten mittig in der Fußzeile, welche Kürzel für sie gelten (E/F nur in „Jetzt“). Nur mit Maus/Tastatur, nicht auf Touch
- Einmaliger Tipp (state.boardTip): Beim ersten Öffnen des Boards (nicht Touch, nicht bei leerem Board) Sprechblase über ⌨ „Tipp: Aufgabe anklicken – dann geht alles per Taste. Alle Kürzel stehen unter ⌨.“ mit „Verstanden“. Verschwindet für immer nach „Verstanden“ oder der ersten Auswahl
- Kopf: oben rechts runder + (neue Aufgabe) und kleines × (schließen)

**Bedienung allgemein**
- App-Name: „Mono“ (bis Dez. 2026 „Jetzt“; der Board-Abschnitt heißt weiter „Jetzt“). Installierbar (manifest.webmanifest, icons/, sw.js mit Offline-Cache). **Bei jeder Änderung VERSION in deploy/sw.js hochzählen** – daran erkennen installierte Apps das Update (Prüfung beim Zurückkehren in die App und stündlich; lädt von selbst neu, wenn gerade nichts offen ist, sonst Hinweis „Neue Version verfügbar · Aktualisieren“). Speicher als dauerhaft angefordert. App-Gefühl: kein Doppeltipp-Zoom (touch-action: manipulation, Felder ≥ 16px), Zoomen mit zwei Fingern bleibt erlaubt (Barrierefreiheit), kein Gummiband-Scrollen der Seite, kein Markieren außer in Eingaben. Bedienung per Tastatur: Fenster sind role=dialog mit aria-modal, beim Öffnen kommt der Fokus ins Fenster, Tab bleibt darin, beim Schließen zurück zum auslösenden Knopf; die Aufgabe ist per Tab erreichbar, Enter oder F2 bearbeitet. Leerer Zustand: ist „Jetzt“ leer, holt der Knopf „Weiter mit „…“ →“ (#next, sonst „Nächste Aufgabe“) die oberste aus Als Nächstes, sonst aus Irgendwann, in den Fokus und startet den Timer; Strg+Enter löst ihn ebenfalls aus. Tour beim allerersten Start (state.tour: 0–2 = aktueller Schritt, 3 = fertig; bestehende Nutzer starten mit 3): Sprechblase #tour mit Umrandung am Ziel, nacheinander Neue Aufgabe → Board → Timer, je „Weiter“ bzw. „Los geht’s“ und „Überspringen“; der Timer-Schritt wartet, bis die erste Aufgabe da ist (window.tourCheck nach render/close), unter offenen Fenstern verborgen
- Feste Anordnung: Timer, Aufgabe und Knopfgruppe als Spalte in der Mitte, Zahnrad fest oben rechts (keine Uhr, keine Positions-Einstellungen; nur die Größe der Aufgabe ist per Regler einstellbar). Standard-Theme für neue Nutzer: Papier (hell oder dunkel je nach Systemeinstellung)
- Erledigt-Liste (state.history, max. 300, neueste oben): Knopf „✓ Erledigt n“ links im Board-Kopf, ↺ holt eine Aufgabe zurück (Fokus wenn Current leer, sonst Backlog). Beim Hinzufügen werden bekannte erledigte Aufgaben vorgeschlagen (↑↓ + Enter oder antippen)
- Fokuszeit pro Aufgabe: Gezählt wird nur, wie lange der Fokus-Timer für die Aufgabe wirklich gelaufen ist (keine Pausen; Gutschrift beim Anhalten, Phasenende, Überspringen, Zurücksetzen, Erledigen; abgelaufene Phase zählt höchstens bis zu ihrem Ende). Offene Aufgaben: state.spent { Aufgabentext: ms }, wandert beim Umbenennen mit. Beim Erledigen geht die Zeit als ms in den Verlaufseintrag, ↺ holt sie wieder zurück. Sichtbar in der Erledigt-Liste neben dem Datum („25 Min. · heute“, „1 Std. 5 Min.“) und im Board klein und grau vor dem ⋯ jeder Zeile (bei der Fokus-Aufgabe inkl. der gerade laufenden Fokusphase; läuft ihr Timer, zählt die Zeit im offenen Board mit – der Text ändert sich einmal pro Minute – und zeigt ab dem Start „< 1 Min.“). Sonst unter 1 Min. nichts; Minuten werden abgerundet. Nicht auf der Startseite, keine Summen, keine Statistik-Ansicht
- Erklärtexte stehen immer hinter einem kleinen i (Hover/Antippen), nie als Fließtext
- Aufgaben-Farben: state.colors { Aufgabentext: Farbschlüssel }, Farbpunkt im Board und vor „Jetzt“
- Alle Fenster schließen über ein kleines × oben rechts (oder Esc / Klick daneben), keine "Fertig"-Knöpfe
- Rückgängig: Nach Löschen, Erledigen und Backlog-Leeren erscheint 7 Sekunden ein Hinweis mit "Rückgängig" (stellt auch Farben und Fokuszeit wieder her). Keine Bestätigungs-Dialoge
- Tageswechsel: Beim ersten Öffnen an einem neuen Tag mit nicht leerem Backlog öffnet sich das Board mit "Neuer Tag…" (nichts wird automatisch gelöscht)

**Einstellungen**
- Themes (statt einzelner Hintergrundfarben): Papier und Papier dunkel (Standard – angelehnt an den schlichten Look von trychroma.com: Off-White bzw. fast Schwarz, Haarlinien, kleine Ecken mit 6 px, Hauptknopf schwarz bzw. weiß, Nebenknöpfe mit feinem Rand, Aufgabe in normaler Schriftstärke, Timer-Zeit in Monospace; ohne Logo/Marke; Stil-Regeln über body[data-style=papier], Unterschiede über --surface, --seg, --lineh, --scrim. Dazu ein dezenter Retro-Look: feine Körnung im Hintergrund (SVG-Rauschen, --grain), Fenster mit dünner Kontur, Querstreifen in der Titelleiste und hartem versetztem Schatten (--hard, --outline), auf dem Handy Schatten nach oben. Highlight-Farbe (state.highlight, nur bei Papier): Keine, Flieder, Dunkelrot, Hellgelb, Salbei, Blau – je ein heller und dunkler Farbton, färbt --accent2: Timer-Knopf, Fortschrittslinie, FOKUS-Plakette, Auswahl, Schalter, Regler; Erklärung hinter dem i), Kiosk (hellgrau #f1f1f1 wie ein alter Desktop, angelehnt an den Stil von hallointer.net ohne Name/Inhalte: graue Knöpfe mit Emoji – ✅ Erledigt, ➕ Neue Aufgabe, 🗂️ Board – per CSS ::before, Ecken 6 px, Knopf-Schrift Arial; eine knallige Akzentfarbe state.kioskColor: Neongrün (Standard), Orange, Lila, Pink, Blau – gleiche Zeile wie die Highlight-Farbe; der Haken vor „Erledigt“ kommt bei allen Themes aus CSS), Atelier (Stil angelehnt an vooo.space, ohne Name/Inhalte: Ultramarin #0a1eaa mit feinem weißem Raster, weiße Sprechblasen-Fenster mit 28 px Rundung, Mintgrün #5ff48f für Neue Aufgabe, Play und FOKUS), Glut (Stil angelehnt an hemstacks.antikythera.org: Verlauf Orange-Rot → fast Schwarz, weiße Schrift, schwarze Fenster mit weißem Akzent, Beschriftung und Knöpfe in Mono-Großbuchstaben, umrandete Pillen-Knöpfe), Taktik (Stil angelehnt an das ACRNM-Laptop-Design, ohne Marken/Logos: tiefschwarz, Khaki #c8bf8a und Oliv #8a8650, Mono-Großbuchstaben, Ecken 2 px, Sucher-Ecken am Bildschirmrand per body::after und an Fenstern), anksbanks (Mint, Lavendel, Limette im Tastenkappen-Look), Standard (dunkles Schiefer), Dracula und Alucard (Farben nach draculatheme.com/spec), Catppuccin Mocha, Catppuccin Latte, Nord. Jedes Theme bringt Hintergrund, Schrift, Fensterfarbe und zwei Akzentfarben mit (Hauptaktion z. B. Erledigt; Navigation/Fokus z. B. Board, Plakette)
- Board-Spalten mit Symbol vor dem Namen (Jetzt Zielscheibe, Als Nächstes Pfeil, Irgendwann Mond – Linien-Symbole per CSS-Maske, bei Kiosk 🎯 ⏭️ 💤); Jetzt leicht in der Akzentfarbe getönt, Aufgaben in Irgendwann blasser
- Farbe als Wegweiser: farbig ist immer genau ein Ding – der nächste Schritt (Klasse .isStep, gesetzt von updateStep() nach render/renderTimer): nichts im Fokus → „Weiter mit …“ bzw. Neue Aufgabe; Aufgabe da, Timer steht → Play; Fokuszeit läuft → Erledigt; Pause läuft → nichts; gerade erledigt → Nächste Aufgabe; Timer aus → Erledigt. Farbe --step je Theme (Akzent, bei Papier/Kiosk die Highlight-/Kiosk-Farbe, Glut Weiß). Alles andere neutral (Neue Aufgabe sieht dann aus wie Erledigt/Board), im Board nur FOKUS-Plakette und Abschnitt Jetzt, Schalter und Regler in den Einstellungen neutral. Regeln mit !important am Ende des CSS, weil die Themes die Knöpfe sonst selbst einfärben
- Knopf-Ecken: kantig statt Pille, über --br (10 px) und --brs (8 px, kleine Knöpfe); Atelier 14/10, Glut 8/6, Papier und Kiosk 6, Taktik 2; runde Elemente bleiben nur Farbpunkte, Schalter und das i
- Wallpaper (state.wallpaper): Keins (Standard), Verlauf, Flecken, Wellen, Punkte, Ringe (Kreise aus einer Ecke), Halbton (Punkteraster, das ausläuft), Kreuze (Plus-Raster); „Formen“ gibt es nicht mehr und wird zu Ringe – reines CSS als Ebene body::before hinter allem, Farben aus --accent2 und --fg des Themes (color-mix), Vorschau-Kacheln in den Einstellungen
- Schriftart: Theme (Standard – jedes Theme hat seine eigene Schrift für Aufgabe und Fenstertitel: Papier Space Grotesk, Kiosk und Glut Instrument Serif, Taktik Syne in Großbuchstaben, Atelier Fraunces, die übrigen Systemschrift; Bedienung bleibt schlicht, über --tf/--tw), Standard, Schmal, Serif, Elegant, Mono (System-Schriften), Grotesk, Fraunces, Instrument, Syne, Basteleur (eigene Schriften in deploy/fonts/, OFL, Lizenz in fonts/LICENSE.md, offline im Cache; Glut und Taktik beschriften in Space Mono). Gespeicherte Daten v3: alte Standardschrift wird einmalig zu Theme, Größe der Aufgabe (Regler 60–160 %, Standard 100 % = clamp(48px, 9vw, 128px)), Timer an/aus + Dauer. Bereich „App“: Versionsnummer (vom aktiven Service Worker) und Knopf „Nach Update suchen“
- Sprache Deutsch/Englisch (state.lang; null = Sprache des Browsers, de* → Deutsch, sonst Englisch), umschaltbar in den Einstellungen unter App – lädt die Seite neu. Alle Texte stehen im Wörterbuch I18N { de, en }, abgerufen mit tr(key, ...args); feste Texte im HTML über data-t, data-t-title, data-t-aria, data-t-tip, data-t-ph. Gespeicherte Schlüssel (Theme, Schrift, Farbe) bleiben deutsch, nur die Anzeige wird übersetzt

**Smartphone/iPhone**
- Abstände für Notch und Home-Leiste (auf iOS – Klasse .ios am html-Element – etwas mehr), Fenster als Bottom-Sheet, Eingabe oben (Tastatur verdeckt nichts), größere Tippflächen, Browser-Leiste in Theme-Farbe, als Web-App auf den Home-Bildschirm

**Speicher**: localStorage, Schlüssel 'startpage-v1': { v, now[], backlog[], later[], doneText, timerOn, focusMin, breakMin, timer{}, theme, lastDay, font, highlight, kioskColor, wallpaper, taskScale, colors, spent, boardTip, lang, tour, history[{ t, at, ms? }] }. Alte Schlüssel (btnPos, bg, clock, taskSize, showClock, posClock, posTask, pos) werden beim Laden gelöscht.

Wichtig für mich: schlicht halten, keine komplexen Systeme, keine neuen Features ohne Nachfrage.

Offen bzw. Ideen:
- Teilen: Einstellungen → App → „App teilen“: ein Knopf „Teilen“ für alle Geräte. Wo der Browser es kann (iOS/macOS Safari, Android, Chrome/Edge unter Windows), öffnet er das Teilen-Menü des Systems (navigator.share, vorher navigator.canShare); sonst (z. B. Firefox am Desktop, Chrome unter Linux) klappt ein eigenes Menü auf: Link kopieren (✓ Kopiert), WhatsApp (wa.me), Telegram (t.me/share), E-Mail (mailto). Symbol wie gewohnt: auf Apple-Geräten Kästchen mit Pfeil, sonst drei verbundene Punkte. Vorschau-Banner deploy/og.png (1200×630, dunkler Verlauf mit Timer, „● JETZT“, groß „mono“ in Space Grotesk und den Knöpfen, ohne Körnung damit es klein bleibt (~260 KB), erzeugt aus einer HTML-Vorlage per Edge headless) mit og:title/description/image und twitter:card im head – WhatsApp & Co. zeigen es beim Link automatisch an
- Online: https://moritz249.github.io/startpage/ (GitHub Pages, Repo öffentlich; jeder Push auf main veröffentlicht deploy/ automatisch per .github/workflows/pages.yml)
- Daten liegen pro Gerät/Browser im localStorage – kein Abgleich zwischen Geräten (Optionen: Export/Import, privates Gist, Sync-Dienst mit Login)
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
<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no, viewport-fit=cover">
<meta name="theme-color" content="#282A36">
<meta name="description" content="Jetzt – eine Aufgabe nach der anderen.">
<link rel="manifest" href="manifest.webmanifest">
<link rel="icon" type="image/png" sizes="192x192" href="icons/icon-192.png">
<link rel="apple-touch-icon" href="icons/icon-180.png">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="default">
<meta name="apple-mobile-web-app-title" content="Jetzt">
<title>Jetzt</title>
<style>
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


  #current { min-height: 80px; width: max-content; max-width: min(720px, 90vw); }
  .label { font-size: 12px; text-transform: uppercase; letter-spacing: .15em; color: var(--muted); margin-bottom: 12px; }
  #task { font-size: clamp(30px, 5vw, 60px); font-weight: 400; overflow-wrap: anywhere; }
  #task.empty { color: var(--muted); font-style: italic; font-size: 24px; }
  #done { font-size: 14px; border-radius: 999px; }
  #next { padding: 6px 16px; border: 1px solid var(--line); border-radius: 999px; font-size: 14px; color: var(--muted); }
  #next:hover { color: var(--fg); border-color: var(--fg); }
  /* Aufgabe direkt bearbeiten */
  #task.editable { cursor: text; border-radius: 6px; }
  #task.editable:hover { box-shadow: 0 0 0 6px var(--card); }
  #task[contenteditable=true] { outline: none; box-shadow: 0 0 0 6px var(--card), 0 0 0 7px var(--line); cursor: text; }
  /* Innehalten nach "Erledigt" */
  #task.paused { color: var(--muted); text-decoration: line-through; text-decoration-thickness: 1px; }
  #pause { width: 160px; height: 2px; background: var(--line); border-radius: 2px; margin-top: 22px; overflow: hidden; display: inline-block; }
  #pause span { display: block; height: 100%; background: var(--fg); width: 100%; transform-origin: left; }
  #pause.run span { animation: shrink 5s linear forwards; }
  @keyframes shrink { from { transform: scaleX(1); } to { transform: scaleX(0); } }

  /* bottom bar */

  .pill { padding: 10px 18px; border: 1px solid var(--line); border-radius: 999px; font-size: 14px; background: var(--card); }
  .pill:hover { border-color: var(--fg); }
  /* Neue Aufgabe = Hauptaktion: gefüllt, mit Text */
  #add { display: inline-flex; align-items: center; gap: 7px; padding: 10px 20px 10px 16px; font-weight: 600; background: var(--fg); color: var(--bg); border-color: transparent; flex: none; }
  #add:hover, #addGo:hover { opacity: .9; }
  #addGo { font-weight: 600; background: var(--fg); color: var(--bg); border-color: transparent; }
  #add svg { width: 16px; height: 16px; }
  /* Erledigt und Board: zurückhaltend, nur Umriss */
  #done, #actions .pill#boardBtn { padding: 10px 18px; background: none; border: 1px solid var(--line); color: var(--fg); }
  :is(#done, #boardBtn):hover { border-color: var(--fg); }
  /* + steht direkt rechts neben der Aufgabe */
  #taskRow { display: inline-flex; align-items: center; gap: 16px; max-width: 100%; text-align: inherit; }
  #taskRow #task { min-width: 0; }
  /* Knopfgruppe Erledigt · + · Board · Einstellungen */
  #actionsHome { margin-top: 20px; }
  #actions { display: inline-flex; align-items: center; gap: 8px; flex-wrap: wrap; justify-content: center; max-width: 100%; }
  #actions > button { white-space: nowrap; }
  /* Pomodoro-Timer */
  #timerWrap { margin-bottom: 36px; }
  #timer { display: inline-flex; align-items: center; gap: 10px; padding: 5px 5px 5px 16px; border-radius: 999px; background: var(--tint, var(--card)); }
  #tMode { font-size: 11px; font-weight: 600; letter-spacing: .12em; text-transform: uppercase; color: var(--muted); }
  #tTime { font-size: 18px; font-variant-numeric: tabular-nums; color: var(--muted); min-width: 3.2em; text-align: left; }
  #timer.running #tTime { color: var(--fg); }
  .tround { width: 34px; height: 34px; border-radius: 50%; display: grid; place-items: center; background: var(--tint2, var(--card)); flex: none; }
  .tround svg { width: 15px; height: 15px; pointer-events: none; }
  .tround:hover { box-shadow: inset 0 0 0 1px var(--fg); }
  .tround.ghost { background: none; color: var(--muted); }
  #tInfo { font-size: 13px; color: var(--fg); font-weight: 600; margin-top: 10px; }
  #settingsBtn { position: fixed; z-index: 5; top: calc(14px + env(safe-area-inset-top)); right: calc(14px + env(safe-area-inset-right));
                 width: 44px; height: 44px; display: grid; place-items: center; color: var(--muted); border-radius: 50%; }
  #settingsBtn:hover { color: var(--fg); background: var(--card); }
  #settingsBtn svg { width: 22px; height: 22px; }

  /* panels */
  .overlay { position: fixed; inset: 0; background: rgba(0,0,0,.35); display: none; align-items: center; justify-content: center; padding: 16px; z-index: 10; }
  .overlay.open { display: flex; }
  .panel { background: var(--bg); color: var(--fg); border: 1px solid var(--line); border-radius: 16px; width: 100%; max-width: 480px; padding: 22px; box-shadow: 0 20px 60px rgba(0,0,0,.35); max-height: 88vh; display: flex; flex-direction: column; }
  #setOv .panel { overflow-y: auto; scrollbar-width: thin; scrollbar-color: var(--line) transparent; }
  .panel h2 { margin: 0 0 4px; font-size: 18px; font-weight: 500; }
  .phead { display: flex; align-items: center; gap: 10px; margin-bottom: 4px; }
  .phead h2 { margin: 0; }
  .phead .xbtn { order: 2; margin-left: auto; }   /* Schließen immer oben rechts */
  #setOv .phead { position: sticky; top: -22px; z-index: 2; margin: -22px -22px 0; padding: 22px 22px 8px; background: inherit; border-radius: inherit; }
  .xbtn { width: 30px; height: 30px; border-radius: 50%; display: grid; place-items: center; flex: none; background: var(--tint, var(--card)); color: var(--muted); }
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
  .bhead h2 { text-align: center; font-size: 20px; font-weight: 600; margin: 0; }
  .round { width: 44px; height: 44px; border-radius: 50%; background: var(--tint); border: 1px solid var(--line); display: grid; place-items: center; }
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
  .rowi .dot { width: 10px; height: 10px; border-radius: 50%; flex: none; }
  /* ⋯ = Aktionen (wie in iOS/macOS): einziger Knopf pro Zeile */
  .more { width: 36px; height: 36px; flex: none; border-radius: 50%; display: grid; place-items: center; color: var(--muted); }
  .more:hover, .more[aria-expanded=true] { color: var(--fg); background: var(--tint2); }
  .more svg { width: 18px; height: 18px; pointer-events: none; }
  /* Gezogene Zeile folgt dem Zeiger */
  .dragGhost { position: fixed; z-index: 40; pointer-events: none; margin: 0; padding-left: 16px; border-radius: 14px; border: 0;
           background: var(--panel, var(--bg)); box-shadow: 0 14px 40px rgba(0,0,0,.35), 0 0 0 1px var(--line); transform: rotate(1.5deg) scale(1.02); }
  body.dragActive, body.dragActive * { cursor: grabbing !important; }
  /* Erledigt-Liste */
  .histBtn { justify-self: start; display: inline-flex; align-items: center; gap: 6px; height: 30px; padding: 0 12px 0 10px; border-radius: 999px;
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
  .rowi .tag { display: inline-block; vertical-align: 2px; margin-left: 6px; font-size: 10px; font-weight: 600; letter-spacing: .08em; padding: 2px 8px; border-radius: 999px; background: var(--fg); color: var(--bg); }
  /* Theme-Auswahl */
  .themes { display: grid; grid-template-columns: repeat(auto-fill, minmax(104px, 1fr)); gap: 10px; }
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
  body[data-accent] #pause span { background: var(--accent2); }
  body[data-accent] #toast { background: var(--panel); color: var(--fg); box-shadow: 0 8px 30px rgba(0,0,0,.25); }
  body[data-accent] .panel input[type=text] { background: var(--tint); }
  body[data-accent] input[type=range] { accent-color: var(--accent2); }
  /* ===== Theme „anksbanks“: Mint, Lavendel, Limette – wie eine verspielte Tastatur ===== */
  body[data-theme=anksbanks] { --key: #f7f6fa; --lav: #cbb6ee; --lav-d: #8f6fcf; --lime: #e1e65a; --keyshadow: 0 3px 0 rgba(70,60,100,.18); }
  body[data-theme=anksbanks] .panel { background: #e3f5ef; border-color: rgba(70,60,100,.12); box-shadow: 0 24px 60px rgba(70,60,100,.22); }
  body[data-theme=anksbanks] .overlay { background: rgba(60,80,75,.25); }
  /* Knöpfe als Tastenkappen */
  body[data-theme=anksbanks] :is(.pill, .round, #done, #next, #settingsBtn) {
    background: var(--key); border: 0; box-shadow: var(--keyshadow); transition: transform .06s, box-shadow .06s;
  }
  body[data-theme=anksbanks] :is(.pill, .round, #done, #next, #settingsBtn):active {
    transform: translateY(2px); box-shadow: 0 1px 0 rgba(70,60,100,.18);
  }
  body[data-theme=anksbanks] :is(#add, #addGo) { background: var(--lime); color: #3b3550; }
  body[data-theme=anksbanks] #actions :is(#done, #boardBtn) { background: var(--key); color: #3b3550; border-color: transparent; }
  body[data-theme=anksbanks] #settingsBtn { background: none; box-shadow: none; }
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
  body[data-theme=anksbanks] #pause span { background: var(--lav-d); }
  body[data-theme=anksbanks] #toast { background: #3b3550; color: #fff; }
  body[data-theme=anksbanks] #undoBtn { background: var(--lime); color: #3b3550; }
  body[data-theme=anksbanks] .panel input[type=text] { background: #fff; border-color: transparent; box-shadow: inset 0 2px 0 rgba(70,60,100,.08); }

  /* Rückgängig-Hinweis */
  #toast { position: fixed; left: 50%; bottom: 84px; transform: translate(-50%, 20px); opacity: 0; pointer-events: none;
           display: flex; align-items: center; gap: 14px; padding: 10px 10px 10px 18px; border-radius: 999px;
           background: var(--fg); color: var(--bg); font-size: 14px; z-index: 30; transition: opacity .2s, transform .2s; max-width: calc(100vw - 32px); }
  #toast.show { opacity: 1; transform: translate(-50%, 0); pointer-events: auto; }
  #toastMsg { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  #undoBtn { padding: 6px 14px; border-radius: 999px; background: var(--bg); color: var(--fg); font-weight: 600; flex: none; }
  .group > :last-child { border-bottom: 0; }
  .dropline { height: 2px; margin-right: 12px; background: var(--fg); border-radius: 2px; }
  .emptyRow { height: 52px; }
  .group.isEmpty { background: none; border: 1.5px dashed var(--line); }
  .bfoot { display: flex; justify-content: space-between; align-items: center; gap: 12px; margin-top: auto; padding-top: 12px; min-height: 20px; }
  .bfoot button { font-size: 14px; color: var(--muted); white-space: nowrap; }
  .bfoot button:hover { color: #e0705c; }

  /* ===== Einstellungen: Gruppen als Karten (iOS-Stil) ===== */
  .sec { margin-top: 22px; }
  .sec:first-of-type { margin-top: 14px; }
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
  @media (max-width: 760px) { .statSub { min-height: 0; } .group { overflow: visible; flex: none; } .board { align-content: start; grid-auto-rows: max-content; } .col { min-height: auto; flex: none; } }
  @media (max-width: 600px) { #setOv .phead { top: -20px; margin: -20px -16px 0; padding: 20px 16px 8px; } }
  /* iOS: etwas mehr Luft zu Notch, Home-Leiste und Rand */
  .ios #settingsBtn { top: calc(22px + env(safe-area-inset-top)); }
  @media (max-width: 600px) {
    .ios #stage { padding: calc(80px + env(safe-area-inset-top)) 16px calc(112px + env(safe-area-inset-bottom)); }
    .ios .panel { padding-bottom: calc(32px + env(safe-area-inset-bottom)); }
    .ios #boardOv .panel { padding-bottom: calc(24px + env(safe-area-inset-bottom)); }
    .ios #addOv .panel { padding-bottom: 24px; }
    .ios #toast { bottom: calc(100px + env(safe-area-inset-bottom)); }
  }
  /* Hinweis auf neue Version */
  #upd { position: fixed; z-index: 31; left: 50%; top: calc(14px + env(safe-area-inset-top)); transform: translateX(-50%); display: flex; align-items: center; gap: 12px;
         padding: 8px 8px 8px 16px; border-radius: 999px; background: var(--panel, var(--bg)); color: var(--fg); border: 1px solid var(--line); box-shadow: 0 8px 30px rgba(0,0,0,.25); font-size: 14px; white-space: nowrap; }
  #upd button { padding: 6px 14px; border-radius: 999px; font-weight: 600; background: var(--accent, var(--fg)); color: var(--accent-fg, var(--bg)); }
  #updRow { display: flex; align-items: center; justify-content: space-between; gap: 12px; min-height: 60px; padding: 8px 0; }
  #updBtn { flex: none; white-space: nowrap; }
  #updMsg { font-size: 13px; color: var(--muted); text-align: right; }
</style>
</head>
<body>


  <!-- Einstellungen: immer oben rechts -->
  <button id="settingsBtn" title="Einstellungen" aria-label="Einstellungen">
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>
      </button>

  <!-- Feste Anordnung: Timer, Aufgabe, Knöpfe -->
  <main id="stage">
  <div id="current">
    <!-- Timer: ruhige Kapsel über der Aufgabe -->
    <div id="timerWrap" hidden>
      <div id="timer">
        <span id="tMode">Fokus</span>
        <span id="tTime">25:00</span>
        <button type="button" class="tround" id="tStart"></button>
        <button type="button" class="tround ghost" id="tSkip" hidden>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 6l8 6-8 6z"/><path d="M18 6v12"/></svg>
        </button>
        <button type="button" class="tround ghost" id="tReset" title="Zurücksetzen" aria-label="Timer zurücksetzen" hidden>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12a8 8 0 1 0 2.4-5.7"/><path d="M4 4v4h4"/></svg>
        </button>
      </div>
      <div id="tInfo" hidden></div>
    </div>
    <div class="label" id="taskLabel">Jetzt</div>
    <div id="taskRow">
      <div id="task"></div>
    </div>
    <!-- Knopfgruppe: Erledigt · Neue Aufgabe · Board -->
    <div id="actionsHome"><div id="actions">
      <button id="done" hidden>✓ Erledigt</button><button id="next" class="ghost" hidden>Nächste Aufgabe →</button>
      <button class="pill" id="add" title="Neue Aufgabe (oder einfach lostippen)" aria-label="Neue Aufgabe">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg><span>Neue Aufgabe</span>
      </button>
      <button class="pill" id="boardBtn" title="Alle Aufgaben: Jetzt, Demnächst, Später">Board</button>
    </div></div>
    <div><div id="pause" hidden><span></span></div></div>
  </div>
  </main>



  <!-- Neue Aufgabe -->
  <div class="overlay" id="addOv">
    <form class="panel" id="addForm">
      <div class="phead"><button type="button" class="xbtn" data-close aria-label="Schließen" title="Schließen (Esc)"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2>Neue Aufgabe</h2><button type="button" class="info" id="addInfo" aria-label="Info">i</button></div>
      <p class="hint" id="addHint" role="status"></p>
      <input type="text" id="addInput" placeholder="Was steht an?" autocomplete="off" maxlength="200" aria-autocomplete="list" aria-controls="addSugg">
      <div id="addSugg" role="listbox" aria-label="Bekannte Aufgaben" hidden></div>
      <div class="row">
        <button type="button" class="pill" id="addMore" title="Hinzufügen und gleich die nächste eintippen (Shift+Enter)">+ Weitere</button>
        <button type="submit" class="pill" id="addGo" title="Hinzufügen (Enter)">Hinzufügen</button>
      </div>
    </form>
  </div>

  <!-- Kanban-Board -->
  <div class="overlay" id="boardOv">
    <div class="panel">
      <header class="bhead">
        <button type="button" class="histBtn" id="histBtn" title="Erledigte Aufgaben"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5l4.5 4.5L19 7.5"/></svg><span>Erledigt</span><b id="histCount"></b></button>
        <h2>Board</h2>
        <div class="bhr">
        <button type="button" class="round" id="boardAdd" aria-label="Neue Aufgabe" title="Neue Aufgabe">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
        </button>
          <button type="button" class="xbtn" data-close aria-label="Schließen" title="Schließen (Esc)"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button>
        </div>
      </header>
      <p id="boardHint"></p>
      <div class="board">
        <section class="col" data-col="now">
          <div class="stat"><div class="statLabel">Jetzt<button type="button" class="info" id="info-now" aria-label="Info zu Jetzt">i</button></div><div class="statNum"><span id="num-now"></span><small id="unit-now"></small></div><div class="statSub" id="sub-now"></div></div>
          <div class="group" id="list-now"></div>
        </section>
        <section class="col" data-col="backlog">
          <div class="stat"><div class="statLabel">Demnächst<button type="button" class="info" id="info-backlog" aria-label="Info zu Demnächst">i</button></div><div class="statNum"><span id="num-backlog"></span><small id="unit-backlog"></small></div><div class="statSub" id="sub-backlog"></div></div>
          <div class="group" id="list-backlog"></div>
        </section>
        <section class="col" data-col="later">
          <div class="stat"><div class="statLabel">Später<button type="button" class="info" id="info-later" aria-label="Info zu Später">i</button></div><div class="statNum"><span id="num-later"></span><small id="unit-later"></small></div><div class="statSub" id="sub-later"></div></div>
          <div class="group" id="list-later"></div>
        </section>
      </div>
      <div class="bfoot"><button type="button" class="info keys" id="keysInfo" aria-label="Tastenkürzel" data-tip="↑ ↓ ← →  auswählen
⇧ + Pfeil  verschieben
E  erledigen · F  als Fokus
1–6  Farbe · 0  keine Farbe
Enter  Menü · Entf  löschen
N  neue Aufgabe
Zeilen lassen sich auch ziehen.">⌨</button><button type="button" id="clearAll" hidden>Demnächst leeren</button></div>
    </div>
  </div>

  <!-- Erledigt: einfache Liste, Aufgaben lassen sich zurückholen -->
  <div class="overlay" id="histOv">
    <div class="panel">
      <div class="phead"><button type="button" class="xbtn" data-close aria-label="Schließen" title="Schließen (Esc)"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2>Erledigt</h2><button type="button" class="info" aria-label="Info" data-tip="Hier landen erledigte Aufgaben (die letzten 300).
↺ holt eine Aufgabe zurück – ist „Jetzt“ leer, wird sie dein Fokus, sonst landet sie in „Demnächst“.">i</button></div>
      <div class="histList" id="histList"></div>
    </div>
  </div>

  <!-- Einstellungen -->
  <div class="overlay" id="setOv">
    <div class="panel">
      <div class="phead"><button type="button" class="xbtn" data-close aria-label="Schließen" title="Schließen (Esc)"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2>Einstellungen</h2></div>
      <section class="sec">
        <div class="secT">Aussehen</div>
        <div class="card">
          <div class="field"><div class="fl">Theme</div><div class="themes" id="themes"></div></div>
          <div class="field"><div class="fl">Schriftart</div><div class="seg" id="fonts"></div></div>
        </div>
      </section>
      <section class="sec">
        <div class="secT">Timer (Pomodoro)<button type="button" class="info" aria-label="Info zum Timer" data-tip="Nach der Fokuszeit ertönt ein kurzes Signal und die Pause ist bereit – starten tust du sie selbst.">i</button></div>
        <div class="card">
          <label class="line"><span>Timer über der Aufgabe anzeigen</span><input type="checkbox" class="switch" id="timerOn"></label>
          <label class="line" data-dep="timer"><span>Fokus</span><span class="num"><input type="number" id="focusMin" min="1" max="120" inputmode="numeric"> Min.</span></label>
          <label class="line" data-dep="timer"><span>Pause</span><span class="num"><input type="number" id="breakMin" min="1" max="60" inputmode="numeric"> Min.</span></label>
        </div>
      </section>
      <section class="sec">
        <div class="secT">App</div>
        <div class="card">
          <div class="line"><span>Version</span><span class="flsub" id="appVer">–</span></div>
          <div id="updRow"><button type="button" class="pill" id="updBtn">Nach Update suchen</button><span id="updMsg" role="status"></span></div>
        </div>
      </section>
    </div>
  </div>

  <!-- Aktionsmenü einer Aufgabe im Board (⋯ oder Rechtsklick) -->
  <div id="rowMenu" role="menu" hidden></div>

  <!-- Rückgängig -->
  <div id="upd" role="status" hidden><span>Neue Version verfügbar</span><button type="button" id="updReload">Aktualisieren</button></div>
  <div id="toast" role="status"><span id="toastMsg"></span><button type="button" id="undoBtn">Rückgängig</button></div>

<script>
const KEY = 'startpage-v1';

function load() {
  try { return JSON.parse(localStorage.getItem(KEY)) || {}; } catch { return {}; }
}
const FONTS = {
  'Standard': '"Segoe UI", system-ui, -apple-system, sans-serif',
  'Schmal':   'Bahnschrift, "Arial Narrow", sans-serif',
  'Serif':    'Georgia, "Times New Roman", serif',
  'Elegant':  '"Palatino Linotype", Palatino, serif',
  'Mono':     'Consolas, "Courier New", monospace'
};
const saved = load(), isNew = !Object.keys(saved).length;
// Neue Nutzer: Dracula
let state = Object.assign({ colors: {}, history: [], now: [], backlog: [], later: [], doneText: null, timerOn: true, focusMin: 25, breakMin: 5, theme: 'dracula', lastDay: null, font: 'Standard' }, saved);
if (isNew) state.v = 2;
// Uhr, Größen und Positionen gibt es nicht mehr – alte Schlüssel aufräumen
['btnPos', 'bg', 'clock', 'taskSize', 'showClock', 'posClock', 'posTask', 'pos'].forEach(k => delete state[k]);
// ältere Version hatte nur eine einzelne aktuelle Aufgabe 'current'
if (state.current && !state.now.includes(state.current)) state.now.unshift(state.current);
delete state.current;
// Version 2: anksbanks wird Standard – auch für bereits gespeicherte Daten einmalig umstellen
if ((state.v || 0) < 2) { state.theme = 'anksbanks'; state.v = 2; }
state.timer = Object.assign({ mode: 'focus', running: false, endsAt: 0, left: null, task: null }, state.timer);
function save() {
  // Farben gehören zum Aufgabentext – verwaiste Einträge aufräumen
  const all = new Set([...state.now, ...state.backlog, ...state.later, state.doneText]);
  Object.keys(state.colors).forEach(t => { if (!all.has(t)) delete state.colors[t]; });
  try { localStorage.setItem(KEY, JSON.stringify(state)); } catch {} }

const $ = id => document.getElementById(id);
const today = () => new Date().toLocaleDateString('sv-SE'); // YYYY-MM-DD

/* ---------- Sekundentakt: Tageswechsel und Timer ---------- */
function tick() {
  checkNewDay();
  renderTimer();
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
    accent: !!t.accent
  };
}
const THEMES = {
  anksbanks: mkTheme('anksbanks', { bg: '#c7ebe1', fg: '#3b3550', muted: 'rgba(59,53,80,.62)', line: 'rgba(59,53,80,.14)', panel: '#e3f5ef',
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
    accent: '#40a02b', accentFg: '#eff1f5', accent2: '#8839ef', accent2Fg: '#eff1f5', danger: '#d20f39' }),
  nord: mkTheme('Nord', { bg: '#2e3440', fg: '#eceff4', muted: 'rgba(216,222,233,.7)', line: '#4c566a', panel: '#3b4252', tint: '#434c5e', tint2: '#4c566a',
    accent: '#a3be8c', accentFg: '#2e3440', accent2: '#88c0d0', accent2Fg: '#2e3440', danger: '#bf616a' })
};
function applyTheme() {
  if (!THEMES[state.theme]) state.theme = 'dracula';
  const th = THEMES[state.theme], s = document.documentElement.style;
  document.body.dataset.theme = state.theme;
  if (th.accent) document.body.dataset.accent = ''; else delete document.body.dataset.accent;
  Object.entries(th.vars).forEach(([k, v]) => s.setProperty(k, v));
  const tc = document.querySelector('meta[name=theme-color]');   // Farbe der Browser-Leiste am Handy
  if (tc) tc.content = th.vars['--bg'];
  renderThemes();
}
function renderThemes() {
  const box = $('themes'); box.innerHTML = '';
  Object.entries(THEMES).forEach(([id, th]) => {
    const b = document.createElement('button'); b.type = 'button';
    b.className = 'themeTile' + (state.theme === id ? ' active' : '');
    const v = th.vars;   // Mini-Vorschau: Hintergrund, Schrift und die beiden Akzentfarben des Themes
    b.innerHTML = `<span class="sw" style="background:${v['--bg']};color:${v['--fg']}"><b>Aa</b><i style="background:${v['--accent2']}"></i><i style="background:${v['--accent']}"></i></span>`;
    const nm = document.createElement('span'); nm.className = 'nm'; nm.textContent = th.name; b.appendChild(nm);
    b.onclick = () => { state.theme = id; save(); applyTheme(); };
    box.appendChild(b);
  });
}

/* ---------- Schrift ---------- */
function applyFont(name) {
  if (!FONTS[name]) name = 'Standard';
  document.body.style.fontFamily = FONTS[name];
  document.querySelectorAll('#fonts button').forEach(el => el.classList.toggle('active', el.dataset.f === name));
}
Object.keys(FONTS).forEach(name => {
  const b = document.createElement('button'); b.type = 'button';
  b.textContent = name; b.dataset.f = name; b.style.fontFamily = FONTS[name];
  b.onclick = () => { state.font = name; save(); applyFont(name); };
  $('fonts').appendChild(b);
});
const touch = matchMedia('(pointer: coarse)').matches;
/* ---------- Rendern ---------- */
let pausing = false, editing = false;
function render() {
  renderBoard();
  renderTimer();
  if (editing) return;                    // Startseite während Bearbeiten nicht überschreiben
  const t = $('task');
  t.classList.toggle('paused', !!state.doneText);
  $('next').hidden = true;
  if (state.doneText) {
    // erledigte Aufgabe bleibt ausgegraut stehen – die nächste kommt erst auf Klick
    $('taskLabel').textContent = pausing ? 'Innehalten' : 'Aufgabe erledigt'; delete $('taskLabel').dataset.color;
    t.textContent = state.doneText; t.classList.remove('empty', 'editable'); t.title = '';
    $('done').hidden = true;
    $('next').hidden = pausing || !state.now.length;
    return;
  }
  $('taskLabel').textContent = 'Jetzt';
  const tc = state.now.length && TASK_COLORS[state.colors[state.now[0]]];
  if (tc) { $('taskLabel').dataset.color = ''; $('taskLabel').style.setProperty('--tc', tc.c); }
  else delete $('taskLabel').dataset.color;
  if (state.now.length) {
    t.textContent = state.now[0]; t.classList.remove('empty'); t.classList.add('editable');
    t.title = 'Klicken zum Bearbeiten'; $('done').hidden = false;
  } else {
    t.textContent = (state.backlog.length || state.later.length) ? 'Nichts im Fokus – hol dir eine Aufgabe im Board.' : 'Nichts zu tun.';
    t.classList.add('empty'); t.classList.remove('editable'); t.title = ''; $('done').hidden = true;
  }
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
  undoable(`„${state.now[0]}“ erledigt`);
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
  undoSnap = JSON.stringify({ now: state.now, backlog: state.backlog, later: state.later, doneText: state.doneText, history: state.history });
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
  state.history.unshift({ t: text, at: Date.now() });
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
  if (days === 0) return 'heute';
  if (days === 1) return 'gestern';
  return d.toLocaleDateString('de-DE', { day: 'numeric', month: 'short', ...(d.getFullYear() !== t0.getFullYear() && { year: 'numeric' }) });
}
function renderHistory() {
  $('histCount').textContent = state.history.length || '';
  const list = $('histList'); list.innerHTML = '';
  list.classList.toggle('isEmpty', !state.history.length);
  list.title = state.history.length ? '' : 'Noch nichts erledigt.';
  state.history.forEach(h => {
    const row = document.createElement('div'); row.className = 'hrow';
    const t = document.createElement('span'); t.className = 't'; t.textContent = h.t;
    const when = document.createElement('time'); when.dateTime = new Date(h.at).toISOString(); when.textContent = whenText(h.at);
    const b = document.createElement('button'); b.type = 'button'; b.className = 'more';
    b.title = 'Wieder aktivieren'; b.setAttribute('aria-label', `„${h.t}“ wieder aktivieren`);
    b.innerHTML = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12a8 8 0 1 0 2.4-5.7"/><path d="M4 4v4h4"/></svg>';
    b.onclick = () => {
      undoable(`„${h.t}“ zurückgeholt`);
      const toFocus = addTask(h.t);
      $('toastMsg').textContent = toFocus ? `„${h.t}“ ist jetzt dein Fokus` : `„${h.t}“ zurück in „Demnächst“`;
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
$('next').onclick = clearDone;

/* ---------- Pomodoro-Timer für die Fokus-Aufgabe ---------- */
const T = () => state.timer;
const phaseMs = () => (T().mode === 'focus' ? state.focusMin : state.breakMin) * 60000;
const remaining = () => T().running ? Math.max(0, T().endsAt - Date.now()) : (T().left ?? phaseMs());
const fmt = ms => { const s = Math.ceil(ms / 1000); return String(Math.floor(s / 60)).padStart(2, '0') + ':' + String(s % 60).padStart(2, '0'); };
let tAlert = '';
function timerVisible() { return state.timerOn && state.now.length && !state.doneText && !pausing; }
function resetTimer() { Object.assign(state.timer, { mode: 'focus', running: false, endsAt: 0, left: null, task: null }); tAlert = ''; save(); }
function startTimer() {
  unlockAudio();
  Object.assign(state.timer, { endsAt: Date.now() + remaining(), running: true, left: null, task: state.now[0] });
  tAlert = ''; save(); renderTimer();
}
function holdTimer() { Object.assign(state.timer, { left: remaining(), running: false }); save(); renderTimer(); }
function phaseEnd() {
  const wasFocus = T().mode === 'focus';
  Object.assign(state.timer, { mode: wasFocus ? 'break' : 'focus', running: false, left: null });
  tAlert = wasFocus ? `Fokuszeit vorbei – Zeit für ${state.breakMin} Min. Pause.` : 'Pause vorbei – weiter geht’s.';
  save(); beep();
}
function renderTimer() {
  // Fokus-Aufgabe gewechselt (erledigt, verschoben, anderer Fokus) → Timer zurück auf Anfang
  if (T().task && T().task !== state.now[0]) resetTimer();
  if (T().running && remaining() === 0) phaseEnd();
  const show = timerVisible();
  $('timerWrap').hidden = !show;
  document.title = T().running && show ? `${fmt(remaining())} · ${T().mode === 'focus' ? state.now[0] : 'Pause'}` : 'Jetzt';
  if (!show) return;
  const fresh = !T().running && (T().left === null || T().left >= phaseMs());
  const focus = T().mode === 'focus';
  $('timer').classList.toggle('running', T().running);
  $('tMode').textContent = focus ? 'Fokus' : 'Pause';
  $('tTime').textContent = fmt(remaining());
  const label = T().running ? 'Anhalten' : !fresh ? 'Weiter' : focus ? 'Fokuszeit starten' : 'Pause starten';
  $('tStart').title = label; $('tStart').setAttribute('aria-label', label);
  $('tStart').innerHTML = T().running ? ICON_PAUSE : ICON_PLAY;
  $('tReset').hidden = fresh && focus;
  $('tSkip').hidden = !T().running;          // nur während er läuft: Phase überspringen
  const skip = focus ? 'Fokuszeit überspringen – zur Pause' : 'Pause überspringen – weiter mit Fokus';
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
    state.now[0] = v; save();
  }
  render();
}
$('task').addEventListener('click', startEdit);
$('task').addEventListener('keydown', e => {
  if (!editing) return;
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
const MAX_NOW = 3;
const COLS = ['now', 'backlog', 'later'];
const COL = {
  now:     { name: 'Jetzt', sub: 'Höchstens 3. Die oberste steht als Fokus auf der Startseite.',
             empty: 'Leer – zieh eine Aufgabe aus „Demnächst“ hierher.' },
  backlog: { name: 'Demnächst', sub: 'Neue Aufgaben landen hier (ist „Jetzt“ leer, wird die neue direkt dein Fokus). Hol dir von hier, was du angehen willst.',
             empty: 'Leer – neue Aufgaben mit + anlegen.' },
  later:   { name: 'Später',  sub: 'Was warten kann. Bleibt hier, bis du es zurückholst.',
             empty: 'Leer – zieh Aufgaben hierher, die warten können.' }
};
// Farben für Aufgaben (Taste 1–6, 0 = keine)
const TASK_COLORS = {
  red: { name: 'Rot', c: '#e5484d' }, orange: { name: 'Orange', c: '#f76b15' }, yellow: { name: 'Gelb', c: '#e8b800' },
  green: { name: 'Grün', c: '#30a46c' }, blue: { name: 'Blau', c: '#3e8ed0' }, purple: { name: 'Lila', c: '#8e4ec6' }
};
const COLOR_KEYS = Object.keys(TASK_COLORS);
let sel = null;         // { col, i } – per Tastatur ausgewählte Zeile
let warnTimer = null;

function renderBoard() {
  if (sel && !state[sel.col][sel.i]) sel = state[sel.col].length ? { col: sel.col, i: state[sel.col].length - 1 } : null;
  COLS.forEach(renderCol);
  $('clearAll').hidden = !state.backlog.length;
  $('histCount').textContent = state.history.length || '';
  if ($('histOv').classList.contains('open')) renderHistory();
  document.querySelector('.rowi.sel')?.scrollIntoView({ block: 'nearest' });
}
function renderCol(col) {
  const n = state[col].length;
  $('num-' + col).textContent = n;
  $('unit-' + col).textContent = col === 'now' ? `/ ${MAX_NOW}` : (n === 1 ? 'Aufgabe' : 'Aufgaben');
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
      const tag = document.createElement('span'); tag.className = 'tag'; tag.textContent = 'FOKUS';
      tag.title = 'Steht auf der Startseite';
      span.append(' ', tag);
    }
    const more = document.createElement('button'); more.type = 'button'; more.className = 'more';
    more.title = 'Aktionen'; more.setAttribute('aria-label', 'Aktionen für „' + text + '“'); more.setAttribute('aria-haspopup', 'menu');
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
  if (col === 'now') item('✓ Erledigt', touch ? '' : 'E', () => completeAt(i));
  if (col === 'now' && !isFocus) item('Als Fokus setzen', touch ? '' : 'F', () => setFocus(i));
  if (col === 'now') m.appendChild(document.createElement('hr'));
  COLS.filter(c => c !== col).forEach(c => item('Nach ' + COL[c].name + ' verschieben', '', () => moveTo(col, i, c)));
  m.appendChild(document.createElement('hr'));
  const lbl = document.createElement('div'); lbl.className = 'mlabel'; lbl.textContent = 'Farbe'; m.appendChild(lbl);
  const sw = document.createElement('div'); sw.className = 'swatches';
  const cur = state.colors[text];
  const swatch = (key, title) => {
    const b = document.createElement('button'); b.type = 'button'; b.title = title; b.setAttribute('aria-label', 'Farbe: ' + title);
    if (key) b.style.background = TASK_COLORS[key].c; else { b.className = 'none'; b.textContent = '×'; }
    if ((cur || null) === key) b.classList.add('on');
    b.onclick = () => { closeMenu(); setColor(text, key); };
    sw.appendChild(b);
  };
  COLOR_KEYS.forEach((k, n) => swatch(k, TASK_COLORS[k].name + (touch ? '' : ` (${n + 1})`)));
  swatch(null, 'Keine Farbe' + (touch ? '' : ' (0)'));
  m.appendChild(sw);
  m.appendChild(document.createElement('hr'));
  item('Löschen', touch ? '' : 'Entf', () => deleteAt(col, i), 'danger');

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
  undoable(`„${state[col][i]}“ gelöscht`);
  state[col].splice(i, 1); save(); render();
}

function warn(msg) {
  clearTimeout(warnTimer);
  $('sub-now').textContent = msg; $('sub-now').classList.add('warn');
  warnTimer = setTimeout(() => { warnTimer = null; renderBoard(); }, 2500);
}
function canAdd(to, from) { return !(to === 'now' && from !== 'now' && state.now.length >= MAX_NOW); }
function moveTo(from, i, to, at) {
  if (!canAdd(to, from)) { warn('„Jetzt“ ist voll – erst eine erledigen oder verschieben.'); return false; }
  const [item] = state[from].splice(i, 1);
  state[to].splice(at ?? state[to].length, 0, item);
  save(); render(); return true;
}
function completeAt(i) {
  if (i === 0 && !state.doneText) { finishTask(); return; }   // Fokus erledigt → Startseite hält inne
  undoable(`„${state.now[i]}“ erledigt`);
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
  if (!d.active) return;
  d.ghost.remove(); d.row.classList.remove('dragging'); document.body.classList.remove('dragActive'); clearDrop();
  if (drop && d.to) {
    if (d.to === d.col) {   // innerhalb der Spalte sortieren
      const list = state[d.col], [item] = list.splice(d.i, 1);
      list.splice(d.at, 0, item);
      if (d.col === 'now' && (d.i === 0 || d.at === 0)) state.doneText = null;
      save(); render();
    } else moveTo(d.col, d.i, d.to, d.at);
  } else if (drop && d.reject) warn('„Jetzt“ ist voll – erst eine erledigen oder verschieben.');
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
  $('keysInfo').setAttribute('aria-label', 'Hilfe');
  $('keysInfo').dataset.tip = 'Aufgabe kurz gedrückt halten und ziehen, um sie zu verschieben.\n⋯ zeigt alle Aktionen: Erledigt, Verschieben, Farbe, Löschen.';
}
$('boardOv').addEventListener('mousedown', e => { if (sel && !e.target.closest('.info, #rowMenu')) { sel = null; document.querySelector('.rowi.sel')?.classList.remove('sel'); } });

/* Tastenkürzel im Board: Pfeile wählen aus, ⇧+Pfeil verschiebt, E erledigt, F Fokus, Entf löscht, N neu */
function boardKey(e) {
  const k = e.key, shift = e.shiftKey;
  if (e.ctrlKey || e.metaKey || e.altKey) return false;
  if (k === 'n' || k === 'N' || k === '+') { close('boardOv'); openAdd(); return true; }
  const arrows = ['ArrowUp', 'ArrowDown', 'ArrowLeft', 'ArrowRight'];
  if (!sel) {   // erste Taste wählt die oberste Aufgabe der ersten nicht leeren Spalte
    if (!arrows.includes(k)) return false;
    const c = COLS.find(c => state[c].length);
    if (c) { sel = { col: c, i: 0 }; renderBoard(); }
    return true;
  }
  const { col, i } = sel, list = state[col], ci = COLS.indexOf(col);
  // Spalten stehen auf schmalen Bildschirmen untereinander – dort gilt ← → trotzdem als Spaltenwechsel
  if (k === 'ArrowUp' || k === 'ArrowDown') {
    const j = i + (k === 'ArrowUp' ? -1 : 1);
    if (j < 0 || j >= list.length) return true;
    if (shift) { [list[i], list[j]] = [list[j], list[i]]; if (col === 'now') state.doneText = null; save(); sel = { col, i: j }; render(); }
    else { sel = { col, i: j }; renderBoard(); }
    return true;
  }
  if (k === 'ArrowLeft' || k === 'ArrowRight') {
    const step = k === 'ArrowLeft' ? -1 : 1;
    if (shift) {
      const to = COLS[ci + step]; if (!to) return true;
      if (moveTo(col, i, to)) { sel = { col: to, i: state[to].length - 1 }; renderBoard(); }
    } else {   // zur nächsten nicht leeren Spalte in dieser Richtung
      for (let c = ci + step; c >= 0 && c < COLS.length; c += step) {
        if (state[COLS[c]].length) { sel = { col: COLS[c], i: Math.min(i, state[COLS[c]].length - 1) }; renderBoard(); break; }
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
}

/* ---------- Tageswechsel: Board zum Aufräumen öffnen ---------- */
function checkNewDay() {
  const d = today();
  if (state.lastDay === d) return;
  const isNewDay = state.lastDay !== null;
  state.lastDay = d; save();
  if (isNewDay && state.backlog.length) openBoard('Neuer Tag. Was bleibt, was kann weg, was kommt später?');
}

/* ---------- Overlays ---------- */
function open(id) { $(id).classList.add('open'); }
function close(id) { $(id).classList.remove('open'); }
document.querySelectorAll('.overlay').forEach(ov => {
  ov.addEventListener('click', e => { if (e.target === ov || e.target.hasAttribute('data-close')) close(ov.id); });
});
document.addEventListener('keydown', e => {
  if (editing) return;                     // beim Bearbeiten der Aufgabe keine Kürzel
  if (e.key === 'Escape' && menuFor) { const a = menuFor.anchor; closeMenu(); a?.focus(); return; }
  if (e.key === 'Escape' && pd) { endDrag(false); return; }
  if (e.key === 'Escape') { const top = [...document.querySelectorAll('.overlay.open')].pop(); if (top) close(top.id); return; }
  if (menuFor) return;
  if ($('boardOv').classList.contains('open') && !$('addOv').classList.contains('open') && !$('histOv').classList.contains('open') && boardKey(e)) { e.preventDefault(); return; }
  // Einfach lostippen: jede Buchstaben-/Zahlentaste öffnet die Eingabe mit diesem Zeichen
  if (e.key.length === 1 && e.key !== ' ' && !document.querySelector('.overlay.open') && !e.ctrlKey && !e.metaKey && !e.altKey) {
    e.preventDefault(); openAdd(e.key);
  }
});

const ADD_HINT = 'Ist „Jetzt“ leer, wird die neue Aufgabe dein Fokus und der Timer startet – sonst landet sie in „Demnächst“.\n'
  + (matchMedia('(pointer: coarse)').matches ? '„+ Weitere“ fügt hinzu und lässt das Feld offen für die nächste.' : 'Enter = hinzufügen, Shift+Enter = noch eine, Esc = schließen.');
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
  if (more) {
    const toFocus = addTask(v);
    $('addInput').value = ''; suggHi = -1; renderSugg(); $('addInput').focus();
    $('addHint').textContent = toFocus ? `✓ „${v}“ ist jetzt dein Fokus.` : `✓ „${v}“ in „Demnächst“ notiert.`;
    return;
  }
  const toFocus = !state.now.length;
  if (!toFocus) undoable(`„${v}“ in „Demnächst“ notiert`);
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
$('done').onclick = finishTask;   // danach rückt die nächste in Current in den Fokus
$('clearAll').onclick = () => {
  if (!state.backlog.length) return;
  undoable(`Demnächst geleert (${state.backlog.length})`);
  state.backlog = []; save(); render();
};

/* ---------- App-Gefühl: Speicher dauerhaft, offline, kein Zoom ---------- */
navigator.storage?.persist?.().catch(() => {});        // Browser soll die Daten nicht von selbst löschen
// iOS Safari ignoriert user-scalable=no – Pinch-Zoom hier abfangen
['gesturestart', 'gesturechange'].forEach(t => document.addEventListener(t, e => e.preventDefault(), { passive: false }));
document.addEventListener('touchmove', e => { if (e.touches.length > 1) e.preventDefault(); }, { passive: false });
// Doppeltipp neben Bedienelementen schlucken (sonst zoomt/markiert iOS)
let lastTap = 0;
document.addEventListener('touchend', e => {
  const t = Date.now(), ctl = e.target.closest('button, input, textarea, select, a, label, [contenteditable=true], .rowi');
  if (!ctl && t - lastTap < 320) e.preventDefault();
  lastTap = t;
}, { passive: false });
// iOS erkennen (iPadOS meldet sich als Mac mit Touch)
if (/iPhone|iPad|iPod/.test(navigator.userAgent) || (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1)) document.documentElement.classList.add('ios');

/* ---------- Updates (Service Worker, wie bei smkfree) ---------- */
// Bei jeder Änderung VERSION in sw.js hochzählen.
let swReg = null, wantReload = false, shownAt = Date.now();
function swVersion() {
  const c = navigator.serviceWorker?.controller;
  if (!c) { $('appVer').textContent = 'lokal'; return; }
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
  if (!swReg) { $('updMsg').textContent = 'Nur in der Online-Version.'; return; }
  $('updMsg').textContent = 'Suche …';
  try { await swReg.update(); } catch { $('updMsg').textContent = 'Keine Verbindung.'; return; }
  if (swReg.installing || swReg.waiting) { wantReload = true; $('updMsg').textContent = 'Neue Version wird geladen …'; }
  else $('updMsg').textContent = 'Du hast die neueste Version.';
};
$('settingsBtn').addEventListener('click', () => { $('updMsg').textContent = ''; swVersion(); });

/* ---------- Start ---------- */
applyTheme();
applyFont(state.font);
applyTimerSettings();
save();
render();
tick();
setInterval(tick, 1000);
</script>
</body>
</html>
```
