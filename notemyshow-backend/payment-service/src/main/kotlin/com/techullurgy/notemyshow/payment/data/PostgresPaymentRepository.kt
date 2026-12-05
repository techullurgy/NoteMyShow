package com.techullurgy.notemyshow.payment.data

import com.techullurgy.notemyshow.common.dto.PaymentStatus
import com.techullurgy.notemyshow.payment.domain.Payment
import com.techullurgy.notemyshow.payment.domain.PaymentRepository
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.data.annotation.Id
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate
import org.springframework.data.relational.core.mapping.Table
import org.springframework.data.relational.core.query.Criteria.where
import org.springframework.data.relational.core.query.Query.query
import java.time.Instant as JavaInstant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant

@Table("payments")
data class PaymentEntity(
    @Id val paymentIntentId: String,
    val bookingId: String,
    val userId: String,
    val amountMinor: Long,
    val currency: String,
    val clientSecret: String,
    val status: String,
    val createdAt: JavaInstant,
    val failureReason: String?,
) {
    fun toDomain() = Payment(
        paymentIntentId, bookingId, userId, amountMinor, currency, clientSecret,
        PaymentStatus.valueOf(status), createdAt.toKotlinInstant(), failureReason,
    )

    companion object {
        fun from(p: Payment) = PaymentEntity(
            p.paymentIntentId, p.bookingId, p.userId, p.amountMinor, p.currency, p.clientSecret,
            p.status.name, p.createdAt.toJavaInstant(), p.failureReason,
        )
    }
}

class PostgresPaymentRepository(private val template: R2dbcEntityTemplate) : PaymentRepository {

    override suspend fun insert(payment: Payment): Payment = template.insert(PaymentEntity.from(payment)).awaitSingle().toDomain()

    override suspend fun update(payment: Payment): Payment = template.update(PaymentEntity.from(payment)).awaitSingle().toDomain()

    override suspend fun findByIntent(paymentIntentId: String): Payment? =
        template.selectOne(query(where("payment_intent_id").`is`(paymentIntentId)), PaymentEntity::class.java).awaitSingleOrNull()?.toDomain()

    override suspend fun findByBooking(bookingId: String): Payment? =
        template.selectOne(query(where("booking_id").`is`(bookingId)), PaymentEntity::class.java).awaitSingleOrNull()?.toDomain()
}
