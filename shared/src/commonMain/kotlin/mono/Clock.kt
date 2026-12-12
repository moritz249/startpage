package mono

import kotlin.time.ExperimentalTime

/** Current time in ms since 1970 (UTC), like `Date.now()`. Replaceable in tests. */
fun interface Clock {
    fun now(): Long

    companion object {
        @OptIn(ExperimentalTime::class)
        val System: Clock = Clock { kotlin.time.Clock.System.now().toEpochMilliseconds() }
    }
}
