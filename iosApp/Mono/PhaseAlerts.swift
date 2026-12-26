import MonoCore
import UserNotifications

/// Notifications that iOS delivers even when Mono is closed: the end of a focus or break phase, the end of a routine step,
/// and reminders for tasks and routines. All are planned on the iPhone; nothing is sent over a server.
final class PhaseAlerts: NSObject, UNUserNotificationCenterDelegate {
    private static let id = "phase-end"
    private static let step = "step-end"
    private let center = UNUserNotificationCenter.current()
    private var planned: Task<Void, Never>?
    private var plannedStep: Task<Void, Never>?
    private var plannedReminders: Task<Void, Never>?
    private var reminders: ReminderPlan?
    /// Kinds that were switched off: `focus`, `break`, `step`, `rout`, `due`.
    var off: Set<String> = []
    var sound = true {
        didSet { if sound != oldValue { reminders = nil } }   // plan them again with or without sound
    }
    /// Called with the notification's id when someone taps it.
    var opened: (String) -> Void = { _ in }

    override init() {
        super.init()
        center.delegate = self
    }

    /// Asks for permission when it is clear what it is for: at the first start of the timer or the first reminder. iOS shows this only once.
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
        guard state.timer.running, end > .now, !off.contains(isBreak ? "break" : "focus") else { return }

        let content = UNMutableNotificationContent()
        content.sound = sound ? .default : nil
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

    /// Waits until iOS has got the end of the phase, see `Glance.finish`.
    func finish() async { await planned?.value }

    /// The end of the running routine step; nil takes it back.
    func updateStep(_ text: String?, end: Date?) {
        plannedStep?.cancel()
        center.removePendingNotificationRequests(withIdentifiers: [Self.step])
        guard let text, let end, end > .now, !off.contains("step") else { return }
        let content = UNMutableNotificationContent()
        content.sound = sound ? .default : nil
        content.title = String(localized: "Time for the next step")
        content.body = String(localized: "“\(text)” is up.")
        let trigger = UNTimeIntervalNotificationTrigger(timeInterval: end.timeIntervalSinceNow, repeats: false)
        let request = UNNotificationRequest(identifier: Self.step, content: content, trigger: trigger)
        plannedStep = Task { [center] in
            guard !Task.isCancelled else { return }
            try? await center.add(request)
        }
    }

    /// Replaces the planned reminders, if anything about them changed.
    func update(_ plan: ReminderPlan) {
        guard plan != reminders else { return }
        reminders = plan
        let before = plannedReminders
        before?.cancel()
        plannedReminders = Task { [center] in
            await before?.value   // one after the other, so that an old plan can't be added after a new one
            guard !Task.isCancelled else { return }
            let old = await center.pendingNotificationRequests().map(\.identifier).filter { $0.hasPrefix("due-") || $0.hasPrefix("routine-") }
            center.removePendingNotificationRequests(withIdentifiers: old)
            for item in plan.items {
                guard !Task.isCancelled else { return }
                let content = UNMutableNotificationContent()
                content.sound = sound ? .default : nil
                content.title = item.title
                content.body = item.body
                let parts = Day.local.dateComponents([.year, .month, .day, .hour, .minute], from: item.at)
                let trigger = UNCalendarNotificationTrigger(dateMatching: parts, repeats: false)
                try? await center.add(UNNotificationRequest(identifier: item.id, content: content, trigger: trigger))
            }
        }
    }

    nonisolated func userNotificationCenter(
        _ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse, withCompletionHandler done: @escaping () -> Void
    ) {
        let id = response.notification.request.identifier
        Task { @MainActor in self.opened(id) }
        done()
    }

    /// Also shown while Mono is open.
    nonisolated func userNotificationCenter(
        _ center: UNUserNotificationCenter, willPresent notification: UNNotification,
        withCompletionHandler done: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        done([.banner, .sound])
    }
}
