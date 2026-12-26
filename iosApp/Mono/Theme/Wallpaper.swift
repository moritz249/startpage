import SwiftUI

// The patterns themselves are in MonoShared/WallpaperView.swift, because the widget draws them, too.

extension Wallpaper {
    var title: LocalizedStringKey {
        switch self {
        case .verlauf: "Gradient"
        case .flecken: "Blobs"
        case .wellen: "Waves"
        case .punkte: "Dots"
        case .ringe: "Rings"
        case .halbton: "Halftone"
        case .kreuze: "Crosses"
        case .berge: "Mountains"
        case .sterne: "Stars"
        case .blasen: "Bubbles"
        case .nordlicht: "Northern lights"
        }
    }
}

/// Background colour and wallpaper of the theme, over the whole screen.
struct Backdrop: View {
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.accessibilityReduceMotion) private var calm

    var body: some View {
        ZStack {
            t.bg
            if let wallpaper = t.wallpaper {
                let moves = settings.wallpaperMoves && !calm
                WallpaperView(wallpaper: wallpaper, t: t, settings: settings, moves: moves)
                    .id("\(wallpaper.rawValue) \(moves) \(settings.wallpaperSpeed)")   // a motion that repeats forever only ends with its view
            }
        }
        .ignoresSafeArea()
        .accessibilityHidden(true)
    }
}

extension WallpaperView {
    /// In the theme's colours, as strong and as fast as set.
    init(wallpaper: Wallpaper, t: ThemeTokens, settings: DeviceSettings, moves: Bool = false) {
        self.init(
            wallpaper: wallpaper, pattern: t.pattern, text: t.fg, strength: settings.wallpaperStrength, speed: settings.wallpaperSpeed, moves: moves
        )
    }
}
