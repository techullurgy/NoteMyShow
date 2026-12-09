/*
 * A single-process, in-memory stand-in for the whole NoteMyShow backend (gateway + 8 services), on Ktor.
 *
 * The business rules are not re-implemented: the real backend's `domain/` packages (and the
 * framework-free DomainException) are compiled into this build as they are. Only what sits around
 * them is new: in-memory adapters for the ports, the gateway, JWT security and the HTTP layer.
 */
plugins {
    alias(libs.plugins.kotlinJvmPlugin)
    alias(libs.plugins.kotlinSerializationPlugin)
    application
}

apply(from = rootDir.resolve("../gradle/source-layout.gradle"))

group = "com.techullurgy.notemyshow"
version = "1.0.0"

val backend = rootDir.resolve("../notemyshow-backend")
val javaVersion = libs.versions.java.get().toInt()

/** The real backend's pure domain code, copied verbatim on every build. */
val backendDomain by tasks.registering(Sync::class) {
    from(backend) {
        include("*-service/src/**/domain/**/*.kt")
        include("platform/src/**/platform/error/DomainException.kt")
    }
    into(layout.buildDirectory.dir("generated/backend-domain"))
}

kotlin {
    jvmToolchain(javaVersion)
    sourceSets.main { kotlin.srcDir(backendDomain) }
}

application {
    mainClass = "com.techullurgy.notemyshow.fake.MainKt"
    applicationName = "notemyshow-fake-server"
}

dependencies {
    implementation(libs.notemyshow.common)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.cors)
    implementation(libs.ktor.server.call.logging)
    implementation(libs.java.jwt)
    implementation(libs.spring.security.crypto.standalone)
    runtimeOnly(libs.commons.logging)
    implementation(libs.logback.classic)

    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.kotlin.test.junit5)
    testImplementation(platform(libs.junit.bom))
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test { useJUnitPlatform() }

/** One runnable jar (`java -jar notemyshow-fake-server.jar`), with Netty's and logback's service files merged. */
val fatJar by tasks.registering(Jar::class) {
    archiveFileName = "notemyshow-fake-server.jar"
    manifest { attributes["Main-Class"] = application.mainClass }
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    from(sourceSets.main.map { it.output })
    from(configurations.runtimeClasspath.map { cp -> cp.map { if (it.isDirectory) it else zipTree(it) } }) {
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "META-INF/MANIFEST.MF", "META-INF/versions/*/module-info.class", "module-info.class")
    }
    // Ktor and logback find their plugins through META-INF/services: keep every provider.
    eachFile { if (path.startsWith("META-INF/services/")) duplicatesStrategy = DuplicatesStrategy.INCLUDE }
}
