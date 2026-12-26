import MonoCore
import SwiftUI

/// Recurring sequences: the ones planned for today on top, then the rest. ▶ starts one, a tap edits it.
struct RoutinesView: View {
    enum Page: Hashable {
        case new
        case template(RoutineTemplate)
        case edit(RoutineDraft, isNew: Bool)
    }

    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @State private var path: [Page] = []

    var body: some View {
        let all = model.routines
        let today = all.filter { $0.isPlanned(on: .now) }.sorted { ($0.time ?? "99") < ($1.time ?? "99") }
        let rest = all.filter { r in !today.contains { $0.id == r.id } }
        NavigationStack(path: $path) {
            List {
                if !today.isEmpty { cards("Today", today) }
                if !rest.isEmpty { cards(today.isEmpty ? "All" : "Other", rest) }
            }
            .listSectionSpacing(12)
            .themedList(t)
            .overlay { if all.isEmpty { first } }
            .modifier(TabSwipe(from: .routines))
            .modifier(PlusButton(title: "New routine", id: "newRoutine", isOn: !all.isEmpty) { path = [.new] })
            .navigationTitle("Routines")
            .toolbar { OptionsMenu(id: "routineMenu") { RunOptions() } }
            .navigationDestination(for: Page.self) { page in
                switch page {
                case .new: NewRoutineView(path: $path)
                case .template(let template): TemplateView(template: template, path: $path)
                case .edit(let draft, let isNew): RoutineEditor(draft: draft, isNew: isNew)
                }
            }
        }
    }

    /// Before the first routine: what one is, as a picture.
    private var first: some View {
        VStack(spacing: 24) {
            HStack(spacing: 14) {
                tile("glass-water", .blue)
                chevron
                tile("shower-head", .yellow)
                chevron
                tile("notebook-pen", .green)
            }
            .accessibilityHidden(true)
            Text("Step by step").font(.title2.weight(.semibold)).foregroundStyle(t.fg)
            Button("Create the first routine") { path = [.new] }
                .buttonStyle(PrimaryButton())
                .frame(maxWidth: 280)
                .accessibilityIdentifier("newRoutine")
        }
        .padding(20)
    }

    private var chevron: some View { Image(systemName: "chevron.right").font(.footnote.weight(.semibold)).foregroundStyle(t.muted) }

    private func tile(_ icon: String, _ color: TaskColor) -> some View {
        IconView(icon, size: 30).foregroundStyle(color.color).frame(width: 64, height: 64).background(color.color.opacity(0.16), in: .rect(cornerRadius: 16))
    }

    /// Every routine is a card of its own; the title stands above the first one.
    private func cards(_ title: LocalizedStringKey, _ routines: [Routine]) -> some View {
        ForEach(routines, id: \.id) { routine in
            Section {
                card(routine)
                    .modifier(TabSwipe.Excluded())
                    .listRowBackground(t.panel)
                    .swipeActions(edge: .trailing) {
                        Button("Delete", systemImage: "trash", role: .destructive) { model.delete(routine) }.tint(.red)
                        Button("Duplicate", systemImage: "plus.square.on.square") { model.duplicate(routine) }.tint(.gray)
                    }
                    .contextMenu {
                        Button("Duplicate", systemImage: "plus.square.on.square") { model.duplicate(routine) }
                        if !routine.steps.isEmpty { Button("Copy start link", systemImage: "link") { model.copyStartLink(routine) } }
                        Button("Delete", systemImage: "trash", role: .destructive) { model.delete(routine) }
                    }
            } header: {
                if routine.id == routines.first?.id { Text(title).foregroundStyle(t.muted) }
            }
        }
    }

    private func card(_ routine: Routine) -> some View {
        HStack(alignment: .top, spacing: 8) {
            Button { path = [.edit(RoutineDraft(routine), isNew: false)] } label: {
                VStack(alignment: .leading, spacing: 14) {
                    HStack(spacing: 14) {
                        RoutineIcon(icon: routine.icon, color: routine.color, size: 56)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(routine.title).font(.title3.weight(.semibold)).foregroundStyle(t.fg)
                            Text(detail(routine)).font(.subheadline).foregroundStyle(t.muted)
                            if routine.doneToday {
                                Label("done today", systemImage: "checkmark").labelStyle(.titleAndIcon).font(.footnote).foregroundStyle(t.muted)
                            }
                        }
                    }
                    .frame(minHeight: 56)
                    if t.icons != .off && !routine.steps.isEmpty { StepChain(steps: routine.steps) }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .contentShape(.rect)
            }
            .buttonStyle(.plain)
            .accessibilityHint("Edits the routine")
            if !routine.steps.isEmpty {
                StartRoutine(routine: routine) {
                    Image(systemName: "play.fill")
                        .font(.title3)
                        .foregroundStyle(t.stepFg)
                        .frame(width: 50, height: 50)
                        .background(t.step, in: .circle)
                        .contentShape(.circle)
                }
                .buttonStyle(.plain)
                .padding(.top, 3)
                .accessibilityLabel("Start \(routine.title)")
                .accessibilityIdentifier("startRoutine")
            }
        }
        .padding(.vertical, 6)
    }

