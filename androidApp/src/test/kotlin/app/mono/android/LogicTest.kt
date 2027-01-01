package app.mono.android

import app.mono.android.ui.IconMode
import app.mono.android.ui.Look
import app.mono.android.ui.BASE_TILES
import app.mono.android.ui.STORE_TILES
import app.mono.android.ui.THEMES
import app.mono.android.ui.TILES
import app.mono.android.ui.TourStep
import app.mono.android.ui.Wallpaper
import app.mono.android.ui.changed
import app.mono.android.ui.hex
import app.mono.android.ui.pattern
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
        for (p in listOf(Prefs.NEW_USER, Prefs(lang = "en", notesOff = setOf(Note.DUE), sound = false, iconsOff = true, runScale = 150, noteFolded = true, tile = "bauhaus", variants = mapOf("bauhaus" to "stijl"), looks = mapOf("nord" to LookChoice(ThemeChoice.DARK, "berge", "Lexend"), "kiosk" to LookChoice()), accents = mapOf("nord" to "#ff6b57"), sameLook = false, wallpaperSpeed = 350, buttonScale = 140, alignLeft = true, emoji = true))) assertEquals(p, Prefs.fromJson(p.toJson()))
        assertEquals("", Prefs.fromJson("""{"lang":"fr"}""").lang)   // unknown language → follow the phone
        // From Alpha 7: board and focus stay, and the one switch for notifications becomes two
        val old = Prefs.fromJson("""{"notify":false,"timerOn":true}""")
        assertFalse(old.simple)
        assertTrue(old.routinesOn)
        assertEquals(setOf(Note.FOCUS, Note.BREAK), old.notesOff)
        assertEquals(emptySet(), Prefs.fromJson("{}").notesOff)
    }

    @Test
    fun themesFromTheStoreStayOnceTheyWereUsed() {
        assertEquals(TILES.keys, (BASE_TILES + STORE_TILES).toSet())
        assertEquals(TILES.size, BASE_TILES.size + STORE_TILES.size)
        // From before the store: adjusted themes and the chosen one
        val old = Prefs.fromJson("""{"tile":"taktik","looks":{"nord":{"mode":"dark"},"kiosk":{"mode":"dark"}},"accents":{"fliederDunkel":"#ff6b57"}}""").withChosen()
        assertEquals(setOf("nord", "flieder", "taktik"), old.added)
        assertEquals(setOf("revue"), Prefs.fromJson("""{"added":["revue","papier","gone"],"looks":{"nord":{}}}""").added)
        val settings = DeviceSettings(ctx)
        settings.update { it.copy(tile = "signal") }
        settings.update { it.copy(tile = "papier") }
        assertEquals(setOf("signal"), settings.prefs.value.added)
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
            assertEquals(mapOf("bauhaus" to "stijl"), it.variants)
            assertEquals("stijlDunkel", Look.of(it, emptyList()).run { tokens(mode == ThemeChoice.DARK) }.id)
        }
        // A custom theme counts as its base; no own choice → the shared default (lookBase)
        look("""{"theme":"c1","custom":[{"id":"c1","base":"taktik","look":{},"accents":{"taktikHell":"#2457E6"}}],"lookBase":{"mode":"light","font":"Syne"}}""").let {
            assertEquals("taktik", it.tile)
            assertEquals(LookChoice(ThemeChoice.LIGHT, null, "Syne"), it.looks["taktik"])
            assertEquals(mapOf("taktikHell" to "#2457e6"), it.accents)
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

    @Test
    fun theStyleOfAlpha7IsKept() {
        val p = Prefs.fromJson("""{"theme":"DARK","tile":"bauhaus","style":"quadrat"}""")
        assertEquals(mapOf("bauhaus" to "quadrat"), p.variants)
        assertEquals("quadratDunkel", Look.of(p, emptyList()).dark.id)
        assertEquals(ThemeChoice.DARK, Look.of(p, emptyList()).mode)
    }

    @Test
    fun ownColoursStayReadable() {
        for (bg in listOf("#ffffff", "#101820", "#2f5fd0", "#e6c229", "#777777")) for (id in listOf("papier", "nord", "taktik")) {
            val h = Hex.of(bg)!!
            val t = THEMES.getValue(id).changed(Hex.of("#d63a83"), h)
            assertTrue(t.fg.hex().contrast(h) >= 4.4, "$id on $bg")
            assertTrue(t.muted.hex().contrast(h) >= 4.4, "$id, quiet on $bg")
            assertTrue(t.stepFg.hex().contrast(t.step.hex()) >= 4.4)
            assertEquals(h, t.bg.hex())
        }
        assertEquals("#0a0b0c", Hex(10, 11, 12).text)
        assertNull(Hex.of("#12345"))
    }

    @Test
    fun aThemeKnowsWhatWasChosenForIt() {
        val t = Look.of(Prefs.NEW_USER, emptyList()).light
        assertEquals(Wallpaper.WELLEN, t.wallpaper)
        assertEquals("#2f5fd0", t.step.hex().text)
        assertEquals(t.step, t.pattern)
        val easy = Look.of(Prefs(tile = "nord", looks = mapOf("nord" to LookChoice(font = "Atkinson")), iconsOff = true), emptyList())
        assertTrue(easy.light.easyFont && easy.dark.easyFont)
        assertEquals(IconMode.OFF, easy.light.icons)
        assertEquals("papier", Look.of(Prefs(tile = "gone"), emptyList()).id)
    }

    @Test
    fun whatIsSeenOutsideTheApp() {
        val s = mono.model.MonoState(now = listOf("A", "B"), backlog = listOf("C", "D", "E"), later = listOf("Z"))
        val g = Glance.of(s, Prefs())
        assertEquals("A", g.task)
        assertEquals(listOf("B", "C", "D"), g.next)
        assertEquals(5, g.open)
        assertNull(g.phase)
        assertEquals(6, Glance.of(s, Prefs(simple = true)).open)
        val paused = s.copy(timer = s.timer.copy(left = 60_000))
        assertEquals(Glance.Phase(false, 0, 60_000), Glance.of(paused, Prefs()).phase)
        assertNull(Glance.of(paused, Prefs(timerOn = false)).phase)
        assertEquals("papierDunkel", Glance.of(s, Prefs(theme = ThemeChoice.DARK)).light.id)
    }

    @Test
    fun theTourFollowsTheTasks() {
        val p = Prefs.NEW_USER.copy(simple = false)
        val empty = mono.model.MonoState()
        assertEquals(TourStep.ADD, TourStep.of(p, empty))
        assertEquals(TourStep.PULL, TourStep.of(p, empty.copy(backlog = listOf("A"))))
        assertEquals(TourStep.BOARD, TourStep.of(p, empty.copy(now = listOf("A"))))
        assertNull(TourStep.of(p.copy(simple = true), empty))
        assertNull(TourStep.of(Prefs(), empty))
    }
}
