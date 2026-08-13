package com.techullurgy.notemyshow.user

import com.techullurgy.notemyshow.user.domain.UserService
import com.techullurgy.notemyshow.common.dto.CreateUserRequest
import com.techullurgy.notemyshow.common.dto.UserDto
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var userService: UserService

    @Test
    fun `createUser returns 200 OK with UserDto`() {
        val userDto = UserDto("usr_1001", "John Doe", "john@example.com", "+1234567890")
        val dummyReq = CreateUserRequest("John Doe", "john@example.com", "+1234567890")
        `when`(userService.createUser(any(CreateUserRequest::class.java) ?: dummyReq)).thenReturn(userDto)

        mockMvc.perform(
            post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"John Doe","email":"john@example.com","phoneNumber":"+1234567890"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.id").value("usr_1001"))
            .andExpect(jsonPath("$.data.name").value("John Doe"))
    }

    @Test
    fun `getUser returns 200 OK when user exists`() {
        val userDto = UserDto("usr_1001", "John Doe", "john@example.com", "+1234567890")
        `when`(userService.getUser("usr_1001")).thenReturn(userDto)

        mockMvc.perform(get("/api/v1/users/usr_1001"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.email").value("john@example.com"))
    }
}

