package mono

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import mono.board.Board
import mono.board.BoardResult
import mono.model.Column
import mono.model.Done
import mono.model.MonoState
import mono.model.TaskColor
import mono.model.TimerMode
import mono.timer.FocusTimer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.fail

class BoardTest {
    private fun ok(r: BoardResult): MonoState = (r as? BoardResult.Ok)?.state ?: fail("expected Ok, got $r")

    @Test
    fun addGoesToFocusWhenNowIsEmptyOtherwiseToNext() {
        var s = ok(Board.add(MonoState(), "  Write   proposal "))
        assertEquals(listOf("Write proposal"), s.now)
        s = ok(Board.add(s, "Taxes"))
        assertEquals(listOf("Taxes"), s.backlog)
        s = ok(Board.add(s, "Japanese", Column.SOMEDAY))
        assertEquals(listOf("Japanese"), s.later)
    }

    @Test
    fun addAsFocusGoesToTheFrontAndPushesTheFourthToNext() {
        val s = ok(Board.add(MonoState(now = listOf("A", "B", "C"), backlog = listOf("X"), doneText = "Old"), "D", Column.NOW))
        assertEquals(listOf("D", "A", "B"), s.now)
        assertEquals(listOf("C", "X"), s.backlog)
        assertNull(s.doneText)
    }

    @Test
    fun duplicatesAndEmptyTextAreRefused() {
        val s = MonoState(backlog = listOf("A"))
        assertEquals(BoardResult.Duplicate(Column.NEXT), Board.add(s, " A "))
        assertEquals(BoardResult.Invalid, Board.add(s, "   "))
    }

    @Test
    fun addingADoneTaskAgainTakesItOffTheDoneList() {
        val s = ok(Board.add(MonoState(history = listOf(Done("A", 1))), "A"))
        assertEquals(emptyList(), s.history)
    }

    @Test
    fun completingTheFocusShowsItMovesTimeAndResetsTheTimer() {
        var s = MonoState(now = listOf("A", "B"), spent = mapOf("A" to 60_000), colors = mapOf("A" to TaskColor.RED))
        s = FocusTimer.start(s, 1_000)
        s = Board.complete(s, "A", 31_000)
        assertEquals(listOf("B"), s.now)
        assertEquals("A", s.doneText)
        assertEquals(Done("A", 31_000, 90_000), s.history.first())
        assertEquals(emptyMap(), s.spent)
        assertEquals(TaskColor.RED, s.colors["A"])   // kept while shown as done
        assertEquals(false, s.timer.running)
        assertEquals(TimerMode.FOCUS, s.timer.mode)
        s = Board.clearDone(s)
        assertNull(s.doneText)
        assertEquals(emptyMap(), s.colors)   // gone with the task
    }

    @Test
    fun completingAnotherTaskOnlyMovesItToDone() {
        val s = Board.complete(MonoState(now = listOf("A"), backlog = listOf("B"), history = listOf(Done("B", 5))), "B", 100)
        assertEquals(listOf("A"), s.now)
        assertEquals(emptyList(), s.backlog)
        assertNull(s.doneText)
        assertEquals(listOf(Done("B", 100)), s.history)   // the same task appears only once
    }

    @Test
    fun doneListKeepsAtMost300() {
        val s = MonoState(backlog = listOf("new"), history = (1..300).map { Done("t$it", it.toLong()) })
        val n = Board.complete(s, "new", 1_000)
        assertEquals(300, n.history.size)
        assertEquals("new", n.history.first().t)
    }

    @Test
    fun moveIntoFullNowBumpsTheLastToNext() {
        val s = Board.move(MonoState(now = listOf("A", "B", "C"), backlog = listOf("X", "Y"), doneText = "D"), "Y", Column.NOW, 0)
        assertEquals(listOf("Y", "A", "B"), s.now)
        assertEquals(listOf("C", "X"), s.backlog)
        assertNull(s.doneText)
    }

    @Test
    fun moveWithinASection() {
        val s = Board.move(MonoState(backlog = listOf("A", "B", "C")), "A", Column.NEXT, 2)
        assertEquals(listOf("B", "C", "A"), s.backlog)
        assertEquals(listOf("B", "C", "A"), Board.move(MonoState(backlog = listOf("B", "C", "A")), "Z", Column.NOW).backlog)
    }

