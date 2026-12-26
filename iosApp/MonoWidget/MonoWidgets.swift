import AppIntents
import SwiftUI
import WidgetKit

@main
struct MonoWidgets: WidgetBundle {
    var body: some Widget {
        TaskWidget()
        CountWidget()
        FocusTimerActivity()
        if #available(iOS 18.0, *) { NewTaskControl() }
    }
}

extension Color {
    /// 0xRRGGBBAA
    init(rgba: UInt32) {
        func part(_ shift: UInt32) -> Double { Double((rgba >> shift) & 0xFF) / 255 }
        self.init(.sRGB, red: part(24), green: part(16), blue: part(8), opacity: part(0))
    }
}

extension URL {
    /// Opens the app on Start, or on the list in the simple mode.
    static let start = URL(string: "mono-focus:start")!
}

/// Pauses or resumes the timer without opening Mono. iOS wants the iPhone to be unlocked for it.
struct HoldButton: View {
    let isPaused: Bool
    var size = 44.0

    var body: some View {
        Group {
            if isPaused {
                Button(intent: ResumeTimerIntent()) { symbol("play.fill") }.accessibilityLabel("Resume")
            } else {
                Button(intent: PauseTimerIntent()) { symbol("pause.fill") }.accessibilityLabel("Pause")
            }
        }
        .buttonStyle(.plain)
    }

    private func symbol(_ name: String) -> some View {
        Image(systemName: name)
            .font(.system(size: size * 0.4, weight: .semibold))
            .frame(width: size, height: size)
            .background(.quaternary, in: .circle)
            .frame(width: max(44, size), height: max(44, size))
            .contentShape(.rect)
    }
}

/// The remaining time of a paused timer.
struct StandingTime: View {
    let seconds: Int

    var body: some View {
        Text(verbatim: Duration.seconds(seconds).formatted(.time(pattern: seconds >= 3600 ? .hourMinuteSecond : .minuteSecond))).monospacedDigit()
    }
}

/// Counts down by itself and stops at 0:00.
struct Countdown: View {
    let start, end: Date

    var body: some View {
        Text(timerInterval: min(start, end)...end, countsDown: true).monospacedDigit()
    }
}
