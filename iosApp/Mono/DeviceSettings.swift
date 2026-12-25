import Foundation
import Observation

/// Settings that stay on this iPhone (they are not synced), kept in the user defaults.
@Observable
final class DeviceSettings {
    nonisolated enum Mode: String, CaseIterable { case auto, light, dark }

    static let taskScales = 0.6...1.6

    var theme: String { didSet { store.set(theme, forKey: "theme") } }
    var mode: Mode { didSet { store.set(mode.rawValue, forKey: "mode") } }
    /// Size of the large task, 1 = normal.
    var taskScale: Double { didSet { store.set(taskScale, forKey: "taskScale") } }
    var timerOn: Bool { didSet { store.set(timerOn, forKey: "timerOn") } }

    /// The Routines tab; off, no routine reminds either.
    var routinesOn: Bool { didSet { store.set(routinesOn, forKey: "routinesOn") } }
    /// The short explanation on the Routines tab was read.
    var routinesExplained: Bool { didSet { store.set(routinesExplained, forKey: "routinesExplained") } }
    /// Read the steps of a running routine aloud.
    var readSteps: Bool { didSet { store.set(readSteps, forKey: "readSteps") } }

    private let store = UserDefaults.standard

    init() {
        store.register(defaults: ["theme": "papier", "mode": "auto", "taskScale": 1.0, "timerOn": true, "routinesOn": true])
        theme = store.string(forKey: "theme") ?? "papier"
        mode = Mode(rawValue: store.string(forKey: "mode") ?? "") ?? .auto
        taskScale = store.double(forKey: "taskScale")
        timerOn = store.bool(forKey: "timerOn")
        routinesOn = store.bool(forKey: "routinesOn")
        routinesExplained = store.bool(forKey: "routinesExplained")
        readSteps = store.bool(forKey: "readSteps")
    }

    func reset() {
        theme = "papier"
        mode = .auto
        taskScale = 1
        timerOn = true
        routinesOn = true
        routinesExplained = false
        readSteps = false
    }
}
