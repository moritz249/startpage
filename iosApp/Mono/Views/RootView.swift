import MonoCore
import SwiftUI

enum Tab: Hashable { case start, board, routines, settings }

struct RootView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @State private var tab = Tab.start

    var body: some View {
        let theme = model.theme(settings.theme, settings)
        let mode = theme.mode
        // Its own view, so that it sees the light or dark chosen here
        Themed(theme: theme, tab: $tab)
            .preferredColorScheme(mode == .auto ? nil : mode == .dark ? .dark : .light)
            .onChange(of: model.goTo) { _, new in
                guard let new else { return }
                tab = existing(new)
                model.goTo = nil
            }
            .onChange(of: Shown(settings, model.run), initial: true) { tab = existing(tab) }
    }

    /// Which tabs there are depends on the settings; one that is gone leads to the tasks.
    private func existing(_ wanted: Tab) -> Tab {
        switch wanted {
        case .start where settings.simple && model.run == nil: .board
        case .routines where !settings.routinesOn: settings.simple ? .board : .start
        default: wanted
        }
    }

    private struct Shown: Equatable {
        let simple, routines, isRunning: Bool

        init(_ settings: DeviceSettings, _ run: RoutineRun?) {
            (simple, routines, isRunning) = (settings.simple, settings.routinesOn, run != nil)
        }
    }
}

/// What has to happen when a setting changes, wherever that was.
private struct Effects: ViewModifier {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @State private var explaining = false
    /// “New task” from outside the app: first only the field, then the full sheet with this text if wanted.
    @State private var quickly = false
    @State private var started: Started?

    private struct Started: Identifiable {
        let id = UUID()
        let text: String
    }

    private struct Notes: Equatable {
        let off: [String]
        let sound, routines: Bool
    }

    private var glance: Glance.Options {
        let theme = model.theme(settings.theme, settings)
        // A theme that is always light or always dark looks the same in the widget
        let light = theme.mode == .dark ? theme.dark : theme.light, dark = theme.mode == .light ? theme.light : theme.dark
        return Glance.Options(simple: settings.simple, simpleLater: settings.simpleLater, liveTimer: settings.liveTimer, taskWhenLocked: settings.taskWhenLocked, light: light.palette, dark: dark.palette)
    }

    func body(content: Content) -> some View {
        content
            .onChange(of: Notes(off: settings.notesOff, sound: settings.sound, routines: settings.routinesOn), initial: true) { _, new in
                model.setNotes(off: new.off, sound: new.sound, routines: new.routines)
            }
            .onChange(of: settings.stayAwake, initial: true) { _, on in model.setStayAwake(on) }
            .onChange(of: glance, initial: true) { _, new in model.setGlance(new) }
            // The look: what another device chose comes in, what is chosen here goes out
            .onChange(of: model.sharedLook, initial: true) { model.takeLook(settings) }
            .onChange(of: settings.look) { model.shareLook(settings) }
            .onChange(of: settings.theme) { model.shareLook(settings) }
            .onChange(of: settings.sameLook) { _, on in if on { model.takeLook(settings) } }
            .onChange(of: settings.runTimer) { model.planStepEnd() }
            // Wherever it was switched off: no timer goes on unseen
            .onChange(of: settings.timerOn) { _, on in if !on { model.resetTimer() } }
            .onAppear { if !settings.timerOn && model.state.timer.running { model.resetTimer() } }
            .onChange(of: settings.simple) { _, simple in
                if simple {
                    if model.state.timer.running { model.resetTimer() }
                    model.endPause()
                } else if !settings.focusExplained {
                    explaining = true
                }
            }
            .onOpenURL { model.open($0, settings) }
            // “New task” on the Lock Screen or in Control Center
            .onChange(of: OutsideRequest.shared.newTask, initial: true) { _, wanted in
                guard wanted else { return }
                OutsideRequest.shared.newTask = false
                guard settings.welcomed, !model.isAddingTask else { return }
                // Another sheet that is still open would lie on top. It closes as if it was pulled down
                if let top = UIApplication.shared.connectedScenes.compactMap({ ($0 as? UIWindowScene)?.keyWindow?.rootViewController }).first {
                    top.dismiss(animated: false)
                }
                quickly = true
            }
            .onChange(of: OutsideRequest.shared.startFocus, initial: true) { _, wanted in
                guard wanted else { return }
                OutsideRequest.shared.startFocus = false
                if settings.welcomed { model.startFocus(settings) }
            }
            .onChange(of: settings.simple, initial: true) { _, simple in QuickAction.offer(withFocus: !simple) }
            .modifier(UndoByShaking())
            .overlay {
                if quickly {
                    QuickAdd(close: { quickly = false }, more: { started = Started(text: $0); quickly = false })
                }
            }
            .sheet(item: $started) { AddTaskSheet(text: $0.text) }
            .sheet(isPresented: $explaining, onDismiss: { settings.focusExplained = true }) { FocusIntro() }
            .overlay { if !settings.welcomed { WelcomeView().transition(.opacity) } }
            .animation(.easeInOut(duration: 0.4), value: settings.welcomed)
    }
}

/// Shaking the iPhone takes back the last change, after a question.
private struct UndoByShaking: ViewModifier {
    @Environment(AppModel.self) private var model
    @State private var shaken: AppModel.Notice?
    @State private var asksUndo = false

    func body(content: Content) -> some View {
        content
            .onReceive(NotificationCenter.default.publisher(for: .shaken)) { _ in
                guard let last = model.undoable else { return }
                shaken = last
                asksUndo = true
            }
            .alert("Undo?", isPresented: $asksUndo, presenting: shaken) { last in
                Button(last.actionTitle ?? String(localized: "Undo")) { if model.undoable == last { model.undo() } }
                Button("Cancel", role: .cancel) {}
            } message: { Text($0.text) }
    }
}

