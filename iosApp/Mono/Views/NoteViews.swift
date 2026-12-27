import SwiftUI

/// A note as it is read: points of a list, bold, underlined and struck through text (see NoteFormat).
struct NoteText: View {
    let note: String
    /// One plain paragraph may be centred; everything else is a block that begins at the left.
    var alignment = TextAlignment.leading
    @Environment(\.theme) private var t
    @Environment(\.dynamicTypeSize) private var textSize   // the bold font has to be made again for another size
    private static let most = 12

    var body: some View {
        let lines = NoteFormat.lines(note)
        if lines.count == 1, !lines[0].isPoint {
            Text(styled(lines[0])).lineLimit(6).multilineTextAlignment(alignment)
        } else {
            VStack(alignment: .leading, spacing: 4) {
                ForEach(lines.indices.prefix(Self.most), id: \.self) { i in
                    if lines[i].isPoint {
                        HStack(alignment: .firstTextBaseline, spacing: 8) {
                            Text(verbatim: "•").accessibilityHidden(true)
                            Text(styled(lines[i])).lineLimit(4)
                        }
                    } else {
                        Text(styled(lines[i])).lineLimit(4)
                    }
                }
                if lines.count > Self.most { Text(verbatim: "…").accessibilityHidden(true) }
            }
            .multilineTextAlignment(.leading)
        }
    }

    private func styled(_ line: NoteFormat.Line) -> AttributedString {
        var result = AttributedString()
        for run in line.runs {
            var part = AttributedString(run.text)
            if run.style.contains(.bold) {
                part.swiftUI.font = Font(t.noteFont(bold: true))
                part.swiftUI.foregroundColor = t.fg
            }
            if run.style.contains(.underline) { part.swiftUI.underlineStyle = .single }
            if run.style.contains(.strike) { part.swiftUI.strikethroughStyle = .single }
            result += part
        }
        return result
    }
}

/// The field for a note. The format is shown while typing; the buttons for it are above the keyboard.
struct NoteField: View {
    @Binding var note: String
    let id: String
    var minHeight = 24.0
    var began: () -> Void = {}
    @Environment(\.theme) private var t

    var body: some View {
        ZStack(alignment: .topLeading) {
            if note.isEmpty { Text("Note").foregroundStyle(t.muted).accessibilityHidden(true) }
            NoteEditor(note: $note, id: id, minHeight: minHeight, began: began)
        }
        .font(Font(t.noteFont(bold: false)))
        .padding(.vertical, 4)
    }
}

/// SwiftUI can edit formatted text only from iOS 26 on, so this is UIKit's text view.
private struct NoteEditor: UIViewRepresentable {
    @Binding var note: String
    let id: String
    let minHeight: Double
    let began: () -> Void
    @Environment(\.theme) private var t
    @Environment(\.dynamicTypeSize) private var textSize

    func makeCoordinator() -> NoteWriter { NoteWriter() }

    func makeUIView(context: Context) -> UITextView {
        let view = UITextView()
        view.isScrollEnabled = false   // it grows with the text, the form around it scrolls
        view.backgroundColor = .clear
        view.textContainerInset = .zero
        view.textContainer.lineFragmentPadding = 0
        view.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        view.accessibilityIdentifier = id
        view.accessibilityLabel = String(localized: "Note")
        view.delegate = context.coordinator
        context.coordinator.addBar(to: view)
        return view
    }

    func updateUIView(_ view: UITextView, context: Context) {
        let writer = context.coordinator
        writer.changed = { note = $0 }
        writer.began = began
        writer.show(note, in: view, look: .init(theme: t.id, size: textSize, font: t.noteFont(bold: false), bold: t.noteFont(bold: true), color: UIColor(t.fg)))
    }

    func sizeThatFits(_ proposal: ProposedViewSize, uiView: UITextView, context: Context) -> CGSize? {
        guard let width = proposal.width, width.isFinite, width > 0 else { return nil }
        return CGSize(width: width, height: max(minHeight, uiView.sizeThatFits(CGSize(width: width, height: .greatestFiniteMagnitude)).height.rounded(.up)))
    }
}

/// Turns what is typed into the text of the note and back. In the text view a point of a list begins with “• ”; the format of the letters
/// is an attribute of its own, from which their look follows.
private final class NoteWriter: NSObject, UITextViewDelegate {
    struct Look: Equatable {
        let theme: String
        let size: DynamicTypeSize
        let font, bold: UIFont
        let color: UIColor

        static func == (a: Look, b: Look) -> Bool { a.theme == b.theme && a.size == b.size && a.color == b.color }
    }

    var changed: (String) -> Void = { _ in }
    var began: () -> Void = {}
    private static let point = "• "
    private static let key = NSAttributedString.Key("monoStyle")
    private weak var view: UITextView?
    private var look: Look?
    /// The note as last passed on or shown; another one came from outside.
    private var known: String?
    private var buttons: [(style: NoteFormat.Style, item: UIBarButtonItem)] = []
    private var pointButton: UIBarButtonItem?

