package com.standuptrack.app.user.dto

import com.standuptrack.app.user.domain.Role
import java.time.LocalDateTime
import java.util.UUID

/**
 * FIX: Added joinedAt field so the Android client can display when the user joined.
 * The field is nullable (?) for backward compatibility with any existing serialization.
 */
data class UserResponse(
    val id: UUID,
    val email: String,
    val name: String,
    val role: Role,
    val organizationId: UUID,
    val avatarUrl: String?,
    val joinedAt: LocalDateTime? = null,   // ← NEW
    val teamLeadId: java.util.UUID? = null,
    val createdBy: java.util.UUID? = null,
    val createdByName: String? = null
)