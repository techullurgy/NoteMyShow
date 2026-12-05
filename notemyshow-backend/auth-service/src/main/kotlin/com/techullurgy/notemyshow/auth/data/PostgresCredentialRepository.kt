package com.techullurgy.notemyshow.auth.data

import com.techullurgy.notemyshow.auth.domain.Credential
import com.techullurgy.notemyshow.auth.domain.CredentialRepository
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.data.annotation.Id
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate
import org.springframework.data.relational.core.mapping.Table
import org.springframework.data.relational.core.query.Criteria.where
import org.springframework.data.relational.core.query.Query.query

@Table("credentials")
data class CredentialEntity(
    @Id val userId: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val roles: String,
) {
    fun toDomain() = Credential(userId, email, phone, passwordHash, roles.split(",").filter { it.isNotBlank() }.toSet())

    companion object {
        fun from(c: Credential) = CredentialEntity(c.userId, c.email, c.phone, c.passwordHash, c.roles.sorted().joinToString(","))
    }
}

class PostgresCredentialRepository(private val template: R2dbcEntityTemplate) : CredentialRepository {

    override suspend fun findByEmail(email: String) = by("email", email)
    override suspend fun findByPhone(phone: String) = by("phone", phone)
    override suspend fun findById(userId: String) = by("user_id", userId)

    override suspend fun insert(credential: Credential): Credential =
        template.insert(CredentialEntity.from(credential)).awaitSingle().toDomain()

    private suspend fun by(column: String, value: String): Credential? =
        template.selectOne(query(where(column).`is`(value)), CredentialEntity::class.java).awaitSingleOrNull()?.toDomain()
}
