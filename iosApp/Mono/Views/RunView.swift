import MonoCore
import SwiftUI

/// A running routine on the Start tab: one step, large, with its own timer, and below it back, done and skip. The tab bar is
/// gone meanwhile; the arrow at the top leads out, the bar on the other tabs back in. Everything else is behind ⋯.
struct RunView: View {
    let run: RoutineRun
    @Binding var tab: Tab
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.accessibilityReduceMotion) private var calm
    @Environment(\.dynamicTypeSize) private var textSize
    @ScaledMetric(relativeTo: .largeTitle) private var stepSize = 54.0
    @State private var showsOptions = false

    var body: some View {
        VStack(spacing: 0) {
            top
            GeometryReader { area in
                ScrollView {
                    Group { if run.isFinished { summary } else { step } }
                        .frame(maxWidth: .infinity, minHeight: area.size.height)
                }
                .scrollBounceBehavior(.basedOnSize)
            }
            // With very large text the step scrolls; its time and what comes next then stand below, where they are always whole
            if textSize.isAccessibilitySize, !run.isFinished {
                VStack(spacing: 4) {
                    if hasClock { StepClock(run: run) }
                    if settings.runNext { nextStep.lineLimit(1) }
                }
                .padding(.vertical, 8)
            }
            bottom
        }
        .padding(.horizontal, 20)
        .padding(.bottom, 12)
        .background { water }
        .toolbar(.hidden, for: .tabBar)
        .task(id: settings.runTimer ? run.endsAt : 0) { await timeIsUp() }
        .onChange(of: settings.readSteps) { _, on in
            if on && !run.isFinished { model.sayStep() } else { model.stopSaying() }
        }
        .sheet(isPresented: $showsOptions) { RunSheet(run: run) }
    }

    private var hasClock: Bool { settings.runTimer && !run.isFinished && run.stepMs > 0 }
    private var color: TaskColor? { model.routine(run.routineId)?.color }

    /// Rises with every step.
    private var water: some View {
        GeometryReader { area in
            VStack(spacing: 0) {
                Spacer(minLength: 0)
                (color?.color ?? t.step).opacity(0.12)
                    .frame(height: area.size.height * (run.isFinished ? 1 : Double(run.index) / Double(run.steps.count)))
            }
        }
        .background { Backdrop() }
        .ignoresSafeArea()
        .animation(calm ? nil : .easeInOut(duration: 0.8), value: run.marks.count)
        .accessibilityHidden(true)
    }

    // MARK: Top: where we are

    private var top: some View {
        HStack(spacing: 12) {
            round("chevron.down", "Leave open and look at something else") { tab = settings.routinesOn ? .routines : .board }
                .accessibilityIdentifier("leaveRun")
            HStack(spacing: 4) {
                ForEach(0..<run.steps.count, id: \.self) { index in
                    Capsule().fill(index < run.marks.count ? (run.marks[index].done ? t.fg : t.muted) : t.line).frame(height: 4)
                }
            }
            .frame(maxWidth: .infinity, minHeight: 44)
            .accessibilityElement(children: .ignore)
            .accessibilityLabel(place)
            .accessibilityIdentifier("runStep")
            if !run.isFinished {
                round("ellipsis", "Options") { showsOptions = true }.accessibilityIdentifier("runMore")
            }
        }
        .padding(.top, 12)
    }

    /// Name and step are only read out: the dashes show them, too.
    private var place: String {
        let name = model.routine(run.routineId)?.title ?? String(localized: "Routine")
        return run.isFinished ? name : name + ", " + String(localized: "Step \(Int(run.index) + 1) of \(run.steps.count)")
    }

    private func round(_ icon: String, _ label: LocalizedStringKey, size: Double = 44, action: @escaping () -> Void) -> some View {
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

    // MARK: Middle

    private var step: some View {
        VStack(spacing: 20) {
            if t.icons != .off, let icon = run.step.icon, IconSet.has(icon) {
                IconView(icon, size: 52, relativeTo: .largeTitle).foregroundStyle(color?.color ?? t.fg)
            }
            large(run.step.text).accessibilityIdentifier("runText")
            if hasClock && !textSize.isAccessibilitySize { StepClock(run: run) }
            if settings.runNext && !textSize.isAccessibilitySize { nextStep.multilineTextAlignment(.center) }
        }
        .padding(.vertical, 16)
    }

    private var nextStep: some View {
        Group { if let next = run.next { Text("Then: \(next.text)") } else { Text("Last step") } }
            .font(.subheadline)
            .foregroundStyle(t.muted)
    }

    private func large(_ text: String) -> some View {
        let size = stepSize * settings.runScale
        return Text(t.uppercase ? text.uppercased() : text)
            .font(t.display(size))
            .tracking(size * t.tracking)
            .foregroundStyle(t.fg)
            .multilineTextAlignment(.center)
            .minimumScaleFactor(0.5)
            .fixedSize(horizontal: false, vertical: true)
    }

    private var summary: some View {
        VStack(spacing: 20) {
            Image(systemName: "checkmark.circle.fill").font(.system(size: 44)).foregroundStyle(color?.color ?? t.fg).accessibilityHidden(true)
            large(String(localized: "All done")).accessibilityIdentifier("runDone")
            VStack(spacing: 4) {
                Text(took).foregroundStyle(t.fg)
                if let comparison { Text(comparison).foregroundStyle(t.muted) }
            }
            .font(.subheadline)
            VStack(spacing: 0) {
                ForEach(0..<run.marks.count, id: \.self) { index in
                    let mark = run.marks[index]
                    HStack {
                        Text(run.steps[index].text).foregroundStyle(mark.done ? t.fg : t.muted)
                        Spacer(minLength: 12)
                        Text(mark.done ? Day.countdown(seconds: Int(mark.ms / 1000)) : String(localized: "skipped"))
                            .monospacedDigit().foregroundStyle(t.muted)
                    }
                    .font(.subheadline)
                    .frame(minHeight: 36)
                    .accessibilityElement(children: .combine)
                }
            }
        }
        .padding(.vertical, 16)
    }

    private var took: String {
        let time = Day.duration(minutes: Int((run.finishedAt - run.startedAt + 30_000) / 60_000))
        return [String(localized: "\(Int(run.doneCount)) steps done"), time].filter { !$0.isEmpty }.joined(separator: " · ")
    }

    /// Only the steps that had a time and were done count.
    private var comparison: String? {
        let timed = zip(run.steps, run.marks).filter { $0.minutes > 0 && $1.done }
        guard !timed.isEmpty else { return nil }
        let over = timed.reduce(0) { $0 + Int($1.1.ms) - Int($1.0.minutes) * 60_000 }
        let minutes = Int((Double(abs(over)) / 60_000).rounded())
        if minutes == 0 { return String(localized: "Right on plan") }
        let text = Day.duration(minutes: minutes)
        return over < 0 ? String(localized: "\(text) faster than planned") : String(localized: "\(text) longer than planned")
    }

    // MARK: Bottom

    @ViewBuilder private var bottom: some View {
        VStack(spacing: 10) {
            if run.isFinished {
                Button("Close") { model.closeRun() }.buttonStyle(PrimaryButton()).accessibilityIdentifier("closeRun")
                if run.skippedCount > 0 {
                    Button("Do \(Int(run.skippedCount)) skipped steps") { model.catchUpRun() }.buttonStyle(QuietButton())
                }
                Button("Previous step") { model.backInRun() }.buttonStyle(QuietButton())
            } else {
                HStack(spacing: 14) {
                    round("backward.end.fill", "Previous step", size: 60) { model.backInRun() }
                        .disabled(run.index == 0)
                        .opacity(run.index == 0 ? 0.35 : 1)
                        .accessibilityIdentifier("stepBack")
                    Button { advance(done: true) } label: { Label("Done", systemImage: "checkmark") }
                        .buttonStyle(PrimaryButton())
                        .accessibilityIdentifier("stepDone")
                    round("forward.end.fill", "Skip", size: 60) { advance(done: false) }.accessibilityIdentifier("skipStep")
                }
            }
        }
    }

    /// A double tap must not take the next step along, too.
    private func advance(done: Bool) {
        guard Date.now.ms - run.stepAt > 600 else { return }
        model.advanceRun(done: done, aloud: settings.readSteps)
    }

    private func timeIsUp() async {
        guard settings.runTimer, !run.isFinished, run.endsAt > Date.now.ms else { return }
        try? await Task.sleep(for: .milliseconds(run.endsAt - Date.now.ms))
        guard !Task.isCancelled else { return }
        UINotificationFeedbackGenerator().notificationOccurred(.warning)
        if settings.readSteps { model.say(String(localized: "Time is up.")) }
    }
}

