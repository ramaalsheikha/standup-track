package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Complete dashboard stats with benchmarks and context
 */
data class DashboardStatsResponse(
    // Dashboard Overview
    @SerializedName("totalUsers") val totalUsers: Int,
    @SerializedName("usersAddedThisWeek") val usersAddedThisWeek: Int,
    @SerializedName("teamLeads") val teamLeads: Int,
    @SerializedName("teamLeadsAddedThisMonth") val teamLeadsAddedThisMonth: Int,
    @SerializedName("trainees") val trainees: Int,
    @SerializedName("traineesAddedThisWeek") val traineesAddedThisWeek: Int,
    @SerializedName("reportsToday") val reportsToday: Int,
    @SerializedName("reportCompletionRate") val reportCompletionRate: Double,

    // ✅ Organization Insights with Benchmarks
    // Average Daily Reports
    @SerializedName("avgDailyReports") val avgDailyReports: Double? = null,
    @SerializedName("expectedDailyReports") val expectedDailyReports: Int? = null,
    @SerializedName("reportComplianceRate") val reportComplianceRate: Double? = null,

    // Team Growth
    @SerializedName("teamGrowthPercentage") val teamGrowthPercentage: Double? = null,
    @SerializedName("teamGrowthStatus") val teamGrowthStatus: String? = null,

    // Active Streaks
    @SerializedName("activeStreaks") val activeStreaks: Int? = null,
    @SerializedName("engagementRate") val engagementRate: Double? = null
)