package com.techullurgy.notemyshow.theatre.domain

import com.techullurgy.notemyshow.common.dto.CreateScreenRequest
import com.techullurgy.notemyshow.common.dto.CreateTheatreRequest
import com.techullurgy.notemyshow.common.dto.ScreenDto
import com.techullurgy.notemyshow.common.dto.ScreenSeatGrid
import com.techullurgy.notemyshow.common.dto.TheatreDto
import com.techullurgy.notemyshow.common.exception.ResourceNotFoundException
import com.techullurgy.notemyshow.theatre.infrastructure.persistence.ScreenDocument
import com.techullurgy.notemyshow.theatre.infrastructure.persistence.ScreenMongoRepository
import com.techullurgy.notemyshow.theatre.infrastructure.persistence.TheatreEntity
import com.techullurgy.notemyshow.theatre.infrastructure.persistence.TheatreJpaRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TheatreService(
    private val theatreRepository: TheatreJpaRepository,
    private val screenRepository: ScreenMongoRepository
) {

    fun createTheatre(request: CreateTheatreRequest): TheatreDto {
        val entity = TheatreEntity(
            id = UUID.randomUUID().toString(),
            name = request.name,
            city = request.city,
            address = request.address,
            totalScreens = request.totalScreens
        )
        val saved = theatreRepository.save(entity)
        return TheatreDto(saved.id, saved.name, saved.city, saved.address, saved.totalScreens)
    }

    fun getAllTheatres(): List<TheatreDto> {
        return theatreRepository.findAll().map { TheatreDto(it.id, it.name, it.city, it.address, it.totalScreens) }
    }

    fun createScreen(request: CreateScreenRequest): ScreenDto {
        val screenId = UUID.randomUUID().toString()

        // Strict validation: Client MUST provide seats layout
        val seatGrid = SeatLayoutValidator.validateAndBuildGrid(
            screenId = screenId,
            totalRows = request.totalRows,
            totalColumns = request.totalColumns,
            seats = request.seats
        )

        val doc = ScreenDocument(
            id = screenId,
            theatreId = request.theatreId,
            name = request.name,
            totalRows = request.totalRows,
            totalColumns = request.totalColumns,
            totalSeats = seatGrid.totalSeats,
            seats = seatGrid.seats
        )
        val saved = screenRepository.save(doc)
        return ScreenDto(saved.id, saved.theatreId, saved.name, saved.totalRows, saved.totalColumns, saved.totalSeats, saved.seats)
    }

    fun getScreenSeatLayout(screenId: String): ScreenSeatGrid {
        val screen = screenRepository.findById(screenId).orElse(null)
            ?: throw ResourceNotFoundException("Screen with ID $screenId not found")

        return ScreenSeatGrid(
            screenId = screen.id,
            totalRows = screen.totalRows,
            totalColumns = screen.totalColumns,
            totalSeats = screen.totalSeats,
            seats = screen.seats
        )
    }
}
