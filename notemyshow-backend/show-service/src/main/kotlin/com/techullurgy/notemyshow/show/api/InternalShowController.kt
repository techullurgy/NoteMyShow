package com.techullurgy.notemyshow.show.api

import com.techullurgy.notemyshow.common.api.ApiRoutes
import com.techullurgy.notemyshow.common.dto.SeatLockCommand
import com.techullurgy.notemyshow.common.dto.SeatLockResult
import com.techullurgy.notemyshow.common.dto.SeatReleaseCommand
import com.techullurgy.notemyshow.common.dto.ShowSnapshotDto
import com.techullurgy.notemyshow.platform.aop.Audited
import com.techullurgy.notemyshow.show.domain.ConfirmSeatsUseCase
import com.techullurgy.notemyshow.show.domain.GetShowUseCase
import com.techullurgy.notemyshow.show.domain.LockSeatsUseCase
import com.techullurgy.notemyshow.show.domain.ReleaseSeatsUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

/** Seat inventory commands used by booking-service's SAGA. */
@RestController
class InternalShowController(
    private val lockSeats: LockSeatsUseCase,
    private val confirmSeats: ConfirmSeatsUseCase,
    private val releaseSeats: ReleaseSeatsUseCase,
    private val getShow: GetShowUseCase,
) {
    @Audited("seats.lock")
    @PostMapping(ApiRoutes.Internal.SEAT_LOCKS)
    suspend fun lock(@PathVariable showId: String, @RequestBody command: SeatLockCommand): SeatLockResult =
        lockSeats(showId, command.bookingId, command.seats, command.ttlSeconds)

    @Audited("seats.confirm")
    @PostMapping(ApiRoutes.Internal.SEAT_CONFIRM)
    suspend fun confirm(@PathVariable showId: String, @RequestBody command: SeatReleaseCommand): ResponseEntity<Unit> {
        confirmSeats(showId, command.bookingId, command.seats)
        return ResponseEntity.noContent().build()
    }

    @Audited("seats.release")
    @PostMapping(ApiRoutes.Internal.SEAT_RELEASE)
    suspend fun release(@PathVariable showId: String, @RequestBody command: SeatReleaseCommand): ResponseEntity<Unit> {
        releaseSeats(showId, command.bookingId, command.seats)
        return ResponseEntity.noContent().build()
    }

    @GetMapping(ApiRoutes.Internal.SHOW_SNAPSHOT)
    suspend fun snapshot(@PathVariable showId: String): ShowSnapshotDto =
        getShow(showId).let { ShowSnapshotDto(it.id, it.movieId, it.theatreId, it.startsAt) }
}
