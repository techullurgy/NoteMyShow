plugins {
	alias(libs.plugins.kotlinJvmPlugin)
	alias(libs.plugins.kotlinSerializationPlugin)
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

dependencies {
	implementation(libs.kotlinx.serialization.json)
	testImplementation(libs.kotlin.test.junit5)
	testImplementation(libs.junit.platform.launcher)
}

tasks.withType<Test> {
	useJUnitPlatform()
}
