package com.techullurgy.notemyshow.feature.auth.presentation

import com.techullurgy.notemyshow.common.dto.AuthResult
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.auth.domain.AuthRepository
import com.techullurgy.notemyshow.feature.auth.domain.CredentialValidator
import com.techullurgy.notemyshow.feature.auth.domain.LoginUseCase
import com.techullurgy.notemyshow.feature.auth.domain.RegisterUseCase
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginAction
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginEvent
import com.techullurgy.notemyshow.feature.auth.presentation.login.LoginViewModel
import com.techullurgy.notemyshow.feature.auth.presentation.register.RegisterAction
import com.techullurgy.notemyshow.feature.auth.presentation.register.RegisterEvent
import com.techullurgy.notemyshow.feature.auth.presentation.register.RegisterField
import com.techullurgy.notemyshow.feature.auth.presentation.register.RegisterViewModel
import com.techullurgy.notemyshow.testutil.FakeSessionStore
import com.techullurgy.notemyshow.testutil.Fixtures
import com.techullurgy.notemyshow.testutil.MainDispatcherTest
import com.techullurgy.notemyshow.testutil.TestData
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode.Companion.exactly
import dev.mokkery.verifySuspend
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LoginViewModelTest : MainDispatcherTest() {
    private val repository = mock<AuthRepository>()
    private val store = FakeSessionStore()
    private fun vm() = LoginViewModel(LoginUseCase(repository, store, CredentialValidator()))

    private fun LoginViewModel.fill(email: String = " asha@example.com ", password: String = "secret123") {
        onAction(LoginAction.EmailChanged(email))
        onAction(LoginAction.PasswordChanged(password))
    }

    @Test
    fun invalidFormShowsFieldErrorsAndEditingClearsOnlyThatField() = runTest(dispatcher) {
        val vm = vm()
        vm.fill(email = "bad", password = "")
        vm.onAction(LoginAction.Submit)
        advanceUntilIdle()

        assertEquals(setOf("email", "password"), vm.state.value.fieldErrors.keys)
        assertFalse(vm.state.value.loading)

        vm.onAction(LoginAction.EmailChanged("asha@example.com"))
        assertEquals(setOf("password"), vm.state.value.fieldErrors.keys)
        vm.onAction(LoginAction.PasswordChanged("x"))
        assertTrue(vm.state.value.fieldErrors.isEmpty())
    }

    @Test
    fun signedInLoginEmitsNothingAndStoresTheSession() = runTest(dispatcher) {
        everySuspend { repository.login(any()) } returns AppResult.Success(AuthResult(session = TestData.session))
        val vm = vm()
        vm.fill()
        vm.onAction(LoginAction.Submit)
        advanceUntilIdle()

        assertFalse(vm.state.value.loading)
        assertEquals(TestData.session, store.session.value)
    }

    @Test
    fun unverifiedAccountNavigatesToVerificationWithTheTrimmedEmail() = runTest(dispatcher) {
        everySuspend { repository.login(any()) } returns AppResult.Success(AuthResult(pendingVerification = Fixtures.emailChallenge))
        val vm = vm()
        vm.fill()
        vm.onAction(LoginAction.Submit)

        assertEquals(LoginEvent.VerifyEmail(Fixtures.emailChallenge, "asha@example.com"), vm.events.first())
    }

    @Test
    fun serverErrorIsShownAndClearedByTyping() = runTest(dispatcher) {
        everySuspend { repository.login(any()) } returns AppResult.Failure(AppError.Unauthorized)
        val vm = vm()
        vm.fill()
        vm.onAction(LoginAction.Submit)
        advanceUntilIdle()

        assertEquals("Your session expired. Please sign in again.", vm.state.value.message)
        vm.onAction(LoginAction.PasswordChanged("secret1234"))
        assertNull(vm.state.value.message)
    }

    @Test
    fun repeatedSubmitWhileLoadingSendsOneRequest() = runTest(dispatcher) {
        everySuspend { repository.login(any()) } calls { delay(1_000); AppResult.Failure(AppError.Network) }
        val vm = vm()
        vm.fill()
        vm.onAction(LoginAction.Submit)
        runCurrent()
        assertTrue(vm.state.value.loading)
        vm.onAction(LoginAction.Submit)
        advanceUntilIdle()

        verifySuspend(exactly(1)) { repository.login(any()) }
    }
}

class RegisterViewModelTest : MainDispatcherTest() {
    private val repository = mock<AuthRepository>()
    private fun vm() = RegisterViewModel(RegisterUseCase(repository, FakeSessionStore(), CredentialValidator()))

    private fun RegisterViewModel.fill() {
        onAction(RegisterAction.Field(RegisterField.Name, "Asha"))
        onAction(RegisterAction.Field(RegisterField.Email, " asha@example.com"))
        onAction(RegisterAction.Field(RegisterField.Phone, "9876543210"))
        onAction(RegisterAction.Field(RegisterField.Password, "secret123"))
    }

    @Test
    fun eachFieldUpdatesItsOwnValue() {
        val vm = vm()
        vm.fill()
        with(vm.state.value) {
            assertEquals(listOf("Asha", " asha@example.com", "9876543210", "secret123"), listOf(name, email, phone, password))
        }
    }

    @Test
    fun invalidFormMarksEveryFieldAndEditingClearsOne() = runTest(dispatcher) {
        val vm = vm()
        vm.onAction(RegisterAction.Submit)
        advanceUntilIdle()
        assertEquals(setOf("name", "email", "phone", "password"), vm.state.value.fieldErrors.keys)

        vm.onAction(RegisterAction.Field(RegisterField.Phone, "9"))
        assertEquals(setOf("name", "email", "password"), vm.state.value.fieldErrors.keys)
        verifySuspend(exactly(0)) { repository.register(any()) }
    }

    @Test
    fun successNavigatesToEmailVerification() = runTest(dispatcher) {
        everySuspend { repository.register(any()) } returns AppResult.Success(AuthResult(pendingVerification = Fixtures.emailChallenge))
        val vm = vm()
        vm.fill()
        vm.onAction(RegisterAction.Submit)

        assertEquals(RegisterEvent.VerifyEmail(Fixtures.emailChallenge, "asha@example.com"), vm.events.first())
        assertFalse(vm.state.value.loading)
    }

    @Test
    fun serverValidationMapsToFieldsAndOtherErrorsToAMessage() = runTest(dispatcher) {
        everySuspend { repository.register(any()) } returns AppResult.Failure(AppError.Validation("taken", mapOf("email" to "Already registered")))
        val vm = vm()
        vm.fill()
        vm.onAction(RegisterAction.Submit)
        advanceUntilIdle()
        assertEquals(mapOf("email" to "Already registered"), vm.state.value.fieldErrors)

        everySuspend { repository.register(any()) } returns AppResult.Failure(AppError.Network)
        vm.onAction(RegisterAction.Submit)
        advanceUntilIdle()
        assertEquals("You seem to be offline. Check your connection and try again.", vm.state.value.message)
    }

    @Test
    fun repeatedSubmitWhileLoadingSendsOneRequest() = runTest(dispatcher) {
        everySuspend { repository.register(any()) } calls { delay(1_000); AppResult.Failure(AppError.Network) }
        val vm = vm()
        vm.fill()
        vm.onAction(RegisterAction.Submit)
        runCurrent()
        vm.onAction(RegisterAction.Submit)
        advanceUntilIdle()
        verifySuspend(exactly(1)) { repository.register(any()) }
    }
}
