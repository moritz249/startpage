import SwiftUI

/// A fixed collection inside the app, free and offline: add a theme with one tap, or look at it first.
struct ThemeStore: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        ScrollView {
            LazyVGrid(columns: [GridItem(.adaptive(minimum: 150), spacing: 14)], spacing: 14) {
                ForEach(Theme.store, id: \.self) { card($0) }
            }
            .padding(16)
        }
        .foregroundStyle(t.fg)
        .background(t.page.ignoresSafeArea())
        .navigationTitle("Theme store")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func card(_ id: String) -> some View {
        let theme = model.theme(id, settings), isAdded = settings.added.contains(id)
        let look = theme.mode == .dark || (theme.mode == .auto && scheme == .dark) ? theme.dark : theme.light
        return VStack(spacing: 2) {
            NavigationLink { TryTheme(id: id) } label: {
                ThemeSample(look: look, size: 21)
                    .frame(height: 120)
                    .clipShape(.rect(cornerRadius: 12))
                    .overlay(RoundedRectangle(cornerRadius: 12).strokeBorder(t.edge))
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Try \(theme.name)")
            .accessibilityIdentifier("try-\(id)")
            HStack {
                Text(theme.name).font(.subheadline.weight(.semibold)).lineLimit(1)
                Spacer()
                Button { isAdded ? settings.drop(id) : settings.add(id) } label: {
                    Image(systemName: isAdded ? "checkmark" : "plus")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundStyle(isAdded ? t.page : t.fg)
                        .frame(width: 32, height: 32)
                        .background(isAdded ? t.fg : t.button, in: .circle)
                        .frame(width: 44, height: 44)
                        .contentShape(.rect)
                }
                .buttonStyle(.plain)
                .accessibilityLabel(isAdded ? "Remove \(theme.name)" : "Add \(theme.name)")
                .accessibilityAddTraits(isAdded ? .isSelected : [])
                .accessibilityIdentifier("get-\(id)")
            }
            .padding(.leading, 2)
        }
    }
}

extension DeviceSettings {
    /// Adding also puts the theme on. Its adjustments are kept when it is removed again.
    func add(_ id: String) {
        if !added.contains(id) { added.append(id) }
        theme = id
    }

    func drop(_ id: String) {
        if theme == id { theme = Theme.fixed[0] }
        added.removeAll { $0 == id }
    }
}

/// Start in a theme: one task and the button for the next step.
private struct ThemeSample: View {
    let look: ThemeTokens
    let size: CGFloat
    var isLarge = false
    @Environment(DeviceSettings.self) private var settings

    var body: some View {
        ZStack {
            look.bg
            if let wallpaper = look.wallpaper { WallpaperView(wallpaper: wallpaper, t: look, settings: settings) }
            VStack(spacing: 0) {
                if isLarge { Spacer() }
                Text("Write the draft")
                    .font(look.display(size))
                    .tracking(look.tracking * size)
                    .textCase(look.uppercase ? .uppercase : nil)
                    .multilineTextAlignment(.center)
                    .lineLimit(2)
                    .minimumScaleFactor(0.6)
                    .foregroundStyle(look.fg)
                Spacer(minLength: 8)
                Text("Done")
                    .font(.system(size: isLarge ? 17 : 12, weight: .semibold))
                    .foregroundStyle(look.stepFg)
                    .frame(maxWidth: .infinity, minHeight: isLarge ? 52 : 28)
                    .background(look.step, in: .rect(cornerRadius: min(look.buttonRadius, isLarge ? 26 : 10)))
            }
            .padding(isLarge ? 24 : 12)
        }
    }
}

/// A theme on the whole screen, light and dark, without choosing it yet.
private struct TryTheme: View {
    let id: String
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.colorScheme) private var scheme
    @Environment(\.dismiss) private var dismiss
    @State private var pickedDark: Bool?

    var body: some View {
        let theme = model.theme(id, settings)
        let isDark = pickedDark ?? (theme.mode == .dark || (theme.mode == .auto && scheme == .dark))
        let look = isDark ? theme.dark : theme.light
        ThemeSample(look: look, size: 44, isLarge: true)
            .accessibilityHidden(true)
            .background(look.bg.ignoresSafeArea())
            .safeAreaInset(edge: .bottom, spacing: 0) {
                VStack(spacing: 14) {
                    Picker("Light or dark", selection: Binding { isDark } set: { pickedDark = $0 }) {
                        Text("Light").tag(false)
                        Text("Dark").tag(true)
                    }
                    .pickerStyle(.segmented)
                    Button {
                        settings.add(id)
                        dismiss()
                    } label: {
                        Text(settings.added.contains(id) ? "Use" : "Add")
                            .font(.headline)
                            .foregroundStyle(look.stepFg)
                            .frame(maxWidth: .infinity, minHeight: 50)
                            .background(look.step, in: .rect(cornerRadius: 12))
                    }
                    .buttonStyle(.plain)
                    .accessibilityIdentifier("tryAdd")
                }
                .padding(20)
                .background(look.panel.ignoresSafeArea())
                .environment(\.colorScheme, isDark ? .dark : .light)
            }
            .navigationTitle(theme.name)
            .navigationBarTitleDisplayMode(.inline)
            .toolbarBackground(look.bg, for: .navigationBar)
            .toolbarBackground(.visible, for: .navigationBar)
            .toolbarColorScheme(isDark ? .dark : .light, for: .navigationBar)
            .toolbar(.hidden, for: .tabBar)
    }
}
