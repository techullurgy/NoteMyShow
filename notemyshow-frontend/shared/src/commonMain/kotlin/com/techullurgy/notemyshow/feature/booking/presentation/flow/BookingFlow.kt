package com.techullurgy.notemyshow.feature.booking.presentation.flow

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.techullurgy.notemyshow.core.viewmodel.rememberComponentViewModelNavEntryDecorator
import com.techullurgy.notemyshow.core.navigation.BookingFlowRoute
import com.techullurgy.notemyshow.core.navigation.CheckoutRoute
import com.techullurgy.notemyshow.core.navigation.NavSavedStateConfiguration
import com.techullurgy.notemyshow.core.navigation.Navigator
import com.techullurgy.notemyshow.core.navigation.PaymentResultRoute
import com.techullurgy.notemyshow.core.navigation.SeatSelectionRoute
import com.techullurgy.notemyshow.feature.booking.domain.BookingSession
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutScreen
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.feature.booking.presentation.result.PaymentResultScreen
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionScreen
import org.koin.compose.scope.KoinScope
import org.koin.core.qualifier.named

const val BOOKING_SCOPE = "booking"

/**
 * Seats → checkout → result as a nested Nav3 graph. Everything inside resolves from a Koin scope
 * that owns the [BookingSession], so the steps share state without globals and the session is
 * dropped together with the flow.
 */
@Composable
fun BookingFlow(route: BookingFlowRoute, onExit: () -> Unit) {
    KoinScope(
        scopeDefinition = {
            val koin = this
            getOrCreateScope("$BOOKING_SCOPE:${route.showId}", named(BOOKING_SCOPE)).also { scope ->
                if (scope.getOrNull<BookingSession>() == null) {
                    scope.declare(BookingSession(route.showId, route.movieTitle, route.theatreName, koin.get<ShowRepository>()))
                }
            }
        },
    ) {
        val backStack = rememberNavBackStack(NavSavedStateConfiguration, SeatSelectionRoute)
        val navigator = remember(backStack) { Navigator(backStack) }
        NavDisplay(
            backStack = backStack,
            onBack = { if (!navigator.back()) onExit() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(rememberSaveableStateHolder()),
                rememberViewModelStoreNavEntryDecorator(),
                rememberComponentViewModelNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<SeatSelectionRoute> {
                    SeatSelectionScreen(onBack = onExit, onCheckout = { navigator.navigate(CheckoutRoute(it)) })
                }
                entry<CheckoutRoute> { key ->
                    CheckoutScreen(
                        bookingId = key.bookingId,
                        onBack = { navigator.back() },
                        onResult = { navigator.replaceTop(PaymentResultRoute(it)) },
                    )
                }
                entry<PaymentResultRoute> { key ->
                    PaymentResultScreen(
                        bookingId = key.bookingId,
                        onDone = onExit,
                        onTryAgain = { navigator.switchTo(SeatSelectionRoute) },
                    )
                }
            },
        )
    }
}
