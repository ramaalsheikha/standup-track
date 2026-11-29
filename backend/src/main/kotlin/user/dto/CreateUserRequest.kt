package com.standuptrack.app.user.dto

import com.standuptrack.app.user.domain.Role


data class CreateUserRequest(
    val email: String,
    val password: String,
    val name: String,
    val role: Role,
    val teamLeadId: java.util.UUID? = null
)