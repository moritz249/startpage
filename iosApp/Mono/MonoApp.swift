import SwiftUI

@main
struct MonoApp: App {
    @State private var model = AppModel()
    @State private var settings = DeviceSettings()
    @Environment(\.scenePhase) private var phase

    var body: some Scene {
        WindowGroup {
            RootView()
                .environment(model)
                .environment(settings)
        }
        .onChange(of: phase) { _, new in
            switch new {
            case .active: model.becameActive()
            case .background: model.wentToBackground()
            default: break
            }
        }
    }
}
