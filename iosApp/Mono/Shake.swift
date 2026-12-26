import UIKit

extension Notification.Name {
    static let shaken = Notification.Name("shaken")
}

/// Shaking the iPhone means Undo everywhere in iOS. While something is typed or a sheet is open, that stays with iOS.
extension UIWindow {
    open override func motionEnded(_ motion: UIEvent.EventSubtype, with event: UIEvent?) {
        super.motionEnded(motion, with: event)
        guard motion == .motionShake, UIAccessibility.isShakeToUndoEnabled, rootViewController?.presentedViewController == nil, !isTyping else { return }
        NotificationCenter.default.post(name: .shaken, object: nil)
    }
}

private extension UIView {
    var isTyping: Bool { isFirstResponder && self is UITextInput || subviews.contains { $0.isTyping } }
}
