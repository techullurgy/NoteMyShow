package com.techullurgy.notemyshow.feature.catalog.domain

import com.techullurgy.notemyshow.core.storage.PreferencesStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The city drives every catalog query; falls back to a sensible default. */
class ObserveSelectedCityUseCase(private val preferences: PreferencesStore) {
    operator fun invoke(): Flow<String> = preferences.cityId.map { it ?: DEFAULT_CITY_ID }

    companion object {
        const val DEFAULT_CITY_ID = "chennai"
    }
}

class SelectCityUseCase(private val preferences: PreferencesStore) {
    operator fun invoke(cityId: String) = preferences.setCity(cityId)
}
