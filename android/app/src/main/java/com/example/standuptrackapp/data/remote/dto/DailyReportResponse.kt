package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DailyReportResponse(
    @SerializedName("id") val id: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("userName") val userName: String,
    @SerializedName("userEmail") val userEmail: String,
    @SerializedName("userRole") val userRole: String,  // ✅ NEW: User role ("OWNER", "TEAM_LEAD", "TRAINEE")
    @SerializedName("organizationId") val organizationId: String,
    @SerializedName("reportDate") val reportDate: String,
    @SerializedName("whatDidIDo") val whatDidIDo: String,
    @SerializedName("whatWillIDo") val whatWillIDo: String,
    @SerializedName("blockers") val blockers: String?,
    @SerializedName("productiveHours") val productiveHours: Double,
    @SerializedName("scheduleType") val scheduleType: String,
    @SerializedName("workLocation") val workLocation: String,
    @SerializedName("attendedStandup") val attendedStandup: String,
    @SerializedName("missedReason") val missedReason: String?,
    @SerializedName("submittedAt") val submittedAt: String,
    @SerializedName("updatedAt") val updatedAt: String?,
    @SerializedName("isAbsent") val isAbsent: Boolean = false,
    @SerializedName("absentReason") val absentReason: String? = null,
    @SerializedName("isPrivate") val isPrivate: Boolean = false
)