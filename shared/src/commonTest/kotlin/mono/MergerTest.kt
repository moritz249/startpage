package mono

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import mono.model.MonoState
import mono.model.TimerMode
import mono.model.TimerState
import mono.sync.Merger
import mono.sync.PayloadCodec
import mono.timer.FocusTimer
import kotlin.test.Test
import kotlin.test.assertEquals

class MergerTest {
    private fun obj(json: String): JsonObject = Json.parseToJsonElement(json).jsonObject

    @Test
    fun customThemesAreUnitedByIdNewerWinsDeletedStayDeleted() {
        val remote = MonoState(extras = obj("""{"themes":[{"id":"a","at":1,"base":"x"},{"id":"b","at":5}],"themesDel":["z"]}"""))
        val local = MonoState(extras = obj("""{"themes":[{"id":"a","at":2,"base":"y"},{"id":"z","at":9},{"id":"c","at":1}],"themesDel":["b"]}"""))
        val merged = Merger.merge(remote, local)
        assertEquals(
            obj("""{"themes":[{"id":"a","at":2,"base":"y"},{"id":"c","at":1}],"themesDel":["z","b"]}"""),
            merged.extras,
        )
    }

    @Test
    fun unknownFieldsSurviveAReadWriteRound() {
        // v is known: written as this client's format first, whatever was read (a newer v is handled by SyncEngine)
        val json = """{"v":2,"now":[],"backlog":[],"later":[],"doneText":null,"history":[],"colors":{},"spent":{},"notes":{},""" +
            """"timer":{"mode":"focus","running":false,"endsAt":0,"left":null,"task":null,"at":0},"focusMin":25,"breakMin":5,""" +
            """"themes":[{"id":"t1"}]}"""
        assertEquals(json.replace("{\"v\":2,", "{\"v\":1,"), PayloadCodec.encode(PayloadCodec.decode(json)))
    }

    @Test
    fun theSameRunningTimerKeepsItsLocalStart() {
        val cur = FocusTimer.start(MonoState(now = listOf("A")), 1_000)
        val incoming = cur.copy(timer = cur.timer.copy(runFrom = 0), backlog = listOf("New"))
        val applied = Merger.applyRemote(cur, incoming, 5_000)
        assertEquals(1_000, applied.timer.runFrom)
        assertEquals(listOf("New"), applied.backlog)
    }

    @Test
    fun aReplacedTimerCreditsTheLocalFocusTimeFirst() {
        val cur = FocusTimer.start(MonoState(now = listOf("A")), 100_000)
        val incoming = MonoState(now = listOf("A"), spent = mapOf("A" to 1_000), timer = TimerState(TimerMode.FOCUS, at = 109_000))
        val applied = Merger.applyRemote(cur, incoming, 160_000)
        assertEquals(60_000L, applied.spent["A"])
        assertEquals(0L, applied.timer.runFrom)
        assertEquals(false, applied.timer.running)
    }

    @Test
    fun appliedStateHasAtMostThreeInNow() {
        val applied = Merger.applyRemote(MonoState(), MonoState(now = listOf("A", "B", "C", "D"), backlog = listOf("X")), 0)
        assertEquals(listOf("A", "B", "C"), applied.now)
        assertEquals(listOf("D", "X"), applied.backlog)
    }
}
