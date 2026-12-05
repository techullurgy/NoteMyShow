package com.techullurgy.notemyshow.platform.security

import com.techullurgy.notemyshow.common.api.ApiError
import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.platform.json.PlatformJson
import kotlinx.serialization.encodeToString
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.authorization.AuthorizationDecision
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwtValidators
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder
import org.springframework.security.web.server.SecurityWebFilterChain
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono
import java.security.MessageDigest

/**
 * One security model for every service:
 * - public paths and health checks are open,
 * - `/internal/` routes need the shared internal token (never exposed by the gateway),
 * - everything else needs a bearer JWT signed by auth-service.
 */
@Configuration(proxyBeanMethods = false)
@EnableWebFluxSecurity
@EnableConfigurationProperties(PlatformSecurityProperties::class)
class PlatformSecurityConfiguration {

    @Bean
    fun reactiveJwtDecoder(properties: PlatformSecurityProperties): ReactiveJwtDecoder =
        NimbusReactiveJwtDecoder.withSecretKey(JwtKeys.hmac(properties.jwtSecret))
            .macAlgorithm(MacAlgorithm.HS256)
            .build()
            .apply { setJwtValidator(JwtValidators.createDefaultWithIssuer(properties.issuer)) }

    @Bean
    fun securityWebFilterChain(http: ServerHttpSecurity, properties: PlatformSecurityProperties): SecurityWebFilterChain =
        http
            .csrf { it.disable() }
            .httpBasic { it.disable() }
            .formLogin { it.disable() }
            .logout { it.disable() }
            .authorizeExchange { exchanges ->
                exchanges.pathMatchers("/actuator/health/**", "/actuator/info").permitAll()
                properties.publicPaths.forEach { entry ->
                    val (method, pattern) = entry.parsePublicPath()
                    if (method == null) exchanges.pathMatchers(pattern).permitAll()
                    else exchanges.pathMatchers(method, pattern).permitAll()
                }
                exchanges.pathMatchers("${ApiRoutes.Internal.ROOT}/**").access { _, context ->
                    Mono.just(AuthorizationDecision(context.exchange.hasInternalToken(properties.internalToken)))
                }
                exchanges.anyExchange().authenticated()
            }
            .oauth2ResourceServer { server ->
                server.jwt { }
                server.authenticationEntryPoint { exchange, _ -> exchange.writeError(HttpStatus.UNAUTHORIZED, ApiError.UNAUTHORIZED) }
            }
            .exceptionHandling { handling ->
                handling.authenticationEntryPoint { exchange, _ -> exchange.writeError(HttpStatus.UNAUTHORIZED, ApiError.UNAUTHORIZED) }
                handling.accessDeniedHandler { exchange, _ -> exchange.writeError(HttpStatus.FORBIDDEN, ApiError.FORBIDDEN) }
            }
            .build()

    /** A "GET <pattern>" entry opens only reads; a bare pattern opens every method. */
    private fun String.parsePublicPath(): Pair<HttpMethod?, String> {
        val parts = trim().split(Regex("\\s+"), limit = 2)
        return if (parts.size == 2) HttpMethod.valueOf(parts[0].uppercase()) to parts[1] else null to parts[0]
    }

    private fun ServerWebExchange.hasInternalToken(expected: String): Boolean {
        val given = request.headers.getFirst(PlatformSecurityProperties.INTERNAL_TOKEN_HEADER) ?: return false
        return MessageDigest.isEqual(given.toByteArray(), expected.toByteArray())
    }

    private fun ServerWebExchange.writeError(status: HttpStatus, code: String): Mono<Void> {
        val body = PlatformJson.encodeToString(ApiError(code, status.reasonPhrase)).toByteArray()
        response.statusCode = status
        response.headers.contentType = MediaType.APPLICATION_JSON
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body)))
    }
}
