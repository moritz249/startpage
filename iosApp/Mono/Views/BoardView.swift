import MonoCore
import SwiftUI

/// Board: Now, Next and Someday in one list. Hold and drag to sort a task or put it into another section.
struct BoardView: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @State private var adding = false
    @State private var editing: TaskRef?

    /// Headings and tasks are rows of one list, because iOS only lets rows be dragged within the same `ForEach`.
    private enum Row: Hashable {
        case heading(Column)
        case task(String, Column)
        case empty(Column)
    }

    private var rows: [Row] {
        Column.all.flatMap { column -> [Row] in
            let tasks = model.state.column(c: column)
            return [.heading(column)] + (tasks.isEmpty ? [.empty(column)] : tasks.map { .task($0, column) })
        }
    }

    var body: some View {
        NavigationStack {
            List {
                ForEach(rows, id: \.self) { row in
                    labRow(row)
                }
                .onMove(perform: mover)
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
                .listRowBackground(t.bg)
                .listRowSeparator(.hidden)
                .padding(.top, 16)
            }
            .listStyle(.plain)
            .themedList(t)
            .navigationTitle("Board")
            .toolbar {
                Button { adding = true } label: { Label("New task", systemImage: "plus") }
                    .accessibilityIdentifier("newTaskBoard")
            }
        }
        .sheet(isPresented: $adding) { AddTaskSheet() }
        .sheet(item: $editing) { TaskSheet(text: $0.id) }
    }

    private func heading(_ column: Column) -> some View {
        let count = model.state.column(c: column).count
        return HStack(spacing: 8) {
            Image(systemName: icon(column)).foregroundStyle(t.muted).accessibilityHidden(true)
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
        }
        .foregroundStyle(t.fg)
        .frame(minHeight: 44)
        .padding(.top, column == .now ? 0 : 16)
        .accessibilityAddTraits(.isHeader)
        .listRowBackground(t.bg)
        .listRowSeparator(.hidden)
    }

    private func icon(_ column: Column) -> String {
        switch column {
        case .now: "smallcircle.filled.circle"
        case .next: "arrow.right"
        default: "moon"
        }
    }

    private func empty(_ column: Column) -> some View {
        Text(column == .now ? "Drag a task here to start with it." : column == .next ? "New tasks land here." : "For anything that can wait.")
            .font(.subheadline)
            .foregroundStyle(t.muted)
            .listRowBackground(t.panel)
            .listRowSeparatorTint(t.line)
    }

    private func task(_ text: String, _ column: Column) -> some View {
        HStack(spacing: 4) {
            Button { model.complete(text) } label: {
                Image(systemName: "circle")
                    .font(.title2.weight(.light))
                    .foregroundStyle(model.state.colors[text]?.color ?? t.muted)
                    .frame(width: 44, height: 44)
                    .contentShape(.rect)
            }
            .accessibilityLabel("Complete \(text)")
            Group {
                switch Lab.v {
                case "B": words(text, column).onTapGesture { editing = TaskRef(id: text) }
                case "C": words(text, column)
                case "D": Button { editing = TaskRef(id: text) } label: { words(text, column) }.draggable(text)
                case "E": words(text, column).onTapGesture { editing = TaskRef(id: text) }.draggable(text)
                default: Button { editing = TaskRef(id: text) } label: { words(text, column) }
                }
            }
            .accessibilityElement(children: .combine)
            .accessibilityAddTraits(.isButton)
            .accessibilityHint("Edits the task")
            Menu {
                if text != model.state.focus {
                    Button("Make it my focus", systemImage: "scope") { model.move(text, to: .now, index: 0) }
                }
                ForEach(Column.all.filter { $0 != column }, id: \.self) { target in
                    Button("Move to \(target.title)", systemImage: icon(target)) { model.move(text, to: target) }
                }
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
            Button("Complete", systemImage: "checkmark") { model.complete(text) }.tint(.green)
        }
    }

    private var mover: ((IndexSet, Int) -> Void)? {
        if Lab.drops { return nil }
        return { from, to in drop(from: from, to: to) }
    }

    @ViewBuilder private func labRow(_ row: Row) -> some View {
        switch row {
        case .heading(let column): heading(column).moveDisabled(true)
        case .empty(let column): empty(column).moveDisabled(true)
        case .task(let text, let column):
            if Lab.drops { dropRow(text, column) } else { task(text, column) }
        }
    }

    private func dropRow(_ text: String, _ column: Column) -> some View {
        task(text, column).dropDestination(for: String.self) { (items: [String], _: CGPoint) -> Bool in
            guard let item = items.first else { return false }
            model.move(item, to: column, index: model.state.column(c: column).firstIndex(of: text))
            return true
        }
    }

    private func words(_ text: String, _ column: Column) -> some View {
        Text(text).frame(maxWidth: .infinity, minHeight: 44, alignment: .leading).contentShape(.rect)
    }

    /// Turns a position in the whole list into a section and a position within it.
    private func drop(from: IndexSet, to: Int) {
        guard let source = from.first, case .task(let text, _) = rows[source] else { return }
        var column = Column.now
        var index = 0
        for (i, row) in rows.prefix(to).enumerated() where i != source {
            switch row {
            case .heading(let c): column = c; index = 0
            case .task: index += 1
            case .empty: break
            }
        }
        model.move(text, to: column, index: index)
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
    }

    private func detail(_ entry: Done) -> String {
        let day = Date(ms: entry.at).formatted(.dateTime.day().month().hour().minute())
        let minutes = (entry.ms?.int64Value ?? 0) / 60000
        return minutes > 0 ? "\(day) · \(minutes) min" : day
    }
}

enum Lab { static let v = UserDefaults.standard.string(forKey: "lab") ?? "A"; static var drops: Bool { v == "D" || v == "E" } }
