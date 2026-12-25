# Mono in den App Store bringen

[← iPhone-App](README.md) · Stand: 24.12.2026. Apples Regeln ändern sich, die Links führen zu den Originalseiten.

## Schritte

### 1. Mac einrichten (einmalig)

1. macOS auf mindestens Tahoe 26.6 bringen; das [verlangt Xcode 27](https://developer.apple.com/xcode/system-requirements/).
2. Xcode 27 aus dem Mac App Store laden und einmal öffnen, iOS-Komponenten mitinstallieren. Mindestens 50 GB frei halten (Erfahrungswert).
3. [Temurin 21](https://adoptium.net) installieren (Java, für den Kotlin-Kern).
4. Im Terminal: `git clone https://github.com/moritz249/startpage` und `open startpage/iosApp/Mono.xcodeproj`

### 2. Auf dem eigenen iPhone testen (kostenlos)

1. Xcode → Settings → Accounts: mit dem Apple Account anmelden.
2. Projekt *Mono* → Signing & Capabilities: bei den Targets *Mono* und *MonoWidget* als Team „Personal Team“ wählen.
3. iPhone per Kabel verbinden, auf dem iPhone den Entwicklermodus einschalten (Einstellungen → Datenschutz & Sicherheit), dann ▶.
   Beim ersten Start fragt iOS, ob du dem Entwickler vertraust (Einstellungen → Allgemein → VPN & Geräteverwaltung).

Mit einem kostenlosen Account läuft die App nur wenige Tage, danach drückst du wieder ▶.

**Das bitte ansehen**, weil es im Simulator nicht geht oder dort wenig aussagt:

- [ ] QR-Code aus der Web-App scannen, Aufgaben kommen an; Änderungen gehen in beide Richtungen
- [ ] Fokus starten, iPhone sperren: Die Mitteilung kommt am Ende
- [ ] Fokus starten, zum Home-Bildschirm: Der Timer läuft in der Dynamic Island und auf dem Sperrbildschirm
- [ ] Widget „Aktuelle Aufgabe“ hinzufügen: Es zeigt die Aufgabe und ändert sich mit ihr
- [ ] Aufgabe im Board gedrückt halten und in einen anderen Abschnitt ziehen
- [ ] „Daten vom Server löschen“ (mit einem Test-Code, nicht mit deinem echten)

### 3. Apple Developer Program (99 USD im Jahr)

Erst bezahlen, wenn Schritt 2 überzeugt. [Anmeldung](https://developer.apple.com/programs/enroll/) als Einzelperson, mit
Zwei-Faktor-Authentifizierung. Im Store steht dann [dein bürgerlicher Name als Anbieter](https://developer.apple.com/help/account/membership/program-enrollment/).

### 4. App anlegen und hochladen

1. [App Store Connect](https://appstoreconnect.apple.com) → Apps → + → Neue App. Bundle-ID `io.github.moritz249.mono` (nach dem ersten Upload nicht mehr
   änderbar), SKU `mono-ios`. Hier zeigt sich auch, ob der Name frei ist.
2. In Xcode das bezahlte Team wählen, als Ziel „Any iOS Device“, dann Product → Archive → Distribute App → App Store Connect.
3. Über TestFlight ein paar Tage selbst nutzen.
4. Texte und Angaben von unten eintragen, Screenshots hochladen, zur Prüfung einreichen.

Für jedes weitere Update die Build-Nummer erhöhen (Target → General → Build).

## Texte

### Name (höchstens 30 Zeichen)

„Mono“ allein, „Mono Task“, „MonoFocus“ und „Focus Mono“ gibt es schon. Vorschlag, dessen Verfügbarkeit erst App Store Connect zeigt:

| | Deutsch | Englisch |
|---|---|---|
| Name | Mono: Eins nach dem anderen | Mono: One Thing at a Time |
| Untertitel (höchstens 30) | Aufgaben, Board, Fokus-Timer | Tasks, board and focus timer |

Auf dem Home-Bildschirm heißt die App weiter „Mono“.

### Schlüsselwörter (höchstens 100 Zeichen)

- Deutsch: `todo,liste,aufgabenliste,konzentration,pomodoro,planer,produktivität,ablenkung,ruhe,minimal,sync`
- Englisch: `todo,list,planner,pomodoro,productivity,concentration,minimal,distraction,calm,kanban,sync`

### Beschreibung

**Deutsch**

> Eine Aufgabe. Groß in der Mitte. Der Rest wartet.
>
> Mono zeigt dir nur, was gerade dran ist. Fällt dir zwischendurch etwas ein, legst du es ab und machst weiter.
>
> • START: deine aktuelle Aufgabe und ein Knopf für den nächsten Schritt
> • BOARD: Jetzt (höchstens drei), Als Nächstes und Irgendwann, sortiert durch Ziehen
> • FOKUS-TIMER: Fokus und Pause im Wechsel, Längen einstellbar, mit Mitteilung am Ende
> • NOTIZEN, SYMBOLE UND FARBEN zu jeder Aufgabe
> • FÄLLIG AM: „Zahnarzt morgen 15 Uhr“ tippen, Mono erinnert dich
> • ROUTINEN: wiederkehrende Abläufe, immer nur ein Schritt auf einmal, mit Vorlagen
> • SYNC, wenn du willst: dieselben Aufgaben auf iPhone und im Browser, per QR-Code verbunden
> • 17 THEMES, hell und dunkel, und deine eigenen
>
> Ohne Konto, ohne Werbung, ohne Tracking. Deine Aufgaben bleiben auf deinem iPhone. Schaltest du Sync ein, werden sie vorher auf dem Gerät verschlüsselt; der Betreiber kann sie nicht lesen.

**Englisch**

> One task. Large in the middle. Everything else can wait.
>
> Mono only shows what you are doing now. When something else comes to mind, put it aside and carry on.
>
> • START: your current task and one button for the next step
> • BOARD: Now (three at most), Next and Someday, sorted by dragging
> • FOCUS TIMER: focus and break in turn, lengths you choose, a notification at the end
> • NOTES, ICONS AND COLORS for every task
> • DUE DATES: type “Dentist tomorrow 3pm” and Mono reminds you
> • ROUTINES: recurring sequences, one step at a time, with templates
> • SYNC if you want it: the same tasks on iPhone and in the browser, connected by QR code
> • 17 THEMES, light and dark, and your own
>
> No account, no ads, no tracking. Your tasks stay on your iPhone. If you turn on sync, they are encrypted on the device first; the operator cannot read them.

### Hinweise für die Prüfung (Review Notes, Englisch)

> Mono is a native SwiftUI app. It needs no account. All features work offline.
> To try sync, open Settings > Devices & sync, paste this code and tap Connect: [TEST CODE WITH SAMPLE TASKS]
> The same data can be seen in the web app at https://moritz249.github.io/startpage/. The camera is only used to scan this code as a QR code.
> Sync data can be deleted under Settings > Devices & sync > Delete data from the server.

Den Test-Code vor dem Einreichen in der Web-App in einem privaten Fenster erzeugen, mit ein paar Beispielaufgaben. Nicht deinen eigenen Code nehmen.

## Angaben

| Feld | Eintrag |
|---|---|
| Kategorie | Produktivität |
| Preis | kostenlos |
| Datenschutz-URL | https://moritz249.github.io/startpage/privacy/ |
| Support-URL | https://moritz249.github.io/startpage/support/ |
| Marketing-URL | https://moritz249.github.io/startpage/info/ (freiwillig; dort stehen auch Android und Windows, im Zweifel weglassen) |
| Altersfreigabe | Fragen durchgehend mit „Nein“ bzw. „Keine“ |
| Screenshots | iPhone, großes Display, von `ios-screenshots`; [Maße](https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications/). iPad nicht nötig, die App ist nur für iPhone |

### Datenschutz-Fragebogen: Entscheidung von dir

Apple versteht unter „erheben“, dass Daten so übertragen werden, dass [du oder Partner länger darauf zugreifen können](https://developer.apple.com/app-store/app-privacy-details/).
Mono überträgt nur bei eingeschaltetem Sync, und nur Verschlüsseltes, das du nicht lesen kannst. Daraus folgt meiner Einschätzung nach „Es werden keine Daten
erhoben“. Apple nennt den Fall Ende-zu-Ende-Verschlüsselung auf der Seite aber nicht ausdrücklich. Die vorsichtige Variante: „Andere
Benutzerinhalte“, Zweck App-Funktionalität, nicht mit der Identität verknüpft, kein Tracking. Dann `Mono/PrivacyInfo.xcprivacy` entsprechend ergänzen.

### Verschlüsselung

`ITSAppUsesNonExemptEncryption` steht auf `NO`: Der Kern verschlüsselt auf dem iPhone nur mit CryptoKit und CommonCrypto, also mit dem, was iOS mitbringt. Dafür
[verlangt Apple keine Unterlagen](https://developer.apple.com/help/app-store-connect/reference/app-information/export-compliance-documentation-for-encryption/).

### Händlerstatus in der EU: Entscheidung von dir

Ohne Angabe [erscheint die App nicht in der EU](https://developer.apple.com/support/upcoming-requirements/). Apple nennt als
[Anhaltspunkte](https://developer.apple.com/help/app-store-connect/manage-compliance-information/manage-european-union-digital-services-act-trader-requirements/)
unter anderem Einnahmen, Werbung, Umsatzsteuer-Registrierung und ob die App zu deinem Beruf gehört. Für eine kostenlose App ohne Werbung als privates Projekt spricht
einiges für „kein Händler“; dann musst du keine Kontaktdaten angeben. Als Händler stehen Adresse (auch Postfach), Telefon und E-Mail öffentlich im Store.
Unsicher macht, dass du dich mit Mono auch beruflich zeigst. Das ist keine Rechtsberatung, im Zweifel vorher fragen.

## Vor dem Einreichen noch offen

- [ ] Test auf dem echten iPhone (Schritt 2)
- [ ] Name in App Store Connect geprüft
- [ ] Händlerstatus und Datenschutz-Fragebogen entschieden
- [ ] Sync-Server: Der kostenlose Cloudflare-Plan erlaubt [1.000 Schreibvorgänge am Tag](https://developers.cloudflare.com/workers/platform/pricing/), für alle Nutzer zusammen.
      Für dich und Tester reicht das, für viele Nutzer nicht.
- [ ] Test-Code für die Prüfung erzeugt
