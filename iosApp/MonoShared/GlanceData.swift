import Foundation
import Security

/// The small copy of the board that the widget shows. The tasks themselves stay in the app's own file: the widget can't change or
/// lose anything, and without this copy it only asks to open Mono.
nonisolated struct GlanceData: Codable, Equatable, Sendable {
    /// Colours as 0xRRGGBBAA.
    struct Palette: Codable, Equatable, Sendable {
        var bg, fg, muted: UInt32
        /// The background pattern of Start and its colour, nil without one.
        var wallpaper: String?
        var pattern: UInt32?
    }

    struct Phase: Codable, Equatable, Sendable {
        var isBreak: Bool
        var start, end: Date
        /// Remaining seconds while the timer is paused; beginning and end then say nothing.
        var pausedLeft: Int?
    }

    /// The large task; in the simple mode the first one in the list.
    var task: String?
    /// Its icon, unless icons are switched off.
    var icon: GlanceIcon?
    var next: [String]
    /// Number of open tasks, without those for someday.
    var open: Int
    var simple: Bool
    /// The running or paused phase, nil while the timer is off.
    var phase: Phase?
    var light, dark: Palette
    /// How strong the pattern is.
    var strength: Double?

    // MARK: Item in a shared keychain group, the only place both can read with a free Apple account
    // (it can't sign an app group, the usual shared folder)

    private static var item: [CFString: Any]? {
        guard let group = Bundle.main.object(forInfoDictionaryKey: "MonoKeychainGroup") as? String else { return nil }
        return [
            kSecClass: kSecClassGenericPassword, kSecAttrService: "glance", kSecAttrAccount: "glance", kSecAttrAccessGroup: group,
            kSecUseDataProtectionKeychain: true,
        ]
    }

    static func load() -> GlanceData? {
        guard var query = item else { return nil }
        query[kSecReturnData] = true
        var found: CFTypeRef?
        guard SecItemCopyMatching(query as CFDictionary, &found) == errSecSuccess, let data = found as? Data else { return nil }
        return try? JSONDecoder().decode(GlanceData.self, from: data)
    }

    /// False if Mono was signed without the keychain group: then opening it doesn't help. Reading can't tell, iOS only finds nothing there.
    static var isAllowed: Bool {
        guard var probe = item else { return false }
        probe[kSecAttrAccount] = "probe"
        probe[kSecValueData] = Data()
        probe[kSecAttrAccessible] = kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
        return SecItemAdd(probe as CFDictionary, nil) != errSecMissingEntitlement
    }

    /// False if the app was signed without the keychain group.
    func save() -> Bool {
        guard let item = Self.item, let data = try? JSONEncoder().encode(self) else { return false }
        // Readable while the iPhone is locked, for the Lock Screen; never in a backup for another device
        let new: [CFString: Any] = [kSecValueData: data, kSecAttrAccessible: kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly]
        let status = SecItemUpdate(item as CFDictionary, new as CFDictionary)
        if status == errSecItemNotFound { return SecItemAdd(item.merging(new) { $1 } as CFDictionary, nil) == errSecSuccess }
        return status == errSecSuccess
    }
}
