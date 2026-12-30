import CoreImage.CIFilterBuiltins
import MonoCore
import SwiftUI

/// Sync without an account: turn it on, show the code to another device or join with its code.
struct SyncView: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @State private var input = ""
    /// The input that was no valid code. The message shows as long as exactly this is in the field: clearing it in `onChange` could
    /// come after the submit and take the new message away.
    @State private var refused: String?
    @State private var scanning = false
    /// A valid code that waits for the confirmation.
    @State private var joining: String?
    @State private var asking: Question?
    @State private var problem: String?
    @State private var deleting = false
    @State private var renaming = false
    @State private var deviceName = ""
    @State private var adding = false

    private enum Question: Identifiable {
        case newCode, delete
        var id: Self { self }
    }

    var body: some View {
        Form {
            if model.sync.code != nil { on } else { off }
            CopyOnce()
        }
        .foregroundStyle(t.fg)
        .themedList(t)
        .navigationTitle("Devices & sync")
        .navigationBarTitleDisplayMode(.inline)
        .sheet(isPresented: $adding) { AddDevice() }
        .sheet(isPresented: $scanning) {
            ScannerSheet { text in
                guard model.core.isSyncCode(input: text) else { return false }
                scanning = false
                joining = text
                return true
            }
        }
        .alert("Connect with this sync code?", isPresented: isJoining, presenting: joining) { code in
            Button("Connect") {
                _ = model.core.startSync(input: code)
                input = ""
            }
            Button("Cancel", role: .cancel) {}
        } message: { _ in
            Text("Your tasks and notes are then shared with everyone who knows this code. Only connect if the code comes from your own device.")
        }
        .alert(item: $asking) { question in
            switch question {
            case .newCode:
                Alert(
                    title: Text("Create a new code?"),
                    message: Text("The old code stops working and its data on the server is deleted. Your other devices have to connect again."),
                    primaryButton: .default(Text("New code")) { newCode() }, secondaryButton: .cancel()
                )
            case .delete:
                Alert(
                    title: Text("Delete sync data from the server?"),
                    message: Text("The encrypted data on the server is deleted and sync ends on all devices. Your tasks stay on each device."),
                    primaryButton: .destructive(Text("Delete")) { delete() }, secondaryButton: .cancel()
                )
            }
        }
    }

    private var isJoining: Binding<Bool> { Binding { joining != nil } set: { if !$0 { joining = nil } } }

    /// Sync needs a second device, so it goes straight on to adding one.
    private func newCode() {
        _ = model.core.createSyncCode()
        adding = true
    }

    // MARK: Off

    @ViewBuilder private var off: some View {
        Section {
            Button("Turn on sync", action: newCode).accessibilityIdentifier("syncOn")
        } footer: {
            Text("The same tasks on all your devices. No account, end-to-end encrypted.").foregroundStyle(t.muted)
        }
        .listRowBackground(t.panel)
        Section {
            Button("Scan QR code", systemImage: "qrcode.viewfinder") { scanning = true }
            TextField("Code or link", text: $input)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
                .font(.body.monospaced())
                .onSubmit(join)
                .accessibilityIdentifier("syncCode")
            Button("Connect", action: join).disabled(input.isEmpty)
        } header: {
            Text("Already have a code?")
        } footer: {
            if refused == input { Text("Not a valid code").foregroundStyle(t.danger) }
        }
        .listRowBackground(t.panel)
    }

    private func join() {
        if model.core.isSyncCode(input: input) { joining = input } else { refused = input }
    }

    // MARK: On

    @ViewBuilder private var on: some View {
        Section {
            TimelineView(.periodic(from: .now, by: 10)) { _ in
                Label(status, systemImage: model.sync.phase == "synced" ? "checkmark" : "arrow.triangle.2.circlepath")
                    .foregroundStyle(model.sync.phase == "failed" ? t.danger : t.fg)
            }
        } footer: {
            Text("Encrypted. Only your devices can read it.").foregroundStyle(t.muted)
        }
        .listRowBackground(t.panel)
        Section("Connected devices") {
            ForEach(model.core.devices(), id: \.id) { device($0) }
            Button("Add device", systemImage: "plus") { adding = true }
                .fontWeight(.semibold)
                .accessibilityIdentifier("addDevice")
        }
        .alert("Name of this device", isPresented: $renaming) {
            TextField("iPhone", text: $deviceName)
            Button("Save") { model.core.renameDevice(name: deviceName) }
            Button("Cancel", role: .cancel) {}
        }
        .listRowBackground(t.panel)
        Section {
            Button("Lost a device? New code") { asking = .newCode }
            Button("Turn off sync on this device") { model.core.stopSync() }
            Button("Delete data from the server", role: .destructive) { asking = .delete }
                .foregroundStyle(t.danger)
                .disabled(deleting)
        } footer: {
            if let problem { Text(problem).foregroundStyle(t.danger) }
        }
        .listRowBackground(t.panel)
    }

    private var status: String {
        switch model.sync.phase {
        case "synced":
            let minutes = Int(Date.now.timeIntervalSince(Date(ms: model.sync.at)) / 60)
            return minutes < 1 ? String(localized: "Synced just now") : String(localized: "Synced \(minutes) min ago")
        case "newer": return String(localized: "Another device has a newer version of Mono. Please update; until then this iPhone only reads.")
        case "failed": return String(localized: "No connection. Mono syncs as soon as it is back.")
        default: return String(localized: "Connecting …")
        }
    }

    private func device(_ entry: DeviceEntry) -> some View {
        let isThis = model.core.isThisDevice(id: entry.id)
        return LabeledContent {
            if isThis {
                Button("Rename") {
                    deviceName = entry.name
                    renaming = true
                }
                .font(.subheadline)
            } else {
                Button("Remove") { model.core.removeDevice(id: entry.id) }.font(.subheadline).foregroundStyle(t.danger)
            }
        } label: {
            Text(entry.name)
            Text(isThis ? String(localized: "This device") : Date(ms: entry.seen).formatted(.relative(presentation: .named)))
                .foregroundStyle(t.muted)
        }
    }

    private func delete() {
        deleting = true
        problem = nil
        model.core.deleteSyncData { ok in
            deleting = false
            if ok.boolValue {
                model.notice = .init(text: String(localized: "Deleted from the server. Sync is off."))
            } else {
                problem = String(localized: "Not deleted: no connection to the server. Please try again later.")
            }
        }
    }
}

