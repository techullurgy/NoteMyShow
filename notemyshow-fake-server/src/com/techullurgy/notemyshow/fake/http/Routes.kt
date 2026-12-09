package com.techullurgy.notemyshow.fake.http

import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.*
import com.techullurgy.notemyshow.fake.FakeBackend
import com.techullurgy.notemyshow.fake.adapters.toDetails
import com.techullurgy.notemyshow.fake.adapters.toDto
import com.techullurgy.notemyshow.fake.adapters.toStatusDto
import com.techullurgy.notemyshow.fake.adapters.toSummary
import com.techullurgy.notemyshow.show.domain.toDto
import com.techullurgy.notemyshow.theatre.domain.GeoPoint
import com.techullurgy.notemyshow.theatre.domain.toSummary
import io.ktor.http.HttpStatusCode
import kotlinx.datetime.LocalDate

/** Every real service's public controller, behind the gateway route that forwards to it. */
fun FakeBackend.services(): List<Service> = listOf(auth(), users(), movies(), theatres(), shows(), bookings(), payments())

private fun FakeBackend.auth() = service("auth-service", listOf("/api/v1/auth/**"), listOf("POST /api/v1/auth/**")) {
    post(ApiRoutes.Auth.REGISTER) { json(register(body<RegisterRequest>())) }
    post(ApiRoutes.Auth.LOGIN) { body<LoginRequest>().let { json(login(it.email, it.password)) } }
    post(ApiRoutes.Auth.OTP_REQUEST) { json(requestOtp.phoneLogin(body<OtpRequest>().phone)) }
    post(ApiRoutes.Auth.EMAIL_VERIFICATION_REQUEST) { json(requestOtp.emailVerification(body<EmailVerificationRequest>().email)) }
    post(ApiRoutes.Auth.OTP_VERIFY) { body<VerifyOtpRequest>().let { json(verifyOtp(OtpPurpose.PHONE_LOGIN, it.challengeId, it.code)) } }
    post(ApiRoutes.Auth.EMAIL_VERIFY) { body<VerifyOtpRequest>().let { json(verifyOtp(OtpPurpose.EMAIL_VERIFICATION, it.challengeId, it.code)) } }
    post(ApiRoutes.Auth.REFRESH) { json(refreshSession(body<RefreshTokenRequest>().refreshToken)) }
}

private fun FakeBackend.users() = service("user-service", listOf("/api/v1/users/**", "/api/v1/cities"), listOf("/api/v1/cities")) {
    get(ApiRoutes.Users.ME) { json(getProfile(jwt.userId).toDto()) }
    patch(ApiRoutes.Users.ME) {
        val userId = jwt.userId
        val body = body<UpdateProfileRequest>()
        json(updateProfile(userId, body.name, body.preferredCityId).toDto())
    }
    get(ApiRoutes.Cities.ROOT) { json(listCities()) }
}

private fun FakeBackend.movies() = service(
    "movie-service", listOf("/api/v1/movies", "/api/v1/movies/**"), listOf("GET /api/v1/movies", "GET /api/v1/movies/*"),
) {
    get(ApiRoutes.Movies.ROOT) { json(nowShowing(query("cityId"))) }
    get(ApiRoutes.Movies.BY_ID) { json(getMovie(path("movieId")).toDetails()) }
    post(ApiRoutes.Movies.ROOT) {
        val body = body<UpsertMovieRequest>()
        requireAdmin()
        json(upsertMovie(null, body).toDetails(), HttpStatusCode.Created)
    }
    put(ApiRoutes.Movies.BY_ID) {
        val body = body<UpsertMovieRequest>()
        requireAdmin()
        json(upsertMovie(path("movieId"), body).toDetails())
    }
}

private fun FakeBackend.theatres() = service(
    "theatre-service", listOf("/api/v1/theatres", "/api/v1/theatres/**"), listOf("GET /api/v1/theatres", "GET /api/v1/theatres/**"),
) {
    get(ApiRoutes.Theatres.ROOT) {
        val cityId = query("cityId")
        val lat = optionalDouble("lat")
        val lng = optionalDouble("lng")
        json(listTheatres(cityId, if (lat != null && lng != null) GeoPoint(lat, lng) else null))
    }
    get(ApiRoutes.Theatres.BY_ID) { json(getTheatre(path("theatreId")).toDetails()) }
    get(ApiRoutes.Theatres.SCREEN_LAYOUT) { json(getScreen(path("screenId")).layout) }
    post(ApiRoutes.Theatres.ROOT) {
        val body = body<CreateTheatreRequest>()
        requireAdmin()
        json(createTheatre(body).toSummary(), HttpStatusCode.Created)
    }
    post(ApiRoutes.Theatres.SCREENS) {
        val body = body<CreateScreenRequest>()
        requireAdmin()
        json(createScreen(body).toSummary(), HttpStatusCode.Created)
    }
}

private fun FakeBackend.shows() = service("show-service", listOf("/api/v1/shows", "/api/v1/shows/**"), listOf("GET /api/v1/shows/**")) {
    get(ApiRoutes.Shows.FOR_MOVIE) {
        val cityId = query("cityId")
        val date = query("date")
        json(showsForMovie(path("movieId"), cityId, LocalDate.parse(date)))
    }
    get(ApiRoutes.Shows.FOR_THEATRE) { json(showsForTheatre(path("theatreId"), LocalDate.parse(query("date")))) }
    get(ApiRoutes.Shows.SEAT_LAYOUT) { json(seatLayout(path("showId"))) }
    post(ApiRoutes.Shows.ROOT) {
        val body = body<CreateShowRequest>()
        requireAdmin()
        json(createShow(body).toDto(null), HttpStatusCode.Created)
    }
}

private fun FakeBackend.bookings() = service("booking-service", listOf("/api/v1/bookings", "/api/v1/bookings/**"), emptyList()) {
    post(ApiRoutes.Bookings.ROOT) {
        val body = body<CreateBookingRequest>()
        json(createBooking(jwt.userId, jwt.email, body.showId, body.seats).toDto(), HttpStatusCode.Created)
    }
    get(ApiRoutes.Bookings.ROOT) { json(listBookings(jwt.userId).map { it.toDto() }) }
    get(ApiRoutes.Bookings.BY_ID) { json(getBooking(jwt.userId, path("bookingId")).toDto()) }
    post(ApiRoutes.Bookings.CANCEL) { json(cancelBooking(jwt.userId, path("bookingId")).toDto()) }
}

private fun FakeBackend.payments() = service("payment-service", listOf("/api/v1/payments/**"), listOf("POST /api/v1/payments/webhooks/stripe")) {
    get(ApiRoutes.Payments.STATUS) { json(paymentStatus(jwt.userId, path("bookingId")).toStatusDto()) }
    post(ApiRoutes.Payments.WEBHOOK) {
        handleWebhook(rawJsonBody(), call.request.headers["Stripe-Signature"])
        Reply.Empty(HttpStatusCode.OK)
    }
    post(ApiRoutes.Payments.SIMULATE) {
        val body = body<SimulatePaymentRequest>()
        simulatePayment(jwt.userId, path("paymentIntentId"), body.succeeded)
        Reply.Empty(HttpStatusCode.NoContent)
    }
}
