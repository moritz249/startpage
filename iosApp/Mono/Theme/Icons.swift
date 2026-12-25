import MonoCore
import SwiftUI

/// The icons for tasks and routines: the web app's selection from Lucide, generated into Data/icons.json by tests/app-data.mjs.
/// What is saved and synced is the name.
struct IconInfo: Decodable, Identifiable {
    let name, de, en, words, line: String
    let fill, emoji: String?

    var id: String { name }
    var label: String { Locale.current.language.languageCode?.identifier == "de" ? de : en }
}

enum IconSet {
    static let all: [IconInfo] = {
        guard let url = Bundle.main.url(forResource: "icons", withExtension: "json"), let data = try? Data(contentsOf: url) else { return [] }
        return (try? JSONDecoder().decode([IconInfo].self, from: data)) ?? []
    }()

    private static let byName = Dictionary(all.map { ($0.name, $0) }, uniquingKeysWith: { first, _ in first })
    private static var paths: [String: Path] = [:]

    static func has(_ name: String?) -> Bool { name.map { byName[$0] != nil } ?? false }
    static func emoji(_ name: String) -> String? { byName[name]?.emoji }
    static func label(_ name: String) -> String { byName[name]?.label ?? name }

    /// Every word typed must begin a word of the icon, so that “sport” doesn't find “transport”.
    static func search(_ text: String) -> [IconInfo] {
        let typed = text.folding(options: [.diacriticInsensitive, .caseInsensitive], locale: Locale(identifier: "en"))
            .replacingOccurrences(of: "ß", with: "ss").split(whereSeparator: \.isWhitespace)
        guard !typed.isEmpty else { return all }
        return all.filter { icon in
            let words = icon.words.split(separator: " ")
            return typed.allSatisfy { t in words.contains { $0.hasPrefix(t) } }
        }
    }

    fileprivate static func line(_ name: String) -> Path { path(name, "line") { $0.line } }
    fileprivate static func fill(_ name: String) -> Path { path(name, "fill") { $0.fill ?? "" } }

    private static func path(_ name: String, _ part: String, _ text: (IconInfo) -> String) -> Path {
        if let known = paths[name + part] { return known }
        let path = byName[name].map { Path(commands: text($0)) } ?? Path()
        paths[name + part] = path
        return path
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

/// One icon, drawn as large as the text next to it. A name this version doesn't know shows nothing.
struct IconView: View {
    let name: String
    @Environment(\.theme) private var t
    @ScaledMetric private var side: CGFloat

    init(_ name: String, size: CGFloat = 20, relativeTo style: Font.TextStyle = .body) {
        self.name = name
        _side = ScaledMetric(wrappedValue: size, relativeTo: style)
    }

    var body: some View {
        let scale = CGAffineTransform(scaleX: side / 24, y: side / 24)
        ZStack {
            if t.icons == .emoji, let emoji = IconSet.emoji(name) {
                Text(emoji).font(.system(size: side * 0.8)).fixedSize()
            } else {
                IconSet.line(name).applying(scale)
                    .stroke(style: StrokeStyle(lineWidth: side / 12, lineCap: .round, lineJoin: .round))
                IconSet.fill(name).applying(scale).fill()
            }
        }
        .frame(width: side, height: side)
        .accessibilityHidden(true)
    }
}

/// All icons with a search field; a tap picks one and closes the sheet.
struct IconPicker: View {
    let current: String?
    var color: TaskColor?
    let pick: (String?) -> Void
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss
    @State private var search = ""

    var body: some View {
        let found = IconSet.search(search)
        NavigationStack {
            ScrollView {
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 52), spacing: 8)], spacing: 8) {
                    ForEach(found) { icon in
                        Button { choose(icon.name) } label: {
                            IconView(icon.name, size: 26)
                                .foregroundStyle(color?.color ?? t.fg)
                                .frame(maxWidth: .infinity, minHeight: 52)
                                .background(icon.name == current ? t.button : .clear, in: .rect(cornerRadius: 10))
                                .contentShape(.rect)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel(icon.label)
                        .accessibilityIdentifier("icon-\(icon.name)")
                        .accessibilityAddTraits(icon.name == current ? .isSelected : [])
                    }
                }
                .padding(16)
                if found.isEmpty { Text("No icon found").foregroundStyle(t.muted).padding(24) }
            }
            .background(t.bg.ignoresSafeArea())
            .searchable(text: $search, placement: .navigationBarDrawer(displayMode: .always), prompt: "Search icons")
            .navigationTitle("Icon")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) { Button("Cancel") { dismiss() } }
                if current != nil {
                    ToolbarItem(placement: .confirmationAction) { Button("No icon") { choose(nil) } }
                }
            }
        }
        .presentationDetents([.medium, .large])
    }

    private func choose(_ name: String?) {
        pick(name)
        dismiss()
    }
}

/// The row in a form that shows the icon and opens the picker.
struct IconRow: View {
    @Binding var icon: String?
    var color: TaskColor?
    @Environment(\.theme) private var t
    @State private var picking = false

    var body: some View {
        Button { picking = true } label: {
            HStack {
                Text("Icon").foregroundStyle(t.fg)
                Spacer()
                if let icon, IconSet.has(icon) {
                    IconView(icon, size: 24).foregroundStyle(color?.color ?? t.fg)
                } else {
                    Text("None").foregroundStyle(t.muted)
                }
            }
            .contentShape(.rect)
        }
        .accessibilityLabel("Icon")
        .accessibilityValue(icon.map { IconSet.label($0) } ?? String(localized: "None"))
        .accessibilityIdentifier("iconRow")
        .sheet(isPresented: $picking) { IconPicker(current: icon, color: color) { icon = $0 } }
    }
}

/// The colours for tasks and routines in one row, first “no color”.
struct ColorRow: View {
    let selected: TaskColor?
    let pick: (TaskColor?) -> Void
    @Environment(\.theme) private var t

    var body: some View {
        HStack(spacing: 0) {
            ForEach(TaskColor.choices, id: \.self) { color in
                Button { pick(color) } label: {
                    ZStack {
                        if let color { Circle().fill(color.color) } else { Circle().strokeBorder(t.muted, lineWidth: 1.5) }
                        if selected == color {
                            Image(systemName: "checkmark").font(.footnote.weight(.bold)).foregroundStyle(color == nil ? t.fg : .white)
                        }
                    }
                    .frame(width: 30, height: 30)
                    .frame(maxWidth: .infinity, minHeight: 44)
                    .contentShape(.rect)
                }
                .buttonStyle(.plain)
                .accessibilityLabel(color?.title ?? "No color")
                .accessibilityAddTraits(selected == color ? .isSelected : [])
            }
        }
    }
}
