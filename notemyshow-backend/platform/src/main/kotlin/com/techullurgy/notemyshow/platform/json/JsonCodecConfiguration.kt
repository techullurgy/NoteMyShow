package com.techullurgy.notemyshow.platform.json

import kotlinx.serialization.json.Json
import org.springframework.boot.http.codec.CodecCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.codec.json.KotlinSerializationJsonDecoder
import org.springframework.http.codec.json.KotlinSerializationJsonEncoder

/**
 * The shared DTOs are `@Serializable` (with kotlin.time.Instant / kotlinx LocalDate), so kotlinx
 * is the only JSON codec, for both the server and every WebClient built from Boot's builder.
 */
@Configuration(proxyBeanMethods = false)
class JsonCodecConfiguration {

    @Bean
    fun platformJson(): Json = PlatformJson

    @Bean
    fun kotlinxCodecCustomizer(json: Json) = CodecCustomizer { configurer ->
        configurer.defaultCodecs().kotlinSerializationJsonDecoder(KotlinSerializationJsonDecoder(json))
        configurer.defaultCodecs().kotlinSerializationJsonEncoder(KotlinSerializationJsonEncoder(json))
    }
}

val PlatformJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
}
