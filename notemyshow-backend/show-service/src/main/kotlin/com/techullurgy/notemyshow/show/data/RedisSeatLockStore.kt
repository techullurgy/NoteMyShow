package com.techullurgy.notemyshow.show.data

import com.techullurgy.notemyshow.show.domain.SeatLockStore
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.data.redis.core.ReactiveStringRedisTemplate
import org.springframework.data.redis.core.ScanOptions
import org.springframework.data.redis.core.script.RedisScript

/**
 * One key per held seat, `show:{showId}:seat:{seat}` → bookingId, with a TTL. The `{showId}` hash tag
 * keeps a show's seats in one cluster slot so both scripts below stay atomic:
 * - lock: all seats or none; re-locking by the same booking just refreshes the TTL,
 * - release: compare-and-delete, so a booking can never free someone else's hold.
 */
class RedisSeatLockStore(private val redis: ReactiveStringRedisTemplate) : SeatLockStore {

    private fun prefix(showId: String) = "show:{$showId}:seat:"

    override suspend fun lockAll(
        showId: String,
        seats: Collection<String>,
        bookingId: String,
        ttl: kotlin.time.Duration,
    ): List<String> {
        val ordered = seats.toList()
        val keys = ordered.map { prefix(showId) + it }
        val taken = redis.execute(LOCK_ALL, keys, listOf(bookingId, ttl.inWholeMilliseconds.toString()))
            .asFlow().toList()
            .flatMap { element -> if (element is List<*>) element else listOf(element) } // drivers differ in nesting
        return taken.map { index -> ordered[(index as Number).toInt() - 1] }
    }

    override suspend fun release(showId: String, seats: Collection<String>, bookingId: String) {
        if (seats.isEmpty()) return
        redis.execute(RELEASE_OWNED, seats.map { prefix(showId) + it }, listOf(bookingId)).asFlow().toList()
    }

    override suspend fun holders(showId: String): Map<String, String> {
        val prefix = prefix(showId)
        val keys = redis.scan(ScanOptions.scanOptions().match("$prefix*").count(500).build()).asFlow().toList()
        if (keys.isEmpty()) return emptyMap()
        val values = redis.opsForValue().multiGet(keys).awaitSingle()
        return keys.zip(values).mapNotNull { (key, holder) -> holder?.let { key.removePrefix(prefix) to it } }.toMap()
    }

    private companion object {
        /** Returns the 1-based positions of seats held by another booking (empty when all were locked). */
        val LOCK_ALL: RedisScript<List<*>> = RedisScript.of(
            """
            local taken = {}
            for i, key in ipairs(KEYS) do
              local holder = redis.call('GET', key)
              if holder and holder ~= ARGV[1] then table.insert(taken, i) end
            end
            if #taken > 0 then return taken end
            for _, key in ipairs(KEYS) do redis.call('SET', key, ARGV[1], 'PX', ARGV[2]) end
            return taken
            """.trimIndent(),
            List::class.java,
        )

        val RELEASE_OWNED: RedisScript<Long> = RedisScript.of(
            """
            local released = 0
            for _, key in ipairs(KEYS) do
              if redis.call('GET', key) == ARGV[1] then released = released + redis.call('DEL', key) end
            end
            return released
            """.trimIndent(),
            Long::class.java,
        )
    }
}
