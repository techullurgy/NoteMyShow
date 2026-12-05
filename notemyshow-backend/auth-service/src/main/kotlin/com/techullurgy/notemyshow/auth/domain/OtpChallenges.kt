package com.techullurgy.notemyshow.auth.domain

import com.techullurgy.notemyshow.common.dto.OtpChallenge
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.platform.error.DomainException
import kotlin.time.Clock

/**
 * Issues and checks one-time codes. Only a digest of the code is stored, every challenge has a
 * small attempt budget, and each destination has a resend cooldown.
 */
class OtpChallenges(
    private val store: OtpChallengeStore,
    private val sender: OtpSender,
    private val secrets: SecretGenerator,
    private val policy: OtpPolicy,
    private val clock: Clock,
) {
    suspend fun issue(userId: String, purpose: OtpPurpose, channel: OtpChannel, destination: String): OtpChallenge {
        if (!store.startCooldown(destination, policy.resendCooldown)) {
            throw DomainException.Conflict("Please wait ${policy.resendCooldown.inWholeSeconds} seconds before requesting another code")
        }
        val code = secrets.numericCode(policy.codeLength)
        val record = OtpChallengeRecord(
            id = secrets.id(),
            userId = userId,
            purpose = purpose,
            channel = channel,
            destination = destination,
            codeHash = secrets.digest(code),
            attemptsLeft = policy.maxAttempts,
            expiresAt = clock.now() + policy.ttl,
        )
        store.save(record, policy.ttl)
        sender.send(channel, destination, code, userId)
        return OtpChallenge(
            challengeId = record.id,
            channel = channel,
            purpose = purpose,
            maskedDestination = mask(channel, destination),
            codeLength = policy.codeLength,
            expiresInSeconds = policy.ttl.inWholeSeconds,
            resendAfterSeconds = policy.resendCooldown.inWholeSeconds,
        )
    }

    suspend fun verify(challengeId: String, purpose: OtpPurpose, code: String): OtpChallengeRecord {
        val challenge = store.find(challengeId)?.takeIf { it.purpose == purpose && it.expiresAt > clock.now() }
            ?: throw DomainException.Validation("This code has expired. Request a new one.", mapOf("code" to "expired"))
        if (secrets.digest(code.trim()) == challenge.codeHash) {
            store.delete(challengeId)
            return challenge
        }
        val left = challenge.attemptsLeft - 1
        if (left <= 0) store.delete(challengeId) else store.save(challenge.copy(attemptsLeft = left), challenge.expiresAt - clock.now())
        throw DomainException.Validation(
            if (left <= 0) "Too many wrong attempts. Request a new code." else "Incorrect code. $left attempt(s) left.",
            mapOf("code" to "invalid"),
        )
    }

    companion object {
        fun mask(channel: OtpChannel, destination: String): String = when (channel) {
            OtpChannel.EMAIL -> {
                val (name, domain) = destination.split("@", limit = 2).let { it[0] to it.getOrElse(1) { "" } }
                "${name.take(1)}${"•".repeat((name.length - 1).coerceIn(2, 6))}@$domain"
            }
            OtpChannel.SMS -> "•".repeat((destination.length - 4).coerceAtLeast(2)) + destination.takeLast(4)
        }
    }
}
