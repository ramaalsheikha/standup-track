package com.standuptrack.app.analytics.dto
import java.time.LocalDate

data class ReportTrendData(
    val date: LocalDate,
    val reportCount: Int,
    val avgProductiveHours: Double
)