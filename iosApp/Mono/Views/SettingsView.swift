import MonoCore
import SwiftUI

struct SettingsView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    HStack(spacing: 12) {
                        mode("Simple", "Only one list of tasks.", "list.bullet", simple: true)
                        mode("With focus", "One task at a time, with timer and board.", "timer", simple: false)
                    }
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(6)   // iOS rounds the row more than the cards and would cut off their corners
                }
                .listRowInsets(EdgeInsets())
                .listRowBackground(Color.clear)
                Section {
                    if settings.simple {
                        NavigationLink { ListOptionsView() } label: { row("List", "list.bullet", 0xFF6B2C) }.accessibilityIdentifier("listOptions")
                    } else {
                        NavigationLink { StartOptionsView() } label: { row("Focus", "scope", 0xFF6B2C) }.accessibilityIdentifier("startOptions")
                        NavigationLink { BoardOptionsView() } label: { row("Board", "rectangle.split.3x1", 0xF5A623) }.accessibilityIdentifier("boardOptions")
                    }
                    NavigationLink { RoutineOptionsView() } label: {
                        LabeledContent { Text(settings.routinesOn ? "On" : "Off") } label: { row("Routines", "repeat", 0x5E5CE6) }
                    }
                    .accessibilityIdentifier("routineOptions")
                }
                .listRowBackground(t.panel)
                Section {
                    NavigationLink { AppearanceView() } label: {
                        LabeledContent { Text(model.theme(settings.theme, settings).name) } label: { row("Appearance", "circle.lefthalf.filled", 0x0A84FF) }
                    }
                    .accessibilityIdentifier("appearance")
                    NavigationLink { NotificationsView() } label: { row("Notifications", "bell", 0xE5383B) }.accessibilityIdentifier("notifications")
                }
                .listRowBackground(t.panel)
                #if FOCUS_LOCK
                FocusLockSection()
                #endif
                Section {
                    NavigationLink { SyncView() } label: {
                        LabeledContent { Text(model.sync.phase == "off" ? "Off" : "On") } label: { row("Devices & sync", "arrow.triangle.2.circlepath", 0x30B158) }
                    }
                    .accessibilityIdentifier("sync")
                    NavigationLink { ShareView() } label: { row("Share Mono", "square.and.arrow.up", 0xE0457B) }.accessibilityIdentifier("share")
                    NavigationLink { GeneralView() } label: { row("General", "gearshape", 0x8E8E93) }.accessibilityIdentifier("general")
                    NavigationLink { AboutView() } label: { row("Help & feedback", "questionmark.circle", 0xAF52DE) }.accessibilityIdentifier("help")
                }
                .listRowBackground(t.panel)
            }
            .foregroundStyle(t.fg)
            .themedList(t)
            .navigationTitle("Settings")
        }
    }

    /// The web app's rows: a white icon on its own colour.
    private func row(_ title: LocalizedStringKey, _ icon: String, _ color: UInt32) -> some View {
        HStack(spacing: 12) {
            Image(systemName: icon)
                .font(.system(size: 15, weight: .semibold))
                .foregroundStyle(.white)
                .frame(width: 30, height: 30)
                .background(Color(hex: color << 8 | 255), in: .rect(cornerRadius: 8))
                .accessibilityHidden(true)
            Text(title)
        }
    }

    private func mode(_ title: LocalizedStringKey, _ detail: LocalizedStringKey, _ icon: String, simple: Bool) -> some View {
        let isOn = settings.simple == simple
        return Button { settings.simple = simple } label: {
            VStack(alignment: .leading, spacing: 6) {
                Image(systemName: icon).font(.title3).accessibilityHidden(true)
                Text(title).font(.headline)
                Text(detail).font(.footnote).foregroundStyle(t.muted).multilineTextAlignment(.leading)
                Spacer(minLength: 0)
            }
            .foregroundStyle(t.fg)
            .padding(14)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            .background(t.panel, in: .rect(cornerRadius: 14))
            .overlay(RoundedRectangle(cornerRadius: 14).strokeBorder(isOn ? t.fg : t.edge, lineWidth: isOn ? 2.5 : 1))
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(title)
        .accessibilityHint(detail)
        .accessibilityAddTraits(isOn ? .isSelected : [])
    }
}

