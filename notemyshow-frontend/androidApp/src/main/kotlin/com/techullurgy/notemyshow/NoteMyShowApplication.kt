package com.techullurgy.notemyshow

import android.app.Application
import com.techullurgy.notemyshow.app.initKoin
import com.techullurgy.notemyshow.core.config.AppConfig
import com.techullurgy.notemyshow.core.config.defaultBaseUrl
import org.koin.android.ext.koin.androidContext

class NoteMyShowApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(AppConfig(baseUrl = defaultBaseUrl(), useDemoData = USE_DEMO_DATA)) {
            androidContext(this@NoteMyShowApplication)
        }
    }

    private companion object {
        /** Set to false to talk to the Spring Boot gateway (emulator: http://10.0.2.2:8080). */
        const val USE_DEMO_DATA = true
    }
}
