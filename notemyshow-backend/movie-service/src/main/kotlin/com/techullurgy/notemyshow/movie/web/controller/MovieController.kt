package com.techullurgy.notemyshow.movie.web.controller

import com.techullurgy.notemyshow.common.dto.ApiResponse
import com.techullurgy.notemyshow.common.dto.CreateMovieRequest
import com.techullurgy.notemyshow.common.dto.MovieDto
import com.techullurgy.notemyshow.movie.domain.MovieService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/movies")
class MovieController(private val movieService: MovieService) {

    @PostMapping
    fun createMovie(@RequestBody request: CreateMovieRequest): ResponseEntity<ApiResponse<MovieDto>> {
        val dto = movieService.createMovie(request)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Movie created", data = dto))
    }

    @GetMapping
    fun getAllMovies(): ResponseEntity<ApiResponse<List<MovieDto>>> {
        val movies = movieService.getAllMovies()
        return ResponseEntity.ok(ApiResponse(success = true, message = "Movies retrieved", data = movies))
    }

    @GetMapping("/{id}")
    fun getMovieById(@PathVariable id: String): ResponseEntity<ApiResponse<MovieDto>> {
        val dto = movieService.getMovieById(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(ApiResponse(success = true, message = "Movie found", data = dto))
    }
}

