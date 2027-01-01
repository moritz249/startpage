import MonoCore
import SwiftUI

/// One of the web app's themes with its light and dark form. The values are generated, see ThemeTokens.swift.
nonisolated struct Theme: Identifiable {
    let id: String
    let name: String
    let light: ThemeTokens
    let dark: ThemeTokens
    var mode = DeviceSettings.Mode.auto
    /// The chosen style, for themes that have several.
    var style: String?

    static func named(_ id: String) -> Theme { all.first { $0.id == id } ?? all[0] }

    /// Always there, in this order, as in the web app; all others wait in the theme store until they are added.
    static let fixed = ["papier", "kiosk", "bauhaus", "ultra", "anksbanks", "tokyonight", "desert"]
    static let store = ["flieder", "signal", "revue", "taktik", "catppuccin", "dracula", "nord", "coolnight", "duckbones", "standard"]
}

nonisolated struct ThemeTokens {
    /// The concrete theme, e.g. `papierDunkel`; the colours of a custom theme are kept under it.
    let id: String
    var dark: Bool
    /// Font family for the large task and titles, nil = system font.
    var font: String?
    var weight: Double
    let tracking: Double
    let uppercase: Bool
    var bg, fg, muted, line, panel: Color
    /// Behind the rows of a list, and the outline of what can be tapped. Both are chosen so that they can be seen (tests/design-tokens.mjs).
    var page, edge: Color
    var danger, step, stepFg, button: Color
    /// Colour of wallpapers (`--accent2` in the web app).
    var pattern: Color
    let buttonRadius: CGFloat
    let cardRadius: CGFloat
    var wallpaper: Wallpaper?
    var icons = IconMode.line
    /// ● ▲ ■ on the buttons for Done, New task and Board.
    var shapes = false
    /// The easy-to-read fonts are used for all text, not only for the task.
    var easyFont = false

    /// The theme's lettering at a size in points.
    func display(_ size: CGFloat) -> Font {
        switch font {
        case "Serif": return .system(size: size, weight: .semibold, design: .serif)
        case "Mono": return .system(size: size, weight: .semibold, design: .monospaced)
        case "Narrow": return .system(size: size, weight: .semibold).width(.condensed)
        default: break
        }
        guard let font, let file = Self.files[font] else { return .system(size: size, weight: .semibold) }
        guard Self.variable.contains(font) else { return .custom(file, fixedSize: size) }
        // The font files are variable: the weight is set on the axis `wght`
        let attributes: [UIFontDescriptor.AttributeName: Any] = [
            .name: file,
            UIFontDescriptor.AttributeName(rawValue: kCTFontVariationAttribute as String): [0x7767_6874: weight],
        ]
        return Font(UIFont(descriptor: UIFontDescriptor(fontAttributes: attributes), size: size))
    }

    /// The font for all other text. Nil = the system's.
    var textFont: Font? {
        guard easyFont, let font, let file = Self.files[font] else { return nil }
        return .custom(file == "OpenDyslexic-Bold" ? "OpenDyslexic-Regular" : file, size: 17, relativeTo: .body)
    }

    /// The text of notes, also in bold, for UIKit's text view.
    func noteFont(bold: Bool) -> UIFont {
        if easyFont, let font, let file = Self.files[font] {
            let metrics = UIFontMetrics(forTextStyle: .body)
            if Self.variable.contains(font) {
                let attributes: [UIFontDescriptor.AttributeName: Any] = [
                    .name: file, UIFontDescriptor.AttributeName(rawValue: kCTFontVariationAttribute as String): [0x7767_6874: bold ? 700.0 : 400.0],
                ]
                return metrics.scaledFont(for: UIFont(descriptor: UIFontDescriptor(fontAttributes: attributes), size: 17))
            }
            if let own = UIFont(name: bold ? "OpenDyslexic-Bold" : "OpenDyslexic-Regular", size: 17) { return metrics.scaledFont(for: own) }
        }
        let normal = UIFont.preferredFont(forTextStyle: .body)
        guard bold, let strong = normal.fontDescriptor.withSymbolicTraits(.traitBold) else { return normal }
        return UIFont(descriptor: strong, size: normal.pointSize)
    }

    private static let files = [
        "SpaceGrotesk": "SpaceGrotesk-Light", "InstrumentSerif": "InstrumentSerif-Regular", "Syne": "Syne-Regular", "Fraunces": "Fraunces-Regular",
        "Atkinson": "AtkinsonHyperlegibleNext-Regular", "Lexend": "Lexend-Regular", "Palatino": "Palatino-Bold",
        "InterTight": "InterTight-Regular", "Nunito": "Nunito-ExtraLight", "Oswald": "Oswald-Regular", "Bitter": "Bitter-Thin", "Caveat": "Caveat-Regular",
        "Basteleur": "Basteleur-Bold", "OpenDyslexic": "OpenDyslexic-Bold",
    ]
    private static let variable: Set = ["SpaceGrotesk", "Syne", "Fraunces", "Atkinson", "Lexend", "InterTight", "Nunito", "Oswald", "Bitter", "Caveat"]

    /// Basteleur and OpenDyslexic have a reserved font name and may only be passed on as they are, in the web's format woff2.
    /// iOS reads that format too, but only if the app registers the files itself. Returns the ones that are there.
    static let webFonts: Set<String> = {
        for file in ["basteleur-bold", "opendyslexic", "opendyslexic-bold"] {
            if let url = Bundle.main.url(forResource: file, withExtension: "woff2") { CTFontManagerRegisterFontsForURL(url as CFURL, .process, nil) }
        }
        return Set(["Basteleur", "OpenDyslexic"].filter { UIFont(name: files[$0]!, size: 12) != nil })
    }()
}

nonisolated extension Color {
    /// 0xRRGGBBAA
    init(hex: UInt32) {
        func part(_ shift: UInt32) -> Double { Double((hex >> shift) & 0xFF) / 255 }
        self.init(.sRGB, red: part(24), green: part(16), blue: part(8), opacity: part(0))
    }
}

extension EnvironmentValues {
    @Entry var theme: ThemeTokens = Theme.all[0].light
}

extension TaskColor {
    /// Every choice in the task sheet, first “no color”.
    static let choices: [TaskColor?] = [nil, .red, .orange, .yellow, .green, .blue, .purple]

    var color: Color {
        switch self {
        case .red: Color(hex: 0xE548_4DFF)
        case .orange: Color(hex: 0xF76B_15FF)
        case .yellow: Color(hex: 0xE8B8_00FF)
        case .green: Color(hex: 0x30A4_6CFF)
        case .blue: Color(hex: 0x3E8E_D0FF)
        default: Color(hex: 0x8E4E_C6FF)
        }
    }

    var title: LocalizedStringKey {
        switch self {
        case .red: "Red"
        case .orange: "Orange"
        case .yellow: "Yellow"
        case .green: "Green"
        case .blue: "Blue"
        default: "Purple"
        }
    }
}
