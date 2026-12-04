package com.taskflow.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @field:NotBlank(message = "name is required")
    @field:Size(min = 1, max = 80, message = "name must be between 1 and 80 characters")
    val name: String,

    @field:NotBlank(message = "email is required")
    @field:Email(message = "email must be a valid email address")
    @field:Size(max = 120, message = "email must not exceed 120 characters")
    val email: String,

    @field:NotBlank(message = "password is required")
    @field:Size(min = 8, max = 72, message = "password must be between 8 and 72 characters")
    val password: String
)
