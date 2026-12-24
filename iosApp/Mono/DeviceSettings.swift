import Foundation
import Observation

/// Settings that stay on this iPhone (they are not synced), kept in the user defaults.
@Observable
final class DeviceSettings {
    enum Mode: String, CaseIterable { case auto, light, dark }

    static let taskScales = 0.6...1.6

    var theme: String { didSet { store.set(theme, forKey: "theme") } }
    var mode: Mode { didSet { store.set(mode.rawValue, forKey: "mode") } }
    /// Size of the large task, 1 = normal.
    var taskScale: Double { didSet { store.set(taskScale, forKey: "taskScale") } }
    var timerOn: Bool { didSet { store.set(timerOn, forKey: "timerOn") } }

    private let store = UserDefaults.standard

    init() {
        store.register(defaults: ["theme": "papier", "mode": "auto", "taskScale": 1.0, "timerOn": true])
        theme = store.string(forKey: "theme") ?? "papier"
        mode = Mode(rawValue: store.string(forKey: "mode") ?? "") ?? .auto
        taskScale = store.double(forKey: "taskScale")
        timerOn = store.bool(forKey: "timerOn")
    }

    func reset() {
        theme = "papier"
        mode = .auto
        taskScale = 1
        timerOn = true
    }
}
