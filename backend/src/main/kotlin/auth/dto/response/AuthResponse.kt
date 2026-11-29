package com.standuptrack.app.auth.dto.response

import com.standuptrack.app.user.domain.Role
import java.util.UUID

data class AuthResponse(
    val token: String,
    val userId: UUID,
    val email: String,
    val name: String,
    val role: Role,
    val organizationId: UUID,
    val organizationName: String
)