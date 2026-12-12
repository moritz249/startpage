// Mono: Gradle build for the native core (shared/). The web app, extensions and the existing app shells don't use Gradle.
rootProject.name = "mono"

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

include(":shared")
