import MonoCore
import SwiftUI

/// A running routine on the Start tab: one step, large, with its own timer. Rare actions are behind ⋯.
struct RunView: View {
    let run: RoutineRun
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.accessibilityReduceMotion) private var calm
    @Environment(\.dynamicTypeSize) private var textSize
    @ScaledMetric(relativeTo: .largeTitle) private var stepSize = 46.0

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
                    nextStep.lineLimit(1)
                }
                .padding(.vertical, 8)
            }
            bottom
        }
        .padding(.horizontal, 20)
        .padding(.bottom, 12)
        .background { water }
        .task(id: run.endsAt) { await timeIsUp() }
    }

    private var hasClock: Bool { !run.isFinished && run.stepMs > 0 }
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
        VStack(spacing: 8) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(model.routine(run.routineId)?.title ?? String(localized: "Routine")).font(.headline)
                    if !run.isFinished {
                        Text("Step \(Int(run.index) + 1) of \(run.steps.count)")
                            .font(.subheadline).foregroundStyle(t.muted)
                            .accessibilityIdentifier("runStep")
                    }
                }
                Spacer(minLength: 8)
                menu
            }
            HStack(spacing: 4) {
                ForEach(0..<run.steps.count, id: \.self) { index in
                    Capsule().fill(index < run.marks.count ? (run.marks[index].done ? t.fg : t.muted) : t.line).frame(height: 4)
                }
            }
            .accessibilityHidden(true)
        }
        .foregroundStyle(t.fg)
        .padding(.top, 12)
    }

    private var menu: some View {
        @Bindable var settings = settings
        return Menu {
            if !run.isFinished && run.stepMs > 0 {
                Button("One more minute", systemImage: "plus") { model.addMinuteToRun() }
                Button("One minute less", systemImage: "minus") { model.removeMinuteFromRun() }
            }
            if run.isFinished || run.index > 0 {
                Button("Previous step", systemImage: "backward.end") { model.backInRun() }
            }
            Toggle("Read steps aloud", systemImage: "speaker.wave.2", isOn: $settings.readSteps)
            if !run.isFinished {
                Button("End routine", systemImage: "xmark", role: .destructive) { model.closeRun() }
            }
        } label: {
            Image(systemName: "ellipsis").font(.title3).frame(width: 44, height: 44).contentShape(.rect)
        }
        .accessibilityLabel("More")
        .accessibilityIdentifier("runMore")
        .onChange(of: settings.readSteps) { _, on in
            if on && !run.isFinished { model.sayStep() } else { model.stopSaying() }
        }
    }

    // MARK: Middle

    private var step: some View {
        VStack(spacing: 20) {
            if t.icons != .off, let icon = run.step.icon, IconSet.has(icon) {
                IconView(icon, size: 44, relativeTo: .largeTitle).foregroundStyle(color?.color ?? t.fg)
            }
            large(run.step.text).accessibilityIdentifier("runText")
            if hasClock && !textSize.isAccessibilitySize { StepClock(run: run) }
            if !textSize.isAccessibilitySize { nextStep.multilineTextAlignment(.center) }
        }
        .padding(.vertical, 16)
    }

    private var nextStep: some View {
        Group { if let next = run.next { Text("Then: \(next.text)") } else { Text("Last step") } }
            .font(.subheadline)
            .foregroundStyle(t.muted)
    }

    private func large(_ text: String) -> some View {
        let size = stepSize * settings.taskScale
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
            } else {
                Button { advance(done: true) } label: { Label("Done", systemImage: "checkmark") }
                    .buttonStyle(PrimaryButton())
                    .accessibilityIdentifier("stepDone")
                HStack(spacing: 10) {
                    if run.stepMs > 0 {
                        Button { model.toggleRun() } label: {
                            Label(run.isPaused ? "Resume" : "Pause", systemImage: run.isPaused ? "play.fill" : "pause.fill")
                        }
                        .accessibilityIdentifier("pauseStep")
                    }
                    Button { advance(done: false) } label: { Label("Skip", systemImage: "forward.end.fill") }
                        .accessibilityIdentifier("skipStep")
                }
                .buttonStyle(QuietButton())
            }
        }
    }

    /// A double tap must not take the next step along, too.
    private func advance(done: Bool) {
        guard Date.now.ms - run.stepAt > 600 else { return }
        model.advanceRun(done: done, aloud: settings.readSteps)
    }

    private func timeIsUp() async {
        guard !run.isFinished, run.endsAt > Date.now.ms else { return }
        try? await Task.sleep(for: .milliseconds(run.endsAt - Date.now.ms))
        guard !Task.isCancelled else { return }
        UINotificationFeedbackGenerator().notificationOccurred(.warning)
        if settings.readSteps { model.say(String(localized: "Time is up.")) }
    }
}

/// The step's time, counting down and then on into overtime (+0:12).
private struct StepClock: View {
    let run: RoutineRun
    @Environment(\.theme) private var t

    var body: some View {
        TimelineView(.periodic(from: .now, by: run.isPaused ? 60 : 0.5)) { _ in
            Text(run.clock(at: .now))
                .font(.system(.largeTitle, weight: .light).monospacedDigit())
                .foregroundStyle(run.isPaused || run.remaining(now: Date.now.ms) <= 0 ? t.muted : t.fg)
        }
        .accessibilityIdentifier("stepClock")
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
    @Environment(\.theme) private var t

    func body(content: Content) -> some View {
        content.safeAreaInset(edge: .bottom, spacing: 0) {
            if let run = model.run {
                Button { tab = .start } label: {
                    HStack(spacing: 12) {
                        Image(systemName: "repeat").foregroundStyle(t.muted)
                        Text(run.isFinished ? String(localized: "All done") : run.step.text).lineLimit(1)
                        Spacer(minLength: 0)
                        if !run.isFinished && run.stepMs > 0 {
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
