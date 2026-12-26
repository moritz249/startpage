import SwiftUI

/// The backgrounds of Start, the simple list and routines: the web app's patterns, drawn in the theme's colours. The raw values
/// are the web app's names, they are synced. Motion only shifts, scales or fades finished layers, which costs little power.
nonisolated enum Wallpaper: String, CaseIterable {
    case verlauf, flecken, wellen, punkte, ringe, halbton, kreuze, berge, sterne, blasen, nordlicht
}

/// Draws one of them. Compiled into the app and into the widget, where it stands still.
struct WallpaperView: View {
    let wallpaper: Wallpaper
    /// The theme's own colour for patterns, and that of its text.
    let pattern, text: Color
    var strength = 1.0
    var speed = 1.0
    var moves = false

    var body: some View {
        GeometryReader { area in
            let w = area.size.width, h = area.size.height
            layers(w, h)
                .frame(width: w, height: h, alignment: .topLeading)
                .clipped()
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }

    @ViewBuilder private func layers(_ w: Double, _ h: Double) -> some View {
        switch wallpaper {
        case .verlauf: glow
        case .flecken: blobs(w, h)
        case .wellen: waves(w, h)
        case .berge: mountains(w, h)
        case .nordlicht: northernLights(w, h)
        case .punkte:
            Moving(moves, 16 / speed, to: .init(x: 22, y: 22), back: false) { grid(22, radius: 1.45, ink(0.14), w, h) }
        case .halbton:
            Moving(moves, 10 / speed, to: .init(x: 12, y: 12), back: false) { grid(12, radius: 2.65, tint(0.26), w, h) }
                .mask(alignment: .topLeading) {
                    LinearGradient(colors: [.black, .clear], startPoint: .topLeading, endPoint: UnitPoint(x: 0.65, y: 0.65)).frame(width: w, height: h)
                }
        case .ringe:
            Moving(moves, 24 / speed, to: .init(scale: 1.1), anchor: UnitPoint(x: 0.88, y: 0.12)) { rings.frame(width: w, height: h) }
        case .kreuze:
            ZStack {
                Moving(moves, 7 / speed, to: .init(opacity: 0.3)) { crosses(shifted: false) }
                Moving(moves, 7 / speed, from: .init(opacity: 0.3), to: .init()) { crosses(shifted: true) }
            }
        case .sterne:
            ZStack {
                dots(Self.stars[0], ink(0.24))
                Moving(moves, 9 / speed, to: .init(opacity: 0.3)) { dots(Self.stars[1], tint(0.75)) }
                Moving(moves, 7 / speed, from: .init(opacity: 0.3), to: .init()) { dots(Self.stars[2], tint(0.75)) }
            }
        case .blasen:
            ZStack(alignment: .topLeading) {
                ForEach(0..<3) { i in
                    Moving(moves, [110.0, 95, 85][i] / speed, to: .init(y: -Self.bubbles[i].height), back: false) { bubbles(Self.bubbles[i], w, h) }
                }
            }
        }
    }

    private func tint(_ opacity: Double) -> Color { pattern.opacity(min(1, opacity * strength)) }
    private func ink(_ opacity: Double) -> Color { text.opacity(min(1, opacity * strength)) }

    // MARK: Soft colours

    private var glow: some View {
        Moving(moves, 18 / speed, to: .init(scaleY: 1.35, opacity: 0.6), anchor: .top) {
            LinearGradient(colors: [tint(0.26), tint(0)], startPoint: UnitPoint(x: 0.4, y: 0), endPoint: UnitPoint(x: 0.6, y: 0.7))
        }
    }

    private func blobs(_ w: Double, _ h: Double) -> some View {
        ZStack(alignment: .topLeading) {
            Moving(moves, 36 / speed, to: .init(x: 0.15 * w, y: 0.12 * h, scale: 1.12)) { blob(tint(0.32), 0.12, 0.18, 0.52, 0.49, w, h) }
            Moving(moves, 44 / speed, to: .init(x: -0.15 * w, y: 0.15 * h)) { blob(ink(0.14), 0.88, 0.28, 0.5, 0.41, w, h) }
            Moving(moves, 40 / speed, to: .init(x: -0.13 * w, y: -0.13 * h, scale: 1.1)) { blob(tint(0.22), 0.55, 0.96, 0.35, 0.61, w, h) }
        }
    }

    /// A soft ellipse; centre and radii as parts of the screen.
    private func blob(_ color: Color, _ x: Double, _ y: Double, _ rx: Double, _ ry: Double, _ w: Double, _ h: Double) -> some View {
        EllipticalGradient(colors: [color, color.opacity(0)], center: .center, startRadiusFraction: 0, endRadiusFraction: 0.5)
            .frame(width: 2 * rx * w, height: 2 * ry * h)
            .offset(x: (x - rx) * w, y: (y - ry) * h)
    }

    private func northernLights(_ w: Double, _ h: Double) -> some View {
        ZStack(alignment: .topLeading) {
            Moving(moves, 26 / speed, to: .init(x: 0.1 * w, scaleY: 0.8, opacity: 0.65), anchor: .top) {
                rays([(0.22, 0.11, 0.62, 0.17), (0.47, 0.15, 0.46, 0.13), (0.74, 0.10, 0.70, 0.15)], w, h)
            }
            Moving(moves, 34 / speed, from: .init(x: 0.06 * w, scaleY: 0.75, opacity: 0.6), to: .init(x: -0.08 * w), anchor: .top) {
                rays([(0.34, 0.13, 0.50, 0.11), (0.59, 0.09, 0.76, 0.13), (0.84, 0.13, 0.48, 0.11)], w, h)
            }
            LinearGradient(colors: [tint(0.06), tint(0)], startPoint: .top, endPoint: UnitPoint(x: 0.5, y: 0.55))
        }
    }

    /// Tall rays from the top edge: centre, width, length (as parts of a field 40 % wider than the screen), strength.
    private func rays(_ list: [(Double, Double, Double, Double)], _ w: Double, _ h: Double) -> some View {
        ZStack(alignment: .topLeading) {
            ForEach(list.indices, id: \.self) { i in
                let (x, rx, ry, strength) = list[i]
                blob(tint(strength), 1.4 * x - 0.2, 0, 1.4 * rx, ry, w, h)
            }
        }
        .frame(width: w, height: h, alignment: .topLeading)
    }

    // MARK: Waves and mountains: two tiles next to each other, so that shifting by one has no jump

    private func waves(_ w: Double, _ h: Double) -> some View {
        ZStack(alignment: .topLeading) {
            Moving(moves, 90 / speed, from: .init(x: -w), to: .init(), back: false) { wave(middle: 80, swing: 45, w, h).fill(tint(0.13)) }
            Moving(moves, 90 / speed, to: .init(x: -w), back: false) { wave(middle: 220, swing: 35, w, h).fill(tint(0.15)) }
        }
    }

    /// Heights on a field of 420. The control points lie as for a sine, so that the crests are round and not pointed.
    private func wave(middle: Double, swing: Double, _ w: Double, _ h: Double) -> Path {
        let top = h * 0.53333, scale = h * 0.46667 / 420
        func point(_ x: Double, _ y: Double) -> CGPoint { CGPoint(x: x * w, y: top + y * scale) }
        var path = Path()
        path.move(to: point(0, middle))
        for tile in [0.0, 1.0] {
            path.addCurve(to: point(tile + 0.5, middle), control1: point(tile + 0.182, middle - swing), control2: point(tile + 0.318, middle - swing))
            path.addCurve(to: point(tile + 1, middle), control1: point(tile + 0.682, middle + swing), control2: point(tile + 0.818, middle + swing))
        }
        path.addLine(to: point(2, 420))
        path.addLine(to: point(0, 420))
        path.closeSubpath()
        return path
    }

    private func mountains(_ w: Double, _ h: Double) -> some View {
        let tile = max(w, 900)
        return ZStack(alignment: .topLeading) {
            ForEach(0..<3) { i in
                Moving(moves, [420.0, 260, 160][i] / speed, to: .init(x: -tile), back: false) {
                    ridge(Self.ridges[i], tile, h).fill(tint(i == 2 ? 0.11 : 0.09))
                }
            }
        }
    }

    private func ridge(_ line: Path, _ tile: Double, _ h: Double) -> Path {
        let size = CGAffineTransform(scaleX: tile / 1440, y: h * 0.4 / 420)
        var path = Path()
        for x in [0, tile] { path.addPath(line.applying(size.concatenating(CGAffineTransform(translationX: x, y: h * 0.6)))) }
        return path
    }

    // MARK: Fine patterns

    /// One step larger than the screen on every side, because it moves by one step.
    private func grid(_ step: Double, radius: Double, _ color: Color, _ w: Double, _ h: Double) -> some View {
        Canvas { context, size in
            var path = Path()
            for x in stride(from: step / 2, to: size.width, by: step) {
                for y in stride(from: step / 2, to: size.height, by: step) { path.addEllipse(in: Self.square(x, y, radius)) }
            }
            context.fill(path, with: .color(color))
        }
        .frame(width: w + 2 * step, height: h + 2 * step)
        .offset(x: -step, y: -step)
    }

    private var rings: some View {
        let color = tint(0.26)
        return Canvas { context, size in
            var path = Path()
            for r in stride(from: 21.75, to: hypot(size.width, size.height), by: 22.5) {
                path.addEllipse(in: Self.square(size.width * 0.88, size.height * 0.12, r))
            }
            context.stroke(path, with: .color(color), lineWidth: 1.5)
        }
    }

    /// One half of a grid, like the squares of one colour on a chessboard.
    private func crosses(shifted: Bool) -> some View {
        let color = ink(0.14)
        return Canvas { context, size in
            var path = Path()
            for (column, x) in stride(from: 14.0, to: size.width + 28, by: 28).enumerated() {
                for (row, y) in stride(from: 14.0, to: size.height + 28, by: 28).enumerated() where (column + row).isMultiple(of: 2) != shifted {
                    path.move(to: CGPoint(x: x, y: y - 4))
                    path.addLine(to: CGPoint(x: x, y: y + 4))
                    path.move(to: CGPoint(x: x - 4, y: y))
                    path.addLine(to: CGPoint(x: x + 4, y: y))
                }
            }
            context.stroke(path, with: .color(color), lineWidth: 1.4)
        }
    }

    nonisolated private static func square(_ x: Double, _ y: Double, _ r: Double) -> CGRect { CGRect(x: x - r, y: y - r, width: 2 * r, height: 2 * r) }

    // MARK: Stars and bubbles: tiles of different sizes, so that no grid shows

    nonisolated struct Tile {
        let width, height: Double
        let dots: [(x: Double, y: Double, r: Double)]
    }

    private func dots(_ tile: Tile, _ color: Color) -> some View {
        Canvas { context, size in
            var path = Path()
            for left in stride(from: 0, to: size.width, by: tile.width) {
                for top in stride(from: 0, to: size.height, by: tile.height) {
                    for dot in tile.dots { path.addEllipse(in: Self.square(left + dot.x, top + dot.y, dot.r)) }
                }
            }
            context.fill(path, with: .color(color))
        }
    }

    /// One tile taller than the screen, because it rises by one.
    private func bubbles(_ tile: Tile, _ w: Double, _ h: Double) -> some View {
        var path = Path()
        for left in stride(from: 0, to: w, by: tile.width) {
            for top in stride(from: 0, to: h + tile.height, by: tile.height) {
                for dot in tile.dots where left + dot.x - dot.r < w { path.addEllipse(in: Self.square(left + dot.x, top + dot.y, dot.r + 1)) }
            }
        }
        let shape = path
        return ZStack(alignment: .topLeading) {
            shape.fill(tint(0.07))
            shape.stroke(tint(0.3), lineWidth: 1.2)
        }
    }

    private static let stars = [
        Tile(width: 280, height: 300, dots: [
            (31, 44, 1.1), (142, 18, 1.1), (88, 121, 1.1), (203, 97, 1.1), (176, 208, 1.1), (47, 226, 1.1), (251, 171, 1.1),
            (118, 268, 1.1),
        ]),
        Tile(width: 590, height: 470, dots: [
            (64, 52, 1.7), (112, 92, 1.7), (271, 81, 1.7), (392, 190, 1.7), (149, 262, 1.7), (28, 371, 1.7), (476, 34, 1.7),
            (318, 402, 1.7), (530, 318, 1.7),
        ]),
        Tile(width: 680, height: 560, dots: [
            (158, 24, 2.1), (327, 143, 2.1), (52, 165, 2.1), (214, 338, 2.1), (441, 294, 2.1), (118, 470, 2.1), (603, 96, 2.1),
            (560, 430, 2.1), (372, 505, 2.1),
        ]),
    ]

    private static let bubbles = [
        Tile(width: 700, height: 420, dots: [
            (38, 72, 8), (240, 190, 12), (118, 330, 6), (336, 372, 9), (468, 60, 11), (610, 268, 7),
        ]),
        Tile(width: 890, height: 520, dots: [
            (148, 46, 17), (330, 150, 23), (76, 290, 19), (276, 440, 21), (560, 330, 25), (735, 96, 18), (808, 452, 22),
        ]),
        Tile(width: 1080, height: 640, dots: [
            (190, 240, 39), (40, 560, 29), (480, 470, 35), (760, 130, 41), (940, 540, 32),
        ]),
    ]

    /// On a field of 1440 × 420, from the back to the front.
    private static let ridges = [
        Path(commands: "M0 150L95 103Q110 95 118 98L162 116Q170 120 188 107L282 43Q300 30 313 38L377 82Q390 90 398 87L442 73Q450 70 471 83L579 152Q600 165 617 159L703 126Q720 120 731 123L789 137Q800 140 822 127L938 58Q960 45 973 53L1037 97Q1050 105 1060 102L1110 88Q1120 85 1141 98L1249 162Q1270 175 1283 167L1347 128Q1360 120 1371 124L1440 150L1440 420L0 420Z"),
        Path(commands: "M0 235L112 188Q130 180 141 184L199 202Q210 205 231 194L339 136Q360 125 375 136L455 190Q470 200 483 196L547 178Q560 175 580 186L680 240Q700 250 722 238L838 177Q860 165 871 168L929 186Q940 190 961 183L1069 147Q1090 140 1105 150L1185 204Q1200 215 1213 212L1277 198Q1290 195 1311 201L1440 235L1440 420L0 420Z"),
        Path(commands: "M0 320L138 277Q160 270 174 273L246 287Q260 290 284 282L406 238Q430 230 448 240L542 290Q560 300 577 297L663 283Q680 280 702 288L818 327Q840 335 864 324L986 266Q1010 255 1024 259L1096 281Q1110 285 1127 280L1213 255Q1230 250 1247 258L1333 302Q1350 310 1363 311L1440 320L1440 420L0 420Z"),
    ]
}

/// A layer that slowly goes from one position to the other: there and back, or (`back` false) round and round.
///
/// iOS drops an endless animation when the app or the tab goes away, so it has to start again afterwards. Setting its value back
/// doesn't end the old one, though: both would add up and shift the layer too far. Only a new view is sure to have no old
/// motion, so every start gets one.
private struct Moving<Content: View>: View {
    let moves: Bool
    let seconds: Double
    let from, to: Pose
    let back: Bool
    let anchor: UnitPoint
    let content: Content
    @State private var starts = 0
    @State private var isAway = false
    @Environment(\.scenePhase) private var phase

