import SwiftUI

/// The very first screen: what Mono is about, and one button.
struct WelcomeView: View {
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings
    @Environment(\.theme) private var t
    @State private var connecting = false

    var body: some View {
        VStack(spacing: 0) {
            Spacer()
            Text(verbatim: "mono").font(t.display(96)).tracking(-5).minimumScaleFactor(0.5).lineLimit(1).accessibilityAddTraits(.isHeader)
            Text("One task at a time.").font(.title3).multilineTextAlignment(.center).padding(.top, 12)
            Spacer()
            Button("Let’s go") {
                settings.welcomed = true
                model.wantsFirstTask = settings.simple
            }
            .buttonStyle(PrimaryButton())
            .accessibilityIdentifier("welcomeGo")
            Button { connecting = true } label: {
                Text("Get tasks from another device").underline().frame(minHeight: 48).contentShape(.rect)
            }
            .buttonStyle(.plain)
            .padding(.top, 8)
            .accessibilityIdentifier("welcomeConnect")
        }
        .padding(.horizontal, 24)
        .padding(.bottom, 24)
        .frame(maxWidth: 520)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .foregroundStyle(t.fg)
        .background { Backdrop() }
        .accessibilityElement(children: .contain)
        .accessibilityAddTraits(.isModal)
        .sheet(isPresented: $connecting, onDismiss: { if model.sync.phase != "off" { settings.welcomed = true } }) {
            NavigationStack {
                SyncView().toolbar { ToolbarItem(placement: .confirmationAction) { Button("Done") { connecting = false } } }
            }
        }
    }
}

/// The way through Mono as a picture: collect, pick three, do one.
struct FlowPicture: View {
    @Environment(\.theme) private var t

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            step("tray.and.arrow.down", "Collect everything", "New tasks go to “Next”.")
            arrow
            step("3.circle", "Pick three", "Drag up to three to “Now”.")
            arrow
            step("scope", "Do one", "Start shows only this one.")
            Label("Done? On to the next.", systemImage: "arrow.uturn.up").font(.subheadline).foregroundStyle(t.muted).padding(.top, 14)
        }
        .foregroundStyle(t.fg)
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private func step(_ icon: String, _ title: LocalizedStringKey, _ text: LocalizedStringKey) -> some View {
        HStack(spacing: 14) {
            Image(systemName: icon).font(.title2).frame(width: 52, height: 52).background(t.button, in: .rect(cornerRadius: 12)).accessibilityHidden(true)
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.headline)
                Text(text).font(.subheadline).foregroundStyle(t.muted)
            }
        }
        .accessibilityElement(children: .combine)
    }

    private var arrow: some View {
        Image(systemName: "arrow.down").font(.footnote.weight(.semibold)).foregroundStyle(t.muted).frame(width: 52, height: 26).accessibilityHidden(true)
    }
}

/// Shown once, when someone changes from the simple list to the full Mono.
struct FocusIntro: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 24) {
                    Text("One tap starts \(Int(model.state.focusMin)) minutes of focus, then a \(Int(model.state.breakMin)) minute break.").foregroundStyle(t.fg)
                    FlowPicture()
                }
                .padding(20)
            }
            .background(t.bg.ignoresSafeArea())
            .navigationTitle("How focus works")
            .navigationBarTitleDisplayMode(.inline)
            .safeAreaInset(edge: .bottom) {
                Button("Try it") {
                    dismiss()
                    model.goTo = .start
                }
                .buttonStyle(PrimaryButton())
                .accessibilityIdentifier("introGo")
                .padding(20)
            }
        }
    }
}
