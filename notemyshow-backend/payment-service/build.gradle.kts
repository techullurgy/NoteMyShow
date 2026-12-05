dependencies {
    implementation(libs.spring.boot.starter.data.r2dbc)
    implementation(libs.stripe.java)
    runtimeOnly(libs.r2dbc.postgresql)
}
