import MonoCore
import SwiftUI

/// Board: Now, Next and Someday in one list. Hold and drag to sort a task or put it into another section.
struct BoardView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @State private var adding = false
    @State private var editing: TaskRef?

    /// Headings and tasks are rows of one list, because iOS only lets rows be dragged within the same `ForEach`.
    private enum Row: Hashable {
        case heading(Column)
        case task(String, Column)
        case empty(Column)
    }

    /// Kept in the view's own state, so that a dropped row can move here first and in the model afterwards (see `drop`).
    @State private var rows: [Row] = []

    /// Someday can be switched off. It still shows if another device put something in.
    private var columns: [Column] {
        settings.somedayOn || !model.state.later.isEmpty ? Column.all : [.now, .next]
    }

    private var modelRows: [Row] {
        columns.flatMap { column -> [Row] in
            if column == .someday && !settings.somedayOpen { return [.heading(column)] }
            let tasks = model.state.column(c: column)
            return [.heading(column)] + (tasks.isEmpty ? [.empty(column)] : tasks.map { .task($0, column) })
        }
    }

    var body: some View {
        NavigationStack {
            List {
                ForEach(rows, id: \.self) { row in
                    switch row {
                    // iOS puts nothing in the place of a row that can't be moved. So only the first heading is fixed: every section
                    // can also be reached when it is empty, and at its end. A heading that was dragged goes back (see `drop`).
                    case .heading(let column): heading(column).moveDisabled(column == .now)
                    case .empty(let column): empty(column)
                    case .task(let text, let column):
                        TaskRow(text: text, column: column, columns: [column], targets: columns.filter { $0 != column }) { editing = TaskRef(id: text) }
                    }
                }
                .onMove(perform: drop)
                DoneLink().listRowBackground(t.page)
            }
            .listStyle(.plain)
            .themedList(t)
            .navigationTitle("Board")
            .toolbar {
                Button { adding = true } label: { Label("New task", systemImage: t.shapes ? "triangle.fill" : "plus") }
                    .accessibilityIdentifier("newTaskBoard")
            }
        }
        .onChange(of: model.state, initial: true) { rows = modelRows }
        .onChange(of: settings.somedayOpen) { rows = modelRows }
        .onChange(of: settings.somedayOn) { rows = modelRows }
        .sheet(isPresented: $adding) { AddTaskSheet() }
        .sheet(item: $editing) { TaskSheet(text: $0.id) }
    }

    private func heading(_ column: Column) -> some View {
        let count = model.state.column(c: column).count
        return HStack(spacing: 8) {
            Image(systemName: column.icon).foregroundStyle(t.muted).accessibilityHidden(true)
            Text(column.title).font(.headline)
            Text(verbatim: column == .now ? "\(count)/3" : "\(count)").font(.subheadline.monospacedDigit()).foregroundStyle(t.muted)
            Spacer()
            if column == .next && count > 1 {
                Menu {
                    Button("Clear Next", systemImage: "trash", role: .destructive) { model.clearNext() }
                } label: {
                    Image(systemName: "ellipsis").frame(width: 44, height: 44).contentShape(.rect)
                }
                .foregroundStyle(t.muted)
                .accessibilityLabel("More")
            }
            if column == .someday {
                Button { settings.somedayOpen.toggle() } label: {
                    Image(systemName: settings.somedayOpen ? "chevron.down" : "chevron.right")
                        .font(.footnote.weight(.semibold)).frame(width: 44, height: 44).contentShape(.rect)
                }
                .buttonStyle(.plain)
                .foregroundStyle(t.muted)
                .accessibilityLabel(settings.somedayOpen ? "Hide the tasks in Someday" : "Show the tasks in Someday")
                .accessibilityIdentifier("foldSomeday")
            }
        }
        .foregroundStyle(t.fg)
        .frame(minHeight: 44)
        .padding(.top, column == .now ? 0 : 16)
        .accessibilityAddTraits(.isHeader)
        .listRowBackground(t.page)
        .listRowSeparator(.hidden)
    }

    private func empty(_ column: Column) -> some View {
        Text(column == .now ? "Drag a task here to start with it." : column == .next ? "New tasks land here." : "For anything that can wait.")
            .font(.subheadline)
            .foregroundStyle(t.muted)
            .listRowBackground(t.panel)
            .listRowSeparatorTint(t.line)
    }

    /// Turns a position in the whole list into a section and a position within it.
    private func drop(from: IndexSet, to: Int) {
        guard let source = from.first else { return }
        guard case .task(let text, _) = rows[source] else {
            rows.move(fromOffsets: from, toOffset: to)
            Task { withAnimation { rows = modelRows } }
            return
        }
        var column = Column.now
        var index = 0
        for (i, row) in rows.prefix(to).enumerated() where i != source {
            switch row {
            case .heading(let c): column = c; index = 0
            case .task: index += 1
            case .empty: break
            }
        }
        // First exactly the move the list has already shown, and the model only after this update. If both change at once,
        // the list can draw the old rows in between and apply the move a second time.
        rows.move(fromOffsets: from, toOffset: to)
        Task {
            model.move(text, to: column, index: index)
            rows = modelRows
        }
    }
}

/// One task on the board or in the simple list: complete, edit, and the rest behind ⋯ or by swiping.
struct TaskRow: View {
    let text: String
    let column: Column
    /// The sections shown as one list around this task; ⋯ moves it up and down in them.
    let columns: [Column]
    /// Where else ⋯ can move it.
    let targets: [Column]
    let edit: () -> Void
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @ScaledMetric private var largeText = 20.0

