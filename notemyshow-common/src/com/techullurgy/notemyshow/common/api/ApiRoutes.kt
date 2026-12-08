package com.techullurgy.notemyshow.common.api

/**
 * Public HTTP routes (as exposed by the gateway). Shared so client and server never drift.
 */
object ApiRoutes {
    const val BASE = "/api/v1"

    object Auth {
        const val ROOT = "$BASE/auth"
        const val REGISTER = "$ROOT/register"
        const val LOGIN = "$ROOT/login"
        const val OTP_REQUEST = "$ROOT/otp/request"
        const val OTP_VERIFY = "$ROOT/otp/verify"
        const val EMAIL_VERIFICATION_REQUEST = "$ROOT/email/verification"
        const val EMAIL_VERIFY = "$ROOT/email/verify"
        const val REFRESH = "$ROOT/refresh"
    }

    object Users {
        const val ME = "$BASE/users/me"
    }

    object Cities {
        const val ROOT = "$BASE/cities"
    }

    object Movies {
        const val ROOT = "$BASE/movies"
        const val BY_ID = "$ROOT/{movieId}"
        fun byId(id: String) = "$ROOT/$id"
    }

    object Theatres {
        const val ROOT = "$BASE/theatres"
        const val BY_ID = "$ROOT/{theatreId}"
        const val SCREENS = "$ROOT/screens"
        const val SCREEN_LAYOUT = "$ROOT/screens/{screenId}/layout"
        fun byId(id: String) = "$ROOT/$id"
        fun screenLayout(screenId: String) = "$ROOT/screens/$screenId/layout"
    }

    object Shows {
        const val ROOT = "$BASE/shows"
        const val BY_ID = "$ROOT/{showId}"
        const val SEAT_LAYOUT = "$ROOT/{showId}/seats"
        const val FOR_MOVIE = "$ROOT/movie/{movieId}"
        const val FOR_THEATRE = "$ROOT/theatre/{theatreId}"
        fun byId(id: String) = "$ROOT/$id"
        fun seatLayout(showId: String) = "$ROOT/$showId/seats"
        fun forMovie(movieId: String) = "$ROOT/movie/$movieId"
        fun forTheatre(theatreId: String) = "$ROOT/theatre/$theatreId"
    }

    object Bookings {
        const val ROOT = "$BASE/bookings"
        const val BY_ID = "$ROOT/{bookingId}"
        const val CANCEL = "$ROOT/{bookingId}/cancel"
        fun byId(id: String) = "$ROOT/$id"
        fun cancel(id: String) = "$ROOT/$id/cancel"
    }

    object Payments {
        const val ROOT = "$BASE/payments"
        const val STATUS = "$ROOT/booking/{bookingId}"
        const val WEBHOOK = "$ROOT/webhooks/stripe"
        /** Test-mode only: settles an intent without a card, for clients without the Stripe SDK. */
        const val SIMULATE = "$ROOT/intents/{paymentIntentId}/simulate"
        fun status(bookingId: String) = "$ROOT/booking/$bookingId"
        fun simulate(paymentIntentId: String) = "$ROOT/intents/$paymentIntentId/simulate"
    }

    /** Service-to-service routes; never exposed through the gateway. */
    object Internal {
        const val ROOT = "/internal/v1"
        const val SEAT_LOCKS = "$ROOT/shows/{showId}/seat-locks"
        const val SEAT_CONFIRM = "$ROOT/shows/{showId}/seat-locks/confirm"
        const val SEAT_RELEASE = "$ROOT/shows/{showId}/seat-locks/release"
        const val PAYMENT_INTENTS = "$ROOT/payments/intents"
        const val PAYMENT_INTENT_CANCEL = "$ROOT/payments/intents/{paymentIntentId}/cancel"
        const val PAYMENT_INTENT_REFUND = "$ROOT/payments/intents/{paymentIntentId}/refund"
        const val PAYMENT_OUTCOME = "$ROOT/bookings/payment-outcome"
        const val NOTIFICATIONS = "$ROOT/notifications"
        const val SHOW_SNAPSHOT = "$ROOT/shows/{showId}"
        const val USERS = "$ROOT/users"
        const val USER_BY_ID = "$ROOT/users/{userId}"
        const val USER_VERIFIED = "$ROOT/users/{userId}/verified"
        fun seatLocks(showId: String) = "$ROOT/shows/$showId/seat-locks"
        fun seatConfirm(showId: String) = "$ROOT/shows/$showId/seat-locks/confirm"
        fun seatRelease(showId: String) = "$ROOT/shows/$showId/seat-locks/release"
        fun showSnapshot(showId: String) = "$ROOT/shows/$showId"
        fun paymentIntentCancel(paymentIntentId: String) = "$ROOT/payments/intents/$paymentIntentId/cancel"
        fun paymentIntentRefund(paymentIntentId: String) = "$ROOT/payments/intents/$paymentIntentId/refund"
        fun userById(userId: String) = "$ROOT/users/$userId"
        fun userVerified(userId: String) = "$ROOT/users/$userId/verified"
    }
}
