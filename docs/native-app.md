# Mono nativ: Stack, Anforderungen, Aufbau

Stand: 10.12.2026 · Status: Entwurf, Projekt pausiert. Gehört zur Planung „Mono – Planung native Apps (iPhone first)“.
Das Sync-Format steht in [sync-format.md](sync-format.md).

## 1. Technologie-Stack

### Sprachen

| Sprache | Wofür | Neu? |
|---|---|---|
| **Kotlin 2.x** | Gemeinsamer Kern (`shared/`), später Android-Oberfläche | neu (nah an Java) |
| **Swift 6** | iPhone-Oberfläche, Widget, Kurzbefehle, Live Activity, Fokus-Sperre | neu |
| Kotlin-Skript (Gradle KTS) | Build des Kerns | neu |
| JavaScript | Web-App und Sync-Worker, bleiben wie sie sind | vorhanden |
| Java, C# | bestehende Android- und Windows-Hülle, bis sie ersetzt sind | vorhanden |

### Werkzeuge und Bibliotheken

| Bereich | Wahl | Bemerkung |
|---|---|---|
| Kern: JSON | `kotlinx.serialization` | Inhalt aus sync-format.md 1:1 als Datenklassen |
| Kern: Nebenläufigkeit | `kotlinx.coroutines` | `StateFlow` für den Zustand, Entprellen beim Sync |
| Kern: HTTP | Ktor Client | Darwin-Engine auf iOS, OkHttp/CIO auf der JVM |
| Kern: Krypto | `cryptography-kotlin` | SHA-256 und AES-GCM; **zu prüfen**, welcher Provider auf iOS AES-GCM kann (sonst `expect/actual` mit CryptoKit) |
| Kern: Dateien | `kotlinx-io` | eine JSON-Datei, auf iOS im App-Group-Ordner |
| Kern ↔ Swift | SKIE | `StateFlow` → `AsyncSequence`, Kotlin-`enum`/`sealed` → Swift-`enum` |
| iOS-Oberfläche | SwiftUI, `@Observable` | daher Mindestversion **iOS 17** |
| Benachrichtigung | UserNotifications | Ende einer Fokus- oder Pausenphase |
| QR-Code | VisionKit (scannen), Core Image (anzeigen) | |
| Schnell ablegen | App Intents, WidgetKit, Share Extension | teilen sich die Datei über die App Group |
| Live Activity | ActivityKit | laufender Timer auf Sperrbildschirm und Dynamic Island |
| Fokus-Sperre | FamilyControls, ManagedSettings, DeviceActivity | braucht Freischaltung durch Apple |
| Tests Kern | `kotlin.test` auf der JVM | läuft unter Windows, nutzt `sync-testdata.json` |
| Tests iOS | Swift Testing / XCTest | |
| Build | Gradle, Xcode | Xcode nur auf dem Mac |
| CI | GitHub Actions | Kern-Tests auf Linux; iOS-Build später auf macOS-Runner |

## 2. Anforderungen

### Funktional

**M** = gehört ins iPhone-MVP (Phase 2), **E** = Erweiterung (Phase 3), **–** = vorerst nicht.

