package com.techullurgy.notemyshow.core.di

import org.koin.core.module.Module

/**
 * Per-platform bindings: [io.ktor.client.engine.HttpClientEngine] and
 * [com.techullurgy.notemyshow.core.storage.KeyValueStorage].
 */
expect val platformModule: Module
