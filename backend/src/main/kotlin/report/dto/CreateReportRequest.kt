package com.standuptrack.app.report.dto

import com.standuptrack.app.report.domain.ScheduleType
import com.standuptrack.app.report.domain.WorkLocation
import java.time.LocalDate

data class CreateReportRequest(
    val reportDate: LocalDate,
    val whatDidIDo: String,
    val whatWillIDo: String,
    val blockers: String?,
    val productiveHours: Double,
    val scheduleType: ScheduleType,
    val workLocation: WorkLocation,
    val attendedStandup: String,  // ✅ Changed from Boolean to String ("Attended", "Missed", "Late")
    val missedReason: String?,  // ✅ Added new field
    val isAbsent: Boolean = false,
    val isPrivate: Boolean = false,
    val absentReason: String? = null
)