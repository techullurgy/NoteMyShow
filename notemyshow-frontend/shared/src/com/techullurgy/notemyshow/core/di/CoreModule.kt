package com.techullurgy.notemyshow.core.di

import com.techullurgy.notemyshow.core.config.AppConfig
import com.techullurgy.notemyshow.core.format.AppClock
import com.techullurgy.notemyshow.core.format.SystemAppClock
import com.techullurgy.notemyshow.core.network.AppJson
import com.techullurgy.notemyshow.core.network.HttpClientFactory
import com.techullurgy.notemyshow.core.storage.PersistentSessionStore
import com.techullurgy.notemyshow.core.storage.PreferencesStore
import com.techullurgy.notemyshow.core.storage.SessionStore
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

fun coreModule(config: AppConfig): Module = module {
    single { config }
    single { AppJson }
    single<AppClock> { SystemAppClock }
    singleOf(::PreferencesStore)
    singleOf(::PersistentSessionStore) bind SessionStore::class
    singleOf(::HttpClientFactory)
    single<HttpClient> { get<HttpClientFactory>().create() }
}
