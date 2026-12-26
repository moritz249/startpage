import MonoCore
import SwiftUI

/// Cancel in a sheet. If something would be lost, it asks first; the sheet then can't be pulled down either (`interactiveDismissDisabled`).
struct CancelButton: View {
    let question: LocalizedStringKey
    let asks: Bool
    var discard: () -> Void = {}
    @Environment(\.dismiss) private var dismiss
    @State private var isAsking = false

    var body: some View {
        Button("Cancel") { if asks { isAsking = true } else { close() } }
            .confirmationDialog(question, isPresented: $isAsking, titleVisibility: .visible) {
                Button("Discard", role: .destructive, action: close)
                Button("Keep editing", role: .cancel) {}
            }
    }

    private func close() {
        discard()
        dismiss()
    }
}

/// New task: type, Return adds it. A date in the text (“tomorrow 3pm”) is recognised. Suggests tasks that were done before.
struct AddTaskSheet: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss
    @FocusState private var focused: Bool
    @State private var text: String
    @State private var note: String
    @State private var problem: String?
    @State private var icon: String?
    @State private var color: TaskColor?
    @State private var due: Due?
    /// The date found in the text was taken away with a tap, so this task gets none from its text.
    @State private var skipFound = false

    init(text: String = "", note: String = "") {
        _text = State(initialValue: text)
        _note = State(initialValue: note)
    }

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
                    TextField("Note", text: $note, axis: .vertical).lineLimit(1...6).accessibilityIdentifier("newTaskNote")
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
            .toolbar { ToolbarItem(placement: .cancellationAction) { CancelButton(question: "Discard this task?", asks: hasText) } }
        }
        .interactiveDismissDisabled(hasText)
        // Full height: a lower sheet would grow with the keyboard and move the buttons under the finger
        .onAppear {
            focused = true
            model.isAddingTask = true
        }
        .onDisappear { model.isAddingTask = false }
    }

    private var empty: Bool { text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty }
    private var hasText: Bool { !empty || !note.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty }

    private func add(asFocus: Bool = false) {
        guard !empty else { return }
        let found = self.found   // read again: midnight or the time may have passed while typing
        let new = found?.text ?? text, due = due ?? found?.due
        problem = settings.simple
            ? model.addSimple(new, onTop: settings.simpleOnTop, note: note, icon: icon, due: due, color: color)
            : model.add(new, asFocus: asFocus, note: note, icon: icon, due: due, color: color)
        if problem == nil { dismiss() }
    }
}

/// Everything about one task: name, note, due date, icon, colour, section, complete, delete. Only what is saved changes the task:
/// with Save or by pulling the sheet down. Cancel leaves everything as it was.
struct TaskSheet: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss
    @State private var key: String
    @State private var name: String
    @State private var new = Details()
    /// As it was when the sheet opened; nil until then.
    @State private var before: Details?
    @State private var problem: String?
    /// Saved, cancelled, or the task is gone: closing the sheet saves nothing more.
    @State private var finished = false

    private struct Details: Equatable {
        var note = ""
        var due: Due?
        var icon: String?
        var color: TaskColor?
        var column = Column.next
    }

    init(text: String) {
        _key = State(initialValue: text)
        _name = State(initialValue: text)
    }

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    TextField("Task", text: $name, axis: .vertical)
                        .font(.title3.weight(.semibold))
                        .onChange(of: name) { problem = nil }
                        .accessibilityIdentifier("taskName")
                    TextField("Note", text: $new.note, axis: .vertical)
                        .lineLimit(3...10)
                        .accessibilityIdentifier("taskNote")
                } footer: {
                    if let problem { Text(problem).foregroundStyle(t.danger) }
                }
                .listRowBackground(t.panel)
                Section {
                    DueRows(due: $new.due)
                }
                .listRowBackground(t.panel)
                Section("Icon and color") {
                    IconRow(icon: $new.icon, color: new.color)
                    ColorRow(selected: new.color) { new.color = $0 }
                }
                .listRowBackground(t.panel)
                Section {
                    if !settings.simple {
                        Picker("Section", selection: $new.column) {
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
                ToolbarItem(placement: .cancellationAction) {
                    CancelButton(question: "Discard the changes?", asks: isChanged) { finished = true }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save") { if save() { dismiss() } }.accessibilityIdentifier("saveTask")
                }
            }
        }
        .onAppear {
            guard before == nil else { return }
            new = Details(
                note: model.state.notes[key] ?? "", due: model.due(key), icon: model.icon(key), color: model.state.colors[key], column: model.state.columnOf(text: key) ?? .next
            )
            before = new
        }
        .onDisappear { _ = save(closing: true) }   // pulled down: keep what was changed
        .onChange(of: model.state) { _, new in   // completed, deleted or renamed on another device
            if new.columnOf(text: key) == nil {
                finished = true
                dismiss()
            }
        }
    }

    private var sections: [Column] { settings.somedayOn || before?.column == .someday ? Column.all : [.now, .next] }

    private var cleanName: String { name.split(whereSeparator: \.isWhitespace).joined(separator: " ") }
    private var isChanged: Bool { cleanName != key || (before != nil && new != before) }

    /// Returns false if the new name was refused (another task already has it). If the sheet is `closing`, the rest is saved anyway.
    private func save(closing: Bool = false) -> Bool {
        guard !finished, let before else { return true }
        let old = key, name = cleanName
        if !name.isEmpty, name != old {
            key = name
            if let refused = model.rename(old, to: name) {
                key = old
                problem = refused
                if !closing { return false }
            }
        }
        if new.note != before.note { model.setNote(key, new.note) }
        if new.due != before.due { model.setDue(key, new.due) }
        if new.icon != before.icon { model.setIcon(key, new.icon) }
        if new.color != before.color { model.setColor(key, new.color) }
        if new.column != before.column { model.move(key, to: new.column) }
        finished = true
        return true
    }

    private func finish(_ action: (String) -> Void) {
        _ = save(closing: true)
        action(key)
        dismiss()
    }
}