    init(_ moves: Bool, _ seconds: Double, from: Pose = Pose(), to: Pose, back: Bool = true, anchor: UnitPoint = .center, @ViewBuilder content: () -> Content) {
        self.moves = moves
        self.seconds = seconds
        self.from = from
        self.to = to
        self.back = back
        self.anchor = anchor
        self.content = content()
    }

    var body: some View {
        if moves {
            Motion(seconds: seconds, from: from, to: to, back: back, anchor: anchor, content: content)
                .id(starts)
                .transition(.identity)
                .onAppear(perform: comeBack)
                .onDisappear { isAway = true }
                .onChange(of: phase) { _, new in
                    if new == .active { comeBack() } else if new == .background { isAway = true }
                }
        } else {
            content.modifier(Posed(pose: from, anchor: anchor))
        }
    }

    private func comeBack() {
        guard isAway else { return }
        isAway = false
        starts += 1
    }
}

/// One start of a `Moving` layer; it moves until it is replaced.
private struct Motion<Content: View>: View {
    let seconds: Double
    let from, to: Pose
    let back: Bool
    let anchor: UnitPoint
    let content: Content
    @State private var there = false

    var body: some View {
        content
            .modifier(Posed(pose: there ? to : from, anchor: anchor))
            .onAppear {
                guard !there else { return }
                let once: Animation = back ? .easeInOut(duration: seconds) : .linear(duration: seconds)
                withAnimation(once.repeatForever(autoreverses: back)) { there = true }
            }
    }
}

nonisolated private struct Pose {
    var x = 0.0, y = 0.0, scale = 1.0, scaleY = 1.0, opacity = 1.0
}

private struct Posed: ViewModifier {
    let pose: Pose
    let anchor: UnitPoint

    func body(content: Content) -> some View {
        content
            .scaleEffect(x: pose.scale, y: pose.scale * pose.scaleY, anchor: anchor)
            .opacity(pose.opacity)
            .offset(x: pose.x, y: pose.y)
    }
}

extension Path {
    /// Reads `M x y`, `L x y`, `Q …`, `C …` and `Z`.
    init(commands: String) {
        self.init()
        var rest = Substring(commands)
        while let command = rest.popFirst() {
            let end = rest.firstIndex { $0.isLetter } ?? rest.endIndex
            let n = rest[..<end].split(separator: " ").compactMap { Double($0) }
            rest = rest[end...]
            func point(_ i: Int) -> CGPoint { CGPoint(x: n[i], y: n[i + 1]) }
            switch (command, n.count) {
            case ("M", 2): move(to: point(0))
            case ("L", 2): addLine(to: point(0))
            case ("Q", 4): addQuadCurve(to: point(2), control: point(0))
            case ("C", 6): addCurve(to: point(4), control1: point(0), control2: point(2))
            case ("Z", _): closeSubpath()
            default: return
            }
        }
    }
}
