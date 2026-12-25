import MonoCore
import SwiftUI

/// When a task is due, small next to or below it: red once it is over, strong today.
struct DueLabel: View {
    let due: Due
    @Environment(\.theme) private var t

    var body: some View {
        let today = Day.text(.now), over = due.day < today
        let text = Day.title(due.day) + (due.time.map { ", " + Day.clock($0) } ?? "")
        Label {
            Text(text)
        } icon: {
            Image(systemName: due.time == nil ? "calendar" : "bell")
        }
        .labelStyle(.titleAndIcon)
        .fontWeight(over || due.day == today ? .semibold : .regular)
        .foregroundStyle(over ? t.danger : due.day == today ? t.fg : t.muted)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(over ? "Overdue: \(text)" : "Due: \(text)")
    }
}

/// The rows of a form for the due date: add one, change it, add a reminder time, remove it.
struct DueRows: View {
    @Binding var due: Due?
    @Environment(\.theme) private var t

    var body: some View {
        if let due {
            DatePicker("Due on", selection: day(due), displayedComponents: .date)
                .accessibilityIdentifier("dueDay")
            Toggle("Reminder", isOn: reminds(due)).tint(.green).accessibilityIdentifier("dueReminder")
            if due.time != nil {
                DatePicker("Time", selection: time(due), displayedComponents: .hourAndMinute)
                if isPast(due) {
                    Text("This time is already over, there will be no reminder.").font(.footnote).foregroundStyle(t.muted)
                }
            }
            Button("Remove date") { self.due = nil }.accessibilityIdentifier("dueRemove")
        } else {
            Menu {
                Button("Today") { self.due = Due(day: Day.text(.now), time: nil) }
                Button("Tomorrow") { self.due = Due(day: Day.text(Day.adding(1, to: .now)), time: nil) }
                Button("Next week") { self.due = Due(day: Day.text(Day.adding(7, to: .now)), time: nil) }
            } label: {
                HStack {
                    Text("Due on").foregroundStyle(t.fg)
                    Spacer()
                    Text("No date").foregroundStyle(t.muted)
                }
                .contentShape(.rect)
            }
            .accessibilityIdentifier("dueAdd")
        }
    }

    private func day(_ due: Due) -> Binding<Date> {
        let day = due.day, time = due.time
        return Binding { Day.date(day) ?? .now } set: { self.due = Due(day: Day.text($0), time: time) }
    }

    private func time(_ due: Due) -> Binding<Date> {
        let day = due.day, time = due.time
        return Binding { Day.date(day, time) ?? .now } set: { self.due = Due(day: day, time: Day.time($0)) }
    }

    private func reminds(_ due: Due) -> Binding<Bool> {
        let day = due.day, isOn = due.time != nil
        return Binding { isOn } set: { self.due = Due(day: day, time: $0 ? firstTime(day) : nil) }
    }

    private func isPast(_ due: Due) -> Bool { Day.date(due.day, due.time).map { $0 <= .now } ?? false }

    /// 9:00, or the next full hour if that is already over today.
    private func firstTime(_ day: String) -> String {
        let hour = Day.minute(.now) / 60 + 1
        if day != Day.text(.now) || hour <= 9 { return "09:00" }
        return hour > 23 ? "23:59" : String(format: "%02d:00", hour)
    }
}
