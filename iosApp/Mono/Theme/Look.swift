import MonoCore
import SwiftUI

/// How icons appear in a theme.
nonisolated enum IconMode { case off, line, emoji }

/// The look as it is on this iPhone: the chosen theme with its choices, whether one of Mono's or one of your own. A theme of
/// your own keeps its choices in itself (synced with it), all others in the settings of this iPhone.
extension AppModel {
    /// The theme with this id: one of Mono's or one of your own. Papier if it is gone.
    func theme(_ id: String, _ settings: DeviceSettings) -> Theme {
        if let own = own(id), let theme = Theme(own, settings) { return theme }
        let base = Theme.styled(id, settings.look.variants[id]), choice = settings.look.choices[base.id]
        func tokens(_ t: ThemeTokens) -> ThemeTokens {
            t.lettered(choice?.font ?? "Theme").changed(accent: Hex(settings.look.accents[t.id]), background: nil)
                .showing(wallpaper: choice?.wallpaper, icons: t.icons(settings.iconChoice(for: base.id)), shapes: settings.shapes, strength: settings.wallpaperStrength)
        }
        return Theme(id: base.id, name: base.name, light: tokens(base.light), dark: tokens(base.dark), mode: mode(id, settings))
    }

    func own(_ id: String) -> CustomTheme? { themes.first { $0.id == id } }

    func mode(_ id: String, _ settings: DeviceSettings) -> DeviceSettings.Mode {
        (own(id)?.mode ?? settings.look.choices[id]?.mode).flatMap { DeviceSettings.Mode(rawValue: $0) } ?? settings.mode
    }

    func font(_ settings: DeviceSettings) -> String { own(settings.theme)?.font ?? settings.look.choices[settings.theme]?.font ?? "Theme" }

    func wallpaper(_ settings: DeviceSettings) -> String? {
        if let own = own(settings.theme) { return own.wallpaper }
        return settings.look.choices[settings.theme]?.wallpaper
    }

    /// The accent colour chosen for the light or dark form, nil = the theme's own.
    func accent(_ id: String, _ settings: DeviceSettings) -> Hex? { Hex(own(settings.theme)?.accents[id] ?? (own(settings.theme) == nil ? settings.look.accents[id] : nil)) }

    func icons(_ settings: DeviceSettings) -> IconChoice { own(settings.theme)?.icons ?? settings.iconChoice(for: settings.theme) }

    // MARK: Changing it

    func setMode(_ mode: DeviceSettings.Mode, _ settings: DeviceSettings) {
        if own(settings.theme) != nil { change(settings.theme) { $0.mode = mode.rawValue } } else { settings.look.choices[settings.theme, default: .init()].mode = mode.rawValue }
    }

    func setFont(_ font: String, _ settings: DeviceSettings) {
        if own(settings.theme) != nil { change(settings.theme) { $0.font = font } } else { settings.look.choices[settings.theme, default: .init()].font = font }
    }

    func setWallpaper(_ name: String?, _ settings: DeviceSettings) {
        if own(settings.theme) != nil { change(settings.theme) { $0.wallpaper = name } } else { settings.look.choices[settings.theme, default: .init()].wallpaper = name }
    }

    func setAccent(_ color: Hex?, for id: String, _ settings: DeviceSettings) {
        if own(settings.theme) != nil { change(settings.theme) { $0.accents[id] = color?.text } } else { settings.look.accents[id] = color?.text }
    }

    func setIcons(_ settings: DeviceSettings, off: Bool? = nil, emoji: Bool? = nil, shapes: Bool? = nil) {
        if own(settings.theme) != nil {
            let now = icons(settings)
            let new = IconChoice(isOff: off ?? now.isOff, emoji: emoji ?? now.emoji, shapes: shapes ?? now.shapes)
            return change(settings.theme) { $0.icons = new }
        }
        if let off { settings.iconsOff = off }
        if let shapes { settings.shapes = shapes }
        if let emoji {
            if settings.theme == "anksbanks" { settings.emojiAnks = emoji } else { settings.emoji = emoji }
        }
    }

    // MARK: The same on all devices

    var sharedLook: SharedLook? {
        _ = state
        return core.sharedLook()
    }

