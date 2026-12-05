package com.techullurgy.notemyshow.user.data

import com.techullurgy.notemyshow.user.domain.UserProfile
import com.techullurgy.notemyshow.user.domain.UserProfileRepository
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate
import org.springframework.data.relational.core.query.Criteria.where
import org.springframework.data.relational.core.query.Query.query

class PostgresUserProfileRepository(private val template: R2dbcEntityTemplate) : UserProfileRepository {

    override suspend fun findById(id: String): UserProfile? =
        template.selectOne(query(where("id").`is`(id)), UserProfileEntity::class.java).awaitSingleOrNull()?.toDomain()

    override suspend fun existsByEmailOrPhone(email: String, phone: String): Boolean =
        template.exists(query(where("email").`is`(email).or("phone").`is`(phone)), UserProfileEntity::class.java).awaitSingle()

    override suspend fun insert(profile: UserProfile): UserProfile =
        template.insert(UserProfileEntity.from(profile)).awaitSingle().toDomain()

    override suspend fun update(profile: UserProfile): UserProfile =
        template.update(UserProfileEntity.from(profile)).awaitSingle().toDomain()
}
