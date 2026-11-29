package com.example.standuptrackapp.data.remote.dto
import com.google.gson.annotations.SerializedName

data class WeeklyAnalyticsResponse(
    @SerializedName("weekStart") val weekStart: String,
    @SerializedName("weekEnd") val weekEnd: String,
    @SerializedName("totalReports") val totalReports: Int,
    @SerializedName("averageProductiveHours") val averageProductiveHours: Double,
    @SerializedName("standupAttendance") val standupAttendance: Int,
    @SerializedName("dailyBreakdown") val dailyBreakdown: List<DailyBreakdown>
)