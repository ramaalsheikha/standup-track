package com.standuptrack.app.analytics.dto
import java.time.LocalDate
import java.util.UUID

data class UserPerformanceDetail(
    val userId: UUID,
    val userName: String,
    val userEmail: String,
    val role: String,
    val totalReports: Int,
    val reportsThisWeek: Int,
    val reportsThisMonth: Int,
    val avgProductiveHours: Double,
    val completionRate: Double,
    val lastReportDate: LocalDate?,
    val currentStreak: Int
)