    // MARK: Text of the note and text view

    func show(_ note: String, in view: UITextView, look: Look) {
        self.view = view
        guard note != known || look != self.look else { return }
        self.look = look
        known = note
        let text = NSMutableAttributedString()
        for (i, line) in NoteFormat.lines(note).enumerated() {
            if i > 0 { text.append(NSAttributedString(string: "\n", attributes: attributes([]))) }
            if line.isPoint { text.append(NSAttributedString(string: Self.point, attributes: attributes([]))) }
            for run in line.runs { text.append(NSAttributedString(string: run.text, attributes: attributes(run.style))) }
        }
        view.attributedText = text
        view.typingAttributes = attributes([])
        indentPoints(view)
        updateBar()
    }

    private func attributes(_ style: NoteFormat.Style) -> [NSAttributedString.Key: Any] {
        guard let look else { return [:] }
        var result: [NSAttributedString.Key: Any] = [Self.key: style.rawValue, .font: style.contains(.bold) ? look.bold : look.font, .foregroundColor: look.color]
        if style.contains(.underline) { result[.underlineStyle] = NSUnderlineStyle.single.rawValue }
        if style.contains(.strike) { result[.strikethroughStyle] = NSUnderlineStyle.single.rawValue }
        return result
    }

    private func style(_ attributes: [NSAttributedString.Key: Any]) -> NoteFormat.Style { .init(rawValue: attributes[Self.key] as? Int ?? 0) }

    private func read(_ text: NSAttributedString) -> String {
        var lines = [NoteFormat.Line()]
        text.enumerateAttribute(Self.key, in: NSRange(location: 0, length: text.length)) { value, range, _ in
            let style = NoteFormat.Style(rawValue: value as? Int ?? 0)
            for (i, part) in (text.string as NSString).substring(with: range).split(separator: "\n", omittingEmptySubsequences: false).enumerated() {
                if i > 0 { lines.append(.init()) }
                if !part.isEmpty { lines[lines.count - 1].runs.append(.init(text: String(part), style: style)) }
            }
        }
        for i in lines.indices where lines[i].text.hasPrefix(Self.point) {
            lines[i].isPoint = true
            var rest = Self.point.count
            while rest > 0, !lines[i].runs.isEmpty {
                let taken = min(rest, lines[i].runs[0].text.count)
                lines[i].runs[0].text.removeFirst(taken)
                rest -= taken
                if lines[i].runs[0].text.isEmpty { lines[i].runs.removeFirst() }
            }
        }
        return NoteFormat.text(lines)
    }

    func textViewDidChange(_ view: UITextView) {
        if view.markedTextRange == nil { indentPoints(view) }
        let note = read(view.attributedText)
        known = note
        changed(note)
        updateBar()
    }

    func textViewDidBeginEditing(_ view: UITextView) {
        began()
        updateBar()
    }

    func textViewDidChangeSelection(_ view: UITextView) { updateBar() }

    /// The second line of a point begins below its text, not below the dot.
    private func indentPoints(_ view: UITextView) {
        guard let look else { return }
        let indented = NSMutableParagraphStyle()
        indented.headIndent = (Self.point as NSString).size(withAttributes: [.font: look.font]).width
        let storage = view.textStorage
        for line in lines(in: NSRange(location: 0, length: storage.length), of: view) where line.length > 0 {
            let style = isPoint(line, in: view) ? indented : NSParagraphStyle.default
            if (storage.attribute(.paragraphStyle, at: line.location, effectiveRange: nil) as? NSParagraphStyle ?? .default) != style {
                storage.addAttribute(.paragraphStyle, value: style, range: line)
            }
        }
    }

    // MARK: Points of a list

    /// The whole lines that a range touches, with their line breaks.
    private func lines(in range: NSRange, of view: UITextView) -> [NSRange] {
        let text = view.text as NSString, all = text.lineRange(for: range)
        var result: [NSRange] = [], at = all.location
        repeat {
            let line = text.lineRange(for: NSRange(location: at, length: 0))
            result.append(line)
            at = NSMaxRange(line)
        } while at < NSMaxRange(all)
        return result
    }

    private func isPoint(_ line: NSRange, in view: UITextView) -> Bool { (view.text as NSString).substring(with: line).hasPrefix(Self.point) }

    /// As if it had been typed, so that iOS can also take it back.
    private func replace(_ range: NSRange, with text: String, in view: UITextView) {
        guard let start = view.position(from: view.beginningOfDocument, offset: range.location), let end = view.position(from: start, offset: range.length),
              let place = view.textRange(from: start, to: end) else { return }
        view.replace(place, withText: text)
    }

