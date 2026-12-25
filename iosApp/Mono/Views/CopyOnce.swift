import MonoCore
import SwiftUI

/// “Continue on another device” without sync: the open tasks once, as a link or QR code. Nothing goes through a server; the tasks
/// are in the part of the link that browsers keep to themselves.
struct CopyOnce: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @State private var scanning = false
    @State private var showing = false
    @State private var input = ""
    @State private var problem = false
    @State private var offered: TakenTasks?

    var body: some View {
        Section {
            if !model.state.open.isEmpty {
                Button("Show QR code and link", systemImage: "qrcode") { showing = true }
                    .accessibilityIdentifier("sendTasks")
                    .sheet(isPresented: $showing) { SendTasks() }
            }
            Button("Scan tasks from another device", systemImage: "qrcode.viewfinder") { scanning = true }
                .sheet(isPresented: $scanning) {
                    ScannerSheet { text in
                        guard offer(text) else { return false }
                        scanning = false
                        return true
                    }
                }
                .alert("Take over the tasks from this link?", isPresented: Binding { offered != nil } set: { if !$0 { offered = nil } }, presenting: offered) { tasks in
                    Button("Take over") {
                        model.take(tasks)
                        input = ""
                    }
                    Button("Cancel", role: .cancel) {}
                } message: { tasks in
                    Text("The link contains \(Int(tasks.count)) tasks. They replace your open tasks; you can undo it afterwards. Only take them over if you made the link yourself or trust the sender.")
                }
            TextField("Paste a link with tasks", text: $input)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
                .onChange(of: input) { problem = false }
                .onSubmit { if !input.isEmpty { problem = !offer(input) } }
                .accessibilityIdentifier("takeLink")
        } header: {
            Text("Copy once")
        } footer: {
            if problem {
                Text("There are no tasks in this link.").foregroundStyle(t.danger)
            } else {
                Text("Takes your open tasks to another device a single time, without sync.").foregroundStyle(t.muted)
            }
        }
        .listRowBackground(t.panel)
    }

    private func offer(_ text: String) -> Bool {
        guard let tasks = model.tasks(in: text), tasks.count > 0 else { return false }
        offered = tasks
        return true
    }
}

private struct SendTasks: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss
    @State private var link = ""

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 20) {
                    if let qr = QRCode.image(link) {
                        Image(uiImage: qr)
                            .interpolation(.none)
                            .resizable()
                            .scaledToFit()
                            .frame(maxWidth: 280)
                            .padding(12)
                            .background(.white, in: .rect(cornerRadius: 12))
                            .accessibilityLabel("QR code with your open tasks")
                    } else if !link.isEmpty {
                        Text("Too many tasks for a QR code. Please send the link.").foregroundStyle(t.muted)
                    }
                    Text("Scan it with the other device, or send yourself the link.").foregroundStyle(t.muted).multilineTextAlignment(.center)
                    ShareLink(item: link) { Label("Send the link", systemImage: "square.and.arrow.up") }
                        .buttonStyle(PrimaryButton())
                        .accessibilityIdentifier("shareTasks")
                }
                .padding(20)
            }
            .background(t.bg.ignoresSafeArea())
            .foregroundStyle(t.fg)
            .navigationTitle("Continue on another device")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button("Done") { dismiss() } } }
        }
        .onAppear { link = model.taskLink() }
    }
}
