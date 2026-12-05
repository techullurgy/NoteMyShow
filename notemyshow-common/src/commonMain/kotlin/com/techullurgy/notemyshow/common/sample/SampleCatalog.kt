package com.techullurgy.notemyshow.common.sample

import com.techullurgy.notemyshow.common.dto.CastMemberDto
import com.techullurgy.notemyshow.common.dto.Certificate
import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.common.dto.MovieDetailsDto
import com.techullurgy.notemyshow.common.dto.MovieSummaryDto
import com.techullurgy.notemyshow.common.dto.ScreenSummaryDto
import com.techullurgy.notemyshow.common.dto.TheatreSummaryDto
import kotlinx.datetime.LocalDate

/** Fictional, copyright-free sample catalog: the clients' demo mode and the backend seeders share it. */
object SampleCatalog {

    val cities = listOf(
        CityDto("chennai", "Chennai", "Tamil Nadu", 13.0827, 80.2707, popular = true),
        CityDto("bengaluru", "Bengaluru", "Karnataka", 12.9716, 77.5946, popular = true),
        CityDto("mumbai", "Mumbai", "Maharashtra", 19.0760, 72.8777, popular = true),
        CityDto("delhi", "Delhi NCR", "Delhi", 28.6139, 77.2090, popular = true),
        CityDto("hyderabad", "Hyderabad", "Telangana", 17.3850, 78.4867, popular = true),
        CityDto("kochi", "Kochi", "Kerala", 9.9312, 76.2673),
    )

    private data class MovieSeed(
        val id: String, val title: String, val genres: List<String>, val languages: List<String>,
        val certificate: Certificate, val minutes: Int, val rating: Double, val votes: Long, val synopsis: String,
    )

    private val seeds = listOf(
        MovieSeed("ember-run", "Ember Run", listOf("Action", "Thriller"), listOf("Tamil", "Hindi"), Certificate.UA, 148, 8.7, 152_000,
            "A getaway driver with one night left on her contract races across a burning city to deliver a witness alive."),
        MovieSeed("last-monsoon", "The Last Monsoon", listOf("Drama", "Romance"), listOf("Malayalam", "Tamil"), Certificate.U, 132, 9.1, 88_400,
            "Two estranged siblings return to their flooded village and the boathouse that holds their father's secret."),
        MovieSeed("neon-tide", "Neon Tide", listOf("Sci-Fi", "Adventure"), listOf("English", "Hindi"), Certificate.UA, 156, 8.2, 241_000,
            "When the sea starts glowing, a marine biologist and a smuggler chase the signal to the bottom of the ocean."),
        MovieSeed("paper-kites", "Paper Kites", listOf("Family", "Comedy"), listOf("Hindi"), Certificate.U, 118, 7.9, 41_200,
            "A retired postman and his chaotic grandchildren enter the city's kite festival to save the family shop."),
        MovieSeed("silent-orbit", "Silent Orbit", listOf("Sci-Fi", "Drama"), listOf("English"), Certificate.UA, 141, 8.5, 176_000,
            "The last crew member aboard a decaying station must decide whether to answer a call from Earth."),
        MovieSeed("kaala-veedu", "Kaala Veedu", listOf("Horror", "Mystery"), listOf("Tamil", "Telugu"), Certificate.A, 124, 7.6, 63_900,
            "A family moves into an inherited mansion where every clock stops at 3:17 AM."),
        MovieSeed("street-sonata", "Street Sonata", listOf("Musical", "Drama"), listOf("Hindi", "English"), Certificate.U, 137, 8.0, 29_500,
            "A busker, a dabbawala and a dancer build an orchestra out of the city's noise."),
        MovieSeed("iron-ghats", "Iron Ghats", listOf("Action", "Drama"), listOf("Telugu", "Kannada"), Certificate.UA, 162, 8.3, 119_000,
            "A railway engineer takes on a mining cartel to keep the last mountain line running."),
    )

    val movies: List<MovieSummaryDto> = seeds.mapIndexed { index, s ->
        MovieSummaryDto(
            id = s.id, title = s.title, posterUrl = "", backdropUrl = "",
            genres = s.genres, languages = s.languages,
            formats = if (index % 3 == 0) listOf("2D", "IMAX", "4DX") else listOf("2D", "3D"),
            certificate = s.certificate, durationMinutes = s.minutes, rating = s.rating, votes = s.votes,
            releaseDate = LocalDate(2026, 11, 1 + index * 3),
        )
    }

    fun movieDetails(id: String): MovieDetailsDto? {
        val seed = seeds.firstOrNull { it.id == id } ?: return null
        return MovieDetailsDto(
            summary = movies.first { it.id == id },
            synopsis = seed.synopsis,
            cast = listOf("Aditi Rao", "Karthik Menon", "Zoya Merchant", "Ravi Varma", "Leela Iyer", "Arjun Das")
                .mapIndexed { i, name -> CastMemberDto(name, if (i == 0) "Lead" else "Actor") },
            crew = listOf(CastMemberDto("Meera Nair", "Director"), CastMemberDto("Sid Kumar", "Music"), CastMemberDto("J. Paul", "Cinematography")),
        )
    }

    private val brands = listOf("Aurora Multiplex", "Reel Royale", "Starline IMAX", "Vista Screens", "Lumen Cinemas")
    private val areas = listOf("Central Mall", "Lake View", "Tech Park", "Old Town", "Harbour Front")
    private val amenities = listOf(listOf("Recliners", "Food court"), listOf("Dolby Atmos", "Parking"), listOf("IMAX", "M-Ticket"), listOf("4K Laser"), listOf("Parking", "Wheelchair"))

    val theatres: List<TheatreSummaryDto> = cities.flatMap { city ->
        brands.mapIndexed { i, brand ->
            TheatreSummaryDto(
                id = "${city.id}-${brand.lowercase().replace(' ', '-')}",
                name = "$brand: ${areas[i]}",
                brand = brand,
                cityId = city.id,
                address = "${areas[i]}, ${city.name}",
                latitude = city.latitude + i * 0.01,
                longitude = city.longitude + i * 0.01,
                amenities = amenities[i],
                cancellationAvailable = i % 2 == 0,
                distanceKm = 1.4 + i * 2.3,
            )
        }
    }

    fun screens(theatreId: String): List<ScreenSummaryDto> = listOf(
        ScreenSummaryDto("$theatreId-s1", theatreId, "Audi 1", "2D", SampleSeatLayouts.grand.seatCount),
        ScreenSummaryDto("$theatreId-s2", theatreId, "Audi 2 • IMAX", "IMAX", SampleSeatLayouts.curved.seatCount),
        ScreenSummaryDto("$theatreId-s3", theatreId, "Gold Lounge", "4DX", SampleSeatLayouts.lounge.seatCount),
    )
}
