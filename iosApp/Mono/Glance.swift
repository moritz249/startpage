import ActivityKit
import MonoCore
import WidgetKit

/// Keeps what is seen outside the app up to date: the widget and the Live Activity of the focus timer (Lock Screen, Dynamic Island).
final class Glance {
    /// Everything the settings decide about it.
    struct Options: Equatable {
        var simple = false
        /// The simple list has its own section for Someday.
        var simpleLater = false
        var liveTimer = true
        var taskWhenLocked = false
        var icons = IconMode.line
        var light, dark: GlanceData.Palette
        var strength = 1.0
    }

    private var options: Options?
    private var saved: GlanceData?
    /// Updates run one after the other, so that an old one can't overtake a new one.
    private var running: Task<Void, Never>?

    /// `mayStart`: only a change of the timer starts a Live Activity. Whoever swiped it away doesn't get it back by opening Mono.
    func update(_ core: CoreBridge, mayStart: Bool) {
        guard let options else { return }   // the settings arrive with the first view
        let state = core.state   // the newest one, because the times below come from the core as well
        let isBreak = core.isBreak()
        let left = Double(core.remainingMs(now: Date.now.ms)) / 1000, length = Double(core.phaseMs()) / 1000
        let end = state.timer.running ? Date(ms: state.timer.endsAt) : Date.now.addingTimeInterval(left)
        let start = end.addingTimeInterval(-length)

        func icon(_ task: String) -> GlanceIcon? { core.icon(text: task).flatMap { IconSet.glance($0, options.icons) } }
        // In the simple mode what its list shows; Someday only counts there if it isn't a section of its own
        let list = state.now + state.backlog + (options.simple && !options.simpleLater ? state.later : [])
        let tasks = options.simple ? list : state.now
        let next = options.simple ? tasks.dropFirst() : (state.now.dropFirst() + state.backlog)
        var phase: GlanceData.Phase?
        if state.timer.running {
            phase = .init(isBreak: isBreak, start: start, end: end)
        } else if !core.isFresh(state: state) {
            // Fixed times: with moving ones the widget would be drawn again after every change of a task
            phase = .init(isBreak: isBreak, start: .distantPast, end: .distantPast, pausedLeft: Int(left.rounded(.up)))
        }
        save(GlanceData(
            task: tasks.first, icon: tasks.first.flatMap(icon), next: Array(next.prefix(3)), open: list.count, simple: options.simple,
            phase: phase, light: options.light, dark: options.dark, strength: options.strength
        ))

        var content: FocusActivity.ContentState?
        if options.liveTimer, state.timer.running || !core.isFresh(state: state) {
            content = .init(
                isBreak: isBreak, start: start, end: end, pausedLeft: state.timer.running ? nil : Int(left.rounded(.up)),
                task: state.focus.map { String($0.prefix(200)) }, icon: state.focus.flatMap(icon),   // iOS allows 4 KB in all
                taskWhenLocked: options.taskWhenLocked
            )
        }
        let before = running
        running = Task {
            await before?.value
            await Self.show(content, mayStart: mayStart && state.timer.running)
        }
    }

    func set(_ new: Options, _ core: CoreBridge) {
        guard new != options else { return }
        let switchedOn = options.map { !$0.liveTimer && new.liveTimer } ?? false
        options = new
        update(core, mayStart: switchedOn)
    }

    /// Waits until iOS has got everything. Started by a button outside the app, Mono is stopped again right afterwards.
    func finish() async { await running?.value }

    private func save(_ new: GlanceData) {
        guard new != saved else { return }
        saved = new
        if new.save() { WidgetCenter.shared.reloadAllTimelines() }
    }

    /// Nil ends it. Away from the main thread, as ActivityKit's own calls.
    @concurrent private nonisolated static func show(_ state: FocusActivity.ContentState?, mayStart: Bool) async {
        let shown = Activity<FocusActivity>.activities
        guard let state else {
            for activity in shown { await activity.end(nil, dismissalPolicy: .immediate) }
            return
        }
        // Mono can't act at the end of the phase while it is closed. From then on iOS marks the activity as out of date, which shows “over”.
        let content = ActivityContent(state: state, staleDate: state.pausedLeft == nil ? state.end : nil)
        var isThere = false
        for activity in shown {
            if !isThere, activity.activityState == .active || activity.activityState == .stale {
                isThere = true
                if activity.content.state != state { await activity.update(content) }
            } else {
                await activity.end(nil, dismissalPolicy: .immediate)
            }
        }
        guard !isThere, mayStart, ActivityAuthorizationInfo().areActivitiesEnabled else { return }
        // Refused e.g. in the background, when the timer was started on another device: then there is none
        _ = try? Activity.request(attributes: FocusActivity(), content: content, pushType: nil)
    }
}

extension Glance.Options {
    init(_ model: AppModel, _ settings: DeviceSettings) {
        let theme = model.theme(settings.theme, settings)
        // A theme that is always light or always dark looks the same in the widget
        let light = theme.mode == .dark ? theme.dark : theme.light, dark = theme.mode == .light ? theme.light : theme.dark
        self.init(
            simple: settings.simple, simpleLater: settings.simpleLater, liveTimer: settings.liveTimer, taskWhenLocked: settings.taskWhenLocked,
            icons: theme.light.icons, light: light.palette, dark: dark.palette, strength: settings.wallpaperStrength
        )
    }
}
