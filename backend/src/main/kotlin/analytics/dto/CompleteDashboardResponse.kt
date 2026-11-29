package com.standuptrack.app.analytics.dto

/**
 * Combined response for dashboard that includes both overview stats and insights
 * This simplifies the frontend - they can call one endpoint instead of two
 */
data class CompleteDashboardResponse(
    // Dashboard Overview fields
    val totalUsers: Int,
    val usersAddedThisWeek: Int,
    val teamLeads: Int,
    val teamLeadsAddedThisMonth: Int,
    val trainees: Int,
    val traineesAddedThisWeek: Int,
    val reportsToday: Int,
    val reportCompletionRate: Double,

    // Organization Insights fields
    val avgDailyReports: Double,
    val teamGrowthPercentage: Double,
    val activeStreaks: Int
)