rootProject.name = "notemyshow-fake-server"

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
    // Same catalog as the real backend, so Kotlin, kotlinx and the JDK always match it.
    versionCatalogs {
        create("libs") {
            from(files("../notemyshow-backend/gradle/libs.versions.toml"))
        }
    }
}

// DTOs, routes, pricing, seat rules and the sample catalogue shared with the backend and the clients.
includeBuild("../notemyshow-common")