    /// “daily, 07:00 · 21 min”; without either, how many steps there are.
    private func detail(_ routine: Routine) -> String {
        guard !routine.steps.isEmpty else { return String(localized: "no steps yet") }
        let parts = [routine.schedule ?? "", Day.duration(minutes: routine.steps.reduce(0) { $0 + Int($1.minutes) })].filter { !$0.isEmpty }
        return parts.isEmpty ? amount(routine.steps) : parts.joined(separator: " · ")
    }
}

/// The steps of a routine as a row of icons; a step without one is a dot.
private struct StepChain: View {
    let steps: [RoutineStep]
    @Environment(\.theme) private var t

    var body: some View {
        let shown = steps.count > 6 ? 5 : steps.count
        HStack(spacing: 7) {
            ForEach(0..<shown, id: \.self) { index in
                if index > 0 { Capsule().fill(t.line).frame(width: 12, height: 2) }
                if let icon = steps[index].icon, IconSet.has(icon) { IconView(icon, size: 20) } else { Circle().frame(width: 7, height: 7) }
            }
            if steps.count > shown { Text(verbatim: "+\(steps.count - shown)").font(.subheadline.weight(.medium)) }
        }
        .foregroundStyle(t.muted)
        .dynamicTypeSize(...DynamicTypeSize.xLarge)
        .padding(.leading, 4)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(amount(steps))
    }
}

/// “5 steps · 26 min”
func amount(_ steps: [RoutineStep]) -> String {
    [String(localized: "\(steps.count) steps"), Day.duration(minutes: steps.reduce(0) { $0 + Int($1.minutes) })]
        .filter { !$0.isEmpty }.joined(separator: " · ")
}

/// Starts right away, or asks for the full or the short version if some steps are optional.
struct StartRoutine<Content: View>: View {
    let routine: Routine
    /// Runs first, e.g. to save what was just typed.
    var before: () -> Void = {}
    @ViewBuilder let label: Content
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings

    var body: some View {
        if routine.hasShort {
            Menu {
                Button("Full: \(amount(routine.steps))") { start(short: false) }
                Button("Short: \(amount(routine.shortSteps))") { start(short: true) }
            } label: { label }
        } else {
            Button { start(short: false) } label: { label }
        }
    }

    private func start(short: Bool) {
        before()
        model.start(model.routine(routine.id) ?? routine, short: short, aloud: settings.readSteps)
    }
}

/// The icon on a tile tinted in the routine's colour.
struct RoutineIcon: View {
    let icon: String?
    let color: TaskColor?
    var size = 40.0
    @Environment(\.theme) private var t

    var body: some View {
        if t.icons != .off {
            IconView(IconSet.has(icon) ? icon! : "repeat", size: size * 0.55)
                .foregroundStyle(color?.color ?? t.fg)
                .frame(width: size, height: size)
                .background(color?.color.opacity(0.16) ?? t.button, in: .rect(cornerRadius: size / 4))
        }
    }
}

/// Start empty or from a template.
struct NewRoutineView: View {
    @Binding var path: [RoutinesView.Page]
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t

