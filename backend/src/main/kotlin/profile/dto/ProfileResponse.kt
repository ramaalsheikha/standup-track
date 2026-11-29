package com.standuptrack.app.profile.dto

import com.standuptrack.app.user.domain.Role
import java.util.UUID

data class ProfileResponse(
    val id: UUID,
    val email: String,
    val name: String,
    val role: Role,
    val organizationId: UUID,
    val avatarUrl: String?
)
