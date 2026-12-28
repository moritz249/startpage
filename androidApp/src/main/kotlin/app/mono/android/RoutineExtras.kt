package app.mono.android

import android.content.Context
import android.content.res.AssetManager
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import mono.model.TaskColor
import mono.routine.Routine
import mono.routine.RoutineRun
import mono.routine.RoutineSource
import mono.routine.RoutineStep

internal fun JsonObject.str(k: String): String? = (this[k] as? JsonPrimitive)?.contentOrNull

/** The web app's templates, generated into iosApp/Mono/Data/templates.json by tests/app-data.mjs; both phone apps use the file. */
data class RoutineTemplate(
    val name: String, val icon: String, val color: TaskColor?, val trigger: String, val famous: Boolean,
    val steps: List<RoutineStep>, val source: RoutineSource?,
) {
    /** A copy to adjust, with all steps or only the [picked] ones. */
    fun routine(id: String, picked: Set<Int> = emptySet()) = Routine(
        id = id, name = name, trigger = trigger, steps = if (picked.isEmpty()) steps else steps.filterIndexed { i, _ -> i in picked },
        icon = icon, color = color, time = timeIn(trigger), source = source,
    )

    companion object {
        private var known: Pair<String, List<RoutineTemplate>>? = null

        fun all(c: Context): List<RoutineTemplate> {
            val lang = if (Day.locale(c).language == "de") "de" else "en"
            known?.takeIf { it.first == lang }?.let { return it.second }
            return read(c.assets, lang).also { known = lang to it }
        }

        private fun read(assets: AssetManager, lang: String): List<RoutineTemplate> {
            val all = Json.parseToJsonElement(assets.open("templates.json").use { it.reader().readText() }) as JsonObject
            return (all[lang] as? JsonArray).orEmpty().map { e ->
                val o = e as JsonObject
                RoutineTemplate(
                    name = o.str("name").orEmpty(), icon = o.str("icon").orEmpty(), color = o.str("color")?.let(TaskColor::fromKey),
                    trigger = o.str("when").orEmpty(), famous = (o["famous"] as? JsonPrimitive)?.booleanOrNull == true,
                    steps = (o["steps"] as? JsonArray).orEmpty().map(::step),
                    source = o.str("source")?.let { RoutineSource(it, o.str("url")) },
                )
            }
        }

        private fun step(e: JsonElement): RoutineStep = (e as JsonObject).let { s ->
            RoutineStep(s.str("text").orEmpty(), (s["minutes"] as? JsonPrimitive)?.intOrNull ?: 0, s.str("icon"), (s["optional"] as? JsonPrimitive)?.booleanOrNull == true)
        }

        private val TIME = Regex("""\b(\d{1,2})(?::(\d{2}))?\s*(uhr|a\.?m|p\.?m)\b""", RegexOption.IGNORE_CASE)

        /** “18 Uhr” or “6 p.m.” in the text about when it starts. */
        fun timeIn(text: String): String? {
            val m = TIME.find(text) ?: return null
            var hour = m.groupValues[1].toInt()
            val half = m.groupValues[3].first().lowercaseChar()
            if (half == 'p' && hour < 12) hour += 12
            if (half == 'a' && hour == 12) hour = 0
            val minute = m.groupValues[2].toIntOrNull() ?: 0
            return if (hour < 24 && minute < 60) Day.time(hour, minute) else null
        }
    }
}

/** Has optional steps that the short version leaves out. */
val Routine.hasShort: Boolean get() = shortSteps.size < steps.size

/** The name, also for a routine without one. */
fun Routine.title(c: Context): String = name.ifEmpty { c.getString(R.string.routine) }

fun Routine.isPlanned(now: Long): Boolean = Day.weekday(Day.date(now)) in days
fun Routine.doneToday(now: Long): Boolean = last > 0 && Day.of(last) == Day.of(now)

/** “Mon–Fri, 7:00”, empty without days and time. */
fun Routine.schedule(c: Context): String {
    val chosen = days.toSet()
    val text = when (chosen) {
        emptySet<Int>() -> ""
        (0..6).toSet() -> c.getString(R.string.daily)
        (1..5).toSet() -> c.getString(R.string.workdays)
        setOf(0, 6) -> c.getString(R.string.weekend)
        else -> Day.weekdays(c).filter { it.first in chosen }.joinToString(", ") { it.second }
    }
    return listOf(text, time?.let { Day.clock(c, it) }.orEmpty()).filter { it.isNotEmpty() }.joinToString(", ")
}

/** “5 steps · 26 min” */
fun amount(c: Context, steps: List<RoutineStep>): String =
    listOf(c.resources.getQuantityString(R.plurals.steps, steps.size, steps.size), Day.duration(c, steps.sumOf { it.minutes })).filter { it.isNotEmpty() }.joinToString(" · ")

/** The step's time, counting down and then on into overtime (+0:12). */
fun RoutineRun.clock(now: Long): String {
    val left = remaining(now)
    return if (left > 0) Day.countdown((left + 999) / 1000) else "+" + Day.countdown(-left / 1000)
}
