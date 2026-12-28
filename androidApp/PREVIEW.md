**Alpha zum Ausprobieren** der neuen, nativen Android-App (Kotlin, Jetpack Compose). Sie installiert sich als „Mono Preview“ **neben** der bisherigen Mono-App und ändert an ihr nichts.

**Installieren:** `Mono-Preview-alphaN.apk` unten auf dem Telefon antippen, „Aus dieser Quelle zulassen“ bestätigen.

**Ab Alpha 8 neuer Signaturschlüssel (Sicherheit):** Der alte Schlüssel lag öffentlich im Repo. Wer Alpha 7 oder älter installiert hat, sichert die Aufgaben per Sync, deinstalliert Mono Preview einmal und installiert dann die neue Alpha.

**Wichtig, einmalig (alte Alphas 1–4):** Ist noch eine Mono Preview Alpha 1–4 installiert, diese zuerst deinstallieren (Einstellungen → Apps → Mono Preview → Deinstallieren; Aufgaben vorher per Sync sichern). Die alten Alphas hatten jedes Mal einen anderen Signaturschlüssel, deshalb lehnt Android das Drüberinstallieren ab. Ab Alpha 5 ist der Schlüssel fest: künftige Alphas installieren sich ohne Deinstallieren über die alte.

**Neu in Alpha 8:** die App kann jetzt fast alles, was die Web-App und die iPhone-App können.
- **Aufgaben:** eine Seite für Name, Notiz (Listen, fett, unterstrichen, durchgestrichen), Symbol, Farbe, Fälligkeit und Erinnerung. Ein Datum im Text („morgen 15 Uhr“) wird erkannt.
- **Einfacher Modus:** eine Liste statt Board und Timer. So beginnen neue Nutzer; wer von Alpha 7 kommt, behält Board und Timer.
- **Routinen:** Vorlagen, eigene Routinen, Ablauf Schritt für Schritt mit Timer, Kurzfassung, Erinnerung, Vorlesen
- **Aussehen:** Akzentfarbe, Schrift und bewegter Hintergrund je Theme, eigene Themes, gut lesbare Schriften (Atkinson, Lexend, OpenDyslexic), auf Wunsch gleich auf allen Geräten
- **Außerhalb der App:** Widget für den Startbildschirm, laufender Timer als Benachrichtigung mit Pause und Weiter, „Neue Aufgabe“ in den Schnelleinstellungen und beim langen Drücken auf das App-Symbol
- **Einstieg:** Willkommen, kurze Tour, der Ablauf als Bild in „So geht’s“
- **Anders als bisher:** Eine neue Aufgabe startet den Timer nicht mehr von selbst und kommt in „Als Nächstes“.

**Was sie außerdem kann**
- Start: eine Aufgabe groß, Erledigt → kurze Pause → nächste Aufgabe, Rückgängig
- Timer: Fokus und Pause, Dauer durch Antippen der Zeit ändern, Alarm mit Ton und Vibration auch bei geschlossener App (abschaltbar), Display bleibt an
- Board: Jetzt / Als Nächstes / Irgendwann, Ziehen zum Sortieren, Erledigt-Liste mit Wiederherstellen
- Sync mit der Web-App (Code, QR-Code, Geräteliste), „Auf anderem Gerät weitermachen“ per QR/Link
- Sperre von Seiten während des Fokus, Text aus anderen Apps teilen → „Als Nächstes“, Deutsch/Englisch
- Noch nicht: Sperre des ganzen Geräts, Farbauswahl für das App-Symbol

**Neu in Alpha 7:** Optionen → Sync zeigt die verbundenen Geräte (dieses umbenennen, andere entfernen); ein auf einem anderen Gerät entferntes Telefon meldet sich selbst ab. Die APK heißt jetzt `Mono-Preview-alpha7.apk`.

**Seit Alpha 6:** Sprache umschalten (Optionen → App), „Auf anderem Gerät weitermachen“ (QR-Code oder Link, wie in der Web-App; ein solcher Link öffnet sich auch in der App), „Alles zurücksetzen“ (zweimal tippen, Rückgängig möglich), „App teilen“, Benachrichtigung am Ende einer Phase abschaltbar, Hinweis in den Optionen, wenn eine neuere Alpha da ist. Sync schreibt jetzt die Format-Version und überschreibt nichts, was eine neuere Mono-Version geschrieben hat.

**Seit Alpha 5:** fester Signaturschlüssel und steigende Versionsnummer, damit Updates sich installieren lassen.

**Seit Alpha 4:** Board per Ziehen ordnen (Aufgabe gedrückt halten, dann ziehen), „Als Nächstes leeren“, Timer-Zeit antippen ändert die Dauer, ruhige Ansicht (Knopf mit den vier Ecken oder nach 30 s Fokus von selbst), Größe der Aufgabe mit Aa oder zwei Fingern, „So geht’s“ in den Einstellungen, an einem neuen Tag öffnet sich das Board zum Aufräumen, Display bleibt an, solange der Timer läuft.

**Seit Alpha 3:** sieht aus wie die Web-App: alle Themes (Optionen → Aussehen), ihre Schriften, Tab-Leiste unten, Timer-Pille und das Board mit Karten.

**Was zu testen ist**
- Alpha 8: Widget auf den Startbildschirm legen (App-Symbol oder Startbildschirm lange drücken → Widgets) und dort Pause und Weiter tippen; Fokus starten, App verlassen → läuft die Zeit in der Benachrichtigung mit?
- Alpha 8: Aufgabe mit „morgen 15 Uhr“ anlegen → Datum und Erinnerung; eine Routine aus einer Vorlage durchlaufen; Akzentfarbe, Schrift und Hintergrund wechseln → kommt es in der Web-App an?
- Alpha 7: Sync an → Geräteliste in Web-App und App vergleichen; App umbenennen; in der Web-App das Telefon entfernen → meldet sich die App ab?
- Alpha 6: Sprache wechseln; in der Web-App „Auf anderem Gerät weitermachen“ → QR-Code mit dem Telefon scannen, Link mit Mono Preview öffnen; umgekehrt den QR-Code der App mit dem Laptop scannen; Alles zurücksetzen und Rückgängig
- Board: Aufgaben gedrückt halten und ziehen – innerhalb einer Spalte, in andere Spalten, nach oben in „Jetzt“, bei langen Listen an den Rand
- Start: Zeit antippen, Dauer ändern; ruhige Ansicht an und aus; mit zwei Fingern zoomen
- Aussehen: Themes durchklicken, hell/dunkel/automatisch, Board und Start in jedem Theme
- Sync: Einstellungen → Sync → Code eingeben oder QR-Code der Web-App scannen; Änderungen kommen in beide Richtungen an
- Timer: Fokus starten, App schließen – klingelt, vibriert und benachrichtigt sie am Ende?
- Sperre → Seiten: sind YouTube & Co. während des Fokus gesperrt?
- Text aus einer anderen App an „Mono Preview“ teilen → landet in „Als Nächstes“

**Bekannt**
- Die Sperre des ganzen Geräts geht in der Preview nicht (sie ist kein Geräteinhaber); die kommt mit der fertigen Version, die die bisherige App ersetzt.
- Die Preview hat eigenen Speicher: Aufgaben am besten per Sync holen.
- Noch ohne die gezeichneten Extras einzelner Themes (Körnung bei Papier, Sucherecken bei Taktik, Bauhaus-Balken).

Paket `app.mono.android.preview` · Android 9 oder neuer