| ID | Anforderung | |
|---|---|---|
| F-01 | Die oberste Jetzt-Aufgabe steht groß in der Mitte | M |
| F-02 | Neue Aufgabe anlegen: als Fokus (Jetzt) oder in Als Nächstes; doppelter Text wird abgelehnt mit Hinweis, wo er schon steht | M |
| F-03 | Aufgabe erledigen: wandert in die Erledigt-Liste (mit Fokuszeit), kurze Pause-Anzeige, nächste rückt nach | M |
| F-04 | Board mit Jetzt (höchstens 3), Als Nächstes, Irgendwann: ansehen, verschieben (Ziehen), umsortieren, löschen mit Rückgängig | M |
| F-05 | Aufgabe umbenennen; Farbe, Notiz und Fokuszeit gehen mit | M |
| F-06 | Farbe je Aufgabe (6 Farben oder keine) | M |
| F-07 | Notiz zur Aufgabe (höchstens 2000 Zeichen) | M |
| F-08 | Fokus-Timer: Fokus und Pause im Wechsel, Start, Anhalten, Überspringen, Zurücksetzen, Längen einstellbar | M |
| F-09 | Ende einer Phase meldet sich per Benachrichtigung, auch wenn die App zu ist | M |
| F-10 | Fokuszeit pro Aufgabe wird mitgezählt | M |
| F-11 | Erledigt-Liste ansehen (höchstens 300) | M |
| F-12 | Sync einschalten: Code erzeugen, als QR-Code und Text zeigen | M |
| F-13 | Mit vorhandenem Code verbinden: QR scannen, Link oder Code einfügen | M |
| F-14 | Sync ausschalten, neuer Code (alter Block wird gelöscht) | M |
| F-15 | Aussehen pro Gerät: hell/dunkel nach System, einige Themes, Größe der Aufgabe | M (wenige Themes), E (alle) |
| F-16 | Deutsch und Englisch nach Systemsprache | M |
| F-17 | Schnell ablegen ohne die App zu öffnen: Kurzbefehl/Siri, Widget, Teilen-Menü | E |
| F-18 | Laufender Timer als Live Activity | E |
| F-19 | Fokus-Sperre: gewählte Apps und Websites während des Fokus sperren | E |
| F-20 | Eigene Themes anlegen und synchronisieren | – |

### Nicht-funktional

| ID | Anforderung |
|---|---|
| N-01 | **Offline zuerst:** alles geht ohne Netz; Sync holt nach, sobald Netz da ist |
| N-02 | **Ohne Konto**, keine Werbung, kein Tracking, keine Analyse |
| N-03 | **Ende-zu-Ende-verschlüsselt:** Code und Inhalt verlassen das Gerät nie unverschlüsselt |
| N-04 | **Kompatibel mit der Web-App:** liest und schreibt genau das Format aus sync-format.md; alle Fälle aus `sync-testdata.json` laufen durch |
| N-05 | Unbekannte Felder im Inhalt (z. B. `themes`) bleiben beim Schreiben erhalten |
| N-06 | Timer stimmt auch nach Beenden der App oder Neustart des Geräts (rechnet aus Zeitpunkten) |
| N-07 | Bedienbar mit VoiceOver, Dynamic Type, Tippflächen mindestens 44 pt, Kontrast mindestens 4,5:1 |
| N-08 | Start bis zur Aufgabe unter 1 Sekunde; Ablegen per Kurzbefehl unter 2 Sekunden |
| N-09 | Kern mit Tests abgedeckt (Board, Timer, Sync, Merge); Kern-Tests laufen ohne Mac |
| N-10 | Hilfetexte nur hinter einem i, keine Erklär-Texte in der Oberfläche |

### Rahmenbedingungen

- Mac mit Xcode für alles, was iOS betrifft; bezahlter Developer-Account für TestFlight, Live Activity im Store und Fokus-Sperre.
- Der Sync-Server bleibt der bestehende Worker; kein eigenes Backend.
- Aufgaben haben keine IDs, der Text ist der Schlüssel (wegen der Web-App).

## 3. Aufbau

```mermaid
flowchart TB
  subgraph iPhone
    app["iosApp (SwiftUI)"]
    ext["Widget · Kurzbefehl · Teilen"]
    file[("mono.json<br/>App-Group-Ordner")]
    defaults[("UserDefaults<br/>Aussehen pro Gerät")]
  end
  subgraph shared["shared (Kotlin Multiplatform)"]
    ctrl["MonoController"]
    domain["Board · FocusTimer"]
    sync["SyncEngine · SyncCrypto · Merger · SyncApi"]
    store["FileStateStore"]
  end
  web["Web-App (deploy/index.html)"]
  worker[("Cloudflare Worker<br/>nur verschlüsselte Blöcke")]

  app --> ctrl
  ext --> ctrl
  app --> defaults
  ctrl --> domain
  ctrl --> store --> file
  ctrl --> sync --> worker
  web --> worker
```

