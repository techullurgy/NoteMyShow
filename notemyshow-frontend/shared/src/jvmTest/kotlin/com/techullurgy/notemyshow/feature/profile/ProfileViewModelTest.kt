package com.techullurgy.notemyshow.feature.profile

import com.techullurgy.notemyshow.core.storage.ThemeMode
import com.techullurgy.notemyshow.feature.auth.domain.LogoutUseCase
import com.techullurgy.notemyshow.feature.profile.presentation.ProfileAction
import com.techullurgy.notemyshow.feature.profile.presentation.ProfileViewModel
import com.techullurgy.notemyshow.testutil.FakeSessionStore
import com.techullurgy.notemyshow.testutil.MainDispatcherTest
import com.techullurgy.notemyshow.testutil.TestData
import com.techullurgy.notemyshow.testutil.preferences
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProfileViewModelTest : MainDispatcherTest() {
    private val store = FakeSessionStore(TestData.session)
    private val prefs = preferences()
    private fun vm() = ProfileViewModel(store, prefs, LogoutUseCase(store))

    @Test
    fun showsTheSignedInUserAndTheme() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        assertEquals(TestData.user, vm.state.value.user)
        assertEquals(ThemeMode.System, vm.state.value.themeMode)
    }

    @Test
    fun themeChoiceIsPersistedAndReflected() = runTest(dispatcher) {
        val vm = vm()
        vm.onAction(ProfileAction.SetTheme(ThemeMode.Dark))
        advanceUntilIdle()
        assertEquals(ThemeMode.Dark, prefs.themeMode.value)
        assertEquals(ThemeMode.Dark, vm.state.value.themeMode)
    }

    @Test
    fun logoutClearsTheSession() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        vm.onAction(ProfileAction.Logout)
        advanceUntilIdle()
        assertNull(store.session.value)
        assertNull(vm.state.value.user)
    }
}
