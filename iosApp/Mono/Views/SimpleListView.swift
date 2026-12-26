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
    @State private var showsDone = false

    private var list: [Column] { model.simpleColumns(settings) }

    private var modelRows: [Row] {
        func tasks(_ column: Column) -> [Row] { model.state.column(c: column).filter(model.isShown).map { .task($0, column) } }
        let later = settings.simpleLater ? tasks(.someday) : []
        return list.flatMap(tasks) + (settings.simpleLater && (model.filter == .all || !later.isEmpty) ? [.someday] + later : [])
    }

    var body: some View {
        NavigationStack {
            List {
                FilterNote(isEmpty: rows.isEmpty)
                if model.filter == .all && list.allSatisfy({ model.state.column(c: $0).isEmpty }) {
                    Text("No tasks yet. Add the first one with +.").foregroundStyle(t.muted).listRowBackground(Color.clear).listRowSeparator(.hidden)
                }
                ForEach(rows, id: \.self) { row in
                    switch row {
                    case .someday: heading.moveDisabled(model.filter != .all)   // can be moved, so that a task can take its place (see BoardView)
                    case .task(let text, let column):
                        let isLater = settings.simpleLater && column == .someday
                        TaskRow(text: text, column: column, columns: isLater ? [.someday] : list, targets: targets(isLater)) { editing = TaskRef(id: text) }
                            .listRowBackground(card(row, isLater))
                            .moveDisabled(model.filter != .all)
                    }
                }
                .onMove(perform: drop)
                if settings.simpleDone && !model.state.history.isEmpty { DoneLink() }
            }
            .listStyle(.plain)
            .themedList(t)
            .modifier(TabSwipe(from: .board))
            .modifier(PlusButton(title: "New task", id: "newTask") { adding = true })
            .navigationTitle("Tasks")
            .navigationDestination(isPresented: $showsDone) { DoneListView() }
            .toolbar {
                OptionsMenu(id: "listMenu") {
                    SortAndFilter(columns: list, asOne: true)
                    Menu("View", systemImage: "eye") { ListOptions().pickerStyle(.menu) }
                    Button("Completed tasks", systemImage: "checkmark.circle") { showsDone = true }.accessibilityIdentifier("openDone")
                    UndoButton()
                }
            }
        }
        .onChange(of: model.state, initial: true) { rows = modelRows }
        .onChange(of: model.filter) { rows = modelRows }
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

    private func card(_ row: Row, _ isLater: Bool) -> Card {
        let at = rows.firstIndex(of: row) ?? 0
        return Card(look: isLater ? .outline : .plain, isFirst: at == 0 || rows[at - 1] == .someday, isLast: at == rows.count - 1 || rows[at + 1] == .someday)
    }

    private var heading: some View {
        Text(Column.someday.title)
            .font(.title3.weight(.semibold))
            .foregroundStyle(t.muted)
            .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
            .padding(.top, 12)
            .accessibilityAddTraits(.isHeader)
            .listRowInsets(EdgeInsets(top: 0, leading: Card.margin + 4, bottom: 0, trailing: Card.margin))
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
            await Drop.settled()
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
