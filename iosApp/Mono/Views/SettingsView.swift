import MonoCore
import SwiftUI

struct SettingsView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.openURL) private var openURL
    @State private var askReset = false

    private static let site = "https://moritz249.github.io/startpage/"
    /// The pages have both languages; the part after # jumps to the right one.
    private func page(_ name: String) -> URL { URL(string: Self.site + name + "/#" + String(localized: "en", comment: "Language code: en or de"))! }

    var body: some View {
        @Bindable var settings = settings
        NavigationStack {
            Form {
                Section {
                    NavigationLink { AppearanceView() } label: {
                        LabeledContent("Appearance", value: model.theme(settings.theme).name)
                    }
                    .accessibilityIdentifier("appearance")
                    NavigationLink { SyncView() } label: {
                        LabeledContent("Devices & sync", value: model.sync.phase == "off" ? String(localized: "Off") : String(localized: "On"))
                    }
                    .accessibilityIdentifier("sync")
                }
                .listRowBackground(t.panel)
                Section("Focus timer") {
                    Toggle("Timer on Start", isOn: $settings.timerOn).tint(.green)
                    if settings.timerOn {
                        Stepper(value: minutes(forBreak: false), in: 5...240, step: 5) {
                            LabeledContent("Focus", value: "\(model.state.focusMin) min")
                        }
                        Stepper(value: minutes(forBreak: true), in: 1...60) {
                            LabeledContent("Break", value: "\(model.state.breakMin) min")
                        }
                        Button("Notifications in iOS Settings") {
                            if let url = URL(string: UIApplication.openNotificationSettingsURLString) { openURL(url) }
                        }
                    }
                }
                .listRowBackground(t.panel)
                Section {
                    Toggle("Routines", isOn: $settings.routinesOn).tint(.green).accessibilityIdentifier("routinesOn")
                } footer: {
                    Text("Recurring sequences in their own tab, step by step.").foregroundStyle(t.muted)
                }
                .listRowBackground(t.panel)
                #if FOCUS_LOCK
                FocusLockSection()
                #endif
                Section {
                    NavigationLink("How it works") { HelpView() }
                    Link("Help & contact", destination: page("support"))
                    Link("Privacy", destination: page("privacy"))
                    Link("Licenses", destination: page("licenses"))
                }
                .listRowBackground(t.panel)
                Section {
                    Button("Reset everything", role: .destructive) { askReset = true }.foregroundStyle(t.danger)
                } footer: {
                    Text("Version \(Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "")")
                        .foregroundStyle(t.muted)
                        .frame(maxWidth: .infinity)
                        .padding(.top, 12)
                }
                .listRowBackground(t.panel)
            }
            .foregroundStyle(t.fg)
            .themedList(t)
            .navigationTitle("Settings")
            .confirmationDialog("Reset everything?", isPresented: $askReset, titleVisibility: .visible) {
                Button("Reset everything", role: .destructive) {
                    model.resetAll()
                    settings.reset()
                }
            } message: {
                Text("Deletes all tasks and settings on this iPhone and turns sync off here. Data on the sync server stays; you can delete it under Devices & sync first.")
            }
        }
    }

    private func minutes(forBreak: Bool) -> Binding<Int> {
        Binding { Int(forBreak ? model.state.breakMin : model.state.focusMin) } set: { model.setMinutes($0, forBreak: forBreak) }
    }
}

