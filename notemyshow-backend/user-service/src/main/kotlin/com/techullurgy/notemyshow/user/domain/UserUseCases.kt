package com.techullurgy.notemyshow.user.domain

import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.platform.error.DomainException
import com.techullurgy.notemyshow.platform.error.ensure

class GetProfileUseCase(private val users: UserProfileRepository) {
    suspend operator fun invoke(userId: String): UserProfile =
        users.findById(userId) ?: throw DomainException.NotFound("User $userId")
}

class CreateProfileUseCase(private val users: UserProfileRepository, private val ids: IdGenerator) {
    suspend operator fun invoke(name: String, email: String, phone: String): UserProfile {
        ensure(name.isNotBlank(), "name") { "Name is required" }
        if (users.existsByEmailOrPhone(email.lowercase(), phone)) {
            throw DomainException.Conflict("An account with this email or phone already exists")
        }
        return users.insert(UserProfile(ids.next(), name.trim(), email.lowercase(), phone))
    }
}

class UpdateProfileUseCase(
    private val getProfile: GetProfileUseCase,
    private val users: UserProfileRepository,
    private val cities: CityCatalog,
) {
    suspend operator fun invoke(userId: String, name: String?, preferredCityId: String?): UserProfile {
        val current = getProfile(userId)
        if (name != null) ensure(name.isNotBlank(), "name") { "Name cannot be blank" }
        if (preferredCityId != null) {
            ensure(cities.cities().any { it.id == preferredCityId }, "preferredCityId") { "Unknown city" }
        }
        return users.update(
            current.copy(name = name?.trim() ?: current.name, preferredCityId = preferredCityId ?: current.preferredCityId),
        )
    }
}

class MarkVerifiedUseCase(private val getProfile: GetProfileUseCase, private val users: UserProfileRepository) {
    suspend operator fun invoke(userId: String, channel: OtpChannel): UserProfile {
        val current = getProfile(userId)
        val updated = when (channel) {
            OtpChannel.EMAIL -> current.copy(emailVerified = true)
            OtpChannel.SMS -> current.copy(phoneVerified = true)
        }
        return if (updated == current) current else users.update(updated)
    }
}

class ListCitiesUseCase(private val cities: CityCatalog) {
    suspend operator fun invoke(): List<CityDto> =
        cities.cities().sortedWith(compareByDescending<CityDto> { it.popular }.thenBy { it.name })
}
