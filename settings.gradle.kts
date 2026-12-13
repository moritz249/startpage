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
include(":androidApp")
