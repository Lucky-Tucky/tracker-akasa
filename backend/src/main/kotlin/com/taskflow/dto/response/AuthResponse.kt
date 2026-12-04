package com.taskflow.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.util.UUID

@JsonInclude(JsonInclude.Include.NON_NULL)
data class AuthResponse(
    val token: String,
    val user: UserSummary
)

data class UserSummary(
    val name: String,
    val email: String
)
