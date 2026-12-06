package com.techullurgy.notemyshow.feature.auth.presentation

import com.techullurgy.notemyshow.common.dto.OtpChannel
import com.techullurgy.notemyshow.common.dto.OtpPurpose
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.auth.domain.AuthRepository
import com.techullurgy.notemyshow.feature.auth.domain.CredentialValidator
import com.techullurgy.notemyshow.feature.auth.domain.RequestPhoneOtpUseCase
import com.techullurgy.notemyshow.feature.auth.domain.ResendOtpUseCase
import com.techullurgy.notemyshow.feature.auth.domain.VerifyOtpUseCase
import com.techullurgy.notemyshow.feature.auth.presentation.phone.PhoneLoginAction
import com.techullurgy.notemyshow.feature.auth.presentation.phone.PhoneLoginEvent
import com.techullurgy.notemyshow.feature.auth.presentation.phone.PhoneLoginViewModel
import com.techullurgy.notemyshow.feature.auth.presentation.verify.VerifyOtpAction
import com.techullurgy.notemyshow.feature.auth.presentation.verify.VerifyOtpViewModel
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
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PhoneLoginViewModelTest : MainDispatcherTest() {
    private val repository = mock<AuthRepository>()
    private val smsChallenge = Fixtures.emailChallenge.copy(channel = OtpChannel.SMS, purpose = OtpPurpose.PHONE_LOGIN)
    private fun vm() = PhoneLoginViewModel(RequestPhoneOtpUseCase(repository, CredentialValidator()))

    @Test
    fun inputIsCappedAndClearsTheError() = runTest(dispatcher) {
        val vm = vm()
        vm.onAction(PhoneLoginAction.Submit)
        advanceUntilIdle()
        assertEquals("Enter a valid 10 digit mobile number", vm.state.value.error)

        vm.onAction(PhoneLoginAction.PhoneChanged("+91987654321099999"))
        assertEquals("+919876543210", vm.state.value.phone)
        assertNull(vm.state.value.error)
    }

    @Test
    fun sentCodeNavigatesWithTheTypedNumber() = runTest(dispatcher) {
        everySuspend { repository.requestPhoneOtp(any()) } returns AppResult.Success(smsChallenge)
        val vm = vm()
        vm.onAction(PhoneLoginAction.PhoneChanged("98765 43210"))
        vm.onAction(PhoneLoginAction.Submit)

        assertEquals(PhoneLoginEvent.CodeSent(smsChallenge, "98765 43210"), vm.events.first())
        assertFalse(vm.state.value.loading)
    }

    @Test
    fun validationWithoutFieldsFallsBackToItsMessage() = runTest(dispatcher) {
        everySuspend { repository.requestPhoneOtp(any()) } returns AppResult.Failure(AppError.Validation("Too many requests", emptyMap()))
        val vm = vm()
        vm.onAction(PhoneLoginAction.PhoneChanged("9876543210"))
        vm.onAction(PhoneLoginAction.Submit)
        advanceUntilIdle()
        assertEquals("Too many requests", vm.state.value.error)
    }

    @Test
    fun otherFailuresShowFriendlyCopy() = runTest(dispatcher) {
        everySuspend { repository.requestPhoneOtp(any()) } returns AppResult.Failure(AppError.Network)
        val vm = vm()
        vm.onAction(PhoneLoginAction.PhoneChanged("9876543210"))
        vm.onAction(PhoneLoginAction.Submit)
        advanceUntilIdle()
        assertEquals("You seem to be offline. Check your connection and try again.", vm.state.value.error)
        assertFalse(vm.state.value.loading)
    }

    @Test
    fun repeatedSubmitWhileLoadingSendsOneRequest() = runTest(dispatcher) {
        everySuspend { repository.requestPhoneOtp(any()) } calls { delay(500); AppResult.Success(smsChallenge) }
        val vm = vm()
        vm.onAction(PhoneLoginAction.PhoneChanged("9876543210"))
        vm.onAction(PhoneLoginAction.Submit)
        runCurrent()
        vm.onAction(PhoneLoginAction.Submit)
        advanceUntilIdle()
        verifySuspend(exactly(1)) { repository.requestPhoneOtp(any()) }
    }
}

class VerifyOtpViewModelTest : MainDispatcherTest() {
    private val repository = mock<AuthRepository>()
    private val store = FakeSessionStore()
    private val challenge = Fixtures.emailChallenge // 6 digits, resend after 30s
    private fun vm() = VerifyOtpViewModel(challenge, "asha@example.com", VerifyOtpUseCase(repository, store), ResendOtpUseCase(repository))

