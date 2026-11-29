package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Organization insights with benchmarks and context
 */
data class OrganizationInsightsResponse(
    // Average Daily Reports with Benchmark
    @SerializedName("avgDailyReports") val avgDailyReports: Double,
    @SerializedName("expectedDailyReports") val expectedDailyReports: Int,
    @SerializedName("reportComplianceRate") val reportComplianceRate: Double,

    // Team Growth with Status
    @SerializedName("teamGrowthPercentage") val teamGrowthPercentage: Double,
    @SerializedName("teamGrowthStatus") val teamGrowthStatus: String,

    // Active Streaks with Engagement
    @SerializedName("activeStreaks") val activeStreaks: Int,
    @SerializedName("totalUsers") val totalUsers: Int,
    @SerializedName("engagementRate") val engagementRate: Double
)