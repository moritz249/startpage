import ActivityKit
import SwiftUI
import WidgetKit

/// The focus timer while Mono isn't in front: on the Lock Screen and in the Dynamic Island. Black and white like the island itself.
struct FocusTimerActivity: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: FocusActivity.self) { context in
            HStack(spacing: 16) {
                PhaseText(state: context.state, isOver: context.isStale, showsTask: context.state.taskWhenLocked)
                Spacer(minLength: 0)
                TimeLeft(state: context.state, isOver: context.isStale)
                    .font(.system(size: 36, weight: .semibold))
                    .frame(maxWidth: 130, alignment: .trailing)
                if !context.isStale { HoldButton(isPaused: context.state.pausedLeft != nil) }
            }
            .padding(16)
            .widgetURL(.start)
        } dynamicIsland: { context in
            // The island can only be opened while the iPhone is unlocked, so the task is always there
            DynamicIsland {
                DynamicIslandExpandedRegion(.leading) {
                    PhaseSymbol(state: context.state, isOver: context.isStale, side: 26).font(.title2).padding(.leading, 4)
                }
                DynamicIslandExpandedRegion(.trailing) {
                    TimeLeft(state: context.state, isOver: context.isStale)
                        .font(.title2.weight(.semibold))
                        .frame(maxWidth: 100, alignment: .trailing)
                        .padding(.trailing, 4)
                }
                DynamicIslandExpandedRegion(.bottom) {
                    HStack(spacing: 12) {
                        PhaseText(state: context.state, isOver: context.isStale, showsTask: true)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        if !context.isStale { HoldButton(isPaused: context.state.pausedLeft != nil) }
                    }
                    .padding(.horizontal, 4)
                }
            } compactLeading: {
                PhaseSymbol(state: context.state, isOver: context.isStale)
            } compactTrailing: {
                // A running time takes all the room it gets, so its width is fixed
                TimeLeft(state: context.state, isOver: context.isStale)
                    .frame(maxWidth: context.state.end.timeIntervalSince(context.state.start) >= 3600 ? 60 : 44, alignment: .trailing)
            } minimal: {
                PhaseSymbol(state: context.state, isOver: context.isStale)
            }
            .widgetURL(.start)
        }
    }
}

private struct PhaseSymbol: View {
    let state: FocusActivity.ContentState
    let isOver: Bool
    var side = 18.0

    var body: some View {
        Group {
            // While focusing the task's own icon, so that a glance says what it is about
            if !isOver, state.pausedLeft == nil, !state.isBreak, let icon = state.icon {
                TaskIcon(icon: icon, side: side).accessibilityElement()
            } else {
                Image(systemName: isOver ? "checkmark" : state.pausedLeft != nil ? "pause.fill" : state.isBreak ? "cup.and.saucer.fill" : "circle.fill")
            }
        }
        .accessibilityLabel(phaseName(state, isOver: isOver))
    }
}

private struct TimeLeft: View {
    let state: FocusActivity.ContentState
    let isOver: Bool

    var body: some View {
        Group {
            if let left = state.pausedLeft {
                StandingTime(seconds: left)
            } else if isOver {
                Text(verbatim: "0:00").monospacedDigit()
            } else {
                Countdown(start: state.start, end: state.end)
            }
        }
        .multilineTextAlignment(.trailing)
        .lineLimit(1)
        .minimumScaleFactor(0.6)
    }
}

/// The phase, and the task below it if it may be shown.
private struct PhaseText: View {
    let state: FocusActivity.ContentState
    let isOver: Bool
    let showsTask: Bool

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            if showsTask, let task = state.task {
                Text(phaseName(state, isOver: isOver)).font(.subheadline).foregroundStyle(.secondary)
                HStack(alignment: .center, spacing: 8) {
                    if let icon = state.icon { TaskIcon(icon: icon) }
                    Text(task).font(.headline).lineLimit(2)
                }
            } else {
                Text(phaseName(state, isOver: isOver)).font(.headline)
            }
        }
    }
}

private func phaseName(_ state: FocusActivity.ContentState, isOver: Bool) -> LocalizedStringKey {
    if isOver { return state.isBreak ? "The break is over" : "Focus time is over" }
    if state.pausedLeft != nil { return "Paused" }
    return state.isBreak ? "Break" : "Focus"
}
