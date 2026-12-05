package com.techullurgy.notemyshow.platform.security

import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

object JwtKeys {
    const val ALGORITHM = "HmacSHA256"

    fun hmac(secret: String): SecretKey {
        val bytes = secret.toByteArray()
        require(bytes.size >= 32) { "nms.security.jwt-secret must be at least 32 bytes" }
        return SecretKeySpec(bytes, ALGORITHM)
    }
}
