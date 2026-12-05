package com.techullurgy.notemyshow.platform

import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.platform.aop.Audited
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.platform.security.userId
import kotlinx.coroutines.delay
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@SpringBootApplication
class PlatformTestApp

@RestController
class ProbeController {
    @GetMapping("/api/v1/public/cities")
    suspend fun cities(): List<CityDto> {
        delay(1)
        return listOf(CityDto("chennai", "Chennai", "Tamil Nadu", 13.08, 80.27, popular = true))
    }

    @GetMapping("/api/v1/me")
    suspend fun me(@AuthenticationPrincipal jwt: Jwt): Map<String, String> = mapOf("userId" to jwt.userId)

    @Audited("probe.fail")
    @PostMapping("/api/v1/public/seats")
    suspend fun seats(@RequestBody body: List<String>): List<String> = throw DomainException.SeatsUnavailable(body)

    @GetMapping("/internal/v1/ping")
    suspend fun ping(): Map<String, String> = mapOf("pong" to "true")
}