- **`shared`** enthält alles, was synchronisiert wird, und die Regeln dazu. Keine Oberfläche, keine Plattform-APIs außer Datei, HTTP und Krypto.
- **`iosApp`** zeigt an und reicht Eingaben an den `MonoController`. Aussehen, Benachrichtigungen, Live Activity und Fokus-Sperre sind reine iOS-Sache.
- **Widget, Kurzbefehl, Teilen** sind eigene Prozesse. Sie nutzen denselben Kern und dieselbe Datei im App-Group-Ordner; Schreiben läuft über `NSFileCoordinator`, damit sich App und Erweiterung nicht überschreiben.

### Ordner

```
shared/
  src/commonMain/kotlin/mono/
    model/    MonoState, Done, TimerState, TaskColor, Column
    board/    Board
    timer/    FocusTimer
    sync/     SyncCode, SyncKeys, SyncCrypto, PayloadCodec, Merger, SyncApi, SyncEngine
    store/    StateStore, FileStateStore
    MonoController.kt
  src/commonTest/kotlin/   Tests, lesen docs/sync-testdata.json
  src/iosMain/, src/jvmMain/   nur wo nötig (expect/actual)
iosApp/
  Mono/            App, Views, AppModel, Dienste
  MonoWidget/      Widget und Live Activity
  MonoIntents/     Kurzbefehle (App Intents)
  MonoShare/       Teilen-Erweiterung
  MonoShield/      Fokus-Sperre (DeviceActivity-Erweiterung)
```

## 4. Klassendiagramm: Kern

`ByText<V>` steht für `Map<String, V>`, Schlüssel ist der Aufgabentext.

```mermaid
classDiagram
  direction LR

  class MonoState {
    +now: List~String~
    +backlog: List~String~
    +later: List~String~
    +doneText: String?
    +history: List~Done~
    +colors: ByText~TaskColor~
    +spent: ByText~Long~
    +notes: ByText~String~
    +timer: TimerState
    +focusMin: Int
    +breakMin: Int
    +extras: JsonObject
  }
  class Done {
    +t: String
    +at: Long
    +ms: Long?
  }
  class TimerState {
    +mode: TimerMode
    +running: Boolean
    +endsAt: Long
    +left: Long?
    +task: String?
    +at: Long
    +runFrom: Long
  }
  class TimerMode {
    <<enumeration>>
    FOCUS
    BREAK
  }
  class TaskColor {
    <<enumeration>>
    RED
    ORANGE
    YELLOW
    GREEN
    BLUE
    PURPLE
  }
  class Column {
    <<enumeration>>
    NOW
    BACKLOG
    LATER
  }
  MonoState *-- Done
  MonoState *-- TimerState
  TimerState --> TimerMode
  MonoState --> TaskColor

  class Board {
    <<object>>
    +MAX_NOW = 3
    +HISTORY_MAX = 300
    +add(s, text, col) AddResult
    +complete(s, now) MonoState
    +move(s, text, col, index) MonoState
    +rename(s, old, new) MonoState
    +remove(s, text) MonoState
    +setColor(s, text, color) MonoState
    +setNote(s, text, note) MonoState
  }
  class FocusTimer {
    <<object>>
    +start(s, now) MonoState
    +hold(s, now) MonoState
    +skip(s, now) MonoState
    +reset(s, now) MonoState
    +remaining(s, now) Long
    +creditFocus(s, now) MonoState
  }
  Board ..> MonoState
  Board ..> Column
  FocusTimer ..> MonoState

  class MonoController {
    +state: StateFlow~MonoState~
    +syncStatus: StateFlow~SyncStatus~
    +dispatch(action)
    +startSync(code)
    +stopSync()
  }
  class StateStore {
    <<interface>>
    +load() MonoState?
    +save(s)
  }
  class FileStateStore
  class Clock {
    <<interface>>
    +now() Long
  }
  StateStore <|.. FileStateStore
  MonoController --> StateStore
  MonoController --> Clock
  MonoController ..> Board
  MonoController ..> FocusTimer
  MonoController --> SyncEngine

  class SyncSession {
    +code: String
    +rev: Int
    +last: String?
    +at: Long
  }
  class SyncCode {
    <<object>>
    +generate() String
    +normalize(input) String
    +format(code) String
    +fromLink(url) String?
  }
  class SyncKeys {
    +id: String
    +key: ByteArray
    +derive(code)$ SyncKeys
  }
  class SyncCrypto {
    <<object>>
    +encrypt(key, text) String
    +decrypt(key, data) String
  }
  class PayloadCodec {
    <<object>>
    +encode(s) String
    +decode(json) MonoState
  }
  class Merger {
    <<object>>
    +merge(remote, local) MonoState
  }
  class SyncApi {
    +get(id) Remote
    +put(id, base, data) PutResult
    +delete(id)
  }
  class SyncEngine {
    +session: SyncSession?
    +syncNow(local) SyncOutcome
  }
  SyncEngine --> SyncApi
  SyncEngine --> SyncSession
  SyncEngine ..> SyncKeys
  SyncEngine ..> SyncCrypto
  SyncEngine ..> PayloadCodec
  SyncEngine ..> Merger
  SyncKeys ..> SyncCode
```

