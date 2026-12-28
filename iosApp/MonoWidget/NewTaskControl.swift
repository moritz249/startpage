import SwiftUI
import WidgetKit

/// The round button for the Lock Screen and Control Center.
@available(iOS 18.0, *)
struct NewTaskControl: ControlWidget {
    var body: some ControlWidgetConfiguration {
        StaticControlConfiguration(kind: "newTask") {
            ControlWidgetButton(action: NewTaskIntent()) { Label("New task", systemImage: "rectangle.stack.badge.plus") }
        }
        .displayName("New task")
        .description("Opens Mono with the field for a new task.")
    }
}
