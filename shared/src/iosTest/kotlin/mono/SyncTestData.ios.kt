package mono

import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readString
import platform.Foundation.NSProcessInfo

/** The simulator can read the Mac's files; build.gradle.kts passes the path. */
actual fun syncTestData(): String {
    val path = checkNotNull(NSProcessInfo.processInfo.environment["MONO_TESTDATA"] as? String) { "MONO_TESTDATA is not set" }
    return SystemFileSystem.source(Path(path)).buffered().use { it.readString() }
}
