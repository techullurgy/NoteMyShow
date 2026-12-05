package com.techullurgy.notemyshow.auth.data

import com.techullurgy.notemyshow.auth.domain.AccessTokenIssuer
import com.techullurgy.notemyshow.auth.domain.OtpSender
import com.techullurgy.notemyshow.auth.domain.PasswordHasher
import com.techullurgy.notemyshow.auth.domain.ProfileDirectory
import com.techullurgy.notemyshow.auth.domain.SecretGenerator
import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.CreateUserCommand
import com.techullurgy.notemyshow.common.dto.MarkVerifiedCommand
import com.techullurgy.notemyshow.common.dto.NotificationCommand
import com.techullurgy.notemyshow.common.dto.NotificationTemplate
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.platform.client.InternalClient
import com.techullurgy.notemyshow.platform.security.JwtKeys
import com.techullurgy.notemyshow.platform.security.ROLES_CLAIM
import com.nimbusds.jose.jwk.source.ImmutableSecret
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.toJavaInstant

class RemoteProfileDirectory(private val users: InternalClient) : ProfileDirectory {
    override suspend fun create(name: String, email: String, phone: String): UserProfileDto =
        users.post(ApiRoutes.Internal.USERS, CreateUserCommand(name, email, phone))
    override suspend fun get(userId: String): UserProfileDto = users.get(ApiRoutes.Internal.userById(userId))
    override suspend fun markVerified(userId: String, channel: OtpChannel): UserProfileDto =
        users.post(ApiRoutes.Internal.userVerified(userId), MarkVerifiedCommand(channel))
}

class RemoteOtpSender(private val notifications: InternalClient, private val ttlMinutes: Long) : OtpSender {
    override suspend fun send(channel: OtpChannel, destination: String, code: String, userId: String) =
        notifications.postWithoutResult(
            ApiRoutes.Internal.NOTIFICATIONS,
            NotificationCommand(channel, destination, NotificationTemplate.OTP_CODE, mapOf("code" to code, "minutes" to "$ttlMinutes"), userId),
        )
}

class BCryptPasswordHasher : PasswordHasher {
    private val encoder = BCryptPasswordEncoder(12)
    override fun hash(raw: String): String = requireNotNull(encoder.encode(raw))
    override fun matches(raw: String, hash: String): Boolean = encoder.matches(raw, hash)
}

class SecureSecretGenerator : SecretGenerator {
    private val random = SecureRandom()
    override fun numericCode(length: Int) = (1..length).joinToString("") { random.nextInt(10).toString() }
    override fun token(): String = ByteArray(32).also(random::nextBytes).let { Base64.getUrlEncoder().withoutPadding().encodeToString(it) }
    override fun id(): String = UUID.randomUUID().toString()
    override fun digest(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
}

/** HS256 tokens every service verifies with the shared secret (see platform security). */
class JwtAccessTokenIssuer(secret: String, private val issuer: String, private val ttl: Duration, private val clock: Clock) : AccessTokenIssuer {
    private val encoder = NimbusJwtEncoder(ImmutableSecret(JwtKeys.hmac(secret)))

    override fun issue(profile: UserProfileDto, roles: Set<String>): Pair<String, Duration> {
        val now = clock.now()
        val claims = JwtClaimsSet.builder()
            .issuer(issuer)
            .subject(profile.id)
            .issuedAt(now.toJavaInstant())
            .expiresAt((now + ttl).toJavaInstant())
            .claim("email", profile.email)
            .claim(ROLES_CLAIM, roles.toList())
            .build()
        val header = JwsHeader.with(MacAlgorithm.HS256).build()
        return encoder.encode(JwtEncoderParameters.from(header, claims)).tokenValue to ttl
    }
}
