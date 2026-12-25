package mono.store

import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readString
import kotlinx.io.writeString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import mono.model.MonoState
import mono.sync.PayloadCodec
import mono.sync.SyncSession

/** What a device keeps: the state (including the local `timer.runFrom`) and the sync session, if sync is on. */
data class Persisted(val state: MonoState, val sync: SyncSession? = null)

interface StateStore {
    /** The saved data, or null if there is none yet. */
    fun load(): Persisted?
    fun save(data: Persisted)
}

class MemoryStateStore(var data: Persisted? = null) : StateStore {
    override fun load(): Persisted? = data
    override fun save(data: Persisted) {
        this.data = data
    }
}

/**
 * Everything in one JSON file: `{ "v": 1, "state": <payload with timer.runFrom>, "sync": { code, rev, last, at, newer?, goneSince? } }`.
 * Written to a temporary file first and then moved, so a crash never leaves half a file. A file that can't be read is
 * kept next to it as `<name>.broken` instead of being overwritten.
 * (On iOS the app and its extensions share the file through the App Group; coordinating their writes is the app's job.)
 */
class FileStateStore(path: String) : StateStore {
    private val file = Path(path)
    private val tmp = Path("$path.tmp")

    override fun load(): Persisted? {
        if (!SystemFileSystem.exists(file)) return null
        val text = SystemFileSystem.source(file).buffered().use { it.readString() }
        return runCatching { decode(text) }.getOrElse {
            SystemFileSystem.atomicMove(file, Path("$file.broken"))
            null
        }
    }

    override fun save(data: Persisted) {
        file.parent?.let { SystemFileSystem.createDirectories(it) }
        SystemFileSystem.sink(tmp).buffered().use { it.writeString(encode(data)) }
        SystemFileSystem.atomicMove(tmp, file)
    }

    companion object {
        const val VERSION = 1

        fun encode(data: Persisted): String = buildJsonObject {
            put("v", VERSION)
            put("state", PayloadCodec.toJson(data.state, local = true))
            data.sync?.let { s ->
                put("sync", buildJsonObject {
                    put("code", s.code)
                    put("rev", s.rev)
                    put("last", s.last)
                    put("at", s.at)
                    if (s.newer) put("newer", true)
                    if (s.goneSince != 0L) put("goneSince", s.goneSince)
                })
            }
        }.toString()

        fun decode(text: String): Persisted {
            val o = Json.parseToJsonElement(text) as JsonObject
            val state = PayloadCodec.fromJson(o["state"] as JsonObject)
            val sync = (o["sync"] as? JsonObject)?.let { s ->
                SyncSession(
                    code = (s["code"] as JsonPrimitive).content,
                    rev = (s["rev"] as? JsonPrimitive)?.intOrNull ?: 0,
                    last = (s["last"] as? JsonPrimitive)?.contentOrNull,
                    at = (s["at"] as? JsonPrimitive)?.longOrNull ?: 0L,
                    newer = (s["newer"] as? JsonPrimitive)?.booleanOrNull ?: false,
                    goneSince = (s["goneSince"] as? JsonPrimitive)?.longOrNull ?: 0L,
                )
            }
            return Persisted(state, sync)
        }
    }
}
