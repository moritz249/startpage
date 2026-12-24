// The Android Gradle plugin is applied in androidApp/ only, so that the iPhone build (-Pmono.android=false) doesn't need it.
plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
