package com.techullurgy.notemyshow.feature.profile.presentation

import androidx.compose.runtime.Composable
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewData
import com.techullurgy.notemyshow.core.designsystem.preview.PreviewTheme
import com.techullurgy.notemyshow.core.designsystem.preview.ScreenPreviews
import com.techullurgy.notemyshow.core.storage.ThemeMode

@ScreenPreviews
@Composable
private fun ProfilePreview() = PreviewTheme { ProfileContent(ProfileState(PreviewData.user, ThemeMode.System), {}, {}) }

@ScreenPreviews
@Composable
private fun ProfileVerifiedWithDarkThemeChosenPreview() = PreviewTheme {
    ProfileContent(ProfileState(PreviewData.user.copy(phoneVerified = true), ThemeMode.Dark), {}, {})
}

@ScreenPreviews
@Composable
private fun ProfileNoUserPreview() = PreviewTheme { ProfileContent(ProfileState(), {}, {}) }
