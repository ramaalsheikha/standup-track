package com.standuptrack.app.analytics.dto

data class CompletionRateByRole(
    val role: String,
    val completionRate: Double,
    val totalUsers: Int,
    val activeUsers: Int
)