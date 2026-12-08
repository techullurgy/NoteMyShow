package com.techullurgy.notemyshow.core.di

import com.techullurgy.notemyshow.core.storage.KeyValueStorage
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import org.koin.dsl.module
import java.util.prefs.Preferences

private class JvmPreferencesStorage : KeyValueStorage {
    private val prefs = Preferences.userRoot().node("com/techullurgy/notemyshow")
    override fun getString(key: String): String? = prefs.get(key, null)
    override fun putString(key: String, value: String?) {
        if (value == null) prefs.remove(key) else prefs.put(key, value)
    }
}

actual val platformModule = module {
    single<HttpClientEngine> { CIO.create() }
    single<KeyValueStorage> { JvmPreferencesStorage() }
}