Hinweise:
- **Alles in `Board`, `FocusTimer`, `Merger` und `SyncCrypto` ist eine reine Funktion:** Zustand rein, neuer Zustand raus, Zeit kommt als Parameter. Das macht sie leicht testbar und direkt mit `sync-testdata.json` prüfbar.
- `TimerState.runFrom` gibt es nur lokal; `PayloadCodec` lässt es beim Schreiben weg (wie `syncTimerOf` in der Web-App).
- `extras` nimmt unbekannte Felder wie `themes` auf und schreibt sie unverändert zurück (N-05).
- `MonoController` ist die einzige Stelle mit Seiteneffekten: speichern, Sync anstoßen (1,5 s entprellt), Zustand veröffentlichen.

## 5. Klassendiagramm: iPhone

```mermaid
classDiagram
  direction LR
  class MonoApp {
    <<App>>
  }
  class AppModel {
    <<Observable>>
    +state: MonoState
    +syncStatus: SyncStatus
    +add(text, asFocus)
    +complete()
    +startTimer()
  }
  class DeviceSettings {
    +theme: String
    +taskScale: Int
    +language: String
  }
  class FocusView
  class BoardView
  class AddTaskSheet
  class TimerView
  class SyncView
  class QRScannerView
  class NotificationScheduler {
    +schedulePhaseEnd(at, mode)
    +cancel()
  }
  class LiveActivityController {
    +start(task, endsAt)
    +update(state)
    +end()
  }
  class FocusShield {
    +requestAuthorization()
    +pickApps()
    +shieldOn()
    +shieldOff()
  }
  class MonoController {
    <<Kotlin>>
  }
  MonoApp --> AppModel
  MonoApp --> DeviceSettings
  AppModel --> MonoController
  AppModel --> NotificationScheduler
  AppModel --> LiveActivityController
  AppModel --> FocusShield
  FocusView --> AppModel
  BoardView --> AppModel
  AddTaskSheet --> AppModel
  TimerView --> AppModel
  SyncView --> AppModel
  SyncView --> QRScannerView
```

`AppModel` beobachtet `MonoController.state` und plant bei jeder Timer-Änderung die Benachrichtigung neu (`endsAt`). Live Activity und Fokus-Sperre (beide Phase 3) hängen am selben Punkt.

## 6. Abläufe

### 6.1 Schnell ablegen per Kurzbefehl (Phase 3)