    var body: some View {
        List {
            Section {
                Button { path = [.edit(RoutineDraft(id: model.core.createRoutineId(now: Date.now.ms)), isNew: true)] } label: {
                    row(icon: nil, color: nil, title: String(localized: "Empty routine"), detail: String(localized: "Your own steps, no template"))
                }
                .buttonStyle(.plain)
                .accessibilityIdentifier("emptyRoutine")
            }
            .listRowBackground(t.panel)
            templates("Templates", RoutineTemplate.all.filter { !$0.famous }, note: "Opens a copy you can adjust.")
            templates("Famous daily routines", RoutineTemplate.all.filter(\.famous), note: "From autobiographies and interviews, shortened to steps.")
        }
        .themedList(t)
        .navigationTitle("New routine")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func templates(_ title: LocalizedStringKey, _ list: [RoutineTemplate], note: LocalizedStringKey) -> some View {
        Section {
            ForEach(list) { template in
                Button { path.append(.template(template)) } label: {
                    row(icon: template.icon, color: template.taskColor, title: template.name, detail: template.when)
                }
                .buttonStyle(.plain)
                .listRowSeparatorTint(t.line)
            }
        } header: {
            Text(title).foregroundStyle(t.muted)
        } footer: {
            Text(note).foregroundStyle(t.muted)
        }
        .listRowBackground(t.panel)
    }

    private func row(icon: String?, color: TaskColor?, title: String, detail: String) -> some View {
        HStack(spacing: 12) {
            if let icon {
                RoutineIcon(icon: icon, color: color)
            } else {
                Image(systemName: "plus").frame(width: 40, height: 40).foregroundStyle(t.fg).background(t.button, in: .rect(cornerRadius: 10))
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(title).foregroundStyle(t.fg)
                Text(detail).font(.footnote).foregroundStyle(t.muted)
            }
            Spacer(minLength: 0)
            Image(systemName: "chevron.right").font(.footnote.weight(.semibold)).foregroundStyle(t.muted).accessibilityHidden(true)
        }
        .frame(minHeight: 44)
        .contentShape(.rect)
    }
}

extension RoutineTemplate {
    var taskColor: TaskColor? { TaskColor.choices.compactMap { $0 }.first { $0.key == color } }
}

/// A template's steps: take all of them or only the ones tapped.
struct TemplateView: View {
    let template: RoutineTemplate
    @Binding var path: [RoutinesView.Page]
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @State private var picked: Set<Int> = []

    var body: some View {
        List {
            Section {
                HStack(spacing: 12) {
                    RoutineIcon(icon: template.icon, color: template.taskColor)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(template.name).font(.headline)
                        Text(template.when).font(.subheadline).foregroundStyle(t.muted)
                    }
                }
                SourceRow(title: template.source, url: template.url)
            }
            .listRowBackground(t.panel)
            Section {
                ForEach(Array(template.steps.enumerated()), id: \.offset) { index, step in
                    let isPicked = picked.contains(index)
                    Button { picked.formSymmetricDifference([index]) } label: {
                        HStack(spacing: 12) {
                            StepLine(text: step.text, minutes: step.minutes, icon: step.icon, isOptional: step.optional ?? false)
                            Image(systemName: isPicked ? "checkmark.circle.fill" : "circle").foregroundStyle(isPicked ? t.fg : t.muted)
                        }
                        .contentShape(.rect)
                    }
                    .buttonStyle(.plain)
                    .accessibilityAddTraits(isPicked ? .isSelected : [])
                }
                .listRowSeparatorTint(t.line)
            } header: {
                Text("Steps").foregroundStyle(t.muted)
            } footer: {
                Text("Tap steps to use only these.").foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle(template.name)
        .navigationBarTitleDisplayMode(.inline)
        .safeAreaInset(edge: .bottom) {
            Button(picked.isEmpty ? "Use all" : "Use \(picked.count) steps") {
                let steps = picked.isEmpty ? template.steps : picked.sorted().map { template.steps[$0] }
                path = [.edit(RoutineDraft(id: model.core.createRoutineId(now: Date.now.ms), template: template, steps: steps), isNew: true)]
            }
            .buttonStyle(PrimaryButton())
            .accessibilityIdentifier("useTemplate")
            .padding(.horizontal, 20)
            .padding(.vertical, 8)
            .background(t.page)
        }
    }
}

/// Where a template comes from, with the link to read it up.
struct SourceRow: View {
    let title: String?
    let url: String?
    @Environment(\.theme) private var t

    var body: some View {
        if let title {
            VStack(alignment: .leading, spacing: 2) {
                Text("Template based on").foregroundStyle(t.muted)
                if let url = url.flatMap({ URL(string: $0) }) {
                    Link(title, destination: url).underline()
                } else {
                    Text(title)
                }
            }
            .font(.footnote)
        }
    }
}

/// Icon, text and minutes of a step.
struct StepLine: View {
    let text: String
    let minutes: Int
    let icon: String?
    let isOptional: Bool
    @Environment(\.theme) private var t

    var body: some View {
        HStack(spacing: 12) {
            if t.icons != .off, let icon, IconSet.has(icon) { IconView(icon).foregroundStyle(t.muted) }
            VStack(alignment: .leading, spacing: 2) {
                Text(text).foregroundStyle(t.fg)
                if isOptional { Text("Optional").font(.footnote).foregroundStyle(t.muted) }
            }
            Spacer(minLength: 0)
            if minutes > 0 { Text(Day.duration(minutes: minutes)).font(.subheadline.monospacedDigit()).foregroundStyle(t.muted) }
        }
        .frame(minHeight: 44)
    }
}
