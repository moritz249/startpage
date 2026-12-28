package app.mono.android

/**
 * The little formatting a note can have. It is saved as plain text, so that every version of Mono can still show and sync it:
 * `- ` begins a point of a list, `**bold**`, `__underlined__` and `~~struck through~~` within a line (docs/sync-format.md).
 */
object NoteFormat {
    enum class Style(val mark: String) { BOLD("**"), UNDERLINE("__"), STRIKE("~~") }

    /** A part of a line; [isMark] = the marks themselves, which only the editor shows. */
    data class Part(val text: String, val styles: Set<Style> = emptySet(), val isMark: Boolean = false)
    data class Line(val isPoint: Boolean, val parts: List<Part>) {
        /** Without the marks. */
        val runs: List<Part> get() = parts.filter { !it.isMark }
        val text: String get() = runs.joinToString("") { it.text }
    }

    fun lines(note: String): List<Line> = note.replace("\r\n", "\n").split("\n").map { l ->
        val point = l.startsWith("- ") || l.startsWith("• ")
        Line(point, parts(if (point) l.drop(2) else l))
    }

    /** In one line, for the rows of the lists. */
    fun plain(note: String): String =
        lines(note).filter { it.text.isNotBlank() }.joinToString("  ") { (if (it.isPoint) "• " else "") + it.text }

    /** Nothing but the beginning of a list: then there is no note. */
    fun isEmpty(note: String): Boolean = lines(note).all { it.text.isBlank() }

    /** A pair of marks counts only if the text between them doesn't begin or end with a space. Everything else stays as typed. */
    fun parts(s: String): List<Part> {
        /** The style, if exactly two of the same marks stand here. */
        fun mark(i: Int): Style? {
            if (i < 0 || i + 1 >= s.length || s[i] != s[i + 1]) return null
            if (s.getOrNull(i - 1) == s[i] || s.getOrNull(i + 2) == s[i]) return null
            return Style.entries.firstOrNull { it.mark[0] == s[i] }
        }
        val out = mutableListOf<Part>()
        var open = emptySet<Style>()
        var i = 0
        while (i < s.length) {
            val st = mark(i)
            if (st != null) {
                val ends = st in open
                val counts = if (ends) !s[i - 1].isWhitespace()
                else i + 2 < s.length && !s[i + 2].isWhitespace() && (i + 3 until s.length).any { mark(it) == st && !s[it - 1].isWhitespace() }
                if (counts) {
                    open = if (ends) open - st else open + st
                    out += Part(st.mark, isMark = true)
                    i += 2
                    continue
                }
            }
            val last = out.lastOrNull()
            if (last != null && !last.isMark && last.styles == open) out[out.size - 1] = last.copy(text = last.text + s[i]) else out += Part(s[i].toString(), open)
            i++
        }
        return if (out.isNotEmpty() && out.all { it.isMark }) listOf(Part(s)) else out   // nothing but marks: they are the text
    }

    // ---- Editing: text and selection in, text and selection out ----

    data class Edit(val text: String, val start: Int, val end: Int = start)

    private fun lineStart(t: String, at: Int) = t.lastIndexOf('\n', at - 1) + 1
    private fun lineEnd(t: String, at: Int) = t.indexOf('\n', at).let { if (it < 0) t.length else it }

    /** The list button: turns the touched lines into points, or back if they all are. */
    fun togglePoints(e: Edit): Edit {
        val from = lineStart(e.text, e.start)
        val to = lineEnd(e.text, e.end)
        val lines = e.text.substring(from, to).split("\n")
        val all = lines.all { it.startsWith("- ") }
        val new = lines.map { if (all) it.drop(2) else if (it.startsWith("- ")) it else "- $it" }
        val text = e.text.replaceRange(from, to, new.joinToString("\n"))
        val first = new[0].length - lines[0].length
        val start = (e.start + first).coerceAtLeast(from)
        return Edit(text, start, (e.end + text.length - e.text.length).coerceAtLeast(start))
    }

    /** Puts the marks of [style] around the selection, or takes them away. Without a selection they go around the word at the cursor. */
    fun toggle(e: Edit, style: Style): Edit {
        val t = e.text
        val m = style.mark
        var a = e.start
        var b = e.end
        if (a == b) {
            while (a > 0 && !t[a - 1].isWhitespace()) a--
            while (b < t.length && !t[b].isWhitespace()) b++
        }
        while (a < b && t[a].isWhitespace()) a++
        while (b > a && t[b - 1].isWhitespace()) b--
        if (a == b) return e
        if (t.startsWith(m, a) && t.substring(a, b).endsWith(m) && b - a > 2 * m.length)
            return Edit(t.substring(0, a) + t.substring(a + 2, b - 2) + t.substring(b), a, b - 4)
        if (a >= 2 && t.startsWith(m, a - 2) && t.startsWith(m, b)) return Edit(t.substring(0, a - 2) + t.substring(a, b) + t.substring(b + 2), a - 2, b - 2)
        val from = lineStart(t, a)
        if (from == a && t.startsWith("- ", a) && b > a + 2) a += 2   // the mark goes behind the point
        if (t.substring(a, b).contains('\n')) {   // marks only work within a line
            var k = a
            val out = StringBuilder(t.substring(0, a))
            for (l in t.substring(a, b).split("\n")) {
                if (k > a) out.append('\n')
                val head = if (l.startsWith("- ")) "- " else ""
                val body = l.removePrefix(head).trim()
                out.append(head).append(if (body.isEmpty()) "" else m + body + m)
                k += l.length + 1
            }
            val end = out.length
            return Edit(out.append(t.substring(b)).toString(), a, end)
        }
        return Edit(t.substring(0, a) + m + t.substring(a, b) + m + t.substring(b), a + 2, b + 2)
    }

    /** After typing: Return goes on with the next point; on an empty one it ends the list. */
    fun typed(before: String, now: Edit): Edit {
        val t = now.text
        if (now.start != now.end || t.length != before.length + 1 || now.start == 0 || t[now.start - 1] != '\n') return now
        val from = lineStart(t, now.start - 1)
        val line = t.substring(from, now.start - 1)
        if (!line.startsWith("- ")) return now
        if (line.isNotBlank() && line.drop(2).isBlank()) return Edit(t.removeRange(from, now.start), from)
        return Edit(t.substring(0, now.start) + "- " + t.substring(now.start), now.start + 2)
    }
}
