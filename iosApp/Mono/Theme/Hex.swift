import Foundation

/// A colour like `#rrggbb`, as custom themes keep it, with the web app's rules for what goes well on it.
nonisolated struct Hex: Equatable {
    static let black = Hex(r: 10, g: 10, b: 10)
    static let white = Hex(r: 250, g: 250, b: 249)

    let r, g, b: Int

    init(r: Int, g: Int, b: Int) { self.r = r; self.g = g; self.b = b }

    /// Nil if the text isn't `#rrggbb`.
    init?(_ text: String?) {
        guard let text, text.count == 7, text.hasPrefix("#"), let n = Int(text.dropFirst(), radix: 16), n >= 0 else { return nil }
        self.init(r: n >> 16, g: n >> 8 & 255, b: n & 255)
    }

    var text: String { "#" + [r, g, b].map { ($0 < 16 ? "0" : "") + String($0, radix: 16) }.joined() }
    var rgba: UInt32 { UInt32(r) << 24 | UInt32(g) << 16 | UInt32(b) << 8 | 255 }

    /// `part` of the way to `other`.
    func mixed(_ other: Hex, _ part: Double) -> Hex {
        func mix(_ x: Int, _ y: Int) -> Int { Int((Double(x) + Double(y - x) * part).rounded()) }
        return Hex(r: mix(r, other.r), g: mix(g, other.g), b: mix(b, other.b))
    }

    var luminance: Double {
        func linear(_ v: Int) -> Double {
            let x = Double(v) / 255
            return x <= 0.03928 ? x / 12.92 : pow((x + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * linear(r) + 0.7152 * linear(g) + 0.0722 * linear(b)
    }

    func contrast(_ other: Hex) -> Double {
        let (x, y) = (luminance, other.luminance)
        return (max(x, y) + 0.05) / (min(x, y) + 0.05)
    }

    /// Black or white text, whichever is easier to read on this colour.
    var readable: Hex { (luminance + 0.05) / 0.053 >= 1.005 / (luminance + 0.05) ? .black : .white }

    /// Quiet text on this colour, still easy to read (contrast 5 or more).
    var muted: Hex {
        var part = 0.6
        while part < 1, mixed(readable, part).contrast(self) < 5 { part += 0.05 }
        return mixed(readable, min(1, part))
    }
}

/// The surfaces of a list for a background of one's own, with the contrasts the built-in themes have (tests/design-tokens.mjs).
nonisolated struct ListColors {
    let page, panel, line, edge, button: Hex

    init(background bg: Hex) {
        let text = bg.readable, isDark = text == .white
        // Lighter rows on a dark page, but darker ones if white text would become too weak on them
        panel = !isDark ? bg.mixed(.white, 0.5) : bg.contrast(text) < 6 ? bg.mixed(.black, until: 1.14, from: bg) : bg.mixed(text, 0.06).mixed(text, until: 1.14, from: bg)
        page = isDark ? bg : bg.mixed(text, until: 1.14, from: panel)
        line = bg.mixed(text, 0.14).mixed(text, until: 1.4, from: panel)
        edge = line.mixed(text, until: 2.2, from: panel)
        button = bg.mixed(text, 0.09).mixed(text, until: 1.14, from: panel)
    }
}

nonisolated extension Hex {
    /// With as little of another colour as it takes to stand out.
    func mixed(_ other: Hex, until ratio: Double, from ground: Hex) -> Hex {
        var part = 0.0
        while part < 1, mixed(other, part).contrast(ground) < ratio { part += 0.02 }
        return mixed(other, min(1, part))
    }
}
