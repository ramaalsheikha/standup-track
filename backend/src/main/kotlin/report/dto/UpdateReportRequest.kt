package com.standuptrack.app.report.dto

import com.standuptrack.app.report.domain.ScheduleType
import com.standuptrack.app.report.domain.WorkLocation

data class UpdateReportRequest(
    val whatDidIDo: String?,
    val whatWillIDo: String?,
    val blockers: String?,
    val productiveHours: Double?,
    val scheduleType: ScheduleType?,
    val workLocation: WorkLocation?,
    val attendedStandup: String?,  // ✅ Changed from Boolean? to String?
    val missedReason: String?,  // ✅ Added new field
    val isAbsent: Boolean? = null,
    val isPrivate: Boolean? = null,
    val absentReason: String? = null
)