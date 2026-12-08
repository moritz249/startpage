// Mono – Prüfungen für Gestaltung und Barrierefreiheit
// Ausführen: App öffnen (lokal oder online), Konsole öffnen, diese Datei komplett einfügen.
// Ändert nichts dauerhaft: Aufgaben, Theme und Sprache werden am Ende wiederhergestellt.
// Ergebnis: Tabelle mit ok / FEHLER je Testfall.
(async () => {
  const results = [];
  const check = (name, ok, info = '') => results.push({ Test: name, Ergebnis: ok ? 'ok' : 'FEHLER', Info: info });

  // ---- Hilfen: Farben und Kontrast (WCAG 2.2: 4,5 für normalen Text) ----
  const px = document.createElement('canvas'); px.width = px.height = 1; const ctx = px.getContext('2d');
  const rgb = s => { ctx.clearRect(0, 0, 1, 1); ctx.fillStyle = '#f0f'; ctx.fillStyle = s; ctx.fillRect(0, 0, 1, 1); return [...ctx.getImageData(0, 0, 1, 1).data]; };
  const lum = ([r, g, b]) => { const f = v => (v /= 255) <= .03928 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4; return .2126 * f(r) + .7152 * f(g) + .0722 * f(b); };
  const ratio = (a, b) => { const A = lum(a), B = lum(b); return (Math.max(A, B) + .05) / (Math.min(A, B) + .05); };
  const mix = (fg, bg) => { const a = fg[3] / 255; return [0, 1, 2].map(i => Math.round(fg[i] * a + bg[i] * (1 - a))); };
  const contrast = (el, base) => {
    const layers = []; let n = el;
    while (n && n !== document.body) { const c = rgb(getComputedStyle(n).backgroundColor); if (c[3] > 0) layers.push(c); if (c[3] === 255) break; n = n.parentElement; }
    let bg = base; if (layers.length && layers.at(-1)[3] === 255) bg = layers.pop().slice(0, 3);
    for (const l of layers.reverse()) bg = mix(l, bg);
    return ratio(mix(rgb(getComputedStyle(el).color), bg), bg);
  };

  // ---- Zustand sichern, Übergänge abschalten ----
  const backup = JSON.stringify(state);
  const noAnim = document.createElement('style');
  noAnim.textContent = '*,*::before,*::after{transition:none!important;animation:none!important}';
  document.head.append(noAnim);
  const tick = () => new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r)));

  try {
    // Testdaten: zwei Aufgaben in Jetzt, eine in Als Nächstes
    state.now = ['Angebot für Kunde schreiben', 'Rechnung prüfen']; state.backlog = ['Steuer vorbereiten']; state.doneText = null;
    render?.();

    // TC1–TC3 je Theme (jede helle und dunkle Fassung): Lesbarkeit, gleiche Schriftstärke, genau ein farbiger nächster Schritt
    const useTheme = id => { const tile = famOf(id), t = TILES[tile]; state.theme = tile;
      const pair = t.styles ? Object.entries(t.styles).find(([, p]) => p.light === id || p.dark === id) : [null, t];
      if (t.styles) state.variants[tile] = pair[0]; state.mode = pair[1].light === id ? 'light' : 'dark'; };
    for (const key of Object.keys(THEMES)) {
      useTheme(key); applyTheme(); updateStep(); await tick();
      check(`TC0 Theme aktiv – ${key}`, document.body.dataset.theme === key, document.body.dataset.theme);
      // tatsächlich angezeigter Hintergrund (Papier folgt z. B. dem Dunkelmodus); Glut: mittlere Verlaufsfarbe
      const shown = [document.body, document.documentElement].map(e => rgb(getComputedStyle(e).backgroundColor)).find(c => c[3] === 255);
      const base = getComputedStyle(document.body).backgroundImage.includes('linear-gradient(180deg') ? rgb(key === 'glutHell' ? '#fbd3b8' : '#9e2a10').slice(0, 3) : (shown || rgb(getComputedStyle(document.documentElement).getPropertyValue('--bg').trim())).slice(0, 3);
      for (const sel of ['#done', '#add', '#boardBtn', '#upNext small', '#upNextT']) {
        const el = document.querySelector(sel); if (!el?.offsetParent) continue;
        const r = contrast(el, base);
        check(`TC1 Kontrast ${sel} – ${key}`, r >= 4.5, r.toFixed(1));
      }
      const wa = getComputedStyle($('add')).fontWeight, wb = getComputedStyle($('boardBtn')).fontWeight;
      check(`TC2 Neue Aufgabe und Board gleich stark – ${key}`, $('add').classList.contains('isStep') || wa === wb, `${wa} / ${wb}`);
      check(`TC3 genau ein nächster Schritt – ${key}`, document.querySelectorAll('#stage .isStep').length === 1, String(document.querySelectorAll('#stage .isStep').length));
      // TC20 Schmal (iPhone): Tabs unten und Aa-Knopf gut lesbar
      for (const sel of ['#tabStart', '#tabBoard', '#tabOpt', '#sizeBtn']) {
        const el = $(sel.slice(1)); if (!el?.offsetParent) continue;
        const r = contrast(el, base);
        check(`TC20 Kontrast ${sel} – ${key}`, r >= 4.5, r.toFixed(1));
      }
    }

    // TC15 Jedes Theme hat eine helle und eine dunkle Fassung
    const noPair = Object.keys(TILES).filter(t => pairsOf(t).some(p => !THEMES[p.light] || !THEMES[p.dark] || isDarkTheme(p.light) || !isDarkTheme(p.dark)));
    check('TC15 jedes Theme hell und dunkel', noPair.length === 0, noPair.join(', '));
    useTheme('papier'); applyTheme();

    // TC16 Jetzt fasst 3; eine vierte schiebt die letzte nach „Als Nächstes“, Rangfolge 1–3 im Board
    state.now = ['A1', 'A2', 'A3']; state.backlog = ['B1']; render(); moveTo('backlog', 0, 'now', 0); hideToast();
    check('TC16 Jetzt max. 3, letzte rückt nach Als Nächstes', JSON.stringify(state.now) === '["B1","A1","A2"]' && state.backlog[0] === 'A3' && [...document.querySelectorAll('#list-now .rank')].map(r => r.textContent).join() === '1,2,3', JSON.stringify([state.now, state.backlog]));

    // TC17 Erledigt → Pause überspringen → die zweite wird Fokus
    finishTask(); const paused = pausing && !$('pauseSkip').hidden; $('pauseSkip').click(); hideToast();
    check('TC17 Pause überspringbar, nächste rückt nach', paused && !pausing && state.now[0] === 'A1' && !state.doneText, state.now.join());
    state.now = ['Angebot für Kunde schreiben', 'Rechnung prüfen']; state.backlog = ['Steuer vorbereiten']; state.history = state.history.filter(h => h.t !== 'B1'); render();

    // TC4 „Danach“ zeigt die zweite Aufgabe aus Jetzt
    check('TC4 Danach = zweite Aufgabe', $('upNextT').textContent === 'Rechnung prüfen' && !$('upNext').hidden, $('upNextT').textContent);

    // TC5 Ohne Aufgabe ist „Neue Aufgabe“ der nächste Schritt
    const keepLater = state.later; state.now = []; state.backlog = []; state.later = []; render?.(); updateStep(); await tick();
    check('TC5 leer → Neue Aufgabe ist farbig', $('add').classList.contains('isStep') && $('upNext').hidden);
    state.later = keepLater; state.now = ['Angebot für Kunde schreiben', 'Rechnung prüfen']; render?.(); updateStep();

    // TC6 Jeder sichtbare Knopf hat einen zugänglichen Namen
    const unnamed = [...document.querySelectorAll('button')].filter(b => b.offsetParent && !(b.getAttribute('aria-label') || b.textContent.trim() || b.title));
    check('TC6 alle Knöpfe benannt', unnamed.length === 0, unnamed.map(b => b.id || b.className).join(', '));

    // TC7 Jeder i-Knopf hat einen Hilfetext und einen Namen
    const infos = [...document.querySelectorAll('.info')];
    const badInfo = infos.filter(b => !b.dataset.tip || !b.getAttribute('aria-label'));
    check('TC7 i-Knöpfe mit Text und Namen', badInfo.length === 0, `${infos.length} Knöpfe, ${badInfo.length} ohne`);

    // TC8 Klick auf i beim Raster-Schalter legt den Schalter nicht um
    const grid = $('gridOn'), before = grid.checked;
    $('gridRow').querySelector('.info').click();
    check('TC8 i neben Schalter schaltet nicht', grid.checked === before);

    // TC9 Deutsch und Englisch haben dieselben Texte
    const de = Object.keys(I18N.de), en = Object.keys(I18N.en);
    const miss = [...de.filter(k => !(k in I18N.en)).map(k => 'en:' + k), ...en.filter(k => !(k in I18N.de)).map(k => 'de:' + k)];
    check('TC9 Wörterbuch vollständig (de/en)', miss.length === 0, miss.slice(0, 8).join(', '));

    // TC10 Tippflächen auf der Startseite mindestens 24 × 24 px (WCAG 2.5.8)
    const small = [...document.querySelectorAll('#stage button, #settingsBtn, #helpBtn, #upNext')].filter(b => b.offsetParent).filter(b => { const r = b.getBoundingClientRect(); return r.width < 24 || r.height < 24; });
    check('TC10 Tippflächen ≥ 24 px', small.length === 0, small.map(b => b.id).join(', '));

    // TC12 Übertragen: packen und entpacken ergibt dieselben Aufgaben
    const packed = await packTasks(), back = await unpackTasks(packed);
    check('TC12 Übertragen per Link verlustfrei', JSON.stringify([back.now, back.backlog, back.later]) === JSON.stringify([state.now, state.backlog, state.later]), packed.length + ' Zeichen');

    // TC13 i-Text bleibt nach Klick nicht stehen: zweiter Klick schließt ihn
    const inf = $('gridRow').querySelector('.info'); inf.classList.remove('tipOpen');
    inf.click(); const opened = inf.classList.contains('tipOpen'); document.body.click();
    check('TC13 i-Text schließt beim Tippen daneben', opened && !inf.classList.contains('tipOpen'));

    // TC14 Notiz: Feld unter der Aufgabe, Symbol im Board, wandert beim Übertragen mit, × löscht
    state.notes = { 'Angebot für Kunde schreiben': 'Preise prüfen\n- Mail' }; render(); await tick();
    const back2 = await unpackTasks(await packTasks());
    const shown = !$('noteT').hidden && $('noteT').value === state.notes['Angebot für Kunde schreiben'] && !!document.querySelector('.rowi .noteI') && JSON.stringify(back2.notes) === JSON.stringify(state.notes);
    $('noteX').click(); await tick();
    check('TC14 Notiz sichtbar, im Board markiert, verlustfrei, × löscht', shown && !state.notes['Angebot für Kunde schreiben'] && !$('noteAdd').hidden);
    hideToast();

    // TC18 Display bleibt an, solange der Timer läuft; Pause gibt es frei (Wake Lock nachgestellt)
    if (canWake) {
      const real = navigator.wakeLock.request, log = [];
      navigator.wakeLock.request = () => { const l = new EventTarget(); l.release = () => { log.push('frei'); l.dispatchEvent(new Event('release')); return Promise.resolve(); }; log.push('an'); return Promise.resolve(l); };
      state.awake = true; syncWake(true); await tick(); syncWake(true); syncWake(false); await tick();
      navigator.wakeLock.request = real;
      check('TC18 Display an während Timer, danach frei', log[0] === 'an' && /^(an,frei,?)+$/.test(log.join()) && !wakeLock, log.join());
    }

    // TC19 Ruhige Ansicht: im Fokus ohne Eingabe nur Aufgabe sichtbar, ohne Fokus nie
    document.body.classList.add('focusing'); document.activeElement?.blur(); zenGo();
    const zenOn = document.body.classList.contains('zen') && getComputedStyle($('actionsHome')).pointerEvents === 'none';
    zenWake(); const zenOff = !document.body.classList.contains('zen');
    document.body.classList.remove('focusing'); zenGo();
    check('TC19 ruhige Ansicht nur im Fokus', zenOn && zenOff && !document.body.classList.contains('zen'));
    clearTimeout(zenTimer); zenTimer = null; renderTimer();

    // TC11 Sprache des Dokuments passt zur Oberfläche
    check('TC11 html lang gesetzt', /^(de|en)/.test(document.documentElement.lang), document.documentElement.lang);
  } finally {
    Object.assign(state, JSON.parse(backup));
    applyTheme(); render?.(); updateStep(); noAnim.remove();
  }
  console.table(results);
  const failed = results.filter(r => r.Ergebnis !== 'ok');
  return `${results.length - failed.length}/${results.length} ok` + (failed.length ? ' – Fehler: ' + failed.map(f => `${f.Test} (${f.Info})`).join('; ') : '');
})();
