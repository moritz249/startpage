import MonoCore
import SwiftUI

/// Start: one task, large in the middle, and one large button for the next step at the bottom. After half a minute of focus
/// (or a double tap next to the task) everything but the task steps back; a tap brings it back.
struct FocusView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.accessibilityReduceMotion) private var calm
    @ScaledMetric(relativeTo: .largeTitle) private var taskSize = 46.0
    @Binding var tab: Tab
    @State private var adding = false
    @State private var editing: TaskRef?
    /// The calm view.
    @State private var quiet = false
    /// Counts touches, so that the calm view waits until nothing was touched for a while.
    @State private var touches = 0
    /// The task's size when two fingers began to pinch.
    @State private var pinchedFrom: Double?

    var body: some View {
        VStack(spacing: 0) {
            Group { if settings.upNext, let next = upNext { upNextRow(next) } }.modifier(Hidden(when: quiet))
            GeometryReader { area in
                ScrollView {
                    middle
                        .frame(maxWidth: .infinity, minHeight: area.size.height, alignment: settings.alignLeft ? .leading : .center)
                        .contentShape(.rect)
                        .onTapGesture(count: 2) { if state.focus != nil { quiet = true } }
                }
                .scrollBounceBehavior(.basedOnSize)
            }
            bottom.modifier(Hidden(when: quiet))
        }
        .overlay {
            if quiet {
                Button { quiet = false } label: { Color.clear.contentShape(.rect) }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Show everything again")
                    .accessibilityIdentifier("endQuiet")
            }
        }
        .overlay(alignment: .bottom) { if quiet && state.timer.running { QuietProgress() } }
        .animation(calm ? nil : .easeInOut(duration: 0.6), value: quiet)
        .toolbar(quiet ? .hidden : .visible, for: .tabBar)
        .simultaneousGesture(TapGesture().onEnded { touches += 1 })
        .simultaneousGesture(pinch)
        .task(id: QuietWait(isFocusing: isFocusing, touches: touches, isBusy: adding || editing != nil)) { await waitForQuiet() }
        .onChange(of: isFocusing) { _, now in if !now { quiet = false } }
        .onChange(of: state.focus) { quiet = false }
        .padding(.horizontal, 20)
        .padding(.bottom, 12)
        .background { Backdrop() }
        .sheet(isPresented: $adding) { AddTaskSheet() }
        .sheet(item: $editing) { TaskSheet(text: $0.id) }
    }

    // MARK: Calm view and size

    private struct QuietWait: Equatable {
        let isFocusing: Bool
        let touches: Int
        let isBusy: Bool
    }

    private var isFocusing: Bool { state.timer.running && !model.core.isBreak() && state.focus != nil && state.doneText == nil }

    private func waitForQuiet() async {
        #if DEBUG
        if Demo.isTest { return }
        #endif
        guard isFocusing, !adding, editing == nil, !UIAccessibility.isVoiceOverRunning else { return }
        try? await Task.sleep(for: .seconds(30))
        if !Task.isCancelled { quiet = true }
    }

    private var pinch: some Gesture {
        MagnifyGesture()
            .onChanged { value in
                let from = pinchedFrom ?? settings.taskScale
                pinchedFrom = from
                let new = min(max(from * value.magnification, DeviceSettings.taskScales.lowerBound), DeviceSettings.taskScales.upperBound)
                settings.taskScale = (new * 20).rounded() / 20
            }
            .onEnded { _ in pinchedFrom = nil }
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
            VStack(alignment: side, spacing: 20) {
                Button { editing = TaskRef(id: focus) } label: {
                    VStack(alignment: side, spacing: 14) {
                        if t.icons != .off, let icon = model.icon(focus) {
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
                if let note = state.notes[focus] { noteText(note).modifier(Hidden(when: quiet)) }
            }
            .padding(.vertical, 16)
        } else {
            Text("Nothing to do right now.")
                .font(.title3)
                .foregroundStyle(t.muted)
        }
    }

    private var side: HorizontalAlignment { settings.alignLeft ? .leading : .center }

    /// The note can be folded away; it then stays folded for every task.
    @ViewBuilder private func noteText(_ note: String) -> some View {
        if settings.noteFolded {
            Button { settings.noteFolded = false } label: {
                Label("Note", systemImage: "text.alignleft").font(.subheadline).foregroundStyle(t.muted).frame(minHeight: 44).contentShape(.rect)
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Show note")
            .accessibilityIdentifier("showNote")
        } else {
            HStack(alignment: .top, spacing: 4) {
                Text(note)
                    .font(t.textFont ?? .body).foregroundStyle(t.muted).lineLimit(6).padding(.vertical, 10)
                    .multilineTextAlignment(settings.alignLeft ? .leading : .center)
                Button { settings.noteFolded = true } label: {
                    Image(systemName: "xmark").font(.footnote.weight(.semibold)).foregroundStyle(t.muted).frame(width: 44, height: 44).contentShape(.rect)
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Hide note")
                .accessibilityIdentifier("hideNote")
            }
        }
    }

    private func taskText(_ text: String) -> some View {
        let size = taskSize * settings.taskScale
        return Text(t.uppercase ? text.uppercased() : text)
            .font(t.display(size))
            .tracking(size * t.tracking)
            .multilineTextAlignment(settings.alignLeft ? .leading : .center)
            .minimumScaleFactor(0.5)
            .fixedSize(horizontal: false, vertical: true)
    }

    // MARK: Bottom: the timer once it has started, the next step, and the rest quietly below

    @ViewBuilder private var bottom: some View {
        let timerReady = settings.timerOn && state.focus != nil && state.doneText == nil
        let fresh = model.core.isFresh(state: state)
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
        Button { model.completeFocus() } label: { Label("Done", systemImage: t.shapes ? "circle.fill" : "checkmark") }
            .accessibilityIdentifier("done")
    }

    private var addButton: some View {
        Button { adding = true } label: { Label("New task", systemImage: t.shapes ? "triangle.fill" : "plus") }
            .accessibilityIdentifier("newTask")
    }
}

/// Remaining time with pause, skip and reset; the bar fills up as the phase goes on.
private struct TimerBar: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @ScaledMetric(relativeTo: .title2) private var digits = 22.0
    @State private var choosing = false

    var body: some View {
        let height = max(44, 58 * settings.timerScale)
        let running = model.state.timer.running
        let isBreak = model.core.isBreak()
        TimelineView(.periodic(from: .now, by: running ? 0.5 : 60)) { _ in
            let now = Date.now
            HStack(spacing: 4) {
                Button { running ? model.holdTimer() : model.startTimer() } label: {
                    Image(systemName: running ? "pause.fill" : "play.fill").font(.title3).frame(width: 48, height: height)
                }
                .accessibilityLabel(running ? "Pause" : "Resume")
                .accessibilityIdentifier("toggleTimer")
                Button { choosing = true } label: {
                    VStack(alignment: .leading, spacing: 0) {
                        Text(clock(model.remaining(at: now)))
                            .font(.system(size: digits * settings.timerScale, weight: .medium).monospacedDigit())
                            .accessibilityIdentifier("clock")
                        Text(isBreak ? "Break" : "Focus").font(.caption).foregroundStyle(t.fg.opacity(0.75))
                    }
                    .frame(minHeight: 44)
                    .contentShape(.rect)
                }
                .accessibilityHint("Changes the minutes")
                .accessibilityIdentifier("chooseMinutes")
                Spacer(minLength: 0)
                Button { model.skipPhase() } label: {
                    Image(systemName: "forward.end.fill").frame(width: 48, height: height)
                }
                .accessibilityLabel(isBreak ? "Skip break" : "Skip to break")
                Button { model.resetTimer() } label: {
                    Image(systemName: "arrow.counterclockwise").frame(width: 48, height: height)
                }
                .accessibilityLabel("Reset timer")
            }
            .buttonStyle(.plain)
            .foregroundStyle(t.fg)
            .frame(minHeight: height)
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
        .sheet(isPresented: $choosing) { MinutesSheet() }
    }

    private func clock(_ seconds: Int) -> String { String(format: "%d:%02d", seconds / 60, seconds % 60) }
}

/// Minutes of focus and break as two wheels.
struct MinutesSheet: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            HStack(spacing: 0) {
                wheel("Focus", forBreak: false, 1...240)
                wheel("Break", forBreak: true, 1...60)
            }
            .padding(.horizontal, 12)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(t.bg.ignoresSafeArea())
            .foregroundStyle(t.fg)
            .navigationTitle("Focus timer")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button("Done") { dismiss() }.accessibilityIdentifier("minutesDone") } }
        }
        .presentationDetents([.medium])
    }

    private func wheel(_ title: LocalizedStringKey, forBreak: Bool, _ range: ClosedRange<Int>) -> some View {
        VStack(spacing: 0) {
            Text(title).font(.headline)
            Picker(title, selection: Binding { Int(forBreak ? model.state.breakMin : model.state.focusMin) } set: { model.setMinutes($0, forBreak: forBreak) }) {
                ForEach(range, id: \.self) { Text("\($0) min").tag($0) }
            }
            .pickerStyle(.wheel)
        }
    }
}

/// In the calm view only a thin line shows how far the phase is.
private struct QuietProgress: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t

    var body: some View {
        TimelineView(.periodic(from: .now, by: 5)) { _ in
            GeometryReader { area in
                ZStack(alignment: .leading) {
                    Capsule().fill(t.line)
                    Capsule().fill(t.muted).frame(width: area.size.width * model.progress(at: .now))
                }
            }
            .frame(height: 4)
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }
}

/// Fades out but keeps its place, so that nothing moves.
private struct Hidden: ViewModifier {
    let when: Bool

    func body(content: Content) -> some View {
        content.opacity(when ? 0 : 1).allowsHitTesting(!when).accessibilityHidden(when)
    }
}

/// A task as the subject of a sheet; its text is its key, as everywhere in Mono.
struct TaskRef: Identifiable { let id: String }