    /// Sends the look of this iPhone to the other devices. The core ignores it if nothing changed.
    func shareLook(_ settings: DeviceSettings) {
        guard settings.sameLook else { return }
        let id = settings.theme
        guard own(id) == nil else {
            return share(SharedLook(at: 0, theme: id, variant: nil, mode: "auto", wallpaper: nil, font: "Theme", accents: [:]))
        }
        let theme = Theme.styled(id, settings.look.variants[id])
        share(SharedLook(
            at: 0, theme: id, variant: theme.style, mode: mode(id, settings).rawValue, wallpaper: wallpaper(settings), font: font(settings),
            accents: settings.look.accents.filter { $0.key == theme.light.id || $0.key == theme.dark.id }
        ))
    }

    /// Takes over the look chosen last on any device. A theme this version doesn't know is left alone (and still passed on).
    func takeLook(_ settings: DeviceSettings) {
        guard settings.sameLook, let new = sharedLook else { return }
        if own(new.theme) != nil {
            if settings.theme != new.theme { settings.theme = new.theme }
            return
        }
        guard Theme.all.contains(where: { $0.id == new.theme }) else { return }
        var look = settings.look
        look.choices[new.theme] = .init(mode: new.mode, wallpaper: new.wallpaper, font: new.font)
        if let variant = new.variant { look.variants[new.theme] = variant }
        let theme = Theme.styled(new.theme, look.variants[new.theme])
        for id in [theme.light.id, theme.dark.id] { look.accents[id] = new.accents[id] }
        if settings.theme != new.theme { settings.theme = new.theme }
        if settings.look != look { settings.look = look }
    }
}

extension DeviceSettings {
    /// What this iPhone uses in themes that have no choice of their own.
    func iconChoice(for theme: String) -> IconChoice {
        IconChoice(isOff: iconsOff, emoji: theme == "anksbanks" ? emojiAnks : emoji, shapes: shapes)
    }
}

nonisolated extension Theme {
    /// A theme in one of its styles; themes without styles stay as they are.
    static func styled(_ id: String, _ variant: String?) -> Theme {
        let base = named(id)
        guard let variant, let other = styles.first(where: { $0.id == base.id + "." + variant }) else {
            var first = base
            first.style = styleNames(base.id).first?.id
            return first
        }
        return Theme(id: base.id, name: base.name, light: other.light, dark: other.dark, style: variant)
    }

    /// The styles to choose from, empty if there is only one.
    static func styleNames(_ id: String) -> [(id: String, name: String)] {
        let more = styles.filter { $0.id.hasPrefix(id + ".") }
        guard !more.isEmpty, let first = all.first(where: { $0.id == id })?.light.id else { return [] }
        return [(first, first.prefix(1).uppercased() + first.dropFirst())] + more.map { (String($0.id.dropFirst(id.count + 1)), $0.name) }
    }
}

nonisolated extension ThemeTokens {
    func showing(wallpaper: String?, icons: IconMode, shapes: Bool, strength: Double) -> ThemeTokens {
        var t = self
        t.wallpaper = wallpaper.flatMap { Wallpaper(rawValue: $0) }
        t.icons = icons
        t.shapes = shapes
        // Quiet text stays readable on a strong pattern
        if strength > 1 && t.wallpaper != nil { t.muted = t.fg.opacity(0.85) }
        return t
    }

    /// Kiosk is the emoji theme: always on there.
    func icons(_ choice: IconChoice) -> IconMode {
        choice.isOff ? .off : choice.emoji || id.hasPrefix("kiosk") ? .emoji : .line
    }

    /// Suggested accent colours, the same as in the web app.
    var accentChoices: [Hex] {
        let papier = id.hasPrefix("papier"), kiosk = id.hasPrefix("kiosk")
        let list = switch (papier, kiosk, dark) {
        case (true, _, false): ["#9b7fd4", "#8f1d2c", "#e6c229", "#4f7a52", "#2f5fd0"]
        case (true, _, true): ["#c4b0f0", "#e0707f", "#f5e36b", "#9cc49a", "#86a8f0"]
        case (_, true, _): ["#f05a28", "#8b5cf6", "#ff4fa3", "#2a63f2"]
        case (_, _, false): ["#c93a26", "#ea7a1a", "#d9a400", "#2f8f46", "#2457e6", "#7c4ddb", "#d63a83"]
        default: ["#ff6b57", "#ffa04d", "#f5d547", "#5fd37a", "#6d93ff", "#b392ff", "#ff7ab8"]
        }
        return list.compactMap { Hex($0) }
    }
}
