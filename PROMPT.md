# Prompt zum Weitermachen

Ich habe eine lokale Startseite als einzelne HTML-Datei (HTML/CSS/JS, kein Framework, kein Server, Daten in localStorage). Der komplette Code steht unten in dieser Datei. Speichere ihn als index.html.

Was sie aktuell kann:

**Startseite**
- Große Uhrzeit (HH:MM), darunter das Datum auf Deutsch (z. B. "Dienstag, 24. November 2026")
- Bereich "Jetzt": zeigt NUR die Fokus-Aufgabe (oberste in Current), groß und mittig. Darunter eine Knopfgruppe: "✓ Erledigt" · "+" (neue Aufgabe) · "Board" · Zahnrad (Einstellungen). Position der Gruppe in den Einstellungen wählbar: Unter der Aufgabe (Standard, wandert mit), Unten mittig (Dock), Oben rechts, Unten rechts
- Klick auf den Aufgabentext = direkt bearbeiten (Enter/Klick daneben speichert, Esc verwirft)
- "✓ Erledigt" darunter: 5 Sekunden "Innehalten" (Aufgabe ausgegraut + durchgestrichen, schmaler Balken), danach bleibt sie mit "Aufgabe erledigt" stehen – es kommt NICHT automatisch die nächste. Erst "Nächste Aufgabe →" oder ein Fokus im Board holt die nächste
- Pomodoro-Timer als eigene, ruhige Kapsel mit Abstand unter der Aufgabe: "FOKUS 25:00 ▶ ↺". Play/Pause und Zurücksetzen als runde Symbolknöpfe (mit Tooltip). Nach der Fokuszeit kurzes Signal + Hinweis, Pause wird selbst gestartet, danach wieder Fokus. Restzeit steht im Browser-Tab. Wechselt oder erledigt man die Fokus-Aufgabe, startet der Timer von vorn (Umbenennen nicht). Läuft über Neuladen weiter. In den Einstellungen abschaltbar, Dauer einstellbar (Standard 25/5 Min.)
- Keine eigene untere Leiste und kein einzelnes Zahnrad mehr – alles steckt in der Knopfgruppe
- Neue Aufgabe: "+" oder auf der Seite einfach lostippen (erste Taste landet im Feld). Enter fügt hinzu und lässt das Feld offen für den nächsten Gedanken; Esc, leeres Enter oder × schließt. Alles Neue landet im Backlog. Ziel: Aufgaben schnell aus dem Kopf bekommen

**Board** (Kanban, öffnet per "Board")
- 3 Spalten nebeneinander (auf schmalen Bildschirmen untereinander): Current (max. 3, oberste = FOKUS), Backlog, Later. Stil angelehnt an iOS Health: Label, große Zahl ("2 / 3"), abgerundete Liste. Kein Erklärtext mehr – Erklärung nur über ein kleines i-Symbol neben dem Spaltennamen (Hover/Antippen); leere Spalten als gestrichelte Fläche
- Pro Zeile: "✓ Erledigt" (nur Current), runde Pfeile ← / → (eine Spalte weiter, Tooltip nennt das Ziel; untereinander ↑ ↓) und "Mehr" (Als Fokus setzen, Direkt nach Later/Current, Löschen)
- Zusätzlich per Maus sortieren oder in andere Spalte ziehen (Griff ⠿ beim Drüberfahren, nicht auf Touch-Geräten). Tastenkürzel: Pfeile wählen aus, ⇧+Pfeil verschiebt (Spalte wechseln / sortieren), E erledigt, F als Fokus, Entf löscht (mit Rückgängig), N neue Aufgabe; Übersicht über das ⌨-Symbol unten links. Volle Current-Spalte → roter Hinweis statt Fehler. Leere Listen erklären, was zu tun ist. "Backlog leeren" unten rechts
- Kopf: oben rechts runder + (neue Aufgabe) und kleines × (schließen)

**Bedienung allgemein**
- Alle Fenster schließen über ein kleines × oben rechts (oder Esc / Klick daneben), keine "Fertig"-Knöpfe
- Rückgängig: Nach Löschen, Erledigen und Backlog-Leeren erscheint 7 Sekunden ein Hinweis mit "Rückgängig". Keine Bestätigungs-Dialoge
- Tageswechsel: Beim ersten Öffnen an einem neuen Tag mit nicht leerem Backlog öffnet sich das Board mit "Neuer Tag…" (nichts wird automatisch gelöscht)

**Einstellungen**
- Themes (statt einzelner Hintergrundfarben): anksbanks (Standard – Mint, Lavendel, Limette im Tastenkappen-Look), Standard (dunkles Schiefer), Dracula und Alucard (Farben nach draculatheme.com/spec), Catppuccin Mocha, Catppuccin Latte, Nord. Jedes Theme bringt Hintergrund, Schrift, Fensterfarbe und zwei Akzentfarben mit (Hauptaktion z. B. Erledigt; Navigation/Fokus z. B. Board, Plakette)
- Schriftart (Standard, Schmal, Serif, Elegant, Mono – nur System-Schriften), Uhr und Datum an/aus, Größe der Uhr (50–160 %), Größe der Aufgabe (60–250 %), Timer an/aus + Dauer, Position der Knopfgruppe (4 Varianten), Position von Uhr und Aufgabe getrennt je per 3×3-Raster

**Smartphone/iPhone**
- Abstände für Notch und Home-Leiste, Fenster als Bottom-Sheet, Eingabe oben (Tastatur verdeckt nichts), Uhr und Aufgabe immer mittig (nur oben/mitte/unten zählt), größere Tippflächen, Browser-Leiste in Theme-Farbe, als Web-App auf den Home-Bildschirm legbar

**Speicher**: localStorage, Schlüssel 'startpage-v1': { v, now[], backlog[], later[], doneText, timerOn, focusMin, breakMin, timer{}, theme, btnPos, lastDay, font, clock, taskSize, showClock, posClock, posTask } (bg ist ein Überbleibsel und wird nicht mehr genutzt). Ältere Stände werden beim Laden automatisch übernommen.

Wichtig für mich: schlicht halten, keine komplexen Systeme, keine neuen Features ohne Nachfrage.

