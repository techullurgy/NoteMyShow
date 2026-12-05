package com.techullurgy.notemyshow.user.data

import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.common.sample.SampleCatalog
import com.techullurgy.notemyshow.user.domain.CityCatalog

/** Cities are reference data shared with the clients' demo mode. */
class SampleCityCatalog : CityCatalog {
    override suspend fun cities(): List<CityDto> = SampleCatalog.cities
}
