package com.techullurgy.notemyshow.platform

import com.techullurgy.notemyshow.platform.aop.AuditAspect
import com.techullurgy.notemyshow.platform.aop.EndpointTimingAspect
import com.techullurgy.notemyshow.platform.client.InternalClientFactory
import com.techullurgy.notemyshow.platform.error.GlobalErrorHandler
import com.techullurgy.notemyshow.platform.json.JsonCodecConfiguration
import com.techullurgy.notemyshow.platform.security.PlatformSecurityConfiguration
import com.techullurgy.notemyshow.platform.security.PlatformSecurityProperties
import com.techullurgy.notemyshow.platform.time.SystemClockConfiguration
import com.techullurgy.notemyshow.platform.seed.SeedProperties
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.EnableAspectJAutoProxy
import org.springframework.context.annotation.Import
import org.springframework.web.reactive.function.client.WebClient

/** Everything a NoteMyShow service gets by depending on `:platform`. */
@AutoConfiguration
@EnableAspectJAutoProxy
@EnableConfigurationProperties(SeedProperties::class)
@Import(
    JsonCodecConfiguration::class,
    PlatformSecurityConfiguration::class,
    SystemClockConfiguration::class,
    GlobalErrorHandler::class,
)
class PlatformAutoConfiguration {

    @Bean
    fun auditAspect() = AuditAspect()

    @Bean
    fun endpointTimingAspect() = EndpointTimingAspect()

    @Bean
    fun internalClientFactory(builder: WebClient.Builder, properties: PlatformSecurityProperties) =
        InternalClientFactory(builder, properties)
}
