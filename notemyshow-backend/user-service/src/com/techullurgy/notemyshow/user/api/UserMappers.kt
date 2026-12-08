package com.techullurgy.notemyshow.user.api

import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.user.domain.UserProfile

fun UserProfile.toDto() = UserProfileDto(id, name, email, phone, emailVerified, phoneVerified, preferredCityId)
