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

/// Pauses the focus timer without opening Mono: the button in the Live Activity and in the widget. As a `LiveActivityIntent` it runs in
/// the app, which iOS starts in the background for it if needed.
nonisolated struct PauseTimerIntent: LiveActivityIntent {
    static let title: LocalizedStringResource = "Pause the timer"
    /// Only for the buttons, not in Shortcuts.
    static let isDiscoverable = false

    @MainActor func perform() async throws -> some IntentResult {
        await OutsideRequest.shared.holdTimer?(true)
        return .result()
    }
}

nonisolated struct ResumeTimerIntent: LiveActivityIntent {
    static let title: LocalizedStringResource = "Resume the timer"
    /// Only for the buttons, not in Shortcuts.
    static let isDiscoverable = false

    @MainActor func perform() async throws -> some IntentResult {
        await OutsideRequest.shared.holdTimer?(false)
        return .result()
    }
}

/// What was asked for outside the app; the first view picks it up, also right after the start.
@MainActor @Observable
final class OutsideRequest {
    static let shared = OutsideRequest()
    var newTask = false
    var startFocus = false
    /// Set by the app: pauses (true) or resumes the timer. No view is needed for it, because there may be none.
    @ObservationIgnored var holdTimer: (@MainActor (Bool) async -> Void)?
}
