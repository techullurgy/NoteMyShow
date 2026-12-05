/** Cross-cutting backend library: security, AOP, errors, JSON codecs and the internal HTTP client. */
dependencies {
    api(libs.spring.boot.starter.webflux) {
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-jackson")
    }
    api(libs.spring.boot.starter.webclient) {
        exclude(group = "org.springframework.boot", module = "spring-boot-starter-jackson")
    }
    api(libs.spring.boot.starter.kotlinx.serialization.json)
    api(libs.spring.boot.starter.security)
    api(libs.spring.boot.starter.oauth2.resource.server)
    api(libs.spring.boot.starter.aspectj)
    api(libs.spring.boot.starter.actuator)
    api(libs.notemyshow.common)
    testImplementation(libs.spring.boot.starter.test)
}
