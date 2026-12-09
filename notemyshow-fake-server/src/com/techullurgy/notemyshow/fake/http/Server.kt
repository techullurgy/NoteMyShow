package com.techullurgy.notemyshow.fake.http

import com.techullurgy.notemyshow.fake.FakeBackend
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.request.path
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import org.slf4j.event.Level

/** The gateway's CORS rules, then every request through [Gateway]. */
fun Application.fakeServer(backend: FakeBackend) {
    val gateway = Gateway(backend.services(), TokenVerifier(backend.config.jwtSecret, backend.config.issuer))
    install(CallLogging) {
        level = Level.INFO
        filter { it.request.path() != "/actuator/health" }
    }
    install(CORS) {
        // Spring's allowed-origin-patterns: comma separated, `*` matches anything (ports included).
        val patterns = backend.config.corsOrigins.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            .map { p -> Regex(p.split("*").joinToString(".*") { Regex.escape(it) }, RegexOption.IGNORE_CASE) }
        allowOrigins { origin -> patterns.any { it.matches(origin) } }
        listOf(HttpMethod.Get, HttpMethod.Post, HttpMethod.Put, HttpMethod.Patch, HttpMethod.Delete, HttpMethod.Options).forEach(::allowMethod)
        allowHeaders { true }
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowNonSimpleContentTypes = true
    }
    routing {
        route("{...}") { handle { gateway.handle(call) } }
    }
}
