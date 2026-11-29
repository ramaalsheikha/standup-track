package com.standuptrack.app.report.dto

import com.standuptrack.app.report.domain.ScheduleType
import com.standuptrack.app.report.domain.WorkLocation
import com.standuptrack.app.user.domain.Role
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class ReportResponse(
    val id: UUID,
    val userId: UUID,
    val userName: String,
    val userEmail: String,
    val userRole: Role,  // ✅ NEW: Added user role
    val organizationId: UUID,
    val reportDate: LocalDate,
    val whatDidIDo: String,
    val whatWillIDo: String,
    val blockers: String?,
    val productiveHours: Double,
    val scheduleType: ScheduleType,
    val workLocation: WorkLocation,
    val attendedStandup: String,
    val missedReason: String?,
    val isAbsent: Boolean,
    val isPrivate: Boolean,
    val absentReason: String?,
    val submittedAt: LocalDateTime,
    val updatedAt: LocalDateTime?,
    val comments: List<ReportCommentResponse> = emptyList()
)