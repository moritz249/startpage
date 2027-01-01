import MonoCore
import SwiftUI

/// Everything about the look. It applies to the chosen theme; the sizes apply to all of them.
struct AppearanceView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        @Bindable var settings = settings
        let selected = model.own(settings.theme)
        Form {
            Section("Light or dark") {
                Picker("Light or dark", selection: Binding { model.mode(settings.theme, settings) } set: { model.setMode($0, settings) }) {
                    Text("Automatic").tag(DeviceSettings.Mode.auto)
                    Text("Light").tag(DeviceSettings.Mode.light)
                    Text("Dark").tag(DeviceSettings.Mode.dark)
                }
                .pickerStyle(.segmented)
            }
            .listRowBackground(t.panel)
            Section("Theme") {
                tiles((Theme.fixed + Theme.store.filter(settings.added.contains)).map { model.theme($0, settings) })
                let more = Theme.store.count - settings.added.count
                NavigationLink { ThemeStore() } label: { LabeledContent("Theme store") { if more > 0 { Text("\(more) more") } } }
                    .accessibilityIdentifier("themeStore")
                let styles = selected == nil ? Theme.styleNames(settings.theme) : []
                if !styles.isEmpty {
                    let current = settings.look.variants[settings.theme] ?? styles[0].id
                    Picker("Style", selection: Binding { current } set: { settings.look.variants[settings.theme] = $0 }) {
                        ForEach(styles, id: \.id) { Text($0.name).tag($0.id) }
                    }
                    .pickerStyle(.segmented)
                }
            }
            .listRowBackground(t.panel)
            own(selected)
            Section {
                AccentRow()
                NavigationLink { WallpaperPage() } label: { LabeledContent("Wallpaper") { Text(t.wallpaper?.title ?? "None") } }
                    .accessibilityIdentifier("wallpaper")
                NavigationLink { FontPage() } label: { LabeledContent("Font", value: ThemeTokens.fontName(model.font(settings))) }
                    .accessibilityIdentifier("font")
                NavigationLink("Icons") { IconsPage() }.accessibilityIdentifier("icons")
            } header: {
                Text("For this theme")
            }
            .listRowBackground(t.panel)
            Section("Sizes") {
                size("Task", $settings.taskScale, DeviceSettings.taskScales)
                size("Buttons", $settings.buttonScale, DeviceSettings.otherScales)
                if !settings.simple { size("Timer", $settings.timerScale, DeviceSettings.otherScales) }
                Picker("Alignment", selection: $settings.alignLeft) {
                    Text("Centered").tag(false)
                    Text("Left").tag(true)
                }
            }
            .listRowBackground(t.panel)
            AppIcons()
            if model.sync.phase != "off" {
                Section {
                    Toggle("Same on all devices", isOn: $settings.sameLook).tint(.green).accessibilityIdentifier("sameLook")
                } footer: {
                    Text("Theme, light or dark, accent color, wallpaper and font. Off: this iPhone has its own look. Turned on again, it takes over the shared one.")
                        .foregroundStyle(t.muted)
                }
                .listRowBackground(t.panel)
            }
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("Appearance")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func size(_ title: LocalizedStringKey, _ value: Binding<Double>, _ range: ClosedRange<Double>) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            LabeledContent(title, value: "\(Int((value.wrappedValue * 100).rounded())) %")
            Slider(value: value, in: range, step: 0.05) { Text(title) }
        }
    }

    // MARK: Themes

    private func own(_ selected: CustomTheme?) -> some View {
        Section {
            let own = model.themes.filter { Theme.base($0) != nil }
            if !own.isEmpty { tiles(own.map { model.theme($0.id, settings) }) }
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

    /// Starts as a copy of the current look.
    private func copy(_ own: CustomTheme?) {
        let id = model.core.createThemeId(now: Date.now.ms), theme = Theme.styled(settings.theme, settings.look.variants[settings.theme])
        model.save(CustomTheme(
            id: id, name: String(localized: "My theme \(model.themes.count + 1)"), base: own?.base ?? theme.id,
            variant: own == nil ? theme.style : own?.variant,
            mode: model.mode(settings.theme, settings).rawValue, font: model.font(settings),
            accents: own?.accents ?? settings.look.accents.filter { $0.key == theme.light.id || $0.key == theme.dark.id },
            backgrounds: own?.backgrounds ?? [:], wallpaper: model.wallpaper(settings), icons: model.icons(settings)
        ))
        settings.theme = id
    }

    private func tiles(_ themes: [Theme]) -> some View {
        LazyVGrid(columns: [GridItem(.adaptive(minimum: 92), spacing: 12)], spacing: 16) {
            ForEach(themes) { tile($0) }
        }
        .padding(.vertical, 8)
    }

    private func tile(_ theme: Theme) -> some View {
        let look = theme.mode == .dark || (theme.mode == .auto && scheme == .dark) ? theme.dark : theme.light
        let selected = settings.theme == theme.id
        return Button { settings.theme = theme.id } label: {
            VStack(spacing: 6) {
                HStack {
                    Text(verbatim: "Aa").font(look.display(19)).foregroundStyle(look.fg)
                    Spacer()
                    Circle().fill(look.step).frame(width: 14, height: 14)
                }
                .padding(12)
                .background {
                    ZStack {
                        look.bg
                        if let wallpaper = look.wallpaper { WallpaperView(wallpaper: wallpaper, t: look, settings: settings) }
                    }
                    .clipShape(.rect(cornerRadius: 10))
                }
                .overlay(RoundedRectangle(cornerRadius: 10).strokeBorder(selected ? t.fg : t.edge, lineWidth: selected ? 2.5 : 1))
                Text(theme.name).font(.caption).fontWeight(selected ? .semibold : .regular).foregroundStyle(t.fg)
            }
        }
        .buttonStyle(.plain)
        .accessibilityLabel(theme.name)
        .accessibilityIdentifier("theme-\(theme.id)")
        .accessibilityAddTraits(selected ? .isSelected : [])
    }
}

/// The icon on the Home Screen, in the colours of some themes. iOS itself switches between light, dark and tinted, and tells about
/// every change; so it only changes here, not with the theme.
private struct AppIcons: View {
    @Environment(\.theme) private var t
    @State private var current = UIApplication.shared.alternateIconName

    /// Nil is the main icon, in blue. The others are drawn by iosApp/app-icons.mjs.
    private static let all: [(name: String?, title: String)] = [
        (nil, String(localized: "Blue")), ("AppIconPapier", "Papier"), ("AppIconSignal", "Signal"), ("AppIconFlieder", "Flieder"), ("AppIconRevue", "Revue"),
        ("AppIconKoenigsblau", String(localized: "Royal blue")), ("AppIconDunkelrot", String(localized: "Dark red")),
    ]

    var body: some View {
        if UIApplication.shared.supportsAlternateIcons {
            Section {
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 76), spacing: 8)], spacing: 12) {
                    ForEach(Self.all, id: \.title) { icon in tile(icon.name, icon.title) }
                }
                .padding(.vertical, 8)
            } header: {
                Text("App icon")
            } footer: {
                Text("In dark mode, iOS shows each icon in its dark form.").foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
        }
    }

    private func tile(_ name: String?, _ title: String) -> some View {
        let isOn = current == name
        return Button { choose(name) } label: {
            VStack(spacing: 6) {
                Image((name ?? "AppIcon") + "Preview")
                    .resizable()
                    .frame(width: 60, height: 60)
                    .clipShape(.rect(cornerRadius: 14))
                    .overlay(RoundedRectangle(cornerRadius: 14).strokeBorder(t.edge))
                    .padding(4)
                    .overlay { if isOn { RoundedRectangle(cornerRadius: 18).strokeBorder(t.fg, lineWidth: 2.5) } }
                Text(title).font(.caption).fontWeight(isOn ? .semibold : .regular).foregroundStyle(t.fg)
            }
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(title)
        .accessibilityIdentifier("icon-\(name ?? "AppIcon")")
        .accessibilityAddTraits(isOn ? .isSelected : [])
    }

    private func choose(_ name: String?) {
        guard name != current else { return }
        Task {
            try? await UIApplication.shared.setAlternateIconName(name)
            current = UIApplication.shared.alternateIconName   // unchanged if iOS refused
        }
    }
}

