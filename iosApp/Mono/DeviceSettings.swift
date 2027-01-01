import Foundation
import Observation

/// Settings that stay on this iPhone, kept in the user defaults. The look is one of them; `SharedLook` in the core carries it to
/// the other devices (see Theme/Look.swift).
@Observable
final class DeviceSettings {
    nonisolated enum Mode: String, CaseIterable { case auto, light, dark }

    /// What was chosen for one theme. Nil = nothing chosen yet.
    nonisolated struct LookChoice: Codable, Equatable {
        var mode: String?
        var wallpaper: String?
        var font: String?
    }

    /// Everything about the look: a value of its own, so that one `onChange` sees every change.
    nonisolated struct Look: Codable, Equatable {
        var choices: [String: LookChoice] = [:]
        /// Accent colour per concrete theme (light and dark are two), like `#2f5fd0`.
        var accents: [String: String] = [:]
        /// Style of a theme that has several (Bauhaus).
        var variants: [String: String] = [:]
    }

    /// Kinds of notifications, named as in the web app.
    nonisolated enum Note: String, CaseIterable { case focus, `break`, step, rout, due }

    static let taskScales = 0.6...2.5
    static let otherScales = 0.6...1.6

    // MARK: Look

    var theme: String { didSet { store.set(theme, forKey: "theme"); keepTheme() } }
    /// Themes added from the theme store. The chosen one is always among them, also when it was chosen on another device.
    var added: [String] { didSet { store.set(added, forKey: "added") } }
    /// For themes without a choice of their own.
    var mode: Mode { didSet { store.set(mode.rawValue, forKey: "mode") } }
    var look: Look { didSet { store.set(try? JSONEncoder().encode(look), forKey: "look") } }
    var sameLook: Bool { didSet { store.set(sameLook, forKey: "sameLook") } }
    var wallpaperMoves: Bool { didSet { store.set(wallpaperMoves, forKey: "wallpaperMoves") } }
    /// How many times faster than usual, and how much stronger the pattern is.
    var wallpaperSpeed: Double { didSet { store.set(wallpaperSpeed, forKey: "wallpaperSpeed") } }
    var wallpaperStrength: Double { didSet { store.set(wallpaperStrength, forKey: "wallpaperStrength") } }
    static let wallpaperSpeeds = [1, 2, 3.5], wallpaperStrengths = [0.6, 1, 1.4]
    var iconsOff: Bool { didSet { store.set(iconsOff, forKey: "iconsOff") } }
    var emoji: Bool { didSet { store.set(emoji, forKey: "emoji") } }
    /// anksbanks shows emoji unless this is switched off.
    var emojiAnks: Bool { didSet { store.set(emojiAnks, forKey: "emojiAnks") } }
    var shapes: Bool { didSet { store.set(shapes, forKey: "shapes") } }
    /// Start aligned to the left instead of centred.
    var alignLeft: Bool { didSet { store.set(alignLeft, forKey: "alignLeft") } }
    /// Size of the large task, 1 = normal.
    var taskScale: Double { didSet { store.set(taskScale, forKey: "taskScale") } }
    var buttonScale: Double { didSet { store.set(buttonScale, forKey: "buttonScale") } }
    var timerScale: Double { didSet { store.set(timerScale, forKey: "timerScale") } }

    // MARK: Behaviour

    /// Only one list of tasks; no focus, no timer.
    var simple: Bool { didSet { store.set(simple, forKey: "simple") } }
    var simpleLater: Bool { didSet { store.set(simpleLater, forKey: "simpleLater") } }
    var simpleDone: Bool { didSet { store.set(simpleDone, forKey: "simpleDone") } }
    var simpleOnTop: Bool { didSet { store.set(simpleOnTop, forKey: "simpleOnTop") } }
    var simpleLarge: Bool { didSet { store.set(simpleLarge, forKey: "simpleLarge") } }
    var timerOn: Bool { didSet { store.set(timerOn, forKey: "timerOn") } }
    /// The running timer on the Lock Screen and in the Dynamic Island.
    var liveTimer: Bool { didSet { store.set(liveTimer, forKey: "liveTimer") } }
    /// Off at first: anyone can read the Lock Screen.
    var taskWhenLocked: Bool { didSet { store.set(taskWhenLocked, forKey: "taskWhenLocked") } }
    var stayAwake: Bool { didSet { store.set(stayAwake, forKey: "stayAwake") } }
    var upNext: Bool { didSet { store.set(upNext, forKey: "upNext") } }
    var noteFolded: Bool { didSet { store.set(noteFolded, forKey: "noteFolded") } }
    var somedayOn: Bool { didSet { store.set(somedayOn, forKey: "somedayOn") } }
    var somedayOpen: Bool { didSet { store.set(somedayOpen, forKey: "somedayOpen") } }
    /// The Routines tab; off, no routine reminds either.
    var routinesOn: Bool { didSet { store.set(routinesOn, forKey: "routinesOn") } }
    /// Under a task in the lists.
    var rowNotes: Bool { didSet { store.set(rowNotes, forKey: "rowNotes") } }
    var rowDue: Bool { didSet { store.set(rowDue, forKey: "rowDue") } }
    /// The circle in front of a task that completes it; without it by swiping or with ⋯.
    var rowCircle: Bool { didSet { store.set(rowCircle, forKey: "rowCircle") } }
    /// Around the large task on Start.
    var startNote: Bool { didSet { store.set(startNote, forKey: "startNote") } }
    var startDue: Bool { didSet { store.set(startDue, forKey: "startDue") } }
    /// The large button Done; without it, completing is in the menu ⋯.
    var startDone: Bool { didSet { store.set(startDone, forKey: "startDone") } }
    /// The way to the completed tasks at the end of the board; it is also in the menu ⋯.
    var boardDone: Bool { didSet { store.set(boardDone, forKey: "boardDone") } }
    /// In a running routine: the time of a step, with its signal, and what comes next.
    var runTimer: Bool { didSet { store.set(runTimer, forKey: "runTimer") } }
    var runNext: Bool { didSet { store.set(runNext, forKey: "runNext") } }
    /// Size of the step in a running routine.
    var runScale: Double { didSet { store.set(runScale, forKey: "runScale") } }
    /// Read the steps of a running routine aloud.
    var readSteps: Bool { didSet { store.set(readSteps, forKey: "readSteps") } }
    /// Notifications that were switched off.
    var notesOff: [String] { didSet { store.set(notesOff, forKey: "notesOff") } }
    var sound: Bool { didSet { store.set(sound, forKey: "sound") } }

