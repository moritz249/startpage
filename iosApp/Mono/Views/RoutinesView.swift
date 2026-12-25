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
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @State private var path: [Page] = []

    var body: some View {
        let all = model.routines
        let today = all.filter { $0.isPlanned(on: .now) }.sorted { ($0.time ?? "99") < ($1.time ?? "99") }
        let rest = all.filter { r in !today.contains { $0.id == r.id } }
        NavigationStack(path: $path) {
            List {
                if !settings.routinesExplained { explanation }
                if all.isEmpty {
                    Text("No routines yet. Create the first one with +.")
                        .foregroundStyle(t.muted)
                        .listRowBackground(t.panel)
                }
                if !today.isEmpty { section("Today", today) }
                if !rest.isEmpty { section(today.isEmpty ? "All" : "Other", rest) }
            }
            .themedList(t)
            .navigationTitle("Routines")
            .toolbar {
                Button { path = [.new] } label: { Label("New routine", systemImage: "plus") }
                    .accessibilityIdentifier("newRoutine")
            }
            .navigationDestination(for: Page.self) { page in
                switch page {
                case .new: NewRoutineView(path: $path)
                case .template(let template): TemplateView(template: template, path: $path)
                case .edit(let draft, let isNew): RoutineEditor(draft: draft, isNew: isNew)
                }
            }
        }
    }

    private var explanation: some View {
        Section {
            VStack(alignment: .leading, spacing: 12) {
                Text("How routines work").font(.headline)
                Text("**Set it up once:** a fixed sequence, for example for the morning. Each step can have a duration.")
                Text("**Start with ▶:** you only see one step, large and with its own timer. “Done” brings the next one.")
                Text("**It stays:** unlike a task, a routine is still there afterwards. Start it again the next day.")
                Button("Got it") { settings.routinesExplained = true }
                    .font(.body.weight(.semibold))
                    .frame(minHeight: 44)
                    .accessibilityIdentifier("routinesExplained")
            }
            .font(.subheadline)
            .foregroundStyle(t.fg)
            .padding(.vertical, 4)
        }
        .listRowBackground(t.panel)
    }

    private func section(_ title: LocalizedStringKey, _ routines: [Routine]) -> some View {
        Section {
            ForEach(routines, id: \.id) { routine in
                HStack(spacing: 8) {
                    Button { path = [.edit(RoutineDraft(routine), isNew: false)] } label: { row(routine) }
                        .buttonStyle(.plain)
                        .accessibilityHint("Edits the routine")
                    if !routine.steps.isEmpty {
                        StartRoutine(routine: routine) {
                            Image(systemName: "play.fill")
                                .frame(width: 44, height: 44)
                                .foregroundStyle(t.fg)
                                .background(t.button, in: .circle)
                                .contentShape(.rect)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel("Start \(routine.title)")
                        .accessibilityIdentifier("startRoutine")
                    }
                }
                .listRowBackground(t.panel)
                .listRowSeparatorTint(t.line)
                .swipeActions(edge: .trailing) {
                    Button("Delete", systemImage: "trash", role: .destructive) { model.delete(routine) }.tint(.red)
                    Button("Duplicate", systemImage: "plus.square.on.square") { model.duplicate(routine) }.tint(.gray)
                }
                .contextMenu {
                    Button("Duplicate", systemImage: "plus.square.on.square") { model.duplicate(routine) }
                    if !routine.steps.isEmpty { Button("Copy start link", systemImage: "link") { model.copyStartLink(routine) } }
                    Button("Delete", systemImage: "trash", role: .destructive) { model.delete(routine) }
                }
            }
        } header: {
            Text(title).foregroundStyle(t.muted)
        }
    }

    private func row(_ routine: Routine) -> some View {
        HStack(spacing: 12) {
            RoutineIcon(icon: routine.icon, color: routine.color)
            VStack(alignment: .leading, spacing: 2) {
                Text(routine.title).fontWeight(.medium).foregroundStyle(t.fg)
                if let schedule = routine.schedule { Text(schedule).font(.footnote).foregroundStyle(t.muted) }
                Text(routine.steps.isEmpty ? String(localized: "no steps yet") : amount(routine.steps))
                    .font(.footnote).foregroundStyle(t.muted)
                if routine.doneToday {
                    Label("done today", systemImage: "checkmark").labelStyle(.titleAndIcon).font(.footnote).foregroundStyle(t.muted)
                }
            }
            Spacer(minLength: 0)
        }
        .frame(minHeight: 44)
        .contentShape(.rect)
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
    @Environment(\.theme) private var t

    var body: some View {
        if t.icons != .off {
            IconView(IconSet.has(icon) ? icon! : "repeat", size: 22)
                .foregroundStyle(color?.color ?? t.fg)
                .frame(width: 40, height: 40)
                .background(color?.color.opacity(0.16) ?? t.button, in: .rect(cornerRadius: 10))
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
