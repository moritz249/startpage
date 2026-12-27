import MonoCore
import SwiftUI

// The options of each screen: once as a page in the settings, once in the menu ⋯ at the top of the screen itself.

/// ⋯ at the top right of a screen.
struct OptionsMenu<Content: View>: View {
    let id: String
    @ViewBuilder let content: Content

    var body: some View {
        Menu { content } label: { Image(systemName: "ellipsis") }
            .accessibilityLabel("Options")
            .accessibilityIdentifier(id)
    }
}

/// Takes back the last change, also after its notice is gone. For the menus ⋯; without anything to take back it isn't there.
struct UndoButton: View {
    @Environment(AppModel.self) private var model

    var body: some View {
        if let last = model.undoable {
            // Not a section: iOS leaves out the identifier of a button that is alone in one
            Divider()
            Button { model.undo() } label: {
                Text(last.actionTitle ?? String(localized: "Undo"))
                Text(last.text)
                Image(systemName: "arrow.uturn.backward")
            }
            .accessibilityIdentifier("undoLast")
        }
    }
}

/// The simple list.
struct ListOptions: View {
    @Environment(DeviceSettings.self) private var settings

    var body: some View {
        @Bindable var settings = settings
        RowOptions()
        Toggle("Show Someday", isOn: $settings.simpleLater).tint(.green).accessibilityIdentifier("simpleLater")
        Toggle("Show completed tasks", isOn: $settings.simpleDone).tint(.green)
        Picker("New tasks", selection: $settings.simpleOnTop) {
            Text("Top").tag(true)
            Text("Bottom").tag(false)
        }
        Picker("Size", selection: $settings.simpleLarge) {
            Text("Normal").tag(false)
            Text("Large").tag(true)
        }
    }
}

struct BoardOptions: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings

    var body: some View {
        RowOptions()
        Toggle("Show Someday", isOn: Binding { settings.somedayOn } set: { on in
            settings.somedayOn = on
            if !on { model.emptySomeday() }
        })
        .tint(.green)
        .accessibilityIdentifier("somedayOn")
        Toggle("Show completed tasks", isOn: Binding { settings.boardDone } set: { settings.boardDone = $0 }).tint(.green).accessibilityIdentifier("boardDone")
    }
}

/// What stands in the row of a task.
private struct RowOptions: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings

    var body: some View {
        @Bindable var settings = settings
        let isOff = model.icons(settings).isOff
        Toggle("Show circle to complete", isOn: $settings.rowCircle).tint(.green).accessibilityIdentifier("rowCircle")
        Toggle("Show icons", isOn: Binding { !isOff } set: { model.setIcons(settings, off: !$0) }).tint(.green)
        Toggle("Show note", isOn: $settings.rowNotes).tint(.green).accessibilityIdentifier("rowNotes")
        Toggle("Show date", isOn: $settings.rowDue).tint(.green).accessibilityIdentifier("rowDue")
    }
}

/// What Start shows around the one task.
struct FocusOptions: View {
    @Environment(DeviceSettings.self) private var settings

    var body: some View {
        @Bindable var settings = settings
        Toggle("Focus timer", isOn: $settings.timerOn).tint(.green).accessibilityIdentifier("timerOn")
        Toggle("Show “Done”", isOn: $settings.startDone).tint(.green).accessibilityIdentifier("startDone")
        Toggle("Show note", isOn: $settings.startNote).tint(.green).accessibilityIdentifier("startNote")
        Toggle("Show date", isOn: $settings.startDue).tint(.green).accessibilityIdentifier("startDue")
        Toggle("Show the next task", isOn: $settings.upNext).tint(.green).accessibilityIdentifier("upNext")
    }
}

/// A running routine.
struct RunOptions: View {
    @Environment(DeviceSettings.self) private var settings

