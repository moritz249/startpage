package mono

import kotlinx.coroutines.test.runTest
import mono.board.Board
import mono.board.BoardResult
import mono.model.Column
import mono.model.MonoState
import mono.sync.LocalState
import mono.sync.Merger
import mono.sync.PayloadCodec
import mono.sync.RemoteBlob
import mono.sync.SyncCrypto
import mono.sync.SyncEngine
import mono.sync.SyncKeys
import mono.sync.SyncSession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SyncEngineTest {
    private val code = "0123456789abcdefghjkmnpqrs"
    private val keys = SyncKeys.derive(code)

    private class Device(var state: MonoState, var session: SyncSession) : LocalState {
        override fun read() = state
        override fun update(transform: (MonoState) -> MonoState) {
            val next = transform(state)
            if (next !== state) state = Merger.applyRemote(state, next, 0)
        }

        fun add(text: String, col: Column? = null) {
            state = (Board.add(state, text, col) as BoardResult.Ok).state
        }
    }

    private fun serverState(server: FakeSyncServer): MonoState =
        PayloadCodec.decode(SyncCrypto.decrypt(keys.key, server.blobs.getValue(keys.id).data!!))

    @Test
    fun firstDeviceUploadsSecondJoinsAndKeepsItsOwnTasks() = runTest {
        val server = FakeSyncServer()
        val engine = SyncEngine(server, Clock { 42 })
        val a = Device(MonoState(now = listOf("A"), backlog = listOf("Shared")), SyncSession(code))
        a.session = engine.sync(a.session, a)
        assertEquals(1, a.session.rev)
        assertEquals(42, a.session.at)

        val b = Device(MonoState(backlog = listOf("B", "Shared")), SyncSession(code))
        b.session = engine.sync(b.session, b)
        assertEquals(listOf("A"), b.state.now)
        assertEquals(listOf("Shared", "B"), b.state.backlog)
        assertEquals(2, b.session.rev)
        assertEquals(b.state, serverState(server))

        a.session = engine.sync(a.session, a)
        assertEquals(b.state, a.state)
        assertEquals(2, a.session.rev)
    }

    @Test
    fun nothingIsSentWhenNothingChanged() = runTest {
        val server = FakeSyncServer()
        val engine = SyncEngine(server, Clock { 0 })
        val a = Device(MonoState(now = listOf("A")), SyncSession(code))
        a.session = engine.sync(a.session, a)
        server.requests = 0
        a.session = engine.sync(a.session, a)
        assertEquals(1, server.requests)   // only the GET
    }

    @Test
    fun withoutLocalChangesTheServerStateIsTakenAsItIs() = runTest {
        val server = FakeSyncServer()
        val engine = SyncEngine(server, Clock { 0 })
        val a = Device(MonoState(backlog = listOf("A", "B")), SyncSession(code))
        val b = Device(MonoState(), SyncSession(code))
        a.session = engine.sync(a.session, a)
        b.session = engine.sync(b.session, b)
        a.state = Board.remove(a.state, "B")   // deleted on A
        a.session = engine.sync(a.session, a)
        b.session = engine.sync(b.session, b)
        assertEquals(listOf("A"), b.state.backlog)
    }

    @Test
    fun changesOnBothDevicesAreMerged() = runTest {
        val server = FakeSyncServer()
        val engine = SyncEngine(server, Clock { 0 })
        val a = Device(MonoState(), SyncSession(code))
        val b = Device(MonoState(), SyncSession(code))
        a.session = engine.sync(a.session, a)
        b.session = engine.sync(b.session, b)
        a.add("From A")
        b.add("From B")
        b.session = engine.sync(b.session, b)
        a.session = engine.sync(a.session, a)
        assertEquals(listOf("From B", "From A").toSet(), (a.state.now + a.state.backlog).toSet())
        b.session = engine.sync(b.session, b)
        assertEquals(a.state, b.state)
    }

    @Test
    fun deletedTasksDoNotComeBackWhenBothDevicesChangedSomething() = runTest {
        val server = FakeSyncServer()
        val engine = SyncEngine(server, Clock { 0 })
        val a = Device(MonoState(backlog = listOf("A", "B", "C")), SyncSession(code))
        val b = Device(MonoState(), SyncSession(code))
        a.session = engine.sync(a.session, a)
        b.session = engine.sync(b.session, b)
        a.state = Board.remove(a.state, "A")
        b.state = Board.remove(b.state, "B")
        a.session = engine.sync(a.session, a)
        b.session = engine.sync(b.session, b)
        a.session = engine.sync(a.session, a)
        assertEquals(listOf("C"), b.state.backlog)
        assertEquals(listOf("C"), a.state.backlog)
    }

    @Test
    fun dataDeletedOnTheServerIsNotUploadedAgain() = runTest {
        var now = 1_000L
        val server = FakeSyncServer()
        val engine = SyncEngine(server, Clock { now })
        val a = Device(MonoState(now = listOf("A")), SyncSession(code))
        a.session = engine.sync(a.session, a)
        a.add("B")
        a.session = engine.sync(a.session, a)
        assertEquals(2, a.session.rev)
        val before = server.blobs.toMap()
        server.blobs.clear()   // deleted on another device, or expired
        a.add("C")
        a.session = engine.sync(a.session, a)
        assertTrue(server.blobs.isEmpty())
        assertEquals(1_000L, a.session.goneSince)
        assertFalse(a.session.deleted)

        now += SyncEngine.GONE_MS   // the server was only lagging behind: go on as before
        server.blobs.putAll(before)
        a.session = engine.sync(a.session, a)
        assertEquals(0L, a.session.goneSince)
        assertEquals(3, a.session.rev)
        assertEquals(a.state, serverState(server))

        server.blobs.clear()   // really gone: after three minutes the session is over
        a.session = engine.sync(a.session, a)
        now += SyncEngine.GONE_MS + 1
        a.session = engine.sync(a.session, a)
        assertTrue(a.session.deleted)
        assertTrue(server.blobs.isEmpty())
    }

    @Test
    fun theUploadCarriesTheFormatVersion() = runTest {
        val server = FakeSyncServer()
        val a = Device(MonoState(now = listOf("A")), SyncSession(code))
        a.session = SyncEngine(server, Clock { 0 }).sync(a.session, a)
        val text = SyncCrypto.decrypt(keys.key, server.blobs.getValue(keys.id).data!!)
        assertTrue(text.startsWith("{\"v\":1,"), text)
    }

    @Test
    fun aPayloadFromANewerAppIsReadButNotOverwritten() = runTest {
        val server = FakeSyncServer()
        val engine = SyncEngine(server, Clock { 0 })
        val newer = PayloadCodec.encode(MonoState(backlog = listOf("From the future"))).replace("{\"v\":1,", "{\"v\":2,")
        server.blobs[keys.id] = RemoteBlob(1, SyncCrypto.encrypt(keys.key, newer))
        val a = Device(MonoState(backlog = listOf("Mine")), SyncSession(code))
        server.requests = 0
        a.session = engine.sync(a.session, a)
        assertTrue(a.session.newer)
        assertEquals(listOf("From the future", "Mine"), a.state.backlog)   // read and merged locally
        assertEquals(1, server.requests)   // only the GET, no PUT
        a.add("More")
        a.session = engine.sync(a.session, a)
        assertTrue(a.session.newer)   // still only reading
        assertEquals(newer, SyncCrypto.decrypt(keys.key, server.blobs.getValue(keys.id).data!!))

        // once the other device writes v 1 again (both updated), uploading resumes
        server.blobs[keys.id] = RemoteBlob(2, SyncCrypto.encrypt(keys.key, PayloadCodec.encode(MonoState(backlog = listOf("From the future")))))
        a.session = engine.sync(a.session, a)
        assertFalse(a.session.newer)
        assertEquals(3, a.session.rev)
        assertEquals(a.state, serverState(server))
    }

    @Test
    fun aRacingDeviceDuringPutIsHandled() = runTest {
        val server = FakeSyncServer()
        val engine = SyncEngine(server, Clock { 0 })
        val a = Device(MonoState(backlog = listOf("A")), SyncSession(code))
        a.session = engine.sync(a.session, a)
        a.add("Mine", Column.NEXT)
        server.beforePut = {   // someone else writes rev 2 just before A's PUT
            val other = MonoState(backlog = listOf("A", "Theirs"))
            server.blobs[keys.id] = RemoteBlob(2, SyncCrypto.encrypt(keys.key, PayloadCodec.encode(other)))
        }
        a.session = engine.sync(a.session, a)
        assertEquals(3, a.session.rev)
        assertEquals(listOf("A", "Theirs", "Mine"), a.state.backlog)
        assertEquals(a.state, serverState(server))
    }
}
