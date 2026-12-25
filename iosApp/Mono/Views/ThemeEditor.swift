import MonoCore
import SwiftUI

/// The parts of a custom theme that can be edited here; the rest (e.g. the web app's wallpaper) stays as it is.
struct ThemeDraft {
    var name, mode, font: String
    var accents, backgrounds: [String: String]
}

extension AppModel {
    func change(_ themeId: String, _ edit: (inout ThemeDraft) -> Void) {
        guard let old = themes.first(where: { $0.id == themeId }) else { return }
        var d = ThemeDraft(name: old.name, mode: old.mode, font: old.font, accents: old.accents, backgrounds: old.backgrounds)
        edit(&d)
        save(CustomTheme(
            id: old.id, name: d.name, base: old.base, variant: old.variant, mode: d.mode, font: d.font, accents: d.accents, backgrounds: d.backgrounds
        ))
    }
}

/// Name, lettering and colours of a theme of one's own. Every change shows at once.
struct ThemeEditor: View {
    let id: String
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss
    @State private var name = ""

    var body: some View {
        Form {
            if let own = model.themes.first(where: { $0.id == id }), let base = Theme.base(own) {
                let font = own.font
                Section("Name") {
                    TextField("Name", text: $name)
                        .onChange(of: name) { _, new in
                            if !new.trimmingCharacters(in: .whitespaces).isEmpty { model.change(id) { $0.name = new } }
                        }
                        .accessibilityIdentifier("themeName")
                }
                .listRowBackground(t.panel)
                Section("Font of the task") {
                    Picker("Font", selection: Binding { font } set: { new in model.change(id) { $0.font = new } }) {
                        ForEach(fonts(own.font), id: \.self) { Text(fontName($0)).tag($0) }
                    }
                }
                .listRowBackground(t.panel)
                colors("Light colors", own, base.light)
                colors("Dark colors", own, base.dark)
                Section {
                    Button("Delete theme", role: .destructive) { delete(own) }.foregroundStyle(t.danger)
                } footer: {
                    Text("Based on \(base.name)").foregroundStyle(t.muted)
                }
                .listRowBackground(t.panel)
            }
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("Your own theme")
        .navigationBarTitleDisplayMode(.inline)
        .onAppear { name = model.themes.first { $0.id == id }?.name ?? "" }
    }

    private func colors(_ title: LocalizedStringKey, _ own: CustomTheme, _ base: ThemeTokens) -> some View {
        let now = base.changed(accent: Hex(own.accents[base.id]), background: Hex(own.backgrounds[base.id]))
        return Section(title) {
            ColorPicker("Next step", selection: Binding { now.step } set: { new in
                model.change(id) { $0.accents[base.id] = Hex(new).text }
            }, supportsOpacity: false)
            ColorPicker("Background", selection: Binding { now.bg } set: { new in
                model.change(id) { $0.backgrounds[base.id] = Hex(new).text }
            }, supportsOpacity: false)
            if own.accents[base.id] != nil || own.backgrounds[base.id] != nil {
                Button("Back to the theme’s colors") {
                    model.change(id) {
                        $0.accents[base.id] = nil
                        $0.backgrounds[base.id] = nil
                    }
                }
            }
        }
        .listRowBackground(t.panel)
    }

    /// The font chosen in the web app stays in the list, even if this app doesn't have it.
    private func fonts(_ current: String) -> [String] {
        ThemeTokens.fontChoices.contains(current) ? ThemeTokens.fontChoices : ThemeTokens.fontChoices + [current]
    }

    private func fontName(_ name: String) -> String {
        switch name {
        case "Theme": String(localized: "From the theme")
        case "Standard": String(localized: "iPhone font")
        case "Grotesk": "Space Grotesk"
        case "Instrument": "Instrument Serif"
        case "Mono": "Monospace"
        default: name
        }
    }

    private func delete(_ own: CustomTheme) {
        if settings.theme == own.id { settings.theme = own.base }
        model.delete(own) { settings.theme = $0 }
        dismiss()
    }
}

extension Theme {
    /// A tile with several styles (Bauhaus) shows its first one here; a copy has to say which. Nil for all others.
    static func firstStyle(_ id: String) -> String? {
        styles.contains { $0.id.hasPrefix(id + ".") } ? all.first { $0.id == id }?.light.id : nil
    }
}