    @Test
    fun resendCountsDownToZeroThenUnlocks() = runTest(dispatcher) {
        val vm = vm()
        assertTrue(vm.state.value.isEmail)
        assertEquals(30, vm.state.value.resendInSeconds)
        assertFalse(vm.state.value.canResend)

        advanceTimeBy(10_001)
        assertEquals(20, vm.state.value.resendInSeconds)
        advanceUntilIdle()
        assertEquals(0, vm.state.value.resendInSeconds)
        assertTrue(vm.state.value.canResend)
    }

    @Test
    fun completingTheCodeVerifiesAutomatically() = runTest(dispatcher) {
        everySuspend { repository.verifyOtp(any(), any()) } returns AppResult.Success(TestData.session)
        val vm = vm()
        vm.onAction(VerifyOtpAction.CodeChanged("12345"))
        runCurrent()
        verifySuspend(exactly(0)) { repository.verifyOtp(any(), any()) }

        vm.onAction(VerifyOtpAction.CodeChanged("123456"))
        advanceUntilIdle()
        assertEquals(TestData.session, store.session.value)
        assertFalse(vm.state.value.verifying)
    }

    @Test
    fun wrongCodeClearsTheInputAndShowsTheFieldError() = runTest(dispatcher) {
        everySuspend { repository.verifyOtp(any(), any()) } returns AppResult.Failure(AppError.Validation("Incorrect", mapOf("code" to "Incorrect code")))
        val vm = vm()
        vm.onAction(VerifyOtpAction.CodeChanged("000000"))
        advanceUntilIdle()

        assertEquals("", vm.state.value.code)
        assertEquals("Incorrect code", vm.state.value.error)

        vm.onAction(VerifyOtpAction.CodeChanged("1"))
        assertNull(vm.state.value.error)
    }

    @Test
    fun manualVerifyOfAnIncompleteCodeIsRejectedLocally() = runTest(dispatcher) {
        val vm = vm()
        vm.onAction(VerifyOtpAction.CodeChanged("12"))
        vm.onAction(VerifyOtpAction.Verify)
        advanceUntilIdle()
        assertEquals("Incomplete code", vm.state.value.error)
        verifySuspend(exactly(0)) { repository.verifyOtp(any(), any()) }
    }

    @Test
    fun serverErrorsUseFriendlyCopy() = runTest(dispatcher) {
        everySuspend { repository.verifyOtp(any(), any()) } returns AppResult.Failure(AppError.Server("EXPIRED", "Code expired"))
        val vm = vm()
        vm.onAction(VerifyOtpAction.CodeChanged("123456"))
        advanceUntilIdle()
        assertEquals("Code expired", vm.state.value.error)
    }

    @Test
    fun verifyingTwiceAtOnceSendsOneRequest() = runTest(dispatcher) {
        everySuspend { repository.verifyOtp(any(), any()) } calls { delay(500); AppResult.Success(TestData.session) }
        val vm = vm()
        vm.onAction(VerifyOtpAction.CodeChanged("123456"))
        runCurrent()
        assertFalse(vm.state.value.canResend)
        vm.onAction(VerifyOtpAction.Verify)
        advanceUntilIdle()
        verifySuspend(exactly(1)) { repository.verifyOtp(any(), any()) }
    }

    @Test
    fun resendIsIgnoredDuringTheCooldown() = runTest(dispatcher) {
        val vm = vm()
        vm.onAction(VerifyOtpAction.Resend)
        runCurrent()
        verifySuspend(exactly(0)) { repository.requestEmailVerification(any()) }
    }

    @Test
    fun resendSwapsTheChallengeAndRestartsTheCooldown() = runTest(dispatcher) {
        val fresh = challenge.copy(challengeId = "c2", resendAfterSeconds = 60)
        everySuspend { repository.requestEmailVerification("asha@example.com") } returns AppResult.Success(fresh)
        val vm = vm()
        advanceTimeBy(30_001)
        vm.onAction(VerifyOtpAction.CodeChanged("12"))
        vm.onAction(VerifyOtpAction.Resend)
        runCurrent()

        assertEquals(fresh, vm.state.value.challenge)
        assertEquals("", vm.state.value.code)
        assertEquals(60, vm.state.value.resendInSeconds)
        advanceTimeBy(5_001)
        assertEquals(55, vm.state.value.resendInSeconds)
    }

    @Test
    fun failedResendShowsTheError() = runTest(dispatcher) {
        everySuspend { repository.requestEmailVerification(any()) } returns AppResult.Failure(AppError.Network)
        val vm = vm()
        advanceUntilIdle()
        vm.onAction(VerifyOtpAction.Resend)
        advanceUntilIdle()
        assertEquals("You seem to be offline. Check your connection and try again.", vm.state.value.error)
        assertEquals(challenge, vm.state.value.challenge)
    }
}
