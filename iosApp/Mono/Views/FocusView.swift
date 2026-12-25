import MonoCore
import SwiftUI

/// Start: one task, large in the middle, and one large button for the next step at the bottom.
struct FocusView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @ScaledMetric(relativeTo: .largeTitle) private var taskSize = 46.0
    @Binding var tab: Tab
    @State private var adding = false
    @State private var editing: TaskRef?

    var body: some View {
        VStack(spacing: 0) {
            if let next = upNext { upNextRow(next) }
            GeometryReader { area in
                ScrollView {
                    middle
                        .frame(maxWidth: .infinity, minHeight: area.size.height)
                }
                .scrollBounceBehavior(.basedOnSize)
            }
            bottom
        }
        .padding(.horizontal, 20)
        .padding(.bottom, 12)
        .background(t.bg.ignoresSafeArea())
        .sheet(isPresented: $adding) { AddTaskSheet() }
        .sheet(item: $editing) { TaskSheet(text: $0.id) }
    }

    private var upNext: String? {
        guard state.focus != nil, state.doneText == nil else { return nil }
        return state.now.dropFirst().first ?? state.backlog.first
    }

    private var state: MonoState { model.state }

    private func upNextRow(_ next: String) -> some View {
        Button { tab = .board } label: {
            HStack(spacing: 10) {
                Text("Up next").foregroundStyle(t.muted)
                Text(next).lineLimit(1)
                Spacer(minLength: 0)
                Image(systemName: "chevron.right").font(.footnote.weight(.semibold)).foregroundStyle(t.muted)
            }
            .font(.subheadline)
            .foregroundStyle(t.fg)
            .padding(.horizontal, 16)
            .frame(minHeight: 48)
            .background(t.panel, in: .rect(cornerRadius: 14))
            .overlay(RoundedRectangle(cornerRadius: 14).strokeBorder(t.line))
        }
        .buttonStyle(.plain)
        .padding(.top, 12)
        .accessibilityHint("Opens the board")
    }

    @ViewBuilder private var middle: some View {
        if let done = state.doneText {
            VStack(spacing: 16) {
                Image(systemName: "checkmark.circle.fill").font(.system(size: 44)).foregroundStyle(t.muted)
                taskText(done).strikethrough().foregroundStyle(t.muted)
            }
            .accessibilityElement(children: .combine)
            .accessibilityLabel("Done: \(done)")
        } else if let focus = state.focus {
            VStack(spacing: 20) {
                Button { editing = TaskRef(id: focus) } label: {
                    VStack(spacing: 14) {
                        if let icon = model.icon(focus) {
                            IconView(icon, size: 40, relativeTo: .largeTitle).foregroundStyle(state.colors[focus]?.color ?? t.fg)
                        } else if let color = state.colors[focus] {
                            Capsule().fill(color.color).frame(width: 44, height: 6).accessibilityHidden(true)
                        }
                        taskText(focus).foregroundStyle(t.fg)
                        if let due = model.due(focus) { DueLabel(due: due).font(.subheadline) }
                    }
                }
                .buttonStyle(.plain)
                .accessibilityIdentifier("focusTask")
                .accessibilityHint("Edits the task")
                if let note = state.notes[focus] {
                    Text(note).font(.body).foregroundStyle(t.muted).multilineTextAlignment(.center).lineLimit(6)
                }
            }
            .padding(.vertical, 16)
        } else {
            Text("Nothing to do right now.")
                .font(.title3)
                .foregroundStyle(t.muted)
        }
    }

    private func taskText(_ text: String) -> some View {
        let size = taskSize * settings.taskScale
        return Text(t.uppercase ? text.uppercased() : text)
            .font(t.display(size))
            .tracking(size * t.tracking)
            .multilineTextAlignment(.center)
            .minimumScaleFactor(0.5)
            .fixedSize(horizontal: false, vertical: true)
    }

    // MARK: Bottom: the timer once it has started, the next step, and the rest quietly below

    @ViewBuilder private var bottom: some View {
        let timerReady = settings.timerOn && state.focus != nil && state.doneText == nil
        let fresh = model.core.isFresh()
        VStack(spacing: 10) {
            if timerReady && !fresh { TimerBar() }
            if state.doneText != nil {
                Button("Continue") { model.endPause() }.buttonStyle(PrimaryButton())
            } else if state.focus == nil {
                if state.backlog.isEmpty && state.later.isEmpty {
                    addButton.buttonStyle(PrimaryButton())
                } else {
                    Button("Next task") { model.pullNext() }.buttonStyle(PrimaryButton())
                    addButton.buttonStyle(QuietButton())
                }
            } else if timerReady && fresh {
                Button { model.startTimer() } label: {
                    Label(
                        model.core.isBreak() ? "Start break · \(Int(state.breakMin)) min" : "Start focus · \(Int(state.focusMin)) min",
                        systemImage: "play.fill"
                    )
                }
                .buttonStyle(PrimaryButton())
                .accessibilityIdentifier("startTimer")
                HStack(spacing: 10) {
                    doneButton.buttonStyle(QuietButton())
                    addButton.buttonStyle(QuietButton())
                }
            } else {
                doneButton.buttonStyle(PrimaryButton())
                addButton.buttonStyle(QuietButton())
            }
        }
    }

    private var doneButton: some View {
        Button { model.completeFocus() } label: { Label("Done", systemImage: "checkmark") }
            .accessibilityIdentifier("done")
    }

    private var addButton: some View {
        Button { adding = true } label: { Label("New task", systemImage: "plus") }
            .accessibilityIdentifier("newTask")
    }
}