    // MARK: What was already shown

    var welcomed: Bool { didSet { store.set(welcomed, forKey: "welcomed") } }
    /// “How focus works”, shown when changing to the full mode for the first time.
    var focusExplained: Bool { didSet { store.set(focusExplained, forKey: "focusExplained") } }
    /// How much of the tour on Start was confirmed; `TourStep.count` = over.
    var tour: Int { didSet { store.set(tour, forKey: "tour") } }

    private let store = UserDefaults.standard
    private static let keys = [
        "theme", "added", "mode", "look", "sameLook", "wallpaperMoves", "wallpaperSpeed", "wallpaperStrength", "iconsOff", "emoji", "emojiAnks", "shapes", "alignLeft", "taskScale", "buttonScale",
        "timerScale", "simple", "simpleLater", "simpleDone", "simpleOnTop", "simpleLarge", "timerOn", "liveTimer", "taskWhenLocked", "stayAwake", "upNext", "noteFolded",
        "somedayOn", "somedayOpen", "routinesOn", "readSteps", "notesOff", "sound", "welcomed", "focusExplained", "tour",
        "rowNotes", "rowDue", "rowCircle", "startNote", "startDue", "startDone", "boardDone", "runTimer", "runNext", "runScale",
    ]

    /// `isFirstStart`: Mono was never used on this iPhone. It then begins like the web app: with the welcome and the simple list.
    /// Whoever used the app before keeps what they know.
    init(isFirstStart: Bool) {
        if store.object(forKey: "setUp") == nil {
            store.set(true, forKey: "setUp")
            if isFirstStart { for (key, value) in Self.newUser { store.set(value, forKey: key) } }
        }
        store.register(defaults: [
            "theme": "papier", "mode": "auto", "sameLook": true, "wallpaperMoves": true, "wallpaperSpeed": 1.0, "wallpaperStrength": 1.0, "emojiAnks": true, "taskScale": 1.0, "buttonScale": 1.0,
            "timerScale": 1.0, "simpleDone": true, "liveTimer": true, "stayAwake": true, "upNext": true, "somedayOn": true, "somedayOpen": true,
            "routinesOn": true, "sound": true, "welcomed": true, "focusExplained": true, "tour": TourStep.count,
            "rowNotes": true, "rowDue": true, "rowCircle": true, "startNote": true, "startDue": true, "startDone": true, "boardDone": true, "runTimer": true, "runScale": 1.0,
        ])
        theme = store.string(forKey: "theme") ?? "papier"
        mode = Mode(rawValue: store.string(forKey: "mode") ?? "") ?? .auto
        look = store.data(forKey: "look").flatMap { try? JSONDecoder().decode(Look.self, from: $0) } ?? Look()
        added = []
        sameLook = store.bool(forKey: "sameLook")
        wallpaperMoves = store.bool(forKey: "wallpaperMoves")
        wallpaperSpeed = max(0.1, store.double(forKey: "wallpaperSpeed"))
        wallpaperStrength = store.double(forKey: "wallpaperStrength")
        iconsOff = store.bool(forKey: "iconsOff")
        emoji = store.bool(forKey: "emoji")
        emojiAnks = store.bool(forKey: "emojiAnks")
        shapes = store.bool(forKey: "shapes")
        alignLeft = store.bool(forKey: "alignLeft")
        taskScale = store.double(forKey: "taskScale")
        buttonScale = store.double(forKey: "buttonScale")
        timerScale = store.double(forKey: "timerScale")
        simple = store.bool(forKey: "simple")
        simpleLater = store.bool(forKey: "simpleLater")
        simpleDone = store.bool(forKey: "simpleDone")
        simpleOnTop = store.bool(forKey: "simpleOnTop")
        simpleLarge = store.bool(forKey: "simpleLarge")
        timerOn = store.bool(forKey: "timerOn")
        liveTimer = store.bool(forKey: "liveTimer")
        taskWhenLocked = store.bool(forKey: "taskWhenLocked")
        stayAwake = store.bool(forKey: "stayAwake")
        upNext = store.bool(forKey: "upNext")
        noteFolded = store.bool(forKey: "noteFolded")
        somedayOn = store.bool(forKey: "somedayOn")
        somedayOpen = store.bool(forKey: "somedayOpen")
        routinesOn = store.bool(forKey: "routinesOn")
        readSteps = store.bool(forKey: "readSteps")
        notesOff = store.stringArray(forKey: "notesOff") ?? []
        sound = store.bool(forKey: "sound")
        welcomed = store.bool(forKey: "welcomed")
        focusExplained = store.bool(forKey: "focusExplained")
        rowNotes = store.bool(forKey: "rowNotes")
        rowDue = store.bool(forKey: "rowDue")
        rowCircle = store.bool(forKey: "rowCircle")
        startNote = store.bool(forKey: "startNote")
        startDue = store.bool(forKey: "startDue")
        startDone = store.bool(forKey: "startDone")
        boardDone = store.bool(forKey: "boardDone")
        runTimer = store.bool(forKey: "runTimer")
        runNext = store.bool(forKey: "runNext")
        runScale = store.double(forKey: "runScale")
        tour = store.integer(forKey: "tour")
        // From before the theme store: whatever was adjusted stays
        added = (store.stringArray(forKey: "added") ?? Theme.store.filter { id in
            let t = Theme.named(id)
            return look.choices[id] != nil || look.accents[t.light.id] != nil || look.accents[t.dark.id] != nil
        }).filter { Theme.store.contains($0) }
        keepTheme()
    }

