import SwiftUI

@main
struct MonoApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var delegate
    @State private var settings: DeviceSettings
    @State private var model: AppModel
    @Environment(\.scenePhase) private var phase

    init() {
        let settings = DeviceSettings(isFirstStart: AppModel.isFirstStart), model = AppModel()
        _settings = State(initialValue: settings)
        _model = State(initialValue: model)
        OutsideRequest.shared.holdTimer = { await model.holdTimerFromOutside($0, settings) }
        #if DEBUG
        Demo.pauseIfAsked()
        #endif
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
