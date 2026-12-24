#if DEBUG
import Foundation
import MonoCore

/// Launch arguments for UI tests and screenshots; not part of the app that goes to the App Store.
/// `-uitest`: start with an empty board that is thrown away. `-demo`: with sample tasks.
enum Demo {
    private static let arguments = ProcessInfo.processInfo.arguments
    static let isTest = arguments.contains("-uitest")

    static func fillIfAsked(_ core: CoreBridge) {
        guard isTest, arguments.contains("-demo") else { return }
        let german = Locale.current.language.languageCode?.identifier == "de"
        let t = german
            ? ["Angebot schreiben", "Rechnung prüfen", "Steuer vorbereiten", "Zahnarzt anrufen", "Einkaufen", "Fahrrad reparieren", "Japanisch lernen", "E-Mails beantworten", "Preise von 2026 verwenden"]
            : ["Write proposal", "Check invoice", "Prepare taxes", "Call the dentist", "Go shopping", "Repair the bike", "Learn Japanese", "Answer emails", "Use the 2026 prices"]
        _ = core.dispatch(action: ActionAdd(text: t[7], column: .next))
        _ = core.dispatch(action: ActionComplete(text: t[7]))
        for (text, column) in [(t[1], Column.now), (t[0], .now), (t[2], .next), (t[3], .next), (t[4], .next), (t[5], .someday), (t[6], .someday)] {
            _ = core.dispatch(action: ActionAdd(text: text, column: column))
        }
        _ = core.dispatch(action: ActionSetColor(text: t[0], color: .blue))
        _ = core.dispatch(action: ActionSetColor(text: t[3], color: .green))
        _ = core.dispatch(action: ActionSetNote(text: t[0], note: t[8]))
    }
}
#endif
