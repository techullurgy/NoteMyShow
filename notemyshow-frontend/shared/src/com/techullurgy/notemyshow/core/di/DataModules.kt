package com.techullurgy.notemyshow.core.di

import com.techullurgy.notemyshow.feature.auth.data.DemoAuthRepository
import com.techullurgy.notemyshow.feature.auth.data.RemoteAuthRepository
import com.techullurgy.notemyshow.feature.auth.domain.AuthRepository
import com.techullurgy.notemyshow.feature.booking.data.DemoBookingRepository
import com.techullurgy.notemyshow.feature.booking.data.RemoteBookingRepository
import com.techullurgy.notemyshow.feature.booking.data.RemotePaymentSimulator
import com.techullurgy.notemyshow.feature.booking.domain.BookingRepository
import com.techullurgy.notemyshow.feature.booking.domain.PaymentSimulator
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoCityRepository
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoMovieRepository
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoSeatLedger
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoShowRepository
import com.techullurgy.notemyshow.feature.catalog.data.demo.DemoTheatreRepository
import com.techullurgy.notemyshow.feature.catalog.data.remote.RemoteCityRepository
import com.techullurgy.notemyshow.feature.catalog.data.remote.RemoteMovieRepository
import com.techullurgy.notemyshow.feature.catalog.data.remote.RemoteShowRepository
import com.techullurgy.notemyshow.feature.catalog.data.remote.RemoteTheatreRepository
import com.techullurgy.notemyshow.feature.catalog.domain.CityRepository
import com.techullurgy.notemyshow.feature.catalog.domain.MovieRepository
import com.techullurgy.notemyshow.feature.catalog.domain.ShowRepository
import com.techullurgy.notemyshow.feature.catalog.domain.TheatreRepository
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.binds
import org.koin.dsl.module

/** Talks to the Spring Boot gateway. */
val remoteDataModule: Module = module {
    singleOf(::RemoteAuthRepository) binds arrayOf(AuthRepository::class)
    singleOf(::RemoteCityRepository) binds arrayOf(CityRepository::class)
    singleOf(::RemoteMovieRepository) binds arrayOf(MovieRepository::class)
    singleOf(::RemoteTheatreRepository) binds arrayOf(TheatreRepository::class)
    singleOf(::RemoteShowRepository) binds arrayOf(ShowRepository::class)
    singleOf(::RemoteBookingRepository) binds arrayOf(BookingRepository::class)
    singleOf(::RemotePaymentSimulator) binds arrayOf(PaymentSimulator::class)
}

/** Fully offline, fictional data: the app runs end-to-end with no backend. */
val demoDataModule: Module = module {
    singleOf(::DemoAuthRepository) binds arrayOf(AuthRepository::class)
    singleOf(::DemoCityRepository) binds arrayOf(CityRepository::class)
    singleOf(::DemoMovieRepository) binds arrayOf(MovieRepository::class)
    singleOf(::DemoTheatreRepository) binds arrayOf(TheatreRepository::class)
    singleOf(::DemoSeatLedger)
    singleOf(::DemoShowRepository) binds arrayOf(ShowRepository::class)
    singleOf(::DemoBookingRepository) binds arrayOf(BookingRepository::class, PaymentSimulator::class)
}
