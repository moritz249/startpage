import Foundation

/// Calendar days as Mono keeps them: `2026-12-24`, and times of day as `09:00`. Local time, without a time zone.
nonisolated enum Day {
    static func text(_ date: Date, in calendar: Calendar = local) -> String {
        let c = calendar.dateComponents([.year, .month, .day], from: date)
        return String(format: "%04d-%02d-%02d", c.year ?? 0, c.month ?? 0, c.day ?? 0)
    }

    static func time(_ date: Date, in calendar: Calendar = local) -> String {
        let c = calendar.dateComponents([.hour, .minute], from: date)
        return String(format: "%02d:%02d", c.hour ?? 0, c.minute ?? 0)
    }

    static func minute(_ date: Date, in calendar: Calendar = local) -> Int {
        let c = calendar.dateComponents([.hour, .minute], from: date)
        return (c.hour ?? 0) * 60 + (c.minute ?? 0)
    }

    /// The moment a day and a time stand for; without a time, noon (a time that exists on every day).
    static func date(_ day: String, _ time: String? = nil, in calendar: Calendar = local) -> Date? {
        let d = day.split(separator: "-").compactMap { Int($0) }, t = (time ?? "12:00").split(separator: ":").compactMap { Int($0) }
        guard d.count == 3, t.count == 2 else { return nil }
        return calendar.date(from: DateComponents(year: d[0], month: d[1], day: d[2], hour: t[0], minute: t[1]))
    }

    static func adding(_ days: Int, to date: Date, in calendar: Calendar = local) -> Date {
        calendar.date(byAdding: .day, value: days, to: date) ?? date
    }

    /// Always the calendar the synced dates are meant in, also on an iPhone set to another one.
    static var local: Calendar { Calendar(identifier: .gregorian) }

    // MARK: For display

    /// “Today”, “Tomorrow”, “Yesterday”, otherwise “24 Dec”, with the year if it isn't this one.
    static func title(_ day: String, now: Date = .now) -> String {
        guard let date = date(day) else { return day }
        if day == text(now) { return String(localized: "Today") }
        if day == text(adding(1, to: now)) { return String(localized: "Tomorrow") }
        if day == text(adding(-1, to: now)) { return String(localized: "Yesterday") }
        let sameYear = day.prefix(4) == text(now).prefix(4)
        return date.formatted(sameYear ? .dateTime.day().month(.abbreviated) : .dateTime.day().month(.abbreviated).year())
    }

    /// `09:00` the way this iPhone shows times (“9:00 AM”).
    static func clock(_ time: String) -> String {
        date("2026-01-01", time)?.formatted(date: .omitted, time: .shortened) ?? time
    }

    /// “25 min”, “1 h 5 min”; empty for less than a minute.
    static func duration(minutes: Int) -> String {
        guard minutes > 0 else { return "" }
        let (h, m) = (minutes / 60, minutes % 60)
        if h == 0 { return String(localized: "\(m) min") }
        return m == 0 ? String(localized: "\(h) h") : String(localized: "\(h) h \(m) min")
    }

    /// 4:05, or 1:02:05 from an hour on.
    static func countdown(seconds: Int) -> String {
        let (h, m, s) = (seconds / 3600, seconds / 60 % 60, seconds % 60)
        return h > 0 ? String(format: "%d:%02d:%02d", h, m, s) : String(format: "%d:%02d", m, s)
    }
}