Offen bzw. Ideen:
- Online zeigen: Ordner deploy/ (index.html) per Netlify Drop hochladen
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
<meta name="theme-color" content="#c7ebe1">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="default">
<meta name="apple-mobile-web-app-title" content="Startseite">
<title>Startseite</title>
<style>
  :root { --bg: #1f2a30; --fg: #f3f1ea; --muted: rgba(243,241,234,.55); --line: rgba(243,241,234,.18); --card: rgba(0,0,0,.18); }
  * { box-sizing: border-box; }
  html, body { height: 100%; margin: 0; }
  body {
    background: var(--bg); color: var(--fg);
    font-family: "Segoe UI", system-ui, -apple-system, sans-serif;
    transition: background .3s, color .3s;
  }
  /* 3×3-Raster: Uhr und Aufgabe werden jeweils in eine Zelle gesetzt */
  #stage { position: fixed; inset: 0; overflow-y: auto; padding: 64px 48px 96px; display: grid; grid-template: repeat(3, minmax(0, 1fr)) / repeat(3, minmax(0, 1fr)); }
  button, input, .rowi { -webkit-tap-highlight-color: transparent; touch-action: manipulation; }
  .mobileOnly { display: none; }

  .cell { display: flex; flex-direction: column; min-width: 0; pointer-events: none; }
  /* leere Zellen dürfen keine Klicks schlucken, wenn Inhalt in sie hineinragt – nur der Inhalt selbst ist klickbar */
  .cell > * { pointer-events: auto; }
  .cell[data-v=t] { justify-content: flex-start; } .cell[data-v=m] { justify-content: safe center; } .cell[data-v=b] { justify-content: safe flex-end; }
  .cell[data-h=l] { align-items: flex-start; text-align: left; }
  .cell[data-h=m] { align-items: center; text-align: center; }
  .cell[data-h=r] { align-items: flex-end; text-align: right; }
  .cell > #clock:not([hidden]) + #current { margin-top: 64px; }
  [hidden] { display: none !important; }
  #clock { display: flex; flex-direction: column; align-items: inherit; white-space: nowrap; pointer-events: none; }   /* Uhr ist nur Anzeige – ragt sie über Knöpfe, gehen Klicks durch */
  button { font: inherit; color: inherit; background: none; border: 0; cursor: pointer; }

  #time { font-size: calc(clamp(64px, 14vw, 160px) * var(--clock, 1)); font-weight: 200; letter-spacing: -.03em; line-height: 1; font-variant-numeric: tabular-nums; }
  #date { font-size: clamp(16px, 2.2vw, 22px); color: var(--muted); margin-top: 10px; }

  #current { min-height: 80px; width: max-content; max-width: min(720px, 90vw); }
  .label { font-size: 12px; text-transform: uppercase; letter-spacing: .15em; color: var(--muted); margin-bottom: 12px; }
  #task { font-size: calc(clamp(30px, 5vw, 60px) * var(--taskScale, 1)); font-weight: 400; overflow-wrap: anywhere; }
  #task.empty { color: var(--muted); font-style: italic; font-size: calc(24px * var(--taskScale, 1)); }
  #done { padding: 8px 18px; font-size: 15px; border: 1px solid var(--line); border-radius: 999px; color: var(--muted); }
  #done:hover { color: var(--fg); border-color: var(--fg); }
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
  #add { width: 38px; height: 38px; padding: 0; display: inline-grid; place-items: center; flex: none; }
  #add svg { width: 16px; height: 16px; }
  /* + steht direkt rechts neben der Aufgabe */
  #taskRow { display: inline-flex; align-items: center; gap: 16px; max-width: 100%; text-align: inherit; }
  #taskRow #task { min-width: 0; }
  /* Knopfgruppe Erledigt · + · Board · Einstellungen */
  #actionsHome { margin-top: 20px; }
  #actions { display: inline-flex; align-items: center; gap: 8px; flex-wrap: wrap; justify-content: center; max-width: 100%; }
  #actions .pill#boardBtn { padding: 8px 16px; }
  /* andere Positionen: Gruppe schwebt fest am Rand */
  body[data-btnpos=dock] #actions, body[data-btnpos=tr] #actions, body[data-btnpos=br] #actions {
    position: fixed; z-index: 5; flex-wrap: nowrap; padding: 6px; border-radius: 999px;
    background: var(--panel, var(--bg)); box-shadow: 0 10px 30px rgba(0,0,0,.16); border: 1px solid var(--line); }
  body[data-btnpos=dock] #actions { left: 0; right: 0; margin: 0 auto; width: max-content; bottom: calc(18px + env(safe-area-inset-bottom)); }
  #actions > button { white-space: nowrap; }
  body[data-btnpos=tr] #actions { top: calc(14px + env(safe-area-inset-top)); right: calc(14px + env(safe-area-inset-right)); }
  body[data-btnpos=br] #actions { bottom: calc(18px + env(safe-area-inset-bottom)); right: calc(14px + env(safe-area-inset-right)); }
  body:is([data-btnpos=dock], [data-btnpos=br]) #stage { padding-bottom: calc(130px + env(safe-area-inset-bottom)); }
  body:is([data-btnpos=dock], [data-btnpos=br]) #toast { bottom: calc(90px + env(safe-area-inset-bottom)); }
  /* Pomodoro-Timer */
  #timerWrap { margin-top: 44px; }
  #timer { display: inline-flex; align-items: center; gap: 10px; padding: 5px 5px 5px 16px; border-radius: 999px; background: var(--tint, var(--card)); }
  #tMode { font-size: 11px; font-weight: 600; letter-spacing: .12em; text-transform: uppercase; color: var(--muted); }
  #tTime { font-size: 18px; font-variant-numeric: tabular-nums; color: var(--muted); min-width: 3.2em; text-align: left; }
  #timer.running #tTime { color: var(--fg); }
  .tround { width: 34px; height: 34px; border-radius: 50%; display: grid; place-items: center; background: var(--tint2, var(--card)); flex: none; }
  .tround svg { width: 15px; height: 15px; pointer-events: none; }
  .tround:hover { box-shadow: inset 0 0 0 1px var(--fg); }
  .tround.ghost { background: none; color: var(--muted); }
  #tInfo { font-size: 13px; color: var(--fg); font-weight: 600; margin-top: 10px; }
  #settingsBtn { width: 38px; height: 38px; display: inline-grid; place-items: center; color: var(--muted); border-radius: 50%; flex: none; }
  #settingsBtn:hover { color: var(--fg); background: var(--card); }
  #settingsBtn svg { width: 20px; height: 20px; }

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
  .panel p.hint { margin: 0 0 16px; color: var(--muted); font-size: 14px; }
  .panel input[type=text] { width: 100%; padding: 12px 14px; font: inherit; font-size: 16px; color: var(--fg); background: var(--card); border: 1px solid var(--line); border-radius: 10px; outline: none; }
  .panel input[type=text]:focus { border-color: var(--fg); }
  .row { display: flex; justify-content: flex-end; gap: 8px; margin-top: 16px; }
  /* Board: drei Spalten nebeneinander, Stil angelehnt an iOS Health (Label, große Zahl, gruppierte Liste) */
  #boardOv .panel { max-width: 1120px; height: min(86vh, 860px); padding: 18px 22px 20px; border-radius: 28px; }
  .bhead { display: grid; grid-template-columns: 1fr auto 1fr; align-items: center; margin-bottom: 12px; }
  .bhr { display: flex; align-items: center; gap: 12px; justify-self: end; }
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
    /* Spalten stehen untereinander → Pfeile zeigen nach oben/unten */
    .arrow svg { transform: rotate(90deg); }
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
  .info.keys::after { top: auto; bottom: calc(100% + 8px); font-family: inherit; }
  @media (pointer: coarse) { .info.keys { display: none; } }
  .statSub.warn { color: #e0705c; }
  .group { flex: 0 1 auto; min-height: 56px; overflow-y: auto; background: var(--tint); border-radius: 20px; padding-left: 16px; }
  .rowi { position: relative; display: flex; flex-wrap: wrap; align-items: center; gap: 8px; padding: 12px 10px 12px 0; border-bottom: 1px solid var(--line); cursor: grab; }
  /* Griff zum Ziehen erscheint beim Drüberfahren */
  .rowi[draggable=true]::before { content: "⠿"; position: absolute; left: -13px; top: 50%; transform: translateY(-50%); font-size: 13px; color: var(--muted); opacity: 0; transition: opacity .12s; }
  .rowi[draggable=true]:hover::before { opacity: 1; }
  /* per Tastatur ausgewählte Zeile */
  .rowi.sel { background: var(--tint2); margin-left: -16px; padding-left: 16px; border-radius: 12px; border-bottom-color: transparent; box-shadow: inset 3px 0 0 var(--accent2, var(--fg)); }
  .rowi .t { flex: 1 1 120px; font-size: 16px; overflow-wrap: anywhere; }
  .rowi.focus .t { font-weight: 600; }
  .rowi.pick { cursor: pointer; }
  .rowi.dragging { opacity: .35; }
  .rowi .tag { display: inline-block; vertical-align: 2px; margin-left: 6px; font-size: 10px; font-weight: 600; letter-spacing: .08em; padding: 2px 8px; border-radius: 999px; background: var(--fg); color: var(--bg); }
  .rowi .ra { display: flex; align-items: center; gap: 6px; margin-left: auto; flex: none; }
  .arrow { width: 34px; height: 34px; border-radius: 50%; background: var(--tint2); display: grid; place-items: center; flex: none; }
  .arrow svg { width: 16px; height: 16px; pointer-events: none; }
  .arrow:hover { box-shadow: inset 0 0 0 1px var(--fg); }
  .mini { flex: none; padding: 6px 12px; border-radius: 999px; background: var(--tint2); font-size: 14px; white-space: nowrap; }
  .mini:hover { box-shadow: inset 0 0 0 1px var(--fg); }
  .mini.muted { background: none; color: var(--muted); padding: 6px 8px; }
  .mini.muted:hover { color: var(--fg); box-shadow: none; }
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
  body[data-accent] :is(#done, .mini:not(.muted), #undoBtn) { background: var(--accent); color: var(--accent-fg); border-color: transparent; }
  body[data-accent] :is(#boardBtn, #settingsBtn, .round, #next, .tround:not(.ghost)) { background: var(--accent2); color: var(--accent2-fg); border-color: transparent; }
  body[data-accent] .seg button.active { background: var(--accent2); color: var(--accent2-fg); }
  body[data-accent] .posgrid button.active::after { background: var(--accent2); }
  body[data-accent] .themeTile.active .sw { box-shadow: inset 0 0 0 1px rgba(128,128,128,.25), 0 0 0 2px var(--panel), 0 0 0 4px var(--accent2); }
  body[data-accent] .switch:checked { background: var(--accent2); }
  body[data-accent] .switch:checked::after { background: #fff; }
  body[data-accent] .rowi .tag { background: var(--accent2); color: var(--accent2-fg); }
  body[data-accent] #pause span { background: var(--accent2); }
  body[data-accent] .acts button.danger { color: var(--danger); }
  body[data-accent] #toast { background: var(--panel); color: var(--fg); box-shadow: 0 8px 30px rgba(0,0,0,.25); }
  body[data-accent] .panel input[type=text] { background: var(--tint); }
  body[data-accent] input[type=range] { accent-color: var(--accent2); }
  /* ===== Theme „anksbanks“: Mint, Lavendel, Limette – wie eine verspielte Tastatur ===== */
  body[data-theme=anksbanks] { --key: #f7f6fa; --lav: #cbb6ee; --lav-d: #8f6fcf; --lime: #e1e65a; --keyshadow: 0 3px 0 rgba(70,60,100,.18); }
  body[data-theme=anksbanks] .panel { background: #e3f5ef; border-color: rgba(70,60,100,.12); box-shadow: 0 24px 60px rgba(70,60,100,.22); }
  body[data-theme=anksbanks] .overlay { background: rgba(60,80,75,.25); }
  /* Knöpfe als Tastenkappen */
  body[data-theme=anksbanks] :is(.pill, .mini, .arrow, .round, #done, #next, #settingsBtn, .acts button) {
    background: var(--key); border: 0; box-shadow: var(--keyshadow); transition: transform .06s, box-shadow .06s;
  }
  body[data-theme=anksbanks] :is(.pill, .mini, .arrow, .round, #done, #next, #settingsBtn, .acts button):active {
    transform: translateY(2px); box-shadow: 0 1px 0 rgba(70,60,100,.18);
  }
  body[data-theme=anksbanks] :is(#done, .mini:not(.muted)) { background: var(--lime); color: #3b3550; }
  body[data-theme=anksbanks] #add { width: 38px; height: 38px; background: var(--key); color: #3b3550; }
  body[data-theme=anksbanks] #timer { background: #ffffff8c; }
  body[data-theme=anksbanks] .tround:not(.ghost) { background: var(--lav); color: #3b3550; box-shadow: var(--keyshadow); }
  body[data-theme=anksbanks] .tround:not(.ghost):active { transform: translateY(2px); box-shadow: 0 1px 0 rgba(70,60,100,.18); }
  body[data-theme=anksbanks] :is(#boardBtn, #settingsBtn, .round, #next) { background: var(--lav); color: #3b3550; }
  body[data-theme=anksbanks] .mini.muted { background: none; box-shadow: none; }
  body[data-theme=anksbanks] .card { background: #ffffffb3; }
  body[data-theme=anksbanks] :is(.seg, .posgrid, .num input) { background: rgba(59,53,80,.07); border-color: transparent; }
  body[data-theme=anksbanks] .seg button.active { background: var(--lav); color: #3b3550; box-shadow: var(--keyshadow); }
  body[data-theme=anksbanks] .posgrid button.active::after { background: var(--lav-d); }
  body[data-theme=anksbanks] .switch:checked { background: var(--lav-d); }
  body[data-theme=anksbanks] .group:not(.isEmpty) { background: #ffffffcc; }
  body[data-theme=anksbanks] .rowi .tag { background: var(--lav-d); color: #fff; }
  body[data-theme=anksbanks] .acts button.danger { color: #c4513e; }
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
  .acts { display: flex; flex-wrap: wrap; gap: 8px; padding: 0 12px 14px 0; border-bottom: 1px solid var(--line); }
  .acts button { padding: 7px 14px; border-radius: 999px; border: 1px solid var(--line); font-size: 14px; }
  .acts button:hover { border-color: var(--fg); }
  .acts button.danger { color: #e0705c; }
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
  .secT { font-size: 12px; font-weight: 600; text-transform: uppercase; letter-spacing: .12em; color: var(--muted); margin: 0 4px 8px; }
  .card { background: var(--tint, var(--card)); border-radius: 16px; padding: 0 16px; }
  .card > * + * { border-top: 1px solid var(--line); }
  .field { padding: 14px 0 16px; }
  .fl { display: flex; align-items: baseline; justify-content: space-between; gap: 12px; font-size: 14px; margin-bottom: 12px; }
  .fl output, .flsub { color: var(--muted); font-size: 13px; font-variant-numeric: tabular-nums; text-align: right; }
  .line { display: flex; align-items: center; justify-content: space-between; gap: 12px; min-height: 52px; padding: 8px 0; font-size: 15px; cursor: pointer; }
  .note { font-size: 13px; color: var(--muted); margin: 8px 4px 0; line-height: 1.45; }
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
  .seg2 { display: grid; grid-template-columns: 1fr 1fr; }
  .num { display: inline-flex; align-items: center; gap: 8px; color: var(--muted); font-size: 14px; }
  .num input { width: 64px; padding: 7px 8px; font: inherit; font-size: 15px; text-align: center; color: var(--fg); background: var(--bg); border: 1px solid var(--line); border-radius: 9px; }
  input[type=range] { width: 100%; margin: 0; accent-color: var(--fg); }
  /* Position: Mini-Bildschirm mit 9 Feldern */
  .posgroups { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
  .posgrid { display: grid; grid-template: repeat(3, 1fr) / repeat(3, 1fr); gap: 3px; aspect-ratio: 16 / 10; padding: 5px; border-radius: 10px; background: var(--bg); border: 1px solid var(--line); }
  .posgrid button { border-radius: 6px; display: grid; place-items: center; min-height: 0; }
  .posgrid button::after { content: ""; width: 5px; height: 5px; border-radius: 50%; background: var(--muted); opacity: .5; transition: width .15s; }
  .posgrid button:hover { background: var(--tint, var(--card)); }
  .posgrid button.active::after { width: 55%; height: 6px; border-radius: 3px; opacity: 1; background: var(--fg); }
  /* ===== Smartphone / iPhone ===== */
  @media (max-width: 600px) {
    /* Uhr und Aufgabe immer in der Mitte, nur oben/mitte/unten zählt (Positionen links/rechts werden in JS auf die Mitte gelegt) */
    #stage { padding: calc(64px + env(safe-area-inset-top)) 16px calc(96px + env(safe-area-inset-bottom));
             grid-template-columns: 0 minmax(0, 1fr) 0; }
    .cell > #clock:not([hidden]) + #current { margin-top: 40px; }
    #current { max-width: 100%; }
    .pill { padding: 12px 20px; }
    #add { width: 42px; height: 42px; }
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
    .mini { padding: 8px 14px; }
    .arrow { width: 38px; height: 38px; }
  }
  @media (max-width: 760px) { .statSub { min-height: 0; } .group { overflow: visible; flex: none; } .board { align-content: start; grid-auto-rows: max-content; } .col { min-height: auto; flex: none; } }
  @media (max-width: 600px) { #setOv .phead { top: -20px; margin: -20px -16px 0; padding: 20px 16px 8px; } }
</style>
</head>
<body>

  <main id="stage"></main>

  <!-- werden per JS in die gewählte Zelle gesetzt -->
  <div id="clock">
    <div id="time">--:--</div>
    <div id="date"></div>
  </div>
  <div id="current">
    <div class="label" id="taskLabel">Jetzt</div>
    <div id="taskRow">
      <div id="task"></div>
    </div>
    <!-- Knopfgruppe: Erledigt · + · Board · Einstellungen (Position in den Einstellungen wählbar) -->
    <div id="actionsHome"><div id="actions">
      <button id="done" hidden>✓ Erledigt</button><button id="next" class="ghost" hidden>Nächste Aufgabe →</button>
      <button class="pill" id="add" title="Neue Aufgabe (oder einfach lostippen)" aria-label="Neue Aufgabe">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 4v16M4 12h16"/></svg>
      </button>
      <button class="pill" id="boardBtn" title="Alle Aufgaben: Current, Backlog, Later">Board</button>
      <button id="settingsBtn" title="Einstellungen" aria-label="Einstellungen">
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>
      </button>
    </div></div>
    <div><div id="pause" hidden><span></span></div></div>
    <!-- Timer: eigene, ruhige Kapsel mit Abstand zur Aufgabe -->
    <div id="timerWrap" hidden>
      <div id="timer">
        <span id="tMode">Fokus</span>
        <span id="tTime">25:00</span>
        <button type="button" class="tround" id="tStart"></button>
        <button type="button" class="tround ghost" id="tReset" title="Zurücksetzen" aria-label="Timer zurücksetzen" hidden>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12a8 8 0 1 0 2.4-5.7"/><path d="M4 4v4h4"/></svg>
        </button>
      </div>
      <div id="tInfo" hidden></div>
    </div>
  </div>



  <!-- Neue Aufgabe -->
  <div class="overlay" id="addOv">
    <form class="panel" id="addForm">
      <div class="phead"><button type="button" class="xbtn" data-close aria-label="Schließen" title="Schließen (Esc)"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M7 7l10 10M17 7L7 17"/></svg></button><h2>Neue Aufgabe</h2></div>
      <p class="hint" id="addHint">Landet im Backlog.</p>
      <input type="text" id="addInput" placeholder="Was steht an?" autocomplete="off" maxlength="200">
      <div class="row">
        <button type="submit" class="pill">Hinzufügen</button>
      </div>
    </form>
  </div>

  <!-- Kanban-Board -->
  <div class="overlay" id="boardOv">
    <div class="panel">
      <header class="bhead">
        <span></span>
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
          <div class="stat"><div class="statLabel">Current<button type="button" class="info" id="info-now" aria-label="Info zu Current">i</button></div><div class="statNum"><span id="num-now"></span><small id="unit-now"></small></div><div class="statSub" id="sub-now"></div></div>
          <div class="group" id="list-now"></div>
        </section>
        <section class="col" data-col="backlog">
          <div class="stat"><div class="statLabel">Backlog<button type="button" class="info" id="info-backlog" aria-label="Info zu Backlog">i</button></div><div class="statNum"><span id="num-backlog"></span><small id="unit-backlog"></small></div><div class="statSub" id="sub-backlog"></div></div>
          <div class="group" id="list-backlog"></div>
        </section>
        <section class="col" data-col="later">
          <div class="stat"><div class="statLabel">Later<button type="button" class="info" id="info-later" aria-label="Info zu Later">i</button></div><div class="statNum"><span id="num-later"></span><small id="unit-later"></small></div><div class="statSub" id="sub-later"></div></div>
          <div class="group" id="list-later"></div>
        </section>
      </div>
      <div class="bfoot"><button type="button" class="info keys" id="keysInfo" aria-label="Tastenkürzel" data-tip="↑ ↓ ← →  auswählen
⇧ + Pfeil  verschieben
E  erledigen · F  als Fokus
Entf  löschen · N  neue Aufgabe
Ziehen mit der Maus geht auch.">⌨</button><button type="button" id="clearAll" hidden>Backlog leeren</button></div>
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
        <div class="secT">Uhr &amp; Aufgabe</div>
        <div class="card">
          <label class="line"><span>Uhr und Datum anzeigen</span><input type="checkbox" class="switch" id="showClock"></label>
          <div class="field" data-dep="clock"><div class="fl">Größe der Uhr <output id="clockVal"></output></div><input type="range" id="clockSize" min="0.5" max="1.6" step="0.05"></div>
          <div class="field"><div class="fl">Größe der Aufgabe <output id="taskVal"></output></div><input type="range" id="taskSize" min="0.6" max="2.5" step="0.05"></div>
        </div>
      </section>
      <section class="sec">
        <div class="secT">Timer (Pomodoro)</div>
        <div class="card">
          <label class="line"><span>Timer unter der Aufgabe anzeigen</span><input type="checkbox" class="switch" id="timerOn"></label>
          <label class="line" data-dep="timer"><span>Fokus</span><span class="num"><input type="number" id="focusMin" min="1" max="120" inputmode="numeric"> Min.</span></label>
          <label class="line" data-dep="timer"><span>Pause</span><span class="num"><input type="number" id="breakMin" min="1" max="60" inputmode="numeric"> Min.</span></label>
        </div>
        <p class="note">Nach der Fokuszeit ertönt ein kurzes Signal und die Pause ist bereit – starten tust du sie selbst.</p>
      </section>
      <section class="sec">
        <div class="secT">Anordnung</div>
        <div class="card">
          <div class="field"><div class="fl">Knöpfe <span class="flsub">Erledigt · + · Board · Einstellungen</span></div><div class="seg seg2" id="btnPos"></div></div>
          <div class="field"><div class="posgroups">
            <div data-dep="clock"><div class="fl">Uhr</div><div class="posgrid" id="posClock"></div></div>
            <div><div class="fl">Aufgabe</div><div class="posgrid" id="posTask"></div></div>
          </div></div>
        </div>
        <p class="note mobileOnly">Auf dem Handy stehen Uhr und Aufgabe immer mittig – hier zählt nur oben, mitte oder unten.</p>
      </section>
    </div>
  </div>

  <!-- Rückgängig -->
  <div id="toast" role="status"><span id="toastMsg"></span><button type="button" id="undoBtn">Rückgängig</button></div>

<script>
const KEY = 'startpage-v1';
const COLORS = ['#1f2a30', '#111111', '#2b2d42', '#3a2e39', '#2f3e2f', '#5b3a29', '#f3f1ea', '#e9e4d8', '#dfe7ec', '#f6e7e1', '#e3ecdf'];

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
let state = Object.assign({ now: [], backlog: [], later: [], doneText: null, timerOn: true, focusMin: 25, breakMin: 5, theme: 'anksbanks', btnPos: 'task', bg: COLORS[0], lastDay: null, font: 'Standard', clock: 1, taskSize: 1, showClock: true, posClock: null, posTask: null }, load());
// ältere Version hatte eine gemeinsame Position 'pos'
if (!state.posClock) state.posClock = state.pos || 'mm';
if (!state.posTask) state.posTask = state.pos || 'mm';
delete state.pos;
// ältere Version hatte nur eine einzelne aktuelle Aufgabe 'current'
if (state.current && !state.now.includes(state.current)) state.now.unshift(state.current);
delete state.current;
// Version 2: anksbanks wird Standard – auch für bereits gespeicherte Daten einmalig umstellen
if ((state.v || 0) < 2) { state.theme = 'anksbanks'; state.v = 2; }
state.timer = Object.assign({ mode: 'focus', running: false, endsAt: 0, left: null, task: null }, state.timer);
function save() { try { localStorage.setItem(KEY, JSON.stringify(state)); } catch {} }

const $ = id => document.getElementById(id);
const today = () => new Date().toLocaleDateString('sv-SE'); // YYYY-MM-DD

/* ---------- Uhr ---------- */
function tick() {
  const d = new Date();
  $('time').textContent = d.toLocaleTimeString('de-DE', { hour: '2-digit', minute: '2-digit' });
  $('date').textContent = d.toLocaleDateString('de-DE', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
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
  if (!THEMES[state.theme]) state.theme = 'anksbanks';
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

/* ---------- Schrift & Uhrgröße ---------- */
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
function applyClock(v) {
  document.documentElement.style.setProperty('--clock', v);
  $('clockSize').value = v; $('clockVal').textContent = Math.round(v * 100) + ' %';
}
$('clockSize').oninput = e => { state.clock = +e.target.value; save(); applyClock(state.clock); };
function applyTaskSize(v) {
  document.documentElement.style.setProperty('--taskScale', v);
  $('taskSize').value = v; $('taskVal').textContent = Math.round(v * 100) + ' %';
}
$('taskSize').oninput = e => { state.taskSize = +e.target.value; save(); applyTaskSize(state.taskSize); };

/* ---------- Uhr an/aus ---------- */
function applyShowClock(on) {
  $('clock').hidden = !on;
  $('showClock').checked = on;
  document.querySelectorAll('[data-dep=clock]').forEach(el => el.classList.toggle('off', !on));
}
$('showClock').onchange = e => { state.showClock = e.target.checked; save(); applyShowClock(state.showClock); };

/* ---------- Position: Uhr und Aufgabe getrennt im 3×3-Raster ---------- */
const V_NAME = { t: 'oben', m: 'mitte', b: 'unten' }, H_NAME = { l: 'links', m: 'mitte', r: 'rechts' };
const valid = p => /^[tmb][lmr]$/.test(p) ? p : 'mm';
const cells = {};
'tmb'.split('').forEach(v => 'lmr'.split('').forEach(h => {
  const c = document.createElement('div');
  c.className = 'cell'; c.dataset.v = v; c.dataset.h = h;
  $('stage').appendChild(c); cells[v + h] = c;
}));
const narrow = matchMedia('(max-width: 600px)');
const touch = matchMedia('(pointer: coarse)').matches;
function applyPos() {
  state.posClock = valid(state.posClock); state.posTask = valid(state.posTask);
  // Auf dem Handy nur oben/mitte/unten – horizontal immer mittig
  const cell = p => cells[narrow.matches ? p[0] + 'm' : p];
  // Reihenfolge: Uhr zuerst, damit sie bei gleicher Zelle über der Aufgabe steht
  cell(state.posClock).prepend($('clock'));
  cell(state.posTask).appendChild($('current'));
  ['Clock', 'Task'].forEach(k => document.querySelectorAll(`#pos${k} button`)
    .forEach(el => el.classList.toggle('active', el.dataset.p === state['pos' + k])));
}
['Clock', 'Task'].forEach(k => 'tmb'.split('').forEach(v => 'lmr'.split('').forEach(h => {
  const b = document.createElement('button');
  b.type = 'button'; b.dataset.p = v + h; b.title = `${V_NAME[v]} ${H_NAME[h]}`; b.setAttribute('aria-label', `${k === 'Clock' ? 'Uhr' : 'Aufgabe'} ${b.title}`);
  b.onclick = () => { state['pos' + k] = v + h; save(); applyPos(); };
  $('pos' + k).appendChild(b);
})));
narrow.addEventListener('change', applyPos);

/* ---------- Position der Knopfgruppe ---------- */
const BTN_POS = { task: 'Unter der Aufgabe', dock: 'Unten mittig', tr: 'Oben rechts', br: 'Unten rechts' };
function applyBtnPos() {
  if (!BTN_POS[state.btnPos]) state.btnPos = 'task';
  document.body.dataset.btnpos = state.btnPos;
  // unter der Aufgabe: Gruppe wandert mit der Aufgabe; sonst schwebt sie fest am Rand
  (state.btnPos === 'task' ? $('actionsHome') : document.body).appendChild($('actions'));
  document.querySelectorAll('#btnPos button').forEach(b => b.classList.toggle('active', b.dataset.p === state.btnPos));
}
Object.entries(BTN_POS).forEach(([id, name]) => {
  const b = document.createElement('button'); b.type = 'button'; b.textContent = name; b.dataset.p = id;
  b.onclick = () => { state.btnPos = id; save(); applyBtnPos(); };
  $('btnPos').appendChild(b);
});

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
    $('taskLabel').textContent = pausing ? 'Innehalten' : 'Aufgabe erledigt';
    t.textContent = state.doneText; t.classList.remove('empty', 'editable'); t.title = '';
    $('done').hidden = true;
    $('next').hidden = pausing || !state.now.length;
    return;
  }
  $('taskLabel').textContent = 'Jetzt';
  if (state.now.length) {
    t.textContent = state.now[0]; t.classList.remove('empty'); t.classList.add('editable');
    t.title = 'Klicken zum Bearbeiten'; $('done').hidden = false;
  } else {
    t.textContent = (state.backlog.length || state.later.length) ? 'Nichts im Fokus – öffne das Board und hol dir eine Aufgabe.' : 'Nichts zu tun. Tipp einfach los, um eine Aufgabe zu notieren.';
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
  state.doneText = state.now.shift(); resetTimer(); save();
  pausing = true;
  const bar = $('pause'); bar.hidden = false;
  bar.classList.remove('run'); void bar.offsetWidth; bar.classList.add('run');
  render();
  pauseTimer = setTimeout(() => { stopPause(); render(); }, PAUSE_MS);
}

/* ---------- Rückgängig: vor jeder Lösch-/Erledigt-Aktion Stand merken ---------- */
let undoSnap = null, toastTimer = null;
function undoable(msg) {
  undoSnap = JSON.stringify({ now: state.now, backlog: state.backlog, later: state.later, doneText: state.doneText });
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
  document.title = T().running && show ? `${fmt(remaining())} · ${T().mode === 'focus' ? state.now[0] : 'Pause'}` : 'Startseite';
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
  $('tInfo').hidden = !tAlert;               // nur Hinweise am Phasenende – sonst bleibt es ruhig
  $('tInfo').textContent = tAlert;
}
const ICON_PLAY = '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M8 5.5v13a1 1 0 0 0 1.5.86l10.4-6.5a1 1 0 0 0 0-1.72L9.5 4.64A1 1 0 0 0 8 5.5z"/></svg>';
const ICON_PAUSE = '<svg viewBox="0 0 24 24" fill="currentColor"><rect x="6" y="5" width="4" height="14" rx="1.2"/><rect x="14" y="5" width="4" height="14" rx="1.2"/></svg>';
$('tStart').onclick = () => T().running ? holdTimer() : startTimer();
$('tReset').onclick = () => { resetTimer(); renderTimer(); };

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
  now:     { name: 'Current', sub: 'Höchstens 3. Die oberste steht als Fokus auf der Startseite.',
             empty: 'Noch nichts in Arbeit. Hol dir eine Aufgabe aus dem Backlog mit dem Pfeil ←.' },
  backlog: { name: 'Backlog', sub: 'Alles Neue landet hier. Hol dir von hier, was du angehen willst.',
             empty: 'Leer. Neue Aufgaben: auf der Startseite einfach lostippen oder oben auf + tippen.' },
  later:   { name: 'Later',   sub: 'Was warten kann. Bleibt hier, bis du es zurückholst.',
             empty: 'Leer. Schiebe Aufgaben hierher, die warten können – mit dem Pfeil → im Backlog.' }
};
let openRow = null;     // { col, i } – Zeile mit aufgeklappten Aktionen
let sel = null;         // { col, i } – per Tastatur ausgewählte Zeile
let drag = null;        // { col, i } – gezogene Zeile
let dropIdx = 0;
let warnTimer = null;

function renderBoard() {
  if (sel && !state[sel.col][sel.i]) sel = state[sel.col].length ? { col: sel.col, i: state[sel.col].length - 1 } : null;
  COLS.forEach(renderCol);
  $('clearAll').hidden = !state.backlog.length;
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
    row.className = 'rowi' + (sel && sel.col === col && sel.i === i ? ' sel' : ''); row.draggable = !touch;   // Touch: kein Ziehen (stört beim Scrollen), dafür Pfeile
    const span = document.createElement('span'); span.className = 't'; span.textContent = text;
    row.appendChild(span);
    const isFocus = col === 'now' && i === 0 && !state.doneText;
    if (isFocus) {
      row.classList.add('focus');
      const tag = document.createElement('span'); tag.className = 'tag'; tag.textContent = 'FOKUS';
      tag.title = 'Steht auf der Startseite';
      span.append(" ", tag);
    }
    // Aktionen: Erledigt (nur Current), Pfeile = eine Spalte nach links/rechts, Mehr
    const ra = document.createElement('span'); ra.className = 'ra';
    if (col === 'now') ra.appendChild(miniBtn('✓ Erledigt', () => completeAt(i)));
    const ci = COLS.indexOf(col), left = COLS[ci - 1], right = COLS[ci + 1];
    if (left) ra.appendChild(arrowBtn('left', left === 'now' && state.now.length >= MAX_NOW
      ? 'Nach Current (voll – erst eine erledigen)' : 'Nach ' + COL[left].name, () => moveTo(col, i, left)));
    if (right) ra.appendChild(arrowBtn('right', 'Nach ' + COL[right].name, () => moveTo(col, i, right)));
    const isOpen = openRow && openRow.col === col && openRow.i === i;
    const more = miniBtn(isOpen ? 'Weniger' : 'Mehr', () => { openRow = isOpen ? null : { col, i }; renderBoard(); });
    more.classList.add('muted'); ra.appendChild(more); row.appendChild(ra);

    row.addEventListener('dragstart', e => {
      drag = { col, i }; openRow = null;
      e.dataTransfer.effectAllowed = 'move'; e.dataTransfer.setData('text/plain', text);
      setTimeout(() => row.classList.add('dragging'), 0);
    });
    row.addEventListener('dragend', () => { drag = null; clearDrop(); renderBoard(); });
    list.appendChild(row);

    if (isOpen) {   // Aktionen wie ein kleines Aktionsblatt unter der Zeile
      const acts = document.createElement('div'); acts.className = 'acts';
      if (col === 'now' && !isFocus) acts.appendChild(pillBtn('Als Fokus setzen', () => setFocus(i)));
      // Sprung über zwei Spalten (Current ↔ Later), den die Pfeile nicht in einem Schritt schaffen
      if (col === 'now') acts.appendChild(pillBtn('Direkt nach Later', () => moveTo(col, i, 'later')));
      if (col === 'later') acts.appendChild(pillBtn('Direkt nach Current', () => moveTo(col, i, 'now')));
      acts.appendChild(pillBtn('Löschen', () => {
        undoable(`„${text}“ gelöscht`);
        state[col].splice(i, 1); openRow = null; save(); render();
      }, 'danger'));
      list.appendChild(acts);
    }
  });
}
function miniBtn(txt, fn, title) {
  const b = document.createElement('button'); b.type = 'button'; b.className = 'mini';
  b.textContent = txt; b.onclick = fn; if (title) b.title = title; return b;
}
function arrowBtn(dir, title, fn) {
  const b = document.createElement('button'); b.type = 'button'; b.className = 'arrow';
  b.title = title; b.setAttribute('aria-label', title); b.onclick = fn;
  b.innerHTML = dir === 'left'
    ? '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 12H5M11 6l-6 6 6 6"/></svg>'
    : '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14M13 6l6 6-6 6"/></svg>';
  return b;
}
function pillBtn(txt, fn, cls) {
  const b = document.createElement('button'); b.type = 'button'; b.textContent = txt; b.onclick = fn;
  if (cls) b.className = cls; return b;
}
function warn(msg) {
  clearTimeout(warnTimer);
  $('sub-now').textContent = msg; $('sub-now').classList.add('warn');
  warnTimer = setTimeout(() => { warnTimer = null; renderBoard(); }, 2500);
}
function canAdd(to, from) { return !(to === 'now' && from !== 'now' && state.now.length >= MAX_NOW); }
function moveTo(from, i, to, at) {
  if (!canAdd(to, from)) { warn('Current ist voll – erst eine erledigen oder verschieben.'); return false; }
  const [item] = state[from].splice(i, 1);
  state[to].splice(at ?? state[to].length, 0, item);
  openRow = null; save(); render(); return true;
}
function completeAt(i) {
  if (i === 0 && !state.doneText) { finishTask(); return; }   // Fokus erledigt → Startseite hält inne
  undoable(`„${state.now[i]}“ erledigt`);
  state.now.splice(i, 1); save(); render();
}
function setFocus(i) {
  const [t] = state.now.splice(i, 1);
  state.now.unshift(t);
  state.doneText = null;                   // bewusst gewählt → Erledigt-Anzeige weg
  openRow = null; save(); render();
}

/* Ziehen: innerhalb einer Spalte sortieren oder in eine andere Spalte verschieben */
function clearDrop() {
  document.querySelectorAll('.dropline').forEach(el => el.remove());
  document.querySelectorAll('.col').forEach(c => c.classList.remove('over', 'reject'));
}
document.querySelectorAll('.col').forEach(colEl => {
  const col = colEl.dataset.col, list = $('list-' + col);
  colEl.addEventListener('dragover', e => {
    if (!drag) return;
    e.preventDefault();
    if (!canAdd(col, drag.col)) { e.dataTransfer.dropEffect = 'none'; colEl.classList.add('reject'); return; }
    colEl.classList.add('over');
    const rows = [...list.querySelectorAll('.rowi:not(.dragging)')];
    dropIdx = rows.findIndex(r => { const b = r.getBoundingClientRect(); return e.clientY < b.top + b.height / 2; });
    if (dropIdx === -1) dropIdx = rows.length;
    let line = list.querySelector('.dropline');
    if (!line) { line = document.createElement('div'); line.className = 'dropline'; }
    if (rows[dropIdx]) list.insertBefore(line, rows[dropIdx]); else list.appendChild(line);
  });
  colEl.addEventListener('dragleave', e => {
    if (!colEl.contains(e.relatedTarget)) { colEl.classList.remove('over', 'reject'); list.querySelector('.dropline')?.remove(); }
  });
  colEl.addEventListener('drop', e => {
    e.preventDefault();
    if (!drag) return;
    const d = drag; drag = null; clearDrop();
    moveTo(d.col, d.i, col, dropIdx);
  });
});

$('boardAdd').onclick = () => { close('boardOv'); openAdd(); };
$('boardOv').addEventListener('mousedown', e => { if (sel && !e.target.closest('.info')) { sel = null; document.querySelector('.rowi.sel')?.classList.remove('sel'); } });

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
  if (k === 'Delete' || k === 'Backspace') {
    undoable(`„${list[i]}“ gelöscht`);
    list.splice(i, 1); openRow = null; save(); render(); return true;
  }
  return false;
}
function openBoard(hint) {
  $('boardHint').textContent = hint || '';
  openRow = null; sel = null;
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
  if (e.key === 'Escape') { document.querySelectorAll('.overlay.open').forEach(o => close(o.id)); return; }
  if ($('boardOv').classList.contains('open') && !$('addOv').classList.contains('open') && boardKey(e)) { e.preventDefault(); return; }
  // Einfach lostippen: jede Buchstaben-/Zahlentaste öffnet die Eingabe mit diesem Zeichen
  if (e.key.length === 1 && e.key !== ' ' && !document.querySelector('.overlay.open') && !e.ctrlKey && !e.metaKey && !e.altKey) {
    e.preventDefault(); openAdd(e.key);
  }
});

const ADD_HINT = matchMedia('(pointer: coarse)').matches
  ? 'Landet im Backlog. Nach „Hinzufügen“ kannst du gleich die nächste eintippen.'
  : 'Landet im Backlog. Enter = nächste, Esc = schließen.';
function openAdd(first) {
  const inp = $('addInput');
  inp.value = typeof first === 'string' ? first : '';
  $('addHint').textContent = ADD_HINT;
  open('addOv');
  inp.focus(); inp.setSelectionRange(inp.value.length, inp.value.length);
}
$('add').onclick = () => openAdd();
$('addForm').onsubmit = e => {
  e.preventDefault();
  const v = $('addInput').value.trim();
  if (!v) { close('addOv'); return; }      // leeres Enter = fertig
  state.backlog.push(v); save(); render();
  $('addInput').value = '';                // offen lassen für den nächsten Gedanken
  $('addHint').textContent = `✓ „${v}“ notiert. Weiter tippen oder Esc.`;
};
$('boardBtn').onclick = () => openBoard();
$('settingsBtn').onclick = () => open('setOv');
$('done').onclick = finishTask;   // danach rückt die nächste in Current in den Fokus
$('clearAll').onclick = () => {
  if (!state.backlog.length) return;
  undoable(`Backlog geleert (${state.backlog.length})`);
  state.backlog = []; save(); render();
};

/* ---------- Start ---------- */
applyTheme();
applyFont(state.font);
applyClock(state.clock);
applyTaskSize(state.taskSize);
applyTimerSettings();
applyShowClock(state.showClock);
applyPos();
applyBtnPos();
render();
tick();
setInterval(tick, 1000);
</script>
</body>
</html>
```
