#if FOCUS_LOCK
// Off until there is a paid developer account: Apple only allows blocking apps with the approved Family Controls entitlement,
// and with it a free account can no longer install Mono. How to turn it on: iosApp/README.md, “Focus lock”.
import DeviceActivity
import FamilyControls
import ManagedSettings
import Observation
import SwiftUI

/// Blocks the chosen apps and websites while a focus phase runs. iOS never tells Mono which ones they are.
@Observable
final class FocusLock {
    static let shared = FocusLock()

    /// Whether it is switched on and allowed in iOS.
    private(set) var isOn: Bool { didSet { defaults.set(isOn, forKey: "focusLock") } }
    /// iOS didn't allow it.
    private(set) var refused = false
    var selection: FamilyActivitySelection {
        didSet {
            defaults.set(try? JSONEncoder().encode(selection), forKey: "focusLockApps")
            apply()
        }
    }

    @ObservationIgnored private let defaults = UserDefaults.standard
    @ObservationIgnored private let store = ManagedSettingsStore(named: .init("focus"))
    @ObservationIgnored private let activity = DeviceActivityName("focus")
    @ObservationIgnored private var end: Date?

    private init() {
        isOn = defaults.bool(forKey: "focusLock")
        selection = defaults.data(forKey: "focusLockApps").flatMap { try? JSONDecoder().decode(FamilyActivitySelection.self, from: $0) } ?? .init()
    }

    /// The first time, iOS asks for permission.
    func turn(on: Bool) async {
        refused = false
        if on {
            do { try await AuthorizationCenter.shared.requestAuthorization(for: .individual) } catch { refused = true }
        }
        isOn = on && !refused
        apply()
    }

    /// `end`: until when the focus phase runs; nil = no focus phase, everything is free.
    func update(until end: Date?) {
        self.end = end
        apply()
    }

    private func apply() {
        let center = DeviceActivityCenter()
        center.stopMonitoring([activity])
        guard isOn, let end, end > .now else { return store.clearAllSettings() }
        // iOS frees the apps at the end through the extension in MonoShield/, even if Mono is closed. Without that plan nothing is
        // blocked, so that the apps can't stay blocked. iOS wants at least 15 minutes, so the plan begins in the past.
        let calendar = Calendar(identifier: .gregorian), parts: Set<Calendar.Component> = [.year, .month, .day, .hour, .minute, .second]
        let start = min(Date.now, end.addingTimeInterval(-16 * 60))
        let plan = DeviceActivitySchedule(
            intervalStart: calendar.dateComponents(parts, from: start), intervalEnd: calendar.dateComponents(parts, from: end), repeats: false
        )
        do { try center.startMonitoring(activity, during: plan) } catch { return store.clearAllSettings() }
        store.shield.applications = selection.applicationTokens
        store.shield.applicationCategories = .specific(selection.categoryTokens)
        store.shield.webDomains = selection.webDomainTokens
    }
}

/// The switch in the settings and the choice of apps.
struct FocusLockSection: View {
    @State private var choosing = false

    var body: some View {
        @Bindable var lock = FocusLock.shared
        Section {
            Toggle("Focus lock", isOn: Binding { lock.isOn } set: { on in Task { await lock.turn(on: on) } }).tint(.green)
            if lock.isOn {
                Button("Choose apps and websites") { choosing = true }
                    .familyActivityPicker(isPresented: $choosing, selection: $lock.selection)
            }
        } footer: {
            Text(lock.refused ? "iOS did not allow this. You can change it in iOS Settings under Screen Time."
                : "Blocks the apps and websites you choose while the focus timer runs.")
        }
    }
}
#endif
