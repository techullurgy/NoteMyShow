package com.techullurgy.notemyshow.fake.store

import com.techullurgy.notemyshow.auth.domain.Credential
import com.techullurgy.notemyshow.auth.domain.CredentialRepository
import com.techullurgy.notemyshow.auth.domain.OtpChallengeRecord
import com.techullurgy.notemyshow.auth.domain.OtpChallengeStore
import com.techullurgy.notemyshow.auth.domain.RefreshTokenStore
import com.techullurgy.notemyshow.auth.domain.SecretGenerator
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock
import kotlin.time.Duration

/** auth-service `credentials` table (Postgres), including its column limits and unique keys. */
class InMemoryCredentialRepository : CredentialRepository {
    private val rows = LinkedHashMap<String, Credential>()
    private val mutex = Mutex()
    private val constraints = Constraints("credentials")

    override suspend fun findByEmail(email: String) = mutex.withLock { rows.values.firstOrNull { it.email == email } }
    override suspend fun findByPhone(phone: String) = mutex.withLock { rows.values.firstOrNull { it.phone == phone } }
    override suspend fun findById(userId: String) = mutex.withLock { rows[userId] }

    override suspend fun insert(credential: Credential): Credential = mutex.withLock {
        // Roles are stored as a sorted comma-separated column and read back as a set.
        val stored = credential.copy(roles = credential.roles.sorted().joinToString(",").split(",").filter { it.isNotBlank() }.toSet())
        with(constraints) {
            maxLength("user_id", stored.userId, 64)
            maxLength("email", stored.email, 254)
            maxLength("phone", stored.phone, 20)
            maxLength("password_hash", stored.passwordHash, 100)
            maxLength("roles", credential.roles.sorted().joinToString(","), 200)
            unique("user_id", stored.userId in rows)
            unique("email", rows.values.any { it.email == stored.email })
            unique("phone", rows.values.any { it.phone == stored.phone })
        }
        rows[stored.userId] = stored
        stored
    }
}

/** Redis keys `otp:challenge:{id}` and `otp:cooldown:{destination}`. */
class InMemoryOtpChallengeStore(clock: Clock) : OtpChallengeStore {
    private val challenges = ExpiringStore<OtpChallengeRecord>(clock)
    private val cooldowns = ExpiringStore<String>(clock)

    override suspend fun save(challenge: OtpChallengeRecord, ttl: Duration) = challenges.set(challenge.id, challenge, ttl)
    override suspend fun find(id: String): OtpChallengeRecord? = challenges.get(id)
    override suspend fun delete(id: String) = challenges.delete(id)
    override suspend fun startCooldown(destination: String, cooldown: Duration): Boolean =
        cooldowns.setIfAbsent(destination, "1", cooldown)
}

/** Redis keys `refresh:{sha256(token)}` → userId: only a digest of each token is kept. */
class InMemoryRefreshTokenStore(clock: Clock, private val secrets: SecretGenerator) : RefreshTokenStore {
    private val tokens = ExpiringStore<String>(clock)

    override suspend fun save(token: String, userId: String, ttl: Duration) = tokens.set(secrets.digest(token), userId, ttl)
    override suspend fun consume(token: String): String? = tokens.getAndDelete(secrets.digest(token))
}
