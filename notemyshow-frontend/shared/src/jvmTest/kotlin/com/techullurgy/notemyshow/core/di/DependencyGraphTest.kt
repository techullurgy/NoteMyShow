package com.techullurgy.notemyshow.core.di

import com.techullurgy.notemyshow.core.config.AppConfig
import com.techullurgy.notemyshow.core.storage.InMemoryKeyValueStorage
import com.techullurgy.notemyshow.core.storage.KeyValueStorage
import com.techullurgy.notemyshow.feature.auth.data.DemoAuthRepository
import com.techullurgy.notemyshow.feature.auth.data.RemoteAuthRepository
import com.techullurgy.notemyshow.feature.auth.domain.AuthRepository
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginViewModel
import com.techullurgy.notemyshow.feature.auth.presentation.phone.PhoneLoginViewModel
import com.techullurgy.notemyshow.feature.auth.presentation.register.RegisterViewModel
import com.techullurgy.notemyshow.feature.auth.presentation.verify.VerifyOtpViewModel
import com.techullurgy.notemyshow.feature.booking.data.DemoBookingRepository
import com.techullurgy.notemyshow.feature.booking.domain.BookingRepository
import com.techullurgy.notemyshow.feature.booking.domain.BookingSession
import com.techullurgy.notemyshow.feature.booking.domain.PaymentSimulator
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutViewModel
import com.techullurgy.notemyshow.feature.booking.presentation.flow.BOOKING_SCOPE
import com.techullurgy.notemyshow.feature.booking.presentation.result.PaymentResultViewModel
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionViewModel
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityLabelViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieDetailsViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.showpicker.ShowPickerViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails.TheatreInfoViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails.TheatreShowsViewModel
import com.techullurgy.notemyshow.feature.profile.presentation.ProfileViewModel
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.MainDispatcherTest
import org.koin.core.Koin
import org.koin.core.parameter.parametersOf
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertSame

/** Resolves every screen's ViewModel from the real module list, so a missing binding fails here, not at runtime. */
class DependencyGraphTest : MainDispatcherTest() {
    private val apps = mutableListOf<org.koin.core.KoinApplication>()

    private fun graph(demo: Boolean): Koin = koinApplication {
        allowOverride(true)
        // Never touch the developer's real java.util.prefs during tests.
        modules(appModules(AppConfig("https://api.test", useDemoData = demo)) + module { single<KeyValueStorage> { InMemoryKeyValueStorage() } })
    }.also(apps::add).koin

    @AfterTest
    fun close() = apps.forEach { it.close() }

    @Test
    fun demoConfigurationUsesDemoRepositories() {
        val koin = graph(demo = true)

        assertIs<DemoAuthRepository>(koin.get<AuthRepository>())
        assertIs<DemoBookingRepository>(koin.get<BookingRepository>())
        // One demo store answers both roles, so a simulated payment settles the same booking.
        assertSame<Any>(koin.get<BookingRepository>(), koin.get<PaymentSimulator>())
    }

    @Test
    fun remoteConfigurationUsesRemoteRepositories() {
        val koin = graph(demo = false)

        assertIs<RemoteAuthRepository>(koin.get<AuthRepository>())
        assertNotNull(koin.get<PaymentSimulator>())
    }

    @Test
    fun everyScreenViewModelResolvesInBothConfigurations() {
        for (demo in listOf(true, false)) {
            val koin = graph(demo)
            koin.get<LoginViewModel>()
            koin.get<RegisterViewModel>()
            koin.get<PhoneLoginViewModel>()
            koin.get<VerifyOtpViewModel> { parametersOf(Fixtures.emailChallenge, "a@b.co") }
            koin.get<MoviesViewModel>()
            koin.get<CityLabelViewModel>()
            koin.get<ProfileViewModel>()
            koin.get<MovieDetailsViewModel> { parametersOf("m1") }
            koin.get<ShowPickerViewModel> { parametersOf("m1") }
            koin.get<TheatreInfoViewModel> { parametersOf("t1") }
            koin.get<TheatreShowsViewModel> { parametersOf("t1") }

            val scope = koin.createScope("$BOOKING_SCOPE:test", named(BOOKING_SCOPE))
            scope.declare(BookingSession(Fixtures.show.id, "Movie", "Cinema", koin.get<ShowRepository>()))
            scope.get<SeatSelectionViewModel>()
            scope.get<CheckoutViewModel> { parametersOf("NMS1") }
            scope.get<PaymentResultViewModel> { parametersOf("NMS1") }
            scope.close()
        }
    }
}
