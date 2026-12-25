import SwiftUI

enum Tab: Hashable { case start, board, settings }

struct RootView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @State private var tab = Tab.start

    var body: some View {
        // Its own view, so that it sees the light or dark chosen here
        Themed(tab: $tab)
            .preferredColorScheme(settings.mode == .auto ? nil : settings.mode == .dark ? .dark : .light)
    }
}

private struct Themed: View {
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.colorScheme) private var scheme
    @Binding var tab: Tab

    var body: some View {
        let theme = Theme.named(settings.theme)
        let t = scheme == .dark ? theme.dark : theme.light
        TabView(selection: $tab) {
            FocusView(tab: $tab)
                .modifier(NoticeOverlay())
                .tabItem { Label("Start", systemImage: "house") }
                .tag(Tab.start)
            BoardView()
                .modifier(NoticeOverlay())
                .tabItem { Label("Board", systemImage: "rectangle.split.3x1") }
                .tag(Tab.board)
            SettingsView()
                .modifier(NoticeOverlay())
                .tabItem { Label("Settings", systemImage: "gearshape") }
                .tag(Tab.settings)
        }
        .tint(t.fg)
        .environment(\.theme, t)
    }
}

/// The short message above the tab bar, with Undo. It goes by itself after six seconds or when swiped down.
private struct NoticeOverlay: ViewModifier {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @Environment(\.accessibilityReduceMotion) private var calm

    func body(content: Content) -> some View {
        content.safeAreaInset(edge: .bottom, spacing: 0) {
            if let notice = model.notice {
                HStack(spacing: 12) {
                    Text(notice.text).font(.subheadline).lineLimit(3)
                    Spacer(minLength: 0)
                    if notice.undo {
                        Button("Undo") { model.undo() }
                            .font(.subheadline.weight(.semibold))
                            .frame(minHeight: 44)
                            .accessibilityIdentifier("undo")
                    }
                }
                .foregroundStyle(t.bg)
                .tint(t.bg)
                .padding(.horizontal, 16)
                .padding(.vertical, notice.undo ? 4 : 14)
                .background(t.fg, in: .rect(cornerRadius: 14))
                .padding(.horizontal, 16)
                .padding(.bottom, 8)
                .gesture(DragGesture(minimumDistance: 12).onEnded { if $0.translation.height > 0 { model.notice = nil } })
                .transition(calm ? .opacity : .move(edge: .bottom).combined(with: .opacity))
                .task(id: notice.id) {
                    UIAccessibility.post(notification: .announcement, argument: notice.text)
                    try? await Task.sleep(for: .seconds(6))
                    if !Task.isCancelled, model.notice == notice { model.notice = nil }
                }
            }
        }
        .animation(.snappy, value: model.notice)
    }
}

/// The one filled button of a screen.
struct PrimaryButton: ButtonStyle {
    @Environment(\.theme) private var t
    @Environment(\.isEnabled) private var enabled

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.body.weight(.semibold))
            .multilineTextAlignment(.center)
            .padding(.horizontal, 16)
            .padding(.vertical, 12)
            .frame(maxWidth: .infinity, minHeight: 58)
            .foregroundStyle(t.stepFg)
            .background(t.step, in: .rect(cornerRadius: min(t.buttonRadius + 6, 29)))
            .opacity(!enabled ? 0.4 : configuration.isPressed ? 0.8 : 1)
    }
}

/// A neutral button next to or below the primary one.
struct QuietButton: ButtonStyle {
    @Environment(\.theme) private var t

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.subheadline.weight(.medium))
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .frame(maxWidth: .infinity, minHeight: 48)
            .foregroundStyle(t.fg)
            .background(t.button, in: .rect(cornerRadius: min(t.buttonRadius + 6, 24)))
            .opacity(configuration.isPressed ? 0.7 : 1)
    }
}

extension View {
    /// Background and rows of a system list in the theme's colours.
    func themedList(_ t: ThemeTokens) -> some View {
        scrollContentBackground(.hidden).background(t.bg.ignoresSafeArea())
    }
}
