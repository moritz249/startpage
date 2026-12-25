import SwiftUI

enum Tab: Hashable { case start, board, routines, settings }

struct RootView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @State private var tab = Tab.start

    var body: some View {
        let theme = model.theme(settings.theme)
        let mode = theme.mode ?? settings.mode
        // Its own view, so that it sees the light or dark chosen here
        Themed(theme: theme, tab: $tab)
            .preferredColorScheme(mode == .auto ? nil : mode == .dark ? .dark : .light)
            .onChange(of: model.goTo) { _, new in
                guard let new else { return }
                tab = new == .routines && !settings.routinesOn ? .start : new
                model.goTo = nil
            }
            .onChange(of: settings.routinesOn, initial: true) { _, on in model.planReminders(routines: on) }
    }
}

extension AppModel {
    /// The theme with this id: one of Mono's or one of your own. Papier if it is gone.
    func theme(_ id: String) -> Theme {
        themes.first { $0.id == id }.flatMap { Theme($0) } ?? Theme.named(id)
    }
}

private struct Themed: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.colorScheme) private var scheme
    let theme: Theme
    @Binding var tab: Tab

    var body: some View {
        let t = scheme == .dark ? theme.dark : theme.light
        TabView(selection: $tab) {
            Group {
                if let run = model.run { RunView(run: run) } else { FocusView(tab: $tab) }
            }
                .modifier(NoticeOverlay())
                .tabItem { Label("Start", systemImage: "house") }
                .tag(Tab.start)
            BoardView()
                .modifier(RunBar(tab: $tab))
                .modifier(NoticeOverlay())
                .tabItem { Label("Board", systemImage: "rectangle.split.3x1") }
                .tag(Tab.board)
            if settings.routinesOn {
                RoutinesView()
                    .modifier(RunBar(tab: $tab))
                    .modifier(NoticeOverlay())
                    .tabItem { Label("Routines", systemImage: "repeat") }
                    .tag(Tab.routines)
            }
            SettingsView()
                .modifier(RunBar(tab: $tab))
                .modifier(NoticeOverlay())
                .tabItem { Label("Settings", systemImage: "gearshape") }
                .tag(Tab.settings)
        }
        .tint(t.fg)
        .environment(\.theme, t)
        // An own background can be dark in light mode: the system's own controls then follow it
        .environment(\.colorScheme, t.dark ? .dark : .light)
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
                        Button(notice.actionTitle ?? String(localized: "Undo")) { model.undo() }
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