/// What Start shows, and how long focus and break are.
private struct StartOptionsView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t

    var body: some View {
        @Bindable var settings = settings
        Form {
            Section {
                FocusOptions()
            } footer: {
                Text("One task at a time. The timer is an extra: it counts while you work. A date shows when a task is due.").foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
            if settings.timerOn {
                Section("Focus timer") {
                    Stepper(value: minutes(forBreak: false), in: 5...240, step: 5) {
                        LabeledContent("Focus", value: "\(model.state.focusMin) min")
                    }
                    Stepper(value: minutes(forBreak: true), in: 1...60) {
                        LabeledContent("Break", value: "\(model.state.breakMin) min")
                    }
                }
                .listRowBackground(t.panel)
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
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("Focus")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func minutes(forBreak: Bool) -> Binding<Int> {
        Binding { Int(forBreak ? model.state.breakMin : model.state.focusMin) } set: { model.setMinutes($0, forBreak: forBreak) }
    }
}

/// A page with the options that the screen itself also has in its menu.
private struct OptionsPage<Content: View>: View {
    let title: LocalizedStringKey
    @ViewBuilder let content: Content
    @Environment(\.theme) private var t

    var body: some View {
        Form { content.listRowBackground(t.panel) }
            .foregroundStyle(t.fg)
            .themedList(t)
            .navigationTitle(title)
            .navigationBarTitleDisplayMode(.inline)
    }
}

private struct ListOptionsView: View {
    var body: some View { OptionsPage(title: "List") { Section { ListOptions() } } }
}

private struct BoardOptionsView: View {
    @Environment(\.theme) private var t

    var body: some View {
        OptionsPage(title: "Board") {
            Section {
                BoardOptions()
            } footer: {
                Text("Someday is for what can wait. Off: its tasks move to Next.").foregroundStyle(t.muted)
            }
        }
    }
}

private struct RoutineOptionsView: View {
    @Environment(DeviceSettings.self) private var settings

    var body: some View {
        @Bindable var settings = settings
        OptionsPage(title: "Routines") {
            Section { Toggle("Show routines", isOn: $settings.routinesOn).tint(.green).accessibilityIdentifier("routinesOn") }
            if settings.routinesOn {
                Section("While one is running") {
                    RunOptions()
                    LabeledContent("Text size") { RunSize() }
                }
            }
        }
    }
}

private struct GeneralView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.openURL) private var openURL
    @State private var askReset = false

    var body: some View {
        @Bindable var settings = settings
        Form {
            Section {
                Button("Language") {
                    if let url = URL(string: UIApplication.openSettingsURLString) { openURL(url) }
                }
                if !settings.simple || settings.routinesOn {
                    Toggle("Keep the display on while a timer runs", isOn: $settings.stayAwake).tint(.green)
                }
            }
            .listRowBackground(t.panel)
            Section {
                Button("Reset everything", role: .destructive) { askReset = true }.foregroundStyle(t.danger).accessibilityIdentifier("reset")
            }
            .listRowBackground(t.panel)
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("General")
        .navigationBarTitleDisplayMode(.inline)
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

/// The app itself or the page that explains it.
private struct ShareView: View {
    @Environment(\.theme) private var t

    private static let site = "https://moritz249.github.io/startpage/"
    /// de/ has the German link preview and passes on to the app, as in the web app.
    private var app: String { String(localized: "en", comment: "Language code: en or de") == "de" ? "de/" : "" }

    var body: some View {
        Form {
            Section {
                link("The app", "Opens Mono right in the browser", app).accessibilityIdentifier("shareApp")
                link("The info page", "Explains Mono, with demo and downloads (in German)", "info/").accessibilityIdentifier("shareInfo")
            }
            .listRowBackground(t.panel)
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("Share Mono")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func link(_ title: LocalizedStringKey, _ detail: LocalizedStringKey, _ path: String) -> some View {
        ShareLink(item: URL(string: Self.site + path)!, message: Text("One task at a time:")) {
            HStack(spacing: 12) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                    Text(detail).font(.footnote).foregroundStyle(t.muted)
                }
                Spacer(minLength: 0)
                Image(systemName: "square.and.arrow.up").foregroundStyle(t.muted).accessibilityHidden(true)
            }
            .contentShape(.rect)
        }
    }
}

private struct AboutView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t

    private static let site = "https://moritz249.github.io/startpage/"
    /// The pages have both languages; the part after # jumps to the right one.
    private func page(_ name: String) -> URL { URL(string: Self.site + name + "/#" + String(localized: "en", comment: "Language code: en or de"))! }
    private var version: String { Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "" }

    var body: some View {
        Form {
            Section {
                NavigationLink("How it works") { HelpView() }
                if !settings.simple {
                    Button("Show the tour again") {
                        settings.tour = 0
                        model.goTo = .start
                    }
                    .accessibilityIdentifier("showTour")
                }
                Link("Send feedback", destination: feedback)
                Link("Help & contact", destination: page("support"))
            }
            .listRowBackground(t.panel)
            Section {
                Link("Privacy", destination: page("privacy"))
                Link("Licenses", destination: page("licenses"))
            } footer: {
                Text("Version \(version)").foregroundStyle(t.muted).frame(maxWidth: .infinity).padding(.top, 12)
            }
            .listRowBackground(t.panel)
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("Help & feedback")
        .navigationBarTitleDisplayMode(.inline)
    }

    /// Opens the mail app; only the version and the system come along, no tasks.
    private var feedback: URL {
        let system = UIDevice.current.systemVersion
        var mail = URLComponents()
        mail.scheme = "mailto"
        mail.path = "info249@proton.me"
        mail.queryItems = [
            URLQueryItem(name: "subject", value: String(localized: "Feedback on Mono")),
            URLQueryItem(name: "body", value: "\n\n---\nMono \(version), iOS \(system)"),
        ]
        return mail.url!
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
