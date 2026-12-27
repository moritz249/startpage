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
    var notice: Notice? {
        didSet {
            guard let notice, notice.undo else { return }
            undoable = notice
            undoableOn = board
        }
    }
    /// The last change that can still be taken back, also when its notice is gone. Only until the tasks change again: taking it back
    /// then would also lose what was added since.
    private(set) var undoable: Notice?
    @ObservationIgnored private var undoableOn: Board?
    /// The full sheet for a new task is open.
    @ObservationIgnored var isAddingTask = false
    /// Which tasks the lists show; only until Mono is closed, so that nothing seems lost.
    var filter = Filter.all
    /// The routine running on this iPhone. It is kept, so that it goes on after iOS closed the app.
    private(set) var run: RoutineRun?
    /// The welcome ended with “Let’s go”: the list opens the field for the first task.
    var wantsFirstTask = false
    /// Where a tapped notification leads; the tabs follow it.
    var goTo: Tab?

    @ObservationIgnored let core: CoreBridge
    @ObservationIgnored private let alerts = PhaseAlerts()
    @ObservationIgnored private let glance = Glance()
    @ObservationIgnored private var pauseTask: Task<Void, Never>?
    @ObservationIgnored private var pollTask: Task<Void, Never>?
    @ObservationIgnored private let voice = AVSpeechSynthesizer()
    @ObservationIgnored private var stayAwake = true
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

    /// Nothing was ever saved on this iPhone. Ask before the model is created, because the core writes the file.
    static var isFirstStart: Bool { !FileManager.default.fileExists(atPath: storePath()) }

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
        if undoable != nil, board != undoableOn { undoable = nil }
        if old.timer != new.timer || old.focus != new.focus { alerts.update(state: new, isBreak: core.isBreak()) }
        if old.timer != new.timer { keepAwake() }
        glance.update(core, mayStart: old.timer != new.timer)
        #if FOCUS_LOCK
        if old.timer != new.timer { updateLock() }
        #endif
        planReminders()
    }

    /// Everything undo puts back. Notes, colours and times only of open tasks: those of a completed one are cleared away when its
    /// pause ends, and that is no new change.
    private struct Board: Equatable {
        let columns: [[String]]
        let history: [Done]
        let notes: [String: String]
        let colors: [String: TaskColor]
        let spent: [String: KotlinLong]
        let details: [String]
    }

    private var board: Board {
        let open = Set(state.open)
        return Board(
            columns: Column.all.map { state.column(c: $0) }, history: state.history, notes: state.notes.filter { open.contains($0.key) },
            colors: state.colors.filter { open.contains($0.key) }, spent: state.spent.filter { open.contains($0.key) },
            details: state.open.map { text in
                let due = core.due(text: text)
                return [core.icon(text: text), due?.day, due?.time].map { $0 ?? "" }.joined(separator: " ")
            }
        )
    }

    /// Which notifications are wanted, and with or without sound. `routines` false: the Routines tab is off, so none of them reminds.
    func setNotes(off: [String], sound: Bool, routines: Bool) {
        alerts.off = Set(off).union(routines ? [] : ["rout"])
        alerts.sound = sound
        alerts.update(state: state, isBreak: core.isBreak())
        planStepEnd()
        planReminders()
    }

    /// What the widget and the Live Activity show, and in which colours.
    func setGlance(_ options: Glance.Options) { glance.set(options, core) }

    func setStayAwake(_ on: Bool) {
        stayAwake = on
        keepAwake()
    }

    /// The screen stays on while the timer or a routine runs.
    private func keepAwake() {
        UIApplication.shared.isIdleTimerDisabled = stayAwake && (state.timer.running || run.map { !$0.isFinished } ?? false)
    }

    /// Tells iOS which reminders to deliver.
    func planReminders() {
        #if DEBUG
        if Demo.isTest { return }
        #endif
        let tasks = state.open.compactMap { text -> ReminderPlan.TaskDue? in
            guard let due = core.due(text: text), let time = due.time else { return nil }
            return .init(text: text, day: due.day, time: time)
        }
        let schedules = core.routines().compactMap { r -> ReminderPlan.Schedule? in
            guard let time = r.time, !r.steps.isEmpty, !r.days.isEmpty else { return nil }
            return .init(id: r.id, name: r.title, days: r.days.map(\.intValue), time: time, last: r.last > 0 ? Date(ms: r.last) : nil)
        }
        alerts.update(ReminderPlan(tasks: alerts.off.contains("due") ? [] : tasks, routines: alerts.off.contains("rout") ? [] : schedules, now: .now))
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
        glance.update(core, mayStart: false)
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

    func wentToBackground() {
        pollTask?.cancel()
        endPause()
        syncBeforeSleep()
    }

    /// Asks iOS for a few more seconds, so that a change made just before leaving still reaches the server.
    private func syncBeforeSleep() {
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
    func add(_ text: String, asFocus: Bool = false, note: String = "", icon: String? = nil, due: Due? = nil, color: TaskColor? = nil) -> String? {
        let result = dispatch(ActionAdd(text: text, column: asFocus ? .now : .next))
        guard result.ok else { return refusal(result, text) }
        let key = core.cleanText(text: text)
        let note = note.trimmingCharacters(in: .whitespacesAndNewlines)
        if !note.isEmpty { setNote(key, note) }
        if let icon { setIcon(key, icon) }
        if let due { setDue(key, due) }
        if let color { setColor(key, color) }
        if !isShown(key) { filter = .all }   // a new task is always there to be seen
        return nil
    }

    /// `simple`: only one list is shown, so its sections have no names.
    private func refusal(_ r: Outcome, _ text: String, simple: Bool = UserDefaults.standard.bool(forKey: "simple")) -> String? {
        guard let column = r.duplicate else { return nil }
        return simple ? String(localized: "“\(text)” is already in the list.") : String(localized: "“\(text)” is already in \(column.title).")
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

    // MARK: The simple list

    /// Now, Next and (unless it has its own section) Someday, drawn as one list. Nothing is moved by switching to it.
    func simpleColumns(_ settings: DeviceSettings) -> [Column] { settings.simpleLater ? [.now, .next] : Column.all }

    /// To the end of the list, or to its top. The list starts with Now, so there a task goes in front; a fourth one moves on to Next.
    func addSimple(_ text: String, onTop: Bool, note: String = "", icon: String?, due: Due?, color: TaskColor?) -> String? {
        if let refused = add(text, note: note, icon: icon, due: due, color: color) { return refused }
        if onTop { move(core.cleanText(text: text), to: state.now.isEmpty ? .next : .now, index: 0) }
        return nil
    }

    /// Without the pause that Start shows after a completed task.
    func completeSimple(_ text: String) {
        complete(text)
        dispatch(ActionClearDone.shared)
    }

    func arrange(_ columns: [Column], _ order: [String]) { dispatch(ActionArrange(columns: columns, order: order)) }

    /// One place up (-1) or down (1) within what the list shows as one.
    func shift(_ text: String, by step: Int, in columns: [Column]) {
        var order = columns.flatMap { state.column(c: $0) }
        guard let at = order.firstIndex(of: text), order.indices.contains(at + step) else { return }
        order.swapAt(at, at + step)
        arrange(columns, order)
    }

    // MARK: Sorting and filtering by due date

    enum Order { case due, name }
    enum Filter: CaseIterable { case all, today, week }

    /// Sorts once, each section for itself, or all of them as one list. Afterwards everything can still be dragged.
    func sort(_ columns: [Column], by order: Order, asOne: Bool) {
        let old = columns.flatMap { state.column(c: $0) }
        let new = asOne ? sorted(old, by: order) : columns.flatMap { sorted(state.column(c: $0), by: order) }
        guard new != old else { return }
        arrange(columns, new)
        notice = Notice(text: order == .due ? String(localized: "Sorted by date") : String(localized: "Sorted by name"), undo: true) { [weak self] in
            self?.arrange(columns, old)
        }
    }

    /// Tasks without a date keep their order behind the others.
    private func sorted(_ tasks: [String], by order: Order) -> [String] {
        func key(_ text: String) -> String { core.due(text: text).map { $0.day + ($0.time ?? "99") } ?? "~" }
        return tasks.enumerated().sorted { a, b in
            let result = order == .name ? a.element.localizedStandardCompare(b.element) : key(a.element).compare(key(b.element), options: .literal)
            return result == .orderedSame ? a.offset < b.offset : result == .orderedAscending
        }
        .map(\.element)
    }

    /// Whether the filter lets this task through; what is overdue counts as today.
    func isShown(_ text: String) -> Bool {
        guard filter != .all else { return true }
        guard let due = due(text) else { return false }
        if filter == .today { return due.day <= Day.text(.now) }
        let week = Calendar.current.dateInterval(of: .weekOfYear, for: .now)
        return due.day <= Day.text(week.map { $0.end.addingTimeInterval(-3600) } ?? .now)
    }

    /// Someday was switched off: its tasks go to Next.
    func emptySomeday() {
        let count = state.later.count
        guard count > 0 else { return }
        dispatch(ActionEmptySomeday.shared)
        notice = Notice(text: String(localized: "\(count) tasks are now in Next"), undo: true)
    }

    func clearDoneList() {
        dispatch(ActionClearHistory.shared)
        notice = Notice(text: String(localized: "Done list cleared"), undo: true)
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
        let simple = UserDefaults.standard.bool(forKey: "simple")
        notice = Notice(text: simple ? String(localized: "“\(text)” is back in the list") : String(localized: "“\(text)” is back in Next"), undo: true)
    }

    func undo() {
        guard let last = notice?.undo == true ? notice : undoable else { return }
        notice = nil
        undoable = nil
        if let action = last.action { return action() }
        pauseTask?.cancel()
        _ = core.undo()
        changed(core.state)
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
    /// A note with nothing but the beginning of a list is none.
    func setNote(_ text: String, _ note: String) {
        let isEmpty = NoteFormat.lines(note).allSatisfy { $0.text.allSatisfy(\.isWhitespace) }
        dispatch(ActionSetNote(text: text, note: isEmpty ? "" : note))
    }

    func share(_ look: SharedLook) { dispatch(ActionSetLook(look: look)) }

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

    /// A copy right below, without its schedule, so that it doesn't remind twice.
    func duplicate(_ routine: Routine) {
        var draft = RoutineDraft(routine)
        draft.id = core.createRoutineId(now: Date.now.ms)
        draft.name = String(localized: "\(routine.title) (copy)")
        draft.days = []
        draft.time = nil
        dispatch(ActionSaveRoutine(routine: draft.routine))
    }

    func delete(_ routine: Routine) {
        if run?.routineId == routine.id { setRun(nil) }
        dispatch(ActionDeleteRoutine(id: routine.id))
        notice = Notice(text: String(localized: "“\(routine.title)” deleted"), undo: true) { [weak self] in
            self?.dispatch(ActionRestoreRoutine(routine: routine))
        }
    }

    /// Opening it starts the routine right away, e.g. from the calendar or a shortcut. The address belongs to this app, not to the web app.
    func copyStartLink(_ routine: Routine) {
        UIPasteboard.general.string = "mono-focus:routine=" + routine.id
        notice = Notice(text: String(localized: "Start link copied. Opening it starts the routine, e.g. from your calendar or a shortcut."))
    }

    func open(_ url: URL, _ settings: DeviceSettings) {
        if url.absoluteString == "mono-focus:start" {   // the widget and the Live Activity
            goTo = .start
            return
        }
        guard let id = url.absoluteString.wholeMatch(of: /mono-focus:routine=([a-z0-9]+)/)?.output.1, run == nil,
              let routine = routine(String(id)), !routine.steps.isEmpty else { return }
        settings.routinesOn = true
        start(routine, short: false, aloud: settings.readSteps)
    }

    // MARK: A running routine

    private func setRun(_ new: RoutineRun?) {
        run = new
        if let new { UserDefaults.standard.set(new.encode(), forKey: Self.runKey) } else { UserDefaults.standard.removeObject(forKey: Self.runKey) }
        planStepEnd()
    }

    /// iOS announces the end of the step, unless the timer in routines is switched off.
    func planStepEnd() {
        let active = run.map { !$0.isFinished } ?? false
        keepAwake()
        guard let run, active, run.endsAt > 0, UserDefaults.standard.bool(forKey: "runTimer") else { return alerts.updateStep(nil, end: nil) }
        alerts.updateStep(run.step.text, end: Date(ms: run.endsAt))
    }

    func start(_ routine: Routine, short: Bool, aloud: Bool) {
        guard let new = core.startRun(routine: routine, short: short, now: Date.now.ms) else { return }
        alerts.askOnce()
        notice = nil
        undoable = nil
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
        say(step.minutes > 0 && UserDefaults.standard.bool(forKey: "runTimer") ? step.text + ", " + String(localized: "\(Int(step.minutes)) minutes") : step.text)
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
                accents: theme.accents, backgrounds: theme.backgrounds, wallpaper: theme.wallpaper, icons: theme.icons
            ))
            undone(id)
        }
    }

    // MARK: Timer

    func startTimer() {
        alerts.askOnce()
        dispatch(ActionStartTimer.shared)
    }

    /// “Start focus” from outside the app: with the task in focus, otherwise with the next one.
    func startFocus(_ settings: DeviceSettings) {
        goTo = .start
        guard run == nil else { return }
        guard !settings.simple else {
            notice = Notice(text: String(localized: "The timer belongs to “With focus”. You can switch in the settings."))
            return
        }
        endPause()
        if state.focus == nil { pullNext() }
        guard state.focus != nil else { return }
        settings.timerOn = true
        if core.isBreak() { skipPhase() }
        if !state.timer.running { startTimer() }
    }

    /// The button in the Live Activity and in the widget. Mono may have been started only for this, without a view that passes on the settings.
    func holdTimerFromOutside(_ pause: Bool, _ settings: DeviceSettings) async {
        setNotes(off: settings.notesOff, sound: settings.sound, routines: settings.routinesOn)
        setGlance(.init(self, settings))
        core.tick()   // the phase may have ended in the meantime
        changed(core.state)
        if pause, state.timer.running {
            holdTimer()
        } else if !pause, !state.timer.running, !core.isFresh(state: state) {
            dispatch(ActionStartTimer.shared)
        }
        syncBeforeSleep()
        await alerts.finish()
        await glance.finish()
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

    // MARK: Continue on another device

    /// A link with the open tasks. They are in the part after #, which browsers don't send to the server.
    func taskLink() -> String {
        core.taskLink { raw in (try? (raw as NSData).compressed(using: .zlib)) as Data? }
    }

    func tasks(in link: String) -> TakenTasks? {
        core.tasksIn(link: link) { packed in (try? (packed as NSData).decompressed(using: .zlib)) as Data? }
    }

    func take(_ tasks: TakenTasks) {
        dispatch(ActionTake(tasks: tasks))
        notice = Notice(text: String(localized: "\(Int(tasks.count)) tasks taken over"), undo: true)
    }

    // MARK: Everything

    /// Empties this iPhone; for a moment it can be undone. `undoSettings` puts back the old settings then.
    func resetAll(undoSettings: @escaping () -> Void) {
        let oldRun = run
        setRun(nil)
        core.resetAll()
        changed(core.state)
        notice = Notice(text: String(localized: "Everything reset"), undo: true) { [weak self] in
            guard let self else { return }
            core.undoReset()
            changed(core.state)
            setRun(oldRun)
            undoSettings()
        }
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
