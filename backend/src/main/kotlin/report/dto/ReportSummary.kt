package com.standuptrack.app.report.dto

data class ReportSummary(
    val totalReports: Int,
    val completionRate: Double,
    val avgProductiveHours: Double,
    val reportsToday: Int
)
