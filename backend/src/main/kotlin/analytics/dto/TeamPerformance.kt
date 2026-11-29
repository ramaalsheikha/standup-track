package com.standuptrack.app.analytics.dto

data class TeamPerformance(
    val reportSubmissionRate: Double,
    val activeTeamLeads: Int,
    val activeTeamLeadsPercentage: Double,
    val traineeEngagement: Double
)