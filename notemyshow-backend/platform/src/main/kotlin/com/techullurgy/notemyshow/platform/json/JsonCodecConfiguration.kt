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

    /**
     * Since Spring 7.1 the kotlinx codecs only take `@Serializable` classes by default, leaving
     * plain Kotlin types (`List<String>`, `Map<String, String>`) to Jackson, which is not used here.
     * Accept every type; the codec still declines any type kotlinx has no serializer for.
     */
    @Bean
    fun kotlinxCodecCustomizer(json: Json) = CodecCustomizer { configurer ->
        configurer.defaultCodecs().kotlinSerializationJsonDecoder(KotlinSerializationJsonDecoder(json) { true })
        configurer.defaultCodecs().kotlinSerializationJsonEncoder(KotlinSerializationJsonEncoder(json) { true })
    }
}

val PlatformJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
}
