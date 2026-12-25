package mono

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import mono.board.Board
import mono.board.BoardResult
import mono.board.Due
import mono.board.TaskDetails
import mono.look.CustomTheme
import mono.look.CustomThemes
import mono.look.IconChoice
import mono.look.SharedLook
import mono.look.SharedLooks
import mono.model.Column
import mono.model.MonoState
import mono.model.TaskColor
import mono.routine.Routine
import mono.routine.RoutineRun
import mono.routine.RoutineSource
import mono.routine.RoutineStep
import mono.routine.Routines
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** Routines, icons, due dates and custom themes: what is kept as JSON in [MonoState.extras]. */
class RoutineTest {
    private val now = 1_765_000_000_000L
    private val minute = 60_000L
    private val morning = Routine(
        "a1", "Morning", "After getting up",
        listOf(RoutineStep("Drink water", 1, "glass-water"), RoutineStep("Plan the day"), RoutineStep("Read", 20, isOptional = true)),
        icon = "sun", color = TaskColor.YELLOW, days = listOf(1, 5), time = "07:30", source = RoutineSource("Book", "https://example.org"),
    )

    private fun state(json: String) = MonoState(extras = Json.parseToJsonElement(json) as JsonObject)

    @Test
    fun routineIsWrittenAsTheWebAppDoes() {
        val s = Routines.save(MonoState(), morning, now)
        assertEquals(
            """{"routines":[{"id":"a1","name":"Morning","icon":"sun","color":"yellow","when":"After getting up","days":[1,5],"time":"07:30",""" +
                """"steps":[{"t":"Drink water","min":1,"icon":"glass-water"},{"t":"Plan the day","min":0},{"t":"Read","min":20,"opt":1}],""" +
                """"src":{"t":"Book","u":"https://example.org"},"at":$now}],"routinesDel":[]}""",
            s.extras.toString(),
        )
        assertEquals(listOf(morning), Routines.list(s))
        assertSame(s, Routines.save(s, morning, now + 5))   // unchanged: no new `at`, nothing to sync
    }

    @Test
    fun readingIsTolerantAndUnknownFieldsStay() {
        val s = state("""{"routines":[{"id":"b","name":"X","steps":["Plain",{"t":"Two","min":"3"},{"t":" "},7,{"t":"Long","min":9999}],"days":[9,0,0],"time":"25:00","new":{"a":1},"at":5},{"name":"no id"},3]}""")
        val r = Routines.list(s).single()
        assertEquals(listOf(RoutineStep("Plain"), RoutineStep("Two"), RoutineStep("Long", 720)), r.steps)
        assertEquals(listOf(0), r.days)
        assertNull(r.time)
        val n = Routines.save(s, r.copy(name = "Y"), 1)   // clock behind: still newer than before
        assertTrue("\"new\":{\"a\":1}" in n.extras.toString())
        assertTrue("\"at\":6" in n.extras.toString())
    }

    @Test
    fun deletedRoutineStaysDeletedAndComesBackUnderANewId() {
        val s = Routines.save(MonoState(), morning.copy(last = 0), now)
        val gone = Routines.delete(s, "a1")
        assertTrue(Routines.list(gone).isEmpty())
        assertTrue("\"routinesDel\":[\"a1\"]" in gone.extras.toString())
        val back = Routines.list(Routines.restore(gone, morning.copy(last = 42), now)).single()
        assertEquals(morning.copy(id = back.id, last = 42), back)
        assertTrue(back.id != "a1")
    }

    @Test
    fun runCountsDownPausesAndGoesIntoOvertime() {
        var r = assertNotNull(RoutineRun.start(morning, short = false, now))
        assertEquals(minute, r.remaining(now))
        r = r.pause(now + 20_000)
        assertTrue(r.isPaused)
        assertEquals(40_000, r.remaining(now + 500_000))
        r = r.resume(now + 50_000)
        assertEquals(-10_000, r.remaining(now + 100_000))
        assertEquals(minute, r.addMinute(now + 100_000).remaining(now + 100_000))
        r = r.advance(true, now + 100_000)
        assertEquals(70_000, r.marks.single().ms)   // 100 s minus 30 s pause
        assertEquals("Plan the day", r.step.text)
        assertEquals(0, r.remaining(now + 200_000))
        assertFalse(r.isPaused)
        assertEquals(r, r.pause(now + 200_000))
        assertEquals(r, RoutineRun.decode(r.encode()))
        assertNull(RoutineRun.decode("{}"))
        assertNull(RoutineRun.decode("nonsense"))
        assertEquals(0, r.back(now + 200_000).index)
        assertEquals(0, assertNotNull(RoutineRun.start(morning, false, now)).removeMinute(now + 10_000).remaining(now + 10_000))
    }

