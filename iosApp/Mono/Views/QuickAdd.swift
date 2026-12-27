import MonoCore
import SwiftUI

/// Only a field with the keyboard open, and one for a note below it: what “New task” on the Lock Screen and in Control Center opens. Return adds the task and closes it.
struct QuickAdd: View {
    let close: () -> Void
    /// Goes on in the full sheet with what was typed.
    let more: (_ text: String, _ note: String) -> Void
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.scenePhase) private var phase
    @FocusState private var focused: Bool
    /// Writing the note: the keyboard then stays there.
    @State private var isInNote = false
    @State private var text = ""
    @State private var note = ""
    @State private var problem: String?

    var body: some View {
        let isEmpty = text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
        VStack(alignment: .leading, spacing: 16) {
            HStack {
                Button(action: close) { Text("Cancel").frame(minHeight: 44).contentShape(.rect) }
                    .accessibilityIdentifier("quickCancel")
                Spacer()
                Button { more(text, note) } label: { Text("More options").frame(minHeight: 44).contentShape(.rect) }
                    .accessibilityIdentifier("quickMore")
            }
            .font(.subheadline)
            .foregroundStyle(t.muted)
            HStack(spacing: 12) {
                TextField("New task", text: $text)
                    .font(.title2.weight(.semibold))
                    .focused($focused)
                    .submitLabel(.done)
                    .onSubmit(add)
                    .onChange(of: focused) { _, now in if now { isInNote = false } }
                    .onChange(of: text) { problem = nil }
                    .accessibilityIdentifier("quickText")
                Button(action: add) {
                    Image(systemName: "arrow.up").font(.headline).foregroundStyle(t.stepFg).frame(width: 44, height: 44).background(t.step, in: .circle)
                }
                .disabled(isEmpty)
                .opacity(isEmpty ? 0.35 : 1)
                .accessibilityLabel("Add")
                .accessibilityIdentifier("quickAdd")
            }
            if let problem {
                Text(problem).font(.subheadline).foregroundStyle(t.danger)
            } else if let found = model.findDate(text) {
                DueLabel(due: found.due).font(.subheadline)
            }
            // Return makes a new line here; the button above adds the task
            NoteField(note: $note, id: "quickNote", minHeight: 44) { isInNote = true }
            Spacer(minLength: 0)
        }
        .buttonStyle(.plain)
        .foregroundStyle(t.fg)
        .padding(.horizontal, 20)
        .padding(.top, 8)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(t.bg.ignoresSafeArea())
        .accessibilityAddTraits(.isModal)
        .task(id: phase) { await openKeyboard() }
    }

    /// iOS ignores the wish for the keyboard while Mono is still starting or the iPhone is being unlocked, so it is asked again.
    private func openKeyboard() async {
        guard phase == .active else { return }
        for _ in 1...20 where !focused && !isInNote {
            focused = true
            try? await Task.sleep(for: .milliseconds(100))
            if Task.isCancelled { return }
        }
    }

    private func add() {
        guard !text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else { return close() }
        let found = model.findDate(text), new = found?.text ?? text
        problem = settings.simple
            ? model.addSimple(new, onTop: settings.simpleOnTop, note: note, icon: nil, due: found?.due, color: nil)
            : model.add(new, note: note, due: found?.due)
        if problem == nil {
            model.notice = .init(text: String(localized: "“\(new)” added"))
            close()
        } else {
            focused = true
        }
    }
}
