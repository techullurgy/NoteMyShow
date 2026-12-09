package com.techullurgy.notemyshow.fake

import com.techullurgy.notemyshow.auth.domain.LoginUseCase
import com.techullurgy.notemyshow.auth.domain.OtpChallenges
import com.techullurgy.notemyshow.auth.domain.OtpPolicy
import com.techullurgy.notemyshow.auth.domain.RefreshSessionUseCase
import com.techullurgy.notemyshow.auth.domain.RegisterUseCase
import com.techullurgy.notemyshow.auth.domain.RequestOtpUseCase
import com.techullurgy.notemyshow.auth.domain.SessionIssuer
import com.techullurgy.notemyshow.auth.domain.VerifyOtpUseCase
import com.techullurgy.notemyshow.booking.domain.BookingPolicy
import com.techullurgy.notemyshow.booking.domain.CancelBookingUseCase
import com.techullurgy.notemyshow.booking.domain.CreateBookingUseCase
import com.techullurgy.notemyshow.booking.domain.GetBookingUseCase
import com.techullurgy.notemyshow.booking.domain.HandlePaymentOutcomeUseCase
import com.techullurgy.notemyshow.booking.domain.ListBookingsUseCase
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.sample.SampleCatalog
import com.techullurgy.notemyshow.fake.adapters.*
import com.techullurgy.notemyshow.fake.seed.SampleMovieSeeder
import com.techullurgy.notemyshow.fake.seed.SampleScheduleSeeder
import com.techullurgy.notemyshow.fake.seed.SampleTheatreSeeder
import com.techullurgy.notemyshow.fake.store.*
import com.techullurgy.notemyshow.movie.domain.GetMovieUseCase
import com.techullurgy.notemyshow.movie.domain.ListNowShowingUseCase
import com.techullurgy.notemyshow.movie.domain.UpsertMovieUseCase
import com.techullurgy.notemyshow.notification.domain.SendNotificationUseCase
import com.techullurgy.notemyshow.payment.domain.*
import com.techullurgy.notemyshow.show.domain.*
import com.techullurgy.notemyshow.theatre.domain.*
import com.techullurgy.notemyshow.user.domain.*
import java.util.UUID
import kotlin.random.Random
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Composition root of the whole fake: every service's `*Wiring` in one place, wired to in-memory
 * stores and to each other in-process. [onMessage] sees every notification (OTP codes included).
 */
class FakeBackend(val config: FakeConfig, onMessage: (SentMessage) -> Unit = {}) {
    private val clock = config.clock
    private val uuid: () -> String = { UUID.randomUUID().toString() }

    // notification-service
    val deliveries = InMemoryDeliveryLog()
    val sendNotification = SendNotificationUseCase(
        listOf(LoggingNotificationSender(OtpChannel.SMS, onMessage), LoggingNotificationSender(OtpChannel.EMAIL, onMessage)),
        deliveries, clock, uuid,
    )

    // user-service
    private val users = InMemoryUserProfileRepository()
    private val cityCatalog = CityCatalog { SampleCatalog.cities }
    val getProfile = GetProfileUseCase(users)
    private val createProfile = CreateProfileUseCase(users) { uuid() }
    val updateProfile = UpdateProfileUseCase(getProfile, users, cityCatalog)
    private val markVerified = MarkVerifiedUseCase(getProfile, users)
    val listCities = ListCitiesUseCase(cityCatalog)

    // auth-service
    private val secrets = SecureSecretGenerator()
    private val hasher = BCryptPasswordHasher()
    private val credentials = InMemoryCredentialRepository()
    private val profiles = ProfileDirectoryLink(createProfile, getProfile, markVerified)
    private val otp = OtpChallenges(
        InMemoryOtpChallengeStore(clock), OtpSenderLink(sendNotification, config.otpTtlMinutes), secrets,
        OtpPolicy(ttl = config.otpTtlMinutes.minutes, resendCooldown = config.otpResendSeconds.seconds), clock,
    )
    private val refreshTokens = InMemoryRefreshTokenStore(clock, secrets)
    private val sessions = SessionIssuer(
        JwtAccessTokenIssuer(config.jwtSecret, config.issuer, config.accessTokenMinutes.minutes, clock),
        refreshTokens, secrets, config.refreshTokenDays.days,
    )
    val register = RegisterUseCase(credentials, profiles, hasher, otp, config.adminEmails.map { it.lowercase() }.toSet())
    val login = LoginUseCase(credentials, profiles, hasher, otp, sessions)
    val requestOtp = RequestOtpUseCase(credentials, otp)
    val verifyOtp = VerifyOtpUseCase(otp, credentials, profiles, sessions)
    val refreshSession = RefreshSessionUseCase(refreshTokens, credentials, profiles, sessions)

