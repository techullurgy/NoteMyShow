package com.techullurgy.notemyshow.fake.store

import com.techullurgy.notemyshow.booking.domain.Booking
import com.techullurgy.notemyshow.booking.domain.BookingRepository
import com.techullurgy.notemyshow.notification.domain.DeliveryLog
import com.techullurgy.notemyshow.notification.domain.DeliveryRecord
import com.techullurgy.notemyshow.payment.domain.Payment
import com.techullurgy.notemyshow.payment.domain.PaymentRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Instant

/**
 * booking-service tables (Cassandra): `bookings` by id plus `bookings_by_user` (newest first).
 * Cassandra keeps timestamps to the millisecond, so reads come back truncated while [save] returns
 * what it was given, as the real repository does.
 */
class InMemoryBookingRepository : BookingRepository {
    private val rows = HashMap<String, Booking>()
    private val byUser = HashMap<String, MutableSet<Pair<Instant, String>>>()
    private val mutex = Mutex()

    override suspend fun save(booking: Booking): Booking = mutex.withLock {
        val stored = booking.copy(createdAt = booking.createdAt.toMillis(), holdExpiresAt = booking.holdExpiresAt.toMillis())
        rows[booking.id] = stored
        byUser.getOrPut(booking.userId) { HashSet() } += stored.createdAt to booking.id
        booking
    }

    override suspend fun findById(id: String): Booking? = mutex.withLock { rows[id] }

    override suspend fun forUser(userId: String, limit: Int): List<Booking> = mutex.withLock {
        byUser[userId].orEmpty()
            .sortedWith(compareByDescending<Pair<Instant, String>> { it.first }.thenBy { it.second })
            .take(limit)
            .mapNotNull { (_, id) -> rows[id] }
    }
}

/** payment-service `payments` table (Postgres). */
class InMemoryPaymentRepository : PaymentRepository {
    private val rows = LinkedHashMap<String, Payment>()
    private val mutex = Mutex()
    private val constraints = Constraints("payments")

    override suspend fun insert(payment: Payment): Payment = mutex.withLock {
        validate(payment)
        constraints.unique("payment_intent_id", payment.paymentIntentId in rows)
        constraints.unique("booking_id", rows.values.any { it.bookingId == payment.bookingId })
        payment.copy(createdAt = payment.createdAt.toMicros()).also { rows[it.paymentIntentId] = it }
    }

    override suspend fun update(payment: Payment): Payment = mutex.withLock {
        if (payment.paymentIntentId !in rows) {
            throw DataIntegrityViolation("Failed to update table [payments]; row with id ${payment.paymentIntentId} does not exist")
        }
        validate(payment)
        payment.copy(createdAt = payment.createdAt.toMicros()).also { rows[it.paymentIntentId] = it }
    }

    override suspend fun findByIntent(paymentIntentId: String): Payment? = mutex.withLock { rows[paymentIntentId] }
    override suspend fun findByBooking(bookingId: String): Payment? = mutex.withLock { rows.values.firstOrNull { it.bookingId == bookingId } }

    private fun validate(p: Payment) = with(constraints) {
        maxLength("payment_intent_id", p.paymentIntentId, 120)
        maxLength("booking_id", p.bookingId, 64)
        maxLength("user_id", p.userId, 64)
        maxLength("currency", p.currency, 3)
        maxLength("client_secret", p.clientSecret, 255)
        maxLength("failure_reason", p.failureReason, 300)
    }
}

/** notification-service `deliveries` table (Cassandra). Kept for inspection in tests. */
class InMemoryDeliveryLog : DeliveryLog {
    private val records = mutableListOf<DeliveryRecord>()
    private val mutex = Mutex()

    override suspend fun record(record: DeliveryRecord) = mutex.withLock { records += record; Unit }
    suspend fun all(): List<DeliveryRecord> = mutex.withLock { records.toList() }
}
