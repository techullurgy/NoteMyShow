package com.techullurgy.notemyshow.movie.config

import com.techullurgy.notemyshow.movie.data.MongoMovieRepository
import com.techullurgy.notemyshow.movie.data.SampleMovieSeeder
import com.techullurgy.notemyshow.movie.domain.GetMovieUseCase
import com.techullurgy.notemyshow.movie.domain.ListNowShowingUseCase
import com.techullurgy.notemyshow.movie.domain.MovieRepository
import com.techullurgy.notemyshow.movie.domain.UpsertMovieUseCase
import com.techullurgy.notemyshow.platform.seed.SeedProperties
import kotlinx.coroutines.reactor.mono
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.mongodb.core.ReactiveMongoTemplate

@Configuration(proxyBeanMethods = false)
class MovieWiring {
    @Bean fun movieRepository(mongo: ReactiveMongoTemplate): MovieRepository = MongoMovieRepository(mongo)

    @Bean fun listNowShowingUseCase(movies: MovieRepository) = ListNowShowingUseCase(movies)
    @Bean fun getMovieUseCase(movies: MovieRepository) = GetMovieUseCase(movies)
    @Bean fun upsertMovieUseCase(movies: MovieRepository) = UpsertMovieUseCase(movies) { title ->
        title.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
    }

    @Bean
    fun movieSeeder(movies: MovieRepository, seed: SeedProperties) = ApplicationRunner {
        if (seed.enabled) mono { SampleMovieSeeder(movies).seedIfEmpty() }.block()
    }
}
