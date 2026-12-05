package com.techullurgy.notemyshow.platform.security

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * @property jwtSecret HMAC secret (at least 32 bytes) shared by auth-service (signs) and every service (verifies).
 * @property internalToken shared secret carried by service-to-service calls in [INTERNAL_TOKEN_HEADER].
 * @property publicPaths path patterns reachable without a user token, optionally prefixed by an HTTP method (for example "GET /api/v1/movies/{id}").
 */
@ConfigurationProperties("nms.security")
data class PlatformSecurityProperties(
    val jwtSecret: String = "change-me-change-me-change-me-change-me",
    val internalToken: String = "change-me-internal",
    val issuer: String = "notemyshow",
    val publicPaths: List<String> = emptyList(),
) {
    companion object {
        const val INTERNAL_TOKEN_HEADER = "X-Internal-Token"
    }
}
