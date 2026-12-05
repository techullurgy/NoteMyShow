import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

plugins {
    alias(libs.plugins.kotlinJvmPlugin) apply false
    alias(libs.plugins.springPlugin) apply false
    alias(libs.plugins.springBootPlugin) apply false
    alias(libs.plugins.springDependencyManagementPlugin) apply false
    alias(libs.plugins.kotlinSerializationPlugin) apply false
}

val catalog = libs

/*
 * Every module is a Kotlin + Spring module. Services additionally get the Boot plugin and the
 * shared `platform` library (security, AOP, error handling, JSON, inter-service client).
 */
subprojects {
    group = "com.techullurgy.notemyshow"
    version = "1.0.0"

    apply(plugin = "org.jetbrains.kotlin.jvm")
    apply(plugin = "org.jetbrains.kotlin.plugin.spring")
    apply(plugin = "org.jetbrains.kotlin.plugin.serialization")
    apply(plugin = "io.spring.dependency-management")

    extensions.configure<KotlinJvmProjectExtension> {
        jvmToolchain(21)
        compilerOptions {
            freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
        }
    }

    extensions.configure<DependencyManagementExtension> {
        imports {
            mavenBom("org.springframework.boot:spring-boot-dependencies:${catalog.versions.springBoot.get()}") {
                // Keep kotlinx in step with the shared common build instead of Boot's defaults.
                bomProperty("kotlin-coroutines.version", catalog.versions.kotlinx.coroutines.get())
                bomProperty("kotlin-serialization.version", catalog.versions.kotlinx.serialization.get())
            }
            mavenBom("org.springframework.cloud:spring-cloud-dependencies:${catalog.versions.springCloud.get()}")
        }
    }

    dependencies {
        "implementation"(catalog.notemyshow.common)
        "implementation"(catalog.kotlin.reflect)
        "implementation"(catalog.kotlinx.coroutines.reactor)
        "implementation"(catalog.kotlinx.serialization.json)
        "testImplementation"(catalog.kotlin.test.junit5)
        "testImplementation"(catalog.kotlinx.coroutines.test)
        "testRuntimeOnly"(catalog.junit.platform.launcher)
    }

    tasks.withType<Test> { useJUnitPlatform() }

    if (name.endsWith("-service")) {
        val usesPlatform = name != "gateway-service"
        apply(plugin = "org.springframework.boot")
        dependencies {
            if (usesPlatform) "implementation"(project(":platform"))
            "testImplementation"(catalog.spring.boot.starter.test)
        }
    }
}