    var body: some View {
        let large = settings.simple && settings.simpleLarge
        let list = columns.flatMap { model.state.column(c: $0) }
        HStack(spacing: 4) {
            Button(action: complete) {
                Image(systemName: "circle")
                    .font(.title2.weight(.light))
                    .foregroundStyle(model.state.colors[text]?.color ?? t.muted)
                    .frame(width: 44, height: 44)
                    .contentShape(.rect)
            }
            .accessibilityLabel("Complete \(text)")
            Button(action: edit) {
                HStack(spacing: 10) {
                    if t.icons != .off, let icon = model.icon(text) {
                        IconView(icon, size: large ? 24 : 20).foregroundStyle(model.state.colors[text]?.color ?? t.muted)
                    }
                    VStack(alignment: .leading, spacing: 2) {
                        Text(text)
                            .font(large ? .system(size: largeText) : t.textFont)
                            .fontWeight(column == .now && !settings.simple ? .semibold : .regular)
                            .foregroundStyle(column == .someday && !columns.contains(.now) ? t.muted : t.fg)
                        if let due = model.due(text) { DueLabel(due: due).font(.footnote) }
                        if let note = model.state.notes[text] {
                            Text(note).font(.footnote).foregroundStyle(t.muted).lineLimit(1)
                        }
                    }
                }
                .frame(maxWidth: .infinity, minHeight: large ? 58 : 44, alignment: .leading)
                .contentShape(.rect)
            }
            .accessibilityHint("Edits the task")
            Menu {
                if !settings.simple && text != model.state.focus {
                    Button("Make it my focus", systemImage: "scope") { model.move(text, to: .now, index: 0) }
                }
                ForEach(targets, id: \.self) { target in
                    Button(settings.simple && target != .someday ? "Move to the list" : "Move to \(target.title)", systemImage: target.icon) {
                        model.move(text, to: target)
                    }
                }
                if text != list.first { Button("Move up", systemImage: "arrow.up") { model.shift(text, by: -1, in: columns) } }
                if text != list.last { Button("Move down", systemImage: "arrow.down") { model.shift(text, by: 1, in: columns) } }
                Button("Delete task", systemImage: "trash", role: .destructive) { model.remove(text) }
            } label: {
                Image(systemName: "ellipsis").frame(width: 44, height: 44).contentShape(.rect)
            }
            .foregroundStyle(t.muted)
            .accessibilityLabel("More for \(text)")
        }
        .buttonStyle(.plain)
        .listRowInsets(EdgeInsets(top: 4, leading: 8, bottom: 4, trailing: 8))
        .listRowBackground(t.panel)
        .listRowSeparatorTint(t.line)
        .swipeActions(edge: .trailing) {
            Button("Delete", systemImage: "trash", role: .destructive) { model.remove(text) }.tint(.red)
        }
        .swipeActions(edge: .leading) {
            Button("Complete", systemImage: "checkmark", action: complete).tint(.green)
        }
    }

    private func complete() {
        if settings.simple { model.completeSimple(text) } else { model.complete(text) }
    }
}

extension Column {
    var icon: String {
        switch self {
        case .now: "smallcircle.filled.circle"
        case .next: "arrow.right"
        default: "moon"
        }
    }
}

/// The row that leads to the Done list.
struct DoneLink: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t

    var body: some View {
        NavigationLink { DoneListView() } label: {
            HStack {
                Label("Done", systemImage: "checkmark.circle")
                Spacer()
                Text("\(model.state.history.count)").foregroundStyle(t.muted)
            }
            .foregroundStyle(t.fg)
            .frame(minHeight: 44)
        }
        .accessibilityIdentifier("doneList")
        .listRowSeparator(.hidden)
        .padding(.top, 16)
    }
}

/// Completed tasks, newest first; tapping the arrow brings one back.
struct DoneListView: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t

    var body: some View {
        let open = Set(model.state.open)
        List(model.state.history, id: \.self) { entry in
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(entry.t).foregroundStyle(t.fg)
                    Text(detail(entry)).font(.footnote).foregroundStyle(t.muted)
                }
                Spacer(minLength: 8)
                if !open.contains(entry.t) {
                    Button { model.restore(entry.t) } label: {
                        Image(systemName: "arrow.uturn.backward").frame(width: 44, height: 44).contentShape(.rect)
                    }
                    .buttonStyle(.plain)
                    .foregroundStyle(t.fg)
                    .accessibilityLabel("Bring back \(entry.t)")
                }
            }
            .frame(minHeight: 44)
            .listRowBackground(t.panel)
            .listRowSeparatorTint(t.line)
        }
        .overlay {
            if model.state.history.isEmpty { Text("Completed tasks land here.").foregroundStyle(t.muted) }
        }
        .listStyle(.plain)
        .themedList(t)
        .navigationTitle("Done")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            if !model.state.history.isEmpty {
                Menu {
                    Button("Clear the list", systemImage: "trash", role: .destructive) { model.clearDoneList() }.accessibilityIdentifier("clearDone")
                } label: {
                    Image(systemName: "ellipsis")
                }
                .accessibilityLabel("More")
                .accessibilityIdentifier("doneMore")
            }
        }
    }

    private func detail(_ entry: Done) -> String {
        let day = Date(ms: entry.at).formatted(.dateTime.day().month().hour().minute())
        let minutes = (entry.ms?.int64Value ?? 0) / 60000
        return minutes > 0 ? "\(day) · \(minutes) min" : day
    }
}
