package com.techullurgy.notemyshow.auth.data

import com.techullurgy.notemyshow.auth.domain.OtpChallengeRecord
import com.techullurgy.notemyshow.auth.domain.OtpChallengeStore
import com.techullurgy.notemyshow.auth.domain.RefreshTokenStore
import com.techullurgy.notemyshow.auth.domain.SecretGenerator
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.platform.json.PlatformJson
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import kotlinx.serialization.Serializable
import org.springframework.data.redis.core.ReactiveStringRedisTemplate
import kotlin.time.Duration
import kotlin.time.Instant
import kotlin.time.toJavaDuration

class RedisOtpChallengeStore(private val redis: ReactiveStringRedisTemplate) : OtpChallengeStore {

    @Serializable
    private data class Stored(
        val id: String, val userId: String, val purpose: OtpPurpose, val channel: OtpChannel,
        val destination: String, val codeHash: String, val attemptsLeft: Int, val expiresAt: Instant,
    )

    private fun key(id: String) = "otp:challenge:$id"

    override suspend fun save(challenge: OtpChallengeRecord, ttl: Duration) {
        val stored = with(challenge) { Stored(id, userId, purpose, channel, destination, codeHash, attemptsLeft, expiresAt) }
        redis.opsForValue().set(key(challenge.id), PlatformJson.encodeToString(stored), ttl.toJavaDuration()).awaitSingle()
    }

    override suspend fun find(id: String): OtpChallengeRecord? =
        redis.opsForValue().get(key(id)).awaitSingleOrNull()?.let { PlatformJson.decodeFromString<Stored>(it) }?.run {
            OtpChallengeRecord(id, userId, purpose, channel, destination, codeHash, attemptsLeft, expiresAt)
        }

    override suspend fun delete(id: String) {
        redis.delete(key(id)).awaitSingle()
    }

    override suspend fun startCooldown(destination: String, cooldown: Duration): Boolean =
        redis.opsForValue().setIfAbsent("otp:cooldown:$destination", "1", cooldown.toJavaDuration()).awaitSingle()
}

/** Only a digest of each refresh token is stored, so a Redis dump cannot be replayed. */
class RedisRefreshTokenStore(private val redis: ReactiveStringRedisTemplate, private val secrets: SecretGenerator) : RefreshTokenStore {

    private fun key(token: String) = "refresh:${secrets.digest(token)}"

    override suspend fun save(token: String, userId: String, ttl: Duration) {
        redis.opsForValue().set(key(token), userId, ttl.toJavaDuration()).awaitSingle()
    }

    override suspend fun consume(token: String): String? = redis.opsForValue().getAndDelete(key(token)).awaitSingleOrNull()
}
