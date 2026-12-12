rootProject.name = "notemyshow-backend"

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

// DTOs, routes and seat rules shared with the Compose Multiplatform clients.
includeBuild("../notemyshow-common")

// Every module is included unless a git-ignored settings.local.properties narrows the selection
// (see ../gradle/local-modules.settings.gradle.kts and the "Building part of the backend" README section).
val services = listOf(
    "gateway-service", "auth-service", "user-service", "movie-service", "theatre-service",
    "show-service", "booking-service", "payment-service", "notification-service",
)
extra["selectableModules"] = listOf("platform") + services
// The root build script gives every service except the gateway a dependency on :platform.
extra["implicitModuleDependencies"] = services.filter { it != "gateway-service" }.associateWith { listOf("platform") }
apply(from = "../gradle/local-modules.settings.gradle.kts")
