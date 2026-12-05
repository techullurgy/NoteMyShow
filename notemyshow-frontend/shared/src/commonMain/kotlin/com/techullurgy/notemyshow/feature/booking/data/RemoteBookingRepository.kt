package com.techullurgy.notemyshow.feature.booking.data

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.BookingDto
import com.techullurgy.notemyshow.common.dto.CreateBookingRequest
import com.techullurgy.notemyshow.core.network.safeCall
import com.techullurgy.notemyshow.core.result.AppResult
import com.techullurgy.notemyshow.feature.booking.domain.BookingRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class RemoteBookingRepository(private val http: HttpClient) : BookingRepository {

    override suspend fun create(showId: String, seats: List<String>): AppResult<BookingDto> =
        safeCall { http.post(ApiRoutes.Bookings.ROOT) { setBody(CreateBookingRequest(showId, seats)) } }

    override suspend fun get(bookingId: String): AppResult<BookingDto> =
        safeCall { http.get(ApiRoutes.Bookings.byId(bookingId)) }

    override suspend fun cancel(bookingId: String): AppResult<BookingDto> =
        safeCall { http.post(ApiRoutes.Bookings.cancel(bookingId)) }
}
