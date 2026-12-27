import Foundation

/// The little formatting a note can have. It is saved as plain text, so that every version of Mono can still show and sync it:
/// `- ` begins a point of a list, `**bold**`, `__underlined__` and `~~struck through~~` within a line (docs/sync-format.md).
nonisolated enum NoteFormat {
    struct Style: OptionSet, Hashable {
        let rawValue: Int
        static let bold = Style(rawValue: 1), underline = Style(rawValue: 2), strike = Style(rawValue: 4)
    }

    struct Run: Equatable {
        var text: String
        var style: Style = []
    }

    struct Line: Equatable {
        var isPoint = false
        var runs: [Run] = []
        var text: String { runs.map(\.text).joined() }
    }

    private static let marks: [(mark: Character, style: Style)] = [("*", .bold), ("_", .underline), ("~", .strike)]

    static func lines(_ note: String) -> [Line] {
        note.replacingOccurrences(of: "\r\n", with: "\n").split(separator: "\n", omittingEmptySubsequences: false).map { line in
            for point in ["- ", "• "] where line.hasPrefix(point) { return Line(isPoint: true, runs: runs(line.dropFirst(2))) }
            return Line(runs: runs(line))
        }
    }

    static func text(_ lines: [Line]) -> String { lines.map { ($0.isPoint ? "- " : "") + marked($0.runs) }.joined(separator: "\n") }

    /// Without any marks, in one line: for the rows of the lists.
    static func plain(_ note: String) -> String {
        lines(note).map { ($0.isPoint ? "• " : "") + $0.text }.filter { !$0.allSatisfy(\.isWhitespace) }.joined(separator: "  ")
    }

    /// A pair of marks counts only if the text between them doesn't begin or end with a space. Everything else stays as it was typed.
    private static func runs(_ line: Substring) -> [Run] {
        let letters = Array(line)
        /// The style, if exactly two of the same marks stand here.
        func mark(_ i: Int) -> Style? {
            guard i + 1 < letters.count, letters[i] == letters[i + 1], let found = marks.first(where: { $0.mark == letters[i] }) else { return nil }
            if i > 0, letters[i - 1] == letters[i] { return nil }
            if i + 2 < letters.count, letters[i + 2] == letters[i] { return nil }
            return found.style
        }
        var result: [Run] = [], open: Style = [], i = 0
        while i < letters.count {
            if let style = mark(i) {
                let ends = open.contains(style)
                let begins = !ends && i + 2 < letters.count && !letters[i + 2].isWhitespace
                    && letters.indices.contains { $0 > i + 2 && mark($0) == style && !letters[$0 - 1].isWhitespace }
                if ends ? !letters[i - 1].isWhitespace : begins {
                    open.formSymmetricDifference(style)
                    i += 2
                    continue
                }
            }
            if result.last?.style == open { result[result.count - 1].text.append(letters[i]) } else { result.append(Run(text: String(letters[i]), style: open)) }
            i += 1
        }
        // Nothing but marks: they are the text
        return result.isEmpty && !letters.isEmpty ? [Run(text: String(line))] : result
    }

    private static func marked(_ runs: [Run]) -> String {
        var letters = runs.flatMap { run in run.text.map { (letter: $0, style: run.style) } }
        // Spaces at the edge of a formatted part lose the format, or its marks wouldn't be read again
        for (_, style) in marks {
            for order in [Array(letters.indices), letters.indices.reversed()] {
                var before = false
                for i in order {
                    if letters[i].letter.isWhitespace && !before { letters[i].style.remove(style) }
                    before = letters[i].style.contains(style)
                }
            }
        }
        var result = "", open: Style = []
        func change(to new: Style) {
            for (mark, style) in marks.reversed() where open.contains(style) && !new.contains(style) { result += String(repeating: mark, count: 2) }
            for (mark, style) in marks where new.contains(style) && !open.contains(style) { result += String(repeating: mark, count: 2) }
            open = new
        }
        for (letter, style) in letters {
            if style != open { change(to: style) }
            result.append(letter)
        }
        change(to: [])
        return result
    }
}
