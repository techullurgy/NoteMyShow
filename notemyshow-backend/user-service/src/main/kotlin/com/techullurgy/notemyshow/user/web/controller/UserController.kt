package com.techullurgy.notemyshow.user.web.controller

import com.techullurgy.notemyshow.common.dto.ApiResponse
import com.techullurgy.notemyshow.common.dto.CreateUserRequest
import com.techullurgy.notemyshow.common.dto.UserDto
import com.techullurgy.notemyshow.user.domain.UserService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/users")
class UserController(private val userService: UserService) {

    @PostMapping
    fun createUser(@RequestBody request: CreateUserRequest): ResponseEntity<ApiResponse<UserDto>> {
        val dto = userService.createUser(request)
        return ResponseEntity.ok(ApiResponse(success = true, message = "User created", data = dto))
    }

    @GetMapping("/{id}")
    fun getUser(@PathVariable id: String): ResponseEntity<ApiResponse<UserDto>> {
        val dto = userService.getUser(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(ApiResponse(success = true, message = "User found", data = dto))
    }
}