    @Test
    fun finishedRunIsLoggedAndCanBeTakenBack() {
        val s = Routines.save(MonoState(), morning, now)
        var r = assertNotNull(RoutineRun.start(morning, short = true, now))
        assertEquals(2, r.steps.size)
        r = r.advance(true, now + 61_400).advance(false, now + 90_000)
        assertTrue(r.isFinished)
        assertEquals(1, r.doneCount)
        val logged = Routines.log(s, r, now + 90_000)
        assertEquals(now + 90_000, Routines.list(logged).single().last)
        assertTrue(""""log":[{"at":${now + 90_000},"ms":90000,"s":[["Drink water",61000]],"short":1}]""" in logged.extras.toString())
        val undone = Routines.unlog(logged, r, now + 95_000)
        assertEquals(0, Routines.list(undone).single().last)
        assertFalse("log" in undone.extras.toString())
        assertEquals("Plan the day", r.back(now + 95_000).step.text)

        val again = r.catchUp(now + 100_000)
        assertEquals("Plan the day", again.step.text)
        assertFalse(again.isFinished)
        assertEquals(0, again.advance(false, now + 101_000).skippedCount)   // offered only once
    }

    @Test
    fun iconsAndDueDatesBelongToTheTask() {
        var s = (Board.add(MonoState(), "A") as BoardResult.Ok).state
        s = TaskDetails.setDue(TaskDetails.setIcon(s, "A", "car"), "A", Due("2026-12-24", "09:00"))
        assertEquals("""{"icons":{"A":"car"},"due":{"A":{"d":"2026-12-24","r":"09:00"}}}""", s.extras.toString())
        assertEquals(s, TaskDetails.setIcon(s, "unknown", "car"))
        s = (Board.rename(s, "A", "B") as BoardResult.Ok).state
        assertEquals("car", TaskDetails.icon(s, "B"))
        assertEquals(Due("2026-12-24", "09:00"), TaskDetails.due(s, "B"))
        val gone = Board.remove(s, "B")
        assertEquals("""{"icons":{}}""", gone.extras.toString())   // as the web app: `due` only while a task has one
        assertNull(TaskDetails.due(state("""{"due":{"A":{"d":"soon"}}}"""), "A"))
        assertNull(TaskDetails.due(s, "A"))
        assertEquals(Column.NOW, s.columnOf("B"))
    }

    @Test
    fun customThemeKeepsWhatThisAppDoesNotKnow() {
        val s = state("""{"themes":[{"id":"c1","name":"Mine","base":"nord","variant":null,"look":{"mode":"dark","wallpaper":"berge","font":"Syne","icons":{"emoji":true},"glow":1},"accents":{"nord":"#FF0000","x":"red"},"at":5}],"themesDel":["c0"]}""")
        val t = CustomThemes.list(s).single()
        assertEquals(CustomTheme("c1", "Mine", "nord", null, "dark", "Syne", mapOf("nord" to "#ff0000"), wallpaper = "berge", icons = IconChoice(isOff = false, emoji = true, shapes = false)), t)
        val n = CustomThemes.save(s, t.copy(name = "Yours", backgrounds = mapOf("nord" to "#101010")), 9)
        assertEquals(
            """{"themes":[{"id":"c1","name":"Yours","base":"nord","variant":null,"look":{"mode":"dark","wallpaper":"berge","font":"Syne","icons":{"emoji":true,"off":false,"shapes":false},"glow":1},"accents":{"nord":"#ff0000"},"at":9,"bgs":{"nord":"#101010"}}],"themesDel":["c0"]}""",
            n.extras.toString(),
        )
        assertSame(s, CustomThemes.save(s, t, 9))
        assertTrue("\"themesDel\":[\"c0\",\"c1\"]" in CustomThemes.delete(n, "c1").extras.toString())
    }

    @Test
    fun aChosenLookIsAlwaysNewerThanTheKnownOne() {
        val look = SharedLook(0, "nord", mode = "dark", wallpaper = "berge", accents = mapOf("nord" to "#FF0000", "x" to "red"))
        val s = SharedLooks.choose(MonoState(), look, 50)
        assertEquals(
            """{"look":{"at":50,"theme":"nord","mode":"dark","wallpaper":"berge","font":"Theme","accents":{"nord":"#ff0000"}}}""", s.extras.toString(),
        )
        assertEquals(look.copy(at = 50, accents = mapOf("nord" to "#ff0000")), SharedLooks.read(s))
        assertEquals(51, SharedLooks.read(SharedLooks.choose(s, look.copy(theme = "papier"), 9))?.at)
        assertSame(s, SharedLooks.choose(s, SharedLooks.read(s)!!, 99))
        assertEquals(1, SharedLooks.read(SharedLooks.yield(s))?.at)
        assertNull(SharedLooks.read(state("""{"look":{"at":5}}""")))
    }

    @Test
    fun aSharedCustomThemeOnlyNamesItself() {
        val s = CustomThemes.save(MonoState(), CustomTheme("c1", "Mine", "nord"), 3)
        assertEquals("""{"at":4,"theme":"c1"}""", SharedLooks.choose(s, SharedLook(0, "c1", mode = "dark"), 4).extras["look"].toString())
    }
}
