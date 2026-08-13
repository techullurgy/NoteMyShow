package com.techullurgy.notemyshow.booking.infrastructure.persistence

import jakarta.persistence.*
import org.springframework.data.jpa.repository.JpaRepository

enum class BookingStatus {
    PENDING,
    SEATS_LOCKED,
    PAYMENT_COMPLETED,
    CONFIRMED,
    CANCELLED,
    FAILED
}

@Entity
@Table(name = "bookings")
class BookingEntity(
    @Id
    val id: String = "",
    val userId: String = "",
    val showId: String = "",
    val seatNumbers: String = "",
    val totalAmount: Double = 0.0,
    @Enumerated(EnumType.STRING)
    var status: BookingStatus = BookingStatus.PENDING
)

interface BookingJpaRepository : JpaRepository<BookingEntity, String> {
    fun findByUserId(userId: String): List<BookingEntity>
}
