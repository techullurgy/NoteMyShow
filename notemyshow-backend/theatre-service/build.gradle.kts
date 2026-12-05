dependencies {
    implementation(libs.spring.boot.starter.data.r2dbc)
    implementation(libs.spring.boot.starter.data.mongodb.reactive)
    runtimeOnly(libs.r2dbc.postgresql)
}
