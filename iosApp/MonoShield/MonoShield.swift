import DeviceActivity
import Foundation
import ManagedSettings

/// Device Activity Monitor extension: iOS starts it at the end of a focus phase, even if Mono is closed, and it frees the apps
/// that `FocusLock` blocked. Not part of the project yet, see iosApp/README.md, “Focus lock”.
class MonoShield: DeviceActivityMonitor {
    override func intervalDidEnd(for activity: DeviceActivityName) {
        super.intervalDidEnd(for: activity)
        ManagedSettingsStore(named: .init("focus")).clearAllSettings()
    }
}
