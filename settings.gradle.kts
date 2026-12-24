// Mono: Gradle build for the native core (shared/) and the native Android app (androidApp/).
// The web app, the extensions and the existing app shells (android/, windows/) don't use Gradle.
rootProject.name = "mono"

pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

include(":shared")

// Xcode passes -Pmono.android=false: the iPhone app needs neither the Android app nor an Android SDK
if (providers.gradleProperty("mono.android").orNull != "false") include(":androidApp")
