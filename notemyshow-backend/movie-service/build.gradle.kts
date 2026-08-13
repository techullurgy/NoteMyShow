plugins {
	alias(libs.plugins.kotlinJvmPlugin)
	alias(libs.plugins.springPlugin)
	alias(libs.plugins.springBootPlugin)
	alias(libs.plugins.springDependencyManagementPlugin)
	alias(libs.plugins.kotlinSerializationPlugin)
	alias(libs.plugins.springJpaPlugin)
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

dependencies {
	implementation(project(":common"))
	implementation(libs.spring.boot.starter.webmvc)
	implementation(libs.spring.boot.starter.security)
	implementation(libs.spring.boot.starter.oauth2.resource.server)
	implementation(libs.spring.boot.starter.data.jpa)
	implementation(libs.spring.boot.starter.cache)
	implementation(libs.caffeine)
	implementation(libs.spring.boot.starter.kotlinx.serialization.json)
	implementation(libs.kotlinx.serialization.json)
	implementation(libs.kotlin.reflect)
	testImplementation(libs.spring.boot.starter.test)
	testImplementation(libs.spring.boot.starter.webmvc.test)
	testImplementation(libs.kotlin.test.junit5)
	testImplementation(libs.junit.platform.launcher)
	testRuntimeOnly("com.h2database:h2")
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict")
	}
}

tasks.withType<Test> {
	useJUnitPlatform()
}
