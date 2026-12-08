package com.techullurgy.notemyshow.core.config

/**
 * Runtime configuration.
 *
 * [useDemoData] swaps every remote repository for an in-memory implementation (Open/Closed:
 * no screen or use case changes), so the app is fully explorable without the backend running.
 */
data class AppConfig(
    val baseUrl: String,
    val useDemoData: Boolean,
    val holdDurationSeconds: Long = 8 * 60,
)

expect fun defaultBaseUrl(): String
