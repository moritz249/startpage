**Alpha zum Ausprobieren** der neuen, nativen Android-App (Kotlin, Jetpack Compose). Sie installiert sich als „Mono Preview“ **neben** der bisherigen Mono-App und ändert an ihr nichts.

**Installieren:** `Mono-Preview.apk` unten auf dem Telefon antippen, „Aus dieser Quelle zulassen“ bestätigen.

**Was zu testen ist**
- Sync: Einstellungen → Sync → Code eingeben oder QR-Code der Web-App scannen; Änderungen kommen in beide Richtungen an
- Timer: Fokus starten, App schließen – klingelt, vibriert und benachrichtigt sie am Ende?
- Sperre → Seiten: sind YouTube & Co. während des Fokus gesperrt?
- Text aus einer anderen App an „Mono Preview“ teilen → landet in „Als Nächstes“

**Bekannt**
- Die Sperre des ganzen Geräts geht in der Preview nicht (sie ist kein Geräteinhaber); die kommt mit der fertigen Version, die die bisherige App ersetzt.
- Die Preview hat eigenen Speicher: Aufgaben am besten per Sync holen.
- Lässt sich eine neue Alpha nicht drüberinstallieren, die alte Preview vorher deinstallieren (Aufgaben vorher per Sync sichern).
- Noch ohne die Themes der Web-App; die Sprache folgt dem Telefon.

Paket `app.mono.android.preview` · Android 9 oder neuer
