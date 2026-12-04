package com.taskflow.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateProjectRequest(
    @field:NotBlank(message = "name is required")
    @field:Size(max = 80, message = "name must be at most 80 characters")
    val name: String,
    @field:Size(max = 500, message = "description must be at most 500 characters")
    val description: String? = null
)
