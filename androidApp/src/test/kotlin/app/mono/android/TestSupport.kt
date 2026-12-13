package app.mono.android

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import mono.Clock
import mono.MonoController
import mono.store.MemoryStateStore
import mono.sync.PutResult
import mono.sync.RemoteBlob
import mono.sync.SyncApi

class FakeLock : LockPort {
    override val lockedUntil = MutableStateFlow(0L)
    val blocked = mutableListOf<Pair<Long, String>>()
    var owner = false
    override fun lockDevice(end: Long): Boolean { lockedUntil.value = end; return true }
    override fun blockSites(end: Long, sites: String) { blocked += end to sites }
    override fun isOwner() = owner
    override fun releaseOwner() = owner.also { owner = false }
}

class FakeApi : SyncApi {
    val blobs = mutableMapOf<String, RemoteBlob>()
    override suspend fun get(id: String) = blobs[id] ?: RemoteBlob(0, null)
    override suspend fun put(id: String, base: Int, data: String): PutResult {
        val cur = blobs[id] ?: RemoteBlob(0, null)
        if (cur.rev != base) return PutResult.Conflict(cur)
        blobs[id] = RemoteBlob(base + 1, data)
        return PutResult.Stored(base + 1)
    }
    override suspend fun delete(id: String) { blobs.remove(id) }
}

class TestClock(var t: Long = 1_765_350_000_000L) : Clock { override fun now() = t }

fun testModel(scope: CoroutineScope, settings: DeviceSettings, clock: Clock = TestClock(), lock: FakeLock = FakeLock()) =
    MonoModel(MonoController(MemoryStateStore(), scope, clock, FakeApi()), settings, lock, clock)
