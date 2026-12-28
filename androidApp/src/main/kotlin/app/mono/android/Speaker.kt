package app.mono.android

import android.content.Context
import android.speech.tts.TextToSpeech
import mono.routine.RoutineRun

/** Android's own voice. It is only loaded when something is to be read for the first time. */
class Speaker(private val context: Context) : Voice {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var waiting: String? = null

    override fun say(text: String) {
        val t = tts ?: TextToSpeech(context) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                tts?.language = Day.locale(context)
                waiting?.let(::speak)
            }
            waiting = null
        }.also { tts = it }
        if (ready) speak(text, t) else waiting = text
    }

    override fun say(run: RoutineRun) = say(
        when {
            run.isFinished -> context.getString(R.string.all_done)
            run.step.minutes > 0 -> run.step.text + ", " + context.resources.getQuantityString(R.plurals.minutes_said, run.step.minutes, run.step.minutes)
            else -> run.step.text
        },
    )

    private fun speak(text: String, t: TextToSpeech? = tts) { t?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "step") }

    override fun stop() {
        waiting = null
        tts?.stop()
    }

    fun close() {
        tts?.shutdown()
        tts = null
        ready = false
    }
}
