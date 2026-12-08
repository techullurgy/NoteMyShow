package com.techullurgy.notemyshow.core.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import com.techullurgy.notemyshow.common.dto.OtpChallenge
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/* ---------- Auth graph ---------- */
@Serializable data object LoginRoute : NavKey
@Serializable data object RegisterRoute : NavKey
@Serializable data object PhoneLoginRoute : NavKey
@Serializable data class VerifyOtpRoute(val challenge: OtpChallenge, val destination: String) : NavKey

/* ---------- Main graph ---------- */
/** Destinations reachable from the adaptive navigation suite. */
@Serializable sealed interface TopLevelRoute : NavKey
@Serializable data object HomeRoute : TopLevelRoute
@Serializable data object MoviesRoute : TopLevelRoute
@Serializable data object TheatresRoute : TopLevelRoute
@Serializable data object ProfileRoute : TopLevelRoute

@Serializable data class MovieDetailsRoute(val movieId: String) : NavKey
@Serializable data class TheatreDetailsRoute(val theatreId: String) : NavKey
@Serializable data class ShowPickerRoute(val movieId: String, val movieTitle: String) : NavKey
@Serializable data object CityPickerRoute : NavKey

/** Hosts the nested booking flow; its Koin scope lives exactly as long as this entry. */
@Serializable
data class BookingFlowRoute(val showId: String, val movieTitle: String, val theatreName: String) : NavKey

/* ---------- Booking graph (nested) ---------- */
@Serializable data object SeatSelectionRoute : NavKey
@Serializable data class CheckoutRoute(val bookingId: String) : NavKey
@Serializable data class PaymentResultRoute(val bookingId: String) : NavKey

/** Polymorphic registration required by non-Android back stack persistence. */
val NavSavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(LoginRoute::class)
            subclass(RegisterRoute::class)
            subclass(PhoneLoginRoute::class)
            subclass(VerifyOtpRoute::class)
            subclass(HomeRoute::class)
            subclass(MoviesRoute::class)
            subclass(TheatresRoute::class)
            subclass(ProfileRoute::class)
            subclass(MovieDetailsRoute::class)
            subclass(TheatreDetailsRoute::class)
            subclass(ShowPickerRoute::class)
            subclass(CityPickerRoute::class)
            subclass(BookingFlowRoute::class)
            subclass(SeatSelectionRoute::class)
            subclass(CheckoutRoute::class)
            subclass(PaymentResultRoute::class)
        }
    }
}
