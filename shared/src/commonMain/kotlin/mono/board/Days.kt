package mono.board

/** Calendar days without a date library: a day is the number of days since 1 Jan 1970, as text `2026-12-24`. */
internal object Days {
    /** Null if the text isn't a day that exists. */
    fun parse(day: String): Int? {
        val p = day.split("-").map { it.toIntOrNull() ?: return null }
        return if (p.size == 3) of(p[0], p[1], p[2]) else null
    }

    /** Null for a day that doesn't exist, like 31 Feb. */
    fun of(year: Int, month: Int, day: Int): Int? {
        if (month !in 1..12 || day !in 1..length(year, month)) return null
        val y = if (month <= 2) year - 1 else year   // the year begins in March here, so that a leap day comes last
        val era = y.floorDiv(400)
        val yoe = y - era * 400
        val doy = (153 * (month + (if (month > 2) -3 else 9)) + 2) / 5 + day - 1
        return era * 146_097 + yoe * 365 + yoe / 4 - yoe / 100 + doy - 719_468
    }

    fun length(year: Int, month: Int): Int = when (month) {
        2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

    /** Year, month (1–12) and day. */
    fun parts(day: Int): Triple<Int, Int, Int> {
        val z = day + 719_468
        val era = z.floorDiv(146_097)
        val doe = z - era * 146_097
        val yoe = (doe - doe / 1460 + doe / 36_524 - doe / 146_096) / 365
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val month = if (mp < 10) mp + 3 else mp - 9
        return Triple(yoe + era * 400 + (if (month <= 2) 1 else 0), month, doy - (153 * mp + 2) / 5 + 1)
    }

    fun text(day: Int): String = parts(day).let { (y, m, d) -> "${y.toString().padStart(4, '0')}-${two(m)}-${two(d)}" }

    /** 0 = Sunday … 6 = Saturday, as in JavaScript. */
    fun weekday(day: Int): Int = (day + 4).mod(7)

    fun two(n: Int): String = n.toString().padStart(2, '0')
}
