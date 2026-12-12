rootProject.name = "NoteMyShow"

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/app.versions.toml"))
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// Every module is included unless a git-ignored settings.local.properties narrows the selection
// (see ../gradle/local-modules.settings.gradle.kts and the "Building part of the project" README section).
extra["selectableModules"] = listOf("androidApp", "desktopApp", "shared", "webApp")
apply(from = "../gradle/local-modules.settings.gradle.kts")

// Shared client/server contract (DTOs, seat layout wire format, API routes)
includeBuild("../notemyshow-common")