/// The colour of the next step: the theme's own, some suggestions, or any other. Light and dark each have theirs.
private struct AccentRow: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t

    var body: some View {
        let base = model.own(settings.theme).flatMap { Theme.base($0) } ?? Theme.styled(settings.theme, settings.look.variants[settings.theme])
        let plain = t.id == base.dark.id ? base.dark : base.light
        let now = model.accent(t.id, settings)
        VStack(alignment: .leading, spacing: 4) {
            Text("Accent color")
            LazyVGrid(columns: [GridItem(.adaptive(minimum: 44), spacing: 4)], alignment: .leading, spacing: 4) {
                circle(plain.step, nil, isOn: now == nil).accessibilityLabel("From the theme")
                ForEach(t.accentChoices, id: \.text) { color in circle(Color(color), color, isOn: now == color).accessibilityLabel(color.text) }
                ColorPicker("Another color", selection: Binding { t.step } set: { model.setAccent(Hex($0), for: t.id, settings) }, supportsOpacity: false)
                    .labelsHidden()
                    .frame(width: 44, height: 44)
            }
        }
        .padding(.vertical, 4)
    }

    private func circle(_ color: Color, _ value: Hex?, isOn: Bool) -> some View {
        Button { model.setAccent(value, for: t.id, settings) } label: {
            Circle().fill(color)
                .overlay(Circle().strokeBorder(t.edge))
                .frame(width: 30, height: 30)
                .padding(4)
                .overlay { if isOn { Circle().strokeBorder(t.fg, lineWidth: 2.5) } }
                .frame(width: 44, height: 44)
                .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(isOn ? .isSelected : [])
    }
}