    func textView(_ view: UITextView, shouldChangeTextIn range: NSRange, replacementText text: String) -> Bool {
        let whole = view.text as NSString, line = whole.lineRange(for: NSRange(location: range.location, length: 0)), point = Self.point.count
        let isPoint = isPoint(line, in: view), column = range.location - line.location
        if text == "\n", isPoint, column >= point {
            let isEmpty = whole.substring(with: line).trimmingCharacters(in: .newlines) == Self.point
            // Return goes on with the next point; on an empty one it ends the list
            if isEmpty { replace(NSRange(location: line.location, length: point), with: "", in: view) } else { replace(range, with: "\n" + Self.point, in: view) }
        } else if text == " ", !isPoint, column == 1, range.length == 0, whole.substring(with: line).hasPrefix("-") {
            replace(NSRange(location: line.location, length: 1), with: Self.point, in: view)
        } else if text.isEmpty, isPoint, range.length == 1, column < point {
            replace(NSRange(location: line.location, length: point), with: "", in: view)
        } else {
            return true
        }
        textViewDidChange(view)
        return false
    }

    @objc private func togglePoints() {
        guard let view else { return }
        let selected = view.selectedRange, touched = lines(in: selected, of: view), point = Self.point.count
        let all = touched.allSatisfy { isPoint($0, in: view) }
        var before = 0, inside = 0
        for (i, line) in touched.enumerated().reversed() where isPoint(line, in: view) == all {
            replace(NSRange(location: line.location, length: all ? point : 0), with: all ? "" : Self.point, in: view)
            let change = all ? -point : point
            if i == 0 { before = change } else { inside += change }
        }
        let start = max(touched[0].location, selected.location + before)
        view.selectedRange = NSRange(location: start, length: max(0, min(selected.length + inside, view.textStorage.length - start)))
        textViewDidChange(view)
    }

    // MARK: Buttons above the keyboard

    func addBar(to view: UITextView) {
        func item(_ icon: String, _ label: String, _ id: String, _ action: Selector) -> UIBarButtonItem {
            let item = UIBarButtonItem(image: UIImage(systemName: icon), style: .plain, target: self, action: action)
            item.accessibilityLabel = label
            item.accessibilityIdentifier = id
            return item
        }
        let points = item("list.bullet", String(localized: "List"), "noteList", #selector(togglePoints))
        pointButton = points
        buttons = [
            (.bold, item("bold", String(localized: "Bold"), "noteBold", #selector(toggleBold))),
            (.underline, item("underline", String(localized: "Underlined"), "noteUnderline", #selector(toggleUnderline))),
            (.strike, item("strikethrough", String(localized: "Struck through"), "noteStrike", #selector(toggleStrike))),
        ]
        let bar = UIToolbar(frame: CGRect(x: 0, y: 0, width: 360, height: 44))
        bar.items = [points] + buttons.map(\.item) + [
            UIBarButtonItem(systemItem: .flexibleSpace), item("keyboard.chevron.compact.down", String(localized: "Hide keyboard"), "noteClose", #selector(close)),
        ]
        bar.sizeToFit()
        view.inputAccessoryView = bar
    }

    @objc private func toggleBold() { toggle(.bold) }
    @objc private func toggleUnderline() { toggle(.underline) }
    @objc private func toggleStrike() { toggle(.strike) }
    @objc private func close() { view?.resignFirstResponder() }

    /// Without a selection it counts for what is typed next.
    private func toggle(_ part: NoteFormat.Style) {
        guard let view else { return }
        let range = view.selectedRange
        guard range.length > 0 else {
            var typing = attributes(style(view.typingAttributes).symmetricDifference(part))
            typing[.paragraphStyle] = view.typingAttributes[.paragraphStyle]
            view.typingAttributes = typing
            return updateBar()
        }
        let isOn = hasStyle(part, view)
        var runs: [(NoteFormat.Style, NSRange)] = []
        view.textStorage.enumerateAttribute(Self.key, in: range) { value, range, _ in runs.append((.init(rawValue: value as? Int ?? 0), range)) }
        for (old, range) in runs {
            for gone in [NSAttributedString.Key.underlineStyle, .strikethroughStyle] { view.textStorage.removeAttribute(gone, range: range) }
            view.textStorage.addAttributes(attributes(isOn ? old.subtracting(part) : old.union(part)), range: range)
        }
        textViewDidChange(view)
    }

    private func hasStyle(_ part: NoteFormat.Style, _ view: UITextView) -> Bool {
        guard view.selectedRange.length > 0 else { return style(view.typingAttributes).contains(part) }
        var all = true
        view.textStorage.enumerateAttribute(Self.key, in: view.selectedRange) { value, _, _ in
            if !NoteFormat.Style(rawValue: value as? Int ?? 0).contains(part) { all = false }
        }
        return all
    }

    private func updateBar() {
        guard let view else { return }
        for (style, item) in buttons { item.isSelected = hasStyle(style, view) }
        pointButton?.isSelected = lines(in: view.selectedRange, of: view).allSatisfy { isPoint($0, in: view) }
    }
}
