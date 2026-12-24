package mono.sync

import mono.Clock
import mono.model.MonoState

/**
 * What a device remembers about sync: the code, the last known server revision [rev], the payload of that revision
 * [last] (JSON text, null before the first sync) and the time of the last successful sync [at].
 * [newer]: the server's payload was written by a newer app (higher `v`, see [PayloadCodec.FORMAT]). Then this device
 * still reads and merges it but uploads nothing, so it can't overwrite fields it doesn't know (`sync.newer` in the web app).
 *
 * [signedOut]: another device removed this one from the list of connected devices (set by [SyncEngine.sync]; the
 * caller then turns sync off on this device and forgets it).
 */
data class SyncSession(
    val code: String, val rev: Int = 0, val last: String? = null, val at: Long = 0, val newer: Boolean = false,
    val signedOut: Boolean = false,
)

/** Access to the local state during a sync. */
interface LocalState {
    fun read(): MonoState

    /**
     * Atomically replaces the local state with what [transform] returns (it may run more than once). Returning the
     * argument itself means: keep it. A different result is applied as a state from the server ([Merger.applyRemote]).
     */
    fun update(transform: (MonoState) -> MonoState)
}

/**
 * One sync round, as `syncNow()` in the web app: fetch; if the server is ahead, decrypt and merge (or just take it if
 * nothing changed here); then upload if the local state differs from the server's. On a conflict, start over with the
 * state the server sent along, at most [MAX_ATTEMPTS] times.
 *
 * A payload from a newer app (higher `v`) is read and merged, but nothing is uploaded over it ([SyncSession.newer]).
 *
 * Unlike the web app, a server revision *below* the known one (the blob expired or was deleted) is treated like a new
 * one, so the device uploads again instead of getting stuck on conflicts.
 *
 * Layers below, from the bottom: [SyncCode] (the code), [SyncKeys]/[SyncCrypto] (ID, key, AES), [SyncApi] (HTTP),
 * [PayloadCodec] (JSON ↔ [MonoState]), [Merger] (combining two states).
 */
class SyncEngine(private val api: SyncApi, private val clock: Clock) {
    /**
     * Runs one round and returns the updated session. Network and server errors are thrown.
     * With [self], this device's entry in the device list is refreshed before every upload ([Devices.touch]); a server
     * payload that marks it as removed ends the round without merging ([SyncSession.signedOut]), unless [leaving]
     * (this device is signing itself out).
     */
    suspend fun sync(session: SyncSession, local: LocalState, self: DeviceSelf? = null, leaving: Boolean = false): SyncSession {
        val keys = SyncKeys.derive(session.code)
        var s = session
        var remote = api.get(keys.id)
        repeat(MAX_ATTEMPTS) {
            if (remote.rev != s.rev) {
                val data = remote.data
                if (data == null) {
                    s = s.copy(rev = remote.rev, last = null, newer = false)
                } else {
                    val text = SyncCrypto.decrypt(keys.key, data)
                    val theirs = PayloadCodec.decode(text)
                    if (self != null && !leaving && Devices.isOut(theirs, self.id)) return s.copy(rev = remote.rev, signedOut = true)
                    val last = s.last
                    local.update { mine ->
                        val next = if (PayloadCodec.samePayload(mine, last)) theirs else Merger.merge(theirs, mine, last?.let(PayloadCodec::decode))
                        if (PayloadCodec.toJson(next) == PayloadCodec.toJson(mine)) mine else next
                    }
                    s = s.copy(rev = remote.rev, last = PayloadCodec.encode(theirs), newer = PayloadCodec.formatOf(text) > PayloadCodec.FORMAT)
                }
            }
            // own entry in the device list: added when missing or renamed, otherwise refreshed at most every 6 hours
            if (self != null && !s.newer) local.update { Devices.touch(it, self, clock.now(), force = false) }
            if (s.newer || PayloadCodec.samePayload(local.read(), s.last)) return s.copy(at = clock.now())
            if (self != null) local.update { Devices.touch(it, self, clock.now(), force = true) }   // uploading anyway: refresh "last active"
            val text = PayloadCodec.encode(local.read())
            when (val res = api.put(keys.id, s.rev, SyncCrypto.encrypt(keys.key, text))) {
                is PutResult.Stored -> return s.copy(rev = res.rev, last = text, at = clock.now())
                is PutResult.Conflict -> remote = res.remote
            }
        }
        return s.copy(at = clock.now())
    }

    /** Deletes the blob of a code on the server (when switching to a new code). */
    suspend fun delete(code: String) = api.delete(SyncKeys.derive(code).id)

    companion object {
        const val MAX_ATTEMPTS = 3
    }
}
