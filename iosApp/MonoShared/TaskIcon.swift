import SwiftUI

/// The icon of a task, ready to be drawn: the widget doesn't have the app's list of icons.
nonisolated struct GlanceIcon: Codable, Hashable, Sendable {
    /// Outlines and filled parts on a field of 24, as in Data/icons.json.
    var line = "", fill = ""
    var emoji: String?
}

struct TaskIcon: View {
    let icon: GlanceIcon
    var side = 20.0

    var body: some View {
        let scale = CGAffineTransform(scaleX: side / 24, y: side / 24)
        ZStack {
            if let emoji = icon.emoji {
                Text(verbatim: emoji).font(.system(size: side * 0.8)).fixedSize()
            } else {
                Path(commands: icon.line).applying(scale).stroke(style: StrokeStyle(lineWidth: side / 12, lineCap: .round, lineJoin: .round))
                Path(commands: icon.fill).applying(scale).fill()
            }
        }
        .frame(width: side, height: side)
        .accessibilityHidden(true)
    }
}
