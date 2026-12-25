import MonoCore
import SwiftUI

/// The hints on Start after the first change to the full Mono: add a task, bring it to Now, start the timer, find the board.
enum TourStep {
    case add, pull, timer, board

    static let count = 3

    var number: Int {
        switch self {
        case .add: 1
        case .pull, .timer: 2
        case .board: 3
        }
    }
}

/// One hint. It stands right above the large button it is about and takes its own place, so it never covers the task.
struct TourBubble: View {
    let step: TourStep
    let number: Int
    let go: () -> Void
    let skip: () -> Void
    @Environment(AppModel.self) private var model
    @Environment(\.theme) private var t

    var body: some View {
        VStack(spacing: 0) {
            VStack(alignment: .leading, spacing: 4) {
                HStack(alignment: .firstTextBaseline, spacing: 10) {
                    if step == .board { Image(systemName: t.shapes ? "square.fill" : "rectangle.split.3x1").accessibilityHidden(true) }
                    text.fixedSize(horizontal: false, vertical: true)
                }
                .padding(.top, 14)
                HStack(spacing: 4) {
                    Text(verbatim: "\(number)/\(TourStep.count)").font(.footnote.monospacedDigit()).opacity(0.8)
                    Spacer(minLength: 0)
                    Button(action: skip) { Text("Skip").padding(.horizontal, 10).frame(minHeight: 44).contentShape(.rect) }
                        .accessibilityLabel("Skip the tour")
                        .accessibilityIdentifier("tourSkip")
                    Button(action: go) {
                        Text(action)
                            .fontWeight(.semibold)
                            .foregroundStyle(t.fg)
                            .padding(.horizontal, 14)
                            .frame(minHeight: 34)
                            .background(t.bg, in: Capsule())
                            .frame(minHeight: 44)
                            .contentShape(.rect)
                    }
                    .accessibilityIdentifier("tourGo")
                }
                .buttonStyle(.plain)
                .padding(.bottom, 6)
            }
            .font(.subheadline)
            .foregroundStyle(t.bg)
            .padding(.horizontal, 16)
            .frame(maxWidth: 420, alignment: .leading)
            .background(t.fg, in: .rect(cornerRadius: 14))
            // The board is a tab, not the button below
            if step != .board { Tip().fill(t.fg).frame(width: 18, height: 9).accessibilityHidden(true) }
        }
        .accessibilityElement(children: .contain)
        .transition(.opacity)
    }

    private var text: Text {
        switch step {
        case .add: Text("Add tasks here. They go to “Next”.")
        case .pull: Text("Your task is waiting in “Next”. Move it to “Now” here and get started.")
        case .timer: Text("One tap gives you \(Int(model.state.focusMin)) min of focus, then \(Int(model.state.breakMin)) min of break. Tap the time to change it or to turn the timer off.")
        case .board: Text("The board shows all your tasks: Now, Next and Someday. Press, hold and drag to sort them.")
        }
    }

    private var action: LocalizedStringKey {
        switch step {
        case .add: "Add a task"
        case .pull: "Begin"
        case .timer: "Got it"
        case .board: "Show board"
        }
    }

    nonisolated private struct Tip: Shape {
        func path(in rect: CGRect) -> Path {
            var path = Path()
            path.move(to: CGPoint(x: rect.minX, y: rect.minY))
            path.addLine(to: CGPoint(x: rect.maxX, y: rect.minY))
            path.addLine(to: CGPoint(x: rect.midX, y: rect.maxY))
            path.closeSubpath()
            return path
        }
    }
}
