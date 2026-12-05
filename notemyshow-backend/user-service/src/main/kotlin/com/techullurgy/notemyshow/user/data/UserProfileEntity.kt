package com.techullurgy.notemyshow.user.data

import com.techullurgy.notemyshow.user.domain.UserProfile
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table

@Table("user_profiles")
data class UserProfileEntity(
    @Id val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val emailVerified: Boolean,
    val phoneVerified: Boolean,
    val preferredCityId: String?,
) {
    fun toDomain() = UserProfile(id, name, email, phone, emailVerified, phoneVerified, preferredCityId)

    companion object {
        fun from(p: UserProfile) = UserProfileEntity(p.id, p.name, p.email, p.phone, p.emailVerified, p.phoneVerified, p.preferredCityId)
    }
}
