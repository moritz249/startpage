import MonoCore
import Observation
import UIKit

/// The app's behaviour around the shared core (`shared/`, Kotlin): holds what the views show, passes changes on to the
/// core and looks after notifications, sync times and the undo notice. All rules for tasks, timer and sync live in the core.
@Observable
final class AppModel {
    /// A short message at the bottom, with Undo when the last change can be taken back.
    struct Notice: Equatable {
        let id = UUID()
        let text: String
        var undo = false
    }

    private(set) var state: MonoState
    private(set) var sync: SyncInfo
    var notice: Notice?

    @ObservationIgnored let core: CoreBridge
    @ObservationIgnored private let alerts = PhaseAlerts()
    @ObservationIgnored private var pauseTask: Task<Void, Never>?
    @ObservationIgnored private var pollTask: Task<Void, Never>?

    init() {
        let device = AppleDevice(autoName: UIDevice.current.name, kind: UIDevice.current.userInterfaceIdiom == .pad ? "tablet" : "phone")
        core = CoreBridge(path: Self.storePath(), device: device)
        #if DEBUG
        Demo.fillIfAsked(core)
        #endif
        state = core.state
        sync = core.sync
        _ = core.watch(
            onState: { [weak self] new in self?.changed(new) },
            onSync: { [weak self] new in self?.sync = new },
            onEvent: { [weak self] event in self?.happened(event) }
        )
    }

    /// One JSON file, written by the core. UI tests start with an empty one.
    private static func storePath() -> String {
        var dir = URL.applicationSupportDirectory.appending(path: "Mono")
        #if DEBUG
        if Demo.isTest { dir = URL.temporaryDirectory.appending(path: UUID().uuidString) }
        #endif
        return dir.appending(path: "mono.json").path(percentEncoded: false)
    }

    /// Takes the new state over at once. The core's callback only comes a moment later, and by then a list in which a row
    /// was just dropped would already have redrawn itself from the old order.
    @discardableResult
    private func dispatch(_ action: Action) -> Outcome {
        let result = core.dispatch(action: action)
        changed(core.state)
        return result
    }

    private func changed(_ new: MonoState) {
        let old = state
        guard old != new else { return }
        state = new
        if old.timer != new.timer || old.focus != new.focus { alerts.update(state: new, isBreak: core.isBreak()) }
    }

    private func happened(_ event: MonoEvent) {
        switch event {
        case is MonoEventPhaseEnded: UINotificationFeedbackGenerator().notificationOccurred(.success)
        case is MonoEventSignedOut: notice = Notice(text: String(localized: "This device was signed out of sync. Your tasks stay here."))
        case is MonoEventSyncDeleted: notice = Notice(text: String(localized: "The sync data was deleted from the server. Sync is now off here, your tasks stay."))
        default: break
        }
    }

    // MARK: App in front and in the background

    /// Catches up on the timer (it runs on timestamps) and syncs now and every 20 seconds, as the web app does.
    func becameActive() {
        core.tick()
        alerts.update(state: state, isBreak: core.isBreak())
        pollTask?.cancel()
        pollTask = Task { [core] in
            while !Task.isCancelled {
                core.syncNow()
                try? await Task.sleep(for: .seconds(20))
            }
        }
    }

    /// Asks iOS for a few more seconds, so that a change made just before leaving still reaches the server.
    func wentToBackground() {
        pollTask?.cancel()
        endPause()
        guard sync.phase != "off" else { return }
        let app = UIApplication.shared
        var id = UIBackgroundTaskIdentifier.invalid
        func end() {
            guard id != .invalid else { return }
            app.endBackgroundTask(id)
            id = .invalid
        }
        id = app.beginBackgroundTask { MainActor.assumeIsolated { end() } }
        core.syncNow()
        Task {
            try? await Task.sleep(for: .seconds(8))
            end()
        }
    }

    // MARK: Tasks

    /// New tasks go to Next, as in the web app; `asFocus` makes it the large task. Returns a message if it was refused.
    func add(_ text: String, asFocus: Bool = false) -> String? {
        let result = dispatch(ActionAdd(text: text, column: asFocus ? .now : .next))
        return result.ok ? nil : refusal(result, text)
    }

