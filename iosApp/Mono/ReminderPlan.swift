import Foundation

/// Which reminders iOS should deliver over the next two weeks: tasks with a reminder time and routines with days and a time.
/// iOS keeps at most 64 planned notifications per app, so tasks come first and the nearest ones win. The plan is renewed
/// whenever Mono is opened or something changes.
nonisolated struct ReminderPlan: Equatable {
    struct Item: Equatable {
        let id: String
        let at: Date
        let title: String
        let body: String
    }

    struct TaskDue {
        let text: String
        let day: String
        let time: String
    }

    struct Schedule {
        let id: String
        let name: String
        /// 0 = Sunday … 6 = Saturday
        let days: [Int]
        let time: String
        let last: Date?
    }

    static let days = 14
    static let most = 60

    let items: [Item]

    init(tasks: [TaskDue], routines: [Schedule], now: Date, calendar: Calendar = Day.local) {
        let end = Day.adding(Self.days, to: now, in: calendar)

        // Tasks due at the same time share one notification
        var byTime: [Date: [String]] = [:]
        for task in tasks {
            guard let at = Day.date(task.day, task.time, in: calendar), at > now, at < end else { continue }
            byTime[at, default: []].append(task.text)
        }
        let due = byTime.map { at, texts in
            Item(
                id: "due-\(Int(at.timeIntervalSince1970))", at: at,
                title: texts.count == 1 ? texts[0] : String(localized: "\(texts.count) tasks are due"),
                body: texts.count == 1 ? String(localized: "Due today") : texts.joined(separator: ", ")
            )
        }.sorted { $0.at < $1.at }.prefix(Self.most / 2)

        var planned: [Item] = []
        for routine in routines {
            let doneToday = routine.last.map { Day.text($0, in: calendar) == Day.text(now, in: calendar) } ?? false
            for offset in (doneToday ? 1 : 0)..<Self.days {
                let day = Day.adding(offset, to: now, in: calendar)
                guard routine.days.contains(calendar.component(.weekday, from: day) - 1),
                      let at = Day.date(Day.text(day, in: calendar), routine.time, in: calendar), at > now else { continue }
                planned.append(Item(
                    id: "routine-\(routine.id)-\(offset)", at: at,
                    title: String(localized: "Time for “\(routine.name)”"), body: String(localized: "Your routine is up now.")
                ))
            }
        }
        items = Array((due + planned.sorted { $0.at < $1.at }.prefix(Self.most - due.count))).sorted { $0.at < $1.at }
    }
}