struct AppearanceView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        @Bindable var settings = settings
        let own = model.themes
        let selected = own.first { $0.id == settings.theme }
        Form {
            Section("Light or dark") {
                Picker("Light or dark", selection: mode(selected)) {
                    Text("Automatic").tag(DeviceSettings.Mode.auto)
                    Text("Light").tag(DeviceSettings.Mode.light)
                    Text("Dark").tag(DeviceSettings.Mode.dark)
                }
                .pickerStyle(.segmented)
            }
            .listRowBackground(t.panel)
            Section("Size of the task") {
                Slider(value: $settings.taskScale, in: DeviceSettings.taskScales, step: 0.1) {
                    Text("Size of the task")
                } minimumValueLabel: {
                    Image(systemName: "textformat.size.smaller")
                } maximumValueLabel: {
                    Image(systemName: "textformat.size.larger")
                }
            }
            .listRowBackground(t.panel)
            Section("Theme") {
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 92), spacing: 12)], spacing: 16) {
                    ForEach(Theme.all) { tile($0) }
                }
                .padding(.vertical, 8)
            }
            .listRowBackground(t.panel)
            Section {
                if !own.isEmpty {
                    LazyVGrid(columns: [GridItem(.adaptive(minimum: 92), spacing: 12)], spacing: 16) {
                        ForEach(own.compactMap { Theme($0) }) { tile($0) }
                    }
                    .padding(.vertical, 8)
                }
                if let selected {
                    NavigationLink("Edit “\(selected.name)”") { ThemeEditor(id: selected.id) }.accessibilityIdentifier("editTheme")
                }
                Button("Make a theme from this one") { copy(selected) }.accessibilityIdentifier("newTheme")
            } header: {
                Text("Your own")
            } footer: {
                Text("Your own themes come along to your other devices when sync is on.").foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("Appearance")
        .navigationBarTitleDisplayMode(.inline)
    }

    /// A theme of one's own has its own light or dark.
    private func mode(_ own: CustomTheme?) -> Binding<DeviceSettings.Mode> {
        guard let own else { return Bindable(settings).mode }
        let id = own.id, now = DeviceSettings.Mode(rawValue: own.mode) ?? .auto
        return Binding { now } set: { new in model.change(id) { $0.mode = new.rawValue } }
    }

    /// Starts as a copy of the current look.
    private func copy(_ own: CustomTheme?) {
        let id = model.core.createThemeId(now: Date.now.ms)
        model.save(CustomTheme(
            id: id, name: String(localized: "My theme \(model.themes.count + 1)"), base: own?.base ?? Theme.named(settings.theme).id,
            variant: own == nil ? Theme.firstStyle(settings.theme) : own?.variant, mode: own?.mode ?? settings.mode.rawValue, font: own?.font ?? "Theme",
            accents: own?.accents ?? [:], backgrounds: own?.backgrounds ?? [:]
        ))
        settings.theme = id
    }

    private func tile(_ theme: Theme) -> some View {
        let look = scheme == .dark ? theme.dark : theme.light
        let selected = settings.theme == theme.id
        return Button { settings.theme = theme.id } label: {
            VStack(spacing: 6) {
                HStack {
                    Text(verbatim: "Aa").font(look.display(19)).foregroundStyle(look.fg)
                    Spacer()
                    Circle().fill(look.step).frame(width: 14, height: 14)
                }
                .padding(12)
                .background(look.bg, in: .rect(cornerRadius: 10))
                .overlay(RoundedRectangle(cornerRadius: 10).strokeBorder(selected ? t.fg : t.line, lineWidth: selected ? 2.5 : 1))
                Text(theme.name).font(.caption).fontWeight(selected ? .semibold : .regular).foregroundStyle(t.fg)
            }
        }
        .buttonStyle(.plain)
        .accessibilityLabel(theme.name)
        .accessibilityAddTraits(selected ? .isSelected : [])
    }
}

struct HelpView: View {
    @Environment(\.theme) private var t

    var body: some View {
        List {
            item("tray.and.arrow.down", "Collect", "Something on your mind? New task puts it into Next, and your head is free again.")
            item("3.circle", "Pick three", "On the board, drag up to three tasks into Now.")
            item("scope", "Do one", "Start shows only the first one. Start the focus timer and stay with it.")
            item("checkmark", "Done", "The next task moves up by itself.")
            item("hand.tap", "Change", "Tap a task to rename it, add a note, a date, an icon or a color.")
            item("calendar", "Dates in the text", "“Dentist tomorrow 3pm” sets the date and a reminder by itself.")
            item("repeat", "Routines", "Recurring sequences, like your morning. Mono shows one step at a time.")
        }
        .themedList(t)
        .navigationTitle("How it works")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func item(_ icon: String, _ title: LocalizedStringKey, _ text: LocalizedStringKey) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: 14) {
            Image(systemName: icon).frame(width: 28).foregroundStyle(t.muted).accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 4) {
                Text(title).font(.headline)
                Text(text).font(.subheadline).foregroundStyle(t.muted)
            }
        }
        .foregroundStyle(t.fg)
        .padding(.vertical, 4)
        .accessibilityElement(children: .combine)
        .listRowBackground(t.panel)
    }
}
