**Alpha zum Ausprobieren** der neuen, nativen Android-App (Kotlin, Jetpack Compose). Sie installiert sich als „Mono Preview“ **neben** der bisherigen Mono-App und ändert an ihr nichts.

**Installieren:** `Mono-Preview.apk` unten auf dem Telefon antippen, „Aus dieser Quelle zulassen“ bestätigen.

**Wichtig, einmalig:** Ist schon eine ältere Mono Preview (Alpha 1–4) installiert, diese zuerst deinstallieren (Einstellungen → Apps → Mono Preview → Deinstallieren; Aufgaben vorher per Sync sichern). Die alten Alphas hatten jedes Mal einen anderen Signaturschlüssel, deshalb lehnt Android das Drüberinstallieren ab. Ab Alpha 5 ist der Schlüssel fest: künftige Alphas installieren sich ohne Deinstallieren über die alte.

**Neu in Alpha 5:** fester Signaturschlüssel und steigende Versionsnummer, damit Updates sich installieren lassen. Sonst wie Alpha 4.

**Seit Alpha 4:** Board per Ziehen ordnen (Aufgabe gedrückt halten, dann ziehen), „Als Nächstes leeren“, Timer-Zeit antippen ändert die Dauer, ruhige Ansicht (Knopf mit den vier Ecken oder nach 30 s Fokus von selbst), Größe der Aufgabe mit Aa oder zwei Fingern, „So geht’s“ in den Einstellungen, an einem neuen Tag öffnet sich das Board zum Aufräumen, Display bleibt an, solange der Timer läuft.

**Seit Alpha 3:** sieht aus wie die Web-App: alle Themes (Optionen → Aussehen), ihre Schriften, Tab-Leiste unten, Timer-Pille und das Board mit Karten.

**Was zu testen ist**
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
- Noch ohne die gezeichneten Extras einzelner Themes (Körnung bei Papier, Sucherecken bei Taktik, Bauhaus-Balken); die Sprache folgt dem Telefon.

Paket `app.mono.android.preview` · Android 9 oder neuer
