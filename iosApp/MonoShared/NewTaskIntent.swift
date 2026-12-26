import AppIntents
import Observation

/// Opens Mono with the field for a new task: from the Lock Screen, Control Center, the Action button or a shortcut.
/// Has to be part of the app and the widget extension; otherwise iOS doesn't open the app. It runs in the app.
nonisolated struct NewTaskIntent: AppIntent {
    static let title: LocalizedStringResource = "New task"
    static let description: IntentDescription? = IntentDescription("Opens Mono with the field for a new task.")
    static let openAppWhenRun = true

    @MainActor func perform() async throws -> some IntentResult {
        OutsideRequest.shared.newTask = true
        return .result()
    }
}

/// What was asked for outside the app; the first view picks it up, also right after the start.
@MainActor @Observable
final class OutsideRequest {
    static let shared = OutsideRequest()
    var newTask = false
    var startFocus = false
}
