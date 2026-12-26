import MonoCore
import SwiftUI

/// Start: one task, large in the middle, and one large button for the next step at the bottom. After half a minute of focus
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
                        .contentShape(.rect)
                        .onTapGesture(count: 2) { if state.focus != nil { quiet = true } }
                }
                .scrollBounceBehavior(.basedOnSize)
            }
            .modifier(TabSwipe(from: .start))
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
        .sheet(isPresented: $adding) { AddTaskSheet() }
        .sheet(isPresented: $choosing) { MinutesSheet() }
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
            Menu { FocusOptions() } label: {
                Image(systemName: "ellipsis")
                    .foregroundStyle(t.fg)
                    .frame(width: 48, height: 48)
                    .background(t.panel, in: .circle)
                    .overlay(Circle().strokeBorder(t.line))
                    .contentShape(.circle)
            }
            .accessibilityLabel("Options")
            .accessibilityIdentifier("startMenu")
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
                            IconView(icon, size: 40, relativeTo: .largeTitle).foregroundStyle(state.colors[focus]?.color ?? t.fg)
                        } else if let color = state.colors[focus] {
                            Capsule().fill(color.color).frame(width: 44, height: 6).accessibilityHidden(true)
                        }
                        taskText(focus).foregroundStyle(t.fg)
                        // Full screen is only about the task itself
                        if settings.startDue, let due = model.due(focus) { DueLabel(due: due).font(.subheadline).modifier(Hidden(when: quiet)) }
                    }
                }
                .buttonStyle(.plain)
                .accessibilityIdentifier("focusTask")
                .accessibilityHint("Edits the task")
                if timerReady && !model.core.isBreak() && !model.core.isFresh(state: state) { ProgressLine() }
                if !settings.timerOn { timerChip.modifier(Hidden(when: quiet)) }
                if settings.startNote, let note = state.notes[focus] { noteText(note).modifier(Hidden(when: quiet)) }
            }
            .padding(.vertical, 16)
        } else {
            Text("Nothing to do right now.")
                .font(.title3)
                .foregroundStyle(t.muted)
        }
    }

    /// While the timer is switched off, it can be turned on again where one looks for it.
    private var timerChip: some View {
        Button { settings.timerOn = true } label: {
            Label("Timer", systemImage: "timer")
                .font(.subheadline)
                .foregroundStyle(t.fg)
                .padding(.horizontal, 14)
                .frame(minHeight: 36)
                .background(t.button, in: Capsule())
                .overlay(Capsule().strokeBorder(t.edge))
                .frame(minHeight: 44)
                .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Turn timer on")
        .accessibilityIdentifier("timerChip")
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

    // MARK: Bottom: one large button for the next step, the other things quietly in a row below it, as in the web app

    /// There is a task that can be focused on, and the timer isn't switched off.
    private var timerReady: Bool { settings.timerOn && state.focus != nil && state.doneText == nil }

    @ViewBuilder private var bottom: some View {
        VStack(spacing: 4) {
            if let step = tour { TourBubble(step: step, number: step.number) { go(step) } skip: { settings.tour = TourStep.count } .padding(.bottom, 8) }
            if state.doneText != nil {
                Button("Continue") { model.endPause() }.buttonStyle(PrimaryButton())
            } else if state.focus == nil {
                if let next = state.backlog.first ?? state.later.first {
                    Button { model.pullNext() } label: { Text("Continue with “\(next)”").lineLimit(2) }
                        .buttonStyle(PrimaryButton())
                        .accessibilityIdentifier("pullNext")
                    HStack { Spacer(minLength: 0); addButton() }.buttonStyle(RowButton())
                } else {
                    addButton().buttonStyle(PrimaryButton())
                }
            } else if timerReady && !isFocusing {
                LargeTimer { choosing = true }
                HStack { doneButton; Spacer(minLength: 0); addButton() }.buttonStyle(RowButton())
            } else {
                doneButton.buttonStyle(PrimaryButton())
                HStack {
                    if timerReady { SmallTimer { choosing = true } }
                    Spacer(minLength: 0)
                    addButton(short: timerReady).buttonStyle(RowButton())
                }
            }
        }
    }

    private var doneButton: some View {
        Button { model.completeFocus() } label: { Label("Done", systemImage: t.shapes ? "circle.fill" : "checkmark") }
            .accessibilityIdentifier("done")
    }

    /// Next to the running time, and with very large text, there is only room for “New”.
    private func addButton(short: Bool = false) -> some View {
        Button { adding = true } label: { Label(short || textSize.isAccessibilitySize ? "New" : "New task", systemImage: t.shapes ? "triangle.fill" : "plus") }
            .accessibilityLabel("New task")
            .accessibilityIdentifier("newTask")
    }

    // MARK: Tour

    /// Which hint fits is read from the tasks, so that nothing can get out of step; `settings.tour` only remembers what was confirmed.
    private var tour: TourStep? {
        guard settings.tour < TourStep.count, state.doneText == nil, !adding, editing == nil else { return nil }
        if settings.tour == 0 && state.open.isEmpty && state.history.isEmpty { return .add }
        if settings.tour < 2 {
            if state.focus == nil { if !state.open.isEmpty { return .pull } } else if settings.timerOn { return .timer }
        }
        return .board
    }

    private func go(_ step: TourStep) {
        switch step {
        case .add: adding = true
        case .pull: model.pullNext()
        case .timer: settings.tour = 2
        case .board: tab = .board   // ends the tour, see `onChange` above
        }
    }
}

/// The timer as the large button, whenever starting it is the next step, and during a break: a tap anywhere starts or pauses,
/// the time opens the minutes. It fills up as the phase goes on.
private struct LargeTimer: View {
    let choose: () -> Void
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @ScaledMetric private var letters = 18.0

    var body: some View {
        let scale = settings.timerScale
        let running = model.state.timer.running, isBreak = model.core.isBreak(), fresh = model.core.isFresh(state: model.state)
        let title: LocalizedStringKey = running ? (isBreak ? "Break" : "Focus") : !fresh ? "Resume" : isBreak ? "Start break" : "Start focus"
        TimelineView(.periodic(from: .now, by: running ? 0.5 : 60)) { _ in
            ZStack {
                Button { running ? model.holdTimer() : model.startTimer() } label: {
                    GeometryReader { area in
                        ZStack(alignment: .leading) {
                            running ? t.button : t.step
                            (running ? t.fg : t.stepFg).opacity(0.14).frame(width: fresh ? 0 : area.size.width * model.progress(at: .now))
                        }
                    }
                    .clipShape(.rect(cornerRadius: min(t.buttonRadius + 6, 29)))
                    .overlay { if running { RoundedRectangle(cornerRadius: min(t.buttonRadius + 6, 29)).strokeBorder(t.edge) } }
                }
                .accessibilityLabel(running ? "Pause" : title)
                .accessibilityIdentifier(fresh ? "startTimer" : "toggleTimer")
                HStack(spacing: 2) {
                    HStack(spacing: 10) {
                        Image(systemName: running ? "pause.fill" : "play.fill")
                        Text(title)
                    }
                    .font((t.textFont ?? .system(size: letters * min(scale, 1.3))).weight(.semibold))
                    .allowsHitTesting(false)
                    .accessibilityHidden(true)
                    ClockButton(size: letters * min(scale, 1.3), choose: choose)
                    if running { SkipButton() }
                    if !(fresh && !isBreak) {
                        Button { model.resetTimer() } label: { Image(systemName: "arrow.counterclockwise").frame(width: 44, height: 44).contentShape(.rect) }
                            .accessibilityLabel("Reset timer")
                    }
                }
                .lineLimit(1)
                .minimumScaleFactor(0.6)
                .padding(.horizontal, 12)
            }
            .frame(height: max(44, 58 * scale))
            .foregroundStyle(running ? t.fg : t.stepFg)
            .buttonStyle(.plain)
        }
    }
}

/// While the focus runs, “Done” is the large button and the time stands quietly below it.
private struct SmallTimer: View {
    let choose: () -> Void
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @ScaledMetric private var letters = 18.0

    var body: some View {
        TimelineView(.periodic(from: .now, by: 0.5)) { _ in
            HStack(spacing: 0) {
                Button { model.holdTimer() } label: { Image(systemName: "pause.fill").font(.title3).frame(width: 44, height: 48).contentShape(.rect) }
                    .accessibilityLabel("Pause")
                    .accessibilityIdentifier("toggleTimer")
                ClockButton(size: letters * settings.timerScale, choose: choose)
                SkipButton()
            }
            .lineLimit(1)
            .foregroundStyle(t.fg)
            .buttonStyle(.plain)
        }
    }
}

/// The remaining time; a tap opens the minutes and the switch of the timer.
private struct ClockButton: View {
    let size: Double
    let choose: () -> Void
    @Environment(AppModel.self) private var model

    var body: some View {
        let seconds = model.remaining(at: .now)
        Button(action: choose) {
            Text(verbatim: String(format: "%d:%02d", seconds / 60, seconds % 60))
                .font(.system(size: size, weight: .medium).monospacedDigit())
                .padding(.horizontal, 8)
                .frame(minWidth: 44, minHeight: 44)
                .contentShape(.rect)
        }
        .accessibilityHint("Changes the minutes")
        .accessibilityIdentifier("chooseMinutes")
    }
}

private struct SkipButton: View {
    @Environment(AppModel.self) private var model

    var body: some View {
        Button { model.skipPhase() } label: { Image(systemName: "forward.end.fill").frame(width: 44, height: 44).contentShape(.rect) }
            .accessibilityLabel(model.core.isBreak() ? "Skip break" : "Skip to break")
    }
}

/// The quiet buttons in the row below the large one.
private struct RowButton: ButtonStyle {
    @Environment(\.theme) private var t
    @Environment(DeviceSettings.self) private var settings
    @ScaledMetric private var letters = 16.0

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font((t.textFont ?? .system(size: letters * settings.buttonScale)).weight(.medium))
            .lineLimit(1)
            .minimumScaleFactor(0.6)
            .padding(.horizontal, 12)
            .frame(minHeight: max(44, 48 * settings.buttonScale))
            .foregroundStyle(t.fg)
            .contentShape(.rect)
            .opacity(configuration.isPressed ? 0.6 : 1)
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
                    if !settings.timerOn { Text("Below the task you can turn it on again.").font(.footnote).foregroundStyle(t.muted) }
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

/// How far the focus is: a thin line below the task, also in the calm view.
private struct ProgressLine: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t

    var body: some View {
        TimelineView(.periodic(from: .now, by: model.state.timer.running ? 1 : 60)) { _ in
            ZStack(alignment: .leading) {
                Capsule().fill(t.line)
                Capsule().fill(t.muted).frame(width: 160 * model.progress(at: .now))
            }
            .frame(width: 160, height: 4)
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
