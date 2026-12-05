package com.techullurgy.notemyshow.core.di

import com.techullurgy.notemyshow.core.storage.KeyValueStorage
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

private class UserDefaultsStorage : KeyValueStorage {
    private val defaults = NSUserDefaults.standardUserDefaults
    override fun getString(key: String): String? = defaults.stringForKey(key)
    override fun putString(key: String, value: String?) {
        if (value == null) defaults.removeObjectForKey(key) else defaults.setObject(value, key)
    }
}

actual val platformModule = module {
    single<HttpClientEngine> { Darwin.create() }
    single<KeyValueStorage> { UserDefaultsStorage() }
}
