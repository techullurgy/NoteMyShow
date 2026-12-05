package com.techullurgy.notemyshow.auth.config

import com.techullurgy.notemyshow.auth.data.BCryptPasswordHasher
import com.techullurgy.notemyshow.auth.data.JwtAccessTokenIssuer
import com.techullurgy.notemyshow.auth.data.PostgresCredentialRepository
import com.techullurgy.notemyshow.auth.data.RedisOtpChallengeStore
import com.techullurgy.notemyshow.auth.data.RedisRefreshTokenStore
import com.techullurgy.notemyshow.auth.data.RemoteOtpSender
import com.techullurgy.notemyshow.auth.data.RemoteProfileDirectory
import com.techullurgy.notemyshow.auth.data.SecureSecretGenerator
import com.techullurgy.notemyshow.auth.domain.*
import com.techullurgy.notemyshow.platform.client.InternalClientFactory
import com.techullurgy.notemyshow.platform.security.PlatformSecurityProperties
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate
import org.springframework.data.redis.core.ReactiveStringRedisTemplate
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@ConfigurationProperties("nms.auth")
data class AuthProperties(
    val accessTokenMinutes: Long = 15,
    val refreshTokenDays: Long = 30,
    val otpTtlMinutes: Long = 5,
    val otpResendSeconds: Long = 30,
    val adminEmails: Set<String> = emptySet(),
    val userServiceUrl: String = "http://localhost:8082",
    val notificationServiceUrl: String = "http://localhost:8088",
)

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AuthProperties::class)
class AuthWiring {
    @Bean fun credentialRepository(t: R2dbcEntityTemplate): CredentialRepository = PostgresCredentialRepository(t)
    @Bean fun secretGenerator(): SecretGenerator = SecureSecretGenerator()
    @Bean fun passwordHasher(): PasswordHasher = BCryptPasswordHasher()
    @Bean fun otpStore(redis: ReactiveStringRedisTemplate): OtpChallengeStore = RedisOtpChallengeStore(redis)
    @Bean fun refreshStore(redis: ReactiveStringRedisTemplate, s: SecretGenerator): RefreshTokenStore = RedisRefreshTokenStore(redis, s)
    @Bean fun profileDirectory(c: InternalClientFactory, p: AuthProperties): ProfileDirectory = RemoteProfileDirectory(c.create(p.userServiceUrl))
    @Bean fun otpSender(c: InternalClientFactory, p: AuthProperties): OtpSender =
        RemoteOtpSender(c.create(p.notificationServiceUrl), p.otpTtlMinutes)
    @Bean fun accessTokenIssuer(security: PlatformSecurityProperties, p: AuthProperties, clock: Clock): AccessTokenIssuer =
        JwtAccessTokenIssuer(security.jwtSecret, security.issuer, p.accessTokenMinutes.minutes, clock)

    @Bean fun otpChallenges(store: OtpChallengeStore, sender: OtpSender, s: SecretGenerator, p: AuthProperties, clock: Clock) =
        OtpChallenges(store, sender, s, OtpPolicy(ttl = p.otpTtlMinutes.minutes, resendCooldown = p.otpResendSeconds.seconds), clock)
    @Bean fun sessionIssuer(t: AccessTokenIssuer, r: RefreshTokenStore, s: SecretGenerator, p: AuthProperties) =
        SessionIssuer(t, r, s, p.refreshTokenDays.days)

    @Bean fun register(c: CredentialRepository, d: ProfileDirectory, h: PasswordHasher, o: OtpChallenges, p: AuthProperties) =
        RegisterUseCase(c, d, h, o, p.adminEmails.map { it.lowercase() }.toSet())
    @Bean fun login(c: CredentialRepository, d: ProfileDirectory, h: PasswordHasher, o: OtpChallenges, s: SessionIssuer) =
        LoginUseCase(c, d, h, o, s)
    @Bean fun requestOtp(c: CredentialRepository, o: OtpChallenges) = RequestOtpUseCase(c, o)
    @Bean fun verifyOtp(o: OtpChallenges, c: CredentialRepository, d: ProfileDirectory, s: SessionIssuer) = VerifyOtpUseCase(o, c, d, s)
    @Bean fun refreshSession(r: RefreshTokenStore, c: CredentialRepository, d: ProfileDirectory, s: SessionIssuer) =
        RefreshSessionUseCase(r, c, d, s)
}
