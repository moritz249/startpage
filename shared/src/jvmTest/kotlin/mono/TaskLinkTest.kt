package mono

import mono.board.RawDeflate
import mono.board.TaskLink
import mono.model.MonoState
import mono.model.TaskColor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class TaskLinkTest {
    /** Made by the web app's `packTasks()` (CompressionStream 'deflate-raw'). */
    private val webLink = "https://moritz249.github.io/startpage/#take=zbc4xCgIxEIXhqwyvjoVtDmAhChaChVjM7g6ybMiESdSFZS9i4x2s7byQR5C0Yv1_8N6EK_zSIeoN_oiD9UUomSbNHHByaLgdgp5rXPUjNf0g9Hncn3DYmSQ2ocKj5GoDF7EqN8IWac2Jo2SpqdMoexkLfLyE4NBqUMvw0--kh0mHuT4q8h8sKEvsqChtM23frxDEMM9f"
    private val webJson = """{"v":1,"now":["Write proposal"],"backlog":["Fix bike 🚲","Prepare taxes"],"later":["Learn Japanese"],""" +
        """"doneText":null,"colors":{"Write proposal":"red"},"notes":{"Write proposal":"- send to Ms Müller"}}"""

    @Test
    fun readsALinkFromTheWebApp() {
        val t = TaskLink.unpack(TaskLink.codeOf(webLink)!!, RawDeflate::inflate)
        assertEquals(listOf("Write proposal"), t.now)
        assertEquals(listOf("Fix bike 🚲", "Prepare taxes"), t.backlog)
        assertEquals(listOf("Learn Japanese"), t.later)
        assertEquals(mapOf("Write proposal" to TaskColor.RED), t.colors)
        assertEquals("- send to Ms Müller", t.notes["Write proposal"])
        assertEquals(4, t.count)
    }

    @Test
    fun writesTheSameJsonAsTheWebApp() {
        val s = MonoState(
            now = listOf("Write proposal"), backlog = listOf("Fix bike 🚲", "Prepare taxes"), later = listOf("Learn Japanese"),
            colors = mapOf("Write proposal" to TaskColor.RED), notes = mapOf("Write proposal" to "- send to Ms Müller"),
        )
        assertEquals(webJson, TaskLink.json(s))
        // round trip, compressed and plain
        for (deflate in listOf(RawDeflate::deflate, null)) {
            val link = TaskLink.link(s, deflate)
            val t = TaskLink.unpack(TaskLink.codeOf(link)!!, RawDeflate::inflate)
            assertEquals(s.open, t.now + t.backlog + t.later)
        }
    }

    @Test
    fun badInputIsRejected() {
        assertNull(TaskLink.codeOf("https://moritz249.github.io/startpage/#sync=abc"))
        assertFailsWith<IllegalArgumentException> { TaskLink.unpack("zAAAA", RawDeflate::inflate) }
        assertFailsWith<IllegalArgumentException> { TaskLink.unpack("x123", RawDeflate::inflate) }
    }
}
