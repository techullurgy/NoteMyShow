package com.techullurgy.notemyshow.core.network

import com.techullurgy.notemyshow.common.api.ApiError
import com.techullurgy.notemyshow.core.result.AppError
import com.techullurgy.notemyshow.core.result.AppResult
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException

/**
 * Executes a request and maps transport/HTTP failures into [AppError] so repositories
 * never leak Ktor types to the domain layer.
 */
suspend inline fun <reified T> safeCall(request: () -> HttpResponse): AppResult<T> {
    val response = try {
        request()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        return AppResult.Failure(AppError.Network)
    }
    return if (response.status.isSuccess()) {
        try {
            // Unit endpoints may answer 204 with no body.
            @Suppress("UNCHECKED_CAST")
            if (T::class == Unit::class) AppResult.Success(Unit as T) else AppResult.Success(response.body<T>())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppResult.Failure(AppError.Unknown(e.message))
        }
    } else {
        AppResult.Failure(response.toAppError())
    }
}

suspend fun HttpResponse.toAppError(): AppError {
    val apiError = runCatching { body<ApiError>() }.getOrNull()
    return when {
        status == HttpStatusCode.Unauthorized -> AppError.Unauthorized
        status == HttpStatusCode.NotFound -> AppError.NotFound
        apiError?.code == ApiError.SEATS_UNAVAILABLE ->
            AppError.SeatsUnavailable(apiError.fields.keys.toList())
        apiError?.code == ApiError.VALIDATION ->
            AppError.Validation(apiError.message, apiError.fields)
        apiError != null -> AppError.Server(apiError.code, apiError.message)
        else -> AppError.Unknown("HTTP ${status.value}")
    }
}
