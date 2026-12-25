package mono

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull
import kotlin.math.roundToLong

// Tolerant reading of synced JSON: another client may have written something unexpected, then these return null or nothing.

internal fun JsonElement?.text(): String? = (this as? JsonPrimitive)?.takeIf { it.isString }?.content

internal fun JsonElement?.number(): Long? {
    val p = this as? JsonPrimitive ?: return null
    if (p is JsonNull || p.isString) return null
    return p.longOrNull ?: p.doubleOrNull?.takeIf { it.isFinite() }?.roundToLong()
}

internal fun JsonElement?.items(): List<JsonElement> = (this as? JsonArray).orEmpty()
internal fun JsonElement?.fields(): Map<String, JsonElement> = (this as? JsonObject).orEmpty()

/** The object with [key] set, or without it if [value] is null; everything else stays, also what this client doesn't know. */
internal fun JsonObject.with(key: String, value: JsonElement?): JsonObject = JsonObject(if (value == null) this - key else this + (key to value))
