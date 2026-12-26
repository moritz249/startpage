import SwiftUI

/// Swiping left or right goes to the tab next to it: Start, board, routines. It only belongs to the first page of a tab, so that
/// swiping back from a page further in stays what it is; and a row that has its own buttons behind a swipe keeps them.
struct TabSwipe: ViewModifier {
    let from: Tab
    @Environment(AppModel.self) private var model
    @Environment(DeviceSettings.self) private var settings

    /// Where the rows with a swipe of their own are on the screen right now.
    private static var rows: [UUID: CGRect] = [:]
    /// When a finger last moved sideways, or two fingers pinched. Times, because a gesture that iOS cancels has no end.
    private static var movedAt = Date.distantPast
    private static var pinchedAt = Date.distantPast

    /// A button under the finger must not go off at the end of a swipe.
    static var isMoving: Bool { Date.now.timeIntervalSince(movedAt) < 0.3 }
    static func pinched() { pinchedAt = .now }

    private var tabs: [Tab] {
        [!settings.simple || model.run != nil ? .start : nil, .board, settings.routinesOn ? .routines : nil].compactMap { $0 }
    }

    func body(content: Content) -> some View {
        content.simultaneousGesture(
            DragGesture(minimumDistance: 24, coordinateSpace: .global)
                .onChanged { if isSideways($0.translation) { Self.movedAt = .now } }
                .onEnded { value in
                    let start = value.startLocation
                    guard isSideways(value.translation), abs(value.translation.width) > 70,
                          Date.now.timeIntervalSince(Self.pinchedAt) > 0.5,
                          !Self.rows.values.contains(where: { $0.contains(start) }),
                          let at = tabs.firstIndex(of: from)
                    else { return }
                    let next = at + (value.translation.width < 0 ? 1 : -1)
                    if tabs.indices.contains(next) { model.goTo = tabs[next] }
                }
        )
    }

    private func isSideways(_ way: CGSize) -> Bool { abs(way.width) > 2 * abs(way.height) }

    /// For a row with `swipeActions`.
    struct Excluded: ViewModifier {
        @State private var id = UUID()

        func body(content: Content) -> some View {
            content
                .onGeometryChange(for: CGRect.self) { $0.frame(in: .global) } action: { TabSwipe.rows[id] = $0 }
                .onDisappear { TabSwipe.rows[id] = nil }
        }
    }
}