```mermaid
sequenceDiagram
  actor U as Nutzer
  participant I as AddTaskIntent
  participant C as MonoController
  participant B as Board
  participant F as FileStateStore
  participant S as SyncEngine
  U->>I: "Mono: Steuer vorbereiten"
  I->>C: dispatch(Add "Steuer vorbereiten", BACKLOG)
  C->>F: load()
  C->>B: add(state, text, BACKLOG)
  alt Text gibt es schon
    B-->>C: Duplicate(column)
    C-->>I: Fehler
    I-->>U: "steht schon in Als Nächstes"
  else neu
    B-->>C: Added(newState)
    C->>F: save(newState)
    C->>S: syncNow(newState)
    I-->>U: "In Als Nächstes notiert"
  end
```

### 6.2 Sync mit Konflikt

```mermaid
sequenceDiagram
  participant C as MonoController
  participant E as SyncEngine
  participant W as Worker
  C->>E: syncNow(local)
  E->>W: GET /v1/id
  W-->>E: rev 7, data
  alt rev 7 größer als session.rev
    E->>E: entschlüsseln, ggf. Merger.merge(remote, local)
    E->>E: session.rev = 7, last = remote
    E-->>C: neuer Zustand anwenden
  end
  E->>W: PUT base 7, data
  alt anderes Gerät war schneller
    W-->>E: 409, rev 8, data
    E->>E: zusammenführen, nochmal (höchstens 3 Versuche)
    E->>W: PUT base 8, data
  end
  W-->>E: rev 9
  E->>E: session.rev = 9, last = gesendet
  E-->>C: Ok
```

### 6.3 Koppeln per QR-Code

```mermaid
sequenceDiagram
  actor U as Nutzer
  participant P as Web-App (PC)
  participant V as SyncView (iPhone)
  participant C as MonoController
  participant W as Worker
  U->>P: Sync einschalten
  P->>P: Code erzeugen, QR mit #sync=code zeigen
  U->>V: QR scannen
  V->>C: startSync(SyncCode.fromLink(url))
  C->>W: GET /v1/id
  W-->>C: Stand der Web-App
  C->>C: entschlüsseln, mit eigenen Aufgaben zusammenführen
  C->>W: PUT base rev
  C-->>V: verbunden
```

### 6.4 Timer

```mermaid
stateDiagram-v2
  [*] --> FokusBereit
  FokusBereit --> FokusLäuft: start
  FokusLäuft --> FokusAngehalten: hold
  FokusAngehalten --> FokusLäuft: start
  FokusLäuft --> PauseBereit: endsAt erreicht / skip
  FokusAngehalten --> PauseBereit: skip
  PauseBereit --> PauseLäuft: start
  PauseLäuft --> FokusBereit: endsAt erreicht / skip
  FokusLäuft --> FokusBereit: reset
  FokusAngehalten --> FokusBereit: reset
  PauseLäuft --> FokusBereit: reset
```

- **Läuft:** `endsAt` ist gesetzt; die Restzeit wird immer neu aus `endsAt − jetzt` berechnet.
- **Angehalten:** `left` hält die Restzeit, `endsAt` ist 0.
- Bei jedem Wechsel wird `timer.at` gesetzt; das entscheidet beim Sync, welcher Timer gewinnt.
- Beim Anhalten, Phasenende, Überspringen und Zurücksetzen schreibt `creditFocus` die gelaufene Fokuszeit der Aufgabe gut (`spent`).
- Die App plant beim Start eine Benachrichtigung auf `endsAt` und nimmt sie beim Anhalten zurück.

## 7. Offen

- Welcher `cryptography-kotlin`-Provider auf iOS AES-GCM kann, sonst eigene `expect/actual`-Umsetzung mit CryptoKit
- Versionsfeld `v` im Inhalt, bevor die App dazukommt
- Mindestversion iOS 17 bestätigen
- Welche Themes ins MVP kommen
- Repo: hier weiterbauen oder eigenes Repo `mono`
