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
                    Picker("Mode", selection: $settings.simple) {
                        Text("Simple").tag(true)
                        Text("With focus").tag(false)
                    }
                    .pickerStyle(.segmented)
                    .accessibilityIdentifier("mode")
                    Toggle("Routines", isOn: $settings.routinesOn).tint(.green).accessibilityIdentifier("routinesOn")
                } footer: {
                    Text(settings.simple ? "Only one list of tasks." : "One task at a time, with timer and board.").foregroundStyle(t.muted)
                }
                .listRowBackground(t.panel)
                if settings.simple { list }
                Section {
                    NavigationLink { AppearanceView() } label: {
                        LabeledContent("Appearance", value: model.theme(settings.theme, settings).name)
                    }
                    .accessibilityIdentifier("appearance")
                    NavigationLink { SyncView() } label: {
                        LabeledContent("Devices & sync", value: model.sync.phase == "off" ? String(localized: "Off") : String(localized: "On"))
                    }
                    .accessibilityIdentifier("sync")
                }
                .listRowBackground(t.panel)
                if !settings.simple { focus }
                Section {
                    NavigationLink("Notifications") { NotificationsView() }.accessibilityIdentifier("notifications")
                    if !settings.simple || settings.routinesOn {
                        Toggle("Keep the display on while a timer runs", isOn: $settings.stayAwake).tint(.green)
                    }
                    Button("Language") { open(UIApplication.openSettingsURLString) }
                }
                .listRowBackground(t.panel)
                #if FOCUS_LOCK
                FocusLockSection()
                #endif
                Section {
                    NavigationLink("How it works") { HelpView() }
                    Link("Help & contact", destination: page("support"))
                    Link("Send feedback", destination: feedback)
                    ShareLink(item: URL(string: Self.site)!, message: Text("One task at a time:")) { Text("Recommend Mono") }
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
                    let old = settings.snapshot()
                    model.resetAll { settings.restore(old) }
                    settings.reset()
                }
            } message: {
                Text("Deletes all tasks and settings on this iPhone and turns sync off here. Data on the sync server stays; you can delete it under Devices & sync first.")
            }
        }
    }

    @ViewBuilder private var focus: some View {
        @Bindable var settings = settings
        Section("Focus timer") {
            Toggle("Timer on Start", isOn: $settings.timerOn).tint(.green)
            if settings.timerOn {
                Stepper(value: minutes(forBreak: false), in: 5...240, step: 5) {
                    LabeledContent("Focus", value: "\(model.state.focusMin) min")
                }
                Stepper(value: minutes(forBreak: true), in: 1...60) {
                    LabeledContent("Break", value: "\(model.state.breakMin) min")
                }
            }
        }
        .listRowBackground(t.panel)
        if settings.timerOn {
            Section {
                Toggle("Timer in the Dynamic Island", isOn: $settings.liveTimer).tint(.green).accessibilityIdentifier("liveTimer")
                if settings.liveTimer {
                    Toggle("Task on the Lock Screen", isOn: $settings.taskWhenLocked).tint(.green).accessibilityIdentifier("taskWhenLocked")
                }
            } footer: {
                Text("The running timer is also on the Lock Screen. Without the task, it only shows the time there.").foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
        }
        Section {
            Toggle("Show the next task on Start", isOn: $settings.upNext).tint(.green)
            Toggle("Show Someday", isOn: $settings.somedayOn).tint(.green).accessibilityIdentifier("somedayOn")
                .onChange(of: settings.somedayOn) { _, on in if !on { model.emptySomeday() } }
        } footer: {
            Text("Someday is for what can wait. Off: its tasks move to Next.").foregroundStyle(t.muted)
        }
        .listRowBackground(t.panel)
    }

    @ViewBuilder private var list: some View {
        @Bindable var settings = settings
        Section("Your list") {
            Toggle("Show Someday", isOn: $settings.simpleLater).tint(.green).accessibilityIdentifier("simpleLater")
            Toggle("Show completed tasks", isOn: $settings.simpleDone).tint(.green)
            Picker("New tasks", selection: $settings.simpleOnTop) {
                Text("Top").tag(true)
                Text("Bottom").tag(false)
            }
            Picker("Size", selection: $settings.simpleLarge) {
                Text("Normal").tag(false)
                Text("Large").tag(true)
            }
        }
        .listRowBackground(t.panel)
    }

    private func open(_ settingsPage: String) {
        if let url = URL(string: settingsPage) { openURL(url) }
    }

    /// Opens the mail app; only the version and the system come along, no tasks.
    private var feedback: URL {
        let system = UIDevice.current.systemVersion, version = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? ""
        var mail = URLComponents()
        mail.scheme = "mailto"
        mail.path = "info249@proton.me"
        mail.queryItems = [
            URLQueryItem(name: "subject", value: String(localized: "Feedback on Mono")),
            URLQueryItem(name: "body", value: "\n\n---\nMono \(version), iOS \(system)"),
        ]
        return mail.url!
    }

    private func minutes(forBreak: Bool) -> Binding<Int> {
        Binding { Int(forBreak ? model.state.breakMin : model.state.focusMin) } set: { model.setMinutes($0, forBreak: forBreak) }
    }
}

struct HelpView: View {
    @Environment(\.theme) private var t

    var body: some View {
        List {
            FlowPicture().padding(.vertical, 8).listRowBackground(t.panel)
            item("play", "Focus", "Start the focus timer and stay with the one task. Tap the time to change the minutes.")
            item("moon.zzz", "Calm view", "After half a minute of focus everything but the task steps back. Or double-tap next to the task. A tap brings it back.")
            item("textformat.size", "Size", "Pinch the task with two fingers. More under Settings, Appearance.")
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

/// Which notifications Mono sends, and whether they make a sound. Only on this iPhone.
struct NotificationsView: View {
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.openURL) private var openURL

    var body: some View {
        @Bindable var settings = settings
        Form {
            Section {
                if !settings.simple {
                    Toggle("Focus time is over", isOn: wants(.focus))
                    Toggle("The break is over", isOn: wants(.break))
                }
                if settings.routinesOn {
                    Toggle("A routine step is over", isOn: wants(.step))
                    Toggle("A planned routine is due", isOn: wants(.rout))
                }
                Toggle("Reminder for a task", isOn: wants(.due)).accessibilityIdentifier("noteDue")
            }
            .listRowBackground(t.panel)
            Section {
                Toggle("Sound", isOn: $settings.sound)
                Button("Notifications in iOS Settings") {
                    if let url = URL(string: UIApplication.openNotificationSettingsURLString) { openURL(url) }
                }
            } footer: {
                Text("If nothing arrives, check whether iOS allows Mono to send notifications.").foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
        }
        .tint(.green)
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("Notifications")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func wants(_ kind: DeviceSettings.Note) -> Binding<Bool> {
        Binding { !settings.notesOff.contains(kind.rawValue) } set: { on in
            settings.notesOff = settings.notesOff.filter { $0 != kind.rawValue } + (on ? [] : [kind.rawValue])
        }
    }
}