private struct Themed: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.colorScheme) private var scheme
    @Environment(\.colorSchemeContrast) private var contrast
    let theme: Theme
    @Binding var tab: Tab

    var body: some View {
        let chosen = scheme == .dark ? theme.dark : theme.light
        let t = wantsContrast ? chosen.strengthened : chosen
        TabView(selection: $tab) {
            // The simple mode has no Start; only a running routine needs it
            if !settings.simple || model.run != nil {
                Group {
                    if let run = model.run { RunView(run: run, tab: $tab) } else { FocusView(tab: $tab) }
                }
                .modifier(NoticeOverlay())
                .tabItem { icon("house", "Start") }
                .tag(Tab.start)
            }
            Group { if settings.simple { SimpleListView() } else { BoardView() } }
                .modifier(RunBar(tab: $tab))
                .modifier(NoticeOverlay())
                .tabItem {
                    if settings.simple { icon("checklist", "Tasks") } else { icon(t.shapes ? "square.fill" : "rectangle.split.3x1", "Board") }
                }
                .tag(Tab.board)
            if settings.routinesOn {
                RoutinesView()
                    .modifier(RunBar(tab: $tab))
                    .modifier(NoticeOverlay())
                    .tabItem { icon("repeat", "Routines") }
                    .tag(Tab.routines)
            }
            SettingsView()
                .modifier(RunBar(tab: $tab))
                .modifier(NoticeOverlay())
                .tabItem { icon("gearshape", "Settings") }
                .tag(Tab.settings)
        }
        .tint(t.fg)
        .modifier(Effects())
        .environment(\.theme, t)
        .environment(\.font, t.textFont)
        // An own background can be dark in light mode: the system's own controls then follow it
        .environment(\.colorScheme, t.dark ? .dark : .light)
    }

    /// “Increase Contrast” in the iOS settings.
    private var wantsContrast: Bool {
        #if DEBUG
        if Demo.wantsContrast { return true }
        #endif
        return contrast == .increased
    }

    /// The tab bar shows only icons; the names are there for VoiceOver.
    private func icon(_ name: String, _ title: LocalizedStringKey) -> some View {
        Image(systemName: name).accessibilityLabel(title)
    }
}

/// The short message above the tab bar, with Undo. It goes by itself after six seconds or when swiped down. With VoiceOver or
/// Switch Control Undo has no time limit; the notice then has a button to close it.
private struct NoticeOverlay: ViewModifier {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @Environment(\.accessibilityReduceMotion) private var calm
    @Environment(\.accessibilityVoiceOverEnabled) private var voiceOver
    @Environment(\.accessibilitySwitchControlEnabled) private var switchControl

    func body(content: Content) -> some View {
        content.safeAreaInset(edge: .bottom, spacing: 0) {
            if let notice = model.notice {
                let stays = notice.undo && (voiceOver || switchControl)
                HStack(spacing: 12) {
                    Text(notice.text).font(.subheadline).lineLimit(3)
                    Spacer(minLength: 0)
                    if notice.undo {
                        Button(notice.actionTitle ?? String(localized: "Undo")) { model.undo() }
                            .font(.subheadline.weight(.semibold))
                            .frame(minHeight: 44)
                            .accessibilityIdentifier("undo")
                    }
                    if stays {
                        Button { model.notice = nil } label: { Image(systemName: "xmark").frame(width: 44, height: 44).contentShape(.rect) }
                            .accessibilityLabel("Close")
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
                    if stays { return }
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
    @Environment(DeviceSettings.self) private var settings
    @ScaledMetric private var letters = 17.0

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font((t.textFont ?? .system(size: letters * settings.buttonScale)).weight(.semibold))
            .multilineTextAlignment(.center)
            .minimumScaleFactor(0.6)
            .padding(.horizontal, 16)
            .padding(.vertical, 12 * settings.buttonScale)
            .frame(maxWidth: .infinity, minHeight: max(44, 58 * settings.buttonScale))
            .foregroundStyle(t.stepFg)
            .background(t.step, in: .rect(cornerRadius: min(t.buttonRadius + 6, 29)))
            .opacity(!enabled ? 0.4 : configuration.isPressed ? 0.8 : 1)
    }
}

/// A neutral button next to or below the primary one.
struct QuietButton: ButtonStyle {
    @Environment(\.theme) private var t
    @Environment(DeviceSettings.self) private var settings
    @ScaledMetric(relativeTo: .subheadline) private var letters = 15.0

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: letters * settings.buttonScale, weight: .medium))
            // Very large text gets smaller instead of breaking within a word
            .lineLimit(1)
            .minimumScaleFactor(0.5)
            .padding(.horizontal, 12)
            .padding(.vertical, 8 * settings.buttonScale)
            .frame(maxWidth: .infinity, minHeight: max(44, 48 * settings.buttonScale))
            .foregroundStyle(t.fg)
            .background(t.button, in: .rect(cornerRadius: min(t.buttonRadius + 6, 24)))
            .overlay(RoundedRectangle(cornerRadius: min(t.buttonRadius + 6, 24)).strokeBorder(t.edge))
            .opacity(configuration.isPressed ? 0.7 : 1)
    }
}

extension View {
    /// Background and rows of a system list in the theme's colours.
    func themedList(_ t: ThemeTokens) -> some View {
        scrollContentBackground(.hidden).background(t.page.ignoresSafeArea())
    }
}