    var body: some View {
        @Bindable var settings = settings
        Toggle("Timer", isOn: $settings.runTimer).tint(.green).accessibilityIdentifier("runTimer")
        Toggle("Show the next step", isOn: $settings.runNext).tint(.green).accessibilityIdentifier("runNext")
        Toggle("Read steps aloud", isOn: $settings.readSteps).tint(.green)
    }
}

/// Size of the step in a running routine.
struct RunSize: View {
    @Environment(DeviceSettings.self) private var settings

    var body: some View {
        @Bindable var settings = settings
        Slider(value: $settings.runScale, in: DeviceSettings.taskScales, step: 0.05) {
            Text("Text size")
        } minimumValueLabel: {
            Text(verbatim: "A").font(.footnote)
        } maximumValueLabel: {
            Text(verbatim: "A").font(.title2)
        }
        .accessibilityIdentifier("runSize")
    }
}

/// Sorting and the filter by due date, for the menus of the lists.
struct SortAndFilter: View {
    let columns: [Column]
    /// The sections are drawn as one list.
    let asOne: Bool
    @Environment(AppModel.self) private var model

    var body: some View {
        @Bindable var model = model
        Section("Sort") {
            Button("By date", systemImage: "calendar") { model.sort(columns, by: .due, asOne: asOne) }.accessibilityIdentifier("sortDue")
            Button("By name", systemImage: "textformat") { model.sort(columns, by: .name, asOne: asOne) }.accessibilityIdentifier("sortName")
        }
        Picker("Show", selection: $model.filter) {
            ForEach(AppModel.Filter.allCases, id: \.self) { Text($0.title).tag($0) }
        }
        .pickerStyle(.inline)
    }
}

extension AppModel.Filter {
    var title: LocalizedStringKey {
        switch self {
        case .all: "All tasks"
        case .today: "Due today"
        case .week: "Due this week"
        }
    }
}

/// Above a filtered list, so that no task seems lost.
struct FilterNote: View {
    let isEmpty: Bool
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t

    var body: some View {
        if model.filter != .all {
            VStack(alignment: .leading, spacing: 4) {
                Button { model.filter = .all } label: {
                    HStack(spacing: 8) {
                        Image(systemName: "line.3.horizontal.decrease").accessibilityHidden(true)
                        Text(model.filter.title)
                        Image(systemName: "xmark").font(.footnote.weight(.semibold)).accessibilityHidden(true)
                    }
                    .font(.subheadline.weight(.medium))
                    .foregroundStyle(t.bg)
                    .padding(.horizontal, 14)
                    .frame(minHeight: 36)
                    .background(t.fg, in: Capsule())
                    .frame(minHeight: 44)
                    .contentShape(.rect)
                }
                .buttonStyle(.plain)
                .accessibilityHint("Shows all tasks again")
                .accessibilityIdentifier("filterOff")
                if isEmpty { Text("Nothing is due.").foregroundStyle(t.muted) }
            }
            .listRowInsets(EdgeInsets(top: 0, leading: Card.margin, bottom: 8, trailing: Card.margin))
            .listRowBackground(Color.clear)
            .listRowSeparator(.hidden)
        }
    }
}

/// + at the bottom right, over the list; the last row can still be scrolled above it.
struct PlusButton: ViewModifier {
    let title: LocalizedStringKey
    let id: String
    var isOn = true
    let action: () -> Void
    @Environment(\.theme) private var t

    func body(content: Content) -> some View {
        content.safeAreaInset(edge: .bottom, spacing: 0) {
            if isOn {
                HStack {
                    Spacer(minLength: 0)
                    Button(action: action) {
                        Image(systemName: t.shapes ? "triangle.fill" : "plus")
                            .font(.system(size: 24, weight: .medium))
                            .foregroundStyle(t.stepFg)
                            .frame(width: 58, height: 58)
                            .background(t.step, in: .circle)
                            .shadow(color: .black.opacity(0.2), radius: 8, y: 3)
                            .contentShape(.circle)
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(title)
                    .accessibilityIdentifier(id)
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 12)
            }
        }
    }
}
