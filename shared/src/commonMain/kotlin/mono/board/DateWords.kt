package mono.board

/** A date found in the text of a new task: [text] without it, and when it is due. */
data class FoundDate(val text: String, val due: Due)

/**
 * “Decathlon morgen 15 Uhr” → “Decathlon”, tomorrow, 15:00. German and English, whatever the app's language.
 *
 * The same rules as `findDate` in deploy/index.html, checked against it with the cases in docs/sync-testdata.json. Careful on
 * purpose: with two dates, ranges, “jeden …” or “vom …” nothing is taken over and the text stays as typed.
 */
object DateWords {
    private val WEEKDAYS = mapOf(
        "sonntag" to 0, "sunday" to 0, "montag" to 1, "monday" to 1, "dienstag" to 2, "tuesday" to 2, "mittwoch" to 3, "wednesday" to 3,
        "donnerstag" to 4, "thursday" to 4, "freitag" to 5, "friday" to 5, "samstag" to 6, "sonnabend" to 6, "saturday" to 6,
        "so" to 0, "mo" to 1, "di" to 2, "mi" to 3, "do" to 4, "fr" to 5, "sa" to 6,
    )
    private val MONTHS = mapOf(
        "jan" to 1, "feb" to 2, "mär" to 3, "mrz" to 3, "mar" to 3, "apr" to 4, "mai" to 5, "may" to 5, "jun" to 6, "jul" to 7,
        "aug" to 8, "sep" to 9, "okt" to 10, "oct" to 10, "nov" to 11, "dez" to 12, "dec" to 12,
    )
    private val PARTS = mapOf(
        "früh" to 8, "morgen" to 8, "morning" to 8, "vormittag" to 10, "mittag" to 12, "noon" to 12, "nachmittag" to 15, "afternoon" to 15,
        "abend" to 18, "evening" to 18, "tonight" to 20,
    )
    private val NUMBERS = mapOf("zwei" to 2, "two" to 2, "drei" to 3, "three" to 3, "vier" to 4, "four" to 4)

    /** Between spaces or punctuation; group 1 is what comes before. */
    private fun rx(src: String, ignoreCase: Boolean = true) =
        Regex("(^|[\\s,(])$src(?=$|[\\s,;:.!?)])", if (ignoreCase) setOf(RegexOption.IGNORE_CASE) else emptySet())

    private const val WD_NAMES = """montag|dienstag|mittwoch|donnerstag|freitag|samstag|sonnabend|sonntag|monday|tuesday|wednesday|thursday|friday|saturday|sunday"""
    private const val WD = "($WD_NAMES)"
    private const val MON = """(jan(?:uary?|uar)?|feb(?:ruary?|ruar)?|märz?|mrz|mar(?:ch)?|apr(?:il)?|mai|may|june?|juni|july?|juli|aug(?:ust)?|sept?(?:ember)?|o[kc]t(?:ober)?|nov(?:ember)?|de[zc](?:ember)?)"""

    /** A date after one of these is not the task's due date. */
    private const val NO = """letzte[nrs]?|vorige[nr]?|vergangene[nr]?|übernächste[nr]?(?:\s+woche)?|seit|vo[nm]|ab|für|nach|vor|über|zwischen|last|past|since|from|for|after|before|about|between|black|kapitel|version|abschnitt|punkt|seite|nr\.?"""
    private const val PRE = """(?:($NO)\s+)?((?:(?:bis(?:\s+zu[mr])?|spätestens|am|by|until|on)\s+)*)"""
    private const val LEAD = """(?:(?:(?:$WD_NAMES)|mo|di|mi|do|fr|sa|so|mon|tue|wed|thu|fri|sat|sun)\.?,?\s+(?:(?:de[nm]|the)\s+)?)?"""
    private const val PART = """(früh|morgen|vormittag|mittag|nachmittag|abend|morning|noon|afternoon|evening)"""
    private const val WEEK = """(nächste[rn]?\s+woche|next\s+week)"""

