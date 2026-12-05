import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

/**
 * Shared contract between the Spring Boot backend and the Compose Multiplatform clients.
 *
 * Consumed through Gradle composite builds (`includeBuild("../notemyshow-common")`)
 * as `com.techullurgy.notemyshow:notemyshow-common`.
 *
 * No Android target on purpose: Android consumers resolve the `jvm` variant, which keeps
 * the backend build free from the Android Gradle Plugin and SDK.
 */
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlin.serialization)
}

group = "com.techullurgy.notemyshow"
version = "1.0.0"

kotlin {
    jvmToolchain(21)

    jvm()
    iosArm64()
    iosSimulatorArm64()
    js { browser() }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser() }

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.serialization.json)
            api(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
