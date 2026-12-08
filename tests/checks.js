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
  // Zwei Frames abwarten; im Hintergrund-Tab laufen keine Frames, dann reicht eine kurze Pause
  const tick = () => new Promise(r => { const t = setTimeout(r, 60); requestAnimationFrame(() => requestAnimationFrame(() => { clearTimeout(t); r(); })); });

  try {
    // Testdaten: zwei Aufgaben in Jetzt, eine in Als Nächstes
    state.now = ['Angebot für Kunde schreiben', 'Rechnung prüfen']; state.backlog = ['Steuer vorbereiten']; state.doneText = null;
    render?.();

    // TC1–TC3 je Theme (jede helle und dunkle Fassung): Lesbarkeit, gleiche Schriftstärke, genau ein farbiger nächster Schritt
    const useTheme = id => { const tile = famOf(id), t = TILES[tile]; state.theme = tile;
      const pair = t.styles ? Object.entries(t.styles).find(([, p]) => p.light === id || p.dark === id) : [null, t];
      if (t.styles) state.variants[tile] = pair[0]; (state.looks[tile] ||= {}).mode = pair[1].light === id ? 'light' : 'dark'; };
    const setL = (k, v) => { (state.looks[state.theme] ||= {})[k] = v; applyTheme(); };
    for (const key of Object.keys(THEMES)) {
      useTheme(key); applyTheme(); updateStep(); await tick();
      check(`TC0 Theme aktiv – ${key}`, document.body.dataset.theme === key, document.body.dataset.theme);
      // tatsächlich angezeigter Hintergrund
      const shown = [document.body, document.documentElement].map(e => rgb(getComputedStyle(e).backgroundColor)).find(c => c[3] === 255);
      const base = (shown || rgb(getComputedStyle(document.documentElement).getPropertyValue('--bg').trim())).slice(0, 3);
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
      // TC22 Anpassen: jede Akzentfarbe bleibt lesbar (nächster Schritt), jedes Wallpaper und jede Schrift greift
      const acc = accentPresets(key), badAcc = [];
      for (const c of acc) { state.accents[key] = c; applyTheme(); updateStep(); const el = document.querySelector('#stage .isStep'); if (el && contrast(el, base) < 4.5) badAcc.push(c + ' ' + contrast(el, base).toFixed(1)); }
      delete state.accents[key]; applyTheme();
      check(`TC22 Akzentfarben lesbar – ${key}`, badAcc.length === 0, `${acc.length} Farben${badAcc.length ? ': ' + badAcc.join(', ') : ''}`);
      const badWp = [null, ...WALLPAPERS].filter(w => { setL('wallpaper', w); return (document.body.dataset.wp || null) !== w || document.body.dataset.theme !== key; });
      const badFont = Object.keys(FONTS).filter(f => { setL('font', f); const want = f === 'Theme' ? FONTS[THEMES[key].display || 'Standard'] : FONTS[f]; return getComputedStyle(document.documentElement).getPropertyValue('--tf').trim() !== want; });
      delete state.looks[state.theme].wallpaper; delete state.looks[state.theme].font; applyTheme();
      check(`TC22 Wallpaper und Schriften – ${key}`, !badWp.length && !badFont.length, [...badWp, ...badFont].join(', '));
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

    // TC23 Eigenes Theme: speichern, umbenennen, wechseln, löschen, Sync-Abgleich
    state.theme = 'bauhaus'; (state.looks.bauhaus ||= {}).mode = 'dark'; applyTheme();
    setLook('wallpaper', 'punkte'); setLook('font', 'Schmal'); const bauhausId = themeId('bauhaus');
    const nOwn = state.custom.length; $('ownSave').click(); await tick();
    const own = state.custom.at(-1), savedOk = state.custom.length === nOwn + 1 && state.theme === own.id && own.base === 'bauhaus' && own.look.wallpaper === 'punkte' && own.look.font === 'Schmal' && document.body.dataset.theme === bauhausId && document.body.dataset.wp === 'punkte';
    $('ownName').value = 'Test-Theme'; $('ownName').dispatchEvent(new Event('input'));
    const renamed = own.name === 'Test-Theme' && !$('ownRow').hidden;
    setLook('wallpaper', null); const sepLook = state.looks.bauhaus.wallpaper === 'punkte' && !own.look.wallpaper;   // Änderung bleibt im eigenen Theme
    state.theme = 'bauhaus'; applyTheme(); const backWp = document.body.dataset.wp === 'punkte' && $('ownRow').hidden;
    state.theme = own.id; applyTheme(); $('ownDel').click(); hideToast();
    const gone = !state.custom.some(c => c.id === own.id) && state.customDel.includes(own.id) && tileOk(state.theme);
    const m = mergeThemes([{ id: 'c1', base: 'nord', at: 1, name: 'alt' }], [{ id: 'c1', base: 'nord', at: 2, name: 'neu' }, { id: 'c2', base: 'glut', at: 1 }, { id: 'c3', base: 'papier', at: 1 }], ['c3']);
    const merged = m.length === 1 && m[0].name === 'neu';
    check('TC23 eigenes Theme speichern, umbenennen, löschen, abgleichen', savedOk && renamed && sepLook && backWp && gone && merged, [savedOk, renamed, sepLook, backWp, gone, merged].join());

    // TC24 Abläufe: Aufgabe anlegen → Notiz → verschieben → abhaken
    state.now = []; state.backlog = []; state.notes = {}; render();
    open('addOv'); $('addInput').value = 'Flow-Test'; $('addForm').requestSubmit(); await tick();
    const created = state.now[0] === 'Flow-Test' && !$('addOv').classList.contains('open') && $('task').textContent.includes('Flow-Test');
    if (noteSheet()) { openNote(); $('noteE').value = 'Notiz A'; $('noteE').dispatchEvent(new Event('input')); close('noteOv'); }
    else { $('noteAdd').click(); $('noteT').value = 'Notiz A'; $('noteT').dispatchEvent(new Event('input')); $('noteT').blur(); }
    await tick();
    const noted = state.notes['Flow-Test'] === 'Notiz A' && $('noteT').value === 'Notiz A' && $('notes').compareDocumentPosition($('actions')) & Node.DOCUMENT_POSITION_FOLLOWING;
    openBoard(); await tick(); const ni = document.querySelector('.rowi .noteI'); ni?.click(); await tick();
    const expand = !!document.querySelector('.noteBox')?.textContent.includes('Notiz A'); ni?.click(); await tick();
    const collapsed = !document.querySelector('.noteBox');
    moveTo('now', 0, 'backlog', 0); hideToast(); const moved = state.backlog[0] === 'Flow-Test' && !state.now.length;
    moveTo('backlog', 0, 'now', 0); hideToast(); close('boardOv');
    finishTask(); hideToast(); const done = !state.now.includes('Flow-Test');
    if (pausing) $('pauseSkip').click(); hideToast();
    check('TC24 Ablauf anlegen, Notiz, Board-Notiz, verschieben, abhaken', created && !!noted && expand && collapsed && moved && done, [created, !!noted, expand, collapsed, moved, done].join());

    // TC25 Optionen merken sich die letzte Seite
    openSettings(); setGo('timer'); close('setOv'); openSettings();
    check('TC25 Optionen öffnen auf der letzten Seite', setPage === 'timer', setPage); setGo('main', false); close('setOv');

    // TC21 Touch (schmal): jede sichtbare Tippfläche mind. 44 × 44 pt (Apple HIG), unsichtbare Vergrößerung zählt mit
    if (touch && barMQ.matches) {
      const hit = e => { const b = e.getBoundingClientRect(); let w = b.width, h = b.height;
        for (const k of ['::before', '::after']) { const ps = getComputedStyle(e, k); if (ps.content !== 'none' && ps.position === 'absolute') { const i = [ps.top, ps.right, ps.bottom, ps.left].map(v => parseFloat(v) || 0); w = Math.max(w, b.width - i[1] - i[3]); h = Math.max(h, b.height - i[0] - i[2]); } }
        if (e.matches('.hlCustom input')) { w += 14; h += 14; }
        return w >= 43.5 && h >= 43.5; };
      const tiny = [], scan = (root, where) => root.querySelectorAll('button, select, input:not([type=checkbox]):not([type=hidden]), .info').forEach(e => { const b = e.getBoundingClientRect(); if (!b.width || !b.height || getComputedStyle(e).visibility === 'hidden') return; if (!hit(e)) tiny.push(where + ':' + (e.id || (e.className + '').split(' ')[0] || e.tagName)); });
      state.now = ['Angebot für Kunde schreiben', 'Rechnung prüfen']; state.notes = { 'Angebot für Kunde schreiben': 'x' }; render(); await tick(); scan($('stage'), 'start'); scan($('tabbar'), 'tabs');
      openSettings(); for (const pg of ['main', 'look', 'layout', 'timer', 'sync', 'move', 'general']) { setGo(pg, false); await tick(); scan($('setOv'), pg); } setGo('main', false); close('setOv');
      openBoard(); await tick(); scan($('boardOv'), 'board'); close('boardOv');
      check('TC21 Tippflächen ≥ 44 pt (Touch)', tiny.length === 0, [...new Set(tiny)].join(', '));
    }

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
