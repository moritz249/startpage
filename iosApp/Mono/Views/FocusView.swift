import MonoCore
import SwiftUI

/// Start: one task, large in the middle, below it the time if the timer is on, and at the bottom “Done” with + next to it. After half a minute of focus
/// (or a double tap next to the task) everything but the task steps back; a tap brings it back.
struct FocusView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.accessibilityReduceMotion) private var calm
    @Environment(\.dynamicTypeSize) private var textSize
    @ScaledMetric(relativeTo: .largeTitle) private var taskSize = 46.0
    @Binding var tab: Tab
    @State private var adding = false
    @State private var editing: TaskRef?
    /// The minutes are open. Kept here, because the timer that opens them can be switched off in there.
    @State private var choosing = false
    /// The calm view.
    @State private var quiet = false
    /// Counts touches, so that the calm view waits until nothing was touched for a while.
    @State private var touches = 0
    /// The task's size when two fingers began to pinch.
    @State private var pinchedFrom: Double?

    var body: some View {
        VStack(spacing: 0) {
            top.modifier(Hidden(when: quiet))
            GeometryReader { area in
                ScrollView {
                    middle
                        .frame(maxWidth: .infinity, minHeight: area.size.height, alignment: settings.alignLeft ? .leading : .center)
                        .background { Color.clear.contentShape(.rect).onTapGesture(count: 2, perform: fullScreen) }
                }
                .scrollBounceBehavior(.basedOnSize)
            }
            .modifier(TabSwipe(from: .start))
            // With very large text the task scrolls; the time then stands below, where it is always whole
            if textSize.isAccessibilitySize && timerReady { TimerCapsule { choosing = true }.padding(.vertical, 8).modifier(Hidden(when: quiet)) }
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
        .animation(calm ? nil : .easeInOut(duration: 0.6), value: quiet)
        .animation(calm ? nil : .snappy, value: tour)
        .toolbar(quiet ? .hidden : .visible, for: .tabBar)
        .simultaneousGesture(TapGesture().onEnded { touches += 1 })
        .simultaneousGesture(pinch)
        .task(id: QuietWait(isFocusing: isFocusing, touches: touches, isBusy: adding || choosing || editing != nil)) { await waitForQuiet() }
        .onChange(of: isFocusing) { _, now in if !now { quiet = false } }
        .onChange(of: state.focus) { quiet = false }
        .onChange(of: tab) { _, new in if new == .board, tour == .board { settings.tour = TourStep.count } }
        .padding(.horizontal, 20)
        .padding(.bottom, 12)
        .background { Backdrop() }
        .onChange(of: model.wantsFirstTask, initial: true) { _, wanted in
            guard wanted else { return }
            model.wantsFirstTask = false
            adding = true
        }
        .sheet(isPresented: $adding) { AddTaskSheet() }
        .sheet(isPresented: $choosing) { MinutesSheet() }
        .sheet(item: $editing) { TaskSheet(text: $0.id) }
    }

    // MARK: Calm view and size

    /// Two taps on the task, the note or the free space around them. Not on the time: its button would wait for a second tap and
    /// react late.
    private func fullScreen() { if state.focus != nil { quiet = true } }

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
        guard isFocusing, !adding, !choosing, editing == nil, !UIAccessibility.isVoiceOverRunning else { return }
        try? await Task.sleep(for: .seconds(30))
        if !Task.isCancelled { quiet = true }
    }

    private var pinch: some Gesture {
        MagnifyGesture()
            .onChanged { value in
                TabSwipe.pinched()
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

    private var top: some View {
        HStack(spacing: 8) {
            if settings.upNext, let next = upNext { upNextRow(next) } else { Spacer(minLength: 0) }
            Menu {
                if !settings.startDone, state.focus != nil, state.doneText == nil {
                    Button("Done", systemImage: "checkmark") { model.completeFocus() }.accessibilityIdentifier("menuDone")
                    Divider()
                }
                if settings.timerOn {
                    Button("Duration: \(Int(model.state.focusMin)) min", systemImage: "timer") { choosing = true }
                    TimerActions()
                }
                FocusOptions()
                UndoButton()
            } label: {
                Image(systemName: "ellipsis")
                    .foregroundStyle(t.fg)
                    .frame(width: 48, height: 48)
                    .background(t.panel, in: .circle)
                    .overlay(Circle().strokeBorder(t.line))
                    .contentShape(.circle)
            }
            .accessibilityLabel("Options")
            .accessibilityIdentifier("startMenu")
            // Otherwise ⋯ reports the width of the whole row to VoiceOver once “Up next” was gone for a moment
            .accessibilityElement(children: .contain)
        }
        .padding(.top, 12)
    }

    private func upNextRow(_ next: String) -> some View {
        Button { tab = .board } label: {
            HStack(spacing: 10) {
                Text("Up next").foregroundStyle(t.muted).lineLimit(1).fixedSize()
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
        .accessibilityHint("Opens the board")
        .contextMenu {
            Button("Don’t show here", systemImage: "eye.slash") {
                settings.upNext = false
                model.notice = .init(text: String(localized: "You can turn it on again with ⋯."), undo: true) { settings.upNext = true }
            }
        }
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
                Button { if !TabSwipe.isMoving { editing = TaskRef(id: focus) } } label: {
                    VStack(alignment: side, spacing: 14) {
                        if t.icons != .off, let icon = model.icon(focus) {
                            IconView(icon, size: 40 * settings.taskScale, relativeTo: .largeTitle).foregroundStyle(state.colors[focus]?.color ?? t.fg)
                        } else if let color = state.colors[focus] {
                            Capsule().fill(color.color).frame(width: 44, height: 6).accessibilityHidden(true)
                        }
                        taskText(focus).foregroundStyle(t.fg)
                        // Full screen is only about the task itself
                        if settings.startDue, let due = model.due(focus) { DueLabel(due: due).font(.subheadline).modifier(Hidden(when: quiet)) }
                    }
                }
                .buttonStyle(.plain)
                .onTapGesture(count: 2, perform: fullScreen)
                .accessibilityIdentifier("focusTask")
                .accessibilityHint("Edits the task")
                if timerReady && !textSize.isAccessibilitySize { TimerCapsule { choosing = true }.modifier(Hidden(when: quiet)) }
                if settings.startNote, let note = state.notes[focus] { noteText(note).modifier(Hidden(when: quiet)) }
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
                NoteText(note: note, alignment: settings.alignLeft ? .leading : .center)
                    .font(t.textFont ?? .body).foregroundStyle(t.muted).padding(.vertical, 10)
                    .onTapGesture(count: 2, perform: fullScreen)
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

    // MARK: Bottom: always one row, with the next step as the large button and + next to it

    /// There is a task that can be focused on, and the timer isn't switched off.
    private var timerReady: Bool { settings.timerOn && state.focus != nil && state.doneText == nil }

    @ViewBuilder private var bottom: some View {
        VStack(spacing: 4) {
            if let step = tour { TourBubble(step: step, number: step.number) { go(step) } skip: { settings.tour = TourStep.count } .padding(.bottom, 8) }
            if state.doneText != nil {
                Button("Continue") { model.endPause() }.buttonStyle(PrimaryButton())
            } else if state.focus == nil {
                if let next = state.backlog.first ?? state.later.first {
                    HStack(spacing: 12) {
                        Button { model.pullNext() } label: { Text("Continue with “\(next)”").lineLimit(2) }
                            .buttonStyle(PrimaryButton())
                            .accessibilityIdentifier("pullNext")
                        plus
                    }
                } else {
                    Button { adding = true } label: { Label("New task", systemImage: t.shapes ? "triangle.fill" : "plus") }
                        .buttonStyle(PrimaryButton())
                        .accessibilityIdentifier("newTask")
                }
            } else {
                HStack(spacing: 12) {
                    if settings.startDone {
                        Button { model.completeFocus() } label: { Label("Done", systemImage: t.shapes ? "circle.fill" : "checkmark") }
                            .buttonStyle(PrimaryButton())
                            .accessibilityIdentifier("done")
                    } else {
                        Spacer(minLength: 0)
                    }
                    plus
                }
            }
        }
    }

    private var plus: some View {
        RoundButton(icon: t.shapes ? "triangle.fill" : "plus", label: "New task", size: max(44, 58 * settings.buttonScale)) { adding = true }
            .accessibilityIdentifier("newTask")
    }

    // MARK: Tour

    /// Which hint fits is read from the tasks, so that nothing can get out of step; `settings.tour` only remembers what was confirmed.
    private var tour: TourStep? {
        guard settings.tour < TourStep.count, state.doneText == nil, !adding, editing == nil else { return nil }
        if settings.tour == 0 && state.open.isEmpty && state.history.isEmpty { return .add }
        if settings.tour < 2 && state.focus == nil && !state.open.isEmpty { return .pull }
        return .board
    }

    private func go(_ step: TourStep) {
        switch step {
        case .add: adding = true
        case .pull: model.pullNext()
        case .board: tab = .board   // ends the tour, see `onChange` above
        }
    }
}

/// The time below the task: a tap starts, pauses or resumes. Held down, it offers the rest.
private struct TimerCapsule: View {
    let choose: () -> Void
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings

    var body: some View {
        let running = model.state.timer.running, isBreak = model.core.isBreak(), fresh = model.core.isFresh(state: model.state)
        let title: LocalizedStringKey = running ? "Pause" : !fresh ? "Resume" : isBreak ? "Start break" : "Start focus"
        let skip: LocalizedStringKey = isBreak ? "Skip break" : "Skip to break"
        TimelineView(.periodic(from: .now, by: running ? 0.5 : 60)) { _ in
            let seconds = model.remaining(at: .now)
            let time = String(format: "%d:%02d", seconds / 60, seconds % 60)
            Button {
                if !TabSwipe.isMoving { running ? model.holdTimer() : model.startTimer() }   // see TabSwipe
            } label: {
                ClockCapsule(isRunning: running, title: isBreak ? "Break" : nil, time: time, scale: settings.timerScale)
            }
            .buttonStyle(.plain)
            .accessibilityLabel(title)
            .accessibilityValue(time)
            .accessibilityIdentifier(fresh ? "startTimer" : "toggleTimer")
        }
        .contextMenu {
            Button("Change the minutes", systemImage: "timer", action: choose)
            TimerActions()
        }
        .accessibilityAction(named: "Change the minutes", choose)
        .accessibilityAction(named: skip) { model.skipPhase() }
        .accessibilityAction(named: "Reset timer") { model.resetTimer() }
    }
}

/// Skip and reset, as far as they do something now: in ⋯ and when the time is held down.
private struct TimerActions: View {
    @Environment(AppModel.self) private var model

    var body: some View {
        let isBreak = model.core.isBreak()
        if model.state.timer.running || isBreak || !model.core.isFresh(state: model.state) {
            Button(isBreak ? "Skip break" : "Skip to break", systemImage: "forward.end") { model.skipPhase() }
            Button("Reset timer", systemImage: "arrow.counterclockwise") { model.resetTimer() }
        }
    }
}

/// A time with ▶ or ⏸ in front of it: on Start and in a running routine.
struct ClockCapsule: View {
    let isRunning: Bool
    var title: LocalizedStringKey?
    let time: String
    var scale = 1.0
    var isMuted = false
    @Environment(\.theme) private var t
    @ScaledMetric(relativeTo: .title) private var letters = 28.0

    var body: some View {
        HStack(spacing: 10) {
            Image(systemName: isRunning ? "pause.fill" : "play.fill").font(.body)
            if let title { Text(title).font(.headline) }
            Text(time).font(.system(size: letters * scale, weight: .medium).monospacedDigit())
        }
        .lineLimit(1)
        .minimumScaleFactor(0.6)
        .foregroundStyle(isMuted ? t.muted : t.fg)
        .padding(.horizontal, 20)
        .frame(minHeight: max(44, 52 * scale))
        .background(t.button, in: Capsule())
        .overlay(Capsule().strokeBorder(t.edge))
        .contentShape(Capsule())
    }
}

/// An icon in a neutral circle, next to the large button or at the top.
struct RoundButton: View {
    let icon: String
    let label: LocalizedStringKey
    var size = 44.0
    let action: () -> Void
    @Environment(\.theme) private var t

    var body: some View {
        Button(action: action) {
            Image(systemName: icon)
                .font(size > 44 ? .title3 : .body)
                .foregroundStyle(t.fg)
                .frame(width: size, height: size)
                .background(t.button, in: .circle)
                .overlay(Circle().strokeBorder(t.edge))
                .contentShape(.circle)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
    }
}

/// Minutes of focus and break as two wheels, and the switch for the whole timer.
struct MinutesSheet: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        @Bindable var settings = settings
        NavigationStack {
            VStack(spacing: 12) {
                Toggle(isOn: $settings.timerOn) {
                    Text("Timer").font(.headline)
                    if !settings.timerOn { Text("With ⋯ you can turn it on again.").font(.footnote).foregroundStyle(t.muted) }
                }
                .tint(.green)
                .padding(.horizontal, 8)
                .accessibilityIdentifier("timerSwitch")
                HStack(spacing: 0) {
                    wheel("Focus", forBreak: false, 1...240)
                    wheel("Break", forBreak: true, 1...60)
                }
                .disabled(!settings.timerOn)
                .opacity(settings.timerOn ? 1 : 0.35)
            }
            .padding(.horizontal, 12)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(t.bg.ignoresSafeArea())
            .foregroundStyle(t.fg)
            .navigationTitle("Focus timer")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button("Done") { dismiss() }.accessibilityIdentifier("minutesDone") } }
        }
        .presentationDetents([.medium, .large])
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

/// Fades out but keeps its place, so that nothing moves.
private struct Hidden: ViewModifier {
    let when: Bool

    func body(content: Content) -> some View {
        content.opacity(when ? 0 : 1).allowsHitTesting(!when).accessibilityHidden(when)
    }
}

/// A task as the subject of a sheet; its text is its key, as everywhere in Mono.
struct TaskRef: Identifiable { let id: String }
