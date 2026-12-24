import MonoCore
import UserNotifications

/// Announces the end of a focus or break phase with a notification that iOS delivers even when Mono is closed.
/// It is planned when the timer starts and taken back when it stops. Nothing is sent over a server.
final class PhaseAlerts: NSObject, UNUserNotificationCenterDelegate {
    private static let id = "phase-end"
    private let center = UNUserNotificationCenter.current()
    private var planned: Task<Void, Never>?

    override init() {
        super.init()
        center.delegate = self
    }

    /// Asks for permission at the first start of the timer, when it is clear what it is for. iOS shows this only once.
    func askOnce() {
        #if DEBUG
        if Demo.isTest { return }   // the system's question would cover the screen in UI tests
        #endif
        Task { [center] in _ = try? await center.requestAuthorization(options: [.alert, .sound]) }
    }

    func update(state: MonoState, isBreak: Bool) {
        planned?.cancel()
        center.removePendingNotificationRequests(withIdentifiers: [Self.id])
        let end = Date(ms: state.timer.endsAt)
        guard state.timer.running, end > .now else { return }

        let content = UNMutableNotificationContent()
        content.sound = .default
        if isBreak {
            content.title = String(localized: "The break is over")
            if let focus = state.focus { content.body = String(localized: "Continue with: \(focus)") }
        } else {
            content.title = String(localized: "Focus time is over")
            content.body = String(localized: "Time for a \(Int(state.breakMin)) minute break.")
        }
        let trigger = UNTimeIntervalNotificationTrigger(timeInterval: end.timeIntervalSinceNow, repeats: false)
        let request = UNNotificationRequest(identifier: Self.id, content: content, trigger: trigger)
        planned = Task { [center] in
            guard !Task.isCancelled else { return }
            try? await center.add(request)
        }
    }

    /// Also shown while Mono is open.
    nonisolated func userNotificationCenter(
        _ center: UNUserNotificationCenter, willPresent notification: UNNotification,
        withCompletionHandler done: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        done([.banner, .sound])
    }
}