/// The step's time, counting down and then on into overtime (+0:12). A tap pauses it.
private struct StepClock: View {
    let run: RoutineRun
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t

    var body: some View {
        TimelineView(.periodic(from: .now, by: run.isPaused ? 60 : 0.5)) { _ in
            Button { model.toggleRun() } label: {
                HStack(spacing: 10) {
                    Image(systemName: run.isPaused ? "play.fill" : "pause.fill").font(.body)
                    Text(run.clock(at: .now)).font(.system(.title, weight: .medium).monospacedDigit())
                }
                .foregroundStyle(run.isPaused || run.remaining(now: Date.now.ms) <= 0 ? t.muted : t.fg)
                .padding(.horizontal, 20)
                .frame(minHeight: 52)
                .background(t.button, in: Capsule())
                .overlay(Capsule().strokeBorder(t.edge))
                .contentShape(Capsule())
            }
            .buttonStyle(.plain)
            .accessibilityLabel(run.isPaused ? "Resume" : "Pause")
            .accessibilityValue(run.clock(at: .now))
            .accessibilityIdentifier("pauseStep")
        }
    }
}

/// What a running routine shows, how large, and its end.
private struct RunSheet: View {
    let run: RoutineRun
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    RunOptions()
                    if settings.runTimer && !run.isFinished && run.stepMs > 0 {
                        Stepper {
                            LabeledContent("This step", value: Day.duration(minutes: Int((run.stepMs + 30_000) / 60_000)))
                        } onIncrement: {
                            model.addMinuteToRun()
                        } onDecrement: {
                            model.removeMinuteFromRun()
                        }
                    }
                    LabeledContent("Text size") { RunSize() }
                }
                .listRowBackground(t.panel)
                Section {
                    Button("End routine", role: .destructive) {
                        dismiss()
                        model.closeRun()
                    }
                    .foregroundStyle(t.danger)
                    .accessibilityIdentifier("endRun")
                }
                .listRowBackground(t.panel)
            }
            .foregroundStyle(t.fg)
            .themedList(t)
            .navigationTitle("View")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button("Done") { dismiss() }.accessibilityIdentifier("runSheetDone") } }
        }
        .presentationDetents([.medium, .large])
    }
}

