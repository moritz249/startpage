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

/// Counts down by itself and stops at 0:00.
struct Countdown: View {
    let start, end: Date

    var body: some View {
        Text(timerInterval: min(start, end)...end, countsDown: true).monospacedDigit()
    }
}
