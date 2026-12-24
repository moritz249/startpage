import AVFoundation
import SwiftUI
import VisionKit

/// Scans a QR code with the camera. The picture never leaves the iPhone and isn't stored; typing the code always works too.
struct ScannerSheet: View {
    @Environment(\.dismiss) private var dismiss
    @State private var allowed: Bool?
    /// Gets the text of a code; returns whether it was the right kind.
    let found: (String) -> Bool

    var body: some View {
        NavigationStack {
            Group {
                if allowed == true && DataScannerViewController.isSupported {
                    Scanner(found: found).ignoresSafeArea(edges: .bottom)
                } else if allowed != nil {
                    ContentUnavailableView(
                        "Camera not available", systemImage: "camera",
                        description: Text("Allow the camera in iOS Settings, or type the code instead.")
                    )
                }
            }
            .navigationTitle("Scan QR code")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .cancellationAction) { Button("Cancel") { dismiss() } } }
        }
        .task { allowed = await AVCaptureDevice.requestAccess(for: .video) }
    }
}

private struct Scanner: UIViewControllerRepresentable {
    let found: (String) -> Bool

    func makeCoordinator() -> Coordinator { Coordinator(found: found) }

    func makeUIViewController(context: Context) -> DataScannerViewController {
        let scanner = DataScannerViewController(recognizedDataTypes: [.barcode(symbologies: [.qr])], isHighlightingEnabled: true)
        scanner.delegate = context.coordinator
        return scanner
    }

    func updateUIViewController(_ scanner: DataScannerViewController, context: Context) { try? scanner.startScanning() }

    static func dismantleUIViewController(_ scanner: DataScannerViewController, coordinator: Coordinator) { scanner.stopScanning() }

    final class Coordinator: NSObject, DataScannerViewControllerDelegate {
        private let found: (String) -> Bool
        private var finished = false

        init(found: @escaping (String) -> Bool) { self.found = found }

        func dataScanner(_ scanner: DataScannerViewController, didAdd added: [RecognizedItem], allItems: [RecognizedItem]) {
            for case .barcode(let code) in added where !finished {
                if let text = code.payloadStringValue, found(text) { finished = true }
            }
        }
    }
}