private struct WallpaperPage: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.accessibilityReduceMotion) private var calm

    var body: some View {
        @Bindable var settings = settings
        let moves = settings.wallpaperMoves && !calm
        Form {
            // As on Start, and moving; the small ones stand still
            Section {
                ZStack {
                    t.bg
                    if let wallpaper = t.wallpaper {
                        WallpaperView(wallpaper: wallpaper, t: t, settings: settings, moves: moves).id("\(wallpaper.rawValue) \(moves) \(settings.wallpaperSpeed)")
                    }
                    Text(model.state.focus ?? String(localized: "One task at a time")).font(t.display(28)).multilineTextAlignment(.center).lineLimit(3).padding(20)
                }
                .frame(height: 260)
                .accessibilityHidden(true)
            }
            .listRowInsets(EdgeInsets())
            Section {
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 92), spacing: 12)], spacing: 16) {
                    tile(nil)
                    ForEach(Wallpaper.allCases, id: \.self) { tile($0) }
                }
                .padding(.vertical, 8)
            }
            .listRowBackground(t.panel)
            Section {
                choice("Strength", ["Soft", "Normal", "Strong"], DeviceSettings.wallpaperStrengths, $settings.wallpaperStrength)
                Toggle("Move the background", isOn: $settings.wallpaperMoves).tint(.green)
                if settings.wallpaperMoves {
                    choice("Speed", ["Calm", "Medium", "Lively"], DeviceSettings.wallpaperSpeeds, $settings.wallpaperSpeed)
                }
            } footer: {
                Text("On Start and in routines. Always still if iOS is set to reduce motion.").foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("Wallpaper")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func choice(_ title: LocalizedStringKey, _ names: [LocalizedStringKey], _ values: [Double], _ value: Binding<Double>) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(title).accessibilityHidden(true)
            Picker(title, selection: value) {
                ForEach(values.indices, id: \.self) { Text(names[$0]).tag(values[$0]) }
            }
            .pickerStyle(.segmented)
        }
        .padding(.vertical, 4)
    }

    private func tile(_ wallpaper: Wallpaper?) -> some View {
        let isOn = t.wallpaper == wallpaper
        return Button { model.setWallpaper(wallpaper?.rawValue, settings) } label: {
            VStack(spacing: 6) {
                ZStack {
                    t.bg
                    if let wallpaper { WallpaperView(wallpaper: wallpaper, t: t, settings: settings) }
                }
                .frame(height: 120)
                .clipShape(.rect(cornerRadius: 10))
                .overlay(RoundedRectangle(cornerRadius: 10).strokeBorder(isOn ? t.fg : t.edge, lineWidth: isOn ? 2.5 : 1))
                Text(wallpaper?.title ?? "None").font(.caption).fontWeight(isOn ? .semibold : .regular)
            }
        }
        .buttonStyle(.plain)
        .accessibilityIdentifier("wallpaper-\(wallpaper?.rawValue ?? "none")")
        .accessibilityAddTraits(isOn ? .isSelected : [])
    }
}

