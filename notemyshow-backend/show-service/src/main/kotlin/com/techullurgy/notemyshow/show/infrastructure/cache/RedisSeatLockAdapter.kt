package com.techullurgy.notemyshow.show.infrastructure.cache

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Component
import java.time.Duration

@Component
class RedisSeatLockAdapter(private val redisTemplate: StringRedisTemplate) {

    fun lockSeat(showId: String, seatNumber: String, bookingId: String, ttlMinutes: Long = 10): Boolean {
        val lockKey = "show:$showId:seat:$seatNumber"
        val acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, bookingId, Duration.ofMinutes(ttlMinutes))
        return acquired ?: false
    }

    fun unlockSeat(showId: String, seatNumber: String, bookingId: String): Boolean {
        val lockKey = "show:$showId:seat:$seatNumber"
        val currentHolder = redisTemplate.opsForValue().get(lockKey)
        if (currentHolder == bookingId) {
            return redisTemplate.delete(lockKey)
        }
        return false
    }

    fun getLockedSeatsForShow(showId: String): Map<String, String> {
        val keys = redisTemplate.keys("show:$showId:seat:*")
        val result = mutableMapOf<String, String>()
        for (key in keys) {
            val seatNumber = key.substringAfterLast(":")
            val holder = redisTemplate.opsForValue().get(key)
            if (holder != null) {
                result[seatNumber] = holder
            }
        }
        return result
    }
}
