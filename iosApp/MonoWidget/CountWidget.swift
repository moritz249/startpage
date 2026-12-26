import SwiftUI
import WidgetKit

/// The number of open tasks, small and round for the Lock Screen.
struct CountWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "count", provider: TaskProvider()) { CountWidgetView(data: $0.data) }
            .configurationDisplayName("Open tasks")
            .description("How many tasks are open.")
            .supportedFamilies([.accessoryCircular])
    }
}

private struct CountWidgetView: View {
    let data: GlanceData?

    var body: some View {
        ZStack {
            AccessoryWidgetBackground()
            VStack(spacing: 0) {
                Image(systemName: "checklist").font(.caption)
                Text(verbatim: data.map { "\($0.open)" } ?? "–").font(.title2.weight(.semibold)).minimumScaleFactor(0.6).lineLimit(1)
            }
            .padding(6)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(data.map { "\($0.open) open tasks" } ?? "Open Mono once")
        .containerBackground(for: .widget) { Color.clear }
        .widgetURL(.start)
    }
}
