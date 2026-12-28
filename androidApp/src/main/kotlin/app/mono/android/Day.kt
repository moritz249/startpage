package app.mono.android

import android.content.Context
import android.text.format.DateFormat
import java.time.DateTimeException
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

/** Calendar days as Mono keeps them: `2026-12-24`, and times of day as `09:00`. Local time, without a time zone. */
object Day {
    private val zone: ZoneId get() = ZoneId.systemDefault()

    fun date(ms: Long): LocalDate = Instant.ofEpochMilli(ms).atZone(zone).toLocalDate()
    fun of(ms: Long): String = date(ms).toString()
    /** Minutes since midnight. */
    fun minute(ms: Long): Int = Instant.ofEpochMilli(ms).atZone(zone).toLocalTime().let { it.hour * 60 + it.minute }
    fun parse(day: String): LocalDate? = try { LocalDate.parse(day) } catch (_: DateTimeException) { null }
    fun plus(ms: Long, days: Int): String = date(ms).plusDays(days.toLong()).toString()

    fun time(hour: Int, minute: Int): String = "%02d:%02d".format(Locale.ROOT, hour, minute)
    fun parseTime(time: String): LocalTime? = try { LocalTime.parse(time) } catch (_: DateTimeException) { null }

    /** The moment a day and a time stand for. */
    fun at(day: LocalDate, time: String): Long? = parseTime(time)?.let { day.atTime(it).atZone(zone).toInstant().toEpochMilli() }

    /** 0 = Sunday … 6 = Saturday, as in the synced data. */
    fun weekday(day: LocalDate): Int = day.dayOfWeek.value % 7

    /** Last day of the week [ms] lies in, by the phone's own idea of a week. */
    fun endOfWeek(ms: Long, c: Context): String {
        val first = WeekFields.of(locale(c)).firstDayOfWeek
        val today = date(ms)
        return today.plusDays(6L - (today.dayOfWeek.value - first.value + 7) % 7).toString()
    }

    // ---- For display ----

    fun locale(c: Context): Locale = c.resources.configuration.locales[0]

    /** “Today”, “Tomorrow”, “Yesterday”, otherwise “24 Dec”, with the year if it isn't this one. */
    fun title(c: Context, day: String, now: Long): String {
        val d = parse(day) ?: return day
        val today = date(now)
        return when (d) {
            today -> c.getString(R.string.day_today)
            today.plusDays(1) -> c.getString(R.string.day_tomorrow)
            today.minusDays(1) -> c.getString(R.string.day_yesterday)
            else -> d.format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale(c), if (d.year == today.year) "dMMM" else "dMMMy"), locale(c)))
        }
    }

    /** `09:00` the way this phone shows times (“9:00 AM”). */
    fun clock(c: Context, time: String): String {
        val t = parseTime(time) ?: return time
        return if (DateFormat.is24HourFormat(c)) time else t.format(DateTimeFormatter.ofPattern("h:mm a", locale(c)))
    }

    /** “25 min”, “1 h 5 min”; empty for less than a minute. */
    fun duration(c: Context, minutes: Int): String {
        if (minutes <= 0) return ""
        val h = minutes / 60
        val m = minutes % 60
        return listOfNotNull(if (h > 0) c.getString(R.string.hours, h) else null, if (m > 0) c.getString(R.string.mins, m) else null).joinToString(" ")
    }

    /** 4:05, or 1:02:05 from an hour on. */
    fun countdown(seconds: Long): String {
        val h = seconds / 3600
        val m = seconds / 60 % 60
        val s = seconds % 60
        return if (h > 0) "%d:%02d:%02d".format(Locale.ROOT, h, m, s) else "%d:%02d".format(Locale.ROOT, m, s)
    }

    /** Short names of the weekdays, in the order this phone starts the week. */
    fun weekdays(c: Context): List<Pair<Int, String>> {
        val first = WeekFields.of(locale(c)).firstDayOfWeek
        return (0L..6L).map { first.plus(it) }.map { d: DayOfWeek -> d.value % 7 to d.getDisplayName(TextStyle.SHORT_STANDALONE, locale(c)).removeSuffix(".") }
    }
}
