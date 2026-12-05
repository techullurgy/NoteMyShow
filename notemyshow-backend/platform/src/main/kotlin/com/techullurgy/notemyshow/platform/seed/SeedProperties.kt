package com.techullurgy.notemyshow.platform.seed

import org.springframework.boot.context.properties.ConfigurationProperties

/** `nms.seed.enabled=true` loads the shared sample catalog into empty stores on startup. */
@ConfigurationProperties("nms.seed")
data class SeedProperties(val enabled: Boolean = true)