private struct FontPage: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t

    var body: some View {
        Form {
            Section {
                ForEach(ThemeTokens.fontChoices, id: \.self) { row($0) }
            }
            .listRowBackground(t.panel)
            Section {
                ForEach(ThemeTokens.easyFonts.filter { $0 != "OpenDyslexic" || ThemeTokens.webFonts.contains($0) }, id: \.self) { row($0) }
            } header: {
                Text("Extra easy to read")
            } footer: {
                VStack(alignment: .leading, spacing: 6) {
                    Text("Atkinson: similar characters such as I, l and 1 look clearly different. Lexend: wide, calm letters with more space.")
                    Text("OpenDyslexic: letters with a heavier bottom. Some people with dyslexia like it; in studies it does not improve reading on average.")
                    Text("These apply to your tasks and notes everywhere, not only to the large task.")
                }
                .foregroundStyle(t.muted)
            }
            .listRowBackground(t.panel)
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("Font")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func row(_ name: String) -> some View {
        let isOn = model.font(settings) == name
        let base = model.own(settings.theme).flatMap { Theme.base($0) } ?? Theme.styled(settings.theme, settings.look.variants[settings.theme])
        return Button { model.setFont(name, settings) } label: {
            HStack {
                Text(ThemeTokens.fontName(name)).font(base.light.lettered(name).display(20)).foregroundStyle(t.fg)
                Spacer()
                if isOn { Image(systemName: "checkmark").foregroundStyle(t.fg) }
            }
            .frame(minHeight: 44)
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .accessibilityIdentifier("font-\(name)")
        .accessibilityAddTraits(isOn ? .isSelected : [])
    }
}

private struct IconsPage: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t

    var body: some View {
        let now = model.icons(settings), isKiosk = t.id.hasPrefix("kiosk")
        let isOff = now.isOff, emoji = now.emoji, shapes = now.shapes
        Form {
            Section {
                Toggle("Show icons", isOn: Binding { !isOff } set: { model.setIcons(settings, off: !$0) }).accessibilityIdentifier("showIcons")
                if !isOff {
                    Toggle("Emojis instead of icons 🏠 ☕ 🎯", isOn: Binding { emoji || isKiosk } set: { model.setIcons(settings, emoji: $0) })
                        .disabled(isKiosk)
                        .accessibilityIdentifier("emoji")
                }
                Toggle("Shapes on the buttons ● ▲ ■", isOn: Binding { shapes } set: { model.setIcons(settings, shapes: $0) })
            } footer: {
                if isKiosk { Text("Kiosk always shows emojis.").foregroundStyle(t.muted) }
            }
            .listRowBackground(t.panel)
        }
        .tint(.green)
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("Icons")
        .navigationBarTitleDisplayMode(.inline)
    }
}
