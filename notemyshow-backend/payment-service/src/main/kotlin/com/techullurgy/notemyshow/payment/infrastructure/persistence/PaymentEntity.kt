package com.techullurgy.notemyshow.payment.infrastructure.persistence

import jakarta.persistence.*
import org.springframework.data.jpa.repository.JpaRepository

enum class PaymentStatus {
    INITIATED,
    SUCCESS,
    FAILED,
    REFUNDED
}

@Entity
@Table(name = "payments")
class PaymentEntity(
    @Id
    val id: String = "",
    val bookingId: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val stripePaymentIntentId: String = "",
    @Enumerated(EnumType.STRING)
    var status: PaymentStatus = PaymentStatus.INITIATED
)

interface PaymentJpaRepository : JpaRepository<PaymentEntity, String>
