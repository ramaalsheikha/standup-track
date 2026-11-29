package com.example.standuptrackapp.data.remote.dto
import com.google.gson.annotations.SerializedName

data class MonthlyAnalyticsResponse(
    @SerializedName("month") val month: String,
    @SerializedName("year") val year: Int,
    @SerializedName("totalReports") val totalReports: Int,
    @SerializedName("averageProductiveHours") val averageProductiveHours: Double,
    @SerializedName("standupAttendance") val standupAttendance: Int,
    @SerializedName("topPerformers") val topPerformers: List<TopPerformer>
)