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
        if let bg = background {
            let text = bg.readable
            t.dark = text == .white
            if step == fg {   // themes without a colour of their own: the next step is as dark as the text
                t.step = Color(text)
                t.stepFg = Color(bg)
            }
            t.bg = Color(bg)
            t.fg = Color(text)
            t.muted = Color(bg.muted)
            t.line = Color(bg.mixed(text, 0.14))
            t.panel = Color(bg.mixed(Hex(r: 255, g: 255, b: 255), text == .black ? 0.5 : 0.06))
            t.button = Color(bg.mixed(text, 0.09))
        }
        if let accent {
            t.step = Color(accent)
            t.stepFg = Color(accent.readable)
        }
        return t
    }

    /// With another lettering; names as in the web app. One this app doesn't have leaves the theme's own.
    func lettered(_ name: String) -> ThemeTokens {
        guard let choice = Self.fonts[name] else { return self }
        var t = self
        t.font = choice.family
        t.weight = choice.weight
        return t
    }

    private static let fonts: [String: (family: String?, weight: Double)] = [
        "Standard": (nil, 600), "Grotesk": ("SpaceGrotesk", 600), "Instrument": ("InstrumentSerif", 400), "Syne": ("Syne", 700),
        "Fraunces": ("Fraunces", 560), "Basteleur": ("Fraunces", 700), "Serif": ("Serif", 600), "Elegant": ("Serif", 600), "Mono": ("Mono", 600),
    ]

    /// What the theme editor offers.
    static let fontChoices = ["Theme", "Standard", "Grotesk", "Instrument", "Syne", "Fraunces", "Serif", "Mono"]
}

extension Theme {
    /// A theme of one's own on top of the theme it was made from. Nil if this version doesn't know that one.
    init?(_ c: CustomTheme) {
        guard let base = Theme.base(c) else { return nil }
        func look(_ t: ThemeTokens) -> ThemeTokens {
            t.lettered(c.font).changed(accent: Hex(c.accents[t.id]), background: Hex(c.backgrounds[t.id]))
        }
        self.init(id: c.id, name: c.name, light: look(base.light), dark: look(base.dark), mode: DeviceSettings.Mode(rawValue: c.mode) ?? .auto)
    }

    static func base(_ c: CustomTheme) -> Theme? {
        styles.first { $0.id == c.base + "." + (c.variant ?? "") } ?? all.first { $0.id == c.base }
    }
}
