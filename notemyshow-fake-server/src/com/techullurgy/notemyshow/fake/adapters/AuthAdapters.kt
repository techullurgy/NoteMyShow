package com.techullurgy.notemyshow.fake.adapters

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.techullurgy.notemyshow.auth.domain.AccessTokenIssuer
import com.techullurgy.notemyshow.auth.domain.PasswordHasher
import com.techullurgy.notemyshow.auth.domain.SecretGenerator
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.Date
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Duration

/** The same encoder and strength as auth-service, so hashes are interchangeable with it. */
class BCryptPasswordHasher : PasswordHasher {
    private val encoder = BCryptPasswordEncoder(12)
    override fun hash(raw: String): String = requireNotNull(encoder.encode(raw))
    override fun matches(raw: String, hash: String): Boolean = encoder.matches(raw, hash)
}

/** Copy of auth-service's SecureSecretGenerator. */
class SecureSecretGenerator : SecretGenerator {
    private val random = SecureRandom()
    override fun numericCode(length: Int) = (1..length).joinToString("") { random.nextInt(10).toString() }
    override fun token(): String = ByteArray(32).also(random::nextBytes).let { Base64.getUrlEncoder().withoutPadding().encodeToString(it) }
    override fun id(): String = UUID.randomUUID().toString()
    override fun digest(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
}

const val ROLES_CLAIM = "roles"
const val ADMIN_ROLE = "ADMIN"

/**
 * HS256 access tokens with auth-service's claims (iss, sub, iat, exp, email, roles). Signed with the
 * shared secret, they are accepted by the real services too, and the fake accepts theirs.
 */
class JwtAccessTokenIssuer(secret: String, private val issuer: String, private val ttl: Duration, private val clock: Clock) : AccessTokenIssuer {
    private val algorithm = Algorithm.HMAC256(secret.toByteArray())

    override fun issue(profile: UserProfileDto, roles: Set<String>): Pair<String, Duration> {
        val now = clock.now()
        val token = JWT.create()
            .withHeader(mapOf("typ" to null))
            .withIssuer(issuer)
            .withSubject(profile.id)
            .withIssuedAt(Date(now.toEpochMilliseconds()))
            .withExpiresAt(Date((now + ttl).toEpochMilliseconds()))
            .withClaim("email", profile.email)
            .withClaim(ROLES_CLAIM, roles.toList())
            .sign(algorithm)
        return token to ttl
    }
}
