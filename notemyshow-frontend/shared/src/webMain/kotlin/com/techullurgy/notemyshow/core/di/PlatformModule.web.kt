package com.techullurgy.notemyshow.core.di

import com.techullurgy.notemyshow.core.storage.InMemoryKeyValueStorage
import com.techullurgy.notemyshow.core.storage.KeyValueStorage
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.js.Js
import org.koin.dsl.module

actual val platformModule = module {
    single<HttpClientEngine> { Js.create() }
    single<KeyValueStorage> { InMemoryKeyValueStorage() }
}
