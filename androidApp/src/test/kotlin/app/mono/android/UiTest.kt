package app.mono.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.mono.android.ui.AppHost
import app.mono.android.ui.EASY_FONTS
import app.mono.android.ui.FONT_CHOICES
import app.mono.android.ui.Wallpaper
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
import mono.routine.Routines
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
        model.add("Write the project proposal", Column.NOW)
        model.add("Answer Lena's email")
        model.add("Book train tickets")
        model.dispatch(Action.Add("Learn Italian", Column.SOMEDAY))
        model.dispatch(Action.SetColor("Book train tickets", TaskColor.BLUE))
        model.dispatch(Action.SetNote("Write the project proposal", "Budget section first"))
    }

    private fun show(screen: Screen = Screen.FOCUS) = compose.setContent { MonoRoot(model, host, screen) }

    private fun shot(name: String) = compose.onRoot().captureRoboImage("build/screenshots/$name.png")

    /** With the sheets and menus, which are windows of their own. */
    @OptIn(com.github.takahirom.roborazzi.ExperimentalRoborazziApi::class)
    private fun full(name: String) = captureScreenRoboImage("build/screenshots/$name.png")

    @Test
    fun emptyFocus() {
        show()
        compose.onNodeWithText(str(R.string.nothing_now)).assertIsDisplayed()
        shot("01-focus-empty")
    }

    @Test
    fun aNewTaskWithADateInItsText() {
        show()
        compose.onNodeWithText(str(R.string.new_task)).performClick()
        compose.onNodeWithTag("newTaskText").performTextInput("Call the dentist tomorrow 3pm")
        compose.waitForIdle()
        full("02-add-sheet")
        compose.onNodeWithText(str(R.string.make_focus)).performClick()
        compose.waitForIdle()
        assertEquals("Call the dentist", model.state.value.focus)
        assertEquals("15:00", model.due("Call the dentist")?.time)
        compose.onNodeWithText("Call the dentist").assertIsDisplayed()
    }

    @Test
    fun aTapOpensEverythingAboutTheTask() {
        seed()
        show()
        compose.onNodeWithTag("focusTask").performClick()
        compose.mainClock.advanceTimeBy(500)   // it could still have become a double tap
        compose.waitForIdle()
        full("22-task-sheet")
        compose.onNodeWithTag("taskName").performTextReplacement("Write the offer")
        compose.onNodeWithText(str(R.string.save)).performClick()
        compose.waitForIdle()
        assertEquals("Write the offer", model.state.value.focus)
        assertEquals("Budget section first", model.state.value.notes["Write the offer"])
    }

    @Test
    fun theSimpleList() {
        settings.update { Prefs.NEW_USER.copy(welcomed = true, theme = ThemeChoice.LIGHT, simpleLater = true) }
        seed()
        model.setDue("Answer Lena's email", mono.board.Due(Day.of(clock.now()), "15:00"))
        model.dispatch(Action.SetIcon("Book train tickets", "train-front"))
        show()
        compose.onNodeWithText("Learn Italian").assertIsDisplayed()
        assertTrue(compose.onAllNodesWithText(str(R.string.now)).fetchSemanticsNodes().isEmpty())
        shot("23-simple-list")
        compose.onNodeWithContentDescription(str(R.string.complete) + ": Write the project proposal").performClick()
        compose.waitForIdle()
        assertEquals(null, model.state.value.columnOf("Write the project proposal"))
        compose.onNodeWithText(str(R.string.undo)).performClick()
        compose.waitForIdle()
        assertEquals(Column.NOW, model.state.value.columnOf("Write the project proposal"))
    }

    @Test
    fun aRoutineFromATemplateToItsEnd() {
        show()
        compose.onNodeWithTag("tab-routines").performClick()
        shot("24-routines-empty")
        compose.onNodeWithText(str(R.string.routine_create)).performClick()
        compose.waitForIdle()
        shot("25-routine-new")
        val t = RoutineTemplate.all(ctx).first { !it.famous }
        compose.onNodeWithText(t.name).performClick()
        shot("26-routine-template")
        compose.onNodeWithTag("useTemplate").performClick()
        compose.waitForIdle()
        shot("27-routine-editor")
        compose.onNodeWithContentDescription(str(R.string.back)).performClick()
        compose.waitForIdle()
        shot("28-routines")
        val r = Routines.list(model.state.value).single()
        assertEquals(t.steps, r.steps)
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { model.startRun(r) }
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithTag("runBar").performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithText(t.steps[0].text).assertIsDisplayed()
        shot("29-routine-running")
        // Pulling the step down leads to the board, the routine keeps running and the bar leads back
        compose.onRoot().performTouchInput { swipeDown(startY = height * .3f, endY = height * .7f) }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithTag("tab-board").assertIsSelected()
        assertEquals(0, model.run.value!!.index)
        shot("29b-routine-board")
        compose.onNodeWithTag("runBar").performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithContentDescription(str(R.string.run_leave)).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithTag("tab-board").assertIsSelected()
        compose.onNodeWithTag("runBar").performClick()
        compose.mainClock.advanceTimeBy(1_000)
        clock.t += 90_000
        compose.onNodeWithTag("stepDone").performClick()
        compose.onNodeWithTag("stepDone").performClick()   // a double tap takes only one step
        assertEquals(1, model.run.value!!.index)
        compose.runOnUiThread { while (!model.run.value!!.isFinished) { clock.t += 60_000; model.advanceRun(done = model.run.value!!.index != 1) } }
        compose.mainClock.advanceTimeBy(2_000)
        shot("30-routine-done")
        compose.onNodeWithTag("closeRun").performClick()
        assertEquals(null, model.run.value)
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
        model.start()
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
        assertEquals("Write the project proposal", model.state.value.history.first().t)
        compose.onNodeWithText(str(R.string.undo)).performClick()
        compose.waitForIdle()
        assertEquals("Write the project proposal", model.state.value.focus)
    }

    @Test
    fun board() {
        seed()
        show(Screen.BOARD)
        compose.onNodeWithText("Learn Italian").assertIsDisplayed()
        shot("06-board")
    }

    @Test
    fun boardMenuMovesATask() {
        seed()
        show(Screen.BOARD)
        compose.onNodeWithContentDescription(str(R.string.more_for, "Book train tickets")).performClick()
        compose.onNodeWithText(str(R.string.make_focus)).assertIsDisplayed()
        full("07-board-menu")
        compose.onNodeWithText(str(R.string.make_focus)).performClick()
        compose.waitForIdle()
        assertEquals("Book train tickets", model.state.value.focus)
    }

    @Test
    fun doneList() {
        seed()
        repeat(2) { model.completeFocus(); model.endPause(); model.pullNext() }
        show(Screen.DONE)
        compose.onNodeWithText("Answer Lena's email").assertIsDisplayed()
        shot("08-done-list")
    }

    @Test
    fun settingsScreen() {
        settings.update { it.copy(timerOn = true) }   // the lock belongs to the timer
        show(Screen.SETTINGS)
        shot("09-settings")
        for ((i, page) in listOf(R.string.focus, R.string.board, R.string.routines, R.string.appearance, R.string.notifications, R.string.lock, R.string.share_app, R.string.general).withIndex()) {
            compose.onNodeWithText(str(page)).performScrollTo().performClick()
            compose.waitForIdle()
            shot("31-settings-$i")
            compose.onNodeWithContentDescription(str(R.string.back)).performClick()
            compose.waitForIdle()
        }
        compose.onNodeWithText(str(R.string.mode_simple)).performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue(settings.prefs.value.simple)
        compose.onNodeWithText(str(R.string.list)).assertIsDisplayed()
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
        compose.onNodeWithText("+ " + str(R.string.dev_add)).performScrollTo().performClick()
        compose.waitForIdle()
        shot("11-sync-add")
        compose.onNodeWithText(str(R.string.copy_code)).performScrollTo().performClick()
        assertEquals(mono.sync.SyncCode.format(model.controller.syncCode!!), host.copied.last())
    }

    @Test
    fun newCodeAndDeletingAskFirst() {
        model.controller.newSyncCode()
        val old = model.controller.syncCode
        show(Screen.SYNC)
        compose.onNodeWithText(str(R.string.sync_lost)).performScrollTo().performClick()
        compose.onNodeWithText(str(R.string.sync_new_title)).assertIsDisplayed()
        compose.onNodeWithText(str(R.string.cancel)).performClick()
        compose.waitForIdle()
        assertEquals(old, model.controller.syncCode)
        compose.onNodeWithText(str(R.string.sync_lost)).performScrollTo().performClick()
        compose.onNodeWithText(str(R.string.sync_new)).performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription(str(R.string.back)).performClick()   // “Add device” opens with the new code
        compose.waitForIdle()
        assertTrue(model.controller.syncCode != null && model.controller.syncCode != old)
        compose.onNodeWithText(str(R.string.sync_del)).performScrollTo().performClick()
        compose.onNodeWithText(str(R.string.sync_del_title)).assertIsDisplayed()
        compose.onNodeWithText(str(R.string.delete)).performClick()
        compose.waitForIdle()
        assertEquals(null, model.controller.syncCode)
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
            settings.update { it.copy(tile = tile, variants = if (style == null) emptyMap() else mapOf(tile to style), theme = mode) }
            compose.onNodeWithTag("tab-start").performClick()
            compose.waitForIdle()
            compose.onNodeWithText(str(R.string.done_btn), ignoreCase = true).assertIsDisplayed()
            shot("14-focus-$tile")
            compose.onNodeWithTag("tab-board").performClick()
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

    @Test
    fun theLookOfATheme() {
        seed()
        show()
        compose.onNodeWithTag("tab-settings").performClick()
        compose.onNodeWithText(str(R.string.appearance)).performScrollTo().performClick()
        shot("40-appearance")
        compose.onNodeWithTag("wallpaper").performScrollTo().performClick()
        for (w in Wallpaper.entries) {
            compose.onNodeWithTag("wallpaper-" + w.key).performScrollTo().performClick()
            assertEquals(w.key, model.looks.wallpaper())
        }
        compose.onNodeWithText(str(R.string.strong)).performScrollTo().performClick()
        assertEquals(140, model.prefs.value.wallpaperStrength)
        shot("41-wallpapers")
        compose.onNodeWithContentDescription(str(R.string.back)).performClick()
        compose.onNodeWithTag("font").performScrollTo().performClick()
        for (f in FONT_CHOICES + EASY_FONTS) {
            compose.onNodeWithTag("font-$f").performScrollTo().performClick()
            assertEquals(f, model.looks.font())
        }
        shot("42-fonts")
        compose.onNodeWithTag("tab-start").performClick()
        compose.waitForIdle()
        shot("43-start-wallpaper-opendyslexic")
    }

    @Test
    fun theThemeStore() {
        show(Screen.APPEARANCE)
        compose.onNodeWithTag("theme-flieder").assertDoesNotExist()
        compose.onNodeWithTag("themeStore").performScrollTo().performClick()
        full("46-theme-store")
        compose.onNodeWithTag("try-flieder").performScrollTo().performClick()
        full("47-try-theme")
        compose.onNodeWithTag("tryBack").performScrollTo().performClick()
        assertEquals("papier", model.prefs.value.tile)
        assertTrue(model.prefs.value.added.isEmpty())
        compose.onNodeWithTag("try-flieder").performScrollTo().performClick()
        compose.onNodeWithTag("tryAdd").performScrollTo().performClick()
        assertEquals("flieder", model.prefs.value.tile)
        compose.onNodeWithTag("get-nord").performScrollTo().performClick()
        assertEquals(setOf("flieder", "nord"), model.prefs.value.added)
        compose.onNodeWithTag("get-nord").performScrollTo().performClick()
        assertEquals("papier", model.prefs.value.tile)
        compose.onNodeWithContentDescription(str(R.string.back)).performClick()
        compose.onNodeWithTag("theme-flieder").assertExists()
        compose.onNodeWithTag("theme-nord").assertDoesNotExist()
    }

    @Test
    fun aThemeOfOnesOwn() {
        show(Screen.APPEARANCE)
        compose.onNodeWithTag("newTheme").performScrollTo().performClick()
        val id = model.prefs.value.tile
        assertEquals(id, model.looks.own()?.id)
        compose.onNodeWithTag("editTheme").performScrollTo().performClick()
        compose.onNodeWithTag("themeName").performTextReplacement("Sea")
        compose.onNodeWithTag("background-papier").performScrollTo().performClick()
        compose.onNodeWithTag("hex").performTextReplacement("#123456")
        full("44-color")
        compose.onNodeWithText(str(R.string.ok)).performClick()
        compose.waitForIdle()
        assertEquals("Sea", model.looks.own()?.name)
        assertEquals(mapOf("papier" to "#123456"), model.looks.own()?.backgrounds)
        shot("45-own-theme")
        compose.onNodeWithText(str(R.string.theme_delete)).performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("papier", model.prefs.value.tile)
        assertTrue(model.looks.themes.isEmpty())
        compose.onNodeWithText(str(R.string.undo)).performClick()
        compose.waitForIdle()
        assertEquals("Sea", model.looks.own()?.name)
    }

    @Test
    fun anyAccentColour() {
        show(Screen.APPEARANCE)
        compose.onNodeWithContentDescription(str(R.string.other_color)).performScrollTo().performClick()
        compose.onNodeWithTag("hex").performTextReplacement("#2F8f46")
        compose.onNodeWithText(str(R.string.ok)).performClick()
        compose.waitForIdle()
        assertEquals("#2f8f46", model.prefs.value.accents["papier"])
        compose.onNodeWithContentDescription(str(R.string.from_theme)).performScrollTo().performClick()
        assertTrue(model.prefs.value.accents.isEmpty())
    }

    @Test
    fun startToTheLeftWithShapes() {
        seed()
        settings.update { it.copy(alignLeft = true, shapes = true, emoji = true, buttonScale = 160, timerOn = true, timerScale = 140, looks = mapOf("papier" to LookChoice(wallpaper = "berge"))) }
        model.dispatch(Action.SetIcon("Write the project proposal", "house"))
        show()
        compose.onNodeWithText("Write the project proposal").assertIsDisplayed()
        shot("46-start-left")
    }

    @Test
    fun theWayOfANewPerson() {
        settings.update { Prefs.NEW_USER.copy(theme = ThemeChoice.LIGHT) }
        show()
        shot("50-welcome")
        compose.onNodeWithTag("welcomeGo").performClick()
        compose.waitForIdle()
        assertTrue(model.prefs.value.welcomed)
        compose.onNodeWithTag("newTaskText").performTextInput("Water the plants")
        compose.onNodeWithText(str(R.string.add)).performClick()
        compose.waitForIdle()
        // Changing to the full mode explains it once
        compose.onNodeWithTag("tab-settings").performClick()
        compose.onNodeWithText(str(R.string.mode_focus)).performClick()
        compose.waitForIdle()
        full("51-focus-intro")
        compose.onNodeWithTag("introGo").performClick()
        compose.waitForIdle()
        assertTrue(model.prefs.value.focusExplained)
        shot("52-tour")
        compose.onNodeWithTag("tourGo").performClick()
        compose.waitForIdle()
        assertEquals("Water the plants", model.state.value.focus)
        compose.onNodeWithText(str(R.string.tour_board)).assertIsDisplayed()
        compose.onNodeWithTag("tourGo").performClick()
        compose.waitForIdle()
        assertEquals(Prefs.TOUR_OVER, model.prefs.value.tour)
    }

    @Test
    fun theWidget() {
        seed()
        model.dispatch(Action.SetIcon("Write the project proposal", "house"))
        settings.update { it.copy(timerOn = true) }
        fun draw(name: String, width: Int, glance: Glance): android.view.View {
            val size = android.os.Bundle().apply {
                putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, width)
                putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 160)
            }
            val v = TaskWidget.views(ctx, glance, size).apply(ctx, android.widget.FrameLayout(ctx))
            fun px(dp: Int) = android.view.View.MeasureSpec.makeMeasureSpec((dp * ctx.resources.displayMetrics.density).toInt(), android.view.View.MeasureSpec.EXACTLY)
            v.measure(px(width), px(160))
            v.layout(0, 0, v.measuredWidth, v.measuredHeight)
            // Drawn by hand, as a launcher does; the view is in no window
            val picture = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888)
            v.draw(android.graphics.Canvas(picture))
            picture.captureRoboImage("build/screenshots/$name.png")
            return v
        }
        fun android.view.View.text(id: Int) = findViewById<android.widget.TextView>(id).text.toString()
        val calm = Glance.of(model.state.value, model.prefs.value)
        val v = draw("53-widget", 340, calm)
        assertEquals("Write the project proposal", v.text(R.id.widget_text))
        assertEquals("Answer Lena's email", v.text(R.id.widget_next1))
        assertEquals(android.view.View.GONE, v.findViewById<android.view.View>(R.id.widget_timer).visibility)
        // Every wallpaper can be drawn there, also with a paused timer
        for (w in Wallpaper.entries) draw("54-widget-" + w.key, 170, calm.copy(light = calm.light.copy(wallpaper = w), phase = Glance.Phase(false, 0, 750_000)))
            .let { assertEquals("12:30", it.text(R.id.widget_paused)) }
    }
}
