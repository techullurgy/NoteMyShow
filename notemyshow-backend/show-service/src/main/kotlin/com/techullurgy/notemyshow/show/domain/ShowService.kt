package com.techullurgy.notemyshow.show.domain

import com.techullurgy.notemyshow.common.dto.CreateShowRequest
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.common.dto.ShowSeatItemDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.common.events.LockSeatsCommand
import com.techullurgy.notemyshow.common.events.SeatLockedEvent
import com.techullurgy.notemyshow.common.events.UnlockSeatsCommand
import com.techullurgy.notemyshow.common.exception.ResourceNotFoundException
import com.techullurgy.notemyshow.show.infrastructure.cache.RedisSeatLockAdapter
import com.techullurgy.notemyshow.show.infrastructure.persistence.ShowEntity
import com.techullurgy.notemyshow.show.infrastructure.persistence.ShowJpaRepository
import com.techullurgy.notemyshow.show.infrastructure.persistence.ShowSeatItem
import com.techullurgy.notemyshow.show.infrastructure.persistence.ShowSeatLayoutDocument
import com.techullurgy.notemyshow.show.infrastructure.persistence.ShowSeatLayoutMongoRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ShowService(
    private val repository: ShowJpaRepository,
    private val showSeatLayoutRepository: ShowSeatLayoutMongoRepository,
    private val redisSeatLockAdapter: RedisSeatLockAdapter
) {

    fun createShow(request: CreateShowRequest): ShowDto {
        val showId = UUID.randomUUID().toString()
        val entity = ShowEntity(
            id = showId,
            movieId = request.movieId,
            theatreId = request.theatreId,
            screenId = request.screenId,
            startTime = request.startTime,
            ticketPrice = request.ticketPrice
        )
        val saved = repository.save(entity)

        // Initialize per-show seat layout document in MongoDB
        val defaultSeats = listOf(
            ShowSeatItem(seatNumber = "A1", rowName = "A", columnNumber = 1, gridRow = 0, gridColumn = 0, category = "VIP", price = request.ticketPrice * 1.5, status = "AVAILABLE"),
            ShowSeatItem(seatNumber = "A2", rowName = "A", columnNumber = 2, gridRow = 0, gridColumn = 1, category = "VIP", price = request.ticketPrice * 1.5, status = "AVAILABLE")
        )
        val showLayoutDoc = ShowSeatLayoutDocument(
            showId = showId,
            movieId = request.movieId,
            theatreId = request.theatreId,
            screenId = request.screenId,
            seats = defaultSeats
        )
        showSeatLayoutRepository.save(showLayoutDoc)

        return ShowDto(saved.id, saved.movieId, saved.theatreId, saved.screenId, saved.startTime, saved.ticketPrice)
    }

    fun getShowById(id: String): ShowDto? {
        val show = repository.findById(id).orElse(null) ?: return null
        return ShowDto(show.id, show.movieId, show.theatreId, show.screenId, show.startTime, show.ticketPrice)
    }

    fun getShowSeatLayout(showId: String): ShowSeatLayoutDto {
        val layoutDoc = showSeatLayoutRepository.findById(showId).orElse(null)
            ?: throw ResourceNotFoundException("Seat layout for show $showId not found")

        val lockedSeatsInRedis = redisSeatLockAdapter.getLockedSeatsForShow(showId)

        val seatDtos = layoutDoc.seats.map { seat ->
            val currentStatus = when {
                lockedSeatsInRedis.containsKey(seat.seatNumber) -> "LOCKED"
                else -> seat.status
            }
            val holder = lockedSeatsInRedis[seat.seatNumber] ?: seat.lockedByBookingId
            ShowSeatItemDto(
                seatNumber = seat.seatNumber,
                rowName = seat.rowName,
                columnNumber = seat.columnNumber,
                gridRow = seat.gridRow,
                gridColumn = seat.gridColumn,
                isAisleSpace = seat.isAisleSpace,
                category = seat.category,
                price = seat.price,
                status = currentStatus,
                lockedByBookingId = holder
            )
        }

        return ShowSeatLayoutDto(
            showId = layoutDoc.showId,
            movieId = layoutDoc.movieId,
            theatreId = layoutDoc.theatreId,
            screenId = layoutDoc.screenId,
            seats = seatDtos
        )
    }

    fun getShowsForMovie(movieId: String): List<ShowDto> {
        return repository.findByMovieId(movieId).map { show ->
            ShowDto(show.id, show.movieId, show.theatreId, show.screenId, show.startTime, show.ticketPrice)
        }
    }

    fun lockSeats(command: LockSeatsCommand): SeatLockedEvent {
        for (seat in command.seatNumbers) {
            redisSeatLockAdapter.lockSeat(command.showId, seat, command.bookingId)
        }
        return SeatLockedEvent(
            bookingId = command.bookingId,
            showId = command.showId,
            seatNumbers = command.seatNumbers
        )
    }

    fun unlockSeats(command: UnlockSeatsCommand): Boolean {
        for (seat in command.seatNumbers) {
            redisSeatLockAdapter.unlockSeat(command.showId, seat, command.bookingId)
        }
        return true
    }
}
