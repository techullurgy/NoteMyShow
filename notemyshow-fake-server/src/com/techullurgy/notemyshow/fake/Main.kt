package com.techullurgy.notemyshow.fake

import com.techullurgy.notemyshow.fake.http.fakeServer
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory
import kotlin.time.Duration.Companion.hours

/** One process standing in for the gateway and all eight services. */
fun main() {
    val log = LoggerFactory.getLogger("notemyshow.fake")
    val config = FakeConfig.fromEnvironment()
    val backend = FakeBackend(config)
    runBlocking { backend.seed() }
    embeddedServer(Netty, port = config.port) {
        fakeServer(backend)
        launch {
            while (true) {
                delay(6.hours)
                runCatching { backend.rollSchedule() }.onFailure { log.warn("Schedule roll failed", it) }
            }
        }
    }.start(wait = true)
}
