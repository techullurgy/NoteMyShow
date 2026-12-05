dependencies {
    implementation(libs.spring.boot.starter.data.r2dbc)
    implementation(libs.spring.boot.starter.data.redis.reactive)
    runtimeOnly(libs.r2dbc.postgresql)
}
