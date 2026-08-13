package com.techullurgy.notemyshow.theatre.web.controller

import com.techullurgy.notemyshow.common.dto.ApiResponse
import com.techullurgy.notemyshow.common.dto.CreateScreenRequest
import com.techullurgy.notemyshow.common.dto.CreateTheatreRequest
import com.techullurgy.notemyshow.common.dto.ScreenDto
import com.techullurgy.notemyshow.common.dto.ScreenSeatGrid
import com.techullurgy.notemyshow.common.dto.TheatreDto
import com.techullurgy.notemyshow.theatre.domain.TheatreService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/theatres")
class TheatreController(private val theatreService: TheatreService) {

    @PostMapping
    fun createTheatre(@RequestBody request: CreateTheatreRequest): ResponseEntity<ApiResponse<TheatreDto>> {
        val dto = theatreService.createTheatre(request)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Theatre created", data = dto))
    }

    @GetMapping
    fun getAllTheatres(): ResponseEntity<ApiResponse<List<TheatreDto>>> {
        val list = theatreService.getAllTheatres()
        return ResponseEntity.ok(ApiResponse(success = true, message = "Theatres retrieved", data = list))
    }

    @PostMapping("/screens")
    fun createScreen(@RequestBody request: CreateScreenRequest): ResponseEntity<ApiResponse<ScreenDto>> {
        val dto = theatreService.createScreen(request)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Screen created with client-defined dimensions & layout", data = dto))
    }

    @GetMapping("/{id}/screens/{screenId}/layout")
    fun getScreenSeatLayout(
        @PathVariable id: String,
        @PathVariable screenId: String
    ): ResponseEntity<ApiResponse<ScreenSeatGrid>> {
        val layout = theatreService.getScreenSeatLayout(screenId)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Screen seat grid layout retrieved", data = layout))
    }
}

