package com.techullurgy.notemyshow.user.api

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.CreateUserCommand
import com.techullurgy.notemyshow.common.dto.MarkVerifiedCommand
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.user.domain.CreateProfileUseCase
import com.techullurgy.notemyshow.user.domain.GetProfileUseCase
import com.techullurgy.notemyshow.user.domain.MarkVerifiedUseCase
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

/** Called by auth-service only (guarded by the internal token). */
@RestController
class InternalUserController(
    private val createProfile: CreateProfileUseCase,
    private val getProfile: GetProfileUseCase,
    private val markVerified: MarkVerifiedUseCase,
) {
    @PostMapping(ApiRoutes.Internal.USERS)
    suspend fun create(@RequestBody command: CreateUserCommand): UserProfileDto =
        createProfile(command.name, command.email, command.phone).toDto()

    @GetMapping(ApiRoutes.Internal.USER_BY_ID)
    suspend fun byId(@PathVariable userId: String): UserProfileDto = getProfile(userId).toDto()

    @PostMapping(ApiRoutes.Internal.USER_VERIFIED)
    suspend fun verified(@PathVariable userId: String, @RequestBody command: MarkVerifiedCommand): UserProfileDto =
        markVerified(userId, command.channel).toDto()
}
