// Native Android app: Jetpack Compose on the shared core (shared/), with the focus lock of the WebView shell (android/).
// See docs/native-app.md (phase 4) and androidApp/README.md.
import com.android.build.api.dsl.ApplicationBuildType

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "app.mono.android"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        // Same ID as the WebView shell, so the release build can replace it in place and the device owner stays
        applicationId = "app.mono.android"
        minSdk = 28
        targetSdk = 36
        versionCode = 100
        versionName = "2.0"
    }

    signingConfigs {
        // Like android/build.sh: signed with the local debug key, so it updates an installed shell
        getByName("debug")
        // Fixed key for "Mono Preview", committed on purpose: every alpha (CI or local) is signed the same way and installs
        // over the last one. Only for the preview package; the real app (release) keeps the local debug key of android/build.sh.
        create("preview") {
            storeFile = file("preview.keystore")
            storePassword = "android"
            keyAlias = "preview"
            keyPassword = "android"
        }
    }

    buildTypes {
        debug {
            // Installs next to the shell for trying out (no device owner there)
            applicationIdSuffix = ".preview"
            resValue("string", "app_name", "Mono Preview")
        }
        // R8: about 3 MB instead of ~40, installs quickly, and Compose runs much faster than unoptimised
        fun ApplicationBuildType.optimised() {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            optimised()
            resValue("string", "app_name", "Mono")
        }
        // What testers get (android-preview.yml): optimised like release, but next to the shell like debug
        create("preview") {
            optimised()
            signingConfig = signingConfigs.getByName("preview")
            applicationIdSuffix = ".preview"
            // CI passes -Palpha=N
            providers.gradleProperty("alpha").orNull?.let { versionNameSuffix = "-alpha$it" }
            resValue("string", "app_name", "Mono Preview")
            matchingFallbacks += "release"
        }
    }

    buildFeatures {
        compose = true
        resValues = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    packaging {
        resources.excludes += setOf("META-INF/INDEX.LIST", "META-INF/io.netty.versions.properties", "META-INF/*.kotlin_module")
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.coroutines.core)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.core.ktx)
    implementation(libs.zxing.core)
    implementation(libs.zxing.embedded)

    testImplementation(libs.junit)
    testImplementation(kotlin("test"))
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.androidx.test.junit)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.coroutines.test)
    debugImplementation(libs.compose.ui.test.manifest)
}

// Each alpha gets a higher versionCode (100 + N), so Android treats it as an update and never as a downgrade
androidComponents {
    onVariants(selector().withBuildType("preview")) { variant ->
        val alpha = providers.gradleProperty("alpha").orNull?.toIntOrNull() ?: return@onVariants
        variant.outputs.forEach { it.versionCode.set(100 + alpha) }
    }
}

tasks.withType<Test>().configureEach {
    systemProperty("roborazzi.test.record", "true")
    systemProperty("roborazzi.output.dir", layout.buildDirectory.dir("screenshots").get().asFile.absolutePath)
}
