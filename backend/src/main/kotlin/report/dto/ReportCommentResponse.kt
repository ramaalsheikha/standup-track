package com.standuptrack.app.report.dto

import com.standuptrack.app.user.domain.Role
import java.time.LocalDateTime
import java.util.UUID

data class ReportCommentResponse(
    val id: UUID,
    val reportId: UUID,
    val userId: UUID,
    val userName: String,
    val userRole: Role,
    val content: String,
    val createdAt: LocalDateTime
)
