package com.techullurgy.notemyshow.show.config

import com.techullurgy.notemyshow.platform.client.InternalClientFactory
import com.techullurgy.notemyshow.platform.seed.SeedProperties
import com.techullurgy.notemyshow.show.data.CachingMovieDirectory
import com.techullurgy.notemyshow.show.data.MongoSeatMapRepository
import com.techullurgy.notemyshow.show.data.PostgresShowRepository
import com.techullurgy.notemyshow.show.data.RedisSeatLockStore
import com.techullurgy.notemyshow.show.data.RemoteMovieDirectory
import com.techullurgy.notemyshow.show.data.RemoteTheatreDirectory
import com.techullurgy.notemyshow.show.data.SampleScheduleSeeder
import com.techullurgy.notemyshow.show.domain.*
import kotlinx.coroutines.reactor.mono
import kotlinx.datetime.TimeZone
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.redis.core.ReactiveStringRedisTemplate
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.annotation.Scheduled
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

@ConfigurationProperties("nms.shows")
data class ShowProperties(
    val zone: String = "Asia/Kolkata",
    val theatreServiceUrl: String = "http://localhost:8084",
    val movieServiceUrl: String = "http://localhost:8083",
)

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@EnableConfigurationProperties(ShowProperties::class)
class ShowWiring {
    @Bean fun showCalendar(p: ShowProperties) = ShowCalendar(TimeZone.of(p.zone))
    @Bean fun showRepository(db: DatabaseClient): ShowRepository = PostgresShowRepository(db)
    @Bean fun seatMapRepository(mongo: ReactiveMongoTemplate): SeatMapRepository = MongoSeatMapRepository(mongo)
    @Bean fun seatLockStore(redis: ReactiveStringRedisTemplate): SeatLockStore = RedisSeatLockStore(redis)
    @Bean fun theatreDirectory(clients: InternalClientFactory, p: ShowProperties): TheatreDirectory =
        RemoteTheatreDirectory(clients.create(p.theatreServiceUrl))
    @Bean fun movieDirectory(clients: InternalClientFactory, p: ShowProperties, clock: Clock): MovieDirectory =
        CachingMovieDirectory(RemoteMovieDirectory(clients.create(p.movieServiceUrl)), 5.minutes, clock)
    @Bean fun seatMapLoader(seatMaps: SeatMapRepository) = SeatMapLoader(seatMaps)

    @Bean fun showsForMovie(s: ShowRepository, m: SeatMapRepository, t: TheatreDirectory, c: ShowCalendar, clock: Clock) =
        ShowsForMovieUseCase(s, m, t, c, clock)
    @Bean fun showsForTheatre(s: ShowRepository, m: SeatMapRepository, d: MovieDirectory, c: ShowCalendar, clock: Clock) =
        ShowsForTheatreUseCase(s, m, d, c, clock)
    @Bean fun seatLayout(s: ShowRepository, l: SeatMapLoader, locks: SeatLockStore) = GetSeatLayoutUseCase(s, l, locks)
    @Bean fun getShow(s: ShowRepository) = GetShowUseCase(s)
    @Bean fun createShow(s: ShowRepository, m: SeatMapRepository, t: TheatreDirectory, d: MovieDirectory, clock: Clock) =
        CreateShowUseCase(s, m, t, d, clock) { UUID.randomUUID().toString() }
    @Bean fun lockSeats(s: ShowRepository, l: SeatMapLoader, locks: SeatLockStore, clock: Clock) = LockSeatsUseCase(s, l, locks, clock)
    @Bean fun confirmSeats(l: SeatMapLoader, m: SeatMapRepository, locks: SeatLockStore) = ConfirmSeatsUseCase(l, m, locks)
    @Bean fun releaseSeats(locks: SeatLockStore) = ReleaseSeatsUseCase(locks)

    @Bean fun sampleScheduleSeeder(s: ShowRepository, m: SeatMapRepository, c: ShowCalendar, clock: Clock) =
        SampleScheduleSeeder(s, m, c, clock)
}

/** Rolls the sample week forward: at startup and every few hours. */
@Configuration(proxyBeanMethods = false)
class SampleScheduleJob(private val seeder: SampleScheduleSeeder, private val seed: SeedProperties) {
    @Scheduled(initialDelay = 0, fixedDelayString = "PT6H")
    fun run() {
        if (seed.enabled) mono { seeder.seed() }.block()
    }
}
