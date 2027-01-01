import MonoCore
import SwiftUI

nonisolated extension Color {
    init(_ hex: Hex) { self.init(hex: hex.rgba) }
}

extension Hex {
    /// The colour a colour picker returned, without its opacity.
    init(_ color: Color) {
        var r: CGFloat = 0, g: CGFloat = 0, b: CGFloat = 0, a: CGFloat = 0
        UIColor(color).getRed(&r, green: &g, blue: &b, alpha: &a)
        func part(_ x: CGFloat) -> Int { Int((min(1, max(0, x)) * 255).rounded()) }
        self.init(r: part(r), g: part(g), b: part(b))
    }
}

nonisolated extension ThemeTokens {
    /// With an own colour for the next step and an own background. Text, lines and surfaces are mixed from the background,
    /// so everything stays readable (`themeVars` in the web app).
    func changed(accent: Hex?, background: Hex?) -> ThemeTokens {
        var t = self
        let onePattern = step == pattern
        if let bg = background {
            let text = bg.readable
            t.dark = text == .white
            if step == fg {   // themes without a colour of their own: the next step is as dark as the text
                t.step = Color(text)
                t.stepFg = Color(bg)
            }
            if pattern == fg { t.pattern = Color(text) }
            t.bg = Color(bg)
            t.fg = Color(text)
            t.muted = Color(bg.muted)
            let list = ListColors(background: bg)
            (t.page, t.panel, t.line, t.edge, t.button) = (Color(list.page), Color(list.panel), Color(list.line), Color(list.edge), Color(list.button))
        }
        if let accent {
            t.step = Color(accent)
            t.stepFg = Color(accent.readable)
            if onePattern { t.pattern = t.step }
        }
        return t
    }

    /// With another lettering; names as in the web app. One this app doesn't have leaves the theme's own.
    func lettered(_ name: String) -> ThemeTokens {
        guard let choice = Self.fonts[name] else { return self }
        var t = self
        t.easyFont = Self.easyFonts.contains(name)
        // Without the file: Fraunces comes closest to Basteleur
        if name == "Basteleur" && !Self.webFonts.contains(name) { return lettered("Fraunces") }
        if name == "OpenDyslexic" && !Self.webFonts.contains(name) { return self }
        t.font = choice.family
        t.weight = choice.weight
        return t
    }

    private static let fonts: [String: (family: String?, weight: Double)] = [
        "Standard": (nil, 600), "Grotesk": ("SpaceGrotesk", 600), "Instrument": ("InstrumentSerif", 400), "Syne": ("Syne", 700),
        "Fraunces": ("Fraunces", 560), "Basteleur": ("Basteleur", 700), "Serif": ("Serif", 600), "Elegant": ("Palatino", 600), "Mono": ("Mono", 600),
        "Schmal": ("Narrow", 600), "Inter": ("InterTight", 650), "Nunito": ("Nunito", 800), "Oswald": ("Oswald", 600), "Bitter": ("Bitter", 700), "Caveat": ("Caveat", 700),
        "Atkinson": ("Atkinson", 600), "Lexend": ("Lexend", 600), "OpenDyslexic": ("OpenDyslexic", 700),
    ]

    /// To choose from, in the web app's order; the easy-to-read ones separately.
    static let fontChoices = ["Theme", "Standard", "Schmal", "Serif", "Elegant", "Mono", "Grotesk", "Fraunces", "Instrument", "Syne", "Basteleur",
                              "Inter", "Nunito", "Oswald", "Bitter", "Caveat"]
    static let easyFonts = ["Atkinson", "Lexend", "OpenDyslexic"]

    static func fontName(_ name: String) -> String {
        switch name {
        case "Theme": String(localized: "From the theme")
        case "Standard": String(localized: "iPhone font")
        case "Schmal": String(localized: "Narrow")
        case "Elegant": String(localized: "Elegant")
        case "Grotesk": "Space Grotesk"
        case "Instrument": "Instrument Serif"
        case "Mono": "Monospace"
        default: name
        }
    }
}

extension ThemeTokens {
    /// For the tinted card of Now: quiet and red text with a bit more of the text colour, until they have 4.5 : 1 there, too.
    var onTint: ThemeTokens {
        let ground = Hex(panel).mixed(Hex(step), Card.tint)
        func readable(_ color: Color) -> Color {
            let hex = Hex(color)
            return hex.contrast(ground) < 4.5 ? Color(hex.mixed(Hex(fg), until: 4.5, from: ground)) : color
        }
        var t = self
        t.muted = readable(muted)
        t.danger = readable(danger)
        return t
    }

    /// For “Increase Contrast”: no quiet text, clear lines and outlines, a stronger red.
    var strengthened: ThemeTokens {
        let text = Hex(fg), row = Hex(panel), next = Hex(step)
        var t = self
        t.muted = fg
        t.line = Color(Hex(edge).mixed(text, until: 3, from: row))
        t.edge = Color(Hex(edge).mixed(text, until: 4.5, from: row))
        t.danger = Color(Hex(danger).mixed(text, until: 6, from: Hex(page)))
        if Hex(stepFg).contrast(next) < 4.5 { t.stepFg = Color(next.readable) }
        return t
    }

    /// The colours the widget needs.
    var palette: GlanceData.Palette {
        .init(
            bg: Hex(bg).rgba, fg: Hex(fg).rgba, muted: Hex(muted).rgba, wallpaper: wallpaper?.rawValue, pattern: wallpaper == nil ? nil : Hex(pattern).rgba
        )
    }
}

extension Theme {
    /// A theme of one's own on top of the theme it was made from. Nil if this version doesn't know that one.
    init?(_ c: CustomTheme, _ settings: DeviceSettings) {
        guard let base = Theme.base(c) else { return nil }
        func look(_ t: ThemeTokens) -> ThemeTokens {
            let icons = c.icons ?? settings.iconChoice(for: base.id)
            return t.lettered(c.font).changed(accent: Hex(c.accents[t.id]), background: Hex(c.backgrounds[t.id]))
                .showing(wallpaper: c.wallpaper, icons: t.icons(icons), shapes: icons.shapes, strength: settings.wallpaperStrength)
        }
        self.init(id: c.id, name: c.name, light: look(base.light), dark: look(base.dark), mode: DeviceSettings.Mode(rawValue: c.mode) ?? .auto)
    }

    static func base(_ c: CustomTheme) -> Theme? {
        styles.first { $0.id == c.base + "." + (c.variant ?? "") } ?? all.first { $0.id == c.base }
    }
}
