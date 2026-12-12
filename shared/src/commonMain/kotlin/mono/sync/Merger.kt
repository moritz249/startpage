package mono.sync

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import mono.board.Board
import mono.model.Column
import mono.model.MonoState
import mono.timer.FocusTimer

/** Merging and applying states that come from the server (docs/sync-format.md, section 6). */
object Merger {
    /**
     * `mergeSync(remote, local)` of the web app. The server state is the base; local tasks that are neither open nor
     * done there are appended to their section (Now only while it has fewer than [Board.MAX_NOW]) with colour, time and
     * note; Done lists are united; the newer timer wins together with the focus and break length; custom themes are
     * united by id.
     */
    fun merge(remote: MonoState, local: MonoState): MonoState {
        val cols = Column.entries.associateWith { remote.column(it).toMutableList() }
        val colors = remote.colors.toMutableMap()
        val spent = remote.spent.toMutableMap()
        val notes = remote.notes.toMutableMap()
        val open = remote.open.toMutableSet()
        val done = remote.history.map { it.t }.toSet()
        for (col in Column.entries) for (t in local.column(col)) {
            if (t in open || t in done) continue
            val target = if (col == Column.NOW && cols.getValue(Column.NOW).size >= Board.MAX_NOW) Column.BACKLOG else col
            cols.getValue(target).add(t)
            open.add(t)
            local.colors[t]?.let { colors[t] = it }
            local.spent[t]?.takeIf { it != 0L }?.let { spent[t] = it }
            local.notes[t]?.takeIf { it.isNotEmpty() }?.let { notes[t] = it }
        }
        val seen = remote.history.map { it.t to it.at }.toSet()
        val history = (remote.history + local.history.filter { (it.t to it.at) !in seen })
            .sortedByDescending { it.at }
            .take(Board.HISTORY_MAX)
        var r = remote.copy(
            now = cols.getValue(Column.NOW),
            backlog = cols.getValue(Column.BACKLOG),
            later = cols.getValue(Column.LATER),
            history = history,
            colors = colors,
            spent = spent,
            notes = notes,
        )
        if (local.timer.at > remote.timer.at) r = r.copy(timer = local.timer, focusMin = local.focusMin, breakMin = local.breakMin)
        val localThemes = local.extras["themes"]
        if (localThemes != null && localThemes !is JsonNull) {
            val del = (array(remote.extras["themesDel"]) + array(local.extras["themesDel"])).distinct()
            val themes = mergeThemes(array(remote.extras["themes"]), array(localThemes), del)
            r = r.copy(extras = JsonObject(remote.extras + ("themesDel" to JsonArray(del)) + ("themes" to JsonArray(themes))))
        }
        return r
    }

    /**
     * Applies a state from the server to the current local state (`applySync` of the web app). Focus time of a running
     * focus phase that the incoming timer replaces is credited first, so it isn't lost; a timer that is still the same
     * keeps its local `runFrom`.
     */
    fun applyRemote(current: MonoState, incoming: MonoState, now: Long): MonoState {
        val t = current.timer
        val nt = incoming.timer
        val same = t.running && nt.running && t.mode == nt.mode && t.endsAt == nt.endsAt && t.task == nt.task
        var data = incoming
        val task = t.task
        if (!same && t.runFrom != 0L && task != null) {
            val credited = FocusTimer.creditFocus(current, now).spent[task] ?: 0L
            val best = maxOf(data.spent[task] ?: 0L, credited)
            if (best > 0) data = data.copy(spent = data.spent + (task to best))
        }
        data = data.copy(timer = nt.copy(runFrom = if (same) t.runFrom else 0L))
        return Board.tidy(data)
    }

    // Custom themes: per id the newer `at` wins, deleted ids stay deleted, sorted by id.
    // (The web app also drops themes whose base theme it doesn't know; that check stays with the web app.)
    private fun mergeThemes(a: List<JsonElement>, b: List<JsonElement>, del: List<JsonElement>): List<JsonElement> {
        val deleted = del.mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content }.toSet()
        val out = LinkedHashMap<String, JsonObject>()
        for (e in a + b) {
            val c = e as? JsonObject ?: continue
            val id = (c["id"] as? JsonPrimitive)?.takeIf { it.isString }?.content
            if (id.isNullOrEmpty() || id in deleted) continue
            val old = out[id]
            if (old == null || at(c) > at(old)) out[id] = c
        }
        return out.values.sortedBy { (it["id"] as JsonPrimitive).content }
    }

    private fun at(o: JsonObject): Double = ((o["at"] as? JsonPrimitive)?.takeIf { !it.isString })?.doubleOrNull ?: 0.0

    private fun array(e: JsonElement?): List<JsonElement> = (e as? JsonArray).orEmpty()
}
