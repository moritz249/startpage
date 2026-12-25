import SwiftUI
import WidgetKit

/// The current task, on the Home Screen and the Lock Screen.
struct TaskWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "task", provider: TaskProvider()) { TaskWidgetView(entry: $0) }
            .configurationDisplayName("Current task")
            .description("The one task you are doing now.")
            .supportedFamilies([.systemSmall, .systemMedium, .accessoryRectangular, .accessoryInline])
    }
}

struct TaskEntry: TimelineEntry {
    let date: Date
    /// Nil: Mono wasn't opened yet, or it was signed without the keychain group.
    let data: GlanceData?

    /// The phase that still runs at this entry's time.
    var phase: GlanceData.Phase? { data?.phase.flatMap { $0.end > date ? $0 : nil } }
}

struct TaskProvider: TimelineProvider {
    func placeholder(in context: Context) -> TaskEntry { TaskEntry(date: .now, data: .sample) }

    func getSnapshot(in context: Context, completion: @escaping (TaskEntry) -> Void) {
        completion(TaskEntry(date: .now, data: context.isPreview ? .sample : GlanceData.load()))
    }

    /// The app asks for a new timeline after every change; by itself only the end of the phase changes something.
    func getTimeline(in context: Context, completion: @escaping (Timeline<TaskEntry>) -> Void) {
        let now = TaskEntry(date: .now, data: GlanceData.load())
        let end = now.phase.map { TaskEntry(date: $0.end, data: now.data) }
        completion(Timeline(entries: [now] + (end.map { [$0] } ?? []), policy: .never))
    }
}

extension GlanceData {
    /// For the widget gallery.
    static var sample: GlanceData {
        GlanceData(
            task: String(localized: "Write proposal"), next: [String(localized: "Check invoice"), String(localized: "Prepare taxes")], simple: false,
            phase: nil, light: Palette(bg: 0xFAFA_F9FF, fg: 0x0A0A_0AFF, muted: 0x6B6B_6BFF), dark: Palette(bg: 0x0A0A_0AFF, fg: 0xFAFA_F9FF, muted: 0xA1A1_A1FF)
        )
    }
}

struct TaskWidgetView: View {
    let entry: TaskEntry
    @Environment(\.widgetFamily) private var family
    @Environment(\.colorScheme) private var scheme

    private var palette: GlanceData.Palette {
        let data = entry.data ?? .sample
        return scheme == .dark ? data.dark : data.light
    }

    var body: some View {
        Group {
            switch family {
            case .accessoryInline: Text(title).privacySensitive()
            case .accessoryRectangular: lockScreen
            default: homeScreen
            }
        }
        .containerBackground(for: .widget) { Color(rgba: palette.bg) }
        .widgetURL(.start)
    }

    private var title: String {
        guard let data = entry.data else { return String(localized: "Open Mono once") }
        return data.task ?? (data.simple ? String(localized: "Nothing on the list") : String(localized: "Nothing to do right now."))
    }

    private var lockScreen: some View {
        VStack(alignment: .leading, spacing: 2) {
            if let phase = entry.phase { PhaseLine(phase: phase).font(.caption) }
            // iOS hides it while the iPhone is locked, if that is what its settings say
            Text(title).font(.headline).lineLimit(entry.phase == nil ? 3 : 2).privacySensitive()
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
    }

    private var homeScreen: some View {
        HStack(alignment: .top, spacing: 16) {
            VStack(alignment: .leading, spacing: 8) {
                Group {
                    if let phase = entry.phase { PhaseLine(phase: phase) } else { Text(entry.data?.simple == true ? "Next up" : "Now") }
                }
                .font(.caption)
                .foregroundStyle(Color(rgba: palette.muted))
                Text(title)
                    .font(.title3.weight(.semibold))
                    .lineLimit(4)
                    .minimumScaleFactor(0.7)
                    .foregroundStyle(Color(rgba: palette.fg))
                    .privacySensitive()
                if entry.data == nil {
                    Text("If this stays, Mono was installed without access for widgets.").font(.caption2).foregroundStyle(Color(rgba: palette.muted))
                }
                Spacer(minLength: 0)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            if family == .systemMedium, let next = entry.data?.next, !next.isEmpty {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Up next").font(.caption).foregroundStyle(Color(rgba: palette.muted))
                    ForEach(next, id: \.self) { Text($0).font(.subheadline).lineLimit(2).foregroundStyle(Color(rgba: palette.fg)) }
                    Spacer(minLength: 0)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .privacySensitive()
            }
        }
    }
}

/// “Focus 24:10”
private struct PhaseLine: View {
    let phase: GlanceData.Phase

    var body: some View {
        HStack(spacing: 4) {
            Text(phase.isBreak ? "Break" : "Focus")
            Countdown(start: phase.start, end: phase.end)
        }
    }
}
