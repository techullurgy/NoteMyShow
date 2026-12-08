package com.techullurgy.notemyshow.user.api

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.CityDto
import com.techullurgy.notemyshow.common.dto.UpdateProfileRequest
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.platform.aop.Audited
import com.techullurgy.notemyshow.platform.security.userId
import com.techullurgy.notemyshow.user.domain.GetProfileUseCase
import com.techullurgy.notemyshow.user.domain.ListCitiesUseCase
import com.techullurgy.notemyshow.user.domain.UpdateProfileUseCase
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class UserController(
    private val getProfile: GetProfileUseCase,
    private val updateProfile: UpdateProfileUseCase,
    private val listCities: ListCitiesUseCase,
) {
    @GetMapping(ApiRoutes.Users.ME)
    suspend fun me(@AuthenticationPrincipal jwt: Jwt): UserProfileDto = getProfile(jwt.userId).toDto()

    @Audited("profile.update")
    @PatchMapping(ApiRoutes.Users.ME)
    suspend fun update(@AuthenticationPrincipal jwt: Jwt, @RequestBody body: UpdateProfileRequest): UserProfileDto =
        updateProfile(jwt.userId, body.name, body.preferredCityId).toDto()

    @GetMapping(ApiRoutes.Cities.ROOT)
    suspend fun cities(): List<CityDto> = listCities()
}
