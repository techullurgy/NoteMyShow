package com.techullurgy.notemyshow.core.di

import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginViewModel
import com.techullurgy.notemyshow.feature.auth.presentation.phone.PhoneLoginViewModel
import com.techullurgy.notemyshow.feature.auth.presentation.register.RegisterViewModel
import com.techullurgy.notemyshow.feature.auth.presentation.verify.VerifyOtpViewModel
import com.techullurgy.notemyshow.feature.booking.presentation.checkout.CheckoutViewModel
import com.techullurgy.notemyshow.feature.booking.presentation.flow.BOOKING_SCOPE
import com.techullurgy.notemyshow.feature.booking.presentation.result.PaymentResultViewModel
import com.techullurgy.notemyshow.feature.booking.presentation.seats.SeatSelectionViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.city.CityPickerViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityLabelViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.common.CityTheatresViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.common.NowShowingViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.moviedetails.MovieDetailsViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.movies.MoviesViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.showpicker.ShowPickerViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails.TheatreInfoViewModel
import com.techullurgy.notemyshow.feature.catalog.presentation.theatredetails.TheatreShowsViewModel
import com.techullurgy.notemyshow.feature.profile.presentation.ProfileViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val presentationModule = module {
    // Auth
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::PhoneLoginViewModel)
    viewModel { p -> VerifyOtpViewModel(p.get(), p.get(), get(), get()) }

    // Catalog (screen and component ViewModels)
    viewModelOf(::NowShowingViewModel)
    viewModelOf(::CityTheatresViewModel)
    viewModelOf(::CityLabelViewModel)
    viewModelOf(::MoviesViewModel)
    viewModelOf(::CityPickerViewModel)
    viewModel { p -> MovieDetailsViewModel(p.get(), get()) }
    viewModel { p -> ShowPickerViewModel(p.get(), get(), get(), get()) }
    viewModel { p -> TheatreInfoViewModel(p.get(), get()) }
    viewModel { p -> TheatreShowsViewModel(p.get(), get(), get()) }

    viewModelOf(::ProfileViewModel)

    // Booking flow: resolved inside the flow's scope, which provides the BookingSession.
    scope(named(BOOKING_SCOPE)) {
        viewModelOf(::SeatSelectionViewModel)
        viewModel { p -> CheckoutViewModel(p.get(), get(), get(), get(), get(), get()) }
        viewModel { p -> PaymentResultViewModel(p.get(), get(), get()) }
    }
}
