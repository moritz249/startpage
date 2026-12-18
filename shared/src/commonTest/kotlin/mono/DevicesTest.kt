package mono

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.async
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import mono.model.MonoState
import mono.store.MemoryStateStore
import mono.sync.DeviceSelf
import mono.sync.Devices
import mono.sync.LocalState
import mono.sync.Merger
import mono.sync.SyncEngine
import mono.sync.SyncSession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DevicesTest {
    private val code = "0123456789abcdefghjkmnpqrs"
    private val phone = DeviceSelf("aaaaaaaaaaaaaaaa", "Galaxy S10e", "phone", "android")
    private val day = 86_400_000L

    private class Device(var state: MonoState) : LocalState {
        override fun read() = state
        override fun update(transform: (MonoState) -> MonoState) {
            val next = transform(state)
            if (next !== state) state = Merger.applyRemote(state, next, 0)
        }
    }

    @Test
    fun touchWritesTheOwnEntryOnlyWhenNeeded() {
        val a = Devices.touch(MonoState(), phone, 1000, force = false)
        val e = Devices.of(a)[phone.id] as JsonObject
        assertEquals(JsonPrimitive("Galaxy S10e"), e["name"])
        assertEquals(JsonPrimitive("android"), e["app"])
        assertEquals(JsonPrimitive(1000L), e["seen"])
        assertSame(a, Devices.touch(a, phone, 2000, force = false))   // fresh: nothing to write
        assertNotEquals(a, Devices.touch(a, phone, 2000, force = true))
        assertNotEquals(a, Devices.touch(a, phone, 1000 + Devices.FRESH_MS + 1, force = false))
        assertNotEquals(a, Devices.touch(a, phone.copy(name = "Phone"), 2000, force = false))
    }

    @Test
    fun staleAndLongRemovedEntriesAreDropped() {
        val now = 400 * day
        val s = MonoState(extras = JsonObject(mapOf(Devices.KEY to JsonObject(mapOf(
            "old" to JsonObject(mapOf("name" to JsonPrimitive("Old"), "seen" to JsonPrimitive(now - 181 * day))),
            "gone" to JsonObject(mapOf("name" to JsonPrimitive("Gone"), "seen" to JsonPrimitive(now - day), "out" to JsonPrimitive(now - 31 * day))),
            "web" to JsonObject(mapOf("name" to JsonPrimitive("Windows · Chrome"), "seen" to JsonPrimitive(now - day))),
        )))))
        val t = Devices.touch(s, phone, now, force = false)
        assertEquals(setOf("web", phone.id), Devices.of(t).keys)
        assertEquals(listOf(phone.id, "web"), Devices.list(t, phone, now).map { it.id })
    }

    @Test
    fun removingSetsOutAndUndoTakesItAway() {
        val s = Devices.touch(Devices.touch(MonoState(), phone, 1, false), phone.copy(id = "bbbbbbbbbbbbbbbb", name = "Laptop"), 2, false)
        val out = Devices.markOut(s, "bbbbbbbbbbbbbbbb", 5)
        assertTrue(Devices.isOut(out, "bbbbbbbbbbbbbbbb"))
        assertEquals(listOf(phone.id), Devices.list(out, phone, 10).map { it.id })   // removed ones aren't listed
        assertFalse(Devices.isOut(Devices.markOut(out, "bbbbbbbbbbbbbbbb", null), "bbbbbbbbbbbbbbbb"))
    }

    @Test
    fun aDeviceRemovedElsewhereSignsItselfOut() = runTest {
        val server = FakeSyncServer()
        val engine = SyncEngine(server, Clock { 100 })
        val a = Device(MonoState(now = listOf("A")))
        var sa = engine.sync(SyncSession(code), a, phone)
        assertTrue(phone.id in Devices.of(a.state))
        val laptop = phone.copy(id = "bbbbbbbbbbbbbbbb", name = "Laptop", kind = "desktop", app = "web")
        val b = Device(MonoState())
        var sb = engine.sync(SyncSession(code), b, laptop)
        assertEquals(setOf(phone.id, laptop.id), Devices.of(b.state).keys)
        b.state = Devices.markOut(b.state, phone.id, 200)   // the laptop removes the phone
        sb = engine.sync(sb, b, laptop)
        sa = engine.sync(sa, a, phone)
        assertTrue(sa.signedOut)
        assertEquals(listOf("A"), a.state.now)   // tasks stay
    }

    @Test
    fun theControllerAddsItselfAndForgetsTheListWhenSignedOut() = runTest {
        var renewed = 0
        val me = object : ThisDevice {
            override var self = phone
            override fun renew() { renewed++; self = self.copy(id = DeviceSelf.newId()) }
        }
        val server = FakeSyncServer()
        val c = MonoController(MemoryStateStore(), backgroundScope, Clock { 1_000 }, server, device = me)
        c.dispatch(Action.Add("A"))
        c.startSync(code)
        runCurrent()
        assertEquals(listOf(phone.id), c.devices().map { it.id })

        // another device removes this one
        val other = Device(MonoState())
        val so = SyncEngine(server, Clock { 2_000 }).sync(SyncSession(code), other, phone.copy(id = "cccccccccccccccc", name = "Web"))
        other.state = Devices.markOut(other.state, phone.id, 2_000)
        SyncEngine(server, Clock { 2_000 }).sync(so, other, phone.copy(id = "cccccccccccccccc", name = "Web"))

        val ev = backgroundScope.async { c.events.first() }
        runCurrent()
        assertFalse(c.syncNow())
        assertEquals(MonoEvent.SignedOut, ev.await())
        assertNull(c.syncCode)
        assertEquals(1, renewed)
        assertEquals(listOf("A"), c.state.value.now)
        assertFalse(Devices.KEY in c.state.value.extras)
    }
}
