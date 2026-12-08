package com.techullurgy.notemyshow.core.di

import com.techullurgy.notemyshow.core.config.AppConfig
import org.koin.core.module.Module

/** Data sources are chosen by configuration only (Open/Closed): screens never know which. */
fun appModules(config: AppConfig): List<Module> = listOf(
    platformModule,
    coreModule(config),
    if (config.useDemoData) demoDataModule else remoteDataModule,
    domainModule,
    presentationModule,
)
