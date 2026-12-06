package com.techullurgy.notemyshow.core.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppResultTest {
    private val success: AppResult<Int> = AppResult.Success(2)
    private val failure: AppResult<Int> = AppResult.Failure(AppError.NotFound)

    @Test
    fun mapTransformsOnlySuccess() {
        assertEquals(AppResult.Success("4"), success.map { (it * 2).toString() })
        assertEquals(failure, failure.map { it * 2 })
    }

    @Test
    fun onSuccessRunsOnlyForSuccessAndReturnsSameResult() {
        var seen: Int? = null
        assertEquals(success, success.onSuccess { seen = it })
        assertEquals(2, seen)

        seen = null
        failure.onSuccess { seen = it }
        assertNull(seen)
    }

    @Test
    fun onFailureRunsOnlyForFailure() {
        var seen: AppError? = null
        success.onFailure { seen = it }
        assertNull(seen)

        assertEquals(failure, failure.onFailure { seen = it })
        assertEquals(AppError.NotFound, seen)
    }

    @Test
    fun getOrNullUnwrapsSuccessOnly() {
        assertEquals(2, success.getOrNull())
        assertNull(failure.getOrNull())
    }

    @Test
    fun toAsyncMapsBothBranches() {
        assertEquals(Async.Success(2), success.toAsync())
        assertEquals(Async.Failure(AppError.NotFound), failure.toAsync())
    }

    @Test
    fun dataOrNullOnlyForSuccess() {
        assertEquals(2, Async.Success(2).dataOrNull)
        assertNull((Async.Loading as Async<Int>).dataOrNull)
        assertNull((Async.Failure(AppError.Network) as Async<Int>).dataOrNull)
    }
}

class AppErrorMessageTest {
    @Test
    fun everyErrorHasHumanCopy() {
        assertEquals("You seem to be offline. Check your connection and try again.", AppError.Network.userMessage())
        assertEquals("Your session expired. Please sign in again.", AppError.Unauthorized.userMessage())
        assertEquals("We couldn't find what you were looking for.", AppError.NotFound.userMessage())
        assertEquals("Code expired", AppError.Server("EXPIRED", "Code expired").userMessage())
        assertEquals("boom", AppError.Unknown("boom").userMessage())
        assertEquals("Something went wrong. Please try again.", AppError.Unknown(null).userMessage())
    }

    @Test
    fun validationPrefersFirstFieldMessageThenFallsBackToSummary() {
        val withFields = AppError.Validation("Fix the form", linkedMapOf("email" to "Bad e-mail", "phone" to "Bad phone"))
        assertEquals("Bad e-mail", withFields.userMessage())
        assertEquals("Fix the form", AppError.Validation("Fix the form", emptyMap()).userMessage())
    }

    @Test
    fun seatsUnavailableListsTheSeats() {
        assertEquals(
            "Seats A1, A2 were just taken. Please pick others.",
            AppError.SeatsUnavailable(listOf("A1", "A2")).userMessage(),
        )
    }
}