    private func refusal(_ r: Outcome, _ text: String) -> String? {
        guard let column = r.duplicate else { return nil }
        return String(localized: "“\(text)” is already in \(column.title).")
    }

    /// Completes the large task, shows it as done for a moment and lets the next one move up.
    func completeFocus() {
        guard let focus = state.focus, state.doneText == nil else { return }
        complete(focus)
        pauseTask?.cancel()
        pauseTask = Task { [weak self] in
            try? await Task.sleep(for: .seconds(1.8))
            guard !Task.isCancelled else { return }
            self?.endPause()
        }
    }

    func endPause() {
        pauseTask?.cancel()
        if state.doneText != nil { dispatch(ActionClearDone.shared) }
    }

    func complete(_ text: String) {
        dispatch(ActionComplete(text: text))
        UIImpactFeedbackGenerator(style: .medium).impactOccurred()
        notice = Notice(text: String(localized: "“\(text)” done"), undo: true)
    }

    func remove(_ text: String) {
        dispatch(ActionRemove(text: text))
        notice = Notice(text: String(localized: "“\(text)” deleted"), undo: true)
    }

    func clearNext() {
        dispatch(ActionClearNext.shared)
        notice = Notice(text: String(localized: "Next cleared"), undo: true)
    }

    /// Brings a task back from the Done list; like a new one it goes to Next.
    func restore(_ text: String) {
        guard dispatch(ActionRestore(text: text)).ok else { return }
        if state.now.contains(text) { move(text, to: .next) }
        notice = Notice(text: String(localized: "“\(text)” is back in Next"), undo: true)
    }

    func undo() {
        pauseTask?.cancel()
        _ = core.undo()
        changed(core.state)
        notice = nil
    }

    /// `index` nil: at the end.
    func move(_ text: String, to column: Column, index: Int? = nil) {
        dispatch(ActionMove(text: text, to: column, index: index.map { KotlinInt(int: Int32($0)) }))
    }

    /// The first task from Next, otherwise from Someday, becomes the large one.
    func pullNext() {
        guard let text = state.backlog.first ?? state.later.first else { return }
        move(text, to: .now, index: 0)
    }

    /// Returns a message if the new text was refused.
    func rename(_ old: String, to new: String) -> String? {
        let result = dispatch(ActionRename(old: old, new: new))
        return result.ok ? nil : refusal(result, new)
    }

    func setColor(_ text: String, _ color: TaskColor?) { dispatch(ActionSetColor(text: text, color: color)) }
    func setNote(_ text: String, _ note: String) { dispatch(ActionSetNote(text: text, note: note)) }

    // MARK: Timer

    func startTimer() {
        alerts.askOnce()
        dispatch(ActionStartTimer.shared)
    }

    func holdTimer() { dispatch(ActionHoldTimer.shared) }
    func skipPhase() { dispatch(ActionSkipPhase.shared) }
    func resetTimer() { dispatch(ActionResetTimer.shared) }

    func setMinutes(_ minutes: Int, forBreak: Bool) {
        let kind: TimerMode = forBreak ? TimerMode.focus.other : .focus
        dispatch(ActionSetDuration(kind: kind, minutes: Int32(minutes)))
    }

    /// Remaining time of the current phase in seconds, rounded up so that it starts at 25:00 and ends at 0:00.
    func remaining(at date: Date) -> Int {
        Int((Double(core.remainingMs(now: date.ms)) / 1000).rounded(.up))
    }

    /// How much of the current phase is over, 0…1.
    func progress(at date: Date) -> Double {
        1 - Double(core.remainingMs(now: date.ms)) / Double(max(1, core.phaseMs()))
    }

    // MARK: Everything

    func resetAll() {
        core.resetAll()
        notice = nil
    }
}

extension Date {
    /// Milliseconds since 1970, as the core counts.
    var ms: Int64 { Int64(timeIntervalSince1970 * 1000) }
    init(ms: Int64) { self.init(timeIntervalSince1970: Double(ms) / 1000) }
}

extension Column {
    var title: String {
        switch self {
        case .now: String(localized: "Now")
        case .next: String(localized: "Next")
        default: String(localized: "Someday")
        }
    }

    static let all: [Column] = [.now, .next, .someday]
}