/// The only place that shows the code: QR code to scan, or the code and the link to send.
private struct AddDevice: View {
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t
    @Environment(\.dismiss) private var dismiss
    /// The code that was just copied; the button says so for a moment.
    @State private var copied: String?

    var body: some View {
        NavigationStack {
            ScrollView {
                if let code = model.sync.code { content(code).padding(20) }
            }
            .background(t.bg.ignoresSafeArea())
            .foregroundStyle(t.fg)
            .navigationTitle("Add device")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button("Done") { dismiss() } } }
        }
        .onChange(of: model.sync.code == nil) { _, isOff in if isOff { dismiss() } }
    }

    private func content(_ code: String) -> some View {
        let link = model.core.syncLink(code: code)
        return VStack(spacing: 16) {
            if let qr = QRCode.image(link) {
                Image(uiImage: qr)
                    .interpolation(.none)
                    .resizable()
                    .scaledToFit()
                    .frame(maxWidth: 220)
                    .padding(12)
                    .background(.white, in: .rect(cornerRadius: 12))
                    .accessibilityLabel("QR code with the sync code")
            }
            Text("Scan with your other device").fontWeight(.semibold)
            Text(model.core.formatCode(code: code))
                .font(.callout.monospaced())
                .multilineTextAlignment(.center)
                .textSelection(.enabled)
                .accessibilityIdentifier("syncCodeText")
            Button { copy(code) } label: {
                Label(copied == code ? LocalizedStringKey("Copied") : LocalizedStringKey("Copy code"), systemImage: copied == code ? "checkmark" : "doc.on.doc")
            }
            .buttonStyle(PrimaryButton())
            .accessibilityIdentifier("copySyncCode")
            ShareLink(item: link) { Label("Send link to my other device", systemImage: "square.and.arrow.up").frame(minHeight: 44) }
            Text("Anyone who has the code can see your tasks. Only give it to your own devices.")
                .font(.footnote)
                .foregroundStyle(t.muted)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity)
    }

    private func copy(_ code: String) {
        UIPasteboard.general.string = model.core.formatCode(code: code)
        copied = code
        AccessibilityNotification.Announcement(String(localized: "Copied")).post()
        Task {
            try? await Task.sleep(for: .seconds(2))
            copied = nil
        }
    }
}

enum QRCode {
    static func image(_ text: String) -> UIImage? {
        let filter = CIFilter.qrCodeGenerator()
        filter.message = Data(text.utf8)
        filter.correctionLevel = "M"
        guard let output = filter.outputImage, let image = CIContext().createCGImage(output, from: output.extent) else { return nil }
        return UIImage(cgImage: image)
    }
}
