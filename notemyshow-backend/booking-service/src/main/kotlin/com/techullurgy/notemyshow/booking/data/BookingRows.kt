package com.techullurgy.notemyshow.booking.data

import com.techullurgy.notemyshow.booking.domain.Booking
import com.techullurgy.notemyshow.common.dto.BookingStatus
import com.techullurgy.notemyshow.common.dto.PaymentInitDto
import com.techullurgy.notemyshow.common.dto.PriceBreakdownDto
import org.springframework.data.cassandra.core.cql.Ordering
import org.springframework.data.cassandra.core.cql.PrimaryKeyType
import org.springframework.data.cassandra.core.mapping.PrimaryKey
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn
import org.springframework.data.cassandra.core.mapping.Table
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant
import java.time.Instant as JavaInstant

/** Source of truth, keyed by booking id. */
@Table("bookings")
data class BookingRow(
    @PrimaryKey val id: String,
    val userId: String,
    val contactEmail: String?,
    val showId: String,
    val seats: List<String>,
    val ticketsMinor: Long,
    val convenienceFeeMinor: Long,
    val taxesMinor: Long,
    val totalMinor: Long,
    val currency: String,
    val status: String,
    val createdAt: JavaInstant,
    val holdExpiresAt: JavaInstant,
    val paymentIntentId: String?,
    val clientSecret: String?,
    val publishableKey: String?,
    val failureReason: String?,
) {
    fun toDomain() = Booking(
        id, userId, contactEmail, showId, seats,
        PriceBreakdownDto(ticketsMinor, convenienceFeeMinor, taxesMinor, totalMinor, currency),
        BookingStatus.valueOf(status), createdAt.toKotlinInstant(), holdExpiresAt.toKotlinInstant(),
        paymentIntentId?.let { PaymentInitDto(it, clientSecret.orEmpty(), publishableKey.orEmpty()) },
        failureReason,
    )

    companion object {
        fun from(b: Booking) = BookingRow(
            b.id, b.userId, b.contactEmail, b.showId, b.seats,
            b.price.ticketsMinor, b.price.convenienceFeeMinor, b.price.taxesMinor, b.price.totalMinor, b.price.currency,
            b.status.name, b.createdAt.toJavaInstant(), b.holdExpiresAt.toJavaInstant(),
            b.payment?.paymentIntentId, b.payment?.clientSecret, b.payment?.publishableKey, b.failureReason,
        )
    }
}

/** Query table for "my bookings", newest first. */
@Table("bookings_by_user")
data class UserBookingRow(
    @PrimaryKeyColumn(name = "user_id", type = PrimaryKeyType.PARTITIONED) val userId: String,
    @PrimaryKeyColumn(name = "created_at", ordinal = 0, type = PrimaryKeyType.CLUSTERED, ordering = Ordering.DESCENDING)
    val createdAt: JavaInstant,
    @PrimaryKeyColumn(name = "booking_id", ordinal = 1, type = PrimaryKeyType.CLUSTERED) val bookingId: String,
)
