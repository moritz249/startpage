import MonoCore
import SwiftUI

/// The simple mode: only one list of tasks. Now and Next stay what they are (also for the other devices), they are just drawn as
/// one; so is Someday, unless it is switched on as a section of its own.
struct SimpleListView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @State private var adding = false
    @State private var editing: TaskRef?

    private enum Row: Hashable {
        case task(String, Column)
        case someday
    }

    /// As on the board: a dropped row moves here first and in the model afterwards.
    @State private var rows: [Row] = []

    private var list: [Column] { model.simpleColumns(settings) }

    private var modelRows: [Row] {
        func tasks(_ column: Column) -> [Row] { model.state.column(c: column).map { .task($0, column) } }
        return list.flatMap(tasks) + (settings.simpleLater ? [.someday] + tasks(.someday) : [])
    }

    var body: some View {
        NavigationStack {
            List {
                if list.allSatisfy({ model.state.column(c: $0).isEmpty }) {
                    Text("No tasks yet.").foregroundStyle(t.muted).listRowBackground(Color.clear).listRowSeparator(.hidden)
                }
                ForEach(rows, id: \.self) { row in
                    switch row {
                    case .someday: heading   // can be moved, so that a task can take its place (see BoardView)
                    case .task(let text, let column):
                        let isLater = settings.simpleLater && column == .someday
                        TaskRow(text: text, column: column, columns: isLater ? [.someday] : list, targets: targets(isLater)) { editing = TaskRef(id: text) }
                    }
                }
                .onMove(perform: drop)
                if settings.simpleDone && !model.state.history.isEmpty { DoneLink().listRowBackground(Color.clear) }
            }
            .listStyle(.plain)
            .scrollContentBackground(.hidden)
            .background { Backdrop() }
            .navigationTitle("Tasks")
            .toolbar {
                Menu { ListOptions().pickerStyle(.menu) } label: { Image(systemName: "ellipsis") }
                    .accessibilityLabel("List options")
                    .accessibilityIdentifier("listMenu")
            }
            .safeAreaInset(edge: .bottom) {
                Button { adding = true } label: { Label("New task", systemImage: t.shapes ? "triangle.fill" : "plus") }
                    .buttonStyle(PrimaryButton())
                    .accessibilityIdentifier("newTask")
                    .padding(.horizontal, 20)
                    .padding(.bottom, 12)
            }
        }
        .onChange(of: model.state, initial: true) { rows = modelRows }
        .onChange(of: settings.simpleLater) { rows = modelRows }
        .onChange(of: model.wantsFirstTask, initial: true) { _, wanted in
            guard wanted else { return }
            model.wantsFirstTask = false
            adding = true
        }
        .sheet(isPresented: $adding) { AddTaskSheet() }
        .sheet(item: $editing) { TaskSheet(text: $0.id) }
    }

    private func targets(_ isLater: Bool) -> [Column] { !settings.simpleLater ? [] : isLater ? [.next] : [.someday] }

    private var heading: some View {
        HStack(spacing: 8) {
            Image(systemName: Column.someday.icon).foregroundStyle(t.muted).accessibilityHidden(true)
            Text(Column.someday.title).font(.headline).foregroundStyle(t.fg)
            Spacer()
        }
        .frame(minHeight: 44)
        .padding(.top, 16)
        .accessibilityAddTraits(.isHeader)
        .listRowBackground(Color.clear)
        .listRowSeparator(.hidden)
    }

    private func drop(from: IndexSet, to: Int) {
        guard let source = from.first else { return }
        let row = rows[source]
        rows.move(fromOffsets: from, toOffset: to)
        guard case .task(let text, let column) = row else {
            Task { withAnimation { rows = modelRows } }
            return
        }
        let border = rows.firstIndex(of: .someday) ?? rows.count
        let new = rows.firstIndex(of: .task(text, column)) ?? 0
        let order = rows.prefix(border).compactMap { row -> String? in if case .task(let text, _) = row { text } else { nil } }
        Task {   // see BoardView.drop
            let wasLater = settings.simpleLater && column == .someday
            if new > border {
                model.move(text, to: .someday, index: new - border - 1)
            } else if wasLater {
                // From Someday into the list: behind the tasks in Now it belongs to Next, otherwise Now takes it
                let now = model.state.now.count
                if new < now { model.move(text, to: .now, index: new) } else { model.move(text, to: .next, index: new - now) }
            } else {
                model.arrange(list, order)
            }
            rows = modelRows
        }
    }
}
