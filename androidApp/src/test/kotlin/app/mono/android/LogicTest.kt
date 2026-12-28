package app.mono.android

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.mono.android.ui.IconSet
import mono.model.Column
import mono.model.TaskColor
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class LogicTest {
    private val ctx get() = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun settingsSurviveSavingAndOldOnesKeepTheirMeaning() {
        for (p in listOf(Prefs.NEW_USER, Prefs(lang = "en", notesOff = setOf(Note.DUE), sound = false, iconsOff = true, runScale = 150, noteFolded = true))) assertEquals(p, Prefs.fromJson(p.toJson()))
        assertEquals("", Prefs.fromJson("""{"lang":"fr"}""").lang)   // unknown language → follow the phone
        // From Alpha 7: board and focus stay, and the one switch for notifications becomes two
        val old = Prefs.fromJson("""{"notify":false,"timerOn":true}""")
        assertFalse(old.simple)
        assertTrue(old.routinesOn)
        assertEquals(setOf(Note.FOCUS, Note.BREAK), old.notesOff)
        assertEquals(emptySet(), Prefs.fromJson("{}").notesOff)
    }

    @Test
    fun whoeverIsNewBeginsWithTheSimpleList() {
        assertEquals(Prefs.NEW_USER, DeviceSettings(ctx).prefs.value)
        assertTrue(Prefs.NEW_USER.simple)
    }

    @Test
    fun notesHaveListsAndFormats() {
        val lines = NoteFormat.lines("Buy\n- **milk**\n- ~~eggs~~")
        assertEquals(listOf(false, true, true), lines.map { it.isPoint })
        assertEquals("Buy milk eggs", NoteFormat.plain("Buy\n- **milk**\n- ~~eggs~~").replace(Regex("[^A-Za-z]+"), " ").trim())
        assertTrue(NoteFormat.isEmpty("- \n "))
    }

    @Test
    fun theIconsAndTemplatesOfTheWebAppAreThere() {
        assertTrue(IconSet.all.size > 100)
        assertNotNull(IconSet.vector("house"))
        assertTrue(IconSet.search("kaffee").isNotEmpty())
        val all = RoutineTemplate.all(ctx)
        assertTrue(all.any { it.famous } && all.any { !it.famous })
        for (t in all) {
            assertTrue(t.steps.isNotEmpty(), t.name)
            for (i in t.steps.mapNotNull { it.icon } + t.icon) assertTrue(IconSet.has(i), i)
        }
        assertEquals("18:00", RoutineTemplate.timeIn("ab 18 Uhr"))
        assertEquals("18:30", RoutineTemplate.timeIn("at 6:30 p.m."))
        assertNull(RoutineTemplate.timeIn("after getting up"))
    }

    @Test
    fun remindersComeForTasksAndPlannedRoutines() {
        val noon = Day.at(java.time.LocalDate.of(2026, 3, 2), "12:00")!!   // a Monday
        var s = mono.model.MonoState(backlog = listOf("Dentist", "Call", "Later"))
        s = mono.board.TaskDetails.setDue(s, "Dentist", mono.board.Due("2026-03-02", "15:00"))
        s = mono.board.TaskDetails.setDue(s, "Call", mono.board.Due("2026-03-02", "15:00"))
        s = mono.board.TaskDetails.setDue(s, "Later", mono.board.Due("2026-03-03"))   // no time: no reminder
        s = mono.routine.Routines.save(s, mono.routine.Routine("r1", "Morning", steps = listOf(mono.routine.RoutineStep("Water")), days = listOf(2), time = "07:00"), noon)
        val items = ReminderPlan.items(s, Prefs(), noon)
        assertEquals(listOf("Dentist", "Call"), items.first().titles)
        assertEquals("r1", items[1].routineId)
        assertEquals(Day.at(java.time.LocalDate.of(2026, 3, 3), "07:00"), items[1].at)
        assertEquals(1, ReminderPlan.items(s, Prefs(routinesOn = false), noon).size)
        assertTrue(ReminderPlan.items(s, Prefs(notesOff = setOf(Note.DUE, Note.ROUTINE)), noon).isEmpty())
    }

    @Test
    fun theNewestAlphaIsFoundInTheReleaseList() {
        assertEquals(5, Updates.alphaOf("2.0-alpha5"))
        assertNull(Updates.alphaOf("2.0"))
        val json = """[
          {"tag_name":"android-preview-6","draft":true,"assets":[{"name":"Mono-Preview.apk","browser_download_url":"https://x/6.apk"}]},
          {"tag_name":"android-preview-5","html_url":"https://x/r5","assets":[{"name":"Mono-Preview.apk","browser_download_url":"https://x/5.apk"}]},
          {"tag_name":"android-preview-4","assets":[{"name":"Mono-Preview.apk","browser_download_url":"https://x/4.apk"}]},
          {"tag_name":"v1.0","assets":[]}
        ]"""
        assertEquals(Updates.Available(5, "https://x/5.apk", "https://x/r5"), Updates.newest(json))
        assertNull(Updates.newest("{}"))
        val named = """[{"tag_name":"android-preview-7","assets":[{"name":"Mono-Preview.apk","browser_download_url":"https://x/p.apk"},
          {"name":"Mono-Preview-alpha7.apk","browser_download_url":"https://x/a7.apk"}]}]"""
        assertEquals("https://x/a7.apk", Updates.newest(named)?.apk)
    }

    @Test
    fun siteListsMatchTheBlocker() {
        // the UI's short codes must be exactly the blocker's groups (and the web app's SITES)
        assertEquals(BlockVpn.allIds().split(",").sorted(), SITES.map { it.first }.sorted())
        val p = Prefs(blockOff = setOf("yt", "x"), blockCustom = listOf("spiegel.de"))
        val list = p.blockList()
        assertFalse("yt" in list.split(","))
        assertTrue(BlockVpn.blocked("www.spiegel.de").not())   // not active until the VPN applies it
        val domains = BlockVpn.domains(list).toSet()
        assertTrue("spiegel.de" in domains && "reddit.com" in domains && "youtube.com" !in domains)
    }

    @Test
    fun aRunningBlockOnlyGrows() {
        assertEquals("netflix,yt", BlockVpn.merge("yt", "netflix"))
        assertEquals(BlockVpn.allIds().split(",").sorted().joinToString(","), BlockVpn.merge(null, ""))
    }

    @Test
    fun customSitesAreCleanedUp() {
        assertEquals("spiegel.de", Prefs.siteHost(" https://www.Spiegel.de/politik?x=1 "))
        assertEquals("xn--mller-kva.de", Prefs.siteHost("müller.de"))
        assertNull(Prefs.siteHost("localhost"))
        assertNull(Prefs.siteHost("192.168.0.1"))
        assertNull(Prefs.siteHost(""))
    }

    @Test
    fun lockModesWorkLikeTheWebApp() {
        val sites = Prefs().withLockMode(LockMode.SITES)
        assertEquals(LockMode.SITES, sites.lockMode)
        val device = sites.withLockMode(LockMode.DEVICE)
        assertEquals(LockMode.DEVICE, device.lockMode)
        assertEquals(LockMode.SITES, device.copy(lockArm = false).lockMode)   // after the locked round, sites again
        assertEquals(device, Prefs.fromJson(device.toJson()))
    }

    @Test
    fun theLockCanNeitherBeShortenedNorExtended() {
        val now = System.currentTimeMillis()
        assertFalse(FocusLock.lock(ctx, now + 500, now))                    // too short
        assertFalse(FocusLock.lock(ctx, now + 5 * 60 * 60_000L, now))       // longer than any focus (max 240 min)
        assertTrue(FocusLock.lock(ctx, now + 25 * 60_000L, now))
        assertFalse(FocusLock.lock(ctx, now + 5 * 60_000L, now))           // already running
        assertTrue(FocusLock.locked(ctx))
        assertEquals(now + 25 * 60_000L, FocusLock.lockedUntil.value)
        FocusLock.prefs(ctx).edit().clear().commit()
        FocusLock.refreshState(ctx)
    }

    @Test
    fun siteBlockIsExtendedNeverShortened() {
        val now = System.currentTimeMillis()
        assertTrue(FocusLock.blockSites(ctx, now + 25 * 60_000L, "yt", now))
        assertFalse(FocusLock.blockSites(ctx, now + 10 * 60_000L, "yt", now))   // shorter, same sites: nothing changes
        assertTrue(FocusLock.blockSites(ctx, now + 10 * 60_000L, "reddit", now))  // more sites, the end stays
        assertEquals(now + 25 * 60_000L, BlockVpn.blockUntil(ctx))
        assertEquals("reddit,yt", FocusLock.prefs(ctx).getString("blockSites", ""))
        FocusLock.prefs(ctx).edit().clear().commit()
    }

    @Test
    fun importTakesTheWebAppsDataOnly() {
        // what the WebView shell's localStorage holds (shortened from a real one)
        val state = """{"colors":{"Write proposal":"red","gone":"blue"},"history":[{"t":"Mail","at":1765350000000,"ms":60000}],
            "now":["Write proposal","A","B","C"],"backlog":["Taxes"],"later":[],"doneText":null,"timerOn":false,"notify":true,
            "focusMin":50,"breakMin":10,"theme":"papier","lastDay":"2026-12-12","taskScale":120,"spent":{"Write proposal":900000},
            "notes":{"Write proposal":"- Ms Müller"},"lang":"de","tour":3,"v":4,"siteBlock":true,"blockOff":["yt"],
            "blockCustom":["spiegel.de","not a site"],"lockArm":false,
            "timer":{"mode":"focus","running":true,"endsAt":1765353600000,"left":null,"task":"Write proposal","runFrom":1765352100000,"at":1765352100000}}"""
        val sync = """{"code":"0123456789abcdefghjkmnpqrs","rev":7,"last":"{}","at":1765352000000}"""
        val r = WebImport.parse(state, sync)
        val data = assertNotNull(r.data)
        val s = data.state
        assertEquals(listOf("Write proposal", "A", "B"), s.now)
        assertEquals(listOf("C", "Taxes"), s.backlog)
        assertEquals(mapOf("Write proposal" to TaskColor.RED), s.colors)   // orphan dropped
        assertEquals(1765352100000, s.timer.runFrom)                         // the running focus keeps counting
        assertEquals(50, s.focusMin)
        assertTrue(s.extras.isEmpty())                                       // no device settings in the synced data
        assertEquals(7, data.sync?.rev)
        val p = r.prefs(Prefs())
        assertEquals(listOf("spiegel.de"), p.blockCustom)
        assertEquals(LockMode.SITES, p.lockMode)
        assertFalse(p.timerOn)
        assertEquals(120, p.taskScale)
        assertEquals(Column.NOW, s.columnOf("A"))
    }

    @Test
    fun importTakesTheWebAppsLook() {
        fun look(json: String) = WebImport.parse(json, null).prefs(Prefs())
        // Bauhaus in the Stijl style, always dark
        look("""{"theme":"bauhaus","variants":{"bauhaus":"stijl"},"looks":{"bauhaus":{"mode":"dark"}},"lookBase":{"mode":"auto"}}""").let {
            assertEquals("bauhaus", it.tile)
            assertEquals("stijl", it.style)
            assertEquals(ThemeChoice.DARK, it.theme)
            assertEquals("stijlDunkel", app.mono.android.ui.resolveTheme(it.tile, it.style, dark = true).id)
        }
        // A custom theme counts as its base; no own choice → the shared default (lookBase)
        look("""{"theme":"c1","custom":[{"id":"c1","base":"taktik","look":{}}],"lookBase":{"mode":"light"}}""").let {
            assertEquals("taktik", it.tile)
            assertEquals(ThemeChoice.LIGHT, it.theme)
            assertEquals("taktikHell", app.mono.android.ui.resolveTheme(it.tile, it.style, dark = false).id)
        }
        // Unknown tile: keep what the app has
        assertEquals("papier", look("""{"theme":"glut"}""").tile)
    }

    @Test
    fun nothingToImportGivesNothing() {
        assertNull(WebImport.parse(null, null).data)
        assertNull(WebImport.parse("not json", null).data)
        assertNull(WebImport.parse("{}", """{"code":"bad"}""").data?.sync)
    }
}