    private val ISO = rx("""$PRE(\d{4})-(\d\d)-(\d\d)""")
    private val NUM = rx("""$PRE($LEAD)(\d{1,2})\.\s?(\d{1,2})(\.(\d{4}|\d\d)?)?""")
    private val DAY_MON = rx("""$PRE$LEAD(\d{1,2})(?:\.|st|nd|rd|th)?\s+(?:of\s+)?$MON\.?(?:,?\s+(\d{4}))?""")
    private val MON_DAY = rx("""$PRE$LEAD$MON\.?\s+(\d{1,2})(?:st|nd|rd|th)?(?!\s*(?::|[ap]m|uhr))(?:,?\s+(\d{4}))?""")
    private val WORD = rx("""(?:($NO|guten|schönen|am|den|der|diese[nr]|good)\s+)?((?:(?:bis|spätestens|by|until)\s+)*)(heute|today|tonight|übermorgen|uebermorgen|(?:the\s+)?day\s+after\s+tomorrow|morgen|tomorrow)(?:\s+$PART)?""")
    private val IN_N = rx("""${PRE}in\s+(\d{1,3}|eine[mr]|zwei|drei|vier|an?|one|two|three|four)\s+(tage?n?|wochen?|monate?n?|days?|weeks?|months?)""")
    private val WDAY = rx("""$PRE(?:$WEEK\s+(?:(?:am|on)\s+)?)?(?:(?:nächste[rnm]?|kommende[rnm]?|diese[rnm]?|next|this)\s+)?$WD(?:\s*$PART)?(?:\s+$WEEK)?(?!\s+(?:übernächste|after\s+next))""")
    private val ABBR = rx("""()((?:[Aa]m|[Bb]is)\s+)(Mo|Di|Mi|Do|Fr|Sa|So)\.?""", ignoreCase = false)
    private val ABBR_T = rx("""()()(Mo|Di|Mi|Do|Fr|Sa|So)\.?(?=,?\s+(?:um\s+)?\d{1,2}(?:[:.]\d\d\s*Uhr|:\d\d|\s*Uhr))""", ignoreCase = false)
    private val TIME = rx("""(?:(vor|nach|bis|von|seit|spätestens|before|after|until|by|from|to|und|oder|and|or|[-–/])\s+)?(?:(?:um|gegen|ab|at)\s+)?(?:(\d{1,2})[:.](\d\d)\s*uhr|(\d{1,2})\s*uhr(?:\s+([0-5]\d)(?=\s*$))?|(\d{1,2}):(\d\d)(?!\s*(?:min|std|stunden|hours|sec|sek|km|h(?![a-z])))(?:(am)|(\s*[ap]m)(?![a-z]))?|(\d{1,2})(?:(am)|\s*(pm)))""")
    private val TIME_EN = rx("""()(?:at\s+)?(\d{1,2})(?::(\d\d))?\s+am""")   // English only: in German “3 am Freitag” is no time
    private val UM = Regex("""^,?\s+um\s+(\d{1,2})(?=$|[\s,])(?!\s*(?:[€$%]|euro|prozent|k?g\b|k?m\b|min|stunden|uhr))""", RegexOption.IGNORE_CASE)
    private val EVERY = rx("""(?:jede[nrsm]?|every)""")
    private val VAGUE = rx("""(?:täglich|wöchentlich|immer|gestern|wochen?|wochenende|monat|(?:mon|diens|donners|frei|sams|sonn)tags|mittwochs|daily|weekly|always|yesterday|weeks?|month|weekend|(?:mon|tues|wednes|thurs|fri|satur|sun)days)""")

    private val UP_TO = Regex("^(?:bis|until)", RegexOption.IGNORE_CASE)
    private val ENDS_WITH_NUMBER = Regex("""\d\.?\s*$""")
    private val ALL_SPACE = Regex("""\s+""")

