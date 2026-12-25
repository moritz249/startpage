package mono

import java.io.File

actual fun syncTestData(): String = File(System.getProperty("mono.testdata") ?: "../docs/sync-testdata.json").readText()
