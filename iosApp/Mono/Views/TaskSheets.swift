import MonoCore
import SwiftUI

/// New task: type, Return adds it. Suggests tasks that were done before.
struct AddTaskSheet: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss
    @FocusState private var focused: Bool
    @State private var text = ""
    @State private var problem: String?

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
                            // A field that wraps gets Return as a line break
                            if new.contains("\n") {
                                text = new.replacingOccurrences(of: "\n", with: " ").trimmingCharacters(in: .whitespaces)
                                add()
                            }
                        }
                        .accessibilityIdentifier("newTaskText")
                } footer: {
                    if let problem { Text(problem).foregroundStyle(t.danger) }
                }
                .listRowBackground(t.panel)
                Section {
                    Button("Add to Next") { add() }.accessibilityIdentifier("addToNext")
                    Button("Make it my focus") { add(asFocus: true) }.accessibilityIdentifier("addAsFocus")
                }
                .disabled(empty)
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
        .presentationDetents([.medium, .large])
        .onAppear { focused = true }
    }

    private var empty: Bool { text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty }

    private func add(asFocus: Bool = false) {
        guard !empty else { return }
        problem = model.add(text, asFocus: asFocus)
        if problem == nil { dismiss() }
    }
}

/// Everything about one task: name, note, colour, section, complete, delete. Done saves, and so does closing.
struct TaskSheet: View {
    @Environment(AppModel.self) private var model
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
                Section("Color") {
                    colors(state.colors[key])
                }
                .listRowBackground(t.panel)
                Section {
                    Picker("Section", selection: section) {
                        ForEach(Column.all, id: \.self) { Text($0.title).tag($0) }
                    }
                    let minutes = model.core.spentMs(text: key, now: Date.now.ms) / 60000
                    if minutes > 0 { LabeledContent("Focus time", value: "\(minutes) min") }
                }
                .listRowBackground(t.panel)
                Section {
                    Button("Complete") { finish { model.complete($0) } }
                    Button("Delete task", role: .destructive) { finish { model.remove($0) } }.foregroundStyle(t.danger)
                }
                .listRowBackground(t.panel)
            }
            .themedList(t)
            .navigationTitle("Edit task")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Done") { if save() { dismiss() } }.accessibilityIdentifier("saveTask")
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

    private var section: Binding<Column> {
        Binding { model.state.columnOf(text: key) ?? .next } set: { model.move(key, to: $0) }
    }

    private func colors(_ selected: TaskColor?) -> some View {
        HStack(spacing: 0) {
            ForEach([TaskColor?.none] + TaskColor.all, id: \.self) { color in
                Button { model.setColor(key, color) } label: {
                    ZStack {
                        if let color { Circle().fill(color.color) } else { Circle().strokeBorder(t.muted, lineWidth: 1.5) }
                        if selected == color {
                            Image(systemName: "checkmark").font(.footnote.weight(.bold)).foregroundStyle(color == nil ? t.fg : .white)
                        }
                    }
                    .frame(width: 30, height: 30)
                    .frame(maxWidth: .infinity, minHeight: 44)
                    .contentShape(.rect)
                }
                .buttonStyle(.plain)
                .accessibilityLabel(color?.title ?? "No color")
                .accessibilityAddTraits(selected == color ? .isSelected : [])
            }
        }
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
