package com.techullurgy.notemyshow.platform.time

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import kotlin.time.Clock

/** Domain code takes a [Clock] so tests can freeze time. */
@Configuration(proxyBeanMethods = false)
class SystemClockConfiguration {
    @Bean
    @ConditionalOnMissingBean
    fun clock(): Clock = Clock.System
}
