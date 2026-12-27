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
    @State private var showsDone = false

    /// Someday can be switched off. It still shows if another device put something in.
    private var columns: [Column] {
        settings.somedayOn || !model.state.later.isEmpty ? Column.all : [.now, .next]
    }

    private var modelRows: [Row] {
        columns.flatMap { column -> [Row] in
            if column == .someday && !settings.somedayOpen && model.filter == .all { return [.heading(column)] }
            let tasks = model.state.column(c: column)
            if model.filter != .all {
                let shown = tasks.filter(model.isShown)
                return shown.isEmpty ? [] : [.heading(column)] + shown.map { .task($0, column) }
            }
            return [.heading(column)] + (tasks.isEmpty ? [.empty(column)] : tasks.map { .task($0, column) })
        }
    }

    var body: some View {
        let onTint = t.onTint
        NavigationStack {
            List {
                FilterNote(isEmpty: rows.isEmpty)
                ForEach(rows, id: \.self) { row in
                    switch row {
                    // iOS puts nothing in the place of a row that can't be moved. So only the first heading is fixed: every section
                    // can also be reached when it is empty, and at its end. A heading that was dragged goes back (see `drop`).
                    case .heading(let column): heading(column).moveDisabled(column == .now || model.filter != .all)
                    case .empty(let column): empty(column).environment(\.theme, column == .now ? onTint : t).listRowBackground(card(row, column))
                    case .task(let text, let column):
                        TaskRow(text: text, column: column, columns: [column], targets: columns.filter { $0 != column }) { editing = TaskRef(id: text) }
                            .environment(\.theme, column == .now ? onTint : t)
                            .listRowBackground(card(row, column))
                            .moveDisabled(model.filter != .all)
                    }
                }
                .onMove(perform: drop)
                if settings.boardDone { DoneLink() }
            }
            .listStyle(.plain)
            .themedList(t)
            .modifier(TabSwipe(from: .board))
            .modifier(PlusButton(title: "New task", id: "newTaskBoard") { adding = true })
            .navigationTitle("Board")
            .navigationDestination(isPresented: $showsDone) { DoneListView() }
            .toolbar {
                OptionsMenu(id: "boardMenu") {
                    // Now stays as it is: its first task is the one on Start
                    SortAndFilter(columns: columns.filter { $0 != .now }, asOne: false)
                    Menu("View", systemImage: "eye") { BoardOptions() }
                    Button("Completed tasks", systemImage: "checkmark.circle") { showsDone = true }.accessibilityIdentifier("openDone")
                    if model.state.backlog.count > 1 {
                        Button("Clear Next", systemImage: "trash", role: .destructive) { model.clearNext() }
                    }
                    UndoButton()
                }
            }
        }
        .onChange(of: model.state, initial: true) { rows = modelRows }
        .onChange(of: model.filter) { rows = modelRows }
        .onChange(of: settings.somedayOpen) { rows = modelRows }
        .onChange(of: settings.somedayOn) { rows = modelRows }
        .sheet(isPresented: $adding) { AddTaskSheet() }
        .sheet(item: $editing) { TaskSheet(text: $0.id) }
    }

    @ViewBuilder private func heading(_ column: Column) -> some View {
        let title = Text(column.title).font(.title3.weight(.semibold))
        Group {
            if column == .someday && model.filter == .all {
                Button { if !TabSwipe.isMoving { settings.somedayOpen.toggle() } } label: {
                    HStack(spacing: 8) {
                        title
                        Image(systemName: settings.somedayOpen ? "chevron.down" : "chevron.right").font(.footnote.weight(.semibold))
                    }
                    .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
                    .contentShape(.rect)
                }
                .buttonStyle(.plain)
                .accessibilityLabel(settings.somedayOpen ? "Hide the tasks in Someday" : "Show the tasks in Someday")
                .accessibilityIdentifier("foldSomeday")
            } else {
                title.frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
            }
        }
        .foregroundStyle(column == .someday ? t.muted : t.fg)
        .padding(.top, column == .now ? 0 : 12)
        .accessibilityAddTraits(.isHeader)
        .listRowInsets(EdgeInsets(top: 0, leading: Card.margin + 4, bottom: 0, trailing: Card.margin))
        .listRowBackground(Color.clear)
        .listRowSeparator(.hidden)
    }

    private func empty(_ column: Column) -> some View {
        Hint(column == .now ? "Drag a task here to start with it." : column == .next ? "New tasks land here." : "For anything that can wait.", isShown: column != .now)
            .listRowInsets(EdgeInsets(top: 4, leading: Card.margin + 16, bottom: 4, trailing: Card.margin + 16))
            .listRowSeparator(.hidden)
    }

    /// The three sections differ in their surface: Now is tinted, Next is a plain card, Someday only an outline.
    private func card(_ row: Row, _ column: Column) -> Card {
        let at = rows.firstIndex(of: row) ?? 0
        func isHeading(_ index: Int) -> Bool {
            guard rows.indices.contains(index), case .heading = rows[index] else { return !rows.indices.contains(index) }
            return true
        }
        let look: Card.Look = column == .now ? .tinted : column == .next ? .plain : .outline
        return Card(look: look, isFirst: isHeading(at - 1), isLast: isHeading(at + 1))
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
        // First exactly the move the list has already shown, and the model only when the list has settled. If it changes while the
        // row still drops, the list can apply the move a second time: the tasks are right then, but shown in a wrong order.
        rows.move(fromOffsets: from, toOffset: to)
        Task {
            await Drop.settled()
            model.move(text, to: column, index: index)
            rows = modelRows
        }
    }
}

