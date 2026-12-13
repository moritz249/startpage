// Native Android app: Jetpack Compose on the shared core (shared/), with the focus lock of the WebView shell (android/).
// See docs/native-app.md (phase 4) and androidApp/README.md.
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
    }

    buildTypes {
        debug {
            // Installs next to the shell for trying out (no device owner there)
            applicationIdSuffix = ".preview"
            // CI passes -Palpha=N for the published preview (android-preview.yml)
            providers.gradleProperty("alpha").orNull?.let { versionNameSuffix = "-alpha$it" }
            resValue("string", "app_name", "Mono Preview")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            resValue("string", "app_name", "Mono")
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

tasks.withType<Test>().configureEach {
    systemProperty("roborazzi.test.record", "true")
    systemProperty("roborazzi.output.dir", layout.buildDirectory.dir("screenshots").get().asFile.absolutePath)
}
