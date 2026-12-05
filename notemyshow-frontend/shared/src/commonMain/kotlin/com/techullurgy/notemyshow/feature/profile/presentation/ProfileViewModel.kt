package com.techullurgy.notemyshow.feature.profile.presentation

import androidx.lifecycle.viewModelScope
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.core.mvi.MviViewModel
import com.techullurgy.notemyshow.core.storage.PreferencesStore
import com.techullurgy.notemyshow.core.storage.SessionStore
import com.techullurgy.notemyshow.core.storage.ThemeMode
import com.techullurgy.notemyshow.feature.auth.domain.LogoutUseCase
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ProfileState(val user: UserProfileDto? = null, val themeMode: ThemeMode = ThemeMode.System)

sealed interface ProfileAction {
    data class SetTheme(val mode: ThemeMode) : ProfileAction
    data object Logout : ProfileAction
}

class ProfileViewModel(
    sessionStore: SessionStore,
    private val preferences: PreferencesStore,
    private val logout: LogoutUseCase,
) : MviViewModel<ProfileState, ProfileAction, Nothing>(ProfileState()) {

    init {
        viewModelScope.launch {
            combine(sessionStore.session, preferences.themeMode) { session, theme -> ProfileState(session?.user, theme) }
                .collect { next -> setState { next } }
        }
    }

    override fun onAction(action: ProfileAction) {
        when (action) {
            is ProfileAction.SetTheme -> preferences.setThemeMode(action.mode)
            ProfileAction.Logout -> logout()
        }
    }
}
