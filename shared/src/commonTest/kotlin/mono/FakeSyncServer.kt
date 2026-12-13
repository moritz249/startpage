package mono

import mono.sync.PutResult
import mono.sync.RemoteBlob
import mono.sync.SyncApi

/** In-memory stand-in for sync-worker/worker.js, with the same rules for revisions and conflicts. */
class FakeSyncServer : SyncApi {
    val blobs = mutableMapOf<String, RemoteBlob>()
    var requests = 0
    var offline = false

    /** Runs right before a PUT is handled: lets a test simulate another device being faster. */
    var beforePut: (() -> Unit)? = null

    private fun check() {
        requests++
        if (offline) throw IllegalStateException("offline")
    }

    override suspend fun get(id: String): RemoteBlob {
        check()
        return blobs[id] ?: RemoteBlob(0, null)
    }

    override suspend fun put(id: String, base: Int, data: String): PutResult {
        check()
        beforePut?.let { beforePut = null; it() }
        val cur = blobs[id] ?: RemoteBlob(0, null)
        if (base != cur.rev) return PutResult.Conflict(cur)
        blobs[id] = RemoteBlob(cur.rev + 1, data)
        return PutResult.Stored(cur.rev + 1)
    }

    override suspend fun delete(id: String) {
        check()
        blobs.remove(id)
    }
}
