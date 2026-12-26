#if DEBUG
import Foundation
import MonoCore

/// Launch arguments for UI tests and screenshots; not part of the app that goes to the App Store.
/// `-uitest`: start with an empty board that is thrown away. `-demo`: with sample tasks. `-newTask`: as if “New task” on the Lock Screen was tapped.
/// `-pauseOutside`: as if the pause button in the widget was tapped, four seconds after the start.
/// `-startFocus`: as if Siri was asked to start the focus. `-contrast`: as with “Increase Contrast”.
enum Demo {
    private static let arguments = ProcessInfo.processInfo.arguments
    static let isTest = arguments.contains("-uitest")
    static let wantsContrast = isTest && arguments.contains("-contrast")

    static func pauseIfAsked() {
        guard isTest, arguments.contains("-pauseOutside") else { return }
        Task {
            try? await Task.sleep(for: .seconds(4))
            _ = try? await HoldTimerIntent(pause: true).perform()
        }
    }

    static func fillIfAsked(_ core: CoreBridge) {
        if isTest && arguments.contains("-newTask") { OutsideRequest.shared.newTask = true }
        if isTest && arguments.contains("-startFocus") { OutsideRequest.shared.startFocus = true }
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
        for (text, icon) in [(t[0], "pencil"), (t[2], "receipt"), (t[3], "phone"), (t[4], "shopping-cart"), (t[5], "bike"), (t[6], "languages")] {
            _ = core.dispatch(action: ActionSetIcon(text: text, icon: icon))
        }
        _ = core.dispatch(action: ActionSetDue(text: t[0], due: Due(day: Day.text(.now), time: nil)))
        for (id, index) in [("demo1", 0), ("demo2", 5)] where index < RoutineTemplate.all.count {
            let template = RoutineTemplate.all[index]
            var routine = RoutineDraft(id: id, template: template, steps: template.steps)
            routine.days = index == 0 ? Set(0...6) : [1, 2, 3, 4, 5]
            routine.time = index == 0 ? "07:00" : "17:30"
            _ = core.dispatch(action: ActionSaveRoutine(routine: routine.routine))
        }
    }
}
#endif
