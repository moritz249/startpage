import Foundation
import MonoCore

/// A routine while it is being edited; the core's `Routine` can't be changed in place.
struct RoutineDraft: Hashable {
    struct Step: Hashable, Identifiable {
        let id = UUID()
        var text: String
        var minutes = 0
        var icon: String?
        var isOptional = false
    }

    var id: String
    var name = ""
    var trigger = ""
    var steps: [Step] = []
    var icon: String?
    var color: TaskColor?
    /// 0 = Sunday … 6 = Saturday
    var days: Set<Int> = []
    var time: String?
    var source: RoutineSource?

    init(id: String) { self.id = id }

    init(_ r: Routine) {
        id = r.id
        name = r.name
        trigger = r.trigger
        steps = r.steps.map { Step(text: $0.text, minutes: Int($0.minutes), icon: $0.icon, isOptional: $0.isOptional) }
        icon = r.icon
        color = r.color
        days = Set(r.days.map(\.intValue))
        time = r.time
        source = r.source
    }

    init(id: String, template: RoutineTemplate, steps picked: [RoutineTemplate.Step]) {
        self.id = id
        name = template.name
        trigger = template.when
        steps = picked.map { Step(text: $0.text, minutes: $0.minutes, icon: $0.icon, isOptional: $0.optional ?? false) }
        icon = template.icon
        color = template.taskColor
        time = Self.time(in: template.when)
        source = template.source.map { RoutineSource(title: $0, url: template.url) }
    }

    /// Nothing was entered yet, so there is nothing to save.
    var isEmpty: Bool { name.trimmingCharacters(in: .whitespaces).isEmpty && steps.isEmpty }

    var routine: Routine {
        Routine(
            id: id, name: name, trigger: trigger,
            steps: steps.map { RoutineStep(text: $0.text, minutes: Int32($0.minutes), icon: $0.icon, isOptional: $0.isOptional) },
            icon: icon, color: color, days: days.sorted().map { KotlinInt(int: Int32($0)) }, time: time, source: source, last: 0
        )
    }

    /// “18 Uhr” or “6 p.m.” in the text about when it starts.
    static func time(in text: String) -> String? {
        guard let m = text.firstMatch(of: /\b(\d{1,2})(?::(\d{2}))?\s*(uhr|a\.?m|p\.?m)\b/.ignoresCase()), var hour = Int(m.1) else { return nil }
        let half = m.3.lowercased().first
        if half == "p", hour < 12 { hour += 12 }
        if half == "a", hour == 12 { hour = 0 }
        let minute = m.2.flatMap { Int($0) } ?? 0
        return hour < 24 && minute < 60 ? String(format: "%02d:%02d", hour, minute) : nil
    }
}

/// The web app's templates, generated into Data/templates.json by tests/app-data.mjs.
struct RoutineTemplate: Decodable, Hashable, Identifiable {
    struct Step: Decodable, Hashable {
        let text: String
        let minutes: Int
        let icon: String?
        let optional: Bool?
    }

    let name, icon, color, when: String
    let famous: Bool
    let steps: [Step]
    let source, url: String?

    var id: String { name }

    static let all: [RoutineTemplate] = {
        guard let url = Bundle.main.url(forResource: "templates", withExtension: "json"), let data = try? Data(contentsOf: url),
              let byLanguage = try? JSONDecoder().decode([String: [RoutineTemplate]].self, from: data) else { return [] }
        return byLanguage[Locale.current.language.languageCode?.identifier == "de" ? "de" : "en"] ?? []
    }()
}

extension Routine {
    /// Has optional steps that the short version leaves out.
    var hasShort: Bool { shortSteps.count < steps.count }

    func isPlanned(on date: Date) -> Bool { days.contains { $0.intValue == Day.local.component(.weekday, from: date) - 1 } }

    var doneToday: Bool { last > 0 && Day.text(Date(ms: last)) == Day.text(.now) }

    /// “Mon–Fri, 7:00”, nil without days and time.
    var schedule: String? {
        let chosen = Set(days.map(\.intValue)), names = Day.weekdays
        let text = switch chosen {
        case []: ""
        case Set(0...6): String(localized: "daily")
        case Set(1...5): String(localized: "Mon–Fri")
        case [0, 6]: String(localized: "Sat + Sun")
        default: names.filter { chosen.contains($0.day) }.map(\.name).joined(separator: ", ")
        }
        let parts = [text, time.map { Day.clock($0) } ?? ""].filter { !$0.isEmpty }
        return parts.isEmpty ? nil : parts.joined(separator: ", ")
    }
}

extension Day {
    /// Short names of the weekdays in this language, in the order this iPhone starts the week; 0 = Sunday.
    static var weekdays: [(day: Int, name: String)] {
        var calendar = local
        calendar.locale = .current
        let first = Calendar.current.firstWeekday - 1
        return (0..<7).map { ($0 + first) % 7 }.map { ($0, calendar.shortStandaloneWeekdaySymbols[$0]) }
    }
}