extension RoutineRun {
    func clock(at date: Date) -> String {
        let left = Double(remaining(now: date.ms)) / 1000
        return left > 0 ? Day.countdown(seconds: Int(left.rounded(.up))) : "+" + Day.countdown(seconds: Int(-left))
    }
}

/// On the other tabs: a bar with the running step that leads back to it.
struct RunBar: ViewModifier {
    @Binding var tab: Tab
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t

    func body(content: Content) -> some View {
        content.safeAreaInset(edge: .bottom, spacing: 0) {
            if let run = model.run {
                Button { tab = .start } label: {
                    HStack(spacing: 12) {
                        Image(systemName: "repeat").foregroundStyle(t.muted)
                        Text(run.isFinished ? String(localized: "All done") : run.step.text).lineLimit(1)
                        Spacer(minLength: 0)
                        if settings.runTimer && !run.isFinished && run.stepMs > 0 {
                            TimelineView(.periodic(from: .now, by: run.isPaused ? 60 : 0.5)) { _ in
                                Text(run.clock(at: .now)).monospacedDigit().foregroundStyle(t.muted)
                            }
                        }
                    }
                    .font(.subheadline.weight(.medium))
                    .foregroundStyle(t.fg)
                    .padding(.horizontal, 16)
                    .frame(minHeight: 48)
                    .background(t.panel, in: .rect(cornerRadius: 14))
                    .overlay(RoundedRectangle(cornerRadius: 14).strokeBorder(t.line))
                    .contentShape(.rect)
                }
                .buttonStyle(.plain)
                .padding(.horizontal, 16)
                .padding(.bottom, 8)
                .accessibilityHint("Opens the running routine")
                .accessibilityIdentifier("runBar")
            }
        }
    }
}
