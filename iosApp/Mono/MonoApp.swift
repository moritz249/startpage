import SwiftUI

@main
struct MonoApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var delegate
    @State private var settings: DeviceSettings
    @State private var model: AppModel
    @Environment(\.scenePhase) private var phase

    init() {
        _settings = State(initialValue: DeviceSettings(isFirstStart: AppModel.isFirstStart))
        _model = State(initialValue: AppModel())
    }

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
