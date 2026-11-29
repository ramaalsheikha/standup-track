package com.standuptrack.app.user.domain

import com.standuptrack.app.user.domain.Role
import java.time.LocalDateTime
import java.util.UUID

data class User(
    val id: UUID,
    val email: String,
    val name: String,
    val passwordHash: String,
    val role: Role,
    val organizationId: UUID,
    val joinedAt: LocalDateTime,
    val avatarUrl: String?,
    val teamLeadId: UUID? = null,
    val createdBy: UUID? = null
)