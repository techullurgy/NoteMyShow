package com.techullurgy.notemyshow.app

import com.techullurgy.notemyshow.core.config.AppConfig
import com.techullurgy.notemyshow.core.config.defaultBaseUrl
import com.techullurgy.notemyshow.core.di.appModules
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/** Called once by every platform entry point before [App] is shown. */
fun initKoin(
    config: AppConfig = AppConfig(baseUrl = defaultBaseUrl(), useDemoData = true),
    platform: KoinAppDeclaration = {},
) {
    startKoin {
        platform()
        modules(appModules(config))
    }
}