    private func keepTheme() {
        if Theme.store.contains(theme), !added.contains(theme) { added.append(theme) }
    }

    /// The web app's look for new people: Papier with waves, Space Grotesk and a blue accent.
    private static let newLook = Look(
        choices: ["papier": LookChoice(wallpaper: "wellen", font: "Grotesk")], accents: ["papier": "#2f5fd0", "papierDunkel": "#86a8f0"]
    )

    private static var newUser: [String: Any] {
        ["look": (try? JSONEncoder().encode(newLook)) ?? Data(), "simple": true, "routinesOn": false, "upNext": false, "welcomed": false, "focusExplained": false, "tour": 0]
    }

    // MARK: Reset

    /// All settings as they are now, for `restore`.
    func snapshot() -> [String: Any] {
        Dictionary(uniqueKeysWithValues: Self.keys.compactMap { key in store.object(forKey: key).map { (key, $0) } })
    }

    /// Back to how Mono begins, without the welcome.
    func reset() { apply(Self.newUser.merging(["welcomed": true]) { $1 }) }

    func restore(_ old: [String: Any]) { apply(old) }

    private func apply(_ values: [String: Any]) {
        Self.keys.forEach { store.removeObject(forKey: $0) }
        values.forEach { store.set($1, forKey: $0) }
        let new = DeviceSettings(isFirstStart: false)
        added = new.added; theme = new.theme; mode = new.mode; look = new.look; sameLook = new.sameLook; wallpaperMoves = new.wallpaperMoves
        wallpaperSpeed = new.wallpaperSpeed; wallpaperStrength = new.wallpaperStrength
        iconsOff = new.iconsOff; emoji = new.emoji; emojiAnks = new.emojiAnks; shapes = new.shapes; alignLeft = new.alignLeft
        taskScale = new.taskScale; buttonScale = new.buttonScale; timerScale = new.timerScale
        simple = new.simple; simpleLater = new.simpleLater; simpleDone = new.simpleDone; simpleOnTop = new.simpleOnTop; simpleLarge = new.simpleLarge
        timerOn = new.timerOn; liveTimer = new.liveTimer; taskWhenLocked = new.taskWhenLocked; stayAwake = new.stayAwake; upNext = new.upNext; noteFolded = new.noteFolded
        somedayOn = new.somedayOn; somedayOpen = new.somedayOpen; routinesOn = new.routinesOn; readSteps = new.readSteps
        notesOff = new.notesOff; sound = new.sound; welcomed = new.welcomed
        focusExplained = new.focusExplained; tour = new.tour
        rowNotes = new.rowNotes; rowDue = new.rowDue; rowCircle = new.rowCircle; startNote = new.startNote; startDue = new.startDue; startDone = new.startDone; boardDone = new.boardDone; runTimer = new.runTimer; runNext = new.runNext; runScale = new.runScale
    }
}
