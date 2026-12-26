import MonoCore
import SwiftUI

/// When a task is due, small next to or below it: red once it is over, strong today.
struct DueLabel: View {
    let due: Due
    @Environment(\.theme) private var t

    var body: some View {
        let today = Day.text(.now), over = due.day < today
        let text = Day.title(due.day) + (due.time.map { ", " + Day.clock($0) } ?? "")
        // No `Label`: in a list iOS puts a wide gap between its icon and its text
        HStack(spacing: 8) {
            Image(systemName: due.time == nil ? "calendar" : "bell")
            Text(text)
        }
        .fontWeight(over || due.day == today ? .semibold : .regular)
        .foregroundStyle(over ? t.danger : due.day == today ? t.fg : t.muted)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(over ? "Overdue: \(text)" : "Due: \(text)")
    }
}

/// The rows of a form for the due date: one tap for the usual days, a calendar for the others, then a reminder time.
struct DueRows: View {
    @Binding var due: Due?
    @Environment(\.theme) private var t
    @ScaledMetric private var chipWidth = 120.0
    @State private var picking = false

    /// The days with a button of their own.
    private enum Usual: Int, CaseIterable {
        case today = 0, tomorrow = 1, nextWeek = 7

        var day: String { Day.text(Day.adding(rawValue, to: .now)) }
        var title: LocalizedStringKey { self == .today ? "Today" : self == .tomorrow ? "Tomorrow" : "In a week" }
    }

    var body: some View {
        // A day without a button of its own
        let other = due.flatMap { due in Usual.allCases.contains { $0.day == due.day } ? nil : due.day }
        VStack(alignment: .leading, spacing: 8) {
            Text("Due date")
            LazyVGrid(columns: [GridItem(.adaptive(minimum: chipWidth), spacing: 8)], spacing: 8) {
                ForEach(Usual.allCases, id: \.self) { usual in
                    chip(Text(usual.title), isOn: !picking && due?.day == usual.day) {
                        picking = false
                        due = Due(day: usual.day, time: due?.time)
                    }
                    .accessibilityIdentifier("due-\(usual.rawValue)")
                }
                chip(other.map { Text(Day.title($0)) } ?? Text("Pick a date"), isOn: picking || other != nil) {
                    if due == nil { due = Due(day: Day.text(.now), time: nil) }
                    picking.toggle()
                }
                .accessibilityIdentifier("duePick")
            }
        }
        .padding(.vertical, 4)
        if let due {
            if picking {
                DatePicker("Due on", selection: day(due), displayedComponents: .date)
                    .datePickerStyle(.graphical)
                    .accessibilityIdentifier("dueDay")
            }
            Toggle("Reminder", isOn: reminds(due)).tint(.green).accessibilityIdentifier("dueReminder")
            if due.time != nil {
                DatePicker("Time", selection: time(due), displayedComponents: .hourAndMinute)
                if isPast(due) {
                    Text("This time is already over, there will be no reminder.").font(.footnote).foregroundStyle(t.muted)
                }
            }
            Button("Remove date") {
                picking = false
                self.due = nil
            }
            .accessibilityIdentifier("dueRemove")
        }
    }

    private func chip(_ title: Text, isOn: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            title
                .font(.subheadline.weight(.medium))
                .lineLimit(1)
                .minimumScaleFactor(0.7)
                .padding(.horizontal, 8)
                .frame(maxWidth: .infinity, minHeight: 44)
                .foregroundStyle(isOn ? t.bg : t.fg)
                .background(isOn ? t.fg : t.button, in: .rect(cornerRadius: 12))
                .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(isOn ? .isSelected : [])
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
