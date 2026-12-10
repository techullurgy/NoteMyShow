package com.techullurgy.notemyshow.feature.profile.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.techullurgy.notemyshow.core.designsystem.preview.CaseProvider
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewCase
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenCase
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenPreviews
import com.techullurgy.notemyshow.core.designsystem.preview.named
import com.techullurgy.notemyshow.core.storage.ThemeMode

internal class ProfileCases : CaseProvider<ProfileState>(
    "Signed in, e-mail verified" named ProfileState(PreviewData.user, ThemeMode.System),
    "Signed in, both verified" named ProfileState(PreviewData.user.copy(phoneVerified = true), ThemeMode.System),
    "Neither verified" named ProfileState(PreviewData.user.copy(emailVerified = false), ThemeMode.System),
    "Light theme chosen" named ProfileState(PreviewData.user, ThemeMode.Light),
    "Dark theme chosen" named ProfileState(PreviewData.user.copy(phoneVerified = true), ThemeMode.Dark),
    "No user" named ProfileState(),
)

@ScreenPreviews
@Composable
private fun ProfilePreview(@PreviewParameter(ProfileCases::class) case: PreviewCase<ProfileState>) =
    ScreenCase(case) { ProfileContent(case.value, {}, {}) }
