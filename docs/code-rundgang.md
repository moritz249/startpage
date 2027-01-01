# Code-Rundgang (Deutsch)

[← Dokumentation](README.md) · [Projekt-README](../README.md)

Dieses Dokument ist der Einstieg, wenn du den Code selbst lesen willst. Es erklärt, welche Teile es gibt, wie sie
zusammenhängen, in welcher Reihenfolge man sie am besten liest und wo man was ändert. Kotlin-Besonderheiten werden für
Java-Umsteiger kurz erklärt (Abschnitt 6). Die übrigen Seiten in `docs/` sind auf Englisch und gehen tiefer.

## Inhalt

1. [Das große Bild](#1-das-große-bild)
2. [Welche Ordner zählen](#2-welche-ordner-zählen)
3. [Projekt in IntelliJ / Android Studio öffnen](#3-projekt-in-intellij--android-studio-öffnen)
4. [Lesereihenfolge](#4-lesereihenfolge)
5. [Datenfluss an drei Beispielen](#5-datenfluss-an-drei-beispielen)
6. [Kotlin für Java-Umsteiger](#6-kotlin-für-java-umsteiger)
7. [Namen: Oberfläche ↔ Code](#7-namen-oberfläche--code)
8. [Wo ändere ich was?](#8-wo-ändere-ich-was)
9. [Aufräum-Vorschläge](#9-aufräum-vorschläge)

---

## 1. Das große Bild

Mono gibt es heute in **zwei Umsetzungen derselben Logik**, die über denselben Sync-Server zusammenarbeiten:

```mermaid
flowchart TB
  subgraph web["Web-App (JavaScript)"]
    html["deploy/index.html<br/>Oberfläche + Logik + Sync, eine Datei"]
  end
  subgraph native["Native Apps (Kotlin)"]
    core["shared/<br/>Kotlin-Kern: Daten, Regeln, Timer, Sync, Speichern"]
    android["androidApp/<br/>Android-Oberfläche (Jetpack Compose)"]
    ios["später: iPhone (SwiftUI)"]
    android --> core
    ios -.-> core
  end
  worker[("sync-worker/<br/>Cloudflare, speichert nur verschlüsselte Blobs")]
  testdata[["docs/sync-testdata.json<br/>gemeinsame Testfälle"]]

  html -->|verschlüsselt| worker
  core -->|verschlüsselt| worker
  html -. erzeugt .-> testdata
  core -. wird dagegen getestet .-> testdata
```

- **Web-App** (`deploy/index.html`): die „Original“-App. HTML, CSS und JavaScript in einer Datei, ohne Framework und
  ohne Build-Schritt. Läuft im Browser, als PWA auf dem iPhone und eingebettet in den alten App-Hüllen.
- **Kotlin-Kern** (`shared/`): dieselben Regeln noch einmal, in Kotlin Multiplatform, damit native Apps sie nutzen
  können. Er hat **keine Oberfläche**. Er wird für die JVM (Android, Tests) und für iOS gebaut.
- **Android-App** (`androidApp/`): die native Oberfläche auf dem Kern. Sie zeigt Bildschirme an und reicht jede
  Benutzeraktion an den Kern weiter.
- **iPhone-App** (`iosApp/`): dasselbe für das iPhone, in SwiftUI. Sie nutzt den Kern als Framework `MonoCore`.

Web-App und Kern teilen **keinen Code**, nur das Datenformat. Dass beide gleich rechnen, sichern die Testfälle in
`docs/sync-testdata.json`: Sie werden aus der Web-App erzeugt (`node tests/sync-testdata.mjs`), und die Kotlin-Tests
prüfen jeden einzelnen Fall (`SyncTestDataTest.kt`). Viele Kotlin-Kommentare nennen deshalb die passende
JavaScript-Funktion, z. B. „`mergeSync(remote, local)` of the web app“. Die Web-App bleibt bei JavaScript
(entschieden am 14.12.2026). Eine neue Regel gehört deshalb an beide Stellen, siehe [parity.md](parity.md).

## 2. Welche Ordner zählen

| Ordner | Sprache | Status | Worum es geht |
|---|---|---|---|
| `shared/` | Kotlin | **aktiv, hier anfangen** | Kern: Datenmodell, Board-Regeln, Timer, Sync, Speichern |
| `androidApp/` | Kotlin | **aktiv** (Alpha) | Native Android-App mit Compose |
| `iosApp/` | Swift | **aktiv** | Native iPhone-App mit SwiftUI, siehe [README](../iosApp/README.md) |
| `deploy/` | HTML/CSS/JS | aktiv | Web-App (`index.html`), Info-Seite, Downloads; wird 1:1 als GitHub Page veröffentlicht |
| `docs/` | Markdown | aktiv | Dokumentation, Sync-Testdaten |
| `tests/` | JavaScript | aktiv | Prüfungen für Web-App und Sync-Format (kein Kotlin) |
| `sync-worker/` | JavaScript | aktiv | Der Sync-Server (Cloudflare Worker), sehr klein |
| `android/` | Java | **Altlast**, wird von `androidApp/` abgelöst | WebView-Hülle mit Fokus-Sperre, ohne Gradle gebaut |
| `windows/` | C# | aktiv | Windows-Hülle mit Fokus-Sperre (eine Datei `MonoLock.cs`) |
| `linux/` | Python | aktiv | Fedora-Paket: Fenster um die Web-App, ohne Sperre (eine Datei `mono-todo`) |
| `chrome/` | JS | aktiv | Browser-Erweiterung (neuer Tab, Popup) |
| `mockups/` | HTML | Ablage | Entwürfe |
| `gradle/`, `*.gradle.kts`, `gradlew*` | Kotlin-Skript | Build | Gradle-Projekt für `shared/` und `androidApp/` |
| `PROMPT.md` | Deutsch | Änderungsprotokoll | Neueste Einträge oben: was, warum, was getestet wurde. Darunter eine Kopie von `index.html` |

Zum Kotlin-Lernen brauchst du nur `shared/` und `androidApp/`. Alles andere kannst du vorerst ignorieren.

## 3. Projekt in IntelliJ / Android Studio öffnen

- **Den Wurzelordner öffnen** (nicht `shared/` allein). Er enthält `settings.gradle.kts`, das die beiden Module
  `:shared` und `:androidApp` einbindet. IntelliJ erkennt das Gradle-Projekt und lädt die Abhängigkeiten.
- Für `androidApp/` braucht Gradle das Android SDK (`ANDROID_HOME` oder `sdk.dir=…` in `local.properties`). Ohne SDK
  geht nur der Kern; Android Studio bringt das SDK mit.
- Versionen aller Bibliotheken stehen an **einer** Stelle: `gradle/libs.versions.toml`. In den `build.gradle.kts` steht
  dann z. B. `libs.ktor.client.core`.

### Source Sets im Kern (statt `src/main/java`)

Kotlin Multiplatform teilt Code nach Plattform auf. In `shared/src/`:

| Ordner | Läuft auf | Inhalt |
|---|---|---|
| `commonMain/kotlin` | überall | fast der ganze Kern |
| `commonTest/kotlin` | überall | Tests des Kerns |
| `jvmMain/kotlin` | nur JVM | `SyncTool.kt`, ein Kommandozeilen-Werkzeug |
| `jvmTest/kotlin` | nur JVM | Test gegen `docs/sync-testdata.json` (liest eine Datei) |

Code in `commonMain` darf keine Java-Klassen benutzen (kein `java.io.File`, kein `System.currentTimeMillis()`), weil er
auch für iOS gebaut wird. Darum gibt es z. B. eine eigene `Clock` und `kotlinx.io` statt `java.io`.

### Tests laufen lassen

- In der IDE: grüner Pfeil neben einer Testklasse oder `@Test`-Methode, z. B. in `shared/src/commonTest/kotlin/mono/BoardTest.kt`.
  Bei Multiplatform fragt IntelliJ nach dem Ziel: **jvm** wählen.
- Im Terminal (Windows): `gradlew.bat :shared:jvmTest` und `gradlew.bat :androidApp:testDebugUnitTest`.
- In GitHub laufen beide automatisch, sobald sich `shared/` oder `androidApp/` ändert (`.github/workflows/core.yml`).

**Tipp:** Die Tests sind die beste Lesehilfe. `BoardTest.kt` zeigt in kurzen Beispielen, was jede Board-Regel tut.
Ändere eine Zeile in `Board.kt`, lass den Test laufen und schau, was rot wird.

## 4. Lesereihenfolge

Der Kern ist nach einem einfachen Muster gebaut: **unveränderliche Daten + reine Funktionen**, und genau **eine**
Klasse mit Nebenwirkungen (Speichern, Netzwerk, Zeitgeber). Wer dieses Muster einmal gesehen hat, findet sich überall
zurecht. Lies in dieser Reihenfolge (Pfade unter `shared/src/commonMain/kotlin/mono/`):

| # | Datei | Was du lernst | Zeilen |
|---|---|---|---|
| 1 | `model/MonoState.kt` | Die Daten: ein einziges Objekt `MonoState` beschreibt den ganzen Zustand (Spalten, Erledigt-Liste, Farben, Timer). | ~90 |
| 2 | `board/Board.kt` | Die Board-Regeln als Funktionen `alter Zustand → neuer Zustand`. Keine Seiteneffekte. | ~160 |
| 3 | `timer/FocusTimer.kt` | Der Timer, nur aus Zeitstempeln berechnet, darum stimmt er auch nach einem App-Neustart. | ~120 |
| 4 | `MonoController.kt` | Der Kleber: hält den Zustand, nimmt Aktionen an, speichert, synchronisiert, beendet Timer-Phasen. **Die wichtigste Datei.** | ~270 |
| 5 | `store/StateStore.kt` | Speichern als JSON-Datei (`mono.json`). | ~90 |
| 6 | `sync/` | Sync in Schichten, von unten nach oben: `SyncCode` → `SyncCrypto` → `SyncApi` → `PayloadCodec` → `Merger` → `SyncEngine`. | ~450 |

Danach die Android-App (`androidApp/src/main/kotlin/app/mono/android/`):

| # | Datei | Was du lernst |
|---|---|---|
| 7 | `MonoApp.kt` | Die `Application`: erzeugt beim Start **einen** `MonoController` für die ganze App, plant Wecker für das Phasenende. |
| 8 | `MainActivity.kt` | Die einzige Activity: startet die Compose-Oberfläche, nimmt geteilte Texte und Sync-Links an, steuert die Sperre. |
| 9 | `MonoModel.kt` | Verhalten „um den Kern herum“ wie in der Web-App: Timer startet automatisch, nächste Aufgabe nachziehen, Sperre beim Start. |
| 10 | `ui/MonoRoot.kt` | Die Wurzel der Oberfläche: welcher Bildschirm gerade angezeigt wird, Snackbar mit „Rückgängig“, Eingabe neuer Aufgaben. |
| 11 | `ui/FocusScreen.kt`, `ui/BoardScreen.kt` | Einzelne Bildschirme. Hier siehst du, wie ein Knopf eine Aktion auslöst. |
| 12 | `DeviceSettings.kt`, `FocusLock.kt`, `PhaseAlarm.kt`, `WebImport.kt` | Android-Spezialitäten: Geräte-Einstellungen, Sperre, Wecker, Übernahme aus der alten Hülle. |

## 5. Datenfluss an drei Beispielen

### a) Du tippst in der Android-App auf „Erledigt“

```mermaid
sequenceDiagram
  participant UI as FocusScreen / MonoRoot
  participant M as MonoModel
  participant C as MonoController
  participant B as Board / FocusTimer
  participant S as FileStateStore
  UI->>M: completeFocus()
  M->>C: dispatch(Action.Complete(text))
  C->>B: Board.complete(state, text, now)
  B-->>C: neuer MonoState
  C->>B: FocusTimer.settle(Board.tidy(...))
  C->>C: _state.compareAndSet(alt, neu)
  C->>S: persist() → mono.json
  C->>C: syncSoon() → Sync nach 1,5 s
  C-->>UI: state (StateFlow) ändert sich → Compose zeichnet neu
```

1. `ui/MonoRoot.kt`: Der Knopf ruft `onComplete` auf, das ruft `model.completeFocus()`.
2. `MonoModel.completeFocus()` schickt `Action.Complete(f)` an den Controller.
3. `MonoController.dispatch()` übersetzt die Aktion mit einem `when` in einen Aufruf von `Board.complete(...)`.
4. Alles läuft durch die private Funktion `change { … }`. Sie ist das Nadelöhr für **jede** Änderung: neuen Zustand
   berechnen, aufräumen (`Board.tidy`), Timer prüfen (`FocusTimer.settle`), speichern, Sync anstoßen.
5. Der Zustand liegt in einem `MutableStateFlow`. Die Oberfläche hört über `collectAsStateWithLifecycle()` zu und wird
   neu gezeichnet, sobald sich der Wert ändert. Die Oberfläche fragt also nie aktiv nach, sie bekommt Änderungen geliefert.

Dieses Muster gilt für alle Aktionen: **UI → (MonoModel) → `controller.dispatch(Action.X)` → reine Funktion in
`Board`/`FocusTimer` → `change` → `state` → UI.** Wer eine neue Aktion einbauen will, folgt genau diesem Weg.

### b) Der Fokus-Timer läuft ab

- Beim Start setzt `FocusTimer.start` den Zeitpunkt `endsAt`. Es läuft **kein** Sekundenzähler; die Restzeit ist immer
  `endsAt - jetzt`.
- `MonoController.scheduleEnd` startet eine Coroutine, die bis `endsAt` wartet und dann `tick()` aufruft.
  `FocusTimer.settle` erkennt „Zeit abgelaufen“, wechselt zur Pause und meldet ein `MonoEvent.PhaseEnded`.
- Ist die App geschlossen, läuft keine Coroutine. Darum plant `MonoApp` bei jedem laufenden Timer zusätzlich einen
  Android-Wecker (`PhaseAlarm`). Der weckt die App, ruft `controller.tick()` und zeigt eine Benachrichtigung.
- Die Oberfläche zeigt die Restzeit mit `clockTicker` in `MonoRoot.kt` an: alle 250 ms neu berechnet, nur solange etwas zählt.

### c) Eine Sync-Runde

`SyncEngine.sync` macht genau das, was `syncNow()` in der Web-App macht:

1. Aus dem Sync-Code werden Server-ID und AES-Schlüssel abgeleitet (`SyncKeys.derive`, SHA-256).
2. `GET` holt Revision und verschlüsselten Blob vom Server.
3. Ist der Server weiter als wir: entschlüsseln (`SyncCrypto`), JSON lesen (`PayloadCodec.decode`), mit dem lokalen
   Stand zusammenführen (`Merger.merge`).
4. Weicht der lokale Stand vom Server ab: verschlüsseln und `PUT` mit der bekannten Revision.
5. War ein anderes Gerät schneller (HTTP 409), schickt der Server seinen Stand mit; dann zurück zu Schritt 3, höchstens
   dreimal.

Der Controller startet eine Runde 1,5 s nach jeder Änderung (`syncSoon`) und sorgt mit einem `Mutex` dafür, dass nie zwei
Runden gleichzeitig laufen. Das genaue Format steht in [sync-format.md](sync-format.md).

## 6. Kotlin für Java-Umsteiger

Die Konstrukte, die in diesem Code am häufigsten vorkommen, jeweils mit einer Stelle zum Nachschauen.

### Klassen und Objekte

| Kotlin | Entspricht in Java | Beispiel im Code |
|---|---|---|
| `data class Done(val t: String, val at: Long)` | Klasse mit `final`-Feldern, Konstruktor, Gettern, `equals`, `hashCode`, `toString` (wie ein Java `record`) | `model/MonoState.kt` |
| `s.copy(now = liste)` | Kopie mit einem geänderten Feld; Java-Records können das nicht | überall in `Board.kt` |
| `val` / `var` | `final` / normale Variable | |
| `object Board { … }` | Klasse mit nur `static`-Methoden (Singleton). Aufruf: `Board.add(...)` | `board/Board.kt` |
| `companion object { const val VERSION = 1 }` | die `static`-Teile einer normalen Klasse | `store/StateStore.kt` |
| `enum class Column(val key: String)` | Enum mit Feld, wie in Java. `Column.entries` statt `values()` | `model/MonoState.kt` |
| `sealed interface Action` + `data class Add(...) : Action` | eine abgeschlossene Menge von Untertypen; der Compiler kennt alle | `MonoController.kt` |
| `data object ClearDone : Action` | ein Untertyp ohne Daten (nur ein Exemplar) | `MonoController.kt` |
| `fun interface Clock { fun now(): Long }` | funktionales Interface (SAM), mit Lambda erzeugbar: `Clock { 123L }` | `Clock.kt` |
| `object : LocalState { override fun … }` | anonyme Klasse `new LocalState() { … }` | `MonoController.kt` |
| `class MonoController(private val store: StateStore, …)` | Konstruktor und Feld in einem: der Parameter wird gleich zum privaten Feld | `MonoController.kt` |
| `val focus: String? get() = now.firstOrNull()` | Getter ohne eigenes Feld; Aufruf ohne Klammern: `state.focus` | `model/MonoState.kt` |
| `lateinit var settings` | Feld, das erst später (z. B. in `onCreate`) gesetzt wird | `MonoApp.kt` |
| Sichtbarkeit ohne Angabe | `public` (in Java wäre es package-private) | |

### Null-Sicherheit

In Kotlin kann eine Variable nur `null` sein, wenn ihr Typ ein `?` hat: `String` nie, `String?` vielleicht.

| Kotlin | Bedeutung | Beispiel |
|---|---|---|
| `s.doneText?.length` | `null`, falls `doneText` null ist, sonst die Länge | |
| `a ?: b` („Elvis“) | `a`, falls nicht null, sonst `b` | `saved?.state ?: MonoState()` in `MonoController.kt` |
| `?: return false` | früh aussteigen, falls null | `SyncCode.parse(input) ?: return false` |
| `x?.let { … }` | Block nur ausführen, wenn `x` nicht null ist; darin heißt der Wert `it` | `ended?.let { _events.tryEmit(it) }` |
| `as? JsonObject` | Cast, der bei falschem Typ `null` liefert statt eine Exception zu werfen | `PayloadCodec.kt` |
| `is` + Smart Cast | nach `if (x is Foo)` ist `x` automatisch vom Typ `Foo`, kein Cast nötig | `when (r) { is BoardResult.Ok -> r.state … }` |

### `when` statt `switch`

`when` ist ein Ausdruck, liefert also einen Wert. Bei `sealed` Typen und Enums prüft der Compiler, dass **alle Fälle**
behandelt sind. Fügst du eine neue `Action` hinzu, meldet `MonoController.dispatch` sofort einen Fehler, bis du sie dort
einbaust. Das ist der Hauptgrund für `sealed interface`.

```kotlin
when (action) {
    is Action.Add -> board(Board.add(s, action.text, action.column), s)   // action ist hier schon Action.Add
    Action.ClearDone -> Board.clearDone(s)                                 // data object: ohne „is“
    …
}
```

### Collections

- `List`, `Map`, `Set` sind **nur lesbar**. Zum Ändern gibt es `MutableList` usw. Der Kern benutzt fast nur die
  lesbaren Varianten und erzeugt neue Listen.
- `liste + "x"`, `liste - "x"`, `map + ("k" to v)`, `map - "k"` liefern **neue** Collections; das Original bleibt gleich.
- `"k" to v` erzeugt ein `Pair`; `mapOf("a" to 1)`.
- Statt Streams direkt auf der Liste: `filter`, `map`, `firstOrNull`, `take`, `drop`, `sortedByDescending`,
  `associateWith`.
- `for ((k, v) in map)` und `val (a, b) = pair` zerlegen Paare („Destructuring“).

### Funktionen

| Kotlin | Bedeutung | Beispiel |
|---|---|---|
| `fun add(s: MonoState, text: String, column: Column? = null)` | Standardwert für Parameter, spart Überladungen | `Board.kt` |
| `Action.Add(text, column = Column.NEXT)` | benannte Argumente | |
| `fun f(x: Int) = x * 2` | Funktion mit einem Ausdruck als Rumpf | `Board.clearDone` |
| `liste.filter { it.t != t }` | Lambda; `it` ist der Parameter, wenn es nur einen gibt | überall |
| `change { s, now -> … }` | „trailing lambda“: steht das Lambda als letzter Parameter, darf es hinter die Klammer | `MonoController.kt` |
| `private fun JsonElement?.string(): String?` | **Extension-Funktion**: eine Methode, die man an einen fremden Typ „anhängt“. Aufruf `o["x"].string()` | `PayloadCodec.kt` |
| Funktion in einer Funktion | lokale Hilfsfunktion, sieht die Variablen außen herum | `board(...)` in `MonoController.dispatch`, `moved()` in `Board.rename` |
| `"GET failed: ${res.status}"` | String-Template statt `+` | `SyncApi.kt` |
| `a == b` / `a === b` | `equals()` / gleiche Referenz (Java `==`) | `MonoController.kt` |
| `x.also { … }`, `x.apply { … }`, `x.takeIf { … }` | kleine Helfer: etwas nebenbei tun, ein Objekt konfigurieren, Wert nur behalten wenn Bedingung gilt | `MainActivity.kt` (`also`), `MonoApp.kt` (`apply`), `PayloadCodec.kt` (`takeIf`) |

### Coroutines und Flows (Nebenläufigkeit)

- `suspend fun syncNow()`: eine Funktion, die warten darf (Netzwerk, `delay`), **ohne einen Thread zu blockieren**.
  Sie darf nur aus einer Coroutine oder einer anderen `suspend`-Funktion aufgerufen werden.
- `scope.launch { … }`: startet eine Coroutine, ähnlich wie eine Aufgabe an einen Executor zu geben. Der `scope` legt
  fest, wie lange sie lebt; `MonoApp` benutzt `MainScope()`, also so lange wie die App.
- `delay(1500)`: warten, ohne den Thread zu blockieren (nicht `Thread.sleep`).
- `Mutex` + `withLock { }`: wie `synchronized`, aber für Coroutines.
- `StateFlow<MonoState>`: ein Wert, der sich ändern kann und den andere beobachten. Ähnlich einem Observable bzw.
  `LiveData`. Muster im Controller:

  ```kotlin
  private val _state = MutableStateFlow(MonoState())   // innen: änderbar
  val state: StateFlow<MonoState> = _state.asStateFlow() // außen: nur lesbar
  ```

- `SharedFlow` (`events`): wie `StateFlow`, aber für einmalige Ereignisse ohne „aktuellen Wert“, z. B. „Phase zu Ende“.

### Compose (Android-Oberfläche)

- `@Composable fun FocusScreen(...)`: eine Funktion, die Oberfläche **beschreibt**, statt Views zu erzeugen. Ändert sich
  ein Wert, den sie liest, ruft Compose sie neu auf („Recomposition“). Kein XML-Layout, kein `findViewById`.
- `val state by model.state.collectAsStateWithLifecycle()`: abonniert den `StateFlow`; `by` ist eine **Delegation**, `state`
  liest sich dann wie eine normale Variable.
- `var text by remember { mutableStateOf("") }`: lokaler Zustand eines Bildschirms, der eine Neuzeichnung übersteht.
- `LaunchedEffect(key) { … }`: startet eine Coroutine, solange der Bildschirm sichtbar ist; neu, wenn sich `key` ändert.
- `Modifier.fillMaxWidth().height(52.dp)`: Größe, Abstand und Aussehen werden als Kette angehängt.

## 7. Namen: Oberfläche ↔ Code

Einige Namen im Code weichen von der Oberfläche ab, weil sie aus dem Sync-Format der Web-App stammen und sich dort nicht
mehr ändern lassen, ohne alte Daten zu brechen.

| Oberfläche (DE / EN) | Code | Hinweis |
|---|---|---|
| Jetzt / Now | `Column.NOW`, `state.now` | höchstens 3 Aufgaben (`Board.MAX_NOW`) |
| aktuelle Aufgabe, groß in der Mitte | `state.focus` = `now[0]` | |
| Als Nächstes / Next | `Column.NEXT`, `state.backlog` | |
| Irgendwann / Someday | `Column.SOMEDAY`, `state.later` | |
| Erledigt-Liste | `state.history`, Einträge vom Typ `Done` | Felder `t` (Text), `at` (Zeitpunkt), `ms` (Fokuszeit) wie im JSON |
| kurze Pause nach „Erledigt“ | `state.doneText` | solange gesetzt, rückt die nächste Aufgabe noch nicht nach |
| Fokuszeit einer Aufgabe | `state.spent[text]` | in Millisekunden |
| Fokus / Pause | `TimerMode.FOCUS` / `TimerMode.BREAK` | |

Wichtig: **Aufgaben haben keine ID.** Der Text ist der Schlüssel. Darum gibt es keine zwei offenen Aufgaben mit
demselben Text (`BoardResult.Duplicate`), und beim Umbenennen wandern Farbe, Zeit und Notiz mit (`Board.rename`).

Zeiten sind überall `Long` in **Millisekunden seit 1970** (wie `System.currentTimeMillis()` bzw. `Date.now()` in JS).

## 8. Wo ändere ich was?

| Ich will … | Datei(en) | Beachten |
|---|---|---|
| eine Board-Regel ändern | `shared/…/board/Board.kt`, Test in `BoardTest.kt` | Die Web-App hat dieselbe Regel in `deploy/index.html`; sonst verhalten sich Geräte unterschiedlich |
| eine neue Benutzeraktion | `Action` + `dispatch` in `MonoController.kt`, Funktion in `Board`/`FocusTimer`, Knopf in `androidApp/…/ui/` | Der Compiler zeigt dir per `when`, wo noch etwas fehlt |
| ein neues Feld, das synchronisiert wird | `MonoState.kt`, `PayloadCodec.kt` (`KNOWN`, `toJson`, `fromJson`), ggf. `Merger.kt`, [sync-format.md](sync-format.md), Web-App | Erst mit der Web-App abstimmen; unbekannte Felder werden über `extras` durchgereicht |
| Timer-Verhalten | `shared/…/timer/FocusTimer.kt`, `FocusTimerTest.kt` | |
| Verhalten, das nur die Android-App betrifft (Auto-Start, Sperre beim Start) | `androidApp/…/MonoModel.kt`, Test `MonoModelTest.kt` | gehört nicht in den Kern, wenn iOS es anders machen könnte |
| Texte der Android-App | `androidApp/src/main/res/values/strings.xml` (EN) und `values-de/strings.xml` (DE) | immer beide |
| einen neuen Bildschirm | neue Datei in `androidApp/…/ui/`, Eintrag in `enum class Screen` und im `when` in `MonoRoot.kt` | |
| Geräte-Einstellungen (Thema, Sperre, Seiten) | `androidApp/…/DeviceSettings.kt` (`Prefs`) | werden **nicht** synchronisiert |
| Farben / Themes der App | `androidApp/…/ui/Theme.kt` | |
| die Web-App | `deploy/index.html`; Abschnitte heißen `/* ---------- Name ---------- */`, Überblick in [web-app.md](web-app.md) | danach `VERSION` in `deploy/sw.js` erhöhen |

## 9. Aufräum-Vorschläge

Nur Vorschläge, nichts davon ist umgesetzt. Sie sollen den Code leichter lesbar machen, ohne etwas am Verhalten zu ändern.

1. **`PROMPT.md` umbenennen und kürzen.** Der Name verrät nicht, dass es das Änderungsprotokoll ist, und die eingebettete
   Kopie von `index.html` macht die Datei über 4000 Zeilen lang. Vorschlag: `CHANGELOG.md` (Deutsch, neueste oben), die
   Code-Kopie weglassen (Git hat sie ohnehin).
2. **Typen aus `MonoController.kt` auslagern.** Die Datei definiert neben dem Controller auch `Action`, `ActionResult`,
   `SyncStatus` und `MonoEvent`. In eine eigene `Actions.kt` verschoben, bliebe `MonoController.kt` bei seiner einen
   Aufgabe. Kotlin erlaubt mehrere Klassen pro Datei, aber für den Einstieg ist „eine Datei, ein Thema“ übersichtlicher.
3. **`android/` als Altlast kennzeichnen.** `BlockVpn.java` liegt doppelt (in `android/` und `androidApp/`). Sobald die
   native App die Hülle ersetzt, `android/` löschen; bis dahin ein Satz oben in `android/SETUP.md`, dass es abgelöst wird.
4. **Pakete angleichen.** Der Kern heißt `mono.*`, die Android-App `app.mono.android.*`. Das funktioniert, aber
   `app.mono.core.*` für den Kern würde zeigen, dass beides zusammengehört. Erst sinnvoll, wenn gerade niemand
   parallel an `shared/` arbeitet, weil sich jede Datei ändert.
5. ~~**Spaltennamen im Kotlin-Code.**~~ Erledigt (14.12.2026): `Column.NEXT`/`Column.SOMEDAY`, im JSON bleiben die
   Schlüssel `backlog`/`later` (und die Felder `state.backlog`/`state.later`, wie in der Web-App).
