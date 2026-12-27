import ActivityKit
import Foundation

/// What the Live Activity of the focus timer shows. Compiled into the app, which starts it, and into the widget extension, which draws it.
nonisolated struct FocusActivity: ActivityAttributes {
    struct ContentState: Codable, Hashable, Sendable {
        var isBreak: Bool
        /// Beginning and end of the phase. iOS counts down by itself; nothing has to be sent every second.
        var start, end: Date
        /// Remaining seconds while the timer is paused, nil while it runs.
        var pausedLeft: Int?
        var task: String?
        var icon: GlanceIcon?
        /// Whether the task may also be read on the locked iPhone.
        var taskWhenLocked: Bool
    }
}
