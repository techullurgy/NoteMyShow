package com.techullurgy.notemyshow.fake.http

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException
import com.techullurgy.notemyshow.common.api.ApiError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall

/**
 * The platform's resource-server rules, per service:
 * - a request that carries a bearer token is authenticated even on a public path, so a bad or expired
 *   token is a 401 everywhere (that is what makes clients refresh);
 * - public paths (optionally per method) are open, everything else needs a token.
 */
class TokenVerifier(secret: String, issuer: String) {
    private val verifier = JWT.require(Algorithm.HMAC256(secret.toByteArray()))
        .withIssuer(issuer)
        .acceptLeeway(60) // Spring's JwtTimestampValidator default clock skew
        .ignoreIssuedAt()
        .build()

    fun authenticate(call: ApplicationCall): Principal? {
        val header = call.request.headers[HttpHeaders.Authorization] ?: return null
        if (!header.startsWith("bearer", ignoreCase = true)) return null
        val token = BEARER.matchEntire(header)?.groupValues?.get(1) ?: throw unauthorized()
        return try {
            val jwt = verifier.verify(token)
            Principal(jwt.subject, jwt.getClaim("email").asString(), jwt.getClaim("roles").asList(String::class.java).orEmpty())
        } catch (_: JWTVerificationException) {
            throw unauthorized()
        }
    }

    private companion object {
        /** Spring's ServerBearerTokenAuthenticationConverter pattern. */
        val BEARER = Regex("^Bearer ([a-zA-Z0-9-._~+/]+=*)$", RegexOption.IGNORE_CASE)
    }
}

fun unauthorized() = HttpFailure(HttpStatusCode.Unauthorized, ApiError(ApiError.UNAUTHORIZED, "Unauthorized"))

/** A `nms.security.public-paths` entry: a method and a pattern, or a bare pattern for every method. */
class PublicPath(private val method: HttpMethod?, private val pattern: PathPattern) {
    fun permits(method: HttpMethod, path: List<String>) = (this.method == null || this.method == method) && pattern.matches(path)

    companion object {
        fun parse(entry: String): PublicPath {
            val parts = entry.trim().split(Regex("\\s+"), limit = 2)
            return if (parts.size == 2) PublicPath(HttpMethod.parse(parts[0].uppercase()), PathPattern(parts[1]))
            else PublicPath(null, PathPattern(parts[0]))
        }
    }
}

/**
 * A subset of Spring's PathPattern: literal segments, `*` (one segment), `**` (rest, zero or more
 * segments, last only) and `{name}` (one non-empty segment, captured).
 */
class PathPattern(val pattern: String) {
    private val segments = split(pattern)
    val variableCount = segments.count { it.startsWith("{") }

    fun matches(path: List<String>): Boolean = capture(path) != null

    fun capture(path: List<String>): Map<String, String>? {
        val vars = mutableMapOf<String, String>()
        segments.forEachIndexed { i, seg ->
            if (seg == "**") return vars
            val actual = path.getOrNull(i) ?: return null
            when {
                seg == "*" -> Unit
                seg.startsWith("{") -> if (actual.isEmpty()) return null else vars[seg.trim('{', '}')] = actual
                seg != actual -> return null
            }
        }
        return if (path.size == segments.size) vars else null
    }

    companion object {
        fun split(path: String): List<String> = path.removePrefix("/").split("/")
    }
}
