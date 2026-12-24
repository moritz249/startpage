// Mono core: model, board rules, focus timer, sync (format, encryption, merge), storage.
// Shared by the iPhone app (framework "MonoCore", see src/iosMain/kotlin/mono/ios) and the native Android app. See docs/native-app.md.
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "MonoCore"
            isStatic = true
        }
    }

    compilerOptions {
        optIn.add("kotlin.io.encoding.ExperimentalEncodingApi")
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.coroutines.core)
            api(libs.serialization.json)
            api(libs.ktor.client.core)   // HttpSyncApi takes an HttpClient
            implementation(libs.cryptography.core)
            implementation(libs.cryptography.provider.optimal)
            implementation(libs.kotlinx.io.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.cio)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
    }
}

// The JVM tests read the shared test vectors from docs/ (generated from the web app)
tasks.withType<Test>().configureEach {
    systemProperty("mono.testdata", rootProject.file("docs/sync-testdata.json").absolutePath)
}

// The same test vectors in the iPhone simulator (only on a Mac)
tasks.withType<org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest>().configureEach {
    environment("SIMCTL_CHILD_MONO_TESTDATA", rootProject.file("docs/sync-testdata.json").absolutePath)
}

// Command-line sync check against a worker: ./gradlew :shared:syncTool --args="show <code>" (see SyncTool.kt)
tasks.register<JavaExec>("syncTool") {
    group = "application"
    description = "Syncs with the web app through the core, like a new device (use a test worker)."
    val main = kotlin.jvm().compilations.getByName("main")
    classpath = files(main.output.allOutputs, main.runtimeDependencyFiles)
    mainClass.set("mono.tools.SyncToolKt")
    jvmArgs("-Dslf4j.provider=org.slf4j.helpers.NOP_FallbackServiceProvider", "-Dstdout.encoding=UTF-8")
}
