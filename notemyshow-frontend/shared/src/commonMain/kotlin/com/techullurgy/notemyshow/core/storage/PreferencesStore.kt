package com.techullurgy.notemyshow.core.storage

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class ThemeMode { System, Light, Dark }

/** User preferences that outlive a session (theme, selected city). */
class PreferencesStore(private val storage: KeyValueStorage) {

    val themeMode: StateFlow<ThemeMode>
        field = MutableStateFlow(
            storage.getString(THEME)?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.System
        )

    val cityId: StateFlow<String?>
        field = MutableStateFlow(storage.getString(CITY))

    fun setThemeMode(mode: ThemeMode) {
        storage.putString(THEME, mode.name)
        themeMode.value = mode
    }

    fun setCity(id: String) {
        storage.putString(CITY, id)
        cityId.value = id
    }

    private companion object {
        const val THEME = "nms.theme"
        const val CITY = "nms.city"
    }
}
