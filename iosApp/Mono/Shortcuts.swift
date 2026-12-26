import AppIntents
import UIKit

/// Starts the focus timer: for Siri, Spotlight, the Action button and shortcuts.
nonisolated struct StartFocusIntent: AppIntent {
    static let title: LocalizedStringResource = "Start focus"
    static let description: IntentDescription? = IntentDescription("Opens Mono and starts the focus timer.")
    static let openAppWhenRun = true

    @MainActor func perform() async throws -> some IntentResult {
        OutsideRequest.shared.startFocus = true
        return .result()
    }
}

/// What Siri and Spotlight know without setting anything up. The German phrases are in de.lproj/AppShortcuts.strings.
nonisolated struct MonoShortcuts: AppShortcutsProvider {
    static var appShortcuts: [AppShortcut] {
        AppShortcut(
            intent: NewTaskIntent(), phrases: ["New task in \(.applicationName)", "Add a task to \(.applicationName)"],
            shortTitle: "New task", systemImageName: "plus"
        )
        AppShortcut(
            intent: StartFocusIntent(), phrases: ["Start focus in \(.applicationName)", "Start the timer in \(.applicationName)"],
            shortTitle: "Start focus", systemImageName: "timer"
        )
    }
}

/// The same two when the app icon is held down.
enum QuickAction: String {
    case newTask, startFocus

    /// The simple list has no timer.
    static func offer(withFocus: Bool) {
        let add = UIApplicationShortcutItem(
            type: newTask.rawValue, localizedTitle: String(localized: "New task"), localizedSubtitle: nil, icon: UIApplicationShortcutIcon(type: .add)
        )
        let focus = UIApplicationShortcutItem(
            type: startFocus.rawValue, localizedTitle: String(localized: "Start focus"), localizedSubtitle: nil, icon: UIApplicationShortcutIcon(systemImageName: "timer")
        )
        UIApplication.shared.shortcutItems = withFocus ? [add, focus] : [add]
    }

    /// The first view picks it up, as it does with the intents.
    static func run(_ item: UIApplicationShortcutItem) -> Bool {
        switch QuickAction(rawValue: item.type) {
        case .newTask: OutsideRequest.shared.newTask = true
        case .startFocus: OutsideRequest.shared.startFocus = true
        case nil: return false
        }
        return true
    }
}

/// SwiftUI has no way of its own to hear about quick actions.
final class AppDelegate: NSObject, UIApplicationDelegate {
    func application(_ application: UIApplication, configurationForConnecting session: UISceneSession, options: UIScene.ConnectionOptions) -> UISceneConfiguration {
        if let item = options.shortcutItem { _ = QuickAction.run(item) }   // Mono wasn't running
        let scene = UISceneConfiguration(name: nil, sessionRole: session.role)
        scene.delegateClass = SceneDelegate.self
        return scene
    }
}

final class SceneDelegate: NSObject, UIWindowSceneDelegate {
    func windowScene(_ windowScene: UIWindowScene, performActionFor item: UIApplicationShortcutItem, completionHandler: @escaping (Bool) -> Void) {
        completionHandler(QuickAction.run(item))
    }
}
