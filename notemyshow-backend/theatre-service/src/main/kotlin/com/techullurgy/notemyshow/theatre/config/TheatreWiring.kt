package com.techullurgy.notemyshow.theatre.config

import com.techullurgy.notemyshow.platform.seed.SeedProperties
import com.techullurgy.notemyshow.theatre.data.MongoScreenRepository
import com.techullurgy.notemyshow.theatre.data.PostgresTheatreRepository
import com.techullurgy.notemyshow.theatre.data.SampleCityLocator
import com.techullurgy.notemyshow.theatre.data.SampleTheatreSeeder
import com.techullurgy.notemyshow.theatre.domain.CityLocator
import com.techullurgy.notemyshow.theatre.domain.CreateScreenUseCase
import com.techullurgy.notemyshow.theatre.domain.CreateTheatreUseCase
import com.techullurgy.notemyshow.theatre.domain.GetScreenUseCase
import com.techullurgy.notemyshow.theatre.domain.GetTheatreUseCase
import com.techullurgy.notemyshow.theatre.domain.ListTheatresUseCase
import com.techullurgy.notemyshow.theatre.domain.ScreenRepository
import com.techullurgy.notemyshow.theatre.domain.TheatreRepository
import kotlinx.coroutines.reactor.mono
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate
import java.util.UUID

@Configuration(proxyBeanMethods = false)
class TheatreWiring {
    private val ids: () -> String = { UUID.randomUUID().toString() }

    @Bean fun theatreRepository(template: R2dbcEntityTemplate): TheatreRepository = PostgresTheatreRepository(template)
    @Bean fun screenRepository(mongo: ReactiveMongoTemplate): ScreenRepository = MongoScreenRepository(mongo)
    @Bean fun cityLocator(): CityLocator = SampleCityLocator()

    @Bean fun listTheatresUseCase(theatres: TheatreRepository, cities: CityLocator) = ListTheatresUseCase(theatres, cities)
    @Bean fun getTheatreUseCase(theatres: TheatreRepository, screens: ScreenRepository) = GetTheatreUseCase(theatres, screens)
    @Bean fun getScreenUseCase(screens: ScreenRepository) = GetScreenUseCase(screens)
    @Bean fun createTheatreUseCase(theatres: TheatreRepository) = CreateTheatreUseCase(theatres, ids)
    @Bean fun createScreenUseCase(theatres: TheatreRepository, screens: ScreenRepository) =
        CreateScreenUseCase(theatres, screens, ids)

    @Bean
    fun theatreSeeder(theatres: TheatreRepository, screens: ScreenRepository, seed: SeedProperties) = ApplicationRunner {
        if (seed.enabled) mono { SampleTheatreSeeder(theatres, screens).seedIfEmpty() }.block()
    }
}
