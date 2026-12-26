import MonoCore
import SwiftUI

/// New task: type, Return adds it. A date in the text (“tomorrow 3pm”) is recognised. Suggests tasks that were done before.
struct AddTaskSheet: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss
    @FocusState private var focused: Bool
    @State private var text: String
    @State private var problem: String?
    @State private var icon: String?
    @State private var color: TaskColor?
    @State private var due: Due?
    /// The date found in the text was taken away with a tap, so this task gets none from its text.
    @State private var skipFound = false

    init(text: String = "") { _text = State(initialValue: text) }

    /// A date picked by hand wins over one in the text.
    private var found: FoundDate? { skipFound || due != nil ? nil : model.findDate(text) }

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    TextField("What’s up?", text: $text, axis: .vertical)
                        .font(.title3)
                        .focused($focused)
                        .submitLabel(.done)
                        .onChange(of: text) { _, new in
                            problem = nil
                            if empty { skipFound = false }
                            // A field that wraps gets Return as a line break
                            if new.contains("\n") {
                                text = new.replacingOccurrences(of: "\n", with: " ").trimmingCharacters(in: .whitespaces)
                                add()
                            }
                        }
                        .accessibilityIdentifier("newTaskText")
                    if let found {
                        Button { skipFound = true } label: {
                            HStack {
                                DueLabel(due: found.due)
                                Spacer()
                                Image(systemName: "xmark").font(.footnote.weight(.semibold)).foregroundStyle(t.muted)
                            }
                            .contentShape(.rect)
                        }
                        .buttonStyle(.plain)
                        .accessibilityHint("Removes the date")
                        .accessibilityIdentifier("foundDate")
                    }
                } footer: {
                    if let problem { Text(problem).foregroundStyle(t.danger) }
                }
                .listRowBackground(t.panel)
                Section {
                    Button(settings.simple ? "Add" : "Add to Next") { add() }.accessibilityIdentifier("addToNext")
                    if !settings.simple { Button("Make it my focus") { add(asFocus: true) }.accessibilityIdentifier("addAsFocus") }
                }
                .disabled(empty)
                .listRowBackground(t.panel)
                Section {
                    if found == nil { DueRows(due: $due) }
                }
                .listRowBackground(t.panel)
                Section {
                    IconRow(icon: $icon, color: color)
                    ColorRow(selected: color) { color = $0 }
                }
                .listRowBackground(t.panel)
                let known = model.core.suggestions(query: text)
                if !known.isEmpty {
                    Section("Done before") {
                        ForEach(known, id: \.self) { task in
                            Button(task) { text = task }.foregroundStyle(t.fg)
                        }
                    }
                    .listRowBackground(t.panel)
                }
            }
            .themedList(t)
            .navigationTitle("New task")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .cancellationAction) { Button("Cancel") { dismiss() } } }
        }
        // Full height: a lower sheet would grow with the keyboard and move the buttons under the finger
        .onAppear {
            focused = true
            model.isAddingTask = true
        }
        .onDisappear { model.isAddingTask = false }
    }

    private var empty: Bool { text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty }

    private func add(asFocus: Bool = false) {
        guard !empty else { return }
        let found = self.found   // read again: midnight or the time may have passed while typing
        let new = found?.text ?? text, due = due ?? found?.due
        problem = settings.simple
            ? model.addSimple(new, onTop: settings.simpleOnTop, icon: icon, due: due, color: color)
            : model.add(new, asFocus: asFocus, icon: icon, due: due, color: color)
        if problem == nil { dismiss() }
    }
}

/// Everything about one task: name, note, due date, icon, colour, section, complete, delete. Save closes it, pulling it down saves too.
struct TaskSheet: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss
    @State private var key: String
    @State private var name: String
    @State private var note = ""
    @State private var problem: String?
    @State private var gone = false

    init(text: String) {
        _key = State(initialValue: text)
        _name = State(initialValue: text)
    }

    var body: some View {
        let state = model.state
        NavigationStack {
            Form {
                Section {
                    TextField("Task", text: $name, axis: .vertical)
                        .font(.title3.weight(.semibold))
                        .onChange(of: name) { problem = nil }
                        .accessibilityIdentifier("taskName")
                    TextField("Note", text: $note, axis: .vertical)
                        .lineLimit(3...10)
                        .accessibilityIdentifier("taskNote")
                } footer: {
                    if let problem { Text(problem).foregroundStyle(t.danger) }
                }
                .listRowBackground(t.panel)
                Section {
                    DueRows(due: Binding { model.due(key) } set: { model.setDue(key, $0) })
                }
                .listRowBackground(t.panel)
                Section("Icon and color") {
                    IconRow(icon: Binding { model.icon(key) } set: { model.setIcon(key, $0) }, color: state.colors[key])
                    ColorRow(selected: state.colors[key]) { model.setColor(key, $0) }
                }
                .listRowBackground(t.panel)
                Section {
                    if !settings.simple {
                        Picker("Section", selection: section) {
                            ForEach(sections, id: \.self) { Text($0.title).tag($0) }
                        }
                    }
                    let minutes = model.core.spentMs(text: key, now: Date.now.ms) / 60000
                    if minutes > 0 { LabeledContent("Focus time", value: "\(minutes) min") }
                }
                .listRowBackground(t.panel)
                Section {
                    Button("Complete") { finish { settings.simple ? model.completeSimple($0) : model.complete($0) } }
                    Button("Delete task", role: .destructive) { finish { model.remove($0) } }.foregroundStyle(t.danger)
                }
                .listRowBackground(t.panel)
            }
            .themedList(t)
            .navigationTitle("Edit task")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save") { if save() { dismiss() } }.accessibilityIdentifier("saveTask")
                }
            }
        }
        .onAppear { note = model.state.notes[key] ?? "" }
        .onDisappear { _ = save() }   // pulled down: keep what was typed
        .onChange(of: model.state) { _, new in   // completed, deleted or renamed on another device
            if new.columnOf(text: key) == nil {
                gone = true
                dismiss()
            }
        }
    }

    private var sections: [Column] { settings.somedayOn || model.state.columnOf(text: key) == .someday ? Column.all : [.now, .next] }

    private var section: Binding<Column> {
        Binding { model.state.columnOf(text: key) ?? .next } set: { model.move(key, to: $0) }
    }

    /// Returns false if the new name was refused (another task already has it).
    private func save() -> Bool {
        guard !gone else { return true }
        if note != model.state.notes[key] ?? "" { model.setNote(key, note) }
        let new = name.split(whereSeparator: \.isWhitespace).joined(separator: " ")
        guard !new.isEmpty, new != key else { return true }
        let old = key
        key = new
        if let refused = model.rename(old, to: new) {
            key = old
            problem = refused
            return false
        }
        return true
    }

    private func finish(_ action: (String) -> Void) {
        _ = save()
        gone = true
        action(key)
        dismiss()
    }
}