    // movie-service
    private val movies = InMemoryMovieRepository()
    val nowShowing = ListNowShowingUseCase(movies)
    val getMovie = GetMovieUseCase(movies)
    val upsertMovie = UpsertMovieUseCase(movies) { title -> title.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-') }

    // theatre-service
    private val theatres = InMemoryTheatreRepository()
    private val screens = InMemoryScreenRepository()
    val listTheatres = ListTheatresUseCase(theatres) { cityId ->
        SampleCatalog.cities.firstOrNull { it.id == cityId }?.let { GeoPoint(it.latitude, it.longitude) }
    }
    val getTheatre = GetTheatreUseCase(theatres, screens)
    val getScreen = GetScreenUseCase(screens)
    val createTheatre = CreateTheatreUseCase(theatres, uuid)
    val createScreen = CreateScreenUseCase(theatres, screens, uuid)

    // show-service
    private val calendar = ShowCalendar(config.showsZone)
    private val shows = InMemoryShowRepository()
    private val seatMaps = InMemorySeatMapRepository()
    private val seatLocks = InMemorySeatLockStore(clock)
    private val theatreDirectory = TheatreDirectoryLink(listTheatres, getTheatre, getScreen)
    private val movieDirectory = CachingMovieDirectory(MovieDirectoryLink(getMovie), 5.minutes, clock)
    private val seatMapLoader = SeatMapLoader(seatMaps)
    val showsForMovie = ShowsForMovieUseCase(shows, seatMaps, theatreDirectory, calendar, clock)
    val showsForTheatre = ShowsForTheatreUseCase(shows, seatMaps, movieDirectory, calendar, clock)
    val seatLayout = GetSeatLayoutUseCase(shows, seatMapLoader, seatLocks)
    val createShow = CreateShowUseCase(shows, seatMaps, theatreDirectory, movieDirectory, clock, uuid)
    private val lockSeats = LockSeatsUseCase(shows, seatMapLoader, seatLocks, clock)
    private val confirmSeats = ConfirmSeatsUseCase(seatMapLoader, seatMaps, seatLocks)
    private val releaseSeats = ReleaseSeatsUseCase(seatLocks)

    // payment-service (before booking: the SAGA calls it) ...
    private val payments = InMemoryPaymentRepository()
    private val provider = SimulatedPaymentProvider()
    private val createIntent = CreatePaymentIntentUseCase(payments, provider, clock)
    private val cancelPayment = CancelPaymentUseCase(payments, provider)
    private val refundPayment = RefundPaymentUseCase(payments, provider)
    val paymentStatus = GetPaymentStatusUseCase(payments)

    // booking-service
    private val bookings = InMemoryBookingRepository()
    private val seatInventory = SeatInventoryLink(lockSeats, confirmSeats, releaseSeats)
    private val paymentGateway = PaymentGatewayLink(createIntent, cancelPayment, refundPayment)
    val createBooking = CreateBookingUseCase(bookings, seatInventory, paymentGateway, BookingPolicy(config.holdMinutes.minutes), clock) {
        "NMS" + (1..7).map { ALPHABET[Random.nextInt(ALPHABET.length)] }.joinToString("")
    }
    val getBooking = GetBookingUseCase(bookings, seatInventory, paymentGateway, clock)
    val listBookings = ListBookingsUseCase(bookings)
    val cancelBooking = CancelBookingUseCase(getBooking, bookings, seatInventory, paymentGateway)
    private val handleOutcome = HandlePaymentOutcomeUseCase(bookings, seatInventory, paymentGateway, BookingNotifierLink(sendNotification))

    // ... and the payment use cases that report back to booking.
    private val settle = SettlePaymentUseCase(payments, PaymentOutcomeLink { handleOutcome })
    val handleWebhook = HandleWebhookUseCase(provider, settle)
    val simulatePayment = SimulatePaymentUseCase(payments, provider, settle, PaymentSettings(config.paymentsTestMode))

    private val scheduleSeeder = SampleScheduleSeeder(shows, seatMaps, calendar, clock)

    /** `nms.seed.enabled`: sample movies and theatres into empty stores, then a rolling week of shows. */
    suspend fun seed() {
        if (!config.seedEnabled) return
        SampleMovieSeeder(movies).seedIfEmpty()
        SampleTheatreSeeder(theatres, screens).seedIfEmpty()
        scheduleSeeder.seed()
    }

    /** show-service's SampleScheduleJob step, run every 6 hours. */
    suspend fun rollSchedule() {
        if (config.seedEnabled) scheduleSeeder.seed()
    }

    private companion object {
        const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    }
}
