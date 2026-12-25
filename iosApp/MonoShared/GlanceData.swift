import Foundation

/// The small copy of the board that the widget shows. The tasks themselves stay in the app's own file: the widget can't change or
/// lose anything, and without this file it only asks to open Mono.
nonisolated struct GlanceData: Codable, Equatable, Sendable {
    /// Colours as 0xRRGGBBAA.
    struct Palette: Codable, Equatable, Sendable {
        var bg, fg, muted: UInt32
    }

    struct Phase: Codable, Equatable, Sendable {
        var isBreak: Bool
        var start, end: Date
    }

    /// The large task; in the simple mode the first one in the list.
    var task: String?
    var next: [String]
    var simple: Bool
    /// The running phase, nil while the timer is paused or off.
    var phase: Phase?
    var light, dark: Palette

    // MARK: File in the app group, the only folder both can read

    /// Nil if the app was signed without the app group.
    private static var file: URL? {
        guard let group = Bundle.main.object(forInfoDictionaryKey: "MonoAppGroup") as? String else { return nil }
        return FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: group)?.appending(path: "glance.json")
    }

    static func load() -> GlanceData? {
        guard let file, let data = try? Data(contentsOf: file) else { return nil }
        return try? JSONDecoder().decode(GlanceData.self, from: data)
    }

    /// False if there is no app group.
    func save() -> Bool {
        guard let file = Self.file, let data = try? JSONEncoder().encode(self) else { return false }
        return (try? data.write(to: file, options: .atomic)) != nil
    }
}
