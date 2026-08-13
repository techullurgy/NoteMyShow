package com.techullurgy.notemyshow.auth.web.controller

import com.techullurgy.notemyshow.common.dto.ApiResponse
import com.techullurgy.notemyshow.common.dto.LoginRequest
import com.techullurgy.notemyshow.common.dto.LoginResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/auth")
class AuthController {

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<ApiResponse<LoginResponse>> {
        val response = LoginResponse(
            userId = "usr_1001",
            token = "jwt_mock_token_sample",
            role = "CUSTOMER"
        )
        return ResponseEntity.ok(ApiResponse(success = true, message = "Login successful", data = response))
    }
}

