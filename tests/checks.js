// Mono – checks for design and accessibility
// Run: node tests/run.mjs (phone and desktop). By hand: open the app, open the console, paste this whole file.
// Changes nothing permanently: tasks, theme and language are restored at the end.
// Result: table with ok / FEHLER (error) per test case.
(async () => {
  const results = [];
  const check = (name, ok, info = '') => results.push({ Test: name, Ergebnis: ok ? 'ok' : 'FEHLER', Info: info });

  // ---- Helpers: colours and contrast (WCAG 2.2: 4.5 for normal text) ----
  const px = document.createElement('canvas'); px.width = px.height = 1; const ctx = px.getContext('2d', { willReadFrequently: true });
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

  // tests/run.mjs checks only a few themes unless called with --all
  const themeIds = globalThis.CHECK_THEMES || Object.keys(THEMES);

  // ---- Back up state, turn off transitions ----
  const backup = JSON.stringify(state);
  state.routOn = state.introSeen = true; applySimple();   // routines are a switch of their own (TC66), the picture for “With focus” comes only once
  const noAnim = document.createElement('style');
  noAnim.textContent = '*,*::before,*::after{transition:none!important;animation:none!important}';
  document.head.append(noAnim);
  // Wait two frames; a background tab runs no frames, so a short pause is enough there
  const tick = () => new Promise(r => { const t = setTimeout(r, 60); requestAnimationFrame(() => requestAnimationFrame(() => { clearTimeout(t); r(); })); });

  try {
    // Test data: two tasks in Now, one in Next
    state.now = ['Angebot für Kunde schreiben', 'Rechnung prüfen']; state.backlog = ['Steuer vorbereiten']; state.doneText = null;
    render?.();

    // TC1–TC3 per theme (every light and dark variant): readability, same font weight, exactly one coloured next step
    const useTheme = id => { const tile = famOf(id), t = TILES[tile]; state.theme = tile;
      const pair = t.styles ? Object.entries(t.styles).find(([, p]) => p.light === id || p.dark === id) : [null, t];
      if (t.styles) state.variants[tile] = pair[0]; (state.looks[tile] ||= {}).mode = pair[1].light === id ? 'light' : 'dark'; };
    const setL = (k, v) => { (state.looks[state.theme] ||= {})[k] = v; applyTheme(); };
    for (const key of themeIds) {
      state.upNext = true; useTheme(key); applyTheme(); updateStep(); await tick();
      check(`TC0 Theme aktiv – ${key}`, document.body.dataset.theme === key, document.body.dataset.theme);
      // actually displayed background
      const shown = [document.body, document.documentElement].map(e => rgb(getComputedStyle(e).backgroundColor)).find(c => c[3] === 255);
      const base = (shown || rgb(getComputedStyle(document.documentElement).getPropertyValue('--bg').trim())).slice(0, 3);
      for (const sel of ['#done', '#add', '#noteShow', '#boardBtn', '#upNext small', '#upNextT', '#side .sHead span', '#side .sRow .t', '#side .sRow.later .t']) {
        const el = document.querySelector(sel); if (!el?.getClientRects().length || getComputedStyle(el).visibility === 'hidden') continue;   // fixed elements (+ at the top) have no offsetParent
        const r = contrast(el, base);
        check(`TC1 Kontrast ${sel} – ${key}`, r >= 4.5, r.toFixed(1));
      }
      // TC2 Every width, built like the iPhone app: Done is the coloured button, + stands beside it in one row, the time is below the task
      {
        const box = id => $(id).getBoundingClientRect(), d = box('done'), a = box('add'), tm = box('timer');
        check(`TC2 Erledigt und + in einer Reihe, Zeit unter der Aufgabe – ${key}`, $('done').classList.contains('isStep') && Math.abs(d.top - a.top) < 2 && a.left > d.right && d.width > 3 * a.width && Math.abs(d.left + d.right - 2 * $('actionsHome').getBoundingClientRect().left - $('actionsHome').offsetWidth) < 2 && (!state.timerOn || (tm.top > box('task').bottom - 2 && tm.bottom < d.top)),
          `${Math.round(d.width)} / ${Math.round(a.width)}, ${Math.round(tm.top)} / ${Math.round(box('task').bottom)}`);
        for (const id of ['tTime', 'add', 'startMenu']) { const r = contrast($(id), base); check(`TC2 Kontrast ${id} – ${key}`, r >= 4.5, r.toFixed(1)); }
        openBoard(); state.notes['Angebot für Kunde schreiben'] = 'x'; renderBoard(); await tick();
        for (const sel of ['.col[data-col=now] .t', '.col[data-col=now] .noteL', '.col[data-col=backlog] .t', '.col[data-col=later] .statLabel span', '#histBtn span']) {
          const el = document.querySelector('#boardOv ' + sel); if (!el?.getClientRects().length) continue;
          const r = contrast(el, base); check(`TC2 Kontrast Board ${sel} – ${key}`, r >= 4.5, r.toFixed(1));
        }
        delete state.notes['Angebot für Kunde schreiben']; close('boardOv', true); render(); updateStep(); await tick();
      }
      check(`TC3 genau ein nächster Schritt – ${key}`, document.querySelectorAll(':is(#stage, #actionsHome) .isStep').length === 1, String(document.querySelectorAll(':is(#stage, #actionsHome) .isStep').length));
      // TC20 Narrow (iPhone): bottom tabs and Aa button easy to read
      for (const sel of ['#tabStart', '#tabBoard', '#tabOpt', '#sizeBtn']) {
        const el = $(sel.slice(1)); if (!el?.offsetParent) continue;
        const r = contrast(el, base);
        check(`TC20 Kontrast ${sel} – ${key}`, r >= 4.5, r.toFixed(1));
      }
      // TC22 Customising: every accent colour stays readable (next step), every wallpaper and font takes effect
      const acc = accentPresets(key), badAcc = [];
      for (const c of acc) { state.accents[key] = c; applyTheme(); updateStep(); const el = document.querySelector(':is(#stage, #actionsHome) .isStep'); if (el && contrast(el, base) < 4.5) badAcc.push(c + ' ' + contrast(el, base).toFixed(1)); }
      delete state.accents[key]; applyTheme();
      check(`TC22 Akzentfarben lesbar – ${key}`, badAcc.length === 0, `${acc.length} Farben${badAcc.length ? ': ' + badAcc.join(', ') : ''}`);
      const badWp = [null, ...WALLPAPERS].filter(w => { setL('wallpaper', w); return (document.body.dataset.wp || null) !== w || document.body.dataset.theme !== key; });
      const badFont = Object.keys(FONTS).filter(f => { setL('font', f); const want = f === 'Theme' ? FONTS[THEMES[key].display || 'Standard'] : FONTS[f]; return getComputedStyle(document.documentElement).getPropertyValue('--tf').trim() !== want; });
      delete state.looks[state.theme].wallpaper; delete state.looks[state.theme].font; applyTheme();
      check(`TC22 Wallpaper und Schriften – ${key}`, !badWp.length && !badFont.length, [...badWp, ...badFont].join(', '));

      // TC23 Muted text and red (delete, errors) stay readable on the background and on windows, not only the elements above
      const probe = document.createElement('i'); document.body.append(probe);
      const col = v => { probe.style.color = `var(${v})`; return rgb(getComputedStyle(probe).color); };
      const panelBg = mix(col('--panel'), base);
      for (const v of ['--muted', '--danger']) for (const [where, bg] of [['bg', base], ['panel', panelBg]]) {
        const r = ratio(mix(col(v), bg), bg);
        check(`TC23 Kontrast ${v} auf ${where} – ${key}`, r >= 4.5, r.toFixed(1));
      }
      probe.remove();
    }

    // TC15 Every theme has a light and a dark variant
    const noPair = Object.keys(TILES).filter(t => pairsOf(t).some(p => !THEMES[p.light] || !THEMES[p.dark] || isDarkTheme(p.light) || !isDarkTheme(p.dark)));
    check('TC15 jedes Theme hell und dunkel', noPair.length === 0, noPair.join(', '));
    useTheme('papier'); applyTheme();

    // TC16 Now holds 3; a fourth pushes the last one to “Next”, no rank numbers in the board (Mo, 21.12.2026)
    state.now = ['A1', 'A2', 'A3']; state.backlog = ['B1']; render(); moveTo('backlog', 0, 'now', 0); hideToast();
    check('TC16 Jetzt max. 3, letzte rückt nach Als Nächstes', JSON.stringify(state.now) === '["B1","A1","A2"]' && state.backlog[0] === 'A3' && !document.querySelector('#list-now .rank'), JSON.stringify([state.now, state.backlog]));

    // TC17 Done → skip the pause → the second task becomes the focus
    finishTask(); const paused = pausing && !$('pauseSkip').hidden; $('pauseSkip').click(); hideToast();
    check('TC17 Pause überspringbar, nächste rückt nach', paused && !pausing && state.now[0] === 'A1' && !state.doneText, state.now.join());
    state.now = ['Angebot für Kunde schreiben', 'Rechnung prüfen']; state.backlog = ['Steuer vorbereiten']; state.history = state.history.filter(h => h.t !== 'B1'); render();

    // TC75 ⋯ on Start and on the board (every width): switches work, sorting keeps every task and leaves Now alone
    {
      const pick = (btn, key) => { $(btn).click(); const b = [...document.querySelectorAll('#rowMenu .mi')].find(x => x.firstChild.textContent === tr(key)); b?.click(); return !!b; }, keep = JSON.stringify(state);
      state.notes = { 'Angebot für Kunde schreiben': 'x' }; render(); await tick();
      state.startDone = false; applyShows(); const done = !!$('done').getClientRects().length;   // “off” saved by an older version no longer hides Done
      state.backlog = ['C', 'A', 'B']; state.due = { B: { d: dayPlus(1) } }; openBoard(); render(); await tick();
      const now = state.now.join(), name = pick('boardMenu', 'dotsByName') && state.backlog.join() === 'A,B,C', due = pick('boardMenu', 'dotsByDue') && state.backlog.join() === 'B,A,C';
      const circle = pick('boardMenu', 'dotsCircle') && !document.querySelector('#boardOv .chk').getClientRects().length; pick('boardMenu', 'dotsCircle');
      check('TC75 ⋯-Menüs: ein- und ausblenden, sortieren', done && name && due && circle && state.now.join() === now && !menuFor, [done, name, due, circle].join());
      close('boardOv', true); Object.assign(state, JSON.parse(keep)); applyShows(); render(); hideToast(); await tick();
    }

    // TC78 Arrange Start (every width): take away, add, at most three, order with the keyboard; the date stands above the task, the timer below unless moved
    {
      const keep = JSON.stringify(state), text = state.now[0], seen = id => !!$(id).getClientRects().length, top = id => $(id).getBoundingClientRect().top, row = k => document.querySelector(`#arrList [data-k=${k}]`), chip = k => document.querySelector(`#arrChips [data-k=${k}]`);
      Object.assign(state, { startOrder: undefined, timerOn: true, startNote: true, startDue: true, upNext: false, startToday: false, side: false, now: [text, 'Zwei'], history: [{ t: 'x', at: Date.now() }, { t: 'y', at: Date.now() - 2 * 864e5 }] });
      state.due = { [text]: { d: today() } }; state.notes = { [text]: 'x' }; applyShows(); applyLayout(); applyOrder(); render(); renderSide(); await tick();
      check('TC78 Ohne eigene Wahl: Datum über, Zeit und Notiz unter der Aufgabe', top('dueMod') < top('task') && top('timerWrap') > top('task') && top('notes') > top('timerWrap'));
      $('startMenu').click(); [...document.querySelectorAll('#rowMenu .mi')].find(x => x.textContent === tr('arrT')).click(); await tick();
      const full = $('arrOv').classList.contains('open') && getComputedStyle($('done')).visibility === 'hidden' && chip('next').disabled && chip('today').disabled;
      row('note').querySelector('.arrMinus').click(); chip('today').click(); await tick();
      check('TC78 Höchstens drei, entfernen und hinzufügen', full && !row('note') && !!row('today') && chip('next').disabled && state.startNote === false && state.startToday === true);
      const key = k => row('timer').querySelector('.arrGrip').dispatchEvent(new KeyboardEvent('keydown', { key: k, bubbles: true, cancelable: true })); key('ArrowUp');
      const small = [...document.querySelectorAll('#arrOv button')].filter(b => b.getClientRects().length && b.getBoundingClientRect().height < 43.5).length, wide = $('arrOv').querySelector('.panel').scrollWidth <= innerWidth;
      check('TC78 Große Ziele, nichts läuft über den Rand', !small && wide, [small, wide].join());
      $('arrOk').click(); await tick();
      check('TC78 Zeit mit den Pfeiltasten über die Aufgabe', top('timerWrap') < top('task') && modOrder().indexOf('timer') < modOrder().indexOf('task') && !seen('notes'), modOrder().join());
      check('TC78 Heute geschafft zählt nur heute', seen('todayMod') && $('todayT').textContent === tr('todayDone', 1, 3), $('todayT').textContent);
      state.startOrder = ['x', 'note', 'note']; check('TC78 Unbekannte Reihenfolge: Standard', modOrder().join() === 'due,task,timer,note,next,today');
      delete state.startOrder; delete state.startToday; Object.assign(state, JSON.parse(keep)); applyShows(); applyLayout(); applyOrder(); render(); renderSide(); hideToast(); await tick();
    }

    // TC4 “Up next” shows the second task from Now
    state.upNext = false; updateStep(); const upOff = $('upNext').hidden; state.upNext = true; updateStep();
    check('TC4 Danach: erst nach dem Einschalten', upOff && !$('upNext').hidden);
    check('TC4 Danach = zweite Aufgabe', $('upNextT').textContent === 'Rechnung prüfen' && !$('upNext').hidden, $('upNextT').textContent);

    // TC5 Without a task, “New task” is the next step
    const keepLater = state.later; state.now = []; state.backlog = []; state.later = []; render?.(); updateStep(); await tick();
    check('TC5 leer → Neue Aufgabe ist farbig', $('add').classList.contains('isStep') && $('upNext').hidden);
    state.later = keepLater; state.now = ['Angebot für Kunde schreiben', 'Rechnung prüfen']; render?.(); updateStep();

    // TC6 Every visible button has an accessible name
    const unnamed = [...document.querySelectorAll('button')].filter(b => b.offsetParent && !(b.getAttribute('aria-label') || b.textContent.trim() || b.title));
    check('TC6 alle Knöpfe benannt', unnamed.length === 0, unnamed.map(b => b.id || b.className).join(', '));

    // TC7 Every i button has a help text (or opens one, aria-controls: the routine explanation) and a name
    const infos = [...document.querySelectorAll('.info')];
    const badInfo = infos.filter(b => !(b.dataset.tip || b.hasAttribute('aria-controls')) || !b.getAttribute('aria-label'));
    check('TC7 i-Knöpfe mit Text und Namen', badInfo.length === 0, `${infos.length} Knöpfe, ${badInfo.length} ohne`);

    // TC8 Clicking i next to the switch “All tasks” doesn't flip the switch
    const list = $('sideOn'), before = list.checked;
    list.closest('.line').querySelector('.info').click();
    check('TC8 i neben Schalter schaltet nicht', list.checked === before);

    // TC9 German and English have the same texts
    const de = Object.keys(I18N.de), en = Object.keys(I18N.en);
    const miss = [...de.filter(k => !(k in I18N.en)).map(k => 'en:' + k), ...en.filter(k => !(k in I18N.de)).map(k => 'de:' + k)];
    check('TC9 Wörterbuch vollständig (de/en)', miss.length === 0, miss.slice(0, 8).join(', '));

    // TC82 Little text: hints on the screen stay one short line, i texts short too (Mo: never more text than needed)
    const lenOf = (k, l) => { const v = I18N[l][k]; return (typeof v === 'function' ? v(25, 5) : v).replace(/<[^>]+>/g, '').length; };
    const longT = ['de', 'en'].flatMap(l => [...['routIntro', 'routHintKeys', 'routSchedHint', 'routEmpty', 'introB', 'arrHint', 'noteHint', 'devAddHint', 'boardTipText', 'boardTipTouch', 'tour1', 'tour2', 'tour2m', 'tour3', 'tour3m'].map(k => [k, 75]),
      ...infos.map(b => b.dataset.tTip).filter(k => k && !/^(simpleK|k)eysTip$/.test(k)).map(k => [k, k === 'lockTip' ? 230 : 180])].filter(([k, max]) => lenOf(k, l) > max).map(([k]) => `${l}:${k} ${lenOf(k, l)}`));
    check('TC82 Hinweise bleiben kurz', !longT.length, longT.join(', '));

    // TC10 Touch targets on the home screen at least 24 × 24 px (WCAG 2.5.8)
    const small = [...document.querySelectorAll('#stage button, #actionsHome button, #settingsBtn, #helpBtn, #upNext')].filter(b => b.offsetParent).filter(b => { const r = b.getBoundingClientRect(); return r.width < 24 || r.height < 24; });
    check('TC10 Tippflächen ≥ 24 px', small.length === 0, small.map(b => b.id).join(', '));

    // TC12 Transfer: packing and unpacking yields the same tasks
    const packed = await packTasks(), back = await unpackTasks(packed);
    check('TC12 Übertragen per Link verlustfrei', JSON.stringify([back.now, back.backlog, back.later]) === JSON.stringify([state.now, state.backlog, state.later]), packed.length + ' Zeichen');

    // TC13 i text doesn't stay after a click: a second click closes it
    const inf = $('hlRow').querySelector('.info'); inf.classList.remove('tipOpen');
    inf.click(); const opened = inf.classList.contains('tipOpen'); document.body.click();
    check('TC13 i-Text schließt beim Tippen daneben', opened && !inf.classList.contains('tipOpen'));

    // TC14 Note: field below the task, icon in the board, travels along on transfer, × deletes
    state.notes = { 'Angebot für Kunde schreiben': 'Preise prüfen\n- Mail' }; render(); await tick();
    const back2 = await unpackTasks(await packTasks());
    const shown = !$('noteV').hidden && $('noteT').value === state.notes['Angebot für Kunde schreiben'] && !!document.querySelector('.rowi .noteI') && JSON.stringify(back2.notes) === JSON.stringify(state.notes);
    $('noteHide').click(); await tick(); const folded = $('noteV').hidden && $('noteHide').hidden && !$('noteShow').hidden && !!state.notes['Angebot für Kunde schreiben'];
    $('noteShow').click(); await tick(); const back3 = !$('noteV').hidden && $('noteShow').hidden && !state.noteFold;
    delete state.notes['Angebot für Kunde schreiben']; renderNotes(); const none = $('noteV').hidden && $('noteHide').hidden && $('noteShow').hidden;
    check('TC14 Notiz sichtbar, im Board markiert, verlustfrei, ausblendbar, ohne Notiz kein Knopf', shown && folded && back3 && none, [shown, folded, back3, none].join());
    hideToast();

    // TC18 Screen stays on while the timer runs; pausing releases it (wake lock simulated)
    if (canWake) {
      const real = navigator.wakeLock.request, log = [];
      navigator.wakeLock.request = () => { const l = new EventTarget(); l.release = () => { log.push('frei'); l.dispatchEvent(new Event('release')); return Promise.resolve(); }; log.push('an'); return Promise.resolve(l); };
      state.awake = true; syncWake(true); await tick(); syncWake(true); syncWake(false); await tick();
      navigator.wakeLock.request = real;
      check('TC18 Display an während Timer, danach frei', log[0] === 'an' && /^(an,frei,?)+$/.test(log.join()) && !wakeLock, log.join());
    }

    // TC19 Calm view: during focus without input only the task is visible, never without focus.
    // On a fresh profile the welcome screen is open and the tour not done, both of which hold the calm view back: set them aside for this test
    const wasWelcome = $('welcome').classList.contains('open'), tourWas = state.tour;
    $('welcome').classList.remove('open'); state.tour = Math.max(state.tour, 3);
    document.body.classList.add('focusing'); document.activeElement?.blur(); zenGo();
    const zenOn = document.body.classList.contains('zen') && getComputedStyle($('actionsHome')).pointerEvents === 'none';
    zenWake(); const zenOff = !document.body.classList.contains('zen');
    document.body.classList.remove('focusing'); zenGo();
    check('TC19 ruhige Ansicht nur im Fokus', zenOn && zenOff && !document.body.classList.contains('zen'));
    state.tour = tourWas; if (wasWelcome) $('welcome').classList.add('open');
    clearTimeout(zenTimer); zenTimer = null; renderTimer();

    // TC70 Your own theme from the tile: own colours, icons and name, the theme it comes from stays as it was
    { useTheme('papier'); applyTheme(); openSettings(); setGo('look', false); const n = state.custom.length, noBg = $('bgRow').hidden, bg0 = getComputedStyle(document.documentElement).getPropertyValue('--bg');
      document.querySelector('#themesTop .newTile').click(); await tick(); const c = state.custom.at(-1), made = state.custom.length === n + 1 && state.theme === c.id && setPage === 'look' && !$('bgRow').hidden && noBg;
      setBg('#14211a'); setIco('off', true); const dark = curMode() === 'dark' && getComputedStyle(document.documentElement).getPropertyValue('--bg').trim() === '#14211a' && contrastOf(themeVars()['--muted'], '#14211a') >= 4.5, off = !iconsOn() && !state.noIcons;
      const worst = ['#777777', '#7f7f7f', '#808000', '#ff0000', '#00ff00', '#0000ff'].map(x => { setBg(x); const v = themeVars(); return Math.min(contrastOf(v['--fg'], v['--bg']), contrastOf(v['--muted'], v['--bg'])); }).sort((a, b) => a - b)[0];
      state.theme = 'papier'; applyTheme(); const back = iconsOn() && getComputedStyle(document.documentElement).getPropertyValue('--bg') === bg0;
      state.custom = state.custom.filter(x => x !== c); save(); setGo('main', false); close('setOv', true); hideToast();
      check('TC70 Eigenes Theme: Farben, Symbole, bleibt lesbar', made && dark && off && back && worst >= 4.4, [made, dark, off, back, worst.toFixed(1)].join()); }
    // TC23 Custom theme: save, rename, switch, delete, sync merge
    state.theme = 'bauhaus'; (state.looks.bauhaus ||= {}).mode = 'dark'; applyTheme();
    setLook('wallpaper', 'punkte'); setLook('font', 'Schmal'); const bauhausId = themeId('bauhaus');
    const nOwn = state.custom.length; $('ownSave').click(); await tick();
    const own = state.custom.at(-1), savedOk = state.custom.length === nOwn + 1 && state.theme === own.id && own.base === 'bauhaus' && own.look.wallpaper === 'punkte' && own.look.font === 'Schmal' && document.body.dataset.theme === bauhausId && document.body.dataset.wp === 'punkte';
    $('ownT').value = 'Test-Theme'; $('ownT').dispatchEvent(new Event('input'));
    const renamed = own.name === 'Test-Theme' && !$('ownRow').hidden;
    setLook('wallpaper', null); const sepLook = state.looks.bauhaus.wallpaper === 'punkte' && !own.look.wallpaper;   // change stays in the custom theme
    state.theme = 'bauhaus'; applyTheme(); const backWp = document.body.dataset.wp === 'punkte' && $('ownRow').hidden;
    state.theme = own.id; applyTheme(); $('ownDel').click(); hideToast();
    const gone = !state.custom.some(c => c.id === own.id) && state.customDel.includes(own.id) && tileOk(state.theme);
    const m = mergeThemes([{ id: 'c1', base: 'nord', at: 1, name: 'alt' }], [{ id: 'c1', base: 'nord', at: 2, name: 'neu' }, { id: 'c2', base: 'glut', at: 1 }, { id: 'c3', base: 'papier', at: 1 }], ['c3']);
    const merged = m.length === 1 && m[0].name === 'neu';
    check('TC23 eigenes Theme speichern, umbenennen, löschen, abgleichen', savedOk && renamed && sepLook && backWp && gone && merged, [savedOk, renamed, sepLook, backWp, gone, merged].join());

    // TC80 Markdown in notes: shown formatted, steps ticked off, Start shows only the next one, the bar formats, no HTML gets in
    { const keep = JSON.stringify(state);
      try {
        const N = '# Kopf\n- [x] Eins\n- [ ] Zwei **fett**\n- [ ] Drei\n- Punkt\n<img src=x onerror=1> [x](javascript:alert(1)) [Link](https://example.com/a_(b)) snake_case_x 3*4*5 *kursiv* __unter__ ~~weg~~';
        Object.assign(state, { simple: false, now: ['MD'], backlog: [], later: [], doneText: null, notes: { MD: N }, noteFold: false, noteAll: false, startNote: true }); applySimple(); applyShows(); showView('start'); render(); await tick();
        const V = $('noteV'), steps = () => [...V.querySelectorAll('[data-step]')];
        check('TC80 Start zeigt nur den nächsten Schritt', steps().length === 1 && V.textContent.includes('Zwei fett') && V.textContent.includes(tr('stepsOf', 1, 3)) && !V.textContent.includes('Drei'), V.textContent);
        check('TC80 Kreis groß genug', !touch || parseFloat(getComputedStyle(steps()[0]).width) - 2 * parseFloat(getComputedStyle(steps()[0], '::after').top) >= 44);
        steps()[0].click(); const ticked = state.notes.MD === N.replace('[ ] Zwei', '[x] Zwei') && V.textContent.includes('Drei'); $('undoBtn').click(); await tick();
        check('TC80 Abhaken zeigt den nächsten, Rückgängig holt zurück', ticked && state.notes.MD === N);
        $('noteHide').click(); await tick(); const a = V.querySelectorAll('a');
        check('TC80 Aufgeklappt: ganze Notiz formatiert', steps().length === 3 && !!V.querySelector('.mdH') && V.querySelector('b')?.textContent === 'fett' && V.querySelector('em')?.textContent === 'kursiv' && V.querySelectorAll('em').length === 1 && V.querySelector('u')?.textContent === 'unter' && V.querySelector('s')?.textContent === 'weg' && $('noteHide').getAttribute('aria-expanded') === 'true');
        check('TC80 Kein HTML, nur https-Links', !V.querySelector('img') && a.length === 1 && a[0].href === 'https://example.com/a_(b)' && a[0].rel.includes('noopener'), a.length);
        state.notes.MD = '- [x] Eins'; state.noteAll = false; render(); check('TC80 Alles erledigt steht da', V.textContent === tr('stepsAll', 1), V.textContent);
        state.notes.MD = N; render(); renderBoard(); check('TC80 Board: nächster Schritt', document.querySelector('.rowi .noteL').textContent === tr('stepsOf', 1, 3) + ' · Zwei fett');
        state.notes.MD = '# Kopf'; openEdit('MD'); await tick(); const t = $('teNote'), view = t.hidden && !$('teNoteV').hidden;
        $('teNoteV').click(); await tick(); const edit = !t.hidden && $('teNoteV').hidden && document.activeElement === t;
        check('TC80 Aufgabenseite: fertige Notiz, Tipp öffnet den Text', view && edit, [view, edit].join());
        const on = (v, x, y, k) => { t.value = v; t.setSelectionRange(x, y); mdFormat(t, k); return t.value; };
        const got = [on('ab cd', 3, 5, 'bold'), on('ab **cd**', 5, 7, 'bold'), on('ab **cd**', 5, 7, 'ital'), on('a\nb', 0, 3, 'todo'), on('- [ ] a\n- [x] b', 0, 15, 'todo'), on('- a', 1, 1, 'todo'), on('- a', 1, 1, 'head'), on('', 0, 0, 'list')];
        check('TC80 Leiste formatiert und nimmt zurück', JSON.stringify(got) === JSON.stringify(['ab **cd**', 'ab cd', 'ab ***cd***', '- [ ] a\n- [ ] b', 'a\nb', '- [ ] a', '## a', '- ']), JSON.stringify(got));
        const enter = v => { t.value = v; t.setSelectionRange(v.length, v.length); t.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', cancelable: true })); return t.value; };
        const ent = [enter('- [x] a'), enter('- [ ] a\n- [ ] '), enter('2. a')]; check('TC80 Enter führt die Liste fort', JSON.stringify(ent) === JSON.stringify(['- [x] a\n- [ ] ', '- [ ] a\n', '2. a\n3. ']), JSON.stringify(ent));
        close('taskOv', true);
      } finally { close('taskOv', true); close('boardOv', true); hideToast(); Object.assign(state, JSON.parse(keep)); delete state.noteAll; applySimple(); applyShows(); showView('start'); render(); }
    }

    // TC88 A note with steps is edited entry by entry: write, Enter, remove, move, drag; never marks on the screen
    { const keep = JSON.stringify(state);
      try {
        const N = '- [x] Eins\n- [ ] Zwei **fett**\n- [ ] Drei\n## Kopf', R = $('teNoteR'), ta = n => R.querySelectorAll('textarea')[n], rows = () => [...R.querySelectorAll('.nR')], note = () => state.notes.MD;
        Object.assign(state, { simple: false, now: ['MD'], backlog: [], later: [], doneText: null, notes: { MD: N } }); applySimple(); showView('start'); render(); openEdit('MD'); await tick();
        check('TC88 Einträge statt Zeichen', !R.hidden && $('teNote').hidden && rows().length === 4 && !/\[|\*|#/.test(R.textContent) && R.querySelector('b')?.textContent === 'fett', R.textContent);
        check('TC88 Lesen und zurückschreiben ändert nichts', [N, '1. a\n2. b\n\nText\n  - c\n- [X] d', '# A\n---\n* x'].every(v => rowsText(v.split('\n').map(rowOf)) === v.replace('[X]', '[x]').replace('* x', '- x')));
        const inp = (n, v, p = v.length) => { const el = ta(n); el.focus(); el.value = v; el.setSelectionRange(p, p); el.dispatchEvent(new Event('input')); };
        inp(2, 'Drei\n'); const empty = rows().length === 5 && note() === N && document.activeElement === ta(3); inp(3, 'Vier');
        check('TC88 Enter legt einen Schritt an, leer wird er nicht gespeichert', empty && note() === N.replace('Drei', 'Drei\n- [ ] Vier'), note());
        rows()[3].querySelector('.nX').click(); await tick(); const gone = note() === N; $('undoBtn').click(); await tick();
        check('TC88 Entfernen mit Rückgängig', gone && note().includes('Vier') && rows().length === 5); hideToast();
        rows()[3].querySelector('.nX').click(); hideToast(); await tick();
        rows()[1].querySelector('.nG').dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowUp', bubbles: true, cancelable: true }));
        check('TC88 Verschieben mit der Taste', note() === '- [ ] Zwei **fett**\n- [x] Eins\n- [ ] Drei\n## Kopf', note());
        const g = rows()[0].querySelector('.nG'), y = g.getBoundingClientRect().top + 10, ev = (type, cy, el) => el.dispatchEvent(new PointerEvent(type, { pointerId: 7, isPrimary: true, button: 0, clientX: 5, clientY: cy, bubbles: true, cancelable: true }));
        const to = rows()[2].getBoundingClientRect().top - rows()[0].getBoundingClientRect().top; ev('pointerdown', y, g); ev('pointermove', y + to / 2, window); ev('pointermove', y + to, window); ev('pointerup', y + to, window); await tick();
        check('TC88 Ziehen ordnet', note() === '- [x] Eins\n- [ ] Drei\n- [ ] Zwei **fett**\n## Kopf', note());
        R.querySelector('.nAdd').click(); inp(3, 'a\n- [x] b'); check('TC88 Hinzufügen, mehrere Zeilen auf einmal', note().includes('Zwei **fett**\n- [ ] a\n- [x] b\n## Kopf'), note());
        check('TC88 Griff und Kreis groß genug', !touch || ['.nG', '.nC'].every(s => { const b = R.querySelector(s).getBoundingClientRect(); return b.height >= 44 && b.width >= 40; }));
        const keepN = note(); close('taskOv', true); delete state.notes.MD; openEdit('MD'); await tick(); $('teNote').focus(); document.querySelector('[data-for=teNote] [data-md=todo]').click(); inp(0, 'Neu');
        check('TC88 „Schritte“ macht aus der leeren Notiz Einträge', !R.hidden && note() === '- [ ] Neu' && document.activeElement === ta(0), note()); state.notes.MD = keepN;
        document.activeElement.blur(); close('taskOv', true); await tick(); openNote(); await tick();
        check('TC88 Von Start aus dieselben Einträge, ohne Tastatur', $('noteOv').classList.contains('open') && !$('noteR').hidden && $('noteE').hidden && document.activeElement?.tagName !== 'TEXTAREA' && $('noteR').querySelectorAll('.nR').length === 6);
      } finally { close('noteOv', true); close('taskOv', true); hideToast(); Object.assign(state, JSON.parse(keep)); applySimple(); showView('start'); render(); }
    }

    // TC24 Flows: add task → note → move → complete
    state.now = []; state.backlog = []; state.notes = {}; render();
    open('addOv'); $('addInput').value = 'Flow-Test'; $('addForm').requestSubmit(); await tick();
    const inNext = state.backlog.join() === 'Flow-Test' && !state.now.length && !$('addOv').classList.contains('open'); hideToast();
    moveTo('backlog', 0, 'now', 0); hideToast(); await tick(); const created = inNext && $('task').textContent.includes('Flow-Test');
    $('task').click(); await tick(); $('teNote').value = 'Notiz A'; $('teNote').dispatchEvent(new Event('input')); popPage('taskOv');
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

    // TC25 Settings remember the last page
    openSettings(); setGo('timer'); close('setOv'); openSettings();
    check('TC25 Optionen öffnen auf der letzten Seite', setPage === 'timer', setPage); setGo('main', false); close('setOv');

    // TC21 Touch (narrow): every visible touch target at least 44 × 44 pt (Apple HIG), invisible enlargement counts
    if (touch && barMQ.matches) {
      const hit = e => { const b = e.getBoundingClientRect(); let w = b.width, h = b.height;
        for (const k of ['::before', '::after']) { const ps = getComputedStyle(e, k); if (ps.content !== 'none' && ps.position === 'absolute') { const i = [ps.top, ps.right, ps.bottom, ps.left].map(v => parseFloat(v) || 0); w = Math.max(w, b.width - i[1] - i[3]); h = Math.max(h, b.height - i[0] - i[2]); } }
        if (e.matches('.hlCustom input')) { w += 14; h += 14; }
        return w >= 43.5 && h >= 43.5; };
      const tiny = [], scan = (root, where) => root.querySelectorAll('button, select, input:not([type=checkbox]):not([type=hidden]), .info').forEach(e => { const b = e.getBoundingClientRect(); if (!b.width || !b.height || getComputedStyle(e).visibility === 'hidden') return; if (!hit(e)) tiny.push(where + ':' + (e.id || (e.className + '').split(' ')[0] || e.tagName)); });
      state.now = ['Angebot für Kunde schreiben', 'Rechnung prüfen']; state.notes = { 'Angebot für Kunde schreiben': 'x' }; render(); await tick(); scan($('stage'), 'start'); scan($('tabbar'), 'tabs');
      openSettings(); for (const pg of ['main', 'look', 'themes', 'accent', 'wall', 'font', 'icons', 'layout', 'timer', 'list', 'sync', 'help', 'general']) { setGo(pg, false); await tick(); scan($('setOv'), pg); } setGo('main', false); close('setOv');
      openBoard(); await tick(); scan($('boardOv'), 'board'); close('boardOv');
      // Routines: library, new routine (templates), editor and run view
      state.routines = [...state.routines, { id: 'zzcheck', name: 'Check', steps: [{ t: 'a', min: 1 }, { t: 'b', min: 0 }], at: 1 }];
      openRoutines(); await tick(); scan($('routOv'), 'routines');
      renderRoutNew(); open('routNewOv'); await tick(); scan($('routNewOv'), 'routNew'); close('routNewOv', true);
      openTpl(tr('routTpls')[0]); await tick(); scan($('routTplOv'), 'routTpl'); close('routTplOv', true);
      editRoutine('zzcheck'); await tick(); scan($('routEdOv'), 'routEditor');
      openStep($('reSteps').firstElementChild); await tick(); scan($('stepOv'), 'routStep'); close('stepOv', true); rEd = null; close('routEdOv');
      openEdit(state.now[0]); await tick(); scan($('taskOv'), 'taskEdit'); close('taskOv', true);
      startRoutine('zzcheck'); await tick();
      // TC27 The water only moves while a step's timer runs: Pause stops all motion (WCAG 2.2.2 Pause, Stop, Hide)
      const movRun = $('routRun').classList.contains('rrMoving'); $('rrPlay').click(); await tick();
      const movPaused = $('routRun').classList.contains('rrMoving'); $('rrPlay').click(); await tick();
      check('TC27 Wellen stehen bei Pause still', movRun === (state.wpMove !== false) && !movPaused, `läuft ${movRun}, Pause ${movPaused}`);
      rrAdvance('d'); await tick(); scan($('routRun'), 'routRun');
      // TC28 Text that can sit on the water is in full text colour (muted would drop below 4.5 : 1 on the darkest layer)
      const fgNow = getComputedStyle($('rrStep')).color;
      check('TC28 Text über den Wellen in voller Farbe', ['rrNext', 'rrTime', 'rrSkip', 'rrEndSub'].every(id => getComputedStyle($(id)).color === fgNow), ['rrNext', 'rrTime', 'rrSkip', 'rrEndSub'].map(id => getComputedStyle($(id)).color).join(' / '));
      // TC24 A running routine is the Start tab: other tabs stay usable, the mini bar leads back, the run keeps going
      showView('board'); await tick();
      const miniOn = !$('rrMini').hidden && !!state.rrun && $('routRun').classList.contains('open');
      if (touch && $('rrMini').getBoundingClientRect().height < 43.5) tiny.push('rrMini');
      $('rrMini').click(); await tick();
      check('TC24 Routine läuft weiter beim Tabwechsel, Mini-Leiste führt zurück', miniOn && curView() === 'start' && $('rrMini').hidden && state.rrun?.i === 1, `mini ${miniOn}, view ${curView()}`);
      // TC76 Pulling the running step down leads to the board, a task can be added there and the run keeps going; a short pull springs back
      if (touch && window.Touch) {
        const rp = $('routRun').querySelector('.panel'), pullBy = async by => {
          const at = y => [new Touch({ identifier: 1, target: $('rrStep'), clientX: 100, clientY: y })], fire = (t, y) => $('rrStep').dispatchEvent(new TouchEvent(t, { bubbles: true, cancelable: true, touches: y == null ? [] : at(y) }));
          fire('touchstart', 200); for (let k = 1; k <= 6; k++) { fire('touchmove', 200 + by * k / 6); await new Promise(r => setTimeout(r, 20)); } fire('touchend'); await new Promise(r => setTimeout(r, 300)); };
        await pullBy(45); const stays = curView() === 'start';
        await pullBy(rp.offsetHeight / 2); const there = curView() === 'board' && !$('rrMini').hidden && state.rrun?.i === 1 && !rp.style.transform;
        open('addOv'); $('addInput').value = 'Aus der Routine'; $('addForm').requestSubmit(); await tick(); hideToast();
        const added = [...state.now, ...state.backlog].includes('Aus der Routine') && state.rrun?.i === 1; state.backlog = state.backlog.filter(x => x !== 'Aus der Routine'); state.now = state.now.filter(x => x !== 'Aus der Routine');
        $('rrMini').click(); await tick();
        check('TC76 Laufende Routine nach unten wischen führt zum Board', stays && there && added && curView() === 'start', [stays, there, added, curView()].join());
      }
      state.rrun = null; close('routRun'); close('routOv');
      check('TC21 Tippflächen ≥ 44 pt (Touch)', tiny.length === 0, [...new Set(tiny)].join(', '));
    }

    // TC37 Water in a run and the icons have the accent colour of the next step in every theme, also a chosen one, whatever the routine's colour; text on it stays readable
    const offTone = [], runBak = state.rrun, probe = document.createElement('i'); document.body.append(probe);
    for (const [key, own] of themeIds.flatMap(k => [[k, ''], [k, accentPresets(k)[0]]])) {
      useTheme(key); const ownBak = state.accents[key]; if (own) state.accents[key] = own; else delete state.accents[key]; applyTheme();
      state.routines = [...state.routines.filter(r => r.id !== 'zzcheck'), { id: 'zzcheck', name: 'Check', icon: 'repeat', color: 'yellow', steps: [{ t: 'a', min: 1, icon: 'sun' }], at: 1 }];
      state.rrun = { id: 'zzcheck', idx: [0], i: 0, marks: [], st: [] }; renderRun();
      probe.style.background = 'color-mix(in srgb, var(--step) 26%, transparent)'; probe.style.color = 'var(--step)';
      const w = rgb(getComputedStyle(document.querySelector('.rwL.l3')).backgroundColor), wall = mix(rgb(getComputedStyle(probe).backgroundColor), rgb(THEMES[themeId()].vars['--bg']));
      if ([0, 1, 2].some(i => Math.abs(w[i] - wall[i]) > 3)) offTone.push(`${key} ${own} ${w.slice(0, 3)} / ${wall}`);
      const step = getComputedStyle(probe).color; if (own && rgb(step).join() !== rgb(own).join()) offTone.push(`${key} ${own} accent ${step}`);
      for (const q of ['#rrName svg', '#rrIco svg', '#rrMini .rmIco']) { const el = document.querySelector(q); if (el && getComputedStyle(el).color !== step) offTone.push(`${key} ${own} ${q} ${getComputedStyle(el).color}`); }
      for (const id of ['rrStep', 'rrNext', 'rrTime', 'rrSkip', 'rrEndSub', 'rrEndPlan', 'rrUndo']) {
        $(id).getAnimations().forEach(a => a.cancel());   // the step fades in
        const st = getComputedStyle($(id)), t = rgb(st.color); t[3] *= st.opacity; const c = ratio(mix(t, w), w); if (c < 4.5) offTone.push(`${key} ${own} ${id} ${c.toFixed(1)}`);
      }
      if (ownBak) state.accents[key] = ownBak; else delete state.accents[key];
    }
    probe.remove(); state.rrun = runBak;
    check('TC37 Wellen und Symbole im Ablauf in der Akzentfarbe, Text darauf lesbar', !offTone.length, offTone.join(', '));

    // TC29 Routines tab built like the Board: same edge, same + and section heading, list text readable in every theme
    state.routines = [...state.routines.filter(r => r.id !== 'zzcheck'), { id: 'zzcheck', name: 'Check', steps: [{ t: 'a', min: 1 }], at: 1 }];
    for (const key of themeIds) {
      useTheme(key); applyTheme(); await tick();
      openBoard(); await tick();
      const bBg = getComputedStyle(document.querySelector('#boardOv > .panel')).backgroundColor;
      const bAdd = getComputedStyle($('boardAdd')), bLeft = document.querySelector('#boardOv .group').getBoundingClientRect().left, bHead = getComputedStyle(document.querySelector('#boardOv .col .statLabel'));
      close('boardOv'); openRoutines(); await tick();
      const rBg = getComputedStyle(document.querySelector('#routOv > .panel')).backgroundColor;
      const rAdd = getComputedStyle($('routNew')), g = document.querySelector('#routList .group'), rHead = getComputedStyle(document.querySelector('#routList .statLabel'));
      const same = rBg === bBg && g && Math.abs(g.getBoundingClientRect().left - bLeft) < 1 && rAdd.backgroundColor === bAdd.backgroundColor && rAdd.boxShadow === bAdd.boxShadow
        && rHead.fontSize === bHead.fontSize && rHead.fontWeight === bHead.fontWeight && rHead.color === bHead.color;
      check(`TC29 Routinen wie Board – ${key}`, same, `Grund ${rBg === bBg ? 'gleich' : rBg + ' / ' + bBg}, Rand ${g && Math.round(g.getBoundingClientRect().left)}/${Math.round(bLeft)}, + ${rAdd.backgroundColor === bAdd.backgroundColor}, Kopf ${rHead.fontSize}/${bHead.fontSize}`);
      const shown = [document.body, document.documentElement].map(e => rgb(getComputedStyle(e).backgroundColor)).find(c => c[3] === 255);
      const base = (shown || rgb(getComputedStyle(document.documentElement).getPropertyValue('--bg').trim())).slice(0, 3);
      for (const sel of ['#routList .statLabel span', '#routList .statNum', '#routList .rName', '#routList .rMeta', '#routList .rPlay']) {
        const el = document.querySelector(sel); if (!el?.getClientRects().length) continue;
        const r = contrast(el, base); check(`TC29 Kontrast ${sel} – ${key}`, r >= 4.5, r.toFixed(1));
      }
      close('routOv');
    }
    state.routines = state.routines.filter(r => r.id !== 'zzcheck');

    // TC30 Routines pages like iOS: Back slides the page out and closes it, nothing stays shifted afterwards
    renderRoutNew(); open('routNewOv'); await tick(); popPage('routNewOv');
    await new Promise(r => setTimeout(r, 320));
    check('TC30 Zurück schließt die Seite (mit Ausgleiten)', !$('routNewOv').classList.contains('open') && !$('routNewOv').style.transform && !$('routNewOv').dataset.popping, $('routNewOv').style.transform || 'ok');

    // TC31 New task: on phones the icon choice is a sheet at the bottom edge and the field gives up the keyboard (it used to open behind it)
    openAdd('Prüfaufgabe'); $('addIcon').click(); await tick();
    const sheetR = $('rowMenu').getBoundingClientRect(), isSheet = $('rowMenu').classList.contains('sheet');
    check('TC31 Symbol-Auswahl passt zum Gerät', isSheet === menuSheet() && (!isSheet || (Math.abs(sheetR.bottom - innerHeight) < 2 && !$('menuScrim').hidden && document.activeElement !== $('addInput'))), isSheet ? 'Blatt' : 'Menü');
    $('rowMenu').querySelector('.icons button').click();
    check('TC31 Symbol gewählt, Text bleibt', !!addIcon && !menuFor && $('addInput').value === 'Prüfaufgabe' && $('addOv').classList.contains('open'), String(addIcon));
    close('addOv');

    // TC32 Number fields: focus selects the old value, typing replaces it; too long a focus time is capped and says so
    state.now = ['Prüfaufgabe']; state.doneText = null; state.timerOn = true; render(); openTEdit(true); $('teFocus').focus();
    for (let n = 0; n < 20 && getSelection().toString() !== $('teFocus').value; n++) await new Promise(r => setTimeout(r, 25));
    check('TC32 Zahl beim Antippen markiert', getSelection().toString() === $('teFocus').value, $('teFocus').value);
    setDuration('focusMin', 300);
    check('TC32 Fokus höchstens 240 Min., mit Hinweis', state.focusMin === 240 && $('toastMsg').textContent === tr('durMax', 240), String(state.focusMin));
    openTEdit(false); hideToast();

    // TC33 A template time (“18 Uhr”) isn't repeated next to the set time 18:00
    check('TC33 Uhrzeit nicht doppelt', !rMeta({ steps: [{ t: 'a', min: 1 }], time: '18:00', when: '18 Uhr' }).includes('18 Uhr') && rMeta({ steps: [], when: 'Nach dem Essen' }).includes('Nach dem Essen'));

    // TC36 Privacy, help and licenses are linked in the settings; sync data can be deleted, after a question
    check('TC36 Website mit Downloads in den Optionen verlinkt', $('lnkGet').href === APP_URL + 'info/' && !!$('lnkGet').closest('[data-page=main]'), $('lnkGet').href);
    check('TC36 Teilen: Link mit Vorschau in der eigenen Sprache', shareData('app').url === APP_URL + (lang === 'de' ? 'de/' : ''), shareData('app').url);
    const shareRows = [...document.querySelectorAll('[data-page=share] [data-share]')].map(b => { shareMenu(b.dataset.share); return !$('shareMenu').hidden && b.nextElementSibling === $('shareMenu') && decodeURIComponent($('shareWa').href).endsWith(' ' + shareData(b.dataset.share).url); });
    check('TC36 Teilen: App oder Info-Seite, von der Übersicht aus', shareRows.length === 2 && shareRows.every(Boolean) && shareData('info').url === APP_URL + 'info/' && !!document.querySelector('[data-page=main] [data-go=share]'), shareRows.join());
    shareMenu(null);
    check('TC36 Datenschutz, Hilfe, Lizenzen verlinkt', ['lnkPriv', 'lnkSupp', 'lnkLic'].every(id => $(id).href.startsWith(APP_URL)), $('lnkPriv').href);
    const hadSync = !!sync; $('syncDel').click(); await tick();
    check('TC36 Sync-Daten löschen fragt vorher nach', $('linkAsk').classList.contains('open') && !!sync === hadSync, $('linkAskT').textContent);
    close('linkAsk', true); await tick();
    const syncWas = sync; sync ||= { code: '0123456789abcdefghjkmnpqrs', rev: 0, last: null, at: 0 }; renderSync();
    openAddDevice(); await tick();
    check('TC36 Gerät hinzufügen zeigt QR-Code und Code', $('devOv').classList.contains('open') && !!$('syncQr').querySelector('svg') && $('syncCode').textContent === fmtCode(sync.code), $('syncCode').textContent);
    { const small = [...$('devOv').querySelectorAll('button')].filter(b => b.offsetHeight && b.getBoundingClientRect().height < 44 && !b.matches('.xbtn')).map(b => b.id); check('TC36 Gerät hinzufügen: Knöpfe groß genug', !small.length, small.join(' ')); }
    sync.devices = { ...sync.devices, fremd1: { name: 'Testgerät', seen: Date.now() } }; renderDevices();
    check('TC36 Neues Gerät wird gemeldet', $('devNew').textContent === tr('devJoined', 'Testgerät'), $('devNew').textContent);
    delete sync.devices.fremd1; close('devOv', true); await tick(); sync = syncWas; renderSync();
    const codeWas = sync?.code; $('syncNew').click(); await tick();
    check('TC36 Neuer Sync-Code fragt vorher nach', $('linkAsk').classList.contains('open') && $('linkAskT').textContent === tr('syncNewT') && sync?.code === codeWas, $('linkAskT').textContent);
    close('linkAsk', true); await tick();

    // TC34 Edit a task on the board: icon, colour, note, time and the running timer move along; an existing name is refused
    Object.assign(state, { now: ['Alt'], backlog: ['Zwei'], later: [], doneText: null });
    state.colors.Alt = 'red'; state.icons.Alt = 'coffee'; state.notes.Alt = 'N'; state.spent.Alt = 120000; state.timer.task = 'Alt'; render();
    openEdit('Alt'); await tick(); const editUi = $('taskOv').classList.contains('open') && $('teName').value === 'Alt' && $('teNote').value === 'N' && !$('teIcon').classList.contains('none') && $('teColors').querySelector('.on').title === TASK_COLORS.red.name && !$('teDur').hidden;
    const pg = $('taskOv').getBoundingClientRect(), full = pg.left === 0 && pg.top === 0 && pg.width === innerWidth;
    const type = (id, v) => { $(id).value = v; $(id).dispatchEvent(new Event('input')); };
    type('teName', 'Zwei'); $('teSave').click(); const refused = state.now[0] === 'Alt' && $('taskOv').classList.contains('open') && !!$('teHint').textContent;
    type('teNote', 'N2'); type('teName', 'Neu'); close('taskOv'); await tick();
    check('TC34 Aufgabe bearbeiten: ganze Seite', editUi && full && refused && state.now[0] === 'Neu' && state.colors.Neu === 'red' && state.icons.Neu === 'coffee' && state.notes.Neu === 'N2' && state.spent.Neu >= 120000 && state.timer.task === 'Neu' && !state.colors.Alt && !$('taskOv').classList.contains('open'), JSON.stringify([editUi, full, refused, state.now, state.timer.task]));
    openEdit('Neu'); $('teCol').click(); $('rowMenu').querySelectorAll('.mi')[1].click(); $('teUp').click(); $('teColors').children[1].click(); await tick();
    const placed = state.backlog.join() === 'Neu,Zwei' && !state.now.length && state.colors.Neu === 'orange' && $('teColT').textContent === COL.backlog.name;
    $('teDone').click(); const doneOk = state.backlog.join() === 'Zwei' && state.history[0].t === 'Neu' && !$('taskOv').classList.contains('open'); $('undoBtn').click();
    openEdit('Neu'); $('teDel').click(); const delOk = state.backlog.join() === 'Zwei'; $('undoBtn').click();
    state.simple = true; render(); state.simpleLater = false; render(); openEdit('Neu'); const plain = $('teCol').hidden && $('teDur').hidden; close('taskOv'); state.simple = false;
    check('TC34 Bereich, Reihenfolge, Farbe, Erledigt, Löschen', placed && doneOk && delOk && plain && state.notes.Neu === 'N2', JSON.stringify([placed, doneOk, delOk, plain, state.backlog]));
    moveTo('backlog', state.backlog.indexOf('Neu'), 'now', 0); setColor('Neu', 'red');
    // TC35 Start: tapping the icon above the task changes icon and colour, also when there is none yet
    $('taskIcon').click(); $('rowMenu').querySelector('.swatches button').click(); const colNew = state.colors.Neu; $('rowMenu').querySelector('.icons button').click();
    const first = state.icons.Neu; setIcon('Neu', null); const ph = $('taskIcon').classList.contains('none');
    check('TC35 Symbol auf Start änderbar', colNew === COLOR_KEYS[0] && first === Object.keys(TASK_ICONS)[0] && ph && !menuFor, [colNew, first, ph].join());
    // TC67 No icons at all: board, Start and the places to pick one; the colour stays as a dot
    setIcon('Neu', 'bell'); setColor('Neu', 'red'); renderBoard(); const icoB = !!document.querySelector('.rowi .ic');
    $('iconsOn').click(); renderBoard(); await tick();
    const icoOff = !document.querySelector('.rowi .ic') && !$('taskIcon') && !!document.querySelector('.rowi .dot') && getComputedStyle($('addIcon')).display === 'none' && $('emojiRow').hidden && $('shapesRow').hidden && state.icons.Neu === 'bell';
    $('iconsOn').click(); renderBoard();
    check('TC67 Symbole ganz ausschaltbar, nichts geht verloren', icoB && icoOff && !!document.querySelector('.rowi .ic') && !!$('taskIcon'), [icoB, icoOff].join()); setIcon('Neu', null);
    // TC68 With focus: Someday can be switched off, its tasks move to the end of Next
    { const keep = JSON.stringify([state.backlog, state.later]); state.later = ['Später mal']; render();
      $('laterOnSw').click(); await tick(); renderBoard();
      const col = document.querySelector('.col[data-col=later]'), gone = getComputedStyle(col).display === 'none' && state.backlog.at(-1) === 'Später mal' && !state.later.length && areas().join() === 'now,backlog';
      state.later = ['Vom Handy']; renderBoard(); const still = getComputedStyle(col).display !== 'none';
      $('laterOnSw').click(); hideToast(); [state.backlog, state.later] = JSON.parse(keep); render(); renderBoard();
      check('TC68 Irgendwann ausschaltbar, Aufgaben bleiben, Neues vom anderen Gerät sichtbar', gone && still && areas().length === 3, [gone, still].join()); }
    // TC69 Info button on the board: the help
    $('boardHelp').click(); check('TC69 Info-Knopf auf dem Board öffnet die Anleitung', $('helpOv').classList.contains('open') && !!document.querySelector('#helpBody .flow')); close('helpOv');
    // TC71 Double tap on an empty place on Start: calm view at once; not on the task
    { const tour0 = state.tour, wel = $('welcome').classList.contains('open'); state.tour = 3; $('welcome').classList.remove('open');   // both keep the calm view away
      showView('start'); state.doneText = null; render(); await tick(); document.activeElement?.blur?.();
      const tap = el => ['pointerdown', 'pointerup'].forEach(t => el.dispatchEvent(new PointerEvent(t, { bubbles: true, isPrimary: true, button: 0, clientX: 30, clientY: 90 }))), zen = () => document.body.classList.contains('zen');
      tap($('stage')); const once = zen(); tap($('stage')); const twice = zen(); zenStop(); zenSwallow = false; tap($('task')); tap($('task')); const onTask = zen();
      check('TC71 Doppeltippen auf eine freie Stelle: ruhige Ansicht', !once && twice && !onTask, [once, twice, onTask].join()); state.tour = tour0; if (wel) $('welcome').classList.add('open'); }
    openAdd(); check('TC34 Neue Aufgabe danach normal', $('addOvTitle').textContent === tr('newTask') && !addIcon && !addDue); close('addOv'); state.timer.task = null;

    // TC38 Changing tabs: the new view covers the home screen from the first frame (only its content fades in)
    noAnim.disabled = true;
    for (const [v, id] of [['board', 'boardOv'], ['rout', 'routOv'], ['opt', 'setOv'], ['board', 'boardOv']]) {
      showView(v); const s = getComputedStyle($(id));
      check(`TC38 Tab-Wechsel deckt Start ab – ${v}`, s.opacity === '1' && s.animationName === 'none' && rgb(s.backgroundColor)[3] === 255, `${s.opacity} / ${s.animationName}`);
    }
    showView('start'); noAnim.disabled = false;

    // TC39 Templates: every icon exists, none uses the wheelchair; routines already made from them are corrected, own choices stay
    const tplIcons = ['de', 'en'].flatMap(l => I18N[l].routTpls.flatMap(t => [t.icon, ...t.steps.map(s => s[2])])).filter(Boolean);
    check('TC39 Symbole der Vorlagen', tplIcons.every(n => TASK_ICONS[n] && n !== 'accessibility'), tplIcons.filter(n => !TASK_ICONS[n] || n === 'accessibility').join());
    const mineR = { id: 'b', at: 5, steps: [{ t: 'Arzt', icon: 'accessibility' }, { t: 'Dehnen', icon: 'flower-2' }, 'Dehnen'] };
    const [fixed, kept] = fixTplIcons([{ id: 'a', at: 5, steps: [{ t: 'Dehnen', min: 5, icon: 'accessibility' }] }, mineR]);
    check('TC39 Übernommene Schritte korrigiert, eigene bleiben', fixed.steps[0].icon === 'person-arms-spread' && fixed.steps[0].min === 5 && fixed.at === 6 && kept === mineR, JSON.stringify(fixed));

    // TC40 Feedback: a prepared email with the text and app details, never with tasks; at most FB_DAY emails per day
    const fbOld = localStorage.getItem(FB_KEY), stopMail = e => e.preventDefault(); localStorage.removeItem(FB_KEY); $('fbMail').addEventListener('click', stopMail);
    state.now = ['Geheime Prüfaufgabe']; openSettings(); setGo('feedback'); await tick();
    const fbType = v => { $('fbText').value = v; $('fbText').oninput(); };
    fbType(''); $('fbMail').click(); check('TC40 Leeres Feedback öffnet nichts', fbUsed() === 0 && document.activeElement === $('fbText'));
    fbType('Text 1'); const fbUrl = decodeURIComponent($('fbMail').href);
    check('TC40 Feedback-Mail mit Text, ohne Aufgaben', fbUrl.startsWith('mailto:' + FB_MAIL) && fbUrl.includes('Text 1') && fbUrl.includes(fbDetails()) && !fbUrl.includes('Geheime') && $('fbText').maxLength === 500, fbUrl);
    $('fbMail').click(); $('fbMail').click(); check('TC40 Gleicher Text zählt einmal', fbUsed() === 1, String(fbUsed()));
    for (let i = 2; i <= FB_DAY; i++) { fbType('Text ' + i); $('fbMail').click(); }
    const again = !$('fbMail').hidden; fbType('Text zu viel');
    check('TC40 Tagesgrenze mit Hinweis', fbUsed() === FB_DAY && again && $('fbMail').hidden && !$('fbFull').hidden, $('fbFull').textContent);
    $('fbMail').removeEventListener('click', stopMail); fbLast = ''; $('fbText').value = '';
    if (fbOld === null) localStorage.removeItem(FB_KEY); else localStorage.setItem(FB_KEY, fbOld);
    setGo('main', false); close('setOv', true); await tick();

    // TC41 Task list on Start (wide windows): as tall as its tasks, resizable at its edges, limited to the window, back to automatic
    if (innerWidth >= 1000) {
      Object.assign(state, { now: ['Eins'], backlog: ['Zwei'], later: [], side: true, sidePos: 'right', sideW: null, sideH: null, sideBH: null }); showView('start'); applyLayout(); render(); await tick();
      const box = $('side'), W = () => box.offsetWidth, H = () => box.offsetHeight, key = (id, k) => $(id).dispatchEvent(new KeyboardEvent('keydown', { key: k, bubbles: true, cancelable: true }));
      const h0 = H(); state.backlog = ['Zwei', 'Drei', 'Vier']; render();
      check('TC41 Liste so hoch wie ihr Inhalt', W() === 300 && h0 < 220 && H() > h0, `${W()} × ${h0} → ${H()}`);
      key('sGripW', 'ArrowLeft'); const w1 = W(); key('sGripH', 'ArrowDown'); const saved = JSON.parse(localStorage.getItem(KEY));
      check('TC41 Größe per Tastatur, gespeichert', w1 === 316 && saved.sideW === 316 && saved.sideH === H(), `${w1} × ${H()}`);
      key('sGripW', 'End'); key('sGripH', 'End'); const r = box.getBoundingClientRect(), st = $('stage').getBoundingClientRect();
      check('TC41 Grenzen: Liste bleibt im Fenster, Aufgabe behält den größeren Teil', r.bottom <= innerHeight - 80 && st.right <= r.left && st.width > r.width, `Liste ${Math.round(r.width)}, Aufgabe ${Math.round(st.width)}`);
      $('sideSizeReset').click();
      check('TC41 Zurück auf Automatisch', W() === 300 && state.sideW === null && state.sideH === null && $('sideSizeRow').hidden, `${W()} × ${H()}`);
      // A row dropped on the big task becomes the focus; the zone only exists while dragging, and not for the focus itself
      Object.assign(state, { now: ['Eins', 'Zwei', 'Drei'], backlog: ['Vier'], doneText: null }); render(); await tick();
      const dt = new DataTransfer(), zone = $('focusDrop'), drag = (el, type) => el.dispatchEvent(new DragEvent(type, { bubbles: true, cancelable: true, dataTransfer: dt }));
      const rowOf = name => [...document.querySelectorAll('#side .sRow')].find(x => x.querySelector('.t').textContent === name), frame = () => new Promise(ok => requestAnimationFrame(() => setTimeout(ok)));
      const wasHidden = zone.hidden; drag(rowOf('Eins'), 'dragstart'); await frame(); const own = zone.hidden; drag(rowOf('Eins'), 'dragend');
      drag(rowOf('Vier'), 'dragstart'); await frame(); const shown = !zone.hidden; drag(zone, 'dragover'); const lit = zone.classList.contains('over'); drag(zone, 'drop'); await tick();
      check('TC41 Aus „Als Nächstes“ auf den Fokus gezogen', wasHidden && own && shown && lit && zone.hidden && state.now.join() === 'Vier,Eins,Zwei' && state.backlog.join() === 'Drei' && $('task').textContent === 'Vier', [state.now, '|', state.backlog, wasHidden, own, shown, lit].join());
      drag(rowOf('Zwei'), 'dragstart'); await frame(); drag(zone, 'dragover'); drag(zone, 'drop'); await tick();
      check('TC41 Innerhalb von „Jetzt“ auf den Fokus gezogen', state.now.join() === 'Zwei,Vier,Eins' && state.backlog.join() === 'Drei', state.now.join());
    }

    // TC42 Wallpapers: every one moves on Start, stands still behind another tab, with the switch off and with reduced motion; only transform and opacity change
    const wpAnims = () => $('wp').getAnimations({ subtree: true }).filter(a => a instanceof CSSAnimation), wpBad = [], wpLess = matchMedia('(prefers-reduced-motion: reduce)').matches;
    noAnim.disabled = true; showView('start'); state.wpMove = true;
    for (const w of WALLPAPERS) {
      setLook('wallpaper', w); await tick();
      const a = wpAnims(), props = a.flatMap(x => x.effect.getKeyframes().flatMap(k => Object.keys(k))).filter(k => !['offset', 'computedOffset', 'easing', 'composite', 'transform', 'opacity'].includes(k));
      if (wpLess ? a.length : !a.length || a.some(x => x.playState !== 'running') || props.length) wpBad.push(`${w} ${a.length} ${props}`);
      if (!document.querySelector(`#wps .wpp[data-wp=${w}]`) || !I18N.de.wpNames[w] || !I18N.en.wpNames[w]) wpBad.push(w + ' Kachel/Name');
      showView('board'); await tick(); if (wpAnims().some(x => x.playState === 'running')) wpBad.push(w + ' läuft hinter dem Board'); showView('start');
      state.wpMove = false; renderWallpapers(); await tick(); if (wpAnims().length) wpBad.push(w + ' läuft trotz Schalter aus');
      state.wpMove = true;
    }
    // Strength and speed: both take effect, and the large task stays readable where the pattern is strongest
    const wpWas = [state.wpPower, state.wpSpeed], wpOpt = [], share = () => parseFloat(getComputedStyle(document.body).getPropertyValue('--wp32'));
    setLook('wallpaper', 'flecken');
    for (const [v, n] of [['soft', 19.2], ['', 32], ['strong', 44.8]]) { document.querySelector(`#wpPower [data-v="${v}"]`).click(); if (share() !== n || state.wpPower !== v) wpOpt.push(`Stärke ${v} ${share()}`); }
    if (!wpLess) for (const [v, n] of [['', 36000], ['mid', 18000], ['fast', 36000 / 3.5]]) {
      document.querySelector(`#wpSpeed [data-v="${v}"]`).click(); await tick();
      const d = wpAnims().find(x => x.animationName === 'wpBlobA')?.effect.getTiming().duration; if (Math.abs(d - n) > 5) wpOpt.push(`Tempo ${v} ${d}`);
    }
    [state.wpPower, state.wpSpeed] = wpWas; renderWallpapers();
    check('TC42 Stärke und Tempo wirken', !wpOpt.length, wpOpt.join(', '));
    noAnim.disabled = false;
    check('TC42 Hintergründe bewegen sich nur, wenn sie sollen', !wpBad.length, wpBad.join(', '));

    // TC2 The Undo notice stays above the buttons on Start: while a task is there, in the break and when nothing is left
    { const keep = JSON.stringify(state), low = [];
      Object.assign(state, { now: ['Eins'], backlog: [], later: [], rrun: null }); showView('start'); render();
      const over = at => { const t = $('toast').getBoundingClientRect(), b = $('actionsHome').getBoundingClientRect(); if (t.bottom > b.top) low.push(`${at} ${Math.round(t.bottom)} / ${Math.round(b.top)}`); };
      infoToast('x'); await tick(); over('Aufgabe'); finishTask(); await tick(); over('Pause'); endPause(); await tick(); over('leer');
      check('TC2 Meldung bleibt über den Knöpfen', !low.length, low.join(', '));
      hideToast(); Object.assign(state, JSON.parse(keep)); render(); }

    // TC43 iPhone: the + on Board and Routines is on the same right edge as on Start, right above the tab bar; the end of the list scrolls clear of it, the Undo toast sits above it
    if (innerWidth <= 600) {
      Object.assign(state, { now: ['Eins'], backlog: Array.from({ length: 25 }, (_, i) => 'Aufgabe ' + i), later: ['Zuletzt'], laterOpen: true, doneText: null,
        routines: Array.from({ length: 25 }, (_, i) => ({ id: 'zz' + i, name: 'Routine ' + i, steps: [{ t: 'a', min: 1 }], at: 1 })) });
      showView('start'); render(); await tick();
      for (const [v, id, list, rows] of [['board', 'boardAdd', '#boardOv .board', '#boardOv .rowi'], ['rout', 'routNew', '#routList', '#routList .rrow']]) {
        showView(v); await tick(); const box = document.querySelector(list); box.scrollTop = box.scrollHeight; await tick();
        const b = $(id).getBoundingClientRect(), last = [...document.querySelectorAll(rows)].at(-1).getBoundingClientRect().bottom, gap = $('tabbar').getBoundingClientRect().top - b.bottom;
        check(`TC43 + unten rechts – ${v}`, Math.abs(innerWidth - 20 - b.right) < 1 && gap >= 12 && gap <= 24 && b.width >= 44, `rechts ${b.right}, Abstand zur Tab-Leiste ${Math.round(gap)}`);
        check(`TC43 Ende der Liste frei vom + – ${v}`, last <= b.top, `${Math.round(last)} / ${Math.round(b.top)}`);
        if (v === 'board') { deleteAt('backlog', 0); await tick(); const t = $('toast').getBoundingClientRect(); check('TC43 Rückgängig über dem +', t.bottom <= b.top, `${Math.round(t.bottom)} / ${Math.round(b.top)}`); hideToast(); }
      }
      showView('start');
    }

    // TC44 Simple mode: one list and the options, no focus, timer or routines; the sections stay in the data and come back
    Object.assign(state, { now: ['S1', 'S2'], backlog: ['S3'], later: ['S4'], laterOpen: false, simpleLater: false, timerOn: true, doneText: null, routines: [{ id: 'zzs', name: 'R', steps: [{ t: 'a', min: 1 }], at: 1 }], rrun: null });
    resetTimer(); showView('opt'); setGo('main', false); setRoutOn(false); setSimple(true); await tick();
    const vis = e => { const c = getComputedStyle(e); return !!e.getClientRects().length && c.visibility !== 'hidden'; };
    const rowsS = () => [...document.querySelectorAll('#boardOv .rowi')].filter(vis).map(r => r.querySelector('.t').textContent).join();
    check('TC44 nur zwei Tabs', [...document.querySelectorAll('#tabbar .tab')].filter(vis).map(b => b.id).join() === 'tabBoard,tabOpt' && !vis(document.querySelector('[data-go=timer]')) && vis($('modeFull')) && vis(document.querySelector('[data-go=list]')));
    close('setOv'); await tick();
    check('TC44 Optionen schließen führt zur Liste', curView() === 'board' && !vis($('stage')) && !vis($('done')), curView());
    close('boardOv'); openRoutines(); startRoutine('zzs'); showView('start');
    check('TC44 kein Weg zu Start oder Routinen', curView() === 'board' && !state.rrun, curView());
    check('TC44 alle Aufgaben in einer Liste, ohne Abschnitte', rowsS() === 'S1,S2,S3,S4' && ![...document.querySelectorAll('#boardOv .stat')].some(vis), rowsS());
    const gs = ['now', 'backlog', 'later'].map(c => $('list-' + c).getBoundingClientRect());
    check('TC44 Liste ohne Lücken', Math.abs(gs[0].bottom - gs[1].top) < 1 && Math.abs(gs[1].bottom - gs[2].top) < 1);
    moveFlat('now', 1, 1); check('TC44 Verschieben über die Abschnittsgrenze', rowsS() === 'S1,S3,S2,S4' && state.now.length === 2, rowsS());
    completeIn('now', 0); completeIn('now', 0); await tick();
    check('TC44 Erledigt ohne Pause', !pausing && !state.doneText && rowsS() === 'S2,S4', rowsS());
    submitAdd('S5'); hideToast(); check('TC44 Neue Aufgabe springt nicht nach oben, kein Timer', rowsS() === 'S2,S5,S4' && !T().running, rowsS());
    openMenu('backlog', 0, document.querySelector('#boardOv .rowi .more')); const menuT = $('rowMenu').textContent; closeMenu();
    check('TC44 Menü ohne Fokus und Abschnitte', !menuT.includes(tr('mSetFocus')) && !menuT.includes(tr('mMoveTo', COL.later.name)), menuT);
    // Someday as its own section is an option of the simple mode, off by default
    $('simpleLaterOn').click(); await tick();
    const heads = () => [...document.querySelectorAll('#boardOv .stat')].filter(vis).map(e => e.parentElement.dataset.col).join(), gap = $('list-later').getBoundingClientRect().top - $('list-backlog').getBoundingClientRect().bottom;
    check('TC44 Option Irgendwann: eigener Abschnitt unter der Liste', state.simpleLater && rowsS() === 'S2,S5,S4' && heads() === 'later' && gap > 20, [rowsS(), heads(), gap].join(' / '));
    $('foldLater').click(); check('TC44 Irgendwann einklappbar', rowsS() === 'S2,S5' && heads() === 'later', rowsS()); $('foldLater').click();
    const key = (k, shiftKey) => boardKey({ key: k, shiftKey }); sel = { col: 'backlog', i: 1 };
    key('ArrowDown', true); const down = state.later.join() === 'S5,S4' && sel.col === 'later' && sel.i === 0; key('ArrowUp', true);
    check('TC44 Tastatur: nach Irgendwann und zurück', down && state.later.join() === 'S4' && sel.col === 'backlog' && sel.i === 1, rowsS()); sel = null; renderBoard();
    openMenu('backlog', 0, document.querySelector('#boardOv .rowi .more')); const menuL = $('rowMenu').textContent; closeMenu();
    check('TC44 Menü mit Irgendwann, ohne Jetzt', menuL.includes(tr('mMoveTo', COL.later.name)) && !menuL.includes(tr('mMoveTo', COL.now.name)), menuL);
    openEdit('S4'); const area = $('teColT').textContent, areaVis = vis($('teCol')); $('teCol').click(); const opts = [...$('rowMenu').querySelectorAll('.mi')].map(b => b.textContent).join(); $('rowMenu').querySelector('.mi').click(); const inList = !state.later.length && state.backlog.join() === 'S2,S5,S4';
    $('teCol').click(); $('rowMenu').querySelectorAll('.mi')[1].click(); close('taskOv'); await tick();
    check('TC44 Bereich: Aufgaben oder Irgendwann', areaVis && area === COL.later.name && opts === `${tr('simpleT')},✓ ${COL.later.name}` && inList && state.later.join() === 'S4', [area, opts, state.later].join(' / '));
    $('simpleLaterOn').click(); await tick(); check('TC44 Option aus: wieder eine Liste, nichts weg', rowsS() === 'S2,S5,S4' && !heads() && state.later.join() === 'S4', rowsS());
    // More options of the simple mode: button for completed tasks, new tasks at the top, larger rows
    {
    showView('opt'); setGo('main', false); const hist = vis($('histBtn')); $('simpleHistOn').click(); showView('board'); await tick();
    const kept = state.history.length; check('TC63 Erledigte ausblenden, Liste bleibt erhalten', kept > 0 && !vis($('histBtn')), `${hist}, ${kept}`); $('simpleHistOn').click(); await tick(); check('TC63 Erledigte wieder da', vis($('histBtn')));
    const keep = JSON.stringify([state.now, state.backlog, state.later]);
    $('simpleNew').querySelector('[data-v=top]').click(); submitAdd('T1'); const top0 = rowsS(); Object.assign(state, { now: ['N1', 'N2', 'N3'], backlog: ['B1'], later: [] }); submitAdd('T2'); hideToast();
    check('TC63 Neue Aufgaben oben, Reihenfolge bleibt', top0.startsWith('T1,') && rowsS() === 'T2,N1,N2,N3,B1' && state.now.length === MAX_NOW, `${top0} / ${rowsS()}`);
    $('simpleNew').querySelector('[data-v=""]').click(); submitAdd('T3'); hideToast(); check('TC63 Neue Aufgaben unten', rowsS().endsWith(',T3'), rowsS());
    const rowH = () => document.querySelector('#boardOv .rowi').getBoundingClientRect().height, h0 = rowH(); $('simpleSize').querySelector('[data-v=big]').click(); await tick(); const h1 = rowH(); $('simpleSize').querySelector('[data-v=""]').click(); await tick();
    check('TC63 Große Zeilen und zurück', h1 > h0 + 8 && rowH() === h0, `${h0} / ${h1}`);
    [state.now, state.backlog, state.later] = JSON.parse(keep); render();
    showView('opt'); $('modeFull').click(); await tick(); check('TC63 „Mit Fokus“ schaltet um', !state.simple && !vis(document.querySelector('[data-go=list]')) && $('modeFull').getAttribute('aria-pressed') === 'true');
    setGo('help', false); $('setOv').querySelector('[data-page=help] [data-go=feedback]').click(); $('setBack').click(); const up1 = setPage; $('setBack').click(); check('TC63 Zurück von Feedback über Hilfe', up1 === 'help' && setPage === 'main', up1);
    $('modeSimple').click(); showView('board'); await tick();
    }
    setSimple(false); await tick();
    setRoutOn(true); await tick();
    check('TC44 Zurück: Abschnitte, Tabs und Routinen wieder da', state.backlog.join() === 'S2,S5' && state.later.join() === 'S4' && state.routines.length === 1 && state.timerOn && vis($('tabStart')) && vis($('tabRout')) && vis($('list-backlog').parentElement.querySelector('.stat')));
    showView('start');

    // TC64 Appearance in short: the fixed themes, the added ones and the chosen one among them, rows show the current choice, their pages lead back to Appearance
    {
      const tops = () => [...document.querySelectorAll('#themesTop .themeTile')], marked = () => tops().filter(b => b.classList.contains('active')).map(b => b.dataset.tile).join();
      showView('opt'); const seen = [];
      const added0 = [...state.added], own0 = state.custom.length;
      for (const t of Object.keys(TILES)) { state.added = []; state.theme = t; applyTheme(); const n = BASE_TILES.length + own0 + (STORE_TILES.includes(t) ? 1 : 0) + 1; if (tops().length !== n || !tops().at(-1).classList.contains('newTile') || marked() !== t) seen.push(t); }
      check('TC64 Feste Themes, das gewählte ist dabei', !seen.length, seen.join());
      check('TC78 Jedes Theme ist fest dabei oder im Store', [...BASE_TILES, ...STORE_TILES].sort().join() === Object.keys(TILES).sort().join());
      // TC78 Theme store: add with one tap, remove, try out without keeping it
      { state.added = []; useTheme('papier'); applyTheme(); setGo('look', false); $('setOv').querySelector('[data-go=themes]').click(); await tick();
        const btn = (k, t) => document.querySelector(`#store [data-${k}="${t}"]`), cards = document.querySelectorAll('#store .pv').length, r0 = btn('get', 'nord').getBoundingClientRect();
        check('TC78 Store zeigt alle, Knöpfe groß genug', cards === STORE_TILES.length && r0.width >= 44 && r0.height >= 44, `${cards}, ${r0.width}`);
        const low = STORE_TILES.filter(t => ['light', 'dark'].some(m => { (state.looks[t] ||= {}).mode = m; renderStore(); const pv = btn('pv', t); return contrast(pv.querySelector('b'), [255, 255, 255]) < 4.5 || contrast(pv.querySelector('i'), [255, 255, 255]) < 4.3; })); STORE_TILES.forEach(t => delete state.looks[t]); renderStore();
        check('TC78 Vorschaubilder lesbar', !low.length, low.join());
        btn('get', 'nord').click(); const got = state.theme === 'nord' && state.added.join() === 'nord' && btn('get', 'nord').getAttribute('aria-pressed') === 'true';
        btn('get', 'nord').click(); check('TC78 Hinzufügen und entfernen', got && state.theme === 'papier' && !state.added.length && cards === document.querySelectorAll('#store .pv').length, state.theme);
        btn('pv', 'flieder').click(); await tick(); const keys = () => dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
        const on = document.body.dataset.style === 'flieder' && vis($('tryBar')) && !$('setOv').classList.contains('open') && !state.added.length && ownLook().theme === 'papier' && $('done').getBoundingClientRect().bottom <= $('tryBar').getBoundingClientRect().top;
        $('tryModes').lastChild.click(); const dark = document.body.dataset.theme === 'fliederDunkel'; $('tryBack').click(); await tick();
        check('TC78 Ausprobieren und zurück: nichts bleibt', on && dark && state.theme === 'papier' && !state.tryPrev && !state.looks.flieder && setPage === 'themes' && $('setOv').classList.contains('open') && !vis($('tryBar')), [on, dark, state.theme, setPage].join());
        btn('pv', 'revue').click(); $('tryAdd').click(); await tick(); check('TC78 Ausprobieren und hinzufügen', state.theme === 'revue' && state.added.join() === 'revue' && !state.tryPrev && curView() === 'start', state.theme);
        showView('opt'); }
      state.added = added0;
      useTheme('papier'); state.emoji = false; state.shapes = false; applyTheme(); setGo('look', false);
      $('setOv').querySelector('[data-go=wall]').click(); document.querySelectorAll('#wps button')[1].click(); $('setBack').click(); const up = setPage;
      check('TC64 Wallpaper wählen, zurück zu Aussehen, Zeile zeigt es', up === 'look' && $('nvWall').textContent === tr('wpNames').verlauf, `${up} / ${$('nvWall').textContent}`);
      setLook('font', 'Lexend'); $('shapesOn').click(); check('TC64 Zeilen zeigen Schrift und Symbole', $('nvFont').textContent === 'Lexend' && $('nvIcons').textContent === tr('icoShapes'), `${$('nvFont').textContent} / ${$('nvIcons').textContent}`); $('shapesOn').click();
      // TC81 Readable version: the row shows release and build, a tap shows what is new, back leads to the same page
      setGo('general', false); swVersion(); await tick(); const verT = $('appVer').textContent, verRow = $('setOv').querySelector('[data-go=news]'), verH = verRow.getBoundingClientRect().height; verRow.click();
      const newsN = $('newsList').children.length, newsOk = setPage === 'news' && $('newsT').textContent === RELEASE && newsN === I18N.de.newsList.length && newsN === I18N.en.newsList.length && fbDetails().startsWith('Mono ' + RELEASE); $('setBack').click();
      check('TC81 Version lesbar, Tipp zeigt „Was ist neu“', /^Alpha \d+\.\d+ \(.+\)$/.test(verT) && verH >= 44 && newsOk && setPage === 'general', [verT, verH, newsN, setPage].join());
      const noTitle = [...document.querySelectorAll('#setOv .sPage')].map(p => p.dataset.page).filter(p => { setGo(p, false); return !$('setTitle').textContent.trim(); }); check('TC64 Jede Seite hat einen Titel', !noTitle.length, noTitle.join());
      setGo('timer', false); const wide = innerWidth >= 1000; check('TC64 „Alle Aufgaben“ nur in breiten Fenstern', !!$('sideOn').closest('.line').getClientRects().length === wide); $('setOv').querySelector('[data-go=layout]').click();
      $('gridSeg').querySelector('[data-v="1"]').click(); const left = document.body.classList.contains('grid'); $('gridSeg').querySelector('[data-v=""]').click(); check('TC64 Ausrichtung links und zurück', left && !document.body.classList.contains('grid'));
      $('setBack').click(); check('TC64 Größe und Anordnung führt zurück zu Fokus', setPage === 'timer');
      setGo('main', false); showView('start');
    }

    // TC45 The pale “choose a symbol” icon above the task stays recognisable in every theme (3 : 1 for symbols, WCAG 1.4.11)
    Object.assign(state, { now: ['Ohne Symbol'], doneText: null, icons: {} }); render();
    const pale = [], icoMin = [];
    for (const key of themeIds) {
      useTheme(key); applyTheme(); await tick();
      const el = $('taskIcon'), bg = rgb(THEMES[key].vars['--bg']), c = rgb(getComputedStyle(el.querySelector('svg')).color);
      c[3] *= +getComputedStyle(el).opacity;
      const r = ratio(mix(c, bg), bg); icoMin.push(r); if (!el.classList.contains('none') || r < 3) pale.push(`${key} ${r.toFixed(1)}`);
    }
    check('TC45 Smiley „Symbol wählen“ erkennbar (3 : 1)', !pale.length, pale.join(', ') || `min. ${Math.min(...icoMin).toFixed(1)}`);

    // TC46 Emoji instead of icons: every icon has one, the switch changes board, Start and picker, colours stay visible, Kiosk always has them
    {
      useTheme('papier'); Object.assign(state, { emoji: false, now: ['Eins'], backlog: ['Zwei'], later: [], doneText: null, icons: { Eins: 'coffee', Zwei: 'house' }, colors: { Zwei: 'red' }, routines: [{ id: 'zz', name: 'R', icon: 'sun', steps: [{ t: 'a', min: 1 }], at: 1 }] });
      applyTheme(); showView('board'); render(); renderBoard(); renderRoutines(); await tick();
      const emo = sel => document.querySelector(sel)?.textContent || '', all = () => [emo('#taskIcon .emo'), emo('#boardOv .col[data-col=backlog] .rowi .emo'), emo('#routList .rrow .emo')].join('');
      const noEmo = Object.keys(TASK_ICONS).filter(n => !ICON_EMOJI[n]), off = all();
      $('emojiOn').click(); await tick(); const on = all(), dot = !!document.querySelector('#boardOv .col[data-col=backlog] .rowi .dot');
      check('TC46 Jedes Symbol hat ein Emoji', !noEmo.length, noEmo.join());
      check('TC46 Schalter tauscht Symbole gegen Emojis, Farbe bleibt als Punkt', off === '' && on === '☕🏠☀️' && dot && state.icons.Eins === 'coffee', `${off} / ${on} / ${dot}`);
      const box = getComputedStyle(document.querySelector('#boardOv .col[data-col=now] .statLabel > span'), '::before');
      check('TC46 🎯 ohne Kasten dahinter', rgb(box.backgroundColor)[3] === 0 && box.content.includes('🎯'), box.backgroundColor);
      openIconPicker('backlog', 0, document.querySelector('#boardOv .rowi .more')); const pick = [...document.querySelectorAll('#rowMenu .icons .emo')].map(x => x.textContent); closeMenu();
      check('TC46 Auswahl ohne doppelte Emojis', pick.length > 50 && new Set(pick).size === pick.length, String(pick.length));
      $('emojiOn').click(); await tick(); const back = all(); useTheme('kiosk'); applyTheme(); await tick();
      check('TC46 Kiosk immer mit Emojis', back === '' && all() === '☕🏠☀️' && $('emojiOn').checked && $('emojiOn').disabled && !state.emoji, `${back} / ${all()}`);
      delete state.emojiAnks; useTheme('anksbanks'); applyTheme(); await tick(); const an = all(); $('emojiOn').click(); await tick(); const aus = all(); useTheme('kiosk'); applyTheme(); useTheme('anksbanks'); applyTheme(); await tick();
      check('TC46 anksbanks: Emojis ab Werk, abschaltbar', an === '☕🏠☀️' && aus === '' && all() === '' && !$('emojiOn').disabled && !state.emoji, `${an} / ${aus} / ${all()}`); delete state.emojiAnks;
      showView('start');
    }

    // TC47 Notifications: sound and each kind can be switched off; a kind that is off makes no sound and sends nothing
    {
      const b0 = beep, n0 = notify, got = []; beep = () => got.push('beep'); notify = () => got.push('note');
      try {
        const run = (kind, sound, off) => { got.length = 0; Object.assign(state, { sound, noteOff: off }); signal(kind, 'a', 'b'); return got.join('+'); };
        const bad = ['focus', 'break', 'step', 'rout', 'due'].filter(k => run(k, true, []) !== 'beep+note' || run(k, false, []) !== 'note' || run(k, true, [k]) !== '');
        check('TC47 Ton und Arten einzeln abschaltbar', !bad.length, bad.join(', '));
        Object.assign(state, { sound: true, noteOff: [] }); openSettings(); setGo('notes', false); await tick();
        const sw = document.querySelector('[data-note=break]'); sw.click();
        check('TC47 Schalter „Pause ist um“ wirkt', state.noteOff.join() === 'break' && !sw.checked, state.noteOff.join());
        check('TC47 Benachrichtigungen nur an, wenn erlaubt', $('notifyOn').checked === (canNotify && state.notify && Notification.permission === 'granted'));
      } finally { beep = b0; notify = n0; setGo('main', false); showView('start'); }
    }

    // TC51 Due date and reminder: set on the task's page, shown in the list, reminds once, moves along with the name, readable in every theme
    {
      const b0 = beep, n0 = notify, a0 = askNotify, got = []; beep = () => got.push('beep'); notify = (t, b, tag) => got.push(t + '|' + tag); askNotify = () => {};
      const day = n => { const d = new Date(); d.setDate(d.getDate() + n); return d.toLocaleDateString('sv-SE'); };
      const put = (id, v) => { $(id).value = v; $(id).dispatchEvent(new Event('input', { bubbles: true })); };
      try {
        Object.assign(state, { now: ['Eins'], backlog: ['Zwei', 'Drei'], later: [], doneText: null, due: {}, dueRang: {}, noteOff: [], sound: true }); render(); openBoard(); openEdit('Zwei'); await tick();
        const vis = id => !!$(id).getClientRects().length, before = !vis('teRem') && !vis('teDueX');
        put('teDue', '0002-01-01'); const half = !state.due.Zwei;
        put('teDue', day(1)); $('teRemOn').click(); await tick();
        check('TC51 Datum und Erinnerung einstellen', before && half && state.due.Zwei?.d === day(1) && state.due.Zwei.r === '09:00' && vis('teTime') && vis('teDueX'), JSON.stringify(state.due));
        check('TC51 Felder groß genug', ['teDue', 'teTime', 'teDueX'].every(id => $(id).getBoundingClientRect().height >= 44), String(['teDue', 'teTime', 'teDueX'].map(id => $(id).getBoundingClientRect().height)));
        put('teTime', '18:30'); $('teName').value = 'Zwei neu'; close('taskOv'); await tick();
        const chip = boardRow('Zwei neu')?.querySelector('.due')?.textContent;
        check('TC51 Datum zieht beim Umbenennen mit und steht in der Liste', state.due['Zwei neu']?.r === '18:30' && !state.due.Zwei && chip === tr('tomorrow'), chip);
        const s2 = JSON.parse(syncPayload()), m = mergeSync({ ...s2, backlog: ['Drei'], due: undefined }, s2);
        check('TC51 Sync nimmt das Datum mit', s2.due['Zwei neu'].d === day(1) && m.due['Zwei neu'].d === day(1), JSON.stringify(m.due));
        const t = new Date(Date.now() - 6e4), hm = t.toTimeString().slice(0, 5), d = t.toLocaleDateString('sv-SE'); got.length = 0;
        state.due = { Eins: { d, r: hm }, Drei: { d: day(-3), r: '09:00' } }; dueTick(); const once = got.join(); dueTick();
        check('TC51 Erinnert genau einmal, gleichzeitige zusammen', once.startsWith('beep,' + tr('dueN', 2)) && got.length === 2 && $('toast').classList.contains('show'), got.join());
        got.length = 0; state.dueRang = {}; state.noteOff = ['due']; dueTick(); check('TC51 Abgeschaltet: keine Erinnerung', !got.length, got.join()); state.noteOff = [];
        got.length = 0; state.dueRang = {}; delete state.due.Eins; dueTick(); check('TC51 Verpasste Erinnerung ohne Ton', got.length === 1 && got[0].startsWith('Drei|'), got.join());
        deleteAt('backlog', state.backlog.indexOf('Drei')); const gone = !state.due.Drei; $('undoBtn').click();
        check('TC51 Löschen und Rückgängig', gone && state.due.Drei?.d === day(-3) && !!state.dueRang.Drei);
        const link = await unpackTasks(await packTasks()); check('TC51 Link nimmt das Datum mit', link.due.Drei?.r === '09:00');
        const low = []; state.due = { Eins: { d: day(0) }, 'Zwei neu': { d: day(5) }, Drei: { d: day(-3) } };
        for (const key of themeIds) { useTheme(key); applyTheme(); render(); await tick();
          document.querySelectorAll('#boardOv .rowi .due').forEach(el => { const r = contrast(el, rgb(THEMES[key].vars['--bg']).slice(0, 3)); if (r < 4.5) low.push(`${key} ${el.className} ${r.toFixed(1)}`); }); }
        check('TC51 Datum in der Liste lesbar', !low.length, low.join(', '));
      } finally { beep = b0; notify = n0; askNotify = a0; hideToast(); Object.assign(state, { due: {}, dueRang: {} }); useTheme('papier'); applyTheme(); showView('start'); }
    }

    // TC53 Tall surfaces keep moderate corners in every theme (Ultra's pill radius turned the icon sheet into a half circle)
    {
      const was = JSON.stringify([state.theme, state.variants, state.looks]), round = [];
      const sheet = Object.assign(document.createElement('div'), { id: 'rowMenu', className: 'sheet' }), card = Object.assign(document.createElement('div'), { className: 'rGrp' });
      const menu = $('rowMenu'); menu.id = 'rowMenuWas'; document.body.append(sheet, card);
      for (const id of themeIds) { useTheme(id); applyTheme(); for (const el of [sheet, card]) { const r = parseFloat(getComputedStyle(el).borderTopLeftRadius); if (!(r <= 28)) round.push(`${id} ${el.className} ${r}`); } }
      sheet.remove(); card.remove(); menu.id = 'rowMenu';
      [state.theme, state.variants, state.looks] = JSON.parse(was); applyTheme();
      check('TC53 Blätter und Karten nicht zu rund', !round.length, round.join(', '));
    }

    // TC54 Date in the text of a new task: found, shown, removed with one tap; careful with everything that is no clear date
    {
      const a0 = askNotify; let asked = 0; askNotify = () => { asked++; };
      const day = n => { const d = new Date(); d.setDate(d.getDate() + n); return d.toLocaleDateString('sv-SE'); };
      const type = v => { $('addInput').value = v; $('addInput').dispatchEvent(new Event('input')); };
      const enter = () => $('addInput').dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', bubbles: true, cancelable: true }));
      const shown = id => !!$(id).getClientRects().length, wd = n => (n - new Date().getDay() + 7) % 7 || 7;
      try {
        const yes = { 'Decathlon morgen 15 Uhr': ['Decathlon', 1, '15:00'], 'Morgen einkaufen': ['Einkaufen', 1], 'Arzt heute um 23:59 Uhr': ['Arzt', 0, '23:59'], 'Übermorgen lesen': ['Lesen', 2], 'Kino morgen Abend um 8': ['Kino', 1, '20:00'],
          'Sport Freitag': ['Sport', wd(5)], 'Paket in 3 Tagen': ['Paket', 3], 'Steuer bis morgen.': ['Steuer.', 1], 'Dentist tomorrow 3pm': ['Dentist', 1, '15:00'], 'Rechnung vom 12.12. morgen bezahlen': ['Rechnung vom 12.12. bezahlen', 1], 'Kapitel 3 am Montag': ['Kapitel 3', wd(1)] };
        const bad = Object.entries(yes).filter(([t, [text, n, r]]) => { const h = findDate(t); return h?.text !== text || h.d !== day(n) || h.r !== r; }).map(([t]) => t + ' ' + JSON.stringify(findDate(t)));
        check('TC54 Datum und Uhrzeit erkannt', !bad.length, bad.join('; '));
        const far = findDate('Geschenk am 24.12. um 10:30'); check('TC54 Tag und Monat: das nächste Mal', far?.text === 'Geschenk' && far.d.endsWith('-12-24') && far.d >= day(0) && far.r === '10:30', JSON.stringify(far));
        const no = ['Morgen', 'heute 15 Uhr', 'Mo anrufen', 'so machen', 'Guten Morgen sagen', 'am Morgen Yoga', 'jeden Freitag Sport', 'jeden Tag 8 Uhr Yoga', 'Rechnung vom 12.12. prüfen', 'Für morgen packen', 'Morgenroutine', 'Version 2.5 testen', '2.5 Liter Milch',
          'von Montag bis Freitag Urlaub', '24. bis 26.12. Urlaub', 'heute oder morgen putzen', 'von 15 bis 16 Uhr Yoga', '15-16 Uhr Yoga', 'Termin 31.2. prüfen', 'Laufen 5:30 min', 'every Friday gym'].filter(t => findDate(t));
        check('TC54 Kein falsches Datum', !no.length, no.join('; '));
        Object.assign(state, { now: ['Fokus'], backlog: [], later: [], history: [], doneText: null, due: {}, dueRang: {} }); showView('start'); render(); openAdd(); await tick(); $('addOv').classList.remove('kbWait');
        const h0 = $('addForm').getBoundingClientRect().height; type('Decathlon morgen 15 Uhr');
        check('TC54 Anzeige statt der drei Knöpfe, nichts springt', shown('addHit') && !shown('addDue') && $('addHit').textContent.includes('15:00') && Math.abs($('addForm').getBoundingClientRect().height - h0) < 1, $('addHit').textContent);
        check('TC54 Tippfläche', $('addHit').getBoundingClientRect().height >= (matchMedia('(pointer: coarse)').matches ? 44 : 36));
        $('addHit').click(); const kept = $('addInput').value === 'Decathlon morgen 15 Uhr' && !shown('addHit') && shown('addDue') && document.activeElement === $('addInput');
        type('Decathlon morgen 15 Uhr!'); enter();
        check('TC54 Ein Tipp entfernt das Datum, der Text bleibt', kept && state.backlog[0] === 'Decathlon morgen 15 Uhr!' && !Object.keys(state.due).length && !asked, JSON.stringify([state.backlog, state.due]));
        type('Arzt morgen 15 Uhr'); enter();
        check('TC54 Speichert Name, Datum und Erinnerung', state.backlog[1] === 'Arzt' && state.due.Arzt?.d === day(1) && state.due.Arzt.r === '15:00' && asked === 1 && !shown('addHit'), JSON.stringify(state.due));
        $('addToday').click(); type('Brot morgen'); $('addGo').click();
        check('TC54 Von Hand gewähltes Datum gilt', state.due['Brot morgen']?.d === day(0), JSON.stringify(state.due));
        openAdd(); type('Spät heute 00:00'); $('addGo').click(); check('TC54 Zeit schon vorbei: keine Erinnerung', state.due['Spät']?.r === '00:00' && state.dueRang['Spät'] === day(0) + 'T00:00' && asked === 1);
        openAdd(); await tick(); $('addOv').classList.remove('kbWait'); const low = [];
        for (const key of themeIds) { useTheme(key); applyTheme(); type('Decathlon übermorgen 15 Uhr'); await tick(); const c = contrast($('addHit'), rgb(THEMES[key].vars['--bg']).slice(0, 3)); if (c < 4.5 || $('addHit').scrollWidth > $('addHit').clientWidth + 1) low.push(`${key} ${c.toFixed(1)}`); }
        check('TC54 In jedem Theme lesbar', !low.length, low.join(', '));
      } finally { askNotify = a0; close('addOv', true); hideToast(); Object.assign(state, { due: {}, dueRang: {} }); useTheme('papier'); applyTheme(); showView('start'); }
    }

    // TC77 New task like in the iPhone app: colour (also at the icon), note, in a week, reminder, focus. A click opens a task, circles can be off
    {
      const day = n => { const d = new Date(); d.setDate(d.getDate() + n); return d.toLocaleDateString('sv-SE'); }, a0 = askNotify; askNotify = () => {};
      const lp0 = lastPointer, wait = ms => new Promise(r => setTimeout(r, ms));
      try {
        Object.assign(state, { simple: false, now: ['Fokus'], backlog: [], later: [], history: [], doneText: null, due: {}, dueRang: {}, notes: {}, colors: {}, icons: {} }); applySimple(); showView('start'); render(); openAdd('Bunt'); await tick(); $('addOv').classList.remove('kbWait');
        $('addColors').children[2].click(); $('addColors').children[2].click(); const none = !addColor, rdy = $('addForm').classList.contains('ready');
        $('addInput').value = ''; $('addInput').dispatchEvent(new Event('input')); const pale = !$('addForm').classList.contains('ready'); $('addGo').click(); const stays = $('addOv').classList.contains('open'); $('addInput').value = 'Bunt'; $('addInput').dispatchEvent(new Event('input'));
        check('TC77 Zweiter Tipp nimmt die Farbe weg; ohne Namen ist der Knopf blass und schließt nicht', none && rdy && pale && stays, [none, rdy, pale, stays].join());
        $('addColors').children[0].click(); $('addIcon').click(); await tick();
        const sw = $('rowMenu').querySelector('.swatches'), first = !!sw?.children[0].classList.contains('on'); sw?.children[1].click(); await tick();
        check('TC77 Beim Symbol lässt sich die Farbe wählen', first && !!menuFor && addColor === COLOR_KEYS[1] && $('addColors').children[1].classList.contains('on'), String(addColor));
        $('rowMenu').querySelector('.icons button').click(); $('addOv').classList.remove('kbWait');
        $('addNote').value = 'Zeile 1\nZeile 2'; $('addWeek').click(); const off = !$('addRem').hidden && !addRem; $('addRemOn').click(); $('addTime').value = '10:30'; $('addTime').dispatchEvent(new Event('input'));
        $('addGo').click(); await tick();
        check('TC77 Farbe, Symbol, Notiz, Datum und Erinnerung kommen mit', off && state.backlog.join() === 'Bunt' && state.colors.Bunt === COLOR_KEYS[1] && !!state.icons.Bunt && state.notes.Bunt === 'Zeile 1\nZeile 2' && state.due.Bunt?.d === day(7) && state.due.Bunt.r === '10:30', JSON.stringify([state.colors, state.icons, state.notes, state.due]));
        openAdd('Gleich'); const clean = !addColor && !addIcon && !addDue && !addRem && !$('addNote').value && $('addRem').hidden; $('addFocus').click(); await tick(); hideToast();
        check('TC77 Danach leer; „Als Fokus“ setzt sie auf Start', clean && state.now.join() === 'Gleich,Fokus' && state.backlog.join() === 'Bunt', [clean, state.now, state.backlog].join('|'));
        openBoard(); await tick(); const row = boardRow('Bunt'), o = { bubbles: true, isPrimary: true, button: 0, pointerId: 1, pointerType: 'mouse', clientX: 5, clientY: 5 };
        menuShut = 0; row.dispatchEvent(new PointerEvent('pointerdown', o)); row.dispatchEvent(new PointerEvent('pointerup', o)); await wait(30);
        check('TC77 Ein Klick auf dem Board öffnet die Aufgabe', $('taskOv').classList.contains('open') && $('teName').value === 'Bunt'); close('taskOv', true);
        const c = document.querySelector('.circleOn'), chk = boardRow('Bunt').querySelector('.chk'); c.click(); const gone = !chk.getClientRects().length && state.rowCircle === false && [...document.querySelectorAll('.circleOn')].every(x => !x.checked); c.click();
        check('TC77 Kreise in den Optionen aus und an', gone && chk.getClientRects().length > 0 && state.rowCircle);
      } finally { askNotify = a0; lastPointer = lp0; state.rowCircle = true; applyShows(); closeMenu(); close('taskOv', true); close('addOv', true); hideToast(); Object.assign(state, { due: {}, dueRang: {} }); showView('start'); }
    }

    // TC52 New task: Enter adds and keeps the window open, “Add” closes; the date comes along; on phones a sheet down to the screen edge
    {
      const s0 = startTimer; let started = 0; startTimer = () => { started++; };
      const day = n => { const d = new Date(); d.setDate(d.getDate() + n); return d.toLocaleDateString('sv-SE'); };
      const isOpen = () => $('addOv').classList.contains('open'), type = v => { $('addInput').value = v; $('addInput').dispatchEvent(new Event('input')); };
      const enter = () => $('addInput').dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', bubbles: true, cancelable: true }));
      try {
        Object.assign(state, { now: [], backlog: [], later: [], history: [], doneText: null, timerOn: true, due: {}, dueRang: {} }); showView('start'); render(); openAdd(); await tick();
        type('Erste'); $('addTomorrow').click(); enter();
        check('TC52 Enter fügt hinzu, Fenster bleibt offen', isOpen() && state.backlog.join() === 'Erste' && !state.now.length && !$('addInput').value && $('addOk').textContent === tr('addOk') && !started && document.activeElement === $('addInput'), String(started));
        check('TC52 Datum kommt mit und ist danach wieder leer', state.due.Erste?.d === day(1) && !addDue && $('addTomorrow').getAttribute('aria-pressed') === 'false', JSON.stringify(state.due));
        type('Erste'); enter(); check('TC52 Doppelte Aufgabe: Hinweis statt Bestätigung', isOpen() && !!$('addHint').textContent && !$('addOk').textContent && state.backlog.length === 1);
        type('Zweite'); $('addDate').value = day(9); $('addDate').dispatchEvent(new Event('input')); const own = $('addDateL').classList.contains('on') && $('addDueT').textContent !== tr('dueDate');
        $('addToday').click(); $('addToday').click(); const off = !addDue && !$('addDateL').classList.contains('on'); $('addToday').click(); $('addGo').click(); await tick();
        check('TC52 „Hinzufügen“ schließt', !isOpen() && state.due.Zweite?.d === day(0), String(isOpen()));
        check('TC57 Neue Aufgaben warten in Als Nächstes, Jetzt bleibt leer, kein Timer', !state.now.length && state.backlog.join() === 'Erste,Zweite' && !started, [state.now, state.backlog, started].join('|'));
        check('TC57 Start bietet „Weiter mit …“ als nächsten Schritt an', $('next').getClientRects().length > 0 && $('next').classList.contains('isStep') && $('next').textContent === tr('pullNext', 'Erste') && $('task').textContent === tr('nothingFocus'), $('next').textContent);
        const box = id => $(id).getBoundingClientRect(), a = box('toast'), n = box('next');
        check('TC57 Hinweis verdeckt „Weiter mit …“ nicht, „Danach“ nennt die Aufgabe nicht doppelt', $('upNext').hidden && $('toast').classList.contains('show') && (a.bottom <= n.top || a.top >= n.bottom), [a.top, a.bottom, n.top, n.bottom].map(Math.round).join());
        const hint = $('toast').classList.contains('show') && $('undoBtn').hidden; $('next').click(); await tick(); check('TC57 Ein Tipp holt sie nach Jetzt, startet den Timer und schließt den Hinweis', hint && !undoSnap && state.now.join() === 'Erste' && state.backlog.join() === 'Zweite' && started === 1, [state.now, state.backlog, started].join('|'));
        Object.assign(state, { now: [], history: [{ t: 'Alte', at: Date.now() }] }); renderHistory(); $('histList').querySelector('.more').click();
        check('TC57 Zurückgeholte Aufgabe landet in Als Nächstes', !state.now.length && state.backlog.join() === 'Zweite,Alte' && $('toastMsg').textContent === tr('backInBacklog', 'Alte'), $('toastMsg').textContent); hideToast();
        const t0 = state.tour; state.tour = 1; tourStep(); const pull = tourNow()[0]; state.now = ['Zweite']; state.backlog = ['Alte']; tourStep(); const run = tourNow()[0]; state.tour = t0;
        check('TC57 Rundgang: erst „Weiter mit …“, dann der Timer', pull === 'next' && run === 'timer', [pull, run].join());
        check('TC52 Datum wählen und wieder abwählen', own && off, [own, off].join());
        openAdd(); enter(); check('TC52 Enter im leeren Feld schließt', !isOpen() && started === 1);
        openAdd(); await tick(); $('addOv').classList.remove('kbWait');
        const r = $('addForm').getBoundingClientRect();
        if (barMQ.matches) check('TC52 Blatt bis zum unteren Rand', Math.abs(r.bottom - innerHeight) < 1 && r.left === 0 && Math.abs(r.width - innerWidth) < 1 && $('addOv').getBoundingClientRect().height === innerHeight, [r.left, r.bottom, innerHeight].join());
        check('TC52 Datumsknöpfe groß genug', [...$('addDue').children].every(b => b.getBoundingClientRect().height >= (matchMedia('(pointer: coarse)').matches ? 44 : 36)));
        const low = [], wide = [];
        for (const key of themeIds) { useTheme(key); applyTheme(); setAddDue(day(1)); $('addOk').textContent = tr('addOk'); await tick();
          const base = rgb(THEMES[key].vars['--bg']).slice(0, 3), inp = $('addInput'), ph = getComputedStyle(inp, '::placeholder').color, c0 = inp.style.color;
          inp.style.color = ph; [[inp, 'Platzhalter'], [$('addToday'), 'Heute'], [$('addTomorrow'), 'Morgen an'], [$('addOk'), 'Hinzugefügt'], [$('addGo'), 'Knopf']].forEach(([el, n]) => { const c = contrast(el, base); if (c < 4.5) low.push(`${key} ${n} ${c.toFixed(1)}`); }); inp.style.color = c0;
          if ([...$('addDue').children, $('addForm')].some(b => b.scrollWidth > b.clientWidth + 1)) wide.push(key); }
        check('TC52 Fenster in jedem Theme lesbar', !low.length, low.join(', ')); check('TC52 Nichts läuft über', !wide.length, wide.join(', '));
      } finally { startTimer = s0; close('addOv', true); hideToast(); Object.assign(state, { due: {}, dueRang: {} }); useTheme('papier'); applyTheme(); showView('start'); }
    }

    // TC50 First start: “Let's go” offers five routines; without one: Start (with focus) with the field for the first task open. Esc also ends on Start
    const wWas = $('welcome').classList.contains('open');
    for (const esc of [false, true]) {
      setSimple(false); state.welcomed = false; showView('start'); $('welcome').classList.add('open');
      if (esc) close('welcome');
      else { $('welcomeGo').click(); $('welcomeTpls').firstChild.click(); check('TC50 Doppeltippen wählt keine Routine', $('welcome').classList.contains('open') && $('welcomeTpls').children.length === 5); welcomeAt = -1e9; $('welcomeSkip').click(); }
      await tick();
      const start = !$('welcome').classList.contains('open') && state.welcomed && !state.simple && curView() === 'start', add = $('addOv').classList.contains('open');
      check(`TC50 Erster Start – mit Fokus${esc ? ' (Esc)' : ', Feld für die erste Aufgabe offen'}`, start && add === !esc, [start, add].join());
      close('addOv', true); showView('start');
    }
    {
      const was = [state.routines, state.routOn]; state.routines = []; state.routOn = false; $('welcome').classList.add('open'); $('welcomeGo').click(); welcomeAt = -1e9; $('welcomeTpls').firstChild.click(); await tick();
      check('TC50 Gewählte Routine steht unter Routinen', curView() === 'rout' && state.routOn && !state.simple && state.routines.length === 1 && state.routines[0].steps.length === 5 && !!$('routList').querySelector('.rrow'));
      [state.routines] = was; setRoutOn(was[1]); showView('start');
    }
    $('welcome').classList.toggle('open', wWas);

    // TC65 The tip about dragging waits for the second task
    { showView('board'); const was = state.boardTip, shows = n => { Object.assign(state, { boardTip: false, now: [], backlog: ['Tipp 1', 'Tipp 2'].slice(0, n), later: [] }); renderBoard(); return !$('boardTip').hidden; };
      const got = [0, 1, 2].map(shows); dismissBoardTip(); renderBoard();
      deleteAt('backlog', 0); submitAdd('Tipp 3'); check('TC65 Hinzufügen in der Liste ohne Hinweis, altes „Rückgängig“ ist weg', $('boardOv').classList.contains('open') && !$('toast').classList.contains('show') && !undoSnap && $('added').textContent.includes('Tipp 3'));
      check('TC65 Tipp zum Ziehen erst ab zwei Aufgaben', got.join() === 'false,false,true' && $('boardTip').hidden, got.join()); state.boardTip = was; Object.assign(state, { backlog: [], history: state.history.filter(h => !h.t.startsWith('Tipp ')) }); showView('start'); render(); }

    // TC66 Routines are a switch of their own, also in simple mode; nothing is deleted
    { const keep = JSON.stringify([state.routines, state.now, state.backlog, state.later, state.simple]), see = e => !!e.getClientRects().length, tab = () => see($('tabRout'));
      Object.assign(state, { routines: [{ id: 'zzr', name: 'R', steps: [{ t: 'a', min: 0 }], at: 1 }], now: [], backlog: ['Wartet'], later: [] });
      setRoutOn(false); const off = !tab(); openRoutines(); const shut = curView() !== 'rout'; startRoutine('zzr'); const idle = !state.rrun;
      check('TC66 Routinen aus: kein Tab, kein Start, nichts gelöscht', off && shut && idle && state.routines.length === 1, [off, shut, idle].join());
      setSimple(true); setRoutOn(true); showView('rout'); const on = tab() && !see($('tabStart')) && curView() === 'rout'; startRoutine('zzr'); await tick(); const runs = !!state.rrun && curView() === 'start';
      showView('board'); const mini = !$('rrMini').hidden; $('rrMini').click(); const back = curView() === 'start'; close('routRun'); hideToast(); await new Promise(r => setTimeout(r, 30));
      check('TC66 Einfach mit Routinen: Tab, Ablauf und zurück zur Liste', on && runs && mini && back && !state.rrun && curView() === 'board', [on, runs, mini, back, curView()].join());
      // “With focus” for the first time explains itself once; “Nothing in focus” leads to a task
      state.introSeen = false; showView('opt'); $('modeFull').click(); const intro = $('introOv').classList.contains('open') && $('introBody').querySelectorAll('.flow li').length === 4; $('introGo').click();
      const start = curView() === 'start' && !$('introOv').classList.contains('open'); setSimple(true); showView('opt'); $('modeFull').click(); const once = !$('introOv').classList.contains('open');
      check('TC66 „Mit Fokus“ erklärt sich beim ersten Mal, nur einmal', intro && start && once, [intro, start, once].join());
      showView('start'); render(); $('task').click(); const items = [...$('rowMenu').querySelectorAll('.mi')].map(b => b.textContent); $('rowMenu').querySelector('.mi')?.click();
      check('TC66 „Nichts im Fokus“ antippen: Aufgabe wählen', items[0] === 'Wartet' && state.now.join() === 'Wartet' && !T().running, items.join());
      Object.assign(state, { now: [], backlog: [] }); render(); $('task').click(); check('TC66 Ohne Aufgaben öffnet Antippen das Feld', $('addOv').classList.contains('open')); close('addOv', true);
      const k = JSON.parse(keep); Object.assign(state, { routines: k[0], now: k[1], backlog: k[2], later: k[3] }); if (state.simple !== k[4]) setSimple(k[4]); setRoutOn(true); showView('start'); render(); }

    // TC48 Clear the Done list: closes the list, undo brings everything back, merging doesn't bring old entries back
    {
      const list = [{ t: 'Alt 1', at: 2000, ms: 60000 }, { t: 'Alt 2', at: 1000 }]; Object.assign(state, { history: list, historyDel: 0 }); render();
      openBoard(); $('histBtn').click(); await tick();
      check('TC48 Erledigt ist eine Seite mit Tagen', $('histList').querySelectorAll('.hDay').length === 1 && $('histList').querySelectorAll('.hrow').length === 2 && $('histOv').querySelector('.panel').offsetHeight === innerHeight);
      $('histMenu').click(); const b = $('rowMenu').querySelector('.danger'), box = b.getBoundingClientRect();
      check('TC48 Liste leeren sichtbar', b.textContent === tr('histClear') && box.height > 0 && box.bottom <= innerHeight, `${box.height} / ${box.bottom}`);
      b.click(); await tick();
      check('TC48 Leeren leert und schließt die Liste', !state.history.length && state.historyDel > 0 && $('histBtn').hidden && !$('histOv').classList.contains('open'));
      const m = mergeSync({ ...JSON.parse(syncPayload()), historyDel: 0, history: list }, JSON.parse(syncPayload()));
      check('TC48 Sync holt Geleertes nicht zurück', !m.history.length && m.historyDel === state.historyDel, JSON.stringify(m.history));
      $('undoBtn').click(); await tick();
      check('TC48 Rückgängig holt alles zurück', JSON.stringify(state.history) === JSON.stringify(list) && !state.historyDel && !$('histBtn').hidden);
      showView('start');
    }

    // TC49 The look is synced by default: take over a newer one, keep the own when switched off, never repaint others with the factory look
    {
      const s0 = sync, u0 = JSON.stringify([state.custom, state.customDel]); applyingRemote = true;   // nothing is uploaded meanwhile
      try {
        sync = { code: '', rev: 1, last: null, extra: {}, devices: {} };
        const look = () => JSON.parse(syncPayload()).look;
        Object.assign(state, { syncThemes: true, lookAt: 0, custom: [], customDel: [] });
        useTheme('papier'); state.looks.papier = { mode: 'auto', wallpaper: 'wellen', font: 'Grotesk' }; state.accents.papier = PAPIER_COLORS.light[4]; state.accents.papierDunkel = PAPIER_COLORS.dark[4]; applyTheme();
        check('TC49 Aussehen ab Werk wird nicht verteilt', look() === undefined);
        const nord = { at: Date.now() + 1e6, theme: 'nord', mode: 'dark', wallpaper: 'berge', font: 'Serif', accents: { nord: '#ff0000' }, neu: 1 };
        sync.extra = { look: nord }; applyLook(); applyTheme();
        check('TC49 Neueres Aussehen wird übernommen', themeId() === 'nord' && document.body.dataset.wp === 'berge' && accentFor('nord') === '#ff0000' && look().neu === 1, themeId());
        state.added = ['nord']; applyTheme(); document.querySelector('#store [data-get=dracula]').click();
        check('TC49 Eigene Wahl gilt, auch wenn die Uhr nachgeht', look().theme === 'dracula' && look().at > nord.at);
        $('lookSync').checked = true; $('lookSync').click(); document.querySelector('#themesTop [data-tile=nord]').click();
        check('TC49 Aus: nur dieses Gerät ändert sich', !state.syncThemes && state.theme === 'nord' && look().theme === 'dracula', look().theme);
        $('lookSync').click();
        check('TC49 Wieder an: gemeinsames Aussehen', state.syncThemes && state.theme === 'dracula', state.theme);
        sync.extra = { look: { at: nord.at + 9e6, theme: 'gibtsnicht' } }; applyLook();
        check('TC49 Unbekanntes Theme: bleibt wie es ist und wird weitergereicht', state.theme === 'dracula' && look().theme === 'gibtsnicht');
      } finally { sync = s0; [state.custom, state.customDel] = JSON.parse(u0); $('lookSyncRow').hidden = !sync; }
    }

    // TC55 Notice with “Undo”: swiping left, right or down removes it, a short swipe or one upwards doesn't; the action stays done
    if (touch) {
      Object.assign(state, { now: [], backlog: ['T1', 'T2'], later: [], doneText: null }); showView('board'); render();
      const el = $('toast');
      const swipe = async (dx, dy) => {
        const r = el.getBoundingClientRect(), x = r.left + 40, y = r.top + r.height / 2;
        const fire = (type, X, Y) => { const t = new Touch({ identifier: 1, target: $('toastMsg'), clientX: X, clientY: Y }); $('toastMsg').dispatchEvent(new TouchEvent(type, { bubbles: true, cancelable: true, touches: type === 'touchend' ? [] : [t], changedTouches: [t] })); };
        fire('touchstart', x, y); for (let i = 1; i <= 5; i++) { fire('touchmove', x + dx * i / 5, y + dy * i / 5); await new Promise(r => setTimeout(r, 30)); }
        fire('touchend', x + dx, y + dy); await new Promise(r => setTimeout(r, 260));
      };
      for (const [name, dx, dy, gone] of [['links', -200, 0, true], ['rechts', 200, 0, true], ['unten', 0, 80, true], ['kurz', 25, 0, false], ['oben', 0, -80, false]]) {
        state.backlog = ['T1', 'T2']; render(); deleteAt('backlog', 0); await tick(); await swipe(dx, dy);
        check(`TC55 Hinweis wischen – ${name}`, el.classList.contains('show') === !gone && !undoSnap === gone && state.backlog.join() === 'T2' && !el.getAttribute('style'), `${el.className} ${el.getAttribute('style')}`);
      }
      $('undoBtn').click(); check('TC55 Rückgängig geht danach noch', state.backlog.join() === 'T1,T2', state.backlog.join());
      hideToast(); showView('start');
    }

    // TC84 Holding a row on a phone: a sync meanwhile moves the right task, a second finger leaves no card behind, a slow tap opens the task
    if (touch && barMQ.matches) {
      const wait = ms => new Promise(r => setTimeout(r, ms));
      const fire = (type, el, x, y, id = 7) => el.dispatchEvent(new PointerEvent(type, { bubbles: true, cancelable: true, pointerId: id, pointerType: 'touch', isPrimary: id === 7, button: type === 'pointermove' ? -1 : 0, clientX: x, clientY: y }));
      const mid = t => { const r = boardRow(t).getBoundingClientRect(); return [r.left + 120, r.top + r.height / 2]; };
      const set = () => { closeMenu(); hideToast(); Object.assign(state, { now: ['A'], backlog: ['B'], later: [], doneText: null, notes: {} }); showView('board'); render(); };
      set(); await wait(300);
      let [x, y] = mid('B'); const [, ya] = mid('A');
      fire('pointerdown', boardRow('B'), x, y); await wait(200); fire('pointermove', window, x, ya + 40); await tick();
      check('TC84 Leerer Bereich sieht beim Ziehen leer aus', $('list-backlog').classList.contains('isEmpty') && getComputedStyle(document.querySelector('#boardOv .board')).overflowY === 'hidden');
      state.backlog = ['Neu', 'B']; state.now = ['C', 'A']; render(); fire('pointerup', window, x, ya + 40); await wait(450);
      check('TC84 Sync beim Ziehen: richtige Aufgabe', state.now.join() === 'C,A,B' && state.backlog.join() === 'Neu', state.now + ' | ' + state.backlog);
      set(); [x, y] = mid('A');
      fire('pointerdown', boardRow('A'), x, y); await wait(200); fire('pointerdown', boardRow('B'), x, mid('B')[1], 8); fire('pointerup', window, x, mid('B')[1], 8); fire('pointermove', window, x, y + 20); fire('pointerup', window, x, y + 20); await wait(450);
      check('TC84 Zweiter Finger: keine Karte bleibt hängen', !document.querySelector('.dragGhost, .dropSlot') && !document.body.classList.contains('dragActive') && !$('taskOv').classList.contains('open'));
      // TC87 The gap moves the sections; that must not move the target again: at every height the finger can rest, and there is no height without a target
      set(); Object.assign(state, { backlog: ['B', 'D', 'E'], later: ['F'], laterOpen: false }); render(); [x, y] = mid('E');
      fire('pointerdown', boardRow('E'), x, y); await wait(200); const jumpy = [];
      for (let to = 90; to < innerHeight - 90; to += 12) {
        const seen = new Set(); for (let k = 0; k < 4; k++) { fire('pointermove', window, x, to + k % 2); await tick(); if (k) seen.add([...document.querySelectorAll('.col.over')].map(c => c.dataset.col) + [...document.querySelectorAll('#boardOv .rowi, .dropSlot')].map(e => e.className.includes('dropSlot') ? '|' : e.dataset.i).join('')); }
        if (seen.size > 1 || !document.querySelector('.col.over')) jumpy.push(to);
      }
      check('TC87 Ziehen: das Ziel bleibt ruhig', !jumpy.length, jumpy.join()); fire('pointercancel', window, x, 300); await wait(450);
      set(); [x, y] = mid('A'); fire('pointerdown', boardRow('A'), x, y); await wait(200); fire('pointerup', window, x, y); await wait(450);
      check('TC84 Langsames Antippen öffnet', $('taskOv').classList.contains('open')); close('taskOv', true); await wait(300); showView('start');
    }

    // TC56 “I'll continue here”: leaving a focus that was worked on offers one line for its note; sorting, the simple mode and completing don't ask
    {
      const asks = () => $('toast').classList.contains('show') && $('undoBtn').textContent === tr('resBtn');
      const set = (since = 0) => { hideToast(); Object.assign(state, { now: ['A', 'B'], backlog: ['C'], later: [], doneText: null, spent: {}, notes: { A: '- alt' } }); render(); topSince = since; };
      const type = v => { $('resE').value = v; $('resE').dispatchEvent(new Event('input')); };
      try {
        const cases = { Fokus: [() => setFocus(1), true], Sortieren: [() => moveWithin('now', 0, 1), true], Verschieben: [() => moveTo('now', 0, 'backlog', 0), true],
          'anderer Eintrag': [() => moveTo('now', 1, 'backlog', 0), false], Erledigt: [() => { finishTask(); endPause(); }, false] };
        for (const [name, [fn, want]] of Object.entries(cases)) { set(); fn(); check(`TC56 Fragt nach – ${name}`, asks() === want, $('toastMsg').textContent); }
        set(Date.now()); setFocus(1); check('TC56 Kurz im Fokus: fragt nicht', !asks());
        set(); state.simple = true; setFocus(1); check('TC56 Einfacher Modus: fragt nicht', !asks()); state.simple = false;
        set(); setFocus(1); $('undoBtn').click(); await tick(); $('noteOv').classList.remove('kbWait');
        check('TC56 Feld offen und bereit', $('noteOv').classList.contains('open') && document.activeElement === $('resE') && $('noteE').hidden);
        check('TC56 Tippfläche', [...$('resForm').children].every(e => e.getBoundingClientRect().height >= (matchMedia('(pointer: coarse)').matches ? 44 : 32)), [...$('resForm').children].map(e => e.getBoundingClientRect().height).join());
        type('Absatz 3'); type('Absatz 4');
        check('TC56 Steht einmal oben in der Notiz', state.notes.A === tr('resPre') + 'Absatz 4\n- alt', state.notes.A);
        $('resForm').requestSubmit(); check('TC56 Fertig schließt', !$('noteOv').classList.contains('open'));
        openResume('A'); const pre = $('resE').value; type(''); close('noteOv', true);
        check('TC56 Wieder geöffnet: Text steht da, leeren entfernt nur die Zeile', pre === 'Absatz 4' && state.notes.A === '- alt', pre + ' | ' + state.notes.A);
        openNote(); check('TC56 Normale Notiz unverändert', !$('noteE').hidden && $('resForm').hidden && $('noteOvT').textContent === tr('noteLbl'));
      } finally { close('noteOv', true); noteMode(false); hideToast(); state.simple = false; Object.assign(state, { notes: {}, spent: {} }); showView('start'); render(); }
    }

    // TC58 Tapping the task on Start opens “Edit task”; Start stays the active tab, closing leads back to Start
    Object.assign(state, { now: ['Alt'], backlog: ['Zwei'], later: [], doneText: null, simple: false }); showView('start'); render();
    const onStart = () => curView() === 'start' && $('tabStart').classList.contains('on') && !$('boardOv').classList.contains('open');
    $('task').click(); await tick();
    check('TC58 Tippen auf Start öffnet „Aufgabe bearbeiten“, Start bleibt aktiv', $('taskOv').classList.contains('open') && $('teName').value === 'Alt' && onStart());
    $('teName').value = 'Neu'; $('teName').dispatchEvent(new Event('input')); close('taskOv'); await tick();
    check('TC58 Schließen führt zurück nach Start, neuer Name steht da', !$('taskOv').classList.contains('open') && onStart() && $('task').textContent === 'Neu' && !document.activeElement.closest('.overlay'), $('task').textContent);
    state.now = []; render(); $('task').click(); check('TC58 Ohne Aufgabe öffnet sich nichts', !$('taskOv').classList.contains('open')); close('taskOv', true);

    // TC59 Done and + in one row above the tabs, the time between the task and them; nothing overlaps or is cut off, at every size; the Undo toast sits above Done
    {
      const box = id => $(id).getBoundingClientRect(), bad = [];
      try {
        for (const font of ['Theme', 'OpenDyslexic']) for (const [bs, ts] of [[100, 100], [60, 60], [160, 160]]) for (const mode of ['focus', 'break']) for (const run of [false, true]) {
          Object.assign(state, { now: ['Eins', 'Zwei'], backlog: ['Drei'], later: [], doneText: null, timerOn: true, btnScale: bs, timerScale: ts }); setL('font', font); await document.fonts.ready;
          for (const [k, v] of [['--bs', bs], ['--tms', ts]]) document.documentElement.style.setProperty(k, v / 100);
          resetTimer(); state.timer.mode = mode; if (run) startTimer(); showView('start'); render(); renderTimer(); await tick();
          const t = box('timer'), d = box('done'), a = box('add'), at = `${font} ${bs}/${ts} ${mode}${run ? ' läuft' : ''}`;
          const seen = ['tStart', 'tMode', 'tTime'].filter(id => $(id).getClientRects().length).map(box);
          if (d.width < 2 * a.width || d.height < 34 || d.top < innerHeight / 2 || Math.abs(d.top - a.top) > 2) bad.push(at + ': Erledigt und + nicht in einer Reihe');
          if (d.right > a.left - 4 || d.left < 0 || a.right > innerWidth || d.bottom > box('tabbar').top || a.bottom > box('tabbar').top) bad.push(at + ': Reihe passt nicht');
          if (t.top < box('task').bottom - 1 || t.bottom > d.top || t.left < 0 || t.right > innerWidth) bad.push(at + `: Zeit nicht zwischen Aufgabe und Erledigt (${Math.round(t.top)}–${Math.round(t.bottom)} / ${Math.round(box('task').bottom)}–${Math.round(d.top)})`);
          if (seen.some((b, k) => b.right > t.right + 1 || b.left < t.left - 1 || (k && seen[k - 1].right > b.left + 1))) bad.push(at + ': Timer abgeschnitten');
          undoable('x'); await tick(); if (box('toast').bottom > d.top) bad.push(at + ': Rückgängig verdeckt den Knopf'); hideToast();
        }
      } finally {
        setL('font', 'Theme'); const b = JSON.parse(backup); for (const [k, v] of [['--bs', b.btnScale], ['--tms', b.timerScale]]) document.documentElement.style.setProperty(k, (v || 100) / 100);
        resetTimer(); renderTimer();
      }
      check('TC59 Erledigt und + unten, Zeit unter der Aufgabe, in jeder Größe', !bad.length, bad.join('; '));
    }

    // TC79 The fonts that come as files load in the weight of the task and have umlauts and digits
    for (const f of ['Grotesk', 'Fraunces', 'Instrument', 'Syne', 'Basteleur', 'Inter', 'Nunito', 'Oswald', 'Bitter', 'Caveat']) {
      const got = await document.fonts.load(`${FONT_W[f] || 600} 16px ${FONTS[f]}`, 'Äöüß 0123');
      check(`TC79 Schrift lädt – ${f}`, got.length > 0 && !!document.querySelector(`#fonts button[data-f="${f}"]`), String(got.length));
    }

    // TC57 Easy-to-read fonts: load, reach every text (also where a theme sets its own font), and the task loses capitals; another font undoes it
    {
      const own = state.theme, ff = (el, p) => getComputedStyle(el, p).fontFamily;
      try {
        useTheme('taktik');
        for (const f of FONTS_EASY) {
          setL('font', f); await tick();
          const loaded = (await Promise.all([400, 700].map(w => document.fonts.load(`${w} 16px ${FONTS[f]}`)))).every(l => l.length);
          const bad = ['#task', '#tTime', '#done', '#boardBtn', '#tabStart', '.statLabel', '#mTime', '#rrTime'].filter(s => { const el = document.querySelector(s); return el && ff(el) !== ff(document.body); });
          if (ff(document.querySelector('.info'), '::after') !== ff(document.body)) bad.push('.info::after');
          check(`TC57 Gut lesbare Schrift – ${f}`, loaded && !bad.length && getComputedStyle($('task')).textTransform === 'none', `geladen ${loaded} ${bad.join(', ')}`);
          check(`TC57 Auswahl markiert – ${f}`, document.querySelectorAll('.fontPick button[aria-pressed=true]').length === 1 && document.querySelector('#fontsEasy button.active')?.dataset.f === f);
        }
        // the longest word stays in one piece
        state.now = ['Illustration für Il Milano prüfen']; render(); await tick(); fitTask(); await tick();
        const tx = [...$('task').childNodes].find(n => n.nodeType === 3 && n.length > 12), rg = document.createRange();
        if (tx) { rg.setStart(tx, 0); rg.setEnd(tx, 12); }
        check('TC57 Langes Wort bricht nicht', !!tx && new Set([...rg.getClientRects()].map(r => Math.round(r.top))).size === 1);
        // a long task scrolls instead of running under the fixed Done button or, on phones, the timer bar
        state.now = ['Illustration für den neuen Kunden in Mailand prüfen und danach verschicken']; render(); await tick(); fitTask(); await tick();
        $('stage').scrollTop = 1e6; await tick();
        const nb = $('notes').getBoundingClientRect().bottom, dt = Math.min(...['done', 'timer'].map(id => $(id)).filter(e => e.getClientRects().length && e.id === 'done').map(e => e.getBoundingClientRect().top));
        check('TC57 Lange Aufgabe nicht unter Erledigt oder Timer', nb <= dt + 1, `${Math.round(nb)} / ${Math.round(dt)}`); $('stage').scrollTop = 0;
        setL('font', 'Theme'); check('TC57 Zurück zum Theme', !document.body.classList.contains('easyRead') && ff($('done')).includes('Space Mono') && getComputedStyle($('task')).textTransform === 'uppercase');
      } finally { delete state.looks[state.theme].font; state.theme = own; applyTheme(); }
    }

    // TC83 Done stays reachable with a long note: fixed, and not inside the scrolling stage (iOS cuts it off there)
    { const keep = JSON.stringify(state); Object.assign(state, { simple: false, now: ['Lang'], backlog: [], later: [], doneText: null, noteAll: true, notes: { Lang: Array.from({ length: 30 }, (_, i) => `- [ ] Schritt ${i}`).join('\n') } }); applySimple(); showView('start'); render(); await tick();
      const d = $('done').getBoundingClientRect(), hit = document.elementFromPoint(d.left + d.width / 2, d.top + d.height / 2);
      check('TC83 Erledigt bleibt bei langer Notiz', !$('stage').contains($('done')) && d.height >= 44 && d.bottom <= innerHeight && $('done').contains(hit), `${Math.round(d.top)}–${Math.round(d.bottom)}`);
      // TC83 Keyboard (simulated) on a phone: a step's name, duration and Done stay above it
      if (innerWidth <= 600) {
        const r = document.documentElement.style, kb = Math.round(innerHeight * .42);
        state.routOn = true; applySimple(); showView('rout'); editRoutine(null); openStep($('reSteps').lastElementChild || (() => { $('reAdd').click(); return $('reSteps').lastElementChild; })());
        kbReady(); r.setProperty('--kb', kb + 'px'); r.setProperty('--vvH', innerHeight - kb + 'px'); document.body.classList.add('kbUp'); await tick();
        const box = ['stText', 'stMin', 'stDone'].map(id => $(id).getBoundingClientRect()), top = $('stepOv').querySelector('.panel').getBoundingClientRect().top;
        check('TC83 Schritt: Felder und Fertig über der Tastatur', top >= 0 && box.every(b => b.height && b.top >= top && b.bottom <= innerHeight - kb), box.map(b => Math.round(b.bottom)).join() + ` ≤ ${innerHeight - kb}`);
        document.body.classList.remove('kbUp'); fitVV(); close('stepOv', true); close('routEdOv', true);
      }
      Object.assign(state, JSON.parse(keep)); save(); applySimple(); showView('start'); render(); }

    // TC60 iPhone: tapping the time opens a sheet with two wheels, no keyboard; saved when it closes, the switch turns the timer off
    if (innerWidth <= 600) {
      Object.assign(state, { now: ['Eins'], backlog: [], later: [], doneText: null, timerOn: true, focusMin: 10, breakMin: 5 }); resetTimer(); showView('start'); render(); renderTimer(); await tick();
      const [f, b] = document.querySelectorAll('.whl'), mid = w => { const r = w.getBoundingClientRect(), o = w.querySelector('.on').getBoundingClientRect(); return Math.abs((r.top + r.bottom) / 2 - (o.top + o.bottom) / 2) < 2; };
      const at = async (w, v) => { w.scrollTop = (v - 1) * 44; await tick(); };
      $('tTime').click(); await tick();
      check('TC60 Blatt offen, Räder stehen auf den Werten', $('durOv').classList.contains('open') && $('tEdit').hidden && f.querySelector('.on').textContent === '10' && b.querySelector('.on').textContent === '5' && mid(f) && mid(b) && !document.activeElement.matches('input'), `${f.querySelector('.on').textContent} / ${b.querySelector('.on').textContent}`);
      const p = $('durOv').querySelector('.panel').getBoundingClientRect(), k = $('durOk').getBoundingClientRect();
      check('TC60 Blatt passt auf den Bildschirm', p.top >= 0 && Math.abs(p.bottom - innerHeight) < 1 && k.bottom <= innerHeight && k.height >= 44, `${Math.round(p.top)}–${Math.round(p.bottom)}`);
      await at(f, 32); await at(b, 7); const before = state.focusMin; $('durOk').click();
      check('TC60 Erst beim Schließen gespeichert', before === 10 && state.focusMin === 32 && state.breakMin === 7 && $('tTime').textContent === '32:00', `${before} → ${state.focusMin} / ${state.breakMin}`);
      startTimer(); state.timer.endsAt -= 20 * 60000; $('tTime').click(); await tick(); await at(f, 1); await at(f, 45);
      check('TC60 Drehen beendet den laufenden Timer nicht', T().running && T().mode === 'focus'); close('durOv');
      check('TC60 Laufender Timer übernimmt die neue Dauer', T().running && Math.abs(remaining() - 25 * 60000) < 3000, String(Math.round(remaining() / 1000)));
      $('tTime').click(); f.dispatchEvent(new KeyboardEvent('keydown', { key: 'End', bubbles: true })); await tick(); check('TC60 Tasten und Obergrenze', f.getAttribute('aria-valuenow') === '240', f.getAttribute('aria-valuenow'));
      await at(f, 45); $('durOn').click(); close('durOv'); check('TC60 Schalter blendet den Timer aus', !state.timerOn && $('timer').hidden);
      resetTimer(); state.timerOn = true; applyTimerSettings(); renderTimer();
    }

    // TC61 Help starts with the workflow picture, but not in simple mode (one list, nothing to pick); it stays inside the panel
    { const was = state.simple;
      state.simple = false; showHelp(); await tick();
      const fl = $('helpBody').querySelector('.flow'), box = $('helpBody').getBoundingClientRect();
      const wide = [...fl.querySelectorAll('*')].filter(e => { const r = e.getBoundingClientRect(); return r.width && (r.right > box.right + 1 || r.left < box.left - 1); });
      check('TC61 So geht’s beginnt mit dem Ablauf', $('helpBody').firstElementChild === fl && fl.querySelectorAll('.fTxt').length === 3 && !wide.length, `${wide.length} ragen heraus`);
      close('helpOv'); state.simple = true; showHelp();
      check('TC61 Einfacher Modus ohne Ablauf', !$('helpBody').querySelector('.flow')); close('helpOv'); state.simple = was; }

    // TC62 Which browser can install: iPhone browsers known to offer it, everything else goes to Safari or Chrome
    { const i = 'Mozilla/5.0 (iPhone; CPU iPhone OS 18_7 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) ', a = 'Mozilla/5.0 (Linux; Android 16; K) AppleWebKit/537.36 (KHTML, like Gecko) ', end = ' Mobile/15E148 Safari/604.1';
      const bad = [[i + 'Version/27.0' + end, 1, 'safari'], [i + 'CriOS/147.0.0.0' + end, 1, 'chrome'], [i + 'FxiOS/150.0' + end, 1, 'menu'], [i + 'Version/18.0 EdgiOS/147.0.0.0' + end, 1, 'menu'], [i + 'Version/27.0' + end + ' Ddg/27.0', 1, ''],
        [i + 'Version/27.0 Brave/1' + end, 1, ''], [i + 'Version/27.0' + end + ' Brave/1', 1, ''], [i + 'GSA/400.0' + end, 1, ''], [i + 'Mobile/15E148 Instagram 400.0', 1, ''], [i.replace('18_7', '16_3') + 'CriOS/110.0' + end, 1, ''], [i.replace('18_7', '16_3') + 'Version/16.3' + end, 1, 'safari'],
        ['Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/27.0 Safari/605.1.15', 1, 'safari'],
        [a + 'Chrome/147.0.0.0 Mobile Safari/537.36', 0, 'menu'], [a.replace('; K', '; K; wv') + 'Version/4.0 Chrome/147.0.0.0 Mobile Safari/537.36', 0, ''], ['Mozilla/5.0 (Android 16; Mobile; rv:150.0) Gecko/150.0 Firefox/150.0', 0, 'menu'], [a + 'Chrome/147.0.0.0 Mobile DuckDuckGo/5 Safari/537.36', 0, '']].filter(([ua, ios, want]) => instKind(ua, !!ios, false) !== want);
      check('TC62 Browser erkannt: wer installieren kann und wer nicht', !bad.length, bad.map(b => b[0].slice(-40)).join(' | ')); }

    // TC62 Install from the browser: entry only on phones and tablets in the browser; steps for this device, or the browser's own dialog when it offers one
    { const can = instCan(), evt = instEvt; instEvt = null; showView('opt'); setGo('main', false); renderInstall(); await tick();
      check('TC62 Eintrag nur im Browser auf Handy und Tablet', vis($('instOpen')) === can, String(can));
      if (can && !instInApp()) {
        const had = sync; sync = null; $('instOpen').click(); await tick();
        check('TC62 iPhone mit Aufgaben: erst mitnehmen anbieten', vis($('instAlt')) === instIos() && ($('instGo').textContent === tr('instTake')) === instIos(), $('instGo').textContent);
        if (instIos()) { $('instAlt').click(); await tick(); }
        const p = $('instOv').querySelector('.panel').getBoundingClientRect();
        const path = instPath();
        check('TC62 Anleitung passt auf den Bildschirm', $('instOv').classList.contains('open') && $('instSteps').children.length === (path || tr(instIos() ? 'instIos' : 'instAnd')).length && p.top >= 0 && p.bottom <= innerHeight + 1, `${Math.round(p.top)}–${Math.round(p.bottom)}`);
        if (film) {
          const st = film.stage, t = film.t; await new Promise(r => setTimeout(r, 200)); const ran = film.t > t; st.click(); const held = film.t; await new Promise(r => setTimeout(r, 120));
          check('TC62 Animation läuft und lässt sich anhalten', ran && film.t === held && st.getAttribute('aria-label') === tr('instPlay'), `${t} → ${film.t}`); st.click();
          const off = film.all.slice(0, film.n).filter((k, i) => { instDraw(i * 2 + 1); const h = film.sc[i].querySelector('[data-hit]').getBoundingClientRect(), r = film.tap.getBoundingClientRect(), x = r.left + r.width / 2, y = r.top + r.height / 2; return x < h.left || x > h.right || y < h.top - 2 || y > h.bottom + 20; });
          check('TC62 Tipp-Punkt trifft in jedem Schritt die richtige Stelle', !off.length, off.join());
        }
        close('instOv'); sync = had;
        let asked = 0; instEvt = { prompt: async () => { asked++; }, userChoice: Promise.resolve({ outcome: 'dismissed' }) }; $('instOpen').click(); await tick();
        check('TC62 Dialog des Browsers statt Anleitung, nur einmal', asked === 1 && !instEvt && !$('instOv').classList.contains('open'), String(asked));
      }
      instEvt = evt; renderInstall(); showView('start'); }

    // TC72 iPhone: the sync code goes along into the app; pasting a code there needs no typing, and a wrong one says so
    { instCode = '0123456789abcdefghjkmnpqrs'; renderInstall(); const go = $('instGo').textContent, alt = $('instAlt').textContent; instCode = ''; renderInstall();
      check('TC72 Anleitung mit Code', instInApp() || go === tr('copyCode') && alt === tr('instStay'), go);
      check('TC72 Code aus Link und aus Text', codeFrom('https://x/#sync=0123456789abcdefghjkmnpqrs') === codeFrom('0123 4567 89ab cdef ghjk mnpq rs'));
      openConnect(); connectWith('Milch kaufen'); await tick();
      check('TC72 Falscher Code: Hinweis und Feld', $('conOv').classList.contains('open') && vis($('conMsg')) && vis($('conInput')) && $('conSteps').children.length === 3); close('conOv'); }

    // TC75 A running routine is built like Start: exactly one large coloured button, the rare actions behind ⋯, a double tap counts once
    { const keep = JSON.stringify(state); state.routOn = true; state.routines = [{ id: 'zzrun', name: 'Lauf', at: 1, steps: [{ t: 'Eins', min: 5 }, { t: 'Zwei', min: 0 }, { t: 'Drei', min: 1, opt: 1 }] }]; state.rrHint = 1; state.rrun = null;
      Object.assign(state, { simple: false, timerOn: false, now: ['Eins'] }); applySimple(); showView('start'); render(); await tick();
      startRoutine('zzrun'); await tick();
      const seen = e => e.getClientRects().length > 0, big = () => [...$('routRun').querySelectorAll('.rGo')].filter(seen).map(e => e.id).join();
      const b1 = big(), btns = [...$('routRun').querySelectorAll('button')].filter(seen).map(e => e.id).join();
      check('TC75 Ablauf: ein großer Knopf, sonst Pfeil, ⋯, Pause, zurück, überspringen', b1 === 'rrDone' && btns === 'rrLeave,rrMore,rrPlay,rrBack,rrDone,rrSkip' && $('rrBack').disabled, btns);
      { const box = id => $(id).getBoundingClientRect(), b = box('rrBack'), d = box('rrDone'), k = box('rrSkip'), t = box('rrTimer'), n = box('rrNext'), st = box('rrStep');
        check('TC75 Ablauf wie in der iPhone-App: Zeit unter dem Schritt, unten zurück, Erledigt, überspringen in einer Reihe, keine Tab-Leiste', getComputedStyle($('tabbar')).visibility === 'hidden' && t.top >= st.bottom - 1 && n.top >= t.bottom - 1 && n.bottom <= d.top && Math.abs(b.top - d.top) < 2 && Math.abs(k.top - d.top) < 2 && b.right < d.left && d.right < k.left && b.left >= 0 && k.right <= innerWidth && d.bottom <= innerHeight, [t.top, n.top, d.top, b.left, k.right].map(Math.round).join());
        $('rrLeave').click(); await tick(); const there = curView() === 'board' && !$('rrMini').hidden && getComputedStyle($('tabbar')).visibility === 'visible' && !!state.rrun; $('rrMini').click(); await tick();
        check('TC75 Pfeil führt zum Board, die Leiste dort zurück', there && curView() === 'start', curView());
        const opt = key => { $('rrMore').click(); [...$('rowMenu').querySelectorAll('.mi')].find(e => e.textContent.endsWith(tr(key))).click(); };
        opt('timerSwitch'); opt('routShowNext'); await tick(); const off = !seen($('rrTimer')) && !seen($('rrNext')); opt('timerSwitch'); opt('routShowNext'); await tick();
        const fs = parseFloat(getComputedStyle($('rrStep')).fontSize); opt('routLarger'); const big1 = parseFloat(getComputedStyle($('rrStep')).fontSize); opt('routSmaller');
        check('TC75 ⋯: Zeit und nächster Schritt aus und an, Schriftgröße', off && seen($('rrTimer')) && seen($('rrNext')) && big1 > fs, [off, fs, big1].join()); }
      $('rrMore').click(); await tick(); const m1 = [...$('rowMenu').querySelectorAll('.mi')].map(e => e.textContent); $('rowMenu').querySelector('.mi').click();
      check('TC75 ⋯: eine Minute mehr, Routine beenden', m1[0] === tr('routPlusTitle') && m1.at(-1) === tr('routStop') && !m1.includes(tr('routBackTitle')) && rrLeft() > 5.5 * 60000, m1.join(' | '));
      $('rrDone').click(); check('TC75 Zweiter Tipp direkt danach zählt nicht', rrTwice({ isTrusted: true }) && state.rrun.i === 1, String(state.rrun.i));
      await tick(); check('TC75 Schritt ohne Minuten: keine Zeit', !seen($('rrTimer')) && seen($('rrSkip')));
      $('rrBack').click(); check('TC75 Zurück: vorheriger Schritt', state.rrun.i === 0, String(state.rrun.i));
      rrAdvance('d'); rrAdvance('s'); rrAdvance('d'); await tick();
      check('TC75 Abschluss: ein großer Knopf, Zeiten zugeklappt, Schritt nachholen', big() === 'rrClose' && !$('rrTimes').open && seen($('rrRedo')) && !seen($('rrMore')), big());
      $('rrClose').click(); await tick();
      editRoutine('zzrun'); await tick(); openStep($('reSteps').children[1]); await tick(); $('stMore').click(); await tick();
      const m2 = [...$('rowMenu').querySelectorAll('.mi')]; m2[0].click(); await tick();
      check('TC75 Schritt ⋯: nach oben, nach unten, duplizieren, entfernen', m2.length === 4 && $('reSteps').firstElementChild._s.t === 'Zwei', m2.map(e => e.textContent).join(' | '));
      close('stepOv', true); rEd = null; close('routEdOv', true); close('routOv', true); hideToast(); Object.assign(state, JSON.parse(keep)); applySimple(); save(); showView('start'); }

    // TC73 Undo after a sync: takes back what was done here, keeps what came from the other device
    { const keep = JSON.stringify(state), wasSync = sync; sync = null; state.simple = false; state.later = []; state.now = []; state.backlog = ['Milch', 'Brot']; state.history = []; state.notes = {}; save();
      const theirs = o => ({ ...JSON.parse(syncPayload()), ...o });
      deleteAt('backlog', 0); applySync(theirs({ backlog: ['Brot', 'Von B'], notes: { 'Von B': 'wichtig' } })); $('undoBtn').click();
      check('TC73 Rückgängig nach Sync: gelöschte Aufgabe zurück, neue bleibt', ['Milch', 'Brot', 'Von B'].every(t => state.backlog.includes(t)) && state.backlog.length === 3 && state.notes['Von B'] === 'wichtig', state.backlog.join());
      undoable('x'); state.history = []; state.historyDel = 5; applySync(theirs({ historyDel: 5 })); $('undoBtn').click();
      check('TC73 Rückgängig nach „Liste leeren“ und Sync: nicht mehr geleert', !state.historyDel, String(state.historyDel));
      Object.assign(state, JSON.parse(keep)); sync = wasSync; save(); hideToast(); }

    // TC74 Task names that are also names of built-in JavaScript properties
    { const keep = JSON.stringify(state), names = ['constructor', 'toString', '__proto__']; state.now = []; state.backlog = [...names]; state.later = []; state.simple = false; save();
      let err = ''; try { openBoard(); } catch (e) { err = e.message; } await tick();
      check('TC74 Aufgaben mit besonderen Namen: Board funktioniert', !err && document.querySelectorAll('#boardOv .rowi').length === 3, err);
      state.notes.constructor = 'Notiz'; save(); state.notes = JSON.parse(JSON.stringify(state.notes));
      check('TC74 Notiz an so einer Aufgabe bleibt', state.notes.constructor === 'Notiz' && !state.notes.toString, String(state.notes.constructor));
      close('boardOv', true); Object.assign(state, JSON.parse(keep)); save(); showView('start'); }

    // TC86 Swiping a row on a phone: right = done, left = delete, a short swipe shows the button, back again does nothing
    if (matchMedia('(pointer: coarse)').matches) { const keep = JSON.stringify(state), wait = ms => new Promise(r => setTimeout(r, ms)), row = n => document.querySelectorAll('#boardOv .rowi')[n];
      Object.assign(state, { simple: false, now: [], backlog: ['A', 'B', 'C'], later: [], doneText: null, history: [], routines: [] }); save(); applySimple(); render(); showView('board'); await wait(50);
      const swipe = async (el, ...xs) => { const ev = (type, x) => { const t = new Touch({ identifier: 1, target: el, clientX: 150 + x, clientY: 300 }); el.dispatchEvent(new TouchEvent(type, { bubbles: true, cancelable: true, touches: type === 'touchend' ? [] : [t], changedTouches: [t] })); };
        ev('touchstart', 0); for (const x of xs) { ev('touchmove', x); await wait(30); } await wait(150); ev('touchend', xs.at(-1)); await wait(300); };
      await swipe(row(0), 20, 120, 220); check('TC86 Weit nach rechts: erledigt', state.backlog.join() === 'B,C' && state.history[0]?.t === 'A', state.backlog.join());
      await swipe(row(0), 20, 80); const b = row(0).querySelector('.swDone'); check('TC86 Kurz nach rechts: Knopf „Erledigt“', b?.textContent === tr('doneBtn') && state.backlog.length === 2 && b.getBoundingClientRect().right > 80, b?.textContent);
      b?.click(); await wait(300); check('TC86 Knopf erledigt', state.backlog.join() === 'C' && state.history[0]?.t === 'B', state.backlog.join());
      await swipe(row(0), 20, 120, 10); check('TC86 Zurückgeschoben: nichts passiert', state.backlog.join() === 'C' && !row(0).querySelector('.swDel'), state.backlog.join());
      await swipe(row(0), -20, -150, -290); check('TC86 Weit nach links: gelöscht', !state.backlog.length && state.history.length === 2, state.backlog.join());
      hideToast(); Object.assign(state, JSON.parse(keep)); applySimple(); save(); render(); showView('start'); }

    // TC85 Newer colours: apps that only know the first six must neither break nor lose them
    { const keep = JSON.stringify(state), wasSync = sync; sync = null; Object.assign(state, { now: [], backlog: ['Eins', 'Zwei', 'Drei'], later: [], doneText: null, colors: {}, shades: {}, routines: [] });
      setColor('Eins', 'pink'); setColor('Zwei', 'gray'); setColor('Drei', 'teal');
      const out = JSON.parse(syncPayload()), six = ['red', 'orange', 'yellow', 'green', 'blue', 'purple'];
      check('TC85 colors enthält nur die sechs alten Farben', COLOR_KEYS.every(k => { setColor('Eins', k); return colorOf('Eins') === k && [undefined, ...six].includes(state.colors.Eins); }), JSON.stringify(state.colors));
      applySync({ ...out, colors: { ...out.colors, Drei: 'red' } });   // written by such an app, which chose a new colour for the third
      check('TC85 Sync: neue Farben bleiben, neue Wahl zählt', [colorOf('Eins'), colorOf('Zwei'), colorOf('Drei')].join() === 'pink,gray,red' && !state.shades.Drei, JSON.stringify([state.colors, state.shades]));
      renameTask('backlog', 0, 'Neu'); const m = mergeSync(out, JSON.parse(syncPayload()), out);
      check('TC85 Umbenennen und Zusammenführen', m.shades.Neu === 'pink' && m.colors.Neu === 'red' && m.colors.Drei === 'red' && !m.shades.Drei, JSON.stringify([m.colors, m.shades]));
      const link = await unpackTasks(await packTasks()); check('TC85 Link nimmt neue Farben mit', link.shades.Neu === 'pink', JSON.stringify(link.shades));
      editRoutine(null, { name: 'R', color: 'blue', shade: 'indigo', steps: [{ t: 'a', min: 1 }] }); close('routEdOv'); await tick();
      check('TC85 Routine: Farbe in zwei Feldern', state.routines[0]?.color === 'blue' && state.routines[0].shade === 'indigo', JSON.stringify(state.routines));
      closeRoutPages(); close('routOv', true); Object.assign(state, JSON.parse(keep)); sync = wasSync; save(); hideToast(); showView('start'); }

    // TC11 Document language matches the UI
    check('TC11 html lang gesetzt', /^(de|en)/.test(document.documentElement.lang), document.documentElement.lang);
  } finally {
    Object.assign(state, JSON.parse(backup)); applySimple();
    applyTheme(); render?.(); updateStep(); noAnim.remove(); applyingRemote = false;
  }
  if (!globalThis.CHECK_THEMES) console.table(results);
  const failed = results.filter(r => r.Ergebnis !== 'ok');
  return `${results.length - failed.length}/${results.length} ok` + (failed.length ? ' – Fehler: ' + failed.map(f => `${f.Test} (${f.Info})`).join('; ') : '');
})();
