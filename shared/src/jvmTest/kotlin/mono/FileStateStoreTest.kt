package mono

import mono.model.Done
import mono.model.MonoState
import mono.model.TaskColor
import mono.store.FileStateStore
import mono.store.Persisted
import mono.sync.SyncSession
import mono.timer.FocusTimer
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FileStateStoreTest {
    private val dir = Files.createTempDirectory("mono").toFile()
    private val file = File(dir, "group/mono.json")

    @Test
    fun savesAndLoadsStateWithLocalTimerAndSession() {
        val store = FileStateStore(file.path)
        assertNull(store.load())
        val state = FocusTimer.start(
            MonoState(
                now = listOf("Write proposal"), later = listOf("Fix bike 🚲"), history = listOf(Done("Mail", 5, 60_000)),
                colors = mapOf("Write proposal" to TaskColor.PURPLE), notes = mapOf("Write proposal" to "- Ms Müller"),
            ),
            1_765_000_000_000L,
        )
        val data = Persisted(state, SyncSession("0123456789abcdefghjkmnpqrs", rev = 4, last = "{\"now\":[]}", at = 9))
        store.save(data)
        assertEquals(data, FileStateStore(file.path).load())
        assertEquals(1_765_000_000_000L, FileStateStore(file.path).load()?.state?.timer?.runFrom)
        assertFalse(File(file.path + ".tmp").exists())
    }

    @Test
    fun aBrokenFileIsKeptAside() {
        file.parentFile.mkdirs()
        file.writeText("{ not json")
        assertNull(FileStateStore(file.path).load())
        assertTrue(File(file.path + ".broken").exists())
        assertFalse(file.exists())
    }
}
