package com.techullurgy.notemyshow.fake.store

import com.techullurgy.notemyshow.movie.domain.Movie
import com.techullurgy.notemyshow.movie.domain.MovieRepository
import com.techullurgy.notemyshow.theatre.domain.Screen
import com.techullurgy.notemyshow.theatre.domain.ScreenRepository
import com.techullurgy.notemyshow.theatre.domain.Theatre
import com.techullurgy.notemyshow.theatre.domain.TheatreRepository
import com.techullurgy.notemyshow.user.domain.UserProfile
import com.techullurgy.notemyshow.user.domain.UserProfileRepository
import com.techullurgy.notemyshow.fake.adapters.wire
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** user-service `user_profiles` table (Postgres). */
class InMemoryUserProfileRepository : UserProfileRepository {
    private val rows = LinkedHashMap<String, UserProfile>()
    private val mutex = Mutex()
    private val constraints = Constraints("user_profiles")

    override suspend fun findById(id: String) = mutex.withLock { rows[id] }

    override suspend fun existsByEmailOrPhone(email: String, phone: String) =
        mutex.withLock { rows.values.any { it.email == email || it.phone == phone } }

    override suspend fun insert(profile: UserProfile): UserProfile = mutex.withLock {
        check(profile, rows.values.toList())
        constraints.unique("id", profile.id in rows)
        rows[profile.id] = profile
        profile
    }

    /** Like Spring Data's update: an unknown id is an error. */
    override suspend fun update(profile: UserProfile): UserProfile = mutex.withLock {
        if (profile.id !in rows) throw DataIntegrityViolation("Failed to update table [user_profiles]; row with id ${profile.id} does not exist")
        check(profile, rows.values.filter { it.id != profile.id })
        rows[profile.id] = profile
        profile
    }

    private fun check(p: UserProfile, others: List<UserProfile>) = with(constraints) {
        maxLength("id", p.id, 64)
        maxLength("name", p.name, 120)
        maxLength("email", p.email, 254)
        maxLength("phone", p.phone, 20)
        maxLength("preferred_city_id", p.preferredCityId, 64)
        unique("email", others.any { it.email == p.email })
        unique("phone", others.any { it.phone == p.phone })
    }
}

/** movie-service `movies` collection (Mongo): save is an upsert, city ids are stored sorted. */
class InMemoryMovieRepository : MovieRepository {
    private val documents = LinkedHashMap<String, Movie>()
    private val mutex = Mutex()

    override suspend fun playingIn(cityId: String) = mutex.withLock { documents.values.filter { cityId in it.cityIds } }
    override suspend fun findById(id: String) = mutex.withLock { documents[id] }
    override suspend fun count(): Long = mutex.withLock { documents.size.toLong() }

    override suspend fun save(movie: Movie): Movie = mutex.withLock {
        val stored = movie.copy(cityIds = movie.cityIds.sorted().toSet())
        documents[movie.id] = stored
        stored
    }
}

/** theatre-service `theatres` table (Postgres). Amenities live in one `|`-separated column. */
class InMemoryTheatreRepository : TheatreRepository {
    private val rows = LinkedHashMap<String, Theatre>()
    private val mutex = Mutex()
    private val constraints = Constraints("theatres")

    override suspend fun inCity(cityId: String) = mutex.withLock { rows.values.filter { it.cityId == cityId } }
    override suspend fun findById(id: String) = mutex.withLock { rows[id] }
    override suspend fun count(): Long = mutex.withLock { rows.size.toLong() }

    override suspend fun insert(theatre: Theatre): Theatre = mutex.withLock {
        with(constraints) {
            maxLength("id", theatre.id, 96)
            maxLength("name", theatre.name, 160)
            maxLength("brand", theatre.brand, 120)
            maxLength("city_id", theatre.cityId, 64)
            maxLength("address", theatre.address, 300)
            unique("id", theatre.id in rows)
        }
        val stored = theatre.copy(amenities = theatre.amenities.joinToString("|").split("|").filter { it.isNotBlank() })
        rows[stored.id] = stored
        stored
    }
}

/** theatre-service `screens` collection (Mongo): save is an upsert. */
class InMemoryScreenRepository : ScreenRepository {
    private val documents = LinkedHashMap<String, Screen>()
    private val mutex = Mutex()

    override suspend fun forTheatre(theatreId: String) = mutex.withLock { documents.values.filter { it.theatreId == theatreId } }
    override suspend fun findById(id: String) = mutex.withLock { documents[id] }
    /** The layout is kept as a JSON string in Mongo, so it is stored and returned after a JSON round trip. */
    override suspend fun save(screen: Screen): Screen = mutex.withLock {
        val stored = screen.copy(layout = wire(screen.layout))
        documents[stored.id] = stored
        stored
    }
}
