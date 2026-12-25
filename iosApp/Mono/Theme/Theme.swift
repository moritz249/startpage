import MonoCore
import SwiftUI

/// One of the web app's themes with its light and dark form. The values are generated, see ThemeTokens.swift.
nonisolated struct Theme: Identifiable {
    let id: String
    let name: String
    let light: ThemeTokens
    let dark: ThemeTokens

    static func named(_ id: String) -> Theme { all.first { $0.id == id } ?? all[0] }
}

nonisolated struct ThemeTokens {
    let dark: Bool
    /// Font family for the large task and titles, nil = system font.
    let font: String?
    let weight: Double
    let tracking: Double
    let uppercase: Bool
    let bg, fg, muted, line, panel, danger, step, stepFg, button: Color
    let buttonRadius: CGFloat
    let cardRadius: CGFloat

    init(
        dark: Bool, font: String?, weight: Double, tracking: Double, uppercase: Bool,
        bg: Color, fg: Color, muted: Color, line: Color, panel: Color, danger: Color, step: Color, stepFg: Color, button: Color,
        buttonRadius: CGFloat, cardRadius: CGFloat
    ) {
        self.dark = dark; self.font = font; self.weight = weight; self.tracking = tracking; self.uppercase = uppercase
        self.bg = bg; self.fg = fg; self.muted = muted; self.line = line; self.panel = panel
        self.danger = danger; self.step = step; self.stepFg = stepFg; self.button = button
        self.buttonRadius = buttonRadius; self.cardRadius = cardRadius
    }

    /// The theme's lettering at a size in points.
    func display(_ size: CGFloat) -> Font {
        guard let font, let file = Self.files[font] else { return .system(size: size, weight: .semibold) }
        // The font files are variable: the weight is set on the axis `wght`
        let attributes: [UIFontDescriptor.AttributeName: Any] = [
            .name: file,
            UIFontDescriptor.AttributeName(rawValue: kCTFontVariationAttribute as String): [0x7767_6874: weight],
        ]
        return Font(UIFont(descriptor: UIFontDescriptor(fontAttributes: attributes), size: size))
    }

    private static let files = [
        "SpaceGrotesk": "SpaceGrotesk-Light", "InstrumentSerif": "InstrumentSerif-Regular", "Syne": "Syne-Regular", "Fraunces": "Fraunces-Regular",
    ]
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
