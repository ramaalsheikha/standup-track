package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DailyReportRequest(
    @SerializedName("reportDate") val reportDate: String,
    @SerializedName("whatDidIDo") val whatDidIDo: String,
    @SerializedName("whatWillIDo") val whatWillIDo: String,
    @SerializedName("blockers") val blockers: String?,
    @SerializedName("productiveHours") val productiveHours: Double,
    @SerializedName("scheduleType") val scheduleType: String,
    @SerializedName("workLocation") val workLocation: String,
    @SerializedName("attendedStandup") val attendedStandup: String,
    @SerializedName("missedReason") val missedReason: String?,
    @SerializedName("isAbsent") val isAbsent: Boolean = false,
    @SerializedName("absentReason") val absentReason: String? = null,
    @SerializedName("isPrivate") val isPrivate: Boolean = false
)