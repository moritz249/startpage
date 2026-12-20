package app.mono.android

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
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
    fun languageAndNotifySurviveSaving() {
        val p = Prefs(lang = "en", notify = false)
        assertEquals(p, Prefs.fromJson(p.toJson()))
        assertEquals("", Prefs.fromJson("""{"lang":"fr"}""").lang)   // unknown language → follow the phone
        assertTrue(Prefs.fromJson("{}").notify)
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