    @Test
    fun renameMovesColourTimeNoteAndTimer() {
        var s = MonoState(
            now = listOf("A"), backlog = listOf("B"), colors = mapOf("A" to TaskColor.BLUE), spent = mapOf("A" to 5),
            notes = mapOf("A" to "note"),
            extras = Json.parseToJsonElement("""{"icons":{"A":"house"},"due":{"B":{"d":"2026-12-24"}},"look":{"A":1}}""") as JsonObject,
        )
        s = FocusTimer.start(s, 0)
        s = ok(Board.rename(s, "A", "A2"))
        assertEquals(listOf("A2"), s.now)
        assertEquals(mapOf("A2" to TaskColor.BLUE), s.colors)
        assertEquals(mapOf("A2" to 5L), s.spent)
        assertEquals(mapOf("A2" to "note"), s.notes)
        assertEquals("A2", s.timer.task)
        assertEquals("""{"icons":{"A2":"house"},"due":{"B":{"d":"2026-12-24"}},"look":{"A":1}}""", s.extras.toString())
        assertEquals(s, FocusTimer.settle(s, 1).state)   // the timer keeps running
        assertIs<BoardResult.Duplicate>(Board.rename(MonoState(now = listOf("A", "B")), "A", "B"))
    }

    @Test
    fun removeDropsColourTimeAndNote() {
        val s = Board.remove(
            MonoState(later = listOf("A"), colors = mapOf("A" to TaskColor.RED), spent = mapOf("A" to 1), notes = mapOf("A" to "x")),
            "A",
        )
        assertEquals(MonoState(), s)
    }

    @Test
    fun restoreKeepsTheFocusTime() {
        val s = ok(Board.restore(MonoState(now = listOf("A"), history = listOf(Done("B", 1, 120_000))), "B"))
        assertEquals(listOf("B"), s.backlog)
        assertEquals(120_000L, s.spent["B"])
        assertEquals(emptyList(), s.history)
    }

    @Test
    fun notesAreCappedAndBlankOnesRemoved() {
        var s = Board.setNote(MonoState(now = listOf("A")), "A", "x".repeat(2500))
        assertEquals(2000, s.notes.getValue("A").length)
        s = Board.setNote(s, "A", "  \n ")
        assertEquals(emptyMap(), s.notes)
    }

    @Test
    fun tidyTrimsNowAndDropsOrphans() {
        val s = Board.tidy(
            MonoState(now = listOf("A", "B", "C", "D", "E"), backlog = listOf("X"), colors = mapOf("gone" to TaskColor.RED, "E" to TaskColor.GREEN)),
        )
        assertEquals(listOf("A", "B", "C"), s.now)
        assertEquals(listOf("D", "E", "X"), s.backlog)
        assertEquals(mapOf("E" to TaskColor.GREEN), s.colors)
    }

    @Test
    fun suggestionsAreDoneTasksThatArentOpen() {
        val s = MonoState(backlog = listOf("Bike"), history = listOf(Done("Bake bread", 3), Done("Bike", 2), Done("Cabbage", 1)))
        assertEquals(listOf("Bake bread", "Cabbage"), Board.suggestions(s, ""))
        assertEquals(listOf("Bake bread", "Cabbage"), Board.suggestions(s, "ba"))
    }

    @Test
    fun arrangingTheSimpleListKeepsTheSizeOfEverySection() {
        val s = MonoState(now = listOf("A", "B"), backlog = listOf("C", "D"), later = listOf("E"))
        val all = listOf(Column.NOW, Column.NEXT, Column.SOMEDAY)
        val n = Board.arrange(s, all, listOf("A", "C", "B", "E", "D"))
        assertEquals(listOf(listOf("A", "C"), listOf("B", "E"), listOf("D")), listOf(n.now, n.backlog, n.later))
        assertEquals(s, Board.arrange(s, all, listOf("A", "B")))
        assertEquals(listOf("E"), Board.arrange(s, all.take(2), listOf("D", "C", "B", "A")).later)
    }
}
