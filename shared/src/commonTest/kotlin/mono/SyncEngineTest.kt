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
    fun aServerThatLostTheDataGetsItAgain() = runTest {
        val server = FakeSyncServer()
        val engine = SyncEngine(server, Clock { 0 })
        val a = Device(MonoState(now = listOf("A")), SyncSession(code))
        a.session = engine.sync(a.session, a)
        a.add("B")
        a.session = engine.sync(a.session, a)
        assertEquals(2, a.session.rev)
        server.blobs.clear()   // expired
        a.session = engine.sync(a.session, a)
        assertEquals(1, a.session.rev)
        assertEquals(a.state, serverState(server))
    }

    @Test
    fun aRacingDeviceDuringPutIsHandled() = runTest {
        val server = FakeSyncServer()
        val engine = SyncEngine(server, Clock { 0 })
        val a = Device(MonoState(backlog = listOf("A")), SyncSession(code))
        a.session = engine.sync(a.session, a)
        a.add("Mine", Column.BACKLOG)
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
