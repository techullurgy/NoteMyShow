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

include("platform")
include("gateway-service")
include("auth-service")
include("user-service")
include("movie-service")
include("theatre-service")
include("show-service")
include("booking-service")
include("payment-service")
include("notification-service")