enum Drop {
    /// Until the list has finished showing a dropped row. Without the wait the order was wrong in 10 of 20 runs of
    /// `testDraggingOnTheBoard` on GitHub, with 0.1 s in none.
    static func settled() async { try? await Task.sleep(for: .seconds(0.3)) }
}

/// What an empty section is for. Now stays empty; there only VoiceOver reads it.
private struct Hint: View {
    let text: LocalizedStringKey
    let isShown: Bool
    @Environment(\.theme) private var t

    init(_ text: LocalizedStringKey, isShown: Bool) {
        self.text = text
        self.isShown = isShown
    }

    var body: some View {
        if isShown {
            Text(text).font(.subheadline).foregroundStyle(t.muted).frame(minHeight: 44)
        } else {
            Color.clear.frame(maxWidth: .infinity, minHeight: 44)
                .accessibilityElement().accessibilityLabel(text).accessibilityAddTraits(.isStaticText)
        }
    }
}

/// The part of a section's card that lies behind one row. The rows stay rows of one list, so that a task can be dragged anywhere.
struct Card: View {
    enum Look { case tinted, plain, outline }

    static let margin = 20.0
    /// How much of the accent colour is in the card of Now.
    static let tint = 0.14

    let look: Look
    let isFirst: Bool
    let isLast: Bool
    @Environment(\.theme) private var t

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: 20)
        ZStack {
            if look != .outline { shape.fill(t.panel) }
            if look == .tinted { shape.fill(t.step.opacity(Self.tint)) }
            if look != .plain { shape.strokeBorder(look == .tinted ? t.step.opacity(0.55) : t.line, lineWidth: look == .tinted ? 1.5 : 1) }
        }
        // Where the section goes on, the rounded ends lie outside the row
        .padding(.top, isFirst ? 0 : -30)
        .padding(.bottom, isLast ? 0 : -30)
        .clipped()
        .overlay(alignment: .bottom) { if !isLast { t.line.frame(height: 0.5) } }
        .padding(.horizontal, Self.margin)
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
    @State private var picking = false

    var body: some View {
        let large = settings.simple && settings.simpleLarge
        let list = columns.flatMap { model.state.column(c: $0) }
        HStack(spacing: 4) {
            if settings.rowCircle {
                Button(action: complete) {
                    Image(systemName: "circle")
                        .font(.title2.weight(.light))
                        .foregroundStyle(color)
                        .frame(minWidth: 44, minHeight: 44)   // with very large text the circle is wider
                        .contentShape(.rect)
                }
                .accessibilityLabel("Complete \(text)")
            }
            if let icon {
                Button { picking = true } label: {
                    IconView(icon, size: large ? 24 : 20).foregroundStyle(color).frame(minWidth: 44, minHeight: 44).contentShape(.rect)
                        .padding(.horizontal, -6)
                }
                .accessibilityLabel("Change the icon of \(text)")
            }
            Button(action: edit) {
                HStack(spacing: 10) {
                    // Without circle and icon the colour of the task has no other place
                    if !settings.rowCircle, icon == nil, let color = model.state.colors[text] {
                        Circle().fill(color.color).frame(width: 9, height: 9).accessibilityHidden(true)
                    }
                    VStack(alignment: .leading, spacing: 2) {
                        Text(text)
                            .font(large ? .system(size: largeText) : t.textFont)
                            .fontWeight(column == .now && !settings.simple ? .semibold : .regular)
                            .foregroundStyle(column == .someday && !columns.contains(.now) ? t.muted : t.fg)
                        if settings.rowDue, let due = model.due(text) { DueLabel(due: due).font(.footnote) }
                        if settings.rowNotes, let note = model.state.notes[text] {
                            Text(NoteFormat.plain(note)).font(.footnote).foregroundStyle(t.muted).lineLimit(1)
                        }
                    }
                }
                .padding(.leading, settings.rowCircle || icon != nil ? 0 : 12)
                .frame(maxWidth: .infinity, minHeight: large ? 58 : 44, alignment: .leading)
                .contentShape(.rect)
            }
            .accessibilityHint("Edits the task")
            Menu {
                if !settings.rowCircle { Button("Complete", systemImage: "checkmark", action: complete) }
                if t.icons != .off { Button(icon == nil ? "Add an icon" : "Change icon", systemImage: "face.smiling") { picking = true } }
                if !settings.simple && text != model.state.focus {
                    Button("Make it my focus", systemImage: "scope") { model.move(text, to: .now, index: 0) }
                }
                ForEach(targets, id: \.self) { target in
                    Button(settings.simple && target != .someday ? "Move to the list" : "Move to \(target.title)", systemImage: target.icon) {
                        model.move(text, to: target)
                    }
                }
                if model.filter == .all && text != list.first { Button("Move up", systemImage: "arrow.up") { model.shift(text, by: -1, in: columns) } }
                if model.filter == .all && text != list.last { Button("Move down", systemImage: "arrow.down") { model.shift(text, by: 1, in: columns) } }
                Button("Delete task", systemImage: "trash", role: .destructive) { model.remove(text) }
            } label: {
                Image(systemName: "ellipsis").frame(minWidth: 44, minHeight: 44).contentShape(.rect)
            }
            .foregroundStyle(t.muted)
            .accessibilityLabel("More for \(text)")
        }
        .buttonStyle(.plain)
        .sheet(isPresented: $picking) { IconPicker(current: icon, color: model.state.colors[text]) { model.setIcon(text, $0) } }
        .swipeActions(edge: .trailing) {
            Button("Delete", systemImage: "trash", role: .destructive) { model.remove(text) }.tint(.red)
        }
        .swipeActions(edge: .leading) {
            Button("Complete", systemImage: "checkmark", action: complete).tint(.green)
        }
        .modifier(TabSwipe.Excluded())
        // These two have to come last, or iOS ignores them. The card draws its own line
        .listRowInsets(EdgeInsets(top: 4, leading: Card.margin + 4, bottom: 4, trailing: Card.margin + 4))
        .listRowSeparator(.hidden)
    }

    private var icon: String? { t.icons == .off ? nil : model.icon(text) }
    private var color: Color { model.state.colors[text]?.color ?? t.muted }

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
    @Environment(\.theme) private var t

    var body: some View {
        NavigationLink { DoneListView() } label: {
            Text("Done").foregroundStyle(t.muted).frame(minHeight: 44)
        }
        .accessibilityIdentifier("doneList")
        .listRowInsets(EdgeInsets(top: 8, leading: Card.margin + 4, bottom: 0, trailing: Card.margin))
        .listRowBackground(Color.clear)
        .listRowSeparator(.hidden)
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
