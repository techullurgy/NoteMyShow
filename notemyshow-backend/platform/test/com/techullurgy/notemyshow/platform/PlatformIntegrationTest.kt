package com.techullurgy.notemyshow.platform

import com.nimbusds.jose.jwk.source.ImmutableSecret
import com.techullurgy.notemyshow.common.api.ApiError
import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.platform.json.PlatformJson
import com.techullurgy.notemyshow.platform.security.JwtKeys
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.core.env.Environment
import org.springframework.http.MediaType
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import org.springframework.test.web.reactive.server.WebTestClient
import java.time.Instant
import kotlin.test.assertEquals

@SpringBootTest(classes = [PlatformTestApp::class], webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PlatformIntegrationTest(@Autowired env: Environment) {

    private val client = WebTestClient.bindToServer().baseUrl("http://localhost:${env.getProperty("local.server.port")}").build()

    private fun token(issuer: String = "notemyshow"): String {
        val encoder = NimbusJwtEncoder(ImmutableSecret(JwtKeys.hmac("test-secret-test-secret-test-secret-0123")))
        val claims = JwtClaimsSet.builder().issuer(issuer).subject("user-42")
            .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60)).build()
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).tokenValue
    }

    private fun WebTestClient.ResponseSpec.text(): String = expectBody(String::class.java).returnResult().responseBody.orEmpty()

    @Test
    fun publicRoutesSpeakKotlinxJson() {
        val body = client.get().uri("/api/v1/public/cities").exchange().expectStatus().isOk.text()
        assertEquals("Chennai", PlatformJson.decodeFromString<List<CityDto>>(body).single().name)
    }

    @Test
    fun protectedRoutesNeedAValidToken() {
        val denied = client.get().uri("/api/v1/me").exchange().expectStatus().isUnauthorized.text()
        assertEquals(ApiError.UNAUTHORIZED, PlatformJson.decodeFromString<ApiError>(denied).code)

        client.get().uri("/api/v1/me").header("Authorization", "Bearer ${token(issuer = "someone-else")}")
            .exchange().expectStatus().isUnauthorized

        val ok = client.get().uri("/api/v1/me").header("Authorization", "Bearer ${token()}").exchange().expectStatus().isOk.text()
        assertEquals("""{"userId":"user-42"}""", ok)
    }

    @Test
    fun domainErrorsBecomeApiErrors() {
        val body = client.post().uri("/api/v1/public/seats").contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""["A1","A2"]""").exchange().expectStatus().isEqualTo(409).text()
        val error = PlatformJson.decodeFromString<ApiError>(body)
        assertEquals(ApiError.SEATS_UNAVAILABLE, error.code)
        assertEquals(setOf("A1", "A2"), error.fields.keys)
    }

    @Test
    fun internalRoutesNeedTheInternalTokenNotAUserToken() {
        client.get().uri("/internal/v1/ping").header("Authorization", "Bearer ${token()}").exchange().expectStatus().isForbidden
        client.get().uri("/internal/v1/ping").header("X-Internal-Token", "test-internal").exchange().expectStatus().isOk
    }
}
