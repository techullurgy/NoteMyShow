package com.techullurgy.notemyshow.theatre.data

import com.techullurgy.notemyshow.common.responses.SeatLayoutResponse
import com.techullurgy.notemyshow.common.sample.SampleCatalog
import com.techullurgy.notemyshow.common.sample.SampleSeatLayouts
import com.techullurgy.notemyshow.theatre.domain.CityLocator
import com.techullurgy.notemyshow.theatre.domain.GeoPoint
import com.techullurgy.notemyshow.theatre.domain.Screen
import com.techullurgy.notemyshow.theatre.domain.ScreenRepository
import com.techullurgy.notemyshow.theatre.domain.SeatLayoutValidator
import com.techullurgy.notemyshow.theatre.domain.Theatre
import com.techullurgy.notemyshow.theatre.domain.TheatreRepository
import org.slf4j.LoggerFactory

/** Loads the shared sample theatres with three screens each (same ids as the clients' demo mode). */
class SampleTheatreSeeder(private val theatres: TheatreRepository, private val screens: ScreenRepository) {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun seedIfEmpty() {
        if (theatres.count() > 0) return
        SampleCatalog.theatres.forEach { t ->
            theatres.insert(
                Theatre(t.id, t.name, t.brand, t.cityId, t.address, t.latitude, t.longitude, t.amenities, t.cancellationAvailable),
            )
            SampleCatalog.screens(t.id).forEachIndexed { index, summary ->
                val template = SampleSeatLayouts.forScreen(index)
                val layout = SeatLayoutResponse(template.rows, template.cols, template.cells, template.sections)
                SeatLayoutValidator.validate(layout)
                screens.save(Screen(summary.id, t.id, summary.name, summary.format, layout))
            }
        }
        log.info("Seeded {} sample theatres", SampleCatalog.theatres.size)
    }
}

class SampleCityLocator : CityLocator {
    override suspend fun centreOf(cityId: String): GeoPoint? =
        SampleCatalog.cities.firstOrNull { it.id == cityId }?.let { GeoPoint(it.latitude, it.longitude) }
}
