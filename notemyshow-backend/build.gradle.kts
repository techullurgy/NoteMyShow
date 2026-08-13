plugins {
	alias(libs.plugins.kotlinJvmPlugin) apply false
	alias(libs.plugins.springPlugin) apply false
	alias(libs.plugins.springBootPlugin) apply false
	alias(libs.plugins.springDependencyManagementPlugin) apply false
	alias(libs.plugins.kotlinSerializationPlugin) apply false
	alias(libs.plugins.springJpaPlugin) apply false
}

allprojects {
	group = "com.techullurgy"
	version = "0.0.1"

	repositories {
		mavenCentral()
	}
}
