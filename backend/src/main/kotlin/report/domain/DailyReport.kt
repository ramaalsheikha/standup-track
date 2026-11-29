package com.standuptrack.app.report.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class DailyReport(
    val id: UUID,
    val userId: UUID,
    val organizationId: UUID,
    val reportDate: LocalDate,
    val whatDidIDo: String,
    val whatWillIDo: String,
    val blockers: String?,
    val productiveHours: Double,
    val scheduleType: ScheduleType,
    val workLocation: WorkLocation,
    val attendedStandup: String,  // ✅ Changed from Boolean to String
    val missedReason: String?,  // ✅ Added new field
    val isAbsent: Boolean = false,
    val isPrivate: Boolean = false,
    val absentReason: String? = null,
    val submittedAt: LocalDateTime,
    val updatedAt: LocalDateTime?
)