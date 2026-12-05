package com.techullurgy.notemyshow.core.di

import com.techullurgy.notemyshow.feature.auth.domain.CredentialValidator
import com.techullurgy.notemyshow.feature.auth.domain.LoginUseCase
import com.techullurgy.notemyshow.feature.auth.domain.LogoutUseCase
import com.techullurgy.notemyshow.feature.auth.domain.RegisterUseCase
import com.techullurgy.notemyshow.feature.auth.domain.RequestPhoneOtpUseCase
import com.techullurgy.notemyshow.feature.auth.domain.ResendOtpUseCase
import com.techullurgy.notemyshow.feature.auth.domain.VerifyOtpUseCase
import com.techullurgy.notemyshow.feature.booking.domain.AwaitBookingConfirmationUseCase
import com.techullurgy.notemyshow.feature.booking.domain.CancelBookingUseCase
import com.techullurgy.notemyshow.feature.booking.domain.CreateBookingUseCase
import com.techullurgy.notemyshow.feature.booking.domain.GetBookingUseCase
import com.techullurgy.notemyshow.feature.booking.domain.SeatSelectionPolicy
import com.techullurgy.notemyshow.feature.catalog.domain.GetBookableDatesUseCase
import com.techullurgy.notemyshow.feature.catalog.domain.ObserveSelectedCityUseCase
import com.techullurgy.notemyshow.feature.catalog.domain.SelectCityUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule = module {
    factoryOf(::CredentialValidator)
    factoryOf(::LoginUseCase)
    factoryOf(::RegisterUseCase)
    factoryOf(::RequestPhoneOtpUseCase)
    factoryOf(::ResendOtpUseCase)
    factoryOf(::VerifyOtpUseCase)
    factoryOf(::LogoutUseCase)

    factoryOf(::ObserveSelectedCityUseCase)
    factoryOf(::SelectCityUseCase)
    factory { GetBookableDatesUseCase(get()) }

    factoryOf(::SeatSelectionPolicy)
    factoryOf(::CreateBookingUseCase)
    factoryOf(::GetBookingUseCase)
    factoryOf(::CancelBookingUseCase)
    factory { AwaitBookingConfirmationUseCase(get()) }
}