    private class Hit(val start: Int, val end: Int, val day: Int, val part: String, val no: Boolean, val till: Boolean)
    private class Time(val start: Int, val end: Int, val hour: Int, val minute: Int, val half: String, val no: Boolean)

    /** [today] as `2026-12-24`, [minute] = minutes since midnight. Null if there is no clear date. */
    fun find(input: String, today: String, minute: Int, english: Boolean): FoundDate? {
        val now = Days.parse(today) ?: return null
        val (year, month0, day0) = Days.parts(now)
        if (EVERY.containsMatchIn(input)) return null   // repeating tasks don't exist, a single date would be wrong

        val found = mutableListOf<Hit>()
        fun MatchResult.g(i: Int): String = groups[i]?.value.orEmpty()
        fun start(m: MatchResult) = m.range.first + m.g(1).length
        fun end(m: MatchResult) = m.range.last + 1
        fun overlaps(from: Int, to: Int) = found.any { from < it.end && to > it.start }
        fun add(m: MatchResult, day: Int?, part: String = "") {
            val i = start(m)
            if (day == null || overlaps(i, end(m))) return
            val till = UP_TO.containsMatchIn(m.g(3))
            val range = till && ENDS_WITH_NUMBER.containsMatchIn(input.substring(0, i))   // 24. bis 26.12.
            found += Hit(i, end(m), day, part.lowercase(), m.g(2).isNotEmpty() || range, till)
        }
        /** Without a year the next one; a date in the past or one that doesn't exist (31.2.) is none. */
        fun date(y: String, m: Int, d: Int): Int? {
            if (y.isNotEmpty()) {
                val full = y.toInt().let { if (it < 100) 2000 + it else it }
                return Days.of(full, m, d)?.takeIf { it >= now && full < 2100 }
            }
            return (0..4).firstNotNullOfOrNull { k -> Days.of(year + k, m, d)?.takeIf { it >= now } }   // up to 4 years: 29.2.
        }
        fun month(w: String) = MONTHS[w.lowercase().take(3)] ?: 0
        fun weekday(w: String, nextWeek: Boolean): Int {   // today's name means next week's
            val g = WEEKDAYS.getValue(w.lowercase())
            val n = Days.weekday(now)
            return now + if (nextWeek) 7 - (n + 6) % 7 + (g + 6) % 7 else ((g - n + 7) % 7).let { if (it == 0) 7 else it }
        }

        for (m in ISO.findAll(input)) add(m, date(m.g(4), m.g(5).toInt(), m.g(6).toInt()))
        for (m in NUM.findAll(input)) {   // “2.5” alone is a number
            if (m.g(7).isNotEmpty() || m.g(3).isNotEmpty() || m.g(4).isNotEmpty()) add(m, date(m.g(8), m.g(6).toInt(), m.g(5).toInt()))
        }
        for (m in DAY_MON.findAll(input)) add(m, date(m.g(6), month(m.g(5)), m.g(4).toInt()))
        if (english) for (m in MON_DAY.findAll(input)) add(m, date(m.g(6), month(m.g(4)), m.g(5).toInt()))   // in German “Jan 3 Mails schicken” is a name
        for (m in WORD.findAll(input)) {
            val w = m.g(4).lowercase()
            add(m, now + when (w) { "heute", "today", "tonight" -> 0; "morgen", "tomorrow" -> 1; else -> 2 }, if (w == "tonight") w else m.g(5))
        }
        for (m in IN_N.findAll(input)) {
            val w = m.g(4).lowercase()
            val n = w.toIntOrNull() ?: NUMBERS[w] ?: 1
            when (m.g(5).lowercase().first()) {
                'm' -> {
                    val months = month0 - 1 + n
                    val y = year + months / 12
                    val mo = months % 12 + 1
                    add(m, Days.of(y, mo, minOf(day0, Days.length(y, mo))))
                }
                'w' -> add(m, now + n * 7)
                else -> add(m, now + n)
            }
        }
        for (m in WDAY.findAll(input)) add(m, weekday(m.g(5), m.g(4).isNotEmpty() || m.g(7).isNotEmpty()), m.g(6))
        for (r in listOf(ABBR, ABBR_T)) for (m in r.findAll(input)) add(m, weekday(m.g(4), false))
        val good = found.filter { !it.no }
        val hit = good.firstOrNull()
        if (good.size > 1 || hit?.till == true && found.size > 1) return null   // two dates or “von … bis …”

        // Time: exactly one, otherwise it stays in the text
        val times = mutableListOf<Time>()
        fun addTime(m: MatchResult, hour: String, min: String, half: String) {
            val i = start(m)
            if (times.any { i < it.end && end(m) > it.start } || overlaps(i, end(m))) return
            val h = hour.toInt()
            val mi = min.toIntOrNull() ?: 0
            val ap = half.trim().lowercase()
            if (h > (if (ap.isEmpty()) 23 else 12) || mi > 59 || ap.isNotEmpty() && h == 0) return
            times += Time(i, end(m), if (ap.isEmpty()) h else h % 12 + (if (ap == "pm") 12 else 0), mi, ap, m.g(2).isNotEmpty())
        }
        if (english) for (m in TIME_EN.findAll(input)) addTime(m, m.g(3), m.g(4), "am")
        for (m in TIME.findAll(input)) {
            addTime(m, m.g(3) + m.g(5) + m.g(7) + m.g(11), m.g(4) + m.g(6) + m.g(8), m.g(9) + m.g(10) + m.g(12) + m.g(13))   // only one of each is there
        }
        if (hit != null && times.isEmpty()) {   // “morgen um 8”: a number alone only right after the date
            val m = UM.find(input.substring(hit.end))
            if (m != null && m.g(1).toInt() < 24) times += Time(hit.end, hit.end + m.value.length, m.g(1).toInt(), 0, "", false)
        }
        val cut = mutableListOf<Pair<Int, Int>>()
        hit?.let { cut += it.start to it.end }
        var time: String? = null
        var day = hit?.day
        val t = times.singleOrNull()?.takeIf { !it.no }
        val part = hit?.part.orEmpty()
        if (t != null) {
            var h = t.hour
            val later = when (part) {   // “morgen Abend um 8”
                "nachmittag", "afternoon", "abend", "evening", "tonight" -> h < 12
                "mittag", "noon" -> h < 5
                else -> false
            }
            if (t.half.isEmpty() && later) h = (h + 12) % 24
            time = Days.two(h) + ":" + Days.two(t.minute)
            cut += t.start to t.end
            if (hit == null) {   // only a time: today, or tomorrow if it is already over
                if (found.isNotEmpty() || VAGUE.containsMatchIn(input)) return null
                day = if (h * 60 + t.minute > minute) now else now + 1
            }
        } else if (part.isNotEmpty() && times.isEmpty()) time = Days.two(PARTS.getValue(part)) + ":00"
        if (day == null) return null

        var text = input
        for ((a, b) in cut.sortedByDescending { it.first }) text = text.substring(0, a) + " " + text.substring(b)
        text = text.replace(Regex("""\(\s*\)"""), " ").replace(ALL_SPACE, " ").replace(Regex(""" ([,;:.!?)])"""), "$1")
            .replace(Regex("""[,;:]+(?=[,;:.!?)])"""), "").replace(Regex("""^[\s,;:.!?–-]+|[\s,;:–-]+$"""), "")
        if (text.isEmpty()) return null   // only a date: then that is the task's name
        val before = input.substring(0, cut.minOf { it.first })
        if (before.isBlank() && input.trimStart().first().isUpperCase()) text = text.replaceFirstChar { it.uppercaseChar() }   // “Morgen einkaufen” → “Einkaufen”
        return FoundDate(text, Due(Days.text(day), time))
    }
}
