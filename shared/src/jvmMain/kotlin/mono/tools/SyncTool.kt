package mono.tools

import kotlinx.coroutines.runBlocking
import mono.Clock
import mono.board.Board
import mono.board.BoardResult
import mono.model.Column
import mono.model.MonoState
import mono.sync.HttpSyncApi
import mono.sync.LocalState
import mono.sync.Merger
import mono.sync.SyncCode
import mono.sync.SyncEngine
import mono.sync.SyncKeys
import mono.sync.SyncSession
import kotlin.system.exitProcess

private const val USAGE = """Mono sync tool: syncs with the web app through the core, like a new device would.
Use a separate test worker, not real data.

  syncTool --args="[--url <worker>] show <code>"          show the tasks stored for a code
  syncTool --args="[--url <worker>] add <code> <text>"    add a task to Next and upload it
  syncTool --args="[--url <worker>] done <code> <text>"   complete an open task and upload it
  syncTool --args="id <code>"                             print the server ID of a code

Texts outside ASCII need a UTF-8 locale in the shell (e.g. LC_ALL=C.UTF-8).
"""

fun main(args: Array<String>) {
    val rest = args.toMutableList()
    var url = HttpSyncApi.DEFAULT_URL
    rest.indexOf("--url").takeIf { it >= 0 }?.let { i -> url = rest.getOrNull(i + 1) ?: fail(); rest.removeAt(i); rest.removeAt(i) }
    val cmd = rest.getOrNull(0) ?: fail()
    val code = rest.getOrNull(1)?.let(SyncCode::parse) ?: fail("Not a valid sync code")
    val text = rest.drop(2).joinToString(" ")
    if (cmd == "id") return println(SyncKeys.derive(code).id)

    val engine = SyncEngine(HttpSyncApi(url), Clock.System)
    val device = object : LocalState {
        var state = MonoState()
        override fun read() = state
        override fun update(transform: (MonoState) -> MonoState) {
            val next = transform(state)
            if (next !== state) state = Merger.applyRemote(state, next, Clock.System.now())
        }
    }
    runBlocking {
        var session = engine.sync(SyncSession(code), device)   // a fresh device: takes over what the server has
        when (cmd) {
            "show" -> Unit
            "add" -> when (val r = Board.add(device.state, text, Column.BACKLOG)) {
                is BoardResult.Ok -> device.state = r.state
                is BoardResult.Duplicate -> fail("Already in ${r.column.key}")
                BoardResult.Invalid -> fail("Empty text")
            }
            "done" -> {
                if (device.state.columnOf(text) == null) fail("No open task \"$text\"")
                device.state = Board.clearDone(Board.complete(device.state, text, Clock.System.now()))   // no pause here
            }
            else -> fail()
        }
        if (cmd != "show") session = engine.sync(session, device)
        print(device.state)
        println("rev ${session.rev}")
    }
}

private fun print(s: MonoState) {
    for (c in Column.entries) println("${c.key}: ${s.column(c).joinToString(" | ").ifEmpty { "–" }}")
    println("done: ${s.history.take(5).joinToString(" | ") { it.t }.ifEmpty { "–" }}")
    println("timer: ${s.timer.mode.key}${if (s.timer.running) ", running" else ""}, ${s.focusMin}/${s.breakMin} min")
}

private fun fail(msg: String = USAGE): Nothing {
    System.err.println(msg)
    exitProcess(1)
}
