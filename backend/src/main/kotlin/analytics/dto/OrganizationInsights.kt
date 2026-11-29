package com.standuptrack.app.analytics.dto

/**
 * Organization insights with contextual benchmarks
 * Makes raw numbers meaningful by comparing to targets/expectations
 */
data class OrganizationInsights(
    // Average Daily Reports
    val avgDailyReports: Double,
    val expectedDailyReports: Int,  // ✅ NEW: Target (total users)
    val reportComplianceRate: Double,  // ✅ NEW: Percentage (avg / expected * 100)

    // Team Growth
    val teamGrowthPercentage: Double,
    val teamGrowthStatus: String,  // ✅ NEW: "Growing", "Stable", "Declining"

    // Active Streaks
    val activeStreaks: Int,
    val totalUsers: Int,  // ✅ NEW: Context (out of how many)
    val engagementRate: Double  // ✅ NEW: Percentage of engaged users (streaks / total * 100)
)