/// Remaining time with pause, skip and reset; the bar fills up as the phase goes on.
private struct TimerBar: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t

    var body: some View {
        let running = model.state.timer.running
        let isBreak = model.core.isBreak()
        TimelineView(.periodic(from: .now, by: running ? 0.5 : 60)) { _ in
            let now = Date.now
            HStack(spacing: 4) {
                Button { running ? model.holdTimer() : model.startTimer() } label: {
                    Image(systemName: running ? "pause.fill" : "play.fill").font(.title3).frame(width: 48, height: 58)
                }
                .accessibilityLabel(running ? "Pause" : "Resume")
                .accessibilityIdentifier("toggleTimer")
                VStack(alignment: .leading, spacing: 0) {
                    Text(clock(model.remaining(at: now)))
                        .font(.title2.weight(.medium).monospacedDigit())
                        .accessibilityIdentifier("clock")
                    Text(isBreak ? "Break" : "Focus").font(.caption).foregroundStyle(t.fg.opacity(0.75))
                }
                .accessibilityElement(children: .combine)
                Spacer(minLength: 0)
                Button { model.skipPhase() } label: {
                    Image(systemName: "forward.end.fill").frame(width: 48, height: 58)
                }
                .accessibilityLabel(isBreak ? "Skip break" : "Skip to break")
                Button { model.resetTimer() } label: {
                    Image(systemName: "arrow.counterclockwise").frame(width: 48, height: 58)
                }
                .accessibilityLabel("Reset timer")
            }
            .buttonStyle(.plain)
            .foregroundStyle(t.fg)
            .padding(.horizontal, 6)
            .background {
                GeometryReader { area in
                    ZStack(alignment: .leading) {
                        t.button
                        t.fg.opacity(0.16).frame(width: area.size.width * model.progress(at: now))
                    }
                }
                .clipShape(.rect(cornerRadius: min(t.buttonRadius + 6, 29)))
            }
        }
    }

    private func clock(_ seconds: Int) -> String { String(format: "%d:%02d", seconds / 60, seconds % 60) }
}

/// A task as the subject of a sheet; its text is its key, as everywhere in Mono.
struct TaskRef: Identifiable { let id: String }
