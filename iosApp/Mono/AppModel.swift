import AVFoundation
import MonoCore
import Observation
import UIKit

/// The app's behaviour around the shared core (`shared/`, Kotlin): holds what the views show, passes changes on to the
/// core and looks after notifications, sync times and the undo notice. All rules for tasks, routines, timer and sync live in
/// the core.
@Observable
final class AppModel {
    /// A short message at the bottom, with Undo when the last change can be taken back.
    struct Notice: Equatable {
        let id = UUID()
        let text: String
        var undo = false
        /// Something else than taking back the last change on the board; `actionTitle` nil = “Undo”.
        var action: (() -> Void)?
        var actionTitle: String?

        static func == (a: Notice, b: Notice) -> Bool { a.id == b.id }
    }

    private(set) var state: MonoState
    private(set) var sync: SyncInfo
    var notice: Notice?
    /// The routine running on this iPhone. It is kept, so that it goes on after iOS closed the app.
    private(set) var run: RoutineRun?
    /// Where a tapped notification leads; the tabs follow it.
    var goTo: Tab?

    @ObservationIgnored let core: CoreBridge
    @ObservationIgnored private let alerts = PhaseAlerts()
    @ObservationIgnored private var pauseTask: Task<Void, Never>?
    @ObservationIgnored private var pollTask: Task<Void, Never>?
    @ObservationIgnored private let voice = AVSpeechSynthesizer()
    @ObservationIgnored private var remindOfRoutines = true
    private static let runKey = "routineRun"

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
        if let saved = UserDefaults.standard.string(forKey: Self.runKey) { run = core.decodeRun(text: saved) }
        #if DEBUG
        if Demo.isTest { run = nil }
        #endif
        alerts.opened = { [weak self] id in
            self?.goTo = id.hasPrefix("routine-") ? .routines : id.hasPrefix("due-") ? .board : .start
        }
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
        #if FOCUS_LOCK
        if old.timer != new.timer { updateLock() }
        #endif
        planReminders()
    }

    /// Tells iOS which reminders to deliver. `routines` false: the Routines tab is off, so none of them reminds.
    func planReminders(routines: Bool? = nil) {
        if let routines { remindOfRoutines = routines }
        #if DEBUG
        if Demo.isTest { return }
        #endif
        let tasks = state.open.compactMap { text -> ReminderPlan.TaskDue? in
            guard let due = core.due(text: text), let time = due.time else { return nil }
            return .init(text: text, day: due.day, time: time)
        }
        let schedules = !remindOfRoutines ? [] : core.routines().compactMap { r -> ReminderPlan.Schedule? in
            guard let time = r.time, !r.steps.isEmpty, !r.days.isEmpty else { return nil }
            return .init(id: r.id, name: r.title, days: r.days.map(\.intValue), time: time, last: r.last > 0 ? Date(ms: r.last) : nil)
        }
        alerts.update(ReminderPlan(tasks: tasks, routines: schedules, now: .now))
    }

    private func happened(_ event: MonoEvent) {
        switch event {
        case is MonoEventPhaseEnded: UINotificationFeedbackGenerator().notificationOccurred(.success)
        case is MonoEventSignedOut: notice = Notice(text: String(localized: "This device was signed out of sync. Your tasks stay here."))
        case is MonoEventSyncDeleted: notice = Notice(text: String(localized: "The sync data was deleted from the server. Sync is now off here, your tasks stay."))
        default: break
        }
    }

    #if FOCUS_LOCK
    /// Only while a focus phase runs, not in breaks or while it is paused.
    private func updateLock() {
        FocusLock.shared.update(until: state.timer.running && !core.isBreak() ? Date(ms: state.timer.endsAt) : nil)
    }
    #endif

    // MARK: App in front and in the background

    /// Catches up on the timer (it runs on timestamps) and syncs now and every 20 seconds, as the web app does.
    func becameActive() {
        core.tick()
        alerts.update(state: state, isBreak: core.isBreak())
        planReminders()
        planStepEnd()
        #if FOCUS_LOCK
        updateLock()
        #endif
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
    func add(_ text: String, asFocus: Bool = false, icon: String? = nil, due: Due? = nil) -> String? {
        let result = dispatch(ActionAdd(text: text, column: asFocus ? .now : .next))
        guard result.ok else { return refusal(result, text) }
        let key = core.cleanText(text: text)
        if let icon { setIcon(key, icon) }
        if let due { setDue(key, due) }
        return nil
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
        if let action = notice?.action {
            notice = nil
            action()
            return
        }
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

    func setIcon(_ text: String, _ icon: String?) { dispatch(ActionSetIcon(text: text, icon: icon)) }

    func setDue(_ text: String, _ due: Due?) {
        if due?.time != nil { alerts.askOnce() }
        dispatch(ActionSetDue(text: text, due: due))
    }

    /// Reading `state` first makes a view follow the changes: the core itself can't be observed.
    func icon(_ text: String) -> String? {
        _ = state
        return core.icon(text: text).flatMap { IconSet.has($0) ? $0 : nil }
    }

    func due(_ text: String) -> Due? {
        _ = state
        return core.due(text: text)
    }

    /// A date in the text of a new task, like “Dentist tomorrow 3pm”.
    func findDate(_ text: String) -> FoundDate? {
        let english = Locale.current.language.languageCode?.identifier != "de"
        return core.findDate(text: text, today: Day.text(.now), minute: Int32(Day.minute(.now)), english: english)
    }

    // MARK: Routines

    var routines: [Routine] {
        _ = state
        return core.routines()
    }

    func routine(_ id: String) -> Routine? {
        _ = state
        return core.routine(id: id)
    }

    func save(_ routine: Routine) {
        if routine.time != nil, !routine.days.isEmpty { alerts.askOnce() }
        dispatch(ActionSaveRoutine(routine: routine))
    }

    func delete(_ routine: Routine) {
        if run?.routineId == routine.id { setRun(nil) }
        dispatch(ActionDeleteRoutine(id: routine.id))
        notice = Notice(text: String(localized: "“\(routine.title)” deleted"), undo: true) { [weak self] in
            self?.dispatch(ActionRestoreRoutine(routine: routine))
        }
    }

    // MARK: A running routine

    private func setRun(_ new: RoutineRun?) {
        run = new
        if let new { UserDefaults.standard.set(new.encode(), forKey: Self.runKey) } else { UserDefaults.standard.removeObject(forKey: Self.runKey) }
        planStepEnd()
    }

    /// The screen stays on while a routine runs, and iOS announces the end of the step.
    private func planStepEnd() {
        let active = run.map { !$0.isFinished } ?? false
        UIApplication.shared.isIdleTimerDisabled = active
        guard let run, active, run.endsAt > 0 else { return alerts.updateStep(nil, end: nil) }
        alerts.updateStep(run.step.text, end: Date(ms: run.endsAt))
    }

    func start(_ routine: Routine, short: Bool, aloud: Bool) {
        guard let new = core.startRun(routine: routine, short: short, now: Date.now.ms) else { return }
        alerts.askOnce()
        notice = nil
        setRun(new)
        goTo = .start
        if aloud { sayStep() }
    }

    /// Step done or skipped. After the last one the routine notes when it was completed and how long the steps took.
    func advanceRun(done: Bool, aloud: Bool) {
        guard let run, !run.isFinished else { return }
        let new = run.advance(done: done, now: Date.now.ms)
        setRun(new)
        UIImpactFeedbackGenerator(style: done ? .medium : .light).impactOccurred()
        if new.isFinished { dispatch(ActionLogRun(run: new)) }
        if aloud { new.isFinished ? say(String(localized: "All done")) : sayStep() }
    }

    /// The previous step again; after the end, the last one.
    func backInRun() {
        guard let run else { return }
        if run.isFinished { dispatch(ActionUnlogRun(run: run)) }
        setRun(run.back(now: Date.now.ms))
    }

    func catchUpRun() {
        guard let run, run.isFinished else { return }
        dispatch(ActionUnlogRun(run: run))
        setRun(run.catchUp(now: Date.now.ms))
    }

    func toggleRun() {
        guard let run else { return }
        setRun(run.isPaused ? run.resume(now: Date.now.ms) : run.pause(now: Date.now.ms))
    }

    func addMinuteToRun() { setRun(run?.addMinute(now: Date.now.ms)) }
    func removeMinuteFromRun() { setRun(run?.removeMinute(now: Date.now.ms)) }

    /// Ends the run. Before the last step it can be resumed for a moment.
    func closeRun() {
        voice.stopSpeaking(at: .immediate)
        guard let old = run else { return }
        setRun(nil)
        guard !old.isFinished else { return }
        let name = core.routine(id: old.routineId)?.title ?? String(localized: "Routine")
        notice = Notice(text: String(localized: "“\(name)” ended"), undo: true, action: { [weak self] in
            self?.setRun(old)
            self?.goTo = .start
        }, actionTitle: String(localized: "Resume"))
    }

    func sayStep() {
        guard let step = run?.step else { return }
        say(step.minutes > 0 ? step.text + ", " + String(localized: "\(Int(step.minutes)) minutes") : step.text)
    }

    func say(_ text: String) {
        voice.stopSpeaking(at: .immediate)
        let words = AVSpeechUtterance(string: text)
        words.voice = AVSpeechSynthesisVoice(language: Locale.current.language.languageCode?.identifier == "de" ? "de-DE" : "en-US")
        voice.speak(words)
    }

    func stopSaying() { voice.stopSpeaking(at: .immediate) }

    // MARK: Themes of one's own

    var themes: [CustomTheme] {
        _ = state
        return core.themes()
    }

    func save(_ theme: CustomTheme) { dispatch(ActionSaveTheme(theme: theme)) }

    /// Comes back under a new id: the old one may already count as deleted on the other devices.
    func delete(_ theme: CustomTheme, undone: @escaping (String) -> Void) {
        dispatch(ActionDeleteTheme(id: theme.id))
        notice = Notice(text: String(localized: "“\(theme.name)” deleted"), undo: true) { [weak self] in
            guard let self else { return }
            let id = core.createThemeId(now: Date.now.ms)
            save(CustomTheme(
                id: id, name: theme.name, base: theme.base, variant: theme.variant, mode: theme.mode, font: theme.font,
                accents: theme.accents, backgrounds: theme.backgrounds
            ))
            undone(id)
        }
    }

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
        setRun(nil)
        core.resetAll()
        notice = nil
    }
}

extension Date {
    /// Milliseconds since 1970, as the core counts.
    var ms: Int64 { Int64(timeIntervalSince1970 * 1000) }
    init(ms: Int64) { self.init(timeIntervalSince1970: Double(ms) / 1000) }
}

extension Routine {
    /// The name, also for a routine without one.
    var title: String { name.isEmpty ? String(localized: "Routine") : name }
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
