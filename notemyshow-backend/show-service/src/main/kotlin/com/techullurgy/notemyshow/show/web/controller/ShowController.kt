package com.techullurgy.notemyshow.show.web.controller

import com.techullurgy.notemyshow.common.dto.ApiResponse
import com.techullurgy.notemyshow.common.dto.CreateShowRequest
import com.techullurgy.notemyshow.common.dto.ShowDto
import com.techullurgy.notemyshow.common.dto.ShowSeatLayoutDto
import com.techullurgy.notemyshow.common.events.LockSeatsCommand
import com.techullurgy.notemyshow.common.events.SeatLockedEvent
import com.techullurgy.notemyshow.common.events.UnlockSeatsCommand
import com.techullurgy.notemyshow.show.domain.ShowService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/shows")
class ShowController(private val showService: ShowService) {

    @PostMapping
    fun createShow(@RequestBody request: CreateShowRequest): ResponseEntity<ApiResponse<ShowDto>> {
        val dto = showService.createShow(request)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Show created", data = dto))
    }

    @GetMapping("/{id}")
    fun getShowById(@PathVariable id: String): ResponseEntity<ApiResponse<ShowDto>> {
        val dto = showService.getShowById(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(ApiResponse(success = true, message = "Show found", data = dto))
    }

    @GetMapping("/{id}/seat-layout")
    fun getShowSeatLayout(@PathVariable id: String): ResponseEntity<ApiResponse<ShowSeatLayoutDto>> {
        val layout = showService.getShowSeatLayout(id)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Real-time per-show seat layout retrieved", data = layout))
    }

    @GetMapping("/movie/{movieId}")
    fun getShowsForMovie(@PathVariable movieId: String): ResponseEntity<ApiResponse<List<ShowDto>>> {
        val shows = showService.getShowsForMovie(movieId)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Shows for movie retrieved", data = shows))
    }

    @PostMapping("/lock-seats")
    fun lockSeats(@RequestBody command: LockSeatsCommand): ResponseEntity<ApiResponse<SeatLockedEvent>> {
        val event = showService.lockSeats(command)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Seats locked successfully", data = event))
    }

    @PostMapping("/unlock-seats")
    fun unlockSeats(@RequestBody command: UnlockSeatsCommand): ResponseEntity<ApiResponse<Boolean>> {
        val success = showService.unlockSeats(command)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Seats unlocked", data = success))
    }
}
