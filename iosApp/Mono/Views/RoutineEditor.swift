import MonoCore
import SwiftUI

/// Name, icon, schedule and steps of a routine. Everything is saved by itself; a new one without any content isn't.
struct RoutineEditor: View {
    @State var draft: RoutineDraft
    let isNew: Bool
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss
    @State private var editing: RoutineDraft.Step?
    @State private var newStep = ""
    @State private var deleted = false
    @FocusState private var field: Field?

    private enum Field { case name, trigger, step }

    var body: some View {
        Form {
            Section {
                TextField("Name, e.g. Morning", text: $draft.name).focused($field, equals: .name).accessibilityIdentifier("routineName")
                TextField("When? e.g. after getting up", text: $draft.trigger).focused($field, equals: .trigger)
            } footer: {
                Text("Everything is saved automatically.").foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
            Section {
                ForEach(draft.steps) { step in
                    Button { editing = step } label: {
                        StepLine(text: step.text, minutes: step.minutes, icon: step.icon, isOptional: step.isOptional).contentShape(.rect)
                    }
                    .buttonStyle(.plain)
                    .accessibilityHint("Edits the step")
                }
                .onMove { draft.steps.move(fromOffsets: $0, toOffset: $1) }
                .onDelete { draft.steps.remove(atOffsets: $0) }
                TextField("Add step", text: $newStep)
                    .focused($field, equals: .step)
                    .submitLabel(.next)
                    .onSubmit(addStep)
                    .accessibilityIdentifier("addStep")
            } header: {
                Text("Steps").foregroundStyle(t.muted)
            } footer: {
                Text("Tap a step for its duration. Hold and drag to sort.").foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
            .listRowSeparatorTint(t.line)
            Section {
                weekdays
                Toggle("Time", isOn: hasTime).tint(.green)
                if draft.time != nil {
                    DatePicker("Time", selection: time, displayedComponents: .hourAndMinute)
                }
            } header: {
                Text("Weekdays").foregroundStyle(t.muted)
            } footer: {
                Text("With days and a time, the routine shows at the top under “Today”, and this iPhone reminds you.").foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
            Section {
                IconRow(icon: $draft.icon, color: draft.color)
                ColorRow(selected: draft.color) { draft.color = $0 }
            } header: {
                Text("Icon and color").foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
            if draft.source != nil {
                Section { SourceRow(title: draft.source?.title, url: draft.source?.url) }.listRowBackground(t.panel)
            }
            if model.routine(draft.id) != nil {
                Section {
                    if !draft.steps.isEmpty { Button("Copy start link") { model.copyStartLink(draft.routine) } }
                    Button("Delete routine", role: .destructive) { delete() }.foregroundStyle(t.danger)
                }
                .listRowBackground(t.panel)
            }
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle(isNew ? "New routine" : "Routine")
        .navigationBarTitleDisplayMode(.inline)
        .safeAreaInset(edge: .bottom) {
            if !draft.steps.isEmpty && field == nil {
                StartRoutine(routine: draft.routine, before: save) { Label("Start routine", systemImage: "play.fill") }
                    .buttonStyle(PrimaryButton())
                    .accessibilityIdentifier("startThisRoutine")
                    .padding(.horizontal, 20)
                    .padding(.vertical, 8)
                    .background(t.page)
            }
        }
        .toolbar {
            ToolbarItemGroup(placement: .keyboard) {
                Spacer()
                Button("Done") {
                    addStep()
                    field = nil
                }
                .accessibilityIdentifier("closeKeyboard")
            }
        }
        .sheet(item: $editing) { step in
            StepSheet(step: step) { new in
                guard let index = draft.steps.firstIndex(where: { $0.id == step.id }) else { return }
                if let new { draft.steps[index] = new } else { draft.steps.remove(at: index) }
            }
        }
        // Not on every letter: each saving is also synced
        .task(id: draft) {
            try? await Task.sleep(for: .seconds(0.6))
            if !Task.isCancelled { save() }
        }
        .onDisappear {
            addStep()
            save()
        }
    }

    private func save() {
        if !deleted && !draft.isEmpty { model.save(draft.routine) }
    }

    private func addStep() {
        let text = newStep.trimmingCharacters(in: .whitespacesAndNewlines)
        newStep = ""
        guard !text.isEmpty else { return }
        draft.steps.append(.init(text: text))
        field = .step
    }

    private func delete() {
        guard let saved = model.routine(draft.id) else { return }
        deleted = true
        model.delete(saved)
        dismiss()
    }

    private var weekdays: some View {
        HStack(spacing: 4) {
            ForEach(Day.weekdays, id: \.day) { day, name in
                let isOn = draft.days.contains(day)
                Button { draft.days.formSymmetricDifference([day]) } label: {
                    Text(name)
                        .font(.footnote.weight(.medium))
                        .lineLimit(1)
                        .minimumScaleFactor(0.6)
                        .frame(maxWidth: .infinity, minHeight: 44)
                        .foregroundStyle(isOn ? t.bg : t.fg)
                        .background(isOn ? t.fg : t.button, in: .rect(cornerRadius: 10))
                }
                .buttonStyle(.plain)
                .accessibilityAddTraits(isOn ? .isSelected : [])
            }
        }
    }

    private var hasTime: Binding<Bool> {
        Binding { draft.time != nil } set: { draft.time = $0 ? "08:00" : nil }
    }

    private var time: Binding<Date> {
        Binding { Day.date(Day.text(.now), draft.time) ?? .now } set: { draft.time = Day.time($0) }
    }
}

/// One step: text, minutes, icon, and whether the short version leaves it out.
private struct StepSheet: View {
    @State private var step: RoutineDraft.Step
    private let before: RoutineDraft.Step
    /// nil: remove the step.
    private let done: (RoutineDraft.Step?) -> Void
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss

    init(step: RoutineDraft.Step, done: @escaping (RoutineDraft.Step?) -> Void) {
        _step = State(initialValue: step)
        before = step
        self.done = done
    }

    private var trimmed: String { step.text.trimmingCharacters(in: .whitespacesAndNewlines) }

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    TextField("Step", text: $step.text, axis: .vertical).lineLimit(1...3).accessibilityIdentifier("stepText")
                    Picker("Minutes", selection: $step.minutes) {
                        Text("no timer").tag(0)
                        ForEach(1...Int(Routines.shared.MAX_MINUTES), id: \.self) { Text("\($0) min").tag($0) }
                    }
                    .pickerStyle(.wheel)
                    .frame(height: 140)
                    .accessibilityIdentifier("stepMinutes")
                }
                .listRowBackground(t.panel)
                Section {
                    IconRow(icon: $step.icon)
                    Toggle("Optional", isOn: $step.isOptional).tint(.green)
                } footer: {
                    Text("Optional steps are left out in the short version.").foregroundStyle(t.muted)
                }
                .listRowBackground(t.panel)
                Section {
                    Button("Remove step", role: .destructive) {
                        done(nil)
                        dismiss()
                    }
                    .foregroundStyle(t.danger)
                }
                .listRowBackground(t.panel)
            }
            .foregroundStyle(t.fg)
            .themedList(t)
            .navigationTitle("Step")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) { CancelButton(question: "Discard the changes?", asks: step != before) }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save") {
                        step.text = trimmed
                        done(step)
                        dismiss()
                    }
                    .disabled(trimmed.isEmpty)
                    .accessibilityIdentifier("saveStep")
                }
            }
        }
        .interactiveDismissDisabled(step != before)
        .presentationDetents([.medium, .large])
    }
}
