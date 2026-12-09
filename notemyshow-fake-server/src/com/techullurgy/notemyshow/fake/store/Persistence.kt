package com.techullurgy.notemyshow.fake.store

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * Key/value store with per-key expiry, standing in for Redis `SET … PX`, `SET NX`, `GETDEL`.
 * Expired keys behave as absent, exactly like Redis.
 */
class ExpiringStore<V : Any>(private val clock: Clock) {
    private data class Entry<V>(val value: V, val expiresAt: Instant)

    private val entries = HashMap<String, Entry<V>>()
    private val mutex = Mutex()

    private fun liveEntry(key: String): Entry<V>? {
        val entry = entries[key] ?: return null
        if (entry.expiresAt > clock.now()) return entry
        entries.remove(key)
        return null
    }

    suspend fun set(key: String, value: V, ttl: Duration) = mutex.withLock {
        // Redis refuses a non-positive expiry ("invalid expire time"), which surfaces as a server error.
        check(ttl.isPositive()) { "ERR invalid expire time in 'set' command" }
        entries[key] = Entry(value, clock.now() + ttl)
    }

    suspend fun setIfAbsent(key: String, value: V, ttl: Duration): Boolean = mutex.withLock {
        if (liveEntry(key) != null) return@withLock false
        check(ttl.isPositive()) { "ERR invalid expire time in 'set' command" }
        entries[key] = Entry(value, clock.now() + ttl)
        true
    }

    suspend fun get(key: String): V? = mutex.withLock { liveEntry(key)?.value }

    suspend fun getAndDelete(key: String): V? = mutex.withLock { liveEntry(key)?.value.also { entries.remove(key) } }

    suspend fun delete(key: String) = mutex.withLock { entries.remove(key); Unit }

    /** Runs [block] atomically over the live entries, like a Lua script on one Redis slot. */
    suspend fun <T> atomically(block: Atomic.() -> T): T = mutex.withLock { Atomic().block() }

    inner class Atomic internal constructor() {
        fun get(key: String): V? = liveEntry(key)?.value
        fun set(key: String, value: V, ttl: Duration) {
            entries[key] = Entry(value, clock.now() + ttl)
        }
        fun delete(key: String): Boolean = entries.remove(key) != null
        fun liveWithPrefix(prefix: String): Map<String, V> =
            entries.keys.filter { it.startsWith(prefix) }.mapNotNull { key -> liveEntry(key)?.let { key to it.value } }.toMap()
    }
}

/**
 * A table's constraints that the real schema enforces. Violations throw a plain exception, which the
 * real services turn into a 500 INTERNAL_ERROR ("Something went wrong").
 */
internal class Constraints(private val table: String) {
    fun maxLength(column: String, value: String?, max: Int) {
        if (value != null && value.length > max) throw DataIntegrityViolation("$table.$column longer than $max")
    }

    fun unique(column: String, clash: Boolean) {
        if (clash) throw DataIntegrityViolation("duplicate key value violates unique constraint on $table.$column")
    }
}

class DataIntegrityViolation(message: String) : RuntimeException(message)

/** Postgres `timestamptz` keeps microseconds; Cassandra `timestamp` keeps milliseconds. */
internal fun Instant.toMicros(): Instant = Instant.fromEpochSeconds(epochSeconds, nanosecondsOfSecond / 1_000 * 1_000)
internal fun Instant.toMillis(): Instant = Instant.fromEpochMilliseconds(toEpochMilliseconds())
