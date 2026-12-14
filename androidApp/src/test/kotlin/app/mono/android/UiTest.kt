package app.mono.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.mono.android.ui.AppHost
import app.mono.android.ui.MonoRoot
import app.mono.android.ui.Screen
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import mono.Action
import mono.model.Column
import mono.model.TaskColor
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private class FakeHost : AppHost {
    override val messages = MutableSharedFlow<String>()
    val copied = mutableListOf<String>()
    override fun scanQr(onCode: (String) -> Unit) = Unit
    override fun copy(text: String) { copied += text }
    override val versionName = "2.0"
}

/** Screens rendered on the JVM; the PNGs land in build/screenshots for a look by eye. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class UiTest {
    @get:Rule val compose = createComposeRule()

    private val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val settings = DeviceSettings(ctx).also { s -> s.update { Prefs(theme = ThemeChoice.LIGHT, timerOn = false) } }
    private val clock = TestClock()
    private val lock = FakeLock()
    private val model = testModel(scope, settings, clock, lock)
    private val host = FakeHost()

    @After fun done() = scope.cancel()

    private fun str(id: Int, vararg a: Any) = ctx.getString(id, *a)

    private fun seed() {
        model.add("Write the project proposal")
        model.add("Answer Lena's email")
        model.add("Book train tickets")
        model.dispatch(Action.Add("Learn Italian", Column.SOMEDAY))
        model.dispatch(Action.SetColor("Book train tickets", TaskColor.BLUE))
        model.dispatch(Action.SetNote("Write the project proposal", "Budget section first"))
    }

    private fun show(screen: Screen = Screen.FOCUS) = compose.setContent { MonoRoot(model, host, screen) }

    private fun shot(name: String) = compose.onRoot().captureRoboImage("build/screenshots/$name.png")

    @Test
    fun emptyFocus() {
        show()
        compose.onNodeWithText(str(R.string.nothing_now)).assertIsDisplayed()
        shot("01-focus-empty")
    }

    @Test
    fun addingTheFirstTaskMakesItTheFocus() {
        show()
        compose.onAllNodesWithText("+ " + str(R.string.new_task))[0].performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Call the dentist")
        compose.waitForIdle()
        shot("02-add-sheet")
        compose.onNodeWithText(str(R.string.add)).performClick()
        compose.waitForIdle()
        assertEquals("Call the dentist", model.state.value.focus)
        compose.onNodeWithText("Call the dentist").assertIsDisplayed()
    }

    @Test
    fun focusWithTasks() {
        seed()
        show()
        compose.onNodeWithText("Write the project proposal").assertIsDisplayed()
        compose.onNodeWithText("Budget section first").assertIsDisplayed()
        shot("03-focus")
    }

    @Test
    fun runningTimerDark() {
        settings.update { it.copy(theme = ThemeChoice.DARK, timerOn = true) }
        seed()
        assertTrue(model.state.value.timer.running)
        clock.t += 7 * 60_000 + 12_000
        compose.mainClock.autoAdvance = false
        show()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText("17:48").assertIsDisplayed()
        shot("04-focus-running-dark")
    }

    @Test
    fun completingShowsThePauseWithUndo() {
        seed()
        show()
        compose.onNodeWithText(str(R.string.done_btn)).performClick()
        compose.waitForIdle()
        assertEquals("Write the project proposal", model.state.value.doneText)
        shot("05-done-pause")
    }

    @Test
    fun board() {
        seed()
        show(Screen.BOARD)
        compose.onNodeWithText("Learn Italian").assertIsDisplayed()
        shot("06-board")
    }

    @Test
    @OptIn(com.github.takahirom.roborazzi.ExperimentalRoborazziApi::class)
    fun boardMenuMovesATask() {
        seed()
        show(Screen.BOARD)
        compose.onNodeWithText("Book train tickets").performClick()
        compose.onNodeWithText(str(R.string.make_focus)).assertIsDisplayed()
        captureScreenRoboImage("build/screenshots/07-board-menu.png")   // the menu is its own window
        compose.onNodeWithText(str(R.string.make_focus)).performClick()
        compose.waitForIdle()
        assertEquals("Book train tickets", model.state.value.focus)
    }

    @Test
    fun doneList() {
        seed()
        repeat(2) { model.completeFocus(); model.endPause(); model.nextTask() }
        show(Screen.DONE)
        compose.onNodeWithText("Answer Lena's email").assertIsDisplayed()
        shot("08-done-list")
    }

    @Test
    fun settingsScreen() {
        show(Screen.SETTINGS)
        shot("09-settings")
    }

    @Test
    fun syncScreenOff() {
        show(Screen.SYNC)
        shot("10-sync-off")
    }

    @Test
    fun syncScreenOn() {
        model.controller.startSync(model.controller.newSyncCode())
        show(Screen.SYNC)
        compose.waitForIdle()
        shot("11-sync-on")
    }

    @Test
    fun lockView() {
        seed()
        model.start()
        lock.lockDevice(model.state.value.timer.endsAt)
        compose.mainClock.autoAdvance = false
        show()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText("Write the project proposal").assertIsDisplayed()
        shot("12-lock")
    }

    @Test
    fun otherThemes() {
        seed()
        show()
        for ((tile, style, mode) in listOf(
            Triple("kiosk", null, ThemeChoice.LIGHT), Triple("taktik", null, ThemeChoice.DARK),
            Triple("anksbanks", null, ThemeChoice.LIGHT), Triple("dracula", null, ThemeChoice.DARK),
            Triple("bauhaus", "stijl", ThemeChoice.LIGHT),
        )) {
            settings.update { it.copy(tile = tile, style = style, theme = mode) }
            compose.onNodeWithText(str(R.string.tab_start)).performClick()
            compose.waitForIdle()
            compose.onNodeWithText(str(R.string.done_btn), ignoreCase = true).assertIsDisplayed()
            shot("14-focus-$tile")
            compose.onNodeWithText(str(R.string.board)).performClick()
            compose.waitForIdle()
            shot("15-board-$tile")
        }
    }

    @Test
    fun germanFocus() {
        val de = ctx.createConfigurationContext(android.content.res.Configuration(ctx.resources.configuration).apply {
            setLocale(java.util.Locale.GERMANY)
        })
        seed()
        compose.setContent {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalContext provides de,
                androidx.compose.ui.platform.LocalConfiguration provides de.resources.configuration,
            ) { MonoRoot(model, host) }
        }
        compose.onNodeWithText(de.getString(R.string.done_btn)).assertIsDisplayed()
        shot("13-focus-de")
    }
}
