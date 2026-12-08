import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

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

apply(from = rootDir.resolve("../gradle/source-layout.gradle"))

group = "com.techullurgy.notemyshow"
version = "1.0.0"

kotlin {
    // Target a bytecode level rather than a toolchain, so any JDK >= jvmTarget builds it
    // (the backend images carry only a newer JDK). Android consumes this jvm variant.
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.fromTarget(libs.versions.jvmTarget.get())) }
    }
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

// Keep any Java compilation of the jvm target on the same level as the Kotlin bytecode.
tasks.withType<JavaCompile>().configureEach {
    options.release.set(libs.versions.jvmTarget.get().toInt())
}
