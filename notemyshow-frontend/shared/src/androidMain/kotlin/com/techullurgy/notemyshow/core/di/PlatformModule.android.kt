package com.techullurgy.notemyshow.core.di

import android.content.Context
import com.techullurgy.notemyshow.core.storage.KeyValueStorage
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private class SharedPreferencesStorage(context: Context) : KeyValueStorage {
    private val prefs = context.getSharedPreferences("notemyshow", Context.MODE_PRIVATE)
    override fun getString(key: String): String? = prefs.getString(key, null)
    override fun putString(key: String, value: String?) {
        prefs.edit().apply { if (value == null) remove(key) else putString(key, value) }.apply()
    }
}

actual val platformModule = module {
    single<HttpClientEngine> { OkHttp.create() }
    single<KeyValueStorage> { SharedPreferencesStorage(androidContext()) }
}
