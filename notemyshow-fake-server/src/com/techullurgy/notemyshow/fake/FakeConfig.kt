package com.techullurgy.notemyshow.fake

import kotlinx.datetime.TimeZone
import kotlin.time.Clock

/**
 * The real services' settings that change behaviour, with the same environment variables and defaults
 * (see notemyshow-backend/README.md). Everything else (datastores, service URLs) has no meaning here.
 */
data class FakeConfig(
    val port: Int = 8080,
    val jwtSecret: String = "local-dev-secret-local-dev-secret-0123456789",
    val issuer: String = "notemyshow",
    val adminEmails: Set<String> = emptySet(),
    val showsZone: TimeZone = TimeZone.of("Asia/Kolkata"),
    val paymentsTestMode: Boolean = true,
    val corsOrigins: String = "*",
    val seedEnabled: Boolean = true,
    // nms.auth / nms.bookings defaults
    val accessTokenMinutes: Long = 15,
    val refreshTokenDays: Long = 30,
    val otpTtlMinutes: Long = 5,
    val otpResendSeconds: Long = 30,
    val holdMinutes: Long = 8,
    val clock: Clock = Clock.System,
) {
    init {
        // Same start-up check as platform JwtKeys.
        require(jwtSecret.toByteArray().size >= 32) { "nms.security.jwt-secret must be at least 32 bytes" }
    }

    companion object {
        fun fromEnvironment(env: Map<String, String> = System.getenv()) = FakeConfig(
            port = env["SERVER_PORT"]?.toInt() ?: 8080,
            jwtSecret = env["JWT_SECRET"] ?: FakeConfig().jwtSecret,
            adminEmails = env["ADMIN_EMAILS"].orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
            showsZone = TimeZone.of(env["SHOWS_ZONE"] ?: "Asia/Kolkata"),
            paymentsTestMode = env["PAYMENTS_TEST_MODE"]?.toBooleanStrict() ?: true,
            corsOrigins = env["CORS_ORIGINS"] ?: "*",
            seedEnabled = env["NMS_SEED_ENABLED"]?.toBooleanStrict() ?: true,
        )
    }
}
