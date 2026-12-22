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
     * note; Done lists are united; the newer timer wins together with the focus and break length; connected devices,
     * custom themes and routines are united by id; the newer look wins.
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
            val target = if (col == Column.NOW && cols.getValue(Column.NOW).size >= Board.MAX_NOW) Column.NEXT else col
            cols.getValue(target).add(t)
            open.add(t)
            local.colors[t]?.let { colors[t] = it }
            local.spent[t]?.takeIf { it != 0L }?.let { spent[t] = it }
            local.notes[t]?.takeIf { it.isNotEmpty() }?.let { notes[t] = it }
        }
        val seen = remote.history.map { it.t to it.at }.toSet()
        // `historyDel` = when the Done list was last cleared (web app): entries up to then stay gone
        val cleared = maxOf(num(remote.extras, "historyDel"), num(local.extras, "historyDel"))
        val history = (remote.history + local.history.filter { (it.t to it.at) !in seen })
            .filter { cleared == 0.0 || it.at > cleared }
            .sortedByDescending { it.at }
            .take(Board.HISTORY_MAX)
        var r = remote.copy(
            now = cols.getValue(Column.NOW),
            backlog = cols.getValue(Column.NEXT),
            later = cols.getValue(Column.SOMEDAY),
            history = history,
            colors = colors,
            spent = spent,
            notes = notes,
        )
        if (cleared > num(remote.extras, "historyDel")) {
            r = r.copy(extras = JsonObject(r.extras + ("historyDel" to local.extras.getValue("historyDel"))))
        }
        if (local.timer.at > remote.timer.at) r = r.copy(timer = local.timer, focusMin = local.focusMin, breakMin = local.breakMin)
        val localDevices = local.extras["devices"]
        if (localDevices != null && localDevices !is JsonNull) {
            r = r.copy(extras = JsonObject(r.extras + ("devices" to mergeDevices(remote.extras["devices"], localDevices))))
        }
        // The shared look (`look`, web app): the newer choice wins as a whole. This client only passes it on.
        val localLook = local.extras["look"] as? JsonObject
        if (localLook != null) {
            val remoteLook = remote.extras["look"] as? JsonObject
            if (remoteLook == null || at(localLook) > at(remoteLook)) r = r.copy(extras = JsonObject(r.extras + ("look" to localLook)))
        }
        val localThemes = local.extras["themes"]
        if (localThemes != null && localThemes !is JsonNull) {
            val del = (array(remote.extras["themesDel"]) + array(local.extras["themesDel"])).distinct()
            val themes = mergeById(array(remote.extras["themes"]), array(localThemes), del)
            r = r.copy(extras = JsonObject(r.extras + ("themesDel" to JsonArray(del)) + ("themes" to JsonArray(themes))))
        }
        // Routines (`routines`, `routinesDel`): like custom themes, per id the newer `at` wins, deleted ids stay deleted.
        // Only when this device has ever used routines; otherwise the server's routines stay as they are.
        val localRoutines = local.extras["routines"]
        val localRoutinesDel = local.extras["routinesDel"]
        if ((localRoutines != null && localRoutines !is JsonNull) || (localRoutinesDel != null && localRoutinesDel !is JsonNull)) {
            val del = (array(remote.extras["routinesDel"]) + array(localRoutinesDel)).distinct()
            val routines = mergeById(array(remote.extras["routines"]), array(localRoutines), del)
            r = r.copy(extras = JsonObject(r.extras + ("routinesDel" to JsonArray(del)) + ("routines" to JsonArray(routines))))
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

    // Custom themes and routines: per id the newer `at` wins, deleted ids stay deleted, sorted by id.
    // (For themes the web app also drops those whose base theme it doesn't know; that check stays with the web app.)
    private fun mergeById(a: List<JsonElement>, b: List<JsonElement>, del: List<JsonElement>): List<JsonElement> {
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

    // Connected devices (`devices`, id → { name, kind, app, seen, out? }): per id the entry with the newer `seen` wins,
    // `out` (signed out on another device) sticks with the later time. Sorted by id, like `mergeDevices` in the web app.
    private fun mergeDevices(a: JsonElement?, b: JsonElement?): JsonObject {
        val x = a as? JsonObject ?: JsonObject(emptyMap())
        val y = b as? JsonObject ?: JsonObject(emptyMap())
        val out = LinkedHashMap<String, JsonElement>()
        for (id in (x.keys + y.keys).sorted()) {
            val p = x[id] as? JsonObject
            val q = y[id] as? JsonObject
            var e = when {
                p == null -> q
                q == null -> p
                num(q, "seen") > num(p, "seen") -> q
                else -> p
            } ?: continue
            val po = num(p, "out")
            val qo = num(q, "out")
            val o = maxOf(po, qo)
            if (o > 0 && num(e, "out") != o) e = JsonObject(e + ("out" to (if (qo > po) q else p)!!.getValue("out")))
            out[id] = e
        }
        return JsonObject(out)
    }

    private fun num(o: JsonObject?, key: String): Double =
        ((o?.get(key) as? JsonPrimitive)?.takeIf { !it.isString })?.doubleOrNull ?: 0.0

    private fun at(o: JsonObject): Double = ((o["at"] as? JsonPrimitive)?.takeIf { !it.isString })?.doubleOrNull ?: 0.0

    private fun array(e: JsonElement?): List<JsonElement> = (e as? JsonArray).orEmpty()
}
