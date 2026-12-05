package com.techullurgy.notemyshow.user.config

import com.techullurgy.notemyshow.user.data.PostgresUserProfileRepository
import com.techullurgy.notemyshow.user.data.SampleCityCatalog
import com.techullurgy.notemyshow.user.domain.CityCatalog
import com.techullurgy.notemyshow.user.domain.CreateProfileUseCase
import com.techullurgy.notemyshow.user.domain.GetProfileUseCase
import com.techullurgy.notemyshow.user.domain.IdGenerator
import com.techullurgy.notemyshow.user.domain.ListCitiesUseCase
import com.techullurgy.notemyshow.user.domain.MarkVerifiedUseCase
import com.techullurgy.notemyshow.user.domain.UpdateProfileUseCase
import com.techullurgy.notemyshow.user.domain.UserProfileRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate
import java.util.UUID

/** Composition root: binds domain ports to data adapters. */
@Configuration(proxyBeanMethods = false)
class UserWiring {
    @Bean fun userProfileRepository(template: R2dbcEntityTemplate): UserProfileRepository = PostgresUserProfileRepository(template)
    @Bean fun cityCatalog(): CityCatalog = SampleCityCatalog()
    @Bean fun idGenerator() = IdGenerator { UUID.randomUUID().toString() }

    @Bean fun getProfileUseCase(users: UserProfileRepository) = GetProfileUseCase(users)
    @Bean fun createProfileUseCase(users: UserProfileRepository, ids: IdGenerator) = CreateProfileUseCase(users, ids)
    @Bean fun updateProfileUseCase(get: GetProfileUseCase, users: UserProfileRepository, cities: CityCatalog) =
        UpdateProfileUseCase(get, users, cities)
    @Bean fun markVerifiedUseCase(get: GetProfileUseCase, users: UserProfileRepository) = MarkVerifiedUseCase(get, users)
    @Bean fun listCitiesUseCase(cities: CityCatalog) = ListCitiesUseCase(cities)
}
