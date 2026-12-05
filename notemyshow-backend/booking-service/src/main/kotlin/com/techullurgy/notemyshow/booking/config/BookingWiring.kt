package com.techullurgy.notemyshow.booking.config

import com.techullurgy.notemyshow.booking.data.CassandraBookingRepository
import com.techullurgy.notemyshow.booking.data.RemoteBookingNotifier
import com.techullurgy.notemyshow.booking.data.RemotePaymentGateway
import com.techullurgy.notemyshow.booking.data.RemoteSeatInventory
import com.techullurgy.notemyshow.booking.domain.BookingNotifier
import com.techullurgy.notemyshow.booking.domain.BookingPolicy
import com.techullurgy.notemyshow.booking.domain.BookingRepository
import com.techullurgy.notemyshow.booking.domain.CancelBookingUseCase
import com.techullurgy.notemyshow.booking.domain.CreateBookingUseCase
import com.techullurgy.notemyshow.booking.domain.GetBookingUseCase
import com.techullurgy.notemyshow.booking.domain.HandlePaymentOutcomeUseCase
import com.techullurgy.notemyshow.booking.domain.ListBookingsUseCase
import com.techullurgy.notemyshow.booking.domain.PaymentGateway
import com.techullurgy.notemyshow.booking.domain.SeatInventory
import com.techullurgy.notemyshow.platform.client.InternalClientFactory
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.cassandra.core.ReactiveCassandraTemplate
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

@ConfigurationProperties("nms.bookings")
data class BookingProperties(
    val holdMinutes: Long = 8,
    val showServiceUrl: String = "http://localhost:8085",
    val paymentServiceUrl: String = "http://localhost:8087",
    val notificationServiceUrl: String = "http://localhost:8088",
)

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(BookingProperties::class)
class BookingWiring {
    @Bean fun bookingRepository(cassandra: ReactiveCassandraTemplate): BookingRepository = CassandraBookingRepository(cassandra)
    @Bean fun seatInventory(c: InternalClientFactory, p: BookingProperties): SeatInventory = RemoteSeatInventory(c.create(p.showServiceUrl))
    @Bean fun paymentGateway(c: InternalClientFactory, p: BookingProperties): PaymentGateway = RemotePaymentGateway(c.create(p.paymentServiceUrl))
    @Bean fun bookingNotifier(c: InternalClientFactory, p: BookingProperties): BookingNotifier =
        RemoteBookingNotifier(c.create(p.notificationServiceUrl))
    @Bean fun bookingPolicy(p: BookingProperties) = BookingPolicy(p.holdMinutes.minutes)

    /** Short, human-friendly references like NMS4F7K2Q9. */
    @Bean fun createBooking(r: BookingRepository, s: SeatInventory, g: PaymentGateway, policy: BookingPolicy, clock: Clock) =
        CreateBookingUseCase(r, s, g, policy, clock) {
            "NMS" + (1..7).map { ALPHABET[Random.nextInt(ALPHABET.length)] }.joinToString("")
        }
    @Bean fun getBooking(r: BookingRepository, s: SeatInventory, g: PaymentGateway, clock: Clock) = GetBookingUseCase(r, s, g, clock)
    @Bean fun listBookings(r: BookingRepository) = ListBookingsUseCase(r)
    @Bean fun cancelBooking(get: GetBookingUseCase, r: BookingRepository, s: SeatInventory, g: PaymentGateway) =
        CancelBookingUseCase(get, r, s, g)
    @Bean fun handlePaymentOutcome(r: BookingRepository, s: SeatInventory, g: PaymentGateway, n: BookingNotifier) =
        HandlePaymentOutcomeUseCase(r, s, g, n)

    private companion object {
        const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    }
}
