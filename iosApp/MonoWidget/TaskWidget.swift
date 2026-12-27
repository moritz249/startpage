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
    var isAllowed = true

    static func current() -> TaskEntry {
        let data = GlanceData.load()
        return TaskEntry(date: .now, data: data, isAllowed: data != nil || GlanceData.isAllowed)
    }

    /// The phase that is paused, or still runs at this entry's time.
    var phase: GlanceData.Phase? { data?.phase.flatMap { $0.pausedLeft != nil || $0.end > date ? $0 : nil } }
}

struct TaskProvider: TimelineProvider {
    func placeholder(in context: Context) -> TaskEntry { TaskEntry(date: .now, data: .sample) }

    func getSnapshot(in context: Context, completion: @escaping (TaskEntry) -> Void) {
        completion(context.isPreview ? TaskEntry(date: .now, data: .sample) : .current())
    }

    /// The app asks for a new timeline after every change; by itself only the end of the phase changes something.
    func getTimeline(in context: Context, completion: @escaping (Timeline<TaskEntry>) -> Void) {
        let now = TaskEntry.current()
        let end = now.phase.flatMap { $0.pausedLeft == nil ? TaskEntry(date: $0.end, data: now.data) : nil }
        completion(Timeline(entries: [now] + (end.map { [$0] } ?? []), policy: .never))
    }
}

extension GlanceData {
    /// For the widget gallery.
    static var sample: GlanceData {
        GlanceData(
            task: String(localized: "Write proposal"), next: [String(localized: "Check invoice"), String(localized: "Prepare taxes")], open: 5, simple: false,
            phase: nil, light: Palette(bg: 0xFAFA_F9FF, fg: 0x0A0A_0AFF, muted: 0x6B6B_6BFF), dark: Palette(bg: 0x0A0A_0AFF, fg: 0xFAFA_F9FF, muted: 0xA1A1_A1FF)
        )
    }
}

struct TaskWidgetView: View {
    let entry: TaskEntry
    @Environment(\.widgetFamily) private var family
    @Environment(\.colorScheme) private var scheme
    @Environment(\.colorSchemeContrast) private var contrast

    private var palette: GlanceData.Palette {
        let data = entry.data ?? .sample
        var palette = scheme == .dark ? data.dark : data.light
        if contrast == .increased { palette.muted = palette.fg }
        return palette
    }

    var body: some View {
        Group {
            switch family {
            case .accessoryInline: Text(shortTitle).privacySensitive()
            case .accessoryRectangular: lockScreen
            default: homeScreen
            }
        }
        .containerBackground(for: .widget) { background }
        .widgetURL(.start)
    }

    /// As on Start: the theme's colour with its pattern, which stands still here.
    private var background: some View {
        ZStack {
            Color(rgba: palette.bg)
            if let wallpaper = palette.wallpaper.flatMap({ Wallpaper(rawValue: $0) }), let pattern = palette.pattern {
                WallpaperView(wallpaper: wallpaper, pattern: Color(rgba: pattern), text: Color(rgba: palette.fg), strength: entry.data?.strength ?? 1)
            }
        }
    }

    private var title: String {
        guard let data = entry.data else {
            return entry.isAllowed ? String(localized: "Open Mono once") : String(localized: "This installation of Mono can’t show tasks here.")
        }
        return data.task ?? (data.simple ? String(localized: "Nothing on the list") : String(localized: "Nothing to do right now."))
    }

    /// On the Lock Screen: without a task in focus, how many are waiting.
    private var shortTitle: String {
        if let data = entry.data, data.task == nil, data.open > 0 { return String(localized: "\(data.open) open tasks") }
        return title
    }

    private var lockScreen: some View {
        VStack(alignment: .leading, spacing: 2) {
            if let phase = entry.phase { PhaseLine(phase: phase, size: 26).font(.subheadline) }
            // iOS hides it while the iPhone is locked, if that is what its settings say
            HStack(spacing: 6) {
                if let icon = entry.data?.icon { TaskIcon(icon: icon, side: 18) }
                Text(shortTitle).font(.headline).lineLimit(entry.phase == nil ? 3 : 1)
            }
            .privacySensitive()
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
    }

    private var homeScreen: some View {
        HStack(alignment: .top, spacing: 16) {
            VStack(alignment: .leading, spacing: 8) {
                if let phase = entry.phase {
                    VStack(alignment: .leading, spacing: 0) {
                        HStack(spacing: 4) {
                            Text(phase.name).font(.caption).foregroundStyle(Color(rgba: palette.muted))
                            Spacer(minLength: 0)
                            // Its area to tap is larger than the circle and may reach into the margin
                            HoldButton(isPaused: phase.pausedLeft != nil, size: 32).foregroundStyle(Color(rgba: palette.fg)).padding(-6)
                        }
                        BigCountdown(phase: phase, size: 38).foregroundStyle(Color(rgba: palette.fg))
                    }
                } else {
                    HStack {
                        Text(entry.data?.simple == true ? "Next up" : "Now").font(.caption).foregroundStyle(Color(rgba: palette.muted))
                        Spacer(minLength: 0)
                        if let icon = entry.data?.icon { TaskIcon(icon: icon, side: 24).foregroundStyle(Color(rgba: palette.fg)).privacySensitive() }
                    }
                }
                Text(title)
                    .font(entry.phase == nil ? .title3.weight(.semibold) : .headline)
                    .lineLimit(entry.phase == nil ? 4 : 2)
                    .minimumScaleFactor(0.7)
                    .foregroundStyle(Color(rgba: palette.fg))
                    .privacySensitive()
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

/// The remaining time as the largest thing there; an hour or more gets smaller instead of being cut off.
private struct BigCountdown: View {
    let phase: GlanceData.Phase
    let size: Double

    var body: some View {
        time
            .font(.system(size: size, weight: .semibold))
            .multilineTextAlignment(.leading)
            .lineLimit(1)
            .minimumScaleFactor(0.5)
            .frame(maxWidth: .infinity, alignment: .leading)
    }

    @ViewBuilder private var time: some View {
        if let left = phase.pausedLeft { StandingTime(seconds: left) } else { Countdown(start: phase.start, end: phase.end) }
    }
}

extension GlanceData.Phase {
    var name: LocalizedStringKey { pausedLeft != nil ? "Paused" : isBreak ? "Break" : "Focus" }
}

/// “Focus 24:10”
private struct PhaseLine: View {
    let phase: GlanceData.Phase
    let size: Double

    var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: 6) {
            Text(phase.name)
            BigCountdown(phase: phase, size: size)
        }
    }
}
