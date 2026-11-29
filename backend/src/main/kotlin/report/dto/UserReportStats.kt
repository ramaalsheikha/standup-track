package com.standuptrack.app.report.dto
import java.time.LocalDate
import java.util.*

data class UserReportStats(
    val userId: UUID,
    val userName: String,
    val totalReports: Int,
    val avgProductiveHours: Double,
    val completionRate: Double,
    val lastReportDate: LocalDate?
)